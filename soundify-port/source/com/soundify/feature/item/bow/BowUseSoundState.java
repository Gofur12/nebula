package com.soundify.feature.item.bow;

public final class BowUseSoundState {
   private static long hotbarSwapCancelTime = 0L;
   private static final long HOTBAR_SWAP_CANCEL_WINDOW_MS = 500L;

   private BowUseSoundState() {
   }

   public static boolean consumeRecentHotbarSwapCancel() {
      if (hotbarSwapCancelTime == 0L) {
         return false;
      }

      long var0 = System.currentTimeMillis() - hotbarSwapCancelTime;
      hotbarSwapCancelTime = 0L;
      return var0 >= 0L && var0 <= 500L;
   }

   public static void markHotbarSwapCancel() {
      hotbarSwapCancelTime = System.currentTimeMillis();
   }
}
