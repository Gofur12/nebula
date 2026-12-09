package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** First-party catalog search for the in-client music hub. Playback is handled separately. */
public final class LyricsMusicHub {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-MusicHub");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile List<CatalogTrack> youtubeResults = List.of();
    private static volatile String status = "";
    private static volatile boolean searching;
    private static String pendingQuery = "";

    private LyricsMusicHub() { }

    public static synchronized void searchYoutube(String query) {
        String clean = query == null ? "" : query.trim();
        if (clean.length() > 160) clean = clean.substring(0, 160).trim();
        if (clean.isEmpty()) {
            youtubeResults = List.of();
            if (searching) {
                // A null pending query is an explicit clear request, distinct from no pending request.
                pendingQuery = null;
                status = "Search cleared…";
            } else {
                pendingQuery = "";
                status = "Enter a song or artist to search";
            }
            return;
        }
        youtubeResults = List.of();
        if (searching) {
            // Keep only the newest request and hide results from the older in-flight query.
            pendingQuery = clean;
            status = "Search queued…";
            return;
        }
        searching = true;
        status = "Searching YouTube Music…";
        final String searchQuery = clean;
        WORKER.execute(() -> runSearches(searchQuery));
    }

    private static void runSearches(String firstQuery) {
        String query = firstQuery;
        while (!query.isBlank()) {
            List<CatalogTrack> parsed = List.of();
            String resultStatus;
            try {
                JsonObject client = new JsonObject();
                client.addProperty("clientName", "WEB_REMIX");
                client.addProperty("clientVersion", "1.20240101.01.00");
                JsonObject context = new JsonObject();
                context.add("client", client);
                JsonObject body = new JsonObject();
                body.add("context", context);
                body.addProperty("query", query);
                body.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
                String response = postSearch(body.toString());
                parsed = List.copyOf(parseYoutubeMusic(response));
                resultStatus = parsed.isEmpty() ? "No YouTube Music results"
                        : parsed.size() + " results · YouTube Music";
            } catch (Exception error) {
                resultStatus = "YouTube Music search failed: " + safeMessage(error);
            }

            synchronized (LyricsMusicHub.class) {
                String newestQuery = pendingQuery;
                pendingQuery = "";
                if (newestQuery == null) {
                    youtubeResults = List.of();
                    status = "Search cleared";
                    searching = false;
                    return;
                }
                if (newestQuery.isBlank()) {
                    youtubeResults = parsed;
                    status = resultStatus;
                    searching = false;
                    return;
                }
                query = newestQuery;
                status = "Searching latest query…";
            }
        }
        synchronized (LyricsMusicHub.class) {
            searching = false;
        }
    }

