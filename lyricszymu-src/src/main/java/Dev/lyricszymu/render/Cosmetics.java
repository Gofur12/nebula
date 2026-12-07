package Dev.lyricszymu.render;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.media.CosmeticSync;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Http;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_4597.class_4598;
import org.joml.Quaternionf;

public final class Cosmetics {
   public static final String[] IDS = new String[]{
      "none",
      "kuz3y_wqq",
      "astronaut_helmet",
      "axolotl",
      "fox",
      "snorkel",
      "cat_ears",
      "pixel_glasses",
      "halo",
      "hair_bow",
      "cap_back",
      "devil_horns",
      "viking",
      "cat_headphones",
      "straw_hat",
      "pirate_hat",
      "spartan",
      "dragon_wings",
      "red_dragon_wings",
      "bat_wings",
      "captain_hat",
      "knight_helmet",
      "top_hat",
      "witch_hat",
      "jack_o_lantern",
      "cowboy_hat",
      "snapback",
      "ninja_band",
      "traffic_cone"
   };
   private static final float SCALE = 0.3F;
   private static final class_2960 SKIN = LyricsZymu.id("cosmetic/buddy_skin");
   static final class_2960 KUZ3Y = LyricsZymu.id("textures/cosmetic/kuz3y_wqq.png");
   private static final Map<Integer, class_591> BUDDIES = new HashMap<>();
   private static class_591 wide;
   private static class_591 slim;
   private static String loadedName;
   private static String loadingName;
   private static boolean slimSkin;
   private static boolean ready;
   private static long nextTry;
   private static int tries;
   private static String lastWanted;

   static class_591 buddyFor(int var0, double var1, float var3, float var4) {
      class_591 var5;
      try {
         if (BUDDIES.size() > 32) {
            BUDDIES.clear();
         }

         var5 = BUDDIES.computeIfAbsent(var0, var0x -> new class_591(class_310.method_1551().method_31974().method_32072(class_5602.field_27581), true));
      } catch (Throwable var7) {
         return null;
      }

      pose(var5, var1);
      var5.field_3398.field_3675 = 0.0F;
      var5.field_3398.field_3654 = (float)Math.toRadians(class_3532.method_15363(var4, -60.0F, 60.0F));
      var5.field_3398.field_3674 = -0.04F * (float)Math.sin(var1 * 7.0);
      return var5;
   }

   static class_591 buddy(double var0) {
      class_591 var2 = model(true);
      if (var2 == null) {
         return null;
      }

      pose(var2, var0);
      return var2;
   }

   private static void pose(class_591 var0, double var1) {
      var0.method_63514();
      var0.method_2805(true);
      var0.field_3392.field_3654 = -1.35F;
      var0.field_3392.field_3675 = 0.18F;
      var0.field_3397.field_3654 = -1.35F;
      var0.field_3397.field_3675 = -0.18F;
      var0.field_3401.field_3654 = -0.15F;
      var0.field_3401.field_3674 = 2.55F + 0.38F * (float)Math.sin(var1 * 7.0);
      var0.field_27433.field_3654 = -0.55F;
      var0.field_27433.field_3674 = -0.12F;
      var0.field_3398.field_3675 = 0.25F * (float)Math.sin(var1 * 0.9);
      var0.field_3398.field_3654 = 0.08F + 0.05F * (float)Math.sin(var1 * 1.3);
      var0.field_3398.field_3674 = -0.06F * (float)Math.sin(var1 * 7.0);
   }

   private Cosmetics() {
   }

