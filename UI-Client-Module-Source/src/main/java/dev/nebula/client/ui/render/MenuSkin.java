package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.NebulaTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Restyles Minecraft's own menus (background + plain buttons) in the Nebula look. */
public final class MenuSkin {
    private MenuSkin() {}

    private static boolean light(Theme theme) {
        return ThemeManager.LIGHT_ID.equals(theme.id());
    }

    private static int labelColor(boolean light, boolean active) {
        return light ? (active ? 0xFF242033 : 0xFF777184)
                : (active ? 0xFFF4EEFF : 0xFF8F83A6);
    }

    private static void drawThemeTexture(GuiGraphics g, int x, int y, int w, int h, boolean crystal, float opacity) {
        if (w <= 0 || h <= 0 || opacity <= 0f) return;
        Identifier texture = Identifier.fromNamespaceAndPath("nebula",
                crystal ? "textures/gui/complete/crystal_panel.png" : "textures/gui/complete/aurora_panel.png");
        int tint = Draw.argb(0xFFFFFF, Math.min(1f, opacity));
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, w, h, 128, 128, tint);
    }

    /** Original 32px slot frame artwork; item stacks remain rendered by vanilla. */
    public static void drawSlotTexture(GuiGraphics g, int x, int y, int size, int style, float opacity) {
        Identifier texture = Identifier.fromNamespaceAndPath("nebula",
                style == 1 ? "textures/gui/complete/crystal_slot.png" : "textures/gui/complete/aurora_slot.png");
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, size, size, 32, 32,
                Draw.argb(0xFFFFFF, Math.min(1f, opacity)));
    }

    /** Original horizontal button frame artwork. */
    public static void drawButtonTexture(GuiGraphics g, int x, int y, int w, int h, int style, float opacity) {
        Identifier texture = Identifier.fromNamespaceAndPath("nebula",
                style == 1 ? "textures/gui/complete/crystal_button.png" : "textures/gui/complete/aurora_button.png");
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, w, h, 64, 24,
                Draw.argb(0xFFFFFF, Math.min(1f, opacity)));
    }

    /** Shared internal resource-pack surface used by all vanilla menu families. */
    public static void drawPanelTexture(GuiGraphics g, int x, int y, int w, int h,
                                        int style, float opacity) {
        drawThemeTexture(g, x, y, w, h, style == 1, opacity);
    }

    private static int panelTop(Theme theme, boolean light, boolean active) {
        return light ? ThemeManager.mixRgb(theme.bgTop(), 0xFFFFFFFF, active ? 0.86f : 0.78f)
                : theme.bgTop();
    }

    private static int panelBottom(Theme theme, boolean light, boolean active) {
        return light ? ThemeManager.mixRgb(theme.bgBottom(), 0xFFFFFFFF, active ? 0.82f : 0.72f)
                : theme.bgBottom();
    }

    public static boolean active(Screen s) {
        // layar dunia/server selalu memakai gaya client, apa pun setelan Menu Skin
        if (dev.nebula.client.ui.menu.SelectMenu.applies(s)) return true;
        NebulaConfig config = NebulaConfig.get();
        return config.menuSkin && config.inventorySkinEnabled
                && !(s instanceof NebulaScreen) && !(s instanceof NebulaTitleScreen)
                && !(s instanceof dev.nebula.client.ui.menu.BackgroundPickerScreen);
    }

    /** Plain text buttons and cycle controls use the Nebula glass treatment. */
    public static boolean skinButton(AbstractWidget w) {
        Screen current = Minecraft.getInstance().screen;
        if (!NebulaConfig.get().menuSkin
                && !(current != null && dev.nebula.client.ui.menu.SelectMenu.applies(current))) return false;
        // These controls have dedicated renderers/mixins; intercepting them here
        // would suppress their native text, caret, slider interaction visuals or tick.
        if (w instanceof net.minecraft.client.gui.components.Checkbox
                || w instanceof net.minecraft.client.gui.components.AbstractSliderButton
                || w instanceof net.minecraft.client.gui.components.EditBox
                || w instanceof net.minecraft.client.gui.components.StringWidget) return false;

        // Vanilla buttons plus button-like custom widgets (notably screen tabs)
        // share the same Nebula surface while retaining their native callbacks.
        String type = w.getClass().getSimpleName();
        boolean buttonLike = w instanceof Button || w instanceof CycleButton
                || type.contains("Button") || type.contains("Tab");
        if (!buttonLike) return false;
        Screen s = Minecraft.getInstance().screen;
        if (s == null || !active(s)) return false;
        return !w.getMessage().getString().isEmpty() || type.contains("Tab");
    }

    /** Fit labels by Unicode code point and keep the ellipsis inside the available width. */
    public static String fitLabel(String raw, net.minecraft.client.gui.Font font, int maxWidth) {
        if (raw == null || raw.isEmpty() || maxWidth <= 0) return "";
        if (font.width(FontManager.styled(raw)) <= maxWidth) return raw;

        final String ellipsis = "…";
        final int ellipsisWidth = font.width(ellipsis);
        if (ellipsisWidth > maxWidth) return "";

        int low = 0;
        int high = raw.codePointCount(0, raw.length());
        while (low < high) {
            int mid = (low + high + 1) >>> 1;
            int end = raw.offsetByCodePoints(0, mid);
            String candidate = raw.substring(0, end) + ellipsis;
            if (font.width(FontManager.styled(candidate)) <= maxWidth) low = mid;
            else high = mid - 1;
        }
        return raw.substring(0, raw.offsetByCodePoints(0, low)) + ellipsis;
    }

    /** Draw a vanilla Checkbox with a Nebula glass box while preserving its real click behavior. */
    public static void drawCheckbox(GuiGraphics g, net.minecraft.client.gui.components.Checkbox w,
                                    int mouseX, int mouseY) {
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = c.quality;
        Draw.alpha = 1f;
        boolean light = light(t);
        int x = w.getX(), y = w.getY(), h = w.getHeight();
        int box = Math.min(12, Math.max(9, h - 2));
        boolean crystal = c.inventorySkinStyle == 1;
        // Pixel Modern keeps the glass body, but uses stepped, near-square geometry.
        int boxRadius = crystal ? 2 : 0;
        int by = y + Math.max(0, (h - box) / 2);
        boolean active = w.isActive();
        boolean checked = w.selected();
        boolean hovered = active && (w.isFocused()
                || mouseX >= x && mouseX < x + w.getWidth() && mouseY >= y && mouseY < y + h);

        Draw.glassRound(g, x, by, box, box, boxRadius,
                Draw.argb(panelBottom(t, light, active), light ? 0.62f : active ? 0.78f : 0.48f));
        drawThemeTexture(g, x, by, box, box, crystal, light ? 0.22f : 0.30f);
        if (checked) {
            Draw.roundGradient(g, x + 1, by + 1, box - 2, box - 2, Math.max(1, boxRadius - 1),
                    Draw.argb(t.accent(), active ? 0.96f : 0.48f),
                    Draw.argb(t.accent2(), active ? 0.84f : 0.42f));
        }
        if (hovered && c.glowEnabled) Draw.glow(g, x, by, box, box, 3, t.accent(), (light ? 0.10f : 0.20f) * c.glow / 100f);
        Draw.glassOutline(g, x, by, box, box, boxRadius,
                Draw.argb(light ? t.accent() : 0xFFFFFF, hovered ? 0.68f : active ? 0.38f : 0.18f));
        Draw.outline(g, x + 1, by + 1, box - 2, box - 2, Math.max(1, boxRadius - 1),
                Draw.argb(t.accent(), checked ? 0.58f : 0.12f));
        // Tiny chassis terminals make the control read as a miniature diorama module.
        if (box >= 10) {
            Draw.rect(g, x + 1, by + 2, 2, 1, Draw.argb(0xFFFFFF, hovered ? 0.72f : 0.38f));
            Draw.rect(g, x + box - 3, by + box - 3, 2, 1,
                    Draw.argb(t.accent2(), hovered ? 0.82f : 0.48f));
        }
        if (checked) {
            // Crisp 2px-grid checkmark: no thin diagonal aliasing at mobile GUI scales.
            int mark = Draw.argb(0xFFFFFF, 0.98f);
            Draw.rect(g, x + 3, by + box / 2, 2, 2, mark);
            Draw.rect(g, x + 5, by + box / 2 + 2, 2, 2, mark);
            Draw.rect(g, x + 7, by + box / 2, 2, 2, mark);
            if (box >= 12) Draw.rect(g, x + 9, by + 3, 2, 2, mark);
        }

        String raw = w.getMessage().getString();
        var font = Minecraft.getInstance().font;
        int tx = x + box + 6;
        int maxWidth = Math.max(0, x + w.getWidth() - tx);
        Component label = FontManager.styled(fitLabel(raw, font, maxWidth));
        int ty = y + Math.max(0, (h - font.lineHeight) / 2);
        g.enableScissor(tx, y, x + w.getWidth(), y + h);
        try {
            g.drawString(font, label, tx, ty,
                    Draw.col(labelColor(light, active)), false);
        } finally {
            g.disableScissor();
        }
        Draw.quality = previousDrawQuality;
        Draw.alpha = previousDrawAlpha;
    }

    public static void drawButton(GuiGraphics g, AbstractWidget w, int mouseX, int mouseY) {
        Screen current = Minecraft.getInstance().screen;
        if (current != null && dev.nebula.client.ui.menu.SelectMenu.applies(current)) {
            dev.nebula.client.ui.menu.SelectMenuSkin.button(g, w, mouseX, mouseY);
            return;
        }
        NebulaConfig c = NebulaConfig.get();
        Theme t = ThemeManager.current();
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = c.quality;
        Draw.alpha = 1f;
        boolean light = light(t);
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean act = w.isActive();
        boolean hov = act && (w.isFocused() || (mouseX >= x && mouseX < x + bw && mouseY >= y && mouseY < y + bh));
        boolean crystal = c.inventorySkinStyle == 1;
        // Both menu skins use the same sharp Pixel Modern silhouette; glass remains layered beneath.
        int r = Math.min(2, bh / 2);
        if (c.liquidGlass) {
            Draw.glassRound(g, x, y, bw, bh, r,
                    Draw.argb(panelTop(t, light, act), light ? 0xA8 / 255f : act ? 0.62f : 0.44f));
            drawThemeTexture(g, x + 1, y + 1, Math.max(1, bw - 2), Math.max(1, bh - 2), crystal, light ? 0.18f : 0.26f);
            drawButtonTexture(g, x, y, bw, bh, c.inventorySkinStyle, hov ? 0.72f : 0.48f);
            Draw.roundGradient(g, x + 1, y + 1, Math.max(1, bw - 2), Math.max(1, bh / 2), Math.max(1, r - 1),
                    Draw.argb(0xFFFFFF, hov ? 0.18f : 0.10f), Draw.argb(0xFFFFFF, 0f));
        } else {
            Draw.roundGradient(g, x, y, bw, bh, r,
                    Draw.argb(panelTop(t, light, act), 0.96f),
                    Draw.argb(panelBottom(t, light, act), 0.96f));
        }
        if (hov) {
            if (c.glowEnabled) Draw.glow(g, x, y, bw, bh, r, t.accent(),
                    (light ? 0.08f : 0.20f) * c.glow / 100f);
            Draw.round(g, x, y, bw, bh, r, Draw.argb(t.accent(), light ? 0.07f : 0.12f));
        }
        if (c.liquidGlass) Draw.glassOutline(g, x, y, bw, bh, r,
                Draw.argb(light ? t.accent() : 0xFFFFFF, hov ? 0.62f : act ? 0.36f : 0.20f));
        else Draw.outline(g, x, y, bw, bh, r, Draw.argb(t.accent(), hov ? 0.95f : act ? 0.35f : 0.15f));
        Draw.outline(g, x + 1, y + 1, Math.max(1, bw - 2), Math.max(1, bh - 2), Math.max(1, r - 1),
                Draw.argb(t.accent(), hov ? 0.38f : 0.12f));
        // Crystal Wave uses a broad glass highlight; Aurora Bar uses clipped,
        // angular edge markers so the two styles remain distinct across menu screens.
        if (crystal) {
            Draw.line(g, x + r + 2, y + 2, x + Math.max(r + 2, bw / 2), y + 2,
                    Draw.argb(0xFFFFFF, hov ? 0.58f : 0.34f));
            // Slow specular sweep: a narrow moving highlight keeps the glass alive
            // without a framebuffer blur or per-frame texture allocation.
            if (c.animations && bw > 28 && bh > 8 && c.quality > 0) {
                float speed = Math.max(0.5f, Math.min(2.0f, c.animSpeed / 100.0f));
                float phase = (System.currentTimeMillis() % (2600L / Math.max(1, (int) speed))) 
                        / (float) (2600L / Math.max(1, (int) speed));
                int sx = x + 3 + Math.round(phase * Math.max(1, bw - 8));
                if (sx < x + bw - 3) {
                    Draw.line(g, sx, y + 3, Math.min(x + bw - 3, sx + 5), y + bh - 3,
                            Draw.argb(0xFFFFFF, (hov ? 0.30f : 0.16f) * (c.glassStrength / 100.0f)));
                }
            }
        } else {
            Draw.line(g, x + 5, y + 2, x + bw - 5, y + 2,
                    Draw.argb(0xFFFFFF, hov ? 0.46f : 0.26f));
            Draw.line(g, x + 2, y + r + 2, x + 2, y + bh - r - 2,
                    Draw.argb(t.accent(), hov ? 0.92f : 0.58f));
            Draw.line(g, x + bw - 2, y + r + 2, x + bw - 2, y + bh - r - 2,
                    Draw.argb(t.accent2(), hov ? 0.92f : 0.58f));
            // Aurora Bar breathes between the two accent rails.
            if (c.animations && bw > 32 && bh > 8 && c.quality > 0) {
                double phase = (System.currentTimeMillis() % 2400L) / 2400.0 * Math.PI * 2.0;
                float pulse = (float) (0.20 + 0.22 * (0.5 + 0.5 * Math.sin(phase)));
                Draw.line(g, x + 5, y + bh - 3, x + bw - 5, y + bh - 3,
                        Draw.argb(t.accent2(), pulse));
            }
        }
        boolean cycle = w instanceof CycleButton<?>;
        int textLeft = x + 8;
        int textRight = x + bw - (cycle ? 25 : 8);
        int maxTextWidth = Math.max(0, textRight - textLeft);
        String raw = w.getMessage().getString();
        var font = Minecraft.getInstance().font;
        String shown = fitLabel(raw, font, maxTextWidth);
        Component label = FontManager.styled(shown);
        int tw = font.width(label);
        // CycleButton is Minecraft's dropdown-like selector: reserve space for a clear chevron.
        g.enableScissor(textLeft, y, textRight, y + bh);
        try {
            g.drawString(font, label, textLeft + Math.max(0, (maxTextWidth - tw) / 2),
                    y + (bh - font.lineHeight) / 2,
                    Draw.col(labelColor(light, act)), false);
        } finally {
            g.disableScissor();
        }
        if (cycle) {
            int cx = x + bw - 14;
            int cy = y + bh / 2;
            int arrow = Draw.argb(act ? t.accent2() : (light ? 0x777184 : 0x887F7396), hov ? 0.98f : 0.72f);
            Draw.line(g, cx - 3, cy - 1, cx, cy + 2, arrow);
            Draw.line(g, cx, cy + 2, cx + 3, cy - 1, arrow);
        }
        Draw.quality = previousDrawQuality;
        Draw.alpha = previousDrawAlpha;
    }
}
