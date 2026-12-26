package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;

/** Lightweight pixel-art facial overlays in portrait coordinates. */
public final class NebulaFace {
    private NebulaFace() {}
    private static int x(int origin, int width, int sourceWidth, int p) {
        return origin + Math.round((float)p * width / sourceWidth);
    }
    private static int y(int origin, int height, int p) {
        return origin + Math.round((float)p * height / 80);
    }
    private static void rect(GuiGraphics g, int ax, int ay, int w, int h, int sw,
                             int l, int t, int r, int b, int color) {
        int left=x(ax,w,sw,l), top=y(ay,h,t);
        g.fill(left,top,Math.max(left+1,x(ax,w,sw,r)),Math.max(top+1,y(ay,h,b)),color);
    }
    public static void render(GuiGraphics g, int ax, int ay, int w, int h, int sw, int sh,
                              boolean male, NebulaVoice.VoiceState state, boolean animated, long now) {
        if (!animated || sh != 80) return;
        // The portrait is pixel art; keep overlays small at HUD scale.
        int cx = male ? 23 : 24;
        int eyeY = male ? 15 : 16;
        long phase = Math.floorMod(now, 4200L);
        if (phase < 130) {
            rect(g,ax,ay,w,h,sw,cx-6,eyeY,cx-2,eyeY+1,0xFF382547);
            rect(g,ax,ay,w,h,sw,cx+2,eyeY,cx+6,eyeY+1,0xFF382547);
        }
        if (state == NebulaVoice.VoiceState.SPEAKING) {
            int mouthY=eyeY+5;
            int opening=(int)((now/115L)%3L);
            rect(g,ax,ay,w,h,sw,cx-2,mouthY,cx+2,mouthY+1+opening,0xFF49263E);
            if(opening==2) rect(g,ax,ay,w,h,sw,cx-1,mouthY+2,cx+1,mouthY+3,0xFFEF91AF);
        }
    }
}
