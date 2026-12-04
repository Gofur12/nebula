package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Procedural textures and geometry for the optional neon digital-dimension sky. */
public final class CyberspaceRenderer {
    private static final int SW = 512, SH = 256, SIZE = 256;
    private static final float RADIUS = 96.0F;
    private static final Identifier SKY_ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cyberspace_sky");
    private static final Identifier FLOOR_ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cyberspace_floor");
    private static DynamicTexture sky, floor;
    private static NativeImage floorPixels;
    private static int scanRow = -1;
    private static int scanTick;
    private static boolean floorUploadPending;
    private static GpuBuffer floorBuffer;
    private static int floorVertices;
    private static int cachedFloorTop = -1, cachedFloorBottom = -1;

    private CyberspaceRenderer() {}
    public static DynamicTexture skyTexture() { ensureTextures(); return sky; }
    public static DynamicTexture floorTexture() { ensureTextures(); return floor; }
    public static GpuBuffer floorBuffer() { ensureFloor(); return floorBuffer; }
    public static int floorVertexCount() { ensureFloor(); return floorVertices; }

    private static void ensureTextures() {
        if (sky != null && floor != null) return;
        NativeImage skyImage = null, floorImage = null;
        try {
            skyImage = new NativeImage(SW, SH, true);
            floorImage = new NativeImage(SIZE, SIZE, true);
            buildSky(skyImage);
            buildFloor(floorImage);
            floorPixels = floorImage;
            sky = new DynamicTexture(() -> "Nebula Cyberspace sky", skyImage);
            floor = new DynamicTexture(() -> "Nebula Cyberspace floor", floorImage);
            Minecraft.getInstance().getTextureManager().register(SKY_ID, sky);
            Minecraft.getInstance().getTextureManager().register(FLOOR_ID, floor);
        } catch (RuntimeException ex) {
            if (skyImage != null && sky == null) skyImage.close();
            if (floorImage != null && floor == null) floorImage.close();
            sky = null; floor = null;
            NebulaClient.LOGGER.warn("Could not initialise Cyberspace textures", ex);
        }
    }

    /** Moves a thin neon scanline over the digital floor without rebuilding its mesh. */
    public static void tick() {
        if (floor == null || floorPixels == null || ++scanTick % 3 != 0) return;
        if (scanRow >= 0) {
            for (int x = 0; x < SIZE; x++) {
                int shade = 5 + (int)(4.0 * (1.0 - Math.abs(x - SIZE / 2) / (SIZE / 2.0)));
                floorPixels.setPixel(x, scanRow, color(shade + 3, shade, shade + 13));
            }
        }
        scanRow = (scanRow + 1) % SIZE;
        for (int x = 0; x < SIZE; x++) {
            float center = 1.0F - Math.abs(x - SIZE / 2) / (SIZE / 2.0F);
            int glow = 70 + Math.round(center * 100);
            floorPixels.setPixel(x, scanRow, color(65 + glow / 3, 85 + glow / 2, 155 + glow / 2));
        }
        // Deliberately no GPU work here: tick() is called from the client tick, and
        // the upload is performed by uploadPending() before the frame starts.
        floorUploadPending = true;
    }

    /**
     * Uploads CPU-side animation changes outside an active render pass.
     * Must be called from the client tick, never from inside sky rendering.
     */
    public static void uploadPending() {
        if (!floorUploadPending || floor == null || floorPixels == null) return;
        floorUploadPending = false;
        try {
            floor.upload();
        } catch (RuntimeException ex) {
            floorUploadPending = true;
            NebulaClient.LOGGER.warn("Could not upload Cyberspace floor animation", ex);
        }
    }

    private static void buildSky(NativeImage image) {
        for (int y = 0; y < SH; y++) {
            int glow = Math.max(0, 32 - Math.abs(y - SH / 2) / 2);
            for (int x = 0; x < SW; x++) image.setPixel(x, y, color(8 + glow / 3, 5, 23 + glow));
        }
        for (int y = 0; y < SH; y++) if (y % 32 == 0 || Math.abs(y - SH / 2) <= 1)
            for (int x = 0; x < SW; x++) image.setPixel(x, y,
                    color(78, 48, Math.abs(y - SH / 2) <= 1 ? 210 : 112));
        for (int x = 0; x < SW; x++) if (x % 48 == 0)
            for (int y = 0; y < SH; y++) image.setPixel(x, y, color(58, 42, 112));
        for (int y = SH / 2 - 5; y <= SH / 2 + 5; y++) {
            int glow = 90 - Math.abs(y - SH / 2) * 13;
            for (int x = 0; x < SW; x++) image.setPixel(x, y, color(55 + glow, 40 + glow / 2, 135 + glow));
        }
    }

