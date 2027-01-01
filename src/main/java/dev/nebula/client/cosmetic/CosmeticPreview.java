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
import java.util.HashMap;
import java.util.Map;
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
        boolean cape = cat.slot().equals("cape");
        RASTER.yaw = cape ? 180f : -30f;
        RASTER.pitch = cape ? 8f : 12f;
        RASTER.zoom = cape ? 1.25f : head ? 1.6f : 1.3f;
        RASTER.targetX = cape ? 0f : head ? 0f : -3f;
        RASTER.targetY = cape ? 8f : head ? -8f : -3f;
        RASTER.targetZ = cape ? 2f : 0f;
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
                RASTER.yaw, RASTER.pitch, RASTER.zoom, RASTER.targetX, RASTER.targetY, RASTER.targetZ,
                System.currentTimeMillis() / 40L);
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

    private static final int THUMB = 64;
    private static final CosmeticRaster THUMB_RASTER = new CosmeticRaster();
    private static final Map<String, Identifier> THUMBS = new HashMap<>();
    private static long lastThumbAt;

    /** Small still picture of a model for the menu grid; at most one new one every 30 ms. */
    public static Identifier thumbnail(CosmeticModel model) {
        Identifier made = THUMBS.get(model.id());
        if (made != null) return made;
        long now = System.currentTimeMillis();
        if (now - lastThumbAt < 30 || !ensureTexture()) return null;
        lastThumbAt = now;
        CosmeticGeometry g = model.geometry();
        CosmeticCategory cat = model.category();
        CosmeticRaster r = THUMB_RASTER;
        boolean cape = cat.slot().equals("cape");
        r.yaw = cape ? 180f : -25f;
        r.pitch = 8f;
        r.targetX = (g.min[0] + g.max[0]) / 2f - cat.modelX + cat.playerX;
        r.targetY = (g.min[1] + g.max[1]) / 2f - cat.modelY + cat.playerY;
        r.targetZ = (g.min[2] + g.max[2]) / 2f - cat.modelZ + cat.playerZ;
        float size = Math.max(4f, Math.max(g.max[1] - g.min[1], g.max[0] - g.min[0]));
        r.zoom = 40f * 0.85f / size;
        r.begin();
        r.addCosmetic(model, new CosmeticTransform(1f));
        try {
            NativeImage out = NativeImage.read(new ByteArrayInputStream(
                    PngCodec.encodeRgba(THUMB, THUMB, new int[THUMB * THUMB])));
            int left = (CosmeticRaster.W - CosmeticRaster.H) / 2;
            for (int y = 0; y < THUMB; y++) {
                for (int x = 0; x < THUMB; x++) {
                    int c = r.color[(y * CosmeticRaster.H / THUMB) * CosmeticRaster.W + left + x * CosmeticRaster.H / THUMB];
                    if (!argbOrder) c = (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16);
                    out.setPixel(x, y, c);
                }
            }
            made = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cosmetic/thumb_" + THUMBS.size());
            Minecraft.getInstance().getTextureManager().register(made, new DynamicTexture(() -> "Nebula thumbnail", out));
            THUMBS.put(model.id(), made);
            return made;
        } catch (IOException | RuntimeException e) {
            NebulaClient.LOGGER.warn("Cosmetic thumbnail failed: {}", e.getMessage());
            return null;
        }
    }

    public static void close() {
        for (Identifier id : THUMBS.values()) Minecraft.getInstance().getTextureManager().release(id);
        THUMBS.clear();
        if (texture != null) Minecraft.getInstance().getTextureManager().release(ID);
        texture = null;
        image = null;
        haveKey = false;
        failed = false;
        lastThumbAt = 0L;
    }
}
