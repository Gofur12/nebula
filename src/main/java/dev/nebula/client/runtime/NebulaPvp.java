package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Nebula-native PvP runtime. NebulaAutomation invokes this only after its policy gate.
 * Modules are disabled by default and never conceal or spoof client actions.
 */
public final class NebulaPvp {
    private static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    private static boolean failedOnce;

    private NebulaPvp() {}

    public static void initialize() {}

    public static String status(String id) {
        return STATUS.getOrDefault(id, "Off");
    }

    static void status(String id, String text) {
        STATUS.put(id, text);
    }

    public static void tick(Minecraft mc) {
        PvpUtil.beginTick();
        try {
            tickOffhand(mc);
            tickAutoExp(mc);
            tickSurround(mc);
            tickSelfTrap(mc);

            for (PvpModules.Mod module : PvpModules.MODULES) {
                String id = module.id();
                if (!List.of("offhand", "auto_exp", "surround", "self_trap").contains(id)) {
                    STATUS.put(id, PvpUtil.on(id) ? "Not implemented yet" : "Off");
                }
            }
        } catch (Throwable t) {
            if (!failedOnce) {
                failedOnce = true;
                NebulaClient.LOGGER.error("Nebula PvP failed; disabling PvP modules", t);
            }
            stopAll(mc);
            if (disableAll()) NebulaConfig.save();
        }
    }

    private static boolean ready(Minecraft mc, String id) {
        if (!PvpUtil.on(id)) {
            STATUS.put(id, "Off");
            return false;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world or inventory");
            return false;
        }
        return true;
    }

    private static void tickOffhand(Minecraft mc) {
        final String id = "offhand";
        if (!ready(mc, id)) return;

        int choice = PvpModules.get("offhand_item");
        var wanted = switch (choice) {
            case 1 -> Items.END_CRYSTAL;
            case 2 -> Items.GOLDEN_APPLE;
            case 3 -> Items.SHIELD;
            case 4 -> Items.OBSIDIAN;
            case 5 -> Items.COBWEB;
            default -> Items.TOTEM_OF_UNDYING;
        };
        if (mc.player.getOffhandItem().is(wanted)) {
            STATUS.put(id, "Equipped");
            return;
        }
        if (PvpUtil.cooling(id)) {
            STATUS.put(id, "Swap cooldown");
            return;
        }
        if (!PvpUtil.claim()) {
            STATUS.put(id, "Waiting for action slot");
            return;
        }
        if (PvpUtil.swapToOffhand(mc, stack -> stack.is(wanted))) {
            PvpUtil.cooldown(id, PvpModules.get("offhand_delay"));
            STATUS.put(id, "Equipped");
        } else {
            STATUS.put(id, "Item not found in inventory");
        }
    }

    private static void tickAutoExp(Minecraft mc) {
        final String id = "auto_exp";
        if (!ready(mc, id)) return;

        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty() || !held.isDamageableItem()) {
            STATUS.put(id, "Hold a damaged repairable item");
            return;
        }
        int durability = (int) Math.round(100.0 * (held.getMaxDamage() - held.getDamageValue()) / held.getMaxDamage());
        if (durability >= PvpModules.get("autoexp_threshold")) {
            STATUS.put(id, "Durability " + durability + "%");
            return;
        }
        if (PvpUtil.cooling(id)) {
            STATUS.put(id, "Use cooldown");
            return;
        }

        int slot = PvpUtil.hotbar(mc.player.getInventory(), stack -> stack.is(Items.EXPERIENCE_BOTTLE));
        boolean offhand = mc.player.getOffhandItem().is(Items.EXPERIENCE_BOTTLE);
        if (slot < 0 && !offhand) {
            STATUS.put(id, "No XP bottles in hotbar or offhand");
            return;
        }
        if (!PvpUtil.claim()) {
            STATUS.put(id, "Waiting for action slot");
            return;
        }

        if (offhand) {
            mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND);
            mc.player.swing(InteractionHand.OFF_HAND);
        } else {
            int previous = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(slot);
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            mc.player.swing(InteractionHand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(previous);
        }
        PvpUtil.cooldown(id, PvpModules.get("autoexp_delay"));
        STATUS.put(id, "Using XP bottle");
    }

    private static void tickSurround(Minecraft mc) {
        final String id = "surround";
        if (!ready(mc, id)) return;
        if (!mc.player.onGround()) {
            STATUS.put(id, "Waiting for ground");
            return;
        }
        List<BlockPos> cells = new ArrayList<>();
        BlockPos feet = mc.player.blockPosition();
        cells.add(feet.north());
        cells.add(feet.east());
        cells.add(feet.south());
        cells.add(feet.west());
        if (PvpModules.flag("surround_double")) {
            cells.add(feet.above().north());
            cells.add(feet.above().east());
            cells.add(feet.above().south());
            cells.add(feet.above().west());
        }
        if (PvpUtil.pending(mc.level, cells) == 0) {
            STATUS.put(id, "Complete");
            return;
        }
        if (PvpUtil.cooling(id) || !PvpUtil.claim()) {
            STATUS.put(id, "Waiting to place");
            return;
        }
        int placed = PvpUtil.fill(mc, cells, PvpUtil.OBSIDIAN, 1);
        if (placed > 0) {
            PvpUtil.cooldown(id, PvpModules.get("surround_delay"));
            STATUS.put(id, "Placing");
        } else {
            STATUS.put(id, "Need obsidian in hotbar or valid placement face");
        }
    }

    private static void tickSelfTrap(Minecraft mc) {
        final String id = "self_trap";
        if (!ready(mc, id)) return;
        BlockPos feet = mc.player.blockPosition();
        List<BlockPos> cells = List.of(
            feet.above(2),
            feet.above().north(),
            feet.above().east(),
            feet.above().south(),
            feet.above().west()
        );
        if (PvpUtil.pending(mc.level, cells) == 0) {
            STATUS.put(id, "Complete");
            return;
        }
        if (PvpUtil.cooling(id) || !PvpUtil.claim()) {
            STATUS.put(id, "Waiting to place");
            return;
        }
        int placed = PvpUtil.fill(mc, cells, PvpUtil.OBSIDIAN, 1);
        if (placed > 0) {
            PvpUtil.cooldown(id, PvpModules.get("selftrap_delay"));
            STATUS.put(id, "Placing");
        } else {
            STATUS.put(id, "Need obsidian in hotbar or valid placement face");
        }
    }

    public static void stopAll(Minecraft mc) {
        PvpUtil.releaseAll();
    }

    public static boolean disableAll() {
        boolean changed = false;
        NebulaConfig cfg = NebulaConfig.get();
        for (String id : PvpModules.ids()) {
            if (cfg.moduleStates.getOrDefault(id, false)) {
                cfg.moduleStates.put(id, false);
                changed = true;
            }
        }
        STATUS.clear();
        return changed;
    }
}
