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
            // Aurora Bar: a calm glass capsule filled with moving, layered aurora curtains.
            float time = (float)Anim.seconds();
            float pulse = 0.5F + 0.5F * (float)Math.sin(time * 1.7F);
            int panelTop = ThemeRenderer.getPanelBg();
            int panelBottom = ThemeRenderer.getPanelBgBottom();
            int violet = 0xFF9B72FF;
            int cyan = 0xFF65E8FF;
            int mint = 0xFF71FFD2;
            int blue = 0xFF648BFF;

            Gfx.glow(g, x + w * 0.28F, y + h * 0.52F, w * 0.30F, h * 0.48F, 9.0F, 5.0F,
               Col.alpha(violet, 0.30F + pulse * 0.08F));
            Gfx.glow(g, x + w * 0.70F, y + h * 0.48F, w * 0.32F, h * 0.48F, 9.0F, 5.0F,
               Col.alpha(cyan, 0.34F + pulse * 0.08F));
            drawAngularAuroraPanel(g, x, y, w, h,
               Col.alpha(Col.lerp(panelTop, 0xFF172A48, 0.34F), 0.96F),
               Col.alpha(Col.lerp(panelBottom, 0xFF172C50, 0.30F), 0.98F),
               violet, cyan);
            // A narrow specular strip replaces the rounded capsule highlight.
            Gfx.band(g, x + 9.0F, y + 2.0F, x + w * 0.42F, y + 2.0F, 1.0F,
               Col.alpha(0xFFFFFFFF, 0.32F));
            Gfx.band(g, x + w * 0.62F, y + 2.0F, x + w - 9.0F, y + 2.0F, 0.8F,
               Col.alpha(cyan, 0.24F));

            if (!Gfx.isUltraPerf()) {
               // Three independent flowing curtains create the characteristic northern-light ribbons.
               for (int ribbon = 0; ribbon < 3; ribbon++) {
                  float speed = 0.34F + ribbon * 0.10F;
                  float phase = time * speed + ribbon * 2.15F;
                  for (int i = 0; i < CURVE_POINTS; i++) {
                     float t = i / (float)(CURVE_POINTS - 1);
                     float envelope = (float)Math.sin(Math.PI * t);
                     WAVE_X[i] = x + 4.0F + (w - 8.0F) * t;
                     float drift = (float)Math.sin(t * Math.PI * (2.0F + ribbon) + phase) * h * 0.15F;
                     float fold = (float)Math.sin(t * Math.PI * 5.0F - phase * 0.65F) * h * 0.075F;
                     WAVE_Y[i] = y + h * (0.28F + ribbon * 0.13F) + (drift + fold) * envelope;
                  }
                  int tint = ribbon == 0 ? violet : (ribbon == 1 ? cyan : mint);
                  Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 4.2F,
                     Col.alpha(tint, 0.13F + pulse * 0.04F));
                  Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 2.0F,
                     Col.alpha(tint, 0.42F + pulse * 0.12F));
                  Gfx.bandPath(g, WAVE_X, WAVE_Y, CURVE_POINTS, 0.9F,
                     Col.alpha(0xFFEFFFFF, 0.68F));
               }

               // Slow luminous sweep and scattered aurora particles.
               float sweep = (float)((time * 0.105D) % 1.0D);
               float sweepX = x + 7.0F + sweep * (w - 14.0F);
               Gfx.glow(g, sweepX, y + h * 0.46F, 13.0F, h * 0.42F, 8.0F, 5.0F,
                  Col.alpha(cyan, 0.38F));
               Gfx.band(g, sweepX - 5.0F, y + 2.0F, sweepX + 5.0F, y + h - 2.0F, 1.0F,
                  Col.alpha(0xFFFFFFFF, 0.48F));
               for (int i = 0; i < 7; i++) {
                  float seed = i * 0.6180339F;
                  float drift = (float)((time * (0.035D + i * 0.004D) + seed) % 1.0D);
                  float px = x + 7.0F + drift * (w - 14.0F);
                  float py = y + h * (0.22F + 0.56F * (0.5F + 0.5F * (float)Math.sin(time * 0.8F + i * 2.4F)));
                  float twinkle = 0.35F + 0.45F * (0.5F + 0.5F * (float)Math.sin(time * 2.2F + i * 1.7F));
                  Gfx.glow(g, px, py, 1.6F, 1.6F, 3.0F, 2.0F,
                     Col.alpha(i % 2 == 0 ? 0xFFFFFFFF : mint, twinkle));
               }

               // Chamfered four-sided rim: Aurora keeps a glass silhouette without a capsule shape.
               Gfx.band(g, x + 7.0F, y + 0.8F, x + w - 7.0F, y + 0.8F, 1.1F,
                  Col.alpha(0xFFF8FFFF, 0.88F));
               Gfx.band(g, x + 7.0F, y + h - 0.8F, x + w - 7.0F, y + h - 0.8F, 1.1F,
                  Col.alpha(mint, 0.90F));
               Gfx.band(g, x + 0.8F, y + 5.0F, x + 0.8F, y + h - 5.0F, 1.1F,
                  Col.alpha(violet, 0.94F));
               Gfx.band(g, x + w - 0.8F, y + 5.0F, x + w - 0.8F, y + h - 5.0F, 1.1F,
                  Col.alpha(cyan, 0.98F));
               Gfx.band(g, x + 0.8F, y + 5.0F, x + 7.0F, y + 0.8F, 1.1F,
                  Col.alpha(violet, 0.94F));
               Gfx.band(g, x + w - 7.0F, y + 0.8F, x + w - 0.8F, y + 5.0F, 1.1F,
                  Col.alpha(cyan, 0.98F));
               Gfx.band(g, x + 0.8F, y + h - 5.0F, x + 7.0F, y + h - 0.8F, 1.1F,
                  Col.alpha(violet, 0.90F));
               Gfx.band(g, x + w - 7.0F, y + h - 0.8F, x + w - 0.8F, y + h - 5.0F, 1.1F,
                  Col.alpha(mint, 0.90F));
            } else {
               // Lightweight fallback keeps the Aurora identity on low-end devices.
               Gfx.roundOutline(g, x, y, w, h, Math.min(10.0F, h * 0.46F), 0.9F,
                  Col.alpha(cyan, 0.78F));
               Gfx.band(g, x + 4.0F, y + h * 0.34F, x + w - 4.0F, y + h * 0.34F, 1.0F,
                  Col.alpha(mint, 0.52F));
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


   private static void drawAngularAuroraPanel(class_332 g, float x, float y, float w, float h,
                                                   int top, int bottom, int violet, int cyan) {
      // Bevelled scanline fill. The ends are cut diagonally instead of rounded.
      int rows = Math.max(8, (int)h);
      float bevel = Math.min(7.0F, h * 0.34F);
      for (int row = 0; row < rows; row++) {
         float t = row / (float)Math.max(1, rows - 1);
         float edge = row < bevel ? bevel - row : (row >= rows - bevel ? row - (rows - bevel - 1) : 0.0F);
         float left = x + edge;
         float width = w - edge * 2.0F;
         if (width > 0.0F) {
            Gfx.gradientV(g, left, y + row * (h / rows), width, h / rows + 0.8F,
               Col.alpha(top, 0.96F), Col.alpha(bottom, 0.98F));
         }
      }
      Gfx.band(g, x + bevel, y + 0.8F, x + w - bevel, y + 0.8F, 1.0F, Col.alpha(0xFFFFFFFF, 0.42F));
      Gfx.band(g, x + bevel, y + h - 0.8F, x + w - bevel, y + h - 0.8F, 1.0F, Col.alpha(cyan, 0.56F));
      Gfx.band(g, x + 0.8F, y + bevel, x + 0.8F, y + h - bevel, 1.0F, Col.alpha(violet, 0.74F));
      Gfx.band(g, x + w - 0.8F, y + bevel, x + w - 0.8F, y + h - bevel, 1.0F, Col.alpha(cyan, 0.82F));
      Gfx.band(g, x + 0.8F, y + bevel, x + bevel, y + 0.8F, 1.0F, Col.alpha(violet, 0.84F));
      Gfx.band(g, x + w - bevel, y + 0.8F, x + w - 0.8F, y + bevel, 1.0F, Col.alpha(cyan, 0.88F));
      Gfx.band(g, x + 0.8F, y + h - bevel, x + bevel, y + h - 0.8F, 1.0F, Col.alpha(violet, 0.76F));
      Gfx.band(g, x + w - bevel, y + h - 0.8F, x + w - 0.8F, y + h - bevel, 1.0F, Col.alpha(cyan, 0.88F));
   }

   private static void drawAngularSelection(class_332 g, float x, float y, float size, int top, int bottom, int rimA, int rimB, boolean aurora) {
      // Scanline-filled polygon: no rounded-rectangle primitive, so the silhouette stays angular.
      for (int row = 0; row < 18; row++) {
         float inset;
         if (aurora) {
            inset = row < 3 ? 4.0F - row : (row > 14 ? row - 14.0F : 1.0F);
         } else {
            inset = row < 5 ? 5.0F - row : (row > 12 ? row - 12.0F : 0.0F);
         }
         float left = x + inset;
         float width = 18.0F - inset * 2.0F;
         if (width > 0.0F) {
            Gfx.gradientV(g, left, y + row, width, 1.15F,
               Col.alpha(top, 0.88F), Col.alpha(bottom, 0.78F));
         }
      }
      // Bevelled polygon rim and cut corners.
      if (aurora) {
         Gfx.band(g, x + 4, y + 1, x + 14, y + 1, 1.15F, Col.alpha(rimA, 0.98F));
         Gfx.band(g, x + 1, y + 4, x + 1, y + 14, 1.15F, Col.alpha(rimA, 0.92F));
         Gfx.band(g, x + 4, y + 17, x + 14, y + 17, 1.15F, Col.alpha(rimB, 0.96F));
         Gfx.band(g, x + 17, y + 4, x + 17, y + 14, 1.15F, Col.alpha(rimB, 0.96F));
         Gfx.band(g, x + 1, y + 4, x + 4, y + 1, 1.15F, Col.alpha(rimA, 0.96F));
         Gfx.band(g, x + 14, y + 1, x + 17, y + 4, 1.15F, Col.alpha(rimB, 0.96F));
         Gfx.band(g, x + 1, y + 14, x + 4, y + 17, 1.15F, Col.alpha(rimA, 0.96F));
         Gfx.band(g, x + 14, y + 17, x + 17, y + 14, 1.15F, Col.alpha(rimB, 0.96F));
      } else {
         Gfx.band(g, x + 5, y, x + 13, y, 1.2F, Col.alpha(0xFFFFFFFF, 0.98F));
         Gfx.band(g, x, y + 5, x, y + 13, 1.2F, Col.alpha(rimA, 0.98F));
         Gfx.band(g, x + 5, y + 18, x + 13, y + 18, 1.2F, Col.alpha(rimB, 0.98F));
         Gfx.band(g, x + 18, y + 5, x + 18, y + 13, 1.2F, Col.alpha(rimA, 0.98F));
         Gfx.band(g, x, y + 5, x + 5, y, 1.2F, Col.alpha(rimA, 0.98F));
         Gfx.band(g, x + 13, y, x + 18, y + 5, 1.2F, Col.alpha(rimB, 0.98F));
         Gfx.band(g, x, y + 13, x + 5, y + 18, 1.2F, Col.alpha(rimA, 0.98F));
         Gfx.band(g, x + 13, y + 18, x + 18, y + 13, 1.2F, Col.alpha(rimB, 0.98F));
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
               // Selection geometry follows the chosen hotbar skin:
               // Crystal Wave uses a crisp cut-glass corner; Aurora uses a soft luminous capsule.
               float var18 = style == 1 ? 4.2F : (style == 2 ? 8.0F : (var17 ? 4.0F : (var8 == UiTheme.MINIMALIST_LITE ? 2.0F : 3.0F)));
               float pulse = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 3.6F);
               if (style == 2) {
                  int violet = 0xFF9B72FF;
                  int cyan = 0xFF65E8FF;
                  int mint = 0xFF71FFD2;
                  Gfx.glow(var0, var19 + 9.0F, var20 + 9.0F, 9.0F, 8.0F, 5.0F, 4.0F,
                     Col.alpha(cyan, 0.30F + pulse * 0.10F));
                  drawAngularSelection(var0, var19, var20, var16,
                     Col.lerp(violet, cyan, 0.35F), Col.lerp(cyan, mint, 0.45F),
                     violet, mint, true);
                  if (!Gfx.isUltraPerf()) {
                     float flow = (float)((Anim.seconds() * 0.7D) % 1.0D);
                     float sx = var19 + 3.0F + flow * 11.0F;
                     Gfx.band(var0, sx, var20 + 4.0F, sx + 2.0F, var20 + 14.0F, 1.0F,
                        Col.alpha(0xFFFFFFFF, 0.72F + pulse * 0.16F));
                  }
               } else if (style == 1) {
                  int crystalA = ThemeRenderer.getAccent();
                  int crystalB = ThemeRenderer.getAccentSecondary();
                  Gfx.glow(var0, var19 + 9.0F, var20 + 9.0F, 8.0F, 8.0F, 4.0F, 3.5F,
                     Col.alpha(crystalB, 0.28F + pulse * 0.10F));
                  drawAngularSelection(var0, var19, var20, var16,
                     Col.lerp(crystalA, 0xFFFFFFFF, 0.18F), Col.lerp(crystalB, crystalA, 0.35F),
                     crystalA, crystalB, false);
                  Gfx.band(var0, var19 + 5.0F, var20 + 2.0F, var19 + 13.0F, var20 + 2.0F,
                     0.9F, Col.alpha(0xFFFFFFFF, 0.68F));
               } else {
                  int selectedFill = Col.alpha(ThemeRenderer.getAccent(), 0.36F + pulse * 0.08F);
                  Gfx.roundGradient(var0, var19, var20, var16, var16, var18, selectedFill, selectedFill);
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
