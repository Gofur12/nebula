package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Music Hub search boundary for the staged stream request pipeline.
 * Creating this catalog does not start audio or attach the native session.
 */
public final class StreamMusicHubCatalog {
    private StreamMusicHubCatalog() {}

    /** Read the current preferred provider for each request, not only at startup. */
    public static StreamMusicCatalog<NativeAudioPlayer.NativeTrack> create(
            Supplier<String> preferredProvider) {
        Objects.requireNonNull(preferredProvider, "preferredProvider");
        return new StreamMusicCatalog<>(query ->
                NativeMusicHub.resolveRequestTrackAsync(query, preferredProvider.get()));
    }

    public static String title(NativeAudioPlayer.NativeTrack track) {
        return track == null || track.title == null ? "" : track.title;
    }

    public static long durationMs(NativeAudioPlayer.NativeTrack track) {
        return track == null ? 0L : Math.max(0L, track.durationMs);
    }
}
