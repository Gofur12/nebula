package dev.nebula.client.music.model;

import java.util.Collections;
import java.util.List;

/**
 * Immutable snapshot of the current media and synchronized lyric state.
 *
 * <p>Portable model migrated from Lyrics-nebula. This class deliberately has
 * no Minecraft, Fabric, UI, network, or audio-device dependencies.</p>
 */
public final class NowPlaying {
    public final String trackId;
    public final String title;
    public final String artist;
    public final String album;
    public final String sourceApp;
    public final long durationMs;
    public final boolean playing;
    public final long progressMs;
    public final long fetchedAt;
    public final List<Line> lines;
    public final LyricsState lyricsState;

    public static final NowPlaying EMPTY = new NowPlaying(
            null, "", "", 0L, false, 0L, 0L,
            Collections.emptyList(), LyricsState.NONE
    );

    public NowPlaying(
            String trackId,
            String title,
            String artist,
            long durationMs,
            boolean playing,
            long progressMs,
            long fetchedAt,
            List<Line> lines,
            LyricsState lyricsState
    ) {
        this(trackId, title, artist, "", "", durationMs, playing, progressMs, fetchedAt, lines, lyricsState);
    }

    public NowPlaying(
            String trackId,
            String title,
            String artist,
            String album,
            String sourceApp,
            long durationMs,
            boolean playing,
            long progressMs,
            long fetchedAt,
            List<Line> lines,
            LyricsState lyricsState
    ) {
        this.trackId = trackId;
        this.title = title == null ? "" : title;
        this.artist = artist == null ? "" : artist;
        this.album = album == null ? "" : album;
        this.sourceApp = sourceApp == null ? "" : sourceApp;
        this.durationMs = durationMs;
        this.playing = playing;
        this.progressMs = progressMs;
        this.fetchedAt = fetchedAt;
        this.lines = lines == null || lines.isEmpty() ? Collections.emptyList() : List.copyOf(lines);
        this.lyricsState = lyricsState;
    }

    public boolean hasTrack() {
        return this.trackId != null;
    }

    public NowPlaying withLyrics(List<Line> newLines, LyricsState newState) {
        return new NowPlaying(
                this.trackId, this.title, this.artist, this.album, this.sourceApp, this.durationMs,
                this.playing, this.progressMs, this.fetchedAt, newLines, newState
        );
    }

    public long progressNow(int offsetMs) {
        long progress = this.progressMs
                + (this.playing ? System.currentTimeMillis() - this.fetchedAt : 0L)
                + offsetMs;
        if (this.durationMs > 0L) {
            progress = Math.min(progress, this.durationMs);
        }
        return Math.max(0L, progress);
    }

    public int lineIndex(long progress) {
        if (this.lines.isEmpty() || progress < this.lines.get(0).timeMs()) {
            return -1;
        }

        int low = 0;
        int high = this.lines.size() - 1;
        int found = -1;
        while (low <= high) {
            int middle = (low + high) >>> 1;
            if (this.lines.get(middle).timeMs() <= progress) {
                found = middle;
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return found;
    }

    public long lineEnd(int index) {
        if (index < 0 || index >= this.lines.size()) {
            return 0L;
        }
        Line line = this.lines.get(index);
        if (line.endMs() > line.timeMs()) {
            return line.endMs();
        }
        long start = line.timeMs();
        long next = index + 1 < this.lines.size()
                ? this.lines.get(index + 1).timeMs()
                : start + 5_000L;
        return Math.min(next, start + 7_000L);
    }

    static int syllables(String word) {
        int count = 0;
        boolean previousVowel = false;
        for (int i = 0; i < word.length(); i++) {
            boolean vowel = "aeiouyäöüAEIOUYÄÖÜ".indexOf(word.charAt(i)) >= 0;
            if (vowel && !previousVowel) {
                count++;
            }
            previousVowel = vowel;
        }
        return Math.max(1, count);
    }

    public float wordPosition(int line, long progress) {
        LyricTiming timing = LyricTiming.of(this.lines);
        return timing == null ? -1.0F : timing.wordPosition(line, progress, this.lineEnd(line));
    }

    public float beatPulse(long progress) {
        LyricTiming timing = LyricTiming.of(this.lines);
        return timing != null && this.playing ? timing.beatPulse(progress) : 0.0F;
    }

    /**
     * Immutable lyric-line snapshot. Array inputs and outputs are copied so
     * source-owned timing buffers cannot mutate an already published snapshot.
     */
    public record Line(long timeMs, long endMs, String text, String[] words, long[] wordTimes, long[] wordEnds) {
        public Line {
            text = text == null ? "" : text;
            words = words == null ? new String[0] : words.clone();
            for (int i = 0; i < words.length; i++) {
                words[i] = words[i] == null ? "" : words[i];
            }
            wordTimes = wordTimes == null ? null : wordTimes.clone();
            wordEnds = wordEnds == null ? null : wordEnds.clone();
        }

        public Line(long timeMs, String text, String[] words) {
            this(timeMs, -1L, text, words, null, null);
        }

        public Line(long timeMs, String text, String[] words, long[] wordTimes) {
            this(timeMs, -1L, text, words, wordTimes, null);
        }

        @Override
        public String[] words() {
            return this.words.clone();
        }

        public Line(long timeMs, long endMs, String text, String[] words, long[] wordTimes) {
            this(timeMs, endMs, text, words, wordTimes, null);
        }

        @Override
        public long[] wordTimes() {
            return this.wordTimes == null ? null : this.wordTimes.clone();
        }

        @Override
        public long[] wordEnds() {
            return this.wordEnds == null ? null : this.wordEnds.clone();
        }
    }

    public enum LyricsState {
        NONE,
        LOADING,
        SYNCED,
        NOT_FOUND,
        ERROR
    }
}
