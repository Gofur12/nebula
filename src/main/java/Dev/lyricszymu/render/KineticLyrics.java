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
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class KineticLyrics {
   private static final int LIGHT = 15728880;
   private static final int MAX_VISIBLE_STACK = 2;
   private static final int MAX_ACTIVE_OBJECTS = 6;
   private static final int MAX_PARTICLES = 42;
   private static final int PERIWINKLE = -4929796;
   private static final int CREAM_GOLD = -137590;
   private static final int PURE_WHITE = -1;
   private static final int TERM_BG = -16446712;
   private static final int TERM_BORDER = -14483576;
   private static final int TERM_PROMPT = -13315175;
   private static final int TERM_GREEN = -14483576;
   private static final int TERM_DIM = -15293622;
   private static final int TERM_ACTIVE = -5770288;
   private static final int TERM_CYAN = -14494738;
   private static final String[] NOTE_ICONS = new String[]{"\u266a", "\u266b", "\u266c", "\u266b", "\u266a"};
   private static final class_5250[] NOTE_TEXTS = new class_5250[]{
      class_2561.method_43470("\u266a"),
      class_2561.method_43470("\u266b"),
      class_2561.method_43470("\u266c"),
      class_2561.method_43470("\u266b"),
      class_2561.method_43470("\u266a")
   };
   private static final class_5250 TERM_PROMPT_TEXT = class_2561.method_43470("> ");
   private static final class_5250 TERM_CURSOR_TEXT = class_2561.method_43470("_");
   private static final class_5250 TERM_LBRACKET_TEXT = class_2561.method_43470("> [");
   private static final class_5250 TERM_RBRACKET_TEXT = class_2561.method_43470("]");
   private static final class_5250 SYM_SPARKLE_TEXT = class_2561.method_43470("\u2726");
   private static final class_5250 SYM_DUST_TEXT = class_2561.method_43470("\u00b7");
   private static final List<KineticLyrics.KineticLine> lines = new ArrayList<>(8);
   private static final KineticLyrics.SparkleParticle[] PARTICLES = new KineticLyrics.SparkleParticle[42];
   private static int particleCursor = 0;
   private static long lastSongSeq = -1L;
   private static long lastSpawnKey = Long.MIN_VALUE;
   private static long lastPosMs = -1L;
   private static long lastTickFrameId = -1L;
   private static long lastParticleEmitMs = 0L;
   private static int lineParityCounter = 0;
   private static float pauseFade = 0.0F;
   private static float noteFade = 0.0F;
   private static boolean worldAnchorInit = false;
   private static double worldAnchorX = 0.0;
   private static double worldAnchorY = 0.0;
   private static double worldAnchorZ = 0.0;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final Matrix4f WORD_MAT = new Matrix4f();
   private static final Matrix4f DRAW_MAT = new Matrix4f();

   private KineticLyrics() {
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0 != null && (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP)) {
         clear();
      }
   }

   public static void clear() {
      lines.clear();
      lastSpawnKey = Long.MIN_VALUE;
      lastPosMs = -1L;
      noteFade = 0.0F;
      worldAnchorInit = false;

      for (int var0 = 0; var0 < 42; var0++) {
         PARTICLES[var0].active = false;
      }
   }

   public static void tick() {
      if (lastTickFrameId != Anim.frameId()) {
         lastTickFrameId = Anim.frameId();
         LZConfig var0 = ConfigManager.get();
         MediaManager var1 = MediaManager.get();
         if (var0 != null && var1 != null && var0.enabled && var0.lyricsShown() && var0.lyricsStyle == LZConfig.LyricsStyle.KINETIC) {
            if (var1.songSeq() != lastSongSeq) {
               lastSongSeq = var1.songSeq();
               clear();
            }

            boolean var2 = var1.isPlaying() && var1.hasPlaybackStarted();
            boolean var3 = var1.isPlaybackReady();
            long var4 = var1.position();
            Lyrics var6 = var1.lyrics();
            pauseFade = Anim.approach(pauseFade, var3 ? 1.0F : 0.0F, var3 ? 4.5F : 2.0F);
            if (var1.hasPlaybackStarted() && var4 >= 0L) {
               if (lastPosMs >= 0L && var4 < lastPosMs - 1500L) {
                  lines.clear();
                  lastSpawnKey = Long.MIN_VALUE;
               }

               lastPosMs = var4;
               float var7 = Math.max(0.35F, var0.animSpeed);
               float var8 = Anim.dt();
               boolean var9 = var6 != null && !var6.lines.isEmpty();
               Lyrics.Line var10 = var9 ? var6.lastStartedBefore(var4) : null;
               boolean var11 = var2 && isQuiet(var6, var10, var4);
               if (var0.kineticDimension == LZConfig.KineticDimension.MODE_3D) {
                  updateWorldAnchor(var0, var8);
               }

               for (int var12 = 0; var12 < lines.size(); var12++) {
                  KineticLyrics.KineticLine var13 = lines.get(var12);
                  if (!var13.exiting && (!var2 || var11 || var4 > var13.lineEndMs + 420L)) {
                     var13.startExit();
                  }
               }

               if (var2 && !var11 && var10 != null && var4 <= var10.end + 350L && var4 - var10.start < 7500L) {
                  long var33 = var10.index;
                  if (var33 != lastSpawnKey) {
                     int var14 = 0;

                     for (int var15 = 0; var15 < lines.size(); var15++) {
                        if (!lines.get(var15).exiting) {
                           var14++;
                        }
                     }

                     while (var14 >= 2) {
                        boolean var38 = false;

                        for (int var16 = 0; var16 < lines.size(); var16++) {
                           KineticLyrics.KineticLine var17 = lines.get(var16);
                           if (!var17.exiting) {
                              var17.startExit();
                              var14--;
                              var38 = true;
                              break;
                           }
                        }

                        if (!var38) {
                           break;
                        }
                     }

                     while (lines.size() >= 6) {
                        lines.remove(0);
                     }

                     KineticLyrics.KineticLine var39 = createKineticLine(var10, lineParityCounter++, var4);
                     if (var39 != null) {
                        lines.add(var39);
                     }

                     lastSpawnKey = var33;
                  }
               }

               int var34 = 0;

               for (int var35 = 0; var35 < lines.size(); var35++) {
                  if (!lines.get(var35).exiting) {
                     var34++;
                  }
               }

               int var36 = 0;
               class_310 var37 = class_310.method_1551();
               int var40 = var37 != null && var37.method_22683() != null ? var37.method_22683().method_4486() : 420;
               boolean var41 = var0.kineticDimension == LZConfig.KineticDimension.MODE_3D;
               float var42 = var41 ? 185.0F : var40 * 0.84F;
               float var18 = clamp(var0.lyricsScale, 0.55F, 2.25F) * 1.32F;
               float var19 = 11.5F * var18;
               LZConfig.KineticColorMode var20 = resolveColorMode(var0);
               int var21 = resolveNeonArgb(var0);
               Iterator var22 = lines.iterator();

               while (var22.hasNext()) {
                  KineticLyrics.KineticLine var23 = (KineticLyrics.KineticLine)var22.next();
                  if (!var23.exiting) {
                     float var24;
                     float var25;
                     float var26;
                     if (var34 <= 1) {
                        var24 = 0.0F;
                        var25 = 1.0F;
                        var26 = 1.0F;
                     } else if (var36 == 0) {
                        var24 = -var19;
                        var25 = 0.92F;
                        var26 = 0.86F;
                     } else {
                        var24 = var19;
                        var25 = 1.0F;
                        var26 = 1.0F;
                     }

                     var23.yOffset = Anim.approach(var23.yOffset, var24, 10.5F);
                     var23.slotScale = Anim.approach(var23.slotScale, var25, 10.5F);
                     var23.slotAlpha = Anim.approach(var23.slotAlpha, var26, 10.5F);
                     var36++;
                  } else {
                     var23.exitAge += var8 * var7;
                  }

                  float var44 = Math.min(1.0F, var42 / Math.max(1.0F, var23.totalWidth * var18 * var23.slotScale));
                  float var46 = var18 * var23.slotScale * var44;
                  float var47 = var23.yOffset;
                  boolean var27 = false;

                  for (int var28 = 0; var28 < var23.words.length; var28++) {
                     KineticLyrics.KineticWord var29 = var23.words[var28];
                     if (!var23.exiting && !var29.revealed && var4 >= var29.revealMs) {
                        var29.revealed = true;
                        var29.revealAge = 0.0F;
                        float var30 = (var29.baseX + var29.width * 0.5F) * var46;
                        float var31 = var47;
                        spawnSparkleBurst(var30, var31, var23.parity, 1, var20, var21);
                     } else if (var29.revealed) {
                        var29.revealAge += var8 * var7;
                     }

                     if (var23.exiting) {
                        float var54 = var28 * 0.036F;
                        float var56 = Anim.clamp01((var23.exitAge - var54) / 0.58F);
                        if (!var29.scatterSpawned && var23.exitAge >= var54) {
                           var29.scatterSpawned = true;
                           if ((var28 & 1) == 0) {
                              float var32 = (var29.baseX + var29.width * 0.5F) * var46;
                              spawnDustParticle(var32, var47, var23.parity, var20, var21);
                           }
                        }

                        if (var56 < 1.0F) {
                           var27 = true;
                        }
                     } else {
                        var27 = true;
                     }
                  }

                  if (var23.exiting && !var27) {
                     var22.remove();
                  }
               }

               boolean var43 = var2 && var11 && var34 == 0 && (var0.musicNotes || !var9);
               noteFade = Anim.approach(noteFade, var43 ? 1.0F : 0.0F, var43 ? 3.5F : 5.5F);
               long var45 = System.currentTimeMillis();
               if (var45 - lastParticleEmitMs >= 145L && (pauseFade > 0.1F || noteFade > 0.1F)) {
                  if (!lines.isEmpty()) {
                     KineticLyrics.KineticLine var48 = lines.get(lines.size() - 1);
                     if (!var48.exiting && var48.words.length > 0) {
                        lastParticleEmitMs = var45;
                        int var50 = Math.min(var48.words.length - 1, (int)(Math.random() * var48.words.length));
                        KineticLyrics.KineticWord var52 = var48.words[var50];
                        if (var52.revealed) {
                           float var53 = Math.min(1.0F, var42 / Math.max(1.0F, var48.totalWidth * var18 * var48.slotScale));
                           float var55 = var18 * var48.slotScale * var53;
                           float var57 = (var52.baseX + (float)Math.random() * var52.width) * var55;
                           float var58 = var48.yOffset + ((float)Math.random() - 0.5F) * 10.0F;
                           spawnAmbientSparkle(var57, var58, var48.parity, var20, var21);
                        }
                     }
                  } else if (noteFade > 0.35F) {
                     lastParticleEmitMs = var45;
                     float var49 = ((float)Math.random() - 0.5F) * (76.0F * var18);
                     float var51 = ((float)Math.random() - 0.5F) * 12.0F;
                     spawnAmbientSparkle(var49, var51, 0, var20, var21);
                  }
               }

               updateParticles(var8);
            } else {
               lines.clear();
               noteFade = Anim.approach(noteFade, 0.0F, 4.0F);
               updateParticles(Anim.dt());
            }
         } else {
            lines.clear();
            noteFade = 0.0F;
            worldAnchorInit = false;
         }
      }
   }

   private static void updateWorldAnchor(LZConfig var0, float var1) {
      double var2 = clamp(3.6F * var0.lyricsDistance, 2.5F, 6.0F);
      double[] var4 = Proj.dir(Proj.yaw, Proj.pitch * 0.55F);
      double var5 = Proj.cx + var4[0] * var2;
      double var7 = Proj.cy + 0.25 + var0.floatHeight * 0.35F + var4[1] * var2;
      double var9 = Proj.cz + var4[2] * var2;
      if (!worldAnchorInit) {
         worldAnchorX = var5;
         worldAnchorY = var7;
         worldAnchorZ = var9;
         worldAnchorInit = true;
      } else {
         double var11 = var5 - worldAnchorX;
         double var13 = var7 - worldAnchorY;
         double var15 = var9 - worldAnchorZ;
         if (var11 * var11 + var13 * var13 + var15 * var15 > 144.0) {
            worldAnchorX = var5;
            worldAnchorY = var7;
            worldAnchorZ = var9;
         } else {
            float var17 = 1.0F - (float)Math.exp(-8.5F * var1);
            worldAnchorX += var11 * var17;
            worldAnchorY += var13 * var17;
            worldAnchorZ += var15 * var17;
         }
      }
   }

   public static void render(class_332 var0) {
      if (var0 != null) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1724 != null && var1.field_1687 != null && var1.field_1772 != null) {
            if (var1.field_1690 == null || !var1.field_1690.field_1842) {
               LZConfig var2 = ConfigManager.get();
               if (var2 != null
                  && var2.enabled
                  && var2.lyricsShown()
                  && var2.lyricsStyle == LZConfig.LyricsStyle.KINETIC
                  && var2.kineticDimension != LZConfig.KineticDimension.MODE_3D
                  && !Hud.hideForScreenshot) {
                  if (lastTickFrameId != Anim.frameId()) {
                     tick();
                  }

                  float var3 = pauseFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
                  if (!(var3 < 0.02F) || !(noteFade < 0.02F)) {
                     int var4 = var0.method_51421();
                     int var5 = var0.method_51443();
                     if (var4 > 0 && var5 > 0) {
                        class_327 var6 = var1.field_1772;
                        float var7 = var4 * 0.5F;
                        float var8 = var5 * 0.28F;
                        float var9 = clamp(var2.lyricsScale, 0.55F, 2.25F) * 1.32F;
                        double var10 = Anim.seconds();
                        long var12 = MediaManager.get().position();
                        LZConfig.KineticColorMode var14 = resolveColorMode(var2);
                        int var15 = resolveNeonArgb(var2);
                        Matrix3x2fStack var16 = var0.method_51448();
                        renderParticles2D(var0, var16, var7, var8, clamp(var2.textOpacity, 0.1F, 1.0F));
                        if (noteFade > 0.02F) {
                           renderInstrumentalNotes2D(var0, var6, var16, var7, var8, var9, var10, noteFade * clamp(var2.textOpacity, 0.1F, 1.0F), var14, var15);
                        }

                        if (!lines.isEmpty() && !(var3 < 0.02F)) {
                           boolean var17 = var10 * 2.2 % 1.0 < 0.55;
                           int var18 = 0;

                           for (int var19 = 0; var19 < lines.size(); var19++) {
                              if (!lines.get(var19).exiting) {
                                 var18++;
                              }
                           }

                           for (int var57 = 0; var57 < lines.size(); var57++) {
                              KineticLyrics.KineticLine var20 = lines.get(var57);
                              float var21 = var3 * var20.slotAlpha;
                              if (!(var21 < 0.02F)) {
                                 float var22 = Math.min(1.0F, var4 * 0.84F / Math.max(1.0F, var20.totalWidth * var9 * var20.slotScale));
                                 float var23 = var9 * var20.slotScale * var22;
                                 float var24 = var8 + var20.yOffset;
                                 int var25 = var20.words.length;
                                 if (var14 == LZConfig.KineticColorMode.TERMINAL) {
                                    float var26 = var21 * (var20.exiting ? Anim.clamp01(1.0F - var20.exitAge / 0.45F) : 1.0F);
                                    int var27 = (int)(var26 * 188.0F);
                                    int var28 = (int)(var26 * 115.0F);
                                    if (var27 >= 6) {
                                       float var29 = 12.0F * var23;
                                       float var30 = 5.5F * var23;
                                       float var31 = var20.totalWidth * 0.5F * var23 + var29;
                                       int var32 = Math.round(var7 - var31 - 6.0F * var23);
                                       int var33 = Math.round(var7 + var31 + 4.0F * var23);
                                       int var34 = Math.round(var24 - 5.0F * var23 - var30 * 0.5F);
                                       int var35 = Math.round(var24 + 5.0F * var23 + var30 * 0.5F);
                                       int var36 = var27 << 24 | 330504;
                                       int var37 = var28 << 24 | 2293640;
                                       int var38 = Math.min(255, (int)(var26 * 220.0F)) << 24 | 2293640;
                                       var0.method_25294(var32, var34, var33, var35, var36);
                                       var0.method_25294(var32, var34, var33, var34 + 1, var37);
                                       var0.method_25294(var32, var35 - 1, var33, var35, var37);
                                       var0.method_25294(var32, var34, var32 + 2, var35, var38);
                                       var0.method_25294(var33 - 1, var34, var33, var35, var37);
                                       int var39 = Math.min(255, (int)(var26 * 240.0F)) << 24 | 3462041;
                                       float var40 = var7 + (-var20.totalWidth * 0.5F - 8.5F) * var23;
                                       var16.pushMatrix();
                                       var16.translate(var40, var24);
                                       var16.scale(var23, var23);
                                       var0.method_51433(var6, ">", -2, -4, var39, true);
                                       var16.popMatrix();
                                    }
                                 }

                                 int var58 = -1;
                                 float var59 = var7;
                                 float var60 = var24;
                                 float var61 = var23;
                                 float var62 = 0.0F;

                                 for (int var63 = 0; var63 < var25; var63++) {
                                    KineticLyrics.KineticWord var65 = var20.words[var63];
                                    if (var65.revealed) {
                                       var58 = var63;
                                       float var67 = Anim.clamp01(var65.revealAge / 0.4F);
                                       float var69 = Anim.easeOutCubic(var67);
                                       float var70 = (1.0F - var69) * 8.5F;
                                       float var71 = -((float)Math.sin(var65.revealAge * 13.5)) * (float)Math.exp(-5.4 * var65.revealAge) * 5.2F;
                                       float var72 = var14 == LZConfig.KineticColorMode.TERMINAL
                                          ? (float)Math.sin(var10 * 2.4 - var63 * 0.55) * 0.45F
                                          : (float)Math.sin(var10 * 3.0 - var63 * 0.62 + var20.parity * 1.4) * 1.35F;
                                       float var73 = var70 + var71 + var72;
                                       float var74 = 0.0F;
                                       float var75 = var21 * var69;
                                       float var41 = var23;
                                       boolean var42 = !var20.exiting && var12 >= var65.revealMs && var12 <= var65.endMs + 90L;
                                       if (var42) {
                                          float var43 = Anim.clamp01(var65.revealAge / 0.22F);
                                          var41 *= 1.0F + 0.075F * (float)Math.sin(var43 * Math.PI * 0.5);
                                       }

                                       if (var20.exiting) {
                                          float var76 = Anim.clamp01((var20.exitAge - var63 * 0.036F) / 0.58F);
                                          if (var76 >= 1.0F) {
                                             continue;
                                          }

                                          float var44 = 1.0F - (1.0F - var76) * (1.0F - var76);
                                          var74 += var65.exitVx * var76 * 0.65F;
                                          var73 += var65.exitVy * var76 * 0.65F - 10.0F * var44;
                                          var75 *= 1.0F - var76 * var76;
                                          var41 *= 1.0F - 0.1F * var76;
                                       }

                                       int var77 = (int)(var75 * 255.0F);
                                       if (var77 >= 6) {
                                          if (var77 > 255) {
                                             var77 = 255;
                                          }

                                          float var78 = var7 + (var65.baseX + var65.width * 0.5F) * var23 + var74;
                                          float var45 = var24 + var73;
                                          var59 = var78;
                                          var60 = var45;
                                          var61 = var41;
                                          var62 = var65.width;
                                          var16.pushMatrix();
                                          var16.translate(var78, var45);
                                          var16.scale(var41, var41);
                                          if (var14 == LZConfig.KineticColorMode.PASTEL) {
                                             int var46 = resolvePastelWordColor(var20.parity, var63, var25, var10, var42);
                                             int var47 = var77 << 24 | var46 & 16777215;
                                             var0.method_51433(var6, var65.text, Math.round(-var65.width * 0.5F), -4, var47, true);
                                          } else if (var14 == LZConfig.KineticColorMode.TERMINAL) {
                                             boolean var79 = var18 >= 2 && var57 == 0 && !var20.exiting;
                                             int var81 = var42 ? Col.lerp(-5770288, -14494738, 0.35F) : (var79 ? -15293622 : -14483576);
                                             int var48 = var77 << 24 | var81 & 16777215;
                                             var0.method_51433(var6, var65.text, Math.round(-var65.width * 0.5F), -4, var48, true);
                                          } else {
                                             float var80 = -var65.width * 0.5F;
                                             int var82 = var65.charStrs.length;

                                             for (int var83 = 0; var83 < var82; var83++) {
                                                int var49 = var65.charGlobalStart + var83;
                                                float var50 = var80 + var65.charRelX[var83];
                                                int var51 = Math.round(var50);
                                                if (var14 == LZConfig.KineticColorMode.RAINBOW) {
                                                   int var52 = resolveRainbowCharColor(var10, var49, var42);
                                                   int var53 = (int)(var77 * 0.32F);
                                                   if (var53 >= 10) {
                                                      var0.method_51433(var6, var65.charStrs[var83], var51 + 1, -3, var53 << 24 | var52 & 16777215, false);
                                                   }

                                                   var0.method_51433(var6, var65.charStrs[var83], var51, -4, var77 << 24 | var52 & 16777215, true);
                                                } else if (var14 == LZConfig.KineticColorMode.NEON_BLINK) {
                                                   float var84 = neonBlinkMultiplier(var10, var49);
                                                   int var86 = Col.lerp(var15, -1, 0.42F * var84);
                                                   int var54 = (int)(var77 * var84 * 0.38F);
                                                   int var55 = Math.max(6, (int)(var77 * (0.28F + 0.72F * var84)));
                                                   if (var54 >= 10) {
                                                      int var56 = var54 << 24 | var15 & 16777215;
                                                      var0.method_51433(var6, var65.charStrs[var83], var51 - 1, -5, var56, false);
                                                      var0.method_51433(var6, var65.charStrs[var83], var51 + 1, -3, var56, false);
                                                   }

                                                   var0.method_51433(var6, var65.charStrs[var83], var51, -4, var55 << 24 | var86 & 16777215, false);
                                                } else {
                                                   float var85 = 0.56F + 0.44F * (float)Math.sin(var10 * 3.0 - var49 * 0.14);
                                                   int var87 = Col.lerp(var15, -1, 0.38F * var85);
                                                   int var88 = (int)(var77 * var85 * 0.4F);
                                                   int var89 = Math.max(6, (int)(var77 * (0.58F + 0.42F * var85)));
                                                   if (var88 >= 10) {
                                                      int var90 = var88 << 24 | var15 & 16777215;
                                                      var0.method_51433(var6, var65.charStrs[var83], var51 - 1, -5, var90, false);
                                                      var0.method_51433(var6, var65.charStrs[var83], var51 + 1, -3, var90, false);
                                                   }

                                                   var0.method_51433(var6, var65.charStrs[var83], var51, -4, var89 << 24 | var87 & 16777215, false);
                                                }
                                             }
                                          }

                                          var16.popMatrix();
                                       }
                                    }
                                 }

                                 if (var14 == LZConfig.KineticColorMode.TERMINAL && var17 && !var20.exiting && var57 == lines.size() - 1 && var58 >= 0) {
                                    int var64 = Math.min(255, Math.max(8, (int)(var21 * 240.0F)));
                                    int var66 = var64 << 24 | 2282478;
                                    float var68 = var59 + (var62 * 0.5F + 2.5F) * var61;
                                    var16.pushMatrix();
                                    var16.translate(var68, var60);
                                    var16.scale(var61, var61);
                                    var0.method_51433(var6, "_", 0, -4, var66, true);
                                    var16.popMatrix();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      LZConfig var2 = ConfigManager.get();
      if (var2 != null
         && var2.enabled
         && var2.lyricsShown()
         && var2.lyricsStyle == LZConfig.LyricsStyle.KINETIC
         && var2.kineticDimension == LZConfig.KineticDimension.MODE_3D
         && !Hud.hideForScreenshot) {
         class_310 var3 = class_310.method_1551();
         if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null) {
            if (lastTickFrameId != Anim.frameId()) {
               tick();
            }

            if (!worldAnchorInit) {
               updateWorldAnchor(var2, 0.016F);
            }

            float var4 = pauseFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
            if (!(var4 < 0.02F) || !(noteFade < 0.02F)) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               class_4184 var5 = var3.field_1773.method_19418();
               class_243 var6 = var5.method_71156();
               class_327 var7 = var3.field_1772;
               double var8 = var6.field_1352 - worldAnchorX;
               double var10 = var6.field_1351 - worldAnchorY;
               double var12 = var6.field_1350 - worldAnchorZ;
               double var14 = Math.sqrt(var8 * var8 + var12 * var12);
               float var16 = var14 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var8, var12);
               float var17 = var14 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var10, var14), -0.78F, 0.78F);
               BILLBOARD_Q.rotationYXZ(var16, var17, 0.0F);
               Matrix4f var18 = var0.method_23760().method_23761();
               LINE_MAT.set(var18);
               LINE_MAT.translate((float)(worldAnchorX - var6.field_1352), (float)(worldAnchorY - var6.field_1351), (float)(worldAnchorZ - var6.field_1350));
               LINE_MAT.rotate(BILLBOARD_Q);
               float var19 = clamp(var2.lyricsScale, 0.55F, 2.25F) * 1.32F;
               float var20 = 0.021F;
               double var21 = Anim.seconds();
               long var23 = MediaManager.get().position();
               LZConfig.KineticColorMode var25 = resolveColorMode(var2);
               int var26 = resolveNeonArgb(var2);
               renderParticles3D((class_4597)var1, var7, var20, clamp(var2.textOpacity, 0.1F, 1.0F));
               if (noteFade > 0.02F) {
                  renderInstrumentalNotes3D((class_4597)var1, var7, var19, var20, var21, noteFade * clamp(var2.textOpacity, 0.1F, 1.0F), var25, var26);
               }

               if (!lines.isEmpty() && var4 >= 0.02F) {
                  boolean var27 = var21 * 2.2 % 1.0 < 0.55;
                  int var28 = 0;

                  for (int var29 = 0; var29 < lines.size(); var29++) {
                     if (!lines.get(var29).exiting) {
                        var28++;
                     }
                  }

                  for (int var70 = 0; var70 < lines.size(); var70++) {
                     KineticLyrics.KineticLine var30 = lines.get(var70);
                     float var31 = var4 * var30.slotAlpha;
                     if (!(var31 < 0.02F)) {
                        float var32 = Math.min(1.0F, 185.0F / Math.max(1.0F, var30.totalWidth * var19 * var30.slotScale));
                        float var33 = var19 * var30.slotScale * var32;
                        float var34 = -var30.yOffset * var20;
                        int var35 = var30.words.length;
                        int var36 = 0;
                        if (var25 == LZConfig.KineticColorMode.TERMINAL) {
                           float var37 = var31 * (var30.exiting ? Anim.clamp01(1.0F - var30.exitAge / 0.45F) : 1.0F);
                           int var38 = Math.max(0, Math.min(210, (int)(var37 * 165.0F)));
                           if (var38 >= 8) {
                              var36 = var38 << 24 | 330504;
                              int var39 = Math.min(255, (int)(var37 * 240.0F));
                              if (var39 >= 16) {
                                 float var40 = (-var30.totalWidth * 0.5F - 10.5F) * var33 * var20;
                                 float var41 = var33 * var20;
                                 WORD_MAT.set(LINE_MAT);
                                 WORD_MAT.translate(var40, var34, 0.0F);
                                 WORD_MAT.scale(var41, -var41, var41);
                                 DRAW_MAT.set(WORD_MAT);
                                 var7.method_27522(
                                    TERM_PROMPT_TEXT,
                                    -4.0F,
                                    -4.0F,
                                    var39 << 24 | 3462041,
                                    true,
                                    DRAW_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var36,
                                    15728880
                                 );
                              }
                           }
                        }

                        int var71 = -1;
                        float var72 = 0.0F;
                        float var73 = var34;
                        float var74 = var33;
                        float var75 = 0.0F;

                        for (int var42 = 0; var42 < var35; var42++) {
                           KineticLyrics.KineticWord var43 = var30.words[var42];
                           if (var43.revealed) {
                              var71 = var42;
                              float var44 = Anim.clamp01(var43.revealAge / 0.4F);
                              float var45 = Anim.easeOutCubic(var44);
                              float var46 = (1.0F - var45) * 8.5F;
                              float var47 = -((float)Math.sin(var43.revealAge * 13.5)) * (float)Math.exp(-5.4 * var43.revealAge) * 5.2F;
                              float var48 = var25 == LZConfig.KineticColorMode.TERMINAL
                                 ? (float)Math.sin(var21 * 2.4 - var42 * 0.55) * 0.45F
                                 : (float)Math.sin(var21 * 3.0 - var42 * 0.62 + var30.parity * 1.4) * 1.35F;
                              float var49 = var46 + var47 + var48;
                              float var50 = 0.0F;
                              float var51 = var31 * var45;
                              float var52 = var33;
                              boolean var53 = !var30.exiting && var23 >= var43.revealMs && var23 <= var43.endMs + 90L;
                              if (var53) {
                                 float var54 = Anim.clamp01(var43.revealAge / 0.22F);
                                 var52 *= 1.0F + 0.075F * (float)Math.sin(var54 * Math.PI * 0.5);
                              }

                              if (var30.exiting) {
                                 float var80 = Anim.clamp01((var30.exitAge - var42 * 0.036F) / 0.58F);
                                 if (var80 >= 1.0F) {
                                    continue;
                                 }

                                 float var55 = 1.0F - (1.0F - var80) * (1.0F - var80);
                                 var50 += var43.exitVx * var80 * 0.65F;
                                 var49 += var43.exitVy * var80 * 0.65F - 10.0F * var55;
                                 var51 *= 1.0F - var80 * var80;
                                 var52 *= 1.0F - 0.1F * var80;
                              }

                              int var81 = (int)(var51 * 255.0F);
                              if (var81 >= 18) {
                                 if (var81 > 255) {
                                    var81 = 255;
                                 }

                                 float var82 = ((var43.baseX + var43.width * 0.5F) * var33 + var50) * var20;
                                 float var56 = -(var30.yOffset + var49) * var20;
                                 float var57 = var52 * var20;
                                 var72 = var82;
                                 var73 = var56;
                                 var74 = var52;
                                 var75 = var43.width;
                                 WORD_MAT.set(LINE_MAT);
                                 WORD_MAT.translate(var82, var56, 0.0F);
                                 WORD_MAT.scale(var57, -var57, var57);
                                 if (var25 == LZConfig.KineticColorMode.PASTEL) {
                                    int var84 = resolvePastelWordColor(var30.parity, var42, var35, var21, var53);
                                    int var86 = var81 << 24 | var84 & 16777215;
                                    DRAW_MAT.set(WORD_MAT);
                                    var7.method_27522(
                                       var43.wordText, -var43.width * 0.5F, -4.0F, var86, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 } else if (var25 != LZConfig.KineticColorMode.TERMINAL) {
                                    float var83 = -var43.width * 0.5F;
                                    int var85 = var43.charTexts.length;

                                    for (int var87 = 0; var87 < var85; var87++) {
                                       int var61 = var43.charGlobalStart + var87;
                                       float var62 = var83 + var43.charRelX[var87];
                                       class_5250 var63 = var43.charTexts[var87];
                                       if (var25 == LZConfig.KineticColorMode.RAINBOW) {
                                          int var64 = resolveRainbowCharColor(var21, var61, var53);
                                          int var65 = (int)(var81 * 0.42F);
                                          if (var65 >= 20) {
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.06F);
                                             var7.method_27522(
                                                var63,
                                                var62 + 0.55F,
                                                -3.45F,
                                                var65 << 24 | var64 & 16777215,
                                                false,
                                                DRAW_MAT,
                                                (class_4597)var1,
                                                class_6415.field_33993,
                                                0,
                                                15728880
                                             );
                                          }

                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(
                                             var63,
                                             var62,
                                             -4.0F,
                                             var81 << 24 | var64 & 16777215,
                                             true,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       } else if (var25 == LZConfig.KineticColorMode.NEON_BLINK) {
                                          float var88 = neonBlinkMultiplier(var21, var61);
                                          int var90 = Col.lerp(var26, -1, 0.42F * var88);
                                          int var66 = (int)(var81 * var88 * 0.45F);
                                          int var67 = Math.max(20, (int)(var81 * (0.28F + 0.72F * var88)));
                                          if (var66 >= 20) {
                                             int var68 = var66 << 24 | var26 & 16777215;
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                             var7.method_27522(
                                                var63, var62 - 0.5F, -4.5F, var68, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                             );
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.07F);
                                             var7.method_27522(
                                                var63, var62 + 0.55F, -3.45F, var68, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                             );
                                          }

                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(
                                             var63,
                                             var62,
                                             -4.0F,
                                             var67 << 24 | var90 & 16777215,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       } else {
                                          float var89 = 0.56F + 0.44F * (float)Math.sin(var21 * 3.0 - var61 * 0.14);
                                          int var91 = Col.lerp(var26, -1, 0.38F * var89);
                                          int var92 = (int)(var81 * var89 * 0.44F);
                                          int var93 = Math.max(20, (int)(var81 * (0.58F + 0.42F * var89)));
                                          if (var92 >= 20) {
                                             int var94 = var92 << 24 | var26 & 16777215;
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                             var7.method_27522(
                                                var63, var62 - 0.5F, -4.5F, var94, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                             );
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.07F);
                                             var7.method_27522(
                                                var63, var62 + 0.55F, -3.45F, var94, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                             );
                                          }

                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(
                                             var63,
                                             var62,
                                             -4.0F,
                                             var93 << 24 | var91 & 16777215,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }
                                    }
                                 } else {
                                    boolean var58 = var28 >= 2 && var70 == 0 && !var30.exiting;
                                    int var59 = var53 ? Col.lerp(-5770288, -14494738, 0.35F) : (var58 ? -15293622 : -14483576);
                                    int var60 = var81 << 24 | var59 & 16777215;
                                    DRAW_MAT.set(WORD_MAT);
                                    var7.method_27522(
                                       var43.wordText,
                                       -var43.width * 0.5F,
                                       -4.0F,
                                       var60,
                                       true,
                                       DRAW_MAT,
                                       (class_4597)var1,
                                       class_6415.field_33993,
                                       var36,
                                       15728880
                                    );
                                 }
                              }
                           }
                        }

                        if (var25 == LZConfig.KineticColorMode.TERMINAL && var27 && !var30.exiting && var70 == lines.size() - 1 && var71 >= 0) {
                           int var76 = Math.min(255, Math.max(20, (int)(var31 * 240.0F)));
                           int var77 = var76 << 24 | 2282478;
                           float var78 = var72 + (var75 * 0.5F + 3.0F) * var74 * var20;
                           float var79 = var74 * var20;
                           WORD_MAT.set(LINE_MAT);
                           WORD_MAT.translate(var78, var73, 0.0F);
                           WORD_MAT.scale(var79, -var79, var79);
                           DRAW_MAT.set(WORD_MAT);
                           var7.method_27522(TERM_CURSOR_TEXT, 0.0F, -4.0F, var77, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, var36, 15728880);
                        }
                     }
                  }
               }

               if (var1 instanceof class_4598 var69) {
                  var69.method_22993();
               }
            }
         }
      }
   }

   private static void renderInstrumentalNotes2D(
      class_332 var0,
      class_327 var1,
      Matrix3x2fStack var2,
      float var3,
      float var4,
      float var5,
      double var6,
      float var8,
      LZConfig.KineticColorMode var9,
      int var10
   ) {
      int var11 = NOTE_ICONS.length;
      float var12 = 18.0F * var5;
      float var13 = var3 - (var11 - 1) * var12 * 0.5F;
      float var14 = var5 * 1.15F;
      if (var9 == LZConfig.KineticColorMode.TERMINAL) {
         int var15 = (int)(var8 * 175.0F);
         int var16 = (int)(var8 * 115.0F);
         if (var15 >= 6) {
            float var17 = var11 * var12 * 0.5F + 16.0F * var5;
            int var18 = Math.round(var3 - var17);
            int var19 = Math.round(var3 + var17);
            int var20 = Math.round(var4 - 8.5F * var5);
            int var21 = Math.round(var4 + 8.5F * var5);
            var0.method_25294(var18, var20, var19, var21, var15 << 24 | 330504);
            var0.method_25294(var18, var20, var19, var20 + 1, var16 << 24 | 2293640);
            var0.method_25294(var18, var21 - 1, var19, var21, var16 << 24 | 2293640);
            var0.method_25294(var18, var20, var18 + 2, var21, Math.min(255, (int)(var8 * 220.0F)) << 24 | 2293640);
            int var22 = Math.min(255, (int)(var8 * 235.0F)) << 24 | 3462041;
            var2.pushMatrix();
            var2.translate(var18 + 7.0F * var5, var4);
            var2.scale(var5, var5);
            var0.method_51433(var1, "> [", 0, -4, var22, true);
            var2.popMatrix();
            var2.pushMatrix();
            var2.translate(var19 - 12.0F * var5, var4);
            var2.scale(var5, var5);
            var0.method_51433(var1, var6 * 2.2 % 1.0 < 0.55 ? "]_" : "]", 0, -4, var22, true);
            var2.popMatrix();
         }
      }

      for (int var26 = 0; var26 < var11; var26++) {
         String var27 = NOTE_ICONS[var26];
         float var28 = (float)(var6 * 3.1 - var26 * 0.85);
         float var29 = (float)Math.sin(var28) * (var9 == LZConfig.KineticColorMode.TERMINAL ? 2.2F : 4.5F) * var5;
         float var30 = 0.72F + 0.28F * (float)Math.sin(var28 + 0.8);
         int var31 = (int)(var8 * var30 * 255.0F);
         if (var31 >= 6) {
            if (var31 > 255) {
               var31 = 255;
            }

            int var32 = resolveNoteColor(var9, var10, var6, var26, var30);
            int var33 = var31 << 24 | var32 & 16777215;
            int var23 = var1.method_1727(var27);
            float var24 = var13 + var26 * var12;
            float var25 = var4 + var29;
            var2.pushMatrix();
            var2.translate(var24, var25);
            var2.scale(var14, var14);
            var0.method_51433(var1, var27, -(var23 >> 1), -4, var33, true);
            var2.popMatrix();
         }
      }
   }

   private static void renderInstrumentalNotes3D(
      class_4597 var0, class_327 var1, float var2, float var3, double var4, float var6, LZConfig.KineticColorMode var7, int var8
   ) {
      int var9 = NOTE_TEXTS.length;
      float var10 = 18.0F * var2 * var3;
      float var11 = -(var9 - 1) * var10 * 0.5F;
      float var12 = var2 * 1.15F * var3;
      int var13 = var7 == LZConfig.KineticColorMode.TERMINAL ? Math.max(16, (int)(var6 * 165.0F)) << 24 | 330504 : 0;
      if (var7 == LZConfig.KineticColorMode.TERMINAL) {
         int var14 = Math.min(255, Math.max(18, (int)(var6 * 230.0F)));
         int var15 = var14 << 24 | 3462041;
         WORD_MAT.set(LINE_MAT);
         WORD_MAT.translate(var11 - 18.0F * var2 * var3, 0.0F, 0.0F);
         WORD_MAT.scale(var2 * var3, -var2 * var3, var2 * var3);
         DRAW_MAT.set(WORD_MAT);
         var1.method_27522(TERM_LBRACKET_TEXT, -6.0F, -4.0F, var15, true, DRAW_MAT, var0, class_6415.field_33993, var13, 15728880);
         WORD_MAT.set(LINE_MAT);
         WORD_MAT.translate(-var11 + 12.0F * var2 * var3, 0.0F, 0.0F);
         WORD_MAT.scale(var2 * var3, -var2 * var3, var2 * var3);
         DRAW_MAT.set(WORD_MAT);
         var1.method_27522(TERM_RBRACKET_TEXT, 0.0F, -4.0F, var15, true, DRAW_MAT, var0, class_6415.field_33993, var13, 15728880);
      }

      for (int var22 = 0; var22 < var9; var22++) {
         float var23 = (float)(var4 * 3.1 - var22 * 0.85);
         float var16 = (float)Math.sin(var23) * (var7 == LZConfig.KineticColorMode.TERMINAL ? 2.2F : 4.5F) * var2 * var3;
         float var17 = 0.72F + 0.28F * (float)Math.sin(var23 + 0.8);
         int var18 = (int)(var6 * var17 * 255.0F);
         if (var18 >= 18) {
            if (var18 > 255) {
               var18 = 255;
            }

            int var19 = resolveNoteColor(var7, var8, var4, var22, var17);
            int var20 = var18 << 24 | var19 & 16777215;
            float var21 = var11 + var22 * var10;
            WORD_MAT.set(LINE_MAT);
            WORD_MAT.translate(var21, var16, 0.0F);
            WORD_MAT.scale(var12, -var12, var12);
            DRAW_MAT.set(WORD_MAT);
            var1.method_27522(NOTE_TEXTS[var22], -4.0F, -4.0F, var20, true, DRAW_MAT, var0, class_6415.field_33993, var13, 15728880);
         }
      }
   }

   private static void renderParticles2D(class_332 var0, Matrix3x2fStack var1, float var2, float var3, float var4) {
      for (int var5 = 0; var5 < 42; var5++) {
         KineticLyrics.SparkleParticle var6 = PARTICLES[var5];
         if (var6.active) {
            float var7 = var6.age / var6.life;
            if (var7 >= 1.0F) {
               var6.active = false;
            } else {
               float var8 = (float)Math.sin(var7 * Math.PI) * var4;
               int var9 = (int)(var8 * 255.0F);
               if (var9 >= 6) {
                  if (var9 > 255) {
                     var9 = 255;
                  }

                  float var10 = var2 + var6.relX;
                  float var11 = var3 + var6.relY;
                  if (var6.isStar) {
                     float var12 = var6.size * (0.65F + 0.35F * (float)Math.sin(var6.age * 11.0F + var6.phase));
                     int var13 = var9 << 24 | 16777215;
                     int var14 = Math.max(6, (int)(var9 * 0.82F)) << 24 | var6.color & 16777215;
                     int var15 = Math.max(4, (int)(var9 * 0.26F)) << 24 | var6.color & 16777215;
                     var1.pushMatrix();
                     var1.translate(var10, var11);
                     var1.scale(var12, var12);
                     var0.method_25294(-1, -1, 2, 2, var15);
                     var0.method_25294(0, -3, 1, 4, var14);
                     var0.method_25294(-3, 0, 4, 1, var14);
                     var0.method_25294(0, 0, 1, 1, var13);
                     var1.popMatrix();
                  } else {
                     int var16 = Math.max(6, (int)(var9 * 0.72F)) << 24 | var6.color & 16777215;
                     int var17 = Math.round(var10);
                     int var18 = Math.round(var11);
                     int var19 = var6.size > 0.9F ? 2 : 1;
                     var0.method_25294(var17, var18, var17 + var19, var18 + var19, var16);
                  }
               }
            }
         }
      }
   }

   private static void renderParticles3D(class_4597 var0, class_327 var1, float var2, float var3) {
      for (int var4 = 0; var4 < 42; var4++) {
         KineticLyrics.SparkleParticle var5 = PARTICLES[var4];
         if (var5.active) {
            float var6 = var5.age / var5.life;
            if (var6 >= 1.0F) {
               var5.active = false;
            } else {
               float var7 = (float)Math.sin(var6 * Math.PI) * var3;
               int var8 = (int)(var7 * 255.0F);
               if (var8 >= 18) {
                  if (var8 > 255) {
                     var8 = 255;
                  }

                  float var9 = var5.size * var2 * (var5.isStar ? 1.15F : 0.95F);
                  WORD_MAT.set(LINE_MAT);
                  WORD_MAT.translate(var5.relX * var2, -var5.relY * var2, -0.02F);
                  WORD_MAT.scale(var9, -var9, var9);
                  DRAW_MAT.set(WORD_MAT);
                  int var10 = var8 << 24 | var5.color & 16777215;
                  var1.method_27522(
                     var5.isStar ? SYM_SPARKLE_TEXT : SYM_DUST_TEXT, -3.0F, -4.0F, var10, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880
                  );
               }
            }
         }
      }
   }

   private static void updateParticles(float var0) {
      for (int var1 = 0; var1 < 42; var1++) {
         KineticLyrics.SparkleParticle var2 = PARTICLES[var1];
         if (var2.active) {
            var2.age += var0;
            if (var2.age >= var2.life) {
               var2.active = false;
            } else {
               var2.relX = var2.relX + var2.vx * var0;
               var2.relY = var2.relY + var2.vy * var0;
               var2.vx *= 0.985F;
            }
         }
      }
   }

   private static void spawnSparkleBurst(float var0, float var1, int var2, int var3, LZConfig.KineticColorMode var4, int var5) {
      for (int var6 = 0; var6 < var3; var6++) {
         KineticLyrics.SparkleParticle var7 = nextParticleSlot();
         var7.active = true;
         var7.relX = var0 + ((float)Math.random() - 0.5F) * 20.0F;
         var7.relY = var1 + ((float)Math.random() - 0.5F) * 8.0F;
         var7.vx = ((float)Math.random() - 0.5F) * 14.0F;
         var7.vy = -(8.0F + (float)Math.random() * 14.0F);
         var7.age = 0.0F;
         var7.life = 0.75F + (float)Math.random() * 0.55F;
         var7.isStar = var4 != LZConfig.KineticColorMode.TERMINAL;
         var7.size = 0.75F + (float)Math.random() * 0.45F;
         var7.phase = (float)(Math.random() * Math.PI * 2.0);
         var7.color = pickParticleColor(var2, var4, var5);
      }
   }

   private static void spawnDustParticle(float var0, float var1, int var2, LZConfig.KineticColorMode var3, int var4) {
      KineticLyrics.SparkleParticle var5 = nextParticleSlot();
      var5.active = true;
      var5.relX = var0 + ((float)Math.random() - 0.5F) * 16.0F;
      var5.relY = var1 + ((float)Math.random() - 0.5F) * 6.0F;
      var5.vx = ((float)Math.random() - 0.5F) * 18.0F;
      var5.vy = -(12.0F + (float)Math.random() * 14.0F);
      var5.age = 0.0F;
      var5.life = 0.65F + (float)Math.random() * 0.45F;
      var5.isStar = false;
      var5.size = 0.7F + (float)Math.random() * 0.5F;
      var5.phase = 0.0F;
      var5.color = pickParticleColor(var2, var3, var4);
   }

   private static void spawnAmbientSparkle(float var0, float var1, int var2, LZConfig.KineticColorMode var3, int var4) {
      KineticLyrics.SparkleParticle var5 = nextParticleSlot();
      var5.active = true;
      var5.relX = var0;
      var5.relY = var1;
      var5.vx = ((float)Math.random() - 0.5F) * 8.0F;
      var5.vy = -(7.0F + (float)Math.random() * 11.0F);
      var5.age = 0.0F;
      var5.life = 0.9F + (float)Math.random() * 0.65F;
      var5.isStar = var3 != LZConfig.KineticColorMode.TERMINAL && Math.random() < 0.55;
      var5.size = 0.65F + (float)Math.random() * 0.45F;
      var5.phase = (float)(Math.random() * Math.PI * 2.0);
      var5.color = pickParticleColor(var2, var3, var4);
   }

   private static int pickParticleColor(int var0, LZConfig.KineticColorMode var1, int var2) {
      if (var1 == LZConfig.KineticColorMode.TERMINAL) {
         return Math.random() < 0.3 ? -14494738 : -14483576;
      }

      if (var1 == LZConfig.KineticColorMode.RAINBOW) {
         return Col.hsv((float)Math.random(), 0.65F, 1.0F);
      }

      if (var1 != LZConfig.KineticColorMode.NEON_BLINK && var1 != LZConfig.KineticColorMode.NEON_PULSE) {
         double var3 = Math.random();
         if (var3 < 0.25) {
            return -1;
         } else {
            return (var0 & 1) == 0 ? (var3 < 0.8 ? -4929796 : -137590) : (var3 < 0.8 ? -137590 : -4929796);
         }
      } else {
         return Math.random() < 0.25 ? -1 : Col.lerp(var2, -1, 0.25F);
      }
   }

   private static LZConfig.KineticColorMode resolveColorMode(LZConfig var0) {
      return var0 != null && var0.kineticColorMode != null ? var0.kineticColorMode : LZConfig.KineticColorMode.PASTEL;
   }

   private static int resolveNeonArgb(LZConfig var0) {
      return var0 != null && var0.kineticNeonColor != null ? var0.kineticNeonColor.argb : LZConfig.WorldLyricNeonColor.CYAN.argb;
   }

   private static int resolvePastelWordColor(int var0, int var1, int var2, double var3, boolean var5) {
      float var6 = var2 <= 1 ? 0.5F : (float)var1 / (var2 - 1);
      float var7 = 0.5F + 0.5F * (float)Math.sin(var3 * 1.9 + var6 * 2.4 + var0 * 1.1);
      int var8 = (var0 & 1) == 0 ? -4929796 : -137590;
      float var9 = clamp(0.18F + 0.68F * var6 + var7 * 0.14F, 0.0F, 1.0F);
      int var10 = Col.lerp(var8, -1, var9);
      if (var5) {
         int var11 = (var0 & 1) == 0 ? -137590 : -1;
         var10 = Col.lerp(var10, var11, 0.28F);
      }

      return var10;
   }

   private static int resolveRainbowCharColor(double var0, int var2, boolean var3) {
      float var4 = (float)((var0 * 0.44 - var2 * 0.055) % 1.0);
      if (var4 < 0.0F) {
         var4++;
      }

      int var5 = Col.hsv(var4, 0.76F, 1.0F);
      return Col.lerp(var5, -1, var3 ? 0.34F : 0.16F);
   }

   private static int resolveNoteColor(LZConfig.KineticColorMode var0, int var1, double var2, int var4, float var5) {
      if (var0 == LZConfig.KineticColorMode.TERMINAL) {
         return (var4 & 1) == 0 ? -14483576 : -14494738;
      }

      if (var0 == LZConfig.KineticColorMode.RAINBOW) {
         float var9 = (float)((var2 * 0.45 - var4 * 0.12) % 1.0);
         if (var9 < 0.0F) {
            var9++;
         }

         return Col.lerp(Col.hsv(var9, 0.75F, 1.0F), -1, 0.22F);
      } else {
         if (var0 == LZConfig.KineticColorMode.NEON_BLINK) {
            float var8 = neonBlinkMultiplier(var2, var4 * 3);
            return Col.lerp(var1, -1, 0.4F * var8);
         }

         if (var0 == LZConfig.KineticColorMode.NEON_PULSE) {
            return Col.lerp(var1, -1, 0.36F * var5);
         }

         float var6 = 0.5F + 0.5F * (float)Math.sin(var2 * 1.8 + var4 * 0.75);
         int var7 = Col.lerp(-4929796, -137590, var6);
         return Col.lerp(var7, -1, 0.25F + 0.25F * var5);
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

   private static KineticLyrics.SparkleParticle nextParticleSlot() {
      for (int var0 = 0; var0 < 42; var0++) {
         int var1 = (particleCursor + var0) % 42;
         if (!PARTICLES[var1].active) {
            particleCursor = (var1 + 1) % 42;
            return PARTICLES[var1];
         }
      }

      KineticLyrics.SparkleParticle var2 = PARTICLES[particleCursor];
      particleCursor = (particleCursor + 1) % 42;
      return var2;
   }

   private static boolean isQuiet(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var1 != null && var1.index >= 0 && var2 <= var1.end + 1100L) {
         return false;
      }

      if (var0 != null) {
         for (int var4 = 0; var4 < var0.lines.size(); var4++) {
            Lyrics.Line var5 = var0.lines.get(var4);
            if (var5.start > var2) {
               return var5.start - var2 > 2300L;
            }
         }
      }

      return true;
   }

   private static KineticLyrics.KineticLine createKineticLine(Lyrics.Line var0, int var1, long var2) {
      class_310 var4 = class_310.method_1551();
      if (var4 != null && var4.field_1772 != null && var0 != null) {
         class_327 var5 = var4.field_1772;
         List var6 = var0.words;
         int var7 = var6 != null ? var6.size() : 0;
         String[] var8 = null;
         if (var7 == 0) {
            String var9 = var0.text != null ? var0.text.trim() : "";
            if (var9.isEmpty()) {
               return null;
            }

            var8 = var9.split("\\s+");
            var7 = var8.length;
         }

         KineticLyrics.KineticWord[] var35 = new KineticLyrics.KineticWord[var7];
         float var10 = Math.max(3.0F, var5.method_1727(" "));
         float var11 = 0.0F;
         long var12 = var0.start - 50L;
         int var14 = 0;

         for (int var15 = 0; var15 < var7; var15++) {
            String var16;
            long var17;
            long var19;
            if (var6 != null && !var6.isEmpty()) {
               Lyrics.Word var39 = (Lyrics.Word)var6.get(var15);
               var16 = var39.text != null ? var39.text : "";
               var17 = var39.start;
               var19 = var39.end;
            } else {
               var16 = var8[var15];
               long var21 = Math.max(300L, var0.end - var0.start);
               var17 = var0.start + var21 * var15 / Math.max(1, var7);
               var19 = var0.start + var21 * (var15 + 1) / Math.max(1, var7);
            }

            if (var17 <= var12) {
               var17 = var12 + 45L;
            }

            var12 = var17;
            if (var19 < var17 + 80L) {
               var19 = var17 + 80L;
            }

            String var40 = Lyrics.show(var16);
            if (var40 == null) {
               var40 = "";
            }

            int var22 = var5.method_1727(var40);
            int var23 = var40.codePointCount(0, var40.length());
            String[] var24 = new String[var23];
            class_5250[] var25 = new class_5250[var23];
            float[] var26 = new float[var23];
            float var27 = 0.0F;
            int var28 = 0;

            for (int var29 = 0; var29 < var23; var29++) {
               int var30 = var40.codePointAt(var28);
               int var31 = Character.charCount(var30);
               String var32 = var40.substring(var28, var28 + var31);
               var28 += var31;
               var24[var29] = var32;
               var25[var29] = class_2561.method_43470(var32);
               var26[var29] = var27;
               var27 += var5.method_1727(var32);
            }

            int var41 = var23;
            KineticLyrics.KineticWord var42 = new KineticLyrics.KineticWord();
            var42.text = var40;
            var42.wordText = class_2561.method_43470(var40);
            var42.charStrs = var24;
            var42.charTexts = var25;
            var42.charRelX = var26;
            var42.charGlobalStart = var14;
            var14 += var41 + 1;
            var42.width = var22;
            var42.revealMs = var17;
            var42.endMs = var19;
            var42.revealed = var2 >= var17;
            var42.revealAge = var42.revealed ? Math.min(0.45F, Math.max(0.0F, (float)(var2 - var17) / 1000.0F)) : 0.0F;
            long var43 = var0.index * 1315423911L + var15 * 2654435761L + lastSongSeq * 97L;
            float var33 = Anim.hash01(var43);
            float var34 = Anim.hash01(var43 ^ -7046029254386353131L);
            var42.exitVx = (var33 - 0.5F) * 34.0F;
            var42.exitVy = -(18.0F + var34 * 24.0F);
            var35[var15] = var42;
            var11 += var22;
            if (var15 < var7 - 1) {
               var11 += var10;
            }
         }

         float var36 = -var11 * 0.5F;

         for (int var37 = 0; var37 < var7; var37++) {
            var35[var37].baseX = var36;
            var36 += var35[var37].width + var10;
         }

         KineticLyrics.KineticLine var38 = new KineticLyrics.KineticLine();
         var38.words = var35;
         var38.totalWidth = var11;
         var38.lineEndMs = var0.end;
         var38.parity = var1;
         return var38;
      } else {
         return null;
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   static {
      for (int var0 = 0; var0 < 42; var0++) {
         PARTICLES[var0] = new KineticLyrics.SparkleParticle();
      }
   }

   private static final class KineticLine {
      KineticLyrics.KineticWord[] words;
      float totalWidth;
      long lineEndMs;
      int parity;
      float yOffset = 10.0F;
      float slotScale = 0.96F;
      float slotAlpha = 1.0F;
      boolean exiting = false;
      float exitAge = 0.0F;

      void startExit() {
         if (!this.exiting) {
            this.exiting = true;
            this.exitAge = 0.0F;

            for (int var1 = 0; var1 < this.words.length; var1++) {
               if (!this.words[var1].revealed) {
                  this.words[var1].revealed = true;
                  this.words[var1].revealAge = 0.4F;
               }
            }
         }
      }
   }

   private static final class KineticWord {
      String text;
      class_5250 wordText;
      String[] charStrs;
      class_5250[] charTexts;
      float[] charRelX;
      int charGlobalStart;
      float baseX;
      float width;
      long revealMs;
      long endMs;
      boolean revealed;
      float revealAge;
      float exitVx;
      float exitVy;
      boolean scatterSpawned;
   }

   private static final class SparkleParticle {
      boolean active;
      float relX;
      float relY;
      float vx;
      float vy;
      float age;
      float life;
      boolean isStar;
      float size;
      float phase;
      int color;
   }
}
