package dev.nebula.client.ui.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Small immediate-mode drawing toolkit built only on GuiGraphics.fill / fillGradient.
 * Every colour goes through {@link #col(int)} which applies the global fade used by the open/close animation.
 * Colours are ARGB.
 */
public final class Draw {
    /** 0..1 multiplier applied to the alpha of everything drawn. */
    public static float alpha = 1f;
    /** 0 = low, 1 = medium, 2 = high. Controls decorative effects (glow, radial light, stars, frost). */
    public static int quality = 1;

    // Everything outside the active scroll clip is skipped (big win on the long Settings page).
    private static boolean cullOn;
    private static int cullTop, cullBottom;

    public static void setCull(int top, int bottom) {
        cullOn = true;
        cullTop = top - 24;
        cullBottom = bottom + 24;
    }

    public static void clearCull() {
        cullOn = false;
    }

    public static boolean culled(int y, int h) {
        return cullOn && (y + h < cullTop || y > cullBottom);
    }

    private static final int[][] INSETS = new int[64][];
    // Shared high-resolution masks used by the LyricsZymu Music Hub glass renderer.
    private static final Identifier GLASS_ROUND = Identifier.fromNamespaceAndPath("lyricszymu", "textures/gui/shape/round.png");
    private static final Identifier GLASS_RING = Identifier.fromNamespaceAndPath("lyricszymu", "textures/gui/shape/ring.png");

    /** inset[i] for each corner row i of a corner with radius r (cached). */
    private static int[] insets(int r) {
        if (r >= INSETS.length) r = INSETS.length - 1;
        int[] t = INSETS[r];
        if (t == null) {
            t = new int[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                t[i] = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            INSETS[r] = t;
        }
        return t;
    }

    private Draw() {}

    public static int argb(int rgb, float a) {
        int al = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    public static int col(int argb) {
        if (alpha >= 0.999f) return argb;
        int a = (int) (((argb >>> 24) & 255) * alpha);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) * (1 - t) + ((c2 >>> 24) & 255) * t);
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0 || culled(y, h)) return;
        g.fill(x, y, x + w, y + h, col(color));
    }

    private static int inset(int r, int i) {
        return insets(r)[i];
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0 || culled(y, h)) return;
        r = Math.min(Math.min(r, 40), Math.min(w, h) / 2);
        int c = col(color);
        if (r <= 0) {
            g.fill(x, y, x + w, y + h, c);
            return;
        }
        int[] in = insets(r);
        // merge consecutive corner rows that share the same inset into one fill (top and bottom)
        int i = 0;
        while (i < r) {
            int j = i;
            while (j + 1 < r && in[j + 1] == in[i]) j++;
            int rows = j - i + 1;
            g.fill(x + in[i], y + i, x + w - in[i], y + i + rows, c);
            g.fill(x + in[i], y + h - i - rows, x + w - in[i], y + h - i, c);
            i = j + 1;
        }
        g.fill(x, y + r, x + w, y + h - r, c);
    }

    /** High-resolution nine-slice glass surface, matching the Music Hub's rounded masks. */
    public static void glassRound(GuiGraphics g, int x, int y, int w, int h, int radius, int tint) {
        nineSlice(g, GLASS_ROUND, x, y, w, h, radius, tint);
        float strength = Math.max(0.35f, Math.min(1.5f, ((tint >>> 24) & 255) / 180.0f));
        LiquidGlassRenderer.overlay(g, x, y, w, h, radius, quality, 0x9C7BFF, strength);
    }

    /** Specular glass rim using the Music Hub's ring mask. */
    public static void glassOutline(GuiGraphics g, int x, int y, int w, int h, int radius, int tint) {
        nineSlice(g, GLASS_RING, x, y, w, h, radius, tint);
    }

    private static void nineSlice(GuiGraphics g, Identifier texture,
                                  int x, int y, int w, int h, int radius, int tint) {
        if (w <= 0 || h <= 0 || ((tint >>> 24) & 255) == 0) return;
        int c = Math.max(1, Math.min(Math.max(1, radius), Math.min(w, h) / 2));
        int mw = w - c * 2;
        int mh = h - c * 2;
        blitSlice(g, texture, x, y, 0, 0, c, c, 64, 64, tint);
        if (mw > 0) blitSlice(g, texture, x + c, y, 64, 0, mw, c, 8, 64, tint);
        blitSlice(g, texture, x + w - c, y, 72, 0, c, c, 64, 64, tint);
        if (mh > 0) {
            blitSlice(g, texture, x, y + c, 0, 64, c, mh, 64, 8, tint);
            if (mw > 0) blitSlice(g, texture, x + c, y + c, 64, 64, mw, mh, 8, 8, tint);
            blitSlice(g, texture, x + w - c, y + c, 72, 64, c, mh, 64, 8, tint);
        }
        blitSlice(g, texture, x, y + h - c, 0, 72, c, c, 64, 64, tint);
        if (mw > 0) blitSlice(g, texture, x + c, y + h - c, 64, 72, mw, c, 8, 64, tint);
        blitSlice(g, texture, x + w - c, y + h - c, 72, 72, c, c, 64, 64, tint);
    }

    private static void blitSlice(GuiGraphics g, Identifier texture,
                                  int x, int y, int u, int v, int w, int h,
                                  int sourceW, int sourceH, int tint) {
        if (w <= 0 || h <= 0) return;
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v,
                w, h, sourceW, sourceH, 136, 136, col(tint));
    }

    /** Rounded rectangle with a vertical gradient: 1 real gradient fill + a few corner bands. */
    public static void roundGradient(GuiGraphics g, int x, int y, int w, int h, int r, int top, int bottom) {
        if (w <= 0 || h <= 0 || culled(y, h)) return;
        r = Math.min(Math.min(r, 40), Math.min(w, h) / 2);
        if (r <= 0) {
            g.fillGradient(x, y, x + w, y + h, col(top), col(bottom));
            return;
        }
        int[] in = insets(r);
        int i = 0;
        while (i < r) {
            int j = i;
            while (j + 1 < r && in[j + 1] == in[i]) j++;
            int rows = j - i + 1;
            float tt = (i + rows / 2f) / Math.max(1, h - 1);
            g.fill(x + in[i], y + i, x + w - in[i], y + i + rows, col(lerp(top, bottom, tt)));
            float tb = (h - i - rows / 2f) / Math.max(1, h - 1);
            g.fill(x + in[i], y + h - i - rows, x + w - in[i], y + h - i, col(lerp(top, bottom, tb)));
            i = j + 1;
        }
        int midTop = lerp(top, bottom, r / (float) Math.max(1, h - 1));
        int midBot = lerp(top, bottom, (h - r) / (float) Math.max(1, h - 1));
        g.fillGradient(x, y + r, x + w, y + h - r, col(midTop), col(midBot));
    }

    /** 1px rounded outline. */
    public static void outline(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 1 || h <= 1 || culled(y, h)) return;
        r = Math.min(Math.min(r, 40), Math.min(w, h) / 2);
        int c = col(color);
        if (r <= 0) {
            g.fill(x, y, x + w, y + 1, c);
            g.fill(x, y + h - 1, x + w, y + h, c);
            g.fill(x, y + 1, x + 1, y + h - 1, c);
            g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
            return;
        }
        int prev = inset(r, 0);
        g.fill(x + prev, y, x + w - prev, y + 1, c);
        g.fill(x + prev, y + h - 1, x + w - prev, y + h, c);
        for (int i = 1; i < r; i++) {
            int in = inset(r, i);
            int end = Math.max(prev, in + 1);
            g.fill(x + in, y + i, x + end, y + i + 1, c);
            g.fill(x + w - end, y + i, x + w - in, y + i + 1, c);
            g.fill(x + in, y + h - i - 1, x + end, y + h - i, c);
            g.fill(x + w - end, y + h - i - 1, x + w - in, y + h - i, c);
            prev = in;
        }
        g.fill(x, y + r, x + 1, y + h - r, c);
        g.fill(x + w - 1, y + r, x + w, y + h - r, c);
    }

    /** Soft glow around a rounded rect: a few expanding translucent layers. */
    public static void glow(GuiGraphics g, int x, int y, int w, int h, int r, int rgb, float intensity) {
        if (intensity <= 0.01f || quality == 0 || culled(y, h)) return;
        int layers = quality == 1 ? 2 : 4;
        for (int k = layers; k >= 1; k--) {
            int d = quality == 1 ? k * 2 : k;
            float a = intensity * (quality == 1 ? 0.12f : 0.075f) * (layers + 1 - k) / layers;
            round(g, x - d, y - d, w + 2 * d, h + 2 * d, r + d, argb(rgb, a));
        }
    }

    public static void circle(GuiGraphics g, int cx, int cy, int r, int color) {
        if (culled(cy - r, r * 2)) return;
        if (r <= 0) {
            rect(g, cx, cy, 1, 1, color);
            return;
        }
        int c = col(color);
        int step = r > 12 ? Math.max(2, r / 8) : 1;   // big soft discs use thicker bands
        for (int dy = -r; dy <= r; dy += step) {
            int mid = Math.min(r, dy + step / 2);
            int half = (int) Math.round(Math.sqrt(Math.max(0, r * r - mid * mid + r * 0.4)));
            int hgt = Math.min(step, r - dy + 1);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + hgt, c);
        }
    }

    public static void ring(GuiGraphics g, int cx, int cy, int r, int color) {
        int c = col(color);
        int ri = Math.max(0, r - 1);
        for (int dy = -r; dy <= r; dy++) {
            int ho = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy + r * 0.4)));
            if (Math.abs(dy) >= ri) {
                g.fill(cx - ho, cy + dy, cx + ho + 1, cy + dy + 1, c);
            } else {
                int hi = (int) Math.round(Math.sqrt(Math.max(0, ri * ri - dy * dy + ri * 0.4)));
                if (hi >= ho) hi = ho - 1;
                g.fill(cx - ho, cy + dy, cx - hi, cy + dy + 1, c);
                g.fill(cx + hi + 1, cy + dy, cx + ho + 1, cy + dy + 1, c);
            }
        }
    }

    /** Radial glow: stacked translucent discs. */
    public static void radial(GuiGraphics g, int cx, int cy, int radius, int rgb, float peak) {
        if (quality == 0 || culled(cy - radius, radius * 2)) return;
        int steps = quality == 1 ? 3 : 6;
        for (int i = 0; i < steps; i++) {
            float t = i / (float) steps;
            int r = Math.max(1, (int) (radius * (1 - t)));
            circle(g, cx, cy, r, argb(rgb, peak / steps * 1.7f));
        }
    }

    public static void line(GuiGraphics g, float x0, float y0, float x1, float y1, int color) {
        int c = col(color);
        float dx = x1 - x0, dy = y1 - y0;
        int n = (int) Math.max(1, Math.ceil(Math.max(Math.abs(dx), Math.abs(dy))));
        for (int i = 0; i <= n; i++) {
            int px = Math.round(x0 + dx * i / n);
            int py = Math.round(y0 + dy * i / n);
            g.fill(px, py, px + 1, py + 1, c);
        }
    }

    /** Deterministic drifting star field. */
    public static void stars(GuiGraphics g, int x, int y, int w, int h, long timeMs, int count, int rgb) {
        starsLayer(g, x, y, w, h, timeMs, count, rgb, 1.0f, 0L);
    }

    /**
     * A depth layer for the menu's parallax star field. Each layer uses a stable seed,
     * independent drift speed and phase so the scene reads as layered space without
     * allocating particles or doing world/render-thread work each frame.
     */
    public static void starsLayer(GuiGraphics g, int x, int y, int w, int h,
                                  long timeMs, int count, int rgb, float depth, long seedOffset) {
        if (quality == 0 || w <= 0 || h <= 0) return;
        if (quality == 1) count = count * 2 / 5;
        if (quality == 2) count = Math.min(count, 120);
        long seed = 1234567L + seedOffset * 0x9E3779B97F4A7C15L;
        for (int i = 0; i < count; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float fx = ((seed >>> 33) & 0xFFFF) / 65535f;
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float fy = ((seed >>> 33) & 0xFFFF) / 65535f;
            float speed = (0.4f + (i % 5) * 0.25f) * depth;
            float drift = (timeMs / 1000f * speed * 0.6f) % h;
            int px = x + (int) (fx * w);
            int py = y + (int) ((fy * h + drift) % h);
            float tw = 0.35f + 0.65f * (float) (0.5 + 0.5 * Math.sin(timeMs / (600.0 / Math.max(0.25f, depth)) + i * 1.7));
            float alpha = depth < 0.7f ? 0.34f : depth > 1.25f ? 0.82f : 0.58f;
            rect(g, px, py, 1, 1, argb(rgb, alpha * tw));
            if (quality == 2 && depth > 1.2f && i % 13 == 0) {
                rect(g, px - 1, py, 3, 1, argb(rgb, 0.16f * tw));
                rect(g, px, py - 1, 1, 3, argb(rgb, 0.16f * tw));
            }
        }
    }
}
