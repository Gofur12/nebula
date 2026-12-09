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
    private static final long FAILURE_RETRY_MS = TimeUnit.SECONDS.toMillis(30);
    private static final RemoteImageCache DOWNLOADS = new RemoteImageCache();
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
            // A future may finish after CLIENT_STOPPING, or Minecraft may reject work
            // once its executor has begun shutting down. Never strand the URL in PENDING.
            try {
                Minecraft.getInstance().execute(
                        () -> registerDownloaded(url, image, error, generation));
            } catch (RuntimeException unavailable) {
                synchronized (TEXTURES) {
                    if (generation == lifecycleGeneration) PENDING.remove(url);
                }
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

    private static void registerDownloaded(String url, RemoteImageCache.ImageData data,
                                            Throwable error, long generation) {
        synchronized (TEXTURES) {
            if (generation != lifecycleGeneration || closed) return;
            PENDING.remove(url);
        }
        if (error != null || data == null || data.isEmpty()) {
            synchronized (TEXTURES) {
                if (generation == lifecycleGeneration && !closed) {
                    FAILED_UNTIL.put(url, System.currentTimeMillis() + FAILURE_RETRY_MS);
                }
            }
            return;
        }

        NativeImage decoded = null;
        try {
            byte[] bytes = data.bytes();
            try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
                decoded = NativeImage.read(input);
            }
            if (decoded == null) throw new IOException("Unsupported or invalid cover image.");

            Identifier id = identifier(url);
            DynamicTexture texture = new DynamicTexture(() -> "Nebula Music Cover", decoded);
            decoded = null; // DynamicTexture owns the decoded NativeImage.
            Minecraft.getInstance().getTextureManager().register(id, texture);

            synchronized (TEXTURES) {
                // A shutdown can invalidate this completion while it is being decoded.
                if (closed || generation != lifecycleGeneration) {
                    Minecraft.getInstance().getTextureManager().release(id);
                    return;
                }
                TEXTURES.put(url, new TextureEntry(id, texture));
                FAILED_UNTIL.remove(url);
                evictIfNeeded();
            }
        } catch (Exception failure) {
            if (decoded != null) decoded.close();
            synchronized (TEXTURES) {
                if (generation == lifecycleGeneration && !closed) {
                    FAILED_UNTIL.put(url, System.currentTimeMillis() + FAILURE_RETRY_MS);
                }
            }
            NebulaClient.LOGGER.debug("Could not decode music cover image: {}", failure.toString());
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
