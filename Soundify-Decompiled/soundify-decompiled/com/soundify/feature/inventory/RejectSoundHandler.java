package com.soundify.feature.inventory;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1657;
import net.minecraft.class_1706;
import net.minecraft.class_1718;
import net.minecraft.class_1728;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class RejectSoundHandler {
   private static final SoundPitch REJECT_PITCH = new SoundPitch("reject");
   private static final int MERCHANT_RESULT_SLOT = 2;
   private static final SoundPitch ACCEPT_PITCH = new SoundPitch("accept");

   public static void play() {
      play("reject", REJECT_PITCH);
   }

   public static boolean isAnvilRejected(class_1706 var0) {
      class_310 var1 = class_310.method_1551();
      return var1.field_1724 != null
         && !var1.field_1724.method_56992()
         && var0.method_7611(0).method_7681()
         && var0.method_17369() > var1.field_1724.field_7520;
   }

   public static void playAccept() {
      play("accept", ACCEPT_PITCH);
   }

   public static boolean isAnvilAccepted(class_1706 var0) {
      class_310 var1 = class_310.method_1551();
      return var1.field_1724 != null
         && var0.method_7611(2).method_7681()
         && var0.method_17369() > 0
         && (var1.field_1724.method_56992() || var0.method_17369() <= var1.field_1724.field_7520);
   }

   private RejectSoundHandler() {
   }

   public static boolean hasEnabledEnchantmentOption(class_1718 var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 == null) {
         return false;
      }

      class_746 var2 = var1.field_1724;

      for (int var3 = 0; var3 < var0.field_7808.length; var3++) {
         if (isEnchantmentOptionEnabled(var0, var3, var2)) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasVisibleEnchantmentOption(class_1718 var0) {
      for (int var4 : var0.field_7808) {
         if (var4 > 0) {
            return true;
         }
      }

      return false;
   }

   public static boolean isMerchantAutoFillAccepted(class_1728 var0) {
      return var0.method_7611(2).method_7681();
   }

   public static boolean isEnchantmentPending(class_1718 var0) {
      return var0.method_7611(0).method_7681()
         && hasEnchantmentMaterial(var0)
         && var0.method_7611(0).method_7677().method_7923()
         && !hasVisibleEnchantmentOption(var0);
   }

   private static void play(String var0, SoundPitch var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1724 != null && var2.field_1687 != null) {
         SoundPlayback.playUiConfigured(var0, var1.next(var2.field_1687.method_8409()), 0.8F);
      }
   }

   public static boolean isEnchantmentRejected(class_1718 var0) {
      return var0.method_7611(0).method_7681() && hasEnchantmentMaterial(var0) && !isEnchantmentPending(var0) && !hasEnabledEnchantmentOption(var0);
   }

   private static boolean hasEnchantmentMaterial(class_1718 var0) {
      class_310 var1 = class_310.method_1551();
      return var0.method_7611(1).method_7681() || var1.field_1724 != null && var1.field_1724.method_56992();
   }

   public static boolean isMerchantAutoFillRejected(class_1728 var0) {
      return !var0.method_7611(2).method_7681();
   }

   public static boolean isEnchantmentAccepted(class_1718 var0) {
      return var0.method_7611(0).method_7681() && hasEnchantmentMaterial(var0) && hasEnabledEnchantmentOption(var0);
   }

   private static boolean isEnchantmentOptionEnabled(class_1718 var0, int var1, class_1657 var2) {
      int var3 = var0.field_7808[var1];
      return var3 <= 0 ? false : var2.method_56992() || var0.method_7638() >= var1 + 1 && var2.field_7520 >= var3;
   }
}
