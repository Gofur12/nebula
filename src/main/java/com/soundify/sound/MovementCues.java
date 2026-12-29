package com.soundify.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Local movement transitions only; never emits sounds for other players. */
public final class MovementCues {
    private static LocalPlayer previous;
    private static boolean sneaking, water, airborne;
    private static double peak;
    private static float underwater;
    private static int selected = -1;
    private static double lastX, lastZ, stepDistance;
    private MovementCues() {}
    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.isPaused()) {
            previous = null;
            selected = -1;
            stepDistance = 0;
            underwater = 0.0F;
            com.soundify.sound.audio.UnderwaterFadeState.reset();
            return;
        }
        int slot = player.getInventory().getSelectedSlot();
        if (previous == player && selected != -1 && selected != slot) {
            var item = player.getMainHandItem();
            String cue = item.is(net.minecraft.tags.ItemTags.SWORDS) ? "sword_select"
                    : item.is(net.minecraft.tags.ItemTags.AXES) ? "metal_tool_select" : "default_select";
            SoundifyPlayback.inventory(cue, 1.0F, 0.75F);
        }
        selected = slot;
        boolean nextSneak = player.isShiftKeyDown();
        boolean nextWater = player.isInWater();
        underwater = com.soundify.sound.audio.UnderwaterFadeState.update(player.isUnderWater());
        if (previous == player) {
            if (nextSneak && !sneaking)
                SoundifyPlayback.movement("sneak", 1.0F, 0.55F);
            if (nextWater && !water && player.getDeltaMovement().lengthSqr() > 0.01)
                SoundifyPlayback.movement("water_crawl", 1.0F, 0.45F);
        }
        // The original running cue was never triggered by the movement tick.
        // Accumulate actual horizontal travel, not key presses (including touch controls).
        double x = player.getX(), z = player.getZ();
        if (previous == player && player.onGround() && !nextWater && !player.isPassenger()
                && !player.isSpectator() && !player.getAbilities().flying) {
            double distance = Math.hypot(x - lastX, z - lastZ);
            if (distance > 0.001 && distance < 2.0) {
                stepDistance += distance;
                double stride = player.isSprinting() ? 0.85 : nextSneak ? 1.35 : 1.05;
                if (stepDistance >= stride) {
                    stepDistance %= stride;
                    SoundifyPlayback.movement("run", 1.0F, nextSneak ? 0.35F : 0.65F);
                }
            } else if (distance >= 2.0) {
                stepDistance = 0;
            }
        } else {
            stepDistance = 0;
        }
        lastX = x;
        lastZ = z;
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
                SoundifyPlayback.movement(cue, 1.0F, 0.6F);
            }
            airborne = false;
        }
        previous = player;
        sneaking = nextSneak;
        water = nextWater;
    }
}
