package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.util.Col;
import dev.nebulamusicmusic.util.Anim;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class HotbarStyle {
   private static float selX = Float.NaN;
   private static final int CURVE_POINTS = 33;
   private static final float[] WAVE_X = new float[CURVE_POINTS];
   private static final float[] WAVE_Y = new float[CURVE_POINTS];
   private static final float[] WAVE_X2 = new float[CURVE_POINTS];
   private static final float[] WAVE_Y2 = new float[CURVE_POINTS];

   private HotbarStyle() {
   }

   private static void drawBar(class_332 g, float x, float y, float w, float h, int customColor, UiTheme theme, int style) {
      if (style == 1 || style == 2) {
         float time = (float)Anim.seconds();
         float phase = time * (style == 1 ? 1.05F : 0.42F);
         int accent = ThemeRenderer.getAccent();
         int accent2 = ThemeRenderer.getAccentSecondary();
         int top = ThemeRenderer.getPanelBg();
         int bottom = ThemeRenderer.getPanelBgBottom();
         float radius = Math.min(h * 0.48F, style == 1 ? 8.5F : 10.0F);

         if (style == 1) {
            // Crystal Wave: one continuous liquid-glass body, with a living wave silhouette.
            int fillTop = Col.alpha(Col.lerp(top, 0xFFFFFFFF, 0.15F), 0.88F);
            int fillBottom = Col.alpha(Col.lerp(bottom, accent, 0.20F), 0.94F);
            Gfx.glow(g, x + w * 0.50F, y + h * 0.54F, w * 0.43F, h * 0.22F, 5.0F, 5.0F, Col.alpha(accent, 0.20F));
            Gfx.roundGradient(g, x, y + 1.0F, w, h - 2.0F, radius, fillTop, fillBottom);

            for (int i = 0; i < CURVE_POINTS; i++) {
               float t = i / (float)(CURVE_POINTS - 1);
               float envelope = (float)Math.sin(Math.PI * t);
               float wave = (float)Math.sin(t * Math.PI * 3.0F + phase) * 1.55F
                  + (float)Math.sin(t * Math.PI * 6.0F - phase * 0.72F) * 0.52F;
               WAVE_X[i] = x + 2.0F + (w - 4.0F) * t;
               WAVE_Y[i] = y + 2.0F + wave * envelope;
               WAVE_X2[i] = WAVE_X[i];
               WAVE_Y2[i] = y + h - 2.0F - wave * envelope * 0.72F;
            }
            if (!Gfx.isUltraPerf()) {
               Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 1.25F, Col.alpha(accent2, 0.88F));
               Gfx.bandPath(g, WAVE_X2, WAVE_Y2, CURVE_POINTS, 0.85F, Col.alpha(accent, 0.55F));
               float shine = (time * 0.19F) % 1.0F;
               float sx = x + 8.0F + shine * (w - 16.0F);
               Gfx.glow(g, sx, y + h * 0.24F, 9.0F, 1.2F, 5.0F, 3.0F, Col.alpha(0xFFFFFFFF, 0.34F));
               Gfx.band(g, sx - 9.0F, y + 3.0F, sx + 5.0F, y + 5.0F, 1.15F, Col.alpha(0xFFFFFFFF, 0.58F));
               Gfx.roundGradient(g, x + 2.0F, y + 1.5F, w - 4.0F, Math.max(2.0F, h * 0.30F), radius - 1.0F,
                  Col.alpha(0xFFFFFFFF, 0.17F), Col.alpha(0xFFFFFFFF, 0.015F));
               Gfx.roundOutlineSpecular(g, x, y + 1.0F, w, h - 2.0F, radius, 1.0F,
                  Col.alpha(0xFFE9FF, 0.98F), Col.alpha(accent2, 0.95F),
                  Col.alpha(accent, 0.84F), Col.alpha(accent2, 0.96F));
            } else {
               Gfx.roundOutline(g, x, y + 1.0F, w, h - 2.0F, radius, 0.8F, Col.alpha(accent, 0.78F));
            }
         } else {
            // Aurora Bar: a single seamless capsule with a violet-to-cyan aurora travelling through it.
            int auroraA = Col.lerp(top, accent, 0.26F);
            int auroraB = Col.lerp(bottom, 0xFF42D9FF, 0.36F);
            Gfx.glow(g, x + w * 0.50F, y + h * 0.50F, w * 0.46F, h * 0.30F, 7.0F, 5.0F, Col.alpha(accent2, 0.30F));
            Gfx.roundGradient(g, x, y, w, h, radius, Col.alpha(auroraA, 0.91F), Col.alpha(auroraB, 0.96F));
            if (!Gfx.isUltraPerf()) {
               for (int i = 0; i < CURVE_POINTS; i++) {
                  float t = i / (float)(CURVE_POINTS - 1);
                  float envelope = (float)Math.sin(Math.PI * t);
                  WAVE_X[i] = x + 3.0F + (w - 6.0F) * t;
                  WAVE_Y[i] = y + h * 0.42F + (float)Math.sin(t * Math.PI * 2.0F - phase) * h * 0.16F * envelope;
                  WAVE_X2[i] = WAVE_X[i];
                  WAVE_Y2[i] = y + h * 0.64F + (float)Math.sin(t * Math.PI * 2.0F + phase * 0.82F + 1.7F) * h * 0.12F * envelope;
               }
               Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, Math.max(1.1F, h * 0.10F), Col.alpha(accent2, 0.36F));
               Gfx.bandPath(g, WAVE_X2, WAVE_Y2, CURVE_POINTS, Math.max(0.8F, h * 0.065F), Col.alpha(0xFF75E9FF, 0.32F));
               float travel = (time * 0.12F) % 1.0F;
               float sx = x + 8.0F + travel * (w - 16.0F);
               Gfx.glow(g, sx, y + h * 0.42F, 14.0F, h * 0.24F, 8.0F, 5.0F, Col.alpha(0xFF8BEAFF, 0.52F));
               Gfx.band(g, sx - 12.0F, y + 3.0F, sx + 9.0F, y + 4.0F, 1.3F, Col.alpha(0xFFFFFFFF, 0.55F));
               Gfx.roundGradient(g, x + 2.0F, y + 1.0F, w - 4.0F, Math.max(2.0F, h * 0.34F), radius - 1.0F,
                  Col.alpha(0xFFFFFFFF, 0.20F), Col.alpha(0xFFFFFFFF, 0.01F));
               Gfx.roundOutlineSpecular(g, x, y, w, h, radius, 1.1F,
                  Col.alpha(accent, 0.98F), Col.alpha(0xFF8BEAFF, 0.98F),
                  Col.alpha(0xFF5ADFFF, 0.92F), Col.alpha(accent2, 0.96F));
            } else {
               Gfx.roundOutline(g, x, y, w, h, radius, 0.9F, Col.alpha(accent2, 0.88F));
            }
         }
      } else if (customColor != 0) {
         int color = -671088640 | customColor & 16777215;
         Gfx.round(g, x, y, w, h, 5.5F, color);
      } else {
         boolean ultra = Gfx.isUltraPerf();
         if (theme != UiTheme.RE_GLASS && theme != UiTheme.FOX_GLASS) {
            if (theme == UiTheme.MINIMALIST_LITE) {
               Gfx.round(g, x, y, w, h, 3.5F, Col.alpha(theme.panelBg, 0.9F));
               Gfx.roundOutline(g, x, y, w, h, 3.5F, 0.65F, Col.alpha(theme.borderNormal, 0.7F));
            } else {
               Gfx.round(g, x, y, w, h, 5.5F, Col.alpha(theme.panelBg, 0.9F));
               Gfx.roundOutline(g, x, y, w, h, 5.5F, 0.6F, Col.alpha(theme.borderNormal, 0.55F));
            }
         } else if (ultra) {
            Gfx.round(g, x, y, w, h, 6.5F, ThemeRenderer.getPanelBg());
            Gfx.roundOutline(g, x, y, w, h, 6.5F, 0.8F, ThemeRenderer.getBorder());
         } else {
            Gfx.roundGradient(g, x, y, w, h, 6.5F, ThemeRenderer.getReGlassPanelTop(), ThemeRenderer.getReGlassPanelBot());
            Gfx.roundGradient(g, x + 1.0F, y + 0.7F, w - 2.0F, Math.min(h * 0.42F, 9.0F), 5.5F,
               ThemeRenderer.isReGlassLight() ? 989855743 : 620756991, 16777215);
            Gfx.roundOutlineSpecular(g, x, y, w, h, 6.5F, 0.9F,
               ThemeRenderer.getReGlassRimTL(), ThemeRenderer.getReGlassRimTR(),
               ThemeRenderer.getReGlassRimBL(), ThemeRenderer.getReGlassRimBR());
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
               float var18 = style == 1 ? 7.5F : (style == 2 ? 9.0F : (var17 ? 4.0F : (var8 == UiTheme.MINIMALIST_LITE ? 2.0F : 3.0F)));
               float pulse = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 3.6F);
               int selectedFill = Col.alpha(ThemeRenderer.getAccent(), style == 1 ? 0.30F + pulse * 0.08F : 0.36F + pulse * 0.08F);
               if (style > 0 && !Gfx.isUltraPerf()) {
                  Gfx.glow(var0, var19 + 9.0F, var20 + 9.0F, 8.0F, 8.0F, 4.0F, 3.5F,
                     Col.alpha(style == 1 ? ThemeRenderer.getAccent() : ThemeRenderer.getAccentSecondary(), 0.20F + pulse * 0.12F));
               }
               Gfx.roundGradient(var0, var19, var20, var16, var16, var18,
                  style == 1 ? Col.alpha(ThemeRenderer.getAccent(), 0.36F + pulse * 0.10F) : (style == 2 ? Col.alpha(ThemeRenderer.getAccentSecondary(), 0.48F + pulse * 0.10F) : selectedFill),
                  style == 1 ? Col.alpha(ThemeRenderer.getAccentSecondary(), 0.26F) : (style == 2 ? Col.alpha(ThemeRenderer.getAccent(), 0.34F) : selectedFill));
               if (style > 0 && !Gfx.isUltraPerf()) {
                  Gfx.roundOutlineSpecular(var0, var19, var20, var16, var16, var18, 1.15F,
                     Col.alpha(0xFFFFFFFF, 0.92F), Col.alpha(ThemeRenderer.getAccent(), 0.98F),
                     Col.alpha(ThemeRenderer.getAccentSecondary(), 0.92F), Col.alpha(ThemeRenderer.getAccent(), 0.90F));
                  float sweep = (float)((Anim.seconds() * 0.55D) % 1.0D);
                  float shineX = var19 + 2.0F + sweep * 13.0F;
                  Gfx.band(var0, shineX, var20 + 2.0F, shineX + 3.5F, var20 + 8.0F, 0.8F, Col.alpha(0xFFFFFFFF, 0.40F + pulse * 0.20F));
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
