package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fullbright and Xray brighten the client lightmap so dark cave terrain stays readable. */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F",
            at = @At("HEAD"), cancellable = true)
    private static void nebula$fullbrightDimension(DimensionType dimensionType, int lightLevel,
                                                    CallbackInfoReturnable<Float> cir) {
        if (NebulaFeatureRuntime.enabled("fullbright") || NebulaFeatureRuntime.enabled("xray")) cir.setReturnValue(1.0F);
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void nebula$fullbrightAmbient(float ambientLight, int lightLevel,
                                                  CallbackInfoReturnable<Float> cir) {
        if (NebulaFeatureRuntime.enabled("fullbright") || NebulaFeatureRuntime.enabled("xray")) cir.setReturnValue(1.0F);
    }
}
