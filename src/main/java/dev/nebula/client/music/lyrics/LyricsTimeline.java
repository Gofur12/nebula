package dev.nebula.client.music.lyrics;

/**
 * Immutable render-ready view of a lyric document at a media position.
 *
 * Keeps timestamp selection and word-level progress out of render callbacks. The caller supplies
 * the provider's current position; this class performs no I/O and is safe to use on the client
 * thread. Empty/unsynchronized lyric documents are represented explicitly.
 */
public record LyricsTimeline(
        int activeIndex,
        LyricsLine previous,
        LyricsLine active,
        LyricsLine next,
        long positionMs,
        long untilNextLineMs,
        float lineProgress,
        boolean synchronizedLyrics,
        boolean hasLyrics
) {
    public LyricsTimeline {
        positionMs = Math.max(0L, positionMs);
        untilNextLineMs = Math.max(0L, untilNextLineMs);
        lineProgress = clamp(lineProgress, 0f, 1f);
    }

    public static LyricsTimeline at(LyricsDocument document, long positionMs) {
        long position = Math.max(0L, positionMs);
        if (document == null || document.isEmpty()) {
            return new LyricsTimeline(-1, null, null, null, position, 0L,
                    0f, false, false);
        }

        int index = document.indexAt(position);
        if (index < 0) {
            LyricsLine first = document.lines().get(0);
            return new LyricsTimeline(-1, null, null, first,
                    position, first.startMs() - position, 0f,
                    document.synchronizedLyrics(), true);
        }

        LyricsLine active = document.lines().get(index);
        LyricsLine previous = index > 0 ? document.lines().get(index - 1) : null;
        LyricsLine next = index + 1 < document.lines().size()
                ? document.lines().get(index + 1) : null;
        long span = Math.max(1L, active.endMs() - active.startMs());
        float progress = (float) (position - active.startMs()) / (float) span;
        long untilNext = next == null ? 0L : Math.max(0L, next.startMs() - position);
        return new LyricsTimeline(index, previous, active, next, position,
                untilNext, progress, document.synchronizedLyrics(), true);
    }

    /** Word timing progress for renderers that animate syllables/words individually. */
    public float wordProgress(int wordIndex) {
        if (active == null || wordIndex < 0 || wordIndex >= active.words().size()) return 0f;
        LyricsLine.WordTiming word = active.words().get(wordIndex);
        if (positionMs <= word.startMs()) return 0f;
        if (positionMs >= word.endMs()) return 1f;
        long duration = Math.max(1L, word.endMs() - word.startMs());
        return clamp((float) (positionMs - word.startMs()) / duration, 0f, 1f);
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
