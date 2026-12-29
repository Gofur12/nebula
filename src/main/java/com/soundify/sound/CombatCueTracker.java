package com.soundify.sound;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Correlates a recent local attack with a subsequent client health update. */
public final class CombatCueTracker {
    private static Entity target;
    private static long deadline;
    private CombatCueTracker() {}
    public static void record(Entity entity) {
        if (entity instanceof LivingEntity && SoundifySettingsEnabled()) {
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
        SoundifyPlayback.combat(after <= 0 ? "kill" : "headhit", 1.0F, 0.7F);
    }
}
