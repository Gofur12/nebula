package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable synchronized lyric document with optional word-level timestamps. */
public final class MusicLyrics {
    public enum Status { NONE, LOADING, SYNCED, PLAIN, NOT_FOUND, ERROR }
    public final String trackKey;
    public final Status status;
    public final List<Line> lines;

    public MusicLyrics(String trackKey, Status status, List<Line> lines) {
        this.trackKey = trackKey == null ? "" : trackKey;
        this.status = status == null ? Status.NONE : status;
        ArrayList<Line> copy = new ArrayList<>();
        if (lines != null) for (Line line : lines) if (line != null) copy.add(line);
        copy.sort((a, b) -> Long.compare(a.timeMs, b.timeMs));
        this.lines = Collections.unmodifiableList(copy);
    }

    public int activeLine(long positionMs) {
        int low = 0, high = lines.size() - 1, found = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (lines.get(mid).timeMs <= positionMs) { found = mid; low = mid + 1; }
            else high = mid - 1;
        }
        return found;
    }

    /** Fractional word index for karaoke highlighting; -1 means no word timing. */
    public float wordPosition(int lineIndex, long positionMs) {
        if (lineIndex < 0 || lineIndex >= lines.size()) return -1f;
        Line line = lines.get(lineIndex);
        if (line.wordTimes.length == 0) return -1f;
        int low = 0, high = line.wordTimes.length - 1, found = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (line.wordTimes[mid] <= positionMs) { found = mid; low = mid + 1; }
            else high = mid - 1;
        }
        if (found < 0) return 0f;
        if (found == line.wordTimes.length - 1) return found + Math.min(0.999f,
                Math.max(0L, positionMs - line.wordTimes[found]) / 700f);
        long span = Math.max(1L, line.wordTimes[found + 1] - line.wordTimes[found]);
        return found + (float)Math.max(0L, positionMs - line.wordTimes[found]) / span;
    }

    public static final class Line {
        public final long timeMs;
        public final String text;
        public final String[] words;
        public final long[] wordTimes;
        public Line(long timeMs, String text) { this(timeMs, text, null, null); }
        public Line(long timeMs, String text, String[] words, long[] wordTimes) {
            this.timeMs = Math.max(0L, timeMs);
            this.text = text == null ? "" : text;
            this.words = words == null ? new String[0] : words.clone();
            this.wordTimes = wordTimes == null ? new long[0] : wordTimes.clone();
        }
    }
}
