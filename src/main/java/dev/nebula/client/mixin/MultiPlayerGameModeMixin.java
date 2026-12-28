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
    // Local feedback after a handled inventory click; does not change the click or packet.
    @Inject(method = "handleInventoryMouseClick", at = @At("TAIL"))
    private void nebula$inventoryFeedback(int containerId, int slotId, int button,
            net.minecraft.world.inventory.ClickType clickType, Player player, CallbackInfo ci) {
        if (clickType == net.minecraft.world.inventory.ClickType.THROW) {
            if (dev.nebula.client.config.NebulaConfig.get().soundifyDropFeedback) {
                dev.nebula.client.sound.NebulaSounds.play(
                        dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                return;
            }
        }
        if (!dev.nebula.client.config.NebulaConfig.get().soundifyInventoryFeedback) return;
        dev.nebula.client.sound.NebulaSounds.Kind kind =
                clickType == net.minecraft.world.inventory.ClickType.SWAP
                ? dev.nebula.client.sound.NebulaSounds.Kind.SWITCH
                : dev.nebula.client.sound.NebulaSounds.Kind.CLICK;
        dev.nebula.client.sound.NebulaSounds.play(kind, "nebula_purple");
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void nebula$combatAttack(Player player, Entity target, CallbackInfo ci) {
        if (NebulaPvp.onCriticalAttack(player, target)) {
            ci.cancel();
            return;
        }
        NebulaPvp.onAttackEntity(player, target);
        if (dev.nebula.client.config.NebulaConfig.get().soundifyAttackFeedback) {
            dev.nebula.client.sound.NebulaSounds.play(
                    dev.nebula.client.sound.NebulaSounds.Kind.CLICK, "nebula_purple");
        }
    }
}
