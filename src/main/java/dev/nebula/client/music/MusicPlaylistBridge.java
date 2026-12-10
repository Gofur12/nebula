package dev.nebula.client.music;

import dev.nebula.client.music.spotify.SpotifyApiClient;
import dev.nebula.client.music.youtube.YouTubeMusicQueue;
import dev.nebula.client.music.youtube.YouTubeMusicSearch;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Provider-aware bridge between the persistent playlist catalog and provider queues.
 *
 * YouTube entries are restored only into the YouTube queue; Spotify entries are restored
 * as Spotify catalog tracks and remain subject to Spotify's remote playback permissions.
 * This class deliberately does not start playback or claim that a provider is connected.
 */
public final class MusicPlaylistBridge {
    private MusicPlaylistBridge() { }

    /** Persists a snapshot of the current YouTube queue into an existing Nebula playlist. */
    public static CompletableFuture<Integer> saveYouTubeQueue(
            MusicPlaylistStore store, String playlistId, YouTubeMusicQueue queue
    ) {
        if (store == null || queue == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Playlist store and YouTube queue are required."));
        }
        List<YouTubeMusicSearch.Track> tracks = queue.snapshot();
        return store.load().thenCompose(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return CompletableFuture.completedFuture(0);
            CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
            // Remove saved YouTube rows from the end so Spotify rows and their order survive.
            for (int i = playlist.tracks().size() - 1; i >= 0; i--) {
                if ("youtube".equals(playlist.tracks().get(i).provider())) {
                    final int index = i;
                    chain = chain.thenCompose(nothing -> store.removeTrack(playlistId, index)
                            .thenApply(removed -> null));
                }
            }
            ArrayList<CompletableFuture<Boolean>> writes = new ArrayList<>(tracks.size());
            return chain.thenCompose(nothing -> {
                for (YouTubeMusicSearch.Track track : tracks) {
                    if (track == null) continue;
                    writes.add(store.addTrack(playlistId, "youtube", track.videoId(), track.title(),
                            track.artist(), track.album(), track.durationMs(), track.thumbnailUrl()));
                }
                return countSuccessful(writes);
            });
        });
    }

    /** Persists Spotify search or playlist results using their stable Spotify track IDs. */
    public static CompletableFuture<Integer> saveSpotifyTracks(
            MusicPlaylistStore store, String playlistId, List<SpotifyApiClient.Track> tracks
    ) {
        if (store == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Playlist store is required."));
        }
        if (tracks == null || tracks.isEmpty()) return CompletableFuture.completedFuture(0);
        ArrayList<CompletableFuture<Boolean>> writes = new ArrayList<>(tracks.size());
        for (SpotifyApiClient.Track track : tracks) {
            if (track == null) continue;
            writes.add(store.addTrack(playlistId, "spotify", track.id(), track.title(),
                    track.artist(), track.album(), track.durationMs(), track.coverUrl()));
        }
        return countSuccessful(writes);
    }

    /** Replaces the YouTube queue with only YouTube entries from the selected saved playlist. */
    public static CompletableFuture<Integer> restoreYouTubePlaylist(
            MusicPlaylistStore store, String playlistId, YouTubeMusicQueue queue
    ) {
        if (store == null || queue == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Playlist store and YouTube queue are required."));
        }
        return store.load().thenApply(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return 0;
            ArrayList<YouTubeMusicSearch.Track> restored = new ArrayList<>();
            for (MusicPlaylistStore.Track track : playlist.tracks()) {
                if (!"youtube".equals(track.provider())) continue;
                String id = track.trackId();
                if (id == null || id.isBlank()) continue;
                restored.add(new YouTubeMusicSearch.Track(id, track.title(), track.artist(),
                        track.album(), track.durationMs(), track.artworkUrl(),
                        "https://music.youtube.com/watch?v=" + id));
            }
            queue.clear();
            return queue.addAll(restored);
        });
    }

    /**
     * Restores Spotify catalog metadata. A caller must still authenticate and invoke Spotify
     * playback APIs; a restored list is not evidence of an active Spotify session.
     */
    public static CompletableFuture<List<SpotifyApiClient.Track>> restoreSpotifyPlaylist(
            MusicPlaylistStore store, String playlistId
    ) {
        if (store == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Playlist store is required."));
        }
        return store.load().thenApply(ignored -> {
            MusicPlaylistStore.Playlist playlist = find(store.snapshot(), playlistId);
            if (playlist == null) return List.of();
            ArrayList<SpotifyApiClient.Track> restored = new ArrayList<>();
            for (MusicPlaylistStore.Track track : playlist.tracks()) {
                if (!"spotify".equals(track.provider())) continue;
                String id = track.trackId();
                if (id == null || !id.matches("[A-Za-z0-9]{10,64}")) continue;
                restored.add(new SpotifyApiClient.Track(id, "spotify:track:" + id,
                        track.title(), track.artist(), track.album(),
                        track.durationMs(), track.artworkUrl()));
            }
            return List.copyOf(restored);
        });
    }

    private static MusicPlaylistStore.Playlist find(
            List<MusicPlaylistStore.Playlist> playlists, String playlistId
    ) {
        if (playlists == null || playlistId == null) return null;
        for (MusicPlaylistStore.Playlist playlist : playlists) {
            if (playlistId.equals(playlist.id())) return playlist;
        }
        return null;
    }

    private static CompletableFuture<Integer> countSuccessful(List<CompletableFuture<Boolean>> writes) {
        if (writes.isEmpty()) return CompletableFuture.completedFuture(0);
        CompletableFuture<?>[] all = writes.toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(all).thenApply(ignored -> {
            int count = 0;
            for (CompletableFuture<Boolean> write : writes) {
                if (Boolean.TRUE.equals(write.join())) count++;
            }
            return count;
        });
    }
}
