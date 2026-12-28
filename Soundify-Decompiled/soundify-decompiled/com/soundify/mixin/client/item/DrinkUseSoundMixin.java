package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1812;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1792.class)
public class DrinkUseSoundMixin {
   @Inject(method = "method_7861", at = @At("HEAD"))
   private void onDrinkFinish(class_1799 var1, class_1937 var2, class_1309 var3, CallbackInfoReturnable<class_1799> var4) {
      if (var2.method_8608() && var3 == class_310.method_1551().field_1724) {
         class_1792 var5 = (class_1792)this;
         String var6 = var5.method_7876();
         if (var5 instanceof class_1812 || var6.contains("milk_bucket") || var6.contains("ominous_bottle")) {
            var3.method_5783(SoundTriggers.get("drink_finish"), 1.0F, 1.0F);
         }
      }
   }

   @Inject(method = "method_7836", at = @At("RETURN"))
   private void onDrinkStart(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<Object> var4) {
      if (var1.method_8608() && var2 == class_310.method_1551().field_1724) {
         class_1792 var5 = (class_1792)this;
         String var6 = var5.method_7876();
         if ((var5 instanceof class_1812 || var6.contains("ominous_bottle") || var6.contains("honey_bottle")) && var2.method_6115()) {
            SoundPlayback.playOnPlayerConfigured(var2, "potion_open", 1.0F);
         }
      }
   }
}
