package dev.nebula.client.mixin;

import Dev.lyricszymu.render.LivePing;
import net.minecraft.class_156;
import net.minecraft.class_2923;
import net.minecraft.class_8761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_8761.class)
public abstract class PingDebugMonitorMixin {
   @Inject(method = "method_53487", at = @At("HEAD"), require = 0)
   private void lyricszymu$pong(class_2923 packet, CallbackInfo ci) {
      LivePing.record(class_156.method_658() - packet.comp_2201());
   }
}
