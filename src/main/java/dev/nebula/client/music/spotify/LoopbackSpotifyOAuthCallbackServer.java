package dev.nebula.client.music.spotify;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * One-shot loopback HTTP callback listener for Spotify Authorization Code + PKCE.
 * Owns exactly one server socket and worker thread; close() is safe to call repeatedly.
 */
public final class LoopbackSpotifyOAuthCallbackServer implements AutoCloseable {
    private static final int MAX_REQUEST_LINE = 8 * 1024;
    private static final int MAX_HEADER_LINE = 8 * 1024;
    private static final int MAX_HEADERS = 32;
    private final ServerSocket serverSocket;
    private final SpotifyOAuthFlow.Session session;
    private final SpotifyOAuthFlow flow;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final CompletableFuture<SpotifyOAuthFlow.CallbackResult> result = new CompletableFuture<>();
    private final Thread worker;

    public LoopbackSpotifyOAuthCallbackServer(SpotifyOAuthFlow.Session session) throws IOException {
        this(session, SpotifyOAuthFlow.REDIRECT_URI, 180_000);
    }

    /** Configurable endpoint and timeout are exposed for isolated contract tests. */
    LoopbackSpotifyOAuthCallbackServer(
            SpotifyOAuthFlow.Session session, String redirectUri, int timeoutMillis) throws IOException {
        this.session = Objects.requireNonNull(session, "session");
        this.flow = new SpotifyOAuthFlow();
        Objects.requireNonNull(redirectUri, "redirectUri");
        java.net.URI uri = java.net.URI.create(redirectUri);
        if (!"http".equalsIgnoreCase(uri.getScheme()) || !"127.0.0.1".equals(uri.getHost())
                || uri.getPath() == null || !"/callback".equals(uri.getPath())
                || uri.getPort() < 0 || uri.getPort() > 65535 || timeoutMillis < 1) {
            throw new IllegalArgumentException("Invalid loopback callback endpoint or timeout");
        }
        this.serverSocket = new ServerSocket(uri.getPort(), 1, InetAddress.getByName("127.0.0.1"));
        this.serverSocket.setSoTimeout(timeoutMillis);
        this.redirectUri = "http://127.0.0.1:" + this.serverSocket.getLocalPort() + "/callback";
        this.worker = new Thread(this::listen, "Nebula-Spotify-OAuth-Callback");
        this.worker.setDaemon(true);
        this.worker.start();
    }

    private final String redirectUri;

    public CompletableFuture<SpotifyOAuthFlow.CallbackResult> result() {
        return result;
    }

    public String redirectUri() {
        return redirectUri;
    }

    private void listen() {
        try (Socket socket = serverSocket.accept()) {
            socket.setSoTimeout(5_000);
            BufferedReader input = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.US_ASCII));
            String requestLine = input.readLine();
            if (requestLine == null || requestLine.length() > MAX_REQUEST_LINE) {
                respond(socket, 400, "Invalid callback request.");
                result.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.INVALID, "", ""));
                return;
            }
            int headers = 0;
            String header;
            while ((header = input.readLine()) != null && !header.isEmpty()) {
                if (++headers > MAX_HEADERS || header.length() > MAX_HEADER_LINE) {
                    respond(socket, 431, "Callback headers are too large.");
                    result.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.INVALID, "", ""));
                    return;
                }
            }
            String[] parts = requestLine.split(" ", 3);
            if (parts.length != 3 || !"GET".equals(parts[0])
                    || !parts[2].startsWith("HTTP/1.")) {
                respond(socket, 405, "Only GET callbacks are accepted.");
                result.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.INVALID, "", ""));
                return;
            }
            String target = parts[1];
            if (!target.startsWith("/callback?") || target.indexOf('#') >= 0) {
                respond(socket, 400, "Invalid callback path.");
                result.complete(new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.INVALID, "", ""));
                return;
            }
            String callback = "http://127.0.0.1:8789" + target;
            SpotifyOAuthFlow.CallbackResult accepted = flow.acceptCallback(callback, session);
            respond(socket, accepted.status() == SpotifyOAuthFlow.CallbackStatus.INVALID ? 400 : 200,
                    accepted.status() == SpotifyOAuthFlow.CallbackStatus.AUTHORIZED
                            ? "Spotify authorization received. You can return to Nebula."
                            : "Spotify authorization was not completed. You can return to Nebula.");
            result.complete(accepted);
        } catch (SocketTimeoutException timeout) {
            result.completeExceptionally(new java.util.concurrent.TimeoutException(
                    "Spotify authorization callback timed out"));
        } catch (IOException failure) {
            if (!closed.get()) result.completeExceptionally(failure);
        } finally {
            close();
        }
    }

    private static void respond(Socket socket, int status, String message) throws IOException {
        byte[] body = ("<!doctype html><meta charset=\"utf-8\"><title>Nebula</title><p>"
                + message + "</p>").getBytes(StandardCharsets.UTF_8);
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(
                socket.getOutputStream(), StandardCharsets.US_ASCII));
        output.write("HTTP/1.1 " + status + (status == 200 ? " OK" : " Bad Request") + "\r\n");
        output.write("Content-Type: text/html; charset=utf-8\r\n");
        output.write("Cache-Control: no-store\r\n");
        output.write("Connection: close\r\n");
        output.write("Content-Length: " + body.length + "\r\n\r\n");
        output.flush();
        socket.getOutputStream().write(body);
        socket.getOutputStream().flush();
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) return;
        try {
            serverSocket.close();
        } catch (IOException ignored) {
            // Closing the listening socket is best-effort during shutdown.
        }
        if (!result.isDone()) result.completeExceptionally(
                new IOException("Spotify callback listener closed before authorization"));
    }
}
