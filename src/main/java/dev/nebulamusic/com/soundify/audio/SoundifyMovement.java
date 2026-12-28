package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_310;

/** Local player state edges, not a per-tick loop of sounds. */
public final class SoundifyMovement {
    private static boolean initialized, sprinting, sneaking;
    private static Object player;
    private SoundifyMovement() {}

    public static void tick(class_310 client) {
        var p = client.field_1724;
        if (!ConfigManager.get().soundifyEnabled || client.field_1687 == null || p == null) {
            initialized = false;
            player = null;
            return;
        }
        boolean run = p.method_5624();
        boolean sneak = p.method_5715();
        if (!initialized || player != p) {
            player = p;
            initialized = true;
        } else {
            if (run && !sprinting) play("run");
            if (sneak != sneaking) play(sneak ? "sneak" : "stand");
        }
        sprinting = run;
        sneaking = sneak;
    }

    private static void play(String id) {
        SoundifyAudio.play(id, 1.0F, ConfigManager.get().soundifyVolume);
    }
}
