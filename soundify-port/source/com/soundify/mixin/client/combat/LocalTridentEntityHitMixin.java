package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1657;
import net.minecraft.class_1685;
import net.minecraft.class_3966;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1685.class)
public class LocalTridentEntityHitMixin {
   @Inject(method = "method_7454", at = @At("HEAD"))
   private void soundify$trackLocalTridentPlayerHit(class_3966 var1, CallbackInfo var2) {
      class_1685 var3 = (class_1685)this;
      if (var3.method_73183().method_8608() && var1.method_17782() instanceof class_1657 var4) {
         CombatSoundHandler.getInstance().onLocalTridentPlayerHit(var3, var4);
      }
   }
}
