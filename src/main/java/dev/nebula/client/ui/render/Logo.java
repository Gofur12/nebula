package dev.nebula.client.ui.render;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The animated Nebula logo. It is a sprite sheet (see scripts/gen_logo_anim.py): light running around
 * the ring, a rocking planet, a liquid sheen on the body and drifting particles, 40 frames at 20 fps.
 */
public final class Logo {
    private static final Identifier BIG = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "textures/gui/logo_anim.png");
    private static final Identifier SMALL = Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "textures/gui/logo_small_anim.png");

    private static final int FRAMES = 40;
    private static final int FRAME_MS = 50;
    private static final int STILL_FRAME = 8;

    // big sheet: 8 columns of 160 px, 40 frames -> 1280 x 800
    private static final int BIG_PX = 160, BIG_COLS = 8, BIG_W = 1280, BIG_H = 800;
    // small sheet: 5 columns of 48 px, every 2nd frame (20) -> 240 x 192
    private static final int SMALL_PX = 48, SMALL_COLS = 5, SMALL_W = 240, SMALL_H = 192;

    private Logo() {}

    /** Draws the logo centred on (cx, cy), scaled to {@code size} logical pixels. */
    public static void draw(GuiGraphics g, int cx, int cy, int size, boolean small) {
        if (Draw.alpha < 0.35f) return; // blit has no fade; hide while the panel fades in/out
        int frame = NebulaConfig.get().animations
                ? (int) ((System.currentTimeMillis() / FRAME_MS) % FRAMES)
                : STILL_FRAME;
        if (small) {
            int i = frame / 2;
            g.blit(RenderPipelines.GUI_TEXTURED, SMALL, cx - size / 2, cy - size / 2,
                    (i % SMALL_COLS) * SMALL_PX, (i / SMALL_COLS) * SMALL_PX, size, size,
                    SMALL_PX, SMALL_PX, SMALL_W, SMALL_H);
        } else {
            g.blit(RenderPipelines.GUI_TEXTURED, BIG, cx - size / 2, cy - size / 2,
                    (frame % BIG_COLS) * BIG_PX, (frame / BIG_COLS) * BIG_PX, size, size,
                    BIG_PX, BIG_PX, BIG_W, BIG_H);
        }
    }
}
