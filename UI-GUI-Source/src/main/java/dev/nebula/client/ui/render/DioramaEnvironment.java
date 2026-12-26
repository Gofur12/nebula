package dev.nebula.client.ui.render;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Procedural pixel-tech diorama framing Nebula screens.
 * The composition follows the reference GUI language: deep indigo space,
 * stepped glass-metal architecture, tiny cyan circuit traces and animated
 * pixel lights. It is deliberately drawn only in the outer gutters.
 */
public final class DioramaEnvironment {
    private DioramaEnvironment() {}

    public static void render(GuiGraphics g, int width, int height, long timeMs, int quality) {
        if (width < 120 || height < 90 || quality <= 0) return;
        float t = timeMs * 0.001f;
        int rail = Math.max(22, Math.min(width / 7, 76));
        int top = Math.max(10, height / 16);
        int bottom = height - Math.max(12, height / 14);
        int count = quality >= 2 ? 12 : 7;

        // Quiet indigo side atmosphere, leaving the centre completely clear.
        r(g, 0, 0, rail, height, 0x1820183F);
        r(g, width - rail, 0, rail, height, 0x1820183F);
        r(g, 0, top, 2, bottom - top, 0x553B2D70);
        r(g, width - 2, top, 2, bottom - top, 0x553B2D70);

        // Layered pixel towers: dark faces, violet bevels and tiny lit windows.
        tower(g, 4, bottom - height / 3, rail - 8, height / 3, false, t);
        tower(g, width - rail + 4, bottom - height / 2, rail - 8, height / 2, true, t);
        tower(g, 8, top + 12, Math.max(12, rail - 18), height / 5, true, t * .7f);
        tower(g, width - rail + 10, top + height / 5, Math.max(12, rail - 18), height / 4, false, t * .8f);

        // Suspended pixel platforms and stepped ledges echo the container frames.
        ledge(g, 0, top + height / 3, rail, 1, t);
        ledge(g, width - rail, top + height / 2, rail, -1, t + 1.2f);
        ledge(g, 0, bottom - 7, rail + 4, 1, t + 2.0f);
        ledge(g, width - rail - 4, bottom - 7, rail + 4, -1, t + 2.8f);

        // Thin circuit paths, with moving cyan signal pixels.
        circuit(g, 8, top + height / 4, rail - 16, 1, t);
        circuit(g, width - rail + 8, top + height / 3, rail - 16, -1, t + .9f);
        circuit(g, 6, bottom - height / 5, rail - 12, 1, t + 1.7f);
        circuit(g, width - rail + 6, bottom - height / 4, rail - 12, -1, t + 2.4f);

        // Pixel crystals and small stars float independently around the frame.
        for (int i = 0; i < count; i++) {
            int side = (i & 1) == 0 ? 0 : 1;
            int xBase = side == 0 ? 8 : width - rail + 8;
            int span = Math.max(8, rail - 18);
            int x = xBase + (i * 17 + 5) % span;
            int y = top + 8 + (i * 53 + 19) % Math.max(1, bottom - top - 20);
            float pulse = .35f + .45f * (float)Math.sin(t * 1.25f + i * 1.71f);
            int color = alpha(0x9BDAFF, pulse);
            if ((i % 3) == 0) crystal(g, x, y + (int)(Math.sin(t + i) * 3), color);
            else {
                int size = (i % 4 == 0) ? 3 : 2;
                r(g, x, y, size, size, color);
                if ((i & 3) == 1) r(g, x + 3, y + 1, 2, 1, alpha(0xB58CFF, pulse * .8f));
            }
        }

        // Corner brackets and a restrained animated scan line.
        r(g, 3, top, Math.min(rail - 4, 18), 2, 0x887B65D6);
        r(g, 3, top, 2, 10, 0x887B65D6);
        r(g, width - Math.min(rail - 4, 18) - 3, top, Math.min(rail - 4, 18), 2, 0x887B65D6);
        r(g, width - 5, top, 2, 10, 0x887B65D6);
        int scanY = top + (int)((t * 13f) % Math.max(1, bottom - top));
        r(g, 2, scanY, 2, 7, 0x6674E8FF);
        r(g, width - 4, scanY, 2, 7, 0x6674E8FF);
        r(g, 0, height - 2, width, 2, 0x333C2B70);

        garland(g, width, t);
        vine(g, 3, 0, height * 2 / 3, t);
        vine(g, width - 8, 0, height / 2, t + 2f);
        waterfall(g, width - rail / 2 - 6, height / 3, 12, bottom - height / 3, t);
        gear(g, rail / 2, top + height / 8, Math.max(7, rail / 5), t);
        petals(g, width, height, t, count * 2);
    }

    private static void garland(GuiGraphics g, int w, float t) {
        int[] bulbs = {0xFFFF8FC7, 0xFFFFD86B, 0xFF7DEBFF, 0xFFB99CFF};
        for (int x = 0, i = 0; x < w; x += 6, i++) {
            int y = 3 + (int) (Math.abs(Math.sin(x * 0.03)) * 9 + Math.sin(t * 1.3 + x * 0.02));
            r(g, x, y, 6, 1, 0xAA2A2150);
            if (i % 4 == 0) {
                int c = bulbs[(i / 4) % bulbs.length];
                float glow = 0.25f + 0.2f * (float) Math.sin(t * 3f + i);
                r(g, x - 2, y, 7, 7, alpha(c, glow));
                r(g, x, y + 1, 3, 4, c);
            }
        }
    }

