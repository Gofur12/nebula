package dev.nebula.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * BSL-like world outline: only the edges of the terrain shape (hill silhouettes, building corners,
 * tree crowns) get a line. Flat floors and walls stay clean, there is no per-block grid.
 */
public final class WorldOutlineRenderer {
    private static final int RADIUS = 16;
    private static final int MAX_RUN = 4;          // short runs keep the distance fade smooth
    private static final double LIFT = 0.004;      // pushes lines out of the block surface
    private static final int N = RADIUS * 2 + 2;   // cells per axis, one spare on each side

    private record Segment(double x1, double y1, double z1, double x2, double y2, double z2) {}

    private static final List<Segment> segments = new ArrayList<>();
    private static BlockPos center;
    private static Object world;
    private static int ticks;
    private static boolean registered;

    private WorldOutlineRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!NebulaFeatureRuntime.enabled("world_glow") || mc.level == null || mc.player == null) {
                segments.clear(); far.clear(); ordered = new ArrayList<>(); center = null; world = null; return;
            }
            if (world != mc.level) { far.clear(); ordered = new ArrayList<>(); }
            // Heightmap scans and sorting need not run on every client tick.
            if (world != mc.level || center == null || ticks % 5 == 0) updateFar(mc);
            // Refresh at most twice per second, even while moving.
            if (world == mc.level && center != null && (++ticks % 10) != 0) return;
            world = mc.level;
            center = mc.player.blockPosition();
            rebuild(mc);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(WorldOutlineRenderer::render);
    }

    // ---- far terrain: silhouettes from the heightmap, cached per chunk up to the render distance
    private record FarChunk(int cx, int cz, List<Segment> lines, long built) {}
    private static final java.util.Map<Long, FarChunk> far = new java.util.HashMap<>();
    private static List<FarChunk> ordered = new ArrayList<>();     // nearest first
    private static final int CHUNKS_PER_TICK = 6;
    private static final int MAX_LINES = 36_000;                   // farthest lines are dropped first
    private static final double FAR_LIFT = 0.03;

    private static void updateFar(Minecraft mc) {
        int view = mc.options.getEffectiveRenderDistance();
        int pcx = mc.player.blockPosition().getX() >> 4, pcz = mc.player.blockPosition().getZ() >> 4;
        long now = System.currentTimeMillis();
        far.values().removeIf(c -> Math.abs(c.cx() - pcx) > view || Math.abs(c.cz() - pcz) > view);
        int budget = CHUNKS_PER_TICK;
        for (int ring = 0; ring <= view && budget > 0; ring++)
            for (int dx = -ring; dx <= ring && budget > 0; dx++)
                for (int dz = -ring; dz <= ring && budget > 0; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    int cx = pcx + dx, cz = pcz + dz;
                    long key = ((long) cx << 32) | (cz & 0xffffffffL);
                    FarChunk old = far.get(key);
                    if (old != null && now - old.built() < 20_000) continue;
                    if (!mc.level.getChunkSource().hasChunk(cx, cz)) continue;
                    far.put(key, new FarChunk(cx, cz, buildFar(mc, cx, cz), now));
                    budget--;
                }
        List<FarChunk> list = new ArrayList<>(far.values());
        list.sort(java.util.Comparator.comparingInt(c -> (c.cx() - pcx) * (c.cx() - pcx) + (c.cz() - pcz) * (c.cz() - pcz)));
        ordered = list;
    }

    private static int top(Minecraft mc, int x, int z, int fallback) {
        if (!mc.level.getChunkSource().hasChunk(x >> 4, z >> 4)) return fallback;
        return mc.level.getChunk(x >> 4, z >> 4)
                .getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15) + 1;
    }

    /**
     * A line wherever the surface height steps, plus the vertical drop of tall cliffs. Straight
     * runs are merged into one long line, so a whole render distance stays cheap.
     */
    private static List<Segment> buildFar(Minecraft mc, int cx, int cz) {
        int x0 = cx << 4, z0 = cz << 4;
        int[][] h = new int[17][17];
        for (int i = 0; i <= 16; i++)
            for (int j = 0; j <= 16; j++) {
                if (i == 16 && j == 16) continue;
                h[i][j] = top(mc, x0 + i, z0 + j, i > 0 ? h[i - 1][j] : j > 0 ? h[i][j - 1] : 0);
            }
        List<Segment> out = new ArrayList<>();
        for (int i = 0; i < 16; i++) {          // edges running along z
            int start = 0, level = Integer.MIN_VALUE;
            for (int j = 0; j <= 16; j++) {
                int y = j < 16 && h[i][j] != h[i + 1][j] ? Math.max(h[i][j], h[i + 1][j]) : Integer.MIN_VALUE;
                if (y != level) {
                    if (level != Integer.MIN_VALUE)
                        out.add(new Segment(x0 + i + 1, level + FAR_LIFT, z0 + start, x0 + i + 1, level + FAR_LIFT, z0 + j));
                    level = y;
                    start = j;
                }
                if (j < 16 && Math.abs(h[i][j] - h[i + 1][j]) > 2)
                    out.add(new Segment(x0 + i + 1, Math.min(h[i][j], h[i + 1][j]), z0 + j,
                            x0 + i + 1, Math.max(h[i][j], h[i + 1][j]), z0 + j));
            }
        }
        for (int j = 0; j < 16; j++) {          // edges running along x
            int start = 0, level = Integer.MIN_VALUE;
            for (int i = 0; i <= 16; i++) {
                int y = i < 16 && h[i][j] != h[i][j + 1] ? Math.max(h[i][j], h[i][j + 1]) : Integer.MIN_VALUE;
                if (y != level) {
                    if (level != Integer.MIN_VALUE)
                        out.add(new Segment(x0 + start, level + FAR_LIFT, z0 + j + 1, x0 + i, level + FAR_LIFT, z0 + j + 1));
                    level = y;
                    start = i;
                }
                if (i < 16 && Math.abs(h[i][j] - h[i][j + 1]) > 2)
                    out.add(new Segment(x0 + i, Math.min(h[i][j], h[i][j + 1]), z0 + j + 1,
                            x0 + i, Math.max(h[i][j], h[i][j + 1]), z0 + j + 1));
            }
        }
        return out;
    }

    private static void rebuild(Minecraft mc) {
        segments.clear();
        int ox = center.getX() - RADIUS - 1, oy = center.getY() - RADIUS - 1, oz = center.getZ() - RADIUS - 1;
        boolean[][][] solid = new boolean[N][N][N];
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++)
                for (int z = 0; z < N; z++) {
                    cursor.set(ox + x, oy + y, oz + z);
                    // Unloaded chunks count as solid so the loading border does not get lines.
                    solid[x][y][z] = !mc.level.isLoaded(cursor)
                            || mc.level.getBlockState(cursor).isCollisionShapeFullBlock(mc.level, cursor);
                }

        int[] origin = {ox, oy, oz};
        int[] c = new int[3];
        for (int axis = 0; axis < 3; axis++) {
            int u = (axis + 1) % 3, v = (axis + 2) % 3;
            for (int i = 1; i < N; i++) {
                for (int j = 1; j < N; j++) {
                    int start = 0, shape = 0;
                    for (int k = 1; k <= N; k++) {
                        int next = 0;
                        if (k < N) {
                            c[axis] = k; c[u] = i - 1; c[v] = j - 1;
                            next = solid[c[0]][c[1]][c[2]] ? 1 : 0;
                            c[u] = i; if (solid[c[0]][c[1]][c[2]]) next |= 2;
                            c[v] = j; if (solid[c[0]][c[1]][c[2]]) next |= 8;
                            c[u] = i - 1; if (solid[c[0]][c[1]][c[2]]) next |= 4;
                            if (!isEdge(next)) next = 0;
                        }
                        if (shape != 0 && (next != shape || k - start >= MAX_RUN)) {
                            add(origin, axis, start, k, i, j, shape);
                            shape = 0;
                        }
                        if (shape == 0 && next != 0) { shape = next; start = k; }
                    }
                }
            }
        }
    }

    /** One solid neighbour = outer corner; two diagonal neighbours = touching corners. */
    private static boolean isEdge(int mask) {
        return Integer.bitCount(mask) == 1 || mask == 0b1001 || mask == 0b0110;
    }

    private static void add(int[] origin, int axis, int from, int to, int i, int j, int mask) {
        int u = (axis + 1) % 3, v = (axis + 2) % 3;
        double[] a = new double[3], b = new double[3];
        a[axis] = origin[axis] + from;
        b[axis] = origin[axis] + to;
        double du = 0, dv = 0;
        if (Integer.bitCount(mask) == 1) {   // lift away from the single solid block
            du = (mask == 1 || mask == 4) ? LIFT : -LIFT;
            dv = (mask == 1 || mask == 2) ? LIFT : -LIFT;
        }
        a[u] = b[u] = origin[u] + i + du;
        a[v] = b[v] = origin[v] + j + dv;
        segments.add(new Segment(a[0], a[1], a[2], b[0], b[1], b[2]));
    }

    private static void render(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (!NebulaFeatureRuntime.enabled("world_glow") || mc.level == null || world != mc.level
                || mc.player == null || ctx.consumers() == null) return;
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        Vec3 forward = mc.player.getViewVector(1f);
        if (mc.options.getCameraType().isMirrored()) forward = forward.scale(-1);
        float range = mc.options.getEffectiveRenderDistance() * 16f + 16f;
        PoseStack stack = ctx.matrices();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        try {
            PoseStack.Pose pose = stack.last();
            VertexConsumer out = ctx.consumers().getBuffer(RenderTypes.LINES);
            for (Segment s : segments) {
                if (Math.sqrt(sq(s, camera)) > RADIUS) continue;
                line(out, pose, s, 12f, 28);    // outer glow
                line(out, pose, s, 6f, 70);     // inner glow
                line(out, pose, s, 2f, 245);    // white core
            }
            int drawn = 0;
            for (FarChunk chunk : ordered) {
                double mx = chunk.cx() * 16 + 8 - camera.x, mz = chunk.cz() * 16 + 8 - camera.z;
                double flat = Math.sqrt(mx * mx + mz * mz);
                // whole chunk behind the camera: skip it
                if (flat > 32 && Math.abs(forward.y) < 0.7 && mx * forward.x + mz * forward.z < 0) continue;
                for (Segment s : chunk.lines()) {
                    if (drawn >= MAX_LINES) return;
                    double d = Math.sqrt(sq(s, camera));
                    if (d <= RADIUS || d > range) continue;
                    double fade = Math.min(1.0, (range - d) / (range * 0.08));
                    if (fade < 0.05) continue;
                    if (d < 64) {
                        line(out, pose, s, 9f, (int) (34 * fade));
                        drawn++;
                    }
                    if (d < range * 0.6) {
                        line(out, pose, s, 4.5f, (int) (60 * fade));
                        drawn++;
                    }
                    line(out, pose, s, 1.8f, (int) (235 * fade));
                    drawn++;
                }
            }
        } finally { stack.popPose(); }
    }

    private static double sq(Segment s, Vec3 c) {
        double x = (s.x1() + s.x2()) / 2 - c.x, y = (s.y1() + s.y2()) / 2 - c.y, z = (s.z1() + s.z2()) / 2 - c.z;
        return x * x + y * y + z * z;
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose, Segment s, float width, int alpha) {
        float dx = (float) (s.x2() - s.x1()), dy = (float) (s.y2() - s.y1()), dz = (float) (s.z2() - s.z1());
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len == 0f) return;
        dx /= len; dy /= len; dz /= len;
        float hue = (float) ((System.currentTimeMillis() % 6000L) / 6000.0
                + (s.x1() + s.z1() + s.y1()) * 0.0125);
        float h = (hue - (float) Math.floor(hue)) * 6f;
        int sector = (int) h;
        float f = h - sector, v = 1f, low = 0.15f;
        float q = v - 0.85f * f, t = low + 0.85f * f;
        float[] channels = switch (sector) {
            case 0 -> new float[]{v, t, low};
            case 1 -> new float[]{q, v, low};
            case 2 -> new float[]{low, v, t};
            case 3 -> new float[]{low, q, v};
            case 4 -> new float[]{t, low, v};
            default -> new float[]{v, low, q};
        };
        int rgb = ((int)(channels[0] * 255) << 16) | ((int)(channels[1] * 255) << 8) | (int)(channels[2] * 255);
        int red = (rgb >> 16) & 255, green = (rgb >> 8) & 255, blue = rgb & 255;
        out.addVertex(pose, (float) s.x1(), (float) s.y1(), (float) s.z1()).setColor(red, green, blue, alpha)
                .setNormal(pose, dx, dy, dz).setLineWidth(width);
        out.addVertex(pose, (float) s.x2(), (float) s.y2(), (float) s.z2()).setColor(red, green, blue, alpha)
                .setNormal(pose, dx, dy, dz).setLineWidth(width);
    }
}
