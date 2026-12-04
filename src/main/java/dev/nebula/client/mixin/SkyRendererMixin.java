package dev.nebula.client.mixin;

import dev.nebula.client.visual.VisualDiagnostics;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla overworld sky disc with the Custom Sky / Cyberspace dome.
 *
 * <p>Registered in nebulaclient.visual.mixins.json, which is {@code required} with
 * {@code defaultRequire = 1}: if {@code SkyRenderer#renderSkyDisc} cannot be found the game fails
 * at startup with a Mixin error that names the missing target, instead of silently running with
 * the vanilla sky. The handler deliberately takes only {@link CallbackInfo}, so it matches the
 * method whatever argument list Minecraft uses for the disc colour.</p>
 */
@Mixin(targets = "net.minecraft.client.renderer.SkyRenderer")
public abstract class SkyRendererMixin {
    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
    private void nebula$renderCustomSky(CallbackInfo ci) {
        VisualDiagnostics.skyHookRan();
        if (CustomSkyRenderer.render()) ci.cancel();
    }

    /** Best effort: hide sun/moon/stars/sunrise glow while the custom sky is drawn over them. */
    @Inject(method = {"renderSunMoonAndStars", "renderSunriseAndSunset"}, at = @At("HEAD"),
            cancellable = true, require = 0)
    private void nebula$hideVanillaCelestials(CallbackInfo ci) {
        if (CustomSkyRenderer.hidesVanillaCelestials()) ci.cancel();
    }
}
