package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Immutable, normalized lyric timeline with logarithmic timestamp lookup. */
public final class LyricsDocument {
    private final List<LyricsLine> lines;
    private final boolean synchronizedLyrics;
    private final String source;
    private final long durationMs;

    public LyricsDocument(List<LyricsLine> lines, boolean synchronizedLyrics, String source, long durationMs) {
        ArrayList<LyricsLine> normalized = new ArrayList<>(lines == null ? List.of() : lines);
        normalized.sort(Comparator.comparingLong(LyricsLine::startMs));
        ArrayList<LyricsLine> indexed = new ArrayList<>(normalized.size());
        for (int i = 0; i < normalized.size(); i++) {
            LyricsLine line = normalized.get(i);
            indexed.add(new LyricsLine(i, line.text(), line.startMs(), line.endMs(), line.words()));
        }
        this.lines = List.copyOf(indexed);
        this.synchronizedLyrics = synchronizedLyrics;
        this.source = source == null ? "" : source;
        this.durationMs = Math.max(0L, durationMs);
    }

    public List<LyricsLine> lines() { return lines; }
    public boolean synchronizedLyrics() { return synchronizedLyrics; }
    public String source() { return source; }
    public long durationMs() { return durationMs; }
    public boolean isEmpty() { return lines.isEmpty(); }

    /** Returns the last line whose start timestamp is <= position, or -1 before the first line. */
    public int indexAt(long positionMs) {
        int low = 0, high = lines.size() - 1, found = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (lines.get(mid).startMs() <= positionMs) {
                found = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return found;
    }

    public LyricsLine lastStartedBefore(long positionMs) {
        int index = indexAt(positionMs);
        return index < 0 ? null : lines.get(index);
    }

    public LyricsLine lineAt(long positionMs) {
        LyricsLine line = lastStartedBefore(positionMs);
        return line == null || positionMs > line.endMs() ? null : line;
    }
}