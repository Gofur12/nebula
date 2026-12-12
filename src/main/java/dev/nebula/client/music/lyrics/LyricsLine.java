package dev.nebula.client.music.lyrics;

import java.util.List;

/** One timestamped lyric line. Times are milliseconds from the start of the track. */
public record LyricsLine(int index, String text, long startMs, long endMs, List<WordTiming> words) {
    public LyricsLine {
        text = text == null ? "" : text;
        startMs = Math.max(0L, startMs);
        endMs = Math.max(startMs, endMs);
        words = words == null ? List.of() : List.copyOf(words);
    }

    public record WordTiming(String text, long startMs, long endMs) {
        public WordTiming {
            text = text == null ? "" : text;
            startMs = Math.max(0L, startMs);
            endMs = Math.max(startMs, endMs);
        }
    }

    public boolean hasWordTiming() {
        return !words.isEmpty();
    }
}