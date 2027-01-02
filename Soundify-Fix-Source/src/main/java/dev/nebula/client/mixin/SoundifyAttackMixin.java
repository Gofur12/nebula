package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Local attack swing cue; damage and kill confirmation remain separate from input. */
@Mixin(MultiPlayerGameMode.class)
public abstract class SoundifyAttackMixin {
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"))
    private void soundify$inventoryClick(int containerId, int slotId, int button,
            net.minecraft.world.inventory.ClickType type, Player player, CallbackInfo ci) {
        if (player == null || type == null) return;
        // Outside clicks have no slot; let the game handle them without a slot cue.
        if (slotId < 0) return;
        String cue = switch (type) {
            case QUICK_MOVE -> {
                var menu = player.containerMenu;
                if (menu == null || slotId >= menu.slots.size()) yield null;
                var slot = menu.getSlot(slotId);
                yield slot.container == player.getInventory() ? "inventory_transfer_out" : "inventory_transfer_in";
            }
            case SWAP -> button == 40 ? "swap_hand" : "swap_slot";
            case QUICK_CRAFT -> "inventory_distribute";
            case PICKUP_ALL -> "inventory_collect";
            case THROW -> "drop_item";
            case PICKUP -> button == 1 ? "inventory_split" : "place_inventory_slot";
            default -> null;
        };
        if (cue != null) com.soundify.sound.SoundifyPlayback.inventory(cue, 1.0F, 0.6F);
    }

    // Instant-use items do not enter the sustained-use state checked by MovementCues.
    @org.spongepowered.asm.mixin.Unique
    private net.minecraft.world.item.Item soundify$usedItem;
    @org.spongepowered.asm.mixin.Unique
    private boolean[] soundify$crossbowShot;
    @org.spongepowered.asm.mixin.Unique
    private boolean soundify$hookedEntity;

    @Inject(method = "useItem", at = @At("HEAD"))
    private void soundify$beforeUse(Player player, net.minecraft.world.InteractionHand hand,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.InteractionResult> cir) {
        var stack = player.getItemInHand(hand);
        soundify$usedItem = stack.getItem();
        soundify$hookedEntity = stack.is(net.minecraft.world.item.Items.FISHING_ROD)
                && player.fishing != null && player.fishing.getHookedIn() != null;
        soundify$crossbowShot = null;
        if (stack.is(net.minecraft.world.item.Items.CROSSBOW)) {
            var projectiles = stack.get(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES);
            if (projectiles != null && !projectiles.isEmpty()) {
                var registry = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
                boolean piercing = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                        registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PIERCING), stack) > 0;
                boolean multishot = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                        registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MULTISHOT), stack) > 0;
                soundify$crossbowShot = new boolean[]{piercing, multishot, projectiles.contains(net.minecraft.world.item.Items.FIREWORK_ROCKET)};
            }
        }
    }

    @Inject(method = "useItem", at = @At("RETURN"))
    private void soundify$afterUse(Player player, net.minecraft.world.InteractionHand hand,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.InteractionResult> cir) {
        if (cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) return;
        // Quick Charge is only audible on an enchanted crossbow.
        var held = player.getItemInHand(hand);
        if (held.is(net.minecraft.world.item.Items.CROSSBOW) && player.isUsingItem()) {
            var registry = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            var enchantment = registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.QUICK_CHARGE);
            if (net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(enchantment, held) > 0)
                SoundifyPlayback.movement("crossbow_quick_charge", 1.0F, 0.65F);
        }
        if (soundify$crossbowShot != null) {
            var shot = soundify$crossbowShot;
            soundify$crossbowShot = null;
            if (shot[2]) com.soundify.sound.CrossbowFireworkTracker.recordShot();
            if (player.isInWater() && !shot[2]) {
                // Underwater arrows use the dedicated Soundify cue.
                int arrows = shot[1] ? 3 : 1;
                for (int i = 0; i < arrows; i++)
                    SoundifyPlayback.movement("arrow_shoot_underwater", 1.0F, 0.65F);
            } else {
                if (shot[0]) SoundifyPlayback.movement("crossbow_piercing", 1.0F, 0.65F);
                if (shot[1]) SoundifyPlayback.movement("crossbow_multishoot", 1.0F, 0.65F);
            }
        }
        if (soundify$hookedEntity) {
            soundify$hookedEntity = false;
            SoundifyPlayback.movement("fishing_hook_entity", 1.0F, 0.65F);
            SoundifyPlayback.movement("fishing_reel_entity", 1.0F, 0.65F);
        }
        var item = soundify$usedItem;
        String cue = item == net.minecraft.world.item.Items.SNOWBALL ? "snowball_throw"
                : item == net.minecraft.world.item.Items.EGG ? "egg_throw"
                : item == net.minecraft.world.item.Items.EXPERIENCE_BOTTLE ? "xp_bottle_throw"
                : item == net.minecraft.world.item.Items.SPLASH_POTION ? "splash_potion_throw"
                : item == net.minecraft.world.item.Items.LINGERING_POTION ? "lingering_potion_throw"
                : item == net.minecraft.world.item.Items.FIREWORK_ROCKET ? "firework_use"
                : item == net.minecraft.world.item.Items.WIND_CHARGE ? "wind_charge_throw"
                : null;
        if (cue != null) SoundifyPlayback.movement(cue, 1.0F, 0.65F);
    }

    @Inject(method = "releaseUsingItem", at = @At("HEAD"))
    private void soundify$releaseUse(Player player, CallbackInfo ci) {
        if (player == null || !player.isUsingItem()) return;
        var item = player.getUseItem().getItem();
        // Short taps do not fire an arrow.
        if (item == net.minecraft.world.item.Items.TRIDENT && player.getTicksUsingItem() >= 10
                && net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                        player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.RIPTIDE), player.getUseItem()) == 0) {
            // Riptide requires wet conditions; do not play a throw cue for a wet riptide launch.
            SoundifyPlayback.movement(player.isInWater() ? "underwater_trident_throw" : "trident_throw", 1.0F, 0.65F);
        }
        if (item == net.minecraft.world.item.Items.BOW && player.getTicksUsingItem() >= 3) {
            if (player.isInWater()) {
                SoundifyPlayback.movement("arrow_shoot_underwater", 1.0F, 0.65F);
            } else {
                var bow = player.getUseItem();
                var registry = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
                boolean power = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                        registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.POWER), bow) > 0;
                boolean flame = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                        registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FLAME), bow) > 0;
                if (power) SoundifyPlayback.movement("bow_power", 1.0F, 0.65F);
                if (flame) SoundifyPlayback.movement("bow_flame", 1.0F, 0.65F);
                if (!power && !flame) SoundifyPlayback.movement("bow_shoot", 1.0F, 0.65F);
            }
        }
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void soundify$attack(Player player, Entity target, CallbackInfo ci) {
        if (player == null || target == null) return;
        ItemStack held = player.getMainHandItem();
        String cue;
        if (held.is(ItemTags.SWORDS)) cue = "sword_swing";
        else if (held.is(ItemTags.AXES)) cue = "axe_swing";
        else if (held.is(net.minecraft.world.item.Items.MACE)) cue = "mace_swing";
        else if (held.is(net.minecraft.world.item.Items.TRIDENT)) cue = "trident_swing";
        else if (held.isEmpty()) cue = "stick_swing";
        else cue = "tool_swing";
        SoundifyPlayback.combat(cue, 1.0F, 0.7F);
        com.soundify.sound.CombatCueTracker.record(target);
    }
}
