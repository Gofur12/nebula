package Dev.lyricszymu.app.sky;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.config.Storage;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.file.Files;
import java.time.LocalDateTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class LiveSkyShader {
   private static final Identifier TEX = Identifier.fromNamespaceAndPath("lyricszymu", "live_sky_params");
   private static final RenderPipeline PIPE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.fromNamespaceAndPath("lyricszymu", "pipeline/live_sky"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withVertexShader(Identifier.fromNamespaceAndPath("lyricszymu", "core/live_sky"))
      .withFragmentShader(Identifier.fromNamespaceAndPath("lyricszymu", "core/live_sky"))
      .withSampler("Sampler0")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, Mode.QUADS)
      .build();
   private static RenderType type;
   private static DynamicTexture tex;
   private static int state = 0;
   private static final int[] last = new int[16];
   private static final int[] next = new int[16];
   private static final Matrix3f INV3 = new Matrix3f();
   private static final float[] MAT_BUF = new float[10];

   private LiveSkyShader() {
   }

   public static boolean ready() {
      if (state != 0) {
         return state > 0;
      } else {
         try {
            if (!RenderSystem.getDevice().precompilePipeline(PIPE).isValid()) {
               Core.LOG.warn("Himmel-Shader laesst sich nicht kompilieren - nehme den alten Himmel");
               state = -1;
               return false;
            }

            NativeImage var0 = new NativeImage(16, 1, false);
            tex = new DynamicTexture(() -> "lyricszymu_live_sky", var0);
            Minecraft.getInstance().getTextureManager().register(TEX, tex);
            type = RenderType.create("lyricszymu_live_sky", RenderSetup.builder(PIPE).withTexture("Sampler0", TEX).createRenderSetup());
            state = 1;
            Core.LOG.info("Himmel-Shader aktiv");
         } catch (Throwable var1) {
            Core.LOG.warn("Himmel-Shader nicht verfuegbar - nehme den alten Himmel", var1);
            state = -1;
         }

         status(state > 0 ? "aktiv" : "aus (alter Himmel)");
         return state > 0;
      }
   }

   private static void status(String var0) {
      try {
         String var1 = "";

         try {
            var1 = RenderSystem.getDevice().getRenderer() + " / " + RenderSystem.getDevice().getVersion();
         } catch (Throwable var3) {
         }

         Files.writeString(Storage.dir().resolve("sky-status.txt"), LocalDateTime.now() + "\nHimmel-Shader: " + var0 + "\nGrafik: " + var1 + "\n");
      } catch (Throwable var4) {
      }
   }

   public static void disable(Throwable var0) {
      Core.LOG.warn("Himmel-Shader abgeschaltet", var0);
      state = -1;
      status("Fehler beim Zeichnen: " + var0);
   }

   public static RenderType type() {
      return type;
   }

   public static void params(SkyPreset var0, int var1, int var2, double var3, Config var5, Matrix4f var6) {
      float var7 = 1.0F;
      float var8 = 0.6F;
      float var9 = 1.0F;
      float var10 = 1.0F;
      if (var5 != null) {
         var7 = Math.max(0.2F, Math.min(1.5F, var5.skyPattern));
         var8 = Math.max(0.0F, Math.min(1.0F, var5.skyLively));
         var9 = var5.skyBreath <= 0.01F ? 1.0F : 0.85F + 0.15F * (float)Math.sin(var3 * 0.45 * Math.max(0.2F, var5.skyBreath));
         var10 = var5.fxAurora ? 1.0F : 0.0F;
      }

      next[0] = rgba(var0.top, 255);
      next[1] = rgba(var0.horizon, 255);
      next[2] = rgba(var1, 255);
      next[3] = rgba(var2, 255);
      LiveSky.Body var11 = LiveSky.body(var0);
      next[4] = var11 == null ? 0 : rgba(var11.color(), var11.kind() + 1);
      next[5] = bytes(b8(var7 / 1.5F), b8(var8), b8(var9), b8(var10));
      next[6] = var11 == null ? 0 : pair(var11.az() * 100.0, (var11.el() + 90.0) * 100.0);
      next[7] = (var11 == null ? 0 : pair(var11.radius() * 1000.0, 0.0) & -65536) | var0.ordinal() << 8;
      Matrix3f var12 = INV3.set(var6).invert();
      float[] var13 = MAT_BUF;
      var13[0] = var12.m00;
      var13[1] = var12.m01;
      var13[2] = var12.m02;
      var13[3] = var12.m10;
      var13[4] = var12.m11;
      var13[5] = var12.m12;
      var13[6] = var12.m20;
      var13[7] = var12.m21;
      var13[8] = var12.m22;
      var13[9] = 0.0F;

      for (int var14 = 0; var14 < 5; var14++) {
         next[8 + var14] = pair(enc(var13[var14 * 2]), enc(var13[var14 * 2 + 1]));
      }

      boolean var17 = false;

      for (int var15 = 0; var15 < 16; var15++) {
         if (next[var15] != last[var15]) {
            last[var15] = next[var15];
            var17 = true;
            int var16 = next[var15];
            tex.getPixels().setPixel(var15, 0, (var16 & 0xFF) << 24 | var16 >>> 8);
         }
      }

      if (var17) {
         tex.upload();
      }
   }

   private static int pair(double var0, double var2) {
      int var4 = (int)Math.max(0L, Math.min(65535L, Math.round(var0)));
      int var5 = (int)Math.max(0L, Math.min(65535L, Math.round(var2)));
      return var4 << 16 | var5;
   }

   private static double enc(float var0) {
      return (Math.max(-2.0F, Math.min(2.0F, var0)) + 2.0) / 4.0 * 65535.0;
   }

   private static int b8(float var0) {
      return Math.max(0, Math.min(255, Math.round(var0 * 255.0F)));
   }

   private static int rgba(int var0, int var1) {
      return (var0 & 16777215) << 8 | var1 & 0xFF;
   }

   private static int bytes(int var0, int var1, int var2, int var3) {
      return var0 << 24 | var1 << 16 | var2 << 8 | var3;
   }
}
