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
    /** Keep Nebula's outline white instead of inheriting team colors. */
    @Inject(method = "getTeamColor", at = @At("RETURN"), cancellable = true)
    private void nebula$whiteOutline(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && self.level() == mc.level
                && (NebulaFeatureRuntime.enabled("character_outline") || NebulaFeatureRuntime.enabled("entity_highlight"))) {
            cir.setReturnValue(0xFFFFFF);
        }
    }

    @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
    private void nebula$highlightCrosshairTarget(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options == null) return;
        Entity self = (Entity) (Object) this;
        // Reuse the vanilla entity outline pass; no additional render pass or world changes.
        // The local player is included in third person, where the vanilla renderer draws it.
        if (NebulaFeatureRuntime.enabled("character_outline")
                && self instanceof Player && self.level() == mc.level && self.isAlive()) {
            cir.setReturnValue(true);
            return;
        }
        // Outline tracked world entities, not every terrain block.
        if (NebulaFeatureRuntime.enabled("entity_highlight")
                && self.level() == mc.level && self.isAlive()
                && !(self instanceof Player)) {
            int chunks = Math.max(2, Math.min(32, mc.options.renderDistance().get()));
            double distance = chunks * 16.0;
            if (mc.player.distanceToSqr(self) <= distance * distance) {
                cir.setReturnValue(true);
                return;
            }
        }
        if (self instanceof Player other && other != mc.player
                && other.level() == mc.level && other.isAlive() && !other.isSpectator()
                && NebulaFeatureRuntime.enabled("esp_player")) {
            // Use the live client render-distance setting as the hard ESP boundary.
            // This only outlines players already tracked by the client; it never loads chunks.
            int renderChunks = Math.max(2, Math.min(32, mc.options.renderDistance().get()));
            double maxDistance = renderChunks * 16.0;
            if (mc.player.distanceToSqr(other) <= maxDistance * maxDistance) {
                cir.setReturnValue(true);
                return;
            }
        }
        // Item/entity ESP covers all currently tracked entities inside render distance,
        // not only the entity under the crosshair. No chunk requests or server-side changes.
        if (self.level() != mc.level || !self.isAlive()) return;
        int renderChunks = Math.max(2, Math.min(32, mc.options.renderDistance().get()));
        double maxDistance = renderChunks * 16.0;
        if (mc.player.distanceToSqr(self) > maxDistance * maxDistance) return;

        if (self instanceof ItemEntity && NebulaFeatureRuntime.enabled("item_highlight")) {
            cir.setReturnValue(true);
        } else if (!(self instanceof ItemEntity) && !(self instanceof Player)
                && NebulaFeatureRuntime.enabled("entity_highlight")) {
            cir.setReturnValue(true);
        }
    }
}
