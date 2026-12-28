package dev.nebula.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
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
                segments.clear(); center = null; world = null; return;
            }
            // Refresh at most twice per second, even while moving.
            if (world == mc.level && center != null && (++ticks % 10) != 0) return;
            world = mc.level;
            center = mc.player.blockPosition();
            rebuild(mc);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(WorldOutlineRenderer::render);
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
                || ctx.consumers() == null || segments.isEmpty()) return;
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        int color = NebulaConfig.get().blockOutlineColor;
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        PoseStack stack = ctx.matrices();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        try {
            PoseStack.Pose pose = stack.last();
            VertexConsumer out = ctx.consumers().getBuffer(RenderTypes.LINES);
            for (Segment s : segments) {
                double mx = (s.x1() + s.x2()) / 2 - camera.x, my = (s.y1() + s.y2()) / 2 - camera.y,
                        mz = (s.z1() + s.z2()) / 2 - camera.z;
                double dist = Math.sqrt(mx * mx + my * my + mz * mz);
                // full strength up to 8 blocks, fully faded at the scan radius
                int alpha = (int) (220 * Math.max(0, Math.min(1, (RADIUS - dist) / (RADIUS - 8.0))));
                if (alpha < 8) continue;
                float dx = (float) (s.x2() - s.x1()), dy = (float) (s.y2() - s.y1()), dz = (float) (s.z2() - s.z1());
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                dx /= len; dy /= len; dz /= len;
                out.addVertex(pose, (float) s.x1(), (float) s.y1(), (float) s.z1()).setColor(r, g, b, alpha)
                        .setNormal(pose, dx, dy, dz).setLineWidth(2.0f);
                out.addVertex(pose, (float) s.x2(), (float) s.y2(), (float) s.z2()).setColor(r, g, b, alpha)
                        .setNormal(pose, dx, dy, dz).setLineWidth(2.0f);
            }
        } finally { stack.popPose(); }
    }
}
