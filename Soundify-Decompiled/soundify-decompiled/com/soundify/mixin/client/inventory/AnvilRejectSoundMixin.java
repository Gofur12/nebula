package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.RejectSoundHandler;
import net.minecraft.class_11909;
import net.minecraft.class_1706;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_310;
import net.minecraft.class_465;
import net.minecraft.class_471;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_465.class)
public class AnvilRejectSoundMixin {
   @Inject(method = "method_2383(Lnet/minecraft/class_1735;IILnet/minecraft/class_1713;)V", at = @At("HEAD"))
   private void soundify$playRejectForAnvilResult(class_1735 var1, int var2, class_11909 var3, class_1713 var4, CallbackInfo var5) {
      class_465 var6 = (class_465)this;
      if (this instanceof class_471 && var6.method_17577() instanceof class_1706 var8) {
         if ((var2 == 2 || var1 != null && var1.field_7874 == 2) && this.soundify$isResultPickup(var4)) {
            class_746 var9 = class_310.method_1551().field_1724;
            if (var9 != null && RejectSoundHandler.isAnvilRejected(var8)) {
               RejectSoundHandler.play();
            }
         }
      }
   }

   private boolean soundify$isResultPickup(class_1713 var1) {
      return var1 == class_1713.field_7790 || var1 == class_1713.field_7794;
   }
}
