package com.soundify.mixin.client.movement;

import com.soundify.feature.block.BlockSoundTypes;
import net.minecraft.class_1297;
import net.minecraft.class_3414;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_1297.class)
public abstract class EntityBlockStepSoundMixin {
   @ModifyArg(
      method = {"method_5712", "method_49787", "method_51296"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1297;method_5783(Lnet/minecraft/class_3414;FF)V"),
      index = 0
   )
   private class_3414 soundify$blockStepSound(class_3414 var1) {
      class_1297 var2 = (class_1297)this;
      return !var2.method_73183().method_8608() ? var1 : BlockSoundTypes.stepSound(var1, var2.method_5624());
   }
}
