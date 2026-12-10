package dev.nebula.client.music;

import dev.nebula.client.music.art.MusicTextureCache;
import dev.nebula.client.music.lyrics.LyricsDocument;
import dev.nebula.client.music.lyrics.LyricsPlaybackSnapshot;
import dev.nebula.client.music.lyrics.LyricsTimeline;
import dev.nebula.client.music.lyrics.LyricsService;
import dev.nebula.client.music.lyrics.LyricsStyleSettings;
import dev.nebula.client.music.spotify.SpotifyApiClient;
import dev.nebula.client.music.spotify.SpotifyOAuthSession;
import dev.nebula.client.music.youtube.YouTubeMusicQueue;
import dev.nebula.client.music.youtube.YouTubeMusicSearch;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Single native backend facade for Nebula's Music Hub.
 *
 * Owns one instance of each provider/service and publishes immutable snapshots for the UI.
 * All network and playlist I/O remains in the underlying asynchronous services; callers should
 * render snapshots on the client thread. YouTube PCM is delivered through Minecraft's own
 * streamed-audio path; no separate OpenAL context or native audio device is created.
 */
public final class MusicHubController implements AutoCloseable {
    private static final MusicHubController INSTANCE = new MusicHubController();

    private final YouTubeMusicSearch youtubeSearch = new YouTubeMusicSearch();
    private final dev.nebula.client.music.youtube.YouTubePcmPipeline youtubePcmPipeline =
            new dev.nebula.client.music.youtube.YouTubePcmPipeline();
    private final YouTubeMusicQueue youtubeQueue = new YouTubeMusicQueue();
    private final SpotifyOAuthSession spotifySession = new SpotifyOAuthSession();
    private final SpotifyApiClient spotify = new SpotifyApiClient(spotifySession);
    private final MusicPlaylistStore playlists = new MusicPlaylistStore();
    private final LyricsService lyrics = new LyricsService();
    private final MusicPlaybackClock playbackClock = new MusicPlaybackClock();
    private final AtomicLong youtubeSearchGeneration = new AtomicLong();
    private final AtomicLong spotifySearchGeneration = new AtomicLong();
    private final AtomicLong lyricsRequestGeneration = new AtomicLong();
    private final AtomicLong spotifyPlaybackGeneration = new AtomicLong();
    private final AtomicLong youtubePlaybackGeneration = new AtomicLong();
    private final java.util.concurrent.atomic.AtomicBoolean spotifyPlaybackRequestInFlight =
            new java.util.concurrent.atomic.AtomicBoolean();
    /** Coalesces refreshes requested while an older provider poll is still completing. */
    private final java.util.concurrent.atomic.AtomicBoolean spotifyPlaybackRefreshQueued =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final long SPOTIFY_POLL_INTERVAL_NANOS = java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
    private static final long SPOTIFY_RETRY_INTERVAL_NANOS = java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
    private volatile long nextSpotifyPollNanos;
    private volatile String lyricsTrackKey = "";
    private volatile boolean youtubePlaybackRequested;

    private volatile Snapshot snapshot = Snapshot.empty();
    private volatile LyricsStyleSettings lyricsStyle = LyricsStyleSettings.defaults();
    private volatile boolean closed;

    private MusicHubController() {
        playlists.load().thenAccept(items -> publish(old -> old.withPlaylists(items,
                playlists.selectedId())));
        publish(old -> old.withSpotifyConnection(spotifySession.connected(),
                spotifySession.status(), spotifySession.lastError()));
    }

    public static MusicHubController get() {
        return INSTANCE;
    }

    public Snapshot snapshot() {
        return snapshot;
    }

    public YouTubeMusicQueue youtubeQueue() {
        return youtubeQueue;
    }

