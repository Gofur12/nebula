package dev.nebulamusicmusic.gui.theme;

import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_332;

public final class SeasonalUiArt {
   private static final int PARTICLE_COUNT = 22;
   public static final int XMAS_TINT_RGB = 926779;
   public static final int XMAS_BOT_RGB = 530216;
   public static final int XMAS_ACCENT = -8530948;
   public static final int XMAS_GOLD = -139193;
   public static final int XMAS_SNOW = -984577;
   public static final int BEACH_TINT_RGB = 667192;
   public static final int BEACH_BOT_RGB = 2759954;
   public static final int BEACH_ACCENT = -13773633;
   public static final int BEACH_GOLD = -278748;
   public static final int BEACH_FOAM = -3343375;
   public static final int BEACH_SAND = -137590;
   public static final int HALLO_TINT_RGB = 1707054;
   public static final int HALLO_BOT_RGB = 853272;
   public static final int HALLO_ORANGE = -34278;
   public static final int HALLO_GREEN = -11870592;
   public static final int HALLO_PEACH = -148876;

   private SeasonalUiArt() {
   }

   public static boolean isSeasonal(UiTheme var0) {
      return var0 == UiTheme.CHRISTMAS_FROST || var0 == UiTheme.TROPICAL_BEACH || var0 == UiTheme.HALLOWEEN_NEON;
   }

   public static void drawPanelDecor(class_332 var0, UiTheme var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
      if (var0 != null && isSeasonal(var1) && !(var7 <= 0.03F) && !Gfx.isUltraPerf() && !(var4 < 18.0F) && !(var5 < 10.0F)) {
         float var9 = Math.min(var4 * 0.22F, Math.max(3.5F, var6 * 0.65F));
         float var10 = Math.max(4.0F, var4 - var9 * 2.0F);
         switch (var1) {
            case CHRISTMAS_FROST:
               drawChristmasTrim(var0, var2, var3, var4, var5, var9, var10, var6, var7, var8);
               break;
            case TROPICAL_BEACH:
               drawBeachTrim(var0, var2, var3, var4, var5, var9, var10, var6, var7, var8);
               break;
            case HALLOWEEN_NEON:
               drawHalloweenTrim(var0, var2, var3, var4, var5, var9, var10, var6, var7, var8);
         }
      }
   }

   private static void drawChristmasTrim(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9
   ) {
      float var10 = var9 ? 1.8F : Math.min(3.2F, Math.max(2.0F, var4 * 0.08F));
      float var11 = var1 + var5;
      Gfx.roundGradient(
         var0,
         var11,
         var2 - 0.2F,
         var6,
         var10,
         Math.min(1.6F, var10 * 0.5F),
         Col.alpha(-984577, var8 * (var9 ? 0.72F : 0.85F)),
         Col.alpha(-8530948, var8 * (var9 ? 0.22F : 0.3F))
      );
      if (var6 > 28.0F) {
         int var12 = var9 ? Math.min(4, Math.max(2, (int)(var6 / 38.0F))) : Math.min(7, Math.max(3, (int)(var6 / 46.0F)));
         float var13 = var6 / (var12 + 1);

         for (int var14 = 1; var14 <= var12; var14++) {
            float var15 = var11 + var13 * var14;
            float var16 = var9 ? 7.0F : 11.0F;
            float var17 = var9 ? 1.8F : 2.6F;
            Gfx.round(var0, var15 - var16 * 0.5F, var2 - 0.6F, var16, var17, var17 * 0.5F, Col.alpha(-984577, var8 * 0.7F));
         }
      }

      if (var4 >= 16.0F && var3 >= 42.0F) {
         float var18 = var9 ? 3.2F : 5.2F;
         float var20 = var9 ? 2.2F : 3.8F;
         int var21 = Col.alpha(-4528387, var8 * 0.55F);
         Gfx.rect(var0, var1 + var5 + 3.0F, var2 + 1.4F, 1.4F, var18, var21);
         Gfx.rect(var0, var1 + var5 + 3.3F, var2 + 1.4F + var18, 0.8F, var20 * 0.45F, Col.alpha(-984577, var8 * 0.42F));
         Gfx.rect(var0, var1 + var5 + 6.5F, var2 + 1.4F, 1.1F, var20, Col.alpha(-2034946, var8 * 0.46F));
         float var22 = var1 + var3 - var5 - 4.4F;
         Gfx.rect(var0, var22, var2 + 1.4F, 1.4F, var18 * 0.9F, var21);
         Gfx.rect(var0, var22 - 3.2F, var2 + 1.4F, 1.1F, var20 * 0.85F, Col.alpha(-2034946, var8 * 0.44F));
      }

      if (var6 > 24.0F) {
         float var19 = Math.min(var6 * 0.36F, 54.0F);
         Gfx.gradientH(var0, var1 + (var3 - var19) * 0.5F, var2 + var4 - 1.1F, var19 * 0.5F, 0.9F, 16638023, Col.alpha(-139193, var8 * 0.52F));
         Gfx.gradientH(var0, var1 + var3 * 0.5F, var2 + var4 - 1.1F, var19 * 0.5F, 0.9F, Col.alpha(-139193, var8 * 0.52F), 16638023);
      }

      if (!var9 && var3 >= 90.0F && var4 >= 42.0F) {
         drawTinySnowStar(var0, var1 + var3 - 10.5F, var2 + 10.0F, 2.2F, Col.alpha(-984577, var8 * 0.52F));
      }
   }

