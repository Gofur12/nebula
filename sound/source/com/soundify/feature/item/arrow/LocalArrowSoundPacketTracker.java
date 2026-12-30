package com.soundify.feature.item.arrow;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import net.minecraft.class_3414;

public final class LocalArrowSoundPacketTracker {
   private static final int MAX_RECENT_SOUNDS = 16;
   private static final Queue<LocalArrowSoundPacketTracker.Sound> recentSounds = new ArrayDeque<>();
   private static final long LOCAL_SHOT_TTL_MILLIS = 750L;
   private static final long SOUND_TTL_MILLIS = 1500L;
   private static final double LOCAL_SHOT_MATCH_DISTANCE_SQR = 1.0;
   private static final double SOUND_MATCH_DISTANCE_SQR = 9.0;

   private static void removeExpired(long var0) {
      recentSounds.removeIf(var2 -> var2.isExpired(var0));
   }

   public static void record(class_3414 var0, double var1, double var3, double var5) {
      record(var0, 1, var1, var3, var5, 1500L, 9.0);
   }

   private LocalArrowSoundPacketTracker() {
   }

   private static synchronized void record(class_3414 var0, int var1, double var2, double var4, double var6, long var8, double var10) {
      if (var1 > 0) {
         long var12 = System.currentTimeMillis();
         removeExpired(var12);
         recentSounds.add(new LocalArrowSoundPacketTracker.Sound(var12, var8, var0, var1, var10, var2, var4, var6));

         while (recentSounds.size() > 16) {
            recentSounds.poll();
         }

         SoundifyPerformanceMetrics.recordQueueSize("arrow.recentSoundPackets", recentSounds.size());
      }
   }

   public static void recordLocalShot(class_3414 var0, int var1, double var2, double var4, double var6) {
      record(var0, var1, var2, var4, var6, 750L, 1.0);
   }

   public static synchronized boolean consumeIfRecent(class_3414 var0, double var1, double var3, double var5) {
      long var7 = System.currentTimeMillis();
      removeExpired(var7);
      SoundifyPerformanceMetrics.recordQueueSize("arrow.recentSoundPackets", recentSounds.size());
      Iterator var9 = recentSounds.iterator();

      while (var9.hasNext()) {
         LocalArrowSoundPacketTracker.Sound var10 = (LocalArrowSoundPacketTracker.Sound)var9.next();
         if (!var10.isExpired(var7) && var10.originalSound == var0 && var10.isNear(var1, var3, var5)) {
            if (--var10.remainingCount == 0) {
               var9.remove();
            }

            return true;
         }
      }

      return false;
   }

   private static final class Sound {
      private final double y;
      private final long ttlMillis;
      private final double x;
      private int remainingCount;
      private final class_3414 originalSound;
      private final long createdMillis;
      private final double z;
      private final double matchDistanceSqr;

      private Sound(long var1, long var3, class_3414 var5, int var6, double var7, double var9, double var11, double var13) {
         this.createdMillis = var1;
         this.ttlMillis = var3;
         this.originalSound = var5;
         this.remainingCount = var6;
         this.matchDistanceSqr = var7;
         this.x = var9;
         this.y = var11;
         this.z = var13;
      }

      private boolean isExpired(long var1) {
         return var1 - this.createdMillis > this.ttlMillis;
      }

      private boolean isNear(double var1, double var3, double var5) {
         double var7 = this.x - var1;
         double var9 = this.y - var3;
         double var11 = this.z - var5;
         return var7 * var7 + var9 * var9 + var11 * var11 <= this.matchDistanceSqr;
      }
   }
}
