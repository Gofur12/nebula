package dev.nebula.client.music;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.model.CatalogItem;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Optional reflection adapter to LyricsZymu's existing NativeMusicHub.
 * Search, result resolution and playback remain owned by that source runtime.
 */
public final class LyricsZymuCatalogBackend {
    private static final String HUB = "Dev.lyricszymu.media.NativeMusicHub";
    private static final String TRACK = "Dev.lyricszymu.media.NativeAudioPlayer$NativeTrack";

    private final Object channel;
    private final Method search;
    private final Method tracks;
    private final Method play;
    private final Object player;
    private final Method enqueue;
    private final Method loading;
    private final Method loadingMore;
    private final Method status;
    private final Method hasMore;
    private final Method loadMore;
    private final ClientThreadDispatcher dispatcher;
    private final CatalogSnapshotStore snapshots;
    private final AtomicLong requestSequence = new AtomicLong();
    private volatile boolean closed;

    @SuppressWarnings({"unchecked", "rawtypes"})
    private LyricsZymuCatalogBackend(ClassLoader loader, String channelName,
                                     ClientThreadDispatcher dispatcher, CatalogSnapshotStore snapshots)
            throws ReflectiveOperationException {
        String hubClassName = "LOCAL".equals(channelName)
                ? "Dev.lyricszymu.media.LocalMusicLibrary" : HUB;
        Class<?> hubType = Class.forName(hubClassName, false, loader);
        Class<?> channelType = Class.forName(hubClassName + "$Channel", false, loader);
        Class<?> trackType = Class.forName(TRACK, false, loader);
        this.channel = Enum.valueOf((Class<? extends Enum>) channelType.asSubclass(Enum.class), channelName);
        this.search = hubType.getMethod("search", channelType, String.class, Runnable.class);
        this.tracks = hubType.getMethod("tracks", channelType);
        this.play = hubType.getMethod("play", trackType, channelType);
        Class<?> playerType = Class.forName("Dev.lyricszymu.media.NativeAudioPlayer", false, loader);
        this.player = playerType.getMethod("get").invoke(null);
        this.enqueue = playerType.getMethod("enqueue", trackType);
        this.loading = hubType.getMethod("loading");
        this.loadingMore = hubType.getMethod("loadingMore", channelType);
        this.status = hubType.getMethod("status");
        this.hasMore = hubType.getMethod("hasMore", channelType);
        this.loadMore = hubType.getMethod("loadMore", channelType, Runnable.class);
        this.dispatcher = dispatcher;
        this.snapshots = snapshots;
    }

    public static LyricsZymuCatalogBackend createIfPresent(ClassLoader loader,
                                                            ClientThreadDispatcher dispatcher,
                                                            CatalogSnapshotStore snapshots) {
        return createForChannel(loader, "YTMUSIC", dispatcher, snapshots);
    }

    /** Creates a second read adapter for the source-owned local-files channel. */
    public static LyricsZymuCatalogBackend createLocalIfPresent(ClassLoader loader,
                                                                 ClientThreadDispatcher dispatcher,
                                                                 CatalogSnapshotStore snapshots) {
        return createForChannel(loader, "LOCAL", dispatcher, snapshots);
    }