   private static void drawBeachTrim(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9
   ) {
      float var10 = var1 + var5;
      Gfx.gradientH(var0, var10, var2 + 0.6F, var6 * 0.5F, var9 ? 1.1F : 1.5F, Col.alpha(-3343375, var8 * 0.78F), Col.alpha(-13773633, var8 * 0.58F));
      Gfx.gradientH(
         var0, var10 + var6 * 0.5F, var2 + 0.6F, var6 * 0.5F, var9 ? 1.1F : 1.5F, Col.alpha(-13773633, var8 * 0.58F), Col.alpha(-278748, var8 * 0.42F)
      );
      if (var6 > 32.0F) {
         int var11 = var9 ? Math.min(4, Math.max(2, (int)(var6 / 36.0F))) : Math.min(8, Math.max(3, (int)(var6 / 42.0F)));
         float var12 = var6 / (var11 + 1);

         for (int var13 = 1; var13 <= var11; var13++) {
            float var14 = var10 + var12 * var13;
            float var15 = var2 + 1.8F + (var13 % 2 == 0 ? 0.5F : 0.0F);
            Gfx.round(var0, var14 - 3.5F, var15, 7.0F, 1.0F, 0.5F, Col.alpha(-3343375, var8 * (var9 ? 0.34F : 0.44F)));
         }
      }

      float var16 = var9 ? Math.min(5.0F, var4 * 0.28F) : Math.min(11.0F, var4 * 0.2F);
      if (var16 > 2.5F && var3 > 20.0F) {
         Gfx.roundGradient(
            var0,
            var1 + 1.0F,
            var2 + var4 - var16 - 0.6F,
            var3 - 2.0F,
            var16,
            Math.max(2.0F, var7 - 1.0F),
            16096779,
            Col.alpha(-680437, var8 * (var9 ? 0.14F : 0.16F))
         );
      }

      if (var6 > 20.0F) {
         Gfx.gradientH(var0, var10, var2 + var4 - 1.1F, var6 * 0.5F, 0.95F, Col.alpha(-13773633, var8 * 0.32F), Col.alpha(-278748, var8 * 0.64F));
         Gfx.gradientH(var0, var10 + var6 * 0.5F, var2 + var4 - 1.1F, var6 * 0.5F, 0.95F, Col.alpha(-278748, var8 * 0.64F), Col.alpha(-137590, var8 * 0.52F));
      }

      if (!var9 && var3 >= 90.0F && var4 >= 42.0F) {
         Gfx.circle(var0, var1 + var3 - 10.0F, var2 + var4 - 9.0F, 1.7F, Col.alpha(-3343375, var8 * 0.32F));
         Gfx.circle(var0, var1 + var3 - 6.8F, var2 + var4 - 12.8F, 1.1F, Col.alpha(-137590, var8 * 0.42F));
      }
   }

