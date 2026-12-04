package dev.nebula.server;

/**
 * Pure shockwave sizing rules, kept free of Minecraft types so they can be checked offline.
 *
 * <ul>
 *   <li>radius = min(5, (int) (distance / 3.0f))</li>
 *   <li>liftMax = min(4, (int) (distance / 4.0f))</li>
 * </ul>
 * The user's configured radius / lift height can only lower these values, never raise them past
 * the safety limits.
 */
public final class ShockwaveMath {
    public static final double MIN_FALL_DISTANCE = 3.0D;
    public static final int MAX_RADIUS = 5;
    public static final int MAX_LIFT = 4;

    private ShockwaveMath() {}

    public static boolean triggers(double fallDistance) {
        return Double.isFinite(fallDistance) && fallDistance >= MIN_FALL_DISTANCE;
    }

    public static int radius(double fallDistance, int configuredRadius) {
        int formula = Math.min(MAX_RADIUS, (int) ((float) fallDistance / 3.0F));
        return Math.max(0, Math.min(formula, Math.min(MAX_RADIUS, configuredRadius)));
    }

    public static int liftMax(double fallDistance, int configuredLift) {
        int formula = Math.min(MAX_LIFT, (int) ((float) fallDistance / 4.0F));
        return Math.max(0, Math.min(formula, Math.min(MAX_LIFT, configuredLift)));
    }

    /** Blocks closer to the centre rise higher; anything that would not rise at least one block stays put. */
    public static int liftAt(int liftMax, double distanceFromCentre) {
        return liftMax - (int) distanceFromCentre;
    }
}
