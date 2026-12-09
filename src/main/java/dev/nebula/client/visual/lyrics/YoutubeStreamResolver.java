package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Resolves a YouTube Music catalogue item to a direct audio stream.
 * This mirrors LyricsZymu's InnerTube client fallback strategy. The returned
 * URL is short-lived and must be consumed promptly by the audio backend.
 */
public final class YoutubeStreamResolver {
    private static final String PLAYER_ENDPOINT =
            "https://www.youtube.com/youtubei/v1/player?prettyPrint=false";
    private static final String VISITOR_ENDPOINT = "https://www.youtube.com/";
    private static final String DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    private static final String ANDROID_UA =
            "com.google.android.apps.youtube.vr.oculus/1.62.27 (Linux; U; Android 14; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip";
    private static final String IOS_UA =
            "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)";
    private static volatile String cachedVisitorData = "";
    private static volatile long cachedVisitorDataAtMs;
    private static final long VISITOR_CACHE_TTL_MS = 1_800_000L;
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "Nebula-YouTubeResolver");
        thread.setDaemon(true);
        return thread;
    });

    private YoutubeStreamResolver() { }

    public static CompletableFuture<StreamInfo> resolveAsync(String videoId) {
        String id = videoId == null ? "" : videoId.trim();
        if (!id.matches("[A-Za-z0-9_-]{11}")) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid YouTube video ID"));
        }
        return CompletableFuture.supplyAsync(() -> resolve(id), WORKER);
    }

    public static StreamInfo resolve(String videoId) {
        String visitorData = getVisitorData();
        // Match LyricsZymu's ANDROID_VR -> IOS fallback, but verify each candidate
        // before accepting it so a stale/broken first-client URL cannot block fallback.
        StreamInfo android = fetchPlayer(videoId, "ANDROID_VR", "1.62.27", ANDROID_UA, "28", visitorData);
        if (android != null && probe(android.url(), android.userAgent())) return android;
        StreamInfo ios = fetchPlayer(videoId, "IOS", "20.10.4", IOS_UA, "5", visitorData);
        if (ios != null && probe(ios.url(), ios.userAgent())) return ios;
        if (android == null && ios == null)
            throw new IllegalStateException("YouTube tidak menyediakan audio stream yang kompatibel");
        throw new IllegalStateException("Audio stream YouTube gagal diverifikasi pada Android VR dan iOS");
    }

    private static StreamInfo fetchPlayer(String videoId, String clientName, String clientVersion,
                                          String userAgent, String clientId, String visitorData) {
        try {
            JsonObject client = new JsonObject();
            client.addProperty("clientName", clientName);
            client.addProperty("clientVersion", clientVersion);
            client.addProperty("hl", "en");
            client.addProperty("gl", "US");
            if (!visitorData.isBlank()) client.addProperty("visitorData", visitorData);
            if ("IOS".equals(clientName)) {
                client.addProperty("deviceMake", "Apple");
                client.addProperty("deviceModel", "iPhone16,2");
                client.addProperty("osName", "iOS");
                client.addProperty("osVersion", "18.3.2.22D82");
                client.addProperty("utcOffsetMinutes", 0);
            } else {
                client.addProperty("deviceMake", "Oculus");
                client.addProperty("deviceModel", "Quest 3");
                client.addProperty("osName", "Android");
                client.addProperty("osVersion", "14");
                client.addProperty("androidSdkVersion", 34);
                client.addProperty("utcOffsetMinutes", 0);
            }
            JsonObject context = new JsonObject();
            context.add("client", client);
            JsonObject playback = new JsonObject();
            playback.addProperty("html5Preference", "HTML5_PREF_WANTS");
            playback.addProperty("signatureTimestamp", 20073);
            JsonObject playbackContext = new JsonObject();
            playbackContext.add("contentPlaybackContext", playback);
            JsonObject body = new JsonObject();
            body.add("context", context);
            body.add("playbackContext", playbackContext);
            body.addProperty("videoId", videoId);
            body.addProperty("contentCheckOk", true);
            body.addProperty("racyCheckOk", true);

            String response = postPlayer(body.toString(), userAgent, clientId, clientVersion, visitorData);
            if (response.isBlank()) return null;
            JsonObject root = JsonParser.parseString(response).getAsJsonObject();
            if (!root.has("streamingData") || !root.get("streamingData").isJsonObject()) return null;
            JsonObject streaming = root.getAsJsonObject("streamingData");
            String url = chooseAudio(streaming.getAsJsonArray("adaptiveFormats"));
            if (url.isBlank()) url = chooseAudio(streaming.getAsJsonArray("formats"));
            if (url.isBlank()) return null;
            long duration = 0L;
            if (root.has("videoDetails") && root.get("videoDetails").isJsonObject()) {
                String seconds = string(root.getAsJsonObject("videoDetails"), "lengthSeconds");
                try { duration = Math.multiplyExact(Long.parseLong(seconds), 1000L); }
                catch (RuntimeException ignored) { duration = 0L; }
            }
            return new StreamInfo(url, userAgent, duration, clientName);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String chooseAudio(JsonArray formats) {
        if (formats == null) return "";
        String best = "";
        long bestScore = Long.MIN_VALUE;
        for (JsonElement element : formats) {
            if (!element.isJsonObject()) continue;
            JsonObject format = element.getAsJsonObject();
            String url = string(format, "url");
            String mime = string(format, "mimeType").toLowerCase(Locale.ROOT);
            String codecs = string(format, "codecs").toLowerCase(Locale.ROOT);
            if (url.isBlank() || !url.startsWith("https://")) continue;
            try {
                String host = URI.create(url).getHost();
                if (host == null || !(host.equals("googlevideo.com") || host.endsWith(".googlevideo.com"))) continue;
            } catch (RuntimeException invalidUrl) {
                continue;
            }
            if (mime.startsWith("video/") || mime.contains("webm") || mime.contains("opus")) continue;
            boolean mp3 = mime.contains("audio/mpeg");
            boolean aac = mime.contains("audio/mp4") || mime.contains("mp4a") || codecs.contains("mp4a");
            if (!mp3 && !aac) continue;
            long bitrate = number(format, "bitrate");
            long score = bitrate + (aac ? 1_000_000L : 0L);
            if (score > bestScore) { bestScore = score; best = url; }
        }
        return best;
    }

    private static String getVisitorData() {
        long now = System.currentTimeMillis();
        String cached = cachedVisitorData;
        if (!cached.isBlank() && now - cachedVisitorDataAtMs < VISITOR_CACHE_TTL_MS) return cached;
        String fetched = fetchVisitorData();
        if (!fetched.isBlank()) {
            cachedVisitorData = fetched;
            cachedVisitorDataAtMs = now;
            return fetched;
        }
        return cached;
    }

    private static String fetchVisitorData() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(VISITOR_ENDPOINT).toURL().openConnection();
            connection.setConnectTimeout(3500);
            connection.setReadTimeout(3500);
            connection.setRequestProperty("User-Agent", DESKTOP_UA);
            try (InputStream input = connection.getInputStream()) {
                String html = new String(input.readNBytes(1_500_000), StandardCharsets.UTF_8);
                String marker = "\"VISITOR_DATA\":\"";
                int start = html.indexOf(marker);
                if (start < 0) return "";
                start += marker.length();
                int end = html.indexOf('"', start);
                return end > start ? html.substring(start, end) : "";
            }
        } catch (Exception ignored) {
            return "";
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String postPlayer(String json, String userAgent, String clientId,
                                     String clientVersion, String visitorData) throws Exception {
        Exception lastError = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) URI.create(PLAYER_ENDPOINT).toURL().openConnection();
                connection.setConnectTimeout(4500);
                connection.setReadTimeout(7000);
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("User-Agent", userAgent);
                connection.setRequestProperty("Origin", "https://www.youtube.com");
                connection.setRequestProperty("Referer", "https://www.youtube.com/");
                connection.setRequestProperty("X-YouTube-Client-Name", clientId);
                connection.setRequestProperty("X-YouTube-Client-Version", clientVersion);
                if (!visitorData.isBlank()) connection.setRequestProperty("X-Goog-Visitor-Id", visitorData);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(json.getBytes(StandardCharsets.UTF_8));
                }
                int status = connection.getResponseCode();
                boolean transientFailure = status == 429 || status == 500 || status == 502
                        || status == 503 || status == 504;
                if (transientFailure && attempt == 0) {
                    Thread.sleep(350L);
                    continue;
                }
                if (status < 200 || status >= 300) return "";
                try (InputStream input = connection.getInputStream()) {
                    return new String(input.readNBytes(2_500_000), StandardCharsets.UTF_8);
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            } catch (Exception error) {
                lastError = error;
                if (attempt > 0) throw error;
                try {
                    Thread.sleep(350L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw interrupted;
                }
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        if (lastError != null) throw lastError;
        return "";
    }

    private static boolean probe(String url, String userAgent) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setInstanceFollowRedirects(true);
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4500);
            connection.setRequestProperty("User-Agent", userAgent);
            connection.setRequestProperty("Range", "bytes=0-31");
            int status = connection.getResponseCode();
            String type = connection.getContentType();
            return status >= 200 && status < 400 && (type == null
                    || (!type.toLowerCase(Locale.ROOT).contains("text/html")
                    && !type.toLowerCase(Locale.ROOT).contains("application/json")));
        } catch (Exception ignored) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String string(JsonObject object, String key) {
        return object != null && object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsString() : "";
    }

    private static long number(JsonObject object, String key) {
        try { return object.has(key) ? object.get(key).getAsLong() : 0L; }
        catch (RuntimeException ignored) { return 0L; }
    }

    public record StreamInfo(String url, String userAgent, long durationMs, String client) { }
}
