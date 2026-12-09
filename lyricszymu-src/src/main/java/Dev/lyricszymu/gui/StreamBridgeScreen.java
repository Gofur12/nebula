package Dev.lyricszymu.gui;

import Dev.lyricszymu.bridge.SociaBuzzBridge;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.theme.DimensionUiFrames;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.StreamHudRenderer;
import Dev.lyricszymu.streambridge.StreamBridgeLicenseManager;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.streambridge.StreamSoundLibrary;
import Dev.lyricszymu.streambridge.ZymuKeyValidator;
import Dev.lyricszymu.streambridge.filtering.RequestBlacklistManager;
import Dev.lyricszymu.streambridge.integration.BridgeStatus;
import Dev.lyricszymu.streambridge.pipeline.StreamLiveMetrics;
import Dev.lyricszymu.streambridge.request.QueuedSongRequest;
import Dev.lyricszymu.streambridge.request.RequestAccessMode;
import Dev.lyricszymu.streambridge.request.StreamRequestManager;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class StreamBridgeScreen extends Screen {
   private static final int FIELD_LICENSE = 1;
   private static final int FIELD_YOUTUBE = 2;
   private static final int FIELD_TIKTOK = 3;
   private static final int FIELD_SAWERIA_PORT = 4;
   private static final int FIELD_BANWORD = 5;
   private static final int FIELD_BLOCK_USER = 6;
   private static final int FIELD_TIKTOK_SIGN = 7;
   private static final int FIELD_SOCIABUZZ = 8;
   private static final int FIELD_REQUEST_BLACKLIST = 9;
   private static final String[] SOURCE_PRIORITIES = new String[]{"YTMUSIC", "SPOTIFY", "LOCAL"};
   private final Screen parent;
   private final List<StreamBridgeScreen.HitBox> hitBoxes = new ArrayList<>(64);
   private float openT;
   private boolean closing;
   private float scroll;
   private float scrollTarget;
   private float maxScroll;
   private float contentHeight;
   private float bodyX;
   private float bodyY;
   private float bodyW;
   private float bodyH;
   private float trackX;
   private float trackY;
   private float trackH;
   private boolean draggingScrollbar;
   private boolean draggingBody;
   private double dragStartY;
   private float dragStartScroll;
   private boolean dragMoved;
   private boolean draggingChatDurationSlider;
   private float durSliderX;
   private float durSliderY;
   private float durSliderW;
   private float durSliderH;
   private boolean draggingNotifVolumeSlider;
   private float notifVolSliderX;
   private float notifVolSliderY;
   private float notifVolSliderW;
   private float notifVolSliderH;
   private int focusedField = 0;
   private boolean selectAll = false;
   private boolean revealSociaBuzzUrl = false;
   private boolean revealZymuKey = false;
   private String licenseInput = "";
   private String youtubeInput = "";
   private String tiktokUserInput = "";
   private String tiktokSignInput = "";
   private String tiktokLocalInput = "ws://localhost:21213";
   private String saweriaPortInput = "21214";
   private String sociaBuzzUrlInput = "";
   private String banwordInput = "";
   private String blockUserInput = "";
   private String requestBlacklistInput = "";
   private String feedbackMsg = "";
   private boolean feedbackError = false;
   private long feedbackUntilMs = 0L;

   public StreamBridgeScreen(Screen var1) {
      super(Component.literal("Stream Bridge"));
      this.parent = var1;
      this.loadInitialBuffers();
   }

   private void loadInitialBuffers() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null) {
         String var2 = var1.zymuKey != null ? ZymuKeyValidator.normalizeKeyInput(var1.zymuKey) : "";
         this.licenseInput = var2;
         this.youtubeInput = var1.streamYoutubeTarget != null ? var1.streamYoutubeTarget : "";
         String var3 = var1.streamTiktokUsername != null ? var1.streamTiktokUsername : "";
         if (var3.isEmpty() && var1.streamTiktokTarget != null && !isLocalBridgeUrl(var1.streamTiktokTarget)) {
            var3 = var1.streamTiktokTarget;
         }

         this.tiktokUserInput = var3;
         this.tiktokSignInput = var1.streamTiktokSignKey != null ? var1.streamTiktokSignKey : "";
         String var4 = var1.streamTiktokLocalUrl != null && !var1.streamTiktokLocalUrl.isBlank() ? var1.streamTiktokLocalUrl : "ws://127.0.0.1:21213";
         if (var1.streamTiktokTarget != null && isLocalBridgeUrl(var1.streamTiktokTarget)) {
            var4 = var1.streamTiktokTarget;
         }

         this.tiktokLocalInput = var4;
         int var5 = var1.streamSaweriaPort >= 1024 && var1.streamSaweriaPort <= 65535 ? var1.streamSaweriaPort : 21214;
         this.saweriaPortInput = Integer.toString(var5);
         this.sociaBuzzUrlInput = var1.sociaBuzzOverlayUrl != null ? var1.sociaBuzzOverlayUrl : "";
      }
   }

   private void flushInputsToConfig() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null) {
         var1.streamYoutubeTarget = this.youtubeInput == null ? "" : this.youtubeInput.trim();
         String var2 = this.tiktokUserInput == null ? "" : this.tiktokUserInput.trim();
         String var3 = this.tiktokSignInput == null ? "" : this.tiktokSignInput.trim();
         String var4 = this.tiktokLocalInput == null ? "" : this.tiktokLocalInput.trim();
         var1.streamTiktokUsername = var2;
         var1.streamTiktokSignKey = var3;
         var1.streamTiktokLocalUrl = var4.isEmpty() ? "ws://127.0.0.1:21213" : var4;
         var1.streamTiktokTarget = var1.streamTiktokLocalMode ? var1.streamTiktokLocalUrl : var2;
         var1.streamSaweriaPort = parsePortOrDefault(this.saweriaPortInput, 21214);
         var1.sociaBuzzOverlayUrl = this.sociaBuzzUrlInput == null ? "" : this.sociaBuzzUrlInput.trim();
         var1.zymuKey = ZymuKeyValidator.normalizeKeyInput(this.licenseInput);
         StreamBridgeLicenseManager.recalculateActivation();
         ConfigManager.save();
      }
   }

   private static boolean isLocalBridgeUrl(String var0) {
      return StreamBridgeManager.isLocalBridgeTarget(var0);
   }

   private static String formatCardStatusLine(BridgeStatus var0, String var1, String var2) {
      String var3 = var1 == null ? "" : var1.trim();
      if (var0 == BridgeStatus.ERROR) {
         if (var3.isEmpty()) {
            return "Error: Koneksi gagal";
         } else {
            return var3.startsWith("Error:") ? var3 : "Error: " + var3;
         }
      } else if (var0 == BridgeStatus.CONNECTING) {
         return var3.isEmpty() ? "Connecting..." : (var3.startsWith("Connecting") ? var3 : "Connecting... (" + var3 + ")");
      } else if (var0 == BridgeStatus.RECONNECTING) {
         return var3.isEmpty() ? "Connecting... (retry)" : var3;
      } else if (var0 == BridgeStatus.CONNECTED) {
         return var3.isEmpty() ? "Connected" : (var3.startsWith("Connected") ? var3 : "Connected \u00b7 " + var3);
      } else {
         return var3.isEmpty() ? var2 : var3;
      }
   }

   private static int cardStatusColor(BridgeStatus var0, UiTheme var1) {
      return switch (var0) {
         case CONNECTED -> -12985974;
         case CONNECTING, RECONNECTING -> -20448;
         case ERROR -> -41364;
         default -> ThemeRenderer.getTextMuted();
      };
   }

   public void init() {
      UiSounds.play(UiSounds.OPEN, 1.05F);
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
      this.feedbackUntilMs = System.currentTimeMillis() + 4500L;
   }

   private String getFieldValue(int var1) {
      LZConfig var2 = ConfigManager.get();
      boolean var3 = var2 != null && var2.streamTiktokLocalMode;

      return switch (var1) {
         case 1 -> this.licenseInput;
         case 2 -> this.youtubeInput;
         case 3 -> var3 ? this.tiktokLocalInput : this.tiktokUserInput;
         case 4 -> this.saweriaPortInput;
         case 5 -> this.banwordInput;
         case 6 -> this.blockUserInput;
         case 7 -> this.tiktokSignInput;
         case 8 -> this.sociaBuzzUrlInput;
         case 9 -> this.requestBlacklistInput;
         default -> "";
      };
   }

   private void setFieldValue(int var1, String var2) {
      String var3 = var2 == null ? "" : var2;
      LZConfig var4 = ConfigManager.get();
      boolean var5 = var4 != null && var4.streamTiktokLocalMode;
      switch (var1) {
         case 1:
            String var9 = ZymuKeyValidator.normalizeKeyInput(var3);
            this.licenseInput = var9;
            if (var4 != null) {
               var4.zymuKey = var9;
            }

            StreamBridgeLicenseManager.recalculateActivation();
            break;
         case 2:
            this.youtubeInput = var3;
            if (var4 != null) {
               var4.streamYoutubeTarget = var3.trim();
            }
            break;
         case 3:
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
         case 4:
            StringBuilder var6 = new StringBuilder(var3.length());

            for (int var7 = 0; var7 < var3.length(); var7++) {
               char var8 = var3.charAt(var7);
               if (var8 >= '0' && var8 <= '9') {
                  var6.append(var8);
               }
            }

            this.saweriaPortInput = var6.length() > 5 ? var6.substring(0, 5) : var6.toString();
            break;
         case 5:
            this.banwordInput = var3;
            break;
         case 6:
            this.blockUserInput = var3;
            break;
         case 7:
            this.tiktokSignInput = var3;
            if (var4 != null) {
               var4.streamTiktokSignKey = var3.trim();
            }
            break;
         case 8:
            this.sociaBuzzUrlInput = var3;
            if (var4 != null) {
               var4.sociaBuzzOverlayUrl = var3.trim();
            }
            break;
         case 9:
            this.requestBlacklistInput = var3;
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

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      Anim.frame();
      this.hitBoxes.clear();
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 16.0F : 9.5F);
      if (this.closing && this.openT < 0.02F) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
         }
      } else {
         float var5 = Anim.easeOutCubic(this.openT);
         this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.scrollTarget));
         this.scroll = Anim.approach(this.scroll, this.scrollTarget, 16.0F);
         int var6 = this.width;
         int var7 = this.height;
         UiTheme var8 = ThemeRenderer.getTheme();
         LZConfig var9 = ConfigManager.get();
         StreamBridgeManager var10 = StreamBridgeManager.get();
         boolean var11 = var10.isActivated();
         ZymuTitleScreenRenderer.drawThemeBackdrop(var1, var6, var7, var5, var8);
         float var12 = Math.min(730.0F, Math.max(290.0F, var6 - 34.0F));
         float var13 = Math.min(456.0F, Math.max(200.0F, var7 - 28.0F));
         float var14 = (var6 - var12) * 0.5F;
         float var15 = (var7 - var13) * 0.5F + (1.0F - var5) * 14.0F;
         float var16 = ThemeRenderer.radius(15.0F, 3.5F);
         ThemeRenderer.drawPanel(var1, var14, var15, var12, var13, var16, var5);
         if (var9 != null && DimensionUiFrames.isThemed(var9.streamFrame())) {
            DimensionUiFrames.drawFrameOverlay(var1, var9.streamFrame(), var14, var15, var12, var13, var16, 1.0F, var5, 0, true, true);
         }

         float var17 = var12 < 420.0F ? 52.0F : 44.0F;
         float var18 = 12.0F;
         float var19 = var14 + var18 + 9.0F;
         float var20 = var15 + 18.0F;
         Gfx.circle(var1, var19, var20, 9.5F, Col.alpha(ThemeRenderer.getAccent(), var5 * 0.16F));
         Icons.draw(var1, "stream", var19, var20, 10.5F, Col.alpha(ThemeRenderer.getAccent(), var5));
         Gfx.text(var1, "STREAM BRIDGE", Ui.FB, var14 + var18 + 24.0F, var15 + 10.0F, 9.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var5));
         String var21 = "Live Chat, Donasi & !sr Request";
         float var22 = Math.max(80.0F, var12 - 180.0F);
         Gfx.text(
            var1, Gfx.ellipsize(var21, Ui.F, 6.6F, var22), Ui.F, var14 + var18 + 24.0F, var15 + 21.5F, 6.6F, Col.alpha(ThemeRenderer.getTextMuted(), var5)
         );
         float var23 = 60.0F;
         float var24 = 19.0F;
         float var25 = var14 + var12 - var18 - var23;
         float var26 = var15 + 11.0F;
         boolean var27 = Ui.inside(var2, var3, var25, var26, var23, var24);
         ThemeRenderer.drawPill(var1, var25, var26, var23, var24, ThemeRenderer.radius(var24 * 0.5F, 2.5F), false, var27, var5);
         Gfx.textCentered(var1, "Kembali", Ui.FB, var25 + var23 * 0.5F, var26 + 5.6F, 7.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var5));
         this.hitBoxes.add(new StreamBridgeScreen.HitBox(var25, var26, var23, var24, false, this::onClose));
         String var28 = var11 ? "ZYMU KEY AKTIF" : "TERKUNCI";
         float var29 = Gfx.textWidth(var28, Ui.FB, 6.2F) + 14.0F;
         float var30 = var25 - var29 - 6.0F;
         float var31 = var26 + 1.0F;
         if (var30 > var14 + var18 + 116.0F) {
            int var32 = var11 ? -12985974 : -20448;
            Gfx.round(var1, var30, var31, var29, 17.0F, ThemeRenderer.radius(8.5F, 2.0F), Col.alpha(var32, var5 * 0.18F));
            Gfx.roundOutline(var1, var30, var31, var29, 17.0F, ThemeRenderer.radius(8.5F, 2.0F), 0.7F, Col.alpha(var32, var5 * 0.7F));
            Gfx.textCentered(var1, var28, Ui.FB, var30 + var29 * 0.5F, var31 + 5.0F, 6.2F, Col.alpha(var32, var5));
         }

         StreamLiveMetrics var48 = var10.metrics();
         String var33 = "\u2665 "
            + var48.likeText()
            + "   \u00b7   Penonton "
            + var48.viewerText()
            + "   \u00b7   Gift "
            + var48.giftCoinsText()
            + " koin   \u00b7   "
            + var48.donationIdrText();
         float var34 = var15 + var17 - 12.0F;
         Gfx.text(
            var1,
            Gfx.ellipsize(var33, Ui.F, 6.4F, var12 - var18 * 2.0F),
            Ui.F,
            var14 + var18,
            var34,
            6.4F,
            Col.alpha(ThemeRenderer.getAccentSecondary(), var5 * 0.92F)
         );
         long var35 = System.currentTimeMillis();
         if (!this.feedbackMsg.isEmpty() && var35 < this.feedbackUntilMs) {
            int var37 = this.feedbackError ? -38022 : -11344472;
            float var38 = Math.min(var12 * 0.52F, Gfx.textWidth(this.feedbackMsg, Ui.FB, 6.3F) + 12.0F);
            float var39 = var14 + var12 - var18 - var38;
            Gfx.round(var1, var39, var34 - 2.0F, var38, 12.0F, ThemeRenderer.radius(4.0F, 2.0F), Col.alpha(var37, var5 * 0.18F));
            Gfx.textCentered(
               var1, Gfx.ellipsize(this.feedbackMsg, Ui.FB, 6.2F, var38 - 8.0F), Ui.FB, var39 + var38 * 0.5F, var34 + 0.5F, 6.2F, Col.alpha(var37, var5)
            );
         }

         Gfx.rect(var1, var14 + var18, var15 + var17 + 2.0F, var12 - var18 * 2.0F, 0.7F, Col.alpha(ThemeRenderer.getDividerColor(), var5));
         this.bodyX = var14 + var18;
         this.bodyY = var15 + var17 + 7.0F;
         this.bodyW = var12 - var18 * 2.0F - 8.0F;
         this.bodyH = var15 + var13 - var18 - this.bodyY;
         var1.enableScissor((int)this.bodyX - 2, (int)this.bodyY, (int)(this.bodyX + this.bodyW + 2.0F), (int)(this.bodyY + this.bodyH));
         boolean var49 = this.bodyW >= 490.0F;
         float var50 = 10.0F;
         float var51 = var49 ? (this.bodyW - var50) * 0.5F : this.bodyW;
         float var40 = this.bodyX;
         float var41 = var49 ? this.bodyX + var51 + var50 : this.bodyX;
         float var42 = this.bodyY - this.scroll;
         float var43 = this.bodyY - this.scroll;
         var42 += this.renderLicenseCard(var1, var40, var42, var51, var2, var3, var5, var8, var10, var11) + 8.0F;
         var42 += this.renderYouTubeCard(var1, var40, var42, var51, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
         var42 += this.renderTikTokCard(var1, var40, var42, var51, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
         var42 += this.renderSaweriaCard(var1, var40, var42, var51, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
         var42 += this.renderSociaBuzzCard(var1, var40, var42, var51, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
         if (!var49) {
            var43 = var42;
         }

         var43 += this.renderHudCard(var1, var41, var43, var51, var2, var3, var5, var8, var9) + 8.0F;
         var43 += this.renderRequestCard(var1, var41, var43, var51, var2, var3, var5, var8, var9, var10) + 8.0F;
         var43 += this.renderRequestBlacklistCard(var1, var41, var43, var51, var2, var3, var5, var8, var10) + 8.0F;
         var43 += this.renderFilterCard(var1, var41, var43, var51, var2, var3, var5, var8, var9, var10) + 8.0F;
         float var44 = var49 ? Math.max(var42, var43) : var43;
         this.contentHeight = Math.max(0.0F, var44 - (this.bodyY - this.scroll));
         this.maxScroll = Math.max(0.0F, this.contentHeight - this.bodyH);
         var1.disableScissor();
         this.trackX = this.bodyX + this.bodyW + 3.0F;
         this.trackY = this.bodyY + 2.0F;
         this.trackH = Math.max(16.0F, this.bodyH - 4.0F);
         if (this.maxScroll > 1.0F) {
            Gfx.round(var1, this.trackX, this.trackY, 3.0F, this.trackH, 1.5F, Col.alpha(ThemeRenderer.getTrackBg(), var5 * 0.7F));
            float var45 = Math.max(0.14F, Math.min(1.0F, this.bodyH / Math.max(1.0F, this.contentHeight)));
            float var46 = Math.max(18.0F, this.trackH * var45);
            float var47 = this.trackY + (this.trackH - var46) * (this.scroll / this.maxScroll);
            Gfx.round(var1, this.trackX, var47, 3.0F, var46, 1.5F, Col.alpha(ThemeRenderer.getAccent(), var5 * 0.85F));
         }
      }
   }

   private float renderLicenseCard(
      GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, StreamBridgeManager var9, boolean var10
   ) {
      float var11 = 92.0F;
      if (!this.isBandVisible(var3, var11)) {
         return var11;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var11, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Zymu Key", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         String var12 = var10 ? "Aktif (\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022)" : "Tidak Aktif / Terkunci";
         int var13 = var10 ? -12985974 : ThemeRenderer.getTextMuted();
         float var14 = Gfx.textWidth(var12, Ui.F, 6.4F);
         Gfx.text(var1, var12, Ui.F, var2 + var4 - 10.0F - var14, var3 + 9.0F, 6.4F, Col.alpha(var13, var7));
         float var15 = var2 + 10.0F;
         float var16 = var3 + 23.0F;
         float var17 = var4 - 20.0F;
         float var18 = 44.0F;
         float var19 = var17 - var18 - 4.0F;
         this.drawTextInput(var1, 1, var15, var16, var19, 17.0F, "ZYMU-XXXX-XXXX-XXXX-XXXX", !this.revealZymuKey, var5, var6, var7, var8);
         this.drawActionPill(
            var1,
            var15 + var19 + 4.0F,
            var16,
            var18,
            17.0F,
            this.revealZymuKey ? "Tutup" : "Lihat",
            this.revealZymuKey,
            false,
            var5,
            var6,
            var7,
            var8,
            () -> this.revealZymuKey = !this.revealZymuKey
         );
         String var20 = ZymuKeyValidator.normalizeTiktokUsername(this.tiktokUserInput);
         String var21 = var20.isEmpty() ? "Isi @username TikTok di bawah untuk mengikat Zymu Key" : "Akun TikTok: @" + var20;
         Gfx.text(var1, Gfx.ellipsize(var21, Ui.F, 6.1F, var17), Ui.F, var15, var3 + 43.5F, 6.1F, Col.alpha(ThemeRenderer.getTextMuted(), var7));
         float var22 = var3 + 58.0F;
         float var23 = 5.0F;
         float var24 = 46.0F;
         float var25 = 44.0F;
         float var26 = Math.max(64.0F, var17 - var24 - var25 - var23 * 2.0F);
         this.drawActionPill(var1, var15, var22, var24, 19.0F, "Tempel", false, false, var5, var6, var7, var8, () -> {
            String var1x = clipboardGet();
            String var2x = ZymuKeyValidator.normalizeKeyInput(var1x);
            if (!var2x.isEmpty()) {
               this.setFieldValue(1, var2x);
               this.focusedField = 1;
               this.selectAll = false;
               ConfigManager.save();
               this.setFeedback("Zymu Key ditempel", false);
            }
         });
         this.drawActionPill(var1, var15 + var24 + var23, var22, var25, 19.0F, "Hapus", false, var10, var5, var6, var7, var8, () -> {
            this.licenseInput = "";
            StreamBridgeLicenseManager.deactivate();
            var9.disconnectAll();
            this.selectAll = false;
            this.setFeedback("Zymu Key dihapus", false);
         });
         this.drawActionPill(var1, var15 + var24 + var25 + var23 * 2.0F, var22, var26, 19.0F, "Verifikasi", !var10, false, var5, var6, var7, var8, () -> {
            this.flushInputsToConfig();
            StreamBridgeLicenseManager.LicenseResult var2x = var9.activateLicense(this.tiktokUserInput, this.licenseInput);
            if (var2x.valid) {
               this.licenseInput = var2x.normalizedKey;
               this.setFeedback(var2x.message, false);
               UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
            } else {
               this.setFeedback(var2x.message, true);
               UiSounds.play(UiSounds.TOGGLE_OFF, 0.9F);
            }
         });
         return var11;
      }
   }

   private float renderYouTubeCard(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      int var5,
      int var6,
      float var7,
      UiTheme var8,
      LZConfig var9,
      StreamBridgeManager var10,
      boolean var11
   ) {
      float var12 = 84.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "YouTube Live", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(-46261, var7));
         BridgeStatus var13 = var10.youtube().status();
         this.drawStatusPill(var1, var2 + var4 - 10.0F, var3 + 7.5F, var13, var7);
         float var14 = var2 + 10.0F;
         float var15 = var3 + 23.0F;
         float var16 = var4 - 20.0F;
         this.drawTextInput(var1, 2, var14, var15, var16, 17.0F, "Link siaran, Video ID, atau @handle", var5, var6, var7, var8);
         String var17 = formatCardStatusLine(var13, var10.youtube().statusMessage(), "Tanpa API Key (InnerTube Live Chat)");
         Gfx.text(var1, Gfx.ellipsize(var17, Ui.F, 6.1F, var16), Ui.F, var14, var3 + 43.0F, 6.1F, Col.alpha(cardStatusColor(var13, var8), var7));
         float var18 = var3 + 55.0F;
         float var19 = 48.0F;
         this.drawActionPill(var1, var14, var18, var19, 19.0F, "Paste", false, false, var5, var6, var7, var8, () -> {
            String var1x = clipboardGet();
            if (!var1x.isEmpty()) {
               this.setFieldValue(2, var1x);
               ConfigManager.save();
               this.setFeedback("Target YouTube ditempel", false);
            }
         });
         boolean var20 = var10.youtube().isRunning();
         float var21 = var14 + var19 + 6.0F;
         float var22 = var16 - var19 - 6.0F;
         this.drawActionPill(
            var1, var21, var18, var22, 19.0F, var20 ? "Putuskan YouTube" : "Hubungkan YouTube", !var20 && var11, var20, var5, var6, var7, var8, () -> {
               if (var10.youtube().isRunning()) {
                  var10.disconnectYouTube();
                  this.setFeedback("YouTube Live diputuskan", false);
               } else {
                  this.flushInputsToConfig();
                  String var2x = this.youtubeInput.trim();
                  if (var2x.isEmpty()) {
                     this.setFeedback("Isi URL / Video ID / @handle YouTube", true);
                  } else if (var10.connectYouTube(var2x)) {
                     this.setFeedback("Connecting... YouTube Live", false);
                  } else {
                     String var3x = var10.lastConnectionError();
                     this.setFeedback(var3x.isEmpty() ? "Aktivasi Zymu Key dulu" : var3x, true);
                  }
               }
            }
         );
         return var12;
      }
   }

   private float renderTikTokCard(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      int var5,
      int var6,
      float var7,
      UiTheme var8,
      LZConfig var9,
      StreamBridgeManager var10,
      boolean var11
   ) {
      boolean var12 = var9 != null && var9.streamTiktokLocalMode;
      float var13 = var12 ? 0.0F : 20.0F;
      float var14 = 104.0F + var13;
      if (!this.isBandVisible(var3, var14)) {
         return var14;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var14, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "TikTok Live", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(-13963030, var7));
         BridgeStatus var15 = var10.tiktok().status();
         this.drawStatusPill(var1, var2 + var4 - 10.0F, var3 + 7.5F, var15, var7);
         float var16 = var2 + 10.0F;
         float var17 = var3 + 23.0F;
         float var18 = var4 - 20.0F;
         String var19 = var12 ? "ws://localhost:21213" : "@username TikTok (default)";
         this.drawTextInput(var1, 3, var16, var17, var18, 17.0F, var19, var5, var6, var7, var8);
         if (!var12) {
            this.drawTextInput(
               var1, 7, var16, var3 + 43.0F, var18, 16.0F, "Custom Sign (https://...) / Local (http://127.0.0.1:8765/tiktok-bridge)", var5, var6, var7, var8
            );
         }

         float var20 = var3 + 43.0F + var13;
         String var21 = var12 ? "Mode: Local Bridge (ws://localhost:21213)" : "Mode: @Username Langsung (Ketuk untuk Local Bridge)";
         float var22 = Math.min(var18, Gfx.textWidth(var21, Ui.FB, 6.0F) + 16.0F);
         boolean var23 = this.isBodyHovered(var5, var6, var16, var20, var22, 15.0F);
         ThemeRenderer.drawPill(var1, var16, var20, var22, 15.0F, ThemeRenderer.radius(7.5F, 2.0F), var12, var23, var7);
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var21, Ui.FB, 6.0F, var22 - 8.0F),
            Ui.FB,
            var16 + var22 * 0.5F,
            var20 + 4.3F,
            6.0F,
            Col.alpha(ThemeRenderer.getPillText(var12), var7)
         );
         this.hitBoxes.add(new StreamBridgeScreen.HitBox(var16, var20, var22, 15.0F, true, () -> {
            if (var9 != null) {
               var9.streamTiktokLocalMode = !var9.streamTiktokLocalMode;
               var9.streamTiktokTarget = StreamBridgeManager.resolveTikTokTarget(var9);
               ConfigManager.save();
               this.selectAll = false;
               this.setFeedback(var9.streamTiktokLocalMode ? "TikTok: Mode Local Bridge" : "TikTok: Mode @Username Langsung", false);
               UiSounds.play(UiSounds.TOGGLE_ON, 1.05F);
            }
         }));
         String var24 = formatCardStatusLine(
            var15, var10.tiktok().statusMessage(), var12 ? "WebSocket bridge lokal (127.0.0.1:21213)" : "Direct @username / Webcast TikTok"
         );
         Gfx.text(var1, Gfx.ellipsize(var24, Ui.F, 6.0F, var18), Ui.F, var16, var3 + 61.5F + var13, 6.0F, Col.alpha(cardStatusColor(var15, var8), var7));
         float var25 = var3 + 74.0F + var13;
         float var26 = 48.0F;
         this.drawActionPill(var1, var16, var25, var26, 19.0F, "Paste", false, false, var5, var6, var7, var8, () -> {
            String var1x = clipboardGet();
            if (!var1x.isEmpty()) {
               this.setFieldValue(3, var1x);
               ConfigManager.save();
               this.setFeedback("Target TikTok ditempel", false);
            }
         });
         boolean var27 = var10.tiktok().isRunning();
         float var28 = var16 + var26 + 6.0F;
         float var29 = var18 - var26 - 6.0F;
         this.drawActionPill(
            var1, var28, var25, var29, 19.0F, var27 ? "Putuskan TikTok" : "Hubungkan TikTok", !var27 && var11, var27, var5, var6, var7, var8, () -> {
               if (var10.tiktok().isRunning()) {
                  var10.disconnectTikTok();
                  this.setFeedback("TikTok Live diputuskan", false);
               } else {
                  boolean var3x = var9 != null && var9.streamTiktokLocalMode;
                  String var4x = this.tiktokSignInput == null ? "" : this.tiktokSignInput.trim();
                  String var5x = var3x ? this.tiktokLocalInput.trim() : this.tiktokUserInput.trim();
                  if (!var3x && isLocalBridgeUrl(var4x)) {
                     var3x = true;
                     if (var9 != null) {
                        var9.streamTiktokLocalMode = true;
                     }

                     var5x = var4x;
                     this.tiktokLocalInput = var4x;
                  } else if (!var3x && isLocalBridgeUrl(var5x)) {
                     var3x = true;
                     if (var9 != null) {
                        var9.streamTiktokLocalMode = true;
                     }

                     this.tiktokLocalInput = var5x;
                  }

                  if (var5x.isEmpty() && var3x) {
                     var5x = "ws://127.0.0.1:21213";
                     this.tiktokLocalInput = var5x;
                  }

                  this.flushInputsToConfig();
                  if (var5x.isEmpty()) {
                     this.setFeedback("Isi @username TikTok atau 127.0.0.1:21213", true);
                  } else if (var10.connectTikTokByMode(var3x, var5x)) {
                     this.setFeedback("Connecting... TikTok Live", false);
                  } else {
                     String var6x = var10.lastConnectionError();
                     this.setFeedback(var6x.isEmpty() ? "Zymu Key tidak cocok untuk akun TikTok ini" : var6x, true);
                  }
               }
            }
         );
         return var14;
      }
   }

   private float renderSaweriaCard(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      int var5,
      int var6,
      float var7,
      UiTheme var8,
      LZConfig var9,
      StreamBridgeManager var10,
      boolean var11
   ) {
      float var12 = 84.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Saweria Webhook", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(-20949, var7));
         BridgeStatus var13 = var10.saweria().status();
         this.drawStatusPill(var1, var2 + var4 - 10.0F, var3 + 7.5F, var13, var7);
         float var14 = var2 + 10.0F;
         float var15 = var3 + 23.0F;
         float var16 = 64.0F;
         this.drawTextInput(var1, 4, var14, var15, var16, 17.0F, "21214", var5, var6, var7, var8);
         int var17 = parsePortOrDefault(this.saweriaPortInput, var9 != null ? var9.streamSaweriaPort : 21214);
         String var18 = "http://localhost:" + var17 + "/saweria";
         float var19 = var14 + var16 + 6.0F;
         float var20 = var4 - 20.0F - var16 - 6.0F;
         Gfx.text(var1, "Webhook URL:", Ui.F, var19, var15 + 1.0F, 5.9F, Col.alpha(ThemeRenderer.getTextMuted(), var7));
         Gfx.text(var1, Gfx.ellipsize(var18, Ui.FB, 6.4F, var20), Ui.FB, var19, var15 + 9.0F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         String var21 = formatCardStatusLine(var13, var10.saweria().statusMessage(), "POST JSON webhook lokal untuk donasi Saweria");
         Gfx.text(var1, Gfx.ellipsize(var21, Ui.F, 6.0F, var4 - 20.0F), Ui.F, var14, var3 + 43.0F, 6.0F, Col.alpha(cardStatusColor(var13, var8), var7));
         float var22 = var3 + 55.0F;
         float var23 = 64.0F;
         this.drawActionPill(var1, var14, var22, var23, 19.0F, "Salin URL", false, false, var5, var6, var7, var8, () -> {
            clipboardSet(var18);
            this.setFeedback("URL Saweria disalin", false);
         });
         boolean var24 = var10.saweria().isRunning();
         float var25 = var14 + var23 + 6.0F;
         float var26 = var4 - 20.0F - var23 - 6.0F;
         this.drawActionPill(
            var1, var25, var22, var26, 19.0F, var24 ? "Matikan Listener" : "Jalankan Listener", !var24 && var11, var24, var5, var6, var7, var8, () -> {
               if (var10.saweria().isRunning()) {
                  var10.stopSaweria();
                  this.setFeedback("Saweria Listener dimatikan", false);
               } else {
                  int var2x = parsePortOrDefault(this.saweriaPortInput, 21214);
                  this.saweriaPortInput = Integer.toString(var2x);
                  this.flushInputsToConfig();
                  if (var10.startSaweria(var2x)) {
                     this.setFeedback("Saweria aktif di port " + var2x, false);
                  } else {
                     String var3x = var10.lastConnectionError();
                     this.setFeedback(var3x.isEmpty() ? "Aktivasi Zymu Key dulu" : var3x, true);
                  }
               }
            }
         );
         return var12;
      }
   }

   private float renderSociaBuzzCard(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      int var5,
      int var6,
      float var7,
      UiTheme var8,
      LZConfig var9,
      StreamBridgeManager var10,
      boolean var11
   ) {
      float var12 = 88.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "SociaBuzz Overlay", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(-8996822, var7));
         BridgeStatus var13 = var10.sociaBuzz().status();
         this.drawStatusPill(var1, var2 + var4 - 10.0F, var3 + 7.5F, var13, var7);
         float var14 = var2 + 10.0F;
         float var15 = var3 + 23.0F;
         float var16 = var4 - 20.0F;
         float var17 = 42.0F;
         float var18 = 44.0F;
         float var19 = var16 - var17 - var18 - 8.0F;
         this.drawTextInput(var1, 8, var14, var15, var19, 17.0F, "Link Overlay / Token SociaBuzz", !this.revealSociaBuzzUrl, var5, var6, var7, var8);
         this.drawActionPill(
            var1,
            var14 + var19 + 4.0F,
            var15,
            var17,
            17.0F,
            this.revealSociaBuzzUrl ? "Tutup" : "Lihat",
            this.revealSociaBuzzUrl,
            false,
            var5,
            var6,
            var7,
            var8,
            () -> this.revealSociaBuzzUrl = !this.revealSociaBuzzUrl
         );
         this.drawActionPill(var1, var14 + var19 + var17 + 8.0F, var15, var18, 17.0F, "Paste", false, false, var5, var6, var7, var8, () -> {
            String var1x = clipboardGet();
            if (!var1x.isEmpty()) {
               this.setFieldValue(8, var1x);
               ConfigManager.save();
               this.setFeedback("Link Overlay SociaBuzz ditempel", false);
            }
         });
         String var20 = this.sociaBuzzUrlInput.isBlank()
            ? "Masukkan Link Overlay / Token Tribe SociaBuzz"
            : "Overlay: "
               + SociaBuzzBridge.maskSecret(this.sociaBuzzUrlInput)
               + "  \u00b7  "
               + formatCardStatusLine(var13, var10.sociaBuzz().statusMessage(), "Siap menerima donasi & !sr");
         Gfx.text(var1, Gfx.ellipsize(var20, Ui.F, 6.0F, var16), Ui.F, var14, var3 + 43.5F, 6.0F, Col.alpha(cardStatusColor(var13, var8), var7));
         float var21 = var3 + 58.0F;
         float var22 = Math.min(96.0F, var16 * 0.42F);
         this.drawActionPill(var1, var14, var21, var22, 19.0F, "Tes Donasi", false, false, var5, var6, var7, var8, () -> {
            if (var10.triggerSociaBuzzTestDonation()) {
               this.setFeedback("Tes Donasi SociaBuzz dikirim!", false);
            } else {
               this.setFeedback("Gagal mengirim tes donasi", true);
            }
         });
         boolean var23 = var10.sociaBuzz().isRunning();
         float var24 = var14 + var22 + 6.0F;
         float var25 = var16 - var22 - 6.0F;
         this.drawActionPill(
            var1, var24, var21, var25, 19.0F, var23 ? "Putuskan SociaBuzz" : "Hubungkan SociaBuzz", !var23 && var11, var23, var5, var6, var7, var8, () -> {
               if (var10.sociaBuzz().isRunning()) {
                  var10.disconnectSociaBuzz();
                  this.setFeedback("SociaBuzz diputuskan", false);
               } else {
                  this.flushInputsToConfig();
                  String var2x = this.sociaBuzzUrlInput.trim();
                  if (var2x.isEmpty()) {
                     this.setFeedback("Isi Link Overlay / Token SociaBuzz", true);
                  } else if (var10.connectSociaBuzz(var2x)) {
                     this.setFeedback("Connecting... SociaBuzz", false);
                  } else {
                     String var3x = var10.lastConnectionError();
                     this.setFeedback(var3x.isEmpty() ? "Aktivasi Zymu Key dulu" : var3x, true);
                  }
               }
            }
         );
         return var12;
      }
   }

   private float renderHudCard(GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, LZConfig var9) {
      float var10 = 258.0F;
      if (!this.isBandVisible(var3, var10)) {
         this.durSliderW = 0.0F;
         this.notifVolSliderW = 0.0F;
         return var10;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var10, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Tampilan HUD & Chat 2D / 3D", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         float var11 = var2 + 10.0F;
         float var12 = (var4 - 26.0F) * 0.5F;
         boolean var13 = var9 != null && var9.streamBridgeEnabled;
         boolean var14 = var9 != null && var9.streamChatHud;
         boolean var15 = var9 != null && var9.streamChat3dMode;
         boolean var16 = var9 != null && var9.streamAlertBanner;
         boolean var17 = var9 != null && var9.streamRequesterBadge;
         boolean var18 = var9 == null || var9.streamJoinNotify;
         boolean var19 = var9 == null || var9.streamQuickToggleButton;
         boolean var20 = var9 != null && (var9.showTopBar || var9.showTopbarIsland);
         boolean var21 = var9 == null || var9.streamNotifSoundEnabled;
         this.drawTogglePill(var1, var11, var3 + 23.0F, var12, 18.0F, "Stream HUD", var13, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamBridgeEnabled = !var9.streamBridgeEnabled;
               if (!var9.streamBridgeEnabled) {
                  StreamHudRenderer.clearAll();
               }

               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 23.0F, var12, 18.0F, "Overlay Chat", var14, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamChatHud = !var9.streamChatHud;
               ConfigManager.save();
            }
         });
         float var22 = var3 + 45.0F;
         this.drawActionPill(var1, var11, var22, var12, 18.0F, "Mode Chat: 2D HUD", !var15, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamChat3dMode = false;
               ConfigManager.save();
            }
         });
         this.drawActionPill(var1, var11 + var12 + 6.0F, var22, var12, 18.0F, "Mode Chat: 3D World", var15, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamChat3dMode = true;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11, var3 + 67.0F, var12, 18.0F, "Alert Donasi", var16, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamAlertBanner = !var9.streamAlertBanner;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 67.0F, var12, 18.0F, "Badge !sr", var17, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequesterBadge = !var9.streamRequesterBadge;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11, var3 + 89.0F, var12, 18.0F, "Notif Join", var18, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamJoinNotify = !var9.streamJoinNotify;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 89.0F, var12, 18.0F, "Tombol Chat", var19, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamQuickToggleButton = !var9.streamQuickToggleButton;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11, var3 + 111.0F, var12, 18.0F, "Top Bar", var20, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               boolean var1x = !var9.showTopBar && !var9.showTopbarIsland;
               var9.showTopBar = var1x;
               var9.showTopbarIsland = var1x;
               ConfigManager.save();
            }
         });
         this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 111.0F, var12, 18.0F, "Suara Notif", var21, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamNotifSoundEnabled = !var9.streamNotifSoundEnabled;
               ConfigManager.save();
            }
         });
         float var23 = var3 + 134.0F;
         int var24 = var9 != null ? Math.max(15, Math.min(180, var9.streamChatDurationSec <= 0 ? 90 : var9.streamChatDurationSec)) : 90;
         Gfx.text(var1, "Durasi Chat", Ui.FB, var11, var23 + 2.0F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         String var25 = var24 + "d";
         float var26 = Gfx.textWidth(var25, Ui.FB, 6.4F);
         Gfx.text(var1, var25, Ui.FB, var11 + (var4 - 20.0F) - var26, var23 + 2.0F, 6.4F, Col.alpha(ThemeRenderer.getAccent(), var7));
         float var28 = var23 + 13.0F;
         float var29 = var4 - 20.0F;
         float var30 = 4.0F;
         this.durSliderX = var11;
         this.durSliderY = var23 + 7.0F;
         this.durSliderW = var29;
         this.durSliderH = 16.0F;
         float var31 = (var24 - 15) / 165.0F;
         float var32 = Math.max(var30, var29 * Math.max(0.0F, Math.min(1.0F, var31)));
         Gfx.round(var1, var11, var28, var29, var30, ThemeRenderer.radius(2.0F, 1.0F), Col.alpha(ThemeRenderer.getTrackBg(), var7));
         Gfx.roundGradient(
            var1,
            var11,
            var28,
            var32,
            var30,
            ThemeRenderer.radius(2.0F, 1.0F),
            Col.alpha(ThemeRenderer.getAccent(), var7),
            Col.alpha(ThemeRenderer.getAccentSecondary(), var7)
         );
         float var33 = var11 + var29 * var31;
         float var34 = var28 + var30 * 0.5F;
         if (!Gfx.isUltraPerf()) {
            Gfx.glow(var1, var33 - 4.0F, var34 - 4.0F, 8.0F, 8.0F, 4.0F, 3.0F, Col.alpha(ThemeRenderer.getAccent(), var7 * 0.45F));
         }

         Gfx.circle(var1, var33, var34, this.draggingChatDurationSlider ? 4.4F : 3.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         float var35 = var3 + 158.0F;
         float var36 = StreamSoundLibrary.resolveVolume(var9);
         int var37 = Math.round(var36 * 100.0F);
         Gfx.text(var1, "Volume Notif", Ui.FB, var11, var35 + 2.0F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         String var38 = var37 + "%";
         float var39 = Gfx.textWidth(var38, Ui.FB, 6.4F);
         Gfx.text(var1, var38, Ui.FB, var11 + (var4 - 20.0F) - var39, var35 + 2.0F, 6.4F, Col.alpha(ThemeRenderer.getAccent(), var7));
         float var40 = var35 + 13.0F;
         this.notifVolSliderX = var11;
         this.notifVolSliderY = var35 + 7.0F;
         this.notifVolSliderW = var29;
         this.notifVolSliderH = 16.0F;
         float var41 = Math.max(var30, var29 * var36);
         Gfx.round(var1, var11, var40, var29, var30, ThemeRenderer.radius(2.0F, 1.0F), Col.alpha(ThemeRenderer.getTrackBg(), var7));
         Gfx.roundGradient(
            var1,
            var11,
            var40,
            var41,
            var30,
            ThemeRenderer.radius(2.0F, 1.0F),
            Col.alpha(ThemeRenderer.getAccent(), var7),
            Col.alpha(ThemeRenderer.getAccentSecondary(), var7)
         );
         float var42 = var11 + var29 * var36;
         float var43 = var40 + var30 * 0.5F;
         if (!Gfx.isUltraPerf()) {
            Gfx.glow(var1, var42 - 4.0F, var43 - 4.0F, 8.0F, 8.0F, 4.0F, 3.0F, Col.alpha(ThemeRenderer.getAccent(), var7 * 0.45F));
         }

         Gfx.circle(var1, var42, var43, this.draggingNotifVolumeSlider ? 4.4F : 3.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         float var44 = var3 + 182.0F;
         float var45 = 84.0F;
         float var46 = var4 - 20.0F - var45 - 6.0F;
         String var47 = var9 != null ? var9.streamCustomNotifSound : "";
         String var48 = "File Notif: " + StreamSoundLibrary.displayLabel(var47);
         this.drawActionPill(var1, var11, var44, var46, 18.0F, var48, false, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamCustomNotifSound = StreamSoundLibrary.cycleNextSound(var9.streamCustomNotifSound);
               ConfigManager.save();
               this.setFeedback("Suara alert: " + StreamSoundLibrary.displayLabel(var9.streamCustomNotifSound), false);
            }
         });
         this.drawActionPill(var1, var11 + var46 + 6.0F, var44, var45, 18.0F, "Tes Suara Notif", true, false, var5, var6, var7, var8, () -> {
            StreamSoundLibrary.playPreview(var9 != null ? var9.streamCustomNotifSound : "");
            this.setFeedback("Memutar tes suara: " + StreamSoundLibrary.displayLabel(var9 != null ? var9.streamCustomNotifSound : ""), false);
         });
         float var49 = var3 + 207.0F;
         int var50 = var9 != null ? Math.round(var9.streamHudOpacity * 100.0F) : 92;
         this.drawStepper(var1, var11, var49, var12, 19.0F, "Opasitas " + var50 + "%", var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamHudOpacity = Math.max(0.25F, Math.round((var9.streamHudOpacity - 0.05F) * 20.0F) / 20.0F);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.streamHudOpacity = Math.min(1.0F, Math.round((var9.streamHudOpacity + 0.05F) * 20.0F) / 20.0F);
               ConfigManager.save();
            }
         });
         this.drawActionPill(var1, var11 + var12 + 6.0F, var49, var12, 19.0F, "Buka HUD Editor", true, false, var5, var6, var7, var8, () -> {
            ConfigManager.save();
            if (this.minecraft != null) {
               this.minecraft.setScreen(new HudEditorScreen(this));
            }
         });
         float var51 = var3 + 231.0F;
         LZConfig.UiFrameTheme var52 = var9 != null ? var9.streamFrame() : LZConfig.UiFrameTheme.DEFAULT;
         boolean var53 = DimensionUiFrames.isThemed(var52);
         float var54 = var4 - 20.0F;
         float var55 = var53 ? 52.0F : 0.0F;
         float var56 = var53 ? var54 - var55 - 6.0F : var54;
         String var57 = "Bingkai UI: " + DimensionUiFrames.shortLabel(var52);
         this.drawActionPill(var1, var11, var51, var56, 18.0F, var57, var53, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamUiFrame = var9.streamFrame().next();
               ConfigManager.save();
               this.setFeedback("Bingkai Streamer: " + DimensionUiFrames.shortLabel(var9.streamFrame()), false);
            }
         });
         Gfx.circle(var1, var11 + 10.0F, var51 + 9.0F, 2.7F, Col.alpha(DimensionUiFrames.accentColor(var52), var7));
         if (var53) {
            this.drawActionPill(var1, var11 + var56 + 6.0F, var51, var55, 18.0F, "Reset", false, false, var5, var6, var7, var8, () -> {
               if (var9 != null) {
                  var9.streamUiFrame = LZConfig.UiFrameTheme.DEFAULT;
                  ConfigManager.save();
                  this.setFeedback("Bingkai Streamer: Tema Bawaan", false);
               }
            });
         }

         return var10;
      }
   }

   private float renderRequestCard(
      GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, LZConfig var9, StreamBridgeManager var10
   ) {
      StreamRequestManager var11 = var10.requests();
      List var12 = var11.queuedRequestsSnapshot();
      int var13 = Math.min(10, var12.size());
      float var14 = 180.0F + (var13 > 0 ? var13 * 15.0F + 4.0F : 14.0F);
      if (!this.isBandVisible(var3, var14)) {
         return var14;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var14, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Request Lagu (!sr / !request)", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         float var15 = var2 + 10.0F;
         float var16 = (var4 - 26.0F) * 0.5F;
         boolean var17 = var9 != null && var9.streamRequestEnabled;
         this.drawTogglePill(var1, var15, var3 + 23.0F, var16, 18.0F, "Aktifkan !sr", var17, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestEnabled = !var9.streamRequestEnabled;
               ConfigManager.save();
            }
         });
         RequestAccessMode var18 = var9 != null && var9.streamRequestAccess != null ? var9.streamRequestAccess : RequestAccessMode.ALL;
         this.drawActionPill(var1, var15 + var16 + 6.0F, var3 + 23.0F, var16, 18.0F, "Akses: " + var18.label, false, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               RequestAccessMode var1x = var9.streamRequestAccess != null ? var9.streamRequestAccess : RequestAccessMode.ALL;
               var9.streamRequestAccess = var1x.next();
               ConfigManager.save();
            }
         });
         String var19 = var9 != null && var9.streamRequestSourcePriority != null ? var9.streamRequestSourcePriority : "YTMUSIC";
         this.drawActionPill(var1, var15, var3 + 45.0F, var16, 18.0F, "Sumber: " + var19, false, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               int var1x = 0;

               for (int var2x = 0; var2x < SOURCE_PRIORITIES.length; var2x++) {
                  if (SOURCE_PRIORITIES[var2x].equalsIgnoreCase(var9.streamRequestSourcePriority)) {
                     var1x = (var2x + 1) % SOURCE_PRIORITIES.length;
                     break;
                  }
               }

               var9.streamRequestSourcePriority = SOURCE_PRIORITIES[var1x];
               ConfigManager.save();
            }
         });
         int var20 = var9 != null ? var9.streamRequestMaxQueue : 10;
         this.drawStepper(var1, var15 + var16 + 6.0F, var3 + 45.0F, var16, 18.0F, "Max Antre: " + var20, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestMaxQueue = Math.max(1, var9.streamRequestMaxQueue - 1);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.streamRequestMaxQueue = Math.min(50, var9.streamRequestMaxQueue + 1);
               ConfigManager.save();
            }
         });
         int var21 = var9 != null ? var9.streamRequestUserCooldownSec : 900;
         this.drawStepper(var1, var15, var3 + 67.0F, var16, 18.0F, "CD User: " + formatSecCompact(var21), var5, var6, var7, var8, () -> {
            if (var9 != null) {
               int var1x = var9.streamRequestUserCooldownSec >= 120 ? 60 : 15;
               var9.streamRequestUserCooldownSec = Math.max(0, var9.streamRequestUserCooldownSec - var1x);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               int var1x = var9.streamRequestUserCooldownSec >= 120 ? 60 : 15;
               var9.streamRequestUserCooldownSec = Math.min(3600, var9.streamRequestUserCooldownSec + var1x);
               ConfigManager.save();
            }
         });
         int var22 = var9 != null ? var9.streamRequestGlobalCooldownSec : 15;
         this.drawStepper(var1, var15 + var16 + 6.0F, var3 + 67.0F, var16, 18.0F, "CD Global: " + var22 + "d", var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestGlobalCooldownSec = Math.max(0, var9.streamRequestGlobalCooldownSec - 5);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.streamRequestGlobalCooldownSec = Math.min(300, var9.streamRequestGlobalCooldownSec + 5);
               ConfigManager.save();
            }
         });
         int var23 = var9 != null ? Math.max(1, Math.min(5, var9.streamRequestMaxPerUser)) : 2;
         this.drawStepper(var1, var15, var3 + 89.0F, var16, 18.0F, "Max/User: " + var23, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestMaxPerUser = Math.max(1, var23 - 1);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.streamRequestMaxPerUser = Math.min(5, var23 + 1);
               ConfigManager.save();
            }
         });
         boolean var24 = var9 == null || var9.streamRequestAutoPlay;
         this.drawTogglePill(var1, var15 + var16 + 6.0F, var3 + 89.0F, var16, 18.0F, "Auto-Play !sr", var24, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestAutoPlay = !var9.streamRequestAutoPlay;
               ConfigManager.save();
               if (var9.streamRequestAutoPlay) {
                  var11.startNextPendingIfIdle();
               }
            }
         });
         float var25 = (var4 - 20.0F - 8.0F) / 3.0F;
         float var26 = var3 + 113.0F;
         this.drawActionPill(var1, var15, var26, var25, 17.0F, "Skip Lagu", false, false, var5, var6, var7, var8, () -> {
            var11.skipCurrentRequest();
            this.setFeedback("Melewati lagu aktif", false);
         });
         this.drawActionPill(var1, var15 + var25 + 4.0F, var26, var25, 17.0F, "Hapus Antre", false, false, var5, var6, var7, var8, () -> {
            var11.clearQueue();
            this.setFeedback("Antrean !sr dibersihkan", false);
         });
         this.drawActionPill(var1, var15 + (var25 + 4.0F) * 2.0F, var26, var25, 17.0F, "Reset CD", false, false, var5, var6, var7, var8, () -> {
            var11.resetCooldowns();
            this.setFeedback("Cooldown !sr direset", false);
         });
         String var27 = var11.hasActiveRequest()
            ? "Req: " + var11.currentRequesterName() + " (" + var12.size() + "/" + var20 + " antre)"
            : "Antrean: " + var12.size() + "/" + var20 + " lagu menunggu";
         Gfx.text(var1, Gfx.ellipsize(var27, Ui.F, 6.2F, var4 - 20.0F), Ui.F, var15, var3 + 135.0F, 6.2F, Col.alpha(ThemeRenderer.getAccentSecondary(), var7));
         float var28 = var3 + 148.0F;
         if (var13 == 0) {
            Gfx.text(var1, "Belum ada request di antrean", Ui.F, var15, var28, 6.0F, Col.alpha(ThemeRenderer.getTextMuted(), var7 * 0.85F));
         } else {
            for (int var29 = 0; var29 < var13; var29++) {
               QueuedSongRequest var30 = (QueuedSongRequest)var12.get(var29);
               String var31 = var30.track != null && var30.track.title != null ? var30.track.title : var30.query;
               String var32 = var29 + 1 + ". " + var31 + " - " + var30.requesterHandle();
               Gfx.text(
                  var1, Gfx.ellipsize(var32, Ui.F, 6.0F, var4 - 42.0F), Ui.F, var15, var28 + 2.0F, 6.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var7 * 0.9F)
               );
               float var33 = var2 + var4 - 24.0F;
               boolean var34 = this.isBodyHovered(var5, var6, var33, var28, 14.0F, 12.0F);
               Gfx.round(var1, var33, var28, 14.0F, 12.0F, 3.0F, Col.alpha(ThemeRenderer.getDangerBg(var34), var7 * 0.7F));
               Gfx.textCentered(var1, "x", Ui.FB, var33 + 7.0F, var28 + 2.5F, 6.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
               String var35 = var30.requestId;
               this.hitBoxes.add(new StreamBridgeScreen.HitBox(var33, var28, 14.0F, 12.0F, true, () -> var11.removeQueuedRequest(var35)));
               var28 += 15.0F;
            }
         }

         return var14;
      }
   }

   private float renderRequestBlacklistCard(
      GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, StreamBridgeManager var9
   ) {
      List var10 = var9.requestBlacklist().getKeywords();
      float var11 = var10.isEmpty() ? 16.0F : var10.size() * 19.5F;
      float var12 = 62.0F + var11;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Blacklist Judul Request", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         String var13 = var10.size() + " kata";
         float var14 = Gfx.textWidth(var13, Ui.FB, 6.2F);
         Gfx.text(
            var1,
            var13,
            Ui.FB,
            var2 + var4 - 10.0F - var14,
            var3 + 9.0F,
            6.2F,
            Col.alpha(var10.isEmpty() ? ThemeRenderer.getTextMuted() : ThemeRenderer.getAccentSecondary(), var7)
         );
         float var15 = var2 + 10.0F;
         float var16 = var4 - 20.0F;
         StreamRequestManager var17 = var9.requests();
         boolean var18 = var17 != null && !var17.lastBlacklistStatus().isEmpty() && System.currentTimeMillis() - var17.lastBlacklistStatusMs() < 15000L;
         String var19 = var18 ? var17.lastBlacklistStatus() : "Tolak !sr jika judul, artis, atau kata kunci cocok";
         int var20 = var18 ? -34171 : ThemeRenderer.getTextMuted();
         Gfx.text(var1, Gfx.ellipsize(var19, Ui.F, 5.9F, var16), Ui.F, var15, var3 + 20.0F, 5.9F, Col.alpha(var20, var7 * 0.92F));
         float var21 = var3 + 32.0F;
         float var22 = 58.0F;
         this.drawTextInput(var1, 9, var15, var21, var16 - var22 - 5.0F, 19.0F, "Judul lagu / kata kunci...", var5, var6, var7, var8);
         this.drawActionPill(
            var1, var15 + var16 - var22, var21, var22, 19.0F, "+ Tambah", true, false, var5, var6, var7, var8, this::addRequestBlacklistFromInput
         );
         float var23 = var21 + 24.0F;
         if (var10.isEmpty()) {
            Gfx.text(var1, "Belum ada judul/kata kunci di blacklist", Ui.F, var15, var23 + 2.0F, 6.0F, Col.alpha(ThemeRenderer.getTextMuted(), var7 * 0.85F));
         } else {
            float var24 = 17.0F;
            float var25 = 14.0F;

            for (int var26 = 0; var26 < var10.size(); var26++) {
               String var27 = (String)var10.get(var26);
               if (this.isBandVisible(var23, 17.0F)) {
                  float var28 = ThemeRenderer.radius(5.0F, 2.0F);
                  Gfx.round(var1, var15, var23, var16, 17.0F, var28, Col.alpha(ThemeRenderer.getSurfaceBg(), var7 * 0.78F));
                  Gfx.roundOutline(var1, var15, var23, var16, 17.0F, var28, 0.55F, Col.alpha(ThemeRenderer.getDividerColor(), var7 * 0.72F));
                  String var29 = var26 + 1 + ". " + var27;
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var29, Ui.F, 6.3F, var16 - var24 - 14.0F),
                     Ui.F,
                     var15 + 6.0F,
                     var23 + 5.2F,
                     6.3F,
                     Col.alpha(ThemeRenderer.getTextPrimary(), var7 * 0.95F)
                  );
                  float var30 = var15 + var16 - var24 - 2.0F;
                  float var31 = var23 + 1.5F;
                  boolean var32 = this.isBodyHovered(var5, var6, var30, var31, var24, var25);
                  float var33 = ThemeRenderer.radius(4.0F, 2.0F);
                  Gfx.round(var1, var30, var31, var24, var25, var33, Col.alpha(ThemeRenderer.getDangerBg(var32), var7 * 0.85F));
                  Gfx.roundOutline(var1, var30, var31, var24, var25, var33, 0.55F, Col.alpha(ThemeRenderer.getDangerBorder(), var7 * 0.75F));
                  Gfx.textCentered(var1, "\u00d7", Ui.FB, var30 + var24 * 0.5F, var31 + 3.1F, 7.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
                  this.hitBoxes.add(new StreamBridgeScreen.HitBox(var30, var31, var24, var25, true, () -> {
                     if (var9.requestBlacklist().removeKeyword(var27)) {
                        this.setFeedback("Blacklist dihapus: " + var27, false);
                     }
                  }));
               }

               var23 += 19.5F;
            }
         }

         return var12;
      }
   }

   private void addRequestBlacklistFromInput() {
      String var1 = RequestBlacklistManager.normalizeDisplay(this.requestBlacklistInput);
      if (var1.isEmpty()) {
         this.setFeedback("Isi judul lagu / kata kunci dulu", true);
      } else {
         if (StreamBridgeManager.get().requestBlacklist().addKeyword(var1)) {
            this.requestBlacklistInput = "";
            this.selectAll = false;
            this.setFeedback("Masuk blacklist: " + var1, false);
         } else {
            this.setFeedback("Sudah ada di blacklist", true);
         }
      }
   }

   private float renderFilterCard(
      GuiGraphics var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, LZConfig var9, StreamBridgeManager var10
   ) {
      List var11 = var10.banwords().getBanwords();
      List var12 = var10.blockedUsers().getBlockedUsernames();
      float var13 = var11.isEmpty() ? 14.0F : 18.0F;
      float var14 = var12.isEmpty() ? 14.0F : 18.0F;
      float var15 = 114.0F + var13 + var14;
      if (!this.isBandVisible(var3, var15)) {
         return var15;
      } else {
         ThemeRenderer.drawCard(var1, var2, var3, var4, var15, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
         Gfx.text(var1, "Filter Moderasi Chat", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var7));
         float var16 = var2 + 10.0F;
         float var17 = var4 - 20.0F;
         boolean var18 = var9 != null && var9.streamFilterBlockWholeMessage;
         this.drawTogglePill(var1, var16, var3 + 23.0F, var17, 18.0F, "Blokir Seluruh Pesan Banword", var18, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamFilterBlockWholeMessage = !var9.streamFilterBlockWholeMessage;
               ConfigManager.save();
            }
         });
         float var19 = 54.0F;
         float var20 = var3 + 46.0F;
         this.drawTextInput(var1, 5, var16, var20, var17 - var19 - 5.0F, 17.0F, "Tambah kata terlarang...", var5, var6, var7, var8);
         this.drawActionPill(var1, var16 + var17 - var19, var20, var19, 17.0F, "Tambah", false, false, var5, var6, var7, var8, () -> {
            if (var10.banwords().addBanword(this.banwordInput)) {
               this.banwordInput = "";
               this.setFeedback("Banword ditambahkan", false);
            }
         });
         float var21 = var20 + 21.0F;
         this.renderChipStrip(var1, var16, var21, var17, var11, false, var5, var6, var7, var8, var2x -> {
            var10.banwords().removeBanword(var2x);
            this.setFeedback("Banword dihapus", false);
         });
         float var22 = var21 + var13 + 4.0F;
         this.drawTextInput(var1, 6, var16, var22, var17 - var19 - 5.0F, 17.0F, "Blokir @username spammer...", var5, var6, var7, var8);
         this.drawActionPill(var1, var16 + var17 - var19, var22, var19, 17.0F, "Blokir", false, true, var5, var6, var7, var8, () -> {
            if (var10.blockedUsers().blockUsername(this.blockUserInput)) {
               this.blockUserInput = "";
               this.setFeedback("Username diblokir", false);
            }
         });
         float var23 = var22 + 21.0F;
         this.renderChipStrip(var1, var16, var23, var17, var12, true, var5, var6, var7, var8, var2x -> {
            var10.blockedUsers().unblockUsername(var2x);
            this.setFeedback("Blokir username dicabut", false);
         });
         return var15;
      }
   }

   private void renderChipStrip(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      List<String> var5,
      boolean var6,
      int var7,
      int var8,
      float var9,
      UiTheme var10,
      Consumer<String> var11
   ) {
      if (var5.isEmpty()) {
         Gfx.text(var1, "Kosong (tidak ada filter aktif)", Ui.F, var2, var3 + 2.0F, 5.9F, Col.alpha(ThemeRenderer.getTextMuted(), var9 * 0.8F));
      } else {
         float var12 = var2;
         int var13 = Math.min(var5.size(), 5);

         for (int var14 = 0; var14 < var13; var14++) {
            String var15 = (String)var5.get(var14);
            String var16 = (var6 ? "@" : "") + var15 + " x";
            float var17 = Math.min(var4 * 0.48F, Gfx.textWidth(var16, Ui.F, 5.9F) + 12.0F);
            if (var12 + var17 > var2 + var4) {
               break;
            }

            boolean var18 = this.isBodyHovered(var7, var8, var12, var3, var17, 14.0F);
            ThemeRenderer.drawPill(var1, var12, var3, var17, 14.0F, ThemeRenderer.radius(7.0F, 2.0F), false, var18, var9);
            Gfx.textCentered(
               var1,
               Gfx.ellipsize(var16, Ui.F, 5.8F, var17 - 6.0F),
               Ui.F,
               var12 + var17 * 0.5F,
               var3 + 3.8F,
               5.8F,
               Col.alpha(ThemeRenderer.getTextPrimary(), var9)
            );
            this.hitBoxes.add(new StreamBridgeScreen.HitBox(var12, var3, var17, 14.0F, true, () -> var11.accept(var15)));
            var12 += var17 + 4.0F;
         }

         if (var5.size() > var13) {
            Gfx.text(
               var1,
               "+" + (var5.size() - var13),
               Ui.F,
               Math.min(var2 + var4 - 18.0F, var12 + 2.0F),
               var3 + 3.8F,
               5.9F,
               Col.alpha(ThemeRenderer.getTextMuted(), var9)
            );
         }
      }
   }

   private void drawTextInput(
      GuiGraphics var1, int var2, float var3, float var4, float var5, float var6, String var7, int var8, int var9, float var10, UiTheme var11
   ) {
      this.drawTextInput(var1, var2, var3, var4, var5, var6, var7, false, var8, var9, var10, var11);
   }

   private void drawTextInput(
      GuiGraphics var1, int var2, float var3, float var4, float var5, float var6, String var7, boolean var8, int var9, int var10, float var11, UiTheme var12
   ) {
      boolean var13 = this.focusedField == var2;
      boolean var14 = this.isBodyHovered(var9, var10, var3, var4, var5, var6);
      float var15 = ThemeRenderer.radius(5.0F, 2.0F);
      Gfx.round(var1, var3, var4, var5, var6, var15, Col.alpha(ThemeRenderer.getInputBg(), var11));
      int var16 = var13 ? ThemeRenderer.getAccent() : (var14 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getDividerColor());
      Gfx.roundOutline(var1, var3, var4, var5, var6, var15, var13 ? 1.0F : 0.65F, Col.alpha(var16, var11));
      String var17 = this.getFieldValue(var2);
      boolean var18 = var17.isEmpty();
      String var19 = var18
         ? var7
         : (
            var8
               ? (
                  var2 == 1
                     ? "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022"
                     : "\u2022".repeat(Math.max(6, Math.min(28, var17.length())))
               )
               : var17
         );
      float var20 = Gfx.textWidth(var19, Ui.F, 7.0F);
      float var21 = Math.max(0.0F, var20 - (var5 - 12.0F));
      if (var13 && this.selectAll && !var18) {
         Gfx.round(var1, var3 + 5.0F, var4 + 3.0F, Math.min(var5 - 10.0F, var20 + 2.0F), var6 - 6.0F, 2.0F, Col.alpha(ThemeRenderer.getAccent(), var11 * 0.45F));
      }

      String var22 = Gfx.ellipsize(var19, Ui.F, 7.0F, var5 - 12.0F);
      if (!var18 && var21 > 0.0F) {
         int var23 = Math.max(4, var19.length() / 2);

         while (var23 < var19.length() && Gfx.textWidth(var19.substring(var19.length() - var23), Ui.F, 7.0F) < var5 - 14.0F) {
            var23++;
         }

         var22 = var19.substring(Math.max(0, var19.length() - var23 + 1));
      }

      Gfx.text(
         var1,
         var22,
         Ui.F,
         var3 + 6.0F,
         var4 + (var6 - 7.0F) * 0.5F,
         7.0F,
         Col.alpha(var18 ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var11)
      );
      if (var13 && !this.selectAll && System.currentTimeMillis() / 500L % 2L == 0L) {
         float var24 = var18 ? 0.0F : Gfx.textWidth(var22, Ui.F, 7.0F);
         Gfx.rect(var1, Math.min(var3 + var5 - 5.0F, var3 + 6.0F + var24 + 1.0F), var4 + 4.0F, 0.9F, var6 - 8.0F, Col.alpha(ThemeRenderer.getAccent(), var11));
      }

      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var3, var4, var5, var6, true, () -> {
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
      UiTheme var12,
      Runnable var13
   ) {
      boolean var14 = this.isBodyHovered(var9, var10, var2, var3, var4, var5);
      float var15 = ThemeRenderer.radius(var5 * 0.5F, 2.5F);
      if (var8) {
         Gfx.round(var1, var2, var3, var4, var5, var15, Col.alpha(ThemeRenderer.getDangerBg(var14), var11));
         Gfx.roundOutline(var1, var2, var3, var4, var5, var15, 0.7F, Col.alpha(ThemeRenderer.getDangerBorder(), var11));
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var6, Ui.FB, 6.6F, var4 - 8.0F),
            Ui.FB,
            var2 + var4 * 0.5F,
            var3 + (var5 - 6.6F) * 0.5F - 0.3F,
            6.6F,
            Col.alpha(ThemeRenderer.getTextPrimary(), var11)
         );
      } else {
         ThemeRenderer.drawPill(var1, var2, var3, var4, var5, var15, var7, var14, var11);
         int var16 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getPillText(false);
         Gfx.textCentered(
            var1, Gfx.ellipsize(var6, Ui.FB, 6.6F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.6F) * 0.5F - 0.3F, 6.6F, Col.alpha(var16, var11)
         );
      }

      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var4, var5, true, var13));
   }

   private void drawTogglePill(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      float var5,
      String var6,
      boolean var7,
      int var8,
      int var9,
      float var10,
      UiTheme var11,
      Runnable var12
   ) {
      boolean var13 = this.isBodyHovered(var8, var9, var2, var3, var4, var5);
      float var14 = ThemeRenderer.radius(var5 * 0.5F, 2.5F);
      ThemeRenderer.drawPill(var1, var2, var3, var4, var5, var14, var7, var13, var10);
      String var15 = var6 + (var7 ? ": ON" : ": OFF");
      int var16 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted();
      Gfx.textCentered(
         var1, Gfx.ellipsize(var15, Ui.FB, 6.4F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.4F) * 0.5F - 0.3F, 6.4F, Col.alpha(var16, var10)
      );
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var4, var5, true, var12));
   }

   private void drawStepper(
      GuiGraphics var1,
      float var2,
      float var3,
      float var4,
      float var5,
      String var6,
      int var7,
      int var8,
      float var9,
      UiTheme var10,
      Runnable var11,
      Runnable var12
   ) {
      float var13 = ThemeRenderer.radius(var5 * 0.5F, 2.5F);
      ThemeRenderer.drawPill(var1, var2, var3, var4, var5, var13, false, false, var9);
      float var14 = Math.min(18.0F, var4 * 0.22F);
      boolean var15 = this.isBodyHovered(var7, var8, var2, var3, var14, var5);
      boolean var16 = this.isBodyHovered(var7, var8, var2 + var4 - var14, var3, var14, var5);
      if (var15) {
         Gfx.round(var1, var2 + 1.0F, var3 + 1.0F, var14 - 1.0F, var5 - 2.0F, var13, Col.alpha(ThemeRenderer.getAccent(), var9 * 0.25F));
      }

      if (var16) {
         Gfx.round(var1, var2 + var4 - var14, var3 + 1.0F, var14 - 1.0F, var5 - 2.0F, var13, Col.alpha(ThemeRenderer.getAccent(), var9 * 0.25F));
      }

      Gfx.textCentered(var1, "-", Ui.FB, var2 + var14 * 0.5F, var3 + (var5 - 7.0F) * 0.5F - 0.3F, 7.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      Gfx.textCentered(var1, "+", Ui.FB, var2 + var4 - var14 * 0.5F, var3 + (var5 - 7.0F) * 0.5F - 0.3F, 7.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      Gfx.textCentered(
         var1,
         Gfx.ellipsize(var6, Ui.FB, 6.2F, var4 - var14 * 2.0F - 4.0F),
         Ui.FB,
         var2 + var4 * 0.5F,
         var3 + (var5 - 6.2F) * 0.5F - 0.3F,
         6.2F,
         Col.alpha(ThemeRenderer.getTextPrimary(), var9)
      );
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var14, var5, true, var11));
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2 + var4 - var14, var3, var14, var5, true, var12));
   }

   private void drawStatusPill(GuiGraphics var1, float var2, float var3, BridgeStatus var4, float var5) {
      int var6 = switch (var4) {
         case CONNECTED -> -12985974;
         case CONNECTING, RECONNECTING -> -20448;
         case ERROR -> -41364;
         default -> -7562315;
      };
      float var7 = Gfx.textWidth(var4.label, Ui.FB, 5.8F) + 12.0F;
      float var8 = var2 - var7;
      Gfx.round(var1, var8, var3, var7, 13.0F, ThemeRenderer.radius(6.5F, 2.0F), Col.alpha(var6, var5 * 0.18F));
      Gfx.roundOutline(var1, var8, var3, var7, 13.0F, ThemeRenderer.radius(6.5F, 2.0F), 0.6F, Col.alpha(var6, var5 * 0.72F));
      Gfx.textCentered(var1, var4.label, Ui.FB, var8 + var7 * 0.5F, var3 + 3.4F, 5.8F, Col.alpha(var6, var5));
   }

   private boolean isBandVisible(float var1, float var2) {
      return var1 + var2 >= this.bodyY - 10.0F && var1 <= this.bodyY + this.bodyH + 10.0F;
   }

   private boolean isBodyHovered(int var1, int var2, float var3, float var4, float var5, float var6) {
      return Ui.inside(var1, var2, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH) && Ui.inside(var1, var2, var3, var4, var5, var6);
   }

   private static int parsePortOrDefault(String var0, int var1) {
      if (var0 != null && !var0.isBlank()) {
         try {
            int var2 = Integer.parseInt(var0.trim());
            if (var2 >= 1024 && var2 <= 65535) {
               return var2;
            }
         } catch (NumberFormatException var3) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static String formatSecCompact(int var0) {
      if (var0 <= 0) {
         return "0d";
      } else {
         return var0 >= 60 && var0 % 60 == 0 ? var0 / 60 + "m" : var0 + "d";
      }
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (var1 != null && var1.button() == 0) {
         double var3 = var1.x();
         double var5 = var1.y();
         if (this.maxScroll > 1.0F && Ui.inside(var3, var5, this.trackX - 5.0F, this.trackY, 13.0F, this.trackH)) {
            this.draggingScrollbar = true;
            this.applyScrollbarDrag(var5);
            return true;
         } else if (this.durSliderW > 1.0F
            && Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)
            && Ui.inside(var3, var5, this.durSliderX - 4.0F, this.durSliderY, this.durSliderW + 8.0F, this.durSliderH)) {
            this.draggingChatDurationSlider = true;
            this.applyChatDurationDrag(var3);
            return true;
         } else if (this.notifVolSliderW > 1.0F
            && Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)
            && Ui.inside(var3, var5, this.notifVolSliderX - 4.0F, this.notifVolSliderY, this.notifVolSliderW + 8.0F, this.notifVolSliderH)) {
            this.draggingNotifVolumeSlider = true;
            this.applyNotifVolumeDrag(var3);
            return true;
         } else {
            if (Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)) {
               this.draggingBody = true;
               this.dragStartY = var5;
               this.dragStartScroll = this.scrollTarget;
               this.dragMoved = false;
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
      } else if (this.draggingChatDurationSlider) {
         this.applyChatDurationDrag(var1.x());
         return true;
      } else if (this.draggingNotifVolumeSlider) {
         this.applyNotifVolumeDrag(var1.x());
         return true;
      } else if (this.draggingScrollbar && this.maxScroll > 1.0F) {
         this.applyScrollbarDrag(var1.y());
         return true;
      } else if (this.draggingBody && this.maxScroll > 1.0F) {
         double var6 = var1.y() - this.dragStartY;
         if (Math.abs(var6) > 8.0) {
            this.dragMoved = true;
            this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.dragStartScroll - (float)var6));
         }

         return true;
      } else {
         return super.mouseDragged(var1, var2, var4);
      }
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      if (this.draggingChatDurationSlider) {
         this.draggingChatDurationSlider = false;
         ConfigManager.save();
         return true;
      } else if (this.draggingNotifVolumeSlider) {
         this.draggingNotifVolumeSlider = false;
         ConfigManager.save();
         return true;
      } else if (this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      } else {
         boolean var2 = this.draggingBody;
         boolean var3 = this.dragMoved;
         this.draggingBody = false;
         this.dragMoved = false;
         if (var1 != null && var1.button() == 0 && (!var2 || !var3)) {
            double var4 = var1.x();
            double var6 = var1.y();
            boolean var8 = false;
            int var9 = this.focusedField;
            this.focusedField = 0;

            for (int var10 = this.hitBoxes.size() - 1; var10 >= 0; var10--) {
               StreamBridgeScreen.HitBox var11 = this.hitBoxes.get(var10);
               if ((!var11.clippedToBody || Ui.inside(var4, var6, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH))
                  && Ui.inside(var4, var6, var11.x, var11.y, var11.w, var11.h)) {
                  var8 = true;
                  UiSounds.play(UiSounds.CLICK, 1.08F);
                  var11.action.run();
                  break;
               }
            }

            if (!var8 && var9 != 0) {
               this.selectAll = false;
            }

            return true;
         } else {
            return super.mouseReleased(var1);
         }
      }
   }

   private void applyChatDurationDrag(double var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.durSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.durSliderX) / Math.max(1.0, (double)this.durSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         int var5 = 15 + Math.round(var4 * 165.0F / 5.0F) * 5;
         var3.streamChatDurationSec = Math.max(15, Math.min(180, var5));
      }
   }

   private void applyNotifVolumeDrag(double var1) {
      LZConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.notifVolSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.notifVolSliderX) / Math.max(1.0, (double)this.notifVolSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         var3.streamNotifSoundVolume = Math.round(var4 * 20.0F) / 20.0F;
      }
   }

   private void applyScrollbarDrag(double var1) {
      float var3 = (float)((var1 - this.trackY) / Math.max(1.0, (double)this.trackH));
      var3 = Math.max(0.0F, Math.min(1.0F, var3));
      this.scrollTarget = var3 * this.maxScroll;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.maxScroll > 1.0F && Ui.inside(var1, var3, this.bodyX - 8.0F, this.bodyY - 8.0F, this.bodyW + 20.0F, this.bodyH + 16.0F)) {
         this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.scrollTarget - (float)var7 * 24.0F));
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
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
                  String var7 = clipboardGet();
                  String var6 = (this.selectAll ? "" : var4) + var7;
                  this.setFieldValue(this.focusedField, var6);
                  this.selectAll = false;
                  ConfigManager.save();
                  return true;
               } else if (var2 != 259 && var2 != 261) {
                  if (var2 == 257) {
                     this.submitFocusedField();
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
               boolean var5 = this.focusedField == 1 && !this.revealZymuKey || this.focusedField == 8 && !this.revealSociaBuzzUrl;
               if (var5) {
                  return true;
               } else {
                  clipboardSet(var4);
                  if (var2 == 88) {
                     this.setFieldValue(this.focusedField, "");
                     this.selectAll = false;
                  }

                  return true;
               }
            }
         } else if (var2 == 256) {
            this.onClose();
            return true;
         } else {
            return super.keyPressed(var1);
         }
      }
   }

   private void submitFocusedField() {
      StreamBridgeManager var1 = StreamBridgeManager.get();
      LZConfig var2 = ConfigManager.get();
      switch (this.focusedField) {
         case 1:
            this.flushInputsToConfig();
            StreamBridgeLicenseManager.LicenseResult var10 = var1.activateLicense(this.tiktokUserInput, this.licenseInput);
            if (var10.valid) {
               this.licenseInput = var10.normalizedKey;
            }

            this.setFeedback(var10.message, !var10.valid);
            break;
         case 2:
            this.flushInputsToConfig();
            if (!this.youtubeInput.trim().isEmpty()) {
               if (var1.connectYouTube(this.youtubeInput.trim())) {
                  this.setFeedback("Connecting... YouTube Live", false);
               } else {
                  String var9 = var1.lastConnectionError();
                  this.setFeedback(var9.isEmpty() ? "Aktivasi Zymu Key dulu" : var9, true);
               }
            }
            break;
         case 3:
         case 7:
            boolean var8 = var2 != null && var2.streamTiktokLocalMode;
            String var11 = this.tiktokSignInput == null ? "" : this.tiktokSignInput.trim();
            String var5 = var8 ? this.tiktokLocalInput.trim() : this.tiktokUserInput.trim();
            if (!var8 && isLocalBridgeUrl(var11)) {
               var8 = true;
               if (var2 != null) {
                  var2.streamTiktokLocalMode = true;
               }

               var5 = var11;
               this.tiktokLocalInput = var11;
            } else if (!var8 && isLocalBridgeUrl(var5)) {
               var8 = true;
               if (var2 != null) {
                  var2.streamTiktokLocalMode = true;
               }

               this.tiktokLocalInput = var5;
            }

            this.flushInputsToConfig();
            if (!var5.isEmpty()) {
               if (var1.connectTikTokByMode(var8, var5)) {
                  this.setFeedback("Connecting... TikTok Live", false);
               } else {
                  String var6 = var1.lastConnectionError();
                  this.setFeedback(var6.isEmpty() ? "Zymu Key tidak cocok untuk akun TikTok ini" : var6, true);
               }
            } else if (this.focusedField == 7) {
               this.setFeedback("Sign URL / Local Bridge TikTok disimpan", false);
            }
            break;
         case 4:
            int var7 = parsePortOrDefault(this.saweriaPortInput, 21214);
            this.saweriaPortInput = Integer.toString(var7);
            this.flushInputsToConfig();
            if (var1.startSaweria(var7)) {
               this.setFeedback("Saweria aktif di port " + var7, false);
            } else {
               String var4 = var1.lastConnectionError();
               this.setFeedback(var4.isEmpty() ? "Aktivasi Zymu Key dulu" : var4, true);
            }
            break;
         case 5:
            if (var1.banwords().addBanword(this.banwordInput)) {
               this.banwordInput = "";
               this.setFeedback("Banword ditambahkan", false);
            }
            break;
         case 6:
            if (var1.blockedUsers().blockUsername(this.blockUserInput)) {
               this.blockUserInput = "";
               this.setFeedback("Username diblokir", false);
            }
            break;
         case 8:
            this.flushInputsToConfig();
            if (!this.sociaBuzzUrlInput.trim().isEmpty()) {
               if (var1.connectSociaBuzz(this.sociaBuzzUrlInput.trim())) {
                  this.setFeedback("Connecting... SociaBuzz", false);
               } else {
                  String var3 = var1.lastConnectionError();
                  this.setFeedback(var3.isEmpty() ? "Aktivasi Zymu Key dulu" : var3, true);
               }
            }
            break;
         case 9:
            this.addRequestBlacklistFromInput();
      }
   }

   public boolean charTyped(CharacterEvent var1) {
      if (this.focusedField != 0 && var1 != null) {
         String var2 = var1.codepointAsString();
         if (var2 != null && !var2.isEmpty() && !Character.isISOControl(var2.charAt(0))) {
            String var3 = this.selectAll ? "" : this.getFieldValue(this.focusedField);
            this.selectAll = false;
            int var4 = this.focusedField != 7 && this.focusedField != 8 ? 160 : 360;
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
         UiSounds.play(UiSounds.CLOSE, 0.95F);
      }
   }

   private static final class HitBox {
      final float x;
      final float y;
      final float w;
      final float h;
      final boolean clippedToBody;
      final Runnable action;

      HitBox(float var1, float var2, float var3, float var4, boolean var5, Runnable var6) {
         this.x = var1;
         this.y = var2;
         this.w = var3;
         this.h = var4;
         this.clippedToBody = var5;
         this.action = var6;
      }
   }
}
