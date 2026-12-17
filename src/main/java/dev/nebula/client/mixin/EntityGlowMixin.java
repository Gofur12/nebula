package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds a local outline to the entity/item currently selected by the vanilla crosshair. */
@Mixin(Entity.class)
public abstract class EntityGlowMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
    private void nebula$highlightCrosshairTarget(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Entity self = (Entity) (Object) this;
        if (self instanceof Player other && other != mc.player && other.isAlive()
                && !other.isSpectator() && NebulaFeatureRuntime.enabled("esp_player")) {
            // Match the player's configured render distance. This only affects
            // entities already tracked by the client and does not request new chunks.
            double maxDistance = Math.max(2, mc.options.renderDistance().get()) * 16.0;
            if (mc.player.distanceToSqr(other) <= maxDistance * maxDistance) {
                cir.setReturnValue(true);
                return;
            }
        }
        if (!(mc.hitResult instanceof EntityHitResult hit) || hit.getEntity() != self) return;
        if (self instanceof ItemEntity && NebulaFeatureRuntime.enabled("item_highlight")) {
            cir.setReturnValue(true);
        } else if (!(self instanceof ItemEntity) && NebulaFeatureRuntime.enabled("entity_highlight")) {
            cir.setReturnValue(true);
        }
    }
}
