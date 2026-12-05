package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

/**
 * Render-thread-owned GPU cache for the user supplied Custom Sky image.
 *
 * Call {@link #getOrLoad(Minecraft)} only from the render thread. The cache owns
 * the registered DynamicTexture and releases it when the source file changes,
 * disappears, or the client shuts down.
 */
public final class CustomSkyTextureCache {
    private static final Identifier TEXTURE_ID =
            Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "custom_sky/user_texture");

    private static DynamicTexture texture;
    private static Path loadedPath;
    private static FileTime loadedModified;
    private static long loadedSize = -1L;
    private static boolean warnedForCurrentFile;

    private CustomSkyTextureCache() {}

    /**
     * Returns the cached GPU texture, loading it lazily when the selected PNG changes.
     * Returns null when Custom Sky is disabled or the file is missing/invalid.
     */
    public static DynamicTexture getOrLoad(Minecraft minecraft) {
        if (!NebulaConfigAccess.enabled()) {
            release(minecraft);
            return null;
        }

        Path selected = CustomSkyAssets.selectedTexture();
        if (!CustomSkyAssets.isValidPng(selected)) {
            release(minecraft);
            return null;
        }

        try {
            FileTime modified = Files.getLastModifiedTime(selected);
            long size = Files.size(selected);
            if (texture != null && selected.equals(loadedPath)
                    && modified.equals(loadedModified) && size == loadedSize) {
                return texture;
            }

            release(minecraft);
            try (InputStream input = Files.newInputStream(selected)) {
                NativeImage image = NativeImage.read(input);
                try {
                    texture = new DynamicTexture(
                            () -> "Nebula Custom Sky: " + selected.getFileName(), image);
                    minecraft.getTextureManager().register(TEXTURE_ID, texture);
                } catch (RuntimeException | Error failure) {
                    image.close();
                    throw failure;
                }
            }

            loadedPath = selected;
            loadedModified = modified;
            loadedSize = size;
            warnedForCurrentFile = false;
            return texture;
        } catch (IOException | RuntimeException exception) {
            release(minecraft);
            if (!warnedForCurrentFile) {
                NebulaClient.LOGGER.warn("Could not load Custom Sky texture: {}", selected, exception);
                warnedForCurrentFile = true;
            }
            return null;
        }
    }

    /** Releases the owned GPU texture. Safe to call repeatedly. */
    public static void release(Minecraft minecraft) {
        if (texture != null) {
            minecraft.getTextureManager().release(TEXTURE_ID);
            texture = null;
        }
        loadedPath = null;
        loadedModified = null;
        loadedSize = -1L;
    }

    /** Called during client shutdown to release any cached GPU resources. */
    public static void close(Minecraft minecraft) {
        release(minecraft);
        warnedForCurrentFile = false;
    }

    /** Small indirection keeps configuration access in the config package boundary. */
    private static final class NebulaConfigAccess {
        private static boolean enabled() {
            return dev.nebula.client.config.NebulaConfig.get().customSkyEnabled;
        }
    }
}
