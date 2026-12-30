package com.soundify.feature.combat;

import net.minecraft.class_1297;

final class ProjectileImpactTracker {
   private ProjectileImpactTracker() {
   }

   static final class State {
      int projectileId;
      long time;
      static final int UNKNOWN_TARGET_ID = -1;
      double x;
      double y;
      double z;
      boolean targetDamageConfirmed;
      int targetEntityId;

      double distanceToSqr(class_1297 var1) {
         double var2 = var1.method_23317() - this.x;
         double var4 = var1.method_23318() - this.y;
         double var6 = var1.method_23321() - this.z;
         return var2 * var2 + var4 * var4 + var6 * var6;
      }

      double distanceToSqr(DeathConfirmationTracker.State var1) {
         double var2 = var1.x - this.x;
         double var4 = var1.y - this.y;
         double var6 = var1.z - this.z;
         return var2 * var2 + var4 * var4 + var6 * var6;
      }

      State(int var1, int var2, boolean var3, long var4, double var6, double var8, double var10) {
         this.projectileId = var1;
         this.targetEntityId = var2;
         this.targetDamageConfirmed = var3;
         this.time = var4;
         this.x = var6;
         this.y = var8;
         this.z = var10;
      }
   }
}
