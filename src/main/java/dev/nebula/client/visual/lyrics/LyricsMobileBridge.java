package dev.nebula.client.visual.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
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
    private volatile int httpPort = 8765;
    private volatile ServerSocket serverSocket;
    private volatile Thread httpThread;
    private final ConcurrentLinkedQueue<String> pendingCommands = new ConcurrentLinkedQueue<>();
    private final Deque<TrackHistory> history = new ArrayDeque<>();
    private volatile String lastHistoryKey = "";
    private volatile LyricsTrack latest;
    private volatile long lastSuccessAt;
    private volatile boolean closed;
    private volatile int repeatMode;
    private volatile Path historyFile;

    public void start() {
        loadConfig();
        loadHistory();
        startHttpReceiver();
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
                        "  \"httpPort\": 8765,",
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
            if (config.has("httpPort")) { int port = config.get("httpPort").getAsInt(); if (port > 1024 && port < 65535) httpPort = port; }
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

    public void enqueueCommand(String command) {
        if (command != null && !command.isBlank() && pendingCommands.size() < 32) pendingCommands.offer(command.trim());
    }

    /** Uses the same command tokens consumed by LyricsZymu 1.5 MobileBridgeBackend. */
    public void playPause() { enqueueCommand("play_pause"); }

    public void next() { enqueueCommand("next"); }

    public void previous() { enqueueCommand("previous"); }

    public void seek(long positionMs) { enqueueCommand("seek:" + Math.max(0L, positionMs)); }

    /** Cycles off, repeat-all and repeat-one; the connected mobile app handles the command. */
    public int cycleRepeatMode() {
        repeatMode = (repeatMode + 1) % 3;
        enqueueCommand("repeat:" + repeatMode);
        return repeatMode;
    }

    public int repeatMode() { return repeatMode; }

    /** Recent media history, newest first, matching LyricsZymu's 30-item history. */
    public List<TrackHistory> history() {
        synchronized (history) { return List.copyOf(history); }
    }

    public record TrackHistory(String title, String artist, String source, long playedAt) { }

    /** Clears persisted mobile playback history without affecting the active track. */
    public void clearHistory() {
        synchronized (history) { history.clear(); }
        LyricsTrack current = latest;
        lastHistoryKey = current == null ? "" : current.identityKey();
        saveHistory();
    }

    private void loadHistory() {
        Path directory = FabricLoader.getInstance().getConfigDir().resolve("lyricszymu");
        historyFile = directory.resolve("mobile_history.json");
        try {
            if (!Files.isRegularFile(historyFile) || Files.size(historyFile) > 131_072L) return;
            JsonElement root = JsonParser.parseString(Files.readString(historyFile, StandardCharsets.UTF_8));
            if (!root.isJsonArray()) return;
            synchronized (history) {
                history.clear();
                for (JsonElement element : root.getAsJsonArray()) {
                    if (!element.isJsonObject()) continue;
                    JsonObject item = element.getAsJsonObject();
                    String itemTitle = string(item, "title");
                    if (itemTitle.isBlank()) continue;
                    history.addLast(new TrackHistory(itemTitle, string(item, "artist"),
                            string(item, "source"), Math.max(0L, number(item, "playedAt", 0L))));
                    if (history.size() >= 30) break;
                }
            }
        } catch (Exception ignored) {
            // Corrupt history is optional; the bridge remains usable.
        }
    }

    private void saveHistory() {
        Path target = historyFile;
        if (target == null) return;
        try {
            JsonArray array = new JsonArray();
            synchronized (history) {
                for (TrackHistory item : history) {
                    JsonObject row = new JsonObject();
                    row.addProperty("title", item.title());
                    row.addProperty("artist", item.artist());
                    row.addProperty("source", item.source());
                    row.addProperty("playedAt", item.playedAt());
                    array.add(row);
                }
            }
            Files.createDirectories(target.getParent());
            Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
            Files.writeString(temporary, new Gson().toJson(array), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ignored) {
                Files.move(temporary, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {
            // Persistence failure must not interrupt mobile playback polling.
        }
    }


    private void startHttpReceiver() {
        try {
            ServerSocket server = new ServerSocket();
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), httpPort), 8);
            serverSocket = server;
            httpThread = new Thread(this::httpLoop, "Nebula-Lyrics-Mobile-HTTP");
            httpThread.setDaemon(true);
            httpThread.start();
        } catch (IOException ignored) { }
    }

    private void httpLoop() {
        while (!closed && serverSocket != null && !serverSocket.isClosed()) {
            try (Socket socket = serverSocket.accept()) { handleClient(socket); }
            catch (IOException ignored) {
                if (!closed) try { Thread.sleep(100L); }
                catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); return; }
            }
        }
    }

    private void handleClient(Socket socket) throws IOException {
        socket.setSoTimeout(3000);
        InputStream input = socket.getInputStream();
        String request = readLine(input);
        if (request == null || request.isBlank()) return;
        String[] parts = request.split(" ");
        String method = parts.length > 0 ? parts[0].toUpperCase(Locale.ROOT) : "GET";
        String target = parts.length > 1 ? parts[1] : "/";
        int q = target.indexOf('?');
        String path = q >= 0 ? target.substring(0, q) : target;
        String queryString = q >= 0 ? target.substring(q + 1) : "";
        int length = 0;
        for (int i = 0; i < 64; i++) {
            String header = readLine(input);
            if (header == null || header.isEmpty()) break;
            int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).trim().equalsIgnoreCase("Content-Length")) {
                try { length = Math.max(0, Math.min(MAX_RESPONSE_BYTES, Integer.parseInt(header.substring(colon + 1).trim()))); }
                catch (NumberFormatException ignored) { }
            }
        }
        String body = "";
        if ((method.equals("POST") || method.equals("PUT")) && length > 0)
            body = new String(input.readNBytes(length), StandardCharsets.UTF_8);

        if (method.equals("OPTIONS")) {
            writeResponse(socket, 204, "text/plain", "");
        } else if (path.equals("/command")) {
            String command = pendingCommands.poll();
            writeResponse(socket, 200, "application/json", "{\"ok\":true,\"command\":" + quote(command) + "}");
        } else if (path.equals("/update")) {
            Map<String, String> params = query(queryString);
            String action = params.getOrDefault("action", "").toLowerCase(Locale.ROOT);
            if (action.equals("stop") || action.equals("clear")) {
                latest = null;
                lastSuccessAt = System.currentTimeMillis();
                writeResponse(socket, 200, "application/json", "{\"ok\":true,\"cleared\":true}");
            } else {
                LyricsTrack track = parseQuery(params);
                if (track == null) {
                    writeResponse(socket, 400, "application/json", "{\"ok\":false,\"error\":\"missing_title\"}");
                } else {
                    accept(track);
                    writeResponse(socket, 200, "application/json", "{\"ok\":true,\"title\":" + quote(track.title())
                            + ",\"artist\":" + quote(track.artist()) + "}");
                }
            }
        } else if (path.equals("/state") || path.equals("/api/bridge/state")) {
            if (method.equals("POST") || method.equals("PUT")) {
                LyricsTrack track = parse(body);
                if (track == null || track.isEmpty())
                    writeResponse(socket, 400, "application/json", "{\"ok\":false,\"error\":\"invalid_payload\"}");
                else {
                    accept(track);
                    writeResponse(socket, 200, "application/json", "{\"ok\":true,\"mode\":\"mobile-bridge\"}");
                }
            } else {
                LyricsTrack track = latest();
                String response = "{\"ok\":true,\"mode\":\"mobile-bridge\",\"port\":" + httpPort
                        + ",\"hasTrack\":" + (track != null)
                        + ",\"title\":" + quote(track == null ? "" : track.title())
                        + ",\"artist\":" + quote(track == null ? "" : track.artist())
                        + ",\"album\":" + quote(track == null ? "" : track.album())
                        + ",\"source\":" + quote(track == null ? "" : track.source())
                        + ",\"coverUrl\":" + quote(track == null ? "" : track.coverUrl())
                        + ",\"durationMs\":" + (track == null ? 0L : track.durationMs())
                        + ",\"positionMs\":" + (track == null ? 0L : track.positionNowMs())
                        + ",\"playing\":" + (track != null && track.playing()) + "}";
                writeResponse(socket, 200, "application/json", response);
            }
        } else writeResponse(socket, 200, "application/json", "{\"ok\":true,\"service\":\"Nebula-MobileBridge\",\"port\":" + httpPort + "}");
    }

    private static String readLine(InputStream input) throws IOException {
        StringBuilder line = new StringBuilder();
        int value;
        while ((value = input.read()) != -1 && value != 10) {
            if (value != 13 && line.length() < 8192) line.append((char) value);
        }
        return value == -1 && line.isEmpty() ? null : line.toString();
    }

    private static void writeResponse(Socket socket, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        String header = "HTTP/1.1 " + status + " OK\r\nContent-Type: " + type
                + "; charset=utf-8\r\nContent-Length: " + bytes.length
                + "\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, POST, PUT, OPTIONS"
                + "\r\nAccess-Control-Allow-Headers: Content-Type\r\nConnection: close\r\n\r\n";
        OutputStream output = socket.getOutputStream();
        output.write(header.getBytes(StandardCharsets.US_ASCII));
        output.write(bytes);
        output.flush();
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> result = new HashMap<>();
        if (raw == null || raw.isBlank()) return result;
        for (String pair : raw.split("&")) {
            int equals = pair.indexOf('=');
            if (equals <= 0) continue;
            try { result.put(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8)); }
            catch (IllegalArgumentException ignored) { }
        }
        return result;
    }

    private static LyricsTrack parseQuery(Map<String, String> params) {
        String title = first(params, "title", "track", "trackName");
        if (title.isBlank()) return null;
        String artist = first(params, "artist", "artistName", "text");
        String album = first(params, "album", "albumName");
        String source = first(params, "source", "sourceApp", "app", "package");
        String coverUrl = first(params, "coverUrl", "albumArt", "cover", "artwork");
        long duration = parseTime(first(params, "durationMs", "duration", "dur"));
        long position = parseTime(first(params, "positionMs", "pos", "currentTime"));
        String playingValue = first(params, "playing", "isPlaying").toLowerCase(Locale.ROOT);
        boolean playing = playingValue.isBlank() || !(playingValue.equals("false")
                || playingValue.equals("0") || playingValue.equals("paused"));
        return new LyricsTrack(title, artist.isBlank() ? artistFromTitle(title) : artist,
                album, source.isBlank() ? "mobile" : source, duration, position, System.nanoTime(), playing, coverUrl);
    }

    private static String first(Map<String, String> values, String... keys) {
        for (String key : keys) {
            String value = values.get(key);
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }

    private static long parseTime(String value) {
        if (value == null || value.isBlank()) return 0L;
        try {
            return normalizeTime(Double.parseDouble(value.trim()));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static String quote(String value) {
        return new com.google.gson.Gson().toJson(value == null ? "" : value);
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
        if (parsed != null && parsed.isEmpty()) {
            latest = null;
            lastSuccessAt = 0L;
            lastHistoryKey = "";
            return;
        }
        if (parsed != null) {
            String key = parsed.identityKey();
            if (!key.equals(lastHistoryKey)) {
                synchronized (history) {
                    history.removeIf(item -> item.artist().equalsIgnoreCase(parsed.artist())
                            && item.title().equalsIgnoreCase(parsed.title()));
                    history.addFirst(new TrackHistory(parsed.title(), parsed.artist(), parsed.source(),
                            System.currentTimeMillis()));
                    while (history.size() > 30) history.removeLast();
                }
                lastHistoryKey = key;
                saveHistory();
            }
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
            if (object.has("hasTrack") && !bool(object, "hasTrack", "has_track", true)) {
                return emptyTrack();
            }

            String title = string(object, "title", "track", "trackName", "name");
            if (title.isBlank() || isIdle(title, string(object, "source", "sourceApp", "app"))) {
                return emptyTrack();
            }
            String artist = string(object, "artist", "artistName", "author");
            String album = string(object, "album", "albumName");
            String source = string(object, "source", "sourceApp", "app", "package");
            String coverUrl = string(object, "albumArt", "coverUrl", "cover", "artwork");
            long duration = time(object, "durationMs", "duration");
            long position = time(object, "positionMs", "currentTime", "position");
            boolean playing = bool(object, "isPlaying", "playing", true);
            long updatedAt = number(object, "updatedAt", System.currentTimeMillis());
            long age = Math.max(0L, System.currentTimeMillis() - updatedAt);
            if (playing && age < 21_600_000L) position += age;
            if (duration > 0L) position = Math.min(position, duration);

            return new LyricsTrack(title, artist.isBlank() ? artistFromTitle(title) : artist,
                    album, source, duration, position, System.nanoTime(), playing, coverUrl);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static LyricsTrack emptyTrack() {
        return new LyricsTrack("", "", "", "", 0L, 0L, System.nanoTime(), false);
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
                long parsed = normalizeTime(object.get(key).getAsDouble());
                if (parsed > 0L) return parsed;
            } catch (RuntimeException ignored) { }
        }
        return 0L;
    }

    private static long normalizeTime(double value) {
        if (!Double.isFinite(value) || value < 0.0) return 0L;
        double millis = value > 10_000.0 ? value : value * 1000.0;
        // Reject corrupt or implausible bridge timestamps instead of overflowing playback position.
        if (!Double.isFinite(millis) || millis > 604_800_000.0) return 0L;
        return Math.round(millis);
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
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) { }
        if (httpThread != null) httpThread.interrupt();
        pendingCommands.clear();
        latest = null;
        synchronized (history) { history.clear(); }
        fileModifiedTimes.clear();
    }
}
