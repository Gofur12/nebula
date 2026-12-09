package Dev.lyricszymu.render;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_4587.class_4665;

public final class HelmetLayer extends class_3887<class_10055, class_591> {
   public static final String ID = "astronaut_helmet";
   private static final class_2960 WHITE = LyricsZymu.id("textures/misc/white.png");
   private static final float PX = 0.0625F;
   private static final float V = 0.5F;
   private static List<HelmetLayer.Vox> solid;
   private static List<HelmetLayer.Vox> glow;
   private static final int WHITE_SHELL = 15922423;
   private static final int SHADE = 14278116;
   private static final int RIM = 12173259;
   private static final int COLLAR = 1843760;
   private static final int COLLAR_HI = 3029072;
   private static final int RED = 14879255;
   private static final int FLAG_W = 16777215;
   private static final int ANT = 10134192;
   private static final float VX0 = -3.5F;
   private static final float VX1 = 3.5F;
   private static final float VY0 = -6.5F;
   private static final float VY1 = -1.5F;
   private static final String[] FLAG = new String[]{
      "RRRRRRRRRR", "RRRWWWRRRR", "RRWWRRRRRR", "RRWRRRRWRR", "RRWRRRWWWR", "RRWWRRRWRR", "RRRWWWRRRR", "RRRRRRRRRR"
   };

   public HelmetLayer(class_3883<class_10055, class_591> var1) {
      super(var1);
   }

   public static boolean on() {
      LZConfig var0 = ConfigManager.get();
      return var0.worn().contains("astronaut_helmet");
   }

   public void method_4199(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      this.submit(var1, var2, var3, var4, var5, var6);
   }

   public void submit(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      class_310 var9 = class_310.method_1551();
      if (var9.field_1724 != null && !var4.field_53333 && !var4.field_53542) {
         if (Cosmetics.forEntity(var4.field_53528).contains("astronaut_helmet")) {
            class_1657 var10 = Cosmetics.playerOf(var4.field_53528);
            if (var10 != null) {
               class_630 var11 = ((class_591)this.method_17165()).field_3398;
               if (var11 != null && var11.field_3665) {
                  if (solid == null) {
                     build();
                  }

                  boolean var12 = System.nanoTime() / 1.0E9 % 1.4 < 0.9;
                  var1.method_22903();

                  try {
                     var11.method_22703(var1);
                     if (!var10.method_6118(class_1304.field_6169).method_7960()) {
                        var1.method_46416(0.0F, -0.25F, 0.0F);
                        var1.method_22905(1.17F, 1.17F, 1.17F);
                        var1.method_46416(0.0F, 0.25F, 0.0F);
                     }

                     var2.method_73483(var1, class_12249.method_75994(WHITE), (var1x, var2x) -> {
                        for (HelmetLayer.Vox var4x : solid) {
                           cube(var2x, var1x, var4x, var3);
                        }
                     });
                     var2.method_73483(var1, class_12249.method_76000(WHITE), (var1x, var2x) -> visor(var2x, var1x, var3));
                     var2.method_73483(var1, class_12249.method_75994(WHITE), (var1x, var2x) -> {
                        for (HelmetLayer.Vox var4x : glow) {
                           if (var4x.rgb() != 16724016 || var12) {
                              cube(var2x, var1x, var4x, 15728880);
                           }
                        }
                     });
                  } finally {
                     var1.method_22909();
                  }
               }
            }
         }
      }
   }

