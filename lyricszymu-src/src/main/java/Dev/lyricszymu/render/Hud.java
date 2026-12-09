package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.DynamicNotchStreamScreen;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.util.Anim;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.MultiBufferSource;

public final class Hud {
   public static float beat;
   public static float intensity;
   public static float skyIntensity;
   public static float focusA = 1.0F;
   private static boolean wasActive = true;
   private static long backAt = -1L;
   public static volatile boolean hideForScreenshot;
   private static int lastWordKey = Integer.MIN_VALUE;
   private static long lastFrame = -1L;
   private static long lastWorldLayerFrame = -1L;
   private static long lastTopLayerFrame = -1L;
   private static LZConfig.LyricsStyle lastLyricsStyle;

   private Hud() {
   }

   public static void frame() {
      Anim.frame();
      Minecraft var2 = Minecraft.getInstance();
      Proj.update(var2.getWindow().getGuiScaledWidth(), var2.getWindow().getGuiScaledHeight());
      if (Anim.frameId() != lastFrame) {
         lastFrame = Anim.frameId();
         AutoPerf.frame();
         MediaManager var3 = MediaManager.get();

         MediaManager.Event var1;
         while ((var1 = var3.pollEvent()) != null) {
            TopBar.onEvent(var1);
            WorldLyrics.onEvent(var1);
            KineticLyrics.onEvent(var1);
            CollagePopLyrics.onEvent(var1);
            StickerPulseLyrics.onEvent(var1);
            SparkleDriftLyrics.onEvent(var1);
            if (var1.type() == MediaManager.EventType.SONG && ConfigManager.get().enabled && ConfigManager.get().lyricsOn && ConfigManager.get().songChime) {
               UiSounds.play(UiSounds.SONG, 1.0F);
            }
         }

         boolean var4 = var2.isWindowActive();
         if (var4 && !wasActive) {
            var3.resync();
            backAt = System.nanoTime();
         }

         wasActive = var4;
         boolean var5 = backAt > 0L && System.nanoTime() - backAt < 450000000L;
         if (!var5) {
            backAt = -1L;
         }

         focusA = 1.0F;
         LZConfig var7 = ConfigManager.get();
         if (var7.lyricsStyle != lastLyricsStyle) {
            lastLyricsStyle = var7.lyricsStyle;
            WorldLyrics.clear();
            KineticLyrics.clear();
            CollagePopLyrics.clear();
            StickerPulseLyrics.clear();
            SparkleDriftLyrics.clear();
         }

         boolean var8 = var3.isPlaybackReady();
         boolean var9 = var7.enabled && var8;
         intensity = Anim.approach(intensity, var9 ? 1.0F : 0.0F, var9 ? 2.2F : 1.2F);
         boolean var10 = var7.enabled && (var8 || var7.skyAlways);
         skyIntensity = Anim.approach(skyIntensity, var10 ? 1.0F : 0.0F, var10 ? 2.2F : 1.2F);
         Lyrics var11 = var3.lyrics();
         long var12 = var3.position();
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

   public static void renderWorldSky(PoseStack var0, MultiBufferSource var1) {
      renderWorldFx(var0, var1, false);
   }

   public static void renderFarSky() {
      renderWorldFx(new PoseStack(), null, true);
   }

   private static void renderWorldFx(PoseStack var0, MultiBufferSource var1, boolean var2) {
      AutoPerf.begin();

      try {
         renderWorldFx0(var0, var1, var2);
      } finally {
         AutoPerf.end();
      }
   }

   private static void renderWorldFx0(PoseStack var0, MultiBufferSource var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.level != null && var3.player != null && ConfigManager.get().enabled) {
         frame();
         LZConfig var4 = ConfigManager.get();
         if (!var2 && var4.enabled && var4.lyricsShown()) {
            if (var4.lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
               KineticLyrics.tick();
            } else if (var4.lyricsStyle == LZConfig.LyricsStyle.COLLAGE_POP) {
               CollagePopLyrics.tick();
            } else if (var4.lyricsStyle == LZConfig.LyricsStyle.STICKER_PULSE) {
               StickerPulseLyrics.tick();
            } else if (var4.lyricsStyle == LZConfig.LyricsStyle.SPARKLE_DRIFT) {
               SparkleDriftLyrics.tick();
            } else {
               WorldLyrics.tick();
            }
         }

         if (!hideForScreenshot && var4.enabled) {
            if (var1 == null) {
               var1 = var3.renderBuffers().bufferSource();
            }

            if (!var2 && var4.lyricsShown()) {
               if (var4.lyricsStyle == LZConfig.LyricsStyle.KINETIC && var4.kineticDimension == LZConfig.KineticDimension.MODE_3D) {
                  KineticLyrics.renderWorld(var0, (MultiBufferSource)var1);
               } else if (var4.lyricsStyle == LZConfig.LyricsStyle.COLLAGE_POP && var4.collagePopDimension == LZConfig.KineticDimension.MODE_3D) {
                  CollagePopLyrics.renderWorld(var0, (MultiBufferSource)var1);
               } else if (var4.lyricsStyle == LZConfig.LyricsStyle.STICKER_PULSE && var4.stickerPulseDimension == LZConfig.KineticDimension.MODE_3D) {
                  StickerPulseLyrics.renderWorld(var0, (MultiBufferSource)var1);
               } else if (var4.lyricsStyle == LZConfig.LyricsStyle.SPARKLE_DRIFT) {
                  SparkleDriftLyrics.renderWorld(var0, (MultiBufferSource)var1);
               }
            }

            if (!var2) {
               StreamHudRenderer.renderWorld3D(var0, (MultiBufferSource)var1);
            }
         }
      }
   }

   public static void renderWorldLayer(GuiGraphics var0, DeltaTracker var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null && var2.player != null && ConfigManager.get().enabled) {
         if (var2.options == null || !var2.options.hideGui) {
            frame();
            if (Anim.frameId() != lastWorldLayerFrame) {
               lastWorldLayerFrame = Anim.frameId();
               if (!hideForScreenshot) {
                  LZConfig var3 = ConfigManager.get();
                  if (var3.enabled) {
                     if (var3.lyricsShown()) {
                        if (var3.lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
                           if (var3.kineticDimension != LZConfig.KineticDimension.MODE_3D) {
                              KineticLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle == LZConfig.LyricsStyle.COLLAGE_POP) {
                           if (var3.collagePopDimension != LZConfig.KineticDimension.MODE_3D) {
                              CollagePopLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle == LZConfig.LyricsStyle.STICKER_PULSE) {
                           if (var3.stickerPulseDimension != LZConfig.KineticDimension.MODE_3D) {
                              StickerPulseLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle != LZConfig.LyricsStyle.SPARKLE_DRIFT) {
                           WorldLyrics.render(var0);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderTopLayer(GuiGraphics var0, DeltaTracker var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null && var2.player != null && !hideForScreenshot) {
         if (var2.options == null || !var2.options.hideGui) {
            frame();
            if (Anim.frameId() != lastTopLayerFrame) {
               lastTopLayerFrame = Anim.frameId();
               if (!(var2.screen instanceof DynamicNotchStreamScreen)) {
                  if (!(var2.screen instanceof ChatScreen) || !TopBar.isChatHookActive()) {
                     LZConfig var3 = ConfigManager.get();
                     if (var3.enabled && (var3.showTopBar || var3.showTopbarIsland)) {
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
      }
   }
}
