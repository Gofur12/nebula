package dev.nebula.client.music.art;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Bounded asynchronous byte cache for music thumbnails and cover art.
 *
 * This class deliberately stops before Minecraft texture registration: downloads and cache
 * bookkeeping stay off the render thread, while a client-side texture adapter can consume the
 * returned immutable image bytes on the appropriate game thread.
 */
public final class RemoteImageCache implements AutoCloseable {
    private static final int MAX_ENTRIES = 32;
    private static final int MAX_IMAGE_BYTES = 1 * 1024 * 1024;
    private static final int MAX_IN_FLIGHT = 34;
    private static final long TTL_MS = TimeUnit.MINUTES.toMillis(15);

    private final ExecutorService workers = new ThreadPoolExecutor(
            2, 2, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(32), task -> {
                Thread thread = new Thread(task, "Nebula-Music-Art");
                thread.setDaemon(true);
                return thread;
            }, new ThreadPoolExecutor.AbortPolicy());
    private final Map<String, CacheEntry> cache = new LinkedHashMap<>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };
    private final ConcurrentHashMap<String, CompletableFuture<ImageData>> inFlight = new ConcurrentHashMap<>();
    private volatile boolean closed;

    /**
     * Loads an HTTPS image without blocking the caller. Concurrent requests for the same URL
     * share one network operation. Empty results represent invalid URLs, HTTP errors, or failures.
     */
    public CompletableFuture<ImageData> load(String imageUrl) {
        String url = imageUrl == null ? "" : imageUrl.trim();
        if (closed || !isHttpsUrl(url)) return CompletableFuture.completedFuture(ImageData.empty());

        synchronized (cache) {
            CacheEntry cached = cache.get(url);
            if (cached != null && cached.expiresAtMs > System.currentTimeMillis()) {
                return CompletableFuture.completedFuture(cached.image);
            }
            if (cached != null) cache.remove(url);
        }

        synchronized (inFlight) {
            CompletableFuture<ImageData> existing = inFlight.get(url);
            if (existing != null) return existing;
            // Keep active downloads and queued work bounded on mobile devices.
            if (inFlight.size() >= MAX_IN_FLIGHT) {
                return CompletableFuture.completedFuture(ImageData.empty());
            }

            CompletableFuture<ImageData> pending = new CompletableFuture<>();
            inFlight.put(url, pending);
            try {
                workers.execute(() -> {
                    try {
                        ImageData image = download(url);
                        if (!image.isEmpty() && !closed) {
                            synchronized (cache) {
                                cache.put(url, new CacheEntry(image, System.currentTimeMillis() + TTL_MS));
                            }
                        }
                        pending.complete(image);
                    } catch (RuntimeException exception) {
                        pending.complete(ImageData.empty());
                    } finally {
                        inFlight.remove(url, pending);
                    }
                });
            } catch (java.util.concurrent.RejectedExecutionException rejected) {
                inFlight.remove(url, pending);
                pending.complete(ImageData.empty());
            }
            return pending;
        }
    }

    private ImageData download(String url) {
        String currentUrl = url;
        for (int redirect = 0; redirect <= 3; redirect++) {
            HttpURLConnection connection = null;
            try {
                // Do not let HttpURLConnection silently follow an HTTPS image URL to HTTP.
                // Some CDN redirects are legitimate, but every hop must remain HTTPS.
                if (!isHttpsUrl(currentUrl)) return ImageData.empty();
                connection = (HttpURLConnection) URI.create(currentUrl).toURL().openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(7000);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestProperty("Accept", "image/png,image/jpeg,image/*;q=0.8");
                connection.setRequestProperty("User-Agent", "NebulaClient/1.0");
                int status = connection.getResponseCode();

                if (status >= 300 && status < 400) {
                    String location = connection.getHeaderField("Location");
                    if (location == null || location.isBlank() || redirect == 3) {
                        return ImageData.empty();
                    }
                    URI next = URI.create(currentUrl).resolve(location);
                    currentUrl = next.toString();
                    continue;
                }
                if (status < 200 || status >= 300) return ImageData.empty();

                String contentType = connection.getContentType();
                String mediaType = contentType == null ? "" : contentType
                        .split(";", 2)[0].trim().toLowerCase(java.util.Locale.ROOT);
                // NativeImage's decoder supports these common cover formats; reject other
                // image/* responses (for example animated GIF/SVG) before handing bytes to it.
                if (!mediaType.equals("image/png") && !mediaType.equals("image/jpeg")) {
                    return ImageData.empty();
                }
                int declaredLength = connection.getContentLength();
                if (declaredLength > MAX_IMAGE_BYTES) return ImageData.empty();

                try (InputStream input = connection.getInputStream();
                     ByteArrayOutputStream output = new ByteArrayOutputStream(
                             declaredLength > 0 ? declaredLength : 16 * 1024)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                        if (output.size() > MAX_IMAGE_BYTES) return ImageData.empty();
                    }
                    byte[] bytes = output.toByteArray();
                    return bytes.length == 0 ? ImageData.empty() : new ImageData(bytes, contentType);
                }
            } catch (Exception ignored) {
                return ImageData.empty();
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        return ImageData.empty();
    }

    private static boolean isHttpsUrl(String value) {
        if (value.isEmpty()) return false;
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null && !uri.getHost().isBlank();
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    public void clear() {
        synchronized (cache) {
            cache.clear();
        }
    }

    public int cachedCount() {
        synchronized (cache) {
            return cache.size();
        }
    }

    @Override
    public void close() {
        closed = true;
        workers.shutdownNow();
        inFlight.clear();
        clear();
    }

    private record CacheEntry(ImageData image, long expiresAtMs) {}

    /** Defensive byte-array wrapper; callers cannot mutate the cached payload. */
    public static final class ImageData {
        private static final ImageData EMPTY = new ImageData(new byte[0], "");
        private final byte[] bytes;
        private final String contentType;

        private ImageData(byte[] bytes, String contentType) {
            this.bytes = bytes == null ? new byte[0] : bytes.clone();
            this.contentType = contentType == null ? "" : contentType;
        }

        private static ImageData empty() { return EMPTY; }
        public byte[] bytes() { return bytes.clone(); }
        public String contentType() { return contentType; }
        public boolean isEmpty() { return bytes.length == 0; }
        public int sizeBytes() { return bytes.length; }
    }
}
