package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.server.level.ParticleStatus;

import java.util.ArrayDeque;
import java.util.Deque;

/** Performance profile UI and live metrics that can be read safely from the client runtime. */
public final class PerformancePage {
    private static final Deque<Integer> FPS_SAMPLES = new ArrayDeque<>();
    private static long lastSampleAt;
    private static boolean videoOptionsDirty;

    private PerformancePage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:performance";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig cfg = ui.cfg;
        sampleFps(ui.now);

        cy = ui.section("Performance presets", px, cy, pw);
        String[] presets = {"Potato", "Low", "Balanced", "High FPS", "Ultra Performance", "Custom"};
        int gap = 4, cols = 3, bw = (pw - gap * 2) / cols;
        for (int i = 0; i < presets.length; i++) {
            String preset = presets[i];
            int bx = px + (i % cols) * (bw + gap);
            int by = cy + (i / cols) * 22;
            if (ui.button("perf:preset:" + preset, bx, by, bw, 19, preset,
                    preset.equalsIgnoreCase(cfg.performancePreset))) {
                applyPreset(cfg, preset);
                if (cfg.autoSave) NebulaConfig.save();
                st.toast(preset + " preset applied", false);
            }
        }
        cy += 48;

        cy = ui.section("Distance", px, cy, pw);
        cy = slider(ui, "perf:render", "Render Distance", px, cy, pw,
                cfg.renderDistance, 2, 32, " chunks", v -> {
                    cfg.renderDistance = v;
                    updateDistances(cfg);
                });
        cy = slider(ui, "perf:simulation", "Simulation Distance", px, cy, pw,
                cfg.simulationDistance, 5, 32, " chunks", v -> {
                    cfg.simulationDistance = v;
                    updateDistances(cfg);
                });
        ui.text("Default render distance: 3 chunks", px + 3, cy, Draw.argb(Ui.DIM & 0xFFFFFF, 0.78f));
        cy += ui.th() + 2;
        cy = ui.paragraph("These values update Minecraft video settings immediately. A multiplayer server can limit the effective render distance.",
                px + 2, cy, pw - 4, Draw.argb(Ui.DIM & 0xFFFFFF, 0.70f));
        cy += 6;

        cy = ui.section("Adaptive interface", px, cy, pw);
        ui.text("Adaptive effects for " + cfg.targetUiFps + " FPS", px + 3, cy + 2, Ui.TEXT);
        cfg.adaptiveUi = ui.toggle("perf:adaptive", px + pw - 28, cy, cfg.adaptiveUi);
        cy += 19;
        cy = slider(ui, "perf:target", "UI FPS Target", px, cy, pw,
                cfg.targetUiFps, 30, 144, " FPS", v -> cfg.targetUiFps = v);
        cy = ui.paragraph("This reduces Nebula interface decoration when frame time exceeds the target. It does not change Minecraft world rendering or guarantee a target FPS.",
                px + 2, cy, pw - 4, Draw.argb(Ui.DIM & 0xFFFFFF, 0.76f));
        cy += 6;

        cy = ui.section("Performance monitor", px, cy, pw);
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long allocated = rt.totalMemory() / (1024L * 1024L);
        int currentFps = Minecraft.getInstance().getFps();
        int min = FPS_SAMPLES.stream().mapToInt(Integer::intValue).min().orElse(currentFps);
        int max = FPS_SAMPLES.stream().mapToInt(Integer::intValue).max().orElse(currentFps);
        int avg = (int) Math.round(FPS_SAMPLES.stream().mapToInt(Integer::intValue).average().orElse(currentFps));

