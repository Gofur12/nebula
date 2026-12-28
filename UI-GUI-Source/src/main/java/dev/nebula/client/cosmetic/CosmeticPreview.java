package dev.nebula.client.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Live 3D preview inside the Nebula UI. {@link CosmeticRaster} renders the cosmetic (original
 * geometry and texture) on a reference figure into a CPU buffer, which is uploaded to one dynamic
 * texture and blitted by the normal GUI pipeline. It re-renders only when something changed.
 */
public final class CosmeticPreview {
    private static final CosmeticRaster RASTER = new CosmeticRaster();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cosmetic/preview");

    private static NativeImage image;
    private static DynamicTexture texture;
    private static boolean argbOrder = true;
    private static boolean failed;
    private static int lastKey;
    private static boolean haveKey;

    private CosmeticPreview() {}

    public static CosmeticRaster raster() { return RASTER; }

    /** Default camera for a category: head items zoom in on the head, shoulder pets on the shoulder. */
    public static void resetView(CosmeticCategory cat) {
        boolean head = cat.anchor == CosmeticCategory.Anchor.HEAD;
        RASTER.yaw = -30f;
        RASTER.pitch = 12f;
        RASTER.zoom = head ? 1.6f : 1.3f;
        RASTER.targetX = head ? 0f : -3f;
        RASTER.targetY = head ? -8f : -3f;
        RASTER.targetZ = 0f;
        haveKey = false;
    }

    private static boolean ensureTexture() {
        if (texture != null) return true;
        if (failed) return false;
        try {
            image = NativeImage.read(new ByteArrayInputStream(
                    PngCodec.encodeRgba(CosmeticRaster.W, CosmeticRaster.H, new int[CosmeticRaster.W * CosmeticRaster.H])));
            // NativeImage's channel order differs between versions: probe it instead of assuming.
            NativeImage probe = NativeImage.read(new ByteArrayInputStream(PngCodec.encodeRgba(1, 1, new int[] {0xFFFF0000})));
            argbOrder = probe.getPixel(0, 0) == 0xFFFF0000;
            probe.close();
            texture = new DynamicTexture(() -> "Nebula Cosmetic Preview", image);
            Minecraft.getInstance().getTextureManager().register(ID, texture);
            return true;
        } catch (IOException | RuntimeException e) {
            failed = true;
            NebulaClient.LOGGER.warn("Cosmetic preview unavailable: {}", e.getMessage());
            return false;
        }
    }

    /** Re-renders the preview when the model, transform or camera changed. */
    public static void update(CosmeticModel model, CosmeticTransform t) {
        if (model == null || !ensureTexture()) return;
        int key = Objects.hash(model.id(), t.x, t.y, t.z, t.scale, t.rotX, t.rotY, t.rotZ,
                RASTER.yaw, RASTER.pitch, RASTER.zoom, RASTER.targetX, RASTER.targetY);
        if (haveKey && key == lastKey) return;
        haveKey = true;
        lastKey = key;
        RASTER.begin();
        RASTER.addMannequin();
        RASTER.addCosmetic(model, t);
        int w = CosmeticRaster.W, h = CosmeticRaster.H;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = RASTER.color[y * w + x];
                if (!argbOrder) c = (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16);
                image.setPixel(x, y, c);
            }
        }
        texture.upload();
    }

    /** Draws the preview aspect-fitted in the box and returns {x, y, w, h} actually used. */
    public static int[] draw(GuiGraphics g, int x, int y, int w, int h) {
        if (texture == null) return new int[] {x, y, w, h};
        float aspect = CosmeticRaster.W / (float) CosmeticRaster.H;
        int dw = w, dh = Math.round(w / aspect);
        if (dh > h) {
            dh = h;
            dw = Math.round(h * aspect);
        }
        int dx = x + (w - dw) / 2, dy = y + (h - dh) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, ID, dx, dy, 0f, 0f, dw, dh,
                CosmeticRaster.W, CosmeticRaster.H, CosmeticRaster.W, CosmeticRaster.H);
        return new int[] {dx, dy, dw, dh};
    }

    public static boolean available() { return !failed; }

    public static void close() {
        if (texture != null) Minecraft.getInstance().getTextureManager().release(ID);
        texture = null;
        image = null;
        haveKey = false;
    }
}
