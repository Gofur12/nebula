package com.soundify.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Local movement transitions only; never emits sounds for other players. */
public final class MovementCues {
    private static LocalPlayer previous;
    private static boolean sneaking, water, airborne;
    private static double peak;
    private static float underwater;
    private MovementCues() {}
    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.isPaused()) {
            previous = null;
            underwater = 0.0F;
            com.soundify.sound.audio.UnderwaterFadeState.reset();
            return;
        }
        boolean nextSneak = player.isShiftKeyDown();
        boolean nextWater = player.isInWater();
        underwater = com.soundify.sound.audio.UnderwaterFadeState.update(player.isUnderWater());
        if (previous == player) {
            if (nextSneak && !sneaking)
                SoundifyPlayback.movement("sneak", 1.0F, 0.55F);
            if (nextWater && !water && player.getDeltaMovement().lengthSqr() > 0.01)
                SoundifyPlayback.movement("water_crawl", 1.0F - 0.15F * underwater, 0.45F);
        }
        if (previous != player) {
            airborne = false;
            peak = player.getY();
        }
        if (!player.onGround() && !nextWater && !player.isFallFlying() && !player.isPassenger()) {
            if (!airborne) peak = player.getY();
            peak = Math.max(peak, player.getY());
            airborne = true;
        } else if (airborne) {
            if (player.onGround() && !nextWater && peak - player.getY() >= 2.5) {
                var block = player.level().getBlockState(player.blockPosition().below());
                String cue = block.is(net.minecraft.tags.BlockTags.LEAVES) ? "leaves_fall"
                        : block.is(net.minecraft.tags.BlockTags.LOGS) ? "wood_fall"
                        : block.is(net.minecraft.tags.BlockTags.SAND) ? "sand_fall"
                        : block.is(net.minecraft.tags.BlockTags.DIRT) ? "dirt_fall" : "stone_fall";
                SoundifyPlayback.movement(cue, 1.0F - 0.15F * underwater, 0.6F);
            }
            airborne = false;
        }
        previous = player;
        sneaking = nextSneak;
        water = nextWater;
    }
}
