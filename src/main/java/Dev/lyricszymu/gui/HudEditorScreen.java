package Dev.lyricszymu.gui;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.render.TopBar;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class HudEditorScreen extends class_437 {
   private final class_437 parent;
   private int dragging;
   private double grabDx;
   private double grabDy;
   private float barHover;
   private float lyrHover;
   private float doneHover;
   private float resetHover;
   private float guideX;
   private float guideY;
   private float openT;
   private String lblTopBar = "";
   private String lblSample = "";
   private String lblLyrics = "";
   private String lblHelp = "";
   private String lblDone = "";
   private String lblReset = "";

   public HudEditorScreen(class_437 var1) {
      super(class_2561.method_43471("lyricszymu.editor.title"));
      this.parent = var1;
   }

   protected void method_25426() {
      UiSounds.play(UiSounds.OPEN, 1.15F);
      this.lblTopBar = this.lblTopBar;
      this.lblSample = this.lblSample;
      this.lblLyrics = this.lblLyrics;
      this.lblHelp = this.lblHelp;
      this.lblDone = this.lblDone;
      this.lblReset = this.lblReset;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   private float lyrW() {
      return 150.0F * ConfigManager.get().lyricsScale;
   }

   private float lyrH() {
      return 34.0F * ConfigManager.get().lyricsScale;
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      this.openT = Anim.approach(this.openT, 1.0F, 8.0F);
      float var5 = Anim.easeOutCubic(this.openT);
      LZConfig var6 = ConfigManager.get();
      Gfx.rect(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1879048192, var5));

      for (byte var7 = 0; var7 < this.field_22789; var7 += 20) {
         Gfx.rect(var1, var7, 0.0F, 0.5F, this.field_22790, Col.alpha(218103807, var5));
      }

      for (byte var18 = 0; var18 < this.field_22790; var18 += 20) {
         Gfx.rect(var1, 0.0F, var18, this.field_22789, 0.5F, Col.alpha(218103807, var5));
      }

      this.guideX = Anim.approach(
         this.guideX, this.dragging != 0 && Math.abs(this.centerX(this.dragging) - this.field_22789 / 2.0F) < 1.0F ? 1.0F : 0.0F, 12.0F
      );
      this.guideY = Anim.approach(
         this.guideY, this.dragging != 0 && Math.abs(this.centerY(this.dragging) - this.field_22790 / 2.0F) < 1.0F ? 1.0F : 0.0F, 12.0F
      );
      if (this.guideX > 0.01F) {
         Gfx.rect(var1, this.field_22789 / 2.0F - 0.5F, 0.0F, 1.0F, this.field_22790, Col.alpha(Themes.accent(), var5 * this.guideX));
      }

      if (this.guideY > 0.01F) {
         Gfx.rect(var1, 0.0F, this.field_22790 / 2.0F - 0.5F, this.field_22789, 1.0F, Col.alpha(Themes.accent(), var5 * this.guideY));
      }

      ExtraHud.renderPreview(var1, var2, var3);
      TopBar.render(var1, true);
      boolean var19 = Ui.inside(var2, var3, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH);
      this.barHover = Anim.approach(this.barHover, !var19 && this.dragging != 1 ? 0.0F : 1.0F, 14.0F);
      Gfx.roundOutline(
         var1,
         TopBar.lastX - 3.0F,
         TopBar.lastY - 3.0F,
         TopBar.lastW + 6.0F,
         TopBar.lastH + 6.0F,
         TopBar.lastH / 2.0F + 3.0F,
         1.0F,
         Col.alpha(Col.lerp(1627389951, Themes.accent(), this.barHover), var5)
      );
      this.label(var1, this.lblTopBar, TopBar.lastX + TopBar.lastW / 2.0F, TopBar.lastY + TopBar.lastH + 6.0F, var5 * (0.6F + 0.4F * this.barHover));
      Themes.Theme var8 = Themes.current();
      float var9 = var6.screenLyricsX * this.field_22789;
      float var10 = var6.screenLyricsY * this.field_22790;
      float var11 = this.lyrW();
      float var12 = this.lyrH();
      boolean var13 = Ui.inside(var2, var3, var9 - var11 / 2.0F, var10 - var12 / 2.0F, var11, var12);
      this.lyrHover = Anim.approach(this.lyrHover, !var13 && this.dragging != 2 ? 0.0F : 1.0F, 14.0F);
      Gfx.round(var1, var9 - var11 / 2.0F, var10 - var12 / 2.0F, var11, var12, 10.0F, Col.alpha(805306368, var5));
      Gfx.roundOutline(
         var1, var9 - var11 / 2.0F, var10 - var12 / 2.0F, var11, var12, 10.0F, 1.0F, Col.alpha(Col.lerp(1627389951, Themes.accent(), this.lyrHover), var5)
      );
      float var14 = 18.0F * var6.lyricsScale;
      Gfx.neon(var1, this.lblSample, var6.font, var9, var10 - var14 / 2.0F, var14, var8.main(), var8.a(), var8.b(), var5, var6.twoColor, 0.6F);
      this.label(var1, this.lblLyrics, var9, var10 + var12 / 2.0F + 5.0F, var5 * (0.6F + 0.4F * this.lyrHover));
      Gfx.textCentered(var1, this.lblHelp, Ui.F, this.field_22789 / 2.0F, this.field_22790 - 46, 7.2F, Col.alpha(-856070, var5));
      float var15 = 70.0F;
      float var16 = 18.0F;
      float var17 = this.field_22790 - 30;
      this.doneHover = this.button(var1, this.field_22789 / 2.0F + 4.0F, var17, var15, var16, this.lblDone, true, var2, var3, this.doneHover, var5);
      this.resetHover = this.button(var1, this.field_22789 / 2.0F - 4.0F - var15, var17, var15, var16, this.lblReset, false, var2, var3, this.resetHover, var5);
   }

   private float centerX(int var1) {
      return var1 == 1 ? TopBar.lastX + TopBar.lastW / 2.0F : ConfigManager.get().screenLyricsX * this.field_22789;
   }

   private float centerY(int var1) {
      return var1 == 1 ? TopBar.lastY + TopBar.lastH / 2.0F : ConfigManager.get().screenLyricsY * this.field_22790;
   }

   private void label(class_332 var1, String var2, float var3, float var4, float var5) {
      float var6 = Gfx.textWidth(var2, Ui.FB, 6.4F) + 10.0F;
      Gfx.round(var1, var3 - var6 / 2.0F, var4, var6, 11.0F, 5.5F, Col.alpha(-1072295135, var5));
      Gfx.textCentered(var1, var2, Ui.FB, var3, var4 + 2.6F, 6.4F, Col.alpha(-856070, var5));
   }

   private float button(
      class_332 var1, float var2, float var3, float var4, float var5, String var6, boolean var7, double var8, double var10, float var12, float var13
   ) {
      boolean var14 = Ui.inside(var8, var10, var2, var3, var4, var5);
      var12 = Anim.approach(var12, var14 ? 1.0F : 0.0F, 14.0F);
      int var15 = var7 ? Themes.accent() : -13883584;
      Gfx.round(var1, var2, var3, var4, var5, var5 / 2.0F, Col.alpha(Col.brighten(var15, var12 * 0.12F), var13));
      Gfx.textCentered(var1, var6, Ui.FB, var2 + var4 / 2.0F, var3 + (var5 - 7.6F) / 2.0F - 0.3F, 7.6F, Col.alpha(-1, var13));
      return var12;
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      double var3 = var1.comp_4798();
      double var5 = var1.comp_4799();
      LZConfig var7 = ConfigManager.get();
      float var8 = this.field_22790 - 30;
      float var9 = 70.0F;
      float var10 = 18.0F;
      if (Ui.inside(var3, var5, this.field_22789 / 2.0F + 4.0F, var8, var9, var10)) {
         this.method_25419();
         return true;
      } else if (Ui.inside(var3, var5, this.field_22789 / 2.0F - 4.0F - var9, var8, var9, var10)) {
         LZConfig var13 = new LZConfig();
         var7.topBarX = var13.topBarX;
         var7.topBarY = var13.topBarY;
         var7.screenLyricsX = var13.screenLyricsX;
         var7.screenLyricsY = var13.screenLyricsY;
         var7.topBarScale = var13.topBarScale;
         ExtraHud.resetPositions();
         ConfigManager.save();
         UiSounds.play(UiSounds.CLICK, 0.9F);
         return true;
      } else if (ExtraHud.press(var3, var5, var1.method_74245())) {
         return true;
      } else if (Ui.inside(var3, var5, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH)) {
         this.dragging = 1;
         this.grabDx = var3 - var7.topBarX * this.field_22789;
         this.grabDy = var5 - var7.topBarY * this.field_22790;
         UiSounds.play(UiSounds.CLICK, 1.2F);
         return true;
      } else {
         float var11 = var7.screenLyricsX * this.field_22789;
         float var12 = var7.screenLyricsY * this.field_22790;
         if (Ui.inside(var3, var5, var11 - this.lyrW() / 2.0F, var12 - this.lyrH() / 2.0F, this.lyrW(), this.lyrH())) {
            this.dragging = 2;
            this.grabDx = var3 - var11;
            this.grabDy = var5 - var12;
            UiSounds.play(UiSounds.CLICK, 1.2F);
            return true;
         } else {
            return super.method_25402(var1, var2);
         }
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (ExtraHud.drag(var1.comp_4798(), var1.comp_4799())) {
         return true;
      }

      LZConfig var6 = ConfigManager.get();
      double var7 = var1.comp_4798() - this.grabDx;
      double var9 = var1.comp_4799() - this.grabDy;
      if (this.dragging == 1) {
         if (Math.abs(var7 - this.field_22789 / 2.0) < 6.0) {
            var7 = this.field_22789 / 2.0;
         }

         var6.topBarX = (float)Math.max(0.0, Math.min(1.0, var7 / this.field_22789));
         var6.topBarY = (float)Math.max(0.0, Math.min(0.95, var9 / this.field_22790));
      } else if (this.dragging == 2) {
         if (Math.abs(var7 - this.field_22789 / 2.0) < 6.0) {
            var7 = this.field_22789 / 2.0;
         }

         if (Math.abs(var9 - this.field_22790 / 2.0) < 6.0) {
            var9 = this.field_22790 / 2.0;
         }

         var6.screenLyricsX = (float)Math.max(0.05, Math.min(0.95, var7 / this.field_22789));
         var6.screenLyricsY = (float)Math.max(0.05, Math.min(0.95, var9 / this.field_22790));
      }

      return true;
   }

   public boolean method_25406(class_11909 var1) {
      if (ExtraHud.release()) {
         return true;
      }

      if (this.dragging != 0) {
         this.dragging = 0;
         ConfigManager.save();
         UiSounds.play(UiSounds.TOGGLE_ON, 1.0F);
      }

      return true;
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (ExtraHud.scroll(var1, var3, var7)) {
         UiSounds.play(UiSounds.SLIDER, 1.0F);
         return true;
      }

      LZConfig var9 = ConfigManager.get();
      if (Ui.inside(var1, var3, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH)) {
         var9.topBarScale = (float)Math.max(0.6, Math.min(1.8, var9.topBarScale + var7 * 0.05));
      } else {
         var9.lyricsScale = (float)Math.max(0.4, Math.min(2.5, var9.lyricsScale + var7 * 0.05));
      }

      UiSounds.play(UiSounds.SLIDER, 1.0F);
      ConfigManager.save();
      return true;
   }

   public boolean method_25404(class_11908 var1) {
      if (var1.comp_4795() != 256 && var1.comp_4795() != 257) {
         return super.method_25404(var1);
      }

      this.method_25419();
      return true;
   }

   public void method_25419() {
      ConfigManager.save();
      UiSounds.play(UiSounds.CLOSE, 1.1F);
      this.field_22787.method_1507(this.parent instanceof LyricsZymuScreen ? new LyricsZymuScreen() : this.parent);
   }
}
