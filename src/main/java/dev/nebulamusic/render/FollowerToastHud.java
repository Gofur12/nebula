package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.streambridge.StreamSoundLibrary;
import dev.nebulamusicmusic.streambridge.pipeline.StreamFollowEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayDeque;
import net.minecraft.class_332;

public final class FollowerToastHud {
   private static final int MAX_PENDING_FOLLOWS = 64;
   private static final int MAX_PENDING_LIKES = 48;
   private static final long FOLLOW_TTL_MS = 3500L;
   private static final long LIKE_TTL_MS = 4500L;
   private static final long LIKE_MAX_TOTAL_MS = 7500L;
   private static final long LIKE_YIELD_WHEN_FOLLOW_MS = 750L;
   private static final long LIKE_COMBO_WINDOW_MS = 4500L;
   private static final long DROP_IN_MS = 340L;
   private static final long FADE_OUT_MS = 550L;
   private static final long COMBO_PULSE_MS = 420L;
   private static final int LIKE_ROSE_ACCENT = -45703;
   private static final Object LOCK = new Object();
   private static final ArrayDeque<FollowerToastHud.ToastEntry> FOLLOW_QUEUE = new ArrayDeque<>(64);
   private static final ArrayDeque<FollowerToastHud.ToastEntry> LIKE_QUEUE = new ArrayDeque<>(48);
   private static StreamFollowEvent activeEvent;
   private static String activeViewerKey = "";
   private static int activeComboCount = 1;
   private static long activeFirstStartedMs;
   private static long activeStartedMs;
   private static long activeLastComboMs;
   private static long activeComboPulseMs;
   private static String cachedText = "";
   private static String cachedPrefix = "";
   private static String cachedSuffix = "";
   private static String cachedMeasureKey = "";
   private static float cachedMeasureFs = -1.0F;
   private static float cachedPrefixW = 0.0F;
   private static float cachedSuffixW = 0.0F;
   private static float cachedTotalW = 0.0F;

   private FollowerToastHud() {
   }

   public static void enqueue(StreamFollowEvent var0) {
      if (var0 != null) {
         NebulaConfig var1 = ConfigManager.get();
         if (var0.isLike()) {
            if (var1 != null && !var1.streamLikeNoticeEnabled) {
               return;
            }
         } else if (var1 != null && !var1.streamFollowerToastEnabled) {
            return;
         }

         long var2 = System.currentTimeMillis();
         int var4 = Math.max(1, var0.count);
         String var5 = var0.viewerKey();
         synchronized (LOCK) {
            if (!var0.isLike()) {
               if (FOLLOW_QUEUE.size() >= 64) {
                  FOLLOW_QUEUE.pollFirst();
               }

               FOLLOW_QUEUE.addLast(new FollowerToastHud.ToastEntry(var0, var5, var4, var2));
            } else {
               boolean var7 = !FOLLOW_QUEUE.isEmpty();
               if (!var7
                  && activeEvent != null
                  && activeEvent.isLike()
                  && var5.equals(activeViewerKey)
                  && var2 - activeLastComboMs <= 4500L
                  && var2 - activeStartedMs < 4500L
                  && var2 - activeFirstStartedMs < 7500L) {
                  activeComboCount += var4;
                  activeLastComboMs = var2;
                  activeComboPulseMs = var2;
                  if (var0.avatarUrl != null && !var0.avatarUrl.isEmpty() && (activeEvent.avatarUrl == null || activeEvent.avatarUrl.isEmpty())) {
                     activeEvent = activeEvent.withAvatarUrl(var0.avatarUrl);
                  }

                  long var12 = activeFirstStartedMs + 3000L;
                  activeStartedMs = Math.min(var12, Math.max(activeStartedMs, var2 - 340L));
                  rebuildCachedParts(activeEvent, activeComboCount);
               } else {
                  for (FollowerToastHud.ToastEntry var9 : LIKE_QUEUE) {
                     if (var9.viewerKey.equals(var5) && var2 - var9.lastUpdatedMs <= 4500L) {
                        var9.count += var4;
                        var9.lastUpdatedMs = var2;
                        if (var0.avatarUrl != null && !var0.avatarUrl.isEmpty() && (var9.event.avatarUrl == null || var9.event.avatarUrl.isEmpty())) {
                           var9.event = var9.event.withAvatarUrl(var0.avatarUrl);
                        }

                        return;
                     }
                  }

                  if (LIKE_QUEUE.size() >= 48) {
                     LIKE_QUEUE.pollFirst();
                  }

                  LIKE_QUEUE.addLast(new FollowerToastHud.ToastEntry(var0, var5, var4, var2));
               }
            }
         }
      }
   }

