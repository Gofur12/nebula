package dev.nebula.client.music;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.PlaylistSnapshot;
import dev.nebula.client.music.model.QueueSnapshot;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only reflection adapter for LyricsZymu's existing NativeAudioPlayer and PlaylistManager.
 * It copies their current state and never creates a second queue or playlist store.
 */
public final class LyricsZymuCollectionsBackend {
    private static final String PLAYER = "Dev.lyricszymu.media.NativeAudioPlayer";
    private static final String PLAYLISTS = "Dev.lyricszymu.media.PlaylistManager";

    private final Object player;
    private final Object playlists;
    private final Method queue;
    private final Method queueIndex;
    private final Method repeatMode;
    private final Method shuffle;
    private final Method playlistList;
    private final Method selectedPlaylistId;
    private final Method activePlaylistId;
    private final Method playQueueIndex;
    private final Method removeQueueIndex;
    private final Method clearQueue;
    private final Method cycleRepeatMode;
    private final Method toggleShuffle;
    private final Method enqueue;
    private final Method selectPlaylist;
    private final Method playPlaylist;
    private final Method createPlaylist;
    private final Method deletePlaylist;
    private final Method addCurrentTrack;
    private final Method removePlaylistTrack;
    private int tickCounter;

    private LyricsZymuCollectionsBackend(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> playerType = Class.forName(PLAYER, false, loader);
        Class<?> playlistType = Class.forName(PLAYLISTS, false, loader);
        this.player = playerType.getMethod("get").invoke(null);
        this.playlists = playlistType.getMethod("get").invoke(null);
        this.queue = playerType.getMethod("queue");
        this.queueIndex = playerType.getMethod("queueIndex");
        this.repeatMode = playerType.getMethod("repeatMode");
        this.shuffle = playerType.getMethod("shuffle");
        this.playlistList = playlistType.getMethod("playlists");
        this.selectedPlaylistId = playlistType.getMethod("selectedPlaylistId");
        this.activePlaylistId = playlistType.getMethod("activePlaylistId");
        this.playQueueIndex = playerType.getMethod("playQueueIndex", int.class);
        this.removeQueueIndex = playerType.getMethod("removeQueueIndex", int.class);
        this.clearQueue = playerType.getMethod("clearQueue");
        this.cycleRepeatMode = playerType.getMethod("cycleRepeatMode");
        this.toggleShuffle = playerType.getMethod("toggleShuffle");
        Class<?> nativeTrackType = Class.forName("Dev.lyricszymu.media.NativeAudioPlayer$NativeTrack", false, loader);
        this.enqueue = playerType.getMethod("enqueue", nativeTrackType);
        this.selectPlaylist = playlistType.getMethod("selectPlaylist", String.class);
        this.playPlaylist = playlistType.getMethod("playPlaylist", String.class, int.class);
        this.createPlaylist = playlistType.getMethod("createPlaylist", String.class);
        this.deletePlaylist = playlistType.getMethod("deletePlaylist", String.class);
        this.addCurrentTrack = playlistType.getMethod("addCurrentTrack", String.class);
        this.removePlaylistTrack = playlistType.getMethod("removeTrack", String.class, int.class);
    }

