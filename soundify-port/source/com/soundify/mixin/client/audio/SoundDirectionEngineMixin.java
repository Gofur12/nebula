package com.soundify.mixin.client.audio;

import com.soundify.sound.DirectionalSoundInstance;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import net.minecraft.class_1140.class_11518;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1140.class)
public abstract class SoundDirectionEngineMixin {
   @Inject(method = "method_4854(Lnet/minecraft/class_1113;)Lnet/minecraft/class_1140$class_11518;", at = @At("HEAD"))
   private void soundify$applyDirection(class_1113 var1, CallbackInfoReturnable<class_11518> var2) {
      if (var1 instanceof DirectionalSoundInstance var3) {
         var3.soundify$applyDirection();
      }
   }
}
