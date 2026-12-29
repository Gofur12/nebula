package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaPvp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    /** Removal is a client-visible proxy for a thrown projectile ending. */
    @Inject(method = "handleRemoveEntities", at = @At("HEAD"), require = 0)
    private void soundify$projectileRemoved(net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level == null || mc.player == null) return;
        for (int id : packet.getEntityIds()) {
            var entity = mc.level.getEntity(id);
            if (!(entity instanceof net.minecraft.world.entity.projectile.Projectile projectile)
                    || projectile.getOwner() != mc.player) continue;
            String cue = entity instanceof net.minecraft.world.entity.projectile.Snowball ? "snowball_break"
                    : entity instanceof net.minecraft.world.entity.projectile.ThrownEgg ? "egg_break"
                    : entity instanceof net.minecraft.world.entity.projectile.ThrownEnderpearl ? "pearl_break"
                    : entity instanceof net.minecraft.world.entity.projectile.ThrownTrident ? "trident_impact"
                    : null;
            if (cue != null) com.soundify.sound.SoundifyPlayback.movement(cue, 1.0F, 0.65F);
        }
    }

    /** A returning loyalty trident is collected through the item-pickup packet. */
    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"), require = 0)
    private void soundify$tridentReturned(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level == null || mc.player == null
                || packet.getPlayerId() != mc.player.getId()) return;
        var entity = mc.level.getEntity(packet.getItemId());
        if (entity instanceof net.minecraft.world.entity.projectile.ThrownTrident trident
                && trident.getOwner() == mc.player && trident.isNoPhysics()) {
            com.soundify.sound.SoundifyPlayback.movement("trident_return", 1.0F, 0.8F);
        }
    }

    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void nebula$countLocalTotemPop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread() && mc.player != null && mc.level != null
                && packet.getEventId() == 31
                && packet.getEntity(mc.level) instanceof net.minecraft.world.entity.projectile.FishingHook hook
                && hook.getOwner() == mc.player) {
            com.soundify.sound.SoundifyPlayback.movement("fishing_reel_entity", 1.0F, 0.8F);
        }
        if (mc.player != null && mc.level != null
                && packet.getEntity(mc.level) == mc.player
                && packet.getEventId() == EntityEvent.PROTECTED_FROM_DEATH) {
            NebulaPvp.onAutoLogTotemPop();
            NebulaPvp.onAutoTotemPop();
        }
    }
}
