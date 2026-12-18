package Dev.lyricszymu.gui;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.util.Col;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class CoverArt {
   private static final int MAX_CACHED_TEXTURES = 8;
   private static final class_2960 DEFAULT_ID = LyricsZymu.id("dynamic/cover");
   private static final ExecutorService COVER_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-CoverDecode");
      var1.setDaemon(true);
      return var1;
   });
   private static final AtomicInteger SLOT_GEN = new AtomicInteger();
   private static final Map<String, CoverArt.CachedEntry> CACHE = new LinkedHashMap<>(12, 0.75F, true);
   private static long loadedSeq = -2L;
   private static String activeCacheKey = "";
   private static volatile CoverArt.CachedEntry activeEntry = null;
   private static volatile int[] decoded = null;
   private static volatile long decodedSeq = -3L;
   private static volatile String decodedKey = "";

   private CoverArt() {
   }

   public static class_2960 id() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.id : DEFAULT_ID;
   }

   private static String coverKey(MediaManager var0, byte[] var1) {
      String var2 = var0.track() != null ? var0.track().key() : "";
      int var3 = var1.length;
      if (var1.length > 0) {
         var3 = var3 * 31 + (var1[0] & 255);
         var3 = var3 * 31 + (var1[var1.length / 2] & 255);
         var3 = var3 * 31 + (var1[var1.length - 1] & 255);
      }

      return var2 + "|" + var1.length + "|" + var3;
   }

   public static boolean ready() {
      MediaManager var0 = MediaManager.get();
      long var1 = var0.coverSeq();
      if (var1 != var0.songSeq()) {
         if (activeEntry != null && loadedSeq != var1) {
            activeEntry = null;
            activeCacheKey = "";
         }

         return false;
      } else if (var1 == loadedSeq) {
         CoverArt.CachedEntry var9 = activeEntry;
         if (var9 != null) {
            return true;
         }

         int[] var10 = decoded;
         if (var10 != null && decodedSeq == var1) {
            CoverArt.CachedEntry var11 = uploadToCache(decodedKey, var10);
            decoded = null;
            if (var11 != null) {
               activeEntry = var11;
               activeCacheKey = decodedKey;
               return true;
            }
         }

         return false;
      } else {
         byte[] var3 = var0.cover();
         if (var3 != null && var3.length != 0) {
            String var4 = coverKey(var0, var3);
            CoverArt.CachedEntry var5 = CACHE.get(var4);
            if (var5 != null) {
               loadedSeq = var1;
               activeEntry = var5;
               activeCacheKey = var4;
               decoded = null;
               return true;
            } else {
               loadedSeq = var1;
               activeEntry = null;
               activeCacheKey = var4;
               decoded = null;
               long var6 = var1;
               String var8 = var4;
               COVER_EXEC.submit(() -> {
                  if (var6 == var0.songSeq()) {
                     try {
                        BufferedImage var5x = ImageIO.read(new ByteArrayInputStream(var3));
                        if (var5x == null) {
                           return;
                        }

                        int var6x = Math.min(var5x.getWidth(), var5x.getHeight());
                        int var7 = (var5x.getWidth() - var6x) / 2;
                        int var8x = (var5x.getHeight() - var6x) / 2;
                        int var9x = Math.min(128, var6x);
                        int[] var10x = new int[var9x * var9x + 1];
                        var10x[0] = var9x;

                        for (int var11x = 0; var11x < var9x; var11x++) {
                           int var12 = var8x + var11x * var6x / var9x;

                           for (int var13 = 0; var13 < var9x; var13++) {
                              var10x[1 + var11x * var9x + var13] = 0xFF000000 | var5x.getRGB(var7 + var13 * var6x / var9x, var12) & 16777215;
                           }
                        }

                        decodedKey = var8;
                        decodedSeq = var6;
                        decoded = var10x;
                     } catch (Throwable var14) {
                     }
                  }
               });
               return false;
            }
         } else {
            loadedSeq = var1;
            activeEntry = null;
            activeCacheKey = "";
            decoded = null;
            return false;
         }
      }
   }

   private static CoverArt.CachedEntry uploadToCache(String var0, int[] var1) {
      try {
         int var2 = var1[0];
         int var3 = SLOT_GEN.incrementAndGet();
         class_2960 var4 = LyricsZymu.id("dynamic/cover_" + var3);
         class_2960 var5 = LyricsZymu.id("dynamic/cover_round_" + var3);
         class_1011 var6 = new class_1011(var2, var2, false);

         for (int var7 = 0; var7 < var2; var7++) {
            for (int var8 = 0; var8 < var2; var8++) {
               var6.method_61941(var8, var7, var1[1 + var7 * var2 + var8]);
            }
         }

         class_1060 var17 = class_310.method_1551().method_1531();
         var17.method_4616(var4, new class_1043(() -> "lyricszymu cover " + var3, var6));
         int var18 = Math.min(var2, 96);
         class_1011 var9 = new class_1011(var18, var18, false);
         float var10 = var18 / 2.0F;

         for (int var11 = 0; var11 < var18; var11++) {
            for (int var12 = 0; var12 < var18; var12++) {
               float var13 = (float)Math.hypot(var12 + 0.5F - var10, var11 + 0.5F - var10);
               float var14 = Math.max(0.0F, Math.min(1.0F, var10 - var13));
               int var15 = var1[1 + var11 * var2 / var18 * var2 + var12 * var2 / var18];
               var9.method_61941(var12, var11, (int)(var14 * 255.0F) << 24 | var15 & 16777215);
            }
         }

         var17.method_4616(var5, new class_1043(() -> "lyricszymu cover round " + var3, var9));
         int var19 = vividOf(var1);
         CoverArt.CachedEntry var20 = new CoverArt.CachedEntry(var4, var5, var2, var2, var18, var19);
         CACHE.put(var0, var20);

         while (CACHE.size() > 8) {
            String var21 = CACHE.keySet().iterator().next();
            CoverArt.CachedEntry var22 = CACHE.remove(var21);
            if (var22 != null) {
               destroyEntry(var22);
            }
         }

         return var20;
      } catch (Throwable var16) {
         LyricsZymu.LOG.debug("Cover art failed", var16);
         return null;
      }
   }

   public static int vivid() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.vivid : 0;
   }

   private static int vividOf(int[] var0) {
      double var1 = 0.0;
      double var3 = 0.0;
      double var5 = 0.0;
      double var7 = 0.0;
      int var9 = var0[0];
      float[] var10 = new float[3];

      for (byte var11 = 1; var11 < 1 + var9 * var9; var11 += 3) {
         int var12 = var0[var11];
         int var13 = var12 >> 16 & 0xFF;
         int var14 = var12 >> 8 & 0xFF;
         int var15 = var12 & 0xFF;
         Color.RGBtoHSB(var13, var14, var15, var10);
         double var16 = var10[1] * var10[1] * var10[2] * var10[2] + 1.0E-4;
         var1 += var13 * var16;
         var3 += var14 * var16;
         var5 += var15 * var16;
         var7 += var16;
      }

      if (var7 <= 0.0) {
         return 13938487;
      }

      Color.RGBtoHSB((int)(var1 / var7), (int)(var3 / var7), (int)(var5 / var7), var10);
      return Color.HSBtoRGB(var10[0], Math.max(0.45F, var10[1]), Math.max(0.85F, var10[2])) & 16777215;
   }

   public static void clearUnused() {
      LZConfig var0 = ConfigManager.get();
      if (!var0.enabled || MediaManager.get().track() == null) {
         activeEntry = null;
         activeCacheKey = "";
         decoded = null;
         loadedSeq = -2L;
      }
   }

   public static void drawRound(class_332 var0, float var1, float var2, float var3, float var4) {
      CoverArt.CachedEntry var5 = activeEntry;
      if (var5 != null) {
         float var6 = Gfx.scale();
         int var7 = Math.max(2, Math.round(var3 * 2.0F * var6));
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var1, var2);
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(
            class_10799.field_56883, var5.idRound, -var7 / 2, -var7 / 2, 0.0F, 0.0F, var7, var7, var5.rw, var5.rw, var5.rw, var5.rw, Col.alpha(-1, var4)
         );
         var0.method_51448().popMatrix();
      }
   }

   public static void draw(class_332 var0, float var1, float var2, float var3, float var4) {
      CoverArt.CachedEntry var5 = activeEntry;
      if (var5 != null) {
         float var6 = Gfx.scale();
         int var7 = Math.round(var3 * var6);
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var1, var2);
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(class_10799.field_56883, var5.id, 0, 0, 0.0F, 0.0F, var7, var7, var5.w, var5.h, var5.w, var5.h, Col.alpha(-1, var4));
         var0.method_51448().popMatrix();
      }
   }

   private static void destroyEntry(CoverArt.CachedEntry var0) {
      try {
         class_1060 var1 = class_310.method_1551().method_1531();
         var1.method_4615(var0.id);
         var1.method_4615(var0.idRound);
      } catch (Throwable var2) {
      }
   }

   private static final class CachedEntry {
      final class_2960 id;
      final class_2960 idRound;
      final int w;
      final int h;
      final int rw;
      final int vivid;

      CachedEntry(class_2960 var1, class_2960 var2, int var3, int var4, int var5, int var6) {
         this.id = var1;
         this.idRound = var2;
         this.w = var3;
         this.h = var4;
         this.rw = var5;
         this.vivid = var6;
      }
   }
}
