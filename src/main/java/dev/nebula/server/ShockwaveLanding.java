package dev.nebula.server;

import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Server-authoritative landing shockwave.
 *
 * <p>Everything that changes the world runs on the server thread. Clients only receive vanilla
 * particle and sound packets, so the effect also works for players without the mod.</p>
 *
 * <p>Block lifting is temporary and reversible: a block rises one cell per tick (only into free,
 * unobstructed air), holds briefly, then lowers back into the cell it came from. If anything gets in
 * the way the block returns or stays where it is - it is never deleted, duplicated or overwritten -
 * and on server shutdown every raised block is put back.</p>
 */
public final class ShockwaveLanding {
    private static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");

    private static final int COOLDOWN_TICKS = 10;
    private static final int HOLD_TICKS = 6;
    private static final int MAX_ACTIVE_WAVES = 12;
    /** Client update + skip neighbour shape updates: no physics cascades while blocks move. */
    private static final int SET_FLAGS = 2 | 16;
    private static final DustParticleOptions FRACTURE_CORE = new DustParticleOptions(0xF53DFF, 1.15F);

    private static final AtomicInteger HOOK_CALLS = new AtomicInteger();
    private static final Map<UUID, Integer> LAST_TRIGGER_TICK = new HashMap<>();
    private static final List<PendingWave> ACTIVE_WAVES = new ArrayList<>();
    /** Positions currently owned by a wave (source, current and target), so waves never overlap. */
    private static final Set<Long> LOCKED = new HashSet<>();

