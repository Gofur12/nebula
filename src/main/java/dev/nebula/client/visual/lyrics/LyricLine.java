package dev.nebula.client.visual.lyrics;

/** One timestamped lyric line. All timestamps use milliseconds from the start of the track. */
public record LyricLine(long timeMs, String text) {
    public LyricLine {
        timeMs = Math.max(0L, timeMs);
        text = text == null ? "" : text.strip();
    }
}
