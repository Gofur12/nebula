package com.nebula.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nebula.client.visual.NebulaSky;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    // [VERSI] nama class/method dan daftar parameter renderSunMoonAndStars di 1.21.11.
    // Kalau signature berbeda, sesuaikan parameternya (atau ganti ke method render sky yang ada di versimu).
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void nebula$customSky(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource,
                                  float timeOfDay, int moonPhase, float rainBrightness, float starBrightness,
                                  CallbackInfo ci) {
        if (NebulaSky.render(poseStack, bufferSource)) ci.cancel();
    }
}
