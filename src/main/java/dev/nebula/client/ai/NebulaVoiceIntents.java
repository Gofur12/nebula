package dev.nebula.client.ai;

import dev.nebula.client.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import java.util.Locale;
import java.util.Set;

/** Turns casual Indonesian speech into the command wording the local handlers understand. */
final class NebulaVoiceIntents {
    private NebulaVoiceIntents() {}

    static int musicVolume = 70;   // last volume set by voice
    private static final Set<String> MODULE_IDS = Set.of(
        "absorption_hud", "animated_panorama", "anti_fall", "armor_glint_control", "armor_hud",
        "attack_cooldown_indicator", "auto_farm", "auto_jump", "auto_mining", "automatic_entity_distance",
        "automatic_particle_adjustment", "automatic_render_distance", "automatic_simulation_distance", "biome_display", "block_highlight",
        "block_outline_customization", "cloud_optimization", "container_highlight", "coordinates", "coordinates_display",
        "coordinates_hud", "cps_counter", "critical_hit_indicator", "custom_crosshair", "custom_nametags",
        "custom_sky", "damage_tint", "dimension_display", "direction_hud", "direction_indicator",
        "dynamic_crosshair", "dynamic_music_hud", "enchantment_glint_control", "entity_control", "entity_highlight",
        "entity_optimization", "esp_base", "esp_chest", "esp_player", "experience_hud",
        "facing_direction", "fall_distance", "fps_booster", "fps_display", "fullbright",
        "god_mode", "golden_apple_counter", "health_hud", "hit_color_indicator", "hunger_hud",
        "inventory_status", "item_highlight", "left_cps", "level_display", "motion_information",
        "movement_speed", "movement_statistics", "nebula_sky_3d", "no_fire_overlay", "no_pumpkin_overlay",
        "no_spyglass_overlay", "no_vignette", "particle_control", "particle_optimization", "ping_display",
        "player_information_hud", "player_nametags", "player_speed", "playtime_display", "potion_counter",
        "right_cps", "run_fast", "saturation_display", "selected_item_display", "smooth_fps",
        "sneak_status_hud", "speedometer", "sprint_status_hud", "survival_flight", "target_armor",
        "target_distance", "target_health", "target_health_bar", "target_hud", "target_name",
        "toggle_sprint", "totem_counter", "trigger_bot", "triple_jump", "velocity_display",
        "weather_optimization", "xray");

    static String normalize(String input) {
        if (input == null) return "";
        String q = input.toLowerCase(Locale.ROOT).trim()
            .replaceAll("[.!?]+$", "")
            .replaceFirst("^(?:(?:hey|hei|hai|halo|oke|ok)[, ]+)?nebula\\b[, ]*", "")
            .replace(",", " ").replaceAll("\\s+", " ")
            .replaceFirst("^(?:(?:tolong|coba|bisa|please|dong|aku|gua|gue|saya|mau|pengen|pengin)\\s+)+", "")
            .replaceAll("\\b(?:dengerin|mainkan|play)\\b", "putar")
            .replaceAll("\\b(?:aktifin|aktivin|nyalain|idupin|hidupin)\\b", "aktifkan")
            .replaceAll("\\b(?:matiin|nonaktifin)\\b", "matikan")
            .replaceAll("\\b(?:puter|puterin|putarin|setel|setelin|mainin)\\b", "putar")
            .replaceAll("\\b(?:kecilin|pelanin|kecilkan|pelankan)\\b", "turunkan")
            .replaceAll("\\b(?:gedein|kencengin|besarin|besarkan|keraskan)\\b", "naikkan")
            .replaceAll("\\bgantiin\\b", "ganti")
            .replaceAll("(?:[, ]+(?:dong|donk|deh|nih|lah|ya|yah|please))+$", "")
            .trim();
        // "putar aimer" means "putar lagu aimer"
        if (q.startsWith("putar ") && !q.matches("^putar (?:lagu|musik|music|playlist)\\b.*"))
            q = "putar lagu " + q.substring(6);
        q = q.replaceFirst("^putar (?:musik|music)\\s+(?!playlist)", "putar lagu ");
        return q;
    }

    static boolean isMulti(String q) {
        return q.split(SPLIT).length > 1;
    }

    static final String SPLIT = "\\s*;\\s*|,?\\s+(?:dan kemudian|lalu|terus|abis itu|habis itu)\\s+"
        + "|,?\\s+(?:dan|sama)\\s+(?=aktifkan|matikan|putar|ganti|naikkan|turunkan|pause|jeda)";

    /** Returns null when the sentence is not one of these commands. */
    static String handle(String q) {
        if (q.matches("^putar (?:lagu|musik|music)$") && !NativeAudioPlayer.get().isActive())
            return NebulaClientCommands.handle("putar lagu lofi chill mix");
        var mood = java.util.regex.Pattern.compile("^putar (?:lagu|musik)(?: (?:buat|untuk|yang|suasana|pas))? "
            + "(santai|chill|semangat|sedih|galau|fokus|tidur|mining|nambang|berantem|pvp)$").matcher(q);
        if (mood.matches()) {
            String search = switch (mood.group(1)) {
                case "santai", "chill" -> "lofi chill mix";
                case "semangat" -> "upbeat anime songs";
                case "sedih", "galau" -> "lagu galau";
                case "fokus" -> "focus instrumental music";
                case "tidur" -> "relaxing sleep music";
                case "mining", "nambang" -> "calm gaming music";
                default -> "epic battle music";
            };
            return NebulaClientCommands.handle("putar lagu " + search);
        }
        if (q.matches("^(?:naikkan|turunkan) (?:volume|volum|suara)(?: musik| lagu| music)?(?: (?:nya|dikit|sedikit))?$")) {
            musicVolume = Math.max(0, Math.min(100, musicVolume + (q.startsWith("naikkan") ? 20 : -20)));
            NativeAudioPlayer.get().setVolume(musicVolume / 100f);
            return "Volume musik " + musicVolume + " persen.";
        }
        if (q.matches("^ganti suara.*(?:ceria|cewek|perempuan|wanita)$")) {
            NebulaVoice.selectVoice(NebulaVoice.VOICE_FEMALE);
            return "Oke, sekarang pakai suara yang lebih ceria!";
        }
        if (q.matches("^ganti suara.*(?:santai|cowok|cowo|laki-laki|pria)$")) {
            NebulaVoice.selectVoice(NebulaVoice.VOICE_MALE);
            return "Sip, ganti ke suara cowok yang santai.";
        }
        var m = java.util.regex.Pattern.compile("^(aktifkan|nyalakan|matikan)\\s+(?:modul\\s+|fitur\\s+)?(.+)$").matcher(q);
        if (m.matches()) {
            String id = m.group(2).replaceAll("[^a-z0-9]+", "_");
            if (MODULE_IDS.contains(id) && !id.equals("custom_sky")) {
                boolean on = !m.group(1).equals("matikan");
                NebulaConfig c = NebulaConfig.get();
                c.moduleStates.put(id, on);
                NebulaConfig.save();
                return m.group(2) + (on ? " aktif." : " nonaktif.");
            }
        }
        return null;
    }
}
