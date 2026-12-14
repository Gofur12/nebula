package dev.nebula.client.music;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.model.CatalogItem;
import Dev.lyricszymu.media.LyricsZymuDownloader;
import Dev.lyricszymu.media.NativeAudioPlayer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional adapter to LyricsZymu's existing SpotifyWeb session.
 *
 * <p>OAuth tokens, search, Spotify API calls and playback remain source-owned.
 * Nebula only copies result metadata and forwards user commands.</p>
 */
public final class LyricsZymuSpotifyBackend implements AutoCloseable {
    private static final String SPOTIFY = "Dev.lyricszymu.media.SpotifyWeb";

    private final Method clientId;
    private final Method setClientId;
    private final Method connected;
    private final Method state;
    private final Method error;
    private final Method uiMessage;
    private final Method login;
    private final Method search;
    private final Method items;
    private final Method playItem;
    private final Method queueItem;
    private final ClientThreadDispatcher dispatcher;
    private final CatalogSnapshotStore snapshots;
    private final CatalogRequestGate requestGate = new CatalogRequestGate();
    private volatile boolean closed;

    private LyricsZymuSpotifyBackend(ClassLoader loader, ClientThreadDispatcher dispatcher,
                                     CatalogSnapshotStore snapshots) throws ReflectiveOperationException {
        Class<?> type = Class.forName(SPOTIFY, false, loader);
        this.clientId = type.getMethod("clientId");
        this.setClientId = type.getMethod("setClientId", String.class);
        this.connected = type.getMethod("connected");
        this.state = type.getMethod("state");
        this.error = type.getMethod("error");
        this.uiMessage = type.getMethod("uiMessage");
        this.login = type.getMethod("login");
        this.search = type.getMethod("search", String.class, Runnable.class);
        this.items = type.getMethod("items");
        Class<?> itemType = Class.forName(SPOTIFY + "$Item", false, loader);
        this.playItem = type.getMethod("playItem", itemType, Runnable.class);
        this.queueItem = type.getMethod("queueItem", itemType, Runnable.class);
        this.dispatcher = dispatcher;
        this.snapshots = snapshots;
    }

