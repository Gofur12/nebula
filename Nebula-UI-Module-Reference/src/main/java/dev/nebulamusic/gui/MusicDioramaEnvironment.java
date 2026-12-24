package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.render.Gfx;
import net.minecraft.class_332;

/**
 * Procedural pixel-tech diorama for Music Hub. Mirrors Nebula's edge scene
 * without using the container reference PNGs as runtime artwork.
 */
final class MusicDioramaEnvironment {
    private MusicDioramaEnvironment() {}

    static void render(class_332 g, int width, int height, long now, float alpha) {
        if (width < 120 || height < 90 || alpha <= 0.01f) return;
        float t = now * 0.001f;
        int rail = Math.max(22, Math.min(width / 7, 72));
        int top = Math.max(10, height / 16);
        int bottom = height - Math.max(12, height / 14);
        int count = 7;

        rect(g, 0, 0, rail, height, alpha, 0x201A3D);
        rect(g, width - rail, 0, rail, height, alpha, 0x201A3D);
        rect(g, 0, top, 2, bottom - top, alpha, 0x493675);
        rect(g, width - 2, top, 2, bottom - top, alpha, 0x493675);

        tower(g, 4, bottom - height / 3, rail - 8, height / 3, false, t, alpha);
        tower(g, width - rail + 4, bottom - height / 2, rail - 8, height / 2, true, t + .8f, alpha);
        tower(g, 8, top + 12, Math.max(12, rail - 18), height / 5, true, t * .7f, alpha);
        tower(g, width - rail + 10, top + height / 5, Math.max(12, rail - 18), height / 4, false, t, alpha);

        ledge(g, 0, top + height / 3, rail, 1, t, alpha);
        ledge(g, width - rail, top + height / 2, rail, -1, t + 1.2f, alpha);
        ledge(g, 0, bottom - 7, rail + 4, 1, t + 2f, alpha);
        ledge(g, width - rail - 4, bottom - 7, rail + 4, -1, t + 2.8f, alpha);

        circuit(g, 8, top + height / 4, rail - 16, 1, t, alpha);
        circuit(g, width - rail + 8, top + height / 3, rail - 16, -1, t + .9f, alpha);
        circuit(g, 6, bottom - height / 5, rail - 12, 1, t + 1.7f, alpha);
        circuit(g, width - rail + 6, bottom - height / 4, rail - 12, -1, t + 2.4f, alpha);

        for (int i = 0; i < count; i++) {
            boolean right = (i & 1) != 0;
            int x0 = right ? width - rail + 8 : 8;
            int x = x0 + (i * 17 + 5) % Math.max(8, rail - 18);
            int y = top + 8 + (i * 53 + 19) % Math.max(1, bottom - top - 20);
            float pulse = .35f + .45f * (float)Math.sin(t * 1.25f + i * 1.71f);
            int color = tint(alpha, 0x9BDAFF, pulse);
            if (i % 3 == 0) crystal(g, x, y + (int)(Math.sin(t + i) * 3), color, alpha);
            else {
                int size = i % 4 == 0 ? 3 : 2;
                rect(g, x, y, size, size, alpha, 0x9BDAFF, pulse);
                if ((i & 3) == 1) rect(g, x + 3, y + 1, 2, 1, alpha, 0xB58CFF, pulse * .8f);
            }
        }

        rect(g, 3, top, Math.min(rail - 4, 18), 2, alpha, 0x7B65D6);
        rect(g, 3, top, 2, 10, alpha, 0x7B65D6);
        rect(g, width - Math.min(rail - 4, 18) - 3, top, Math.min(rail - 4, 18), 2, alpha, 0x7B65D6);
        rect(g, width - 5, top, 2, 10, alpha, 0x7B65D6);
        int scanY = top + (int)((t * 13f) % Math.max(1, bottom - top));
        rect(g, 2, scanY, 2, 7, alpha, 0x74E8FF, .4f);
        rect(g, width - 4, scanY, 2, 7, alpha, 0x74E8FF, .4f);
        rect(g, 0, height - 2, width, 2, alpha, 0x3C2B70, .4f);
    }

