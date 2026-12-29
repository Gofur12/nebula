package dev.nebula.client.ai;

import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;

/** Peringatan bahaya saat bermain (HP, lapar, napas, durabilitas, monster). */
public final class NebulaSurvivalFeatures {
    private NebulaSurvivalFeatures() {}
    private static long nextCheck, lastWarning;
    private static String lastAlert = "";
    private static boolean hungerWarned, stockWarned, bagWarned;
    /** Called on the client thread. Rate-limited; never queries the network. */
    public static void tick(Minecraft mc) {
        if (!NebulaAi.isEnabled() || mc.player == null || mc.level == null || mc.screen != null) {
            lastAlert = ""; hungerWarned = false; return;
        }
        long now = System.currentTimeMillis();
        if (now < nextCheck) return;
        nextCheck = now + 2000;
        var p = mc.player;
        if (p.getFoodData().getFoodLevel() > 6) hungerWarned = false;
        int food = foodCount(p);
        if (food > 8) stockWarned = false;
        boolean bagFull = p.getInventory().getFreeSlot() == -1;
        if (!bagFull) bagWarned = false;
        String alert = "";
        if (p.isOnFire()) alert = "Kamu sedang terbakar, cari tempat aman.";
        else if (p.isInWater() && p.getAirSupply() < 60) alert = "Napas hampir habis, naik ke permukaan.";
        else if (p.getHealth() <= 6) alert = "HP kamu rendah, hati-hati.";
        else if (p.getFoodData().getFoodLevel() <= 6 && !hungerWarned) alert = "Hunger kamu rendah, makan dulu.";
        else {
            var held = p.getMainHandItem();
            if (held.isDamageableItem() && held.getMaxDamage() - held.getDamageValue() <= 10)
                alert = "Alat yang kamu pegang hampir rusak.";
            // Food stock is informational, not an emergency: report it only on request.
            else if (!mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,
                    p.getBoundingBox().inflate(6), e -> e.isAlive()).isEmpty())
                alert = "Ada monster di dekat kamu.";
        }
        if (alert.isEmpty()) {
            for (var slot : new net.minecraft.world.entity.EquipmentSlot[] {
                    net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                    net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
                var armor = p.getItemBySlot(slot);
                if (armor.isDamageableItem() && armor.getMaxDamage() - armor.getDamageValue() <= 10) {
                    alert = "Armor kamu ada yang hampir rusak.";
                    break;
                }
            }
        }
        if (alert.isEmpty() && food <= 3 && !stockWarned) alert = "Stok makanan hampir habis, cari lagi yuk.";
        if (alert.isEmpty() && bagFull && !bagWarned) alert = "Inventory kamu penuh.";
        if (alert.isEmpty()) { lastAlert = ""; return; }
        if (!alert.equals(lastAlert) || now - lastWarning >= 60000) {
            if (now - lastWarning < 15000 || NebulaVoice.isBusy()) return;
            lastAlert = alert; lastWarning = now;
            if (alert.equals("Hunger kamu rendah, makan dulu.")) hungerWarned = true;
            if (alert.startsWith("Stok makanan")) stockWarned = true;
            if (alert.equals("Inventory kamu penuh.")) bagWarned = true;
            NebulaVoice.showSubtitle(alert);
            NebulaVoice.speak(alert);
        }
    }
    private static int foodCount(net.minecraft.world.entity.player.Player p) {
        int count = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.has(net.minecraft.core.component.DataComponents.FOOD))
                count += stack.getCount();
        }
        return count;
    }
}
