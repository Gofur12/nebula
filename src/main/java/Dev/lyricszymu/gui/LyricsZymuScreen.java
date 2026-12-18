package Dev.lyricszymu.gui;

import Dev.lyricszymu.Keys;
import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class LyricsZymuScreen extends class_437 {
   private static final int SLATE_VOID = -16250353;
   private static final int SLATE_BEZEL_TOP = -99346139;
   private static final int SLATE_BEZEL_BOT = -100070382;
   private static final int SLATE_SCREEN_TOP = -183495392;
   private static final int SLATE_SCREEN_BOT = -183890667;
   private static final int GOLD = -2838729;
   private static final int GOLD_BRIGHT = -8333;
   private static final int GOLD_MUTED = -6520526;
   private static final int TEXT_PRIMARY = -658970;
   private static final int TEXT_MUTED = -5199466;
   private static final int SLATE_DARK_TEXT = -16052716;
   private static LyricsZymuScreen.Tab lastTab = LyricsZymuScreen.Tab.LYRICS;
   private LyricsZymuScreen.Tab tab = lastTab;
   private final List<Ui.Widget> widgets = new ArrayList<>();
   private float openT;
   private boolean closing;
   private final long openedAt = System.currentTimeMillis();
   private long closedAt = -1L;
   private float tabT = 1.0F;
   private float railY = -1.0F;
   private final float[] railHover = new float[LyricsZymuScreen.Tab.values().length];
   private float scroll;
   private float scrollTarget;
   private float contentH;
   private float barX;
   private float barY;
   private float barH;
   private float barMax;
   private float barHover;
   private boolean barDrag;
   private float barGrab;
   private float closeHover;
   private Ui.Widget dragging;
   private boolean rebuild = true;
   private boolean heroVisible;
   private float px;
   private float py;
   private float pw;
   private float ph;
   private float hx;
   private float hy;
   private float hw;
   private float hh;
   private float railW;
   private float contentX;
   private float contentY;
   private float contentW;
   private float contentHgt;
   private final class_437 parent;
   private float fit = 1.0F;
   private double lastMx;
   private double lastMy;
   private static final LyricsZymuScreen.Tab[] TABS = LyricsZymuScreen.Tab.values();
   private final float[] modeHover = new float[2];
   private float modePill = -1.0F;
   private final float[] modeBoxCache = new float[6];
   private final float[] themeBoxCache = new float[4];
   private float themeHover;
   private String[] cachedModeLabels;

   public LyricsZymuScreen() {
      this(null);
   }

   public LyricsZymuScreen(class_437 var1) {
      super(class_2561.method_43470("Nebula"));
      this.parent = var1;
   }

   public void rebuildSoon() {
      this.rebuild = true;
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 1.0F);
      this.rebuild = true;
   }

   public boolean method_25421() {
      return false;
   }

   private static float easeOutQuint(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1 * var1 * var1;
   }

   private void computeFit() {
      float var1 = Math.min(this.field_22789 / 820.0F, this.field_22790 / 436.0F);
      this.fit = Math.max(0.72F, Math.min(1.48F, var1 * 0.96F));
   }

   private void layout() {
      float var1 = this.field_22789 / this.fit;
      float var2 = this.field_22790 / this.fit;
      this.heroVisible = var1 >= 640.0F;
      this.hw = this.heroVisible ? Math.min(158.0F, var1 * 0.22F) : 0.0F;
      float var3 = this.heroVisible ? 16.0F : 0.0F;
      this.pw = Math.min(516.0F, var1 - 44.0F - this.hw - var3);
      this.ph = Math.min(344.0F, var2 - 44.0F);
      float var4 = this.hw + var3 + this.pw;
      this.hx = (var1 - var4) / 2.0F;
      this.px = this.hx + this.hw + var3;
      this.py = (var2 - this.ph) / 2.0F;
      this.hh = Math.min(this.ph, NowPlaying.height(this.hw));
      this.hy = this.py;
      this.railW = 0.0F;
      this.contentX = this.px + 20.0F;
      this.contentY = this.py + 48.0F;
      this.contentW = this.pw - 40.0F;
      this.contentHgt = this.ph - 48.0F - 48.0F;
   }

   private void build() {
      this.widgets.clear();
      this.widgets.addAll(Pages.build(this.tab, this, this.heroVisible));
      float var1 = 0.0F;

      for (Ui.Widget var3 : this.widgets) {
         var1 += var3.layout(0.0F, var1, this.contentW);
      }

      this.contentH = var1;
      this.rebuild = false;
   }

   private void switchTab(LyricsZymuScreen.Tab var1) {
      if (var1 != this.tab) {
         this.tab = var1;
         lastTab = var1;
         this.tabT = 0.0F;
         this.scrollTarget = 0.0F;
         this.scroll = 0.0F;
         this.rebuild = true;
         UiSounds.play(UiSounds.TAB, 0.95F + var1.ordinal() * 0.03F);
      }
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (this.parent != null || this.field_22787 == null || this.field_22787.field_1687 == null) {
         super.method_25420(var1, var2, var3, var4);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      String var5 = Ui.F;
      Ui.syncFont();
      if (!var5.equals(Ui.F)) {
         this.rebuild = true;
      }

      float var6 = this.fit;
      this.computeFit();
      if (Math.abs(var6 - this.fit) > 0.001F) {
         this.rebuild = true;
      }

      this.layout();
      if (this.rebuild) {
         this.build();
      }

      long var7 = System.currentTimeMillis();
      float var9 = (float)(var7 - this.openedAt) / 1000.0F;
      if (this.closing && this.closedAt < 0L) {
         this.closedAt = var7;
      }

      float var10 = this.closing ? 1.0F - Anim.easeOutCubic(Math.min(1.0F, (float)(var7 - this.closedAt) / 180.0F)) : 1.0F;
      this.openT = var10;
      if (this.closing && var10 < 0.02F) {
         if (this.parent != null && this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
         } else {
            super.method_25419();
         }
      } else {
         this.tabT = Anim.approach(this.tabT, 1.0F, 10.0F);
         float var11 = Anim.easeOutCubic(Math.min(1.0F, var9 / 0.28F)) * var10;
         float var12 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, (var9 - 0.03F) / 0.48F)));
         float var13 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, var9 / 0.46F)));
         float var14 = 1.0F - var10;
         boolean var15 = Gfx.isUltraPerf();
         if (var15) {
            Gfx.rect(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(ThemeRenderer.isTerminal() ? -587069948 : -1442379506, var11));
         } else if (ThemeRenderer.isLiquidGlass()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1174537743, var11), Col.alpha(1644233737, var11));
         } else if (ThemeRenderer.isTerminal()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-570292732, var11), Col.alpha(-335278840, var11));
         } else {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-1442379506, var11), Col.alpha(-670363881, var11));
         }

         float var16 = var15 ? 0.0F : (float)Math.sin(var7 / 1150.0) * 2.2F * var13;
         float var17 = var15 ? 0.0F : (float)Math.cos(var7 / 1850.0) * 0.9F * var13;
         float var18 = (1.0F - var13) * 62.0F + var14 * 38.0F + var16;
         float var19 = (0.86F + 0.14F * var13) * (1.0F - 0.08F * var14);
         var1.method_51448().pushMatrix();
         var1.method_51448().scale(this.fit, this.fit);
         float var20 = this.field_22789 / this.fit / 2.0F;
         float var21 = this.field_22790 / this.fit / 2.0F;
         var1.method_51448().translate(var20 + var17, var21 + var18);
         var1.method_51448().scale(var19, var19);
         var1.method_51448().translate(-var20, -var21);
         double var22 = var2 / this.fit;
         double var24 = var3 / this.fit;
         double var26 = (var22 - (var20 + var17)) / var19 + var20;
         double var28 = (var24 - (var21 + var18)) / var19 + var21;
         this.lastMx = var26;
         this.lastMy = var28;
         float var30 = Math.min(1.0F, var12 * 1.4F) * var10;
         float var31 = Math.min(1.0F, var13 * 1.5F) * var10;
         if (this.heroVisible) {
            float var32 = 0.94F + 0.06F * var12;
            var1.method_51448().pushMatrix();
            var1.method_51448().translate(this.hx + this.hw / 2.0F - (1.0F - var12) * 28.0F, this.hy + this.hh / 2.0F);
            var1.method_51448().scale(var32, var32);
            var1.method_51448().translate(-(this.hx + this.hw / 2.0F), -(this.hy + this.hh / 2.0F));
            NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var26, var28, var30);
            var1.method_51448().popMatrix();
         }

         var1.method_51448().pushMatrix();
         this.renderTabletAndPanel(var1, var26, var28, var31, var7);
         var1.method_51448().popMatrix();
         var1.method_51448().popMatrix();
      }
   }

   private void renderTabletAndPanel(class_332 var1, double var2, double var4, float var6, long var7) {
      float var12 = this.px - 11.0F;
      float var13 = this.py - 13.0F;
      float var14 = this.pw + 22.0F;
      float var15 = this.ph + 26.0F;
      float var16 = 18.0F;
      float var17 = 66.0F;
      float var18 = this.py + this.ph - var17 + 14.0F;
      boolean var19 = Gfx.isUltraPerf();
      UiTheme var20 = ThemeRenderer.getTheme();
      int var21 = var20.accentPrimary;
      int var22 = var20.accentSecondary;
      boolean var23 = var20 == UiTheme.TERMINAL;
      if (var23 && !var19) {
         Gfx.round(var1, var12 - 6.0F, var18, var16, var17, 3.0F, Col.alpha(-670889722, var6));
         Gfx.roundOutline(var1, var12 - 6.0F, var18, var16, var17, 3.0F, 0.75F, Col.alpha(var20.borderNormal, var6 * 0.8F));
         Gfx.rect(var1, var12 - 3.0F, var18 + 12.0F, 2.0F, 38.0F, Col.alpha(var21, var6 * 0.85F));
         Gfx.round(var1, var12 + var14 - var16 + 6.0F, var18, var16, var17, 3.0F, Col.alpha(-670889722, var6));
         Gfx.roundOutline(var1, var12 + var14 - var16 + 6.0F, var18, var16, var17, 3.0F, 0.75F, Col.alpha(var20.borderNormal, var6 * 0.8F));
         Gfx.rect(var1, var12 + var14 + 1.0F, var18 + 12.0F, 2.0F, 38.0F, Col.alpha(var22, var6 * 0.85F));
         Gfx.roundGradient(var1, var12, var13, var14, var15, 4.5F, Col.alpha(-704510204, var6), Col.alpha(-368899578, var6));
         Gfx.roundOutline(var1, var12, var13, var14, var15, 4.5F, 0.9F, Col.alpha(var20.borderNormal, var6 * 0.8F));
         Gfx.round(var1, var12 + 14.0F, var13 + 4.5F, 3.2F, 3.2F, 1.0F, Col.alpha(-41130, var6 * 0.88F));
         Gfx.round(var1, var12 + 20.0F, var13 + 4.5F, 3.2F, 3.2F, 1.0F, Col.alpha(-17106, var6 * 0.88F));
         Gfx.round(var1, var12 + 26.0F, var13 + 4.5F, 3.2F, 3.2F, 1.0F, Col.alpha(var21, var6 * 0.95F));
         float var56 = 0.55F + 0.45F * (float)Math.sin(var7 / 420.0);
         Gfx.gradientH(
            var1, var12 + var14 / 2.0F - 48.0F, var13 + 5.5F, 96.0F, 1.4F, Col.alpha(var21, var6 * var56 * 0.75F), Col.alpha(var22, var6 * var56 * 0.75F)
         );
         Gfx.rect(var1, var12 + var14 / 2.0F - 40.0F, var13 + var15 - 5.5F, 80.0F, 1.5F, Col.alpha(var22, var6 * 0.65F));
      } else if (!var19 && !var20.isFlat && var20 != UiTheme.LIQUID_GLASS) {
         Gfx.shadow(var1, var12 - 8.0F, var18, var16, var17, 9.0F, 8.0F, Col.alpha(-16777216, var6 * 0.45F));
         Gfx.roundGradient(var1, var12 - 7.0F, var18, var16, var17, 8.0F, Col.alpha(var20.cardBg, var6), Col.alpha(var20.panelBgBottom, var6));
         Gfx.roundOutline(var1, var12 - 7.0F, var18, var16, var17, 8.0F, 0.9F, Col.alpha(var20.borderNormal, var6 * 0.7F));
         Gfx.round(var1, var12 - 3.0F, var18 + 14.0F, 3.0F, 34.0F, 1.5F, Col.alpha(var21, var6 * 0.75F));
         Gfx.shadow(var1, var12 + var14 - var16 + 8.0F, var18, var16, var17, 9.0F, 8.0F, Col.alpha(-16777216, var6 * 0.45F));
         Gfx.roundGradient(var1, var12 + var14 - var16 + 7.0F, var18, var16, var17, 8.0F, Col.alpha(var20.cardBg, var6), Col.alpha(var20.panelBgBottom, var6));
         Gfx.roundOutline(var1, var12 + var14 - var16 + 7.0F, var18, var16, var17, 8.0F, 0.9F, Col.alpha(var20.borderNormal, var6 * 0.7F));
         Gfx.round(var1, var12 + var14, var18 + 14.0F, 3.0F, 34.0F, 1.5F, Col.alpha(var21, var6 * 0.75F));
         Gfx.roundGradient(var1, var12, var13, var14, var15, 20.0F, Col.alpha(var20.panelBg, var6 * 0.85F), Col.alpha(var20.panelBgBottom, var6 * 0.92F));
         Gfx.roundOutline(var1, var12, var13, var14, var15, 20.0F, 1.2F, Col.alpha(var20.borderNormal, var6 * 0.85F));
         Gfx.round(var1, var12 + var14 / 2.0F - 28.0F, var13 + 4.0F, 56.0F, 4.5F, 2.2F, Col.alpha(var20.cardBg, var6));
         float var24 = 0.55F + 0.45F * (float)Math.sin(var7 / 420.0);
         Gfx.circle(var1, var12 + var14 / 2.0F, var13 + 6.25F, 1.7F, Col.alpha(var21, var6 * var24));
         Gfx.round(var1, var12 + var14 / 2.0F - 36.0F, var13 + var15 - 6.5F, 72.0F, 2.5F, 1.25F, Col.alpha(var22, var6 * 0.7F));
      }

      ThemeRenderer.drawPanel(var1, this.px, this.py, this.pw, this.ph, var23 ? 3.5F : 14.0F, var6);
      LyricsZymuScreen.Tab[] var57 = TABS;
      float var25 = Math.min(31.0F, (this.pw - 28.0F) / var57.length);
      float var27 = this.px + (this.pw - var25 * var57.length) / 2.0F;
      float var28 = var27 + this.tab.ordinal() * var25;
      float var50 = this.py + this.ph - 39.0F;
      if (this.railY < 0.0F) this.railY = var28;
      this.railY = Anim.approach(this.railY, var28, 14.0F);
      if (var23) {
         Gfx.round(var1, this.px + 9.5F, this.py + 9.5F, 4.5F, 4.5F, 1.0F, Col.alpha(var21, var6));
         Gfx.text(var1, ">NEBULA", Ui.FB, this.px + 16.5F, this.py + 8.5F, 7.8F, Col.alpha(var21, var6));
      } else {
         Gfx.circle(var1, this.px + 13.0F, this.py + 12.0F, 3.0F, Col.alpha(var21, var6));
         Gfx.text(var1, "NEBULA", Ui.FB, this.px + 19.0F, this.py + 8.5F, 8.2F, Col.alpha(var21, var6));
      }
      boolean var29 = var20 == UiTheme.LIQUID_GLASS;
      int var30 = ThemeRenderer.getDividerColor();
      Gfx.rect(var1, this.px + 12.0F, var50 - 5.0F, this.pw - 24.0F, 0.6F, Col.alpha(var30, var6));
      float var31 = var27;
      float var32 = var25;
      if (var29) ThemeRenderer.drawPill(var1, this.railY + 1.5F, var50 + 1.5F, var32 - 3.0F, 29.0F, 9.0F, true, false, var6);
      else if (var23) {
         ThemeRenderer.drawPill(var1, this.railY + 1.5F, var50 + 1.5F, var32 - 3.0F, 29.0F, 2.5F, true, false, var6);
         Gfx.rect(var1, this.railY + 3.0F, var50 + 3.0F, var32 - 6.0F, 2.2F, Col.alpha(var22, var6));
      } else {
         Gfx.glow(var1, this.railY + 1.5F, var50 + 1.5F, var32 - 3.0F, 29.0F, 8.0F, 4.0F, Col.alpha(var21, var6 * 0.35F));
         Gfx.roundGradient(var1, this.railY + 1.5F, var50 + 1.5F, var32 - 3.0F, 29.0F, 8.0F, Col.alpha(var22, var6), Col.alpha(var21, var6));
      }
      for (int var33 = 0; var33 < var57.length; var33++) {
         LyricsZymuScreen.Tab var34 = var57[var33];
         float var11 = var27 + var33 * var25;
         boolean var35 = Ui.inside(var2, var4, var11 + 1.5F, var50 + 1.5F, var25 - 3.0F, 29.0F);
         if (var35 && this.railHover[var33] < 0.05F && var34 != this.tab) UiSounds.play(UiSounds.HOVER, 1.3F);
         this.railHover[var33] = Anim.approach(this.railHover[var33], var35 ? 1.0F : 0.0F, 14.0F);
         float var10 = 1.0F - Math.min(1.0F, Math.abs(this.railY - var11) / var25);
         if (this.railHover[var33] > 0.01F && var34 != this.tab)
            Gfx.round(var1, var11 + 1.5F, var50 + 1.5F, var25 - 3.0F, 29.0F, var23 ? 2.5F : 8.0F,
               Col.alpha(var29 ? 654311423 : (var23 ? 639827848 : 450146103), var6 * this.railHover[var33]));
         int var36 = ThemeRenderer.getOnAccentText();
         int var9 = Col.lerp(Col.lerp(var20.textMuted, var20.textPrimary, this.railHover[var33]), var36, var10);
         float var37 = this.railHover[var33] * -0.6F;
         Icons.draw(var1, var34.icon, var11 + var25 / 2.0F, var50 + 10.0F + var37, 9.0F, Col.alpha(var9, var6));
         Gfx.textCentered(var1, Gfx.ellipsize(var34.title(), Ui.FB, 5.6F, var25 - 4.0F), Ui.FB,
            var11 + var25 / 2.0F, var50 + 19.0F + var37, 5.6F, Col.alpha(var9, var6));
      }

      float var58 = var6 * Anim.easeOutCubic(this.tabT);
      float var59 = (1.0F - Anim.easeOutCubic(this.tabT)) * 8.0F;
      Gfx.text(var1, this.tab.title(), Ui.FB, this.contentX + 2.0F + var59, this.py + 12.0F, 14.0F, Col.alpha(var20.textPrimary, var58));
      float var60 = this.contentX + 2.0F + var59;
      float var61 = this.py + 29.5F;
      String var62 = var23 ? "> NEBULA" : "NEBULA";
      Gfx.text(var1, var62, Ui.FB, var60, var61, 6.5F, Col.alpha(var21, var58));
      float var55 = Gfx.textWidth(var62, Ui.FB, 6.5F);
      String var38 = "EARLY ACCESS";
      float var39 = Gfx.textWidth(var38, Ui.FB, 5.2F);
      float var40 = var60 + var55 + 4.5F;
      float var41 = var61 - 1.4F;
      float var42 = var39 + 7.0F;
      float var43 = 9.0F;
      Gfx.round(var1, var40, var41, var42, var43, var23 ? 2.0F : 3.0F, Col.alpha(Col.lerp(var20.cardBg, var21, 0.22F), var58 * 0.92F));
      Gfx.roundOutline(var1, var40, var41, var42, var43, var23 ? 2.0F : 3.0F, 0.6F, Col.alpha(var21, var58 * 0.85F));
      Gfx.text(var1, var38, Ui.FB, var40 + 3.5F, var41 + 1.9F, 5.2F, Col.alpha(var21, var58));
      Gfx.text(var1, "  \u2022  " + this.tab.subtitle(), Ui.F, var40 + var42, var61, 6.5F, Col.alpha(var20.textMuted, var58));
      Gfx.rect(var1, this.contentX, this.py + 42.0F, this.contentW, 0.6F, Col.alpha(var30, var6));
      float var44 = 8.5F;
      float var54 = this.px + this.pw - 18.0F;
      float var45 = this.py + 18.0F;
      boolean var53 = Ui.inside(var2, var4, var54 - var44, var45 - var44, var44 * 2.0F, var44 * 2.0F);
      this.closeHover = Anim.approach(this.closeHover, var53 ? 1.0F : 0.0F, 14.0F);
      int var46 = var29 ? 1107825188 : (var23 ? ThemeRenderer.getSurfaceBg() : -15065043);
      if (var23) {
         float var47 = var44 + this.closeHover * 0.8F;
         Gfx.round(var1, var54 - var47, var45 - var47, var47 * 2.0F, var47 * 2.0F, 2.5F, Col.alpha(Col.lerp(var46, -293988060, this.closeHover * 0.9F), var6));
         Gfx.roundOutline(
            var1, var54 - var47, var45 - var47, var47 * 2.0F, var47 * 2.0F, 2.5F, 0.8F, Col.alpha(Col.lerp(var21, -45715, this.closeHover), var6 * 0.85F)
         );
      } else {
         Gfx.circle(var1, var54, var45, var44 + this.closeHover * 1.2F, Col.alpha(Col.lerp(var46, -4705742, this.closeHover * 0.85F), var6));
         if (var29) {
            Gfx.roundOutlineSpecular(
               var1,
               var54 - var44,
               var45 - var44,
               var44 * 2.0F,
               var44 * 2.0F,
               var44,
               0.8F,
               Col.alpha(-587202561, var6),
               Col.alpha(2025514749, var6),
               Col.alpha(419430399, var6),
               0
            );
         } else {
            Gfx.roundOutline(var1, var54 - var44, var45 - var44, var44 * 2.0F, var44 * 2.0F, var44, 0.8F, Col.alpha(var21, var6 * 0.6F));
         }
      }

      var1.method_51448().pushMatrix();
      var1.method_51448().translate(var54, var45);
      var1.method_51448().rotate(this.closeHover * (float) Math.PI / 2.0F);
      Icons.draw(var1, "close", 0.0F, 0.0F, 8.0F, Col.alpha(var20.textPrimary, var6));
      var1.method_51448().popMatrix();
      this.drawModeSwitch(var1, var2, var4, var6);
      this.drawThemeSwitch(var1, var2, var4, var6);
      float var63 = Math.max(0.0F, this.contentH - this.contentHgt);
      this.scrollTarget = Math.max(0.0F, Math.min(var63, this.scrollTarget));
      this.scroll = Anim.approach(this.scroll, this.scrollTarget, 16.0F);
      var1.method_44379(
         (int)this.contentX - 10, (int)this.contentY, (int)Math.ceil(this.contentX + this.contentW + 10.0F), (int)Math.ceil(this.contentY + this.contentHgt)
      );
      Ui.setClipBounds(this.contentY, this.contentY + this.contentHgt);
      float var48 = this.contentX;
      float var49 = this.contentY - this.scroll + var59 * 1.4F;

      for (Ui.Widget var51 : this.widgets) {
         if (!(var49 + var51.y + var51.h < this.contentY - 20.0F) && !(var49 + var51.y > this.contentY + this.contentHgt + 20.0F)) {
            boolean var52 = var4 >= this.contentY && var4 <= this.contentY + this.contentHgt;
            var51.render(var1, var48, var49, var52 ? var2 : -9999.0, var52 ? var4 : -9999.0, var58);
         }
      }

      Ui.clearClipBounds();
      var1.method_44380();
      if (!var29) {
         int var64 = var23 ? var20.panelBg : -183495392;
         int var66 = var23 ? var20.panelBgBottom : -183890667;
         if (this.scroll > 1.0F) {
            Gfx.gradientV(var1, this.contentX - 10.0F, this.contentY, this.contentW + 20.0F, 10.0F, Col.alpha(var64, var6), Col.alpha(var64, 0.0F));
         }

         if (this.scroll < var63 - 1.0F) {
            Gfx.gradientV(
               var1,
               this.contentX - 10.0F,
               this.contentY + this.contentHgt - 10.0F,
               this.contentW + 20.0F,
               10.0F,
               Col.alpha(var66, 0.0F),
               Col.alpha(var66, var6)
            );
         }
      }

      this.barMax = var63;
      if (var63 > 0.0F) {
         this.barH = Math.max(18.0F, this.contentHgt * this.contentHgt / this.contentH);
         this.barY = this.contentY + (this.contentHgt - this.barH) * (this.scroll / var63);
         this.barX = this.px + this.pw - 6.5F;
         boolean var65 = this.barDrag || Ui.inside(var2, var4, this.barX - 6.0F, this.barY, 12.0F, this.barH);
         this.barHover = Anim.approach(this.barHover, var65 ? 1.0F : 0.0F, 14.0F);
         float var67 = 2.5F + this.barHover * 1.5F;
         int var68 = var23 ? Col.lerp(1998782344, -14483576, this.barHover) : Col.lerp(1440001847, -8333, this.barHover);
         Gfx.round(var1, this.barX + 1.25F - var67 / 2.0F, this.barY, var67, this.barH, var23 ? 1.0F : var67 / 2.0F, Col.alpha(var68, var6));
      }

      Gfx.text(var1, "Nebula v1.2", Ui.F, this.px + 10.0F, this.py + this.ph - 10.5F, 5.6F, Col.alpha(var20.textMuted, var6));
      Gfx.text(var1, "UI THEME: " + var20.displayName.toUpperCase(), Ui.FB, this.contentX + 2.0F, this.py + this.ph - 10.5F, 5.4F, Col.alpha(var21, var6));
   }

   private float[] modeBox() {
      float var1 = 14.0F;
      String[] var2 = this.getModeLabels();
      float var3 = Gfx.textWidth(var2[0], Ui.FB, 6.4F) + 14.0F;
      float var4 = Gfx.textWidth(var2[1], Ui.FB, 6.4F) + 14.0F;
      float var5 = var3 + var4;
      float var6 = this.px + this.pw - 36.0F - var5;
      float var7 = this.py + 11.0F;
      this.modeBoxCache[0] = var6;
      this.modeBoxCache[1] = var7;
      this.modeBoxCache[2] = var5;
      this.modeBoxCache[3] = var1;
      this.modeBoxCache[4] = var3;
      this.modeBoxCache[5] = var4;
      return this.modeBoxCache;
   }

   private String[] getModeLabels() {
      if (this.cachedModeLabels == null) {
         this.cachedModeLabels = new String[]{Ui.tr("lyricszymu.ui.menu.normal"), Ui.tr("lyricszymu.ui.menu.world")};
      }

      return this.cachedModeLabels;
   }

   private void drawModeSwitch(class_332 var1, double var2, double var4, float var6) {
      float[] var7 = this.modeBox();
      int var8 = Core.cfg().menuMode == 1 ? 1 : 0;
      boolean var9 = ThemeRenderer.isLiquidGlass();
      boolean var10 = ThemeRenderer.isTerminal();
      float var11 = var10 ? 2.5F : var7[3] / 2.0F;
      if (!var9 && !var10) {
         Gfx.round(var1, var7[0], var7[1], var7[2], var7[3], var11, Col.alpha(-15065043, var6));
         Gfx.roundOutline(var1, var7[0], var7[1], var7[2], var7[3], var11, 0.6F, Col.alpha(1725214519, var6));
      } else {
         ThemeRenderer.drawPill(var1, var7[0], var7[1], var7[2], var7[3], var11, false, false, var6);
      }

      float var12 = var8 == 0 ? var7[0] : var7[0] + var7[4];
      if (this.modePill < 0.0F) {
         this.modePill = var12;
      }

      this.modePill = Anim.approach(this.modePill, var12, 16.0F);
      float var13 = var8 == 0 ? var7[4] : var7[5];
      float var14 = var10 ? 2.0F : (var7[3] - 2.0F) / 2.0F;
      if (!var9 && !var10) {
         Gfx.roundGradient(
            var1,
            this.modePill + 1.0F,
            var7[1] + 1.0F,
            var13 - 2.0F,
            var7[3] - 2.0F,
            var14,
            Col.alpha(ThemeRenderer.getAccent(), var6),
            Col.alpha(ThemeRenderer.getAccentSecondary(), var6)
         );
      } else {
         ThemeRenderer.drawPill(var1, this.modePill + 1.0F, var7[1] + 1.0F, var13 - 2.0F, var7[3] - 2.0F, var14, true, false, var6);
      }

      String[] var15 = this.getModeLabels();
      float var16 = var7[0];

      for (int var17 = 0; var17 < 2; var17++) {
         boolean var18 = Ui.inside(var2, var4, var16, var7[1], var7[4 + var17], var7[3]);
         this.modeHover[var17] = Anim.approach(this.modeHover[var17], var18 ? 1.0F : 0.0F, 14.0F);
         int var19 = var17 == var8
            ? ThemeRenderer.getPillText(true)
            : Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), this.modeHover[var17]);
         Gfx.textCentered(var1, var15[var17], Ui.FB, var16 + var7[4 + var17] / 2.0F, var7[1] + 3.6F, 6.4F, Col.alpha(var19, var6));
         var16 += var7[4 + var17];
      }
   }

   private float[] themeBox() {
      float[] var1 = this.modeBox();
      UiTheme var2 = ThemeRenderer.getTheme();
      float var3 = Gfx.textWidth(var2.displayName, Ui.FB, 6.0F) + 23.0F;
      float var4 = 14.0F;
      float var5 = var1[0] - var3 - 6.0F;
      float var6 = this.py + 11.0F;
      this.themeBoxCache[0] = var5;
      this.themeBoxCache[1] = var6;
      this.themeBoxCache[2] = var3;
      this.themeBoxCache[3] = var4;
      return this.themeBoxCache;
   }

   private void drawThemeSwitch(class_332 var1, double var2, double var4, float var6) {
      float[] var7 = this.themeBox();
      boolean var8 = Ui.inside(var2, var4, var7[0], var7[1], var7[2], var7[3]);
      this.themeHover = Anim.approach(this.themeHover, var8 ? 1.0F : 0.0F, 14.0F);
      ThemeRenderer.drawThemeBadge(var1, var7[0], var7[1], var7[2], var7[3], var8, var6);
   }

   private boolean clickThemeSwitch(double var1, double var3) {
      float[] var6 = this.themeBox();
      if (!Ui.inside(var1, var3, var6[0], var6[1], var6[2], var6[3])) {
         return false;
      }

      ConfigManager.get().uiTheme = ThemeRenderer.getTheme().next();
      ConfigManager.save();
      UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
      this.rebuild = true;
      return true;
   }

   private boolean clickModeSwitch(double var1, double var3) {
      float[] var5 = this.modeBox();
      if (!Ui.inside(var1, var3, var5[0], var5[1], var5[2], var5[3])) {
         return false;
      }

      int var6 = var1 < var5[0] + var5[4] ? 0 : 1;
      Core.cfg().menuMode = var6;
      Core.saveConfig();
      UiSounds.play(UiSounds.CLICK);
      this.rebuild = true;
      return true;
   }

   private float ox() {
      return this.contentX;
   }

   private float oy() {
      return this.contentY - this.scroll;
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      if (this.closing) {
         return true;
      }

      double var3 = this.lastMx;
      double var5 = this.lastMy;
      if (var1.method_74245() != 0) {
         return super.method_25402(var1, var2);
      }

      if (Ui.inside(var3, var5, this.px + this.pw - 27.0F, this.py + 9.0F, 18.0F, 18.0F)) {
         this.method_25419();
         return true;
      }

      if (this.clickThemeSwitch(var3, var5) || this.clickModeSwitch(var3, var5)) {
         return true;
      }

      if (this.heroVisible && Ui.inside(var3, var5, this.hx, this.hy, this.hw, this.hh)) {
         if (!NowPlaying.pressBar(var3, var5)) {
            NowPlaying.click(var3, var5);
         }

         return true;
      } else {
         LyricsZymuScreen.Tab[] var7 = TABS;
         float var8 = Math.min(31.0F, (this.pw - 28.0F) / var7.length);
         float var9 = this.px + (this.pw - var8 * var7.length) / 2.0F;
         float var10 = this.py + this.ph - 39.0F;
         for (int var11 = 0; var11 < var7.length; var11++) {
            if (Ui.inside(var3, var5, var9 + var11 * var8 + 1.5F, var10 + 1.5F, var8 - 3.0F, 29.0F)) {
               this.switchTab(var7[var11]);
               return true;
            }
         }

         if (this.barMax > 0.0F && Ui.inside(var3, var5, this.barX - 6.0F, this.barY, 12.0F, this.barH)) {
            this.barGrab = (float)(var5 - this.barY);
            this.barDrag = true;
            return true;
         }

         if (Ui.inside(var3, var5, this.contentX - 10.0F, this.contentY, this.contentW + 20.0F, this.contentHgt)) {
            for (Ui.Widget var11 : this.widgets) {
               if (var11.click(var3, var5, this.ox(), this.oy())) {
                  this.dragging = var11;
                  return true;
               }
            }
         }

         return super.method_25402(var1, var2);
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.barDrag) {
         this.dragBar(this.lastMy);
         return true;
      }

      if (NowPlaying.dragging()) {
         NowPlaying.dragBar(this.lastMx);
         return true;
      }

      if (this.dragging != null) {
         this.dragging.drag(this.lastMx, this.lastMy, this.ox(), this.oy());
      }

      return true;
   }

   public void method_16014(double var1, double var3) {
      if (this.barDrag) {
         this.dragBar(this.lastMy);
      } else {
         if (NowPlaying.dragging()) {
            NowPlaying.dragBar(this.lastMx);
         }

         if (this.dragging != null) {
            this.dragging.drag(this.lastMx, this.lastMy, this.ox(), this.oy());
         }
      }
   }

   public boolean method_25406(class_11909 var1) {
      this.barDrag = false;
      NowPlaying.releaseBar();
      if (this.dragging != null) {
         this.dragging.release();
         this.dragging = null;
      }

      return true;
   }

   private void dragBar(double var1) {
      float var3 = this.contentHgt - this.barH;
      if (!(var3 <= 0.0F)) {
         float var4 = (float)Math.max(0.0, Math.min(1.0, (var1 - this.barGrab - this.contentY) / var3));
         this.scroll = this.scrollTarget = var4 * this.barMax;
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      this.scrollTarget -= (float)var7 * 28.0F;
      return true;
   }

   private boolean anyCapturing() {
      for (Ui.Widget var2 : this.widgets) {
         if (var2.capturesKeys()) {
            return true;
         }
      }

      return false;
   }

   public boolean method_25404(class_11908 var1) {
      for (Ui.Widget var3 : this.widgets) {
         if (var3.capturesKeys() && var3.key(var1)) {
            return true;
         }
      }

      if (!this.anyCapturing() && Keys.openMenu != null && Keys.openMenu.method_1417(var1)) {
         this.method_25419();
         return true;
      }

      if (var1.comp_4795() == 256) {
         this.method_25419();
         return true;
      }

      if (var1.comp_4795() != 264 && var1.comp_4795() != 265) {
         return super.method_25404(var1);
      }

      int var4 = var1.comp_4795() == 264 ? 1 : -1;
      LyricsZymuScreen.Tab[] var5 = TABS;
      this.switchTab(var5[(this.tab.ordinal() + var4 + var5.length) % var5.length]);
      return true;
   }

   public boolean method_25400(class_11905 var1) {
      for (Ui.Widget var3 : this.widgets) {
         if (var3.chr(var1)) {
            return true;
         }
      }

      return super.method_25400(var1);
   }

   public void method_25419() {
      if (!this.closing) {
         this.closing = true;
         ConfigManager.save();
         UiSounds.play(UiSounds.CLOSE, 1.0F);
      }
   }

   public boolean method_25422() {
      return false;
   }

   public enum Tab {
      NOW("now", "music"),
      PRESETS("presets", "themes"),
      LYRICS("lyrics", "lyrics"),
      STYLE("style", "style"),
      DISPLAY("display", "display"),
      PERF("perf", "perf"),
      EXTRA("extra", "move"),
      KEYS("keys", "keys"),
      SAVED("saved", "saved");

      final String id;
      final String icon;
      private String cachedTitle;
      private String cachedSubtitle;

      Tab(String nullxx, String nullxxx) {
         this.id = nullxx;
         this.icon = nullxxx;
      }

      String title() {
         if (this.cachedTitle == null) {
            this.cachedTitle = Ui.tr("lyricszymu.tab." + this.id);
         }

         return this.cachedTitle;
      }

      String subtitle() {
         if (this.cachedSubtitle == null) {
            this.cachedSubtitle = Ui.tr("lyricszymu.tab." + this.id + ".desc");
         }

         return this.cachedSubtitle;
      }
   }
}
