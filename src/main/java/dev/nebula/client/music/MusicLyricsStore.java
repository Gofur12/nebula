package dev.nebula.client.music;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/** Loads local LRC sidecars using Lyrics Zymu-compatible title normalization. */
public final class MusicLyricsStore {
    private static volatile MusicLyrics current = new MusicLyrics("", MusicLyrics.Status.NONE, java.util.List.of());
    private static volatile String loadedKey = "";
    private MusicLyricsStore() {}
    public static MusicLyrics current() { return current; }

    public static synchronized void refresh(MusicTrack track) {
        if (track == null || track.isEmpty()) {
            loadedKey = "";
            current = new MusicLyrics("", MusicLyrics.Status.NONE, java.util.List.of());
            return;
        }
        String key = track.key();
        if (key.equals(loadedKey)) return;
        loadedKey = key;
        Path folder = FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("lyrics");
        Set<String> names = new LinkedHashSet<>();
        addName(names, track.artist + " - " + track.title);
        addName(names, track.title);
        String cleaned = MusicTitleCleaner.clean(track.title);
        addName(names, track.artist + " - " + cleaned);
        addName(names, cleaned);
        String[] split = MusicTitleCleaner.splitYoutube(track.title, track.artist);
        addName(names, split[0] + " - " + split[1]);
        for (String name : names) {
            Path candidate = folder.resolve(safe(name) + ".lrc");
            try {
                if (Files.isRegularFile(candidate) && Files.size(candidate) <= 1024 * 1024) {
                    current = MusicLyricsParser.parseLrc(key, Files.readString(candidate, StandardCharsets.UTF_8));
                    return;
                }
            } catch (Exception ignored) {}
        }
        current = new MusicLyrics(key, MusicLyrics.Status.NOT_FOUND, java.util.List.of());
    }

    private static void addName(Set<String> names, String value) {
        if (value != null && !value.isBlank()) names.add(value.trim());
    }
    private static String safe(String value) {
        return value == null ? "Unknown" : value.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }
}
