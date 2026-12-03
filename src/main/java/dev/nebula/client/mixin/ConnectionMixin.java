package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaPacketRuntime;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import io.netty.channel.ChannelFutureListener;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class ConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V",
            at = @At("HEAD"), cancellable = true)
    private void nebulaclient$filterOutgoingPacket(Packet<?> packet, @Nullable ChannelFutureListener listener,
                                                   CallbackInfo ci) {
        if (!NebulaPacketRuntime.onSend(packet)) ci.cancel();
    }
}
