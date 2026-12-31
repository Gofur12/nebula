package dev.nebulamusicmusic.config;

import dev.nebulamusicmusic.gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.streambridge.request.RequestAccessMode;
import java.util.Map;

public class NebulaConfig {
   public int configVersion = 25;
   // Soundify controls are independent of music playback.
   public boolean soundifyEnabled = false;
   public float soundifyVolume = 0.6F;
   public boolean enabled = true;
   public boolean uiSounds = true;
   public float uiVolume = 0.6F;
   public int soundStyle = 0;
   public UiTheme uiTheme = UiTheme.RE_GLASS;
   public String reGlassTintHex = "#0F172A";
   public float reGlassAlpha = 0.55F;
   public String reGlassAccentHex = "#38BDF8";
   public float reGlassAccentAlpha = 0.78F;
   public boolean reGlassSyncAccent = true;
   public boolean enableGlobalVanillaTheme = true;
   public NebulaConfig.CodeLyricsBgMode codeLyricsBg = NebulaConfig.CodeLyricsBgMode.AUTO;
   public boolean ambientSplitMode = true;
   public boolean foxTailVisualizer = false;
   public boolean songChime = false;
   public NebulaConfig.Source source = NebulaConfig.Source.SPOTIFY;
   public int syncOffsetMs = 0;
   public int lyricOffsetMs = 0;
   public Map<String, Integer> songOffsets = new HashMap<>();
   public boolean autoCacheAudio = true;
   public int autoCacheMaxMb = 500;
   public boolean showLyrics = true;
   public boolean lyricsOn = true;
   public NebulaConfig.LyricsStyle lyricsStyle = NebulaConfig.LyricsStyle.FLOATING;
   public boolean world3dFollowCamera = true;
   public boolean modernFollowCamera = true;
   public NebulaConfig.WorldLyricLayout world3dLayout = NebulaConfig.WorldLyricLayout.STACKED;
   public NebulaConfig.WorldLyricColorMode world3dColorMode = NebulaConfig.WorldLyricColorMode.THEME_SYNC;
   public NebulaConfig.WorldLyricNeonColor world3dNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
   public NebulaConfig.WorldLyricExitMode world3dExitMode = NebulaConfig.WorldLyricExitMode.DEFAULT_FADE;
   public boolean world3dFoxWisps = false;
   public NebulaConfig.KineticDimension kineticDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticDimension collagePopDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticDimension stickerPulseDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticColorMode kineticColorMode = NebulaConfig.KineticColorMode.PASTEL;
   public NebulaConfig.WorldLyricNeonColor kineticNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
   public boolean sparkleDriftThemeAccent = false;
   public boolean skyWords = false;
   public int airMode = 0;
   public boolean followView = false;
   public boolean viewLock = false;
   public boolean showUnderground = false;
   public boolean musicNotes = true;
   public boolean randomPosition = true;
   public boolean sentenceMode = false;
   public boolean allCaps = true;
   public boolean skyFollow = true;
   public float floatHeight = 0.0F;
   public float lyricsScale = 0.8F;
   public float lyricsDistance = 1.0F;
   public float skyDistance = 150.0F;
   public int textShadow = 1;
   public int shadowColor = 0;
   public boolean varySizes = true;
   public boolean arcLayout = true;
   public int maxLines = 1;
   public String font = "righteous";
   public NebulaConfig.TextStyle textStyle = NebulaConfig.TextStyle.NEON;
   public String theme = "lavender";
   public boolean customTheme = false;
   public int singleColor = 0;
   public int customMain = -2838729;
   public int customA = -6769;
   public int customB = -7035976;
   public boolean twoColor = true;
   public float twoColorStrength = 0.6F;
   public int twoColorColor = 0;
   public boolean glow = true;
   public float glowIntensity = 0.7F;
   public int glowColor = 0;
   public boolean ultraPerf = false;
   public int quality = 1;
   public int profile = 0;
   public float textOpacity = 1.0F;
   public NebulaConfig.EnterAnim enterAnim = NebulaConfig.EnterAnim.WORD;
   public NebulaConfig.ExitAnim exitAnim = NebulaConfig.ExitAnim.FLOAT_UP;
   public float animSpeed = 1.0F;
   public boolean beatGlow = false;
   public int accentColor = 0;
   public int barColor = 0;
   public boolean showTopBar = true;
   public boolean showTopbarIsland = true;
   // Stream-only custom image overlay; independent of music/client overlays.
   public boolean streamCustomOverlayEnabled = false;
   public String streamCustomOverlayPath = "";
   public boolean streamCustomOverlayChroma = false;
   public int streamCustomOverlayKey = 0x00FF00;
   public float streamCustomOverlayX = 0.1F;
   public float streamCustomOverlayY = 0.1F;
   public float streamCustomOverlayWidth = 0.3F;
   public float streamCustomOverlayMaxHeight = 1.0F;
   public float streamCustomOverlayOpacity = 1.0F;
   public float streamCustomOverlayTolerance = 0.20F;
   public boolean chroma = false;
   public boolean skyAlways = true;
   public int chromaColor = 0;
   public boolean customHotbar = false;
   public int hotbarColor = 0;
   public int hotbarBarColor = 0;
   /** 0 = legacy glass, 1 = Crystal Wave, 2 = Aurora Bar. */
   public int hotbarStyle = 1;
   public boolean hudPlayer = false;
   public boolean hudPlayerLyrics = true;
   public float playerX = -1.0F;
   public float playerY = -1.0F;
   public float playerScale = 1.0F;
   public float extraHudScale = 1.0F;
   public boolean nebulaBadgeEnabled = true;
   public NebulaConfig.NebulaBadgeCorner nebulaBadgeCorner = NebulaConfig.NebulaBadgeCorner.TOP_LEFT;
   public boolean nebulaHubMorphAnim = true;
   public float nebulaBadgeX = -1.0F;
   public float nebulaBadgeY = -1.0F;
   public int hudColorMode = 0;
   public boolean hudRound = true;
   public NebulaConfig.UiFrameTheme extraHubUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;
   public NebulaConfig.TopBarStyle topBarStyle = NebulaConfig.TopBarStyle.KARAOKE;
   public NebulaConfig.TopBarShape topBarShape = NebulaConfig.TopBarShape.ISLAND;
   public boolean clock = false;
   public boolean ping = false;
   public boolean fps = false;
   public String topBarFont = "outfit";
   public float topBarScale = 1.0F;
   public float topBarX = 0.5F;
   public float topBarY = 0.0F;
   public float screenLyricsX = 0.5F;
   public float screenLyricsY = 0.32F;
   public boolean showOnlyWhenPlaying = false;
   public boolean hideWhenStopped = false;
   public boolean dimWhenIdle = true;
   public boolean mediaKeys = true;
   public boolean hideInScreenshots = true;
   public Map<String, String> profiles = new LinkedHashMap<>();

