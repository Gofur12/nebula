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
            case QUICK_MOVE -> "inventory_transfer_in";
            case SWAP -> button == 40 ? "swap_hand" : "swap_slot";
            case QUICK_CRAFT -> "inventory_distribute";
            case PICKUP_ALL -> "inventory_collect";
            case THROW -> "drop_item";
            case PICKUP -> button == 1 ? "inventory_split" : "place_inventory_slot";
            default -> null;
        };
        if (cue != null) com.soundify.sound.SoundifyPlayback.inventory(cue, 1.0F, 0.6F);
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
