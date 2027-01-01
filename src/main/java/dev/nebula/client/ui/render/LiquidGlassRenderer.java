package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Lightweight Liquid Glass surface treatment shared by Nebula's UI renderer.
 *
 * Medium draws a static tinted rim; High adds one moving highlight. No frame buffers.
 * It is intentionally cheap enough for Android; true scene refraction requires
 * a later framebuffer/shader composite pass and is not faked as a completed feature.
 */
public final class LiquidGlassRenderer {
    private LiquidGlassRenderer() {}

    /**
     * Glass highlights are short, almost-axis-aligned strokes. Render each as one
     * native fill instead of stepping through every pixel and issuing hundreds of
     * tiny draw calls per panel per frame.
     */
    private static void edgeSegment(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int left = Math.min(x0, x1);
        int top = Math.min(y0, y1);
        int right = Math.max(x0, x1) + 1;
        int bottom = Math.max(y0, y1) + 1;
        g.fill(left, top, right, bottom, Draw.col(color));
    }

    public static void overlay(GuiGraphics g, int x, int y, int w, int h, int radius,
                               int quality, int accent, float strength) {
        if (w < 12 || h < 10 || strength <= 0.001f || quality <= 0) return;

        // Elemen kecil (tombol, baris daftar) tidak diberi kilau: jumlahnya banyak per layar.
        if ((long) w * h < (quality == 1 ? 6000 : 2500)) return;

        NebulaConfig cfg = NebulaConfig.get();
        float chromatic = cfg.glassChromatic / 100.0f;
        // Tepi ungu/cyan statis, dua perintah gambar saja.
        if (chromatic > 0.001f) {
            int ca = Math.max(0, Math.min(255, Math.round((0.035f + 0.13f * chromatic) * strength * 255f)));
            int rim = Draw.lerp(0xFFB98CFF, 0xFF000000 | (accent & 0xFFFFFF), 0.55f) & 0xFFFFFF;
            edgeSegment(g, x + radius, y + 1, x + w - radius, y + 1, (ca << 24) | rim);
            edgeSegment(g, x + radius, y + h - 2, x + w - radius, y + h - 2, (ca << 24) | 0x69DFFF);
        }
        if (quality < 2) return;

        // High: satu pita kilau yang bergerak.
        double speed = Math.max(0.25, Math.min(2.0, cfg.animSpeed / 100.0));
        long now = cfg.animations ? (long) ((System.nanoTime() / 1_000_000.0) * speed) : 0L;
        float phase = (now % 5200L) / 5200.0f;
        float pulse = cfg.animations ? 0.5f + 0.5f * (float) Math.sin(now / 1450.0) : 0.5f;
        int sweepWidth = Math.max(1, Math.min(Math.max(12, w / 4), Math.min(72, w - 2 * Math.max(0, radius))));
        if (w - 2 * radius < 2) return;
        int sweepX = x + radius + Math.round((w - radius * 2 - sweepWidth) * phase);
        edgeSegment(g, sweepX, y + 2, sweepX + sweepWidth, y + 2,
                Draw.argb(0xFFFFFF, 0.20f * strength * pulse));
    }
}
