package dev.nebula.client.music.lyrics;

/**
 * Frame-independent playback sample for lyric renderers.
 *
 * The caller supplies the current media position; this class performs no clock reads,
 * networking, rendering, or game-thread scheduling. Renderers can use the normalized
 * transition and word progress values for their own visual treatment.
 */
public final class LyricsPlaybackSnapshot {
    private final LyricsLine currentLine;
    private final LyricsLine previousLine;
    private final LyricsLine nextLine;
    private final int currentIndex;
    private final int activeWordIndex;
    private final long positionMs;
    private final float lineProgress;
    private final float transitionProgress;
    private final float wordProgress;

    private LyricsPlaybackSnapshot(
            LyricsLine currentLine,
            LyricsLine previousLine,
            LyricsLine nextLine,
            int currentIndex,
            int activeWordIndex,
            long positionMs,
            float lineProgress,
            float transitionProgress,
            float wordProgress
    ) {
        this.currentLine = currentLine;
        this.previousLine = previousLine;
        this.nextLine = nextLine;
        this.currentIndex = currentIndex;
        this.activeWordIndex = activeWordIndex;
        this.positionMs = positionMs;
        this.lineProgress = lineProgress;
        this.transitionProgress = transitionProgress;
        this.wordProgress = wordProgress;
    }

    /**
     * Samples a document at a media timestamp.
     *
     * @param document timeline to sample
     * @param positionMs current player position in milliseconds
     * @param transitionDurationMs duration used by renderers for line entrance animation
     */
    public static LyricsPlaybackSnapshot sample(
            LyricsDocument document, long positionMs, long transitionDurationMs
    ) {
        long position = Math.max(0L, positionMs);
        if (document == null || document.isEmpty()) {
            return new LyricsPlaybackSnapshot(null, null, null, -1, -1, position, 0f, 0f, 0f);
        }

        int index = document.indexAt(position);
        if (index < 0) {
            return new LyricsPlaybackSnapshot(null, null, document.lines().get(0),
                    -1, -1, position, 0f, 0f, 0f);
        }

        LyricsLine started = document.lines().get(index);
        LyricsLine current = position <= started.endMs() ? started : null;
        LyricsLine previous = index > 0 ? document.lines().get(index - 1) : null;
        LyricsLine next = index + 1 < document.lines().size()
                ? document.lines().get(index + 1) : null;

        float lineProgress = current == null ? 0f : fraction(
                position - current.startMs(), Math.max(1L, current.endMs() - current.startMs()));
        float transitionProgress = current == null ? 0f : fraction(
                position - current.startMs(), Math.max(1L, transitionDurationMs));

        int wordIndex = -1;
        float wordProgress = 0f;
        if (current != null && current.hasWordTiming()) {
            for (int i = 0; i < current.words().size(); i++) {
                LyricsLine.WordTiming word = current.words().get(i);
                if (position < word.startMs()) break;
                wordIndex = i;
                long duration = word.endMs() - word.startMs();
                wordProgress = duration <= 0L ? 1f : fraction(position - word.startMs(), duration);
                if (position <= word.endMs()) break;
            }
        }

        return new LyricsPlaybackSnapshot(current, previous, next, current == null ? -1 : index,
                wordIndex, position, lineProgress, transitionProgress, wordProgress);
    }

    private static float fraction(long elapsed, long duration) {
        if (duration <= 0L) return 1f;
        return Math.max(0f, Math.min(1f, (float) elapsed / (float) duration));
    }

    public LyricsLine currentLine() { return currentLine; }
    public LyricsLine previousLine() { return previousLine; }
    public LyricsLine nextLine() { return nextLine; }
    public int currentIndex() { return currentIndex; }
    public int activeWordIndex() { return activeWordIndex; }
    public long positionMs() { return positionMs; }
    /** Progress through the current line's full timestamp interval, from 0 to 1. */
    public float lineProgress() { return lineProgress; }
    /** Entrance-animation progress, from 0 to 1 over the requested transition duration. */
    public float transitionProgress() { return transitionProgress; }
    /** Progress through the active word timestamp, from 0 to 1. */
    public float wordProgress() { return wordProgress; }
    public boolean hasCurrentLine() { return currentLine != null; }
    public boolean hasWordTiming() { return currentLine != null && currentLine.hasWordTiming(); }
}
