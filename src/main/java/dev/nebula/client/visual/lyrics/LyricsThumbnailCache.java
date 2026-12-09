package dev.nebula.client.visual.lyrics;

import dev.nebula.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.NativeImage;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Small asynchronous thumbnail cache for YouTube Music search results. */
public final class LyricsThumbnailCache {
    private static final ExecutorService DOWNLOADS = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "Nebula lyrics thumbnails");
        thread.setDaemon(true);
        return thread;
    });
    private static final Map<String, ResourceLocation> READY = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

    private LyricsThumbnailCache() { }

    public static void draw(Ui ui, String url, int x, int y, int size) {
        ResourceLocation texture = texture(url);
        if (texture != null) {
            ui.g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0f, 0.0f,
                    size, size, size, size);
        } else {
            ui.card(x, y, size, size, 5, false);
            ui.text("♪", x + Math.max(3, size / 3), y + Math.max(3, size / 4), 0xFFB99AFF);
        }
    }

    private static ResourceLocation texture(String url) {
        if (url == null || url.isBlank() || FAILED.contains(url)) return null;
        ResourceLocation cached = READY.get(url);
        if (cached != null) return cached;
        if (LOADING.add(url)) {
            DOWNLOADS.execute(() -> load(url));
        }
        return null;
    }

    private static void load(String url) {
        NativeImage image = null;
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null
                    || !(host.equalsIgnoreCase("ytimg.com") || host.toLowerCase().endsWith(".ytimg.com")
                    || host.equalsIgnoreCase("googleusercontent.com")
                    || host.toLowerCase().endsWith(".googleusercontent.com"))) {
                FAILED.add(url);
                return;
            }
            HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "NebulaClient/1.0");
            connection.setInstanceFollowRedirects(true);
            try {
                int status = connection.getResponseCode();
                int length = connection.getContentLength();
                if (status != 200 || length > 2_000_000) {
                    FAILED.add(url);
                    return;
                }
                try (InputStream input = connection.getInputStream()) {
                    image = NativeImage.read(input);
                }
            } finally {
                connection.disconnect();
            }
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0
                    || image.getWidth() > 2048 || image.getHeight() > 2048) {
                if (image != null) image.close();
                FAILED.add(url);
                return;
            }
            NativeImage decoded = image;
            image = null;
            Minecraft.getInstance().execute(() -> {
                try {
                    ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                            "nebula", "lyrics/thumb/" + Integer.toHexString(url.hashCode()));
                    Minecraft.getInstance().getTextureManager().register(id,
                            new DynamicTexture(() -> "Nebula lyrics thumbnail", decoded));
                    READY.put(url, id);
                } catch (Throwable ignored) {
                    decoded.close();
                    FAILED.add(url);
                } finally {
                    LOADING.remove(url);
                }
            });
        } catch (Throwable ignored) {
            if (image != null) image.close();
            FAILED.add(url);
            LOADING.remove(url);
        }
    }
}
