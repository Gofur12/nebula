package dev.nebula.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nebula.client.cosmetic.CosmeticRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks cosmetic rendering into the avatar renderer. This is a separate mixin from
 * {@link LivingEntityRendererMixin} so the Cyberspace hologram code is untouched. The model-space
 * pose sequence below is the same one that mixin (and vanilla's submit) uses.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class CosmeticRenderMixin {
    @Shadow protected EntityModel<?> model;
    @Shadow protected abstract void setupRotations(LivingEntityRenderState state, PoseStack poseStack,
                                                   float bodyRot, float entityScale);
    @Shadow protected abstract void scale(LivingEntityRenderState state, PoseStack poseStack);

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void nebula$markCosmeticOwner(LivingEntity entity, LivingEntityRenderState state, float partialTick,
                                          CallbackInfo ci) {
        if (state instanceof AvatarRenderState) CosmeticRenderer.markIfLocal(entity, state);
    }

    // Vanilla baru memanggil setupAnim (lalu EMF/FA menganimasikan model) setelah getRenderType,
    // jadi cosmetic digambar tepat sebelum popPose: pose sudah final dan stack masih di ruang model.
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void nebula$submitCosmetics(LivingEntityRenderState renderState, PoseStack poseStack,
                                        SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (!(renderState instanceof AvatarRenderState) || !(this.model instanceof PlayerModel playerModel)) return;
        if (!CosmeticRenderer.isLocal(renderState)) return;
        CosmeticRenderer.submit(renderState, poseStack, collector, playerModel);
    }

}
