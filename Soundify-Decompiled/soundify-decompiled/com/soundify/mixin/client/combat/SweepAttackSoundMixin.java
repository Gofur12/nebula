package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_4002;
import net.minecraft.class_638;
import net.minecraft.class_645;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_645.class)
public class SweepAttackSoundMixin {
   @Unique
   private static final double soundify$MIN_SWEEP_LOOK_DOT = 0.15;
   @Unique
   private static final double soundify$MAX_SWEEP_OWNER_DISTANCE_SQ = 9.0;
   @Unique
   private static final SoundPitch soundify$sweepPitch = new SoundPitch("sweep_attack");

   @Inject(method = "<init>", at = @At("RETURN"), cancellable = false)
   private void onSweepParticleCreated(class_638 var1, double var2, double var4, double var6, double var8, class_4002 var10, CallbackInfo var11) {
      try {
         class_310 var12 = class_310.method_1551();
         if (var12.field_1724 != null && var1 != null) {
            class_742 var13 = soundify$findSweepOwner(var1, var2, var4, var6);
            if (var13 != null && var13.method_6047().method_31574(class_1802.field_8091)) {
               return;
            }

            double var14 = var12.field_1724.method_5649(var2, var4, var6);
            var14 = Math.sqrt(var14);
            float var16 = 16.0F;
            float var17 = 0.8F;
            float var18 = var17 * Math.max(0.1F, 1.0F - (float)(var14 / var16));
            float var19 = soundify$sweepPitch.next(var1.method_8409());
            SoundPlayback.playLocalConfigured(var1, var2, var4, var6, SoundTriggers.get("sweep_attack"), class_3419.field_15248, var18, var19, false);
         }
      } catch (Exception var20) {
      }
   }

   @Unique
   private static class_742 soundify$findSweepOwner(class_638 var0, double var1, double var3, double var5) {
      class_742 var7 = null;
      double var8 = 9.0;

      for (class_742 var11 : var0.method_18456()) {
         double var12 = var11.method_5649(var1, var3, var5);
         if (!(var12 > var8)) {
            class_243 var14 = var11.method_5720();
            double var15 = var1 - var11.method_23317();
            double var17 = var5 - var11.method_23321();
            double var19 = Math.sqrt(var15 * var15 + var17 * var17);
            if (var19 > 0.001) {
               double var21 = var15 / var19 * var14.field_1352 + var17 / var19 * var14.field_1350;
               if (var21 < 0.15) {
                  continue;
               }
            }

            var7 = var11;
            var8 = var12;
         }
      }

      return var7;
   }
}
