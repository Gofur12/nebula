package Dev.lyricszymu.app.sky;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.cosmetic.DeathFx;
import Dev.lyricszymu.app.hud.Anim;
import Dev.lyricszymu.app.hud.Gfx;
import Dev.lyricszymu.app.hud.Theme;
import Dev.lyricszymu.app.lyrics.NowPlaying;
import Dev.lyricszymu.app.lyrics.SpotifyClient;
import Dev.lyricszymu.app.util.AutoPerf;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.mixin.GameRendererAccessor;
import Dev.lyricszymu.render.Halo;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.util.Col;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class WorldSky {
   private static final Random RND = new Random();
   private static float[][] stars;
   private static final List<float[]> shooting = new ArrayList<>();
   private static long nextShooting = 0L;
   private static final long T0 = System.currentTimeMillis();
   private static double[][] parts = new double[0][];
   private static SkyPreset.Weather partType = null;
   private static long lastNanos = System.nanoTime();
   private static final Anim visible = new Anim(0.0, 3.0);
   private static final Anim picVis = new Anim(0.0, 2.5);
   private static final Anim outside = new Anim(0.0, 2.0);
   private static final Anim musicCalm = new Anim(1.0, 1.5);
   private static double fx;
   private static double fy;
   private static double fz;
   private static double rx;
   private static double ry;
   private static double rz;
   private static double ux;
   private static double uy;
   private static double uz;
   private static float camYaw;
   private static float camPitch;
   private static double dist;
   private static double texDist;
   private static double skyD;
   private static boolean skyOpen = true;
   private static Matrix4f base;
   private static double skyTime = 1000.0;
   private static double breathT = 0.0;
   private static final float[] Q_STARS = new float[]{0.4F, 0.65F, 1.0F};
   private static final double[] Q_AURORA_STEP = new double[]{7.0, 4.5, 3.0};
   private static final float[] Q_WEATHER = new float[]{0.3F, 0.55F, 0.85F};
   private static final int[] Q_DOME = new int[]{36, 30, 24};
   private static final int[] Q_MOON = new int[]{10, 14, 20};
   private static final int[] Q_GLOW = new int[]{0, 2, 4};
   private static VertexConsumer quads;
   private static final double[][] RING = new double[16][3];
   private static int ringPos = 0;
   private static final float[] DAY_AL = new float[]{0.0F, 0.55F, 0.9F, 0.97F, 0.985F, 0.99F, 0.99F};
   private static final double[] DOME_EL = new double[]{-6.0, 0.0, 8.0, 20.0, 38.0, 62.0, 90.0};
   private static final float[] DOME_AL = new float[]{0.0F, 0.3F, 0.42F, 0.52F, 0.6F, 0.64F, 0.64F};
   private static final float[] DOME_A = new float[DOME_EL.length];
   private static final int[] DOME_C = new int[DOME_EL.length];
   private static double[][][] domeGridCache;
   private static int domeGridStep = -1;
   private static double flashNext = 0.0;
   private static double flashT0 = -10.0;
   private static double[][] bolt = new double[0][0];
   public static final int[][] PALETTES = new int[][]{
      {10719743, 16184063}, {16740036, 16769266}, {3073750, 10155775}, {4652976, 8186111}, {16757596, 16739950}, {10475775, 16777215}, {13716479, 4970751}
   };
   public static final String[] PALETTE_KEYS = new String[]{"purple", "pink", "ocean", "mint", "sunset", "ice", "neon"};
   private static final double[][][] CONST = new double[][][]{
      {{30.0, 48.0}, {36.0, 50.0}, {42.0, 49.0}, {47.0, 46.0}, {50.0, 41.0}, {57.0, 42.0}, {56.0, 47.0}},
      {{160.0, 38.0}, {165.0, 44.0}, {171.0, 40.0}, {177.0, 46.0}, {183.0, 41.0}},
      {{250.0, 30.0}, {254.0, 36.0}, {258.0, 30.0}, {251.0, 25.0}, {257.0, 24.0}, {254.0, 36.0}, {254.0, 43.0}},
      {{320.0, 55.0}, {326.0, 58.0}, {331.0, 55.0}, {326.0, 52.0}, {320.0, 55.0}}
   };
   private static String introTrack = "";
   private static long introStart = 0L;
   private static double introAz = 0.0;
   private static double introEl = 0.0;
   private static final int PF = 11;
   private static final double[] TEX_EL = new double[]{-8.0, -3.0, 2.0, 8.0, 15.0, 24.0, 35.0, 48.0, 62.0, 76.0, 90.0};
   private static final float MESH_EL0 = -4.0F;
   private static final float MESH_EL1 = 90.0F;
   private static int meshVer = -1;
   private static int meshNA;
   private static int meshNE;
   private static double meshStep = 0.0;
   private static float[] mX;
   private static float[] mY;
   private static float[] mZ;
   private static float[] mAz;
   private static float[] mEl;
   private static int[] mBase;
   private static int[] mFrame;
   private static int[] mStamp;
   private static byte[] mDetail;
   private static int frameNo = 0;
   private static double liveStep = 0.0;
   private static int liveNA;
   private static int liveNE;
   private static float[] lX;
   private static float[] lY;
   private static float[] lZ;
   private static float[] lEl;
   private static int[] lCol;
   private static int[] lStamp;
   private static SkyPreset lastLive;
   private static long liveSince;
   private static float fogR;
   private static float fogG;
   private static float fogB;
   private static float fogMix;
   private static final int[] SUB_COL = new int[16];
   private static final float[][] SUB_P = new float[16][3];
   private static final ArrayDeque<double[]> TRAIL = new ArrayDeque<>();
   private static long lastTrail = 0L;
   private static double lastTx;
   private static double lastTz;
   private static double lastSide = 0.0;
   private static WorldSky.SkyLine active;
   private static final List<WorldSky.SkyLine> exiting = new ArrayList<>();
   private static int activeIdx = -2;
   private static String activeTrack = "";
   private static final Matrix4f M0 = new Matrix4f();
   private static final Matrix4f TMP = new Matrix4f();
   private static final Matrix4f WM = new Matrix4f();
   private static final Matrix4f SCR = new Matrix4f();
   private static final Map<String, Component> COMP = new HashMap<>();
   private static int compFont = -1;
   public static final int[] LYRIC_COLORS = new int[]{13219327, 16777215, 16747224, 9098495, 9240520, 16765562, 16743034, 11635967};
   private static boolean warned;
   private static final Matrix4f BASE_MAT = new Matrix4f();
   private static final Matrix4f SCRATCH_MAT = new Matrix4f();
   private static double[] flakeX = new double[256];
   private static double[] flakeY = new double[256];
   private static double[] flakeZ = new double[256];
   private static double[] flakeS = new double[256];
   private static double[] flakeR = new double[256];
   private static float[] flakeA = new float[256];
   private static int flakeCount = 0;
   private static int shaderLutNA = 0;
   private static int shaderLutNE = 0;
   private static float[][][] shaderLutV = null;
   private static float[][][] shaderLutM;
   private static String compFontId = "";

   private WorldSky() {
   }

   private static int q() {
      return AutoPerf.quality();
   }

   public static void render(PoseStack var0, MultiBufferSource var1, Vec3 var2) {
      if (!ConfigManager.get().enabled) {
         fogMix = 0.0F;
      } else {
         AutoPerf.begin();
         Object var3 = null;

         try {
            Minecraft var4 = Minecraft.getInstance();
            var3 = RenderSystem.getShaderFog();
            FogRenderer var5 = ((GameRendererAccessor)var4.gameRenderer).lyricszymu$fogRenderer();
            RenderSystem.setShaderFog(var5.getBuffer(FogMode.NONE));
         } catch (Throwable var10) {
            var3 = null;
         }

         try {
            if (ConfigManager.get().enabled) {
               renderSky(var0, var1, var2);
            }
         } catch (Throwable var11) {
            if (!warned) {
               warned = true;
               Core.LOG.warn("[LyricsZymu] sky could not be drawn", var11);
            }
         } finally {
            if (var3 != null) {
               RenderSystem.setShaderFog((GpuBufferSlice)var3);
            }

            AutoPerf.end();
         }
      }
   }

   private static void renderSky(PoseStack var0, MultiBufferSource var1, Vec3 var2) {
      fogMix = 0.0F;
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null && var3.level != null) {
         Config var8 = Core.cfg();
         SkyPreset var9 = SkyPreset.get(var8.sky);
         long var10 = System.nanoTime();
         float var12 = Math.min(0.1F, (float)(var10 - lastNanos) / 1.0E9F);
         lastNanos = var10;
         float var13 = var3.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         Camera var14 = var3.gameRenderer.getMainCamera();
         camYaw = var14.yRot();
         camPitch = var14.xRot();
         double var15 = Math.toRadians(camYaw);
         double var17 = Math.toRadians(camPitch);
         fx = -Math.sin(var15) * Math.cos(var17);
         fy = -Math.sin(var17);
         fz = Math.cos(var15) * Math.cos(var17);
         rx = -Math.cos(var15);
         ry = 0.0;
         rz = -Math.sin(var15);
         ux = ry * fz - rz * fy;
         uy = rz * fx - rx * fz;
         uz = rx * fy - ry * fx;
         dist = Math.max(40.0, Math.min(180.0, var3.options.getEffectiveRenderDistance() * 16 * 0.7));
         texDist = Math.max(dist * 0.975, var3.options.getEffectiveRenderDistance() * 16 * 0.8);
         skyD = Math.max(dist, var3.options.getEffectiveRenderDistance() * 16 * 1.04 + 8.0);
         boolean var19 = Core.skyWorld(var3.level);
         float var20 = visible.target(var9 != null && var19 ? 1.0 : 0.0).get();
         skyOpen = var3.level.canSeeSky(var3.player.blockPosition().above());
         float var21 = outside.target(skyOpen ? 1.0 : 0.0).get();
         breathT = breathT + var12 * var8.skyBreath * 1.3;
         double var22 = skyTime = skyTime + var12 * Math.max(0.1F, Math.min(3.0F, var8.skySpeed));
         PoseStack var24 = var0 != null ? var0 : new PoseStack();
         base = BASE_MAT.set(var24.last().pose());
         MultiBufferSource var25 = var1 != null ? var1 : var3.renderBuffers().bufferSource();
         Vec3 var26 = var2 != null ? var2 : var14.position();
         NowPlaying var27 = SpotifyClient.now();
         float var28 = 0.0F;
         float var29 = 1.0F;
         if (var8.fxSkyMusic && var27.hasTrack() && var27.playing) {
            long var30 = var27.progressNow(var8.lyricsOffsetMs);
            var28 = var27.beatPulse(var30);
            int var32 = var27.lineIndex(var30);
            boolean var7 = var32 >= 0 && var30 <= var27.lineEnd(var32) + 300L;
            var29 = musicCalm.target(var7 ? 1.0 : 0.7F).get();
         }

         long var5;
         float var41 = (var5 = Math.floorMod(var3.level.getDayTime(), 24000L)) >= 13000L && var5 <= 23000L
            ? 1.0F
            : (var5 > 12000L && var5 < 13000L ? (float)(var5 - 12000L) / 1000.0F : (var5 > 23000L ? 1.0F - (float)(var5 - 23000L) / 1000.0F : 0.0F));
         float var31 = 0.0F;
         float var42 = 1.0F;
         if (var8.skyDay) {
            var31 = 1.0F;
         } else if (var8.fxDayNight) {
            var42 = 0.35F + 0.65F * var41;
         }

         boolean var40 = var19 && SkyImage.active();
         if (var40 || var9 == null) {
            releaseIdleCaches(var8.snow);
         }

         float var4;
         if ((var4 = picVis.target(var40 ? 1.0 : 0.0).get()) > 0.01F) {
            SkyImage.draw((MultiBufferSource)var25, base, skyD * 0.98, var4, var8.fxDayNight ? 0.45F + 0.55F * (1.0F - var41) : 1.0F);
         }

         if (!var40 && var9 != null && var20 > 0.01F) {
            SkyTextures.update();
            float var34 = var9.strength * var8.skyStrength * var20 * var42;
            quads = var25.getBuffer(RenderTypes.debugQuads());
            if (var8.fxSkyColor || var31 > 0.01F) {
               drawDome(var9, var34, var31 * var20, var3);
            }

            LiveSky.MAIN.prepare(var9, aurora1(var9), aurora2(var9), var22, var8);
            float var35 = var20 * liveFade(var9);
            float var36 = var42 * (0.92F + 0.08F * var29) * (1.0F + 0.12F * var28);
            updateFog(var35, var36);
            if (!drawLiveShader(var9, var35, var36, var22, var8, (MultiBufferSource)var25, var3)) {
               drawLiveSky(var35, var36, var3);
            }

            quads = null;
            quads = var25.getBuffer(RenderTypes.debugQuads());
            if (var9.stars > 0.0F && var8.fxStars && AutoPerf.allow(5)) {
               drawStars(var9, var20 * var42 * (0.85F + 0.3F * var28), var22);
            }

            if (var9.stars > 0.0F && var8.fxStars && var8.fxConstellations && AutoPerf.allow(2)) {
               drawConstellations(var20 * var42);
            }

            if (var9 == SkyPreset.STORM && AutoPerf.allow(2)) {
               drawStorm(var20, var22);
            }

            if ((var9.shootingStars || var9.stars >= 0.8F) && AutoPerf.allow(3)) {
               drawShooting(var20, var12);
            }

            drawBody(var9, var20, var22);
            quads = null;
            SkyPreset.Weather var37 = var8.snow ? SkyPreset.Weather.SNOW : var9.weather;
            if (var8.fxWeather
               && SkyTextures.spritesReady()
               && AutoPerf.allow(4)
               && var19
               && var8.weatherAmount > 0.01F
               && var37 != SkyPreset.Weather.NONE
               && var21 > 0.01F) {
               drawWeather((MultiBufferSource)var25, var37, var8.weatherAmount * (AutoPerf.allow(3) ? 1.0F : 0.5F), var21, var12, var22, var26);
            }
         } else if (var8.snow && var19 && var21 > 0.01F && AutoPerf.allow(4)) {
            SkyTextures.update();
            if (SkyTextures.spritesReady()) {
               drawWeather((MultiBufferSource)var25, SkyPreset.Weather.SNOW, Math.max(0.3F, var8.weatherAmount), var21, var12, var22, var26);
            }
         }

         if (var8.lyricsColor >= 0) {
            int var10000 = LYRIC_COLORS[Math.floorMod(var8.lyricsColor, LYRIC_COLORS.length)];
         } else if (var9 == null) {
            Theme.accent();
         }

         LZConfig var43 = ConfigManager.get();
         if (var43.enabled && var43.lyricsShown() && var43.lyricsStyle == LZConfig.LyricsStyle.SKY && !var3.options.hideGui && !Hud.hideForScreenshot) {
            var8.lyricsOpacity = Math.max(0.2F, Math.min(1.0F, var43.textOpacity));
            var8.lyricsUnderground = var43.showUnderground;
            var8.lyricsGlow = var43.glow;
            var8.lyricsGlowColor = -1;
            var8.lyricsSize = Math.max(0.6F, Math.min(4.0F, 1.6F * var43.lyricsScale));
            var8.fxBeatPulse = var43.beatGlow;
            var8.lyricsFollow = var43.skyFollow;
            var8.lyricsViewLock = false;
            var8.lyricsOffsetMs = 0;
            Themes.Theme var44 = Themes.current();
            drawLyrics(var3, var8, (MultiBufferSource)var25, var44.main() & 16777215, var12);
         } else {
            active = null;
            exiting.clear();
            activeIdx = -2;
         }

         DeathFx.render(var3, (MultiBufferSource)var25, base, var26, var13);
         base = null;
      }
   }

   private static double[] p(double var0, double var2, double var4) {
      double[] var6 = RING[ringPos];
      ringPos = ringPos + 1 & 15;
      var6[0] = var0;
      var6[1] = var2;
      var6[2] = var4;
      return var6;
   }

   private static double[] dir(double var0, double var2) {
      double var4 = Math.toRadians(var0);
      double var6 = Math.toRadians(var2);
      double var8 = Math.cos(var6);
      return p(-Math.sin(var4) * var8, Math.sin(var6), Math.cos(var4) * var8);
   }

   private static void v(double var0, double var2, double var4, int var6, float var7) {
      quads.addVertex(base, (float)var0, (float)var2, (float)var4).setColor(Gfx.argbRaw(var6, var7));
   }

   private static void quad(
      double[] var0, double[] var1, double[] var2, double[] var3, int var4, float var5, int var6, float var7, int var8, float var9, int var10, float var11
   ) {
      if (!(var5 <= 0.003F) || !(var7 <= 0.003F) || !(var9 <= 0.003F) || !(var11 <= 0.003F)) {
         v(var0[0], var0[1], var0[2], var4, var5);
         v(var1[0], var1[1], var1[2], var6, var7);
         v(var2[0], var2[1], var2[2], var8, var9);
         v(var3[0], var3[1], var3[2], var10, var11);
         v(var3[0], var3[1], var3[2], var10, var11);
         v(var2[0], var2[1], var2[2], var8, var9);
         v(var1[0], var1[1], var1[2], var6, var7);
         v(var0[0], var0[1], var0[2], var4, var5);
      }
   }

   private static double[] at(double var0, double var2, double var4) {
      double[] var6 = dir(var0, var2);
      var6[0] *= var4;
      var6[1] *= var4;
      var6[2] *= var4;
      return var6;
   }

   private static void softGlow(double var0, double var2, double var4, double var6, int var8, float var9) {
      byte var10 = 28;

      for (int var11 = 0; var11 < var10; var11++) {
         double var12 = var11 * Math.PI * 2.0 / var10;
         double var14 = (var11 + 1) * Math.PI * 2.0 / var10;
         double var16 = Math.cos(var12) * var6;
         double var18 = Math.sin(var12) * var6;
         double var20 = Math.cos(var14) * var6;
         double var22 = Math.sin(var14) * var6;
         double[] var24 = p(var0 + rx * var16 + ux * var18, var2 + ry * var16 + uy * var18, var4 + rz * var16 + uz * var18);
         double[] var25 = p(var0 + rx * var20 + ux * var22, var2 + ry * var20 + uy * var22, var4 + rz * var20 + uz * var22);
         double[] var26 = p(var0, var2, var4);
         double[] var27 = p(var0, var2, var4);
         cquad(var26, var27, var25, var24, var8, var9, var8, var9, var8, 0.0F, var8, 0.0F);
      }
   }

   private static void billboard(double var0, double var2, double var4, double var6, int var8, float var9) {
      double var10 = var6 / 2.0;
      double[] var12 = p(var0 - rx * var10 - ux * var10, var2 - ry * var10 - uy * var10, var4 - rz * var10 - uz * var10);
      double[] var13 = p(var0 + rx * var10 - ux * var10, var2 + ry * var10 - uy * var10, var4 + rz * var10 - uz * var10);
      double[] var14 = p(var0 + rx * var10 + ux * var10, var2 + ry * var10 + uy * var10, var4 + rz * var10 + uz * var10);
      double[] var15 = p(var0 - rx * var10 + ux * var10, var2 - ry * var10 + uy * var10, var4 - rz * var10 + uz * var10);
      cquad(var12, var13, var14, var15, var8, var9, var8, var9, var8, var9, var8, var9);
   }

   private static void streak(double var0, double var2, double var4, double var6, double var8, double var10, double var12, int var14, float var15, float var16) {
      double var17 = var8 - var2;
      double var19 = (var4 + var10) / 2.0;
      double var21 = var10 - var4;
      double var23 = (var2 + var8) / 2.0;
      double var25 = var17 * var19 - var21 * var23;
      double var27 = (var0 + var6) / 2.0;
      double var29 = var6 - var0;
      double var31 = var21 * var27 - var29 * var19;
      double var33 = var29 * var23 - var17 * var27;
      double var35 = Math.sqrt(var25 * var25 + var31 * var31 + var33 * var33);
      if (!(var35 < 1.0E-6)) {
         double var37 = var12 / 2.0 / var35;
         double var39;
         double var40;
         double var41;
         quad(
            p(var0 - (var39 = var25 * var37), var2 - (var40 = var31 * var37), var4 - (var41 = var33 * var37)),
            p(var0 + var39, var2 + var40, var4 + var41),
            p(var6 + var39, var8 + var40, var10 + var41),
            p(var6 - var39, var8 - var40, var10 - var41),
            var14,
            var15,
            var14,
            var15,
            var14,
            var16,
            var14,
            var16
         );
      }
   }

   private static double[][][] domeGrid(int var0) {
      if (domeGridCache != null && domeGridStep == var0) {
         return domeGridCache;
      } else {
         int var1 = 360 / var0;
         double[][][] var2 = new double[var1 + 1][DOME_EL.length][3];

         for (int var3 = 0; var3 <= var1; var3++) {
            double var4 = Math.toRadians(var3 * var0);

            for (int var6 = 0; var6 < DOME_EL.length; var6++) {
               double var7 = Math.toRadians(DOME_EL[var6]);
               var2[var3][var6][0] = -Math.sin(var4) * Math.cos(var7);
               var2[var3][var6][1] = Math.sin(var7);
               var2[var3][var6][2] = Math.cos(var4) * Math.cos(var7);
            }
         }

         domeGridCache = var2;
         domeGridStep = var0;
         return var2;
      }
   }

   private static void drawDome(SkyPreset var0, float var1, float var2, Minecraft var3) {
      double var5 = skyD * 1.25;
      int var7 = Q_DOME[q()];
      double[][][] var8 = domeGrid(var7);
      float[] var9 = DOME_A;
      int[] var10 = DOME_C;

      for (int var4 = 0; var4 < DOME_EL.length; var4++) {
         var9[var4] = DOME_AL[var4] * var1 + (DAY_AL[var4] - DOME_AL[var4] * var1) * var2;
         var10[var4] = Gfx.lerpColor(var0.horizon, var0.top, (float)Math.max(0.0, DOME_EL[var4] / 45.0));
      }

      int var18 = var8.length - 1;

      for (int var11 = 0; var11 < var18; var11++) {
         double[] var12 = var8[var11][3];
         if (!(var12[0] * fx + var12[2] * fz < -0.55) || !(fy > -0.6) || !(fy < 0.6)) {
            for (int var13 = 0; var13 < DOME_EL.length - 1; var13++) {
               double[] var14 = var8[var11][var13];
               double[] var15 = var8[var11 + 1][var13];
               double[] var16 = var8[var11 + 1][var13 + 1];
               double[] var17 = var8[var11][var13 + 1];
               quad(
                  p(var14[0] * var5, var14[1] * var5, var14[2] * var5),
                  p(var15[0] * var5, var15[1] * var5, var15[2] * var5),
                  p(var16[0] * var5, var16[1] * var5, var16[2] * var5),
                  p(var17[0] * var5, var17[1] * var5, var17[2] * var5),
                  var10[var13],
                  var9[var13],
                  var10[var13],
                  var9[var13],
                  var10[var13 + 1],
                  var9[var13 + 1],
                  var10[var13 + 1],
                  var9[var13 + 1]
               );
            }
         }
      }
   }

   private static void initStars() {
      Random var0 = new Random(1337L);
      stars = new float[1300][8];

      for (float[] var4 : stars) {
         var4[0] = var0.nextFloat() * 360.0F;
         var4[1] = (float)Math.toDegrees(Math.asin(0.04 + var0.nextFloat() * 0.96));
         var4[2] = var0.nextFloat() < 0.1F ? 1.8F : 1.0F;
         var4[3] = 0.35F + var0.nextFloat() * 0.65F;
         var4[4] = var0.nextFloat() * 6.28F;
         double var5 = Math.toRadians(var4[0]);
         double var7 = Math.toRadians(var4[1]);
         var4[5] = (float)(-Math.sin(var5) * Math.cos(var7));
         var4[6] = (float)Math.sin(var7);
         var4[7] = (float)(Math.cos(var5) * Math.cos(var7));
      }
   }

   private static void drawStars(SkyPreset var0, float var1, double var2) {
      if (stars == null) {
         initStars();
      }

      int var4 = (int)Math.min((float)stars.length, 520.0F * var0.stars * Q_STARS[q()]);
      double var5 = skyD * 0.98;
      double var7 = var5 * 0.0016;

      for (int var9 = 0; var9 < var4; var9++) {
         float[] var10 = stars[var9];
         if (!(var10[5] * fx + var10[6] * fy + var10[7] * fz < 0.05)) {
            float var11 = (float)(0.75 + 0.25 * Math.sin(var2 * (0.8 + var10[4] * 0.2) + var10[4]));
            float var12 = var10[3] * var11 * var1 * Math.min(1.0F, var10[1] / 10.0F);
            float var13 = Core.cfg().skyLively;
            float var14 = var13 * (float)Math.pow(0.5 + 0.5 * Math.sin(var2 * (1.3 + var10[4] * 0.4) + var10[4] * 3.0F), 3.0) + (1.0F - var13) * 0.5F;
            billboard(var10[5] * var5, var10[6] * var5, var10[7] * var5, var7 * 1.7 * var10[2], 16052479, var12 * (0.25F + 0.75F * var14));
         }
      }
   }

   private static float flashLevel(double var0) {
      if (var0 >= flashNext) {
         flashT0 = var0;
         flashNext = var0 + 0.5 + RND.nextDouble() * 2.0;
         bolt = makeBolt();
      }

      double var2 = var0 - flashT0;
      if (var2 < 0.05) {
         return 1.0F;
      } else if (var2 < 0.12) {
         return 0.25F;
      } else if (var2 < 0.18) {
         return 0.9F;
      } else {
         return var2 < 0.6 ? (float)(0.8 * Math.exp(-(var2 - 0.18) * 9.0)) : 0.0F;
      }
   }

   private static double[][] makeBolt() {
      byte var0 = 10;
      double[][] var1 = new double[var0][2];
      double var2 = RND.nextDouble() * 360.0;

      for (int var4 = 0; var4 < var0; var4++) {
         double var5 = (double)var4 / (var0 - 1);
         var1[var4][0] = var2 + (RND.nextDouble() - 0.5) * 9.0;
         var1[var4][1] = 58.0 - var5 * 48.0 + (RND.nextDouble() - 0.5) * 4.0;
         var2 += (RND.nextDouble() - 0.5) * 6.0;
      }

      return var1;
   }

   private static void drawStorm(float var0, double var1) {
      float var3 = flashLevel(var1);
      double var4 = skyD * 0.97;
      if (var3 > 0.02F && bolt.length > 1) {
         double[] var6 = at(0.0, 70.0, var4);
         softGlow(var6[0], var6[1], var6[2], var4 * 0.6, 13161727, 0.35F * var3 * var0);

         for (int var7 = 0; var7 + 1 < bolt.length; var7++) {
            double[] var8 = at(bolt[var7][0], bolt[var7][1], var4);
            double[] var9 = at(bolt[var7 + 1][0], bolt[var7 + 1][1], var4);
            streak(var8[0], var8[1], var8[2], var9[0], var9[1], var9[2], var4 * 0.006, 12110079, var3 * var0, var3 * var0);
            streak(var8[0], var8[1], var8[2], var9[0], var9[1], var9[2], var4 * 0.0025, 16777215, var3 * var0, var3 * var0);
         }
      }
   }

   public static int aurora1(SkyPreset var0) {
      int var1 = Core.cfg().skyPalette;
      if (var1 >= 0 && var1 < PALETTES.length) {
         return PALETTES[var1][0];
      } else {
         return var0.aurora1 != 0 ? var0.aurora1 : var0.lyricColor;
      }
   }

   public static int aurora2(SkyPreset var0) {
      int var1 = Core.cfg().skyPalette;
      if (var1 >= 0 && var1 < PALETTES.length) {
         return PALETTES[var1][1];
      } else {
         return var0.aurora2 != 0 ? var0.aurora2 : 16777215;
      }
   }

   private static void drawConstellations(float var0) {
      double var1 = skyD * 0.975;
      double var3 = var1 * 0.0016;

      for (double[][] var8 : CONST) {
         for (int var9 = 0; var9 < var8.length; var9++) {
            double[] var10 = at(var8[var9][0], var8[var9][1], var1);
            double var11 = var10[0];
            double var13 = var10[1];
            double var15 = var10[2];
            billboard(var11, var13, var15, var3 * 2.6, 16777215, 0.9F * var0);
            if (var9 + 1 < var8.length) {
               double[] var17 = at(var8[var9 + 1][0], var8[var9 + 1][1], var1);
               streak(var11, var13, var15, var17[0], var17[1], var17[2], var3 * 0.7, 14208255, 0.22F * var0, 0.22F * var0);
            }
         }
      }
   }

   private static void drawSongIntro(Minecraft var0, Config var1, MultiBufferSource var2, int var3) {
      NowPlaying var4 = SpotifyClient.now();
      if (var4.hasTrack()) {
         String var8 = String.valueOf(var4.trackId);
         long var9 = System.currentTimeMillis();
         if (!var8.equals(introTrack)) {
            introTrack = var8;
            introStart = var9;
            introAz = camYaw;
            introEl = Math.max(8.0F, Math.min(50.0F, -camPitch + 10.0F));
         }

         float var5;
         long var6;
         if ((var6 = var9 - introStart) <= 3800L
            && !((var5 = Math.min(1.0F, (float)var6 / 500.0F) * (var6 > 3000L ? 1.0F - (float)(var6 - 3000L) / 800.0F : 1.0F) * var1.lyricsOpacity) <= 0.03F)) {
            double var11 = dist * 0.88;
            double var13 = degPerPx(var0, var1);
            float var15 = (float)(Math.toRadians(var13) * var11);
            Font var16 = var0.font;
            String var17 = var4.title.length() > 32 ? var4.title.substring(0, 31) + "\u2026" : var4.title;
            drawFlat(var16, var2, var17, introAz, introEl + 2.0 + (1.0F - Math.min(1.0F, (float)var6 / 700.0F)) * 2.0F, var11, var15 * 1.6F, var3, var5);
            if (!var4.artist.isBlank()) {
               drawFlat(var16, var2, var4.artist, introAz, introEl - 4.0, var11, var15 * 0.9F, 16777215, var5 * 0.75F);
            }
         }
      }
   }

   private static void drawFlat(Font var0, MultiBufferSource var1, String var2, double var3, double var5, double var7, float var9, int var10, float var11) {
      double var12 = Math.toRadians(var3);
      double var14 = Math.toRadians(var5);
      double var16 = -Math.sin(var12) * Math.cos(var14);
      double var18 = Math.sin(var14);
      double var20 = Math.cos(var12) * Math.cos(var14);
      double var22 = -Math.cos(var12);
      double var24 = -Math.sin(var12);
      double var26 = -var24 * var18;
      double var28 = var24 * var16 - var22 * var20;
      double var30 = var22 * var18;
      Matrix4f var32 = SCR.set(base)
         .mul(
            SCRATCH_MAT.set(
               (float)var22 * var9,
               0.0F,
               (float)var24 * var9,
               0.0F,
               (float)(-var26) * var9,
               (float)(-var28) * var9,
               (float)(-var30) * var9,
               0.0F,
               (float)(-var16) * var9,
               (float)(-var18) * var9,
               (float)(-var20) * var9,
               0.0F,
               (float)(var16 * var7),
               (float)(var18 * var7),
               (float)(var20 * var7),
               1.0F
            )
         );
      int var33 = Gfx.w(var2, Gfx.LYRICS);
      var32.translate(-var33 / 2.0F, -4.5F, 0.0F);
      word(var0, var1, var32, var2, 0.0F, 1.0F, 0.0F, Gfx.lerpColor(var10, 656916, 0.7F), var11 * 0.6F, false);
      word(var0, var1, var32, var2, 0.0F, 0.0F, 0.1F, var10, var11, false);
   }

   private static void drawShooting(float var0, float var1) {
      long var2 = System.currentTimeMillis();
      if (var2 > nextShooting) {
         nextShooting = var2 + 1200L + RND.nextInt(3500);
         shooting.add(
            new float[]{camYaw + (RND.nextFloat() - 0.5F) * 80.0F, 30.0F + RND.nextFloat() * 30.0F, (float)(var2 - T0), RND.nextBoolean() ? 1.0F : -1.0F}
         );
      }

      shooting.removeIf(var2x -> var2 - (T0 + (long)var2x[2]) > 900L || var2 < T0 + (long)var2x[2] - 1000L);
      double var4 = skyD * 0.97;

      for (float[] var7 : shooting) {
         float var8 = Anim.clamp((float)(var2 - (T0 + (long)var7[2])) / 900.0F);
         double var9 = var7[0] + var7[3] * var8 * 30.0F;
         double var11 = var7[1] - var8 * 12.0F;
         double var13 = var9 - var7[3] * 6.0F;
         double var15 = var11 + 2.4;
         double[] var17 = at(var9, var11, var4);
         double var18 = var17[0];
         double var20 = var17[1];
         double var22 = var17[2];
         double[] var24 = at(var13, var15, var4);
         float var25 = var0 * (1.0F - var8);
         streak(var24[0], var24[1], var24[2], var18, var20, var22, var4 * 0.004, 16777215, 0.0F, var25);
      }
   }

   private static void drawWeather(MultiBufferSource var0, SkyPreset.Weather var1, float var2, float var3, float var4, double var5, Vec3 var7) {
      VertexConsumer var16 = var0.getBuffer(RenderTypes.text(SkyTextures.SPRITES));
      boolean var17 = var1 == SkyPreset.Weather.SNOW && SkyTextures.flakeReady();
      flakeCount = 0;

      int var18 = switch (var1) {
         case BLIZZARD -> 240;
         case SNOW -> 200;
         case RAIN, THUNDER -> 220;
         case PETALS -> 150;
         case EMBERS -> 80;
         case FIREFLIES -> 45;
         default -> 0;
      };
      var18 = (int)(var18 * var2 * Q_WEATHER[q()]);
      double var19 = 14.0;
      double var21 = 9.0;
      if (partType != var1 || parts.length != var18) {
         partType = var1;
         parts = new double[var18][11];

         for (double[] var26 : parts) {
            Objects.requireNonNull(var7);
            var26[0] = 0.0 + (RND.nextDouble() * 2.0 - 1.0) * var19;
            Objects.requireNonNull(var7);
            var26[1] = 0.0 + (RND.nextDouble() * 2.0 - 1.0) * var21;
            Objects.requireNonNull(var7);
            var26[2] = 0.0 + (RND.nextDouble() * 2.0 - 1.0) * var19;
            var26[3] = RND.nextDouble() * 6.28;
            var26[4] = 0.6 + RND.nextDouble() * 0.8;
            double var14 = RND.nextGaussian();
            double var12 = RND.nextGaussian() * 0.6;
            double var10 = RND.nextGaussian();
            double var8 = Math.sqrt(var14 * var14 + var12 * var12 + var10 * var10) + 1.0E-9;
            var26[5] = var14 / var8;
            var26[6] = var12 / var8;
            var26[7] = var10 / var8;
            var26[8] = (RND.nextBoolean() ? 1 : -1) * (1.2 + RND.nextDouble() * 2.6);
            var26[9] = 0.75 + RND.nextDouble() * 0.6;
            var26[10] = RND.nextDouble();
         }
      }

      for (double[] var58 : parts) {
         double var49 = var58[3];
         double var48 = var58[4];
         double var50;
         double var51;
         double var62;
         switch (var1) {
            case BLIZZARD:
               var50 = -8.5 * var48;
               var51 = -4.0 * var48;
               var62 = 2.8 * var48;
               break;
            case SNOW:
               var50 = 0.4 + 0.5 * Math.sin(var5 * 0.8 + var49);
               var51 = -1.3 * var48;
               var62 = 0.3 * Math.cos(var5 * 0.7 + var49);
               break;
            case RAIN:
            case THUNDER:
               var50 = 0.6;
               var51 = -17.0 * var48;
               var62 = 0.2;
               break;
            case PETALS:
               var50 = 0.7 + 0.8 * Math.sin(var5 * 0.9 + var49);
               var51 = -0.55 * var48 - 0.25 * Math.sin(var5 * 2.1 + var49 * 2.0);
               var62 = 0.45 * Math.cos(var5 * 0.7 + var49);
               break;
            case EMBERS:
               var50 = 0.3 * Math.sin(var5 * 1.3 + var49);
               var51 = 0.9 * var48;
               var62 = 0.3 * Math.cos(var5 + var49);
               break;
            default:
               var50 = 0.4 * Math.sin(var5 * 0.5 + var49);
               var51 = 0.25 * Math.sin(var5 * 0.7 + var49 * 2.0);
               var62 = 0.4 * Math.cos(var5 * 0.45 + var49);
         }

         double var27 = var62;
         var58[0] += var50 * var4;
         var58[1] += var51 * var4;
         var58[2] += var27 * var4;
         double var29 = var58[0];
         Objects.requireNonNull(var7);
         double var31 = wrap(var29 - 0.0, var19);
         double var33 = var58[1];
         Objects.requireNonNull(var7);
         double var35 = wrap(var33 - 0.0, var21);
         double var37 = var58[2];
         Objects.requireNonNull(var7);
         double var39 = wrap(var37 - 0.0, var19);
         Objects.requireNonNull(var7);
         var58[0] = 0.0 + var31;
         Objects.requireNonNull(var7);
         var58[1] = 0.0 + var35;
         Objects.requireNonNull(var7);
         var58[2] = 0.0 + var39;
         if (!(var31 * fx + var35 * fy + var39 * fz < 0.3)) {
            double var41 = Math.sqrt(var31 * var31 + var35 * var35 + var39 * var39);
            float var43 = (float)Math.min(1.0, 5.0 / Math.max(0.5, var41));
            float var44 = (float)(1.0 - Math.max(0.0, Math.min(1.0, (var41 - 9.0) / 6.0)));
            switch (var1) {
               case BLIZZARD:
                  spriteStreak(
                     var16,
                     var31 - var50 * 0.06,
                     var35 - var51 * 0.06,
                     var39 - var27 * 0.06,
                     var31,
                     var35,
                     var39,
                     0.07,
                     16052991,
                     var3 * var44 * (0.45F + 0.4F * var43)
                  );
                  break;
               case SNOW:
                  float var61 = var3 * var44 * (0.55F + 0.4F * var43);
                  if (!var17 || !(var58[10] < 0.55)) {
                     sprite(var16, var31, var35, var39, 0.1 * var58[9], 1, 16777215, var61 * 0.85F);
                  } else if (flakeCount < flakeX.length) {
                     int var46 = flakeCount++;
                     flakeX[var46] = var31;
                     flakeY[var46] = var35;
                     flakeZ[var46] = var39;
                     flakeS[var46] = 0.3 * var58[9];
                     flakeR[var46] = var58[3] + var5 * var58[8] * 0.12;
                     flakeA[var46] = var61;
                  }
                  break;
               case RAIN:
               case THUNDER:
                  spriteStreak(
                     var16,
                     var31 - var50 * 0.035,
                     var35 - var51 * 0.035,
                     var39 - var27 * 0.035,
                     var31,
                     var35,
                     var39,
                     0.05,
                     12767468,
                     var3 * var44 * (0.3F + 0.35F * var43)
                  );
                  break;
               case PETALS:
                  double var60 = var58[3] + var5 * var58[8];
                  int var47 = Gfx.lerpColor(16777215, 16765670, (float)var58[10]);
                  petal(var16, var31, var35, var39, 0.16 * var58[9], var58[5], var58[6], var58[7], var60, var47, var3 * var44 * 0.95F);
                  break;
               case EMBERS:
                  float var59 = (float)(0.5 + 0.5 * Math.sin(var5 * 9.0 + var49 * 3.0));
                  sprite(var16, var31, var35, var39, 0.22 * var58[9], 2, Gfx.lerpColor(16726815, 16760906, var59), var3 * var44 * (0.5F + 0.5F * var59));
                  break;
               default:
                  float var45 = (float)Math.pow(0.5 + 0.5 * Math.sin(var5 * 2.2 + var49 * 4.0), 2.0);
                  sprite(var16, var31, var35, var39, 0.6, 2, 14090090, var3 * var44 * (0.15F + 0.85F * var45));
            }
         }
      }

      if (flakeCount > 0) {
         VertexConsumer var57 = var0.getBuffer(RenderTypes.text(SkyTextures.SNOWFLAKE));

         for (int var55 = 0; var55 < flakeCount; var55++) {
            flake(var57, flakeX[var55], flakeY[var55], flakeZ[var55], flakeS[var55], flakeR[var55], flakeA[var55]);
         }

         flakeCount = 0;
      }
   }

   private static void flake(VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, float var11) {
      if (!(var11 <= 0.02F)) {
         double var12 = var7 / 2.0;
         double var14 = Math.cos(var9) * var12;
         double var16 = Math.sin(var9) * var12;
         double var18 = rx * var14 + ux * var16;
         double var20 = ry * var14 + uy * var16;
         double var22 = rz * var14 + uz * var16;
         double var24 = -rx * var16 + ux * var14;
         double var26 = -ry * var16 + uy * var14;
         double var28 = -rz * var16 + uz * var14;
         int var30 = Gfx.argbRaw(16777215, var11);
         tquad(
            var0,
            p(var1 - var18 - var24, var3 - var20 - var26, var5 - var22 - var28),
            p(var1 + var18 - var24, var3 + var20 - var26, var5 + var22 - var28),
            p(var1 + var18 + var24, var3 + var20 + var26, var5 + var22 + var28),
            p(var1 - var18 + var24, var3 - var20 + var26, var5 - var22 + var28),
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            var30
         );
      }
   }

   private static void tv(VertexConsumer var0, double var1, double var3, double var5, float var7, float var8, int var9) {
      var0.addVertex(base, (float)var1, (float)var3, (float)var5).setColor(var9).setUv(var7, var8).setOverlay(0).setLight(15728880).setNormal(0.0F, 1.0F, 0.0F);
   }

   private static void tquad(
      VertexConsumer var0, double[] var1, double[] var2, double[] var3, double[] var4, float var5, float var6, float var7, float var8, int var9
   ) {
      double var10 = var2[1] - var1[1];
      double var12 = var3[2] - var1[2];
      double var14 = var2[2] - var1[2];
      double var16 = var3[1] - var1[1];
      double var18 = var10 * var12 - var14 * var16;
      double var20 = var3[0] - var1[0];
      double var22 = var2[0] - var1[0];
      double var24 = var14 * var20 - var22 * var12;
      double var26 = var22 * var16 - var10 * var20;
      if (var18 * var1[0] + var24 * var1[1] + var26 * var1[2] < 0.0) {
         tv(var0, var1[0], var1[1], var1[2], var5, var8, var9);
         tv(var0, var2[0], var2[1], var2[2], var7, var8, var9);
         tv(var0, var3[0], var3[1], var3[2], var7, var6, var9);
         tv(var0, var4[0], var4[1], var4[2], var5, var6, var9);
      } else {
         tv(var0, var4[0], var4[1], var4[2], var5, var6, var9);
         tv(var0, var3[0], var3[1], var3[2], var7, var6, var9);
         tv(var0, var2[0], var2[1], var2[2], var7, var8, var9);
         tv(var0, var1[0], var1[1], var1[2], var5, var8, var9);
      }
   }

   private static void sprite(VertexConsumer var0, double var1, double var3, double var5, double var7, int var9, int var10, float var11) {
      if (!(var11 <= 0.02F)) {
         double var12 = var7 / 2.0;
         int var14 = Gfx.argbRaw(var10, var11);
         float var15 = var9 * 0.25F;
         float var16 = var15 + 0.25F;
         tquad(
            var0,
            p(var1 - rx * var12 - ux * var12, var3 - ry * var12 - uy * var12, var5 - rz * var12 - uz * var12),
            p(var1 + rx * var12 - ux * var12, var3 + ry * var12 - uy * var12, var5 + rz * var12 - uz * var12),
            p(var1 + rx * var12 + ux * var12, var3 + ry * var12 + uy * var12, var5 + rz * var12 + uz * var12),
            p(var1 - rx * var12 + ux * var12, var3 - ry * var12 + uy * var12, var5 - rz * var12 + uz * var12),
            var15,
            0.0F,
            var16,
            1.0F,
            var14
         );
      }
   }

   private static void spriteStreak(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15, float var16
   ) {
      double var17;
      double var19;
      double var21;
      double var23;
      double var25;
      double var27;
      double var29;
      double var31;
      double var33;
      double var35;
      if (!(var16 <= 0.02F)
         && !(
            (
                  var35 = Math.sqrt(
                     (var33 = (var31 = var9 - var3) * (var29 = (var5 + var11) / 2.0) - (var27 = var11 - var5) * (var25 = (var3 + var9) / 2.0)) * var33
                        + (var23 = var27 * (var21 = (var1 + var7) / 2.0) - (var19 = var7 - var1) * var29) * var23
                        + (var17 = var19 * var25 - var31 * var21) * var17
                  )
               )
               < 1.0E-6
         )) {
         double var37 = var13 / 2.0 / var35;
         int var39 = Gfx.argbRaw(var15, var16);
         double var40;
         double var41;
         double var42;
         tquad(
            var0,
            p(var7 - (var42 = var33 * var37), var9 - (var41 = var23 * var37), var11 - (var40 = var17 * var37)),
            p(var7 + var42, var9 + var41, var11 + var40),
            p(var1 + var42, var3 + var41, var5 + var40),
            p(var1 - var42, var3 - var41, var5 - var40),
            0.75F,
            0.0F,
            1.0F,
            1.0F,
            var39
         );
      }
   }

   private static void petal(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, double var15, int var17, float var18
   ) {
      if (!(var18 <= 0.02F)) {
         double var19 = Math.cos(var15);
         double var21 = Math.sin(var15);
         double var23 = 1.0 - var19;
         double var25 = var19 + var9 * var9 * var23;
         double var27 = var11 * var9 * var23 + var13 * var21;
         double var29 = var13 * var9 * var23 - var11 * var21;
         double var31 = var9 * var13 * var23 + var11 * var21;
         double var33 = var11 * var13 * var23 - var9 * var21;
         double var35 = var19 + var13 * var13 * var23;
         double var37 = var7 / 2.0;
         int var39 = Gfx.argbRaw(var17, var18);
         tquad(
            var0,
            p(var1 - var25 * var37 - var31 * var37, var3 - var27 * var37 - var33 * var37, var5 - var29 * var37 - var35 * var37),
            p(var1 + var25 * var37 - var31 * var37, var3 + var27 * var37 - var33 * var37, var5 + var29 * var37 - var35 * var37),
            p(var1 + var25 * var37 + var31 * var37, var3 + var27 * var37 + var33 * var37, var5 + var29 * var37 + var35 * var37),
            p(var1 - var25 * var37 + var31 * var37, var3 - var27 * var37 + var33 * var37, var5 - var29 * var37 + var35 * var37),
            0.0F,
            0.0F,
            0.25F,
            1.0F,
            var39
         );
      }
   }

   private static void texDome(VertexConsumer var0, float var1, float var2, float var3, double var4) {
      texDome(var0, var1, 1.0F, texDist, var2, var3, var4);
   }

   private static void texDome(VertexConsumer var0, float var1, float var2, double var3, float var5, float var6, double var7) {
      if (!(var1 <= 0.01F) && !(var2 <= 0.01F)) {
         int var9 = Math.round(Math.min(1.0F, var1) * 255.0F);
         int var10 = Math.round(Math.min(1.0F, var2) * 255.0F) << 24 | var9 << 16 | var9 << 8 | var9;
         int var11 = q() == 0 ? 12 : 8;

         for (int var12 = 0; var12 < 360; var12 += var11) {
            double var13 = Math.toRadians(var12 + var11 / 2.0);
            if (!(-Math.sin(var13) * fx + Math.cos(var13) * fz < -0.55) || !(fy > -0.6) || !(fy < 0.6)) {
               for (int var15 = 0; var15 < TEX_EL.length - 1; var15++) {
                  texQuad(var0, var12, var12 + var11, TEX_EL[var15], TEX_EL[var15 + 1], var3, var5, var6, var7, var10);
               }
            }
         }
      }
   }

   private static void texQuad(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, float var11, float var12, double var13, int var15
   ) {
      double var16 = var1 / 360.0 + var11;
      var16 -= Math.floor(var16);
      double var18 = var16 + (var3 - var1) / 360.0;
      if (var18 > 1.0000001) {
         double var20 = var1 + (1.0 - var16) * 360.0;
         texPart(var0, var1, var20, var16, 1.0, var5, var7, var9, var12, var13, var15);
         texPart(var0, var20, var3, 0.0, var18 - 1.0, var5, var7, var9, var12, var13, var15);
      } else {
         texPart(var0, var1, var3, var16, var18, var5, var7, var9, var12, var13, var15);
      }
   }

   private static void texPart(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, float var15, double var16, int var18
   ) {
      float var19 = (float)((90.0 - var11) / 98.0);
      float var20 = (float)((90.0 - var9) / 98.0);
      double var21 = waveAt(var1, var9, var16) * var15;
      double var23 = waveAt(var3, var9, var16) * var15;
      double var25 = waveAt(var3, var11, var16) * var15;
      double var27 = waveAt(var1, var11, var16) * var15;
      double[] var29 = at(var1, var9 + var21, var13);
      double var30 = var29[0];
      double var32 = var29[1];
      double var34 = var29[2];
      double[] var36 = at(var3, var9 + var23, var13);
      double var37 = var36[0];
      double var39 = var36[1];
      double var41 = var36[2];
      double[] var43 = at(var3, var11 + var25, var13);
      double var44 = var43[0];
      double var46 = var43[1];
      double var48 = var43[2];
      double[] var50 = at(var1, var11 + var27, var13);
      tquad(var0, p(var30, var32, var34), p(var37, var39, var41), p(var44, var46, var48), var50, (float)var5, var19, (float)var7, var20, var18);
   }

   private static double waveAt(double var0, double var2, double var4) {
      double var6 = Math.toRadians(var0);
      double var8 = Math.max(0.0, Math.min(1.0, (var2 - 2.0) / 10.0)) * Math.max(0.0, Math.min(1.0, (80.0 - var2) / 20.0));
      return (Math.sin(var6 * 5.0 + var4 * 0.55) * 0.6 + Math.sin(var6 * 11.0 - var4 * 0.8) * 0.4) * var8;
   }

   private static double wrap(double var0, double var2) {
      double var4 = var2 * 2.0;
      var0 = (var0 + var2) % var4;
      if (var0 < 0.0) {
         var0 += var4;
      }

      return var0 - var2;
   }

   private static int mIdx(int var0, int var1) {
      return var1 * meshNA + Math.floorMod(var0, meshNA);
   }

   private static int samplePano(int[] var0, double var1, double var3) {
      short var5 = 1024;
      short var6 = 256;
      double var7 = var1 / 360.0 * var5 - 0.5;
      double var9 = (90.0 - var3) / 98.0 * var6 - 0.5;
      var7 -= Math.floor(var7 / var5) * var5;
      if (var9 < 0.0) {
         var9 = 0.0;
      }

      if (var9 > var6 - 1) {
         var9 = var6 - 1;
      }

      int var11 = (int)var7;
      int var12 = (int)var9;
      int var13 = (var11 + 1) % var5;
      int var14 = Math.min(var6 - 1, var12 + 1);
      float var15 = (float)(var7 - var11);
      float var16 = (float)(var9 - var12);
      int var17 = var0[var12 * var5 + var11];
      int var18 = var0[var12 * var5 + var13];
      int var19 = var0[var14 * var5 + var11];
      int var20 = var0[var14 * var5 + var13];
      int var21 = Math.round(bil(var17 >> 16 & 0xFF, var18 >> 16 & 0xFF, var19 >> 16 & 0xFF, var20 >> 16 & 0xFF, var15, var16));
      int var22 = Math.round(bil(var17 >> 8 & 0xFF, var18 >> 8 & 0xFF, var19 >> 8 & 0xFF, var20 >> 8 & 0xFF, var15, var16));
      int var23 = Math.round(bil(var17 & 0xFF, var18 & 0xFF, var19 & 0xFF, var20 & 0xFF, var15, var16));
      return var21 << 16 | var22 << 8 | var23;
   }

   private static float bil(int var0, int var1, int var2, int var3, float var4, float var5) {
      float var6 = var0 + (var1 - var0) * var4;
      float var7 = var2 + (var3 - var2) * var4;
      return var6 + (var7 - var6) * var5;
   }

   private static float lum(int var0) {
      return ((var0 >> 16 & 0xFF) * 0.3F + (var0 >> 8 & 0xFF) * 0.55F + (var0 & 0xFF) * 0.15F) / 255.0F;
   }

   private static void buildMesh(double var0) {
      int[] var3 = SkyTextures.base();
      meshStep = var0;
      meshVer = SkyTextures.version();
      meshNA = (int)Math.round(360.0 / var0);
      meshNE = (int)Math.ceil(94.0 / var0);
      int var4 = meshNA * (meshNE + 1);
      mX = new float[var4];
      mY = new float[var4];
      mZ = new float[var4];
      mAz = new float[var4];
      mEl = new float[var4];
      mBase = new int[var4];
      mFrame = new int[var4];
      mStamp = new int[var4];

      for (int var2 = 0; var2 <= meshNE; var2++) {
         float var5 = -4.0F + var2 * 94.0F / meshNE;
         double var6 = Math.toRadians(var5);
         double var8 = Math.cos(var6);

         for (int var10 = 0; var10 < meshNA; var10++) {
            float var11 = var10 * 360.0F / meshNA;
            double var12 = Math.toRadians(var11);
            int var14 = var2 * meshNA + var10;
            mX[var14] = (float)(-Math.sin(var12) * var8);
            mY[var14] = (float)Math.sin(var6);
            mZ[var14] = (float)(Math.cos(var12) * var8);
            mAz[var14] = var11;
            mEl[var14] = var5;
            mBase[var14] = samplePano(var3, var11, var5);
         }
      }

      mDetail = new byte[meshNA * meshNE];

      for (int var15 = 0; var15 < meshNE; var15++) {
         for (int var16 = 0; var16 < meshNA; var16++) {
            int var17 = mIdx(var16, var15);
            float var7 = 9.0F;
            float var18 = -9.0F;
            float var9 = mAz[var17];
            float var19 = mEl[var17];

            for (int var20 = 0; var20 <= 1; var20++) {
               for (int var21 = 0; var21 <= 1; var21++) {
                  float var13 = lum(samplePano(var3, var9 + (var21 + 0.5) * var0 / 2.0, var19 + (var20 + 0.5) * var0 / 2.0));
                  var7 = Math.min(var7, var13);
                  var18 = Math.max(var18, var13);
               }
            }

            mDetail[var15 * meshNA + var16] = (byte)(var18 - var7 > 0.1F ? 1 : 0);
         }
      }
   }

   private static float horizonA(float var0) {
      float var1 = Anim.clamp((var0 + 3.0F) / 6.0F);
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   private static int meshColor(int var0, double var1, double var3, float var5, int[] var6, float var7, double var8) {
      int var10 = var0 >> 16 & 0xFF;
      int var11 = var0 >> 8 & 0xFF;
      int var12 = var0 & 0xFF;
      if (var5 < 0.999F) {
         var10 = Math.round(var10 * var5);
         var11 = Math.round(var11 * var5);
         var12 = Math.round(var12 * var5);
      }

      if (var6 != null && var7 > 0.01F) {
         int var13 = samplePano(var6, var1 - var8, var3);
         var10 = Math.min(255, var10 + Math.round((var13 >> 16 & 0xFF) * var7));
         var11 = Math.min(255, var11 + Math.round((var13 >> 8 & 0xFF) * var7));
         var12 = Math.min(255, var12 + Math.round((var13 & 0xFF) * var7));
      }

      return var10 << 16 | var11 << 8 | var12;
   }

   private static int vertColor(int var0, float var1, int[] var2, float var3, double var4) {
      if (mStamp[var0] == frameNo) {
         return mFrame[var0];
      } else {
         int var6;
         mFrame[var0] = var6 = meshColor(mBase[var0], mAz[var0], mEl[var0], var1, var2, var3, var4);
         mStamp[var0] = frameNo;
         return var6;
      }
   }

   private static void cquad(
      double[] var0, double[] var1, double[] var2, double[] var3, int var4, float var5, int var6, float var7, int var8, float var9, int var10, float var11
   ) {
      double var12 = var1[1] - var0[1];
      double var14 = var2[2] - var0[2];
      double var16 = var1[2] - var0[2];
      double var18 = var2[1] - var0[1];
      double var20 = var12 * var14 - var16 * var18;
      double var22 = var2[0] - var0[0];
      double var24 = var1[0] - var0[0];
      double var26 = var16 * var22 - var24 * var14;
      double var28 = var24 * var18 - var12 * var22;
      if (var20 * var0[0] + var26 * var0[1] + var28 * var0[2] < 0.0) {
         v(var0[0], var0[1], var0[2], var4, var5);
         v(var1[0], var1[1], var1[2], var6, var7);
         v(var2[0], var2[1], var2[2], var8, var9);
         v(var3[0], var3[1], var3[2], var10, var11);
      } else {
         v(var3[0], var3[1], var3[2], var10, var11);
         v(var2[0], var2[1], var2[2], var8, var9);
         v(var1[0], var1[1], var1[2], var6, var7);
         v(var0[0], var0[1], var0[2], var4, var5);
      }
   }

   private static void drawSkyMesh(float var0, float var1, float var2, double var3, double var5, Minecraft var7) {
      if (!(var0 <= 0.01F)) {
         double var8 = q() != 0 && AutoPerf.allow(3) ? (q() == 1 ? 1.25 : 1.0) : 2.0;
         if (meshVer != SkyTextures.version() || var8 != meshStep || mX == null) {
            buildMesh(var8);
         }

         int[] var10 = var2 > 0.01F ? SkyTextures.fx() : null;
         int[] var11 = SkyTextures.base();
         frameNo++;
         double var12 = 70.0;

         try {
            var12 = ((Integer)var7.options.fov().get()).intValue();
         } catch (Throwable var82) {
         }

         double var14 = (double)var7.getWindow().getWidth() / Math.max(1, var7.getWindow().getHeight());
         double var16 = Math.toDegrees(Math.atan(Math.tan(Math.toRadians(Math.min(170.0, var12 * 1.6) / 2.0)) * Math.sqrt(1.0 + var14 * var14)));
         double var18 = Math.toRadians(Math.min(135.0, var16 + 45.0 + var8));
         double var20 = Math.cos(var18);
         boolean var22 = q() > 0 && AutoPerf.allow(2);
         float var23 = (float)var5;
         int var24 = q() >= 2 ? 1800 : 900;

         for (int var25 = 0; var25 < meshNE; var25++) {
            for (int var26 = 0; var26 < meshNA; var26++) {
               int var35 = mIdx(var26, var25);
               int var32;
               int var33;
               int var34;
               double var36 = mX[var35] + mX[var34 = mIdx(var26 + 1, var25)] + mX[var33 = mIdx(var26 + 1, var25 + 1)] + mX[var32 = mIdx(var26, var25 + 1)];
               double var28;
               double var30;
               double var38 = Math.sqrt(
                  var36 * var36
                     + (var30 = mY[var35] + mY[var34] + mY[var33] + mY[var32]) * var30
                     + (var28 = mZ[var35] + mZ[var34] + mZ[var33] + mZ[var32]) * var28
               );
               if (!(var38 < 1.0E-6) && !((var36 * fx + var30 * fy + var28 * fz) / var38 < var20)) {
                  float var40 = var0 * horizonA(mEl[var35]);
                  float var41 = var0 * horizonA(mEl[var32]);
                  if (!(var40 <= 0.003F) || !(var41 <= 0.003F)) {
                     if (var22 && var24 > 0 && mDetail[var25 * meshNA + Math.floorMod(var26, meshNA)] != 0) {
                        var24--;
                        float var84 = mAz[var35];
                        float var85 = mEl[var35];
                        float var86 = (float)(meshStep / 2.0);

                        for (int var83 = 0; var83 < 2; var83++) {
                           for (int var45 = 0; var45 < 2; var45++) {
                              double var46 = var84 + var45 * var86;
                              double var48 = var46 + var86;
                              double var50 = var85 + var83 * var86;
                              double var52 = var50 + var86;
                              int var54 = meshColor(samplePano(var11, var46, var50), var46, var50, var1, var10, var2, var3);
                              int var55 = meshColor(samplePano(var11, var48, var50), var48, var50, var1, var10, var2, var3);
                              int var56 = meshColor(samplePano(var11, var48, var52), var48, var52, var1, var10, var2, var3);
                              int var57 = meshColor(samplePano(var11, var46, var52), var46, var52, var1, var10, var2, var3);
                              float var58 = var0 * horizonA((float)var50);
                              float var59 = var0 * horizonA((float)var52);
                              double[] var60 = at(var46, var50, var23);
                              double var61 = var60[0];
                              double var63 = var60[1];
                              double var65 = var60[2];
                              double[] var67 = at(var48, var50, var23);
                              double var68 = var67[0];
                              double var70 = var67[1];
                              double var72 = var67[2];
                              double[] var74 = at(var48, var52, var23);
                              double var75 = var74[0];
                              double var77 = var74[1];
                              double var79 = var74[2];
                              double[] var81 = at(var46, var52, var23);
                              cquad(
                                 p(var61, var63, var65),
                                 p(var68, var70, var72),
                                 p(var75, var77, var79),
                                 var81,
                                 var54,
                                 var58,
                                 var55,
                                 var58,
                                 var56,
                                 var59,
                                 var57,
                                 var59
                              );
                           }
                        }
                     } else {
                        int var42 = vertColor(var35, var1, var10, var2, var3);
                        int var43 = vertColor(var34, var1, var10, var2, var3);
                        int var44 = vertColor(var33, var1, var10, var2, var3);
                        int var27 = vertColor(var32, var1, var10, var2, var3);
                        cquad(
                           p(mX[var35] * var5, mY[var35] * var5, mZ[var35] * var5),
                           p(mX[var34] * var5, mY[var34] * var5, mZ[var34] * var5),
                           p(mX[var33] * var5, mY[var33] * var5, mZ[var33] * var5),
                           p(mX[var32] * var5, mY[var32] * var5, mZ[var32] * var5),
                           var42,
                           var40,
                           var43,
                           var40,
                           var44,
                           var41,
                           var27,
                           var41
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static void ensureShaderLut(int var0, int var1) {
      if (shaderLutNA != var0 || shaderLutNE != var1 || shaderLutV == null) {
         float[][][] var11 = new float[var1 + 1][var0 + 1][3];
         float[][][] var12 = new float[var1][var0][3];

         for (int var10 = 0; var10 <= var1; var10++) {
            double var8 = Math.toRadians(-30.0 + var10 * 120.0 / var1);
            double var6 = Math.cos(var8);
            float var5 = (float)Math.sin(var8);

            for (int var4 = 0; var4 <= var0; var4++) {
               double var2 = Math.toRadians(var4 * 360.0 / var0);
               var11[var10][var4][0] = (float)(-Math.sin(var2) * var6);
               var11[var10][var4][1] = var5;
               var11[var10][var4][2] = (float)(Math.cos(var2) * var6);
            }
         }

         for (int var18 = 0; var18 < var1; var18++) {
            double var17 = Math.toRadians(-30.0 + (var18 + 0.5) * 120.0 / var1);
            double var16 = Math.cos(var17);
            float var15 = (float)Math.sin(var17);

            for (int var14 = 0; var14 < var0; var14++) {
               double var13 = Math.toRadians((var14 + 0.5) * 360.0 / var0);
               var12[var18][var14][0] = (float)(-Math.sin(var13) * var16);
               var12[var18][var14][1] = var15;
               var12[var18][var14][2] = (float)(Math.cos(var13) * var16);
            }
         }

         shaderLutV = var11;
         shaderLutM = var12;
         shaderLutNA = var0;
         shaderLutNE = var1;
      }
   }

   private static void releaseIdleCaches(boolean var0) {
      if (mX != null) {
         mEl = null;
         mAz = null;
         mZ = null;
         mY = null;
         mX = null;
         meshVer = -1;
      }

      if (lX != null) {
         lEl = null;
         lZ = null;
         lY = null;
         lX = null;
         lStamp = null;
         lCol = null;
      }

      if (!var0 && parts.length > 0) {
         parts = new double[0][0];
         partType = null;
      }

      SkyTextures.clearUnused();
   }

   private static float liveFade(SkyPreset var0) {
      if (var0 != lastLive) {
         lastLive = var0;
         liveSince = System.currentTimeMillis();
      }

      return Anim.outCubic(Anim.since(liveSince, 900L));
   }

   private static void buildLive(double var0) {
      liveStep = var0;
      liveNA = (int)Math.round(360.0 / var0);
      liveNE = (int)Math.ceil(94.0 / var0);
      int var2 = liveNA * (liveNE + 1);
      lX = new float[var2];
      lY = new float[var2];
      lZ = new float[var2];
      lEl = new float[var2];
      lCol = new int[var2];
      lStamp = new int[var2];

      for (int var3 = 0; var3 <= liveNE; var3++) {
         float var4 = -4.0F + var3 * 94.0F / liveNE;
         double var5 = Math.toRadians(var4);
         double var7 = Math.cos(var5);

         for (int var9 = 0; var9 < liveNA; var9++) {
            double var10 = Math.toRadians(var9 * 360.0 / liveNA);
            int var12 = var3 * liveNA + var9;
            lX[var12] = (float)(-Math.sin(var10) * var7);
            lY[var12] = (float)Math.sin(var5);
            lZ[var12] = (float)(Math.cos(var10) * var7);
            lEl[var12] = var4;
         }
      }
   }

   private static int liveCol(int var0, float var1) {
      if (lStamp[var0] == frameNo) {
         return lCol[var0];
      } else {
         int var2 = LiveSky.MAIN.color(lX[var0], lY[var0], lZ[var0], lEl[var0]);
         if (var1 < 0.999F || var1 > 1.001F) {
            int var3 = Math.min(255, Math.round((var2 >> 16 & 0xFF) * var1));
            int var4 = Math.min(255, Math.round((var2 >> 8 & 0xFF) * var1));
            int var5 = Math.min(255, Math.round((var2 & 0xFF) * var1));
            var2 = var3 << 16 | var4 << 8 | var5;
         }

         lCol[var0] = var2;
         lStamp[var0] = frameNo;
         return var2;
      }
   }

   private static void drawLiveSky(float var0, float var1, Minecraft var2) {
      if (!(var0 <= 0.01F)) {
         double var3 = q() != 0 && AutoPerf.allow(3) ? (q() == 1 ? 2.0 : 1.5) : 3.0;
         if (lX == null || var3 != liveStep) {
            buildLive(var3);
         }

         frameNo++;
         double var5 = 70.0;

         try {
            var5 = ((Integer)var2.options.fov().get()).intValue();
         } catch (Throwable var39) {
         }

         double var7 = (double)var2.getWindow().getWidth() / Math.max(1, var2.getWindow().getHeight());
         double var9 = Math.toDegrees(Math.atan(Math.tan(Math.toRadians(Math.min(170.0, var5 * 1.6) / 2.0)) * Math.sqrt(1.0 + var7 * var7)));
         double var11 = Math.cos(Math.toRadians(Math.min(135.0, var9 + 45.0 + var3)));
         double var13 = skyD;
         int var15 = q() >= 2 ? 14000 : (q() == 1 ? 7000 : 3000);
         if (!AutoPerf.allow(5)) {
            var15 = 0;
         }

         for (int var16 = 0; var16 < liveNE; var16++) {
            float var17 = var0 * horizonA(lEl[var16 * liveNA]);
            float var18 = var0 * horizonA(lEl[(var16 + 1) * liveNA]);
            if (!(var17 <= 0.003F) || !(var18 <= 0.003F)) {
               for (int var19 = 0; var19 < liveNA; var19++) {
                  int var20 = var16 * liveNA + var19;
                  int var21 = var16 * liveNA + (var19 + 1) % liveNA;
                  int var22 = var21 + liveNA;
                  int var23 = var20 + liveNA;
                  double var24 = lX[var20] + lX[var21] + lX[var22] + lX[var23];
                  double var26 = lY[var20] + lY[var21] + lY[var22] + lY[var23];
                  double var28 = lZ[var20] + lZ[var21] + lZ[var22] + lZ[var23];
                  double var30 = Math.sqrt(var24 * var24 + var26 * var26 + var28 * var28);
                  if (!(var30 < 1.0E-6) && !((var24 * fx + var26 * fy + var28 * fz) / var30 < var11)) {
                     int var32 = liveCol(var20, var1);
                     int var33 = liveCol(var21, var1);
                     int var34 = liveCol(var22, var1);
                     int var35 = liveCol(var23, var1);
                     if (var15 > 0) {
                        float var36 = Math.min(Math.min(lum(var32), lum(var33)), Math.min(lum(var35), lum(var34)));
                        float var37 = Math.max(Math.max(lum(var32), lum(var33)), Math.max(lum(var35), lum(var34)));
                        int var38 = var37 - var36 > 0.3F ? 3 : (var37 - var36 > 0.1F ? 2 : 1);
                        if (var38 > 1) {
                           var15 -= (var38 + 1) * (var38 + 1) - 4;
                           liveSub(var19, var16, var38, var32, var33, var34, var35, var0, var1, var13);
                           continue;
                        }
                     }

                     cquad(
                        p(lX[var20] * var13, lY[var20] * var13, lZ[var20] * var13),
                        p(lX[var21] * var13, lY[var21] * var13, lZ[var21] * var13),
                        p(lX[var22] * var13, lY[var22] * var13, lZ[var22] * var13),
                        p(lX[var23] * var13, lY[var23] * var13, lZ[var23] * var13),
                        var32,
                        var17,
                        var33,
                        var17,
                        var34,
                        var18,
                        var35,
                        var18
                     );
                  }
               }
            }
         }
      }
   }

   public static boolean tintFog(Vector4f var0) {
      if (fogMix <= 0.01F) {
         return false;
      } else {
         var0.x = var0.x + (fogR - var0.x) * fogMix;
         var0.y = var0.y + (fogG - var0.y) * fogMix;
         var0.z = var0.z + (fogB - var0.z) * fogMix;
         return true;
      }
   }

   private static void updateFog(float var0, float var1) {
      float var2 = 0.0F;
      float var3 = 0.0F;
      float var4 = 0.0F;

      for (int var5 = 0; var5 < 8; var5++) {
         double[] var6 = dir(var5 * 45.0, 1.5);
         int var7 = LiveSky.MAIN.color(var6[0], var6[1], var6[2], 1.5F);
         var2 += var7 >> 16 & 0xFF;
         var3 += var7 >> 8 & 0xFF;
         var4 += var7 & 0xFF;
      }

      fogR = Math.min(1.0F, var2 / 8.0F / 255.0F * var1);
      fogG = Math.min(1.0F, var3 / 8.0F / 255.0F * var1);
      fogB = Math.min(1.0F, var4 / 8.0F / 255.0F * var1);
      fogMix = Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static boolean drawLiveShader(SkyPreset var0, float var1, float var2, double var3, Config var5, MultiBufferSource var6, Minecraft var7) {
      if (!(var6 instanceof BufferSource var8 && LiveSkyShader.ready())) {
         return false;
      } else if (var1 <= 0.01F) {
         return true;
      } else {
         try {
            var8.endBatch(RenderTypes.debugQuads());
            LiveSkyShader.params(var0, aurora1(var0), aurora2(var0), var3, var5, base);
            VertexConsumer var9 = var6.getBuffer(LiveSkyShader.type());
            float var10 = (float)(var3 * 2.2);
            int var11 = Math.max(0, Math.min(255, Math.round(var2 / 2.0F * 255.0F)));
            int var12 = Math.max(0, Math.min(255, Math.round(var1 * 255.0F)));
            double var13 = 70.0;

            try {
               var13 = ((Integer)var7.options.fov().get()).intValue();
            } catch (Throwable var34) {
            }

            double var15 = (double)var7.getWindow().getWidth() / Math.max(1, var7.getWindow().getHeight());
            double var17 = Math.toDegrees(Math.atan(Math.tan(Math.toRadians(Math.min(170.0, var13 * 1.6) / 2.0)) * Math.sqrt(1.0 + var15 * var15)));
            double var19 = Math.cos(Math.toRadians(Math.min(135.0, var17 + 50.0)));
            float var21 = (float)skyD;
            int var22 = q() != 0 && AutoPerf.level() < 1 ? 36 : 24;
            int var23 = q() != 0 && AutoPerf.level() < 1 ? 20 : 14;
            ensureShaderLut(var22, var23);

            for (int var24 = 0; var24 < var23; var24++) {
               float[][] var25 = shaderLutV[var24];
               float[][] var26 = shaderLutV[var24 + 1];
               float[][] var27 = shaderLutM[var24];

               for (int var28 = 0; var28 < var22; var28++) {
                  float[] var29 = var27[var28];
                  if (!(var29[0] * (float)fx + var29[1] * (float)fy + var29[2] * (float)fz < var19)) {
                     float[] var30 = var25[var28];
                     float[] var31 = var25[var28 + 1];
                     float[] var32 = var26[var28 + 1];
                     float[] var33 = var26[var28];
                     var9.addVertex(base, var30[0] * var21, var30[1] * var21, var30[2] * var21).setUv(var10, 0.0F).setColor(var11, 0, 0, var12);
                     var9.addVertex(base, var31[0] * var21, var31[1] * var21, var31[2] * var21).setUv(var10, 0.0F).setColor(var11, 0, 0, var12);
                     var9.addVertex(base, var32[0] * var21, var32[1] * var21, var32[2] * var21).setUv(var10, 0.0F).setColor(var11, 0, 0, var12);
                     var9.addVertex(base, var33[0] * var21, var33[1] * var21, var33[2] * var21).setUv(var10, 0.0F).setColor(var11, 0, 0, var12);
                  }
               }
            }

            var8.endBatch(LiveSkyShader.type());
            return true;
         } catch (Throwable var35) {
            LiveSkyShader.disable(var35);
            return false;
         }
      }
   }

   private static void liveSub(int var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8, double var9) {
      double var13 = var0 * 360.0 / liveNA;
      double var15 = (var0 + 1) * 360.0 / liveNA;
      float var17 = lEl[var1 * liveNA];
      float var18 = lEl[(var1 + 1) * liveNA];

      for (int var12 = 0; var12 <= var2; var12++) {
         float var11 = var17 + (var18 - var17) * var12 / var2;
         double var19 = Math.toRadians(var11);
         double var21 = Math.cos(var19);
         double var23 = Math.sin(var19);

         for (int var25 = 0; var25 <= var2; var25++) {
            int var27 = var12 * (var2 + 1) + var25;
            double var28 = Math.toRadians(var13 + (var15 - var13) * var25 / var2);
            float var30 = (float)(-Math.sin(var28) * var21);
            float var31 = (float)var23;
            float var32 = (float)(Math.cos(var28) * var21);
            SUB_P[var27][0] = var30;
            SUB_P[var27][1] = var31;
            SUB_P[var27][2] = var32;
            int var26;
            if (var25 == 0 && var12 == 0) {
               var26 = var3;
            } else if (var25 == var2 && var12 == 0) {
               var26 = var4;
            } else if (var25 == var2 && var12 == var2) {
               var26 = var5;
            } else if (var25 == 0 && var12 == var2) {
               var26 = var6;
            } else {
               var26 = LiveSky.MAIN.color(var30, var31, var32, var11);
               if (var8 < 0.999F || var8 > 1.001F) {
                  int var33 = Math.min(255, Math.round((var26 >> 16 & 0xFF) * var8));
                  int var34 = Math.min(255, Math.round((var26 >> 8 & 0xFF) * var8));
                  int var35 = Math.min(255, Math.round((var26 & 0xFF) * var8));
                  var26 = var33 << 16 | var34 << 8 | var35;
               }
            }

            SUB_COL[var27] = var26;
         }
      }

      for (int var37 = 0; var37 < var2; var37++) {
         float var36 = var7 * horizonA(var17 + (var18 - var17) * var37 / var2);
         float var38 = var7 * horizonA(var17 + (var18 - var17) * (var37 + 1) / var2);

         for (int var20 = 0; var20 < var2; var20++) {
            int var39 = var37 * (var2 + 1) + var20;
            int var22 = var39 + 1;
            int var40 = var39 + var2 + 1;
            int var24 = var40 + 1;
            cquad(
               p(SUB_P[var39][0] * var9, SUB_P[var39][1] * var9, SUB_P[var39][2] * var9),
               p(SUB_P[var22][0] * var9, SUB_P[var22][1] * var9, SUB_P[var22][2] * var9),
               p(SUB_P[var24][0] * var9, SUB_P[var24][1] * var9, SUB_P[var24][2] * var9),
               p(SUB_P[var40][0] * var9, SUB_P[var40][1] * var9, SUB_P[var40][2] * var9),
               SUB_COL[var39],
               var36,
               SUB_COL[var22],
               var36,
               SUB_COL[var24],
               var38,
               SUB_COL[var40],
               var38
            );
         }
      }
   }

   private static void drawBody(SkyPreset var0, float var1, double var2) {
      LiveSky.Body var4 = LiveSky.body(var0);
      if (var4 != null && !(var1 <= 0.01F)) {
         double var9 = skyD * 0.995;
         double var11 = Math.toRadians(var4.az());
         double var13 = Math.toRadians(var4.el());
         double var15 = -Math.sin(var11) * Math.cos(var13);
         double var5;
         double var7;
         if (!(var15 * fx + (var7 = Math.sin(var13)) * fy + (var5 = Math.cos(var11) * Math.cos(var13)) * fz < 0.2)) {
            double var17 = Math.cos(var11);
            double var19 = 0.0;
            double var21 = Math.sin(var11);
            double var23 = var7 * var21 - var5 * var19;
            double var25 = var5 * var17 - var15 * var21;
            double var27 = var15 * var19 - var7 * var17;
            double[] var29 = new double[]{var15, var7, var5, var17, var19, var21, var23, var25, var27};
            double var30 = Math.toRadians(var4.radius());
            int var32 = var4.color();
            if (var4.kind() == 0) {
               bodyRing(var29, var9, 0.0, var30 * 0.8, 16777215, var1, Gfx.lerpColor(var32, 16777215, 0.6F), var1, 40, 0.0, var2);
               bodyRing(var29, var9, var30 * 0.8, var30, Gfx.lerpColor(var32, 16777215, 0.6F), var1, var32, var1, 40, 0.0, var2);
               bodyRing(var29, var9, var30, var30 * 1.25, var32, var1, var32, 0.0F, 40, 0.0, var2);
               bodyRing(var29, var9, var30 * 1.25, var30 * 3.2, var32, var1 * 0.3F, var32, 0.0F, 40, 0.0, var2);
            } else if (var4.kind() == 1) {
               int var33 = Gfx.lerpColor(var32, 16777215, 0.35F);
               int var34 = Gfx.lerpColor(var32, 0, 0.18F);
               bodyRing(var29, var9, 0.0, var30 * 0.7, var33, var1, var32, var1, 40, 0.0, var2);
               bodyRing(var29, var9, var30 * 0.7, var30, var32, var1, var34, var1, 40, 0.0, var2);
               bodyRing(var29, var9, var30, var30 * 1.08, var34, var1, var34, 0.0F, 40, 0.0, var2);
               bodyRing(var29, var9, var30 * 1.08, var30 * 3.4, var32, var1 * 0.16F, var32, 0.0F, 40, 0.0, var2);
               int var35 = Gfx.lerpColor(var32, 0, 0.22F);
               double[][] var36 = new double[][]{{-0.3, 0.25, 0.28}, {0.28, 0.05, 0.22}, {0.05, -0.35, 0.18}};

               for (double[] var40 : var36) {
                  double var41 = var40[0] * Math.sin(var30);
                  double var43 = var40[1] * Math.sin(var30);
                  double[] var45 = new double[]{
                     var15 * Math.cos(var30 * 0.3) + var17 * var41 + var23 * var43,
                     var7 * Math.cos(var30 * 0.3) + var19 * var41 + var25 * var43,
                     var5 * Math.cos(var30 * 0.3) + var21 * var41 + var27 * var43,
                     var17,
                     var19,
                     var21,
                     var23,
                     var25,
                     var27
                  };
                  bodyRing(var45, var9 * 0.999, 0.0, var30 * var40[2], var35, var1 * 0.35F, var35, 0.0F, 20, 0.0, var2);
               }
            } else if (var4.kind() == 3) {
               int var48 = aurora1(var0);
               bodyRing(var29, var9, var30, var30 * 1.6, var48, var1 * 0.45F, var48, 0.0F, 48, 0.0, var2);
               byte var50 = 64;

               for (int var52 = 0; var52 < var50; var52++) {
                  double var53 = -var30 + 2.0 * var30 * var52 / var50;
                  double var54 = var53 + 2.0 * var30 / var50;
                  double var55 = (var53 + var54) / 2.0 / var30;
                  if (!LiveSky.synthGap(var55, var2)) {
                     double var42 = Math.sqrt(Math.max(0.0, var30 * var30 - var53 * var53));
                     double var44 = Math.sqrt(Math.max(0.0, var30 * var30 - var54 * var54));
                     int var46 = LiveSky.synthColor(var53 / var30);
                     int var47 = LiveSky.synthColor(var54 / var30);
                     quad(
                        disc(var29, -var42, var53, var9),
                        disc(var29, var42, var53, var9),
                        disc(var29, var44, var54, var9),
                        disc(var29, -var44, var54, var9),
                        var46,
                        var1,
                        var46,
                        var1,
                        var47,
                        var1,
                        var47,
                        var1
                     );
                  }
               }
            } else {
               int var49 = aurora1(var0);
               int var51 = aurora2(var0);
               bodyRing(var29, var9, 0.0, var30, 262664, var1, 262664, var1, 48, 0.0, var2);
               bodyRing(var29, var9, var30, var30 * 1.035, 16774364, var1, 16774364, var1, 64, 0.25, var2);
               bodyRing(var29, var9, var30 * 1.035, var30 * 1.2, Gfx.lerpColor(var49, 16777215, 0.4F), var1 * 0.95F, var49, 0.0F, 64, 0.5, var2);
               bodyRing(var29, var9, var30 * 1.2, var30 * 2.4, var51, var1 * 0.25F, var51, 0.0F, 64, 0.8, var2);
            }
         }
      }
   }

   private static double[] disc(double[] var0, double var1, double var3, double var5) {
      double var7 = var0[0] + var0[3] * var1 + var0[6] * var3;
      double var9 = var0[1] + var0[4] * var1 + var0[7] * var3;
      double var11 = var0[2] + var0[5] * var1 + var0[8] * var3;
      double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
      return p(var7 / var13 * var5, var9 / var13 * var5, var11 / var13 * var5);
   }

   private static void bodyRing(
      double[] var0, double var1, double var3, double var5, int var7, float var8, int var9, float var10, int var11, double var12, double var14
   ) {
      double var16 = Math.sin(var3);
      double var18 = Math.cos(var3);
      double var20 = Math.sin(var5);
      double var22 = Math.cos(var5);

      for (int var24 = 0; var24 < var11; var24++) {
         double var25 = var24 * Math.PI * 2.0 / var11;
         double var27 = (var24 + 1) * Math.PI * 2.0 / var11;
         float var29 = var12 > 0.0
            ? (float)(1.0 - var12 + var12 * (0.5 + 0.5 * Math.sin(var25 * 7.0 + var14 * 0.9) * Math.sin(var25 * 3.0 - var14 * 0.5)))
            : 1.0F;
         float var30 = var12 > 0.0
            ? (float)(1.0 - var12 + var12 * (0.5 + 0.5 * Math.sin(var27 * 7.0 + var14 * 0.9) * Math.sin(var27 * 3.0 - var14 * 0.5)))
            : 1.0F;
         double var31 = Math.cos(var25);
         double var33 = Math.sin(var25);
         double var35 = Math.cos(var27);
         double var37 = Math.sin(var27);
         quad(
            p(
               (var0[0] * var18 + (var0[3] * var31 + var0[6] * var33) * var16) * var1,
               (var0[1] * var18 + (var0[4] * var31 + var0[7] * var33) * var16) * var1,
               (var0[2] * var18 + (var0[5] * var31 + var0[8] * var33) * var16) * var1
            ),
            p(
               (var0[0] * var18 + (var0[3] * var35 + var0[6] * var37) * var16) * var1,
               (var0[1] * var18 + (var0[4] * var35 + var0[7] * var37) * var16) * var1,
               (var0[2] * var18 + (var0[5] * var35 + var0[8] * var37) * var16) * var1
            ),
            p(
               (var0[0] * var22 + (var0[3] * var35 + var0[6] * var37) * var20) * var1,
               (var0[1] * var22 + (var0[4] * var35 + var0[7] * var37) * var20) * var1,
               (var0[2] * var22 + (var0[5] * var35 + var0[8] * var37) * var20) * var1
            ),
            p(
               (var0[0] * var22 + (var0[3] * var31 + var0[6] * var33) * var20) * var1,
               (var0[1] * var22 + (var0[4] * var31 + var0[7] * var33) * var20) * var1,
               (var0[2] * var22 + (var0[5] * var31 + var0[8] * var33) * var20) * var1
            ),
            var7,
            var8 * var29,
            var7,
            var8 * var30,
            var9,
            var10 * var30,
            var9,
            var10 * var29
         );
      }
   }

   private static void drawPlayerFx(Minecraft var0, Config var1, MultiBufferSource var2, Vec3 var3, float var4, double var5, SkyPreset var7) {
      LocalPlayer var8 = var0.player;
      if (var8 != null && !var8.isInvisible()) {
         Vec3 var16 = var8.getPosition(var4);
         long var17 = System.currentTimeMillis();
         NowPlaying var19 = SpotifyClient.now();
         float var20 = var19.playing ? var19.beatPulse(var19.progressNow(var1.lyricsOffsetMs)) : 0.0F;
         int var21 = Theme.accent();
         int var22 = var7 != null ? aurora1(var7) : var21;
         if (var1.trail > 0 && SkyTextures.spritesReady()) {
            double var14 = 0.0 - lastTx;
            double var12 = 0.0 - lastTz;
            if (var17 - lastTrail > 35L && var14 * var14 + var12 * var12 > 9.0E-4) {
               lastTrail = var17;
               lastTx = 0.0;
               lastTz = 0.0;
               double var10 = (Math.random() - 0.5) * 0.35;
               double var24 = (Math.random() - 0.5) * 0.35;
               double[] var26 = new double[5];
               Objects.requireNonNull(var16);
               var26[0] = 0.0 + var10;
               Objects.requireNonNull(var16);
               var26[1] = 0.12 + Math.random() * 0.25;
               Objects.requireNonNull(var16);
               var26[2] = 0.0 + var24;
               var26[3] = var17;
               var26[4] = var17 / 1400.0 % 1.0;
               TRAIL.addLast(var26);
            }

            while (!TRAIL.isEmpty() && var17 - ((double[])TRAIL.peekFirst())[3] > 1300.0) {
               TRAIL.pollFirst();
            }

            if (!TRAIL.isEmpty()) {
               VertexConsumer var44 = var2.getBuffer(RenderTypes.text(SkyTextures.SPRITES));

               for (double[] var47 : TRAIL) {
                  float var9 = (float)((var17 - var47[3]) / 1300.0);
                  int var27 = var1.trail == 2 ? Gfx.hsv((float)var47[4], 0.65F, 1.0F) : (var1.trail == 3 ? var22 : var21);
                  double var28 = var9 * 0.35;
                  double var30 = var47[0];
                  Objects.requireNonNull(var3);
                  double var32 = var30 - 0.0;
                  double var34 = var47[1] + var28;
                  Objects.requireNonNull(var3);
                  double var36 = var34 - 0.0;
                  double var38 = var47[2];
                  Objects.requireNonNull(var3);
                  sprite(var44, var32, var36, var38 - 0.0, 0.32 * (1.0 - var9 * 0.6) * (1.0 + 0.4 * var20), 2, var27, (1.0F - var9) * 0.9F);
               }
            }
         } else if (!TRAIL.isEmpty()) {
            TRAIL.clear();
         }

         if (var1.aura) {
            quads = var2.getBuffer(RenderTypes.debugQuads());
            Objects.requireNonNull(var16);
            double var43 = 0.0;
            Objects.requireNonNull(var16);
            double var42 = 0.03;
            Objects.requireNonNull(var16);
            double var41 = 0.0;
            byte var45 = 40;
            float var40 = 0.35F + 0.65F * var20;
            double var46 = 0.55 + 0.08 * var20;
            double var48 = var46 + 0.16;

            for (int var29 = 0; var29 < var45; var29++) {
               double var49 = var29 * Math.PI * 2.0 / var45 + var5 * 0.6;
               double var50 = (var29 + 1) * Math.PI * 2.0 / var45 + var5 * 0.6;
               float var51 = (float)(0.5 + 0.5 * Math.cos(var49 * 3.0 - var5 * 2.4));
               float var35 = (0.18F + 0.45F * var51) * var40;
               int var52 = var1.trail == 2 ? Gfx.hsv((float)(((double)var29 / var45 + var5 * 0.1) % 1.0), 0.6F, 1.0F) : var21;
               quad(
                  p(var43 + Math.cos(var49) * var46, var42, var41 + Math.sin(var49) * var46),
                  p(var43 + Math.cos(var50) * var46, var42, var41 + Math.sin(var50) * var46),
                  p(var43 + Math.cos(var50) * var48, var42, var41 + Math.sin(var50) * var48),
                  p(var43 + Math.cos(var49) * var48, var42, var41 + Math.sin(var49) * var48),
                  var52,
                  var35,
                  var52,
                  var35,
                  var52,
                  0.0F,
                  var52,
                  0.0F
               );
            }

            quads = null;
         }
      }
   }

   private static double skyEl() {
      double var0 = -camPitch + 3.0F;
      return Core.cfg().lyricsUnderground && !skyOpen ? var0 : Math.max(-6.0, Math.min(45.0, var0));
   }

   private static double degPerPx(Minecraft var0, Config var1) {
      double var2 = var0.getWindow().getGuiScaledHeight();
      double var4 = Math.max(1.0, var2) / 2.0 / Math.tan(Math.toRadians(35.0));
      return Math.toDegrees(var1.lyricsSize / var4);
   }

   private static void drawLyrics(Minecraft var0, Config var1, MultiBufferSource var2, int var3, float var4) {
      NowPlaying var5 = SpotifyClient.now();
      long var6 = System.currentTimeMillis();
      int var8 = -1;
      long var9 = 0L;
      if (var5.hasTrack()
         && var5.lyricsState == NowPlaying.LyricsState.SYNCED
         && var5.playing
         && (var8 = var5.lineIndex(var9 = var5.progressNow(var1.lyricsOffsetMs + 120))) >= 0
         && var9 > var5.lineEnd(var8) + 400L) {
         var8 = -1;
      }

      double var11 = degPerPx(var0, var1);
      if (var8 != activeIdx || !String.valueOf(var5.trackId).equals(activeTrack)) {
         if (active != null) {
            active.exitAt = var6;
            exiting.add(active);
         }

         active = null;
         activeIdx = var8;
         activeTrack = String.valueOf(var5.trackId);
         if (var8 >= 0 && !var5.lines.get(var8).text().isBlank()) {
            active = new WorldSky.SkyLine(var5.lines.get(var8), camYaw, skyEl(), var11);
         }
      }

      exiting.removeIf(var2x -> var6 - var2x.exitAt > 520L);

      while (exiting.size() > 1) {
         exiting.remove(0);
      }

      for (WorldSky.SkyLine var14 : exiting) {
         drawLine(var0, var1, var2, var14, var3, -1.0F, var6, var4, var11);
      }

      if (active != null) {
         drawLine(var0, var1, var2, active, var3, var5.wordPosition(var8, var9), var6, var4, var11);
      }
   }

   private static double angDiff(double var0, double var2) {
      return ((var0 - var2) % 360.0 + 540.0) % 360.0 - 180.0;
   }

   private static void drawLine(
      Minecraft var0, Config var1, MultiBufferSource var2, WorldSky.SkyLine var3, int var4, float var5, long var6, float var8, double var9
   ) {
      if (var1.lyricsFollow && !var1.lyricsViewLock && var3.exitAt == 0L) {
         double var13 = angDiff(camYaw, var3.baseAz);
         double var15 = 1.0 - Math.exp(-3.0 * var8);
         if (Math.abs(var13) > 26.0) {
            var3.baseAz = var3.baseAz + (var13 - Math.signum(var13) * 26.0) * var15;
         }

         double var17 = skyEl() - var3.baseEl;
         double var19 = 1.0 - Math.exp(-(Math.abs(var17) > 6.0 ? 4.0 : 1.5) * var8);
         var3.baseEl += var17 * var19;
      }

      float var11;
      float var12;
      if (!((var12 = (1.0F - Anim.outCubic(var11 = var3.exitAt == 0L ? 0.0F : Anim.clamp((float)(var6 - var3.exitAt) / 480.0F))) * var1.lyricsOpacity) <= 0.01F)
         )
       {
         String[] var106 = var3.line.words();
         int var14 = var5 < 0.0F ? var106.length : (int)Math.floor(var5);
         Font var107 = var0.font;
         double var16 = dist * 0.9;
         float var18 = (float)(Math.toRadians(var9) * var16);
         int var108 = Gfx.w(" ", Gfx.LYRICS);
         int var20 = Gfx.lerpColor(var4, 656916, 0.75F);
         long var21 = !exiting.isEmpty() && var3.exitAt == 0L ? 420L : 0L;
         NowPlaying var23 = SpotifyClient.now();
         float var24 = var1.fxBeatPulse ? var23.beatPulse(var23.progressNow(var1.lyricsOffsetMs)) : 0.0F;
         boolean var25 = var1.lyricsUnderground && !skyOpen;
         int var26 = var1.lyricsGlowColor < 0 ? var4 : LYRIC_COLORS[Math.floorMod(var1.lyricsGlowColor, LYRIC_COLORS.length)];

         for (WorldSky.Chunk var28 : var3.chunks) {
            if (var3.exitAt != 0L || var28.from <= var14) {
               float var29 = var18 * var28.size;
               double var30 = var3.baseEl + var28.offEl + Anim.outCubic(var11) * 3.0F;
               double var32 = Math.toRadians(var3.baseAz + var28.offAz / Math.max(0.3, Math.cos(Math.toRadians(var30))));
               double var34 = Math.toRadians(var30);
               double var36 = -Math.sin(var32) * Math.cos(var34);
               double var38 = Math.sin(var34);
               double var40 = Math.cos(var32) * Math.cos(var34);
               double var42 = -Math.cos(var32);
               double var44 = -Math.sin(var32);
               double var46 = -var44 * var38;
               double var48 = var44 * var36 - var42 * var40;
               double var50 = var42 * var38;
               double var52 = Math.cos(var28.yawTilt);
               double var54 = Math.sin(var28.yawTilt);
               double var56 = var42 * var52 + var36 * var54;
               double var58 = var38 * var54;
               double var60 = var44 * var52 + var40 * var54;
               double var62 = Math.cos(var28.roll);
               double var64 = Math.sin(var28.roll);
               double var66 = var58 * var62 + var48 * var64;
               double var68 = var50 * var62 - var60 * var64;
               double var70 = var60 * var62 + var50 * var64;
               double var72 = var48 * var62 - var58 * var64;
               double var74 = var66 * var68 - var70 * var72;
               double var76 = var46 * var62 - var56 * var64;
               double var78 = var56 * var62 + var46 * var64;
               double var80 = var70 * var76 - var78 * var68;
               double var82 = var78 * var72 - var66 * var76;
               if (var74 * var36 + var80 * var38 + var82 * var40 > 0.0) {
                  var74 = -var74;
                  var80 = -var80;
                  var82 = -var82;
               }

               Matrix4f var84 = M0.set(base)
                  .mul(
                     TMP.set(
                        (float)var78 * var29,
                        (float)var66 * var29,
                        (float)var70 * var29,
                        0.0F,
                        (float)(-var76) * var29,
                        (float)(-var72) * var29,
                        (float)(-var68) * var29,
                        0.0F,
                        (float)var74 * var29,
                        (float)var80 * var29,
                        (float)var82 * var29,
                        0.0F,
                        (float)(var36 * var16),
                        (float)(var38 * var16),
                        (float)(var40 * var16),
                        1.0F
                     )
                  );
               float var85 = -var28.widthPx / 2.0F;

               for (int var86 = var28.from; var86 < var28.to; var86++) {
                  String var88 = var106[var86];
                  int var89 = Gfx.w(var88, Gfx.LYRICS);
                  boolean var90 = var3.exitAt != 0L || var86 <= var14;
                  if (var90 && var3.shown[var86] == 0L) {
                     var3.shown[var86] = Math.max(var6, var3.born + var21);
                  }

                  if (!var90) {
                     var85 += var89 + var108;
                  } else {
                     float var92 = Anim.since(var3.shown[var86], 450L);
                     float var93 = Anim.outCubic(var92);
                     float var94 = var93 * var12;
                     boolean var95 = var3.exitAt == 0L && var86 == var14;
                     Matrix4f var96 = WM.set(var84);
                     if (var95 && var24 > 0.01F) {
                        float var87 = 1.0F + 0.07F * var24;
                        var96.translate(var85 + var89 / 2.0F, 0.0F, 0.0F).scale(var87, var87, 1.0F).translate(-(var85 + var89 / 2.0F), 0.0F, 0.0F);
                     }

                     switch (var1.lyricsAnim) {
                        case 1:
                           float var109 = 1.3F - 0.3F * Anim.outBack(var92);
                           var96.translate(var85 + var89 / 2.0F, 0.0F, 0.0F).scale(var109, var109, 1.0F).translate(-var89 / 2.0F, -4.5F, 0.0F);
                           break;
                        case 2:
                           var96.translate(var85 - (1.0F - var93) * 10.0F, -4.5F, 0.0F);
                           break;
                        default:
                           var96.translate(var85, -4.5F + (1.0F - var93) * 3.0F, 0.0F);
                     }

                     int var97 = Q_GLOW[q()];
                     boolean var98 = var1.lyricsGlow && AutoPerf.allow(3);
                     if (var98 && var97 > 0) {
                        float var100 = var1.lyricsGlowStrength * (var95 ? 1.25F : 1.0F) * (8.0F / var97) * 0.75F;
                        float var101 = 5.5F;
                        Halo.draw(
                           new Matrix4f(var96),
                           -var101,
                           -var101 * 0.8F,
                           var89 + var101,
                           9.0F + var101 * 0.8F,
                           Gfx.argbRaw(var26, Math.min(0.35F, var94 * 0.18F * var100 / (8.0F / var97))),
                           var2
                        );
                     }

                     LZConfig var110 = ConfigManager.get();
                     Themes.Theme var111 = Themes.current();
                     boolean var102 = var110.textStyle == LZConfig.TextStyle.CLEAN;
                     if (var110.textShadow == 1) {
                        int var104 = var110.shadowColor != 0 ? var110.shadowColor : (var102 ? 1381162 : Col.darken(var111.a(), 0.75F));
                        word(var107, var2, var96, var88, 0.3F, 0.5F, 0.02F, var104 & 16777215, var94, var25);
                     } else if (var110.textShadow == 2) {
                        int var112 = var110.shadowColor != 0 ? var110.shadowColor : 657938;
                        word(var107, var2, var96, var88, 0.65F, 1.0F, 0.01F, var112 & 16777215, var94, var25);
                        word(var107, var2, var96, var88, 0.35F, 0.55F, 0.02F, var112 & 16777215, var94, var25);
                     }

                     int var105 = var95 ? Gfx.lerpColor(var4, 16777215, 0.35F) : var4;
                     word(var107, var2, var96, var88, 0.0F, 0.0F, 0.12F, var105, var94, var25);
                     var85 += var89 + var108;
                  }
               }
            }
         }
      }
   }

   private static Component lyricComp(String var0) {
      String var1 = String.valueOf(ConfigManager.get().font);
      if (!var1.equals(compFontId)) {
         COMP.clear();
         compFontId = var1;
         activeIdx = -2;
      } else if (COMP.size() > 400) {
         COMP.clear();
      }

      return COMP.computeIfAbsent(var0, var0x -> Gfx.comp(var0x, Gfx.LYRICS));
   }

   private static void word(
      Font var0, MultiBufferSource var1, Matrix4f var2, String var3, float var4, float var5, float var6, int var7, float var8, boolean var9
   ) {
      if (!(var8 <= 0.03F)) {
         Matrix4f var10 = SCR.set(var2).translate(var4, var5, var6);
         var0.drawInBatch(
            lyricComp(var3), 0.0F, 0.0F, Gfx.argbRaw(var7, var8), false, var10, var1, var9 ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL, 0, 15728880
         );
      }
   }

   private static final class Chunk {
      int from;
      int to;
      int widthPx;
      double offAz;
      double offEl;
      float yawTilt;
      float roll;
      float size = 1.0F;
   }

   private static final class SkyLine {
      final NowPlaying.Line line;
      final long[] shown;
      final List<WorldSky.Chunk> chunks = new ArrayList<>();
      double baseAz;
      double baseEl;
      final long born = System.currentTimeMillis();
      long exitAt = 0L;

      SkyLine(NowPlaying.Line var1, double var2, double var4, double var6) {
         this.line = var1;
         this.shown = new long[var1.words().length];
         this.baseAz = var2;
         this.baseEl = var4;
         String[] var11 = var1.words();
         int var12 = Gfx.w(" ", Gfx.LYRICS);
         int var13 = 0;

         while (var13 < var11.length) {
            int var15 = var11[var13].length();

            int var14;
            for (var14 = var13 + 1; var14 < var11.length && var14 - var13 < 3 && var15 + var11[var14].length() <= (var14 - var13 == 1 ? 12 : 9); var14++) {
               var15 += var11[var14].length();
            }

            WorldSky.Chunk var16 = new WorldSky.Chunk();
            var16.from = var13;
            var16.to = var14;

            for (int var17 = var13; var17 < var14; var17++) {
               var16.widthPx = var16.widthPx + Gfx.w(var11[var17], Gfx.LYRICS) + (var17 > var13 ? var12 : 0);
            }

            this.chunks.add(var16);
            var13 = var14;
         }

         double var45 = var12 * 3.4 * var6;
         int var46 = this.chunks.size();
         int var10 = var46 <= 2 ? 1 : (var46 >= 6 && WorldSky.RND.nextFloat() < 0.35F ? 3 : 2);
         if (var46 == 3 && WorldSky.RND.nextFloat() < 0.35F) {
            var10 = 1;
         }

         ArrayList var47 = new ArrayList();
         int var18 = 0;

         for (int var9 = 0; var9 < var10; var9++) {
            int var8 = var46 - var18;
            int var19 = var10 - var9;
            int var20 = var19 == 1
               ? var8
               : Math.max(1, Math.min(var8 - (var19 - 1), Math.round((float)var8 / var19 + (WorldSky.RND.nextFloat() - 0.5F) * 1.2F)));
            var47.add(new ArrayList<>(this.chunks.subList(var18, var18 + var20)));
            var18 += var20;
         }

         int var44 = WorldSky.RND.nextInt(var46);

         for (int var43 = 0; var43 < var46; var43++) {
            this.chunks.get(var43).size = (var43 == var44 ? 1.22F : 0.86F) + WorldSky.RND.nextFloat() * 0.2F;
         }

         double var48 = 21.0 * var6;
         double var21 = (WorldSky.RND.nextDouble() * 2.0 - 1.0) * 20.0;
         if (Math.signum(var21) == WorldSky.lastSide && WorldSky.RND.nextFloat() < 0.65F) {
            var21 = -var21;
         }

         WorldSky.lastSide = Math.signum(var21);
         double var23 = 2.5 + WorldSky.RND.nextDouble() * 6.0;
         double var25 = (WorldSky.RND.nextBoolean() ? 1 : -1) * (5.0 + WorldSky.RND.nextDouble() * 8.0);

         for (int var27 = 0; var27 < var47.size(); var27++) {
            List<WorldSky.Chunk> var28 = (List<WorldSky.Chunk>)var47.get(var27);
            double var29 = -var45;

            for (WorldSky.Chunk var32 : var28) {
               var29 += var45 + var32.widthPx * var6 * var32.size;
            }

            if (var29 > 58.0) {
               float var49 = (float)(58.0 / var29);

               for (WorldSky.Chunk var33 : var28) {
                  var33.size *= var49;
               }

               var29 = 58.0;
            }

            double var50 = var21 + var27 * var25 + (WorldSky.RND.nextDouble() - 0.5) * 4.0;
            double var53 = Math.max(0.0, 46.0 - var29 / 2.0);
            var50 = Math.max(-var53, Math.min(var53, var50));
            double var35 = var23 + (var47.size() - 1 - var27) * var48 + (WorldSky.RND.nextDouble() - 0.5) * var48 * 0.15;
            double var37 = var50 - var29 / 2.0;

            for (int var39 = 0; var39 < var28.size(); var39++) {
               WorldSky.Chunk var40 = (WorldSky.Chunk)var28.get(var39);
               double var41 = var40.widthPx * var6 * var40.size;
               var40.offAz = var37 + var41 / 2.0;
               var40.offEl = var35 + (var39 % 2 == 0 ? 0.8 : -0.6) + (WorldSky.RND.nextDouble() - 0.5) * 0.8;
               var37 += var41 + var45;
               var40.yawTilt = (float)Math.toRadians((WorldSky.RND.nextFloat() < 0.5F ? -1 : 1) * (5.0F + WorldSky.RND.nextFloat() * 14.0F));
               var40.roll = (float)Math.toRadians((WorldSky.RND.nextFloat() - 0.5F) * 9.0F);
            }
         }
      }
   }
}