   public boolean lyricsShown() {
      return this.lyricsOn && this.showLyrics;
   }

   public NebulaConfig.UiFrameTheme extraHubFrame() {
      return this.extraHubUiFrame == null ? NebulaConfig.UiFrameTheme.DEFAULT : this.extraHubUiFrame;
   }

   public enum CodeLyricsBgMode {
      AUTO,
      ALWAYS,
      OFF,
      AMBIENT_MUSIC;
   }

   public enum EnterAnim {
      WORD,
      FADE,
      RISE,
      NEON;
   }

   public enum ExitAnim {
      FLOAT_UP,
      DRIFT,
      FADE;
   }

   public enum KineticColorMode {
      PASTEL,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      TERMINAL;
   }

   public enum KineticDimension {
      MODE_2D,
      MODE_3D;
   }

   public enum LyricsStyle {
      SKY,
      FLOATING,
      SCREEN,
      WALL,
      WORLD_3D,
      KINETIC,
      COLLAGE_POP,
      STICKER_PULSE,
      SPARKLE_DRIFT;
   }

   public enum NebulaBadgeCorner {
      TOP_LEFT,
      TOP_RIGHT,
      BOTTOM_LEFT,
      BOTTOM_RIGHT;
   }

   public enum Source {
      SPOTIFY,
      YOUTUBE,
      ANY,
      YTMUSIC,
      SOUNDCLOUD;
   }

