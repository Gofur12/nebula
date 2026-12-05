package dev.nebula.client.mixin;

import dev.nebula.client.visual.sky.CustomSkyRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
    private void nebula$renderCustomSky(int skyColor, CallbackInfo ci) {
        if (CustomSkyRenderer.render(Minecraft.getInstance())) {
            ci.cancel();
        }
    }
}
