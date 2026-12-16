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

    /** Plain text buttons and cycle controls use the Nebula glass treatment. */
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
            Draw.glassRound(g, x, y, bw, bh, r, Draw.argb(t.bgTop(), act ? 0.62f : 0.44f));
            Draw.roundGradient(g, x + 1, y + 1, Math.max(1, bw - 2), Math.max(1, bh / 2), Math.max(1, r - 1),
                    Draw.argb(0xFFFFFF, hov ? 0.18f : 0.10f), Draw.argb(0xFFFFFF, 0f));
        } else {
            Draw.roundGradient(g, x, y, bw, bh, r,
                    Draw.argb(ThemeManager.mixRgb(t.bgTop(), 0xFFFFFF, 0.08f), 0.96f),
                    0xFF000000 | ThemeManager.mixRgb(t.bgBottom(), 0x090611, 0.30f));
        }
        if (hov) {
            Draw.glow(g, x, y, bw, bh, r, t.accent(), 0.38f * c.glow / 100f);
            Draw.round(g, x, y, bw, bh, r, Draw.argb(t.accent(), 0.18f));
        }
        if (c.liquidGlass) Draw.glassOutline(g, x, y, bw, bh, r, Draw.argb(0xFFFFFF, hov ? 0.62f : act ? 0.36f : 0.20f));
        else Draw.outline(g, x, y, bw, bh, r, Draw.argb(t.accent(), hov ? 0.95f : act ? 0.35f : 0.15f));
        Draw.outline(g, x + 1, y + 1, Math.max(1, bw - 2), Math.max(1, bh - 2), Math.max(1, r - 1),
                Draw.argb(t.accent(), hov ? 0.38f : 0.12f));
        String raw = w.getMessage().getString();
        var font = Minecraft.getInstance().font;
        int maxTextWidth = Math.max(0, bw - 16);
        String shown = raw;
        while (!shown.isEmpty() && font.width(FontManager.styled(shown)) > maxTextWidth) {
            shown = shown.substring(0, shown.length() - 1);
        }
        if (!shown.equals(raw) && maxTextWidth >= font.width("…")) shown += "…";
        Component label = FontManager.styled(shown);
        int tw = font.width(label);
        // Clip to the widget bounds as a final guard against long translated labels.
        g.enableScissor(x + 6, y, x + bw - 6, y + bh);
        try {
            g.drawString(font, label, x + (bw - tw) / 2, y + (bh - font.lineHeight) / 2,
                    Draw.col(act ? 0xFFF4EEFF : 0xFF7F7396), false);
        } finally {
            g.disableScissor();
        }
    }
}
