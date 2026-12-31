package dev.nebula.client.streamruntime;

import dev.nebula.media.NativeAudioPlayer;
import dev.nebula.media.NativeMusicHub;
import java.util.concurrent.CompletableFuture;

/** Native Music Hub catalog boundary for request resolution.
 * Playback remains separate until backend start/failure callbacks are integrated.
 */
public final class StreamMusicCatalog {
    private final String preferredSource;

    public StreamMusicCatalog(String preferredSource) {
        this.preferredSource = preferredSource == null ? "YTMUSIC" : preferredSource;
    }

    public CompletableFuture<NativeAudioPlayer.NativeTrack> resolve(QueueEntry entry) {
        if (entry == null || entry.query().isBlank())
            return CompletableFuture.completedFuture(null);
        return NativeMusicHub.resolveRequestTrackAsync(entry.query(), preferredSource);
    }

    public static String title(NativeAudioPlayer.NativeTrack track) {
        return track == null ? "" : track.title;
    }

    public static long durationMs(NativeAudioPlayer.NativeTrack track) {
        return track == null ? 0L : Math.max(0L, track.durationMs);
    }
}
