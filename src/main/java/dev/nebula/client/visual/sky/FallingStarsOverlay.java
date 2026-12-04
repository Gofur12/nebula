package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Animated comets painted into a transparent texture that is mapped over the sky dome.
 *
 * <p>The texture is the whole visible hemisphere: x wraps around the horizon, y runs from the zenith
 * (top) to the horizon (bottom). Everything here, including {@code DynamicTexture.upload()}, happens
 * on the client tick; the renderer only binds the finished texture.</p>
 */
public final class FallingStarsOverlay {
    private static final int WIDTH = 512;
    private static final int HEIGHT = 128;
    private static final Identifier ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "falling_stars");
    private static final Random RANDOM = new Random();
    private static final List<Comet> COMETS = new ArrayList<>();
    private static NativeImage pixels;
    private static DynamicTexture texture;
    private static int tick;
    private static boolean dirty;

    private FallingStarsOverlay() {}

    /** The finished texture, or null when the overlay is off or not ready. Never creates anything. */
    public static DynamicTexture texture() {
        return texture;
    }

    public static void prepare(Minecraft client) {
        NebulaConfig config = NebulaConfig.get();
        boolean wanted = config.fallingStarsEnabled && config.customSkyEnabled && !config.cyberspaceEnabled
                && client.level != null;
        if (!wanted) {
            if (texture != null) close();
            return;
        }
        ensureTexture();
        if (pixels == null || texture == null) return;
        if (++tick % 2 != 0) return;
        update(config);
        if (dirty) {
            dirty = false;
            texture.upload();
        }
    }

    private static void update(NebulaConfig config) {
        int density = config.fallingStarsDensity;      // 1..5
        int speed = config.fallingStarsSpeed;          // 1..5
        int size = config.fallingStarsSize;            // 1..5
        int lifetime = config.fallingStarsLifetime;    // 1..5

        for (Comet comet : COMETS) clear(comet);

        int spawnOdds = Math.max(6, 78 - density * 14);
        int maxComets = 1 + density * 2;
        if (COMETS.size() < maxComets && RANDOM.nextInt(spawnOdds) == 0) {
            float lateral = (RANDOM.nextFloat() - 0.5F) * 1.2F;
            float length = (float) Math.sqrt(lateral * lateral + 1.0F);
            float pace = 1.2F + speed * 0.7F + RANDOM.nextFloat() * 0.6F;
            COMETS.add(new Comet(RANDOM.nextInt(WIDTH), -4 + RANDOM.nextInt(HEIGHT / 3),
                    lateral / length * pace, pace / length,
                    18 + lifetime * 12 + RANDOM.nextInt(10), 10 + size * 6, 1 + (size - 1) / 2));
        }

        Iterator<Comet> iterator = COMETS.iterator();
        while (iterator.hasNext()) {
            Comet comet = iterator.next();
            comet.age++;
            comet.x += comet.vx;
            comet.y += comet.vy;
            if (comet.age >= comet.life || comet.y - comet.vy * comet.tail > HEIGHT + 8) {
                iterator.remove();
                dirty = true;
                continue;
            }
            draw(comet);
        }
    }

    private static void draw(Comet comet) {
        float fadeIn = Math.min(1.0F, comet.age / 4.0F);
        float fadeOut = Math.min(1.0F, (comet.life - comet.age) / 8.0F);
        float fade = Math.max(0.0F, Math.min(fadeIn, fadeOut));
        float step = (float) Math.sqrt(comet.vx * comet.vx + comet.vy * comet.vy);
        float dirX = comet.vx / step, dirY = comet.vy / step;
        int headX = Math.round(comet.x), headY = Math.round(comet.y);

        int minX = headX, maxX = headX, minY = headY, maxY = headY;
        // Draw tail first (far end to head) so the bright head is written last.
        for (int i = comet.tail; i >= 1; i--) {
            float along = 1.0F - i / (float) comet.tail;           // 0 at the tail tip, ~1 at the head
            int alpha = Math.round(210.0F * fade * along * along);
            if (alpha <= 0) continue;
            int x = Math.round(headX - dirX * i), y = Math.round(headY - dirY * i);
            // Pale cyan near the head fading to violet at the tip.
            int r = Math.round(150 + 90 * along), g = Math.round(110 + 130 * along), b = 255;
            int argb = (alpha << 24) | (b << 16) | (g << 8) | r;
            for (int w = -(comet.width - 1) / 2; w <= comet.width / 2; w++) put(x + w, y, argb);
            minX = Math.min(minX, x - comet.width); maxX = Math.max(maxX, x + comet.width);
            minY = Math.min(minY, y); maxY = Math.max(maxY, y);
        }
        int head = (Math.round(255 * fade) << 24) | 0x00FFFFFF;
        int radius = comet.width;
        for (int ox = -radius; ox <= radius; ox++) {
            for (int oy = -radius; oy <= radius; oy++) {
                if (ox * ox + oy * oy <= radius * radius + 1) put(headX + ox, headY + oy, head);
            }
        }
        comet.box[0] = minX - radius - 1; comet.box[1] = minY - radius - 1;
        comet.box[2] = maxX + radius + 1; comet.box[3] = maxY + radius + 1;
        comet.hasBox = true;
        dirty = true;
    }

    private static void clear(Comet comet) {
        if (!comet.hasBox) return;
        for (int y = comet.box[1]; y <= comet.box[3]; y++) {
            if (y < 0 || y >= HEIGHT) continue;
            for (int x = comet.box[0]; x <= comet.box[2]; x++) {
                pixels.setPixel(Math.floorMod(x, WIDTH), y, 0);
            }
        }
        dirty = true;
    }

    private static void put(int x, int y, int color) {
        if (y < 0 || y >= HEIGHT) return;
        pixels.setPixel(Math.floorMod(x, WIDTH), y, color);
    }

    private static void ensureTexture() {
        if (texture != null) return;
        NativeImage image = null;
        try {
            image = new NativeImage(WIDTH, HEIGHT, true);
            DynamicTexture created = new DynamicTexture(() -> "Nebula falling stars", image);
            pixels = image;
            image = null;
            texture = created;
            Minecraft.getInstance().getTextureManager().register(ID, texture);
            texture.upload();
        } catch (RuntimeException exception) {
            NebulaClient.LOGGER.warn("Could not initialise falling star overlay", exception);
            if (image != null) image.close();
            pixels = null;
            texture = null;
        }
    }

    public static void close() {
        COMETS.clear();
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(ID);
            texture = null;
        } else if (pixels != null) {
            pixels.close();
        }
        pixels = null;
        tick = 0;
        dirty = false;
    }

    private static final class Comet {
        float x, y;
        final float vx, vy;
        final int life, tail, width;
        int age;
        final int[] box = new int[4];
        boolean hasBox;

        Comet(float x, float y, float vx, float vy, int life, int tail, int width) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.life = life; this.tail = tail; this.width = width;
        }
    }
}
