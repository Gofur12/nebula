package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.Locale;

/** Read-only equipment and breathing status; no inventory actions. */
public final class NebulaEquipmentAssistant {
    private NebulaEquipmentAssistant() {}

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "kosong";
        String name = stack.getHoverName().getString();
        if (stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            int remaining = Math.max(0, max - stack.getDamageValue());
            return name + ", durabilitas " + remaining + "/" + max;
        }
        return name + " x" + stack.getCount();
    }

    public static String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        boolean armor = q.matches(".*(cek armor|cek zirah|status armor|status zirah|armor saya|armor aku|armor gua|armor status|equipment status|cek perlengkapan).*");
        boolean offhand = q.matches(".*(tangan kiri|offhand|off hand).*");
        boolean breath = q.matches(".*(cek napas|cek nafas|sisa napas|sisa nafas|air supply|oxygen status).*");
        if (!armor && !offhand && !breath) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        var p = mc.player;
        if (breath) return "Napas " + p.getAirSupply() + " dari " + p.getMaxAirSupply() + ".";
        if (offhand) return "Tangan kiri: " + describe(p.getOffhandItem()) + ".";
        var inv = p.getInventory();
        // Minecraft inventory slots 36-39 are boots, leggings, chestplate, helmet.
        String[] labels = {"Sepatu", "Celana", "Dada", "Helm"};
        var parts = new ArrayList<String>();
        for (int i = 0; i < labels.length; i++) {
            ItemStack stack = inv.getItem(36 + i);
            parts.add(labels[i] + ": " + describe(stack));
        }
        return "Armor " + p.getArmorValue() + ". " + String.join("; ", parts) + ".";
    }
}
