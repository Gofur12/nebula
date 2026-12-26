package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Layered motion for the existing full-body pixel portrait. */
public final class NebulaPortrait {
    private NebulaPortrait() {}
    public static void render(GuiGraphics g, Identifier texture, int x, int y, int w, int h,
                              int sw, int sh, NebulaVoice.VoiceState state, boolean animated, long now) {
        if (!animated || sh != 80 || w < 8 || h < 16) {
            g.blit(RenderPipelines.GUI_TEXTURED, texture, x,y,w,h,0f,0f,sw,sh,sw,sh);
            return;
        }
        // Adjacent source bands retain the complete portrait, including the feet.
        int[] cuts={0,24,47,65,80};
        int[] dy={0,Math.round(h*24f/sh),Math.round(h*47f/sh),Math.round(h*65f/sh),h};
        int[] shift=new int[4];
        switch(state) {
            case LISTENING -> { shift[0]=-1; shift[1]=-1; }
            case THINKING, TRANSCRIBING -> { shift[0]=1; }
            case SPEAKING -> {
                int beat=(int)Math.round(Math.sin(now/180.0));
                shift[0]=beat; shift[1]=beat;
            }
            default -> { }
        }
        for(int i=0;i<4;i++) {
            int dh=dy[i+1]-dy[i];
            if(dh<=0) continue;
            g.blit(RenderPipelines.GUI_TEXTURED,texture,x+shift[i],y+dy[i],w,dh,
                    0f,(float)cuts[i],sw,cuts[i+1]-cuts[i],sw,sh);
        }
    }
}
