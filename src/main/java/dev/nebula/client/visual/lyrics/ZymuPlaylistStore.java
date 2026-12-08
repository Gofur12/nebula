package dev.nebula.client.visual.lyrics;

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
import java.util.List;
import java.util.UUID;

/** Lightweight persistent playlist store compatible with Lyrics Zymu playlist JSON shape. */
public final class ZymuPlaylistStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final ZymuPlaylistStore INSTANCE = new ZymuPlaylistStore(FabricLoader.getInstance().getConfigDir());
    private final Path file;
    private final List<Playlist> playlists = new ArrayList<>();
    private String selectedId = "";

    public static ZymuPlaylistStore get() { return INSTANCE; }

    public ZymuPlaylistStore(Path configDirectory) {
        this.file = configDirectory.resolve("lyricszymu").resolve("playlists.json");
        load();
    }

    public synchronized List<Playlist> playlists() {
        return Collections.unmodifiableList(new ArrayList<>(playlists));
    }

    public synchronized String selectedId() { return selectedId; }

    public synchronized Playlist selectedPlaylist() {
        Playlist playlist = find(selectedId);
        return playlist == null ? null : playlist.copy();
    }

    public synchronized void cycleSelected() {
        if (playlists.isEmpty()) return;
        int current = 0;
        for (int i = 0; i < playlists.size(); i++) {
            if (playlists.get(i).id.equals(selectedId)) { current = i; break; }
        }
        selectedId = playlists.get((current + 1) % playlists.size()).id;
        save();
    }

    public synchronized int playlistCount() { return playlists.size(); }

    public synchronized boolean addToSelected(LyricsMusicHub.CatalogTrack track) {
        if (track == null) return false;
        if (find(selectedId) == null) {
            Playlist created = create("Favorites");
            selectedId = created.id;
        }
        return add(selectedId, track.title(), track.artist(), track.videoId());
    }

    public synchronized Playlist create(String name) {
        Playlist playlist = new Playlist();
        playlist.id = UUID.randomUUID().toString();
        playlist.name = name == null || name.isBlank() ? "Playlist" : name.trim();
        playlist.tracks = new ArrayList<>();
        playlists.add(playlist);
        if (selectedId.isEmpty()) selectedId = playlist.id;
        save();
        return playlist.copy();
    }

    public synchronized boolean select(String id) {
        if (find(id) == null) return false;
        selectedId = id;
        save();
        return true;
    }

    public synchronized boolean add(String playlistId, String title, String artist, String videoId) {
        Playlist playlist = find(playlistId);
        if (playlist == null || title == null || title.isBlank()) return false;
        String key = (artist == null ? "" : artist.trim()) + "\u0000" + title.trim();
        for (PlaylistTrack track : playlist.tracks) {
            if ((track.artist + "\u0000" + track.title).equalsIgnoreCase(key)) return false;
        }
        PlaylistTrack track = new PlaylistTrack();
        track.title = title.trim();
        track.artist = artist == null ? "" : artist.trim();
        track.videoId = videoId == null ? "" : videoId.trim();
        playlist.tracks.add(track);
        save();
        return true;
    }

    public synchronized boolean remove(String playlistId, int index) {
        Playlist playlist = find(playlistId);
        if (playlist == null || index < 0 || index >= playlist.tracks.size()) return false;
        playlist.tracks.remove(index);
        save();
        return true;
    }

    public synchronized boolean rename(String playlistId, String name) {
        Playlist playlist = find(playlistId);
        if (playlist == null || name == null || name.isBlank()) return false;
        playlist.name = name.trim();
        save();
        return true;
    }

    public synchronized boolean delete(String playlistId) {
        boolean removed = playlists.removeIf(p -> p.id.equals(playlistId));
        if (removed) {
            if (selectedId.equals(playlistId)) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
            save();
        }
        return removed;
    }

    private Playlist find(String id) {
        if (id == null) return null;
        for (Playlist playlist : playlists) if (id.equals(playlist.id)) return playlist;
        return null;
    }

    private void load() {
        try {
            if (!Files.isRegularFile(file)) return;
            PlaylistFile stored = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), PlaylistFile.class);
            if (stored == null || stored.playlists == null) return;
            for (Playlist p : stored.playlists) {
                if (p == null) continue;
                if (p.id == null || p.id.isBlank()) p.id = UUID.randomUUID().toString();
                if (p.name == null || p.name.isBlank()) p.name = "Playlist";
                if (p.tracks == null) p.tracks = new ArrayList<>();
                p.tracks.removeIf(t -> t == null || t.title == null || t.title.isBlank());
                playlists.add(p);
            }
            selectedId = stored.selectedId == null ? "" : stored.selectedId;
            if (find(selectedId) == null) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
        } catch (Exception ignored) { }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            PlaylistFile stored = new PlaylistFile();
            stored.version = 1;
            stored.selectedId = selectedId;
            stored.playlists = new ArrayList<>();
            for (Playlist playlist : playlists) stored.playlists.add(playlist.copy());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(stored), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) { }
    }

    public static final class Playlist {
        public String id = "";
        public String name = "";
        public String genre = "General";
        public List<PlaylistTrack> tracks = new ArrayList<>();
        private Playlist copy() {
            Playlist copy = new Playlist();
            copy.id = id; copy.name = name; copy.genre = genre;
            copy.tracks = new ArrayList<>();
            for (PlaylistTrack track : tracks) copy.tracks.add(track.copy());
            return copy;
        }
    }

    public static final class PlaylistTrack {
        public String title = "";
        public String artist = "";
        public String videoId = "";
        public String genre = "General";
        private PlaylistTrack copy() {
            PlaylistTrack copy = new PlaylistTrack();
            copy.title = title; copy.artist = artist; copy.videoId = videoId; copy.genre = genre;
            return copy;
        }
    }

    private static final class PlaylistFile {
        int version = 1;
        String selectedId = "";
        List<Playlist> playlists = new ArrayList<>();
    }
}
