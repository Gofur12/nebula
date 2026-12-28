package com.soundify.feature.bedwars;

import net.minecraft.class_638;
import net.minecraft.class_746;

public final class BedwarsSoundConditions {
   private static final long BEDWARS_CHECK_INTERVAL_MS = 2000L;
   private static long lastBedwarsCheck;
   private static boolean cachedIsBedwars;

   public static boolean isBedwars(class_638 var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - lastBedwarsCheck < 2000L) {
         return cachedIsBedwars;
      }

      lastBedwarsCheck = var1;
      cachedIsBedwars = BedwarsContext.hasBedwarsScoreboard(var0);
      return cachedIsBedwars;
   }

   private BedwarsSoundConditions() {
   }

   public static boolean canPlayBedwarsSounds(class_746 var0, class_638 var1) {
      return var0 != null && isBedwars(var1) && BedwarsContext.hasMatchingLeatherArmor(var0);
   }
}
