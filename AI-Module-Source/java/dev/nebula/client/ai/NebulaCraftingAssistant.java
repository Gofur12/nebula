package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;

/** Read-only basic crafting advice; never moves items or clicks a container. */
public final class NebulaCraftingAssistant {
    private NebulaCraftingAssistant() {}

    public static String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        if (!(q.contains("craft") || q.contains("resep") || q.contains("bahan untuk"))) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        String target;
        if (q.contains("furnace") || q.contains("tungku")) target = "furnace";
        else if (q.contains("torch") || q.contains("obor")) target = "torch";
        else if (q.contains("crafting table") || q.contains("meja crafting")) target = "table";
        else if (q.contains("stick") || q.contains("tongkat")) target = "stick";
        else if (q.contains("plank") || q.contains("papan")) target = "plank";
        else return null;

        int logs = 0, planks = 0, sticks = 0, coal = 0, stone = 0;
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            int n = s.getCount();
            if (s.is(ItemTags.LOGS)) logs += n;
            if (s.is(ItemTags.PLANKS)) planks += n;
            if (s.is(Items.STICK)) sticks += n;
            if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) coal += n;
            if (s.is(Items.COBBLESTONE)) stone += n;
        }
        return switch (target) {
            case "plank" -> "1 log biasa menghasilkan 4 papan. Log di inventory: " + logs + ".";
            case "stick" -> "2 papan menghasilkan 4 tongkat. Papan: " + planks
                + (planks >= 2 ? ". Bahan cukup." : ". Perlu " + (2-planks) + " papan lagi.");
            case "table" -> "Crafting table: 4 papan dalam pola 2x2. Papan: " + planks
                + (planks >= 4 ? ". Bahan cukup." : ". Perlu " + (4-planks) + " papan lagi.");
            case "torch" -> "4 torch: 1 batu bara atau arang di atas 1 tongkat. Tongkat: " + sticks
                + ", batu bara atau arang: " + coal
                + (sticks >= 1 && coal >= 1 ? ". Bahan cukup." : ". Bahan belum cukup.");
            default -> "Furnace: 8 cobblestone mengelilingi slot tengah di crafting table. Cobblestone: "
                + stone + (stone >= 8 ? ". Bahan cukup." : ". Perlu " + (8-stone) + " lagi.");
        };
    }
}
