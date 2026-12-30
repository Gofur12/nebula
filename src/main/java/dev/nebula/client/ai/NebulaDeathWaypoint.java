package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.util.Properties;

/** Record a new death once; remove only its marker when the player returns. */
public final class NebulaDeathWaypoint {
    private NebulaDeathWaypoint() {}
    private static boolean wasDead;
    private static Object lastLevel;
    private static int checkTicks;

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            wasDead = false;
            lastLevel = null;
            checkTicks = 0;
            return;
        }
        if (lastLevel != mc.level) {
            lastLevel = mc.level;
            wasDead = false;
            checkTicks = 0;
        }
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead) {
            NebulaTools.run("waypoint", deathArgs("save"));
        }
        wasDead = dead;
        if (dead || mc.screen != null || ++checkTicks < 10) return;
        checkTicks = 0;
        String world = mc.getCurrentServer() != null ? "server:" + mc.getCurrentServer().ip
            : mc.getSingleplayerServer() != null ? "local:" + mc.getSingleplayerServer().getWorldData().getLevelName() : "unknown";
        String key = world + "|" + mc.level.dimension().identifier() + "|waypoint:death";
        var file = FabricLoader.getInstance().getConfigDir().resolve("nebula-waypoints.properties");
        if (!Files.exists(file)) return;
        try {
            Properties points = new Properties();
            try (var in = Files.newInputStream(file)) { points.load(in); }
            // Structure locate returns a horizontal anchor, not the player's walking Y.
            // Hide reached structure markers using horizontal distance; keep other points 3D.
            boolean changed = false;
            String prefix = world + "|" + mc.level.dimension().identifier() + "|waypoint:";
            String hiddenPrefix = world + "|" + mc.level.dimension().identifier() + "|hidden:";
            for (String pointKey : new java.util.ArrayList<>(points.stringPropertyNames())) {
                if (!pointKey.startsWith(prefix) || pointKey.equals(key)) continue;
                String name = pointKey.substring(prefix.length());
                String[] pos = points.getProperty(pointKey).split(", ");
                if (pos.length != 3 || points.containsKey(hiddenPrefix + name)) continue;
                try {
                    double x = Double.parseDouble(pos[0]) + 0.5 - mc.player.getX();
                    double y = Double.parseDouble(pos[1]) - mc.player.getY();
                    double z = Double.parseDouble(pos[2]) + 0.5 - mc.player.getZ();
                    boolean structure = name.equals("village") || name.startsWith("structure:");
                    if (x*x + z*z + (structure ? 0 : y*y) <= (structure ? 256.0 : 9.0)) {
                        if (structure) {
                            // Reached structures are removed permanently. A new locate command
                            // is required to create a marker again.
                            points.remove(pointKey);
                            points.remove(hiddenPrefix + name);
                        } else {
                            points.setProperty(hiddenPrefix + name, "true");
                        }
                        changed = true;
                    }
                } catch (NumberFormatException ignored) {}
            }
            String baseKey = world + "|" + mc.level.dimension().identifier() + "|base";
            String base = points.getProperty(baseKey);
            if (base != null && !points.containsKey(hiddenPrefix + "base")) {
                String[] pos = base.split(", ");
                if (pos.length == 3) try {
                    double x = Double.parseDouble(pos[0]) + 0.5 - mc.player.getX();
                    double y = Double.parseDouble(pos[1]) - mc.player.getY();
                    double z = Double.parseDouble(pos[2]) + 0.5 - mc.player.getZ();
                    if (x*x + y*y + z*z <= 9.0) {
                        points.setProperty(hiddenPrefix + "base", "true");
                        changed = true;
                    }
                } catch (NumberFormatException ignored) {}
            }
            if (changed) try (var out = Files.newOutputStream(file)) { points.store(out, "Nebula waypoints"); }
            String saved = points.getProperty(key);
            if (saved == null) return;
            String[] xyz = saved.split(", ");
            if (xyz.length != 3) return;
            double dx = Integer.parseInt(xyz[0]) + 0.5 - mc.player.getX();
            double dy = Integer.parseInt(xyz[1]) - mc.player.getY();
            double dz = Integer.parseInt(xyz[2]) + 0.5 - mc.player.getZ();
            if (dx * dx + dy * dy + dz * dz <= 9.0) {
                NebulaTools.run("waypoint", deathArgs("delete"));
            }
        } catch (Exception e) {
            dev.nebula.client.NebulaClient.LOGGER.warn("Death waypoint check failed", e);
        }
    }

    private static com.google.gson.JsonObject deathArgs(String action) {
        var args = new com.google.gson.JsonObject();
        args.addProperty("action", action);
        args.addProperty("name", "death");
        return args;
    }
}
