package dev.nebula.client.music;

/**
 * Adapter contract for external playback sources (Android bridge, desktop media,
 * Spotify Web API, or other providers). Implementations are owned by Nebula.
 */
public interface MusicPlaybackProvider extends AutoCloseable {
    String id();
    String displayName();
    boolean isAvailable();
    MusicTrack poll();

    default void playPause() {}
    default void next() {}
    default void previous() {}
    default void seek(long positionMs) {}

    @Override
    default void close() {}
}