    private static void buildFloor(NativeImage image) {
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
            int shade = 5 + (int)(4.0 * (1.0 - Math.abs(x - SIZE / 2) / (SIZE / 2.0)));
            image.setPixel(x, y, color(shade + 3, shade, shade + 13));
        }
        for (int p = 0; p < SIZE; p++) {
            if (p % 32 <= 1) {
                for (int q = 0; q < SIZE; q++) {
                    int c = color(125, 80, 190);
                    set(image, p, q, c); set(image, q, p, c);
                    if (p % 32 == 0) {
                        set(image, p - 1, q, color(32, 22, 58));
                        set(image, q, p - 1, color(32, 22, 58));
                    }
                }
            }
        }
        int[][] traces = {
            {16,48,16,80},{16,80,56,80},{56,80,56,112},{96,16,96,48},
            {96,48,128,48},{128,48,128,80},{176,96,208,96},{208,96,208,144},
            {144,144,208,144},{32,176,64,176},{64,144,64,176},{64,144,96,144},
            {160,192,192,192},{160,160,160,192},{128,160,160,160}
        };
        for (int[] t : traces) {
            drawLine(image, t[0], t[1], t[2], t[3], color(190, 125, 245));
            drawNode(image, t[0], t[1]); drawNode(image, t[2], t[3]);
        }
        for (int y = 24; y < SIZE; y += 64) for (int x = 24; x < SIZE; x += 64) drawNode(image, x, y);
    }

    private static void drawLine(NativeImage im, int x0, int y0, int x1, int y1, int c) {
        int dx = Integer.compare(x1, x0), dy = Integer.compare(y1, y0), x = x0, y = y0;
        while (true) {
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++)
                set(im, x + a, y + b, a == 0 && b == 0 ? c : color(50, 32, 82));
            if (x == x1 && y == y1) break;
            if (x != x1) x += dx;
            if (y != y1) y += dy;
        }
    }
    private static void drawNode(NativeImage im, int x, int y) {
        for (int oy = -3; oy <= 3; oy++) for (int ox = -3; ox <= 3; ox++)
            if (ox * ox + oy * oy <= 9) set(im, x + ox, y + oy,
                    ox == 0 && oy == 0 ? color(235, 185, 255) : color(105, 62, 165));
    }
    private static void set(NativeImage im, int x, int y, int c) {
        if (x >= 0 && x < SIZE && y >= 0 && y < SIZE) im.setPixel(x, y, c);
    }
    private static int color(int r, int g, int b) {
        return 0xFF000000 | (b & 255) << 16 | (g & 255) << 8 | (r & 255);
    }

    private static void ensureFloor() {
        int top = dev.nebula.client.config.NebulaConfig.get().cyberspaceGradientTop;
        int bottom = dev.nebula.client.config.NebulaConfig.get().cyberspaceGradientBottom;
        if (floorBuffer != null && !floorBuffer.isClosed() && top == cachedFloorTop && bottom == cachedFloorBottom) return;
        if (floorBuffer != null) floorBuffer.close();
        floorBuffer = null;
        floorVertices = 0;
        cachedFloorTop = top;
        cachedFloorBottom = bottom;
        int bytes = 4 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize();
        try (ByteBufferBuilder allocator = ByteBufferBuilder.exactlySized(bytes)) {
            BufferBuilder builder = new BufferBuilder(allocator, VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX_COLOR);
            float r = RADIUS, y = -1.65F;
            int topColor = 0xFF000000 | top;
            int bottomColor = 0xFF000000 | bottom;
            builder.addVertex(-r,y,-r).setUv(0,0).setColor(bottomColor);
            builder.addVertex(-r,y,r).setUv(0,12).setColor(topColor);
            builder.addVertex(r,y,r).setUv(12,12).setColor(topColor);
            builder.addVertex(r,y,-r).setUv(12,0).setColor(bottomColor);
            try (MeshData mesh = builder.buildOrThrow()) {
                floorVertices = mesh.drawState().vertexCount();
                floorBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Cyberspace floor", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    public static void close() {
        if (floorBuffer != null) { floorBuffer.close(); floorBuffer = null; floorVertices = 0; }
        cachedFloorTop = cachedFloorBottom = -1;
        // TextureManager.release() closes the DynamicTexture, which owns the
        // NativeImage. floorPixels aliases that image, so it must not be closed
        // again here; just drop the reference.
        if (sky != null) { Minecraft.getInstance().getTextureManager().release(SKY_ID); sky = null; }
        if (floor != null) { Minecraft.getInstance().getTextureManager().release(FLOOR_ID); floor = null; }
        floorPixels = null;
        scanRow = -1;
        scanTick = 0;
        floorUploadPending = false;
    }
}
