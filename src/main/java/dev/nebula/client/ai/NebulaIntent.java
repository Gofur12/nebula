package dev.nebula.client.ai;

import java.util.Locale;
import java.util.regex.Pattern;

/** Perintah musik yang jelas dikerjakan langsung, tanpa menunggu model (dan tetap jalan tanpa API). */
final class NebulaIntent {
    private NebulaIntent() {}

    /** action "play" memakai query; "volume" memakai value. */
    record Music(String action, String query, int value) {}

    private static final Pattern FILLER_START = Pattern.compile(
        "^(?:(?:hey|hei|hai|halo|oke|ok|nebula|tolong|coba|bisa|bisakah|boleh|please|dong|aku|gua|gue|gw|saya|mau|pengen|pengin|ingin|minta|kamu|lu|lo)\\b[\\s,]*)+");
    private static final Pattern FILLER_END = Pattern.compile(
        "(?:[\\s,]+(?:dong|donk|deh|nih|lah|ya|yah|please|plis|sih|bro|nebula|sekarang))+$");
    private static final Pattern PLAY = Pattern.compile(
        "^(?:puter(?:in|kan)?|putar(?:in|kan)?|setel(?:in|kan)?|nyetel|mainkan|mainin|play|dengerin|denger|dengar|nyanyiin|nyanyikan)\\b\\s*(.*)$");
    private static final Pattern PREFIX = Pattern.compile(
        "^(?:(?:aku|gua|gue|saya|kan)\\s+)?(?:(?:sebuah|satu)\\s+)?(?:(?:lagu|musik|music|song)(?:nya)?\\b\\s*)?(?:(?:yang\\s+)?(?:judulnya|berjudul)\\s+)?");
    private static final Pattern VOLUME = Pattern.compile(
        "^(?:volume|volum|suara)\\s*(?:musik|lagu|music)?\\s*(?:jadi|ke)?\\s*(\\d{1,3})\\s*(?:%|persen)?$");

    static String clean(String input) {
        String q = input.toLowerCase(Locale.ROOT).replaceAll("[.!?\"]+", " ").replaceAll("\\s+", " ").trim();
        q = FILLER_START.matcher(q).replaceFirst("");
        return FILLER_END.matcher(q).replaceFirst("").trim();
    }

    /** Null kalau kalimatnya bukan perintah musik yang pasti. */
    static Music parse(String input) {
        String q = clean(input);
        if (q.matches("(?:pause|jeda)(?: (?:musik|lagu|music)(?:nya)?)?")) return new Music("pause", "", 0);
        if (q.matches("(?:resume|lanjut|lanjutkan|lanjutin)(?: (?:musik|lagu|music)(?:nya)?)?")) return new Music("resume", "", 0);
        if (q.matches("(?:stop|berhenti|hentikan|matikan|matiin) (?:musik|lagu|music)(?:nya)?")) return new Music("stop", "", 0);
        if (q.matches("(?:next|skip)(?: (?:musik|lagu|song))?|(?:ganti )?(?:lagu )?(?:berikutnya|selanjutnya)|ganti lagu")) return new Music("next", "", 0);
        if (q.matches("(?:previous|prev)(?: (?:lagu|song))?|(?:lagu )?sebelumnya")) return new Music("previous", "", 0);
        if (q.matches("(?:acak|shuffle)(?: (?:lagu|musik))?")) return new Music("shuffle", "", 0);
        if (q.matches("(?:ulang|repeat)(?: (?:lagu|musik))?")) return new Music("repeat", "", 0);
        if (q.matches("lagu apa(?: (?:ini|yang diputar|sekarang))?|now playing")) return new Music("now_playing", "", 0);
        if (q.matches("(?:besarin|gedein|kencengin|naikkan|naikin|keraskan) (?:volume|suara)(?: (?:musik|lagu))?")) return new Music("volume_up", "", 0);
        if (q.matches("(?:kecilin|pelanin|turunkan|turunin|kecilkan) (?:volume|suara)(?: (?:musik|lagu))?")) return new Music("volume_down", "", 0);
        var volume = VOLUME.matcher(q);
        if (volume.matches()) return new Music("volume", "", Integer.parseInt(volume.group(1)));
        var play = PLAY.matcher(q);
        if (!play.matches()) return null;
        // "puterin dong lagu X": partikel setelah kata kerja bukan bagian dari judul.
        String rest = play.group(1).trim().replaceFirst("^(?:(?:dong|donk|deh)\\b[\\s,]*)+", "");
        String query = PREFIX.matcher(rest).replaceFirst("").trim();
        // Permintaan samar ("yang enak", "buat mining") diserahkan ke model supaya dipilihkan.
        if (query.matches("(?:yang|buat|untuk|apa|terserah|bebas)\\b.*")) return null;
        if (query.matches("(?:dong|aja)?")) return new Music("resume", "", 0);
        return new Music("play", query.replaceFirst("\\s+aja$", ""), 0);
    }
}
