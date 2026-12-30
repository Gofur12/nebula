package com.soundify.feature.item.crossbow;

import net.minecraft.class_1297;
import net.minecraft.class_1671;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class FireworkCrossbowSoundTracker {
   private static long shotAtMs;
   private static double blastY;
   private static double blastZ;
   private static final double FIREWORK_ENTITY_DISTANCE_SQR = 64.0;
   private static final long SHOT_TIMEOUT_MS = 12000L;
   private static double blastX;
   private static long blastMarkedAtMs;
   private static final long BLAST_MARK_TIMEOUT_MS = 1000L;

   private static void clearShot() {
      shotAtMs = 0L;
      blastMarkedAtMs = 0L;
   }

   public static void recordLoadingFirework() {
      CrossbowReadySoundTracker.recordFireworkLoad();
   }

   private static boolean matchesMarkedExplosion(long var0, double var2, double var4, double var6) {
      if (var0 - blastMarkedAtMs > 1000L) {
         return false;
      }

      double var8 = blastX - var2;
      double var10 = blastY - var4;
      double var12 = blastZ - var6;
      return var8 * var8 + var10 * var10 + var12 * var12 <= 64.0;
   }

   private FireworkCrossbowSoundTracker() {
   }

   public static boolean matchesRecentLocalShot(class_1671 var0) {
      if (!var0.method_7477()) {
         return false;
      }

      class_310 var1 = class_310.method_1551();
      class_1297 var2 = var0.method_24921();
      return var1.field_1724 != null && var2 != null && var2.method_5667().equals(var1.field_1724.method_5667())
         ? true
         : System.currentTimeMillis() - shotAtMs <= 12000L;
   }

   public static void recordFireworkShot() {
      shotAtMs = System.currentTimeMillis();
   }

   public static boolean consumeFireworkBlast(class_310 var0, double var1, double var3, double var5) {
      class_746 var7 = var0.field_1724;
      long var8 = System.currentTimeMillis();
      if (var0.field_1687 == null || var7 == null || var8 - shotAtMs > 12000L) {
         return false;
      }

      if (!matchesMarkedExplosion(var8, var1, var3, var5) && !hasMatchingFireworkEntity(var0, var1, var3, var5)) {
         return false;
      }

      clearShot();
      return true;
   }

   private static boolean hasMatchingFireworkEntity(class_310 var0, double var1, double var3, double var5) {
      class_238 var7 = new class_238(var1 - 8.0, var3 - 8.0, var5 - 8.0, var1 + 8.0, var3 + 8.0, var5 + 8.0);

      for (class_1297 var9 : var0.field_1687.method_8333((class_1297)null, var7, var0x -> var0x instanceof class_1671)) {
         if (var9 instanceof class_1671 var10 && matchesRecentLocalShot(var10)) {
            double var11 = var10.method_23317() - var1;
            double var13 = var10.method_23318() - var3;
            double var15 = var10.method_23321() - var5;
            if (var11 * var11 + var13 * var13 + var15 * var15 <= 64.0) {
               return true;
            }
         }
      }

      return false;
   }

   public static void markFireworkExplosion(class_1671 var0) {
      if (var0.method_73183().method_8608() && matchesRecentLocalShot(var0)) {
         blastMarkedAtMs = System.currentTimeMillis();
         blastX = var0.method_23317();
         blastY = var0.method_23318();
         blastZ = var0.method_23321();
      }
   }
}
