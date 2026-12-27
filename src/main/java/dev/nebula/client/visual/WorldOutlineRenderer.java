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
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Local, depth-tested white outlines on exposed faces of full terrain blocks. */
public final class WorldOutlineRenderer {
    private static final int RADIUS = 4;
    private record VisibleBlock(BlockPos pos, int faces) {}
    private static final List<VisibleBlock> visible = new ArrayList<>();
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
                visible.clear(); center = null; world = null; return;
            }
            BlockPos pos = mc.player.blockPosition();
            // Refresh at most twice per second, even while moving rapidly.
            if (world == mc.level && center != null && (++ticks % 10) != 0) return;
            world = mc.level;
            center = pos;
            visible.clear();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int x = -RADIUS; x <= RADIUS; x++)
                for (int y = -RADIUS; y <= RADIUS; y++)
                    for (int z = -RADIUS; z <= RADIUS; z++) {
                        cursor.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                        if (!mc.level.isLoaded(cursor)) continue;
                        var state = mc.level.getBlockState(cursor);
                        if (!state.isCollisionShapeFullBlock(mc.level, cursor)) continue;
                        int faces = 0;
                        for (Direction d : Direction.values()) {
                            BlockPos next = cursor.relative(d);
                            if (!mc.level.getBlockState(next).isCollisionShapeFullBlock(mc.level, next))
                                faces |= 1 << d.ordinal();
                        }
                        if (faces != 0) visible.add(new VisibleBlock(cursor.immutable(), faces));
                    }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(WorldOutlineRenderer::render);
    }

    private static void render(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (!NebulaFeatureRuntime.enabled("world_glow") || mc.level == null || world != mc.level
                || ctx.consumers() == null || visible.isEmpty()) return;
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        PoseStack stack = ctx.matrices();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        try {
            PoseStack.Pose pose = stack.last();
            VertexConsumer out = ctx.consumers().getBuffer(RenderTypes.LINES);
            for (VisibleBlock block : visible) {
                BlockPos p = block.pos();
                for (Direction d : Direction.values()) {
                    if ((block.faces() & (1 << d.ordinal())) == 0) continue;
                    double x = p.getX(), y = p.getY(), z = p.getZ();
                    double e = 0.002;
                    switch (d) {
                        case UP, DOWN -> {
                            double h = y + (d == Direction.UP ? 1 + e : -e);
                            edge(out,pose,x,h,z,x+1,h,z); edge(out,pose,x+1,h,z,x+1,h,z+1);
                            edge(out,pose,x+1,h,z+1,x,h,z+1); edge(out,pose,x,h,z+1,x,h,z);
                        }
                        case NORTH, SOUTH -> {
                            double a = z + (d == Direction.SOUTH ? 1 + e : -e);
                            edge(out,pose,x,y,a,x+1,y,a); edge(out,pose,x+1,y,a,x+1,y+1,a);
                            edge(out,pose,x+1,y+1,a,x,y+1,a); edge(out,pose,x,y+1,a,x,y,a);
                        }
                        case EAST, WEST -> {
                            double a = x + (d == Direction.EAST ? 1 + e : -e);
                            edge(out,pose,a,y,z,a,y+1,z); edge(out,pose,a,y+1,z,a,y+1,z+1);
                            edge(out,pose,a,y+1,z+1,a,y,z+1); edge(out,pose,a,y,z+1,a,y,z);
                        }
                    }
                }
            }
        } finally { stack.popPose(); }
    }

    private static void edge(VertexConsumer out, PoseStack.Pose pose,
                             double x, double y, double z, double a, double b, double c) {
        float dx = (float)(a-x), dy = (float)(b-y), dz = (float)(c-z);
        // A soft, wider stroke approximates a halo without a framebuffer or shader.
        out.addVertex(pose,(float)x,(float)y,(float)z).setColor(255,255,255,38)
                .setNormal(pose,dx,dy,dz).setLineWidth(3.0f);
        out.addVertex(pose,(float)a,(float)b,(float)c).setColor(255,255,255,38)
                .setNormal(pose,dx,dy,dz).setLineWidth(3.0f);
        out.addVertex(pose,(float)x,(float)y,(float)z).setColor(255,255,255,210)
                .setNormal(pose,dx,dy,dz).setLineWidth(1.5f);
        out.addVertex(pose,(float)a,(float)b,(float)c).setColor(255,255,255,210)
                .setNormal(pose,dx,dy,dz).setLineWidth(1.5f);
    }
}
