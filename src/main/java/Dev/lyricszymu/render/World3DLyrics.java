package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4597.class_4598;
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

   private World3DLyrics() {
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
      MediaManager var0 = MediaManager.get();
      LZConfig var1 = ConfigManager.get();
      Lyrics var2 = var0.lyrics();
      long var3 = var0.position();
      if (var0.songSeq() != lastSongSeq) {
         lastSongSeq = var0.songSeq();
         activeLines.clear();
         lastSpawnKey = Long.MIN_VALUE;
         lastPosMs = -1L;
      }

      boolean var5 = var0.isPlaybackReady();
      pauseFade = Anim.approach(pauseFade, var5 ? 1.0F : 0.0F, var5 ? 4.0F : 1.1F);
      boolean var6 = var2 == null || var2.lines.isEmpty();
      boolean var7 = var1.musicNotes && (!var6 || var0.lyricsState() == MediaManager.LyricsState.NOT_FOUND);
      if (var0.hasPlaybackStarted() && var3 >= 0L && (!var6 || var7)) {
         if (lastPosMs >= 0L && var3 < lastPosMs - 1500L) {
            activeLines.clear();
            lastSpawnKey = Long.MIN_VALUE;
         }

         lastPosMs = var3;
         float var8 = Math.max(0.3F, var1.animSpeed);
         boolean var9 = var1.world3dExitMode == LZConfig.WorldLyricExitMode.CASCADE_FALL;
         long var10 = var9 ? 0L : 280L;

         for (int var12 = activeLines.size() - 1; var12 >= 0; var12--) {
            World3DLyrics.SpatialLine var13 = activeLines.get(var12);
            if (var13.exitAt < 0L && var3 > var13.lineEnd + var10) {
               var13.exitAt = var3;
            }
         }

         Iterator var20 = activeLines.iterator();

         while (var20.hasNext()) {
            World3DLyrics.SpatialLine var21 = (World3DLyrics.SpatialLine)var20.next();
            float var14 = exitDurationMs(var21, var1, var8);
            if (var21.exitAt >= 0L && (float)var3 > (float)var21.exitAt + var14 + 30.0F) {
               var20.remove();
            }
         }

         Lyrics.Line var22 = var6 ? null : var2.lastStartedBefore(var3);
         if (var7 && var5 && isQuiet(var2, var22, var3)) {
            var22 = getNoteLine(var3);
         }

         if (var22 != null && (float)var3 < (float)var22.end + 650.0F && var3 - var22.start < 6000L && !var22.words.isEmpty()) {
            long var23 = var22.index >= 0 ? var22.index : -1000000L - var22.start;
            if (var23 != lastSpawnKey) {
               for (World3DLyrics.SpatialLine var17 : activeLines) {
                  if (var17.exitAt < 0L) {
                     var17.exitAt = var3;
                  }
               }

               if (var9 && !activeLines.isEmpty() && var3 - var22.start < 450L) {
                  boolean var24 = false;

                  for (World3DLyrics.SpatialLine var18 : activeLines) {
                     float var19 = exitDurationMs(var18, var1, var8);
                     if ((float)var3 < (float)var18.exitAt + var19 * 0.9F) {
                        var24 = true;
                        break;
                     }
                  }

                  if (var24) {
                     return;
                  }
               }

               while (activeLines.size() >= 2) {
                  activeLines.remove(0);
               }

               World3DLyrics.SpatialLine var25 = createSpatialLine(var22, var1, var0.songSeq());
               if (var25 != null) {
                  activeLines.add(var25);
               }

               lastSpawnKey = var23;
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

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      LZConfig var2 = ConfigManager.get();
      if (var2.enabled && var2.lyricsShown() && !Hud.hideForScreenshot && !activeLines.isEmpty() && !(pauseFade < 0.01F)) {
         class_310 var3 = class_310.method_1551();
         if (var3.field_1687 != null && var3.field_1724 != null) {
            if (var1 == null) {
               var1 = var3.method_22940().method_23000();
            }

            class_4184 var4 = var3.field_1773.method_19418();
            class_243 var5 = var4.method_71156();
            class_327 var6 = var3.field_1772;
            if (var6 != null) {
               long var7 = MediaManager.get().position();
               double var9 = System.nanoTime() / 1000000L / 1000.0;
               float var11 = Math.max(0.3F, var2.animSpeed);
               float var12 = pauseFade * Hud.focusA * var2.textOpacity;
               if (!(var12 < 0.02F)) {
                  LZConfig.WorldLyricColorMode var13 = var2.world3dColorMode != null ? var2.world3dColorMode : LZConfig.WorldLyricColorMode.THEME_SYNC;
                  LZConfig.WorldLyricExitMode var14 = var2.world3dExitMode != null ? var2.world3dExitMode : LZConfig.WorldLyricExitMode.DEFAULT_FADE;
                  int var15 = resolveAccentColor(var2, Themes.current());
                  if (var2.beatGlow && Hud.beat > 0.01F) {
                     var15 = Col.brighten(var15, Math.min(0.35F, Hud.beat * 0.25F));
                  }

                  int var16 = var2.world3dNeonColor != null ? var2.world3dNeonColor.argb : -16715521;
                  if (var2.beatGlow && Hud.beat > 0.01F) {
                     var16 = Col.brighten(var16, Math.min(0.3F, Hud.beat * 0.22F));
                  }

                  Matrix4f var17 = var0.method_23760().method_23761();
                  int var18 = activeLines.size();

                  for (int var19 = 0; var19 < var18; var19++) {
                     World3DLyrics.SpatialLine var22 = activeLines.get(var19);
                     float var23 = 1.0F;
                     float var24 = 0.0F;
                     float var25 = 1.0F;
                     if (var22.exitAt >= 0L && var14 == LZConfig.WorldLyricExitMode.DEFAULT_FADE) {
                        float var26 = 300.0F / var11;
                        float var27 = Anim.progress(var7, var22.exitAt, (float)var22.exitAt + var26);
                        if (var27 >= 1.0F) {
                           continue;
                        }

                        var23 = 1.0F - Anim.easeInOut(var27);
                        var24 = 0.22F * var22.em * Anim.easeOutCubic(var27);
                        var25 = 1.0F - 0.14F * Anim.easeInCubic(var27);
                     }

                     float var57 = var12 * var23;
                     if (!(var57 < 0.02F)) {
                        double var58 = var5.field_1352 - var22.ax;
                        double var29 = var5.field_1351 - var22.ay;
                        double var31 = var5.field_1350 - var22.az;
                        float var20;
                        float var21;
                        if (var2.world3dFollowCamera) {
                           double var33 = Math.sqrt(var58 * var58 + var31 * var31);
                           var21 = var33 < 1.0E-4 ? var22.fixedYaw : (float)Math.atan2(var58, var31);
                           var20 = var33 < 1.0E-4 ? 0.0F : (float)Math.atan2(-var29, var33);
                           if (var20 > 0.85F) {
                              var20 = 0.85F;
                           } else if (var20 < -0.85F) {
                              var20 = -0.85F;
                           }
                        } else {
                           double var59 = Math.sin(var22.fixedYaw) * var58 + Math.cos(var22.fixedYaw) * var31;
                           var21 = var59 < 0.0 ? var22.fixedYaw + (float) Math.PI : var22.fixedYaw;
                           var20 = var22.fixedPitch;
                        }

                        BILLBOARD_Q.rotationYXZ(var21, var20, 0.0F);
                        LINE_MAT.set(var17);
                        LINE_MAT.translate(
                           (float)(var22.ax - var5.field_1352), (float)(var22.ay - var5.field_1351) + var24, (float)(var22.az - var5.field_1350)
                        );
                        LINE_MAT.rotate(BILLBOARD_Q);
                        int var60 = var22.charCount;
                        float var34 = var22.popDurationMs / var11;
                        float var35 = cascadeStaggerMs(var60, var11);
                        float var36 = cascadeFallMs(var11);
                        float var37 = var22.exitAt >= 0L ? (float)(var7 - var22.exitAt) : 0.0F;

                        for (int var38 = 0; var38 < var60; var38++) {
                           int var39 = var22.charWordIdx[var38];
                           float var40 = Anim.progress(var7, var22.charRevealAt[var38], (float)var22.charRevealAt[var38] + var34);
                           if (!(var40 <= 0.0F)) {
                              float var41 = 1.0F;
                              float var42 = 0.0F;
                              float var43 = 1.0F;
                              if (var22.exitAt >= 0L && var14 == LZConfig.WorldLyricExitMode.CASCADE_FALL) {
                                 float var44 = Anim.clamp01((var37 - var38 * var35) / var36);
                                 if (var44 >= 1.0F) {
                                    continue;
                                 }

                                 var41 = 1.0F - Anim.easeInCubic(var44);
                                 var42 = -1.15F * var22.em * (var44 * var44);
                                 var43 = 1.0F - 0.12F * var44;
                              }

                              float var61 = var57 * Anim.easeOutCubic(var40) * var41;
                              if (!(var61 < 0.02F)) {
                                 float var45 = (0.42F + 0.58F * Anim.easeOutBack(var40)) * var25 * var43;
                                 float var46 = var22.em * var22.wordScale[var39] * var45 / var22.fontH;
                                 if (!(var46 <= 1.0E-5F)) {
                                    WORD_MAT.set(LINE_MAT);
                                    WORD_MAT.translate(var22.wordX[var39], var22.wordY[var39] + var42, 0.0F);
                                    WORD_MAT.scale(var46, -var46, var46);
                                    float var47 = -var22.wordRawW[var39] * 0.5F + var22.charRelX[var38];
                                    float var48 = -var22.fontH * 0.5F + var22.fontH * var22.yShift;
                                    float var49 = var22.fontH * 0.068F;
                                    class_5250 var50 = var22.charTexts[var38];
                                    int var51 = Col.alpha(-15726568, var61 * 0.85F);
                                    if (var51 >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.18F);
                                       var6.method_27522(
                                          var50,
                                          var47 + var49 * 1.15F,
                                          var48 + var49 * 1.25F,
                                          var51,
                                          false,
                                          DRAW_MAT,
                                          (class_4597)var1,
                                          class_6415.field_33993,
                                          0,
                                          15728880
                                       );
                                    }

                                    if (var13 == LZConfig.WorldLyricColorMode.RAINBOW) {
                                       float var52 = (float)((var9 * 0.42 - var38 * 0.055) % 1.0);
                                       if (var52 < 0.0F) {
                                          var52++;
                                       }

                                       int var53 = Col.hsv(var52, 0.88F, 1.0F);
                                       int var54 = Col.alpha(var53, var61 * 0.55F);
                                       if (var54 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var6.method_27522(
                                             var50,
                                             var47 - var49 * 0.45F,
                                             var48 - var49 * 0.45F,
                                             var54,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var55 = Col.alpha(var53, var61);
                                       if (var55 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var6.method_27522(var50, var47, var48, var55, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else if (var13 == LZConfig.WorldLyricColorMode.NEON_BLINK) {
                                       float var62 = neonBlinkMultiplier(var9, var38);
                                       int var65 = Col.alpha(var16, var61 * 0.42F * var62);
                                       if (var65 >>> 24 >= 20) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var6.method_27522(
                                             var50,
                                             var47 - var49 * 0.65F,
                                             var48 - var49 * 0.65F,
                                             var65,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var6.method_27522(
                                             var50,
                                             var47 + var49 * 0.65F,
                                             var48 + var49 * 0.65F,
                                             var65,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var68 = Col.lerp(var16, -1, 0.45F * var62);
                                       int var70 = Col.alpha(var68, var61 * (0.28F + 0.72F * var62));
                                       if (var70 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var6.method_27522(var50, var47, var48, var70, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else if (var13 == LZConfig.WorldLyricColorMode.NEON_PULSE) {
                                       float var63 = 0.5F + 0.5F * (float)Math.sin(var9 * 2.8 - var38 * 0.08);
                                       float var66 = 0.45F + 0.55F * var63;
                                       int var69 = Col.alpha(var16, var61 * 0.46F * var66);
                                       if (var69 >>> 24 >= 20) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var6.method_27522(
                                             var50,
                                             var47 - var49 * 0.6F,
                                             var48 - var49 * 0.6F,
                                             var69,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var6.method_27522(
                                             var50,
                                             var47 + var49 * 0.6F,
                                             var48 + var49 * 0.6F,
                                             var69,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var71 = Col.lerp(var16, -1, 0.38F * var63);
                                       int var56 = Col.alpha(var71, var61 * var66);
                                       if (var56 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var6.method_27522(var50, var47, var48, var56, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else {
                                       int var64 = Col.alpha(var15, var61 * 0.88F);
                                       if (var64 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var6.method_27522(
                                             var50,
                                             var47 - var49 * 0.55F,
                                             var48 - var49 * 0.55F,
                                             var64,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var6.method_27522(
                                             var50,
                                             var47 + var49 * 0.7F,
                                             var48 + var49 * 0.75F,
                                             var64,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var67 = Col.alpha(-1, var61);
                                       if (var67 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var6.method_27522(var50, var47, var48, var67, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var1 instanceof class_4598) {
                     ((class_4598)var1).method_22993();
                  }
               }
            }
         }
      }
   }

   static World3DLyrics.SpatialLine createSpatialLine(Lyrics.Line var0, LZConfig var1, long var2) {
      class_310 var6 = class_310.method_1551();
      double var7 = Proj.cx;
      double var9 = Proj.cy - 1.62;
      double var11 = Proj.cz;
      if (var6 != null && var6.field_1724 != null) {
         class_243 var13 = var6.field_1724.method_30950(1.0F);
         var7 = var13.field_1352;
         var9 = var13.field_1351;
         var11 = var13.field_1350;
      }

      long var43 = var0.index * 7919L + var2 * 104729L;
      float var15 = Anim.hash01(var43 * 31L + 7L);
      float var16 = Anim.hash01(var43 * 31L + 13L);
      float var17 = Anim.hash01(var43 * 31L + 29L);
      double var18 = 3.5 + var15 * 1.5;
      if (var1.lyricsDistance != 1.0F) {
         double var20 = var18 * Math.max(0.75F, Math.min(1.35F, var1.lyricsDistance));
         var18 = Math.max(3.5, Math.min(5.0, var20));
      }

      float var44 = Proj.yaw;
      double var21 = Math.toRadians(var44);
      double var23 = -Math.sin(var21);
      double var25 = Math.cos(var21);
      double var27 = -var25;
      double var29 = var23;
      double var31 = var1.randomPosition ? (var17 - 0.5) * 0.55 : 0.0;
      double var33 = var9 + 1.85 + var16 * 0.6;
      double var4;
      if (var6 != null
         && var6.field_1687 != null
         && var6.field_1724 != null
         && (var4 = rayClearance(var6, var7, var33, var11, var23, var25, var18 + 0.5)) < var18 + 0.25) {
         var18 = Math.max(2.0, var4 - 0.45);
      }

      var4 = var7 + var23 * var18 + var27 * var31;
      double var35 = var11 + var25 * var18 + var29 * var31;
      double var37 = var7 - var4;
      double var39 = var11 - var35;
      float var41 = Math.abs(var37) < 1.0E-4 && Math.abs(var39) < 1.0E-4 ? (float)(var21 + Math.PI) : (float)Math.atan2(var37, var39);
      return new World3DLyrics.SpatialLine(var0, var1, var4, var33, var35, var41, 0.0F);
   }

   private static double rayClearance(class_310 var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      try {
         class_243 var13 = new class_243(var1, var3, var5);
         class_243 var14 = new class_243(var1 + var7 * var11, var3, var5 + var9 * var11);
         class_3965 var15 = var0.field_1687.method_17742(new class_3959(var13, var14, class_3960.field_23142, class_242.field_1348, var0.field_1724));
         if (var15 != null && var15.method_17783() == class_240.field_1332) {
            return var15.method_17784().method_1022(var13);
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
      }

      float[] var7 = Col.toHsv(var2);
      if (var7[1] < 0.2F) {
         return -37177;
      }

      if (var7[2] < 0.7F) {
         var2 = Col.brighten(var2, 0.4F);
      }

      return var2 | 0xFF000000;
   }

   private static boolean isQuiet(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var1 != null && var1.index >= 0 && var2 <= var1.end + 1200L) {
         return false;
      }

      if (var0 != null) {
         for (Lyrics.Line var5 : var0.lines) {
            if (var5.start > var2) {
               return var5.start - var2 > 2600L;
            }
         }
      }

      return true;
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
      final class_5250[] wordTexts;
      final float[] wordRawW;
      final float[] wordScale;
      final float[] wordX;
      final float[] wordY;
      final long[] revealAt;
      final int charCount;
      final class_5250[] charTexts;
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
         long var11 = var1.end > var1.start ? var1.end : var1.guessedEnd();
         this.lineEnd = Math.max(this.lineStart + 260L, var11);
         long var13 = Math.max(260L, this.lineEnd - this.lineStart);
         this.popDurationMs = Math.max(75.0F, Math.min(200.0F, (float)var13 * 0.36F));
         String var15 = var1.index < 0 ? "minecraft" : var2.font;
         this.fontH = Math.max(1.0F, Fonts.height(var15));
         this.yShift = Fonts.yShift(var15, var2.allCaps);
         this.em = 0.25F * Math.max(0.4F, Math.min(2.5F, var2.lyricsScale));
         int var16 = var1.words.size();
         this.wordCount = var16;
         this.wordTexts = new class_5250[var16];
         this.wordRawW = new float[var16];
         this.wordScale = new float[var16];
         this.wordX = new float[var16];
         this.wordY = new float[var16];
         this.revealAt = new long[var16];
         class_310 var17 = class_310.method_1551();
         class_327 var18 = var17 != null ? var17.field_1772 : null;
         float var19 = Math.max(0.24F, var18 != null ? Fonts.unitWidth(" ", var15, var18) : 0.32F);
         float var20 = var19 * this.em;
         boolean var21 = Fonts.isRtl(var1.text);
         boolean var22 = var2.world3dLayout == LZConfig.WorldLyricLayout.SINGLE_LINE;
         String[] var23 = new String[var16];
         float[] var24 = new float[var16];
         float[] var25 = new float[var16];
         long var26 = Math.max(120L, (long)(var13 * 0.8));

         for (int var28 = 0; var28 < var16; var28++) {
            Lyrics.Word var29 = var1.words.get(var28);
            String var30 = Lyrics.show(var29.text);
            var23[var28] = var30;
            this.wordTexts[var28] = Fonts.text(var30, var15);
            float var31 = var18 != null ? Fonts.unitWidth(var30, var15, var18) : Math.max(0.5F, var30.length() * 0.55F);
            var24[var28] = var31;
            this.wordRawW[var28] = var31 * this.fontH;
            this.revealAt[var28] = var16 <= 1 ? this.lineStart : this.lineStart + var26 * var28 / var16;
         }

         if (var22) {
            float var42 = 16.0F / this.fontH;
            float var47 = 0.0F;

            for (int var52 = 0; var52 < var16; var52++) {
               var47 += this.wordRawW[var52] * var42;
               if (var52 > 0) {
                  var47 += var19 * 16.0F;
               }
            }

            float var53 = var47 > 240.0F ? Math.max(0.32F, 240.0F / var47) : 1.0F;
            float var57 = 0.0F;

            for (int var32 = 0; var32 < var16; var32++) {
               this.wordScale[var32] = var53;
               var25[var32] = var24[var32] * var53 * this.em;
               var57 += var25[var32];
               if (var32 > 0) {
                  var57 += var20 * var53;
               }
            }

            float var60 = -var57 * 0.5F;

            for (int var33 = 0; var33 < var16; var33++) {
               float var34 = var60 + var25[var33] * 0.5F;
               this.wordX[var33] = var21 ? -var34 : var34;
               this.wordY[var33] = 0.0F;
               var60 += var25[var33] + var20 * var53;
            }
         } else {
            for (int var43 = 0; var43 < var16; var43++) {
               float var48 = var43 == 0 ? 1.9F : 1.0F;
               this.wordScale[var43] = var48;
               var25[var43] = var24[var43] * var48 * this.em;
            }

            if (var16 == 1) {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.0F;
            } else {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.62F * this.em;
               float var44 = 7.6F * this.em;
               ArrayList var49 = new ArrayList(2);
               int var54 = 1;
               float var58 = 0.0F;

               for (int var61 = 1; var61 < var16; var61++) {
                  float var64 = var25[var61] + (var61 > var54 ? var20 : 0.0F);
                  if (var61 > var54 && var58 + var64 > var44) {
                     var49.add(new int[]{var54, var61});
                     var54 = var61;
                     var58 = var25[var61];
                  } else {
                     var58 += var64;
                  }
               }

               var49.add(new int[]{var54, var16});
               int var62 = var49.size();

               for (int var65 = 0; var65 < var62; var65++) {
                  int[] var67 = (int[])var49.get(var65);
                  int var35 = var67[0];
                  int var36 = var67[1];
                  float var37 = 0.0F;

                  for (int var38 = var35; var38 < var36; var38++) {
                     var37 += var25[var38] + (var38 > var35 ? var20 : 0.0F);
                  }

                  float var71 = -var37 * 0.5F;
                  float var39 = var62 == 1 ? -0.62F * this.em : (-0.5F - var65 * 0.96F) * this.em;

                  for (int var40 = var35; var40 < var36; var40++) {
                     float var41 = var71 + var25[var40] * 0.5F;
                     this.wordX[var40] = var21 ? -var41 : var41;
                     this.wordY[var40] = var39;
                     var71 += var25[var40] + var20;
                  }
               }
            }
         }

         if (var21) {
            this.charCount = var16;
            this.charTexts = new class_5250[var16];
            this.charWordIdx = new int[var16];
            this.charRelX = new float[var16];
            this.charRevealAt = new long[var16];

            for (int var45 = 0; var45 < var16; var45++) {
               this.charTexts[var45] = this.wordTexts[var45];
               this.charWordIdx[var45] = var45;
               this.charRelX[var45] = 0.0F;
               this.charRevealAt[var45] = this.revealAt[var45];
            }
         } else {
            byte var46 = 0;

            for (int var50 = 0; var50 < var16; var50++) {
               String var55 = var23[var50];
               var46 += var55.isEmpty() ? 0 : var55.codePointCount(0, var55.length());
            }

            this.charCount = var46;
            this.charTexts = new class_5250[var46];
            this.charWordIdx = new int[var46];
            this.charRelX = new float[var46];
            this.charRevealAt = new long[var46];
            int var51 = 0;

            for (int var56 = 0; var56 < var16; var56++) {
               String var59 = var23[var56];
               int var63 = 0;

               while (var63 < var59.length()) {
                  int var66 = var59.codePointAt(var63);
                  int var68 = var63 + Character.charCount(var66);
                  String var69 = var59.substring(var63, var68);
                  float var70 = var63 == 0
                     ? 0.0F
                     : (var18 != null ? Fonts.unitWidth(var59.substring(0, var63), var15, var18) * this.fontH : var63 * 0.55F * this.fontH);
                  this.charTexts[var51] = Fonts.text(var69, var15);
                  this.charWordIdx[var51] = var56;
                  this.charRelX[var51] = var70;
                  this.charRevealAt[var51] = this.revealAt[var56];
                  var51++;
                  var63 = var68;
               }
            }
         }
      }
   }
}
