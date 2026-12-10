package dev.nebula.client.music.art;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Render-thread GPU texture adapter for the asynchronous music cover-art byte cache.
 *
 * request() is non-blocking: downloads run in RemoteImageCache workers and decoding /
 * registration are marshalled to Minecraft's render thread. The URL-derived identifier
 * keeps artwork bound to its own search result instead of relying on list indices.
 */
public final class MusicTextureCache {
    private static final int MAX_TEXTURES = 48;
    private static final int MAX_FAILURE_ENTRIES = 96;
    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final long MAX_IMAGE_PIXELS = 1024L * 1024L;
    private static final long FAILURE_RETRY_MS = TimeUnit.SECONDS.toMillis(30);
    private static final RemoteImageCache DOWNLOADS = new RemoteImageCache();
    // NativeImage decoding is CPU work; keep it off Minecraft's render thread.
    private static final ExecutorService DECODER = new ThreadPoolExecutor(
            2, 2, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(32), task -> {
                Thread thread = new Thread(task, "Nebula-Music-Art-Decode");
                thread.setDaemon(true);
                return thread;
            }, new ThreadPoolExecutor.AbortPolicy());
    private static final Map<String, TextureEntry> TEXTURES = new LinkedHashMap<>(32, 0.75f, true);
    private static final Set<String> PENDING = new LinkedHashSet<>();
    private static final Map<String, Long> FAILED_UNTIL = new LinkedHashMap<>();
    private static boolean closed;
    /** Invalidates callbacks queued before a cache shutdown. Accessed under TEXTURES. */
    private static long lifecycleGeneration;

    private MusicTextureCache() {}

    /**
     * Schedules a cover download if needed and returns its stable texture identifier.
     * Until isLoaded() becomes true, callers should draw their normal placeholder.
     */
    public static Identifier request(String imageUrl) {
        String url = imageUrl == null ? "" : imageUrl.trim();
        Identifier id = identifier(url);
        if (url.isEmpty()) return id;

        final long generation;
        synchronized (TEXTURES) {
            if (closed || TEXTURES.containsKey(url) || PENDING.contains(url)) return id;
            Long retryAt = FAILED_UNTIL.get(url);
            if (retryAt != null && retryAt > System.currentTimeMillis()) return id;
            FAILED_UNTIL.remove(url);
            PENDING.add(url);
            generation = lifecycleGeneration;
        }

        DOWNLOADS.load(url).whenComplete((image, error) -> {
            // Decode on a bounded worker; only GPU texture registration uses the game thread.
            try {
                DECODER.execute(() -> decodeDownloaded(url, image, error, generation));
            } catch (RuntimeException saturatedOrStopped) {
                markFailed(url, generation);
            }
        });
        return id;
    }

    /** Returns true only after the GPU texture has been registered. */
    public static boolean isLoaded(String imageUrl) {
        String url = imageUrl == null ? "" : imageUrl.trim();
        synchronized (TEXTURES) {
            return TEXTURES.containsKey(url);
        }
    }

