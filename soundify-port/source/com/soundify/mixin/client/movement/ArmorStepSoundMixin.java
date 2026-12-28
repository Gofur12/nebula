package com.soundify.mixin.client.movement;

import com.soundify.feature.movement.ArmorStepSoundHandler;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class ArmorStepSoundMixin {
   @Inject(method = "method_49787", at = @At("TAIL"))
   private void onPlayCombinationStepSounds(class_2680 var1, class_2680 var2, CallbackInfo var3) {
      class_1297 var4 = (class_1297)this;
      if (var4 instanceof class_1309 var5) {
         if (var4.method_73183().method_8608()) {
            ArmorStepSoundHandler.playMovementStepSounds(var5);
         }
      }
   }

   @Inject(method = "method_5712", at = @At("TAIL"))
   private void onPlayStepSound(class_2338 var1, class_2680 var2, CallbackInfo var3) {
      class_1297 var4 = (class_1297)this;
      if (var4 instanceof class_1309 var5) {
         if (var4.method_73183().method_8608()) {
            ArmorStepSoundHandler.playMovementStepSounds(var5);
         }
      }
   }
}
