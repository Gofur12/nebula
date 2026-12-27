package dev.nebula.client.mixin;

import dev.nebula.client.cosmetic.CosmeticRenderer;
import dev.nebula.client.journey.Journey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Visual-only landing compression; does not change the player's physics. */
@Mixin(PlayerModel.class)
public abstract class JourneyLandingPoseMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL"), require = 0)
    private void nebula$landingPose(AvatarRenderState state, CallbackInfo ci) {
        if (!CosmeticRenderer.isLocal(state) || !Journey.running()) return;
        float p = Journey.flyby();
        if (p < 0f) return;
        PlayerModel model = (PlayerModel)(Object)this;
        // Tuck the legs and open the arms while descending; release into
        // the normal pose before the separate touchdown compression.
        float descent = Math.max(0f, 1f - p / 0.55f);
        descent = descent * descent * (3f - 2f * descent);
        float bend = Math.max(0f, 1f - Math.abs(p - 0.874f) / 0.07f);
        bend = bend * bend * (3f - 2f * bend);
        model.body.xRot += 0.12f * descent + 0.28f * bend;
        model.head.xRot += 0.10f * descent - 0.15f * bend;
        model.leftArm.zRot += 0.24f * descent;
        model.rightArm.zRot -= 0.24f * descent;
        model.leftArm.xRot -= 0.18f * descent + 0.32f * bend;
        model.rightArm.xRot -= 0.18f * descent + 0.32f * bend;
        model.leftLeg.xRot -= 0.12f * descent + 0.20f * bend;
        model.rightLeg.xRot -= 0.12f * descent + 0.20f * bend;
    }
}
