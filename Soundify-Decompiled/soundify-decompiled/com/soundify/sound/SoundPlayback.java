package com.soundify.sound;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.replacement.CustomSoundReplacements;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_638;

public final class SoundPlayback {
   public static boolean playOnPlayerConfigured(class_1657 var0, class_3414 var1, float var2, float var3) {
      return playOnEntityConfigured(var0, var1, class_3419.field_15248, var2, var3);
   }

   public static boolean playUi(class_3414 var0, float var1, float var2) {
      return var0 == null ? false : playInstance(class_1109.method_4757(var0, var1, var2));
   }

   public static boolean playLocalConfigured(
      class_638 var0, double var1, double var3, double var5, class_3414 var7, class_3419 var8, float var9, float var10, boolean var11
   ) {
      if (var0 != null && var7 != null) {
         class_310 var12 = class_310.method_1551();
         ConfiguredPitchSoundInstance var13 = new ConfiguredPitchSoundInstance(var7, var8, var9, var10, var0.method_8409(), var1, var3, var5);
         if (var11 && !SoundPlaybackMetadata.isNonDirectional(var7.comp_3319())) {
            double var14 = var12.field_1773.method_19418().method_71156().method_1028(var1, var3, var5);
            if (var14 > 100.0) {
               playInstanceDelayed(var13, (int)(Math.sqrt(var14) / 40.0 * 20.0));
            } else {
               playInstance(var13);
            }

            return true;
         } else {
            playInstance(var13);
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean stopInstance(class_1113 var0) {
      if (var0 == null) {
         return false;
      }

      class_310.method_1551().method_1483().method_4870(var0);
      return true;
   }

   public static boolean playInstance(class_1113 var0) {
      if (var0 == null) {
         return false;
      }

      class_310.method_1551().method_1483().method_4873(var0);
      return true;
   }

   public static float applyConfiguredPitch(String var0, float var1) {
      return SoundifyConfig.get().applyPitchOverride(var0, var1);
   }

   public static boolean playLocalConfigured(class_638 var0, double var1, double var3, double var5, String var7, class_3419 var8, float var9, boolean var10) {
      class_3414 var11 = SoundTriggers.get(var7);
      float var12 = applyConfiguredPitch(SoundTriggers.soundId(var7), 1.0F);
      return playLocalConfigured(var0, var1, var3, var5, var11, var8, var9, var12, var10);
   }

   public static boolean playAtPlayer(class_3414 var0, class_3419 var1, float var2, float var3) {
      class_310 var4 = class_310.method_1551();
      return playAtPlayer(var4, var0, var1, var2, var3);
   }

   public static boolean playAtPlayerConfigured(String var0, class_3419 var1, float var2, float var3) {
      class_310 var4 = class_310.method_1551();
      return playOnEntityConfigured(var4.field_1724, SoundTriggers.get(var0), var1, var2, var3);
   }

   public static boolean playAtPlayer(class_310 var0, class_3414 var1, class_3419 var2, float var3, float var4) {
      return var0 != null && var0.field_1724 != null && var0.field_1687 != null && var1 != null
         ? playInstance(
            new class_1109(
               var1,
               var2,
               var3,
               var4,
               var0.field_1687.method_8409(),
               var0.field_1724.method_23317(),
               var0.field_1724.method_23318(),
               var0.field_1724.method_23321()
            )
         )
         : false;
   }

   public static boolean playUi(String var0, float var1, float var2) {
      return playUi(SoundTriggers.get(var0), var1, var2);
   }

   public static boolean playAtPlayer(String var0, class_3419 var1, float var2, float var3) {
      return playAtPlayer(SoundTriggers.get(var0), var1, var2, var3);
   }

   public static boolean playUiConfigured(String var0, float var1, float var2) {
      return playUiConfigured(SoundTriggers.get(var0), var1, var2);
   }

   private SoundPlayback() {
   }

   public static float applyConfiguredPitch(class_3414 var0, float var1) {
      return var0 != null && var0.comp_3319() != null ? applyConfiguredPitch(CustomSoundReplacements.volumeSoundId(var0.comp_3319()), var1) : var1;
   }

   public static boolean playUiConfigured(class_3414 var0, float var1, float var2) {
      return var0 == null ? false : playInstance(ConfiguredPitchSoundInstance.forConfiguredUi(var0, var1, var2));
   }

   public static boolean playOnPlayer(class_1657 var0, class_3414 var1, float var2, float var3) {
      if (var0 != null && var1 != null) {
         var0.method_5783(var1, var2, var3);
         return true;
      } else {
         return false;
      }
   }

   public static boolean playOnPlayerConfigured(class_1657 var0, String var1, float var2) {
      class_3414 var3 = SoundTriggers.get(var1);
      float var4 = applyConfiguredPitch(SoundTriggers.soundId(var1), 1.0F);
      return playOnPlayerConfigured(var0, var3, var2, var4);
   }

   public static boolean playInstanceDelayed(class_1113 var0, int var1) {
      if (var0 == null) {
         return false;
      }

      class_310.method_1551().method_1483().method_4872(var0, Math.max(0, var1));
      return true;
   }

   public static boolean playOnEntityConfigured(class_1297 var0, class_3414 var1, class_3419 var2, float var3, float var4) {
      return var0 != null && var0.method_73183() instanceof class_638 var5
         ? playLocalConfigured(var5, var0.method_23317(), var0.method_23318(), var0.method_23321(), var1, var2, var3, var4, false)
         : false;
   }
}
