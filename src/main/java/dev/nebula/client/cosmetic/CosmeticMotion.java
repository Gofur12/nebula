package dev.nebula.client.cosmetic;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Spring-driven swing for capes and hanging hat strings, fed by the local player's movement. */
final class CosmeticMotion {
    private static float capeAngle = 0.1f, capeVel, fwd, fwdVel, side, sideVel, lastYaw;
    private static long last;

    private CosmeticMotion() {}

    static float cape() { return capeAngle; }
    static float forward() { return fwd; }
    static float side() { return side; }

    static void update() {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        long now = System.nanoTime();
        float dt = (now - last) / 1_000_000_000f;
        if (dt < 0.004f) return;
        if (last == 0 || dt > 0.25f) { last = now; lastYaw = p.yBodyRot; return; }
        last = now;

        var v = p.getDeltaMovement();
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        float ahead = (float) (-v.x * Math.sin(yaw) + v.z * Math.cos(yaw));   // blocks per tick
        float right = (float) (-v.x * Math.cos(yaw) - v.z * Math.sin(yaw));
        float turn = Mth.wrapDegrees(p.yBodyRot - lastYaw) / Math.max(dt, 0.01f) / 360f;
        lastYaw = p.yBodyRot;
        float fall = p.onGround() ? 0f : (float) -v.y;
        float speed = Math.min(1f, (float) Math.hypot(v.x, v.z) * 4f);
        double t = (now % 1_000_000_000_000L) / 1_000_000_000.0;
        float flutter = (float) (Math.sin(t * 1.7) * 0.04 + Math.sin(t * 9.0) * 0.12 * speed);

        float capeGoal = Mth.clamp(0.10f + Math.max(0f, ahead) * 3.0f + fall * 1.2f + flutter, 0.03f, 1.35f);
        float fwdGoal = Mth.clamp(ahead * 2.2f + flutter * 0.6f, -0.9f, 0.9f);
        float sideGoal = Mth.clamp(right * 2.2f + turn * 0.6f + (float) Math.sin(t * 1.3) * 0.03f, -0.8f, 0.8f);

        for (float left = dt; left > 0f; left -= 1f / 120f) {
            float h = Math.min(left, 1f / 120f);
            capeVel += ((capeGoal - capeAngle) * 70f - capeVel * 9f) * h;
            capeAngle += capeVel * h;
            fwdVel += ((fwdGoal - fwd) * 45f - fwdVel * 4f) * h;      // loose: keeps swinging
            fwd += fwdVel * h;
            sideVel += ((sideGoal - side) * 45f - sideVel * 4f) * h;
            side += sideVel * h;
        }
        capeAngle = Mth.clamp(capeAngle, 0.02f, 1.5f);
    }
}
