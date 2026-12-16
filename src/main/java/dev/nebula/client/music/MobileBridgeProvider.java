package dev.nebula.client.music;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicReference;

/** Android/Zalith bridge reader. Polling is performed by MusicHubRuntime off the render thread. */
public final class MobileBridgeProvider implements MusicPlaybackProvider {
    private final String endpoint;
    private final AtomicReference<MusicTrack> latest = new AtomicReference<>(
            new MusicTrack("", "", "", "android", 0L, 0L, false));
    private volatile boolean available;
    private volatile String status = "Waiting for Android media bridge";

    public MobileBridgeProvider(String endpoint) {
        this.endpoint = endpoint == null || endpoint.isBlank()
                ? "http://127.0.0.1:3000/api/bridge/state" : endpoint.trim();
    }

    @Override public String id() { return "android-bridge"; }
    @Override public String displayName() { return "Android Media Bridge"; }
    @Override public boolean isAvailable() { return available; }
    @Override public MusicTrack poll() { return latest.get(); }
    public String status() { return status; }

    public void refresh() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(1200);
            connection.setReadTimeout(1800);
            connection.setRequestProperty("Accept", "application/json");
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new IllegalStateException("HTTP " + code);
            String body;
            try (InputStream in = connection.getInputStream()) {
                body = new String(in.readNBytes(65536), StandardCharsets.UTF_8);
            }
            JsonElement parsed = JsonParser.parseString(body);
            if (!parsed.isJsonObject()) throw new IllegalArgumentException("Invalid bridge response");
            JsonObject root = parsed.getAsJsonObject();
            JsonObject track = object(root, "track", "nowPlaying", "now_playing", "media");
            if (track == null) track = root;
            String title = string(track, "title", "track", "name");
            String artist = string(track, "artist", "artists", "author");
            String album = string(track, "album");
            long duration = number(track, "durationMs", "duration_ms", "duration");
            long position = number(track, "positionMs", "position_ms", "position");
            if (duration > 0 && duration < 10000) duration *= 1000L;
            if (position > 0 && position < 10000) position *= 1000L;
            boolean playing = bool(track, "playing", "isPlaying", "is_playing");
            latest.set(new MusicTrack(title, artist, album, "android", duration, position, playing));
            available = true;
            status = title.isBlank() ? "Bridge connected — no active track" : "Connected";
        } catch (Exception failure) {
            available = false;
            status = "Android bridge unavailable: " + failure.getClass().getSimpleName();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static JsonObject object(JsonObject root, String... keys) {
        for (String key : keys) {
            JsonElement value = root.get(key);
            if (value != null && value.isJsonObject()) return value.getAsJsonObject();
        }
        return null;
    }

    private static String string(JsonObject root, String... keys) {
        for (String key : keys) {
            JsonElement value = root.get(key);
            if (value == null || value.isJsonNull()) continue;
            if (value.isJsonPrimitive()) return value.getAsString();
            if (value.isJsonArray() && value.getAsJsonArray().size() > 0)
                return value.getAsJsonArray().get(0).getAsString();
        }
        return "";
    }

    private static long number(JsonObject root, String... keys) {
        for (String key : keys) {
            JsonElement value = root.get(key);
            if (value != null && value.isJsonPrimitive()) {
                try { return value.getAsLong(); } catch (RuntimeException ignored) {}
            }
        }
        return 0L;
    }

    private static boolean bool(JsonObject root, String... keys) {
        for (String key : keys) {
            JsonElement value = root.get(key);
            if (value != null && value.isJsonPrimitive()) {
                try { return value.getAsBoolean(); } catch (RuntimeException ignored) {}
            }
        }
        return false;
    }
}