    public static LyricsZymuCollectionsBackend createIfPresent(ClassLoader loader) {
        try {
            return new LyricsZymuCollectionsBackend(loader);
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (LinkageError missingDependency) {
            NebulaClient.LOGGER.warn("LyricsZymu LyricsZymuCollectionsBackend could not load because a runtime dependency is missing or incompatible", missingDependency);
            return null;
        } catch (ReflectiveOperationException incompatible) {
            NebulaClient.LOGGER.warn("LyricsZymu collection APIs are incompatible with the Nebula adapter", incompatible);
            return null;
        }
    }

    /** Called on the client tick; all published values are immutable display snapshots. */
    public void tick() {
        // Playlist metadata is disk-backed in the source mod; sample at 2 Hz instead of
        // copying the whole library on every render tick (important on Android).
        if (++tickCounter % 10 != 0) return;
        try {
            List<CatalogItem> queueItems = mapTracks(queue.invoke(player));
            int index = number(queueIndex.invoke(player), -1);
            index = queueItems.isEmpty() ? -1 : Math.max(-1, Math.min(queueItems.size() - 1, index));
            int repeat = Math.max(0, Math.min(2, number(repeatMode.invoke(player), 0)));
            boolean shuffled = Boolean.TRUE.equals(shuffle.invoke(player));
            QueueSnapshot queueSnapshot = new QueueSnapshot(queueItems, index, repeat, shuffled);

            List<PlaylistSnapshot> playlistItems = new ArrayList<>();
            Object rawPlaylists = playlistList.invoke(playlists);
            if (rawPlaylists instanceof Iterable<?> iterable) {
                for (Object source : iterable) {
                    if (source == null) continue;
                    String id = stringField(source, "id");
                    String name = stringField(source, "name");
                    long createdAt = longField(source, "createdAt", 0L);
                    List<CatalogItem> tracks = mapTracks(field(source, "tracks"));
                    playlistItems.add(new PlaylistSnapshot(id, name, createdAt, tracks));
                }
            }

            NebulaClient.publishMusicCollections(queueSnapshot, playlistItems,
                    stringValue(selectedPlaylistId.invoke(playlists)),
                    stringValue(activePlaylistId.invoke(playlists)));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu collection snapshot update failed", failure);
        }
    }

    /** Start an existing queue entry through LyricsZymu's player. */
    public boolean playQueueIndex(int index) {
        return invoke(playQueueIndex, player, index);
    }

    public boolean removeQueueIndex(int index) {
        return invoke(removeQueueIndex, player, index);
    }

    public boolean clearQueue() {
        return invoke(clearQueue, player);
    }

    public boolean cycleRepeatMode() {
        return invoke(cycleRepeatMode, player);
    }

    public boolean toggleShuffle() {
        return invoke(toggleShuffle, player);
    }

    /** Append an existing source queue item; never constructs a second track/player. */
    public boolean enqueue(int index) {
        try {
            Object raw = queue.invoke(player);
            if (!(raw instanceof List<?> items) || index < 0 || index >= items.size()) return false;
            Object track = items.get(index);
            if (track == null) return false;
            enqueue.invoke(player, track);
            tickCounter = 9;
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            logActionFailure("enqueue", failure);
            return false;
        }
    }

    public boolean selectPlaylist(String id) {
        String playlistId = safe(id);
        if (playlistId.isBlank() || !containsPlaylist(playlistId)) return false;
        return invoke(selectPlaylist, playlists, playlistId);
    }

    public boolean playPlaylist(String id) {
        String playlistId = safe(id);
        if (playlistId.isBlank()) return false;
        try {
            Object raw = playlistList.invoke(playlists);
            if (!(raw instanceof Iterable<?> iterable)) return false;
            for (Object playlist : iterable) {
                if (playlist == null || !playlistId.equals(stringField(playlist, "id"))) continue;
                Object rawTracks = field(playlist, "tracks");
                return rawTracks instanceof List<?> tracks && !tracks.isEmpty()
                        && invoke(playPlaylist, playlists, playlistId, 0);
            }
            return false;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            logActionFailure("playPlaylist", failure);
            return false;
        }
    }

    public boolean createPlaylist(String name) {
        return invoke(createPlaylist, playlists, safe(name));
    }

    public boolean deletePlaylist(String id) {
        String playlistId = safe(id);
        if (playlistId.isBlank() || !containsPlaylist(playlistId)) return false;
        return invoke(deletePlaylist, playlists, playlistId);
    }

    public boolean addCurrentTrackToPlaylist(String id) {
        String playlistId = safe(id);
        if (playlistId.isBlank() || !containsPlaylist(playlistId)) return false;
        return invoke(addCurrentTrack, playlists, playlistId);
    }

    private boolean containsPlaylist(String id) {
        try {
            Object raw = playlistList.invoke(playlists);
            if (!(raw instanceof Iterable<?> iterable)) return false;
            for (Object playlist : iterable) {
                if (playlist != null && id.equals(stringField(playlist, "id"))) return true;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            logActionFailure("containsPlaylist", failure);
        }
        return false;
    }

    public boolean removePlaylistTrack(String id, int index) {
        String playlistId = safe(id);
        if (playlistId.isBlank() || index < 0) return false;
        try {
            Object raw = playlistList.invoke(playlists);
            if (!(raw instanceof Iterable<?> iterable)) return false;
            for (Object playlist : iterable) {
                if (playlist == null || !playlistId.equals(stringField(playlist, "id"))) continue;
                Object rawTracks = field(playlist, "tracks");
                return rawTracks instanceof List<?> tracks && index < tracks.size()
                        && invoke(removePlaylistTrack, playlists, playlistId, index);
            }
            return false;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            logActionFailure("removePlaylistTrack", failure);
            return false;
        }
    }

    private boolean invoke(Method method, Object target, Object... args) {
        try {
            Object result = method.invoke(target, args);
            if (Boolean.FALSE.equals(result)) return false;
            if (result == null && method.getReturnType() != void.class) return false;
            tickCounter = 9;
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            logActionFailure(method.getName(), failure);
            return false;
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static void logActionFailure(String action, Throwable failure) {
        NebulaClient.LOGGER.debug("LyricsZymu collection action failed: " + action, failure);
    }

    private static List<CatalogItem> mapTracks(Object source) throws ReflectiveOperationException {
        if (!(source instanceof Iterable<?> iterable)) return List.of();
        List<CatalogItem> result = new ArrayList<>();
        for (Object track : iterable) {
            if (track == null) continue;
            String platform = stringField(track, "platform");
            String id = stringField(track, "id");
            String title = stringField(track, "title");
            String artist = stringField(track, "artist");
            String album = stringField(track, "album");
            String subtitle = album.isBlank() ? artist
                    : artist.isBlank() ? album : artist + " · " + album;
            String cover = stringField(track, "coverUrl");
            String external = stringField(track, "externalUrl");
            String providerId = stringField(track, "spotifyUri");
            if (providerId.isBlank()) providerId = stringField(track, "ytVideoId");
            result.add(new CatalogItem(platform, id, CatalogItem.Type.TRACK, title, subtitle,
                    longField(track, "durationMs", 0L), cover, external, providerId,
                    Boolean.TRUE.equals(field(track, "preview"))));
        }
        return List.copyOf(result);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        return target.getClass().getField(name).get(target);
    }

    private static String stringField(Object target, String name) throws ReflectiveOperationException {
        return stringValue(field(target, name));
    }

    private static String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private static long longField(Object target, String name, long fallback) throws ReflectiveOperationException {
        Object value = field(target, name);
        return value instanceof Number number ? number.longValue() : fallback;
    }

    private static int number(Object value, int fallback) {
        return value instanceof Number number ? number.intValue() : fallback;
    }
}
