package Dev.lyricszymu.gui.theme;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.Icons;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.util.Col;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import net.minecraft.class_332;

public final class ThemeRenderer {
   private static final int BLACK = -16777216;
   private static final int WHITE = -1;
   private static final int DARK_TEXT = -16052457;
   private static final int LG_RIM_TL = -285212673;
   private static final int LG_RIM_TR = 2059069181;
   private static final int LG_RIM_BL = 450951167;
   private static final int LG_RIM_BR = 0;
   private static final int LG_CARD_RIM_TL = -956301313;
   private static final int LG_CARD_RIM_TR = 1522198269;
   private static final int LG_CARD_RIM_TL_HOV = -218103809;
   private static final int LG_CARD_RIM_TR_HOV = -1696532481;
   private static final int LG_CARD_RIM_BL = 350287871;
   private static final int LG_SHEEN_TOP = 553648127;
   private static final int LG_SHEEN_BOT = 16777215;
   private static final int LG_CARD_SHEEN_TOP = 369098751;
   private static final int LG_CARD_SHEEN_HOV = 587202559;
   private static final int LG_LIP_LEFT = 956301311;
   private static final int LG_LIP_RIGHT = 280684285;
   private static final int LG_PRIMARY_TOP = -1206999575;
   private static final int LG_PRIMARY_BOT = -1727888185;
   private static final int LG_PRIMARY_TOP_HOV = -868696584;
   private static final int LG_PRIMARY_BOT_HOV = -1341217303;
   private static final int LG_PILL_BG = 906498596;
   private static final int LG_PILL_HOV = 1376921158;
   private static final int LG_INPUT_BG = 1107692828;
   private static final int LG_DIVIDER = 620756991;
   private static final int LG_CONT_TOP = 384365823;
   private static final int LG_CONT_BOT = 302519078;
   private static final int LG_CONT_RIM_TL = 1224736767;
   private static final int LG_CONT_RIM_TR = 582674173;
   private static final int LG_CONT_RIM_BL = 283179007;
   private static final int LG_ROW_TOP = 552137983;
   private static final int LG_ROW_BOT = 403445803;
   private static final int LG_ROW_HOV_TOP = 889192447;
   private static final int LG_ROW_HOV_BOT = 649783037;
   private static final int LG_ROW_ACT_TOP = 1278787064;
   private static final int LG_ROW_ACT_BOT = 784000765;
   private static final int LG_ROW_ACT_SHEEN = 620756991;
   private static final int LG_ROW_RIM_TL = 1157627903;
   private static final int LG_ROW_RIM_TR = 515565309;
   private static final int LG_ROW_RIM_TL_HOV = 2063597567;
   private static final int LG_ROW_RIM_TR_HOV = 1119545085;
   private static final int LG_ROW_RIM_TL_ACT = -419430401;
   private static final int LG_ROW_RIM_TR_ACT = -1719806980;
   private static final int LG_ROW_RIM_BL_ACT = 1021376511;
   private static final int LG_ACT_PILL_TOP = 552137983;
   private static final int LG_ACT_PILL_BOT = 369891371;
   private static final int LG_ACT_PILL_HOV_TOP = 956301311;
   private static final int LG_ACT_PILL_HOV_BOT = 683337469;
   private static final int LG_ACT_PILL_ON_TOP = 1647885816;
   private static final int LG_ACT_PILL_ON_BOT = 1108256233;
   private static final int LG_DANGER_TOP = 1492075588;
   private static final int LG_DANGER_BOT = 1018764316;
   private static final int LG_DANGER_HOV_TOP = 2096055364;
   private static final int LG_DANGER_HOV_BOT = 1524377126;
   private static final int LG_DANGER_RIM_TL = -855638017;
   private static final int LG_DANGER_RIM_TR = 2029823397;
   private static final int TERM_INPUT_BG = -335345659;
   private static final int TERM_SUB_PANEL_BG = -738064892;
   private static final int TERM_SURFACE_BG = -435743987;
   private static final int TERM_SURFACE_HOV = -301194729;
   private static final int TERM_SURFACE_ALT = -435611375;
   private static final int TERM_ROW_ACT_TOP = -301258214;
   private static final int TERM_ROW_ACT_BOT = -301524207;
   private static final int TERM_DARK_TEXT = -16575990;
   private static final int TERM_DIVIDER = 975372168;
   private static final int TERM_TRACK_BG = 908263304;
   private static final int TERM_DANGER_BG = -668333297;
   private static final int TERM_DANGER_HOV = -293988060;
   private static final int TERM_DANGER_BORDER = -855683731;