   public enum TextStyle {
      NEON,
      CLEAN;
   }

   public enum TopBarShape {
      ISLAND,
      NOTCH;
   }

   public enum TopBarStyle {
      KARAOKE,
      SIMPLE;
   }

   public enum UiFrameTheme {
      DEFAULT("nebula.frame.default", -7035976),
      AUTO("nebula.frame.auto", -13058568),
      OVERWORLD("nebula.frame.overworld", -11870592),
      NETHER("nebula.frame.nether", -298619),
      END("nebula.frame.end", -4160260);

      public final String langKey;
      public final int dotColor;

      UiFrameTheme(String nullxx, int nullxxx) {
         this.langKey = nullxx;
         this.dotColor = nullxxx;
      }

      public NebulaConfig.UiFrameTheme next() {
         NebulaConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }

      public NebulaConfig.UiFrameTheme prev() {
         NebulaConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + var1.length - 1) % var1.length];
      }
   }

   public enum WorldLyricColorMode {
      THEME_SYNC,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      FOX_AMBER;
   }

   public enum WorldLyricExitMode {
      DEFAULT_FADE,
      CASCADE_FALL;
   }

   public enum WorldLyricLayout {
      STACKED,
      SINGLE_LINE;
   }

   public enum WorldLyricNeonColor {
      CYAN(-16715521),
      MAGENTA(-52276),
      GREEN(-12976364);

      public final int argb;

      WorldLyricNeonColor(int nullxx) {
         this.argb = nullxx;
      }
   }

   // --- Pengaturan modul stream (dari LyricsZymu) ---
   public float streamChatScale = 1.0F;

   public int streamTimerInitialSec = 1800;

   public float streamFollowerY = -1.0F;

   public boolean streamFilterBlockWholeMessage = false;

   public int streamSaweriaPort = 21214;

   public NebulaConfig.MusicOverlayStyle musicOverlayStyle = NebulaConfig.MusicOverlayStyle.CLASSIC;

   public float streamDonationScale = 1.0F;

   public float streamChatX = -1.0F;

   public boolean streamTiktokLocalMode = false;

   public NebulaConfig.MusicOverlayStyle overlayStyle() {
      return this.musicOverlayStyle == null ? NebulaConfig.MusicOverlayStyle.CLASSIC : this.musicOverlayStyle;
   }

   public boolean wingsEnabled = true;

   public String streamDeviceBrandOverride = "";

   public float streamNotifSoundVolume = 0.85F;

   public float streamFloatingChat3dScale = 1.0F;

   public long streamRequestMinDonationIdr = 0L;

   public int streamRequestUserCooldownSec = 900;

   public float streamAlertY = -1.0F;

   public int chatBubble3dMaxVisible = 7;

   public String streamRequestSourcePriority = "LOCAL";

   public String streamCustomNotifSound = "";

   public boolean streamLikeNoticeEnabled = true;

   public String streamSaweriaKey = "";

   public float streamRequesterScale = 1.0F;

   public boolean streamSaweriaEnabled = false;

   public boolean streamTimerEnabled = true;

   public long streamTimerRemainingMs = 1800000L;

   public float streamAlertScale = 1.0F;

   public boolean glassDeckLiveFeed = true;

   public int streamChatDurationSec = 8;

   public float streamChatY = -1.0F;

   public boolean streamRequestDonorPriority = true;

   public NebulaConfig.ChatBubbleTheme bubbleTheme() {
      return this.chatBubbleTheme == null ? NebulaConfig.ChatBubbleTheme.DEFAULT : this.chatBubbleTheme;
   }

   public float streamDeviceScale = 1.0F;

   public boolean streamBridgeEnabled = false;

   public float streamTimerY = -1.0F;

   public int chatBubble3dMaxPinned = 3;

   public int streamRequestMaxDurationSec = 480;

   public boolean streamChatHud = true;
   public int streamChatNamePalette = 0;
   public int streamChatBodyPalette = 0;

   public List<String> streamBanwords = new ArrayList<>();

   public NebulaConfig.UiFrameTheme streamFrame() {
      return this.streamUiFrame == null ? NebulaConfig.UiFrameTheme.DEFAULT : this.streamUiFrame;
   }

   public String streamYoutubeTarget = "";

   public static String liveReqProviderDisplayName(String provider) {
      return "Nebula Music";
   }

   public float streamDeviceX = -1.0F;

   public float streamQueueScale = 1.0F;

   public NebulaConfig.StreamChatUiStyle chatUiStyle() {
      return this.streamChatUiStyle == null ? NebulaConfig.StreamChatUiStyle.RE_GLASS_CARD : this.streamChatUiStyle;
   }

   public boolean streamBridgeActivated = false;

   public static final class DonationTimeRule {
      public long amountIdr;
      public int addSeconds;

      public DonationTimeRule() {
      }

      public DonationTimeRule(long var1, int var3) {
         this.amountIdr = Math.max(100L, var1);
         this.addSeconds = Math.max(1, Math.min(86400, var3));
      }
   }

   public boolean chatBubble3dInteractEnabled = true;

   public String sociaBuzzOverlayUrl = "";

   public String streamTiktokUsername = "";

   public boolean streamFollowerToastEnabled = true;

   public boolean streamRequestAutoPlay = true;
   /** Experimental: song requests are handled by the native stream runtime. */
   public boolean streamNativeRuntime = false;
   /** Experimental: platform connections use the native stream connectors. */
   public boolean streamNativeConnectors = false;

   public boolean streamRequestAutoBgmFallback = false;

   public float streamQueueX = -1.0F;

   public float streamTimerScale = 1.0F;

   public NebulaConfig.StreamChatDirection streamChatDirection = NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP;

   public String streamTiktokLocalUrl = "ws://localhost:21213";

   public int chatBubble3dDurationMs = 5500;

   public String zymuKey = "";

   public boolean streamAlertBanner = true;

   public float streamQueueY = -1.0F;

   public boolean streamFloatingChat3dEnabled = false;

   public enum StreamChatUiStyle {
      RE_GLASS_CARD("Re Glass Card"),
      FLOATING_BUBBLE("Floating Bubble"),
      MINIMAL_TICKER("Minimal Ticker"),
      NEON_TERMINAL("Neon / Terminal"),
      CHAT_BUBBLE_3D("3D Chat Bubble");

      public final String label;

      StreamChatUiStyle(String nullxx) {
         this.label = nullxx;
      }

      public String localizedLabel() {
         String var1 = "lyricszymu.chat_style." + this.name().toLowerCase(Locale.ROOT);
         String var2 = Ui.tr(var1);
         return var2 != null && !var2.equals(var1) ? var2 : this.label;
      }

      public NebulaConfig.StreamChatUiStyle next() {
         NebulaConfig.StreamChatUiStyle[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   public boolean streamDeviceTickerEnabled = true;

   public String liveReqMusicProvider = "LOCAL";

   public float streamRequesterY = -1.0F;

   public enum ChatBubblePopAnim {
      POP("pop", "lyricszymu.bubble_pop.pop", "Balon Pecah"),
      SHATTER("shatter", "lyricszymu.bubble_pop.shatter", "Pecah Kaca"),
      VORTEX("vortex", "lyricszymu.bubble_pop.vortex", "Pusaran Portal"),
      SLICE("slice", "lyricszymu.bubble_pop.slice", "Belah Katana"),
      IMPLODE("implode", "lyricszymu.bubble_pop.implode", "Ledakan Hitam"),
      ASCEND_PIXEL("ascend_pixel", "lyricszymu.bubble_pop.ascend_pixel", "Uap Partikel");

      public final String id;
      public final String langKey;
      public final String fallbackLabel;

      ChatBubblePopAnim(String nullxx, String nullxxx, String nullxxxx) {
         this.id = nullxx;
         this.langKey = nullxxx;
         this.fallbackLabel = nullxxxx;
      }

      public String localizedLabel() {
         String var1 = Ui.tr(this.langKey);
         return var1 != null && !var1.equals(this.langKey) ? var1 : this.fallbackLabel;
      }

      public NebulaConfig.ChatBubblePopAnim next() {
         NebulaConfig.ChatBubblePopAnim[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }

      public NebulaConfig.ChatBubblePopAnim prev() {
         NebulaConfig.ChatBubblePopAnim[] var1 = values();
         return var1[(this.ordinal() + var1.length - 1) % var1.length];
      }
   }

   public float streamDonationX = -1.0F;

   public static final String[] LIVE_REQ_PROVIDERS = new String[]{"LOCAL"};

   public float streamHudOpacity = 0.92F;

   public int streamTimerCoinRateIdr = 250;

   public String streamBridgeLicenseHash = "";

   public List<NebulaConfig.DonationTimeRule> streamTimerTiers = defaultTimerTiers();

   public String streamDeviceSocOverride = "";

   public boolean streamTimerRunning = false;

   public boolean enable3dChatBubbles = true;

   public enum ChatBubbleTheme {
      DEFAULT("default", "lyricszymu.chat_theme.default", "Bawaan", -7035976),
      CHRISTMAS("christmas", "lyricszymu.chat_theme.christmas", "Natal", -8530948),
      BEACH("beach", "lyricszymu.chat_theme.beach", "Pantai", -13773633),
      HALLOWEEN("halloween", "lyricszymu.chat_theme.halloween", "Halloween", -34280);

      public final String id;
      public final String langKey;
      public final String fallbackLabel;
      public final int dotColor;

      ChatBubbleTheme(String nullxx, String nullxxx, String nullxxxx, int nullxxxxx) {
         this.id = nullxx;
         this.langKey = nullxxx;
         this.fallbackLabel = nullxxxx;
         this.dotColor = nullxxxxx;
      }

      public String localizedLabel() {
         String var1 = Ui.tr(this.langKey);
         return var1 != null && !var1.equals(this.langKey) ? var1 : this.fallbackLabel;
      }

      public NebulaConfig.ChatBubbleTheme next() {
         NebulaConfig.ChatBubbleTheme[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   public String streamBridgeLicenseKey = "";

   public float streamRequesterX = -1.0F;

   public float streamDonationY = -1.0F;

   public float streamFollowerScale = 1.0F;

   public NebulaConfig.ChatBubblePopAnim chatBubble3dPopAnim = NebulaConfig.ChatBubblePopAnim.POP;

   public NebulaConfig.StreamChatDirection chatDirection() {
      return this.streamChatDirection == null ? NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP : this.streamChatDirection;
   }

   public String chatBubble3dSpawnZones = "ALL";

   public int streamRequestMaxQueue = 10;

   public float streamFollowerX = -1.0F;

   public boolean streamQueueHudEnabled = true;

   public boolean streamRequestRequireApproval = false;

   public String streamDonationGoalTitle = "Target Donasi Stream";

   public List<String> streamBlockedUsers = new ArrayList<>();

   public boolean streamTimerAutoMultiple = true;

   public enum MusicOverlayStyle {
      CLASSIC("Klasik"),
      GLASS_DECK("Glass Deck");

      public final String label;

      MusicOverlayStyle(String nullxx) {
         this.label = nullxx;
      }

      public NebulaConfig.MusicOverlayStyle next() {
         NebulaConfig.MusicOverlayStyle[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   public String streamTiktokSignKey = "";

   public NebulaConfig.StreamChatUiStyle streamChatUiStyle = NebulaConfig.StreamChatUiStyle.RE_GLASS_CARD;

   public float chatBubble3dScale = 1.0F;

   public boolean streamRequesterBadge = true;

   public boolean streamNotifSoundEnabled = true;

   public String streamTiktokTarget = "";

   public boolean streamChat3dMode = false;

   public int streamRequestMaxPerUser = 2;

   public float streamAlertX = -1.0F;

   public NebulaConfig.ChatAvatarShape avatarShape() {
      return this.chatAvatarShape == null ? NebulaConfig.ChatAvatarShape.CIRCLE : this.chatAvatarShape;
   }

   public int streamRequestVoteSkipThreshold = 3;

   public NebulaConfig.ChatAvatarShape chatAvatarShape = NebulaConfig.ChatAvatarShape.CIRCLE;

   public float streamTimerX = -1.0F;

   public RequestAccessMode streamRequestAccess = RequestAccessMode.ALL;

   public int streamRequestDonorMaxDurationSec = 900;

   // Migrate old external provider settings to the built-in music source.
   public static String normalizeLiveReqProvider(String provider) {
      return "LOCAL";
   }

   public boolean streamDeviceTickerShowFps = true;

   public int streamRequestGlobalCooldownSec = 15;

   public enum StreamChatDirection {
      BOTTOM_TO_TOP("Bawah -> Atas"),
      TOP_TO_BOTTOM("Atas -> Bawah");

      public final String label;

      StreamChatDirection(String nullxx) {
         this.label = nullxx;
      }

      public NebulaConfig.StreamChatDirection next() {
         NebulaConfig.StreamChatDirection[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   public long streamDonationGoalTargetIdr = 100000L;

   public boolean streamRequestEnabled = true;

   public boolean streamQuickToggleButton = true;

   public float streamDeviceY = -1.0F;

   public List<String> requestBlacklist = new ArrayList<>();

   public boolean streamTimerHudEnabled = true;

   public int streamTimerPer1kSec = 60;

   public String streamRequestBgmPlaylistId = "";

   public NebulaConfig.ChatBubblePopAnim bubblePopAnim() {
      return this.chatBubble3dPopAnim == null ? NebulaConfig.ChatBubblePopAnim.POP : this.chatBubble3dPopAnim;
   }

   public enum ChatAvatarShape {
      CIRCLE("lyricszymu.avatar_shape.circle", "Bulat"),
      SQUARE("lyricszymu.avatar_shape.square", "Kotak");

      public final String langKey;
      public final String fallbackLabel;

      ChatAvatarShape(String nullxx, String nullxxx) {
         this.langKey = nullxx;
         this.fallbackLabel = nullxxx;
      }

      public String localizedLabel() {
         String var1 = Ui.tr(this.langKey);
         return var1 != null && !var1.equals(this.langKey) ? var1 : this.fallbackLabel;
      }

      public NebulaConfig.ChatAvatarShape next() {
         NebulaConfig.ChatAvatarShape[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   public boolean streamDonationGoalEnabled = true;

   public NebulaConfig.UiFrameTheme streamUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;

   public NebulaConfig.ChatBubbleTheme chatBubbleTheme = NebulaConfig.ChatBubbleTheme.DEFAULT;

   public boolean streamJoinNotify = true;

   public static List<NebulaConfig.DonationTimeRule> defaultTimerTiers() {
      ArrayList var0 = new ArrayList(4);
      var0.add(new NebulaConfig.DonationTimeRule(1000L, 60));
      var0.add(new NebulaConfig.DonationTimeRule(2000L, 120));
      var0.add(new NebulaConfig.DonationTimeRule(5000L, 360));
      var0.add(new NebulaConfig.DonationTimeRule(10000L, 900));
      return var0;
   }

}
