package dev.nebula.client.music.lyrics;

/**
 * Render-independent spatial anchor calculation adapted from LyricsZymu's
 * World3DLyrics.createSpatialLine and renderWorld billboard orientation.
 *
 * The caller must perform the Minecraft world raycast on the client thread and
 * pass its hit distance as {@code rayClearance}; this class deliberately has no
 * Minecraft dependency and never accesses world/render state.
 */
public final class World3DLyricsPlacement {
    private static final double BASE_DISTANCE = 3.5;
    private static final double DISTANCE_VARIANCE = 1.5;
    private static final double MIN_DISTANCE = 2.0;
    private static final double MAX_DISTANCE = 5.0;
    private static final double PLAYER_EYE_OFFSET = 1.85;
    private static final double RANDOM_LATERAL_RANGE = 0.55;

    private World3DLyricsPlacement() {
    }

    /**
     * Computes a stable anchor for a lyric line.
     *
     * @param playerX player interpolated X position
     * @param playerFeetY player interpolated feet Y position
     * @param playerZ player interpolated Z position
     * @param playerYawDegrees Minecraft player yaw in degrees
     * @param distanceScale source-equivalent lyrics distance setting
     * @param randomPosition whether the source's small lateral variation is enabled
     * @param rayClearance distance to the first blocking block along the forward ray;
     *                     pass {@code Double.POSITIVE_INFINITY} when unobstructed
     * @param lineIndex stable lyric line index
     * @param songSequence stable song sequence identifier
     */
    public static Placement compute(
            double playerX,
            double playerFeetY,
            double playerZ,
            float playerYawDegrees,
            float distanceScale,
            boolean randomPosition,
            double rayClearance,
            long lineIndex,
            long songSequence
    ) {
        if (!finite(playerX, playerFeetY, playerZ) || !Float.isFinite(playerYawDegrees)) {
            return Placement.hidden();
        }

        long seed = lineIndex * 7919L + songSequence * 104729L;
        double distanceRandom = hash01(seed * 31L + 7L);
        double heightRandom = hash01(seed * 31L + 13L);
        double lateralRandom = hash01(seed * 31L + 29L);

        double distance = BASE_DISTANCE + distanceRandom * DISTANCE_VARIANCE;
        float scale = clamp(Float.isFinite(distanceScale) ? distanceScale : 1f, 0.75f, 1.35f);
        if (scale != 1f) {
            distance = clamp(distance * scale, BASE_DISTANCE, MAX_DISTANCE);
        }

        double yawRadians = Math.toRadians(playerYawDegrees);
        double forwardX = -Math.sin(yawRadians);
        double forwardZ = Math.cos(yawRadians);
        double rightX = -forwardZ;
        double rightZ = forwardX;
        double lateral = randomPosition
                ? (lateralRandom - 0.5) * RANDOM_LATERAL_RANGE : 0.0;
        double anchorY = playerFeetY + PLAYER_EYE_OFFSET + heightRandom * 0.6;

        // Mirrors the source's block raycast shortening: stop before the obstruction.
        if (Double.isFinite(rayClearance) && rayClearance >= 0.0
                && rayClearance < distance + 0.25) {
            distance = Math.max(MIN_DISTANCE, rayClearance - 0.45);
        }

        double anchorX = playerX + forwardX * distance + rightX * lateral;
        double anchorZ = playerZ + forwardZ * distance + rightZ * lateral;
        float fixedYaw = (float) Math.atan2(playerX - anchorX, playerZ - anchorZ);
        return new Placement(anchorX, anchorY, anchorZ, fixedYaw, 0f, distance, true);
    }

    /**
     * Calculates the source renderer's camera-facing or fixed-facing billboard angles.
     * Angles are radians and pitch is clamped to avoid near-vertical text planes.
     */
    public static Billboard billboard(
            Placement placement,
            double cameraX,
            double cameraY,
            double cameraZ,
            boolean followCamera
    ) {
        if (placement == null || !placement.visible()
                || !finite(cameraX, cameraY, cameraZ)) {
            return Billboard.hidden();
        }

        double dx = cameraX - placement.x();
        double dy = cameraY - placement.y();
        double dz = cameraZ - placement.z();
        float yaw;
        float pitch;
        if (followCamera) {
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            yaw = horizontal < 1.0e-4
                    ? placement.fixedYaw() : (float) Math.atan2(dx, dz);
            pitch = horizontal < 1.0e-4
                    ? 0f : (float) Math.atan2(-dy, horizontal);
            pitch = clamp(pitch, -0.85f, 0.85f);
        } else {
            double facing = Math.sin(placement.fixedYaw()) * dx
                    + Math.cos(placement.fixedYaw()) * dz;
            yaw = facing < 0.0
                    ? placement.fixedYaw() + (float) Math.PI : placement.fixedYaw();
            pitch = placement.fixedPitch();
        }
        return new Billboard(yaw, pitch, true);
    }

    private static double hash01(long value) {
        long mixed = value;
        mixed ^= mixed >>> 33;
        mixed *= 0xff51afd7ed558ccdL;
        mixed ^= mixed >>> 33;
        mixed *= 0xc4ceb9fe1a85ec53L;
        mixed ^= mixed >>> 33;
        return (mixed & 0x1fffffffffffffL) / (double) 0x20000000000000L;
    }

    private static boolean finite(double... values) {
        for (double value : values) {
            if (!Double.isFinite(value)) return false;
        }
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public record Placement(
            double x,
            double y,
            double z,
            float fixedYaw,
            float fixedPitch,
            double distance,
            boolean visible
    ) {
        private static Placement hidden() {
            return new Placement(0, 0, 0, 0, 0, 0, false);
        }
    }

    public record Billboard(float yaw, float pitch, boolean visible) {
        private static Billboard hidden() {
            return new Billboard(0, 0, false);
        }
    }
}