   private ThemeRenderer() {
   }

   /** Music Hub follows Nebula's single theme source. Liquid Glass is a renderer style toggle, not a separate theme. */
   public static UiTheme getTheme() {
      return NebulaConfig.get().liquidGlass ? UiTheme.LIQUID_GLASS : UiTheme.OBSIDIAN_GOLD;
   }

   private static int nebulaColor(int rgb, int alpha) {
      return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
   }

   private static Theme activeTheme() {
      return ThemeManager.current();
   }

   public static boolean isLiquidGlass() {
      return getTheme() == UiTheme.LIQUID_GLASS;
   }

   public static boolean isTerminal() {
      return getTheme() == UiTheme.TERMINAL;
   }

   public static float radius(float var0, float var1) {
      return isTerminal() ? var1 : var0;
   }

   public static int getAccent() {
      return nebulaColor(activeTheme().accent(), 255);
   }

   public static int getAccentSecondary() {
      return nebulaColor(activeTheme().accent2(), 255);
   }

   public static int getPanelBg() {
      return nebulaColor(activeTheme().bgTop(), 232);
   }

   public static int getPanelBgBottom() {
      return nebulaColor(activeTheme().bgBottom(), 244);
   }

   public static int getCardBg() {
      return nebulaColor(activeTheme().bgBottom(), 224);
   }

   public static int getCardBgHover() {
      return nebulaColor(activeTheme().bgTop(), 246);
   }

   public static int getBorder() {
      return nebulaColor(activeTheme().accent(), 116);
   }

   public static int getBorderHover() {
      return nebulaColor(activeTheme().accent2(), 190);
   }

   public static int getTextPrimary() {
      return 0xFFF4EEFF;
   }

   public static int getTextMuted() {
      return 0xFFA99BC7;
   }

   public static int getOnAccentText() {
      return 0xFFFFFFFF;
   }

   public static int getSurfaceBg() {
      return nebulaColor(activeTheme().bgBottom(), 208);
   }

   public static int getSurfaceHoverBg() {
      return nebulaColor(activeTheme().bgTop(), 232);
   }

   public static int getSurfaceAltBg() {
      return nebulaColor(activeTheme().bgTop(), 188);
   }

   public static int getSubPanelBg() {
      return nebulaColor(activeTheme().bgBottom(), 220);
   }

   public static int getTrackBg() {
      return nebulaColor(activeTheme().accent(), 72);
   }

   public static int getDangerBg(boolean var0) {
      UiTheme var1 = getTheme();
      if (var1 == UiTheme.TERMINAL) {
         return var0 ? -293988060 : -668333297;
      } else if (var1 == UiTheme.LIQUID_GLASS) {
         return var0 ? 2096055364 : 1492075588;
      } else {
         return var0 ? -2349530 : -14541264;
      }
   }

   public static int getDangerBorder() {
      return 0xAFFF657A;
   }

   public static int getPillBg(boolean var0, boolean var1) {
      UiTheme var2 = getTheme();
      if (var2 == UiTheme.LIQUID_GLASS) {
         return var0 ? (var1 ? -868696584 : -1206999575) : (var1 ? 1376921158 : 906498596);
      } else if (var2 == UiTheme.TERMINAL) {
         return var0 ? getAccent() : (var1 ? -301194729 : -435743987);
      } else {
         return var0 ? getAccent() : (var1 ? getCardBgHover() : getCardBg());
      }
   }

   public static int getPillText(boolean var0) {
      return var0 ? 0xFFFFFFFF : getTextMuted();
   }

   public static int getInputBg() {
      return nebulaColor(activeTheme().bgBottom(), 236);
   }

   public static int getDividerColor() {
      return nebulaColor(activeTheme().accent2(), 74);
   }

