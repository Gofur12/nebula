package dev.nebula.client.music;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicReference;

/** Android/Zalith bridge with an inbound command queue; all I/O runs off the render thread. */
public final class MobileBridgeProvider implements MusicPlaybackProvider {
    private final String endpoint;
    private final int port;
    private final AtomicReference<MusicTrack> latest = new AtomicReference<>(new MusicTrack("", "", "", "android", 0, 0, false));
    private final ConcurrentLinkedQueue<String> commands = new ConcurrentLinkedQueue<>();
    private volatile boolean available, closed;
    private volatile String status = "Waiting for Android media bridge";
    private ServerSocket server;
    private Thread serverThread;

    public MobileBridgeProvider(String endpoint) { this(endpoint, 8765); }
    public MobileBridgeProvider(String endpoint, int port) {
        this.endpoint = endpoint == null || endpoint.isBlank() ? "http://127.0.0.1:3000/api/bridge/state" : endpoint.trim();
        this.port = Math.max(1025, Math.min(65534, port));
    }
    @Override public String id() { return "android-bridge"; }
    @Override public String displayName() { return "Android Media Bridge"; }
    @Override public boolean isAvailable() { return available; }
    @Override public MusicTrack poll() { return latest.get(); }
    public String status() { return status; }
    public int port() { return port; }
    public String receiverAddress() { return "127.0.0.1:" + port; }

