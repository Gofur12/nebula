package dev.nebula.client.music;

import dev.nebula.client.music.spotify.SpotifyApiClient;
import dev.nebula.client.music.youtube.YouTubeMusicQueue;
import dev.nebula.client.music.youtube.YouTubeMusicSearch;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Bridges the shared persistent playlist catalog to provider playback queues.
 *
 * This adapter deliberately keeps provider IDs and metadata intact. It does not create a
 * second playlist store and never treats YouTube catalog entries as playable until a player
 * has separately resolved and accepted the track.
 */
public final class MusicPlaylistQueueAdapter {
    private MusicPlaylistQueueAdapter() { }

    /** Restores a stored YouTube playlist into the existing in-memory navigation queue. */
    public static CompletableFuture<Integer> restoreYouTubeQueue(
            MusicPlaylistStore store, String playlistId, YouTubeMusicQueue queue
    ) {
        if (store == null || queue == null) return CompletableFuture.completedFuture(0);
        return store.load().thenApply(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return 0;
            ArrayList<YouTubeMusicSearch.Track> restored = new ArrayList<>();
            for (MusicPlaylistStore.Track track : playlist.tracks()) {
                if (!"youtube".equals(track.provider())) continue;
                String videoId = track.trackId();
                restored.add(new YouTubeMusicSearch.Track(videoId, track.title(), track.artist(),
                        track.album(), track.durationMs(), track.artworkUrl(),
                        "https://music.youtube.com/watch?v=" + videoId));
            }
            queue.clear();
            return queue.addAll(restored);
        });
    }

    /** Replaces the stored YouTube playlist with a snapshot of the current queue. */
    public static CompletableFuture<Boolean> saveYouTubeQueue(
            MusicPlaylistStore store, String playlistId, YouTubeMusicQueue queue
    ) {
        if (store == null || queue == null) return CompletableFuture.completedFuture(false);
        List<YouTubeMusicSearch.Track> tracks = queue.snapshot();
        return store.load().thenCompose(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return CompletableFuture.completedFuture(false);
            CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
            for (int i = playlist.tracks().size() - 1; i >= 0; i--) {
                if ("youtube".equals(playlist.tracks().get(i).provider())) {
                    final int index = i;
                    chain = chain.thenCompose(nothing -> store.removeTrack(playlistId, index)
                            .thenApply(removed -> null));
                }
            }
            for (YouTubeMusicSearch.Track track : tracks) {
                chain = chain.thenCompose(nothing -> store.addTrack(playlistId, "youtube",
                        track.videoId(), track.title(), track.artist(), track.album(),
                        track.durationMs(), track.thumbnailUrl()).thenApply(added -> null));
            }
            return chain.thenApply(nothing -> true);
        });
    }

    /** Imports one fetched Spotify playlist page into the same provider-aware store. */
    public static CompletableFuture<Integer> importSpotifyTracks(
            MusicPlaylistStore store, String playlistId, List<SpotifyApiClient.Track> tracks
    ) {
        if (store == null || tracks == null || tracks.isEmpty()) return CompletableFuture.completedFuture(0);
        return store.load().thenCompose(ignored -> {
            if (find(store.snapshot(), playlistId) == null) return CompletableFuture.completedFuture(0);
            CompletableFuture<Integer> chain = CompletableFuture.completedFuture(0);
            for (SpotifyApiClient.Track track : tracks) {
                if (track == null || track.id() == null || track.id().isBlank()) continue;
                chain = chain.thenCompose(count -> store.addTrack(playlistId, "spotify",
                        track.id(), track.title(), track.artist(), track.album(),
                        track.durationMs(), track.coverUrl()).thenApply(added -> count + (added ? 1 : 0)));
            }
            return chain;
        });
    }

    /**
     * Sends saved Spotify entries to the authenticated Spotify playback queue in order.
     * Spotify itself remains the playback owner; API errors (including Premium/device/403
     * restrictions) stop the operation and are returned to the caller.
     */
    public static CompletableFuture<SpotifyQueueResult> enqueueSpotifyPlaylist(
            MusicPlaylistStore store, String playlistId, SpotifyApiClient spotify, String deviceId
    ) {
        if (store == null || spotify == null) {
            return CompletableFuture.completedFuture(new SpotifyQueueResult(0, "Spotify queue is unavailable."));
        }
        return store.load().thenCompose(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return CompletableFuture.completedFuture(
                    new SpotifyQueueResult(0, "Playlist was not found."));
            List<MusicPlaylistStore.Track> tracks = playlist.tracks().stream()
                    .filter(track -> "spotify".equals(track.provider())).toList();
            CompletableFuture<SpotifyQueueResult> chain =
                    CompletableFuture.completedFuture(new SpotifyQueueResult(0, ""));
            for (MusicPlaylistStore.Track track : tracks) {
                chain = chain.thenCompose(result -> {
                    if (!result.error().isEmpty()) return CompletableFuture.completedFuture(result);
                    String uri = "spotify:track:" + track.trackId();
                    return spotify.addToQueue(uri, deviceId).thenApply(apiResult -> {
                        if (!apiResult.success()) return new SpotifyQueueResult(
                                result.enqueued(), apiResult.error());
                        return new SpotifyQueueResult(result.enqueued() + 1, "");
                    });
                });
            }
            return chain;
        });
    }

    private static MusicPlaylistStore.Playlist find(
            List<MusicPlaylistStore.Playlist> playlists, String id
    ) {
        if (id == null) return null;
        for (MusicPlaylistStore.Playlist playlist : playlists) {
            if (id.equals(playlist.id())) return playlist;
        }
        return null;
    }

    public record SpotifyQueueResult(int enqueued, String error) {
        public boolean success() { return error == null || error.isBlank(); }
    }
}
