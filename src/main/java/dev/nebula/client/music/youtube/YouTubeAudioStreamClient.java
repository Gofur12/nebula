package dev.nebula.client.music.youtube;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Opens a resolved YouTube audio URL as a cancellable, progressive HTTP stream.
 *
 * This class deliberately does not decode audio or touch Minecraft/OpenAL. The caller owns
 * the returned stream on its decoder worker and must close the handle on stop/skip/shutdown.
 * Every redirect remains HTTPS, and byte-range seeks are accepted only when the server
 * confirms the exact requested offset.
 */
public final class YouTubeAudioStreamClient implements AutoCloseable {
    private static final int CONNECT_TIMEOUT_MS = 7_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_REDIRECTS = 5;

    private final ExecutorService opener = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "Nebula-YouTube-AudioStream");
        thread.setDaemon(true);
        return thread;
    });
    private final Set<StreamHandle> activeStreams = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private volatile boolean closed;

    /**
     * Opens a progressive stream without buffering the complete song in memory.
     *
     * @param url resolved HTTPS audio URL
     * @param expectedMimeType MIME type selected by YouTubeAudioResolver
     * @param byteOffset zero for normal playback, or an exact byte offset for a range seek
     */
    public CompletableFuture<OpenResult> open(String url, String expectedMimeType, long byteOffset) {
        if (closed) return CompletableFuture.completedFuture(OpenResult.failure("Audio stream client is closed."));
        if (byteOffset < 0L || !YouTubeAudioResolver.supportsReferenceDecoder(expectedMimeType)) {
            return CompletableFuture.completedFuture(OpenResult.failure("Unsupported audio format or byte offset."));
        }
        final URI initial;
        try {
            initial = URI.create(url == null ? "" : url.trim());
            validateHttps(initial);
        } catch (RuntimeException invalid) {
            return CompletableFuture.completedFuture(OpenResult.failure("Audio URL must be a valid HTTPS URL."));
        }
        return CompletableFuture.supplyAsync(() -> openBlocking(initial, expectedMimeType, byteOffset), opener);
    }

    private OpenResult openBlocking(URI initial, String expectedMimeType, long byteOffset) {
        URI target = initial;
        for (int redirects = 0; redirects <= MAX_REDIRECTS; redirects++) {
            if (closed || Thread.currentThread().isInterrupted()) {
                return OpenResult.failure("Audio stream opening was cancelled.");
            }
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) target.toURL().openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Accept", expectedMimeType + ", */*;q=0.5");
                connection.setRequestProperty("Accept-Encoding", "identity");
                connection.setRequestProperty("User-Agent", "NebulaClient/1.0");
                if (byteOffset > 0L) connection.setRequestProperty("Range", "bytes=" + byteOffset + "-");

                int status = connection.getResponseCode();
                if (isRedirect(status)) {
                    String location = connection.getHeaderField("Location");
                    connection.disconnect();
                    if (location == null || location.isBlank()) {
                        return OpenResult.failure("Audio server returned a redirect without a destination.");
                    }
                    if (redirects == MAX_REDIRECTS) {
                        return OpenResult.failure("Audio server exceeded the redirect limit.");
                    }
                    target = target.resolve(location);
                    validateHttps(target);
                    continue;
                }
                if (status != HttpURLConnection.HTTP_OK && status != HttpURLConnection.HTTP_PARTIAL) {
                    connection.disconnect();
                    return OpenResult.failure("Audio server returned HTTP " + status + ".");
                }
                if (byteOffset > 0L && status != HttpURLConnection.HTTP_PARTIAL) {
                    connection.disconnect();
                    return OpenResult.failure("Audio server does not support byte-range seeking.");
                }
                if (status == HttpURLConnection.HTTP_PARTIAL
                        && !rangeStartsAt(connection.getHeaderField("Content-Range"), byteOffset)) {
                    connection.disconnect();
                    return OpenResult.failure("Audio server returned an unexpected byte range.");
                }

                String responseMime = baseMime(connection.getContentType());
                String expectedBase = baseMime(expectedMimeType);
                if (!responseMime.isEmpty() && !responseMime.equals("application/octet-stream")
                        && !responseMime.equals(expectedBase)) {
                    connection.disconnect();
                    return OpenResult.failure("Audio server returned an unexpected content type.");
                }

                InputStream input = connection.getInputStream();
                if (closed) {
                    input.close();
                    connection.disconnect();
                    return OpenResult.failure("Audio stream client is closed.");
                }
                StreamHandle handle = new StreamHandle(connection, input,
                        connection.getContentLengthLong(), byteOffset, responseMime);
                activeStreams.add(handle);
                if (closed) {
                    handle.close();
                    return OpenResult.failure("Audio stream client is closed.");
                }
                return OpenResult.success(handle);
            } catch (Exception failure) {
                if (connection != null) connection.disconnect();
                String message = failure.getMessage();
                return OpenResult.failure(message == null || message.isBlank()
                        ? "Could not open the YouTube audio stream." : message);
            }
        }
        return OpenResult.failure("Could not resolve the audio stream redirect.");
    }

    private static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }

    private static void validateHttps(URI uri) {
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("Only HTTPS audio endpoints are permitted.");
        }
    }

    private static boolean rangeStartsAt(String contentRange, long requestedOffset) {
        if (contentRange == null) return false;
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(?i)^bytes\\s+(\\d+)-(\\d+)/(?:\\d+|\\*)$")
                .matcher(contentRange.trim());
        if (!matcher.matches()) return false;
        try {
            long start = Long.parseLong(matcher.group(1));
            long end = Long.parseLong(matcher.group(2));
            return start == requestedOffset && end >= start;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }

    private static String baseMime(String value) {
        if (value == null) return "";
        int separator = value.indexOf(';');
        return (separator >= 0 ? value.substring(0, separator) : value)
                .trim().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        for (StreamHandle handle : activeStreams.toArray(StreamHandle[]::new)) handle.close();
        opener.shutdownNow();
        try {
            opener.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public final class StreamHandle implements AutoCloseable {
        private final HttpURLConnection connection;
        private final InputStream input;
        private final long contentLength;
        private final long byteOffset;
        private final String mimeType;
        private final AtomicBoolean handleClosed = new AtomicBoolean();

        private StreamHandle(HttpURLConnection connection, InputStream input, long contentLength,
                             long byteOffset, String mimeType) {
            this.connection = connection;
            this.input = input;
            this.contentLength = contentLength;
            this.byteOffset = byteOffset;
            this.mimeType = mimeType;
        }

        public InputStream input() { return input; }
        public long contentLength() { return contentLength; }
        public long byteOffset() { return byteOffset; }
        public String mimeType() { return mimeType; }
        public boolean isClosed() { return handleClosed.get(); }

        @Override
        public void close() {
            if (!handleClosed.compareAndSet(false, true)) return;
            try {
                input.close();
            } catch (IOException ignored) {
                // Closing the connection below is still required to release the socket.
            } finally {
                connection.disconnect();
                activeStreams.remove(this);
            }
        }
    }

    public record OpenResult(StreamHandle stream, String error) {
        public OpenResult {
            error = error == null ? "" : error;
        }
        public boolean success() { return stream != null && error.isEmpty(); }
        public static OpenResult success(StreamHandle stream) { return new OpenResult(stream, ""); }
        public static OpenResult failure(String error) { return new OpenResult(null, error); }
    }
}
