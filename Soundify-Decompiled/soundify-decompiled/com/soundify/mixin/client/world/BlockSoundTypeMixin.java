package com.soundify.mixin.client.world;

import com.soundify.feature.block.BlockSoundTypes;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4970.class_4971;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4971.class)
public class BlockSoundTypeMixin {
   @Inject(method = "method_26231", at = @At("HEAD"), cancellable = true)
   private void soundify$useCustomBlockSoundType(CallbackInfoReturnable<class_2498> var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.method_18854()) {
         class_2498 var3 = BlockSoundTypes.forState((class_2680)this);
         if (var3 != null) {
            var1.setReturnValue(var3);
         }
      }
   }
}
