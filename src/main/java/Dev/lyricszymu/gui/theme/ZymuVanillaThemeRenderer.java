package Dev.lyricszymu.gui.theme;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_347;
import net.minecraft.class_4286;
import net.minecraft.class_437;
import net.minecraft.class_7077;
import net.minecraft.class_8209;

public final class ZymuVanillaThemeRenderer {
   private static final int LG_FILL_IDLE = 1712132375;
   private static final int LG_FILL_HOVER = -2011817182;
   private static final int LG_FILL_DISABLED = 1141443600;
   private static final int LG_FILL_BOT_IDLE = 1946749969;
   private static final int LG_FILL_BOT_HOVER = -1810885348;
   private static final int LG_BORDER_IDLE = 1308622847;
   private static final int LG_BORDER_HOVER = -1711286528;
   private static final int LG_BORDER_DISABLED = 587202559;
   private static final int LG_TOP_EDGE_IDLE = 855638015;
   private static final int LG_TOP_EDGE_HOVER = 1442834565;
   private static final int LG_SHEEN_IDLE = 385875967;
   private static final int LG_SHEEN_HOVER = 587202559;
   private static final int LG_SLIDER_FILL_IDLE = 1435158527;
   private static final int LG_SLIDER_FILL_HOVER = 2013255424;
   private static final int LG_SLIDER_THUMB_IDLE = -857936129;
   private static final int LG_SLIDER_THUMB_HOVER = -285223168;
   private static final int LG_TITLE_TOP = 906496528;
   private static final int LG_TITLE_BOT = 1410142487;
   private static final int LG_PAUSE_TOP = 1175063828;
   private static final int LG_PAUSE_BOT = 1645023511;
   private static final int LG_SCREEN_RIM = 956301311;
   private static final int OB_FILL_IDLE = -871757298;
   private static final int OB_FILL_HOVER = -585886692;
   private static final int OB_FILL_DISABLED = -2147023094;
   private static final int OB_FILL_BOT_IDLE = -670693879;
   private static final int OB_FILL_BOT_HOVER = -435352300;
   private static final int OB_BORDER_IDLE = -1428902089;
   private static final int OB_BORDER_HOVER = -10496;
   private static final int OB_BORDER_DISABLED = 1148082728;
   private static final int OB_TOP_EDGE_IDLE = 953462583;
   private static final int OB_TOP_EDGE_HOVER = 1728047237;
   private static final int OB_SHEEN_IDLE = 315928375;
   private static final int OB_SHEEN_HOVER = 553637632;
   private static final int OB_SLIDER_FILL_IDLE = 1725214519;
   private static final int OB_SLIDER_FILL_HOVER = -1996499200;
   private static final int OB_SLIDER_THUMB_IDLE = -288051401;
   private static final int OB_SLIDER_THUMB_HOVER = -10496;
   private static final int OB_TITLE_TOP = 1141311242;
   private static final int OB_TITLE_BOT = 1779042830;
   private static final int OB_PAUSE_TOP = 1443366924;
   private static final int OB_PAUSE_BOT = 1980369422;
   private static final int OB_SCREEN_RIM = 1725214519;
   private static final int SHADOW_BOTTOM = 1140850688;
   private static final int TEXT_ACTIVE = -1;
   private static final int TEXT_HOVER_GOLD = -3132;
   private static final int TEXT_DISABLED = -6250336;
   private static final int HOVER_SLOTS = 128;
   private static final int HOVER_MASK = 127;
   private static final int[] HOVER_KEYS = new int[128];
   private static final float[] HOVER_VALS = new float[128];
   private static final long[] HOVER_EPOCHS = new long[128];
   private static long lastFrameNanos = 0L;
   private static long frameEpoch = 0L;
   private static float frameStep = 0.22F;
   private static Class<?> cachedScreenClass;
   private static boolean cachedScreenIncompatible;
   private static Class<?> cachedWidgetClass;
   private static boolean cachedWidgetIncompatible;

   private ZymuVanillaThemeRenderer() {
   }

   public static boolean isEnabled() {
      LZConfig var0 = ConfigManager.get();
      return var0 != null && var0.enabled && var0.enableGlobalVanillaTheme;
   }

