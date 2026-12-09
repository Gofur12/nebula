package Dev.lyricszymu.render;

import Dev.lyricszymu.LyricsZymu;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.class_10000;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5602;
import net.minecraft.class_5772;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_5762.class_5767;
import org.joml.Quaternionf;

public final class CosmeticLayer extends class_3887<class_10055, class_591> {
   private static final class_2960 WHITE = LyricsZymu.id("textures/misc/white.png");
   private static final float PX = 0.0625F;
   static final float HELMET_FIT = 1.17F;
   private static Map<String, List<CosmeticLayer.Group>> all;
   private static final class_2960 RING = LyricsZymu.id("textures/gui/shape/ring.png");
   private static final class_2960 GLOW = LyricsZymu.id("textures/gui/shape/glow.png");
   private static final class_2960 AXOLOTL_BLUE = class_2960.method_60656("textures/entity/axolotl/axolotl_blue.png");
   private static class_5772 axolotlModel;
   private static final class_10000 AXO_STATE = new class_10000();
   private static final float AXOLOTL_SCALE = 0.5F;
   private static final class_2960 FOX_TEXTURE = class_2960.method_60656("textures/entity/fox/fox.png");

   public CosmeticLayer(class_3883<class_10055, class_591> var1) {
      super(var1);
   }

   public void method_4199(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      this.submit(var1, var2, var3, var4, var5, var6);
   }

   public void submit(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      class_310 var7 = class_310.method_1551();
      if (var7.field_1724 != null && !var4.field_53333 && !var4.field_53542) {
         class_1657 var8 = Cosmetics.playerOf(var4.field_53528);
         if (var8 != null) {
            for (String var10 : Cosmetics.forEntity(var4.field_53528)) {
               this.one(var1, var2, var3, var4, var5, var6, var8, var10);
            }
         }
      }
   }

   private void one(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6, class_1657 var7, String var8) {
      if ("axolotl".equals(var8)) {
         this.axolotl(var1, var2, var3, var7);
      } else if ("fox".equals(var8)) {
         this.fox(var1, var2, var3, var7);
      } else if ("kuz3y_wqq".equals(var8)) {
         this.buddy(var1, var2, var3, var7, var4.field_53528, var5, var6);
      } else {
         if (all == null) {
            load();
         }

         List var9 = all.get(var8);
         if (var9 != null) {
            double var10 = System.nanoTime() / 1.0E9 % 3600.0;
            class_591 var12 = (class_591)this.method_17165();
            boolean var13 = !var7.method_6118(class_1304.field_6169).method_7960();

            for (CosmeticLayer.Group var15 : var9) {
               class_630 var17 = "body".equals(var15.part()) ? var12.field_3391 : var12.field_3398;
               if (var17 != null && var17.field_3665) {
                  var1.method_22903();

                  try {
                     var17.method_22703(var1);
                     float var19 = var15.lift();
                     if ("head".equals(var15.part()) && var13) {
                        var19 *= 1.17F;
                     }

                     if (var19 != 1.0F) {
                        var1.method_46416(0.0F, -0.25F, 0.0F);
                        var1.method_22905(var19, var19, var19);
                        var1.method_46416(0.0F, 0.25F, 0.0F);
                     }

                     String var16;
                     if ((var16 = var15.anim()).equals("bob")) {
                        var1.method_46416(0.0F, -((float)Math.sin(var10 * 2.2)) * 0.6F * 0.0625F, 0.0F);
                     } else if (var16.startsWith("sway:")) {
                        String[] var20 = var16.split(":");
                        float var21 = Float.parseFloat(var20[1]) * (float)Math.sin(var10 * 2.4);
                        float var22 = Float.parseFloat(var20[3]) * 0.0625F;
                        float var23 = Float.parseFloat(var20[4]) * 0.0625F;
                        var1.method_46416(0.0F, var22, var23);

                        var1.method_22907(switch (var20[2]) {
                           case "x" -> new Quaternionf().rotationX((float)Math.toRadians(var21));
                           case "y" -> new Quaternionf().rotationY((float)Math.toRadians(var21));
                           default -> new Quaternionf().rotationZ((float)Math.toRadians(var21));
                        });
                        var1.method_46416(0.0F, -var22, -var23);
                     } else if (var16.startsWith("flap:")) {
                        int var29 = Integer.parseInt(var16.substring(5));
                        float var31 = (float)(0.5 + 0.5 * Math.sin(var10 * 2.6));
                        float var33 = -var29 * (6.0F + 30.0F * var31);
                        var1.method_46416(0.0F, 0.0F, 0.21875F);
                        var1.method_22907(new Quaternionf().rotationY((float)Math.toRadians(var33)));
                        var1.method_22907(new Quaternionf().rotationZ((float)Math.toRadians(var29 * 6.0F * (var31 - 0.5F))));
                        var1.method_46416(0.0F, 0.0F, -0.21875F);
                     }

                     class_1921 var30 = var15.alpha() < 255 && !var15.glow() ? class_12249.method_76000(WHITE) : class_12249.method_75994(WHITE);
                     int var32 = var15.glow() ? 15728880 : var3;
                     var2.method_73483(var1, var30, (var2x, var3x) -> emit(var3x, var2x, var15, var32));
                  } finally {
                     var1.method_22909();
                  }
               }
            }

            if ("halo".equals(var8)) {
               this.haloGlow(var1, var2, var13, var10);
            }
         }
      }
   }

