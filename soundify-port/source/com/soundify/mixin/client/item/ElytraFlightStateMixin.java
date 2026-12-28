package com.soundify.mixin.client.item;

import com.soundify.feature.item.elytra.ElytraFlightSoundHandler;
import net.minecraft.class_2940;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public class ElytraFlightStateMixin {
   @Inject(
      method = "method_5674",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1144;method_4873(Lnet/minecraft/class_1113;)Lnet/minecraft/class_1140$class_11518;",
         shift = Shift.BEFORE
      )
   )
   private void soundify$playElytraStartSound(class_2940<?> var1, CallbackInfo var2) {
      ElytraFlightSoundHandler.onFallFlyingStarted((class_746)this);
   }
}
