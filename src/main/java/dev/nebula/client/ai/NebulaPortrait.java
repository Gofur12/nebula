package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Render only the head region of the original portrait. */
public final class NebulaPortrait {
    private NebulaPortrait() {}
    public static final int HEAD_HEIGHT = 24;
    public static void render(GuiGraphics g, Identifier texture, int x, int y, int w, int h,
                              int sw, int sh, NebulaVoice.VoiceState state, boolean animated, long now) {
        int head = Math.min(HEAD_HEIGHT, sh);
        // HUD positions the portrait and facial overlays together.
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x,y,w,h,0f,0f,sw,head,sw,sh);
    }
}
