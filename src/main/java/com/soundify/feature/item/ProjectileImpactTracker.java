package com.soundify.feature.item;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import java.util.HashMap;
import java.util.Map;

public final class ProjectileImpactTracker {
    private static final Map<Integer, Long> EVENTS = new HashMap<>();
    private ProjectileImpactTracker() {}
    public static void mark(Entity e) {
        long now = e.level().getGameTime();
        EVENTS.entrySet().removeIf(x -> now - x.getValue() > 20);
        EVENTS.put(e.getId(), now);
    }
    public static void removed(Entity e) {
        if (!com.soundify.config.SoundifyUiSettings.active()) return;
        if (!(e instanceof Snowball || e instanceof ThrownEgg) || !e.level().isClientSide()) return;
        long now = e.level().getGameTime();
        Long last = EVENTS.remove(e.getId());
        if (last != null && now - last <= 20) return;
        var player = Minecraft.getInstance().player;
        if (player == null || e.tickCount <= 1) return;
        double distance = player.distanceToSqr(e);
        if (distance > 4096) return;
        if (e instanceof Snowball && distance <= 256) SoundifyPlayback.movement("snowball_break", 1f, .65f);
        else if (e instanceof ThrownEgg) SoundifyPlayback.movement("egg_break", 2f, .325f);
    }
}
