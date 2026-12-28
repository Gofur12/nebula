package com.soundify.feature.bedwars;

import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_638;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import net.minecraft.class_9282;

public final class BedwarsContext {
   private static String normalize(String var0) {
      return var0 == null ? "" : var0.replaceAll("§.", "").toLowerCase();
   }

   private BedwarsContext() {
   }

   public static boolean hasMatchingLeatherArmor(class_1657 var0) {
      class_1799 var1 = var0.method_6118(class_1304.field_6169);
      class_1799 var2 = var0.method_6118(class_1304.field_6174);
      if (!var1.method_7960() && !var2.method_7960()) {
         if (var1.method_7909() == class_1802.field_8267 && var2.method_7909() == class_1802.field_8577) {
            int var3 = class_9282.method_57470(var1, -6265536);
            int var4 = class_9282.method_57470(var2, -6265536);
            return var3 == var4;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean hasBedwarsScoreboard(class_638 var0) {
      if (var0 == null) {
         return false;
      }

      try {
         class_269 var1 = var0.method_8428();
         if (var1 == null) {
            return false;
         }

         class_266 var2 = var1.method_1189(class_8646.field_45157);
         if (var2 == null) {
            return false;
         }

         String var3 = normalize(var2.method_1114().getString());
         if (var3.contains("bed wars") || var3.contains("bedwars") || var3.contains("bed war")) {
            return true;
         }

         for (class_9011 var5 : var1.method_1184(var2)) {
            String var6 = normalize(var5.method_55387().getString());
            if (isBedStatusLine(var6) || var6.contains("final kill")) {
               return true;
            }
         }
      } catch (RuntimeException var7) {
      }

      return false;
   }

   private static boolean isBedStatusLine(String var0) {
      return var0.contains("bed") && (var0.contains("x") || var0.contains("✓") || var0.contains("✗") || var0.contains("❌") || var0.contains("✔"));
   }
}
