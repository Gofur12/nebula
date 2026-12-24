package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaPacketRuntime;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

@Mixin(Connection.class)
public abstract class ConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V",
            at = @At("HEAD"), cancellable = true)
    private void nebulaclient$onSend(Packet<?> packet, @Nullable ChannelFutureListener listener, CallbackInfo ci) {
        if (!NebulaPacketRuntime.onSend(packet, (Connection) (Object) this)) ci.cancel();
    }

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/Connection;genericsFtw(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;)V",
                    shift = At.Shift.BEFORE), cancellable = true)
    private void nebulaclient$onReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ClientboundBundlePacket bundle) {
            @SuppressWarnings({"rawtypes", "unchecked"})
            Iterator<Packet<? super ClientGamePacketListener>> it = (Iterator) bundle.subPackets().iterator();
            while (it.hasNext()) {
                if (!NebulaPacketRuntime.onReceive(it.next(), (Connection) (Object) this)) it.remove();
            }
        } else if (!NebulaPacketRuntime.onReceive(packet, (Connection) (Object) this)) {
            ci.cancel();
        }
    }
}
