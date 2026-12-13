package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** One timestamped lyric line. Times are milliseconds from the start of the track. */
public record LyricsLine(int index, String text, long startMs, long endMs, List<WordTiming> words) {
    public LyricsLine {
        text = text == null ? "" : text;
        startMs = Math.max(0L, startMs);
        endMs = Math.max(startMs, endMs);
        if (words == null || words.isEmpty()) {
            words = List.of();
        } else {
            ArrayList<WordTiming> normalized = new ArrayList<>(words);
            normalized.removeIf(java.util.Objects::isNull);
            normalized.sort(Comparator.comparingLong(WordTiming::startMs)
                    .thenComparingLong(WordTiming::endMs));
            words = List.copyOf(normalized);
        }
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