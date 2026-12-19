package dev.nebula.client.ui.render;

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

    public static void overlay(GuiGraphics g, int x, int y, int w, int h, int radius,
                               int quality, int accent, float strength) {
        if (w < 12 || h < 10 || strength <= 0.001f || quality <= 0) return;
        // Bound the decorative pass to the mobile-friendly medium tier.
        quality = Math.min(2, quality);

        long now = System.currentTimeMillis();
        float phase = (now % 5200L) / 5200.0f;
        float pulse = 0.5f + 0.5f * (float) Math.sin(now / 1450.0);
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

        // Animated edge map. The low-amplitude wave catches light as the surface moves.
        int segments = quality == 1 ? 6 : 12;
        int usable = Math.max(1, w - radius * 2);
        float wave = (float) (now / 310.0);
        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            int sx0 = x + radius + Math.round(usable * t0);
            int sx1 = x + radius + Math.round(usable * t1);
            float envelope = (float) Math.sin(Math.PI * t0) * (0.45f + pulse * 0.55f);
            int dy = Math.round((float) Math.sin(wave + t0 * Math.PI * 3.0) * envelope);
            int alpha = Math.round((0.075f + 0.075f * pulse) * strength * 255f);
            int color = (alpha << 24) | 0xFFFFFF;
            Draw.line(g, sx0, y + 1 + dy, sx1, y + 1 + dy, color);
        }

        if (quality >= 2) {
            // A faint moving caustic glint on the right bevel.
            float sidePulse = 0.5f + 0.5f * (float) Math.sin(now / 980.0 + 1.4);
            int sideAlpha = Math.round(0.10f * strength * sidePulse * 255f);
            Draw.line(g, x + w - 2, y + radius, x + w - 2, y + h - radius,
                    (sideAlpha << 24) | 0xFFFFFF);
        }
    }
}
