package dev.nebula.client.visual.lyrics;

/** A word/token timing interval from a rich-synchronized lyric source. */
public record LyricWord(long startMs, long endMs, String text) {
    public LyricWord {
        startMs = Math.max(0L, startMs);
        endMs = Math.max(startMs, endMs);
        text = text == null ? "" : text.strip();
    }
}