   /** Shared low-cost animated reflection for the legacy LyricsZymu glass surfaces. */
   private static void drawAnimatedGlassHighlight(class_332 g, float x, float y, float w, float h, float radius, float alpha) {
      if (Gfx.isUltraPerf() || w < 36.0F || h < 18.0F || alpha <= 0.01F) {
         return;
      }

      long now = System.currentTimeMillis();
      float phase = (now % 5600L) / 5600.0F;
      float pulse = 0.55F + 0.45F * (float)Math.sin(now / 1350.0D);
      float sweepW = Math.min(68.0F, Math.max(18.0F, w * 0.16F));
      float sweepX = x + radius + (w - radius * 2.0F - sweepW) * phase;
      float topY = y + 2.0F;

      // Moving specular ribbon and a finer highlight core.
      Gfx.gradientH(g, sweepX, topY, sweepW, 2.2F,
         Col.alpha(0x00FFFFFF, alpha * 0.04F),
         Col.alpha(0xFFFFFFFF, alpha * 0.18F * pulse));
      Gfx.gradientH(g, sweepX + sweepW * 0.28F, topY + 0.6F, sweepW * 0.42F, 0.8F,
         Col.alpha(0x00FFFFFF, alpha * 0.02F),
         Col.alpha(0xFFFFFFFF, alpha * 0.22F * pulse));

      // Subtle animated edge map along the upper bevel.
      int segments = Math.max(4, Math.min(12, (int)(w / 42.0F)));
      float usable = Math.max(1.0F, w - radius * 2.0F);
      for (int i = 0; i < segments; i++) {
         float t0 = i / (float)segments;
         float t1 = (i + 1) / (float)segments;
         float wave0 = (float)Math.sin(now / 360.0D + t0 * Math.PI * 3.0D);
         float wave1 = (float)Math.sin(now / 360.0D + t1 * Math.PI * 3.0D);
         float envelope = (float)Math.sin(Math.PI * (t0 + t1) * 0.5D);
         float yy0 = topY + wave0 * envelope * 0.65F;
         float yy1 = topY + wave1 * envelope * 0.65F;
         Gfx.line(g, x + radius + usable * t0, yy0, x + radius + usable * t1, yy1,
            0.65F, Col.alpha(0xFFFFFFFF, alpha * 0.10F * pulse));
      }
   }

