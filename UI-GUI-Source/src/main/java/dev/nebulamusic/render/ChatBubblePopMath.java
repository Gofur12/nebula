package dev.nebulamusicmusic.render;

public final class ChatBubblePopMath {
   public static final int ANIM_POP = 0;
   public static final int ANIM_SHATTER = 1;
   public static final int ANIM_VORTEX = 2;
   public static final int ANIM_SLICE = 3;
   public static final int ANIM_IMPLODE = 4;
   public static final int ANIM_ASCEND_PIXEL = 5;
   public static final int POP_SPARK_COUNT = 8;
   public static final int SHATTER_SHARD_COUNT = 10;
   public static final int VORTEX_SPARK_COUNT = 10;
   public static final int SLICE_SPARK_COUNT = 8;
   public static final int IMPLODE_RING_COUNT = 12;
   public static final int ASCEND_PIXEL_COUNT = 16;
   private static final float PI = (float) Math.PI;
   private static final float TWO_PI = (float) (Math.PI * 2);

   private ChatBubblePopMath() {
   }

   public static long durationMs(int var0) {
      return switch (var0) {
         case 1 -> 390L;
         case 2 -> 360L;
         case 3 -> 350L;
         case 4 -> 340L;
         case 5 -> 430L;
         default -> 220L;
      };
   }

   public static float soundPitch(int var0) {
      return switch (var0) {
         case 1 -> 1.72F;
         case 2 -> 0.88F;
         case 3 -> 1.92F;
         case 4 -> 0.65F;
         case 5 -> 1.54F;
         default -> 1.38F;
      };
   }

   public static float clamp01(float var0) {
      if (Float.isNaN(var0)) {
         return 0.0F;
      } else {
         return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
      }
   }

   public static float easeOutCubic(float var0) {
      float var1 = 1.0F - clamp01(var0);
      return 1.0F - var1 * var1 * var1;
   }

   public static float easeInCubic(float var0) {
      float var1 = clamp01(var0);
      return var1 * var1 * var1;
   }

   public static float easeInQuad(float var0) {
      float var1 = clamp01(var0);
      return var1 * var1;
   }

   public static float easeOutQuad(float var0) {
      float var1 = 1.0F - clamp01(var0);
      return 1.0F - var1 * var1;
   }

