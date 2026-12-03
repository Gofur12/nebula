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
            // in a world: keep the game visible, just tint it (no blur shader)
            g.fillGradient(0, 0, w, h, Draw.argb(t.bgTop(), 0.60f), Draw.argb(t.bgBottom(), 0.82f));
            return;
        }
        g.fillGradient(0, 0, w, h, 0xFF000000 | t.bgTop(), 0xFF000000 | t.bgBottom());
        int big = Math.max(w, h) / 3;
        Draw.radial(g, w / 4, h / 3, big, t.accent(), 0.30f);
        Draw.radial(g, w * 3 / 4, h * 2 / 3, big, t.accent2(), 0.22f);
        Draw.stars(g, 0, 0, w, h, now, Math.max(30, w * h / 9000), 0xFFFFFF);
    }
}
