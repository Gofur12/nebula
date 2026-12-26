package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Animated Liquid Glass surface treatment shared by Nebula's UI renderer.
 *
 * This pass adds time-varying specular flow, a soft secondary reflection and
 * a subtly breathing edge map without allocating frame buffers or per-frame objects.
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

        NebulaConfig cfg = NebulaConfig.get();
        // Monotonic clock avoids wall-clock jumps; animation speed remains user-adjustable.
        double speed = Math.max(0.25, Math.min(2.0, cfg.animSpeed / 100.0));
        // The animation switch freezes the glass at a calm midpoint instead of leaving
        // decorative motion running after the user disables UI animations.
        long now = cfg.animations ? (long) ((System.nanoTime() / 1_000_000.0) * speed) : 0L;
        float phase = (now % 5200L) / 5200.0f;
        float pulse = cfg.animations ? 0.5f + 0.5f * (float) Math.sin(now / 1450.0) : 0.5f;
        int sweepWidth = Math.max(12, Math.min(w / (quality == 1 ? 5 : 4), 72));
        int sweepX = x + radius + Math.round((w - radius * 2 - sweepWidth) * phase);

        // Moving specular ribbon: a narrow bright core with a wider, softer halo.
        Draw.roundGradient(g, sweepX - 5, y + 2, sweepWidth + 10, 5,
                Math.max(2, radius / 3),
                Draw.argb(0xFFFFFF, 0.018f * strength),
                Draw.argb(0xFFFFFF, 0.105f * strength * pulse));
        Draw.roundGradient(g, sweepX, y + 3, sweepWidth, 1, 1,
                Draw.argb(0xFFFFFF, 0.02f * strength),
                Draw.argb(0xFFFFFF, 0.22f * strength * pulse));

        // Secondary chromatic reflection near the lower edge.
        int lowerY = y + h - Math.max(5, h / 9);
        Draw.roundGradient(g, x + radius, lowerY, Math.max(1, w - radius * 2), 2, 1,
                Draw.argb(accent, 0.006f * strength),
                Draw.argb(accent, 0.035f * strength * (0.65f + pulse * 0.35f)));

        float distortion = cfg.glassDistortion / 100.0f;
        float chromatic = cfg.glassChromatic / 100.0f;

        // Chromatic edge dispersion: subtle violet/cyan fringes, no framebuffer copy.
        if (chromatic > 0.001f) {
            int fringe = Math.max(1, Math.min(3, Math.round(1 + chromatic * 2)));
            int ca = Math.round((0.035f + 0.13f * chromatic) * strength * 255f);
            edgeSegment(g, x + radius, y + 1, x + w - radius, y + 1 + fringe, (ca << 24) | 0xB98CFF);
            edgeSegment(g, x + radius, y + h - 2, x + w - radius, y + h - 2 - fringe, (ca << 24) | 0x69DFFF);
            if (quality >= 2) {
                edgeSegment(g, x + 1, y + radius, x + 1 + fringe, y + h - radius, (Math.round(ca * 0.65f) << 24) | 0xB98CFF);
                edgeSegment(g, x + w - 2, y + radius, x + w - 2 - fringe, y + h - radius, (Math.round(ca * 0.65f) << 24) | 0x69DFFF);
            }
        }

        // Animated edge map. Distortion controls displacement amplitude.
        int segments = quality == 1 ? 6 : 12;
        int usable = Math.max(1, w - radius * 2);
        float wave = (float) (now / 310.0);
        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            int sx0 = x + radius + Math.round(usable * t0);
            int sx1 = x + radius + Math.round(usable * t1);
            float envelope = (float) Math.sin(Math.PI * t0) * (0.45f + pulse * 0.55f);
            int dy = Math.round((float) Math.sin(wave + t0 * Math.PI * 3.0) * envelope * distortion * 3.0f);
            int alpha = Math.round((0.075f + 0.075f * pulse) * strength * (0.35f + distortion * 0.65f) * 255f);
            int color = (alpha << 24) | 0xFFFFFF;
            edgeSegment(g, sx0, y + 1 + dy, sx1, y + 1 + dy, color);
        }

        if (quality >= 2) {
            // A faint moving caustic glint on the right bevel.
            float sidePulse = 0.5f + 0.5f * (float) Math.sin(now / 980.0 + 1.4);
            int sideAlpha = Math.round(0.10f * strength * sidePulse * 255f);
            edgeSegment(g, x + w - 2, y + radius, x + w - 2, y + h - radius,
                    (sideAlpha << 24) | 0xFFFFFF);
        }
    }
}
