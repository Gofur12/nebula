package com.soundify.feature.combat;

final class ProjectileKillTracker {
   private static final int UNKNOWN_TARGET_ID = -1;

   static boolean matches(int var0, int var1, boolean var2) {
      return var2 && (var0 == -1 || var0 == var1);
   }

   static boolean belongsToResolvedTarget(int var0, int var1, int var2, int var3) {
      return var1 == var2 && (var0 == var3 || var0 == -1);
   }

   static boolean requiresProximity(int var0) {
      return var0 == -1;
   }

   private ProjectileKillTracker() {
   }

   static boolean isSupersededByDamage(int var0, int var1, int var2, int var3, boolean var4) {
      return var0 != var2 && (var1 == var3 || var1 == -1 && var4);
   }

   static boolean supersessionBlocksImpact(boolean var0) {
      return !var0;
   }

   static boolean belongsToProjectile(int var0, int var1) {
      return var0 == var1;
   }
}
