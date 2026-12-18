package Dev.lyricszymu.gui;

import Dev.lyricszymu.Keys;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.SpotifyWeb;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.media.YouTubeOAuth;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.perf.FpsBoost;
import Dev.lyricszymu.perf.Profiles;
import Dev.lyricszymu.render.Chroma;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Fonts;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.KineticLyrics;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.render.WorldLyrics;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_4063;
import net.minecraft.class_4066;

final class Pages {
   private static String youtubePlaylistInput = "";
   private static final int[] DARK = argb(new int[]{131848, 460058, 656920, 1378328, 201240, 1053982, 1839672, 2758216, 4068404, 668480, 1784412, 4852242});
   private static final int[] BRIGHT = argb(
      new int[]{10719743, 13127912, 15757496, 15756906, 16296026, 16310384, 5957792, 3856584, 8046840, 5929200, 15263984, 16777215}
   );
   private static final int[] PLAIN_PALETTE = new int[]{-2084816, -1013212, -863174, -12793766, -12793640, -12948240, -7451928, -1021264, -855310, -16119286};
   private static final int[] AURORA_PALETTE = new int[]{
      -5726977, -3649304, -1019720, -1021334, -481190, -466832, -10819424, -12920632, -8730376, -10848016, -1513232, -1
   };
   private static String pasteStatus;
   private static final int[] TARGETS = new int[]{0, 60, 90, 120, 144, 240};
   private static int cachedPerfFps = -1;
   private static String cachedPerfFpsStr = "0";
   private static long cachedPerfCostDeci = -1L;
   private static String cachedPerfCostStr = "";
   private static int cachedPerfLevel = -2;
   private static boolean cachedPerfAuto = false;
   private static String cachedPerfLevelStr = "";

   private Pages() {
   }

   private static LZConfig c() {
      return ConfigManager.get();
   }

   private static String pct(double var0) {
      return Math.round(var0 * 100.0) + "%";
   }

   private static String ms(double var0) {
      long var2 = Math.round(var0);
      return var2 == 0L ? "0 ms" : (var2 > 0L ? "+" : "") + String.format(Locale.ROOT, "%.2f s", var2 / 1000.0);
   }

   private static String mult(double var0) {
      return String.format(Locale.ROOT, "%.2fx", var0);
   }

   static List<Ui.Widget> build(LyricsZymuScreen.Tab var0, LyricsZymuScreen var1, boolean var2) {
      ArrayList var3 = new ArrayList();
      switch (var0) {
         case PRESETS:
            presets(var3, var1);
            break;
         case NOW:
            now(var3, var2, var1);
            break;
         case LYRICS:
            lyrics(var3, var1);
            break;
         case STYLE:
            style(var3, var1);
            break;
         case DISPLAY:
            display(var3);
            break;
         case KEYS:
            keys(var3);
            break;
         case EXTRA:
            extra(var3, var1);
            break;
         case SAVED:
            saved(var3, var1);
            break;
         case PERF:
            perf(var3, var1);
      }

      var3.add(new Ui.Spacer(8.0F));
      return var3;
   }

