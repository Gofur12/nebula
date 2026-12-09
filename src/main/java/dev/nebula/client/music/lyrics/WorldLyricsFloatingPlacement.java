package dev.nebula.client.music.lyrics;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Bounded adaptation of LyricsZymu WorldLyrics.keepOutOfBlocks/wordsInBlocks.
 * Samples the billboard plane against actual block collision shapes, then tries
 * nearer anchors and finally raised anchors. Results are cached for a few ticks
 * so the world-render callback does not repeatedly scan blocks on mobile devices.
 */
final class WorldLyricsFloatingPlacement {
    private static final long REFRESH_TICKS = 8L;
    private static final int MAX_CACHE_ENTRIES = 96;
    private static final Map<Long, Cached> CACHE = new HashMap<>();

    private WorldLyricsFloatingPlacement() {}

    static Vec3 resolve(Level level, Vec3 camera, Vec3 desired, Quaternionf facing,
                        float width, float height, long tick, long key) {
        Cached cached = CACHE.get(key);
        if (cached != null && tick - cached.tick < REFRESH_TICKS
                && cached.camera.distanceToSqr(camera) < 0.16
                && cached.desired.distanceToSqr(desired) < 0.16) {
            return cached.position;
        }

        Vec3 result = desired;
        Vec3 delta = desired.subtract(camera);
        double distance = delta.length();
        if (distance > 0.001 && intersects(level, desired, facing, width, height)) {
            Vec3 direction = delta.scale(1.0 / distance);
            boolean found = false;
            // Source-inspired inward search, bounded by its 0.4-block step.
            for (double d = distance - 0.4; d >= 1.8; d -= 0.4) {
                Vec3 candidate = camera.add(direction.scale(d));
                if (!intersects(level, candidate, facing, width, height)) {
                    result = candidate;
                    found = true;
                    break;
                }
            }
            // If the forward ray is obstructed, try a small vertical clearance.
            if (!found) {
                for (double rise = 0.5; rise <= 3.01; rise += 0.5) {
                    Vec3 candidate = desired.add(0.0, rise, 0.0);
                    if (!intersects(level, candidate, facing, width, height)) {
                        result = candidate;
                        found = true;
                        break;
                    }
                }
            }
        }

        CACHE.put(key, new Cached(tick, camera, desired, result));
        if (CACHE.size() > MAX_CACHE_ENTRIES) {
            Iterator<Map.Entry<Long, Cached>> it = CACHE.entrySet().iterator();
            while (CACHE.size() > MAX_CACHE_ENTRIES / 2 && it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        return result;
    }

    static void clear() {
        CACHE.clear();
    }

    private static boolean intersects(Level level, Vec3 anchor, Quaternionf facing,
                                      float width, float height) {
        // A 3x3 grid is a deliberate mobile-friendly approximation of the source's
        // denser 0.2-block sampling. The actual VoxelShape boxes are still respected.
        for (int ix = 0; ix < 3; ix++) {
            for (int iy = 0; iy < 3; iy++) {
                float localX = (ix - 1) * width * 0.5f;
                float localY = (iy - 1) * height * 0.5f;
                Vector3f offset = facing.transform(new Vector3f(localX, localY, 0.0f));
                double x = anchor.x + offset.x;
                double y = anchor.y + offset.y;
                double z = anchor.z + offset.z;
                BlockPos pos = BlockPos.containing(x, y, z);
                VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
                if (shape.isEmpty()) continue;
                Vec3 local = new Vec3(x - pos.getX(), y - pos.getY(), z - pos.getZ());
                for (AABB box : shape.toAabbs()) {
                    if (box.contains(local)) return true;
                }
            }
        }
        return false;
    }

    private record Cached(long tick, Vec3 camera, Vec3 desired, Vec3 position) {}
}
