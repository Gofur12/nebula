package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Zalith/Android bridge reader. Supports the LyricsZymu 1.5 bridgeUrls and
 * watchFiles configuration while keeping all I/O off the Minecraft client thread.
 */
public final class LyricsMobileBridge implements AutoCloseable {
    private static final String DEFAULT_URL = "http://127.0.0.1:3000/api/bridge/state";
    private static final int MAX_RESPONSE_BYTES = 65_536;
    private static final long STALE_AFTER_MS = 15_000L;

    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Lyrics-Mobile-Bridge");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<Path, Long> fileModifiedTimes = new HashMap<>();

    private volatile List<String> bridgeUrls = List.of(DEFAULT_URL);
    private volatile List<Path> watchFiles = List.of();
    private volatile long pollIntervalMs = 1_000L;
    private volatile LyricsTrack latest;
    private volatile long lastSuccessAt;
    private volatile boolean closed;

    public void start() {
        loadConfig();
        worker.scheduleWithFixedDelay(this::pollSafely, 0L, pollIntervalMs, TimeUnit.MILLISECONDS);
    }

    public LyricsTrack latest() {
        LyricsTrack track = latest;
        if (track == null || System.currentTimeMillis() - lastSuccessAt > STALE_AFTER_MS) return null;
        return track;
    }

    private void loadConfig() {
        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("nebulaclient");
        Path configFile = configDir.resolve("mobile_bridge.json");
        try {
            Files.createDirectories(configDir);
            if (!Files.exists(configFile)) {
                String defaults = String.join(System.lineSeparator(),
                        "{",
                        "  \"_info\": \"Nebula Lyrics mobile bridge (LyricsZymu 1.5 compatible)\",",
                        "  \"pollIntervalMs\": 1000,",
                        "  \"bridgeUrls\": [\"" + DEFAULT_URL + "\"],",
                        "  \"watchFiles\": [",
                        "    \"" + configDir.resolve("now_playing.json").toString().replace("\\\\", "/") + "\",",
                        "    \"/storage/emulated/0/LyricsZymu/now_playing.json\",",
                        "    \"/sdcard/LyricsZymu/now_playing.json\"",
                        "  ]",
                        "}",
                        "");
                Files.writeString(configFile, defaults, StandardCharsets.UTF_8);
            }
            JsonObject config = JsonParser.parseString(
                    Files.readString(configFile, StandardCharsets.UTF_8)).getAsJsonObject();
            long interval = config.has("pollIntervalMs") ? config.get("pollIntervalMs").getAsLong() : 1_000L;
            pollIntervalMs = Math.max(400L, Math.min(10_000L, interval));

            List<String> urls = new ArrayList<>();
            JsonElement urlsElement = config.get("bridgeUrls");
            if (urlsElement != null && urlsElement.isJsonArray()) {
                for (JsonElement element : urlsElement.getAsJsonArray()) {
                    if (element.isJsonPrimitive() && !element.getAsString().isBlank()) {
                        urls.add(element.getAsString().trim());
                    }
                }
            } else if (config.has("bridgeUrl") && !config.get("bridgeUrl").isJsonNull()) {
                String url = config.get("bridgeUrl").getAsString().trim();
                if (!url.isBlank()) urls.add(url);
            }
            bridgeUrls = urls.isEmpty() ? List.of(DEFAULT_URL) : List.copyOf(urls);

            List<Path> files = new ArrayList<>();
            files.add(configDir.resolve("now_playing.json"));
            files.add(Path.of("/storage/emulated/0/LyricsZymu/now_playing.json"));
            files.add(Path.of("/sdcard/LyricsZymu/now_playing.json"));
            JsonElement filesElement = config.get("watchFiles");
            if (filesElement != null && filesElement.isJsonArray()) {
                JsonArray array = filesElement.getAsJsonArray();
                for (JsonElement element : array) {
                    if (element.isJsonPrimitive() && !element.getAsString().isBlank()) {
                        Path file = Path.of(element.getAsString().trim());
                        if (!files.contains(file)) files.add(file);
                    }
                }
            }
            watchFiles = List.copyOf(files);
        } catch (Exception ignored) {
            bridgeUrls = List.of(DEFAULT_URL);
            watchFiles = List.of(configDir.resolve("now_playing.json"),
                    Path.of("/storage/emulated/0/LyricsZymu/now_playing.json"),
                    Path.of("/sdcard/LyricsZymu/now_playing.json"));
        }
    }

    private void pollSafely() {
        if (closed) return;
        pollFiles();
        for (String url : bridgeUrls) {
            if (closed) return;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(700);
                connection.setReadTimeout(900);
                connection.setRequestProperty("Accept", "application/json");
                int status = connection.getResponseCode();
                if (status < 200 || status >= 300) continue;

                byte[] bytes;
                try (InputStream input = connection.getInputStream()) {
                    bytes = input.readNBytes(MAX_RESPONSE_BYTES + 1);
                }
                if (bytes.length > MAX_RESPONSE_BYTES) continue;

                accept(parse(new String(bytes, StandardCharsets.UTF_8)));
            } catch (Exception ignored) {
                // An unavailable optional bridge must never block gameplay.
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
    }

    private void pollFiles() {
        for (Path file : watchFiles) {
            try {
                if (!Files.isRegularFile(file)) continue;
                long modified = Files.getLastModifiedTime(file).toMillis();
                Long previous = fileModifiedTimes.get(file);
                if (previous != null && previous == modified) continue;
                fileModifiedTimes.put(file, modified);
                long size = Files.size(file);
                if (size <= 0L || size > MAX_RESPONSE_BYTES) continue;
                accept(parse(Files.readString(file, StandardCharsets.UTF_8)));
            } catch (Exception ignored) {
                // Files may be inaccessible on Android depending on storage permissions.
            }
        }
    }

    private void accept(LyricsTrack parsed) {
        if (parsed != null && !parsed.isEmpty()) {
            latest = parsed;
            lastSuccessAt = System.currentTimeMillis();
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
            if (object.has("hasTrack") && !bool(object, "hasTrack", "has_track", true)) return null;

            String title = string(object, "title", "track", "trackName", "name");
            if (title.isBlank() || isIdle(title, string(object, "source", "sourceApp", "app"))) return null;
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

            return new LyricsTrack(title, artist.isBlank() ? artistFromTitle(title) : artist,
                    album, source, duration, position, System.nanoTime(), playing);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static boolean isIdle(String title, String source) {
        String t = title.trim().toLowerCase(java.util.Locale.ROOT);
        String s = source.trim().toLowerCase(java.util.Locale.ROOT);
        return s.equals("idle") || t.equals("not playing") || t.equals("nothing playing") || t.equals("no track");
    }

    private static String artistFromTitle(String title) {
        int split = title.lastIndexOf(" - ");
        return split > 0 ? title.substring(0, split).trim() : "";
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
                if (value >= 0) return value > 10_000 ? Math.round(value) : Math.round(value * 1000.0);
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
        fileModifiedTimes.clear();
    }
}
