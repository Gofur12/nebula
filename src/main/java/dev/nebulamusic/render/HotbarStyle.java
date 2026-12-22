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
   private static final float[] WAVE_X = new float[25];
   private static final float[] WAVE_Y = new float[25];

   private HotbarStyle() {
   }

   private static void drawBar(class_332 var0, float var1, float var2, float var3, float var4, int var5, UiTheme var6, int style) {
      if (style == 1 || style == 2) {
         float radius = style == 1 ? Math.min(var4 * 0.48F, 11.0F) : Math.min(var4 * 0.34F, 7.0F);
         int fillTop = var5 != 0 ? (0xD9000000 | var5 & 0xFFFFFF) : (style == 1 ? 0xD9152442 : 0xD91A1645);
         int fillBottom = var5 != 0 ? (0xE6000000 | var5 & 0xFFFFFF) : (style == 1 ? 0xE60A1730 : 0xE60B102B);
         Gfx.roundGradient(var0, var1, var2, var3, var4, radius, fillTop, fillBottom);
         if (style == 1) {
            // Crystal Wave: a cool glass surface with a flowing, curved specular ribbon.
            Gfx.roundGradient(var0, var1 + 1.0F, var2 + 0.8F, var3 - 2.0F, Math.min(var4 * 0.52F, 10.0F),
               Math.max(2.0F, radius - 1.5F), 0x4DFFFFFF, 0x00FFFFFF);
            if (!Gfx.isUltraPerf()) {
               for (int i = 0; i < 25; i++) {
                  float t = i / 24.0F;
                  WAVE_X[i] = var1 + 5.0F + (var3 - 10.0F) * t;
                  WAVE_Y[i] = var2 + var4 * 0.43F + (float)Math.sin(t * Math.PI * 2.0F) * Math.min(2.4F, var4 * 0.12F);
               }
               Gfx.bandPath(var0, WAVE_X, WAVE_Y, 25, 1.15F, 0x9B72E8FF);
               Gfx.band(var0, var1 + 8.0F, var2 + 2.0F, var1 + var3 * 0.42F, var2 + 1.5F, 1.0F, 0x8EFFFFFF);
               Gfx.glow(var0, var1 + var3 * 0.72F, var2 + var4 * 0.55F, 3.0F, 2.0F, 3.0F, 4.0F, 0x5573D9FF);
            }
         } else {
            // Aurora Bar: layered violet-to-cyan aurora bands over a deeper glass base.
            Gfx.roundGradient(var0, var1 + 1.0F, var2 + 1.0F, var3 - 2.0F, var4 - 2.0F,
               Math.max(2.0F, radius - 1.0F), 0x553E2D91, 0x0022C9E8);
            if (!Gfx.isUltraPerf()) {
               Gfx.glow(var0, var1 + var3 * 0.28F, var2 + var4 * 0.52F, var3 * 0.28F, var4 * 0.18F, 5.0F, 5.0F, 0x503C5BFF);
               Gfx.glow(var0, var1 + var3 * 0.70F, var2 + var4 * 0.42F, var3 * 0.22F, var4 * 0.16F, 5.0F, 5.0F, 0x4540DFFF);
               Gfx.gradientH(var0, var1 + 5.0F, var2 + var4 - 3.0F, var3 - 10.0F, 1.0F, 0xB45C42D8, 0xB43DD9E8);
               Gfx.band(var0, var1 + 7.0F, var2 + 3.0F, var1 + var3 - 7.0F, var2 + 3.0F, 0.8F, 0x65FFFFFF);
            }
         }
         if (!Gfx.isUltraPerf()) {
            Gfx.roundOutlineSpecular(var0, var1, var2, var3, var4, radius, style == 1 ? 1.15F : 1.35F,
               style == 1 ? 0xB8E7FFFF : 0xB89B8BFF, style == 1 ? 0x8063CFFF : 0xB84DDBE8,
               style == 1 ? 0x7045A9E8 : 0x805C4CCF, style == 1 ? 0x8C8BEFFF : 0xB83A9CCF);
         } else {
            Gfx.roundOutline(var0, var1, var2, var3, var4, radius, 0.9F, style == 1 ? 0x997ADFFF : 0x9984BFFF);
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
               int selectedFill = style == 1 ? 0x583CBEF0 : (style == 2 ? 0x604F38D8 : Col.alpha(var10, var17 ? 0.28F : 0.22F));
               Gfx.roundGradient(var0, var19, var20, var16, var16, var18,
                  style == 1 ? 0x6545D9FF : (style == 2 ? 0x704C42D9 : selectedFill),
                  style == 1 ? 0x353C78E8 : (style == 2 ? 0x5040C8D8 : selectedFill));
               if (style > 0 && !Gfx.isUltraPerf()) {
                  Gfx.roundOutlineSpecular(var0, var19, var20, var16, var16, var18, 1.1F,
                     style == 1 ? 0xD8E9FFFF : 0xD5B6A5FF,
                     style == 1 ? 0xB65BCBFF : 0xB94ADCE8,
                     style == 1 ? 0x8A4D9FE8 : 0x925B4BCF,
                     style == 1 ? 0xB98CEBFF : 0xB63D9ECF);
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