   private void haloGlow(class_4587 var1, class_11659 var2, boolean var3, double var4) {
      class_630 var6 = ((class_591)this.method_17165()).field_3398;
      if (var6 != null && var6.field_3665) {
         var1.method_22903();

         try {
            var6.method_22703(var1);
            float var7 = var3 ? 1.2636F : 1.08F;
            var1.method_46416(0.0F, -0.25F, 0.0F);
            var1.method_22905(var7, var7, var7);
            var1.method_46416(0.0F, 0.25F, 0.0F);
            var1.method_46416(0.015625F, -0.6875F - (float)Math.sin(var4 * 2.2) * 0.6F * 0.0625F, 0.015625F);
            float var8 = 0.82F + 0.18F * (float)Math.sin(var4 * 3.1);
            int var9 = (int)(235.0F * var8) << 24 | 16766282;
            int var10 = (int)(120.0F * var8) << 24 | 16761402;
            var2.method_73483(var1, class_12249.method_76014(RING), (var1x, var2x) -> flat(var2x, var1x, 0.45F, var9));
            var2.method_73483(var1, class_12249.method_76014(GLOW), (var1x, var2x) -> flat(var2x, var1x, 0.6875F, var10));
         } finally {
            var1.method_22909();
         }
      }
   }

   private static void flat(class_4588 var0, class_4665 var1, float var2, int var3) {
      float[][] var5 = new float[][]{{-var2, -var2, 0.0F, 0.0F}, {var2, -var2, 1.0F, 0.0F}, {var2, var2, 1.0F, 1.0F}, {-var2, var2, 0.0F, 1.0F}};

      for (int var4 = 0; var4 < 4; var4++) {
         fv(var0, var1, var5[var4][0], var5[var4][1], var5[var4][2], var5[var4][3], var3);
      }

      for (int var6 = 3; var6 >= 0; var6--) {
         fv(var0, var1, var5[var6][0], var5[var6][1], var5[var6][2], var5[var6][3], var3);
      }
   }

   private static void fv(class_4588 var0, class_4665 var1, float var2, float var3, float var4, float var5, int var6) {
      var0.method_56824(var1, var2, 0.0F, var3)
         .method_39415(var6)
         .method_22913(var4, var5)
         .method_22922(0)
         .method_60803(15728880)
         .method_60831(var1, 0.0F, -1.0F, 0.0F);
   }

