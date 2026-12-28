package dev.nebula.client.mixin;

import dev.nebula.client.journey.Journey;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kamera cinematic pendaratan setelah spawn dan sobekan saat keluar dunia. */
@Mixin(Camera.class)
public abstract class JourneyCameraMixin {
    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void nebula$landing(CallbackInfo ci) {
        double[] c = dev.nebula.client.journey.LeaveScreen.camera();
        if (c == null && Journey.landing()) {
            c = Journey.landingCamera(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
        }
        if (c == null) return;
        setPosition(new Vec3(c[0], c[1], c[2]));
        setRotation((float) c[3], (float) c[4]);
    }
}
