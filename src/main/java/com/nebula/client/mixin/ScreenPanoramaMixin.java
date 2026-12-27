package com.nebula.client.mixin;

import com.nebula.client.visual.AnimatedPanorama;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenPanoramaMixin {
    // [VERSI] nama/signature method panorama di Screen; kalau beda, cek dengan Mixin error di log.
    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void nebula$animatedPanorama(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        if (AnimatedPanorama.render(graphics)) ci.cancel();
    }
}