   private void axolotl(class_4587 var1, class_11659 var2, int var3, class_1657 var4) {
      class_630 var5 = ((class_591)this.method_17165()).field_3398;
      if (var5 != null && var5.field_3665) {
         try {
            if (axolotlModel == null) {
               axolotlModel = new class_5772(class_310.method_1551().method_31974().method_32072(class_5602.field_28383));
            }

            CosmeticLayer.AxolotlRenderStateSetup.apply(AXO_STATE, (float)(System.nanoTime() / 1.0E9 % 3600.0 * 20.0));
            axolotlModel.method_33293(AXO_STATE);
            var1.method_22903();

            try {
               var5.method_22703(var1);
               boolean var6 = !var4.method_6118(class_1304.field_6169).method_7960();
               var1.method_46416(0.0F, (var6 ? -9.2F : -8.0F) * 0.0625F, 0.0F);
               var1.method_22905(0.5F, 0.5F, 0.5F);
               var1.method_46416(0.0F, -1.375F, 0.0F);
               var2.method_73491(axolotlModel.method_63512(), var1, class_12249.method_75994(AXOLOTL_BLUE), var3, 0, null);
            } finally {
               var1.method_22909();
            }
         } catch (Throwable var11) {
            LyricsZymu.LOG.warn("[LyricsZymu] Axolotl cosmetic failed: {}", var11.toString());
         }
      }
   }

   private void buddy(class_4587 var1, class_11659 var2, int var3, class_1657 var4, int var5, float var6, float var7) {
      class_630 var8 = ((class_591)this.method_17165()).field_3391;
      if (var8 != null && var8.field_3665) {
         class_591 var9 = Cosmetics.buddyFor(var5, System.nanoTime() / 1.0E9 % 3600.0, var6, var7);
         if (var9 != null) {
            boolean var10 = !var4.method_6118(class_1304.field_6174).method_7960();
            var1.method_22903();

            try {
               var8.method_22703(var1);
               var1.method_46416((var10 ? -6.9F : -6.2F) * 0.0625F, (var10 ? -1.2F : -0.2F) * 0.0625F, 0.0F);
               float var11 = 0.32F;
               var1.method_22905(var11, var11, var11);
               var1.method_46416(0.0F, -0.75F, 0.0F);
               var1.method_22907(new Quaternionf().rotationY((float)Math.toRadians(class_3532.method_15363(var6, -80.0F, 80.0F))));
               var2.method_73491(var9.method_63512(), var1, class_12249.method_76000(Cosmetics.KUZ3Y), var3, 0, null);
            } finally {
               var1.method_22909();
            }
         }
      }
   }

   private static void emit(class_4588 var0, class_4665 var1, CosmeticLayer.Group var2, int var3) {
      float[] var4 = var2.quads();
      int var5 = var2.alpha() << 24;
      boolean var6 = false;

      for (byte var7 = 0; var7 < var4.length; var7 += 16) {
         int var9 = var5 | Float.floatToRawIntBits(var4[var7]) & 16777215;
         float var10 = var2.glow() ? 0.0F : var4[var7 + 1];
         float var11 = var2.glow() ? 1.0F : var4[var7 + 2];
         float var12 = var2.glow() ? 0.0F : var4[var7 + 3];

         for (int var8 = 0; var8 < 4; var8++) {
            v(var0, var1, var4[var7 + 4 + var8 * 3], var4[var7 + 5 + var8 * 3], var4[var7 + 6 + var8 * 3], var9, var3, var10, var11, var12);
         }

         if (var6) {
            for (int var13 = 3; var13 >= 0; var13--) {
               v(var0, var1, var4[var7 + 4 + var13 * 3], var4[var7 + 5 + var13 * 3], var4[var7 + 6 + var13 * 3], var9, var3, -var10, -var11, -var12);
            }
         }
      }
   }

   private static void v(class_4588 var0, class_4665 var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8, float var9) {
      var0.method_56824(var1, var2, var3, var4)
         .method_39415(var5)
         .method_22913(0.5F, 0.5F)
         .method_22922(0)
         .method_60803(var6)
         .method_60831(var1, var7, var8, var9);
   }