   public static boolean shouldStyleWidget(class_339 var0) {
      if (var0 != null && isEnabled()) {
         if (var0.field_22764 && !(var0.method_75798() <= 0.02F)) {
            int var1 = var0.method_25368();
            int var2 = var0.method_25364();
            if (var1 < 10 || var2 < 10) {
               return false;
            }

            if (var0 instanceof class_7077 || var0 instanceof class_8209 || var0 instanceof class_347 || var0 instanceof class_4286) {
               return false;
            }

            if (isIncompatibleWidgetClass(var0.getClass())) {
               return false;
            }

            class_310 var3 = class_310.method_1551();
            return var3 == null || !isIncompatibleScreen(var3.field_1755);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isIncompatibleScreen(class_437 var0) {
      if (var0 == null) {
         return false;
      }

      Class var1 = var0.getClass();
      if (var1 == cachedScreenClass) {
         return cachedScreenIncompatible;
      }

      String var2 = var1.getName();
      boolean var3 = var2.startsWith("Dev.lyricszymu.")
         || var2.startsWith("me.jellysquid.")
         || var2.startsWith("net.caffeinemc.")
         || var2.startsWith("me.flashyreese.");
      cachedScreenClass = var1;
      cachedScreenIncompatible = var3;
      return var3;
   }

   private static boolean isIncompatibleWidgetClass(Class<?> var0) {
      if (var0 == cachedWidgetClass) {
         return cachedWidgetIncompatible;
      }

      String var1 = var0.getName();
      boolean var2 = var1.startsWith("Dev.lyricszymu.")
         || var1.startsWith("me.jellysquid.")
         || var1.startsWith("net.caffeinemc.")
         || var1.startsWith("me.flashyreese.");
      cachedWidgetClass = var0;
      cachedWidgetIncompatible = var2;
      return var2;
   }

   public static void drawButton(class_332 var0, class_339 var1) {
      if (var0 != null && var1 != null) {
         int var2 = var1.method_46426();
         int var3 = var1.method_46427();
         int var4 = var1.method_25368();
         int var5 = var1.method_25364();
         if (var4 >= 4 && var5 >= 4) {
            boolean var6 = var1.field_22763;
            boolean var7 = var6 && (var1.method_49606() || var1.method_25367());
            float var8 = var6 ? updateHover(var1, var7) : 0.0F;
            float var9 = clamp01(var1.method_75798());
            boolean var10 = ThemeRenderer.isLiquidGlass();
            drawGlassPanel(var0, var2, var3, var4, var5, var6, var8, var9, var10);
         }
      }
   }

   public static boolean renderSlider(class_332 var0, class_339 var1, double var2) {
      if (var0 != null && var1 != null) {
         int var6 = var1.method_46426();
         int var7 = var1.method_46427();
         int var8 = var1.method_25368();
         int var9 = var1.method_25364();
         if (var8 >= 10 && var9 >= 8) {
            boolean var10 = var1.field_22763;
            boolean var11 = var10 && (var1.method_49606() || var1.method_25367());
            float var12 = var10 ? updateHover(var1, var11) : 0.0F;
            float var13 = clamp01(var1.method_75798());
            boolean var14 = ThemeRenderer.isLiquidGlass();
            drawGlassPanel(var0, var6, var7, var8, var9, var10, var12, var13, var14);
            double var15 = var2 < 0.0 ? 0.0 : (var2 > 1.0 ? 1.0 : var2);
            int var17 = var6 + 2;
            int var18 = var8 - 4;
            if (var18 > 6) {
               int var21 = (int)Math.round(var18 * var15);
               if (var21 > 0) {
                  int var20 = var14 ? lerpArgb(1435158527, 2013255424, var12) : lerpArgb(1725214519, -1996499200, var12);
                  if (!var10) {
                     var20 = var20 & 16777215 | 637534208;
                  }

                  int var19;
                  if ((var19 = scaleAlpha(var20, var13)) >>> 24 > 0) {
                     var0.method_25294(var17, var7 + 2, var17 + var21, var7 + var9 - 2, var19);
                  }
               }

               int var10000 = var8 - 4;
               byte var30 = 6;
               int var28;
               if ((var28 = var10000 - 6) > 0) {
                  int var5 = var6 + 2 + (int)Math.round(var28 * var15);
                  int var4 = var7 + 2;
                  int var22 = var7 + var9 - 2;
                  int var23 = var10 ? (var14 ? lerpArgb(-857936129, -285223168, var12) : lerpArgb(-288051401, -10496, var12)) : 1719697536;
                  int var24 = scaleAlpha(var23, var13);
                  if (var24 >>> 24 > 0) {
                     var0.method_25294(var5, var4, var5 + var30, var22, var24);
                     int var25 = scaleAlpha(var14 ? -1996488705 : -1426067277, var13);
                     var0.method_25294(var5, var4, var5 + var30, var4 + 1, var25);
                  }
               }
            }

            class_310 var29 = class_310.method_1551();
            class_2561 var31 = var1.method_25369();
            if (var29 != null && var29.field_1772 != null && var31 != null) {
               class_327 var32 = var29.field_1772;
               int var27 = var10 ? (var12 > 0.35F ? -3132 : -1) : -6250336;
               int var26 = scaleAlpha(var27, var13);
               if (var26 >>> 24 > 2) {
                  var0.method_27534(var32, var31, var6 + (var8 >> 1), var7 + (var9 - 8 >> 1), var26);
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void renderTitleBackdrop(class_332 var0, int var1, int var2) {
      if (var0 != null && var1 > 0 && var2 > 0 && isEnabled()) {
         boolean var3 = ThemeRenderer.isLiquidGlass();
         int var4 = var3 ? 906496528 : 1141311242;
         int var5 = var3 ? 1410142487 : 1779042830;
         var0.method_25296(0, 0, var1, var2, var4, var5);
         int var6 = var3 ? 956301311 : 1725214519;
         var0.method_25294(0, 0, var1, 1, var6);
         var0.method_25294(0, var2 - 1, var1, var2, var6);
      }
   }

   public static void renderGameMenuBackdrop(class_332 var0, int var1, int var2) {
      if (var0 != null && var1 > 0 && var2 > 0 && isEnabled()) {
         boolean var3 = ThemeRenderer.isLiquidGlass();
         int var4 = var3 ? 1175063828 : 1443366924;
         int var5 = var3 ? 1645023511 : 1980369422;
         var0.method_25296(0, 0, var1, var2, var4, var5);
         int var6 = var3 ? 956301311 : 1725214519;
         var0.method_25294(12, 8, var1 - 12, 9, var6);
         var0.method_25294(12, var2 - 9, var1 - 12, var2 - 8, var6);
      }
   }

   private static void drawGlassPanel(class_332 var0, int var1, int var2, int var3, int var4, boolean var5, float var6, float var7, boolean var8) {
      int var14 = 0;
      int var15 = 0;
      int var11;
      int var12;
      int var13;
      if (!var5) {
         var12 = var13 = var8 ? 1141443600 : -2147023094;
         var11 = var8 ? 587202559 : 1148082728;
      } else if (var8) {
         var13 = lerpArgb(1712132375, -2011817182, var6);
         var12 = lerpArgb(1946749969, -1810885348, var6);
         var11 = lerpArgb(1308622847, -1711286528, var6);
         var14 = lerpArgb(855638015, 1442834565, var6);
         var15 = lerpArgb(385875967, 587202559, var6);
      } else {
         var13 = lerpArgb(-871757298, -585886692, var6);
         var12 = lerpArgb(-670693879, -435352300, var6);
         var11 = lerpArgb(-1428902089, -10496, var6);
         var14 = lerpArgb(953462583, 1728047237, var6);
         var15 = lerpArgb(315928375, 553637632, var6);
      }

      int var16 = scaleAlpha(var13, var7);
      int var17 = scaleAlpha(var12, var7);
      int var18 = scaleAlpha(var11, var7);
      if (var16 >>> 24 > 0 || var17 >>> 24 > 0) {
         var0.method_25296(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var16, var17);
      }

      int var10;
      if (var5 && var4 >= 12 && (var10 = scaleAlpha(var15, var7)) >>> 24 > 0) {
         int var9 = var2 + Math.max(4, var4 * 45 / 100);
         var0.method_25296(var1 + 1, var2 + 1, var1 + var3 - 1, var9, var10, var10 & 16777215);
      }

      if (var5 && var3 > 4) {
         var10 = scaleAlpha(var14, var7);
         if (var10 >>> 24 > 0) {
            var0.method_25294(var1 + 2, var2 + 1, var1 + var3 - 2, var2 + 2, var10);
         }

         int var19;
         if ((var19 = scaleAlpha(1140850688, var7)) >>> 24 > 0 && var4 > 6) {
            var0.method_25294(var1 + 2, var2 + var4 - 2, var1 + var3 - 2, var2 + var4 - 1, var19);
         }
      }

      if (var18 >>> 24 > 0) {
         var0.method_25294(var1 + 1, var2, var1 + var3 - 1, var2 + 1, var18);
         var0.method_25294(var1 + 1, var2 + var4 - 1, var1 + var3 - 1, var2 + var4, var18);
         var0.method_25294(var1, var2 + 1, var1 + 1, var2 + var4 - 1, var18);
         var0.method_25294(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, var18);
      }
   }

   private static float updateHover(class_339 var0, boolean var1) {
      long var2 = System.nanoTime();
      if (lastFrameNanos == 0L) {
         lastFrameNanos = var2;
         frameEpoch = 1L;
         frameStep = 0.25F;
      } else {
         long var4 = var2 - lastFrameNanos;
         if (var4 > 2000000L) {
            float var6 = (float)var4 * 1.0E-9F;
            if (var6 > 0.05F) {
               var6 = 0.05F;
            }

            frameStep = clamp01(var6 * 14.0F);
            lastFrameNanos = var2;
            frameEpoch++;
         }
      }

      int var9 = System.identityHashCode(var0);
      if (var9 == 0) {
         var9 = 1;
      }

      int var5 = (var9 ^ var9 >>> 16) & 127;
      int var10 = -1;

      for (int var7 = 0; var7 < 8; var7++) {
         int var8 = var5 + var7 & 127;
         if (HOVER_KEYS[var8] == var9) {
            var10 = var8;
            break;
         }

         if (HOVER_KEYS[var8] == 0 || frameEpoch - HOVER_EPOCHS[var8] > 180L) {
            var10 = var8;
            break;
         }
      }

      if (var10 < 0) {
         var10 = var5;
      }

      if (HOVER_KEYS[var10] != var9) {
         HOVER_KEYS[var10] = var9;
         HOVER_VALS[var10] = var1 ? 1.0F : 0.0F;
      } else {
         float var11 = var1 ? 1.0F : 0.0F;
         float var12 = HOVER_VALS[var10];
         if (Math.abs(var11 - (var12 = var12 + (var11 - var12) * frameStep)) < 0.005F) {
            var12 = var11;
         }

         HOVER_VALS[var10] = var12;
      }

      HOVER_EPOCHS[var10] = frameEpoch;
      return HOVER_VALS[var10];
   }

   private static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
   }

   private static int scaleAlpha(int var0, float var1) {
      if (var1 >= 0.999F) {
         return var0;
      }

      if (var1 <= 0.001F) {
         return var0 & 16777215;
      }

      int var2 = (int)((var0 >>> 24 & 0xFF) * var1);
      if (var2 < 0) {
         var2 = 0;
      } else if (var2 > 255) {
         var2 = 255;
      }

      return var2 << 24 | var0 & 16777215;
   }

   private static int lerpArgb(int var0, int var1, float var2) {
      if (var2 <= 0.001F) {
         return var0;
      }

      if (var2 >= 0.999F) {
         return var1;
      }

      int var3 = var0 >>> 24 & 0xFF;
      int var4 = var0 >>> 16 & 0xFF;
      int var5 = var0 >>> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = var1 >>> 24 & 0xFF;
      int var8 = var1 >>> 16 & 0xFF;
      int var9 = var1 >>> 8 & 0xFF;
      int var10 = var1 & 0xFF;
      int var11 = var3 + (int)((var7 - var3) * var2);
      int var12 = var4 + (int)((var8 - var4) * var2);
      int var13 = var5 + (int)((var9 - var5) * var2);
      int var14 = var6 + (int)((var10 - var6) * var2);
      return var11 << 24 | var12 << 16 | var13 << 8 | var14;
   }
}
