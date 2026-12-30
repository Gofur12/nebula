package com.soundify.feature.combat;

import net.minecraft.class_1297;
import net.minecraft.class_1657;

final class DeathConfirmationTracker {
   private DeathConfirmationTracker() {
   }

   static final class State {
      long time;
      double y;
      boolean targetWasPlayer;
      double z;
      int entityId;
      double x;

      State(long var1, class_1297 var3) {
         this.time = var1;
         this.entityId = var3.method_5628();
         this.targetWasPlayer = var3 instanceof class_1657;
         this.x = var3.method_23317();
         this.y = var3.method_23318();
         this.z = var3.method_23321();
      }
   }
}
