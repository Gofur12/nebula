package com.soundify.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.AABB;

/** Tracks local crossbow fireworks only; ordinary fireworks remain vanilla. */
public final class CrossbowFireworkTracker {
    private static long shotAt, markedAt;
    private static double x, y, z;
    private static Object level;
    private CrossbowFireworkTracker() {}
    public static void recordShot() {
        var client = Minecraft.getInstance();
        level = client.level;
        shotAt = System.currentTimeMillis();
        markedAt = 0;
    }
    public static boolean matches(FireworkRocketEntity rocket) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.level != level || shotAt == 0
                || System.currentTimeMillis() - shotAt > 12000) return false;
        return rocket.isShotAtAngle() && rocket.getOwner() == client.player;
    }
    public static void mark(FireworkRocketEntity rocket) {
        if (!matches(rocket)) return;
        markedAt = System.currentTimeMillis();
        x = rocket.getX(); y = rocket.getY(); z = rocket.getZ();
    }
    public static boolean consume(double bx, double by, double bz) {
        var client = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        if (client.level == null || client.level != level || shotAt == 0 || now - shotAt > 12000) return false;
        boolean found = markedAt != 0 && now - markedAt <= 1000
                && distance(x, y, z, bx, by, bz) <= 64;
        if (!found) {
            var area = new AABB(bx-8, by-8, bz-8, bx+8, by+8, bz+8);
            for (var rocket : client.level.getEntitiesOfClass(FireworkRocketEntity.class, area)) {
                if (matches(rocket) && distance(rocket.getX(), rocket.getY(), rocket.getZ(), bx, by, bz) <= 64) {
                    found = true; break;
                }
            }
        }
        if (found) { shotAt = 0; markedAt = 0; }
        return found;
    }
    private static double distance(double ax, double ay, double az, double bx, double by, double bz) {
        return (ax-bx)*(ax-bx)+(ay-by)*(ay-by)+(az-bz)*(az-bz);
    }
}