   private static synchronized void load() {
      if (all == null) {
         HashMap var0 = new HashMap();

         try (InputStream var1 = CosmeticLayer.class.getResourceAsStream("/assets/lyricszymu/cosmetics.json")) {
            if (var1 != null) {
               for (JsonElement var4 : JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonArray()) {
                  JsonObject var5 = var4.getAsJsonObject();
                  ArrayList var6 = new ArrayList();

                  for (JsonElement var8 : var5.getAsJsonArray("groups")) {
                     var6.add(bake(var8.getAsJsonObject()));
                  }

                  var0.put(var5.get("id").getAsString(), var6);
               }
            }
         } catch (Exception var11) {
            LyricsZymu.LOG.warn("[LyricsZymu] Could not load cosmetics: {}", var11.toString());
         }

         all = var0;
      }
   }

   private void fox(class_4587 var1, class_11659 var2, int var3, class_1657 var4) {
      class_630 var5 = ((class_591)this.method_17165()).field_3398;
      if (var5 != null && var5.field_3665) {
         double var6 = System.nanoTime() / 1.0E9 % 3600.0;
         boolean var8 = !var4.method_6118(class_1304.field_6169).method_7960();
         float var9 = (float)Math.sin(var6 * 2.4) * 0.25F * 0.0625F;
         float var10 = (float)Math.sin(var6 * 1.9) * 3.5F;
         float var11 = (float)Math.sin(var6 * 1.15) * 4.5F;
         float var12 = Math.max(0.0F, (float)Math.sin(var6 * 1.7 + 0.4) - 0.9F) * 8.0F * (float)Math.sin(var6 * 28.0);
         float var13 = Math.max(0.0F, (float)Math.sin(var6 * 1.3 + 2.1) - 0.92F) * 8.0F * (float)Math.sin(var6 * 26.0);
         float var14 = (float)Math.sin(var6 * 4.2) * 14.0F;

         try {
            var1.method_22903();

            try {
               var5.method_22703(var1);
               var1.method_46416(0.0F, (var8 ? -9.2F : -8.0F) * 0.0625F, 0.0F);
               var1.method_22905(0.54F, 0.54F, 0.54F);
               class_1921 var15 = class_12249.method_75994(FOX_TEXTURE);
               var1.method_22903();

               try {
                  var1.method_46416(0.0F, -0.1875F + var9 * 0.4F, 0.03125F);
                  var1.method_22907(new Quaternionf().rotationX((float)Math.toRadians(90.0)));
                  var2.method_73483(var1, var15, (var1x, var2x) -> drawFoxBox(var2x, var1x, var3, 24, 15, -3.0F, -4.0F, -3.0F, 6.0F, 11.0F, 6.0F));
                  var1.method_22903();

                  try {
                     var1.method_46416(0.0F, 0.40625F, 0.0125F);
                     var1.method_22907(new Quaternionf().rotationZ((float)Math.toRadians(var14)));
                     var1.method_22907(new Quaternionf().rotationX((float)Math.toRadians(10.0F + (float)Math.sin(var6 * 2.6) * 4.0F)));
                     var2.method_73483(var1, var15, (var1x, var2x) -> drawFoxBox(var2x, var1x, var3, 30, 0, -2.0F, 0.0F, -2.5F, 4.0F, 9.0F, 5.0F));
                  } finally {
                     var1.method_22909();
                  }
               } finally {
                  var1.method_22909();
               }

               var2.method_73483(var1, var15, (var1x, var2x) -> {
                  drawFoxBox(var2x, var1x, var3, 13, 27, -3.2F, -2.4F, -4.2F, 2.0F, 2.4F, 2.0F);
                  drawFoxBox(var2x, var1x, var3, 4, 27, 1.2F, -2.4F, -4.2F, 2.0F, 2.4F, 2.0F);
                  drawFoxBox(var2x, var1x, var3, 13, 27, -3.4F, -2.4F, 3.6F, 2.0F, 2.4F, 2.0F);
                  drawFoxBox(var2x, var1x, var3, 4, 27, 1.4F, -2.4F, 3.6F, 2.0F, 2.4F, 2.0F);
               });
               var1.method_22903();

               try {
                  var1.method_46416(0.0F, -0.225F + var9, -0.2F);
                  var1.method_22907(new Quaternionf().rotationY((float)Math.toRadians(var11)));
                  var1.method_22907(new Quaternionf().rotationX((float)Math.toRadians(var10)));
                  var2.method_73483(var1, var15, (var1x, var2x) -> {
                     drawFoxBox(var2x, var1x, var3, 1, 5, -4.0F, -5.0F, -5.0F, 8.0F, 6.0F, 6.0F);
                     drawFoxBox(var2x, var1x, var3, 6, 18, -2.0F, -1.0F, -8.0F, 4.0F, 2.0F, 3.0F);
                  });
                  var1.method_22903();

                  try {
                     var1.method_22907(new Quaternionf().rotationZ((float)Math.toRadians(var13)));
                     var2.method_73483(var1, var15, (var1x, var2x) -> drawFoxBox(var2x, var1x, var3, 8, 1, -4.0F, -7.0F, -4.0F, 2.0F, 2.0F, 1.0F));
                  } finally {
                     var1.method_22909();
                  }

                  var1.method_22903();

                  try {
                     var1.method_22907(new Quaternionf().rotationZ((float)Math.toRadians(-var12)));
                     var2.method_73483(var1, var15, (var1x, var2x) -> drawFoxBox(var2x, var1x, var3, 15, 1, 2.0F, -7.0F, -4.0F, 2.0F, 2.0F, 1.0F));
                  } finally {
                     var1.method_22909();
                  }
               } finally {
                  var1.method_22909();
               }
            } finally {
               var1.method_22909();
            }
         } catch (Throwable var70) {
            LyricsZymu.LOG.warn("[LyricsZymu] Fox cosmetic failed: {}", var70.toString());
         }
      }
   }