   public static boolean hasActiveOrQueued() {
      long var0 = System.currentTimeMillis();
      synchronized (LOCK) {
         return activeEvent != null && var0 - activeStartedMs < effectiveTtlFor(activeEvent, !FOLLOW_QUEUE.isEmpty())
            ? true
            : !FOLLOW_QUEUE.isEmpty() || !LIKE_QUEUE.isEmpty();
      }
   }

   public static void render(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      boolean var10 = var1 != null && var1.streamFollowerToastEnabled;
      boolean var11 = var1 != null && var1.streamLikeNoticeEnabled;
      if (var1 != null && (var10 || var11 || var9)) {
         boolean var23 = false;
         StreamFollowEvent var12;
         long var14;
         long var16;
         long var18;
         String var20;
         String var21;
         String var22;
         synchronized (LOCK) {
            if (activeEvent != null) {
               boolean var25 = activeEvent.isLike() ? var11 : var10;
               long var26 = effectiveTtlFor(activeEvent, var10 && !FOLLOW_QUEUE.isEmpty());
               if (!var25 || var6 - activeStartedMs >= var26) {
                  activeEvent = null;
                  activeViewerKey = "";
                  activeComboCount = 0;
                  activeFirstStartedMs = 0L;
                  activeComboPulseMs = 0L;
               }
            }

            while (activeEvent == null && !FOLLOW_QUEUE.isEmpty()) {
               FollowerToastHud.ToastEntry var66 = FOLLOW_QUEUE.pollFirst();
               if (var66 != null && var66.event != null && var10) {
                  activeEvent = var66.event;
                  activeViewerKey = var66.viewerKey;
                  activeComboCount = Math.max(1, var66.count);
                  activeFirstStartedMs = var6;
                  activeStartedMs = var6;
                  activeLastComboMs = Math.max(var6, var66.lastUpdatedMs);
                  activeComboPulseMs = 0L;
                  rebuildCachedParts(activeEvent, activeComboCount);
                  var23 = true;
               }
            }

            while (activeEvent == null && !LIKE_QUEUE.isEmpty()) {
               FollowerToastHud.ToastEntry var67 = LIKE_QUEUE.pollFirst();
               if (var67 != null && var67.event != null && var11) {
                  activeEvent = var67.event;
                  activeViewerKey = var67.viewerKey;
                  activeComboCount = Math.max(1, var67.count);
                  activeFirstStartedMs = var6;
                  activeStartedMs = var6;
                  activeLastComboMs = Math.max(var6, var67.lastUpdatedMs);
                  activeComboPulseMs = 0L;
                  rebuildCachedParts(activeEvent, activeComboCount);
                  var23 = true;
               }
            }

            var12 = activeEvent;
            int var13 = activeComboCount;
            var14 = activeStartedMs;
            var16 = activeComboPulseMs;
            var18 = effectiveTtlFor(activeEvent, var10 && !FOLLOW_QUEUE.isEmpty());
            var20 = cachedText;
            var21 = cachedPrefix;
            var22 = cachedSuffix;
         }

         if (var23) {
            if (ThemeRenderer.isFoxGlass()) {
               TopBar.triggerFoxEventGlow();
            }

            StreamSoundLibrary.playChatNotifSound();
         }

         boolean var65 = var12 == null && var9;
         if (var12 == null && !var65) {
            StreamHudRenderer.clearBox(3);
         } else {
            boolean var68 = var65 ? !var10 && var11 : var12.isLike();
            float var69 = Math.max(0.5F, Math.min(2.0F, var1.streamFollowerScale));
            float var27 = 7.0F * var69;
            String var28;
            String var29;
            String var30;
            if (var65) {
               if (var68) {
                  var28 = "@alya_mc menyukai live ";
                  var29 = "♥ x25";
                  var30 = var28 + var29;
               } else {
                  var28 = "[+] @alya_mc mulai mengikuti!";
                  var29 = "";
                  var30 = var28;
               }
            } else {
               var28 = var21;
               var29 = var22;
               var30 = var20;
            }

            String var31 = var65 ? "TT" : (var12.platform != null ? var12.platform.shortTag : "TT");
            int var32 = var65 ? StreamPlatform.TIKTOK.accentColor : (var12.platform != null ? var12.platform.accentColor : ThemeRenderer.getAccent());
            String var33 = var3 + "|" + var30;
            if (!var33.equals(cachedMeasureKey) || Math.abs(var27 - cachedMeasureFs) > 1.0E-4F) {
               cachedMeasureKey = var33;
               cachedMeasureFs = var27;
               cachedPrefixW = Gfx.textWidth(var28, Ui.FB, var27);
               cachedSuffixW = var29.isEmpty() ? 0.0F : Gfx.textWidth(var29, Ui.FB, var27);
               cachedTotalW = cachedPrefixW + cachedSuffixW;
            }

            float var34 = 13.5F * var69;
            float var35 = Gfx.textWidth(var31, Ui.FB, 5.4F * var69) + 7.0F * var69;
            float var36 = Math.min(var4 * 0.72F, 268.0F * var69);
            float var37 = Math.max(134.0F * var69, Math.min(var36, var34 + var35 + cachedTotalW + 25.0F * var69));
            float var38 = 20.5F * var69;
            float var39 = StreamHudRenderer.place(var1.streamFollowerX, (var4 - var37) * 0.5F, var37, var4);
            float var40 = StreamHudRenderer.place(var1.streamFollowerY, 44.0F, var38, var5);
            StreamHudRenderer.BOX[3][0] = var39;
            StreamHudRenderer.BOX[3][1] = var40;
            StreamHudRenderer.BOX[3][2] = var37;
            StreamHudRenderer.BOX[3][3] = var38;
            float var41 = 1.0F;
            float var42 = 0.0F;
            float var43 = 0.35F;
            if (!var65) {
               long var44 = var18 > 0L ? var18 : ttlFor(var12);
               long var46 = Math.max(0L, var6 - var14);
               if (var46 < 340L) {
                  float var73 = (float)var46 / 340.0F;
                  float var49 = Anim.easeOutBack(var73);
                  var41 = Anim.easeOutCubic(var73);
                  var42 = (1.0F - var49) * -14.0F * var69;
                  var43 = 0.85F;
               } else if (var46 < 1100L && var44 > 900L) {
                  float var72 = (float)(var46 - 340L) / 760.0F;
                  var43 = 0.85F - 0.5F * var72;
               } else if (var46 > var44 - 550L) {
                  long var48 = Math.min(550L, Math.max(200L, var44 - 340L));
                  float var50 = Math.max(0.0F, 1.0F - (float)(var46 - (var44 - var48)) / (float)var48);
                  var41 = Anim.easeOutCubic(var50);
                  var42 = (1.0F - var41) * -5.0F * var69;
                  var43 = 0.25F * var41;
               }

               if (var68 && var16 > 0L) {
                  long var74 = var6 - var16;
                  if (var74 >= 0L && var74 < 420L) {
                     float var77 = 1.0F - (float)var74 / 420.0F;
                     var43 = Math.min(1.0F, var43 + 0.52F * var77);
                  }
               }
            }

            float var70 = var8 * var41;
            if (!(var70 < 0.02F)) {
               int var45 = var68 ? Col.lerp(-45703, ThemeRenderer.getAccent(), 0.25F) : var32;
               int var71 = DimensionUiFrames.isThemed(var1.streamFrame())
                  ? DimensionUiFrames.accentColor(var1.streamFrame())
                  : Col.lerp(ThemeRenderer.getAccent(), var45, var68 ? 0.65F : 0.45F);
               float var47 = var40 + var42;
               float var75 = ThemeRenderer.radius(var38 * 0.5F, 3.0F);
               if (!Gfx.isUltraPerf()) {
                  Gfx.glow(var0, var39, var47, var37, var38, var75, 4.5F * var69, Col.alpha(var71, var70 * var43 * 0.55F));
               }

               StreamHudRenderer.drawThemedBox(var0, var1, var2, var39, var47, var37, var38, var75, var70, var71);
               float var76 = var38 - 6.0F * var69;
               Gfx.round(
                  var0, var39 + 2.5F * var69, var47 + 3.0F * var69, 2.0F * var69, var76, ThemeRenderer.radius(1.0F * var69, 0.5F), Col.alpha(var71, var70)
               );
               float var78 = var39 + 7.0F * var69;
               float var51 = var47 + (var38 - var34) * 0.5F;
               String var52 = var65 ? "" : (var12.avatarUrl != null ? var12.avatarUrl : "");
               String var53 = var65 ? "alya_mc" : var12.preferredName();
               ZymuImageTextureCache.drawAvatar2D(var0, var52, var53, var71, var78, var51, var34, var70);
               Gfx.roundOutline(var0, var78, var51, var34, var34, var34 * 0.5F, 0.6F, Col.alpha(var71, var70 * 0.82F));
               float var54 = 10.0F * var69;
               float var55 = var78 + var34 + 4.0F * var69;
               float var56 = var47 + (var38 - var54) * 0.5F;
               float var57 = ThemeRenderer.radius(var54 * 0.5F, 1.5F);
               if (Gfx.isUltraPerf()) {
                  Gfx.round(var0, var55, var56, var35, var54, var57, Col.alpha(var32, var70 * 0.26F));
                  Gfx.roundOutline(var0, var55, var56, var35, var54, var57, 0.55F, Col.alpha(var32, var70 * 0.8F));
               } else {
                  Gfx.roundGradient(
                     var0, var55, var56, var35, var54, var57, Col.alpha(Col.lerp(var32, -1, 0.2F), var70 * 0.34F), Col.alpha(var32, var70 * 0.16F)
                  );
                  Gfx.roundOutlineSpecular(
                     var0,
                     var55,
                     var56,
                     var35,
                     var54,
                     var57,
                     0.6F,
                     Col.alpha(Col.lerp(var32, -1, 0.28F), var70 * 0.88F),
                     Col.alpha(var32, var70 * 0.78F),
                     Col.alpha(var32, var70 * 0.6F),
                     Col.alpha(var32, var70 * 0.5F)
                  );
               }

               Gfx.textCentered(var0, var31, Ui.FB, var55 + var35 * 0.5F, var56 + (var54 - 5.4F * var69) * 0.5F - 0.1F, 5.4F * var69, Col.alpha(var32, var70));
               float var58 = var55 + var35 + 4.5F * var69;
               float var59 = var47 + (var38 - var27) * 0.5F - 0.2F;
               float var60 = Math.max(24.0F, var39 + var37 - 7.0F * var69 - var58);
               if (var29.isEmpty()) {
                  String var61 = Gfx.ellipsize(var30, Ui.FB, var27, var60);
                  Gfx.text(var0, var61, Ui.FB, var58, var59, var27, Col.alpha(ThemeRenderer.getTextPrimary(), var70));
               } else {
                  float var79 = Math.max(18.0F, var60 - cachedSuffixW);
                  String var62 = Gfx.ellipsize(var28, Ui.FB, var27, var79);
                  float var63 = Gfx.textWidth(var62, Ui.FB, var27);
                  Gfx.text(var0, var62, Ui.FB, var58, var59, var27, Col.alpha(ThemeRenderer.getTextPrimary(), var70));
                  Gfx.text(var0, var29, Ui.FB, var58 + var63, var59, var27, Col.alpha(-45703, var70));
               }
            }
         }
      } else {
         StreamHudRenderer.clearBox(3);
      }
   }

