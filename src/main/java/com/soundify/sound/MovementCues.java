package com.soundify.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Local movement transitions only; never emits sounds for other players. */
public final class MovementCues {
    private static LocalPlayer previous;
    private static boolean sneaking, water, airborne;
    private static double peak;
    private static float underwater;
    private static int selected = -1;
    private static boolean usingItem;
    private static boolean spinning, sleeping;
    private static net.minecraft.world.entity.Entity vehicle;
    private static double lastX, lastZ, stepDistance;
    private MovementCues() {}
    private static String selectionCue(net.minecraft.world.item.ItemStack stack) {
        var item = stack.getItem();
        if (stack.is(net.minecraft.tags.ItemTags.SWORDS)) return "sword_select";
        if (item == net.minecraft.world.item.Items.BOW) return "bow_select";
        if (item == net.minecraft.world.item.Items.CROSSBOW) return "crossbow_select";
        if (item == net.minecraft.world.item.Items.TRIDENT) return "trident_select";
        if (item == net.minecraft.world.item.Items.MACE) return "mace_select";
        if (item == net.minecraft.world.item.Items.SHIELD) return "shield_select";
        if (item == net.minecraft.world.item.Items.ELYTRA) return "elytra_select";
        if (item == net.minecraft.world.item.Items.FISHING_ROD) return "fishing_rod_select";
        if (item == net.minecraft.world.item.Items.ENDER_PEARL) return "pearl_select";
        if (item == net.minecraft.world.item.Items.END_CRYSTAL) return "end_crystal_select";
        if (item == net.minecraft.world.item.Items.COMPASS) return "compass_select";
        if (item == net.minecraft.world.item.Items.CLOCK) return "clock_select";
        if (item == net.minecraft.world.item.Items.SPYGLASS) return "spyglass_select";
        if (item == net.minecraft.world.item.Items.BRUSH) return "brush_select";
        if (item == net.minecraft.world.item.Items.SHEARS) return "shear_select";
        if (item == net.minecraft.world.item.Items.FLINT_AND_STEEL) return "flint_select";
        if (item == net.minecraft.world.item.Items.WATER_BUCKET) return "water_select";
        if (item == net.minecraft.world.item.Items.LAVA_BUCKET) return "lava_select";
        if (item == net.minecraft.world.item.Items.POTION || item == net.minecraft.world.item.Items.SPLASH_POTION
                || item == net.minecraft.world.item.Items.LINGERING_POTION) return "potion_select";
        if (item == net.minecraft.world.item.Items.PAPER) return "paper_select";
        if (item == net.minecraft.world.item.Items.REDSTONE) return "redstone_select";
        if (item == net.minecraft.world.item.Items.LEVER) return "lever_select";
        if (item == net.minecraft.world.item.Items.FIRE_CHARGE) return "fireball_select";
        if (stack.is(net.minecraft.tags.ItemTags.AXES)) return "metal_tool_select";
        return "default_select";
    }
    // Match Soundify's original primary armor order and material-specific events.
    private static String armorCue(LocalPlayer player) {
        for (var slot : new net.minecraft.world.entity.EquipmentSlot[] {
                net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD }) {
            var stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || stack.getItem() == net.minecraft.world.item.Items.ELYTRA) continue;
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            for (String material : new String[] {"leather", "chain", "iron", "gold", "diamond", "copper", "netherite"}) {
                if (id.contains(material)) return "armor_" + material;
            }
            return null;
        }
        return null;
    }
    private static void armorStep(LocalPlayer player) {
        String cue = armorCue(player);
        if (cue != null) SoundifyPlayback.movement(cue, player.isSprinting() ? 1.2F : 0.9F, 0.85F);
    }
    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.isPaused()) {
            previous = null;
            selected = -1;
            usingItem = false;
            spinning = false;
            sleeping = false;
            vehicle = null;
            sneaking = false;
            water = false;
            airborne = false;
            stepDistance = 0;
            underwater = 0.0F;
            com.soundify.sound.audio.UnderwaterFadeState.reset();
            return;
        }
        boolean nextSleeping = player.isSleeping();
        var nextVehicle = player.getVehicle();
        if (previous == player) {
            if (nextSleeping && !sleeping)
                SoundifyPlayback.movement("bed_sleep", 1.0F, 0.65F);
            if (nextVehicle != null && nextVehicle != vehicle) {
                String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(nextVehicle.getType()).getPath();
                String cue = type.contains("minecart") ? "minecart_ride"
                        : type.contains("boat") || type.contains("raft") ? "boat_ride" : "mob_ride";
                SoundifyPlayback.movement(cue, 1.0F, 0.65F);
            }
        }
        sleeping = nextSleeping;
        vehicle = nextVehicle;
        boolean nextSpin = player.isAutoSpinAttack();
        if (previous == player && nextSpin && !spinning)
            SoundifyPlayback.movement("riptide_use", 1.0F, 0.65F);
        spinning = nextSpin;
        int slot = player.getInventory().getSelectedSlot();
        if (previous == player && selected != -1 && selected != slot) {
            var item = player.getMainHandItem();
            String cue = selectionCue(item);
            SoundifyPlayback.inventory(cue, 1.0F, 0.75F);
        }
        selected = slot;
        // One cue per use start; do not repeat while the use key is held.
        boolean nowUsing = player.isUsingItem();
        if (previous == player && nowUsing && !usingItem) {
            var item = player.getUseItem().getItem();
            String cue = item == net.minecraft.world.item.Items.BOW ? "bow_pull"
                    : item == net.minecraft.world.item.Items.SHIELD ? "shield_use"
                    : item == net.minecraft.world.item.Items.TRIDENT ? "trident_use" : null;
            if (cue != null) SoundifyPlayback.movement(cue, 1.0F, 0.6F);
        }
        usingItem = nowUsing;
        boolean nextSneak = player.isShiftKeyDown();
        boolean nextWater = player.isInWater();
        underwater = com.soundify.sound.audio.UnderwaterFadeState.update(player.isUnderWater());
        if (previous == player) {
            if (nextSneak != sneaking)
                SoundifyPlayback.movement(nextSneak ? "sneak" : "stand", 1.0F, 0.3F);
            if (nextWater && !water && player.getDeltaMovement().lengthSqr() > 0.01)
                SoundifyPlayback.movement("water_crawl", 1.0F, 0.45F);
        }
        // The original running cue was never triggered by the movement tick.
        // Accumulate actual horizontal travel, not key presses (including touch controls).
        double x = player.getX(), z = player.getZ();
        if (previous == player && player.onGround() && !nextWater && !player.isPassenger()
                && !player.isSpectator() && !player.getAbilities().flying) {
            double distance = Math.hypot(x - lastX, z - lastZ);
            if (distance > 0.001 && distance < 2.0) {
                stepDistance += distance;
                double stride = player.isSprinting() ? 0.80 : nextSneak ? 1.25 : 1.00;
                if (stepDistance >= stride) {
                    stepDistance %= stride;
                    if (armorCue(player) != null) armorStep(player);
                    else if (player.isSprinting()) SoundifyPlayback.movement("run", 1.0F, 0.45F);
                }
            } else if (distance >= 2.0) {
                stepDistance = 0;
            }
        } else {
            stepDistance = 0;
        }
        lastX = x;
        lastZ = z;
        if (previous != player) {
            airborne = false;
            peak = player.getY();
        }
        if (!player.onGround() && !nextWater && !player.isFallFlying() && !player.isPassenger()) {
            if (!airborne) {
                peak = player.getY();
                if (previous == player && player.getDeltaMovement().y > 0.1 && armorCue(player) != null
                        && !player.isSpectator() && !player.getAbilities().flying)
                    armorStep(player);
            }
            peak = Math.max(peak, player.getY());
            airborne = true;
        } else if (airborne) {
            if (player.onGround() && !nextWater && peak - player.getY() >= 2.5) {
                var block = player.level().getBlockState(player.blockPosition().below());
                String cue = block.is(net.minecraft.tags.BlockTags.LEAVES) ? "leaves_fall"
                        : block.is(net.minecraft.tags.BlockTags.LOGS) ? "wood_fall"
                        : block.is(net.minecraft.tags.BlockTags.SAND) ? "sand_fall"
                        : block.is(net.minecraft.tags.BlockTags.DIRT) ? "dirt_fall" : "stone_fall";
                SoundifyPlayback.movement(cue, 1.0F, 0.6F);
            }
            airborne = false;
        }
        previous = player;
        sneaking = nextSneak;
        water = nextWater;
    }
}
