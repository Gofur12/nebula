package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.NebulaTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Restyles Minecraft's own menus (background + plain buttons) in the Nebula look. */
public final class MenuSkin {
    private MenuSkin() {}

    public static boolean active(Screen s) {
        return NebulaConfig.get().menuSkin && !(s instanceof NebulaScreen) && !(s instanceof NebulaTitleScreen);
    }

    /** Only plain text buttons are replaced; icon buttons, checkboxes and sliders stay vanilla. */
    public static boolean skinButton(AbstractWidget w) {
        if (!NebulaConfig.get().menuSkin) return false;
        if (!(w instanceof Button) && !(w instanceof CycleButton)) return false;
        Screen s = Minecraft.getInstance().screen;
        if (s == null || !active(s)) return false;
        return !w.getMessage().getString().isEmpty();
    }

    public static void drawButton(GuiGraphics g, AbstractWidget w, int mouseX, int mouseY) {
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        Draw.quality = c.quality;
        Draw.alpha = 1f;
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean act = w.isActive();
        boolean hov = act && (w.isFocused() || (mouseX >= x && mouseX < x + bw && mouseY >= y && mouseY < y + bh));
        int r = Math.min(6, bh / 2);
        if (c.liquidGlass) {
            Draw.round(g, x, y, bw, bh, r, Draw.argb(0xFFFFFF, act ? 0.07f : 0.03f));
        } else {
            Draw.round(g, x, y, bw, bh, r, 0xFF000000 | ThemeManager.mixRgb(t.bgTop(), 0x2B2150, 0.35f));
        }
        if (hov) {
            Draw.glow(g, x, y, bw, bh, r, t.accent(), 0.35f * c.glow / 100f);
            Draw.round(g, x, y, bw, bh, r, Draw.argb(t.accent(), 0.20f));
        }
        Draw.outline(g, x, y, bw, bh, r, Draw.argb(t.accent(), hov ? 0.95f : act ? 0.35f : 0.15f));
        Component label = FontManager.styled(w.getMessage().getString());
        var font = Minecraft.getInstance().font;
        int tw = font.width(label);
        g.drawString(font, label, x + (bw - tw) / 2, y + (bh - font.lineHeight) / 2,
                Draw.col(act ? 0xFFF4EEFF : 0xFF7F7396), false);
    }
}
