package dev.nebula.client.visual.lyrics;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Persistent synced-lyrics cache, following LyricsZymu's duration-validated cache model. */
public final class LyricsCache {
    private static final Gson GSON = new Gson();
    private static final long MAX_DURATION_DIFF_MS = 3_000L;
    private static final String VERSION = "v1";

    private LyricsCache() {}

    public static LyricsDocument read(LyricsTrack track) {
        if (track == null || track.isEmpty()) return null;
        try {
            Path file = cacheFile(track);
            if (!Files.isRegularFile(file)) return null;
            Entry entry = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Entry.class);
            if (entry == null || entry.lines == null || entry.lines.isEmpty() || !entry.synced) return null;
            if (track.durationMs() > 0L && entry.durationMs > 0L
                    && Math.abs(track.durationMs() - entry.durationMs) > MAX_DURATION_DIFF_MS) return null;
            List<LyricLine> lines = new ArrayList<>();
            for (Line line : entry.lines) {
                if (line != null && line.text != null && !line.text.isBlank() && line.startMs >= 0L) {
                    List<LyricWord> words = new ArrayList<>();
                    if (line.words != null) {
                        for (Word word : line.words) {
                            if (word != null && word.text != null && !word.text.isBlank()) {
                                words.add(new LyricWord(word.startMs, word.endMs, word.text));
                            }
                        }
                    }
                    lines.add(new LyricLine(line.startMs, line.text, words));
                }
            }
            if (lines.isEmpty()) return null;
            return new LyricsDocument(lines, entry.source, true);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void write(LyricsTrack track, LyricsDocument document) {
        if (track == null || track.isEmpty() || document == null
                || document.isEmpty() || !document.synchronizedLyrics()) return;
        try {
            Entry entry = new Entry();
            entry.durationMs = track.durationMs();
            entry.source = document.source();
            entry.synced = true;
            for (LyricLine lyric : document.lines()) {
                Line line = new Line();
                line.startMs = lyric.timeMs();
                line.text = lyric.text();
                if (lyric.wordSynchronized()) {
                    line.words = new ArrayList<>();
                    for (LyricWord lyricWord : lyric.words()) {
                        Word word = new Word();
                        word.startMs = lyricWord.startMs();
                        word.endMs = lyricWord.endMs();
                        word.text = lyricWord.text();
                        line.words.add(word);
                    }
                }
                entry.lines.add(line);
            }
            Path file = cacheFile(track);
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(entry), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {
            // Cache failures must never prevent lyrics lookup or gameplay.
        }
    }

    private static Path cacheFile(LyricsTrack track) throws Exception {
        Path directory = FabricLoader.getInstance().getConfigDir().resolve("nebulaclient").resolve("lyrics-cache");
        byte[] digest = MessageDigest.getInstance("SHA-1")
                .digest((track.identityKey() + "|" + VERSION).getBytes(StandardCharsets.UTF_8));
        return directory.resolve(HexFormat.of().formatHex(digest, 0, 10) + ".json");
    }

    private static final class Entry {
        boolean synced;
        long durationMs;
        String source = "";
        List<Line> lines = new ArrayList<>();
    }

    private static final class Line {
        long startMs;
        String text = "";
        List<Word> words;
    }

    private static final class Word {
        long startMs;
        long endMs;
        String text = "";
    }
}
