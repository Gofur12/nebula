package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;

/** Read-only inventory summary. Does not move, drop or use items. */
public final class NebulaInventoryAssistant {
    private NebulaInventoryAssistant() {}
    public static String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        if (!q.matches(".*(cek inventory|cek inventori|isi inventory|isi inventori|ringkas inventory|inventory summary|check inventory).*")) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        var inv = mc.player.getInventory();
        var counts = new LinkedHashMap<String, Integer>();
        int occupied = 0, total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            occupied++;
            total += stack.getCount();
            String name = stack.getHoverName().getString();
            counts.merge(name, stack.getCount(), Integer::sum);
        }
        if (occupied == 0) return "Inventory kamu kosong.";
        var entries = new ArrayList<>(counts.entrySet());
        entries.sort(Comparator.<java.util.Map.Entry<String,Integer>>comparingInt(e -> e.getValue()).reversed()
            .thenComparing(e -> e.getKey()));
        var top = new ArrayList<String>();
        for (int i = 0; i < Math.min(5, entries.size()); i++) {
            var e = entries.get(i);
            top.add(e.getKey() + " x" + e.getValue());
        }
        return "Inventory: " + occupied + " slot terisi, " + total + " item termasuk perlengkapan. Terbanyak: "
            + String.join(", ", top) + ".";
    }
}
