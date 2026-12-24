package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cyberspace player projection for Minecraft 1.21.11's render-state submit pipeline.
 * The vanilla textured player remains visible underneath this transparent overlay.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow protected EntityModel<?> model;
    @Shadow protected abstract void setupRotations(LivingEntityRenderState state, PoseStack poseStack,
                                                   float bodyRot, float entityScale);
    @Shadow protected abstract void scale(LivingEntityRenderState state, PoseStack poseStack);

    /**
     * Route the vanilla player model through the translucent render layer when skin opacity
     * is reduced. The hologram's own opacity remains controlled independently.
     */
    @ModifyArg(
            method = "submit",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;"),
            index = 2
    )
    private boolean nebula$useTranslucentPlayerSkin(boolean translucent) {
        NebulaConfig cfg = NebulaConfig.get();
        return this.model instanceof PlayerModel
                && cfg.cyberspaceEnabled
                && cfg.cyberspaceHologramEnabled
                && cfg.cyberspacePlayerSkinOpacity < 100
                || translucent;
    }

    /** Apply the selected alpha to the vanilla skin model, not the hologram lines. */
    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    private void nebula$applyPlayerSkinOpacity(LivingEntityRenderState state,
                                                CallbackInfoReturnable<Integer> cir) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!(state instanceof AvatarRenderState) || !(this.model instanceof PlayerModel)
                || !cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;
        int opacity = Math.max(0, Math.min(100, cfg.cyberspacePlayerSkinOpacity));
        int original = cir.getReturnValue();
        int alpha = (original >>> 24) & 0xFF;
        int adjustedAlpha = Math.round(alpha * opacity / 100.0F);
        cir.setReturnValue((adjustedAlpha << 24) | (original & 0x00FFFFFF));
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void nebula$submitCyberspaceHologram(LivingEntityRenderState renderState, PoseStack poseStack,
                                                  SubmitNodeCollector collector,
                                                  CameraRenderState camera,
                                                  CallbackInfo ci) {
        if (!(renderState instanceof AvatarRenderState) || !(this.model instanceof PlayerModel playerModel)) return;

        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;

        // Mirror LivingEntityRenderer.submit's model transform before replacing vanilla geometry.
        // The previous hook ran at HEAD with the raw entity pose, so the projection was detached
        // from the avatar transform even when the injection matched.
        poseStack.pushPose();
        float entityScale = renderState.scale;
        poseStack.scale(entityScale, entityScale, entityScale);
        setupRotations(renderState, poseStack, renderState.bodyRot, entityScale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        scale(renderState, poseStack);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        // The mixin shadows the renderer model with an erased wildcard type; use the
        // runtime renderer's matching state/model pair after the AvatarRenderState guard.
        ((EntityModel) this.model).setupAnim(renderState);

        float phase = (System.nanoTime() / 1_000_000_000.0F)
                * (cfg.cyberspaceAnimationSpeed / 100.0F);
        float scan = 0.5F + 0.5F * (float) Math.sin(phase * 2.4F);
        int alpha = Math.max(82, Math.min(220, (int) (132 + scan * 70)));
        // Nebula's hologram palette is violet/lavender, not the old cyan debug tint.
        int primary = (alpha << 24) | 0x00A66BFF;
        int accent = (Math.min(250, alpha + 35) << 24) | 0x00E8D9FF;
        int density = Math.max(25, Math.min(100, cfg.cyberspaceEffectDensity));
        int headBands = density >= 75 ? 34 : density >= 45 ? 24 : 14;
        int bodyBands = density >= 75 ? 42 : density >= 45 ? 30 : 18;
        int limbBands = density >= 75 ? 38 : density >= 45 ? 26 : 16;

        // Submit each panel using the live model-part transform so limbs follow animation.
        // ModelPart pivots are already transformed in world units here. Match vanilla cuboid
        // dimensions after its 1/16 vertex conversion; never use raw pixel coordinates.
        nebula$submitPart(collector, poseStack, playerModel.head, -0.50F, 0.0F, 0.25F, 0.25F,
                phase, primary, accent, headBands);
        nebula$submitPart(collector, poseStack, playerModel.body, 0.0F, 0.75F, 0.25F, 0.125F,
                phase + 0.5F, primary, accent, bodyBands);
        nebula$submitPart(collector, poseStack, playerModel.rightArm, -0.125F, 0.625F, 0.125F, 0.125F,
                phase + 1.0F, primary, accent, limbBands);
        nebula$submitPart(collector, poseStack, playerModel.leftArm, -0.125F, 0.625F, 0.125F, 0.125F,
                phase + 1.5F, primary, accent, limbBands);
        nebula$submitPart(collector, poseStack, playerModel.rightLeg, 0.0F, 0.75F, 0.125F, 0.125F,
                phase + 2.0F, primary, accent, limbBands);
        nebula$submitPart(collector, poseStack, playerModel.leftLeg, 0.0F, 0.75F, 0.125F, 0.125F,
                phase + 2.5F, primary, accent, limbBands);

        // Global scan beam sweeps through the avatar projection.
        collector.submitCustomGeometry(poseStack, RenderTypes.LINES, (pose, out) -> {
            float scannerY = 0.05F + (float) ((phase * 0.72F) % 1.0F) * 1.65F;
            int beam = (245 << 24) | 0x00F1E7FF;
            int beamAura = (115 << 24) | 0x008D55FF;
            // A full-width sweep crosses the avatar from feet to head.
            nebula$line(pose, out, -0.34F, scannerY, -0.27F, 0.34F, scannerY, -0.27F, beam);
            nebula$line(pose, out, -0.34F, scannerY, 0.27F, 0.34F, scannerY, 0.27F, beam);
            nebula$line(pose, out, -0.34F, scannerY + 0.018F, -0.27F,
                    0.34F, scannerY + 0.018F, -0.27F, beamAura);
        });

        // Keep vanilla player rendering enabled: the Minecraft skin/model is the
        // base layer and this procedural projection is only a transparent overlay.
        poseStack.popPose();
    }

    private static void nebula$submitPart(SubmitNodeCollector collector, PoseStack stack,
                                           ModelPart part, float bottom, float top,
                                           float halfWidth, float halfDepth, float phase,
                                           int primary, int accent, int bands) {
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, RenderTypes.LINES, (pose, out) -> {
            float step = (top - bottom) / bands;
            for (int i = 0; i < bands; i++) {
                float y = bottom + (i + 0.5F) * step
                        + (float) Math.sin(phase * 1.8F + i * 0.7F) * step * 0.035F;
                int color = (i % 4 == 0) ? accent : primary;

                // Dense horizontal scan bands wrap all four sides of each model cuboid.
                nebula$line(pose, out, -halfWidth, y, -halfDepth, halfWidth, y, -halfDepth, color);
                nebula$line(pose, out, halfWidth, y, -halfDepth, halfWidth, y, halfDepth, color);
                nebula$line(pose, out, halfWidth, y, halfDepth, -halfWidth, y, halfDepth, color);
                nebula$line(pose, out, -halfWidth, y, halfDepth, -halfWidth, y, -halfDepth, color);

                // A finer inner pass gives the front/back projection a filled-scan appearance
                // without textures, quads, or a second copy of the vanilla player model.
                int inner = (i % 3 == 0) ? accent : primary;
                nebula$line(pose, out, -halfWidth, y, -halfDepth - 0.012F,
                        halfWidth, y, -halfDepth - 0.012F, inner);
                nebula$line(pose, out, -halfWidth, y, halfDepth + 0.012F,
                        halfWidth, y, halfDepth + 0.012F, inner);
            }

            // Thin vertical data filaments add holographic volume between scan bands.
            // Their short bright segments travel independently on each animated body part.
            int filament = (105 << 24) | 0x007D4DFF;
            int stream = (215 << 24) | 0x00EADFFF;
            float travel = (float) ((phase * 0.19F) % 1.0F);
            for (int column = 0; column < 3; column++) {
                float x = (column - 1) * halfWidth * 0.58F;
                nebula$line(pose, out, x, bottom + 0.025F, -halfDepth - 0.014F,
                        x, top - 0.025F, -halfDepth - 0.014F, filament);
                nebula$line(pose, out, x, bottom + 0.025F, halfDepth + 0.014F,
                        x, top - 0.025F, halfDepth + 0.014F, filament);

                float available = Math.max(0.04F, top - bottom - 0.12F);
                float streamY = bottom + 0.06F + travel * available;
                float streamTop = Math.min(top - 0.025F, streamY + 0.085F);
                nebula$line(pose, out, x, streamY, -halfDepth - 0.018F,
                        x, streamTop, -halfDepth - 0.018F, stream);
                nebula$line(pose, out, x, streamY, halfDepth + 0.018F,
                        x, streamTop, halfDepth + 0.018F, stream);
            }

            int rail = (165 << 24) | 0x00985EFF;
            for (float x : new float[]{-halfWidth, halfWidth}) {
                for (float z : new float[]{-halfDepth, halfDepth}) {
                    nebula$line(pose, out, x, bottom, z, x, top, z, rail);
                }
            }

            // Short luminous corner ticks make the hologram silhouette readable at distance.
            float tick = Math.min(1.15F, halfWidth * 0.55F);
            int corner = (205 << 24) | 0x00F0E8FF;
            for (float y : new float[]{bottom, top}) {
                nebula$line(pose, out, -halfWidth, y, -halfDepth, -halfWidth + tick, y, -halfDepth, corner);
                nebula$line(pose, out, halfWidth, y, -halfDepth, halfWidth - tick, y, -halfDepth, corner);
                nebula$line(pose, out, -halfWidth, y, halfDepth, -halfWidth + tick, y, halfDepth, corner);
                nebula$line(pose, out, halfWidth, y, halfDepth, halfWidth - tick, y, halfDepth, corner);
            }
        });
        stack.popPose();
    }

    private static void nebula$line(PoseStack.Pose pose, VertexConsumer out,
                                     float x1, float y1, float z1,
                                     float x2, float y2, float z2, int color) {
        int opacity = NebulaConfig.get().cyberspaceHologramOpacity;
        int adjustedAlpha = Math.max(0, Math.min(255,
                Math.round(((color >>> 24) & 0xFF) * opacity / 100.0F)));
        int adjustedColor = (adjustedAlpha << 24) | (color & 0x00FFFFFF);
        out.addVertex(pose, x1, y1, z1).setColor(adjustedColor).setNormal(pose, 0, 1, 0).setLineWidth(1.35F);
        out.addVertex(pose, x2, y2, z2).setColor(adjustedColor).setNormal(pose, 0, 1, 0).setLineWidth(1.35F);
    }
}
