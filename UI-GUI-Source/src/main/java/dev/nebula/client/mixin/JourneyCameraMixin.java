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
        var groundHit = mc.level.clip(new ClipContext(feet.add(0, 0.5, 0),
                feet.add(0, -3.0, 0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, mc.player));
        Vec3 ground = groundHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                ? feet : groundHit.getLocation();
        Vec3 focus = new Vec3(eye.x, ground.y + (eye.y - feet.y) * 0.75, eye.z);
        double yaw = Math.toRadians(mc.player.getViewYRot(partial) + 360f + 220f * (1f - e));
        // Tahap pertama turun ke titik spawn; tahap berikutnya orbit kamera.
        float raw = Math.min(1f, progress / 0.55f);
        float descent = raw * raw * (3f - 2f * raw);
        double radius = progress < 0.55f ? 8.0 - 4.5 * descent : 3.5;
        double height = progress < 0.55f ? 8.0 - 7.6 * descent : 0.4;
        // Dampened impact at the same point as the landing dust and body pose.
        float impact = Math.max(0f, 1f - Math.abs(progress - 0.874f) / 0.07f);
        impact = impact * impact * (3f - 2f * impact);
        height -= 0.18 * impact;
        radius += 0.12 * impact;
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
