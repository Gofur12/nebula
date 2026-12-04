package dev.nebula.client.visual.cosmetic;

/**
 * Describes where each attachment slot sits in the vanilla player skeleton, so that
 * Bedrock geometry (authored in full-player space, feet at the origin, Y up) can be
 * expressed relative to a live Minecraft {@code ModelPart}.
 *
 * <p>Minecraft model space is Y-down with the model origin 24 pixels above the feet.
 * A Bedrock point {@code (bx, by, bz)} therefore lands at {@code (bx, 24 - by, bz)} in
 * model space. {@code ModelPart.translateAndRotate} moves the pose stack to the part's
 * pivot (including animation), so the remaining translation is simply the Bedrock
 * origin expressed relative to that pivot.</p>
 *
 * <p>This class deliberately has no Minecraft dependencies so the math can be unit
 * checked outside the game.</p>
 */
public final class CosmeticAttachment {
    /** Height of the model origin above the feet, in model pixels. */
    public static final float MODEL_ORIGIN_HEIGHT = 24.0f;

    private CosmeticAttachment() {}

    /**
     * Rest-pose pivot of the vanilla player part, in model pixels (model space, Y down).
     * These mirror {@code PlayerModel}: head/body at the origin, arms at x = +/-5 and
     * y = 2, legs at x = +/-1.9 and y = 12. (Slim arms sit 0.5 px lower; the difference
     * is below one pixel and is corrected with the per-item position setting.)
     */
    public static float[] restPivot(CosmeticLoadoutManager.Slot slot) {
        return switch (slot) {
            case HEAD, BODY -> new float[]{0.0f, 0.0f, 0.0f};
            case LEFT_HAND -> new float[]{5.0f, 2.0f, 0.0f};
            case RIGHT_HAND -> new float[]{-5.0f, 2.0f, 0.0f};
            case LEFT_LEG -> new float[]{1.9f, 12.0f, 0.0f};
            case RIGHT_LEG -> new float[]{-1.9f, 12.0f, 0.0f};
        };
    }

    /**
     * Translation, in model pixels, that must be applied after
     * {@code ModelPart.translateAndRotate} so that mesh vertices expressed as
     * {@code (bx, -by, bz)} land where the author placed them.
     */
    public static float[] originOffset(CosmeticLoadoutManager.Slot slot) {
        float[] pivot = restPivot(slot);
        return new float[]{-pivot[0], MODEL_ORIGIN_HEIGHT - pivot[1], -pivot[2]};
    }
}
