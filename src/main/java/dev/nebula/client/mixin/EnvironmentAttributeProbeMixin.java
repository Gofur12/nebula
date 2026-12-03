package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Overrides the final client-side sky color value without changing world data. */
@Mixin(EnvironmentAttributeProbe.class)
public abstract class EnvironmentAttributeProbeMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private <T> void nebula$customSkyColor(EnvironmentAttribute<T> attribute, float tickProgress,
                                           CallbackInfoReturnable<T> cir) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.customSky) return;

        if ((Object) attribute == EnvironmentAttributes.SKY_COLOR) {
            cir.setReturnValue((T) Integer.valueOf(cfg.skyTopColor & 0xFFFFFF));
        } else if ((Object) attribute == EnvironmentAttributes.SUNRISE_SUNSET_COLOR && cfg.skyFog > 0) {
            Object vanilla = cir.getReturnValue();
            if (vanilla instanceof Integer color) {
                cir.setReturnValue((T) Integer.valueOf(blendRgb(color, cfg.skyBottomColor, cfg.skyFog / 100.0f)));
            }
        }
    }

    private static int blendRgb(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int alpha = from & 0xFF000000;
        int r = Math.round(((from >> 16) & 0xFF) * (1.0f - t) + ((to >> 16) & 0xFF) * t);
        int g = Math.round(((from >> 8) & 0xFF) * (1.0f - t) + ((to >> 8) & 0xFF) * t);
        int b = Math.round((from & 0xFF) * (1.0f - t) + (to & 0xFF) * t);
        return alpha | (r << 16) | (g << 8) | b;
    }
}
