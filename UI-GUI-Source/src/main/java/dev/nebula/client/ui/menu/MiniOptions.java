package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Miniatur layar Options Minecraft asli, digambar di kotak mana pun. Ditata seukuran layar
 * penuh lalu diskalakan, jadi saat zoom selesai posisinya menimpa layar aslinya.
 */
public final class MiniOptions {
    private static final String[] KEYS = {
            "options.skinCustomisation", "options.sounds", "options.video", "options.controls",
            "options.language", "options.chat", "options.resourcepack", "options.accessibility",
            "options.telemetry", "options.credits_and_attribution",
    };

    private MiniOptions() {}

    public static void draw(GuiGraphics g, float x, float y, float w, float h, int screenW, int screenH) {
        if (w < 1f || h < 1f || screenW <= 0 || screenH <= 0) return;
        NebulaConfig config = NebulaConfig.get();
        boolean skinned = config.menuSkin && config.inventorySkinEnabled;
        Theme theme = ThemeManager.current();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(w / screenW, h / screenH);
        if (skinned) {
            g.fillGradient(0, 0, screenW, screenH, 0xFF000000 | theme.bgTop(), 0xFF000000 | theme.bgBottom());
        } else {
            g.fillGradient(0, 0, screenW, screenH, 0xFF2B2B33, 0xFF15151A);
        }
        int face = skinned ? 0xC0000000 | theme.bgTop() : 0xFF6F6F6F;
        int rim = skinned ? 0xFF000000 | theme.accent() : 0xFF000000;
        int shine = skinned ? 0x40FFFFFF : 0xFFAAAAAA;

        label(g, Component.translatable("options.title"), screenW / 2, 12);
        int left = screenW / 2 - 154, right = screenW / 2 + 4;
        button(g, left, 29, 150, Component.translatable("options.fov"), face, rim, shine);
        // gagang slider FOV
        g.fill(left + 70, 30, left + 78, 48, shine);
        button(g, right, 29, 150, Component.translatable("options.online"), face, rim, shine);
        int top = Math.max(55, Math.min(91, screenH - 33 - 120));
        for (int i = 0; i < KEYS.length; i++) {
            button(g, i % 2 == 0 ? left : right, top + (i / 2) * 24, 150,
                    Component.translatable(KEYS[i]), face, rim, shine);
        }
        button(g, screenW / 2 - 100, screenH - 27, 200, Component.translatable("gui.done"), face, rim, shine);
        g.pose().popMatrix();
    }

    private static void button(GuiGraphics g, int x, int y, int w, Component text, int face, int rim, int shine) {
        g.fill(x, y, x + w, y + 20, rim);
        g.fill(x + 1, y + 1, x + w - 1, y + 19, face);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, shine);
        label(g, text, x + w / 2, y + 6);
    }

    private static void label(GuiGraphics g, Component text, int centerX, int y) {
        g.drawCenteredString(Minecraft.getInstance().font, text, centerX, y, 0xFFFFFFFF);
    }
}
