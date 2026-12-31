package dev.nebula.client.overlay;

/**
 * Chroma key di CPU, dijalankan di thread pekerja. Jarak warna dihitung pada bidang CbCr
 * sehingga bayangan dan pencahayaan yang tidak rata pada layar tetap ikut terhapus.
 * Tidak thread-safe: satu instance per thread.
 */
public final class ChromaKey {
    private static final int LUT_SHIFT = 4;
    private final int[] lut = new int[(2 * 256 * 256 >> LUT_SHIFT) + 1];
    private int keyCb, keyCr, dominant;
    private float builtSimilarity = -1, builtSmoothness = -1;
    private int builtColor = -1;
    private int[] alpha = new int[0];
    private int[] temp = new int[0];

    private static int cb(int r, int g, int b) { return (-38 * r - 74 * g + 112 * b) >> 8; }
    private static int cr(int r, int g, int b) { return (112 * r - 94 * g - 18 * b) >> 8; }

    private void prepare(int color, float similarity, float smoothness) {
        if (color == builtColor && similarity == builtSimilarity && smoothness == builtSmoothness) return;
        builtColor = color;
        builtSimilarity = similarity;
        builtSmoothness = smoothness;
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        keyCb = cb(r, g, b);
        keyCr = cr(r, g, b);
        dominant = g >= r && g >= b ? 1 : b >= r ? 2 : 0;
        float near = similarity * 160f;
        float soft = Math.max(1f, smoothness * 100f);
        for (int i = 0; i < lut.length; i++) {
            float d = (float) Math.sqrt((double) (i << LUT_SHIFT));
            float t = Math.max(0f, Math.min(1f, (d - near) / soft));
            lut[i] = Math.round(255f * t * t * (3f - 2f * t));
        }
    }

    /** @param src piksel ARGB sumber (tidak diubah). @param dst hasil ARGB, alpha nyata (bukan hitam). */
    public void apply(int[] src, int[] dst, int w, int h, OverlayItem item) {
        int n = w * h;
        if (!item.chroma) {
            System.arraycopy(src, 0, dst, 0, n);
            return;
        }
        prepare(item.keyColor, item.similarity, item.smoothness);
        if (alpha.length < n) {
            alpha = new int[n];
            temp = new int[n];
        }
        int max = lut.length - 1;
        for (int i = 0; i < n; i++) {
            int p = src[i];
            int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            int du = cb(r, g, b) - keyCb, dv = cr(r, g, b) - keyCr;
            alpha[i] = lut[Math.min(max, (du * du + dv * dv) >> LUT_SHIFT)];
        }
        if (item.feather > 0) feather(w, h, item.feather);
        int spill = Math.round(item.spill * 256f);
        for (int i = 0; i < n; i++) {
            int p = src[i];
            int a = alpha[i] * (p >>> 24) / 255;
            if (a == 0) {
                dst[i] = 0;
                continue;
            }
            int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            if (spill > 0) {
                if (dominant == 1) {
                    int limit = Math.max(r, b);
                    if (g > limit) g -= (g - limit) * spill >> 8;
                } else if (dominant == 2) {
                    int limit = Math.max(r, g);
                    if (b > limit) b -= (b - limit) * spill >> 8;
                } else {
                    int limit = Math.max(g, b);
                    if (r > limit) r -= (r - limit) * spill >> 8;
                }
            }
            dst[i] = a << 24 | r << 16 | g << 8 | b;
        }
    }

    /** Melunakkan tepi ke arah dalam: alpha tidak pernah naik, jadi latar tidak muncul lagi. */
    private void feather(int w, int h, int radius) {
        int size = radius * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w, sum = 0;
            for (int k = -radius; k <= radius; k++) sum += alpha[row + Math.max(0, Math.min(w - 1, k))];
            for (int x = 0; x < w; x++) {
                temp[row + x] = sum / size;
                sum += alpha[row + Math.min(w - 1, x + radius + 1)] - alpha[row + Math.max(0, x - radius)];
            }
        }
        for (int x = 0; x < w; x++) {
            int sum = 0;
            for (int k = -radius; k <= radius; k++) sum += temp[Math.max(0, Math.min(h - 1, k)) * w + x];
            for (int y = 0; y < h; y++) {
                int i = y * w + x;
                alpha[i] = Math.min(alpha[i], sum / size);
                sum += temp[Math.min(h - 1, y + radius + 1) * w + x] - temp[Math.max(0, y - radius) * w + x];
            }
        }
    }
}