    /** Returns the texture identifier for drawing; call request() first. */
    public static Identifier identifier(String imageUrl) {
        String url = imageUrl == null ? "" : imageUrl.trim();
        if (url.isEmpty()) return Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "music/art/empty");
        return Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "music/art/" + sha256(url));
    }

    private static void decodeDownloaded(String url, RemoteImageCache.ImageData data,
                                          Throwable error, long generation) {
        if (error != null || data == null || data.isEmpty()) {
            markFailed(url, generation);
            return;
        }

        NativeImage decoded = null;
        try {
            byte[] bytes = data.bytes();
            // Check dimensions from the compressed headers before NativeImage allocates its
            // pixel buffer. The post-decode check below remains as defense in depth.
            if (!hasSafeImageDimensions(bytes)) {
                throw new IOException("Cover image dimensions exceed the mobile texture budget.");
            }
            try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
                decoded = NativeImage.read(input);
            }
            if (decoded == null) throw new IOException("Unsupported or invalid cover image.");

            // Compressed byte limits do not prevent decompression bombs. Reject oversized
            // dimensions before the image can be queued for GPU texture registration.
            int width = decoded.getWidth();
            int height = decoded.getHeight();
            long pixels = (long) width * (long) height;
            if (width <= 0 || height <= 0 || width > MAX_IMAGE_DIMENSION
                    || height > MAX_IMAGE_DIMENSION || pixels > MAX_IMAGE_PIXELS) {
                throw new IOException("Cover image dimensions exceed the mobile texture budget.");
            }

            NativeImage ready = decoded;
            decoded = null;
            try {
                Minecraft.getInstance().execute(() -> registerDecoded(url, ready, generation));
            } catch (RuntimeException unavailable) {
                ready.close();
                markFailed(url, generation);
            }
        } catch (Exception failure) {
            if (decoded != null) decoded.close();
            markFailed(url, generation);
            NebulaClient.LOGGER.debug("Could not decode music cover image: {}", failure.toString());
        }
    }

    private static void registerDecoded(String url, NativeImage decoded, long generation) {
        synchronized (TEXTURES) {
            if (generation != lifecycleGeneration || closed) {
                decoded.close();
                return;
            }
            PENDING.remove(url);
        }

        Identifier id = identifier(url);
        DynamicTexture texture = null;
        try {
            texture = new DynamicTexture(() -> "Nebula Music Cover", decoded);
            Minecraft.getInstance().getTextureManager().register(id, texture);
            synchronized (TEXTURES) {
                if (closed || generation != lifecycleGeneration) {
                    Minecraft.getInstance().getTextureManager().release(id);
                    return;
                }
                TEXTURES.put(url, new TextureEntry(id, texture));
                FAILED_UNTIL.remove(url);
                evictIfNeeded();
            }
        } catch (Exception failure) {
            if (texture == null) decoded.close();
            else Minecraft.getInstance().getTextureManager().release(id);
            markFailed(url, generation);
            NebulaClient.LOGGER.debug("Could not register music cover texture: {}", failure.toString());
        }
    }

    private static void markFailed(String url, long generation) {
        synchronized (TEXTURES) {
            if (generation == lifecycleGeneration && !closed) {
                PENDING.remove(url);
                FAILED_UNTIL.put(url, System.currentTimeMillis() + FAILURE_RETRY_MS);
                // Failed URLs are not part of the successful LRU cache. Bound this
                // retry map too, so browsing many broken thumbnails cannot grow it forever.
                while (FAILED_UNTIL.size() > MAX_FAILURE_ENTRIES) {
                    Iterator<String> oldest = FAILED_UNTIL.keySet().iterator();
                    if (!oldest.hasNext()) break;
                    oldest.next();
                    oldest.remove();
                }
            }
        }
    }

    private static void evictIfNeeded() {
        Iterator<Map.Entry<String, TextureEntry>> iterator = TEXTURES.entrySet().iterator();
        while (TEXTURES.size() > MAX_TEXTURES && iterator.hasNext()) {
            Map.Entry<String, TextureEntry> eldest = iterator.next();
            Minecraft.getInstance().getTextureManager().release(eldest.getValue().id());
            iterator.remove();
        }
    }

    /** Must be called during client shutdown on the render thread. */
    public static void close() {
        synchronized (TEXTURES) {
            if (closed) return;
            // Invalidate both downloads not yet dispatched and render-thread callbacks
            // already queued. Their generation check prevents stale GPU registration.
            closed = true;
            lifecycleGeneration++;
            PENDING.clear();
            FAILED_UNTIL.clear();
            for (TextureEntry entry : TEXTURES.values()) {
                Minecraft.getInstance().getTextureManager().release(entry.id());
            }
            TEXTURES.clear();
        }
        DOWNLOADS.close();
        DECODER.shutdownNow();
    }

    /**
     * Reads PNG IHDR or JPEG SOF dimensions without decoding pixels. This prevents a tiny
     * compressed image with enormous declared dimensions from allocating an oversized NativeImage.
     */
    private static boolean hasSafeImageDimensions(byte[] bytes) {
        if (bytes == null || bytes.length < 24) return false;
        // PNG: signature followed by the 13-byte IHDR chunk.
        if ((bytes[0] & 0xff) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e
                && bytes[3] == 0x47 && bytes[4] == 0x0d && bytes[5] == 0x0a
                && bytes[6] == 0x1a && bytes[7] == 0x0a) {
            if (bytes[12] != 'I' || bytes[13] != 'H' || bytes[14] != 'D' || bytes[15] != 'R') {
                return false;
            }
            long width = readUnsignedInt(bytes, 16);
            long height = readUnsignedInt(bytes, 20);
            return safeDimensions(width, height);
        }

        // JPEG: walk marker segments until a Start Of Frame header is found.
        if ((bytes[0] & 0xff) != 0xff || (bytes[1] & 0xff) != 0xd8) return false;
        int offset = 2;
        while (offset + 1 < bytes.length) {
            if ((bytes[offset] & 0xff) != 0xff) return false;
            while (offset < bytes.length && (bytes[offset] & 0xff) == 0xff) offset++;
            if (offset >= bytes.length) return false;
            int marker = bytes[offset++] & 0xff;
            if (marker == 0xd9 || marker == 0xda) return false;
            if (marker == 0x01 || (marker >= 0xd0 && marker <= 0xd7)) continue;
            if (offset + 1 >= bytes.length) return false;
            int segmentLength = ((bytes[offset] & 0xff) << 8) | (bytes[offset + 1] & 0xff);
            if (segmentLength < 2 || offset + segmentLength > bytes.length) return false;
            if ((marker >= 0xc0 && marker <= 0xc3)
                    || (marker >= 0xc5 && marker <= 0xc7)
                    || (marker >= 0xc9 && marker <= 0xcb)
                    || (marker >= 0xcd && marker <= 0xcf)) {
                if (segmentLength < 7) return false;
                long height = ((bytes[offset + 3] & 0xff) << 8) | (bytes[offset + 4] & 0xff);
                long width = ((bytes[offset + 5] & 0xff) << 8) | (bytes[offset + 6] & 0xff);
                return safeDimensions(width, height);
            }
            offset += segmentLength;
        }
        return false;
    }

    private static long readUnsignedInt(byte[] bytes, int offset) {
        return ((long) (bytes[offset] & 0xff) << 24)
                | ((long) (bytes[offset + 1] & 0xff) << 16)
                | ((long) (bytes[offset + 2] & 0xff) << 8)
                | (long) (bytes[offset + 3] & 0xff);
    }

    private static boolean safeDimensions(long width, long height) {
        return width > 0L && height > 0L && width <= MAX_IMAGE_DIMENSION
                && height <= MAX_IMAGE_DIMENSION && width * height <= MAX_IMAGE_PIXELS;
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception impossible) {
            throw new IllegalStateException("SHA-256 is unavailable.", impossible);
        }
    }

    private record TextureEntry(Identifier id, DynamicTexture texture) {}
}
