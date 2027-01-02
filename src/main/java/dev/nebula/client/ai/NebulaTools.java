package dev.nebula.client.ai;

import com.google.gson.*;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import java.nio.file.*;
import java.util.*;

/** Aksi yang boleh dijalankan model: musik, pengaturan tampilan, info game, waypoint. */
final class NebulaTools {
    private NebulaTools() {}

    /** Hanya modul tampilan, HUD, dan optimasi. */
    private static final List<String> MODULES = List.of(
        "armor_hud", "biome_display", "block_highlight", "container_highlight", "coordinates", "cps_counter",
        "custom_crosshair", "custom_nametags", "damage_tint", "direction_hud", "dynamic_crosshair",
        "dynamic_music_hud", "fps_booster", "fps_display", "fullbright", "health_hud", "hunger_hud",
        "inventory_status", "item_highlight", "no_fire_overlay", "no_pumpkin_overlay", "no_vignette",
        "particle_optimization", "ping_display", "playtime_display", "saturation_display", "smooth_fps",
        "speedometer", "target_hud", "toggle_sprint", "totem_counter", "weather_optimization",
        "entity_optimization", "cloud_optimization");
    private static final List<String> VISUALS = List.of(
        "hud", "cyberspace", "anime_sky", "custom_sky", "liquid_glass", "animations", "inventory_skin", "menu_skin", "spatial_gui");

    private static JsonArray schema;

    static synchronized JsonArray schema() {
        if (schema != null) return schema;
        List<String> features = new ArrayList<>(VISUALS);
        features.addAll(MODULES);
        features.add("auto_farm");
        schema = new JsonArray();
        schema.add(tool("music", "Putar lagu dari YouTube Music atau kendalikan pemutar.",
            param("action", List.of("play", "pause", "resume", "stop", "next", "previous", "volume", "shuffle", "repeat", "now_playing", "queue"), "aksi"),
            param("query", null, "judul dan penyanyi, hanya untuk play"),
            param("value", null, "volume 0-100, hanya untuk volume")));
        schema.add(tool("game_info", "Baca kondisi pemain atau dunia saat ini.",
            param("action", List.of("status", "inventory", "equipment", "looking_at", "nearby", "environment"), "info yang diminta")));
        schema.add(tool("find_village", "Cari struktur desa terdekat dengan sistem locate vanilla, lalu buat waypoint. Bukan entity villager.",
            param("action", List.of("find"), "cari village")));
        schema.add(tool("find_structure", "Cari struktur dunia dengan locate vanilla dan buat waypoint. Gunakan nama struktur yang diminta.",
            param("structure", List.of("village", "stronghold", "mineshaft", "ruined_portal", "shipwreck", "ocean_ruin", "monument", "mansion", "buried_treasure", "nether_fortress", "bastion_remnant", "nether_fossil", "end_city"), "jenis struktur")));
        schema.add(tool("waypoint", "Simpan atau cek lokasi bernama di dunia ini.",
            param("action", List.of("save", "show", "delete", "list"), "aksi"),
            param("name", null, "nama titik, default base")));
        schema.add(tool("toggle_feature", "Nyalakan atau matikan fitur tampilan client.",
            param("feature", features, "nama fitur"),
            param("state", List.of("on", "off"), "kondisi")));
        schema.add(tool("set_option", "Ubah nilai pengaturan client.",
            param("option", List.of("quality", "ui_scale", "transparency", "client_volume"), "pengaturan"),
            param("value", null, "quality: low/medium/high; lainnya angka")));
        return schema;
    }

    private record Param(String name, List<String> values, String description) {}

    private static Param param(String name, List<String> values, String description) {
        return new Param(name, values, description);
    }