   public static void drawPanel(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      UiTheme var7 = getTheme();
      boolean var8 = Gfx.isUltraPerf();
      if (var8 && var7 != UiTheme.TERMINAL) {
         Gfx.round(var0, var1, var2, var3, var4, Math.min(var5, 8.0F), Col.alpha(getPanelBg(), var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, Math.min(var5, 8.0F), 0.8F, Col.alpha(getBorder(), var6));
      } else {
         switch (var7) {
            case LIQUID_GLASS:
               float var11 = Math.max(var5, 18.0F);
               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(getPanelBg(), var6), Col.alpha(getPanelBgBottom(), var6));
               float var12 = Math.min(var4 * 0.34F, 44.0F);
               if (var12 > 10.0F && var3 > 12.0F) {
                  Gfx.roundGradient(var0, var1 + 1.2F, var2 + 1.2F, var3 - 2.4F, var12, Math.max(6.0F, var11 - 1.2F), Col.alpha(553648127, var6), 16777215);
               }

               if (var3 > var11 * 2.0F + 8.0F) {
                  Gfx.gradientH(var0, var1 + var11, var2 + 1.0F, var3 - var11 * 2.0F, 1.0F, Col.alpha(956301311, var6), Col.alpha(280684285, var6));
               }

               Gfx.roundOutlineSpecular(
                  var0, var1, var2, var3, var4, var11, 1.15F, Col.alpha(-285212673, var6), Col.alpha(2059069181, var6), Col.alpha(450951167, var6), 0
               );
               drawAnimatedGlassHighlight(var0, var1, var2, var3, var4, var11, var6);
               break;
            case TERMINAL:
               float var9 = Math.min(var5, 3.5F);
               if (!var8) {
                  Gfx.glow(var0, var1, var2, var3, var4, var9, 5.0F, Col.alpha(getAccent(), var6 * 0.28F));
               }

               Gfx.roundGradient(var0, var1, var2, var3, var4, var9, Col.alpha(getPanelBg(), var6), Col.alpha(getPanelBgBottom(), var6));
               if (!var8 && var3 > 24.0F) {
                  Gfx.gradientH(
                     var0,
                     var1 + 2.0F,
                     var2 + 1.0F,
                     var3 - 4.0F,
                     1.4F,
                     Col.alpha(getAccent(), var6 * 0.85F),
                     Col.alpha(getAccentSecondary(), var6 * 0.45F)
                  );
               }

               Gfx.roundOutline(var0, var1, var2, var3, var4, var9, 0.95F, Col.alpha(getBorder(), var6));
               if (!var8 && var3 > 20.0F && var4 > 20.0F) {
                  int var10 = Col.alpha(getAccent(), var6 * 0.9F);
                  Gfx.rect(var0, var1, var2, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1, var2, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1 + var3 - 8.0F, var2, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1 + var3 - 1.2F, var2, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1, var2 + var4 - 1.2F, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1, var2 + var4 - 8.0F, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1 + var3 - 8.0F, var2 + var4 - 1.2F, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1 + var3 - 1.2F, var2 + var4 - 8.0F, 1.2F, 8.0F, var10);
               }
               break;
            case MINIMALIST_LITE:
               Gfx.round(var0, var1, var2, var3, var4, 10.0F, Col.alpha(getPanelBg(), var6));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 10.0F, 0.7F, Col.alpha(getBorder(), var6));
               break;
            default:
               Gfx.shadow(var0, var1, var2, var3, var4, var5, 15.0F, Col.alpha(-16777216, var6 * 0.68F));
               Gfx.glow(var0, var1, var2, var3, var4, var5, 6.0F, Col.alpha(getAccent(), var6 * 0.28F));
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(getPanelBg(), var6), Col.alpha(getPanelBgBottom(), var6));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 1.1F, Col.alpha(getBorder(), var6 * 0.92F));
         }
      }
   }

   public static void drawCard(class_332 var0, float var1, float var2, float var3, float var4, boolean var5, float var6) {
      drawCard(var0, var1, var2, var3, var4, 8.0F, var5, var6);
   }

   public static void drawCard(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7) {
      UiTheme var8 = getTheme();
      int var9 = var6 ? getCardBgHover() : getCardBg();
      int var10 = var6 ? getBorderHover() : getBorder();
      boolean var11 = Gfx.isUltraPerf() || var8.isFlat;
      if (var8 == UiTheme.TERMINAL) {
         float var15 = Math.min(var5, 2.5F);
         Gfx.round(var0, var1, var2, var3, var4, var15, Col.alpha(var9, var7));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var15, var6 ? 0.85F : 0.6F, Col.alpha(var10, var7));
         if (var4 > 10.0F) {
            Gfx.rect(var0, var1 + 0.5F, var2 + 3.0F, 1.5F, Math.max(4.0F, var4 - 6.0F), Col.alpha(var6 ? getAccent() : getBorder(), var7 * 0.9F));
         }
      } else if (var11) {
         Gfx.round(var0, var1, var2, var3, var4, Math.min(var5, 6.0F), Col.alpha(var9, var7));
         Gfx.roundOutline(var0, var1, var2, var3, var4, Math.min(var5, 6.0F), 0.6F, Col.alpha(var10, var7));
      } else {
         switch (var8) {
            case LIQUID_GLASS:
               float var12 = Math.min(Math.max(var5, 12.0F), Math.min(var3, var4) * 0.48F);
               int var13 = var6 ? 1074402859 : 637798676;
               Gfx.roundGradient(var0, var1, var2, var3, var4, var12, Col.alpha(var9, var7), Col.alpha(var13, var7));
               float var14 = Math.min(var4 * 0.36F, 26.0F);
               if (var14 > 6.0F && var3 > 10.0F) {
                  Gfx.roundGradient(
                     var0, var1 + 1.0F, var2 + 1.0F, var3 - 2.0F, var14, Math.max(4.0F, var12 - 1.0F), Col.alpha(var6 ? 587202559 : 369098751, var7), 16777215
                  );
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var12,
                  1.0F,
                  Col.alpha(var6 ? -218103809 : -956301313, var7),
                  Col.alpha(var6 ? -1696532481 : 1522198269, var7),
                  Col.alpha(350287871, var7),
                  0
               );
               drawAnimatedGlassHighlight(var0, var1, var2, var3, var4, var12, var7 * 0.78F);
               break;
            case MINIMALIST_LITE:
               Gfx.round(var0, var1, var2, var3, var4, 6.0F, Col.alpha(var9, var7));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 6.0F, 0.6F, Col.alpha(var10, var7));
               break;
            default:
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var9, var7), Col.alpha(Col.darken(var9, 0.14F), var7));
               if (var6) {
                  Gfx.glow(var0, var1, var2, var3, var4, var5, 3.0F, Col.alpha(getAccent(), var7 * 0.24F));
               }

               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, var6 ? 0.9F : 0.55F, Col.alpha(var10, var7));
         }
      }
   }

   public static void drawPill(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, float var8) {
      UiTheme var9 = getTheme();
      boolean var10 = Gfx.isUltraPerf() || var9.isFlat;
      if (var9 == UiTheme.TERMINAL) {
         float var13 = Math.min(var5, 2.5F);
         int var12 = var6 ? (var7 ? Col.brighten(getAccent(), 0.08F) : getAccent()) : (var7 ? -301194729 : -435743987);
         if (!var10 && var6) {
            Gfx.glow(var0, var1, var2, var3, var4, var13, 2.5F, Col.alpha(getAccent(), var8 * 0.28F));
         }

         Gfx.round(var0, var1, var2, var3, var4, var13, Col.alpha(var12, var8));
         Gfx.roundOutline(
            var0,
            var1,
            var2,
            var3,
            var4,
            var13,
            !var6 && !var7 ? 0.55F : 0.8F,
            Col.alpha(var6 ? getAccent() : (var7 ? getBorderHover() : getBorder()), var8)
         );
      } else if (!var10 && var9 == UiTheme.LIQUID_GLASS) {
         if (var6) {
            int accentTop = Col.alpha(getAccent(), var8);
            int accentBottom = Col.alpha(getAccentSecondary(), var8);
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, accentTop, accentBottom);
            Gfx.roundGradient(
               var0, var1 + 0.8F, var2 + 0.8F, var3 - 1.6F, Math.min(var4 * 0.38F, 8.0F),
               Math.max(2.0F, var5 - 1.0F), Col.alpha(0x66FFFFFF, var8), Col.alpha(0x00FFFFFF, var8)
            );
            Gfx.roundOutlineSpecular(
               var0, var1, var2, var3, var4, var5, 0.95F,
               Col.alpha(getAccent(), var8 * 0.72F), Col.alpha(getAccentSecondary(), var8 * 0.78F),
               Col.alpha(350287871, var8), 0
            );
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var7 ? 1376921158 : 906498596, var8), Col.alpha(604244244, var8));
            Gfx.roundOutlineSpecular(
               var0,
               var1,
               var2,
               var3,
               var4,
               var5,
               0.85F,
               Col.alpha(var7 ? -218103809 : -956301313, var8),
               Col.alpha(var7 ? -1696532481 : 1522198269, var8),
               Col.alpha(350287871, var8),
               0
            );
         }
      } else {
         int var11 = var6 ? getAccent() : (var7 ? getCardBgHover() : getCardBg());
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var11, var8));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.55F, Col.alpha(var6 ? getAccent() : (var7 ? getBorderHover() : getBorder()), var8));
      }
   }

   public static void drawGlassContainer(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      UiTheme var7 = getTheme();
      if (var7 == UiTheme.TERMINAL) {
         float var10 = Math.min(var5, 3.0F);
         Gfx.round(var0, var1, var2, var3, var4, var10, Col.alpha(-738064892, var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var10, 0.8F, Col.alpha(getBorder(), var6 * 0.9F));
         if (var3 > 16.0F) {
            Gfx.gradientH(
               var0, var1 + 2.0F, var2 + 1.0F, var3 - 4.0F, 1.0F, Col.alpha(getAccent(), var6 * 0.55F), Col.alpha(getAccentSecondary(), var6 * 0.25F)
            );
         }
      } else if (var7 != UiTheme.LIQUID_GLASS) {
         drawCard(var0, var1, var2, var3, var4, var5, false, var6);
      } else {
         float var8 = Math.min(Math.max(var5, 12.0F), Math.min(var3, var4) * 0.48F);
         if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var1, var2, var3, var4, var8, Col.alpha(384365823, var6));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var8, 0.75F, Col.alpha(1224736767, var6));
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var8, Col.alpha(384365823, var6), Col.alpha(302519078, var6));
            float var9 = Math.min(var4 * 0.14F, 24.0F);
            if (var9 > 6.0F && var3 > 12.0F) {
               Gfx.roundGradient(var0, var1 + 1.0F, var2 + 1.0F, var3 - 2.0F, var9, Math.max(4.0F, var8 - 1.0F), Col.alpha(318767103, var6), 16777215);
            }

            Gfx.roundOutlineSpecular(
               var0, var1, var2, var3, var4, var8, 1.0F, Col.alpha(1224736767, var6), Col.alpha(582674173, var6), Col.alpha(283179007, var6), 0
            );
         }
      }
   }

   public static void drawGlassRowCard(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, int var8, float var9
   ) {
      UiTheme var10 = getTheme();
      if (var10 == UiTheme.TERMINAL) {
         float var15 = Math.min(var5, 2.0F);
         if (var6) {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var15, Col.alpha(-301258214, var9), Col.alpha(-301524207, var9));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var15, 0.85F, Col.alpha(var8 != 0 ? var8 : getAccent(), var9 * 0.95F));
            Gfx.rect(var0, var1 + 0.6F, var2 + 2.5F, 2.0F, Math.max(4.0F, var4 - 5.0F), Col.alpha(var8 != 0 ? var8 : getAccent(), var9));
         } else {
            Gfx.round(var0, var1, var2, var3, var4, var15, Col.alpha(var7 ? -301194729 : -435743987, var9));
            Gfx.roundOutline(
               var0,
               var1,
               var2,
               var3,
               var4,
               var15,
               var7 ? 0.75F : 0.45F,
               Col.alpha(var7 ? getBorderHover() : getBorder(), var9 * (var7 ? 0.9F : 0.55F))
            );
         }
      } else if (var10 != UiTheme.LIQUID_GLASS) {
         int var14 = getCardBg();
         int var18 = var6 ? Col.lerp(var14, var8, 0.25F) : (var7 ? getCardBgHover() : var14);
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var18, var9));
         if (var6) {
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.8F, Col.alpha(var8, var9));
         } else {
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.5F, Col.alpha(var7 ? getBorderHover() : getBorder(), var9));
         }
      } else {
         float var11 = Math.min(Math.max(var5, 7.0F), Math.min(var3, var4) * 0.45F);
         if (Gfx.isUltraPerf()) {
            int var17 = var6 ? 1278787064 : (var7 ? 889192447 : 552137983);
            Gfx.round(var0, var1, var2, var3, var4, var11, Col.alpha(var17, var9));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var11, var6 ? 0.9F : 0.7F, Col.alpha(var6 ? -419430401 : 1157627903, var9));
         } else {
            if (var6) {
               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(1278787064, var9), Col.alpha(784000765, var9));
               float var12 = Math.min(var4 * 0.44F, 14.0F);
               if (var12 > 4.0F && var3 > 8.0F) {
                  Gfx.roundGradient(var0, var1 + 0.8F, var2 + 0.8F, var3 - 1.6F, var12, Math.max(3.0F, var11 - 1.0F), Col.alpha(620756991, var9), 16777215);
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var11,
                  1.0F,
                  Col.alpha(-419430401, var9),
                  Col.alpha(-1719806980, var9),
                  Col.alpha(1021376511, var9),
                  Col.alpha(674807288, var9)
               );
            } else {
               int var16 = var7 ? 889192447 : 552137983;
               int var13 = var7 ? 649783037 : 403445803;
               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(var16, var9), Col.alpha(var13, var9));
               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var11,
                  0.9F,
                  Col.alpha(var7 ? 2063597567 : 1157627903, var9),
                  Col.alpha(var7 ? 1119545085 : 515565309, var9),
                  Col.alpha(350287871, var9),
                  0
               );
            }
         }
      }
   }

   public static void drawGlassActionPill(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, boolean var8, int var9, float var10
   ) {
      UiTheme var11 = getTheme();
      if (var11 == UiTheme.TERMINAL) {
         float var16 = Math.min(var5, 2.0F);
         int var14;
         int var18;
         if (var8) {
            var18 = var7 ? -293988060 : -668333297;
            var14 = -855683731;
         } else if (var6) {
            var18 = var7 ? Col.brighten(var9, 0.1F) : var9;
            var14 = var9;
         } else {
            var18 = var7 ? -301194729 : -435743987;
            var14 = var7 ? getBorderHover() : getBorder();
         }

         Gfx.round(var0, var1, var2, var3, var4, var16, Col.alpha(var18, var10));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var16, !var6 && !var7 && !var8 ? 0.5F : 0.75F, Col.alpha(var14, var10));
      } else if (var11 != UiTheme.LIQUID_GLASS) {
         int var15 = var8
            ? (var6 ? (var7 ? -1096636 : -4645860) : (var7 ? -2349530 : getCardBg()))
            : (var6 ? (var7 ? Col.brighten(var9, 0.1F) : var9) : (var7 ? getCardBgHover() : getCardBg()));
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var15, var10));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.55F, Col.alpha(var6 ? var9 : (var7 ? getBorderHover() : getBorder()), var10));
      } else {
         float var12 = Math.min(var5, Math.min(var3, var4) * 0.48F);
         if (Gfx.isUltraPerf()) {
            int var17 = var8 && (var6 || var7) ? (var7 ? 2096055364 : 1492075588) : (var6 ? 1647885816 : (var7 ? 956301311 : 552137983));
            Gfx.round(var0, var1, var2, var3, var4, var12, Col.alpha(var17, var10));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var12, 0.75F, Col.alpha(var6 ? -419430401 : 1157627903, var10));
         } else {
            if (!var8 || !var6 && !var7) {
               if (var6) {
                  Gfx.roundGradient(
                     var0, var1, var2, var3, var4, var12, Col.alpha(var7 ? -868696584 : 1647885816, var10), Col.alpha(var7 ? -1341217303 : 1108256233, var10)
                  );
                  float var13;
                  if (var3 >= 36.0F && (var13 = Math.min(var4 * 0.44F, 8.0F)) > 3.0F) {
                     Gfx.roundGradient(var0, var1 + 0.8F, var2 + 0.8F, var3 - 1.6F, var13, Math.max(2.0F, var12 - 1.0F), Col.alpha(687865855, var10), 16777215);
                  }

                  Gfx.roundOutlineSpecular(
                     var0,
                     var1,
                     var2,
                     var3,
                     var4,
                     var12,
                     0.95F,
                     Col.alpha(-419430401, var10),
                     Col.alpha(-1719806980, var10),
                     Col.alpha(1021376511, var10),
                     Col.alpha(607698424, var10)
                  );
               } else if (!var7 && var3 < 68.0F && var4 <= 28.0F) {
                  Gfx.round(var0, var1, var2, var3, var4, var12, Col.alpha(469838683, var10));
                  Gfx.roundOutlineSpecular(
                     var0, var1, var2, var3, var4, var12, 0.85F, Col.alpha(1157627903, var10), Col.alpha(515565309, var10), Col.alpha(350287871, var10), 0
                  );
               } else {
                  Gfx.roundGradient(
                     var0, var1, var2, var3, var4, var12, Col.alpha(var7 ? 956301311 : 552137983, var10), Col.alpha(var7 ? 683337469 : 369891371, var10)
                  );
                  Gfx.roundOutlineSpecular(
                     var0,
                     var1,
                     var2,
                     var3,
                     var4,
                     var12,
                     0.85F,
                     Col.alpha(var7 ? 2063597567 : 1157627903, var10),
                     Col.alpha(var7 ? 1119545085 : 515565309, var10),
                     Col.alpha(350287871, var10),
                     0
                  );
               }
            } else {
               Gfx.roundGradient(
                  var0, var1, var2, var3, var4, var12, Col.alpha(var7 ? 2096055364 : 1492075588, var10), Col.alpha(var7 ? 1524377126 : 1018764316, var10)
               );
               Gfx.roundOutlineSpecular(
                  var0, var1, var2, var3, var4, var12, 0.9F, Col.alpha(-855638017, var10), Col.alpha(2029823397, var10), Col.alpha(687646117, var10), 0
               );
            }
         }
      }
   }

   public static void drawButton(
      class_332 var0, float var1, float var2, float var3, float var4, String var5, String var6, boolean var7, boolean var8, float var9, float var10
   ) {
      UiTheme var11 = getTheme();
      boolean var12 = Gfx.isUltraPerf() || var11.isFlat;
      float var13 = var12 ? 1.0F : 1.0F - var9 * 0.06F + (var8 ? 0.02F : 0.0F);
      float var14 = var3 * var13;
      float var15 = var4 * var13;
      float var16 = var1 + (var3 - var14) / 2.0F;
      float var17 = var2 + (var4 - var15) / 2.0F;
      float var18 = var11 == UiTheme.TERMINAL ? 2.5F : var15 / 2.0F;
      if (!var12 && var11 == UiTheme.LIQUID_GLASS) {
         drawPill(var0, var16, var17, var14, var15, var18, var7, var8, var10);
         float var23 = var16 + 8.0F;
         if (var6 != null) {
            Icons.draw(var0, var6, var16 + 10.0F, var17 + var15 / 2.0F, 8.0F, Col.alpha(-1, var10));
            var23 += 10.0F;
         }

         if (var5 != null) {
            Gfx.text(var0, Gfx.ellipsize(var5, Ui.FB, 7.4F, Math.max(0.0F, var3 - (var6 != null ? 30.0F : 16.0F))), Ui.FB, var23, var17 + (var15 - 7.4F) / 2.0F - 0.3F, 7.4F, Col.alpha(-1, var10));
         }
      } else {
         int var19 = var7 ? getAccent() : (var11 == UiTheme.TERMINAL ? -435743987 : getCardBg());
         int var20 = var8 ? Col.brighten(var19, 0.12F) : var19;
         if (!var12 && var7 && (var8 || var11 == UiTheme.TERMINAL)) {
            Gfx.glow(
               var0, var16, var17, var14, var15, var18, var11 == UiTheme.TERMINAL ? 2.5F : 3.5F, Col.alpha(getAccent(), var10 * (var8 ? 0.4F : 0.2F))
            );
         }

         if (!var12 && var7 && var11 != UiTheme.MINIMALIST_LITE && var11 != UiTheme.TERMINAL) {
            Gfx.roundGradient(var0, var16, var17, var14, var15, var18, Col.alpha(var20, var10), Col.alpha(getAccentSecondary(), var10));
         } else {
            Gfx.round(var0, var16, var17, var14, var15, var18, Col.alpha(var20, var10));
         }

         if (!var7 || var11 == UiTheme.TERMINAL) {
            Gfx.roundOutline(
               var0,
               var16,
               var17,
               var14,
               var15,
               var18,
               var11 == UiTheme.TERMINAL ? 0.75F : 0.65F,
               Col.alpha(var7 ? getAccent() : (var8 ? getBorderHover() : getBorder()), var10)
            );
         }

         int var21 = var7 ? (var11 == UiTheme.TERMINAL ? -16575990 : -16052457) : getTextPrimary();
         float var22 = var16 + 8.0F;
         if (var6 != null) {
            Icons.draw(var0, var6, var16 + 10.0F, var17 + var15 / 2.0F, 8.0F, Col.alpha(var21, var10));
            var22 += 10.0F;
         }

         if (var5 != null) {
            Gfx.text(var0, Gfx.ellipsize(var5, Ui.FB, 7.4F, Math.max(0.0F, var3 - (var6 != null ? 30.0F : 16.0F))), Ui.FB, var22, var17 + (var15 - 7.4F) / 2.0F - 0.3F, 7.4F, Col.alpha(var21, var10));
         }
      }
   }

   public static void drawRipple(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, double var9, float var11) {
      UiTheme var12 = getTheme();
      if (var12.supportsRipple && !Gfx.isUltraPerf() && !(var9 < 0.0) && !(var9 >= 0.55)) {
         float var13 = (float)(var9 / 0.55);
         float var14 = 6.0F + var13 * (Math.max(var3, var4) * 1.15F);
         float var15 = 1.0F - var13;
         var0.method_44379((int)var1, (int)var2, (int)Math.ceil(var1 + var3), (int)Math.ceil(var2 + var4));
         Gfx.circle(var0, (float)var5, (float)var7, var14, Col.alpha(getAccent(), var11 * 0.22F * var15));
         if (var12.specularRim != 0) {
            Gfx.circle(var0, (float)var5, (float)var7, Math.max(1.0F, var14 - 3.5F), Col.alpha(var12.specularRim, var11 * 0.18F * var15));
         }

         var0.method_44380();
      }
   }

   public static void drawThemeBadge(class_332 var0, float var1, float var2, float var3, float var4, boolean var5, float var6) {
      UiTheme var7 = getTheme();
      boolean var8 = Gfx.isUltraPerf() || var7.isFlat;
      float var9 = var7 == UiTheme.TERMINAL ? 2.5F : var4 / 2.0F;
      if (!var8 && var7 == UiTheme.LIQUID_GLASS) {
         drawPill(var0, var1, var2, var3, var4, var9, false, var5, var6);
      } else {
         int var10 = var5 ? getCardBgHover() : getCardBg();
         int var11 = var5 ? getBorderHover() : getBorder();
         Gfx.round(var0, var1, var2, var3, var4, var9, Col.alpha(var10, var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var9, 0.7F, Col.alpha(var11, var6));
      }

      float var13 = 2.7F;
      float var14 = var1 + 8.0F;
      float var12 = var2 + var4 / 2.0F;
      if (var7 == UiTheme.TERMINAL) {
         Gfx.round(var0, var14 - 2.5F, var12 - 2.5F, 5.0F, 5.0F, 1.0F, Col.alpha(getAccent(), var6));
         Gfx.round(var0, var14 + 1.5F, var12 - 1.8F, 3.6F, 3.6F, 0.8F, Col.alpha(getAccentSecondary(), var6 * 0.9F));
      } else {
         Gfx.circle(var0, var14, var12, var13, Col.alpha(getAccent(), var6));
         if (getAccentSecondary() != getAccent() && !var8) {
            Gfx.circle(var0, var14 + 3.4F, var12, var13 * 0.72F, Col.alpha(getAccentSecondary(), var6 * 0.88F));
         }
      }

      Gfx.text(var0, activeTheme().name(), Ui.FB, var1 + 16.5F, var2 + (var4 - 6.0F) / 2.0F - 0.2F, 6.0F, Col.alpha(getTextPrimary(), var6));
   }
}
