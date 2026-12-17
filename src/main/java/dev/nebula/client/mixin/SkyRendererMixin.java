package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.visual.NebulaSky;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.sky.CelestialReplacements;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
    private void nebula$replaceSun(float alpha, PoseStack poseStack, CallbackInfo ci) {
        NebulaConfig cfg = NebulaConfig.get();
        if ((cfg.customSkyEnabled && !cfg.customSky3dLayersEnabled)
                || (cfg.customSky3dLayersEnabled && cfg.customSky3dHideVanilla)) {
            CelestialReplacements.renderBlackHole(poseStack, alpha);
            ci.cancel();
        }
    }

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void nebula$replaceMoon(MoonPhase moonPhase, float alpha, PoseStack poseStack, CallbackInfo ci) {
        NebulaConfig cfg = NebulaConfig.get();
        if ((cfg.customSkyEnabled && !cfg.customSky3dLayersEnabled)
                || (cfg.customSky3dLayersEnabled && cfg.customSky3dHideVanilla)) {
            CelestialReplacements.renderAndromeda(poseStack, alpha);
            ci.cancel();
        }
    }

    /**
     * The five-layer renderer owns the sky while 3D mode is enabled.
     * The legacy renderer remains responsible for regular presets and PNG/Secret skies.
     */
    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
    private void nebula$renderCustomSky(int skyColor, CallbackInfo ci) {
        NebulaConfig cfg = NebulaConfig.get();
        if (cfg.customSky3dLayersEnabled) {
            ci.cancel();
            return;
        }
        if (CustomSkyRenderer.render(Minecraft.getInstance())) ci.cancel();
    }

    // [VERSI] Signature follows the supplied 1.21.11 module source.
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void nebula$renderFiveLayerSky(PoseStack poseStack,
                                           MultiBufferSource.BufferSource bufferSource,
                                           float timeOfDay, int moonPhase, float rainBrightness,
                                           float starBrightness, CallbackInfo ci) {
        if (NebulaSky.render(Minecraft.getInstance())) ci.cancel();
    }
}
