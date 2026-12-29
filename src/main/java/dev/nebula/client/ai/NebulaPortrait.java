package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Avatar asisten dari tekstur 128x128: diam, kedip, dan bicara. */
public final class NebulaPortrait {
    private NebulaPortrait() {}
    private static final int SIZE = 128;

    public static void render(GuiGraphics g, int x, int y, int size, NebulaVoice.VoiceState state,
                              boolean animated, long now) {
        String who = NebulaVoice.VOICE_MALE.equals(NebulaVoice.selectedVoice()) ? "male" : "female";
        String frame = "";
        if (animated && state == NebulaVoice.VoiceState.SPEAKING) {
            char c = NebulaVoice.speakingCharacter(now);
            if ("aeiou".indexOf(c) >= 0) frame = "_talk";
        }
        if (frame.isEmpty() && animated && Math.floorMod(now, 3800L) < 130) frame = "_blink";
        // Sedikit naik turun seperti bernapas.
        int bob = animated ? (int) Math.round(Math.sin(now / 650.0)) : 0;
        Identifier texture = Identifier.fromNamespaceAndPath("nebula", "textures/gui/ai/" + who + frame + ".png");
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + bob, 0f, 0f, size, size, SIZE, SIZE, SIZE, SIZE);
    }
}
