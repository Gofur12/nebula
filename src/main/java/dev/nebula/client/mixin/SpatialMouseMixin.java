package dev.nebula.client.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.nebula.client.ui.render.WorldGui;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Klik dan hover mengikuti posisi panel yang miring. */
@Mixin(MouseHandler.class)
public abstract class SpatialMouseMixin {
    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
    private void nebula$x(Window window, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(WorldGui.mapMouse(window, cir.getReturnValueD(), true));
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
    private void nebula$y(Window window, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(WorldGui.mapMouse(window, cir.getReturnValueD(), false));
    }
}