   private static void drawHalloweenTrim(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9
   ) {
      float var10 = var1 + var5;
      Gfx.gradientH(var0, var10, var2 + 0.6F, var6 * 0.5F, var9 ? 1.1F : 1.5F, Col.alpha(-34278, var8 * 0.88F), Col.alpha(-148876, var8 * 0.62F));
      Gfx.gradientH(var0, var10 + var6 * 0.5F, var2 + 0.6F, var6 * 0.5F, var9 ? 1.1F : 1.5F, Col.alpha(-148876, var8 * 0.62F), Col.alpha(-34278, var8 * 0.45F));
      if (var6 > 20.0F) {
         Gfx.gradientH(var0, var10, var2 + var4 - 1.1F, var6 * 0.5F, 1.0F, Col.alpha(-11870592, var8 * 0.72F), Col.alpha(-7934036, var8 * 0.46F));
         Gfx.gradientH(var0, var10 + var6 * 0.5F, var2 + var4 - 1.1F, var6 * 0.5F, 1.0F, Col.alpha(-7934036, var8 * 0.46F), Col.alpha(-34278, var8 * 0.42F));
      }

      if (!var9 && var3 >= 64.0F && var4 >= 32.0F) {
         int var11 = Col.alpha(-1452545, var8 * 0.24F);
         float var12 = Math.min(11.0F, Math.min(var3, var4) * 0.22F);
         float var13 = var1 + var3 - 2.0F;
         float var14 = var2 + 2.0F;
         Gfx.line(var0, var13, var14, var13 - var12, var14 + var12 * 0.22F, 0.55F, var11);
         Gfx.line(var0, var13, var14, var13 - var12 * 0.72F, var14 + var12 * 0.72F, 0.55F, var11);
         Gfx.line(var0, var13, var14, var13 - var12 * 0.22F, var14 + var12, 0.55F, var11);
         Gfx.line(var0, var13 - var12 * 0.52F, var14 + var12 * 0.12F, var13 - var12 * 0.38F, var14 + var12 * 0.38F, 0.5F, var11);
         Gfx.line(var0, var13 - var12 * 0.38F, var14 + var12 * 0.38F, var13 - var12 * 0.12F, var14 + var12 * 0.52F, 0.5F, var11);
      }

      if (var3 >= 48.0F && var4 >= 18.0F) {
         Gfx.circle(var0, var1 + var5 + 2.0F, var2 + var4 - 3.2F, var9 ? 0.9F : 1.2F, Col.alpha(-11870592, var8 * 0.58F));
         if (!var9) {
            Gfx.circle(var0, var1 + var5 + 6.0F, var2 + var4 - 2.4F, 0.85F, Col.alpha(-34278, var8 * 0.52F));
         }
      }
   }

   private static void drawTinySnowStar(class_332 var0, float var1, float var2, float var3, int var4) {
      Gfx.rect(var0, var1 - var3, var2 - 0.35F, var3 * 2.0F, 0.7F, var4);
      Gfx.rect(var0, var1 - 0.35F, var2 - var3, 0.7F, var3 * 2.0F, var4);
      float var5 = var3 * 0.65F;
      Gfx.line(var0, var1 - var5, var2 - var5, var1 + var5, var2 + var5, 0.55F, var4);
      Gfx.line(var0, var1 - var5, var2 + var5, var1 + var5, var2 - var5, 0.55F, var4);
   }

