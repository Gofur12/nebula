package Dev.lyricszymu.perf;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import net.minecraft.class_310;

public final class AutoPerf {
   public static final int MAX = 6;
   private static int level;
   private static int lastFps;
   private static int lowTicks;
   private static int okTicks;
   private static int relaxTicks;
   private static int badLevel = -1;
   private static long lastCheck;
   private static long badUntil;
   private static long raisedAt;
   private static long frameStart;
   private static double modMs;
   private static double frameAcc;

   private AutoPerf() {
   }

   public static int level() {
      return ConfigManager.get().autoPerf ? level : 0;
   }

   public static int fps() {
      return lastFps;
   }

   public static double modMs() {
      return modMs;
   }

   public static int quality() {
      int var0 = Math.max(0, Math.min(2, ConfigManager.get().quality));
      int var1 = level();
      return var1 >= 2 ? 0 : (var1 >= 1 ? Math.min(var0, 1) : var0);
   }

   public static boolean allow(int var0) {
      return level() < var0;
   }

   public static int target() {
      LZConfig var0 = ConfigManager.get();
      int var1 = var0.targetFps <= 0 ? 60 : var0.targetFps;

      try {
         class_310 var3 = class_310.method_1551();
         if ((Boolean)var3.field_1690.method_42433().method_41753()) {
            var1 = Math.min(var1, 57);
         }

         int var2;
         if ((var2 = (Integer)var3.field_1690.method_42524().method_41753()) > 0 && var2 < 260) {
            var1 = Math.min(var1, var2 - 3);
         }
      } catch (Throwable var4) {
      }

      return Math.max(20, var1);
   }

   public static void begin() {
      frameStart = System.nanoTime();
   }

   public static void end() {
      if (frameStart != 0L) {
         frameAcc = frameAcc + (System.nanoTime() - frameStart) / 1000000.0;
      }

      frameStart = 0L;
   }

   public static void frame() {
      modMs = modMs * 0.95 + frameAcc * 0.05;
      frameAcc = 0.0;
   }

   public static void tick(class_310 var0) {
      if (ConfigManager.get().enabled) {
         long var2 = System.currentTimeMillis();
         if (var2 - lastCheck >= 500L) {
            lastCheck = var2;
            CoverArt.clearUnused();
            LZConfig var4 = ConfigManager.get();
            lastFps = var0.method_47599();
            if (var4.autoPerf && var0.field_1687 != null && var0.field_1724 != null && var0.field_1755 == null) {
               int var5 = target();
               if (lastFps < var5 * 0.92) {
                  lowTicks++;
                  okTicks = 0;
               } else {
                  okTicks++;
                  lowTicks = 0;
               }

               double var6 = 1000.0 / Math.max(1, lastFps);
               boolean var1 = modMs > var6 * 0.08 || modMs > 1.8;
               if (!var1) {
                  lowTicks = 0;
                  if (level > 0 && ++relaxTicks >= 6 && (level - 1 > badLevel || var2 >= badUntil)) {
                     level--;
                     raisedAt = var2;
                     relaxTicks = 0;
                  }
               } else {
                  relaxTicks = 0;
                  if (lowTicks >= 2 && level < 6) {
                     if (var2 - raisedAt < 6000L) {
                        badLevel = level;
                        badUntil = var2 + 120000L;
                     }

                     level = Math.min(6, level + (lastFps < var5 * 0.6 ? 2 : 1));
                     lowTicks = 0;
                     okTicks = 0;
                  } else {
                     boolean var10 = lastFps >= var5 * 1.25;
                     boolean var9 = lastFps >= var5 * 0.98;
                     if (level > 0 && (var10 && okTicks >= 8 || var9 && okTicks >= 40)) {
                        int var12 = level - 1;
                        if (var12 <= badLevel && var2 < badUntil) {
                           return;
                        }

                        level = var12;
                        raisedAt = var2;
                        okTicks = 0;
                     }
                  }
               }
            } else {
               okTicks = 0;
               lowTicks = 0;
            }
         }
      }
   }

   public static void reset() {
      level = 0;
      okTicks = 0;
      lowTicks = 0;
      badLevel = -1;
   }
}
