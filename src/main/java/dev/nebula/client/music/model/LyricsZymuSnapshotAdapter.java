package dev.nebula.client.music.model;

import java.util.List;
import java.util.Objects;

/**
 * Copies Lyrics Zymu's current playback and timed lyric objects into Nebula's
 * immutable UI snapshot. The caller samples MediaManager.position(),
 * positionRaw(), and isPlaying() on the client thread before calling this.
 *
 * <p>This adapter owns no playback, polling thread, or source object lifecycle.</p>
 */
public final class LyricsZymuSnapshotAdapter<T, L, W> {
    private final Access<T, L, W> access;

    public LyricsZymuSnapshotAdapter(Access<T, L, W> access) {
        this.access = Objects.requireNonNull(access, "access");
    }

    public NowPlaying copy(T track, Iterable<? extends L> lyricLines,
                           long adjustedPositionMs, long sampledAtMs,
                           boolean playing, NowPlaying.LyricsState lyricsState) {
        if (track == null) {
            return NowPlaying.EMPTY;
        }

        List<NowPlaying.Line> lines = lyricLines == null
                ? List.of()
                : LyricsSnapshotMapper.copyOf(
                        lyricLines,
                        access::lineStartMs,
                        access::lineEndMs,
                        access::lineText,
                        access::words,
                        access::wordStartMs,
                        access::wordEndMs,
                        access::wordText
                );

        long duration = Math.max(0L, access.durationMs(track));
        long progress = Math.max(0L, adjustedPositionMs);
        if (duration > 0L) {
            progress = Math.min(progress, duration);
        }

        return new NowPlaying(
                access.trackId(track),
                access.title(track),
                access.artist(track),
                access.album(track),
                access.sourceApp(track),
                duration,
                playing,
                progress,
                Math.max(0L, sampledAtMs),
                lines,
                lyricsState == null ? NowPlaying.LyricsState.NONE : lyricsState
        );
    }

    /** Read-only accessors for source-owned track, line and word objects. */
    public interface Access<T, L, W> {
        String trackId(T track);
        String title(T track);
        String artist(T track);
        /** Optional metadata; defaults preserve compatibility with older source adapters. */
        default String album(T track) { return ""; }
        /** Optional provider/application label such as Spotify or YT Music. */
        default String sourceApp(T track) { return ""; }
        long durationMs(T track);
        long lineStartMs(L line);
        /** Exact source line end; negative values use Nebula's fallback timing. */
        default long lineEndMs(L line) { return -1L; }
        String lineText(L line);
        Iterable<? extends W> words(L line);
        long wordStartMs(W word);
        /** Exact source word end; negative values leave the end unspecified. */
        default long wordEndMs(W word) { return -1L; }
        String wordText(W word);
    }
}
