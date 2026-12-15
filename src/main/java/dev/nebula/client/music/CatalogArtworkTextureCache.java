package dev.nebula.client.music;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import dev.nebula.client.music.MusicStableId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;

/**
 * Small bounded thumbnail cache for provider catalog rows.
 * Network downloads happen off-thread; image decoding and GPU uploads happen on the render thread.
 */
public final class CatalogArtworkTextureCache {
    private static final int MAX_ENTRIES = 32;
    private static final int MAX_BYTES = 262_144;
    private static final Semaphore DOWNLOADS = new Semaphore(4);
    private static final Map<String, Entry> CACHE = new LinkedHashMap<>(16, 0.75f, true);

    private CatalogArtworkTextureCache() {}

    public static void render(GuiGraphics graphics, String uri, int x, int y, int size) {
        if (size <= 0) return;
        graphics.fill(x, y, x + size, y + size, 0xFF171126);
        if (uri == null || !uri.startsWith("https://")) {
            placeholder(graphics, x, y, size);
            return;
        }

        Entry entry = CACHE.get(uri);
        if (entry == null) {
            entry = new Entry(uri);
            CACHE.put(uri, entry);
            trim();
        }
        if (entry.texture == null && !entry.loading && !entry.invalid && entry.bytes == null) {
            schedule(uri, entry);
        }
        if (entry.texture == null && entry.bytes != null) {
            upload(entry);
        }
        if (entry.texture == null || entry.invalid) {
            placeholder(graphics, x, y, size);
            return;
        }

        graphics.blit(RenderPipelines.GUI_TEXTURED, entry.id, x, y, 0f, 0f,
                size, size, entry.width, entry.height, entry.width, entry.height);
        graphics.fill(x, y, x + size, y + 1, 0x995E3CA8);
        graphics.fill(x, y + size - 1, x + size, y + size, 0x995E3CA8);
        graphics.fill(x, y, x + 1, y + size, 0x995E3CA8);
        graphics.fill(x + size - 1, y, x + size, y + size, 0x995E3CA8);
    }

    private static void schedule(String uri, Entry entry) {
        if (!DOWNLOADS.tryAcquire()) return;
        entry.loading = true;
        CompletableFuture.runAsync(() -> {
            try {
                byte[] bytes = Dev.lyricszymu.media.NativeAudioPlayer.downloadBytes(uri, MAX_BYTES);
                entry.bytes = bytes == null || bytes.length < 64 ? null : bytes;
                entry.invalid = entry.bytes == null;
            } catch (IOException | RuntimeException failure) {
                entry.invalid = true;
            } finally {
                entry.loading = false;
                DOWNLOADS.release();
            }
        });
    }

    private static void upload(Entry entry) {
        byte[] bytes = entry.bytes;
        if (bytes == null) return;
        try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
            NativeImage image = NativeImage.read(input);
            entry.width = image.getWidth();
            entry.height = image.getHeight();
            try {
                entry.texture = new DynamicTexture(() -> "Nebula catalog thumbnail", image);
                Minecraft.getInstance().getTextureManager().register(entry.id, entry.texture);
                entry.bytes = null;
            } catch (RuntimeException | Error failure) {
                image.close();
                throw failure;
            }
        } catch (IOException | RuntimeException failure) {
            entry.invalid = true;
            entry.bytes = null;
            entry.width = 0;
            entry.height = 0;
        }
    }

    private static void trim() {
        while (CACHE.size() > MAX_ENTRIES) {
            Iterator<Map.Entry<String, Entry>> iterator = CACHE.entrySet().iterator();
            if (!iterator.hasNext()) return;
            Entry removed = iterator.next().getValue();
            iterator.remove();
            if (removed.texture != null) Minecraft.getInstance().getTextureManager().release(removed.id);
        }
    }

    public static void close(Minecraft minecraft) {
        for (Entry entry : CACHE.values()) {
            if (entry.texture != null) minecraft.getTextureManager().release(entry.id);
        }
        CACHE.clear();
    }

    private static void placeholder(GuiGraphics graphics, int x, int y, int size) {
        graphics.fill(x + 2, y + 2, x + size - 2, y + size - 2, 0xFF24183B);
        graphics.drawCenteredString(Minecraft.getInstance().font, "♪",
                x + size / 2, y + size / 2 - 4, 0xFFBFA7F5);
    }

    private static final class Entry {
        private final Identifier id;
        private volatile byte[] bytes;
        private volatile boolean loading;
        private volatile boolean invalid;
        private DynamicTexture texture;
        private int width;
        private int height;

        private Entry(String uri) {
            this.id = Identifier.fromNamespaceAndPath("nebulaclient",
                    "music/catalog/" + MusicStableId.sha256(uri));
        }
    }
}
