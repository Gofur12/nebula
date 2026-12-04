package dev.nebula.client.mixin;

import dev.nebula.client.visual.sky.CustomSkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the vanilla overworld sky disc only when a custom PNG is loaded. */
@Mixin(targets = "net.minecraft.client.renderer.SkyRenderer")
public abstract class SkyRendererMixin {
    // require = 0 while this target is unconfirmed: "net.minecraft.client.renderer.SkyRenderer"
    // / renderSkyDisc(int) must be checked against the 1.21.11 mappings before this is
    // made mandatory, otherwise a wrong descriptor would stop the client from starting.
    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$renderCustomSky(int skyColor, CallbackInfo ci) {
        if (CustomSkyRenderer.render()) ci.cancel();
    }
}
