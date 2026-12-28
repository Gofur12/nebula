package com.soundify.mixin.client.audio;

import com.soundify.sound.replacement.CustomSoundReplacements;
import net.minecraft.class_1144;
import net.minecraft.class_1146;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1144.class)
public abstract class DynamicSoundReplacementMixin {
   @Inject(method = "method_4869(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1146;", at = @At("HEAD"), cancellable = true)
   private void soundify$getDynamicReplacement(class_2960 var1, CallbackInfoReturnable<class_1146> var2) {
      if (CustomSoundReplacements.dynamicLookupMayMatch(var1)) {
         class_1146 var3 = CustomSoundReplacements.dynamicSoundEvents(var1);
         if (var3 != null) {
            var2.setReturnValue(var3);
         }
      }
   }
}
