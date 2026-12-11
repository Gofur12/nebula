package dev.nebula.client.music.net;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeoutException;

/**
 * Small Android-compatible HTTP transport for the music subsystem.
 *
 * <p>This is an isolated transport boundary. It intentionally does not create
 * threads or register callbacks; callers retain ownership of scheduling and
 * cancellation. It uses URLConnection rather than java.net.http so the
 * subsystem does not require the newer desktop HTTP client API on Android.</p>
 */
public final class HttpTransport {
    public static final String USER_AGENT =
            "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)";
    private static final int CONNECT_TIMEOUT_MS = 4_000;
    private static final int DEFAULT_TIMEOUT_MS = 8_000;
    private static final int SEND_TIMEOUT_MS = 10_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_TEXT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_BINARY_BYTES = 16 * 1024 * 1024;

    /** Absolute wall-clock deadline in milliseconds, scoped to the calling thread. */
    public static final ThreadLocal<Long> DEADLINE = new ThreadLocal<>();

    private HttpTransport() {
    }

    public static String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    public static String query(Map<String, String> params) {
        StringJoiner joiner = new StringJoiner("&");
        if (params != null) {
            params.forEach((key, value) -> {
                if (value != null) {
                    joiner.add(enc(key) + "=" + enc(value));
                }
            });
        }
        return joiner.toString();
    }

    public static Response get(String url, Map<String, String> headers) throws Exception {
        return execute("GET", url, headers, null, DEFAULT_TIMEOUT_MS, MAX_TEXT_BYTES, true);
    }

    public static byte[] getBytes(String url) throws Exception {
        Response response = execute("GET", url, null, null,
                SEND_TIMEOUT_MS, MAX_BINARY_BYTES, false);
        return response.code() == HttpURLConnection.HTTP_OK ? response.bodyBytes() : null;
    }

    public static Response send(String method, String url, Map<String, String> headers,
                                String form) throws Exception {
        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("HTTP method must not be blank");
        }
        byte[] body = form == null ? null : form.getBytes(StandardCharsets.UTF_8);
        return execute(method, url, headers, body,
                SEND_TIMEOUT_MS, MAX_TEXT_BYTES, false);
    }

    private static int requestTimeout(int fallbackMs) throws TimeoutException {
        Long deadline = DEADLINE.get();
        if (deadline == null) {
            return fallbackMs;
        }
        long remaining = Math.min(fallbackMs, deadline - System.currentTimeMillis());
        if (remaining < 300L) {
            throw new TimeoutException("music request deadline has expired");
        }
        return (int) remaining;
    }

    private static Response execute(String method, String rawUrl, Map<String, String> headers,
                                    byte[] body, int timeoutMs, int maxBytes,
                                    boolean honorDeadline) throws Exception {
        URI initial = URI.create(rawUrl);
        URI current = initial;
        Map<String, String> requestHeaders = headers;
        for (int redirects = 0; ; redirects++) {
            int remainingTimeout = honorDeadline ? requestTimeout(timeoutMs) : timeoutMs;
            String scheme = current.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                throw new IOException("Only HTTP and HTTPS URLs are supported");
            }

            HttpURLConnection connection = (HttpURLConnection) new URL(current.toString()).openConnection();
            try {
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(Math.min(CONNECT_TIMEOUT_MS, remainingTimeout));
                connection.setReadTimeout(remainingTimeout);
                connection.setRequestMethod(method);
                connection.setRequestProperty("User-Agent", USER_AGENT);
                if (requestHeaders != null) {
                    requestHeaders.forEach(connection::setRequestProperty);
                }
                if (body != null) {
                    connection.setDoOutput(true);
                    if (headers == null || !headers.keySet().stream()
                            .anyMatch(key -> "content-type".equalsIgnoreCase(key))) {
                        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    }
                    connection.setFixedLengthStreamingMode(body.length);
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body);
                    }
                }

                int status = connection.getResponseCode();
                if (isRedirect(status)) {
                    String location = connection.getHeaderField("Location");
                    if (location == null || redirects >= MAX_REDIRECTS) {
                        throw new IOException("HTTP redirect limit exceeded or Location missing");
                    }
                    URI next = current.resolve(location);
                    String nextScheme = next.getScheme();
                    if (!"http".equalsIgnoreCase(nextScheme) && !"https".equalsIgnoreCase(nextScheme)) {
                        throw new IOException("Redirect target must use HTTP or HTTPS");
                    }
                    if ("https".equalsIgnoreCase(scheme) && "http".equalsIgnoreCase(nextScheme)) {
                        throw new IOException("HTTPS to HTTP redirects are not allowed");
                    }
                    if (!sameOrigin(current, next)) {
                        requestHeaders = withoutSensitiveHeaders(requestHeaders);
                    }
                    current = next;
                    if (status == HttpURLConnection.HTTP_SEE_OTHER
                            || ((status == HttpURLConnection.HTTP_MOVED_PERM
                            || status == HttpURLConnection.HTTP_MOVED_TEMP)
                            && !"GET".equalsIgnoreCase(method)
                            && !"HEAD".equalsIgnoreCase(method))) {
                        method = "GET";
                        body = null;
                    }
                    continue;
                }

                InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
                byte[] bytes = stream == null ? new byte[0] : readBounded(stream, maxBytes);
                return new Response(status, bytes);
            } finally {
                connection.disconnect();
            }
        }
    }

    private static boolean sameOrigin(URI first, URI second) {
        return first.getScheme().equalsIgnoreCase(second.getScheme())
                && first.getHost() != null
                && first.getHost().equalsIgnoreCase(second.getHost())
                && effectivePort(first) == effectivePort(second);
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() >= 0) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }

    private static Map<String, String> withoutSensitiveHeaders(Map<String, String> headers) {
        if (headers == null || headers.isEmpty()) {
            return headers;
        }
        java.util.Map<String, String> safe = new java.util.LinkedHashMap<>();
        headers.forEach((name, value) -> {
            if (!"authorization".equalsIgnoreCase(name)
                    && !"proxy-authorization".equalsIgnoreCase(name)
                    && !"cookie".equalsIgnoreCase(name)
                    && !"cookie2".equalsIgnoreCase(name)) {
                safe.put(name, value);
            }
        });
        return safe;
    }

    private static boolean isRedirect(int status) {
        return status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_SEE_OTHER
                || status == 307 || status == 308;
    }

    private static byte[] readBounded(InputStream input, int maxBytes) throws IOException {
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int total = 0;
            int read;
            while ((read = stream.read(buffer)) != -1) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new IOException("HTTP request interrupted");
                }
                total += read;
                if (total > maxBytes) {
                    throw new IOException("HTTP response exceeds " + maxBytes + " bytes");
                }
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    public record Response(int code, byte[] rawBody) {
        public Response {
            rawBody = rawBody == null ? new byte[0] : rawBody.clone();
        }

        @Override
        public byte[] rawBody() {
            return this.rawBody.clone();
        }

        public String body() {
            return new String(this.rawBody, StandardCharsets.UTF_8);
        }

        public byte[] bodyBytes() {
            return this.rawBody.clone();
        }
    }
}
