package dev.nebula.client.music.model;

import java.util.Objects;

/**
 * Builds a Nebula Track snapshot from source-owned Lyrics Zymu metadata and clocks.
 *
 * <p>The caller must sample the source clocks on the client thread. The adjusted
 * clock is already offset-aware; this mapper never applies lyric offsets.</p>
 */
public final class LyricsZymuNowPlayingMapper<S> {
    private final Access<S> access;

    public LyricsZymuNowPlayingMapper(Access<S> access) {
        this.access = Objects.requireNonNull(access, "access");
    }

    public Track map(S source, long adjustedPositionMs, long rawPositionMs,
                     boolean playing, long sampledAtNanos) {
        Objects.requireNonNull(source, "source");
        return new Track(
                access.title(source),
                access.artist(source),
                access.album(source),
                access.durationMs(source),
                adjustedPositionMs,
                playing,
                "Lyrics Zymu",
                rawPositionMs,
                access.updatedAt(source),
                sampledAtNanos
        );
    }

    /** Read-only metadata access; playback clocks are sampled and passed separately. */
    public interface Access<S> {
        String title(S source);
        String artist(S source);
        String album(S source);
        long durationMs(S source);
        long updatedAt(S source);
    }
}
