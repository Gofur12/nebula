package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cyberspace player projection for Minecraft 1.21.11's render-state submit pipeline.
 * Geometry is queued through SubmitNodeCollector; no immediate buffer is retained.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow protected EntityModel<?> model;

    @Inject(method = "submit", at = @At("TAIL"))
    private void nebula$submitCyberspaceHologram(EntityRenderState renderState, PoseStack poseStack,
                                                  SubmitNodeCollector collector,
                                                  CameraRenderState camera,
                                                  CallbackInfo ci) {
        if (!(renderState instanceof AvatarRenderState) || !(this.model instanceof PlayerModel<?> playerModel)) return;

        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;

        float phase = (System.nanoTime() / 1_000_000_000.0F)
                * (cfg.cyberspaceAnimationSpeed / 100.0F);
        float scan = 0.5F + 0.5F * (float) Math.sin(phase * 2.4F);
        int alpha = Math.max(70, Math.min(210, (int) (125 + scan * 65)));
        int primary = (alpha << 24) | 0x00A878FF;
        int accent = (Math.min(235, alpha + 35) << 24) | 0x00D5FFFF;
        float scannerY = 0.06F + (float) ((phase * 0.72F) % 1.0F) * 1.68F;

        // Submit each panel using the live model-part transform so limbs follow animation.
        nebula$submitPart(collector, poseStack, playerModel.head, -0.50F, 0.0F, 0.25F, phase, primary, accent, 8);
        nebula$submitPart(collector, poseStack, playerModel.body, 0.0F, 0.75F, 0.125F, phase + 0.5F, primary, accent, 10);
        nebula$submitPart(collector, poseStack, playerModel.rightArm, -0.125F, 0.625F, 0.125F, phase + 1.0F, primary, accent, 8);
        nebula$submitPart(collector, poseStack, playerModel.leftArm, -0.125F, 0.625F, 0.125F, phase + 1.5F, primary, accent, 8);
        nebula$submitPart(collector, poseStack, playerModel.rightLeg, 0.0F, 0.75F, 0.125F, phase + 2.0F, primary, accent, 9);
        nebula$submitPart(collector, poseStack, playerModel.leftLeg, 0.0F, 0.75F, 0.125F, phase + 2.5F, primary, accent, 9);

        // Global scan beam sweeps through the avatar projection.
        collector.submitCustomGeometry(poseStack, RenderTypes.LINES, (pose, out) -> {
            float scannerY = 0.05F + (float) ((phase * 0.72F) % 1.0F) * 1.65F;
            int beam = (235 << 24) | 0x00C8FFFF;
            nebula$line(pose, out, -0.42F, scannerY, 0.0F, 0.42F, scannerY, 0.0F, beam);
        });
    }

    private static void nebula$submitPart(SubmitNodeCollector collector, PoseStack stack,
                                           ModelPart part, float bottom, float top,
                                           float halfDepth, float phase,
                                           int primary, int accent, int bands) {
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, RenderTypes.LINES, (pose, out) -> {
            float step = (top - bottom) / bands;
            for (int i = 0; i < bands; i++) {
                float y = bottom + (i + 0.5F) * step
                        + (float) Math.sin(phase * 1.8F + i * 0.7F) * step * 0.035F;
                int color = (i % 3 == 0) ? accent : primary;
                nebula$line(pose, out, -0.25F, y, -halfDepth, 0.25F, y, -halfDepth, color);
                nebula$line(pose, out, 0.25F, y, -halfDepth, 0.25F, y, halfDepth, color);
                nebula$line(pose, out, 0.25F, y, halfDepth, -0.25F, y, halfDepth, color);
                nebula$line(pose, out, -0.25F, y, halfDepth, -0.25F, y, -halfDepth, color);
            }
            int rail = (105 << 24) | 0x007CDFFF;
            for (float x : new float[]{-0.25F, 0.25F}) {
                for (float z : new float[]{-halfDepth, halfDepth}) {
                    nebula$line(pose, out, x, bottom, z, x, top, z, rail);
                }
            }
        });
        stack.popPose();
    }

    private static void nebula$drawPart(PoseStack.Pose pose, VertexConsumer out,
                                         float cx, float bottom, float top,
                                         float hx, float hz, int primary, int accent,
                                         float phase, int bands) {
        float step = (top - bottom) / bands;
        for (int i = 0; i < bands; i++) {
            float y = bottom + (i + 0.5F) * step
                    + (float) Math.sin(phase * 1.8F + i * 0.7F) * step * 0.035F;
            int color = (i % 3 == 0) ? accent : primary;
            float x0 = cx - hx, x1 = cx + hx, z0 = -hz, z1 = hz;
            nebula$line(pose, out, x0, y, z0, x1, y, z0, color);
            nebula$line(pose, out, x1, y, z0, x1, y, z1, color);
            nebula$line(pose, out, x1, y, z1, x0, y, z1, color);
            nebula$line(pose, out, x0, y, z1, x0, y, z0, color);
        }
        int rail = (105 << 24) | 0x007CDFFF;
        for (float x : new float[]{cx - hx, cx + hx}) {
            for (float z : new float[]{-hz, hz}) {
                nebula$line(pose, out, x, bottom, z, x, top, z, rail);
            }
        }
    }

    private static void nebula$line(PoseStack.Pose pose, VertexConsumer out,
                                     float x1, float y1, float z1,
                                     float x2, float y2, float z2, int color) {
        out.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.35F);
        out.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.35F);
    }
}
