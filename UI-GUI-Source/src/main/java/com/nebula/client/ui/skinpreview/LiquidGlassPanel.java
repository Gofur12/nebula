package com.nebula.client.ui.skinpreview; // TODO: sesuaikan dengan package client kamu

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/**
 * Latar ala "Liquid Glass" untuk panel preview skin, murni digambar lewat DrawContext
 * (tanpa shader khusus, jadi aman di Zalith / MobileGlues).
 *
 * Lapisan: glow luar -> badan kaca (gradien translusen) -> kilau atas -> glow aksen bawah
 *          -> pita kilau yang bergerak pelan (efek "cair") -> garis tepi gradien.
 *
 * Catatan: ini bukan blur sungguhan. Blur latar tetap dari background Screen vanilla,
 * atau dari renderer Liquid Glass milik Nebula kalau kamu colok lewat
 * SkinPreviewWidget#setBackdrop(...).
 */
public final class LiquidGlassPanel implements SkinPreviewWidget.Backdrop {

    private int accentRgb = 0x7C9CFF;
    private float opacity = 1f;
    private float glow = 1f;
    private int radius = 12;

    /** Warna aksen (RGB), samakan dengan tema aktif Nebula. */
    public LiquidGlassPanel accent(int rgb) { this.accentRgb = rgb & 0xFFFFFF; return this; }
    /** 0..1.5, makin kecil makin transparan. */
    public LiquidGlassPanel opacity(float v) { this.opacity = Math.max(0f, v); return this; }
    /** 0 = tanpa glow, 1 = normal. */
    public LiquidGlassPanel glow(float v) { this.glow = Math.max(0f, v); return this; }
    /** Radius sudut dalam piksel GUI. */
    public LiquidGlassPanel radius(int px) { this.radius = Math.max(2, px); return this; }

    @Override
    public void draw(DrawContext ctx, int x, int y, int w, int h, double time, float focus) {
        if (w < 8 || h < 8) return;
        int r = Math.min(radius, Math.min(w, h) / 2);
        int[] in = insets(r);

        drawOuterGlow(ctx, x, y, w, h, r, focus);
        drawBody(ctx, x, y, w, h, r, in);
        drawTopSheen(ctx, x, y, w, h, r, in);
        drawBottomGlow(ctx, x, y, w, h, r);
        drawLiquidSheen(ctx, x, y, w, h, r, time, focus);
        drawBorder(ctx, x, y, w, h, r, in, focus);
    }

    // ------------------------------------------------------------------
    //  Lapisan
    // ------------------------------------------------------------------

    private void drawOuterGlow(DrawContext ctx, int x, int y, int w, int h, int r, float focus) {
        if (glow <= 0f) return;
        for (int i = 4; i >= 1; i--) {
            float fall = 1f - (i - 1) / 4f * 0.6f;
            int a = Math.round(8f * glow * opacity * (0.45f + focus * 1.1f) * fall);
            if (a <= 0) continue;
            fillRound(ctx, x - i, y - i, w + 2 * i, h + 2 * i, r + i, argb(a, accentRgb));
        }
    }

