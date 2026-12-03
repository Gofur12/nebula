package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tints world fog/sky color through the vanilla fog-color result. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
    private void nebula$customAtmosphere(Camera camera, int viewDistance, DeltaTracker tickCounter,
                                         float skyDarkness, ClientLevel level,
                                         CallbackInfoReturnable<Vector4f> cir) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.customSky || cfg.skyFog <= 0 || cir.getReturnValue() == null) return;

        Vector4f original = cir.getReturnValue();
        float topR = ((cfg.skyTopColor >> 16) & 255) / 255.0F;
        float topG = ((cfg.skyTopColor >> 8) & 255) / 255.0F;
        float topB = (cfg.skyTopColor & 255) / 255.0F;
        float bottomR = ((cfg.skyBottomColor >> 16) & 255) / 255.0F;
        float bottomG = ((cfg.skyBottomColor >> 8) & 255) / 255.0F;
        float bottomB = (cfg.skyBottomColor & 255) / 255.0F;
        float dayMix = 0.5F + 0.5F * (float) Math.cos((cfg.skyTime / 24000.0F) * Math.PI * 2.0F);
        float customR = bottomR * (1.0F - dayMix) + topR * dayMix;
        float customG = bottomG * (1.0F - dayMix) + topG * dayMix;
        float customB = bottomB * (1.0F - dayMix) + topB * dayMix;
        float amount = cfg.skyFog / 100.0F;
        cir.setReturnValue(new Vector4f(
                original.x() * (1.0F - amount) + customR * amount,
                original.y() * (1.0F - amount) + customG * amount,
                original.z() * (1.0F - amount) + customB * amount,
                original.w()));
    }
}
