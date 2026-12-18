package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.class_156;

/**
 * Google/YouTube account integration for the Music Hub.
 *
 * Uses an installed-app OAuth flow with PKCE and a loopback callback. No
 * Google client secret is stored or shipped in the Minecraft client.
 */
public final class YouTubeOAuth {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-YouTube-OAuth");
        thread.setDaemon(true);
        return thread;
    });

    private static volatile String clientId = NebulaOAuth.YOUTUBE_CLIENT_ID;
    private static volatile String accessToken = "";
    private static volatile String refreshToken = "";
    private static volatile long accessExpiresAt;
    private static volatile String status = "disconnected";
    private static volatile String error = "";
    private static volatile List<Playlist> playlists = List.of();
    private static volatile long authGeneration;
    private static volatile ServerSocket callbackServer;

    private YouTubeOAuth() {}

    public static String status() { return status; }
    public static String error() { return error; }
    public static boolean connected() { return !refreshToken.isBlank() || !accessToken.isBlank(); }
    public static List<Playlist> playlists() { return playlists; }

    public static synchronized void setClientId(String value) {
        String next = value == null ? "" : value.trim();
        if (!next.equals(clientId)) {
            clientId = next;
            accessToken = "";
            refreshToken = "";
            accessExpiresAt = 0;
            playlists = List.of();
            status = "disconnected";
            save();
        }
    }

    public static String clientId() { return clientId; }

    public static synchronized void login() {
        if (clientId.isBlank()) {
            status = "error";
            error = "Google OAuth Client ID belum diatur.";
            return;
        }
        if ("waiting".equals(status)) return;
        long generation = ++authGeneration;
        status = "waiting";
        error = "";
        IO.execute(() -> loginFlow(generation));
    }

    private static void loginFlow(long generation) {
        String verifier = NebulaOAuth.newVerifier();
        String state = NebulaOAuth.newState();
        try (ServerSocket server = new ServerSocket()) {
            server.setReuseAddress(true);
            callbackServer = server;
            server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),
                    NebulaOAuth.YOUTUBE_CALLBACK_PORT), 2);
            server.setSoTimeout(300000);
            String url = NebulaOAuth.youtubeAuthorizationUrl(clientId, verifier, state);
            class_156.method_668().method_670(url);

            String code = null;
            while (code == null) {
                if (generation != authGeneration) return;
                try (Socket socket = server.accept()) {
                    if (generation != authGeneration) return;
                    socket.setSoTimeout(5000);
                    String request = readLine(socket.getInputStream());
                    String target = request.split(" ").length > 1 ? request.split(" ")[1] : "/";
                    if (!target.startsWith("/callback")) {
                        reply(socket, 404, "Not found");
                        continue;
                    }
                    Map<String, String> query = parseQuery(
                            target.contains("?") ? target.substring(target.indexOf('?') + 1) : "");
                    if (!state.equals(query.get("state"))) {
                        reply(socket, 400, "Login state tidak cocok. Silakan ulangi login dari Nebula.");
                        continue;
                    }
                    if (query.containsKey("error")) {
                        reply(socket, 200, "Login Google dibatalkan. Kamu bisa kembali ke Nebula.");
                        throw new IllegalStateException("Google login: " + query.get("error"));
                    }
                    code = query.get("code");
                    if (code == null || code.isBlank()) {
                        reply(socket, 400, "Kode login tidak ditemukan.");
                        continue;
                    }
                    reply(socket, 200, "Google terhubung ke Nebula LyricsZymu. Kamu bisa kembali ke Minecraft.");
                }
            }
            if (generation != authGeneration) return;
            exchangeCode(code, verifier, generation);
            if (generation != authGeneration) return;
            status = "connected";
            error = "";
            loadPlaylists();
        } catch (BindException exception) {
            if (generation != authGeneration) return;
            status = "error";
            error = "Port callback YouTube sedang digunakan. Tutup proses login lama lalu coba lagi.";
        } catch (Exception exception) {
            if (generation != authGeneration) return;
            status = "error";
            error = safeMessage(exception);
            LyricsZymu.LOG.warn("[Nebula LyricsZymu] YouTube login failed: {}", error);
        } finally {
            if (callbackServer != null && !callbackServer.isClosed()) callbackServer = null;
        }
    }

    private static void exchangeCode(String code, String verifier, long generation) throws Exception {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("client_id", clientId);
        form.put("code", code);
        form.put("code_verifier", verifier);
        form.put("grant_type", "authorization_code");
        form.put("redirect_uri", NebulaOAuth.YOUTUBE_REDIRECT_URI);
        JsonObject response = postForm("https://oauth2.googleapis.com/token", form);
        applyTokens(response, generation);
    }

    private static synchronized void applyTokens(JsonObject response, long generation) {
        if (generation != authGeneration) return;
        if (response.has("access_token")) accessToken = response.get("access_token").getAsString();
        if (response.has("refresh_token")) refreshToken = response.get("refresh_token").getAsString();
        int expires = response.has("expires_in") ? response.get("expires_in").getAsInt() : 3600;
        accessExpiresAt = System.currentTimeMillis() + Math.max(60, expires - 60) * 1000L;
        save();
    }

    private static synchronized void save() {
        try {
            JsonObject data = new JsonObject();
            data.addProperty("clientId", clientId);
            data.addProperty("refreshToken", refreshToken);
            Path file = ConfigManager.dir().resolve("youtube-oauth.json");
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, data.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception ignored) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception exception) {
            LyricsZymu.LOG.warn("[Nebula LyricsZymu] Could not save YouTube session", exception);
        }
    }

    public static synchronized void load() {
        try {
            Path file = ConfigManager.dir().resolve("youtube-oauth.json");
            if (!Files.exists(file)) return;
            JsonObject data = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            String savedClientId = data.has("clientId") ? data.get("clientId").getAsString() : "";
            if (!savedClientId.isBlank()) clientId = savedClientId;
            refreshToken = data.has("refreshToken") ? data.get("refreshToken").getAsString() : "";
            status = refreshToken.isBlank() ? "disconnected" : "connected";
        } catch (Exception exception) {
            status = "error";
            error = "Sesi YouTube tidak dapat dibaca.";
        }
    }

    public static synchronized void logout() {
        ++authGeneration;
        ServerSocket pending = callbackServer;
        callbackServer = null;
        if (pending != null) try { pending.close(); } catch (Exception ignored) {}
        accessToken = "";
        refreshToken = "";
        accessExpiresAt = 0;
        playlists = List.of();
        status = "disconnected";
        error = "";
        save();
    }

    private static String token() throws Exception {
        long generation = authGeneration;
        if (!accessToken.isBlank() && System.currentTimeMillis() < accessExpiresAt) return accessToken;
        if (refreshToken.isBlank()) return null;
        Map<String, String> form = new LinkedHashMap<>();
        form.put("client_id", clientId);
        form.put("refresh_token", refreshToken);
        form.put("grant_type", "refresh_token");
        JsonObject response = postForm("https://oauth2.googleapis.com/token", form);
        if (generation != authGeneration) return null;
        applyTokens(response, generation);
        return generation == authGeneration ? accessToken : null;
    }

    public static void refreshPlaylists() {
        IO.execute(() -> {
            try {
                loadPlaylists();
            } catch (Exception exception) {
                error = safeMessage(exception);
                status = "error";
            }
        });
    }

    private static void loadPlaylists() throws Exception {
        long generation = authGeneration;
        String bearer = token();
        if (bearer == null) throw new IllegalStateException("Akun Google belum login.");
        List<Playlist> found = new ArrayList<>();
        String page = "";
        boolean retriedUnauthorized = false;
        do {
            String url = "https://www.googleapis.com/youtube/v3/playlists?part=snippet,contentDetails&mine=true&maxResults=50"
                    + (page.isBlank() ? "" : "&pageToken=" + java.net.URLEncoder.encode(page, StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + bearer)
                    .GET().build();
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 401) {
                if (retriedUnauthorized) throw new IllegalStateException("Sesi Google kedaluwarsa. Login ulang diperlukan.");
                retriedUnauthorized = true;
                accessToken = "";
                accessExpiresAt = 0;
                bearer = token();
                if (bearer == null) throw new IllegalStateException("Sesi Google kedaluwarsa. Login ulang diperlukan.");
                continue;
            }
            if (response.statusCode() != 200) throw new IllegalStateException("YouTube API HTTP " + response.statusCode());
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray items = json.has("items") ? json.getAsJsonArray("items") : new JsonArray();
            for (var element : items) {
                JsonObject item = element.getAsJsonObject();
                JsonObject snippet = item.getAsJsonObject("snippet");
                JsonObject details = item.getAsJsonObject("contentDetails");
                found.add(new Playlist(
                        item.has("id") ? item.get("id").getAsString() : "",
                        snippet != null && snippet.has("title") ? snippet.get("title").getAsString() : "Untitled playlist",
                        snippet != null && snippet.has("description") ? snippet.get("description").getAsString() : "",
                        details != null && details.has("itemCount") ? details.get("itemCount").getAsInt() : 0));
            }
            page = json.has("nextPageToken") ? json.get("nextPageToken").getAsString() : "";
        } while (!page.isBlank() && found.size() < 500);
        if (generation != authGeneration) return;
        playlists = List.copyOf(found);
        status = "connected";
        error = "";
    }

    /** Loads a public playlist by ID or standard YouTube playlist URL. */
    public static void loadPublicPlaylist(String input) {
        long generation = authGeneration;
        IO.execute(() -> {
            try {
                String id = extractPlaylistId(input);
                if (id.isBlank()) throw new IllegalArgumentException("Masukkan URL playlist YouTube atau ID playlist.");
                String bearer = token();
                Playlist external;
                if (bearer == null) {
                    external = loadPublicPlaylistPage(id);
                } else {
                    String endpoint = "https://www.googleapis.com/youtube/v3/playlists?part=snippet,contentDetails&id="
                            + java.net.URLEncoder.encode(id, StandardCharsets.UTF_8);
                    HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                            .timeout(Duration.ofSeconds(15))
                            .header("Authorization", "Bearer " + bearer)
                            .GET().build();
                    HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    if (response.statusCode() != 200) throw new IllegalStateException("YouTube playlist API HTTP " + response.statusCode());
                    JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                    JsonArray items = json.has("items") ? json.getAsJsonArray("items") : new JsonArray();
                    if (items.isEmpty()) throw new IllegalStateException("Playlist tidak ditemukan atau tidak dapat diakses.");
                    JsonObject item = items.get(0).getAsJsonObject();
                    JsonObject snippet = item.getAsJsonObject("snippet");
                    JsonObject details = item.getAsJsonObject("contentDetails");
                    external = new Playlist(id,
                            snippet != null && snippet.has("title") ? snippet.get("title").getAsString() : "YouTube playlist",
                            snippet != null && snippet.has("description") ? snippet.get("description").getAsString() : "",
                            details != null && details.has("itemCount") ? details.get("itemCount").getAsInt() : 0);
                }
                if (generation != authGeneration) return;
                List<Playlist> merged = new ArrayList<>(playlists);
                merged.removeIf(existing -> existing.id().equals(id));
                merged.add(0, external);
                playlists = List.copyOf(merged);
                // Importing a public URL is not an account login.
                status = connected() ? "connected" : "disconnected";
                error = "";
            } catch (Exception exception) {
                if (generation != authGeneration) return;
                error = safeMessage(exception);
            }
        });
    }

    /**
     * Imports playable video entries from a public/unlisted YouTube playlist into
     * an existing local LyricsZymu playlist. Private playlists still require owner
     * authentication and are not bypassed.
     */
    public static void importPublicPlaylist(String input, String localPlaylistId) {
        long generation = authGeneration;
        IO.execute(() -> {
            try {
                String id = extractPlaylistId(input);
                if (id.isBlank()) throw new IllegalArgumentException("Masukkan URL playlist YouTube atau ID playlist.");
                Playlist metadata = loadPublicPlaylistPage(id);
                String pageUrl = "https://www.youtube.com/playlist?list="
                        + java.net.URLEncoder.encode(id, StandardCharsets.UTF_8);
                HttpRequest pageRequest = HttpRequest.newBuilder(URI.create(pageUrl))
                        .timeout(Duration.ofSeconds(20))
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
                        .header("Accept-Language", "en-US,en;q=0.9")
                        .GET().build();
                HttpResponse<String> pageResponse = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(8))
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .build().send(pageRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (pageResponse.statusCode() != 200) {
                    throw new IllegalStateException("Playlist YouTube tidak dapat dibaca (HTTP " + pageResponse.statusCode() + ").");
                }
                String initialData = extractJsonObject(pageResponse.body(), "ytInitialData");
                if (initialData.isBlank()) {
                    throw new IllegalStateException("Daftar video playlist tidak ditemukan. Coba playlist Public atau Unlisted.");
                }
                NativeMusicHub.YtBatchResult parsed = NativeMusicHub.parseYoutubeWebJson(initialData);
                if (generation != authGeneration) return;
                if (parsed.tracks.isEmpty()) {
                    throw new IllegalStateException("Playlist terbaca, tetapi tidak ada video yang bisa diimpor.");
                }
                PlaylistManager manager = PlaylistManager.get();
                int added = 0;
                for (NativeAudioPlayer.NativeTrack track : parsed.tracks) {
                    if (generation != authGeneration) return;
                    if (manager.addTrack(localPlaylistId, track)) added++;
                }
                manager.setStatusNotice("Impor YouTube selesai: " + added + " dari " + parsed.tracks.size()
                        + " track ditambahkan (" + metadata.title() + ")");
            } catch (Exception exception) {
                if (generation != authGeneration) return;
                error = safeMessage(exception);
                PlaylistManager.get().setStatusNotice("Impor YouTube gagal: " + error);
            }
        });
    }

    /** Extracts a balanced JSON object assigned to a page variable. */
    private static String extractJsonObject(String html, String variable) {
        if (html == null || variable == null) return "";
        int marker = html.indexOf(variable);
        if (marker < 0) return "";
        int start = html.indexOf('{', marker + variable.length());
        if (start < 0) return "";
        int depth = 0;
        boolean quoted = false;
        boolean escaped = false;
        for (int i = start; i < html.length(); i++) {
            char c = html.charAt(i);
            if (quoted) {
                if (escaped) escaped = false;
                else if (c == '\\\\') escaped = true;
                else if (c == '"') quoted = false;
                continue;
            }
            if (c == '"') quoted = true;
            else if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return html.substring(start, i + 1);
        }
        return "";
    }

    /**
     * Public and unlisted playlists can be previewed from their watch page without
     * signing in. Private playlists remain inaccessible without the owner's account.
     */
    private static Playlist loadPublicPlaylistPage(String id) throws Exception {
        String url = "https://www.youtube.com/playlist?list=" + java.net.URLEncoder.encode(id, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .GET().build();
        HttpResponse<String> response = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Playlist YouTube tidak dapat dibuka (HTTP " + response.statusCode() + ").");
        }
        String html = response.body();
        if (html == null || html.isBlank() || html.contains("This playlist is private")) {
            throw new IllegalStateException("Playlist Private atau tidak tersedia. Playlist Private memerlukan login pemilik.");
        }
        String title = matchHtml(html, "\\\"title\\\"\\s*:\\s*\\\"((?:\\\\\\\\.|[^\\\"])*)\\\"");
        if (title.isBlank()) title = matchHtml(html, "<meta[^>]+name=\\\"title\\\"[^>]+content=\\\"([^\\\"]*)\\\"");
        if (title.isBlank()) title = "YouTube playlist";
        int count = 0;
        String countText = matchHtml(html, "\\\"videoCount\\\"\\s*:\\s*\\\"(\\d+)\\\"");
        if (!countText.isBlank()) {
            try { count = Integer.parseInt(countText); } catch (NumberFormatException ignored) {}
        }
        if (count == 0) {
            java.util.regex.Matcher videos = java.util.regex.Pattern.compile("\\\"playlistVideoRenderer\\\"\\s*:").matcher(html);
            while (videos.find()) count++;
        }
        if (html.contains("unavailableMessageRenderer") && count == 0) {
            throw new IllegalStateException("Playlist tidak tersedia atau bersifat Private.");
        }
        return new Playlist(id, decodeHtml(title), "Diimpor dari URL YouTube (tanpa login)", count);
    }

    private static String matchHtml(String input, String regex) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(regex).matcher(input);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String decodeHtml(String value) {
        return value.replace("&amp;", "&").replace("&quot;", "\\\"")
                .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">");
    }

    private static String extractPlaylistId(String input) {
        if (input == null) return "";
        String value = input.trim();
        int marker = value.indexOf("list=");
        if (marker >= 0) {
            String id = value.substring(marker + 5);
            int end = id.indexOf('&');
            return end >= 0 ? id.substring(0, end) : id;
        }
        return value.matches("[A-Za-z0-9_-]{8,}") ? value : "";
    }

    private static JsonObject postForm(String endpoint, Map<String, String> values) throws Exception {
        StringBuilder body = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (body.length() > 0) body.append('&');
            body.append(java.net.URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            body.append('=').append(java.net.URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String reason = json.has("error_description") ? json.get("error_description").getAsString()
                    : json.has("error") ? json.get("error").getAsString() : "HTTP " + response.statusCode();
            throw new IllegalStateException(reason);
        }
        return json;
    }

    private static String readLine(InputStream input) throws Exception {
        StringBuilder line = new StringBuilder();
        int value;
        while ((value = input.read()) != -1 && value != '\n' && line.length() < 8192) {
            if (value != '\r') line.append((char) value);
        }
        return line.toString();
    }

    private static void reply(Socket socket, int code, String message) throws Exception {
        byte[] html = ("<!doctype html><meta charset=utf-8><title>Nebula LyricsZymu</title>"
                + "<body style=\"background:#0b1020;color:#eee;font:16px sans-serif;display:grid;place-items:center;height:90vh;text-align:center\"><p>"
                + message + "</p></body>").getBytes(StandardCharsets.UTF_8);
        OutputStream output = socket.getOutputStream();
        output.write(("HTTP/1.1 " + code + (code == 200 ? " OK" : " Error")
                + "\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + html.length
                + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        output.write(html);
        output.flush();
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            int split = pair.indexOf('=');
            if (split > 0) result.put(
                    URLDecoder.decode(pair.substring(0, split), StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.substring(split + 1), StandardCharsets.UTF_8));
        }
        return result;
    }

    private static String safeMessage(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null || message.isBlank() ? throwable.getClass().getSimpleName() : message;
    }

    public record Playlist(String id, String title, String description, int trackCount) {}
}
