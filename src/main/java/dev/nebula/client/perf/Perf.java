package dev.nebula.client.perf;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;

/**
 * Semua fitur performa Nebula. Penyesuaian otomatis hanya mengubah batas gambar internal
 * (entity dan partikel), tidak mengubah render distance karena membangun ulang chunk bikin stutter.
 */
public final class Perf {
    private static final int SAMPLES = 180;
    private static final float[] FRAMES = new float[SAMPLES];
    private static final long[] SPIKES = new long[64];
    private static int frameCount, frameAt, spikeAt;
    private static long lastFrame, lastAdapt;
    private static int adaptLevel;
    private static int particlesThisTick;

    private Perf() {}

    public static void initialize() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "perf_meter"),
                (g, delta) -> frame());
        ClientTickEvents.END_CLIENT_TICK.register(Perf::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> NebulaConfig.flush());
    }

    // ---- pengukur stutter

    private static void frame() {
        long now = System.nanoTime();
        float ms = (now - lastFrame) / 1_000_000f;
        lastFrame = now;
        if (ms <= 0f || ms > 2000f) return; // baru masuk dunia atau game sempat di-pause
        FRAMES[frameAt] = ms;
        frameAt = (frameAt + 1) % SAMPLES;
        frameCount = Math.min(SAMPLES, frameCount + 1);
        if (ms > 50f) { // frame yang lebih lama dari 50 ms terasa patah
            SPIKES[spikeAt] = System.currentTimeMillis();
            spikeAt = (spikeAt + 1) % SPIKES.length;
        }
    }

    public static float averageMs() {
        float total = 0f;
        for (int i = 0; i < frameCount; i++) total += FRAMES[i];
        return frameCount == 0 ? 0f : total / frameCount;
    }

    /** Frame lambat: rata-rata 5% frame paling lama. */
    public static float slowMs() {
        if (frameCount == 0) return 0f;
        float[] sorted = Arrays.copyOf(FRAMES, frameCount);
        Arrays.sort(sorted);
        int from = (int) (frameCount * 0.95f);
        float total = 0f;
        for (int i = from; i < frameCount; i++) total += sorted[i];
        return total / (frameCount - from);
    }

    public static int spikesLastMinute() {
        long since = System.currentTimeMillis() - 60_000L;
        int count = 0;
        for (long at : SPIKES) if (at > since) count++;
        return count;
    }

    public static int adaptLevel() { return adaptLevel; }

    // ---- tick

    private static void tick(Minecraft mc) {
        particlesThisTick = 0;
        if (mc.options == null) return;
        NebulaConfig cfg = NebulaConfig.get();
        releaseFpsCap(mc, cfg);
        adapt(mc, cfg);
    }

    /** Versi sebelumnya sempat mengunci FPS; setelan asli pemain dikembalikan sekali. */
    private static void releaseFpsCap(Minecraft mc, NebulaConfig cfg) {
        if (cfg.perfSavedFpsLimit < 0) return;
        mc.options.framerateLimit().set(cfg.perfSavedFpsLimit);
        mc.options.save();
        cfg.perfSavedFpsLimit = -1;
        NebulaConfig.save();
    }

    private static void adapt(Minecraft mc, NebulaConfig cfg) {
        if (!cfg.perfAuto || mc.level == null) {
            adaptLevel = 0;
            return;
        }
        long now = System.currentTimeMillis();
        if (mc.screen != null) {
            lastAdapt = now; // FPS di menu tidak mewakili dunia
            return;
        }
        if (now - lastAdapt < 5000L) return;
        lastAdapt = now;
        int goal = Math.min(45, mc.options.framerateLimit().get());
        int fps = mc.getFps();
        if (fps < goal * 0.75f) adaptLevel = Math.min(3, adaptLevel + 1);
        else if (fps >= goal * 0.93f) adaptLevel = Math.max(0, adaptLevel - 1);
    }

    // ---- culling, dipanggil dari mixin

    /** true kalau entity ini terlalu jauh untuk digambar. Pemain dan bos selalu digambar. */
    public static boolean cull(Entity entity, double camX, double camY, double camZ) {
        NebulaConfig cfg = NebulaConfig.get();
        EntityType<?> type = entity.getType();
        if (type == EntityType.PLAYER || type == EntityType.ENDER_DRAGON || type == EntityType.WITHER) return false;
        boolean decor = type == EntityType.ITEM || type == EntityType.EXPERIENCE_ORB
                || type == EntityType.ARMOR_STAND || type == EntityType.ITEM_FRAME
                || type == EntityType.GLOW_ITEM_FRAME || type == EntityType.PAINTING;
        int limit = decor ? cfg.perfDecorDistance : cfg.perfMobDistance;
        if (adaptLevel > 0) {
            int auto = (decor ? 56 : 80) - adaptLevel * (decor ? 12 : 16);
            limit = limit <= 0 ? auto : Math.min(limit, auto);
        }
        if (limit <= 0) return false;
        var player = Minecraft.getInstance().player;
        if (player != null && entity == player.getVehicle()) return false;
        return entity.distanceToSqr(camX, camY, camZ) > (double) limit * limit;
    }

    /** true kalau partikel baru harus dibuang karena jatah tick ini sudah habis. */
    public static boolean dropParticle() {
        int limit = NebulaConfig.get().perfParticleLimit;
        if (adaptLevel > 0) {
            int auto = 64 >> adaptLevel;
            limit = limit <= 0 ? auto : Math.min(limit, auto);
        }
        return limit > 0 && ++particlesThisTick > limit;
    }

    // ---- preset satu tombol

    public static boolean hasBackup() {
        return !NebulaConfig.get().perfBackup.isEmpty();
    }

    public static void applyPreset(boolean light) {
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;
        NebulaConfig cfg = NebulaConfig.get();
        if (cfg.perfBackup.isEmpty()) cfg.perfBackup = snapshot(o, cfg);
        o.renderDistance().set(Math.min(o.renderDistance().get(), light ? 4 : 8));
        o.simulationDistance().set(Math.min(o.simulationDistance().get(), light ? 5 : 8));
        o.particles().set(light ? ParticleStatus.MINIMAL : ParticleStatus.DECREASED);
        o.cloudStatus().set(light ? CloudStatus.OFF : CloudStatus.FAST);
        o.entityDistanceScaling().set(light ? 0.5 : 0.75);
        o.biomeBlendRadius().set(0);
        o.entityShadows().set(!light);
        o.ambientOcclusion().set(!light);
        o.menuBackgroundBlurriness().set(0);
        o.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.NONE);
        o.weatherRadius().set(light ? 3 : 5);
        cfg.perfMobDistance = light ? 48 : 80;
        cfg.perfDecorDistance = light ? 24 : 48;
        cfg.perfParticleLimit = light ? 24 : 64;
        cfg.perfCosmeticLite = light;
        if (light) {
            cfg.animations = false;
            cfg.glowEnabled = false;
            cfg.glossyEnabled = false;
            cfg.liquidGlass = false;
            cfg.moduleStates.put("world_glow", false);
        }
        cfg.performancePreset = light ? "Ringan" : "Seimbang";
        o.save();
        NebulaConfig.save();
    }

    public static void restore() {
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;
        NebulaConfig cfg = NebulaConfig.get();
        String[] v = cfg.perfBackup.split(";");
        if (v.length == 20) {
            try {
                o.renderDistance().set(Integer.parseInt(v[0]));
                o.simulationDistance().set(Integer.parseInt(v[1]));
                o.particles().set(ParticleStatus.valueOf(v[2]));
                o.cloudStatus().set(CloudStatus.valueOf(v[3]));
                o.entityDistanceScaling().set(Double.parseDouble(v[4]));
                o.biomeBlendRadius().set(Integer.parseInt(v[5]));
                o.entityShadows().set(Boolean.parseBoolean(v[6]));
                o.ambientOcclusion().set(Boolean.parseBoolean(v[7]));
                o.menuBackgroundBlurriness().set(Integer.parseInt(v[8]));
                o.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.valueOf(v[9]));
                o.weatherRadius().set(Integer.parseInt(v[10]));
                cfg.perfMobDistance = Integer.parseInt(v[11]);
                cfg.perfDecorDistance = Integer.parseInt(v[12]);
                cfg.perfParticleLimit = Integer.parseInt(v[13]);
                cfg.perfCosmeticLite = Boolean.parseBoolean(v[14]);
                cfg.animations = Boolean.parseBoolean(v[15]);
                cfg.glowEnabled = Boolean.parseBoolean(v[16]);
                cfg.glossyEnabled = Boolean.parseBoolean(v[17]);
                cfg.liquidGlass = Boolean.parseBoolean(v[18]);
                cfg.moduleStates.put("world_glow", Boolean.parseBoolean(v[19]));
                o.save();
            } catch (IllegalArgumentException error) {
                NebulaClient.LOGGER.warn("Setelan lama tidak bisa dibaca", error);
            }
        }
        cfg.perfBackup = "";
        cfg.performancePreset = "Custom";
        NebulaConfig.save();
    }

    private static String snapshot(Options o, NebulaConfig cfg) {
        return String.join(";",
                String.valueOf(o.renderDistance().get()), String.valueOf(o.simulationDistance().get()),
                o.particles().get().name(), o.cloudStatus().get().name(),
                String.valueOf(o.entityDistanceScaling().get()), String.valueOf(o.biomeBlendRadius().get()),
                String.valueOf(o.entityShadows().get()), String.valueOf(o.ambientOcclusion().get()),
                String.valueOf(o.menuBackgroundBlurriness().get()), o.prioritizeChunkUpdates().get().name(),
                String.valueOf(o.weatherRadius().get()),
                String.valueOf(cfg.perfMobDistance), String.valueOf(cfg.perfDecorDistance),
                String.valueOf(cfg.perfParticleLimit), String.valueOf(cfg.perfCosmeticLite),
                String.valueOf(cfg.animations), String.valueOf(cfg.glowEnabled),
                String.valueOf(cfg.glossyEnabled), String.valueOf(cfg.liquidGlass),
                String.valueOf(cfg.moduleStates.getOrDefault("world_glow", false)));
    }
}