   private static void now(List<Ui.Widget> var0, boolean var1, LyricsZymuScreen var2) {
      if (!var1) {
         var0.add(
            new Ui.Custom(
               var0x -> NowPlaying.height(var0x),
               (var0x, var1x, var2x, var3x, var4, var5, var7, var9) -> NowPlaying.renderHero(var0x, var1x, var2x, var3x, var4, var5, var7, var9),
               (var0x, var2x, var4, var5, var6, var7) -> {
                  if (!Ui.inside(var0x, var2x, var4, var5, var6, var7)) {
                     return false;
                  }

                  NowPlaying.click(var0x, var2x);
                  return true;
               }
            )
         );
      }

      var0.add(
         new Ui.Card()
            .add(
               new Ui.Button(
                  "lyricszymu.opt.open_player",
                  "lyricszymu.opt.open_player.desc",
                  () -> Ui.tr("lyricszymu.button.open"),
                  "music",
                  true,
                  () -> class_310.method_1551().method_1507(new PlayerScreen())
               )
            )
      );
      var0.add(new Ui.Section("lyricszymu.section.quick"));
      Ui.Card var3 = new Ui.Card()
         .add(new Ui.Toggle("lyricszymu.opt.enabled", "lyricszymu.opt.enabled.desc", () -> c().enabled, var0x -> c().enabled = var0x))
         .add(new Ui.Toggle("lyricszymu.opt.lyrics_on", "lyricszymu.opt.lyrics_on.desc", () -> c().lyricsOn, var0x -> {
            c().lyricsOn = var0x;
            WorldLyrics.clear();
            KineticLyrics.clear();
         }))
         .add(
            new Ui.Choice(
               "lyricszymu.opt.lyrics_style",
               null,
               new String[]{"lyricszymu.style.sky", "lyricszymu.style.floating", "lyricszymu.style.world_3d", "lyricszymu.style.kinetic"},
               () -> styleToChoice(c().lyricsStyle),
               var1x -> {
                  c().lyricsStyle = choiceToStyle(var1x);
                  WorldLyrics.clear();
                  KineticLyrics.clear();
                  var2.rebuildSoon();
               }
            )
         )
         .add(new Ui.Toggle("lyricszymu.opt.sky_follow", "lyricszymu.opt.sky_follow.desc", () -> c().skyFollow, var0x -> c().skyFollow = var0x));
      if (c().lyricsStyle == LZConfig.LyricsStyle.WORLD_3D) {
         addWorld3dOptions(var3, var2);
      } else if (c().lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
         addKineticOptions(var3, var2);
      }

      var0.add(
         var3.add(new Ui.Slider("lyricszymu.opt.scale", 0.4, 2.5, 0.05, () -> c().lyricsScale, var0x -> c().lyricsScale = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricszymu.opt.top_bar", "lyricszymu.opt.top_bar.desc", () -> c().showTopBar, var0x -> c().showTopBar = var0x))
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.top_bar_shape",
                  "lyricszymu.opt.top_bar_shape.desc",
                  new String[]{"lyricszymu.topbar.shape.island", "lyricszymu.topbar.shape.notch"},
                  () -> c().topBarShape.ordinal(),
                  var0x -> c().topBarShape = LZConfig.TopBarShape.values()[var0x]
               )
            )
            .add(new Ui.Toggle("lyricszymu.opt.chroma", "lyricszymu.opt.chroma.desc", () -> c().chroma, var0x -> c().chroma = var0x))
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.chroma_color",
                  null,
                  Arrays.stream(Chroma.COLORS).map(var0x -> "lyricszymu.chroma." + var0x).toArray(String[]::new),
                  () -> c().chromaColor,
                  var0x -> c().chromaColor = var0x
               )
            )
            .add(
               new Ui.Slider(
                  "lyricszymu.opt.music_volume",
                  0.0,
                  1.0,
                  0.01,
                  () -> Math.max(0.0F, AppVolume.get()),
                  var0x -> AppVolume.set((float)var0x),
                  var0x -> AppVolume.get() < 0.0F ? "\u2014" : Math.round(var0x * 100.0) + "%"
               )
            )
      );
      source(var0, var2);
   }

   private static void lyrics(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      var0.add(new Ui.Section("lyricszymu.section.general"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricszymu.opt.lyrics_on", "lyricszymu.opt.lyrics_on.desc", () -> c().lyricsOn, var0x -> {
               c().lyricsOn = var0x;
               WorldLyrics.clear();
               KineticLyrics.clear();
            }))
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.lyrics_style",
                  "lyricszymu.opt.lyrics_style.desc",
                  new String[]{"lyricszymu.style.sky", "lyricszymu.style.floating", "lyricszymu.style.world_3d", "lyricszymu.style.kinetic"},
                  () -> styleToChoice(c().lyricsStyle),
                  var1x -> {
                     c().lyricsStyle = choiceToStyle(var1x);
                     WorldLyrics.clear();
                     KineticLyrics.clear();
                     var1.rebuildSoon();
                  }
               )
            )
      );
      var0.add(new Ui.Section("lyricszymu.section.size"));
      Ui.Card var2 = new Ui.Card()
         .add(new Ui.Slider("lyricszymu.opt.scale", 0.4, 2.5, 0.05, () -> c().lyricsScale, var0x -> c().lyricsScale = (float)var0x, Pages::mult));
      if (c().lyricsStyle == LZConfig.LyricsStyle.FLOATING) {
         var2.add(new Ui.Slider("lyricszymu.opt.distance", 0.4, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricszymu.opt.follow_view", "lyricszymu.opt.follow_view.desc", () -> c().followView, var0x -> c().followView = var0x))
            .add(
               new Ui.Slider(
                  "lyricszymu.opt.float_height",
                  -1.0,
                  4.0,
                  0.25,
                  () -> c().floatHeight,
                  var0x -> c().floatHeight = (float)var0x,
                  var0x -> (var0x > 0.0 ? "+" : "") + String.format(Locale.ROOT, "%.2f", var0x).replaceAll("0+$", "").replaceAll("\\.$", "")
               )
            );
      }

      if (c().lyricsStyle == LZConfig.LyricsStyle.SKY) {
         var2.add(
               new Ui.Slider(
                  "lyricszymu.opt.distance",
                  30.0,
                  300.0,
                  10.0,
                  () -> c().skyDistance,
                  var0x -> c().skyDistance = (float)var0x,
                  var0x -> Math.round(var0x) + "m"
               )
            )
            .add(new Ui.Toggle("lyricszymu.opt.sky_words", "lyricszymu.opt.sky_words.desc", () -> c().skyWords, var0x -> c().skyWords = var0x));
      }

      if (c().lyricsStyle == LZConfig.LyricsStyle.WORLD_3D) {
         addWorld3dOptions(var2, var1);
      } else if (c().lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
         addKineticOptions(var2, var1);
      }

      var0.add(
         var2.add(new Ui.Slider("lyricszymu.opt.opacity", 0.2, 1.0, 0.05, () -> c().textOpacity, var0x -> c().textOpacity = (float)var0x, Pages::pct))
            .add(
               new Ui.Slider(
                  "lyricszymu.opt.max_lines",
                  1.0,
                  3.0,
                  1.0,
                  () -> c().maxLines,
                  var0x -> c().maxLines = (int)Math.round(var0x),
                  var0x -> String.valueOf((int)Math.round(var0x))
               )
            )
      );
      var0.add(new Ui.Section("lyricszymu.section.animation"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.enter",
                  null,
                  new String[]{"lyricszymu.enter.word", "lyricszymu.enter.fade", "lyricszymu.enter.rise", "lyricszymu.enter.neon"},
                  () -> c().enterAnim.ordinal(),
                  var0x -> c().enterAnim = LZConfig.EnterAnim.values()[var0x]
               )
            )
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.exit",
                  null,
                  new String[]{"lyricszymu.exit.float_up", "lyricszymu.exit.drift", "lyricszymu.exit.fade"},
                  () -> c().exitAnim.ordinal(),
                  var0x -> c().exitAnim = LZConfig.ExitAnim.values()[var0x]
               )
            )
            .add(new Ui.Slider("lyricszymu.opt.anim_speed", 0.5, 2.0, 0.05, () -> c().animSpeed, var0x -> c().animSpeed = (float)var0x, Pages::mult))
      );
      var0.add(new Ui.Section("lyricszymu.section.sync_offset"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Custom(
                  var0x -> 34.0F,
                  (var0x, var1x, var2x, var3, var4, var5, var7, var9) -> {
                     int var10 = c().lyricOffsetMs;
                     Gfx.text(var0x, Ui.tr("lyricszymu.sync_offset.adjust"), Ui.FB, var1x + 4.0F, var2x + 3.0F, 7.0F, Col.alpha(-856070, var9));
                     float var11 = Math.min(48.0F, (var3 - 28.0F) / 6.0F);
                     float var12 = 4.0F;
                     float var13 = var1x + 4.0F;
                     float var14 = var2x + 14.0F;
                     String[] var15 = new String[]{"-100ms", "-25ms", (var10 > 0 ? "+" : "") + var10 + "ms", "+25ms", "+100ms", Ui.tr("lyricszymu.button.reset")};

                     for (int var16 = 0; var16 < var15.length; var16++) {
                        float var17 = var13 + var16 * (var11 + var12);
                        boolean var18 = var16 != 2 && Ui.inside(var5, var7, var17, var14, var11, 16.0F);
                        int var20 = var16 == 2
                           ? Col.alpha(ThemeRenderer.getSurfaceAltBg(), var9)
                           : (var18 ? Col.alpha(Themes.accent(), var9) : Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
                        Gfx.round(var0x, var17, var14, var11, 16.0F, ThemeRenderer.radius(5.0F, 2.0F), var20);
                        if (ThemeRenderer.isTerminal()) {
                           Gfx.roundOutline(var0x, var17, var14, var11, 16.0F, 2.0F, 0.5F, Col.alpha(var18 ? Themes.accent() : ThemeRenderer.getBorder(), var9));
                        }

                        Gfx.textCentered(
                           var0x, var15[var16], Ui.FB, var17 + var11 / 2.0F, var14 + 4.5F, 5.8F, Col.alpha(var16 == 2 ? Themes.accent() : -1, var9)
                        );
                     }
                  },
                  (var0x, var2x, var4, var5, var6, var7) -> {
                     float var8 = Math.min(48.0F, (var6 - 28.0F) / 6.0F);
                     float var9 = 4.0F;
                     float var10 = var4 + 4.0F;
                     float var11 = var5 + 14.0F;
                     int[] var12 = new int[]{-100, -25, 0, 25, 100, 999999};

                     for (int var13 = 0; var13 < var12.length; var13++) {
                        float var14;
                        if (var13 != 2 && Ui.inside(var0x, var2x, var14 = var10 + var13 * (var8 + var9), var11, var8, 16.0F)) {
                           LZConfig var15 = c();
                           var15.lyricOffsetMs = var12[var13] == 999999 ? 0 : Math.max(-10000, Math.min(10000, var15.lyricOffsetMs + var12[var13]));
                           ConfigManager.save();
                           UiSounds.play(UiSounds.CLICK, 1.1F);
                           return true;
                        }
                     }

                     return false;
                  }
               )
            )
      );
      var0.add(new Ui.Section("lyricszymu.section.advanced"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Toggle("lyricszymu.opt.underground", "lyricszymu.opt.underground.desc", () -> c().showUnderground, var0x -> c().showUnderground = var0x)
            )
            .add(new Ui.Toggle("lyricszymu.opt.music_notes", "lyricszymu.opt.music_notes.desc", () -> c().musicNotes, var0x -> c().musicNotes = var0x))
      );
   }

   private static void style(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      var0.add(new Ui.Section("lyricszymu.section.font"));
      List<Fonts.LyricFont> var2 = Fonts.lyricsAll();
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Chips(
                     "lyricszymu.section.font",
                     null,
                     var2.stream().map(Fonts.LyricFont::name).toArray(String[]::new),
                     () -> Math.max(0, indexOf(var2, c().font)),
                     var1x -> {
                        c().font = ((Fonts.LyricFont)var2.get(var1x)).id();
                        WorldLyrics.clear();
                     }
                  )
                  .fonts(var2.stream().map(Fonts.LyricFont::id).toArray(String[]::new))
                  .reset(() -> {
                     c().font = (new LZConfig()).font;
                     WorldLyrics.clear();
                  })
            )
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.text_shadow",
                  null,
                  new String[]{"lyricszymu.shadow.off", "lyricszymu.shadow.soft", "lyricszymu.shadow.strong"},
                  () -> c().textShadow,
                  var0x -> c().textShadow = var0x
               )
            )
            .add(new Ui.Toggle("lyricszymu.opt.all_caps", null, () -> c().allCaps, var0x -> {
               c().allCaps = var0x;
               WorldLyrics.clear();
            }))
      );
      var0.add(new Ui.Section("lyricszymu.section.look"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Colors("lyricszymu.opt.colour", "lyricszymu.opt.colour.desc", () -> c().singleColor, var0x -> c().singleColor = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.beat_glow", "lyricszymu.opt.beat_glow.desc", () -> c().beatGlow, var0x -> c().beatGlow = var0x))
      );
      themeGrid(var0);
   }

   private static void themeGrid(List<Ui.Widget> var0) {
      var0.add(new Ui.Section("lyricszymu.section.text_color"));
      List<Themes.Theme> var1 = Themes.ALL;
      IntSupplier var2 = () -> {
         for (int var1x = 0; var1x < var1.size(); var1x++) {
            if (((Themes.Theme)var1.get(var1x)).id().equals(c().theme)) {
               return var1x;
            }
         }

         return 0;
      };
      IntConsumer var3 = var1x -> {
         c().theme = ((Themes.Theme)var1.get(Math.floorMod(var1x, var1.size()))).id();
         c().customTheme = false;
         c().singleColor = 0;
      };
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Chips(
                     "lyricszymu.section.text_color",
                     null,
                     var1.stream().map(Themes.Theme::key).toArray(String[]::new),
                     () -> !c().customTheme && c().singleColor == 0 ? var2.getAsInt() : -1,
                     var3
                  )
                  .dots(var1.stream().mapToInt(Themes.Theme::a).toArray())
                  .reset(() -> {
                     LZConfig var0x = new LZConfig();
                     c().theme = var0x.theme;
                     c().customTheme = false;
                     c().singleColor = 0;
                  })
            )
      );
      Ui.Card var4 = new Ui.Card();
      var4.add(new Ui.Toggle("lyricszymu.opt.custom_theme", "lyricszymu.opt.custom_theme.desc", () -> c().customTheme, var0x -> {
         c().customTheme = var0x;
         if (var0x) {
            Themes.Theme var1x = Themes.byId(c().theme);
            c().customMain = var1x.main();
            c().customA = var1x.a();
            c().customB = var1x.b();
         }
      }));
      var4.add(hueSlider("lyricszymu.opt.custom_main", () -> c().customMain, var0x -> c().customMain = var0x, 0.12F, 1.0F));
      var4.add(hueSlider("lyricszymu.opt.custom_a", () -> c().customA, var0x -> c().customA = var0x, 0.7F, 1.0F));
      var4.add(hueSlider("lyricszymu.opt.custom_b", () -> c().customB, var0x -> c().customB = var0x, 0.6F, 1.0F));
      var0.add(var4);
   }

   private static Ui.Widget hueSlider(String var0, final IntSupplier var1, IntConsumer var2, float var3, float var4) {
      return new Ui.Slider(var0, 0.0, 358.0, 2.0, () -> Math.min(358, Math.round(Col.toHsv(var1.getAsInt())[0] * 360.0F)), var3x -> {
         var2.accept(Col.hsv((float)(var3x / 360.0), var3, var4));
         c().customTheme = true;
      }, var0x -> Math.round(var0x) + "\u00b0") {
         @Override
         public void render(class_332 var1x, float var2x, float var3x, double var4x, double var6, float var8) {
            super.render(var1x, var2x, var3x, var4x, var6, var8);
            Gfx.circle(
               var1x, var2x + this.x + Gfx.textWidth(Ui.tr(this.label), Ui.FB, 8.4F) + 10.0F, var3x + this.y + 9.5F, 3.6F, Col.alpha(var1.getAsInt(), var8)
            );
         }
      };
   }

   private static Ui.Widget fontGrid() {
      List var0 = Fonts.lyricsAll();
      float[] var1 = new float[var0.size()];
      float var2 = 34.0F;
      return new Ui.Custom(
         var2x -> (float)Math.ceil(var0.size() / 2.0) * (var2 + 6.0F) + 4.0F,
         (var3, var4, var5, var6, var7, var8, var10, var12) -> {
            float var13 = (var6 - 6.0F) / 2.0F;
            Themes.Theme var14 = Themes.current();

            for (int var15 = 0; var15 < var0.size(); var15++) {
               Fonts.LyricFont var16 = (Fonts.LyricFont)var0.get(var15);
               float var17 = var4 + var15 % 2 * (var13 + 6.0F);
               float var18 = var5 + var15 / 2 * (var2 + 6.0F);
               boolean var19 = c().font.equals(var16.id());
               boolean var20 = Ui.inside(var8, var10, var17, var18, var13, var2);
               if (var20 && var1[var15] < 0.05F) {
                  UiSounds.play(UiSounds.HOVER, 1.2F);
               }

               var1[var15] = Anim.approach(var1[var15], var20 ? 1.0F : 0.0F, 14.0F);
               float var21 = -var1[var15] * 1.2F;
               if (var19) {
                  Gfx.glow(var3, var17, var18 + var21, var13, var2, 8.0F, 4.0F, Col.alpha(Themes.accent(), var12 * 0.35F));
               }

               float var22 = ThemeRenderer.radius(8.0F, 2.5F);
               Gfx.round(
                  var3,
                  var17,
                  var18 + var21,
                  var13,
                  var2,
                  var22,
                  Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), var1[var15]), var12)
               );
               Gfx.roundOutline(
                  var3,
                  var17,
                  var18 + var21,
                  var13,
                  var2,
                  var22,
                  var19 ? 1.2F : 0.55F,
                  Col.alpha(var19 ? Themes.accent() : (ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 352321535), var12)
               );
               float var23 = 14.5F;
               String var24 = Gfx.ellipsize(var16.name(), var16.id(), var23, var13 - 24.0F);
               if (var19) {
                  Gfx.neon(
                     var3,
                     var24,
                     var16.id(),
                     var17 + var13 / 2.0F - 4.0F,
                     var18 + var21 + (var2 - var23) / 2.0F - 1.0F,
                     var23,
                     var14.main(),
                     var14.a(),
                     var14.b(),
                     var12,
                     true,
                     0.4F
                  );
                  Gfx.circle(var3, var17 + var13 - 10.0F, var18 + var21 + 10.0F, 5.0F, Col.alpha(Themes.accent(), var12));
                  Icons.draw(var3, "check", var17 + var13 - 10.0F, var18 + var21 + 10.0F, 6.5F, Col.alpha(-1, var12));
               } else {
                  Gfx.textCentered(
                     var3,
                     var24,
                     var16.id(),
                     var17 + var13 / 2.0F - 4.0F,
                     var18 + var21 + (var2 - var23) / 2.0F - 1.0F,
                     var23,
                     Col.alpha(Col.lerp(-6515020, -856070, var1[var15]), var12)
                  );
               }
            }
         },
         (var2x, var4, var6, var7, var8, var9) -> {
            float var10 = (var8 - 6.0F) / 2.0F;

            for (int var11 = 0; var11 < var0.size(); var11++) {
               float var12 = var6 + var11 % 2 * (var10 + 6.0F);
               float var13 = var7 + var11 / 2 * (var2 + 6.0F);
               if (Ui.inside(var2x, var4, var12, var13, var10, var2)) {
                  c().font = ((Fonts.LyricFont)var0.get(var11)).id();
                  ConfigManager.save();
                  WorldLyrics.clear();
                  UiSounds.play(UiSounds.TOGGLE_ON, 0.9F + var11 * 0.02F);
                  return true;
               }
            }

            return false;
         }
      );
   }

   private static Config sc() {
      return Core.cfg();
   }

   private static int[] argb(int[] var0) {
      int[] var1 = new int[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = 0xFF000000 | var0[var2];
      }

      return var1;
   }

   private static void display(List<Ui.Widget> var0) {
      Config var1 = sc();
      var0.add(new Ui.Section("lyricszymu.ui.display.menu"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricszymu.ui.menu.mode",
                  "lyricszymu.ui.menu.world.sub",
                  new String[]{"lyricszymu.ui.menu.normal", "lyricszymu.ui.menu.world"},
                  () -> var1.menuMode,
                  var1x -> var1.menuMode = var1x
               )
            )

      );
      var0.add(new Ui.Section("lyricszymu.section.top_bar"));
      String[] var2 = Fonts.UI.stream().map(var0x -> "lyricszymu.uifont." + var0x.id()).toArray(String[]::new);
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricszymu.opt.top_bar", "lyricszymu.opt.top_bar.desc", () -> c().showTopBar, var0x -> c().showTopBar = var0x))
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.top_bar_shape",
                  "lyricszymu.opt.top_bar_shape.desc",
                  new String[]{"lyricszymu.topbar.shape.island", "lyricszymu.topbar.shape.notch"},
                  () -> c().topBarShape.ordinal(),
                  var0x -> c().topBarShape = LZConfig.TopBarShape.values()[var0x]
               )
            )
            .add(new Ui.Toggle("lyricszymu.opt.custom_hotbar", "lyricszymu.opt.custom_hotbar.desc", () -> c().customHotbar, var0x -> c().customHotbar = var0x))
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.top_bar_style",
                  "lyricszymu.opt.top_bar_style.desc",
                  new String[]{"lyricszymu.topbar.karaoke", "lyricszymu.topbar.simple"},
                  () -> c().topBarStyle.ordinal(),
                  var0x -> c().topBarStyle = LZConfig.TopBarStyle.values()[var0x]
               )
            )
            .add(new Ui.Slider("lyricszymu.opt.top_bar_scale", 0.6, 1.8, 0.05, () -> c().topBarScale, var0x -> c().topBarScale = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricszymu.opt.clock", null, () -> c().clock, var0x -> c().clock = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.ping", null, () -> c().ping, var0x -> c().ping = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.fps", null, () -> c().fps, var0x -> c().fps = var0x))
      );
      var0.add(new Ui.Section("lyricszymu.section.behaviour"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Toggle(
                  "lyricszymu.opt.only_playing", "lyricszymu.opt.only_playing.desc", () -> c().showOnlyWhenPlaying, var0x -> c().showOnlyWhenPlaying = var0x
               )
            )
            .add(
               new Ui.Toggle("lyricszymu.opt.hide_paused", "lyricszymu.opt.hide_paused.desc", () -> c().hideWhenStopped, var0x -> c().hideWhenStopped = var0x)
            )
            .add(new Ui.Toggle("lyricszymu.opt.dim_idle", "lyricszymu.opt.dim_idle.desc", () -> c().dimWhenIdle, var0x -> c().dimWhenIdle = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.song_chime", "lyricszymu.opt.song_chime.desc", () -> c().songChime, var0x -> c().songChime = var0x))
      );
   }

   private static int indexOf(List<Fonts.LyricFont> var0, String var1) {
      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (((Fonts.LyricFont)var0.get(var2)).id().equals(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private static void source(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      MediaManager var2 = MediaManager.get();
      var0.add(new Ui.Section("lyricszymu.section.status"));
      var0.add(new Ui.Card().add(new Ui.Status(() -> Ui.tr(var2.statusKey()), () -> {
         Track var1x = var2.track();
         return var1x == null ? Ui.tr("lyricszymu.status.hint") : var1x.title + "  \u00b7  " + var1x.artist;
      }, () -> {
         Track var1x = var2.track();
         return var1x == null ? -9541498 : (var1x.playing ? -11870592 : -11414);
      })));
      var0.add(new Ui.Section("lyricszymu.section.connection"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.source",
                  "lyricszymu.opt.source.desc",
                  new String[]{"lyricszymu.source.spotify", "lyricszymu.source.youtube", "lyricszymu.source.ytmusic"},
                  () -> {
                     return switch (c().source) {
                        case YOUTUBE -> 1;
                        case YTMUSIC -> 2;
                        default -> 0;
                     };
                  },
                  var1x -> {
                     c().source = new LZConfig.Source[]{LZConfig.Source.SPOTIFY, LZConfig.Source.YOUTUBE, LZConfig.Source.YTMUSIC}[var1x];
                     var2.reconnect();
                  }
               )
            )
            .add(new Ui.Button("lyricszymu.opt.reconnect", null, () -> Ui.tr("lyricszymu.button.reconnect"), "refresh", false, var2::reconnect))
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.automatic")));
      SpotifyUi.addDirectSpotifySection(var0, var1, var1::rebuildSoon);
      var0.add(new Ui.Section("lyricszymu.section.spotify_exact"));
      Ui.Card var3 = new Ui.Card()
         .add(
            new Ui.Status(
               () -> Ui.tr("lyricszymu.spotify.state." + SpotifyWeb.state()),
               () -> {
                  String var0x = SpotifyWeb.error();
                  return "error".equals(SpotifyWeb.state()) && !var0x.isEmpty()
                     ? Ui.tr("lyricszymu.spotify.err." + var0x)
                     : Ui.tr("lyricszymu.spotify.redirect", "http://127.0.0.1:8789/callback");
               },
               () -> {
                  return switch (SpotifyWeb.state()) {
                     case "on" -> -11870592;
                     case "waiting" -> -11414;
                     case "error" -> -495247;
                     default -> -9541498;
                  };
               }
            )
         )
         .add(
            new Ui.Button(
               "lyricszymu.opt.spotify_dashboard",
               "lyricszymu.opt.spotify_dashboard.desc",
               () -> Ui.tr("lyricszymu.button.open"),
               "music",
               false,
               () -> class_156.method_668().method_670("https://developer.spotify.com/dashboard")
            )
         )
         .add(
            new Ui.Button(
               "lyricszymu.opt.spotify_copy_redirect",
               "lyricszymu.opt.spotify_copy_redirect.desc",
               () -> Ui.tr("lyricszymu.button.copy"),
               "copy",
               false,
               () -> {
                  class_310.method_1551().field_1774.method_1455("http://127.0.0.1:8789/callback");
                  note("lyricszymu.opt.spotify_copied");
               }
            )
         )
         .add(
            new Ui.TextField(
               "lyricszymu.opt.spotify_client",
               "lyricszymu.opt.spotify_client.desc",
               "lyricszymu.opt.spotify_client.hint",
               SpotifyWeb::clientId,
               SpotifyWeb::setClientId
            )
         )
         .add(
            new Ui.Button(
               "lyricszymu.opt.spotify_login",
               null,
               () -> Ui.tr(SpotifyWeb.connected() ? "lyricszymu.button.disconnect" : "lyricszymu.button.connect"),
               "refresh",
               !SpotifyWeb.connected(),
               () -> {
                  if (SpotifyWeb.connected()) {
                     SpotifyWeb.disconnect();
                  } else {
                     SpotifyWeb.login();
                  }

                  var1.rebuildSoon();
               }
            )
         );
      SpotifyUi.addLoginHelpers(var3, var1::rebuildSoon);
      var0.add(var3);
      var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.spotify_exact")));
      var0.add(new Ui.Section("lyricszymu.section.youtube_account"));
      Ui.Card youtubeCard = new Ui.Card()
         .add(new Ui.Status(
            () -> "YouTube / Google: " + YouTubeOAuth.status(),
            () -> {
               String message = YouTubeOAuth.error();
               if (message != null && !message.isBlank()) return message;
               return YouTubeOAuth.playlists().isEmpty()
                  ? "Login untuk memuat playlist akun."
                  : YouTubeOAuth.playlists().size() + " playlist tersedia";
            },
            () -> switch (YouTubeOAuth.status()) {
               case "connected" -> -11870592;
               case "waiting" -> -11414;
               case "error" -> -495247;
               default -> -9541498;
            }
         ))
         .add(new Ui.Button(
            "lyricszymu.opt.youtube_login", null,
            () -> Ui.tr(YouTubeOAuth.connected() ? "lyricszymu.button.disconnect" : "lyricszymu.button.connect"),
            "refresh", true,
            () -> {
               if (YouTubeOAuth.connected()) YouTubeOAuth.logout();
               else YouTubeOAuth.login();
               var1.rebuildSoon();
            }
         ))
         .add(new Ui.Button(
            "lyricszymu.opt.youtube_refresh", null,
            () -> Ui.tr("lyricszymu.button.retry"), "refresh", false,
            () -> YouTubeOAuth.refreshPlaylists()
         ))
         .add(new Ui.TextField(
            "lyricszymu.opt.youtube_playlist_url", "lyricszymu.opt.youtube_playlist_url.desc",
            "https://www.youtube.com/playlist?list=...", () -> youtubePlaylistInput,
            value -> youtubePlaylistInput = value
         ))
         .add(new Ui.Button(
            "lyricszymu.opt.youtube_load_playlist", null,
            () -> Ui.tr("lyricszymu.button.open"), "play", false,
            () -> YouTubeOAuth.loadPublicPlaylist(youtubePlaylistInput)
         ));
      var0.add(youtubeCard);
      var0.add(new Ui.Info(() -> {
         List<YouTubeOAuth.Playlist> playlists = YouTubeOAuth.playlists();
         if (playlists.isEmpty()) return "Playlist YouTube akan muncul di sini setelah akun terhubung atau URL playlist publik dimuat.";
         StringBuilder summary = new StringBuilder("Playlist: ");
         for (int i = 0; i < Math.min(4, playlists.size()); i++) {
            if (i > 0) summary.append(" • ");
            summary.append(playlists.get(i).title()).append(" (").append(playlists.get(i).trackCount()).append(")");
         }
         return summary.toString();
      }));

      var0.add(new Ui.Section("lyricszymu.section.playback"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Slider(
                  "lyricszymu.opt.sync_offset", -2000.0, 2000.0, 50.0, () -> c().syncOffsetMs, var0x -> c().syncOffsetMs = (int)Math.round(var0x), Pages::ms
               )
            )
            .add(
               new Ui.Button("lyricszymu.opt.refetch", "lyricszymu.opt.refetch.desc", () -> Ui.tr("lyricszymu.button.retry"), "refresh", false, var2::refetch)
            )
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.sync_offset")));
   }

   private static void extra(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      var0.add(new Ui.Section("lyricszymu.section.extra_hud"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricszymu.opt.hud_keys", "lyricszymu.opt.hud_keys.desc", () -> c().hudKeys, var0x -> c().hudKeys = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.hud_cps", "lyricszymu.opt.hud_cps.desc", () -> c().hudCps, var0x -> c().hudCps = var0x))
            .add(new Ui.Toggle("lyricszymu.opt.hud_player", "lyricszymu.opt.hud_player.desc", () -> c().hudPlayer, var1x -> {
               c().hudPlayer = var1x;
               var1.rebuildSoon();
            }))
      );
      if (c().hudPlayer) {
         var0.add(
            new Ui.Card()
               .add(
                  new Ui.Toggle(
                     "lyricszymu.opt.hud_player_lyrics",
                     "lyricszymu.opt.hud_player_lyrics.desc",
                     () -> c().hudPlayerLyrics,
                     var0x -> c().hudPlayerLyrics = var0x
                  )
               )
         );
      }

      var0.add(new Ui.Section("lyricszymu.section.extra_look"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.hud_color",
                  "lyricszymu.opt.hud_color.desc",
                  new String[]{"lyricszymu.hud_color.font", "lyricszymu.hud_color.cover"},
                  () -> c().hudColorMode,
                  var0x -> c().hudColorMode = var0x
               )
            )
            .add(
               new Ui.Choice(
                  "lyricszymu.opt.hud_style",
                  "lyricszymu.opt.hud_style.desc",
                  new String[]{"lyricszymu.hud_style.round", "lyricszymu.hud_style.minecraft"},
                  () -> c().hudRound ? 0 : 1,
                  var0x -> c().hudRound = var0x == 0
               )
            )
            .add(
               new Ui.Button(
                  "lyricszymu.opt.hud_move",
                  "lyricszymu.opt.hud_move.desc",
                  () -> Ui.tr("lyricszymu.button.open"),
                  "move",
                  true,
                  () -> class_310.method_1551().method_1507(new HudEditorScreen(var1))
               )
            )
            .add(new Ui.Button("lyricszymu.opt.hud_reset", null, () -> Ui.tr("lyricszymu.button.reset"), "refresh", false, () -> {
               ExtraHud.resetPositions();
               ConfigManager.save();
            }))
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.hud_chat")));
      var0.add(new Ui.Section("lyricszymu.section.hotbar"));
      Ui.Card var2 = new Ui.Card().add(new Ui.Toggle("lyricszymu.opt.custom_hotbar", "lyricszymu.opt.custom_hotbar.desc", () -> c().customHotbar, var1x -> {
         c().customHotbar = var1x;
         var1.rebuildSoon();
      }));
      if (c().customHotbar) {
         var2.add(new Ui.Colors("lyricszymu.opt.hotbar_color", "lyricszymu.opt.hotbar_color.desc", () -> c().hotbarColor, var0x -> c().hotbarColor = var0x))
            .add(
               new Ui.Colors(
                  "lyricszymu.opt.hotbar_bar_color", "lyricszymu.opt.hotbar_bar_color.desc", () -> c().hotbarBarColor, var0x -> c().hotbarBarColor = var0x
               )
            );
      }

      var0.add(var2);
   }

   private static void keys(List<Ui.Widget> var0) {
      var0.add(new Ui.Section("lyricszymu.section.keys"));
      var0.add(
         new Ui.Card()
            .add(new Ui.KeyBind("key.lyricszymu.menu", null, Keys.openMenu))
            .add(new Ui.KeyBind("key.lyricszymu.player", null, Keys.openPlayer))
            .add(new Ui.KeyBind("key.lyricszymu.onoff", "lyricszymu.opt.toggle_key.desc", Keys.toggle))
            .add(new Ui.Toggle("lyricszymu.opt.media_keys", "lyricszymu.opt.media_keys.desc", () -> c().mediaKeys, var0x -> c().mediaKeys = var0x))
            .add(new Ui.KeyBind("key.lyricszymu.play_pause", null, Keys.playPause))
            .add(new Ui.KeyBind("key.lyricszymu.next", null, Keys.next))
            .add(new Ui.KeyBind("key.lyricszymu.previous", null, Keys.previous))
            .add(new Ui.KeyBind("key.lyricszymu.earlier", null, Keys.lyricsEarlier))
            .add(new Ui.KeyBind("key.lyricszymu.later", null, Keys.lyricsLater))
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.keys")));
      var0.add(new Ui.Section("lyricszymu.section.sounds"));
      var0.add(new Ui.Card().add(new Ui.Toggle("lyricszymu.opt.ui_sounds", "lyricszymu.opt.ui_sounds.desc", () -> c().uiSounds, var0x -> c().uiSounds = var0x)));
   }

   private static void saved(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      MediaManager var2 = MediaManager.get();
      var0.add(new Ui.Section("lyricszymu.section.timing"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Slider(
                  "lyricszymu.opt.sync_offset", -2000.0, 2000.0, 50.0, () -> c().syncOffsetMs, var0x -> c().syncOffsetMs = (int)Math.round(var0x), Pages::ms
               )
            )
            .add(
               new Ui.Button(
                  "lyricszymu.opt.clear_song_offsets",
                  "lyricszymu.opt.clear_song_offsets.desc",
                  () -> Ui.tr("lyricszymu.button.clear_n", c().songOffsets.size()),
                  "trash",
                  false,
                  () -> {
                     c().songOffsets.clear();
                     ConfigManager.save();
                     var1.rebuildSoon();
                  }
               )
            )
            .add(
               new Ui.Button("lyricszymu.opt.refetch", "lyricszymu.opt.refetch.desc", () -> Ui.tr("lyricszymu.button.retry"), "refresh", false, var2::refetch)
            )
            .add(new Ui.Button("lyricszymu.opt.reconnect", null, () -> Ui.tr("lyricszymu.button.reconnect"), "refresh", false, var2::reconnect))
      );
      var0.add(new Ui.Section("lyricszymu.section.profiles"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Button(
                  "lyricszymu.opt.save_profile", "lyricszymu.opt.save_profile.desc", () -> Ui.tr("lyricszymu.button.save"), "download", true, () -> {
                     c().profiles.put(freeName("lyricszymu.profile.name"), ConfigManager.snapshot());
                     ConfigManager.save();
                     var1.rebuildSoon();
                  }
               )
            )
            .add(
               new Ui.Button(
                  "lyricszymu.opt.paste_profile", "lyricszymu.opt.paste_profile.desc", () -> Ui.tr("lyricszymu.button.paste"), "paste", false, () -> {
                     String var1x = ConfigManager.importCode(class_310.method_1551().field_1774.method_1460());
                     if (var1x == null) {
                        pasteStatus = Ui.tr("lyricszymu.profile.paste_bad");
                        UiSounds.play(UiSounds.TOGGLE_OFF, 0.8F);
                     } else {
                        String var2x = freeName("lyricszymu.profile.pasted");
                        c().profiles.put(var2x, var1x);
                        ConfigManager.save();
                        pasteStatus = Ui.tr("lyricszymu.profile.paste_ok", var2x);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     }

                     var1.rebuildSoon();
                  }
               )
            )
      );
      if (pasteStatus != null) {
         String var3 = pasteStatus;
         var0.add(new Ui.Info(() -> var3));
      }

      if (c().profiles.isEmpty()) {
         var0.add(new Ui.Info(() -> Ui.tr("lyricszymu.info.no_profiles")));
      } else {
         for (Entry var4 : new ArrayList<>(c().profiles.entrySet())) {
            String[] var5 = new String[]{(String)var4.getKey()};
            String[] var6 = new String[]{(String)var4.getKey()};
            Ui.Card var7 = new Ui.Card();
            var7.add(new Ui.TextField("lyricszymu.opt.profile_name", null, "lyricszymu.profile.name_hint", () -> var6[0], var2x -> {
               String oldName = var5[0];
               String newName = var2x.trim();
               if (!newName.isEmpty() && !newName.equals(oldName) && !c().profiles.containsKey(newName)) {
                  renameProfile(oldName, newName);
                  var5[0] = newName;
                  var6[0] = newName;
               }
            }));
            var7.add(new Ui.Button("lyricszymu.opt.load_profile", null, () -> Ui.tr("lyricszymu.button.load"), "check", true, () -> {
               ConfigManager.applySnapshot(c().profiles.get(var5[0]));
               WorldLyrics.clear();
               var1.rebuildSoon();
            }));
            var7.add(
               new Ui.Button("lyricszymu.opt.copy_profile", "lyricszymu.opt.copy_profile.desc", () -> Ui.tr("lyricszymu.button.copy"), "copy", false, () -> {
                  String var2x = c().profiles.get(var5[0]);
                  if (var2x != null) {
                     class_310.method_1551().field_1774.method_1455(ConfigManager.exportCode(var2x));
                     pasteStatus = Ui.tr("lyricszymu.profile.copied", var5[0]);
                     var1.rebuildSoon();
                  }
               })
            );
            var7.add(new Ui.Button("lyricszymu.opt.delete_profile", null, () -> Ui.tr("lyricszymu.button.delete"), "trash", false, () -> {
               c().profiles.remove(var5[0]);
               ConfigManager.save();
               var1.rebuildSoon();
            }));
            var0.add(var7);
            var0.add(new Ui.Spacer(4.0F));
         }
      }

      var0.add(new Ui.Section("lyricszymu.section.reset"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Button("lyricszymu.opt.reset_all", "lyricszymu.opt.reset_all.desc", () -> Ui.tr("lyricszymu.button.reset"), "refresh", false, () -> {
               if (c().fpsBoost) {
                  FpsBoost.apply(false);
               }

               ConfigManager.reset();
               Core.resetConfig();
               AutoPerf.reset();
               WorldLyrics.clear();
               Fonts.clearCaches();
               Dev.lyricszymu.app.hud.Gfx.clearWidths();
               Ui.syncFont();
               note("lyricszymu.opt.reset_all.done");
               var1.rebuildSoon();
            }))
      );
   }

   private static String freeName(String var0) {
      int var1 = c().profiles.size() + 1;
      String var2 = Ui.tr(var0, var1);

      while (c().profiles.containsKey(var2)) {
         var2 = Ui.tr(var0, ++var1);
      }

      return var2;
   }

   private static void renameProfile(String var0, String var1) {
      LinkedHashMap var2 = new LinkedHashMap();

      for (Entry var4 : c().profiles.entrySet()) {
         var2.put(((String)var4.getKey()).equals(var0) ? var1 : (String)var4.getKey(), (String)var4.getValue());
      }

      c().profiles.clear();
      c().profiles.putAll(var2);
      ConfigManager.save();
   }

   private static void perf(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      var0.add(new Ui.Section("lyricszymu.section.perf_now"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Custom(
                  var0x -> 50.0F,
                  (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> {
                     int var14 = AutoPerf.fps();
                     if (var14 != cachedPerfFps) {
                        cachedPerfFps = var14;
                        cachedPerfFpsStr = Integer.toString(var14);
                     }

                     Gfx.text(var0x, cachedPerfFpsStr, Ui.FB, var1x + 4.0F, var2x + 9.0F, 22.0F, Col.alpha(-856070, var9));
                     Gfx.text(
                        var0x, "FPS", Ui.F, var1x + 4.0F + Gfx.textWidth(cachedPerfFpsStr, Ui.FB, 22.0F) + 6.0F, var2x + 24.0F, 8.0F, Col.alpha(-6515020, var9)
                     );
                     int var15 = AutoPerf.level();
                     boolean var16 = c().autoPerf;
                     if (var15 != cachedPerfLevel || var16 != cachedPerfAuto || cachedPerfLevelStr.isEmpty()) {
                        cachedPerfLevel = var15;
                        cachedPerfAuto = var16;
                        if (!var16) {
                           cachedPerfLevelStr = Ui.tr("lyricszymu.perf.auto_off");
                        } else {
                           cachedPerfLevelStr = var15 == 0 ? Ui.tr("lyricszymu.perf.auto_full") : Ui.tr("lyricszymu.perf.auto_level", var15, 6);
                           String var17 = cachedPerfLevelStr;
                        }
                     }

                     double var10;
                     long var12;
                     if ((var12 = Math.round((var10 = AutoPerf.modMs()) * 10.0)) != cachedPerfCostDeci || cachedPerfCostStr.isEmpty()) {
                        cachedPerfCostDeci = var12;
                        cachedPerfCostStr = Ui.tr("lyricszymu.perf.cost", String.format(Locale.ROOT, "%.1f", var10));
                     }

                     Gfx.text(
                        var0x,
                        cachedPerfCostStr,
                        Ui.F,
                        var1x + var3x - 4.0F - Gfx.textWidth(cachedPerfCostStr, Ui.F, 7.2F),
                        var2x + 15.0F,
                        7.2F,
                        Col.alpha(-6515020, var9)
                     );
                     Gfx.text(
                        var0x,
                        cachedPerfLevelStr,
                        Ui.F,
                        var1x + var3x - 4.0F - Gfx.textWidth(cachedPerfLevelStr, Ui.F, 7.2F),
                        var2x + 27.0F,
                        7.2F,
                        Col.alpha(-6515020, var9)
                     );
                  },
                  null
               )
            )
      );
      var0.add(new Ui.Section("lyricszymu.section.perf_auto"));
      String[] var2 = new String[TARGETS.length];

      for (int var3 = 0; var3 < TARGETS.length; var3++) {
         var2[var3] = TARGETS[var3] == 0 ? "lyricszymu.perf.target_auto" : TARGETS[var3] + " FPS";
      }

      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricszymu.perf.auto", "lyricszymu.perf.auto.desc", () -> c().autoPerf, var0x -> {
               c().autoPerf = var0x;
               AutoPerf.reset();
            }))
            .add(new Ui.Choice("lyricszymu.perf.target", "lyricszymu.perf.target.desc", var2, () -> {
               for (int var0x = 0; var0x < TARGETS.length; var0x++) {
                  if (TARGETS[var0x] == c().targetFps) {
                     return var0x;
                  }
               }

               return 1;
            }, var0x -> {
               c().targetFps = TARGETS[var0x];
               AutoPerf.reset();
            }))
            .add(
               new Ui.Choice(
                  "lyricszymu.perf.quality",
                  null,
                  new String[]{"lyricszymu.perf.quality.0", "lyricszymu.perf.quality.1", "lyricszymu.perf.quality.2"},
                  () -> c().quality,
                  var0x -> {
                     c().quality = var0x;
                     sc().quality = var0x;
                  }
               )
            )
            .add(new Ui.Choice("lyricszymu.perf.profile", null, new String[]{"Chill", "PvP"}, () -> c().profile, var1x -> {
               Profiles.set(var1x);
               note(var1x == 0 ? "lyricszymu.perf.profile.chill" : "lyricszymu.perf.profile.pvp");
               var1.rebuildSoon();
            }))
            .add(new Ui.Toggle("lyricszymu.perf.boost", "lyricszymu.perf.boost.desc", () -> c().fpsBoost, FpsBoost::apply))
            .add(new Ui.Toggle("lyricszymu.perf.ultra", "lyricszymu.perf.ultra.desc", () -> c().ultraPerf, var0x -> c().ultraPerf = var0x))
      );
      class_315 var4 = class_310.method_1551().field_1690;
      var0.add(new Ui.Section("lyricszymu.section.perf_game"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Slider("lyricszymu.perf.render_distance", 2.0, 32.0, 1.0, () -> ((Integer)var4.method_42503().method_41753()).intValue(), var1x -> {
               var4.method_42503().method_41748((int)Math.round(var1x));
               var4.method_1640();
            }, var0x -> Math.round(var0x) + " " + Ui.tr("lyricszymu.perf.chunks")))
            .add(new Ui.Slider("lyricszymu.perf.max_fps", 30.0, 260.0, 10.0, () -> ((Integer)var4.method_42524().method_41753()).intValue(), var1x -> {
               var4.method_42524().method_41748((int)Math.round(var1x));
               var4.method_1640();
            }, var0x -> var0x >= 260.0 ? Ui.tr("lyricszymu.perf.unlimited") : Math.round(var0x) + " FPS"))
            .add(
               new Ui.Choice(
                  "lyricszymu.perf.clouds",
                  null,
                  new String[]{"lyricszymu.perf.off", "lyricszymu.perf.fast", "lyricszymu.perf.fancy"},
                  () -> ((class_4063)var4.method_42528().method_41753()).ordinal(),
                  var1x -> {
                     var4.method_42528().method_41748(class_4063.values()[var1x]);
                     var4.method_1640();
                  }
               )
            )
            .add(
               new Ui.Choice(
                  "lyricszymu.perf.particles",
                  null,
                  new String[]{"lyricszymu.perf.all", "lyricszymu.perf.decreased", "lyricszymu.perf.minimal"},
                  () -> ((class_4066)var4.method_42475().method_41753()).ordinal(),
                  var1x -> {
                     var4.method_42475().method_41748(class_4066.values()[var1x]);
                     var4.method_1640();
                  }
               )
            )
            .add(new Ui.Toggle("lyricszymu.perf.shadows", null, () -> (Boolean)var4.method_42435().method_41753(), var1x -> {
               var4.method_42435().method_41748(var1x);
               var4.method_1640();
            }))
            .add(new Ui.Toggle("lyricszymu.perf.vsync", "lyricszymu.perf.vsync.desc", () -> (Boolean)var4.method_42433().method_41753(), var1x -> {
               var4.method_42433().method_41748(var1x);
               var4.method_1640();
            }))
      );
      var0.add(new Ui.Section("lyricszymu.section.perf_effects"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricszymu.perf.glow", "lyricszymu.perf.glow.desc", () -> c().glow, var0x -> c().glow = var0x))
            .add(new Ui.Button("lyricszymu.perf.all_off", null, () -> Ui.tr("lyricszymu.button.apply"), null, false, () -> {
               Profiles.setAll(c(), false);
               ConfigManager.save();
               note("lyricszymu.perf.all_off.done");
               var1.rebuildSoon();
            }))
            .add(new Ui.Button("lyricszymu.perf.all_on", null, () -> Ui.tr("lyricszymu.button.apply"), null, true, () -> {
               Profiles.setAll(c(), true);
               ConfigManager.save();
               note("lyricszymu.perf.all_on.done");
               var1.rebuildSoon();
            }))
      );
   }

   private static void note(String var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1705 != null) {
         var1.field_1705.method_1758(class_2561.method_43470(Ui.tr(var0)), false);
      }
   }

   private static void presets(List<Ui.Widget> var0, LyricsZymuScreen var1) {
      var0.add(new Ui.Section("lyricszymu.section.ui_theme"));
      class PresetItem {
         final String id;
         final String name;
         final String desc;
         final LZConfig.TextStyle style;
         final LZConfig.EnterAnim anim;
         final boolean glow;
         final boolean twoColor;
         final String theme;

         PresetItem(String id, String name, String desc, LZConfig.TextStyle style, LZConfig.EnterAnim anim, boolean glow, boolean twoColor, String theme) {
            this.id = id;
            this.name = name;
            this.desc = desc;
            this.style = style;
            this.anim = anim;
            this.glow = glow;
            this.twoColor = twoColor;
            this.theme = theme;
         }
      }

      var0.add(new Ui.Custom(var0x -> 48.0F, (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
         dev.nebula.client.theme.Theme theme = dev.nebula.client.theme.ThemeManager.current();
         ThemeRenderer.drawCard(var0x, var1x, var2x, var3, var4, 12.0F, false, var9x);
         Gfx.circle(var0x, var1x + 18.0F, var2x + var4 / 2.0F, 6.0F, Col.alpha(0xFF000000 | theme.accent(), var9x));
         Gfx.circle(var0x, var1x + 28.0F, var2x + var4 / 2.0F, 4.5F, Col.alpha(0xFF000000 | theme.accent2(), var9x));
         Gfx.text(var0x, Ui.tr("lyricszymu.theme.current", theme.name()), Ui.FB, var1x + 42.0F, var2x + 12.0F, 8.5F, Col.alpha(ThemeRenderer.getTextPrimary(), var9x));
         Gfx.text(var0x, Ui.tr("lyricszymu.theme.follow_main"), Ui.F, var1x + 42.0F, var2x + 25.0F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var9x));
      }, null));
      var0.add(new Ui.Section("lyricszymu.section.presets"));
      List var9 = List.of(
         new PresetItem(
            "slate_gold",
            "Slate & Gold (Nebula)",
            "Signature futuristic slate & luxurious gold aesthetic",
            LZConfig.TextStyle.NEON,
            LZConfig.EnterAnim.WORD,
            true,
            true,
            "slate_gold"
         ),
         new PresetItem(
            "clean", "Clean", "Minimalist crisp text with subtle slate shadow", LZConfig.TextStyle.CLEAN, LZConfig.EnterAnim.FADE, false, false, "minecraft"
         ),
         new PresetItem(
            "neon", "Neon", "Vibrant glowing neon aesthetic with crisp highlights", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.NEON, true, true, "neon_pink"
         ),
         new PresetItem(
            "music_video",
            "Music Video",
            "Cinematic typewriter entry & ambient beat glow",
            LZConfig.TextStyle.NEON,
            LZConfig.EnterAnim.WORD,
            true,
            true,
            "ice_blue"
         ),
         new PresetItem(
            "rainbow",
            "Rainbow Wave",
            "Dynamic multi-color aura with smooth floating rise",
            LZConfig.TextStyle.NEON,
            LZConfig.EnterAnim.RISE,
            true,
            true,
            "vaporwave"
         ),
         new PresetItem(
            "karaoke", "Karaoke", "Classic sync mode with active word progression", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.WORD, true, false, "lavender"
         ),
         new PresetItem(
            "sunset", "Sunset", "Warm amber-rose tones with soft twilight glow", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.FADE, true, true, "sunset"
         ),
         new PresetItem(
            "retro", "RETRO", "80s cyberpunk synth grid & glowing cyan-emerald text", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.NEON, true, true, "matrix"
         ),
         new PresetItem(
            "elegant", "Elegant", "Refined champagne gold lettering with smooth fade", LZConfig.TextStyle.CLEAN, LZConfig.EnterAnim.FADE, false, false, "gold"
         ),
         new PresetItem(
            "cyberpunk", "Cyberpunk", "High-contrast crimson & gold tactical HUD style", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.RISE, true, true, "nether"
         ),
         new PresetItem(
            "lofi", "Lo-Fi Chill", "Relaxed deep galaxy hues for late-night sessions", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.FADE, true, false, "galaxy"
         ),
         new PresetItem(
            "aurora", "Aurora", "Northern lights emerald-cyan ambient shimmer", LZConfig.TextStyle.NEON, LZConfig.EnterAnim.NEON, true, true, "aurora"
         )
      );
      Ui.Card var10 = new Ui.Card();

      for (PresetItem var12 : (List<PresetItem>)var9) {
         PresetItem var13 = var12;
         boolean var8 = c().theme.equals(var13.theme) && c().textStyle == var13.style;
         var10.add(new Ui.Button(var13.name, var13.desc, () -> var8 ? Ui.tr("lyricszymu.button.active") : Ui.tr("lyricszymu.button.apply"), "themes", var8, () -> {
            LZConfig var2x = c();
            var2x.textStyle = var13.style;
            var2x.enterAnim = var13.anim;
            var2x.glow = var13.glow;
            var2x.twoColor = var13.twoColor;
            var2x.theme = var13.theme;
            var2x.customTheme = false;
            var2x.singleColor = 0;
            var2x.maxLines = 1;
            ConfigManager.save();
            WorldLyrics.clear();
            var1.rebuildSoon();
            UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         }));
      }

      var0.add(var10);
      var0.add(new Ui.Section("lyricszymu.section.preview"));
      var0.add(new Ui.Card().add(new Ui.Custom(var0x -> 56.0F, (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
         ThemeRenderer.drawCard(var0x, var1x, var2x, var3, var4, 10.0F, false, var9x);
         Themes.Theme var10x = Themes.current();
         Gfx.textCentered(var0x, "YOUR VOICE ECHOES THROUGH THE BLOCKS", "poppins", var1x + var3 / 2.0F, var2x + 29.0F, 6.4F, Col.alpha(-658970, var9x));
      }, null)));
   }

   private static void addWorld3dOptions(Ui.Card var0, LyricsZymuScreen var1) {
      var0.add(
            new Ui.Toggle(
               "lyricszymu.opt.world3d_follow", "lyricszymu.opt.world3d_follow.desc", () -> c().world3dFollowCamera, var0x -> c().world3dFollowCamera = var0x
            )
         )
         .add(
            new Ui.Choice(
               "lyricszymu.opt.world3d_layout",
               "lyricszymu.opt.world3d_layout.desc",
               new String[]{"lyricszymu.world3d.layout.stacked", "lyricszymu.world3d.layout.single_line"},
               () -> c().world3dLayout.ordinal(),
               var0x -> {
                  c().world3dLayout = LZConfig.WorldLyricLayout.values()[var0x];
                  WorldLyrics.clear();
               }
            )
         )
         .add(
            new Ui.Choice(
               "lyricszymu.opt.world3d_color_mode",
               "lyricszymu.opt.world3d_color_mode.desc",
               new String[]{
                  "lyricszymu.world3d.color.theme_sync",
                  "lyricszymu.world3d.color.rainbow",
                  "lyricszymu.world3d.color.neon_blink",
                  "lyricszymu.world3d.color.neon_pulse"
               },
               () -> c().world3dColorMode.ordinal(),
               var1x -> {
                  c().world3dColorMode = LZConfig.WorldLyricColorMode.values()[var1x];
                  var1.rebuildSoon();
               }
            )
         );
      if (c().world3dColorMode == LZConfig.WorldLyricColorMode.NEON_BLINK || c().world3dColorMode == LZConfig.WorldLyricColorMode.NEON_PULSE) {
         var0.add(
            new Ui.Picker(
               "lyricszymu.opt.world3d_neon_color",
               "lyricszymu.opt.world3d_neon_color.desc",
               () -> Ui.tr("lyricszymu.world3d.neon." + c().world3dNeonColor.name().toLowerCase(Locale.ROOT)),
               null,
               () -> c().world3dNeonColor.argb,
               () -> cycleNeonColor(-1),
               () -> cycleNeonColor(1)
            )
         );
      }

      var0.add(
         new Ui.Choice(
            "lyricszymu.opt.world3d_exit_mode",
            "lyricszymu.opt.world3d_exit_mode.desc",
            new String[]{"lyricszymu.world3d.exit.default_fade", "lyricszymu.world3d.exit.cascade_fall"},
            () -> c().world3dExitMode.ordinal(),
            var0x -> c().world3dExitMode = LZConfig.WorldLyricExitMode.values()[var0x]
         )
      );
   }

   private static void cycleNeonColor(int var0) {
      LZConfig.WorldLyricNeonColor[] var1 = LZConfig.WorldLyricNeonColor.values();
      int var2 = Math.floorMod(c().world3dNeonColor.ordinal() + var0, var1.length);
      c().world3dNeonColor = var1[var2];
   }

   private static void addKineticOptions(Ui.Card var0, LyricsZymuScreen var1) {
      var0.add(
            new Ui.Choice(
               "lyricszymu.opt.kinetic_dimension",
               "lyricszymu.opt.kinetic_dimension.desc",
               new String[]{"lyricszymu.kinetic.dim.2d", "lyricszymu.kinetic.dim.3d"},
               () -> c().kineticDimension != null ? c().kineticDimension.ordinal() : 0,
               var1x -> {
                  c().kineticDimension = LZConfig.KineticDimension.values()[var1x];
                  KineticLyrics.clear();
                  var1.rebuildSoon();
               }
            )
         )
         .add(
            new Ui.Choice(
               "lyricszymu.opt.kinetic_color_mode",
               "lyricszymu.opt.kinetic_color_mode.desc",
               new String[]{
                  "lyricszymu.kinetic.color.pastel",
                  "lyricszymu.kinetic.color.rainbow",
                  "lyricszymu.kinetic.color.neon_blink",
                  "lyricszymu.kinetic.color.neon_pulse",
                  "lyricszymu.kinetic.color.terminal"
               },
               () -> c().kineticColorMode != null ? c().kineticColorMode.ordinal() : 0,
               var1x -> {
                  c().kineticColorMode = LZConfig.KineticColorMode.values()[var1x];
                  var1.rebuildSoon();
               }
            )
         );
      if (c().kineticColorMode == LZConfig.KineticColorMode.NEON_BLINK || c().kineticColorMode == LZConfig.KineticColorMode.NEON_PULSE) {
         var0.add(
            new Ui.Picker(
               "lyricszymu.opt.kinetic_neon_color",
               "lyricszymu.opt.kinetic_neon_color.desc",
               () -> Ui.tr(
                  "lyricszymu.world3d.neon."
                     + (c().kineticNeonColor != null ? c().kineticNeonColor : LZConfig.WorldLyricNeonColor.CYAN).name().toLowerCase(Locale.ROOT)
               ),
               null,
               () -> (c().kineticNeonColor != null ? c().kineticNeonColor : LZConfig.WorldLyricNeonColor.CYAN).argb,
               () -> cycleKineticNeonColor(-1),
               () -> cycleKineticNeonColor(1)
            )
         );
      }

      if (c().kineticDimension == LZConfig.KineticDimension.MODE_3D) {
         var0.add(new Ui.Slider("lyricszymu.opt.distance", 0.5, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult));
      }
   }

   private static void cycleKineticNeonColor(int var0) {
      LZConfig.WorldLyricNeonColor[] var1 = LZConfig.WorldLyricNeonColor.values();
      LZConfig.WorldLyricNeonColor var2 = c().kineticNeonColor != null ? c().kineticNeonColor : LZConfig.WorldLyricNeonColor.CYAN;
      c().kineticNeonColor = var1[Math.floorMod(var2.ordinal() + var0, var1.length)];
   }

   private static int styleToChoice(LZConfig.LyricsStyle var0) {
      if (var0 == LZConfig.LyricsStyle.SKY) {
         return 0;
      } else if (var0 == LZConfig.LyricsStyle.WORLD_3D) {
         return 2;
      } else {
         return var0 == LZConfig.LyricsStyle.KINETIC ? 3 : 1;
      }
   }

   private static LZConfig.LyricsStyle choiceToStyle(int var0) {
      if (var0 == 0) {
         return LZConfig.LyricsStyle.SKY;
      } else if (var0 == 2) {
         return LZConfig.LyricsStyle.WORLD_3D;
      } else {
         return var0 == 3 ? LZConfig.LyricsStyle.KINETIC : LZConfig.LyricsStyle.FLOATING;
      }
   }

}
