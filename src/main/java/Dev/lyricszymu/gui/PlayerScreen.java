package Dev.lyricszymu.gui;

import Dev.lyricszymu.Keys;
import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.LyricsZymuDownloader;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.media.NativeMusicHub;
import Dev.lyricszymu.media.PlaylistManager;
import Dev.lyricszymu.media.SpotifyWeb;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.render.TopBar;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class PlayerScreen extends class_437 {
   private static final int PAGE_SIZE = 5;
   private static final String[] YTM_SUB_LABELS = new String[]{"Top Hits YT Music", "Buka App YT Music"};
   private static final String[] SP_SUB_CONN = new String[]{"Populer / Katalog", "Akun Premium", "Buka App Spotify"};
   private static final String[] SP_SUB_ANON = new String[]{"Top Chart / Populer", "Buka App Spotify"};
   private static final String[] SP_ACC_KEYS = new String[]{"back", "liked", "playlists", "recent", "devices"};
   private static final String[] SP_ACC_LABELS = new String[]{"< Katalog", "Liked", "Playlists", "Recent", "Devices"};
   private final class_437 parent;
   private final boolean blur;
   private final float[] btnHover = new float[5];
   private final float[] btnPress = new float[5];
   private final float[][] transportCoords = new float[][]{{0.0F, 12.0F}, {0.0F, 17.0F}, {0.0F, 12.0F}};
   private final String[] rightTabLabels = new String[]{"Lirik", "Spotify", "YT Music", "Musik HP", "Q (0)"};
   private final int[] rightTabColors = new int[5];
   private float openT;
   private boolean closing;
   private float scroll = -1.0F;
   private float userScroll;
   private double lastUserScroll = -10.0;
   private float[] lineY = new float[0];
   private Lyrics cachedWrapLyrics;
   private float cachedWrapW = -1.0F;
   private float cachedTotalH;
   private List<List<String>> cachedWrapped = List.of();
   private float px;
   private float py;
   private float pw;
   private float ph;
   private float lx;
   private float lw;
   private float ly;
   private float lh;
   private float barX;
   private float barY;
   private float barW;
   private boolean seeking;
   private float seekFrac = -1.0F;
   private float barHover;
   private long seekSentAt;
   private boolean editing;
   private String timeText = "";
   private float tbX;
   private float tbY;
   private float tbW;
   private float tbH;
   private float mX;
   private float pX;
   private float jW;
   private float timeHover;
   private float vX;
   private float vY;
   private float vW;
   private float iconX;
   private boolean volDrag;
   private float volHover;
   private float volShown = -1.0F;
   private float ctlMid;
   private float ctlY;
   private int panelTab = 0;
   private boolean spotifyAccountSubmode = false;
   private boolean searchFocused = false;
   private String searchText = "";
   private int listPage = 0;
   private float hubScroll = 0.0F;
   private float queueScroll = 0.0F;
   private float spotifySubScroll = 0.0F;
   private boolean hubDragActive = false;
   private boolean hubDragMoved = false;
   private int hubDragPanel = -1;
   private double hubDragStartX = 0.0;
   private double hubDragStartY = 0.0;
   private float hubDragLastScroll = 0.0F;
   private int hubLastChannelIdx = -1;
   private String hubLastQueryKey = "";
   private int leftTab = 0;
   private boolean pickPlaylistOpen = false;
   private boolean plNameFocused = false;
   private boolean plImportFocused = false;
   private String plNewName = "";
   private String plImportUrl = "";
   private float plListScroll = 0.0F;
   private float plTrackScroll = 0.0F;
   private float plPickScroll = 0.0F;
   private int cachedQSize = -1;
   private long lastQCheckMs = 0L;
   private final IdentityHashMap<NativeAudioPlayer.NativeTrack, String> subTitleCache = new IdentityHashMap<>(32);
   private int cachedPlCount = -1;
   private String cachedPlTabLabel = "Playlist";
   private long cachedPosSec = -1L;
   private long cachedDurSec = -2L;
   private String cachedPosStr = "0:00";
   private String cachedDurStr = "--:--";
   private String cachedCombinedStr = "0:00 / --:--";
   private int cachedVolPct = -1;
   private String cachedVolStr = "";
   private String cachedHintStr;
   private String cachedNothingTitle;
   private String cachedNothingSub;
   private String cachedVolNone;
   private String cachedLyricsIdle;
   private String cachedLyricsSearch;
   private String cachedLyricsNotFound;

   public PlayerScreen() {
      this(null, false, 0);
   }

   public PlayerScreen(class_437 var1, boolean var2) {
      this(var1, var2, 0);
   }

   public PlayerScreen(class_437 var1, boolean var2, int var3) {
      super(class_2561.method_43471("lyricszymu.player.title"));
      this.parent = var1;
      this.blur = var2;
      this.panelTab = Math.max(0, Math.min(4, var3));
      if (this.panelTab == 1) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.SPOTIFY, null);
         LyricsZymuDownloader.warmIndexAsync();
      } else if (this.panelTab == 2) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.YTMUSIC, null);
         LyricsZymuDownloader.warmIndexAsync();
      } else if (this.panelTab == 3) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.LOCAL, null);
      }
   }

   public static void openTab(class_437 var0, int var1) {
      class_310.method_1551().method_1507(new PlayerScreen(var0, false, var1));
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 0.9F);
      this.cachedHintStr = Ui.tr("lyricszymu.player.hint");
      this.cachedNothingTitle = Ui.tr("lyricszymu.hero.nothing_title");
      this.cachedNothingSub = Ui.tr("lyricszymu.hero.nothing_sub");
      this.cachedVolNone = Ui.tr("lyricszymu.player.volume_none");
      this.cachedLyricsIdle = Ui.tr("lyricszymu.hero.preview_idle");
      this.cachedLyricsSearch = Ui.tr("lyricszymu.lyrics.searching");
      this.cachedLyricsNotFound = Ui.tr("lyricszymu.lyrics.not_found");
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (this.blur && !Gfx.isUltraPerf()) {
         this.method_57734(var1);
      }
   }

   private float leftW() {
      return Math.min(230.0F, this.pw * 0.38F);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 16.0F : 9.0F);
      if (this.closing && this.openT < 0.02F) {
         this.finish();
      } else {
         float var5 = Anim.easeOutCubic(this.openT);
         boolean var6 = Gfx.isUltraPerf();
         Themes.Theme var7 = Themes.current();
         MediaManager var8 = MediaManager.get();
         Track var9 = var8.track();
         Lyrics var10 = var8.lyrics();
         long var11 = var8.positionRaw();
         if (var6) {
            Gfx.rect(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(ThemeRenderer.isTerminal() ? -587069948 : -267778032, var5));
         } else if (ThemeRenderer.isLiquidGlass()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1174537743, var5), Col.alpha(1677788169, var5));
         } else if (ThemeRenderer.isTerminal()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-570292732, var5), Col.alpha(-335278840, var5));
         } else {
            Gfx.gradientV(
               var1,
               0.0F,
               0.0F,
               this.field_22789,
               this.field_22790,
               Col.alpha(Col.withAlpha(Col.darken(var7.skyTop(), 0.3F), 224), var5),
               Col.alpha(-267778032, var5)
            );
         }

         this.pw = Math.min(680, this.field_22789 - 30);
         this.ph = Math.min(380, this.field_22790 - 30);
         this.px = (this.field_22789 - this.pw) / 2.0F;
         this.py = (this.field_22790 - this.ph) / 2.0F + (1.0F - var5) * 12.0F;
         ThemeRenderer.drawPanel(var1, this.px, this.py, this.pw, this.ph, ThemeRenderer.radius(16.0F, 3.5F), var5);
         float var13 = this.leftW();
         this.drawLeftPanelTabs(var1, var13, var2, var3, var5);
         if (this.leftTab == 0) {
            this.drawLeftPlayer(var1, var13, var8, var9, var11, var2, var3, var5, var6, var7);
         } else {
            this.drawLeftPlaylists(var1, var13, var8, var9, var2, var3, var5, var7);
         }

         this.lx = this.px + var13 + 16.0F;
         this.lw = this.pw - var13 - 32.0F;
         this.ly = this.py + 16.0F;
         this.lh = this.ph - 32.0F;
         ThemeRenderer.drawGlassContainer(var1, this.lx, this.ly, this.lw, this.lh, ThemeRenderer.radius(12.0F, 3.0F), var5);
         float var14 = 26.0F;
         this.drawPanelTabs(var1, var2, var3, var5);
         float var15 = this.ly + var14;
         float var16 = this.lh - var14;
         var1.method_44379((int)this.lx, (int)var15, (int)Math.ceil(this.lx + this.lw), (int)Math.ceil(this.ly + this.lh));
         if (this.panelTab == 0) {
            if (var10 != null && !var10.lines.isEmpty()) {
               boolean var20 = var8.isPlaybackReady();
               long var18 = !var20 && !var8.hasPlaybackStarted() ? -1L : var8.position();
               this.drawLyrics(var1, var10, var18, var2, var3, var5, var7, var15, var16, var6);
            } else {
               String var17 = var9 == null
                  ? this.cachedLyricsIdle
                  : (var8.lyricsState() == MediaManager.LyricsState.SEARCHING ? this.cachedLyricsSearch : this.cachedLyricsNotFound);
               Gfx.textCentered(
                  var1,
                  var17 != null ? var17 : "",
                  Ui.FB,
                  this.lx + this.lw / 2.0F,
                  var15 + var16 / 2.0F - 5.0F,
                  10.0F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var5)
               );
            }
         } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
            this.drawSpotifyWebSubPanel(var1, var15, var16, var2, var3, var5);
         } else if (this.panelTab == 4) {
            this.drawQueuePanel(var1, var15, var16, var2, var3, var5);
         } else {
            this.drawNativeHubPanel(var1, var15, var16, var2, var3, var5, this.channelForTab());
         }

         var1.method_44380();
         if (this.panelTab == 0 && !var6 && !ThemeRenderer.isLiquidGlass()) {
            Gfx.gradientV(var1, this.lx, var15, this.lw, 12.0F, Col.alpha(1610612736, var5), 0);
            Gfx.gradientV(var1, this.lx, this.ly + this.lh - 12.0F, this.lw, 12.0F, 0, Col.alpha(1610612736, var5));
         }

         Gfx.text(
            var1,
            this.cachedHintStr != null ? this.cachedHintStr : "",
            Ui.F,
            this.px + 14.0F,
            this.py + this.ph - 11.0F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var5)
         );
         float var21 = Gfx.textWidth(ThemeRenderer.getTheme().displayName, Ui.FB, 6.0F) + 23.0F;
         float var22 = this.px + this.pw - var21 - 14.0F;
         float var19 = this.py + this.ph - 14.0F;
         ThemeRenderer.drawThemeBadge(var1, var22, var19, var21, 12.0F, Ui.inside(var2, var3, var22, var19, var21, 12.0F), var5);
      }
   }

   private void drawLeftPanelTabs(class_332 var1, float var2, double var3, double var5, float var7) {
      int var8 = PlaylistManager.get().playlists().size();
      if (var8 != this.cachedPlCount) {
         this.cachedPlCount = var8;
         this.cachedPlTabLabel = var8 > 0 ? "Playlist (" + var8 + ")" : "Playlist";
      }

      float var9 = this.px + 10.0F;
      float var10 = this.py + 12.0F;
      float var11 = var2 - 12.0F;
      float var12 = (var11 - 4.0F) / 2.0F;
      float var13 = 15.0F;
      int var14 = ThemeRenderer.getAccent();

      for (int var15 = 0; var15 < 2; var15++) {
         float var16 = var9 + var15 * (var12 + 4.0F);
         boolean var17 = this.leftTab == var15;
         boolean var18 = Ui.inside(var3, var5, var16, var10, var12, var13);
         ThemeRenderer.drawPill(var1, var16, var10, var12, var13, 7.0F, var17, var18, var7);
         String var19 = var15 == 0 ? "Pemutar" : this.cachedPlTabLabel;
         Gfx.textCentered(var1, var19, Ui.FB, var16 + var12 / 2.0F, var10 + 4.2F, 6.0F, Col.alpha(ThemeRenderer.getPillText(var17), var7));
      }
   }

   private void drawLeftPlayer(
      class_332 var1, float var2, MediaManager var3, Track var4, long var5, double var7, double var9, float var11, boolean var12, Themes.Theme var13
   ) {
      float var22 = this.py + 31.0F;
      float var23 = Math.max(48.0F, Math.min(var2 - 50.0F, this.ph - 236.0F));
      float var24 = this.px + (var2 - var23) / 2.0F + 4.0F;
      float var25 = var22;
      float var26 = this.px + var2 / 2.0F + 4.0F;
      if (!var12) {
         Gfx.glow(var1, var24, var25, var23, var23, 14.0F, 8.0F, Col.alpha(var13.a(), var11 * (0.25F + 0.25F * Hud.beat)));
      }

      if (CoverArt.ready()) {
         CoverArt.draw(var1, var24, var25, var23, var11);
         Gfx.roundOutline(var1, var24, var25, var23, var23, 6.0F, 0.6F, Col.alpha(822083583, var11));
      } else {
         if (var12) {
            Gfx.round(var1, var24, var25, var23, var23, 12.0F, Col.alpha(var13.skyTop(), var11));
         } else {
            Gfx.roundGradient(var1, var24, var25, var23, var23, 14.0F, Col.alpha(var13.skyTop(), var11), Col.alpha(var13.skyBottom(), var11));
         }

         float var27 = var23 * 0.33F;
         double var28 = Anim.seconds() * (var4 != null && var4.playing ? 1.4 : 0.0);
         Gfx.circle(var1, var24 + var23 / 2.0F, var25 + var23 / 2.0F, var27, Col.alpha(ThemeRenderer.getSurfaceBg(), var11));
         Gfx.circle(var1, var24 + var23 / 2.0F, var25 + var23 / 2.0F, var27 * 0.72F, Col.alpha(ThemeRenderer.getSurfaceAltBg(), var11));
         Gfx.circle(
            var1,
            var24 + var23 / 2.0F + (float)Math.cos(var28) * var27 * 0.5F,
            var25 + var23 / 2.0F + (float)Math.sin(var28) * var27 * 0.5F,
            var27 * 0.08F,
            Col.alpha(-2130706433, var11)
         );
         Gfx.circle(var1, var24 + var23 / 2.0F, var25 + var23 / 2.0F, var27 * 0.25F, Col.alpha(var13.a(), var11));
      }

      boolean var75 = var3.isBuffering();
      boolean var76 = var3.isPlaybackReady();
      String var29 = var4 != null && var4.sourceApp != null && !var4.sourceApp.isEmpty() ? var4.sourceApp : var3.connectingSource();
      boolean var30 = "Spotify".equals(var29);
      boolean var31 = "YT Music".equals(var29);
      boolean var32 = "Browser".equals(var29) || "YouTube".equals(var29);
      int var21 = var30 ? -14756000 : (var31 ? -65485 : (var32 ? -45499 : ThemeRenderer.getAccent()));
      if (NativeAudioPlayer.get().isActive() || var75 || var4 != null) {
         NativeAudioPlayer.NativeTrack var20 = NativeAudioPlayer.get().activeTrack();
         String var19;
         int var34;
         if (var75) {
            var19 = Ui.tr("lyricszymu.connection.connecting", var32 ? "YouTube" : var29);
            var34 = -10496;
         } else if (NativeAudioPlayer.get().isActive()) {
            var19 = (var20 != null ? var20.platform : "Native") + (var20 != null && var20.preview ? " \u2022 Preview" : " \u2022 Full");
            var34 = ThemeRenderer.getAccent();
         } else {
            var19 = (var32 ? "YouTube" : var29) + (var76 ? " \u2022 Live" : " \u2022 Paused");
            var34 = var21;
         }

         boolean var35 = var30 || var31 || var32;
         float var36 = var35 ? 14.0F : 0.0F;
         float var37 = Math.min(var23 - 8.0F, Gfx.textWidth(var19, Ui.FB, 5.4F) + 10.0F + var36);
         Gfx.round(var1, var24 + 4.0F, var25 + 4.0F, var37, 13.0F, 6.0F, Col.alpha(-938535126, var11));
         if (var75) {
            Gfx.roundOutline(var1, var24 + 4.0F, var25 + 4.0F, var37, 13.0F, 6.0F, 0.5F, Col.alpha(-10496, var11 * 0.6F));
         }

         if (var35) {
            float var18 = var24 + 11.5F;
            float var17 = var25 + 10.5F;
            if (var75) {
               TopBar.drawConnectingRing(var1, var18, var17, 5.2F, var21, var11);
            }

            Gfx.image(
               var1,
               LyricsZymu.id(var30 ? "textures/gui/logos/spotify.png" : (var31 ? "textures/gui/logos/ytmusic.png" : "textures/gui/logos/youtube.png")),
               128,
               128,
               var18 - 4.0F,
               var17 - 4.0F,
               8.0F,
               8.0F,
               Col.alpha(-1, var11)
            );
         }

         Gfx.text(
            var1,
            Gfx.ellipsize(var19, Ui.FB, 5.4F, var37 - var36 - 6.0F),
            Ui.FB,
            var24 + 4.0F + (var35 ? 17.5F : 5.0F),
            var25 + 7.5F,
            5.4F,
            Col.alpha(var34, var11)
         );
      }

      if (this.pickPlaylistOpen) {
         this.drawPlaylistPickerOverlay(var1, this.px + 10.0F, var25, var2 - 12.0F, var23 + 24.0F, var7, var9, var11);
      }

      float var77 = var25 + var23 + 7.0F;
      String var73 = var4 == null ? (this.cachedNothingTitle != null ? this.cachedNothingTitle : "Tidak ada musik") : var4.title;
      String var74 = var4 == null ? (this.cachedNothingSub != null ? this.cachedNothingSub : "") : var4.artist;
      Gfx.textCentered(var1, Gfx.ellipsize(var73, Ui.FB, 11.2F, var2 - 18.0F), Ui.FB, var26, var77, 11.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var11));
      Gfx.textCentered(var1, Gfx.ellipsize(var74, Ui.F, 7.6F, var2 - 18.0F), Ui.F, var26, var77 + 13.5F, 7.6F, Col.alpha(ThemeRenderer.getTextMuted(), var11));
      this.barW = var2 - 34.0F;
      this.barX = var26 - this.barW / 2.0F;
      this.barY = var77 + 26.5F;
      long var78 = var4 == null ? 0L : var4.durationMs;
      boolean var79 = var78 > 0L && Ui.inside(var7, var9, this.barX - 4.0F, this.barY - 6.0F, this.barW + 8.0F, 12.0F);
      this.barHover = Anim.approach(this.barHover, !var79 && !this.seeking ? 0.0F : 1.0F, 14.0F);
      float var72 = var78 > 0L ? Math.max(0.0F, Math.min(1.0F, (float)var5 / (float)var78)) : 0.0F;
      if (this.seeking) {
         var72 = this.seekFrac;
      } else if (this.seekFrac >= 0.0F && System.currentTimeMillis() - this.seekSentAt < 900L) {
         var72 = this.seekFrac;
      } else {
         this.seekFrac = -1.0F;
      }

      float var71 = 3.0F + this.barHover * 1.2F;
      Gfx.round(var1, this.barX, this.barY - var71 / 2.0F, this.barW, var71, var71 / 2.0F, Col.alpha(822083583, var11));
      if (var72 > 0.0F) {
         if (var12) {
            Gfx.round(var1, this.barX, this.barY - var71 / 2.0F, Math.max(var71, this.barW * var72), var71, var71 / 2.0F, Col.alpha(var13.a(), var11));
         } else {
            Gfx.roundGradient(
               var1,
               this.barX,
               this.barY - var71 / 2.0F,
               Math.max(var71, this.barW * var72),
               var71,
               var71 / 2.0F,
               Col.alpha(var13.a(), var11),
               Col.alpha(var13.b(), var11)
            );
         }
      }

      float var39 = 3.2F + this.barHover * 1.6F;
      if (!var12 && this.barHover > 0.02F) {
         Gfx.glow(
            var1,
            this.barX + this.barW * var72 - var39,
            this.barY - var39,
            var39 * 2.0F,
            var39 * 2.0F,
            var39,
            3.0F,
            Col.alpha(var13.a(), var11 * 0.4F * this.barHover)
         );
      }

      Gfx.circle(var1, this.barX + this.barW * var72, this.barY, var39, Col.alpha(-1, var11 * (0.6F + 0.4F * this.barHover)));
      long var40 = var78 > 0L ? (long)(var72 * (float)var78) : Math.max(0L, var5);
      long var42 = Math.max(0L, var40 / 1000L);
      long var44 = var78 > 0L ? var78 / 1000L : -1L;
      if (var42 != this.cachedPosSec || var44 != this.cachedDurSec) {
         this.cachedPosSec = var42;
         this.cachedDurSec = var44;
         this.cachedPosStr = Gfx.formatTime(var40);
         this.cachedDurStr = var78 > 0L ? Gfx.formatTime(var78) : "--:--";
         this.cachedCombinedStr = this.cachedPosStr + " / " + this.cachedDurStr;
      }

      Gfx.text(var1, this.cachedPosStr, Ui.F, this.barX, this.barY + 5.0F, 6.2F, Col.alpha(this.seeking ? -856070 : -9541498, var11));
      Gfx.text(
         var1,
         this.cachedDurStr,
         Ui.F,
         this.barX + this.barW - Gfx.textWidth(this.cachedDurStr, Ui.F, 6.2F),
         this.barY + 5.0F,
         6.2F,
         Col.alpha(ThemeRenderer.getTextMuted(), var11)
      );
      this.tbH = 12.5F;
      this.tbY = this.barY + 14.0F;
      String var48 = this.editing ? this.timeText + (System.currentTimeMillis() / 450L % 2L == 0L ? "|" : " ") : this.cachedCombinedStr;
      this.tbW = Math.max(62.0F, Gfx.textWidth(var48, Ui.FB, 6.6F) + 16.0F);
      this.tbX = var26 - this.tbW / 2.0F;
      this.jW = 24.0F;
      this.mX = this.tbX - this.jW - 5.0F;
      this.pX = this.tbX + this.tbW + 5.0F;
      boolean var49 = Ui.inside(var7, var9, this.tbX, this.tbY, this.tbW, this.tbH);
      this.timeHover = Anim.approach(this.timeHover, !var49 && !this.editing ? 0.0F : 1.0F, 14.0F);
      Gfx.round(var1, this.tbX, this.tbY, this.tbW, this.tbH, 6.0F, Col.alpha(Col.lerp(620756991, 956301311, this.timeHover), var11));
      Gfx.roundOutline(
         var1, this.tbX, this.tbY, this.tbW, this.tbH, 6.0F, this.editing ? 1.0F : 0.5F, Col.alpha(this.editing ? ThemeRenderer.getAccent() : 553648127, var11)
      );
      Gfx.textCentered(var1, var48, Ui.FB, var26, this.tbY + (this.tbH - 6.6F) / 2.0F, 6.6F, Col.alpha(this.editing ? -1 : -6515020, var11));

      for (int var50 = 0; var50 < 2; var50++) {
         float var51 = var50 == 0 ? this.mX : this.pX;
         boolean var16 = Ui.inside(var7, var9, var51, this.tbY, this.jW, this.tbH);
         Gfx.round(var1, var51, this.tbY, this.jW, this.tbH, 6.0F, Col.alpha(var16 ? 956301311 : 553648127, var11));
         Gfx.textCentered(
            var1,
            var50 == 0 ? "-10" : "+10",
            Ui.FB,
            var51 + this.jW / 2.0F,
            this.tbY + (this.tbH - 6.2F) / 2.0F,
            6.2F,
            Col.alpha(ThemeRenderer.getTextMuted(), var11)
         );
      }

      float var80 = Math.min(this.py + this.ph - 62.0F, this.tbY + this.tbH + 21.0F);
      this.ctlMid = var26;
      this.ctlY = var80;
      boolean var81 = NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle();
      boolean var70 = Ui.inside(var7, var9, var26 - 72.0F - 10.0F, var80 - 10.0F, 20.0F, 20.0F);
      this.btnHover[4] = Anim.approach(this.btnHover[4], var70 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[4] = Anim.approach(this.btnPress[4], 0.0F, 9.0F);
      int var52 = var81 ? -14756000 : Col.lerp(-2434342, -1, this.btnHover[4]);
      Gfx.circle(var1, var26 - 72.0F, var80, 9.5F, Col.alpha(var70 ? 855638015 : 419430399, var11));
      Gfx.textCentered(var1, "SHF", Ui.FB, var26 - 72.0F, var80 - 2.8F, 5.4F, Col.alpha(var52, var11));
      if (var81) {
         Gfx.circle(var1, var26 - 72.0F, var80 + 10.5F, 1.2F, Col.alpha(-14756000, var11));
      }

      this.button(var1, 0, var26 - 40.0F, var80, 12.0F, "prev", false, var7, var9, var11, var12);
      this.button(var1, 1, var26, var80, 16.5F, !var76 && (var4 == null || !var4.playing) ? "play" : "pause", true, var7, var9, var11, var12);
      this.button(var1, 2, var26 + 40.0F, var80, 12.0F, "next", false, var7, var9, var11, var12);
      int var53 = var3.repeat();
      int var54 = -14756000;
      boolean var55 = Ui.inside(var7, var9, var26 + 72.0F - 9.0F, var80 - 9.0F, 18.0F, 18.0F);
      if (var55 && this.btnHover[3] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.2F);
      }

      this.btnHover[3] = Anim.approach(this.btnHover[3], var55 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[3] = Anim.approach(this.btnPress[3], 0.0F, 9.0F);
      float var56 = 9.0F * (1.0F + this.btnHover[3] * 0.08F - this.btnPress[3] * 0.14F);
      int var57 = var53 == 0 ? Col.lerp(-2434342, -1, this.btnHover[3]) : var54;
      Icons.draw(var1, var53 == 1 ? "repeat_one" : "repeat", var26 + 72.0F, var80 - 0.5F, var56 * 1.3F, Col.alpha(var57, var11));
      if (var53 != 0) {
         Gfx.circle(var1, var26 + 72.0F, var80 + var56 + 1.5F, 1.2F, Col.alpha(var54, var11));
      }

      this.vY = var80 + 23.0F;
      this.vW = var2 - 70.0F;
      this.vX = var26 - this.vW / 2.0F + 8.0F;
      this.iconX = this.vX - 14.0F;
      float var58 = AppVolume.get();
      if (!this.volDrag) {
         this.volShown = var58;
      }

      boolean var59 = this.volShown >= 0.0F;
      boolean var60 = var59 && Ui.inside(var7, var9, this.vX - 4.0F, this.vY - 6.0F, this.vW + 8.0F, 12.0F);
      this.volHover = Anim.approach(this.volHover, !var60 && !this.volDrag ? 0.0F : 1.0F, 14.0F);
      boolean var61 = AppVolume.muted();
      Icons.draw(
         var1, !var61 && (!var59 || !(this.volShown < 0.01F)) ? "volume" : "mute", this.iconX, this.vY, 9.0F, Col.alpha(var59 ? -856070 : -9541498, var11)
      );
      if (var59) {
         float var15 = 3.0F + this.volHover * 1.2F;
         float var14 = var61 ? 0.0F : this.volShown;
         Gfx.round(var1, this.vX, this.vY - var15 / 2.0F, this.vW, var15, var15 / 2.0F, Col.alpha(822083583, var11));
         if (var14 > 0.0F) {
            Gfx.round(var1, this.vX, this.vY - var15 / 2.0F, Math.max(var15, this.vW * var14), var15, var15 / 2.0F, Col.alpha(-1, var11 * 0.85F));
         }

         Gfx.circle(var1, this.vX + this.vW * var14, this.vY, 3.0F + this.volHover * 1.4F, Col.alpha(-1, var11));
         int var62 = Math.round(var14 * 100.0F);
         if (var62 != this.cachedVolPct) {
            this.cachedVolPct = var62;
            this.cachedVolStr = var62 + "%";
         }

         Gfx.text(var1, this.cachedVolStr, Ui.F, this.vX + this.vW + 6.0F, this.vY - 3.1F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var11));
      } else {
         Gfx.text(
            var1, this.cachedVolNone != null ? this.cachedVolNone : "", Ui.F, this.vX, this.vY - 3.1F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var11)
         );
      }

      float var69 = this.vY + 10.0F;
      float var68 = this.px + 14.0F;
      float var82 = var2 - 20.0F;
      float var63 = Math.min(48.0F, var82 * 0.3F);
      float var64 = var82 - var63 - 4.0F;
      boolean var65 = Ui.inside(var7, var9, var68, var69, var64, 14.5F);
      boolean var66 = Ui.inside(var7, var9, var68 + var64 + 4.0F, var69, var63, 14.5F);
      int var67 = ThemeRenderer.getAccent();
      Gfx.round(
         var1,
         var68,
         var69,
         var64,
         14.5F,
         6.5F,
         Col.alpha(this.pickPlaylistOpen ? var67 : (var65 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var11)
      );
      Gfx.roundOutline(var1, var68, var69, var64, 14.5F, 6.5F, 0.5F, Col.alpha(this.pickPlaylistOpen ? var67 : 654311423, var11));
      Gfx.textCentered(
         var1,
         Ui.tr(this.pickPlaylistOpen ? "lyricszymu.playlist.close_picker" : "lyricszymu.playlist.add"),
         Ui.FB,
         var68 + var64 / 2.0F,
         var69 + 4.0F,
         5.8F,
         Col.alpha(this.pickPlaylistOpen ? -16052716 : -856070, var11)
      );
      Gfx.round(var1, var68 + var64 + 4.0F, var69, var63, 14.5F, 6.5F, Col.alpha(var66 ? var67 : ThemeRenderer.getSurfaceAltBg(), var11));
      Gfx.textCentered(var1, Ui.tr("lyricszymu.playlist.quick_add"), Ui.FB, var68 + var64 + 4.0F + var63 / 2.0F, var69 + 4.0F, 5.8F, Col.alpha(var66 ? -16052716 : -6515020, var11));
   }

   private void drawPlaylistPickerOverlay(class_332 var1, float var2, float var3, float var4, float var5, double var6, double var8, float var10) {
      Gfx.round(var1, var2, var3, var4, var5, 8.0F, Col.alpha(-15593447, Math.min(1.0F, var10 * 0.96F)));
      Gfx.roundOutline(var1, var2, var3, var4, var5, 8.0F, 0.8F, Col.alpha(ThemeRenderer.getAccent(), var10 * 0.85F));
      Gfx.text(var1, Ui.tr("lyricszymu.playlist.choose_target"), Ui.FB, var2 + 7.0F, var3 + 6.0F, 6.4F, Col.alpha(-856070, var10));
      boolean var12 = Ui.inside(var6, var8, var2 + var4 - 18.0F, var3 + 3.0F, 15.0F, 13.0F);
      Gfx.round(var1, var2 + var4 - 18.0F, var3 + 3.0F, 15.0F, 13.0F, 4.0F, Col.alpha(var12 ? -2349530 : ThemeRenderer.getSurfaceBg(), var10));
      Gfx.textCentered(var1, "X", Ui.FB, var2 + var4 - 10.5F, var3 + 6.0F, 6.0F, Col.alpha(-1, var10));
      List var13 = PlaylistManager.get().playlists();
      float var14 = var3 + 20.0F;
      float var15 = Math.max(24.0F, var5 - 42.0F);
      var1.method_44379((int)var2 + 4, (int)var14, (int)Math.ceil(var2 + var4 - 4.0F), (int)Math.ceil(var14 + var15));
      if (var13.isEmpty()) {
         Gfx.textCentered(var1, Ui.tr("lyricszymu.playlist.empty"), Ui.F, var2 + var4 / 2.0F, var14 + var15 / 2.0F - 3.0F, 6.0F, Col.alpha(-6515020, var10));
      } else {
         float var11 = 16.0F;
         float var16 = Math.max(0.0F, var13.size() * (var11 + 2.0F) - var15);
         this.plPickScroll = Math.max(0.0F, Math.min(var16, this.plPickScroll));

         for (int var17 = 0; var17 < var13.size(); var17++) {
            float var18 = var14 + var17 * (var11 + 2.0F) - this.plPickScroll;
            if (!(var18 + var11 < var14) && !(var18 > var14 + var15)) {
               PlaylistManager.Playlist var19 = (PlaylistManager.Playlist)var13.get(var17);
               boolean var20 = Ui.inside(var6, var8, var2 + 5.0F, var18, var4 - 10.0F, var11);
               Gfx.round(
                  var1,
                  var2 + 5.0F,
                  var18,
                  var4 - 10.0F,
                  var11,
                  5.0F,
                  Col.alpha(var20 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var10)
               );
               Gfx.text(var1, Gfx.ellipsize(var19.name, Ui.FB, 6.2F, var4 - 42.0F), Ui.FB, var2 + 10.0F, var18 + 4.8F, 6.2F, Col.alpha(-856070, var10));
               Gfx.text(var1, "+" + var19.tracks.size(), Ui.F, var2 + var4 - 26.0F, var18 + 4.8F, 5.8F, Col.alpha(ThemeRenderer.getAccent(), var10));
            }
         }
      }

      var1.method_44380();
      float var21 = var3 + var5 - 18.0F;
      boolean var22 = Ui.inside(var6, var8, var2 + 5.0F, var21, var4 - 10.0F, 14.0F);
      Gfx.round(
         var1,
         var2 + 5.0F,
         var21,
         var4 - 10.0F,
         14.0F,
         5.0F,
         Col.alpha(var22 ? Col.brighten(ThemeRenderer.getAccent(), 0.1F) : ThemeRenderer.getAccent(), var10)
      );
      Gfx.textCentered(var1, "+ Buat Baru & Simpan", Ui.FB, var2 + var4 / 2.0F, var21 + 3.8F, 5.8F, Col.alpha(-16052716, var10));
   }

   private void drawLeftPlaylists(class_332 var1, float var2, MediaManager var3, Track var4, double var5, double var7, float var9, Themes.Theme var10) {
      float var20 = this.px + 10.0F;
      float var21 = this.py + 31.0F;
      float var22 = var2 - 12.0F;
      float var23 = this.ph - 49.0F;
      int var24 = ThemeRenderer.getAccent();
      PlaylistManager var25 = PlaylistManager.get();
      var1.method_44379((int)var20 - 2, (int)var21 - 1, (int)Math.ceil(var20 + var22 + 2.0F), (int)Math.ceil(var21 + var23 + 1.0F));
      float var26 = 29.0F;
      float privacyWidth = 25.0F;
      float importModeWidth = 25.0F;
      float var27 = var22 - var26 - privacyWidth - importModeWidth - 12.0F;
      Gfx.round(var1, var20, var21, var27, 16.0F, 5.5F, Col.alpha(ThemeRenderer.getInputBg(), var9));
      boolean playlistInputFocused = this.plNameFocused || this.plImportFocused;
      Gfx.roundOutline(var1, var20, var21, var27, 16.0F, 5.5F, playlistInputFocused ? 1.0F : 0.5F, Col.alpha(playlistInputFocused ? var24 : 654311423, var9));
      String var28 = this.plImportFocused
         ? (this.plImportUrl.isEmpty() && !playlistInputFocused ? "URL playlist YouTube..." : this.plImportUrl + (System.currentTimeMillis() / 450L % 2L == 0L ? "|" : ""))
         : (this.plNewName.isEmpty() && !this.plNameFocused
            ? "Nama playlist baru..."
            : this.plNewName + (this.plNameFocused && System.currentTimeMillis() / 450L % 2L == 0L ? "|" : ""));
      Gfx.text(
         var1,
         Gfx.ellipsize(var28, Ui.F, 6.0F, var27 - 8.0F),
         Ui.F,
         var20 + 5.0F,
         var21 + 5.0F,
         6.0F,
         Col.alpha(this.plNewName.isEmpty() && !this.plNameFocused ? -9541498 : -856070, var9)
      );
      boolean var29 = Ui.inside(var5, var7, var20 + var27 + 4.0F, var21, var26, 16.0F);
      Gfx.round(var1, var20 + var27 + 4.0F, var21, var26, 16.0F, 5.5F, Col.alpha(var29 ? Col.brighten(var24, 0.1F) : var24, var9));
      Gfx.textCentered(var1, this.plImportFocused ? "IMP" : "+ Buat", Ui.FB, var20 + var27 + 4.0F + var26 / 2.0F, var21 + 4.8F, 5.6F, Col.alpha(-16052716, var9));
      boolean importModeHover = Ui.inside(var5, var7, var20 + var27 + var26 + 8.0F, var21, importModeWidth, 16.0F);
      Gfx.round(var1, var20 + var27 + var26 + 8.0F, var21, importModeWidth, 16.0F, 5.5F,
         Col.alpha(this.plImportFocused ? (importModeHover ? Col.brighten(var24, 0.1F) : var24)
            : (importModeHover ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceAltBg()), var9));
      Gfx.textCentered(var1, this.plImportFocused ? "TXT" : "YT", Ui.FB,
         var20 + var27 + var26 + 8.0F + importModeWidth / 2.0F, var21 + 4.8F, 5.4F,
         Col.alpha(this.plImportFocused ? -1 : ThemeRenderer.getTextMuted(), var9));
      PlaylistManager.Playlist privacyTarget = var25.selectedPlaylist();
      float privacyX = var20 + var27 + var26 + importModeWidth + 12.0F;
      boolean privacyHover = Ui.inside(var5, var7, privacyX, var21, privacyWidth, 16.0F);
      Gfx.round(var1, privacyX, var21, privacyWidth, 16.0F, 5.5F,
         Col.alpha(privacyTarget != null && privacyTarget.isPublic ? (privacyHover ? Col.brighten(var24, 0.1F) : var24)
            : (privacyHover ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceAltBg()), var9));
      Gfx.textCentered(var1, privacyTarget != null && privacyTarget.isPublic ? "PUB" : "PRI", Ui.FB,
         privacyX + privacyWidth / 2.0F, var21 + 4.8F, 5.4F,
         Col.alpha(privacyTarget != null && privacyTarget.isPublic ? -1 : ThemeRenderer.getTextMuted(), var9));
      List var30 = var25.playlists();
      PlaylistManager.Playlist var31 = var25.selectedPlaylist();
      float var32 = var21 + 19.0F;
      float var33 = 54.0F;
      Gfx.round(var1, var20, var32, var22, var33, 7.0F, Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      var1.method_44379((int)var20 + 2, (int)var32 + 2, (int)Math.ceil(var20 + var22 - 2.0F), (int)Math.ceil(var32 + var33 - 2.0F));
      if (var30.isEmpty()) {
         Gfx.textCentered(
            var1, "Kosong \u2014 ketik nama & + Buat", Ui.F, var20 + var22 / 2.0F, var32 + 23.0F, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      } else {
         float var19 = 15.5F;
         float var18 = Math.max(0.0F, var30.size() * (var19 + 2.0F) - (var33 - 4.0F));
         this.plListScroll = Math.max(0.0F, Math.min(var18, this.plListScroll));

         for (int var34 = 0; var34 < var30.size(); var34++) {
            float var17 = var32 + 3.0F + var34 * (var19 + 2.0F) - this.plListScroll;
            if (!(var17 + var19 < var32) && !(var17 > var32 + var33)) {
               PlaylistManager.Playlist var35 = (PlaylistManager.Playlist)var30.get(var34);
               boolean var16 = var31 != null && var31.id.equals(var35.id);
               boolean var15 = var35.id.equals(NativeAudioPlayer.get().activePlaylistId()) && NativeAudioPlayer.get().isActive();
               float var36 = 14.0F;
               float var37 = var22 - var36 - 8.0F;
               boolean var38 = Ui.inside(var5, var7, var20 + 3.0F, var17, var37, var19);
               boolean var14 = Ui.inside(var5, var7, var20 + 5.0F + var37, var17, var36, var19);
               Gfx.round(
                  var1,
                  var20 + 3.0F,
                  var17,
                  var37,
                  var19,
                  4.5F,
                  Col.alpha(
                     var16 ? Col.lerp(ThemeRenderer.getSurfaceBg(), var24, 0.25F) : (var38 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
                     var9
                  )
               );
               if (var16) {
                  Gfx.roundOutline(var1, var20 + 3.0F, var17, var37, var19, 4.5F, 0.7F, Col.alpha(var24, var9));
               }

               Gfx.text(
                  var1,
                  Gfx.ellipsize(var35.name, Ui.FB, 5.8F, var37 - 34.0F),
                  Ui.FB,
                  var20 + 7.0F,
                  var17 + 4.5F,
                  5.8F,
                  Col.alpha(var15 ? var24 : -856070, var9)
               );
               Gfx.text(var1, var35.tracks.size() + " lg", Ui.F, var20 + var37 - 22.0F, var17 + 4.5F, 5.4F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
               Gfx.round(var1, var20 + 5.0F + var37, var17, var36, var19, 4.5F, Col.alpha(var14 ? -2349530 : ThemeRenderer.getSurfaceAltBg(), var9));
               Gfx.textCentered(var1, "X", Ui.FB, var20 + 5.0F + var37 + var36 / 2.0F, var17 + 4.5F, 5.4F, Col.alpha(-1, var9));
            }
         }
      }

      var1.method_44380();
      float var61 = var32 + var33 + 3.0F;
      float var60 = 15.5F;
      float var62 = var22 * 0.44F;
      float var59 = 28.0F;
      float var63 = var22 - var62 - var59 - 6.0F;
      boolean var58 = Ui.inside(var5, var7, var20, var61, var62, var60);
      Gfx.round(var1, var20, var61, var62, var60, 5.5F, Col.alpha(var58 ? Col.brighten(var24, 0.1F) : var24, var9));
      Gfx.textCentered(var1, Ui.tr("lyricszymu.playlist.play"), Ui.FB, var20 + var62 / 2.0F, var61 + 4.5F, 5.8F, Col.alpha(-16052716, var9));
      boolean var57 = NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle();
      boolean var64 = Ui.inside(var5, var7, var20 + var62 + 3.0F, var61, var59, var60);
      Gfx.round(
         var1,
         var20 + var62 + 3.0F,
         var61,
         var59,
         var60,
         5.5F,
         Col.alpha(var57 ? -14756000 : (var64 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var9)
      );
      Gfx.textCentered(var1, "SHF", Ui.FB, var20 + var62 + 3.0F + var59 / 2.0F, var61 + 4.5F, 5.6F, Col.alpha(var57 ? -1 : -6515020, var9));
      int var65 = var3.repeat();
      String var66 = var65 == 1 ? "RPT:1" : (var65 == 2 ? "RPT:All" : "RPT:Off");
      boolean var56 = Ui.inside(var5, var7, var20 + var62 + var59 + 6.0F, var61, var63, var60);
      Gfx.round(
         var1,
         var20 + var62 + var59 + 6.0F,
         var61,
         var63,
         var60,
         5.5F,
         Col.alpha(var65 != 0 ? -14756000 : (var56 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var9)
      );
      Gfx.textCentered(var1, var66, Ui.FB, var20 + var62 + var59 + 6.0F + var63 / 2.0F, var61 + 4.5F, 5.6F, Col.alpha(var65 != 0 ? -1 : -6515020, var9));
      float var39 = var61 + var60 + 4.0F;
      String var40 = var31 != null ? Gfx.ellipsize(var31.name + " (" + var31.tracks.size() + ")", Ui.FB, 5.8F, var22) : Ui.tr("lyricszymu.playlist.empty");
      Gfx.text(var1, var40, Ui.FB, var20 + 2.0F, var39, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      float var41 = var39 + 10.0F;
      float var42 = var21 + var23 - 25.0F;
      float var43 = Math.max(30.0F, var42 - var41 - 3.0F);
      Gfx.round(var1, var20, var41, var22, var43, 7.0F, Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      var1.method_44379((int)var20 + 2, (int)var41 + 2, (int)Math.ceil(var20 + var22 - 2.0F), (int)Math.ceil(var41 + var43 - 2.0F));
      if (var31 != null && !var31.tracks.isEmpty()) {
         float var13 = 21.0F;
         float var44 = Math.max(0.0F, var31.tracks.size() * (var13 + 2.0F) - (var43 - 4.0F));
         this.plTrackScroll = Math.max(0.0F, Math.min(var44, this.plTrackScroll));
         NativeAudioPlayer.NativeTrack var45 = NativeAudioPlayer.get().activeTrack();
         boolean var46 = var31.id.equals(NativeAudioPlayer.get().activePlaylistId()) && NativeAudioPlayer.get().isActive();

         for (int var12 = 0; var12 < var31.tracks.size(); var12++) {
            float var11 = var41 + 3.0F + var12 * (var13 + 2.0F) - this.plTrackScroll;
            if (!(var11 + var13 < var41) && !(var11 > var41 + var43)) {
               PlaylistManager.PlaylistTrack var47 = var31.tracks.get(var12);
               boolean var48 = var46 && var45 != null && var45.key().equals(var47.key());
               float var49 = 14.0F;
               float var50 = var22 - var49 - 8.0F;
               boolean var51 = Ui.inside(var5, var7, var20 + 3.0F, var11, var50, var13);
               boolean var52 = Ui.inside(var5, var7, var20 + 5.0F + var50, var11, var49, var13);
               Gfx.round(
                  var1,
                  var20 + 3.0F,
                  var11,
                  var50,
                  var13,
                  4.5F,
                  Col.alpha(
                     var48 ? Col.lerp(ThemeRenderer.getSurfaceBg(), var24, 0.3F) : (var51 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
                     var9
                  )
               );
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var12 + 1 + ". " + var47.title, Ui.FB, 5.8F, var50 - 8.0F),
                  Ui.FB,
                  var20 + 6.0F,
                  var11 + 3.2F,
                  5.8F,
                  Col.alpha(var48 ? var24 : -856070, var9)
               );
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var47.artist + " \u2022 " + var47.platform, Ui.F, 5.2F, var50 - 8.0F),
                  Ui.F,
                  var20 + 6.0F,
                  var11 + 11.8F,
                  5.2F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var9)
               );
               Gfx.round(var1, var20 + 5.0F + var50, var11, var49, var13, 4.5F, Col.alpha(var52 ? -2349530 : ThemeRenderer.getSurfaceAltBg(), var9));
               Gfx.textCentered(var1, "X", Ui.FB, var20 + 5.0F + var50 + var49 / 2.0F, var11 + 7.2F, 5.4F, Col.alpha(-1, var9));
            }
         }
      } else {
         Gfx.textCentered(
            var1,
            "Ketuk +PL atau + Add to Playlist",
            Ui.F,
            var20 + var22 / 2.0F,
            var41 + var43 / 2.0F - 3.0F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      }

      var1.method_44380();
      float var55 = (var22 - 9.0F) / 4.0F;
      boolean var67 = NativeAudioPlayer.get().isPlaying() || var4 != null && var4.playing;

      for (int var68 = 0; var68 < 4; var68++) {
         float var53 = var20 + var68 * (var55 + 3.0F);
         boolean var54 = Ui.inside(var5, var7, var53, var42, var55, 13.5F);
         String var70 = var68 == 0 ? "< Prev" : (var68 == 1 ? (var67 ? "Pause" : "Play") : (var68 == 2 ? "Next >" : "+ Aktif"));
         Gfx.round(
            var1,
            var53,
            var42,
            var55,
            13.5F,
            4.5F,
            Col.alpha(
               var68 == 3
                  ? (var54 ? Col.brighten(var24, 0.1F) : ThemeRenderer.getSurfaceAltBg())
                  : (var54 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
               var9
            )
         );
         Gfx.textCentered(var1, var70, Ui.FB, var53 + var55 / 2.0F, var42 + 3.5F, 5.4F, Col.alpha(var68 == 3 ? var24 : -658970, var9));
      }

      String var69 = var25.statusNotice();
      if (NativeAudioPlayer.get().isActive() && !NativeAudioPlayer.get().statusMessage().isEmpty()) {
         var69 = NativeAudioPlayer.get().statusMessage();
      }

      if (var69 == null || var69.isEmpty()) {
         var69 = "Ketuk lagu untuk memutar penuh dari 00:00";
      }

      Gfx.text(var1, Gfx.ellipsize(var69, Ui.F, 5.4F, var22), Ui.F, var20 + 1.0F, var21 + var23 - 8.5F, 5.4F, Col.alpha(var24, var9));
      var1.method_44380();
   }

   private NativeMusicHub.Channel channelForTab() {
      return switch (this.panelTab) {
         case 2 -> NativeMusicHub.Channel.YTMUSIC;
         case 3 -> NativeMusicHub.Channel.LOCAL;
         default -> NativeMusicHub.Channel.SPOTIFY;
      };
   }

   private void drawPanelTabs(class_332 var1, double var2, double var4, float var6) {
      boolean var9 = ThemeRenderer.isLiquidGlass();
      int var10 = ThemeRenderer.getAccent();
      float var11 = 8.0F;
      float var12 = this.ly + 6.0F;
      float var13 = 16.0F;
      float var14 = 50.0F;
      float var15 = this.lw - var11 * 2.0F - var14 - 6.0F;
      long var16 = System.currentTimeMillis();
      if (this.cachedQSize < 0 || this.panelTab == 4 || var16 - this.lastQCheckMs >= 200L) {
         this.lastQCheckMs = var16;
         int var18 = NativeAudioPlayer.get().queue().size();
         if (var18 != this.cachedQSize) {
            this.cachedQSize = var18;
            this.rightTabLabels[4] = "Q (" + var18 + ")";
         }
      }

      this.rightTabColors[0] = var10;
      this.rightTabColors[1] = -14829228;
      this.rightTabColors[2] = -1754827;
      this.rightTabColors[3] = -16337196;
      this.rightTabColors[4] = var10;
      float var29 = Math.min(64.0F, (var15 - 12.0F) / 5.0F);
      MediaManager var19 = MediaManager.get();
      boolean var20 = var19.isBuffering();
      String var21 = var19.connectingSource();

      for (int var22 = 0; var22 < 5; var22++) {
         float var23 = this.lx + var11 + var22 * (var29 + 3.0F);
         boolean var8 = this.panelTab == var22;
         boolean var24 = Ui.inside(var2, var4, var23, var12, var29, var13);
         ThemeRenderer.drawGlassActionPill(var1, var23, var12, var29, var13, 7.0F, var8, var24, false, this.rightTabColors[var22], var6);
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(this.rightTabLabels[var22], Ui.FB, 6.2F, var29 - 6.0F),
            Ui.FB,
            var23 + var29 / 2.0F,
            var12 + 4.5F,
            6.2F,
            Col.alpha(var9 ? (!var8 && !var24 ? -1906448 : -1) : (var8 ? -1 : -6515020), var6)
         );
         boolean var7 = var22 == 1 && (SpotifyWeb.busy() || var20 && "Spotify".equals(var21))
            || var22 == 2 && (NativeMusicHub.loading() || var20 && ("YT Music".equals(var21) || "YouTube".equals(var21)));
         if (var7) {
            float var26 = 0.55F + 0.45F * (float)Math.sin(Anim.seconds() * 5.2);
            Gfx.circle(var1, var23 + var29 - 5.5F, var12 + 5.0F, 2.0F, Col.alpha(var9 ? -4528387 : -10496, var6 * var26));
         }
      }

      float var30 = this.lx + this.lw - var14 - var11;
      boolean var27 = NativeAudioPlayer.get().isActive();
      boolean var28 = Ui.inside(var2, var4, var30, var12, var14, var13);
      ThemeRenderer.drawGlassActionPill(var1, var30, var12, var14, var13, 7.0F, var27, var28, var27, var27 ? -4645860 : ThemeRenderer.getSurfaceHoverBg(), var6);
      Gfx.textCentered(var1, var27 ? "Stop" : "App", Ui.FB, var30 + var14 / 2.0F, var12 + 4.5F, 6.2F, Col.alpha(-1, var6));
   }

   private float hubListTop() {
      return this.ly + 74.0F;
   }

   private float queueListTop() {
      return this.ly + 52.0F;
   }

   private float spotifySubListTop() {
      return this.ly + 51.0F;
   }

   private float rightListBottom() {
      return this.ly + this.lh - 18.0F;
   }

   private float getHubMaxScroll(NativeMusicHub.Channel var1, float var2) {
      List var3 = NativeMusicHub.tracks(var1);
      if (var3.isEmpty()) {
         return 0.0F;
      }

      float var4 = 29.0F;
      boolean var5 = var1 != NativeMusicHub.Channel.LOCAL && (NativeMusicHub.hasMore(var1) || NativeMusicHub.loadingMore(var1));
      float var6 = var5 ? 24.0F : 0.0F;
      float var7 = var3.size() * var4 - 3.0F + var6;
      return Math.max(0.0F, var7 - var2);
   }

   private float getQueueMaxScroll(float var1) {
      List var2 = NativeAudioPlayer.get().queue();
      if (var2.isEmpty()) {
         return 0.0F;
      }

      float var3 = 29.0F;
      float var4 = var2.size() * var3 - 3.0F;
      return Math.max(0.0F, var4 - var1);
   }

   private float getSpotifySubMaxScroll(float var1) {
      if ("devices".equals(SpotifyWeb.activeView())) {
         List var3 = SpotifyWeb.devices();
         return var3.isEmpty() ? 0.0F : Math.max(0.0F, var3.size() * 27.0F - 3.0F - var1);
      } else {
         List var2 = SpotifyWeb.items();
         return var2.isEmpty() ? 0.0F : Math.max(0.0F, var2.size() * 28.0F - 3.0F - var1);
      }
   }

   private void drawRightScrollbar(class_332 var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      if (!(var7 <= 1.0F) && !(var5 <= 16.0F)) {
         float var10 = var2 + var4 - 2.5F;
         float var11 = var5 + var7;
         float var12 = Math.max(16.0F, var5 * (var5 / var11));
         float var13 = Math.max(0.0F, Math.min(1.0F, var6 / var7));
         float var14 = var3 + var13 * (var5 - var12);
         Gfx.round(var1, var10, var3, 2.0F, var5, 1.0F, Col.alpha(687865855, var9));
         Gfx.round(var1, var10, var14, 2.0F, var12, 1.0F, Col.alpha(var8, var9 * 0.78F));
      }
   }

   private void drawNativeHubPanel(class_332 var1, float var2, float var3, double var4, double var6, float var8, NativeMusicHub.Channel var9) {
      boolean var13 = ThemeRenderer.isLiquidGlass();
      int var14 = var9 == NativeMusicHub.Channel.SPOTIFY ? -14829228 : (var9 == NativeMusicHub.Channel.YTMUSIC ? -1754827 : ThemeRenderer.getAccent());
      float var15 = this.lx + 10.0F;
      float var16 = this.lw - 20.0F;
      float var17 = var2 + 4.0F;
      float var18 = 38.0F;
      float var19 = 44.0F;
      float var20 = Math.max(60.0F, var16 - var18 - var19 - 8.0F);
      float var21 = 19.0F;
      if (var13) {
         if (Gfx.isUltraPerf()) {
            Gfx.round(var1, var15, var17, var20, var21, 6.0F, Col.alpha(671485212, var8));
            Gfx.roundOutline(
               var1, var15, var17, var20, var21, 6.0F, this.searchFocused ? 1.0F : 0.65F, Col.alpha(this.searchFocused ? -427961348 : 1392508927, var8)
            );
         } else {
            Gfx.roundGradient(var1, var15, var17, var20, var21, 6.0F, Col.alpha(671485212, var8), Col.alpha(470423080, var8));
            Gfx.roundOutlineSpecular(
               var1,
               var15,
               var17,
               var20,
               var21,
               6.0F,
               this.searchFocused ? 1.05F : 0.85F,
               Col.alpha(this.searchFocused ? -427961348 : 1392508927, var8),
               Col.alpha(this.searchFocused ? -1439121928 : 649783037, var8),
               Col.alpha(383842303, var8),
               0
            );
         }
      } else {
         Gfx.round(var1, var15, var17, var20, var21, 6.0F, Col.alpha(ThemeRenderer.getInputBg(), var8));
         Gfx.roundOutline(var1, var15, var17, var20, var21, 6.0F, this.searchFocused ? 1.0F : 0.5F, Col.alpha(this.searchFocused ? var14 : 654311423, var8));
      }

      String var22 = this.searchText.isEmpty()
         ? (
            var9 == NativeMusicHub.Channel.SPOTIFY
               ? "Cari lagu atau artis di Spotify..."
               : (var9 == NativeMusicHub.Channel.YTMUSIC ? "Cari lagu di YouTube Music..." : "Filter lagu HP (.mp3/.m4a/.ogg)...")
         )
         : this.searchText + (this.searchFocused && System.currentTimeMillis() / 450L % 2L == 0L ? "|" : "");
      Gfx.text(
         var1,
         Gfx.ellipsize(var22, Ui.F, 6.8F, var20 - 10.0F),
         Ui.F,
         var15 + 6.0F,
         var17 + 6.0F,
         6.8F,
         Col.alpha(this.searchText.isEmpty() ? (var13 ? -1433099336 : -9541498) : (var13 ? -1 : -856070), var8)
      );
      float var23 = var15 + var20 + 4.0F;
      boolean var24 = Ui.inside(var4, var6, var23, var17, var18, var21);
      ThemeRenderer.drawGlassActionPill(var1, var23, var17, var18, var21, 6.0F, true, var24, false, var14, var8);
      Gfx.textCentered(var1, "Cari", Ui.FB, var23 + var18 / 2.0F, var17 + 5.8F, 6.8F, Col.alpha(-1, var8));
      float var25 = var23 + var18 + 4.0F;
      boolean var26 = Ui.inside(var4, var6, var25, var17, var19, var21);
      ThemeRenderer.drawGlassActionPill(var1, var25, var17, var19, var21, 6.0F, false, var26, false, ThemeRenderer.getSurfaceAltBg(), var8);
      Gfx.textCentered(var1, "Tempel", Ui.FB, var25 + var19 / 2.0F, var17 + 5.8F, 6.6F, Col.alpha(-1, var8));
      var17 += var21 + 5.0F;
      float var27 = 15.0F;
      if (var9 == NativeMusicHub.Channel.SPOTIFY) {
         boolean var28 = SpotifyWeb.connected();
         String[] var29 = var28 ? SP_SUB_CONN : SP_SUB_ANON;
         int var30 = var29.length;
         float var31 = (var16 - (var30 - 1) * 4.0F) / var30;

         for (int var32 = 0; var32 < var30; var32++) {
            float var12 = var15 + var32 * (var31 + 4.0F);
            boolean var33 = var32 == 0 && !this.spotifyAccountSubmode;
            boolean var11 = Ui.inside(var4, var6, var12, var17, var31, var27);
            ThemeRenderer.drawGlassActionPill(var1, var12, var17, var31, var27, 7.0F, var33, var11, false, var14, var8);
            Gfx.textCentered(
               var1,
               var29[var32],
               Ui.FB,
               var12 + var31 / 2.0F,
               var17 + 4.2F,
               6.0F,
               Col.alpha(var13 ? (!var33 && !var11 ? -1906448 : -1) : (var33 ? -1 : -6515020), var8)
            );
         }
      } else if (var9 == NativeMusicHub.Channel.YTMUSIC) {
         float var86 = (var16 - 4.0F) / 2.0F;

         for (int var89 = 0; var89 < 2; var89++) {
            float var91 = var15 + var89 * (var86 + 4.0F);
            boolean var93 = Ui.inside(var4, var6, var91, var17, var86, var27);
            ThemeRenderer.drawGlassActionPill(var1, var91, var17, var86, var27, 7.0F, var89 == 0, var93, false, var14, var8);
            Gfx.textCentered(
               var1,
               YTM_SUB_LABELS[var89],
               Ui.FB,
               var91 + var86 / 2.0F,
               var17 + 4.2F,
               6.0F,
               Col.alpha(var13 ? (var89 != 0 && !var93 ? -1906448 : -1) : -6515020, var8)
            );
         }
      } else {
         boolean var87 = Ui.inside(var4, var6, var15, var17, var16, var27);
         ThemeRenderer.drawGlassActionPill(var1, var15, var17, var16, var27, 7.0F, false, var87, false, var14, var8);
         Gfx.textCentered(
            var1,
            "Scan Ulang Folder (/sdcard/Music & Download)",
            Ui.FB,
            var15 + var16 / 2.0F,
            var17 + 4.2F,
            6.0F,
            Col.alpha(var13 ? (var87 ? -1 : -1906448) : -6515020, var8)
         );
      }

      float var88 = this.rightListBottom();
      float var85;
      float var90 = Math.max(24.0F, var88 - (var85 = var17 + (var27 + 5.0F)));
      String var92 = var9.ordinal() + "|" + NativeMusicHub.lastQuery(var9);
      if (this.hubLastChannelIdx != var9.ordinal() || !var92.equals(this.hubLastQueryKey)) {
         this.hubLastChannelIdx = var9.ordinal();
         this.hubLastQueryKey = var92;
         this.hubScroll = 0.0F;
      }

      List var94 = NativeMusicHub.tracks(var9);
      if (NativeMusicHub.loading()) {
         Gfx.textCentered(
            var1,
            "Memuat katalog " + var9.label + "...",
            Ui.FB,
            var15 + var16 / 2.0F,
            var85 + var90 / 2.0F - 4.0F,
            8.2F,
            Col.alpha(var13 ? -3614744 : -6515020, var8)
         );
      } else if (var94.isEmpty()) {
         String var95 = var9 == NativeMusicHub.Channel.LOCAL
            ? "Belum ada file .mp3 / .m4a / .ogg di folder Music / Download HP."
            : "Ketik judul lagu di atas lalu tekan Cari.";
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var95, Ui.F, 7.0F, var16 - 10.0F),
            Ui.F,
            var15 + var16 / 2.0F,
            var85 + var90 / 2.0F - 4.0F,
            7.0F,
            Col.alpha(var13 ? -3614744 : -6515020, var8)
         );
      } else {
         float var96 = 26.0F;
         float var83 = 3.0F;
         float var98 = var96 + var83;
         boolean var82 = var9 != NativeMusicHub.Channel.LOCAL && NativeMusicHub.hasMore(var9);
         boolean var34 = var9 != NativeMusicHub.Channel.LOCAL && NativeMusicHub.loadingMore(var9);
         float var35 = this.getHubMaxScroll(var9, var90);
         this.hubScroll = Math.max(0.0F, Math.min(var35, this.hubScroll));
         if (var82 && !var34 && var35 > 0.0F && this.hubScroll >= var35 - var98 * 3.0F) {
            NativeMusicHub.loadMore(var9, null);
         }

         HubThumbCache.beginFrame();
         NativeAudioPlayer var36 = NativeAudioPlayer.get();
         NativeAudioPlayer.NativeTrack var37 = var36.activeTrack();
         boolean var38 = var36.isActive();
         String var39 = var38 && var37 != null ? var37.key() : null;
         int var40 = ThemeRenderer.getAccent();
         String var41 = var9 == NativeMusicHub.Channel.SPOTIFY ? "SP" : (var9 == NativeMusicHub.Channel.YTMUSIC ? "YT" : "HP");
         boolean var42 = var9 != NativeMusicHub.Channel.LOCAL;
         float var43 = var35 > 1.0F ? 5.0F : 0.0F;
         float var44 = var16 - var43;
         float var45 = 22.0F;
         float var46 = var42 ? 20.0F : 0.0F;
         float var47 = 21.0F;
         float var48 = 20.0F;
         float var49 = var44 - var45 - var48 - var47 - (var42 ? var46 + 12.0F : 9.0F);
         int var50 = Math.max(0, (int)Math.floor(this.hubScroll / var98) - 1);
         int var51 = Math.min(var94.size() - 1, (int)Math.ceil((this.hubScroll + var90) / var98) + 1);
         boolean var52 = var4 >= var15 && var4 <= var15 + var44 && var6 >= var85 && var6 <= var88 && !this.hubDragMoved;
         var1.method_44379((int)var15, (int)var85, (int)(var15 + var16), (int)var88);

         try {
            for (int var54 = var50; var54 <= var51; var54++) {
               NativeAudioPlayer.NativeTrack var56 = (NativeAudioPlayer.NativeTrack)var94.get(var54);
               float var57 = var85 + var54 * var98 - this.hubScroll;
               if (!(var57 + var96 < var85 - 4.0F) && !(var57 > var88 + 4.0F)) {
                  boolean var58 = var39 != null && var39.equals(var56.key());
                  float var59 = var15 + var49 + 3.0F;
                  float var60 = var59 + var48 + 3.0F;
                  float var61 = var60 + var47 + 3.0F;
                  float var62 = var42 ? var61 + var46 + 3.0F : var60 + var47 + 3.0F;
                  boolean var63 = var52 && Ui.inside(var4, var6, var15, var57, var49, var96);
                  boolean var64 = var52 && Ui.inside(var4, var6, var59, var57, var48, var96);
                  boolean var65 = var52 && Ui.inside(var4, var6, var60, var57, var47, var96);
                  boolean var66 = var52 && var42 && Ui.inside(var4, var6, var61, var57, var46, var96);
                  boolean var67 = var52 && Ui.inside(var4, var6, var62, var57, var45, var96);
                  ThemeRenderer.drawGlassRowCard(var1, var15, var57, var49, var96, 6.0F, var58, var63, var14, var8);
                  float var68 = 18.0F;
                  float var69 = var15 + 4.0F;
                  float var70 = var57 + (var96 - var68) / 2.0F;
                  boolean var71 = HubThumbCache.drawOrRequest(var1, var56.coverUrl, var69, var70, var68, var8);
                  if (!var71) {
                     if (var13) {
                        Gfx.round(var1, var69, var70, var68, var68, 4.0F, Col.alpha(var14, var8 * 0.45F));
                        Gfx.roundOutline(var1, var69, var70, var68, var68, 4.0F, 0.7F, Col.alpha(-1996488705, var8));
                     } else {
                        Gfx.round(var1, var69, var70, var68, var68, 4.0F, Col.alpha(var14, var8 * 0.9F));
                     }

                     Gfx.textCentered(var1, var41, Ui.FB, var69 + var68 / 2.0F, var70 + (var68 - 5.6F) / 2.0F, 5.6F, Col.alpha(-1, var8));
                  }

                  String var72 = var56.durationMs > 0L ? Gfx.formatTime(var56.durationMs) : "";
                  float var73 = var72.isEmpty() ? 0.0F : Gfx.textWidth(var72, Ui.F, 5.8F) + 6.0F;
                  float var74 = var49 - 28.0F - var73;
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var56.title, Ui.FB, 7.0F, var74),
                     Ui.FB,
                     var15 + 26.0F,
                     var57 + 4.5F,
                     7.0F,
                     Col.alpha(var13 ? (var58 ? -1 : -460036) : -856070, var8)
                  );
                  Object var55;
                  if (var56.album.isEmpty()) {
                     var55 = var56.artist;
                  } else {
                     var55 = this.subTitleCache.get(var56);
                     if (var55 == null) {
                        if (this.subTitleCache.size() > 160) {
                           this.subTitleCache.clear();
                        }

                        var55 = var56.artist + " \u2022 " + var56.album;
                        this.subTitleCache.put(var56, (String)var55);
                     }
                  }

                  Gfx.text(
                     var1,
                     Gfx.ellipsize((String)var55, Ui.F, 5.6F, var74),
                     Ui.F,
                     var15 + 26.0F,
                     var57 + 14.5F,
                     5.6F,
                     Col.alpha(var13 ? -4667428 : -6515020, var8)
                  );
                  if (!var72.isEmpty()) {
                     Gfx.text(
                        var1, var72, Ui.F, var15 + var49 - var73 + 2.0F, var57 + (var96 - 5.8F) / 2.0F, 5.8F, Col.alpha(var13 ? -3418655 : -9541498, var8)
                     );
                  }

                  ThemeRenderer.drawGlassActionPill(var1, var59, var57, var48, var96, 6.0F, var64, var64, false, var14, var8);
                  Gfx.textCentered(var1, "+Q", Ui.FB, var59 + var48 / 2.0F, var57 + (var96 - 5.8F) / 2.0F, 5.8F, Col.alpha(-1, var8));
                  ThemeRenderer.drawGlassActionPill(var1, var60, var57, var47, var96, 6.0F, var65, var65, false, var40, var8);
                  Gfx.textCentered(
                     var1, "+PL", Ui.FB, var60 + var47 / 2.0F, var57 + (var96 - 5.6F) / 2.0F, 5.6F, Col.alpha(var13 ? -1 : (var65 ? -16052716 : var40), var8)
                  );
                  if (var42) {
                     boolean var76 = LyricsZymuDownloader.isDownloading(var56);
                     boolean var77 = LyricsZymuDownloader.isDownloaded(var56);
                     String var75 = var77 ? "OK" : (var76 ? Math.round(LyricsZymuDownloader.progress(var56) * 100.0F) + "%" : "DL");
                     if (var13) {
                        if (var77) {
                           Gfx.roundGradient(var1, var61, var57, var46, var96, 6.0F, Col.alpha(1175501185, var8), Col.alpha(604345961, var8));
                           Gfx.roundOutlineSpecular(
                              var1,
                              var61,
                              var57,
                              var46,
                              var96,
                              6.0F,
                              0.85F,
                              Col.alpha(-1717046320, var8),
                              Col.alpha(1718544311, var8),
                              Col.alpha(674550681, var8),
                              0
                           );
                        } else {
                           ThemeRenderer.drawGlassActionPill(var1, var61, var57, var46, var96, 6.0F, var76 || var66, var66, false, var14, var8);
                        }

                        Gfx.textCentered(
                           var1,
                           var75,
                           Ui.FB,
                           var61 + var46 / 2.0F,
                           var57 + (var96 - 5.6F) / 2.0F,
                           5.6F,
                           Col.alpha(!var77 && !var76 && !var66 ? -1906448 : -1, var8)
                        );
                     } else {
                        int var78 = var77
                           ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), -11870592, 0.55F)
                           : (var76 ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), var14, 0.45F) : (var66 ? var14 : ThemeRenderer.getSurfaceBg()));
                        Gfx.round(var1, var61, var57, var46, var96, 6.0F, Col.alpha(var78, var8));
                        Gfx.textCentered(
                           var1,
                           var75,
                           Ui.FB,
                           var61 + var46 / 2.0F,
                           var57 + (var96 - 5.6F) / 2.0F,
                           5.6F,
                           Col.alpha(!var77 && !var76 && !var66 ? -6515020 : -1, var8)
                        );
                     }
                  }

                  ThemeRenderer.drawGlassActionPill(var1, var62, var57, var45, var96, 6.0F, false, var67, false, var14, var8);
                  Gfx.textCentered(
                     var1, "App", Ui.FB, var62 + var45 / 2.0F, var57 + (var96 - 5.6F) / 2.0F, 5.6F, Col.alpha(var13 ? (var67 ? -1 : -1906448) : -6515020, var8)
                  );
               }
            }

            float var53;
            if ((var82 || var34) && (var53 = var85 + var94.size() * var98 - this.hubScroll) + 21.0F >= var85 && var53 <= var88) {
               boolean var100 = var52 && !var34 && Ui.inside(var4, var6, var15, var53, var44, 21.0F);
               ThemeRenderer.drawGlassActionPill(var1, var15, var53, var44, 21.0F, 6.0F, var34, var100, false, var14, var8);
               String var101 = var34 ? "Memuat lebih banyak..." : "Muat Lebih Banyak (" + var94.size() + " lagu)";
               Gfx.textCentered(var1, var101, Ui.FB, var15 + var44 / 2.0F, var53 + 7.2F, 6.2F, Col.alpha(var13 ? -1 : -6515020, var8));
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var15, var85, var16, var90, this.hubScroll, var35, var14, var8);
      }

      String var97 = LyricsZymuDownloader.statusMessage();
      if (var97 == null || var97.isEmpty()) {
         var97 = PlaylistManager.get().statusNotice();
      }

      if (var97 == null || var97.isEmpty()) {
         var97 = NativeMusicHub.status();
      }

      String var10 = var94.isEmpty() ? "" : "Menampilkan " + var94.size() + " lagu";
      if (var97 == null || var97.isEmpty()) {
         var97 = var10.isEmpty() ? "Ketuk lagu untuk putar, atau +PL untuk simpan ke Playlist" : var10;
      }

      float var99 = var10.isEmpty() ? 0.0F : Gfx.textWidth(var10, Ui.F, 5.8F) + 8.0F;
      Gfx.text(
         var1,
         Gfx.ellipsize(var97, Ui.F, 6.0F, Math.max(40.0F, var16 - var99)),
         Ui.F,
         var15,
         this.ly + this.lh - 13.0F,
         6.0F,
         Col.alpha(var13 ? -4528387 : var14, var8)
      );
      if (!var10.isEmpty() && !var97.contains(var10)) {
         Gfx.text(var1, var10, Ui.F, var15 + var16 - var99 + 8.0F, this.ly + this.lh - 13.0F, 5.8F, Col.alpha(var13 ? -1906448 : -6515020, var8));
      }
   }

   private void drawQueuePanel(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
      boolean var9 = ThemeRenderer.isLiquidGlass();
      int var10 = ThemeRenderer.getAccent();
      float var11 = this.lx + 10.0F;
      float var12 = this.lw - 20.0F;
      float var13 = var2 + 4.0F;
      float var14 = (var12 - 4.0F) / 2.0F;
      float var15 = 16.0F;
      boolean var16 = Ui.inside(var4, var6, var11, var13, var14, var15);
      boolean var17 = Ui.inside(var4, var6, var11 + var14 + 4.0F, var13, var14, var15);
      ThemeRenderer.drawGlassActionPill(var1, var11, var13, var14, var15, 7.0F, false, var16, false, var10, var8);
      Gfx.textCentered(var1, Ui.tr("lyricszymu.queue.clear"), Ui.FB, var11 + var14 / 2.0F, var13 + 4.5F, 6.0F, Col.alpha(var9 ? (var16 ? -1 : -1906448) : -6515020, var8));
      ThemeRenderer.drawGlassActionPill(var1, var11 + var14 + 4.0F, var13, var14, var15, 7.0F, false, var17, true, -2349530, var8);
      Gfx.textCentered(
         var1, Ui.tr("lyricszymu.player.stop_native"), Ui.FB, var11 + var14 + 4.0F + var14 / 2.0F, var13 + 4.5F, 6.0F, Col.alpha(var9 ? (var17 ? -1 : -219739) : -6515020, var8)
      );
      float var18 = this.rightListBottom();
      float var41;
      float var19 = Math.max(24.0F, var18 - (var41 = var13 + (var15 + 6.0F)));
      List var20 = NativeAudioPlayer.get().queue();
      int var21 = NativeAudioPlayer.get().queueIndex();
      if (var20.isEmpty()) {
         Gfx.textCentered(
            var1,
            "Antrean kosong. Ketuk +Q di Spotify, YT Music, Musik HP, atau Playlist.",
            Ui.F,
            var11 + var12 / 2.0F,
            var41 + var19 / 2.0F - 4.0F,
            6.6F,
            Col.alpha(var9 ? -3614744 : -6515020, var8)
         );
      } else {
         float var22 = 26.0F;
         float var23 = var22 + 3.0F;
         float var24 = this.getQueueMaxScroll(var19);
         this.queueScroll = Math.max(0.0F, Math.min(var24, this.queueScroll));
         float var25 = var24 > 1.0F ? 5.0F : 0.0F;
         float var26 = var12 - var25;
         float var27 = 22.0F;
         float var28 = var26 - var27 - 3.0F;
         int var29 = Math.max(0, (int)Math.floor(this.queueScroll / var23) - 1);
         int var30 = Math.min(var20.size() - 1, (int)Math.ceil((this.queueScroll + var19) / var23) + 1);
         boolean var31 = var4 >= var11 && var4 <= var11 + var26 && var6 >= var41 && var6 <= var18 && !this.hubDragMoved;
         var1.method_44379((int)var11, (int)var41, (int)(var11 + var12), (int)var18);

         try {
            for (int var32 = var29; var32 <= var30; var32++) {
               NativeAudioPlayer.NativeTrack var33 = (NativeAudioPlayer.NativeTrack)var20.get(var32);
               float var34 = var41 + var32 * var23 - this.queueScroll;
               if (!(var34 + var22 < var41 - 4.0F) && !(var34 > var18 + 4.0F)) {
                  boolean var35 = var32 == var21 && NativeAudioPlayer.get().isActive();
                  boolean var36 = var31 && Ui.inside(var4, var6, var11, var34, var28, var22);
                  boolean var37 = var31 && Ui.inside(var4, var6, var11 + var28 + 3.0F, var34, var27, var22);
                  ThemeRenderer.drawGlassRowCard(var1, var11, var34, var28, var22, 6.0F, var35, var36, var10, var8);
                  Gfx.text(
                     var1,
                     var32 + 1 + ". " + Gfx.ellipsize(var33.title, Ui.FB, 7.2F, var28 - 24.0F),
                     Ui.FB,
                     var11 + 7.0F,
                     var34 + 4.5F,
                     7.2F,
                     Col.alpha(var9 ? (var35 ? -4528387 : -1) : (var35 ? var10 : -856070), var8)
                  );
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var33.artist + " \u2022 " + var33.platform, Ui.F, 5.8F, var28 - 20.0F),
                     Ui.F,
                     var11 + 7.0F,
                     var34 + 14.5F,
                     5.8F,
                     Col.alpha(var9 ? -4667428 : -6515020, var8)
                  );
                  ThemeRenderer.drawGlassActionPill(var1, var11 + var28 + 3.0F, var34, var27, var22, 6.0F, false, var37, true, -2349530, var8);
                  Gfx.textCentered(var1, "X", Ui.FB, var11 + var28 + 3.0F + var27 / 2.0F, var34 + (var22 - 6.0F) / 2.0F, 6.0F, Col.alpha(-1, var8));
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var11, var41, var12, var19, this.queueScroll, var24, var10, var8);
      }

      String var42 = NativeMusicHub.status();
      Gfx.text(
         var1,
         Gfx.ellipsize(var42 != null && !var42.isEmpty() ? var42 : "Total antrean: " + var20.size() + " lagu", Ui.F, 6.0F, var12),
         Ui.F,
         var11,
         this.ly + this.lh - 13.0F,
         6.0F,
         Col.alpha(var9 ? -4528387 : var10, var8)
      );
   }

   private void drawSpotifyWebSubPanel(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
      boolean var10 = ThemeRenderer.isLiquidGlass();
      int var11 = -14829228;
      float var12 = this.lx + 10.0F;
      float var13 = this.lw - 20.0F;
      float var14 = var2 + 4.0F;
      float var15 = (var13 - 16.0F) / 5.0F;
      float var16 = 15.0F;
      String var17 = SpotifyWeb.activeView();

      for (int var18 = 0; var18 < 5; var18++) {
         float var9 = var12 + var18 * (var15 + 4.0F);
         boolean var19 = var18 > 0 && SP_ACC_KEYS[var18].equals(var17);
         boolean var20 = Ui.inside(var4, var6, var9, var14, var15, var16);
         ThemeRenderer.drawGlassActionPill(var1, var9, var14, var15, var16, 7.0F, var19, var20, false, var11, var8);
         Gfx.textCentered(
            var1,
            SP_ACC_LABELS[var18],
            Ui.FB,
            var9 + var15 / 2.0F,
            var14 + 4.2F,
            5.8F,
            Col.alpha(var10 ? (!var19 && !var20 ? -1906448 : -1) : (var19 ? -1 : -6515020), var8)
         );
      }

      float var44 = this.rightListBottom();
      float var43;
      float var42 = Math.max(24.0F, var44 - (var43 = var14 + (var16 + 6.0F)));
      if (SpotifyWeb.busy()) {
         Gfx.textCentered(
            var1, "Menghubungi Akun Spotify...", Ui.FB, var12 + var13 / 2.0F, var43 + var42 / 2.0F - 4.0F, 8.2F, Col.alpha(var10 ? -3614744 : -6515020, var8)
         );
      } else if ("devices".equals(var17)) {
         List var45 = SpotifyWeb.devices();
         float var48 = this.getSpotifySubMaxScroll(var42);
         this.spotifySubScroll = Math.max(0.0F, Math.min(var48, this.spotifySubScroll));
         float var21 = var48 > 1.0F ? 5.0F : 0.0F;
         float var22 = var13 - var21;
         float var23 = 24.0F;
         boolean var24 = var4 >= var12 && var4 <= var12 + var22 && var6 >= var43 && var6 <= var44 && !this.hubDragMoved;
         var1.method_44379((int)var12, (int)var43, (int)(var12 + var13), (int)var44);

         try {
            for (int var25 = 0; var25 < var45.size(); var25++) {
               SpotifyWeb.Device var26 = (SpotifyWeb.Device)var45.get(var25);
               float var27 = var43 + var25 * 27.0F - this.spotifySubScroll;
               if (!(var27 + var23 < var43 - 4.0F) && !(var27 > var44 + 4.0F)) {
                  boolean var28 = var24 && Ui.inside(var4, var6, var12, var27, var22, var23);
                  ThemeRenderer.drawGlassRowCard(var1, var12, var27, var22, var23, 6.0F, var26.active, var28, var11, var8);
                  Gfx.text(var1, Gfx.ellipsize(var26.name, Ui.FB, 7.2F, var22 - 50.0F), Ui.FB, var12 + 8.0F, var27 + 4.5F, 7.2F, Col.alpha(-1, var8));
                  Gfx.text(var1, var26.type, Ui.F, var12 + 8.0F, var27 + 14.0F, 5.8F, Col.alpha(var10 ? -4667428 : -6515020, var8));
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var12, var43, var13, var42, this.spotifySubScroll, var48, var11, var8);
      } else {
         List var46 = SpotifyWeb.items();
         float var49 = this.getSpotifySubMaxScroll(var42);
         this.spotifySubScroll = Math.max(0.0F, Math.min(var49, this.spotifySubScroll));
         float var50 = var49 > 1.0F ? 5.0F : 0.0F;
         float var51 = var13 - var50;
         float var52 = 25.0F;
         float var53 = 28.0F;
         int var54 = Math.max(0, (int)Math.floor(this.spotifySubScroll / var53) - 1);
         int var55 = Math.min(var46.size() - 1, (int)Math.ceil((this.spotifySubScroll + var42) / var53) + 1);
         boolean var56 = var4 >= var12 && var4 <= var12 + var51 && var6 >= var43 && var6 <= var44 && !this.hubDragMoved;
         var1.method_44379((int)var12, (int)var43, (int)(var12 + var13), (int)var44);

         try {
            for (int var57 = var54; var57 <= var55; var57++) {
               SpotifyWeb.Item var29 = (SpotifyWeb.Item)var46.get(var57);
               float var30 = var43 + var57 * var53 - this.spotifySubScroll;
               if (!(var30 + var52 < var43 - 4.0F) && !(var30 > var44 + 4.0F)) {
                  float var31 = var29.isContext() ? 0.0F : 24.0F;
                  float var32 = var51 - (var31 > 0.0F ? var31 + 3.0F : 0.0F);
                  boolean var33 = var56 && Ui.inside(var4, var6, var12, var30, var32, var52);
                  ThemeRenderer.drawGlassRowCard(var1, var12, var30, var32, var52, 6.0F, false, var33, var11, var8);
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var29.title, Ui.FB, 7.2F, var51 - var31 - 18.0F),
                     Ui.FB,
                     var12 + 8.0F,
                     var30 + 4.0F,
                     7.2F,
                     Col.alpha(var10 ? -460036 : -856070, var8)
                  );
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var29.subtitle, Ui.F, 5.8F, var51 - var31 - 18.0F),
                     Ui.F,
                     var12 + 8.0F,
                     var30 + 14.0F,
                     5.8F,
                     Col.alpha(var10 ? -4667428 : -6515020, var8)
                  );
                  if (var31 > 0.0F) {
                     boolean var34 = var56 && Ui.inside(var4, var6, var12 + var51 - var31, var30, var31, var52);
                     ThemeRenderer.drawGlassActionPill(var1, var12 + var51 - var31, var30, var31, var52, 6.0F, false, var34, false, var11, var8);
                     Gfx.textCentered(var1, "+Q", Ui.FB, var12 + var51 - var31 / 2.0F, var30 + (var52 - 6.0F) / 2.0F, 6.0F, Col.alpha(-1, var8));
                  }
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var12, var43, var13, var42, this.spotifySubScroll, var49, var11, var8);
      }

      String var47 = SpotifyWeb.uiMessage();
      Gfx.text(
         var1,
         Gfx.ellipsize(var47 != null && !var47.isEmpty() ? var47 : "Akun Spotify Premium API", Ui.F, 6.0F, var13),
         Ui.F,
         var12,
         this.ly + this.lh - 13.0F,
         6.0F,
         Col.alpha(var10 ? -4528387 : var11, var8)
      );
   }

   private void drawLyrics(
      class_332 var1, Lyrics var2, long var3, double var5, double var7, float var9, Themes.Theme var10, float var11, float var12, boolean var13
   ) {
      float var17 = 11.0F;
      float var18 = 7.0F;
      List var19 = var2.lines;
      float var20 = this.lw - 28.0F;
      if (this.cachedWrapLyrics != var2 || Math.abs(this.cachedWrapW - var20) > 0.5F || this.lineY.length != var19.size() + 1) {
         this.cachedWrapLyrics = var2;
         this.cachedWrapW = var20;
         if (this.lineY.length != var19.size() + 1) {
            this.lineY = new float[var19.size() + 1];
         }

         float var16 = 0.0F;
         ArrayList var15 = new ArrayList(var19.size());

         for (int var21 = 0; var21 < var19.size(); var21++) {
            this.lineY[var21] = var16;
            List var22 = Ui.wrap(((Lyrics.Line)var19.get(var21)).text, Ui.FB, var17, var20);
            var15.add(var22);
            var16 += var22.size() * (var17 + 3.0F) + var18;
         }

         this.lineY[var19.size()] = var16;
         this.cachedTotalH = var16;
         this.cachedWrapped = var15;
      }

      float var36 = this.cachedTotalH;
      List var35 = this.cachedWrapped;
      Lyrics.Line var37 = var3 < 0L ? null : var2.lastStartedBefore(var3);
      int var38 = var37 == null ? -1 : var37.index;
      boolean var23 = ThemeRenderer.isLiquidGlass();
      float var24 = 0.0F;
      if (var3 < 0L) {
         var24 = 18.0F;
         float var14 = 0.55F + 0.45F * (float)Math.sin(Anim.seconds() * 5.0);
         if (var23) {
            ThemeRenderer.drawGlassRowCard(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, true, false, -13058568, var9);
            Gfx.circle(var1, this.lx + 19.0F, var11 + 13.0F, 2.3F, Col.alpha(-4528387, var9 * var14));
            Gfx.text(
               var1,
               Gfx.ellipsize("Menyambungkan stream & menunggu audio mulai (> 0ms)...", Ui.F, 6.0F, this.lw - 38.0F),
               Ui.F,
               this.lx + 26.0F,
               var11 + 10.0F,
               6.0F,
               Col.alpha(-2033665, var9)
            );
         } else {
            Gfx.round(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, Col.alpha(-14670543, var9 * 0.9F));
            Gfx.roundOutline(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, 0.5F, Col.alpha(-10496, var9 * 0.65F));
            Gfx.circle(var1, this.lx + 19.0F, var11 + 13.0F, 2.3F, Col.alpha(-10496, var9 * var14));
            Gfx.text(
               var1,
               Gfx.ellipsize("Menyambungkan stream & menunggu audio mulai (> 0ms)...", Ui.F, 6.0F, this.lw - 38.0F),
               Ui.F,
               this.lx + 26.0F,
               var11 + 10.0F,
               6.0F,
               Col.alpha(-10496, var9)
            );
         }
      }

      float var33 = var38 < 0 ? 0.0F : this.lineY[var38] - var12 * 0.38F;
      if (Anim.seconds() - this.lastUserScroll < 3.0) {
         var33 = this.userScroll;
      }

      var33 = Math.max(0.0F, Math.min(Math.max(0.0F, var36 - var12 + 20.0F), var33));
      if (this.scroll < 0.0F) {
         this.scroll = var33;
      }

      this.scroll = Anim.approach(this.scroll, var33, 5.0F);

      for (int var26 = 0; var26 < var19.size(); var26++) {
         float var28 = var11 + 12.0F + var24 + this.lineY[var26] - this.scroll;
         if (!(var28 > var11 + var12) && !(var28 + (this.lineY[var26 + 1] - this.lineY[var26]) < var11)) {
            boolean var29 = Ui.inside(var5, var7, this.lx, var28 - 2.0F, this.lw, this.lineY[var26 + 1] - this.lineY[var26] - var18 + 4.0F);
            int var27 = var26 == var38 ? -1 : (var26 < var38 ? (var23 ? -1430269208 : -7567706) : (var23 ? -2003524680 : -11054484));
            if (var29 && var26 != var38) {
               var27 = Col.lerp(var27, -1, var23 ? 0.55F : 0.5F);
            }

            List var30 = (List)var35.get(var26);
            if (var23 && (var26 == var38 || var29) && !var13) {
               float var31 = var30.size() * (var17 + 3.0F) - 3.0F;
               ThemeRenderer.drawGlassRowCard(
                  var1,
                  this.lx + 8.0F,
                  var28 - 2.5F,
                  this.lw - 16.0F,
                  var31 + 5.0F,
                  7.0F,
                  var26 == var38,
                  var29,
                  -13058568,
                  var9 * (var26 == var38 ? 0.65F : 0.45F)
               );
            }

            for (int var39 = 0; var39 < var30.size(); var39++) {
               float var32 = var28 + var39 * (var17 + 3.0F);
               if (!var23 && var26 == var38 && !var13) {
                  Gfx.glow(
                     var1, this.lx + 12.0F, var32, Gfx.textWidth((String)var30.get(var39), Ui.FB, var17), var17, 4.0F, 4.0F, Col.alpha(var10.a(), var9 * 0.18F)
                  );
               }

               Gfx.text(var1, (String)var30.get(var39), Ui.FB, this.lx + 14.0F, var32, var17, Col.alpha(var27, var9));
            }
         }
      }
   }

   private void button(
      class_332 var1, int var2, float var3, float var4, float var5, String var6, boolean var7, double var8, double var10, float var12, boolean var13
   ) {
      boolean var14 = Ui.inside(var8, var10, var3 - var5, var4 - var5, var5 * 2.0F, var5 * 2.0F);
      if (var14 && this.btnHover[var2] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.2F);
      }

      this.btnHover[var2] = Anim.approach(this.btnHover[var2], var14 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[var2] = Anim.approach(this.btnPress[var2], 0.0F, 9.0F);
      float var15 = var5 * (1.0F + this.btnHover[var2] * 0.08F - this.btnPress[var2] * 0.14F);
      if (var7) {
         if (!var13) {
            Gfx.glow(
               var1,
               var3 - var15,
               var4 - var15,
               var15 * 2.0F,
               var15 * 2.0F,
               var15,
               5.0F,
               Col.alpha(ThemeRenderer.getAccent(), var12 * (0.3F + 0.3F * this.btnHover[var2]))
            );
         }

         Gfx.circle(var1, var3, var4, var15, Col.alpha(-1, var12));
         Icons.draw(var1, var6, var3 + (var6.equals("play") ? 1.0F : 0.0F), var4, var15 * 0.95F, Col.alpha(-15330529, var12));
      } else {
         Gfx.circle(var1, var3, var4, var15, Col.alpha(Col.lerp(553648127, 956301311, this.btnHover[var2]), var12));
         Icons.draw(var1, var6, var3, var4, var15 * 0.95F, Col.alpha(-1, var12));
      }
   }

   private void triggerHubSearch() {
      this.listPage = 0;
      this.hubScroll = 0.0F;
      this.spotifyAccountSubmode = false;
      NativeMusicHub.search(this.channelForTab(), this.searchText, null);
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      double var14 = var1.comp_4798();
      float var10;
      double var12;
      if (Ui.inside(
         var14,
         var12 = var1.comp_4799(),
         this.px + this.pw - (var10 = Gfx.textWidth(ThemeRenderer.getTheme().displayName, Ui.FB, 6.0F) + 23.0F) - 14.0F,
         this.py + this.ph - 14.0F,
         var10,
         12.0F
      )) {
         ConfigManager.get().uiTheme = ThemeRenderer.getTheme().next();
         ConfigManager.save();
         UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
         return true;
      }

      MediaManager var16 = MediaManager.get();
      Track var17 = var16.track();
      if (this.editing && !Ui.inside(var14, var12, this.tbX, this.tbY, this.tbW, this.tbH)) {
         this.editing = false;
      }

      this.searchFocused = false;
      this.plNameFocused = false;
      float var18 = 8.0F;
      float var19 = this.ly + 6.0F;
      float var20 = 16.0F;
      float var21 = 50.0F;
      float var22 = this.lw - var18 * 2.0F - var21 - 6.0F;
      float var23 = Math.min(64.0F, (var22 - 12.0F) / 5.0F);

      for (int var24 = 0; var24 < 5; var24++) {
         float var8 = this.lx + var18 + var24 * (var23 + 3.0F);
         if (Ui.inside(var14, var12, var8, var19, var23, var20)) {
            this.panelTab = var24;
            this.listPage = 0;
            this.hubScroll = 0.0F;
            this.queueScroll = 0.0F;
            this.spotifySubScroll = 0.0F;
            this.spotifyAccountSubmode = false;
            UiSounds.play(UiSounds.TAB, 1.05F + var24 * 0.03F);
            if (var24 == 1) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.SPOTIFY);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.SPOTIFY, null);
               LyricsZymuDownloader.warmIndexAsync();
            } else if (var24 == 2) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.YTMUSIC);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.YTMUSIC, null);
               LyricsZymuDownloader.warmIndexAsync();
            } else if (var24 == 3) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.LOCAL);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.LOCAL, null);
            }

            return true;
         }
      }

      float var42 = this.lx + this.lw - var21 - var18;
      if (Ui.inside(var14, var12, var42, var19, var21, var20)) {
         UiSounds.play(UiSounds.CLICK, 1.05F);
         if (NativeAudioPlayer.get().isActive()) {
            NativeAudioPlayer.get().stop();
         } else {
            NativeAudioPlayer.NativeTrack var43 = NativeAudioPlayer.get().activeTrack();
            if (var43 != null) {
               NativeMusicHub.openInExternalApp(var43);
            } else {
               SpotifyWeb.wakeSpotifyApp();
            }
         }

         return true;
      } else if (this.panelTab <= 0 || !Ui.inside(var14, var12, this.lx, this.ly + 26.0F, this.lw, this.lh - 26.0F)) {
         float var41 = this.leftW();
         float var25 = this.px + 10.0F;
         float var26 = this.py + 12.0F;
         float var27 = var41 - 12.0F;
         float var28 = (var27 - 4.0F) / 2.0F;

         for (int var7 = 0; var7 < 2; var7++) {
            float var6 = var25 + var7 * (var28 + 4.0F);
            if (Ui.inside(var14, var12, var6, var26, var28, 15.0F)) {
               if (this.leftTab != var7) {
                  this.leftTab = var7;
                  this.pickPlaylistOpen = false;
                  UiSounds.play(UiSounds.TAB, 1.05F + var7 * 0.05F);
               }

               return true;
            }
         }

         if (this.leftTab == 1 && Ui.inside(var14, var12, var25 - 2.0F, this.py + 30.0F, var27 + 4.0F, this.ph - 47.0F)) {
            return this.handleLeftPlaylistClick(var14, var12, var41);
         }

         if (this.leftTab == 0
            && this.pickPlaylistOpen
            && this.handlePlaylistPickerClick(var14, var12, var25, this.py + 31.0F, var27, Math.max(48.0F, Math.min(var41 - 50.0F, this.ph - 236.0F)) + 24.0F)) {
            return true;
         }

         if (this.leftTab == 0) {
            float var37 = this.px + 14.0F;
            float var4 = this.vY + 10.0F;
            float var29 = var41 - 20.0F;
            float var3 = Math.min(48.0F, var29 * 0.3F);
            float var30 = var29 - var3 - 4.0F;
            if (Ui.inside(var14, var12, var37, var4, var30, 14.5F)) {
               this.pickPlaylistOpen = !this.pickPlaylistOpen;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               return true;
            }

            if (Ui.inside(var14, var12, var37 + var30 + 4.0F, var4, var3, 14.5F)) {
               PlaylistManager.get().addCurrentTrack(PlaylistManager.get().selectedPlaylistId());
               this.pickPlaylistOpen = false;
               UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
               return true;
            }
         }

         if (this.leftTab == 0) {
            if (var17 != null && var17.durationMs > 0L && Ui.inside(var14, var12, this.barX - 4.0F, this.barY - 7.0F, this.barW + 8.0F, 14.0F)) {
               this.seeking = true;
               this.seekFrac = (float)Math.max(0.0, Math.min(1.0, (var14 - this.barX) / this.barW));
               UiSounds.play(UiSounds.CLICK, 1.2F);
               return true;
            }

            if (var17 != null && Ui.inside(var14, var12, this.tbX, this.tbY, this.tbW, this.tbH)) {
               this.editing = true;
               this.timeText = "";
               UiSounds.play(UiSounds.CLICK, 1.2F);
               return true;
            }

            for (int var40 = 0; var40 < 2; var40++) {
               if (var17 != null && Ui.inside(var14, var12, var40 == 0 ? this.mX : this.pX, this.tbY, this.jW, this.tbH)) {
                  long var44 = Math.max(0L, var16.positionRaw() + (var40 == 0 ? -10000 : 10000));
                  if (var17.durationMs > 0L) {
                     var44 = Math.min(var44, var17.durationMs - 500L);
                  }

                  this.jump(var44);
                  UiSounds.play(UiSounds.CLICK, var40 == 0 ? 1.05F : 1.2F);
                  return true;
               }
            }

            if (Ui.inside(var14, var12, this.iconX - 7.0F, this.vY - 7.0F, 14.0F, 14.0F)) {
               AppVolume.toggleMute();
               UiSounds.play(UiSounds.CLICK, 1.1F);
               return true;
            }

            if (this.volShown >= 0.0F && Ui.inside(var14, var12, this.vX - 4.0F, this.vY - 7.0F, this.vW + 34.0F, 14.0F)) {
               this.volDrag = true;
               this.volShown = (float)Math.max(0.0, Math.min(1.0, (var14 - this.vX) / this.vW));
               AppVolume.set(this.volShown);
               UiSounds.play(UiSounds.SLIDER, 1.0F);
               return true;
            }

            float var38 = this.ctlMid;
            float var36 = this.ctlY;
            if (Ui.inside(var14, var12, var38 - 72.0F - 10.0F, var36 - 10.0F, 20.0F, 20.0F)) {
               this.btnPress[4] = 1.0F;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               if (NativeAudioPlayer.get().isActive()) {
                  NativeAudioPlayer.get().toggleShuffle();
               } else {
                  SpotifyWeb.toggleShuffle(null);
               }

               return true;
            }

            if (Ui.inside(var14, var12, var38 + 72.0F - 10.0F, var36 - 10.0F, 20.0F, 20.0F)) {
               this.btnPress[3] = 1.0F;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               var16.cycleRepeat();
               return true;
            }

            this.transportCoords[0][0] = var38 - 40.0F;
            this.transportCoords[1][0] = var38;
            this.transportCoords[2][0] = var38 + 40.0F;

            for (int var45 = 0; var45 < 3; var45++) {
               double var47 = var14 - this.transportCoords[var45][0];
               double var32 = var12 - var36;
               float var34 = this.transportCoords[var45][1] + 2.0F;
               if (!(var47 * var47 + var32 * var32 > var34 * var34)) {
                  this.btnPress[var45] = 1.0F;
                  UiSounds.play(UiSounds.CLICK, var45 == 1 ? 1.0F : 1.15F);
                  if (var45 == 0) {
                     var16.previous();
                  } else if (var45 == 1) {
                     var16.playPause();
                  } else {
                     var16.next();
                  }

                  return true;
               }
            }
         }

         if (this.panelTab == 0) {
            Lyrics var46 = var16.lyrics();
            float var39 = this.ly + 26.0F;
            if (var46 != null && Ui.inside(var14, var12, this.lx, var39, this.lw, this.lh - 26.0F) && this.lineY.length == var46.lines.size() + 1) {
               for (int var48 = 0; var48 < var46.lines.size(); var48++) {
                  float var35 = var39 + 12.0F + this.lineY[var48] - this.scroll;
                  if (!(var12 < var35 - 2.0F) && !(var12 >= var35 + this.lineY[var48 + 1] - this.lineY[var48])) {
                     var16.seek(Math.max(0L, var46.lines.get(var48).start));
                     this.lastUserScroll = -10.0;
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     return true;
                  }
               }
            }
         }

         return super.method_25402(var1, var2);
      } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
         return this.handleSpotifySubPanelClick(var14, var12);
      } else {
         return this.panelTab == 4 ? this.handleQueuePanelClick(var14, var12) : this.handleHubPanelClick(var14, var12, this.channelForTab());
      }
   }

   private boolean handlePlaylistPickerClick(double var1, double var3, float var5, float var6, float var7, float var8) {
      if (!Ui.inside(var1, var3, var5, var6, var7, var8)) {
         return false;
      }

      if (Ui.inside(var1, var3, var5 + var7 - 18.0F, var6 + 3.0F, 15.0F, 13.0F)) {
         this.pickPlaylistOpen = false;
         UiSounds.play(UiSounds.CLICK, 0.95F);
         return true;
      }

      float var9 = var6 + var8 - 18.0F;
      if (Ui.inside(var1, var3, var5 + 5.0F, var9, var7 - 10.0F, 14.0F)) {
         PlaylistManager.Playlist var16 = PlaylistManager.get().createPlaylist("");
         PlaylistManager.get().addCurrentTrack(var16.id);
         this.pickPlaylistOpen = false;
         UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
         return true;
      }

      List var10 = PlaylistManager.get().playlists();
      float var11 = var6 + 20.0F;
      float var12 = Math.max(24.0F, var8 - 42.0F);
      float var13 = 16.0F;

      for (int var14 = 0; var14 < var10.size(); var14++) {
         float var15 = var11 + var14 * (var13 + 2.0F) - this.plPickScroll;
         if (!(var15 + var13 < var11) && !(var15 > var11 + var12) && Ui.inside(var1, var3, var5 + 5.0F, var15, var7 - 10.0F, var13)) {
            PlaylistManager.get().addCurrentTrack(((PlaylistManager.Playlist)var10.get(var14)).id);
            this.pickPlaylistOpen = false;
            UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
            return true;
         }
      }

      return true;
   }

   private boolean handleLeftPlaylistClick(double var1, double var3, float var5) {
      float var6 = this.px + 10.0F;
      float var7 = this.py + 31.0F;
      float var8 = var5 - 12.0F;
      float var9 = this.ph - 49.0F;
      PlaylistManager var10 = PlaylistManager.get();
      float var11 = 29.0F;
      float privacyWidth = 25.0F;
      float importModeWidth = 25.0F;
      float var12 = var8 - var11 - privacyWidth - importModeWidth - 12.0F;
      if (Ui.inside(var1, var3, var6, var7, var12, 16.0F)) {
         this.plNameFocused = !this.plImportFocused;
         UiSounds.play(UiSounds.CLICK, 1.15F);
         return true;
      }

      if (Ui.inside(var1, var3, var6 + var12 + 4.0F, var7, var11, 16.0F)) {
         if (this.plImportFocused) {
            PlaylistManager.Playlist target = var10.selectedPlaylist();
            if (target == null) {
               var10.setStatusNotice("Buat atau pilih playlist tujuan terlebih dahulu.");
            } else if (this.plImportUrl.isBlank()) {
               var10.setStatusNotice("Tempel URL playlist YouTube terlebih dahulu.");
            } else {
               Dev.lyricszymu.media.YouTubeOAuth.importPublicPlaylist(this.plImportUrl, target.id);
               this.plImportUrl = "";
               this.plImportFocused = false;
            }
         } else {
            var10.createPlaylist(this.plNewName);
            this.plNewName = "";
            this.plNameFocused = false;
            this.plTrackScroll = 0.0F;
         }
         UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         return true;
      }

      if (Ui.inside(var1, var3, var6 + var12 + var11 + 8.0F, var7, importModeWidth, 16.0F)) {
         this.plImportFocused = !this.plImportFocused;
         this.plNameFocused = false;
         UiSounds.play(UiSounds.TAB, 1.05F);
         return true;
      }

      float privacyX = var6 + var12 + var11 + importModeWidth + 12.0F;
      if (Ui.inside(var1, var3, privacyX, var7, privacyWidth, 16.0F)) {
         PlaylistManager.Playlist target = var10.selectedPlaylist();
         if (target != null) var10.setPlaylistPublic(target.id, !target.isPublic);
         UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         return true;
      }

      List var13 = var10.playlists();
      float var14 = var7 + 19.0F;
      float var15 = 54.0F;
      if (Ui.inside(var1, var3, var6, var14, var8, var15)) {
         float var31 = 15.5F;

         for (int var32 = 0; var32 < var13.size(); var32++) {
            float var33 = var14 + 3.0F + var32 * (var31 + 2.0F) - this.plListScroll;
            if (!(var33 + var31 < var14) && !(var33 > var14 + var15)) {
               float var34 = 14.0F;
               float var35 = var8 - var34 - 8.0F;
               if (Ui.inside(var1, var3, var6 + 5.0F + var35, var33, var34, var31)) {
                  var10.deletePlaylist(((PlaylistManager.Playlist)var13.get(var32)).id);
                  this.plTrackScroll = 0.0F;
                  UiSounds.play(UiSounds.CLICK, 0.9F);
                  return true;
               }

               if (Ui.inside(var1, var3, var6 + 3.0F, var33, var35, var31)) {
                  var10.selectPlaylist(((PlaylistManager.Playlist)var13.get(var32)).id);
                  this.plTrackScroll = 0.0F;
                  UiSounds.play(UiSounds.TAB, 1.1F);
                  return true;
               }
            }
         }

         return true;
      } else {
         float var16 = var14 + var15 + 3.0F;
         float var17 = 15.5F;
         float var18 = var8 * 0.44F;
         float var19 = 28.0F;
         float var20 = var8 - var18 - var19 - 6.0F;
         PlaylistManager.Playlist var21 = var10.selectedPlaylist();
         if (Ui.inside(var1, var3, var6, var16, var18, var17)) {
            if (var21 != null) {
               var10.playPlaylist(var21.id, 0);
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            }

            return true;
         } else if (Ui.inside(var1, var3, var6 + var18 + 3.0F, var16, var19, var17)) {
            if (NativeAudioPlayer.get().isActive()) {
               NativeAudioPlayer.get().toggleShuffle();
            } else {
               SpotifyWeb.toggleShuffle(null);
            }

            UiSounds.play(UiSounds.CLICK, 1.15F);
            return true;
         } else {
            if (Ui.inside(var1, var3, var6 + var18 + var19 + 6.0F, var16, var20, var17)) {
               MediaManager.get().cycleRepeat();
               UiSounds.play(UiSounds.CLICK, 1.15F);
               return true;
            }

            float var22 = var16 + var17 + 4.0F;
            float var23 = var22 + 10.0F;
            float var24 = var7 + var9 - 25.0F;
            float var25 = Math.max(30.0F, var24 - var23 - 3.0F);
            if (var21 != null && Ui.inside(var1, var3, var6, var23, var8, var25)) {
               float var36 = 21.0F;

               for (int var37 = 0; var37 < var21.tracks.size(); var37++) {
                  float var38 = var23 + 3.0F + var37 * (var36 + 2.0F) - this.plTrackScroll;
                  if (!(var38 + var36 < var23) && !(var38 > var23 + var25)) {
                     float var29 = 14.0F;
                     float var30 = var8 - var29 - 8.0F;
                     if (Ui.inside(var1, var3, var6 + 5.0F + var30, var38, var29, var36)) {
                        var10.removeTrack(var21.id, var37);
                        UiSounds.play(UiSounds.CLICK, 0.95F);
                        return true;
                     }

                     if (Ui.inside(var1, var3, var6 + 3.0F, var38, var30, var36)) {
                        var10.playPlaylist(var21.id, var37);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                        return true;
                     }
                  }
               }

               return true;
            } else {
               float var26 = (var8 - 9.0F) / 4.0F;

               for (int var27 = 0; var27 < 4; var27++) {
                  float var28 = var6 + var27 * (var26 + 3.0F);
                  if (Ui.inside(var1, var3, var28, var24, var26, 13.5F)) {
                     if (var27 == 0) {
                        MediaManager.get().previous();
                        UiSounds.play(UiSounds.CLICK, 1.05F);
                     } else if (var27 == 1) {
                        MediaManager.get().playPause();
                        UiSounds.play(UiSounds.CLICK, 1.0F);
                     } else if (var27 == 2) {
                        MediaManager.get().next();
                        UiSounds.play(UiSounds.CLICK, 1.15F);
                     } else {
                        var10.addCurrentTrack(var21 != null ? var21.id : null);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                     }

                     return true;
                  }
               }

               return true;
            }
         }
      }
   }

   private boolean handleHubPanelClick(double var1, double var3, NativeMusicHub.Channel var5) {
      float var8 = this.lx + 10.0F;
      float var9 = this.ly + 30.0F;
      float var10 = this.lw - 20.0F;
      float var11 = 38.0F;
      float var12 = 44.0F;
      float var13 = Math.max(60.0F, var10 - var11 - var12 - 8.0F);
      float var7 = 19.0F;
      if (Ui.inside(var1, var3, var8, var9, var13, 19.0F)) {
         this.searchFocused = true;
         UiSounds.play(UiSounds.CLICK, 1.15F);
         return true;
      }

      if (Ui.inside(var1, var3, var8 + var13 + 4.0F, var9, var11, var7)) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         this.triggerHubSearch();
         return true;
      }

      if (Ui.inside(var1, var3, var8 + var13 + var11 + 8.0F, var9, var12, var7)) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         String var20 = class_310.method_1551().field_1774.method_1460();
         if (var20 != null && !var20.trim().isEmpty()) {
            this.searchText = var20.trim().replaceAll("[\\r\\n]", "");
            this.triggerHubSearch();
         }

         return true;
      } else {
         float var14 = var9 + var7 + 5.0F;
         float var15 = 15.0F;
         if (var5 == NativeMusicHub.Channel.SPOTIFY) {
            int var16 = SpotifyWeb.connected() ? 3 : 2;
            float var6 = (var10 - (var16 - 1) * 4.0F) / var16;

            for (int var17 = 0; var17 < var16; var17++) {
               float var18 = var8 + var17 * (var6 + 4.0F);
               if (Ui.inside(var1, var3, var18, var14, var6, var15)) {
                  UiSounds.play(UiSounds.TAB, 1.05F);
                  if (var17 == 0) {
                     this.searchText = "";
                     this.hubScroll = 0.0F;
                     NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, "", null);
                  } else if (SpotifyWeb.connected() && var17 == 1) {
                     this.spotifyAccountSubmode = true;
                     this.spotifySubScroll = 0.0F;
                     SpotifyWeb.loadLiked(null);
                  } else {
                     SpotifyWeb.wakeSpotifyApp();
                  }

                  return true;
               }
            }
         } else if (var5 == NativeMusicHub.Channel.YTMUSIC) {
            float var21 = (var10 - 4.0F) / 2.0F;
            if (Ui.inside(var1, var3, var8, var14, var21, var15)) {
               UiSounds.play(UiSounds.TAB, 1.05F);
               this.searchText = "";
               this.hubScroll = 0.0F;
               NativeMusicHub.search(NativeMusicHub.Channel.YTMUSIC, "", null);
               return true;
            }

            if (Ui.inside(var1, var3, var8 + var21 + 4.0F, var14, var21, var15)) {
               UiSounds.play(UiSounds.CLICK, 1.05F);
               NativeMusicHub.openInExternalApp(
                  new NativeAudioPlayer.NativeTrack("", "YT Music", this.searchText, "", "", 0L, "", null, "", "https://music.youtube.com", "", "", false)
               );
               return true;
            }
         } else if (Ui.inside(var1, var3, var8, var14, var10, var15)) {
            UiSounds.play(UiSounds.CLICK, 1.1F);
            this.hubScroll = 0.0F;
            NativeMusicHub.search(NativeMusicHub.Channel.LOCAL, this.searchText, null);
            return true;
         }

         float var22 = this.hubListTop();
         float var19 = this.rightListBottom();
         if (var1 >= var8 && var1 <= var8 + var10 && var3 >= var22 && var3 <= var19) {
            this.hubDragActive = true;
            this.hubDragMoved = false;
            this.hubDragPanel = this.panelTab;
            this.hubDragStartX = var1;
            this.hubDragStartY = var3;
            this.hubDragLastScroll = this.hubScroll;
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean handleHubListTap(double var1, double var3, NativeMusicHub.Channel var5) {
      float var9 = this.lx + 10.0F;
      float var10 = this.lw - 20.0F;
      float var11 = this.hubListTop();
      float var12 = this.rightListBottom();
      if (!(var1 < var9) && !(var1 > var9 + var10) && !(var3 < var11) && !(var3 > var12)) {
         List var13 = NativeMusicHub.tracks(var5);
         if (var13.isEmpty()) {
            return true;
         }

         float var14 = Math.max(24.0F, var12 - var11);
         float var15 = this.getHubMaxScroll(var5, var14);
         float var16 = var15 > 1.0F ? 5.0F : 0.0F;
         float var17 = var10 - var16;
         float var18 = 26.0F;
         float var19 = 29.0F;
         boolean var20 = var5 != NativeMusicHub.Channel.LOCAL && NativeMusicHub.hasMore(var5);
         boolean var8 = var5 != NativeMusicHub.Channel.LOCAL && NativeMusicHub.loadingMore(var5);
         if (var20 && !var8 && Ui.inside(var1, var3, var9, var11 + var13.size() * var19 - this.hubScroll, var17, 21.0F)) {
            UiSounds.play(UiSounds.CLICK, 1.1F);
            NativeMusicHub.loadMore(var5, null);
            return true;
         }

         int var22 = (int)Math.floor((var3 - var11 + this.hubScroll) / var19);
         if (var22 >= 0 && var22 < var13.size()) {
            float var23 = var11 + var22 * var19 - this.hubScroll;
            if (!(var3 < var23) && !(var3 > var23 + var18)) {
               NativeAudioPlayer.NativeTrack var24 = (NativeAudioPlayer.NativeTrack)var13.get(var22);
               boolean var25 = var5 != NativeMusicHub.Channel.LOCAL;
               float var26 = 22.0F;
               float var27 = var25 ? 20.0F : 0.0F;
               float var28 = 21.0F;
               float var29 = 20.0F;
               float var30 = var17 - var26 - var29 - var28 - (var25 ? var27 + 12.0F : 9.0F);
               float var31 = var9 + var30 + 3.0F;
               float var32 = var31 + var29 + 3.0F;
               float var33 = var32 + var28 + 3.0F;
               float var6 = var25 ? var33 + var27 + 3.0F : var32 + var28 + 3.0F;
               if (Ui.inside(var1, var3, var6, var23, var26, var18)) {
                  UiSounds.play(UiSounds.CLICK, 1.1F);
                  NativeMusicHub.openInExternalApp(var24);
                  return true;
               } else if (var25 && Ui.inside(var1, var3, var33, var23, var27, var18)) {
                  UiSounds.play(UiSounds.CLICK, 1.15F);
                  LyricsZymuDownloader.download(var24);
                  return true;
               } else if (Ui.inside(var1, var3, var32, var23, var28, var18)) {
                  UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                  PlaylistManager.get().addTrack(PlaylistManager.get().selectedPlaylistId(), var24);
                  return true;
               } else if (Ui.inside(var1, var3, var31, var23, var29, var18)) {
                  UiSounds.play(UiSounds.CLICK, 1.15F);
                  NativeAudioPlayer.get().enqueue(var24);
                  this.lastQCheckMs = 0L;
                  return true;
               } else if (Ui.inside(var1, var3, var9, var23, var30, var18)) {
                  UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                  NativeMusicHub.play(var24, var5);
                  return true;
               } else {
                  return true;
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean handleQueuePanelClick(double var1, double var3) {
      float var5 = this.lx + 10.0F;
      float var6 = this.ly + 30.0F;
      float var7 = this.lw - 20.0F;
      float var8 = (var7 - 4.0F) / 2.0F;
      float var9 = 16.0F;
      if (Ui.inside(var1, var3, var5, var6, var8, var9)) {
         UiSounds.play(UiSounds.CLICK, 1.05F);
         NativeAudioPlayer.get().clearQueue();
         this.lastQCheckMs = 0L;
         this.queueScroll = 0.0F;
         return true;
      } else if (Ui.inside(var1, var3, var5 + var8 + 4.0F, var6, var8, var9)) {
         UiSounds.play(UiSounds.CLICK, 0.95F);
         NativeAudioPlayer.get().stop();
         return true;
      } else {
         float var10 = this.queueListTop();
         float var11 = this.rightListBottom();
         if (var1 >= var5 && var1 <= var5 + var7 && var3 >= var10 && var3 <= var11) {
            this.hubDragActive = true;
            this.hubDragMoved = false;
            this.hubDragPanel = 4;
            this.hubDragStartX = var1;
            this.hubDragStartY = var3;
            this.hubDragLastScroll = this.queueScroll;
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean handleQueueListTap(double var1, double var3) {
      float var5 = this.lx + 10.0F;
      float var6 = this.lw - 20.0F;
      float var7 = this.queueListTop();
      float var8 = this.rightListBottom();
      List var9 = NativeAudioPlayer.get().queue();
      if (!var9.isEmpty() && !(var1 < var5) && !(var1 > var5 + var6) && !(var3 < var7) && !(var3 > var8)) {
         float var10 = Math.max(24.0F, var8 - var7);
         float var11 = this.getQueueMaxScroll(var10);
         float var12 = var6 - (var11 > 1.0F ? 5.0F : 0.0F);
         float var13 = 26.0F;
         float var14 = 29.0F;
         int var15 = (int)Math.floor((var3 - var7 + this.queueScroll) / var14);
         if (var15 >= 0 && var15 < var9.size()) {
            float var16 = var7 + var15 * var14 - this.queueScroll;
            if (!(var3 < var16) && !(var3 > var16 + var13)) {
               float var17 = 22.0F;
               float var18 = var12 - var17 - 3.0F;
               if (Ui.inside(var1, var3, var5 + var18 + 3.0F, var16, var17, var13)) {
                  UiSounds.play(UiSounds.CLICK, 1.0F);
                  NativeAudioPlayer.get().removeQueueIndex(var15);
                  return true;
               } else if (Ui.inside(var1, var3, var5, var16, var18, var13)) {
                  UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                  NativeAudioPlayer.get().playQueueIndex(var15);
                  return true;
               } else {
                  return true;
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private boolean handleSpotifySubPanelClick(double var1, double var3) {
      float var6 = this.lx + 10.0F;
      float var7 = this.lw - 20.0F;
      float var8 = this.ly + 30.0F;
      float var9 = (var7 - 16.0F) / 5.0F;
      float var10 = 15.0F;

      for (int var11 = 0; var11 < 5; var11++) {
         float var5 = var6 + var11 * (var9 + 4.0F);
         if (Ui.inside(var1, var3, var5, var8, var9, var10)) {
            UiSounds.play(UiSounds.TAB, 1.05F);
            this.spotifySubScroll = 0.0F;
            switch (var11) {
               case 0:
                  this.spotifyAccountSubmode = false;
                  break;
               case 1:
                  SpotifyWeb.loadLiked(null);
                  break;
               case 2:
                  SpotifyWeb.loadPlaylists(null);
                  break;
               case 3:
                  SpotifyWeb.loadRecent(null);
                  break;
               case 4:
                  SpotifyWeb.refreshDevices(null);
            }

            return true;
         }
      }

      float var13 = this.spotifySubListTop();
      float var12 = this.rightListBottom();
      if (var1 >= var6 && var1 <= var6 + var7 && var3 >= var13 && var3 <= var12) {
         this.hubDragActive = true;
         this.hubDragMoved = false;
         this.hubDragPanel = 100;
         this.hubDragStartX = var1;
         this.hubDragStartY = var3;
         this.hubDragLastScroll = this.spotifySubScroll;
         return true;
      } else {
         return true;
      }
   }

   private boolean handleSpotifySubListTap(double var1, double var3) {
      float var6 = this.lx + 10.0F;
      float var7 = this.lw - 20.0F;
      float var8 = this.spotifySubListTop();
      float var9 = this.rightListBottom();
      if (!(var1 < var6) && !(var1 > var6 + var7) && !(var3 < var8) && !(var3 > var9)) {
         float var10 = Math.max(24.0F, var9 - var8);
         float var11 = this.getSpotifySubMaxScroll(var10);
         float var12 = var7 - (var11 > 1.0F ? 5.0F : 0.0F);
         String var13 = SpotifyWeb.activeView();
         if ("devices".equals(var13)) {
            List var20 = SpotifyWeb.devices();
            int var21 = (int)Math.floor((var3 - var8 + this.spotifySubScroll) / 27.0);
            if (var21 >= 0 && var21 < var20.size() && Ui.inside(var1, var3, var6, var8 + var21 * 27.0F - this.spotifySubScroll, var12, 24.0F)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.transferDevice((SpotifyWeb.Device)var20.get(var21), null);
            }

            return true;
         } else {
            List var14 = SpotifyWeb.items();
            if (var14.isEmpty()) {
               return true;
            }

            int var15 = (int)Math.floor((var3 - var8 + this.spotifySubScroll) / 28.0);
            if (var15 >= 0 && var15 < var14.size()) {
               SpotifyWeb.Item var16 = (SpotifyWeb.Item)var14.get(var15);
               float var17 = var8 + var15 * 28.0F - this.spotifySubScroll;
               float var18 = 25.0F;
               if (!(var3 < var17) && !(var3 > var17 + var18)) {
                  float var5 = var16.isContext() ? 0.0F : 24.0F;
                  if (var5 > 0.0F && Ui.inside(var1, var3, var6 + var12 - var5, var17, var5, var18)) {
                     UiSounds.play(UiSounds.CLICK, 1.15F);
                     SpotifyWeb.queueItem(var16, null);
                     return true;
                  } else if (Ui.inside(var1, var3, var6, var17, var12 - (var5 > 0.0F ? var5 + 3.0F : 0.0F), var18)) {
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     SpotifyWeb.playItem(var16, null);
                     return true;
                  } else {
                     return true;
                  }
               } else {
                  return true;
               }
            } else {
               return true;
            }
         }
      } else {
         return true;
      }
   }

   private void jump(long var1) {
      Track var3 = MediaManager.get().track();
      if (var3 != null) {
         MediaManager.get().seek(var1);
         if (var3.durationMs > 0L) {
            this.seekFrac = Math.max(0.0F, Math.min(1.0F, (float)var1 / (float)var3.durationMs));
            this.seekSentAt = System.currentTimeMillis();
         }

         this.lastUserScroll = -10.0;
      }
   }

   private static long parseTime(String var0) {
      if ((var0 = var0.trim().replace('.', ':').replace(' ', ':')).isEmpty()) {
         return -1L;
      }

      try {
         String[] var1 = var0.split(":");
         long var2 = 0L;

         for (String var7 : var1) {
            var2 = var2 * 60L + (var7.isEmpty() ? 0L : Long.parseLong(var7));
         }

         return var2 * 1000L;
      } catch (NumberFormatException var8) {
         return -1L;
      }
   }

   public boolean method_25400(class_11905 var1) {
      if (this.plNameFocused) {
         String var4 = var1.method_74226();
         if (!var4.isEmpty() && !Character.isISOControl(var4.charAt(0)) && this.plNewName.length() < 40) {
            this.plNewName = this.plNewName + var4;
         }

         return true;
      } else if (this.searchFocused) {
         String var3 = var1.method_74226();
         if (!var3.isEmpty() && !Character.isISOControl(var3.charAt(0)) && this.searchText.length() < 80) {
            this.searchText = this.searchText + var3;
         }

         return true;
      } else {
         if (!this.editing) {
            return super.method_25400(var1);
         }

         String var2 = var1.method_74226();
         if (var2.length() == 1 && (Character.isDigit(var2.charAt(0)) || var2.charAt(0) == ':' || var2.charAt(0) == '.') && this.timeText.length() < 8) {
            this.timeText = this.timeText + var2;
            UiSounds.play(UiSounds.SLIDER, 1.3F);
         }

         return true;
      }
   }

   private float maxRightScrollForPanel(int var1) {
      float var2 = this.rightListBottom();
      if (var1 == 100) {
         return this.getSpotifySubMaxScroll(Math.max(24.0F, var2 - this.spotifySubListTop()));
      }

      if (var1 == 4) {
         return this.getQueueMaxScroll(Math.max(24.0F, var2 - this.queueListTop()));
      }

      NativeMusicHub.Channel var3 = var1 == 1 ? NativeMusicHub.Channel.SPOTIFY : (var1 == 2 ? NativeMusicHub.Channel.YTMUSIC : NativeMusicHub.Channel.LOCAL);
      return this.getHubMaxScroll(var3, Math.max(24.0F, var2 - this.hubListTop()));
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.volDrag) {
         float var11 = (float)Math.max(0.0, Math.min(1.0, (var1.comp_4798() - this.vX) / this.vW));
         if (Math.abs(var11 - this.volShown) > 0.01F) {
            this.volShown = var11;
            AppVolume.set(var11);
            UiSounds.play(UiSounds.SLIDER, 0.8F + var11 * 0.5F);
         }

         return true;
      } else if (this.seeking) {
         float var10 = (float)Math.max(0.0, Math.min(1.0, (var1.comp_4798() - this.barX) / this.barW));
         if (Math.abs(var10 - this.seekFrac) > 0.004F) {
            UiSounds.play(UiSounds.SLIDER, 0.9F + var10 * 0.4F);
         }

         this.seekFrac = var10;
         return true;
      } else if (this.hubDragActive) {
         double var6 = Math.hypot(var1.comp_4798() - this.hubDragStartX, var1.comp_4799() - this.hubDragStartY);
         if (var6 > 4.0) {
            this.hubDragMoved = true;
         }

         if (this.hubDragMoved) {
            float var8 = this.maxRightScrollForPanel(this.hubDragPanel);
            float var9 = Math.max(0.0F, Math.min(var8, this.hubDragLastScroll - (float)(var1.comp_4799() - this.hubDragStartY)));
            if (this.hubDragPanel == 100) {
               this.spotifySubScroll = var9;
            } else if (this.hubDragPanel == 4) {
               this.queueScroll = var9;
            } else {
               this.hubScroll = var9;
            }
         }

         return true;
      } else {
         return super.method_25403(var1, var2, var4);
      }
   }

   public boolean method_25406(class_11909 var1) {
      if (this.volDrag) {
         this.volDrag = false;
         return true;
      }

      if (this.seeking) {
         this.seeking = false;
         Track var8 = MediaManager.get().track();
         if (var8 != null && var8.durationMs > 0L) {
            MediaManager.get().seek((long)(this.seekFrac * (float)var8.durationMs));
            this.seekSentAt = System.currentTimeMillis();
            this.lastUserScroll = -10.0;
         }

         return true;
      } else if (this.hubDragActive) {
         boolean var2 = this.hubDragMoved;
         int var3 = this.hubDragPanel;
         this.hubDragActive = false;
         this.hubDragMoved = false;
         this.hubDragPanel = -1;
         if (!var2) {
            double var4 = var1.comp_4798();
            double var6 = var1.comp_4799();
            if (var3 == 100) {
               return this.handleSpotifySubListTap(var4, var6);
            } else {
               return var3 == 4 ? this.handleQueueListTap(var4, var6) : this.handleHubListTap(var4, var6, this.channelForTab());
            }
         } else {
            return true;
         }
      } else {
         return super.method_25406(var1);
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.leftTab == 0 && this.pickPlaylistOpen && var1 < this.lx) {
         this.plPickScroll = Math.max(0.0F, this.plPickScroll - (float)var7 * 18.0F);
         return true;
      }

      if (this.leftTab == 1 && var1 < this.lx) {
         float var12 = this.py + 50.0F;
         if (var3 >= var12 && var3 <= var12 + 54.0F) {
            this.plListScroll = Math.max(0.0F, this.plListScroll - (float)var7 * 18.0F);
         } else {
            this.plTrackScroll = Math.max(0.0F, this.plTrackScroll - (float)var7 * 20.0F);
         }

         return true;
      } else {
         if (this.panelTab == 0) {
            if (Anim.seconds() - this.lastUserScroll >= 3.0) {
               this.userScroll = this.scroll;
            }

            this.userScroll -= (float)var7 * 30.0F;
            this.lastUserScroll = Anim.seconds();
         } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
            float var11 = this.maxRightScrollForPanel(100);
            this.spotifySubScroll = Math.max(0.0F, Math.min(var11, this.spotifySubScroll - (float)var7 * 26.0F));
         } else if (this.panelTab == 4) {
            float var9 = this.maxRightScrollForPanel(4);
            this.queueScroll = Math.max(0.0F, Math.min(var9, this.queueScroll - (float)var7 * 26.0F));
         } else {
            float var10 = this.maxRightScrollForPanel(this.panelTab);
            this.hubScroll = Math.max(0.0F, Math.min(var10, this.hubScroll - (float)var7 * 26.0F));
         }

         return true;
      }
   }

   public boolean method_25404(class_11908 var1) {
      if (this.plImportFocused) {
         boolean importControl = (var1.comp_4797() & 10) != 0;
         int importKey = var1.comp_4795();
         if (importKey == 257 || importKey == 335) {
            PlaylistManager.Playlist target = PlaylistManager.get().selectedPlaylist();
            if (target != null && !this.plImportUrl.isBlank()) {
               Dev.lyricszymu.media.YouTubeOAuth.importPublicPlaylist(this.plImportUrl, target.id);
               this.plImportUrl = "";
               this.plImportFocused = false;
            } else {
               PlaylistManager.get().setStatusNotice("Pilih playlist tujuan dan tempel URL YouTube.");
            }
            return true;
         }
         if (importControl && importKey == 86) {
            String clipboard = class_310.method_1551().field_1774.method_1460();
            if (clipboard != null) this.plImportUrl = (this.plImportUrl + clipboard.trim()).replaceAll("[\\r\\n]", "");
            if (this.plImportUrl.length() > 512) this.plImportUrl = this.plImportUrl.substring(0, 512);
            return true;
         }
         if (importKey == 259) {
            if (importControl) this.plImportUrl = "";
            else if (!this.plImportUrl.isEmpty()) this.plImportUrl = this.plImportUrl.substring(0, this.plImportUrl.length() - 1);
            return true;
         }
         if (importKey == 256) {
            this.plImportFocused = false;
            return true;
         }
         return true;
      } else if (this.plNameFocused) {
         boolean var8 = (var1.comp_4797() & 10) != 0;
         int var11 = var1.comp_4795();
         if (var11 == 257 || var11 == 335) {
            PlaylistManager.get().createPlaylist(this.plNewName);
            this.plNewName = "";
            this.plNameFocused = false;
            this.plTrackScroll = 0.0F;
            UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            return true;
         }

         if (var8 && var11 == 86) {
            String var12 = class_310.method_1551().field_1774.method_1460();
            if (var12 != null) {
               this.plNewName = (this.plNewName + var12.trim()).replaceAll("[\\r\\n]", "");
               if (this.plNewName.length() > 40) {
                  this.plNewName = this.plNewName.substring(0, 40);
               }
            }

            return true;
         } else if (var11 == 259) {
            if (var8) {
               this.plNewName = "";
            } else if (!this.plNewName.isEmpty()) {
               this.plNewName = this.plNewName.substring(0, this.plNewName.length() - 1);
            }

            return true;
         } else if (var11 == 256) {
            this.plNameFocused = false;
            return true;
         } else {
            return true;
         }
      } else if (this.searchFocused) {
         boolean var7 = (var1.comp_4797() & 10) != 0;
         int var10 = var1.comp_4795();
         if (var10 == 257 || var10 == 335) {
            this.searchFocused = false;
            this.triggerHubSearch();
            return true;
         }

         if (var7 && var10 == 86) {
            String var4 = class_310.method_1551().field_1774.method_1460();
            if (var4 != null) {
               this.searchText = (this.searchText + var4.trim()).replaceAll("[\\r\\n]", "");
            }

            return true;
         } else if (var10 == 259) {
            if (var7) {
               this.searchText = "";
            } else if (!this.searchText.isEmpty()) {
               this.searchText = this.searchText.substring(0, this.searchText.length() - 1);
            }

            return true;
         } else if (var10 == 256) {
            this.searchFocused = false;
            return true;
         } else {
            return true;
         }
      } else if (this.editing) {
         int var6 = var1.comp_4795();
         if (var6 == 257 || var6 == 335) {
            long var9 = parseTime(this.timeText);
            Track var5 = MediaManager.get().track();
            if (var9 >= 0L && var5 != null) {
               if (var5.durationMs > 0L) {
                  var9 = Math.min(var9, var5.durationMs - 500L);
               }

               this.jump(Math.max(0L, var9));
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            }

            this.editing = false;
         } else if (var6 == 259) {
            if (!this.timeText.isEmpty()) {
               this.timeText = this.timeText.substring(0, this.timeText.length() - 1);
            }
         } else if (var6 == 256) {
            this.editing = false;
         }

         return true;
      } else {
         int var2 = var1.comp_4795();
         if (var2 != 265 && var2 != 264) {
            if (var2 != 256 && (Keys.openPlayer == null || !Keys.openPlayer.method_1417(var1))) {
               if (var2 == 32) {
                  MediaManager.get().playPause();
                  UiSounds.play(UiSounds.CLICK);
                  return true;
               } else if (var2 == 262) {
                  MediaManager.get().next();
                  return true;
               } else if (var2 == 263) {
                  MediaManager.get().previous();
                  return true;
               } else {
                  return super.method_25404(var1);
               }
            } else {
               this.method_25419();
               return true;
            }
         } else {
            float var3 = AppVolume.get();
            if (var3 >= 0.0F) {
               AppVolume.set(var3 + (var2 == 265 ? 0.05F : -0.05F));
               UiSounds.play(UiSounds.SLIDER, 1.0F);
            }

            return true;
         }
      }
   }

   public void method_25419() {
      if (!this.closing) {
         this.closing = true;
         UiSounds.play(UiSounds.CLOSE, 0.95F);
      }
   }

   public void method_25432() {
      HubThumbCache.clear();
      super.method_25432();
   }

   private void finish() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   public boolean method_25422() {
      return false;
   }
}
