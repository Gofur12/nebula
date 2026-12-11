package dev.nebula.client.music.spotify;

import dev.nebula.client.music.model.Track;

import java.util.Objects;

/**
 * Converts Spotify's current-player response into Nebula's portable track
 * clock snapshot. This is metadata/clock adaptation only; it does not control
 * playback or attach lyrics.
 */
public final class SpotifyNowPlayingMapper {
    private static final String SOURCE_APP = "Spotify";

    private SpotifyNowPlayingMapper() {
    }

    /**
     * Maps a Spotify player response using the supplied monotonic sample time.
     * The explicit timestamp keeps the mapping deterministic in contract tests.
     *
     * @param state Spotify player state
     * @param sampledAtNanos monotonic timestamp at which progressMs was sampled
     * @return a Nebula track snapshot; an empty player state produces an empty,
     *         non-playing Spotify snapshot
     */
    public static Track from(SpotifyModels.PlayerState state, long sampledAtNanos) {
        Objects.requireNonNull(state, "state");
        SpotifyModels.Item item = state.item();
        if (item == null) {
            return new Track("", "", "", 0L, 0L, false, SOURCE_APP,
                    0L, -1L, sampledAtNanos);
        }

        long durationMs = state.durationMs() > 0L
                ? state.durationMs()
                : item.durationMs;
        long progressMs = state.progressMs();
        return new Track(
                item.title,
                item.subtitle,
                state.album(),
                durationMs,
                progressMs,
                state.playing(),
                SOURCE_APP,
                progressMs,
                -1L,
                sampledAtNanos
        );
    }
}
