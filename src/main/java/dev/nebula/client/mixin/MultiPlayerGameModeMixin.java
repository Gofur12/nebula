package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaPvp;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void nebula$combatAttack(Player player, Entity target, CallbackInfo ci) {
        if (NebulaPvp.onCriticalAttack(player, target)) {
            ci.cancel();
            return;
        }
        NebulaPvp.onAttackEntity(player, target);

    }

    /** Play the inventory cue for the actual dispatched slot action, including touch input. */
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), require = 0)
    private void nebula$soundifySlot(int containerId, int slotId, int button,
            net.minecraft.world.inventory.ClickType type, Player player, CallbackInfo ci) {
        if (player == null || slotId < 0 || type == null) return;
        var client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.player != player) return;
        String cue = switch (type) {
            case QUICK_MOVE -> "inventory_transfer_out";
            case SWAP -> "swap_slot";
            case QUICK_CRAFT -> "inventory_distribute";
            case PICKUP_ALL -> "inventory_collect";
            case THROW -> "drop_item";
            case PICKUP -> button == 1 ? "inventory_split" : "place_inventory_slot";
            default -> null;
        };
        if (cue != null) com.soundify.sound.SoundifyPlayback.inventory(cue, 1.0F, 0.65F);
    }
}
