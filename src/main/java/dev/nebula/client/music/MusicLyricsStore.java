package dev.nebula.client.music;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads user-provided LRC sidecars without blocking the game render thread. */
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
        String artist = safe(track.artist);
        String title = safe(track.title);
        Path[] candidates = {
                folder.resolve(artist + " - " + title + ".lrc"),
                folder.resolve(title + ".lrc")
        };
        for (Path candidate : candidates) {
            try {
                if (Files.isRegularFile(candidate) && Files.size(candidate) <= 1024 * 1024) {
                    String source = Files.readString(candidate, StandardCharsets.UTF_8);
                    current = MusicLyricsParser.parseLrc(key, source);
                    return;
                }
            } catch (Exception ignored) {}
        }
        current = new MusicLyrics(key, MusicLyrics.Status.NOT_FOUND, java.util.List.of());
    }

    private static String safe(String value) {
        if (value == null || value.isBlank()) return "Unknown";
        return value.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }
}
