package Dev.lyricszymu.gui;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.LyricsZymuDownloader;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.media.PlaylistManager;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.render.Fonts;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.render.TopBar;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_332;

public final class NowPlaying {
   private static final float[] btnHover = new float[7];
   private static final float[] btnPress = new float[7];
   private static final float[][] btn = new float[7][4];
   private static int cachedLineIdx = -2;
   private static String cachedLineText = "";
   private static String cachedLineFont = "";
   private static float cachedLineW = -1.0F;
   private static List<List<Lyrics.Word>> cachedRows = List.of();
   private static float playMorph = -1.0F;
   private static float barX;
   private static float barY;
   private static float barW;
   private static float barHover;
   private static float dragFrac = -1.0F;
   private static boolean barOn;
   private static boolean barDrag;
   private static long dragSentAt;
   private static float volX;
   private static float volY;
   private static float volW;
   private static float volIconX;
   private static float volHover;
   private static float volFrac;
   private static boolean volOn;
   private static boolean volDrag;

   public static boolean pressBar(double var0, double var2) {
      if (Ui.inside(var0, var2, volIconX - 6.0F, volY - 6.0F, 12.0F, 12.0F)) {
         AppVolume.toggleMute();
         UiSounds.play(UiSounds.CLICK, 1.1F);
         return true;
      } else if (volOn && Ui.inside(var0, var2, volX - 3.0F, volY - 5.0F, volW + 6.0F, 10.0F)) {
         volDrag = true;
         volFrac = (float)Math.max(0.0, Math.min(1.0, (var0 - volX) / volW));
         AppVolume.set(volFrac);
         UiSounds.play(UiSounds.SLIDER, 1.0F);
         return true;
      } else if (barOn && Ui.inside(var0, var2, barX - 3.0F, barY - 5.0F, barW + 6.0F, 13.0F)) {
         barDrag = true;
         dragFrac = (float)Math.max(0.0, Math.min(1.0, (var0 - barX) / barW));
         UiSounds.play(UiSounds.CLICK, 1.2F);
         return true;
      } else {
         return false;
      }
   }

   public static boolean dragging() {
      return barDrag || volDrag;
   }

   public static void dragBar(double var0) {
      if (volDrag) {
         float var3 = (float)Math.max(0.0, Math.min(1.0, (var0 - volX) / volW));
         if (Math.abs(var3 - volFrac) > 0.01F) {
            volFrac = var3;
            AppVolume.set(var3);
         }
      } else if (barDrag) {
         float var2 = (float)Math.max(0.0, Math.min(1.0, (var0 - barX) / barW));
         if (Math.abs(var2 - dragFrac) > 0.004F) {
            UiSounds.play(UiSounds.SLIDER, 0.9F + var2 * 0.4F);
         }

         dragFrac = var2;
      }
   }

   public static void releaseBar() {
      volDrag = false;
      if (barDrag) {
         barDrag = false;
         Track var0 = MediaManager.get().track();
         if (var0 != null && var0.durationMs > 0L) {
            MediaManager.get().seek((long)(dragFrac * (float)var0.durationMs));
            dragSentAt = System.currentTimeMillis();
         }
      }
   }

   private NowPlaying() {
   }

   private static float coverH(float var0) {
      return var0 - 24.0F;
   }

   public static float height(float var0) {
      return 36.0F + coverH(var0) + 10.0F + 13.0F + 11.0F + 10.0F + 18.0F + 16.0F + 30.0F + 10.0F + 13.0F + 16.0F;
   }

