package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_310;

/** Local player state edges, not a per-tick loop of sounds. */
public final class SoundifyMovement {
    private static boolean initialized, sprinting, sneaking;
    private static Object player, vehicle;
    private static boolean sleeping, swimming, flying;
    private SoundifyMovement() {}

    public static void tick(class_310 client) {
        var p = client.field_1724;
        if (!ConfigManager.get().soundifyEnabled || client.field_1687 == null || p == null) {
            initialized = false;
            player = null;
            vehicle = null;
            return;
        }
        boolean run = p.method_5624();
        boolean sneak = p.method_5715();
        if (!initialized || player != p) {
            player = p;
            initialized = true;
            vehicle = p.method_5854();
            sleeping = p.method_6113();
            swimming = p.method_5681() && p.method_5799();
            flying = p.method_6128();
        } else {
            boolean swim = p.method_5681() && p.method_5799();
            boolean flight = p.method_6128();
            if (swim && !swimming) play("water_crawl");
            if (flight && !flying) play("elytra_use");
            swimming = swim;
            flying = flight;
            boolean bed = p.method_6113();
            if (bed && !sleeping) play("bed_sleep");
            sleeping = bed;
            var current = p.method_5854();
            if (current != vehicle && current != null) {
                if (current instanceof net.minecraft.class_10255) play("boat_ride");
                else if (current instanceof net.minecraft.class_1688) play("minecart_ride");
                else if (current instanceof net.minecraft.class_1309) play("mob_ride");
            }
            vehicle = current;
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
