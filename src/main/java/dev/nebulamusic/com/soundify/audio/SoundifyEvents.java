package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_465;

/** Client-side screen transition listener; never repeats while a screen stays open. */
public final class SoundifyEvents {
    private static class_437 previous;
    private SoundifyEvents() {}

    public static void tick(class_310 client) {
        class_437 screen = client.field_1755;
        if (screen == previous) return;
        previous = screen;
        if (!ConfigManager.get().soundifyEnabled || client.field_1687 == null) return;
        if (screen instanceof class_465) {
            SoundifyAudio.play("container_open", 1.0F, ConfigManager.get().soundifyVolume);
        }
    }
}
