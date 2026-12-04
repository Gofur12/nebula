package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Procedural digital dimension: a neon horizon sky and a circuit-board floor.
 *
 * <p>All textures and buffers are created, animated and uploaded from {@link #prepare}, which
 * runs on the client tick outside any render pass. The sky renderer only reads the finished
 * objects through the accessors below.</p>
 *
 * <p>The floor is built from one quad per world tile so every UV stays inside 0..1. That makes
 * the result independent of the texture sampler's wrap mode, keeps the grid anchored to world
 * coordinates (it slides as the player moves) and renders perspective-correct on the GPU.</p>
 */
public final class CyberspaceRenderer {
    private static final int SW = 512, SH = 256, SIZE = 256;
    /** Half extent of the floor. The corner distance (~96) stays inside the 100 block dome. */
    private static final float FLOOR_HALF = 68.0F;
    private static final float TILE_BLOCKS = 16.0F;
    private static final float FLOOR_Y = -1.65F;
    private static final double DRIFT_PER_TICK = 0.04D;

    private static final Identifier SKY_ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cyberspace_sky");
    private static final Identifier FLOOR_ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "cyberspace_floor");

    private static DynamicTexture sky, floor;
    private static NativeImage floorPixels;
    private static int scanRow = -1;
    private static int scanTick;
    private static boolean floorUploadPending;
    private static SkyMesh.Built floorMesh;
    private static double builtX = Double.NaN, builtZ = Double.NaN;
    private static int builtTint = -1;
    private static long driftTicks;
    private static boolean failed;

    private CyberspaceRenderer() {}

    // ---------------------------------------------------------------- render-side accessors (read only)

    public static DynamicTexture skyTexture() { return sky; }
    public static DynamicTexture floorTexture() { return floor; }
    public static GpuBuffer floorBuffer() { return floorMesh == null ? null : floorMesh.buffer(); }
    public static int floorVertexCount() { return floorMesh == null ? 0 : floorMesh.vertexCount(); }

    /** Slow brightness pulse for the neon horizon. */
    public static float horizonPulse() {
        double seconds = System.nanoTime() / 1.0e9D;
        return 0.90F + 0.10F * (float) Math.sin(seconds * 1.7D);
    }

    // ---------------------------------------------------------------- client tick

    public static void prepare(Minecraft client) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.cyberspaceEnabled || client.level == null) {
            if (sky != null || floor != null || floorMesh != null) close();
            failed = false;
            return;
        }
        if (failed) return;
        ensureTextures();
        if (sky == null || floor == null) return;
        driftTicks++;
        animateScanline();
        uploadPending();
        updateFloor(client, config);
    }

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
            skyImage = null;
            floor = new DynamicTexture(() -> "Nebula Cyberspace floor", floorImage);
            floorImage = null;
            Minecraft.getInstance().getTextureManager().register(SKY_ID, sky);
            Minecraft.getInstance().getTextureManager().register(FLOOR_ID, floor);
        } catch (RuntimeException exception) {
            if (skyImage != null) skyImage.close();
            if (floorImage != null) floorImage.close();
            close();
            failed = true;
            NebulaClient.LOGGER.warn("Could not initialise Cyberspace textures", exception);
        }
    }

    /** Moves a thin neon scanline over the floor texture without rebuilding the mesh. */
    private static void animateScanline() {
        if (floorPixels == null || ++scanTick % 3 != 0) return;
        if (scanRow >= 0) {
            for (int x = 0; x < SIZE; x++) {
                int shade = 5 + (int) (4.0 * (1.0 - Math.abs(x - SIZE / 2) / (SIZE / 2.0)));
                floorPixels.setPixel(x, scanRow, color(shade + 3, shade, shade + 13));
            }
        }
        scanRow = (scanRow + 1) % SIZE;
        for (int x = 0; x < SIZE; x++) {
            float center = 1.0F - Math.abs(x - SIZE / 2) / (SIZE / 2.0F);
            int glow = 70 + Math.round(center * 100);
            floorPixels.setPixel(x, scanRow, color(65 + glow / 3, 85 + glow / 2, 155 + glow / 2));
        }
        floorUploadPending = true;
    }

    private static void uploadPending() {
        if (!floorUploadPending || floor == null) return;
        floorUploadPending = false;
        try {
            floor.upload();
        } catch (RuntimeException exception) {
            floorUploadPending = true;
            NebulaClient.LOGGER.warn("Could not upload Cyberspace floor animation", exception);
        }
    }

    private static void updateFloor(Minecraft client, NebulaConfig config) {
        if (client.player == null) return;
        double x = client.player.getX();
        double z = client.player.getZ() + driftTicks * DRIFT_PER_TICK;
        int tint = config.cyberspaceGradientBottom & 0xFFFFFF;
        boolean stale = floorMesh == null || floorMesh.buffer() == null || floorMesh.buffer().isClosed()
                || tint != builtTint || Double.isNaN(builtX)
                || Math.abs(x - builtX) > 0.03D || Math.abs(z - builtZ) > 0.03D;
        if (!stale) return;
        if (floorMesh != null && floorMesh.buffer() != null) floorMesh.buffer().close();
        floorMesh = null;
        try {
            floorMesh = SkyMesh.upload("Nebula Cyberspace floor", floorQuads(x, z, tint), true);
            builtX = x;
            builtZ = z;
            builtTint = tint;
        } catch (RuntimeException exception) {
            failed = true;
            NebulaClient.LOGGER.warn("Could not build the Cyberspace floor mesh", exception);
        }
    }

    // ---------------------------------------------------------------- floor mesh

    private static SkyMesh.Quads floorQuads(double playerX, double playerZ, int tint) {
        float[] xs = boundaries(playerX);
        float[] zs = boundaries(playerZ);
        SkyMesh.Quads quads = new SkyMesh.Quads();
        for (int i = 0; i + 1 < xs.length; i++) {
            float ua = cellU(xs[i], playerX), ub = cellU(xs[i + 1], playerX);
            float ubEnd = ub <= ua ? 1.0F : ub;
            for (int j = 0; j + 1 < zs.length; j++) {
                float va = cellU(zs[j], playerZ), vb = cellU(zs[j + 1], playerZ);
                float vbEnd = vb <= va ? 1.0F : vb;
                quads.add(vertex(xs[i], zs[j + 1], ua, vbEnd, tint), vertex(xs[i + 1], zs[j + 1], ubEnd, vbEnd, tint),
                        vertex(xs[i + 1], zs[j], ubEnd, va, tint), vertex(xs[i], zs[j], ua, va, tint));
            }
        }
        return quads;
    }

    /** Tile boundaries (camera-relative) that fall on world multiples of the tile size. */
    private static float[] boundaries(double player) {
        List<Float> list = new ArrayList<>();
        list.add(-FLOOR_HALF);
        long k = (long) Math.floor((player - FLOOR_HALF) / TILE_BLOCKS) + 1;
        for (; k * (double) TILE_BLOCKS - player < FLOOR_HALF; k++) {
            float relative = (float) (k * (double) TILE_BLOCKS - player);
            if (relative > -FLOOR_HALF + 0.001F) list.add(relative);
        }
        list.add(FLOOR_HALF);
        float[] result = new float[list.size()];
        for (int i = 0; i < result.length; i++) result[i] = list.get(i);
        return result;
    }

    /** Texture coordinate (0..1) of a camera-relative position inside its world tile. */
    private static float cellU(float relative, double player) {
        double world = (relative + player) / TILE_BLOCKS;
        return (float) (world - Math.floor(world + 1.0e-6D));
    }

    private static SkyMesh.Vertex vertex(float x, float z, float u, float v, int tint) {
        float distance = (float) Math.sqrt(x * x + z * z) / FLOOR_HALF;
        float t = Math.max(0.0F, Math.min(1.0F, (distance - 0.30F) / 0.90F));
        float fade = 1.0F - t * t * (3.0F - 2.0F * t);
        float level = 0.10F + 0.90F * fade;
        int r = Math.round(((tint >> 16) & 255) * level);
        int g = Math.round(((tint >> 8) & 255) * level);
        int b = Math.round((tint & 255) * level);
        return new SkyMesh.Vertex(x, FLOOR_Y, z, u, v, 0xFF000000 | (r << 16) | (g << 8) | b);
    }

    // ---------------------------------------------------------------- procedural textures

    /**
     * Visible hemisphere is the top half (rows 0..127, zenith to horizon); a few rows below the
     * horizon are used by the dome's below-horizon strip.
     */
    private static void buildSky(NativeImage image) {
        Random random = new Random(0xC7BE5);
        int horizon = SH / 2;
        for (int y = 0; y < SH; y++) {
            for (int x = 0; x < SW; x++) {
                int r, g, b;
                if (y <= horizon) {
                    float t = y / (float) horizon;            // 0 zenith .. 1 horizon
                    float eased = t * t;
                    r = Math.round(4 + 46 * eased);
                    g = Math.round(3 + 22 * eased);
                    b = Math.round(16 + 88 * eased);
                } else {
                    r = 6; g = 4; b = 20;
                }
                image.setPixel(x, y, color(r, g, b));
            }
        }
        for (int i = 0; i < 420; i++) {
            int x = random.nextInt(SW);
            int y = random.nextInt(horizon - 6);
            int bright = 90 + random.nextInt(150);
            image.setPixel(x, y, color(bright, bright, Math.min(255, bright + 30)));
        }
        // Faint vertical data streams.
        for (int x = 0; x < SW; x += 64) {
            for (int y = 0; y < horizon; y++) {
                if (((y + x) & 7) < 3) image.setPixel(x, y, color(30, 22, 78));
            }
        }
        // Neon horizon: bright core with a soft glow on both sides.
        for (int dy = -9; dy <= 9; dy++) {
            int y = horizon + dy;
            if (y < 0 || y >= SH) continue;
            float falloff = 1.0F - Math.abs(dy) / 9.0F;
            int glow = Math.round(falloff * falloff * 150);
            int core = Math.abs(dy) <= 1 ? 105 : 0;
            for (int x = 0; x < SW; x++) {
                image.setPixel(x, y, color(Math.min(255, 40 + glow + core), Math.min(255, 24 + glow / 2 + core),
                        Math.min(255, 90 + glow + core)));
            }
        }
    }

    private static void buildFloor(NativeImage image) {
        Random random = new Random(0x51C1);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int shade = 5 + (int) (4.0 * (1.0 - Math.abs(x - SIZE / 2) / (SIZE / 2.0)));
                image.setPixel(x, y, color(shade + 3, shade, shade + 13));
            }
        }
        // Tile border plus an inner grid; adjacent world tiles meet on these lines.
        for (int p = 0; p < SIZE; p++) {
            for (int q = 0; q < SIZE; q++) {
                boolean border = p < 2 || q < 2;
                boolean inner = p % 64 == 0 || q % 64 == 0;
                if (border) { set(image, p, q, color(150, 100, 215)); }
                else if (inner) { set(image, p, q, color(78, 52, 132)); }
            }
        }
        // Circuit traces: horizontal, vertical and 45 degree runs ending in ring nodes.
        int[][] directions = {{1, 0}, {0, 1}, {1, 1}, {1, -1}, {-1, 0}, {0, -1}, {-1, -1}, {-1, 1}};
        for (int trace = 0; trace < 16; trace++) {
            int x = 16 + random.nextInt(SIZE - 32);
            int y = 16 + random.nextInt(SIZE - 32);
            int direction = random.nextInt(directions.length);
            int segments = 2 + random.nextInt(3);
            drawNode(image, x, y, false);
            for (int s = 0; s < segments; s++) {
                int length = 14 + random.nextInt(34);
                int nx = x + directions[direction][0] * length;
                int ny = y + directions[direction][1] * length;
                if (nx < 8 || nx > SIZE - 8 || ny < 8 || ny > SIZE - 8) break;
                drawLine(image, x, y, nx, ny);
                x = nx;
                y = ny;
                direction = (direction + (random.nextBoolean() ? 1 : directions.length - 1)) % directions.length;
            }
            drawNode(image, x, y, true);
        }
    }

    private static void drawLine(NativeImage im, int x0, int y0, int x1, int y1) {
        int dx = Integer.compare(x1, x0), dy = Integer.compare(y1, y0), x = x0, y = y0;
        int guard = 0;
        while (guard++ < 600) {
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++)
                set(im, x + a, y + b, a == 0 && b == 0 ? color(196, 130, 248) : color(48, 30, 80));
            if (x == x1 && y == y1) break;
            if (x != x1) x += dx;
            if (y != y1) y += dy;
        }
    }

    private static void drawNode(NativeImage im, int x, int y, boolean ring) {
        for (int oy = -4; oy <= 4; oy++) for (int ox = -4; ox <= 4; ox++) {
            int d = ox * ox + oy * oy;
            if (ring) {
                if (d >= 9 && d <= 16) set(im, x + ox, y + oy, color(215, 160, 255));
                else if (d < 9) set(im, x + ox, y + oy, color(12, 8, 28));
            } else if (d <= 6) {
                set(im, x + ox, y + oy, ox == 0 && oy == 0 ? color(235, 185, 255) : color(110, 66, 170));
            }
        }
    }

    private static void set(NativeImage im, int x, int y, int c) {
        if (x >= 0 && x < SIZE && y >= 0 && y < SIZE) im.setPixel(x, y, c);
    }

    /** NativeImage pixels are ABGR. */
    private static int color(int r, int g, int b) {
        return 0xFF000000 | (b & 255) << 16 | (g & 255) << 8 | (r & 255);
    }

    // ---------------------------------------------------------------- cleanup

    public static void close() {
        if (floorMesh != null && floorMesh.buffer() != null) floorMesh.buffer().close();
        floorMesh = null;
        builtX = builtZ = Double.NaN;
        builtTint = -1;
        Minecraft client = Minecraft.getInstance();
        if (sky != null) { client.getTextureManager().release(SKY_ID); sky = null; }
        if (floor != null) { client.getTextureManager().release(FLOOR_ID); floor = null; }
        floorPixels = null;
        scanRow = -1;
        scanTick = 0;
        floorUploadPending = false;
    }
}
