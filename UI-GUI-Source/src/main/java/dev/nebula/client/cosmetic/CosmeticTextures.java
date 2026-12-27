package dev.nebula.client.cosmetic;

import dev.nebula.client.NebulaClient;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Registers the original PNG of each cosmetic with the texture manager (render thread only).
 * The texture is the one stored inside the cosmetic JSON, decoded as is; nothing is repainted.
 */
public final class CosmeticTextures {
    private static final Map<String, Identifier> IDS = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();

    private CosmeticTextures() {}

    /** @return the registered texture id, or null if the PNG could not be loaded. */
    public static Identifier textureId(CosmeticModel model) {
        Identifier id = IDS.get(model.id());
        if (id != null) return id;
        if (FAILED.contains(model.id())) return null;
        String path = "cosmetic/" + model.id().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_")
                + "_" + Integer.toHexString(model.id().hashCode());
        Identifier made = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, path);
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(model.png()));
            try {
                DynamicTexture texture = new DynamicTexture(() -> "Nebula Cosmetic: " + model.name(), image);
                Minecraft.getInstance().getTextureManager().register(made, texture);
            } catch (RuntimeException | Error failure) {
                image.close();
                throw failure;
            }
            IDS.put(model.id(), made);
            return made;
        } catch (IOException | RuntimeException e) {
            FAILED.add(model.id());
            NebulaClient.LOGGER.warn("Could not register cosmetic texture {}: {}", model.id(), e.getMessage());
            return null;
        }
    }

    public static void releaseAll() {
        Minecraft mc = Minecraft.getInstance();
        for (Identifier id : IDS.values()) mc.getTextureManager().release(id);
        IDS.clear();
        FAILED.clear();
    }
}
