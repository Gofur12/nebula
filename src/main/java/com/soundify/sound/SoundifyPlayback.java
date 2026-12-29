package com.soundify.sound;

import com.soundify.sound.catalog.SoundifyEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

/** Client-thread playback for registered Soundify events. */
public final class SoundifyPlayback {
    private SoundifyPlayback() {}

    public static boolean ui(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.enabled()) return false;
        return play(id, pitch, volume);
    }

    public static boolean combat(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.combatEnabled()) return false;
        return play(id, pitch, volume);
    }

    public static boolean movement(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.enabled()) return false;
        return play(id, pitch, volume);
    }

    private static boolean play(String id, float pitch, float volume) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || !client.isSameThread()) return false;
        SoundEvent event = SoundifyEvents.get(id);
        if (event == null || !Float.isFinite(pitch) || !Float.isFinite(volume) || volume <= 0) return false;
        client.getSoundManager().play(SimpleSoundInstance.forUI(event,
                Math.max(0.01F, pitch), Math.min(1.0F, volume)));
        return true;
    }
}
