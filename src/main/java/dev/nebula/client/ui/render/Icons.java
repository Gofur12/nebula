package dev.nebula.client.ui.render;

import net.minecraft.client.gui.GuiGraphics;

/** Vector-style icons built from primitives so no texture assets are needed. */
public enum Icons {
    GLOBE, HOME, MUSIC, EYE, CROSSHAIR, WIND, PLAYER, BOLT, LAYOUT, SAVE, GEAR, INFO, KEY, CLOSE, BACK, GRID, SEARCH;

    /** @param s half size in logical pixels */
    public void draw(GuiGraphics g, int cx, int cy, int s, int c) {
        switch (this) {
            case GLOBE -> {
                Draw.pixelRing(g, cx, cy, s, c);
                Draw.pixelLine(g, cx, cy - s, cx, cy + s, c);
                Draw.pixelLine(g, cx - s, cy, cx + s, cy, c);
                Draw.pixelRing(g, cx, cy, Math.max(1, s / 2), c);
            }
            case MUSIC -> {
                Draw.pixelRing(g, cx, cy, s * 7 / 10, c);
                Draw.pixelLine(g, cx + s / 2, cy - s, cx + s / 2, cy + s / 3, c);
                Draw.pixelCircle(g, cx - s / 3, cy + s / 2, Math.max(2, s / 3), c);
            }
            case HOME -> {
                Draw.pixelLine(g, cx - s, cy, cx, cy - s, c);
                Draw.pixelLine(g, cx, cy - s, cx + s, cy, c);
                Draw.outline(g, cx - s * 7 / 10, cy, s * 14 / 10, s * 9 / 10 + 1, 0, c);
                Draw.rect(g, cx - 1, cy + s / 3, 2, s * 6 / 10, c);
            }
            case EYE -> {
                Draw.pixelLine(g, cx - s, cy, cx, cy - s * 0.6f, c);
                Draw.pixelLine(g, cx, cy - s * 0.6f, cx + s, cy, c);
                Draw.pixelLine(g, cx + s, cy, cx, cy + s * 0.6f, c);
                Draw.pixelLine(g, cx, cy + s * 0.6f, cx - s, cy, c);
                Draw.pixelCircle(g, cx, cy, Math.max(1, s / 3), c);
            }
            case CROSSHAIR -> {
                Draw.pixelRing(g, cx, cy, s * 7 / 10, c);
                Draw.rect(g, cx - 1, cy - s, 2, s / 3 + 1, c);
                Draw.rect(g, cx - 1, cy + s * 2 / 3, 2, s / 3 + 1, c);
                Draw.rect(g, cx - s, cy - 1, s / 3 + 1, 2, c);
                Draw.rect(g, cx + s * 2 / 3, cy - 1, s / 3 + 1, 2, c);
            }
            case WIND -> {
                Draw.pixelLine(g, cx - s, cy - s * 0.5f, cx + s * 0.6f, cy - s * 0.5f, c);
                Draw.pixelLine(g, cx - s * 0.6f, cy, cx + s, cy, c);
                Draw.pixelLine(g, cx - s, cy + s * 0.5f, cx + s * 0.3f, cy + s * 0.5f, c);
                Draw.rect(g, cx + (int) (s * 0.6f), cy - (int) (s * 0.8f), 1, (int) (s * 0.3f) + 1, c);
            }
            case PLAYER -> {
                Draw.pixelCircle(g, cx, cy - s * 4 / 10, Math.max(1, s * 4 / 10), c);
                Draw.round(g, cx - s * 8 / 10, cy + s * 2 / 10, s * 16 / 10, s * 8 / 10, s * 4 / 10, c);
            }
            case BOLT -> {
                float[][] p = {{0.2f, -1}, {-0.5f, 0.1f}, {0f, 0.1f}, {-0.2f, 1}, {0.5f, -0.1f}, {0f, -0.1f}, {0.2f, -1}};
                for (int i = 0; i < p.length - 1; i++) {
                    Draw.pixelLine(g, cx + p[i][0] * s, cy + p[i][1] * s, cx + p[i + 1][0] * s, cy + p[i + 1][1] * s, c);
                }
            }
            case LAYOUT -> {
                Draw.outline(g, cx - s, cy - s, s * 2, s * 2, 2, c);
                Draw.rect(g, cx - s, cy - s / 3, s * 2, 1, c);
                Draw.rect(g, cx - s / 4, cy - s / 3, 1, s * 4 / 3, c);
            }
            case SAVE -> {
                Draw.outline(g, cx - s, cy - s, s * 2, s * 2, 2, c);
                Draw.rect(g, cx - s / 2, cy - s, s, s * 6 / 10, c);
                Draw.outline(g, cx - s / 2, cy + s / 10, s, s * 9 / 10, 0, c);
            }
            case GEAR -> {
                Draw.pixelRing(g, cx, cy, Math.max(2, s * 6 / 10), c);
                Draw.pixelCircle(g, cx, cy, Math.max(1, s / 5), c);
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4;
                    int tx = cx + (int) Math.round(Math.cos(a) * s * 0.9);
                    int ty = cy + (int) Math.round(Math.sin(a) * s * 0.9);
                    Draw.rect(g, tx - 1, ty - 1, 2, 2, c);
                }
            }
            case INFO -> {
                Draw.pixelRing(g, cx, cy, s, c);
                Draw.rect(g, cx, cy - s / 2, 1, 1, c);
                Draw.rect(g, cx, cy - s / 5, 1, s * 7 / 10, c);
            }
            case KEY -> {
                Draw.outline(g, cx - s, cy - s * 6 / 10, s * 2, s * 12 / 10, 2, c);
                Draw.rect(g, cx - s / 2, cy - 1, s, 2, c);
            }
            case CLOSE -> {
                Draw.pixelLine(g, cx - s * 0.7f, cy - s * 0.7f, cx + s * 0.7f, cy + s * 0.7f, c);
                Draw.pixelLine(g, cx - s * 0.7f, cy + s * 0.7f, cx + s * 0.7f, cy - s * 0.7f, c);
            }
            case BACK -> {
                Draw.pixelLine(g, cx + s * 0.4f, cy - s * 0.7f, cx - s * 0.4f, cy, c);
                Draw.pixelLine(g, cx - s * 0.4f, cy, cx + s * 0.4f, cy + s * 0.7f, c);
            }
            case GRID -> {
                int u = Math.max(1, s * 6 / 10);
                Draw.outline(g, cx - s, cy - s, u, u, 1, c);
                Draw.outline(g, cx + s - u, cy - s, u, u, 1, c);
                Draw.outline(g, cx - s, cy + s - u, u, u, 1, c);
                Draw.outline(g, cx + s - u, cy + s - u, u, u, 1, c);
            }
            case SEARCH -> {
                Draw.pixelRing(g, cx - s / 5, cy - s / 5, Math.max(2, s * 6 / 10), c);
                Draw.pixelLine(g, cx + s * 0.25f, cy + s * 0.25f, cx + s * 0.9f, cy + s * 0.9f, c);
            }
        }
    }
}