   private static void drawFoxBox(
      class_4588 var0, class_4665 var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8, float var9, float var10
   ) {
      float var11 = var5 * 0.0625F;
      float var12 = (var5 + var8) * 0.0625F;
      float var13 = var6 * 0.0625F;
      float var14 = (var6 + var9) * 0.0625F;
      float var15 = var7 * 0.0625F;
      float var16 = (var7 + var10) * 0.0625F;
      float var17 = 48.0F;
      float var18 = 32.0F;
      uvQuad(
         var0,
         var1,
         var2,
         0.0F,
         -1.0F,
         0.0F,
         var11,
         var13,
         var15,
         (var3 + var10) / var17,
         (var4 + var10) / var18,
         var12,
         var13,
         var15,
         (var3 + var10 + var8) / var17,
         (var4 + var10) / var18,
         var12,
         var13,
         var16,
         (var3 + var10 + var8) / var17,
         var4 / var18,
         var11,
         var13,
         var16,
         (var3 + var10) / var17,
         var4 / var18
      );
      uvQuad(
         var0,
         var1,
         var2,
         0.0F,
         1.0F,
         0.0F,
         var11,
         var14,
         var16,
         (var3 + var10 + var8) / var17,
         (var4 + var10) / var18,
         var12,
         var14,
         var16,
         (var3 + var10 + 2.0F * var8) / var17,
         (var4 + var10) / var18,
         var12,
         var14,
         var15,
         (var3 + var10 + 2.0F * var8) / var17,
         var4 / var18,
         var11,
         var14,
         var15,
         (var3 + var10 + var8) / var17,
         var4 / var18
      );
      uvQuad(
         var0,
         var1,
         var2,
         0.0F,
         0.0F,
         -1.0F,
         var11,
         var14,
         var15,
         (var3 + var10) / var17,
         (var4 + var10 + var9) / var18,
         var12,
         var14,
         var15,
         (var3 + var10 + var8) / var17,
         (var4 + var10 + var9) / var18,
         var12,
         var13,
         var15,
         (var3 + var10 + var8) / var17,
         (var4 + var10) / var18,
         var11,
         var13,
         var15,
         (var3 + var10) / var17,
         (var4 + var10) / var18
      );
      uvQuad(
         var0,
         var1,
         var2,
         0.0F,
         0.0F,
         1.0F,
         var12,
         var14,
         var16,
         (var3 + 2.0F * var10 + var8) / var17,
         (var4 + var10 + var9) / var18,
         var11,
         var14,
         var16,
         (var3 + 2.0F * var10 + 2.0F * var8) / var17,
         (var4 + var10 + var9) / var18,
         var11,
         var13,
         var16,
         (var3 + 2.0F * var10 + 2.0F * var8) / var17,
         (var4 + var10) / var18,
         var12,
         var13,
         var16,
         (var3 + 2.0F * var10 + var8) / var17,
         (var4 + var10) / var18
      );
      uvQuad(
         var0,
         var1,
         var2,
         -1.0F,
         0.0F,
         0.0F,
         var11,
         var14,
         var16,
         var3 / var17,
         (var4 + var10 + var9) / var18,
         var11,
         var14,
         var15,
         (var3 + var10) / var17,
         (var4 + var10 + var9) / var18,
         var11,
         var13,
         var15,
         (var3 + var10) / var17,
         (var4 + var10) / var18,
         var11,
         var13,
         var16,
         var3 / var17,
         (var4 + var10) / var18
      );
      uvQuad(
         var0,
         var1,
         var2,
         1.0F,
         0.0F,
         0.0F,
         var12,
         var14,
         var15,
         (var3 + var10 + var8) / var17,
         (var4 + var10 + var9) / var18,
         var12,
         var14,
         var16,
         (var3 + 2.0F * var10 + var8) / var17,
         (var4 + var10 + var9) / var18,
         var12,
         var13,
         var16,
         (var3 + 2.0F * var10 + var8) / var17,
         (var4 + var10) / var18,
         var12,
         var13,
         var15,
         (var3 + var10 + var8) / var17,
         (var4 + var10) / var18
      );
   }