   public static void evalCard(int var0, float var1, float var2, float var3, ChatBubblePopMath.CardState var4) {
      var4.reset();
      float var5 = clamp01(var1);
      switch (var0) {
         case 1:
            if (var5 < 0.16F) {
               float var14 = var5 / 0.16F;
               float var21 = 1.0F + 0.1F * (float)Math.sin(var14 * (float) Math.PI * 0.5F);
               var4.scaleX = var21;
               var4.scaleY = var21;
               var4.flashMix = var14 * 0.72F;
               var4.alpha = 1.0F - var14 * 0.18F;
            } else {
               float var15 = clamp01((var5 - 0.16F) / 0.14F);
               var4.drawFullCard = var15 < 0.99F;
               var4.scaleX = 1.1F + var15 * 0.06F;
               var4.scaleY = 1.1F + var15 * 0.06F;
               var4.flashMix = 0.72F;
               var4.alpha = (1.0F - easeOutCubic(var15)) * 0.82F;
            }
            break;
         case 2:
            float var13 = easeInQuad(var5);
            float var20 = Math.max(0.02F, 1.0F - easeInCubic(var5));
            var4.scaleX = var20 * (1.0F - 0.12F * (float)Math.sin(var5 * (float) Math.PI));
            var4.scaleY = var20 * (1.0F + 0.16F * (float)Math.sin(var5 * (float) Math.PI));
            var4.rollRad = var13 * (float) (Math.PI * 2) * 1.5F;
            var4.offsetY = -easeOutCubic(var5) * var3 * 0.35F;
            var4.flashMix = clamp01(var5 * 0.95F);
            var4.alpha = 1.0F - easeInQuad(Math.max(0.0F, (var5 - 0.25F) / 0.75F));
            break;
         case 3:
            float var12 = clamp01(var5 / 0.34F);
            var4.slashProgress = easeOutCubic(var12);
            var4.slashAlpha = var5 < 0.55F ? (var5 < 0.14F ? var5 / 0.14F : 1.0F - clamp01((var5 - 0.14F) / 0.41F)) : 0.0F;
            if (var5 < 0.22F) {
               var4.drawFullCard = true;
               var4.drawSlicedHalves = false;
               float var18 = (float)Math.sin(var5 * 95.0F) * 1.6F;
               var4.offsetX = var18;
               var4.flashMix = var5 / 0.22F * 0.35F;
               var4.alpha = 1.0F;
            } else {
               var4.drawFullCard = false;
               var4.drawSlicedHalves = true;
               float var19 = clamp01((var5 - 0.22F) / 0.78F);
               float var8 = easeOutCubic(var19);
               var4.sliceTopOffX = -var8 * var2 * 0.17F;
               var4.sliceTopOffY = -var8 * var3 * 0.42F;
               var4.sliceTopRoll = -var8 * 0.17F;
               var4.sliceBotOffX = var8 * var2 * 0.19F;
               var4.sliceBotOffY = var8 * var3 * 0.46F;
               var4.sliceBotRoll = var8 * 0.21F;
               var4.sliceAlpha = 1.0F - easeInQuad(var19);
               var4.alpha = var4.sliceAlpha;
            }
            break;
         case 4:
            if (var5 < 0.2F) {
               float var10 = var5 / 0.2F;
               float var16 = 1.0F + 0.14F * (float)Math.sin(var10 * (float) Math.PI * 0.5F);
               var4.scaleX = var16;
               var4.scaleY = var16;
               var4.flashMix = var10 * 0.25F;
               var4.alpha = 1.0F;
            } else if (var5 < 0.58F) {
               float var11 = (var5 - 0.2F) / 0.38F;
               float var17 = Math.max(0.04F, 1.14F * (1.0F - easeInCubic(var11)));
               var4.scaleX = var17;
               var4.scaleY = var17 * (1.0F - 0.25F * var11);
               var4.flashMix = 0.25F + var11 * 0.75F;
               var4.alpha = 1.0F - var11 * 0.15F;
            } else {
               var4.drawFullCard = false;
               var4.scaleX = 0.01F;
               var4.scaleY = 0.01F;
               var4.alpha = 0.0F;
            }
            break;
         case 5:
            float var9 = easeOutCubic(var5);
            var4.offsetY = -var9 * var3 * 0.55F;
            var4.scaleX = 1.0F + 0.04F * var9;
            var4.scaleY = Math.max(0.25F, 1.0F - 0.42F * var9);
            var4.flashMix = clamp01(var5 * 0.55F);
            var4.alpha = 1.0F - easeInQuad(clamp01(var5 / 0.62F));
            break;
         default:
            float var6 = easeOutCubic(var5);
            float var7 = 1.0F + 0.28F * var6;
            var4.scaleX = var7;
            var4.scaleY = var7;
            var4.flashMix = var6 * 0.32F;
            var4.alpha = 1.0F - var5;
      }

      var4.alpha = clamp01(var4.alpha);
      var4.sliceAlpha = clamp01(var4.sliceAlpha);
      var4.slashAlpha = clamp01(var4.slashAlpha);
      var4.flashMix = clamp01(var4.flashMix);
   }

   public static void evalPopSpark(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      int var6 = (var0 % 8 + 8) % 8;
      float var7 = var6 / 8.0F * (float) (Math.PI * 2) + 0.28F;
      float var8 = easeOutCubic(var5);
      float var9 = var2 * (0.48F + 0.28F * var8);
      float var10 = var3 * (0.48F + 0.46F * var8);
      var4.ox = (float)Math.cos(var7) * var9;
      var4.oy = (float)Math.sin(var7) * var10;
      var4.oz = -0.18F;
      float var11 = (1.0F - var5) * (var6 % 2 == 0 ? 5.2F : 3.8F);
      var4.w = var11;
      var4.h = var11;
      var4.alpha = (1.0F - easeInQuad(var5)) * 0.92F;
      var4.useAccent = var6 % 2 == 0;
   }

