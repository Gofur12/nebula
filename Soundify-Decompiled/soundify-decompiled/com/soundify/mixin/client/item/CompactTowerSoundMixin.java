package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_636.class)
public class CompactTowerSoundMixin {
   private long pendingTime;
   private class_2338 pendingChestPos = null;

   public CompactTowerSoundMixin() {
      this.pendingTime = 0L;
   }

   @Inject(method = "method_2896", at = @At("RETURN"))
   private void afterInteractBlock(class_746 var1, class_1268 var2, class_3965 var3, CallbackInfoReturnable<class_1269> var4) {
      class_310 var5 = class_310.method_1551();
      if (this.pendingChestPos != null && var5.field_1687 != null) {
         if (System.currentTimeMillis() - this.pendingTime > 100L) {
            this.pendingChestPos = null;
         } else {
            class_2248 var6 = var5.field_1687.method_8320(this.pendingChestPos).method_26204();
            if ((var6 == class_2246.field_10034 || var6 == class_2246.field_10380) && var5.field_1724 != null) {
               SoundPlayback.playOnPlayerConfigured(var5.field_1724, "tower", 0.7F);
            }

            this.pendingChestPos = null;
         }
      }
   }

   @Inject(method = "method_2896", at = @At("HEAD"))
   private void onInteractBlock(class_746 var1, class_1268 var2, class_3965 var3, CallbackInfoReturnable<class_1269> var4) {
      class_310 var5 = class_310.method_1551();
      if (var1 != null && var5.field_1687 != null) {
         class_1799 var6 = var1.method_5998(var2);
         if (!var6.method_7960()) {
            class_2248 var7 = class_2248.method_9503(var6.method_7909());
            if (var7 == class_2246.field_10034 || var7 == class_2246.field_10380) {
               String var8 = var6.method_7964().getString().replaceAll("(?i)§.", "");
               if ("Compact Pop-up Tower".equals(var8)) {
                  class_2338 var9 = var3.method_17777().method_10093(var3.method_17780());
                  if (var5.field_1687.method_8320(var9).method_26215()) {
                     this.pendingChestPos = var9;
                     this.pendingTime = System.currentTimeMillis();
                  }
               }
            }
         }
      }
   }
}
