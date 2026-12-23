package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.render.Gfx;
import net.minecraft.class_332;

/** Procedural animated block-world framing for Music Hub; independent of vanilla diorama textures. */
final class MusicDioramaEnvironment {
    private MusicDioramaEnvironment() {}

    static void render(class_332 g, int width, int height, long now, float alpha) {
        if (width < 120 || height < 90 || alpha <= 0.01f) return;
        float t = now * 0.001f;
        int side = Math.max(32, Math.min(width / 5, 96));
        int horizon = (int)(height * .74f);
        int fade = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        int dark = (fade << 24) | 0x251B45;
        int ridge = ((fade * 3 / 4) << 24) | 0x4B397D;
        int green = ((fade * 3 / 4) << 24) | 0x347A66;
        int cyan = ((fade / 2) << 24) | 0x65D8E8;

        // Distant floating mesas and stepped foreground cliffs.
        Gfx.rect(g, 0, horizon - 25, side + 18, 31, dark);
        Gfx.rect(g, 0, horizon - 25, side + 18, 3, ridge);
        Gfx.rect(g, width - side - 18, horizon - 38, side + 18, 44, dark);
        Gfx.rect(g, width - side - 18, horizon - 38, side + 18, 3, ridge);
        Gfx.rect(g, 0, horizon + 4, side + 12, height - horizon, dark);
        Gfx.rect(g, width - side - 12, horizon + 2, side + 12, height - horizon, dark);
        Gfx.rect(g, 0, horizon + 4, side + 12, 4, ridge);
        Gfx.rect(g, width - side - 12, horizon + 2, side + 12, 4, ridge);

        // Slowly drifting square cloud banks.
        int drift = (int)((t * 6f) % (width + 90)) - 40;
        cloud(g, drift, (int)(height * .2f), (fade * 45 / 255 << 24) | 0xC9C3FF);
        cloud(g, width - drift / 2, (int)(height * .3f), (fade * 35 / 255 << 24) | 0x83CDEB);

        // Small trees planted on the ledges.
        tree(g, 14, horizon - 23, green);
        tree(g, side - 12, horizon - 13, green);
        tree(g, width - 29, horizon - 32, green);
        tree(g, width - side + 1, horizon - 12, green);

        // Crystals bob gently; water highlights travel along the stepped stream.
        int bob = (int)(Math.sin(t * .8f) * 5);
        crystal(g, side - 6, (int)(height * .44f) + bob, (fade * 150 / 255 << 24) | 0x9D8BFF);
        crystal(g, width - side + 4, (int)(height * .5f) - bob, (fade * 150 / 255 << 24) | 0x9D8BFF);
        int waterY = horizon + 18;
        Gfx.rect(g, 6, waterY, side - 10, 2, cyan);
        Gfx.rect(g, width - side + 4, waterY + 7, side - 10, 2, cyan);
        int glint = (int)((t * 16f) % Math.max(10, side - 12));
        Gfx.rect(g, 7 + glint, waterY - 1, 5, 1, (fade * 180 / 255 << 24) | 0xC8F5FF);
        Gfx.rect(g, width - 12 - glint, waterY + 6, 5, 1, (fade * 180 / 255 << 24) | 0xC8F5FF);

        // Sparse twinkling square motes, capped at six for Android.
        for (int i = 0; i < 6; i++) {
            int x = (i * 71 + 17) % Math.max(1, width);
            int y = (i * 43 + 11) % Math.max(1, horizon - 8);
            float pulse = .3f + .35f * (float)Math.sin(t * 1.2f + i * 2.0f);
            int a = Math.round(fade * pulse);
            Gfx.rect(g, x, y, 2, 2, (a << 24) | 0xD7D0FF);
        }
    }

    private static void cloud(class_332 g, int x, int y, int color) {
        Gfx.rect(g, x, y + 4, 24, 6, color);
        Gfx.rect(g, x + 6, y, 13, 12, color);
        Gfx.rect(g, x + 24, y + 5, 9, 4, color);
    }

    private static void tree(class_332 g, int x, int y, int color) {
        Gfx.rect(g, x + 8, y + 12, 4, 15, 0xA88C654E);
        Gfx.rect(g, x, y + 8, 20, 9, color);
        Gfx.rect(g, x + 4, y, 12, 12, color);
        Gfx.rect(g, x + 8, y - 4, 4, 8, color);
    }

    private static void crystal(class_332 g, int x, int y, int color) {
        Gfx.rect(g, x + 2, y, 3, 3, color);
        Gfx.rect(g, x, y + 3, 7, 5, color);
        Gfx.rect(g, x + 2, y + 8, 3, 3, color);
    }
}
