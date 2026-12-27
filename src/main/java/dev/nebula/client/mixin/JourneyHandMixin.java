package dev.nebula.client.mixin;

import dev.nebula.client.journey.Journey;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tangan orang pertama disembunyikan selama cinematic pendaratan. */
@Mixin(GameRenderer.class)
public abstract class JourneyHandMixin {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$hideHand(CallbackInfo ci) {
        if (Journey.landing() || dev.nebula.client.journey.LeaveScreen.active()) ci.cancel();
    }
}
