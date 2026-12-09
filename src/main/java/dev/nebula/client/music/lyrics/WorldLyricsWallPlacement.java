package dev.nebula.client.music.lyrics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Bounded WALL placement adaptation of LyricsZymu wallPlace()/fitToSurface().
 * Selects a nearby vertical block face, then validates the complete text plane
 * against collision geometry. Sampling and raycasts are cached between ticks.
 */
final class WorldLyricsWallPlacement {
    private static final long REFRESH_TICKS = 10L;
    private static final int MAX_CACHE_ENTRIES = 64;
    private static final Map<Long, Cached> CACHE = new HashMap<>();

    private WorldLyricsWallPlacement() {}

    static Placement resolve(Level level, Vec3 camera, float yaw, float pitch,
                             float width, float height, long tick, long key) {
        Cached cached = CACHE.get(key);
        if (cached != null && tick - cached.tick < REFRESH_TICKS
                && cached.camera.distanceToSqr(camera) < 0.25
                && Math.abs(wrap(cached.yaw - yaw)) < 5f
                && Math.abs(cached.pitch - pitch) < 5f) return cached.placement;

        Placement best = null;
        float bestScore = -Float.MAX_VALUE;
        // Source wallPlace uses ten view-directed raycasts. Keep the same bounded
        // candidate count but bias the first ray toward the player's current view.
        for (int i = 0; i < 10; i++) {
            float candidateYaw = yaw + (i == 0 ? 0f : seeded(key, i) * 35f);
            float candidatePitch = clamp(pitch * 0.5f + (i == 0 ? 0f : seeded(key, i + 17) * 12f), -30f, 25f);
            Vec3 direction = direction(candidateYaw, candidatePitch);
            BlockHitResult hit = level.clip(new ClipContext(camera,
                    camera.add(direction.scale(16.0)), ClipContext.Block.OUTLINE,
                    ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (hit.getType() != HitResult.Type.BLOCK) continue;
            Direction face = hit.getDirection();
            if (face.getAxis() == Direction.Axis.Y) continue;
            double distance = hit.getLocation().distanceTo(camera);
            if (distance < 2.5 || distance > 16.0) continue;

            Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
            Vec3 tangent = new Vec3(-normal.z, 0.0, normal.x);
            Vec3 base = hit.getLocation().add(normal.scale(0.045));
            // Match LyricsZymu wallPlace(): derive yaw from the hit-face normal, then
            // rotate the local text plane with the source's rotationYXZ convention.
            float surfaceYaw = (float) Math.toDegrees(Math.atan2(normal.z, -normal.x));
            Quaternionf facing = new Quaternionf().rotationYXZ(
                    (float) Math.PI - (float) Math.toRadians(surfaceYaw), 0f, 0f);
            Placement fitted = fitToSurface(level, base, normal, facing, width, height, face);
            if (fitted == null) continue;
            float anglePenalty = Math.abs(wrap(candidateYaw - yaw)) * 1.8f
                    + Math.abs(candidatePitch - pitch) * 0.6f;
            float crowd = crowdPenalty(fitted.position(), key, tick);
            float edge = edgePenalty(level, hit.getBlockPos(), normal, tangent);
            float score = 1000f - (float)Math.abs(distance - 6.0) * 20f - anglePenalty
                    - (1f - fitted.fit()) * 180f - crowd - edge;
            if (score > bestScore) {
                bestScore = score;
                best = fitted;
            }
        }

        if (best == null) {
            // LyricsZymu's second-stage fallback searches for a walkable horizontal
            // surface above the view ray before falling back to a free-floating anchor.
            best = resolveHorizontalFallback(level, camera, yaw, width, height, key, tick);
        }
        if (best == null) {
            Vec3 fallback = camera.add(direction(yaw, clamp(pitch, -20f, 20f)).scale(6.0));
            float crowd = crowdPenalty(fallback, key, tick);
            float fallbackFit = crowd > 420f ? 0.35f : 0.5f;
            best = new Placement(fallback,
                    new Quaternionf().rotationY((float)Math.toRadians(yaw)), fallbackFit, null);
        }
        CACHE.put(key, new Cached(tick, camera, yaw, pitch, best));
        if (CACHE.size() > MAX_CACHE_ENTRIES) {
            Iterator<Long> it = CACHE.keySet().iterator();
            while (CACHE.size() > MAX_CACHE_ENTRIES / 2 && it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        return best;
    }

    static void clear() { CACHE.clear(); }


    /**
     * Ports the source's eight-candidate horizontal fallback: probe above the
     * forward view, raycast down to an UP face, then reject candidates whose
     * camera-to-surface path is visibly obstructed.
     */
    private static Placement resolveHorizontalFallback(Level level, Vec3 camera,
                                                       float yaw, float width, float height, long key, long tick) {
        Placement best = null;
        float bestScore = -Float.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            float candidateYaw = yaw + (i == 0 ? 0f : seeded(key, 230 + i * 2) * 25f);
            double distance = 4.5 + unitSeed(key, 231 + i * 2) * 2.5;
            Vec3 forward = direction(candidateYaw, 0f);
            Vec3 above = camera.add(forward.x * distance, 1.0, forward.z * distance);
            Vec3 down = above.add(0.0, -8.0, 0.0);
            BlockHitResult floor = level.clip(new ClipContext(above, down,
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (floor.getType() != HitResult.Type.BLOCK || floor.getDirection() != Direction.UP) continue;

            Vec3 anchor = floor.getLocation().add(0.0, 0.04, 0.0);
            BlockHitResult obstruction = level.clip(new ClipContext(camera, anchor,
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (obstruction.getType() == HitResult.Type.BLOCK
                    && obstruction.getLocation().distanceTo(anchor) <= 0.3) continue;

            float towardCamera = (float)Math.toDegrees(Math.atan2(
                    -(anchor.z - camera.z), anchor.x - camera.x));
            Quaternionf facing = new Quaternionf().rotationYXZ(
                    (float)Math.PI - (float)Math.toRadians(towardCamera),
                    -(float)(Math.PI * 0.5), 0f);
            Placement fitted = fitToSurface(level, anchor, new Vec3(0, 1, 0),
                    facing, width, height, Direction.UP);
            if (fitted == null) continue;
            float score = (i == 0 ? 50f : 0f)
                    - (1f - fitted.fit()) * 180f
                    - crowdPenalty(fitted.position(), key, tick);
            if (score <= bestScore) continue;
            bestScore = score;
            best = fitted;
        }
        return best;
    }

    private static double unitSeed(long seed, int salt) {
        return (seeded(seed, salt) + 1.0) * 0.5;
    }

    /** Source crowd(): penalize placements within 3.5 blocks of another cached lyric. */
    private static float crowdPenalty(Vec3 candidate, long currentKey, long tick) {
        float penalty = 0f;
        for (Map.Entry<Long, Cached> entry : CACHE.entrySet()) {
            Cached cached = entry.getValue();
            if (entry.getKey() == currentKey || tick - cached.tick > REFRESH_TICKS * 2L) continue;
            double distance = candidate.distanceTo(cached.placement.position());
            if (distance < 3.5) penalty += (float)(3.5 - distance) * 160f;
        }
        return penalty;
    }

    /** Source wallPlace lateral-clearance penalties, adapted to collision shapes. */
    private static float edgePenalty(Level level, BlockPos hitPos, Vec3 normal, Vec3 tangent) {
        float penalty = 0f;
        for (int side = -2; side <= 2; side++) {
            if (side == 0) continue;
            Vec3 probe = Vec3.atCenterOf(hitPos).add(tangent.scale(side * 1.1))
                    .subtract(normal.scale(0.5));
            BlockPos behind = BlockPos.containing(probe);
            BlockPos front = BlockPos.containing(probe.add(normal.scale(1.0)));
            boolean supported = !level.getBlockState(behind).getCollisionShape(level, behind).isEmpty()
                    && emptyCollision(level, Vec3.atCenterOf(front));
            if (!supported) penalty += Math.abs(side) == 1 ? 260f : 120f;
        }
        return penalty;
    }

    /**
     * Source fitToSurface adaptation. Derives the text plane basis from the
     * actual surface quaternion, then searches descending fit scales and small
     * in-plane offsets. This also handles horizontal floor placements.
     */
    private static Placement fitToSurface(Level level, Vec3 anchor, Vec3 normal,
                                          Quaternionf facing, float width, float height,
                                          Direction face) {
        Vector3f rightVector = facing.transform(new Vector3f(1, 0, 0));
        Vector3f upVector = facing.transform(new Vector3f(0, 1, 0));
        Vec3 right = new Vec3(rightVector.x, rightVector.y, rightVector.z).normalize();
        Vec3 up = new Vec3(upVector.x, upVector.y, upVector.z).normalize();
        float[] scales = {1f, 0.8f, 0.65f, 0.5f};
        double[] horizontalOffsets = {0.0, 0.5, -0.5, 1.0, -1.0};
        double[] verticalOffsets = {0.0, 0.5, -0.5};
        for (float scale : scales) {
            for (double yOffset : verticalOffsets) {
                for (double xOffset : horizontalOffsets) {
                    Vec3 candidate = anchor.add(right.scale(xOffset)).add(up.scale(yOffset));
                    if (fitsPlane(level, candidate, normal, right, up,
                            width * scale, height * scale)) {
                        return new Placement(candidate, new Quaternionf(facing), scale, face);
                    }
                }
            }
        }
        return null;
    }

    private static boolean fitsPlane(Level level, Vec3 anchor, Vec3 normal,
                                     Vec3 right, Vec3 up, float width, float height) {
        // Nine samples bound the collision-shape work while checking the full text plane.
        for (int ix = 0; ix < 3; ix++) {
            double x = ((ix / 2.0) - 0.5) * width;
            for (int iy = 0; iy < 3; iy++) {
                double y = ((iy / 2.0) - 0.5) * height;
                Vec3 surface = anchor.add(right.scale(x)).add(up.scale(y));
                if (!insideCollision(level, surface.subtract(normal.scale(0.30)))) return false;
                if (!emptyCollision(level, surface.add(normal.scale(0.30)))) return false;
            }
        }
        return true;
    }

    private static boolean insideCollision(Level level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.toAabbs().stream().anyMatch(box ->
                box.contains(point.x - pos.getX(), point.y - pos.getY(), point.z - pos.getZ()));
    }

    private static boolean emptyCollision(Level level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        if (shape.isEmpty()) return true;
        return shape.toAabbs().stream().noneMatch(box ->
                box.contains(point.x - pos.getX(), point.y - pos.getY(), point.z - pos.getZ()));
    }

    private static Vec3 direction(float yaw, float pitch) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
    }

    private static float seeded(long seed, int salt) {
        long value = seed ^ (salt * 0x9E3779B97F4A7C15L);
        value ^= value >>> 30; value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27; value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return ((value >>> 40) / (float)(1L << 24)) * 2f - 1f;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float wrap(float value) {
        value %= 360f;
        if (value >= 180f) value -= 360f;
        if (value < -180f) value += 360f;
        return value;
    }

    record Placement(Vec3 position, Quaternionf facing, float fit, Direction face) {}
    private record Cached(long tick, Vec3 camera, float yaw, float pitch, Placement placement) {}
}
