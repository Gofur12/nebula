package Dev.lyricszymu.config;

import Dev.lyricszymu.gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LZConfig {
   public int configVersion = 21;
   public boolean enabled = true;
   public boolean uiSounds = true;
   public float uiVolume = 0.6F;
   public int soundStyle = 0;
   public UiTheme uiTheme = UiTheme.OBSIDIAN_GOLD;
   public boolean enableGlobalVanillaTheme = true;
   public boolean songChime = false;
   public LZConfig.Source source = LZConfig.Source.SPOTIFY;
   public int syncOffsetMs = 0;
   public int lyricOffsetMs = 0;
   public Map<String, Integer> songOffsets = new HashMap<>();
   public boolean showLyrics = true;
   public boolean lyricsOn = true;
   public LZConfig.LyricsStyle lyricsStyle = LZConfig.LyricsStyle.FLOATING;
   public boolean world3dFollowCamera = true;
   public LZConfig.WorldLyricLayout world3dLayout = LZConfig.WorldLyricLayout.STACKED;
   public LZConfig.WorldLyricColorMode world3dColorMode = LZConfig.WorldLyricColorMode.THEME_SYNC;
   public LZConfig.WorldLyricNeonColor world3dNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
   public LZConfig.WorldLyricExitMode world3dExitMode = LZConfig.WorldLyricExitMode.DEFAULT_FADE;
   public LZConfig.KineticDimension kineticDimension = LZConfig.KineticDimension.MODE_2D;
   public LZConfig.KineticColorMode kineticColorMode = LZConfig.KineticColorMode.PASTEL;
   public LZConfig.WorldLyricNeonColor kineticNeonColor = LZConfig.WorldLyricNeonColor.CYAN;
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
   public boolean autoPerf = true;
   public boolean ultraPerf = false;
   public int targetFps = 60;
   public int quality = 1;
   // Migrated LyricsZymu HUD/performance settings retained for profile compatibility.
   public int profile = 0;
   public boolean fpsBoost = false;
   public String boostBefore = "";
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
   public int hudColorMode = 0;
   public Map<String, String> profiles = new java.util.LinkedHashMap<>();
   public float textOpacity = 1.0F;
   public LZConfig.EnterAnim enterAnim = LZConfig.EnterAnim.WORD;
   public LZConfig.ExitAnim exitAnim = LZConfig.ExitAnim.FLOAT_UP;
   public float animSpeed = 1.0F;
   public boolean beatGlow = false;
   public int accentColor = 0;
   public int barColor = 0;
   public boolean showTopBar = true;
   public boolean chroma = false;
   public int chromaColor = 0;
   public boolean customHotbar = false;
   public int hotbarColor = 0;
   public int hotbarBarColor = 0;
   public boolean hudRound = true;
   public LZConfig.TopBarStyle topBarStyle = LZConfig.TopBarStyle.KARAOKE;
   public LZConfig.TopBarShape topBarShape = LZConfig.TopBarShape.ISLAND;
   public boolean clock = false;
   public boolean ping = false;
   public boolean fps = false;
   public String topBarFont = "outfit";
   public float topBarScale = 1.0F;
   public float topBarX = 0.5F;
   public float topBarY = 0.02F;
   public float screenLyricsX = 0.5F;
   public float screenLyricsY = 0.32F;
   public boolean showOnlyWhenPlaying = true;
   public boolean hideWhenStopped = false;
   public boolean dimWhenIdle = true;
   public boolean mediaKeys = true;
   public boolean hideInScreenshots = true;

   public boolean lyricsShown() {
      return this.lyricsOn && this.showLyrics;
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
      KINETIC;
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

   public enum WorldLyricColorMode {
      THEME_SYNC,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE;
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
}
