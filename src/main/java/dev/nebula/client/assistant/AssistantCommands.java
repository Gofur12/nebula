package dev.nebula.client.assistant;

import dev.nebula.client.config.NebulaConfig;
import java.util.Locale;
import java.util.Map;

/** Local, deterministic command router. No microphone or network access. */
public final class AssistantCommands {
    private AssistantCommands() {}
    private static final Map<String, String> MODULES = Map.ofEntries(
        Map.entry("fps", "fps_display"), Map.entry("fps display", "fps_display"),
        Map.entry("ping", "ping_display"), Map.entry("ping display", "ping_display"),
        Map.entry("coordinates", "coordinates_hud"), Map.entry("koordinat", "coordinates_hud"),
        Map.entry("coordinates hud", "coordinates_hud"), Map.entry("direction hud", "direction_hud"),
        Map.entry("custom crosshair", "custom_crosshair"), Map.entry("dynamic crosshair", "dynamic_crosshair"),
        Map.entry("damage tint", "damage_tint"), Map.entry("custom sky", "custom_sky"),
        Map.entry("fullbright", "fullbright")
    );

    /** Call on the Minecraft client thread. A speech adapter can submit a transcript here. */
    public static String execute(String transcript) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.assistantEnabled) return "Assistant is off.";
        if (transcript == null || transcript.length() > 256) return "Invalid command.";
        String s = transcript.toLowerCase(Locale.ROOT).trim()
            .replaceAll("[\\p{Punct}]+", " ").replaceAll("\\s+", " ").trim();
        if (s.startsWith("hey nebula ")) s = s.substring(11).trim();
        else if (s.startsWith("hai nebula ")) s = s.substring(11).trim();
        if (s.equals("status") || s.equals("status survival") || s.equals("survival status")) return AssistantSurvival.status(false);
        if (s.equals("lokasi") || s.equals("koordinat saya") || s.equals("my coordinates")) return AssistantSurvival.status(true);
        if (s.startsWith("putar musik ")) return AssistantMusic.search(s.substring(12).trim());
        if (s.startsWith("play music ")) return AssistantMusic.search(s.substring(11).trim());
        if (s.startsWith("putar ")) return AssistantMusic.search(s.substring(6).trim());
        if (s.startsWith("play song ")) return AssistantMusic.search(s.substring(10).trim());
        if (s.equals("pause") || s.equals("pause music") || s.equals("jeda musik")) return AssistantMusic.control("pause");
        if (s.equals("resume") || s.equals("resume music") || s.equals("lanjut musik")) return AssistantMusic.control("resume");
        if (s.equals("next") || s.equals("next song") || s.equals("lagu berikutnya")) return AssistantMusic.control("next");
        if (s.equals("previous") || s.equals("previous song") || s.equals("lagu sebelumnya")) return AssistantMusic.control("previous");
        if (s.equals("stop music") || s.equals("stop musik")) return AssistantMusic.control("stop");
        if (s.equals("help") || s.equals("bantuan")) return "Musik: putar <judul>, pause, lanjut musik, lagu berikutnya, lagu sebelumnya, stop musik. Survival: status, lokasi. Modul: aktifkan/nonaktifkan <nama>.";
        boolean on;
        String name;
        if (s.startsWith("enable ")) { on = true; name = s.substring(7); }
        else if (s.startsWith("disable ")) { on = false; name = s.substring(8); }
        else if (s.startsWith("aktifkan ")) { on = true; name = s.substring(9); }
        else if (s.startsWith("nonaktifkan ")) { on = false; name = s.substring(12); }
        else return "Unknown command. Type help.";
        String id = MODULES.get(name.trim());
        if (id == null) return "Unknown or unsupported module.";
        if (id.equals("custom_sky")) cfg.customSkyEnabled = on;
        cfg.moduleStates.put(id, on);
        if (cfg.autoSave) NebulaConfig.save();
        return name + (on ? " ON" : " OFF");
    }
}
