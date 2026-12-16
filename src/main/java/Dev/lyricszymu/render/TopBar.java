package Dev.lyricszymu.render;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import Dev.lyricszymu.gui.Icons;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.Track;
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
   private static final int LG_CAPSULE_TOP = 652670207;
   private static final int LG_CAPSULE_BOT = 444453884;
   private static final int LG_RIM_TL = 1509949439;
   private static final int LG_RIM_TR = 1119545085;
   private static final int LG_RIM_BL = 618723327;
   private static final int LG_RIM_BR = 385875967;
   private static final int LG_RIM_CONN_TL = 2059069181;
   private static final int LG_RIM_CONN_TR = 1283314684;
   private static final int LG_WORD_TOP = 1191182335;
   private static final int LG_WORD_BOT = 616228605;
   private static final int LG_WORD_RIM_TL = -1996488705;
   private static final int LG_WORD_RIM_TR = 1387980541;
   private static final int LG_WORD_RIM_BL = 618723327;
   private static final int LG_WORD_RIM_BR = 352321535;
   private static final int LG_WORD_FLAT = 1090519039;
   private static final int LG_ICE_ACCENT = -8530948;
   private static final int LG_ICE_TEXT = -4528387;
   private static final int LG_WORD_UPCOMING = -656217872;
   private static final int LG_NOTCH_TOP = 1223226623;
   private static final int LG_NOTCH_BOT = 718465279;
   private static final int LG_NOTCH_RIM_SIDE = 1660944383;
   private static final int LG_NOTCH_RIM_BOT = 1220339967;
   private static final int OBSIDIAN_BG_TOP = -267645419;
   private static final int OBSIDIAN_BG_BOT = -367913438;
   private static final int OBSIDIAN_GOLD_RIM = -858215352;
   private static final int OBSIDIAN_GOLD_RIM_DIM = -1717009872;
   private static final int MUTED_RED = -41364;
   private static final int MUTED_RED_BG = 956255068;
   private static final int MAX_KARAOKE_WORDS = 64;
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
   private static TopBar.Phase phase = TopBar.Phase.TITLE;
   private static long phaseStart = System.nanoTime();
   private static float vis;
   private static float width = 150.0F;
   private static float expandT;
   private static boolean chatHovered;
   private static boolean touchExpanded;
   private static boolean wasCursorInside;
   private static volatile boolean chatHookVerified;
   private static float hlX;
   private static float hlW;
   private static float scroll;
   private static float swap = 1.0F;
   private static String contentKey = "";
   private static long lastDeltaNextLine = Long.MAX_VALUE;
   private static float spin;
   private static final float[] bars = new float[4];
   private static int cachedMinute = -1;
   private static String cachedClockStr = "00:00";
   private static int cachedFps = -1;
   private static String cachedFpsStr = "0 fps";
   private static int cachedPing = -1;
   private static String cachedPingStr = "0";
   private static String cachedRawTitle = "";
   private static float cachedTitleMaxW = -1.0F;
   private static String cachedClippedTitle = "";
   private static String cachedRawArtist = "";
   private static float cachedArtistMaxW = -1.0F;
   private static String cachedClippedArtist = "";
   public static float lastX;
   public static float lastY;
   public static float lastW;
   public static float lastH;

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
         int var8 = ThemeRenderer.isLiquidGlass() ? -8530948 : -10496;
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
      if (var3.enabled && var3.showTopBar && !Hud.hideForScreenshot) {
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
      if (var4.enabled && var4.showTopBar && !(vis < 0.05F) && !(lastW <= 1.0F) && !(lastH <= 1.0F)) {
         if (!Ui.inside(var0, var2, lastX - 3.0F, Math.max(0.0F, lastY - 2.0F), lastW + 6.0F, lastH + 5.0F)) {
            touchExpanded = false;
            return false;
         }

         if (expandT > 0.25F) {
            for (int var5 = 0; var5 < 4; var5++) {
               if (BTN_W[var5] > 0.0F && Ui.inside(var0, var2, BTN_X[var5], BTN_Y[var5], BTN_W[var5], BTN_H[var5])) {
                  MediaManager var6 = MediaManager.get();
                  if (var5 == 0) {
                     var6.previous();
                     UiSounds.play(UiSounds.CLICK, 0.95F);
                  } else if (var5 == 1) {
                     var6.playPause();
                     UiSounds.play(UiSounds.CLICK, 1.15F);
                  } else if (var5 == 2) {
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
               Track var8 = MediaManager.get().track();
               if (var8 != null && var8.durationMs > 0L) {
                  double var9 = Math.max(0.0, Math.min(1.0, (var0 - progX) / progW));
                  MediaManager.get().seek((long)(var9 * var8.durationMs));
                  UiSounds.play(UiSounds.SLIDER, 1.05F);
               }

               return true;
            }
         }

         touchExpanded = true;
         return true;
      } else {
         touchExpanded = false;
         return false;
      }
   }

   private static void renderInternal(class_332 var0, boolean var1, boolean var2, double var3, double var5) {
      Anim.frame();
      LZConfig var7 = ConfigManager.get();
      MediaManager var8 = MediaManager.get();
      Track var9 = var8.track();
      Lyrics var10 = var8.lyrics();
      long var11 = var8.position();
      boolean var13 = var8.isBuffering();
      boolean var14 = var8.isPlaybackReady();
      if (phase == TopBar.Phase.TITLE && phaseAge() > 3.2F && var10 != null && var14 && !var13) {
         phase = TopBar.Phase.LYRICS;
      }

      if (phase == TopBar.Phase.RESUMED && phaseAge() > 1.3F) {
         setPhase(var10 != null && var14 && !var13 ? TopBar.Phase.LYRICS : TopBar.Phase.TITLE);
      }

      if (var9 != null && var9.playing && phase == TopBar.Phase.PAUSED) {
         setPhase(TopBar.Phase.RESUMED);
      }

      boolean var15 = var7.topBarStyle == LZConfig.TopBarStyle.SIMPLE;
      boolean var16 = var9 != null || var13 || var1 || var2 && (!var7.showOnlyWhenPlaying || var9 != null);
      if (!var13 && var9 != null && !var9.playing && var7.hideWhenStopped && phase == TopBar.Phase.PAUSED && phaseAge() > 3.0F && !var2) {
         var16 = false;
      }

      if (!var7.showOnlyWhenPlaying && !var1) {
         var16 = true;
      }

      vis = Anim.approach(vis, var16 ? 1.0F : 0.0F, var16 ? 7.0F : 5.0F);
      if (vis < 0.01F) {
         chatHovered = false;
         expandT = 0.0F;
      } else {
         if (var2 && lastW > 1.0F && lastH > 1.0F) {
            boolean var17 = Ui.inside(var3, var5, lastX - 3.0F, Math.max(0.0F, lastY - 2.0F), lastW + 6.0F, lastH + 5.0F);
            if (wasCursorInside && !var17) {
               touchExpanded = false;
            }

            wasCursorInside = var17;
            chatHovered = var17 || touchExpanded;
         } else {
            chatHovered = false;
            touchExpanded = false;
            wasCursorInside = false;
         }

         expandT = Anim.approach(expandT, chatHovered ? 1.0F : 0.0F, chatHovered ? 11.5F : 9.0F);
         float var80 = Anim.easeOutCubic(expandT);
         float var18 = !var13 && var9 != null && !var9.playing && var7.dimWhenIdle && phase == TopBar.Phase.PAUSED && phaseAge() > 2.0F && !chatHovered
            ? 0.6F
            : 1.0F;
         if (!var1 && !chatHovered) {
            var18 *= 0.25F + 0.75F * Hud.focusA;
         }

         float var19 = var7.topBarScale;
         float var20 = 18.0F * var19;
         boolean var21 = !var7.hudRound;
         boolean var22 = var7.topBarShape == LZConfig.TopBarShape.NOTCH;
         String var23 = var21 ? "minecraft" : (var7.font != null && !var7.font.isEmpty() ? var7.font : var7.topBarFont);
         float var24 = (var23.equals("minecraft") ? 9.0F : 8.6F) * var19;
         float var25 = var23.equals("minecraft") ? (var20 - var24 * 0.78F) * 0.5F + 0.5F * var19 : (var20 - var24) * 0.5F - 0.3F * var19;
         int var26 = var0.method_51421();
         int var27 = var0.method_51443();
         if (!var7.lyricsOn && !var1 && !var2) {
            vis = 1.0F;
            float var81 = var7.topBarX * var26;
            float var82 = var22 ? 0.0F : Math.max(1.0F, Math.min(var27 - var20 - 1.0F, var7.topBarY * var27));
            drawChips(var0, var7, var81, var82, 0.0F, var20, var24, var23, Hud.focusA);
         } else {
            Lyrics.Line var28 = null;
            Lyrics.Line var29 = null;
            int var30 = -1;
            if (var10 != null && var11 >= 0L) {
               int var31 = var10.indexOfLastStartedBefore(var11);
               if (var31 >= 0) {
                  Lyrics.Line var32 = var10.lines.get(var31);
                  if (var11 <= var32.end || var11 - var32.end < 2500L) {
                     var28 = var32;
                     if (var31 + 1 < var10.lines.size()) {
                        var29 = var10.lines.get(var31 + 1);
                     }
                  }
               }

               if (var28 != null) {
                  var30 = var28.wordAt(var11);
               }
            }

            long var83 = Long.MAX_VALUE;
            if (var28 != null) {
               if (var29 != null && var29.start > var28.start) {
                  var83 = var29.start - var28.start;
               } else if (var28.end > var28.start) {
                  var83 = var28.end - var28.start;
               }
            }

            lastDeltaNextLine = var83;
            String var33 = var9 != null && var9.sourceApp != null && !var9.sourceApp.isEmpty() ? var9.sourceApp : var8.connectingSource();
            String var34 = var9 != null && var9.title != null && !var9.title.isEmpty()
               ? var9.title
               : class_1074.method_4662("lyricszymu.topbar.preview_title", new Object[0]);
            String var35 = var9 != null && var9.artist != null && !var9.artist.isEmpty()
               ? var9.artist
               : class_1074.method_4662("lyricszymu.topbar.no_artist", new Object[0]);
            boolean var36 = !var15 && phase == TopBar.Phase.LYRICS && var28 != null && var14 && !var13;
            boolean var37 = var36 && var83 < 800L;
            String var38 = null;
            if (var13 && !var36) {
               var38 = var9 == null ? "Connecting " + var33 + "..." : "Buffering " + var33;
            } else if (phase == TopBar.Phase.PAUSED) {
               var38 = class_1074.method_4662("lyricszymu.topbar.paused", new Object[0]);
            } else if (phase == TopBar.Phase.RESUMED) {
               var38 = class_1074.method_4662("lyricszymu.topbar.resumed", new Object[0]);
            }

            String var39 = var36
               ? "L" + var28.index
               : (var13 ? "B" + var33 + (var9 != null ? var9.title : "") : (var38 != null ? "S" + phase.name() : "T" + var34));
            if (!var39.equals(contentKey)) {
               contentKey = var39;
               swap = var37 && var83 <= 320L ? 1.0F : (var37 ? 0.35F : 0.0F);
               if (var36) {
                  scroll = 0.0F;
               }
            }

            if (var37 && var83 <= 320L) {
               swap = 1.0F;
            } else {
               float var40 = var37 ? Math.min(48.0F, 9.0F * (800.0F / Math.max(150.0F, (float)var83))) : 9.0F;
               swap = Anim.approach(swap, 1.0F, var40);
            }

            String var84 = var36
               ? var28.text
               : (var13 ? (var9 == null ? var38 : var38 + "  \u00b7  " + var34) : (var38 != null ? var38 + "  \u00b7  " + var34 : var34));
            float var41 = Gfx.textWidth(var84, var23, var24);
            float var42 = var22 ? 3.5F * var19 : 0.0F;
            float var43 = var20 + var42;
            float var44 = 14.0F * var19;
            float var45 = (var22 ? 9.5F : 7.0F) * var19;
            float var46 = Math.min(330.0F * var19, var26 * 0.62F);
            float var47 = Math.max(150.0F * var19, var43 + Math.min(var41, var46) + var44 + var45 * 2.0F);
            float var48 = var37 ? Math.min(32.0F, 8.0F * (800.0F / Math.max(200.0F, (float)var83))) : 8.0F;
            width = Anim.approach(width, var47, var48);
            float var49 = Math.min(var26 - 12.0F, Math.max(width, 212.0F * var19));
            float var50 = width + (var49 - width) * var80;
            float var51 = var20 + 54.0F * var19 * var80;
            float var52 = var7.topBarX * var26 - var50 * 0.5F;
            float var53 = var22 ? 6.0F : 2.0F;
            var52 = Math.max(var53, Math.min(var26 - var50 - var53, var52));
            float var54;
            if (var22) {
               var54 = 0.0F;
            } else {
               var54 = var7.topBarY * var27 + (1.0F - Anim.easeOutCubic(vis)) * -10.0F;
               var54 = Math.max(1.0F, Math.min(var27 - var51 - 1.0F, var54));
            }

            lastX = var52;
            lastY = var54;
            lastW = var50;
            lastH = var51;
            float var55 = Anim.easeOutCubic(vis) * var18;
            Themes.Theme var56 = Themes.current();
            int var57 = Themes.accent();
            int var58 = "Spotify".equals(var33)
               ? -14756000
               : ("YT Music".equals(var33) ? -65485 : (!"YouTube".equals(var33) && !"Browser".equals(var33) ? var57 : -45499));
            boolean var59 = ThemeRenderer.isLiquidGlass();
            drawChips(var0, var7, var52, var54, var50, var20, var24, var23, var55 * (1.0F - var80 * 0.85F));
            float var60;
            if (var22) {
               var60 = var21 ? 0.0F : Math.min(var51 * 0.56F, (10.5F + 3.0F * var80) * var19);
               drawNotchShell(var0, var7, var52, var50, var51, var60, var19, var59, var13, var55);
            } else {
               float var61 = var21 ? 0.0F : var20 * 0.5F;
               float var62 = var21 ? 0.0F : Math.min(var51 * 0.5F, 12.5F * var19);
               var60 = var61 + (var62 - var61) * var80;
               drawIslandShell(var0, var7, var52, var54, var50, var51, var60, var19, var59, var13, var55);
            }

            if (Hud.beat > 0.05F && var7.beatGlow && !var22) {
               Gfx.glow(var0, var52, var54, var50, var51, var60, 3.0F * var19, Col.alpha(var59 ? -8530948 : var57, var55 * (var59 ? 0.2F : 0.35F) * Hud.beat));
            }

            float var87 = var52 + var20 * 0.5F + (var22 ? 3.2F : 1.0F) * var19;
            float var88 = var54 + var20 * 0.5F;
            float var63 = var20 * 0.34F;
            if (var13) {
               float var64 = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 5.2);
               drawConnectingRing(var0, var87, var88, var63 * 1.18F, var58, var55);
               boolean var65 = "YT Music".equals(var33);
               boolean var66 = "YouTube".equals(var33) || "Browser".equals(var33);
               float var67 = var63 * (0.88F + 0.1F * var64);
               float var68 = Gfx.scale();
               int var69 = Math.max(1, Math.round(var67 * 2.0F * var68));
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var87, var88);
               var0.method_51448().scale(1.0F / var68, 1.0F / var68);
               var0.method_25293(
                  class_10799.field_56883,
                  var65 ? YTMUSIC : (var66 ? YOUTUBE : SPOTIFY),
                  -var69 / 2,
                  -var69 / 2,
                  0.0F,
                  0.0F,
                  var69,
                  var69,
                  128,
                  128,
                  128,
                  128,
                  Col.alpha(-1, var55)
               );
               var0.method_51448().popMatrix();
            } else if (phase == TopBar.Phase.PAUSED && !var2) {
               Gfx.circle(var0, var87, var88, var63, Col.alpha(-1514251, var55));
               Gfx.rect(var0, var87 - var63 * 0.42F, var88 - var63 * 0.45F, var63 * 0.28F, var63 * 0.9F, Col.alpha(-15330527, var55));
               Gfx.rect(var0, var87 + var63 * 0.14F, var88 - var63 * 0.45F, var63 * 0.28F, var63 * 0.9F, Col.alpha(-15330527, var55));
            } else if ((var36 || var80 > 0.1F) && CoverArt.ready()) {
               CoverArt.drawRound(var0, var87, var88, var63 * 1.15F, var55);
            } else if (var36) {
               float var89 = Anim.dt();
               float var92 = var9 != null && var9.playing ? 2.4F : 0.0F;
               Gfx.circle(var0, var87, var88, var63, Col.alpha(Col.lerp(var59 ? -8530948 : var57, -1, 0.25F), var55));
               Gfx.circle(var0, var87, var88, var63 * 0.72F, Col.alpha(-14015680, var55));
               float var95 = (float)Math.cos(spin += var89 * var92) * var63 * 0.45F;
               float var98 = (float)Math.sin(spin) * var63 * 0.45F;
               Gfx.circle(var0, var87 + var95, var88 + var98, var63 * 0.16F, Col.alpha(-1862270977, var55));
               Gfx.circle(var0, var87, var88, var63 * 0.22F, Col.alpha(var59 ? -8530948 : var57, var55));
            } else {
               float var90 = Anim.easeOutBack(Math.min(1.0F, phaseAge() * 3.0F));
               float var93 = var63 * (0.6F + 0.4F * var90);
               boolean var96 = !"Spotify".equals(var33);
               float var99 = Gfx.scale();
               int var101 = Math.max(1, Math.round(var93 * 2.15F * var99));
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var87, var88);
               var0.method_51448().scale(1.0F / var99, 1.0F / var99);
               var0.method_25293(
                  class_10799.field_56883,
                  "YT Music".equals(var33) ? YTMUSIC : (var96 ? YOUTUBE : SPOTIFY),
                  -var101 / 2,
                  -var101 / 2,
                  0.0F,
                  0.0F,
                  var101,
                  var101,
                  128,
                  128,
                  128,
                  128,
                  Col.alpha(-1, var55)
               );
               var0.method_51448().popMatrix();
            }

            float var91 = var52 + var43 + 2.0F * var19;
            float var94 = var50 - var43 - var44 - var45 - 3.0F * var19;
            int var97 = (int)Math.floor(var91);
            int var100 = (int)Math.floor(var54);
            int var102 = (int)Math.ceil(var91 + var94);
            int var103 = (int)Math.ceil(var54 + var20);
            if (var94 > 4.0F && var102 > var97 && var103 > var100) {
               var0.method_44379(var97, var100, var102, var103);
               float var70 = (1.0F - Anim.easeOutCubic(swap)) * 6.0F * var19;
               float var71 = var55 * Anim.easeOutCubic(swap);
               if (var36) {
                  drawKaraoke(var0, var28, var30, var11, var23, var24, var91, var54 + var25 + var70, var94, var71, var57);
               } else {
                  float var72 = var54 + var25 + var70;
                  int var73 = var59 ? -4528387 : -10496;
                  if (var13) {
                     if (var9 == null) {
                        Gfx.text(var0, Gfx.ellipsize(var84, var23, var24, var94), var23, var91, var72, var24, Col.alpha(var73, var71));
                     } else {
                        float var74 = Gfx.text(var0, Gfx.ellipsize(var38, var23, var24, var94), var23, var91, var72, var24, Col.alpha(var73, var71));
                        if (var74 < var94) {
                           Gfx.text(
                              var0,
                              Gfx.ellipsize("  \u00b7  " + var34, var23, var24, var94 - var74),
                              var23,
                              var91 + var74,
                              var72,
                              var24,
                              Col.alpha(-1, var71 * 0.9F)
                           );
                        }
                     }
                  } else if (var38 != null) {
                     Gfx.text(var0, Gfx.ellipsize(var84, var23, var24, var94), var23, var91, var72, var24, Col.alpha(-1514251, var71));
                  } else {
                     String var107 = Gfx.ellipsize(var34, var23, var24, var94);
                     float var75 = Gfx.text(var0, var107, var23, var91, var72, var24, Col.alpha(-1, var71));
                     if (!var35.isEmpty() && var75 + 14.0F < var94) {
                        Gfx.text(
                           var0,
                           Gfx.ellipsize("  \u00b7  " + var35, var23, var24, var94 - var75),
                           var23,
                           var91 + var75,
                           var72,
                           var24,
                           Col.alpha(var59 ? -656217872 : -6646859, var71)
                        );
                     }
                  }
               }

               var0.method_44380();
            }

            float var104 = var52 + var50 - var44 - var45 + 3.0F * var19;
            float var105 = var54 + var20 * 0.5F;
            double var106 = Anim.seconds();
            int var108 = var59 ? -8530948 : var57;
            int var109 = var59 ? -4528387 : -10496;

            for (int var76 = 0; var76 < bars.length; var76++) {
               float var77 = var13
                  ? 0.25F + 0.55F * (float)(0.5 + 0.5 * Math.sin(var106 * 6.5 - var76 * 0.95))
                  : (
                     var14
                        ? 0.25F + 0.35F * (float)Math.abs(Math.sin(var106 * (3.1 + var76 * 1.7) + var76)) + 0.45F * Hud.beat * (var76 % 2 == 0 ? 1.0F : 0.7F)
                        : 0.18F
                  );
               bars[var76] = Anim.approach(bars[var76], Math.min(1.0F, var77), 14.0F);
               float var78 = Math.max(1.5F * var19, bars[var76] * var20 * 0.5F);
               int var79 = var13 ? Col.lerp(var109, var58, var76 / 3.0F) : Col.lerp(var59 ? -1 : var56.b(), var108, var76 / 3.0F);
               Gfx.round(var0, var104 + var76 * 3.0F * var19, var105 - var78 * 0.5F, 1.8F * var19, var78, 0.9F * var19, Col.alpha(var79, var55));
            }

            if (var80 > 0.03F) {
               float var110 = var55 * var80;
               renderExpandedPanel(
                  var0,
                  var52,
                  var54 + var20,
                  var50,
                  var51 - var20,
                  var19,
                  var23,
                  var34,
                  var35,
                  var9,
                  var11,
                  var58,
                  var57,
                  var59,
                  var21,
                  var110,
                  var3,
                  var5,
                  var2
               );
            } else {
               progActive = false;

               for (int var111 = 0; var111 < 4; var111++) {
                  BTN_W[var111] = 0.0F;
                  BTN_HOVER[var111] = Anim.approach(BTN_HOVER[var111], 0.0F, 12.0F);
               }

               progHover = Anim.approach(progHover, 0.0F, 12.0F);
            }
         }
      }
   }

   private static void drawIslandShell(
      class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9, float var10
   ) {
      if (var8) {
         int var11 = var1.barColor != 0 ? Col.withAlpha(Col.brighten(var1.barColor, 0.28F), 38) : 652670207;
         int var12 = var1.barColor != 0 ? Col.withAlpha(var1.barColor, 26) : 444453884;
         if (var6 < 0.4F) {
            Gfx.gradientV(var0, var2, var3, var4, var5, Col.alpha(var11, var10), Col.alpha(var12, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, 0.0F, 1.0F, Col.alpha(var9 ? 2059069181 : 1509949439, var10));
         } else if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(var11, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.9F, Col.alpha(var9 ? 2059069181 : 1509949439, var10));
         } else {
            Gfx.roundGradient(var0, var2, var3, var4, var5, var6, Col.alpha(var11, var10), Col.alpha(var12, var10));
            float var13 = Math.max(3.0F * var7, var5 * 0.42F);
            if (var4 > 12.0F) {
               Gfx.roundGradient(var0, var2 + 1.0F, var3 + 0.8F, var4 - 2.0F, var13, Math.max(2.0F, var6 - 1.0F), Col.alpha(822083583, var10), 16777215);
            }

            Gfx.roundOutlineSpecular(
               var0,
               var2,
               var3,
               var4,
               var5,
               var6,
               1.0F,
               Col.alpha(var9 ? 2059069181 : 1509949439, var10),
               Col.alpha(var9 ? 1283314684 : 1119545085, var10),
               Col.alpha(618723327, var10),
               Col.alpha(385875967, var10)
            );
         }
      } else {
         int var14 = var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.78F), 240) : -267645419;
         if (var6 < 0.4F) {
            Gfx.rect(var0, var2, var3, var4, var5, Col.alpha(var14, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, 0.0F, 0.7F, Col.alpha(var9 ? -10496 : -858215352, var10));
         } else {
            Gfx.shadow(var0, var2, var3, var4, var5, var6, 5.0F * var7, Col.alpha(-16777216, var10 * 0.5F));
            Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(var14, var10));
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.65F, Col.alpha(var9 ? -10496 : -858215352, var10 * (var9 ? 0.7F : 0.95F)));
         }
      }
   }

   private static void drawNotchShell(
      class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, boolean var7, boolean var8, float var9
   ) {
      float var10 = Gfx.scale();
      int var11 = Math.round(var2 * var10);
      byte var12 = 0;
      int var13 = Math.round((var2 + var3) * var10);
      int var14 = Math.round(var4 * var10);
      int var15 = var13 - var11;
      int var16 = var14 - var12;
      if (var15 > 4 && var16 > 3) {
         int var17 = var5 < 0.4F ? 0 : Math.max(2, Math.min(Math.round(var5 * var10), Math.min(var15 / 2 - 1, var16 - 2)));
         int var18 = Math.max(2, Math.min(Math.round(3.6F * var6 * var10), Math.min(var11, Math.max(0, Math.round(var0.method_51421() * var10) - var13))));
         var18 = Math.min(var18, Math.max(2, var16 - var17));
         int var19;
         int var20;
         int var21;
         int var22;
         if (var7) {
            var19 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.brighten(var1.barColor, 0.25F), 58) : 1223226623, var9);
            var20 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(var1.barColor, 42) : 718465279, var9);
            var21 = Col.alpha(var8 ? 2059069181 : 1660944383, var9);
            var22 = Col.alpha(var8 ? 1283314684 : 1220339967, var9);
         } else {
            var19 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.8F), 242) : -267645419, var9);
            var20 = Col.alpha(var1.barColor != 0 ? Col.withAlpha(Col.darken(var1.barColor, 0.72F), 238) : -367913438, var9);
            var21 = Col.alpha(var8 ? -10496 : -858215352, var9);
            var22 = Col.alpha(var8 ? -10496 : -1717009872, var9);
         }

         int var23 = Math.max(1, Math.round(0.85F * var10));
         int var24 = var14 - var17;
         var0.method_51448().pushMatrix();
         var0.method_51448().scale(1.0F / var10, 1.0F / var10);
         if (var18 >= 2) {
            for (int var25 = 0; var25 < var18; var25++) {
               double var26 = (double)(var18 - var25) / var18;
               int var28 = Math.max(1, (int)Math.round(var18 * (1.0 - Math.sqrt(Math.max(0.0, 1.0 - var26 * var26)))));
               var0.method_25294(var11 - var28, var25, var11, var25 + 1, var19);
               var0.method_25294(var13, var25, var13 + var28, var25 + 1, var19);
               if (var25 > 0) {
                  var0.method_25294(var11 - var28 - var23, var25, var11 - var28, var25 + 1, var21);
                  var0.method_25294(var13 + var28, var25, var13 + var28 + var23, var25 + 1, var21);
               }
            }
         }

         int var37 = Col.lerp(var19, var20, (float)Math.max(0, var24) / var16);
         if (var24 > var12) {
            var0.method_25296(var11, var12, var13, var24, var19, var37);
         }

         for (int var38 = 0; var38 < var17; var38++) {
            double var27 = (var38 + 0.5) / var17;
            int var29 = Math.max(0, var17 - (int)Math.round(var17 * Math.sqrt(Math.max(0.0, 1.0 - var27 * var27))));
            int var30 = var24 + var38;
            int var31 = Col.lerp(var19, var20, (float)var30 / var16);
            var0.method_25294(var11 + var29, var30, var13 - var29, var30 + 1, var31);
         }

         if (var24 > var12) {
            var0.method_25294(var11, var12, var11 + var23, var24, var21);
            var0.method_25294(var13 - var23, var12, var13, var24, var21);
         }

         if (var17 > 0) {
            for (int var39 = 0; var39 < var17; var39++) {
               double var40 = (var39 + 0.5) / var17;
               double var41 = (var39 + 1.5) / var17;
               int var42 = Math.max(0, var17 - (int)Math.round(var17 * Math.sqrt(Math.max(0.0, 1.0 - var40 * var40))));
               int var32 = var39 + 1 >= var17 ? var17 : Math.max(0, var17 - (int)Math.round(var17 * Math.sqrt(Math.max(0.0, 1.0 - var41 * var41))));
               int var33 = Math.max(var23, var32 - var42);
               int var34 = var24 + var39;
               int var35 = Col.lerp(var21, var22, (float)(var39 + 1) / var17);
               var0.method_25294(var11 + var42, var34, Math.min(var13, var11 + var42 + var33), var34 + 1, var35);
               var0.method_25294(Math.max(var11, var13 - var42 - var33), var34, var13 - var42, var34 + 1, var35);
            }
         }

         var0.method_25294(var11 + var17, var14 - var23, var13 - var17, var14, var22);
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
         float var22 = 9.0F * var5;
         float var23 = Math.max(20.0F, var3 - var22 * 2.0F);
         int var24 = (int)Math.floor(var1 + 2.0F);
         int var25 = (int)Math.floor(var2);
         int var26 = (int)Math.ceil(var1 + var3 - 2.0F);
         int var27 = (int)Math.ceil(var2 + var4 - 1.0F);
         if (var26 > var24 && var27 > var25) {
            var0.method_44379(var24, var25, var26, var27);
            int var28 = var14 ? 654311423 : 822073461;
            Gfx.rect(var0, var1 + var22, var2 + 0.5F, var23, Math.max(0.6F, 0.7F * var5), Col.alpha(var28, var16));
            float var29 = 7.6F * var5;
            float var30 = 6.0F * var5;
            if (!var7.equals(cachedRawTitle) || Math.abs(var23 - cachedTitleMaxW) > 0.5F) {
               cachedRawTitle = var7;
               cachedTitleMaxW = var23;
               cachedClippedTitle = Gfx.ellipsize(var7, Ui.FB, var29, var23);
            }

            if (!var8.equals(cachedRawArtist) || Math.abs(var23 - cachedArtistMaxW) > 0.5F) {
               cachedRawArtist = var8;
               cachedArtistMaxW = var23;
               cachedClippedArtist = Gfx.ellipsize(var8, Ui.F, var30, var23);
            }

            float var31 = var2 + 4.5F * var5;
            float var32 = var31 + 10.0F * var5;
            Gfx.text(var0, cachedClippedTitle, Ui.FB, var1 + var22, var31, var29, Col.alpha(-1, var16));
            Gfx.text(var0, cachedClippedArtist, Ui.F, var1 + var22, var32, var30, Col.alpha(var14 ? -925045761 : -5195063, var16));
            float var33 = var32 + 10.5F * var5;
            float var34 = (2.4F + progHover * 1.1F) * var5;
            progX = var1 + var22;
            progY = var33;
            progW = var23;
            progH = var34;
            long var35 = var9 != null ? var9.durationMs : 0L;
            progActive = var35 > 0L;
            float var37 = var35 > 0L ? Math.max(0.0F, Math.min(1.0F, (float)var10 / (float)var35)) : 0.0F;
            boolean var38 = var21 && progActive && Ui.inside(var17, var19, progX - 2.0F, progY - 4.0F, progW + 4.0F, progH + 8.0F);
            progHover = Anim.approach(progHover, var38 ? 1.0F : 0.0F, 14.0F);
            int var39 = Col.alpha(var14 ? 754974719 : 822083583, var16);
            int var40 = Col.alpha(var14 ? -8530948 : Col.lerp(var13, var12, 0.35F), var16);
            float var41 = var15 ? 0.0F : var34 * 0.5F;
            Gfx.round(var0, progX, progY, progW, var34, var41, var39);
            if (var37 > 0.005F) {
               float var42 = Math.max(var34, progW * var37);
               Gfx.round(var0, progX, progY, var42, var34, var41, var40);
               if (!var15) {
                  Gfx.circle(var0, progX + var42, progY + var34 * 0.5F, (2.1F + progHover * 0.9F) * var5, Col.alpha(-1, var16));
               }
            }

            float var59 = var33 + 7.5F * var5;
            float var43 = 16.0F * var5;
            float var44 = Math.min(14.0F * var5, Math.max(6.0F * var5, (var23 - var43 * 4.0F) * 0.25F));
            float var45 = var43 * 4.0F + var44 * 3.0F;
            float var46 = var1 + (var3 - var45) * 0.5F;
            boolean var47 = var9 != null && var9.playing;
            boolean var48 = AppVolume.muted();

            for (int var49 = 0; var49 < 4; var49++) {
               float var50 = var46 + var49 * (var43 + var44);
               BTN_X[var49] = var50;
               BTN_Y[var49] = var59;
               BTN_W[var49] = var43;
               BTN_H[var49] = var43;
               boolean var51 = var21 && Ui.inside(var17, var19, var50, var59, var43, var43);
               BTN_HOVER[var49] = Anim.approach(BTN_HOVER[var49], var51 ? 1.0F : 0.0F, 15.0F);
               float var52 = var15 ? 0.0F : var43 * 0.5F;
               boolean var53 = var49 == 1;
               boolean var54 = var49 == 3;
               int var55;
               if (var54 && var48) {
                  var55 = Col.alpha(Col.lerp(956255068, -41364, BTN_HOVER[var49] * 0.35F), var16);
               } else if (var53) {
                  int var56 = var14 ? 956301311 : Col.withAlpha(var13, 52);
                  int var57 = var14 ? 1560281087 : Col.withAlpha(var13, 110);
                  var55 = Col.alpha(Col.lerp(var56, var57, BTN_HOVER[var49]), var16);
               } else {
                  int var60 = var14 ? 385875967 : 419430399;
                  int var63 = var14 ? 956301311 : 922736757;
                  var55 = Col.alpha(Col.lerp(var60, var63, BTN_HOVER[var49]), var16);
               }

               Gfx.round(var0, var50, var59, var43, var43, var52, var55);
               if (var54 && var48) {
                  Gfx.roundOutline(var0, var50, var59, var43, var43, var52, 0.7F, Col.alpha(-41364, var16 * 0.85F));
               } else if (BTN_HOVER[var49] > 0.08F || var53) {
                  int var61 = var14 ? 1895825407 : -858215352;
                  Gfx.roundOutline(
                     var0,
                     var50,
                     var59,
                     var43,
                     var43,
                     var52,
                     0.65F,
                     Col.alpha(var61, var16 * (var53 ? 0.6F + 0.4F * BTN_HOVER[var49] : BTN_HOVER[var49] * 0.85F))
                  );
               }

               String var62;
               int var64;
               if (var49 == 0) {
                  var62 = "prev";
                  var64 = Col.alpha(Col.lerp(-2694930, -1, BTN_HOVER[var49]), var16);
               } else if (var49 == 1) {
                  var62 = var47 ? "pause" : "play";
                  var64 = Col.alpha(-1, var16);
               } else if (var49 == 2) {
                  var62 = "next";
                  var64 = Col.alpha(Col.lerp(-2694930, -1, BTN_HOVER[var49]), var16);
               } else {
                  var62 = var48 ? "mute" : "volume";
                  var64 = var48 ? Col.alpha(-41364, var16) : Col.alpha(Col.lerp(-2694930, var14 ? -8530948 : -858215352, BTN_HOVER[var49]), var16);
               }

               float var58 = (var53 ? 8.6F : 7.8F) * var5;
               Icons.draw(var0, var62, var50 + var43 * 0.5F, var59 + var43 * 0.5F, var58, var64);
            }

            var0.method_44380();
         }
      }
   }

   private static void drawKaraoke(
      class_332 var0, Lyrics.Line var1, int var2, long var3, String var5, float var6, float var7, float var8, float var9, float var10, int var11
   ) {
      List var12 = var1.words;
      int var13 = Math.min(var12.size(), 64);
      if (var13 > 0) {
         float var14 = Gfx.textWidth(" ", var5, var6);
         float var15 = 0.0F;

         for (int var16 = 0; var16 < var13; var16++) {
            KARAOKE_X[var16] = var15;
            KARAOKE_W[var16] = Gfx.textWidth(Lyrics.show(((Lyrics.Word)var12.get(var16)).text), var5, var6);
            var15 += KARAOKE_W[var16] + var14;
         }

         float var32 = var15 - var14;
         boolean var17 = Fonts.isRtl(var1.text);
         if (var17) {
            for (int var18 = 0; var18 < var13; var18++) {
               KARAOKE_X[var18] = var32 - KARAOKE_X[var18] - KARAOKE_W[var18];
            }
         }

         float var33 = var17 && var32 > var9 ? var32 - var9 : 0.0F;
         if (var2 >= 0 && var2 < var13 && var32 > var9) {
            float var19 = KARAOKE_X[var2] + KARAOKE_W[var2] * 0.5F - var9 * 0.55F;
            var33 = Math.max(0.0F, Math.min(var32 - var9, var19));
         }

         long var34 = lastDeltaNextLine;
         if (var34 <= 300L) {
            scroll = var33;
         } else {
            float var21 = var34 < 800L ? Math.min(36.0F, 6.0F * (800.0F / Math.max(180.0F, (float)var34))) : 6.0F;
            scroll = Anim.approach(scroll, var33, var21);
         }

         float var35 = var7 - scroll;
         boolean var22 = ThemeRenderer.isLiquidGlass();
         if (var2 >= 0 && var2 < var13) {
            float var23 = 2.4F;
            float var24 = KARAOKE_X[var2] - var23;
            float var25 = KARAOKE_W[var2] + var23 * 2.0F;
            long var26 = var34;
            if (var2 + 1 < var13) {
               long var28 = ((Lyrics.Word)var12.get(var2 + 1)).start;
               long var30 = ((Lyrics.Word)var12.get(var2)).start;
               if (var28 > var30) {
                  var26 = Math.min(var26, var28 - var30);
               }
            }

            if (!(hlW <= 0.0F) && var26 > 180L) {
               float var39 = var26 < 800L ? Math.min(48.0F, 16.0F * (800.0F / Math.max(180.0F, (float)var26))) : 16.0F;
               hlX = Anim.approach(hlX, var24, var39);
               hlW = Anim.approach(hlW, var25, var39);
            } else {
               hlX = var24;
               hlW = var25;
            }

            float var40 = var6 + 2.8F;
            float var29 = ConfigManager.get().hudRound ? 4.0F : 0.0F;
            if (var22) {
               if (Gfx.isUltraPerf()) {
                  Gfx.round(var0, var35 + hlX, var8 - 1.4F, hlW, var40, var29, Col.alpha(1090519039, var10));
                  Gfx.roundOutline(var0, var35 + hlX, var8 - 1.4F, hlW, var40, var29, 0.7F, Col.alpha(-1996488705, var10));
               } else {
                  Gfx.roundGradient(var0, var35 + hlX, var8 - 1.4F, hlW, var40, var29, Col.alpha(1191182335, var10), Col.alpha(616228605, var10));
                  Gfx.roundOutlineSpecular(
                     var0,
                     var35 + hlX,
                     var8 - 1.4F,
                     hlW,
                     var40,
                     var29,
                     0.85F,
                     Col.alpha(-1996488705, var10),
                     Col.alpha(1387980541, var10),
                     Col.alpha(618723327, var10),
                     Col.alpha(352321535, var10)
                  );
               }
            } else {
               Gfx.round(var0, var35 + hlX, var8 - 1.3F, hlW, var40, ConfigManager.get().hudRound ? 3.0F : 0.0F, Col.alpha(var11, var10 * 0.95F));
            }
         }

         int var36 = var22 ? -656217872 : -4607018;

         for (int var37 = 0; var37 < var13; var37++) {
            int var38 = var37 <= var2 ? -1 : var36;
            Gfx.text(var0, Lyrics.show(((Lyrics.Word)var12.get(var37)).text), var5, var35 + KARAOKE_X[var37], var8, var6, Col.alpha(var38, var10));
         }
      }
   }

   private static void drawChips(class_332 var0, LZConfig var1, float var2, float var3, float var4, float var5, float var6, String var7, float var8) {
      if (!(var8 < 0.02F)) {
         class_310 var9 = class_310.method_1551();
         float var10 = var5 * 0.82F;
         float var11 = var3 + (var5 - var10) * 0.5F;
         float var12 = var11 + (var10 - var6) * 0.5F - 0.3F;
         if (var1.clock) {
            LocalTime var13 = LocalTime.now();
            int var14 = var13.getHour();
            int var15 = var13.getMinute();
            int var16 = var14 * 60 + var15;
            if (var16 != cachedMinute) {
               cachedMinute = var16;
               cachedClockStr = (var14 < 10 ? "0" : "") + var14 + ":" + (var15 < 10 ? "0" : "") + var15;
            }

            float var17 = Gfx.textWidth(cachedClockStr, var7, var6) + 10.0F;
            float var18 = var2 - var17 - 6.0F;
            Gfx.text(var0, cachedClockStr, var7, var18 + 5.6F, var12 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.55F));
            Gfx.text(var0, cachedClockStr, var7, var18 + 5.0F, var12, var6, Col.alpha(-1514251, var8));
         }

         float var25 = var2 + var4 + 10.0F;
         if (var1.ping && var9.method_1562() != null && var9.field_1724 != null) {
            int var26 = LivePing.get(var9);
            int var28 = var26 <= 0 ? 0 : (var26 < 60 ? 4 : (var26 < 120 ? 3 : (var26 < 250 ? 2 : 1)));
            float var29 = var6 / 8.0F;
            float var30 = var12 + var6 * 0.5F;
            float var31 = 3.0F * var29;
            float var19 = var25 + 3.5F * var29;
            float var20 = var30 + 0.5F * var29;

            for (int var21 = 0; var21 < 9; var21++) {
               double var22 = Math.PI + var21 * Math.PI / 8.0;
               PING_X[var21] = var19 + (float)Math.cos(var22) * var31;
               PING_Y[var21] = var20 + (float)Math.sin(var22) * var31;
            }

            for (int var32 = 0; var32 < 8; var32++) {
               Gfx.line(var0, PING_X[var32], PING_Y[var32], PING_X[var32 + 1], PING_Y[var32 + 1], 1.1F * var29, Col.alpha(-6450248, var8 * 0.9F));
            }

            if (var26 != cachedPing) {
               cachedPing = var26;
               cachedPingStr = Integer.toString(var26);
            }

            float var33 = var25 + 9.0F * var29;
            Gfx.text(var0, cachedPingStr, var7, var33 + 0.6F, var12 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.55F));
            Gfx.text(var0, cachedPingStr, var7, var33, var12, var6, Col.alpha(-1, var8 * 0.95F));
            float var34 = var33 + Gfx.textWidth(cachedPingStr, var7, var6) + 5.0F * var29;

            for (int var23 = 0; var23 < 4; var23++) {
               float var24 = (2 + var23 * 2) * var29;
               Gfx.rect(
                  var0, var34 + var23 * 3.0F * var29, var30 + 4.0F * var29 - var24, 2.0F * var29, var24, Col.alpha(-1, var8 * (var23 < var28 ? 0.95F : 0.22F))
               );
            }

            var25 = var34 + 16.0F * var29;
         }

         if (var1.fps) {
            int var27 = var9.method_47599();
            if (var27 != cachedFps) {
               cachedFps = var27;
               cachedFpsStr = var27 + " fps";
            }

            Gfx.text(var0, cachedFpsStr, var7, var25 + 0.6F, var12 + 0.7F, var6, Col.alpha(-16777216, var8 * 0.5F));
            Gfx.text(var0, cachedFpsStr, var7, var25, var12, var6, Col.alpha(-6450248, var8 * 0.85F));
         }
      }
   }

   private enum Phase {
      TITLE,
      LYRICS,
      PAUSED,
      RESUMED;
   }
}