        cy = metricRow(ui, px, cy, pw, "Current FPS", currentFps + "");
        cy = metricRow(ui, px, cy, pw, "Average FPS", avg + "");
        cy = metricRow(ui, px, cy, pw, "Minimum / Maximum", min + " / " + max);
        cy = metricRow(ui, px, cy, pw, "RAM Usage", used + " MB");
        cy = metricRow(ui, px, cy, pw, "Allocated Memory", allocated + " MB");
        cy = metricRow(ui, px, cy, pw, "CPU Threads", rt.availableProcessors() + "");
        cy = metricRow(ui, px, cy, pw, "CPU Architecture", System.getProperty("os.arch", "Unknown"));
        Minecraft mc = Minecraft.getInstance();
        String entities = mc.level == null ? "—" : String.valueOf(mc.level.getEntityCount());
        String chunks = mc.level == null ? "—" : String.valueOf(mc.level.getChunkSource().getLoadedChunksCount());
        int liveRender = mc.options == null ? cfg.renderDistance : mc.options.renderDistance().get();
        int liveSimulation = mc.options == null ? cfg.simulationDistance : mc.options.simulationDistance().get();
        cy = metricRow(ui, px, cy, pw, "Loaded Entities", entities);
        cy = metricRow(ui, px, cy, pw, "Loaded Chunks", chunks);
        cy = metricRow(ui, px, cy, pw, "Render / Simulation", liveRender + " / " + liveSimulation + " chunks");
        cy = metricRow(ui, px, cy, pw, "Maximum JVM RAM", (rt.maxMemory() / (1024L * 1024L)) + " MB");
        long gcCount = java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0L, bean.getCollectionCount())).sum();
        long gcTime = java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0L, bean.getCollectionTime())).sum();
        cy = metricRow(ui, px, cy, pw, "GC Collections", gcCount + "");
        cy = metricRow(ui, px, cy, pw, "GC Time", gcTime + " ms");

        cy += 6;
        cy = ui.section("Optimization flags", px, cy, pw);
        cy = ModulePage.renderEmbedded(ui, st, dev.nebula.client.ui.Page.PERFORMANCE, px, cy, pw, h);
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static void sampleFps(long now) {
        if (now - lastSampleAt < 250) return;
        lastSampleAt = now;
        FPS_SAMPLES.addLast(Minecraft.getInstance().getFps());
        while (FPS_SAMPLES.size() > 40) FPS_SAMPLES.removeFirst();
    }

    private static void applyPreset(NebulaConfig cfg, String preset) {
        cfg.performancePreset = preset;
        Minecraft mc = Minecraft.getInstance();
        switch (preset) {
            case "Potato" -> {
                cfg.quality = 0;
                cfg.renderDistance = 3;
                cfg.simulationDistance = 5;
                cfg.animations = false;
                cfg.glowEnabled = false;
                cfg.glossyEnabled = false;
                cfg.liquidGlass = false;
                cfg.adaptiveUi = true;
                cfg.targetUiFps = 45;
                applyVideoQuality(mc, ParticleStatus.MINIMAL, CloudStatus.OFF, GraphicsPreset.FAST, 0.55, 0);
            }
            case "Low" -> {
                cfg.quality = 0;
                cfg.renderDistance = 4;
                cfg.simulationDistance = 5;
                cfg.adaptiveUi = true;
                cfg.targetUiFps = 50;
                applyVideoQuality(mc, ParticleStatus.MINIMAL, CloudStatus.OFF, GraphicsPreset.FAST, 0.65, 0);
            }
            case "Balanced" -> {
                cfg.quality = 1;
                cfg.renderDistance = 6;
                cfg.simulationDistance = 6;
                cfg.animations = true;
                cfg.glowEnabled = true;
                cfg.glossyEnabled = true;
                cfg.liquidGlass = true;
                cfg.adaptiveUi = true;
                cfg.targetUiFps = 60;
                applyVideoQuality(mc, ParticleStatus.ALL, CloudStatus.FANCY, GraphicsPreset.FANCY, 0.80, 2);
            }
            case "High FPS" -> {
                cfg.quality = 1;
                cfg.renderDistance = 5;
                cfg.simulationDistance = 5;
                cfg.adaptiveUi = true;
                cfg.targetUiFps = 60;
                applyVideoQuality(mc, ParticleStatus.MINIMAL, CloudStatus.OFF, GraphicsPreset.FAST, 0.70, 0);
            }
            case "Ultra Performance" -> {
                // Aggressive profile: reduce chunk work, particles, clouds, entity
                // rendering distance, biome blending and every expensive Nebula UI layer.
                cfg.quality = 0;
                cfg.renderDistance = 2;
                cfg.simulationDistance = 5;
                cfg.animations = false;
                cfg.glowEnabled = false;
                cfg.glossyEnabled = false;
                cfg.liquidGlass = false;
                cfg.glow = 0;
                cfg.blur = 0;
                cfg.adaptiveUi = true;
                cfg.targetUiFps = 60;
                applyVideoQuality(mc, ParticleStatus.MINIMAL, CloudStatus.OFF, GraphicsPreset.FAST, 0.50, 0);
            }
            default -> { return; }
        }
        applyDistances(cfg);
        if (mc != null && mc.options != null) mc.options.save();
    }

    /** Applies real vanilla video options; Nebula quality alone only affects its own UI. */
    private static void applyVideoQuality(Minecraft mc, ParticleStatus particles,
                                          CloudStatus clouds, GraphicsPreset graphics,
                                          double entityDistance, int biomeBlendRadius) {
        if (mc == null || mc.options == null) return;
        // Always set every managed option so switching back from Ultra restores quality.
        mc.options.particles().set(particles);
        mc.options.cloudStatus().set(clouds);
        mc.options.applyGraphicsPreset(graphics);
        mc.options.entityDistanceScaling().set(entityDistance);
        mc.options.biomeBlendRadius().set(biomeBlendRadius);
    }

    /** Applies the saved distances to the vanilla Minecraft client options. */
    public static void applyDistances(NebulaConfig cfg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        updateDistances(cfg);
        saveVideoOptions();
    }

    /** Updates live video options during slider movement without writing options.txt each frame. */
    private static void updateDistances(NebulaConfig cfg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        int render = Math.max(2, Math.min(32, cfg.renderDistance));
        int simulation = Math.max(5, Math.min(32, cfg.simulationDistance));
        if (mc.options.renderDistance().get() != render) {
            mc.options.renderDistance().set(render);
            videoOptionsDirty = true;
        }
        if (mc.options.simulationDistance().get() != simulation) {
            mc.options.simulationDistance().set(simulation);
            videoOptionsDirty = true;
        }
    }

    /** Called on slider release so the vanilla options file is only written once per drag. */
    public static void saveVideoOptions() {
        Minecraft mc = Minecraft.getInstance();
        if (videoOptionsDirty && mc != null && mc.options != null) {
            mc.options.save();
            videoOptionsDirty = false;
        }
    }

    private interface IntSink { void accept(int value); }
    private static int slider(Ui ui, String id, String label, int x, int y, int w,
                              int value, int min, int max, String suffix, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int v = ui.slider(id, x + 4, y + 15, w - 54, value, min, max);
        ui.textRight(v + suffix, x + w - 3, y + 16, Ui.DIM);
        if (v != value) sink.accept(v);
        return y + 31;
    }

    private static int metricRow(Ui ui, int x, int y, int w, String label, String value) {
        ui.text(label, x + 3, y, Ui.DIM);
        ui.textRight(ui.fit(value, w / 2), x + w - 3, y, Ui.TEXT);
        Draw.rect(ui.g, x + 2, y + ui.th() + 2, w - 4, 1, Draw.argb(0xFFFFFF, 0.055f));
        return y + ui.th() + 7;
    }
}
