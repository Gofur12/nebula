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
        return play(id, pitch, volume * com.soundify.config.SoundifyUiSettings.gain("uiVolume"));
    }

    public static boolean combat(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.combatEnabled()) return false;
        return play(id, pitch, volume * com.soundify.config.SoundifyUiSettings.gain("combatVolume"));
    }

    public static boolean movement(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.enabled()) return false;
        return play(id, pitch, volume * com.soundify.config.SoundifyUiSettings.gain("movementVolume"));
    }

    public static boolean inventory(String id, float pitch, float volume) {
        if (!com.soundify.config.SoundifyUiSettings.inventoryEnabled()) return false;
        return play(id, pitch, volume * com.soundify.config.SoundifyUiSettings.gain("inventoryVolume"));
    }

    private static boolean play(String id, float pitch, float volume) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || !client.isSameThread()) return false;
        SoundEvent event = SoundifyEvents.get(id);
        if (event == null || !Float.isFinite(pitch) || !Float.isFinite(volume) || volume <= 0) return false;
        float effectiveVolume = volume * com.soundify.config.SoundifyUiSettings.soundVolume(id) / 100f;
        if (effectiveVolume <= 0.0F) return false;
        client.getSoundManager().play(SimpleSoundInstance.forUI(event,
                Math.max(0.01F, pitch * com.soundify.config.SoundifyUiSettings.pitchPercent() / 100f * com.soundify.config.SoundifyUiSettings.soundPitch(id) / 100f), Math.min(1.0F, effectiveVolume)));
        return true;
    }
}
