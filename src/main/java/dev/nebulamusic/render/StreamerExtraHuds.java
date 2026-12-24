package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.LiveRequestOverlay;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.StreamLiveMetrics;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class StreamerExtraHuds {
   private static final long TICKER_HOLD_MS = 3000L;
   private static final long TICKER_TRANS_MS = 420L;
   private static final long DONATION_SHIMMER_MS = 3200L;
   private static float queueShowAnim = 0.0F;
   private static final String[] SAMPLE_QUEUE_TITLES = new String[]{"Laskar Pelangi - Nidji", "Kangen - Dewa 19", "Hati-Hati di Jalan - Tulus"};
   private static final String[] SAMPLE_QUEUE_REQS = new String[]{"@alya_mc", "@bima_live", "@reno_play"};
   private static volatile boolean hwResolved = false;
   private static String detectedBrandModel = "";
   private static String detectedSoc = "";
   private static long lastFpsSampleMs = 0L;
   private static String cachedFpsLine = "60 FPS";
   private static int tickerSlideIdx = 0;
   private static long tickerLastSwitchMs = 0L;
   private static float goalFillAnim = 0.0F;
   private static long cachedGoalCollected = Long.MIN_VALUE;
   private static long cachedGoalTarget = Long.MIN_VALUE;
   private static String cachedGoalAmountLine = "Rp 0 / Rp 100.000";
   private static String cachedGoalPctStr = "0%";

   private StreamerExtraHuds() {
   }

   public static void renderAll(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      if (var1 != null) {
         renderQueueHud(var0, var1, var2, var3, var4, var5, var6, var8, var9);
         renderDeviceTickerHud(var0, var1, var2, var3, var4, var5, var6, var8, var9);
         renderDonationGoalHud(var0, var1, var2, var3, var4, var5, var6, var8, var9);
         LiveTimerHud.render(var0, var1, var2, var3, var4, var5, var6, var8, var9);
      }
   }

   private static void renderQueueHud(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      boolean var10 = !var9 && LiveRequestOverlay.hasActiveMorph();
      if (!var1.streamQueueHudEnabled && !var9) {
         queueShowAnim = 0.0F;
         StreamHudRenderer.clearBox(4);
         if (var10) {
            LiveRequestOverlay.renderHud(var0, var1, var4, var5, var8, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         }
      } else {
         StreamRequestManager var11 = StreamBridgeManager.get().requests();
         List var12 = var11 != null ? var11.queuedRequestsSnapshot() : Collections.emptyList();
         boolean var13 = var12 != null && !var12.isEmpty();
         float var14 = !var13 && !var9 ? 0.0F : 1.0F;
         queueShowAnim = var9 ? 1.0F : Anim.approach(queueShowAnim, var14, var14 > 0.5F ? 12.0F : 8.5F);
         if (queueShowAnim <= 0.02F && !var9) {
            queueShowAnim = 0.0F;
            StreamHudRenderer.clearBox(4);
            if (var10) {
               LiveRequestOverlay.renderHud(var0, var1, var4, var5, var8, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            }
         } else {
            int var15 = var13 ? var12.size() : (var9 ? 3 : 0);
            int var16 = var13 ? Math.min(3, var12.size()) : (var9 ? 3 : 0);
            if (var16 <= 0) {
               var16 = 1;
            }

            float var17 = Math.max(0.5F, Math.min(2.0F, var1.streamQueueScale));
            float var18 = Math.min(var4 * 0.42F, 168.0F * var17);
            float var19 = 17.0F * var17;
            float var20 = 12.5F * var17;
            float var21 = 5.0F * var17;
            float var22 = var19 + var16 * var20 + var21;
            float var23 = 0.85F + 0.15F * Anim.easeOutCubic(queueShowAnim);
            float var24 = Math.max(14.0F * var17, var22 * var23);
            float var25 = StreamHudRenderer.place(var1.streamQueueX, var4 - var18 - 8.0F, var18, var4);
            float var26 = StreamHudRenderer.place(var1.streamQueueY, 84.0F, var24, var5);
            StreamHudRenderer.BOX[4][0] = var25;
            StreamHudRenderer.BOX[4][1] = var26;
            StreamHudRenderer.BOX[4][2] = var18;
            StreamHudRenderer.BOX[4][3] = var24;
            float var27 = var8 * Anim.easeOutCubic(queueShowAnim);
            int var28 = DimensionUiFrames.isThemed(var1.streamFrame()) ? DimensionUiFrames.accentColor(var1.streamFrame()) : ThemeRenderer.getAccent();
            float var29 = ThemeRenderer.radius(8.0F * var17, 2.5F);
            StreamHudRenderer.drawThemedBox(var0, var1, var2, var25, var26, var18, var24, var29, var27, 0);
            Gfx.round(
               var0,
               var25 + 1.8F * var17,
               var26 + 3.5F * var17,
               1.8F * var17,
               var24 - 7.0F * var17,
               ThemeRenderer.radius(1.0F * var17, 0.5F),
               Col.alpha(var28, var27)
            );
            float var30 = 6.2F * var17;
            Gfx.text(var0, "ANTRIAN !sr", Ui.FB, var25 + 7.5F * var17, var26 + 5.2F * var17, var30, Col.alpha(ThemeRenderer.getTextPrimary(), var27));
            String var31 = Integer.toString(var15);
            float var32 = 5.6F * var17;
            float var33 = Math.max(13.0F * var17, Gfx.textWidth(var31, Ui.FB, var32) + 7.0F * var17);
            float var34 = 9.5F * var17;
            float var35 = var25 + var18 - var33 - 6.0F * var17;
            float var36 = var26 + 4.0F * var17;
            float var37 = ThemeRenderer.radius(var34 * 0.5F, 1.5F);
            if (Gfx.isUltraPerf()) {
               Gfx.round(var0, var35, var36, var33, var34, var37, Col.alpha(var28, var27 * 0.25F));
               Gfx.roundOutline(var0, var35, var36, var33, var34, var37, 0.55F, Col.alpha(var28, var27 * 0.85F));
            } else {
               Gfx.roundGradient(var0, var35, var36, var33, var34, var37, Col.alpha(Col.lerp(var28, -1, 0.2F), var27 * 0.34F), Col.alpha(var28, var27 * 0.18F));
               Gfx.roundOutlineSpecular(
                  var0,
                  var35,
                  var36,
                  var33,
                  var34,
                  var37,
                  0.6F,
                  Col.alpha(Col.lerp(var28, -1, 0.3F), var27 * 0.9F),
                  Col.alpha(var28, var27 * 0.82F),
                  Col.alpha(var28, var27 * 0.65F),
                  Col.alpha(var28, var27 * 0.55F)
               );
               Gfx.gradientH(
                  var0,
                  var25 + 7.5F * var17,
                  var26 + var19 - 1.5F * var17,
                  var18 - 14.0F * var17,
                  0.6F * var17,
                  Col.alpha(ThemeRenderer.getDividerColor(), var27 * 0.65F),
                  16777215
               );
            }

            Gfx.textCentered(var0, var31, Ui.FB, var35 + var33 * 0.5F, var36 + (var34 - var32) * 0.5F - 0.1F, var32, Col.alpha(var28, var27));
            if (var13 || var9) {
               float var38 = 6.0F * var17;
               float var39 = 5.4F * var17;
               float var40 = var26 + var19 + 0.5F * var17;

               for (int var41 = 0; var41 < var16; var41++) {
                  String var42;
                  String var43;
                  if (var13) {
                     QueuedSongRequest var44 = (QueuedSongRequest)var12.get(var41);
                     String var45 = var44.track != null && var44.track.title != null && !var44.track.title.isEmpty()
                        ? var44.track.title
                        : (var44.query != null && !var44.query.isEmpty() ? var44.query : "Lagu Antrean");
                     var42 = var44.isYtBridgeSource() ? var45 + " [YT Bridge]" : var45;
                     var43 = var44.requesterHandle();
                  } else {
                     var42 = SAMPLE_QUEUE_TITLES[var41 % SAMPLE_QUEUE_TITLES.length];
                     var43 = SAMPLE_QUEUE_REQS[var41 % SAMPLE_QUEUE_REQS.length];
                  }

                  String var52 = Gfx.ellipsize(var43, Ui.F, var39, 48.0F * var17);
                  float var53 = Gfx.textWidth(var52, Ui.F, var39);
                  float var46 = var25 + var18 - 6.5F * var17 - var53;
                  Gfx.text(var0, var52, Ui.F, var46, var40 + 0.6F * var17, var39, Col.alpha(ThemeRenderer.getAccentSecondary(), var27 * 0.92F));
                  String var47 = var41 + 1 + ". ";
                  float var48 = Gfx.textWidth(var47, Ui.FB, var38);
                  float var49 = var25 + 7.5F * var17;
                  Gfx.text(var0, var47, Ui.FB, var49, var40, var38, Col.alpha(var28, var27 * 0.9F));
                  float var50 = var49 + var48;
                  float var51 = Math.max(20.0F, var46 - 4.0F * var17 - var50);
                  drawMarqueeText(
                     var0, var42, var3, var50, var40, var51, var20, var38, Col.alpha(ThemeRenderer.getTextPrimary(), var27 * 0.96F), var6 + var41 * 650L, var17
                  );
                  var40 += var20;
               }

               if (var10) {
                  LiveRequestOverlay.renderHud(var0, var1, var4, var5, var8, true, var25, var26, var18, var19, var20);
               }
            }
         }
      }
   }

   private static void drawMarqueeText(
      class_332 var0, String var1, String var2, float var3, float var4, float var5, float var6, float var7, int var8, long var9, float var11
   ) {
      if (var1 != null && !var1.isEmpty() && !(var5 <= 4.0F)) {
         float var12 = Gfx.textWidth(var1, var2, var7);
         if (var12 <= var5) {
            Gfx.text(var0, var1, var2, var3, var4, var7, var8);
         } else {
            float var13 = 22.0F * var11;
            float var14 = var12 + var13;
            float var15 = 24.0F * var11;
            double var16 = (double)var14 / Math.max(8.0F, var15);
            double var18 = 1.15;
            double var20 = var16 + var18;
            double var22 = var9 % 600000L * 0.001 % var20;
            float var24 = var22 <= var18 ? 0.0F : (float)((var22 - var18) * var15);
            int var25 = (int)Math.floor(var3);
            int var26 = (int)Math.floor(var4 - 1.5F);
            int var27 = (int)Math.ceil(var3 + var5);
            int var28 = (int)Math.ceil(var4 + var6 + 1.0F);
            if (var27 > var25 && var28 > var26) {
               var0.method_44379(var25, var26, var27, var28);

               try {
                  Gfx.text(var0, var1, var2, var3 - var24, var4, var7, var8);
                  if (var24 > 0.0F) {
                     Gfx.text(var0, var1, var2, var3 - var24 + var14, var4, var7, var8);
                  }
               } finally {
                  var0.method_44380();
               }
            }
         }
      }
   }

   private static void renderDeviceTickerHud(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      if (!var1.streamDeviceTickerEnabled && !var9) {
         StreamHudRenderer.clearBox(5);
      } else {
         ensureHardwareDetected();
         boolean var10 = var1.streamDeviceTickerShowFps;
         int var11 = var10 ? 3 : 2;
         if (tickerLastSwitchMs == 0L) {
            tickerLastSwitchMs = var6;
         }

         long var12 = 3420L;
         long var14 = Math.max(0L, var6 - tickerLastSwitchMs);
         if (var14 >= var12) {
            long var16 = var14 / var12;
            tickerSlideIdx = (int)((tickerSlideIdx + var16) % var11);
            tickerLastSwitchMs += var16 * var12;
            var14 = var6 - tickerLastSwitchMs;
         } else if (tickerSlideIdx >= var11) {
            tickerSlideIdx = 0;
         }

         boolean var47 = var14 >= 3000L;
         float var17 = var47 ? Math.min(1.0F, (float)(var14 - 3000L) / 420.0F) : 0.0F;
         float var18 = var47 ? Anim.easeOutCubic(var17) : 0.0F;
         String var19 = slideTag(tickerSlideIdx);
         String var20 = slideValue(var1, tickerSlideIdx, var6);
         int var21 = (tickerSlideIdx + 1) % var11;
         String var22 = slideTag(var21);
         String var23 = slideValue(var1, var21, var6);
         float var24 = Math.max(0.5F, Math.min(2.0F, var1.streamDeviceScale));
         float var25 = 6.3F * var24;
         float var26 = 5.3F * var24;
         float var27 = Math.min(var4 * 0.44F, 176.0F * var24);
         float var28 = Gfx.textWidth(var19, Ui.FB, var26) + Gfx.textWidth(var20, var3, var25) + 24.0F * var24;
         float var29 = Gfx.textWidth(var22, Ui.FB, var26) + Gfx.textWidth(var23, var3, var25) + 24.0F * var24;
         float var30 = var47 ? Anim.lerp(var28, var29, var18) : var28;
         float var31 = Math.max(96.0F * var24, Math.min(var27, var30));
         float var32 = 17.5F * var24;
         float var33 = StreamHudRenderer.place(var1.streamDeviceX, var4 - var31 - 8.0F, var31, var4);
         float var34 = StreamHudRenderer.place(var1.streamDeviceY, Math.max(24.0F, var5 - var32 - 42.0F), var32, var5);
         StreamHudRenderer.BOX[5][0] = var33;
         StreamHudRenderer.BOX[5][1] = var34;
         StreamHudRenderer.BOX[5][2] = var31;
         StreamHudRenderer.BOX[5][3] = var32;
         int var35 = DimensionUiFrames.isThemed(var1.streamFrame()) ? DimensionUiFrames.accentColor(var1.streamFrame()) : ThemeRenderer.getAccent();
         float var36 = ThemeRenderer.radius(var32 * 0.5F, 2.5F);
         StreamHudRenderer.drawThemedBox(var0, var1, var2, var33, var34, var31, var32, var36, var8, 0);
         int var37 = (int)Math.floor(var33 + 2.0F);
         int var38 = (int)Math.floor(var34 + 1.0F);
         int var39 = (int)Math.ceil(var33 + var31 - 2.0F);
         int var40 = (int)Math.ceil(var34 + var32 - 1.0F);
         if (var39 > var37 && var40 > var38) {
            var0.method_44379(var37, var38, var39, var40);

            try {
               if (!var47) {
                  drawTickerSlideRow(var0, var33, var34, var31, var32, var19, var20, var3, var25, var26, var35, var8, var24, var11, tickerSlideIdx);
               } else {
                  float var41 = var32 * 0.72F;
                  float var42 = var8 * (1.0F - var18);
                  float var43 = var8 * var18;
                  if (var42 > 0.03F) {
                     drawTickerSlideRow(
                        var0, var33, var34 - var18 * var41, var31, var32, var19, var20, var3, var25, var26, var35, var42, var24, var11, tickerSlideIdx
                     );
                  }

                  if (var43 > 0.03F) {
                     drawTickerSlideRow(
                        var0, var33, var34 + (1.0F - var18) * var41, var31, var32, var22, var23, var3, var25, var26, var35, var43, var24, var11, var21
                     );
                  }
               }
            } finally {
               var0.method_44380();
            }
         }
      }
   }

   private static void drawTickerSlideRow(
      class_332 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      String var5,
      String var6,
      String var7,
      float var8,
      float var9,
      int var10,
      float var11,
      float var12,
      int var13,
      int var14
   ) {
      float var15 = Gfx.textWidth(var5, Ui.FB, var9) + 6.5F * var12;
      float var16 = 9.5F * var12;
      float var17 = var1 + 5.5F * var12;
      float var18 = var2 + (var4 - var16) * 0.5F;
      float var19 = ThemeRenderer.radius(var16 * 0.5F, 1.5F);
      if (Gfx.isUltraPerf()) {
         Gfx.round(var0, var17, var18, var15, var16, var19, Col.alpha(var10, var11 * 0.24F));
      } else {
         Gfx.roundGradient(var0, var17, var18, var15, var16, var19, Col.alpha(Col.lerp(var10, -1, 0.2F), var11 * 0.32F), Col.alpha(var10, var11 * 0.16F));
         Gfx.roundOutlineSpecular(
            var0,
            var17,
            var18,
            var15,
            var16,
            var19,
            0.55F,
            Col.alpha(Col.lerp(var10, -1, 0.28F), var11 * 0.84F),
            Col.alpha(var10, var11 * 0.72F),
            Col.alpha(var10, var11 * 0.55F),
            Col.alpha(var10, var11 * 0.45F)
         );
      }

      Gfx.textCentered(var0, var5, Ui.FB, var17 + var15 * 0.5F, var18 + (var16 - var9) * 0.5F - 0.1F, var9, Col.alpha(var10, var11));
      float var20 = var13 * 3.8F * var12 + 3.0F * var12;
      float var21 = var17 + var15 + 4.5F * var12;
      float var22 = Math.max(18.0F, var1 + var3 - var20 - 5.0F * var12 - var21);
      String var23 = Gfx.ellipsize(var6, var7, var8, var22);
      Gfx.text(var0, var23, var7, var21, var2 + (var4 - var8) * 0.5F - 0.2F, var8, Col.alpha(ThemeRenderer.getTextPrimary(), var11));
      float var24 = var1 + var3 - var20 - 3.5F * var12;
      float var25 = var2 + var4 * 0.5F;

      for (int var26 = 0; var26 < var13; var26++) {
         float var27 = var26 == var14 ? 1.4F * var12 : 1.0F * var12;
         int var28 = var26 == var14 ? Col.alpha(var10, var11) : Col.alpha(ThemeRenderer.getTextMuted(), var11 * 0.45F);
         Gfx.circle(var0, var24 + var26 * 3.8F * var12, var25, var27, var28);
      }
   }

   private static String slideTag(int var0) {
      return switch (var0) {
         case 0 -> "DEV";
         case 1 -> "SoC";
         default -> "FPS";
      };
   }

   private static String slideValue(NebulaConfig var0, int var1, long var2) {
      if (var1 == 0) {
         String var10 = var0.streamDeviceBrandOverride != null ? var0.streamDeviceBrandOverride.trim() : "";
         return !var10.isEmpty() ? var10 : detectedBrandModel;
      }

      if (var1 == 1) {
         String var9 = var0.streamDeviceSocOverride != null ? var0.streamDeviceSocOverride.trim() : "";
         return !var9.isEmpty() ? var9 : detectedSoc;
      }

      if (var2 - lastFpsSampleMs >= 450L) {
         lastFpsSampleMs = var2;
         class_310 var4 = class_310.method_1551();
         int var5 = var4 != null ? var4.method_47599() : 0;
         Runtime var6 = Runtime.getRuntime();
         long var7 = Math.max(0L, (var6.totalMemory() - var6.freeMemory()) / 1048576L);
         cachedFpsLine = var5 + " FPS · " + var7 + " MB";
      }

      return cachedFpsLine;
   }

   private static void ensureHardwareDetected() {
      if (!hwResolved) {
         hwResolved = true;
         String var0 = "";
         String var1 = "";
         String var2 = "";
         String var3 = "";
         String var4 = "";

         try {
            Class var5 = Class.forName("android.os.Build");
            var0 = readStaticStringField(var5, "BRAND");
            var1 = readStaticStringField(var5, "MODEL");
            var3 = readStaticStringField(var5, "HARDWARE");
            var4 = readStaticStringField(var5, "BOARD");
            var2 = readStaticStringField(var5, "SOC_MODEL");
            String var6 = readStaticStringField(var5, "SOC_MANUFACTURER");
            if (!var2.isEmpty() && !var6.isEmpty() && !var2.toLowerCase(Locale.ROOT).contains(var6.toLowerCase(Locale.ROOT))) {
               var2 = var6 + " " + var2;
            }
         } catch (Throwable var7) {
         }

         if (var0.isEmpty()) {
            var0 = readSystemProp("ro.product.brand");
         }

         if (var1.isEmpty()) {
            var1 = readSystemProp("ro.product.model");
         }

         if (var2.isEmpty() || "unknown".equalsIgnoreCase(var2)) {
            var2 = firstNonEmpty(
               readSystemProp("ro.soc.model"),
               readSystemProp("ro.hardware.chipname"),
               readSystemProp("ro.mediatek.platform"),
               readSystemProp("ro.board.platform")
            );
         }

         if (var2.isEmpty() || "unknown".equalsIgnoreCase(var2)) {
            var2 = readProcCpuInfo();
         }

         if (var2.isEmpty() || "unknown".equalsIgnoreCase(var2)) {
            var2 = firstNonEmpty(var3, var4);
         }

         if (var0.isEmpty() && var1.isEmpty()) {
            String var9 = System.getProperty("os.name", "Desktop");
            String var11 = System.getProperty("os.arch", "");
            detectedBrandModel = var11.isEmpty() ? var9 : var9 + " (" + var11 + ")";
         } else {
            String var8 = capitalizeWords(var0);
            if (!var8.isEmpty() && !var1.isEmpty()) {
               if (var1.toLowerCase(Locale.ROOT).startsWith(var8.toLowerCase(Locale.ROOT))) {
                  detectedBrandModel = var1.trim();
               } else {
                  detectedBrandModel = var8 + " " + var1.trim();
               }
            } else {
               detectedBrandModel = !var1.isEmpty() ? var1.trim() : var8;
            }
         }

         if (!var2.isEmpty() && !"unknown".equalsIgnoreCase(var2)) {
            detectedSoc = var2.trim();
         } else {
            int var10 = Runtime.getRuntime().availableProcessors();
            String var12 = System.getProperty("os.arch", "CPU");
            detectedSoc = var10 + "-Core " + var12;
         }
      }
   }

   private static String readStaticStringField(Class<?> var0, String var1) {
      try {
         Field var2 = var0.getField(var1);
         if (var2.get(null) instanceof String var4 && !var4.isBlank() && !"unknown".equalsIgnoreCase(var4.trim())) {
            return var4.trim();
         }
      } catch (Throwable var5) {
      }

      return "";
   }

   private static String readSystemProp(String var0) {
      try {
         Class var1 = Class.forName("android.os.SystemProperties");
         Method var2 = var1.getMethod("get", String.class, String.class);
         if (var2.invoke(null, var0, "") instanceof String var4 && !var4.isBlank() && !"unknown".equalsIgnoreCase(var4.trim())) {
            return var4.trim();
         }
      } catch (Throwable var5) {
      }

      return "";
   }

   private static String readProcCpuInfo() {
      try (BufferedReader var0 = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
         String var2 = "";
         String var3 = "";
         int var4 = 0;

         String var1;
         while ((var1 = var0.readLine()) != null && var4++ < 80) {
            int var5 = var1.indexOf(58);
            if (var5 > 0) {
               String var6 = var1.substring(0, var5).trim().toLowerCase(Locale.ROOT);
               String var7 = var1.substring(var5 + 1).trim();
               if (!var7.isEmpty()) {
                  if ("hardware".equals(var6) && var2.isEmpty()) {
                     var2 = var7;
                  } else if ("model name".equals(var6) && var3.isEmpty()) {
                     var3 = var7;
                  }
               }
            }
         }

         return !var2.isEmpty() ? var2 : var3;
      } catch (Throwable var10) {
         return "";
      }
   }

   private static String firstNonEmpty(String... var0) {
      for (String var4 : var0) {
         if (var4 != null && !var4.isBlank() && !"unknown".equalsIgnoreCase(var4.trim())) {
            return var4.trim();
         }
      }

      return "";
   }

   private static String capitalizeWords(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         return var1.length() <= 1 ? var1.toUpperCase(Locale.ROOT) : Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
      } else {
         return "";
      }
   }

   private static void renderDonationGoalHud(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      if (!var1.streamDonationGoalEnabled && !var9) {
         StreamHudRenderer.clearBox(6);
      } else {
         StreamLiveMetrics var10 = StreamBridgeManager.get().metrics();
         long var11 = var10 != null ? var10.donationIdrTotal() : 0L;
         long var13 = Math.max(1000L, var1.streamDonationGoalTargetIdr);
         long var15 = var11 <= 0L && var9 ? Math.round(var13 * 0.65) : var11;
         if (var15 != cachedGoalCollected || var13 != cachedGoalTarget) {
            cachedGoalCollected = var15;
            cachedGoalTarget = var13;
            cachedGoalAmountLine = StreamLiveMetrics.formatRupiah(var15) + " / " + StreamLiveMetrics.formatRupiah(var13);
            long var17 = Math.round(var15 * 100.0 / var13);
            cachedGoalPctStr = var17 + "%";
         }

         float var54 = Math.max(0.5F, Math.min(2.0F, var1.streamDonationScale));
         float var18 = Math.min(var4 * 0.44F, 174.0F * var54);
         float var19 = 31.0F * var54;
         float var20 = StreamHudRenderer.place(var1.streamDonationX, var4 - var18 - 8.0F, var18, var4);
         float var21 = StreamHudRenderer.place(var1.streamDonationY, 44.0F, var19, var5);
         StreamHudRenderer.BOX[6][0] = var20;
         StreamHudRenderer.BOX[6][1] = var21;
         StreamHudRenderer.BOX[6][2] = var18;
         StreamHudRenderer.BOX[6][3] = var19;
         float var22 = Math.max(0.0F, Math.min(1.0F, (float)((double)var15 / var13)));
         goalFillAnim = var9 ? var22 : Anim.approach(goalFillAnim, var22, 9.0F);
         long var23 = var10 != null ? var10.lastDonationAtMs() : 0L;
         long var25 = var23 > 0L ? Math.max(0L, var6 - var23) : Long.MAX_VALUE;
         boolean var27 = var25 < 3200L || var9 && var6 % 4500L < 1800L;
         float var28 = 0.0F;
         float var29 = 0.0F;
         if (var27) {
            long var30 = var25 < 3200L ? var25 : var6 % 4500L;
            var28 = (float)(var30 % 1400L) / 1400.0F;
            float var32 = var25 < 3200L ? Math.max(0.0F, 1.0F - (float)var25 / 3200.0F) : 0.75F;
            var29 = var8 * Math.min(1.0F, var32 * 1.35F);
         }

         int var55 = DimensionUiFrames.isThemed(var1.streamFrame()) ? DimensionUiFrames.accentColor(var1.streamFrame()) : ThemeRenderer.getAccent();
         int var31 = ThemeRenderer.getAccentSecondary();
         float var56 = ThemeRenderer.radius(8.0F * var54, 2.5F);
         if (var27 && !Gfx.isUltraPerf()) {
            Gfx.glow(var0, var20, var21, var18, var19, var56, 4.5F * var54, Col.alpha(var55, var29 * 0.42F));
         }

         StreamHudRenderer.drawThemedBox(var0, var1, var2, var20, var21, var18, var19, var56, var8, var27 ? var55 : 0);
         float var33 = 7.5F * var54;
         String var34 = var1.streamDonationGoalTitle != null && !var1.streamDonationGoalTitle.isBlank()
            ? var1.streamDonationGoalTitle.trim()
            : "Target Donasi Stream";
         float var35 = 6.4F * var54;
         float var36 = Gfx.textWidth(cachedGoalPctStr, Ui.FB, var35);
         Gfx.text(var0, cachedGoalPctStr, Ui.FB, var20 + var18 - var33 - var36, var21 + 4.8F * var54, var35, Col.alpha(var55, var8));
         float var37 = 6.3F * var54;
         String var38 = Gfx.ellipsize(var34, Ui.FB, var37, Math.max(24.0F, var18 - var33 * 2.0F - var36 - 6.0F * var54));
         Gfx.text(var0, var38, Ui.FB, var20 + var33, var21 + 4.8F * var54, var37, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
         float var39 = var20 + var33;
         float var40 = var21 + 14.2F * var54;
         float var41 = var18 - var33 * 2.0F;
         float var42 = 4.5F * var54;
         float var43 = ThemeRenderer.radius(var42 * 0.5F, 1.5F);
         Gfx.round(var0, var39, var40, var41, var42, var43, Col.alpha(ThemeRenderer.getTrackBg(), var8 * 0.92F));
         if (!Gfx.isUltraPerf()) {
            Gfx.roundOutline(var0, var39, var40, var41, var42, var43, 0.5F, Col.alpha(ThemeRenderer.getBorder(), var8 * 0.42F));
         }

         float var44 = goalFillAnim > 0.005F ? Math.max(var42, var41 * goalFillAnim) : 0.0F;
         if (var44 > 0.5F) {
            Gfx.roundGradient(var0, var39, var40, var44, var42, var43, Col.alpha(var55, var8), Col.alpha(var31, var8));
            if (!Gfx.isUltraPerf() && var44 > 6.0F) {
               Gfx.rect(var0, var39 + var43 * 0.6F, var40 + 0.5F, Math.max(2.0F, var44 - var43 * 1.2F), 0.7F * var54, Col.alpha(1358954495, var8));
            }
         }

         if (var27 && var29 > 0.02F) {
            int var45 = (int)Math.floor(var39);
            int var46 = (int)Math.floor(var40 - 1.0F);
            int var47 = (int)Math.ceil(var39 + Math.max(var41 * 0.25F, var44));
            int var48 = (int)Math.ceil(var40 + var42 + 1.0F);
            if (var47 > var45 && var48 > var46) {
               var0.method_44379(var45, var46, var47, var48);

               try {
                  float var49 = 24.0F * var54;
                  float var50 = var39 - var49 + (var41 + var49 * 2.0F) * var28;
                  Gfx.roundGradient(var0, var50, var40 - 0.5F, var49, var42 + 1.0F, var43, Col.alpha(16777215, 0.0F), Col.alpha(-1, var29 * 0.85F));
               } finally {
                  var0.method_44380();
               }
            }
         }

         float var57 = 5.7F * var54;
         String var58 = Gfx.ellipsize(cachedGoalAmountLine, var3, var57, var41);
         Gfx.text(var0, var58, var3, var39, var21 + 21.2F * var54, var57, Col.alpha(ThemeRenderer.getTextMuted(), var8 * 0.95F));
      }
   }

   public static void clear() {
      queueShowAnim = 0.0F;
      goalFillAnim = 0.0F;
      StreamHudRenderer.clearBox(4);
      StreamHudRenderer.clearBox(5);
      StreamHudRenderer.clearBox(6);
      LiveTimerHud.clear();
   }
}
