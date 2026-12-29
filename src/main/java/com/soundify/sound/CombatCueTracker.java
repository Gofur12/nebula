package com.soundify.sound;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Correlates a recent local attack with a subsequent client health update. */
public final class CombatCueTracker {
    private static Entity target;
    private static long deadline;
    private static long lastKill;
    private static int streak;
    private static String impactCue = "tool_impact";
    private CombatCueTracker() {}
    public static void record(Entity entity) {
        if (entity instanceof LivingEntity && SoundifySettingsEnabled()) {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            if (player == null) return;
            var held = player.getMainHandItem();
            impactCue = held.is(net.minecraft.tags.ItemTags.SWORDS) ? "sword_impact"
                    : held.is(net.minecraft.tags.ItemTags.AXES) ? "axe_impact"
                    : held.is(net.minecraft.world.item.Items.MACE) ? "mace_impact"
                    : held.is(net.minecraft.world.item.Items.TRIDENT) ? "trident_impact" : "tool_impact";
            target = entity;
            deadline = System.nanoTime() + 1_500_000_000L;
        }
    }
    private static boolean SoundifySettingsEnabled() {
        return com.soundify.config.SoundifyUiSettings.combatEnabled();
    }
    public static void healthChanged(LivingEntity entity, float before, float after) {
        if (entity != target || System.nanoTime() > deadline || after >= before || before <= 0) return;
        target = null;
        if (after <= 0) {
            long now = System.nanoTime();
            streak = now - lastKill > 10_000_000_000L ? 1 : Math.min(5, streak + 1);
            lastKill = now;
            String killCue = entity instanceof net.minecraft.world.entity.player.Player ? "player_kill" : "kill";
            SoundifyPlayback.combat(killCue, 1.0F, 0.7F);
            if (streak > 1) SoundifyPlayback.combat("killstreak_" + streak, 1.0F, 0.55F);
        } else {
            SoundifyPlayback.combat(impactCue, 1.0F, 0.7F);
        }
    }
}