    public synchronized void start() {
        if (serverThread != null || closed) return;
        try {
            server = new ServerSocket();
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 8);
            serverThread = new Thread(this::serve, "Nebula-MusicBridge-HTTP");
            serverThread.setDaemon(true);
            serverThread.start();
        } catch (IOException failure) { status = "Receiver unavailable on port " + port; }
    }

    public void refresh() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
            connection.setConnectTimeout(1200); connection.setReadTimeout(1800);
            connection.setRequestMethod("GET"); connection.setRequestProperty("Accept", "application/json");
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
            try (InputStream in = connection.getInputStream()) {
                if (accept(new String(in.readNBytes(65536), StandardCharsets.UTF_8))) {
                    available = true;
                    status = latest.get().isEmpty() ? "Bridge connected — no active track" : "Connected to Android media";
                }
            }
        } catch (Exception failure) {
            if (!available) status = "Android bridge unavailable: " + failure.getClass().getSimpleName();
        } finally { if (connection != null) connection.disconnect(); }
    }

    private boolean accept(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject track = child(root, "state", "track", "nowPlaying", "now_playing", "media");
            if (track == null) track = root;
            String title = str(track, "title", "track", "trackName", "name");
            if (title.isBlank()) {
                if (root.has("hasTrack") && !root.get("hasTrack").getAsBoolean()) {
                    latest.set(new MusicTrack("", "", "", "android", 0, 0, false)); available = true; return true;
                }
                return false;
            }
            long duration = timeMs(track, "durationMs", "duration_ms", "duration");
            long position = timeMs(track, "positionMs", "position_ms", "position", "currentTime");
            latest.set(new MusicTrack(title, str(track, "artist", "artistName", "artists", "author"),
                    str(track, "album", "albumName"), str(track, "source", "sourceApp"), duration, position,
                    bool(track, "playing", "isPlaying", "is_playing")));
            available = true; return true;
        } catch (RuntimeException ignored) { return false; }
    }

    private void serve() {
        while (!closed && server != null && !server.isClosed()) {
            try (Socket socket = server.accept()) { socket.setSoTimeout(2500); handle(socket); }
            catch (IOException failure) { if (!closed) status = "Bridge receiver interrupted"; }
        }
    }
    private void handle(Socket socket) throws IOException {
        InputStream in = socket.getInputStream();
        String request = line(in);
        if (request == null) return;
        String[] parts = request.split(" ");
        String method = parts[0].toUpperCase(Locale.ROOT);
        String path = parts.length > 1 ? parts[1].split("\\?", 2)[0] : "/";
        int length = 0, count = 0; String header;
        while ((header = line(in)) != null && !header.isEmpty() && count++ < 64) {
            int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).equalsIgnoreCase("Content-Length")) {
                try { length = Math.max(0, Math.min(65536, Integer.parseInt(header.substring(colon + 1).trim()))); }
                catch (NumberFormatException ignored) {}
            }
        }
        String body = "";
        if (length > 0 && (method.equals("POST") || method.equals("PUT")))
            body = new String(in.readNBytes(length), StandardCharsets.UTF_8);
        if (method.equals("OPTIONS")) { response(socket, 204, ""); return; }
        if (path.equals("/command") && method.equals("GET")) {
            response(socket, 200, "{\"ok\":true,\"command\":\"" + esc(commands.poll()) + "\"}"); return;
        }
        if ((path.equals("/state") || path.equals("/api/bridge/state")) && method.equals("GET")) {
            MusicTrack t = latest.get();
            response(socket, 200, "{\"ok\":true,\"hasTrack\":" + !t.isEmpty() + ",\"title\":\"" + esc(t.title)
                    + "\",\"artist\":\"" + esc(t.artist) + "\",\"playing\":" + t.playing + "}"); return;
        }
        if ((path.equals("/state") || path.equals("/api/bridge/state") || path.equals("/update"))
                && (method.equals("POST") || method.equals("PUT"))) {
            boolean accepted = accept(body);
            response(socket, accepted ? 200 : 400, accepted ? "{\"ok\":true}" : "{\"ok\":false}"); return;
        }
        response(socket, 200, "{\"ok\":true,\"service\":\"Nebula-MobileBridge\",\"port\":" + port + "}");
    }
    private static String line(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream(); int c;
        while ((c = in.read()) != -1 && c != 10) if (c != 13 && b.size() < 8192) b.write(c);
        return c == -1 && b.size() == 0 ? null : b.toString(StandardCharsets.US_ASCII);
    }
    private static void response(Socket socket, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        String reason = code == 204 ? "No Content" : code >= 400 ? "Bad Request" : "OK";
        String headers = "HTTP/1.1 " + code + " " + reason + "\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: "
                + bytes.length + "\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: Content-Type\r\nConnection: close\r\n\r\n";
        OutputStream out = socket.getOutputStream(); out.write(headers.getBytes(StandardCharsets.US_ASCII)); out.write(bytes); out.flush();
    }
    private static String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r"); }
    private static JsonObject child(JsonObject root, String... keys) {
        for (String k : keys) { JsonElement v = root.get(k); if (v != null && v.isJsonObject()) return v.getAsJsonObject(); }
        return null;
    }
    private static String str(JsonObject root, String... keys) {
        for (String k : keys) { JsonElement v = root.get(k); if (v == null || v.isJsonNull()) continue;
            if (v.isJsonPrimitive()) return v.getAsString(); if (v.isJsonArray() && !v.getAsJsonArray().isEmpty()) return v.getAsJsonArray().get(0).getAsString(); }
        return "";
    }
    private static long timeMs(JsonObject root, String... keys) {
        for (String k : keys) {
            JsonElement v = root.get(k);
            if (v == null || !v.isJsonPrimitive()) continue;
            try {
                double value = v.getAsDouble();
                if (!Double.isFinite(value) || value <= 0) return 0;
                // Explicit *Ms fields are always milliseconds; generic duration/position fields are seconds.
                boolean explicitlyMillis = k.endsWith("Ms") || k.endsWith("_ms");
                double millis = explicitlyMillis ? value : value * 1000.0;
                return millis >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(millis);
            } catch (RuntimeException ignored) { return 0; }
        }
        return 0;
    }
    private static boolean bool(JsonObject root, String... keys) {
        for (String k : keys) { JsonElement v=root.get(k); if(v!=null && v.isJsonPrimitive()) {
            try { return v.getAsBoolean(); } catch(RuntimeException ignored) { String s=v.getAsString().toLowerCase(Locale.ROOT); return s.equals("true") || s.equals("1") || s.equals("playing"); }
        }} return false;
    }
    @Override public void playPause() { commands.offer("play_pause"); }
    @Override public void next() { commands.offer("next"); }
    @Override public void previous() { commands.offer("previous"); }
    @Override public void seek(long positionMs) { commands.offer("seek:" + Math.max(0, positionMs)); }
    @Override public synchronized void close() {
        closed = true; try { if (server != null) server.close(); } catch (IOException ignored) {}
        if (serverThread != null) serverThread.interrupt(); serverThread = null; server = null;
    }
}
