package com.soundify.sound.audio;

public final class UnderwaterFadeState {
   private static boolean targetUnderwater;
   private static volatile float amount;

   public static float amount() { return amount; }
   private static long lastUpdateNanos;
   private static final long FADE_NANOS = 300000000L;

   private UnderwaterFadeState() {
   }

   public static void reset() {
      amount = 0.0F;
      targetUnderwater = false;
      lastUpdateNanos = 0L;
   }

   public static float update(boolean var0, float var1) {
      long var2 = System.nanoTime();
      if (lastUpdateNanos == 0L) {
         lastUpdateNanos = var2;
         targetUnderwater = var0;
         amount = var0 ? 1.0F : 0.0F;
         return amount;
      }

      float var4 = Math.min(1.0F, (float)(var2 - lastUpdateNanos) / (Math.max(0.05F, var1) * 1.0E9F));
      lastUpdateNanos = var2;
      targetUnderwater = var0;
      if (targetUnderwater) {
         amount = Math.min(1.0F, amount + var4);
      } else {
         amount = Math.max(0.0F, amount - var4);
      }

      return amount;
   }

   public static float update(boolean var0) {
      return update(var0, 0.3F);
   }
}
