package dev.nebula.client.music;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Render-thread-owned GPU cache for the active music cover.
 * Decodes only when the source sequence changes and releases its texture on shutdown.
 */
public final class MusicArtworkTextureCache {
    private static final Identifier TEXTURE_ID =
            Identifier.fromNamespaceAndPath("nebulaclient", "music/current_cover");

    private static DynamicTexture texture;
    private static long loadedSequence = Long.MIN_VALUE;
    private static int imageWidth;
    private static int imageHeight;
    private static boolean invalid;

    private MusicArtworkTextureCache() {}

    public static void render(GuiGraphics graphics, ArtworkSnapshotStore.Snapshot snapshot,
                              int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        graphics.fill(x, y, x + width, y + height, 0xFF100B20);
        if (snapshot == null || !snapshot.isPresent()) {
            release(Minecraft.getInstance());
            graphics.drawCenteredString(Minecraft.getInstance().font, "♪",
                    x + width / 2, y + height / 2 - 4, 0xFFA99BC7);
            return;
        }

        if (snapshot.sequence() != loadedSequence) {
            release(Minecraft.getInstance());
            loadedSequence = snapshot.sequence();
            byte[] bytes = snapshot.bytes();
            try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
                NativeImage image = NativeImage.read(input);
                imageWidth = image.getWidth();
                imageHeight = image.getHeight();
                try {
                    texture = new DynamicTexture(() -> "Nebula Music Cover", image);
                    Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, texture);
                    invalid = false;
                } catch (RuntimeException | Error failure) {
                    image.close();
                    throw failure;
                }
            } catch (IOException | RuntimeException failure) {
                invalid = true;
                texture = null;
                imageWidth = 0;
                imageHeight = 0;
            }
        }

        if (texture == null || invalid || imageWidth <= 0 || imageHeight <= 0) {
            graphics.drawCenteredString(Minecraft.getInstance().font, "♪",
                    x + width / 2, y + height / 2 - 4, 0xFFA99BC7);
            graphics.drawString(Minecraft.getInstance().font, "Invalid cover",
                    x + width + 8, y + height / 2 - 4, 0xFFFF8FA8);
            return;
        }

        float imageAspect = imageWidth / (float) imageHeight;
        float boxAspect = width / (float) height;
        int drawWidth = width;
        int drawHeight = height;
        if (imageAspect > boxAspect) drawHeight = Math.max(1, Math.round(width / imageAspect));
        else drawWidth = Math.max(1, Math.round(height * imageAspect));
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + (height - drawHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_ID, drawX, drawY, 0f, 0f,
                drawWidth, drawHeight, imageWidth, imageHeight, imageWidth, imageHeight);
        graphics.fill(x, y, x + width, y + 1, 0x995E3CA8);
        graphics.fill(x, y + height - 1, x + width, y + height, 0x995E3CA8);
        graphics.fill(x, y, x + 1, y + height, 0x995E3CA8);
        graphics.fill(x + width - 1, y, x + width, y + height, 0x995E3CA8);
    }

    /** Releases the currently owned texture; safe to call repeatedly. */
    public static void release(Minecraft minecraft) {
        if (texture != null) {
            minecraft.getTextureManager().release(TEXTURE_ID);
            texture = null;
        }
        loadedSequence = Long.MIN_VALUE;
        imageWidth = 0;
        imageHeight = 0;
        invalid = false;
    }

    public static void close(Minecraft minecraft) {
        release(minecraft);
    }
}