    private static JsonObject tool(String name, String description, Param... params) {
        JsonObject properties = new JsonObject();
        for (Param p : params) {
            JsonObject spec = new JsonObject();
            spec.addProperty("type", "string");
            spec.addProperty("description", p.description());
            if (p.values() != null) {
                JsonArray values = new JsonArray();
                p.values().forEach(values::add);
                spec.add("enum", values);
            }
            properties.add(p.name(), spec);
        }
        JsonArray required = new JsonArray();
        required.add(params[0].name());
        JsonObject parameters = new JsonObject();
        parameters.addProperty("type", "object");
        parameters.add("properties", properties);
        parameters.add("required", required);
        JsonObject function = new JsonObject();
        function.addProperty("name", name);
        function.addProperty("description", description);
        function.add("parameters", parameters);
        JsonObject tool = new JsonObject();
        tool.addProperty("type", "function");
        tool.add("function", function);
        return tool;
    }

    private static String text(JsonObject args, String key) {
        return args.has(key) && !args.get(key).isJsonNull() ? args.get(key).getAsString().trim() : "";
    }

    private static int number(String value, int fallback) {
        String digits = value.replaceAll("[^0-9]", "");
        return digits.isEmpty() || digits.length() > 4 ? fallback : Integer.parseInt(digits);
    }

    /** Dipanggil di luar thread render. */
    static String music(JsonObject args) throws Exception {
        String action = text(args, "action");
        if (action.equals("play")) return NebulaMusicControl.play(text(args, "query"));
        int value = number(text(args, "value"), 70);
        return Minecraft.getInstance().submit(() -> NebulaMusicControl.control(action, value))
            .get(5, java.util.concurrent.TimeUnit.SECONDS);
    }

    /** Dipanggil di thread render. */
    static String run(String name, JsonObject args) {
        return switch (name) {
            case "find_village", "find_villager" -> findVillage();
            case "find_structure" -> findStructure(text(args, "structure"));
            case "game_info" -> gameInfo(text(args, "action"));
            case "waypoint" -> waypoint(text(args, "action"), text(args, "name"));
            case "toggle_feature" -> toggle(text(args, "feature"), !text(args, "state").equals("off"));
            case "set_option" -> option(text(args, "option"), text(args, "value"));
            default -> "Tool tidak dikenal.";
        };
    }

    private static String toggle(String feature, boolean on) {
        if (feature.equals("auto_farm")) return dev.nebula.client.runtime.NebulaAutomation.setAutoFarm(on);
        NebulaConfig c = NebulaConfig.get();
        switch (feature) {
            case "hud" -> c.hudEnabled = on;
            case "cyberspace" -> c.cyberspaceEnabled = on;
            case "anime_sky" -> c.animeSkyEnabled = on;
            case "custom_sky" -> c.customSkyEnabled = on;
            case "liquid_glass" -> c.liquidGlass = on;
            case "animations" -> c.animations = on;
            case "inventory_skin" -> c.inventorySkinEnabled = on;
            case "menu_skin" -> c.menuSkin = on;
            case "spatial_gui" -> c.spatialGui = on;
            default -> {
                if (!MODULES.contains(feature)) return "Fitur " + feature + " tidak bisa diatur lewat suara.";
                c.moduleStates.put(feature, on);
            }
        }
        NebulaConfig.save();
        return feature.replace('_', ' ') + (on ? " aktif." : " nonaktif.");
    }

    private static String option(String option, String value) {
        NebulaConfig c = NebulaConfig.get();
        switch (option) {
            case "quality" -> {
                String v = value.toLowerCase(Locale.ROOT);
                c.quality = v.startsWith("l") || v.equals("rendah") ? 0 : v.startsWith("m") || v.equals("sedang") ? 1 : 2;
                c.performancePreset = c.quality == 0 ? "Low" : c.quality == 1 ? "Medium" : "High";
            }
            case "ui_scale" -> c.uiScale = Math.max(60, Math.min(140, number(value, c.uiScale)));
            case "transparency" -> c.transparency = Math.max(0, Math.min(100, number(value, c.transparency)));
            case "client_volume" -> c.soundVolume = Math.max(0, Math.min(100, number(value, c.soundVolume)));
            default -> { return "Pengaturan tidak dikenal."; }
        }
        NebulaConfig.save();
        return "Pengaturan " + option.replace('_', ' ') + " diubah.";
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "kosong";
        String out = stack.getHoverName().getString() + " x" + stack.getCount();
        if (stack.isDamageableItem())
            out += " (durabilitas " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage() + ")";
        return out;
    }

