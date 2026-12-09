package Dev.lyricszymu.gui;

import Dev.lyricszymu.Keys;
import Dev.lyricszymu.bridge.SociaBuzzBridge;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.theme.DimensionUiFrames;
import Dev.lyricszymu.gui.theme.FoxCollabArt;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.StreamHudRenderer;
import Dev.lyricszymu.render.TopBar;
import Dev.lyricszymu.streambridge.StreamBridgeLicenseManager;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.streambridge.StreamSoundLibrary;
import Dev.lyricszymu.streambridge.integration.BridgeStatus;
import Dev.lyricszymu.streambridge.pipeline.StreamLiveMetrics;
import Dev.lyricszymu.streambridge.request.RequestAccessMode;
import Dev.lyricszymu.streambridge.request.StreamRequestManager;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class DynamicNotchStreamScreen extends Screen {
   private static final String[] TAB_LABELS = new String[]{"TikTok", "YouTube", "Saweria", "SociaBuzz", "HUD Chat", "Audio"};
   private static final int TAB_TIKTOK = 0;
   private static final int TAB_YOUTUBE = 1;
   private static final int TAB_SAWERIA = 2;
   private static final int TAB_SOCIABUZZ = 3;
   private static final int TAB_HUD_CHAT = 4;
   private static final int TAB_AUDIO = 5;
   private static final int FIELD_TIKTOK = 1;
   private static final int FIELD_YOUTUBE = 2;
   private static final int FIELD_SAWERIA = 3;
   private static final int FIELD_SOCIABUZZ = 4;
   private static int persistedTab = 0;
   private static final String[] MASK_BULLETS = new String[29];
   private final List<DynamicNotchStreamScreen.HitBox> hitBoxes = new ArrayList<>(40);
   private int activeTab;
   private float openT;
   private boolean closing;
   private float animatedHeight = -1.0F;
   private float panelX;
   private float panelY;
   private float panelW;
   private float panelH;
   private float startX;
   private float startY;
   private float startW;
   private float startH;
   private boolean startCaptured;
   private int focusedField = 0;
   private boolean selectAll = false;
   private boolean revealSaweriaKey = false;
   private boolean revealSociaBuzzUrl = false;
   private String tiktokUserInput = "";
   private String tiktokLocalInput = "ws://localhost:21213";
   private String youtubeInput = "";
   private String saweriaKeyInput = "";
   private String sociaBuzzUrlInput = "";
   private boolean draggingDurationSlider;
   private float durSliderX;
   private float durSliderY;
   private float durSliderW;
   private float durSliderH;
   private boolean draggingOpacitySlider;
   private float opSliderX;
   private float opSliderY;
   private float opSliderW;
   private float opSliderH;
   private boolean draggingVolumeSlider;
   private float volSliderX;
   private float volSliderY;
   private float volSliderW;
   private float volSliderH;
   private String feedbackMsg = "";
   private boolean feedbackError = false;
   private long feedbackUntilMs = 0L;

   public DynamicNotchStreamScreen() {
      this(persistedTab);
   }

   public DynamicNotchStreamScreen(int var1) {
      super(Component.literal("Dynamic Notch Stream"));
      this.activeTab = Math.max(0, Math.min(TAB_LABELS.length - 1, var1));
      persistedTab = this.activeTab;
      this.loadFromConfig();
   }

   public boolean isChatStyleTabActive() {
      return !this.closing && this.activeTab == 4;
   }

   private void loadFromConfig() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null) {
         String var2 = var1.streamTiktokUsername != null ? var1.streamTiktokUsername : "";
         if (var2.isEmpty() && var1.streamTiktokTarget != null && !StreamBridgeManager.isLocalBridgeTarget(var1.streamTiktokTarget)) {
            var2 = var1.streamTiktokTarget;
         }

         this.tiktokUserInput = var2;
         String var3 = var1.streamTiktokLocalUrl != null && !var1.streamTiktokLocalUrl.isBlank() ? var1.streamTiktokLocalUrl : "ws://127.0.0.1:21213";
         if (var1.streamTiktokTarget != null && StreamBridgeManager.isLocalBridgeTarget(var1.streamTiktokTarget)) {
            var3 = var1.streamTiktokTarget;
         }

         this.tiktokLocalInput = var3;
         this.youtubeInput = var1.streamYoutubeTarget != null ? var1.streamYoutubeTarget : "";
         this.saweriaKeyInput = var1.streamSaweriaKey != null ? var1.streamSaweriaKey : "";
         this.sociaBuzzUrlInput = var1.sociaBuzzOverlayUrl != null ? var1.sociaBuzzOverlayUrl : "";
      }
   }

   public void init() {
      UiSounds.play(UiSounds.OPEN, 1.12F);
      StreamBridgeManager.get().syncFromConfig();
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   private void setFeedback(String var1, boolean var2) {
      this.feedbackMsg = var1 == null ? "" : var1;
      this.feedbackError = var2;
      this.feedbackUntilMs = System.currentTimeMillis() + 3400L;
   }

   private float desiredHeightForTab(int var1) {
      return switch (var1) {
         case 0, 1, 2, 3 -> 148.0F;
         case 4 -> 202.0F;
         case 5 -> 176.0F;
         default -> 152.0F;
      };
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      Anim.frame();
      this.hitBoxes.clear();
      this.durSliderW = 0.0F;
      this.opSliderW = 0.0F;
      this.volSliderW = 0.0F;
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 18.0F : 12.5F);
      if (this.closing && this.openT < 0.02F) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         int var5 = this.width;
         int var6 = this.height;
         LZConfig var7 = ConfigManager.get();
         UiTheme var8 = ThemeRenderer.getTheme();
         StreamBridgeManager var9 = StreamBridgeManager.get();
         boolean var10 = var7 != null && var7.topBarShape == LZConfig.TopBarShape.NOTCH;
         if (!this.startCaptured) {
            this.startCaptured = true;
            if (TopBar.lastW > 24.0F && TopBar.lastH > 8.0F) {
               this.startX = TopBar.lastX;
               this.startY = var10 ? 0.0F : TopBar.lastY;
               this.startW = TopBar.lastW;
               this.startH = Math.min(24.0F, TopBar.lastH);
            } else {
               this.startW = Math.min(180.0F, var5 * 0.4F);
               this.startH = 18.0F;
               this.startX = (var5 - this.startW) * 0.5F;
               this.startY = var10 ? 0.0F : 4.0F;
            }
         }

         float var11 = Math.min(436.0F, Math.max(304.0F, var5 - 76.0F));
         if (var11 > var5 - 16.0F) {
            var11 = Math.max(220.0F, var5 - 16.0F);
         }

         float var12 = Math.max(124.0F, var6 - (var10 ? 14.0F : 22.0F));
         float var13 = Math.min(var12, this.desiredHeightForTab(this.activeTab));
         if (this.animatedHeight < 0.0F) {
            this.animatedHeight = var13;
         } else {
            this.animatedHeight = Anim.approach(this.animatedHeight, var13, 16.0F);
         }

         float var14 = var7 != null ? Math.max(0.25F, Math.min(0.75F, var7.topBarX)) : 0.5F;
         float var15 = var14 * var5 - var11 * 0.5F;
         var15 = Math.max(8.0F, Math.min(var5 - var11 - 8.0F, var15));
         float var16;
         if (var10) {
            var16 = 0.0F;
         } else {
            float var17 = var7 != null && var7.topBarY > 0.021F ? var7.topBarY * var6 : 4.0F;
            var16 = Math.max(4.0F, Math.min(var6 - this.animatedHeight - 6.0F, var17));
         }

         float var35 = Anim.easeOutCubic(this.openT);
         float var18 = this.closing ? var35 : var35 * 0.72F + Math.min(1.035F, Anim.easeOutBack(this.openT)) * 0.28F;
         float var19 = Math.max(0.0F, Math.min(1.0F, var35 * 1.12F));
         float var20 = Anim.lerp(this.startW, var11, Math.min(1.03F, var18));
         float var21 = Anim.lerp(this.startH, this.animatedHeight, Math.min(1.03F, var18));
         float var22 = Anim.lerp(this.startX + this.startW * 0.5F, var15 + var11 * 0.5F, var35) - var20 * 0.5F;
         var22 = Math.max(4.0F, Math.min(var5 - var20 - 4.0F, var22));
         float var23 = var10 ? 0.0F : Anim.lerp(this.startY, var16, var35);
         this.panelX = var22;
         this.panelY = var23;
         this.panelW = var20;
         this.panelH = var21;
         this.drawNotchShell(var1, var7, var8, var22, var23, var20, var21, var10, var19);
         if (!(var19 < 0.08F) && !(var21 < 28.0F) && !(var20 < 90.0F)) {
            int var24 = (int)Math.floor(var22 + 2.0F);
            int var25 = (int)Math.floor(var23 + 1.0F);
            int var26 = (int)Math.ceil(var22 + var20 - 2.0F);
            int var27 = (int)Math.ceil(var23 + var21 - 2.0F);
            if (var26 > var24 && var27 > var25) {
               var1.enableScissor(var24, var25, var26, var27);
               float var28 = 9.0F;
               float var29 = var15 + var28;
               float var30 = var11 - var28 * 2.0F;
               float var31 = Math.max(0.0F, Math.min(1.0F, (this.openT - 0.14F) / 0.86F));
               if (var31 > 0.03F) {
                  this.renderHeader(var1, var15, var16, var11, var28, var2, var3, var31, var7, var9);
                  this.renderTabBar(var1, var29, var16 + 26.0F, var30, var2, var3, var31, var9);
                  Gfx.rect(var1, var29, var16 + 48.0F, var30, 0.7F, Col.alpha(ThemeRenderer.getDividerColor(), var31 * 0.9F));
                  float var32 = var16 + 52.0F;
                  float var33 = Math.max(20.0F, var16 + var13 - var32 - 7.0F);
                  switch (this.activeTab) {
                     case 0:
                        this.renderTikTokTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7, var9);
                        break;
                     case 1:
                        this.renderYouTubeTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7, var9);
                        break;
                     case 2:
                        this.renderSaweriaTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7, var9);
                        break;
                     case 3:
                        this.renderSociaBuzzTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7, var9);
                        break;
                     case 4:
                        this.renderHudChatTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7);
                        break;
                     case 5:
                        this.renderAudioTab(var1, var29, var32, var30, var33, var2, var3, var31, var8, var7, var9);
                  }
               }

               var1.disableScissor();
            }
         }
      }
   }

   private void drawNotchShell(GuiGraphics var1, LZConfig var2, UiTheme var3, float var4, float var5, float var6, float var7, boolean var8, float var9) {
      if (!var8) {
         float var15 = ThemeRenderer.radius(13.0F, 3.5F);
         ThemeRenderer.drawPanel(var1, var4, var5, var6, var7, var15, var9);
         if (var3 == UiTheme.FOX_GLASS) {
            FoxCollabArt.drawFoxPanelEars(var1, var4, var5, var6, var9 * 0.92F);
         }

         float var16 = Math.min(34.0F, var6 * 0.16F);
         Gfx.round(var1, var4 + (var6 - var16) * 0.5F, var5 + 2.4F, var16, 1.6F, 0.8F, Col.alpha(ThemeRenderer.getAccent(), var9 * 0.45F));
         if (var2 != null && DimensionUiFrames.isThemed(var2.streamFrame())) {
            DimensionUiFrames.drawFrameOverlay(var1, var2.streamFrame(), var4, var5, var6, var7, var15, 1.0F, var9, 0, true, true);
         }
      } else {
         float var10 = ThemeRenderer.radius(13.0F, 3.5F);
         boolean var11 = ThemeRenderer.isGlassTheme();
         if (var11) {
            int var12 = var2 != null && var2.barColor != 0 ? Col.withAlpha(Col.brighten(var2.barColor, 0.22F), 85) : ThemeRenderer.getReGlassNotchTop();
            int var13 = var2 != null && var2.barColor != 0 ? Col.withAlpha(var2.barColor, 68) : ThemeRenderer.getReGlassNotchBot();
            if (!Gfx.isUltraPerf()) {
               Gfx.shadow(var1, var4, 0.0F, var6, var7, var10, 8.0F, Col.alpha(-16777216, var9 * 0.45F));
            }

            Gfx.roundGradient(var1, var4, 0.0F, var6, var7, var10, Col.alpha(var12, var9), Col.alpha(var13, var9));
            Gfx.rect(var1, var4, 0.0F, var6, Math.min(var7 * 0.45F, var10), Col.alpha(var12, var9));
            if (!Gfx.isUltraPerf() && var6 > 24.0F) {
               int var14 = ThemeRenderer.isReGlassLight() ? 1023410175 : 654311423;
               Gfx.rect(var1, var4 + 2.0F, 0.0F, var6 - 4.0F, 1.2F, Col.alpha(var14, var9));
            }

            Gfx.roundOutlineSpecular(
               var1,
               var4,
               -2.0F,
               var6,
               var7 + 2.0F,
               var10,
               0.95F,
               Col.alpha(ThemeRenderer.getReGlassRimTL(), var9),
               Col.alpha(ThemeRenderer.getReGlassRimTR(), var9),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var9),
               Col.alpha(ThemeRenderer.getReGlassRimBR(), var9)
            );
            float var17 = 4.0F;
            if (var4 > var17 && var4 + var6 + var17 < this.width) {
               Gfx.rect(var1, var4 - var17, 0.0F, var17, 2.0F, Col.alpha(var12, var9 * 0.85F));
               Gfx.rect(var1, var4 + var6, 0.0F, var17, 2.0F, Col.alpha(var12, var9 * 0.85F));
            }
         } else {
            ThemeRenderer.drawPanel(var1, var4, 0.0F, var6, var7, var10, var9);
            Gfx.rect(var1, var4 + 1.0F, 0.0F, var6 - 2.0F, Math.min(var7 * 0.35F, 8.0F), Col.alpha(ThemeRenderer.getPanelBg(), var9 * 0.92F));
         }

         if (var2 != null && DimensionUiFrames.isThemed(var2.streamFrame())) {
            DimensionUiFrames.drawFrameOverlay(var1, var2.streamFrame(), var4, -2.0F, var6, var7 + 2.0F, var10, 1.0F, var9, 0, true, true);
         }
      }
   }

   private void renderHeader(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, LZConfig var9, StreamBridgeManager var10
   ) {
      float var11 = var3 + 6.0F;
      boolean var12 = var10.isAnyConnected();
      boolean var13 = var10.isAnyRunning();
      double var14 = 0.6 + 0.4 * Math.sin(Anim.seconds() * 4.2);
      int var16 = var12 ? -12985974 : (var13 ? -20448 : ThemeRenderer.getAccent());
      float var17 = var2 + var5 + 4.0F;
      float var18 = var11 + 7.5F;
      boolean var19 = ThemeRenderer.isFoxGlass();
      if (var19) {
         float var20 = Math.max(0.1F, TopBar.foxEventPulse());
         FoxCollabArt.drawFoxHeadIcon(var1, var17, var18, 10.0F, var20, -38118, var8);
      } else {
         Gfx.circle(var1, var17, var18, 6.2F * (float)(0.85 + 0.15 * var14), Col.alpha(var16, var8 * 0.22F));
         Icons.draw(var1, "stream", var17, var18, 9.2F, Col.alpha(var16, var8));
      }

      float var41 = var17 + 10.0F;
      Gfx.text(var1, "STREAMER MODE", Ui.FB, var41, var11 + 3.5F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
      float var21 = 16.0F;
      float var22 = 15.0F;
      float var23 = var2 + var4 - var5 - var21;
      boolean var25 = Ui.inside(var6, var7, var23, var11, var21, var22);
      ThemeRenderer.drawPill(var1, var23, var11, var21, var22, ThemeRenderer.radius(7.5F, 2.5F), false, var25, var8);
      Gfx.textCentered(
         var1, "\u00d7", Ui.FB, var23 + var21 * 0.5F, var11 + 3.2F, 8.0F, Col.alpha(var25 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var8)
      );
      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var23, var11, var21, var22, this::onClose));
      boolean var26 = var9 != null && var9.streamBridgeEnabled;
      String var27 = var26 ? "HUD: ON" : "HUD: OFF";
      float var28 = Gfx.textWidth(var27, Ui.FB, 6.1F) + 18.0F;
      float var29 = var23 - var28 - 4.0F;
      boolean var30 = Ui.inside(var6, var7, var29, var11, var28, var22);
      ThemeRenderer.drawPill(var1, var29, var11, var28, var22, ThemeRenderer.radius(7.5F, 2.5F), var26, var30, var8);
      int var31 = var26 ? -13315175 : -7035976;
      Gfx.circle(var1, var29 + 6.5F, var11 + var22 * 0.5F, 2.1F, Col.alpha(var31, var8));
      int var32 = var26 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted();
      Gfx.text(var1, var27, Ui.FB, var29 + 11.5F, var11 + 4.4F, 6.1F, Col.alpha(var32, var8));
      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var29, var11, var28, var22, () -> {
         if (var9 != null) {
            var9.streamBridgeEnabled = !var9.streamBridgeEnabled;
            if (!var9.streamBridgeEnabled) {
               StreamHudRenderer.clearAll();
            }

            ConfigManager.save();
            this.setFeedback(var9.streamBridgeEnabled ? "Master Stream HUD Aktif" : "Master Stream HUD Nonaktif", false);
            UiSounds.play(var9.streamBridgeEnabled ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.05F);
         }
      }));
      float var33 = var41 + Gfx.textWidth("STREAMER MODE", Ui.FB, 7.6F) + 6.0F;
      float var34 = var29 - var33 - 6.0F;
      if (var34 > 36.0F) {
         long var35 = System.currentTimeMillis();
         if (!this.feedbackMsg.isEmpty() && var35 < this.feedbackUntilMs) {
            int var43 = this.feedbackError ? -38022 : -11344472;
            String var45 = Gfx.ellipsize(this.feedbackMsg, Ui.FB, 5.9F, var34 - 8.0F);
            Gfx.text(var1, var45, Ui.FB, var33, var11 + 4.4F, 5.9F, Col.alpha(var43, var8));
         } else if (var19 && var34 >= FoxCollabArt.measureCollabBadgeW("LyricsZymu \u00d7 Ozy") + 6.0F) {
            float var42 = FoxCollabArt.measureCollabBadgeW("LyricsZymu \u00d7 Ozy");
            FoxCollabArt.drawCollabBadge(var1, var33, var11 + 0.8F, 13.5F, "LyricsZymu \u00d7 Ozy", var8);
            float var44 = var34 - var42 - 6.0F;
            if (var44 > 36.0F) {
               StreamLiveMetrics var39 = var10.metrics();
               String var40 = "\u2665 " + var39.likeText() + " \u00b7 " + var39.viewerText();
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var40, Ui.F, 5.9F, var44),
                  Ui.F,
                  var33 + var42 + 5.0F,
                  var11 + 4.5F,
                  5.9F,
                  Col.alpha(ThemeRenderer.getAccentSecondary(), var8 * 0.9F)
               );
            }
         } else {
            StreamLiveMetrics var37 = var10.metrics();
            String var38 = "\u2665 " + var37.likeText() + " \u00b7 " + var37.viewerText();
            Gfx.text(var1, Gfx.ellipsize(var38, Ui.F, 5.9F, var34), Ui.F, var33, var11 + 4.5F, 5.9F, Col.alpha(ThemeRenderer.getAccentSecondary(), var8 * 0.9F));
         }
      }
   }

   private void renderTabBar(GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, StreamBridgeManager var8) {
      int var9 = TAB_LABELS.length;
      float var10 = 3.5F;
      float var11 = (var4 - var10 * (var9 - 1)) / var9;
      float var12 = 18.0F;
      float var13 = ThemeRenderer.radius(6.5F, 2.5F);

      for (int var14 = 0; var14 < var9; var14++) {
         float var15 = var2 + var14 * (var11 + var10);
         boolean var16 = this.activeTab == var14;
         boolean var17 = Ui.inside(var5, var6, var15, var3, var11, var12);
         ThemeRenderer.drawPill(var1, var15, var3, var11, var12, var13, var16, var17, var7);

         BridgeStatus var18 = switch (var14) {
            case 0 -> var8.tiktok().status();
            case 1 -> var8.youtube().status();
            case 2 -> var8.saweria().status();
            case 3 -> var8.sociaBuzz().status();
            default -> null;
         };
         float var19 = var15 + var11 * 0.5F;
         if (var18 != null) {
            int var20 = switch (var18) {
               case CONNECTED -> -12985974;
               case CONNECTING, RECONNECTING -> -20448;
               case ERROR -> -41364;
               default -> var16 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted();
            };
            float var21 = var18 == BridgeStatus.DISCONNECTED ? 1.4F : 2.0F;
            Gfx.circle(var1, var15 + 6.0F, var3 + var12 * 0.5F, var21, Col.alpha(var20, var7 * (var18 == BridgeStatus.DISCONNECTED ? 0.55F : 1.0F)));
            var19 += 2.2F;
         }

         int var23 = var16 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getPillText(false);
         String var24 = Gfx.ellipsize(TAB_LABELS[var14], Ui.FB, 5.9F, var11 - (var18 != null ? 12.0F : 6.0F));
         Gfx.textCentered(var1, var24, Ui.FB, var19, var3 + 5.8F, 5.9F, Col.alpha(var23, var7));
         int var22 = var14;
         this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var15, var3, var11, var12, () -> {
            if (this.activeTab != var22) {
               this.activeTab = var22;
               persistedTab = var22;
               this.focusedField = 0;
               this.selectAll = false;
            }
         }));
      }
   }

   private void renderTikTokTab(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10, StreamBridgeManager var11
   ) {
      boolean var12 = var10 != null && var10.streamTiktokLocalMode;
      BridgeStatus var13 = var11.tiktok().status();
      String var14 = var12 ? "Mode: Local Bridge" : "Mode: @Username";
      float var15 = Math.min(var4 * 0.54F, Gfx.textWidth(var14, Ui.FB, 6.1F) + 16.0F);
      boolean var16 = Ui.inside(var6, var7, var2, var3, var15, 16.0F);
      ThemeRenderer.drawPill(var1, var2, var3, var15, 16.0F, ThemeRenderer.radius(8.0F, 2.5F), var12, var16, var8);
      Gfx.textCentered(
         var1,
         Gfx.ellipsize(var14, Ui.FB, 6.1F, var15 - 8.0F),
         Ui.FB,
         var2 + var15 * 0.5F,
         var3 + 4.8F,
         6.1F,
         Col.alpha(ThemeRenderer.getPillText(var12), var8)
      );
      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var2, var3, var15, 16.0F, () -> {
         if (var10 != null) {
            var10.streamTiktokLocalMode = !var10.streamTiktokLocalMode;
            var10.streamTiktokTarget = StreamBridgeManager.resolveTikTokTarget(var10);
            ConfigManager.save();
            this.selectAll = false;
            this.setFeedback(var10.streamTiktokLocalMode ? "Mode Local Bridge" : "Mode @Username", false);
         }
      }));
      this.drawStatusPill(var1, var2 + var4, var3 + 1.0F, var13, var8);
      float var17 = var3 + 21.0F;
      float var18 = 46.0F;
      float var19 = var4 - var18 - 5.0F;
      String var20 = var12 ? "ws://localhost:21213" : "@username TikTok target";
      this.drawTextInput(var1, 1, var2, var17, var19, 19.0F, var20, false, var6, var7, var8);
      this.drawActionPill(var1, var2 + var19 + 5.0F, var17, var18, 19.0F, "Paste", false, false, var6, var7, var8, () -> {
         String var1x = clipboardGet();
         if (!var1x.isEmpty()) {
            this.setFieldValue(1, var1x);
            ConfigManager.save();
            this.setFeedback("Target TikTok ditempel", false);
         }
      });
      String var21 = formatStatusLine(
         var13, var11.tiktok().statusMessage(), var12 ? "Bridge lokal ws://localhost:21213" : "Masukkan @username TikTok lalu Connect"
      );
      Gfx.text(var1, Gfx.ellipsize(var21, Ui.F, 6.1F, var4), Ui.F, var2 + 2.0F, var17 + 23.0F, 6.1F, Col.alpha(statusColor(var13), var8));
      boolean var22 = var11.tiktok().isRunning();
      float var23 = var17 + 36.0F;
      String var24 = var22 ? "Disconnect TikTok" : "Connect TikTok";
      this.drawActionPill(var1, var2, var23, var4, 21.0F, var24, !var22, var22, var6, var7, var8, () -> {
         if (var11.tiktok().isRunning()) {
            var11.disconnectTikTok();
            this.setFeedback("TikTok diputuskan", false);
         } else {
            this.connectTikTokFromField();
         }
      });
   }

   private void renderYouTubeTab(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10, StreamBridgeManager var11
   ) {
      BridgeStatus var12 = var11.youtube().status();
      Gfx.text(var1, "YouTube Live Chat", Ui.FB, var2 + 2.0F, var3 + 4.0F, 7.6F, Col.alpha(-46261, var8));
      this.drawStatusPill(var1, var2 + var4, var3 + 1.0F, var12, var8);
      float var13 = var3 + 21.0F;
      float var14 = 46.0F;
      float var15 = var4 - var14 - 5.0F;
      this.drawTextInput(var1, 2, var2, var13, var15, 19.0F, "@handle, Live Video ID, atau URL", false, var6, var7, var8);
      this.drawActionPill(var1, var2 + var15 + 5.0F, var13, var14, 19.0F, "Paste", false, false, var6, var7, var8, () -> {
         String var1x = clipboardGet();
         if (!var1x.isEmpty()) {
            this.setFieldValue(2, var1x);
            ConfigManager.save();
            this.setFeedback("Target YouTube ditempel", false);
         }
      });
      String var16 = formatStatusLine(var12, var11.youtube().statusMessage(), "Masukkan @handle / Video ID siaran langsung");
      Gfx.text(var1, Gfx.ellipsize(var16, Ui.F, 6.1F, var4), Ui.F, var2 + 2.0F, var13 + 23.0F, 6.1F, Col.alpha(statusColor(var12), var8));
      boolean var17 = var11.youtube().isRunning();
      float var18 = var13 + 36.0F;
      String var19 = var17 ? "Disconnect YouTube" : "Connect YouTube";
      this.drawActionPill(var1, var2, var18, var4, 21.0F, var19, !var17, var17, var6, var7, var8, () -> {
         if (var11.youtube().isRunning()) {
            var11.disconnectYouTube();
            this.setFeedback("YouTube diputuskan", false);
         } else {
            this.connectYouTubeFromField();
         }
      });
   }

   private void renderSaweriaTab(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10, StreamBridgeManager var11
   ) {
      BridgeStatus var12 = var11.saweria().status();
      int var13 = var10 != null && var10.streamSaweriaPort >= 1024 && var10.streamSaweriaPort <= 65535 ? var10.streamSaweriaPort : 21214;
      String var14 = "http://localhost:" + var13 + "/saweria";
      Gfx.text(var1, "Saweria Stream Key / Webhook", Ui.FB, var2 + 2.0F, var3 + 4.0F, 7.3F, Col.alpha(-20949, var8));
      this.drawStatusPill(var1, var2 + var4, var3 + 1.0F, var12, var8);
      float var15 = var3 + 21.0F;
      float var16 = 42.0F;
      float var17 = 44.0F;
      float var18 = var4 - var16 - var17 - 10.0F;
      this.drawTextInput(
         var1, 3, var2, var15, var18, 19.0F, "Stream Key / Webhook Saweria (\u2022\u2022\u2022\u2022)", !this.revealSaweriaKey, var6, var7, var8
      );
      this.drawActionPill(
         var1,
         var2 + var18 + 5.0F,
         var15,
         var16,
         19.0F,
         this.revealSaweriaKey ? "Tutup" : "Lihat",
         this.revealSaweriaKey,
         false,
         var6,
         var7,
         var8,
         () -> this.revealSaweriaKey = !this.revealSaweriaKey
      );
      this.drawActionPill(var1, var2 + var18 + var16 + 10.0F, var15, var17, 19.0F, "Paste", false, false, var6, var7, var8, () -> {
         String var1x = clipboardGet();
         if (!var1x.isEmpty()) {
            this.setFieldValue(3, var1x);
            ConfigManager.save();
            this.setFeedback("Key / Webhook ditempel", false);
         }
      });
      String var19 = var14 + "  \u00b7  " + formatStatusLine(var12, var11.saweria().statusMessage(), "Siap menerima donasi Saweria");
      Gfx.text(var1, Gfx.ellipsize(var19, Ui.F, 6.0F, var4), Ui.F, var2 + 2.0F, var15 + 23.0F, 6.0F, Col.alpha(statusColor(var12), var8));
      float var20 = var15 + 36.0F;
      float var21 = 74.0F;
      this.drawActionPill(var1, var2, var20, var21, 21.0F, "Salin URL", false, false, var6, var7, var8, () -> {
         clipboardSet(var14);
         this.setFeedback("URL disalin", false);
      });
      boolean var22 = var11.saweria().isRunning();
      float var23 = var2 + var21 + 6.0F;
      float var24 = var4 - var21 - 6.0F;
      this.drawActionPill(var1, var23, var20, var24, 21.0F, var22 ? "Disconnect Saweria" : "Connect Saweria", !var22, var22, var6, var7, var8, () -> {
         if (var11.saweria().isRunning()) {
            var11.stopSaweria();
            this.setFeedback("Saweria dimatikan", false);
         } else {
            this.connectSaweriaFromField();
         }
      });
   }

   private void renderSociaBuzzTab(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10, StreamBridgeManager var11
   ) {
      BridgeStatus var12 = var11.sociaBuzz().status();
      Gfx.text(var1, "SociaBuzz Tribe Overlay", Ui.FB, var2 + 2.0F, var3 + 4.0F, 7.3F, Col.alpha(-8996822, var8));
      this.drawStatusPill(var1, var2 + var4, var3 + 1.0F, var12, var8);
      float var13 = var3 + 21.0F;
      float var14 = 42.0F;
      float var15 = 44.0F;
      float var16 = var4 - var14 - var15 - 10.0F;
      this.drawTextInput(
         var1, 4, var2, var13, var16, 19.0F, "Link Overlay / Token SociaBuzz (\u2022\u2022\u2022\u2022)", !this.revealSociaBuzzUrl, var6, var7, var8
      );
      this.drawActionPill(
         var1,
         var2 + var16 + 5.0F,
         var13,
         var14,
         19.0F,
         this.revealSociaBuzzUrl ? "Tutup" : "Lihat",
         this.revealSociaBuzzUrl,
         false,
         var6,
         var7,
         var8,
         () -> this.revealSociaBuzzUrl = !this.revealSociaBuzzUrl
      );
      this.drawActionPill(var1, var2 + var16 + var14 + 10.0F, var13, var15, 19.0F, "Paste", false, false, var6, var7, var8, () -> {
         String var1x = clipboardGet();
         if (!var1x.isEmpty()) {
            this.setFieldValue(4, var1x);
            ConfigManager.save();
            this.setFeedback("Link Overlay SociaBuzz ditempel", false);
         }
      });
      String var17 = this.sociaBuzzUrlInput.isBlank()
         ? "Masukkan Link Overlay / Token Tribe SociaBuzz"
         : "Target: "
            + SociaBuzzBridge.maskSecret(this.sociaBuzzUrlInput)
            + "  \u00b7  "
            + formatStatusLine(var12, var11.sociaBuzz().statusMessage(), "Siap menerima donasi & !sr");
      Gfx.text(var1, Gfx.ellipsize(var17, Ui.F, 6.0F, var4), Ui.F, var2 + 2.0F, var13 + 23.0F, 6.0F, Col.alpha(statusColor(var12), var8));
      float var18 = var13 + 36.0F;
      float var19 = 104.0F;
      this.drawActionPill(var1, var2, var18, var19, 21.0F, "Tes Donasi SociaBuzz", false, false, var6, var7, var8, () -> {
         if (var11.triggerSociaBuzzTestDonation()) {
            this.setFeedback("Tes Donasi SociaBuzz dikirim!", false);
         } else {
            this.setFeedback("Gagal mengirim tes donasi", true);
         }
      });
      boolean var20 = var11.sociaBuzz().isRunning();
      float var21 = var2 + var19 + 6.0F;
      float var22 = var4 - var19 - 6.0F;
      this.drawActionPill(var1, var21, var18, var22, 21.0F, var20 ? "Disconnect SociaBuzz" : "Connect SociaBuzz", !var20, var20, var6, var7, var8, () -> {
         if (var11.sociaBuzz().isRunning()) {
            var11.disconnectSociaBuzz();
            this.setFeedback("SociaBuzz diputuskan", false);
         } else {
            this.connectSociaBuzzFromField();
         }
      });
   }

   private void renderHudChatTab(GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10) {
      Gfx.text(var1, "Gaya UI Chat Live", Ui.FB, var2 + 2.0F, var3 + 4.0F, 7.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
      boolean var11 = var10 != null && var10.streamChat3dMode;
      float var12 = 58.0F;
      float var13 = var2 + var4 - var12;
      float var14 = var13 - var12 - 4.0F;
      this.drawActionPill(var1, var14, var3, var12, 15.5F, "2D HUD", !var11, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamChat3dMode = false;
            ConfigManager.save();
            this.setFeedback("Mode Chat: 2D HUD", false);
         }
      });
      this.drawActionPill(var1, var13, var3, var12, 15.5F, "3D World", var11, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamChat3dMode = true;
            ConfigManager.save();
            this.setFeedback("Mode Chat: 3D World", false);
         }
      });
      LZConfig.StreamChatUiStyle var15 = var10 != null ? var10.chatUiStyle() : LZConfig.StreamChatUiStyle.RE_GLASS_CARD;
      LZConfig.StreamChatUiStyle[] var16 = LZConfig.StreamChatUiStyle.values();
      float var17 = 5.0F;
      float var18 = (var4 - var17) * 0.5F;
      float var19 = var3 + 19.0F;
      float var20 = 18.0F;

      for (int var21 = 0; var21 < var16.length; var21++) {
         int var22 = var21 % 2;
         int var23 = var21 / 2;
         float var24 = var2 + var22 * (var18 + var17);
         float var25 = var19 + var23 * (var20 + 4.0F);
         LZConfig.StreamChatUiStyle var26 = var16[var21];
         boolean var27 = var15 == var26;
         this.drawActionPill(var1, var24, var25, var18, var20, var26.label, var27, false, var6, var7, var8, () -> {
            if (var10 != null) {
               var10.streamChatUiStyle = var26;
               var10.streamChatHud = true;
               ConfigManager.save();
               this.setFeedback("Gaya: " + var26.label, false);
            }
         });
      }

      float var35 = var19 + var20 * 2.0F + 10.0F;
      int var36 = var10 != null ? Math.max(15, Math.min(180, var10.streamChatDurationSec <= 0 ? 90 : var10.streamChatDurationSec)) : 90;
      float var37 = (var36 - 15) / 165.0F;
      this.drawCompactSlider(var1, var2, var35, var18, "Durasi Chat", var36 + "d", var37, this.draggingDurationSlider, var8);
      this.durSliderX = var2;
      this.durSliderY = var35 + 6.0F;
      this.durSliderW = var18;
      this.durSliderH = 16.0F;
      float var38 = var10 != null ? Math.max(0.25F, Math.min(1.0F, var10.streamHudOpacity)) : 0.92F;
      float var39 = (var38 - 0.25F) / 0.75F;
      float var40 = var2 + var18 + var17;
      this.drawCompactSlider(var1, var40, var35, var18, "Opasitas HUD", Math.round(var38 * 100.0F) + "%", var39, this.draggingOpacitySlider, var8);
      this.opSliderX = var40;
      this.opSliderY = var35 + 6.0F;
      this.opSliderW = var18;
      this.opSliderH = 16.0F;
      float var41 = var35 + 24.0F;
      boolean var28 = var10 == null || var10.streamChatHud;
      this.drawTogglePill(var1, var2, var41, var18, 20.0F, "Overlay Chat", var28, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamChatHud = !var10.streamChatHud;
            ConfigManager.save();
         }
      });
      this.drawActionPill(var1, var2 + var18 + var17, var41, var18, 20.0F, "Atur Posisi (HUD Editor)", true, false, var6, var7, var8, () -> {
         ConfigManager.save();
         if (this.minecraft != null) {
            this.minecraft.setScreen(new HudEditorScreen(this));
         }
      });
      float var29 = var41 + 23.5F;
      LZConfig.UiFrameTheme var30 = var10 != null ? var10.streamFrame() : LZConfig.UiFrameTheme.DEFAULT;
      boolean var31 = DimensionUiFrames.isThemed(var30);
      float var32 = var31 ? 52.0F : 0.0F;
      float var33 = var31 ? var4 - var32 - 5.0F : var4;
      String var34 = "Bingkai UI: " + DimensionUiFrames.shortLabel(var30);
      this.drawActionPill(var1, var2, var29, var33, 18.0F, var34, var31, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamUiFrame = var10.streamFrame().next();
            ConfigManager.save();
            this.setFeedback("Bingkai: " + DimensionUiFrames.shortLabel(var10.streamFrame()), false);
         }
      });
      Gfx.circle(var1, var2 + 10.0F, var29 + 9.0F, 2.6F, Col.alpha(DimensionUiFrames.accentColor(var30), var8));
      if (var31) {
         this.drawActionPill(var1, var2 + var33 + 5.0F, var29, var32, 18.0F, "Reset", false, false, var6, var7, var8, () -> {
            if (var10 != null) {
               var10.streamUiFrame = LZConfig.UiFrameTheme.DEFAULT;
               ConfigManager.save();
               this.setFeedback("Bingkai: Tema Bawaan", false);
            }
         });
      }
   }

   private void renderAudioTab(
      GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, UiTheme var9, LZConfig var10, StreamBridgeManager var11
   ) {
      boolean var12 = var10 == null || var10.streamNotifSoundEnabled;
      float var13 = StreamSoundLibrary.resolveVolume(var10);
      float var14 = Math.min(118.0F, var4 * 0.36F);
      this.drawTogglePill(var1, var2, var3 + 1.0F, var14, 20.0F, "Notif Sound", var12, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamNotifSoundEnabled = !var10.streamNotifSoundEnabled;
            ConfigManager.save();
            this.setFeedback(var10.streamNotifSoundEnabled ? "Suara Notif ON" : "Suara Notif OFF", false);
         }
      });
      float var15 = var2 + var14 + 8.0F;
      float var16 = var4 - var14 - 8.0F;
      this.drawCompactSlider(var1, var15, var3, var16, "Volume Notif", Math.round(var13 * 100.0F) + "%", var13, this.draggingVolumeSlider, var8);
      this.volSliderX = var15;
      this.volSliderY = var3 + 6.0F;
      this.volSliderW = var16;
      this.volSliderH = 16.0F;
      float var17 = var3 + 27.0F;
      float var18 = 86.0F;
      float var19 = var4 - var18 - 6.0F;
      String var20 = var10 != null ? var10.streamCustomNotifSound : "";
      String var21 = "Sound: " + StreamSoundLibrary.displayLabel(var20);
      this.drawActionPill(var1, var2, var17, var19, 20.0F, var21, false, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamCustomNotifSound = StreamSoundLibrary.cycleNextSound(var10.streamCustomNotifSound);
            ConfigManager.save();
            this.setFeedback("Sound: " + StreamSoundLibrary.displayLabel(var10.streamCustomNotifSound), false);
         }
      });
      this.drawActionPill(var1, var2 + var19 + 6.0F, var17, var18, 20.0F, "Tes Suara Notif", true, false, var6, var7, var8, () -> {
         StreamSoundLibrary.playPreview(var10 != null ? var10.streamCustomNotifSound : "");
         this.setFeedback("Tes OpenAL 2D Sound", false);
      });
      float var22 = var17 + 26.0F;
      StreamRequestManager var23 = var11.requests();
      int var24 = var23 != null ? var23.queuedCount() : 0;
      String var25 = "Filter !sr";
      String var26 = var23 != null && var23.hasActiveRequest()
         ? "Req: " + var23.currentRequesterName() + (var24 > 0 ? " (+" + var24 + ")" : "")
         : (var24 > 0 ? "Antrean !sr: " + var24 + " lagu" : "Siap menerima !sr");
      Gfx.text(var1, var25, Ui.FB, var2 + 2.0F, var22, 6.7F, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
      float var27 = Math.max(40.0F, var4 - Gfx.textWidth(var25, Ui.FB, 6.7F) - 10.0F);
      String var28 = Gfx.ellipsize(var26, Ui.F, 6.1F, var27);
      float var29 = Gfx.textWidth(var28, Ui.F, 6.1F);
      Gfx.text(var1, var28, Ui.F, var2 + var4 - var29 - 2.0F, var22 + 0.5F, 6.1F, Col.alpha(ThemeRenderer.getAccentSecondary(), var8 * 0.92F));
      float var30 = var22 + 12.0F;
      float var31 = 72.0F;
      float var32 = var4 - var31 - 6.0F;
      float var33 = 4.0F;
      float var34 = (var32 - var33 * 2.0F) / 3.0F;
      RequestAccessMode var35 = var10 != null && var10.streamRequestAccess != null ? var10.streamRequestAccess : RequestAccessMode.ALL;
      this.drawActionPill(var1, var2, var30, var34, 20.0F, "Semua", var35 == RequestAccessMode.ALL, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamRequestAccess = RequestAccessMode.ALL;
            ConfigManager.save();
            this.setFeedback("!sr: Semua Penonton", false);
         }
      });
      this.drawActionPill(var1, var2 + var34 + var33, var30, var34, 20.0F, "Follower", var35 == RequestAccessMode.SUB_AND_VIP, false, var6, var7, var8, () -> {
         if (var10 != null) {
            var10.streamRequestAccess = RequestAccessMode.SUB_AND_VIP;
            ConfigManager.save();
            this.setFeedback("!sr: Khusus Follower", false);
         }
      });
      this.drawActionPill(
         var1, var2 + (var34 + var33) * 2.0F, var30, var34, 20.0F, "Gifter", var35 == RequestAccessMode.DONOR_ONLY, false, var6, var7, var8, () -> {
            if (var10 != null) {
               var10.streamRequestAccess = RequestAccessMode.DONOR_ONLY;
               ConfigManager.save();
               this.setFeedback("!sr: Khusus Gifter", false);
            }
         }
      );
      this.drawActionPill(var1, var2 + var32 + 6.0F, var30, var31, 20.0F, "Skip Lagu", false, true, var6, var7, var8, () -> {
         if (var23 != null) {
            var23.skipCurrentRequest();
            this.setFeedback("Melewati lagu aktif", false);
         }
      });
      float var36 = var30 + 24.0F;
      int var37 = var11.requestBlacklist().getKeywords().size();
      String var38 = "Blacklist Judul !sr (" + var37 + " kata)";
      this.drawActionPill(var1, var2, var36, var4, 18.0F, var38, false, false, var6, var7, var8, () -> {
         ConfigManager.save();
         if (this.minecraft != null) {
            this.minecraft.setScreen(new StreamBridgeScreen(this));
         }
      });
   }

   private void drawCompactSlider(GuiGraphics var1, float var2, float var3, float var4, String var5, String var6, float var7, boolean var8, float var9) {
      Gfx.text(var1, var5, Ui.FB, var2 + 1.0F, var3, 6.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      float var10 = Gfx.textWidth(var6, Ui.FB, 6.2F);
      Gfx.text(var1, var6, Ui.FB, var2 + var4 - var10 - 1.0F, var3, 6.2F, Col.alpha(ThemeRenderer.getAccent(), var9));
      float var11 = var3 + 11.0F;
      float var12 = 4.0F;
      float var13 = Math.max(0.0F, Math.min(1.0F, var7));
      float var14 = Math.max(var12, var4 * var13);
      Gfx.round(var1, var2, var11, var4, var12, ThemeRenderer.radius(2.0F, 1.0F), Col.alpha(ThemeRenderer.getTrackBg(), var9));
      Gfx.roundGradient(
         var1,
         var2,
         var11,
         var14,
         var12,
         ThemeRenderer.radius(2.0F, 1.0F),
         Col.alpha(ThemeRenderer.getAccent(), var9),
         Col.alpha(ThemeRenderer.getAccentSecondary(), var9)
      );
      float var15 = var2 + var4 * var13;
      float var16 = var11 + var12 * 0.5F;
      if (!Gfx.isUltraPerf()) {
         Gfx.glow(var1, var15 - 3.5F, var16 - 3.5F, 7.0F, 7.0F, 3.5F, 2.5F, Col.alpha(ThemeRenderer.getAccent(), var9 * 0.45F));
      }

      Gfx.circle(var1, var15, var16, var8 ? 4.2F : 3.3F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
   }

   private void drawTextInput(
      GuiGraphics var1, int var2, float var3, float var4, float var5, float var6, String var7, boolean var8, int var9, int var10, float var11
   ) {
      boolean var12 = this.focusedField == var2;
      boolean var13 = Ui.inside(var9, var10, var3, var4, var5, var6);
      float var14 = ThemeRenderer.radius(6.0F, 2.0F);
      Gfx.round(var1, var3, var4, var5, var6, var14, Col.alpha(ThemeRenderer.getInputBg(), var11));
      int var15 = var12 ? ThemeRenderer.getAccent() : (var13 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getDividerColor());
      Gfx.roundOutline(var1, var3, var4, var5, var6, var14, var12 ? 1.0F : 0.65F, Col.alpha(var15, var11));
      String var16 = this.getFieldValue(var2);
      boolean var17 = var16.isEmpty();
      String var18 = var17 ? var7 : (var8 ? maskBullets(var16.length()) : var16);
      float var19 = Gfx.textWidth(var18, Ui.F, 7.0F);
      if (var12 && this.selectAll && !var17) {
         Gfx.round(var1, var3 + 5.0F, var4 + 3.0F, Math.min(var5 - 10.0F, var19 + 2.0F), var6 - 6.0F, 2.0F, Col.alpha(ThemeRenderer.getAccent(), var11 * 0.45F));
      }

      String var20 = Gfx.ellipsize(var18, Ui.F, 7.0F, var5 - 12.0F);
      if (!var17 && var19 > var5 - 12.0F) {
         int var21 = Math.max(4, var18.length() / 2);

         while (var21 < var18.length() && Gfx.textWidth(var18.substring(var18.length() - var21), Ui.F, 7.0F) < var5 - 14.0F) {
            var21++;
         }

         var20 = var18.substring(Math.max(0, var18.length() - var21 + 1));
      }

      Gfx.text(
         var1,
         var20,
         Ui.F,
         var3 + 6.0F,
         var4 + (var6 - 7.0F) * 0.5F,
         7.0F,
         Col.alpha(var17 ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var11)
      );
      if (var12 && !this.selectAll && System.currentTimeMillis() / 500L % 2L == 0L) {
         float var22 = var17 ? 0.0F : Gfx.textWidth(var20, Ui.F, 7.0F);
         Gfx.rect(var1, Math.min(var3 + var5 - 5.0F, var3 + 6.0F + var22 + 1.0F), var4 + 4.0F, 0.9F, var6 - 8.0F, Col.alpha(ThemeRenderer.getAccent(), var11));
      }

      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var3, var4, var5, var6, () -> {
         if (this.focusedField != var2) {
            this.selectAll = false;
         }

         this.focusedField = var2;
      }));
   }

   private void drawActionPill(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      float var5,
      String var6,
      boolean var7,
      boolean var8,
      int var9,
      int var10,
      float var11,
      Runnable var12
   ) {
      boolean var13 = Ui.inside(var9, var10, var2, var3, var4, var5);
      float var14 = ThemeRenderer.radius(var5 * 0.48F, 2.5F);
      if (var8) {
         Gfx.round(var1, var2, var3, var4, var5, var14, Col.alpha(ThemeRenderer.getDangerBg(var13), var11));
         Gfx.roundOutline(var1, var2, var3, var4, var5, var14, 0.7F, Col.alpha(ThemeRenderer.getDangerBorder(), var11));
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var6, Ui.FB, 6.4F, var4 - 8.0F),
            Ui.FB,
            var2 + var4 * 0.5F,
            var3 + (var5 - 6.4F) * 0.5F - 0.2F,
            6.4F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var11)
         );
      } else {
         ThemeRenderer.drawPill(var1, var2, var3, var4, var5, var14, var7, var13, var11);
         int var15 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getPillText(false);
         Gfx.textCentered(
            var1, Gfx.ellipsize(var6, Ui.FB, 6.4F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.4F) * 0.5F - 0.2F, 6.4F, Col.alpha(var15, var11)
         );
      }

      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var2, var3, var4, var5, var12));
   }

   private void drawTogglePill(
      GuiGraphics var1, float var2, float var3, float var4, float var5, String var6, boolean var7, int var8, int var9, float var10, Runnable var11
   ) {
      boolean var12 = Ui.inside(var8, var9, var2, var3, var4, var5);
      float var13 = ThemeRenderer.radius(var5 * 0.48F, 2.5F);
      ThemeRenderer.drawPill(var1, var2, var3, var4, var5, var13, var7, var12, var10);
      String var14 = var6 + (var7 ? ": ON" : ": OFF");
      int var15 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted();
      Gfx.textCentered(
         var1, Gfx.ellipsize(var14, Ui.FB, 6.2F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.2F) * 0.5F - 0.2F, 6.2F, Col.alpha(var15, var10)
      );
      this.hitBoxes.add(new DynamicNotchStreamScreen.HitBox(var2, var3, var4, var5, var11));
   }

   private void drawStatusPill(GuiGraphics var1, float var2, float var3, BridgeStatus var4, float var5) {
      int var6 = statusColor(var4);
      float var7 = Gfx.textWidth(var4.label, Ui.FB, 5.8F) + 12.0F;
      float var8 = var2 - var7;
      Gfx.round(var1, var8, var3, var7, 13.5F, ThemeRenderer.radius(6.75F, 2.0F), Col.alpha(var6, var5 * 0.18F));
      Gfx.roundOutline(var1, var8, var3, var7, 13.5F, ThemeRenderer.radius(6.75F, 2.0F), 0.6F, Col.alpha(var6, var5 * 0.72F));
      Gfx.textCentered(var1, var4.label, Ui.FB, var8 + var7 * 0.5F, var3 + 3.6F, 5.8F, Col.alpha(var6, var5));
   }

   private static String maskBullets(int var0) {
      int var1 = Math.max(1, Math.min(28, var0));
      return MASK_BULLETS[var1];
   }

   private static String formatStatusLine(BridgeStatus var0, String var1, String var2) {
      String var3 = var1 == null ? "" : var1.trim();
      if (var0 == BridgeStatus.ERROR) {
         return var3.isEmpty() ? "Error: Koneksi gagal" : (var3.startsWith("Error:") ? var3 : "Error: " + var3);
      } else if (var0 == BridgeStatus.CONNECTING || var0 == BridgeStatus.RECONNECTING) {
         return var3.isEmpty() ? "Connecting..." : var3;
      } else if (var0 == BridgeStatus.CONNECTED) {
         return var3.isEmpty() ? "Connected" : (var3.startsWith("Connected") ? var3 : "Connected \u00b7 " + var3);
      } else {
         return var3.isEmpty() ? var2 : var3;
      }
   }

   private static int statusColor(BridgeStatus var0) {
      return switch (var0) {
         case CONNECTED -> -12985974;
         case CONNECTING, RECONNECTING -> -20448;
         case ERROR -> -41364;
         default -> ThemeRenderer.getTextMuted();
      };
   }

   private String getFieldValue(int var1) {
      LZConfig var2 = ConfigManager.get();
      boolean var3 = var2 != null && var2.streamTiktokLocalMode;

      return switch (var1) {
         case 1 -> var3 ? this.tiktokLocalInput : this.tiktokUserInput;
         case 2 -> this.youtubeInput;
         case 3 -> this.saweriaKeyInput;
         case 4 -> this.sociaBuzzUrlInput;
         default -> "";
      };
   }

   private void setFieldValue(int var1, String var2) {
      String var3 = var2 == null ? "" : var2;
      LZConfig var4 = ConfigManager.get();
      boolean var5 = var4 != null && var4.streamTiktokLocalMode;
      switch (var1) {
         case 1:
            if (var5) {
               this.tiktokLocalInput = var3;
               if (var4 != null) {
                  var4.streamTiktokLocalUrl = var3.trim();
                  var4.streamTiktokTarget = var4.streamTiktokLocalUrl;
               }
            } else {
               this.tiktokUserInput = var3;
               if (var4 != null) {
                  var4.streamTiktokUsername = var3.trim();
                  var4.streamTiktokTarget = var4.streamTiktokUsername;
               }

               StreamBridgeLicenseManager.recalculateActivation();
            }
            break;
         case 2:
            this.youtubeInput = var3;
            if (var4 != null) {
               var4.streamYoutubeTarget = var3.trim();
            }
            break;
         case 3:
            this.saweriaKeyInput = var3;
            if (var4 != null) {
               var4.streamSaweriaKey = var3.trim();
            }
            break;
         case 4:
            this.sociaBuzzUrlInput = var3;
            if (var4 != null) {
               var4.sociaBuzzOverlayUrl = var3.trim();
            }
      }
   }

   private void connectTikTokFromField() {
      LZConfig var1 = ConfigManager.get();
      StreamBridgeManager var2 = StreamBridgeManager.get();
      boolean var3 = var1 != null && var1.streamTiktokLocalMode;
      String var4 = var3 ? this.tiktokLocalInput.trim() : this.tiktokUserInput.trim();
      if (!var3 && StreamBridgeManager.isLocalBridgeTarget(var4)) {
         var3 = true;
         if (var1 != null) {
            var1.streamTiktokLocalMode = true;
         }

         this.tiktokLocalInput = var4;
      }

      if (var4.isEmpty() && var3) {
         var4 = "ws://127.0.0.1:21213";
         this.tiktokLocalInput = var4;
      }

      if (var4.isEmpty()) {
         this.setFeedback("Isi @username TikTok dulu", true);
      } else {
         if (var2.connectTikTokByMode(var3, var4)) {
            this.setFeedback("Connecting TikTok...", false);
         } else {
            String var5 = var2.lastConnectionError();
            this.setFeedback(var5.isEmpty() ? "Aktivasi Zymu Key dulu" : var5, true);
         }
      }
   }

   private void connectYouTubeFromField() {
      String var1 = this.youtubeInput.trim();
      if (var1.isEmpty()) {
         this.setFeedback("Isi @handle / Live ID YouTube", true);
      } else {
         StreamBridgeManager var2 = StreamBridgeManager.get();
         if (var2.connectYouTube(var1)) {
            this.setFeedback("Connecting YouTube...", false);
         } else {
            String var3 = var2.lastConnectionError();
            this.setFeedback(var3.isEmpty() ? "Aktivasi Zymu Key dulu" : var3, true);
         }
      }
   }

   private void connectSaweriaFromField() {
      LZConfig var1 = ConfigManager.get();
      int var2 = var1 != null && var1.streamSaweriaPort >= 1024 && var1.streamSaweriaPort <= 65535 ? var1.streamSaweriaPort : 21214;
      String var3 = this.saweriaKeyInput.trim();
      StreamBridgeManager var4 = StreamBridgeManager.get();
      if (var4.startSaweria(var2, var3)) {
         this.setFeedback("Saweria aktif di port " + (var1 != null ? var1.streamSaweriaPort : var2), false);
      } else {
         String var5 = var4.lastConnectionError();
         this.setFeedback(var5.isEmpty() ? "Aktivasi Zymu Key dulu" : var5, true);
      }
   }

   private void connectSociaBuzzFromField() {
      String var1 = this.sociaBuzzUrlInput.trim();
      if (var1.isEmpty()) {
         this.setFeedback("Isi Link Overlay / Token SociaBuzz", true);
      } else {
         StreamBridgeManager var2 = StreamBridgeManager.get();
         if (var2.connectSociaBuzz(var1)) {
            this.setFeedback("Connecting SociaBuzz...", false);
         } else {
            String var3 = var2.lastConnectionError();
            this.setFeedback(var3.isEmpty() ? "Aktivasi Zymu Key dulu" : var3, true);
         }
      }
   }

   private static String clipboardGet() {
      try {
         Minecraft var0 = Minecraft.getInstance();
         if (var0 != null && var0.keyboardHandler != null) {
            String var1 = var0.keyboardHandler.getClipboard();
            return var1 == null ? "" : var1.trim().replaceAll("[\\r\\n]+", "");
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static void clipboardSet(String var0) {
      try {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null && var1.keyboardHandler != null) {
            var1.keyboardHandler.setClipboard(var0 == null ? "" : var0);
         }
      } catch (Throwable var2) {
      }
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (var1 != null && var1.button() == 0) {
         double var3 = var1.x();
         double var5 = var1.y();
         if (this.durSliderW > 1.0F && Ui.inside(var3, var5, this.durSliderX - 4.0F, this.durSliderY, this.durSliderW + 8.0F, this.durSliderH)) {
            this.draggingDurationSlider = true;
            this.applyDurationDrag(var3);
            UiSounds.play(UiSounds.SLIDER, 1.0F);
            return true;
         } else if (this.opSliderW > 1.0F && Ui.inside(var3, var5, this.opSliderX - 4.0F, this.opSliderY, this.opSliderW + 8.0F, this.opSliderH)) {
            this.draggingOpacitySlider = true;
            this.applyOpacityDrag(var3);
            UiSounds.play(UiSounds.SLIDER, 1.0F);
            return true;
         } else if (this.volSliderW > 1.0F && Ui.inside(var3, var5, this.volSliderX - 4.0F, this.volSliderY, this.volSliderW + 8.0F, this.volSliderH)) {
            this.draggingVolumeSlider = true;
            this.applyVolumeDrag(var3);
            UiSounds.play(UiSounds.SLIDER, 1.0F);
            return true;
         } else if (!Ui.inside(var3, var5, this.panelX - 4.0F, Math.max(0.0F, this.panelY - 4.0F), this.panelW + 8.0F, this.panelH + 8.0F)) {
            this.onClose();
            return true;
         } else {
            int var7 = this.focusedField;
            this.focusedField = 0;
            boolean var8 = false;

            for (int var9 = this.hitBoxes.size() - 1; var9 >= 0; var9--) {
               DynamicNotchStreamScreen.HitBox var10 = this.hitBoxes.get(var9);
               if (Ui.inside(var3, var5, var10.x, var10.y, var10.w, var10.h)) {
                  var8 = true;
                  UiSounds.play(UiSounds.CLICK, 1.08F);
                  var10.action.run();
                  break;
               }
            }

            if (!var8 && var7 != 0) {
               this.selectAll = false;
            }

            return true;
         }
      } else {
         return super.mouseClicked(var1, var2);
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (var1 == null) {
         return false;
      } else if (this.draggingDurationSlider) {
         this.applyDurationDrag(var1.x());
         return true;
      } else if (this.draggingOpacitySlider) {
         this.applyOpacityDrag(var1.x());
         return true;
      } else if (this.draggingVolumeSlider) {
         this.applyVolumeDrag(var1.x());
         return true;
      } else {
         return super.mouseDragged(var1, var2, var4);
      }
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      if (!this.draggingDurationSlider && !this.draggingOpacitySlider && !this.draggingVolumeSlider) {
         return super.mouseReleased(var1);
      } else {
         this.draggingDurationSlider = false;
         this.draggingOpacitySlider = false;
         this.draggingVolumeSlider = false;
         ConfigManager.save();
         return true;
      }
   }

   private void applyDurationDrag(double var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.durSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.durSliderX) / Math.max(1.0, (double)this.durSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         int var5 = 15 + Math.round(var4 * 165.0F / 5.0F) * 5;
         var3.streamChatDurationSec = Math.max(15, Math.min(180, var5));
      }
   }

   private void applyOpacityDrag(double var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.opSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.opSliderX) / Math.max(1.0, (double)this.opSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         float var5 = 0.25F + var4 * 0.75F;
         var3.streamHudOpacity = Math.max(0.25F, Math.min(1.0F, Math.round(var5 * 20.0F) / 20.0F));
      }
   }

   private void applyVolumeDrag(double var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.volSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.volSliderX) / Math.max(1.0, (double)this.volSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         var3.streamNotifSoundVolume = Math.round(var4 * 20.0F) / 20.0F;
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      if (var1 == null) {
         return false;
      } else {
         int var2 = var1.key();
         boolean var3 = (var1.modifiers() & 10) != 0;
         if (this.focusedField != 0) {
            String var4 = this.getFieldValue(this.focusedField);
            if (var3 && var2 == 65) {
               this.selectAll = true;
               return true;
            } else if (!var3 || var2 != 67 && var2 != 88) {
               if (var3 && var2 == 86) {
                  String var5 = clipboardGet();
                  String var6 = (this.selectAll ? "" : var4) + var5;
                  this.setFieldValue(this.focusedField, var6);
                  this.selectAll = false;
                  ConfigManager.save();
                  return true;
               } else if (var2 != 259 && var2 != 261) {
                  if (var2 == 257) {
                     switch (this.focusedField) {
                        case 1:
                           this.connectTikTokFromField();
                           break;
                        case 2:
                           this.connectYouTubeFromField();
                           break;
                        case 3:
                           this.connectSaweriaFromField();
                           break;
                        case 4:
                           this.connectSociaBuzzFromField();
                     }

                     this.focusedField = 0;
                     this.selectAll = false;
                     return true;
                  } else if (var2 == 256) {
                     this.focusedField = 0;
                     this.selectAll = false;
                     return true;
                  } else {
                     return true;
                  }
               } else {
                  if (this.selectAll || var3) {
                     this.setFieldValue(this.focusedField, "");
                  } else if (!var4.isEmpty()) {
                     this.setFieldValue(this.focusedField, var4.substring(0, var4.length() - 1));
                  }

                  this.selectAll = false;
                  ConfigManager.save();
                  return true;
               }
            } else {
               clipboardSet(var4);
               if (var2 == 88) {
                  this.setFieldValue(this.focusedField, "");
                  this.selectAll = false;
               }

               return true;
            }
         } else if (var2 != 256 && (Keys.toggleStreamOverlay == null || !Keys.toggleStreamOverlay.matches(var1))) {
            return super.keyPressed(var1);
         } else {
            this.onClose();
            return true;
         }
      }
   }

   public boolean charTyped(CharacterEvent var1) {
      if (this.focusedField != 0 && var1 != null) {
         String var2 = var1.codepointAsString();
         if (var2 != null && !var2.isEmpty() && !Character.isISOControl(var2.charAt(0))) {
            String var3 = this.selectAll ? "" : this.getFieldValue(this.focusedField);
            this.selectAll = false;
            int var4 = this.focusedField == 4 ? 360 : 220;
            if (var3.length() < var4) {
               this.setFieldValue(this.focusedField, var3 + var2);
               ConfigManager.save();
            }

            return true;
         } else {
            return true;
         }
      } else {
         return super.charTyped(var1);
      }
   }

   public void onClose() {
      if (!this.closing) {
         ConfigManager.save();
         this.closing = true;
         UiSounds.play(UiSounds.CLOSE, 0.98F);
      }
   }

   static {
      StringBuilder var0 = new StringBuilder(28);
      MASK_BULLETS[0] = "";

      for (int var1 = 1; var1 < MASK_BULLETS.length; var1++) {
         var0.append('\u2022');
         MASK_BULLETS[var1] = var0.toString();
      }
   }

   private static final class HitBox {
      final float x;
      final float y;
      final float w;
      final float h;
      final Runnable action;

      HitBox(float var1, float var2, float var3, float var4, Runnable var5) {
         this.x = var1;
         this.y = var2;
         this.w = var3;
         this.h = var4;
         this.action = var5;
      }
   }
}
