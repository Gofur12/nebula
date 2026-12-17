package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import net.minecraft.client.gui.GuiGraphics;

/** Cosmic full-screen background used by the Nebula title screen and the skinned Minecraft menus. */
public final class MenuBackdrop {
    private MenuBackdrop() {}

    public static void draw(GuiGraphics g, int w, int h, long now, boolean inGame) {
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        Draw.quality = c.quality;
        Draw.alpha = 1f;
        if (inGame) {
            // Keep the world visible behind pause/options screens while adding restrained,
            // theme-aware depth at the edges rather than an opaque flat color wash.
            g.fillGradient(0, 0, w, h, Draw.argb(t.bgTop(), 0.34f), Draw.argb(t.bgBottom(), 0.54f));
            int glow = ThemeManager.mixRgb(t.accent(), t.accent2(), 0.38f);
            if (Draw.quality > 0) {
                Draw.radial(g, w / 6, h / 5, Math.max(80, Math.min(w, h) / 3), glow, 0.10f);
                Draw.radial(g, w * 5 / 6, h * 4 / 5, Math.max(80, Math.min(w, h) / 3), t.accent2(), 0.08f);
            }
            g.fillGradient(0, 0, w, Math.max(1, h / 10), Draw.argb(0x05020D, 0.18f), 0x0005020D);
            g.fillGradient(0, h - Math.max(1, h / 9), w, h, 0x0005020D, Draw.argb(0x05020D, 0.24f));
            return;
        }
        g.fillGradient(0, 0, w, h, 0xFF000000 | t.bgTop(), 0xFF000000 | t.bgBottom());
        // Layered ambient lighting and a fine star field modernize all Minecraft menus.
        int glow = ThemeManager.mixRgb(t.accent(), t.accent2(), 0.32f);
        if (Draw.quality > 0) {
            Draw.radial(g, w / 5, h / 3, Math.max(90, Math.min(w, h) / 2), glow, 0.18f);
            Draw.radial(g, w * 4 / 5, h * 2 / 3, Math.max(80, Math.min(w, h) / 3), t.accent2(), 0.11f);
        }
        // Build depth from several broad, low-opacity nebula layers instead of a single flat wash.
        float pulse = 0.92f + 0.08f * (float) Math.sin(now * 0.00022);
        int violet = ThemeManager.mixRgb(t.accent(), 0x8A45FF, 0.42f);
        int blue = ThemeManager.mixRgb(t.accent2(), 0x392A9B, 0.48f);
        Draw.radial(g, w * 2 / 5, h * 2 / 5, Math.max(110, Math.min(w, h) * 0.58f), violet, 0.11f * pulse);
        Draw.radial(g, w * 3 / 4, h * 3 / 5, Math.max(90, Math.min(w, h) * 0.40f), blue, 0.10f);
        Draw.radial(g, w / 5, h * 4 / 5, Math.max(70, Math.min(w, h) * 0.30f), t.accent2(), 0.08f);
        Draw.stars(g, 0, 0, w, h, now, Math.max(45, Math.min(150, w * h / 9000)), 0xD9D0FF);
        g.fillGradient(0, 0, w, Math.max(1, h / 8), Draw.argb(0x05020D, 0.34f), 0x0005020D);
        g.fillGradient(0, h - Math.max(1, h / 7), w, h, 0x0005020D, Draw.argb(0x05020D, 0.42f));
    }
}
