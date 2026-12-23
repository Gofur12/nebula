package dev.nebula.client.ui.render;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Original procedural block-world diorama framing Nebula screens.
 * Drawn from native fills (no borrowed PNGs, textures, or per-frame allocations).
 */
public final class DioramaEnvironment {
    private DioramaEnvironment() {}

    public static void render(GuiGraphics g, int width, int height, long timeMs, int quality) {
        if (width < 120 || height < 90 || quality <= 0) return;
        float t = timeMs * 0.001f;
        int sky = 0x263F2870;
        int deep = 0x40301B5C;
        int land = 0xB51A1735;
        int lit = 0xB84A3D83;
        int cyan = 0x9A55D9E8;
        int glow = 0x6C9B83FF;
        int side = Math.max(34, Math.min(width / 5, 104));
        int horizon = (int)(height * 0.73f);

        // Distant floating mesas and layered mountain silhouettes.
        block(g, 0, horizon - 28, side + 22, 30, deep, lit);
        block(g, width - side - 22, horizon - 42, side + 22, 44, deep, lit);
        block(g, 0, horizon - 9, side + 8, 14, land, lit);
        block(g, width - side - 8, horizon - 15, side + 8, 20, land, lit);

        // Pixel clouds drift slowly behind the landscape.
        int drift = (int)((t * 7f) % (width + 100)) - 50;
        cloud(g, drift, (int)(height * .20f), 0x4DDBD2FF);
        cloud(g, width - drift / 2, (int)(height * .31f), 0x3F9EDBFF);

        // Foreground stepped cliffs frame the content instead of covering it.
        block(g, 0, horizon + 5, side + 16, height - horizon, land, lit);
        block(g, width - side - 16, horizon + 1, side + 16, height - horizon, land, lit);
        block(g, 0, horizon + 5, side + 16, 4, 0xB56B59A9, cyan);
        block(g, width - side - 16, horizon + 1, side + 16, 4, 0xB56B59A9, cyan);

        // Tiny block-built trees, varied in silhouette and scale.
        tree(g, 15, horizon - 24, 0.82f, 0xB62B765F);
        tree(g, side - 13, horizon - 14, 0.58f, 0xB53B8E75);
        tree(g, width - 28, horizon - 34, 0.94f, 0xB52B765F);
        tree(g, width - side + 1, horizon - 13, 0.62f, 0xB53B8E75);

        // Suspended crystal fragments and softly pulsing beacon lights.
        float pulse = .55f + .45f * (float)Math.sin(t * 1.7f);
        crystal(g, side - 7, (int)(height * .43f + Math.sin(t * .8f) * 5), 0x9E8DEBFF);
        crystal(g, width - side + 4, (int)(height * .50f + Math.cos(t * .7f) * 6), 0x9E8DEBFF);
        fill(g, 8, horizon - 41, 11, horizon - 38, withAlpha(0x9FEAFF, pulse));
        g.fill(width - 13, horizon - 51, width - 10, horizon - 48, withAlpha(0x9FEAFF, pulse));

        // A stepped luminous stream and moving water glints on both cliff edges.
        int waterY = horizon + 20;
        g.fill(5, waterY, side - 4, waterY + 2, 0x5B70D7E8);
        g.fill(width - side + 4, waterY + 8, width - 5, waterY + 10, 0x5B70D7E8);
        int glint = (int)((t * 18f) % Math.max(12, side - 14));
        g.fill(7 + glint, waterY - 1, 12 + glint, waterY, 0xA6B8FFFF);
        g.fill(width - 12 - glint, waterY + 7, width - 7 - glint, waterY + 8, 0xA6B8FFFF);

        // Sparse square stars/embers; deliberately bounded for mobile fill-call cost.
        for (int i = 0; i < (quality >= 2 ? 12 : 6); i++) {
            int x = (i * 73 + 19) % Math.max(1, width);
            int y = (i * 47 + 13) % Math.max(1, horizon - 8);
            float a = .35f + .35f * (float)Math.sin(t * 1.2f + i * 2.1f);
            g.fill(x, y, x + 2, y + 2, withAlpha(0xD5C8FF, a));
        }

        // Top/bottom edge vignette anchors the scene without becoming a neon border.
        g.fill(0, 0, width, 2, 0x267C69B9);
        g.fill(0, height - 3, width, height, 0x44301B5C);
    }

    private static void fill(GuiGraphics g, int x, int y, int right, int bottom, int color) {\n        g.fill(x, y, right, bottom, Draw.col(color));\n    }\n\n    private static void block(GuiGraphics g, int x, int y, int w, int h, int base, int top) {
        if (w <= 0 || h <= 0) return;
        g.fill(x, y, x + w, y + h, base);
        g.fill(x, y, x + w, y + 3, top);
        g.fill(x + 4, y + 6, x + Math.max(4, w - 5), y + 8, 0x443F3470);
        g.fill(x + 7, y + h - 5, x + Math.max(7, w - 8), y + h - 3, 0x50301B5C);
    }

    private static void cloud(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y + 4, x + 24, y + 10, color);
        g.fill(x + 6, y, x + 19, y + 13, color);
        g.fill(x + 24, y + 5, x + 33, y + 9, color);
    }

    private static void tree(GuiGraphics g, int x, int y, float s, int leaves) {
        int k = Math.max(2, Math.round(4 * s));
        g.fill(x + k * 2, y + k * 3, x + k * 3, y + k * 7, 0xC28C654E);
        g.fill(x, y + k * 2, x + k * 5, y + k * 4, leaves);
        g.fill(x + k, y, x + k * 4, y + k * 3, leaves);
        g.fill(x + k * 2, y - k, x + k * 3, y + k, 0xB85CBF91);
    }

    private static void crystal(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 2, y, x + 5, y + 3, color);
        g.fill(x, y + 3, x + 7, y + 8, color);
        g.fill(x + 2, y + 8, x + 5, y + 11, 0x777B9FFF);
        g.fill(x + 2, y + 3, x + 3, y + 7, 0xAFFFFFFF);
    }

    private static int withAlpha(int rgb, float a) {
        return (Math.max(0, Math.min(255, Math.round(a * 255f))) << 24) | (rgb & 0xFFFFFF);
    }
}
