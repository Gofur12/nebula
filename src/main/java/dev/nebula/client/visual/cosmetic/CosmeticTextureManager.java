package dev.nebula.client.visual.cosmetic;

import dev.nebula.client.NebulaClient;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Uploads validated cosmetic PNGs to the client texture manager.
 *
 * <p>Uploads are performed on the client thread and are keyed by the asset's stable
 * relative-path id. The renderer can obtain a texture identifier without decoding
 * image data while rendering entities.</p>
 */
public final class CosmeticTextureManager {
    private static final Map<String, DynamicTexture> TEXTURES = new HashMap<>();
    private static long uploadedGeneration = Long.MIN_VALUE;

    private CosmeticTextureManager() {}

    public static Identifier textureId(CosmeticAssetManager.CosmeticAsset asset) {
        return Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cosmetics/" + asset.id());
    }

    public static boolean isUploaded(CosmeticAssetManager.CosmeticAsset asset) {
        return TEXTURES.containsKey(asset.id());
    }

    /** Synchronizes GPU textures after asset reloads. Call from the client tick. */
    public static void tick() {
        long generation = CosmeticAssetManager.generation();
        if (generation == uploadedGeneration) return;

        Minecraft client = Minecraft.getInstance();
        if (client == null) return;

        Map<String, DynamicTexture> replacements = new HashMap<>();
        try {
            for (CosmeticAssetManager.CosmeticAsset asset : CosmeticAssetManager.assets()) {
                try (ByteArrayInputStream input = new ByteArrayInputStream(asset.texturePng())) {
                    NativeImage image = NativeImage.read(input);
                    try {
                        DynamicTexture dynamic = new DynamicTexture(
                                () -> "Nebula cosmetic: " + asset.name(), image);
                        replacements.put(asset.id(), dynamic);
                    } catch (RuntimeException exception) {
                        image.close();
                        throw exception;
                    }
                } catch (IOException | RuntimeException exception) {
                    NebulaClient.LOGGER.warn("Could not upload cosmetic texture {}", asset.name(), exception);
                }
            }
        } catch (RuntimeException exception) {
            replacements.values().forEach(DynamicTexture::close);
            NebulaClient.LOGGER.error("Cosmetic texture synchronization failed", exception);
            return;
        }

        Map<String, DynamicTexture> previous = new HashMap<>(TEXTURES);
        TEXTURES.clear();

        // Release every previous registration before reusing its identifier. This
        // includes assets whose JSON/PNG changed but whose relative path stayed the
        // same; otherwise repeated hot reloads retain the old GPU texture.
        for (String key : previous.keySet()) {
            Identifier id = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cosmetics/" + key);
            client.getTextureManager().release(id);
        }

        for (Map.Entry<String, DynamicTexture> entry : replacements.entrySet()) {
            Identifier id = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID,
                    "cosmetics/" + entry.getKey());
            client.getTextureManager().register(id, entry.getValue());
            TEXTURES.put(entry.getKey(), entry.getValue());
        }
        uploadedGeneration = generation;
        NebulaClient.LOGGER.info("Uploaded {}/{} cosmetic textures",
                TEXTURES.size(), CosmeticAssetManager.assets().size());
    }
}
