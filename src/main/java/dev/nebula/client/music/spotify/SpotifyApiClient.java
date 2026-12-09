package dev.nebula.client.music.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Spotify Web API adapter. Authentication is deliberately delegated to a real OAuth session;
 * a missing/expired token is never treated as a connected account.
 *
 * Spotify playback endpoints are remote-device controls. Spotify may reject them when the
 * account has no Premium entitlement, no active device, or the requested scope is absent.
 */
public final class SpotifyApiClient implements AutoCloseable {
    private static final String API = "https://api.spotify.com/v1";
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;

    @FunctionalInterface
    public interface AccessTokenProvider {
        /** Returns a valid access token, refreshing it when necessary, or null when disconnected. */
        String accessToken() throws Exception;
    }

    private final AccessTokenProvider tokens;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Spotify-API");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean closed;

    public SpotifyApiClient(AccessTokenProvider tokens) {
        this.tokens = tokens;
    }

    public CompletableFuture<ApiResult<List<Track>>> searchTracks(String query, int limit) {
        String q = query == null ? "" : query.trim();
        int safeLimit = Math.max(1, Math.min(50, limit));
        if (q.isEmpty()) return done(ApiResult.failure("Enter a song title or artist."));
        return submit(() -> {
            JsonObject root = request("GET", "/search?type=track&limit=" + safeLimit
                    + "&q=" + encode(q), null);
            JsonObject tracks = object(root, "tracks");
            JsonArray items = array(tracks, "items");
            ArrayList<Track> results = new ArrayList<>();
            for (JsonElement element : items) {
                if (!element.isJsonObject()) continue;
                Track track = parseTrack(element.getAsJsonObject());
                if (track != null) results.add(track);
            }
            return ApiResult.success(List.copyOf(results));
        });
    }

    public CompletableFuture<ApiResult<Playback>> currentPlayback() {
        return submit(() -> {
            JsonObject root = request("GET", "/me/player", null);
            if (root == null || root.size() == 0) return ApiResult.failure("No active Spotify playback.");
            JsonObject item = object(root, "item");
            Track track = parseTrack(item);
            if (track == null) return ApiResult.failure("Spotify did not return a current track.");
            long progress = number(root, "progress_ms");
            boolean playing = bool(root, "is_playing");
            JsonObject device = object(root, "device");
            return ApiResult.success(new Playback(track, progress, playing,
                    string(device, "id"), string(device, "name"),
                    Math.max(0, integer(device, "volume_percent"))));
        });
    }

    public CompletableFuture<ApiResult<List<Device>>> devices() {
        return submit(() -> {
            JsonArray items = array(request("GET", "/me/player/devices", null), "devices");
            ArrayList<Device> results = new ArrayList<>();
            for (JsonElement element : items) {
                if (!element.isJsonObject()) continue;
                JsonObject device = element.getAsJsonObject();
                results.add(new Device(string(device, "id"), string(device, "name"),
                        string(device, "type"), bool(device, "is_active"),
                        bool(device, "is_restricted"), integer(device, "volume_percent")));
            }
            return ApiResult.success(List.copyOf(results));
        });
    }

