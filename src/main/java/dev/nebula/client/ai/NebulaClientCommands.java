package dev.nebula.client.ai;

import dev.nebula.client.config.NebulaConfig;
import java.util.Locale;
import java.util.Map;

/** Local voice commands for existing client settings. No model or voice configuration changes. */
public final class NebulaClientCommands {
    private NebulaClientCommands() {}
    private static final Map<String,String> MODULES = Map.ofEntries(
        Map.entry("cyberspace", "cyberspace"), Map.entry("anime sky", "anime_sky"),
        Map.entry("hud", "hud"), Map.entry("custom sky", "sky"),
        Map.entry("sky", "sky"), Map.entry("liquid glass", "glass"),
        Map.entry("animasi", "animations"), Map.entry("animation", "animations"),
        Map.entry("health hud", "health_hud"), Map.entry("fps display", "fps_display"),
        Map.entry("coordinates", "coordinates"), Map.entry("koordinat", "coordinates"),
        Map.entry("block highlight", "block_highlight"), Map.entry("target hud", "target_hud"),
        Map.entry("inventory skin", "inventory"), Map.entry("menu skin", "menu")
    );
    public static String handle(String input) {
        if (input == null) return null;
        String[] parts = input.trim().split("(?i)\\s*;\\s*|\\s+dan kemudian\\s+|\\s+lalu\\s+");
        if (parts.length > 1 && parts.length <= 5) {
            StringBuilder replies = new StringBuilder();
            for (String part : parts) {
                String result = single(part);
                if (result == null) result = "Perintah tidak dikenal: " + part;
                if (replies.length() > 0) replies.append(" ");
                replies.append(result);
            }
            return replies.toString();
        }
        return single(input);
    }
    private static String single(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        boolean on = q.matches("^(nyalakan|aktifkan|hidupkan|enable|turn on|on)\\s+.*");
        boolean off = q.matches("^(matikan|nonaktifkan|disable|turn off|off)\\s+.*");
        NebulaConfig c = NebulaConfig.get();
        // Only visual settings: never toggle gameplay, audio or AI here.
        if ((on || off) && q.matches("^(nyalakan|aktifkan|hidupkan|enable|turn on|on|matikan|nonaktifkan|disable|turn off|off)\\s+(semua|all)\\s+(modul|module|fitur)\\s+(visual|visuals|renderer)$")) {
            c.customSkyEnabled = on;
            c.cyberspaceEnabled = on;
            c.animeSkyEnabled = on;
            c.hudEnabled = on;
            c.inventorySkinEnabled = on;
            c.menuSkin = on;
            c.liquidGlass = on;
            c.animations = on;
            c.glossyEnabled = on;
            NebulaConfig.save();
            return "Efek visual utama " + (on ? "aktif." : "nonaktif.");
        }
        if (q.matches("^(nyalakan|aktifkan|hidupkan|enable|turn on|on|matikan|nonaktifkan|disable|turn off|off)\\s+(spatial gui|avatar gui)$")) {
            c.spatialGui = on;
            NebulaConfig.save();
            return "Spatial GUI " + (on ? "aktif." : "nonaktif.");
        }
        if (q.matches(".*(skala spatial|spatial scale|ukuran avatar)\\s+[0-9]{2,3}\\s*%?$")) {
            var m = java.util.regex.Pattern.compile("([0-9]{2,3})").matcher(q);
            if (m.find()) {
                c.spatialScale = Math.max(50, Math.min(150, Integer.parseInt(m.group(1))));
                NebulaConfig.save(); return "Skala spatial " + c.spatialScale + " persen.";
            }
        }
        if (on || off) {
            String name = q.replaceFirst("^(nyalakan|aktifkan|hidupkan|enable|turn on|on|matikan|nonaktifkan|disable|turn off|off)\\s+", "").trim();
            String id = MODULES.get(name);
            if (id == null) return null;
            boolean value = on;
            switch (id) {
                case "hud" -> c.hudEnabled = value;
                case "cyberspace" -> c.cyberspaceEnabled = value;
                case "anime_sky" -> c.animeSkyEnabled = value;
                case "sky" -> c.customSkyEnabled = value;
                case "glass" -> c.liquidGlass = value;
                case "animations" -> c.animations = value;
                case "inventory" -> c.inventorySkinEnabled = value;
                case "menu" -> c.menuSkin = value;
                default -> c.moduleStates.put(id, value);
            }
            NebulaConfig.save();
            return name + (value ? " aktif." : " nonaktif.");
        }
        if (q.matches(".*(font|huruf)\\s+(modern|poppins|futuristik|futuristic|oxanium)\\s*$")) {
            String v = q.substring(q.lastIndexOf(' ') + 1);
            c.font = (v.equals("modern") || v.equals("poppins")) ? "nebula_modern" : "nebula_futuristic";
            NebulaConfig.save(); return "Font diganti.";
        }
        if (q.matches(".*(langit|sky)\\s+(jadi\\s+)?(sunset|senja|night|malam|space|galaksi|default|gradient|gradasi)\\s*$")) {
            String v = q.substring(q.lastIndexOf(' ') + 1);
            if (v.equals("default")) {
                c.customSkyEnabled = false;
            } else {
                c.customSkyEnabled = true;
                c.customSkyPreset = switch (v) {
                    case "sunset", "senja" -> "cosmic_sunset";
                    case "night", "malam", "space", "galaksi" -> "milky_way";
                    default -> "cosmic_sunset";
                };
                c.customSkyGradientEnabled = true;
                c.customSkyPngEnabled = false;
            }
            NebulaConfig.save(); return "Custom Sky: " + v + ".";
        }
        if (q.matches(".*(ukuran ui|ui scale|skala ui)\\s+[0-9]{2,3}\\s*%?$")) {
            var m = java.util.regex.Pattern.compile("([0-9]{2,3})").matcher(q);
            if (m.find()) {
                c.uiScale = Math.max(60, Math.min(140, Integer.parseInt(m.group(1))));
                NebulaConfig.save(); return "Skala UI " + c.uiScale + " persen.";
            }
        }
        if (q.matches(".*(transparansi|transparency)\\s+[0-9]{1,3}\\s*%?$")) {
            var m = java.util.regex.Pattern.compile("([0-9]{1,3})").matcher(q);
            if (m.find()) {
                c.transparency = Math.max(0, Math.min(100, Integer.parseInt(m.group(1))));
                NebulaConfig.save(); return "Transparansi " + c.transparency + " persen.";
            }
        }
        if (q.matches(".*(volume|volum)\\s+[0-9]{1,3}\\s*%?$")) {
            var m = java.util.regex.Pattern.compile("(?:volume|volum)\\s+([0-9]{1,3})").matcher(q);
            if (m.find()) {
                c.soundVolume = Math.max(0, Math.min(100, Integer.parseInt(m.group(1))));
                NebulaConfig.save(); return "Volume client " + c.soundVolume + " persen.";
            }
        }
        if (q.matches(".*(preset|mode)\\s+(low|medium|high|rendah|sedang|tinggi)\\s*$")) {
            String v = q.substring(q.lastIndexOf(' ') + 1);
            c.quality = switch (v) { case "low", "rendah" -> 0; case "medium", "sedang" -> 1; default -> 2; };
            c.performancePreset = switch (c.quality) { case 0 -> "Low"; case 1 -> "Medium"; default -> "High"; };
            NebulaConfig.save(); return "Kualitas visual " + c.performancePreset + ".";
        }
        if (q.matches(".*(tema|theme)\\s+(dark|light|gelap|terang|nebula)\\s*$")) {
            String v = q.substring(q.lastIndexOf(' ') + 1);
            c.theme = v.equals("light") || v.equals("terang") ? "light" : "nebula_aurora";
            NebulaConfig.save(); return "Tema diganti.";
        }
        return null;
    }
}
