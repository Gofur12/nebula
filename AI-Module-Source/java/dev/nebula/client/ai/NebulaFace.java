package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;

/** Lightweight pixel-art facial overlays in portrait coordinates. */
public final class NebulaFace {
    private NebulaFace() {}
    private static int x(int origin, int width, int sourceWidth, int p) {
        return origin + Math.round((float)p * width / sourceWidth);
    }
    private static int y(int origin, int height, int p) {
        return origin + Math.round((float)p * height / NebulaPortrait.HEAD_HEIGHT);
    }
    private static void rect(GuiGraphics g, int ax, int ay, int w, int h, int sw,
                             int l, int t, int r, int b, int color) {
        int left=x(ax,w,sw,l), top=y(ay,h,t);
        g.fill(left,top,Math.max(left+1,x(ax,w,sw,r)),Math.max(top+1,y(ay,h,b)),color);
    }
    private static int mouthShape(long now) {
        String line = NebulaVoice.subtitle();
        if (line.isEmpty()) return 0;
        int index = (int)Math.floorMod(now / 95L, (long)line.length());
        char c = Character.toLowerCase(line.charAt(index));
        if (" .,!?:;".indexOf(c) >= 0) return 0;
        if ("ao".indexOf(c) >= 0) return 2;
        if ("iue".indexOf(c) >= 0) return 1;
        return (int)((now / 95L) % 2L);
    }
    public static void render(GuiGraphics g, int ax, int ay, int w, int h, int sw, int sh,
                              boolean male, NebulaVoice.VoiceState state, boolean animated, long now) {
        if (!animated || sh != 80 || w <= 0 || h <= 0) return;
        // The portrait is pixel art; keep overlays small at HUD scale.
        int cx = male ? 23 : 24;
        int eyeY = male ? 15 : 16;
        long phase = Math.floorMod(now, 4200L);
        NebulaExpression.Mood mood = NebulaExpression.current();
        // Subtle state cues while listening or processing; no body overlays.
        if (state == NebulaVoice.VoiceState.LISTENING) {
            rect(g,ax,ay,w,h,sw,cx-7,eyeY-2,cx-3,eyeY-1,0xFF65406C);
            rect(g,ax,ay,w,h,sw,cx+3,eyeY-2,cx+7,eyeY-1,0xFF65406C);
        } else if (state == NebulaVoice.VoiceState.TRANSCRIBING
                || state == NebulaVoice.VoiceState.THINKING) {
            rect(g,ax,ay,w,h,sw,cx-6,eyeY-2,cx-3,eyeY-1,0xFF49314F);
            rect(g,ax,ay,w,h,sw,cx+3,eyeY-3,cx+6,eyeY-2,0xFF49314F);
        }
        if (state == NebulaVoice.VoiceState.SPEAKING) {
            switch (mood) {
                case HAPPY, PLAYFUL -> {
                    rect(g,ax,ay,w,h,sw,cx-7,eyeY-2,cx-3,eyeY-1,0xFF65406C);
                    rect(g,ax,ay,w,h,sw,cx+3,eyeY-2,cx+7,eyeY-1,0xFF65406C);
                }
                case CONCERNED, THINKING -> {
                    rect(g,ax,ay,w,h,sw,cx-6,eyeY-2,cx-3,eyeY-1,0xFF49314F);
                    rect(g,ax,ay,w,h,sw,cx+3,eyeY-2,cx+6,eyeY-1,0xFF49314F);
                }
                case SURPRISED -> {
                    rect(g,ax,ay,w,h,sw,cx-6,eyeY-3,cx-2,eyeY-2,0xFF49314F);
                    rect(g,ax,ay,w,h,sw,cx+2,eyeY-3,cx+6,eyeY-2,0xFF49314F);
                }
                default -> { }
            }
        }
        if (phase < 130) {
            rect(g,ax,ay,w,h,sw,cx-6,eyeY,cx-2,eyeY+1,0xFF382547);
            rect(g,ax,ay,w,h,sw,cx+2,eyeY,cx+6,eyeY+1,0xFF382547);
        }
        if (state == NebulaVoice.VoiceState.SPEAKING) {
            int mouthY=eyeY+5;
            int opening=mood == NebulaExpression.Mood.SURPRISED ? 2 : mouthShape(now);
            rect(g,ax,ay,w,h,sw,cx-2,mouthY,cx+2,mouthY+1+opening,0xFF49263E);
            if(opening==2) rect(g,ax,ay,w,h,sw,cx-1,mouthY+2,cx+1,mouthY+3,0xFFEF91AF);
        }
    }
}
