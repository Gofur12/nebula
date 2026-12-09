package Dev.lyricszymu.config;

import Dev.lyricszymu.gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LZConfig {
   public int configVersion = 24;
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
   public LZConfig.CodeLyricsBgMode codeLyricsBg = LZConfig.CodeLyricsBgMode.AUTO;
   public boolean ambientSplitMode = true;
   public boolean foxTailVisualizer = false;
   public boolean songChime = false;
   public LZConfig.Source source = LZConfig.Source.SPOTIFY;
   public int syncOffsetMs = 0;
   public int lyricOffsetMs = 0;
   public Map<String, Integer> songOffsets = new HashMap<>();
   public boolean showLyrics = true;
   public boolean lyricsOn = true;
   public LZConfig.LyricsStyle lyricsStyle = LZConfig.LyricsStyle.FLOATING;
   public boolean world3dFollowCamera = true;
   public boolean modernFollowCamera = true;
   public LZConfig.WorldLyricLayout world3dLayout = LZConfig.WorldLyricLayout.STACKED;
   public LZConfig.WorldLyricColorMode world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
   public LZConfig.WorldLyricNeonColor world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
   public LZConfig.WorldLyricExitMode world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
   public boolean world3dFoxWisps = false;
   public LZConfig.KineticDimension kineticDimension = LZConfig.KineticDimension.MODE_2D;
   public LZConfig.KineticDimension collagePopDimension = LZConfig.KineticDimension.MODE_2D;
   public LZConfig.KineticDimension stickerPulseDimension = LZConfig.KineticDimension.MODE_2D;
   public LZConfig.KineticColorMode kineticColorMode = LZConfig.KineticColorMode.PASTEL;
   public LZConfig.WorldLyricNeonColor kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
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
   public int skyColor = 0;
   public int plainSkyColor = 0;
   public int customTop = -16777216;
   public int customHorizon = -16777216;
   public int customAurora1 = -1;
   public int customAurora2 = -1;
   public boolean customAurora = true;
   public boolean customStars = false;
   public boolean customMoon = false;
   public boolean customShooting = true;
   public int customWeather = 0;
   public boolean weatherRain = false;
   public boolean weatherSnow = false;
   public boolean weatherEmbers = false;
   public float lyricsScale = 0.8F;
   public float lyricsDistance = 1.0F;
   public float skyDistance = 150.0F;
   public int textShadow = 1;
   public int shadowColor = 0;
   public boolean varySizes = true;
   public boolean arcLayout = true;
   public int maxLines = 1;
   public String font = "righteous";
   public LZConfig.TextStyle textStyle = LZConfig.TextStyle.NEON;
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
   public boolean autoPerf = true;
   public boolean ultraPerf = false;
   public int targetFps = 60;
   public int quality = 1;
   public int profile = 0;
   public boolean fpsBoost = false;
   public String boostBefore = "";
   public boolean fxSkyColor = true;
   public boolean fxWeather = true;
   public boolean fxAurora = true;
   public boolean fxStars = true;
   public String lastSky = "";
   public float textOpacity = 1.0F;
   public LZConfig.EnterAnim enterAnim = LZConfig.EnterAnim.WORD;
   public LZConfig.ExitAnim exitAnim = LZConfig.ExitAnim.FLOAT_UP;
   public float animSpeed = 1.0F;
   public boolean beatGlow = false;
   public boolean stars = true;
   public float starDensity = 0.6F;
   public boolean motes = false;
   public float moteDensity = 0.5F;
   public boolean streaks = true;
   public String skyPreset = "off";
   public int accentColor = 0;
   public int barColor = 0;
   public int starColor = 0;
   public int moteColor = 0;
   public int streakColor = 0;
   public float streakDensity = 0.5F;
   public boolean showTopBar = true;
   public boolean showTopbarIsland = true;
   public boolean chroma = false;
   public boolean skyAlways = true;
   public int chromaColor = 0;
   public boolean customHotbar = false;
   public int hotbarColor = 0;
   public int hotbarBarColor = 0;
   public boolean hudKeys = false;
   public boolean hudCps = false;
   public boolean hudPlayer = false;
   public boolean hudPlayerLyrics = true;
   public float keysX = -1.0F;
   public float keysY = -1.0F;
   public float cpsX = -1.0F;
   public float cpsY = -1.0F;
   public float playerX = -1.0F;
   public float playerY = -1.0F;
   public float keysScale = 1.0F;
   public float cpsScale = 1.0F;
   public float playerScale = 1.0F;
   public boolean extraHudEnabled = true;
   public boolean extraHudCoordsEnabled = true;
   public boolean extraHudHeldItemEnabled = true;
   public boolean extraHudPlayerStatusEnabled = true;
   public boolean extraHudPlayerAvatarEnabled = true;
   public boolean extraHudXpBarEnabled = true;
   public boolean extraHudHideVanillaStatus = false;
   public boolean extraHudArmorEnabled = true;
   public float extraHudX = -1.0F;
   public float extraHudY = -1.0F;
   public float extraHudStatusX = -1.0F;
   public float extraHudStatusY = -1.0F;
   public float extraHudArmorX = -1.0F;
   public float extraHudArmorY = -1.0F;
   public float extraHudScale = 1.0F;
   public boolean lzCornerBadge = true;
   public LZConfig.LzBadgeCorner lzBadgeCorner = LZConfig.LzBadgeCorner.TOP_LEFT;
   public boolean zymuHubMorphAnim = true;
   public float lzBadgeX = -1.0F;
   public float lzBadgeY = -1.0F;
   public int hudColorMode = 0;
   public boolean hudRound = true;
   public LZConfig.UiFrameTheme extraHubUiFrame = LZConfig.UiFrameTheme.DEFAULT;
   public LZConfig.TopBarStyle topBarStyle = LZConfig.TopBarStyle.KARAOKE;
   public LZConfig.TopBarShape topBarShape = LZConfig.TopBarShape.ISLAND;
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

   public LZConfig.UiFrameTheme extraHubFrame() {
      return this.extraHubUiFrame == null ? LZConfig.UiFrameTheme.DEFAULT : this.extraHubUiFrame;
   }

   public static enum CodeLyricsBgMode {
      AUTO,
      ALWAYS,
      OFF,
      AMBIENT_MUSIC;
   }

   public static enum EnterAnim {
      WORD,
      FADE,
      RISE,
      NEON;
   }

   public static enum ExitAnim {
      FLOAT_UP,
      DRIFT,
      FADE;
   }

   public static enum KineticColorMode {
      PASTEL,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      TERMINAL;
   }

   public static enum KineticDimension {
      MODE_2D,
      MODE_3D;
   }

   public static enum LyricsStyle {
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

   public static enum LzBadgeCorner {
      TOP_LEFT,
      TOP_RIGHT,
      BOTTOM_LEFT,
      BOTTOM_RIGHT;
   }

   public static enum Source {
      SPOTIFY,
      YOUTUBE,
      ANY,
      YTMUSIC,
      SOUNDCLOUD;
   }

   public static enum TextStyle {
      NEON,
      CLEAN;
   }

   public static enum TopBarShape {
      ISLAND,
      NOTCH;
   }

   public static enum TopBarStyle {
      KARAOKE,
      SIMPLE;
   }

   public static enum UiFrameTheme {
      DEFAULT("lyricszymu.frame.default", -7035976),
      AUTO("lyricszymu.frame.auto", -13058568),
      OVERWORLD("lyricszymu.frame.overworld", -11870592),
      NETHER("lyricszymu.frame.nether", -298619),
      END("lyricszymu.frame.end", -4160260);

      public final String langKey;
      public final int dotColor;

      private UiFrameTheme(String nullxx, int nullxxx) {
         this.langKey = nullxx;
         this.dotColor = nullxxx;
      }

      public LZConfig.UiFrameTheme next() {
         LZConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }

      public LZConfig.UiFrameTheme prev() {
         LZConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + var1.length - 1) % var1.length];
      }
   }

   public static enum WorldLyricColorMode {
      THEME_SYNC,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      FOX_AMBER;
   }

   public static enum WorldLyricExitMode {
      DEFAULT_FADE,
      CASCADE_FALL;
   }

   public static enum WorldLyricLayout {
      STACKED,
      SINGLE_LINE;
   }

   public static enum WorldLyricNeonColor {
      CYAN(-16715521),
      MAGENTA(-52276),
      GREEN(-12976364);

      public final int argb;

      private WorldLyricNeonColor(int nullxx) {
         this.argb = nullxx;
      }
   }
}
