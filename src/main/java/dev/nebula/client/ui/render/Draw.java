package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;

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
    // Circle scanline geometry is independent of position and colour. Cache the
    // expensive square-root results for the small radii used by UI knobs and glows.
    private static final CircleShape[] CIRCLE_SHAPES = new CircleShape[129];

    private static final class CircleShape {
        final int[] dy;
        final int[] half;
        final int[] height;

        CircleShape(int radius) {
            int step = radius > 12 ? Math.max(2, radius / 8) : 1;
            int count = (radius * 2) / step + 1;
            dy = new int[count];
            half = new int[count];
            height = new int[count];
            int index = 0;
            for (int y = -radius; y <= radius; y += step) {
                int mid = Math.min(radius, y + step / 2);
                dy[index] = y;
                half[index] = (int) Math.round(Math.sqrt(Math.max(0,
                        radius * radius - mid * mid + radius * 0.4)));
                height[index] = Math.min(step, radius - y + 1);
                index++;
            }
        }
    }

    private static CircleShape circleShape(int radius) {
        CircleShape shape = CIRCLE_SHAPES[radius];
        if (shape == null) {
            shape = new CircleShape(radius);
            CIRCLE_SHAPES[radius] = shape;
        }
        return shape;
    }
    /** inset[i] for each corner row i of a corner with radius r (cached). */
    private static int[] insets(int r) {
        if (r >= INSETS.length) r = INSETS.length - 1;
        int[] t = INSETS[r];
        if (t == null) {
            t = new int[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                int raw = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
                // Pixel-modern stepped corners; glass layers and alpha remain unchanged.
                int step = r >= 10 ? 4 : 2;
                t[i] = Math.min(r, (raw + step - 1) / step * step);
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

    /** Rounded glass surface rendered with native fills; no external texture dependency. */
    public static void glassRound(GuiGraphics g, int x, int y, int w, int h, int radius, int tint) {
        if (w <= 0 || h <= 0 || culled(y, h)) return;
        NebulaConfig cfg = NebulaConfig.get();
        // Apply transparency to every glass layer, including the highlight and shadow.
        // Mixing with opaque white/black here used to force the final panel back to alpha=255.
        float opacity = 1.0f; // slider only affects the panel background (Ui.panel)
        int tintAlpha = (tint >>> 24) & 255;
        int translucentBase = ((Math.round(tintAlpha * opacity) & 255) << 24) | (tint & 0xFFFFFF);
        int highlight = argb(0xFFFFFF, 0.13f * opacity);
        int shadow = argb(0x080510, 0.20f * opacity);
        roundGradient(g, x, y, w, h, radius,
                lerp(translucentBase, highlight, 0.13f), lerp(translucentBase, shadow, 0.20f));
        // Frost control softens the surface with a restrained milky veil. True backdrop
        // Gaussian blur/refraction needs a framebuffer shader pass and is kept as a separate task.
        float frost = cfg.blur / 100.0f;
        if (frost > 0.001f && opacity > 0.001f && quality > 0) {
            int frostAlpha = Math.round((quality == 1 ? 0.035f : 0.055f) * frost * opacity * 255f);
            roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(1, h - 2), Math.max(0, radius - 1),
                    argb(0xFFFFFF, frostAlpha / 255.0f), argb(0xDCCEFF, frostAlpha / 510.0f));
        }
        // Strength is a real user control: zero disables specular/edge treatment;
        // 100 is the reference intensity and values above it are not possible in config.
        float strength = (cfg.glassStrength / 100.0f) * opacity
                * Math.max(0.35f, Math.min(1.5f, ((tint >>> 24) & 255) / 180.0f));
        LiquidGlassRenderer.overlay(g, x, y, w, h, radius, quality, 0x9C7BFF, strength);
        dioramaTrim(g, x, y, w, h, radius, strength);
    }

    /** Sharp stepped chassis details inspired by Nebula's animated container dioramas. */
    private static void dioramaTrim(GuiGraphics g, int x, int y, int w, int h, int radius, float strength) {
        if (quality <= 0 || strength <= 0.04f || w < 30 || h < 22) return;
        int violet = argb(0x9C7BFF, 0.22f * strength);
        int cyan = argb(0x69DFFF, 0.18f * strength);
        int shine = argb(0xFFFFFF, 0.20f * strength);
        // Thin double rails preserve the transparent glass body while giving it a machined frame.
        rect(g, x + 8, y + 1, Math.max(1, w - 16), 1, shine);
        rect(g, x + 11, y + 3, Math.max(1, w - 22), 1, violet);
        rect(g, x + 8, y + h - 2, Math.max(1, w - 16), 1, cyan);
        rect(g, x + 1, y + 8, 1, Math.max(1, h - 16), violet);
        rect(g, x + w - 2, y + 8, 1, Math.max(1, h - 16), cyan);
        // Pixel-stepped corner terminals stay crisp; no text, icon, or slot is blurred.
        rect(g, x + 3, y + 5, 5, 1, shine);
        rect(g, x + 3, y + 5, 1, 5, violet);
        rect(g, x + w - 8, y + 5, 5, 1, shine);
        rect(g, x + w - 4, y + 5, 1, 5, cyan);
        rect(g, x + 3, y + h - 6, 5, 1, violet);
        rect(g, x + 3, y + h - 10, 1, 5, violet);
        rect(g, x + w - 8, y + h - 6, 5, 1, cyan);
        rect(g, x + w - 4, y + h - 10, 1, 5, cyan);
    }

    /** Fine specular rim, drawn procedurally to avoid missing texture assets. */
    public static void glassOutline(GuiGraphics g, int x, int y, int w, int h, int radius, int tint) {
        if (w <= 1 || h <= 1) return;
        float opacity = 1.0f;
        int tintAlpha = Math.round(((tint >>> 24) & 255) * opacity);
        outline(g, x, y, w, h, radius, (tintAlpha << 24) | (tint & 0xFFFFFF));
        outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1),
                argb(0xFFFFFF, Math.min(0.24f, ((tint >>> 24) & 255) / 255.0f * 0.45f * opacity)));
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
        if (r < CIRCLE_SHAPES.length) {
            CircleShape shape = circleShape(r);
            for (int i = 0; i < shape.dy.length; i++) {
                int y = cy + shape.dy[i];
                g.fill(cx - shape.half[i], y, cx + shape.half[i] + 1,
                        y + shape.height[i], c);
            }
            return;
        }
        // Uncommon large circles retain the original calculation without growing the cache.
        int step = r > 12 ? Math.max(2, r / 8) : 1;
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
        // One smooth pre-baked falloff, tinted: no visible discs or banding.
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SOFT_GLOW, cx - radius, cy - radius,
                0f, 0f, radius * 2, radius * 2, radius * 2, radius * 2, col(argb(rgb, Math.min(1f, peak * 1.6f))));
    }

    private static final net.minecraft.resources.Identifier SOFT_GLOW = net.minecraft.resources.Identifier
            .fromNamespaceAndPath(dev.nebula.client.NebulaClient.MOD_ID, "textures/gui/soft_glow.png");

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

    /** 2px-grid line used by the pixel-modern icon set. */
    public static void pixelLine(GuiGraphics g, float x0, float y0, float x1, float y1, int color) {
        int x = Math.round(x0 / 2f) * 2, y = Math.round(y0 / 2f) * 2;
        int tx = Math.round(x1 / 2f) * 2, ty = Math.round(y1 / 2f) * 2;
        int dx = Math.abs(tx - x), sx = x < tx ? 2 : -2;
        int dy = -Math.abs(ty - y), sy = y < ty ? 2 : -2;
        int err = dx + dy, c = col(color);
        while (true) {
            g.fill(x, y, x + 2, y + 2, c);
            if (x == tx && y == ty) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x += sx; }
            if (e2 <= dx) { err += dx; y += sy; }
        }
    }

    /** Stepped 2px-grid disc for pixel iconography (not used by glass highlights). */
    public static void pixelCircle(GuiGraphics g, int cx, int cy, int radius, int color) {
        if (radius <= 0) { rect(g, cx, cy, 2, 2, color); return; }
        int r = Math.max(1, Math.round(radius / 2f)) * 2, c = col(color);
        for (int dy = -r; dy <= r; dy += 2) {
            int half = (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)) / 2f) * 2;
            g.fill(cx - half, cy + dy, cx + half + 2, cy + dy + 2, c);
        }
    }

    /** Stepped hollow ring on a 2px grid. */
    public static void pixelRing(GuiGraphics g, int cx, int cy, int radius, int color) {
        int r = Math.max(2, Math.round(radius / 2f) * 2), inner = Math.max(0, r - 2), c = col(color);
        for (int dy = -r; dy <= r; dy += 2) {
            int outer = (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)) / 2f) * 2;
            int inside = Math.abs(dy) >= inner || inner == 0 ? -1 : (int)Math.floor(Math.sqrt(Math.max(0, inner * inner - dy * dy)) / 2f) * 2;
            if (inside < 0) g.fill(cx - outer, cy + dy, cx + outer + 2, cy + dy + 2, c);
            else { g.fill(cx - outer, cy + dy, cx - inside, cy + dy + 2, c); g.fill(cx + inside + 2, cy + dy, cx + outer + 2, cy + dy + 2, c); }
        }
    }
    /** Cached deterministic star coordinates; only animated drift/twinkle is evaluated per frame. */
    private static final StarPositions[] STAR_LAYERS = {
            new StarPositions(0L), new StarPositions(11L), new StarPositions(23L),
            new StarPositions(37L)
    };

    private static final class StarPositions {
        final long seedOffset;
        int count = -1;
        float[] x = new float[0];
        float[] y = new float[0];

        StarPositions(long seedOffset) { this.seedOffset = seedOffset; }

        void ensure(int requested) {
            if (count == requested) return;
            count = requested;
            x = new float[requested];
            y = new float[requested];
            long seed = 1234567L + seedOffset * 0x9E3779B97F4A7C15L;
            for (int i = 0; i < requested; i++) {
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                x[i] = ((seed >>> 33) & 0xFFFF) / 65535f;
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                y[i] = ((seed >>> 33) & 0xFFFF) / 65535f;
            }
        }
    }

    private static StarPositions starPositions(long seedOffset) {
        for (StarPositions layer : STAR_LAYERS) {
            if (layer.seedOffset == seedOffset) return layer;
        }
        return STAR_LAYERS[0];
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
        StarPositions positions = starPositions(seedOffset);
        positions.ensure(count);
        for (int i = 0; i < count; i++) {
            float fx = positions.x[i];
            float fy = positions.y[i];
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
