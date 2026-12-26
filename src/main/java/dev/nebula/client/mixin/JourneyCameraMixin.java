package dev.nebula.client.mixin;

import dev.nebula.client.journey.Journey;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cinematic setelah spawn: kamera turun dari atas sambil mengitari pemain. */
@Mixin(Camera.class)
public abstract class JourneyCameraMixin {
    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void nebula$flyby(CallbackInfo ci) {
        float progress = Journey.flyby();
        Minecraft mc = Minecraft.getInstance();
        if (progress < 0f || mc.player == null || mc.level == null) return;
        float e = progress * progress * (3f - 2f * progress);
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        // Gunakan permukaan collision dunia, bukan koordinat layar, sebagai
        // acuan titik pendaratan. Bentuk collision juga mendukung slab.
        Vec3 eye = mc.player.getEyePosition(partial);
        Vec3 feet = mc.player.position();
        Vec3 ground = mc.level.clip(new ClipContext(feet.add(0, 0.5, 0),
                feet.add(0, -3.0, 0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, mc.player)).getLocation();
        Vec3 focus = new Vec3(eye.x, ground.y + (eye.y - feet.y) * 0.75, eye.z);
        double yaw = Math.toRadians(mc.player.getViewYRot(partial) + 220f * (1f - e));
        double radius = 12.0 * (1f - e) + 3.5 * e;
        double height = 7.0 * (1f - e) + 0.4 * e;
        Vec3 wanted = eye.add(Math.sin(yaw) * radius, height, -Math.cos(yaw) * radius);
        // jangan menembus blok
        Vec3 pos = mc.level.clip(new ClipContext(eye, wanted, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, mc.player)).getLocation();
        pos = eye.add(pos.subtract(eye).scale(0.92));
        Vec3 look = focus.subtract(pos);
        setPosition(pos);
        setRotation((float) Math.toDegrees(Math.atan2(-look.x, look.z)),
                (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())));
    }
}
