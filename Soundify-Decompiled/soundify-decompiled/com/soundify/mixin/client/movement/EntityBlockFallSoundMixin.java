package com.soundify.mixin.client.movement;

import com.soundify.feature.block.BlockSoundTypes;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3414;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public abstract class EntityBlockFallSoundMixin {
   @Inject(method = "method_23328", at = @At("HEAD"), cancellable = true)
   private void soundify$playConfiguredBlockFallSound(CallbackInfo var1) {
      class_1309 var2 = (class_1309)this;
      if (var2.method_73183().method_8608() && !var2.method_5701()) {
         class_2338 var3 = class_2338.method_49637(var2.method_23317(), var2.method_23318() - 0.2, var2.method_23321());
         class_2680 var4 = var2.method_73183().method_8320(var3);
         if (!var4.method_26215()) {
            class_3414 var5 = BlockSoundTypes.customFallSound(var4);
            if (var5 != null) {
               class_2498 var6 = var4.method_26231();
               var2.method_5783(var5, var6.method_10597() * 0.5F, var6.method_10599() * 0.75F);
               var1.cancel();
            }
         }
      }
   }
}