    private static void vine(GuiGraphics g, int x, int y, int len, float t) {
        for (int i = 0; i < len; i += 4) {
            int sway = (int) Math.round(Math.sin(t * 1.4 + i * 0.08) * (2.0 * i / Math.max(1, len)));
            r(g, x + sway, y + i, 2, 4, 0xDD2F7D63);
            if (i % 12 == 0) r(g, x + sway - 3, y + i, 4, 3, 0xEE49B58A);
            if (i % 12 == 4) r(g, x + sway + 2, y + i, 4, 3, 0xEE63D6A0);
            if (i % 44 == 20) {
                r(g, x + sway - 1, y + i - 1, 4, 4, 0xFFFF9AD0);
                r(g, x + sway, y + i, 2, 2, 0xFFFFF0A0);
            }
        }
    }

    private static void waterfall(GuiGraphics g, int x, int y, int w, int h, float t) {
        r(g, x, y, w, h, 0x55398BFF);
        for (int i = 0; i < 16; i++) {
            int yy = y + (int) ((t * (38 + i % 4 * 9) + i * 37) % Math.max(1, h - 8));
            r(g, x + (i * 5) % (w - 1), yy, 1, 8, 0xBB9EE8FF);
        }
        for (int i = 0; i < 9; i++) {
            int fx = x - 6 + i * 3;
            int fy = y + h - 3 + (int) (Math.sin(t * 5 + i * 1.3) * 2);
            r(g, fx, fy, 4, 3, 0xCCE8F8FF);
        }
    }

    private static void gear(GuiGraphics g, int cx, int cy, int rad, float t) {
        for (int i = 0; i < 8; i++) {
            double a = t * 0.8 + i * Math.PI / 4;
            r(g, cx + (int) Math.round(Math.cos(a) * rad) - 2, cy + (int) Math.round(Math.sin(a) * rad) - 2,
                    5, 5, 0xEE9A6BE0);
        }
        Draw.circle(g, cx, cy, rad - 1, 0xEE7B52C7);
        Draw.circle(g, cx, cy, Math.max(2, rad / 3), 0xFF1D1638);
    }

    private static void petals(GuiGraphics g, int w, int h, float t, int n) {
        for (int i = 0; i < n; i++) {
            int y = (int) ((t * (9 + i % 5 * 3) + i * 71) % h);
            int x = Math.floorMod((int) (i * 97 + t * 6 + Math.sin(t + i) * 14), w);
            boolean flip = Math.sin(t * 3 + i) > 0;
            r(g, x, y, flip ? 3 : 2, flip ? 2 : 3, i % 2 == 0 ? 0xAAFF9AD0 : 0x99B99CFF);
        }
    }

    private static void tower(GuiGraphics g, int x, int y, int w, int h, boolean right, float t) {
        if (w < 8 || h < 12) return;
        r(g, x, y, w, h, 0x50302058);
        r(g, x + 2, y + 2, w - 4, h - 4, 0x54201D42);
        r(g, x, y, w, 2, 0xA45C4E9C);
        r(g, x, y + 3, 2, h - 5, 0x754A3A86);
        r(g, x + w - 2, y + 3, 2, h - 5, 0x704A3A86);
        int step = Math.max(8, h / 5);
        for (int yy = y + 7; yy < y + h - 4; yy += step) {
            int inset = ((yy / step) & 1) == 0 ? 4 : 7;
            int wx = right ? x + inset : x + 4;
            r(g, wx, yy, Math.max(2, w - inset - 7), 1, 0x665F58A5);
            int blink = (int)((t * 2f + yy * .03f) % 3f);
            r(g, right ? x + w - 7 : x + 4, yy + 2, 2, 2,
                    blink == 0 ? 0xD36BEAFF : 0x855A4F9B);
        }
        r(g, x + 3, y + h - 4, Math.max(2, w - 6), 2, 0x885C4D9A);
    }

    private static void ledge(GuiGraphics g, int x, int y, int w, int dir, float t) {
        if (w <= 8) return;
        r(g, x, y, w, 5, 0x7C17152F);
        r(g, x, y, w, 1, 0xC35D55A5);
        r(g, x + (dir > 0 ? 4 : w - 9), y + 5, 5, 3, 0x88483C83);
        int pulseX = x + 5 + (int)((t * 9f) % Math.max(1, w - 10));
        r(g, pulseX, y - 1, 4, 2, 0xC66DEBFF);
        r(g, pulseX + 1, y + 2, 2, 1, 0xA6B6A4FF);
    }

    private static void circuit(GuiGraphics g, int x, int y, int w, int dir, float t) {
        if (w < 8) return;
        int mid = x + w / 2;
        r(g, x, y, Math.max(3, w / 3), 1, 0x665A4B9A);
        r(g, mid, y, 1, 12, 0x775A4B9A);
        r(g, mid, y + 11, Math.max(3, w / 2), 1, 0x775A4B9A);
        r(g, dir > 0 ? x : x + w - 3, y - 2, 3, 3, 0x995BDAE8);
        int travel = (int)((t * 12f) % 12f);
        r(g, mid, y + travel, 2, 2, 0xD27DEBFF);
        r(g, dir > 0 ? x + w - 4 : x + 1, y + 10, 3, 2, 0x8C9A7BFF);
    }

    private static void crystal(GuiGraphics g, int x, int y, int color) {
        r(g, x + 2, y, 3, 2, color);
        r(g, x, y + 2, 7, 5, color);
        r(g, x + 2, y + 7, 3, 3, 0x887D8EFF);
        r(g, x + 2, y + 2, 1, 4, 0xD7E6FFFF);
    }

    private static int alpha(int rgb, float a) {
        int value = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (value << 24) | (rgb & 0xFFFFFF);
    }

    private static void r(GuiGraphics g, int x, int y, int w, int h, int color) {
        Draw.rect(g, x, y, w, h, color);
    }
}