   public static void drawThemeBadgeIcon(class_332 var0, UiTheme var1, float var2, float var3, float var4) {
      switch (var1) {
         case CHRISTMAS_FROST:
            Gfx.circle(var0, var2 + 1.0F, var3, 4.4F, Col.alpha(-8530948, var4 * 0.22F));
            drawTinySnowStar(var0, var2 + 1.0F, var3, 2.8F, Col.alpha(-984577, var4));
            Gfx.circle(var0, var2 + 1.0F, var3, 1.0F, Col.alpha(-139193, var4 * 0.95F));
            break;
         case TROPICAL_BEACH:
            Gfx.circle(var0, var2 + 1.0F, var3, 4.4F, Col.alpha(-13773633, var4 * 0.22F));
            Gfx.circle(var0, var2 + 2.2F, var3 - 1.0F, 1.9F, Col.alpha(-278748, var4 * 0.95F));
            Gfx.round(var0, var2 - 2.4F, var3 + 0.5F, 6.2F, 1.8F, 0.9F, Col.alpha(-13773633, var4 * 0.96F));
            Gfx.round(var0, var2 - 1.8F, var3 + 2.0F, 5.0F, 1.0F, 0.5F, Col.alpha(-3343375, var4 * 0.85F));
            break;
         case HALLOWEEN_NEON:
            Gfx.circle(var0, var2 + 1.0F, var3, 4.5F, Col.alpha(-34278, var4 * 0.24F));
            Gfx.circle(var0, var2 + 1.0F, var3 + 0.3F, 2.7F, Col.alpha(-34278, var4));
            Gfx.rect(var0, var2 + 0.5F, var3 - 3.3F, 1.0F, 1.4F, Col.alpha(-11870592, var4));
            Gfx.rect(var0, var2 - 0.5F, var3 - 0.4F, 0.9F, 0.9F, Col.alpha(-15070162, var4));
            Gfx.rect(var0, var2 + 1.6F, var3 - 0.4F, 0.9F, 0.9F, Col.alpha(-15070162, var4));
            Gfx.rect(var0, var2 - 0.3F, var3 + 1.2F, 2.6F, 0.7F, Col.alpha(-11870592, var4 * 0.92F));
      }
   }

   public static void renderBackdropParticles(class_332 var0, UiTheme var1, float var2, float var3, float var4) {
      if (var0 != null && isSeasonal(var1) && !(var2 <= 0.0F) && !(var3 <= 0.0F) && !(var4 <= 0.02F) && !Gfx.isUltraPerf()) {
         double var5 = Anim.seconds();

         for (int var7 = 0; var7 < 22; var7++) {
            float var8 = Anim.hash01(var7 * 37L + 11L);
            float var9 = Anim.hash01(var7 * 71L + 19L);
            float var10 = Anim.hash01(var7 * 101L + 31L);
            float var11 = var1 == UiTheme.TROPICAL_BEACH
               ? -(0.018F + var8 * 0.022F)
               : (var1 == UiTheme.HALLOWEEN_NEON ? -(0.014F + var8 * 0.02F) : 0.022F + var8 * 0.026F);
            float var12 = (float)(((var9 + var5 * var11) % 1.0 + 1.0) % 1.0);
            float var13 = (float)Math.sin(var5 * (0.6 + var10 * 0.95) + var7 * 1.9) * (6.0F + var8 * 10.0F);
            float var14 = ((var8 * var2 + var13) % var2 + var2) % var2;
            float var15 = var12 * var3;
            float var16 = Math.min(1.0F, Math.min(var12 * 6.0F, (1.0F - var12) * 6.0F));
            float var17 = var4 * var16 * (0.14F + var9 * 0.22F);
            if (!(var17 <= 0.015F)) {
               if (var1 == UiTheme.CHRISTMAS_FROST) {
                  float var18 = Math.max(1.1F, 1.2F + var10 * 1.3F);
                  int var19 = var7 % 5 == 0 ? -139193 : -984577;
                  Gfx.rect(var0, var14 - var18 * 0.5F, var15 - var18 * 0.5F, var18, var18, Col.alpha(var19, var17));
               } else if (var1 == UiTheme.TROPICAL_BEACH) {
                  float var20 = 1.1F + var10 * 1.5F;
                  int var22 = var7 % 3 == 0 ? -278748 : -3343375;
                  Gfx.circle(var0, var14, var15, var20, Col.alpha(var22, var17 * 0.72F));
               } else {
                  float var21 = Math.max(1.2F, 1.3F + var10 * 1.4F);
                  int var23 = var7 % 2 == 0 ? -34278 : -11870592;
                  Gfx.circle(var0, var14, var15, var21 * 0.75F, Col.alpha(var23, var17 * 0.85F));
               }
            }
         }
      }
   }
}
