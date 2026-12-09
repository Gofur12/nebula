package Dev.lyricszymu.app.sky;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.hud.Gfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public enum SkyPreset {
   SYNTHWAVE(721956, 5905006, 0.9F, 0.8F, false, 16732120, 4973567, SkyPreset.Weather.NONE, 0, true, 16759024),
   AURORA(133652, 731699, 0.85F, 1.0F, true, 4652976, 10124543, SkyPreset.Weather.NONE, 0, true, 10289108),
   NEBULA(459546, 1968698, 0.85F, 1.0F, false, 16736184, 7240959, SkyPreset.Weather.NONE, 0, true, 15780095),
   BLACK_HOLE(65541, 722456, 0.9F, 1.4F, false, 16757850, 16734766, SkyPreset.Weather.NONE, 0, false, 16766632),
   COSMOS(197132, 1182252, 0.9F, 1.7F, false, 11824127, 6015231, SkyPreset.Weather.NONE, 0, true, 14207231),
   NEON_CITY(329750, 2756170, 0.85F, 0.3F, false, 16727464, 3073791, SkyPreset.Weather.RAIN, 0, false, 16751320),
   GOLDEN_HOUR(2761552, 16751196, 0.7F, 0.15F, false, 16761466, 16743052, SkyPreset.Weather.FIREFLIES, 0, false, 16769208),
   COTTON_CANDY(5214453, 16763108, 0.85F, 0.0F, false, 16777215, 16766700, SkyPreset.Weather.NONE, 0, false, 16777215),
   SAKURA(3807820, 16757721, 0.6F, 0.3F, false, 16762598, 13144319, SkyPreset.Weather.PETALS, 0, false, 16762598),
   FROST(662064, 6264008, 0.75F, 0.8F, true, 12120319, 15137023, SkyPreset.Weather.SNOW, 15398655, false, 14677247),
   MIDNIGHT(131850, 1055290, 0.85F, 1.8F, false, 0, 0, SkyPreset.Weather.NONE, 15920861, true, 13161215),
   DEEP_SEA(136734, 739930, 0.8F, 0.3F, false, 6025958, 12124150, SkyPreset.Weather.NONE, 0, false, 11075572),
   BLOOD_MOON(1377030, 4852242, 0.85F, 0.6F, false, 16734794, 3803664, SkyPreset.Weather.EMBERS, 16726843, false, 16747146),
   STORM(921880, 3028034, 0.8F, 0.0F, false, 0, 0, SkyPreset.Weather.THUNDER, 0, false, 13161712),
   CUSTOM(656920, 2758216, 0.85F, 1.2F, true, 10719743, 16777215, SkyPreset.Weather.BLIZZARD, 0, true, 13219327),
   INFERNO(1704962, 8002566, 0.85F, 0.2F, false, 16747038, 16769658, SkyPreset.Weather.EMBERS, 0, false, 16757867),
   MATRIX(2052, 138252, 0.9F, 0.0F, false, 4652922, 14221280, SkyPreset.Weather.NONE, 0, false, 8191898),
   PRISM(459796, 1708086, 0.9F, 1.2F, false, 11824127, 4973567, SkyPreset.Weather.NONE, 0, true, 15126783),
   PULSAR(131852, 660528, 0.9F, 1.6F, false, 4973567, 11824127, SkyPreset.Weather.NONE, 0, true, 12580095),
   AQUARELL(15124712, 16770258, 0.8F, 0.0F, false, 16752329, 10475775, SkyPreset.Weather.PETALS, 0, false, 16777215),
   POLAR(1551, 670280, 0.9F, 0.0F, false, 3076288, 4951295, SkyPreset.Weather.NONE, 0, true, 10289128),
   GALAXY(131088, 1378360, 0.9F, 0.0F, false, 11824127, 6015231, SkyPreset.Weather.NONE, 0, true, 14207231),
   OCEAN(340843, 2932966, 0.9F, 0.0F, false, 6025958, 12124150, SkyPreset.Weather.NONE, 0, false, 12124159),
   ICE(662096, 6261990, 0.9F, 0.0F, false, 12120319, 15137023, SkyPreset.Weather.SNOW, 0, false, 14677247),
   PURPLE(656160, 4199518, 0.9F, 0.0F, false, 11824127, 14725375, SkyPreset.Weather.NONE, 0, true, 14729471),
   SUNSET(3021401, 16741158, 0.9F, 0.0F, false, 16757867, 16739950, SkyPreset.Weather.FIREFLIES, 0, false, 16765088),
   CHERRY(2034227, 9188224, 0.9F, 0.0F, false, 16762598, 13144319, SkyPreset.Weather.PETALS, 0, false, 16762598),
   CRIMSON(655362, 4195077, 0.9F, 0.0F, false, 16726826, 16747114, SkyPreset.Weather.EMBERS, 0, false, 16747146),
   THUNDER(198676, 1320010, 0.9F, 0.0F, false, 9416959, 13161727, SkyPreset.Weather.RAIN, 0, false, 13161712),
   RIFT(197388, 1706798, 0.9F, 1.2F, false, 11816191, 5042431, SkyPreset.Weather.NONE, 0, true, 15255807),
   SUPERNOVA(263698, 1055290, 0.9F, 1.4F, false, 16742988, 5032191, SkyPreset.Weather.NONE, 0, true, 16767168),
   WARP(132370, 662592, 0.9F, 0.6F, false, 9419007, 16777215, SkyPreset.Weather.NONE, 0, false, 13623551),
   SILK(135182, 735802, 0.9F, 0.9F, false, 3997616, 8019199, SkyPreset.Weather.FIREFLIES, 0, false, 13172712),
   ECLIPSE(330270, 8010268, 0.85F, 1.0F, false, 16769704, 16747069, SkyPreset.Weather.NONE, 0, true, 16771272);

   public static final int PAINTED = 20;
   public int top;
   public int horizon;
   public float strength;
   public float stars;
   public boolean aurora;
   public int aurora1;
   public int aurora2;
   public SkyPreset.Weather weather;
   public int moon;
   public boolean shootingStars;
   public int lyricColor;

   public boolean painted() {
      return this.ordinal() >= 20 && this.ordinal() <= THUNDER.ordinal();
   }

   private SkyPreset(
      int top,
      int horizon,
      float strength,
      float stars,
      boolean aurora,
      int aurora1,
      int aurora2,
      SkyPreset.Weather weather,
      int moon,
      boolean shootingStars,
      int lyricColor
   ) {
      this.top = top;
      this.horizon = horizon;
      this.strength = strength;
      this.stars = stars;
      this.aurora = aurora;
      this.aurora1 = aurora1;
      this.aurora2 = aurora2;
      this.weather = weather;
      this.moon = moon;
      this.shootingStars = shootingStars;
      this.lyricColor = lyricColor;
   }

   public boolean clouds() {
      return this == COTTON_CANDY;
   }

   public String key() {
      return "lyricszymu.sky." + this.name().toLowerCase(Locale.ROOT);
   }

   public String[] features() {
      List<String> f = new ArrayList<>();
      switch (this) {
         case SYNTHWAVE:
            f.add("lyricszymu.feat.synth");
         case AURORA:
         case SAKURA:
         case FROST:
         case MIDNIGHT:
         case BLOOD_MOON:
         case STORM:
         case CUSTOM:
         case POLAR:
         case GALAXY:
         case OCEAN:
         case ICE:
         case PURPLE:
         case SUNSET:
         case CHERRY:
         case CRIMSON:
         case THUNDER:
         default:
            break;
         case NEBULA:
            f.add("lyricszymu.feat.nebula");
            break;
         case BLACK_HOLE:
            f.add("lyricszymu.feat.blackhole");
            break;
         case COSMOS:
            f.add("lyricszymu.feat.galaxy");
            break;
         case NEON_CITY:
            f.add("lyricszymu.feat.beams");
            break;
         case GOLDEN_HOUR:
         case COTTON_CANDY:
            f.add("lyricszymu.feat.clouds");
            break;
         case DEEP_SEA:
            f.add("lyricszymu.feat.lagoon");
            break;
         case INFERNO:
            f.add("lyricszymu.feat.lava");
            break;
         case MATRIX:
            f.add("lyricszymu.feat.code");
            break;
         case PRISM:
         case PULSAR:
            f.add("lyricszymu.feat.beams");
            break;
         case AQUARELL:
            f.add("lyricszymu.feat.paint");
            break;
         case RIFT:
            f.add("lyricszymu.feat.rift");
            break;
         case SUPERNOVA:
            f.add("lyricszymu.feat.supernova");
            break;
         case WARP:
            f.add("lyricszymu.feat.warp");
            break;
         case SILK:
            f.add("lyricszymu.feat.silk");
            break;
         case ECLIPSE:
            f.add("lyricszymu.feat.eclipse");
      }

      if (this.aurora) {
         f.add("lyricszymu.feat.aurora");
      }

      if (this.stars >= 1.0F) {
         f.add("lyricszymu.feat.stars");
      }

      if (this.shootingStars) {
         f.add("lyricszymu.feat.shooting");
      }

      if (this.moon != 0) {
         f.add("lyricszymu.feat.moon");
      }

      if (this.weather != SkyPreset.Weather.NONE) {
         f.add("lyricszymu.feat." + this.weather.name().toLowerCase(Locale.ROOT));
      }

      return f.toArray(new String[0]);
   }

   public static SkyPreset[] order() {
      return new SkyPreset[]{
         RIFT,
         SUPERNOVA,
         WARP,
         SILK,
         ECLIPSE,
         INFERNO,
         MATRIX,
         PRISM,
         PULSAR,
         AQUARELL,
         SYNTHWAVE,
         AURORA,
         NEBULA,
         BLACK_HOLE,
         COSMOS,
         NEON_CITY,
         GOLDEN_HOUR,
         COTTON_CANDY,
         SAKURA,
         FROST,
         MIDNIGHT,
         DEEP_SEA,
         BLOOD_MOON,
         STORM,
         CUSTOM
      };
   }

   public static SkyPreset get(int i) {
      SkyPreset[] v = values();
      SkyPreset p = i >= 0 && i < v.length ? v[i] : null;
      if (p == CUSTOM) {
         applyCustom();
      }

      return p;
   }

   public static void shuffle() {
      Config c = Core.cfg();
      SkyPreset[] all = values();
      SkyPreset[] list = order();

      int n;
      do {
         n = list[ThreadLocalRandom.current().nextInt(list.length)].ordinal();
      } while ((all[n] == CUSTOM || n == c.sky) && list.length > 2);

      c.sky = n;
      c.lastSky = n;
      Core.saveConfig();
   }

   public static void applyCustom() {
      Config c = Core.cfg();
      CUSTOM.top = c.customTop;
      CUSTOM.horizon = c.customHorizon;
      CUSTOM.aurora = c.customAurora;
      CUSTOM.aurora1 = c.customAurora1;
      CUSTOM.aurora2 = c.customAurora2;
      CUSTOM.stars = c.customStars ? 1.3F : 0.0F;
      CUSTOM.moon = c.customMoon ? 15920861 : 0;
      CUSTOM.shootingStars = c.customShooting;
      SkyPreset.Weather[] w = SkyPreset.Weather.values();
      CUSTOM.weather = w[Math.floorMod(c.customWeather, w.length)];
      CUSTOM.lyricColor = Gfx.lerpColor(c.customAurora1, 16777215, 0.35F);
   }

   public static enum Weather {
      NONE,
      SNOW,
      BLIZZARD,
      RAIN,
      THUNDER,
      PETALS,
      EMBERS,
      FIREFLIES;
   }
}
