package Dev.lyricszymu.gui;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.class_1074;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_3675.class_306;

public final class Ui {
   public static final int BG = -233893609;
   public static final int CARD = -15328474;
   public static final int CARD_HOVER = -14735818;
   public static final int LINE = 718581559;
   public static final int TEXT = -658970;
   public static final int TEXT2 = -4672864;
   public static final int TEXT3 = -8551018;
   public static final int OFF = -14143680;
   public static String F = "outfit";
   public static String FB = "outfit_bold";
   private static float clipTop = Float.NEGATIVE_INFINITY;
   private static float clipBottom = Float.POSITIVE_INFINITY;

   public static void syncFont() {
      F = "outfit";
      FB = "outfit_bold";
   }

   public static void setClipBounds(float var0, float var1) {
      clipTop = var0;
      clipBottom = var1;
   }

   public static void clearClipBounds() {
      clipTop = Float.NEGATIVE_INFINITY;
      clipBottom = Float.POSITIVE_INFINITY;
   }

   public static boolean isVisible(float var0, float var1) {
      return var0 + var1 >= clipTop - 16.0F && var0 <= clipBottom + 16.0F;
   }

   private Ui() {
   }

   public static String tr(String var0, Object... var1) {
      return class_1074.method_4662(var0, var1);
   }

   public static boolean inside(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 < var4 + var6 && var2 < var5 + var7;
   }

   static void save() {
      ConfigManager.save();
      Core.saveConfig();
   }

   public static List<String> wrap(String var0, String var1, float var2, float var3) {
      ArrayList<String> var4 = new ArrayList<>();
      float var5 = Math.max(1.0F, var3);
      if (var0 == null || var0.isEmpty()) {
         var4.add("");
         return var4;
      }

      for (String var8 : var0.split("\\n", -1)) {
         StringBuilder var9 = new StringBuilder();
         String[] var10 = var8.trim().isEmpty() ? new String[0] : var8.trim().split("\\s+");
         for (String var13 : var10) {
            String var14 = var9.isEmpty() ? var13 : var9 + " " + var13;
            if (Gfx.textWidth(var14, var1, var2) <= var5) {
               var9.setLength(0);
               var9.append(var14);
               continue;
            }
            if (!var9.isEmpty()) {
               var4.add(var9.toString());
               var9.setLength(0);
            }
            StringBuilder var15 = new StringBuilder();
            for (int var16 = 0; var16 < var13.length(); var16++) {
               var15.append(var13.charAt(var16));
               if (Gfx.textWidth(var15.toString(), var1, var2) > var5 && var15.length() > 1) {
                  char var17 = var15.charAt(var15.length() - 1);
                  var15.setLength(var15.length() - 1);
                  var4.add(var15.toString());
                  var15.setLength(0);
                  var15.append(var17);
               }
            }
            var9.append(var15);
         }
         var4.add(var9.toString());
      }
      return var4;
   }

   public static class Button extends Ui.Row {
      private final Supplier<String> button;
      private final Runnable action;
      private final String icon;
      private final boolean primary;

      public Button(String var1, String var2, Supplier<String> var3, String var4, boolean var5, Runnable var6) {
         super(var1, var2);
         this.button = var3;
         this.icon = var4;
         this.primary = var5;
         this.action = var6;
      }

      private float bw() {
         float desired = Gfx.textWidth(this.button.get(), Ui.FB, 7.4F) + (this.icon != null ? 26.0F : 16.0F);
         return Math.min(Math.max(1.0F, this.w - 4.0F), desired);
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         float var9 = this.bw();
         float var10 = 15.0F;
         float var11 = var2 + this.x + this.w - var9 - 2.0F;
         float var12 = var3 + this.y + (this.h - var10) / 2.0F;
         this.drawLabel(var1, var2, var3, var8, this.w - var9 - 12.0F);
         boolean var13 = Ui.inside(var4, var6, var11, var12, var9, var10);
         ThemeRenderer.drawButton(var1, var11, var12, var9, var10, this.button.get(), this.icon, this.primary, var13, this.pressT, var8);
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!this.hit(var1, var3, var5, var6)) {
            return false;
         }

