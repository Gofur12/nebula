package com.soundify.mixin.client.gui;

import com.soundify.feature.inventory.RejectSoundHandler;
import net.minecraft.class_1728;
import net.minecraft.class_492;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_492.class)
public class MerchantRejectSoundMixin {
   @Inject(method = "method_2496", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1728;method_20215(I)V", shift = Shift.AFTER))
   private void soundify$playRejectWhenTradeCannotAutoFill(CallbackInfo var1) {
      class_492 var2 = (class_492)this;
      class_1728 var3 = (class_1728)var2.method_17577();
      if (RejectSoundHandler.isMerchantAutoFillAccepted(var3)) {
         RejectSoundHandler.playAccept();
      } else if (RejectSoundHandler.isMerchantAutoFillRejected(var3)) {
         RejectSoundHandler.play();
      }
   }
}
