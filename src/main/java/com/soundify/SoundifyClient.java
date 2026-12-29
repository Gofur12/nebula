package com.soundify;

import com.soundify.sound.catalog.SoundifyEvents;
import net.fabricmc.api.ClientModInitializer;

/** Registers the bundled Soundify sound events during client initialization. */
public final class SoundifyClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        dev.nebula.client.sfx.NebulaSfx.init();
        SoundifyEvents.initialize();
        com.soundify.sound.replacement.ReplacementRuntime.reload();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(com.soundify.sound.MovementCues::tick);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(com.soundify.sound.audio.RoomReverb::tick);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(com.soundify.sound.CombatCueTracker::tick);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> com.soundify.config.SoundifyUiSettings.flushIfIdle());
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> com.soundify.config.SoundifyUiSettings.flush());
    }
}
