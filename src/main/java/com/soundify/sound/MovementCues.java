package com.soundify.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Local movement transitions only; never emits sounds for other players. */
public final class MovementCues {
    private static LocalPlayer previous;
    private static boolean sneaking, water;
    private MovementCues() {}
    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.isPaused()) {
            previous = null;
            return;
        }
        boolean nextSneak = player.isShiftKeyDown();
        boolean nextWater = player.isInWater();
        if (previous == player) {
            if (nextSneak && !sneaking)
                SoundifyPlayback.movement("sneak", 1.0F, 0.55F);
            if (nextWater && !water && player.getDeltaMovement().lengthSqr() > 0.01)
                SoundifyPlayback.movement("water_crawl", 1.0F, 0.45F);
        }
        previous = player;
        sneaking = nextSneak;
        water = nextWater;
    }
}
