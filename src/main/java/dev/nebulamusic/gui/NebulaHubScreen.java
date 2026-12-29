package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Keys;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.render.Fonts;
import dev.nebulamusicmusic.render.NebulaBadge;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class NebulaHubScreen extends class_437 {
   private static final int SLATE_SCREEN_TOP = -183495392;
   private static final int SLATE_SCREEN_BOT = -183890667;
   private static final float MORPH_OPEN_MS = 240.0F;
   private static final float MORPH_CLOSE_MS = 220.0F;
   private static NebulaHubScreen.Tab lastTab = NebulaHubScreen.Tab.LYRICS;
   private NebulaHubScreen.Tab tab = lastTab;
   private final List<Ui.Widget> widgets = new ArrayList<>();
   private float openT;
   private boolean closing;
   private final long openedAt = System.currentTimeMillis();
   private long closedAt = -1L;
   private float tabT = 1.0F;
   private float railY = -1.0F;
   private final float[] railHover = new float[NebulaHubScreen.Tab.values().length];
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
   private static final NebulaHubScreen.Tab[] TABS = NebulaHubScreen.Tab.values();
   private final float[] modeHover = new float[2];
   private float modePill = -1.0F;
   private final float[] modeBoxCache = new float[6];
   private final float[] themeBoxCache = new float[4];
   private float themeHover;
   private String[] cachedModeLabels;
   private final float[] morphAnchor = new float[5];
   private String cachedHeroHeaderWStr;
   /* Halaman awal (kotak kategori) dan halaman kategori (rail + preview lirik). */
   private static final float RAIL_W = 50.0F;
   private boolean home = true;
   private long homeSince = System.currentTimeMillis();
   private final float[] tileHover = new float[5];
   private final float[] tileBox = new float[4];
   private final float[] zoomFrom = new float[4];
   private float zoomT = 1.0F;
   private float railIn;
   private float backHover;
   private float previewH = -1.0F;
   private String previewLine = "";
   private float lineT = 1.0F;

   public NebulaHubScreen() {
      this(null);
   }

   public NebulaHubScreen(class_437 var1) {
      super(class_2561.method_43470("Nebula Hub"));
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

   private static float easeMorph(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      float var2 = 1.0F - var1;
      return 1.0F - var2 * var2 * var2;
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private void computeFit() {
      float var1 = Math.min(this.field_22789 / 820.0F, this.field_22790 / 436.0F);
      this.fit = Math.max(0.7F, Math.min(1.48F, var1 * 0.96F));
   }

   private void layout() {
      float var1 = this.field_22789 / this.fit;
      float var2 = this.field_22790 / this.fit;
      this.heroVisible = var1 >= 630.0F;
      this.hw = this.heroVisible ? Math.min(160.0F, var1 * 0.22F) : 0.0F;
      float var3 = this.heroVisible ? 12.0F : 0.0F;
      this.pw = Math.min(532.0F, var1 - 40.0F - this.hw - var3);
      this.ph = Math.min(364.0F, var2 - 36.0F);
      float var4 = this.hw + var3 + this.pw;
      this.hx = (var1 - var4) * 0.5F;
      this.px = this.hx + this.hw + var3;
      this.py = (var2 - this.ph) * 0.5F;
      this.hh = Math.min(this.ph, NowPlaying.height(this.hw));
      this.hy = this.py + (this.ph - this.hh) * 0.5F;
      boolean wantsPreview = this.tab == NebulaHubScreen.Tab.LYRICS || this.tab == NebulaHubScreen.Tab.STYLE;
      float target = !wantsPreview || this.ph < 230.0F ? 0.0F : (this.ph >= 300.0F ? 62.0F : 46.0F);
      this.previewH = this.previewH < 0.0F ? target : Anim.approach(this.previewH, target, 12.0F);
      this.railW = RAIL_W;
      this.contentX = this.px + 10.0F + RAIL_W + 10.0F;
      this.contentY = this.py + 48.0F + (this.previewH > 1.0F ? this.previewH + 6.0F : 0.0F);
      this.contentW = this.pw - RAIL_W - 34.0F;
      this.contentHgt = this.py + this.ph - 10.0F - this.contentY;
   }

   private void build() {
      this.widgets.clear();
      this.widgets.addAll(Pages.build(this.tab, this, this.heroVisible));
      boolean twoColumns = this.contentW >= 390.0F
         && (this.tab == NebulaHubScreen.Tab.LYRICS || this.tab == NebulaHubScreen.Tab.STYLE || this.tab == NebulaHubScreen.Tab.EXTRA);
      if (!twoColumns) {
         float y = 0.0F;

         for (Ui.Widget widget : this.widgets) {
            y += widget.layout(0.0F, y, this.contentW);
         }

         this.contentH = y;
      } else {
         // Tiap judul bagian beserta isinya tetap satu kelompok, ditaruh di kolom yang lebih pendek.
         float columnW = (this.contentW - 8.0F) / 2.0F;
         float[] heights = new float[2];
         int i = 0;

         while (i < this.widgets.size()) {
            int column = heights[1] < heights[0] ? 1 : 0;

            do {
               Ui.Widget widget = this.widgets.get(i++);
               heights[column] += widget.layout(column * (columnW + 8.0F), heights[column], columnW);
            } while (i < this.widgets.size() && !(this.widgets.get(i) instanceof Ui.Section) && !(this.widgets.get(i) instanceof Ui.Spacer));
         }

         this.contentH = Math.max(heights[0], heights[1]);
      }

      this.rebuild = false;
   }

   public void openTab(NebulaHubScreen.Tab var1) {
      if (var1 != null) {
         this.home = false;
         this.switchTab(var1);
      }
   }

   /** Dipakai saat kembali dari layar lain (mis. editor HUD): langsung ke kategori terakhir. */
   NebulaHubScreen resume() {
      this.home = false;
      return this;
   }

   private void openCategory(int index) {
      this.tileRect(index, this.zoomFrom);
      this.zoomT = 0.0F;
      this.home = false;
      this.railIn = 0.0F;
      this.railY = -1.0F;
      this.previewH = -1.0F;
      this.tab = TABS[index];
      lastTab = this.tab;
      this.tabT = 0.0F;
      this.scroll = this.scrollTarget = 0.0F;
      this.rebuild = true;
      UiSounds.play(UiSounds.TAB, 0.95F + index * 0.03F);
   }

   private void goHome() {
      this.home = true;
      this.homeSince = System.currentTimeMillis();
      this.barDrag = false;
      this.barMax = 0.0F;
      this.dragging = null;
      this.rebuild = true;
      UiSounds.play(UiSounds.TAB, 0.85F);
   }

   private void tileRect(int index, float[] out) {
      float x = this.px + 14.0F;
      float y = this.py + 50.0F;
      float w = this.pw - 28.0F;
      float h = this.ph - 62.0F;
      float gap = 8.0F;
      if (w >= 340.0F) {
         boolean top = index < 3;
         int cols = top ? 3 : 2;
         int col = top ? index : index - 3;
         out[2] = (w - gap * (cols - 1)) / cols;
         out[3] = (h - gap) / 2.0F;
         out[0] = x + col * (out[2] + gap);
         out[1] = y + (top ? 0.0F : out[3] + gap);
      } else {
         out[2] = index == 4 ? w : (w - gap) / 2.0F;
         out[3] = (h - gap * 2.0F) / 3.0F;
         out[0] = x + (index % 2) * (out[2] + gap);
         out[1] = y + (index / 2) * (out[3] + gap);
      }
   }

   private void switchTab(NebulaHubScreen.Tab var1) {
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
      boolean noWorld = this.field_22787 == null || this.field_22787.field_1687 == null;
      if (noWorld || (this.parent != null && !ThemeRenderer.usesClientSkin())) {
         super.method_25420(var1, var2, var3, var4);
      }
   }

   private void renderBackdrop(class_332 var1, float var2, boolean var3) {
      if (ThemeRenderer.drawClientBackdrop(var1, this.field_22789, this.field_22790)) return;
      boolean var4 = NebulaTitleScreenRenderer.isAmbientMusicActive();
      boolean var5 = this.field_22787 != null && this.field_22787.field_1687 != null;
      if (var4) {
         float var6 = var5 ? var2 * 0.72F : var2;
         AmbientMusicBackground.render(var1, this.field_22789, this.field_22790, var6);
      } else if (var3) {
         Gfx.rect(
            var1,
            0.0F,
            0.0F,
            this.field_22789,
            this.field_22790,
            Col.alpha(ThemeRenderer.isTerminal() ? -587069948 : (ThemeRenderer.isFrostedCyan() ? -1878520552 : -1442379506), var2 * (var5 ? 0.85F : 1.0F))
         );
      } else if (ThemeRenderer.isFrostedCyan()) {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1342573076, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()), Col.alpha(1879707936, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()));
      } else if (ThemeRenderer.isGlassTheme()) {
         int var9 = 0xFF000000 | ThemeRenderer.getReGlassTintRgb();
         float var7 = var5 ? 0.24F : 0.28F;
         float var8 = var5 ? 0.36F : 0.42F;
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(var9, var2 * var7 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()), Col.alpha(Col.darken(var9, 0.35F), var2 * var8 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()));
         if (ThemeRenderer.isFoxGlass()) {
            FoxCollabArt.renderSnowParticles(var1, this.field_22789, this.field_22790, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha());
            FoxCollabArt.drawFoxCornerTail(var1, this.field_22789, this.field_22790, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha());
         }
      } else if (ThemeRenderer.isTerminal()) {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-570292732, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()), Col.alpha(-335278840, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()));
      } else {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-1442379506, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()), Col.alpha(-670363881, var2 * dev.nebulamusicmusic.gui.theme.ThemeRenderer.bgAlpha()));
      }
      MusicDioramaEnvironment.render(var1, this.field_22789, this.field_22790, System.currentTimeMillis(), var2);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      ThemeRenderer.syncClientPalette();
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
      if (this.closing && this.closedAt < 0L) {
         this.closedAt = var7;
      }

      boolean var9 = Gfx.isUltraPerf();
      boolean var10 = this.field_22787 != null && this.field_22787.field_1687 != null;
      boolean var11 = this.parent == null && var10 && ConfigManager.get().nebulaHubMorphAnim && !var9;
      if (var11) {
         this.renderWithMorph(var1, var2, var3, var7);
      } else {
         float var12 = this.closing ? 1.0F - Anim.easeOutCubic(Math.min(1.0F, (float)(var7 - this.closedAt) / 180.0F)) : 1.0F;
         this.openT = var12;
         if (this.closing && var12 < 0.02F) {
            this.finishClose();
         } else {
            this.tabT = Anim.approach(this.tabT, 1.0F, 10.0F);
            float var13 = (float)(var7 - this.openedAt) / 1000.0F;
            float var14 = Anim.easeOutCubic(Math.min(1.0F, var13 / 0.24F)) * var12;
            float var15 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, (var13 - 0.02F) / 0.4F)));
            float var16 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, var13 / 0.38F)));
            float var17 = 1.0F - var12;
            this.renderBackdrop(var1, var14, var9);
            float var18 = (1.0F - var16) * 42.0F + var17 * 30.0F;
            float var19 = (0.9F + 0.1F * var16) * (1.0F - 0.06F * var17);
            var1.method_51448().pushMatrix();
            var1.method_51448().scale(this.fit, this.fit);
            float var20 = this.field_22789 / this.fit / 2.0F;
            float var21 = this.field_22790 / this.fit / 2.0F;
            var1.method_51448().translate(var20, var21 + var18);
            var1.method_51448().scale(var19, var19);
            var1.method_51448().translate(-var20, -var21);
            double var22 = var2 / this.fit;
            double var24 = var3 / this.fit;
            double var26 = (var22 - var20) / var19 + var20;
            double var28 = (var24 - (var21 + var18)) / var19 + var21;
            this.lastMx = var26;
            this.lastMy = var28;
            float var30 = Math.min(1.0F, var15 * 1.4F) * var12;
            float var31 = Math.min(1.0F, var16 * 1.5F) * var12;
            if (this.heroVisible) {
               float var32 = 0.95F + 0.05F * var15;
               var1.method_51448().pushMatrix();
               var1.method_51448().translate(this.hx + this.hw / 2.0F - (1.0F - var15) * 20.0F, this.hy + this.hh / 2.0F);
               var1.method_51448().scale(var32, var32);
               var1.method_51448().translate(-(this.hx + this.hw / 2.0F), -(this.hy + this.hh / 2.0F));
               NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var26, var28, var30);
               var1.method_51448().popMatrix();
            }

            var1.method_51448().pushMatrix();
            this.renderHubPanel(var1, var26, var28, var31, var7, false);
            var1.method_51448().popMatrix();
            var1.method_51448().popMatrix();
         }
      }
   }

   private void renderWithMorph(class_332 var1, int var2, int var3, long var4) {
      NebulaBadge.getMorphAnchor(this.field_22789, this.field_22790, this.morphAnchor);
      float var6;
      if (this.closing) {
         float var7 = (float)(var4 - this.closedAt) / 220.0F;
         if (var7 >= 1.0F) {
            this.finishClose();
            return;
         }

         var6 = 1.0F - easeMorph(var7);
      } else {
         float var32 = Math.min(1.0F, (float)(var4 - this.openedAt) / 240.0F);
         var6 = easeMorph(var32);
      }

      this.openT = var6;
      this.tabT = Anim.approach(this.tabT, 1.0F, 10.0F);
      this.renderBackdrop(var1, var6, false);
      double var33 = (double)var2 / this.fit;
      double var9 = (double)var3 / this.fit;
      this.lastMx = var33;
      this.lastMy = var9;
      if (var6 >= 0.998F) {
         var1.method_51448().pushMatrix();
         var1.method_51448().scale(this.fit, this.fit);
         if (this.heroVisible) {
            NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var33, var9, 1.0F);
         }

         this.renderHubPanel(var1, var33, var9, 1.0F, var4, false);
         var1.method_51448().popMatrix();
      } else {
         float var11 = this.px * this.fit;
         float var12 = this.py * this.fit;
         float var13 = this.pw * this.fit;
         float var14 = this.ph * this.fit;
         UiTheme var15 = ThemeRenderer.getTheme();
         float var16 = (var15 == UiTheme.TERMINAL ? 4.0F : (var15 == UiTheme.FROSTED_CYAN ? 11.0F : 14.0F)) * this.fit;
         float var17 = lerp(this.morphAnchor[0], var11, var6);
         float var18 = lerp(this.morphAnchor[1], var12, var6);
         float var19 = lerp(this.morphAnchor[2], var13, var6);
         float var20 = lerp(this.morphAnchor[3], var14, var6);
         float var21 = lerp(this.morphAnchor[4], var16, var6);
         if (this.heroVisible && var6 > 0.55F) {
            float var22 = Anim.easeOutCubic(Math.min(1.0F, (var6 - 0.55F) / 0.45F));
            var1.method_51448().pushMatrix();
            var1.method_51448().scale(this.fit, this.fit);
            var1.method_51448().translate((1.0F - var22) * 16.0F, 0.0F);
            NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var33, var9, var22);
            var1.method_51448().popMatrix();
         }

         float var34 = Math.min(1.0F, 0.72F + 0.28F * var6);
         if (ThemeRenderer.usesClientSkin()) {
            ThemeRenderer.drawClientWindow(var1, var17, var18, var19, var20, var21, var34);
         } else if (var15 != UiTheme.RE_GLASS && var15 != UiTheme.FOX_GLASS && !NebulaTitleScreenRenderer.isAmbientMusicActive()) {
            ThemeRenderer.drawPanel(var1, var17, var18, var19, var20, var21, var34);
         } else {
            ThemeRenderer.drawReGlassPanel(var1, var17, var18, var19, var20, var21, var34);
         }

         NebulaConfig.UiFrameTheme var23 = this.activeTabFrameTheme();
         if (DimensionUiFrames.isThemed(var23)) {
            DimensionUiFrames.drawFrameOverlay(var1, var23, var17, var18, var19, var20, var21, 1.0F, var34, 0, true, true);
         }

         if (var6 < 0.55F) {
            float var35 = 1.0F - Math.min(1.0F, var6 / 0.48F);
            if (var35 > 0.02F) {
               float var36 = Math.min(var19, this.morphAnchor[2] * (1.0F + var6 * 0.25F));
               float var37 = Math.min(var20, this.morphAnchor[3] * (1.0F + var6 * 0.15F));
               NebulaBadge.drawBadgeContent(var1, var17 + (var19 - var36) * 0.5F, var18 + (var20 - var37) * 0.5F, var36, var37, var35, 0.35F);
            }
         } else {
            float var24 = Anim.easeOutCubic(Math.min(1.0F, (var6 - 0.55F) / 0.45F));
            int var25 = (int)Math.floor(var17 + 1.0F);
            int var26 = (int)Math.floor(var18 + 1.0F);
            int var27 = (int)Math.ceil(var17 + var19 - 1.0F);
            int var28 = (int)Math.ceil(var18 + var20 - 1.0F);
            if (var27 > var25 && var28 > var26) {
               var1.method_44379(var25, var26, var27, var28);

               try {
                  var1.method_51448().pushMatrix();
                  var1.method_51448().scale(this.fit, this.fit);
                  this.renderHubPanel(var1, var33, var9, var24, var4, true);
                  var1.method_51448().popMatrix();
               } finally {
                  var1.method_44380();
               }
            }
         }
      }
   }

   private void finishClose() {
      if (this.parent != null && this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      } else {
         super.method_25419();
      }
   }

   private NebulaConfig.UiFrameTheme activeTabFrameTheme() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 == null) {
         return NebulaConfig.UiFrameTheme.DEFAULT;
      } else {
         return this.tab != NebulaHubScreen.Tab.EXTRA ? NebulaConfig.UiFrameTheme.DEFAULT : var1.extraHubFrame();
      }
   }

   private void renderHubPanel(class_332 var1, double var2, double var4, float var6, long var7, boolean var9) {
      boolean var10 = Gfx.isUltraPerf();
      UiTheme var11 = ThemeRenderer.getTheme();
      int var12 = ThemeRenderer.getAccent();
      int var13 = ThemeRenderer.getAccentSecondary();
      boolean var14 = var11 == UiTheme.TERMINAL;
      boolean var15 = var11 == UiTheme.RE_GLASS || var11 == UiTheme.FOX_GLASS;
      boolean var16 = var11 == UiTheme.FOX_GLASS;
      boolean var17 = var11 == UiTheme.FROSTED_CYAN;
      float var18 = var14 ? 4.0F : (var17 ? 11.0F : 14.0F);
      if (!var9) {
         if (!var10 && !var15 && !var11.isFlat && !ThemeRenderer.usesClientSkin()) {
            Gfx.shadow(var1, this.px, this.py, this.pw, this.ph, var18, 10.0F, Col.alpha(2013265920, var6));
         }

         if (ThemeRenderer.usesClientSkin()) {
            ThemeRenderer.drawClientWindow(var1, this.px, this.py, this.pw, this.ph, Math.max(var18, 16.0F), var6);
         } else if (NebulaTitleScreenRenderer.isAmbientMusicActive()) {
            ThemeRenderer.drawReGlassPanel(var1, this.px, this.py, this.pw, this.ph, Math.max(var18, 16.0F), var6);
         } else {
            ThemeRenderer.drawPanel(var1, this.px, this.py, this.pw, this.ph, var18, var6);
         }

         if (var16) {
            FoxCollabArt.drawFoxPanelEars(var1, this.px, this.py, this.pw, var6);
         }

         NebulaConfig.UiFrameTheme var19 = this.activeTabFrameTheme();
         if (DimensionUiFrames.isThemed(var19)) {
            DimensionUiFrames.drawFrameOverlay(var1, var19, this.px, this.py, this.pw, this.ph, var18, 1.0F, var6, 0, true, true);
         }
      }

      float var55 = 8.0F;
      float var57 = this.px + this.pw - 17.5F;
      float var59 = this.py + 18.0F;
      boolean var60 = Ui.inside(var2, var4, var57 - var55, var59 - var55, var55 * 2.0F, var55 * 2.0F);
      this.closeHover = Anim.approach(this.closeHover, var60 ? 1.0F : 0.0F, 14.0F);
      int var61 = !var15 && !var14 && !var17 ? -15065043 : ThemeRenderer.getSurfaceBg();
      if (var14) {
         float var63 = var55 + this.closeHover * 0.6F;
         Gfx.round(var1, var57 - var63, var59 - var63, var63 * 2.0F, var63 * 2.0F, 2.5F, Col.alpha(Col.lerp(var61, -293988060, this.closeHover * 0.9F), var6));
         Gfx.roundOutline(
            var1, var57 - var63, var59 - var63, var63 * 2.0F, var63 * 2.0F, 2.5F, 0.8F, Col.alpha(Col.lerp(var12, -45715, this.closeHover), var6 * 0.85F)
         );
      } else {
         Gfx.circle(var1, var57, var59, var55 + this.closeHover * 0.9F, Col.alpha(Col.lerp(var61, -4705742, this.closeHover * 0.85F), var6));
         if (var15) {
            Gfx.roundOutlineSpecular(
               var1,
               var57 - var55,
               var59 - var55,
               var55 * 2.0F,
               var55 * 2.0F,
               var55,
               0.8F,
               Col.alpha(ThemeRenderer.getReGlassCardRimTL(false), var6),
               Col.alpha(ThemeRenderer.getReGlassCardRimTR(false), var6),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var6),
               0
            );
         } else {
            Gfx.roundOutline(
               var1,
               var57 - var55,
               var59 - var55,
               var55 * 2.0F,
               var55 * 2.0F,
               var55,
               0.8F,
               Col.alpha(var17 ? var11.borderNormal : var12, var6 * (var17 ? 0.9F : 0.6F))
            );
         }
      }

      var1.method_51448().pushMatrix();
      var1.method_51448().translate(var57, var59);
      var1.method_51448().rotate(this.closeHover * (float) Math.PI / 2.0F);
      Icons.draw(var1, "close", 0.0F, 0.0F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var6));
      var1.method_51448().popMatrix();
      if (this.home) {
         this.renderHome(var1, var2, var4, var6);
         return;
      }

      this.railIn = Anim.approach(this.railIn, 1.0F, 11.0F);
      this.renderRail(var1, var2, var4, var6 * this.railIn, var15 || var17 || var14);
      if (this.previewH > 1.0F) {
         this.renderPreview(var1, var6 * Math.min(1.0F, this.previewH / 40.0F));
      }

      float var64 = var6 * Anim.easeOutCubic(this.tabT);
      float var65 = (1.0F - Anim.easeOutCubic(this.tabT)) * 8.0F;
      float var66 = this.px + 16.0F + var65;
      float var42 = Math.max(48.0F, this.px + this.pw - var66 - 44.0F);
      int var53 = ThemeRenderer.getDividerColor();
      Gfx.text(
         var1, Gfx.ellipsize(this.tab.title(), Ui.FB, 13.0F, var42), Ui.FB, var66, this.py + 9.5F, 13.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var64)
      );
      Gfx.text(
         var1,
         Gfx.ellipsize(this.tab.subtitle(), Ui.F, 6.4F, var42),
         Ui.F,
         var66,
         this.py + 27.5F,
         6.4F,
         Col.alpha(ThemeRenderer.getTextMuted(), var64 * 0.92F)
      );
      Gfx.rect(var1, this.px + 14.0F, this.py + 42.5F, this.pw - 28.0F, 0.6F, Col.alpha(var53, var6 * 0.85F));
      float var43 = Math.max(0.0F, this.contentH - this.contentHgt);
      this.scrollTarget = Math.max(0.0F, Math.min(var43, this.scrollTarget));
      this.scroll = Anim.approach(this.scroll, this.scrollTarget, 16.0F);
      var1.method_44379(
         (int)this.contentX - 5, (int)this.contentY, (int)Math.ceil(this.contentX + this.contentW + 10.0F), (int)Math.ceil(this.contentY + this.contentHgt)
      );
      Ui.setClipBounds(this.contentY, this.contentY + this.contentHgt);

      try {
         float var44 = this.contentX;
         float var45 = this.contentY - this.scroll + var65 * 1.4F;
         boolean var46 = var4 >= this.contentY && var4 <= this.contentY + this.contentHgt;

         for (Ui.Widget var48 : this.widgets) {
            if (!(var45 + var48.y + var48.h < this.contentY - 20.0F) && !(var45 + var48.y > this.contentY + this.contentHgt + 20.0F)) {
               var48.render(var1, var44, var45, var46 ? var2 : -9999.0, var46 ? var4 : -9999.0, var64);
            }
         }
      } finally {
         Ui.clearClipBounds();
         var1.method_44380();
      }

      if (!var15 && !var17) {
         int var68 = var14 ? var11.panelBg : -183495392;
         int var70 = var14 ? var11.panelBgBottom : -183890667;
         if (this.scroll > 1.0F) {
            Gfx.gradientV(var1, this.contentX - 5.0F, this.contentY, this.contentW + 10.0F, 10.0F, Col.alpha(var68, var6), Col.alpha(var68, 0.0F));
         }

         if (this.scroll < var43 - 1.0F) {
            Gfx.gradientV(
               var1,
               this.contentX - 5.0F,
               this.contentY + this.contentHgt - 10.0F,
               this.contentW + 10.0F,
               10.0F,
               Col.alpha(var70, 0.0F),
               Col.alpha(var70, var6)
            );
         }
      }

      if (this.zoomT < 1.0F) {
         this.zoomT = Math.min(1.0F, Anim.approach(this.zoomT, 1.02F, 11.0F));
         float t = Anim.easeOutCubic(this.zoomT);
         float x = lerp(this.zoomFrom[0], this.px + 4.0F, t);
         float y = lerp(this.zoomFrom[1], this.py + 4.0F, t);
         float w = lerp(this.zoomFrom[2], this.pw - 8.0F, t);
         float h = lerp(this.zoomFrom[3], this.ph - 8.0F, t);
         Gfx.round(var1, x, y, w, h, 22.0F, Col.alpha(ThemeRenderer.getAccent(), var6 * (1.0F - this.zoomT) * 0.18F));
         Gfx.roundOutline(var1, x, y, w, h, 22.0F, 1.0F, Col.alpha(ThemeRenderer.getAccent(), var6 * (1.0F - this.zoomT) * 0.8F));
      }

      this.barMax = var43;
      if (var43 > 0.0F) {
         this.barH = Math.max(18.0F, this.contentHgt * this.contentHgt / this.contentH);
         this.barY = this.contentY + (this.contentHgt - this.barH) * (this.scroll / var43);
         this.barX = this.px + this.pw - 7.0F;
         boolean var69 = this.barDrag || Ui.inside(var2, var4, this.barX - 6.0F, this.barY, 12.0F, this.barH);
         this.barHover = Anim.approach(this.barHover, var69 ? 1.0F : 0.0F, 14.0F);
         Gfx.round(var1, this.barX + 0.25F, this.contentY, 2.0F, this.contentHgt, 1.0F, Col.alpha(var53, var6 * 0.28F));
         float var71 = 2.6F + this.barHover * 1.4F;
         int var72 = var16
            ? Col.lerp(-38118, -460036, 0.25F + this.barHover * 0.75F)
            : (
               var15
                  ? Col.lerp(var53, var12, 0.4F + this.barHover * 0.6F)
                  : (
                     var17
                        ? Col.lerp(2000375924, var11.accentPrimary, this.barHover)
                        : (var14 ? Col.lerp(1998782344, -14483576, this.barHover) : Col.lerp(1440001847, -8333, this.barHover))
                  )
            );
         Gfx.round(var1, this.barX + 1.25F - var71 * 0.5F, this.barY, var71, this.barH, var14 ? 1.0F : var71 * 0.5F, Col.alpha(var72, var6));
      }
   }

   private void renderHome(class_332 g, double mx, double my, float alpha) {
      long now = System.currentTimeMillis();
      float in = Anim.easeOutCubic(Math.min(1.0F, (now - this.homeSince) / 220.0F));
      Gfx.text(g, "Nebula Music", Ui.FB, this.px + 16.0F, this.py + 9.5F, 13.0F, Col.alpha(ThemeRenderer.getTextPrimary(), alpha * in));
      Gfx.text(g, "Pilih kategori", Ui.F, this.px + 16.0F, this.py + 27.5F, 6.4F, Col.alpha(ThemeRenderer.getTextMuted(), alpha * in));
      Gfx.rect(g, this.px + 14.0F, this.py + 42.5F, this.pw - 28.0F, 0.6F, Col.alpha(ThemeRenderer.getDividerColor(), alpha * 0.85F));
      int accent = ThemeRenderer.getAccent();
      int accent2 = ThemeRenderer.getAccentSecondary();

      for (int i = 0; i < TABS.length; i++) {
         float t = Anim.easeOutCubic(Math.max(0.0F, Math.min(1.0F, (now - this.homeSince - i * 45L) / 280.0F)));
         this.tileRect(i, this.tileBox);
         float x = this.tileBox[0];
         float y = this.tileBox[1];
         float w = this.tileBox[2];
         float h = this.tileBox[3];
         boolean hovered = Ui.inside(mx, my, x, y, w, h);
         this.tileHover[i] = Anim.approach(this.tileHover[i], hovered ? 1.0F : 0.0F, 14.0F);
         float hover = this.tileHover[i];
         float a = alpha * t;
         y += (1.0F - t) * 14.0F - hover * 2.0F;
         if (hover > 0.02F) {
            Gfx.glow(g, x, y, w, h, 20.0F, 4.0F, Col.alpha(accent, a * hover * 0.3F));
         }

         ThemeRenderer.drawCard(g, x, y, w, h, 20.0F, hovered, a);
         Gfx.roundOutline(g, x, y, w, h, 20.0F, 0.7F, Col.alpha(Col.lerp(ThemeRenderer.getDividerColor(), accent, hover), a));
         float dot = Math.min(13.0F, h * 0.17F) + hover;
         float cx = x + 10.0F + dot;
         float cy = y + 10.0F + dot;
         Gfx.roundGradient(g, cx - dot, cy - dot, dot * 2.0F, dot * 2.0F, dot, Col.alpha(accent2, a), Col.alpha(accent, a));
         Icons.draw(g, TABS[i].icon, cx, cy, dot, Col.alpha(ThemeRenderer.getOnAccentText(), a));
         Gfx.text(g, Gfx.ellipsize(TABS[i].title(), Ui.FB, 9.0F, w - 24.0F), Ui.FB, x + 13.0F, y + h - 28.0F, 9.0F, Col.alpha(ThemeRenderer.getTextPrimary(), a));
         Gfx.text(g, Gfx.ellipsize(TABS[i].subtitle(), Ui.F, 6.0F, w - 24.0F), Ui.F, x + 13.0F, y + h - 15.0F, 6.0F, Col.alpha(ThemeRenderer.getTextMuted(), a));
      }
   }

   private void renderRail(class_332 g, double mx, double my, float alpha, boolean themedPill) {
      float x = this.px + 10.0F - (1.0F - this.railIn) * 16.0F;
      float y = this.py + 48.0F;
      float h = this.ph - 58.0F;
      int accent = ThemeRenderer.getAccent();
      Gfx.round(g, x, y, RAIL_W, h, 22.0F, Col.alpha(ThemeRenderer.getSurfaceBg(), alpha * 0.72F));
      Gfx.roundOutline(g, x, y, RAIL_W, h, 22.0F, 0.65F, Col.alpha(ThemeRenderer.getDividerColor(), alpha * 0.82F));
      boolean back = Ui.inside(mx, my, x, y, RAIL_W, 26.0F);
      this.backHover = Anim.approach(this.backHover, back ? 1.0F : 0.0F, 14.0F);
      Gfx.textCentered(g, "<", Ui.FB, x + RAIL_W / 2.0F - this.backHover * 2.0F, y + 8.0F, 10.0F,
         Col.alpha(Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), this.backHover), alpha));
      Gfx.rect(g, x + 8.0F, y + 26.0F, RAIL_W - 16.0F, 0.6F, Col.alpha(ThemeRenderer.getDividerColor(), alpha));
      float itemH = (h - 30.0F) / TABS.length;
      float target = this.tab.ordinal() * itemH;
      this.railY = this.railY < 0.0F ? target : Anim.approach(this.railY, target, 15.0F);
      float pillY = y + 28.0F + this.railY + 1.0F;
      if (themedPill) {
         ThemeRenderer.drawPill(g, x + 3.0F, pillY, RAIL_W - 6.0F, itemH - 2.0F, 16.0F, true, false, alpha);
      } else {
         Gfx.glow(g, x + 3.0F, pillY, RAIL_W - 6.0F, itemH - 2.0F, 16.0F, 3.0F, Col.alpha(accent, alpha * 0.26F));
         Gfx.roundGradient(g, x + 3.0F, pillY, RAIL_W - 6.0F, itemH - 2.0F, 16.0F, Col.alpha(ThemeRenderer.getAccentSecondary(), alpha), Col.alpha(accent, alpha));
      }

      for (int i = 0; i < TABS.length; i++) {
         float iy = y + 28.0F + i * itemH;
         boolean hovered = Ui.inside(mx, my, x, iy, RAIL_W, itemH);
         this.railHover[i] = Anim.approach(this.railHover[i], hovered ? 1.0F : 0.0F, 14.0F);
         int color = Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), Math.max(this.railHover[i], TABS[i] == this.tab ? 1.0F : 0.0F));
         float mid = iy + itemH / 2.0F;
         Icons.draw(g, TABS[i].icon, x + RAIL_W / 2.0F, mid - 4.0F, 9.0F, Col.alpha(color, alpha));
         Gfx.textCentered(g, Gfx.ellipsize(TABS[i].title(), Ui.FB, 5.2F, RAIL_W - 6.0F), Ui.FB, x + RAIL_W / 2.0F, mid + 4.0F, 5.2F, Col.alpha(color, alpha));
      }
   }

   /** Preview lirik yang langsung mengikuti font, warna, glow dan huruf besar yang dipilih. */
   private void renderPreview(class_332 g, float alpha) {
      NebulaConfig config = ConfigManager.get();
      float x = this.contentX;
      float y = this.py + 48.0F;
      float w = this.contentW;
      float h = this.previewH;
      int accent = ThemeRenderer.getAccent();
      Gfx.roundGradient(g, x, y, w, h, 18.0F, Col.alpha(0xFF0B0F1E, alpha * 0.92F), Col.alpha(0xFF1B1233, alpha * 0.92F));
      Gfx.roundOutline(g, x, y, w, h, 18.0F, 0.65F, Col.alpha(accent, alpha * 0.45F));

      String current = "Nebula menyala di langit malam";
      String next = "baris berikutnya tampil di sini";
      MediaManager media = MediaManager.get();
      Lyrics lyrics = media.lyrics();
      if (lyrics != null && lyrics.synced && !lyrics.lines.isEmpty()) {
         int index = lyrics.indexOfLastStartedBefore(media.position());
         current = lyrics.lines.get(Math.max(0, index)).text;
         int following = Math.max(0, index) + 1;
         next = following < lyrics.lines.size() ? lyrics.lines.get(following).text : "";
      }

      if (config.allCaps) {
         current = current.toUpperCase(java.util.Locale.ROOT);
         next = next.toUpperCase(java.util.Locale.ROOT);
      }

      if (!current.equals(this.previewLine)) {
         this.previewLine = current;
         this.lineT = 0.0F;
      }

      this.lineT = Anim.approach(this.lineT, 1.0F, 9.0F);
      String font = Fonts.lyric(config.font).id();
      int color = config.singleColor != 0 ? config.singleColor | 0xFF000000 : accent;
      float size = h >= 56.0F ? 13.0F : 10.5F;
      String shown = Gfx.ellipsize(current, font, size, w - 20.0F);
      float cx = x + w / 2.0F;
      float ty = y + h * 0.28F + (1.0F - this.lineT) * 7.0F;
      float a = alpha * this.lineT;
      if (config.textShadow > 0) {
         float offset = config.textShadow == 2 ? 1.2F : 0.7F;
         Gfx.textCentered(g, shown, font, cx + offset, ty + offset, size, Col.alpha(0xFF000000, a * (config.textShadow == 2 ? 0.8F : 0.45F)));
      }

      if (config.glow) {
         float textW = Gfx.textWidth(shown, font, size);
         Gfx.glow(g, cx - textW / 2.0F, ty + size * 0.3F, textW, size * 0.5F, size * 0.25F, 6.0F,
            Col.alpha(config.glowColor != 0 ? config.glowColor | 0xFF000000 : color, a * Math.min(1.0F, config.glowIntensity * 0.3F)));
      }

      Gfx.textCentered(g, shown, font, cx, ty, size, Col.alpha(color, a));
      Gfx.textCentered(g, Gfx.ellipsize(next, font, 7.0F, w - 20.0F), font, cx, y + h - 14.0F, 7.0F, Col.alpha(0xFFAAB4D4, alpha * 0.6F));
   }

   private float[] modeBox() {
      float var1 = 15.0F;
      String[] var2 = this.getModeLabels();
      float var3 = Gfx.textWidth(var2[0], Ui.FB, 6.2F) + 13.0F;
      float var4 = Gfx.textWidth(var2[1], Ui.FB, 6.2F) + 13.0F;
      float var5 = var3 + var4;
      float var6 = this.px + this.pw - 32.0F - var5;
      float var7 = this.py + 10.5F;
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
         this.cachedModeLabels = new String[]{Ui.tr("nebula.ui.menu.normal"), Ui.tr("nebula.ui.menu.world")};
      }

      return this.cachedModeLabels;
   }

   private float[] themeBox() {
      float[] var1 = this.modeBox();
      UiTheme var2 = ThemeRenderer.getTheme();
      float var3 = Gfx.textWidth(var2.displayName, Ui.FB, 6.0F) + 22.0F;
      float var4 = 15.0F;
      float var5 = var1[0] + var1[2] - var3;
      float var6 = this.py + 10.5F;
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
      ThemeRenderer.syncReGlassCache();
      ConfigManager.save();
      UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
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

      if (Ui.inside(var3, var5, this.px + this.pw - 26.5F, this.py + 9.0F, 18.0F, 18.0F)) {
         this.method_25419();
         return true;
      }

      if (this.heroVisible && Ui.inside(var3, var5, this.hx, this.hy, this.hw, this.hh)) {
         if (!NowPlaying.pressBar(var3, var5)) {
            NowPlaying.click(var3, var5);
         }

         return true;
      } else {
         if (this.home) {
            for (int i = 0; i < TABS.length; i++) {
               this.tileRect(i, this.tileBox);
               if (Ui.inside(var3, var5, this.tileBox[0], this.tileBox[1], this.tileBox[2], this.tileBox[3])) {
                  this.openCategory(i);
                  return true;
               }
            }

            return true;
         }

         float railX = this.px + 10.0F;
         float railTop = this.py + 48.0F;
         if (Ui.inside(var3, var5, railX, railTop, RAIL_W, this.ph - 58.0F)) {
            if (var5 < railTop + 27.0F) {
               this.goHome();
            } else {
               int index = (int)((var5 - railTop - 28.0F) / ((this.ph - 88.0F) / TABS.length));
               this.switchTab(TABS[Math.max(0, Math.min(TABS.length - 1, index))]);
            }

            return true;
         }

          if (this.barMax > 0.0F && Ui.inside(var3, var5, this.barX - 6.0F, this.barY, 12.0F, this.barH)) {
            this.barGrab = (float)(var5 - this.barY);
            this.barDrag = true;
            return true;
         }

         if (Ui.inside(var3, var5, this.contentX - 5.0F, this.contentY, this.contentW + 15.0F, this.contentHgt)) {
            for (Ui.Widget var15 : this.widgets) {
               if (var15.click(var3, var5, this.ox(), this.oy())) {
                  this.dragging = var15;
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
      if (this.home) {
         return true;
      }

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
         if (!this.home) {
            this.goHome();
            return true;
         }

         this.method_25419();
         return true;
      }

      if (this.home || var1.comp_4795() != 264 && var1.comp_4795() != 265) {
         return super.method_25404(var1);
      }

      int var4 = var1.comp_4795() == 264 ? 1 : -1;
      NebulaHubScreen.Tab[] var5 = TABS;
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
      LYRICS("lyrics", "lyrics"),
      STYLE("style", "style"),
      EXTRA("extra", "move"),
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
            this.cachedTitle = Ui.tr("nebula.tab." + this.id);
         }

         return this.cachedTitle;
      }

      String subtitle() {
         if (this.cachedSubtitle == null) {
            this.cachedSubtitle = Ui.tr("nebula.tab." + this.id + ".desc");
         }

         return this.cachedSubtitle;
      }
   }
}
