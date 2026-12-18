package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.util.Anim;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_9779;

public final class Hud {
   public static float beat;
   public static float intensity;
   public static float focusA = 1.0F;
   private static boolean wasActive = true;
   private static long backAt = -1L;
   public static volatile boolean hideForScreenshot;
   private static int lastWordKey = Integer.MIN_VALUE;
   private static long lastFrame = -1L;
   private static LZConfig.LyricsStyle lastLyricsStyle;

   private Hud() {
   }

   public static void frame() {
      Anim.frame();
      class_310 var3 = class_310.method_1551();
      Proj.update(var3.method_22683().method_4486(), var3.method_22683().method_4502());
      if (Anim.frameId() != lastFrame) {
         lastFrame = Anim.frameId();
         AutoPerf.frame();
         MediaManager var4 = MediaManager.get();

         MediaManager.Event var2;
         while ((var2 = var4.pollEvent()) != null) {
            TopBar.onEvent(var2);
            WorldLyrics.onEvent(var2);
            KineticLyrics.onEvent(var2);
            if (var2.type() == MediaManager.EventType.SONG && ConfigManager.get().enabled && ConfigManager.get().lyricsOn && ConfigManager.get().songChime) {
               UiSounds.play(UiSounds.SONG, 1.0F);
            }
         }

         boolean var5 = var3.method_1569();
         if (var5 && !wasActive) {
            var4.resync();
            backAt = System.nanoTime();
         }

         wasActive = var5;
         boolean var1 = backAt > 0L && System.nanoTime() - backAt < 450000000L;
         if (!var1) {
            backAt = -1L;
         }

         focusA = 1.0F;
         LZConfig var7 = ConfigManager.get();
         if (var7.lyricsStyle != lastLyricsStyle) {
            lastLyricsStyle = var7.lyricsStyle;
            WorldLyrics.clear();
            KineticLyrics.clear();
         }

         boolean var8 = var4.isPlaybackReady();
         boolean var9 = var7.enabled && var8;
         intensity = Anim.approach(intensity, var9 ? 1.0F : 0.0F, var9 ? 2.2F : 1.2F);
         Lyrics var11 = var4.lyrics();
         long var12 = var4.position();
         Lyrics.Line var0;
         if (var11 != null && var12 >= 0L && var8 && (var0 = var11.lineAt(var12)) != null) {
            int var14 = var0.wordAt(var12);
            int var15 = var0.index * 1000 + var14;
            if (var14 >= 0 && var15 != lastWordKey) {
               lastWordKey = var15;
               beat = 1.0F;
            }
         }

         beat = Math.max(0.0F, beat - Anim.dt() * 3.2F);
      }
   }

   public static void renderWorldSky(class_4587 var0, class_4597 var1) {
      renderWorldFx(var0, var1, false);
   }

   public static void renderFarSky() {
      renderWorldFx(new class_4587(), null, true);
   }

   private static void renderWorldFx(class_4587 var0, class_4597 var1, boolean var2) {
      AutoPerf.begin();

      try {
         renderWorldFx0(var0, var1, var2);
      } finally {
         AutoPerf.end();
      }
   }

   private static void renderWorldFx0(class_4587 var0, class_4597 var1, boolean var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1687 != null && var3.field_1724 != null && ConfigManager.get().enabled) {
         frame();
         LZConfig var4 = ConfigManager.get();
         if (!var2 && var4.enabled && var4.lyricsShown()) {
            if (var4.lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
               KineticLyrics.tick();
            } else {
               WorldLyrics.tick();
            }
         }

         if (!hideForScreenshot && var4.enabled) {
            if (var1 == null) {
               var1 = var3.method_22940().method_23000();
            }

            if (!var2 && var4.lyricsShown() && var4.lyricsStyle == LZConfig.LyricsStyle.KINETIC && var4.kineticDimension == LZConfig.KineticDimension.MODE_3D) {
               KineticLyrics.renderWorld(var0, (class_4597)var1);
            }
         }
      }
   }

   public static void renderWorldLayer(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null && ConfigManager.get().enabled) {
         frame();
         if (!hideForScreenshot) {
            LZConfig var3 = ConfigManager.get();
            if (var3.enabled) {
               if (var3.lyricsShown()) {
                  if (var3.lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
                     if (var3.kineticDimension != LZConfig.KineticDimension.MODE_3D) {
                        KineticLyrics.render(var0);
                     }
                  } else {
                     WorldLyrics.render(var0);
                  }
               }
            }
         }
      }
   }

   public static void renderTopLayer(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null && !hideForScreenshot) {
         if (!(var2.field_1755 instanceof class_408) || !TopBar.isChatHookActive()) {
            LZConfig var3 = ConfigManager.get();
            if (var3.enabled && var3.showTopBar) {
               AutoPerf.begin();

               try {
                  TopBar.render(var0, false);
               } finally {
                  AutoPerf.end();
               }
            }
         }
      }
   }
}
