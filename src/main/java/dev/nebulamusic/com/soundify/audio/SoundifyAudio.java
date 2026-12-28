package dev.nebulamusicmusic.com.soundify.audio;

import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_2960;
import net.minecraft.class_3414;

/** Client-thread playback adapter for Soundify's existing sound event assets. */
public final class SoundifyAudio {
    private SoundifyAudio() {}

    public static boolean play(String path, float pitch, float volume) {
        if (path == null || !path.matches("[a-z0-9_./-]+")
                || !Float.isFinite(pitch) || !Float.isFinite(volume)) {
            return false;
        }
        class_310 client = class_310.method_1551();
        if (client == null || client.method_1483() == null) return false;
        class_3414 event = class_3414.method_47908(class_2960.method_60655("soundify-reborn", path));
        float safePitch = Math.max(0.5F, Math.min(2.0F, pitch));
        float safeVolume = Math.max(0.0F, Math.min(1.0F, volume));
        client.method_1483().method_4873(class_1109.method_4757(event, safePitch, safeVolume));
        return true;
    }
}
