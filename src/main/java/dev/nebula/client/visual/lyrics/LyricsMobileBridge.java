package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Reads the local Zalith/Android media bridge used by LyricsZymu.
 * The poll runs off the Minecraft client thread and never blocks world ticks.
 */
public final class LyricsMobileBridge implements AutoCloseable {
    private static final String DEFAULT_URL = "http://127.0.0.1:3000/api/bridge/state";
    private static final int MAX_RESPONSE_BYTES = 65_536;

    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Lyrics-Mobile-Bridge");
        thread.setDaemon(true);
        return thread;
    });

    private volatile LyricsTrack latest;
    private volatile long lastSuccessAt;
    private volatile boolean closed;

    public void start() {
        worker.scheduleWithFixedDelay(this::pollSafely, 0L, 1L, TimeUnit.SECONDS);
    }

    public LyricsTrack latest() {
        LyricsTrack track = latest;
        if (track == null || System.currentTimeMillis() - lastSuccessAt > 15_000L) return null;
        return track;
    }

    private void pollSafely() {
        if (closed) return;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(DEFAULT_URL).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(700);
            connection.setReadTimeout(900);
            connection.setRequestProperty("Accept", "application/json");
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) return;

            byte[] bytes;
            try (InputStream input = connection.getInputStream()) {
                bytes = input.readNBytes(MAX_RESPONSE_BYTES + 1);
            }
            if (bytes.length > MAX_RESPONSE_BYTES) return;

            LyricsTrack parsed = parse(new String(bytes, StandardCharsets.UTF_8));
            if (parsed != null && !parsed.isEmpty()) {
                latest = parsed;
                lastSuccessAt = System.currentTimeMillis();
            }
        } catch (Exception ignored) {
            // The bridge is optional: no local music service must not affect gameplay.
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static LyricsTrack parse(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) return null;
            JsonObject object = root.getAsJsonObject();
            if (object.has("state") && object.get("state").isJsonObject()) {
                object = object.getAsJsonObject("state");
            }

            String title = string(object, "title", "track", "trackName", "name");
            if (title.isBlank()) return null;
            String artist = string(object, "artist", "artistName", "author");
            String album = string(object, "album", "albumName");
            String source = string(object, "source", "sourceApp", "app", "package");
            long duration = time(object, "durationMs", "duration");
            long position = time(object, "positionMs", "currentTime", "position");
            boolean playing = bool(object, "isPlaying", "playing", true);
            long updatedAt = number(object, "updatedAt", System.currentTimeMillis());
            long age = Math.max(0L, System.currentTimeMillis() - updatedAt);
            if (playing && age < 21_600_000L) position += age;
            if (duration > 0L) position = Math.min(position, duration);

            return new LyricsTrack(title, artist, album, source, duration, position,
                    System.nanoTime(), playing);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String string(JsonObject object, String... keys) {
        for (String key : keys) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                try {
                    String value = object.get(key).getAsString().trim();
                    if (!value.isBlank()) return value;
                } catch (RuntimeException ignored) { }
            }
        }
        return "";
    }

    private static long time(JsonObject object, String... keys) {
        for (String key : keys) {
            if (!object.has(key) || object.get(key).isJsonNull()) continue;
            try {
                double value = object.get(key).getAsDouble();
                if (value > 0) return value > 10_000 ? Math.round(value) : Math.round(value * 1000.0);
            } catch (RuntimeException ignored) { }
        }
        return 0L;
    }

    private static long number(JsonObject object, String key, long fallback) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsLong() : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static boolean bool(JsonObject object, String first, String second, boolean fallback) {
        JsonElement value = object.has(first) ? object.get(first) : object.get(second);
        if (value == null || value.isJsonNull()) return fallback;
        try {
            return value.getAsBoolean();
        } catch (RuntimeException ignored) {
            String text = value.getAsString().toLowerCase(java.util.Locale.ROOT);
            return text.equals("true") || text.equals("1") || text.equals("playing");
        }
    }

    @Override
    public void close() {
        closed = true;
        worker.shutdownNow();
        latest = null;
    }
}