   public static void render(class_4587 var0, class_4597 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var1 != null) {
         for (class_1657 var4 : var2.field_1687.method_18456()) {
            if (wornBy(var4).contains("kuz3y_wqq")
               && (var4 != var2.field_1724 || !var2.field_1690.method_31044().method_31034())
               && !(var4.method_5707(var2.field_1773.method_19418().method_71156()) > 4096.0)) {
               renderOne(var0, var1, var4, "kuz3y_wqq");
            }
         }
      }
   }

   public static List<String> wornBy(class_1657 var0) {
      class_310 var1 = class_310.method_1551();
      if (!ConfigManager.get().enabled) {
         return List.of();
      }

      if (var0 == var1.field_1724) {
         return ConfigManager.get().worn();
      }

      String var2 = CosmeticSync.of(var0.method_5667());
      if (var2 != null && !var2.isEmpty() && !"none".equals(var2)) {
         ArrayList var3 = new ArrayList();

         for (String var7 : var2.split(",")) {
            if (!var7.isEmpty() && !"none".equals(var7) && !var3.contains(var7) && var3.size() < 5) {
               var3.add(var7);
            }
         }

         return var3;
      } else {
         return List.of();
      }
   }

   public static List<String> forEntity(int var0) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 == null) {
         return List.of();
      }

      if (var2.field_1724 != null && var0 == var2.field_1724.method_5628()) {
         return wornBy(var2.field_1724);
      }

      List var1;
      if (var2.field_1687.method_8469(var0) instanceof class_1657 var4) {
         var1 = wornBy(var4);
      } else {
         var1 = List.of();
      }

      return var1;
   }

   public static class_1657 playerOf(int var0) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 == null) {
         return null;
      }

      class_1297 var3 = var2.field_1687.method_8469(var0);
      class_1657 var1;
      return var3 instanceof class_1657 ? (var1 = (class_1657)var3) : null;
   }

   private static void renderOne(class_4587 var0, class_4597 var1, class_1657 var2, String var3) {
      class_310 var8 = class_310.method_1551();
      boolean var6;
      class_2960 var7;
      if ("kuz3y_wqq".equals(var3)) {
         var7 = KUZ3Y;
         var6 = true;
      } else {
         ensureSkin(var3);
         if (!ready || !var3.equals(loadedName)) {
            return;
         }

         var7 = SKIN;
         var6 = slimSkin;
      }

      if (!var2.method_5767()) {
         class_4050 var9 = var2.method_18376();
         if (var9 == class_4050.field_18076 || var9 == class_4050.field_18081) {
            class_591 var10 = model(var6);
            if (var10 != null) {
               float var11 = var8.method_61966().method_60637(false);
               class_243 var12 = var8.field_1773.method_19418().method_71156();
               class_243 var13 = var2.method_30950(var11);
               float var14 = class_3532.method_17821(var11, var2.field_6220, var2.field_6283);
               double var15 = Math.toRadians(var14);
               double var17 = Anim.seconds();
               double var19 = 0.38;
               double var4 = var2.method_18276() ? 1.12 : 1.4;
               if (!var2.method_6118(class_1304.field_6174).method_7960()) {
                  var19 += 0.06;
                  var4 += 0.09;
               }

               double var23 = var13.field_1352 - var12.field_1352 - Math.cos(var15) * var19;
               double var25 = var13.field_1351 - var12.field_1351 + var4;
               double var27 = var13.field_1350 - var12.field_1350 - Math.sin(var15) * var19;
               var10.method_63514();
               var10.method_2805(true);
               var10.field_3392.field_3654 = -1.35F;
               var10.field_3392.field_3675 = 0.18F;
               var10.field_3397.field_3654 = -1.35F;
               var10.field_3397.field_3675 = -0.18F;
               var10.field_3401.field_3654 = -0.15F;
               var10.field_3401.field_3674 = 2.55F + 0.38F * (float)Math.sin(var17 * 7.0);
               var10.field_27433.field_3654 = -0.55F;
               var10.field_27433.field_3674 = -0.12F;
               float var29 = class_3532.method_15393(class_3532.method_17821(var11, var2.field_6259, var2.field_6241) - var14);
               float var30 = class_3532.method_16439(var11, var2.field_6004, var2.method_36455());
               var10.field_3398.field_3675 = (float)Math.toRadians(class_3532.method_15363(var29, -75.0F, 75.0F));
               var10.field_3398.field_3654 = (float)Math.toRadians(class_3532.method_15363(var30, -60.0F, 60.0F));
               var10.field_3398.field_3674 = -0.04F * (float)Math.sin(var17 * 7.0);
               int var31 = var8.method_1561().method_23839(var2, var11);
               class_1921 var32 = class_12249.method_76000(var7);
               var0.method_22903();

               try {
                  var0.method_22904(var23, var25, var27);
                  var0.method_22907(new Quaternionf().rotationY((float)Math.toRadians(180.0F - var14)));
                  var0.method_22905(-0.3F, -0.3F, 0.3F);
                  var0.method_46416(0.0F, -0.75F, 0.0F);
                  var10.method_60879(var0, var1.method_73477(var32), var31, 0);
               } finally {
                  var0.method_22909();
               }

               if (var1 instanceof class_4598 var33) {
                  var33.method_22994(var32);
               }
            }
         }
      }
   }

   private static class_591 model(boolean var0) {
      try {
         class_310 var1 = class_310.method_1551();
         if (var0) {
            if (slim == null) {
               slim = new class_591(var1.method_31974().method_32072(class_5602.field_27581), true);
            }

            return slim;
         } else {
            if (wide == null) {
               wide = new class_591(var1.method_31974().method_32072(class_5602.field_27577), false);
            }

            return wide;
         }
      } catch (Throwable var2) {
         return null;
      }
   }

   private static void ensureSkin(String var0) {
      if (!var0.equals(loadedName) && !var0.equals(loadingName)) {
         if (!var0.equals(lastWanted)) {
            lastWanted = var0;
            tries = 0;
            nextTry = 0L;
            ready = false;
         }

         if (System.currentTimeMillis() >= nextTry && tries < 5) {
            tries++;
            loadingName = var0;
            Thread var3 = new Thread(
               () -> {
                  try {
                     Http.Response var1 = Http.get("https://api.mojang.com/users/profiles/minecraft/" + Http.enc(var0), null);
                     if (var1.code() != 200) {
                        throw new IllegalStateException("profile " + var1.code());
                     }

                     String var2 = JsonParser.parseString(var1.body()).getAsJsonObject().get("id").getAsString();
                     Http.Response var3x = Http.get("https://sessionserver.mojang.com/session/minecraft/profile/" + var2, null);
                     if (var3x.code() != 200) {
                        throw new IllegalStateException("session " + var3x.code());
                     }

                     String var4 = JsonParser.parseString(var3x.body())
                        .getAsJsonObject()
                        .getAsJsonArray("properties")
                        .get(0)
                        .getAsJsonObject()
                        .get("value")
                        .getAsString();
                     JsonObject var5 = JsonParser.parseString(new String(Base64.getDecoder().decode(var4), StandardCharsets.UTF_8))
                        .getAsJsonObject()
                        .getAsJsonObject("textures")
                        .getAsJsonObject("SKIN");
                     String var6 = var5.get("url").getAsString().replace("http://", "https://");
                     boolean var7 = var5.has("metadata") && "slim".equals(var5.getAsJsonObject("metadata").get("model").getAsString());
                     byte[] var8 = Http.getBytes(var6);
                     if (var8 == null) {
                        throw new IllegalStateException("skin download");
                     }

                     class_1011 var9 = legacy(class_1011.method_49277(var8));
                     class_310.method_1551().execute(() -> {
                        class_310.method_1551().method_1531().method_4616(SKIN, new class_1043(() -> "lyricszymu buddy skin", var9));
                        slimSkin = var7;
                        loadedName = var0;
                        ready = true;
                        if (var0.equals(loadingName)) {
                           loadingName = null;
                        }
                     });
                  } catch (Throwable var10) {
                     LyricsZymu.LOG.warn("[LyricsZymu] Could not load the skin of {}: {}", new Object[]{var0, var10.toString()});
                     nextTry = System.currentTimeMillis() + 20000L;
                     if (var0.equals(loadingName)) {
                        loadingName = null;
                     }
                  }
               },
               "LyricsZymu skin"
            );
            var3.setDaemon(true);
            var3.start();
         }
      }
   }

   private static class_1011 legacy(class_1011 var0) {
      if (var0.method_4323() != 32) {
         return var0;
      }

      class_1011 var3 = new class_1011(64, 64, true);

      for (int var2 = 0; var2 < 32; var2++) {
         for (int var1 = 0; var1 < 64; var1++) {
            var3.method_61941(var1, var2, var0.method_61940(var1, var2));
         }
      }

      for (int var5 = 0; var5 < 16; var5++) {
         for (int var4 = 0; var4 < 16; var4++) {
            var3.method_61941(16 + var4, 48 + var5, var0.method_61940(var4, 16 + var5));
            var3.method_61941(32 + var4, 48 + var5, var0.method_61940(40 + var4, 16 + var5));
         }
      }

      var0.close();
      return var3;
   }
}
