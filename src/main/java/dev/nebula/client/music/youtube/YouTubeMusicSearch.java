package dev.nebula.client.music.youtube;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Android-friendly YouTube Music catalog client.
 *
 * Search is performed away from the Minecraft thread. This class only resolves catalog metadata;
 * it deliberately does not claim that a catalog URL is a playable audio stream.
 */
public final class YouTubeMusicSearch implements AutoCloseable {
    private static final String SEARCH_ENDPOINT =
            "https://music.youtube.com/youtubei/v1/search?prettyPrint=false";
    private static final String CLIENT_VERSION = "1.20240101.01.00";
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_RESULTS = 40;
    private static final long CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(5);

    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-YouTubeMusic-Search");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<String, CacheEntry> cache = new LinkedHashMap<>(24, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > 24;
        }
    };
    private volatile boolean closed;

    public CompletableFuture<SearchResult> search(String query) {
        String normalized = query == null ? "" : query.trim().replaceAll("\\s+", " ");
        if (normalized.isEmpty() || closed) {
            return CompletableFuture.completedFuture(new SearchResult(List.of(), "", "Enter a song title or artist."));
        }

        String key = normalized.toLowerCase(java.util.Locale.ROOT);
        synchronized (cache) {
            CacheEntry hit = cache.get(key);
            if (hit != null && hit.expiresAtMs > System.currentTimeMillis()) {
                return CompletableFuture.completedFuture(hit.result);
            }
            if (hit != null) cache.remove(key);
        }

        return CompletableFuture.supplyAsync(() -> {
            if (closed) return new SearchResult(List.of(), "", "Search service is closed.");
            SearchResult result = request(normalized);
            if (!closed && result.error().isEmpty()) {
                synchronized (cache) {
                    cache.put(key, new CacheEntry(result, System.currentTimeMillis() + CACHE_TTL_MS));
                }
            }
            return result;
        }, worker);
    }

    /**
     * Loads the next page using the continuation token returned by {@link #search(String)}.
     * The token is opaque and must be passed back unchanged by the caller.
     */
    public CompletableFuture<SearchResult> loadMore(String query, String continuationToken) {
        String normalized = query == null ? "" : query.trim().replaceAll("\\s+", " ");
        String token = continuationToken == null ? "" : continuationToken.trim();
        if (normalized.isEmpty() || token.isEmpty() || closed) {
            return CompletableFuture.completedFuture(new SearchResult(List.of(), "", "No more YouTube Music results."));
        }

        String key = normalized.toLowerCase(java.util.Locale.ROOT) + "\\npage:" + token;
        synchronized (cache) {
            CacheEntry hit = cache.get(key);
            if (hit != null && hit.expiresAtMs > System.currentTimeMillis()) return CompletableFuture.completedFuture(hit.result);
            if (hit != null) cache.remove(key);
        }

        return CompletableFuture.supplyAsync(() -> {
            if (closed) return new SearchResult(List.of(), "", "Search service is closed.");
            SearchResult result = request(normalized, token);
            if (!closed && result.error().isEmpty()) {
                synchronized (cache) {
                    cache.put(key, new CacheEntry(result, System.currentTimeMillis() + CACHE_TTL_MS));
                }
            }
            return result;
        }, worker);
    }

    private SearchResult request(String query) {
        return request(query, "");
    }

    private SearchResult request(String query, String continuationToken) {
        HttpURLConnection connection = null;
        try {
            JsonObject client = new JsonObject();
            client.addProperty("clientName", "WEB_REMIX");
            client.addProperty("clientVersion", CLIENT_VERSION);
            JsonObject context = new JsonObject();
            context.add("client", client);
            JsonObject payload = new JsonObject();
            payload.add("context", context);
            if (continuationToken == null || continuationToken.isEmpty()) {
                payload.addProperty("query", query);
                // Music filter: songs, not albums, artists, or user-generated playlists.
                payload.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
            } else {
                payload.addProperty("continuation", continuationToken);
            }

            connection = (HttpURLConnection) URI.create(SEARCH_ENDPOINT).toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(7000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Origin", "https://music.youtube.com");
            connection.setRequestProperty("Referer", "https://music.youtube.com/");
            connection.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0.0.0 Mobile Safari/537.36");

            byte[] request = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(request);
            }

            int status = connection.getResponseCode();
            InputStream response = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            if (response == null) {
                return new SearchResult(List.of(), "", "YouTube Music returned HTTP " + status + ".");
            }
            String body;
            try (InputStream input = response; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                    if (output.size() > MAX_RESPONSE_BYTES) {
                        return new SearchResult(List.of(), "", "Search response exceeded the size limit.");
                    }
                }
                body = output.toString(StandardCharsets.UTF_8);
            }
            if (status < 200 || status >= 300) {
                return new SearchResult(List.of(), "", "YouTube Music returned HTTP " + status + ".");
            }
            return parse(body);
        } catch (Exception exception) {
            return new SearchResult(List.of(), "", "YouTube Music search failed: "
                    + (exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage()));
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** Public for deterministic fixture tests without making a network request. */
    public static SearchResult parse(String json) {
        if (json == null || json.isBlank()) return new SearchResult(List.of(), "", "Empty search response.");
        try {
            JsonElement root = JsonParser.parseString(json);
            ArrayList<JsonObject> renderers = new ArrayList<>();
            collectMusicItems(root, renderers);
            String continuation = findContinuation(root);
            LinkedHashSet<String> seen = new LinkedHashSet<>();
            ArrayList<Track> tracks = new ArrayList<>();

            for (JsonObject renderer : renderers) {
                String videoId = findVideoId(renderer);
                if (videoId.isEmpty() || !seen.add(videoId)) continue;

                JsonArray columns = array(renderer, "flexColumns");
                String title = columns.size() > 0 ? flexText(columns.get(0)) : "";
                String metadata = columns.size() > 1 ? flexText(columns.get(1)) : "";
                if (title.isBlank()) continue;

                String artist = "";
                String album = "";
                long durationMs = 0L;
                for (String part : metadata.split("\\s*•\\s*")) {
                    String value = part.trim();
                    if (value.isEmpty() || value.equalsIgnoreCase("Song") || value.equalsIgnoreCase("Video")) continue;
                    long parsedDuration = parseDuration(value);
                    if (parsedDuration > 0L) durationMs = parsedDuration;
                    else if (artist.isEmpty()) artist = value;
                    else if (album.isEmpty()) album = value;
                }

                String thumbnail = findThumbnail(renderer);
                tracks.add(new Track(videoId, title, artist, album, durationMs, thumbnail,
                        "https://music.youtube.com/watch?v=" + videoId));
                if (tracks.size() >= MAX_RESULTS) break;
            }

            return new SearchResult(List.copyOf(tracks), continuation, "");
        } catch (RuntimeException exception) {
            return new SearchResult(List.of(), "", "Could not parse YouTube Music results: " + exception.getMessage());
        }
    }

    private static void collectMusicItems(JsonElement element, List<JsonObject> output) {
        if (element == null || element.isJsonNull()) return;
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectMusicItems(child, output);
            return;
        }
        if (!element.isJsonObject()) return;
        JsonObject object = element.getAsJsonObject();
        JsonElement item = object.get("musicResponsiveListItemRenderer");
        if (item != null && item.isJsonObject()) output.add(item.getAsJsonObject());
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            collectMusicItems(entry.getValue(), output);
        }
    }

    private static String findVideoId(JsonObject renderer) {
        String fromOverlay = nestedString(renderer,
                "overlay", "musicItemThumbnailOverlayRenderer", "content",
                "musicPlayButtonRenderer", "playNavigationEndpoint", "watchEndpoint", "videoId");
        if (!fromOverlay.isEmpty()) return fromOverlay;
        return nestedString(renderer, "playlistItemData", "videoId");
    }

    private static String flexText(JsonElement column) {
        JsonObject flex = nestedObject(column, "musicResponsiveListItemFlexColumnRenderer");
        JsonObject text = object(flex, "text");
        JsonArray runs = array(text, "runs");
        StringBuilder result = new StringBuilder();
        for (JsonElement run : runs) {
            if (run != null && run.isJsonObject()) {
                String value = string(run.getAsJsonObject(), "text");
                if (!value.isEmpty()) result.append(value);
            }
        }
        return result.toString().trim();
    }

    private static String findThumbnail(JsonObject renderer) {
        JsonObject thumbnailRenderer = nestedObject(renderer, "thumbnail", "musicThumbnailRenderer", "thumbnail");
        JsonArray thumbnails = array(thumbnailRenderer, "thumbnails");
        String best = "";
        for (JsonElement element : thumbnails) {
            if (element != null && element.isJsonObject()) {
                String url = string(element.getAsJsonObject(), "url");
                if (!url.isBlank()) best = url;
            }
        }
        return best;
    }

    private static String findContinuation(JsonElement element) {
        if (element == null || element.isJsonNull()) return "";
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                String found = findContinuation(child);
                if (!found.isEmpty()) return found;
            }
            return "";
        }
        if (!element.isJsonObject()) return "";
        JsonObject object = element.getAsJsonObject();
        String token = nestedString(object, "continuationEndpoint", "continuationCommand", "token");
        if (!token.isEmpty()) return token;
        token = nestedString(object, "nextContinuationData", "continuation");
        if (!token.isEmpty()) return token;
        token = nestedString(object, "continuationCommand", "token");
        if (!token.isEmpty()) return token;
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String found = findContinuation(entry.getValue());
            if (!found.isEmpty()) return found;
        }
        return "";
    }

    private static long parseDuration(String value) {
        if (value == null || !value.trim().matches("\\d{1,3}:\\d{2}(:\\d{2})?")) return 0L;
        String[] parts = value.trim().split(":");
        try {
            long seconds = 0L;
            for (String part : parts) seconds = seconds * 60L + Long.parseLong(part);
            return seconds * 1000L;
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static JsonObject nestedObject(JsonElement start, String... keys) {
        JsonElement current = start;
        for (String key : keys) {
            if (current == null || !current.isJsonObject()) return new JsonObject();
            current = current.getAsJsonObject().get(key);
        }
        return current != null && current.isJsonObject() ? current.getAsJsonObject() : new JsonObject();
    }

    private static String nestedString(JsonElement start, String... keys) {
        JsonElement current = start;
        for (String key : keys) {
            if (current == null || !current.isJsonObject()) return "";
            current = current.getAsJsonObject().get(key);
        }
        return primitive(current);
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent == null ? null : parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static JsonArray array(JsonObject parent, String key) {
        JsonElement value = parent == null ? null : parent.get(key);
        return value != null && value.isJsonArray() ? value.getAsJsonArray() : new JsonArray();
    }

    private static String string(JsonObject parent, String key) {
        return primitive(parent == null ? null : parent.get(key));
    }

    private static String primitive(JsonElement value) {
        return value != null && value.isJsonPrimitive() ? value.getAsString().trim() : "";
    }

    @Override
    public void close() {
        closed = true;
        worker.shutdownNow();
        synchronized (cache) {
            cache.clear();
        }
    }

    public record Track(String videoId, String title, String artist, String album,
                        long durationMs, String thumbnailUrl, String watchUrl) {}

    public record SearchResult(List<Track> tracks, String continuationToken, String error) {
        public SearchResult {
            tracks = tracks == null ? List.of() : List.copyOf(tracks);
            continuationToken = continuationToken == null ? "" : continuationToken;
            error = error == null ? "" : error;
        }

        public boolean hasResults() { return !tracks.isEmpty(); }
        public boolean hasMore() { return !continuationToken.isEmpty(); }
    }

    private record CacheEntry(SearchResult result, long expiresAtMs) {}
}