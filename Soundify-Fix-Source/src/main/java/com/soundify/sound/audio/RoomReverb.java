package com.soundify.sound.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

/** Low-frequency client-side enclosure sampling; never raycasts on the audio thread. */
public final class RoomReverb {
    private static volatile float amount;
    private static int ticks;
    private RoomReverb() {}
    public static float amount() { return amount; }
    public static void tick(Minecraft client) {
        if (!com.soundify.config.SoundifyUiSettings.active() || client.level == null || client.player == null || client.isPaused()) {
            amount = 0; ticks = 0; return;
        }
        if (++ticks < 10) return;
        ticks = 0;
        Vec3 eye = client.player.getEyePosition();
        Vec3[] directions = {new Vec3(1,0,0), new Vec3(-1,0,0), new Vec3(0,1,0),
                new Vec3(0,-1,0), new Vec3(0,0,1), new Vec3(0,0,-1)};
        float enclosed = 0;
        for (Vec3 dir : directions) {
            Vec3 end = eye.add(dir.scale(12));
            var hit = client.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, client.player));
            if (hit.getType() != HitResult.Type.MISS)
                enclosed += 1.0f - (float)Math.min(1, eye.distanceTo(hit.getLocation()) / 12.0);
        }
        float target = Math.max(0, Math.min(1, (enclosed - 1.0f) / 3.0f));
        amount += (target - amount) * 0.35f;
    }
}
