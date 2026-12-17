package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.sky.CelestialReplacements;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
    private void nebula$replaceSun(float alpha, PoseStack poseStack, CallbackInfo ci) {
        if (NebulaConfig.get().customSkyEnabled
                && (!NebulaConfig.get().customSky3dLayersEnabled || NebulaConfig.get().customSky3dHideVanilla)) {
            CelestialReplacements.renderBlackHole(poseStack, alpha);
            ci.cancel();
        }
    }

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void nebula$replaceMoon(MoonPhase moonPhase, float alpha, PoseStack poseStack, CallbackInfo ci) {
        if (NebulaConfig.get().customSkyEnabled
                && (!NebulaConfig.get().customSky3dLayersEnabled || NebulaConfig.get().customSky3dHideVanilla)) {
            CelestialReplacements.renderAndromeda(poseStack, alpha);
            ci.cancel();
        }
    }

    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
    private void nebula$renderCustomSky(int skyColor, CallbackInfo ci) {
        if (CustomSkyRenderer.render(Minecraft.getInstance())) {
            ci.cancel();
        }
    }
}
