package dev.nebula.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Targeted block only: no chunk scans or changes to world geometry. */
public final class WhiteBlockOutline {
    private static boolean registered;
    private WhiteBlockOutline() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!NebulaFeatureRuntime.enabled("glowing_outline")) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || context.consumers() == null
                    || !(mc.hitResult instanceof BlockHitResult hit)
                    || hit.getType() != HitResult.Type.BLOCK) return;
            BlockPos pos = hit.getBlockPos();
            var state = mc.level.getBlockState(pos);
            VoxelShape shape = state.getShape(mc.level, pos);
            if (shape.isEmpty()) return;
            Vec3 camera = mc.gameRenderer.getMainCamera().position();
            PoseStack matrices = context.matrices();
            matrices.pushPose();
            try {
                matrices.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
                PoseStack.Pose pose = matrices.last();
                MultiBufferSource buffers = context.consumers();
                VertexConsumer lines = buffers.getBuffer(RenderTypes.LINES);
                shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                    double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
                    float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (length < 0.0001F) return;
                    float nx = (float) dx / length, ny = (float) dy / length, nz = (float) dz / length;
                    lines.addVertex(pose, (float) x1, (float) y1, (float) z1)
                            .setColor(255, 255, 255, 220).setNormal(pose, nx, ny, nz).setLineWidth(2.0F);
                    lines.addVertex(pose, (float) x2, (float) y2, (float) z2)
                            .setColor(255, 255, 255, 220).setNormal(pose, nx, ny, nz).setLineWidth(2.0F);
                });
            } finally {
                matrices.popPose();
            }
        });
    }
}
