package com.soundify.mixin.client.world;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_638.class)
public class EntityHitSoundReplacementMixin {
   @Unique
   private static final double ENTITY_LOOKUP_RADIUS = 1.5;
   @Unique
   private boolean soundify$isPlayingReplacement = false;
   @Unique
   private static final Logger LOGGER = LoggerFactory.getLogger("EntityHitSoundReplacementMixin");

   @Inject(method = "method_8465(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_6880;Lnet/minecraft/class_3419;FFJ)V", at = @At("HEAD"), cancellable = true)
   private void onPlaySound(
      class_1297 var1,
      double var2,
      double var4,
      double var6,
      class_6880<class_3414> var8,
      class_3419 var9,
      float var10,
      float var11,
      long var12,
      CallbackInfo var14
   ) {
      if (!this.soundify$isPlayingReplacement) {
         if (var8 != null && var8.comp_349() != null) {
            String var15 = ((class_3414)var8.comp_349()).comp_3319().toString();
            if (isCombatSound(var15)) {
               if (var1 != null) {
                  CombatSoundHandler.getInstance().onEntityHurtSound(var1.method_5628(), var15);
               } else {
                  class_310 var16 = class_310.method_1551();
                  if (var16.field_1687 != null) {
                     class_238 var17 = new class_238(var2 - 1.5, var4 - 1.5, var6 - 1.5, var2 + 1.5, var4 + 1.5, var6 + 1.5);
                     class_1297 var18 = null;
                     double var19 = 2.25;
                     long var21 = SoundifyPerformanceMetrics.startTimer();

                     try {
                        for (class_1297 var24 : var16.field_1687.method_8335(null, var17)) {
                           double var25 = var24.method_23317() - var2;
                           double var27 = var24.method_23318() - var4;
                           double var29 = var24.method_23321() - var6;
                           double var31 = var25 * var25 + var27 * var27 + var29 * var29;
                           if (var31 < var19) {
                              var19 = var31;
                              var18 = var24;
                           }
                        }
                     } finally {
                        SoundifyPerformanceMetrics.recordEntityLookup(var21);
                     }

                     if (var18 != null) {
                        CombatSoundHandler.getInstance().onEntityHurtSound(var18.method_5628(), var15);
                     }
                  }
               }
            }
         }
      }
   }

   @Unique
   private static boolean containsIgnoreCase(String var0, String var1) {
      int var2 = var1.length();
      int var3 = var0.length() - var2;

      for (int var4 = 0; var4 <= var3; var4++) {
         if (var0.regionMatches(true, var4, var1, 0, var2)) {
            return true;
         }
      }

      return false;
   }

   @Inject(
      method = "method_8449(Lnet/minecraft/class_1297;Lnet/minecraft/class_1297;Lnet/minecraft/class_6880;Lnet/minecraft/class_3419;FFJ)V",
      at = @At("HEAD")
   )
   private void onPlaySoundFromEntity(
      class_1297 var1, class_1297 var2, class_6880<class_3414> var3, class_3419 var4, float var5, float var6, long var7, CallbackInfo var9
   ) {
      if (var3 != null && var3.comp_349() != null && var2 != null) {
         String var10 = ((class_3414)var3.comp_349()).comp_3319().toString();
         if (isCombatSound(var10)) {
            CombatSoundHandler.getInstance().onEntityHurtSound(var2.method_5628(), var10);
         }
      }
   }

   @Unique
   private static boolean isCombatSound(String var0) {
      return var0 != null && !var0.isEmpty() ? containsIgnoreCase(var0, "hurt") || containsIgnoreCase(var0, "hit") || containsIgnoreCase(var0, "death") : false;
   }
}