   private static void build() {
      HashMap var5 = new HashMap();
      ArrayList var6 = new ArrayList();

      for (int var4 = -11; var4 < 11; var4++) {
         for (int var3 = -19; var3 < 1; var3++) {
            for (int var2 = -11; var2 < 11; var2++) {
               float var1 = (var4 + 0.5F) * 0.5F;
               float var10 = (var3 + 0.5F) * 0.5F;
               float var11 = (var2 + 0.5F) * 0.5F;
               boolean var9 = Math.abs(var1) < 4.5F && Math.abs(var11) < 4.5F && var10 > -8.5F;
               if (!var9
                  && (Math.abs(var1) > 5.0F ? 1 : 0) + (Math.abs(var11) > 5.0F ? 1 : 0) + (var10 < -9.0F ? 1 : 0) < 2
                  && (!(var11 < -4.5F) || !(var1 > -3.5F) || !(var1 < 3.5F) || !(var10 > -6.5F) || !(var10 < -1.5F))) {
                  int var13 = 15922423;
                  boolean var7 = var11 < -4.5F;
                  if (var7 && var1 > -4.5F && var1 < 4.5F && var10 > -7.5F && var10 < -0.5F) {
                     var13 = 12173259;
                  }

                  if (var10 > -0.5F) {
                     var13 = 14278116;
                  }

                  if (Math.abs(var10 + 8.75F) < 0.3F && !var7) {
                     var13 = 14278116;
                  }

                  if (var1 > 5.0F && var11 > -2.0F && var11 < 3.0F && var10 > -7.0F && var10 < -3.0F) {
                     int var15 = (int)Math.floor((var11 + 2.0F) / 0.5F);
                     int var16 = (int)Math.floor((var10 + 7.0F) / 0.5F);
                     var13 = FLAG[var16].charAt(var15) == 'W' ? 16777215 : 14879255;
                  }

                  put(var5, var4, var3, var2, var13);
               }
            }
         }
      }

      for (int var21 = -12; var21 < 12; var21++) {
         for (int var20 = 0; var20 < 3; var20++) {
            for (int var19 = -12; var19 < 12; var19++) {
               float var18 = (var21 + 0.5F) * 0.5F;
               float var22 = (var19 + 0.5F) * 0.5F;
               float var8 = Math.max(Math.abs(var18), Math.abs(var22));
               if (!(var8 < 4.5F) && !(var8 > 6.0F) && (!(Math.abs(var18) > 5.5F) || !(Math.abs(var22) > 5.5F))) {
                  put(var5, var21, var20, var19, var20 == 0 ? 3029072 : 1843760);
               }
            }
         }
      }

      for (int var0 = -23; var0 < -19; var0++) {
         put(var5, -7, var0, 6, 10134192);
      }

      var6.add(new HelmetLayer.Vox(-7, -24, 6, 16724016, 63, true));

      for (int var17 = -11; var17 < -9; var17++) {
         for (int var23 = -1; var23 < 1; var23++) {
            var6.add(new HelmetLayer.Vox(-12, var17, var23, 6285567, 63, true));
         }
      }

      ArrayList var24 = new ArrayList();

      for (Entry var26 : var5.entrySet()) {
         long var27 = (Long)var26.getKey();
         int var12 = (int)(var27 >> 40) - 1000;
         int var28 = (int)(var27 >> 20 & 1048575L) - 1000;
         int var14 = (int)(var27 & 1048575L) - 1000;
         byte var29 = 0;
         if (!var5.containsKey(key(var12, var28 - 1, var14))) {
            var29 |= 1;
         }

         if (!var5.containsKey(key(var12, var28 + 1, var14))) {
            var29 |= 2;
         }

         if (!var5.containsKey(key(var12, var28, var14 - 1))) {
            var29 |= 4;
         }

         if (!var5.containsKey(key(var12, var28, var14 + 1))) {
            var29 |= 8;
         }

         if (!var5.containsKey(key(var12 - 1, var28, var14))) {
            var29 |= 16;
         }

         if (!var5.containsKey(key(var12 + 1, var28, var14))) {
            var29 |= 32;
         }

         if (var29 != 0) {
            var24.add(new HelmetLayer.Vox(var12, var28, var14, ((int[])var26.getValue())[0], var29, false));
         }
      }

      solid = var24;
      glow = var6;
   }

   private static long key(int var0, int var1, int var2) {
      return (long)(var0 + 1000) << 40 | (long)(var1 + 1000) << 20 | var2 + 1000;
   }

   private static void put(Map<Long, int[]> var0, int var1, int var2, int var3, int var4) {
      var0.put(key(var1, var2, var3), new int[]{var4});
   }

