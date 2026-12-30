package com.soundify.feature.item.arrow;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1679;
import net.minecraft.class_310;
import net.minecraft.class_3414;

public final class LocalArrowEntityImpactTracker {
   private static final double MATCH_DISTANCE_SQR = 9.0;
   private static final Queue<LocalArrowEntityImpactTracker.Impact> IMPACTS = new ArrayDeque<>();
   private static final long TTL_MILLIS = 1500L;

   private LocalArrowEntityImpactTracker() {
   }

   public static synchronized void record(class_1665 var0, class_1297 var1) {
      class_310 var2 = class_310.method_1551();
      class_1297 var3 = var0.method_24921();
      if ((var0 instanceof class_1667 || var0 instanceof class_1679)
         && var2.field_1724 != null
         && var3 != null
         && var3.method_5667().equals(var2.field_1724.method_5667())) {
         long var4 = System.currentTimeMillis();
         removeExpired(var4);
         IMPACTS.add(
            new LocalArrowEntityImpactTracker.Impact(
               var4, var0.method_23317(), var0.method_23318(), var0.method_23321(), var1 instanceof class_1657, var0.method_5809()
            )
         );

         while (IMPACTS.size() > 16) {
            IMPACTS.poll();
         }

         SoundifyPerformanceMetrics.recordQueueSize("arrow.entityImpacts", IMPACTS.size());
      }
   }

   private static void removeExpired(long var0) {
      IMPACTS.removeIf(var2 -> var0 - var2.createdMillis > 1500L);
   }

   public static synchronized LocalArrowEntityImpactTracker.Impact consume(class_3414 var0, double var1, double var3, double var5) {
      long var7 = System.currentTimeMillis();
      removeExpired(var7);
      SoundifyPerformanceMetrics.recordQueueSize("arrow.entityImpacts", IMPACTS.size());
      Iterator var9 = IMPACTS.iterator();

      while (var9.hasNext()) {
         LocalArrowEntityImpactTracker.Impact var10 = (LocalArrowEntityImpactTracker.Impact)var9.next();
         if (var10.near(var1, var3, var5)) {
            var9.remove();
            return var10;
         }
      }

      return null;
   }

   public record Impact(long createdMillis, double x, double y, double z, boolean player, boolean onFire) {
      private boolean near(double var1, double var3, double var5) {
         double var7 = this.x - var1;
         double var9 = this.y - var3;
         double var11 = this.z - var5;
         return var7 * var7 + var9 * var9 + var11 * var11 <= 9.0;
      }
   }
}