         UiSounds.play(UiSounds.CLICK, 1.1F);
         this.ripple(var1, var3);
         this.action.run();
         return true;
      }
   }

   public static class Card extends Ui.Widget {
      final List<Ui.Widget> rows = new ArrayList<>();

      public Ui.Card add(Ui.Widget var1) {
         this.rows.add(var1);
         return this;
      }

      @Override
      public float layout(float var1, float var2, float var3) {
         this.x = var1;
         this.y = var2;
         this.w = var3;
         float var4 = var2 + 2.0F;

         for (Ui.Widget var6 : this.rows) {
            var4 += var6.layout(var1 + 10.0F, var4, var3 - 20.0F);
         }

         this.h = var4 - var2 + 2.0F;
         return this.h + 6.0F;
      }

      @Override
      protected float measure(float var1) {
         return this.h;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         ThemeRenderer.drawCard(var1, var2 + this.x, var3 + this.y, this.w, this.h, ThemeRenderer.isTerminal() ? 3.0F : 9.0F, false, var8);

         for (int var9 = 0; var9 < this.rows.size(); var9++) {
            Ui.Widget var10 = this.rows.get(var9);
            if (Ui.isVisible(var3 + var10.y, var10.h)) {
               var10.render(var1, var2, var3, var4, var6, var8);
               if (var9 < this.rows.size() - 1) {
                  Gfx.rect(
                     var1,
                     var2 + var10.x,
                     var3 + var10.y + var10.h,
                     var10.w,
                     0.5F,
                     Col.alpha(ThemeRenderer.getDividerColor(), var8)
                  );
               }
            }
         }
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         for (Ui.Widget var8 : this.rows) {
            if (var8.click(var1, var3, var5, var6)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public void drag(double var1, double var3, float var5, float var6) {
         for (Ui.Widget var8 : this.rows) {
            var8.drag(var1, var3, var5, var6);
         }
      }

      @Override
      public void release() {
         for (Ui.Widget var2 : this.rows) {
            var2.release();
         }
      }

      @Override
      public boolean key(class_11908 var1) {
         for (Ui.Widget var3 : this.rows) {
            if (var3.key(var1)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public boolean chr(class_11905 var1) {
         for (Ui.Widget var3 : this.rows) {
            if (var3.chr(var1)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public boolean capturesKeys() {
         for (Ui.Widget var2 : this.rows) {
            if (var2.capturesKeys()) {
               return true;
            }
         }

         return false;
      }
   }

   public static class Chips extends Ui.Row {
      private final String[] options;
      private final IntSupplier get;
      private final IntConsumer set;
      private float[] cx;
      private float[] cy;
      private float[] cw;
      private static final float CH = 15.0F;
      private static final float GAP = 4.0F;
      private String[] fonts;
      private int[] dots;
      private Runnable reset;
      private float spin;

      public Ui.Chips fonts(String[] var1) {
         this.fonts = var1;
         return this;
      }

      public Ui.Chips dots(int[] var1) {
         this.dots = var1;
         return this;
      }

      public Ui.Chips reset(Runnable var1) {
         this.reset = var1;
         return this;
      }

      private String fontOf(int var1) {
         return this.fonts != null && var1 < this.fonts.length && this.fonts[var1] != null ? this.fonts[var1] : Ui.FB;
      }

      private float dotW(int var1) {
         return this.dots != null && var1 < this.dots.length ? 9.0F : 0.0F;
      }

      public Chips(String var1, String var2, String[] var3, IntSupplier var4, IntConsumer var5) {
         super(var1, var2);
         this.options = var3;
         this.get = var4;
         this.set = var5;
      }

      private float head() {
         return this.desc != null ? 30.0F : 22.0F;
      }

      private int place(float var1) {
         int var2 = this.options.length;
         this.cx = new float[var2];
         this.cy = new float[var2];
         this.cw = new float[var2];
         float var3 = 2.0F;
         float var4 = 0.0F;
         int var5 = 1;

         for (int var6 = 0; var6 < var2; var6++) {
            float var7 = Gfx.textWidth(Ui.tr(this.options[var6]), this.fontOf(var6), 7.2F) + 16.0F + this.dotW(var6);
            if (var3 + var7 > var1 - 2.0F && var3 > 2.0F) {
               var3 = 2.0F;
               var4 += 19.0F;
               var5++;
            }

            this.cx[var6] = var3;
            this.cy[var6] = var4;
            this.cw[var6] = var7;
            var3 += var7 + 4.0F;
         }

         return var5;
      }

      @Override
      protected float measure(float var1) {
         int var2 = this.place(var1);
         return this.head() + var2 * 19.0F + 4.0F;
      }

      @Override
      protected void drawLabel(class_332 var1, float var2, float var3, float var4, float var5) {
         float var6 = var3 + this.y + 5.0F;
         Gfx.text(
            var1,
            Gfx.ellipsize(Ui.tr(this.label), Ui.FB, 8.4F, this.w - (this.reset != null ? 22.0F : 4.0F)),
            Ui.FB,
            var2 + this.x + 2.0F,
            var6,
            8.4F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var4)
         );
         if (this.desc != null) {
            Gfx.text(
               var1,
               Gfx.ellipsize(Ui.tr(this.desc), Ui.F, 6.8F, this.w - (this.reset != null ? 22.0F : 4.0F)),
               Ui.F,
               var2 + this.x + 2.0F,
               var6 + 11.5F,
               6.8F,
               Col.alpha(ThemeRenderer.getTextMuted(), var4)
            );
         }
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         this.drawLabel(var1, var2, var3, var8, this.w);
         if (this.cx == null) {
            this.place(this.w);
         }

         int var10 = this.get.getAsInt();
         float var11 = var3 + this.y + this.head();

         for (int var12 = 0; var12 < this.options.length; var12++) {
            float var9 = var2 + this.x + this.cx[var12];
            float var13 = var11 + this.cy[var12];
            boolean var14 = ThemeRenderer.isTerminal();
            float var15 = var14 ? 2.5F : 7.5F;
            boolean var16 = var12 == var10;
            boolean var17 = Ui.inside(var4, var6, var9, var13, this.cw[var12], 15.0F);
            int var18 = var16
               ? (var14 ? ThemeRenderer.getAccent() : -1)
               : (var17 ? (var14 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()) : (var14 ? ThemeRenderer.getInputBg() : ThemeRenderer.getSurfaceBg()));
            Gfx.round(var1, var9, var13, this.cw[var12], 15.0F, var15, Col.alpha(var18, var8));
            if (var14) {
               Gfx.roundOutline(
                  var1,
                  var9,
                  var13,
                  this.cw[var12],
                  15.0F,
                  var15,
                  !var16 && !var17 ? 0.5F : 0.75F,
                  Col.alpha(var16 ? ThemeRenderer.getAccent() : (var17 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder()), var8)
               );
            }

            int var19 = var16 ? (var14 ? ThemeRenderer.getOnAccentText() : -15330529) : (var17 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted());
            float var20 = this.dotW(var12);
            if (var20 > 0.0F) {
               Gfx.circle(var1, var9 + 9.0F, var13 + 7.5F, 3.2F, Col.alpha(this.dots[var12] | 0xFF000000, var8));
            }

            Gfx.textCentered(
               var1,
               Ui.tr(this.options[var12]),
               this.fontOf(var12),
               var9 + var20 + (this.cw[var12] - var20) / 2.0F,
               var13 + 3.9F - 0.4F,
               7.2F,
               Col.alpha(var19, var8)
            );
         }

         if (this.reset != null) {
            float var22 = var2 + this.x + this.w - 16.0F;
            float var21 = var3 + this.y + 3.0F;
            boolean var23 = Ui.inside(var4, var6, var22, var21, 16.0F, 16.0F);
            this.spin = Anim.approach(this.spin, 0.0F, 6.0F);
            float var24 = ThemeRenderer.radius(8.0F, 2.5F);
            Gfx.round(var1, var22, var21, 16.0F, 16.0F, var24, Col.alpha(var23 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getInputBg(), var8));
            if (ThemeRenderer.isTerminal()) {
               Gfx.roundOutline(
                  var1, var22, var21, 16.0F, 16.0F, var24, 0.55F, Col.alpha(var23 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder(), var8)
               );
            }

            var1.method_51448().pushMatrix();
            var1.method_51448().translate(var22 + 8.0F, var21 + 8.0F);
            var1.method_51448().rotate(-this.spin * 6.28F);
            Icons.draw(var1, "refresh", 0.0F, 0.0F, 8.0F, Col.alpha(var23 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8));
            var1.method_51448().popMatrix();
         }
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (this.hit(var1, var3, var5, var6) && this.cx != null) {
            if (this.reset != null && Ui.inside(var1, var3, var5 + this.x + this.w - 16.0F, var6 + this.y + 3.0F, 16.0F, 16.0F)) {
               this.reset.run();
               this.spin = 1.0F;
               Ui.save();
               UiSounds.play(UiSounds.CLICK, 0.9F);
               this.ripple(var1, var3);
               return true;
            }

            float var7 = var6 + this.y + this.head();

            for (int var8 = 0; var8 < this.options.length; var8++) {
               if (Ui.inside(var1, var3, var5 + this.x + this.cx[var8], var7 + this.cy[var8], this.cw[var8], 15.0F)) {
                  this.set.accept(var8);
                  Ui.save();
                  UiSounds.play(UiSounds.CLICK, 1.0F);
                  this.ripple(var1, var3);
                  return true;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public static class Choice extends Ui.Row {
      private final String[] options;
      private final IntSupplier get;
      private final IntConsumer set;
      private float pillX = -1.0F;
      private float pillW;
      private final float[] ox0;
      private final float[] ow;
      private final String[] cachedOpts;
      private boolean stacked;

      public Choice(String var1, String var2, String[] var3, IntSupplier var4, IntConsumer var5) {
         super(var1, var2);
         this.options = var3;
         this.ox0 = new float[var3.length];
         this.ow = new float[var3.length];
         this.cachedOpts = new String[var3.length];
         this.get = var4;
         this.set = var5;
      }

      private String optLabel(int var1) {
         if (this.cachedOpts[var1] == null) {
            this.cachedOpts[var1] = Ui.tr(this.options[var1]);
         }

         return this.cachedOpts[var1];
      }

      private float segH() {
         return 15.0F;
      }

      private float totalWidth() {
         float var1 = 6.0F;

         for (String var5 : this.options) {
            var1 += Gfx.textWidth(Ui.tr(var5), Ui.FB, 7.2F) + 14.0F;
         }

         return var1;
      }

      @Override
      protected float measure(float var1) {
         this.stacked = this.totalWidth() > var1 * 0.56F;
         boolean var2 = this.stacked;
         return !this.stacked ? super.measure(var1) : (this.desc != null ? 30 : 22) + 18;
      }

      private float segY() {
         return this.stacked ? this.h - this.segH() - 5.0F : (this.h - this.segH()) / 2.0F;
      }

      @Override
      protected void drawLabel(class_332 var1, float var2, float var3, float var4, float var5) {
         if (!this.stacked) {
            super.drawLabel(var1, var2, var3, var4, var5);
         } else {
            float var6 = var3 + this.y + 5.0F;
            Gfx.text(
               var1,
               Gfx.ellipsize(Ui.tr(this.label), Ui.FB, 8.4F, this.w - 4.0F),
               Ui.FB,
               var2 + this.x + 2.0F,
               var6,
               8.4F,
               Col.alpha(ThemeRenderer.getTextPrimary(), var4)
            );
            if (this.desc != null) {
               Gfx.text(
                  var1,
                  Gfx.ellipsize(Ui.tr(this.desc), Ui.F, 6.8F, this.w - 4.0F),
                  Ui.F,
                  var2 + this.x + 2.0F,
                  var6 + 11.5F,
                  6.8F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var4)
               );
            }
         }
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         int var11 = this.options.length;
         float var12 = 3.0F;

         for (int var13 = 0; var13 < var11; var13++) {
            this.ow[var13] = Gfx.textWidth(this.optLabel(var13), Ui.FB, 7.2F) + 14.0F;
            var12 += this.ow[var13];
         }

         var12 += 3.0F;
         float var31 = this.segH();
         if (this.stacked && var12 > this.w - 4.0F) {
            float var10 = Math.min(1.0F, Math.max(0.01F, (this.w - 10.0F) / Math.max(1.0F, var12 - 6.0F)));
            int var14 = 0;

            while (var14 < var11) {
               int var15 = var14++;
               this.ow[var15] = this.ow[var15] * var10;
            }

            var12 = this.w - 4.0F;
         }

         float var29 = this.stacked ? var2 + this.x + 2.0F : var2 + this.x + this.w - var12 - 2.0F;
         float var32 = var3 + this.y + this.segY();
         float var33 = var29 + 3.0F;

         for (int var9 = 0; var9 < var11; var9++) {
            this.ox0[var9] = var33;
            var33 += this.ow[var9];
         }

         this.drawLabel(var1, var2, var3, var8, this.stacked ? this.w : this.w - var12 - 12.0F);
         boolean var16 = ThemeRenderer.isTerminal();
         float var17 = var16 ? 2.5F : var31 / 2.0F;
         Gfx.round(var1, var29, var32, var12, var31, var17, Col.alpha(ThemeRenderer.getInputBg(), var8));
         if (var16) {
            Gfx.roundOutline(var1, var29, var32, var12, var31, var17, 0.6F, Col.alpha(ThemeRenderer.getBorder(), var8));
         }

         int var28 = Math.max(0, Math.min(var11 - 1, this.get.getAsInt()));
         float var18 = this.ox0[var28];
         float var19 = this.ow[var28];
         if (this.pillX < 0.0F) {
            this.pillX = var18 - var29;
            this.pillW = var19;
         }

         this.pillX = Anim.approach(this.pillX, var18 - var29, 15.0F);
         this.pillW = Anim.approach(this.pillW, var19, 15.0F);
         Gfx.round(
            var1,
            var29 + this.pillX,
            var32 + 2.0F,
            this.pillW,
            var31 - 4.0F,
            var16 ? 2.0F : (var31 - 4.0F) / 2.0F,
            Col.alpha(var16 ? ThemeRenderer.getAccent() : -1, var8)
         );

         for (int var20 = 0; var20 < var11; var20++) {
            float var21 = this.ox0[var20] + this.ow[var20] / 2.0F;
            float var22 = Math.abs(var29 + this.pillX + this.pillW / 2.0F - var21) / Math.max(1.0F, this.ow[var20]);
            int var23 = var16 ? ThemeRenderer.getOnAccentText() : -15330529;
            int var24 = var16 ? ThemeRenderer.getTextMuted() : -6515020;
            int var25 = Col.lerp(var23, var24, Math.min(1.0F, var22 * 1.6F));
            boolean var26 = Ui.inside(var4, var6, this.ox0[var20], var32, this.ow[var20], var31);
            if (var26 && var20 != var28) {
               var25 = Col.lerp(var25, ThemeRenderer.getTextPrimary(), 0.65F);
            }

            String var27 = Gfx.ellipsize(this.optLabel(var20), Ui.FB, 7.2F, this.ow[var20] - 6.0F);
            Gfx.textCentered(var1, var27, Ui.FB, var21, var32 + (var31 - 7.2F) / 2.0F - 0.4F, 7.2F, Col.alpha(var25, var8));
         }
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (this.ox0 != null && this.hit(var1, var3, var5, var6)) {
            int var7 = this.options.length;
            float var8 = this.segH();
            float var9 = var6 + this.y + this.segY();

            for (int var10 = 0; var10 < var7; var10++) {
               if (Ui.inside(var1, var3, this.ox0[var10], var9 - 3.0F, this.ow[var10], var8 + 6.0F)) {
                  if (var10 != this.get.getAsInt()) {
                     this.set.accept(var10);
                     Ui.save();
                     UiSounds.play(UiSounds.CLICK, 1.05F + var10 * 0.04F);
                  }

                  this.ripple(var1, var3);
                  return true;
               }
            }

            this.set.accept((this.get.getAsInt() + 1) % var7);
            Ui.save();
            UiSounds.play(UiSounds.CLICK, 1.0F);
            this.ripple(var1, var3);
            return true;
         } else {
            return false;
         }
      }
   }

   public static class Colors extends Ui.Row {
      private final IntSupplier get;
      private final IntConsumer set;
      private final int[] pal;
      private final int first;
      private final float[] pop;
      private boolean none;

      public Colors(String var1, String var2, IntSupplier var3, IntConsumer var4) {
         this(var1, var2, var3, var4, Themes.SINGLE, true);
      }

      public Colors(String var1, String var2, IntSupplier var3, IntConsumer var4, int[] var5, boolean var6) {
         super(var1, var2);
         this.get = var3;
         this.set = var4;
         this.pal = var5;
         this.first = var6 ? 1 : 0;
         this.pop = new float[var5.length + 1];
      }

      public Ui.Colors noneDot() {
         this.none = true;
         return this;
      }

      private float dotsW() {
         return (this.pal.length + this.first) * 12.5F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         float var9 = this.dotsW();
         this.drawLabel(var1, var2, var3, var8, this.w - var9 - 10.0F);
         float var10 = var2 + this.x + this.w - var9;
         float var11 = var3 + this.y + this.h / 2.0F;
         int var12 = this.get.getAsInt();

         for (int var13 = 1 - this.first; var13 <= this.pal.length; var13++) {
            float var14 = var10 + (var13 - 1 + this.first) * 12.5F + 6.0F;
            boolean var15 = var13 == 0 ? var12 == 0 : (var12 | 0xFF000000) == (this.pal[var13 - 1] | 0xFF000000);
            boolean var16 = Ui.inside(var4, var6, var14 - 6.0F, var11 - 6.0F, 12.0F, 12.0F);
            this.pop[var13] = Anim.approach(this.pop[var13], var15 ? 1.0F : (var16 ? 0.5F : 0.0F), 16.0F);
            float var17 = 4.2F + this.pop[var13] * 0.9F;
            if (var15) {
               Gfx.circle(var1, var14, var11, var17 + 2.2F, Col.alpha(-1, var8));
            }

            if (var15) {
               Gfx.circle(var1, var14, var11, var17 + 1.1F, Col.alpha(-15001562, var8));
            }

            if (var13 == 0) {
               Gfx.circle(var1, var14, var11, var17, Col.alpha(-12962480, var8));
               Gfx.textCentered(var1, this.none ? "/" : "A", Ui.FB, var14, var11 - 3.2F, 6.4F, Col.alpha(this.none ? -2076592 : -856070, var8));
            } else {
               Gfx.circle(var1, var14, var11, var17, Col.alpha(this.pal[var13 - 1] | 0xFF000000, var8));
               if ((this.pal[var13 - 1] & 16777215) < 2105376) {
                  Gfx.roundOutline(var1, var14 - var17, var11 - var17, var17 * 2.0F, var17 * 2.0F, var17, 0.6F, Col.alpha(1627389951, var8));
               }
            }
         }
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!this.hit(var1, var3, var5, var6)) {
            return false;
         }

         float var7 = var5 + this.x + this.w - this.dotsW();
         float var8 = var6 + this.y + this.h / 2.0F;

         for (int var9 = 1 - this.first; var9 <= this.pal.length; var9++) {
            float var10 = var7 + (var9 - 1 + this.first) * 12.5F + 6.0F;
            if (Ui.inside(var1, var3, var10 - 6.25F, var8 - 8.0F, 12.5F, 16.0F)) {
               this.set.accept(var9 == 0 ? 0 : this.pal[var9 - 1]);
               Ui.save();
               UiSounds.play(UiSounds.CLICK, 0.9F + var9 * 0.03F);
               this.pop[var9] = 1.6F;
               return true;
            }
         }

         return true;
      }
   }

   public static class Custom extends Ui.Widget {
      private final Function<Float, Float> height;
      private final Ui.Custom.Painter painter;
      private final Ui.Custom.Clicker clicker;

      public Custom(Function<Float, Float> var1, Ui.Custom.Painter var2, Ui.Custom.Clicker var3) {
         this.height = var1;
         this.painter = var2;
         this.clicker = var3;
      }

      @Override
      protected float measure(float var1) {
         return this.height.apply(var1);
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.painter.paint(var1, var2 + this.x, var3 + this.y, this.w, this.h, var4, var6, var8);
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         return this.clicker != null && this.clicker.click(var1, var3, var5 + this.x, var6 + this.y, this.w, this.h);
      }

      public interface Clicker {
         boolean click(double var1, double var3, float var5, float var6, float var7, float var8);
      }

      public interface Painter {
         void paint(class_332 var1, float var2, float var3, float var4, float var5, double var6, double var8, float var10);
      }
   }

   public static class Info extends Ui.Widget {
      private final Supplier<String> text;
      private List<String> lines = List.of();

      public Info(Supplier<String> var1) {
         this.text = var1;
      }

      @Override
      protected float measure(float var1) {
         this.lines = Ui.wrap(this.text.get(), Ui.F, 7.2F, var1 - 4.0F);
         return this.lines.size() * 10.5F + 6.0F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         for (int var9 = 0; var9 < this.lines.size(); var9++) {
            Gfx.text(
               var1, this.lines.get(var9), Ui.F, var2 + this.x + 2.0F, var3 + this.y + 3.0F + var9 * 10.5F, 7.2F, Col.alpha(ThemeRenderer.getTextMuted(), var8)
            );
         }
      }
   }

   public static class KeyBind extends Ui.Row {
      private final class_304 mapping;
      private boolean listening;

      public KeyBind(String var1, String var2, class_304 var3) {
         super(var1, var2);
         this.mapping = var3;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         String var9 = this.listening ? Ui.tr("lyricszymu.menu.press_key") : this.mapping.method_16007().getString();
         if (this.mapping.method_1415() && !this.listening) {
            var9 = Ui.tr("lyricszymu.menu.unbound");
         }

         float var11 = Math.max(26.0F, Gfx.textWidth(var9, Ui.FB, 7.6F) + 14.0F);
         float var12 = 15.0F;
         float var13 = var2 + this.x + this.w - var11 - 2.0F;
         float var14 = var3 + this.y + (this.h - var12) / 2.0F;
         boolean var15 = !this.mapping.method_1427();
         float var16 = var13 - 18.0F;
         float var17 = var3 + this.y + this.h / 2.0F;
         this.drawLabel(var1, var2, var3, var8, Math.max(1.0F, this.w - var11 - (var15 ? 30 : 12)));
         int var18 = ThemeRenderer.getInputBg();
         int var19 = this.listening ? Col.lerp(var18, ThemeRenderer.getAccent(), (float)(0.5 + 0.5 * Math.sin(Anim.seconds() * 6.0))) : var18;
         float var20 = ThemeRenderer.radius(5.0F, 2.5F);
         Gfx.round(var1, var13, var14, var11, var12, var20, Col.alpha(var19, var8));
         Gfx.roundOutline(var1, var13, var14, var11, var12, var20, 0.55F, Col.alpha(ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 822083583, var8));
         Gfx.textCentered(
            var1,
            var9,
            Ui.FB,
            var13 + var11 / 2.0F,
            var14 + (var12 - 7.6F) / 2.0F - 0.3F,
            7.6F,
            Col.alpha(this.mapping.method_1415() && !this.listening ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var8)
         );
         if (var15) {
            boolean var21 = Ui.inside(var4, var6, var16 - 7.0F, var17 - 7.0F, 14.0F, 14.0F);
            Gfx.circle(var1, var16, var17, 7.0F, Col.alpha(var21 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder(), var8));
            Icons.draw(var1, "refresh", var16, var17, 6.5F, Col.alpha(var21 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8));
         }

         if (this.listening) {
            Gfx.text(var1, Ui.tr("lyricszymu.menu.esc_unbind"), Ui.F, var2 + this.x + 10.0F, var3 + this.y + this.h - 7.0F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
         }
      }

      private float keyBoxX(float var1) {
         String var2 = this.listening ? Ui.tr("lyricszymu.menu.press_key") : this.mapping.method_16007().getString();
         if (this.mapping.method_1415() && !this.listening) {
            var2 = Ui.tr("lyricszymu.menu.unbound");
         }

         float var4 = Math.max(26.0F, Gfx.textWidth(var2, Ui.FB, 7.6F) + 14.0F);
         return var1 + this.x + this.w - var4 - 2.0F;
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!this.hit(var1, var3, var5, var6)) {
            this.listening = false;
            return false;
         } else if (!this.mapping.method_1427()
            && !this.listening
            && Ui.inside(var1, var3, this.keyBoxX(var5) - 18.0F - 7.0F, var6 + this.y + this.h / 2.0F - 7.0F, 14.0F, 14.0F)) {
            this.mapping.method_1422(this.mapping.method_1429());
            class_304.method_1426();
            class_310.method_1551().field_1690.method_1640();
            UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            return true;
         } else {
            this.listening = !this.listening;
            UiSounds.play(UiSounds.CLICK, this.listening ? 1.2F : 0.9F);
            this.ripple(var1, var3);
            return true;
         }
      }

      @Override
      public boolean capturesKeys() {
         return this.listening;
      }

      @Override
      public boolean key(class_11908 var1) {
         if (!this.listening) {
            return false;
         }

         class_310 var2 = class_310.method_1551();
         boolean var3 = var1.comp_4795() == 256 || var1.comp_4795() == 259;
         class_306 var4 = var3 ? class_3675.field_16237 : class_3675.method_15985(var1);
         this.mapping.method_1422(var4);
         class_304.method_1426();
         var2.field_1690.method_1640();
         this.listening = false;
         UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         return true;
      }
   }

   public static class Picker extends Ui.Row {
      private final Supplier<String> value;
      private final Supplier<String> valueFont;
      private final IntSupplier dot;
      private final Runnable prev;
      private final Runnable next;
      private Runnable reset;
      private float bx;
      private float bw;
      private float flash;
      private float rx = -1.0F;
      private float spin;

      public Picker(String var1, String var2, Supplier<String> var3, Supplier<String> var4, IntSupplier var5, Runnable var6, Runnable var7) {
         super(var1, var2);
         this.value = var3;
         this.valueFont = var4;
         this.dot = var5;
         this.prev = var6;
         this.next = var7;
      }

      public Ui.Picker reset(Runnable var1) {
         this.reset = var1;
         return this;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         String var10 = this.value.get();
         String var11 = this.valueFont != null && this.valueFont.get() != null ? this.valueFont.get() : Ui.FB;
         float var12 = 8.6F;
         int var13 = this.dot != null ? this.dot.getAsInt() : 0;
         float valueLimit = Math.max(0.0F, this.w - (this.reset != null ? 20.0F : 0.0F) - 38.0F - (var13 != 0 ? 11.0F : 0.0F));
         float var14 = Math.min(valueLimit, Gfx.textWidth(var10, var11, var12)) + (var13 != 0 ? 11.0F : 0.0F);
         float controlLimit = Math.max(1.0F, this.w - (this.reset != null ? 20.0F : 0.0F) - 4.0F);
         this.bw = Math.min(controlLimit, Math.max(1.0F, var14 + 34.0F));
         this.bx = var2 + this.x + this.w - this.bw - 2.0F;
         float var15 = var3 + this.y + (this.h - 16.0F) / 2.0F;
         float var16 = 0.0F;
         if (this.reset != null) {
            this.rx = this.bx - 18.0F;
            var16 = 20.0F;
            boolean var9 = Ui.inside(var4, var6, this.rx, var15, 16.0F, 16.0F);
            this.spin = Anim.approach(this.spin, 0.0F, 6.0F);
            float var17 = ThemeRenderer.radius(8.0F, 2.5F);
            Gfx.round(var1, this.rx, var15, 16.0F, 16.0F, var17, Col.alpha(var9 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getInputBg(), var8));
            if (ThemeRenderer.isTerminal()) {
               Gfx.roundOutline(
                  var1, this.rx, var15, 16.0F, 16.0F, var17, 0.55F, Col.alpha(var9 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder(), var8)
               );
            }

            var1.method_51448().pushMatrix();
            var1.method_51448().translate(this.rx + 8.0F, var15 + 8.0F);
            var1.method_51448().rotate(-this.spin * 6.28F);
            Icons.draw(var1, "refresh", 0.0F, 0.0F, 8.0F, Col.alpha(var9 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8));
            var1.method_51448().popMatrix();
         }

         this.drawLabel(var1, var2, var3, var8, Math.max(1.0F, this.w - this.bw - 12.0F - var16));
         this.flash = Anim.approach(this.flash, 0.0F, 8.0F);
         float var21 = ThemeRenderer.radius(8.0F, 2.5F);
         Gfx.round(
            var1, this.bx, var15, this.bw, 16.0F, var21, Col.alpha(Col.lerp(ThemeRenderer.getInputBg(), ThemeRenderer.getSurfaceHoverBg(), this.flash), var8)
         );
         if (ThemeRenderer.isTerminal()) {
            Gfx.roundOutline(var1, this.bx, var15, this.bw, 16.0F, var21, 0.6F, Col.alpha(ThemeRenderer.getBorder(), var8));
         }

         boolean var20 = Ui.inside(var4, var6, this.bx, var15, this.bw / 2.0F, 16.0F);
         boolean var18 = Ui.inside(var4, var6, this.bx + this.bw / 2.0F, var15, this.bw / 2.0F, 16.0F);
         Gfx.text(
            var1, "\u2039", Ui.FB, this.bx + 6.0F, var15 + 3.5F, 9.0F, Col.alpha(var20 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
         );
         Gfx.text(
            var1,
            "\u203a",
            Ui.FB,
            this.bx + this.bw - 10.0F,
            var15 + 3.5F,
            9.0F,
            Col.alpha(var18 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
         );
         float var19 = this.bx + 17.0F;
         if (var13 != 0) {
            Gfx.circle(var1, var19 + 3.5F, var15 + 8.0F, 3.6F, Col.alpha(var13 | 0xFF000000, var8));
            var19 += 11.0F;
         }

         float visibleValueWidth = Math.max(0.0F, this.bw - 34.0F - (var13 != 0 ? 11.0F : 0.0F));
         Gfx.text(var1, Gfx.ellipsize(var10, var11, var12, visibleValueWidth), var11, var19, var15 + 3.6F, var12, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!this.hit(var1, var3, var5, var6)) {
            return false;
         }

         if (this.reset != null && var1 >= this.rx && var1 < this.rx + 16.0F) {
            this.reset.run();
            this.spin = 1.0F;
            Ui.save();
            UiSounds.play(UiSounds.CLICK, 0.9F);
            this.ripple(var1, var3);
            return true;
         }

         if (var1 < this.bx) {
            return false;
         }

         if (var1 < this.bx + this.bw / 2.0F) {
            this.prev.run();
         } else {
            this.next.run();
         }

         this.flash = 1.0F;
         Ui.save();
         UiSounds.play(UiSounds.CLICK, var1 < this.bx + this.bw / 2.0F ? 0.95F : 1.1F);
         this.ripple(var1, var3);
         return true;
      }
   }

   public abstract static class Row extends Ui.Widget {
      protected final String label;
      protected final String desc;
      private String cachedLabelStr;
      private String cachedDescStr;
      protected float pressT;
      protected double rippleX;
      protected double rippleY;
      protected double rippleAt = -10.0;

      protected Row(String var1, String var2) {
         this.label = var1;
         this.desc = var2;
      }

      @Override
      protected float measure(float var1) {
         return this.desc != null ? 30.0F : 24.0F;
      }

      @Override
      protected boolean interactive() {
         return true;
      }

      protected String trLabel() {
         if (this.cachedLabelStr == null) {
            this.cachedLabelStr = Ui.tr(this.label);
         }

         return this.cachedLabelStr;
      }

      protected String trDesc() {
         if (this.desc == null) {
            return null;
         }

         if (this.cachedDescStr == null) {
            this.cachedDescStr = Ui.tr(this.desc);
         }

         return this.cachedDescStr;
      }

      protected void drawLabel(class_332 var1, float var2, float var3, float var4, float var5) {
         float var6 = var3 + this.y + (this.desc != null ? 6.0F : 7.5F);
         Gfx.text(
            var1, Gfx.ellipsize(this.trLabel(), Ui.FB, 8.4F, var5), Ui.FB, var2 + this.x + 2.0F, var6, 8.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var4)
         );
         String var7 = this.trDesc();
         if (var7 != null) {
            Gfx.text(var1, Gfx.ellipsize(var7, Ui.F, 6.8F, var5), Ui.F, var2 + this.x + 2.0F, var6 + 11.5F, 6.8F, Col.alpha(ThemeRenderer.getTextMuted(), var4));
         }
      }

      protected void drawHover(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         boolean var11 = Ui.inside(var4, var6, var2 + this.x - 6.0F, var3 + this.y, this.w + 12.0F, this.h);
         this.updateHover(var11);
         if (this.hover > 0.01F) {
            Gfx.round(
               var1,
               var2 + this.x - 6.0F,
               var3 + this.y + 1.0F,
               this.w + 12.0F,
               this.h - 2.0F,
               ThemeRenderer.isTerminal() ? 2.0F : 6.0F,
               Col.alpha(ThemeRenderer.isTerminal() ? 438501256 : 218103807, var8 * this.hover)
            );
         }

         double var12 = Anim.seconds() - this.rippleAt;
         if (var12 < 0.55) {
            ThemeRenderer.drawRipple(var1, var2 + this.x - 6.0F, var3 + this.y, this.w + 12.0F, this.h, this.rippleX, this.rippleY, var12, var8);
         }

         this.pressT = Anim.approach(this.pressT, 0.0F, 10.0F);
      }

      protected void ripple(double var1, double var3) {
         this.rippleX = var1;
         this.rippleY = var3;
         this.rippleAt = Anim.seconds();
         this.pressT = 1.0F;
      }

      protected boolean hit(double var1, double var3, float var5, float var6) {
         return Ui.inside(var1, var3, var5 + this.x - 6.0F, var6 + this.y, this.w + 12.0F, this.h);
      }
   }

   public static class Section extends Ui.Widget {
      private final String key;
      private String cachedTitle;

      public Section(String var1) {
         this.key = var1;
      }

      @Override
      protected float measure(float var1) {
         return 18.0F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         if (this.cachedTitle == null) {
            this.cachedTitle = Ui.tr(this.key).toUpperCase(Locale.ROOT);
         }

         Gfx.text(var1, this.cachedTitle, Ui.FB, var2 + this.x + 2.0F, var3 + this.y + 8.0F, 6.4F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
      }
   }

   public static class Slider extends Ui.Row {
      private final double min;
      private final double max;
      private final double step;
      private final DoubleSupplier get;
      private final DoubleConsumer set;
      private final DoubleFunction<String> fmt;
      private boolean dragging;
      private float thumb;
      private float shown = Float.NaN;
      private double lastStepValue = Double.NaN;
      private double cachedFmtVal = Double.NaN;
      private String cachedFmtStr = "";

      public Slider(String var1, double var2, double var4, double var6, DoubleSupplier var8, DoubleConsumer var9, DoubleFunction<String> var10) {
         super(var1, null);
         this.min = var2;
         this.max = var4;
         this.step = var6;
         this.get = var8;
         this.set = var9;
         this.fmt = var10;
      }

      @Override
      protected float measure(float var1) {
         return 32.0F;
      }

      private float trackX(float var1) {
         return var1 + this.x + 2.0F;
      }

      private float trackW() {
         return Math.max(1.0F, this.w - 4.0F);
      }

      private float trackY(float var1) {
         return var1 + this.y + 22.0F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         double var9 = this.get.getAsDouble();
         float var11 = this.max > this.min ? (float)((var9 - this.min) / (this.max - this.min)) : 0.0F;
         var11 = Math.max(0.0F, Math.min(1.0F, var11));
         if (Float.isNaN(this.shown)) {
            this.shown = var11;
         }

         this.shown = Anim.approach(this.shown, var11, this.dragging ? 30.0F : 14.0F);
         if (Double.isNaN(this.cachedFmtVal) || Math.abs(var9 - this.cachedFmtVal) > 1.0E-9) {
            this.cachedFmtVal = var9;
            this.cachedFmtStr = this.fmt.apply(var9);
         }

         String var12 = this.cachedFmtStr;
         float var13 = Gfx.textWidth(var12, Ui.F, 7.6F);
         float labelWidth = Math.max(1.0F, this.w - var13 - 12.0F);
         Gfx.text(
            var1,
            Gfx.ellipsize(this.trLabel(), Ui.FB, 8.4F, labelWidth),
            Ui.FB,
            var2 + this.x + 2.0F,
            var3 + this.y + 5.0F,
            8.4F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var8)
         );
         Gfx.text(var1, var12, Ui.F, var2 + this.x + this.w - var13 - 2.0F, var3 + this.y + 5.6F, 7.6F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
         float var14 = this.trackX(var2);
         float var15 = this.trackW();
         float var16 = this.trackY(var3);
         boolean var17 = ThemeRenderer.isTerminal();
         float var18 = var17 ? 1.0F : 1.5F;
         Gfx.round(var1, var14, var16 - 1.5F, var15, 3.0F, var18, Col.alpha(ThemeRenderer.getTrackBg(), var8));
         Gfx.round(var1, var14, var16 - 1.5F, Math.max(3.0F, var15 * this.shown), 3.0F, var18, Col.alpha(ThemeRenderer.getAccent(), var8));
         boolean var19 = Ui.inside(var4, var6, var14 - 4.0F, var16 - 7.0F, var15 + 8.0F, 14.0F);
         this.thumb = Anim.approach(this.thumb, this.dragging ? 1.4F : (var19 ? 1.18F : 1.0F), 18.0F);
         float var20 = 4.6F * this.thumb;
         float var21 = var14 + var15 * this.shown;
         if (this.dragging) {
            Gfx.circle(var1, var21, var16, var20 + 4.0F, Col.alpha(ThemeRenderer.getAccent(), var8 * 0.22F));
         }

         if (var17) {
            Gfx.round(var1, var21 - var20 * 0.75F, var16 - var20 * 0.95F, var20 * 1.5F, var20 * 1.9F, 1.5F, Col.alpha(ThemeRenderer.getAccent(), var8));
            Gfx.roundOutline(var1, var21 - var20 * 0.75F, var16 - var20 * 0.95F, var20 * 1.5F, var20 * 1.9F, 1.5F, 0.7F, Col.alpha(-16575990, var8));
         } else {
            Gfx.circle(var1, var21, var16 + 0.6F, var20 + 0.6F, Col.alpha(1426063360, var8));
            Gfx.circle(var1, var21, var16, var20, Col.alpha(-1, var8));
         }
      }

      private void apply(double var1, float var3) {
         double var4 = (var1 - this.trackX(var3)) / this.trackW();
         var4 = Math.max(0.0, Math.min(1.0, var4));
         double var6 = this.min + (this.max - this.min) * var4;
         if (this.step > 0.0) {
            var6 = Math.round(var6 / this.step) * this.step;
         }

         var6 = Math.max(this.min, Math.min(this.max, var6));
         if (Double.isNaN(this.lastStepValue) || Math.abs(var6 - this.lastStepValue) > 1.0E-9) {
            if (!Double.isNaN(this.lastStepValue)) {
               UiSounds.play(UiSounds.SLIDER, 0.8F + (float)var4 * 0.6F);
            }

            this.lastStepValue = var6;
            this.set.accept(var6);
         }
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!Ui.inside(var1, var3, var5 + this.x - 4.0F, var6 + this.y + 12.0F, this.w + 8.0F, 20.0F)) {
            return false;
         }

         this.dragging = true;
         this.lastStepValue = this.get.getAsDouble();
         this.apply(var1, var5);
         return true;
      }

      @Override
      public void drag(double var1, double var3, float var5, float var6) {
         if (this.dragging) {
            this.apply(var1, var5);
         }
      }

      @Override
      public void release() {
         if (this.dragging) {
            this.dragging = false;
            Ui.save();
         }
      }
   }

   public static class Spacer extends Ui.Widget {
      private final float size;

      public Spacer(float var1) {
         this.size = var1;
      }

      @Override
      protected float measure(float var1) {
         return this.size;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
      }
   }

   public static class Status extends Ui.Row {
      private final Supplier<String> text;
      private final Supplier<String> sub;
      private final IntSupplier color;

      public Status(Supplier<String> var1, Supplier<String> var2, IntSupplier var3) {
         super("", null);
         this.text = var1;
         this.sub = var2;
         this.color = var3;
      }

      @Override
      protected boolean interactive() {
         return false;
      }

      @Override
      protected float measure(float var1) {
         return 32.0F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         Gfx.text(
            var1,
            Gfx.ellipsize(this.text.get(), Ui.FB, 8.6F, this.w - 30.0F),
            Ui.FB,
            var2 + this.x + 2.0F,
            var3 + this.y + 6.0F,
            8.6F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var8)
         );
         String var9 = this.sub.get();
         if (var9 != null) {
            Gfx.text(
               var1,
               Gfx.ellipsize(var9, Ui.F, 7.0F, this.w - 30.0F),
               Ui.F,
               var2 + this.x + 2.0F,
               var3 + this.y + 18.0F,
               7.0F,
               Col.alpha(ThemeRenderer.getTextMuted(), var8)
            );
         }

         float var10 = var2 + this.x + this.w - 8.0F;
         float var11 = var3 + this.y + this.h / 2.0F;
         double var12 = 0.5 + 0.5 * Math.sin(Anim.seconds() * 3.0);
         Gfx.circle(var1, var10, var11, 6.0F + (float)var12 * 2.0F, Col.alpha(this.color.getAsInt(), var8 * 0.18F));
         Gfx.circle(var1, var10, var11, 3.6F, Col.alpha(this.color.getAsInt(), var8));
      }
   }

   public static class TextField extends Ui.Row {
      private final Supplier<String> get;
      private final Consumer<String> set;
      private final String placeholder;
      private boolean focused;
      private boolean all;

      public TextField(String var1, String var2, String var3, Supplier<String> var4, Consumer<String> var5) {
         super(var1, var2);
         this.get = var4;
         this.set = var5;
         this.placeholder = var3;
      }

      @Override
      protected float measure(float var1) {
         return 44.0F;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         Gfx.text(
            var1,
            Gfx.ellipsize(Ui.tr(this.label), Ui.FB, 8.4F, this.w - 4.0F),
            Ui.FB,
            var2 + this.x + 2.0F,
            var3 + this.y + 4.0F,
            8.4F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var8)
         );
         if (this.desc != null) {
            Gfx.text(
               var1,
               Gfx.ellipsize(Ui.tr(this.desc), Ui.F, 6.8F, Math.max(1.0F, this.w - 4.0F)),
               Ui.F,
               var2 + this.x + 2.0F,
               var3 + this.y + 14.5F,
               6.8F,
               Col.alpha(ThemeRenderer.getTextMuted(), var8)
            );
         }

         float var9 = var2 + this.x + 2.0F;
         float var10 = var3 + this.y + 25.0F;
         float var11 = this.w - 4.0F;
         float var12 = 15.0F;
         float var13 = ThemeRenderer.radius(5.0F, 2.5F);
         Gfx.round(var1, var9, var10, var11, var12, var13, Col.alpha(ThemeRenderer.getInputBg(), var8));
         Gfx.roundOutline(
            var1,
            var9,
            var10,
            var11,
            var12,
            var13,
            this.focused ? 1.0F : 0.55F,
            Col.alpha(this.focused ? ThemeRenderer.getAccent() : (ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 822083583), var8)
         );
         String var14 = this.get.get();
         boolean var15 = var14.isEmpty();
         String var16 = var15 ? Ui.tr(this.placeholder) : var14;
         float var17 = Gfx.textWidth(var16, Ui.F, 7.4F);
         float var18 = Math.max(0.0F, var17 - (var11 - 12.0F));
         var1.method_44379((int)var9 + 1, (int)var10, (int)(var9 + var11 - 1.0F), (int)(var10 + var12));
         if (this.focused && this.all && !var15) {
            Gfx.round(var1, var9 + 5.0F - var18, var10 + 2.5F, var17 + 2.0F, var12 - 5.0F, 2.0F, Col.alpha(ThemeRenderer.getAccent(), var8 * 0.55F));
         }

         Gfx.text(
            var1, var16, Ui.F, var9 + 6.0F - var18, var10 + 4.0F, 7.4F, Col.alpha(var15 ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var8)
         );
         if (this.focused && !this.all && System.currentTimeMillis() / 500L % 2L == 0L) {
            float var19 = var9 + 6.0F - var18 + (var15 ? 0.0F : var17) + 0.5F;
            Gfx.rect(var1, var19, var10 + 3.5F, 0.8F, 8.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
         }

         var1.method_44380();
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         boolean var7 = Ui.inside(var1, var3, var5 + this.x, var6 + this.y + 24.0F, this.w, 17.0F);
         if (var7 && !this.focused) {
            UiSounds.play(UiSounds.CLICK, 1.2F);
         }

         this.focused = var7;
         this.all = false;
         return var7;
      }

      @Override
      public boolean capturesKeys() {
         return this.focused;
      }

      @Override
      public boolean key(class_11908 var1) {
         if (!this.focused) {
            return false;
         }

         String var2 = this.get.get();
         boolean var3 = (var1.comp_4797() & 10) != 0;
         if (var3 && var1.comp_4795() == 65) {
            this.all = true;
            return true;
         }

         if (!var3 || var1.comp_4795() != 67 && var1.comp_4795() != 88) {
            if (var1.comp_4795() != 259 && var1.comp_4795() != 261) {
               if (var1.comp_4795() == 86 && var3) {
                  String var5 = class_310.method_1551().field_1774.method_1460();
                  String pasted = ((this.all ? "" : var2) + var5.trim()).replaceAll("[\\r\\n]", "");
                  this.set.accept(pasted.substring(0, Math.min(120, pasted.length())));
                  this.all = false;
               } else {
                  if (var1.comp_4795() == 263 || var1.comp_4795() == 262 || var1.comp_4795() == 269 || var1.comp_4795() == 268) {
                     this.all = false;
                     return true;
                  }

                  if (var1.comp_4795() != 257 && var1.comp_4795() != 256 && var1.comp_4795() != 258) {
                     return var1.comp_4795() != 256;
                  }

                  this.focused = false;
               }
            } else {
               if (this.all || var3) {
                  this.set.accept("");
               } else if (!var2.isEmpty()) {
                  this.set.accept(var2.substring(0, var2.length() - 1));
               }

               this.all = false;
            }
         } else {
            class_310.method_1551().field_1774.method_1455(var2);
            if (var1.comp_4795() == 88) {
               this.set.accept("");
               this.all = false;
            }
         }

         Ui.save();
         return true;
      }

      @Override
      public boolean chr(class_11905 var1) {
         if (!this.focused) {
            return false;
         }

         String var2 = var1.method_74226();
         if (!var2.isEmpty() && !Character.isISOControl(var2.charAt(0))) {
            if (this.all) {
               this.set.accept("");
               this.all = false;
            }

            if (this.get.get().length() < 120) {
               this.set.accept(this.get.get() + var2);
            }

            Ui.save();
            return true;
         } else {
            return true;
         }
      }
   }

   public static class Toggle extends Ui.Row {
      private final BooleanSupplier get;
      private final Consumer<Boolean> set;
      private float knob = -1.0F;

      public Toggle(String var1, String var2, BooleanSupplier var3, Consumer<Boolean> var4) {
         super(var1, var2);
         this.get = var3;
         this.set = var4;
      }

      @Override
      public void render(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
         this.drawHover(var1, var2, var3, var4, var6, var8);
         boolean var9 = this.get.getAsBoolean();
         if (this.knob < 0.0F) {
            this.knob = var9 ? 1.0F : 0.0F;
         }

         this.knob = Anim.approach(this.knob, var9 ? 1.0F : 0.0F, 16.0F);
         float var10 = 24.0F;
         float var11 = 13.0F;
         float var12 = var2 + this.x + this.w - var10 - 2.0F;
         float var13 = var3 + this.y + (this.h - var11) / 2.0F;
         this.drawLabel(var1, var2, var3, var8, this.w - var10 - 14.0F);
         boolean var14 = ThemeRenderer.isTerminal();
         float var15 = var14 ? 2.5F : var11 / 2.0F;
         int var16 = Col.lerp(var14 ? -16114413 : -12962480, ThemeRenderer.getAccent(), this.knob);
         if (this.knob > 0.5F) {
            Gfx.glow(var1, var12, var13, var10, var11, var15, 3.0F, Col.alpha(ThemeRenderer.getAccent(), var8 * 0.35F * this.knob));
         }

         Gfx.round(var1, var12, var13, var10, var11, var15, Col.alpha(var16, var8));
         if (var14) {
            Gfx.roundOutline(
               var1, var12, var13, var10, var11, var15, 0.6F, Col.alpha(this.knob > 0.5F ? ThemeRenderer.getAccent() : ThemeRenderer.getBorder(), var8)
            );
         }

         float var17 = 1.0F + this.pressT * 0.25F;
         float var18 = var11 - 3.4F;
         float var19 = var18 * var17;
         float var20 = var12 + 1.7F + (var10 - 3.4F - var19) * Anim.easeInOut(this.knob);
         float var21 = var14 ? 1.8F : var18 / 2.0F;
         Gfx.shadow(var1, var20, var13 + 1.7F, var19, var18, var21, 1.5F, Col.alpha(-16777216, var8 * 0.4F));
         Gfx.round(var1, var20, var13 + 1.7F, var19, var18, var21, Col.alpha(var14 && this.knob > 0.5F ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary(), var8));
      }

      @Override
      public boolean click(double var1, double var3, float var5, float var6) {
         if (!this.hit(var1, var3, var5, var6)) {
            return false;
         }

         boolean var7 = !this.get.getAsBoolean();
         this.set.accept(var7);
         Ui.save();
         UiSounds.play(var7 ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.0F);
         this.ripple(var1, var3);
         return true;
      }
   }

   public abstract static class Widget {
      public float x;
      public float y;
      public float w;
      public float h;
      protected float hover;
      protected boolean wasHovered;

      public float layout(float var1, float var2, float var3) {
         this.x = var1;
         this.y = var2;
         this.w = var3;
         this.h = this.measure(var3);
         return this.h;
      }

      protected abstract float measure(float var1);

      public abstract void render(class_332 var1, float var2, float var3, double var4, double var6, float var8);

      protected boolean interactive() {
         return false;
      }

      protected void updateHover(boolean var1) {
         if (this.interactive() && var1 && !this.wasHovered) {
            UiSounds.play(UiSounds.HOVER, 1.2F);
         }

         this.wasHovered = var1;
         this.hover = Anim.approach(this.hover, var1 ? 1.0F : 0.0F, 14.0F);
      }

      public boolean click(double var1, double var3, float var5, float var6) {
         return false;
      }

      public void drag(double var1, double var3, float var5, float var6) {
      }

      public void release() {
      }

      public boolean key(class_11908 var1) {
         return false;
      }

      public boolean chr(class_11905 var1) {
         return false;
      }

      public boolean capturesKeys() {
         return false;
      }
   }
}
