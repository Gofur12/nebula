package dev.nebula.client.music;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Persistent native music playlists shared by the YouTube Music and Spotify adapters.
 *
 * The store contains catalog metadata only; playback remains owned by the provider/player.
 * Disk I/O is serialized on a daemon worker so playlist operations never block the render thread.
 */
public final class MusicPlaylistStore implements AutoCloseable {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final int MAX_PLAYLISTS = 100;
    private static final int MAX_TRACKS_PER_PLAYLIST = 2_000;
    private final Object lock = new Object();
    private final Path file = FabricLoader.getInstance().getConfigDir()
            .resolve("nebulaclient").resolve("music-playlists.json");
    private final ExecutorService io = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Music-PlaylistIO");
        thread.setDaemon(true);
        return thread;
    });
    private final ArrayList<PlaylistData> playlists = new ArrayList<>();
    private volatile List<Playlist> snapshot = List.of();
    private volatile boolean loaded;
    private volatile boolean closed;
    private volatile String selectedId = "";

    public CompletableFuture<List<Playlist>> load() {
        if (loaded) return CompletableFuture.completedFuture(snapshot);
        return CompletableFuture.supplyAsync(() -> {
            synchronized (lock) {
                if (loaded) return snapshot;
                try {
                    if (Files.isRegularFile(file)) {
                        String json = Files.readString(file, StandardCharsets.UTF_8);
                        if (json.length() > 4 * 1024 * 1024) throw new IOException("Playlist file is too large.");
                        StoreData data = GSON.fromJson(json, StoreData.class);
                        if (data != null && data.playlists != null) {
                            Set<String> playlistIds = new HashSet<>();
                            for (PlaylistData playlist : data.playlists) {
                                if (playlist == null || playlists.size() >= MAX_PLAYLISTS) continue;
                                normalize(playlist);
                                // A malformed/hand-edited store must not make two playlists share
                                // an identity: selection, rename, and delete all address by ID.
                                while (!playlistIds.add(playlist.id)) {
                                    playlist.id = UUID.randomUUID().toString();
                                }
                                playlists.add(playlist);
                            }
                        }
                        selectedId = data == null || data.selectedId == null ? "" : data.selectedId;
                    }
                } catch (Exception error) {
                    playlists.clear();
                    selectedId = "";
                }
                loaded = true;
                rebuildSnapshot();
                return snapshot;
            }
        }, io);
    }

    public List<Playlist> snapshot() {
        return snapshot;
    }

    public String selectedId() {
        return selectedId;
    }

    public CompletableFuture<Playlist> create(String name) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                if (playlists.size() >= MAX_PLAYLISTS) throw new IllegalStateException("Playlist limit reached.");
                String clean = clean(name, 48);
                if (clean.isBlank()) clean = "Playlist " + (playlists.size() + 1);
                PlaylistData data = new PlaylistData();
                data.id = UUID.randomUUID().toString();
                data.name = clean;
                data.createdAt = System.currentTimeMillis();
                data.tracks = new ArrayList<>();
                playlists.add(data);
                selectedId = data.id;
                rebuildSnapshot();
                scheduleSave();
                return toSnapshot(data);
            }
        });
    }

    public CompletableFuture<Boolean> rename(String playlistId, String name) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                PlaylistData data = find(playlistId);
                String clean = clean(name, 48);
                if (data == null || clean.isBlank()) return false;
                data.name = clean;
                rebuildSnapshot();
                scheduleSave();
                return true;
            }
        });
    }

    public CompletableFuture<Boolean> delete(String playlistId) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                boolean removed = playlists.removeIf(item -> item.id.equals(playlistId));
                if (!removed) return false;
                if (selectedId.equals(playlistId)) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
                rebuildSnapshot();
                scheduleSave();
                return true;
            }
        });
    }

    public CompletableFuture<Boolean> select(String playlistId) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                if (find(playlistId) == null) return false;
                selectedId = playlistId;
                scheduleSave();
                return true;
            }
        });
    }

    public CompletableFuture<Boolean> addTrack(String playlistId, String provider, String trackId,
                                                String title, String artist, String album,
                                                long durationMs, String artworkUrl) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                PlaylistData playlist = find(playlistId);
                String source = clean(provider, 16).toLowerCase(Locale.ROOT);
                String id = clean(trackId, 160);
                String trackTitle = clean(title, 180);
                if (playlist == null || playlist.tracks.size() >= MAX_TRACKS_PER_PLAYLIST
                        || !validTrackId(source, id) || trackTitle.isBlank()) return false;
                for (TrackData existing : playlist.tracks) {
                    if (existing.provider.equals(source) && existing.trackId.equals(id)) return false;
                }
                TrackData track = new TrackData();
                track.provider = source;
                track.trackId = id;
                track.title = trackTitle;
                track.artist = clean(artist, 180);
                track.album = clean(album, 180);
                track.durationMs = Math.max(0L, Math.min(durationMs, 24L * 60L * 60L * 1000L));
                track.artworkUrl = safeArtwork(artworkUrl);
                playlist.tracks.add(track);
                rebuildSnapshot();
                scheduleSave();
                return true;
            }
        });
    }

    public CompletableFuture<Boolean> removeTrack(String playlistId, int index) {
        return load().thenApply(ignored -> {
            synchronized (lock) {
                PlaylistData playlist = find(playlistId);
                if (playlist == null || index < 0 || index >= playlist.tracks.size()) return false;
                playlist.tracks.remove(index);
                rebuildSnapshot();
                scheduleSave();
                return true;
            }
        });
    }

    private PlaylistData find(String id) {
        if (id == null) return null;
        for (PlaylistData playlist : playlists) if (id.equals(playlist.id)) return playlist;
        return null;
    }

    private void rebuildSnapshot() {
        ArrayList<Playlist> copy = new ArrayList<>(playlists.size());
        for (PlaylistData data : playlists) copy.add(toSnapshot(data));
        snapshot = Collections.unmodifiableList(copy);
        if (find(selectedId) == null) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
    }

    private static Playlist toSnapshot(PlaylistData data) {
        ArrayList<Track> tracks = new ArrayList<>(data.tracks.size());
        for (TrackData track : data.tracks) {
            tracks.add(new Track(track.provider, track.trackId, track.title, track.artist,
                    track.album, track.durationMs, track.artworkUrl));
        }
        return new Playlist(data.id, data.name, data.createdAt, List.copyOf(tracks));
    }

    private static void normalize(PlaylistData data) {
        data.id = clean(data.id, 64);
        if (data.id.isBlank()) data.id = UUID.randomUUID().toString();
        data.name = clean(data.name, 48);
        if (data.name.isBlank()) data.name = "Music Playlist";
        if (data.createdAt < 0L) data.createdAt = 0L;
        if (data.tracks == null) data.tracks = new ArrayList<>();
        data.tracks.removeIf(track -> track == null || track.trackId == null || track.title == null);
        if (data.tracks.size() > MAX_TRACKS_PER_PLAYLIST) {
            data.tracks.subList(MAX_TRACKS_PER_PLAYLIST, data.tracks.size()).clear();
        }
        for (TrackData track : data.tracks) {
            track.provider = clean(track.provider, 16).toLowerCase(Locale.ROOT);
            track.trackId = clean(track.trackId, 160);
            track.title = clean(track.title, 180);
            track.artist = clean(track.artist, 180);
            track.album = clean(track.album, 180);
            track.artworkUrl = safeArtwork(track.artworkUrl);
            track.durationMs = Math.max(0L, Math.min(track.durationMs,
                    24L * 60L * 60L * 1000L));
        }
        Set<String> trackKeys = new HashSet<>();
        data.tracks.removeIf(track -> {
            if (!validTrackId(track.provider, track.trackId) || track.title.isBlank()) return true;
            // Keep the first occurrence so imported legacy files cannot display duplicate rows.
            return !trackKeys.add(track.provider + ":" + track.trackId);
        });
    }

    private void scheduleSave() {
        if (closed) return;
        StoreData data = new StoreData();
        data.version = 1;
        data.selectedId = selectedId;
        data.playlists = new ArrayList<>();
        for (PlaylistData playlist : playlists) data.playlists.add(copy(playlist));
        String json = GSON.toJson(data);
        io.execute(() -> {
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(temporary, json, StandardCharsets.UTF_8);
                try {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException error) {
                try { Files.deleteIfExists(temporary); } catch (IOException ignored) { }
            }
        });
    }

    private static PlaylistData copy(PlaylistData source) {
        PlaylistData result = new PlaylistData();
        result.id = source.id; result.name = source.name; result.createdAt = source.createdAt;
        result.tracks = new ArrayList<>();
        for (TrackData item : source.tracks) {
            TrackData track = new TrackData();
            track.provider = item.provider; track.trackId = item.trackId; track.title = item.title;
            track.artist = item.artist; track.album = item.album; track.durationMs = item.durationMs;
            track.artworkUrl = item.artworkUrl;
            result.tracks.add(track);
        }
        return result;
    }

    private static boolean validTrackId(String provider, String trackId) {
        if (provider == null || trackId == null) return false;
        return switch (provider) {
            case "youtube" -> trackId.matches("[A-Za-z0-9_-]{11}");
            case "spotify" -> trackId.matches("[A-Za-z0-9]{10,64}");
            default -> false;
        };
    }

    private static String safeArtwork(String value) {
        String url = clean(value, 2048);
        return url.startsWith("https://") ? url : "";
    }

    private static String clean(String value, int max) {
        if (value == null) return "";
        String result = value.replace("\u0000", "").trim();
        return result.length() <= max ? result : result.substring(0, max);
    }

    @Override
    public void close() {
        synchronized (lock) {
            closed = true;
            io.shutdown();
        }
    }

    public record Playlist(String id, String name, long createdAt, List<Track> tracks) { }
    public record Track(String provider, String trackId, String title, String artist,
                        String album, long durationMs, String artworkUrl) { }

    private static final class StoreData {
        int version = 1;
        String selectedId = "";
        List<PlaylistData> playlists = new ArrayList<>();
    }
    private static final class PlaylistData {
        String id = "";
        String name = "";
        long createdAt;
        List<TrackData> tracks = new ArrayList<>();
    }
    private static final class TrackData {
        String provider = "";
        String trackId = "";
        String title = "";
        String artist = "";
        String album = "";
        long durationMs;
        String artworkUrl = "";
    }
}