    private static void tower(class_332 g, int x, int y, int w, int h, boolean right, float t, float a) {
        if (w < 8 || h < 12) return;
        rect(g, x, y, w, h, a, 0x302058, .72f);
        rect(g, x + 2, y + 2, w - 4, h - 4, a, 0x201D42, .72f);
        rect(g, x, y, w, 2, a, 0x5C4E9C, .9f);
        rect(g, x, y + 3, 2, h - 5, a, 0x4A3A86, .7f);
        rect(g, x + w - 2, y + 3, 2, h - 5, a, 0x4A3A86, .7f);
        int step = Math.max(8, h / 5);
        for (int yy = y + 7; yy < y + h - 4; yy += step) {
            int inset = ((yy / step) & 1) == 0 ? 4 : 7;
            int wx = right ? x + inset : x + 4;
            rect(g, wx, yy, Math.max(2, w - inset - 7), 1, a, 0x5F58A5, .45f);
            int blink = (int)((t * 2f + yy * .03f) % 3f);
            rect(g, right ? x + w - 7 : x + 4, yy + 2, 2, 2, a,
                    blink == 0 ? 0x6BEAFF : 0x5A4F9B, blink == 0 ? .82f : .52f);
        }
        rect(g, x + 3, y + h - 4, Math.max(2, w - 6), 2, a, 0x5C4D9A, .65f);
    }

    private static void ledge(class_332 g, int x, int y, int w, int dir, float t, float a) {
        if (w <= 8) return;
        rect(g, x, y, w, 5, a, 0x17152F, .78f);
        rect(g, x, y, w, 1, a, 0x5D55A5, .82f);
        rect(g, x + (dir > 0 ? 4 : w - 9), y + 5, 5, 3, a, 0x483C83, .62f);
        int pulseX = x + 5 + (int)((t * 9f) % Math.max(1, w - 10));
        rect(g, pulseX, y - 1, 4, 2, a, 0x6DEBFF, .8f);
        rect(g, pulseX + 1, y + 2, 2, 1, a, 0xB6A4FF, .65f);
    }

    private static void circuit(class_332 g, int x, int y, int w, int dir, float t, float a) {
        if (w < 8) return;
        int mid = x + w / 2;
        rect(g, x, y, Math.max(3, w / 3), 1, a, 0x5A4B9A, .55f);
        rect(g, mid, y, 1, 12, a, 0x5A4B9A, .62f);
        rect(g, mid, y + 11, Math.max(3, w / 2), 1, a, 0x5A4B9A, .62f);
        rect(g, dir > 0 ? x : x + w - 3, y - 2, 3, 3, a, 0x5BDAE8, .65f);
        int travel = (int)((t * 12f) % 12f);
        rect(g, mid, y + travel, 2, 2, a, 0x7DEBFF, .82f);
        rect(g, dir > 0 ? x + w - 4 : x + 1, y + 10, 3, 2, a, 0x9A7BFF, .6f);
    }

    private static void crystal(class_332 g, int x, int y, int color, float a) {
        Gfx.rect(g, x + 2, y, 3, 2, color);
        Gfx.rect(g, x, y + 2, 7, 5, color);
        rect(g, x + 2, y + 7, 3, 3, a, 0x7D8EFF, .55f);
        rect(g, x + 2, y + 2, 1, 4, a, 0xE6FFFF, .82f);
    }

    private static int tint(float alpha, int rgb, float opacity) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * opacity * 255f)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static void rect(class_332 g, int x, int y, int w, int h, float alpha, int rgb) {
        rect(g, x, y, w, h, alpha, rgb, 1f);
    }

    private static void rect(class_332 g, int x, int y, int w, int h, float alpha, int rgb, float opacity) {
        Gfx.rect(g, x, y, w, h, tint(alpha, rgb, opacity));
    }
}
