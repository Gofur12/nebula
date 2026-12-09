package Dev.lyricszymu.render;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import Dev.lyricszymu.gui.DynamicNotchStreamScreen;
import Dev.lyricszymu.gui.Icons;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.gui.theme.FoxCollabArt;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.media.NativeMusicHub;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.streambridge.pipeline.StreamLiveMetrics;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.time.LocalTime;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class TopBar {
   private static final class_2960 SPOTIFY = LyricsZymu.id("textures/gui/logos/spotify.png");
   private static final class_2960 YOUTUBE = LyricsZymu.id("textures/gui/logos/youtube.png");
   private static final class_2960 YTMUSIC = LyricsZymu.id("textures/gui/logos/ytmusic.png");
   private static final int OBSIDIAN_BG_TOP = -267645419;
   private static final int OBSIDIAN_BG_BOT = -367913438;
   private static final int OBSIDIAN_GOLD_RIM = -858215352;
   private static final int OBSIDIAN_GOLD_RIM_DIM = -1717009872;
   private static final int MUTED_RED = -41364;
   private static final int MUTED_RED_BG = 956255068;
   private static final int MAX_KARAOKE_WORDS = 64;
   private static final Object[] NO_ARGS = new Object[0];
   private static final float[] PING_COS = new float[9];
   private static final float[] PING_SIN = new float[9];
   private static volatile long foxEventGlowUntilMs = 0L;
   private static volatile String streamNoticeText = "";
   private static volatile boolean streamNoticeError = false;
   private static volatile long streamNoticeUntilMs = 0L;
   private static volatile boolean streamNoticeDisplayedInNotch = false;
   private static final float[] KARAOKE_X = new float[64];
   private static final float[] KARAOKE_W = new float[64];
   private static final float[] RING_X = new float[14];
   private static final float[] RING_Y = new float[14];
   private static final float[] PING_X = new float[9];
   private static final float[] PING_Y = new float[9];
   private static final float[] BTN_X = new float[4];
   private static final float[] BTN_Y = new float[4];
   private static final float[] BTN_W = new float[4];
   private static final float[] BTN_H = new float[4];
   private static final float[] BTN_HOVER = new float[4];
   private static float progX;
   private static float progY;
   private static float progW;
   private static float progH;
   private static float progHover;
   private static boolean progActive;
   private static TopBar.Phase phase;
   private static long phaseStart;
   private static float vis;
   private static float width;
   private static float expandT;
   private static boolean chatHovered;
   private static boolean touchExpanded;
   private static boolean wasCursorInside;
   private static volatile boolean chatHookVerified;
   private static float hlX;
   private static float hlW;
   private static float scroll;
   private static float swap;
   private static String contentKey;
   private static long lastDeltaNextLine;
   private static float spin;
   private static final float[] bars;
   private static int cachedMinute;
   private static String cachedClockStr;
   private static String cachedClockWidthStr;
   private static String cachedClockWidthFont;
   private static float cachedClockWidthFs = -1.0F;
   private static float cachedClockWidthVal;
   private static int cachedFps;
   private static String cachedFpsStr;
   private static int cachedPing;
   private static String cachedPingStr;
   private static String cachedPingWidthStr;
   private static String cachedPingWidthFont;
   private static float cachedPingWidthFs = -1.0F;
   private static float cachedPingWidthVal;
   private static String cachedRawTitle;
   private static float cachedTitleMaxW;
   private static String cachedClippedTitle;
   private static String cachedRawArtist;
   private static float cachedArtistMaxW;
   private static String cachedClippedArtist;
   private static String cachedRawReqName = "";
   private static String cachedReqTag = "";
   private static String cachedReqSuffix = "";
   private static String cachedArtistBase = "";
   private static String cachedArtistReqTag = "";
   private static String cachedArtistCombined = "";
   private static String cachedSepArtist = "";
   private static boolean cachedIdleStats;
   private static boolean cachedIdleFox;
   private static String cachedIdleClock = "";
   private static String cachedIdleText = "";
   private static String cachedHeadlineStr = "";
   private static String cachedHeadlineFont = "";
   private static float cachedHeadlineFs = -1.0F;
   private static float cachedHeadlineW;
   private static String cachedLikeStr = "";
   private static String cachedLikeFont = "";
   private static float cachedLikeFs = -1.0F;
   private static float cachedLikeW;
   private static String cachedViewStr = "";
   private static String cachedViewFont = "";
   private static float cachedViewFs = -1.0F;
   private static float cachedViewW;
   private static String cachedMarqueeTitle = "";
   private static String cachedMarqueeArtist = "";
   private static String cachedMarqueeFont = "";
   private static float cachedMarqueeFs = -1.0F;
   private static float cachedMarqueeFullW;
   private static Lyrics.Line cachedKaraokeLine;
   private static String cachedKaraokeFont = "";
   private static float cachedKaraokeFs = -1.0F;
   private static int cachedKaraokeCount;
   private static int cachedKaraokeRawSize = -1;
   private static float cachedKaraokeTotalW;
   private static boolean cachedKaraokeRtl;
   public static float lastX;
   public static float lastY;
   public static float lastW;
   public static float lastH;
   private static float streamMetricsVis;
   private static float leftWingW;
   private static float rightWingW;
   private static float streamBtnX;
   private static float streamBtnY;
   private static float streamBtnW;
   private static float streamBtnH;
   private static float streamBtnHover;

   public static void triggerFoxEventGlow() {
      foxEventGlowUntilMs = System.currentTimeMillis() + 3500L;
   }

   public static void pushStreamNotice(String var0, boolean var1) {
      if (var0 != null && !var0.isBlank()) {
         streamNoticeText = var0.trim();
         streamNoticeError = var1;
         streamNoticeUntilMs = System.currentTimeMillis() + 3800L;
      }
   }

   public static boolean isShowingStreamNotice() {
      LZConfig var0 = ConfigManager.get();
      return var0 != null && var0.enabled && (var0.showTopBar || var0.showTopbarIsland) && !Hud.hideForScreenshot
         ? streamNoticeDisplayedInNotch && !streamNoticeText.isEmpty() && System.currentTimeMillis() < streamNoticeUntilMs
         : false;
   }

   public static float foxEventPulse() {
      long var0 = foxEventGlowUntilMs - System.currentTimeMillis();
      if (var0 <= 0L) {
         return 0.0F;
      }

      float var2 = Math.min(1.0F, (float)var0 / 1200.0F);
      float var3 = 0.62F + 0.38F * (float)Math.sin(Anim.seconds() * 12.0);
      return Math.max(0.0F, Math.min(1.0F, var2 * var3));
   }

   private TopBar() {
   }

   static void onEvent(MediaManager.Event var0) {
      switch (var0.type()) {
         case SONG:
            setPhase(TopBar.Phase.TITLE);
            break;
         case PAUSE:
            setPhase(TopBar.Phase.PAUSED);
            break;
         case RESUME:
            setPhase(TopBar.Phase.RESUMED);
      }
   }

   private static void setPhase(TopBar.Phase var0) {
      phase = var0;
      phaseStart = System.nanoTime();
   }

   private static float phaseAge() {
      return (float)(System.nanoTime() - phaseStart) / 1.0E9F;
   }

   public static void drawConnectingRing(class_332 var0, float var1, float var2, float var3, int var4, float var5) {
      if (!(var5 < 0.02F) && !(var3 <= 0.5F)) {
         double var6 = Anim.seconds();
         int var8 = ThemeRenderer.isReGlass() ? ThemeRenderer.getAccent() : -10496;
         float var9 = 0.55F + 0.45F * (float)Math.sin(var6 * 5.2);
         float var10 = Math.max(1.1F, var3 * 0.17F);
         Gfx.circle(var0, var1, var2, var3 * (1.08F + 0.12F * var9), Col.alpha(Col.lerp(var4, var8, 0.55F), var5 * 0.18F * var9));
         byte var11 = 14;
         double var12 = var6 * 4.8;
         double var14 = Math.toRadians(135.0);

         for (int var16 = 0; var16 < var11; var16++) {
            double var17 = var12 + var14 * var16 / (var11 - 1);
            RING_X[var16] = var1 + (float)Math.cos(var17) * var3;
            RING_Y[var16] = var2 + (float)Math.sin(var17) * var3;
         }

         Gfx.bandPath(var0, RING_X, RING_Y, var11, var10, Col.alpha(var8, var5 * 0.95F));
         Gfx.circle(var0, RING_X[var11 - 1], RING_Y[var11 - 1], var10 * 0.72F, Col.alpha(-1, var5 * 0.95F));
         double var23 = -var6 * 3.2 + Math.PI;
         double var18 = Math.toRadians(95.0);

         for (int var20 = 0; var20 < var11; var20++) {
            double var21 = var23 + var18 * var20 / (var11 - 1);
            RING_X[var20] = var1 + (float)Math.cos(var21) * (var3 * 0.86F);
            RING_Y[var20] = var2 + (float)Math.sin(var21) * (var3 * 0.86F);
         }

         Gfx.bandPath(var0, RING_X, RING_Y, var11, var10 * 0.78F, Col.alpha(var4, var5 * 0.88F));
      }
   }

   public static void render(class_332 var0, boolean var1) {
      renderInternal(var0, var1, false, -1.0, -1.0);
   }

   public static boolean isChatHookActive() {
      return chatHookVerified;
   }

   public static void renderInChat(class_332 var0, int var1, int var2) {
      chatHookVerified = true;
      LZConfig var3 = ConfigManager.get();
      if (var3.enabled && (var3.showTopBar || var3.showTopbarIsland) && !Hud.hideForScreenshot) {
         renderInternal(var0, false, true, var1, var2);
      } else {
         chatHovered = false;
         touchExpanded = false;
         wasCursorInside = false;
         expandT = 0.0F;
      }
   }

   public static boolean handleChatClick(double var0, double var2) {
      LZConfig var4 = ConfigManager.get();
      if (var4.enabled && (var4.showTopBar || var4.showTopbarIsland) && !(vis < 0.05F) && !(lastW <= 1.0F) && !(lastH <= 1.0F)) {
         if (!Ui.inside(var0, var2, lastX - 3.0F, Math.max(0.0F, lastY - 2.0F), lastW + 6.0F, lastH + 5.0F)) {
            touchExpanded = false;
            return false;
         }

         if (!(streamMetricsVis > 0.05F)
            || (!(leftWingW > 8.0F) || !(var0 <= lastX + leftWingW + 3.0F)) && (!(rightWingW > 8.0F) || !(var0 >= lastX + lastW - rightWingW - 3.0F))) {
            if (expandT > 0.25F) {
               if (streamBtnW > 0.0F && Ui.inside(var0, var2, streamBtnX - 2.0F, streamBtnY - 2.0F, streamBtnW + 4.0F, streamBtnH + 4.0F)) {
                  touchExpanded = false;
                  class_310 var11 = class_310.method_1551();
                  if (var11 != null && var11.field_1687 != null) {
                     var11.method_1507(new DynamicNotchStreamScreen());
                     UiSounds.play(UiSounds.CLICK, 1.1F);
                  }

                  return true;
               }

               for (int var8 = 0; var8 < 4; var8++) {
                  if (BTN_W[var8] > 0.0F && Ui.inside(var0, var2, BTN_X[var8], BTN_Y[var8], BTN_W[var8], BTN_H[var8])) {
                     MediaManager var6 = MediaManager.get();
                     if (var8 == 0) {
                        var6.previous();
                        UiSounds.play(UiSounds.CLICK, 0.95F);
                     } else if (var8 == 1) {
                        var6.playPause();
                        UiSounds.play(UiSounds.CLICK, 1.15F);
                     } else if (var8 == 2) {
                        var6.next();
                        UiSounds.play(UiSounds.CLICK, 1.05F);
                     } else {
                        AppVolume.toggleMute();
                        UiSounds.play(UiSounds.CLICK, 1.1F);
                     }

                     return true;
                  }
               }

               if (progActive && progW > 4.0F && Ui.inside(var0, var2, progX - 2.0F, progY - 4.0F, progW + 4.0F, progH + 8.0F)) {
                  Track var10 = MediaManager.get().track();
                  if (var10 != null && var10.durationMs > 0L) {
                     double var12 = Math.max(0.0, Math.min(1.0, (var0 - progX) / progW));
                     MediaManager.get().seek((long)(var12 * var10.durationMs));
                     UiSounds.play(UiSounds.SLIDER, 1.05F);
                  }

                  return true;
               }

               if (var2 <= lastY + 19.0F * var4.topBarScale) {
                  touchExpanded = false;
                  class_310 var9 = class_310.method_1551();
                  if (var9 != null && var9.field_1687 != null) {
                     var9.method_1507(new DynamicNotchStreamScreen());
                     UiSounds.play(UiSounds.CLICK, 1.1F);
                  }

                  return true;
               }
            }

            touchExpanded = true;
            return true;
         } else {
            touchExpanded = false;
            class_310 var5 = class_310.method_1551();
            if (var5 != null && var5.field_1687 != null) {
               var5.method_1507(new DynamicNotchStreamScreen());
               UiSounds.play(UiSounds.CLICK, 1.1F);
            }

            return true;
         }
      } else {
         touchExpanded = false;
         return false;
      }
   }

   private static void renderInternal(class_332 var0, boolean var1, boolean var2, double var3, double var5) {
      Anim.frame();
      LZConfig var21 = ConfigManager.get();
      MediaManager var22 = MediaManager.get();
      Track var23 = var22.track();
      Lyrics var24 = var22.lyrics();
      long var25 = var22.position();
      boolean var27 = var22.isBuffering();
      boolean var28 = var22.isPlaybackReady();
      boolean var29 = NativeMusicHub.isResolvingPlayback();
      String var30 = NativeMusicHub.resolvingTitle();
      String var31 = NativeMusicHub.lastErrorMessage();
      boolean var32 = !var31.isEmpty() && !var29;
      if (phase == TopBar.Phase.TITLE && phaseAge() > 3.2F && var24 != null && var28 && !var27 && !var29) {
         phase = TopBar.Phase.LYRICS;
      }

      if (phase == TopBar.Phase.RESUMED && phaseAge() > 1.3F) {
         setPhase(var24 != null && var28 && !var27 ? TopBar.Phase.LYRICS : TopBar.Phase.TITLE);
      }

      if (var23 != null && var23.playing && phase == TopBar.Phase.PAUSED) {
         setPhase(TopBar.Phase.RESUMED);
      }

      StreamBridgeManager var34 = StreamBridgeManager.get();
      StreamLiveMetrics var35 = var34.metrics();
      boolean var36 = var34.isAnyRunning() || var34.isAnyConnected();
      boolean var37 = var34.requests() != null && var34.requests().hasActiveRequest();
      boolean var38 = var34.isActivated() && (var21.streamBridgeEnabled || var36 || var37 || var35.likeCount() > 0L || var35.viewerCount() > 0L);
      streamMetricsVis = Anim.approach(streamMetricsVis, var38 ? 1.0F : 0.0F, var38 ? 9.0F : 7.0F);
      String var39 = streamNoticeText;
      boolean var40 = !var39.isEmpty() && System.currentTimeMillis() < streamNoticeUntilMs;
      if (!var40 && !var39.isEmpty()) {
         streamNoticeText = "";
      }

      boolean var41 = var21.topBarStyle == LZConfig.TopBarStyle.SIMPLE;
      boolean var42 = var23 != null || var27 || var29 || var32 || var40;
      boolean var20 = var21.showTopbarIsland || !var21.showOnlyWhenPlaying || var38 || var42 || var1;
      if (!var21.showTopbarIsland
         && !var38
         && !var40
         && !var27
         && !var29
         && !var32
         && var23 != null
         && !var23.playing
         && var21.hideWhenStopped
         && phase == TopBar.Phase.PAUSED
         && phaseAge() > 3.0F
         && !var2) {
         var20 = false;
      }

      if ((vis = Anim.approach(vis, var20 ? 1.0F : 0.0F, var20 ? 7.0F : 5.0F)) < 0.01F) {
         chatHovered = false;
         expandT = 0.0F;
         streamNoticeDisplayedInNotch = false;
      } else {
         if (var2 && lastW > 1.0F && lastH > 1.0F) {
            boolean var44 = Ui.inside(var3, var5, lastX - 3.0F, Math.max(0.0F, lastY - 2.0F), lastW + 6.0F, lastH + 5.0F);
            if (wasCursorInside && !var44) {
               touchExpanded = false;
            }

            wasCursorInside = var44;
            chatHovered = var44 || touchExpanded;
         } else {
            chatHovered = false;
            touchExpanded = false;
            wasCursorInside = false;
         }

         expandT = Anim.approach(expandT, chatHovered ? 1.0F : 0.0F, chatHovered ? 11.5F : 9.0F);
         float var133 = Anim.easeOutCubic(expandT);
         float var19 = !var27
               && !var29
               && var23 != null
               && !var23.playing
               && var21.dimWhenIdle
               && phase == TopBar.Phase.PAUSED
               && phaseAge() > 2.0F
               && !chatHovered
            ? 0.6F
            : 1.0F;
         if (!var1 && !chatHovered && var42) {
            var19 *= 0.25F + 0.75F * Hud.focusA;
         }

         float var46 = var21.topBarScale;
         float var47 = 18.0F * var46;
         boolean var48 = !var21.hudRound;
         boolean var18 = var21.topBarShape == LZConfig.TopBarShape.NOTCH;
         String var50 = var48 ? "minecraft" : (var21.font != null && !var21.font.isEmpty() ? var21.font : var21.topBarFont);
         float var51 = (var50.equals("minecraft") ? 9.0F : 8.6F) * var46;
         float var52 = var50.equals("minecraft") ? (var47 - var51 * 0.78F) * 0.5F + 0.5F * var46 : (var47 - var51) * 0.5F - 0.3F * var46;
         int var53 = var0.method_51421();
         int var54 = var0.method_51443();
         Lyrics.Line var55 = null;
         Lyrics.Line var56 = null;
         int var57 = -1;
         if (var21.lyricsOn && var24 != null && var25 >= 0L) {
            int var58 = var24.indexOfLastStartedBefore(var25);
            if (var58 >= 0) {
               Lyrics.Line var59 = var24.lines.get(var58);
               if (var25 <= var59.end || var25 - var59.end < 2500L) {
                  var55 = var59;
                  if (var58 + 1 < var24.lines.size()) {
                     var56 = var24.lines.get(var58 + 1);
                  }
               }
            }

            if (var55 != null) {
               var57 = var55.wordAt(var25);
            }
         }

         long var134 = Long.MAX_VALUE;
         if (var55 != null) {
            if (var56 != null && var56.start > var55.start) {
               var134 = var56.start - var55.start;
            } else if (var55.end > var55.start) {
               var134 = var55.end - var55.start;
            }
         }

         lastDeltaNextLine = var134;
         String var60 = var23 != null && var23.sourceApp != null && !var23.sourceApp.isEmpty() ? var23.sourceApp : var22.connectingSource();
         String var61 = var23 != null && var23.title != null && !var23.title.isEmpty()
            ? var23.title
            : (!var30.isEmpty() ? var30 : class_1074.method_4662("lyricszymu.topbar.preview_title", NO_ARGS));
         String var62 = var37 ? var34.requests().currentRequesterName() : "";
         if (!var62.equals(cachedRawReqName)) {
            cachedRawReqName = var62;
            if (var62.isEmpty()) {
               cachedReqTag = "";
               cachedReqSuffix = "";
            } else {
               cachedReqTag = "Req: " + (var62.startsWith("@") ? var62 : "@" + var62);
               cachedReqSuffix = "  \u00b7  " + cachedReqTag;
            }
         }

         String var63 = cachedReqTag;
         String var64 = var23 != null && var23.artist != null && !var23.artist.isEmpty()
            ? var23.artist
            : class_1074.method_4662("lyricszymu.topbar.no_artist", NO_ARGS);
         if (!var64.equals(cachedArtistBase) || !var63.equals(cachedArtistReqTag)) {
            cachedArtistBase = var64;
            cachedArtistReqTag = var63;
            cachedArtistCombined = var63.isEmpty() ? var64 : (var64.isEmpty() ? var63 : var64 + "  \u00b7  " + var63);
            cachedSepArtist = cachedArtistCombined.isEmpty() ? "" : "  \u00b7  " + cachedArtistCombined;
         }

         String var65 = cachedArtistCombined;
         boolean var66 = !var29 && !var27 && !var32 && var23 == null && !var1;
         boolean var67 = var21.lyricsOn && !var41 && !var66 && phase == TopBar.Phase.LYRICS && var55 != null && var28 && !var27 && !var29 && !var32;
         boolean var68 = var40 && !var67;
         streamNoticeDisplayedInNotch = var68 && vis >= 0.25F;
         boolean var69 = var67 && var134 < 800L;
         String var70 = null;
         if (var29) {
            var70 = "Memuat audio...";
         } else if (var32) {
            var70 = var31;
         } else if (var27 && !var67) {
            var70 = var23 != null && !NativeAudioPlayer.get().isActive() ? "Buffering " + var60 : "Memuat audio...";
         } else if (!var66 && phase == TopBar.Phase.PAUSED) {
            var70 = class_1074.method_4662("lyricszymu.topbar.paused", NO_ARGS);
         } else if (!var66 && phase == TopBar.Phase.RESUMED) {
            var70 = class_1074.method_4662("lyricszymu.topbar.resumed", NO_ARGS);
         }

         String var71;
         if (var66) {
            String var72 = currentClockStr();
            boolean var73 = ThemeRenderer.isFoxGlass();
            if (var38 != cachedIdleStats || var73 != cachedIdleFox || !var72.equals(cachedIdleClock) || cachedIdleText.isEmpty()) {
               cachedIdleStats = var38;
               cachedIdleFox = var73;
               cachedIdleClock = var72;
               cachedIdleText = (var73 ? "LyricsZymu \u00d7 Ozy" : (var38 ? "Stream Live" : "LyricsZymu")) + "  \u00b7  " + var72;
            }

            var71 = cachedIdleText;
         } else {
            var71 = "";
         }

         String var135 = var68
            ? "N" + var39
            : (
               var67
                  ? "L" + var55.index
                  : (
                     var29
                        ? "R" + var30 + "|" + var63
                        : (
                           var32
                              ? "E" + var31
                              : (
                                 var66
                                    ? "I" + var71
                                    : (
                                       var27
                                          ? "B" + var60 + (var23 != null ? var23.title : "") + "|" + var63
                                          : (var70 != null ? "S" + phase.name() + "|" + var63 : "T" + var61 + "|" + var63)
                                    )
                              )
                        )
                  )
            );
         if (!var135.equals(contentKey)) {
            contentKey = var135;
            if (var69 && var134 <= 320L) {
               float var10000 = 1.0F;
            } else {
               swap = var69 ? 0.35F : 0.0F;
            }

            if (var67) {
               scroll = 0.0F;
            }
         }

         if (var69 && var134 <= 320L) {
            swap = 1.0F;
         } else {
            float var136 = var69 ? Math.min(48.0F, 9.0F * (800.0F / Math.max(150.0F, (float)var134))) : 9.0F;
            swap = Anim.approach(swap, 1.0F, var136);
         }

         String var137 = cachedReqSuffix;
         String var74 = var68
            ? var39
            : (
               var67
                  ? var55.text
                  : (
                     var66
                        ? var71
                        : (
                           var29
                              ? (var30.isEmpty() ? "Memuat audio..." + var137 : "Memuat audio...  \u00b7  " + var30 + var137)
                              : (
                                 var32
                                    ? var31
                                    : (
                                       var27
                                          ? (var23 == null ? var70 + var137 : var70 + "  \u00b7  " + var61 + var137)
                                          : (var70 != null ? var70 + "  \u00b7  " + var61 + var137 : var61 + var137)
                                    )
                              )
                        )
                  )
            );
         if (!var74.equals(cachedHeadlineStr) || !var50.equals(cachedHeadlineFont) || Math.abs(var51 - cachedHeadlineFs) > 1.0E-4F) {
            cachedHeadlineStr = var74;
            cachedHeadlineFont = var50;
            cachedHeadlineFs = var51;
            cachedHeadlineW = Gfx.textWidth(var74, var50, var51);
         }

         float var75 = cachedHeadlineW;
         float var76 = var18 ? 3.5F * var46 : 0.0F;
         float var77 = var47 + var76;
         float var78 = 14.0F * var46;
         float var79 = (var18 ? 9.5F : 7.0F) * var46;
         String var80 = var35.likeText();
         String var81 = var35.viewerText();
         float var82 = 7.0F * var46;
         float var83 = 0.0F;
         float var84 = 0.0F;
         if (var38) {
            if (!var80.equals(cachedLikeStr) || !var50.equals(cachedLikeFont) || Math.abs(var82 - cachedLikeFs) > 1.0E-4F) {
               cachedLikeStr = var80;
               cachedLikeFont = var50;
               cachedLikeFs = var82;
               cachedLikeW = Gfx.textWidth(var80, var50, var82);
            }

            if (!var81.equals(cachedViewStr) || !var50.equals(cachedViewFont) || Math.abs(var82 - cachedViewFs) > 1.0E-4F) {
               cachedViewStr = var81;
               cachedViewFont = var50;
               cachedViewFs = var82;
               cachedViewW = Gfx.textWidth(var81, var50, var82);
            }

            var83 = 13.0F * var46 + cachedLikeW + 6.5F * var46;
            var84 = 13.5F * var46 + cachedViewW + 6.5F * var46;
         }

         leftWingW = Anim.approach(leftWingW, var83 * streamMetricsVis, 10.0F);
         rightWingW = Anim.approach(rightWingW, var84 * streamMetricsVis, 10.0F);
         float var85 = leftWingW + rightWingW;
         float var86 = var66 ? 116.0F * var46 : 150.0F * var46;
         float var87 = Math.min(310.0F * var46, var53 * 0.56F);
         float var88 = Math.max(var86, var53 - (var18 ? 44.0F : 32.0F) * var46);
         float var89 = Math.min(var88, Math.max(var86 + var85, var77 + Math.min(var75, var87) + var78 + var79 * 2.0F + var85));
         float var90 = var69 ? Math.min(32.0F, 8.0F * (800.0F / Math.max(200.0F, (float)var134))) : 8.0F;
         width = Anim.approach(width, var89, var90);
         float var91 = Math.min(var88, Math.max(width, 212.0F * var46));
         float var92 = width + (var91 - width) * var133;
         float var93 = var47 + 54.0F * var46 * var133;
         float var94 = var21.topBarX * var53 - var92 * 0.5F;
         float var95 = var18 ? 12.0F : 4.0F;
         var94 = Math.max(var95, Math.min(var53 - var92 - var95, var94));
         float var16;
         if (var18) {
            var16 = 0.0F;
         } else {
            float var96 = var21.topBarY <= 0.021F ? 4.0F : var21.topBarY * var54;
            var16 = var96 + (1.0F - Anim.easeOutCubic(vis)) * -10.0F;
            var16 = Math.max(4.0F, Math.min(var54 - var93 - 4.0F, var16));
         }

         lastX = var94;
         lastY = var16;
         lastW = var92;
         lastH = var93;
         float var139 = Anim.easeOutCubic(vis) * var19;
         Themes.Theme var97 = Themes.current();
         UiTheme var98 = ThemeRenderer.getTheme();
         int var99 = Themes.accent();
         int var100 = "Spotify".equals(var60)
            ? -14756000
            : ("YT Music".equals(var60) ? -65485 : (!"YouTube".equals(var60) && !"Browser".equals(var60) ? var99 : -45499));
         boolean var101 = ThemeRenderer.isGlassTheme();
         boolean var102 = var98 == UiTheme.FOX_GLASS;
         float var103 = var102 ? foxEventPulse() : 0.0F;
         drawChips(var0, var21, var94, var16, var92, var47, var51, var50, var139 * (1.0F - var133 * 0.85F));
         float var15;
         if (var18) {
            var15 = var48 ? 0.0F : Math.min(var93 * 0.56F, (10.5F + 3.0F * var133) * var46);
            drawNotchShell(var0, var21, var94, var92, var93, var15, var46, var101, var27 || var29 || var40, var139);
         } else {
            float var14 = var48 ? 0.0F : var47 * 0.5F;
            float var13 = var48 ? 0.0F : Math.min(var93 * 0.5F, 12.5F * var46);
            var15 = var14 + (var13 - var14) * var133;
            drawIslandShell(var0, var21, var94, var16, var92, var93, var15, var46, var101, var27 || var29 || var40, var139);
         }

         if (var103 > 0.03F && !var18 && !Gfx.isUltraPerf()) {
            Gfx.glow(var0, var94, var16, var92, var93, var15, 3.6F * var46, Col.alpha(-38118, var139 * 0.3F * var103));
         }

         if (Hud.beat > 0.05F && var21.beatGlow && !var18) {
            Gfx.glow(
               var0,
               var94,
               var16,
               var92,
               var93,
               var15,
               3.0F * var46,
               Col.alpha(var101 ? ThemeRenderer.getAccent() : var99, var139 * (var101 ? 0.2F : 0.35F) * Hud.beat)
            );
         }

         if (streamMetricsVis > 0.05F && leftWingW > 8.0F && rightWingW > 8.0F) {
            drawStreamStatsWings(var0, var94, var16, var92, var47, var46, var18, var50, var82, var80, var81, var139 * streamMetricsVis);
         }

         float var104 = var94 + leftWingW;
         float var105 = Math.max(40.0F * var46, var92 - leftWingW - rightWingW);
         float var129 = var104 + var47 * 0.5F + (var18 ? 3.2F : 1.0F) * var46;
         float var128 = var16 + var47 * 0.5F;
         float var106 = var47 * 0.34F;
         if (var27 || var29) {
            float var126 = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 5.2);
            drawConnectingRing(var0, var129, var128, var106 * 1.18F, var100, var139);
            boolean var144 = "YT Music".equals(var60);
            boolean var123 = "YouTube".equals(var60) || "Browser".equals(var60);
            float var132 = var106 * (0.88F + 0.1F * var126);
            float var148 = Gfx.scale();
            int var10 = Math.max(1, Math.round(var132 * 2.0F * var148));
            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var129, var128);
            var0.method_51448().scale(1.0F / var148, 1.0F / var148);
            var0.method_25293(
               class_10799.field_56883,
               var144 ? YTMUSIC : (var123 ? YOUTUBE : SPOTIFY),
               -var10 / 2,
               -var10 / 2,
               0.0F,
               0.0F,
               var10,
               var10,
               128,
               128,
               128,
               128,
               Col.alpha(-1, var139)
            );
            var0.method_51448().popMatrix();
         } else if (!var32 && !var68) {
            if (var66) {
               if (var102) {
                  float var140 = var103 > 0.02F ? var103 : 0.1F;
                  FoxCollabArt.drawFoxHeadIcon(var0, var129, var128, var106 * 2.15F, var140, -38118, var139);
               } else {
                  float var141 = 0.65F + 0.35F * (float)Math.sin(Anim.seconds() * 3.0);
                  int var108 = var38 ? -12985974 : ThemeRenderer.getAccent();
                  Gfx.circle(var0, var129, var128, var106 * (0.85F + 0.15F * var141), Col.alpha(var108, var139 * 0.22F * var141));
                  Gfx.circle(var0, var129, var128, var106 * 0.45F, Col.alpha(var108, var139));
               }
            } else if (phase == TopBar.Phase.PAUSED && !var2) {
               Gfx.circle(var0, var129, var128, var106, Col.alpha(-1514251, var139));
               Gfx.rect(var0, var129 - var106 * 0.42F, var128 - var106 * 0.45F, var106 * 0.28F, var106 * 0.9F, Col.alpha(-15330527, var139));
               Gfx.rect(var0, var129 + var106 * 0.14F, var128 - var106 * 0.45F, var106 * 0.28F, var106 * 0.9F, Col.alpha(-15330527, var139));
            } else if ((var67 || var133 > 0.1F) && CoverArt.ready()) {
               CoverArt.drawRound(var0, var129, var128, var106 * 1.15F, var139);
            } else if (var67) {
               if (var102) {
                  FoxCollabArt.drawSleepingFoxCover(var0, var129 - var106, var128 - var106, var106 * 2.0F, var106, var139, var23 != null && var23.playing);
               } else {
                  float var12 = Anim.dt();
                  float var142 = var23 != null && var23.playing ? 2.4F : 0.0F;
                  Gfx.circle(var0, var129, var128, var106, Col.alpha(Col.lerp(var101 ? ThemeRenderer.getAccent() : var99, -1, 0.25F), var139));
                  Gfx.circle(var0, var129, var128, var106 * 0.72F, Col.alpha(-14015680, var139));
                  float var146 = (float)Math.cos(spin += var12 * var142) * var106 * 0.45F;
                  float var33 = (float)Math.sin(spin) * var106 * 0.45F;
                  Gfx.circle(var0, var129 + var146, var128 + var33, var106 * 0.16F, Col.alpha(-1862270977, var139));
                  Gfx.circle(var0, var129, var128, var106 * 0.22F, Col.alpha(var101 ? ThemeRenderer.getAccent() : var99, var139));
               }
            } else {
               float var125 = Anim.easeOutBack(Math.min(1.0F, phaseAge() * 3.0F));
               float var143 = var106 * (0.6F + 0.4F * var125);
               boolean var11 = !"Spotify".equals(var60);
               float var131 = Gfx.scale();
               int var147 = Math.max(1, Math.round(var143 * 2.15F * var131));
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var129, var128);
               var0.method_51448().scale(1.0F / var131, 1.0F / var131);
               var0.method_25293(
                  class_10799.field_56883,
                  "YT Music".equals(var60) ? YTMUSIC : (var11 ? YOUTUBE : SPOTIFY),
                  -var147 / 2,
                  -var147 / 2,
                  0.0F,
                  0.0F,
                  var147,
                  var147,
                  128,
                  128,
                  128,
                  128,
                  Col.alpha(-1, var139)
               );
               var0.method_51448().popMatrix();
            }
         } else {
            int var107 = !var32 && !streamNoticeError ? -20448 : -41364;
            Gfx.circle(var0, var129, var128, var106 * 0.95F, Col.alpha(var107, var139 * 0.25F));
            Gfx.circle(var0, var129, var128, var106 * 0.48F, Col.alpha(var107, var139));
         }

         float var127 = var104 + var77 + 2.0F * var46;
         float var145 = var105 - var77 - var78 - var79 - 3.0F * var46;
         if (var102 && !var66 && var145 > 32.0F * var46) {
            FoxCollabArt.drawFoxHeadIcon(var0, var127 + 4.4F * var46, var128, 8.2F * var46, var103 > 0.02F ? var103 : 0.08F, -38118, var139);
            var127 += 10.5F * var46;
            var145 -= 10.5F * var46;
         }

         int var124 = (int)Math.floor(var127);
         int var149 = (int)Math.floor(var16);
         int var109 = (int)Math.ceil(var127 + var145);
         int var122 = (int)Math.ceil(var16 + var47);
         if (var145 > 4.0F && var109 > var124 && var122 > var149) {
            var0.method_44379(var124, var149, var109, var122);
            float var9 = (1.0F - Anim.easeOutCubic(swap)) * 6.0F * var46;
            float var8 = var139 * Anim.easeOutCubic(swap);
            if (var67) {
               drawKaraoke(var0, var55, var57, var25, var50, var51, var127, var16 + var52 + var9, var145, var8, var99);
            } else {
               float var111 = var16 + var52 + var9;
               int var110 = var101 ? ThemeRenderer.getAccentSecondary() : ThemeRenderer.getAccent();
               if (var68) {
                  int var154 = streamNoticeError ? -34171 : ThemeRenderer.getAccentSecondary();
                  Gfx.text(var0, Gfx.ellipsize(var39, var50, var51, var145), var50, var127, var111, var51, Col.alpha(var154, var8));
               } else if (var32) {
                  Gfx.text(var0, Gfx.ellipsize(var31, var50, var51, var145), var50, var127, var111, var51, Col.alpha(-34171, var8));
               } else if (var66) {
                  String var153 = var102 ? "LyricsZymu \u00d7 Ozy" : (var38 ? "Stream Live" : "LyricsZymu");
                  float var158 = Gfx.text(
                     var0,
                     Gfx.ellipsize(var153, var50, var51, var145),
                     var50,
                     var127,
                     var111,
                     var51,
                     Col.alpha(var102 ? -29638 : ThemeRenderer.getTextPrimary(), var8 * 0.96F)
                  );
                  String var162 = "  \u00b7  " + currentClockStr();
                  if (var158 + 8.0F < var145) {
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var162, var50, var51, var145 - var158),
                        var50,
                        var127 + var158,
                        var111,
                        var51,
                        Col.alpha(ThemeRenderer.getTextMuted(), var8 * 0.88F)
                     );
                  }
               } else if (!var27 && !var29) {
                  if (var70 != null) {
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var74, var50, var51, var145),
                        var50,
                        var127,
                        var111,
                        var51,
                        Col.alpha(var101 ? ThemeRenderer.getTextPrimary() : -1514251, var8)
                     );
                  } else {
                     if (!var61.equals(cachedMarqueeTitle)
                        || !var65.equals(cachedMarqueeArtist)
                        || !var50.equals(cachedMarqueeFont)
                        || Math.abs(var51 - cachedMarqueeFs) > 1.0E-4F) {
                        cachedMarqueeTitle = var61;
                        cachedMarqueeArtist = var65;
                        cachedMarqueeFont = var50;
                        cachedMarqueeFs = var51;
                        String var151 = !var65.isEmpty() ? var61 + cachedSepArtist : var61;
                        cachedMarqueeFullW = Gfx.textWidth(var151, var50, var51);
                     }

                     float var152 = cachedMarqueeFullW;
                     if (var152 > var145 + 4.0F) {
                        float var156 = var152 - var145 + 14.0F * var46;
                        double var115 = Anim.seconds() * 26.0 % (var156 + 48.0F);
                        float var117 = (float)Math.max(0.0, Math.min(var156, var115 - 24.0));
                        float var118 = Gfx.text(
                           var0, var61, var50, var127 - var117, var111, var51, Col.alpha(var101 ? ThemeRenderer.getTextPrimary() : -1, var8)
                        );
                        if (!var65.isEmpty()) {
                           Gfx.text(
                              var0,
                              cachedSepArtist,
                              var50,
                              var127 - var117 + var118,
                              var111,
                              var51,
                              Col.alpha(var101 ? ThemeRenderer.getTextMuted() : -6646859, var8)
                           );
                        }
                     } else {
                        String var157 = Gfx.ellipsize(var61, var50, var51, var145);
                        float var161 = Gfx.text(var0, var157, var50, var127, var111, var51, Col.alpha(var101 ? ThemeRenderer.getTextPrimary() : -1, var8));
                        if (!var65.isEmpty() && var161 + 14.0F < var145) {
                           Gfx.text(
                              var0,
                              Gfx.ellipsize(cachedSepArtist, var50, var51, var145 - var161),
                              var50,
                              var127 + var161,
                              var111,
                              var51,
                              Col.alpha(var101 ? ThemeRenderer.getTextMuted() : -6646859, var8)
                           );
                        }
                     }
                  }
               } else if (var23 == null && var30.isEmpty()) {
                  Gfx.text(var0, Gfx.ellipsize(var74, var50, var51, var145), var50, var127, var111, var51, Col.alpha(var110, var8));
               } else {
                  String var113 = var70 != null ? var70 : "Memuat audio...";
                  float var114 = Gfx.text(var0, Gfx.ellipsize(var113, var50, var51, var145), var50, var127, var111, var51, Col.alpha(var110, var8));
                  if (var114 < var145) {
                     Gfx.text(
                        var0,
                        Gfx.ellipsize("  \u00b7  " + var61 + var137, var50, var51, var145 - var114),
                        var50,
                        var127 + var114,
                        var111,
                        var51,
                        Col.alpha(var101 ? ThemeRenderer.getTextPrimary() : -1, var8 * 0.9F)
                     );
                  }
               }
            }

            var0.method_44380();
         }

         float var121 = var104 + var105 - var78 - var79 + 3.0F * var46;
         float var120 = var16 + var47 * 0.5F;
         double var150 = Anim.seconds();
         int var112 = var101 ? ThemeRenderer.getAccent() : (var98 == UiTheme.TERMINAL ? ThemeRenderer.getAccent() : var99);
         int var155 = ThemeRenderer.getAccentSecondary();

         for (int var7 = 0; var7 < bars.length; var7++) {
            float var159 = var27 || var29
               ? 0.25F + 0.55F * (float)(0.5 + 0.5 * Math.sin(var150 * 6.5 - var7 * 0.95))
               : (
                  var28
                     ? 0.25F + 0.35F * (float)Math.abs(Math.sin(var150 * (3.1 + var7 * 1.7) + var7)) + 0.45F * Hud.beat * (var7 % 2 == 0 ? 1.0F : 0.7F)
                     : (var66 ? 0.2F + 0.26F * (float)Math.abs(Math.sin(var150 * (1.8 + var7 * 0.9) + var7)) : 0.18F)
               );
            bars[var7] = Anim.approach(bars[var7], Math.min(1.0F, var159), 14.0F);
            float var163 = Math.max(1.5F * var46, bars[var7] * var47 * 0.5F);
            int var116 = !var27 && !var29
               ? Col.lerp(
                  var101 ? ThemeRenderer.getTextPrimary() : (var98 == UiTheme.TERMINAL ? ThemeRenderer.getAccentSecondary() : var97.b()), var112, var7 / 3.0F
               )
               : Col.lerp(var155, var100, var7 / 3.0F);
            Gfx.round(var0, var121 + var7 * 3.0F * var46, var120 - var163 * 0.5F, 1.8F * var46, var163, 0.9F * var46, Col.alpha(var116, var139));
         }

         if (var133 > 0.03F) {
            float var160 = var139 * var133;
            renderExpandedPanel(
               var0,
               var94,
               var16 + var47,
               var92,
               var93 - var47,
               var46,
               var50,
               var61,
               var65,
               var23,
               var25,
               var100,
               var99,
               var101,
               var48,
               var160,
               var3,
               var5,
               var2
            );
         } else {
            progActive = false;
            streamBtnW = 0.0F;
            streamBtnHover = Anim.approach(streamBtnHover, 0.0F, 12.0F);

            for (int var119 = 0; var119 < 4; var119++) {
               BTN_W[var119] = 0.0F;
               BTN_HOVER[var119] = Anim.approach(BTN_HOVER[var119], 0.0F, 12.0F);
            }

            progHover = Anim.approach(progHover, 0.0F, 12.0F);
         }
      }
   }

   private static void drawStreamStatsWings(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, String var7, float var8, String var9, String var10, float var11
   ) {
      UiTheme var12 = ThemeRenderer.getTheme();
      float var13 = var2 + var4 * 0.5F;
      float var14 = var2 + (var4 - var8) * 0.5F - (var7.equals("minecraft") ? 0.0F : 0.25F * var5);
      int var15 = Col.alpha(ThemeRenderer.getDividerColor(), var11 * 0.85F);
      int var16 = Col.alpha(ThemeRenderer.getTextPrimary(), var11);
      int var17 = Col.alpha(var12 == UiTheme.TERMINAL ? ThemeRenderer.getAccent() : Col.lerp(-45715, ThemeRenderer.getAccent(), 0.22F), var11);
      float var18 = var1 + (var6 ? 9.5F : 8.5F) * var5;
      float var19 = var5 * 0.95F;
      Gfx.circle(var0, var18 - 1.35F * var19, var13 - 0.75F * var19, 1.55F * var19, var17);
      Gfx.circle(var0, var18 + 1.35F * var19, var13 - 0.75F * var19, 1.55F * var19, var17);
      Gfx.circle(var0, var18, var13 + 0.1F * var19, 1.25F * var19, var17);
      Gfx.line(var0, var18 - 2.6F * var19, var13 - 0.2F * var19, var18, var13 + 2.35F * var19, 1.3F * var19, var17);
      Gfx.line(var0, var18 + 2.6F * var19, var13 - 0.2F * var19, var18, var13 + 2.35F * var19, 1.3F * var19, var17);
      Gfx.text(var0, var9, var7, var18 + 5.0F * var5, var14, var8, var16);
      Gfx.rect(var0, var1 + leftWingW - 2.0F * var5, var2 + var4 * 0.25F, Math.max(0.6F, 0.65F * var5), var4 * 0.5F, var15);
      float var20 = var1 + var3 - rightWingW;
      Gfx.rect(var0, var20 + 1.5F * var5, var2 + var4 * 0.25F, Math.max(0.6F, 0.65F * var5), var4 * 0.5F, var15);
      int var21 = Col.alpha(var12 == UiTheme.TERMINAL ? ThemeRenderer.getAccent() : ThemeRenderer.getAccentSecondary(), var11);
      float var22 = var20 + 8.5F * var5;
      Gfx.line(var0, var22 - 3.4F * var19, var13, var22, var13 - 2.0F * var19, 0.95F * var19, var21);
      Gfx.line(var0, var22, var13 - 2.0F * var19, var22 + 3.4F * var19, var13, 0.95F * var19, var21);
      Gfx.line(var0, var22 - 3.4F * var19, var13, var22, var13 + 2.0F * var19, 0.95F * var19, var21);
      Gfx.line(var0, var22, var13 + 2.0F * var19, var22 + 3.4F * var19, var13, 0.95F * var19, var21);
      Gfx.circle(var0, var22, var13, 1.3F * var19, var21);
      Gfx.circle(var0, var22, var13, 0.52F * var19, var16);
      Gfx.text(var0, var10, var7, var22 + 5.6F * var5, var14, var8, var16);
   }

   private static void drawIslandShell(
      class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9, float var10
   ) {
      float var11 = ThemeRenderer.isFoxGlass() ? foxEventPulse() : 0.0F;
      if (var8) {
         int var13 = var1.barColor != 0 ? Col.withAlpha(Col.brighten(var1.barColor, 0.28F), 38) : ThemeRenderer.getReGlassCapsuleTop();
         int var12 = var1.barColor != 0 ? Col.withAlpha(var1.barColor, 26) : ThemeRenderer.getReGlassCapsuleBot();
         int var15 = var9 ? Col.withAlpha(ThemeRenderer.getAccent(), 215) : ThemeRenderer.getReGlassRimTL();
         int var16 = var9 ? Col.withAlpha(ThemeRenderer.getAccentSecondary(), 165) : ThemeRenderer.getReGlassRimTR();
         if (var11 > 0.02F) {
            var15 = Col.lerp(var15, -38118, var11);
            var16 = Col.lerp(var16, -460036, var11 * 0.7F);
         }

         if (var6 < 0.4F) {
            Gfx.gradientV(var0, var2, var3, var4, var5, Col.alpha(var13, var10), Col.alpha(var12, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, 0.0F, 1.0F, Col.alpha(var15, var10));
         } else if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(var13, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.9F, Col.alpha(var15, var10));
         } else {
            Gfx.roundGradient(var0, var2, var3, var4, var5, var6, Col.alpha(var13, var10), Col.alpha(var12, var10));
            float var17 = Math.max(3.0F * var7, var5 * 0.42F);
            if (var4 > 12.0F) {
               int var18 = ThemeRenderer.isReGlassLight() ? 1224736767 : 822083583;
               Gfx.roundGradient(var0, var2 + 1.0F, var3 + 0.8F, var4 - 2.0F, var17, Math.max(2.0F, var6 - 1.0F), Col.alpha(var18, var10), 16777215);
            }

            Gfx.roundOutlineSpecular(
               var0,
               var2,
               var3,
               var4,
               var5,
               var6,
               1.0F,
               Col.alpha(var15, var10),
               Col.alpha(var16, var10),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var10),
               Col.alpha(ThemeRenderer.getReGlassRimBR(), var10)
            );
         }
      } else {
         UiTheme var19 = ThemeRenderer.getTheme();
         boolean var20 = var19 == UiTheme.TERMINAL;
         int var14 = var20 ? Col.withAlpha(ThemeRenderer.getPanelBg(), 240) : -267645419;
         int var21 = var20 ? Col.withAlpha(ThemeRenderer.getAccent(), 210) : -858215352;
         int var22 = var20 ? ThemeRenderer.getAccent() : -10496;
         if (var11 > 0.02F) {
            var21 = Col.lerp(var21, -38118, var11);
         }

         int var23 = var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.78F), 240) : var14;
         if (var6 < 0.4F) {
            Gfx.rect(var0, var2, var3, var4, var5, Col.alpha(var23, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, 0.0F, 0.7F, Col.alpha(var9 ? var22 : var21, var10));
         } else {
            Gfx.shadow(var0, var2, var3, var4, var5, var6, 5.0F * var7, Col.alpha(-16777216, var10 * 0.5F));
            Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(var23, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.65F, Col.alpha(var9 ? var22 : var21, var10 * (var9 ? 0.7F : 0.95F)));
         }
      }
   }

   private static void drawNotchShell(
      class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, boolean var7, boolean var8, float var9
   ) {
      float var19 = Gfx.scale();
      int var20 = Math.round(var2 * var19);
      byte var21 = 0;
      int var22 = Math.round((var2 + var3) * var19);
      int var23 = Math.round(var4 * var19);
      int var24 = var22 - var20;
      int var25 = var23 - var21;
      if (var24 > 4 && var25 > 3) {
         int var26 = var5 < 0.4F ? 0 : Math.max(2, Math.min(Math.round(var5 * var19), Math.min(var24 / 2 - 1, var25 - 2)));
         int var27 = Math.max(2, Math.min(Math.round(3.6F * var6 * var19), Math.min(var20, Math.max(0, Math.round(var0.method_51421() * var19) - var22))));
         var27 = Math.min(var27, Math.max(2, var25 - var26));
         float var28 = ThemeRenderer.isFoxGlass() ? foxEventPulse() : 0.0F;
         int var15;
         int var16;
         int var17;
         int var18;
         if (var7) {
            var18 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.brighten(var1.barColor, 0.25F), 58) : ThemeRenderer.getReGlassNotchTop(), var9);
            var17 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(var1.barColor, 42) : ThemeRenderer.getReGlassNotchBot(), var9);
            int var29 = var8 ? Col.withAlpha(ThemeRenderer.getAccent(), 215) : ThemeRenderer.getReGlassRimTL();
            int var30 = var8 ? Col.withAlpha(ThemeRenderer.getAccentSecondary(), 175) : ThemeRenderer.getReGlassRimBL();
            if (var28 > 0.02F) {
               var29 = Col.lerp(var29, -38118, var28);
               var30 = Col.lerp(var30, -460036, var28 * 0.7F);
            }

            var16 = Col.alpha(var29, var9);
            var15 = Col.alpha(var30, var9);
         } else {
            UiTheme var46 = ThemeRenderer.getTheme();
            boolean var48 = var46 == UiTheme.TERMINAL;
            int var31 = var48 ? Col.withAlpha(ThemeRenderer.getPanelBg(), 242) : -267645419;
            int var32 = var48 ? Col.withAlpha(ThemeRenderer.getPanelBgBottom(), 238) : -367913438;
            int var33 = var48 ? Col.withAlpha(ThemeRenderer.getAccent(), 210) : -858215352;
            int var34 = var48 ? Col.withAlpha(ThemeRenderer.getAccent(), 145) : -1717009872;
            int var35 = var48 ? ThemeRenderer.getAccent() : -10496;
            var18 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.8F), 242) : var31, var9);
            var17 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.72F), 238) : var32, var9);
            int var36 = var8 ? var35 : var33;
            int var37 = var8 ? var35 : var34;
            if (var28 > 0.02F) {
               var36 = Col.lerp(var36, -38118, var28);
               var37 = Col.lerp(var37, -38118, var28 * 0.8F);
            }

            var16 = Col.alpha(var36, var9);
            var15 = Col.alpha(var37, var9);
         }

         int var47 = Math.max(1, Math.round(0.85F * var19));
         int var49 = var23 - var26;
         var0.method_51448().pushMatrix();
         var0.method_51448().scale(1.0F / var19, 1.0F / var19);
         if (var27 >= 2) {
            int var50 = 0;
            int var53 = -1;
            int var56 = 1;
            int var59 = -1;

            for (int var14 = 0; var14 < var27; var14++) {
               double var62 = (double)(var27 - var14) / var27;
               int var65 = Math.max(1, (int)Math.round(var27 * (1.0 - Math.sqrt(Math.max(0.0, 1.0 - var62 * var62)))));
               if (var53 >= 0 && var65 != var53) {
                  var0.method_25294(var20 - var53, var50, var20, var14, var18);
                  var0.method_25294(var22, var50, var22 + var53, var14, var18);
                  var50 = var14;
               }

               var53 = var65;
               if (var14 > 0) {
                  if (var59 >= 0 && var65 != var59) {
                     var0.method_25294(var20 - var59 - var47, var56, var20 - var59, var14, var16);
                     var0.method_25294(var22 + var59, var56, var22 + var59 + var47, var14, var16);
                     var56 = var14;
                  }

                  var59 = var65;
               }
            }

            if (var53 >= 0) {
               var0.method_25294(var20 - var53, var50, var20, var27, var18);
               var0.method_25294(var22, var50, var22 + var53, var27, var18);
            }

            if (var59 >= 0 && var56 < var27) {
               var0.method_25294(var20 - var59 - var47, var56, var20 - var59, var27, var16);
               var0.method_25294(var22 + var59, var56, var22 + var59 + var47, var27, var16);
            }
         }

         int var44 = Col.lerp(var18, var17, (float)Math.max(0, var49) / var25);
         if (var49 > var21) {
            var0.method_25296(var20, var21, var22, var49, var18, var44);
         }

         if (var26 > 0) {
            int var51 = var49;
            int var54 = -1;
            int var57 = 0;

            for (int var13 = 0; var13 < var26; var13++) {
               double var11 = (var13 + 0.5) / var26;
               int var60 = Math.max(0, var26 - (int)Math.round(var26 * Math.sqrt(Math.max(0.0, 1.0 - var11 * var11))));
               int var63 = var49 + var13;
               int var10 = Col.lerp(var18, var17, (float)var63 / var25);
               if (var54 >= 0 && (var60 != var54 || var10 != var57)) {
                  var0.method_25294(var20 + var54, var51, var22 - var54, var63, var57);
                  var51 = var63;
               }

               var54 = var60;
               var57 = var10;
            }

            if (var54 >= 0) {
               var0.method_25294(var20 + var54, var51, var22 - var54, var49 + var26, var57);
            }
         }

         if (var49 > var21) {
            var0.method_25294(var20, var21, var20 + var47, var49, var16);
            var0.method_25294(var22 - var47, var21, var22, var49, var16);
         }

         if (var26 > 0) {
            int var52 = var49;
            int var55 = -1;
            int var58 = -1;
            int var61 = 0;

            for (int var43 = 0; var43 < var26; var43++) {
               double var42 = (var43 + 0.5) / var26;
               double var64 = (var43 + 1.5) / var26;
               int var41 = Math.max(0, var26 - (int)Math.round(var26 * Math.sqrt(Math.max(0.0, 1.0 - var42 * var42))));
               int var66 = var43 + 1 >= var26 ? var26 : Math.max(0, var26 - (int)Math.round(var26 * Math.sqrt(Math.max(0.0, 1.0 - var64 * var64))));
               int var38 = Math.max(var47, var66 - var41);
               int var39 = var49 + var43;
               int var40 = Col.lerp(var16, var15, (float)(var43 + 1) / var26);
               if (var55 >= 0 && (var41 != var55 || var38 != var58 || var40 != var61)) {
                  var0.method_25294(var20 + var55, var52, Math.min(var22, var20 + var55 + var58), var39, var61);
                  var0.method_25294(Math.max(var20, var22 - var55 - var58), var52, var22 - var55, var39, var61);
                  var52 = var39;
               }

               var55 = var41;
               var58 = var38;
               var61 = var40;
            }

            if (var55 >= 0) {
               var0.method_25294(var20 + var55, var52, Math.min(var22, var20 + var55 + var58), var49 + var26, var61);
               var0.method_25294(Math.max(var20, var22 - var55 - var58), var52, var22 - var55, var49 + var26, var61);
            }
         }

         var0.method_25294(var20 + var26, var23 - var47, var22 - var26, var23, var15);
         var0.method_51448().popMatrix();
      }
   }

   private static void renderExpandedPanel(
      class_332 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      String var6,
      String var7,
      String var8,
      Track var9,
      long var10,
      int var12,
      int var13,
      boolean var14,
      boolean var15,
      float var16,
      double var17,
      double var19,
      boolean var21
   ) {
      if (!(var4 < 8.0F) && !(var16 < 0.03F)) {
         float var23 = 9.0F * var5;
         float var24 = Math.max(20.0F, var3 - var23 * 2.0F);
         int var25 = (int)Math.floor(var1 + 2.0F);
         int var26 = (int)Math.floor(var2);
         int var27 = (int)Math.ceil(var1 + var3 - 2.0F);
         int var28 = (int)Math.ceil(var2 + var4 - 1.0F);
         if (var27 > var25 && var28 > var26) {
            var0.method_44379(var25, var26, var27, var28);
            int var29 = var14 ? ThemeRenderer.getDividerColor() : 822073461;
            Gfx.rect(var0, var1 + var23, var2 + 0.5F, var24, Math.max(0.6F, 0.7F * var5), Col.alpha(var29, var16));
            float var30 = 7.6F * var5;
            float var31 = 6.0F * var5;
            float var32 = 5.4F * var5;
            float var33 = 11.5F * var5;
            float var34 = Gfx.textWidth("Stream", Ui.FB, var32) + 12.0F * var5;
            float var35 = var1 + var3 - var23 - var34;
            float var36 = var2 + 4.0F * var5;
            float var37 = Math.max(20.0F, var24 - var34 - 5.0F * var5);
            if (!var7.equals(cachedRawTitle) || Math.abs(var37 - cachedTitleMaxW) > 0.5F) {
               cachedRawTitle = var7;
               cachedTitleMaxW = var37;
               cachedClippedTitle = Gfx.ellipsize(var7, Ui.FB, var30, var37);
            }

            if (!var8.equals(cachedRawArtist) || Math.abs(var37 - cachedArtistMaxW) > 0.5F) {
               cachedRawArtist = var8;
               cachedArtistMaxW = var37;
               cachedClippedArtist = Gfx.ellipsize(var8, Ui.F, var31, var37);
            }

            float var38 = var2 + 4.5F * var5;
            float var39 = var38 + 10.0F * var5;
            Gfx.text(var0, cachedClippedTitle, Ui.FB, var1 + var23, var38, var30, Col.alpha(var14 ? ThemeRenderer.getTextPrimary() : -1, var16));
            Gfx.text(var0, cachedClippedArtist, Ui.F, var1 + var23, var39, var31, Col.alpha(var14 ? ThemeRenderer.getTextMuted() : -5195063, var16));
            streamBtnX = var35;
            streamBtnY = var36;
            streamBtnW = var34;
            streamBtnH = var33;
            boolean var40 = var21 && Ui.inside(var17, var19, var35, var36, var34, var33);
            streamBtnHover = Anim.approach(streamBtnHover, var40 ? 1.0F : 0.0F, 15.0F);
            boolean var41 = ConfigManager.get().streamBridgeEnabled;
            float var42 = var15 ? 0.0F : var33 * 0.5F;
            ThemeRenderer.drawPill(var0, var35, var36, var34, var33, var42, var41, var40, var16);
            Gfx.textCentered(
               var0,
               "Stream",
               Ui.FB,
               var35 + var34 * 0.5F,
               var36 + (var33 - var32) * 0.5F - 0.1F,
               var32,
               Col.alpha(var41 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary(), var16)
            );
            float var43 = var39 + 10.5F * var5;
            float var44 = (2.4F + progHover * 1.1F) * var5;
            progX = var1 + var23;
            progY = var43;
            progW = var24;
            progH = var44;
            long var45 = var9 != null ? var9.durationMs : 0L;
            progActive = var45 > 0L;
            float var47 = var45 > 0L ? Math.max(0.0F, Math.min(1.0F, (float)var10 / (float)var45)) : 0.0F;
            boolean var48 = var21 && progActive && Ui.inside(var17, var19, progX - 2.0F, progY - 4.0F, progW + 4.0F, progH + 8.0F);
            progHover = Anim.approach(progHover, var48 ? 1.0F : 0.0F, 14.0F);
            int var49 = Col.alpha(var14 ? ThemeRenderer.getTrackBg() : 822083583, var16);
            int var50 = Col.alpha(var14 ? ThemeRenderer.getAccent() : Col.lerp(var13, var12, 0.35F), var16);
            float var51 = var15 ? 0.0F : var44 * 0.5F;
            Gfx.round(var0, progX, progY, progW, var44, var51, var49);
            if (var47 > 0.005F) {
               float var22 = Math.max(var44, progW * var47);
               Gfx.round(var0, progX, progY, var22, var44, var51, var50);
               if (!var15) {
                  Gfx.circle(
                     var0, progX + var22, progY + var44 * 0.5F, (2.1F + progHover * 0.9F) * var5, Col.alpha(var14 ? ThemeRenderer.getTextPrimary() : -1, var16)
                  );
               }
            }

            float var70 = var43 + 7.5F * var5;
            float var52 = 16.0F * var5;
            float var53 = Math.min(14.0F * var5, Math.max(6.0F * var5, (var24 - var52 * 4.0F) * 0.25F));
            float var54 = var52 * 4.0F + var53 * 3.0F;
            float var55 = var1 + (var3 - var54) * 0.5F;
            boolean var56 = var9 != null && var9.playing;
            boolean var57 = AppVolume.muted();

            for (int var58 = 0; var58 < 4; var58++) {
               float var64;
               BTN_X[var58] = var64 = var55 + var58 * (var52 + var53);
               BTN_Y[var58] = var70;
               BTN_W[var58] = var52;
               BTN_H[var58] = var52;
               boolean var65 = var21 && Ui.inside(var17, var19, var64, var70, var52, var52);
               BTN_HOVER[var58] = Anim.approach(BTN_HOVER[var58], var65 ? 1.0F : 0.0F, 15.0F);
               float var66 = var15 ? 0.0F : var52 * 0.5F;
               boolean var67 = var58 == 1;
               boolean var63 = var58 == 3;
               int var62;
               if (var63 && var57) {
                  var62 = Col.alpha(Col.lerp(956255068, -41364, BTN_HOVER[var58] * 0.35F), var16);
               } else if (var67) {
                  int var61 = var14 ? Col.withAlpha(ThemeRenderer.getAccent(), 175) : Col.withAlpha(var13, 52);
                  int var60 = var14 ? ThemeRenderer.getAccent() : Col.withAlpha(var13, 110);
                  var62 = Col.alpha(Col.lerp(var61, var60, BTN_HOVER[var58]), var16);
               } else {
                  int var69 = var14 ? ThemeRenderer.getSurfaceBg() : 419430399;
                  int var71 = var14 ? ThemeRenderer.getSurfaceHoverBg() : 922736757;
                  var62 = Col.alpha(Col.lerp(var69, var71, BTN_HOVER[var58]), var16);
               }

               Gfx.round(var0, var64, var70, var52, var52, var66, var62);
               if (var63 && var57) {
                  Gfx.roundOutline(var0, var64, var70, var52, var52, var66, 0.7F, Col.alpha(-41364, var16 * 0.85F));
               } else if (BTN_HOVER[var58] > 0.08F || var67) {
                  int var73 = var14 ? ThemeRenderer.getBorderHover() : -858215352;
                  Gfx.roundOutline(
                     var0,
                     var64,
                     var70,
                     var52,
                     var52,
                     var66,
                     0.65F,
                     Col.alpha(var73, var16 * (var67 ? 0.6F + 0.4F * BTN_HOVER[var58] : BTN_HOVER[var58] * 0.85F))
                  );
               }

               String var59;
               int var72;
               if (var58 == 0) {
                  var59 = "prev";
                  var72 = Col.alpha(
                     var14
                        ? Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), BTN_HOVER[var58])
                        : Col.lerp(-2694930, -1, BTN_HOVER[var58]),
                     var16
                  );
               } else if (var58 == 1) {
                  var59 = var56 ? "pause" : "play";
                  var72 = Col.alpha(var14 ? ThemeRenderer.getOnAccentText() : -1, var16);
               } else if (var58 == 2) {
                  var59 = "next";
                  var72 = Col.alpha(
                     var14
                        ? Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), BTN_HOVER[var58])
                        : Col.lerp(-2694930, -1, BTN_HOVER[var58]),
                     var16
                  );
               } else {
                  var59 = var57 ? "mute" : "volume";
                  var72 = var57
                     ? Col.alpha(-41364, var16)
                     : Col.alpha(
                        var14
                           ? Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getAccent(), BTN_HOVER[var58])
                           : Col.lerp(-2694930, -858215352, BTN_HOVER[var58]),
                        var16
                     );
               }

               float var74 = (var67 ? 8.6F : 7.8F) * var5;
               Icons.draw(var0, var59, var64 + var52 * 0.5F, var70 + var52 * 0.5F, var74, var72);
            }

            var0.method_44380();
         }
      }
   }

   private static void drawKaraoke(
      class_332 var0, Lyrics.Line var1, int var2, long var3, String var5, float var6, float var7, float var8, float var9, float var10, int var11
   ) {
      List var16 = var1.words;
      int var17 = var16.size();
      int var18 = Math.min(var17, 64);
      if (var18 > 0) {
         if (var1 != cachedKaraokeLine || !var5.equals(cachedKaraokeFont) || Math.abs(var6 - cachedKaraokeFs) > 1.0E-4F || var17 != cachedKaraokeRawSize) {
            float var19 = Gfx.textWidth(" ", var5, var6);
            float var20 = 0.0F;

            for (int var21 = 0; var21 < var18; var21++) {
               KARAOKE_X[var21] = var20;
               KARAOKE_W[var21] = Gfx.textWidth(Lyrics.show(((Lyrics.Word)var16.get(var21)).text), var5, var6);
               var20 += KARAOKE_W[var21] + var19;
            }

            float var38 = var20 - var19;
            boolean var22 = Fonts.isRtl(var1.text);
            if (var22) {
               for (int var23 = 0; var23 < var18; var23++) {
                  KARAOKE_X[var23] = var38 - KARAOKE_X[var23] - KARAOKE_W[var23];
               }
            }

            cachedKaraokeLine = var1;
            cachedKaraokeFont = var5;
            cachedKaraokeFs = var6;
            cachedKaraokeCount = var18;
            cachedKaraokeRawSize = var17;
            cachedKaraokeTotalW = var38;
            cachedKaraokeRtl = var22;
         }

         float var36 = cachedKaraokeTotalW;
         boolean var37 = cachedKaraokeRtl;
         float var15 = var37 && var36 > var9 ? var36 - var9 : 0.0F;
         if (var2 >= 0 && var2 < var18 && var36 > var9) {
            float var39 = KARAOKE_X[var2] + KARAOKE_W[var2] * 0.5F - var9 * 0.55F;
            var15 = Math.max(0.0F, Math.min(var36 - var9, var39));
         }

         long var13 = lastDeltaNextLine;
         if (lastDeltaNextLine <= 300L) {
            scroll = var15;
         } else {
            float var12 = var13 < 800L ? Math.min(36.0F, 6.0F * (800.0F / Math.max(180.0F, (float)var13))) : 6.0F;
            scroll = Anim.approach(scroll, var15, var12);
         }

         float var35 = var7 - scroll;
         boolean var40 = ThemeRenderer.isGlassTheme();
         if (var2 >= 0 && var2 < var18) {
            float var28 = 2.4F;
            float var29 = KARAOKE_X[var2] - var28;
            float var30 = KARAOKE_W[var2] + var28 * 2.0F;
            long var31 = var13;
            long var24;
            long var26;
            if (var2 + 1 < var18 && (var26 = ((Lyrics.Word)var16.get(var2 + 1)).start) > (var24 = ((Lyrics.Word)var16.get(var2)).start)) {
               var31 = Math.min(var31, var26 - var24);
            }

            if (!(hlW <= 0.0F) && var31 > 180L) {
               float var33 = var31 < 800L ? Math.min(48.0F, 16.0F * (800.0F / Math.max(180.0F, (float)var31))) : 16.0F;
               hlX = Anim.approach(hlX, var29, var33);
               hlW = Anim.approach(hlW, var30, var33);
            } else {
               hlX = var29;
               hlW = var30;
            }

            float var45 = var6 + 2.8F;
            float var41 = ConfigManager.get().hudRound ? 4.0F : 0.0F;
            if (var40) {
               if (Gfx.isUltraPerf()) {
                  Gfx.round(var0, var35 + hlX, var8 - 1.4F, hlW, var45, var41, Col.alpha(ThemeRenderer.getSurfaceHoverBg(), var10));
                  Gfx.roundOutline(var0, var35 + hlX, var8 - 1.4F, hlW, var45, var41, 0.7F, Col.alpha(ThemeRenderer.getReGlassCardRimTL(true), var10));
               } else {
                  Gfx.roundGradient(
                     var0,
                     var35 + hlX,
                     var8 - 1.4F,
                     hlW,
                     var45,
                     var41,
                     Col.alpha(ThemeRenderer.getSurfaceHoverBg(), var10),
                     Col.alpha(ThemeRenderer.getSurfaceBg(), var10)
                  );
                  Gfx.roundOutlineSpecular(
                     var0,
                     var35 + hlX,
                     var8 - 1.4F,
                     hlW,
                     var45,
                     var41,
                     0.85F,
                     Col.alpha(ThemeRenderer.getReGlassCardRimTL(true), var10),
                     Col.alpha(ThemeRenderer.getReGlassCardRimTR(true), var10),
                     Col.alpha(ThemeRenderer.getReGlassRimBL(), var10),
                     Col.alpha(ThemeRenderer.getReGlassRimBR(), var10)
                  );
               }
            } else {
               Gfx.round(var0, var35 + hlX, var8 - 1.3F, hlW, var45, ConfigManager.get().hudRound ? 3.0F : 0.0F, Col.alpha(var11, var10 * 0.95F));
            }
         }

         int var42 = var40 ? Col.alpha(ThemeRenderer.getTextMuted(), 0.68F) : -4607018;
         int var43 = Col.alpha(var40 ? ThemeRenderer.getTextPrimary() : -1, var10);
         int var25 = Col.alpha(var42, var10);

         for (int var44 = 0; var44 < var18; var44++) {
            Gfx.text(var0, Lyrics.show(((Lyrics.Word)var16.get(var44)).text), var5, var35 + KARAOKE_X[var44], var8, var6, var44 <= var2 ? var43 : var25);
         }
      }
   }

   private static String currentClockStr() {
      LocalTime var0 = LocalTime.now();
      int var1 = var0.getHour();
      int var2 = var0.getMinute();
      int var3 = var1 * 60 + var2;
      if (var3 != cachedMinute) {
         cachedMinute = var3;
         cachedClockStr = (var1 < 10 ? "0" : "") + var1 + ":" + (var2 < 10 ? "0" : "") + var2;
      }

      return cachedClockStr;
   }

   private static void drawChips(class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, String var7, float var8) {
      if (!(var8 < 0.02F)) {
         class_310 var13 = class_310.method_1551();
         float var14 = var5 * 0.82F;
         float var15 = var3 + (var5 - var14) * 0.5F;
         float var16 = var15 + (var14 - var6) * 0.5F - 0.3F;
         if (var1.clock) {
            String var17 = currentClockStr();
            if (!var17.equals(cachedClockWidthStr) || !var7.equals(cachedClockWidthFont) || Math.abs(var6 - cachedClockWidthFs) > 1.0E-4F) {
               cachedClockWidthStr = var17;
               cachedClockWidthFont = var7;
               cachedClockWidthFs = var6;
               cachedClockWidthVal = Gfx.textWidth(var17, var7, var6);
            }

            float var10 = cachedClockWidthVal + 10.0F;
            float var9 = var2 - var10 - 6.0F;
            Gfx.text(var0, var17, var7, var9 + 5.6F, var16 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.55F));
            Gfx.text(var0, var17, var7, var9 + 5.0F, var16, var6, Col.alpha(-1514251, var8));
         }

         float var29 = var2 + var4 + 10.0F;
         if (var1.ping && var13.method_1562() != null && var13.field_1724 != null) {
            int var12 = LivePing.get(var13);
            int var11 = var12 <= 0 ? 0 : (var12 < 60 ? 4 : (var12 < 120 ? 3 : (var12 < 250 ? 2 : 1)));
            float var19 = var6 / 8.0F;
            float var27 = var16 + var6 * 0.5F;
            float var26 = 3.0F * var19;
            float var20 = var29 + 3.5F * var19;
            float var21 = var27 + 0.5F * var19;

            for (int var18 = 0; var18 < 9; var18++) {
               PING_X[var18] = var20 + PING_COS[var18] * var26;
               PING_Y[var18] = var21 + PING_SIN[var18] * var26;
            }

            for (int var30 = 0; var30 < 8; var30++) {
               Gfx.line(var0, PING_X[var30], PING_Y[var30], PING_X[var30 + 1], PING_Y[var30 + 1], 1.1F * var19, Col.alpha(-6450248, var8 * 0.9F));
            }

            if (var12 != cachedPing) {
               cachedPing = var12;
               cachedPingStr = Integer.toString(var12);
            }

            float var22 = var29 + 9.0F * var19;
            Gfx.text(var0, cachedPingStr, var7, var22 + 0.6F, var16 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.55F));
            Gfx.text(var0, cachedPingStr, var7, var22, var16, var6, Col.alpha(-1, var8 * 0.95F));
            if (!cachedPingStr.equals(cachedPingWidthStr) || !var7.equals(cachedPingWidthFont) || Math.abs(var6 - cachedPingWidthFs) > 1.0E-4F) {
               cachedPingWidthStr = cachedPingStr;
               cachedPingWidthFont = var7;
               cachedPingWidthFs = var6;
               cachedPingWidthVal = Gfx.textWidth(cachedPingStr, var7, var6);
            }

            float var23 = var22 + cachedPingWidthVal + 5.0F * var19;

            for (int var24 = 0; var24 < 4; var24++) {
               float var25 = (2 + var24 * 2) * var19;
               Gfx.rect(
                  var0, var23 + var24 * 3.0F * var19, var27 + 4.0F * var19 - var25, 2.0F * var19, var25, Col.alpha(-1, var8 * (var24 < var11 ? 0.95F : 0.22F))
               );
            }

            var29 = var23 + 16.0F * var19;
         }

         if (var1.fps) {
            int var28 = var13.method_47599();
            if (var28 != cachedFps) {
               cachedFps = var28;
               cachedFpsStr = var28 + " fps";
            }

            Gfx.text(var0, cachedFpsStr, var7, var29 + 0.6F, var16 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.5F));
            Gfx.text(var0, cachedFpsStr, var7, var29, var16, var6, Col.alpha(-6450248, var8 * 0.85F));
         }
      }
   }

   static {
      for (int var0 = 0; var0 < 9; var0++) {
         double var1 = Math.PI + var0 * Math.PI / 8.0;
         PING_COS[var0] = (float)Math.cos(var1);
         PING_SIN[var0] = (float)Math.sin(var1);
      }

      phase = TopBar.Phase.TITLE;
      phaseStart = System.nanoTime();
      width = 150.0F;
      swap = 1.0F;
      contentKey = "";
      lastDeltaNextLine = Long.MAX_VALUE;
      bars = new float[4];
      cachedMinute = -1;
      cachedClockStr = "00:00";
      cachedFps = -1;
      cachedFpsStr = "0 fps";
      cachedPing = -1;
      cachedPingStr = "0";
      cachedRawTitle = "";
      cachedTitleMaxW = -1.0F;
      cachedClippedTitle = "";
      cachedRawArtist = "";
      cachedArtistMaxW = -1.0F;
      cachedClippedArtist = "";
   }

   private enum Phase {
      TITLE,
      LYRICS,
      PAUSED,
      RESUMED;
   }
}
