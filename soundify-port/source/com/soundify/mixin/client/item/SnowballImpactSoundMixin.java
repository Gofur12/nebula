package com.soundify.mixin.client.item;

import com.soundify.feature.item.projectile.ProjectileImpactSoundHandler;
import net.minecraft.class_1680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1680.class)
public class SnowballImpactSoundMixin {
   @Inject(method = "method_5711", at = @At("HEAD"))
   private void soundify$playSnowballImpactSound(byte var1, CallbackInfo var2) {
      if (var1 == 3) {
         class_1680 var3 = (class_1680)this;
         ProjectileImpactSoundHandler.onSnowballEntityEvent(var3);
      }
   }
}
