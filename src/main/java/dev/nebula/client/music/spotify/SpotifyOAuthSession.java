package dev.nebula.client.music.spotify;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Spotify Authorization Code + PKCE session adapted from LyricsZymu's SpotifyWeb flow.
 * The callback is loopback-only; no client secret is required or stored.
 */
public final class SpotifyOAuthSession implements SpotifyApiClient.AccessTokenProvider, AutoCloseable {
    public static final String REDIRECT_URI = "http://127.0.0.1:8789/callback";
    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final String PROFILE_URL = "https://api.spotify.com/v1/me";
    private static final String SCOPES = String.join(" ",
            "user-read-playback-state", "user-read-currently-playing",
            "user-modify-playback-state", "user-library-read",
            "playlist-read-private", "user-read-recently-played");
    private static final int MAX_RESPONSE = 1024 * 1024;

    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Nebula-Spotify-OAuth");
        thread.setDaemon(true);
        return thread;
    });
    private final Path sessionFile = FabricLoader.getInstance().getConfigDir()
            .resolve("nebulaclient").resolve("spotify-session.json");

    private String clientId = "";
    private String accessToken = "";
    private String refreshToken = "";
    private long accessExpiresAt;
    private String status = "disconnected";
    private String lastError = "";
    private boolean closed;
    private boolean loginInProgress;

    public SpotifyOAuthSession() {
        load();
    }

    public synchronized void setClientId(String value) {
        String next = value == null ? "" : value.trim();
        if (loginInProgress || closed) return;
        if (next.equals(clientId)) return;
        clientId = next;
        accessToken = "";
        refreshToken = "";
        accessExpiresAt = 0L;
        status = "disconnected";
        lastError = "";
        save();
    }

    public synchronized String clientId() { return clientId; }
    public synchronized String status() { return status; }
    public synchronized String lastError() { return lastError; }
    public synchronized boolean connected() { return !refreshToken.isBlank(); }

    /** Starts a real browser OAuth flow and completes only after Spotify exchanges the code. */
    public CompletableFuture<LoginResult> login() {
        synchronized (this) {
            if (closed) return CompletableFuture.completedFuture(LoginResult.failure("Spotify session is closed."));
            if (clientId.isBlank()) {
                status = "error";
                lastError = "Set your Spotify Developer Client ID first.";
                return CompletableFuture.completedFuture(LoginResult.failure(lastError));
            }
            if (loginInProgress) {
                return CompletableFuture.completedFuture(LoginResult.failure("Spotify login is already in progress."));
            }
            loginInProgress = true;
            status = "waiting";
            lastError = "";
        }
        try {
            return CompletableFuture.supplyAsync(this::runLoginFlow, worker)
                    .whenComplete((result, failure) -> {
                        synchronized (SpotifyOAuthSession.this) {
                            loginInProgress = false;
                            if (failure != null && !closed) {
                                status = "error";
                                lastError = message(failure instanceof Exception exception
                                        ? exception : new IllegalStateException(failure));
                            }
                        }
                    });
        } catch (java.util.concurrent.RejectedExecutionException rejected) {
            synchronized (this) {
                loginInProgress = false;
                status = "error";
                lastError = "Spotify login worker is unavailable.";
            }
            return CompletableFuture.completedFuture(LoginResult.failure(lastError));
        }
    }

    private LoginResult runLoginFlow() {
        String verifier = randomToken(48);
        String stateTag = randomToken(18);
        String challenge;
        try {
            challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
        } catch (Exception error) {
            return fail(error);
        }

        try (ServerSocket server = new ServerSocket()) {
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 8789), 2);
            server.setSoTimeout(300_000);

            String authorize = "https://accounts.spotify.com/authorize?" + form(Map.of(
                    "client_id", clientId(),
                    "response_type", "code",
                    "redirect_uri", REDIRECT_URI,
                    "scope", SCOPES,
                    "code_challenge_method", "S256",
                    "code_challenge", challenge,
                    "state", stateTag));
            Util.getPlatform().openUri(URI.create(authorize));

            String code = null;
            while (code == null) {
                try (Socket socket = server.accept()) {
                    socket.setSoTimeout(5000);
                    String requestLine = readRequestLine(socket.getInputStream());
                    String[] parts = requestLine.split(" ", 3);
                    if (parts.length != 3 || !"GET".equals(parts[0])
                            || !("HTTP/1.0".equals(parts[2]) || "HTTP/1.1".equals(parts[2]))) {
                        reply(socket, 400, "Invalid callback request. Return to Minecraft.");
                        continue;
                    }
                    URI callbackTarget;
                    try {
                        callbackTarget = URI.create(parts[1]);
                    } catch (IllegalArgumentException malformedTarget) {
                        reply(socket, 400, "Invalid callback URL. Return to Minecraft.");
                        continue;
                    }
                    if (callbackTarget.isAbsolute() || callbackTarget.getRawFragment() != null
                            || !"/callback".equals(callbackTarget.getRawPath())) {
                        reply(socket, 404, "Not found. Return to Minecraft.");
                        continue;
                    }
                    Map<String, String> query = parseQuery(parts[1]);
                    String returnedState = query.getOrDefault("state", "");
                    if (!MessageDigest.isEqual(stateTag.getBytes(StandardCharsets.UTF_8),
                            returnedState.getBytes(StandardCharsets.UTF_8))) {
                        reply(socket, 400, "Spotify state validation failed. Return to Minecraft and retry.");
                        continue;
                    }
                    if (query.containsKey("error")) {
                        reply(socket, 400, "Spotify authorization was denied. You can close this page.");
                        return fail(new IllegalStateException("Spotify authorization denied: " + query.get("error")));
                    }
                    code = query.get("code");
                    if (code == null || code.isBlank()) {
                        reply(socket, 400, "Authorization code missing. Return to Minecraft and retry.");
                        continue;
                    }
                    reply(socket, 200, "Spotify connected successfully. Return to Minecraft / Zalith Launcher.");
                }
            }

            exchangeAuthorizationCode(code, verifier);
            synchronized (this) {
                status = "connected";
                lastError = "";
            }
            return LoginResult.successResult();
        } catch (Exception error) {
            return fail(error);
        }
    }

    private void exchangeAuthorizationCode(String code, String verifier) throws Exception {
        HttpResult response = requestToken(form(Map.of(
                "grant_type", "authorization_code",
                "code", code,
                "redirect_uri", REDIRECT_URI,
                "client_id", clientId(),
                "code_verifier", verifier)));
        if (response.status != 200) throw new IllegalStateException(tokenError(response));
        acceptTokens(response.body, false);
    }

    @Override
    public synchronized String accessToken() throws Exception {
        if (closed || refreshToken.isBlank() || clientId.isBlank()) return null;
        if (!accessToken.isBlank() && System.currentTimeMillis() < accessExpiresAt) return accessToken;

        HttpResult response = requestToken(form(Map.of(
                "grant_type", "refresh_token",
                "refresh_token", refreshToken,
                "client_id", clientId)));
        if (response.status == 400 || response.status == 401) {
            accessToken = "";
            refreshToken = "";
            accessExpiresAt = 0L;
            status = "disconnected";
            lastError = "Spotify refresh token expired or was revoked. Connect again.";
            save();
            return null;
        }
        if (response.status != 200) throw new IllegalStateException(tokenError(response));
        acceptTokens(response.body, true);
        return accessToken;
    }

    public CompletableFuture<SpotifyApiClient.ApiResult<Account>> account() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String token = accessToken();
                if (token == null) return SpotifyApiClient.ApiResult.failure("Spotify is not connected.");
                HttpResult response = request(PROFILE_URL, "GET", token, null);
                if (response.status != 200) throw new IllegalStateException("Spotify profile HTTP " + response.status);
                JsonObject json = JsonParser.parseString(response.body).getAsJsonObject();
                return SpotifyApiClient.ApiResult.success(new Account(
                        string(json, "id"), string(json, "display_name"),
                        string(json, "email"), string(json, "product"), string(json, "country")));
            } catch (Exception error) {
                return SpotifyApiClient.ApiResult.failure(message(error));
            }
        }, worker);
    }

    public synchronized void logout() {
        accessToken = "";
        refreshToken = "";
        accessExpiresAt = 0L;
        status = "disconnected";
        lastError = "";
        save();
    }

    private synchronized void acceptTokens(String body, boolean refresh) throws Exception {
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        String access = string(json, "access_token");
        if (access.isBlank()) throw new IllegalStateException("Spotify token response did not contain an access token.");
        accessToken = access;
        if (!refresh || !string(json, "refresh_token").isBlank()) {
            String newRefresh = string(json, "refresh_token");
            if (!newRefresh.isBlank()) refreshToken = newRefresh;
        }
        long expires = json.has("expires_in") ? json.get("expires_in").getAsLong() : 3600L;
        accessExpiresAt = System.currentTimeMillis() + Math.max(60L, expires) * 1000L - 60_000L;
        status = "connected";
        lastError = "";
        save();
    }

    private LoginResult fail(Exception error) {
        String message = message(error);
        synchronized (this) {
            status = "error";
            lastError = message;
        }
        return LoginResult.failure(message);
    }

    private HttpResult requestToken(String body) throws Exception {
        return request(TOKEN_URL, "POST", null, body);
    }

    private static HttpResult request(String address, String method, String bearer, String body) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("Accept", "application/json");
            if (bearer != null) connection.setRequestProperty("Authorization", "Bearer " + bearer);
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
            return new HttpResult(code, stream == null ? "" : readLimited(stream));
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private synchronized void load() {
        try {
            if (!Files.isRegularFile(sessionFile)) return;
            restrictToOwner(sessionFile);
            JsonObject json = JsonParser.parseString(Files.readString(sessionFile)).getAsJsonObject();
            clientId = string(json, "clientId");
            refreshToken = string(json, "refreshToken");
            if (!refreshToken.isBlank()) status = "connected";
        } catch (Exception error) {
            status = "error";
            lastError = "Could not read Spotify session: " + message(error);
        }
    }

    private synchronized void save() {
        try {
            Files.createDirectories(sessionFile.getParent());
            // The directory contains only Nebula's Spotify session and is private to this user.
            restrictToOwner(sessionFile.getParent());
            JsonObject json = new JsonObject();
            json.addProperty("clientId", clientId);
            json.addProperty("refreshToken", refreshToken);
            Path temporary = sessionFile.resolveSibling(sessionFile.getFileName() + ".tmp");
            Files.writeString(temporary, json.toString(), StandardCharsets.UTF_8);
            restrictToOwner(temporary);
            try {
                Files.move(temporary, sessionFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupportedAtomicMove) {
                Files.move(temporary, sessionFile, StandardCopyOption.REPLACE_EXISTING);
            }
            restrictToOwner(sessionFile);
        } catch (Exception error) {
            lastError = "Could not persist Spotify session: " + message(error);
        }
    }

    /**
     * Restricts persisted OAuth material to the current OS user where the filesystem supports
     * owner permissions. Android app-private storage already provides an app sandbox; this
     * additionally protects desktop/Linux config directories from group/other access.
     */
    private static void restrictToOwner(Path path) {
        java.io.File file = path.toFile();
        file.setReadable(false, false);
        file.setWritable(false, false);
        if (Files.isDirectory(path)) file.setExecutable(false, false);
        file.setReadable(true, true);
        file.setWritable(true, true);
        if (Files.isDirectory(path)) file.setExecutable(true, true);
    }

    private static String readLimited(InputStream stream) throws Exception {
        try (InputStream input = stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
                if (output.size() > MAX_RESPONSE) throw new IllegalStateException("Spotify response exceeded size limit.");
            }
            return output.toString(StandardCharsets.UTF_8);
        }
    }

    private static String readRequestLine(InputStream input) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int value;
        while ((value = input.read()) != -1 && value != '\n') {
            if (output.size() >= 8192) throw new IllegalStateException("Callback request too large.");
            if (value != '\r') output.write(value);
        }
        return output.toString(StandardCharsets.US_ASCII);
    }

    private static void reply(Socket socket, int status, String message) throws Exception {
        byte[] body = ("<!doctype html><html><meta charset=\"utf-8\"><title>Spotify</title><body>"
                + message + "</body></html>").getBytes(StandardCharsets.UTF_8);
        OutputStream output = socket.getOutputStream();
        output.write(("HTTP/1.1 " + status + (status == 200 ? " OK" : " Bad Request")
                + "\r\nContent-Type: text/html; charset=utf-8\r\nConnection: close\r\nContent-Length: "
                + body.length + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        output.write(body);
        output.flush();
    }

    private static Map<String, String> parseQuery(String target) throws Exception {
        int question = target.indexOf('?');
        String query = question >= 0 ? target.substring(question + 1) : "";
        int fragment = query.indexOf('#');
        if (fragment >= 0) query = query.substring(0, fragment);
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            if (pair.isBlank()) continue;
            int equals = pair.indexOf('=');
            String key = equals < 0 ? pair : pair.substring(0, equals);
            String value = equals < 0 ? "" : pair.substring(equals + 1);
            values.put(URLDecoder.decode(key, StandardCharsets.UTF_8),
                    URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return values;
    }

    private static String form(Map<String, String> values) {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (result.length() > 0) result.append('&');
            result.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            result.append('=').append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return result.toString();
    }

    private static String randomToken(int bytes) {
        byte[] value = new byte[bytes];
        new SecureRandom().nextBytes(value);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static String string(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : "";
    }

    private static String tokenError(HttpResult response) {
        try {
            JsonObject json = JsonParser.parseString(response.body).getAsJsonObject();
            String description = string(json, "error_description");
            if (!description.isBlank()) return "Spotify OAuth HTTP " + response.status + ": " + description;
        } catch (Exception ignored) { }
        return "Spotify OAuth returned HTTP " + response.status + ".";
    }

    private static String message(Exception error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    @Override
    public synchronized void close() {
        closed = true;
        worker.shutdownNow();
    }

    private record HttpResult(int status, String body) { }
    public record Account(String id, String displayName, String email, String product, String country) { }
    public record LoginResult(boolean success, String error) {
        static LoginResult successResult() { return new LoginResult(true, ""); }
        static LoginResult failure(String error) { return new LoginResult(false, error); }
    }
}
