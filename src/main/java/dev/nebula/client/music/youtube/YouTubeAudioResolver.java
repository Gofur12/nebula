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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Resolves directly exposed YouTube audio formats for a selected YouTube Music video.
 *
 * This is intentionally separate from catalog search: a search result is metadata, not a
 * playable stream. The resolver rejects signatureCipher-only formats rather than pretending
 * those URLs are usable. No external downloader, native binary, or stream-bridge dependency
 * is introduced. Callers must still hand the returned URL to a supported audio backend.
 */
public final class YouTubeAudioResolver implements AutoCloseable {
    private static final String PLAYER_ENDPOINT =
            "https://music.youtube.com/youtubei/v1/player?prettyPrint=false";
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    private static final String CLIENT_VERSION = "2.20240501.00.00";
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-YouTube-AudioResolve");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean closed;

    public CompletableFuture<Resolution> resolve(String videoId) {
        String id = videoId == null ? "" : videoId.trim();
        if (!id.matches("[A-Za-z0-9_-]{11}") || closed) {
            return CompletableFuture.completedFuture(Resolution.failure("Invalid YouTube video ID."));
        }
        return CompletableFuture.supplyAsync(() -> resolveBlocking(id), worker);
    }

    private Resolution resolveBlocking(String videoId) {
        HttpURLConnection connection = null;
        try {
            JsonObject client = new JsonObject();
            // Match the YouTube Music WEB_REMIX identity used by catalog search.
            // A mismatched Android identity against the Music web endpoint can be rejected
            // with HTTP 400 before YouTube evaluates the selected video's playability.
            client.addProperty("clientName", "WEB_REMIX");
            client.addProperty("clientVersion", CLIENT_VERSION);
            client.addProperty("hl", "en");
            client.addProperty("gl", "US");
            JsonObject context = new JsonObject();
            context.add("client", client);
            JsonObject request = new JsonObject();
            request.add("context", context);
            request.addProperty("videoId", videoId);
            request.addProperty("contentCheckOk", true);
            request.addProperty("racyCheckOk", true);

            connection = (HttpURLConnection) URI.create(PLAYER_ENDPOINT).toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(9000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Origin", "https://music.youtube.com");
            connection.setRequestProperty("Referer", "https://music.youtube.com/");
            connection.setRequestProperty("X-YouTube-Client-Name", "67");
            connection.setRequestProperty("X-YouTube-Client-Version", CLIENT_VERSION);
            connection.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0.0.0 Mobile Safari/537.36");
            byte[] body = request.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            if (stream == null) return Resolution.failure("YouTube player returned HTTP " + status + ".");
            byte[] response;
            try (InputStream input = stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int total = 0, read;
                while ((read = input.read(buffer)) != -1) {
                    total += read;
                    if (total > MAX_RESPONSE_BYTES) return Resolution.failure("YouTube player response is too large.");
                    output.write(buffer, 0, read);
                }
                response = output.toByteArray();
            }
            if (status < 200 || status >= 300) {
                String detail = "";
                try {
                    JsonObject error = object(JsonParser.parseString(
                            new String(response, StandardCharsets.UTF_8)).getAsJsonObject(), "error");
                    detail = string(error, "message");
                } catch (RuntimeException ignored) {
                    // Keep malformed or non-JSON error bodies out of the user-facing message.
                }
                if (detail.length() > 180) detail = detail.substring(0, 180);
                return Resolution.failure("YouTube player returned HTTP " + status
                        + (detail.isBlank() ? "." : ": " + detail));
            }

            JsonObject root = JsonParser.parseString(new String(response, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject playability = object(root, "playabilityStatus");
            String state = string(playability, "status");
            if (!"OK".equals(state)) {
                String reason = string(playability, "reason");
                return Resolution.failure(reason.isEmpty() ? "YouTube cannot play this video (" + state + ")." : reason);
            }

            JsonObject streaming = object(root, "streamingData");
            JsonArray formats = streaming.getAsJsonArray("adaptiveFormats");
            Candidate best = choose(formats);
            if (best == null) best = choose(streaming.getAsJsonArray("formats"));
            if (best == null) {
                return Resolution.failure("No directly playable audio URL using a supported MP3/AAC/Vorbis codec was exposed; YouTube may have returned ciphered or unsupported Opus/WebM formats.");
            }
            return new Resolution(best.url, best.mimeType, best.bitrate, best.contentLength,
                    string(object(root, "videoDetails"), "title"), "");
        } catch (Exception failure) {
            return Resolution.failure("YouTube audio resolution failed: " + failure.getMessage());
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static Candidate choose(JsonArray formats) {
        if (formats == null) return null;
        Candidate best = null;
        for (JsonElement element : formats) {
            if (!element.isJsonObject()) continue;
            JsonObject format = element.getAsJsonObject();
            String mime = string(format, "mimeType");
            if (!supportsReferenceDecoder(mime)) continue;
            String url = string(format, "url");
            if (!isHttps(url)) continue;
            int bitrate = integer(format, "bitrate");
            long length = longValue(format, "contentLength");
            Candidate candidate = new Candidate(url, mime, bitrate, length);
            // The current Nebula streaming pipeline has a verified JLayer MP3 decoder only.
            // Prefer MP3 over AAC/Vorbis rather than selecting a higher-bitrate format that
            // cannot yet be decoded by the active pipeline.
            if (best == null || candidateScore(candidate) > candidateScore(best)) best = candidate;
        }
        return best;
    }

    /**
     * Limits resolution to codecs the LyricsZymu reference player actually decodes.
     * That player handles MP3, AAC in ADTS/MP4, and Vorbis in Ogg; it does not
     * decode YouTube's common Opus-in-WebM formats. Returning an arbitrary audio/*
     * URL would only defer a predictable decoder failure until playback.
     */
    public static boolean supportsReferenceDecoder(String mimeType) {
        if (mimeType == null || mimeType.isBlank()) return false;
        String normalized = mimeType.toLowerCase(java.util.Locale.ROOT).trim();
        int separator = normalized.indexOf(';');
        String container = (separator >= 0 ? normalized.substring(0, separator) : normalized).trim();
        String codecs = separator >= 0 ? normalized.substring(separator + 1).trim() : "";

        if ("audio/mpeg".equals(container) || "audio/mp3".equals(container)) return true;
        if ("audio/mp4".equals(container) || "audio/aac".equals(container)) {
            return codecs.isEmpty() || codecs.contains("mp4a.40.2") || codecs.contains("mp4a.40.5")
                    || codecs.contains("mp4a.40.29");
        }
        if ("audio/ogg".equals(container) || "application/ogg".equals(container)) {
            return codecs.isEmpty() || codecs.contains("vorbis");
        }
        return false;
    }

    private static long candidateScore(Candidate candidate) {
        String mime = candidate.mimeType.toLowerCase(java.util.Locale.ROOT);
        boolean mp3 = mime.startsWith("audio/mpeg") || mime.startsWith("audio/mp3");
        return (mp3 ? 1_000_000_000L : 0L) + Math.max(0, candidate.bitrate);
    }

    private static boolean isHttps(String value) {
        try { return "https".equalsIgnoreCase(URI.create(value).getScheme()); }
        catch (RuntimeException invalid) { return false; }
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent == null ? null : parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object == null ? null : object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private static int integer(JsonObject object, String key) {
        try { return object.get(key).getAsInt(); } catch (Exception ignored) { return 0; }
    }

    private static long longValue(JsonObject object, String key) {
        try { return Long.parseLong(object.get(key).getAsString()); } catch (Exception ignored) { return 0L; }
    }

    @Override
    public void close() {
        closed = true;
        worker.shutdownNow();
        try { worker.awaitTermination(2, TimeUnit.SECONDS); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
    }

    private record Candidate(String url, String mimeType, int bitrate, long contentLength) {}

    public record Resolution(String url, String mimeType, int bitrate, long contentLength,
                             String title, String error) {
        public Resolution {
            url = url == null ? "" : url;
            mimeType = mimeType == null ? "" : mimeType;
            title = title == null ? "" : title;
            error = error == null ? "" : error;
        }
        public boolean playableUrlAvailable() { return !url.isEmpty() && error.isEmpty(); }
        public static Resolution failure(String message) {
            return new Resolution("", "", 0, 0L, "", message);
        }
    }
}
