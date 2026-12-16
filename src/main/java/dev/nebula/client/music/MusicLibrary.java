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
import java.util.List;
import java.util.UUID;

/** Local playlist persistence for Music Hub; no separate mod initializer required. */
public final class MusicLibrary {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final MusicLibrary INSTANCE = new MusicLibrary();

    private final Object lock = new Object();
    private final List<MusicPlaylist> playlists = new ArrayList<>();
    private String selectedId = "";
    private boolean loaded;

    private MusicLibrary() {}

    public static MusicLibrary get() {
        return INSTANCE;
    }

    private Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("music-playlists.json");
    }

    public List<MusicPlaylist> playlists() {
        synchronized (lock) {
            loadLocked();
            List<MusicPlaylist> copy = new ArrayList<>();
            for (MusicPlaylist playlist : playlists) copy.add(copyOf(playlist));
            return Collections.unmodifiableList(copy);
        }
    }

    public String selectedId() {
        synchronized (lock) {
            loadLocked();
            return selectedId;
        }
    }

    public MusicPlaylist create(String name) {
        synchronized (lock) {
            loadLocked();
            MusicPlaylist playlist = new MusicPlaylist(UUID.randomUUID().toString(), name);
            playlists.add(playlist);
            selectedId = playlist.id;
            saveLocked();
            return copyOf(playlist);
        }
    }

    public boolean delete(String id) {
        synchronized (lock) {
            loadLocked();
            boolean removed = playlists.removeIf(p -> p != null && p.id.equals(id));
            if (removed) {
                selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
                saveLocked();
            }
            return removed;
        }
    }

    public boolean addTrack(String playlistId, MusicTrack track) {
        if (track == null || track.isEmpty()) return false;
        synchronized (lock) {
            loadLocked();
            for (MusicPlaylist playlist : playlists) {
                if (playlist != null && playlist.id.equals(playlistId)) {
                    if (playlist.tracks == null) playlist.tracks = new ArrayList<>();
                    String key = track.key();
                    for (MusicPlaylist.Entry entry : playlist.tracks) {
                        if (entry != null && (entry.artist + "\u0000" + entry.title).equalsIgnoreCase(key)) return false;
                    }
                    playlist.tracks.add(new MusicPlaylist.Entry(track));
                    saveLocked();
                    return true;
                }
            }
            return false;
        }
    }

    public void select(String id) {
        synchronized (lock) {
            loadLocked();
            for (MusicPlaylist playlist : playlists) {
                if (playlist != null && playlist.id.equals(id)) {
                    selectedId = id;
                    saveLocked();
                    return;
                }
            }
        }
    }

    private void loadLocked() {
        if (loaded) return;
        loaded = true;
        Path path = file();
        try {
            if (!Files.isRegularFile(path)) return;
            Store store = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), Store.class);
            if (store == null || store.playlists == null) return;
            for (MusicPlaylist playlist : store.playlists) {
                if (playlist == null) continue;
                if (playlist.id == null || playlist.id.isBlank()) playlist.id = UUID.randomUUID().toString();
                if (playlist.name == null || playlist.name.isBlank()) playlist.name = "New playlist";
                if (playlist.tracks == null) playlist.tracks = new ArrayList<>();
                playlist.tracks.removeIf(entry -> entry == null);
                playlists.add(playlist);
            }
            if (store.selectedId != null) selectedId = store.selectedId;
            if (playlists.stream().noneMatch(p -> p.id.equals(selectedId))) {
                selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
            }
        } catch (Exception ignored) {
            // A malformed user file must not prevent the client from starting.
        }
    }

    private void saveLocked() {
        Path path = file();
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            Files.createDirectories(path.getParent());
            Store store = new Store();
            store.playlists = new ArrayList<>(playlists);
            store.selectedId = selectedId;
            Files.writeString(temp, GSON.toJson(store), StandardCharsets.UTF_8);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            try { Files.deleteIfExists(temp); } catch (IOException ignoredCleanup) {}
        }
    }

    private static MusicPlaylist copyOf(MusicPlaylist source) {
        MusicPlaylist copy = new MusicPlaylist(source.id, source.name);
        copy.createdAt = source.createdAt;
        copy.tracks = new ArrayList<>();
        if (source.tracks != null) {
            for (MusicPlaylist.Entry entry : source.tracks) {
                if (entry == null) continue;
                MusicPlaylist.Entry item = new MusicPlaylist.Entry();
                item.title = entry.title;
                item.artist = entry.artist;
                item.album = entry.album;
                item.source = entry.source;
                item.externalId = entry.externalId;
                copy.tracks.add(item);
            }
        }
        return copy;
    }

    private static final class Store {
        int version = 1;
        String selectedId = "";
        List<MusicPlaylist> playlists = new ArrayList<>();
    }
}
