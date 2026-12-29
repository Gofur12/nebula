package dev.nebula.client.ai;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.nio.file.Files;
import java.util.Properties;

/** Directional screen markers for saved points, scoped to world and dimension. */
public final class NebulaWaypointHud {
    private NebulaWaypointHud() {}
    private static final Properties points = new Properties();
    private static long nextReload;
    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.options.hideGui) return;
        long now = System.currentTimeMillis();
        if (now >= nextReload) {
            nextReload = now + 2000;
            points.clear();
            var file = FabricLoader.getInstance().getConfigDir().resolve("nebula-waypoints.properties");
            if (Files.exists(file)) try (var in = Files.newInputStream(file)) { points.load(in); }
            catch (Exception ignored) { points.clear(); }
        }
        String world = mc.getCurrentServer() != null ? "server:" + mc.getCurrentServer().ip
            : mc.getSingleplayerServer() != null ? "local:" + mc.getSingleplayerServer().getWorldData().getLevelName() : "unknown";
        String scope = world + "|" + mc.level.dimension().identifier() + "|";
        var p = mc.player;
        int w = g.guiWidth(), h = g.guiHeight();
        for (String key : points.stringPropertyNames()) {
            if (!key.equals(scope + "base") && !key.startsWith(scope + "waypoint:")) continue;
            try {
                String name = key.equals(scope + "base") ? "base" : key.substring((scope + "waypoint:").length());
                if (points.containsKey(scope + "hidden:" + name)) continue;
                String[] xyz = points.getProperty(key).split(", ");
                double dx = Double.parseDouble(xyz[0]) - p.getX(), dy = Double.parseDouble(xyz[1]) - p.getY(), dz = Double.parseDouble(xyz[2]) - p.getZ();
                double yaw = Math.toDegrees(Math.atan2(-dx, dz));
                double diff = net.minecraft.util.Mth.wrapDegrees(yaw - p.getYRot());
                if (Math.abs(diff) > 85) continue;
                int x = (int)(w * 0.5 + diff / 85.0 * (w * 0.44));
                int y = h / 3;
                String label = name + "  " + Math.round(Math.sqrt(dx*dx + dy*dy + dz*dz)) + "m";
                int tw = mc.font.width(label);
                g.fill(x - 4, y - 4, x + 5, y + 5, 0xCC241331);
                g.fill(x - 2, y - 2, x + 3, y + 3, 0xFFE080FF);
                g.fill(x - tw/2 - 3, y + 6, x + tw/2 + 3, y + 18, 0xAA241331);
                g.drawString(mc.font, label, x - tw/2, y + 8, 0xFFFFFFFF, true);
            } catch (RuntimeException ignored) { }
        }
    }
}
