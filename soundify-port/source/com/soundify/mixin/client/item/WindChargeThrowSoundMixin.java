package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_9239;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_9239.class)
public class WindChargeThrowSoundMixin {
   @Inject(method = "method_7836", at = @At("HEAD"))
   private void onThrow(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      if (var1.method_8608() && var2 == class_310.method_1551().field_1724) {
         SoundPlayback.playOnPlayerConfigured(var2, "wind_charge_throw", 0.5F);
      }
   }

   @Redirect(
      method = "method_7836",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1937;method_43128(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FF)V"
      )
   )
   private void cancelVanillaSound(
      class_1937 var1, class_1297 var2, double var3, double var5, double var7, class_3414 var9, class_3419 var10, float var11, float var12
   ) {
   }
}
