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
import java.util.HashSet;
import java.util.Set;

/** Lightweight persistent playlist store compatible with Lyrics Zymu playlist JSON shape. */
public final class ZymuPlaylistStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final int MAX_PLAYLISTS = 100;
    private static final int MAX_TRACKS_PER_PLAYLIST = 500;
    private static final long MAX_FILE_BYTES = 2_000_000L;
    private static final ZymuPlaylistStore INSTANCE = new ZymuPlaylistStore(FabricLoader.getInstance().getConfigDir());
    private final Path file;
    private final List<Playlist> playlists = new ArrayList<>();
    private String selectedId = "";
    private volatile String persistenceStatus = "Playlist storage ready";
    private volatile String statusNotice = "";

    public static ZymuPlaylistStore get() { return INSTANCE; }

    public ZymuPlaylistStore(Path configDirectory) {
        this.file = configDirectory.resolve("lyricszymu").resolve("playlists.json");
        load();
    }

    public synchronized List<Playlist> playlists() {
        return Collections.unmodifiableList(new ArrayList<>(playlists));
    }

    public synchronized String selectedId() { return selectedId; }
    public String persistenceStatus() { return persistenceStatus; }
    public String statusNotice() { return statusNotice; }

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
        Playlist selected = find(selectedId);
        statusNotice = selected == null ? "" : "Playlist dipilih: " + selected.name;
        save();
    }

    public synchronized int playlistCount() { return playlists.size(); }

    /** Save whichever Nebula music provider is currently playing into the selected playlist. */
    public synchronized boolean addCurrentTrackToSelected() {
        SpotifyPlaybackBridge.SpotifyTrack spotify = SpotifyPlaybackBridge.currentTrack();
        if (spotify != null) return addSpotifyToSelected(spotify);
        LyricsMusicHub.CatalogTrack youtube = AndroidYoutubePlayer.currentTrack();
        if (youtube != null && AndroidYoutubePlayer.available()) return addToSelected(youtube);
        AndroidYoutubePlayer.LocalTrack local = AndroidYoutubePlayer.currentLocalTrack();
        if (local != null && AndroidYoutubePlayer.available()) return addLocalToSelected(local);
        persistenceStatus = "Tidak ada lagu yang sedang diputar";
        return false;
    }

    public synchronized boolean addToSelected(LyricsMusicHub.CatalogTrack track) {
        if (track == null) { statusNotice = "Tidak ada lagu YouTube Music untuk disimpan"; return false; }
        if (find(selectedId) == null) {
            Playlist created = create("Favorites");
            if (created == null) return false;
            selectedId = created.id;
        }
        return add(selectedId, track.title(), track.artist(), track.videoId());
    }

    /** Save a Spotify catalog track into the same local playlist collection. */
    public synchronized boolean addSpotifyToSelected(SpotifyPlaybackBridge.SpotifyTrack track) {
        if (track == null || track.uri() == null || !track.uri().matches("spotify:track:[A-Za-z0-9]{22}")) { statusNotice = "Track Spotify tidak valid"; return false; }
        if (find(selectedId) == null) {
            Playlist created = create("Favorites");
            if (created == null) return false;
            selectedId = created.id;
        }
        return addSpotify(selectedId, track.title(), track.artist(), track.uri());
    }

    /** Save the active Android local audio source into the selected playlist. */
    public synchronized boolean addLocalToSelected(AndroidYoutubePlayer.LocalTrack local) {
        if (local == null || local.source() == null || local.source().isBlank()) {
            statusNotice = "Sumber audio lokal tidak tersedia";
            return false;
        }
        if (find(selectedId) == null) {
            Playlist created = create("Favorites");
            if (created == null) return false;
            selectedId = created.id;
        }
        Playlist playlist = find(selectedId);
        if (playlist == null) return false;
        if (playlist.tracks.size() >= MAX_TRACKS_PER_PLAYLIST) {
            persistenceStatus = "Playlist track limit reached (500)";
            return false;
        }
        String source = cleanText(local.source(), "", 2048);
        for (PlaylistTrack existing : playlist.tracks) {
            if ("local".equals(existing.provider)
                    && (source.equals(existing.localPath) || source.equals(existing.streamUrl))) {
                statusNotice = "Lagu lokal sudah ada di " + playlist.name;
                return false;
            }
        }
        PlaylistTrack saved = new PlaylistTrack();
        saved.title = cleanText(local.title(), "Local audio", 200);
        saved.artist = cleanText(local.artist(), "Unknown artist", 120);
        saved.provider = "local";
        if (source.startsWith("http://") || source.startsWith("https://")) saved.streamUrl = source;
        else saved.localPath = source;
        playlist.tracks.add(saved);
        statusNotice = "Audio lokal disimpan: " + saved.title;
        save();
        return true;
    }

    public synchronized boolean addSpotify(String playlistId, String title, String artist, String spotifyUri) {
        Playlist playlist = find(playlistId);
        if (playlist == null || title == null || title.isBlank()
                || spotifyUri == null || !spotifyUri.matches("spotify:track:[A-Za-z0-9]{22}")) return false;
        String cleanTitle = cleanText(title, "", 200);
        String cleanArtist = cleanText(artist, "", 120);
        if (cleanTitle.isBlank()) return false;
        if (playlist.tracks.size() >= MAX_TRACKS_PER_PLAYLIST) {
            persistenceStatus = "Playlist track limit reached (500)";
            return false;
        }
        for (PlaylistTrack existing : playlist.tracks) {
            if (spotifyUri.equals(existing.spotifyUri)) { statusNotice = "Track sudah ada di " + playlist.name; return false; }
        }
        PlaylistTrack saved = new PlaylistTrack();
        saved.title = cleanTitle;
        saved.artist = cleanArtist;
        saved.provider = "spotify";
        saved.spotifyUri = spotifyUri;
        playlist.tracks.add(saved);
        statusNotice = "Ditambahkan ke " + playlist.name + ": " + cleanTitle;
        save();
        return true;
    }

    public synchronized Playlist create(String name) {
        if (playlists.size() >= MAX_PLAYLISTS) {
            persistenceStatus = "Playlist limit reached (100)";
            return null;
        }
        Playlist playlist = new Playlist();
        playlist.id = UUID.randomUUID().toString();
        playlist.name = cleanText(name, "Playlist", 48);
        playlist.tracks = new ArrayList<>();
        playlists.add(playlist);
        if (selectedId.isEmpty()) selectedId = playlist.id;
        statusNotice = "Playlist dibuat: " + playlist.name;
        save();
        return playlist.copy();
    }

    public synchronized boolean select(String id) {
        if (find(id) == null) return false;
        selectedId = id;
        Playlist selected = find(id);
        statusNotice = "Playlist dipilih: " + (selected == null ? "" : selected.name);
        save();
        return true;
    }

    public synchronized boolean add(String playlistId, String title, String artist, String videoId) {
        Playlist playlist = find(playlistId);
        if (playlist == null || title == null || title.isBlank()) return false;
        String cleanVideoId = videoId == null ? "" : videoId.trim();
        if (!cleanVideoId.isBlank() && !cleanVideoId.matches("[A-Za-z0-9_-]{11}")) return false;
        String cleanArtist = cleanText(artist, "", 120);
        String cleanTitle = cleanText(title, "", 200);
        if (cleanTitle.isBlank()) return false;
        if (playlist.tracks.size() >= MAX_TRACKS_PER_PLAYLIST) {
            persistenceStatus = "Playlist track limit reached (500)";
            return false;
        }
        for (PlaylistTrack existing : playlist.tracks) {
            boolean sameVideo = !cleanVideoId.isBlank() && cleanVideoId.equals(existing.videoId);
            boolean sameMetadata = !"spotify".equals(existing.provider)
                    && (existing.artist + "\u0000" + existing.title)
                            .equalsIgnoreCase(cleanArtist + "\u0000" + cleanTitle);
            if (sameVideo || sameMetadata) { statusNotice = "Track sudah ada di " + playlist.name; return false; }
        }
        PlaylistTrack track = new PlaylistTrack();
        track.title = cleanTitle;
        track.artist = cleanArtist;
        track.videoId = cleanVideoId;
        playlist.tracks.add(track);
        statusNotice = "Ditambahkan ke " + playlist.name + ": " + cleanTitle;
        save();
        return true;
    }

    public synchronized boolean remove(String playlistId, int index) {
        Playlist playlist = find(playlistId);
        if (playlist == null || index < 0 || index >= playlist.tracks.size()) return false;
        PlaylistTrack removed = playlist.tracks.remove(index);
        statusNotice = "Dihapus dari " + playlist.name + ": " + removed.title;
        save();
        return true;
    }

    /** Updates the genre label for a saved playlist, matching LyricsZymu's genre picker. */
    /** Sets a saved track genre directly, matching LyricsZymu's PlaylistManager.setTrackGenre. */
    public synchronized boolean setTrackGenre(String playlistId, int index, String genre) {
        Playlist playlist = find(playlistId);
        if (playlist == null || index < 0 || index >= playlist.tracks.size()
                || genre == null || genre.isBlank()) return false;
        PlaylistTrack track = playlist.tracks.get(index);
        track.genre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.normalizeGenreOrDefault(genre);
        statusNotice = track.title + " · Genre: " + track.genre;
        save();
        return true;
    }

    /** Cycles a saved track through the same genre sequence used by LyricsZymu. */
    public synchronized boolean cycleTrackGenre(String playlistId, int index) {
        Playlist playlist = find(playlistId);
        if (playlist == null || index < 0 || index >= playlist.tracks.size()) return false;
        PlaylistTrack track = playlist.tracks.get(index);
        track.genre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.nextGenre(track.genre);
        statusNotice = track.title + " · Genre: " + track.genre;
        save();
        return true;
    }

    public synchronized boolean setPlaylistGenre(String playlistId, String genre) {
        Playlist playlist = find(playlistId);
        if (playlist == null || genre == null || genre.isBlank()) return false;
        playlist.genre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.normalizeGenreOrDefault(genre);
        statusNotice = playlist.name + " · Genre: " + playlist.genre;
        save();
        return true;
    }

    /** Cycles a saved playlist through the same genre sequence as LyricsZymu. */
    public synchronized boolean cyclePlaylistGenre(String playlistId) {
        Playlist playlist = find(playlistId);
        if (playlist == null) return false;
        playlist.genre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.nextGenre(playlist.genre);
        statusNotice = playlist.name + " · Genre: " + playlist.genre;
        save();
        return true;
    }

    /** Plays a saved playlist through its matching Nebula provider, following LyricsZymu's playPlaylist flow. */
    public synchronized boolean playPlaylist(String playlistId, int startIndex) {
        Playlist playlist = find(playlistId);
        if (playlist == null || playlist.tracks.isEmpty()) {
            statusNotice = "Playlist masih kosong";
            return false;
        }
        int start = Math.max(0, Math.min(playlist.tracks.size() - 1, startIndex));
        List<PlaylistTrack> tracks = new ArrayList<>(playlist.tracks);
        boolean spotifyOnly = tracks.stream().allMatch(track -> track != null
                && "spotify".equals(track.provider) && track.spotifyUri != null
                && track.spotifyUri.matches("spotify:track:[A-Za-z0-9]{22}"));
        boolean youtubeOnly = tracks.stream().allMatch(track -> track != null
                && track.videoId != null && track.videoId.matches("[A-Za-z0-9_-]{11}"));
        boolean localOnly = tracks.stream().allMatch(track -> track != null
                && "local".equals(track.provider)
                && ((track.localPath != null && !track.localPath.isBlank())
                || (track.streamUrl != null && !track.streamUrl.isBlank())));
        if (spotifyOnly) {
            List<SpotifyPlaybackBridge.SpotifyTrack> queue = new ArrayList<>();
            for (PlaylistTrack track : tracks) queue.add(new SpotifyPlaybackBridge.SpotifyTrack(
                    track.spotifyUri, track.title, track.artist, 0L));
            SpotifyPlaybackBridge.playTracks(queue, start);
        } else if (youtubeOnly) {
            PlaylistTrack first = tracks.get(start);
            AndroidYoutubePlayer.play(new LyricsMusicHub.CatalogTrack(first.videoId, first.title, first.artist,
                    "", 0L, "", "https://www.youtube.com/watch?v=" + first.videoId, "YouTube Music"));
            for (int i = start + 1; i < tracks.size(); i++) {
                PlaylistTrack queued = tracks.get(i);
                AndroidYoutubePlayer.enqueue(new LyricsMusicHub.CatalogTrack(queued.videoId, queued.title, queued.artist,
                        "", 0L, "", "https://www.youtube.com/watch?v=" + queued.videoId, "YouTube Music"));
            }
        } else if (localOnly) {
            List<AndroidYoutubePlayer.LocalTrack> localTracks = new ArrayList<>();
            for (PlaylistTrack track : tracks) {
                String source = track.localPath == null || track.localPath.isBlank() ? track.streamUrl : track.localPath;
                localTracks.add(new AndroidYoutubePlayer.LocalTrack(source, track.title, track.artist));
            }
            AndroidYoutubePlayer.playLocalPlaylist(localTracks, start);
        } else {
            statusNotice = "Playlist campuran: putar track satu per satu.";
            return false;
        }
        selectedId = playlist.id;
        statusNotice = "Memutar playlist: " + playlist.name;
        save();
        return true;
    }

    public synchronized boolean rename(String playlistId, String name) {
        Playlist playlist = find(playlistId);
        if (playlist == null || name == null || name.isBlank()) return false;
        playlist.name = cleanText(name, "", 48);
        if (playlist.name.isBlank()) return false;
        statusNotice = "Playlist diubah nama: " + playlist.name;
        save();
        return true;
    }

    public synchronized boolean delete(String playlistId) {
        Playlist deleting = find(playlistId);
        String deletedName = deleting == null ? "" : deleting.name;
        boolean removed = playlists.removeIf(p -> p.id.equals(playlistId));
        if (removed) {
            if (selectedId.equals(playlistId)) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
            statusNotice = "Playlist dihapus: " + deletedName;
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
            if (Files.size(file) > MAX_FILE_BYTES) throw new IOException("Playlist file exceeds 2 MB");
            PlaylistFile stored = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), PlaylistFile.class);
            if (stored == null || stored.playlists == null) return;
            if (stored.version < 1 || stored.version > 1) throw new IOException("Unsupported playlist data version");
            Set<String> playlistIds = new HashSet<>();
            for (Playlist p : stored.playlists.stream().limit(MAX_PLAYLISTS).toList()) {
                if (p == null) continue;
                if (p.id == null || p.id.isBlank() || !playlistIds.add(p.id)) {
                    do { p.id = UUID.randomUUID().toString(); } while (!playlistIds.add(p.id));
                }
                p.name = cleanText(p.name, "Playlist", 48);
                p.genre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.normalizeGenreOrDefault(p.genre);
                if (p.tracks == null) p.tracks = new ArrayList<>();
                if (p.tracks.size() > MAX_TRACKS_PER_PLAYLIST)
                    p.tracks = new ArrayList<>(p.tracks.subList(0, MAX_TRACKS_PER_PLAYLIST));
                Set<String> trackKeys = new HashSet<>();
                p.tracks.removeIf(track -> {
                    if (track == null || track.title == null || track.title.isBlank()) return true;
                    track.title = cleanText(track.title, "", 200);
                    track.artist = cleanText(track.artist, "", 120);
                    track.album = cleanText(track.album, "", 160);
                    track.platform = cleanText(track.platform, "", 40);
                    track.localPath = cleanText(track.localPath, "", 2048);
                    track.streamUrl = cleanText(track.streamUrl, "", 2048);
                    if (track.title.isBlank()) return true;

                    // LyricsZymu's original PlaylistManager uses platform/ytVideoId,
                    // while Nebula stores provider/videoId. Accept both schemas.
                    if (track.videoId == null || !track.videoId.matches("[A-Za-z0-9_-]{11}")) track.videoId = "";
                    if (track.ytVideoId == null || !track.ytVideoId.matches("[A-Za-z0-9_-]{11}")) track.ytVideoId = "";
                    if (track.videoId.isBlank()) track.videoId = track.ytVideoId;
                    if (track.spotifyUri == null || !track.spotifyUri.matches("spotify:track:[A-Za-z0-9]{22}")) track.spotifyUri = "";

                    if (!track.spotifyUri.isBlank()) {
                        track.provider = "spotify";
                    } else if (!track.videoId.isBlank()) {
                        track.provider = "youtube";
                    } else if (!track.localPath.isBlank() || !track.streamUrl.isBlank()) {
                        track.provider = "local";
                    } else {
                        track.provider = cleanText(track.provider, "unavailable", 24).toLowerCase(java.util.Locale.ROOT);
                        if (!"unavailable".equals(track.provider)) track.provider = "unavailable";
                    }
                    String key = "spotify".equals(track.provider)
                            ? "spotify:" + track.spotifyUri
                            : (!track.videoId.isBlank()
                            ? "video:" + track.videoId
                            : (!track.localPath.isBlank()
                            ? "local:" + track.localPath
                            : (!track.streamUrl.isBlank()
                            ? "stream:" + track.streamUrl
                            : "metadata:" + track.artist.toLowerCase(java.util.Locale.ROOT)
                                    + "\u0000" + track.title.toLowerCase(java.util.Locale.ROOT))));
                    return !trackKeys.add(key);
                });
                playlists.add(p);
            }
            selectedId = stored.selectedId == null ? "" : stored.selectedId;
            if (find(selectedId) == null) selectedId = playlists.isEmpty() ? "" : playlists.get(0).id;
            persistenceStatus = "Playlist data loaded";
        } catch (Exception error) {
            persistenceStatus = "Playlist load failed: " + safeMessage(error);
        }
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
            } catch (IOException atomicMoveError) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            persistenceStatus = "Playlist saved";
        } catch (Exception error) {
            persistenceStatus = "Playlist save failed: " + safeMessage(error);
        }
    }

    private static String cleanText(String value, String fallback, int maxLength) {
        if (value == null) return fallback;
        String clean = value.trim();
        if (clean.isBlank()) return fallback;
        return clean.length() > maxLength ? clean.substring(0, maxLength) : clean;
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) message = error.getClass().getSimpleName();
        return message.length() > 80 ? message.substring(0, 80) : message;
    }

    public static final class Playlist {
        public String id = "";
        public String name = "";
        public String genre = "General";
        public long createdAt;
        public List<PlaylistTrack> tracks = new ArrayList<>();
        private Playlist copy() {
            Playlist copy = new Playlist();
            copy.id = id; copy.name = name; copy.genre = genre; copy.createdAt = createdAt;
            copy.tracks = new ArrayList<>();
            for (PlaylistTrack track : tracks) copy.tracks.add(track.copy());
            return copy;
        }
    }

    public static final class PlaylistTrack {
        public String title = "";
        public String artist = "";
        public String videoId = "";
        public String provider = "youtube";
        public String spotifyUri = "";
        public String genre = "General";
        // Legacy LyricsZymu 1.5 fields retained so a save cannot erase imported metadata.
        public String platform = "";
        public String ytVideoId = "";
        public String album = "";
        public long durationMs;
        public String streamUrl = "";
        public String localPath = "";
        public String coverUrl = "";
        public String externalUrl = "";
        public boolean preview;
        private PlaylistTrack copy() {
            PlaylistTrack copy = new PlaylistTrack();
            copy.title = title; copy.artist = artist; copy.videoId = videoId;
            copy.provider = provider; copy.spotifyUri = spotifyUri; copy.genre = genre;
            copy.platform = platform; copy.ytVideoId = ytVideoId; copy.album = album;
            copy.durationMs = durationMs; copy.streamUrl = streamUrl; copy.localPath = localPath;
            copy.coverUrl = coverUrl; copy.externalUrl = externalUrl; copy.preview = preview;
            return copy;
        }
    }

    private static final class PlaylistFile {
        int version = 1;
        String selectedId = "";
        List<Playlist> playlists = new ArrayList<>();
    }
}
