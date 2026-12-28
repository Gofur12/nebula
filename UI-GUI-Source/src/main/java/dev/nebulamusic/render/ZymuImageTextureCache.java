package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.LiveRequestOverlay;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import dev.nebulamusicmusic.util.Col;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class ZymuImageTextureCache {
   public static final int AVATAR_PX = 48;
   public static final int COVER_PX = 96;
   public static final float COVER_RADIUS_PX = 14.0F;
   public static final int MAX_AVATAR_TEXTURES = 64;
   public static final int MAX_COVER_TEXTURES = 48;
   private static final int MAX_FALLBACK_AVATARS = 32;
   private static final int MAX_FALLBACK_COVERS = 16;
   private static final int MAX_DOWNLOAD_BYTES = 524288;
   private static final long TIMEOUT_MS = 4500L;
   private static final long RETRY_DELAY_1_MS = 1200L;
   private static final long RETRY_DELAY_2_MS = 2500L;
   private static final long COOLDOWN_AFTER_RETRIES_MS = 30000L;
   private static final int MAX_LIGHT_RETRIES = 2;
   private static final Pattern GOOGLE_SIZE_PAT = Pattern.compile("=w\\d+-h\\d+[^/?&#]*");
   private static final Pattern GOOGLE_S_WEBP_PAT = Pattern.compile("(=s\\d+[^/?&#]*)-rw\\b");
   private static final Pattern YT_VI_WEBP_PAT = Pattern.compile("^(https?://[^/]+)/vi_webp/([^/]+)/([^/?&#]+)\\.webp(.*)$", 2);
   private static final Pattern YT_VI_JPG_PAT = Pattern.compile("^(https?://[^/]+)/vi/([^/]+)/([^/?&#]+)(\\.(?:jpg|jpeg|png|webp))?(.*)$", 2);
   private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Mobile Safari/537.36";
   private static final int[] CIRCLE_MASK_48 = buildCircleAlphaMask(48);
   private static final int[] ROUND_MASK_48 = ChatBubbleThemeArt.buildRoundedSquareAlphaMask(48, 8.0F);
   private static final int[] ROUND_MASK_96 = buildRoundedAlphaMask(96, 14.0F);
   private static final ExecutorService WORKER_POOL = Executors.newFixedThreadPool(4, var0 -> {
      Thread var1 = new Thread(var0, "Nebula-ImgCache");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HTTP_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-ImgHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .followRedirects(Redirect.NORMAL)
      .connectTimeout(Duration.ofMillis(4500L))
      .executor(HTTP_POOL)
      .build();
   private static final Object CACHE_LOCK = new Object();
   private static final Map<String, ZymuImageTextureCache.CachedEntry> AVATAR_LRU = new LinkedHashMap<>(80, 0.75F, true);
   private static final Map<String, ZymuImageTextureCache.CachedEntry> COVER_LRU = new LinkedHashMap<>(64, 0.75F, true);
   private static final Map<String, ZymuImageTextureCache.CachedEntry> AVATAR_FALLBACK_LRU = new LinkedHashMap<>(40, 0.75F, true);
   private static final Map<String, ZymuImageTextureCache.CachedEntry> COVER_FALLBACK_LRU = new LinkedHashMap<>(24, 0.75F, true);
   private static final Set<String> IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final Set<String> PINNED_EXPLICIT_COVER_KEYS = ConcurrentHashMap.newKeySet();
   private static final ConcurrentHashMap<String, ZymuImageTextureCache.FailureState> FAILED_STATES = new ConcurrentHashMap<>();
   private static final AtomicInteger TEX_SEQ = new AtomicInteger(0);
   private static final AtomicInteger EPOCH = new AtomicInteger(0);
   private static volatile Thread renderThreadHint = null;
   private static volatile class_2960 bubbleCardGlassId = null;
   private static volatile class_2960 bubbleCardRimId = null;
   private static volatile class_2960 bubbleCardWhiteGlassId = null;
   private static volatile class_2960 bubbleCardSharpId = null;
   private static volatile class_2960 bubbleCardSharpRimId = null;
   private static final Map<String, ZymuImageTextureCache.CachedEntry> THEMED_CARD_CACHE = new LinkedHashMap<>(12);
   private static final Map<String, ZymuImageTextureCache.CachedEntry> THEMED_AVFRAME_CACHE = new LinkedHashMap<>(16);
   private static final int[][] GLYPH_MASKS = initGlyphMasks();

   private ZymuImageTextureCache() {
   }

   public static void pinCoverUrl(String var0) {
      String var1 = normalizeUrl(var0);
      if (!var1.isEmpty()) {
         PINNED_EXPLICIT_COVER_KEYS.add("cv|" + var1);
         if (PINNED_EXPLICIT_COVER_KEYS.size() > 32) {
            Iterator var2 = PINNED_EXPLICIT_COVER_KEYS.iterator();
            if (var2.hasNext()) {
               var2.next();
               var2.remove();
            }
         }
      }
   }

   public static class_2960 getAvatarTexture(String var0, String var1, int var2) {
      return getAvatarTexture(var0, var1, var2, false);
   }

   public static class_2960 getAvatarTexture(String var0, String var1, int var2, boolean var3) {
      String var4 = normalizeUrl(var0);
      if (!var4.isEmpty()) {
         String var5 = (var3 ? "sq|" : "pp|") + var4;
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var7 = AVATAR_LRU.get(var5);
            if (var7 != null) {
               return var7.id;
            }
         }

         scheduleFetch(var5, var4, true);
      }

      return getOrCreateAvatarFallback(var1, var2, var3);
   }

   public static class_2960 getCoverTexture(String var0, String var1, int var2) {
      String var3 = normalizeUrl(var0);
      if (!var3.isEmpty()) {
         String var4 = "cv|" + var3;
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var6 = COVER_LRU.get(var4);
            if (var6 != null) {
               return var6.id;
            }
         }

         scheduleFetch(var4, var3, false);
      }

      return getOrCreateCoverFallback(var1, var2);
   }

   public static boolean drawAvatar2D(class_332 var0, String var1, String var2, int var3, float var4, float var5, float var6, float var7) {
      return drawAvatar2D(var0, var1, var2, var3, var4, var5, var6, var7, false);
   }

   public static boolean drawAvatar2D(class_332 var0, String var1, String var2, int var3, float var4, float var5, float var6, float var7, boolean var8) {
      float var9 = clamp01(var7);
      if (var0 != null && !(var6 <= 0.5F) && !(var9 <= 0.01F)) {
         captureRenderThread();
         class_2960 var10 = getAvatarTexture(var1, var2, var3, var8);
         if (var10 == null) {
            return false;
         }

         drawTexturedSquare2D(var0, var10, 48, var4, var5, var6, var9);
         return true;
      } else {
         return false;
      }
   }

   public static class_2960 getThemedBubbleCardTexture(NebulaConfig.ChatBubbleTheme var0, boolean var1) {
      int var2 = var0 != null ? var0.ordinal() : 0;
      if (var2 == 0) {
         return null;
      }

      String var3 = "card|" + var2 + "|" + (var1 ? "1" : "0");
      synchronized (CACHE_LOCK) {
         ZymuImageTextureCache.CachedEntry var5 = THEMED_CARD_CACHE.get(var3);
         if (var5 != null) {
            return var5.id;
         }
      }

      if (!isLikelyRenderThread()) {
         class_310 var16 = class_310.method_1551();
         if (var16 != null) {
            var16.execute(() -> getThemedBubbleCardTexture(var0, var1));
         }

         return null;
      } else {
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var17 = THEMED_CARD_CACHE.get(var3);
            if (var17 != null) {
               return var17.id;
            }

            class_1060 var6 = textureManager();
            if (var6 == null) {
               return null;
            }

            int[] var7 = ChatBubbleThemeArt.buildCardPixels(var2, var1, 256, 96);
            int var8 = TEX_SEQ.incrementAndGet();
            String var9 = "dynamic/nebula_tcard_" + var2 + "_" + (var1 ? "p" : "s") + "_" + var8;
            class_2960 var10 = Nebula.id(var9);
            class_1043 var11 = uploadArgb(var6, var10, 256, 96, var7, var9);
            if (var11 == null) {
               return null;
            }

            THEMED_CARD_CACHE.put(var3, new ZymuImageTextureCache.CachedEntry(var10, var11));
            return var10;
         }
      }
   }

   public static class_2960 getThemedAvatarFrameTexture(NebulaConfig.ChatBubbleTheme var0, boolean var1, boolean var2) {
      int var3 = var0 != null ? var0.ordinal() : 0;
      if (var3 == 0) {
         return null;
      }

      String var4 = "avf|" + var3 + "|" + (var1 ? "1" : "0") + "|" + (var2 ? "sq" : "ci");
      synchronized (CACHE_LOCK) {
         ZymuImageTextureCache.CachedEntry var6 = THEMED_AVFRAME_CACHE.get(var4);
         if (var6 != null) {
            return var6.id;
         }
      }

      if (!isLikelyRenderThread()) {
         class_310 var17 = class_310.method_1551();
         if (var17 != null) {
            var17.execute(() -> getThemedAvatarFrameTexture(var0, var1, var2));
         }

         return null;
      } else {
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var18 = THEMED_AVFRAME_CACHE.get(var4);
            if (var18 != null) {
               return var18.id;
            }

            class_1060 var7 = textureManager();
            if (var7 == null) {
               return null;
            }

            int[] var8 = ChatBubbleThemeArt.buildAvatarFramePixels(var3, var1, var2, 48);
            int var9 = TEX_SEQ.incrementAndGet();
            String var10 = "dynamic/nebula_avf_" + var3 + "_" + (var1 ? "p" : "s") + "_" + (var2 ? "sq" : "ci") + "_" + var9;
            class_2960 var11 = Nebula.id(var10);
            class_1043 var12 = uploadArgb(var7, var11, 48, 48, var8, var10);
            if (var12 == null) {
               return null;
            }

            THEMED_AVFRAME_CACHE.put(var4, new ZymuImageTextureCache.CachedEntry(var11, var12));
            return var11;
         }
      }
   }

   public static boolean drawThemedBubbleCard2D(
      class_332 var0, NebulaConfig.ChatBubbleTheme var1, boolean var2, float var3, float var4, float var5, float var6, float var7
   ) {
      float var8 = clamp01(var7);
      if (var0 != null && !(var5 <= 2.0F) && !(var6 <= 2.0F) && !(var8 <= 0.01F)) {
         captureRenderThread();
         class_2960 var9 = getThemedBubbleCardTexture(var1, var2);
         if (var9 == null) {
            return false;
         }

         float var10 = Math.max(2.0F, var5 * 0.022F);
         float var11 = Math.max(2.5F, var6 * 0.11F);
         float var12 = Math.max(2.0F, var6 * 0.06F);
         drawTexturedRect2D(var0, var9, 256, 96, var3 - var10, var4 - var11, var5 + var10 * 2.0F, var6 + var11 + var12, var8);
         return true;
      } else {
         return false;
      }
   }

   public static boolean drawAvatarFrame2D(
      class_332 var0, NebulaConfig.ChatBubbleTheme var1, boolean var2, boolean var3, float var4, float var5, float var6, float var7
   ) {
      float var8 = clamp01(var7);
      if (var0 != null && !(var6 <= 2.0F) && !(var8 <= 0.01F)) {
         captureRenderThread();
         class_2960 var9 = getThemedAvatarFrameTexture(var1, var2, var3);
         if (var9 == null) {
            return false;
         }

         float var10 = Math.max(1.2F, var6 * 0.09F);
         drawTexturedSquare2D(var0, var9, 48, var4 - var10, var5 - var10, var6 + var10 * 2.0F, var8);
         return true;
      } else {
         return false;
      }
   }

   public static boolean drawCover2D(class_332 var0, String var1, String var2, int var3, float var4, float var5, float var6, float var7) {
      float var8 = clamp01(var7);
      if (var0 != null && !(var6 <= 0.5F) && !(var8 <= 0.01F)) {
         captureRenderThread();
         class_2960 var9 = getCoverTexture(var1, var2, var3);
         if (var9 == null) {
            return false;
         }

         drawTexturedSquare2D(var0, var9, 96, var4, var5, var6, var8);
         return true;
      } else {
         return false;
      }
   }

   public static class_2960 getBubbleCardGlassTexture() {
      class_2960 var0 = bubbleCardGlassId;
      if (var0 != null) {
         return var0;
      }

      if (!isLikelyRenderThread()) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null) {
            var8.execute(ZymuImageTextureCache::getBubbleCardGlassTexture);
         }

         return bubbleCardGlassId;
      } else {
         synchronized (CACHE_LOCK) {
            if (bubbleCardGlassId != null) {
               return bubbleCardGlassId;
            }

            short var2 = 128;
            byte var3 = 64;
            int[] var4 = buildRoundedGlassCardPixels(var2, var3, 10.0F);
            class_2960 var5 = registerArgbTextureImmediate("bubble_glass", var2, var3, var4);
            bubbleCardGlassId = var5;
            return var5;
         }
      }
   }

   public static class_2960 getBubbleCardRimTexture() {
      class_2960 var0 = bubbleCardRimId;
      if (var0 != null) {
         return var0;
      }

      if (!isLikelyRenderThread()) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null) {
            var8.execute(ZymuImageTextureCache::getBubbleCardRimTexture);
         }

         return bubbleCardRimId;
      } else {
         synchronized (CACHE_LOCK) {
            if (bubbleCardRimId != null) {
               return bubbleCardRimId;
            }

            short var2 = 128;
            byte var3 = 64;
            int[] var4 = buildRoundedRimPixels(var2, var3, 10.0F, 1.8F);
            class_2960 var5 = registerArgbTextureImmediate("bubble_rim", var2, var3, var4);
            bubbleCardRimId = var5;
            return var5;
         }
      }
   }

   public static class_2960 getBubbleCardWhiteGlassTexture() {
      class_2960 var0 = bubbleCardWhiteGlassId;
      if (var0 != null) {
         return var0;
      }

      if (!isLikelyRenderThread()) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null) {
            var8.execute(ZymuImageTextureCache::getBubbleCardWhiteGlassTexture);
         }

         return bubbleCardWhiteGlassId;
      } else {
         synchronized (CACHE_LOCK) {
            if (bubbleCardWhiteGlassId != null) {
               return bubbleCardWhiteGlassId;
            }

            short var2 = 128;
            byte var3 = 64;
            int[] var4 = buildRoundedTintedCardPixels(var2, var3, 10.0F);
            class_2960 var5 = registerArgbTextureImmediate("bubble_white_glass", var2, var3, var4);
            bubbleCardWhiteGlassId = var5;
            return var5;
         }
      }
   }

   public static class_2960 getBubbleCardSharpTexture() {
      class_2960 var0 = bubbleCardSharpId;
      if (var0 != null) {
         return var0;
      }

      if (!isLikelyRenderThread()) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null) {
            var8.execute(ZymuImageTextureCache::getBubbleCardSharpTexture);
         }

         return bubbleCardSharpId;
      } else {
         synchronized (CACHE_LOCK) {
            if (bubbleCardSharpId != null) {
               return bubbleCardSharpId;
            }

            short var2 = 128;
            byte var3 = 64;
            int[] var4 = buildRoundedTintedCardPixels(var2, var3, 2.5F);
            class_2960 var5 = registerArgbTextureImmediate("bubble_sharp", var2, var3, var4);
            bubbleCardSharpId = var5;
            return var5;
         }
      }
   }

   public static class_2960 getBubbleCardSharpRimTexture() {
      class_2960 var0 = bubbleCardSharpRimId;
      if (var0 != null) {
         return var0;
      }

      if (!isLikelyRenderThread()) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null) {
            var8.execute(ZymuImageTextureCache::getBubbleCardSharpRimTexture);
         }

         return bubbleCardSharpRimId;
      } else {
         synchronized (CACHE_LOCK) {
            if (bubbleCardSharpRimId != null) {
               return bubbleCardSharpRimId;
            }

            short var2 = 128;
            byte var3 = 64;
            int[] var4 = buildRoundedRimPixels(var2, var3, 2.5F, 1.8F);
            class_2960 var5 = registerArgbTextureImmediate("bubble_sharp_rim", var2, var3, var4);
            bubbleCardSharpRimId = var5;
            return var5;
         }
      }
   }

   public static void clearAll() {
      EPOCH.incrementAndGet();
      IN_FLIGHT.clear();
      FAILED_STATES.clear();
      PINNED_EXPLICIT_COVER_KEYS.clear();
      Runnable var0 = () -> {
         class_1060 var0x = textureManager();
         synchronized (CACHE_LOCK) {
            destroyMapEntries(var0x, AVATAR_LRU);
            destroyMapEntries(var0x, COVER_LRU);
            destroyMapEntries(var0x, AVATAR_FALLBACK_LRU);
            destroyMapEntries(var0x, COVER_FALLBACK_LRU);
            destroyMapEntries(var0x, THEMED_CARD_CACHE);
            destroyMapEntries(var0x, THEMED_AVFRAME_CACHE);
            if (var0x != null && bubbleCardGlassId != null) {
               safeDestroy(var0x, bubbleCardGlassId, null);
            }

            if (var0x != null && bubbleCardRimId != null) {
               safeDestroy(var0x, bubbleCardRimId, null);
            }

            if (var0x != null && bubbleCardWhiteGlassId != null) {
               safeDestroy(var0x, bubbleCardWhiteGlassId, null);
            }

            if (var0x != null && bubbleCardSharpId != null) {
               safeDestroy(var0x, bubbleCardSharpId, null);
            }

            if (var0x != null && bubbleCardSharpRimId != null) {
               safeDestroy(var0x, bubbleCardSharpRimId, null);
            }

            bubbleCardGlassId = null;
            bubbleCardRimId = null;
            bubbleCardWhiteGlassId = null;
            bubbleCardSharpId = null;
            bubbleCardSharpRimId = null;
         }
      };
      class_310 var1 = class_310.method_1551();
      if (var1 != null) {
         var1.execute(var0);
      } else {
         var0.run();
      }
   }

   public static int cachedAvatarCount() {
      synchronized (CACHE_LOCK) {
         return AVATAR_LRU.size();
      }
   }

   public static int cachedCoverCount() {
      synchronized (CACHE_LOCK) {
         return COVER_LRU.size();
      }
   }

   private static void drawTexturedSquare2D(class_332 var0, class_2960 var1, int var2, float var3, float var4, float var5, float var6) {
      drawTexturedRect2D(var0, var1, var2, var2, var3, var4, var5, var5, var6);
   }

   private static void drawTexturedRect2D(class_332 var0, class_2960 var1, int var2, int var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = clamp01(var8);
      if (!(var9 <= 0.01F) && !(var6 <= 0.5F) && !(var7 <= 0.5F)) {
         float var10 = Math.max(0.01F, Gfx.scale());
         int var11 = Math.max(2, Math.round(var6 * var10));
         int var12 = Math.max(2, Math.round(var7 * var10));
         var0.method_51448().pushMatrix();

         try {
            var0.method_51448().translate(var4, var5);
            var0.method_51448().scale(1.0F / var10, 1.0F / var10);
            var0.method_25293(class_10799.field_56883, var1, 0, 0, 0.0F, 0.0F, var11, var12, var2, var3, var2, var3, Col.alpha(-1, var9));
         } finally {
            var0.method_51448().popMatrix();
         }
      }
   }

   private static void scheduleFetch(String var0, String var1, boolean var2) {
      if (!isRetryCoolingDown(var0)) {
         if (IN_FLIGHT.add(var0)) {
            int var3 = EPOCH.get();
            WORKER_POOL.execute(() -> {
               try {
                  if (var3 == EPOCH.get()) {
                     List var4 = buildCandidateUrls(var1, var2);
                     BufferedImage var5 = null;

                     for (String var7 : (Iterable<String>)(Iterable<?>)var4) {
                        if (var3 != EPOCH.get()) {
                           return;
                        }

                        byte[] var8 = downloadBytes(var7, 524288);
                        if (var8 != null && var8.length != 0) {
                           BufferedImage var9 = decodeBufferedImage(var8);
                           if (var9 != null && var9.getWidth() > 0 && var9.getHeight() > 0) {
                              var5 = var9;
                              break;
                           }
                        }
                     }

                     if (var5 != null && var3 == EPOCH.get()) {
                        int var16 = var2 ? 48 : 96;
                        boolean var17 = var2 && var0.startsWith("sq|");
                        int[] var18 = var2 ? (var17 ? ROUND_MASK_48 : CIRCLE_MASK_48) : ROUND_MASK_96;
                        int[] var19 = resizeCenterCropAndMask(var5, var16, var18);
                        if (var19 != null && var3 == EPOCH.get()) {
                           class_310 var10 = class_310.method_1551();
                           if (var10 != null) {
                              var10.execute(() -> {
                                 if (var3 == EPOCH.get()) {
                                    if (registerLoadedLruTexture(var0, var19, var2)) {
                                       FAILED_STATES.remove(var0);
                                    } else {
                                       recordFailure(var0);
                                    }
                                 }
                              });
                           }
                        } else {
                           recordFailure(var0);
                        }
                     } else {
                        recordFailure(var0);
                     }
                  }
               } catch (Throwable var14) {
                  recordFailure(var0);
               } finally {
                  IN_FLIGHT.remove(var0);
               }
            });
         }
      }
   }

   private static boolean registerLoadedLruTexture(String var0, int[] var1, boolean var2) {
      int var3 = var2 ? 48 : 96;
      int var4 = var2 ? 64 : 48;
      Map var5 = var2 ? AVATAR_LRU : COVER_LRU;
      class_1060 var6 = textureManager();
      if (var6 == null) {
         return false;
      }

      synchronized (CACHE_LOCK) {
         if (var5.containsKey(var0)) {
            return true;
         }

         int var8 = TEX_SEQ.incrementAndGet();
         String var9 = (var2 ? "dynamic/nebula_pp_" : "dynamic/nebula_cv_") + var8;
         class_2960 var10 = Nebula.id(var9);
         class_1043 var11 = uploadArgb(var6, var10, var3, var3, var1, var9);
         if (var11 == null) {
            return false;
         }

         var5.put(var0, new ZymuImageTextureCache.CachedEntry(var10, var11));
         if (var2) {
            evictOverflow(var6, var5, var4, null);
         } else {
            evictOverflow(var6, var5, var4, collectPinnedCoverKeys());
         }

         return true;
      }
   }

   private static class_2960 getOrCreateAvatarFallback(String var0, int var1, boolean var2) {
      char var3 = resolveInitial(var0);
      int var4 = resolvePaletteColor(var0, var1);
      int var5 = var4 & 16777215;
      String var6 = (var2 ? "fb_sq_pp|" : "fb_pp|") + var3 + "|" + Integer.toHexString(var5);
      synchronized (CACHE_LOCK) {
         ZymuImageTextureCache.CachedEntry var8 = AVATAR_FALLBACK_LRU.get(var6);
         if (var8 != null) {
            return var8.id;
         }
      }

      if (!isLikelyRenderThread()) {
         class_310 var19 = class_310.method_1551();
         if (var19 != null) {
            var19.execute(() -> getOrCreateAvatarFallback(var0, var1, var2));
         }

         return null;
      } else {
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var20 = AVATAR_FALLBACK_LRU.get(var6);
            if (var20 != null) {
               return var20.id;
            }

            class_1060 var9 = textureManager();
            if (var9 == null) {
               return null;
            }

            int[] var10 = buildFallbackAvatarPixels(48, var3, var4, var2);
            int var11 = TEX_SEQ.incrementAndGet();
            String var12 = (var2 ? "dynamic/nebula_fb_sq_pp_" : "dynamic/nebula_fb_pp_") + var11;
            class_2960 var13 = Nebula.id(var12);
            class_1043 var14 = uploadArgb(var9, var13, 48, 48, var10, var12);
            if (var14 == null) {
               return null;
            }

            AVATAR_FALLBACK_LRU.put(var6, new ZymuImageTextureCache.CachedEntry(var13, var14));
            evictOverflow(var9, AVATAR_FALLBACK_LRU, 32, null);
            return var13;
         }
      }
   }

   private static class_2960 getOrCreateCoverFallback(String var0, int var1) {
      int var2 = resolvePaletteColor(var0, var1);
      int var3 = var2 & 16777215;
      String var4 = "fb_cv|" + Integer.toHexString(var3);
      synchronized (CACHE_LOCK) {
         ZymuImageTextureCache.CachedEntry var6 = COVER_FALLBACK_LRU.get(var4);
         if (var6 != null) {
            return var6.id;
         }
      }

      if (!isLikelyRenderThread()) {
         class_310 var17 = class_310.method_1551();
         if (var17 != null) {
            var17.execute(() -> getOrCreateCoverFallback(var0, var1));
         }

         return null;
      } else {
         synchronized (CACHE_LOCK) {
            ZymuImageTextureCache.CachedEntry var18 = COVER_FALLBACK_LRU.get(var4);
            if (var18 != null) {
               return var18.id;
            }

            class_1060 var7 = textureManager();
            if (var7 == null) {
               return null;
            }

            int[] var8 = buildFallbackCoverPixels(96, var2);
            int var9 = TEX_SEQ.incrementAndGet();
            String var10 = "dynamic/nebula_fb_cv_" + var9;
            class_2960 var11 = Nebula.id(var10);
            class_1043 var12 = uploadArgb(var7, var11, 96, 96, var8, var10);
            if (var12 == null) {
               return null;
            }

            COVER_FALLBACK_LRU.put(var4, new ZymuImageTextureCache.CachedEntry(var11, var12));
            evictOverflow(var7, COVER_FALLBACK_LRU, 16, null);
            return var11;
         }
      }
   }

   private static class_2960 registerArgbTextureImmediate(String var0, int var1, int var2, int[] var3) {
      class_1060 var4 = textureManager();
      if (var4 == null) {
         return null;
      }

      int var5 = TEX_SEQ.incrementAndGet();
      String var6 = "dynamic/nebula_" + var0 + "_" + var5;
      class_2960 var7 = Nebula.id(var6);
      class_1043 var8 = uploadArgb(var4, var7, var1, var2, var3, var6);
      return var8 != null ? var7 : null;
   }

   private static class_1043 uploadArgb(class_1060 var0, class_2960 var1, int var2, int var3, int[] var4, String var5) {
      try {
         class_1011 var6 = new class_1011(var2, var3, false);

         for (int var7 = 0; var7 < var3; var7++) {
            int var8 = var7 * var2;

            for (int var9 = 0; var9 < var2; var9++) {
               var6.method_61941(var9, var7, var4[var8 + var9]);
            }
         }

         class_1043 var11 = new class_1043(() -> "nebula " + var5, var6);
         var0.method_4616(var1, var11);
         return var11;
      } catch (Throwable var10) {
         return null;
      }
   }

   private static Set<String> collectPinnedCoverKeys() {
      HashSet var0 = new HashSet<>(PINNED_EXPLICIT_COVER_KEYS);

      try {
         String var1 = normalizeUrl(LiveRequestOverlay.activeMorphCoverUrl());
         if (!var1.isEmpty()) {
            var0.add("cv|" + var1);
         }
      } catch (Throwable var8) {
      }

      try {
         NativeAudioPlayer.NativeTrack var10 = NativeAudioPlayer.get().activeTrack();
         if (var10 != null && var10.coverUrl != null) {
            String var2 = normalizeUrl(var10.coverUrl);
            if (!var2.isEmpty()) {
               var0.add("cv|" + var2);
            }
         }
      } catch (Throwable var7) {
      }

      try {
         StreamRequestManager var11 = StreamBridgeManager.get().requests();
         if (var11 != null) {
            QueuedSongRequest var12 = var11.currentRequest();
            if (var12 != null) {
               String var3 = normalizeUrl(var12.coverUrl());
               if (!var3.isEmpty()) {
                  var0.add("cv|" + var3);
               }
            }

            List var13 = var11.queuedRequestsSnapshot();
            if (var13 != null) {
               for (QueuedSongRequest var5 : (Iterable<QueuedSongRequest>)(Iterable<?>)var13) {
                  if (var5 != null) {
                     String var6 = normalizeUrl(var5.coverUrl());
                     if (!var6.isEmpty()) {
                        var0.add("cv|" + var6);
                     }
                  }
               }
            }
         }
      } catch (Throwable var9) {
      }

      return var0;
   }

   private static void evictOverflow(class_1060 var0, Map<String, ZymuImageTextureCache.CachedEntry> var1, int var2, Set<String> var3) {
      if (var3 != null && !var3.isEmpty()) {
         int var8 = 0;

         for (String var11 : var1.keySet()) {
            if (!var3.contains(var11)) {
               var8++;
            }
         }

         if (var8 > var2) {
            Iterator var10 = var1.entrySet().iterator();

            while (var8 > var2 && var10.hasNext()) {
               Entry var12 = (Entry)var10.next();
               if (!var3.contains(var12.getKey())) {
                  var10.remove();
                  var8--;
                  ZymuImageTextureCache.CachedEntry var7 = (ZymuImageTextureCache.CachedEntry)var12.getValue();
                  if (var7 != null) {
                     safeDestroy(var0, var7.id, var7.texture);
                  }
               }
            }
         }
      } else {
         Iterator var4 = var1.entrySet().iterator();

         while (var1.size() > var2 && var4.hasNext()) {
            Entry var5 = (Entry)var4.next();
            var4.remove();
            ZymuImageTextureCache.CachedEntry var6 = (ZymuImageTextureCache.CachedEntry)var5.getValue();
            if (var6 != null) {
               safeDestroy(var0, var6.id, var6.texture);
            }
         }
      }
   }

   private static void destroyMapEntries(class_1060 var0, Map<String, ZymuImageTextureCache.CachedEntry> var1) {
      for (ZymuImageTextureCache.CachedEntry var3 : var1.values()) {
         if (var3 != null) {
            safeDestroy(var0, var3.id, var3.texture);
         }
      }

      var1.clear();
   }

   private static void safeDestroy(class_1060 var0, class_2960 var1, class_1043 var2) {
      if (var0 != null && var1 != null) {
         try {
            var0.method_4615(var1);
         } catch (Throwable var5) {
         }
      }

      if (var2 != null) {
         try {
            var2.close();
         } catch (Throwable var4) {
         }
      }
   }

   private static class_1060 textureManager() {
      class_310 var0 = class_310.method_1551();
      return var0 != null ? var0.method_1531() : null;
   }

   private static int[] resizeCenterCropAndMask(BufferedImage var0, int var1, int[] var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      if (var3 > 0 && var4 > 0) {
         int var5 = Math.min(var3, var4);
         int var6 = (var3 - var5) / 2;
         int var7 = (var4 - var5) / 2;
         BufferedImage var8 = new BufferedImage(var1, var1, 2);
         Graphics2D var9 = var8.createGraphics();

         try {
            var9.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var9.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            var9.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var9.drawImage(var0, 0, 0, var1, var1, var6, var7, var6 + var5, var7 + var5, null);
         } finally {
            var9.dispose();
         }

         int[] var10 = var8.getRGB(0, 0, var1, var1, null, 0, var1);

         for (int var11 = 0; var11 < var10.length; var11++) {
            int var12 = var2[var11] >>> 24 & 0xFF;
            int var13 = var10[var11] >>> 24 & 0xFF;
            int var14 = (var12 * var13 + 127) / 255;
            var10[var11] = var14 << 24 | var10[var11] & 16777215;
         }

         return var10;
      } else {
         return null;
      }
   }

   private static int[] buildCircleAlphaMask(int var0) {
      int[] var1 = new int[var0 * var0];
      float var2 = var0 * 0.5F;
      float var3 = var2 - 0.6F;

      for (int var4 = 0; var4 < var0; var4++) {
         float var5 = var4 + 0.5F - var2;
         int var6 = var4 * var0;

         for (int var7 = 0; var7 < var0; var7++) {
            float var8 = var7 + 0.5F - var2;
            float var9 = (float)Math.hypot(var8, var5);
            float var10 = Math.max(0.0F, Math.min(1.0F, var3 - var9 + 0.75F));
            var1[var6 + var7] = Math.round(var10 * 255.0F) << 24;
         }
      }

      return var1;
   }

   private static int[] buildRoundedAlphaMask(int var0, float var1) {
      int[] var2 = new int[var0 * var0];
      float var3 = var0 * 0.5F;
      float var4 = Math.max(2.0F, Math.min(var3, var1));
      float var5 = var3 - var4 - 0.5F;

      for (int var6 = 0; var6 < var0; var6++) {
         float var7 = Math.max(0.0F, Math.abs(var6 + 0.5F - var3) - var5);
         int var8 = var6 * var0;

         for (int var9 = 0; var9 < var0; var9++) {
            float var10 = Math.max(0.0F, Math.abs(var9 + 0.5F - var3) - var5);
            float var11 = (float)Math.hypot(var10, var7);
            float var12 = Math.max(0.0F, Math.min(1.0F, var4 - var11 + 0.6F));
            var2[var8 + var9] = Math.round(var12 * 255.0F) << 24;
         }
      }

      return var2;
   }

   private static int[] buildFallbackAvatarPixels(int var0, char var1, int var2, boolean var3) {
      int[] var4 = new int[var0 * var0];
      int var5 = lightenRgb(var2, 0.18F);
      int var6 = darkenRgb(var2, 0.34F);
      int var7 = lightenRgb(var2, 0.45F);
      float var8 = var0 * 0.5F;
      float var9 = var3 ? 8.0F * (var0 / 48.0F) : var8 - 0.6F;
      float var10 = var3 ? var8 - var9 - 0.5F : 0.0F;

      for (int var11 = 0; var11 < var0; var11++) {
         float var12 = var3 ? Math.max(0.0F, Math.abs(var11 + 0.5F - var8) - var10) : var11 + 0.5F - var8;
         float var13 = (float)var11 / (var0 - 1);
         int var14 = lerpRgb(var5, var6, var13);
         int var15 = var11 * var0;

         for (int var16 = 0; var16 < var0; var16++) {
            float var17 = var3 ? Math.max(0.0F, Math.abs(var16 + 0.5F - var8) - var10) : var16 + 0.5F - var8;
            float var18 = (float)Math.hypot(var17, var12);
            float var19 = Math.max(0.0F, Math.min(1.0F, var9 - var18 + 0.75F));
            if (var19 <= 0.005F) {
               var4[var15 + var16] = 0;
            } else {
               int var20 = var14;
               if (var18 > var9 - 2.0F) {
                  var20 = lerpRgb(var20, var7, 0.55F);
               }

               int var21 = Math.round(var19 * 255.0F);
               var4[var15 + var16] = var21 << 24 | var20 & 16777215;
            }
         }
      }

      int[] var26 = glyphForChar(var1);
      byte var27 = 4;
      int var28 = 5 * var27;
      int var29 = 7 * var27;
      int var30 = (var0 - var28) / 2;
      int var31 = (var0 - var29) / 2;

      for (int var32 = 0; var32 < 7; var32++) {
         int var33 = var26[var32];

         for (int var34 = 0; var34 < 5; var34++) {
            if ((var33 & 1 << 4 - var34) != 0) {
               for (int var35 = 0; var35 < var27; var35++) {
                  int var36 = var31 + var32 * var27 + var35;
                  if (var36 >= 0 && var36 < var0) {
                     for (int var22 = 0; var22 < var27; var22++) {
                        int var23 = var30 + var34 * var27 + var22;
                        if (var23 >= 0 && var23 < var0) {
                           int var24 = var36 * var0 + var23;
                           int var25 = var4[var24] >>> 24;
                           if (var25 > 0) {
                              var4[var24] = var25 << 24 | 16317180;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var4;
   }

   private static int[] buildFallbackCoverPixels(int var0, int var1) {
      int[] var2 = new int[var0 * var0];
      int var3 = lightenRgb(var1, 0.12F);
      int var4 = darkenRgb(var1, 0.52F);
      int var5 = lightenRgb(var1, 0.35F);
      float var6 = var0 * 0.5F;
      float var7 = 14.0F;
      float var8 = var6 - var7 - 0.5F;

      for (int var9 = 0; var9 < var0; var9++) {
         float var10 = Math.max(0.0F, Math.abs(var9 + 0.5F - var6) - var8);
         int var11 = var9 * var0;

         for (int var12 = 0; var12 < var0; var12++) {
            float var13 = Math.max(0.0F, Math.abs(var12 + 0.5F - var6) - var8);
            float var14 = (float)Math.hypot(var13, var10);
            float var15 = Math.max(0.0F, Math.min(1.0F, var7 - var14 + 0.6F));
            if (var15 <= 0.005F) {
               var2[var11 + var12] = 0;
            } else {
               float var16 = (var12 * 0.45F + var9 * 0.55F) / (var0 - 1);
               int var17 = lerpRgb(var3, var4, Math.max(0.0F, Math.min(1.0F, var16)));
               if (var14 > var7 - 2.2F) {
                  var17 = lerpRgb(var17, var5, 0.48F);
               }

               int var18 = Math.round(var15 * 255.0F);
               var2[var11 + var12] = var18 << 24 | var17 & 16777215;
            }
         }
      }

      drawNoteDisc(var2, var0, 34.0F, 64.0F, 8.5F, -460036);
      drawNoteDisc(var2, var0, 62.0F, 58.0F, 8.5F, -460036);
      fillRectAlpha(var2, var0, 39, 30, 4, 34, -460036);
      fillRectAlpha(var2, var0, 67, 24, 4, 34, -460036);

      for (int var19 = 39; var19 <= 70; var19++) {
         float var20 = (var19 - 39) / 31.0F;
         int var21 = Math.round(30.0F - var20 * 6.0F);

         for (int var22 = 0; var22 < 7; var22++) {
            int var23 = var21 + var22;
            if (var23 >= 0 && var23 < var0) {
               int var24 = var23 * var0 + var19;
               int var25 = var2[var24] >>> 24;
               if (var25 > 0) {
                  var2[var24] = var25 << 24 | 16317180;
               }
            }
         }
      }

      return var2;
   }

   private static void drawNoteDisc(int[] var0, int var1, float var2, float var3, float var4, int var5) {
      int var6 = Math.max(0, (int)Math.floor(var2 - var4 - 1.0F));
      int var7 = Math.min(var1 - 1, (int)Math.ceil(var2 + var4 + 1.0F));
      int var8 = Math.max(0, (int)Math.floor(var3 - var4 - 1.0F));
      int var9 = Math.min(var1 - 1, (int)Math.ceil(var3 + var4 + 1.0F));

      for (int var10 = var8; var10 <= var9; var10++) {
         float var11 = var10 + 0.5F - var3;

         for (int var12 = var6; var12 <= var7; var12++) {
            float var13 = var12 + 0.5F - var2;
            float var14 = (float)Math.hypot(var13 * 0.85F, var11);
            float var15 = Math.max(0.0F, Math.min(1.0F, var4 - var14 + 0.6F));
            if (var15 > 0.05F) {
               int var16 = var10 * var1 + var12;
               int var17 = var0[var16] >>> 24;
               if (var17 > 0) {
                  int var18 = lerpRgb(var0[var16] & 16777215, var5 & 16777215, var15);
                  var0[var16] = var17 << 24 | var18;
               }
            }
         }
      }
   }

   private static void fillRectAlpha(int[] var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var7 = Math.max(0, var3); var7 < Math.min(var1, var3 + var5); var7++) {
         for (int var8 = Math.max(0, var2); var8 < Math.min(var1, var2 + var4); var8++) {
            int var9 = var7 * var1 + var8;
            int var10 = var0[var9] >>> 24;
            if (var10 > 0) {
               var0[var9] = var10 << 24 | var6 & 16777215;
            }
         }
      }
   }

   private static int[] buildRoundedGlassCardPixels(int var0, int var1, float var2) {
      int[] var3 = new int[var0 * var1];
      float var4 = var0 * 0.5F;
      float var5 = var1 * 0.5F;
      float var6 = var4 - var2 - 0.5F;
      float var7 = var5 - var2 - 0.5F;

      for (int var8 = 0; var8 < var1; var8++) {
         float var9 = Math.max(0.0F, Math.abs(var8 + 0.5F - var5) - var7);
         float var10 = (float)var8 / (var1 - 1);
         int var11 = lerpRgb(1450549, 659483, var10);
         int var12 = var8 * var0;

         for (int var13 = 0; var13 < var0; var13++) {
            float var14 = Math.max(0.0F, Math.abs(var13 + 0.5F - var4) - var6);
            float var15 = (float)Math.hypot(var14, var9);
            float var16 = Math.max(0.0F, Math.min(1.0F, var2 - var15 + 0.6F));
            int var17 = Math.round(var16 * 255.0F);
            var3[var12 + var13] = var17 << 24 | var11 & 16777215;
         }
      }

      return var3;
   }

   private static int[] buildRoundedTintedCardPixels(int var0, int var1, float var2) {
      int[] var3 = new int[var0 * var1];
      float var4 = var0 * 0.5F;
      float var5 = var1 * 0.5F;
      float var6 = var4 - var2 - 0.5F;
      float var7 = var5 - var2 - 0.5F;

      for (int var8 = 0; var8 < var1; var8++) {
         float var9 = Math.max(0.0F, Math.abs(var8 + 0.5F - var5) - var7);
         float var10 = (float)var8 / (var1 - 1);
         int var11 = lerpRgb(16777215, 14476270, var10);
         int var12 = var8 * var0;

         for (int var13 = 0; var13 < var0; var13++) {
            float var14 = Math.max(0.0F, Math.abs(var13 + 0.5F - var4) - var6);
            float var15 = (float)Math.hypot(var14, var9);
            float var16 = Math.max(0.0F, Math.min(1.0F, var2 - var15 + 0.6F));
            int var17 = Math.round(var16 * 255.0F);
            var3[var12 + var13] = var17 << 24 | var11 & 16777215;
         }
      }

      return var3;
   }

   private static int[] buildRoundedRimPixels(int var0, int var1, float var2, float var3) {
      int[] var4 = new int[var0 * var1];
      float var5 = var0 * 0.5F;
      float var6 = var1 * 0.5F;
      float var7 = var5 - var2 - 0.5F;
      float var8 = var6 - var2 - 0.5F;
      float var9 = Math.max(0.5F, var2 - var3);

      for (int var10 = 0; var10 < var1; var10++) {
         float var11 = Math.max(0.0F, Math.abs(var10 + 0.5F - var6) - var8);
         int var12 = var10 * var0;

         for (int var13 = 0; var13 < var0; var13++) {
            float var14 = Math.max(0.0F, Math.abs(var13 + 0.5F - var5) - var7);
            float var15 = (float)Math.hypot(var14, var11);
            float var16 = Math.max(0.0F, Math.min(1.0F, var2 - var15 + 0.6F));
            float var17 = Math.max(0.0F, Math.min(1.0F, var15 - var9 + 0.6F));
            float var18 = var16 * var17;
            int var19 = Math.round(var18 * 255.0F);
            var4[var12 + var13] = var19 << 24 | 16777215;
         }
      }

      return var4;
   }

   private static BufferedImage decodeBufferedImage(byte[] var0) {
      try {
         return ImageIO.read(new ByteArrayInputStream(var0));
      } catch (Throwable var2) {
         return null;
      }
   }

   private static byte[] downloadBytes(String var0, int var1) {
      try {
         HttpRequest var2 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(4500L))
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Mobile Safari/537.36")
            .header("Accept", "image/jpeg,image/png,image/*;q=0.9,*/*;q=0.1")
            .GET()
            .build();
         HttpResponse var3 = HTTP_CLIENT.send(var2, BodyHandlers.ofInputStream());
         int var4 = var3.statusCode();
         if (var4 >= 200 && var4 < 300) {
            try (InputStream var30 = (InputStream)var3.body()) {
               return readCapped(var30, var1);
            }
         }

         try {
            InputStream var5 = (InputStream)var3.body();
            if (var5 != null) {
               var5.close();
            }
         } catch (Throwable var19) {
         }
      } catch (Throwable var24) {
      }

      HttpURLConnection var25 = null;

      try {
         String var26 = var0;
         int var27 = 0;

         for (int var28 = 0; var28 < 3; var28++) {
            var25 = (HttpURLConnection)new URL(var26).openConnection();
            var25.setInstanceFollowRedirects(false);
            var25.setConnectTimeout(4500);
            var25.setReadTimeout(4500);
            var25.setRequestProperty(
               "User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Mobile Safari/537.36"
            );
            var25.setRequestProperty("Accept", "image/jpeg,image/png,image/*;q=0.9,*/*;q=0.1");
            var27 = var25.getResponseCode();
            if (var27 < 300 || var27 >= 400) {
               break;
            }

            String var6 = var25.getHeaderField("Location");
            var25.disconnect();
            var25 = null;
            if (var6 == null || var6.isBlank()) {
               return null;
            }

            var26 = new URL(new URL(var26), var6).toString();
         }

         if (var25 == null || var27 < 200 || var27 >= 300) {
            return null;
         }

         try (InputStream var29 = var25.getInputStream()) {
            return readCapped(var29, var1);
         }
      } catch (Throwable var21) {
         return null;
      } finally {
         if (var25 != null) {
            var25.disconnect();
         }
      }
   }

   private static byte[] readCapped(InputStream var0, int var1) throws Exception {
      if (var0 == null) {
         return null;
      }

      ByteArrayOutputStream var2 = new ByteArrayOutputStream(4096);
      byte[] var3 = new byte[4096];
      int var4 = 0;

      int var5;
      while ((var5 = var0.read(var3)) >= 0) {
         if (var5 != 0) {
            if (var4 + var5 > var1) {
               return null;
            }

            var2.write(var3, 0, var5);
            var4 += var5;
         }
      }

      return var2.toByteArray();
   }

   private static List<String> buildCandidateUrls(String var0, boolean var1) {
      LinkedHashSet var2 = new LinkedHashSet(6);
      String var3 = var0.toLowerCase(Locale.ROOT);
      if (!var3.contains("googleusercontent.com") && !var3.contains("ggpht.com")) {
         if (var3.contains("ytimg.com") || var3.contains("img.youtube.com")) {
            Matcher var11 = YT_VI_WEBP_PAT.matcher(var0);
            if (var11.matches()) {
               String var14 = var11.group(1);
               String var16 = var11.group(2);
               String var17 = var11.group(3);
               String var18 = var14.replace("vi_webp", "vi") + "/vi/" + var16 + "/";
               if ("maxresdefault".equalsIgnoreCase(var17)) {
                  var2.add(var18 + "maxresdefault.jpg");
                  var2.add(var18 + "sddefault.jpg");
                  var2.add(var18 + "hqdefault.jpg");
                  var2.add(var18 + "mqdefault.jpg");
               } else {
                  var2.add(var18 + var17 + ".jpg");
                  var2.add(var18 + "hqdefault.jpg");
                  var2.add(var18 + "mqdefault.jpg");
               }

               var2.add(var0);
               return new ArrayList<>(var2);
            }

            Matcher var13 = YT_VI_JPG_PAT.matcher(var0);
            if (var13.matches()) {
               String var15 = var13.group(1);
               String var7 = var13.group(2);
               String var8 = var13.group(3);
               String var9 = var15 + "/vi/" + var7 + "/";
               if (!var3.endsWith(".webp") && !var3.contains(".webp?")) {
                  var2.add(var0);
               }

               if ("maxresdefault".equalsIgnoreCase(var8)) {
                  var2.add(var9 + "maxresdefault.jpg");
                  var2.add(var9 + "sddefault.jpg");
                  var2.add(var9 + "hqdefault.jpg");
                  var2.add(var9 + "mqdefault.jpg");
               } else if ("sddefault".equalsIgnoreCase(var8) || "hq720".equalsIgnoreCase(var8)) {
                  var2.add(var9 + var8 + ".jpg");
                  var2.add(var9 + "hqdefault.jpg");
                  var2.add(var9 + "mqdefault.jpg");
               } else if ("hqdefault".equalsIgnoreCase(var8)) {
                  var2.add(var9 + "hqdefault.jpg");
                  var2.add(var9 + "mqdefault.jpg");
               } else {
                  var2.add(var9 + var8 + ".jpg");
                  var2.add(var9 + "hqdefault.jpg");
                  var2.add(var9 + "mqdefault.jpg");
               }

               var2.add(var0);
               return new ArrayList<>(var2);
            }
         }

         if (var3.contains("format=webp") || var3.contains("fm=webp") || var3.contains("f=webp")) {
            String var12 = var0.replace("format=webp", "format=jpeg").replace("fm=webp", "fm=jpg").replace("f=webp", "f=jpg");
            var2.add(var12);
         }

         var2.add(var0);
         return new ArrayList<>(var2);
      } else {
         String var4 = GOOGLE_SIZE_PAT.matcher(var0).replaceFirst(var1 ? "=w120-h120-l90-rj" : "=w240-h240-l90-rj");
         var4 = GOOGLE_S_WEBP_PAT.matcher(var4).replaceFirst("$1-rj");
         if (var4.endsWith("-rw") || var4.endsWith("=rw")) {
            var4 = var4.substring(0, var4.length() - 3) + (var4.endsWith("=rw") ? "=rj" : "-rj");
         } else if (var4.contains("-rw-")) {
            var4 = var4.replace("-rw-", "-rj-");
         }

         var2.add(var4);
         int var5 = var0.lastIndexOf(61);
         if (var5 > var0.lastIndexOf(47)) {
            String var6 = var0.substring(0, var5);
            var2.add(var6 + (var1 ? "=s120-rj" : "=s240-rj"));
         }

         var2.add(var0);
         return new ArrayList<>(var2);
      }
   }

   private static boolean isRetryCoolingDown(String var0) {
      ZymuImageTextureCache.FailureState var1 = FAILED_STATES.get(var0);
      if (var1 == null) {
         return false;
      }

      long var2 = System.currentTimeMillis();
      if (var2 < var1.nextRetryAtMs) {
         return true;
      }

      if (var1.attempts > 2) {
         FAILED_STATES.remove(var0, var1);
      }

      return false;
   }

   private static void recordFailure(String var0) {
      long var1 = System.currentTimeMillis();
      FAILED_STATES.compute(var0, (var2, var3) -> {
         int var4 = var3 != null && var3.attempts <= 2 ? var3.attempts + 1 : 1;
         long var5;
         if (var4 == 1) {
            var5 = 1200L;
         } else if (var4 == 2) {
            var5 = 2500L;
         } else {
            var5 = 30000L;
         }

         return new ZymuImageTextureCache.FailureState(var4, var1 + var5);
      });
   }

   private static void captureRenderThread() {
      if (renderThreadHint == null) {
         renderThreadHint = Thread.currentThread();
      }
   }

   private static boolean isLikelyRenderThread() {
      Thread var0 = renderThreadHint;
      return var0 == null || Thread.currentThread() == var0;
   }

   private static float clamp01(float var0) {
      return !Float.isNaN(var0) && !(var0 <= 0.0F) ? Math.min(1.0F, var0) : 0.0F;
   }

   private static String normalizeUrl(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         if (var1.startsWith("//")) {
            var1 = "https:" + var1;
         }

         return !var1.startsWith("http://") && !var1.startsWith("https://") ? "" : var1;
      } else {
         return "";
      }
   }

   private static char resolveInitial(String var0) {
      if (var0 != null) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            char var2 = Character.toUpperCase(var0.charAt(var1));
            if (var2 >= 'A' && var2 <= 'Z' || var2 >= '0' && var2 <= '9') {
               return var2;
            }
         }
      }

      return 'Z';
   }

   private static int resolvePaletteColor(String var0, int var1) {
      int var2 = var1 & 16777215;
      if (var2 != 0 && var2 != 16777215) {
         return var2;
      }

      int var3 = var0 != null ? Math.abs(var0.toLowerCase(Locale.ROOT).hashCode()) : 0;
      int[] var4 = new int[]{3718648, 3462041, 16007006, 11032055, 16096779, 440020, 15485081, 6514417};
      return var4[var3 % var4.length];
   }

   private static int lerpRgb(int var0, int var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, var2));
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

   private static int lightenRgb(int var0, float var1) {
      return lerpRgb(var0, 16777215, var1);
   }

   private static int darkenRgb(int var0, float var1) {
      return lerpRgb(var0, 725536, var1);
   }

   private static int[] glyphForChar(char var0) {
      if (var0 >= 'A' && var0 <= 'Z') {
         return GLYPH_MASKS[var0 - 'A'];
      } else {
         return var0 >= '0' && var0 <= '9' ? GLYPH_MASKS[26 + (var0 - '0')] : GLYPH_MASKS[25];
      }
   }

   private static int[][] initGlyphMasks() {
      return new int[][]{
         {14, 17, 17, 31, 17, 17, 17},
         {30, 17, 17, 30, 17, 17, 30},
         {14, 17, 16, 16, 16, 17, 14},
         {30, 17, 17, 17, 17, 17, 30},
         {31, 16, 16, 30, 16, 16, 31},
         {31, 16, 16, 30, 16, 16, 16},
         {14, 17, 16, 23, 17, 17, 14},
         {17, 17, 17, 31, 17, 17, 17},
         {14, 4, 4, 4, 4, 4, 14},
         {7, 2, 2, 2, 18, 18, 12},
         {17, 18, 20, 24, 20, 18, 17},
         {16, 16, 16, 16, 16, 16, 31},
         {17, 27, 21, 21, 17, 17, 17},
         {17, 25, 21, 19, 17, 17, 17},
         {14, 17, 17, 17, 17, 17, 14},
         {30, 17, 17, 30, 16, 16, 16},
         {14, 17, 17, 17, 21, 18, 13},
         {30, 17, 17, 30, 20, 18, 17},
         {15, 16, 16, 14, 1, 1, 30},
         {31, 4, 4, 4, 4, 4, 4},
         {17, 17, 17, 17, 17, 17, 14},
         {17, 17, 17, 17, 17, 10, 4},
         {17, 17, 17, 21, 21, 27, 17},
         {17, 17, 10, 4, 10, 17, 17},
         {17, 17, 10, 4, 4, 4, 4},
         {31, 1, 2, 4, 8, 16, 31},
         {14, 17, 19, 21, 25, 17, 14},
         {4, 12, 4, 4, 4, 4, 14},
         {14, 17, 1, 6, 8, 16, 31},
         {30, 1, 1, 14, 1, 1, 30},
         {2, 6, 10, 18, 31, 2, 2},
         {31, 16, 16, 30, 1, 1, 30},
         {14, 16, 16, 30, 17, 17, 14},
         {31, 1, 2, 4, 8, 8, 8},
         {14, 17, 17, 14, 17, 17, 14},
         {14, 17, 17, 15, 1, 1, 14}
      };
   }

   private static final class CachedEntry {
      final class_2960 id;
      final class_1043 texture;

      CachedEntry(class_2960 var1, class_1043 var2) {
         this.id = var1;
         this.texture = var2;
      }
   }

   private static final class FailureState {
      final int attempts;
      final long nextRetryAtMs;

      FailureState(int var1, long var2) {
         this.attempts = var1;
         this.nextRetryAtMs = var2;
      }
   }
}
