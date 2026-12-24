package dev.nebula.client.mixin;

import dev.nebula.client.ui.render.WorldGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tanpa blur/gelap layar penuh, supaya dunia tetap terlihat di belakang panel. */
@Mixin(Screen.class)
public abstract class SpatialBackgroundMixin {
    @Inject(method = "renderBlurredBackground", at = @At("HEAD"), cancellable = true)
    private void nebula$noBlur(GuiGraphics g, CallbackInfo ci) {
        if (WorldGui.wanted()) ci.cancel();
    }

    @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true)
    private void nebula$noDim(GuiGraphics g, CallbackInfo ci) {
        if (WorldGui.wanted()) ci.cancel();
    }

    @Inject(method = "renderMenuBackground(Lnet/minecraft/client/gui/GuiGraphics;)V",
            at = @At("HEAD"), cancellable = true)
    private void nebula$noDirt(GuiGraphics g, CallbackInfo ci) {
        if (WorldGui.wanted()) ci.cancel();
    }
}