    public static LyricsZymuSpotifyBackend createIfPresent(ClassLoader loader,
                                                            ClientThreadDispatcher dispatcher,
                                                            CatalogSnapshotStore snapshots) {
        try {
            return new LyricsZymuSpotifyBackend(loader, dispatcher, snapshots);
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (ReflectiveOperationException incompatible) {
            NebulaClient.LOGGER.warn("LyricsZymu Spotify APIs are incompatible with the Nebula adapter", incompatible);
            return null;
        }
    }

    public String clientId() {
        return string(call(clientId));
    }

    public String state() {
        return string(call(state));
    }

    public String error() {
        return string(call(error));
    }

    public String message() {
        String status = string(call(uiMessage));
        return status.isBlank() ? error() : status;
    }

    public boolean connected() {
        return Boolean.TRUE.equals(call(connected));
    }

    /** Client ID is public application configuration; the source persists it in its own config. */
    public synchronized boolean connect(String value) {
        if (closed || value == null || value.isBlank()) return false;
        // A new login can replace the active account/session. Invalidate any
        // in-flight search before changing credentials so its callback cannot
        // republish results from the previous Spotify session.
        requestGate.invalidate();
        snapshots.clear();
        try {
            setClientId.invoke(null, value.trim());
            login.invoke(null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify login could not start", failure);
            return false;
        }
    }

    public synchronized void search(String query) {
        if (closed) return;
        String normalized = query == null ? "" : query.trim();
        long request = requestGate.begin();
        if (normalized.isEmpty()) {
            // SpotifyWeb keeps its previous static result list when an empty
            // query is submitted. Never republish those stale items into Nebula.
            snapshots.publish("", List.of(), false, "Ketik judul lagu, artis, atau playlist.");
            return;
        }
        if (!connected()) {
            snapshots.fail(normalized, "Spotify account is not connected. Reconnect and try again.");
            return;
        }
        snapshots.begin(normalized);
        try {
            search.invoke(null, normalized,
                    dispatcher.wrap(() -> publishIfCurrent(request, normalized)));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            snapshots.fail(normalized, "Spotify search could not start: " + message(failure));
            NebulaClient.LOGGER.debug("LyricsZymu Spotify search failed to start", failure);
        }
    }

    public synchronized boolean play(int index) {
        if (closed || index < 0) return false;
        try {
            Object raw = items.invoke(null);
            if (!(raw instanceof List<?> results) || index >= results.size()) return false;
            Object item = results.get(index);
            if (item == null) return false;
            playItem.invoke(null, item, (Object) null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify playback command failed", failure);
            return false;
        }
    }

    /** Add a Spotify track to Spotify's remote device queue; it is not a local-player queue entry. */
    public synchronized boolean enqueue(int index) {
        if (closed || index < 0 || !connected()) return false;
        try {
            Object raw = items.invoke(null);
            if (!(raw instanceof List<?> results) || index >= results.size()) return false;
            Object item = results.get(index);
            if (item == null) return false;
            queueItem.invoke(null, item, (Object) null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify queue command failed", failure);
            return false;
        }
    }


    /** Download a Spotify search result through the original LyricsZymu resolver and downloader. */
    public synchronized boolean download(int index) {
        NativeAudioPlayer.NativeTrack track = nativeTrack(index);
        if (track == null) return false;
        try {
            LyricsZymuDownloader.download(track);
            return true;
        } catch (RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify download command failed", failure);
            return false;
        }
    }

    public synchronized boolean isDownloaded(int index) {
        NativeAudioPlayer.NativeTrack track = nativeTrack(index);
        if (track == null) return false;
        try {
            LyricsZymuDownloader.warmIndexAsync();
            return LyricsZymuDownloader.isDownloaded(track);
        } catch (RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify download status unavailable", failure);
            return false;
        }
    }

    private NativeAudioPlayer.NativeTrack nativeTrack(int index) {
        if (closed || index < 0) return null;
        try {
            Object raw = items.invoke(null);
            if (!(raw instanceof List<?> results) || index >= results.size()) return null;
            Object item = results.get(index);
            if (item == null || !"track".equalsIgnoreCase(field(item, "type"))) return null;
            String uri = field(item, "uri");
            String title = field(item, "title");
            String artist = field(item, "subtitle");
            if (title.isBlank()) return null;
            Object duration = item.getClass().getField("durationMs").get(item);
            long durationMs = duration instanceof Number number ? number.longValue() : 0L;
            return new NativeAudioPlayer.NativeTrack(field(item, "id"), "Spotify", title, artist, "",
                    durationMs, "", null, "", uri, uri, "", false);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu Spotify result could not be adapted for download", failure);
            return null;
        }
    }


    public synchronized boolean isDownloading(int index) {
        NativeAudioPlayer.NativeTrack track = nativeTrack(index);
        return track != null && LyricsZymuDownloader.isDownloading(track);
    }

    public synchronized int downloadProgress(int index) {
        NativeAudioPlayer.NativeTrack track = nativeTrack(index);
        return track == null ? 0 : Math.max(0, Math.min(100,
                Math.round(LyricsZymuDownloader.progress(track) * 100.0f)));
    }

    @Override
    public synchronized void close() {
        closed = true;
        requestGate.invalidate();
        snapshots.clear();
    }

    private synchronized void publishIfCurrent(long request, String query) {
        if (closed || !requestGate.isCurrent(request)) return;
        try {
            Object raw = items.invoke(null);
            List<CatalogItem> copied = copyItems(raw);
            String statusText = message();
            if (statusText.isBlank()) {
                statusText = copied.isEmpty() ? "No Spotify results" : "Loaded " + copied.size() + " Spotify results";
            }
            snapshots.publish(query, copied, false, statusText);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            if (!closed && requestGate.isCurrent(request)) {
                snapshots.fail(query, "Spotify results could not be read: " + message(failure));
            }
            NebulaClient.LOGGER.debug("LyricsZymu Spotify results could not be copied", failure);
        }
    }

    private static List<CatalogItem> copyItems(Object raw) throws ReflectiveOperationException {
        if (!(raw instanceof Iterable<?> iterable)) return List.of();
        List<CatalogItem> result = new ArrayList<>();
        for (Object source : iterable) {
            if (source == null) continue;
            String type = field(source, "type").toLowerCase(java.util.Locale.ROOT);
            CatalogItem.Type itemType = switch (type) {
                case "track" -> CatalogItem.Type.TRACK;
                case "playlist" -> CatalogItem.Type.PLAYLIST;
                case "album" -> CatalogItem.Type.ALBUM;
                default -> CatalogItem.Type.OTHER;
            };
            Object duration = source.getClass().getField("durationMs").get(source);
            result.add(new CatalogItem("Spotify", field(source, "id"), itemType,
                    field(source, "title"), field(source, "subtitle"),
                    duration instanceof Number number ? number.longValue() : 0L,
                    "", field(source, "uri"), field(source, "uri"), false));
        }
        return List.copyOf(result);
    }

    private static String field(Object target, String name) throws ReflectiveOperationException {
        Object value = target.getClass().getField(name).get(target);
        return value == null ? "" : value.toString();
    }

    private Object call(Method method) {
        try {
            return method.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    private static String string(Object value) {
        return value == null ? "" : value.toString();
    }

    private static String message(Throwable failure) {
        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }
}
