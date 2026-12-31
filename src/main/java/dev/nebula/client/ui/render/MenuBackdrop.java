package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import net.minecraft.client.gui.GuiGraphics;

/** Cosmic full-screen background used by the Nebula title screen and the skinned Minecraft menus. */
public final class MenuBackdrop {
    private MenuBackdrop() {}

    public static void draw(GuiGraphics g, int w, int h, long now, boolean inGame) {
        draw(g, w, h, now, inGame, 0f);
    }

    /**
     * Frame-time-aware entry point used by the title screen. When the previous frame
     * exceeds the configured UI budget, decorative background quality is reduced for
     * this frame only; gameplay rendering and the user's saved quality setting are untouched.
     */
    public static void draw(GuiGraphics g, int w, int h, long now, boolean inGame, float frameDeltaSeconds) {
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        boolean overBudget = c.adaptiveUi && frameDeltaSeconds > (1f / Math.max(30, c.targetUiFps)) * 1.12f;
        Draw.quality = overBudget ? Math.max(0, c.quality - 1) : c.quality;
        Draw.alpha = 1f;
        boolean light = ThemeManager.LIGHT_ID.equals(t.id());
        if (inGame) {
            if (light) {
                int top = ThemeManager.mixRgb(t.bgTop(), 0xFFFFFFFF, 0.18f);
                int bottom = ThemeManager.mixRgb(t.bgBottom(), 0xFFFFFFFF, 0.24f);
                g.fillGradient(0, 0, w, h, Draw.argb(top, 0.62f), Draw.argb(bottom, 0.72f));
                int soft = ThemeManager.mixRgb(t.accent(), 0xFFFFFF, 0.48f);
                if (Draw.quality > 0) {
                    Draw.radial(g, w / 6, h / 5, Math.max(70, Math.min(w, h) / 4), soft, 0.018f);
                    Draw.radial(g, w * 5 / 6, h * 4 / 5, Math.max(70, Math.min(w, h) / 4), t.accent2(), 0.012f);
                }
                return;
            }
            // Keep the world visible behind pause/options screens while adding restrained,
            // theme-aware depth at the edges rather than an opaque flat color wash.
            g.fillGradient(0, 0, w, h, Draw.argb(t.bgTop(), 0.34f), Draw.argb(t.bgBottom(), 0.54f));
            int glow = ThemeManager.mixRgb(t.accent(), t.accent2(), 0.38f);
            if (Draw.quality > 0) {
                Draw.radial(g, w / 6, h / 5, Math.max(80, Math.min(w, h) / 3), glow, 0.035f);
                Draw.radial(g, w * 5 / 6, h * 4 / 5, Math.max(80, Math.min(w, h) / 3), t.accent2(), 0.025f);
            }
            g.fillGradient(0, 0, w, Math.max(1, h / 10), Draw.argb(0x05020D, 0.18f), 0x0005020D);
            g.fillGradient(0, h - Math.max(1, h / 9), w, h, 0x0005020D, Draw.argb(0x05020D, 0.24f));
            return;
        }
        if (light) {
            int top = ThemeManager.mixRgb(t.bgTop(), 0xFFFFFFFF, 0.10f);
            int bottom = ThemeManager.mixRgb(t.bgBottom(), 0xFFFFFFFF, 0.16f);
            g.fillGradient(0, 0, w, h, 0xFF000000 | top, 0xFF000000 | bottom);
            int soft = ThemeManager.mixRgb(t.accent(), 0xFFFFFF, 0.56f);
            if (Draw.quality > 0) {
                Draw.radial(g, w / 5, h / 3, Math.max(70, Math.min(w, h) / 3), soft, 0.035f);
                Draw.radial(g, w * 4 / 5, h * 2 / 3, Math.max(70, Math.min(w, h) / 4), t.accent2(), 0.025f);
            }
            return;
        }
        g.fillGradient(0, 0, w, h, 0xFF000000 | t.bgTop(), 0xFF000000 | t.bgBottom());
        // Layered ambient lighting and a fine star field modernize all Minecraft menus.
        int glow = ThemeManager.mixRgb(t.accent(), t.accent2(), 0.32f);
        if (Draw.quality > 0) {
            Draw.radial(g, w / 5, h / 3, Math.max(90, Math.min(w, h) / 2), glow, 0.18f);
            Draw.radial(g, w * 4 / 5, h * 2 / 3, Math.max(80, Math.min(w, h) / 3), t.accent2(), 0.11f);
        }
        // Slow, continuous nebula drift. The animation is evaluated on every render call,
        // so motion follows the actual client frame rate instead of stepping through a short GIF.
        // Long independent cycles (roughly 150–260 seconds) keep the scene calm and avoid
        // an obvious repeating beat while remaining smooth at high refresh rates.
        // The backdrop toggle controls motion, not just the glass layer.
        long backdropTime = c.liquidBackdrop ? now : 0L;
        double seconds = backdropTime * 0.001;
        double a = seconds * (Math.PI * 2.0 / 210.0);
        double b = seconds * (Math.PI * 2.0 / 165.0) + 1.7;
        double d = seconds * (Math.PI * 2.0 / 255.0) + 3.1;
        float pulse = 0.975f + 0.025f * (float) Math.sin(seconds * (Math.PI * 2.0 / 48.0));
        int violet = ThemeManager.mixRgb(t.accent(), 0x8A45FF, 0.42f);
        int blue = ThemeManager.mixRgb(t.accent2(), 0x392A9B, 0.48f);
        int magenta = ThemeManager.mixRgb(0xD52CFF, t.accent(), 0.28f);
        int radius = Math.max(100, Math.min(w, h));
        Draw.radial(g,
                (int) (w * 0.34 + Math.sin(a) * w * 0.055),
                (int) (h * 0.38 + Math.cos(a * 0.83) * h * 0.07),
                (int) (radius * 0.58), violet, 0.115f * pulse);
        Draw.radial(g,
                (int) (w * 0.72 + Math.cos(b) * w * 0.045),
                (int) (h * 0.57 + Math.sin(b * 0.76) * h * 0.065),
                (int) (radius * 0.43), blue, 0.105f);
        Draw.radial(g,
                (int) (w * 0.53 + Math.sin(d) * w * 0.035),
                (int) (h * 0.48 + Math.cos(d * 0.91) * h * 0.045),
                (int) (radius * 0.34), magenta, 0.075f);
        Draw.radial(g,
                (int) (w * 0.19 + Math.cos(a * 0.67) * w * 0.04),
                (int) (h * 0.78 + Math.sin(a * 0.67) * h * 0.035),
                (int) (radius * 0.29), t.accent2(), 0.065f);
        // Three parallax depth layers: sparse distant stars, a denser middle field,
        // and a restrained foreground layer. The count is bounded for mobile GPUs.
        int areaBudget = Math.max(24, Math.min(120, w * h / 14000));
        Draw.starsLayer(g, 0, 0, w, h, backdropTime, areaBudget / 3, 0xA99BC7, 0.42f, 11L);
        Draw.starsLayer(g, 0, 0, w, h, backdropTime, areaBudget / 2, 0xD9D0FF, 0.82f, 23L);
        Draw.starsLayer(g, 0, 0, w, h, backdropTime, areaBudget / 3, 0xF1E8FF, 1.45f, 37L);

        // Fine drifting dust is intentionally sparse; it adds depth without a costly
        // full-screen shader or a second world renderer on mobile.
        if (Draw.quality >= 2) {
            double dustPhase = seconds * 0.12;
            int dustX = (int) (w * (0.50 + Math.sin(dustPhase) * 0.12));
            int dustY = (int) (h * (0.52 + Math.cos(dustPhase * 0.73) * 0.10));
            Draw.radial(g, dustX, dustY, Math.max(24, radius / 9), 0xB99CFF, 0.035f);
        }
        g.fillGradient(0, 0, w, Math.max(1, h / 8), Draw.argb(0x05020D, 0.34f), 0x0005020D);
        g.fillGradient(0, h - Math.max(1, h / 7), w, h, 0x0005020D, Draw.argb(0x05020D, 0.42f));
    }
}
