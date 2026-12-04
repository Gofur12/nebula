package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonObject;

/**
 * Per-cosmetic placement settings. Every value is relative to the asset as it was
 * authored, so the defaults (all zero, scale 1) always preserve the original size
 * and position.
 *
 * <ul>
 *   <li>Position is in Bedrock model pixels (1/16 block), Y-up like the source geometry.</li>
 *   <li>Rotation is in degrees and uses the same axis convention as Bedrock bone rotation.</li>
 *   <li>Scale is a multiplier. The effective scale per axis is {@code uniform * axis}.</li>
 * </ul>
 *
 * Rotation and scale pivot around the centre of the asset's own bounding box, so
 * enlarging a cosmetic grows it in place instead of pushing it away from the body.
 */
public record CosmeticTransform(float posX, float posY, float posZ,
                                float rotX, float rotY, float rotZ,
                                float scaleX, float scaleY, float scaleZ,
                                float uniform) {
    public static final float MAX_POSITION = 64.0f;
    public static final float MIN_SCALE = 0.05f;
    public static final float MAX_SCALE = 8.0f;

    public static final CosmeticTransform IDENTITY =
            new CosmeticTransform(0, 0, 0, 0, 0, 0, 1, 1, 1, 1);

    public CosmeticTransform {
        posX = clamp(posX, -MAX_POSITION, MAX_POSITION);
        posY = clamp(posY, -MAX_POSITION, MAX_POSITION);
        posZ = clamp(posZ, -MAX_POSITION, MAX_POSITION);
        rotX = wrapDegrees(rotX);
        rotY = wrapDegrees(rotY);
        rotZ = wrapDegrees(rotZ);
        scaleX = clamp(scaleX, MIN_SCALE, MAX_SCALE);
        scaleY = clamp(scaleY, MIN_SCALE, MAX_SCALE);
        scaleZ = clamp(scaleZ, MIN_SCALE, MAX_SCALE);
        uniform = clamp(uniform, MIN_SCALE, MAX_SCALE);
    }

    public float effectiveScaleX() { return clamp(scaleX * uniform, MIN_SCALE, MAX_SCALE); }
    public float effectiveScaleY() { return clamp(scaleY * uniform, MIN_SCALE, MAX_SCALE); }
    public float effectiveScaleZ() { return clamp(scaleZ * uniform, MIN_SCALE, MAX_SCALE); }

    public boolean isIdentity() { return this.equals(IDENTITY); }

    public CosmeticTransform withPosition(float x, float y, float z) {
        return new CosmeticTransform(x, y, z, rotX, rotY, rotZ, scaleX, scaleY, scaleZ, uniform);
    }

    public CosmeticTransform withRotation(float x, float y, float z) {
        return new CosmeticTransform(posX, posY, posZ, x, y, z, scaleX, scaleY, scaleZ, uniform);
    }

    public CosmeticTransform withAxisScale(float x, float y, float z) {
        return new CosmeticTransform(posX, posY, posZ, rotX, rotY, rotZ, x, y, z, uniform);
    }

    public CosmeticTransform withUniform(float value) {
        return new CosmeticTransform(posX, posY, posZ, rotX, rotY, rotZ, scaleX, scaleY, scaleZ, value);
    }

    /**
     * Optional placement hints that may be present at the top level of a cosmetic JSON:
     * {@code x, y, z} (model pixels), {@code pitch, yaw, roll} (degrees) and {@code scale}.
     * Missing or malformed values fall back to the identity so a bad definition can never
     * produce an oversized or microscopic model.
     */
    public static CosmeticTransform fromDefinition(JsonObject definition) {
        return new CosmeticTransform(
                number(definition, "x", 0), number(definition, "y", 0), number(definition, "z", 0),
                number(definition, "pitch", 0), number(definition, "yaw", 0), number(definition, "roll", 0),
                1, 1, 1, number(definition, "scale", 1));
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("px", posX);
        json.addProperty("py", posY);
        json.addProperty("pz", posZ);
        json.addProperty("rx", rotX);
        json.addProperty("ry", rotY);
        json.addProperty("rz", rotZ);
        json.addProperty("sx", scaleX);
        json.addProperty("sy", scaleY);
        json.addProperty("sz", scaleZ);
        json.addProperty("u", uniform);
        return json;
    }

    public static CosmeticTransform fromJson(JsonObject json) {
        return new CosmeticTransform(
                number(json, "px", 0), number(json, "py", 0), number(json, "pz", 0),
                number(json, "rx", 0), number(json, "ry", 0), number(json, "rz", 0),
                number(json, "sx", 1), number(json, "sy", 1), number(json, "sz", 1),
                number(json, "u", 1));
    }

    private static float number(JsonObject object, String key, float fallback) {
        try {
            if (object.has(key) && object.get(key).isJsonPrimitive()) {
                float value = object.get(key).getAsFloat();
                if (Float.isFinite(value)) return value;
            }
        } catch (RuntimeException ignored) {
            // Fall through to the default.
        }
        return fallback;
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return Math.max(min, Math.min(max, 0.0f < min ? min : 0.0f));
        return Math.max(min, Math.min(max, value));
    }

    private static float wrapDegrees(float value) {
        if (!Float.isFinite(value)) return 0.0f;
        float wrapped = value % 360.0f;
        if (wrapped >= 180.0f) wrapped -= 360.0f;
        if (wrapped < -180.0f) wrapped += 360.0f;
        return wrapped;
    }
}
