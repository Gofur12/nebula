package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_310;
import net.minecraft.class_7923;
import java.util.Locale;

/** Local held-item changes; does not modify inventory or send packets. */
public final class SoundifyHeldItem {
    private static Object player, item;
    private static int selectedSlot = -1;
    private static boolean swapDown;
    private SoundifyHeldItem() {}

    public static void tick(class_310 client) {
        var p = client.field_1724;
        if (!ConfigManager.get().soundifyEnabled || client.field_1687 == null || p == null) {
            player = null;
            selectedSlot = -1;
            item = null;
            swapDown = false;
            return;
        }
        var stack = p.method_6047();
        var current = stack.method_7960() ? null : stack.method_7909();
        int slot = current == item ? 0 : 1;
        boolean down = client.field_1690.field_1831.method_1434();
        if (player == p && down && !swapDown && client.field_1755 == null
                && (!stack.method_7960() || !p.method_6079().method_7960())) {
            SoundifyAudio.play("swap_hand", 1.0F, ConfigManager.get().soundifyVolume);
        }
        swapDown = down;
        if (player == p && selectedSlot >= 0 && slot != selectedSlot) {
            String id = current == null ? "" : class_7923.field_41178.method_10221(current).method_12832();
            SoundifyAudio.play(select(id), 1.0F, ConfigManager.get().soundifyVolume);
        }
        player = p;
        selectedSlot = slot;
        item = current;
    }

    private static String select(String id) {
        id = id.toLowerCase(Locale.ROOT);
        if (id.endsWith("_sword")) return "sword_select";
        if (id.endsWith("_spear")) return "spear_select";
        if (id.equals("bow")) return "bow_select";
        if (id.equals("crossbow")) return "crossbow_select";
        if (id.equals("shield")) return "shield_select";
        if (id.equals("elytra")) return "elytra_select";
        if (id.equals("trident")) return "trident_select";
        if (id.equals("mace")) return "mace_select";
        if (id.equals("ender_pearl") || id.equals("ender_eye")) return "pearl_select";
        if (id.equals("end_crystal")) return "end_crystal_select";
        if (id.equals("clock")) return "clock_select";
        if (id.equals("compass") || id.equals("recovery_compass")) return "compass_select";
        if (id.equals("fishing_rod")) return "fishing_rod_select";
        if (id.equals("shears")) return "shear_select";
        if (id.equals("flint_and_steel")) return "flint_select";
        if (id.equals("fire_charge")) return "fireball_select";
        if (id.contains("potion") || id.equals("glass_bottle")) return "potion_select";
        if (id.contains("map") || id.contains("book") || id.equals("paper")) return "paper_select";
        if (id.equals("water_bucket")) return "water_select";
        if (id.equals("lava_bucket")) return "lava_select";
        if (id.equals("spyglass")) return "spyglass_select";
        if (id.equals("brush")) return "brush_select";
        if (id.startsWith("wooden_") && (id.endsWith("_axe") || id.endsWith("_hoe") || id.endsWith("_shovel"))) return "wooden_tool_select";
        if (id.endsWith("_pickaxe") || id.endsWith("_axe") || id.endsWith("_hoe") || id.endsWith("_shovel")) return "metal_tool_select";
        return "default_select";
    }
}
