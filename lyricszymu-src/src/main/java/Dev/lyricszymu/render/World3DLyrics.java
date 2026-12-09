package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class World3DLyrics {
   private static final int LIGHT = 15728880;
   private static final int MAX_ACTIVE = 2;
   private static final float HERO_SCALE = 1.9F;
   private static final float SUB_SCALE = 1.0F;
   private static final float SINGLE_LINE_MAX_PX = 240.0F;
   private static final int FALLBACK_ACCENT = -37177;
   private static final int DARK_CONTRAST = -15726568;
   private static final long NOTE_EVERY = 1700L;
   private static final String[] NOTES = new String[]{
      "\u266a \u266b", "\u266b \u266a \u266c", "\u266a \u266b \u266a", "\u266c \u266a", "\u266b \u266a \u266b \u266a"
   };
   private static final List<World3DLyrics.SpatialLine> activeLines = new ArrayList<>(4);
   private static long lastSongSeq = -1L;
   private static long lastPosMs = -1L;
   private static long lastSpawnKey = Long.MIN_VALUE;
   private static float pauseFade = 1.0F;
   private static Lyrics.Line noteLine;
   private static long noteSlot = -1L;
   private static long noteSong = -1L;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final Matrix4f WORD_MAT = new Matrix4f();
   private static final Matrix4f DRAW_MAT = new Matrix4f();
   private static MutableComponent wispEmber;
   private static MutableComponent wispSnow;

   private World3DLyrics() {
   }

   private static void ensureWispGlyphs() {
      if (wispEmber == null) {
         wispEmber = Fonts.text("\u2022", "minecraft");
      }

      if (wispSnow == null) {
         wispSnow = Fonts.text("*", "minecraft");
      }
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP) {
         clear();
      }
   }

   public static void clear() {
      activeLines.clear();
      lastSpawnKey = Long.MIN_VALUE;
      lastPosMs = -1L;
   }

   private static float cascadeStaggerMs(int var0, float var1) {
      return var0 <= 1 ? 0.0F : Math.min(20.0F, 175.0F / (var0 - 1)) / var1;
   }

   private static float cascadeFallMs(float var0) {
      return 210.0F / var0;
   }

   private static float exitDurationMs(World3DLyrics.SpatialLine var0, LZConfig var1, float var2) {
      if (var1.world3dExitMode == LZConfig.WorldLyricExitMode.CASCADE_FALL) {
         float var3 = cascadeStaggerMs(var0.charCount, var2);
         return var3 * Math.max(0, var0.charCount - 1) + cascadeFallMs(var2);
      } else {
         return 300.0F / var2;
      }
   }

   public static void tick() {
      MediaManager var3 = MediaManager.get();
      LZConfig var4 = ConfigManager.get();
      Lyrics var5 = var3.lyrics();
      long var6 = var3.position();
      if (var3.songSeq() != lastSongSeq) {
         lastSongSeq = var3.songSeq();
         activeLines.clear();
         lastSpawnKey = Long.MIN_VALUE;
         lastPosMs = -1L;
      }

      boolean var2;
      pauseFade = Anim.approach(pauseFade, (var2 = var3.isPlaybackReady()) ? 1.0F : 0.0F, var2 ? 4.0F : 1.1F);
      boolean var8 = var5 == null || var5.lines.isEmpty();
      boolean var1 = var4.musicNotes && (!var8 || var3.lyricsState() == MediaManager.LyricsState.NOT_FOUND);
      if (var3.hasPlaybackStarted() && var6 >= 0L && (!var8 || var1)) {
         if (lastPosMs >= 0L && var6 < lastPosMs - 1500L) {
            activeLines.clear();
            lastSpawnKey = Long.MIN_VALUE;
         }

         lastPosMs = var6;
         float var10 = Math.max(0.3F, var4.animSpeed);
         boolean var11 = var4.world3dExitMode == LZConfig.WorldLyricExitMode.CASCADE_FALL;
         long var12 = var11 ? 0L : 280L;

         for (int var14 = activeLines.size() - 1; var14 >= 0; var14--) {
            Object var0 = activeLines.get(var14);
            if (((World3DLyrics.SpatialLine)var0).exitAt < 0L && var6 > ((World3DLyrics.SpatialLine)var0).lineEnd + var12) {
               ((World3DLyrics.SpatialLine)var0).exitAt = var6;
            }
         }

         Iterator var26 = activeLines.iterator();

         while (var26.hasNext()) {
            Object var24 = var26.next();
            float var15 = exitDurationMs((World3DLyrics.SpatialLine)var24, var4, var10);
            if (((World3DLyrics.SpatialLine)var24).exitAt >= 0L && (float)var6 > (float)((World3DLyrics.SpatialLine)var24).exitAt + var15 + 30.0F) {
               var26.remove();
            }
         }

         Lyrics.Line var25 = var8 ? null : var5.lastStartedBefore(var6);
         if (var1 && var2 && isQuiet(var5, var25, var6)) {
            var25 = getNoteLine(var6);
         }

         if (var25 != null && (float)var6 < (float)var25.end + 650.0F && var6 - var25.start < 6000L && !var25.words.isEmpty()) {
            long var16 = var25.index >= 0 ? var25.index : -1000000L - var25.start;
            if (var16 != lastSpawnKey) {
               for (World3DLyrics.SpatialLine var21 : activeLines) {
                  if (var21.exitAt < 0L) {
                     var21.exitAt = var6;
                  }
               }

               if (var11 && !activeLines.isEmpty() && var6 - var25.start < 450L) {
                  boolean var27 = false;

                  for (World3DLyrics.SpatialLine var22 : activeLines) {
                     float var23 = exitDurationMs(var22, var4, var10);
                     if ((float)var6 < (float)var22.exitAt + var23 * 0.9F) {
                        var27 = true;
                        break;
                     }
                  }

                  if (var27) {
                     return;
                  }
               }

               while (activeLines.size() >= 2) {
                  activeLines.remove(0);
               }

               World3DLyrics.SpatialLine var28 = createSpatialLine(var25, var4, var3.songSeq());
               if (var28 != null) {
                  activeLines.add(var28);
               }

               lastSpawnKey = var16;
            }
         }
      } else {
         activeLines.clear();
         lastSpawnKey = Long.MIN_VALUE;
      }
   }

   private static float neonBlinkMultiplier(double var0, int var2) {
      double var3 = (var0 + var2 % 3 * 0.035) % 2.4;
      if (var3 < 2.02) {
         return 0.97F + 0.03F * (float)Math.sin(var0 * 46.0 + var2 * 0.4);
      } else if (var3 < 2.08) {
         return 0.24F;
      } else if (var3 < 2.14) {
         return 1.0F;
      } else {
         return var3 < 2.2 ? 0.34F : 1.0F;
      }
   }

   public static void renderWorld(PoseStack var0, MultiBufferSource var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3.enabled && var3.lyricsShown() && !Hud.hideForScreenshot && !activeLines.isEmpty() && !(pauseFade < 0.01F)) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.level != null && var4.player != null) {
            if (var1 == null) {
               var1 = var4.renderBuffers().bufferSource();
            }

            Camera var5 = var4.gameRenderer.getMainCamera();
            Vec3 var6 = var5.position();
            Font var7 = var4.font;
            if (var7 != null) {
               long var8 = MediaManager.get().position();
               double var10 = System.nanoTime() / 1000000L / 1000.0;
               float var12 = Math.max(0.3F, var3.animSpeed);
               float var13 = pauseFade * Hud.focusA * var3.textOpacity;
               if (!(var13 < 0.02F)) {
                  LZConfig.WorldLyricColorMode var14 = var3.world3dColorMode != null ? var3.world3dColorMode : LZConfig.WorldLyricColorMode.THEME_SYNC;
                  LZConfig.WorldLyricExitMode var15 = var3.world3dExitMode != null ? var3.world3dExitMode : LZConfig.WorldLyricExitMode.DEFAULT_FADE;
                  int var16 = resolveAccentColor(var3, Themes.current());
                  if (var3.beatGlow && Hud.beat > 0.01F) {
                     var16 = Col.brighten(var16, Math.min(0.35F, Hud.beat * 0.25F));
                  }

                  int var2 = var3.world3dNeonColor != null ? var3.world3dNeonColor.argb : -16715521;
                  if (var3.beatGlow && Hud.beat > 0.01F) {
                     var2 = Col.brighten(var2, Math.min(0.3F, Hud.beat * 0.22F));
                  }

                  Matrix4f var18 = var0.last().pose();
                  int var19 = activeLines.size();

                  for (int var20 = 0; var20 < var19; var20++) {
                     World3DLyrics.SpatialLine var24 = activeLines.get(var20);
                     float var25 = 1.0F;
                     float var26 = 0.0F;
                     float var27 = 1.0F;
                     if (var24.exitAt >= 0L && var15 == LZConfig.WorldLyricExitMode.DEFAULT_FADE) {
                        float var23 = 300.0F / var12;
                        float var28 = Anim.progress(var8, var24.exitAt, (float)var24.exitAt + var23);
                        if (var28 >= 1.0F) {
                           continue;
                        }

                        var25 = 1.0F - Anim.easeInOut(var28);
                        var26 = 0.22F * var24.em * Anim.easeOutCubic(var28);
                        var27 = 1.0F - 0.14F * Anim.easeInCubic(var28);
                     }

                     float var63;
                     if (!((var63 = var13 * var25) < 0.02F)) {
                        double var64 = var6.x - var24.ax;
                        double var30 = var6.y - var24.ay;
                        double var32 = var6.z - var24.az;
                        float var21;
                        float var22;
                        if (var3.world3dFollowCamera) {
                           double var34 = Math.sqrt(var64 * var64 + var32 * var32);
                           var22 = var34 < 1.0E-4 ? var24.fixedYaw : (float)Math.atan2(var64, var32);
                           var21 = var34 < 1.0E-4 ? 0.0F : (float)Math.atan2(-var30, var34);
                           if (var21 > 0.85F) {
                              var21 = 0.85F;
                           } else if (var21 < -0.85F) {
                              var21 = -0.85F;
                           }
                        } else {
                           double var65 = Math.sin(var24.fixedYaw) * var64 + Math.cos(var24.fixedYaw) * var32;
                           var22 = var65 < 0.0 ? var24.fixedYaw + (float) Math.PI : var24.fixedYaw;
                           var21 = var24.fixedPitch;
                        }

                        BILLBOARD_Q.rotationYXZ(var22, var21, 0.0F);
                        LINE_MAT.set(var18);
                        LINE_MAT.translate((float)(var24.ax - var6.x), (float)(var24.ay - var6.y) + var26, (float)(var24.az - var6.z));
                        LINE_MAT.rotate(BILLBOARD_Q);
                        boolean var66 = (var3.world3dFoxWisps || var14 == LZConfig.WorldLyricColorMode.FOX_AMBER) && !Gfx.isUltraPerf();
                        if (var66 && var63 >= 0.05F) {
                           ensureWispGlyphs();
                           float var35 = Math.max(NativeAudioPlayer.get().liveAmplitude(), NativeAudioPlayer.get().liveBass());
                           float var36 = var24.em * 0.052F * (1.0F + 0.35F * var35 + 0.14F * Hud.beat);
                           float var37 = 1.0F + 0.22F * var35;

                           for (int var38 = 0; var38 < 7; var38++) {
                              float var39 = Anim.hash01(var38 * 131L + var24.lineStart);
                              double var40 = var10 * (1.1 + var39 * 0.9) + var38 * 0.8975979;
                              float var42 = (1.15F + 1.35F * var39) * var24.em * 2.2F * var37 * (float)Math.cos(var40);
                              float var43 = ((float)Math.sin(var40 * 1.4 + var39 * 3.1) * 0.68F + 0.12F) * var24.em * 1.8F * var37;
                              float var44 = (float)Math.sin(var40) * 0.28F;
                              float var45 = 0.45F + 0.55F * (float)Math.sin(var10 * 4.2 + var38 * 1.3);
                              int var46 = (var38 & 1) == 0 ? -38118 : (var38 % 3 == 0 ? -460036 : -278748);
                              int var47 = Col.alpha(var46, var63 * Math.min(1.0F, 0.5F + 0.32F * var45 + 0.28F * var35));
                              if (var47 >>> 24 >= 20) {
                                 DRAW_MAT.set(LINE_MAT);
                                 DRAW_MAT.translate(var42, var43, var44);
                                 DRAW_MAT.scale(var36, -var36, var36);
                                 MutableComponent var48 = (var38 & 1) == 0 ? wispEmber : wispSnow;
                                 var7.drawInBatch(var48, -2.5F, -4.0F, var47, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                              }
                           }
                        }

                        int var67 = var24.charCount;
                        float var68 = var24.popDurationMs / var12;
                        float var69 = cascadeStaggerMs(var67, var12);
                        float var70 = cascadeFallMs(var12);
                        float var71 = var24.exitAt >= 0L ? (float)(var8 - var24.exitAt) : 0.0F;

                        for (int var72 = 0; var72 < var67; var72++) {
                           int var80 = var24.charWordIdx[var72];
                           float var81 = Anim.progress(var8, var24.charRevealAt[var72], (float)var24.charRevealAt[var72] + var68);
                           if (!(var81 <= 0.0F)) {
                              float var49 = 1.0F;
                              float var50 = 0.0F;
                              float var51 = 1.0F;
                              if (var24.exitAt >= 0L && var15 == LZConfig.WorldLyricExitMode.CASCADE_FALL) {
                                 float var78 = Anim.clamp01((var71 - var72 * var69) / var70);
                                 if (var78 >= 1.0F) {
                                    continue;
                                 }

                                 var49 = 1.0F - Anim.easeInCubic(var78);
                                 var50 = -1.15F * var24.em * (var78 * var78);
                                 var51 = 1.0F - 0.12F * var78;
                              }

                              float var77;
                              float var79;
                              if (!((var79 = var63 * Anim.easeOutCubic(var81) * var49) < 0.02F)
                                 && !(
                                    (var77 = var24.em * var24.wordScale[var80] * ((0.42F + 0.58F * Anim.easeOutBack(var81)) * var27 * var51) / var24.fontH)
                                       <= 1.0E-5F
                                 )) {
                                 WORD_MAT.set(LINE_MAT);
                                 WORD_MAT.translate(var24.wordX[var80], var24.wordY[var80] + var50, 0.0F);
                                 WORD_MAT.scale(var77, -var77, var77);
                                 float var52 = -var24.wordRawW[var80] * 0.5F + var24.charRelX[var72];
                                 float var53 = -var24.fontH * 0.5F + var24.fontH * var24.yShift;
                                 float var54 = var24.fontH * 0.068F;
                                 MutableComponent var55 = var24.charTexts[var72];
                                 int var56 = Col.alpha(-15726568, var79 * 0.85F);
                                 if (var56 >>> 24 >= 24) {
                                    DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.18F);
                                    var7.drawInBatch(
                                       var55,
                                       var52 + var54 * 1.15F,
                                       var53 + var54 * 1.25F,
                                       var56,
                                       false,
                                       DRAW_MAT,
                                       (MultiBufferSource)var1,
                                       DisplayMode.NORMAL,
                                       0,
                                       15728880
                                    );
                                 }

                                 if (var14 == LZConfig.WorldLyricColorMode.RAINBOW) {
                                    float var58 = (float)((var10 * 0.42 - var72 * 0.055) % 1.0);
                                    if (var58 < 0.0F) {
                                       var58++;
                                    }

                                    int var57;
                                    int var75;
                                    if ((var75 = Col.alpha(var57 = Col.hsv(var58, 0.88F, 1.0F), var79 * 0.55F)) >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 - var54 * 0.45F,
                                          var53 - var54 * 0.45F,
                                          var75,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var73;
                                    if ((var73 = Col.alpha(var57, var79)) >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.drawInBatch(var55, var52, var53, var73, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                                    }
                                 } else if (var14 == LZConfig.WorldLyricColorMode.NEON_BLINK) {
                                    float var82 = neonBlinkMultiplier(var10, var72);
                                    int var86 = Col.alpha(var2, var79 * 0.42F * var82);
                                    if (var86 >>> 24 >= 20) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 - var54 * 0.65F,
                                          var53 - var54 * 0.65F,
                                          var86,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 + var54 * 0.65F,
                                          var53 + var54 * 0.65F,
                                          var86,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var74;
                                    if ((var74 = Col.alpha(Col.lerp(var2, -1, 0.45F * var82), var79 * (0.28F + 0.72F * var82))) >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.drawInBatch(var55, var52, var53, var74, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                                    }
                                 } else if (var14 == LZConfig.WorldLyricColorMode.NEON_PULSE) {
                                    float var87 = 0.5F + 0.5F * (float)Math.sin(var10 * 2.8 - var72 * 0.08);
                                    float var59 = 0.45F + 0.55F * var87;
                                    int var76 = Col.alpha(var2, var79 * 0.46F * var59);
                                    if (var76 >>> 24 >= 20) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 - var54 * 0.6F,
                                          var53 - var54 * 0.6F,
                                          var76,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 + var54 * 0.6F,
                                          var53 + var54 * 0.6F,
                                          var76,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var83;
                                    if ((var83 = Col.alpha(Col.lerp(var2, -1, 0.38F * var87), var79 * var59)) >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.drawInBatch(var55, var52, var53, var83, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                                    }
                                 } else if (var14 == LZConfig.WorldLyricColorMode.FOX_AMBER) {
                                    float var84 = Math.max(NativeAudioPlayer.get().liveAmplitude(), NativeAudioPlayer.get().liveBass());
                                    float var88 = Math.min(1.0F, 0.25F + 0.4F * Hud.beat + 0.6F * var84);
                                    float var89 = 0.5F + 0.5F * (float)Math.sin(var10 * 2.6 - var72 * 0.28);
                                    int var60 = var89 < 0.55F ? Col.lerp(-38118, -278748, var89 / 0.55F) : Col.lerp(-278748, -460036, (var89 - 0.55F) / 0.45F);
                                    int var61 = Col.alpha(Col.lerp(-38118, -460036, var88 * 0.55F), var79 * (0.48F + 0.36F * var88));
                                    if (var61 >>> 24 >= 20) {
                                       float var62 = 0.65F + 0.45F * var88;
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 - var54 * var62,
                                          var53 - var54 * var62,
                                          var61,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 + var54 * var62,
                                          var53 + var54 * var62,
                                          var61,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var90 = Col.alpha(var60, var79);
                                    if (var90 >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.drawInBatch(var55, var52, var53, var90, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                                    }
                                 } else {
                                    int var85 = Col.alpha(var16, var79 * 0.88F);
                                    if (var85 >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 - var54 * 0.55F,
                                          var53 - var54 * 0.55F,
                                          var85,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                       var7.drawInBatch(
                                          var55,
                                          var52 + var54 * 0.7F,
                                          var53 + var54 * 0.75F,
                                          var85,
                                          false,
                                          DRAW_MAT,
                                          (MultiBufferSource)var1,
                                          DisplayMode.NORMAL,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var41;
                                    if ((var41 = Col.alpha(-1, var79)) >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.drawInBatch(var55, var52, var53, var41, false, DRAW_MAT, (MultiBufferSource)var1, DisplayMode.NORMAL, 0, 15728880);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var1 instanceof BufferSource) {
                     ((BufferSource)var1).endBatch();
                  }
               }
            }
         }
      }
   }

   static World3DLyrics.SpatialLine createSpatialLine(Lyrics.Line var0, LZConfig var1, long var2) {
      Minecraft var6 = Minecraft.getInstance();
      double var7 = Proj.cx;
      double var9 = Proj.cy - 1.62;
      double var11 = Proj.cz;
      if (var6 != null && var6.player != null) {
         Vec3 var13 = var6.player.getPosition(1.0F);
         var7 = var13.x;
         var9 = var13.y;
         var11 = var13.z;
      }

      long var42 = var0.index * 7919L + var2 * 104729L;
      float var15 = Anim.hash01(var42 * 31L + 7L);
      float var16 = Anim.hash01(var42 * 31L + 13L);
      float var17 = Anim.hash01(var42 * 31L + 29L);
      double var18 = 3.5 + var15 * 1.5;
      if (var1.lyricsDistance != 1.0F) {
         double var20 = var18 * Math.max(0.75F, Math.min(1.35F, var1.lyricsDistance));
         var18 = Math.max(3.5, Math.min(5.0, var20));
      }

      float var43 = Proj.yaw;
      double var21 = Math.toRadians(var43);
      double var23 = -Math.sin(var21);
      double var25 = Math.cos(var21);
      double var27 = -var25;
      double var31 = var1.randomPosition ? (var17 - 0.5) * 0.55 : 0.0;
      double var33 = var9 + 1.85 + var16 * 0.6;
      if (var6 != null && var6.level != null && var6.player != null) {
         double var35 = rayClearance(var6, var7, var33, var11, var23, var25, var18 + 0.5);
         if (var35 < var18 + 0.25) {
            var18 = Math.max(2.0, var35 - 0.45);
         }
      }

      double var4 = var7 + var23 * var18 + var27 * var31;
      double var44 = var11 + var25 * var18 + var23 * var31;
      double var37 = var7 - var4;
      double var39 = var11 - var44;
      float var41 = Math.abs(var37) < 1.0E-4 && Math.abs(var39) < 1.0E-4 ? (float)(var21 + Math.PI) : (float)Math.atan2(var37, var39);
      return new World3DLyrics.SpatialLine(var0, var1, var4, var33, var44, var41, 0.0F);
   }

   private static double rayClearance(Minecraft var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      try {
         Vec3 var13 = new Vec3(var1, var3, var5);
         Vec3 var14 = new Vec3(var1 + var7 * var11, var3, var5 + var9 * var11);
         BlockHitResult var15 = var0.level.clip(new ClipContext(var13, var14, Block.VISUAL, Fluid.NONE, var0.player));
         if (var15 != null && var15.getType() == Type.BLOCK) {
            return var15.getLocation().distanceTo(var13);
         }
      } catch (Throwable var16) {
      }

      return var11;
   }

   static int resolveAccentColor(LZConfig var0, Themes.Theme var1) {
      int var2 = 0;
      if (var0.accentColor != 0) {
         var2 = var0.accentColor | 0xFF000000;
      } else if (var1 != null) {
         int var3 = var1.a() | 0xFF000000;
         int var4 = var1.main() | 0xFF000000;
         float[] var5 = Col.toHsv(var3);
         float[] var6 = Col.toHsv(var4);
         if (var5[1] >= 0.25F && var5[2] >= 0.35F) {
            var2 = var5[2] < 0.72F ? Col.brighten(var3, 0.35F) : var3;
         } else if (var6[1] >= 0.25F && var6[2] >= 0.45F) {
            var2 = var6[2] < 0.75F ? Col.brighten(var4, 0.3F) : var4;
         }
      }

      if (var2 == 0) {
         return -37177;
      } else {
         float[] var8 = Col.toHsv(var2);
         if (var8[1] < 0.2F) {
            return -37177;
         } else {
            if (var8[2] < 0.7F) {
               var2 = Col.brighten(var2, 0.4F);
            }

            return var2 | 0xFF000000;
         }
      }
   }

   private static boolean isQuiet(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var1 != null && var1.index >= 0 && var2 <= var1.end + 1200L) {
         return false;
      } else {
         if (var0 != null) {
            for (Lyrics.Line var5 : var0.lines) {
               if (var5.start > var2) {
                  return var5.start - var2 > 2600L;
               }
            }
         }

         return true;
      }
   }

   private static Lyrics.Line getNoteLine(long var0) {
      long var2 = var0 / 1700L;
      if (var2 != noteSlot || noteSong != lastSongSeq || noteLine == null) {
         noteSlot = var2;
         noteSong = lastSongSeq;
         long var4 = var2 * 1700L;
         noteLine = Lyrics.Line.notes(-1 - (int)(var2 % 100000L), NOTES[(int)(var2 % NOTES.length)], var4, var4 + 2900L);
      }

      return noteLine;
   }

   static final class SpatialLine {
      final double ax;
      final double ay;
      final double az;
      final float fixedYaw;
      final float fixedPitch;
      final float em;
      final float fontH;
      final float yShift;
      final long lineStart;
      final long lineEnd;
      final float popDurationMs;
      final int wordCount;
      final MutableComponent[] wordTexts;
      final float[] wordRawW;
      final float[] wordScale;
      final float[] wordX;
      final float[] wordY;
      final long[] revealAt;
      final int charCount;
      final MutableComponent[] charTexts;
      final int[] charWordIdx;
      final float[] charRelX;
      final long[] charRevealAt;
      long exitAt = -1L;

      SpatialLine(Lyrics.Line var1, LZConfig var2, double var3, double var5, double var7, float var9, float var10) {
         this.ax = var3;
         this.ay = var5;
         this.az = var7;
         this.fixedYaw = var9;
         this.fixedPitch = var10;
         this.lineStart = var1.start;
         long var15 = var1.end > var1.start ? var1.end : var1.guessedEnd();
         this.lineEnd = Math.max(this.lineStart + 260L, var15);
         long var17 = Math.max(260L, this.lineEnd - this.lineStart);
         this.popDurationMs = Math.max(75.0F, Math.min(200.0F, (float)var17 * 0.36F));
         String var19 = var1.index < 0 ? "minecraft" : var2.font;
         this.fontH = Math.max(1.0F, Fonts.height(var19));
         this.yShift = Fonts.yShift(var19, var2.allCaps);
         this.em = 0.25F * Math.max(0.4F, Math.min(2.5F, var2.lyricsScale));
         int var14;
         this.wordCount = var14 = var1.words.size();
         this.wordTexts = new MutableComponent[var14];
         this.wordRawW = new float[var14];
         this.wordScale = new float[var14];
         this.wordX = new float[var14];
         this.wordY = new float[var14];
         this.revealAt = new long[var14];
         Minecraft var20 = Minecraft.getInstance();
         Font var21 = var20 != null ? var20.font : null;
         float var22 = Math.max(0.24F, var21 != null ? Fonts.unitWidth(" ", var19, var21) : 0.32F);
         float var23 = var22 * this.em;
         boolean var24 = Fonts.isRtl(var1.text);
         boolean var25 = var2.world3dLayout == LZConfig.WorldLyricLayout.SINGLE_LINE;
         String[] var26 = new String[var14];
         float[] var27 = new float[var14];
         float[] var28 = new float[var14];
         long var29 = Math.max(120L, (long)(var17 * 0.8));

         for (int var13 = 0; var13 < var14; var13++) {
            Lyrics.Word var32 = var1.words.get(var13);
            String var31;
            var26[var13] = var31 = Lyrics.show(var32.text);
            this.wordTexts[var13] = Fonts.text(var31, var19);
            float var12;
            var27[var13] = var12 = var21 != null ? Fonts.unitWidth(var31, var19, var21) : Math.max(0.5F, var31.length() * 0.55F);
            this.wordRawW[var13] = var12 * this.fontH;
            this.revealAt[var13] = var14 <= 1 ? this.lineStart : this.lineStart + var29 * var13 / var14;
         }

         if (var25) {
            float var48 = 16.0F / this.fontH;
            float var55 = 0.0F;

            for (int var33 = 0; var33 < var14; var33++) {
               var55 += this.wordRawW[var33] * var48;
               if (var33 > 0) {
                  var55 += var22 * 16.0F;
               }
            }

            float var58 = var55 > 240.0F ? Math.max(0.32F, 240.0F / var55) : 1.0F;
            float var45 = 0.0F;

            for (int var34 = 0; var34 < var14; var34++) {
               this.wordScale[var34] = var58;
               var28[var34] = var27[var34] * var58 * this.em;
               var45 += var28[var34];
               if (var34 > 0) {
                  var45 += var23 * var58;
               }
            }

            float var62 = -var45 * 0.5F;

            for (int var11 = 0; var11 < var14; var11++) {
               float var35 = var62 + var28[var11] * 0.5F;
               this.wordX[var11] = var24 ? -var35 : var35;
               this.wordY[var11] = 0.0F;
               var62 += var28[var11] + var23 * var58;
            }
         } else {
            for (int var47 = 0; var47 < var14; var47++) {
               float var49;
               this.wordScale[var47] = var49 = var47 == 0 ? 1.9F : 1.0F;
               var28[var47] = var27[var47] * var49 * this.em;
            }

            if (var14 == 1) {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.0F;
            } else {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.62F * this.em;
               float var56 = 7.6F * this.em;
               ArrayList var59 = new ArrayList(2);
               int var63 = 1;
               float var46 = 0.0F;

               for (int var50 = 1; var50 < var14; var50++) {
                  float var65 = var28[var50] + (var50 > var63 ? var23 : 0.0F);
                  if (var50 > var63 && var46 + var65 > var56) {
                     var59.add(new int[]{var63, var50});
                     var63 = var50;
                     var46 = var28[var50];
                  } else {
                     var46 += var65;
                  }
               }

               var59.add(new int[]{var63, var14});
               int var51 = var59.size();

               for (int var43 = 0; var43 < var51; var43++) {
                  int[] var66 = (int[])var59.get(var43);
                  int var36 = var66[0];
                  int var37 = var66[1];
                  float var38 = 0.0F;

                  for (int var39 = var36; var39 < var37; var39++) {
                     var38 += var28[var39] + (var39 > var36 ? var23 : 0.0F);
                  }

                  float var71 = -var38 * 0.5F;
                  float var40 = var51 == 1 ? -0.62F * this.em : (-0.5F - var43 * 0.96F) * this.em;

                  for (int var41 = var36; var41 < var37; var41++) {
                     float var42 = var71 + var28[var41] * 0.5F;
                     this.wordX[var41] = var24 ? -var42 : var42;
                     this.wordY[var41] = var40;
                     var71 += var28[var41] + var23;
                  }
               }
            }
         }

         if (var24) {
            this.charCount = var14;
            this.charTexts = new MutableComponent[var14];
            this.charWordIdx = new int[var14];
            this.charRelX = new float[var14];
            this.charRevealAt = new long[var14];

            for (int var52 = 0; var52 < var14; var52++) {
               this.charTexts[var52] = this.wordTexts[var52];
               this.charWordIdx[var52] = var52;
               this.charRelX[var52] = 0.0F;
               this.charRevealAt[var52] = this.revealAt[var52];
            }
         } else {
            int var57 = 0;

            for (int var53 = 0; var53 < var14; var53++) {
               String var60 = var26[var53];
               var57 += var60.isEmpty() ? 0 : var60.codePointCount(0, var60.length());
            }

            this.charCount = var57;
            this.charTexts = new MutableComponent[var57];
            this.charWordIdx = new int[var57];
            this.charRelX = new float[var57];
            this.charRevealAt = new long[var57];
            int var54 = 0;

            for (int var61 = 0; var61 < var14; var61++) {
               String var64 = var26[var61];
               int var67 = 0;

               while (var67 < var64.length()) {
                  int var44 = var64.codePointAt(var67);
                  int var68 = var67 + Character.charCount(var44);
                  String var69 = var64.substring(var67, var68);
                  float var70 = var67 == 0
                     ? 0.0F
                     : (var21 != null ? Fonts.unitWidth(var64.substring(0, var67), var19, var21) * this.fontH : var67 * 0.55F * this.fontH);
                  this.charTexts[var54] = Fonts.text(var69, var19);
                  this.charWordIdx[var54] = var61;
                  this.charRelX[var54] = var70;
                  this.charRevealAt[var54] = this.revealAt[var61];
                  var54++;
                  var67 = var68;
               }
            }
         }
      }
   }
}
