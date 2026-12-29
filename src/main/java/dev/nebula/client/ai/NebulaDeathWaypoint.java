package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;

/** Records the last death once, including when the assistant is disabled. */
public final class NebulaDeathWaypoint {
    private NebulaDeathWaypoint() {}
    private static boolean wasDead;
    private static Object lastLevel;

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            wasDead = false;
            lastLevel = null;
            return;
        }
        if (lastLevel != mc.level) {
            lastLevel = mc.level;
            wasDead = false;
        }
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead) {
            NebulaTools.run("waypoint", deathArgs());
        }
        wasDead = dead;
    }

    private static com.google.gson.JsonObject deathArgs() {
        var args = new com.google.gson.JsonObject();
        args.addProperty("action", "save");
        args.addProperty("name", "death");
        return args;
    }
}
