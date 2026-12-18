package dev.nebula.client.mixin;

import net.minecraft.class_634;
import net.minecraft.class_8761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_634.class)
public interface ClientPacketListenerAccessor {
   @Accessor("field_45946")
   class_8761 lyricszymu$pingMonitor();
}