    private ShockwaveLanding() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ShockwaveLanding::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(ShockwaveLanding::shutdown);
    }

    /** Records that the fall-damage mixin ran (proof the injection is live). */
    public static void noteHook(double fallDistance) {
        if (HOOK_CALLS.getAndIncrement() == 0) {
            LOGGER.info("[Visual] Fall-damage hook executed for the first time (fall distance {})", fallDistance);
        }
    }

    public static void onLanding(ServerPlayer player, double fallDistance) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.shockwaveEnabled || !ShockwaveMath.triggers(fallDistance)) return;
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) return;

        MinecraftServer server = level.getServer();
        int now = server.getTickCount();
        UUID id = player.getUUID();
        Integer previous = LAST_TRIGGER_TICK.get(id);
        if (previous != null && now - previous < COOLDOWN_TICKS) return;
        if (ACTIVE_WAVES.size() >= MAX_ACTIVE_WAVES) return;

        int radius = ShockwaveMath.radius(fallDistance, config.shockwaveRadius);
        int liftMax = ShockwaveMath.liftMax(fallDistance, config.shockwaveLiftHeight);
        if (radius < 1) return;
        int blockLimit = Math.max(10, Math.min(100, config.shockwaveBlockLimit));
        int waveStepTicks = Math.max(1, Math.min(5, config.shockwaveSpeed));
        BlockPos origin = BlockPos.containing(player.getX(), player.getY() - 0.01D, player.getZ());
        long startTime = level.getGameTime();

        List<PendingBlock> blocks = new ArrayList<>();
        if (config.shockwaveBlockLift && liftMax > 0) {
            collectBlocks(level, origin, radius, liftMax, blockLimit, waveStepTicks, startTime, blocks);
        }

        ACTIVE_WAVES.add(new PendingWave(level, origin, radius, startTime, waveStepTicks,
                config.shockwaveIntensity, config.shockwaveColorMode, config.shockwaveFractureColor,
                config.shockwaveFractures, config.shockwaveBlockLift, config.shockwaveDebris,
                config.shockwaveDebrisAmount, config.shockwaveDebrisSize, config.shockwaveDebrisForce, blocks));
        LAST_TRIGGER_TICK.put(id, now);

        if (config.shockwaveImpact) spawnImpact(level, player, origin, radius, config.shockwaveIntensity);
        if (config.shockwaveSound) {
            float pitch = 0.8F + ThreadLocalRandom.current().nextFloat() * 0.4F;
            level.playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK,
                    SoundSource.BLOCKS, 0.5F, pitch);
        }
    }

    private static void collectBlocks(ServerLevel level, BlockPos origin, int radius, int liftMax, int blockLimit,
                                      int waveStepTicks, long startTime, List<PendingBlock> out) {
        int collected = 0;
        for (int dx = -radius; dx <= radius && collected < blockLimit; dx++) {
            for (int dz = -radius; dz <= radius && collected < blockLimit; dz++) {
                double distance = Math.sqrt((double) dx * dx + (double) dz * dz);
                if (distance > radius) continue;
                int lift = ShockwaveMath.liftAt(liftMax, distance);
                if (lift <= 0) continue;

                BlockPos source = findSurface(level, origin.getX() + dx, origin.getZ() + dz, origin.getY());
                if (source == null || LOCKED.contains(source.asLong())) continue;
                BlockState state = level.getBlockState(source);
                if (!isLiftable(level, source, state)) continue;

                BlockPos target = source.above(lift);
                if (level.isOutsideBuildHeight(target) || !level.getWorldBorder().isWithinBounds(target)) continue;
                boolean clearPath = true;
                for (int step = 1; step <= lift; step++) {
                    BlockPos cell = source.above(step);
                    if (!level.hasChunkAt(cell) || !level.isEmptyBlock(cell) || LOCKED.contains(cell.asLong())) {
                        clearPath = false;
                        break;
                    }
                }
                if (!clearPath) continue;

                for (int step = 0; step <= lift; step++) LOCKED.add(source.above(step).asLong());
                int due = Math.max(0, (int) Math.round(distance * waveStepTicks));
                out.add(new PendingBlock(source, target, state, startTime + due));
                collected++;
            }
        }
    }

    /** Topmost liftable ground block in the column, searched a few blocks around the landing height. */
    private static BlockPos findSurface(ServerLevel level, int x, int z, int originY) {
        for (int y = originY + 1; y >= originY - 2; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos)) return null;
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            return level.isEmptyBlock(pos.above()) ? pos : null;
        }
        return null;
    }

    /** Only solid, ordinary, unprotected full cubes may move. */
    private static boolean isLiftable(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.isAir()
                && !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0.0F
                && state.getFluidState().isEmpty()
                && state.isCollisionShapeFullBlock(level, pos)
                && !(state.getBlock() instanceof FallingBlock);
    }

    private static void tick(MinecraftServer server) {
        if (ACTIVE_WAVES.isEmpty()) {
            if (!LAST_TRIGGER_TICK.isEmpty() && server.getTickCount() % 200 == 0) pruneCooldowns(server);
            return;
        }
        Iterator<PendingWave> waves = ACTIVE_WAVES.iterator();
        while (waves.hasNext()) {
            PendingWave wave = waves.next();
            if (wave.level.getServer() != server) continue;

            long now = wave.level.getGameTime();
            long elapsed = now - wave.startTime;
            int front = Math.min(wave.radius, (int) (elapsed / (double) wave.waveStepTicks));
            if (wave.fractures && front > wave.lastRenderedRadius) {
                renderFractureFront(wave.level, wave.origin, front, wave);
                wave.lastRenderedRadius = front;
            }

            Iterator<PendingBlock> blocks = wave.blocks.iterator();
            while (blocks.hasNext()) {
                PendingBlock block = blocks.next();
                if (now < block.dueTime) continue;
                if (step(wave.level, block, wave, now)) {
                    unlock(block);
                    blocks.remove();
                }
            }

            if (elapsed > (long) wave.radius * wave.waveStepTicks + 2L && wave.blocks.isEmpty()) waves.remove();
        }
        if (server.getTickCount() % 200 == 0) pruneCooldowns(server);
    }

    private static void pruneCooldowns(MinecraftServer server) {
        int now = server.getTickCount();
        LAST_TRIGGER_TICK.values().removeIf(tick -> now - tick > 200);
    }

    /** Puts every raised block back and clears all state, so nothing survives a server stop. */
    private static void shutdown(MinecraftServer server) {
        int restored = 0;
        for (PendingWave wave : ACTIVE_WAVES) {
            if (wave.level.getServer() != server) continue;
            for (PendingBlock block : wave.blocks) {
                if (forceRestore(wave.level, block)) restored++;
            }
        }
        ACTIVE_WAVES.clear();
        LOCKED.clear();
        LAST_TRIGGER_TICK.clear();
        if (restored > 0) LOGGER.info("[Visual] Restored {} raised shockwave block(s) before shutdown", restored);
    }

    private static boolean forceRestore(ServerLevel level, PendingBlock block) {
        if (block.current.equals(block.source)) return false;
        if (!level.hasChunkAt(block.current) || !level.hasChunkAt(block.source)) return false;
        if (level.getBlockState(block.current) != block.state) return false;
        BlockState atSource = level.getBlockState(block.source);
        if (!atSource.isAir() && !atSource.canBeReplaced()) return false;
        level.setBlock(block.source, block.state, SET_FLAGS);
        level.setBlock(block.current, Blocks.AIR.defaultBlockState(), SET_FLAGS);
        block.current = block.source;
        return true;
    }

    private static void unlock(PendingBlock block) {
        int span = block.target.getY() - block.source.getY();
        for (int step = 0; step <= span; step++) LOCKED.remove(block.source.above(step).asLong());
    }

    // ------------------------------------------------------------------ block animation

    /** Advances one block by at most one cell. Returns true once the block is finished or released. */
    private static boolean step(ServerLevel level, PendingBlock block, PendingWave wave, long now) {
        if (!level.hasChunkAt(block.current)) return false;                      // wait for the chunk
        if (level.getBlockState(block.current) != block.state) return true;     // changed by someone else: release

        switch (block.phase) {
            case RISING -> {
                if (block.current.equals(block.target)) {
                    block.phase = Phase.HOLDING;
                    block.holdUntil = now + HOLD_TICKS;
                    return false;
                }
                BlockPos next = block.current.above();
                if (!canMoveInto(level, block, next, false)) {
                    block.phase = Phase.LOWERING;           // blocked: come back down instead of forcing it
                    return false;
                }
                move(level, block, next, wave);
                return false;
            }
            case HOLDING -> {
                if (now >= block.holdUntil) block.phase = Phase.LOWERING;
                return false;
            }
            default -> {
                if (block.current.equals(block.source)) return true;
                BlockPos below = block.current.below();
                if (!canMoveInto(level, block, below, below.equals(block.source))) {
                    return true;                            // something took the space: leave the block as it is
                }
                move(level, block, below, wave);
                return block.current.equals(block.source);
            }
        }
    }

    private static boolean canMoveInto(ServerLevel level, PendingBlock block, BlockPos cell, boolean mayReplace) {
        if (!level.hasChunkAt(cell) || level.isOutsideBuildHeight(cell)
                || !level.getWorldBorder().isWithinBounds(cell)) return false;
        BlockState existing = level.getBlockState(cell);
        boolean free = existing.isAir() || (mayReplace && existing.canBeReplaced());
        // Players and mobs standing in the cell stop the move (same test the game uses for placing blocks).
        return free && level.isUnobstructed(block.state, cell, CollisionContext.empty());
    }

    private static void move(ServerLevel level, PendingBlock block, BlockPos to, PendingWave wave) {
        BlockPos from = block.current;
        level.setBlock(to, block.state, SET_FLAGS);
        level.setBlock(from, Blocks.AIR.defaultBlockState(), SET_FLAGS);
        block.current = to;
        if (wave.debris && wave.debrisAmount > 0) {
            int count = Math.max(1, wave.debrisAmount / 10);
            double spread = 0.04D + wave.debrisSize * 0.035D;
            double force = 0.015D * wave.debrisForce;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.state),
                    to.getX() + 0.5D, to.getY() + 0.5D, to.getZ() + 0.5D, count, spread, spread, spread, force);
        }
    }

    // ------------------------------------------------------------------ particles

    private static void spawnImpact(ServerLevel level, ServerPlayer player, BlockPos origin, int radius, int intensity) {
        double x = player.getX(), y = origin.getY() + 1.05D, z = player.getZ();
        BlockState ground = level.getBlockState(origin);
        int count = 14 + intensity * 8;
        level.sendParticles(ParticleTypes.POOF, x, y, z, count, radius * 0.35D, 0.05D, radius * 0.35D, 0.04D);
        level.sendParticles(FRACTURE_CORE, x, y + 0.1D, z, count, radius * 0.3D, 0.08D, radius * 0.3D, 0.0D);
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, y, z,
                    count * 2, radius * 0.3D, 0.1D, radius * 0.3D, 0.12D);
        }
    }

    private static void renderFractureFront(ServerLevel level, BlockPos origin, int front, PendingWave wave) {
        // Eight angular fracture arms with deliberately uneven, stepped edges.
        for (int arm = 0; arm < 8; arm++) {
            double angle = Math.PI * 2.0D * arm / 8.0D;
            double start = Math.max(0.15D, front - 1.35D);
            double end = Math.max(0.65D, front + ((arm % 3) - 1) * 0.10D);
            int segments = 3 + wave.intensity * 2;
            for (int segment = 0; segment < segments; segment++) {
                double progress = segment / (double) (segments - 1);
                double distance = start + (end - start) * progress;
                double sideOffset = (segment % 2 == 0 ? -0.045D : 0.045D);
                double x = origin.getX() + 0.5D + Math.cos(angle) * distance - Math.sin(angle) * sideOffset;
                double z = origin.getZ() + 0.5D + Math.sin(angle) * distance + Math.cos(angle) * sideOffset;
                spawnGroundDust(level, x, z, origin.getY(), fractureParticle(wave, level.getGameTime(), segment == segments - 1));
            }
            if (front >= 2 && wave.intensity >= 2) {
                double branchAngle = angle + (arm % 2 == 0 ? 0.42D : -0.42D);
                double branchLength = 0.35D + (arm % 3) * 0.12D;
                for (int segment = 1; segment <= wave.intensity; segment++) {
                    double distance = branchLength * segment / (double) wave.intensity;
                    double bx = origin.getX() + 0.5D + Math.cos(angle) * end + Math.cos(branchAngle) * distance;
                    double bz = origin.getZ() + 0.5D + Math.sin(angle) * end + Math.sin(branchAngle) * distance;
                    spawnGroundDust(level, bx, bz, origin.getY(), fractureParticle(wave, level.getGameTime(), false));
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2.0D * i / 12.0D) + (front % 2) * 0.08D;
            double distance = front + ((i % 3) - 1) * 0.22D;
            spawnGroundDust(level, origin.getX() + 0.5D + Math.cos(angle) * distance,
                    origin.getZ() + 0.5D + Math.sin(angle) * distance, origin.getY(),
                    fractureParticle(wave, level.getGameTime(), i % 3 == 0));
        }
    }

    private static DustParticleOptions fractureParticle(PendingWave wave, long gameTime, boolean core) {
        float scale = core ? 1.0F + wave.intensity * 0.12F : 0.65F + wave.intensity * 0.08F;
        if ("CUSTOM".equals(wave.colorMode)) return new DustParticleOptions(wave.customColor, scale);
        if ("RGB".equals(wave.colorMode) || "RAINBOW".equals(wave.colorMode)) {
            float cycle = "RGB".equals(wave.colorMode) ? 100.0F : 50.0F;
            int color = Mth.hsvToRgb((gameTime % (long) cycle) / cycle, 0.82F, 1.0F) & 0xFFFFFF;
            return new DustParticleOptions(color, scale);
        }
        int[] nebula = {0xF53DFF, 0x713DFF, 0x27C8FF, 0xFF4FA3};
        return new DustParticleOptions(nebula[(int) ((gameTime / 5L) % nebula.length)], scale);
    }

    /**
     * Places dust on the real ground near the landing height. The motion-blocking heightmap would
     * put it on leaf canopies and roofs, so the column is scanned for the first solid block instead.
     */
    private static void spawnGroundDust(ServerLevel level, double x, double z, int originY, DustParticleOptions particle) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        double surface = originY + 1.0D;
        for (int y = originY + 2; y >= originY - 3; y--) {
            BlockPos pos = new BlockPos(blockX, y, blockZ);
            if (!level.hasChunkAt(pos)) return;
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                surface = y + 1.0D;
                break;
            }
        }
        level.sendParticles(particle, x, surface + 0.035D, z, 1, 0.015D, 0.008D, 0.015D, 0.0D);
    }

    // ------------------------------------------------------------------ state

    private enum Phase { RISING, HOLDING, LOWERING }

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
        }
    }

    private static final class PendingBlock {
        private final BlockPos source;
        private final BlockPos target;
        private final BlockState state;
        private final long dueTime;
        private BlockPos current;
        private Phase phase = Phase.RISING;
        private long holdUntil;

        private PendingBlock(BlockPos source, BlockPos target, BlockState state, long dueTime) {
            this.source = source;
            this.current = source;
            this.target = target;
            this.state = state;
            this.dueTime = dueTime;
        }
    }
}