   private static void visor(class_4588 var0, class_4665 var1, int var2) {
      float var3 = -0.3125F;
      float var4 = -0.21875F;
      float var5 = 0.21875F;
      float var6 = -0.40625F;
      float var7 = -0.09375F;
      int var8 = -2131508128;
      int var9 = 1892192302;
      v(var0, var1, var4, var6, var3, var8, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var5, var6, var3, var8, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var5, var7, var3, var9, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var4, var7, var3, var9, var2, 0.0F, 0.0F, -1.0F);
      float var10 = -0.1625F;
      float var11 = -0.10625F;
      float var12 = -0.38125F;
      float var13 = -0.225F;
      float var14 = var3 - 6.25E-4F;
      int var15 = 1895825407;
      v(var0, var1, var10, var12, var14, var15, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var11, var12, var14, var15, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var11 - 0.0375F, var13, var14, var15, var2, 0.0F, 0.0F, -1.0F);
      v(var0, var1, var10 - 0.0375F, var13, var14, var15, var2, 0.0F, 0.0F, -1.0F);
   }

   private static void cube(class_4588 var0, class_4665 var1, HelmetLayer.Vox var2, int var3) {
      float var4 = var2.x() * 0.5F * 0.0625F;
      float var5 = (var2.x() + 1) * 0.5F * 0.0625F;
      float var6 = var2.y() * 0.5F * 0.0625F;
      float var7 = (var2.y() + 1) * 0.5F * 0.0625F;
      float var8 = var2.z() * 0.5F * 0.0625F;
      float var9 = (var2.z() + 1) * 0.5F * 0.0625F;
      int var10 = var2.faces();
      int var11 = var2.rgb();
      boolean var12 = var2.glow();
      if ((var10 & 1) != 0) {
         quad(var0, var1, var11, 1.0F, var3, var12, 0.0F, -1.0F, 0.0F, var4, var6, var8, var5, var6, var8, var5, var6, var9, var4, var6, var9);
      }

      if ((var10 & 2) != 0) {
         quad(var0, var1, var11, 0.55F, var3, var12, 0.0F, 1.0F, 0.0F, var4, var7, var9, var5, var7, var9, var5, var7, var8, var4, var7, var8);
      }

      if ((var10 & 4) != 0) {
         quad(var0, var1, var11, 0.9F, var3, var12, 0.0F, 0.0F, -1.0F, var4, var7, var8, var5, var7, var8, var5, var6, var8, var4, var6, var8);
      }

      if ((var10 & 8) != 0) {
         quad(var0, var1, var11, 0.8F, var3, var12, 0.0F, 0.0F, 1.0F, var5, var7, var9, var4, var7, var9, var4, var6, var9, var5, var6, var9);
      }

      if ((var10 & 16) != 0) {
         quad(var0, var1, var11, 0.72F, var3, var12, -1.0F, 0.0F, 0.0F, var4, var7, var9, var4, var7, var8, var4, var6, var8, var4, var6, var9);
      }

      if ((var10 & 32) != 0) {
         quad(var0, var1, var11, 0.72F, var3, var12, 1.0F, 0.0F, 0.0F, var5, var7, var8, var5, var7, var9, var5, var6, var9, var5, var6, var8);
      }
   }

   private static void quad(
      class_4588 var0,
      class_4665 var1,
      int var2,
      float var3,
      int var4,
      boolean var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19,
      float var20
   ) {
      if (var5) {
         var3 = 1.0F;
      }

      int var21 = Math.min(255, (int)((var2 >> 16 & 0xFF) * var3));
      int var22 = Math.min(255, (int)((var2 >> 8 & 0xFF) * var3));
      int var23 = Math.min(255, (int)((var2 & 0xFF) * var3));
      int var24 = 0xFF000000 | var21 << 16 | var22 << 8 | var23;
      v(var0, var1, var9, var10, var11, var24, var4, var6, var7, var8);
      v(var0, var1, var12, var13, var14, var24, var4, var6, var7, var8);
      v(var0, var1, var15, var16, var17, var24, var4, var6, var7, var8);
      v(var0, var1, var18, var19, var20, var24, var4, var6, var7, var8);
   }

   private static void v(class_4588 var0, class_4665 var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8, float var9) {
      var0.method_56824(var1, var2, var3, var4)
         .method_39415(var5)
         .method_22913(0.5F, 0.5F)
         .method_22922(0)
         .method_60803(var6)
         .method_60831(var1, var7, var8, var9);
   }

   private record Vox(int x, int y, int z, int rgb, int faces, boolean glow) {
   }
}