    private void drawBody(DrawContext ctx, int x, int y, int w, int h, int r, int[] in) {
        float fr = r / (float) h;
        // bagian tengah (lurus)
        ctx.fillGradient(x, y + r, x + w, y + h - r, bodyAt(fr), bodyAt(1f - fr));
        // sudut membulat, per baris
        for (int i = 0; i < r; i++) {
            int inset = in[i];
            float f = (i + 0.5f) / h;
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, bodyAt(f));
            ctx.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, bodyAt(1f - f));
        }
    }

    private void drawTopSheen(DrawContext ctx, int x, int y, int w, int h, int r, int[] in) {
        int sh = Math.max(6, Math.round(h * 0.16f));
        for (int i = 0; i < sh; i++) {
            float t = i / (float) sh;
            int a = Math.round(0x34 * opacity * (1f - t) * (1f - t));
            if (a <= 0) continue;
            int inset = (i + 1 < r ? in[i + 1] : 0) + 2;
            ctx.fill(x + inset, y + 1 + i, x + w - inset, y + 2 + i, argb(a, 0xFFFFFF));
        }
    }

    private void drawBottomGlow(DrawContext ctx, int x, int y, int w, int h, int r) {
        if (glow <= 0f) return;
        int bh = Math.round(h * 0.22f);
        int endA = Math.round(0x2A * glow * opacity);
        ctx.fillGradient(x + r, y + h - bh - 2, x + w - r, y + h - 2,
                argb(0, accentRgb), argb(endA, accentRgb));
    }

    /** Pita kilau diagonal yang menyapu pelan dari kiri ke kanan (~7 detik per sapuan). */
    private void drawLiquidSheen(DrawContext ctx, int x, int y, int w, int h, int r, double time, float focus) {
        double p = (time % 7.0) / 7.0;
        float bandW = w * 0.22f;
        float travel = w + h * 0.45f + bandW * 2f;
        float center = x - bandW + (float) (p * travel);
        int a = Math.round(0x0A * opacity * (1f + focus));
        if (a <= 0) return;

        ctx.enableScissor(x + 1, y + r, x + w - 1, y + h - r);
        for (int row = y + r; row < y + h - r; row += 2) {
            float skew = (row - y) * 0.45f; // miring "/"
            float bx = center - skew;
            for (int k = 0; k < 4; k++) {
                float bw = bandW * (1f - k * 0.22f);
                ctx.fill(Math.round(bx - bw / 2f), row, Math.round(bx + bw / 2f), row + 2, argb(a, 0xFFFFFF));
            }
        }
        ctx.disableScissor();
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int r, int[] in, float focus) {
        float fr = r / (float) h;
        // sisi atas / bawah
        ctx.fill(x + in[0], y, x + w - in[0], y + 1, borderAt(0f, focus));
        ctx.fill(x + in[0], y + h - 1, x + w - in[0], y + h, borderAt(1f, focus));
        // busur sudut
        for (int i = 1; i < r; i++) {
            int thick = Math.max(1, in[i - 1] - in[i]);
            float f = (i + 0.5f) / h;
            int top = borderAt(f, focus);
            int bot = borderAt(1f - f, focus);
            ctx.fill(x + in[i], y + i, x + in[i] + thick, y + i + 1, top);
            ctx.fill(x + w - in[i] - thick, y + i, x + w - in[i], y + i + 1, top);
            ctx.fill(x + in[i], y + h - 1 - i, x + in[i] + thick, y + h - i, bot);
            ctx.fill(x + w - in[i] - thick, y + h - 1 - i, x + w - in[i], y + h - i, bot);
        }
        // sisi kiri / kanan
        int c1 = borderAt(fr, focus);
        int c2 = borderAt(1f - fr, focus);
        ctx.fillGradient(x, y + r, x + 1, y + h - r, c1, c2);
        ctx.fillGradient(x + w - 1, y + r, x + w, y + h - r, c1, c2);
    }

    // ------------------------------------------------------------------
    //  Warna
    // ------------------------------------------------------------------

    /** Badan kaca: atas putih-kebiruan tipis, bawah gelap kebiruan agak pekat. */
    private int bodyAt(float f) {
        int top = argb(Math.round(0x2C * opacity), mixRgb(0xFFFFFF, accentRgb, 0.18f));
        int bot = argb(Math.round(0x46 * opacity), mixRgb(0x0B1020, accentRgb, 0.20f));
        return lerpArgb(top, bot, f);
    }

    /** Tepi: terang di atas, memudar ke aksen di bawah; makin terang saat hover / drag. */
    private int borderAt(float f, float focus) {
        float boost = 0.75f + 0.25f * focus;
        int top = argb(Math.round(0xB0 * opacity * boost), 0xFFFFFF);
        int bot = argb(Math.round(0x48 * opacity * boost), mixRgb(0xFFFFFF, accentRgb, 0.55f));
        return lerpArgb(top, bot, f);
    }

    private static int argb(int a, int rgb) {
        return (MathHelper.clamp(a, 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int mixRgb(int a, int b, float t) {
        int r = Math.round(MathHelper.lerp(t, (a >> 16) & 0xFF, (b >> 16) & 0xFF));
        int g = Math.round(MathHelper.lerp(t, (a >> 8) & 0xFF, (b >> 8) & 0xFF));
        int bl = Math.round(MathHelper.lerp(t, a & 0xFF, b & 0xFF));
        return (r << 16) | (g << 8) | bl;
    }

    private static int lerpArgb(int a, int b, float t) {
        t = MathHelper.clamp(t, 0f, 1f);
        int aa = Math.round(MathHelper.lerp(t, (a >>> 24) & 0xFF, (b >>> 24) & 0xFF));
        int rr = Math.round(MathHelper.lerp(t, (a >> 16) & 0xFF, (b >> 16) & 0xFF));
        int gg = Math.round(MathHelper.lerp(t, (a >> 8) & 0xFF, (b >> 8) & 0xFF));
        int bb = Math.round(MathHelper.lerp(t, a & 0xFF, b & 0xFF));
        return (aa << 24) | (rr << 16) | (gg << 8) | bb;
    }

    // ------------------------------------------------------------------
    //  Bentuk
    // ------------------------------------------------------------------

    /** inset[i] = berapa piksel baris ke-i (dari tepi luar) menjorok ke dalam, untuk sudut bulat radius r. */
    private static int[] insets(int r) {
        int[] a = new int[r];
        for (int i = 0; i < r; i++) {
            float dy = r - i - 0.5f;
            a[i] = Math.round(r - (float) Math.sqrt(Math.max(0f, r * r - dy * dy)));
        }
        return a;
    }

    /** Rounded rect solid satu warna. */
    private static void fillRound(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        int[] in = insets(r);
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            ctx.fill(x + in[i], y + i, x + w - in[i], y + i + 1, color);
            ctx.fill(x + in[i], y + h - 1 - i, x + w - in[i], y + h - i, color);
        }
    }
}
