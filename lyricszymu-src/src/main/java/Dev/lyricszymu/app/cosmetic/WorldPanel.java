package Dev.lyricszymu.app.cosmetic;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.app.hud.SkyThumbs;
import Dev.lyricszymu.app.lyrics.NowPlaying;
import Dev.lyricszymu.app.lyrics.SpotifyClient;
import Dev.lyricszymu.app.sky.SkyImage;
import Dev.lyricszymu.app.sky.SkyPreset;
import Dev.lyricszymu.app.util.Fx;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import Dev.lyricszymu.gui.LyricsZymuScreen;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.render.Cosmetics;
import Dev.lyricszymu.render.Fonts;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.render.WorldLyrics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_12247;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_4184;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class WorldPanel {
   static final int W = 380;
   static final int H = 222;
   static final float K = 0.0105F;
   private static final float RCX = 98.0F;
   private static final float RCY = 104.0F;
   private static final float RR = 78.0F;
   private static final float BX = 62.0F;
   private static final float CX0 = 206.0F;
   private static final float CX1 = 366.0F;
   private static final int ACCENT = 13938487;
   private static final int ACCENT2 = 16771230;
   private static final int DEEP = 8018962;
   private static final int TOP = 1448742;
   private static final int BOTTOM = 724500;
   private static final int LIGHT = 15728880;
   private static class_1921 flat;
   private final class_243 pos;
   private final float rx;
   private final float rz;
   private final float nx;
   private final float nz;
   private final List<WorldPanel.Hit> hits = new ArrayList<>();
   private final Map<String, Float> hov = new HashMap<>();
   private int page;
   private int skyPage;
   private int hatPage;
   private int deathPage;
   private final long born = System.currentTimeMillis();
   private long closing = -1L;
   private long pageTime = 0L;
   private long lastNs = System.nanoTime();
   private float dt;
   private float spin;
   private boolean hovered;
   private boolean sndLand;
   private boolean sndClose;
   private float hx;
   private float hy;
   private static final String[] TABS = new String[]{"sky", "lyrics", "look", "cosm", "more"};
   private Matrix4f m;
   private float ox;
   private float oy;
   private class_4588 q;
   private final List<Runnable> late = new ArrayList<>();
   private int fontPage;

   private static void wear(String var0) {
      LZConfig var2 = lf();
      if (!"none".equals(var0)) {
         for (int var1 = 0; var1 < 5; var1++) {
            if (var0.equals(var2.slot(var1))) {
               var2.setSlot(var1, "none");
               return;
            }
         }

         for (int var4 = 0; var4 < 5; var4++) {
            if ("none".equals(var2.slot(var4))) {
               var2.setSlot(var4, var0);
               return;
            }
         }

         var2.setSlot(4, var0);
      } else {
         for (int var3 = 0; var3 < 5; var3++) {
            var2.setSlot(var3, "none");
         }
      }
   }

   private static class_1921 flat() {
      if (flat == null) {
         flat = class_1921.method_75940("lyricszymu_panel", class_12247.method_75927(class_10799.field_56865).method_75938());
      }

      return flat;
   }

   private static String tr(String var0) {
      return class_2561.method_43471("lyricszymu.wp." + var0).getString();
   }

   WorldPanel(class_310 var1) {
      class_4184 var2 = var1.field_1773.method_19418();
      Vector3fc var3 = var2.method_19335();
      double var4 = Math.sqrt(var3.x() * var3.x() + var3.z() * var3.z());
      float var6 = var4 < 1.0E-4 ? 0.0F : (float)(var3.x() / var4);
      float var7 = var4 < 1.0E-4 ? 1.0F : (float)(var3.z() / var4);
      class_243 var8 = var2.method_71156();
      this.pos = new class_243(var8.field_1352 + var6 * 3.2, var8.field_1351 - 0.05, var8.field_1350 + var7 * 3.2);
      this.nx = -var6;
      this.nz = -var7;
      this.rx = -var7;
      this.rz = var6;
      play(var1, class_3417.field_26980, 1.3F, 0.8F);
   }

   class_243 pos() {
      return this.pos;
   }

   boolean hovered() {
      return this.hovered;
   }

   boolean closing() {
      return this.closing >= 0L;
   }

   void close() {
      if (this.closing < 0L) {
         this.closing = System.currentTimeMillis();
      }
   }

   boolean finished() {
      return this.closing >= 0L && System.currentTimeMillis() - this.closing > 900L;
   }

   private float age() {
      return (float)(System.currentTimeMillis() - this.born);
   }

   private float closeAge() {
      return this.closing < 0L ? -1.0F : (float)(System.currentTimeMillis() - this.closing);
   }

   void tick(class_310 var1) {
      if (!this.sndLand && this.age() > 860.0F) {
         this.sndLand = true;
         play(var1, class_3417.field_14891, 1.8F, 0.3F);
      }

      if (!this.sndClose && this.closing >= 0L && this.closeAge() > 360.0F) {
         this.sndClose = true;
         play(var1, class_3417.field_26980, 1.0F, 0.7F);
      }
   }

   private static void play(class_310 var0, class_3414 var1, float var2, float var3) {
      try {
         var0.method_1483().method_4873(class_1109.method_4757(var1, var2, var3));
      } catch (Throwable var5) {
      }
   }

   private void aim(class_4184 var1) {
      this.hovered = false;
      if (!(this.age() < 1200.0F) && this.closing < 0L) {
         class_243 var4 = var1.method_71156();
         Vector3fc var5 = var1.method_19335();
         double var6 = var5.x() * this.nx + var5.z() * this.nz;
         double var2;
         if (!(var6 > -1.0E-4)
            && !((var2 = ((this.pos.field_1352 - var4.field_1352) * this.nx + (this.pos.field_1350 - var4.field_1350) * this.nz) / var6) <= 0.0)
            && !(var2 > 14.0)) {
            double var8 = var4.field_1352 + var5.x() * var2 - this.pos.field_1352;
            double var10 = var4.field_1351 + var5.y() * var2 - this.pos.field_1351;
            double var12 = var4.field_1350 + var5.z() * var2 - this.pos.field_1350;
            float var14 = (float)((var8 * this.rx + var12 * this.rz) / 0.0105F) + 190.0F;
            float var15 = 111.0F - (float)(var10 / 0.0105F);
            if (!(var14 < 14.0F) && !(var15 < 0.0F) && !(var14 > 380.0F) && !(var15 > 222.0F)) {
               this.hovered = true;
               this.hx = var14;
               this.hy = var15;
            }
         }
      }
   }

   private boolean over(float var1, float var2, float var3, float var4) {
      return this.hovered && this.hx >= var1 && this.hy >= var2 && this.hx < var1 + var3 && this.hy < var2 + var4;
   }

   private float hv(String var1, boolean var2) {
      float var3 = this.hov.getOrDefault(var1, 0.0F);
      var3 += ((var2 ? 1.0F : 0.0F) - var3) * Math.min(1.0F, this.dt * 14.0F);
      this.hov.put(var1, var3);
      return var3;
   }

   void click() {
      if (this.hovered && this.closing < 0L) {
         for (int var1 = this.hits.size() - 1; var1 >= 0; var1--) {
            WorldPanel.Hit var2 = this.hits.get(var1);
            if (this.hx >= var2.x() && this.hy >= var2.y() && this.hx < var2.x() + var2.w() && this.hy < var2.y() + var2.h()) {
               Fx.sound(Fx.Sfx.CLICK);
               var2.run().run();
               Core.saveConfig();
               ConfigManager.save();
               return;
            }
         }
      }
   }

   private void go(int var1) {
      if (var1 != this.page) {
         this.page = var1;
         this.pageTime = System.currentTimeMillis();
      }
   }

   void render(class_310 var1, class_4597 var2, Matrix4f var3) {
      class_4184 var10 = var1.field_1773.method_19418();
      this.aim(var10);
      long var11 = System.nanoTime();
      this.dt = Math.min(0.1F, (float)(var11 - this.lastNs) / 1.0E9F);
      this.lastNs = var11;
      float var13 = this.age();
      float var14 = this.closeAge();
      float var6;
      float var7;
      float var8;
      float var9;
      if (var14 < 0.0F) {
         var9 = inOut(clamp(var13 / 900.0F));
         var8 = outCubic(clamp((var13 - 820.0F) / 460.0F));
         var7 = outCubic(clamp((var13 - 1100.0F) / 300.0F));
         var6 = inOut(clamp((var13 - 1150.0F) / 400.0F));
      } else {
         var6 = 1.0F - inOut(clamp(var14 / 220.0F));
         var7 = 1.0F - clamp(var14 / 160.0F);
         var8 = 1.0F - inOut(clamp((var14 - 120.0F) / 300.0F));
         var9 = 1.0F - inOut(clamp((var14 - 380.0F) / 480.0F));
      }

      float var15 = 3.5F + 16.5F * (float)Math.exp(-var13 / 420.0F) + (var14 >= 0.0F ? 10.0F * clamp(var14 / 600.0F) : 0.0F);
      this.spin = this.spin + var15 * this.dt;
      class_243 var16 = var10.method_71156();
      float var17 = (float)Math.sin(System.currentTimeMillis() / 1200.0) * 0.012F * var8;
      Matrix4f var18 = new Matrix4f(this.rx, 0.0F, this.rz, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, this.nx, 0.0F, this.nz, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
      Matrix4f var19 = new Matrix4f(var3)
         .translate(
            (float)(this.pos.field_1352 - var16.field_1352),
            (float)(this.pos.field_1351 - var16.field_1351) + var17,
            (float)(this.pos.field_1350 - var16.field_1350)
         )
         .mul(var18);
      this.q = var2.method_73477(flat());
      this.hits.clear();
      this.late.clear();
      Config var20 = Core.cfg();
      NowPlaying var21 = SpotifyClient.now();
      boolean var22 = ThemeRenderer.isReGlass();
      UiTheme var23 = ThemeRenderer.getTheme();
      int var24 = ThemeRenderer.getReGlassPanelTop();
      int var25 = ThemeRenderer.getReGlassPanelBot();
      float var26 = Math.max(0.24F, Math.min(0.92F, (var24 >>> 24 & 0xFF) / 255.0F));
      float var27 = Math.max(0.2F, Math.min(0.92F, (var25 >>> 24 & 0xFF) / 255.0F));
      int var28 = ThemeRenderer.getAccent() & 16777215;
      int var29 = ThemeRenderer.getAccentSecondary() & 16777215;
      int var30 = ThemeRenderer.getReGlassRimTL() & 16777215;
      int var31 = ThemeRenderer.getReGlassRimTR() & 16777215;
      int var32 = ThemeRenderer.getReGlassRimBL() & 16777215;
      int var33 = ThemeRenderer.getReGlassRimBR() & 16777215;
      if (var8 > 0.01F) {
         float var5 = -0.96599996F;
         this.m = new Matrix4f(var19).translate(var5, 0.0F, 0.0F).scale(var8, 1.0F, 1.0F).translate(-var5, 0.0F, 0.0F);
         this.ox = 190.0F;
         this.oy = 111.0F;
         float var4 = Math.min(1.0F, var8 * 1.5F);
         if (var22) {
            this.roundV(62.0F, 0.0F, 318.0F, 222.0F, 19.0F, var24 & 16777215, var26 * var4, var25 & 16777215, var27 * var4, 0.0F);
            if (!Gfx.isUltraPerf()) {
               this.roundV(63.2F, 1.2F, 315.6F, 54.0F, 17.8F, 16777215, (ThemeRenderer.isReGlassLight() ? 0.24F : 0.14F) * var4, 16777215, 0.0F, 4.0E-4F);
            }

            this.roundSpecularRim(
               62.0F, 0.0F, 318.0F, 222.0F, 19.0F, 0.9F, var30, 0.78F * var4, var31, 0.48F * var4, var32, 0.24F * var4, var33, 0.12F * var4, 8.0E-4F
            );
            this.roundV(150.0F, 0.8F, 144.0F, 1.2F, 0.6F, 16777215, 0.38F * var4, var29, 0.14F * var4, 0.0012F);
         } else {
            int var34 = var23.accentPrimary & 16777215;
            int var35 = var23.accentSecondary & 16777215;
            int var36 = var23.panelBg & 16777215;
            int var37 = var23.panelBgBottom & 16777215;

            for (int var38 = 4; var38 >= 1; var38--) {
               this.round(
                  62.0F - var38 * 2.5F, -var38 * 2.5F, 318.0F + var38 * 5.0F, 222.0F + var38 * 5.0F, 19.0F + var38 * 2.5F, var34, var34, 0.05F * var4, 0.0F
               );
            }

            this.round(61.2F, -0.8F, 319.6F, 223.6F, 19.8F, var34, var35, 0.35F * var4, 0.0F);
            this.round(62.0F, 0.0F, 318.0F, 222.0F, 19.0F, var36, var37, 0.96F * var4, 0.0F);
            this.round(150.0F, 0.6F, 144.0F, 1.6F, 0.8F, var34, var35, 0.7F * var4, 0.0F);
         }

         if (var7 > 0.01F) {
            this.body(var1, var20, var21, var7);
         }
      }

      float var45 = -0.96599996F;
      float var44 = 0.0735F;
      Vector3f var46 = new Vector3f(this.rx * var45, var44 + var17, this.rz * var45)
         .add((float)(this.pos.field_1352 - var16.field_1352), (float)(this.pos.field_1351 - var16.field_1351), (float)(this.pos.field_1350 - var16.field_1350));
      Vector3fc var47 = var10.method_19335();
      Vector3fc var48 = var10.method_19336();
      Vector3f var49 = new Vector3f(var47).mul(0.9F).add(new Vector3f(var48).mul(-0.3F));
      Vector3f var50 = new Vector3f(var49).lerp(var46, var9).add(0.0F, (float)Math.sin(Math.PI * var9) * 0.45F, 0.0F);
      float var39 = 0.12F + 0.88F * outCubic(var9);
      float var40 = (1.0F - var9) * 70.0F;
      float var41 = Math.min(1.0F, (var14 < 0.0F ? var13 : 900.0F - var14) / 150.0F);
      if (var41 > 0.01F) {
         this.m = new Matrix4f(var3).translate(var50).mul(var18).rotateX((float)Math.toRadians(-var40)).scale(var39).translate(0.0F, 0.0F, 0.006F);
         this.ox = 0.0F;
         this.oy = 0.0F;
         this.record(var21, var41, var6);
      }

      if (this.hovered) {
         this.m = new Matrix4f(var19);
         this.ox = 190.0F;
         this.oy = 111.0F;
         int var42 = var22 ? ThemeRenderer.getAccentSecondary() & 16777215 : var23.accentPrimary & 16777215;
         this.ring(this.hx, this.hy, 0.0F, 2.2F, 0.0F, 360.0F, 16777215, 0.95F, 16777215, 0.95F, 0.02F, 12);
         this.ring(this.hx, this.hy, 2.2F, 5.5F, 0.0F, 360.0F, var42, 0.35F, var42, 0.0F, 0.02F, 12);
      }

      if (var2 instanceof class_4598 var51) {
         var51.method_22994(flat());
      }

      for (Runnable var43 : this.late) {
         var43.run();
      }
   }

   private void record(NowPlaying var1, float var2, float var3) {
      boolean var6 = ThemeRenderer.isReGlass();
      UiTheme var7 = ThemeRenderer.getTheme();
      int var8 = ThemeRenderer.getReGlassPanelTop();
      int var9 = ThemeRenderer.getReGlassPanelBot();
      float var10 = Math.max(0.24F, Math.min(0.92F, (var8 >>> 24 & 0xFF) / 255.0F));
      float var11 = Math.max(0.2F, Math.min(0.92F, (var9 >>> 24 & 0xFF) / 255.0F));
      int var12 = ThemeRenderer.getAccent() & 16777215;
      int var13 = ThemeRenderer.getAccentSecondary() & 16777215;
      int var14 = ThemeRenderer.getReGlassRimTL() & 16777215;
      int var15 = ThemeRenderer.getReGlassRimTR() & 16777215;
      int var16 = ThemeRenderer.getReGlassRimBL() & 16777215;
      int var17 = ThemeRenderer.getReGlassRimBR() & 16777215;
      int var18 = var6 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      int var19 = var6 ? ThemeRenderer.getTextMuted() & 16777215 : 12961221;
      if (var6) {
         this.roundV(-84.0F, -104.0F, 168.0F, 222.0F, 19.0F, var8 & 16777215, var10 * var2, var9 & 16777215, var11 * var2, 5.0E-4F);
         if (!Gfx.isUltraPerf()) {
            this.roundV(-82.8F, -102.8F, 165.6F, 48.0F, 17.8F, 16777215, (ThemeRenderer.isReGlassLight() ? 0.24F : 0.16F) * var2, 16777215, 0.0F, 0.001F);
         }

         this.roundSpecularRim(
            -84.0F, -104.0F, 168.0F, 222.0F, 19.0F, 0.9F, var14, 0.78F * var2, var15, 0.48F * var2, var16, 0.24F * var2, var17, 0.12F * var2, 0.0015F
         );
      } else {
         int var20 = var7.accentPrimary & 16777215;
         int var21 = var7.accentSecondary & 16777215;
         int var22 = var7.panelBg & 16777215;
         int var23 = var7.panelBgBottom & 16777215;
         this.round(-84.8F, -104.8F, 169.6F, 223.6F, 19.8F, var20, var21, 0.35F * var2, 5.0E-4F);
         this.round(-84.0F, -104.0F, 168.0F, 222.0F, 19.0F, var22, var23, 0.97F * var2, 0.001F);
      }

      float var37 = 124.0F;
      float var38 = -var37 / 2.0F;
      float var39 = -86.0F;
      if (var1.hasTrack() && CoverArt.ready()) {
         if (var6) {
            this.roundSpecularRim(
               var38 - 1.2F,
               var39 - 1.2F,
               var37 + 2.4F,
               var37 + 2.4F,
               8.5F,
               1.0F,
               var14,
               0.65F * var2,
               var13,
               0.4F * var2,
               var16,
               0.22F * var2,
               var12,
               0.14F * var2,
               0.002F
            );
         } else {
            this.round(
               var38 - 1.5F,
               var39 - 1.5F,
               var37 + 3.0F,
               var37 + 3.0F,
               9.0F,
               var7.accentPrimary & 16777215,
               var7.accentSecondary & 16777215,
               0.35F * var2,
               0.002F
            );
         }

         this.image(CoverArt.id(), var38, var39, var37, var37, var2);
      } else {
         if (var6) {
            this.roundV(
               var38,
               var39,
               var37,
               var37,
               10.0F,
               ThemeRenderer.getCardBg() & 16777215,
               0.44F * var2,
               ThemeRenderer.getPanelBgBottom() & 16777215,
               0.32F * var2,
               0.002F
            );
            this.roundSpecularRim(
               var38, var39, var37, var37, 10.0F, 0.85F, var14, 0.58F * var2, var13, 0.34F * var2, var16, 0.16F * var2, var12, 0.08F * var2, 0.0024F
            );
         } else {
            this.round(var38, var39, var37, var37, 10.0F, var7.accentSecondary & 16777215, var7.cardBg & 16777215, var2, 0.002F);
         }

         this.textAt(this.m, "\u266a", 0.0F, var39 + var37 / 2.0F - 14.0F, 3.0F, var18, 0.8F * var2, true);
      }

      String var40 = var1.hasTrack() ? var1.title : tr("nomusic");
      String var24 = var1.hasTrack() ? var1.artist : "";
      this.textAt(this.m, ellip(var40, 150.0F, 0.85F), 0.0F, 46.0F, 0.85F, var18, var2, true);
      if (!var24.isEmpty()) {
         this.textAt(this.m, ellip(var24, 150.0F, 0.62F), 0.0F, 59.0F, 0.62F, var19, 0.85F * var2, true);
      }

      float var25 = 136.0F;
      float var26 = -var25 / 2.0F;
      float var27 = 70.0F;
      float var28 = 0.0F;
      long var29 = 0L;
      if (var1.hasTrack() && var1.durationMs > 0L) {
         var29 = var1.progressNow(0);
         var28 = clamp((float)var29 / (float)var1.durationMs);
      }

      this.round(
         var26,
         var27,
         var25,
         3.0F,
         1.5F,
         ThemeRenderer.isReGlassLight() ? 988970 : 16777215,
         ThemeRenderer.isReGlassLight() ? 988970 : 16777215,
         0.18F * var2,
         0.003F
      );
      if (var28 > 0.0F) {
         int var5 = var6 ? var13 : var7.accentPrimary & 16777215;
         int var31 = var6 ? var12 : var7.accentSecondary & 16777215;
         this.round(var26, var27, Math.max(3.0F, var25 * var28), 3.0F, 1.5F, var5, var31, 0.92F * var2, 0.004F);
      }

      if (var1.hasTrack()) {
         this.textAt(this.m, fmt(var29), var26, 75.5F, 0.5F, var19, 0.8F * var2, false);
         String var41 = fmt(var1.durationMs);
         this.textAt(this.m, var41, var26 + var25 - class_310.method_1551().field_1772.method_1727(var41) * 0.5F, 75.5F, 0.5F, var19, 0.8F * var2, false);
      }

      Track var4;
      if ((var4 = MediaManager.get().track()) != null && !var4.isEmpty()) {
         boolean var36 = "Spotify".equals(var4.sourceApp);
         String var42 = var36 ? "Spotify" : ("Browser".equals(var4.sourceApp) ? "YouTube" : var4.sourceApp);
         boolean var32 = "YT Music".equals(var4.sourceApp);
         boolean var33 = var36 || var32 || "Browser".equals(var4.sourceApp);
         float var34 = class_310.method_1551().field_1772.method_1727(var42) * 0.6F;
         float var35 = -(var34 + (var33 ? 15.0F : 0.0F)) / 2.0F;
         if (var33) {
            this.image(
               LyricsZymu.id(var36 ? "textures/gui/logos/spotify.png" : (var32 ? "textures/gui/logos/ytmusic.png" : "textures/gui/logos/youtube.png")),
               var35 - 2.0F,
               82.0F,
               10.0F,
               10.0F,
               var2
            );
         }

         this.textAt(this.m, var42, var35 + (var33 ? 13.0F : 0.0F), 84.0F, 0.6F, var18, var2, false);
      }
   }

   private static String fmt(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      return var2 / 60L + ":" + String.format("%02d", var2 % 60L);
   }

   private void body(class_310 var1, Config var2, NowPlaying var3, float var4) {
      boolean var8 = ThemeRenderer.isReGlass();
      UiTheme var9 = ThemeRenderer.getTheme();
      int var10 = ThemeRenderer.getAccent() & 16777215;
      int var11 = ThemeRenderer.getAccentSecondary() & 16777215;
      int var12 = ThemeRenderer.getReGlassRimTL() & 16777215;
      int var13 = ThemeRenderer.getReGlassRimTR() & 16777215;
      int var14 = ThemeRenderer.getReGlassRimBL() & 16777215;
      int var15 = ThemeRenderer.getReGlassRimBR() & 16777215;
      int var16 = var8 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      int var17 = var8 ? ThemeRenderer.getOnAccentText() & 16777215 : 16777215;
      if (var8) {
         int var10000 = ThemeRenderer.getTextMuted() & 16777215;
      } else {
         int var34 = 16777215;
      }

      float var19 = 207.0F;
      this.roundBtn("prev", 70.0F, var19, 8.0F, "\u23ee", var4, () -> SpotifyClient.control(SpotifyClient.Cmd.PREVIOUS));
      this.roundBtn("play", 98.0F, var19, 10.0F, var3.playing ? "\u23f8" : "\u25b6", var4, () -> SpotifyClient.control(SpotifyClient.Cmd.PLAYPAUSE));
      this.roundBtn("next", 126.0F, var19, 8.0F, "\u23ed", var4, () -> SpotifyClient.control(SpotifyClient.Cmd.NEXT));
      int var20 = MediaManager.get().repeat();
      int var7 = var20 > 0 ? (var8 ? var10 : 2021216) : var16;
      this.roundBtn(
         "repeat", 150.0F, var19, 6.5F, var20 == 1 ? "\u21bb1" : (var20 == 2 ? "\u21bb\u2022" : "\u21bb"), var4, () -> MediaManager.get().cycleRepeat(), var7
      );
      this.hits.add(new WorldPanel.Hit(36.0F, 18.0F, 124.0F, 124.0F, () -> SpotifyClient.control(SpotifyClient.Cmd.PLAYPAUSE)));
      this.hits.add(new WorldPanel.Hit(30.0F, 169.0F, 136.0F, 10.0F, () -> {
         Track var1x = MediaManager.get().track();
         if (var1x != null && var1x.durationMs > 0L) {
            float var2x = clamp((this.hx - 30.0F) / 136.0F);
            MediaManager.get().seek((long)(var2x * (float)var1x.durationMs));
         }
      }));
      class_327 var21 = class_310.method_1551().field_1772;
      this.text("Lyrics Zymu", 206.0F, 10.0F, 0.85F, var16, var4);
      float var22 = this.hv("x", this.over(351.0F, 6.0F, 15.0F, 15.0F));
      if (var8) {
         this.ring(
            358.5F,
            13.5F,
            0.0F,
            7.5F,
            0.0F,
            360.0F,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(ThemeRenderer.getCardBg() & 16777215, 15680580, var22),
            (0.14F + 0.45F * var22) * var4,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(var11, 15680580, var22),
            (0.1F + 0.4F * var22) * var4,
            0.002F,
            16
         );
         this.ring(358.5F, 13.5F, 6.8F, 7.5F, 0.0F, 360.0F, var12, (0.38F + 0.42F * var22) * var4, var13, (0.38F + 0.42F * var22) * var4, 0.0024F, 16);
      } else {
         this.ring(
            358.5F,
            13.5F,
            0.0F,
            7.5F,
            0.0F,
            360.0F,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(16777215, 16734842, var22),
            (0.08F + 0.55F * var22) * var4,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(16777215, 16734842, var22),
            (0.08F + 0.55F * var22) * var4,
            0.002F,
            16
         );
      }

      this.text("\u2715", 355.5F, 10.5F, 0.7F, var16, var4);
      this.hits.add(new WorldPanel.Hit(351.0F, 6.0F, 15.0F, 15.0F, this::close));
      String var23 = tr("normal");
      float var24 = var21.method_1727(var23) * 0.62F + 12.0F;
      float var25 = this.hv("nrm", this.over(346.0F - var24, 6.0F, var24, 15.0F));
      if (var8) {
         this.roundV(
            346.0F - var24,
            6.0F,
            var24,
            15.0F,
            7.5F,
            ThemeRenderer.getCardBg() & 16777215,
            (0.28F + 0.18F * var25) * var4,
            var11,
            (0.12F + 0.14F * var25) * var4,
            0.002F
         );
         this.roundSpecularRim(
            346.0F - var24,
            6.0F,
            var24,
            15.0F,
            7.5F,
            0.65F,
            var12,
            (0.42F + 0.35F * var25) * var4,
            var11,
            0.24F * var4,
            var14,
            0.12F * var4,
            var10,
            0.06F * var4,
            0.0024F
         );
      } else {
         this.round(346.0F - var24, 6.0F, var24, 15.0F, 7.5F, 16777215, 16777215, (0.07F + 0.12F * var25) * var4, 0.002F);
      }

      this.text(var23, 352.0F - var24, 10.5F, 0.62F, var16, (0.85F + 0.15F * var25) * var4);
      this.hits.add(new WorldPanel.Hit(346.0F - var24, 6.0F, var24, 15.0F, () -> {
         var2.menuMode = 0;
         PhoneMenu.closeNow();
         var1.method_1507(new LyricsZymuScreen());
      }));
      float var26 = (160.0F - 3.0F * (TABS.length - 1)) / TABS.length;

      for (int var27 = 0; var27 < TABS.length; var27++) {
         float var6 = 206.0F + var27 * (var26 + 3.0F);
         boolean var5 = this.page == var27;
         float var28 = this.hv("tab" + var27, this.over(var6, 203.0F, var26, 14.0F));
         int var29 = var27;
         if (var8) {
            if (var5) {
               this.roundV(var6, 203.0F, var26, 14.0F, 7.0F, var10, 0.72F * var4, ThemeRenderer.getReGlassRowActBot() & 16777215, 0.52F * var4, 0.002F);
               this.roundSpecularRim(
                  var6, 203.0F, var26, 14.0F, 7.0F, 0.7F, var12, 0.88F * var4, var11, 0.6F * var4, var14, 0.28F * var4, var10, 0.16F * var4, 0.0024F
               );
            } else {
               this.roundV(
                  var6,
                  203.0F,
                  var26,
                  14.0F,
                  7.0F,
                  ThemeRenderer.getCardBg() & 16777215,
                  (0.24F + 0.16F * var28) * var4,
                  ThemeRenderer.getPanelBgBottom() & 16777215,
                  (0.16F + 0.12F * var28) * var4,
                  0.002F
               );
               this.roundSpecularRim(
                  var6,
                  203.0F,
                  var26,
                  14.0F,
                  7.0F,
                  0.55F,
                  var12,
                  (0.32F + 0.28F * var28) * var4,
                  var11,
                  0.18F * var4,
                  var14,
                  0.08F * var4,
                  var10,
                  0.04F * var4,
                  0.0024F
               );
            }
         } else if (var5) {
            this.round(var6, 203.0F, var26, 14.0F, 7.0F, var9.accentPrimary & 16777215, var9.accentSecondary & 16777215, 0.9F * var4, 0.002F);
         } else {
            this.round(var6, 203.0F, var26, 14.0F, 7.0F, 16777215, 16777215, (0.05F + 0.08F * var28) * var4, 0.002F);
         }

         String var30 = ellip(tr(TABS[var27]), var26 - 6.0F, 0.62F);
         this.text(
            var30, var6 + (var26 - var21.method_1727(var30) * 0.62F) / 2.0F, 207.0F, 0.62F, var5 ? var17 : var16, (var5 ? 1.0F : 0.75F + 0.25F * var28) * var4
         );
         this.hits.add(new WorldPanel.Hit(var6, 203.0F, var26, 14.0F, () -> this.go(var29)));
      }

      String var33 = var3.hasTrack() ? "\u266a  " + var3.title + "  \u00b7  " + var3.artist : "\u266a  " + tr("nomusic");
      int var31 = var8 ? var11 : var9.accentSecondary & 16777215;
      this.text(ellip(var33, 160.0F, 0.62F), 206.0F, 28.0F, 0.62F, var31, (var8 ? 0.92F : 0.75F) * var4);
      float var32 = var4 * outCubic(clamp((float)(System.currentTimeMillis() - this.pageTime) / 220.0F));
      switch (this.page) {
         case 0:
            this.skies(var2, var32);
            break;
         case 1:
            this.lyrics(var2, var32);
            break;
         case 2:
            this.look(var32);
            break;
         case 3:
            this.style(var2, var32);
            break;
         default:
            this.more(var1, var2, var32);
      }
   }

   private void skies(Config var1, float var2) {
      boolean var4 = ThemeRenderer.isReGlass();
      UiTheme var5 = ThemeRenderer.getTheme();
      SkyPreset[] var6 = SkyPreset.order();
      this.toggle2("skon", 206.0F, 45.0F, 78.0F, tr("skyon"), var1.sky >= 0, () -> var1.sky = var1.sky >= 0 ? -1 : Math.max(0, var1.lastSky), var2);
      this.toggle2("skpic", 288.0F, 45.0F, 78.0F, tr("picture"), var1.skyImage, () -> {
         var1.skyImage = !var1.skyImage;
         SkyImage.reload();
      }, var2);
      byte var7 = 6;
      int var8 = (var6.length + var7 - 1) / var7;
      this.skyPage = Math.floorMod(this.skyPage, var8);
      float var9 = 48.0F;
      float var10 = 27.0F;

      int var3;
      for (int var11 = 0; var11 < var7 && (var3 = this.skyPage * var7 + var11) < var6.length; var11++) {
         SkyPreset var12 = var6[var3];
         float var13 = 206.0F + var11 % 3 * (var9 + 8.0F);
         float var14 = 66.0F + var11 / 3 * (var10 + 13.0F);
         boolean var15 = var1.sky == var12.ordinal();
         float var16 = this.hv("sky" + var3, this.over(var13 - 1.0F, var14 - 1.0F, var9 + 2.0F, var10 + 12.0F));
         float var17 = var16 * 1.2F;
         if (var15) {
            if (var4) {
               this.roundV(
                  var13 - 2.0F,
                  var14 - 2.0F - var17,
                  var9 + 4.0F,
                  var10 + 4.0F,
                  6.0F,
                  ThemeRenderer.getReGlassRimTL() & 16777215,
                  0.85F * var2,
                  ThemeRenderer.getAccent() & 16777215,
                  0.72F * var2,
                  0.002F
               );
            } else {
               this.round(
                  var13 - 2.0F,
                  var14 - 2.0F - var17,
                  var9 + 4.0F,
                  var10 + 4.0F,
                  6.0F,
                  var5.accentPrimary & 16777215,
                  var5.accentSecondary & 16777215,
                  var2,
                  0.002F
               );
            }
         } else if (var16 > 0.01F) {
            this.round(var13 - 1.5F, var14 - 1.5F - var17, var9 + 3.0F, var10 + 3.0F, 5.5F, 16777215, 16777215, 0.5F * var16 * var2, 0.002F);
         }

         class_2960 var18 = SkyThumbs.texture(var12);
         if (var18 != null) {
            this.image(var18, var13, var14 - var17, var9, var10, var2);
         } else {
            this.round(var13, var14 - var17, var9, var10, 4.0F, var12.top, var12.horizon, var2, 0.003F);
         }

         this.text(
            ellip(class_2561.method_43471(var12.key()).getString(), var9, 0.56F),
            var13 + 1.0F,
            var14 + var10 + 3.0F,
            0.56F,
            var4 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215,
            var2 * (var15 ? 1.0F : 0.75F + 0.25F * var16)
         );
         this.hits.add(new WorldPanel.Hit(var13 - 1.0F, var14 - 1.0F, var9 + 2.0F, var10 + 12.0F, () -> var1.lastSky = var1.sky = var12.ordinal()));
      }

      this.pager("sk", 146.0F, this.skyPage, var8, var1x -> this.skyPage += var1x, var2);
      this.slider("str", tr("strength"), 162.0F, (var1.skyStrength - 0.1F) / 0.9F, var1x -> var1.skyStrength = 0.1F + 0.9F * var1x, var2);
      this.slider("spd", tr("speed"), 178.0F, (var1.skySpeed - 0.25F) / 1.75F, var1x -> var1.skySpeed = 0.25F + 1.75F * var1x, var2);
      this.slider("pat", tr("pattern"), 194.0F, (var1.skyPattern - 0.2F) / 1.3F, var1x -> var1.skyPattern = 0.2F + 1.3F * var1x, var2);
   }

   private static LZConfig lf() {
      return ConfigManager.get();
   }

   private void lyrics(Config var1, float var2) {
      LZConfig var3 = lf();
      this.toggle(0, tr("lyricsmode"), var3.lyricsOn, () -> {
         var3.lyricsOn = !var3.lyricsOn;
         WorldLyrics.clear();
      }, var2);
      this.toggle(1, tr("floating"), var3.lyricsStyle == LZConfig.LyricsStyle.FLOATING, () -> {
         var3.lyricsStyle = var3.lyricsStyle == LZConfig.LyricsStyle.FLOATING ? LZConfig.LyricsStyle.SKY : LZConfig.LyricsStyle.FLOATING;
         WorldLyrics.clear();
      }, var2);
      this.toggle2("beat", 206.0F, 87.0F, 78.0F, tr("beat"), var3.beatGlow, () -> var3.beatGlow = !var3.beatGlow, var2);
      this.toggle2("notes", 288.0F, 87.0F, 78.0F, tr("notes"), var3.musicNotes, () -> var3.musicNotes = !var3.musicNotes, var2);
      this.toggle2("smus", 206.0F, 107.0F, 78.0F, tr("skymusic"), var1.fxSkyMusic, () -> var1.fxSkyMusic = !var1.fxSkyMusic, var2);
      this.toggle2("ugr", 288.0F, 107.0F, 78.0F, tr("underground"), var3.showUnderground, () -> var3.showUnderground = !var3.showUnderground, var2);
      this.slider("lop", tr("opacity"), 142.0F, (var3.textOpacity - 0.2F) / 0.8F, var1x -> var3.textOpacity = 0.2F + 0.8F * var1x, var2);
      this.slider("lsz", tr("size"), 160.0F, (var3.lyricsScale - 0.4F) / 2.1F, var1x -> var3.lyricsScale = 0.4F + 2.1F * var1x, var2);
      this.offset(178.0F, var2);
   }

   private void offset(float var1, float var2) {
      LZConfig var3 = lf();
      class_327 var4 = class_310.method_1551().field_1772;
      boolean var5 = ThemeRenderer.isReGlass();
      int var6 = var5 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      this.text(tr("offset"), 206.0F, var1, 0.66F, var6, 0.85F * var2);
      String var7 = (var3.syncOffsetMs > 0 ? "+" : "") + var3.syncOffsetMs + " ms";
      float var8 = var4.method_1727(var7) * 0.66F;
      this.text(var7, 330.0F - var8 / 2.0F, var1, 0.66F, var6, var2);
      float var9 = this.hv("offl", this.over(294.0F, var1 - 4.0F, 14.0F, 14.0F));
      float var10 = this.hv("offr", this.over(352.0F, var1 - 4.0F, 14.0F, 14.0F));
      if (var5) {
         int var11 = ThemeRenderer.getCardBg() & 16777215;
         int var12 = ThemeRenderer.getAccent() & 16777215;
         int var13 = ThemeRenderer.getAccentSecondary() & 16777215;
         int var14 = ThemeRenderer.getReGlassRimTL() & 16777215;
         int var15 = ThemeRenderer.getReGlassRimBL() & 16777215;
         this.roundV(294.0F, var1 - 4.0F, 14.0F, 14.0F, 7.0F, var11, (0.28F + 0.18F * var9) * var2, var13, (0.12F + 0.14F * var9) * var2, 0.002F);
         this.roundSpecularRim(
            294.0F,
            var1 - 4.0F,
            14.0F,
            14.0F,
            7.0F,
            0.55F,
            var14,
            (0.38F + 0.35F * var9) * var2,
            var13,
            0.2F * var2,
            var15,
            0.1F * var2,
            var12,
            0.05F * var2,
            0.0024F
         );
         this.roundV(352.0F, var1 - 4.0F, 14.0F, 14.0F, 7.0F, var11, (0.28F + 0.18F * var10) * var2, var13, (0.12F + 0.14F * var10) * var2, 0.002F);
         this.roundSpecularRim(
            352.0F,
            var1 - 4.0F,
            14.0F,
            14.0F,
            7.0F,
            0.55F,
            var14,
            (0.38F + 0.35F * var10) * var2,
            var13,
            0.2F * var2,
            var15,
            0.1F * var2,
            var12,
            0.05F * var2,
            0.0024F
         );
      } else {
         this.round(294.0F, var1 - 4.0F, 14.0F, 14.0F, 7.0F, 16777215, 16777215, (0.06F + 0.12F * var9) * var2, 0.002F);
         this.round(352.0F, var1 - 4.0F, 14.0F, 14.0F, 7.0F, 16777215, 16777215, (0.06F + 0.12F * var10) * var2, 0.002F);
      }

      this.text("\u2039", 299.0F, var1, 0.66F, var6, var2);
      this.text("\u203a", 357.0F, var1, 0.66F, var6, var2);
      this.hits.add(new WorldPanel.Hit(294.0F, var1 - 4.0F, 14.0F, 14.0F, () -> var3.syncOffsetMs = Math.max(-2000, var3.syncOffsetMs - 100)));
      this.hits.add(new WorldPanel.Hit(352.0F, var1 - 4.0F, 14.0F, 14.0F, () -> var3.syncOffsetMs = Math.min(2000, var3.syncOffsetMs + 100)));
   }

   private void look(float var1) {
      LZConfig var3 = lf();
      List var4 = Themes.ALL;
      int var5 = ThemeRenderer.isReGlass() ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      this.text(tr("color"), 206.0F, 45.0F, 0.62F, var5, 0.65F * var1);
      int var6 = Math.min(var4.size(), 20);

      for (int var7 = 0; var7 < var6; var7++) {
         Themes.Theme var8 = (Themes.Theme)var4.get(var7);
         float var9 = 212.0F + var7 % 10 * 16.0F;
         float var10 = 60.0F + var7 / 10 * 15.0F;
         boolean var11 = !var3.customTheme && var3.singleColor == 0 && var3.theme.equals(var8.id());
         float var12 = this.hv("col" + var7, this.over(var9 - 6.0F, var10 - 6.0F, 12.0F, 12.0F));
         if (var11) {
            this.ring(var9, var10, 5.2F, 6.6F, 0.0F, 360.0F, 16777215, var1, 16777215, var1, 0.003F, 20);
         }

         this.ring(var9, var10, 0.0F, 4.6F + var12 * 0.6F, 0.0F, 360.0F, var8.main() & 16777215, var1, var8.a() & 16777215, var1, 0.004F, 18);
         this.hits.add(new WorldPanel.Hit(var9 - 6.0F, var10 - 6.0F, 12.0F, 12.0F, () -> {
            var3.theme = var8.id();
            var3.customTheme = false;
            var3.singleColor = 0;
         }));
      }

      List var14 = Fonts.lyricsAll();
      byte var15 = 6;
      int var16 = (var14.size() + var15 - 1) / var15;
      this.fontPage = Math.floorMod(this.fontPage, var16);
      this.text(tr("font"), 206.0F, 86.0F, 0.62F, var5, 0.65F * var1);

      int var2;
      for (int var17 = 0; var17 < var15 && (var2 = this.fontPage * var15 + var17) < var14.size(); var17++) {
         Fonts.LyricFont var19 = (Fonts.LyricFont)var14.get(var2);
         this.option("fnt" + var2, 206.0F + var17 % 2 * 82, 95 + var17 / 2 * 17, 78.0F, 14.0F, var19.name(), var19.id().equals(var3.font), () -> {
            var3.font = var19.id();
            WorldLyrics.clear();
         }, var1);
      }

      this.pager("fp", 84.0F, this.fontPage, var16, var1x -> this.fontPage += var1x, var1);
      this.toggle2("caps", 206.0F, 148.0F, 78.0F, tr("caps"), var3.allCaps, () -> {
         var3.allCaps = !var3.allCaps;
         WorldLyrics.clear();
      }, var1);
      this.toggle2("glow", 288.0F, 148.0F, 78.0F, tr("glow"), var3.glow, () -> var3.glow = !var3.glow, var1);
      boolean var18 = var3.enterAnim == LZConfig.EnterAnim.NEON;
      this.toggle2("typed", 206.0F, 167.0F, 160.0F, tr("typed"), var18, () -> var3.enterAnim = var18 ? LZConfig.EnterAnim.WORD : LZConfig.EnterAnim.NEON, var1);
      String[] var20 = new String[]{tr("shadow0"), tr("shadow1"), tr("shadow2")};

      for (int var21 = 0; var21 < 3; var21++) {
         int var13 = var21;
         this.option("sh" + var21, 206.0F + var21 * 54, 186.0F, 50.0F, 13.0F, var20[var21], var3.textShadow == var21, () -> var3.textShadow = var13, var1);
      }
   }

   private void style(Config var1, float var2) {
      String[] var6 = Cosmetics.IDS;
      byte var7 = 6;
      int var8 = (var6.length + var7 - 1) / var7;
      this.hatPage = Math.floorMod(this.hatPage, var8);
      int var9 = ThemeRenderer.isReGlass() ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      this.text(tr("hat"), 206.0F, 45.0F, 0.62F, var9, 0.65F * var2);

      int var4;
      for (int var5 = 0; var5 < var7 && (var4 = this.hatPage * var7 + var5) < var6.length; var5++) {
         String var10 = var6[var4];
         this.option(
            "hat" + var4,
            206.0F + var5 % 2 * 82,
            54 + var5 / 2 * 18,
            78.0F,
            15.0F,
            class_2561.method_43471("lyricszymu.cosmetic." + var10).getString(),
            lf().worn().contains(var10) || "none".equals(var10) && lf().worn().isEmpty(),
            () -> wear(var10),
            var2
         );
      }

      this.pager("ht", 108.0F, this.hatPage, var8, var1x -> this.hatPage += var1x, var2);
      this.text(tr("death"), 206.0F, 125.0F, 0.62F, var9, 0.65F * var2);
      byte var13 = 4;
      int var14 = (7 + var13 - 1) / var13;
      this.deathPage = Math.floorMod(this.deathPage, var14);
      this.pager("dp", 123.0F, this.deathPage, var14, var1x -> this.deathPage += var1x, var2);

      int var3;
      for (int var11 = 0; var11 < var13 && (var3 = this.deathPage * var13 + var11) < 7; var11++) {
         int var12 = var3;
         this.option(
            "de" + var3,
            206.0F + var11 % 2 * 82,
            134 + var11 / 2 * 18,
            78.0F,
            15.0F,
            class_2561.method_43471("lyricszymu.ui.death." + var3).getString(),
            var1.deathFx == var3,
            () -> var1.deathFx = var12,
            var2
         );
      }

      this.toggle2(
         "dot",
         206.0F,
         174.0F,
         160.0F,
         class_2561.method_43471("lyricszymu.ui.style.deathothers").getString(),
         var1.deathOthers,
         () -> var1.deathOthers = !var1.deathOthers,
         var2
      );
   }

   private void more(class_310 var1, Config var2, float var3) {
      LZConfig var4 = lf();
      this.toggle(0, tr("island"), var4.showTopBar || var4.showTopbarIsland, () -> {
         boolean var1x = !var4.showTopBar && !var4.showTopbarIsland;
         var4.showTopBar = var1x;
         var4.showTopbarIsland = var1x;
      }, var3);
      this.toggle(1, tr("clock"), var4.clock, () -> var4.clock = !var4.clock, var3);
      this.toggle2("fps", 206.0F, 87.0F, 78.0F, "FPS", var4.fps, () -> var4.fps = !var4.fps, var3);
      this.toggle2("png", 288.0F, 87.0F, 78.0F, "Ping", var4.ping, () -> var4.ping = !var4.ping, var3);
      this.toggle2("hb", 206.0F, 107.0F, 78.0F, tr("hotbar"), var4.customHotbar, () -> var4.customHotbar = !var4.customHotbar, var3);
      this.toggle2("snd", 288.0F, 107.0F, 78.0F, tr("sounds"), var4.uiSounds, () -> var4.uiSounds = !var4.uiSounds, var3);
      this.option("m0", 206.0F, 128.0F, 160.0F, 15.0F, "\u2197  " + tr("bigmenu"), false, () -> {
         PhoneMenu.closeNow();
         var1.method_1507(new LyricsZymuScreen());
      }, var3);
      this.toggle2("m1", 206.0F, 145.0F, 160.0F, tr("random"), var2.skyShuffle, () -> {
         boolean var1x = var2.skyShuffle = !var2.skyShuffle;
         if (var2.skyShuffle) {
            SkyPreset.shuffle();
         }
      }, var3);
      this.option("m2", 206.0F, 162.0F, 160.0F, 15.0F, "\u21ba  " + tr("backnormal"), false, () -> {
         var2.menuMode = 0;
         this.close();
      }, var3);
      this.option("m3", 206.0F, 179.0F, 160.0F, 15.0F, "\u2715  " + tr("close"), false, this::close, var3);
   }

   private void toggle(int var1, String var2, boolean var3, Runnable var4, float var5) {
      this.toggle2("tg" + var1, 206.0F, 47 + var1 * 20, 160.0F, var2, var3, var4, var5);
   }

   private void toggle2(String var1, float var2, float var3, float var4, String var5, boolean var6, Runnable var7, float var8) {
      float var9 = 16.0F;
      float var10 = this.hv(var1, this.over(var2, var3, var4, var9));
      boolean var11 = ThemeRenderer.isReGlass();
      UiTheme var12 = ThemeRenderer.getTheme();
      int var13 = ThemeRenderer.getAccent() & 16777215;
      int var14 = ThemeRenderer.getAccentSecondary() & 16777215;
      int var15 = ThemeRenderer.getReGlassRimTL() & 16777215;
      int var16 = ThemeRenderer.getReGlassRimBL() & 16777215;
      int var17 = var11 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      if (var11) {
         int var10000 = ThemeRenderer.getOnAccentText() & 16777215;
      } else {
         int var25 = 16777215;
      }

      if (var11) {
         this.roundV(
            var2,
            var3,
            var4,
            var9,
            6.0F,
            ThemeRenderer.getCardBg() & 16777215,
            (0.24F + 0.16F * var10) * var8,
            ThemeRenderer.getPanelBgBottom() & 16777215,
            (0.16F + 0.12F * var10) * var8,
            0.002F
         );
         this.roundSpecularRim(
            var2, var3, var4, var9, 6.0F, 0.5F, var15, (0.3F + 0.25F * var10) * var8, var14, 0.16F * var8, var16, 0.08F * var8, var13, 0.04F * var8, 0.0024F
         );
      } else {
         this.round(var2, var3, var4, var9, 6.0F, 16777215, 16777215, (0.035F + 0.05F * var10) * var8, 0.002F);
      }

      this.text(ellip(var5, var4 - 34.0F, 0.68F), var2 + 7.0F, var3 + 5.0F, 0.68F, var17, 0.92F * var8);
      float var19 = var2 + var4 - 25.0F;
      float var20 = var3 + 4.0F;
      if (var11) {
         int var21 = var6 ? var13 : (ThemeRenderer.isReGlassLight() ? 13358561 : 16777215);
         int var22 = var6 ? ThemeRenderer.getReGlassRowActBot() & 16777215 : var14;
         this.roundV(var19, var20, 19.0F, 8.0F, 4.0F, var21, (var6 ? 0.78F : 0.24F) * var8, var22, (var6 ? 0.62F : 0.16F) * var8, 0.003F);
         this.roundSpecularRim(
            var19, var20, 19.0F, 8.0F, 4.0F, 0.45F, var15, (var6 ? 0.85F : 0.4F) * var8, var14, 0.35F * var8, var16, 0.18F * var8, var13, 0.1F * var8, 0.0034F
         );
         this.ring(var6 ? var19 + 15.0F : var19 + 4.0F, var20 + 4.0F, 0.0F, 3.2F, 0.0F, 360.0F, 16777215, var8, var15, var8, 0.004F, 12);
      } else {
         int var23 = var6 ? var12.accentPrimary & 16777215 : 16777215;
         int var24 = var6 ? var12.accentSecondary & 16777215 : 16777215;
         this.round(var19, var20, 19.0F, 8.0F, 4.0F, var23, var24, (var6 ? 0.95F : 0.16F) * var8, 0.003F);
         this.ring(var6 ? var19 + 15.0F : var19 + 4.0F, var20 + 4.0F, 0.0F, 3.2F, 0.0F, 360.0F, 16777215, var8, 15262966, var8, 0.004F, 12);
      }

      this.hits.add(new WorldPanel.Hit(var2, var3, var4, var9, var7));
   }

   private void option(String var1, float var2, float var3, float var4, float var5, String var6, boolean var7, Runnable var8, float var9) {
      float var10 = this.hv(var1, this.over(var2, var3, var4, var5));
      boolean var11 = ThemeRenderer.isReGlass();
      UiTheme var12 = ThemeRenderer.getTheme();
      int var13 = ThemeRenderer.getAccent() & 16777215;
      int var14 = ThemeRenderer.getAccentSecondary() & 16777215;
      int var15 = ThemeRenderer.getReGlassRimTL() & 16777215;
      int var16 = ThemeRenderer.getReGlassRimBL() & 16777215;
      int var17 = var11 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      int var18 = var11 ? ThemeRenderer.getOnAccentText() & 16777215 : 16777215;
      if (var11) {
         if (var7) {
            this.roundV(var2, var3, var4, var5, 6.0F, var13, 0.72F * var9, ThemeRenderer.getReGlassRowActBot() & 16777215, 0.52F * var9, 0.002F);
            this.roundSpecularRim(
               var2, var3, var4, var5, 6.0F, 0.7F, var15, 0.88F * var9, var14, 0.6F * var9, var16, 0.28F * var9, var13, 0.14F * var9, 0.0024F
            );
         } else {
            this.roundV(
               var2,
               var3,
               var4,
               var5,
               6.0F,
               ThemeRenderer.getCardBg() & 16777215,
               (0.24F + 0.16F * var10) * var9,
               ThemeRenderer.getPanelBgBottom() & 16777215,
               (0.16F + 0.12F * var10) * var9,
               0.002F
            );
            this.roundSpecularRim(
               var2,
               var3,
               var4,
               var5,
               6.0F,
               0.55F,
               var15,
               (0.32F + 0.3F * var10) * var9,
               var14,
               0.18F * var9,
               var16,
               0.08F * var9,
               var13,
               0.04F * var9,
               0.0024F
            );
         }
      } else if (var7) {
         this.round(var2, var3, var4, var5, 6.0F, var12.accentPrimary & 16777215, var12.accentSecondary & 16777215, 0.88F * var9, 0.002F);
      } else {
         this.round(var2, var3, var4, var5, 6.0F, 16777215, 16777215, (0.035F + 0.06F * var10) * var9, 0.002F);
      }

      this.text(
         ellip(var6, var4 - 12.0F, 0.66F), var2 + 7.0F, var3 + (var5 - 6.0F) / 2.0F, 0.66F, var7 ? var18 : var17, (var7 ? 1.0F : 0.82F + 0.18F * var10) * var9
      );
      this.hits.add(new WorldPanel.Hit(var2, var3, var4, var5, var8));
   }

   private void slider(String var1, String var2, float var3, float var4, Consumer<Float> var5, float var6) {
      var4 = clamp(var4);
      float var7 = 258.0F;
      float var8 = 366.0F - var7;
      float var9 = this.hv(var1, this.over(206.0F, var3 - 4.0F, 160.0F, 14.0F));
      boolean var10 = ThemeRenderer.isReGlass();
      UiTheme var11 = ThemeRenderer.getTheme();
      int var12 = var10 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
      this.text(var2, 206.0F, var3, 0.66F, var12, (0.75F + 0.25F * var9) * var6);
      int var13 = var10 && ThemeRenderer.isReGlassLight() ? 988970 : 16777215;
      this.round(var7, var3 + 1.5F, var8, 4.0F, 2.0F, var13, var13, (0.16F + 0.08F * var9) * var6, 0.002F);
      if (var10) {
         this.roundV(
            var7,
            var3 + 1.5F,
            Math.max(4.0F, var8 * var4),
            4.0F,
            2.0F,
            ThemeRenderer.getAccentSecondary() & 16777215,
            0.9F * var6,
            ThemeRenderer.getAccent() & 16777215,
            0.85F * var6,
            0.003F
         );
         this.ring(
            var7 + var8 * var4, var3 + 3.5F, 0.0F, 4.5F + var9, 0.0F, 360.0F, 16777215, var6, ThemeRenderer.getReGlassRimTL() & 16777215, var6, 0.004F, 14
         );
      } else {
         this.round(var7, var3 + 1.5F, Math.max(4.0F, var8 * var4), 4.0F, 2.0F, var11.accentSecondary & 16777215, var11.accentPrimary & 16777215, var6, 0.003F);
         this.ring(var7 + var8 * var4, var3 + 3.5F, 0.0F, 4.5F + var9, 0.0F, 360.0F, 16777215, var6, 15262966, var6, 0.004F, 14);
      }

      this.hits.add(new WorldPanel.Hit(var7 - 4.0F, var3 - 4.0F, var8 + 8.0F, 14.0F, () -> var5.accept(clamp((this.hx - var7) / var8))));
   }

   private void roundBtn(String var1, float var2, float var3, float var4, String var5, float var6, Runnable var7) {
      this.roundBtn(var1, var2, var3, var4, var5, var6, var7, ThemeRenderer.isReGlass() ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215);
   }

   private void roundBtn(String var1, float var2, float var3, float var4, String var5, float var6, Runnable var7, int var8) {
      float var9 = this.hv(var1, this.over(var2 - var4, var3 - var4, 2.0F * var4, 2.0F * var4));
      boolean var10 = ThemeRenderer.isReGlass();
      UiTheme var11 = ThemeRenderer.getTheme();
      if (var10) {
         int var12 = ThemeRenderer.getCardBg() & 16777215;
         int var13 = ThemeRenderer.getAccent() & 16777215;
         int var14 = ThemeRenderer.getAccentSecondary() & 16777215;
         int var15 = ThemeRenderer.getReGlassRimTL() & 16777215;
         this.ring(
            var2,
            var3,
            0.0F,
            var4,
            0.0F,
            360.0F,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(var12, var14, var9),
            (0.28F + 0.24F * var9) * var6,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(ThemeRenderer.getPanelBgBottom() & 16777215, var13, var9),
            (0.22F + 0.24F * var9) * var6,
            0.002F,
            20
         );
         this.ring(
            var2,
            var3,
            Math.max(0.0F, var4 - 0.65F),
            var4,
            0.0F,
            360.0F,
            var15,
            (0.45F + 0.35F * var9) * var6,
            var14,
            (0.28F + 0.32F * var9) * var6,
            0.0024F,
            20
         );
      } else {
         this.ring(
            var2,
            var3,
            0.0F,
            var4,
            0.0F,
            360.0F,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(var11.cardBg & 16777215, var11.accentPrimary & 16777215, var9),
            var6,
            Dev.lyricszymu.app.hud.Gfx.lerpColor(var11.cardBgHover & 16777215, var11.accentSecondary & 16777215, var9),
            var6,
            0.002F,
            20
         );
      }

      float var16 = class_310.method_1551().field_1772.method_1727(var5) * 0.75F;
      this.text(var5, var2 - var16 / 2.0F, var3 - 3.0F, 0.75F, var8, var6);
      this.hits.add(new WorldPanel.Hit(var2 - var4, var3 - var4, 2.0F * var4, 2.0F * var4, var7));
   }

   private void pager(String var1, float var2, int var3, int var4, IntConsumer var5, float var6) {
      if (var4 > 1) {
         float var7 = this.hv(var1 + "l", this.over(320.0F, var2, 14.0F, 12.0F));
         float var8 = this.hv(var1 + "r", this.over(352.0F, var2, 14.0F, 12.0F));
         boolean var9 = ThemeRenderer.isReGlass();
         int var10 = var9 ? ThemeRenderer.getTextPrimary() & 16777215 : 16777215;
         if (var9) {
            int var11 = ThemeRenderer.getCardBg() & 16777215;
            int var12 = ThemeRenderer.getAccent() & 16777215;
            int var13 = ThemeRenderer.getAccentSecondary() & 16777215;
            int var14 = ThemeRenderer.getReGlassRimTL() & 16777215;
            int var15 = ThemeRenderer.getReGlassRimBL() & 16777215;
            this.roundV(320.0F, var2, 14.0F, 12.0F, 6.0F, var11, (0.28F + 0.18F * var7) * var6, var13, (0.12F + 0.14F * var7) * var6, 0.002F);
            this.roundSpecularRim(
               320.0F,
               var2,
               14.0F,
               12.0F,
               6.0F,
               0.5F,
               var14,
               (0.36F + 0.35F * var7) * var6,
               var13,
               0.2F * var6,
               var15,
               0.1F * var6,
               var12,
               0.05F * var6,
               0.0024F
            );
            this.roundV(352.0F, var2, 14.0F, 12.0F, 6.0F, var11, (0.28F + 0.18F * var8) * var6, var13, (0.12F + 0.14F * var8) * var6, 0.002F);
            this.roundSpecularRim(
               352.0F,
               var2,
               14.0F,
               12.0F,
               6.0F,
               0.5F,
               var14,
               (0.36F + 0.35F * var8) * var6,
               var13,
               0.2F * var6,
               var15,
               0.1F * var6,
               var12,
               0.05F * var6,
               0.0024F
            );
         } else {
            this.round(320.0F, var2, 14.0F, 12.0F, 6.0F, 16777215, 16777215, (0.08F + 0.2F * var7) * var6, 0.002F);
            this.round(352.0F, var2, 14.0F, 12.0F, 6.0F, 16777215, 16777215, (0.08F + 0.2F * var8) * var6, 0.002F);
         }

         this.text("\u2039", 325.0F, var2 + 2.5F, 0.75F, var10, var6);
         this.text("\u203a", 357.0F, var2 + 2.5F, 0.75F, var10, var6);
         this.text(var3 + 1 + "/" + var4, 336.0F, var2 + 3.0F, 0.6F, var10, 0.75F * var6);
         this.hits.add(new WorldPanel.Hit(320.0F, var2, 14.0F, 12.0F, () -> var5.accept(-1)));
         this.hits.add(new WorldPanel.Hit(352.0F, var2, 14.0F, 12.0F, () -> var5.accept(1)));
      }
   }

   private float lx(float var1) {
      return (var1 - this.ox) * 0.0105F;
   }

   private float ly(float var1) {
      return (this.oy - var1) * 0.0105F;
   }

   private void vert(float var1, float var2, float var3, int var4) {
      this.q.method_22918(this.m, this.lx(var1), this.ly(var2), var3).method_39415(var4);
   }

   private void quad(float var1, float var2, float var3, float var4, int var5, float var6, int var7, float var8, float var9) {
      int var10 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var5, var6);
      int var11 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var7, var8);
      this.vert(var1, var2, var9, var10);
      this.vert(var1 + var3, var2, var9, var10);
      this.vert(var1 + var3, var2 + var4, var9, var11);
      this.vert(var1, var2 + var4, var9, var11);
   }

   private void quadH(float var1, float var2, float var3, float var4, int var5, float var6, int var7, float var8, float var9) {
      int var10 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var5, var6);
      int var11 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var7, var8);
      this.vert(var1, var2, var9, var10);
      this.vert(var1 + var3, var2, var9, var11);
      this.vert(var1 + var3, var2 + var4, var9, var11);
      this.vert(var1, var2 + var4, var9, var10);
   }

   private void poly(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10, float var11) {
      int var12 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var9, var10);
      this.vert(var1, var2, var11, var12);
      this.vert(var3, var4, var11, var12);
      this.vert(var5, var6, var11, var12);
      this.vert(var7, var8, var11, var12);
   }

   private void ring(
      float var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, int var9, float var10, float var11, int var12
   ) {
      if (!(var8 <= 0.003F) || !(var10 <= 0.003F)) {
         int var13 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var7, var8);
         int var14 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var9, var10);

         for (int var15 = 0; var15 < var12; var15++) {
            double var16 = Math.toRadians(var5 + (var6 - var5) * var15 / var12);
            double var18 = Math.toRadians(var5 + (var6 - var5) * (var15 + 1) / var12);
            float var20 = (float)Math.cos(var16);
            float var21 = (float)Math.sin(var16);
            float var22 = (float)Math.cos(var18);
            float var23 = (float)Math.sin(var18);
            this.vert(var1 + var20 * var3, var2 + var21 * var3, var11, var13);
            this.vert(var1 + var20 * var4, var2 + var21 * var4, var11, var14);
            this.vert(var1 + var22 * var4, var2 + var23 * var4, var11, var14);
            this.vert(var1 + var22 * var3, var2 + var23 * var3, var11, var13);
         }
      }
   }

   private void round(float var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, float var9) {
      this.roundV(var1, var2, var3, var4, var5, var6, var8, var7, var8, var9);
   }

   private void roundV(float var1, float var2, float var3, float var4, float var5, int var6, float var7, int var8, float var9, float var10) {
      if (!(var7 <= 0.003F) || !(var9 <= 0.003F)) {
         float var16;
         int var11 = (var16 = Math.min(var5, Math.min(var3, var4) / 2.0F)) > 3.0F ? 6 : 3;
         float var12 = var16 / var11;

         for (int var13 = 0; var13 < var11; var13++) {
            float var14 = var16 - (var13 + 0.5F) * var12;
            float var15 = var16 - (float)Math.sqrt(Math.max(0.0F, var16 * var16 - var14 * var14));
            this.bandV(var1 + var15, var2 + var13 * var12, var3 - 2.0F * var15, var12, var2, var4, var6, var7, var8, var9, var10);
            this.bandV(var1 + var15, var2 + var4 - (var13 + 1) * var12, var3 - 2.0F * var15, var12, var2, var4, var6, var7, var8, var9, var10);
         }

         this.bandV(var1, var2 + var16, var3, var4 - 2.0F * var16, var2, var4, var6, var7, var8, var9, var10);
      }
   }

   private void band(float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, float var9, float var10) {
      this.bandV(var1, var2, var3, var4, var5, var6, var7, var9, var8, var9, var10);
   }

   private void bandV(float var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, int var9, float var10, float var11) {
      if (!(var4 <= 0.0F) && !(var3 <= 0.0F) && !(var6 <= 0.0F)) {
         float var12 = clamp((var2 - var5) / var6);
         float var13 = clamp((var2 + var4 - var5) / var6);
         int var14 = Dev.lyricszymu.app.hud.Gfx.lerpColor(var7, var9, var12);
         int var15 = Dev.lyricszymu.app.hud.Gfx.lerpColor(var7, var9, var13);
         float var16 = var8 + (var10 - var8) * var12;
         float var17 = var8 + (var10 - var8) * var13;
         this.quad(var1, var2, var3, var4, var14, var16, var15, var17, var11);
      }
   }

   private void roundSpecularRim(
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      int var7,
      float var8,
      int var9,
      float var10,
      int var11,
      float var12,
      int var13,
      float var14,
      float var15
   ) {
      var5 = Math.min(var5, Math.min(var3, var4) / 2.0F);
      float var16 = Math.max(0.0F, var5 - var6);
      this.ring(var1 + var5, var2 + var5, var16, var5, 180.0F, 270.0F, var7, var8, var7, var8, var15, 5);
      this.ring(var1 + var3 - var5, var2 + var5, var16, var5, 270.0F, 360.0F, var9, var10, var9, var10, var15, 5);
      this.ring(var1 + var3 - var5, var2 + var4 - var5, var16, var5, 0.0F, 90.0F, var13, var14, var13, var14, var15, 5);
      this.ring(var1 + var5, var2 + var4 - var5, var16, var5, 90.0F, 180.0F, var11, var12, var11, var12, var15, 5);
      if (var3 > 2.0F * var5) {
         this.quadH(var1 + var5, var2, var3 - 2.0F * var5, var6, var7, var8, var9, var10, var15);
         this.quadH(var1 + var5, var2 + var4 - var6, var3 - 2.0F * var5, var6, var11, var12, var13, var14, var15);
      }

      if (var4 > 2.0F * var5) {
         this.quad(var1, var2 + var5, var6, var4 - 2.0F * var5, var7, var8, var11, var12, var15);
         this.quad(var1 + var3 - var6, var2 + var5, var6, var4 - 2.0F * var5, var9, var10, var13, var14, var15);
      }
   }

   private void image(class_2960 var1, float var2, float var3, float var4, float var5, float var6) {
      Matrix4f var7 = new Matrix4f(this.m);
      float var8 = this.lx(var2);
      float var9 = this.lx(var2 + var4);
      float var10 = this.ly(var3);
      float var11 = this.ly(var3 + var5);
      float var12 = 0.005F;
      int var13 = Dev.lyricszymu.app.hud.Gfx.argbRaw(16777215, var6);
      this.late.add(() -> {
         class_4588 var8x = class_310.method_1551().method_22940().method_23000().method_73477(class_12249.method_76022(var1));
         var8x.method_22918(var7, var8, var10, var12).method_39415(var13).method_22913(0.0F, 0.0F).method_60803(15728880);
         var8x.method_22918(var7, var8, var11, var12).method_39415(var13).method_22913(0.0F, 1.0F).method_60803(15728880);
         var8x.method_22918(var7, var9, var11, var12).method_39415(var13).method_22913(1.0F, 1.0F).method_60803(15728880);
         var8x.method_22918(var7, var9, var10, var12).method_39415(var13).method_22913(1.0F, 0.0F).method_60803(15728880);
      });
   }

   private void text(String var1, float var2, float var3, float var4, int var5, float var6) {
      this.textAt(this.m, var1, this.lx(var2) / 0.0105F, -this.ly(var3) / 0.0105F, var4, var5, var6, false);
   }

   private void textAt(Matrix4f var1, String var2, float var3, float var4, float var5, int var6, float var7, boolean var8) {
      if (!(var7 <= 0.01F) && !var2.isEmpty()) {
         class_327 var9 = class_310.method_1551().field_1772;
         float var10 = var8 ? var3 - var9.method_1727(var2) * var5 / 2.0F : var3;
         Matrix4f var11 = new Matrix4f(var1).translate(var10 * 0.0105F, -var4 * 0.0105F, 0.012F).scale(0.0105F * var5, -0.0105F * var5, 0.0105F);
         int var12 = Dev.lyricszymu.app.hud.Gfx.argbRaw(var6, var7);
         this.late
            .add(
               () -> {
                  class_310 var3x = class_310.method_1551();
                  var3x.field_1772
                     .method_27522(
                        class_2561.method_43470(var2),
                        0.0F,
                        0.0F,
                        var12,
                        false,
                        var11,
                        var3x.method_22940().method_23000(),
                        class_6415.field_33993,
                        0,
                        15728880
                     );
               }
            );
      }
   }

   private static String ellip(String var0, float var1, float var2) {
      class_327 var3 = class_310.method_1551().field_1772;
      if (var3.method_1727(var0) * var2 <= var1) {
         return var0;
      }

      String var4 = var0;

      while (var4.length() > 1 && var3.method_1727(var4 + "...") * var2 > var1) {
         var4 = var4.substring(0, var4.length() - 1);
      }

      return var4 + "...";
   }

   private static float clamp(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static float outCubic(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   private static float inOut(float var0) {
      return var0 < 0.5F ? 4.0F * var0 * var0 * var0 : 1.0F - (float)Math.pow(-2.0F * var0 + 2.0F, 3.0) / 2.0F;
   }

   private record Hit(float x, float y, float w, float h, Runnable run) {
   }
}
