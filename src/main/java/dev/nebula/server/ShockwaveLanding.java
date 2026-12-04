package dev.nebula.server;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Server-authoritative shockwave. The purple fracture front and block lifts
 * travel outward from the landing point over several server ticks.
 */
public final class ShockwaveLanding {

    private static final int COOLDOWN_TICKS = 10;
    private static final DustParticleOptions FRACTURE_CORE =
            new DustParticleOptions(0xF53DFF, 1.15F);
    private static final DustParticleOptions FRACTURE_EDGE =
            new DustParticleOptions(0x8C33FF, 0.85F);

    private static final Map<UUID, Long> LAST_TRIGGER_TICK = new HashMap<>();
    private static final List<PendingWave> ACTIVE_WAVES = new ArrayList<>();

    private ShockwaveLanding() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ShockwaveLanding::tick);
    }

    public static void onLanding(ServerPlayer player, double fallDistance) {
        if (!NebulaConfig.get().shockwaveEnabled || fallDistance < 3.0D) return;

        ServerLevel level = (ServerLevel) player.level();
        // Cooldown uses world game time rather than player.tickCount: tickCount resets
        // on respawn/dimension change, which previously allowed an immediate retrigger.
        long now = level.getGameTime();
        UUID id = player.getUUID();
        Long previous = LAST_TRIGGER_TICK.get(id);
        if (previous != null && now - previous < COOLDOWN_TICKS) return;

        NebulaConfig config = NebulaConfig.get();
        // Intended formulas: a 3-block fall yields radius 1 and no lifting; lifting
        // starts at a 4-block fall. The configured value is an additional upper
        // bound and can never raise the hard safety caps (radius 5, lift 4).
        int radius = Math.min(5, (int) (fallDistance / 3.0F));
        radius = Math.min(radius, Math.max(1, config.shockwaveRadius));
        int liftMax = Math.min(4, (int) (fallDistance / 4.0F));
        liftMax = Math.min(liftMax, Math.max(0, config.shockwaveLiftHeight));
        int blockLimit = config.shockwaveBlockLimit;
        BlockPos origin = BlockPos.containing(player.getX(), player.getY() - 0.01D, player.getZ());
        long startTime = level.getGameTime();
        int waveStepTicks = config.shockwaveSpeed;
        List<PendingBlock> blocks = new ArrayList<>();
        int collected = 0;

        for (int dx = -radius; dx <= radius && collected < blockLimit; dx++) {
            for (int dz = -radius; dz <= radius && collected < blockLimit; dz++) {
                double distance = Math.sqrt((double) dx * dx + (double) dz * dz);
                if (distance > radius) continue;

                int lift = liftMax - (int) distance;
                if (lift <= 0) continue;

                BlockPos source = origin.offset(dx, 0, dz);
                BlockState state = level.getBlockState(source);
                float hardness = state.getDestroySpeed(level, source);
                // Never move air, block entities, fluids, or unbreakable/protected blocks.
                if (state.isAir() || state.hasBlockEntity()
                        || hardness < 0.0F || hardness >= 3600.0F) continue;
                if (!level.getFluidState(source).isEmpty()) continue;

                BlockPos target = source.above(lift);
                if (occupied(level, target)) continue;
                if (!level.getWorldBorder().isWithinBounds(target)) continue;
                boolean clearPath = true;
                for (int step = 1; step <= lift; step++) {
                    if (!level.isEmptyBlock(source.above(step))) {
                        clearPath = false;
                        break;
                    }
                }
                if (!clearPath) continue;

                int waveTick = Math.max(0, (int) Math.round(distance * waveStepTicks));
                blocks.add(new PendingBlock(source, target, state, startTime + waveTick));
                collected++;
            }
        }

        ACTIVE_WAVES.add(new PendingWave(level, origin, radius, startTime, waveStepTicks,
                config.shockwaveIntensity, config.shockwaveColorMode, config.shockwaveFractureColor,
                config.shockwaveFractures, config.shockwaveBlockLift, config.shockwaveDebris,
                config.shockwaveDebrisAmount, config.shockwaveDebrisSize, config.shockwaveDebrisForce, blocks));
        LAST_TRIGGER_TICK.put(id, now);
        if (config.shockwaveSound) {
            float pitch = 0.8F + ThreadLocalRandom.current().nextFloat() * 0.4F;
            level.playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK,
                    SoundSource.BLOCKS, 0.5F, pitch);
        }
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 1200 == 0) pruneCooldowns(server);
        Iterator<PendingWave> waves = ACTIVE_WAVES.iterator();
        while (waves.hasNext()) {
            PendingWave wave = waves.next();
            if (wave.level.getServer() != server || !wave.level.getServer().isRunning()) {
                // The level belongs to a previous server/world; dropping the wave here
                // prevents an orphaned entry from living for the process lifetime.
                waves.remove();
                continue;
            }

            long elapsed = wave.level.getGameTime() - wave.startTime;
            int front = Math.min(wave.radius, (int) (elapsed / (double) wave.waveStepTicks));
            if (wave.fractures && front > wave.lastRenderedRadius) {
                renderFractureFront(wave.level, wave.origin, front, wave);
                wave.lastRenderedRadius = front;
            }

            Iterator<PendingBlock> blocks = wave.blocks.iterator();
            while (blocks.hasNext()) {
                PendingBlock block = blocks.next();
                if (!wave.blockLift || wave.level.getGameTime() < block.dueTime) {
                    if (!wave.blockLift) blocks.remove();
                    continue;
                }
                if (advanceBlock(wave.level, block, wave)) blocks.remove();
            }

            // The wave lives for the fracture front's full travel plus enough ticks
            // for the last lifted block to finish rising. Using waveStepTicks (not a
            // fixed 2) keeps the lifetime aligned with the configured speed, and the
            // unconditional expiry ensures a wave with lifting disabled cannot leak.
            long lifetime = (long) wave.radius * wave.waveStepTicks + 12L;
            if (elapsed > lifetime) {
                wave.blocks.clear();
                waves.remove();
            }
        }
    }

    private static void renderFractureFront(ServerLevel level, BlockPos origin, int front, PendingWave wave) {
        // Eight angular fracture arms with deliberately uneven, stepped edges.
        for (int arm = 0; arm < 8; arm++) {
            double angle = Math.PI * 2.0D * arm / 8.0D;
            double start = Math.max(0.15D, front - 1.35D);
            double end = Math.max(0.65D, front + ((arm % 3) - 1) * 0.10D);
            // Small alternating offsets create stepped, fractured rather than smooth lines.
            int segments = 3 + wave.intensity * 2;
            for (int segment = 0; segment < segments; segment++) {
                double progress = segment / (double) (segments - 1);
                double distance = start + (end - start) * progress;
                double sideOffset = (segment % 2 == 0 ? -0.045D : 0.045D);
                double x = origin.getX() + 0.5D + Math.cos(angle) * distance
                        - Math.sin(angle) * sideOffset;
                double z = origin.getZ() + 0.5D + Math.sin(angle) * distance
                        + Math.cos(angle) * sideOffset;
                spawnGroundDust(level, x, z, fractureParticle(wave, level.getGameTime(), segment == segments - 1));
            }

            // Short offset branches give the fracture a broken, blocky silhouette.
            if (front >= 2 && wave.intensity >= 2) {
                double branchAngle = angle + (arm % 2 == 0 ? 0.42D : -0.42D);
                double branchLength = 0.35D + (arm % 3) * 0.12D;
                for (int segment = 1; segment <= wave.intensity; segment++) {
                    double distance = branchLength * segment / (double) wave.intensity;
                    double bx = origin.getX() + 0.5D + Math.cos(angle) * end
                            + Math.cos(branchAngle) * distance;
                    double bz = origin.getZ() + 0.5D + Math.sin(angle) * end
                            + Math.sin(branchAngle) * distance;
                    spawnGroundDust(level, bx, bz, fractureParticle(wave, level.getGameTime(), false));
                }
            }
        }

        // A few bright fragments around the advancing edge.
        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2.0D * i / 12.0D) + (front % 2) * 0.08D;
            double distance = front + ((i % 3) - 1) * 0.22D;
            spawnGroundDust(level,
                    origin.getX() + 0.5D + Math.cos(angle) * distance,
                    origin.getZ() + 0.5D + Math.sin(angle) * distance,
                    fractureParticle(wave, level.getGameTime(), i % 3 == 0));
        }
    }

    private static DustParticleOptions fractureParticle(PendingWave wave, long gameTime, boolean core) {
        float scale = core ? 1.0F + wave.intensity * 0.12F : 0.65F + wave.intensity * 0.08F;
        if ("CUSTOM".equals(wave.colorMode)) return new DustParticleOptions(wave.customColor, scale);
        if ("RGB".equals(wave.colorMode) || "RAINBOW".equals(wave.colorMode)) {
            float cycle = "RGB".equals(wave.colorMode) ? 100.0F : 50.0F;
            int color = net.minecraft.util.Mth.hsvToRgb((gameTime % (long) cycle) / cycle, 0.82F, 1.0F) & 0xFFFFFF;
            return new DustParticleOptions(color, scale);
        }
        int[] nebula = {0xF53DFF, 0x713DFF, 0x27C8FF, 0xFF4FA3};
        return new DustParticleOptions(nebula[(int) ((gameTime / 5L) % nebula.length)], scale);
    }

    private static void spawnGroundDust(ServerLevel level, double x, double z, DustParticleOptions particle) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                blockX, blockZ);
        level.sendParticles(particle, x, surfaceY + 0.035D, z, 1, 0.015D, 0.008D, 0.015D, 0.0D);
    }

    /**
     * Moves each block one block-space per server tick. This creates a visible
     * stepped rise instead of teleporting the block directly to its final height.
     * Returns true when the animation is complete or safely aborted.
     */
    private static boolean advanceBlock(ServerLevel level, PendingBlock block, PendingWave wave) {
        if (block.current.equals(block.target)) return true;

        BlockPos next = block.current.above();
        if (!level.isEmptyBlock(next) || !level.getWorldBorder().isWithinBounds(next)
                || occupied(level, next)) {
            // If another block entered the path, leave the original block in its
            // current valid position rather than deleting or overwriting anything.
            return true;
        }

        if (!level.getBlockState(block.current).equals(block.state)) return true;
        if (!level.setBlock(next, block.state, 3)) return true;
        if (!level.setBlock(block.current, Blocks.AIR.defaultBlockState(), 3)) {
            level.setBlock(next, Blocks.AIR.defaultBlockState(), 3);
            return true;
        }

        block.current = next;
        if (wave.debris && wave.debrisAmount > 0) {
            int count = Math.max(1, wave.debrisAmount / 10);
            double spread = 0.04D + wave.debrisSize * 0.035D;
            double force = 0.015D * wave.debrisForce;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,
                    next.getX() + 0.5D, next.getY() + 0.25D, next.getZ() + 0.5D,
                    count, spread, spread, spread, force);
        }
        return block.current.equals(block.target);
    }

    /** True when the cell bounds any entity or player; lifting into them is unsafe. */
    private static boolean occupied(ServerLevel level, BlockPos pos) {
        net.minecraft.world.phys.AABB cell = new net.minecraft.world.phys.AABB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D);
        return !level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, cell).isEmpty();
    }

    private static void pruneCooldowns(MinecraftServer server) {
        if (LAST_TRIGGER_TICK.isEmpty()) return;
        long horizon = 0L;
        boolean any = false;
        for (ServerLevel level : server.getAllLevels()) {
            horizon = Math.max(horizon, level.getGameTime());
            any = true;
        }
        if (!any) return;
        long cutoff = horizon - 6000L;
        LAST_TRIGGER_TICK.values().removeIf(tick -> tick < cutoff);
    }

    private static final class PendingWave {
        private final ServerLevel level;
        private final BlockPos origin;
        private final int radius;
        private final long startTime;
        private final int waveStepTicks;
        private final int intensity;
        private final String colorMode;
        private final int customColor;
        private final boolean fractures;
        private final boolean blockLift;
        private final boolean debris;
        private final int debrisAmount;
        private final int debrisSize;
        private final int debrisForce;
        private final List<PendingBlock> blocks;
        private int lastRenderedRadius;

        private PendingWave(ServerLevel level, BlockPos origin, int radius, long startTime, int waveStepTicks,
                            int intensity, String colorMode, int customColor, boolean fractures,
                            boolean blockLift, boolean debris, int debrisAmount, int debrisSize, int debrisForce,
                            List<PendingBlock> blocks) {
            this.level = level;
            this.origin = origin;
            this.radius = radius;
            this.startTime = startTime;
            this.waveStepTicks = waveStepTicks;
            this.intensity = intensity;
            this.colorMode = colorMode;
            this.customColor = customColor;
            this.fractures = fractures;
            this.blockLift = blockLift;
            this.debris = debris;
            this.debrisAmount = debrisAmount;
            this.debrisSize = debrisSize;
            this.debrisForce = debrisForce;
            this.blocks = blocks;
            this.lastRenderedRadius = 0;
        }
    }

    private static final class PendingBlock {
        private final BlockPos source;
        private final BlockPos target;
        private final BlockState state;
        private final long dueTime;
        private BlockPos current;

        private PendingBlock(BlockPos source, BlockPos target, BlockState state, long dueTime) {
            this.source = source;
            this.current = source;
            this.target = target;
            this.state = state;
            this.dueTime = dueTime;
        }
    }
}
