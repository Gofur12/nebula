package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cyberspace player projection for Minecraft 1.21.11's render-state submit pipeline.
 * Geometry is queued through SubmitNodeCollector; no immediate buffer is retained.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "submit", at = @At("TAIL"))
    private void nebula$submitCyberspaceHologram(EntityRenderState renderState, PoseStack poseStack,
                                                  SubmitNodeCollector collector,
                                                  CameraRenderState camera,
                                                  CallbackInfo ci) {
        if (!(renderState instanceof AvatarRenderState)) return;

        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;

        float phase = (System.nanoTime() / 1_000_000_000.0F)
                * (cfg.cyberspaceAnimationSpeed / 100.0F);
        float scan = 0.5F + 0.5F * (float) Math.sin(phase * 2.4F);
        int alpha = Math.max(70, Math.min(210, (int) (125 + scan * 65)));
        int primary = (alpha << 24) | 0x00A878FF;
        int accent = (Math.min(235, alpha + 35) << 24) | 0x00D5FFFF;
        float scannerY = 0.06F + (float) ((phase * 0.72F) % 1.0F) * 1.68F;

        // 1.21.11 queues custom geometry. The callback receives the final pose and a
        // consumer owned by the renderer, avoiding the old "Not building!" buffer crash.
        collector.submitCustomGeometry(poseStack, RenderTypes.LINES, (pose, out) -> {
            nebula$drawPart(pose, out, 0.0F, 1.48F, 1.80F, 0.25F, 0.22F, primary, accent, phase, 8);
            nebula$drawPart(pose, out, 0.0F, 0.72F, 1.48F, 0.25F, 0.16F, primary, accent, phase + 0.6F, 9);
            nebula$drawPart(pose, out, -0.31F, 0.72F, 1.43F, 0.125F, 0.14F, primary, accent, phase + 1.2F, 8);
            nebula$drawPart(pose, out, 0.31F, 0.72F, 1.43F, 0.125F, 0.14F, primary, accent, phase + 1.8F, 8);
            nebula$drawPart(pose, out, -0.125F, 0.04F, 0.72F, 0.14F, 0.15F, primary, accent, phase + 2.4F, 8);
            nebula$drawPart(pose, out, 0.125F, 0.04F, 0.72F, 0.14F, 0.15F, primary, accent, phase + 3.0F, 8);

            // A bright horizontal scan beam sweeps through the projected silhouette.
            int beam = (235 << 24) | 0x00C8FFFF;
            nebula$line(pose, out, -0.52F, scannerY, 0.0F, 0.52F, scannerY, 0.0F, beam);
            nebula$line(pose, out, -0.52F, scannerY, -0.25F, 0.52F, scannerY, -0.25F, beam);
            nebula$line(pose, out, -0.52F, scannerY, 0.25F, 0.52F, scannerY, 0.25F, beam);
        });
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