   public static void evalShatterShard(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      int var6 = (var0 % 10 + 10) % 10;
      int var7 = var6 % 5;
      int var8 = var6 / 5;
      float var9 = 0.2F;
      float var10 = 0.5F;
      var4.u0 = var7 * var9;
      var4.u1 = (var7 + 1) * var9;
      var4.v0 = var8 * var10;
      var4.v1 = (var8 + 1) * var10;
      float var11 = var2 * var9;
      float var12 = var3 * var10;
      float var13 = (var7 + 0.5F - 2.5F) * var11;
      float var14 = (var8 + 0.5F - 1.0F) * var12;
      float var15 = 0.08F + var6 % 3 * 0.025F;
      if (var5 < var15) {
         var4.ox = var13;
         var4.oy = var14;
         var4.w = var11;
         var4.h = var12;
         var4.alpha = 0.0F;
      } else {
         float var16 = clamp01((var5 - var15) / (1.0F - var15));
         float var17 = (var6 * 53 + 17) * 0.21F;
         float var18 = (var7 - 2.0F) * 0.55F + (float)Math.cos(var17) * 0.45F;
         float var19 = (var8 == 0 ? -0.95F : -0.35F) + (float)Math.sin(var17) * 0.35F;
         float var20 = easeOutCubic(var16);
         var4.ox = var13 + var18 * var2 * 0.34F * var20;
         var4.oy = var14 + var19 * var3 * 0.65F * var20 + var16 * var16 * var3 * 2.05F;
         var4.oz = -0.14F - var20 * (var6 % 3) * 0.4F;
         float var21 = Math.max(0.25F, 1.0F - 0.55F * easeInQuad(var16));
         var4.w = var11 * var21 * 0.94F;
         var4.h = var12 * var21 * 0.94F;
         var4.rollRad = var16 * (2.6F + var6 % 4 * 1.15F) * ((var6 & 1) == 0 ? 1.0F : -1.0F);
         var4.alpha = 1.0F - easeInCubic(var16);
         var4.useAccent = var6 % 3 == 0;
      }
   }

   public static void evalVortexSpark(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      int var6 = (var0 % 10 + 10) % 10;
      float var7 = var6 / 10.0F * (float) (Math.PI * 2);
      float var8 = easeInQuad(var5) * (float) (Math.PI * 2) * 2.0F;
      float var9 = Math.max(0.05F, 1.0F - easeInQuad(var5));
      float var10 = var2 * 0.56F * var9;
      float var11 = var3 * 0.72F * var9;
      var4.ox = (float)Math.cos(var7 + var8) * var10;
      var4.oy = -easeOutCubic(var5) * var3 * 0.35F + (float)Math.sin(var7 + var8) * var11;
      var4.oz = -0.22F;
      float var12 = (2.8F + var6 % 3 * 1.2F) * (float)Math.sin(var5 * (float) Math.PI);
      var4.w = Math.max(0.0F, var12);
      var4.h = Math.max(0.0F, var12);
      var4.alpha = clamp01((float)Math.sin(var5 * (float) Math.PI) * 1.15F);
      var4.useAccent = var6 % 2 == 0;
   }

   public static void evalSliceSpark(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      int var6 = (var0 % 8 + 8) % 8;
      if (var5 < 0.16F) {
         var4.alpha = 0.0F;
      } else {
         float var7 = clamp01((var5 - 0.16F) / 0.84F);
         float var8 = (var6 + 0.5F) / 8.0F - 0.5F;
         float var9 = var8 * var2 * 0.92F;
         float var10 = -var8 * var3 * 0.12F;
         float var11 = 0.55F + var6 % 3 * 0.25F;
         float var12 = (var6 & 1) == 0 ? -1.0F : 1.0F;
         var4.ox = var9 + var12 * easeOutCubic(var7) * var2 * 0.18F * var11;
         var4.oy = var10 + var12 * easeOutCubic(var7) * var3 * 0.58F * var11;
         var4.oz = -0.25F;
         float var13 = (1.0F - var7) * (var6 % 2 == 0 ? 4.4F : 3.0F);
         var4.w = var13;
         var4.h = var13;
         var4.alpha = (1.0F - easeInQuad(var7)) * 0.96F;
         var4.useAccent = var6 % 2 == 0;
      }
   }

   public static void evalImplodeRing(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      if (var5 < 0.5F) {
         var4.alpha = 0.0F;
      } else {
         float var6 = clamp01((var5 - 0.5F) / 0.5F);
         int var7 = (var0 % 12 + 12) % 12;
         float var8 = var7 / 12.0F * (float) (Math.PI * 2);
         float var9 = easeOutCubic(var6);
         float var10 = 4.0F + var9 * Math.max(var2 * 0.56F, var3 * 1.15F);
         var4.ox = (float)Math.cos(var8) * var10;
         var4.oy = (float)Math.sin(var8) * var10;
         var4.oz = -0.24F;
         float var11 = (1.0F - var6) * (var7 % 2 == 0 ? 7.2F : 5.0F);
         var4.w = var11;
         var4.h = var11;
         var4.rollRad = var8;
         var4.alpha = 1.0F - easeInQuad(var6);
         var4.useAccent = var7 % 2 == 0;
      }
   }

