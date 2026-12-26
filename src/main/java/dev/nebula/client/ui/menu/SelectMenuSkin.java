package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

/** Tombol, kartu daftar, dan kotak cari dengan gaya yang sama seperti UI client. */
public final class SelectMenuSkin {
    private static final Ui ui = new Ui();

    private SelectMenuSkin() {}

    /** Satu permukaan kaca: dipakai tombol, kartu, dan kotak cari. */
    private static void surface(GuiGraphics g, int x, int y, int w, int h, float strength, boolean edge) {
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        int oldQuality = Draw.quality;
        float oldAlpha = Draw.alpha;
        Draw.quality = c.quality;
        Draw.alpha = 1f;
        int r = Math.min(ui.shapeRadius(8), h / 2);
        if (c.liquidGlass) Draw.glassRound(g, x, y, w, h, r, Draw.argb(t.bgTop(), 0.34f));
        Draw.roundGradient(g, x, y, w, h, r,
                Draw.argb(t.accent(), 0.10f + 0.24f * strength),
                Draw.argb(t.accent2(), 0.06f + 0.16f * strength));
        if (edge && c.glowEnabled) Draw.glow(g, x, y, w, h, r, t.accent(), 0.22f * c.glow / 100f);
        Draw.outline(g, x, y, w, h, r, edge ? Draw.argb(t.accent2(), 0.90f) : Draw.argb(0xFFFFFF, 0.18f));
        Draw.alpha = oldAlpha;
        Draw.quality = oldQuality;
    }

    public static void button(GuiGraphics g, AbstractWidget w, int mouseX, int mouseY) {
        boolean active = w.isActive();
        boolean hover = active && (w.isFocused() || mouseX >= w.getX() && mouseX < w.getX() + w.getWidth()
                && mouseY >= w.getY() && mouseY < w.getY() + w.getHeight());
        surface(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), hover ? 1f : active ? 0.4f : 0f, hover);
        var font = Minecraft.getInstance().font;
        var label = FontManager.styled(MenuSkin.fitLabel(w.getMessage().getString(), font, w.getWidth() - 8));
        g.drawString(font, label, w.getX() + (w.getWidth() - font.width(label)) / 2,
                w.getY() + (w.getHeight() - font.lineHeight) / 2 + 1,
                active ? Ui.TEXT : Ui.DIM, false);
    }

    /** Kartu di belakang tiap dunia / server. */
    public static void rows(GuiGraphics g, AbstractSelectionList<?> list) {
        g.enableScissor(list.getX(), list.getY(), list.getX() + list.getWidth(), list.getY() + list.getHeight());
        Object selected = list.getSelected();
        for (var entry : list.children()) {
            int y = entry.getY(), h = entry.getHeight();
            if (y + h < list.getY() || y > list.getY() + list.getHeight()) continue;
            boolean chosen = entry == selected;
            surface(g, entry.getX(), y + 1, entry.getWidth(), h - 2, chosen ? 1f : 0.15f, chosen);
        }
        g.disableScissor();
    }

    /** Latar kaca untuk kotak cari (kotaknya dibuat tanpa bingkai vanilla). */
    public static void searchBoxes(Screen screen, GuiGraphics g) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof EditBox box && box.visible) {
                surface(g, box.getX() - 5, box.getY() - 6, box.getWidth(), 20,
                        box.isFocused() ? 0.6f : 0.2f, box.isFocused());
            }
        }
    }
}