   private static long effectiveTtlFor(StreamFollowEvent var0, boolean var1) {
      if (var0 == null) {
         return 3500L;
      } else if (var0.isLike()) {
         return var1 ? 750L : 4500L;
      } else {
         return 3500L;
      }
   }

   private static long ttlFor(StreamFollowEvent var0) {
      return var0 != null && var0.isLike() ? 4500L : 3500L;
   }

   private static void rebuildCachedParts(StreamFollowEvent var0, int var1) {
      String var2 = var0.preferredName();
      String var3 = var2.startsWith("@") ? var2.substring(1) : var2;
      if (var0.isLike()) {
         cachedPrefix = var3 + " menyukai live ";
         cachedSuffix = "♥ x" + Math.max(1, var1);
         cachedText = cachedPrefix + cachedSuffix;
      } else {
         cachedPrefix = "[+] " + var3 + " mulai mengikuti!";
         cachedSuffix = "";
         cachedText = cachedPrefix;
      }

      cachedMeasureFs = -1.0F;
   }

   public static void clear() {
      synchronized (LOCK) {
         FOLLOW_QUEUE.clear();
         LIKE_QUEUE.clear();
         activeEvent = null;
         activeViewerKey = "";
         activeComboCount = 0;
         activeFirstStartedMs = 0L;
         activeStartedMs = 0L;
         activeLastComboMs = 0L;
         activeComboPulseMs = 0L;
         cachedText = "";
         cachedPrefix = "";
         cachedSuffix = "";
         cachedMeasureFs = -1.0F;
      }

      StreamHudRenderer.clearBox(3);
   }

   private static final class ToastEntry {
      StreamFollowEvent event;
      final String viewerKey;
      int count;
      long lastUpdatedMs;

      ToastEntry(StreamFollowEvent var1, String var2, int var3, long var4) {
         this.event = var1;
         this.viewerKey = var2;
         this.count = Math.max(1, var3);
         this.lastUpdatedMs = var4;
      }
   }
}