    private static String coords(BlockPos p) { return p.getX() + ", " + p.getY() + ", " + p.getZ(); }

    private static String gameInfo(String topic) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.level == null) return "Pemain belum masuk dunia.";
        switch (topic) {
            case "inventory" -> {
                Map<String, Integer> counts = new LinkedHashMap<>();
                var inv = p.getInventory();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    var stack = inv.getItem(i);
                    if (!stack.isEmpty()) counts.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
                }
                if (counts.isEmpty()) return "Inventory kosong.";
                var out = new StringJoiner(", ");
                counts.forEach((item, count) -> out.add(item + " x" + count));
                return "Inventory: " + out + ".";
            }
            case "equipment" -> {
                return "Tangan: " + describe(p.getMainHandItem()) + "; tangan kiri: " + describe(p.getOffhandItem())
                    + "; helm: " + describe(p.getItemBySlot(EquipmentSlot.HEAD))
                    + "; dada: " + describe(p.getItemBySlot(EquipmentSlot.CHEST))
                    + "; celana: " + describe(p.getItemBySlot(EquipmentSlot.LEGS))
                    + "; sepatu: " + describe(p.getItemBySlot(EquipmentSlot.FEET)) + ".";
            }
            case "looking_at" -> {
                if (mc.hitResult instanceof EntityHitResult hit) {
                    var e = hit.getEntity();
                    return "Melihat " + e.getName().getString()
                        + (e instanceof LivingEntity living ? " dengan HP " + Math.round(living.getHealth()) : "") + ".";
                }
                if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
                    return "Melihat blok " + mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString()
                        + " di " + coords(hit.getBlockPos()) + ".";
                return "Tidak melihat apa pun yang dekat.";
            }
            case "nearby" -> {
                var near = mc.level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16),
                    e -> e != p && e.isAlive());
                near.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
                if (near.isEmpty()) return "Tidak ada makhluk dalam 16 blok.";
                var out = new StringJoiner(", ");
                near.stream().limit(8).forEach(e -> out.add(e.getName().getString() + " " + Math.round(e.distanceTo(p)) + " blok"));
                return "Di sekitar: " + out + ".";
            }
            case "environment" -> {
                String weather = mc.level.isThundering() ? "badai petir" : mc.level.isRaining() ? "hujan" : "cerah";
                String time = Math.floorMod(mc.level.getDayTime(), 24000L) < 12000L ? "siang" : "malam";
                return "Dimensi " + mc.level.dimension().identifier() + ", " + time + ", " + weather + ".";
            }
            default -> {
                return "HP " + Math.round(p.getHealth()) + ", lapar " + p.getFoodData().getFoodLevel() + "/20, armor "
                    + p.getArmorValue() + ", napas " + p.getAirSupply() + "/" + p.getMaxAirSupply()
                    + ", posisi " + coords(p.blockPosition()) + ".";
            }
        }
    }

    static String findVillage() {
        return findStructure("village");
    }

    static String findStructure(String requested) {
        String name = requested.toLowerCase(Locale.ROOT);
        String tagName = switch (name) {
            case "village", "stronghold", "mineshaft", "ruined_portal", "shipwreck", "ocean_ruin" -> name;
            case "nether_fortress", "bastion_remnant", "nether_fossil", "end_city" -> "nebula:" + name;
            case "monument" -> "on_ocean_explorer_maps";
            case "mansion" -> "on_woodland_explorer_maps";
            case "buried_treasure" -> "on_treasure_maps";
            default -> "";
        };
        if (tagName.isEmpty()) return "Jenis struktur tidak didukung.";
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return "Pemain belum masuk dunia.";
        var server = mc.getSingleplayerServer();
        if (server == null) return "Locate struktur di multiplayer memerlukan dukungan atau izin server.";
        var levelKey = mc.level.dimension();
        var origin = mc.player.blockPosition();
        server.execute(() -> {
            try {
                var level = server.getLevel(levelKey);
                if (level == null) return;
                var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                    net.minecraft.resources.Identifier.parse(tagName.contains(":") ? tagName : "minecraft:" + tagName));
                var found = level.findNearestMapStructure(tag, origin, 100, false);
                mc.execute(() -> {
                    if (mc.getSingleplayerServer() != server || mc.level == null || !mc.level.dimension().equals(levelKey)) return;
                    String message = found == null ? name + " tidak ditemukan dalam jangkauan locate vanilla."
                        : waypoint("save", name.equals("village") ? "village" : "structure:" + name, found)
                            + " Jarak horizontal " + Math.round(Math.hypot(found.getX() - origin.getX(), found.getZ() - origin.getZ())) + " blok.";
                    NebulaAiBridge.say(message, true);
                });
            } catch (Exception e) {
                dev.nebula.client.NebulaClient.LOGGER.warn("Structure locate failed", e);
                mc.execute(() -> NebulaAiBridge.say("Pencarian struktur gagal, cek log.", true));
            }
        });
        return "Pencarian " + name + " sedang berjalan.";
    }

    private static String waypoint(String action, String rawName) {
        return waypoint(action, rawName, null);
    }

    private static String waypoint(String action, String rawName, BlockPos target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return "Pemain belum masuk dunia.";
        String name = rawName.isBlank() ? "base" : rawName.toLowerCase(Locale.ROOT);
        String world = mc.getCurrentServer() != null ? "server:" + mc.getCurrentServer().ip
            : mc.getSingleplayerServer() != null ? "local:" + mc.getSingleplayerServer().getWorldData().getLevelName() : "unknown";
        String scope = world + "|" + mc.level.dimension().identifier() + "|";
        String key = name.equals("base") ? scope + "base" : scope + "waypoint:" + name;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("nebula-waypoints.properties");
        try {
            Properties points = new Properties();
            if (Files.exists(file)) try (var in = Files.newInputStream(file)) { points.load(in); }
            if (action.equals("list")) {
                var names = new TreeSet<String>();
                for (String k : points.stringPropertyNames()) {
                    if (k.equals(scope + "base")) names.add("base");
                    else if (k.startsWith(scope + "waypoint:")) names.add(k.substring((scope + "waypoint:").length()));
                }
                return names.isEmpty() ? "Belum ada titik tersimpan di dimensi ini." : "Titik: " + String.join(", ", names) + ".";
            }
            if (action.equals("save") || action.equals("delete")) {
                if (action.equals("save")) {
                    points.setProperty(key, coords(target == null ? mc.player.blockPosition() : target));
                    points.remove(scope + "hidden:" + name);
                }
                else {
                    if (points.remove(key) == null) return "Titik " + name + " belum ada.";
                    points.remove(scope + "hidden:" + name);
                }
                try (var out = Files.newOutputStream(file)) { points.store(out, "Nebula waypoints"); }
                return action.equals("save") ? "Titik " + name + " disimpan di " + points.getProperty(key) + "."
                    : "Titik " + name + " dihapus.";
            }
            String saved = points.getProperty(key);
            if (saved == null) return "Titik " + name + " belum disimpan di dunia dan dimensi ini.";
            // A show request reactivates a previously reached marker.
            if (points.remove(scope + "hidden:" + name) != null) {
                try (var out = Files.newOutputStream(file)) { points.store(out, "Nebula waypoints"); }
            }
            String[] xyz = saved.split(", ");
            double dx = Integer.parseInt(xyz[0]) - mc.player.getX();
            double dy = Integer.parseInt(xyz[1]) - mc.player.getY();
            double dz = Integer.parseInt(xyz[2]) - mc.player.getZ();
            String direction = ((dz < -0.5 ? "utara " : dz > 0.5 ? "selatan " : "") + (dx < -0.5 ? "barat" : dx > 0.5 ? "timur" : "")).trim();
            return "Titik " + name + " di " + saved + ", sekitar " + Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz))
                + " blok" + (direction.isEmpty() ? "" : " ke arah " + direction) + ".";
        } catch (Exception e) {
            dev.nebula.client.NebulaClient.LOGGER.warn("Waypoint failed", e);
            return "Gagal membaca atau menyimpan titik.";
        }
    }
}
