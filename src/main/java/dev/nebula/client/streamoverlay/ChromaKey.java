package dev.nebula.client.streamoverlay;

/** CPU fallback for overlay frames. Pixels are straight-alpha ARGB, not premultiplied.
 * Call on a decoding worker, never on the render thread. The caller owns the arrays.
 */
public final class ChromaKey {
    private ChromaKey() {}

    public record Settings(int rgb, float similarity, float smoothness,
                           float spill, float feather) {
        public Settings {
            rgb &= 0xFFFFFF;
            similarity = clamp(similarity);
            smoothness = clamp(smoothness);
            spill = clamp(spill);
            feather = clamp(feather);
        }
        public static Settings green() { return new Settings(0x00FF00, .22f, .12f, .65f, .08f); }
        public static Settings blue() { return new Settings(0x0000FF, .22f, .12f, .65f, .08f); }
    }

    private static float clamp(float v) {
        return Float.isFinite(v) ? Math.max(0f, Math.min(1f, v)) : 0f;
    }

    /** In-place; preserves existing alpha and produces transparent pixels for the key color.
     * Feather widens the soft transition around the key boundary.
     */
    public static void apply(int[] argb, int width, int height, Settings settings) {
        if (argb == null || settings == null || width <= 0 || height <= 0
                || (long) width * height > argb.length) throw new IllegalArgumentException("Invalid frame");
        float kr = ((settings.rgb() >> 16) & 255) / 255f;
        float kg = ((settings.rgb() >> 8) & 255) / 255f;
        float kb = (settings.rgb() & 255) / 255f;
        float low = settings.similarity();
        float high = Math.min(1f, low + Math.max(.001f, settings.smoothness() + settings.feather()));
        for (int i = 0, n = width * height; i < n; i++) {
            int p = argb[i], a = p >>> 24;
            if (a == 0) continue;
            float r = ((p >> 16) & 255) / 255f, g = ((p >> 8) & 255) / 255f, b = (p & 255) / 255f;
            float dr = r - kr, dg = g - kg, db = b - kb;
            float distance = (float) Math.sqrt((dr * dr + dg * dg + db * db) / 3f);
            float t = clamp((distance - low) / Math.max(.001f, high - low));
            float alpha = t * t * (3f - 2f * t);
            int outA = Math.round(a * alpha);
            if (outA == 0) { argb[i] = 0; continue; }
            // Suppress excess key-channel color near the matte edge only.
            float amount = settings.spill() * (1f - alpha);
            if (kg > kr && kg > kb) g -= Math.max(0f, g - Math.max(r, b)) * amount;
            else if (kb > kr && kb > kg) b -= Math.max(0f, b - Math.max(r, g)) * amount;
            else if (kr > kg && kr > kb) r -= Math.max(0f, r - Math.max(g, b)) * amount;
            argb[i] = (outA << 24) | (Math.round(clamp(r) * 255) << 16)
                    | (Math.round(clamp(g) * 255) << 8) | Math.round(clamp(b) * 255);
        }
    }
}