    private static String postSearch(String json) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(
                    "https://music.youtube.com/youtubei/v1/search?prettyPrint=false").openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "*/*");
            connection.setRequestProperty("Origin", "https://music.youtube.com");
            connection.setRequestProperty("Referer", "https://music.youtube.com/");
            connection.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124.0.0.0 Safari/537.36");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(json.getBytes(StandardCharsets.UTF_8));
            }
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                InputStream error = connection.getErrorStream();
                String detail = error == null ? "" : readLimited(error, 512_000);
                throw new IllegalStateException("YouTube Music returned HTTP " + code + ": " + detail);
            }
            try (InputStream input = connection.getInputStream()) {
                return readLimited(input, 2_500_000);
            }
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readLimited(InputStream input, int limit) throws Exception {
        try (InputStream in = input; java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int total = 0, count;
            while ((count = in.read(buffer)) != -1) {
                if (count > limit - total)
                    throw new IOException("YouTube Music response exceeds " + limit + " bytes");
                out.write(buffer, 0, count);
                total += count;
            }
            return out.toString(StandardCharsets.UTF_8);
        }
    }

    public static List<CatalogTrack> youtubeResults() { return youtubeResults; }
    public static String status() { return status; }
    public static boolean searching() { return searching; }

    static List<CatalogTrack> parseYoutubeMusic(String json) {
        if (json == null || json.isBlank()) return List.of();
        JsonElement root = JsonParser.parseString(json);
        ArrayList<JsonObject> renderers = new ArrayList<>();
        collectMusicRenderers(root, renderers, 0);
        ArrayList<CatalogTrack> results = new ArrayList<>();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (JsonObject item : renderers) {
            String videoId = findString(item, "videoId");
            if (!videoId.matches("[A-Za-z0-9_-]{11}") || !seen.add(videoId)) continue;
            JsonArray columns = item.has("flexColumns") && item.get("flexColumns").isJsonArray()
                    ? item.getAsJsonArray("flexColumns") : null;
            if (columns == null || columns.isEmpty()) continue;
            String title = textFrom(columns.get(0));
            String subtitle = columns.size() > 1 ? textFrom(columns.get(1)) : "";
            String artist = "";
            String album = "";
            long duration = 0L;
            for (String part : subtitle.split("\\s*•\\s*")) {
                String value = part.trim();
                long parsed = parseDuration(value);
                if (parsed > 0L) duration = parsed;
                else if (!value.isBlank() && !value.equalsIgnoreCase("Song") && !value.equalsIgnoreCase("Video")) {
                    if (artist.isBlank()) artist = value;
                    else if (album.isBlank()) album = value;
                }
            }
            if (title.isBlank()) continue;
            String thumbnail = findThumbnail(item);
            results.add(new CatalogTrack(videoId, title, artist, album, duration, thumbnail,
                    "https://music.youtube.com/watch?v=" + videoId, "YouTube Music"));
            if (results.size() >= 50) break;
        }
        return Collections.unmodifiableList(results);
    }

    private static void collectMusicRenderers(JsonElement element, List<JsonObject> out, int depth) {
        if (element == null || depth > 48 || out.size() >= 100) return;
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("flexColumns") && object.get("flexColumns").isJsonArray())
                out.add(object);
            for (var entry : object.entrySet()) collectMusicRenderers(entry.getValue(), out, depth + 1);
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectMusicRenderers(child, out, depth + 1);
        }
    }

    private static String textFrom(JsonElement element) {
        if (element == null || element.isJsonNull()) return "";
        if (element.isJsonPrimitive()) return element.getAsString();
        if (element.isJsonArray()) {
            StringBuilder result = new StringBuilder();
            for (JsonElement child : element.getAsJsonArray()) {
                String value = textFrom(child);
                if (!value.isBlank()) { if (!result.isEmpty()) result.append(' '); result.append(value); }
            }
            return result.toString().trim();
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("text") && object.get("text").isJsonPrimitive()) return object.get("text").getAsString();
            if (object.has("simpleText")) return textFrom(object.get("simpleText"));
            if (object.has("runs")) return textFrom(object.get("runs"));
            if (object.has("flexColumnRenderer")) return textFrom(object.get("flexColumnRenderer"));
            if (object.has("text")) return textFrom(object.get("text"));
        }
        return "";
    }

    private static String findString(JsonElement element, String key) {
        if (element == null || element.isJsonNull()) return "";
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has(key) && object.get(key).isJsonPrimitive()) return object.get(key).getAsString();
            for (var entry : object.entrySet()) {
                String found = findString(entry.getValue(), key);
                if (!found.isBlank()) return found;
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                String found = findString(child, key);
                if (!found.isBlank()) return found;
            }
        }
        return "";
    }

    private static String findThumbnail(JsonObject item) {
        String direct = findString(item, "url");
        try {
            java.net.URI uri = java.net.URI.create(direct);
            String host = uri.getHost();
            if ("https".equalsIgnoreCase(uri.getScheme()) && host != null
                    && (host.equalsIgnoreCase("ytimg.com") || host.toLowerCase(Locale.ROOT).endsWith(".ytimg.com")
                    || host.equalsIgnoreCase("googleusercontent.com")
                    || host.toLowerCase(Locale.ROOT).endsWith(".googleusercontent.com"))) {
                return uri.toString();
            }
        } catch (IllegalArgumentException ignored) { }
        String id = findString(item, "videoId");
        return id.matches("[A-Za-z0-9_-]{11}")
                ? "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg" : "";
    }

    private static long parseDuration(String value) {
        if (value == null || !value.matches("\\d{1,2}:\\d{2}(:\\d{2})?")) return 0L;
        String[] parts = value.split(":");
        try {
            long first = Long.parseLong(parts[0]);
            long second = Long.parseLong(parts[1]);
            long last = parts.length == 3 ? Long.parseLong(parts[2]) : second;
            if (last >= 60L || (parts.length == 3 && second >= 60L)) return 0L;
            long totalSeconds = parts.length == 3
                    ? Math.addExact(Math.multiplyExact(first, 3600L),
                            Math.addExact(Math.multiplyExact(second, 60L), last))
                    : Math.addExact(Math.multiplyExact(first, 60L), last);
            return Math.multiplyExact(totalSeconds, 1000L);
        } catch (NumberFormatException | ArithmeticException ignored) {
            return 0L;
        }
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) return error.getClass().getSimpleName();
        return message.length() > 90 ? message.substring(0, 90) : message;
    }

    public record CatalogTrack(String videoId, String title, String artist, String album, long durationMs,
                               String thumbnailUrl, String pageUrl, String provider) {
        public CatalogTrack {
            videoId = clean(videoId); title = clean(title); artist = clean(artist); album = clean(album);
            thumbnailUrl = clean(thumbnailUrl); pageUrl = clean(pageUrl); provider = clean(provider);
        }
        private static String clean(String value) { return value == null ? "" : value.trim(); }
        public String durationLabel() {
            if (durationMs <= 0L) return "Live / unknown length";
            long seconds = durationMs / 1000L;
            return String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
        }
    }
}