package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_490;
import net.minecraft.class_408;

/** Client-side screen transitions; no repeated sounds while a screen stays open. */
public final class SoundifyEvents {
    private static class_437 previous;
    private static boolean wasEnabled;
    private SoundifyEvents() {}

    public static void tick(class_310 client) {
        class_437 screen = client.field_1755;
        boolean enabled = ConfigManager.get().soundifyEnabled && client.field_1687 != null;
        if (!enabled) {
            previous = screen;
            wasEnabled = false;
            return;
        }
        if (!wasEnabled) {
            previous = screen;
            wasEnabled = true;
            return;
        }
        if (screen == previous) return;
        class_437 old = previous;
        previous = screen;
        if (screen instanceof class_408) play("chatopen");
        else if (old instanceof class_408 && screen == null) play("chatclose");
        else if (screen instanceof class_490) play("inventory_open");
        else if (old instanceof class_490 && screen == null) play("inventory_close");
        else if (screen instanceof class_465) play(containerSound(screen));
        else if (old instanceof class_465 && screen == null) play("inventory_close");
    }

    // Screen class names are intermediary in production. Use the screen title
    // translation key only when it matches a known bundled event.
    private static String containerSound(class_437 screen) {
        String title = screen.method_25440().method_10851().toString().toLowerCase(java.util.Locale.ROOT);
        if (title.contains("crafting")) return "crafting_table_open";
        if (title.contains("furnace")) return "furnace_open";
        if (title.contains("hopper")) return "hopper_open";
        if (title.contains("anvil")) return "anvil_open";
        if (title.contains("enchant")) return "enchanting_table_open";
        if (title.contains("brewing")) return "brewing_stand_open";
        if (title.contains("ender chest")) return "ender_chest_open";
        return "container_open";
    }

    private static void play(String id) {
        SoundifyAudio.play(id, 1.0F, ConfigManager.get().soundifyVolume);
    }
}
