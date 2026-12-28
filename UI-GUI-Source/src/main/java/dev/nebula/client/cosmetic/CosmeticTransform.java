package dev.nebula.client.cosmetic;

/**
 * Per-cosmetic placement. Every cosmetic owns its own instance, so editing the Teddy never moves
 * the cat ears. Axes as shown in the editor: X + = player's right, Y + = up, Z + = forward
 * (all in blocks, 1 block = 16 model pixels). Rotation is in degrees. Plain public fields so Gson
 * can read and write it directly.
 */
public final class CosmeticTransform {
    public static final float MAX_POS = 3f;
    public static final float MIN_SCALE = 0.05f;
    public static final float MAX_SCALE = 4f;
    public static final float MAX_ROT = 180f;

    public float x, y, z;
    public float scale = 1f;
    public float rotX, rotY, rotZ;

    public CosmeticTransform() {}

    public CosmeticTransform(float scale) {
        this.scale = scale;
    }

    public CosmeticTransform copy() {
        CosmeticTransform c = new CosmeticTransform();
        c.set(this);
        return c;
    }

    public void set(CosmeticTransform o) {
        x = o.x;
        y = o.y;
        z = o.z;
        scale = o.scale;
        rotX = o.rotX;
        rotY = o.rotY;
        rotZ = o.rotZ;
    }

    public void resetPosition() {
        x = 0f;
        y = 0f;
        z = 0f;
    }

    public void resetScale(float defaultScale) {
        scale = defaultScale;
    }

    public void resetRotation() {
        rotX = 0f;
        rotY = 0f;
        rotZ = 0f;
    }

    /** Replaces NaN / infinity and clamps every value to its supported range. */
    public void sanitize(float defaultScale) {
        x = clamp(fin(x, 0f), -MAX_POS, MAX_POS);
        y = clamp(fin(y, 0f), -MAX_POS, MAX_POS);
        z = clamp(fin(z, 0f), -MAX_POS, MAX_POS);
        scale = clamp(fin(scale, defaultScale), MIN_SCALE, MAX_SCALE);
        rotX = clamp(fin(rotX, 0f), -MAX_ROT, MAX_ROT);
        rotY = clamp(fin(rotY, 0f), -MAX_ROT, MAX_ROT);
        rotZ = clamp(fin(rotZ, 0f), -MAX_ROT, MAX_ROT);
    }

    public boolean sameAs(CosmeticTransform o) {
        return o != null && near(x, o.x) && near(y, o.y) && near(z, o.z) && near(scale, o.scale)
                && near(rotX, o.rotX) && near(rotY, o.rotY) && near(rotZ, o.rotZ);
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.0005f;
    }

    private static float fin(float v, float fallback) {
        return Float.isNaN(v) || Float.isInfinite(v) ? fallback : v;
    }

    public static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : Math.min(v, hi);
    }
}
