package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Spotify account and playback bridge following LyricsZymu's PKCE flow.
 * Spotify's Web API controls an account playback device; it does not decode
 * Spotify audio inside Minecraft. A Premium account and an active device are
 * required by Spotify for remote playback control.
 */
public final class SpotifyPlaybackBridge {
    private static final String REDIRECT_URI = "http://127.0.0.1:8789/callback";
    private static final String DEFAULT_CLIENT_ID = "5def25d4c7e74521837adf8753f6b71e";
    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final String API = "https://api.spotify.com/v1";
    private static final String SCOPES = "user-read-playback-state user-read-currently-playing user-modify-playback-state user-library-read playlist-read-private playlist-read-collaborative user-read-recently-played";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Spotify");
        thread.setDaemon(true);
        return thread;
    });
    private static final Path STORE = FabricLoader.getInstance().getConfigDir()
            .resolve("nebulaclient").resolve("spotify.json");
    private static volatile String clientId = DEFAULT_CLIENT_ID;
    private static volatile String refreshToken = "";
    private static volatile String accessToken = "";
    private static volatile long accessExpiresAt;
    private static volatile String status = "Spotify belum terhubung";
    private static volatile boolean busy;
    private static volatile String authUrl = "";
    private static volatile String pendingVerifier = "";
    private static volatile List<SpotifyTrack> searchResults = List.of();
    private static volatile List<SpotifyTrack> libraryTracks = List.of();
    private static volatile List<SpotifyPlaylist> playlists = List.of();
    private static volatile String selectedPlaylistName = "";
    private static volatile List<SpotifyTrack> playlistTracks = List.of();
    private static volatile String collectionMode = "search";
    private static volatile List<SpotifyDevice> devices = List.of();
    private static volatile String selectedDeviceId = "";
    private static volatile String currentTitle = "";
    private static volatile String currentArtist = "";
    private static volatile String currentUri = "";
    private static volatile long currentDurationMs;
    private static volatile long currentProgressMs;
    private static volatile long currentProgressUpdatedAt;
    private static volatile boolean currentPlaying;
    private static volatile boolean hasCurrentTrack;
    private static volatile boolean shuffleEnabled;
    private static volatile int volumePercent = -1;
    private static volatile int lastAudibleVolume = 50;
    private static volatile String repeatMode = "off";
    private static volatile long lastPlaybackRefreshRequestedAt;
    private static final AtomicLong COLLECTION_REQUEST = new AtomicLong();
    private static final AtomicLong ACCOUNT_SESSION = new AtomicLong();


    private SpotifyPlaybackBridge() { }

    public static synchronized void setClientId(String value) {
        String clean = value == null ? "" : value.trim();
        if (!clean.equals(clientId)) {
            ACCOUNT_SESSION.incrementAndGet();
            clientId = clean;
            refreshToken = "";
            accessToken = "";
            accessExpiresAt = 0L;
            busy = false;
            lastPlaybackRefreshRequestedAt = 0L;
            COLLECTION_REQUEST.incrementAndGet();
            searchResults = List.of();
            libraryTracks = List.of();
            playlists = List.of();
            selectedPlaylistName = "";
            playlistTracks = List.of();
            collectionMode = "search";
            devices = List.of();
            selectedDeviceId = "";
            currentTitle = "";
            currentArtist = "";
            currentUri = "";
            volumePercent = -1;
            currentDurationMs = 0L;
            currentProgressMs = 0L;
            currentProgressUpdatedAt = 0L;
            currentPlaying = false;
            hasCurrentTrack = false;
            status = clean.isBlank() ? "Spotify belum terhubung" : "Client ID berubah · hubungkan ulang Spotify";
            save();
        }
    }

    public static String clientId() { load(); return clientId; }
    public static String status() { load(); return status; }
    public static String authUrl() { return authUrl; }
    public static boolean busy() { return busy; }
    public static List<SpotifyTrack> searchResults() { return searchResults; }
    public static List<SpotifyTrack> libraryTracks() { return libraryTracks; }
    public static List<SpotifyPlaylist> playlists() { return playlists; }
    public static String selectedPlaylistName() { return selectedPlaylistName; }
    public static List<SpotifyTrack> playlistTracks() { return playlistTracks; }
    public static String collectionMode() { return collectionMode; }

    public static void loadSavedTracks() {
        if (busy || !connected()) return;
        long requestId = COLLECTION_REQUEST.incrementAndGet();
        collectionMode = "library";
        libraryTracks = List.of();
        playlistTracks = List.of();
        selectedPlaylistName = "";
        busy = true;
        status = "Memuat Spotify Liked Songs…";
        requestAllItems(API + "/me/tracks?limit=50", "items", 4).whenComplete((items, error) -> {
            try {
                if (requestId != COLLECTION_REQUEST.get()) return;
                if (error != null) { status = "Gagal memuat Spotify Liked Songs: " + playbackError(error); libraryTracks = List.of(); return; }
                ArrayList<SpotifyTrack> parsed = new ArrayList<>();
                for (JsonElement element : items) {
                    if (!element.isJsonObject()) continue;
                    JsonObject wrapper = element.getAsJsonObject();
                    JsonObject item = wrapper.has("track") && wrapper.get("track").isJsonObject() ? wrapper.getAsJsonObject("track") : wrapper;
                    SpotifyTrack track = parseTrack(item);
                    if (track != null) parsed.add(track);
                }
                libraryTracks = Collections.unmodifiableList(parsed);
                status = parsed.size() + " lagu dari Liked Songs";
            } finally { if (requestId == COLLECTION_REQUEST.get()) busy = false; }
        });
    }

    public static void loadPlaylists() {
        if (busy || !connected()) return;
        long requestId = COLLECTION_REQUEST.incrementAndGet();
        collectionMode = "playlists";
        searchResults = List.of();
        libraryTracks = List.of();
        playlists = List.of();
        playlistTracks = List.of();
        selectedPlaylistName = "";
        busy = true;
        status = "Memuat playlist Spotify…";
        requestAllItems(API + "/me/playlists?limit=50", "items", 4).whenComplete((items, error) -> {
            try {
                if (requestId != COLLECTION_REQUEST.get()) return;
                if (error != null) { status = "Gagal memuat playlist Spotify: " + playbackError(error); playlists = List.of(); return; }
                ArrayList<SpotifyPlaylist> parsed = new ArrayList<>();
                for (JsonElement element : items) {
                    if (!element.isJsonObject()) continue;
                    JsonObject item = element.getAsJsonObject();
                    String id = value(item, "id"), name = value(item, "name");
                    if (id.matches("[A-Za-z0-9]+") && !name.isBlank()) {
                        int trackCount = item.has("tracks") && item.get("tracks").isJsonObject()
                                ? (int) number(item.getAsJsonObject("tracks"), "total", 0L) : 0;
                        parsed.add(new SpotifyPlaylist(id, name, trackCount));
                    }
                }
                playlists = Collections.unmodifiableList(parsed);
                status = parsed.size() + " playlist Spotify ditemukan";
            } finally { if (requestId == COLLECTION_REQUEST.get()) busy = false; }
        });
    }

    /** Play a local Spotify-only playlist in its saved order, matching LyricsZymu playlist playback. */
    public static void playTracks(List<SpotifyTrack> tracks) {
        playTracks(tracks, 0);
    }

    /** Plays a saved Spotify playlist beginning at the requested source-track index. */
    public static void playTracks(List<SpotifyTrack> tracks, int startIndex) {
        if (tracks == null || tracks.isEmpty() || busy || !connected()) return;
        if (tracks.size() > 100) {
            status = "Spotify membatasi sekali putar playlist hingga 100 lagu";
            return;
        }
        int requestedIndex = Math.max(0, Math.min(tracks.size() - 1, startIndex));
        JsonArray uris = new JsonArray();
        java.util.HashSet<String> unique = new java.util.HashSet<>();
        int offsetPosition = -1;
        for (int i = 0; i < tracks.size(); i++) {
            SpotifyTrack track = tracks.get(i);
            if (track == null || track.uri() == null
                    || !track.uri().matches("spotify:track:[A-Za-z0-9]{22}")
                    || !unique.add(track.uri())) continue;
            if (i == requestedIndex) offsetPosition = uris.size();
            uris.add(track.uri());
        }
        if (uris.isEmpty()) { status = "Playlist tidak memiliki track Spotify valid"; return; }
        JsonObject body = new JsonObject();
        body.add("uris", uris);
        if (offsetPosition > 0) {
            JsonObject offset = new JsonObject();
            offset.addProperty("position", offsetPosition);
            body.add("offset", offset);
        }
        String endpoint = API + "/me/player/play";
        if (!selectedDeviceId.isBlank()) endpoint += "?device_id=" + enc(selectedDeviceId);
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Memutar playlist lokal · " + uris.size() + " lagu";
        requestWithDeviceFallback("PUT", endpoint, body).whenComplete((ignored, error) -> {
            try {
                if (session != ACCOUNT_SESSION.get()) return;
                status = error == null ? "Playlist Spotify diputar · " + uris.size() + " lagu"
                        : "Gagal memutar playlist lokal: " + playbackError(error);
            } finally {
                if (session == ACCOUNT_SESSION.get()) busy = false;
                if (session == ACCOUNT_SESSION.get() && error == null) refreshPlaybackState();
            }
        });
    }

    public static void playPlaylist(SpotifyPlaylist playlist) {
        if (playlist == null || busy || !connected() || !playlist.id().matches("[A-Za-z0-9]+")) return;
        JsonObject body = new JsonObject();
        body.addProperty("context_uri", "spotify:playlist:" + playlist.id());
        String endpoint = API + "/me/player/play";
        if (!selectedDeviceId.isBlank()) endpoint += "?device_id=" + enc(selectedDeviceId);
        long session = ACCOUNT_SESSION.get();
        busy = true;
        requestWithDeviceFallback("PUT", endpoint, body).whenComplete((ignored, error) -> {
            if (session != ACCOUNT_SESSION.get()) return;
            try {
                status = error == null ? "Memutar playlist: " + playlist.name()
                        : "Gagal memutar playlist: " + playbackError(error);
            } finally {
                busy = false;
                if (error == null) refreshPlaybackState();
            }
        });
    }

    public static void loadPlaylistTracks(SpotifyPlaylist playlist) {
        if (playlist == null || busy || !connected() || !playlist.id().matches("[A-Za-z0-9]+")) return;
        long requestId = COLLECTION_REQUEST.incrementAndGet();
        collectionMode = "playlist";
        selectedPlaylistName = playlist.name();
        playlistTracks = List.of();
        libraryTracks = List.of();
        busy = true;
        status = "Memuat lagu playlist: " + playlist.name();
        requestAllItems(API + "/playlists/" + playlist.id() + "/tracks?limit=50", "items", 8).whenComplete((items, error) -> {
            try {
                if (requestId != COLLECTION_REQUEST.get()) return;
                if (error != null) { status = "Gagal membuka playlist: " + playbackError(error); playlistTracks = List.of(); return; }
                ArrayList<SpotifyTrack> parsed = new ArrayList<>();
                for (JsonElement element : items) {
                    if (!element.isJsonObject()) continue;
                    JsonObject wrapper = element.getAsJsonObject();
                    JsonObject item = wrapper.has("track") && wrapper.get("track").isJsonObject() ? wrapper.getAsJsonObject("track") : wrapper;
                    SpotifyTrack track = parseTrack(item);
                    if (track != null) parsed.add(track);
                }
                playlistTracks = Collections.unmodifiableList(parsed);
                selectedPlaylistName = playlist.name();
                libraryTracks = List.of();
                status = parsed.size() + " lagu dari " + playlist.name();
            } finally { if (requestId == COLLECTION_REQUEST.get()) busy = false; }
        });
    }

    public static void loadRecentlyPlayed() {
        if (busy || !connected()) return;
        long requestId = COLLECTION_REQUEST.incrementAndGet();
        collectionMode = "library";
        libraryTracks = List.of();
        playlistTracks = List.of();
        selectedPlaylistName = "";
        busy = true;
        status = "Memuat riwayat Spotify…";
        request("GET", API + "/me/player/recently-played?limit=50", null).whenComplete((json, error) -> {
            try {
                if (requestId != COLLECTION_REQUEST.get()) return;
                if (error != null) { status = "Gagal memuat riwayat Spotify: " + playbackError(error); libraryTracks = List.of(); return; }
                JsonArray items = json.has("items") && json.get("items").isJsonArray() ? json.getAsJsonArray("items") : new JsonArray();
                ArrayList<SpotifyTrack> parsed = new ArrayList<>();
                for (JsonElement element : items) {
                    if (!element.isJsonObject()) continue;
                    JsonObject wrapper = element.getAsJsonObject();
                    JsonObject item = wrapper.has("track") && wrapper.get("track").isJsonObject() ? wrapper.getAsJsonObject("track") : wrapper;
                    SpotifyTrack track = parseTrack(item);
                    if (track != null && parsed.stream().noneMatch(existing -> existing.uri().equals(track.uri()))) parsed.add(track);
                }
                libraryTracks = Collections.unmodifiableList(parsed);
                status = parsed.size() + " lagu di riwayat terakhir";
            } finally { if (requestId == COLLECTION_REQUEST.get()) busy = false; }
        });
    }

    public static void enqueueTrack(SpotifyTrack track) {
        if (!connected()) {
            status = "Hubungkan Spotify terlebih dahulu untuk memakai antrean";
            return;
        }
        if (busy) {
            status = "Spotify sedang memproses perintah sebelumnya";
            return;
        }
        if (track == null) {
            status = "Lagu Spotify tidak valid";
            return;
        }
        String uri = track.uri();
        if (!uri.matches("spotify:track:[A-Za-z0-9]+")) {
            status = "URI lagu Spotify tidak valid";
            return;
        }
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Menambahkan ke antrean: " + track.title();
        requestWithDeviceFallback("POST", API + "/me/player/queue?uri=" + enc(uri)
                + (selectedDeviceId.isBlank() ? "" : "&device_id=" + enc(selectedDeviceId)), null)
                .whenComplete((ignored, error) -> {
                    if (session != ACCOUNT_SESSION.get()) return;
                    try {
                        status = error == null ? "Ditambahkan ke antrean: " + track.title()
                                : "Gagal menambah antrean: " + playbackError(error);
                    } finally { busy = false; }
                });
    }

    private static SpotifyTrack parseTrack(JsonObject item) {
        String uri = value(item, "uri"), title = value(item, "name").trim();
        if (!uri.matches("spotify:track:[A-Za-z0-9]+") || title.isBlank()) return null;
        if (title.length() > 160) title = title.substring(0, 160);
        String artists = artistNames(item);
        long duration = number(item, "duration_ms", 0L);
        return duration <= 0L || duration > 86_400_000L ? null : new SpotifyTrack(uri, title, artists, duration);
    }

    private static String artistNames(JsonObject item) {
        if (!item.has("artists") || !item.get("artists").isJsonArray()) return "";
        StringBuilder artists = new StringBuilder();
        JsonArray values = item.getAsJsonArray("artists");
        // Provider metadata is untrusted; bound both iteration and displayed text.
        for (int i = 0; i < Math.min(values.size(), 10); i++) {
            JsonElement element = values.get(i);
            if (!element.isJsonObject()) continue;
            String name = value(element.getAsJsonObject(), "name").trim();
            if (name.isBlank()) continue;
            if (name.length() > 80) name = name.substring(0, 80);
            if (!artists.isEmpty()) artists.append(", ");
            artists.append(name);
        }
        return artists.toString();
    }
    public static List<SpotifyDevice> devices() { return devices; }
    public static String selectedDeviceId() { return selectedDeviceId; }
    public static String currentTitle() { return currentTitle; }
    public static String currentArtist() { return currentArtist; }
    public static String currentUri() { return currentUri; }
    public static SpotifyTrack currentTrack() {
        String uri = currentUri;
        if (!hasCurrentTrack || !uri.matches("spotify:track:[A-Za-z0-9]{22}")) return null;
        return new SpotifyTrack(uri, currentTitle, currentArtist, currentDurationMs);
    }
    public static long currentDurationMs() { return currentDurationMs; }
    public static long currentProgressMs() {
        long progress = currentProgressMs;
        if (currentPlaying && currentProgressUpdatedAt > 0L) {
            progress += Math.max(0L, System.currentTimeMillis() - currentProgressUpdatedAt);
        }
        return currentDurationMs > 0L ? Math.min(progress, currentDurationMs) : progress;
    }
    public static boolean currentPlaying() { return currentPlaying; }
    public static boolean hasCurrentTrack() { return hasCurrentTrack; }
    public static boolean shuffleEnabled() { return shuffleEnabled; }
    public static int volumePercent() { return volumePercent; }
    public static boolean muted() { return volumePercent == 0; }
    public static String repeatMode() { return repeatMode; }

    public static void refreshPlaybackState() {
        if (!connected() || busy) return;
        long session = ACCOUNT_SESSION.get();
        long now = System.currentTimeMillis();
        // LyricsPage may call this while rendering; throttle network polling.
        if (now - lastPlaybackRefreshRequestedAt < 2_000L) return;
        lastPlaybackRefreshRequestedAt = now;
        busy = true;
        playbackState().whenComplete((json, error) -> {
            try {
                if (session != ACCOUNT_SESSION.get()) return;
                if (error != null) {
                    // Freeze the last confirmed position when the API is unreachable.
                    // Otherwise currentProgressMs() keeps advancing a stale track as if it were live.
                    currentPlaying = false;
                    currentProgressUpdatedAt = 0L;
                    status = "Gagal menyinkronkan playback: " + playbackError(error);
                    return;
                }
                JsonObject reportedDevice = json.has("device") && json.get("device").isJsonObject() ? json.getAsJsonObject("device") : null;
                if (reportedDevice != null && reportedDevice.has("volume_percent") && reportedDevice.get("volume_percent").isJsonPrimitive()) {
                    int reportedVolume = (int) number(reportedDevice, "volume_percent", -1L);
                    if (reportedVolume >= 0 && reportedVolume <= 100) {
                        volumePercent = reportedVolume;
                        if (reportedVolume > 0) lastAudibleVolume = reportedVolume;
                    }
                } else {
                    volumePercent = -1;
                }
                if (!json.has("item") || !json.get("item").isJsonObject()) {
                    hasCurrentTrack = false;
                    currentTitle = "";
                    currentArtist = "";
                    currentUri = "";
                    currentDurationMs = 0L;
                    currentProgressMs = 0L;
                    currentProgressUpdatedAt = 0L;
                    currentPlaying = false;
                    status = "Tidak ada lagu Spotify yang sedang diputar";
                    return;
                }
                JsonObject item = json.getAsJsonObject("item");
                currentTitle = value(item, "name");
                currentArtist = artistNames(item);
                currentUri = value(item, "uri");
                long duration = number(item, "duration_ms", 0L);
                currentDurationMs = duration > 0L && duration <= 86_400_000L ? duration : 0L;
                long progress = Math.max(0L, number(json, "progress_ms", 0L));
                currentProgressMs = currentDurationMs > 0L
                        ? Math.min(progress, currentDurationMs) : progress;
                currentPlaying = booleanValue(json, "is_playing", false);
                shuffleEnabled = booleanValue(json, "shuffle_state", shuffleEnabled);
                String repeat = value(json, "repeat_state");
                if ("off".equals(repeat) || "context".equals(repeat) || "track".equals(repeat)) repeatMode = repeat;
                currentProgressUpdatedAt = System.currentTimeMillis();
                hasCurrentTrack = !currentTitle.isBlank();
                status = hasCurrentTrack
                        ? (currentPlaying ? "Spotify sedang memutar" : "Spotify dijeda") + " · status tersinkron"
                        : "Tidak ada lagu Spotify yang sedang diputar";
            } catch (RuntimeException malformed) {
                currentPlaying = false;
                currentProgressUpdatedAt = 0L;
                status = "Respons playback Spotify tidak valid";
            } finally {
                if (session == ACCOUNT_SESSION.get()) busy = false;
            }
        });
    }

    public static void refreshDevices() {
        if (!connected() || busy) return;
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Memuat perangkat Spotify…";
        request("GET", API + "/me/player/devices", null).whenComplete((json, error) -> {
            try {
                if (session != ACCOUNT_SESSION.get()) return;
                if (error != null) {
                    // Keep the last confirmed device list and selection visible on transient API failures.
                    status = "Gagal memuat perangkat: " + safeCause(error);
                    return;
                }
                JsonArray items = json.has("devices") && json.get("devices").isJsonArray()
                        ? json.getAsJsonArray("devices") : new JsonArray();
                ArrayList<SpotifyDevice> found = new ArrayList<>();
                String previouslySelectedDeviceId = selectedDeviceId;
                String activeDeviceId = "";
                boolean previousSelectionStillAvailable = false;
                for (JsonElement element : items) {
                    if (!element.isJsonObject()) continue;
                    JsonObject item = element.getAsJsonObject();
                    String id = value(item, "id");
                    if (id.isBlank()) continue;
                    boolean active = booleanValue(item, "is_active", false);
                    String name = value(item, "name");
                    String type = value(item, "type");
                    found.add(new SpotifyDevice(id, name, type, active));
                    if (active) activeDeviceId = id;
                    if (id.equals(previouslySelectedDeviceId)) previousSelectionStillAvailable = true;
                }
                devices = Collections.unmodifiableList(found);
                // Keep a manual selection across refreshes unless Spotify reports a different active device.
                selectedDeviceId = previousSelectionStillAvailable ? previouslySelectedDeviceId : activeDeviceId;
                if (found.isEmpty()) {
                    selectedDeviceId = "";
                    status = "Tidak ada perangkat Spotify aktif. Buka Spotify di perangkat tujuan lalu Refresh.";
                } else if (selectedDeviceId.isBlank()) {
                    status = found.size() + " perangkat ditemukan · pilih perangkat untuk playback";
                } else {
                    status = found.size() + " perangkat · perangkat pilihan tersedia";
                }
            } catch (RuntimeException malformed) {
                status = "Respons daftar perangkat Spotify tidak valid";
            } finally { if (session == ACCOUNT_SESSION.get()) busy = false; }
        });
    }

    public static void selectDevice(SpotifyDevice device) {
        if (device == null || device.id().isBlank() || busy || !connected()) return;
        long session = ACCOUNT_SESSION.get();
        JsonObject body = new JsonObject();
        JsonArray ids = new JsonArray(); ids.add(device.id());
        body.add("device_ids", ids);
        // Match LyricsZymu's transfer behavior: activate the chosen device and
        // resume Spotify playback on it instead of only changing the remote target.
        body.addProperty("play", true);
        busy = true;
        request("PUT", API + "/me/player", body).whenComplete((ignored, error) -> {
            if (session != ACCOUNT_SESSION.get()) return;
            busy = false;
            if (error == null) {
                selectedDeviceId = device.id();
                status = "Playback dipindahkan ke " + device.name();
                // Re-read the provider's device list; playback polling will refresh
                // Now Playing, shuffle and repeat from Spotify's confirmed state.
                refreshDevices();
            } else {
                status = "Gagal memindahkan playback: " + playbackError(error);
                refreshDevices();
            }
        });
    }
    public static void searchTracks(String query) {
        query = query == null ? "" : query.trim();
        if (query.length() > 160) query = query.substring(0, 160).trim();
        if (query.isBlank()) {
            COLLECTION_REQUEST.incrementAndGet();
            collectionMode = "search";
            searchResults = List.of();
            libraryTracks = List.of();
            playlistTracks = List.of();
            selectedPlaylistName = "";
            return;
        }
        if (busy || !connected()) return;
        long requestId = COLLECTION_REQUEST.incrementAndGet();
        collectionMode = "search";
        searchResults = List.of();
        libraryTracks = List.of();
        playlistTracks = List.of();
        selectedPlaylistName = "";
        busy = true;
        status = "Mencari di Spotify…";
        search(query).whenComplete((json, error) -> {
            try {
                if (requestId != COLLECTION_REQUEST.get()) return;
                if (error != null) {
                    status = "Spotify search gagal: " + safeCause(error);
                    searchResults = List.of();
                    return;
                }
                JsonArray tracks = new JsonArray();
                if (json.has("tracks") && json.get("tracks").isJsonObject()) {
                    JsonElement items = json.getAsJsonObject("tracks").get("items");
                    if (items != null && items.isJsonArray()) tracks = items.getAsJsonArray();
                }
                ArrayList<SpotifyTrack> parsed = new ArrayList<>();
                for (JsonElement element : tracks) {
                    if (!element.isJsonObject()) continue;
                    JsonObject item = element.getAsJsonObject();
                    SpotifyTrack track = parseTrack(item);
                    if (track != null) parsed.add(track);
                }
                searchResults = Collections.unmodifiableList(parsed);
                status = parsed.size() + " hasil Spotify";
            } catch (RuntimeException parseError) {
                searchResults = List.of();
                status = "Respons pencarian Spotify tidak valid";
            } finally {
                if (requestId == COLLECTION_REQUEST.get()) busy = false;
            }
        });
    }
    public static void playTrack(SpotifyTrack track) {
        if (track == null || busy) return;
        if (!connected()) {
            openSpotifyUri(track.uri());
            status = "Membuka lagu di aplikasi Spotify";
            return;
        }
        long session = ACCOUNT_SESSION.get();
        busy = true;
        playTrack(track.uri()).whenComplete((ignored, error) -> {
            if (session != ACCOUNT_SESSION.get()) return;
            try {
                if (error == null) {
                    status = "Meminta Spotify memutar: " + track.title();
                } else {
                    String detail = playbackError(error);
                    if (detail.toLowerCase(java.util.Locale.ROOT).contains("premium")) {
                        openSpotifyUri(track.uri());
                        status = "Playback Web API tidak tersedia · membuka lagu di aplikasi Spotify";
                    } else if (detail.toLowerCase(java.util.Locale.ROOT).contains("perangkat playback")) {
                        openSpotifyUri(track.uri());
                        status = "Membangunkan aplikasi Spotify · pilih perangkat lalu coba lagi";
                    } else {
                        status = "Gagal memutar: " + detail;
                    }
                }
            } finally {
                busy = false;
                if (error == null) refreshPlaybackState();
            }
        });
    }
    /** Opens the Spotify app/deep link, following LyricsZymu mobile fallback behavior. */
    public static void wakeSpotifyApp() {
        openSpotifyUri("spotify:");
        status = "Membuka aplikasi Spotify…";
    }

    private static void openSpotifyUri(String spotifyUri) {
        if (spotifyUri == null || !spotifyUri.startsWith("spotify:")) return;
        IO.execute(() -> {
            try {
                Process process = new ProcessBuilder("am", "start", "-a",
                        "android.intent.action.VIEW", "-d", spotifyUri).redirectErrorStream(true).start();
                if (process.waitFor() == 0) return;
            } catch (Exception ignored) { }
            openBrowser(spotifyUri);
        });
    }

    public static boolean connected() { load(); return !refreshToken.isBlank(); }

    /** Disconnect the current Spotify account while retaining its configured Client ID. */
    public static synchronized void disconnect() {
        load();
        ACCOUNT_SESSION.incrementAndGet();
        COLLECTION_REQUEST.incrementAndGet();
        refreshToken = "";
        accessToken = "";
        accessExpiresAt = 0L;
        busy = false;
        authUrl = "";
        pendingVerifier = "";
        searchResults = List.of();
        libraryTracks = List.of();
        playlists = List.of();
        selectedPlaylistName = "";
        playlistTracks = List.of();
        collectionMode = "search";
        devices = List.of();
        selectedDeviceId = "";
        currentTitle = "";
        currentArtist = "";
        currentUri = "";
        currentDurationMs = 0L;
        currentProgressMs = 0L;
        currentProgressUpdatedAt = 0L;
        currentPlaying = false;
        hasCurrentTrack = false;
        shuffleEnabled = false;
        volumePercent = -1;
        repeatMode = "off";
        status = "Spotify terputus · Client ID tetap tersimpan";
        save();
    }

    public static void login() {
        load();
        if (clientId.isBlank()) {
            status = "Isi Spotify Developer Client ID terlebih dahulu";
            return;
        }
        if (busy) return;
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Menyiapkan login Spotify…";
        IO.execute(() -> loginFlow(session));
    }

    private static void loginFlow(long session) {
        if (session != ACCOUNT_SESSION.get()) return;
        try (ServerSocket server = new ServerSocket()) {
            server.setReuseAddress(true);
            byte[] random = new byte[48];
            new SecureRandom().nextBytes(random);
            String verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            byte[] stateBytes = new byte[18];
            new SecureRandom().nextBytes(stateBytes);
            String state = Base64.getUrlEncoder().withoutPadding().encodeToString(stateBytes);
            pendingVerifier = verifier;
            authUrl = "https://accounts.spotify.com/authorize?client_id=" + enc(clientId)
                    + "&response_type=code&redirect_uri=" + enc(REDIRECT_URI)
                    + "&scope=" + enc(SCOPES) + "&code_challenge_method=S256"
                    + "&code_challenge=" + enc(challenge) + "&state=" + enc(state);
            try {
                server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 8789), 4);
            } catch (java.io.IOException bindError) {
                // Zalith may already occupy the loopback callback port. Still open OAuth so
                // the user can copy the redirected callback URL into Nebula manually.
                openBrowser(authUrl);
                throw new IllegalStateException("Port 8789 tidak bisa dipakai. Setelah login, salin URL callback dari browser lalu tempel di Nebula.", bindError);
            }
            server.setSoTimeout(300_000);
            openBrowser(authUrl);
            String code = null;
            String oauthError = null;
            while (code == null && oauthError == null && session == ACCOUNT_SESSION.get()) {
                try (Socket socket = server.accept()) {
                    socket.setSoTimeout(8_000);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(
                            socket.getInputStream(), StandardCharsets.UTF_8));
                    String requestLine = reader.readLine();
                    String target = requestLine == null || requestLine.split(" ").length < 2
                            ? "/" : requestLine.split(" ")[1];
                    String line;
                    while ((line = reader.readLine()) != null && !line.isEmpty()) { }
                    if (!target.startsWith("/callback")) {
                        writeCallbackResponse(socket, "404 Not Found", "Not found");
                        continue;
                    }
                    Map<String, String> query = parseQuery(target);
                    if (!state.equals(query.getOrDefault("state", ""))) {
                        writeCallbackResponse(socket, "400 Bad Request", "Wrong state. Return to Nebula and try again.");
                        continue;
                    }
                    oauthError = query.getOrDefault("error", "");
                    code = query.get("code");
                    if (oauthError.isBlank() && (code == null || code.isBlank())) {
                        writeCallbackResponse(socket, "400 Bad Request", "Spotify authorization code missing.");
                        code = null;
                        continue;
                    }
                    writeCallbackResponse(socket, "200 OK", oauthError.isBlank()
                            ? "Spotify connected. Return to Zalith Launcher / Minecraft."
                            : "Spotify login cancelled: " + oauthError);
                }
            }
            if (session != ACCOUNT_SESSION.get()) return;
            if (oauthError != null && !oauthError.isBlank())
                throw new IllegalStateException("Spotify login ditolak: " + oauthError);
            if (code == null || code.isBlank()) throw new IllegalStateException("Authorization code tidak ditemukan");
            exchangeCode(code, verifier);
            if (session == ACCOUNT_SESSION.get()) {
                pendingVerifier = "";
                status = "Spotify terhubung";
            }
        } catch (Exception error) {
            if (session == ACCOUNT_SESSION.get()) status = "Login Spotify gagal: " + safe(error)
                    + " · Jika browser sudah redirect, tempel URL callback di bawah.";
        } finally {
            if (session == ACCOUNT_SESSION.get()) busy = false;
        }
    }

    private static void writeCallbackResponse(Socket socket, String httpStatus, String message) throws Exception {
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + httpStatus + "\r\nContent-Type: text/plain; charset=utf-8\r\n"
                + "Connection: close\r\nContent-Length: " + body.length + "\r\n\r\n";
        OutputStream output = socket.getOutputStream();
        output.write(headers.getBytes(StandardCharsets.UTF_8));
        output.write(body);
        output.flush();
    }

    /** Manual callback fallback copied from LyricsZymu for Android launchers. */
    public static void completeFromCallbackUrl(String callbackUrl) {
        load();
        String raw = callbackUrl == null ? "" : callbackUrl.trim();
        if (raw.isBlank()) {
            status = "Tempel URL callback Spotify terlebih dahulu";
            return;
        }
        String code = "";
        try {
            int queryStart = raw.indexOf('?');
            String query = queryStart >= 0 ? raw.substring(queryStart + 1) : raw;
            int fragment = query.indexOf('#');
            if (fragment >= 0) query = query.substring(0, fragment);
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                if (java.net.URLDecoder.decode(parts[0], StandardCharsets.UTF_8).equals("code")) {
                    code = parts.length > 1
                            ? java.net.URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                    break;
                }
            }
        } catch (RuntimeException ignored) { }
        if (code.isBlank() && !raw.contains("://") && !raw.contains("=") && raw.length() > 20) code = raw;
        String verifier = pendingVerifier;
        if (code.isBlank()) {
            status = "Authorization code tidak ditemukan di URL yang ditempel";
            return;
        }
        if (verifier.isBlank()) {
            status = "Tekan Connect dulu sebelum menempel URL callback";
            return;
        }
        if (!busy) busy = true;
        status = "Menghubungkan akun Spotify dari callback…";
        final String authCode = code;
        final long session = ACCOUNT_SESSION.get();
        Thread callbackWorker = new Thread(() -> {
            try {
                if (session != ACCOUNT_SESSION.get()) return;
                exchangeCode(authCode, verifier);
                if (session == ACCOUNT_SESSION.get()) {
                    pendingVerifier = "";
                    status = "Spotify terhubung";
                }
            } catch (Exception error) {
                if (session == ACCOUNT_SESSION.get()) status = "Gagal menukar callback Spotify: " + safe(error);
            } finally {
                if (session == ACCOUNT_SESSION.get()) busy = false;
            }
        }, "Nebula-Spotify-Callback");
        callbackWorker.setDaemon(true);
        callbackWorker.start();
    }

    public static CompletableFuture<JsonObject> search(String query) {
        String clean = query == null ? "" : query.trim();
        if (clean.isBlank()) return CompletableFuture.failedFuture(
                new IllegalArgumentException("Kata pencarian Spotify kosong"));
        if (clean.length() > 160) clean = clean.substring(0, 160).trim();
        return request("GET", API + "/search?type=track&limit=20&q=" + enc(clean), null);
    }

    public static CompletableFuture<JsonObject> playbackState() {
        return request("GET", API + "/me/player", null);
    }

    public static CompletableFuture<JsonObject> playTrack(String spotifyUri) {
        if (spotifyUri == null || !spotifyUri.matches("spotify:track:[A-Za-z0-9]+")) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Spotify track URI tidak valid"));
        }
        JsonObject body = new JsonObject();
        JsonArray uris = new JsonArray();
        uris.add(spotifyUri);
        body.add("uris", uris);
        String endpoint = API + "/me/player/play";
        if (!selectedDeviceId.isBlank()) endpoint += "?device_id=" + enc(selectedDeviceId);
        return requestWithDeviceFallback("PUT", endpoint, body);
    }

    public static CompletableFuture<JsonObject> control(String action) {
        return switch (action == null ? "" : action) {
            case "pause" -> requestWithDeviceFallback("PUT", API + "/me/player/pause", null);
            case "next" -> requestWithDeviceFallback("POST", API + "/me/player/next", null);
            case "previous" -> requestWithDeviceFallback("POST", API + "/me/player/previous", null);
            case "resume" -> requestWithDeviceFallback("PUT", API + "/me/player/play", null);
            case "shuffle_on" -> requestWithDeviceFallback("PUT", API + "/me/player/shuffle?state=true", null);
            case "shuffle_off" -> requestWithDeviceFallback("PUT", API + "/me/player/shuffle?state=false", null);
            case "repeat_off" -> requestWithDeviceFallback("PUT", API + "/me/player/repeat?state=off", null);
            case "repeat_context" -> requestWithDeviceFallback("PUT", API + "/me/player/repeat?state=context", null);
            case "repeat_track" -> requestWithDeviceFallback("PUT", API + "/me/player/repeat?state=track", null);
            default -> CompletableFuture.failedFuture(new IllegalArgumentException("Spotify action tidak dikenal"));
        };
    }

    /** Set the active Spotify device volume, clamped to the Web API range. */
    public static void setVolumePercent(int requestedVolume) {
        if (!connected()) { status = "Hubungkan Spotify terlebih dahulu"; return; }
        if (busy) return;
        int target = Math.max(0, Math.min(100, requestedVolume));
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Mengatur volume Spotify…";
        String deviceQuery = selectedDeviceId.isBlank() ? "" : "&device_id=" + enc(selectedDeviceId);
        requestWithDeviceFallback("PUT", API + "/me/player/volume?volume_percent=" + target + deviceQuery, null).whenComplete((ignored, error) -> {
            try {
                if (session != ACCOUNT_SESSION.get()) return;
                if (error == null) {
                    volumePercent = target;
                    if (target > 0) lastAudibleVolume = target;
                    status = "Volume Spotify: " + target + "%";
                } else {
                    status = "Gagal mengatur volume: " + playbackError(error);
                }
            } finally {
                if (session == ACCOUNT_SESSION.get()) busy = false;
            }
        });
    }

    /** Toggle mute while remembering the last non-zero volume, like LyricsZymu. */
    public static void toggleMute() {
        if (!connected()) { status = "Hubungkan Spotify terlebih dahulu"; return; }
        int target = muted() ? Math.max(15, Math.min(100, lastAudibleVolume)) : 0;
        setVolumePercent(target);
    }

    /** Fire a playback command from the Lyrics page and surface a readable result. */
    public static void controlPlayback(String action) {
        if (!("pause".equals(action) || "resume".equals(action)
                || "next".equals(action) || "previous".equals(action)
                || "shuffle_on".equals(action) || "shuffle_off".equals(action)
                || "repeat_off".equals(action) || "repeat_context".equals(action) || "repeat_track".equals(action))) {
            status = "Perintah kontrol Spotify tidak dikenal";
            return;
        }
        if (!connected()) {
            status = "Hubungkan Spotify terlebih dahulu";
            return;
        }
        if (busy) {
            status = "Spotify sedang memproses perintah sebelumnya";
            return;
        }
        long session = ACCOUNT_SESSION.get();
        busy = true;
        status = "Mengirim perintah Spotify…";
        control(action).whenComplete((ignored, error) -> {
            if (session != ACCOUNT_SESSION.get()) return;
            try {
                if (error == null) {
                    status = switch (action) {
                        case "pause" -> "Spotify dijeda";
                        case "resume" -> "Spotify dilanjutkan";
                        case "next" -> "Spotify: next track";
                        case "previous" -> "Spotify: previous track";
                        case "shuffle_on" -> "Spotify shuffle aktif";
                        case "shuffle_off" -> "Spotify shuffle nonaktif";
                        case "repeat_off" -> "Spotify repeat nonaktif";
                        case "repeat_context" -> "Spotify repeat playlist";
                        case "repeat_track" -> "Spotify repeat lagu";
                        default -> "Perintah Spotify selesai";
                    };
                } else {
                    status = "Kontrol Spotify gagal: " + playbackError(error);
                }
            } finally {
                busy = false;
                if (error == null) refreshPlaybackState();
            }
        });
    }

    /**
     * Collect paginated Spotify collection results without blocking the client thread.
     * The page count is bounded so very large libraries cannot monopolize the single IO worker.
     */
    private static CompletableFuture<JsonArray> requestAllItems(String firstUrl, String itemsKey, int maxPages) {
        JsonArray collected = new JsonArray();
        java.util.Set<String> visited = java.util.concurrent.ConcurrentHashMap.newKeySet();
        return requestItemsPage(firstUrl, itemsKey, Math.max(1, Math.min(8, maxPages)), collected, visited)
                .thenApply(ignored -> collected);
    }

    private static CompletableFuture<Void> requestItemsPage(String url, String itemsKey,
                                                              int remainingPages, JsonArray collected,
                                                              java.util.Set<String> visited) {
        if (remainingPages <= 0 || !isSpotifyApiUrl(url) || !visited.add(url)) {
            return CompletableFuture.completedFuture(null);
        }
        return request("GET", url, null).thenCompose(json -> {
            JsonElement rawItems = json.get(itemsKey);
            if (rawItems != null && rawItems.isJsonArray()) {
                for (JsonElement item : rawItems.getAsJsonArray()) collected.add(item.deepCopy());
            }
            String next = value(json, "next");
            return requestItemsPage(next, itemsKey, remainingPages - 1, collected, visited);
        });
    }

    private static boolean isSpotifyApiUrl(String value) {
        if (value == null || value.isBlank()) return false;
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && "api.spotify.com".equalsIgnoreCase(uri.getHost())
                    && uri.getPath() != null && uri.getPath().startsWith("/v1/");
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /** Retry playback once after selecting an available device, as in LyricsZymu. */
    private static CompletableFuture<JsonObject> requestWithDeviceFallback(String method, String url, JsonObject body) {
        return request(method, url, body).handle((result, error) -> {
            if (error == null) return CompletableFuture.completedFuture(result);
            if (!safeCause(error).contains("HTTP 404")) return CompletableFuture.<JsonObject>failedFuture(error);
            return request("GET", API + "/me/player/devices", null).thenCompose(deviceJson -> {
                JsonArray entries = deviceJson.has("devices") && deviceJson.get("devices").isJsonArray()
                        ? deviceJson.getAsJsonArray("devices") : new JsonArray();
                JsonObject chosen = null;
                for (JsonElement element : entries) {
                    if (!element.isJsonObject()) continue;
                    JsonObject candidate = element.getAsJsonObject();
                    if (value(candidate, "id").isBlank()) continue;
                    if (booleanValue(candidate, "is_active", false)) { chosen = candidate; break; }
                    if (chosen == null || "Smartphone".equalsIgnoreCase(value(candidate, "type"))) chosen = candidate;
                }
                if (chosen == null) return CompletableFuture.<JsonObject>failedFuture(error);
                selectedDeviceId = value(chosen, "id");
                status = "Perangkat otomatis dipilih: " + value(chosen, "name");
                String withoutOldDevice = url.replaceAll("([?&])device_id=[^&]*", "$1")
                        .replace("?&", "?").replaceAll("[?&]$", "");
                String retryUrl = withoutOldDevice + (withoutOldDevice.contains("?") ? "&" : "?")
                        + "device_id=" + enc(selectedDeviceId);
                return request(method, retryUrl, body);
            });
        }).thenCompose(future -> future);
    }

    private static CompletableFuture<JsonObject> request(String method, String url, JsonObject body) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String token = token();
                if (token == null) throw new IllegalStateException("Spotify belum login");
                return httpJson(method, url, body, "Bearer " + token);
            } catch (Exception error) {
                // Request owners publish their own completion status. Writing here from
                // the shared IO worker can overwrite a newer UI state after a stale failure.
                throw new RuntimeException(error);
            }
        }, IO);
    }

    private static JsonObject httpJson(String method, String url, JsonObject body, String authorization) throws Exception {
        boolean retryableRequest = "GET".equalsIgnoreCase(method);
        Exception lastFailure = null;
        for (int attempt = 0; attempt < (retryableRequest ? 2 : 1); attempt++) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(12000);
                connection.setRequestMethod(method);
                connection.setRequestProperty("Authorization", authorization);
                connection.setRequestProperty("Accept", "application/json");
                if (body != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                int code = connection.getResponseCode();
                if (code == 204) return new JsonObject();
                InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
                String response = stream == null ? "" : readText(stream, 1_000_000);
                if (code < 200 || code >= 300) {
                    IllegalStateException failure = new IllegalStateException(
                            "Spotify API HTTP " + code + ": " + explainApiError(code, response));
                    if (attempt == 0 && retryableRequest && isRetryableSpotifyCode(code)) lastFailure = failure;
                    else throw failure;
                } else {
                    return response.isBlank() ? new JsonObject() : JsonParser.parseString(response).getAsJsonObject();
                }
            } catch (IOException error) {
                if (attempt != 0 || !retryableRequest) throw error;
                lastFailure = error;
            } finally {
                if (connection != null) connection.disconnect();
            }
            try {
                Thread.sleep(400L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
        if (lastFailure != null) throw lastFailure;
        throw new IOException("Spotify API request failed");
    }

    private static boolean isRetryableSpotifyCode(int code) {
        return code == 429 || code == 500 || code == 502 || code == 503 || code == 504;
    }

    private static String readText(InputStream input, int limit) throws Exception {
        try (InputStream in = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int total = 0, count;
            while ((count = in.read(buffer)) != -1 && total < limit) {
                int accepted = Math.min(count, limit - total);
                out.write(buffer, 0, accepted);
                total += accepted;
            }
            return out.toString(StandardCharsets.UTF_8);
        }
    }

    private static synchronized String token() throws Exception {
        load();
        if (refreshToken.isBlank()) return null;
        if (!accessToken.isBlank() && System.currentTimeMillis() < accessExpiresAt - 60_000L) return accessToken;
        JsonObject response = postForm(TOKEN_URL, "grant_type=refresh_token&refresh_token=" + enc(refreshToken)
                + "&client_id=" + enc(clientId));
        accessToken = value(response, "access_token");
        long expires = number(response, "expires_in", 3600L);
        accessExpiresAt = System.currentTimeMillis() + expires * 1000L;
        String replacement = value(response, "refresh_token");
        if (!replacement.isBlank()) refreshToken = replacement;
        if (accessToken.isBlank()) throw new IllegalStateException("Spotify tidak mengembalikan access token");
        save();
        return accessToken;
    }

    private static synchronized void exchangeCode(String code, String verifier) throws Exception {
        JsonObject response = postForm(TOKEN_URL, "grant_type=authorization_code&code=" + enc(code)
                + "&redirect_uri=" + enc(REDIRECT_URI) + "&client_id=" + enc(clientId)
                + "&code_verifier=" + enc(verifier));
        accessToken = value(response, "access_token");
        refreshToken = value(response, "refresh_token");
        accessExpiresAt = System.currentTimeMillis() + number(response, "expires_in", 3600L) * 1000L;
        if (refreshToken.isBlank()) throw new IllegalStateException("Spotify tidak mengembalikan refresh token");
        save();
    }

    private static JsonObject postForm(String url, String form) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(12000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(form.getBytes(StandardCharsets.UTF_8));
            }
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
            String response = stream == null ? "" : readText(stream, 1_000_000);
            if (code < 200 || code >= 300)
                throw new IllegalStateException("Spotify token HTTP " + code + ": " + explainApiError(code, response));
            return JsonParser.parseString(response).getAsJsonObject();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static synchronized void load() {
        try {
            if (!Files.exists(STORE)) return;
            JsonObject json = JsonParser.parseString(Files.readString(STORE)).getAsJsonObject();
            String savedClientId = value(json, "clientId");
            clientId = savedClientId.isBlank() ? DEFAULT_CLIENT_ID : savedClientId;
            refreshToken = value(json, "refreshToken");
        } catch (Exception error) {
            status = "Tidak bisa membaca spotify.json: " + safe(error);
        }
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(STORE.getParent());
            JsonObject json = new JsonObject();
            json.addProperty("clientId", clientId);
            json.addProperty("refreshToken", refreshToken);
            Files.writeString(STORE, json.toString());
        } catch (Exception error) {
            status = "Tidak bisa menyimpan Spotify: " + safe(error);
        }
    }

    private static void openBrowser(String url) {
        if (url == null || url.isBlank()) {
            status = "URL login Spotify kosong";
            return;
        }
        URI target;
        try {
            target = URI.create(url);
            if (!"https".equalsIgnoreCase(target.getScheme())
                    || !"accounts.spotify.com".equalsIgnoreCase(target.getHost())) {
                status = "URL login Spotify tidak valid";
                return;
            }
        } catch (IllegalArgumentException invalid) {
            status = "URL login Spotify tidak valid";
            return;
        }

        // Use Minecraft's platform opener first. This is the supported cross-platform
        // route and lets the active launcher handle Android as well as desktop systems.
        for (String className : new String[]{"net.minecraft.Util", "net.minecraft.util.Util"}) {
            try {
                Class<?> utilClass = Class.forName(className);
                Object platform = null;
                for (java.lang.reflect.Method method : utilClass.getMethods()) {
                    if ((method.getName().equals("getPlatform")
                            || method.getName().equals("getOperatingSystem"))
                            && method.getParameterCount() == 0) {
                        platform = method.invoke(null);
                        if (platform != null) break;
                    }
                }
                if (platform == null) continue;
                for (java.lang.reflect.Method method : platform.getClass().getMethods()) {
                    if (!method.getName().equals("openUri") && !method.getName().equals("open")) continue;
                    if (method.getParameterCount() != 1) continue;
                    Class<?> parameter = method.getParameterTypes()[0];
                    if (parameter == URI.class) method.invoke(platform, target);
                    else if (parameter == String.class) method.invoke(platform, url);
                    else continue;
                    status = "Browser dibuka · lanjutkan login Spotify";
                    return;
                }
            } catch (Throwable ignored) { }
        }

        // Standard desktop JVM fallback.
        try {
            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(target);
                status = "Browser dibuka · lanjutkan login Spotify";
                return;
            }
        } catch (Throwable ignored) { }

        // Android/Zalith fallback when the platform opener is unavailable.
        try {
            Process process = new ProcessBuilder("am", "start", "-a",
                    "android.intent.action.VIEW", "-c",
                    "android.intent.category.BROWSABLE", "-d", url)
                    .redirectErrorStream(true).start();
            if (process.waitFor(8, java.util.concurrent.TimeUnit.SECONDS)
                    && process.exitValue() == 0) {
                status = "Browser dibuka · lanjutkan login Spotify";
                return;
            }
        } catch (Throwable ignored) { }

        status = "Tidak bisa membuka browser otomatis. Buka URL login Spotify secara manual: " + url;
    }

    private static Map<String, String> parseQuery(String target) {
        java.util.HashMap<String, String> values = new java.util.HashMap<>();
        int index = target.indexOf('?');
        if (index < 0) return values;
        for (String pair : target.substring(index + 1).split("&")) {
            String[] parts = pair.split("=", 2);
            values.put(java.net.URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    parts.length > 1 ? java.net.URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
        }
        return values;
    }

    private static String enc(String value) { return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8); }
    private static String value(JsonObject json, String key) {
        return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsString() : "";
    }
    private static long number(JsonObject json, String key, long fallback) {
        try { return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsLong() : fallback; }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static boolean booleanValue(JsonObject json, String key, boolean fallback) {
        try {
            if (!json.has(key) || json.get(key).isJsonNull()) return fallback;
            return json.get(key).getAsBoolean();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
    private static String safeCause(Throwable error) {
        Throwable cause = error.getCause() == null ? error : error.getCause();
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName()
                : message.length() > 120 ? message.substring(0, 120) : message;
    }
    private static String playbackError(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        String message = cause.getMessage();
        if (message == null || message.isBlank()) return cause.getClass().getSimpleName();
        if (message.contains("HTTP 404")) return "tidak ada perangkat aktif. Buka Spotify lalu Refresh devices.";
        if (message.contains("HTTP 403")) return "akses ditolak. Periksa akun Premium dan izin playback.";
        if (message.contains("HTTP 401")) return "sesi kedaluwarsa. Hubungkan ulang Spotify.";
        return message.length() > 120 ? message.substring(0, 120) : message;
    }

    private static String explainApiError(int code, String response) {
        String detail = response == null ? "" : response.trim();
        try {
            JsonObject root = JsonParser.parseString(detail).getAsJsonObject();
            if (root.has("error") && root.get("error").isJsonObject()) {
                String message = value(root.getAsJsonObject("error"), "message");
                if (!message.isBlank()) detail = message;
            } else if (root.has("error_description")) {
                detail = value(root, "error_description");
            }
        } catch (RuntimeException ignored) { }
        if (code == 404) return "perangkat playback tidak ditemukan" + (detail.isBlank() ? "" : " · " + detail);
        if (code == 403) return "Spotify menolak playback; cek akun Premium/izin" + (detail.isBlank() ? "" : " · " + detail);
        if (code == 401) return "otorisasi tidak valid atau kedaluwarsa" + (detail.isBlank() ? "" : " · " + detail);
        return detail.isBlank() ? "permintaan gagal" : detail;
    }

    public record SpotifyDevice(String id, String name, String type, boolean active) { }

    public record SpotifyPlaylist(String id, String name, int trackCount) { }

    public record SpotifyTrack(String uri, String title, String artist, long durationMs) {
        public String durationLabel() { long sec = Math.max(0, durationMs / 1000L); return String.format(java.util.Locale.ROOT, "%d:%02d", sec / 60, sec % 60); }
    }

    private static String safe(Exception error) {
        String message = error.getMessage();
        return message == null || message.isBlank() ? error.getClass().getSimpleName()
                : message.length() > 120 ? message.substring(0, 120) : message;
    }
}
