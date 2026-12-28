package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2378;
import net.minecraft.class_310;
import net.minecraft.class_7924;
import net.minecraft.class_6880.class_6883;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1764.class)
public class QuickChargeCrossbowSoundMixin {
   @Inject(method = "method_7836", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_6019(Lnet/minecraft/class_1268;)V"))
   private void soundify$playQuickChargeSound(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      try {
         if (var1 == null || !var1.method_8608() || var2 != class_310.method_1551().field_1724) {
            return;
         }

         class_1799 var5 = var2.method_5998(var3);
         class_2378 var6 = var1.method_30349().method_30530(class_7924.field_41265);
         class_6883 var7 = var6.method_46747(class_1893.field_9098);
         int var8 = var5.method_58657().method_57536(var7);
         if (var8 > 0) {
            SoundPlayback.playOnPlayerConfigured(var2, "crossbow_quick_charge", 0.65F);
         }
      } catch (Throwable var9) {
      }
   }
}