    /** Removes a queued YouTube entry and publishes the updated queue snapshot. */
    public boolean removeYouTubeQueueEntry(int index) {
        boolean removed = youtubeQueue.remove(index);
        if (removed) {
            publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(),
                    youtubeQueue.currentIndex()));
        }
        return removed;
    }

    /**
     * Returns a row-bound, non-blocking artwork handle for a YouTube result.
     * Keep the handle with the track model; never associate textures by row index.
     */
    public dev.nebula.client.music.art.MusicArtworkRef youtubeArtwork(YouTubeMusicSearch.Track track) {
        if (track == null) return dev.nebula.client.music.art.MusicArtworkRef.empty("youtube:empty");
        String key = dev.nebula.client.music.art.MusicArtworkRef.key(
                "youtube", track.videoId(), track.title() + "|" + track.artist());
        String url = track.thumbnailUrl();
        if (url == null || url.isBlank()) return dev.nebula.client.music.art.MusicArtworkRef.empty(key);
        var texture = MusicTextureCache.request(url);
        return new dev.nebula.client.music.art.MusicArtworkRef(
                key, url, texture, MusicTextureCache.isLoaded(url));
    }

    /** Returns the matching asynchronous cover-art handle for a Spotify track. */
    public dev.nebula.client.music.art.MusicArtworkRef spotifyArtwork(SpotifyApiClient.Track track) {
        if (track == null) return dev.nebula.client.music.art.MusicArtworkRef.empty("spotify:empty");
        String key = dev.nebula.client.music.art.MusicArtworkRef.key(
                "spotify", track.id(), track.title() + "|" + track.artist());
        String url = track.coverUrl();
        if (url == null || url.isBlank()) return dev.nebula.client.music.art.MusicArtworkRef.empty(key);
        var texture = MusicTextureCache.request(url);
        return new dev.nebula.client.music.art.MusicArtworkRef(
                key, url, texture, MusicTextureCache.isLoaded(url));
    }

    /** Returns a stable artwork handle for a Spotify playlist tile or list row. */
    public dev.nebula.client.music.art.MusicArtworkRef spotifyPlaylistArtwork(
            SpotifyApiClient.Playlist playlist) {
        if (playlist == null) return dev.nebula.client.music.art.MusicArtworkRef.empty("spotify:playlist:empty");
        String key = dev.nebula.client.music.art.MusicArtworkRef.key(
                "spotify-playlist", playlist.id(), playlist.name() + "|" + playlist.owner());
        String url = playlist.coverUrl();
        if (url == null || url.isBlank()) {
            return dev.nebula.client.music.art.MusicArtworkRef.empty(key);
        }
        var texture = MusicTextureCache.request(url);
        return new dev.nebula.client.music.art.MusicArtworkRef(
                key, url, texture, MusicTextureCache.isLoaded(url));
    }

    /**
     * Refreshes an existing row-bound handle after its asynchronous download may have completed.
     * The item identity is preserved, so sorting or scrolling cannot bind another row's cover.
     */
    public dev.nebula.client.music.art.MusicArtworkRef refreshArtwork(
            dev.nebula.client.music.art.MusicArtworkRef artwork) {
        return artwork == null
                ? dev.nebula.client.music.art.MusicArtworkRef.empty("music:artwork:empty")
                : artwork.refresh();
    }

    /** Shared monotonic playback timeline; YouTube queue selection alone never starts it. */
    public MusicPlaybackClock playbackClock() {
        return playbackClock;
    }

    /** Builds a renderer-ready lyric frame from the shared provider playback clock. */
    public LyricsPlaybackSnapshot lyricsPlaybackSnapshot(long transitionDurationMs) {
        MusicPlaybackClock.Snapshot playback = playbackClock.snapshot();
        return LyricsPlaybackSnapshot.sample(snapshot.lyrics(), playback.positionMs(),
                transitionDurationMs);
    }

    /** Builds the active/previous/next lyric timeline using the same shared playback sample. */
    public LyricsTimeline lyricsTimeline() {
        MusicPlaybackClock.Snapshot playback = playbackClock.snapshot();
        return LyricsTimeline.at(snapshot.lyrics(), playback.positionMs());
    }

    public LyricsStyleSettings lyricsStyle() {
        return lyricsStyle;
    }

    public void setLyricsStyle(LyricsStyleSettings settings) {
        if (settings != null) lyricsStyle = settings;
    }

    /** Runs YouTube Music search asynchronously and discards stale responses. */
    public CompletableFuture<YouTubeMusicSearch.SearchResult> searchYouTube(String query) {
        if (closed) return CompletableFuture.completedFuture(
                new YouTubeMusicSearch.SearchResult(List.of(), "", "Music Hub is closed."));
        long generation = youtubeSearchGeneration.incrementAndGet();
        publish(old -> old.withYouTubeSearch(query, true, ""));
        return youtubeSearch.search(query).handle((result, failure) -> {
            YouTubeMusicSearch.SearchResult resolved = failure == null ? result
                    : new YouTubeMusicSearch.SearchResult(List.of(), "", safeMessage(failure));
            if (!closed && youtubeSearchGeneration.get() == generation) {
                publish(old -> old.withYouTubeResults(resolved.tracks(), resolved.continuationToken(),
                        false, resolved.error()));
                if (failure == null) {
                    requestArtwork(resolved.tracks().stream()
                            .map(YouTubeMusicSearch.Track::thumbnailUrl).toList());
                }
            }
            return resolved;
        });
    }

    /** Appends one continuation page without replacing already visible results. */
    public CompletableFuture<YouTubeMusicSearch.SearchResult> loadMoreYouTube() {
        Snapshot before = snapshot;
        if (closed || before.youtubeQuery().isBlank() || before.youtubeContinuation().isBlank()) {
            return CompletableFuture.completedFuture(new YouTubeMusicSearch.SearchResult(
                    List.of(), "", "No more YouTube Music results."));
        }
        long generation = youtubeSearchGeneration.get();
        String query = before.youtubeQuery();
        String token = before.youtubeContinuation();
        publish(old -> old.withYouTubeLoading(true, ""));
        return youtubeSearch.loadMore(query, token).handle((page, failure) -> {
            YouTubeMusicSearch.SearchResult resolved = failure == null ? page
                    : new YouTubeMusicSearch.SearchResult(List.of(), "", safeMessage(failure));
            if (!closed && youtubeSearchGeneration.get() == generation) {
                if (failure == null) {
                    java.util.ArrayList<YouTubeMusicSearch.Track> merged =
                            new java.util.ArrayList<>(snapshot.youtubeResults());
                    java.util.HashSet<String> known = new java.util.HashSet<>();
                    for (YouTubeMusicSearch.Track track : merged) known.add(track.videoId());
                    for (YouTubeMusicSearch.Track track : page.tracks()) {
                        if (known.add(track.videoId())) merged.add(track);
                    }
                    publish(old -> old.withYouTubeResults(merged, page.continuationToken(),
                            false, page.error()));
                    requestArtwork(page.tracks().stream()
                            .map(YouTubeMusicSearch.Track::thumbnailUrl).toList());
                } else {
                    publish(old -> old.withYouTubeLoading(false, resolved.error()));
                }
            }
            return resolved;
        });
    }

    /**
     * Resolves a selected YouTube track and hands its PCM stream to Minecraft's existing sound
     * engine. Network resolution and MP3 decoding remain on workers; SoundManager is called on
     * the client thread and the custom AudioStream is consumed by Minecraft's audio executor.
     */
    public CompletableFuture<dev.nebula.client.music.youtube.YouTubePcmPipeline.SessionInfo>
    playYouTube(YouTubeMusicSearch.Track track) {
        if (closed || track == null) return CompletableFuture.failedFuture(
                new IllegalStateException("Music Hub is closed or no track was selected."));
        // Invalidate the previous recording as soon as a new selection begins. Stream
        // resolution is asynchronous, so waiting until playback starts leaves stale lyrics
        // and the previous track's playback clock visible during the loading window.
        long generation = youtubePlaybackGeneration.incrementAndGet();
        youtubePlaybackRequested = true;
        invalidateLyrics();
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.stop();
        playbackClock.clear();
        enqueueYouTube(track);
        for (int i = 0; i < youtubeQueue.size(); i++) {
            YouTubeMusicSearch.Track queued = youtubeQueue.snapshot().get(i);
            if (queued.videoId().equals(track.videoId())) {
                youtubeQueue.select(i);
                break;
            }
        }
        publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(), youtubeQueue.currentIndex()));
        return youtubePcmPipeline.start(track.videoId()).thenApply(session -> {
            net.minecraft.client.Minecraft.getInstance().execute(() -> {
                if (closed || !youtubePlaybackRequested
                        || youtubePlaybackGeneration.get() != generation
                        || !session.videoId().equals(youtubePcmPipeline.status().videoId())) return;
                dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.play(youtubePcmPipeline);
                playbackClock.update(MusicPlaybackClock.Provider.YOUTUBE_MUSIC, track.videoId(),
                        track.durationMs(), 0L, true);
                requestLyricsForTrack("youtube:" + track.videoId(), track.title(), track.artist(), track.durationMs());
            });
            return session;
        });
    }

    /** Cancels YouTube decoding and stops the matching Minecraft-owned stream. */
    public void stopYouTube() {
        youtubePlaybackGeneration.incrementAndGet();
        youtubePlaybackRequested = false;
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.stop();
        youtubePcmPipeline.cancel();
        if (playbackClock.snapshot().provider() == MusicPlaybackClock.Provider.YOUTUBE_MUSIC) {
            playbackClock.clear();
            invalidateLyrics();
        }
    }

    public void pauseYouTube() {
        if (playbackClock.snapshot().provider() != MusicPlaybackClock.Provider.YOUTUBE_MUSIC) return;
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.pause(); playbackClock.pause();
    }
    public void resumeYouTube() {
        if (playbackClock.snapshot().provider() != MusicPlaybackClock.Provider.YOUTUBE_MUSIC) return;
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.resume(); playbackClock.resume();
    }
    public boolean isYouTubePaused() { return dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.isPaused(); }
    public int youtubeVolumePercent() { return dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.volumePercent(); }
    public void setYouTubeVolumePercent(int value) { dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.setVolumePercent(value); }
    public CompletableFuture<dev.nebula.client.music.youtube.YouTubePcmPipeline.SessionInfo> playNextYouTube() {
        YouTubeMusicSearch.Track track = nextYouTubeQueueEntry();
        return track == null ? CompletableFuture.failedFuture(new IllegalStateException("No next track in the YouTube queue.")) : playYouTube(track);
    }
    public CompletableFuture<dev.nebula.client.music.youtube.YouTubePcmPipeline.SessionInfo> playPreviousYouTube() {
        YouTubeMusicSearch.Track track = previousYouTubeQueueEntry();
        return track == null ? CompletableFuture.failedFuture(new IllegalStateException("No previous track in the YouTube queue.")) : playYouTube(track);
    }

    /** Retained for diagnostics and explicit PCM inspection; this does not start playback. */
    public CompletableFuture<dev.nebula.client.music.youtube.YouTubePcmPipeline.SessionInfo>
    prepareYouTubeAudio(YouTubeMusicSearch.Track track) {
        if (closed || track == null) return CompletableFuture.failedFuture(
                new IllegalStateException("Music Hub is closed or no track was selected."));
        // This diagnostic entry point shares the single PCM pipeline with the real player.
        // Starting it during active playback would replace the stream under Minecraft's audio
        // consumer, so reject the inspection request instead of interrupting the user's song.
        if (youtubePlaybackRequested) return CompletableFuture.failedFuture(
                new IllegalStateException("Stop YouTube playback before preparing diagnostic audio."));
        return youtubePcmPipeline.start(track.videoId());
    }

    /** Retrieves the next decoded PCM chunk for the eventual Minecraft audio consumer. */
    public dev.nebula.client.music.youtube.YouTubePcmPipeline.PcmChunk pollYouTubePcm() {
        return youtubePcmPipeline.poll();
    }

    /**
     * Blocks a dedicated audio-consumer thread until decoded PCM is available or the session ends.
     * Do not call from the Minecraft render/client thread.
     */
    public dev.nebula.client.music.youtube.YouTubePcmPipeline.PcmChunk takeYouTubePcm() {
        return youtubePcmPipeline.take();
    }

    public dev.nebula.client.music.youtube.YouTubePcmPipeline.Status youtubeAudioStatus() {
        return youtubePcmPipeline.status();
    }

    /** Adds a visible search result to the one shared queue; it does not start playback. */
    public boolean enqueueYouTube(YouTubeMusicSearch.Track track) {
        boolean added = youtubeQueue.add(track);
        if (added) {
            if (track != null) requestArtwork(List.of(track.thumbnailUrl()));
            publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(),
                    youtubeQueue.currentIndex()));
        }
        return added;
    }

    /** Selects a queued YouTube catalog entry for the future player adapter. */
    public YouTubeMusicSearch.Track selectYouTubeQueueEntry(int index) {
        YouTubeMusicSearch.Track track = youtubeQueue.select(index);
        if (track != null) requestArtwork(List.of(track.thumbnailUrl()));
        publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(), youtubeQueue.currentIndex()));
        return track;
    }

    public YouTubeMusicSearch.Track nextYouTubeQueueEntry() {
        YouTubeMusicSearch.Track track = youtubeQueue.next();
        if (track != null) requestArtwork(List.of(track.thumbnailUrl()));
        publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(), youtubeQueue.currentIndex()));
        return track;
    }

    public YouTubeMusicSearch.Track previousYouTubeQueueEntry() {
        YouTubeMusicSearch.Track track = youtubeQueue.previous();
        if (track != null) requestArtwork(List.of(track.thumbnailUrl()));
        publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(), youtubeQueue.currentIndex()));
        return track;
    }

    public CompletableFuture<Integer> saveYouTubeQueue(String playlistId) {
        return MusicPlaylistBridge.saveYouTubeQueue(playlists, playlistId, youtubeQueue);
    }

    public CompletableFuture<Integer> restoreYouTubeQueue(String playlistId) {
        return MusicPlaylistBridge.restoreYouTubePlaylist(playlists, playlistId, youtubeQueue)
                .thenApply(count -> {
                    requestArtwork(youtubeQueue.snapshot().stream()
                            .map(YouTubeMusicSearch.Track::thumbnailUrl).toList());
                    publish(old -> old.withYouTubeQueue(youtubeQueue.snapshot(),
                            youtubeQueue.currentIndex()));
                    return count;
                });
    }

    public CompletableFuture<MusicPlaylistStore.Playlist> createPlaylist(String name) {
        return playlists.create(name).thenApply(created -> {
            publish(old -> old.withPlaylists(playlists.snapshot(), playlists.selectedId()));
            return created;
        });
    }

    public CompletableFuture<Boolean> selectPlaylist(String playlistId) {
        return playlists.select(playlistId).thenApply(selected -> {
            publish(old -> old.withPlaylists(playlists.snapshot(), playlists.selectedId()));
            return selected;
        });
    }

    public CompletableFuture<Boolean> deletePlaylist(String playlistId) {
        return playlists.delete(playlistId).thenApply(deleted -> {
            publish(old -> old.withPlaylists(playlists.snapshot(), playlists.selectedId()));
            return deleted;
        });
    }

    /** Configure the public Spotify Developer app ID; no secret is accepted or persisted. */
    public void setSpotifyClientId(String clientId) {
        spotifySession.setClientId(clientId);
        publish(old -> old.withSpotifyConnection(spotifySession.connected(),
                spotifySession.status(), spotifySession.lastError()));
    }

    /** Completes only after the OAuth callback and token exchange have succeeded or failed. */
    public CompletableFuture<SpotifyOAuthSession.LoginResult> loginSpotify() {
        if (closed) return CompletableFuture.failedFuture(
                new IllegalStateException("Music Hub is closed."));
        publish(old -> old.withSpotifyConnection(spotifySession.connected(), "waiting", ""));
        return spotifySession.login().whenComplete((result, failure) ->
                publish(old -> old.withSpotifyConnection(spotifySession.connected(),
                        spotifySession.status(), failure == null
                                ? spotifySession.lastError() : safeMessage(failure))));
    }

    /** Fetches the authenticated Spotify profile; no account is fabricated while disconnected. */
    public CompletableFuture<SpotifyApiClient.ApiResult<SpotifyOAuthSession.Account>>
    fetchSpotifyAccount() {
        if (closed || !spotifySession.connected()) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        return spotifySession.account();
    }

    /** Lists the user's currently available Spotify Connect playback devices. */
    public CompletableFuture<SpotifyApiClient.ApiResult<List<SpotifyApiClient.Device>>>
    spotifyDevices() {
        if (closed || !spotifySession.connected()) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        return spotify.devices();
    }

    /** Transfers playback to a selected Spotify Connect device and refreshes the active session. */
    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyTransferPlayback(String deviceId) {
        return spotifyCommand(() -> spotify.transferPlayback(deviceId)).thenCompose(result -> {
            if (!result.success() || !Boolean.TRUE.equals(result.value())) {
                return CompletableFuture.completedFuture(result);
            }
            // A poll started on the previous device must not overwrite the post-transfer
            // playback sample. Transfer also makes Spotify the owner of the shared timeline.
            activateSpotifyPlayback();
            return refreshSpotifyPlayback().handle((sample, failure) -> result);
        });
    }
    /**
     * Loads one Spotify playlist page for Music Hub browsing.
     * Pass the returned nextUrl unchanged to load the following page; the API adapter
     * validates its host before attaching the user's bearer token.
     */
    public CompletableFuture<SpotifyApiClient.ApiResult<SpotifyApiClient.PlaylistPage>>
    loadSpotifyPlaylistItems(String playlistId, int limit, String nextUrl) {
        if (closed || !spotifySession.connected()) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        return spotify.playlistItems(playlistId, limit, nextUrl).thenApply(result -> {
            if (result.success() && result.value() != null) {
                requestArtwork(result.value().tracks().stream()
                        .map(SpotifyApiClient.Track::coverUrl).toList());
            }
            return result;
        });
    }

    /** Fetches the current user's playlists, including cover art and pagination URL. */
    public CompletableFuture<SpotifyApiClient.ApiResult<List<SpotifyApiClient.Playlist>>>
    loadSpotifyPlaylists(int limit, String nextUrl) {
        if (closed || !spotifySession.connected()) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        return spotify.playlists(limit, nextUrl).thenApply(result -> {
            if (result.success() && result.value() != null) {
                requestArtwork(result.value().stream()
                        .map(SpotifyApiClient.Playlist::coverUrl).toList());
            }
            return result;
        });
    }

    /** Explicitly disconnects the local Spotify session and clears published playback state. */
    public void logoutSpotify() {
        spotifySession.logout();
        spotifyPlaybackGeneration.incrementAndGet();
        nextSpotifyPollNanos = 0L;
        // Spotify logout must not tear down a YouTube session that currently owns the
        // provider-neutral lyric clock. Only clear timeline state when Spotify owns it.
        if (playbackClock.snapshot().provider() == MusicPlaybackClock.Provider.SPOTIFY) {
            playbackClock.clear();
            invalidateLyrics();
        }
        publish(old -> old.withSpotifyConnection(false, spotifySession.status(), "")
                .withSpotifyPlayback(null, "")
                .withSpotifyResults(List.of(), false, ""));
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<List<SpotifyApiClient.Track>>>
    searchSpotify(String query) {
        if (closed) return CompletableFuture.completedFuture(
                SpotifyApiClient.ApiResult.failure("Music Hub is closed."));
        long generation = spotifySearchGeneration.incrementAndGet();
        if (!spotifySession.connected()) {
            publish(old -> old.withSpotifyResults(List.of(), false,
                    "Connect Spotify before searching."));
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        publish(old -> old.withSpotifyResults(old.spotifyResults(), true, ""));
        return spotify.searchTracks(query, 30).handle((result, failure) -> {
            SpotifyApiClient.ApiResult<List<SpotifyApiClient.Track>> resolved = failure == null
                    ? result : SpotifyApiClient.ApiResult.failure(safeMessage(failure));
            if (!closed && spotifySearchGeneration.get() == generation) {
                List<SpotifyApiClient.Track> tracks = resolved.success() && resolved.value() != null
                        ? resolved.value() : List.of();
                publish(old -> old.withSpotifyResults(tracks, false, resolved.error()));
                if (resolved.success()) {
                    requestArtwork(tracks.stream().map(SpotifyApiClient.Track::coverUrl).toList());
                }
            }
            return resolved;
        });
    }

    /**
     * Called from the existing client END tick. Polling is throttled and never blocks rendering;
     * periodic and manual refreshes share one in-flight request gate.
     */
    public void tick() {
        if (closed) return;
        if (dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.consumePlaybackEnded()) {
            YouTubeMusicSearch.Track next = nextYouTubeQueueEntry();
            if (next != null) {
                playYouTube(next).exceptionally(failure -> {
                    publish(old -> old.withYouTubeLoading(false, safeMessage(failure)));
                    return null;
                });
            } else if (playbackClock.snapshot().provider() == MusicPlaybackClock.Provider.YOUTUBE_MUSIC) {
                playbackClock.clear();
                invalidateLyrics();
            }
        }
        // A decoder/network failure can happen after resolution succeeded and Minecraft has
        // already started consuming the stream. Tear down that playback session on the client
        // tick so the clock and lyrics do not continue advancing against silent audio.
        dev.nebula.client.music.youtube.YouTubePcmPipeline.Status youtubeStatus =
                youtubePcmPipeline.status();
        if (youtubePlaybackRequested
                && youtubeStatus.state() == dev.nebula.client.music.youtube.YouTubePcmPipeline.State.ERROR) {
            // Resolution/open failures can happen before Minecraft starts the audio stream,
            // while the shared clock is still empty. End the pending selection and expose the
            // actual error instead of leaving the player stuck in its loading state.
            youtubePlaybackRequested = false;
            dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.stop();
            if (playbackClock.snapshot().provider() == MusicPlaybackClock.Provider.YOUTUBE_MUSIC) {
                playbackClock.clear();
                invalidateLyrics();
            }
            publish(old -> old.withYouTubeLoading(false, youtubeStatus.error()));
        }
        if (!spotifySession.connected()) {
            nextSpotifyPollNanos = 0L;
            return;
        }
        long now = System.nanoTime();
        if (now - nextSpotifyPollNanos >= 0L && !spotifyPlaybackRequestInFlight.get()) {
            refreshSpotifyPlayback();
        }
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<SpotifyApiClient.Playback>>
    refreshSpotifyPlayback() {
        if (closed || !spotifySession.connected()) return CompletableFuture.completedFuture(
                SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        if (!spotifyPlaybackRequestInFlight.compareAndSet(false, true)) {
            // An explicit play/pause/seek/device action can request a fresh sample while an
            // older poll is still in flight. Remember that request so it runs immediately
            // after the older response releases the gate instead of silently losing the refresh.
            spotifyPlaybackRefreshQueued.set(true);
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify playback refresh queued behind the active request."));
        }
        long generation = spotifyPlaybackGeneration.incrementAndGet();
        nextSpotifyPollNanos = System.nanoTime() + SPOTIFY_POLL_INTERVAL_NANOS;
        final CompletableFuture<SpotifyApiClient.ApiResult<SpotifyApiClient.Playback>> request;
        try {
            request = spotify.currentPlayback();
        } catch (RuntimeException failure) {
            spotifyPlaybackRequestInFlight.set(false);
            nextSpotifyPollNanos = System.nanoTime() + SPOTIFY_RETRY_INTERVAL_NANOS;
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure(safeMessage(failure)));
        }
        return request.thenApply(result -> {
            // Ignore responses that arrive after logout or controller shutdown.
            if (closed || spotifyPlaybackGeneration.get() != generation) return result;
            if (result.success() && result.value() != null
                    && result.value().track() != null) {
                SpotifyApiClient.Track track = result.value().track();
                if (!youtubePlaybackRequested) {
                    playbackClock.update(MusicPlaybackClock.Provider.SPOTIFY, track.id(),
                            track.durationMs(), result.value().progressMs(), result.value().playing());
                    requestLyricsForTrack(track);
                }
                publish(old -> old.withSpotifyPlayback(result.value(), ""));
                if (track.coverUrl() != null && !track.coverUrl().isBlank()) {
                    MusicTextureCache.request(track.coverUrl());
                }
            } else if (result.success()) {
                // A successful empty playback response means Spotify has no active track.
                // Do not leave the previous song's clock or lyrics visible indefinitely.
                if (!youtubePlaybackRequested) {
                    playbackClock.clear();
                    invalidateLyrics();
                }
                publish(old -> old.withSpotifyPlayback(null, ""));
            } else {
                // Preserve the last authoritative sample through transient provider failures.
                publish(old -> old.withSpotifyPlayback(old.spotifyPlayback(), result.error()));
            }
            return result;
        }).whenComplete((result, failure) -> {
            spotifyPlaybackRequestInFlight.set(false);
            // Drain a coalesced refresh only after releasing the gate. This is especially
            // important when a transport action invalidated the response currently completing.
            boolean refreshQueued = spotifyPlaybackRefreshQueued.getAndSet(false);
            if (refreshQueued && !closed && spotifySession.connected()) {
                nextSpotifyPollNanos = 0L;
                refreshSpotifyPlayback();
            }
            // If an explicit transport action invalidated this request while it was in flight,
            // do not publish its failure over the newer playback state or apply the cooldown.
            if (spotifyPlaybackGeneration.get() != generation) {
                nextSpotifyPollNanos = 0L;
                return;
            }
            if (failure != null) {
                // Exceptional completion is distinct from Spotify's normal ApiResult failure.
                // Keep the last authoritative playback sample, but expose the transport error.
                String error = safeMessage(failure);
                publish(old -> old.withSpotifyPlayback(old.spotifyPlayback(), error));
            }
            long interval = failure != null || result == null || !result.success()
                    ? SPOTIFY_RETRY_INTERVAL_NANOS : SPOTIFY_POLL_INTERVAL_NANOS;
            // Start the cooldown after completion so a slow response cannot trigger an
            // immediate follow-up request on the very next client tick.
            nextSpotifyPollNanos = System.nanoTime() + interval;
        });
    }

    /**
     * Starts a selected track only on a device Spotify currently reports as available.
     * An explicit device ID is validated too; restricted or stale devices are never targeted.
     */
    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyPlay(
            String deviceId, SpotifyApiClient.Track track) {
        if (closed || !spotifySession.connected() || track == null) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Connect Spotify and select a track first."));
        }
        if (track.uri() == null || !track.uri().startsWith("spotify:track:")) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("The selected item is not a playable Spotify track."));
        }
        return resolveSpotifyDevice(deviceId).thenCompose(target -> {
            if (!target.success() || target.value() == null) {
                return CompletableFuture.completedFuture(
                        SpotifyApiClient.ApiResult.<Boolean>failure(target.error()));
            }
            return spotifyCommand(() -> spotify.play(target.value().id(), track.uri())).thenCompose(result -> {
                if (!result.success() || !Boolean.TRUE.equals(result.value())) {
                    return CompletableFuture.completedFuture(result);
                }
                activateSpotifyPlayback();
                return refreshSpotifyPlayback().handle((sample, failure) -> result);
            });
        });
    }

    /**
     * Chooses the active device first, then the first available unrestricted device.
     * When a device ID is supplied it must still exist and be unrestricted.
     */
    public CompletableFuture<SpotifyApiClient.ApiResult<SpotifyApiClient.Device>>
    resolveSpotifyDevice(String requestedDeviceId) {
        if (closed || !spotifySession.connected()) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        }
        final CompletableFuture<SpotifyApiClient.ApiResult<List<SpotifyApiClient.Device>>> request;
        try {
            request = spotify.devices();
        } catch (RuntimeException failure) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure(safeMessage(failure)));
        }
        if (request == null) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure("Spotify returned no device response."));
        }
        return request.handle((result, failure) -> {
            if (failure != null) {
                return SpotifyApiClient.ApiResult.<SpotifyApiClient.Device>failure(safeMessage(failure));
            }
            if (result == null) {
                return SpotifyApiClient.ApiResult.<SpotifyApiClient.Device>failure(
                        "Spotify returned an empty device response.");
            }
            if (!result.success() || result.value() == null) {
                return SpotifyApiClient.ApiResult.<SpotifyApiClient.Device>failure(
                        result.error().isBlank() ? "Could not load Spotify Connect devices." : result.error());
            }
            List<SpotifyApiClient.Device> available = result.value().stream()
                    .filter(device -> device.id() != null && !device.id().isBlank())
                    .toList();
            if (requestedDeviceId != null && !requestedDeviceId.isBlank()) {
                for (SpotifyApiClient.Device device : available) {
                    if (requestedDeviceId.equals(device.id())) {
                        return device.restricted()
                                ? SpotifyApiClient.ApiResult.<SpotifyApiClient.Device>failure(
                                        "The selected Spotify device is restricted.")
                                : SpotifyApiClient.ApiResult.success(device);
                    }
                }
                return SpotifyApiClient.ApiResult.failure(
                        "The selected Spotify device is no longer available. Refresh the device list.");
            }
            for (SpotifyApiClient.Device device : available) {
                if (device.active() && !device.restricted()) {
                    return SpotifyApiClient.ApiResult.success(device);
                }
            }
            for (SpotifyApiClient.Device device : available) {
                if (!device.restricted()) return SpotifyApiClient.ApiResult.success(device);
            }
            return SpotifyApiClient.ApiResult.failure(available.isEmpty()
                    ? "No Spotify Connect device is available. Open Spotify on a device and try again."
                    : "All available Spotify Connect devices are restricted.");
        });
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyPause(String deviceId) {
        return synchronizeAfterSpotifyCommand(() -> spotify.pause(deviceId));
    }

    /** Resumes Spotify Connect playback on the selected device without selecting a new track. */
    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyResume(String deviceId) {
        return synchronizeAfterSpotifyCommand(() -> spotify.play(deviceId, null));
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyNext(String deviceId) {
        return synchronizeAfterSpotifyCommand(() -> spotify.next(deviceId));
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyPrevious(String deviceId) {
        return synchronizeAfterSpotifyCommand(() -> spotify.previous(deviceId));
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifySeek(
            String deviceId, long positionMs) {
        return synchronizeAfterSpotifyCommand(() -> spotify.seek(deviceId, positionMs));
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifySetVolume(
            String deviceId, int volumePercent) {
        return spotifyCommand(() -> spotify.setVolume(deviceId, volumePercent));
    }

    private CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> synchronizeAfterSpotifyCommand(
            java.util.function.Supplier<CompletableFuture<SpotifyApiClient.ApiResult<Boolean>>> action) {
        return spotifyCommand(action).thenCompose(result -> {
            if (!result.success() || !Boolean.TRUE.equals(result.value())) {
                return CompletableFuture.completedFuture(result);
            }
            activateSpotifyPlayback();
            return refreshSpotifyPlayback().handle((sample, failure) -> result);
        });
    }

    /** Gives an explicit Spotify transport action ownership of the shared lyric timeline. */
    private void activateSpotifyPlayback() {
        // Invalidate any Spotify poll started before this explicit transport action. Without
        // this, a late pre-seek/pre-track-switch response can overwrite the newer playback
        // sample and move the shared lyrics timeline backwards.
        spotifyPlaybackGeneration.incrementAndGet();
        youtubePlaybackGeneration.incrementAndGet();
        youtubePlaybackRequested = false;
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.stop();
        youtubePcmPipeline.cancel();
        playbackClock.clear();
        invalidateLyrics();
    }

    /**
     * Associates lyric results with the currently selected Spotify recording. A late response
     * for a previous track is ignored, so it cannot replace the new track's lyrics.
     */
    private void requestLyricsForTrack(SpotifyApiClient.Track track) {
        String trackKey = track.id() == null || track.id().isBlank()
                ? "spotify:" + (track.title() + "|" + track.artist() + "|" + track.durationMs())
                        .toLowerCase(java.util.Locale.ROOT)
                : "spotify:" + track.id();
        requestLyricsForTrack(trackKey, track.title(), track.artist(), track.durationMs());
    }

    private void requestLyricsForTrack(String trackKey, String title, String artist, long durationMs) {
        if (trackKey == null || trackKey.isBlank() || trackKey.equals(lyricsTrackKey)) return;
        lyricsTrackKey = trackKey;
        long generation = lyricsRequestGeneration.incrementAndGet();
        publish(old -> old.withLyrics(null));
        lyrics.fetch(title, artist, durationMs).whenComplete((document, failure) -> {
            if (!closed && lyricsRequestGeneration.get() == generation
                    && trackKey.equals(lyricsTrackKey)) {
                publish(old -> old.withLyrics(failure == null ? document : null));
            }
        });
    }

    /** Invalidates pending provider responses when playback is stopped or disconnected. */
    private void invalidateLyrics() {
        lyricsRequestGeneration.incrementAndGet();
        lyricsTrackKey = "";
        publish(old -> old.withLyrics(null));
    }

    public CompletableFuture<Integer> importSpotifyTracks(
            String playlistId, List<SpotifyApiClient.Track> tracks) {
        return MusicPlaylistBridge.saveSpotifyTracks(playlists, playlistId, tracks);
    }

    public CompletableFuture<Integer> enqueueSpotifyPlaylist(String playlistId, String deviceId) {
        if (closed || !spotifySession.connected()) return CompletableFuture.failedFuture(
                new IllegalStateException("Spotify is not connected."));
        return resolveSpotifyDevice(deviceId).thenCompose(target -> {
            if (!target.success() || target.value() == null) {
                return CompletableFuture.failedFuture(new IllegalStateException(target.error()));
            }
            return MusicPlaylistBridge.restoreSpotifyPlaylist(playlists, playlistId).thenCompose(tracks -> {
                if (tracks.isEmpty()) return CompletableFuture.completedFuture(0);
                java.util.ArrayList<CompletableFuture<SpotifyApiClient.ApiResult<Boolean>>> requests =
                        new java.util.ArrayList<>(tracks.size());
                for (SpotifyApiClient.Track track : tracks) {
                    requests.add(spotify.addToQueue(track.uri(), target.value().id()));
                }
                return CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new))
                        .thenApply(ignored -> {
                            int queued = 0;
                            for (CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> request : requests) {
                                SpotifyApiClient.ApiResult<Boolean> result = request.join();
                                if (result.success() && Boolean.TRUE.equals(result.value())) queued++;
                            }
                            return queued;
                        });
            });
        });
    }


    private CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> spotifyCommand(
            java.util.function.Supplier<CompletableFuture<SpotifyApiClient.ApiResult<Boolean>>> action) {
        if (closed || !spotifySession.connected()) return CompletableFuture.completedFuture(
                SpotifyApiClient.ApiResult.failure("Spotify is not connected."));
        try {
            CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> request = action.get();
            if (request == null) {
                return CompletableFuture.completedFuture(
                        SpotifyApiClient.ApiResult.failure("Spotify command returned no response."));
            }
            return request.exceptionally(failure ->
                    SpotifyApiClient.ApiResult.failure(safeMessage(failure)));
        } catch (RuntimeException failure) {
            return CompletableFuture.completedFuture(
                    SpotifyApiClient.ApiResult.failure(safeMessage(failure)));
        }
    }

    private void requestArtwork(List<String> urls) {
        for (String url : urls) {
            if (url != null && !url.isBlank()) MusicTextureCache.request(url);
        }
    }

    private void publish(java.util.function.UnaryOperator<Snapshot> update) {
        synchronized (this) {
            if (!closed) snapshot = update.apply(snapshot);
        }
    }

    private static String safeMessage(Throwable failure) {
        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }

    @Override
    public void close() {
        synchronized (this) {
            if (closed) return;
            closed = true;
        }
        spotifyPlaybackGeneration.incrementAndGet();
        nextSpotifyPollNanos = 0L;
        playbackClock.clear();
        dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge.stop();
        youtubePcmPipeline.close();
        youtubeSearch.close();
        spotify.close();
        spotifySession.close();
        lyrics.close();
        playlists.close();
    }

    public record Snapshot(
            String youtubeQuery,
            List<YouTubeMusicSearch.Track> youtubeResults,
            String youtubeContinuation,
            boolean youtubeLoading,
            String youtubeError,
            List<YouTubeMusicSearch.Track> youtubeQueue,
            int youtubeQueueIndex,
            List<SpotifyApiClient.Track> spotifyResults,
            boolean spotifyLoading,
            String spotifyError,
            boolean spotifyConnected,
            String spotifyStatus,
            String spotifyErrorStatus,
            SpotifyApiClient.Playback spotifyPlayback,
            String spotifyPlaybackError,
            List<MusicPlaylistStore.Playlist> playlists,
            String selectedPlaylistId,
            LyricsDocument lyrics
    ) {
        public Snapshot {
            youtubeQuery = youtubeQuery == null ? "" : youtubeQuery;
            youtubeResults = youtubeResults == null ? List.of() : List.copyOf(youtubeResults);
            youtubeContinuation = youtubeContinuation == null ? "" : youtubeContinuation;
            youtubeError = youtubeError == null ? "" : youtubeError;
            youtubeQueue = youtubeQueue == null ? List.of() : List.copyOf(youtubeQueue);
            spotifyResults = spotifyResults == null ? List.of() : List.copyOf(spotifyResults);
            spotifyError = spotifyError == null ? "" : spotifyError;
            spotifyStatus = spotifyStatus == null ? "disconnected" : spotifyStatus;
            spotifyErrorStatus = spotifyErrorStatus == null ? "" : spotifyErrorStatus;
            spotifyPlaybackError = spotifyPlaybackError == null ? "" : spotifyPlaybackError;
            playlists = playlists == null ? List.of() : List.copyOf(playlists);
            selectedPlaylistId = selectedPlaylistId == null ? "" : selectedPlaylistId;
        }

        public static Snapshot empty() {
            return new Snapshot("", List.of(), "", false, "", List.of(), -1,
                    List.of(), false, "", false, "disconnected", "", null, "",
                    List.of(), "", null);
        }

        private Snapshot withYouTubeSearch(String query, boolean loading, String error) {
            return new Snapshot(query, List.of(), "", loading, error, youtubeQueue,
                    youtubeQueueIndex, spotifyResults, spotifyLoading, spotifyError,
                    spotifyConnected, spotifyStatus, spotifyErrorStatus, spotifyPlayback,
                    spotifyPlaybackError, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withYouTubeLoading(boolean loading, String error) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, loading,
                    error, youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, spotifyConnected, spotifyStatus, spotifyErrorStatus,
                    spotifyPlayback, spotifyPlaybackError, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withYouTubeResults(List<YouTubeMusicSearch.Track> results,
                                             String continuation, boolean loading, String error) {
            return new Snapshot(youtubeQuery, results, continuation, loading, error,
                    youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, spotifyConnected, spotifyStatus, spotifyErrorStatus,
                    spotifyPlayback, spotifyPlaybackError, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withYouTubeQueue(List<YouTubeMusicSearch.Track> queue, int index) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, queue, index, spotifyResults, spotifyLoading, spotifyError,
                    spotifyConnected, spotifyStatus, spotifyErrorStatus, spotifyPlayback,
                    spotifyPlaybackError, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withSpotifyResults(List<SpotifyApiClient.Track> results,
                                             boolean loading, String error) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, youtubeQueue, youtubeQueueIndex, results, loading, error,
                    spotifyConnected, spotifyStatus, spotifyErrorStatus, spotifyPlayback,
                    spotifyPlaybackError, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withSpotifyConnection(boolean connected, String status, String error) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, connected, status, error, spotifyPlayback, spotifyPlaybackError,
                    playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withSpotifyPlayback(SpotifyApiClient.Playback playback, String error) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, spotifyConnected, spotifyStatus, spotifyErrorStatus, playback,
                    error, playlists, selectedPlaylistId, lyrics);
        }

        private Snapshot withPlaylists(List<MusicPlaylistStore.Playlist> items, String selectedId) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, spotifyConnected, spotifyStatus, spotifyErrorStatus,
                    spotifyPlayback, spotifyPlaybackError, items, selectedId, lyrics);
        }

        private Snapshot withLyrics(LyricsDocument document) {
            return new Snapshot(youtubeQuery, youtubeResults, youtubeContinuation, youtubeLoading,
                    youtubeError, youtubeQueue, youtubeQueueIndex, spotifyResults, spotifyLoading,
                    spotifyError, spotifyConnected, spotifyStatus, spotifyErrorStatus,
                    spotifyPlayback, spotifyPlaybackError, playlists, selectedPlaylistId, document);
        }
    }
}
