package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.streambridge.LiveTimerManager;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_332;

public final class LiveTimerHud {
   private static final long FEEDBACK_LIFE_MS = 4200L;
   private static float showAnim = 0.0F;

   private LiveTimerHud() {
   }

   public static void render(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      if (var1 == null) {
         StreamHudRenderer.clearBox(7);
      } else if (var9 || var1.streamTimerHudEnabled && StreamBridgeManager.get().isActivated()) {
         showAnim = var9 ? 1.0F : Anim.approach(showAnim, 1.0F, 12.0F);
         float var10 = var8 * Anim.easeOutCubic(Math.max(0.0F, Math.min(1.0F, showAnim)));
         if (!(var10 <= 0.02F)) {
            LiveTimerManager var11 = LiveTimerManager.get();
            long var12 = var9 && var11.remainingMs() <= 0L ? Math.max(60, var1.streamTimerInitialSec) * 1000L : var11.remainingMs();
            boolean var14 = var11.isRunning();
            String var15 = LiveTimerManager.formatHms(var12);
            float var16 = Math.max(0.5F, Math.min(2.0F, var1.streamTimerScale));
            float var17 = 12.0F * var16;
            float var18 = Gfx.textWidth(var15, Ui.FB, var17);
            float var19 = Math.max(114.0F * var16, Math.min(var4 * 0.42F, var18 + 30.0F * var16));
            float var20 = 33.5F * var16;
            float var21 = StreamHudRenderer.place(var1.streamTimerX, var4 - var19 - 8.0F, var19, var4);
            float var22 = StreamHudRenderer.place(var1.streamTimerY, 8.0F, var20, var5);
            StreamHudRenderer.BOX[7][0] = var21;
            StreamHudRenderer.BOX[7][1] = var22;
            StreamHudRenderer.BOX[7][2] = var19;
            StreamHudRenderer.BOX[7][3] = var20;
            int var23 = DimensionUiFrames.isThemed(var1.streamFrame()) ? DimensionUiFrames.accentColor(var1.streamFrame()) : ThemeRenderer.getAccent();
            int var24 = ThemeRenderer.getAccentSecondary();
            LiveTimerManager.FeedbackSnapshot var25 = var11.feedbackSnapshot(var6);
            boolean var26 = var9 && var25 == null && var6 % 4600L < 2600L;
            long var27 = var25 != null ? Math.max(0L, var6 - var25.createdAtMs()) : (var26 ? var6 % 4600L : Long.MAX_VALUE);
            boolean var29 = var27 < 4200L;
            float var30 = var29 ? Math.max(0.0F, Math.min(1.0F, (float)var27 / 4200.0F)) : 1.0F;
            boolean var31 = var25 != null && var25.negative();
            int var32 = var29 ? (var31 ? -298619 : -13315175) : (var14 ? var23 : 0);
            float var33 = ThemeRenderer.radius(9.0F * var16, 2.5F);
            if (!Gfx.isUltraPerf() && var32 != 0) {
               float var34 = var29
                  ? Math.max(0.0F, 1.0F - var30) * (0.72F + 0.28F * (float)Math.sin(var6 * 0.014))
                  : 0.2F + 0.08F * (float)Math.sin(var6 * 0.005);
               float var35 = var29 ? 5.5F * var16 : 3.2F * var16;
               Gfx.glow(var0, var21, var22, var19, var20, var33, var35, Col.alpha(var32, var10 * var34 * 0.65F));
            }

            StreamHudRenderer.drawThemedBox(var0, var1, var2, var21, var22, var19, var20, var33, var10, var29 ? var32 : (var14 ? var23 : 0));
            Gfx.roundGradient(
               var0,
               var21 + 6.0F * var16,
               var22 + 0.9F * var16,
               var19 - 12.0F * var16,
               0.9F * var16,
               0.4F,
               Col.alpha(var24, var10 * 0.35F),
               Col.alpha(var23, var10 * 0.45F)
            );
            float var62 = 7.5F * var16;
            int var63 = var14 ? -13315175 : -278748;
            float var36 = var14 ? 0.72F + 0.28F * (float)Math.sin(var6 * 0.008) : 0.85F;
            float var37 = 2.0F * var16;
            if (!Gfx.isUltraPerf()) {
               Gfx.circle(var0, var21 + var62 + var37, var22 + 6.8F * var16, var37 * 1.85F, Col.alpha(var63, var10 * 0.22F * var36));
            }

            Gfx.circle(var0, var21 + var62 + var37, var22 + 6.8F * var16, var37, Col.alpha(var63, var10 * var36));
            float var38 = 5.4F * var16;
            Gfx.text(
               var0,
               "LIVE TIMER",
               Ui.FB,
               var21 + var62 + var37 * 2.0F + 3.5F * var16,
               var22 + 4.4F * var16,
               var38,
               Col.alpha(ThemeRenderer.getTextMuted(), var10 * 0.95F)
            );
            String var39 = var14 ? "LIVE" : "PAUSE";
            float var40 = 5.0F * var16;
            float var41 = Gfx.textWidth(var39, Ui.FB, var40) + 6.5F * var16;
            float var42 = 8.2F * var16;
            float var43 = var21 + var19 - var62 - var41;
            float var44 = var22 + 3.0F * var16;
            float var45 = ThemeRenderer.radius(var42 * 0.5F, 1.5F);
            if (Gfx.isUltraPerf()) {
               Gfx.round(var0, var43, var44, var41, var42, var45, Col.alpha(var63, var10 * 0.22F));
               Gfx.roundOutline(var0, var43, var44, var41, var42, var45, 0.5F, Col.alpha(var63, var10 * 0.78F));
            } else {
               Gfx.roundGradient(var0, var43, var44, var41, var42, var45, Col.alpha(Col.lerp(var63, -1, 0.22F), var10 * 0.3F), Col.alpha(var63, var10 * 0.14F));
               Gfx.roundOutlineSpecular(
                  var0,
                  var43,
                  var44,
                  var41,
                  var42,
                  var45,
                  0.55F,
                  Col.alpha(Col.lerp(var63, -1, 0.3F), var10 * 0.88F),
                  Col.alpha(var63, var10 * 0.78F),
                  Col.alpha(var63, var10 * 0.6F),
                  Col.alpha(var63, var10 * 0.48F)
               );
            }

            Gfx.textCentered(var0, var39, Ui.FB, var43 + var41 * 0.5F, var44 + (var42 - var40) * 0.5F - 0.1F, var40, Col.alpha(var63, var10));
            int var46 = var29 ? Col.lerp(ThemeRenderer.getTextPrimary(), var32, Math.max(0.0F, 1.0F - var30) * 0.55F) : ThemeRenderer.getTextPrimary();
            float var47 = var22 + 13.8F * var16;
            Gfx.textCentered(var0, var15, Ui.FB, var21 + var19 * 0.5F, var47, var17, Col.alpha(var46, var10));
            if (var29) {
               String var48 = var25 != null ? var25.formattedText() : "+02:00 • Rp 2.000 [Alya_MC]";
               float var49 = Math.min(1.0F, var30 / 0.14F);
               float var50 = var30 > 0.72F ? Math.max(0.0F, 1.0F - (var30 - 0.72F) / 0.28F) : 1.0F;
               float var51 = var10 * Anim.easeOutCubic(var49) * Anim.easeOutCubic(var50);
               if (var51 > 0.03F) {
                  float var52 = 5.9F * var16;
                  String var53 = Gfx.ellipsize(var48, Ui.FB, var52, Math.max(var19 * 1.45F, 140.0F * var16));
                  float var54 = Math.max(54.0F * var16, Gfx.textWidth(var53, Ui.FB, var52) + 14.0F * var16);
                  float var55 = 13.5F * var16;
                  float var56 = (1.0F - Anim.easeOutCubic(var49)) * 6.0F * var16 + var30 * 5.0F * var16;
                  boolean var57 = var22 + var20 + var55 + 10.0F * var16 > var5;
                  float var58 = Math.max(4.0F, Math.min(var4 - var54 - 4.0F, var21 + (var19 - var54) * 0.5F));
                  float var59 = var57 ? var22 - var55 - 4.0F * var16 - var56 : var22 + var20 + 4.0F * var16 + var56 * 0.55F;
                  float var60 = ThemeRenderer.radius(var55 * 0.5F, 2.0F);
                  int var61 = var31 ? -298619 : -13315175;
                  if (!Gfx.isUltraPerf()) {
                     Gfx.glow(var0, var58, var59, var54, var55, var60, 3.0F * var16, Col.alpha(var61, var51 * 0.38F));
                  }

                  Gfx.roundGradient(
                     var0,
                     var58,
                     var59,
                     var54,
                     var55,
                     var60,
                     Col.alpha(ThemeRenderer.getPanelBg(), var51 * 0.9F),
                     Col.alpha(Col.lerp(ThemeRenderer.getPanelBgBottom(), var61, 0.24F), var51 * 0.92F)
                  );
                  Gfx.roundOutlineSpecular(
                     var0,
                     var58,
                     var59,
                     var54,
                     var55,
                     var60,
                     0.7F,
                     Col.alpha(Col.lerp(var61, -1, 0.3F), var51 * 0.92F),
                     Col.alpha(var61, var51 * 0.85F),
                     Col.alpha(var61, var51 * 0.65F),
                     Col.alpha(var61, var51 * 0.55F)
                  );
                  Gfx.textCentered(var0, var53, Ui.FB, var58 + var54 * 0.5F, var59 + (var55 - var52) * 0.5F - 0.15F, var52, Col.alpha(var61, var51));
               }
            }
         }
      } else {
         showAnim = 0.0F;
         StreamHudRenderer.clearBox(7);
      }
   }

   public static void clear() {
      showAnim = 0.0F;
      StreamHudRenderer.clearBox(7);
   }
}