   public static void evalAscendPixel(int var0, float var1, float var2, float var3, ChatBubblePopMath.Fragment var4) {
      var4.reset();
      float var5 = clamp01(var1);
      int var6 = (var0 % 16 + 16) % 16;
      float var7 = var6 % 6 * 0.06F;
      if (var5 < var7) {
         var4.alpha = 0.0F;
      } else {
         float var8 = clamp01((var5 - var7) / (1.0F - var7));
         float var9 = (var6 * 31 + 7) * 0.37F;
         float var10 = (var6 + 0.5F) / 16.0F - 0.5F;
         float var11 = (var6 * 7 % 5 / 4.0F - 0.5F) * var3 * 0.72F;
         float var12 = (float)Math.sin(var8 * 5.2F + var9) * 7.5F;
         var4.ox = var10 * var2 * 0.9F + var12;
         var4.oy = var11 - easeOutQuad(var8) * (var3 * 1.55F + var6 % 4 * 9.0F);
         var4.oz = -0.18F;
         float var13 = (3.4F + var6 % 3 * 1.5F) * (1.0F - 0.65F * easeInQuad(var8));
         var4.w = var13;
         var4.h = var13;
         var4.rollRad = var8 * ((var6 & 1) == 0 ? 1.8F : -1.8F);
         float var14 = clamp01(var8 / 0.16F);
         float var15 = 1.0F - easeInCubic(var8);
         var4.alpha = var14 * var15 * 0.95F;
         var4.useAccent = var6 % 3 != 0;
      }
   }

   public static final class CardState {
      public float scaleX = 1.0F;
      public float scaleY = 1.0F;
      public float offsetX = 0.0F;
      public float offsetY = 0.0F;
      public float offsetZ = 0.0F;
      public float rollRad = 0.0F;
      public float alpha = 1.0F;
      public float flashMix = 0.0F;
      public boolean drawFullCard = true;
      public boolean drawSlicedHalves = false;
      public float sliceTopOffX = 0.0F;
      public float sliceTopOffY = 0.0F;
      public float sliceTopRoll = 0.0F;
      public float sliceBotOffX = 0.0F;
      public float sliceBotOffY = 0.0F;
      public float sliceBotRoll = 0.0F;
      public float sliceAlpha = 0.0F;
      public float slashProgress = 0.0F;
      public float slashAlpha = 0.0F;

      public void reset() {
         this.scaleX = 1.0F;
         this.scaleY = 1.0F;
         this.offsetX = 0.0F;
         this.offsetY = 0.0F;
         this.offsetZ = 0.0F;
         this.rollRad = 0.0F;
         this.alpha = 1.0F;
         this.flashMix = 0.0F;
         this.drawFullCard = true;
         this.drawSlicedHalves = false;
         this.sliceTopOffX = 0.0F;
         this.sliceTopOffY = 0.0F;
         this.sliceTopRoll = 0.0F;
         this.sliceBotOffX = 0.0F;
         this.sliceBotOffY = 0.0F;
         this.sliceBotRoll = 0.0F;
         this.sliceAlpha = 0.0F;
         this.slashProgress = 0.0F;
         this.slashAlpha = 0.0F;
      }
   }

   public static final class Fragment {
      public float ox = 0.0F;
      public float oy = 0.0F;
      public float oz = 0.0F;
      public float w = 1.0F;
      public float h = 1.0F;
      public float rollRad = 0.0F;
      public float alpha = 0.0F;
      public float u0 = 0.0F;
      public float v0 = 0.0F;
      public float u1 = 1.0F;
      public float v1 = 1.0F;
      public boolean useAccent = false;

      public void reset() {
         this.ox = 0.0F;
         this.oy = 0.0F;
         this.oz = 0.0F;
         this.w = 1.0F;
         this.h = 1.0F;
         this.rollRad = 0.0F;
         this.alpha = 0.0F;
         this.u0 = 0.0F;
         this.v0 = 0.0F;
         this.u1 = 1.0F;
         this.v1 = 1.0F;
         this.useAccent = false;
      }
   }
}
