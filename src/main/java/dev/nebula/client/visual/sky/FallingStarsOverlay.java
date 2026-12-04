package dev.nebula.client.visual.sky;

import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.NativeImage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Small animated transparent comet layer mapped onto the Custom Sky dome. */
public final class FallingStarsOverlay {
    private static final int WIDTH = 512;
    private static final int HEIGHT = 256;
    private static final Identifier ID = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "falling_stars");
    private static final Random RANDOM = new Random();
    private static final List<Comet> COMETS = new ArrayList<>();
    private static NativeImage pixels;
    private static DynamicTexture texture;
    private static int tick;

    private FallingStarsOverlay() {}

    /**
     * Never initialises GPU state: texture creation/registration happens on the
     * client tick via tick(), so a render call cannot allocate a NativeImage or
     * register a DynamicTexture while a render pass is active.
     */
    public static DynamicTexture texture() {
        return texture;
    }

    public static void tick() {
        ensureTexture();
        if (pixels == null || texture == null) return;
        if (++tick % 2 != 0) return;
        if (RANDOM.nextInt(90) == 0 && COMETS.size() < 3) {
            COMETS.add(new Comet(RANDOM.nextInt(WIDTH), -8, 0.75F + RANDOM.nextFloat() * 0.65F,
                    34 + RANDOM.nextInt(22)));
        }

        for (Comet comet : COMETS) clearPrevious(comet);
        Iterator<Comet> iterator = COMETS.iterator();
        while (iterator.hasNext()) {
            Comet comet = iterator.next();
            comet.age++;
            if (comet.age >= comet.life || comet.y > HEIGHT + 24) {
                iterator.remove();
                continue;
            }
            comet.x += comet.speed * 0.72F;
            comet.y += comet.speed;
            comet.previousX = Math.round(comet.x);
            comet.previousY = Math.round(comet.y);
            float fadeIn = Math.min(1.0F, comet.age / 5.0F);
            float fadeOut = Math.min(1.0F, (comet.life - comet.age) / 10.0F);
            float fade = Math.max(0.0F, Math.min(fadeIn, fadeOut));
            int headX = Math.round(comet.x), headY = Math.round(comet.y);
            for (int i = 0; i < 24; i++) {
                float tailFade = fade * (1.0F - i / 25.0F);
                int alpha = Math.max(0, Math.min(255, Math.round(220 * tailFade)));
                int x = headX - Math.round(i * 0.72F);
                int y = headY - i;
                int color = (alpha << 24) | (255 << 16) | (220 << 8) | 255; // ABGR pale cyan
                put(x, y, color);
                if (i < 8) {
                    put(x + 1, y, color);
                    put(x, y + 1, color);
                }
            }
            int head = (Math.round(255 * fade) << 24) | 0x00FFFFFF;
            for (int ox = -1; ox <= 1; ox++) for (int oy = -1; oy <= 1; oy++) put(headX + ox, headY + oy, head);
        }
        texture.upload();
    }

    private static void clearPrevious(Comet comet) {
        if (comet.previousX < 0) return;
        int left = Math.max(0, comet.previousX - 27);
        int right = Math.min(WIDTH - 1, comet.previousX + 2);
        int top = Math.max(0, comet.previousY - 27);
        int bottom = Math.min(HEIGHT - 1, comet.previousY + 2);
        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) pixels.setPixel(x, y, 0);
        }
    }

    public static void close() {
        COMETS.clear();
        if (texture != null) {
            // release() closes the DynamicTexture and the NativeImage it owns.
            Minecraft.getInstance().getTextureManager().release(ID);
            texture = null;
            pixels = null;
        } else if (pixels != null) {
            pixels.close();
            pixels = null;
        }
        tick = 0;
    }

    private static void put(int x, int y, int color) {
        if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) pixels.setPixel(x, y, color);
    }

    private static void ensureTexture() {
        if (texture != null) return;
        try {
            pixels = new NativeImage(WIDTH, HEIGHT, true);
            texture = new DynamicTexture(() -> "Nebula falling stars", pixels);
            Minecraft.getInstance().getTextureManager().register(ID, texture);
        } catch (RuntimeException exception) {
            NebulaClient.LOGGER.warn("Could not initialise falling star overlay", exception);
            if (pixels != null) { pixels.close(); pixels = null; }
            texture = null;
        }
    }

    private static final class Comet {
        float x, y;
        final float speed;
        final int life;
        int age;
        int previousX = -1, previousY = -1;
        Comet(float x, float y, float speed, int life) {
            this.x = x; this.y = y; this.speed = speed; this.life = life;
        }
    }
}
