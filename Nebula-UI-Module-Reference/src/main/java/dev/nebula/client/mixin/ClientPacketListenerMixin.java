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
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void nebula$countLocalTotemPop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null
                && packet.getEntity(mc.level) == mc.player
                && packet.getEventId() == EntityEvent.PROTECTED_FROM_DEATH) {
            NebulaPvp.onAutoLogTotemPop();
            NebulaPvp.onAutoTotemPop();
        }
    }
}
