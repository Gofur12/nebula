package com.soundify.mixin.client.combat;

import com.soundify.feature.item.crossbow.FireworkCrossbowSoundTracker;
import net.minecraft.class_1671;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1671.class)
public class FireworkRocketExplosionMarkerMixin {
   @Inject(method = "method_5711", at = @At("HEAD"))
   private void soundify$markCrossbowFireworkExplosion(byte var1, CallbackInfo var2) {
      if (var1 == 17) {
         FireworkCrossbowSoundTracker.markFireworkExplosion((class_1671)this);
      }
   }
}
