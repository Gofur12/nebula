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
    private static long nextCheck, lastWarning;
    private static String lastAlert = "";
    private static boolean hungerWarned, stockWarned, bagWarned;
    /** Called on the client thread. Rate-limited; never queries the network. */
    public static void tick(Minecraft mc) {
        if (!NebulaAi.isEnabled() || mc.player == null || mc.level == null || mc.screen != null) {
            lastAlert = ""; hungerWarned = false; return;
        }
        long now = System.currentTimeMillis();
        if (now < nextCheck) return;
        nextCheck = now + 2000;
        var p = mc.player;
        if (p.getFoodData().getFoodLevel() > 6) hungerWarned = false;
        int food = foodCount(p);
        if (food > 8) stockWarned = false;
        boolean bagFull = p.getInventory().getFreeSlot() == -1;
        if (!bagFull) bagWarned = false;
        String alert = "";
        if (p.isOnFire()) alert = "Kamu sedang terbakar, cari tempat aman.";
        else if (p.isInWater() && p.getAirSupply() < 60) alert = "Napas hampir habis, naik ke permukaan.";
        else if (p.getHealth() <= 6) alert = "HP kamu rendah, hati-hati.";
        else if (p.getFoodData().getFoodLevel() <= 6 && !hungerWarned) alert = "Hunger kamu rendah, makan dulu.";
        else {
            var held = p.getMainHandItem();
            if (held.isDamageableItem() && held.getMaxDamage() - held.getDamageValue() <= 10)
                alert = "Alat yang kamu pegang hampir rusak.";
            // Food stock is informational, not an emergency: report it only on request.
            else if (!mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,
                    p.getBoundingBox().inflate(6), e -> e.isAlive()).isEmpty())
                alert = "Ada monster di dekat kamu.";
        }
        if (alert.isEmpty()) {
            for (var slot : new net.minecraft.world.entity.EquipmentSlot[] {
                    net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                    net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
                var armor = p.getItemBySlot(slot);
                if (armor.isDamageableItem() && armor.getMaxDamage() - armor.getDamageValue() <= 10) {
                    alert = "Armor kamu ada yang hampir rusak.";
                    break;
                }
            }
        }
        if (alert.isEmpty() && food <= 3 && !stockWarned) alert = "Stok makanan hampir habis, cari lagi yuk.";
        if (alert.isEmpty() && bagFull && !bagWarned) alert = "Inventory kamu penuh.";
        if (alert.isEmpty()) { lastAlert = ""; return; }
        if (!alert.equals(lastAlert) || now - lastWarning >= 60000) {
            if (now - lastWarning < 15000 || NebulaVoice.isBusy()) return;
            lastAlert = alert; lastWarning = now;
            if (alert.equals("Hunger kamu rendah, makan dulu.")) hungerWarned = true;
            if (alert.startsWith("Stok makanan")) stockWarned = true;
            if (alert.equals("Inventory kamu penuh.")) bagWarned = true;
            NebulaVoice.showSubtitle(alert);
            NebulaVoice.speak(alert);
        }
    }
    private static int foodCount(net.minecraft.world.entity.player.Player p) {
        int count = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.has(net.minecraft.core.component.DataComponents.FOOD))
                count += stack.getCount();
        }
        return count;
    }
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
            // Explicit request only: never speak about food stock automatically.
            if (q.matches(".*(cek makanan|stok makanan|makanan apa|makanan di inventory|food inventory|check food).*")) {
                var inv = mc.player.getInventory();
                var foods = new java.util.TreeMap<String, Integer>();
                int total = 0;
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    var stack = inv.getItem(i);
                    if (stack.isEmpty() || !stack.has(net.minecraft.core.component.DataComponents.FOOD)) continue;
                    foods.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
                    total += stack.getCount();
                }
                if (total == 0) return "Tidak ada makanan di inventory.";
                var details = new java.util.StringJoiner(", ");
                foods.forEach((name, count) -> details.add(name + " x" + count));
                return "Stok makanan " + total + " item: " + details + ".";
            }
            // Named waypoints are scoped to the current world and dimension.
            String prefix = world(mc) + "|" + mc.level.dimension().identifier() + "|waypoint:";
            var named = java.util.regex.Pattern.compile("^(?:simpan|save|ingat|hapus|delete|jarak|arah|navigasi|lokasi|koordinat)\\s+(?:waypoint|titik)\\s+([a-z0-9 _-]{1,40})$").matcher(q);
            if (named.matches()) {
                String name = named.group(1).trim();
                String action = q.substring(0, q.indexOf(' '));
                Properties points = read();
                String k = prefix + name;
                if (action.equals("simpan") || action.equals("save") || action.equals("ingat")) {
                    points.setProperty(k, coords(mc.player.blockPosition()));
                    try (var out = Files.newOutputStream(file())) { points.store(out, "Nebula waypoints"); }
                    return "Waypoint " + name + " disimpan: " + points.getProperty(k);
                }
                String pos = points.getProperty(k);
                if (pos == null) return "Waypoint " + name + " belum ada di dimensi ini.";
                if (action.equals("hapus") || action.equals("delete")) {
                    points.remove(k);
                    try (var out = Files.newOutputStream(file())) { points.store(out, "Nebula waypoints"); }
                    return "Waypoint " + name + " dihapus.";
                }
                if (action.equals("arah") || action.equals("jarak") || action.equals("navigasi")) {
                    String[] xyz = pos.split(", ");
                    if (xyz.length != 3) return "Koordinat waypoint tidak valid.";
                    double dx = Integer.parseInt(xyz[0]) - mc.player.getX();
                    double dy = Integer.parseInt(xyz[1]) - mc.player.getY();
                    double dz = Integer.parseInt(xyz[2]) - mc.player.getZ();
                    String dir = ((dz < -0.5 ? "utara " : dz > 0.5 ? "selatan " : "") +
                        (dx < -0.5 ? "barat" : dx > 0.5 ? "timur" : "")).trim();
                    return "Waypoint " + name + " sekitar " + Math.round(Math.sqrt(dx*dx+dy*dy+dz*dz))
                        + " blok, arah " + (dir.isEmpty() ? "posisi horizontal sama" : dir)
                        + ", selisih tinggi " + Math.round(dy) + ".";
                }
                return "Waypoint " + name + ": " + pos;
            }
            if (q.matches("^(daftar|list|lihat) (waypoint|titik)$")) {
                var names = new java.util.TreeSet<String>();
                for (String k : read().stringPropertyNames())
                    if (k.startsWith(prefix)) names.add(k.substring(prefix.length()));
                return names.isEmpty() ? "Belum ada waypoint di dimensi ini." : "Waypoint: " + String.join(", ", names);
            }
            if (q.matches(".*(simpan|ingat|save).*(base|markas|waypoint).*")) {
                Properties p = read();
                p.setProperty(key, coords(mc.player.blockPosition()));
                try (var out = Files.newOutputStream(file())) { p.store(out, "Nebula waypoints"); }
                return "Koordinat base disimpan: " + p.getProperty(key);
            }
            if (q.matches(".*(jarak|arah|navigasi|navigate|distance|direction|balik ke|pulang ke).*(base|markas|waypoint).*")) {
                String saved = read().getProperty(key);
                if (saved == null) return "Base belum disimpan di dunia dan dimensi ini.";
                String[] xyz = saved.split(", ");
                if (xyz.length != 3) return "Koordinat base tidak valid.";
                double dx = Integer.parseInt(xyz[0]) - mc.player.getX();
                double dy = Integer.parseInt(xyz[1]) - mc.player.getY();
                double dz = Integer.parseInt(xyz[2]) - mc.player.getZ();
                String ns = dz < -0.5 ? "utara" : dz > 0.5 ? "selatan" : "";
                String ew = dx < -0.5 ? "barat" : dx > 0.5 ? "timur" : "";
                String direction = (ns + " " + ew).trim();
                if (direction.isEmpty()) direction = "posisi horizontal base";
                long distance = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                return "Base sekitar " + distance + " blok, arah " + direction
                    + ", selisih ketinggian " + Math.round(dy) + " blok.";
            }
            if (q.matches(".*(koordinat|coord|lokasi|dimana|di mana).*(base|markas|waypoint).*")) {
                String pos = read().getProperty(key);
                return pos == null ? "Base belum disimpan di dunia ini." : "Koordinat base: " + pos;
            }
            if (q.matches(".*(item di tangan|item yang dipegang|held item|tangan gua|tangan aku).*")) {
                var held = mc.player.getMainHandItem();
                if (held.isEmpty()) return "Tangan utama kamu kosong.";
                String name = held.getHoverName().getString();
                String result = name + " sebanyak " + held.getCount();
                if (held.isDamageableItem()) result += ", durabilitas " + (held.getMaxDamage() - held.getDamageValue()) + "/" + held.getMaxDamage();
                return result + ".";
            }
            if (q.matches(".*(info blok|info block|detail blok|detail block).*")) {
                if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    var state = mc.level.getBlockState(hit.getBlockPos());
                    return "Blok " + state.getBlock().getName().getString() + " di " + coords(hit.getBlockPos()) + ".";
                }
                return "Tidak ada blok yang sedang kamu lihat.";
            }
            if (q.matches(".*(lihat|liat|looking at|block apa|blok apa).*")) {
                if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK)
                    return "Blok yang kamu lihat: " + mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
                if (mc.hitResult instanceof EntityHitResult hit)
                    return "Entity yang kamu lihat: " + hit.getEntity().getName().getString();
                return "Tidak ada blok atau entity yang sedang kamu lihat.";
            }
            if (q.matches(".*(isi inventory|daftar inventory|inventory gua|inventory aku|inventory saya).*")) {
                var inv = mc.player.getInventory();
                java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    var stack = inv.getItem(i);
                    if (!stack.isEmpty()) counts.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
                }
                if (counts.isEmpty()) return "Inventory kosong.";
                java.util.StringJoiner out = new java.util.StringJoiner(", ");
                counts.forEach((name, count) -> out.add(name + " x" + count));
                return "Isi inventory: " + out + ".";
            }
            if (q.matches(".*(alat apa|durabilitas|durability|daya tahan alat).*")) {
                var held = mc.player.getMainHandItem();
                if (held.isEmpty()) return "Tangan kamu kosong.";
                if (!held.isDamageableItem()) return held.getHoverName().getString() + " tidak memakai durabilitas.";
                return held.getHoverName().getString() + " tersisa " + (held.getMaxDamage() - held.getDamageValue()) + " dari " + held.getMaxDamage() + ".";
            }
            if (q.matches(".*(cek lingkungan|kondisi sekitar|info lingkungan|environment status|cuaca sekarang).*")) {
                var level = mc.level;
                var player = mc.player;
                var pos = player.blockPosition();
                String weather = level.isThundering() ? "badai petir" : level.isRaining() ? "hujan" : "cerah";
                String time = Math.floorMod(level.getDayTime(), 24000L) < 12000L ? "siang" : "malam";
                return "Dimensi " + level.dimension().identifier() + ", " + time + ", " + weather
                    + ", cahaya blok " + level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos)
                    + ", cahaya langit " + level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) + ".";
            }
            if (q.matches(".*(posisi gua|posisi aku|koordinat gua|koordinat aku|lokasi sekarang).*")) {
                return "Posisi kamu: " + coords(mc.player.blockPosition()) + ".";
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
