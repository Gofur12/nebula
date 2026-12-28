package dev.nebula.client.ui.menu;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Suara interaktif title screen (assets/nebula/sounds/title): tiap latar punya suaranya sendiri. */
public final class TitleAudio {
    private static long lastAt;

    private TitleAudio() {}

    public static void play(String name, float pitch) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.sound || cfg.soundVolume <= 0) return;
        try {
            SoundEvent event = SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath("nebula", "title." + name));
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(event, pitch, cfg.soundVolume / 100f));
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Suara title screen gagal", e);
        }
    }

    /** Sentuhan pada latar; {@code height} 0 (atas) sampai 1 (bawah), makin atas makin nyaring nadanya. */
    public static void background(int style, float height) {
        long now = System.currentTimeMillis();
        if (now - lastAt < 120L) return;
        lastAt = now;
        String[] names = { "observatory", "aurora", "asteroid", "plain", "storm", "cyber", "galaxy" };
        float pitch = 1.18f - 0.34f * Math.max(0f, Math.min(1f, height));
        play(names[Math.floorMod(style, names.length)], pitch);
    }
}