   private static void uvQuad(
      class_4588 var0,
      class_4665 var1,
      int var2,
      float var3,
      float var4,
      float var5,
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
      float var20,
      float var21,
      float var22,
      float var23,
      float var24,
      float var25
   ) {
      uvVert(var0, var1, var6, var7, var8, var9, var10, var2, var3, var4, var5);
      uvVert(var0, var1, var11, var12, var13, var14, var15, var2, var3, var4, var5);
      uvVert(var0, var1, var16, var17, var18, var19, var20, var2, var3, var4, var5);
      uvVert(var0, var1, var21, var22, var23, var24, var25, var2, var3, var4, var5);
   }

   private static void uvVert(
      class_4588 var0, class_4665 var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, float var9, float var10
   ) {
      var0.method_56824(var1, var2, var3, var4)
         .method_39415(-1)
         .method_22913(var5, var6)
         .method_22922(0)
         .method_60803(var7)
         .method_60831(var1, var8, var9, var10);
   }

   private static long key(int var0, int var1, int var2) {
      return (long)(var0 + 4096) << 26 | (long)(var1 + 4096) << 13 | var2 + 4096;
   }

   private static CosmeticLayer.Group bake(JsonObject var0) {
      float var1 = var0.get("size").getAsFloat() * 0.0625F;
      float var2 = var0.has("oy") ? var0.get("oy").getAsFloat() * 0.0625F : 0.0F;
      JsonArray var3 = var0.getAsJsonArray("v");
      int var4 = var3.size() / 4;
      int[] var5 = new int[var4];
      int[] var6 = new int[var4];
      int[] var7 = new int[var4];
      int[] var8 = new int[var4];
      HashSet var9 = new HashSet();

      for (int var10 = 0; var10 < var4; var10++) {
         var5[var10] = var3.get(var10 * 4).getAsInt();
         var6[var10] = var3.get(var10 * 4 + 1).getAsInt();
         var7[var10] = var3.get(var10 * 4 + 2).getAsInt();
         var8[var10] = var3.get(var10 * 4 + 3).getAsInt();
         var9.add(key(var5[var10], var6[var10], var7[var10]));
      }

      boolean var23 = var0.get("glow").getAsBoolean();
      ArrayList var11 = new ArrayList();

      for (int var12 = 0; var12 < var4; var12++) {
         int var13 = var5[var12];
         int var14 = var6[var12];
         int var15 = var7[var12];
         int var16 = var8[var12];
         float var17 = var13 * var1;
         float var18 = (var13 + 1) * var1;
         float var19 = var14 * var1 + var2;
         float var20 = (var14 + 1) * var1 + var2;
         float var21 = var15 * var1;
         float var22 = (var15 + 1) * var1;
         if (!var9.contains(key(var13, var14 - 1, var15))) {
            face(var11, var16, var23 ? 1.0F : 1.0F, 0.0F, -1.0F, 0.0F, var17, var19, var21, var18, var19, var21, var18, var19, var22, var17, var19, var22);
         }

         if (!var9.contains(key(var13, var14 + 1, var15))) {
            face(var11, var16, var23 ? 1.0F : 0.55F, 0.0F, 1.0F, 0.0F, var17, var20, var22, var18, var20, var22, var18, var20, var21, var17, var20, var21);
         }

         if (!var9.contains(key(var13, var14, var15 - 1))) {
            face(var11, var16, var23 ? 1.0F : 0.9F, 0.0F, 0.0F, -1.0F, var17, var20, var21, var18, var20, var21, var18, var19, var21, var17, var19, var21);
         }

         if (!var9.contains(key(var13, var14, var15 + 1))) {
            face(var11, var16, var23 ? 1.0F : 0.8F, 0.0F, 0.0F, 1.0F, var18, var20, var22, var17, var20, var22, var17, var19, var22, var18, var19, var22);
         }

         if (!var9.contains(key(var13 - 1, var14, var15))) {
            face(var11, var16, var23 ? 1.0F : 0.72F, -1.0F, 0.0F, 0.0F, var17, var20, var22, var17, var20, var21, var17, var19, var21, var17, var19, var22);
         }

         if (!var9.contains(key(var13 + 1, var14, var15))) {
            face(var11, var16, var23 ? 1.0F : 0.72F, 1.0F, 0.0F, 0.0F, var18, var20, var21, var18, var20, var22, var18, var19, var22, var18, var19, var21);
         }
      }

      float[] var24 = new float[var11.size()];

      for (int var25 = 0; var25 < var24.length; var25++) {
         var24[var25] = (Float)var11.get(var25);
      }

      String var26 = var0.get("part").getAsString();
      return new CosmeticLayer.Group(
         var26, var0.get("anim").getAsString(), var23, var0.get("alpha").getAsInt(), var24, !"head".equals(var26) ? 1.0F : (var0.has("oy") ? 1.01F : 1.08F)
      );
   }

   private static void face(List<Float> var0, int var1, float var2, float var3, float var4, float var5, float... var6) {
      int var7 = Math.min(255, (int)((var1 >> 16 & 0xFF) * var2));
      int var8 = Math.min(255, (int)((var1 >> 8 & 0xFF) * var2));
      int var9 = Math.min(255, (int)((var1 & 0xFF) * var2));
      var0.add(Float.intBitsToFloat(var7 << 16 | var8 << 8 | var9));
      var0.add(var3);
      var0.add(var4);
      var0.add(var5);

      for (float var13 : var6) {
         var0.add(var13);
      }
   }

   private static final class AxolotlRenderStateSetup {
      static void apply(class_10000 var0, float var1) {
         var0.field_53260 = class_5767.field_28345;
         var0.field_53264 = 1.0F;
         var0.field_53263 = 0.0F;
         var0.field_53262 = 0.0F;
         var0.field_53261 = 0.0F;
         var0.field_53328 = var1;
         var0.field_53448 = 0.0F;
         var0.field_53447 = 0.0F;
         var0.field_53450 = 0.0F;
         var0.field_53451 = 0.0F;
      }
   }

   private record Group(String part, String anim, boolean glow, int alpha, float[] quads, float lift) {
   }
}
