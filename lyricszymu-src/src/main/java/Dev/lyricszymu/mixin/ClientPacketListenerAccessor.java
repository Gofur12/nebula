package Dev.lyricszymu.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PingDebugMonitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientPacketListener.class})
public interface ClientPacketListenerAccessor {
   @Accessor("field_45946")
   PingDebugMonitor lyricszymu$pingMonitor();
}
