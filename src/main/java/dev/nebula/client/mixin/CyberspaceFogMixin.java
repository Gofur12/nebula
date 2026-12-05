package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tints the actual world fog while Cyberspace is active.
 * The vanilla color remains the source and is blended back smoothly when disabled.
 */
@Mixin(FogRenderer.class)
public abstract class CyberspaceFogMixin {
    private static long nebula$lastUpdate;
    private static float nebula$opacity;

    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private void nebula$cyberspaceFogColor(Camera camera, float tickProgress,
                                           ClientLevel world, int viewDistance,
                                           float skyDarkness,
                                           CallbackInfoReturnable<Vector4f> cir) {
        if (camera == null || world == null) return;
        // Keep water, lava and powder-snow fog fully vanilla.
        if (camera.getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;

        long now = System.nanoTime();
        if (nebula$lastUpdate == 0L) nebula$lastUpdate = now;
        float delta = Math.min(1.0F, (now - nebula$lastUpdate) / 500_000_000.0F);
        nebula$lastUpdate = now;
        NebulaConfig cfg = NebulaConfig.get();
        boolean enabled = cfg.cyberspaceEnabled && cfg.cyberspaceAtmosphereEnabled;
        nebula$opacity = Math.max(0.0F, Math.min(1.0F,
                nebula$opacity + (enabled ? delta : -delta)));
        if (nebula$opacity <= 0.001F) return;

        Vector4f vanilla = cir.getReturnValue();
        if (vanilla == null) return;
        float intensity = Math.max(0.0F, Math.min(1.0F, cfg.cyberspaceFogIntensity / 100.0F));
        float strength = nebula$opacity * 0.72F * intensity;
        // Deep indigo with a cool cyan lift; blend preserves the world's day/night luminance.
        double time = now / 1_000_000_000.0;
        float speed = Math.max(0.25F, Math.min(3.0F, cfg.cyberspaceAnimationSpeed / 100.0F));
        // Keep the fog hue breathing in phase with the atmosphere lattice renderer.
        float latticePulse = (float) (0.5 + 0.5 * Math.sin(time * speed * 0.62));
        float targetR = 0.101F + latticePulse * 0.008F;
        float targetG = 0.070F + latticePulse * 0.018F;
        float targetB = 0.225F + latticePulse * 0.035F;
        float daylight = Math.max(0.0F, Math.min(1.0F, skyDarkness));
        targetR += daylight * 0.025F;
        targetG += daylight * 0.035F;
        targetB += daylight * 0.055F;
        vanilla.set(
                vanilla.x + (targetR - vanilla.x) * strength,
                vanilla.y + (targetG - vanilla.y) * strength,
                vanilla.z + (targetB - vanilla.z) * strength,
                vanilla.w
        );
        cir.setReturnValue(vanilla);
    }
}
