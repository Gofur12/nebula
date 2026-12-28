package dev.nebulamusicmusic.render;

public final class ChatBubbleThemeArt {
   public static final int THEME_DEFAULT = 0;
   public static final int THEME_CHRISTMAS = 1;
   public static final int THEME_BEACH = 2;
   public static final int THEME_HALLOWEEN = 3;
   public static final int CARD_W = 256;
   public static final int CARD_H = 96;
   public static final int AVATAR_FRAME_PX = 48;
   public static final float AVATAR_SQUARE_RADIUS_PX = 8.0F;

   private ChatBubbleThemeArt() {
   }

   public static int normalizeThemeId(int var0) {
      return var0 >= 1 && var0 <= 3 ? var0 : 0;
   }

   public static int headerTagRgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? 16638023 : 12248829;
         case 2 -> var1 ? 16707722 : 10090212;
         case 3 -> var1 ? 8843180 : 16628340;
         default -> 3718648;
      };
   }

   public static int usernameRgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? 16707722 : 16777215;
         case 2 -> var1 ? 16775126 : 16777215;
         case 3 -> var1 ? 12318672 : 16701354;
         default -> 16317180;
      };
   }

   public static int donationHeaderRgb(int var0) {
      return switch (var0) {
         case 1 -> 16638023;
         case 2 -> 16707722;
         case 3 -> 8843180;
         default -> 16096779;
      };
   }

   public static int bodyRgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? 16775408 : 16317695;
         case 2 -> var1 ? 16776693 : 16776695;
         case 3 -> var1 ? 16121847 : 16315903;
         default -> 16317180;
      };
   }

   public static int textShadowRgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? 2819080 : 1059395;
         case 2 -> var1 ? 5118726 : 736070;
         case 3 -> var1 ? 663314 : 1049628;
         default -> 0;
      };
   }

   public static int accentRimArgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? -680437 : -4528387;
         case 2 -> var1 ? -278748 : -10556716;
         case 3 -> var1 ? -11870592 : -34280;
         default -> -7035976;
      };
   }

   public static int particleRgb(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> var1 ? 16639626 : 15267583;
         case 2 -> var1 ? 16707722 : 13630206;
         case 3 -> var1 ? 4906624 : 16486972;
         default -> 16777215;
      };
   }

   public static int[] buildRoundedSquareAlphaMask(int var0, float var1) {
      int[] var2 = new int[var0 * var0];
      float var3 = var0 * 0.5F;
      float var4 = Math.max(2.0F, Math.min(var3 - 0.5F, var1));
      float var5 = var3 - var4 - 0.5F;

      for (int var6 = 0; var6 < var0; var6++) {
         float var7 = Math.max(0.0F, Math.abs(var6 + 0.5F - var3) - var5);
         int var8 = var6 * var0;

         for (int var9 = 0; var9 < var0; var9++) {
            float var10 = Math.max(0.0F, Math.abs(var9 + 0.5F - var3) - var5);
            float var11 = (float)Math.hypot(var10, var7);
            float var12 = clamp01(var4 - var11 + 0.65F);
            var2[var8 + var9] = Math.round(var12 * 255.0F) << 24;
         }
      }

      return var2;
   }

   public static int[] buildAvatarFramePixels(int var0, boolean var1, boolean var2, int var3) {
      int[] var4 = new int[var3 * var3];
      float var5 = var3 * 0.5F;
      float var6 = var2 ? Math.max(4.0F, Math.min(var5 - 1.0F, 8.0F * (var3 / 48.0F))) : var5 - 0.6F;
      float var7 = var2 ? var5 - var6 - 0.6F : 0.0F;
      int var8;
      int var9;
      int var10;
      switch (var0) {
         case 1:
            if (var1) {
               var8 = 14251782;
               var9 = 16498468;
               var10 = 16710083;
            } else {
               var8 = 3718648;
               var9 = 12248829;
               var10 = 16777215;
            }
            break;
         case 2:
            if (var1) {
               var8 = 15357964;
               var9 = 16498468;
               var10 = 16710083;
            } else {
               var8 = 959908;
               var9 = 6220500;
               var10 = 16639626;
            }
            break;
         case 3:
            if (var1) {
               var8 = 1483594;
               var9 = 4906624;
               var10 = 14482663;
            } else {
               var8 = 15357964;
               var9 = 16747051;
               var10 = 16772565;
            }
            break;
         default:
            var8 = 6583435;
            var9 = 13358561;
            var10 = 16777215;
      }

      for (int var11 = 0; var11 < var3; var11++) {
         float var12 = var11 + 0.5F;
         float var13 = var2 ? Math.max(0.0F, Math.abs(var12 - var5) - var7) : var12 - var5;
         float var14 = var11 / Math.max(1.0F, var3 - 1);
         int var15 = var11 * var3;

         for (int var16 = 0; var16 < var3; var16++) {
            float var17 = var16 + 0.5F;
            float var18 = var2 ? Math.max(0.0F, Math.abs(var17 - var5) - var7) : var17 - var5;
            float var19 = (float)Math.hypot(var18, var13);
            float var20 = var6 - var19;
            if (!(var20 < -1.8F) && !(var20 > 5.2F)) {
               float var21 = 0.0F;
               int var22;
               if (var20 < 0.0F) {
                  float var30 = clamp01(1.0F - -var20 / 1.8F);
                  var21 = var30 * var30 * 0.62F;
                  var22 = var8;
               } else if (var20 <= 2.35F) {
                  float var29 = clamp01(var20 + 0.5F);
                  float var24 = clamp01(2.35F - var20 + 0.45F);
                  var21 = Math.min(1.0F, var29 * 0.96F);
                  float var25 = clamp01(1.0F - Math.abs(var20 - 1.15F) / 1.15F);
                  var22 = lerpRgb(var8, var9, var25);
                  float var26 = clamp01(1.0F - var14 * 1.45F) * var25;
                  if (var0 == 2 && !var1) {
                     var22 = lerpRgb(var9, var10, clamp01((var14 - 0.35F) * 1.7F));
                  } else {
                     var22 = lerpRgb(var22, var10, var26 * 0.72F);
                  }

                  if (var20 > 1.7F) {
                     var21 = Math.max(var21 * 0.7F, var24 * 0.95F);
                  }
               } else {
                  float var23 = clamp01(1.0F - (var20 - 2.35F) / 2.2F);
                  var21 = var23 * var23 * 0.35F;
                  var22 = var0 == 1 && !var1 ? 16777215 : var9;
               }

               if (var0 == 1 && !var1 && var12 < 9.5F && var17 > var3 * 0.24F && var17 < var3 * 0.76F) {
                  float var31 = 5.0F + 1.4F * (float)Math.sin(var17 * 0.42F);
                  if (var12 < var31 && var20 >= -0.6F && var20 <= 3.8F) {
                     var22 = lerpRgb(var22, 16777215, 0.85F);
                     var21 = Math.max(var21, 0.92F);
                  }
               }

               if (var0 == 3 && var1 && var12 > var3 - 6.0F && var20 >= -1.6F && var20 <= 2.4F) {
                  float var32 = Math.abs(var17 - var5);
                  if (var32 < 3.2F || Math.abs(var17 - var5 * 0.62F) < 1.8F || Math.abs(var17 - var5 * 1.38F) < 1.8F) {
                     var22 = 4906624;
                     var21 = Math.max(var21, 0.88F);
                  }
               }

               if (var21 > 0.01F) {
                  var4[var15 + var16] = Math.round(clamp01(var21) * 255.0F) << 24 | var22 & 16777215;
               }
            }
         }
      }

      return var4;
   }

   public static int[] buildCardPixels(int var0, boolean var1, int var2, int var3) {
      int[] var4 = new int[var2 * var3];

      return switch (var0) {
         case 1 -> var1 ? paintChristmasPaid(var4, var2, var3) : paintChristmasStandard(var4, var2, var3);
         case 2 -> var1 ? paintBeachPaid(var4, var2, var3) : paintBeachStandard(var4, var2, var3);
         case 3 -> var1 ? paintHalloweenPaid(var4, var2, var3) : paintHalloweenStandard(var4, var2, var3);
         default -> paintDefaultCard(var4, var2, var3);
      };
   }

   private static int[] paintDefaultCard(int[] var0, int var1, int var2) {
      float var3 = 5.0F;
      float var4 = 18.0F;

      for (int var5 = 0; var5 < var2; var5++) {
         float var6 = (float)var5 / (var2 - 1);
         int var7 = var5 * var1;

         for (int var8 = 0; var8 < var1; var8++) {
            float var9 = roundedRectSdf(var8 + 0.5F, var5 + 0.5F, var3, var3, var1 - var3 * 2.0F, var2 - var3 * 2.0F, var4);
            if (!(var9 > 1.2F)) {
               float var10 = clamp01(0.75F - var9);
               int var11 = lerpRgb(1976635, 988970, var6);
               if (var9 > -1.8F) {
                  var11 = lerpRgb(var11, 9741240, 0.65F);
               }

               var0[var7 + var8] = Math.round(var10 * 232.0F) << 24 | var11;
            }
         }
      }

      return var0;
   }

   private static int[] paintChristmasStandard(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 11.0F;
      float var5 = var2 - var4 - 6.0F;
      float var6 = 20.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 4.2F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 4.2F);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 110.0F) << 24 | 12248829);
               } else {
                  int var35 = lerpRgb(5147060, 2511996, var9);
                  float var16 = (float)Math.exp(-Math.pow((var13 * 0.85F + var9 * 0.55F - 0.52F) / 0.16F, 2.0));
                  var35 = lerpRgb(var35, 11132154, var16 * 0.28F);
                  float var17 = -var14;
                  if (var17 < 10.0F) {
                     float var18 = clamp01(1.0F - var17 / 10.0F);
                     var35 = lerpRgb(var35, 13364223, var18 * 0.42F);
                  }

                  if (var9 > 0.65F) {
                     var35 = lerpRgb(var35, 1455186, (var9 - 0.65F) * 0.65F);
                  }

                  float var41 = clamp01(1.0F - Math.abs(var17 - 1.3F) / 1.5F);
                  var35 = lerpRgb(var35, 15792639, var41 * 0.92F);
                  float var19 = clamp01(0.75F - var14);
                  int var20 = Math.round(var19 * (222.0F + var17 * 0.1F));
                  var20 = Math.max(0, Math.min(238, var20));
                  var0[var10 + var11] = var20 << 24 | var35;
               }
            }
         }
      }

      float[] var26 = new float[]{46.0F, 58.0F, 72.0F, 168.0F, 180.0F, 194.0F, 206.0F, 218.0F, 232.0F};
      float[] var27 = new float[]{15.0F, 11.0F, 8.0F, 10.0F, 19.0F, 13.0F, 21.0F, 14.0F, 9.0F};
      float[] var28 = new float[]{3.2F, 2.5F, 2.2F, 2.6F, 3.6F, 2.8F, 3.8F, 3.0F, 2.4F};

      for (int var29 = 0; var29 < var26.length; var29++) {
         drawIcicle(var0, var1, var2, var26[var29], var4 + 1.5F, var28[var29], var27[var29]);
      }

      for (int var30 = 18; var30 < var1 - 18; var30++) {
         float var31 = var30 + 0.5F;
         float var32 = clamp01(Math.min((var31 - 18.0F) / 26.0F, (var1 - 18.0F - var31) / 26.0F));
         float var33 = var32 * var32 * (3.0F - 2.0F * var32);
         float var34 = 4.6F + 2.8F * (float)Math.sin(var31 * 0.068F + 0.4F) + 1.6F * (float)Math.sin(var31 * 0.17F + 1.9F);
         float var38 = var4 - 5.2F * var33 + 1.8F * (1.0F - var33) - Math.max(0.0F, var34 * 0.35F) * var33;
         float var39 = var4 + 2.4F + var34 * 0.85F * var33;
         int var40 = Math.max(0, (int)Math.floor(var38 - 1.5F));
         int var42 = Math.min(var2 - 1, (int)Math.ceil(var39 + 1.8F));

         for (int var43 = var40; var43 <= var42; var43++) {
            float var45 = var43 + 0.5F;
            if (!(var45 < var38 - 1.0F) && !(var45 > var39 + 1.0F)) {
               float var21 = clamp01(var45 - var38 + 0.8F);
               float var22 = clamp01(var39 - var45 + 0.8F);
               float var23 = var21 * var22 * var33;
               if (!(var23 <= 0.01F)) {
                  float var24 = clamp01((var45 - var38) / Math.max(1.0F, var39 - var38));
                  int var25 = lerpRgb(16777215, 13165816, var24 * var24 * 0.72F);
                  var0[var43 * var1 + var30] = blendArgb(var0[var43 * var1 + var30], Math.round(var23 * 252.0F) << 24 | var25);
               }
            }
         }
      }

      drawSnowflake(var0, var1, var2, 212.0F, 34.0F, 5.5F, 16777215, 0.72F);
      drawSnowflake(var0, var1, var2, 234.0F, 70.0F, 4.4F, 14742270, 0.78F);
      drawSnowflake(var0, var1, var2, 186.0F, 74.0F, 3.8F, 14742270, 0.55F);
      drawCandyCane(var0, var1, var2, 228.0F, 55.0F, 1.0F);
      return var0;
   }

   private static int[] paintChristmasPaid(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 7.0F;
      float var5 = var2 - var4 - 6.0F;
      float var6 = 20.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 4.5F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 4.5F);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 140.0F) << 24 | 16096779);
               } else {
                  float var23 = -var14;
                  int var16 = lerpRgb(9246500, 3999503, var9);
                  float var17 = (float)Math.exp(-(Math.pow((var13 - 0.16F) / 0.25F, 2.0) + Math.pow((var9 - 0.45F) / 0.42F, 2.0)));
                  var16 = lerpRgb(var16, 12986408, var17 * 0.48F);
                  float var18 = clamp01(1.0F - Math.abs(var23 - 1.6F) / 1.7F);
                  float var19 = clamp01(1.0F - Math.abs(var23 - 5.2F) / 0.9F);
                  int var20 = lerpRgb(16639626, 14251782, var9 * 0.65F);
                  var16 = lerpRgb(var16, var20, Math.min(1.0F, var18 * 0.96F));
                  var16 = lerpRgb(var16, 16639626, var19 * 0.52F);
                  float var21 = clamp01(0.75F - var14);
                  int var22 = Math.round(var21 * 238.0F);
                  var0[var10 + var11] = var22 << 24 | var16;
               }
            }
         }
      }

      drawHollyAndBell(var0, var1, var2, 232.0F, 18.0F);
      drawSparkle(var0, var1, var2, 206.0F, 24.0F, 3.8F, 16707722, 0.85F);
      drawSparkle(var0, var1, var2, 237.0F, 68.0F, 3.2F, 16638023, 0.8F);
      drawSparkle(var0, var1, var2, 198.0F, 74.0F, 2.5F, 16710083, 0.65F);
      return var0;
   }

   private static int[] paintBeachStandard(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 8.0F;
      float var5 = var2 - var4 - 6.0F;
      float var6 = 22.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 4.0F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 4.0F);
                  int var16 = lerpRgb(2282478, 16569165, var13);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 110.0F) << 24 | var16);
               } else {
                  float var25 = -var14;
                  int var26 = lerpRgb(756898, 1484195, var13);
                  int var17 = lerpRgb(879490, 13142599, clamp01(var13 * 0.9F + 0.15F));
                  int var18 = lerpRgb(var26, var17, var9);
                  float var19 = 0.68F - var13 * 0.34F + 0.055F * (float)Math.sin(var13 * 14.0F);
                  if (var9 > var19) {
                     float var20 = clamp01((var9 - var19) / 0.18F);
                     int var21 = lerpRgb(15251570, 12483646, clamp01((var9 - var19) * 1.4F));
                     var18 = lerpRgb(var18, var21, var20 * 0.78F);
                  }

                  float var29 = (float)Math.exp(-Math.pow((var9 - var19) / 0.032F, 2.0));
                  var18 = lerpRgb(var18, 15138810, var29 * 0.58F);
                  float var30 = var4 + 3.5F + 2.2F * (float)Math.sin(var12 * 0.075F);
                  if (var8 < var30 + 2.5F && var25 < 12.0F) {
                     float var22 = clamp01(1.0F - Math.abs(var8 - var30) / 3.2F);
                     var18 = lerpRgb(var18, 15793658, var22 * 0.75F);
                  }

                  float var31 = clamp01(1.0F - Math.abs(var25 - 1.5F) / 1.6F);
                  int var23 = lerpRgb(10090212, 16639626, clamp01(var13 * 0.8F + var9 * 0.4F));
                  var18 = lerpRgb(var18, var23, var31 * 0.9F);
                  float var24 = clamp01(0.75F - var14);
                  var0[var10 + var11] = Math.round(var24 * 232.0F) << 24 | var18;
               }
            }
         }
      }

      drawPalmFronds(var0, var1, var2, 232.0F, 20.0F);
      drawSeashell(var0, var1, var2, 226.0F, 71.0F, 7.2F);
      drawBubble(var0, var1, var2, 198.0F, 68.0F, 4.0F);
      drawBubble(var0, var1, var2, 209.0F, 54.0F, 2.8F);
      drawBubble(var0, var1, var2, 190.0F, 28.0F, 2.4F);
      return var0;
   }

   private static int[] paintBeachPaid(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 7.0F;
      float var5 = var2 - var4 - 6.0F;
      float var6 = 22.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 4.5F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 4.5F);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 140.0F) << 24 | 16498468);
               } else {
                  float var25 = -var14;
                  int var16 = lerpRgb(14251782, 10105874, var9);
                  int var17 = lerpRgb(15357964, 8138002, var9);
                  int var18 = lerpRgb(var16, var17, var13);
                  float var19 = (float)Math.exp(-(Math.pow((var13 - 0.72F) / 0.28F, 2.0) + Math.pow((var9 - 0.18F) / 0.42F, 2.0)));
                  var18 = lerpRgb(var18, 16498468, var19 * 0.42F);
                  float var20 = 0.76F + 0.045F * (float)Math.sin(var13 * 18.0F + 1.0F);
                  float var21 = (float)Math.exp(-Math.pow((var9 - var20) / 0.032F, 2.0));
                  var18 = lerpRgb(var18, 16707722, var21 * 0.42F);
                  float var22 = clamp01(1.0F - Math.abs(var25 - 1.6F) / 1.7F);
                  float var23 = clamp01(1.0F - Math.abs(var25 - 4.8F) / 0.85F);
                  var18 = lerpRgb(var18, 16707722, var22 * 0.96F);
                  var18 = lerpRgb(var18, 16639626, var23 * 0.45F);
                  float var24 = clamp01(0.75F - var14);
                  var0[var10 + var11] = Math.round(var24 * 238.0F) << 24 | var18;
               }
            }
         }
      }

      drawStarfish(var0, var1, var2, 234.0F, 19.0F, 9.5F);
      drawCoconut(var0, var1, var2, 228.0F, 70.0F, 7.0F);
      drawSparkle(var0, var1, var2, 208.0F, 26.0F, 3.6F, 16710083, 0.88F);
      drawBubble(var0, var1, var2, 203.0F, 67.0F, 3.2F);
      return var0;
   }

   private static int[] paintHalloweenStandard(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 7.0F;
      float var5 = var2 - var4 - 6.0F;
      float var6 = 20.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 5.0F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 5.0F);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 165.0F) << 24 | 16742936);
               } else {
                  float var21 = -var14;
                  int var16 = lerpRgb(3216464, 1180961, var9);
                  float var17 = (float)Math.exp(-(Math.pow((var13 - 0.55F) / 0.35F, 2.0) + Math.pow((var9 - 0.35F) / 0.5F, 2.0)));
                  var16 = lerpRgb(var16, 4988282, var17 * 0.42F);
                  if (var21 < 6.0F) {
                     float var18 = clamp01(1.0F - var21 / 6.0F);
                     var16 = lerpRgb(var16, 16742936, var18 * var18 * 0.55F);
                  }

                  float var25 = clamp01(1.0F - Math.abs(var21 - 1.4F) / 1.4F);
                  var16 = lerpRgb(var16, 16752196, var25 * 0.96F);
                  float var19 = clamp01(1.0F - Math.abs(var21 - 1.3F) / 0.65F);
                  var16 = lerpRgb(var16, 16772565, var19 * 0.58F);
                  float var20 = clamp01(0.75F - var14);
                  var0[var10 + var11] = Math.round(var20 * 238.0F) << 24 | var16;
               }
            }
         }
      }

      drawCobweb(var0, var1, var2, 14.0F, 12.0F, 34.0F, 1.0F, 1.0F, 0.42F);
      drawCobweb(var0, var1, var2, var1 - 14.0F, 12.0F, 38.0F, -1.0F, 1.0F, 0.48F);
      drawPumpkin(var0, var1, var2, 226.0F, 36.0F, 9.5F);
      drawSparkle(var0, var1, var2, 204.0F, 68.0F, 3.4F, 16628340, 0.85F);
      drawSparkle(var0, var1, var2, 232.0F, 71.0F, 2.8F, 12616956, 0.8F);
      return var0;
   }

   private static int[] paintHalloweenPaid(int[] var0, int var1, int var2) {
      float var3 = 6.0F;
      float var4 = 7.0F;
      float var5 = var2 - var4 - 8.0F;
      float var6 = 20.0F;

      for (int var7 = 0; var7 < var2; var7++) {
         float var8 = var7 + 0.5F;
         float var9 = clamp01((var8 - var4) / Math.max(1.0F, var5));
         int var10 = var7 * var1;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 + 0.5F;
            float var13 = var12 / var1;
            float var14 = roundedRectSdf(var12, var8, var3, var4, var1 - var3 * 2.0F, var5, var6);
            if (!(var14 > 5.0F)) {
               if (var14 > 0.0F) {
                  float var15 = clamp01(1.0F - var14 / 5.0F);
                  var0[var10 + var11] = blendArgb(var0[var10 + var11], Math.round(var15 * var15 * 165.0F) << 24 | 4906624);
               } else {
                  float var27 = -var14;
                  int var16 = lerpRgb(3871072, 1246244, var9);
                  float var17 = (float)Math.exp(-(Math.pow((var13 - 0.14F) / 0.24F, 2.0) + Math.pow((var9 - 0.5F) / 0.55F, 2.0)));
                  var16 = lerpRgb(var16, 1984048, var17 * 0.42F);
                  if (var27 < 6.0F) {
                     float var18 = clamp01(1.0F - var27 / 6.0F);
                     var16 = lerpRgb(var16, 2278750, var18 * var18 * 0.52F);
                  }

                  float var31 = clamp01(1.0F - Math.abs(var27 - 1.45F) / 1.5F);
                  var16 = lerpRgb(var16, 4906624, var31 * 0.96F);
                  float var19 = clamp01(1.0F - Math.abs(var27 - 1.35F) / 0.65F);
                  var16 = lerpRgb(var16, 14482663, var19 * 0.62F);
                  float var20 = clamp01(0.75F - var14);
                  var0[var10 + var11] = Math.round(var20 * 240.0F) << 24 | var16;
               }
            }
         }
      }

      float[] var21 = new float[]{68.0F, 92.0F, 134.0F, 178.0F, 210.0F};
      float[] var22 = new float[]{9.0F, 13.0F, 8.0F, 12.0F, 10.0F};

      for (int var23 = 0; var23 < var21.length; var23++) {
         drawSlimeDrip(var0, var1, var2, var21[var23], var4 + 1.0F, 3.0F, var22[var23]);
      }

      float[] var24 = new float[]{84.0F, 146.0F, 196.0F, 224.0F};
      float[] var25 = new float[]{7.0F, 9.0F, 8.0F, 6.0F};

      for (int var26 = 0; var26 < var24.length; var26++) {
         drawSlimeDrip(var0, var1, var2, var24[var26], var4 + var5 - 1.5F, 2.8F, var25[var26]);
      }

      drawBat(var0, var1, var2, 225.0F, 27.0F, 1.0F);
      drawSparkle(var0, var1, var2, 232.0F, 68.0F, 3.6F, 8843180, 0.9F);
      drawSparkle(var0, var1, var2, 206.0F, 62.0F, 2.6F, 12318672, 0.78F);
      return var0;
   }

   private static void drawIcicle(int[] var0, int var1, int var2, float var3, float var4, float var5, float var6) {
      int var7 = Math.max(0, (int)Math.floor(var3 - var5 - 1.0F));
      int var8 = Math.min(var1 - 1, (int)Math.ceil(var3 + var5 + 1.0F));
      int var9 = Math.max(0, (int)Math.floor(var4));
      int var10 = Math.min(var2 - 1, (int)Math.ceil(var4 + var6 + 1.0F));

      for (int var11 = var9; var11 <= var10; var11++) {
         float var12 = (var11 + 0.5F - var4) / Math.max(1.0F, var6);
         if (!(var12 < 0.0F) && !(var12 > 1.0F)) {
            float var13 = var5 * (1.0F - var12 * 0.94F);

            for (int var14 = var7; var14 <= var8; var14++) {
               float var15 = Math.abs(var14 + 0.5F - var3);
               float var16 = clamp01(var13 - var15 + 0.65F);
               if (!(var16 <= 0.01F)) {
                  int var17 = lerpRgb(15792639, 8246268, var12);
                  if (var14 + 0.5F < var3) {
                     var17 = lerpRgb(var17, 16777215, 0.5F);
                  }

                  float var18 = var16 * (0.86F - var12 * 0.2F);
                  var0[var11 * var1 + var14] = blendArgb(var0[var11 * var1 + var14], Math.round(var18 * 255.0F) << 24 | var17);
               }
            }
         }
      }
   }

   private static void drawSnowflake(int[] var0, int var1, int var2, float var3, float var4, float var5, int var6, float var7) {
      for (int var8 = 0; var8 < 3; var8++) {
         double var9 = var8 * Math.PI / 3.0;
         float var11 = (float)Math.cos(var9) * var5;
         float var12 = (float)Math.sin(var9) * var5;
         drawLine(var0, var1, var2, var3 - var11, var4 - var12, var3 + var11, var4 + var12, 0.7F, var6, var7);
      }
   }

   private static void drawCandyCane(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      byte var6 = 28;

      for (int var7 = 0; var7 <= var6; var7++) {
         float var8 = (float)var7 / var6;
         float var9;
         float var10;
         if (var8 < 0.62F) {
            float var11 = var8 / 0.62F;
            var9 = var3 + 4.0F * var5 - var11 * 5.0F * var5;
            var10 = var4 + 12.0F * var5 - var11 * 18.0F * var5;
         } else {
            float var14 = (var8 - 0.62F) / 0.38F;
            double var12 = var14 * Math.PI;
            var9 = var3 - 5.5F * var5 + (float)Math.cos(var12) * 4.5F * var5;
            var10 = var4 - 6.0F * var5 - (float)Math.sin(var12) * 4.8F * var5;
         }

         boolean var15 = var7 / 3 % 2 == 0;
         drawDisc(var0, var1, var2, var9, var10, 2.35F * var5, var15 ? 14427686 : 16777215, 0.96F);
      }
   }

   private static void drawHollyAndBell(int[] var0, int var1, int var2, float var3, float var4) {
      drawEllipse(var0, var1, var2, var3 - 8.5F, var4 - 2.0F, 6.8F, 3.2F, -0.45F, 1409085, 0.96F);
      drawEllipse(var0, var1, var2, var3 + 6.5F, var4 - 1.5F, 6.8F, 3.2F, 0.45F, 1483594, 0.96F);
      drawDisc(var0, var1, var2, var3 - 1.5F, var4 + 5.5F, 5.2F, 14251782, 0.98F);
      drawDisc(var0, var1, var2, var3 - 1.5F, var4 + 3.0F, 4.0F, 16498468, 0.98F);
      drawDisc(var0, var1, var2, var3 - 2.5F, var4 + 2.5F, 1.8F, 16707722, 0.95F);
      drawDisc(var0, var1, var2, var3 - 1.5F, var4 + 10.6F, 1.6F, 16639626, 0.98F);
      drawDisc(var0, var1, var2, var3 - 2.2F, var4 - 1.5F, 2.0F, 15680580, 1.0F);
      drawDisc(var0, var1, var2, var3 + 1.5F, var4 - 1.2F, 1.9F, 14427686, 1.0F);
   }

   private static void drawPalmFronds(int[] var0, int var1, int var2, float var3, float var4) {
      float[] var5 = new float[]{2.95F, 2.52F, 2.08F, 3.38F, 1.65F};
      float[] var6 = new float[]{23.0F, 20.0F, 16.0F, 18.0F, 12.0F};
      int[] var7 = new int[]{1409085, 1483594, 2278750, 1013358, 4906624};

      for (int var8 = 0; var8 < var5.length; var8++) {
         for (int var9 = 0; var9 <= 18; var9++) {
            float var10 = var9 / 18.0F;
            float var11 = var10 * var6[var8];
            float var12 = var5[var8] + var10 * 0.28F;
            float var13 = var3 + (float)Math.cos(var12) * var11;
            float var14 = var4 + (float)Math.sin(var12) * var11 + var10 * var10 * 4.2F;
            float var15 = (float)Math.sin(var10 * Math.PI) * 2.9F + 0.7F;
            drawDisc(var0, var1, var2, var13, var14, var15, var7[var8], 0.94F);
            if (var10 > 0.15F && var10 < 0.85F) {
               drawDisc(var0, var1, var2, var13, var14 - 0.5F, Math.max(0.6F, var15 * 0.35F), 8843180, 0.55F);
            }
         }
      }

      drawDisc(var0, var1, var2, var3, var4 + 1.0F, 2.8F, 7877903, 0.96F);
      drawDisc(var0, var1, var2, var3 - 1.8F, var4 + 2.5F, 2.1F, 9584654, 0.92F);
   }

   private static void drawSeashell(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      for (int var6 = -3; var6 <= 3; var6++) {
         double var7 = (-Math.PI / 2) + var6 * 0.29;
         float var9 = var3 + (float)Math.cos(var7) * var5;
         float var10 = var4 + (float)Math.sin(var7) * var5;
         int var11 = var6 % 2 == 0 ? 16622767 : 16701354;
         drawLine(var0, var1, var2, var3, var4 + 3.0F, var9, var10, 1.8F, var11, 0.92F);
      }

      drawDisc(var0, var1, var2, var3, var4 + 2.8F, 2.4F, 16628340, 0.95F);
   }

   private static void drawStarfish(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      for (int var6 = 0; var6 < 5; var6++) {
         double var7 = (-Math.PI / 2) + var6 * (Math.PI * 2.0 / 5.0);

         for (int var9 = 0; var9 <= 10; var9++) {
            float var10 = var9 / 10.0F;
            float var11 = var3 + (float)Math.cos(var7) * var5 * var10;
            float var12 = var4 + (float)Math.sin(var7) * var5 * var10;
            float var13 = (1.0F - var10 * 0.8F) * 2.6F + 0.55F;
            drawDisc(var0, var1, var2, var11, var12, var13, lerpRgb(16347926, 16478597, var10 * 0.65F), 0.96F);
         }
      }

      drawDisc(var0, var1, var2, var3, var4, 2.3F, 16639626, 0.92F);
   }

   private static void drawCoconut(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      drawDisc(var0, var1, var2, var3, var4, var5, 6042391, 0.96F);
      drawEllipse(var0, var1, var2, var3 - 0.5F, var4 - 1.2F, var5 * 0.78F, var5 * 0.52F, -0.35F, 16710888, 0.95F);
      drawEllipse(var0, var1, var2, var3 - 0.5F, var4 - 1.0F, var5 * 0.55F, var5 * 0.34F, -0.35F, 11817737, 0.45F);
   }

   private static void drawBubble(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      int var6 = Math.max(0, (int)Math.floor(var3 - var5 - 1.0F));
      int var7 = Math.min(var1 - 1, (int)Math.ceil(var3 + var5 + 1.0F));
      int var8 = Math.max(0, (int)Math.floor(var4 - var5 - 1.0F));
      int var9 = Math.min(var2 - 1, (int)Math.ceil(var4 + var5 + 1.0F));

      for (int var10 = var8; var10 <= var9; var10++) {
         float var11 = var10 + 0.5F - var4;

         for (int var12 = var6; var12 <= var7; var12++) {
            float var13 = var12 + 0.5F - var3;
            float var14 = (float)Math.hypot(var13, var11);
            if (!(var14 > var5 + 0.8F)) {
               float var15 = clamp01(1.0F - Math.abs(var14 - var5 + 0.45F) / 0.9F);
               float var16 = var14 < var5 ? 0.14F : 0.0F;
               float var17 = (float)Math.exp(-(Math.pow((var13 + var5 * 0.35F) / 1.1F, 2.0) + Math.pow((var11 + var5 * 0.35F) / 1.1F, 2.0)));
               float var18 = Math.max(var15 * 0.82F, Math.max(var16, var17 * 0.9F));
               var0[var10 * var1 + var12] = blendArgb(var0[var10 * var1 + var12], Math.round(clamp01(var18) * 255.0F) << 24 | 15531775);
            }
         }
      }
   }

   private static void drawCobweb(int[] var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float[] var9 = new float[]{12.0F, 34.0F, 58.0F, 78.0F};

      for (float var13 : var9) {
         double var14 = Math.toRadians(var13);
         float var16 = var3 + var6 * (float)Math.cos(var14) * var5;
         float var17 = var4 + var7 * (float)Math.sin(var14) * var5;
         drawLine(var0, var1, var2, var3, var4, var16, var17, 0.6F, 14870768, var8);
      }

      float[] var25 = new float[]{0.36F, 0.64F, 0.92F};

      for (float var29 : var25) {
         float var15 = var5 * var29;

         for (int var30 = 0; var30 < var9.length - 1; var30++) {
            double var31 = Math.toRadians(var9[var30]);
            double var19 = Math.toRadians(var9[var30 + 1]);
            float var21 = var3 + var6 * (float)Math.cos(var31) * var15;
            float var22 = var4 + var7 * (float)Math.sin(var31) * var15;
            float var23 = var3 + var6 * (float)Math.cos(var19) * var15;
            float var24 = var4 + var7 * (float)Math.sin(var19) * var15;
            drawLine(var0, var1, var2, var21, var22, var23, var24, 0.55F, 13358561, var8 * 0.9F);
         }
      }
   }

   private static void drawPumpkin(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      drawLine(var0, var1, var2, var3, var4 - var5 * 0.7F, var3 + 1.5F, var4 - var5 * 1.15F, 1.4F, 2278750, 0.95F);
      drawEllipse(var0, var1, var2, var3 - var5 * 0.42F, var4, var5 * 0.58F, var5 * 0.74F, 0.0F, 15357964, 0.96F);
      drawEllipse(var0, var1, var2, var3 + var5 * 0.42F, var4, var5 * 0.58F, var5 * 0.74F, 0.0F, 15357964, 0.96F);
      drawEllipse(var0, var1, var2, var3, var4, var5 * 0.52F, var5 * 0.8F, 0.0F, 16347926, 0.98F);
      drawDisc(var0, var1, var2, var3 - 3.0F, var4 - 1.5F, 1.6F, 16707722, 0.98F);
      drawDisc(var0, var1, var2, var3 + 3.0F, var4 - 1.5F, 1.6F, 16707722, 0.98F);
      drawLine(var0, var1, var2, var3 - 3.6F, var4 + 2.8F, var3, var4 + 4.1F, 0.9F, 16707722, 0.96F);
      drawLine(var0, var1, var2, var3, var4 + 4.1F, var3 + 3.6F, var4 + 2.8F, 0.9F, 16707722, 0.96F);
   }

   private static void drawSlimeDrip(int[] var0, int var1, int var2, float var3, float var4, float var5, float var6) {
      byte var7 = 18;

      for (int var8 = 0; var8 <= var7; var8++) {
         float var9 = (float)var8 / var7;
         float var10 = var4 + var9 * var6;
         float var11 = (float)Math.exp(-var9 * 6.5F) * var5 * 0.95F;
         float var12 = (float)Math.exp(-Math.pow((var9 - 0.88F) / 0.16F, 2.0)) * var5 * 0.55F;
         float var13 = var5 * 0.42F;
         float var14 = Math.max(1.0F, var13 + var11 + var12);
         drawDisc(var0, var1, var2, var3, var10, var14 + 0.9F, 1483594, 0.35F);
         drawDisc(var0, var1, var2, var3, var10, var14, lerpRgb(4906624, 2278750, var9 * 0.65F), 0.96F);
      }

      drawDisc(var0, var1, var2, var3 - var5 * 0.25F, var4 + var6 * 0.86F, Math.max(0.85F, var5 * 0.32F), 14482663, 0.95F);
   }

   private static void drawBat(int[] var0, int var1, int var2, float var3, float var4, float var5) {
      drawEllipse(var0, var1, var2, var3 - 8.2F * var5, var4 - 1.2F * var5, 8.8F * var5, 4.1F * var5, -0.34F, 4906624, 0.45F);
      drawEllipse(var0, var1, var2, var3 + 8.2F * var5, var4 - 1.2F * var5, 8.8F * var5, 4.1F * var5, 0.34F, 4906624, 0.45F);
      drawDisc(var0, var1, var2, var3, var4, 4.1F * var5, 4906624, 0.4F);
      drawEllipse(var0, var1, var2, var3 - 8.0F * var5, var4 - 1.1F * var5, 7.8F * var5, 3.3F * var5, -0.34F, 1772846, 0.98F);
      drawEllipse(var0, var1, var2, var3 + 8.0F * var5, var4 - 1.1F * var5, 7.8F * var5, 3.3F * var5, 0.34F, 1772846, 0.98F);
      drawDisc(var0, var1, var2, var3 - 1.6F * var5, var4 - 3.0F * var5, 1.4F * var5, 1772846, 0.98F);
      drawDisc(var0, var1, var2, var3 + 1.6F * var5, var4 - 3.0F * var5, 1.4F * var5, 1772846, 0.98F);
      drawDisc(var0, var1, var2, var3, var4, 3.3F * var5, 1181728, 0.99F);
      drawDisc(var0, var1, var2, var3 - 1.2F * var5, var4 - 0.5F * var5, 0.95F * var5, 8843180, 1.0F);
      drawDisc(var0, var1, var2, var3 + 1.2F * var5, var4 - 0.5F * var5, 0.95F * var5, 8843180, 1.0F);
   }

   private static void drawSparkle(int[] var0, int var1, int var2, float var3, float var4, float var5, int var6, float var7) {
      drawLine(var0, var1, var2, var3 - var5, var4, var3 + var5, var4, 0.7F, var6, var7);
      drawLine(var0, var1, var2, var3, var4 - var5, var3, var4 + var5, 0.7F, var6, var7);
      drawDisc(var0, var1, var2, var3, var4, Math.max(0.8F, var5 * 0.28F), 16777215, var7);
   }

   private static void drawDisc(int[] var0, int var1, int var2, float var3, float var4, float var5, int var6, float var7) {
      int var8 = Math.max(0, (int)Math.floor(var3 - var5 - 1.0F));
      int var9 = Math.min(var1 - 1, (int)Math.ceil(var3 + var5 + 1.0F));
      int var10 = Math.max(0, (int)Math.floor(var4 - var5 - 1.0F));
      int var11 = Math.min(var2 - 1, (int)Math.ceil(var4 + var5 + 1.0F));

      for (int var12 = var10; var12 <= var11; var12++) {
         float var13 = var12 + 0.5F - var4;

         for (int var14 = var8; var14 <= var9; var14++) {
            float var15 = var14 + 0.5F - var3;
            float var16 = clamp01(var5 - (float)Math.hypot(var15, var13) + 0.65F);
            if (var16 > 0.01F) {
               int var17 = Math.round(var16 * var7 * 255.0F);
               var0[var12 * var1 + var14] = blendArgb(var0[var12 * var1 + var14], var17 << 24 | var6 & 16777215);
            }
         }
      }
   }

   private static void drawEllipse(int[] var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      float var10 = Math.max(var5, var6) + 2.0F;
      int var11 = Math.max(0, (int)Math.floor(var3 - var10));
      int var12 = Math.min(var1 - 1, (int)Math.ceil(var3 + var10));
      int var13 = Math.max(0, (int)Math.floor(var4 - var10));
      int var14 = Math.min(var2 - 1, (int)Math.ceil(var4 + var10));
      float var15 = (float)Math.cos(-var7);
      float var16 = (float)Math.sin(-var7);

      for (int var17 = var13; var17 <= var14; var17++) {
         float var18 = var17 + 0.5F - var4;

         for (int var19 = var11; var19 <= var12; var19++) {
            float var20 = var19 + 0.5F - var3;
            float var21 = (var20 * var15 - var18 * var16) / Math.max(0.5F, var5);
            float var22 = (var20 * var16 + var18 * var15) / Math.max(0.5F, var6);
            float var23 = (float)Math.hypot(var21, var22);
            float var24 = clamp01((1.0F - var23) * Math.min(var5, var6) + 0.6F);
            if (var24 > 0.01F) {
               int var25 = Math.round(var24 * var9 * 255.0F);
               var0[var17 * var1 + var19] = blendArgb(var0[var17 * var1 + var19], var25 << 24 | var8 & 16777215);
            }
         }
      }
   }

   private static void drawLine(int[] var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      float var10 = var7 + 1.5F;
      int var11 = Math.max(0, (int)Math.floor(Math.min(var3, var5) - var10));
      int var12 = Math.min(var1 - 1, (int)Math.ceil(Math.max(var3, var5) + var10));
      int var13 = Math.max(0, (int)Math.floor(Math.min(var4, var6) - var10));
      int var14 = Math.min(var2 - 1, (int)Math.ceil(Math.max(var4, var6) + var10));
      float var15 = var5 - var3;
      float var16 = var6 - var4;
      float var17 = Math.max(1.0E-4F, var15 * var15 + var16 * var16);

      for (int var18 = var13; var18 <= var14; var18++) {
         float var19 = var18 + 0.5F;

         for (int var20 = var11; var20 <= var12; var20++) {
            float var21 = var20 + 0.5F;
            float var22 = clamp01(((var21 - var3) * var15 + (var19 - var4) * var16) / var17);
            float var23 = (float)Math.hypot(var21 - (var3 + var22 * var15), var19 - (var4 + var22 * var16));
            float var24 = clamp01(var7 - var23 + 0.65F);
            if (var24 > 0.01F) {
               int var25 = Math.round(var24 * var9 * 255.0F);
               var0[var18 * var1 + var20] = blendArgb(var0[var18 * var1 + var20], var25 << 24 | var8 & 16777215);
            }
         }
      }
   }

   private static float roundedRectSdf(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var4 * 0.5F;
      float var8 = var5 * 0.5F;
      float var9 = var2 + var7;
      float var10 = var3 + var8;
      float var11 = Math.abs(var0 - var9) - (var7 - var6);
      float var12 = Math.abs(var1 - var10) - (var8 - var6);
      float var13 = (float)Math.hypot(Math.max(var11, 0.0F), Math.max(var12, 0.0F));
      float var14 = Math.min(Math.max(var11, var12), 0.0F);
      return var13 + var14 - var6;
   }

   private static int blendArgb(int var0, int var1) {
      int var2 = var1 >>> 24 & 0xFF;
      if (var2 <= 0) {
         return var0;
      }

      if (var2 >= 255) {
         return var1;
      }

      int var3 = var0 >>> 24 & 0xFF;
      if (var3 <= 0) {
         return var1;
      }

      float var4 = var2 / 255.0F;
      float var5 = var3 / 255.0F;
      float var6 = var4 + var5 * (1.0F - var4);
      if (var6 <= 1.0E-4F) {
         return 0;
      }

      int var7 = var1 >>> 16 & 0xFF;
      int var8 = var1 >>> 8 & 0xFF;
      int var9 = var1 & 0xFF;
      int var10 = var0 >>> 16 & 0xFF;
      int var11 = var0 >>> 8 & 0xFF;
      int var12 = var0 & 0xFF;
      int var13 = Math.round((var7 * var4 + var10 * var5 * (1.0F - var4)) / var6);
      int var14 = Math.round((var8 * var4 + var11 * var5 * (1.0F - var4)) / var6);
      int var15 = Math.round((var9 * var4 + var12 * var5 * (1.0F - var4)) / var6);
      return Math.round(var6 * 255.0F) << 24 | var13 << 16 | var14 << 8 | var15;
   }

   private static int lerpRgb(int var0, int var1, float var2) {
      float var3 = clamp01(var2);
      int var4 = var0 >>> 16 & 0xFF;
      int var5 = var0 >>> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = var1 >>> 16 & 0xFF;
      int var8 = var1 >>> 8 & 0xFF;
      int var9 = var1 & 0xFF;
      int var10 = Math.round(var4 + (var7 - var4) * var3);
      int var11 = Math.round(var5 + (var8 - var5) * var3);
      int var12 = Math.round(var6 + (var9 - var6) * var3);
      return var10 << 16 | var11 << 8 | var12;
   }

   private static float clamp01(float var0) {
      return var0 <= 0.0F ? 0.0F : Math.min(1.0F, var0);
   }
}
