package com.soundify.feature.gui;

public final class CreativeTabSoundState {
   private static boolean pendingReleaseSound = false;
   private static boolean mouseDownInCreative = false;

   public static boolean isMouseDownInCreative() {
      return mouseDownInCreative;
   }

   public static boolean consumePendingReleaseSound() {
      boolean var0 = pendingReleaseSound;
      pendingReleaseSound = false;
      return var0;
   }

   private CreativeTabSoundState() {
   }

   public static void markPendingReleaseSound() {
      pendingReleaseSound = true;
   }

   public static void clearMouseDown() {
      mouseDownInCreative = false;
   }

   public static void setMouseDownInCreative(boolean var0) {
      mouseDownInCreative = var0;
   }
}
