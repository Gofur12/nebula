package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Immutable, time-ordered lyric document shared by HUD and world renderers. */
public final class LyricsDocument {
    private final List<LyricLine> lines;
    private final String source;
    private final boolean synchronizedLyrics;

    public LyricsDocument(List<LyricLine> lines, String source, boolean synchronizedLyrics) {
        List<LyricLine> copy = new ArrayList<>(lines == null ? List.of() : lines);
        copy.removeIf(line -> line == null || line.text().isBlank());
        copy.sort(Comparator.comparingLong(LyricLine::timeMs));
        this.lines = List.copyOf(copy);
        this.source = source == null ? "" : source;
        this.synchronizedLyrics = synchronizedLyrics;
    }

    public List<LyricLine> lines() {
        return lines;
    }

    public String source() {
        return source;
    }

    public boolean synchronizedLyrics() {
        return synchronizedLyrics;
    }

    /** Returns the index of the current line, or -1 before the first timestamp. */
    public int activeIndex(long positionMs) {
        int low = 0;
        int high = lines.size() - 1;
        int result = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (lines.get(mid).timeMs() <= positionMs) {
                result = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    public LyricLine activeLine(long positionMs) {
        int index = activeIndex(positionMs);
        return index < 0 ? null : lines.get(index);
    }

    public List<LyricLine> window(long positionMs, int before, int after) {
        int active = activeIndex(positionMs);
        if (active < 0) active = 0;
        int start = Math.max(0, active - Math.max(0, before));
        int end = Math.min(lines.size(), active + Math.max(0, after) + 1);
        return lines.subList(start, end);
    }

    public boolean wordSynchronized() {
        return lines.stream().anyMatch(LyricLine::wordSynchronized);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
