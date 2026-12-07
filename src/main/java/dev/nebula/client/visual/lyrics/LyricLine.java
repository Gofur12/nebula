package dev.nebula.client.visual.lyrics;

import java.util.List;

/** One timestamped lyric line. All timestamps use milliseconds from the start of the track. */
public record LyricLine(long timeMs, String text, List<LyricWord> words) {
    public LyricLine(long timeMs, String text) {
        this(timeMs, text, List.of());
    }

    public LyricLine {
        timeMs = Math.max(0L, timeMs);
        text = text == null ? "" : text.strip();
        words = words == null ? List.of() : List.copyOf(words);
    }

    public boolean wordSynchronized() {
        return !words.isEmpty();
    }

    public int activeWordIndex(long positionMs) {
        int low = 0, high = words.size() - 1, result = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (words.get(mid).startMs() <= positionMs) {
                result = mid;
                low = mid + 1;
            } else high = mid - 1;
        }
        return result;
    }
}