    /** Transfers Spotify Connect playback to a device returned by /me/player/devices. */
    public CompletableFuture<ApiResult<Boolean>> transferPlayback(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            return done(ApiResult.failure("Choose a Spotify Connect device first."));
        }
        String body = "{\"device_ids\":[\"" + jsonEscape(deviceId) + "\"],\"play\":false}";
        return command("PUT", "/me/player", body);
    }
    public CompletableFuture<ApiResult<Boolean>> play(String deviceId, String spotifyUri) {
        String suffix = deviceQuery(deviceId);
        String body = spotifyUri == null || spotifyUri.isBlank() ? "{}"
                : "{\"uris\":[\"" + jsonEscape(spotifyUri) + "\"]}";
        return command("PUT", "/me/player/play" + suffix, body);
    }

    public CompletableFuture<ApiResult<Boolean>> pause(String deviceId) {
        return command("PUT", "/me/player/pause" + deviceQuery(deviceId), null);
    }

    public CompletableFuture<ApiResult<Boolean>> next(String deviceId) {
        return command("POST", "/me/player/next" + deviceQuery(deviceId), null);
    }

    public CompletableFuture<ApiResult<Boolean>> previous(String deviceId) {
        return command("POST", "/me/player/previous" + deviceQuery(deviceId), null);
    }

    public CompletableFuture<ApiResult<Boolean>> seek(String deviceId, long positionMs) {
        long safe = Math.max(0L, positionMs);
        return command("PUT", "/me/player/seek?position_ms=" + safe + deviceQuery(deviceId, true), null);
    }

    public CompletableFuture<ApiResult<Boolean>> setVolume(String deviceId, int volumePercent) {
        int safe = Math.max(0, Math.min(100, volumePercent));
        return command("PUT", "/me/player/volume?volume_percent=" + safe + deviceQuery(deviceId, true), null);
    }

    public CompletableFuture<ApiResult<Boolean>> addToQueue(String spotifyUri, String deviceId) {
        if (spotifyUri == null || !spotifyUri.startsWith("spotify:track:")) {
            return done(ApiResult.failure("Invalid Spotify track URI."));
        }
        return command("POST", "/me/player/queue?uri=" + encode(spotifyUri) + deviceQuery(deviceId), null);
    }

    public CompletableFuture<ApiResult<List<Playlist>>> playlists(int limit, String nextUrl) {
        int safeLimit = Math.max(1, Math.min(50, limit));
        String endpoint = nextUrl == null || nextUrl.isBlank()
                ? "/me/playlists?limit=" + safeLimit : nextUrl;
        if (!endpoint.startsWith("/") && !endpoint.startsWith(API + "/")) {
            return done(ApiResult.failure("Rejected non-Spotify playlist URL."));
        }
        return submit(() -> {
            JsonObject root = request("GET", endpoint, null);
            JsonArray items = array(root, "items");
            ArrayList<Playlist> results = new ArrayList<>();
            for (JsonElement element : items) {
                if (!element.isJsonObject()) continue;
                JsonObject playlist = element.getAsJsonObject();
                JsonArray images = array(playlist, "images");
                String image = images.size() > 0 && images.get(0).isJsonObject()
                        ? string(images.get(0).getAsJsonObject(), "url") : "";
                results.add(new Playlist(string(playlist, "id"), string(playlist, "name"),
                        string(object(playlist, "owner"), "display_name"),
                        integer(object(playlist, "tracks"), "total"), image, string(playlist, "uri")));
            }
            return ApiResult.success(List.copyOf(results));
        });
    }

    /**
     * Loads tracks from a Spotify playlist page. The next URL is accepted only when it
     * targets Spotify's API host, preventing a persisted/provider URL from becoming a
     * bearer-token exfiltration target.
     */
    public CompletableFuture<ApiResult<PlaylistPage>> playlistItems(
            String playlistId, int limit, String nextUrl
    ) {
        int safeLimit = Math.max(1, Math.min(100, limit));
        String endpoint;
        if (nextUrl == null || nextUrl.isBlank()) {
            String id = playlistId == null ? "" : playlistId.trim();
            if (!id.matches("[A-Za-z0-9]{10,64}")) {
                return done(ApiResult.failure("Invalid Spotify playlist ID."));
            }
            endpoint = "/playlists/" + encode(id) + "/items?limit=" + safeLimit;
        } else {
            if (!isSpotifyApiUrl(nextUrl)) {
                return done(ApiResult.failure("Rejected non-Spotify playlist pagination URL."));
            }
            endpoint = nextUrl;
        }
        return submit(() -> {
            JsonObject root = request("GET", endpoint, null);
            JsonArray items = array(root, "items");
            ArrayList<Track> tracks = new ArrayList<>();
            for (JsonElement element : items) {
                if (!element.isJsonObject()) continue;
                JsonObject wrapper = element.getAsJsonObject();
                JsonObject item = object(wrapper, "item");
                if (item.isEmpty()) item = object(wrapper, "track");
                Track track = parseTrack(item);
                if (track != null) tracks.add(track);
            }
            return ApiResult.success(new PlaylistPage(List.copyOf(tracks), string(root, "next")));
        });
    }

    private static boolean isSpotifyApiUrl(String value) {
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && "api.spotify.com".equalsIgnoreCase(uri.getHost())
                    && uri.getPath() != null && uri.getPath().startsWith("/v1/");
        } catch (RuntimeException invalid) {
            return false;
        }
    }

    private CompletableFuture<ApiResult<Boolean>> command(String method, String path, String body) {
        return submit(() -> {
            request(method, path, body);
            return ApiResult.success(Boolean.TRUE);
        });
    }

    private JsonObject request(String method, String path, String body) throws Exception {
        if (closed) throw new IllegalStateException("Spotify client is closed.");
        String token = tokens == null ? null : tokens.accessToken();
        if (token == null || token.isBlank()) throw new ApiException("Spotify is not authenticated.");
        String address = path.startsWith("https://") ? path : API + path;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(7000);
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Accept", "application/json");
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            if (status == 204) return new JsonObject();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String response = stream == null ? "" : readLimited(stream);
            if (status < 200 || status >= 300) {
                String providerMessage = "";
                try {
                    JsonObject error = JsonParser.parseString(response).getAsJsonObject();
                    JsonObject detail = object(error, "error");
                    providerMessage = string(detail, "message");
                    if (providerMessage.isBlank()) providerMessage = string(error, "message");
                } catch (RuntimeException ignored) { }
                String message;
                if (status == 401) {
                    message = "Spotify authorization expired or was rejected. Reconnect Spotify and try again.";
                } else if (status == 403) {
                    message = "Spotify denied this action. Playback may require Premium, an active Connect device, or the required account permission.";
                    if (!providerMessage.isBlank()) message += " Details: " + providerMessage;
                } else if (status == 404) {
                    message = "Spotify could not find the requested item or active playback device.";
                    if (!providerMessage.isBlank()) message += " Details: " + providerMessage;
                } else if (status == 429) {
                    long retryAfter = parseRetryAfter(connection.getHeaderField("Retry-After"));
                    message = retryAfter > 0
                            ? "Spotify rate limit reached. Try again in about " + retryAfter + " seconds."
                            : "Spotify rate limit reached. Wait briefly before trying again.";
                } else if (status >= 500) {
                    message = "Spotify service is temporarily unavailable (HTTP " + status + "). Try again later.";
                } else {
                    message = "Spotify API request failed (HTTP " + status + ").";
                    if (!providerMessage.isBlank()) message += " " + providerMessage;
                }
                throw new ApiException(message);
            }
            if (response.isBlank()) return new JsonObject();
            try {
                return JsonParser.parseString(response).getAsJsonObject();
            } catch (RuntimeException malformed) {
                throw new ApiException("Spotify returned an unreadable response. Please try again.");
            }
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static long parseRetryAfter(String value) {
        if (value == null || value.isBlank()) return 0L;
        try {
            return Math.max(0L, Math.min(3600L, Long.parseLong(value.trim())));
        } catch (NumberFormatException ignored) {
            try {
                java.time.ZonedDateTime retryAt = java.time.ZonedDateTime.parse(
                        value, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME);
                return Math.max(0L, Math.min(3600L,
                        java.time.Duration.between(java.time.Instant.now(), retryAt.toInstant()).getSeconds()));
            } catch (RuntimeException invalidDate) {
                return 0L;
            }
        }
    }

    private static String readLimited(InputStream stream) throws Exception {
        try (InputStream input = stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
                if (output.size() > MAX_RESPONSE_BYTES) throw new ApiException("Spotify response exceeded size limit.");
            }
            return output.toString(StandardCharsets.UTF_8);
        }
    }

    private <T> CompletableFuture<ApiResult<T>> submit(ThrowingSupplier<ApiResult<T>> supplier) {
        if (closed) return done(ApiResult.failure("Spotify client is closed."));
        return CompletableFuture.supplyAsync(() -> {
            try { return supplier.get(); }
            catch (Exception error) {
                if (error instanceof java.net.SocketTimeoutException) {
                    return ApiResult.failure("Spotify request timed out. Check your connection and try again.");
                }
                if (error instanceof java.io.IOException) {
                    return ApiResult.failure("Could not reach Spotify. Check your internet connection and try again.");
                }
                return ApiResult.failure(error.getMessage() == null
                        ? "Spotify request failed unexpectedly." : error.getMessage());
            }
        }, worker);
    }

    private static <T> CompletableFuture<ApiResult<T>> done(ApiResult<T> value) {
        return CompletableFuture.completedFuture(value);
    }

    private static Track parseTrack(JsonObject item) {
        if (item == null || item.size() == 0) return null;
        String id = string(item, "id");
        String name = string(item, "name");
        if (id.isBlank() || name.isBlank()) return null;
        ArrayList<String> artists = new ArrayList<>();
        for (JsonElement element : array(item, "artists")) {
            if (element.isJsonObject()) artists.add(string(element.getAsJsonObject(), "name"));
        }
        JsonObject album = object(item, "album");
        JsonArray images = array(album, "images");
        String cover = images.size() > 0 && images.get(0).isJsonObject()
                ? string(images.get(0).getAsJsonObject(), "url") : "";
        return new Track(id, string(item, "uri"), name, String.join(", ", artists),
                string(album, "name"), number(item, "duration_ms"), cover);
    }

    private static String deviceQuery(String deviceId) { return deviceQuery(deviceId, false); }

    private static String deviceQuery(String deviceId, boolean hasQuery) {
        return deviceId == null || deviceId.isBlank() ? "" : (hasQuery ? "&" : "?") + "device_id=" + encode(deviceId);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement element = parent == null ? null : parent.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
    }

    private static JsonArray array(JsonObject parent, String key) {
        JsonElement element = parent == null ? null : parent.get(key);
        return element != null && element.isJsonArray() ? element.getAsJsonArray() : new JsonArray();
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object == null ? null : object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    private static long number(JsonObject object, String key) {
        try { return object.get(key).getAsLong(); } catch (Exception ignored) { return 0L; }
    }

    private static int integer(JsonObject object, String key) {
        try { return object.get(key).getAsInt(); } catch (Exception ignored) { return 0; }
    }

    private static boolean bool(JsonObject object, String key) {
        try { return object.get(key).getAsBoolean(); } catch (Exception ignored) { return false; }
    }

    @Override
    public void close() {
        closed = true;
        worker.shutdownNow();
    }

    @FunctionalInterface
    private interface ThrowingSupplier<T> { T get() throws Exception; }

    public record Track(String id, String uri, String title, String artist, String album,
                        long durationMs, String coverUrl) { }
    public record Playback(Track track, long progressMs, boolean playing, String deviceId,
                           String deviceName, int volumePercent) { }
    public record Device(String id, String name, String type, boolean active,
                         boolean restricted, int volumePercent) { }
    public record Playlist(String id, String name, String owner, int trackCount,
                           String coverUrl, String uri) { }
    public record PlaylistPage(List<Track> tracks, String nextUrl) { }
    public record ApiResult<T>(T value, String error) {
        public boolean success() { return error == null || error.isBlank(); }
        public static <T> ApiResult<T> success(T value) { return new ApiResult<>(value, ""); }
        public static <T> ApiResult<T> failure(String error) { return new ApiResult<>(null, error); }
    }
    private static final class ApiException extends Exception {
        private ApiException(String message) { super(message); }
    }
}
