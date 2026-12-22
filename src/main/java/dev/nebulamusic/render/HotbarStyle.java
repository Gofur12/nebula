package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class HotbarStyle {
   private static float selX = Float.NaN;
   private static final float[] WAVE_X = new float[13];
   private static final float[] WAVE_Y = new float[13];

   private HotbarStyle() {
   }

   private static void drawBar(class_332 var0, float var1, float var2, float var3, float var4, int var5, UiTheme var6, int style) {
      if (style == 1) {
         int accent = ThemeRenderer.getAccent();
         int accent2 = ThemeRenderer.getAccentSecondary();
         int panelTop = ThemeRenderer.getPanelBg();
         int panelBottom = ThemeRenderer.getPanelBgBottom();
         if (var3 > 40.0F) {
            // Crystal Wave: nine separate floating crystal tiles; the silhouette is no longer the stock bar.
            for (int slot = 0; slot < 9; slot++) {
               float sx = var1 + slot * 20.0F + 1.0F;
               float sy = var2 + 1.0F + (float)Math.sin(slot * 0.72F) * 0.65F;
               Gfx.roundGradient(var0, sx, sy, 18.0F, var4 - 2.0F, 6.5F,
                  Col.alpha(Col.lerp(panelTop, 0xFFFFFFFF, 0.10F), 0.78F),
                  Col.alpha(Col.lerp(panelBottom, accent, 0.16F), 0.88F));
               Gfx.roundOutline(var0, sx, sy, 18.0F, var4 - 2.0F, 6.5F, 0.8F, Col.alpha(accent, 0.68F));
               if (!Gfx.isUltraPerf()) {
                  Gfx.band(var0, sx + 3.0F, sy + 2.0F, sx + 14.0F, sy + 2.0F, 0.65F, 0x70FFFFFF);
               }
            }
            if (!Gfx.isUltraPerf()) {
               for (int i = 0; i < 13; i++) {
                  float t = i / 12.0F;
                  WAVE_X[i] = var1 + 3.0F + (var3 - 6.0F) * t;
                  WAVE_Y[i] = var2 + var4 - 1.2F + (float)Math.sin(t * Math.PI * 2.0F) * 1.1F;
               }
               Gfx.bandPath(var0, WAVE_X, WAVE_Y, 13, 1.05F, Col.alpha(accent2, 0.82F));
            }
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, 8.0F, panelTop, panelBottom);
            Gfx.roundOutline(var0, var1, var2, var3, var4, 8.0F, 1.0F, Col.alpha(accent, 0.82F));
         }
      } else if (style == 2) {
         int accent = ThemeRenderer.getAccent();
         int accent2 = ThemeRenderer.getAccentSecondary();
         int panelTop = ThemeRenderer.getPanelBg();
         int panelBottom = ThemeRenderer.getPanelBgBottom();
         if (var3 > 40.0F) {
            // Aurora Bar: three wide floating modules with a raised centre bridge and aurora gradient.
            float moduleGap = 3.0F;
            float moduleW = (var3 - moduleGap * 2.0F) / 3.0F;
            for (int module = 0; module < 3; module++) {
               float mx = var1 + module * (moduleW + moduleGap);
               float my = var2 + (module == 1 ? 0.0F : 2.0F);
               float mh = var4 - (module == 1 ? 0.0F : 4.0F);
               int tintA = Col.lerp(panelTop, module == 0 ? accent : accent2, 0.22F);
               int tintB = Col.lerp(panelBottom, module == 0 ? accent2 : accent, 0.34F);
               Gfx.roundGradient(var0, mx, my, moduleW, mh, 9.0F, Col.alpha(tintA, 0.86F), Col.alpha(tintB, 0.94F));
               Gfx.roundOutline(var0, mx, my, moduleW, mh, 9.0F, 1.0F, Col.alpha(module == 1 ? accent : accent2, 0.82F));
               if (!Gfx.isUltraPerf()) {
                  Gfx.glow(var0, mx + moduleW * 0.5F, my + mh * 0.55F, moduleW * 0.28F, 2.0F, 4.0F, 3.0F,
                     Col.alpha(module == 1 ? accent2 : accent, 0.32F));
                  Gfx.band(var0, mx + 7.0F, my + 2.2F, mx + moduleW - 7.0F, my + 2.2F, 0.7F, 0x72FFFFFF);
               }
            }
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, 10.0F,
               Col.alpha(Col.lerp(panelTop, accent, 0.26F), 0.9F), Col.alpha(Col.lerp(panelBottom, accent2, 0.34F), 0.96F));
            Gfx.roundOutline(var0, var1, var2, var3, var4, 10.0F, 1.1F, Col.alpha(accent2, 0.88F));
         }
      } else if (var5 != 0) {
         int var8 = -671088640 | var5 & 16777215;
         Gfx.round(var0, var1, var2, var3, var4, 5.5F, var8);
      } else {
         boolean var7 = Gfx.isUltraPerf();
         if (var6 != UiTheme.RE_GLASS && var6 != UiTheme.FOX_GLASS) {
            if (var6 == UiTheme.MINIMALIST_LITE) {
               Gfx.round(var0, var1, var2, var3, var4, 3.5F, Col.alpha(var6.panelBg, 0.9F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 3.5F, 0.65F, Col.alpha(var6.borderNormal, 0.7F));
            } else {
               Gfx.round(var0, var1, var2, var3, var4, 5.5F, Col.alpha(var6.panelBg, 0.9F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 5.5F, 0.6F, Col.alpha(var6.borderNormal, 0.55F));
            }
         } else {
            if (var7) {
               Gfx.round(var0, var1, var2, var3, var4, 6.5F, ThemeRenderer.getPanelBg());
               Gfx.roundOutline(var0, var1, var2, var3, var4, 6.5F, 0.8F, ThemeRenderer.getBorder());
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, 6.5F, ThemeRenderer.getReGlassPanelTop(), ThemeRenderer.getReGlassPanelBot());
               Gfx.roundGradient(
                  var0,
                  var1 + 1.0F,
                  var2 + 0.7F,
                  var3 - 2.0F,
                  Math.min(var4 * 0.42F, 9.0F),
                  5.5F,
                  ThemeRenderer.isReGlassLight() ? 989855743 : 620756991,
                  16777215
               );
               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  6.5F,
                  0.9F,
                  ThemeRenderer.getReGlassRimTL(),
                  ThemeRenderer.getReGlassRimTR(),
                  ThemeRenderer.getReGlassRimBL(),
                  ThemeRenderer.getReGlassRimBR()
               );
            }
         }
      }
   }

   public static boolean draw(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5) {
      NebulaConfig var6 = ConfigManager.get();
      if (var6.customHotbar && "minecraft".equals(var1.method_12836())) {
         String var7 = var1.method_12832();
         UiTheme var8 = ThemeRenderer.getTheme();
         int var9 = var6.hotbarColor;
         int var10 = var9 != 0 ? var9 | 0xFF000000 : ThemeRenderer.getAccent() | 0xFF000000;
         int var11 = var6.hotbarBarColor;
         int style = Math.max(0, Math.min(2, var6.hotbarStyle));
         switch (var7) {
            case "hud/hotbar":
               drawBar(var0, var2, var3, var4, var5, var11, var8, style);
               return true;
            case "hud/hotbar_selection":
               float var19 = var2 + 3.0F;
               float var20 = var3 + 3.0F;
               float var16 = 18.0F;
               boolean var17 = var8 == UiTheme.RE_GLASS || var8 == UiTheme.FOX_GLASS;
               float var18 = style == 1 ? 7.0F : (style == 2 ? 9.0F : (var17 ? 4.0F : (var8 == UiTheme.MINIMALIST_LITE ? 2.0F : 3.0F)));
               int selectedFill = Col.alpha(ThemeRenderer.getAccent(), style == 1 ? 0.32F : 0.38F);
               Gfx.roundGradient(var0, var19, var20, var16, var16, var18,
                  style == 1 ? Col.alpha(ThemeRenderer.getAccent(), 0.44F) : (style == 2 ? Col.alpha(ThemeRenderer.getAccentSecondary(), 0.52F) : selectedFill),
                  style == 1 ? Col.alpha(ThemeRenderer.getAccentSecondary(), 0.28F) : (style == 2 ? Col.alpha(ThemeRenderer.getAccent(), 0.34F) : selectedFill));
               if (style > 0 && !Gfx.isUltraPerf()) {
                  Gfx.roundOutlineSpecular(var0, var19, var20, var16, var16, var18, 1.1F,
                     Col.alpha(ThemeRenderer.getAccent(), 0.96F), Col.alpha(ThemeRenderer.getAccentSecondary(), 0.92F),
                     Col.alpha(ThemeRenderer.getAccentSecondary(), 0.72F), Col.alpha(ThemeRenderer.getAccent(), 0.86F));
                  if (style == 2) {
                     Gfx.glow(var0, var19 + 9.0F, var20 + 9.0F, 1.5F, 1.5F, 3.0F, 3.0F, 0x704C9DFF);
                  }
               } else if (var17 && !Gfx.isUltraPerf()) {
                  Gfx.roundOutlineSpecular(var0, var19, var20, var16, var16, var18, 1.0F,
                     ThemeRenderer.getReGlassCardRimTL(true), Col.alpha(var10, 0.95F),
                     Col.alpha(ThemeRenderer.getAccentSecondary(), 0.65F), Col.alpha(var10, 0.45F));
               } else {
                  Gfx.roundOutline(var0, var19, var20, var16, var16, var18, 1.0F, Col.alpha(var10, 0.95F));
               }

               return true;
            case "hud/hotbar_offhand_left":
            case "hud/hotbar_offhand_right":
               float var14 = var7.endsWith("left") ? var2 : var2 + var4 - 22;
               float var15 = var3 + 1.0F;
               drawBar(var0, var14, var15 - 1.0F, 22.0F, 22.0F, var11, var8, style);
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }
}