    private static LyricsZymuCatalogBackend createForChannel(ClassLoader loader, String channelName,
                                                              ClientThreadDispatcher dispatcher,
                                                              CatalogSnapshotStore snapshots) {
        try {
            return new LyricsZymuCatalogBackend(loader, channelName, dispatcher, snapshots);
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (LinkageError missingDependency) {
            NebulaClient.LOGGER.warn("LyricsZymu LyricsZymuCatalogBackend could not load because a runtime dependency is missing or incompatible", missingDependency);
            return null;
        } catch (ReflectiveOperationException incompatible) {
            NebulaClient.LOGGER.warn("LyricsZymu " + channelName + " catalog APIs are incompatible with the Nebula adapter", incompatible);
            return null;
        }
    }

    public synchronized void search(String query) {
        if (closed) return;
        String normalized = query == null ? "" : query.trim();
        long request = requestSequence.incrementAndGet();
        snapshots.begin(normalized);
        try {
            search.invoke(null, channel, normalized, dispatcher.wrap(() -> publishIfCurrent(request, normalized)));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            if (!closed && request == requestSequence.get()) {
                snapshots.fail(normalized, "Search could not start: " + message(failure));
            }
            NebulaClient.LOGGER.debug("LyricsZymu YouTube Music search failed to start", failure);
        }
    }

    public synchronized void loadMore() {
        if (closed || !snapshots.current().hasMore()
                || Boolean.TRUE.equals(call(loading, null))
                || Boolean.TRUE.equals(call(loadingMore, null, channel))) return;
        long request = requestSequence.get();
        String query = snapshots.current().query();
        try {
            loadMore.invoke(null, channel, dispatcher.wrap(() -> publishIfCurrent(request, query)));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu YouTube Music load-more failed", failure);
        }
    }

    /** Add a catalog result to LyricsZymu's existing queue without replacing the current track. */
    public synchronized boolean enqueue(int resultIndex) {
        if (closed || resultIndex < 0) return false;
        try {
            Object raw = tracks.invoke(null, channel);
            if (!(raw instanceof List<?> results) || resultIndex >= results.size()) return false;
            Object track = results.get(resultIndex);
            if (track == null) return false;
            enqueue.invoke(player, track);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu catalog queue command failed", failure);
            return false;
        }
    }

    public synchronized boolean play(int resultIndex) {
        if (closed || resultIndex < 0) return false;
        try {
            Object raw = tracks.invoke(null, channel);
            if (!(raw instanceof List<?> results) || resultIndex >= results.size()) return false;
            Object track = results.get(resultIndex);
            if (track == null) return false;
            play.invoke(null, track, channel);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu YouTube Music playback command failed", failure);
            return false;
        }
    }


    /** Download a YouTube Music result using the original LyricsZymu download pipeline. */
    public synchronized boolean download(int resultIndex) {
        if (closed || resultIndex < 0) return false;
        try {
            Object raw = tracks.invoke(null, channel);
            if (!(raw instanceof List<?> resultTracks) || resultIndex >= resultTracks.size()) return false;
            Object track = resultTracks.get(resultIndex);
            if (track == null) return false;
            Class<?> downloader = Class.forName("Dev.lyricszymu.media.LyricsZymuDownloader",
                    false, track.getClass().getClassLoader());
            downloader.getMethod("download", track.getClass()).invoke(null, track);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu download command failed", failure);
            return false;
        }
    }

    /** True when the selected result is already available in the LyricsZymu download folder. */
    public synchronized boolean isDownloaded(int resultIndex) {
        if (closed || resultIndex < 0) return false;
        try {
            Object raw = tracks.invoke(null, channel);
            if (!(raw instanceof List<?> resultTracks) || resultIndex >= resultTracks.size()) return false;
            Object track = resultTracks.get(resultIndex);
            if (track == null) return false;
            Class<?> downloader = Class.forName("Dev.lyricszymu.media.LyricsZymuDownloader",
                    false, track.getClass().getClassLoader());
            return Boolean.TRUE.equals(downloader.getMethod("isDownloaded", track.getClass()).invoke(null, track));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu download status unavailable", failure);
            return false;
        }
    }


    public synchronized boolean isDownloading(int resultIndex) {
        return downloadState(resultIndex, "isDownloading", Boolean.class);
    }

    public synchronized int downloadProgress(int resultIndex) {
        Number value = downloadState(resultIndex, "progress", Number.class);
        return value == null ? 0 : Math.max(0, Math.min(100, Math.round(value.floatValue() * 100.0f)));
    }

    private synchronized <T> T downloadState(int resultIndex, String methodName, Class<T> resultType) {
        if (closed || resultIndex < 0) return null;
        try {
            Object raw = tracks.invoke(null, channel);
            if (!(raw instanceof List<?> resultTracks) || resultIndex >= resultTracks.size()) return null;
            Object track = resultTracks.get(resultIndex);
            if (track == null) return null;
            Class<?> downloader = Class.forName("Dev.lyricszymu.media.LyricsZymuDownloader",
                    false, track.getClass().getClassLoader());
            Object value = downloader.getMethod(methodName, track.getClass()).invoke(null, track);
            return resultType.isInstance(value) ? resultType.cast(value) : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu download progress unavailable", failure);
            return null;
        }
    }

    public synchronized void close() {
        closed = true;
        requestSequence.incrementAndGet();
        snapshots.clear();
    }

    private synchronized void publishIfCurrent(long request, String query) {
        if (closed || request != requestSequence.get()) return;
        try {
            Object raw = tracks.invoke(null, channel);
            List<CatalogItem> items = copyTracks(raw);
            String currentStatus = String.valueOf(status.invoke(null));
            boolean more = Boolean.TRUE.equals(hasMore.invoke(null, channel));
            snapshots.publish(query, items, more, currentStatus);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            if (!closed && request == requestSequence.get()) {
                snapshots.fail(query, "Could not read search results: " + message(failure));
            }
            NebulaClient.LOGGER.debug("LyricsZymu YouTube Music results could not be copied", failure);
        }
    }

    private static List<CatalogItem> copyTracks(Object raw) throws ReflectiveOperationException {
        if (!(raw instanceof Iterable<?> iterable)) return List.of();
        List<CatalogItem> result = new ArrayList<>();
        for (Object track : iterable) {
            if (track == null) continue;
            String platform = field(track, "platform");
            String id = field(track, "id");
            String title = field(track, "title");
            String artist = field(track, "artist");
            String album = field(track, "album");
            String subtitle = album.isBlank() ? artist
                    : artist.isBlank() ? album : artist + " · " + album;
            String cover = field(track, "coverUrl");
            String external = field(track, "externalUrl");
            String providerId = field(track, "ytVideoId");
            if (providerId.isBlank()) providerId = field(track, "spotifyUri");
            Object duration = track.getClass().getField("durationMs").get(track);
            Object preview = track.getClass().getField("preview").get(track);
            result.add(new CatalogItem(platform, id, CatalogItem.Type.TRACK, title, subtitle,
                    duration instanceof Number number ? number.longValue() : 0L,
                    cover, external, providerId, Boolean.TRUE.equals(preview)));
        }
        return List.copyOf(result);
    }

    private static String field(Object target, String name) throws ReflectiveOperationException {
        Object value = target.getClass().getField(name).get(target);
        return value == null ? "" : value.toString();
    }

    private static Object call(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static String message(Throwable failure) {
        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }
}
