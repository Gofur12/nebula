package dev.nebula.client.music;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Track-title normalization ported from Lyrics Zymu's media matching pipeline. */
public final class MusicTitleCleaner {
    private static final Pattern BRACKETS = Pattern.compile("\\s*[\\(\\[\\{【][^\\)\\]\\}】]*[\\)\\]\\}】]");
    private static final Pattern NOISE = Pattern.compile("(?i)\\b(official\\s*(music\\s*)?(video|audio|mv|lyric(s)?\\s*video|visuali[sz]er)|music\\s*video|lyrics?\\s*video|lirik(\\s*lagu)?|terjemahan|sub\\s*indo|color\\s*coded|live\\s*(performance|session)?|acoustic(\\s*version)?|karaoke|lyrics?|audio|video\\s*clip|hd|hq|4k|1080p|mv|pv|remaster(ed)?|sped\\s*up|slowed(\\s*\\+?\\s*reverb)?|nightcore|extended|radio\\s*edit)\\b");
    private static final Pattern FEAT = Pattern.compile("(?i)\\s*[\\(\\[]?\\s*\\b(feat\\.?|ft\\.?|featuring|with)\\s+[^\\)\\]\\-]*[\\)\\]]?");

    private MusicTitleCleaner() {}

    public static String[] splitYoutube(String title, String artist) {
        String t = title == null ? "" : title.replaceFirst("^\\(\\d+\\)\\s*", "").trim()
                .replaceAll("(?i)\\s*[-–—|]\\s*youtube(\\s*music)?\\s*$", "").trim();
        String a = artist == null ? "" : artist.replaceAll("(?i)\\s*-\\s*topic$|(?i)vevo$|(?i)\\s*official(\\s*channel)?$", "").trim();
        for (String sep : new String[]{" - ", " – ", " — ", " | "}) {
            int at = t.indexOf(sep);
            if (at > 0 && at + sep.length() < t.length()) {
                String left = t.substring(0, at).trim(), right = t.substring(at + sep.length()).trim();
                return sep.equals(" | ") ? new String[]{a, left} : new String[]{left, right};
            }
        }
        return new String[]{a, t};
    }

    public static String clean(String value) {
        if (value == null) return "";
        String cleaned = BRACKETS.matcher(value).replaceAll(" ");
        cleaned = NOISE.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replaceAll("\\s*\\|\\s*.*$", "")
                .replaceAll("\\s+[-–—]\\s*$", "").replaceAll("\\s{2,}", " ").trim();
        return cleaned.isEmpty() ? value.trim() : cleaned;
    }

    public static String mainArtist(String value) {
        if (value == null) return "";
        String main = value.split("(?i)\\s*(,|&|;|\\bx\\b|\\bfeat\\.?|\\bft\\.?|\\bwith\\b|/)\\s*")[0].trim();
        return main.isEmpty() ? value.trim() : main;
    }

    public static String fold(String value) {
        if (value == null) return "";
        String normalized = value.toLowerCase(Locale.ROOT).replace('ı', 'i').replace("İ", "i");
        return Normalizer.normalize(normalized, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    public static List<String[]> variants(String artist, String title) {
        String a = artist == null ? "" : artist, t = title == null ? "" : title;
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<String[]> result = new ArrayList<>();
        add(result, seen, a, t);
        add(result, seen, a, FEAT.matcher(t).replaceAll(" ").trim());
        add(result, seen, a, clean(t));
        add(result, seen, mainArtist(a), clean(FEAT.matcher(t).replaceAll(" ")));
        if (t.contains(" - ") || t.contains(" – ") || t.contains(" — ") || t.contains(" | ")) {
            String[] split = splitYoutube(t, a);
            add(result, seen, split[0], split[1]);
            add(result, seen, split[0], clean(split[1]));
            add(result, seen, mainArtist(split[0]), clean(FEAT.matcher(split[1]).replaceAll(" ")));
        }
        add(result, seen, fold(mainArtist(a)), fold(clean(FEAT.matcher(t).replaceAll(" "))));
        return result;
    }

    private static void add(List<String[]> out, LinkedHashSet<String> seen, String artist, String title) {
        String a = artist == null ? "" : artist.trim();
        String t = title == null ? "" : title.replaceAll("\\s{2,}", " ").trim();
        if (!t.isEmpty() && seen.add((a + "|" + t).toLowerCase(Locale.ROOT))) out.add(new String[]{a, t});
    }
}