   public static void renderHero(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      String var15 = "";
      Themes.Theme var16 = Themes.current();
      MediaManager var17 = MediaManager.get();
      Track var18 = var17.track();
      LZConfig var19 = ConfigManager.get();
      ThemeRenderer.drawPanel(var0, var1, var2, var3, var4, ThemeRenderer.radius(14.0F, 3.5F), var9);
      float var20 = 12.0F;
      float var21 = var1 + var20;
      float var22 = var3 - var20 * 2.0F;
      float var23 = var2 + 12.0F;
      boolean var24 = var17.isBuffering();
      boolean var25 = var17.isPlaybackReady();
      String var26 = var18 != null && var18.sourceApp != null && !var18.sourceApp.isEmpty() ? var18.sourceApp : var17.connectingSource();
      boolean var27 = "Spotify".equals(var26);
      String var14 = "Browser".equals(var26) ? "YouTube" : var26;
      int var29 = var27 ? -14756000 : ("YouTube".equals(var14) ? -45499 : ("YT Music".equals(var14) ? -65485 : ThemeRenderer.getAccent()));
      boolean var30 = "YouTube".equals(var14);
      boolean var31 = "YT Music".equals(var14);
      if (var24) {
         TopBar.drawConnectingRing(var0, var21 + 7.0F, var23 + 7.0F, 9.2F, var29, var9);
      }

      if (!var27 && !var30 && !var31) {
         Gfx.circle(var0, var21 + 7.0F, var23 + 7.0F, 7.0F, Col.alpha(var29, var9));
         Icons.draw(var0, "play", var21 + 7.6F, var23 + 7.0F, 7.0F, Col.alpha(-1, var9));
      } else {
         Gfx.image(
            var0,
            LyricsZymu.id(var27 ? "textures/gui/logos/spotify.png" : (var31 ? "textures/gui/logos/ytmusic.png" : "textures/gui/logos/youtube.png")),
            128,
            128,
            var21,
            var23,
            14.0F,
            14.0F,
            Col.alpha(-1, var9)
         );
      }

      Gfx.text(var0, var14, Ui.FB, var21 + 18.0F, var23 + 0.5F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      if (var24) {
         Gfx.text(var0, Ui.tr("lyricszymu.connection.connecting", var14), Ui.F, var21 + 18.0F, var23 + 9.4F, 5.6F, Col.alpha(-10496, var9));
      } else {
         Gfx.text(var0, Ui.tr("lyricszymu.hero.now_playing"), Ui.F, var21 + 18.0F, var23 + 9.4F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      }

      float var32 = var21 + var22 - 11.0F;
      float var33 = var23 + 7.0F;
      boolean var34 = Ui.inside(var5, var7, var32 - 11.0F, var33 - 6.5F, 22.0F, 13.0F);
      btnHover[6] = Anim.approach(btnHover[6], var34 ? 1.0F : 0.0F, 14.0F);
      btnPress[6] = Anim.approach(btnPress[6], 0.0F, 9.0F);
      btn[6][0] = var32;
      btn[6][1] = var33;
      btn[6][2] = 9.0F;
      ThemeRenderer.drawPill(var0, var32 - 11.0F, var33 - 6.0F, 22.0F, 12.0F, ThemeRenderer.radius(5.0F, 2.0F), var34, var34, var9);
      Gfx.textCentered(var0, "+PL", Ui.FB, var32, var33 - 2.6F, 5.4F, Col.alpha(var34 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary(), var9));
      boolean var35 = var25;
      if (var24 || var35) {
         double var36 = Anim.seconds();

         for (int var38 = 0; var38 < 3; var38++) {
            float var39 = var24
               ? 2.2F + 4.8F * (float)(0.5 + 0.5 * Math.sin(var36 * 6.5 - var38 * 0.9))
               : 2.5F + 5.0F * (float)(0.5 + 0.5 * Math.sin(var36 * (7.0 + var38 * 2.3) + var38));
            int var13 = var24 ? Col.lerp(-10496, var29, var38 / 2.0F) : var29;
            Gfx.round(var0, var21 + var22 - 37.0F + var38 * 4, var23 + 11.0F - var39, 2.4F, var39, 1.2F, Col.alpha(var13, var9));
         }
      }

      var23 += 24.0F;
      float var73 = coverH(var3);
      boolean var37 = CoverArt.ready();
      if (var37) {
         if (!Gfx.isUltraPerf()) {
            Gfx.shadow(var0, var21, var23, var22, var73, 6.0F, 6.0F, Col.alpha(-16777216, var9 * 0.5F));
         }

         CoverArt.draw(var0, var21, var23, var22, var9);
         Gfx.roundOutline(var0, var21, var23, var22, var73, 4.0F, 0.5F, Col.alpha(822083583, var9));
         Gfx.gradientV(var0, var21, var23 + var73 * 0.55F, var22, var73 * 0.45F, Col.alpha(0, var9), Col.alpha(-1073741824, var9));
         var0.method_44379((int)var21, (int)(var23 + var73 * 0.5F), (int)Math.ceil(var21 + var22), (int)Math.ceil(var23 + var73));
         previewLyrics(var0, var21, var23 + var73 * 0.5F, var22, var73 * 0.5F, var9, var16, var19);
         var0.method_44380();
      } else {
         Gfx.roundGradient(var0, var21, var23, var22, var73, 10.0F, Col.alpha(var16.skyTop(), var9), Col.alpha(var16.skyBottom(), var9));
         if (!Gfx.isUltraPerf()) {
            double var74 = Anim.seconds();

            for (int var63 = 0; var63 < 20; var63++) {
               float var40 = var21 + 6.0F + Anim.hash01(var63 * 13L) * (var22 - 12.0F);
               float var41 = var23 + 5.0F + Anim.hash01(var63 * 29L + 7L) * (var73 * 0.55F);
               float var42 = 0.35F + 0.65F * (float)(0.5 + 0.5 * Math.sin(var74 * (1.0F + Anim.hash01(var63) * 2.0F) + var63));
               Gfx.circle(var0, var40, var41, 0.5F + Anim.hash01(var63 * 7L) * 0.5F, Col.alpha(-1, var9 * var42 * 0.8F));
            }
         }

         var0.method_44379((int)var21, (int)var23, (int)Math.ceil(var21 + var22), (int)Math.ceil(var23 + var73));
         previewLyrics(var0, var21, var23, var22, var73, var9, var16, var19);
         var0.method_44380();
      }

      String var75 = var18 == null ? Ui.tr("lyricszymu.hero.nothing_title") : var18.title;
      String var76 = var18 == null ? Ui.tr("lyricszymu.hero.nothing_sub") : var18.artist;
      float var67;
      Gfx.text(
         var0, Gfx.ellipsize(var75, Ui.FB, 10.5F, var22), Ui.FB, var21, var67 = var23 + (var73 + 10.0F), 10.5F, Col.alpha(ThemeRenderer.getTextPrimary(), var9)
      );
      Gfx.text(var0, Gfx.ellipsize(var76, Ui.F, 7.4F, var22), Ui.F, var21, var23 = var67 + 13.0F, 7.4F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      var23 += 21.0F;
      long var77 = Math.max(0L, var17.positionRaw());
      long var78 = var18 == null ? 0L : var18.durationMs;
      float var44 = var78 > 0L ? Math.min(1.0F, (float)var77 / (float)var78) : 0.0F;
      if (barDrag) {
         var44 = dragFrac;
      } else if (dragFrac >= 0.0F && System.currentTimeMillis() - dragSentAt < 900L) {
         var44 = dragFrac;
      } else {
         dragFrac = -1.0F;
      }

      barX = var21;
      barY = var23;
      barW = var22;
      barOn = var78 > 0L;
      boolean var46 = barOn && Ui.inside(var5, var7, var21 - 3.0F, var23 - 5.0F, var22 + 6.0F, 13.0F);
      barHover = Anim.approach(barHover, !var46 && !barDrag ? 0.0F : 1.0F, 14.0F);
      float var47 = 3.0F + barHover * 1.2F;
      int var48 = var27 ? -14756000 : ThemeRenderer.getAccent();
      Gfx.round(var0, var21, var23 + 1.5F - var47 / 2.0F, var22, var47, var47 / 2.0F, Col.alpha(ThemeRenderer.getTrackBg(), var9));
      if (var44 > 0.0F) {
         Gfx.round(
            var0, var21, var23 + 1.5F - var47 / 2.0F, Math.max(var47, var22 * var44), var47, var47 / 2.0F, Col.alpha(barHover > 0.05F ? var48 : -1, var9)
         );
      }

      Gfx.circle(var0, var21 + var22 * var44, var23 + 1.5F, 2.6F + barHover * 1.4F, Col.alpha(-1, var9));
      Gfx.text(
         var0,
         fmt(var18 == null ? 0L : (var78 > 0L ? (long)(var44 * (float)var78) : var77)),
         Ui.F,
         var21,
         var23 + 6.0F,
         5.6F,
         Col.alpha(barDrag ? -856070 : -9541498, var9)
      );
      String var49 = var78 > 0L ? fmt(var78) : "--:--";
      Gfx.text(var0, var49, Ui.F, var21 + var22 - Gfx.textWidth(var49, Ui.F, 5.6F), var23 + 6.0F, 5.6F, Col.alpha(-9541498, var9));
      var23 += 18.0F;
      float var50 = AppVolume.get();
      if (volDrag) {
         var50 = volFrac;
      }

      boolean var51 = AppVolume.muted();
      volIconX = var21 + 4.0F;
      volX = var21 + 14.0F;
      volY = var23 + 4.0F;
      volW = var22 - 40.0F;
      volOn = var50 >= 0.0F;
      boolean var52 = volOn && Ui.inside(var5, var7, volX - 3.0F, volY - 5.0F, volW + 6.0F, 10.0F);
      volHover = Anim.approach(volHover, !var52 && !volDrag ? 0.0F : 1.0F, 14.0F);
      Icons.draw(var0, !var51 && (!volOn || !(var50 < 0.01F)) ? "volume" : "mute", volIconX, volY, 8.0F, Col.alpha(volOn ? -6515020 : -9541498, var9));
      if (volOn) {
         float var12 = var51 ? 0.0F : var50;
         float var11 = 2.5F + volHover;
         Gfx.round(var0, volX, volY - var11 / 2.0F, volW, var11, var11 / 2.0F, Col.alpha(822083583, var9));
         if (var12 > 0.0F) {
            Gfx.round(var0, volX, volY - var11 / 2.0F, Math.max(var11, volW * var12), var11, var11 / 2.0F, Col.alpha(volHover > 0.05F ? var48 : -1, var9));
         }

         Gfx.circle(var0, volX + volW * var12, volY, 2.4F + volHover * 1.2F, Col.alpha(-1, var9));
         Gfx.text(var0, Math.round(var12 * 100.0F) + "%", Ui.F, volX + volW + 5.0F, volY - 2.8F, 5.6F, Col.alpha(-9541498, var9));
      } else {
         Gfx.text(
            var0, Gfx.ellipsize(Ui.tr("lyricszymu.player.volume_none"), Ui.F, 5.6F, var22 - 18.0F), Ui.F, volX, volY - 2.8F, 5.6F, Col.alpha(-9541498, var9)
         );
      }

      float var71;
      float var62 = (var71 = var23 + 16.0F) + 13.0F;
      float var61 = var1 + var3 / 2.0F;
      drawButton(var0, 0, var61 - 34.0F, var62, 10.0F, "prev", var5, var7, var9, false);
      boolean var53 = var18 != null && var18.playing;
      if (playMorph < 0.0F) {
         playMorph = var53 ? 1.0F : 0.0F;
      }

      playMorph = Anim.approach(playMorph, var53 ? 1.0F : 0.0F, 12.0F);
      drawButton(var0, 1, var61, var62, 13.0F, var53 ? "pause" : "play", var5, var7, var9, true);
      drawButton(var0, 2, var61 + 34.0F, var62, 10.0F, "next", var5, var7, var9, false);
      drawDownloadBtn(var0, 5, var61 - 62.0F, var62, 7.5F, var5, var7, var9, var18);
      drawRepeat(var0, 4, var61 + 62.0F, var62, 7.5F, var5, var7, var9, -14756000);
      var23 = var71 + 40.0F;
      MediaManager.LyricsState var55 = var17.lyricsState();
      Lyrics var56 = var17.lyrics();
      int var10;
      if (var24) {
         var15 = var18 == null ? Ui.tr("lyricszymu.connection.connecting", var14) : Ui.tr("lyricszymu.connection.buffering", var14);
         var10 = -10496;
      } else if (var18 == null) {
         var15 = Ui.tr(var17.statusKey());
         var10 = -9541498;
      } else if (var55 == MediaManager.LyricsState.SEARCHING) {
         var15 = Ui.tr("lyricszymu.lyrics.searching");
         var10 = -11414;
      } else if (var55 == MediaManager.LyricsState.NOT_FOUND) {
         var15 = Ui.tr("lyricszymu.lyrics.not_found");
         var10 = -34182;
      } else if (var56 != null && !var56.synced) {
         var15 = Ui.tr("lyricszymu.lyrics.estimated");
         var10 = -18326;
      } else {
         var15 = Ui.tr("lyricszymu.lyrics.synced");
         var10 = -11870592;
      }

      float var57 = var23;
      var15 = Gfx.ellipsize(var15, Ui.F, 6.4F, var22 - 36.0F);
      float var58 = Gfx.textWidth(var15, Ui.F, 6.4F) + 18.0F + (var18 != null ? 14 : 0);
      float var59 = var61 - var58 / 2.0F;
      Gfx.round(var0, var59, var57, var58, 13.0F, ThemeRenderer.radius(6.5F, 2.5F), Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      if (ThemeRenderer.isTerminal()) {
         Gfx.roundOutline(var0, var59, var57, var58, 13.0F, 2.5F, 0.55F, Col.alpha(ThemeRenderer.getBorder(), var9));
      }

      Gfx.circle(var0, var59 + 7.0F, var57 + 6.5F, 2.4F, Col.alpha(var10, var9));
      Gfx.text(var0, var15, Ui.F, var59 + 12.0F, var57 + 3.3F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      if (var18 != null) {
         boolean var60 = Ui.inside(var5, var7, var59 + var58 - 15.0F, var57, 15.0F, 13.0F);
         btnHover[3] = Anim.approach(btnHover[3], var60 ? 1.0F : 0.0F, 14.0F);
         btn[3][0] = var59 + var58 - 8.0F;
         btn[3][1] = var57 + 6.5F;
         btn[3][2] = 7.0F;
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(btn[3][0], btn[3][1]);
         var0.method_51448().rotate(btnHover[3] * 1.2F);
         Icons.draw(var0, "refresh", 0.0F, 0.0F, 7.0F, Col.alpha(Col.lerp(-6515020, -1, btnHover[3]), var9));
         var0.method_51448().popMatrix();
      } else {
         btn[3][2] = 0.0F;
      }

      if (var18 != null && var56 != null) {
         Gfx.textCentered(var0, Ui.tr("lyricszymu.hero.source", sourceName(var56.source)), Ui.F, var61, var2 + var4 - 9.5F, 5.4F, Col.alpha(-9541498, var9));
      }
   }

   static String sourceName(String var0) {
      String var1 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      String var2 = var1.contains("musixmatch")
         ? "Musixmatch"
         : (var1.contains("netease") ? "NetEase" : (var1.contains("lrclib") ? "LRCLIB" : (var0 != null && !var0.isBlank() ? var0 : "?")));
      if (var1.contains("word")) {
         var2 = var2 + " \u00b7 " + Ui.tr("lyricszymu.hero.word_by_word");
      }

      return var2;
   }

   private static String fmt(long var0) {
      return Gfx.formatTime(var0);
   }

   private static void drawButton(
      class_332 var0, int var1, float var2, float var3, float var4, String var5, double var6, double var8, float var10, boolean var11
   ) {
      boolean var12 = Ui.inside(var6, var8, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
      if (var12 && btnHover[var1] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.25F);
      }

      btnHover[var1] = Anim.approach(btnHover[var1], var12 ? 1.0F : 0.0F, 14.0F);
      btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
      btn[var1][0] = var2;
      btn[var1][1] = var3;
      btn[var1][2] = var4;
      float var13 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
      boolean var14 = ThemeRenderer.isTerminal();
      if (var11) {
         Gfx.glow(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            var14 ? 3.0F : var13,
            5.0F,
            Col.alpha(ThemeRenderer.getAccent(), var10 * (0.25F + 0.3F * btnHover[var1]))
         );
         if (var14) {
            Gfx.round(var0, var2 - var13, var3 - var13, var13 * 2.0F, var13 * 2.0F, 3.0F, Col.alpha(ThemeRenderer.getAccent(), var10));
            Icons.draw(var0, var5, var2 + (var5.equals("play") ? 1.0F : 0.0F), var3, var13 * 0.95F, Col.alpha(ThemeRenderer.getOnAccentText(), var10));
         } else {
            Gfx.circle(var0, var2, var3, var13, Col.alpha(-1, var10));
            Icons.draw(var0, var5, var2 + (var5.equals("play") ? 1.0F : 0.0F), var3, var13 * 0.95F, Col.alpha(-15330529, var10));
         }
      } else if (var14) {
         Gfx.round(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            2.5F,
            Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), btnHover[var1]), var10)
         );
         Gfx.roundOutline(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            2.5F,
            0.6F,
            Col.alpha(Col.lerp(ThemeRenderer.getBorder(), ThemeRenderer.getBorderHover(), btnHover[var1]), var10)
         );
         Icons.draw(var0, var5, var2, var3, var13 * 0.95F, Col.alpha(ThemeRenderer.getTextPrimary(), var10));
      } else {
         Gfx.circle(var0, var2, var3, var13, Col.alpha(Col.lerp(553648127, 956301311, btnHover[var1]), var10));
         Icons.draw(var0, var5, var2, var3, var13 * 0.95F, Col.alpha(-1, var10));
      }
   }

   private static void drawDownloadBtn(class_332 var0, int var1, float var2, float var3, float var4, double var5, double var7, float var9, Track var10) {
      if (var10 == null) {
         btn[var1][2] = 0.0F;
      } else {
         NativeAudioPlayer.NativeTrack var11 = NativeAudioPlayer.get().activeTrack();
         NativeAudioPlayer.NativeTrack var12 = var11 != null
            ? var11
            : new NativeAudioPlayer.NativeTrack("", var10.sourceApp, var10.title, var10.artist, var10.album, var10.durationMs, "", null, "", "", "", "", false);
         boolean var13 = Ui.inside(var5, var7, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
         if (var13 && btnHover[var1] < 0.05F) {
            UiSounds.play(UiSounds.HOVER, 1.25F);
         }

         btnHover[var1] = Anim.approach(btnHover[var1], var13 ? 1.0F : 0.0F, 14.0F);
         btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
         btn[var1][0] = var2;
         btn[var1][1] = var3;
         btn[var1][2] = var4;
         float var14 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
         boolean var15 = LyricsZymuDownloader.isDownloading(var12);
         boolean var16 = LyricsZymuDownloader.isDownloaded(var12);
         int var17 = var16 ? -11870592 : (var15 ? ThemeRenderer.getAccent() : Col.lerp(-2434342, -1, btnHover[var1]));
         Icons.draw(var0, "download", var2, var3, var14 * 1.25F, Col.alpha(var17, var9));
         if (var16 || var15) {
            Gfx.circle(var0, var2, var3 + var14 + 1.6F, 1.3F, Col.alpha(var17, var9));
         }
      }
   }

   static void drawRepeat(class_332 var0, int var1, float var2, float var3, float var4, double var5, double var7, float var9, int var10) {
      int var11 = MediaManager.get().repeat();
      boolean var12 = Ui.inside(var5, var7, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
      if (var12 && btnHover[var1] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.25F);
      }

      btnHover[var1] = Anim.approach(btnHover[var1], var12 ? 1.0F : 0.0F, 14.0F);
      btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
      btn[var1][0] = var2;
      btn[var1][1] = var3;
      btn[var1][2] = var4;
      float var13 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
      int var14 = var11 == 0 ? Col.lerp(-2434342, -1, btnHover[var1]) : var10;
      Icons.draw(var0, var11 == 1 ? "repeat_one" : "repeat", var2, var3 - 0.5F, var13 * 1.35F, Col.alpha(var14, var9));
      if (var11 != 0) {
         Gfx.circle(var0, var2, var3 + var13 + 1.6F, 1.3F, Col.alpha(var10, var9));
      }
   }

   public static void click(double var0, double var2) {
      MediaManager var4 = MediaManager.get();
      if (pressBar(var0, var2)) {
         if (!volDrag) {
            releaseBar();
         } else {
            volDrag = false;
         }
      } else {
         for (int var5 = 0; var5 < 7; var5++) {
            float[] var10 = btn[var5];
            double var6;
            double var8;
            if (!(var10[2] <= 0.0F) && (var8 = var0 - var10[0]) * var8 + (var6 = var2 - var10[1]) * var6 <= (var10[2] + 2.0F) * (var10[2] + 2.0F)) {
               btnPress[var5] = 1.0F;
               UiSounds.play(UiSounds.CLICK, var5 == 1 ? 1.0F : 1.15F);
               switch (var5) {
                  case 0:
                     var4.previous();
                     break;
                  case 1:
                     var4.playPause();
                     break;
                  case 2:
                     var4.next();
                     break;
                  case 3:
                     var4.refetch();
                     break;
                  case 4:
                     var4.cycleRepeat();
                     break;
                  case 5:
                     Track var11 = var4.track();
                     NativeAudioPlayer.NativeTrack var12 = NativeAudioPlayer.get().activeTrack();
                     if (var12 == null && var11 != null) {
                        var12 = new NativeAudioPlayer.NativeTrack(
                           "", var11.sourceApp, var11.title, var11.artist, var11.album, var11.durationMs, "", null, "", "", "", "", false
                        );
                     }

                     if (var12 != null) {
                        LyricsZymuDownloader.download(var12);
                     }
                     break;
                  case 6:
                     PlaylistManager.get().addCurrentTrack(null);
               }

               return;
            }
         }
      }
   }

   private static void previewLyrics(class_332 var0, float var1, float var2, float var3, float var4, float var5, Themes.Theme var6, LZConfig var7) {
      MediaManager var11 = MediaManager.get();
      Lyrics var12 = var11.lyrics();
      long var13 = var11.position();
      boolean var15 = var11.isPlaybackReady();
      boolean var16 = var11.isBuffering();
      String var17 = var7.font;
      if (var12 != null && var13 >= 0L && var15) {
         Lyrics.Line var35 = var12.lineAt(var13);
         if (var35 == null) {
            var35 = var12.lastStartedBefore(var13);
         }

         if (var35 != null) {
            float var36 = 13.0F;
            float var37 = Gfx.textWidth(" ", var17, var36);
            if (cachedLineIdx != var35.index || !var35.text.equals(cachedLineText) || !var17.equals(cachedLineFont) || Math.abs(cachedLineW - var3) > 0.5F) {
               cachedLineIdx = var35.index;
               cachedLineText = var35.text;
               cachedLineFont = var17;
               cachedLineW = var3;
               ArrayList var10 = new ArrayList();
               ArrayList var21 = new ArrayList();
               float var9 = 0.0F;

               for (Lyrics.Word var23 : var35.words) {
                  float var8 = Gfx.textWidth(Lyrics.show(var23.text), var17, var36);
                  if (!var21.isEmpty() && var9 + var37 + var8 > var3 - 18.0F) {
                     var10.add(var21);
                     var21 = new ArrayList();
                     var9 = 0.0F;
                  }

                  var9 += (var21.isEmpty() ? 0.0F : var37) + var8;
                  var21.add(var23);
               }

               if (!var21.isEmpty()) {
                  var10.add(var21);
               }

               if (Fonts.isRtl(var35.text)) {
                  for (Object var41 : var10) {
                     List var24 = (List)var41;
                     Collections.reverse(var24);
                  }
               }

               cachedRows = var10;
            }

            List var34 = cachedRows;
            float var38 = var36 * 1.25F;
            float var33 = var2 + var4 * 0.5F - var34.size() * var38 / 2.0F;
            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var1 + var3 / 2.0F, var2 + var4 / 2.0F);
            var0.method_51448().rotate((float)Math.toRadians(-4.0));
            var0.method_51448().translate(-(var1 + var3 / 2.0F), -(var2 + var4 / 2.0F));

            for (int var40 = 0; var40 < var34.size(); var40++) {
               List var42 = (List)var34.get(var40);
               float var32 = 0.0F;

               for (int var43 = 0; var43 < var42.size(); var43++) {
                  var32 += Gfx.textWidth(Lyrics.show(((Lyrics.Word)var42.get(var43)).text), var17, var36) + (var43 > 0 ? var37 : 0.0F);
               }

               float var44 = var1 + var3 / 2.0F - var32 / 2.0F;

               for (Object var26 : var42) {
                  Lyrics.Word var27 = (Lyrics.Word)var26;
                  float var28 = Gfx.textWidth(Lyrics.show(var27.text), var17, var36);
                  float var29 = Anim.progress(var13, var27.start - 40L, var27.start + 260L);
                  if (var29 > 0.0F) {
                     float var30 = Anim.easeOutCubic(var29);
                     boolean var31 = var13 >= var27.start && var13 < var27.end + 80L;
                     Gfx.neon(
                        var0,
                        Lyrics.show(var27.text),
                        var17,
                        var44 + var28 / 2.0F,
                        var33 + var40 * var38 + (1.0F - var30) * 4.0F,
                        var36,
                        var6.main(),
                        var6.a(),
                        var6.b(),
                        var5 * var30,
                        false,
                        (var7.glow ? 0.55F : 0.0F) + (var31 ? 0.4F : 0.0F)
                     );
                  }

                  var44 += var28 + var37;
               }
            }

            var0.method_51448().popMatrix();
         }
      } else {
         String var18 = var16
            ? Ui.tr("lyricszymu.connection.connecting", var11.connectingSource())
            : (
               var11.track() != null && !var11.hasPlaybackStarted()
                  ? Ui.tr("lyricszymu.connection.waiting_audio")
                  : (var11.track() == null ? Ui.tr("lyricszymu.hero.preview_idle") : Ui.tr("lyricszymu.hero.preview_wait"))
            );
         float var19 = 12.0F;
         int var20 = var16 ? -10496 : var6.main();
         Gfx.neon(
            var0,
            Gfx.ellipsize(var18, var17, var19, var3 - 16.0F),
            var17,
            var1 + var3 / 2.0F,
            var2 + var4 / 2.0F - var19 / 2.0F - 4.0F,
            var19,
            var20,
            var6.a(),
            var6.b(),
            var5 * 0.85F,
            false,
            var7.glow ? 0.6F : 0.0F
         );
      }
   }
}
