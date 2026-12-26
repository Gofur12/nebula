package dev.nebula.client.ai;

import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import java.nio.file.*;
import java.util.Locale;
import java.util.Properties;

/** Local, read-only world context and per-world waypoints for voice commands. */
public final class NebulaSurvivalFeatures {
    private NebulaSurvivalFeatures() {}
    private static Path file() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("nebula-waypoints.properties");
    }
    private static String world(Minecraft mc) {
        if (mc.getCurrentServer() != null) return "server:" + mc.getCurrentServer().ip;
        if (mc.getSingleplayerServer() != null) return "local:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        return "unknown";
    }
    private static Properties read() throws Exception {
        Properties p = new Properties();
        if (Files.exists(file())) try (var in = Files.newInputStream(file())) { p.load(in); }
        return p;
    }
    private static String coords(BlockPos p) { return p.getX() + ", " + p.getY() + ", " + p.getZ(); }
    /** Returns null for requests that should continue to the conversational model. */
    public static String handle(String input) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        String key = world(mc) + "|" + mc.level.dimension().identifier() + "|base";
        try {
            if (q.matches(".*(simpan|ingat|save).*(base|markas|waypoint).*")) {
                Properties p = read();
                p.setProperty(key, coords(mc.player.blockPosition()));
                try (var out = Files.newOutputStream(file())) { p.store(out, "Nebula waypoints"); }
                return "Koordinat base disimpan: " + p.getProperty(key);
            }
            if (q.matches(".*(koordinat|coord|lokasi|dimana|di mana).*(base|markas|waypoint).*")) {
                String pos = read().getProperty(key);
                return pos == null ? "Base belum disimpan di dunia ini." : "Koordinat base: " + pos;
            }
            if (q.matches(".*(lihat|liat|looking at|block apa|blok apa).*")) {
                if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK)
                    return "Blok yang kamu lihat: " + mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
                if (mc.hitResult instanceof EntityHitResult hit)
                    return "Entity yang kamu lihat: " + hit.getEntity().getName().getString();
                return "Tidak ada blok atau entity yang sedang kamu lihat.";
            }
            if (q.matches(".*(status survival|cek hp|cek hunger|cek inventory|kondisi gua|kondisi aku).*")) {
                var p = mc.player;
                int food = 0;
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                    var stack = p.getInventory().getItem(i);
                    if (!stack.isEmpty() && stack.has(net.minecraft.core.component.DataComponents.FOOD)) food += stack.getCount();
                }
                return "HP " + Math.round(p.getHealth()) + ", hunger " + p.getFoodData().getFoodLevel() + ", makanan " + food + " item. Posisi " + coords(p.blockPosition()) + ".";
            }
        } catch (Exception e) { NebulaClient.LOGGER.warn("Survival command failed", e); return "Gagal membaca atau menyimpan data survival."; }
        return null;
    }
}
