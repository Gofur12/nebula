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

/** Small render-thread preview cache for the currently selected Custom Sky PNG. */
public final class CustomSkyPreview {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("nebulaclient", "custom_sky/menu_preview");
    private static Path cachedPath;
    private static FileTime cachedModified;
    private static long cachedSize = -1L;
    private static DynamicTexture texture;
    private static int imageWidth;
    private static int imageHeight;
    private static String error;

    private CustomSkyPreview() {}

    public static void render(GuiGraphics graphics, int x, int y, int width, int height, String filename) {
        Path file = CustomSkyAssets.directory().resolve(Path.of(filename).getFileName()).normalize();
        if (!file.startsWith(CustomSkyAssets.directory().normalize())) {
            drawFallback(graphics, x, y, width, height, "Invalid image path");
            return;
        }
        try {
            if (!Files.isRegularFile(file) || !CustomSkyAssets.isValidPng(file)) {
                release();
                drawFallback(graphics, x, y, width, height, "Preview unavailable");
                return;
            }
            FileTime modified = Files.getLastModifiedTime(file);
            long size = Files.size(file);
            if (texture == null || !file.equals(cachedPath) || !modified.equals(cachedModified) || size != cachedSize) {
                release();
                try (InputStream input = Files.newInputStream(file)) {
                    NativeImage image = NativeImage.read(input);
                    imageWidth = image.getWidth();
                    imageHeight = image.getHeight();
                    texture = new DynamicTexture(() -> "Nebula Custom Sky Preview", image);
                    Minecraft.getInstance().getTextureManager().register(ID, texture);
                }
                cachedPath = file;
                cachedModified = modified;
                cachedSize = size;
            }
            graphics.fill(x, y, x + width, y + height, 0xFF100B20);
            float imageAspect = imageWidth / (float) imageHeight;
            float boxAspect = width / (float) height;
            int drawWidth = width;
            int drawHeight = height;
            if (imageAspect > boxAspect) drawHeight = Math.max(1, Math.round(width / imageAspect));
            else drawWidth = Math.max(1, Math.round(height * imageAspect));
            int dx = x + (width - drawWidth) / 2;
            int dy = y + (height - drawHeight) / 2;
            graphics.blit(RenderPipelines.GUI_TEXTURED, ID, dx, dy, 0f, 0f,
                    drawWidth, drawHeight, imageWidth, imageHeight, imageWidth, imageHeight);
            graphics.fill(x, y, x + width, y + 1, 0x995E3CA8);
            graphics.fill(x, y + height - 1, x + width, y + height, 0x995E3CA8);
            graphics.fill(x, y, x + 1, y + height, 0x995E3CA8);
            graphics.fill(x + width - 1, y, x + width, y + height, 0x995E3CA8);
        } catch (Exception exception) {
            release();
            error = exception.getClass().getSimpleName();
            drawFallback(graphics, x, y, width, height, "Preview load failed");
        }
    }

    private static void drawFallback(GuiGraphics graphics, int x, int y, int width, int height, String label) {
        graphics.fill(x, y, x + width, y + height, 0xFF100B20);
        graphics.drawCenteredString(Minecraft.getInstance().font, label, x + width / 2, y + height / 2 - 4, 0xFFA99BC7);
    }

    public static void release() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(ID);
            texture = null;
        }
        cachedPath = null;
        cachedModified = null;
        cachedSize = -1L;
        imageWidth = imageHeight = 0;
    }

    public static void close() { release(); }
}
