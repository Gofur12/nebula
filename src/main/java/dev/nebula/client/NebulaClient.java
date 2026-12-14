package dev.nebula.client;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.pages.PerformancePage;
import dev.nebula.client.visual.sky.CustomSkyAssets;
import dev.nebula.client.visual.sky.CustomSkyTextureCache;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceAtmosphereRenderer;
import dev.nebula.client.visual.mining.OreScannerRenderer;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.runtime.NebulaServerFeatures;
import dev.nebula.client.runtime.NebulaPacketRuntime;
import dev.nebula.client.ui.UiMode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");
    private static final dev.nebula.client.music.MusicRuntimeBootstrap MUSIC_RUNTIME =
            new dev.nebula.client.music.MusicRuntimeBootstrap();
    private static final dev.nebula.client.music.MusicSnapshotStore MUSIC_SNAPSHOT =
            new dev.nebula.client.music.MusicSnapshotStore();
    private static final dev.nebula.client.music.ArtworkSnapshotStore MUSIC_ARTWORK =
            new dev.nebula.client.music.ArtworkSnapshotStore();
    private static dev.nebula.client.music.LyricsZymuRuntimeBackend LYRICS_ZYMU_BACKEND;
    private static dev.nebula.client.music.LyricsZymuNativePlayerBackend LYRICS_ZYMU_NATIVE_BACKEND;
    private static final dev.nebula.client.music.MusicCollectionsSnapshotStore MUSIC_COLLECTIONS =
            new dev.nebula.client.music.MusicCollectionsSnapshotStore();
    private static dev.nebula.client.music.LyricsZymuCollectionsBackend LYRICS_ZYMU_COLLECTIONS;
    private static final dev.nebula.client.music.CatalogSnapshotStore MUSIC_CATALOG =
            new dev.nebula.client.music.CatalogSnapshotStore();
    private static final dev.nebula.client.music.CatalogSnapshotStore LOCAL_MUSIC_CATALOG =
            new dev.nebula.client.music.CatalogSnapshotStore();
    private static dev.nebula.client.music.LyricsZymuCatalogBackend LYRICS_ZYMU_CATALOG;
    private static dev.nebula.client.music.LyricsZymuCatalogBackend LYRICS_ZYMU_LOCAL_CATALOG;
    private static final dev.nebula.client.music.CatalogSnapshotStore SPOTIFY_CATALOG =
            new dev.nebula.client.music.CatalogSnapshotStore();
    private static dev.nebula.client.music.LyricsZymuSpotifyBackend LYRICS_ZYMU_SPOTIFY;

    /** Allows an installed music provider to supply its runtime before or after client startup. */
    public static boolean installMusicBackend(dev.nebula.client.music.MusicSubsystem.Backend backend) {
        return MUSIC_RUNTIME.installBackend(backend);
    }

    /** Publishes a fully copied Nebula snapshot from the installed source adapter. */
    public static void publishMusicSnapshot(dev.nebula.client.music.model.NowPlaying snapshot) {
        MUSIC_SNAPSHOT.publish(snapshot);
    }

    /** Returns the latest immutable snapshot; this method never reads provider state. */
    public static dev.nebula.client.music.model.NowPlaying musicSnapshot() {
        return MUSIC_SNAPSHOT.current();
    }

    /** Publishes copied cover bytes only when the source artwork sequence changes. */
    public static void publishMusicArtwork(long sequence, byte[] bytes) {
        MUSIC_ARTWORK.publish(sequence, bytes);
    }

    /** Returns an immutable, defensively copied artwork snapshot. */
    public static dev.nebula.client.music.ArtworkSnapshotStore.Snapshot musicArtwork() {
        return MUSIC_ARTWORK.current();
    }

    /** Publishes read-only queue and playlist snapshots copied from LyricsZymu's existing managers. */
    public static void publishMusicCollections(
            dev.nebula.client.music.model.QueueSnapshot queue,
            java.util.List<dev.nebula.client.music.model.PlaylistSnapshot> playlists,
            String selectedPlaylistId, String activePlaylistId) {
        MUSIC_COLLECTIONS.publish(queue, playlists, selectedPlaylistId, activePlaylistId);
    }

    public static dev.nebula.client.music.MusicCollectionsSnapshotStore.Snapshot musicCollections() {
        return MUSIC_COLLECTIONS.current();
    }

    public static boolean hasYouTubeMusicCatalogBackend() {
        return LYRICS_ZYMU_CATALOG != null;
    }

    public static boolean hasLocalMusicCatalogBackend() {
        return LYRICS_ZYMU_LOCAL_CATALOG != null;
    }

    public static boolean hasLyricsZymuSpotifyBackend() {
        return LYRICS_ZYMU_SPOTIFY != null;
    }

    public static boolean spotifyConnected() {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.connected();
    }

    public static String spotifyClientId() {
        return LYRICS_ZYMU_SPOTIFY == null ? "" : LYRICS_ZYMU_SPOTIFY.clientId();
    }

    public static String spotifyState() {
        return LYRICS_ZYMU_SPOTIFY == null ? "unavailable" : LYRICS_ZYMU_SPOTIFY.state();
    }

    public static String spotifyMessage() {
        return LYRICS_ZYMU_SPOTIFY == null ? "" : LYRICS_ZYMU_SPOTIFY.message();
    }

    public static boolean spotifyConnect(String clientId) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.connect(clientId);
    }

    public static void searchSpotify(String query) {
        if (LYRICS_ZYMU_SPOTIFY != null) LYRICS_ZYMU_SPOTIFY.search(query);
    }

    public static dev.nebula.client.music.CatalogSnapshotStore.Snapshot spotifyCatalog() {
        return SPOTIFY_CATALOG.current();
    }

    public static boolean playSpotifyResult(int index) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.play(index);
    }

    public static boolean queueSpotifyResult(int index) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.enqueue(index);
    }

    public static boolean downloadSpotifyResult(int index) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.download(index);
    }

    public static boolean isSpotifyResultDownloaded(int index) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.isDownloaded(index);
    }

    public static boolean isSpotifyResultDownloading(int index) {
        return LYRICS_ZYMU_SPOTIFY != null && LYRICS_ZYMU_SPOTIFY.isDownloading(index);
    }

    public static int spotifyDownloadProgress(int index) {
        return LYRICS_ZYMU_SPOTIFY == null ? 0 : LYRICS_ZYMU_SPOTIFY.downloadProgress(index);
    }

    public static dev.nebula.client.music.CatalogSnapshotStore.Snapshot localMusicCatalog() {
        return LOCAL_MUSIC_CATALOG.current();
    }

    public static void searchLocalMusic(String query) {
        if (LYRICS_ZYMU_LOCAL_CATALOG != null) LYRICS_ZYMU_LOCAL_CATALOG.search(query);
    }

    public static boolean playLocalMusicResult(int index) {
        return LYRICS_ZYMU_LOCAL_CATALOG != null && LYRICS_ZYMU_LOCAL_CATALOG.play(index);
    }

    public static boolean queueLocalMusicResult(int index) {
        return LYRICS_ZYMU_LOCAL_CATALOG != null && LYRICS_ZYMU_LOCAL_CATALOG.enqueue(index);
    }

    public static dev.nebula.client.music.CatalogSnapshotStore.Snapshot youtubeMusicCatalog() {
        return MUSIC_CATALOG.current();
    }

    public static void searchYouTubeMusic(String query) {
        if (LYRICS_ZYMU_CATALOG != null) LYRICS_ZYMU_CATALOG.search(query);
    }

    public static void loadMoreYouTubeMusic() {
        if (LYRICS_ZYMU_CATALOG != null) LYRICS_ZYMU_CATALOG.loadMore();
    }

    public static boolean playYouTubeMusicResult(int index) {
        return LYRICS_ZYMU_CATALOG != null && LYRICS_ZYMU_CATALOG.play(index);
    }

    public static boolean queueYouTubeMusicResult(int index) {
        return LYRICS_ZYMU_CATALOG != null && LYRICS_ZYMU_CATALOG.enqueue(index);
    }

    public static boolean downloadYouTubeMusicResult(int index) {
        return LYRICS_ZYMU_CATALOG != null && LYRICS_ZYMU_CATALOG.download(index);
    }

    public static boolean isYouTubeMusicResultDownloaded(int index) {
        return LYRICS_ZYMU_CATALOG != null && LYRICS_ZYMU_CATALOG.isDownloaded(index);
    }

    public static boolean isYouTubeMusicResultDownloading(int index) {
        return LYRICS_ZYMU_CATALOG != null && LYRICS_ZYMU_CATALOG.isDownloading(index);
    }

    public static int youtubeMusicDownloadProgress(int index) {
        return LYRICS_ZYMU_CATALOG == null ? 0 : LYRICS_ZYMU_CATALOG.downloadProgress(index);
    }

    public static boolean musicQueuePlay(int index) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.playQueueIndex(index);
    }

    public static boolean musicQueueRemove(int index) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.removeQueueIndex(index);
    }

    public static boolean musicQueueClear() {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.clearQueue();
    }

    public static boolean musicQueueCycleRepeat() {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.cycleRepeatMode();
    }

    public static boolean musicQueueToggleShuffle() {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.toggleShuffle();
    }

    public static boolean musicPlaylistSelect(String id) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.selectPlaylist(id);
    }

    public static boolean musicPlaylistPlay(String id) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.playPlaylist(id);
    }

    public static boolean musicPlaylistCreate(String name) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.createPlaylist(name);
    }

    public static boolean musicPlaylistDelete(String id) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.deletePlaylist(id);
    }

    public static boolean musicPlaylistAddCurrent(String id) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.addCurrentTrackToPlaylist(id);
    }

    public static boolean musicPlaylistRemoveTrack(String id, int index) {
        return LYRICS_ZYMU_COLLECTIONS != null && LYRICS_ZYMU_COLLECTIONS.removePlaylistTrack(id, index);
    }

    public static boolean isMusicRuntimeConfigured() {
        return MUSIC_RUNTIME.isConfigured();
    }

    public static boolean isMusicRuntimeActive() {
        return MUSIC_RUNTIME.isActive();
    }

    public static boolean hasLyricsZymuBackend() {
        return LYRICS_ZYMU_BACKEND != null || LYRICS_ZYMU_NATIVE_BACKEND != null;
    }

    public static boolean musicPlayPause() {
        return LYRICS_ZYMU_BACKEND != null ? LYRICS_ZYMU_BACKEND.playPause()
                : LYRICS_ZYMU_NATIVE_BACKEND != null && LYRICS_ZYMU_NATIVE_BACKEND.playPause();
    }

    public static boolean musicNext() {
        return LYRICS_ZYMU_BACKEND != null ? LYRICS_ZYMU_BACKEND.next()
                : LYRICS_ZYMU_NATIVE_BACKEND != null && LYRICS_ZYMU_NATIVE_BACKEND.next();
    }

    public static boolean musicPrevious() {
        return LYRICS_ZYMU_BACKEND != null ? LYRICS_ZYMU_BACKEND.previous()
                : LYRICS_ZYMU_NATIVE_BACKEND != null && LYRICS_ZYMU_NATIVE_BACKEND.previous();
    }

    public static boolean musicSeek(long positionMs) {
        return LYRICS_ZYMU_BACKEND != null ? LYRICS_ZYMU_BACKEND.seek(positionMs)
                : LYRICS_ZYMU_NATIVE_BACKEND != null && LYRICS_ZYMU_NATIVE_BACKEND.seek(positionMs);
    }
    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        // Import LyricsZymu's legacy settings into Nebula's single config owner.
        Dev.lyricszymu.config.ConfigManager.load();
        dev.nebula.client.music.LyricsZymuRuntimeBackend lyricsZymuBackend =
                dev.nebula.client.music.LyricsZymuRuntimeBackend.createIfPresent();
        if (lyricsZymuBackend != null && installMusicBackend(lyricsZymuBackend)) {
            LYRICS_ZYMU_BACKEND = lyricsZymuBackend;
            LOGGER.info("LyricsZymu MediaManager bridge detected; using its existing playback runtime");
        } else {
            dev.nebula.client.music.LyricsZymuNativePlayerBackend nativeBackend =
                    new dev.nebula.client.music.LyricsZymuNativePlayerBackend();
            if (installMusicBackend(nativeBackend)) {
                LYRICS_ZYMU_NATIVE_BACKEND = nativeBackend;
                LOGGER.info("LyricsZymu NativeAudioPlayer bridge initialized; using the migrated single playback engine");
            }
        }
        // Queue and playlists belong to the migrated NativeAudioPlayer, not MediaManager.
        LYRICS_ZYMU_COLLECTIONS = dev.nebula.client.music.LyricsZymuCollectionsBackend
                .createIfPresent(NebulaClient.class.getClassLoader());
        MUSIC_RUNTIME.initialize();
        PremiumLicense.initialize();

        NebulaKeybinds.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();
        CustomSkyAssets.initialize();
        CyberspaceRenderer.initialize();
        CyberspaceSkyRenderer.initialize();
        CyberspaceAtmosphereRenderer.initialize();
        OreScannerRenderer.initialize();
        dev.nebula.client.music.lyrics.WorldSpaceLyricsRenderer.initialize();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            MUSIC_RUNTIME.shutdown();
            LYRICS_ZYMU_BACKEND = null;
            LYRICS_ZYMU_NATIVE_BACKEND = null;
            LYRICS_ZYMU_COLLECTIONS = null;
            if (LYRICS_ZYMU_CATALOG != null) LYRICS_ZYMU_CATALOG.close();
            if (LYRICS_ZYMU_LOCAL_CATALOG != null) LYRICS_ZYMU_LOCAL_CATALOG.close();
            if (LYRICS_ZYMU_SPOTIFY != null) LYRICS_ZYMU_SPOTIFY.close();
            LYRICS_ZYMU_CATALOG = null;
            LYRICS_ZYMU_LOCAL_CATALOG = null;
            LYRICS_ZYMU_SPOTIFY = null;
            MUSIC_CATALOG.clear();
            LOCAL_MUSIC_CATALOG.clear();
            SPOTIFY_CATALOG.clear();
            MUSIC_SNAPSHOT.clear();
            MUSIC_ARTWORK.clear();
            MUSIC_COLLECTIONS.clear();
            dev.nebula.client.music.MusicArtworkTextureCache.close(client);
            dev.nebula.client.music.CatalogArtworkTextureCache.close(client);
            CustomSkyTextureCache.close(client);
            dev.nebula.client.visual.sky.CustomSkyPreview.close();
            CustomSkyRenderer.close();
            OreScannerRenderer.close();
        });

        boolean[] firstOptionsSync = {false};
        boolean[] spotifyBackendDiscoveryAttempted = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!spotifyBackendDiscoveryAttempted[0]) {
                spotifyBackendDiscoveryAttempted[0] = true;
                dev.nebula.client.music.ClientThreadDispatcher dispatcher =
                        new dev.nebula.client.music.ClientThreadDispatcher(client::execute, client::isSameThread);
                LYRICS_ZYMU_SPOTIFY = dev.nebula.client.music.LyricsZymuSpotifyBackend.createIfPresent(
                        NebulaClient.class.getClassLoader(), dispatcher, SPOTIFY_CATALOG);
                if (LYRICS_ZYMU_SPOTIFY != null) {
                    LOGGER.info("LyricsZymu Spotify bridge detected");
                }
            }
            if (lyricsZymuBackend != null) {
                lyricsZymuBackend.tick();
            } else if (LYRICS_ZYMU_NATIVE_BACKEND != null) {
                LYRICS_ZYMU_NATIVE_BACKEND.tick();
            }
            if (LYRICS_ZYMU_COLLECTIONS != null) {
                LYRICS_ZYMU_COLLECTIONS.tick();
            }
            if (LYRICS_ZYMU_CATALOG == null || LYRICS_ZYMU_LOCAL_CATALOG == null) {
                dev.nebula.client.music.ClientThreadDispatcher dispatcher =
                        new dev.nebula.client.music.ClientThreadDispatcher(client::execute, client::isSameThread);
                ClassLoader loader = NebulaClient.class.getClassLoader();
                if (LYRICS_ZYMU_CATALOG == null) {
                    LYRICS_ZYMU_CATALOG = dev.nebula.client.music.LyricsZymuCatalogBackend.createIfPresent(
                            loader, dispatcher, MUSIC_CATALOG);
                }
                if (LYRICS_ZYMU_LOCAL_CATALOG == null) {
                    LYRICS_ZYMU_LOCAL_CATALOG = dev.nebula.client.music.LyricsZymuCatalogBackend.createLocalIfPresent(
                            loader, dispatcher, LOCAL_MUSIC_CATALOG);
                }
            }
            if (!firstOptionsSync[0] && client.options != null) {
                PerformancePage.applyDistances(NebulaConfig.get());
                firstOptionsSync[0] = true;
            }
            boolean pressed = false;
            // Drain every queued press so that a press made while a screen was open
            // can never re-open the menu afterwards.
            while (NebulaKeybinds.open().consumeClick()) {
                pressed = true;
            }
            if (pressed && client.screen == null && client.player != null) {
                client.setScreen(new NebulaScreen(UiMode.IN_GAME, null));
            }
        });
        LOGGER.info("Nebula Client initialised");
    }
}
