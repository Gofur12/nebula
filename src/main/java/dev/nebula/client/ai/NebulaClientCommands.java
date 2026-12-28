package dev.nebula.client.ai;

import dev.nebula.client.config.NebulaConfig;
import java.util.Locale;
import java.util.Map;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import java.util.concurrent.atomic.AtomicLong;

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
        String[] parts = input.trim().split(NebulaVoiceIntents.SPLIT);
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
    private static final AtomicLong MUSIC_REQUEST = new AtomicLong();

    // Local commands are handled before sending a request to the language model.
    private static String music(String q) {
        if (q.matches("^(?:bantuan musik|help music|music help|perintah musik|daftar perintah musik)$")) {
            return "Perintah musik: putar lagu diikuti judul, jeda musik, lanjutkan musik, stop musik, "
                + "lagu berikutnya, lagu sebelumnya, cek musik, volume musik diikuti angka, "
                + "shuffle on atau off, repeat one, repeat all, repeat off, dan cek antrean.";
        }
        NativeAudioPlayer player = NativeAudioPlayer.get();
        MediaManager media = MediaManager.get();
        if (q.matches("^(pause|jeda|pause musik|jeda musik|pause music)$")) {
            if (!media.isPlaying()) return "Musik tidak sedang diputar.";
            MUSIC_REQUEST.incrementAndGet();
            media.playPause(); return "Musik dijeda.";
        }
        if (q.matches("^(resume|lanjutkan musik|lanjut musik|resume music|play music|putar musik)$")) {
            if (player.isActive() && !media.isPlaying()) {
                MUSIC_REQUEST.incrementAndGet();
                media.playPause(); return "Musik dilanjutkan.";
            }
            return "Pilih lagu dulu, ya.";
        }
        if (q.matches("^(stop musik|hentikan musik|berhenti musik|stop music)$")) {
            MUSIC_REQUEST.incrementAndGet();
            if (!player.isActive()) return "Tidak ada musik yang aktif.";
            player.stop(); media.resync(); return "Musik dihentikan.";
        }
        if (q.matches("^(next|next song|next music|lagu berikutnya|lagu selanjutnya|skip lagu|skip musik)$")) {
            MUSIC_REQUEST.incrementAndGet();
            media.next(); return "Meminta lagu berikutnya.";
        }
        if (q.matches("^(previous|previous song|lagu sebelumnya|lagu sebelumnya lagi|prev lagu)$")) {
            MUSIC_REQUEST.incrementAndGet();
            media.previous(); return "Meminta lagu sebelumnya.";
        }
        if (player.isActive() && q.matches("^(?:shuffle|acak)(?: musik| music)?(?: (?:on|off|aktif|nonaktif))?$")) {
            boolean enable = q.endsWith(" on") || q.endsWith(" aktif") ? true
                : q.endsWith(" off") || q.endsWith(" nonaktif") ? false : !player.shuffle();
            if (player.shuffle() != enable) player.toggleShuffle();
            return "Shuffle " + (enable ? "aktif." : "nonaktif.");
        }
        if (player.isActive() && q.matches("^(?:repeat|ulang)(?: musik| music| lagu)?(?: (?:one|all|off|satu|semua|on))?$")) {
            int mode;
            if (q.endsWith(" off")) mode = 0;
            else if (q.endsWith(" one") || q.endsWith(" satu")) mode = 1;
            else if (q.endsWith(" all") || q.endsWith(" semua") || q.endsWith(" on")) mode = 2;
            else mode = player.repeatMode() == 0 ? 2 : player.repeatMode() == 2 ? 1 : 0;
            player.setRepeatMode(mode);
            return mode == 0 ? "Repeat nonaktif." : mode == 1 ? "Ulangi satu lagu." : "Ulangi semua lagu.";
        }
        if (player.isActive() && q.matches("^(?:cek|lihat|daftar|list) (?:antrean|antrian|queue)(?: musik| music| lagu)?$")) {
            var queue = player.queue();
            if (queue.isEmpty()) return "Antrean kosong.";
            StringBuilder list = new StringBuilder("Antrean: ");
            for (int i = 0; i < Math.min(queue.size(), 8); i++) {
                if (i > 0) list.append(", ");
                list.append(queue.get(i).title);
            }
            if (queue.size() > 8) list.append(" dan ").append(queue.size() - 8).append(" lainnya");
            return list.toString();
        }
        if (q.matches("^(?:status musik|status music|music status|cek musik|cek music)$")) {
            if (!player.isActive()) return "Tidak ada musik aktif.";
            var track = player.activeTrack();
            String title = track == null ? "Tidak diketahui" : track.title;
            String repeat = player.repeatMode() == 1 ? "satu" : player.repeatMode() == 2 ? "semua" : "off";
            return title + " | " + (media.isPlaying() ? "diputar" : "dijeda")
                + " | shuffle " + (player.shuffle() ? "on" : "off") + " | repeat " + repeat;
        }
        if (q.matches("^(lagu apa yang diputar|lagu apa sekarang|what song is playing|now playing)$")) {
            var track = player.activeTrack();
            return track == null ? "Tidak ada lagu aktif." : "Lagu: " + track.title + " — " + track.artist + ".";
        }
        var volume = java.util.regex.Pattern.compile("^(?:volume musik|music volume|volum musik)\\s+(\\d{1,3})\\s*%?$").matcher(q);
        if (volume.matches()) {
            int v = Math.min(100, Integer.parseInt(volume.group(1)));
            player.setVolume(v / 100f);
            NebulaVoiceIntents.musicVolume = v;
            return "Volume musik " + v + " persen.";
        }
        var search = java.util.regex.Pattern.compile("^(?:putar lagu|mainkan lagu|play song|play music)\\s+(.+)$").matcher(q);
        if (search.matches()) {
            String query = search.group(1).trim();
            long request = MUSIC_REQUEST.incrementAndGet();
            var channel = NativeMusicHub.Channel.YTMUSIC;
            NativeMusicHub.search(channel, query, () -> {
                if (request != MUSIC_REQUEST.get() || !query.equals(NativeMusicHub.lastQuery(channel))) return;
                var tracks = NativeMusicHub.tracks(channel);
                if (!tracks.isEmpty()) NativeMusicHub.play(tracks.get(0), channel);
            });
            return "Mencari lagu " + query + " di YT Music.";
        }
        return null;
    }

    private static String single(String input) {
        if (input == null) return null;
        String q = NebulaVoiceIntents.normalize(input);
        String extra = NebulaVoiceIntents.handle(q);
        if (extra != null) return extra;
        String musicReply = music(q);
        if (musicReply != null) return musicReply;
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
