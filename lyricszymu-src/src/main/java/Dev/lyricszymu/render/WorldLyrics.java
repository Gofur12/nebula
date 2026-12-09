package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.mixin.GameRendererAccessor;
import Dev.lyricszymu.perf.AutoPerf;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WorldLyrics {
   private static final float ENTER_MS = 300.0F;
   private static final float EXIT_MS = 650.0F;
   private static final double SKY_DIST = 48.0;
   private static final int LIGHT = 15728880;
   private static final List<WorldLyrics.Placed> visible = new ArrayList<>();
   private static final Set<Long> shown = new HashSet<>();
   private static long lastT = -1L;
   private static long songSeq = -1L;
   private static float pauseFade = 1.0F;
   private static float baseYaw;
   private static final double[] P = new double[4];
   private static int layer;
   private static boolean ghostNow;
   private static float layerStep = 0.06F;
   private static final String[] NOTES = new String[]{
      "\u266a \u266b", "\u266b \u266a \u266c", "\u266a \u266b \u266a", "\u266c \u266a", "\u266b \u266a \u266b \u266a"
   };
   private static final long NOTE_EVERY = 1700L;
   private static Lyrics.Line noteLine;
   private static long noteSlot = -1L;
   private static long noteSong = -1L;
   private static Set<WorldLyrics.Placed> ghostOnly;

   private WorldLyrics() {
   }

   static void onEvent(MediaManager.Event var0) {
      if (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP) {
         visible.clear();
         shown.clear();
         AirLyrics.clear();
         World3DLyrics.onEvent(var0);
      }
   }

   public static void clear() {
      visible.clear();
      shown.clear();
      AirLyrics.clear();
      World3DLyrics.clear();
   }

   static double skyDistance() {
      return skyDist();
   }

   private static boolean chunked(LZConfig var0) {
      return var0.lyricsStyle == LZConfig.LyricsStyle.FLOATING || skyWords(var0);
   }

   private static boolean skyWords(LZConfig var0) {
      return var0.lyricsStyle == LZConfig.LyricsStyle.SKY && var0.skyWords;
   }

   private static boolean inWorld(LZConfig var0) {
      return var0.lyricsStyle != LZConfig.LyricsStyle.SCREEN;
   }

   private static List<int[]> chunks(Lyrics.Line var0, LZConfig var1, long var2) {
      ArrayList var4 = new ArrayList();
      int var5 = var0.words.size();
      if (!chunked(var1)) {
         var4.add(new int[]{0, var5});
         return var4;
      } else {
         int var6 = 0;

         for (int var7 = 0; var6 < var5; var7++) {
            float var8 = rnd(var2, 300 + var7);
            byte var9 = 1;
            int var10 = Math.min(var5, var6 + var9);
            var4.add(new int[]{var6, var10});
            var6 = var10;
         }

         return var4;
      }
   }

   static void tick() {
      MediaManager var1 = MediaManager.get();
      LZConfig var2 = ConfigManager.get();
      if (var2.lyricsStyle == LZConfig.LyricsStyle.WORLD_3D) {
         visible.clear();
         World3DLyrics.tick();
      } else if (AirLyrics.handles(var2)) {
         visible.clear();
      } else {
         Lyrics var3 = var1.lyrics();
         long var4 = var1.position();
         if (var1.songSeq() != songSeq) {
            songSeq = var1.songSeq();
            shown.clear();
            visible.clear();
            baseYaw = Proj.yaw;
         }

         boolean var0;
         boolean var6 = var0 = var1.isPlaybackReady();
         pauseFade = Anim.approach(pauseFade, var0 ? 1.0F : 0.0F, var0 ? 4.0F : 1.1F);
         boolean var7 = var3 == null || var3.lines.isEmpty();
         boolean var8 = var2.musicNotes && (!var7 || var1.lyricsState() == MediaManager.LyricsState.NOT_FOUND);
         if (var1.hasPlaybackStarted() && var4 >= 0L && (!var7 || var8)) {
            if (lastT >= 0L && var4 < lastT - 1500L) {
               visible.clear();
               shown.clear();
            }

            lastT = var4;
            Lyrics.Line var10 = var7 ? null : var3.lastStartedBefore(var4);
            boolean var11 = var2.lyricsStyle == LZConfig.LyricsStyle.SKY && !var2.skyWords;
            if (var8 && var6 && quiet(var3, var10, var4)) {
               var10 = noteLine(var4);
            }

            if (var0 && var10 != null && (float)var4 < (float)var10.end + 650.0F && var4 - var10.start < 6000L && !var10.words.isEmpty()) {
               long var13 = var10.index * 7919L + songSeq * 104729L;

               for (int[] var16 : chunks(var10, var2, var13)) {
                  if (find(var10, var16[0]) == null && !shown.contains(var10.index * 1000L + var16[0])) {
                     long var17 = var10.words.get(var16[0]).start;
                     if ((!chunked(var2) || var4 >= var17 - 80L) && (!chunked(var2) || var4 <= var10.words.get(var16[1] - 1).end + 1200L)) {
                        shown.add(var10.index * 1000L + var16[0]);
                        WorldLyrics.Placed var19 = new WorldLyrics.Placed(var10, var16[0], var16[1], var13 + var16[0] * 613L);
                        place(var19, var2);
                        if (var16[0] == 0) {
                           for (WorldLyrics.Placed var21 : visible) {
                              if ((var10.index >= 0 || var21.line.index >= 0)
                                 && (!var11 || var10.index % 2 != 1 || var21.line.index != var10.index - 1)
                                 && var21.exitAt < 0L
                                 && var21.line != var10) {
                                 var21.exitAt = var2.maxLines <= 1
                                    ? Math.min(var21.exitAt >= 0L ? var21.exitAt : var4, var4)
                                    : (
                                       chunked(var2)
                                          ? Math.max(var21.lastEnd(), Math.min(var4, var10.start) + 250L)
                                          : Math.max(var21.line.start, Math.min(var4, var10.start))
                                    );
                              }
                           }
                        }

                        visible.add(var19);
                     }
                  }
               }
            }

            int var23 = var2.maxLines <= 1 ? 1 : (chunked(var2) ? Math.max(2, var2.maxLines * 3) : Math.max(var11 ? 2 : 1, var2.maxLines));
            int var14 = 0;

            for (int var24 = visible.size() - 1; var24 >= 0; var24--) {
               WorldLyrics.Placed var18 = visible.get(var24);
               if (var18.exitAt < 0L) {
                  long var32 = var2.maxLines <= 1 ? 180L : (chunked(var2) ? (var2.lyricsStyle == LZConfig.LyricsStyle.FLOATING ? 900L : 1500L) : 600L);
                  if (++var14 > var23) {
                     var18.exitAt = var4;
                  } else {
                     long var34 = var18.line.index >= 0 ? var18.line.end : 0L;
                     if (var11 && !var7 && var18.line.index >= 0 && var18.line.index % 2 == 0 && var18.line.index + 1 < var3.lines.size()) {
                        var34 = Math.max(var34, var3.lines.get(var18.line.index + 1).end);
                     }

                     long var26;
                     if (var4 > (var26 = Math.max(var18.lastEnd() + var32, var34))) {
                        var18.exitAt = var26;
                     }
                  }
               }
            }

            float var25 = Math.max(0.3F, var2.animSpeed);
            Iterator var27 = visible.iterator();

            while (var27.hasNext()) {
               WorldLyrics.Placed var28 = (WorldLyrics.Placed)var27.next();
               boolean var30 = var28.exitAt >= 0L && (float)var4 > (float)var28.exitAt + 650.0F / var25 + (float)(60L * var28.n());
               if (var30 || var28.lookedAway && var28.viewVis < 0.02F) {
                  var27.remove();
               }
            }

            if (!(pauseFade < 0.01F)) {
               Themes.Theme var29 = Themes.current();
               if (inWorld(var2)) {
                  for (WorldLyrics.Placed var33 : visible) {
                     update(var33, var4, var2, var29);
                  }
               }
            }
         } else {
            visible.clear();
         }
      }
   }

   static void render(GuiGraphics var0) {
      LZConfig var1 = ConfigManager.get();
      if (!(pauseFade < 0.01F) && !visible.isEmpty()) {
         if (!inWorld(var1)) {
            long var2 = MediaManager.get().position();
            float var4 = Math.max(0.3F, var1.animSpeed);
            Themes.Theme var5 = Themes.current();

            for (WorldLyrics.Placed var7 : visible) {
               drawScreen(var0, var7, var2, var1, var5, var4);
            }
         }
      }
   }

   private static void update(WorldLyrics.Placed var0, long var1, LZConfig var3, Themes.Theme var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var3.lyricsStyle == LZConfig.LyricsStyle.SKY) {
         if (++var0.occlTick % 10 == 1 && var5.level != null) {
            BlockPos var6 = BlockPos.containing(Proj.cx, Proj.cy, Proj.cz);
            boolean var7 = !var3.showUnderground && !var5.level.canSeeSky(var6.above()) && var5.level.getBrightness(LightLayer.SKY, var6) < 4;
            var0.occl = var7 ? 0.0F : 1.0F;
         }

         var0.viewVis = 1.0F;
      } else {
         double[] var24 = anchor(var0, var3);
         double var25 = var24[0] - Proj.cx;
         double var9 = var24[1] - Proj.cy;
         double var11 = var24[2] - Proj.cz;
         double var13 = Math.sqrt(var25 * var25 + var9 * var9 + var11 * var11);
         float var15 = (float)Math.toDegrees(Math.atan2(-var25, var11));
         float var16 = var13 < 1.0E-4 ? 0.0F : (float)(-Math.toDegrees(Math.asin(var9 / var13)));
         float var17 = Math.abs(wrap(var15 - Proj.yaw));
         float var18 = Math.abs(var16 - Proj.pitch);
         boolean var19 = var17 < 52.0F && var18 < 42.0F && var13 < 24.0F * Math.max(1.0F, var3.lyricsDistance) + 4.0F;
         if (var3.lyricsStyle == LZConfig.LyricsStyle.WALL) {
            var19 = var13 < 40.0;
         }

         if (!var19 && var0.viewVis > 0.5F) {
            var0.lookedAway = true;
         }

         var0.viewVis = Anim.approach(var0.viewVis, var19 && !var0.lookedAway ? 1.0F : 0.0F, var0.lookedAway ? 9.0F : 12.0F);
         if (++var0.occlTick % 6 == 1 && var5.level != null && var5.player != null) {
            Vec3 var21 = new Vec3(Proj.cx, Proj.cy, Proj.cz);
            Vec3 var22 = new Vec3(var24[0], var24[1], var24[2]);
            BlockHitResult var23 = var5.level.clip(new ClipContext(var21, var22, Block.VISUAL, Fluid.NONE, var5.player));
            var0.occl = 1.0F;
         }

         if (var3.lyricsStyle == LZConfig.LyricsStyle.WALL) {
            var0.occl = 1.0F;
         }
      }

      var0.occlVis = Anim.approach(var0.occlVis, var0.occl, 6.0F);
   }

   private static double[] anchor(WorldLyrics.Placed var0, LZConfig var1) {
      if (var1.lyricsStyle == LZConfig.LyricsStyle.SKY && !var1.viewLock) {
         return new double[]{var0.ax, var0.ay, var0.az};
      } else if (var1.lyricsStyle == LZConfig.LyricsStyle.SKY) {
         float var5 = var1.viewLock ? Proj.yaw + var0.yaw : var0.yaw;
         float var3 = var1.viewLock ? Proj.pitch + var0.pitch : var0.pitch;
         double[] var4 = Proj.dir(var5, var3);
         return new double[]{Proj.cx + var4[0] * 48.0, Proj.cy + var4[1] * 48.0, Proj.cz + var4[2] * 48.0};
      } else if (var1.viewLock) {
         double[] var2 = Proj.dir(Proj.yaw + var0.yaw, Proj.pitch + var0.pitch);
         return new double[]{Proj.cx + var2[0] * var0.dist, Proj.cy + var2[1] * var0.dist, Proj.cz + var2[2] * var0.dist};
      } else {
         return new double[]{var0.ax, var0.ay, var0.az};
      }
   }

   private static Quaternionf facing(WorldLyrics.Placed var0, LZConfig var1) {
      if (var0.surf != null) {
         return new Quaternionf(var0.surf);
      } else {
         float var2;
         float var3;
         if (var1.viewLock) {
            var3 = Proj.yaw + var0.yaw;
            var2 = Proj.pitch + var0.pitch;
         } else {
            var3 = var0.yaw;
            var2 = var0.pitch;
         }

         if (var1.lyricsStyle == LZConfig.LyricsStyle.SKY) {
            var3 += var0.turn;
         }

         var2 = Math.max(-35.0F, Math.min(35.0F, var2));
         return new Quaternionf().rotationYXZ((float) Math.PI - (float)Math.toRadians(var3), -((float)Math.toRadians(var2)), 0.0F);
      }
   }

   private static float em(WorldLyrics.Placed var0, LZConfig var1) {
      if (var1.lyricsStyle == LZConfig.LyricsStyle.SKY) {
         return (float)(150.0 * Math.tan(Math.toRadians(3.1))) * var1.lyricsScale;
      } else {
         return var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING
            ? (float)(0.0765 * Math.max(2.5, (double)var0.sizeDist)) * var1.lyricsScale * var0.fit
            : (float)(0.085 * Math.max(2.5, var0.dist)) * var1.lyricsScale * var0.fit;
      }
   }

   public static boolean lateForShaders() {
      LZConfig var0 = ConfigManager.get();
      return IrisCompat.shadersOn() && var0.lyricsStyle != LZConfig.LyricsStyle.WALL && var0.lyricsStyle != LZConfig.LyricsStyle.WORLD_3D;
   }

   public static void renderWorld(PoseStack var0, MultiBufferSource var1) {
      renderWorld(var0, var1, false);
   }

   public static void renderGhost(PoseStack var0, MultiBufferSource var1) {
      LZConfig var2 = ConfigManager.get();
      if (!lateForShaders()) {
         if (!AirLyrics.handles(var2)) {
            if (var2.lyricsStyle == LZConfig.LyricsStyle.FLOATING) {
               ghostOnly = playerCovers();
               if (ghostOnly.isEmpty()) {
                  return;
               }
            } else {
               if (var2.lyricsStyle != LZConfig.LyricsStyle.SKY) {
                  return;
               }

               ghostOnly = null;
            }

            try {
               renderWorld(var0, var1, true);
            } finally {
               ghostOnly = null;
            }
         }
      }
   }

   private static void renderWorld(PoseStack var0, MultiBufferSource var1, boolean var2) {
      LZConfig var3 = ConfigManager.get();
      if (var3.lyricsStyle == LZConfig.LyricsStyle.WORLD_3D) {
         if (!var2) {
            World3DLyrics.renderWorld(var0, (MultiBufferSource)var1);
         }
      } else if (AirLyrics.handles(var3)) {
         Minecraft var48 = Minecraft.getInstance();
         if (!var2 && var3.enabled && var3.lyricsShown() && !Hud.hideForScreenshot && var48.level != null && var48.player != null) {
            if (var1 == null) {
               var1 = var48.renderBuffers().bufferSource();
            }

            AutoPerf.begin();

            try {
               AirLyrics.render(var0, (MultiBufferSource)var1, lateForShaders() ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL);
            } finally {
               AutoPerf.end();
            }
         }
      } else if (var3.enabled && var3.lyricsShown() && inWorld(var3) && !Hud.hideForScreenshot && !visible.isEmpty() && !(pauseFade < 0.01F)) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.level != null && var4.player != null) {
            if (var1 == null) {
               var1 = var4.renderBuffers().bufferSource();
            }

            Camera var5 = var4.gameRenderer.getMainCamera();
            Vec3 var6 = var5.position();
            long var7 = MediaManager.get().position();
            float var9 = Math.max(0.3F, var3.animSpeed);
            Themes.Theme var10 = Themes.current();
            boolean var11 = var3.lyricsStyle == LZConfig.LyricsStyle.SKY;
            boolean var12 = var3.lyricsStyle == LZConfig.LyricsStyle.WALL;
            DisplayMode var13 = var12 ? DisplayMode.POLYGON_OFFSET : DisplayMode.NORMAL;
            if (lateForShaders() || var2) {
               var13 = DisplayMode.SEE_THROUGH;
            }

            ghostNow = var2;
            layerStep = var12 ? 0.004F : 0.06F;
            float var15 = var3.glow ? 0.65F : 0.0F;
            float var16 = var3.beatGlow ? Hud.beat : 0.0F;
            GpuBufferSlice var17 = null;
            if (var11) {
               try {
                  var17 = RenderSystem.getShaderFog();
                  FogRenderer var18 = ((GameRendererAccessor)var4.gameRenderer).lyricszymu$fogRenderer();
                  RenderSystem.setShaderFog(var18.getBuffer(FogMode.NONE));
               } catch (Throwable var47) {
                  var17 = null;
               }
            }

            for (WorldLyrics.Placed var19 : visible) {
               if (!var2 || ghostOnly == null || ghostOnly.contains(var19)) {
                  if (!var2 && var3.lyricsStyle == LZConfig.LyricsStyle.FLOATING) {
                     var19.coverFade = Anim.approach(var19.coverFade, overPlayer(var19, var3) ? 0.35F : 1.0F, 6.0F);
                  }

                  String var20 = fontOf(var19, var3);
                  float var21 = (var2 ? 1.0F : var19.coverFade)
                     * pauseFade
                     * Hud.focusA
                     * var3.textOpacity
                     * var19.occlVis
                     * (var11 ? 1.0F : Anim.easeInOut(var19.viewVis))
                     * (var2 ? 0.3F : 1.0F);
                  if (!(var21 < 0.02F)) {
                     double[] var22 = anchor(var19, var3);
                     float var23 = em(var19, var3);
                     var0.pushPose();
                     var0.translate(var22[0] - var6.x, var22[1] - var6.y, var22[2] - var6.z);
                     Quaternionf var24 = facing(var19, var3);
                     var0.mulPose(var24);
                     if (!var12 && var19.surf == null) {
                        Vector3f var25 = var24.transform(new Vector3f(0.0F, 0.0F, 1.0F));
                        double var26 = var6.x - var22[0];
                        double var28 = var6.y - var22[1];
                        double var30 = var6.z - var22[2];
                        if (var25.x * var26 + var25.y * var28 + var25.z * var30 < 0.0) {
                           var0.mulPose(new Quaternionf().rotationY((float)Math.toRadians(180.0)));
                        }
                     }

                     var0.mulPose(new Quaternionf().rotationZ((float)Math.toRadians(-var19.tilt)));

                     for (int var50 = 0; var50 < var19.n(); var50++) {
                        Lyrics.Word var51 = var19.line.words.get(var19.w0 + var50);
                        float[] var27 = wordAnim(var19, var50, var51, var7, var3, var9);
                        if (var27 != null) {
                           float var52 = var27[0] * var21;
                           float var29 = var27[1];
                           float var53 = var27[2];
                           float var31 = var27[3];
                           double var32 = var12 ? 0.0 : Math.sin(Anim.seconds() * 1.6 + var50 * 0.9 + var19.seed) * (var11 ? 0.02 : 0.04);
                           float var34 = var19.wsize[var50] * var31;
                           var0.pushPose();
                           var0.translate((var19.wx0[var50] + var29) * var23, -(var19.wy0[var50] + var53 + (float)var32) * var23, 0.0F);
                           if (var19.wrot[var50] != 0.0F) {
                              var0.mulPose(new Quaternionf().rotationZ((float)Math.toRadians(-var19.wrot[var50])));
                           }

                           float var35 = var23 * var34 / Fonts.height(var20);
                           var0.scale(var35, -var35, var35);
                           if (var12) {
                              layerStep = 0.006F / Math.max(1.0E-4F, var35);
                           }

                           boolean var36 = var7 >= var51.start && var7 < var51.end + 80L;
                           float var37 = var15 + (var36 ? 0.35F : 0.0F) + var16 * 0.5F;
                           String var38 = Lyrics.show(var51.text);
                           Matrix4f var39 = var0.last().pose();
                           if (var27[4] < 1.0F && !var38.isEmpty()) {
                              String var40 = var38.substring(0, Math.max(1, (int)Math.ceil(var38.length() * var27[4])));
                              Font var41 = Minecraft.getInstance().font;
                              float var42 = Fonts.height(var20);
                              float var43 = (Fonts.unitWidth(var40, var20, var41) - Fonts.unitWidth(var38, var20, var41)) * var42 / 2.0F;
                              var39 = new Matrix4f(var39).translate(var43, 0.0F, 0.0F);
                              var38 = var40;
                           }

                           neon3d(var39, var38, var20, var10, var52, var3.twoColor, var37, (MultiBufferSource)var1, var13);
                           var0.popPose();
                        }
                     }

                     var0.popPose();
                  }
               }
            }

            if (var1 instanceof BufferSource) {
               ((BufferSource)var1).endBatch();
            }

            if (var17 != null) {
               RenderSystem.setShaderFog(var17);
            }
         }
      }
   }

   private static void neon3d(
      Matrix4f var0, String var1, String var2, Themes.Theme var3, float var4, boolean var5, float var6, MultiBufferSource var7, DisplayMode var8
   ) {
      Font var9 = Minecraft.getInstance().font;
      layer = 0;
      MutableComponent var10 = Fonts.text(var1, var2);
      float var11 = Fonts.height(var2);
      float var12 = Fonts.unitWidth(var1, var2, var9) * var11;
      float var13 = -var12 / 2.0F;
      float var14 = -var11 / 2.0F + var11 * Fonts.yShift(var2, ConfigManager.get().allCaps);
      float var15 = var11 * 0.055F;
      if (ghostNow) {
         draw(var9, var10, var13, var14, Col.alpha(var3.main(), var4), var0, var7, var8);
      } else {
         int var16 = ConfigManager.get().textShadow;
         boolean var17 = ConfigManager.get().textStyle == LZConfig.TextStyle.CLEAN;
         int var18 = ConfigManager.get().shadowColor;
         if (var16 == 1) {
            int var19 = var18 != 0 ? var18 | 0xFF000000 : (var17 ? -15396054 : Col.darken(var3.a(), 0.75F));
            draw(var9, var10, var13 + var15 * 0.6F, var14 + var15 * 1.0F, Col.alpha(var19, var4), var0, var7, var8);
         } else if (var16 == 2) {
            int var25 = var18 != 0 ? var18 | 0xFF000000 : -16120302;
            draw(var9, var10, var13 + var15 * 1.3F, var14 + var15 * 2.0F, Col.alpha(var25, var4), var0, var7, var8);
            draw(var9, var10, var13 + var15 * 0.7F, var14 + var15 * 1.1F, Col.alpha(var25, var4), var0, var7, var8);
         }

         if (var17) {
            draw(var9, var10, var13, var14, Col.alpha(Col.lerp(var3.main(), -1, 0.2F), var4), var0, var7, var8);
            seeThrough(var9, var10, var13, var14, Col.lerp(var3.main(), -1, 0.2F), var4, var0, var7, var8);
         } else {
            float var26 = ConfigManager.get().twoColorStrength;
            if (var26 > 0.01F) {
               int var20 = ConfigManager.get().twoColorColor;
               int var21 = var20 != 0 ? var20 | 0xFF000000 : var3.a();
               int var22 = var20 != 0 ? var20 | 0xFF000000 : var3.b();
               float var23 = var15 * (0.35F + 0.65F * var26);
               float var24 = var4 * Math.min(1.0F, 0.3F + 0.7F * var26);
               draw(var9, var10, var13 - var23, var14 + var23 * 0.5F, Col.alpha(var21, var24), var0, var7, var8);
               draw(var9, var10, var13 + var23, var14 - var23 * 0.5F, Col.alpha(var22, var24), var0, var7, var8);
            }

            draw(var9, var10, var13, var14, Col.alpha(var3.main(), var4), var0, var7, var8);
            seeThrough(var9, var10, var13, var14, var3.main(), var4, var0, var7, var8);
         }
      }
   }

   private static void seeThrough(
      Font var0, Component var1, float var2, float var3, int var4, float var5, Matrix4f var6, MultiBufferSource var7, DisplayMode var8
   ) {
      if (var8 == DisplayMode.NORMAL) {
         draw(var0, var1, var2, var3, Col.alpha(var4, var5 * 0.32F), var6, var7, DisplayMode.SEE_THROUGH);
      }
   }

   private static void draw(Font var0, Component var1, float var2, float var3, int var4, Matrix4f var5, MultiBufferSource var6, DisplayMode var7) {
      Matrix4f var8 = new Matrix4f(var5).translate(0.0F, 0.0F, layerStep * layer++);
      if (var4 >>> 24 >= 26) {
         var0.drawInBatch(var1, var2, var3, var4, false, var8, var6, var7, 0, 15728880);
      }
   }

   private static float[] wordAnim(WorldLyrics.Placed var0, int var1, Lyrics.Word var2, long var3, LZConfig var5, float var6) {
      float var11 = Anim.progress(var3, var2.start - 40L, (float)(var2.start - 40L) + 300.0F / var6);
      if (var11 <= 0.0F) {
         return null;
      } else {
         float var12 = 0.0F;
         float var13 = 0.0F;
         float var14 = 1.0F;
         float var15 = 1.0F;
         float var10;
         switch (var5.enterAnim) {
            case NEON:
               float var21 = (float)(var3 - (var2.start - 40L)) * var6;
               var10 = Anim.clamp01(var21 / 140.0F);
               var14 = 1.0F + 0.22F * (1.0F - Anim.easeOutCubic(Anim.clamp01(var21 / 240.0F)));
               var15 = Anim.clamp01(var21 / 230.0F);
               break;
            case FADE:
               var10 = Anim.easeInOut(var11);
               break;
            case RISE:
               float var20;
               var10 = var20 = Anim.easeOutCubic(var11);
               var13 = (1.0F - var20) * 0.9F;
               break;
            default:
               float var16 = Anim.easeOutBack(var11);
               var10 = Anim.easeOutCubic(var11);
               var13 = (1.0F - Anim.easeOutCubic(var11)) * 0.45F;
               var14 = 0.82F + 0.18F * var16;
         }

         if (var0.exitAt >= 0L) {
            long var22 = var0.exitAt + 55L * var1;
            float var9 = Anim.progress(var3, var22, (float)var22 + 650.0F / var6);
            if (var9 >= 1.0F) {
               return null;
            }

            float var18 = Anim.easeInCubic(var9);
            var10 *= 1.0F - Anim.easeInOut(var9);
            switch (var5.exitAnim) {
               case FLOAT_UP:
                  var13 -= var18 * 1.6F;
                  var14 *= 1.0F + var18 * 0.08F;
                  break;
               case DRIFT:
                  var12 += var18 * 1.8F * (rnd(var0.seed, 90) > 0.5F ? 1 : -1);
                  var13 -= var18 * 0.35F;
            }
         }

         long var7;
         if (var0.w0 + var1 == var0.line.words.size() - 1
            && var3 >= var2.start
            && (var7 = Math.max(var2.end, var0.line.end) - var2.start) >= 650L
            && var3 < var2.start + var7 + 300L) {
            float var23 = (float)((var3 - var2.start) % 860L) / 860.0F;
            float var17 = (float)(Math.exp(-Math.pow((var23 - 0.08F) / 0.05F, 2.0)) + 0.55 * Math.exp(-Math.pow((var23 - 0.27F) / 0.05F, 2.0)));
            float var19 = Anim.clamp01((float)(var3 - var2.start) / 200.0F);
            var14 *= 1.0F + 0.085F * var17 * var19;
         }

         return new float[]{var10, var12, var13, var14, var15};
      }
   }

   private static double clearance(float var0, float var1, double var2) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.level != null && var4.player != null) {
         Vec3 var5 = new Vec3(Proj.cx, Proj.cy, Proj.cz);
         double[] var6 = Proj.dir(var0, var1);
         Vec3 var7 = new Vec3(Proj.cx + var6[0] * var2, Proj.cy + var6[1] * var2, Proj.cz + var6[2] * var2);
         BlockHitResult var8 = var4.level.clip(new ClipContext(var5, var7, Block.VISUAL, Fluid.NONE, var4.player));
         return var8.getType() != Type.BLOCK ? var2 : var8.getLocation().distanceTo(var5);
      } else {
         return var2;
      }
   }

   private static WorldLyrics.Placed findIndex(int var0) {
      for (WorldLyrics.Placed var2 : visible) {
         if (var2.line.index == var0) {
            return var2;
         }
      }

      return null;
   }

   private static double skyDist() {
      Minecraft var0 = Minecraft.getInstance();
      double var1 = var0.gameRenderer.getDepthFar() * 0.85;
      return Math.max(20.0, Math.min(var1, (double)ConfigManager.get().skyDistance));
   }

   private static double cloudY() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.level != null && var0.options.getCloudsType() != CloudStatus.OFF && var0.level.dimensionType().hasSkyLight()) {
         try {
            Float var1 = (Float)var0.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_HEIGHT, new Vec3(Proj.cx, Proj.cy, Proj.cz));
            return var1 == null ? Double.NaN : var1.floatValue();
         } catch (Throwable var2) {
            return 192.33;
         }
      } else {
         return Double.NaN;
      }
   }

   private static int blocked(float var0, float var1, double var2, float var4) {
      int var5 = 0;
      if (clearance(var0, var1, var2) < var2 - 0.3) {
         var5++;
      }

      if (clearance(var0 - var4, var1, var2) < var2 - 0.3) {
         var5++;
      }

      if (clearance(var0 + var4, var1, var2) < var2 - 0.3) {
         var5++;
      }

      return var5;
   }

   private static boolean inClouds(float var0, double var1, double var3) {
      if (Double.isNaN(var3)) {
         return false;
      } else {
         double var5 = Proj.cy + Proj.dir(0.0F, var0)[1] * var1;
         return Math.abs(var5 - var3) < 6.0;
      }
   }

   static float wrap(float var0) {
      var0 %= 360.0F;
      if (var0 > 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   private static boolean quiet(Lyrics var0, Lyrics.Line var1, long var2) {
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

   private static Lyrics.Line noteLine(long var0) {
      long var2 = var0 / 1700L;
      if (var2 != noteSlot || noteSong != songSeq || noteLine == null) {
         noteSlot = var2;
         noteSong = songSeq;
         long var4 = var2 * 1700L;
         noteLine = Lyrics.Line.notes(-1 - (int)(var2 % 100000L), NOTES[(int)(var2 % NOTES.length)], var4, var4 + 2900L);
      }

      return noteLine;
   }

   private static String fontOf(WorldLyrics.Placed var0, LZConfig var1) {
      return var0.line.index < 0 ? "minecraft" : var1.font;
   }

   private static WorldLyrics.Placed find(Lyrics.Line var0, int var1) {
      for (WorldLyrics.Placed var3 : visible) {
         if (var3.line == var0 && var3.w0 == var1) {
            return var3;
         }
      }

      return null;
   }

   private static float rnd(long var0, int var2) {
      return Anim.hash01(var0 * 31L + var2);
   }

   private static boolean overPlayer(WorldLyrics.Placed var0, LZConfig var1) {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.level != null && var6.player != null) {
         boolean var7 = !var6.options.getCameraType().isFirstPerson();
         double[] var8 = anchor(var0, var1);
         double var9 = var8[0] - Proj.cx;
         double var2;
         double var4;
         double var11 = Math.sqrt(var9 * var9 + (var4 = var8[1] - Proj.cy) * var4 + (var2 = var8[2] - Proj.cz) * var2);
         if (var11 < 0.001) {
            return false;
         } else {
            float var13 = (float)Math.toDegrees(Math.atan2(-var9, var2));
            float var14 = (float)(-Math.toDegrees(Math.asin(var4 / var11)));
            float var15 = (float)(var0.dist / var11);

            for (Player var17 : var6.level.players()) {
               AABB var18;
               Vec3 var19;
               double var20;
               if ((var17 != var6.player || var7)
                  && !((var20 = (var19 = (var18 = var17.getBoundingBox()).getCenter().subtract(Proj.cx, Proj.cy, Proj.cz)).length()) > 48.0)
                  && !(var20 < 0.3)
                  && !(var20 < var11)) {
                  float var22 = (float)Math.toDegrees(Math.atan2(-var19.x, var19.z));
                  float var23 = (float)(-Math.toDegrees(Math.asin(var19.y / var20)));
                  float var24 = (float)Math.toDegrees(Math.atan(var18.getXsize() * 0.5 / var20));
                  float var25 = (float)Math.toDegrees(Math.atan(var18.getYsize() * 0.5 / var20));
                  if (Math.abs(wrap(var13 - var22)) < var24 + var0.angW * var15 && Math.abs(var14 - var23) < var25 + var0.angH * var15) {
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static Set<WorldLyrics.Placed> playerCovers() {
      HashSet var0 = new HashSet();
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         LZConfig var2 = ConfigManager.get();
         Vec3 var3 = new Vec3(Proj.cx, Proj.cy, Proj.cz);
         boolean var4 = !var1.options.getCameraType().isFirstPerson();

         for (Player var6 : var1.level.players()) {
            AABB var7;
            Vec3 var8;
            double var9;
            if ((var6 != var1.player || var4)
               && !((var9 = (var8 = (var7 = var6.getBoundingBox()).getCenter().subtract(var3)).length()) > 48.0)
               && !(var9 < 0.3)) {
               float var11 = (float)Math.toDegrees(Math.atan2(-var8.x, var8.z));
               float var12 = (float)(-Math.toDegrees(Math.asin(var8.y / var9)));
               float var13 = (float)Math.toDegrees(Math.atan(var7.getXsize() * 0.5 / var9));
               float var14 = (float)Math.toDegrees(Math.atan(var7.getYsize() * 0.5 / var9));

               for (WorldLyrics.Placed var16 : visible) {
                  double[] var21 = anchor(var16, var2);
                  double var22 = var21[0] - Proj.cx;
                  double var17;
                  double var19;
                  double var24 = Math.sqrt(var22 * var22 + (var19 = var21[1] - Proj.cy) * var19 + (var17 = var21[2] - Proj.cz) * var17);
                  if (!(var24 < var9)) {
                     float var26 = (float)Math.toDegrees(Math.atan2(-var22, var17));
                     float var27 = (float)(-Math.toDegrees(Math.asin(var19 / var24)));
                     float var28 = (float)Math.toDegrees(Math.atan(1.6 / var24));
                     float var29 = (float)Math.toDegrees(Math.atan(0.5 / var24));
                     if (Math.abs(wrap(var26 - var11)) < var13 + var28 && Math.abs(var27 - var12) < var14 + var29) {
                        var0.add(var16);
                     }
                  }
               }
            }
         }

         return var0;
      } else {
         return var0;
      }
   }

   private static List<float[]> avoidBoxes() {
      ArrayList var1 = new ArrayList();
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null && var2.player != null) {
         Vec3 var3 = new Vec3(Proj.cx, Proj.cy, Proj.cz);
         ArrayList var4 = new ArrayList();

         for (Entity var6 : var2.level.players()) {
            if (var6 != var2.player) {
               var4.add(var6);
            }
         }

         Entity var16 = var2.crosshairPickEntity;
         LivingEntity var0;
         if (var16 instanceof LivingEntity && !var4.contains(var0 = (LivingEntity)var16)) {
            var4.add(var0);
         }

         for (Object var7x : var4) {
             Entity var7 = (Entity)var7x;
            AABB var8 = var7.getBoundingBox();
            Vec3 var9 = var8.getCenter().subtract(var3);
            double var10 = var9.length();
            if (!(var10 > 40.0) && !(var10 < 0.3)) {
               float var12 = (float)Math.toDegrees(Math.atan2(-var9.x, var9.z));
               float var13 = (float)(-Math.toDegrees(Math.asin(var9.y / var10)));
               float var14 = (float)Math.toDegrees(Math.atan((var8.getXsize() * 0.5 + 0.9) / var10));
               float var15 = (float)Math.toDegrees(Math.atan((var8.getYsize() * 0.5 + 1.0) / var10));
               var1.add(new float[]{var12, var13, var14, var15});
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static float crowd(Vec3 var0) {
      float var1 = 0.0F;

      for (WorldLyrics.Placed var3 : visible) {
         double var4 = Math.sqrt((var3.ax - var0.x) * (var3.ax - var0.x) + (var3.ay - var0.y) * (var3.ay - var0.y) + (var3.az - var0.z) * (var3.az - var0.z));
         if (var4 < 3.5) {
            var1 += (float)(3.5 - var4) * 160.0F;
         }
      }

      return var1;
   }

   private static boolean empty(Minecraft var0, BlockPos var1) {
      return var0.level.getBlockState(var1).getCollisionShape(var0.level, var1).isEmpty() && var0.level.getFluidState(var1).isEmpty();
   }

   private static boolean solid(Minecraft var0, BlockPos var1) {
      return !var0.level.getBlockState(var1).getCollisionShape(var0.level, var1).isEmpty() || !var0.level.getFluidState(var1).isEmpty();
   }

   private static void wallPlace(WorldLyrics.Placed var0, long var1) {
      Minecraft var3 = Minecraft.getInstance();
      Vec3 var4 = new Vec3(Proj.cx, Proj.cy, Proj.cz);
      Vec3 var5 = null;
      Vec3 var6 = null;
      Quaternionf var7 = null;
      float var8 = -1.0E9F;
      if (var3.level != null && var3.player != null) {
         for (int var13 = 0; var13 < 10; var13++) {
            float var12 = Proj.yaw + (var13 == 0 ? 0.0F : (rnd(var1, 200 + var13 * 2) * 2.0F - 1.0F) * 35.0F);
            double[] var15 = Proj.dir(
               var12, Math.max(-30.0F, Math.min(25.0F, Proj.pitch * 0.5F + (var13 == 0 ? 0.0F : (rnd(var1, 201 + var13 * 2) - 0.5F) * 24.0F)))
            );
            BlockHitResult var11 = var3.level
               .clip(new ClipContext(var4, var4.add(var15[0] * 16.0, var15[1] * 16.0, var15[2] * 16.0), Block.COLLIDER, Fluid.ANY, var3.player));
            if (var11.getType() == Type.BLOCK) {
               Direction var16 = var11.getDirection();
               double var17 = var11.getLocation().distanceTo(var4);
               if (var16.getAxis().isHorizontal() && !(var17 < 2.5)) {
                  Vec3 var10 = new Vec3(var16.getStepX(), 0.0, var16.getStepZ());
                  Vec3 var19 = new Vec3(var10.z, 0.0, -var10.x);
                  float var9 = 1000.0F - (float)Math.abs(var17 - 6.0) * 20.0F - Math.abs(wrap(var12 - Proj.yaw)) * 2.0F - crowd(var11.getLocation());

                  for (int var20 = -2; var20 <= 2; var20++) {
                     if (var20 != 0) {
                        Vec3 var21 = var11.getLocation().add(var19.scale(var20 * 1.1));
                        BlockPos var22 = BlockPos.containing(var21.subtract(var10.scale(0.5)));
                        BlockPos var23 = BlockPos.containing(var21.add(var10.scale(0.5)));
                        boolean var24 = !var3.level.getBlockState(var22).isAir() && empty(var3, var23);
                        if (!var24) {
                           var9 -= Math.abs(var20) == 1 ? 260.0F : 120.0F;
                        }
                     }
                  }

                  if (var9 > var8) {
                     var8 = var9;
                     var6 = var10;
                     var5 = var11.getLocation().add(var10.scale(0.04));
                     float var35 = (float)Math.toDegrees(Math.atan2(var10.x, -var10.z));
                     var7 = new Quaternionf().rotationYXZ((float) Math.PI - (float)Math.toRadians(var35), 0.0F, 0.0F);
                  }
               }
            }
         }

         if (var5 == null) {
            float var31 = -1.0E9F;

            for (int var14 = 0; var14 < 8; var14++) {
               float var30 = Proj.yaw + (var14 == 0 ? 0.0F : (rnd(var1, 230 + var14 * 2) * 2.0F - 1.0F) * 25.0F);
               double var32 = 4.5 + rnd(var1, 231 + var14 * 2) * 2.5;
               double[] var33 = Proj.dir(var30, 0.0F);
               Vec3 var28 = var4.add(var33[0] * var32, 1.0, var33[2] * var32);
               BlockHitResult var18 = var3.level.clip(new ClipContext(var28, var28.add(0.0, -8.0, 0.0), Block.COLLIDER, Fluid.ANY, var3.player));
               if (var18.getType() == Type.BLOCK && var18.getDirection() == Direction.UP) {
                  Vec3 var34 = var18.getLocation().add(0.0, 0.04, 0.0);
                  BlockHitResult var29 = var3.level.clip(new ClipContext(var4, var34, Block.VISUAL, Fluid.NONE, var3.player));
                  if (var29.getType() != Type.BLOCK || !(var29.getLocation().distanceTo(var34) > 0.3)) {
                     float var25 = (var14 == 0 ? 50 : 0) - crowd(var34);
                     if (!(var25 <= var31)) {
                        var31 = var25;
                        var5 = var34;
                        var6 = new Vec3(0.0, 1.0, 0.0);
                        float var36 = (float)Math.toDegrees(Math.atan2(-(var34.x - var4.x), var34.z - var4.z));
                        var7 = new Quaternionf().rotationYXZ((float) Math.PI - (float)Math.toRadians(var36), -((float)Math.toRadians(90.0)), 0.0F);
                     }
                  }
               }
            }
         }
      }

      if (var5 == null) {
         double[] var26 = Proj.dir(Proj.yaw, Math.max(-20.0F, Math.min(20.0F, Proj.pitch)));
         var5 = var4.add(var26[0] * 6.0, var26[1] * 6.0, var26[2] * 6.0);
      }

      var0.ax = var5.x;
      var0.ay = var5.y;
      var0.az = var5.z;
      Vec3 var27 = var5.subtract(var4);
      var0.dist = Math.max(2.5, var27.length());
      var0.yaw = (float)Math.toDegrees(Math.atan2(-var27.x, var27.z));
      var0.pitch = var0.dist < 1.0E-4 ? 0.0F : (float)(-Math.toDegrees(Math.asin(var27.y / var27.length())));
      var0.surf = var7;
      var0.surfN = var7 == null ? null : var6;
      var0.fit = 1.0F;
   }

   private static void fitToSurface(WorldLyrics.Placed var0, LZConfig var1, float[] var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var0.surf != null && var0.surfN != null && var3.level != null) {
         float var4 = Float.MAX_VALUE;
         float var5 = -Float.MAX_VALUE;
         float var6 = Float.MAX_VALUE;
         float var7 = -Float.MAX_VALUE;

         for (int var8 = 0; var8 < var0.n(); var8++) {
            var4 = Math.min(var4, var0.wx0[var8] - var2[var8] / 2.0F);
            var5 = Math.max(var5, var0.wx0[var8] + var2[var8] / 2.0F);
            var6 = Math.min(var6, -var0.wy0[var8] - var0.wsize[var8] * 0.45F);
            var7 = Math.max(var7, -var0.wy0[var8] + var0.wsize[var8] * 0.45F);
         }

         if (!(var4 > var5)) {
            Vector3f var33 = var0.surf.transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f var9 = var0.surf.transform(new Vector3f(0.0F, 1.0F, 0.0F));
            Vec3 var10 = new Vec3(var33.x, var33.y, var33.z);
            Vec3 var11 = new Vec3(var9.x, var9.y, var9.z);
            Vec3 var12 = var0.surfN;
            Vec3 var13 = new Vec3(var0.ax, var0.ay, var0.az);
            float[] var14 = new float[]{1.0F, 0.8F, 0.65F, 0.5F};
            double[] var15 = new double[]{0.0, 0.5, -0.5, 1.0, -1.0, 1.5, -1.5, 2.0, -2.0, 3.0, -3.0};
            double[] var16 = new double[]{0.0, 1.0, -1.0};
            float[] var17 = var14;
            int var18 = var14.length;

            for (int var19 = 0; var19 < var18; var19++) {
               float var20;
               var0.fit = var20 = var17[var19];
               float var21 = em(var0, var1);

               for (double var25 : var16) {
                  for (double var30 : var15) {
                     Vec3 var32 = var13.add(var10.scale(var30)).add(var11.scale(var25));
                     if (fits(var3, var32, var10, var11, var12, var4 * var21, var5 * var21, var6 * var21, var7 * var21)) {
                        var0.ax = var32.x;
                        var0.ay = var32.y;
                        var0.az = var32.z;
                        return;
                     }
                  }
               }
            }

            var0.fit = 0.5F;
         }
      }
   }

   private static boolean fits(Minecraft var0, Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, double var5, double var7, double var9, double var11) {
      int var13 = Math.max(2, (int)Math.ceil((var7 - var5) / 0.45));
      int var14 = Math.max(1, (int)Math.ceil((var11 - var9) / 0.45));

      for (int var15 = 0; var15 <= var13; var15++) {
         double var16 = var5 + (var7 - var5) * var15 / var13;

         for (int var18 = 0; var18 <= var14; var18++) {
            double var19 = var9 + (var11 - var9) * var18 / var14;
            Vec3 var21 = var1.add(var2.scale(var16)).add(var3.scale(var19));
            BlockPos var22 = BlockPos.containing(var21.subtract(var4.scale(0.3)));
            BlockPos var23 = BlockPos.containing(var21.add(var4.scale(0.3)));
            if (!solid(var0, var22)) {
               return false;
            }

            if (!empty(var0, var23)) {
               return false;
            }
         }
      }

      return true;
   }

   private static void place(WorldLyrics.Placed var0, LZConfig var1) {
      long var13 = var0.seed;
      boolean var15 = var1.randomPosition;
      if (var1.followView || var1.viewLock) {
         ;
      }

      boolean var17 = var1.lyricsStyle == LZConfig.LyricsStyle.SKY;
      boolean var18 = var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING && IrisCompat.shadersOn();
      int var20 = var15 ? (var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING ? 40 : 12) : (!var17 && !var18 ? 1 : 8);
      double var21 = var1.lyricsStyle == LZConfig.LyricsStyle.SCREEN ? Double.NaN : cloudY();
      float var23 = -1.0E9F;
      float var24 = 0.0F;
      float var25 = 0.0F;
      float var26 = 0.5F;
      float var27 = 0.3F;
      float var28 = 6.0F;
      float var29 = 0.0F;
      float var30 = 0.0F;
      double var31 = 6.0;
      List var33 = var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING ? avoidBoxes() : List.of();

      for (int var12 = 0; var12 < var20; var12++) {
         float var42 = var15 ? rnd(var13, 100 + var12 * 3) * 2.0F - 1.0F : 0.0F;
         float var43 = var15 ? rnd(var13, 101 + var12 * 3) : 0.5F;
         float var44 = var15 ? rnd(var13, 102 + var12 * 3) : 0.5F;
         float var45 = 0.0F;
         float var11 = 0.0F;
         float var10 = 0.0F;
         float var9 = 0.0F;
         float var46 = 0.0F;
         float var47 = 0.0F;
         double var48 = 8.0;
         float var50 = 6.0F;
         float var8 = 1000.0F;
         switch (var1.lyricsStyle) {
            case SKY:
               if (var1.skyWords) {
                  var48 = skyDist();
                  var45 = Proj.yaw + var42 * 36.0F;
                  var11 = Math.max(-55.0F, Math.min(-4.0F, Proj.pitch * 0.5F - 16.0F + (var43 - 0.5F) * 30.0F));
                  int var41 = blocked(var45, var11, var48, 6.0F);
                  var8 -= var41 * 450;
                  if (inClouds(var11, var48, var21)) {
                     var8 -= 500.0F;
                  }
               } else {
                  var48 = skyDist();
                  float var68 = (float)Math.toDegrees(Math.atan(em(var0, var1) / var48));
                  float var92 = var68 * 2.0F;
                  float var87 = var68 * 1.9F;
                  int var6 = var0.line.index >= 0 ? (var0.line.index % 2 == 0 ? -1 : 1) : 0;
                  WorldLyrics.Placed var119 = var6 > 0 ? findIndex(var0.line.index - 1) : null;
                  if (var119 != null) {
                     if (var12 > 0) {
                        continue;
                     }

                     var46 = var119.pairYaw;
                     var47 = var119.pairPitch;
                     var8 += 5000.0F;
                  } else {
                     float var62 = var12 == 0 ? 0.0F : var42;
                     float var84 = var12 == 0 ? 0.5F : var43;
                     if (var12 == 0) {
                        var8 += 120.0F;
                     }

                     var46 = Proj.yaw + var62 * 14.0F;
                     var47 = Math.min(Proj.pitch - (8.0F + (var84 - 0.5F) * 6.0F) - (var12 >= var20 / 2 ? 4.0F : 0.0F), -3.0F - var87);
                  }

                  var45 = var46 + var6 * var92;
                  var11 = var47 + var6 * var87;
                  int var123 = blocked(var45, var11, var48, 8.0F);
                  var8 -= var123 * 450;
                  if (inClouds(var11, var48, var21)) {
                     var8 -= 500.0F;
                  }
               }
               break;
            case FLOATING:
               if (var18 && !var15) {
                  var42 = var12 == 0 ? 0.0F : rnd(var13, 100 + var12 * 3) * 2.0F - 1.0F;
                  var43 = var12 == 0 ? 0.5F : rnd(var13, 101 + var12 * 3);
                  var44 = var12 == 0 ? 0.5F : rnd(var13, 102 + var12 * 3);
                  if (var12 == 0) {
                     var8 += 120.0F;
                  }
               }

               var45 = !var1.followView && !var1.viewLock
                  ? Proj.yaw + (var42 < 0.0F ? -1.0F : 1.0F) * (8.0F + Math.abs(var42) * 26.0F)
                  : (var1.viewLock ? 0.0F : Proj.yaw) + var42 * 13.0F;
               float var38 = (var43 - 0.5F) * 26.0F;
               var11 = Math.max(-40.0F, Math.min(28.0F, (var1.viewLock ? 0.0F : Proj.pitch * 0.6F) + var38 - 9.0F));
               var48 = (var18 ? 4.5F + var44 * 2.5F : 5.0F + var44 * 2.5F) * Math.max(0.4F, Math.min(2.0F, var1.lyricsDistance));
               float var5 = var1.viewLock ? Proj.yaw + var45 : var45;
               float var51 = var1.viewLock ? Proj.pitch + var11 : var11;
               float var40 = Math.abs(wrap(var5 - Proj.yaw));
               float var39 = Math.abs(var51 - Proj.pitch);
               if (var40 < 4.0F && var39 < 3.0F) {
                  var8 -= 250.0F;
               }

               for (Object var53x : var33) {
                   float[] var53 = (float[])var53x;
                  float var54 = Math.abs(wrap(var5 - var53[0])) - var53[2] - 12.0F;
                  float var55 = Math.abs(var51 - var53[1]) - var53[3] - 6.0F;
                  if (var54 < 0.0F && var55 < 0.0F) {
                     var8 -= 4000.0F;
                  }
               }

               if (!var33.isEmpty() && var40 < 14.0F && var39 < 10.0F) {
                  var8 -= 1500.0F;
               }

               float var7 = (float)Math.toDegrees(Math.atan(2.8 / var48));
               int var122 = blocked(var5, var51, var48, var7);
               var8 -= var122 * 800;
               float var127 = (float)Math.toDegrees(Math.atan(0.7 / var48));
               int var131 = blocked(var5, var51 - var127, var48, var7) + blocked(var5, var51 + var127, var48, var7);
               var8 -= (var122 + var131) * 700;
               if (inClouds(var51, var48, var21)) {
                  var8 -= 500.0F;
               }

               var50 = (float)(var48 / Math.max(0.4F, Math.min(2.0F, var1.lyricsDistance)));
               double var36 = clearance(var5, var51, var48 + 4.0);
               if (var36 < var48 + 4.0) {
                  var8 -= 800.0F;
                  if (var36 < 2.2) {
                     var8 -= 700.0F;
                  }

                  var48 = Math.max(1.8, var36 - 0.8);
                  var8 -= (float)(8.0 - var36) * 10.0F;
               }
               break;
            case SCREEN:
               var10 = var1.screenLyricsX + (var15 ? var42 * 0.26F : 0.0F);
               var9 = var1.screenLyricsY + (var15 ? (var43 - 0.5F) * 0.24F : 0.0F);
               if (Math.abs(var10 - 0.5F) < 0.18F && Math.abs(var9 - 0.5F) < 0.12F) {
                  var9 = 0.32F;
               }
         }

         float var85 = 1000.0F;
         float var63 = 0.0F;

         for (WorldLyrics.Placed var124 : visible) {
            if (var124.exitAt < 0L || var1.lyricsStyle != LZConfig.LyricsStyle.SCREEN) {
               float var93;
               if (var1.lyricsStyle == LZConfig.LyricsStyle.SCREEN) {
                  float var88 = (var124.sx - var10) * 1.6F;
                  var63 = var124.sy - var9;
                  var93 = (float)Math.sqrt(var88 * var88 + var63 * var63) * 100.0F;
               } else {
                  var63 = var124.yaw;
                  float var35 = var124.pitch;
                  if (!var1.viewLock && var1.lyricsStyle != LZConfig.LyricsStyle.WALL) {
                     double var128 = var124.ax - Proj.cx;
                     double var133 = var124.ay - Proj.cy;
                     double var57 = var124.az - Proj.cz;
                     double var59 = Math.sqrt(var128 * var128 + var133 * var133 + var57 * var57);
                     if (var59 > 0.001) {
                        var63 = (float)Math.toDegrees(Math.atan2(-var128, var57));
                        var35 = (float)(-Math.toDegrees(Math.asin(var133 / var59)));
                     }
                  }

                  float var129 = Math.abs(wrap(var63 - var45));
                  float var34 = Math.abs(var35 - var11) * 2.2F;
                  var93 = (float)Math.sqrt(var129 * var129 + var34 * var34);
               }

               var85 = Math.min(var85, var93);
            }
         }

         if ((var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING || skyWords(var1)) && !var1.viewLock) {
            float var121 = skyWords(var1) ? em(var0, var1) : (float)(0.0765 * Math.max(2.5, (double)var50)) * var1.lyricsScale;
            int var97 = 0;

            for (int var125 = var0.w0; var125 < var0.w1; var125++) {
               var97 += var0.line.words.get(var125).text.length() + 1;
            }

            float var94 = (float)Math.toDegrees(Math.atan(var97 * 0.55F * var121 / 2.0F / var48));
            float var89 = (float)Math.toDegrees(Math.atan(0.8F * var121 / var48));

            for (WorldLyrics.Placed var130 : visible) {
               double var132 = var130.ax - Proj.cx;
               double var82 = var130.ay - Proj.cy;
               double var56 = var130.az - Proj.cz;
               double var58 = Math.sqrt(var132 * var132 + var82 * var82 + var56 * var56);
               if (!(var58 < 0.001)) {
                  float var77 = (float)(var130.dist / var58);
                  float var60 = (float)Math.toDegrees(Math.atan2(-var132, var56));
                  float var80 = (float)(-Math.toDegrees(Math.asin(var82 / var58)));
                  if (Math.abs(wrap(var60 - var45)) < var94 + var130.angW * var77 + 3.0F && Math.abs(var80 - var11) < var89 + var130.angH * var77 + 2.5F) {
                     var8 -= 12000.0F;
                  } else if (Math.abs(wrap(var60 - var45)) < var94 + var130.angW * var77 + 6.0F && Math.abs(var80 - var11) < var89 + var130.angH * var77 + 4.0F
                     )
                   {
                     var8 -= 600.0F;
                  }
               }
            }
         }

         if (var85 < 22.0F) {
            var8 -= (22.0F - var85) * 40.0F;
         }

         if ((var8 = var8 + Math.min(var85, 60.0F) * 4.0F) > var23) {
            var23 = var8;
            var24 = var45;
            var25 = var11;
            var31 = var48;
            var26 = var10;
            var27 = var9;
            var28 = var50;
            var29 = var46;
            var30 = var47;
         }
      }

      var0.yaw = var24;
      var0.pitch = var25;
      var0.sx = var26;
      var0.sy = var27;
      var0.dist = var31;
      var0.sizeDist = var28;
      var0.pairYaw = var29;
      var0.pairPitch = var30;
      var0.surf = null;
      if (var1.lyricsStyle == LZConfig.LyricsStyle.WALL) {
         wallPlace(var0, var13);
      }

      if ((var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING || var1.lyricsStyle == LZConfig.LyricsStyle.SKY) && !var1.viewLock) {
         double[] var78 = Proj.dir(var24, var25);
         var0.ax = Proj.cx + var78[0] * var31;
         var0.ay = Proj.cy + var78[1] * var31;
         var0.az = Proj.cz + var78[2] * var31;
      }

      if (var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING && !var1.viewLock) {
         var0.ay = var0.ay + var1.floatHeight;
      }

      boolean var79 = var1.lyricsStyle == LZConfig.LyricsStyle.SKY;
      var0.turn = var79 && var1.arcLayout
         ? (rnd(var13, 5) > 0.5F ? 1.0F : -1.0F) * (var1.skyWords ? 8.0F + rnd(var13, 6) * 16.0F : 3.0F + rnd(var13, 6) * 4.0F)
         : 0.0F;
      var0.tilt = var1.arcLayout
         ? (var79 ? (var1.skyWords ? -22.0F + rnd(var13, 4) * 44.0F : -1.5F + rnd(var13, 4) * 3.0F) : -10.0F + rnd(var13, 4) * 14.0F)
         : 0.0F;
      if (var1.lyricsStyle == LZConfig.LyricsStyle.WALL) {
         var0.tilt = var1.arcLayout ? -3.0F + rnd(var13, 4) * 6.0F : 0.0F;
      }

      List var81 = var0.line.words;
      int var83 = var0.n();
      String var37 = fontOf(var0, var1);
      float var75 = Gfx.textWidth(" ", var37, 1.0F);
      float[] var86 = new float[var83];

      for (int var90 = 0; var90 < var83; var90++) {
         int var95 = var0.w0 + var90;
         float var76 = 1.0F;
         if (var1.varySizes) {
            float var74 = rnd(var13, 10 + var95);
            if (var74 > 0.82F) {
               var76 = 1.4F;
            } else if (var74 > 0.55F) {
               var76 = 1.12F;
            } else {
               var76 = var74 < 0.2F ? 0.82F : 0.96F;
            }

            if (var90 == 0 && ((Lyrics.Word)var81.get(var95)).text.length() <= 2 && !var79) {
               var76 = 1.35F;
            }
         }

         var0.wsize[var90] = var76;
         var86[var90] = (Gfx.textWidth(Lyrics.show(((Lyrics.Word)var81.get(var95)).text), var37, 1.0F) + 0.08F) * var76;
         var0.wrot[var90] = var1.arcLayout && !var79 ? (rnd(var13, 40 + var95) - 0.5F) * 8.0F : 0.0F;
      }

      float var91 = Math.max(0.26F, var75);
      float var96 = var79 ? 18.0F : (chunked(var1) ? 99.0F : 9.5F);
      ArrayList var98 = new ArrayList();

      for (int var99 = 0; var99 < 20; var99++) {
         var98.clear();
         int var101 = 0;
         float var73 = 0.0F;

         for (int var104 = 0; var104 < var83; var104++) {
            float var107 = var86[var104] + (var104 > var101 ? var91 : 0.0F);
            if (var104 > var101 && var73 + var107 > var96) {
               var98.add(new int[]{var101, var104});
               var101 = var104;
               var73 = var86[var104];
            } else {
               var73 += var107;
            }
         }

         var98.add(new int[]{var101, var83});
         if (!var79 || var98.size() <= 3) {
            break;
         }

         var96 *= 1.25F;
      }

      float var100 = 0.0F;

      for (Object var105x : var98) {
          int[] var105 = (int[])var105x;
         float var108 = 0.0F;

         for (int var3 = var105[0]; var3 < var105[1]; var3++) {
            var108 += var86[var3] + (var3 > var105[0] ? var91 : 0.0F);
         }

         var100 = Math.max(var100, var108);
      }

      float var4 = var79 ? 1.4F : 1.5F;
      float var103 = var4;
      float var106 = (var98.size() - 1) * var4;

      for (int var61 = 0; var61 < var98.size(); var61++) {
         int var67 = ((int[])var98.get(var61))[0];
         int var109 = ((int[])var98.get(var61))[1];
         float var66 = 0.0F;

         for (int var110 = var67; var110 < var109; var110++) {
            var66 += var86[var110] + (var110 > var67 ? var91 : 0.0F);
         }

         float var69 = var79
            ? 0.0F
            : (var98.size() > 1 ? (var61 == 0 ? -1.0F : 1.0F) * (var79 ? 0.9F : 0.6F) * (var15 ? 0.5F + rnd(var13, 60 + var61) * 0.5F : 0.6F) : 0.0F);
         float var111 = var79 ? -var100 / 2.0F : -var66 / 2.0F + var69;

         for (int var113 = var67; var113 < var109; var113++) {
            float var115;
            var0.wx0[var113] = var115 = var111 + var86[var113] / 2.0F;
            float var49 = var1.arcLayout ? (var79 ? 0.008F : 0.03F) * (var115 * var115) : 0.0F;
            var0.wy0[var113] = -var106 / 2.0F + var61 * var103 + (var79 ? -var49 : var49) - (var0.wsize[var113] - 1.0F) * 0.35F;
            var111 += var86[var113] + var91;
         }
      }

      var0.rowsN = var98.size();
      float var114 = em(var0, var1);
      var0.angW = (float)Math.toDegrees(Math.atan(var100 * 0.5F * var114 / Math.max(0.5, var0.dist)));
      var0.angH = (float)Math.toDegrees(Math.atan(var98.size() * 0.7F * var114 / Math.max(0.5, var0.dist)));
      WorldLyrics.Placed var112;
      if (var79
         && !var1.viewLock
         && !var1.skyWords
         && var0.line.index >= 0
         && var0.line.index % 2 == 1
         && (var112 = findIndex(var0.line.index - 1)) != null
         && var112.rowsN + var0.rowsN > 2) {
         float var116 = (float)Math.toDegrees(Math.atan(em(var0, var1) / var0.dist));
         var0.pitch = var0.pitch + (var112.rowsN - 1 + var0.rowsN - 1) * var103 * 0.5F * var116;
         double[] var118 = Proj.dir(var0.yaw, var0.pitch);
         var0.ax = Proj.cx + var118[0] * var0.dist;
         var0.ay = Proj.cy + var118[1] * var0.dist;
         var0.az = Proj.cz + var118[2] * var0.dist;
      }

      if (Fonts.isRtl(var0.line.text)) {
         for (int var117 = 0; var117 < var83; var117++) {
            var0.wx0[var117] = -var0.wx0[var117];
         }
      }

      if (var1.lyricsStyle == LZConfig.LyricsStyle.WALL) {
         fitToSurface(var0, var1, var86);
      }

      if (var1.lyricsStyle == LZConfig.LyricsStyle.FLOATING && !var1.viewLock) {
         keepOutOfBlocks(var0, var1, var86);
      }
   }

   private static void keepOutOfBlocks(WorldLyrics.Placed var0, LZConfig var1, float[] var2) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.level != null) {
         float var6 = em(var0, var1);
         Quaternionf var7 = facing(var0, var1).mul(new Quaternionf().rotationZ((float)Math.toRadians(-var0.tilt)));
         double var8 = var0.ax;
         double var10 = var0.ay;
         double var12 = var0.az;
         if (wordsInBlocks(var5, var0, var7, var6, var2)) {
            double var14 = var8 - Proj.cx;
            double var16 = var10 - Proj.cy;
            double var18 = var12 - Proj.cz;
            double var20 = Math.sqrt(var14 * var14 + var16 * var16 + var18 * var18);

            for (double var3 = var20 - 0.4; var3 >= 1.8; var3 -= 0.4) {
               double var22 = var3 / var20;
               var0.ax = Proj.cx + var14 * var22;
               var0.ay = Proj.cy + var16 * var22;
               var0.az = Proj.cz + var18 * var22;
               if (!wordsInBlocks(var5, var0, var7, var6, var2)) {
                  var0.dist = var3;
                  return;
               }
            }

            for (double var24 = 0.5; var24 <= 3.01; var24 += 0.5) {
               var0.ax = var8;
               var0.ay = var10 + var24;
               var0.az = var12;
               if (!wordsInBlocks(var5, var0, var7, var6, var2)) {
                  return;
               }
            }

            var0.ax = var8;
            var0.ay = var10;
            var0.az = var12;
         }
      }
   }

   private static boolean wordsInBlocks(Minecraft var0, WorldLyrics.Placed var1, Quaternionf var2, float var3, float[] var4) {
      Vector3f var5 = new Vector3f();
      MutableBlockPos var6 = new MutableBlockPos();

      for (int var7 = 0; var7 < var1.n(); var7++) {
         float var8 = var4[var7] * var3 * 0.5F;
         float var9 = 0.42F * var1.wsize[var7] * var3;
         float var10 = var1.wx0[var7] * var3;
         float var11 = -var1.wy0[var7] * var3;
         int var12 = Math.max(3, (int)Math.ceil(var8 * 2.0F / 0.2F) + 1);
         int var13 = Math.max(2, (int)Math.ceil(var9 * 2.0F / 0.2F) + 1);

         for (int var14 = 0; var14 < var12; var14++) {
            for (int var15 = 0; var15 < var13; var15++) {
               var5.set(var10 - var8 + 2.0F * var8 * var14 / (var12 - 1), var11 - var9 + 2.0F * var9 * var15 / (var13 - 1), 0.0F);
               var2.transform(var5);
               double var17 = var1.ax + var5.x;
               double var19 = var1.ay + var5.y;
               double var21 = var1.az + var5.z;
               var6.set(Math.floor(var17), Math.floor(var19), Math.floor(var21));
               BlockState var23 = var0.level.getBlockState(var6);
               VoxelShape var16;
               if (!var23.isAir() && !(var16 = var23.getShape(var0.level, var6)).isEmpty()) {
                  double var24 = var17 - var6.getX();
                  double var26 = var19 - var6.getY();
                  double var28 = var21 - var6.getZ();

                  for (AABB var31 : var16.toAabbs()) {
                     Objects.requireNonNull(var31);
                     if (var24 >= -0.05) {
                        Objects.requireNonNull(var31);
                        if (var24 <= 0.05) {
                           Objects.requireNonNull(var31);
                           if (var26 >= -0.05) {
                              Objects.requireNonNull(var31);
                              if (var26 <= 0.05) {
                                 Objects.requireNonNull(var31);
                                 if (var28 >= -0.05) {
                                    Objects.requireNonNull(var31);
                                    if (var28 <= 0.05) {
                                       return true;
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

      return false;
   }

   private static void drawScreen(GuiGraphics var0, WorldLyrics.Placed var1, long var2, LZConfig var4, Themes.Theme var5, float var6) {
      float var7 = var1.sx * Proj.width;
      float var8 = var1.sy * Proj.height;
      float var9 = 15.0F * var4.lyricsScale;
      float var10 = pauseFade * Hud.focusA * var4.textOpacity;
      if (!(var10 < 0.01F)) {
         String var11 = fontOf(var1, var4);
         float var12 = var4.glow ? 0.65F : 0.0F;
         float var13 = var4.beatGlow ? Hud.beat : 0.0F;
         boolean var14 = false;
         var0.pose().pushMatrix();
         var0.pose().translate(var7, var8);
         var0.pose().rotate((float)Math.toRadians(var1.tilt));
         List var15 = var1.line.words;

         for (int var16 = 0; var16 < var1.n(); var16++) {
            Lyrics.Word var17 = (Lyrics.Word)var15.get(var1.w0 + var16);
            float[] var18 = wordAnim(var1, var16, var17, var2, var4, var6);
            if (var18 != null) {
               float var19 = var18[0];
               float var20 = var18[1];
               float var21 = var18[2];
               float var22 = var18[3];
               double var23 = Math.sin(Anim.seconds() * 1.6 + var16 * 0.9 + var1.seed) * 0.04;
               float var25 = var9 * var1.wsize[var16] * var22;
               float var26 = (var1.wx0[var16] + var20) * var9;
               float var27 = (float)((var1.wy0[var16] + var21 + var23) * var9) - var25 / 2.0F;
               if (var14) {
                  float var28 = Anim.progress(var2, var17.end + 120L, (float)(var17.end + 120L) + 380.0F / var6);
                  if (var28 >= 1.0F) {
                     continue;
                  }

                  var19 *= 1.0F - Anim.easeInCubic(var28);
                  var25 = var9 * 1.7F * var22;
                  var26 = var20 * var9;
                  var27 = (float)((var21 - var28 * 0.6F + var23) * var9) - var25 / 2.0F;
               }

               boolean var30 = var2 >= var17.start && var2 < var17.end + 80L;
               float var29 = var12 + (var30 ? 0.35F : 0.0F) + var13 * 0.5F;
               var0.pose().pushMatrix();
               var0.pose().translate(var26, var27 + var25 / 2.0F);
               if (var1.wrot[var16] != 0.0F) {
                  var0.pose().rotate((float)Math.toRadians(var1.wrot[var16]));
               }

               Gfx.neon(var0, Lyrics.show(var17.text), var11, 0.0F, -var25 / 2.0F, var25, var5.main(), var5.a(), var5.b(), var19 * var10, var4.twoColor, var29);
               var0.pose().popMatrix();
            }
         }

         var0.pose().popMatrix();
      }
   }

   private static final class Placed {
      final Lyrics.Line line;
      final int w0;
      final int w1;
      final long seed;
      float yaw;
      float pitch;
      double dist = 6.0;
      double ax;
      double ay;
      double az;
      float turn;
      float sx;
      float sy;
      float tilt;
      Quaternionf surf;
      Vec3 surfN;
      float fit = 1.0F;
      float pairYaw;
      float pairPitch;
      int rowsN = 1;
      float coverFade = 1.0F;
      float angW = 6.0F;
      float angH = 2.0F;
      float sizeDist = 6.0F;
      final float[] wx0;
      final float[] wy0;
      final float[] wsize;
      final float[] wrot;
      long exitAt = -1L;
      float occl = 1.0F;
      float occlVis = 1.0F;
      float viewVis = 0.0F;
      boolean lookedAway;
      int occlTick;

      Placed(Lyrics.Line var1, int var2, int var3, long var4) {
         this.line = var1;
         this.w0 = var2;
         this.w1 = var3;
         this.seed = var4;
         int var6 = var3 - var2;
         this.wx0 = new float[var6];
         this.wy0 = new float[var6];
         this.wsize = new float[var6];
         this.wrot = new float[var6];
      }

      int n() {
         return this.w1 - this.w0;
      }

      long lastEnd() {
         return this.line.words.get(this.w1 - 1).end;
      }
   }
}
