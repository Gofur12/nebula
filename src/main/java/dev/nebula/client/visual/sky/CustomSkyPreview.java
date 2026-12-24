package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Render-thread-owned, bounded GPU cache for Custom Sky menu thumbnails. */
public final class CustomSkyPreview {
    private record Entry(Path path, FileTime modified, long size, Identifier id,
                         DynamicTexture texture, int width, int height) {}

    private static final int MAX_CACHED = 12;
    private static final Map<String, Entry> CACHE = new LinkedHashMap<>(16, 0.75f, true);
    private CustomSkyPreview() {}

    public static void render(GuiGraphics graphics, int x, int y, int width, int height, String filename) {
        if (width <= 0 || height <= 0) return;
        try {
            Path file = CustomSkyAssets.directory().resolve(Path.of(filename).getFileName()).normalize();
            if (!file.startsWith(CustomSkyAssets.directory().normalize())) {
                fallback(graphics, x, y, width, height, "Invalid image");
                return;
            }
            if (!Files.isRegularFile(file)) {
                remove(filename);
                fallback(graphics, x, y, width, height, "Preview unavailable");
                return;
            }
            FileTime modified = Files.getLastModifiedTime(file);
            long size = Files.size(file);
            Entry entry = CACHE.get(filename);
            if (entry == null || !entry.path().equals(file)
                    || !entry.modified().equals(modified) || entry.size() != size) {
                remove(filename);
                if (!CustomSkyAssets.isValidPng(file)) {
                    fallback(graphics, x, y, width, height, "Invalid PNG");
                    return;
                }
                entry = load(filename, file, modified, size);
                if (entry == null) {
                    fallback(graphics, x, y, width, height, "Preview load failed");
                    return;
                }
                CACHE.put(filename, entry);
                trimCache();
            }
            graphics.fill(x, y, x + width, y + height, 0xFF100B20);
            float imageAspect = entry.width() / (float) entry.height();
            float boxAspect = width / (float) height;
            int drawWidth = width, drawHeight = height;
            if (imageAspect > boxAspect) drawHeight = Math.max(1, Math.round(width / imageAspect));
            else drawWidth = Math.max(1, Math.round(height * imageAspect));
            int dx = x + (width - drawWidth) / 2;
            int dy = y + (height - drawHeight) / 2;
            graphics.blit(RenderPipelines.GUI_TEXTURED, entry.id(), dx, dy, 0f, 0f,
                    drawWidth, drawHeight, entry.width(), entry.height(), entry.width(), entry.height());
            graphics.fill(x, y, x + width, y + 1, 0x995E3CA8);
            graphics.fill(x, y + height - 1, x + width, y + height, 0x995E3CA8);
            graphics.fill(x, y, x + 1, y + height, 0x995E3CA8);
            graphics.fill(x + width - 1, y, x + width, y + height, 0x995E3CA8);
        } catch (java.io.IOException | RuntimeException exception) {
            fallback(graphics, x, y, width, height, "Preview unavailable");
        }
    }

    private static Entry load(String filename, Path file, FileTime modified, long size) throws java.io.IOException {
        Identifier id = Identifier.fromNamespaceAndPath("nebulaclient", "custom_sky/preview/" + safeKey(filename));
        try (InputStream input = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(input);
            int width = image.getWidth(), height = image.getHeight();
            DynamicTexture texture;
            try {
                texture = new DynamicTexture(() -> "Nebula Sky Preview: " + filename, image);
                Minecraft.getInstance().getTextureManager().register(id, texture);
            } catch (RuntimeException | Error failure) {
                image.close();
                throw failure;
            }
            return new Entry(file, modified, size, id, texture, width, height);
        }
    }

    private static String safeKey(String filename) {
        return filename.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
    }

    private static void trimCache() {
        while (CACHE.size() > MAX_CACHED) {
            String eldest = CACHE.keySet().iterator().next();
            remove(eldest);
        }
    }

    private static void remove(String filename) {
        Entry old = CACHE.remove(filename);
        if (old != null) Minecraft.getInstance().getTextureManager().release(old.id());
    }

    private static void fallback(GuiGraphics graphics, int x, int y, int width, int height, String label) {
        graphics.fill(x, y, x + width, y + height, 0xFF100B20);
        graphics.drawCenteredString(Minecraft.getInstance().font, label,
                x + width / 2, y + height / 2 - 4, 0xFFA99BC7);
    }

    public static void release() {
        for (Entry entry : CACHE.values()) Minecraft.getInstance().getTextureManager().release(entry.id());
        CACHE.clear();
    }

    public static void close() { release(); }
}
