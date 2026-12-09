package Dev.lyricszymu.app.sky;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.config.Storage;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.joml.Matrix4f;

public final class SkyImage {
   public static final String RECOMMENDED = "4096 x 2048";
   private static final Identifier ID = Identifier.fromNamespaceAndPath("lyricszymu", "sky_picture");
   private static final int MAX_W = 1024;
   private static final int MAX_H = 512;
   private static String loadedName;
   private static boolean ready;
   private static String error = "";
   private static int imgW;
   private static int imgH;
   private static final Map<String, Identifier> THUMBS = new ConcurrentHashMap<>();
   private static final Map<String, int[]> DECODED = new ConcurrentHashMap<>();
   private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
   private static final ExecutorService THUMB_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu sky previews");
      var1.setDaemon(true);
      return var1;
   });
   private static final int TW = 160;
   private static final int TH = 80;
   private static List<String> cached = List.of();
   private static long cachedAt;
   private static float[][][] SPHERE;

   private SkyImage() {
   }

   public static Path dir() {
      return Storage.dir().resolve("sky");
   }

   public static List<String> files() {
      try {
         Files.createDirectories(dir());

         List var1;
         try (Stream<Path> var0 = Files.list(dir())) {
            var1 = var0.filter(var0x -> Files.isRegularFile(var0x)).map(var0x -> var0x.getFileName().toString()).filter(var0x -> {
               String var1x = var0x.toLowerCase(Locale.ROOT);
               return var1x.endsWith(".png") || var1x.endsWith(".jpg") || var1x.endsWith(".jpeg");
            }).sorted().toList();
         }

         return var1;
      } catch (Exception var5) {
         return List.of();
      }
   }

   public static String error() {
      return error;
   }

   public static String size() {
      return ready ? imgW + " x " + imgH : "";
   }

   public static Identifier thumb(String var0) {
      Identifier var1 = THUMBS.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         int[] var2 = DECODED.remove(var0);
         if (var2 == null) {
            if (LOADING.add(var0)) {
               THUMB_EXEC.execute(() -> {
                  try {
                     BufferedImage var1x = ImageIO.read(dir().resolve(var0).toFile());
                     if (var1x == null) {
                        return;
                     }

                     BufferedImage var2x = new BufferedImage(160, 80, 2);
                     Graphics2D var3x = var2x.createGraphics();
                     var3x.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                     var3x.drawImage(var1x, 0, 0, 160, 80, null);
                     var3x.dispose();
                     int[] var4x = new int[12800];

                     for (int var5x = 0; var5x < 80; var5x++) {
                        for (int var6x = 0; var6x < 160; var6x++) {
                           var4x[var5x * 160 + var6x] = var2x.getRGB(var6x, var5x) | 0xFF000000;
                        }
                     }

                     DECODED.put(var0, var4x);
                  } catch (Throwable var7) {
                  }
               });
            }

            return null;
         } else {
            NativeImage var3 = new NativeImage(160, 80, false);

            for (int var4 = 0; var4 < 80; var4++) {
               for (int var5 = 0; var5 < 160; var5++) {
                  var3.setPixel(var5, var4, var2[var4 * 160 + var5]);
               }
            }

            var1 = Identifier.fromNamespaceAndPath("lyricszymu", "sky_thumb/" + Integer.toHexString(var0.hashCode()));
            Minecraft.getInstance().getTextureManager().register(var1, new DynamicTexture(() -> "lyricszymu sky preview", var3));
            THUMBS.put(var0, var1);
            return var1;
         }
      }
   }

   public static void reload() {
      for (Identifier var1 : THUMBS.values()) {
         Minecraft.getInstance().getTextureManager().release(var1);
      }

      THUMBS.clear();
      LOADING.clear();
      cachedAt = 0L;
      loadedName = null;
      ready = false;
   }

   public static void openFolder() {
      try {
         Files.createDirectories(dir());
         Util.getPlatform().openPath(dir());
      } catch (Exception var1) {
      }
   }

   private static String chosen() {
      Config var1 = Core.cfg();
      long var2 = System.currentTimeMillis();
      if (var2 - cachedAt > 3000L) {
         cached = files();
         cachedAt = var2;
      }

      List var0 = cached;
      if (cached.isEmpty()) {
         return null;
      } else {
         return var1.skyImageFile != null && var0.contains(var1.skyImageFile) ? var1.skyImageFile : (String)var0.get(0);
      }
   }

   public static boolean active() {
      Config var0 = Core.cfg();
      if (var0.skyImage) {
         String var1 = chosen();
         if (var1 == null) {
            error = "none";
            return false;
         } else {
            if (!var1.equals(loadedName)) {
               load(var1);
            }

            return ready;
         }
      } else {
         if (loadedName != null || ready) {
            loadedName = null;
            ready = false;

            try {
               Minecraft.getInstance().getTextureManager().release(ID);
            } catch (Throwable var2) {
            }
         }

         return false;
      }
   }

   private static void load(String var0) {
      loadedName = var0;
      ready = false;
      error = "";

      try {
         BufferedImage var1 = ImageIO.read(dir().resolve(var0).toFile());
         if (var1 == null) {
            error = "format";
            return;
         }

         int var2 = var1.getWidth();
         int var3 = var1.getHeight();
         int var4 = Math.max(512, Math.min(1024, var2));
         int var5 = var4 / 2;
         BufferedImage var6 = var1;
         if (var4 != var2 || var5 != var3) {
            var6 = new BufferedImage(var4, var5, 2);
            Graphics2D var7 = var6.createGraphics();
            var7.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var7.drawImage(var1, 0, 0, var4, var5, null);
            var7.dispose();
         }

         NativeImage var11 = new NativeImage(var4, var5, false);

         for (int var8 = 0; var8 < var5; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
               var11.setPixel(var9, var8, var6.getRGB(var9, var8) | 0xFF000000);
            }
         }

         Minecraft.getInstance().getTextureManager().register(ID, new DynamicTexture(() -> "lyricszymu sky picture", var11));
         imgW = var2;
         imgH = var3;
         ready = true;
      } catch (Throwable var10) {
         error = "read";
         Core.LOG.warn("[LyricsZymu] Could not load the sky picture {}", var0, var10);
      }
   }

   static void draw(MultiBufferSource var0, Matrix4f var1, double var2, float var4, float var5) {
      if (ready && !(var4 < 0.01F)) {
         VertexConsumer var6 = var0.getBuffer(RenderTypes.text(ID));
         int var7 = Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, var5)));
         int var8 = Math.round(255.0F * Math.min(1.0F, var4)) << 24 | var7 << 16 | var7 << 8 | var7;
         float var9 = (float)var2;
         byte var10 = 64;
         byte var11 = 32;
         float[][][] var12 = sphere();

         for (int var13 = 0; var13 < var11; var13++) {
            float var14 = 1.0F - (float)var13 / var11;
            float var15 = 1.0F - (float)(var13 + 1) / var11;
            float[][] var16 = var12[var13];
            float[][] var17 = var12[var13 + 1];

            for (int var18 = 0; var18 < var10; var18++) {
               float var19 = (float)var18 / var10;
               float var20 = (float)(var18 + 1) / var10;
               float[] var21 = var16[var18];
               float[] var22 = var16[var18 + 1];
               float[] var23 = var17[var18 + 1];
               float[] var24 = var17[var18];
               v(var6, var1, var21[0] * var9, var21[1] * var9, var21[2] * var9, var19, var14, var8);
               v(var6, var1, var22[0] * var9, var22[1] * var9, var22[2] * var9, var20, var14, var8);
               v(var6, var1, var23[0] * var9, var23[1] * var9, var23[2] * var9, var20, var15, var8);
               v(var6, var1, var24[0] * var9, var24[1] * var9, var24[2] * var9, var19, var15, var8);
               v(var6, var1, var24[0] * var9, var24[1] * var9, var24[2] * var9, var19, var15, var8);
               v(var6, var1, var23[0] * var9, var23[1] * var9, var23[2] * var9, var20, var15, var8);
               v(var6, var1, var22[0] * var9, var22[1] * var9, var22[2] * var9, var20, var14, var8);
               v(var6, var1, var21[0] * var9, var21[1] * var9, var21[2] * var9, var19, var14, var8);
            }
         }
      }
   }

   private static float[][][] sphere() {
      if (SPHERE != null) {
         return SPHERE;
      } else {
         byte var0 = 64;
         byte var1 = 32;
         float[][][] var2 = new float[var1 + 1][var0 + 1][3];

         for (int var3 = 0; var3 <= var1; var3++) {
            double var4 = Math.toRadians(-90.0 + 180.0 * var3 / var1);
            double var6 = Math.cos(var4);
            float var8 = (float)Math.sin(var4);

            for (int var9 = 0; var9 <= var0; var9++) {
               double var10 = Math.toRadians(360.0 * var9 / var0);
               var2[var3][var9][0] = (float)(-Math.sin(var10) * var6);
               var2[var3][var9][1] = var8;
               var2[var3][var9][2] = (float)(Math.cos(var10) * var6);
            }
         }

         SPHERE = var2;
         return var2;
      }
   }

   private static void v(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      var0.addVertex(var1, var2, var3, var4).setColor(var7).setUv(var5, var6).setLight(15728880);
   }
}
