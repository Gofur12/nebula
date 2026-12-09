package Dev.lyricszymu.app.sky;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.hud.Anim;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class SkyTextures {
   public static final Identifier SPRITES = Identifier.fromNamespaceAndPath("lyricszymu", "sky/sprites");
   public static final Identifier SNOWFLAKE = Identifier.fromNamespaceAndPath("lyricszymu", "sky/snowflake");
   private static volatile NativeImage flakePending;
   private static boolean flakeReady;
   public static final int W = 1024;
   public static final int H = 256;
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Core-SkyPaint");
      var1.setDaemon(true);
      var1.setPriority(4);
      return var1;
   });
   private static volatile String wantKey = "";
   private static volatile SkyTextures.Pending pending;
   private static String doneKey = "";
   private static int[] base;
   private static int[] fx;
   private static int version = 0;
   private static boolean spritesReady;
   private static boolean spritesFailed;
   private static volatile NativeImage spritePending;
   private static boolean spritesRequested;
   private static long shownAt = 0L;

   private SkyTextures() {
   }

   public static SkyPainter.Spec spec(SkyPreset var0) {
      if (var0 == SkyPreset.CUSTOM) {
         SkyPreset.applyCustom();
      }

      return new SkyPainter.Spec(
         var0.name(), var0.top, var0.horizon, WorldSky.aurora1(var0), WorldSky.aurora2(var0), var0.stars, var0.aurora, var0.moon, var0.weather.name()
      );
   }

   public static String key(SkyPainter.Spec var0) {
      return var0.kind()
         + "_"
         + Integer.toHexString(var0.top())
         + "_"
         + Integer.toHexString(var0.horizon())
         + "_"
         + Integer.toHexString(var0.a1())
         + "_"
         + Integer.toHexString(var0.a2())
         + "_"
         + var0.stars()
         + "_"
         + var0.aurora()
         + "_"
         + Integer.toHexString(var0.moon());
   }

   public static void request(SkyPreset var0) {
      SkyPainter.Spec var1 = spec(var0);
      String var2 = key(var1);
      if (!var2.equals(wantKey)) {
         wantKey = var2;
         EXEC.execute(() -> {
            try {
               if (!var2.equals(wantKey)) {
                  return;
               }

               int[] var2x = SkyPainter.opaqueBase(SkyPainter.smooth(SkyPainter.base(var1, 1024, 256), 1024, 256, false), var1, 1024, 256);
               if (!var2.equals(wantKey)) {
                  return;
               }

               int[] var3 = SkyPainter.fx(var1, 1024, 256);
               if (var3 != null) {
                  var3 = SkyPainter.smooth(var3, 1024, 256, true);
               }

               pending = new SkyTextures.Pending(var2, var2x, var3);
            } catch (Throwable var4) {
               Core.LOG.warn("Himmel konnte nicht gemalt werden", var4);
            }
         });
      }
   }

   public static void update() {
      if (!spritesRequested) {
         spritesRequested = true;
         EXEC.execute(() -> {
            try {
               spritePending = image(SkyPainter.sprites(), 256, 64);
               flakePending = image(SkyPainter.snowflake(), 128, 128);
            } catch (Throwable var1x) {
               Core.LOG.warn("Partikel-Bilder fehlen", var1x);
               spritesFailed = true;
            }
         });
      }

      NativeImage var2 = spritePending;
      if (spritePending != null) {
         spritePending = null;

         try {
            Minecraft.getInstance().getTextureManager().register(SPRITES, new DynamicTexture(() -> "lyricszymu_sprites", var2));
            spritesReady = true;
         } catch (Throwable var5) {
            spritesFailed = true;
         }
      }

      NativeImage var1 = flakePending;
      if (flakePending != null) {
         flakePending = null;

         try {
            Minecraft.getInstance().getTextureManager().register(SNOWFLAKE, new DynamicTexture(() -> "lyricszymu_snowflake", var1));
            flakeReady = true;
         } catch (Throwable var4) {
         }
      }

      SkyTextures.Pending var0 = pending;
      if (pending != null) {
         pending = null;
         if (var0.key().equals(wantKey)) {
            base = var0.base();
            fx = var0.fx();
            doneKey = var0.key();
            version++;
            shownAt = System.currentTimeMillis();
         }
      }
   }

   public static boolean ready() {
      return base != null && doneKey.equals(wantKey);
   }

   public static boolean hasFx() {
      return fx != null;
   }

   public static int[] base() {
      return base;
   }

   public static int[] fx() {
      return fx;
   }

   public static int version() {
      return version;
   }

   public static boolean flakeReady() {
      return flakeReady;
   }

   public static boolean spritesReady() {
      return spritesReady && !spritesFailed;
   }

   public static float fadeIn() {
      return Anim.outCubic(Anim.since(shownAt, 1400L));
   }

   private static NativeImage image(int[] var0, int var1, int var2) {
      NativeImage var3 = new NativeImage(var1, var2, false);

      for (int var4 = 0; var4 < var2; var4++) {
         int var5 = var4 * var1;

         for (int var6 = 0; var6 < var1; var6++) {
            var3.setPixel(var6, var4, var0[var5 + var6]);
         }
      }

      return var3;
   }

   public static void clearUnused() {
      base = null;
      fx = null;
      pending = null;
      wantKey = "";
      doneKey = "";
   }

   private record Pending(String key, int[] base, int[] fx) {
   }
}
