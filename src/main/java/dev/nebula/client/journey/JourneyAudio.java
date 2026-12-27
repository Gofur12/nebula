package dev.nebula.client.journey;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;

/** Efek suara cinematic (assets/nebula/sounds/journey); mengikuti setelan suara Nebula. */
final class JourneyAudio {
    private static final List<SimpleSoundInstance> playing = new ArrayList<>();
    private static SimpleSoundInstance flight;
    private static long flightAt;

    private JourneyAudio() {}

    static SimpleSoundInstance play(String name) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.animations || !cfg.sound || cfg.soundVolume <= 0) return null;
        try {
            SoundEvent event = SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath("nebula", "journey." + name));
            SimpleSoundInstance instance = SimpleSoundInstance.forUI(event, 1f, cfg.soundVolume / 100f);
            Minecraft.getInstance().getSoundManager().play(instance);
            playing.add(instance);
            return instance;
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Suara cinematic gagal", e);
            return null;
        }
    }

    /** Dipanggil tiap frame selama terbang; diulang sampai dunia siap. */
    static void flight() {
        long now = System.currentTimeMillis();
        long age = now - flightAt;
        // Minecraft menghentikan semua suara saat memuat dunia, jadi nyalakan lagi kalau terputus
        boolean cut = flight != null && age > 400L && !Minecraft.getInstance().getSoundManager().isActive(flight);
        if (flight == null || age >= 3600L || cut) {
            flight = play("flight");
            flightAt = now;
        }
    }

    static void stopAll() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (SimpleSoundInstance instance : playing) sounds.stop(instance);
        playing.clear();
        flight = null;
    }
}
