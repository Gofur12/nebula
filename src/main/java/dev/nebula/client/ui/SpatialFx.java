package dev.nebula.client.ui;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Efek spatial untuk layar Nebula (client, music, stream bridge) dan semua container.
 * Konten tidak digeser setelah animasi buka selesai, jadi posisi klik/slot tetap pas.
 */
public final class SpatialFx {

    private static final Map<Screen, Long> OPENED = new WeakHashMap<>();
    private static final float OPEN_MS = 320f;
    private static float px, py;

    private SpatialFx() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!applies(screen)) return;
            OPENED.putIfAbsent(screen, System.currentTimeMillis());

            boolean[] active = {false}; // dikunci per frame supaya push/pop selalu berpasangan
            ScreenEvents.beforeRender(screen).register((s, g, mx, my, delta) -> {
                // Di dalam dunia, WorldGui yang menangani efek; efek datar hanya untuk menu utama.
                active[0] = NebulaConfig.get().spatialGui && client.level == null;
                if (!active[0]) return;
                float t = progress(s);
                float zoom = 0.93f + 0.07f * t;
                g.pose().pushMatrix();
                g.pose().translate(s.width / 2f, s.height / 2f + (1 - t) * 14f);
                g.pose().scale(zoom, zoom);
                g.pose().translate(-s.width / 2f, -s.height / 2f);
            });

            ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                if (!active[0]) return;
                g.pose().popMatrix();
                overlay(g, s.width, s.height, mx, my);
            });
        });
    }

    private static boolean applies(Screen screen) {
        if (screen instanceof SpatialScreen) return false; // sudah punya efek sendiri
        return screen instanceof AbstractContainerScreen<?>
                || screen.getClass().getName().startsWith("dev.nebula");
    }

    private static float progress(Screen screen) {
        if (!NebulaConfig.get().animations) return 1f;
        long start = OPENED.getOrDefault(screen, 0L);
        float t = Math.min(1f, (System.currentTimeMillis() - start) / OPEN_MS);
        float inv = 1 - t;
        return 1 - inv * inv * inv; // ease-out cubic
    }

    private static void overlay(GuiGraphics g, int w, int h, int mx, int my) {
        NebulaConfig cfg = NebulaConfig.get();
        var theme = ThemeManager.current();
        if (cfg.animations) {
            px += ((mx / (float) w - 0.5f) - px) * 0.08f;
            py += ((my / (float) h - 0.5f) - py) * 0.08f;
        }

        // kedalaman: tepi layar lebih gelap
        for (int i = 0; i < 10; i++) {
            int c = (10 - i) * 7 << 24;
            g.fill(i * 2, 0, i * 2 + 2, h, c);
            g.fill(w - i * 2 - 2, 0, w - i * 2, h, c);
        }

        if (!cfg.glowEnabled) return;
        float time = cfg.animations ? (System.currentTimeMillis() % 1_000_000L) / 1000f : 0f;

        // partikel tiga lapis, hanya di pinggir supaya teks tidak tertutup
        for (int i = 0; i < 18; i++) {
            int depth = 1 + i % 3;
            int side = i % 2 == 0 ? 1 : -1;
            float edge = 6 + (i * 37 % 40);
            float x = (side > 0 ? edge : w - edge) - px * depth * 12;
            float y = (i * 71 % h + h - (time * depth * 4) % h) % h - py * depth * 8;
            int rgb = i % 2 == 0 ? theme.accent() : theme.accent2();
            int r = depth;
            Draw.circle(g, Math.round(x), Math.round(y), r + 2, 0x18000000 | (rgb & 0xFFFFFF));
            Draw.circle(g, Math.round(x), Math.round(y), r, 0x66000000 | (rgb & 0xFFFFFF));
        }

        // garis cahaya kaca di atas dan bawah, mengikuti posisi pointer
        int cx = Math.round(w / 2f + px * w * 0.6f);
        for (int i = 0; i < 4; i++) {
            int half = w / 4 - i * w / 20;
            g.fill(cx - half, 0, cx + half, 2, 0x22000000 | (theme.accent() & 0xFFFFFF));
            g.fill(w - cx - half, h - 2, w - cx + half, h, 0x22000000 | (theme.accent2() & 0xFFFFFF));
        }
    }
}
