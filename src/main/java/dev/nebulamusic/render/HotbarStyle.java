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
         if (style == 2) {
            // Aurora Bar: keep the clean, straight capsule silhouette from reference #6.
            // The aurora is concentrated at both ends instead of deforming the bar into a wave.
            int panelTop = ThemeRenderer.getPanelBg();
            int panelBottom = ThemeRenderer.getPanelBgBottom();
            int violet = ThemeRenderer.getAccent();
            int cyan = 0xFF69DFFF;
            Gfx.glow(g, x + 7.0F, y + h * 0.52F, w * 0.19F, h * 0.42F, 9.0F, 6.0F,
               Col.alpha(violet, 0.42F));
            Gfx.glow(g, x + w - 7.0F, y + h * 0.52F, w * 0.19F, h * 0.42F, 9.0F, 6.0F,
               Col.alpha(cyan, 0.48F));
            Gfx.roundGradient(g, x, y, w, h, Math.min(10.0F, h * 0.46F),
               Col.alpha(Col.lerp(panelTop, violet, 0.22F), 0.94F),
               Col.alpha(Col.lerp(panelBottom, cyan, 0.24F), 0.96F));
            Gfx.roundGradient(g, x + 2.0F, y + 1.0F, w - 4.0F, Math.max(2.0F, h * 0.34F),
               Math.min(8.0F, h * 0.30F), Col.alpha(0xFFFFFFFF, 0.20F), Col.alpha(0xFFFFFFFF, 0.015F));
            if (!Gfx.isUltraPerf()) {
               Gfx.roundOutlineSpecular(g, x, y, w, h, Math.min(10.0F, h * 0.46F), 1.25F,
                  Col.alpha(0xFFF7F1FF, 0.98F), Col.alpha(violet, 0.96F),
                  Col.alpha(cyan, 0.98F), Col.alpha(0xFFB8F4FF, 0.92F));
               float travel = (float)((Anim.seconds() * 0.14D) % 1.0D);
               float shineX = x + 8.0F + travel * (w - 20.0F);
               Gfx.band(g, shineX, y + 2.0F, shineX + 10.0F, y + 3.0F, 1.0F,
                  Col.alpha(0xFFFFFFFF, 0.56F));
            } else {
               Gfx.roundOutline(g, x, y, w, h, Math.min(10.0F, h * 0.46F), 0.9F,
                  Col.alpha(cyan, 0.72F));
            }
         } else {
         float time = (float)Anim.seconds();
         float phase = time * (style == 1 ? 1.05F : 0.42F);
         int accent = ThemeRenderer.getAccent();
         int accent2 = ThemeRenderer.getAccentSecondary();
         int top = ThemeRenderer.getPanelBg();
         int bottom = ThemeRenderer.getPanelBgBottom();
         final int columns = 64;

         // Both presets share the same liquid-wave silhouette. Only the lighting
         // treatment changes, so Crystal Wave and Aurora Bar have identical geometry.
         for (int i = 0; i < columns; i++) {
            float t = (i + 0.5F) / columns;
            float envelope = (float)Math.sin(Math.PI * t);
            float wave = (float)Math.sin(t * Math.PI * 3.0F + phase) * 3.4F * envelope
               + (float)Math.sin(t * Math.PI * 6.0F - phase * 0.72F) * 0.95F * envelope;
            float cap = Math.min(h * 0.42F, Math.min(i + 1, columns - i) * (w / columns) * 0.75F);
            float columnTop = y + 1.0F + cap * 0.12F + wave;
            float columnBottom = y + h - 1.0F - cap * 0.12F - wave * 0.72F;
            float columnX = x + i * (w / columns);
            float columnW = w / columns + 0.65F;
            int baseTop = Col.alpha(Col.lerp(top, 0xFFFFFFFF, 0.13F), 0.90F);
            int baseBottom = Col.alpha(Col.lerp(bottom, accent, 0.20F), 0.94F);
            Gfx.gradientV(g, columnX, columnTop, columnW, Math.max(1.0F, columnBottom - columnTop), baseTop, baseBottom);
         }

         for (int i = 0; i < CURVE_POINTS; i++) {
            float t = i / (float)(CURVE_POINTS - 1);
            float envelope = (float)Math.sin(Math.PI * t);
            float wave = (float)Math.sin(t * Math.PI * 3.0F + phase) * 3.4F * envelope
               + (float)Math.sin(t * Math.PI * 6.0F - phase * 0.72F) * 0.95F * envelope;
            float cap = Math.min(h * 0.42F, Math.min(t, 1.0F - t) * w * 0.75F);
            WAVE_X[i] = x + w * t;
            WAVE_Y[i] = y + 1.0F + cap * 0.12F + wave;
            WAVE_X2[i] = WAVE_X[i];
            WAVE_Y2[i] = y + h - 1.0F - cap * 0.12F - wave * 0.72F;
         }

         int waveTint = style == 1 ? Col.alpha(accent2, 0.84F) : Col.alpha(0xFF8BEAFF, 0.78F);
         int lowerTint = style == 1 ? Col.alpha(accent, 0.58F) : Col.alpha(0xFF5ADFFF, 0.62F);
         Gfx.glow(g, x + w * 0.50F, y + h * 0.52F, w * 0.44F, h * 0.28F, 6.0F, 5.0F,
            Col.alpha(style == 1 ? accent : 0xFF66DFFF, 0.24F));
         if (!Gfx.isUltraPerf()) {
            Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 1.35F, waveTint);
            Gfx.bandPath(g, WAVE_X2, WAVE_Y2, CURVE_POINTS, 1.0F, lowerTint);
            float travel = (time * (style == 1 ? 0.19F : 0.12F)) % 1.0F;
            float sx = x + 8.0F + travel * (w - 16.0F);
            Gfx.glow(g, sx, y + h * (style == 1 ? 0.24F : 0.42F), 11.0F, h * 0.20F, 7.0F, 4.0F,
               Col.alpha(style == 1 ? 0xFFFFFFFF : 0xFF8BEAFF, 0.38F));
            Gfx.band(g, sx - 9.0F, y + 3.0F, sx + 7.0F, y + 5.0F, 1.2F,
               Col.alpha(0xFFFFFFFF, 0.56F));
            // Trace the actual animated silhouette; a rounded-rectangle rim
            // would cover the wave and make both presets look like vanilla capsules.
            Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 1.15F, Col.alpha(0xFFEFFFFF, 0.96F));
            Gfx.bandPath(g, WAVE_X2, WAVE_Y2, CURVE_POINTS, 1.05F,
               Col.alpha(style == 1 ? accent2 : 0xFF8BEAFF, 0.90F));
            Gfx.band(g, x + 1.0F, y + h * 0.38F, x + 1.0F, y + h * 0.62F, 1.0F, Col.alpha(0xFFEFFFFF, 0.72F));
            Gfx.band(g, x + w - 1.0F, y + h * 0.38F, x + w - 1.0F, y + h * 0.62F, 1.0F,
               Col.alpha(style == 1 ? accent : 0xFF5ADFFF, 0.78F));
         } else {
            Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 0.9F, Col.alpha(accent, 0.78F));
            Gfx.bandPath(g, WAVE_X2, WAVE_Y2, CURVE_POINTS, 0.75F, Col.alpha(accent2, 0.58F));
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
