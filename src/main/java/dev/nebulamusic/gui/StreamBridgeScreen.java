package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.bridge.SociaBuzzBridge;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.config.ChatColors;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.media.BridgeLauncher;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.render.ChatBubble3dManager;
import dev.nebulamusicmusic.render.ExtraHud;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.StreamHudRenderer;
import dev.nebulamusicmusic.render.ZymuImageTextureCache;
import dev.nebulamusicmusic.streambridge.LiveTimerManager;
import dev.nebulamusicmusic.streambridge.StreamBridgeLicenseManager;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.StreamSoundLibrary;
import dev.nebulamusicmusic.streambridge.filtering.RequestBlacklistManager;
import dev.nebulamusicmusic.streambridge.integration.BridgeStatus;
import dev.nebulamusicmusic.streambridge.pipeline.StreamFollowEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamLiveMetrics;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import dev.nebulamusicmusic.streambridge.request.RequestAccessMode;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class StreamBridgeScreen extends class_437 {
   private static final int FIELD_LICENSE = 1;
   private static final int FIELD_YOUTUBE = 2;
   private static final int FIELD_TIKTOK = 3;
   private static final int FIELD_SAWERIA_PORT = 4;
   private static final int FIELD_BANWORD = 5;
   private static final int FIELD_BLOCK_USER = 6;
   private static final int FIELD_TIKTOK_SIGN = 7;
   private static final int FIELD_SOCIABUZZ = 8;
   private static final int FIELD_REQUEST_BLACKLIST = 9;
   private static final int FIELD_DEVICE_BRAND = 10;
   private static final int FIELD_DEVICE_SOC = 11;
   private static final int FIELD_GOAL_TITLE = 12;
   private static final int FIELD_GOAL_TARGET = 13;
   private static final int FIELD_TIMER_INIT_MIN = 14;
   private static final int FIELD_TIMER_TIER_AMOUNT = 15;
   private static final int FIELD_TIMER_TIER_SEC = 16;
   private final class_437 parent;
   private final List<StreamBridgeScreen.HitBox> hitBoxes = new ArrayList<>(64);
   private int streamPage = 0;
   private static final String[] STREAM_PAGES = {"Sources", "Chat", "HUD Editor", "Alerts", "Requests", "Filters", "Overlay"};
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
   private String youtubeInput = "";
   private String tiktokUserInput = "";
   private String tiktokSignInput = "";
   private String tiktokLocalInput = "ws://localhost:21213";
   private String saweriaPortInput = "21214";
   private String sociaBuzzUrlInput = "";
   private String banwordInput = "";
   private String blockUserInput = "";
   private String requestBlacklistInput = "";
   private String deviceBrandInput = "";
   private String deviceSocInput = "";
   private String goalTitleInput = "Target Donasi Stream";
   private String goalTargetInput = "100000";
   private String timerInitMinInput = "30";
   private String timerTierAmountInput = "5000";
   private String timerTierSecInput = "360";
   private String feedbackMsg = "";
   private boolean feedbackError = false;
   private long feedbackUntilMs = 0L;

   public StreamBridgeScreen(class_437 var1) {
      super(class_2561.method_43470("Nebula Stream"));
      this.parent = var1;
      this.loadInitialBuffers();
   }

   private void loadInitialBuffers() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null) {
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
         this.deviceBrandInput = var1.streamDeviceBrandOverride != null ? var1.streamDeviceBrandOverride : "";
         this.deviceSocInput = var1.streamDeviceSocOverride != null ? var1.streamDeviceSocOverride : "";
         this.goalTitleInput = var1.streamDonationGoalTitle != null && !var1.streamDonationGoalTitle.isBlank()
            ? var1.streamDonationGoalTitle
            : "Target Donasi Stream";
         this.goalTargetInput = Long.toString(Math.max(1000L, var1.streamDonationGoalTargetIdr));
         this.timerInitMinInput = Integer.toString(Math.max(1, Math.round(var1.streamTimerInitialSec / 60.0F)));
      }
   }

   private void flushInputsToConfig() {
      NebulaConfig var1 = ConfigManager.get();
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
         var1.streamDeviceBrandOverride = this.deviceBrandInput == null ? "" : this.deviceBrandInput.trim();
         var1.streamDeviceSocOverride = this.deviceSocInput == null ? "" : this.deviceSocInput.trim();
         var1.streamDonationGoalTitle = this.goalTitleInput != null && !this.goalTitleInput.isBlank() ? this.goalTitleInput.trim() : "Target Donasi Stream";
         var1.streamDonationGoalTargetIdr = parseGoalTargetOrDefault(this.goalTargetInput, 100000L);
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
         return var3.isEmpty() ? "Connected" : (var3.startsWith("Connected") ? var3 : "Connected · " + var3);
      } else {
         return var3.isEmpty() ? var2 : var3;
      }
   }

   private static int cardStatusColor(BridgeStatus var0, UiTheme var1) {
      return switch (var0) {
         case CONNECTED -> -12985974;
         case CONNECTING, RECONNECTING -> -20448;
         case ERROR -> -41364;
         default -> NebulaSkin.getTextMuted();
      };
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 1.05F);
      StreamBridgeManager.get().syncFromConfig();
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25422() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   private void setFeedback(String var1, boolean var2) {
      this.feedbackMsg = var1 == null ? "" : var1;
      this.feedbackError = var2;
      this.feedbackUntilMs = System.currentTimeMillis() + 4500L;
   }

   private String getFieldValue(int var1) {
      NebulaConfig var2 = ConfigManager.get();
      boolean var3 = var2 != null && var2.streamTiktokLocalMode;

      return switch (var1) {
         case 2 -> this.youtubeInput;
         case 3 -> var3 ? this.tiktokLocalInput : this.tiktokUserInput;
         case 4 -> this.saweriaPortInput;
         case 5 -> this.banwordInput;
         case 6 -> this.blockUserInput;
         case 7 -> this.tiktokSignInput;
         case 8 -> this.sociaBuzzUrlInput;
         case 9 -> this.requestBlacklistInput;
         case 10 -> this.deviceBrandInput;
         case 11 -> this.deviceSocInput;
         case 12 -> this.goalTitleInput;
         case 13 -> this.goalTargetInput;
         case 14 -> this.timerInitMinInput;
         case 15 -> this.timerTierAmountInput;
         case 16 -> this.timerTierSecInput;
         case 17 -> ConfigManager.get() == null ? "" : ConfigManager.get().streamCustomOverlayPath;
         default -> "";
      };
   }

   private void setFieldValue(int var1, String var2) {
      String var3 = var2 == null ? "" : var2;
      NebulaConfig var4 = ConfigManager.get();
      boolean var5 = var4 != null && var4.streamTiktokLocalMode;
      switch (var1) {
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
            StringBuilder var9 = new StringBuilder(var3.length());

            for (int var11 = 0; var11 < var3.length(); var11++) {
               char var12 = var3.charAt(var11);
               if (var12 >= '0' && var12 <= '9') {
                  var9.append(var12);
               }
            }

            this.saweriaPortInput = var9.length() > 5 ? var9.substring(0, 5) : var9.toString();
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
            break;
         case 10:
            this.deviceBrandInput = var3;
            if (var4 != null) {
               var4.streamDeviceBrandOverride = var3.trim();
            }
            break;
         case 11:
            this.deviceSocInput = var3;
            if (var4 != null) {
               var4.streamDeviceSocOverride = var3.trim();
            }
            break;
         case 12:
            this.goalTitleInput = var3;
            if (var4 != null && !var3.isBlank()) {
               var4.streamDonationGoalTitle = var3.trim();
            }
            break;
         case 13:
            StringBuilder var6 = new StringBuilder(var3.length());

            for (int var7 = 0; var7 < var3.length(); var7++) {
               char var8 = var3.charAt(var7);
               if (var8 >= '0' && var8 <= '9') {
                  var6.append(var8);
               }
            }

            this.goalTargetInput = var6.length() > 10 ? var6.substring(0, 10) : var6.toString();
            if (var4 != null && !this.goalTargetInput.isEmpty()) {
               var4.streamDonationGoalTargetIdr = parseGoalTargetOrDefault(this.goalTargetInput, var4.streamDonationGoalTargetIdr);
            }
            break;
         case 14:
            this.timerInitMinInput = keepDigits(var3, 4);
            break;
         case 15:
            this.timerTierAmountInput = keepDigits(var3, 9);
            break;
         case 16:
            this.timerTierSecInput = keepDigits(var3, 5);
            break;
         case 17:
            if (var4 != null) { var4.streamCustomOverlayPath = var3.trim(); ConfigManager.save(); }
            break;
      }
   }

   private static String clipboardGet() {
      try {
         class_310 var0 = class_310.method_1551();
         if (var0 != null && var0.field_1774 != null) {
            String var1 = var0.field_1774.method_1460();
            return var1 == null ? "" : var1.trim().replaceAll("[\\r\\n]+", "");
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static void clipboardSet(String var0) {
      try {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1774 != null) {
            var1.field_1774.method_1455(var0 == null ? "" : var0);
         }
      } catch (Throwable var2) {
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      ThemeRenderer.syncClientPalette();
      Anim.frame();
      this.hitBoxes.clear();
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 16.0F : 9.5F);
      if (this.closing && this.openT < 0.02F) {
         if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
         }
      } else {
         float var5 = Anim.easeOutCubic(this.openT);
         this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.scrollTarget));
         this.scroll = Anim.approach(this.scroll, this.scrollTarget, 16.0F);
         int var6 = this.field_22789;
         int var7 = this.field_22790;
         UiTheme var8 = ThemeRenderer.getTheme();
         NebulaConfig var9 = ConfigManager.get();
         StreamBridgeManager var10 = StreamBridgeManager.get();
         boolean var11 = var10.isActivated();
         // Latar tipis saja: kaca cair digambar di bawah lapisan GUI.
         if (this.field_22787 == null || this.field_22787.field_1687 == null) {
            var1.method_25294(0, 0, var6, var7, 0x66050310);
         }
         NebulaSkin.frame(var1);
         float var12 = Math.min(730.0F, Math.max(290.0F, var6 - 34.0F));
         float var13 = Math.min(456.0F, Math.max(200.0F, var7 - 28.0F));
         float var14 = (var6 - var12) * 0.5F;
         float var15 = (var7 - var13) * 0.5F + (1.0F - var5) * 14.0F;
         float var16 = ThemeRenderer.radius(15.0F, 3.5F);
         NebulaSkin.drawPanel(var1, var14, var15, var12, var13, var16, var5);

         float var17 = var12 < 420.0F ? 52.0F : 44.0F;
         float var18 = 12.0F;
         float var19 = var14 + var18 + 9.0F;
         float var20 = var15 + 18.0F;
         if (!Gfx.isUltraPerf() && !var8.isFlat) {
            Gfx.blob(var1, var19, var20, 13.0F, Col.alpha(NebulaSkin.getAccent(), var5 * 0.24F));
         }

         Gfx.circle(var1, var19, var20, 9.5F, Col.alpha(NebulaSkin.getAccent(), var5 * 0.16F));
         Icons.draw(var1, "stream", var19, var20, 10.5F, Col.alpha(NebulaSkin.getAccent(), var5));
         Gfx.text(var1, "NEBULA STREAM", Ui.FB, var14 + var18 + 24.0F, var15 + 10.0F, 9.6F, Col.alpha(NebulaSkin.getTextPrimary(), var5));
         String var21 = "Live Chat, Donasi & !sr Request";
         float var22 = Math.max(80.0F, var12 - 180.0F);
         Gfx.text(
            var1, Gfx.ellipsize(var21, Ui.F, 6.6F, var22), Ui.F, var14 + var18 + 24.0F, var15 + 21.5F, 6.6F, Col.alpha(NebulaSkin.getTextMuted(), var5)
         );
         float var23 = 60.0F;
         float var24 = 19.0F;
         float var25 = var14 + var12 - var18 - var23;
         float var26 = var15 + 11.0F;
         boolean var27 = Ui.inside(var2, var3, var25, var26, var23, var24);
         NebulaSkin.drawPill(var1, var25, var26, var23, var24, ThemeRenderer.radius(var24 * 0.5F, 2.5F), false, var27, var5);
         Gfx.textCentered(var1, "Kembali", Ui.FB, var25 + var23 * 0.5F, var26 + 5.6F, 7.0F, Col.alpha(NebulaSkin.getTextPrimary(), var5));
         this.hitBoxes.add(new StreamBridgeScreen.HitBox(var25, var26, var23, var24, false, this::method_25419));
         String var28 = var11 ? "NEBULA STREAM AKTIF" : "NEBULA STREAM NONAKTIF";
         float var29 = Gfx.textWidth(var28, Ui.FB, 6.2F) + 14.0F;
         float var30 = var25 - var29 - 6.0F;
         float var31 = var26 + 1.0F;
         if (var30 > var14 + var18 + 116.0F) {
            int var32 = var11 ? -12985974 : -20448;
            float var33 = ThemeRenderer.radius(8.5F, 2.0F);
            if (!Gfx.isUltraPerf() && !var8.isFlat && var11) {
               Gfx.glow(var1, var30, var31, var29, 17.0F, var33, 2.5F, Col.alpha(var32, var5 * 0.22F));
            }

            Gfx.roundGradient(var1, var30, var31, var29, 17.0F, var33, Col.alpha(var32, var5 * 0.24F), Col.alpha(var32, var5 * 0.12F));
            Gfx.roundOutline(var1, var30, var31, var29, 17.0F, var33, 0.75F, Col.alpha(var32, var5 * 0.78F));
            Gfx.textCentered(var1, var28, Ui.FB, var30 + var29 * 0.5F, var31 + 5.0F, 6.2F, Col.alpha(var32, var5));
         }

         StreamLiveMetrics var48 = var10.metrics();
         String var49 = "♥ "
            + var48.likeText()
            + "   ·   Penonton "
            + var48.viewerText()
            + "   ·   Gift "
            + var48.giftCoinsText()
            + " koin   ·   "
            + var48.donationIdrText();
         float var34 = var15 + var17 - 12.0F;
         Gfx.text(
            var1,
            Gfx.ellipsize(var49, Ui.F, 6.4F, var12 - var18 * 2.0F),
            Ui.F,
            var14 + var18,
            var34,
            6.4F,
            Col.alpha(NebulaSkin.getAccentSecondary(), var5 * 0.92F)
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

         if (!Gfx.isUltraPerf() && !var8.isFlat) {
            float var50 = var12 - var18 * 2.0F;
            Gfx.gradientH(
               var1,
               var14 + var18,
               var15 + var17 + 2.0F,
               var50 * 0.5F,
               0.8F,
               Col.alpha(NebulaSkin.getAccent(), var5 * 0.35F),
               Col.alpha(ThemeRenderer.getDividerColor(), var5 * 0.95F)
            );
            Gfx.gradientH(
               var1,
               var14 + var18 + var50 * 0.5F,
               var15 + var17 + 2.0F,
               var50 * 0.5F,
               0.8F,
               Col.alpha(ThemeRenderer.getDividerColor(), var5 * 0.95F),
               Col.alpha(ThemeRenderer.getDividerColor(), 0.0F)
            );
         } else {
            Gfx.rect(var1, var14 + var18, var15 + var17 + 2.0F, var12 - var18 * 2.0F, 0.7F, Col.alpha(ThemeRenderer.getDividerColor(), var5));
         }

         // Client-style responsive navigation: compact screens use two rows.
         int columns = var12 < 520.0F ? 4 : STREAM_PAGES.length;
         int rows = (STREAM_PAGES.length + columns - 1) / columns;
         float tabX = var14 + var18;
         float tabY = var15 + var17 + 5.0F;
         float tabW = (var12 - var18 * 2.0F - (columns - 1) * 3.0F) / columns;
         for (int i = 0; i < STREAM_PAGES.length; i++) {
            final int page = i;
            float x = tabX + (i % columns) * (tabW + 3.0F);
            float y = tabY + (i / columns) * 23.0F;
            boolean selected = streamPage == i;
            boolean hover = Ui.inside(var2, var3, x, y, tabW, 20.0F);
            NebulaSkin.drawPill(var1, x, y, tabW, 20.0F, ThemeRenderer.radius(8.0F, 2.0F), selected, hover, var5);
            Gfx.textCentered(var1, Gfx.ellipsize(STREAM_PAGES[i], Ui.FB, 6.8F, tabW - 5.0F), Ui.FB, x + tabW * 0.5F, y + 6.0F, 6.8F, Col.alpha(selected ? NebulaSkin.getAccent() : NebulaSkin.getTextPrimary(), var5));
            this.hitBoxes.add(new HitBox(x, y, tabW, 20.0F, false, () -> {
               if (this.streamPage != page) {
                  this.streamPage = page;
                  this.scroll = this.scrollTarget = 0.0F;
                  this.focusedField = 0;
               }
            }));
         }
         this.bodyX = var14 + var18;
         this.bodyY = tabY + 25.0F + (rows - 1) * 23.0F;
         this.bodyW = var12 - var18 * 2.0F - 8.0F;
         this.bodyH = Math.max(20.0F, var15 + var13 - var18 - this.bodyY);
         var1.method_44379((int)this.bodyX - 2, (int)this.bodyY, (int)(this.bodyX + this.bodyW + 2), (int)(this.bodyY + this.bodyH));
         boolean var51 = this.bodyW >= 490.0F;
         float var53 = this.bodyW;
         float var40 = this.bodyX;
         float var41 = this.bodyX;
         float var42 = this.bodyY - this.scroll;
         float var43 = var42;
         switch (this.streamPage) {
            case 0:
               if (var51) {
                  var53 = (this.bodyW - 10.0F) * 0.5F;
                  var41 = this.bodyX + var53 + 10.0F;
                  var43 = this.bodyY - this.scroll;
               }
               var42 += this.renderYouTubeCard(var1, var40, var42, var53, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
               var42 += this.renderTikTokCard(var1, var40, var42, var53, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
               if (!var51) var43 = var42;
               var43 += this.renderSaweriaCard(var1, var41, var43, var53, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
               var43 += this.renderSociaBuzzCard(var1, var41, var43, var53, var2, var3, var5, var8, var9, var10, var11) + 8.0F;
               break;
            case 1:
               var43 += this.renderChatColorsCard(var1, var41, var43, var53, var2, var3, var5, var8, var9) + 8.0F;
               break;
            case 2:
               // Dedicated editor workspace; preview is a layout guide, not a live capture.
               if (var51) {
                  var53 = this.bodyW * 0.57F;
                  var41 = this.bodyX + var53 + 10.0F;
                  float previewW = this.bodyW - var53 - 10.0F;
                  float previewH = previewW * 9.0F / 16.0F;
                  if (this.isBandVisible(var43, previewH + 30.0F)) {
                     NebulaSkin.drawCard(var1, var41, var43, previewW, previewH + 30.0F, ThemeRenderer.radius(8.0F, 3.0F), false, var5);
                     Gfx.text(var1, "HUD Layout Guide", Ui.FB, var41 + 8.0F, var43 + 7.0F, 8.0F, Col.alpha(NebulaSkin.getTextPrimary(), var5));
                     Gfx.round(var1, var41 + 8.0F, var43 + 20.0F, previewW - 16.0F, previewH, 3.0F, Col.alpha(NebulaSkin.getAccent(), var5 * 0.14F));
                     Gfx.textCentered(var1, "16:9", Ui.F, var41 + previewW * 0.5F, var43 + 20.0F + previewH * 0.5F, 7.0F, Col.alpha(NebulaSkin.getTextMuted(), var5));
                  }
                  var43 += this.renderHudCard(var1, var40, var42, var53, var2, var3, var5, var8, var9) + 8.0F;
               } else {
                  var43 += this.renderHudCard(var1, var40, var43, var53, var2, var3, var5, var8, var9) + 8.0F;
               }
               break;
            case 3:
               var43 += this.renderStreamerExtraHudCard(var1, var41, var43, var53, var2, var3, var5, var8, var9) + 8.0F;
               var43 += this.renderLiveTimerCard(var1, var41, var43, var53, var2, var3, var5, var8, var9, var11) + 8.0F;
               break;
            case 4:
               var43 += this.renderRequestCard(var1, var41, var43, var53, var2, var3, var5, var8, var9, var10) + 8.0F;
               var43 += this.renderRequestBlacklistCard(var1, var41, var43, var53, var2, var3, var5, var8, var10) + 8.0F;
               break;
            case 5:
               var43 += this.renderFilterCard(var1, var41, var43, var53, var2, var3, var5, var8, var9, var10) + 8.0F;
               break;
            case 6:
               var43 += this.renderCustomOverlayCard(var1, var41, var43, var53, var2, var3, var5, var8, var9) + 8.0F;
               break;
         }
         float var44 = Math.max(var42, var43);
         this.contentHeight = Math.max(0.0F, var44 - (this.bodyY - this.scroll));
         this.maxScroll = Math.max(0.0F, this.contentHeight - this.bodyH);
         var1.method_44380();
         this.trackX = this.bodyX + this.bodyW + 3.0F;
         this.trackY = this.bodyY + 2.0F;
         this.trackH = Math.max(16.0F, this.bodyH - 4.0F);
         if (this.maxScroll > 1.0F) {
            Gfx.round(var1, this.trackX, this.trackY, 3.0F, this.trackH, 1.5F, Col.alpha(ThemeRenderer.getTrackBg(), var5 * 0.7F));
            float var45 = Math.max(0.14F, Math.min(1.0F, this.bodyH / Math.max(1.0F, this.contentHeight)));
            float var46 = Math.max(18.0F, this.trackH * var45);
            float var47 = this.trackY + (this.trackH - var46) * (this.scroll / this.maxScroll);
            Gfx.roundGradient(
               var1,
               this.trackX,
               var47,
               3.0F,
               var46,
               1.5F,
               Col.alpha(NebulaSkin.getAccentSecondary(), var5 * 0.9F),
               Col.alpha(NebulaSkin.getAccent(), var5 * 0.85F)
            );
         }
      }
   }



   private float renderYouTubeCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10, boolean var11
   ) {
      float var12 = 84.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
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
                  this.setFeedback(var3x.isEmpty() ? "Nebula Stream siap digunakan" : var3x, true);
               }
            }
         }
      );
      return var12;
   }

   private float renderTikTokCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10, boolean var11
   ) {
      boolean var12 = var9 != null && var9.streamTiktokLocalMode;
      float var13 = var12 ? 0.0F : 20.0F;
      float var14 = 104.0F + var13;
      if (!this.isBandVisible(var3, var14)) {
         return var14;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var14, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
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
      NebulaSkin.drawPill(var1, var16, var20, var22, 15.0F, ThemeRenderer.radius(7.5F, 2.0F), var12, var23, var7);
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
                  this.tiktokLocalInput = var5x;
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
                  this.setFeedback(var6x.isEmpty() ? "Nebula Stream tidak dapat menghubungkan akun TikTok ini" : var6x, true);
               }
            }
         }
      );
      return var14;
   }

   private float renderSaweriaCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10, boolean var11
   ) {
      float var12 = 84.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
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
      Gfx.text(var1, "Webhook URL:", Ui.F, var19, var15 + 1.0F, 5.9F, Col.alpha(NebulaSkin.getTextMuted(), var7));
      Gfx.text(var1, Gfx.ellipsize(var18, Ui.FB, 6.4F, var20), Ui.FB, var19, var15 + 9.0F, 6.4F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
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
                  this.setFeedback(var3x.isEmpty() ? "Aktivasi Nebula Stream siap digunakan" : var3x, true);
               }
            }
         }
      );
      return var12;
   }

   private float renderSociaBuzzCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10, boolean var11
   ) {
      float var12 = 88.0F;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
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
            + "  ·  "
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
                  this.setFeedback(var3x.isEmpty() ? "Nebula Stream siap digunakan" : var3x, true);
               }
            }
         }
      );
      return var12;
   }

   private float renderCustomOverlayCard(class_332 g,float x,float y,float w,int mx,int my,float alpha,UiTheme theme,NebulaConfig cfg) {
      float h=420;
      if (!isBandVisible(y,h)) return h;
      NebulaSkin.drawCard(g,x,y,w,h,ThemeRenderer.radius(10,3),false,alpha);
      Gfx.text(g,"Custom Overlay",Ui.FB,x+10,y+8,9,Col.alpha(NebulaSkin.getTextPrimary(),alpha));
      Gfx.text(g,"Stream only - Static image (PNG/JPG)",Ui.F,x+10,y+20,6.5F,Col.alpha(NebulaSkin.getTextMuted(),alpha));
      if (cfg==null) return h;
      float left=x+10, full=w-20, half=(full-5)/2;
      drawTogglePill(g,left,y+34,half,18,"Overlay",cfg.streamCustomOverlayEnabled,mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayEnabled=!cfg.streamCustomOverlayEnabled; ConfigManager.save();
      });
      drawTogglePill(g,left+half+5,y+34,half,18,"Chroma Key",cfg.streamCustomOverlayChroma,mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayChroma=!cfg.streamCustomOverlayChroma; ConfigManager.save();
      });
      drawTextInput(g,17,left,y+59,full,18,"Path file gambar di device",mx,my,alpha,theme);
      drawActionPill(g,left,y+82,half,18,"Paste path",false,false,mx,my,alpha,theme,()->{String path=clipboardGet(); if(path.isBlank()){setFeedback("Clipboard kosong",true); return;} setFieldValue(17,path); focusedField=0; setFeedback("Path ditempel",false);});
      drawActionPill(g,left+half+5,y+82,half,18,"Clear",false,false,mx,my,alpha,theme,()->{setFieldValue(17,""); focusedField=0; setFeedback("Path dihapus",false);});
      String[] names={"Green","Blue","Magenta","Cyan","White","Black"};
      int[] keys={0x00ff00,0x0000ff,0xff00ff,0x00ffff,0xffffff,0x000000};
      float third=(full-8)/3;
      for(int i=0;i<keys.length;i++){
         final int key=keys[i];
         drawActionPill(g,left+(i%3)*(third+4),y+108+(i/3)*20,third,18,names[i],cfg.streamCustomOverlayKey==key,false,mx,my,alpha,theme,()->{
            cfg.streamCustomOverlayKey=key; ConfigManager.save();
         });
      }
      drawStepper(g,left,y+152,full,18,"Tolerance "+Math.round(cfg.streamCustomOverlayTolerance*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayTolerance=Math.max(0,cfg.streamCustomOverlayTolerance-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayTolerance=Math.min(1,cfg.streamCustomOverlayTolerance+.05F); ConfigManager.save();});
      drawStepper(g,left,y+174,full,18,"Lebar "+Math.round(cfg.streamCustomOverlayWidth*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayWidth=Math.max(.05F,cfg.streamCustomOverlayWidth-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayWidth=Math.min(1,cfg.streamCustomOverlayWidth+.05F); ConfigManager.save();});
      drawStepper(g,left,y+196,full,18,"Opasitas "+Math.round(cfg.streamCustomOverlayOpacity*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayOpacity=Math.max(0F,cfg.streamCustomOverlayOpacity-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayOpacity=Math.min(1,cfg.streamCustomOverlayOpacity+.05F); ConfigManager.save();});
      drawStepper(g,left,y+218,full,18,"Posisi X "+Math.round(cfg.streamCustomOverlayX*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayX=Math.max(0,cfg.streamCustomOverlayX-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayX=Math.min(1,cfg.streamCustomOverlayX+.05F); ConfigManager.save();});
      drawStepper(g,left,y+240,full,18,"Posisi Y "+Math.round(cfg.streamCustomOverlayY*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayY=Math.max(0,cfg.streamCustomOverlayY-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayY=Math.min(1,cfg.streamCustomOverlayY+.05F); ConfigManager.save();});
      drawStepper(g,left,y+262,full,18,"Batas tinggi "+Math.round(cfg.streamCustomOverlayMaxHeight*100)+"%",mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayMaxHeight=Math.max(.05F,cfg.streamCustomOverlayMaxHeight-.05F); ConfigManager.save();
      },()->{cfg.streamCustomOverlayMaxHeight=Math.min(1,cfg.streamCustomOverlayMaxHeight+.05F); ConfigManager.save();});
      String overlayPath=cfg.streamCustomOverlayPath == null ? "" : cfg.streamCustomOverlayPath.trim();
      java.io.File overlayFile=new java.io.File(overlayPath);
      String lowerPath=overlayPath.toLowerCase(java.util.Locale.ROOT);
      boolean supportedImage=lowerPath.endsWith(".png") || lowerPath.endsWith(".jpg") || lowerPath.endsWith(".jpeg");
      String status=overlayPath.isEmpty() ? "Pilih path gambar lokal"
         : !supportedImage ? "Format harus PNG/JPG/JPEG"
         : !overlayFile.isFile() ? "File tidak ditemukan"
         : !overlayFile.canRead() ? "File tidak bisa dibaca"
         : overlayFile.length()>32L*1024*1024 ? "File melebihi 32 MB"
         : overlayFile.length()==0 ? "File kosong" : "File ditemukan";
      if (supportedImage && overlayFile.isFile() && overlayFile.canRead() && overlayFile.length()>0 && overlayFile.length()<=32L*1024*1024) {
         status=String.format(java.util.Locale.ROOT,"File ditemukan (%.1f MB)",overlayFile.length()/(1024.0*1024.0));
      }
      if (cfg.streamCustomOverlayEnabled && supportedImage && overlayFile.isFile()) {
         String renderStatus=dev.nebulamusicmusic.render.StreamCustomOverlay.loadStatus(overlayPath);
         if (!renderStatus.isEmpty()) status=renderStatus;
      }
      Gfx.text(g,status,Ui.F,left,y+296,6.2F,Col.alpha(NebulaSkin.getTextMuted(),alpha));
      drawActionPill(g,left,y+398,full,16,"Reset pengaturan overlay",false,false,mx,my,alpha,theme,()->{
         cfg.streamCustomOverlayX=.1F; cfg.streamCustomOverlayY=.1F; cfg.streamCustomOverlayWidth=.3F;
         cfg.streamCustomOverlayMaxHeight=1; cfg.streamCustomOverlayOpacity=1; cfg.streamCustomOverlayTolerance=.20F; cfg.streamCustomOverlayKey=0x00ff00;
         ConfigManager.save();
      });
      float previewY=y+318, previewH=68;
      Gfx.roundOutline(g,left,previewY,full,previewH,4,0.7F,Col.alpha(NebulaSkin.getTextMuted(),alpha*.45F));
      boolean shown=cfg.streamCustomOverlayEnabled && dev.nebulamusicmusic.render.StreamCustomOverlay.preview(g,left+3,previewY+3,full-6,previewH-6,cfg);
      if (!shown) Gfx.textCentered(g,"Preview belum tersedia",Ui.F,left+full*.5F,previewY+previewH*.5F-3,7,Col.alpha(NebulaSkin.getTextMuted(),alpha));
      return h;
   }

   private float renderChatColorsCard(class_332 g, float x, float y, float w, int mx, int my, float alpha, UiTheme theme, NebulaConfig cfg) {
      String[] labels = {"Default", "Putih", "Merah", "Oranye", "Kuning", "Hijau", "Cyan", "Biru", "Ungu", "Pink"};
      int cols = w >= 280 ? 5 : 3;
      int rows = (labels.length + cols - 1) / cols;
      float rowH = 17.0F;
      float sectionH = 19.0F + rows * rowH;
      float h = 42.0F + sectionH * 2.0F;
      if (!isBandVisible(y, h)) return h;
      NebulaSkin.drawCard(g, x, y, w, h, ThemeRenderer.radius(10, 3), false, alpha);
      Gfx.text(g, "Chat appearance", Ui.FB, x+10, y+8, 9, Col.alpha(NebulaSkin.getTextPrimary(), alpha));
      Gfx.text(g, "Warna nama dan pesan", Ui.F, x+10, y+19, 6.5F, Col.alpha(NebulaSkin.getTextMuted(), alpha));
      float bw = (w - 20 - (cols-1)*4) / cols;
      for (int group=0; group<2; group++) {
         final boolean name = group==0;
         float top = y+32+group*sectionH;
         Gfx.text(g, name ? "Nama viewer" : "Isi pesan", Ui.FB, x+10, top, 7, Col.alpha(NebulaSkin.getTextPrimary(), alpha));
         for (int i=0;i<labels.length;i++) {
            final int index=i;
            float bx=x+10+(i%cols)*(bw+4), by=top+11+(i/cols)*rowH;
            int selected=cfg==null ? 0 : (name ? cfg.streamChatNamePalette : cfg.streamChatBodyPalette);
            drawActionPill(g,bx,by,bw,14,labels[i],selected==i,false,mx,my,alpha,theme,()->{
               if (cfg!=null) {
                  if (name) cfg.streamChatNamePalette=index; else cfg.streamChatBodyPalette=index;
                  ConfigManager.save();
               }
            });
            Gfx.circle(g,bx+5,by+7,2,Col.alpha(ChatColors.color(i,-1),alpha));
         }
      }
      return h;
   }

   private float renderHudCard(class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9) {
      float var10 = 346.0F;
      if (!this.isBandVisible(var3, var10)) {
         this.durSliderW = 0.0F;
         this.notifVolSliderW = 0.0F;
         return var10;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var10, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      Gfx.text(var1, "Tampilan HUD & Chat 2D / 3D", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      float var11 = var2 + 10.0F;
      float var12 = (var4 - 26.0F) * 0.5F;
      boolean var13 = var9 != null && var9.streamBridgeEnabled;
      boolean var14 = var9 != null && var9.streamChatHud;
      boolean var15 = var9 != null && var9.streamChat3dMode;
      NebulaConfig.StreamChatDirection var16 = var9 != null ? var9.chatDirection() : NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP;
      NebulaConfig.StreamChatUiStyle var17 = var9 != null ? var9.chatUiStyle() : NebulaConfig.StreamChatUiStyle.RE_GLASS_CARD;
      boolean var18 = var9 != null && var9.streamAlertBanner;
      boolean var19 = var9 != null && var9.streamRequesterBadge;
      boolean var20 = var9 == null || var9.streamJoinNotify;
      boolean var21 = var9 == null || var9.streamQuickToggleButton;
      boolean var22 = var9 != null && (var9.showTopBar || var9.showTopbarIsland);
      boolean var23 = var9 == null || var9.streamNotifSoundEnabled;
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
      float var24 = var3 + 45.0F;
      this.drawActionPill(var1, var11, var24, var12, 18.0F, "Mode Chat: 2D HUD", !var15, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamChat3dMode = false;
            ConfigManager.save();
         }
      });
      this.drawActionPill(var1, var11 + var12 + 6.0F, var24, var12, 18.0F, "Mode Chat: 3D World", var15, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamChat3dMode = true;
            ConfigManager.save();
         }
      });
      float var25 = var3 + 67.0F;
      this.drawActionPill(
         var1, var11, var25, var12, 18.0F, "Arah: Bawah -> Atas", var16 == NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamChatDirection = NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP;
               ConfigManager.save();
               this.setFeedback("Arah Chat: Bawah -> Atas", false);
            }
         }
      );
      this.drawActionPill(
         var1,
         var11 + var12 + 6.0F,
         var25,
         var12,
         18.0F,
         "Arah: Atas -> Bawah",
         var16 == NebulaConfig.StreamChatDirection.TOP_TO_BOTTOM,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            if (var9 != null) {
               var9.streamChatDirection = NebulaConfig.StreamChatDirection.TOP_TO_BOTTOM;
               ConfigManager.save();
               this.setFeedback("Arah Chat: Atas -> Bawah", false);
            }
         }
      );
      float var26 = var3 + 89.0F;
      boolean var27 = var17 == NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D;
      this.drawActionPill(var1, var11, var26, var4 - 20.0F, 18.0F, "Gaya Chat: " + var17.localizedLabel(), var27, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            NebulaConfig.StreamChatUiStyle[] var2x = NebulaConfig.StreamChatUiStyle.values();
            int var3x = (var9.chatUiStyle().ordinal() + 1) % var2x.length;
            NebulaConfig.StreamChatUiStyle var4x = var2x[var3x];
            var9.streamChatUiStyle = var4x;
            var9.streamChatHud = true;
            if (var4x == NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D) {
               var9.enable3dChatBubbles = true;
            }

            ConfigManager.save();
            this.setFeedback("Gaya Chat: " + var4x.localizedLabel(), false);
         }
      });
      this.drawTogglePill(var1, var11, var3 + 111.0F, var12, 18.0F, "Alert Donasi", var18, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamAlertBanner = !var9.streamAlertBanner;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 111.0F, var12, 18.0F, "Badge !sr", var19, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequesterBadge = !var9.streamRequesterBadge;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11, var3 + 133.0F, var12, 18.0F, "Notif Join", var20, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamJoinNotify = !var9.streamJoinNotify;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 133.0F, var12, 18.0F, "Tombol Chat", var21, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamQuickToggleButton = !var9.streamQuickToggleButton;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11, var3 + 155.0F, var12, 18.0F, "Top Bar", var22, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            boolean var1x = !var9.showTopBar && !var9.showTopbarIsland;
            var9.showTopBar = var1x;
            var9.showTopbarIsland = var1x;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 155.0F, var12, 18.0F, "Suara Notif", var23, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamNotifSoundEnabled = !var9.streamNotifSoundEnabled;
            ConfigManager.save();
         }
      });
      float var28 = var3 + 178.0F;
      int var29 = var9 != null ? Math.max(4, Math.min(180, var9.streamChatDurationSec <= 0 ? 8 : var9.streamChatDurationSec)) : 8;
      Gfx.text(var1, "Durasi Chat", Ui.FB, var11, var28 + 2.0F, 6.4F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      String var30 = var29 + "d";
      float var31 = Gfx.textWidth(var30, Ui.FB, 6.4F);
      Gfx.text(var1, var30, Ui.FB, var11 + (var4 - 20.0F) - var31, var28 + 2.0F, 6.4F, Col.alpha(NebulaSkin.getAccent(), var7));
      float var32 = var11;
      float var33 = var28 + 13.0F;
      float var34 = var4 - 20.0F;
      float var35 = 4.0F;
      this.durSliderX = var32;
      this.durSliderY = var28 + 7.0F;
      this.durSliderW = var34;
      this.durSliderH = 16.0F;
      float var36 = (var29 - 4) / 176.0F;
      float var37 = Math.max(var35, var34 * Math.max(0.0F, Math.min(1.0F, var36)));
      Gfx.round(var1, var32, var33, var34, var35, ThemeRenderer.radius(2.0F, 1.0F), Col.alpha(ThemeRenderer.getTrackBg(), var7));
      if (!Gfx.isUltraPerf() && !var8.isFlat) {
         Gfx.roundOutline(var1, var32, var33, var34, var35, ThemeRenderer.radius(2.0F, 1.0F), 0.45F, Col.alpha(ThemeRenderer.getDividerColor(), var7 * 0.65F));
      }

      Gfx.roundGradient(
         var1,
         var32,
         var33,
         var37,
         var35,
         ThemeRenderer.radius(2.0F, 1.0F),
         Col.alpha(NebulaSkin.getAccent(), var7),
         Col.alpha(NebulaSkin.getAccentSecondary(), var7)
      );
      float var38 = var32 + var34 * var36;
      float var39 = var33 + var35 * 0.5F;
      if (!Gfx.isUltraPerf()) {
         Gfx.glow(var1, var38 - 4.0F, var39 - 4.0F, 8.0F, 8.0F, 4.0F, 3.0F, Col.alpha(NebulaSkin.getAccent(), var7 * 0.45F));
      }

      Gfx.circle(var1, var38, var39, this.draggingChatDurationSlider ? 4.4F : 3.6F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      float var40 = var3 + 202.0F;
      float var41 = StreamSoundLibrary.resolveVolume(var9);
      int var42 = Math.round(var41 * 100.0F);
      Gfx.text(var1, "Volume Notif", Ui.FB, var11, var40 + 2.0F, 6.4F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      String var43 = var42 + "%";
      float var44 = Gfx.textWidth(var43, Ui.FB, 6.4F);
      Gfx.text(var1, var43, Ui.FB, var11 + (var4 - 20.0F) - var44, var40 + 2.0F, 6.4F, Col.alpha(NebulaSkin.getAccent(), var7));
      float var45 = var40 + 13.0F;
      this.notifVolSliderX = var32;
      this.notifVolSliderY = var40 + 7.0F;
      this.notifVolSliderW = var34;
      this.notifVolSliderH = 16.0F;
      float var46 = Math.max(var35, var34 * var41);
      Gfx.round(var1, var32, var45, var34, var35, ThemeRenderer.radius(2.0F, 1.0F), Col.alpha(ThemeRenderer.getTrackBg(), var7));
      if (!Gfx.isUltraPerf() && !var8.isFlat) {
         Gfx.roundOutline(var1, var32, var45, var34, var35, ThemeRenderer.radius(2.0F, 1.0F), 0.45F, Col.alpha(ThemeRenderer.getDividerColor(), var7 * 0.65F));
      }

      Gfx.roundGradient(
         var1,
         var32,
         var45,
         var46,
         var35,
         ThemeRenderer.radius(2.0F, 1.0F),
         Col.alpha(NebulaSkin.getAccent(), var7),
         Col.alpha(NebulaSkin.getAccentSecondary(), var7)
      );
      float var47 = var32 + var34 * var41;
      float var48 = var45 + var35 * 0.5F;
      if (!Gfx.isUltraPerf()) {
         Gfx.glow(var1, var47 - 4.0F, var48 - 4.0F, 8.0F, 8.0F, 4.0F, 3.0F, Col.alpha(NebulaSkin.getAccent(), var7 * 0.45F));
      }

      Gfx.circle(var1, var47, var48, this.draggingNotifVolumeSlider ? 4.4F : 3.6F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      float var49 = var3 + 226.0F;
      float var50 = 84.0F;
      float var51 = var4 - 20.0F - var50 - 6.0F;
      String var52 = var9 != null ? var9.streamCustomNotifSound : "";
      String var53 = "File Notif: " + StreamSoundLibrary.displayLabel(var52);
      this.drawActionPill(var1, var11, var49, var51, 18.0F, var53, false, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamCustomNotifSound = StreamSoundLibrary.cycleNextSound(var9.streamCustomNotifSound);
            ConfigManager.save();
            this.setFeedback("Suara alert: " + StreamSoundLibrary.displayLabel(var9.streamCustomNotifSound), false);
         }
      });
      this.drawActionPill(var1, var11 + var51 + 6.0F, var49, var50, 18.0F, "Tes Suara Notif", true, false, var5, var6, var7, var8, () -> {
         StreamSoundLibrary.playPreview(var9 != null ? var9.streamCustomNotifSound : "");
         this.setFeedback("Memutar tes suara: " + StreamSoundLibrary.displayLabel(var9 != null ? var9.streamCustomNotifSound : ""), false);
      });
      float var54 = var3 + 251.0F;
      int var55 = var9 != null ? Math.round(var9.streamHudOpacity * 100.0F) : 92;
      this.drawStepper(var1, var11, var54, var12, 19.0F, "Opasitas " + var55 + "%", var5, var6, var7, var8, () -> {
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
      this.drawActionPill(var1, var11 + var12 + 6.0F, var54, var12, 19.0F, "Buka HUD Editor", true, false, var5, var6, var7, var8, () -> {
         ConfigManager.save();
         if (this.field_22787 != null) {
            this.field_22787.method_1507(new StreamHudEditorScreen(this));
         }
      });
      float var56 = var3 + 275.0F;
      NebulaConfig.UiFrameTheme var57 = var9 != null ? var9.streamFrame() : NebulaConfig.UiFrameTheme.DEFAULT;
      boolean var58 = DimensionUiFrames.isThemed(var57);
      float var59 = var4 - 20.0F;
      float var60 = var58 ? 52.0F : 0.0F;
      float var61 = var58 ? var59 - var60 - 6.0F : var59;
      String var62 = "Bingkai UI: " + DimensionUiFrames.shortLabel(var57);
      this.drawActionPill(var1, var11, var56, var61, 18.0F, var62, var58, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamUiFrame = var9.streamFrame().next();
            ConfigManager.save();
            this.setFeedback("Bingkai Streamer: " + DimensionUiFrames.shortLabel(var9.streamFrame()), false);
         }
      });
      Gfx.circle(var1, var11 + 10.0F, var56 + 9.0F, 2.7F, Col.alpha(DimensionUiFrames.accentColor(var57), var7));
      if (var58) {
         this.drawActionPill(var1, var11 + var61 + 6.0F, var56, var60, 18.0F, "Reset", false, false, var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;
               ConfigManager.save();
               this.setFeedback("Bingkai Streamer: Tema Bawaan", false);
            }
         });
      }

      float var63 = var3 + 298.0F;
      NebulaConfig.ChatBubbleTheme var64 = var9 != null ? var9.bubbleTheme() : NebulaConfig.ChatBubbleTheme.DEFAULT;
      boolean var65 = var64 != NebulaConfig.ChatBubbleTheme.DEFAULT;
      this.drawActionPill(var1, var11, var63, var12, 18.0F, "Tema Balon: " + var64.localizedLabel(), var65, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            NebulaConfig.ChatBubbleTheme var2x = var9.bubbleTheme().next();
            var9.chatBubbleTheme = var2x;
            ConfigManager.save();
            this.setFeedback("Tema Balon (2D & 3D): " + var2x.localizedLabel(), false);
         }
      });
      Gfx.circle(var1, var11 + 8.5F, var63 + 9.0F, 2.4F, Col.alpha(var64.dotColor, var7));
      NebulaConfig.ChatAvatarShape var66 = var9 != null ? var9.avatarShape() : NebulaConfig.ChatAvatarShape.CIRCLE;
      this.drawActionPill(
         var1,
         var11 + var12 + 6.0F,
         var63,
         var12,
         18.0F,
         "PP Viewer: " + var66.localizedLabel(),
         var66 == NebulaConfig.ChatAvatarShape.SQUARE,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            if (var9 != null) {
               NebulaConfig.ChatAvatarShape var2x = var9.avatarShape().next();
               var9.chatAvatarShape = var2x;
               ConfigManager.save();
               this.setFeedback("Bentuk PP Viewer: " + var2x.localizedLabel(), false);
            }
         }
      );
      Gfx.text(
         var1,
         "Berlaku otomatis untuk 2D HUD & 3D Floating Bubbles",
         Ui.F,
         var11 + 2.0F,
         var3 + 322.0F,
         5.6F,
         Col.alpha(NebulaSkin.getTextMuted(), var7 * 0.85F)
      );
      return var10;
   }

   private float renderStreamerExtraHudCard(class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9) {
      float var10 = 406.0F;
      if (!this.isBandVisible(var3, var10)) {
         return var10;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var10, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      Gfx.text(var1, "HUD Streamer Mode & Skala", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      float var11 = var2 + 10.0F;
      float var12 = (var4 - 26.0F) * 0.5F;
      boolean var13 = var9 != null && var9.streamFloatingChat3dEnabled;
      boolean var14 = var9 == null || var9.streamFollowerToastEnabled;
      boolean var15 = var9 == null || var9.streamLikeNoticeEnabled;
      boolean var16 = var9 == null || var9.streamQueueHudEnabled;
      boolean var17 = var9 == null || var9.streamDeviceTickerEnabled;
      boolean var18 = var9 == null || var9.streamDeviceTickerShowFps;
      boolean var19 = var9 == null || var9.streamDonationGoalEnabled;
      boolean var20 = var9 == null || var9.streamTimerHudEnabled;
      this.drawTogglePill(var1, var11, var3 + 23.0F, var12, 18.0F, "Balon Chat 3D", var13, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamFloatingChat3dEnabled = !var9.streamFloatingChat3dEnabled;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 23.0F, var12, 18.0F, "Toast Follow", var14, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamFollowerToastEnabled = !var9.streamFollowerToastEnabled;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11, var3 + 45.0F, var12, 18.0F, "Show Like Notice", var15, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamLikeNoticeEnabled = !var9.streamLikeNoticeEnabled;
            ConfigManager.save();
         }
      });
      float var21 = (var12 - 4.0F) * 0.5F;
      this.drawActionPill(
         var1,
         var11 + var12 + 6.0F,
         var3 + 45.0F,
         var21,
         18.0F,
         "Tes Follow",
         false,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            StreamBridgeManager var2x = StreamBridgeManager.get();
            if (!var2x.isActivated()) {
               this.setFeedback("Nebula Stream siap digunakan", true);
            } else {
               if (var9 != null && !var9.streamFollowerToastEnabled) {
                  var9.streamFollowerToastEnabled = true;
                  ConfigManager.save();
               }

               var2x.pipeline()
                  .submitFollow(
                     new StreamFollowEvent("test-follow-" + System.nanoTime(), StreamPlatform.TIKTOK, "alya_mc", "alya_mc", System.currentTimeMillis())
                  );
               this.setFeedback("Tes Notice Follow dikirim", false);
            }
         }
      );
      this.drawActionPill(
         var1,
         var11 + var12 + 6.0F + var21 + 4.0F,
         var3 + 45.0F,
         var21,
         18.0F,
         "Tes Like",
         false,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            StreamBridgeManager var2x = StreamBridgeManager.get();
            if (!var2x.isActivated()) {
               this.setFeedback("Nebula Stream siap digunakan", true);
            } else {
               if (var9 != null && !var9.streamLikeNoticeEnabled) {
                  var9.streamLikeNoticeEnabled = true;
                  ConfigManager.save();
               }

               var2x.pipeline()
                  .submitFollow(
                     StreamFollowEvent.like("test-like-" + System.nanoTime(), StreamPlatform.TIKTOK, "alya_mc", "alya_mc", 5, System.currentTimeMillis())
                  );
               this.setFeedback("Tes combo Like (+5) dikirim ke notice terpisah", false);
            }
         }
      );
      this.drawTogglePill(var1, var11, var3 + 67.0F, var12, 18.0F, "Antrean !sr", var16, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamQueueHudEnabled = !var9.streamQueueHudEnabled;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 67.0F, var12, 18.0F, "Ticker Device", var17, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamDeviceTickerEnabled = !var9.streamDeviceTickerEnabled;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11, var3 + 89.0F, var12, 18.0F, "Slide FPS", var18, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamDeviceTickerShowFps = !var9.streamDeviceTickerShowFps;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11 + var12 + 6.0F, var3 + 89.0F, var12, 18.0F, "Target Donasi", var19, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamDonationGoalEnabled = !var9.streamDonationGoalEnabled;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var11, var3 + 111.0F, var12, 18.0F, "Timer Live", var20, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamTimerHudEnabled = !var9.streamTimerHudEnabled;
            ConfigManager.save();
         }
      });
      float var22 = var9 != null ? var9.streamTimerScale : 1.0F;
      this.drawScaleStepper(var1, var11 + var12 + 6.0F, var3 + 111.0F, var12, "Timer", var22, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamTimerScale = var1x;
            ConfigManager.save();
         }
      });
      float var23 = var9 != null ? var9.streamChatScale : 1.0F;
      float var24 = var9 != null ? var9.streamFloatingChat3dScale : 1.0F;
      this.drawScaleStepper(var1, var11, var3 + 134.0F, var12, "Chat 2D", var23, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamChatScale = var1x;
            ConfigManager.save();
         }
      });
      this.drawScaleStepper(var1, var11 + var12 + 6.0F, var3 + 134.0F, var12, "Chat 3D", var24, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamFloatingChat3dScale = var1x;
            ConfigManager.save();
         }
      });
      float var25 = var9 != null ? var9.streamFollowerScale : 1.0F;
      float var26 = var9 != null ? var9.streamQueueScale : 1.0F;
      this.drawScaleStepper(var1, var11, var3 + 155.0F, var12, "Follow/Like", var25, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamFollowerScale = var1x;
            ConfigManager.save();
         }
      });
      this.drawScaleStepper(var1, var11 + var12 + 6.0F, var3 + 155.0F, var12, "Antrean", var26, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamQueueScale = var1x;
            ConfigManager.save();
         }
      });
      float var27 = var9 != null ? var9.streamDeviceScale : 1.0F;
      float var28 = var9 != null ? var9.streamDonationScale : 1.0F;
      this.drawScaleStepper(var1, var11, var3 + 176.0F, var12, "Device", var27, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamDeviceScale = var1x;
            ConfigManager.save();
         }
      });
      this.drawScaleStepper(var1, var11 + var12 + 6.0F, var3 + 176.0F, var12, "Donasi", var28, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamDonationScale = var1x;
            ConfigManager.save();
         }
      });
      float var29 = var9 != null ? var9.streamAlertScale : 1.0F;
      float var30 = var9 != null ? var9.streamRequesterScale : 1.0F;
      this.drawScaleStepper(var1, var11, var3 + 197.0F, var12, "Alert", var29, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamAlertScale = var1x;
            ConfigManager.save();
         }
      });
      this.drawScaleStepper(var1, var11 + var12 + 6.0F, var3 + 197.0F, var12, "Badge !sr", var30, var5, var6, var7, var8, var1x -> {
         if (var9 != null) {
            var9.streamRequesterScale = var1x;
            ConfigManager.save();
         }
      });
      this.drawTextInput(var1, 10, var11, var3 + 220.0F, var12, 18.0F, "Merek HP (auto)", var5, var6, var7, var8);
      this.drawTextInput(var1, 11, var11 + var12 + 6.0F, var3 + 220.0F, var12, 18.0F, "SoC / Chipset (auto)", var5, var6, var7, var8);
      this.drawTextInput(var1, 12, var11, var3 + 243.0F, var12, 18.0F, "Judul Target Donasi", var5, var6, var7, var8);
      this.drawTextInput(var1, 13, var11 + var12 + 6.0F, var3 + 243.0F, var12, 18.0F, "Target Rp (100000)", var5, var6, var7, var8);
      boolean var31 = var9 == null || var9.enable3dChatBubbles;
      String var32 = var9 != null ? ChatBubble3dManager.normalizeSpawnZone(var9.chatBubble3dSpawnZones) : "BOTH";
      int var33 = var9 != null ? ChatBubble3dManager.clampDurationMs(var9.chatBubble3dDurationMs) : 6500;
      float var34 = var9 != null ? ChatBubble3dManager.clampScale(var9.chatBubble3dScale) : 1.0F;
      int var35 = var9 != null ? ChatBubble3dManager.clampMaxVisible(var9.chatBubble3dMaxVisible) : 5;
      this.drawTogglePill(var1, var11, var3 + 266.0F, var12, 18.0F, "Balon Chat 3D (PP)", var31, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.enable3dChatBubbles = !var9.enable3dChatBubbles;
            ConfigManager.save();
         }
      });
      this.drawActionPill(
         var1,
         var11 + var12 + 6.0F,
         var3 + 266.0F,
         var12,
         18.0F,
         "Zona: " + ChatBubble3dManager.spawnZoneLabel(var32),
         false,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            if (var9 != null) {
               var9.chatBubble3dSpawnZones = ChatBubble3dManager.nextSpawnZone(var9.chatBubble3dSpawnZones);
               ConfigManager.save();
               this.setFeedback("Zona Balon 3D: " + ChatBubble3dManager.spawnZoneLabel(var9.chatBubble3dSpawnZones), false);
            }
         }
      );
      String var36 = String.format(Locale.US, "%.1fd", var33 / 1000.0F);
      this.drawStepper(var1, var11, var3 + 288.0F, var12, 18.0F, "Durasi 3D: " + var36, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.chatBubble3dDurationMs = ChatBubble3dManager.clampDurationMs(var33 - 500);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.chatBubble3dDurationMs = ChatBubble3dManager.clampDurationMs(var33 + 500);
            ConfigManager.save();
         }
      });
      this.drawStepper(
         var1, var11 + var12 + 6.0F, var3 + 288.0F, var12, 18.0F, "Skala 3D: " + Math.round(var34 * 100.0F) + "%", var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.chatBubble3dScale = ChatBubble3dManager.clampScale(Math.round((var34 - 0.1F) * 10.0F) / 10.0F);
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.chatBubble3dScale = ChatBubble3dManager.clampScale(Math.round((var34 + 0.1F) * 10.0F) / 10.0F);
               ConfigManager.save();
            }
         }
      );
      this.drawStepper(var1, var11, var3 + 310.0F, var12, 18.0F, "Maks Balon 3D: " + var35, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.chatBubble3dMaxVisible = ChatBubble3dManager.clampMaxVisible(var35 - 1);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.chatBubble3dMaxVisible = ChatBubble3dManager.clampMaxVisible(var35 + 1);
            ConfigManager.save();
         }
      });
      this.drawActionPill(var1, var11 + var12 + 6.0F, var3 + 310.0F, var12, 18.0F, "Simulasi Chat & Req", true, false, var5, var6, var7, var8, () -> {
         StreamBridgeManager.get().triggerOfflineSimulation();
         this.setFeedback("Simulasi Chat 2D/3D & Live Req dimulai!", false);
      });
      boolean var37 = var9 == null || var9.chatBubble3dInteractEnabled;
      int var38 = var9 != null ? ChatBubble3dManager.clampMaxPinned(var9.chatBubble3dMaxPinned) : 3;
      this.drawTogglePill(var1, var11, var3 + 332.0F, var12, 18.0F, Ui.tr("lyricszymu.opt.chat_bubble_3d_interact"), var37, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.chatBubble3dInteractEnabled = !var9.chatBubble3dInteractEnabled;
            ConfigManager.save();
         }
      });
      this.drawStepper(
         var1,
         var11 + var12 + 6.0F,
         var3 + 332.0F,
         var12,
         18.0F,
         Ui.tr("lyricszymu.opt.chat_bubble_3d_max_pinned") + ": " + var38,
         var5,
         var6,
         var7,
         var8,
         () -> {
            if (var9 != null) {
               var9.chatBubble3dMaxPinned = ChatBubble3dManager.clampMaxPinned(var38 - 1);
               ConfigManager.save();
            }
         },
         () -> {
            if (var9 != null) {
               var9.chatBubble3dMaxPinned = ChatBubble3dManager.clampMaxPinned(var38 + 1);
               ConfigManager.save();
            }
         }
      );
      NebulaConfig.ChatBubblePopAnim var39 = var9 != null ? var9.bubblePopAnim() : NebulaConfig.ChatBubblePopAnim.POP;
      this.drawActionPill(
         var1,
         var11,
         var3 + 354.0F,
         var4 - 20.0F,
         18.0F,
         Ui.tr("lyricszymu.opt.chat_bubble_3d_pop_anim") + ": " + var39.localizedLabel(),
         false,
         false,
         var5,
         var6,
         var7,
         var8,
         () -> {
            if (var9 != null) {
               var9.chatBubble3dPopAnim = var9.bubblePopAnim().next();
               ConfigManager.save();
               this.setFeedback(Ui.tr("lyricszymu.opt.chat_bubble_3d_pop_anim") + ": " + var9.bubblePopAnim().localizedLabel(), false);
            }
         }
      );
      this.drawActionPill(var1, var11, var3 + 378.0F, var12, 19.0F, "Reset Posisi HUD", false, false, var5, var6, var7, var8, () -> {
         ExtraHud.resetPositions();
         ConfigManager.save();
         this.setFeedback("Posisi & skala HUD direset ke default", false);
      });
      this.drawActionPill(var1, var11 + var12 + 6.0F, var3 + 378.0F, var12, 19.0F, "Seret di HUD Editor", true, false, var5, var6, var7, var8, () -> {
         this.flushInputsToConfig();
         if (this.field_22787 != null) {
            this.field_22787.method_1507(new StreamHudEditorScreen(this));
         }
      });
      return var10;
   }

   private float renderLiveTimerCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, boolean var10
   ) {
      LiveTimerManager var11 = LiveTimerManager.get();
      List var12 = var11.tiersSnapshot();
      float var13 = var12.isEmpty() ? 15.0F : var12.size() * 19.5F;
      float var14 = 166.0F + var13;
      if (!this.isBandVisible(var3, var14)) {
         return var14;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var14, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      Gfx.text(var1, "Live Subathon Timer", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      String var15 = LiveTimerManager.formatHms(var11.remainingMs());
      boolean var16 = var11.isRunning();
      int var17 = var16 ? -13315175 : NebulaSkin.getAccent();
      float var18 = Gfx.textWidth(var15, Ui.FB, 8.2F) + 12.0F;
      float var19 = var2 + var4 - 10.0F - var18;
      Gfx.round(var1, var19, var3 + 5.5F, var18, 14.0F, ThemeRenderer.radius(7.0F, 2.0F), Col.alpha(var17, var7 * 0.16F));
      Gfx.roundOutline(var1, var19, var3 + 5.5F, var18, 14.0F, ThemeRenderer.radius(7.0F, 2.0F), 0.6F, Col.alpha(var17, var7 * 0.72F));
      Gfx.textCentered(var1, var15, Ui.FB, var19 + var18 * 0.5F, var3 + 8.5F, 7.2F, Col.alpha(var17, var7));
      float var20 = var2 + 10.0F;
      float var21 = var4 - 20.0F;
      float var22 = (var21 - 6.0F) * 0.5F;
      boolean var23 = var9 == null || var9.streamTimerEnabled;
      this.drawTogglePill(var1, var20, var3 + 23.0F, var22, 18.0F, "Auto Donasi", var23, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamTimerEnabled = !var9.streamTimerEnabled;
            ConfigManager.save();
         }
      });
      this.drawActionPill(
         var1, var20 + var22 + 6.0F, var3 + 23.0F, var22, 18.0F, var16 ? "Pause Timer" : "Start Timer", !var16 && var10, var16, var5, var6, var7, var8, () -> {
            if (!var10) {
               this.setFeedback("Nebula Stream siap digunakan", true);
            } else {
               boolean var3x = var11.toggleRunning();
               this.setFeedback(var3x ? "Live Timer dijalankan" : "Live Timer dijeda", false);
            }
         }
      );
      float var24 = 4.0F;
      float var25 = (var21 - var24 * 3.0F) / 4.0F;
      float var26 = var3 + 45.0F;
      this.drawActionPill(var1, var20, var26, var25, 17.5F, "Reset", false, false, var5, var6, var7, var8, () -> {
         var11.reset();
         this.setFeedback("Timer direset ke durasi awal", false);
      });
      this.drawActionPill(var1, var20 + (var25 + var24), var26, var25, 17.5F, "+1 Menit", false, false, var5, var6, var7, var8, () -> {
         var11.addManualMinutes(1);
         this.setFeedback("Timer +1 menit", false);
      });
      this.drawActionPill(var1, var20 + (var25 + var24) * 2.0F, var26, var25, 17.5F, "-1 Menit", false, false, var5, var6, var7, var8, () -> {
         var11.addManualMinutes(-1);
         this.setFeedback("Timer -1 menit", false);
      });
      this.drawActionPill(var1, var20 + (var25 + var24) * 3.0F, var26, var25, 17.5F, "Tes Donasi", true, false, var5, var6, var7, var8, () -> {
         if (!var10) {
            this.setFeedback("Nebula Stream siap digunakan", true);
         } else {
            int var3x = var11.simulateTestDonation(2000L, "Rafi_MC");
            this.setFeedback("Tes Rp 2.000 -> +" + LiveTimerManager.formatDurationShort(var3x), false);
         }
      });
      float var27 = var3 + 67.0F;
      float var28 = 66.0F;
      this.drawTextInput(var1, 14, var20, var27, var21 - var28 - 5.0F, 17.5F, "Durasi Awal (menit)", var5, var6, var7, var8);
      this.drawActionPill(var1, var20 + var21 - var28, var27, var28, 17.5F, "Set Awal", false, false, var5, var6, var7, var8, this::applyTimerInitialFromInput);
      float var29 = var3 + 89.0F;
      Gfx.text(var1, "Aturan Waktu Donasi", Ui.FB, var20, var29 + 1.0F, 6.8F, Col.alpha(NebulaSkin.getAccentSecondary(), var7));
      boolean var30 = var9 == null || var9.streamTimerAutoMultiple;
      float var31 = var29 + 11.0F;
      this.drawTogglePill(var1, var20, var31, var22, 17.5F, "Kelipatan 1k", var30, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamTimerAutoMultiple = !var9.streamTimerAutoMultiple;
            ConfigManager.save();
         }
      });
      int var32 = var9 != null ? Math.max(1, var9.streamTimerPer1kSec) : 60;
      this.drawStepper(var1, var20 + var22 + 6.0F, var31, var22, 17.5F, "1k = +" + LiveTimerManager.formatDurationShort(var32), var5, var6, var7, var8, () -> {
         if (var9 != null) {
            int var1x = var9.streamTimerPer1kSec > 60 ? 30 : 10;
            var9.streamTimerPer1kSec = Math.max(5, var9.streamTimerPer1kSec - var1x);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            int var1x = var9.streamTimerPer1kSec >= 60 ? 30 : 10;
            var9.streamTimerPer1kSec = Math.min(3600, var9.streamTimerPer1kSec + var1x);
            ConfigManager.save();
         }
      });
      float var33 = var31 + 21.0F;
      int var34 = var9 != null ? Math.max(50, var9.streamTimerCoinRateIdr) : 250;
      this.drawStepper(var1, var20, var33, var21, 17.0F, "Kurs TikTok: 1 Koin = " + LiveTimerManager.formatRupiah(var34), var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamTimerCoinRateIdr = Math.max(50, var9.streamTimerCoinRateIdr - 50);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.streamTimerCoinRateIdr = Math.min(25000, var9.streamTimerCoinRateIdr + 50);
            ConfigManager.save();
         }
      });
      float var35 = var33 + 21.0F;
      float var36 = 54.0F;
      float var37 = 58.0F;
      float var38 = Math.max(46.0F, var21 - var36 - var37 - 10.0F);
      this.drawTextInput(var1, 15, var20, var35, var38, 17.0F, "Rp (5000)", var5, var6, var7, var8);
      this.drawTextInput(var1, 16, var20 + var38 + 5.0F, var35, var37, 17.0F, "Detik (360)", var5, var6, var7, var8);
      this.drawActionPill(var1, var20 + var38 + var37 + 10.0F, var35, var36, 17.0F, "+ Tier", true, false, var5, var6, var7, var8, this::addTimerTierFromInputs);
      float var39 = var35 + 22.0F;
      if (var12.isEmpty()) {
         Gfx.text(var1, "Tidak ada tier khusus (pakai kelipatan 1k)", Ui.F, var20, var39 + 2.0F, 5.9F, Col.alpha(NebulaSkin.getTextMuted(), var7 * 0.85F));
      } else {
         float var40 = 16.0F;
         float var41 = 24.0F;

         for (int var42 = 0; var42 < var12.size(); var42++) {
            NebulaConfig.DonationTimeRule var43 = (NebulaConfig.DonationTimeRule)var12.get(var42);
            if (this.isBandVisible(var39, 17.0F)) {
               float var44 = ThemeRenderer.radius(5.0F, 2.0F);
               Gfx.round(var1, var20, var39, var21, 17.0F, var44, Col.alpha(ThemeRenderer.getSurfaceBg(), var7 * 0.78F));
               Gfx.roundOutline(var1, var20, var39, var21, 17.0F, var44, 0.55F, Col.alpha(ThemeRenderer.getDividerColor(), var7 * 0.72F));
               String var45 = LiveTimerManager.formatRupiah(var43.amountIdr) + " = +" + LiveTimerManager.formatDurationShort(var43.addSeconds);
               float var46 = var40 + var41 * 2.0F + 12.0F;
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var45, Ui.F, 6.1F, Math.max(40.0F, var21 - var46)),
                  Ui.F,
                  var20 + 6.0F,
                  var39 + 5.2F,
                  6.1F,
                  Col.alpha(NebulaSkin.getTextPrimary(), var7 * 0.95F)
               );
               int var47 = var42;
               float var48 = var20 + var21 - var40 - 2.0F;
               float var49 = var48 - var41 - 3.0F;
               float var50 = var49 - var41 - 3.0F;
               float var51 = var39 + 1.5F;
               float var52 = 14.0F;
               boolean var53 = this.isBodyHovered(var5, var6, var50, var51, var41, var52);
               NebulaSkin.drawPill(var1, var50, var51, var41, var52, ThemeRenderer.radius(4.0F, 2.0F), false, var53, var7);
               Gfx.textCentered(var1, "-30d", Ui.FB, var50 + var41 * 0.5F, var51 + 3.8F, 5.4F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
               this.hitBoxes.add(new StreamBridgeScreen.HitBox(var50, var51, var41, var52, true, () -> var11.adjustTierSeconds(var47, -30)));
               boolean var54 = this.isBodyHovered(var5, var6, var49, var51, var41, var52);
               NebulaSkin.drawPill(var1, var49, var51, var41, var52, ThemeRenderer.radius(4.0F, 2.0F), false, var54, var7);
               Gfx.textCentered(var1, "+30d", Ui.FB, var49 + var41 * 0.5F, var51 + 3.8F, 5.4F, Col.alpha(NebulaSkin.getAccent(), var7));
               this.hitBoxes.add(new StreamBridgeScreen.HitBox(var49, var51, var41, var52, true, () -> var11.adjustTierSeconds(var47, 30)));
               boolean var55 = this.isBodyHovered(var5, var6, var48, var51, var40, var52);
               float var56 = ThemeRenderer.radius(4.0F, 2.0F);
               Gfx.round(var1, var48, var51, var40, var52, var56, Col.alpha(ThemeRenderer.getDangerBg(var55), var7 * 0.85F));
               Gfx.roundOutline(var1, var48, var51, var40, var52, var56, 0.55F, Col.alpha(ThemeRenderer.getDangerBorder(), var7 * 0.75F));
               Gfx.textCentered(var1, "×", Ui.FB, var48 + var40 * 0.5F, var51 + 3.1F, 7.0F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
               this.hitBoxes.add(new StreamBridgeScreen.HitBox(var48, var51, var40, var52, true, () -> {
                  var11.removeTier(var47);
                  this.setFeedback("Tier dihapus", false);
               }));
            }

            var39 += 19.5F;
         }
      }

      return var14;
   }

   private void applyTimerInitialFromInput() {
      int var1 = parseIntOrDefault(this.timerInitMinInput, 30, 1, 14400);
      this.timerInitMinInput = Integer.toString(var1);
      LiveTimerManager.get().setInitialDurationSec(var1 * 60, true);
      this.setFeedback("Durasi awal diset: " + var1 + " menit", false);
   }

   private void addTimerTierFromInputs() {
      long var1 = parseLongOrDefault(this.timerTierAmountInput, 0L, 100L, 100000000L);
      int var3 = parseIntOrDefault(this.timerTierSecInput, 0, 1, 86400);
      if (var1 >= 100L && var3 > 0) {
         if (LiveTimerManager.get().addOrUpdateTier(var1, var3)) {
            this.setFeedback("Tier disimpan: " + LiveTimerManager.formatRupiah(var1) + " = +" + LiveTimerManager.formatDurationShort(var3), false);
         }
      } else {
         this.setFeedback("Isi nominal (min Rp 100) & detik (> 0)", true);
      }
   }

   private static String keepDigits(String var0, int var1) {
      if (var0 != null && !var0.isEmpty()) {
         StringBuilder var2 = new StringBuilder(var0.length());

         for (int var3 = 0; var3 < var0.length(); var3++) {
            char var4 = var0.charAt(var3);
            if (var4 >= '0' && var4 <= '9') {
               var2.append(var4);
               if (var2.length() >= var1) {
                  break;
               }
            }
         }

         return var2.toString();
      } else {
         return "";
      }
   }

   private static int parseIntOrDefault(String var0, int var1, int var2, int var3) {
      String var4 = keepDigits(var0, 9);
      if (var4.isEmpty()) {
         return var1;
      }

      try {
         return Math.max(var2, Math.min(var3, Integer.parseInt(var4)));
      } catch (NumberFormatException var6) {
         return var1;
      }
   }

   private static long parseLongOrDefault(String var0, long var1, long var3, long var5) {
      String var7 = keepDigits(var0, 12);
      if (var7.isEmpty()) {
         return var1;
      }

      try {
         return Math.max(var3, Math.min(var5, Long.parseLong(var7)));
      } catch (NumberFormatException var9) {
         return var1;
      }
   }

   private void drawScaleStepper(
      class_332 var1, float var2, float var3, float var4, String var5, float var6, int var7, int var8, float var9, UiTheme var10, Consumer<Float> var11
   ) {
      float var12 = Math.max(0.5F, Math.min(2.0F, var6 <= 0.0F ? 1.0F : var6));
      String var13 = var5 + " " + Math.round(var12 * 100.0F) + "%";
      this.drawStepper(
         var1,
         var2,
         var3,
         var4,
         17.5F,
         var13,
         var7,
         var8,
         var9,
         var10,
         () -> var11.accept(Math.max(0.5F, Math.round((var12 - 0.05F) * 20.0F) / 20.0F)),
         () -> var11.accept(Math.min(2.0F, Math.round((var12 + 0.05F) * 20.0F) / 20.0F))
      );
   }

   private float renderRequestCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10
   ) {
      StreamRequestManager var11 = var10.requests();
      List var12 = var11.pendingApprovalsSnapshot();
      List var13 = var11.queuedRequestsSnapshot();
      List var14 = var11.requestHistorySnapshot();
      int var15 = Math.min(10, var13.size());
      int var16 = Math.min(4, var14.size());
      float var17 = var12.isEmpty() ? 0.0F : 20.0F + var12.size() * 28.0F;
      float var18 = var15 > 0 ? var15 * 27.0F + 4.0F : 16.0F;
      float var19 = var16 > 0 ? 20.0F + var16 * 22.0F : 0.0F;
      float var20 = 262.0F + var17 + var18 + var19;
      if (!this.isBandVisible(var3, var20)) {
         return var20;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var20, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      boolean var21 = BridgeLauncher.isBridgeActive();
      String var22 = var21 ? "Bridge Siap" : "Auto-Wake";
      int var23 = var21 ? -12985974 : -20448;
      float var24 = Gfx.textWidth(var22, Ui.FB, 5.8F) + 12.0F;
      float var25 = var2 + var4 - 10.0F - var24;
      float var26 = var3 + 5.5F;
      boolean var27 = this.isBodyHovered(var5, var6, var25, var26, var24, 13.0F);
      Gfx.text(
         var1,
         Gfx.ellipsize("Request Lagu (!sr / !request)", Ui.FB, 8.2F, Math.max(40.0F, var25 - (var2 + 14.0F))),
         Ui.FB,
         var2 + 10.0F,
         var3 + 8.0F,
         8.2F,
         Col.alpha(NebulaSkin.getTextPrimary(), var7)
      );
      Gfx.round(var1, var25, var26, var24, 13.0F, ThemeRenderer.radius(6.5F, 2.0F), Col.alpha(var23, var7 * (var27 ? 0.3F : 0.18F)));
      Gfx.roundOutline(var1, var25, var26, var24, 13.0F, ThemeRenderer.radius(6.5F, 2.0F), 0.6F, Col.alpha(var23, var7 * 0.82F));
      Gfx.textCentered(var1, var22, Ui.FB, var25 + var24 * 0.5F, var26 + 3.4F, 5.8F, Col.alpha(var23, var7));
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var25, var26, var24, 13.0F, true, () -> {
         if (BridgeLauncher.isBridgeActive()) {
            this.setFeedback("Nebula Bridge aktif & siap melayani !sr", false);
         } else {
            BridgeLauncher.wakeBridgeSilently();
            this.setFeedback("Mengirim Auto-Wake ke dev.nebulamusicmusic.ytbridge...", false);
         }
      }));
      float var28 = var2 + 10.0F;
      float var29 = var4 - 20.0F;
      float var30 = (var4 - 26.0F) * 0.5F;
      boolean var31 = var9 != null && var9.streamRequestEnabled;
      this.drawTogglePill(var1, var28, var3 + 23.0F, var30, 18.0F, "Aktifkan !sr", var31, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestEnabled = !var9.streamRequestEnabled;
            ConfigManager.save();
         }
      });
      RequestAccessMode var32 = var9 != null && var9.streamRequestAccess != null ? var9.streamRequestAccess : RequestAccessMode.ALL;
      this.drawActionPill(var1, var28 + var30 + 6.0F, var3 + 23.0F, var30, 18.0F, "Akses: " + var32.label, false, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            RequestAccessMode var1x = var9.streamRequestAccess != null ? var9.streamRequestAccess : RequestAccessMode.ALL;
            var9.streamRequestAccess = var1x.next();
            ConfigManager.save();
         }
      });
      this.drawActionPill(var1, var28, var3 + 45.0F, var30, 18.0F, "Sumber: Nebula Music", true, false, var5, var6, var7, var8, () -> {});
      int var36 = var9 != null ? var9.streamRequestMaxQueue : 10;
      this.drawStepper(var1, var28 + var30 + 6.0F, var3 + 45.0F, var30, 18.0F, "Max Antre: " + var36, var5, var6, var7, var8, () -> {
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
      int var37 = var9 != null ? var9.streamRequestUserCooldownSec : 900;
      this.drawStepper(var1, var28, var3 + 67.0F, var30, 18.0F, "CD User: " + formatSecCompact(var37), var5, var6, var7, var8, () -> {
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
      int var38 = var9 != null ? var9.streamRequestGlobalCooldownSec : 15;
      this.drawStepper(var1, var28 + var30 + 6.0F, var3 + 67.0F, var30, 18.0F, "CD Global: " + var38 + "d", var5, var6, var7, var8, () -> {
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
      int var39 = var9 != null ? Math.max(1, Math.min(5, var9.streamRequestMaxPerUser)) : 2;
      this.drawStepper(var1, var28, var3 + 89.0F, var30, 18.0F, "Max/User: " + var39, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestMaxPerUser = Math.max(1, var39 - 1);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.streamRequestMaxPerUser = Math.min(5, var39 + 1);
            ConfigManager.save();
         }
      });
      boolean var40 = var9 == null || var9.streamRequestAutoPlay;
      this.drawTogglePill(var1, var28 + var30 + 6.0F, var3 + 89.0F, var30, 18.0F, "Auto-Play !sr", var40, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestAutoPlay = !var9.streamRequestAutoPlay;
            ConfigManager.save();
            if (var9.streamRequestAutoPlay) {
               var11.startNextPendingIfIdle();
            }
         }
      });
      int var41 = var9 != null ? Math.max(0, var9.streamRequestMaxDurationSec) : 480;
      int var42 = var9 != null ? Math.max(0, var9.streamRequestDonorMaxDurationSec) : 900;
      this.drawStepper(var1, var28, var3 + 111.0F, var30, 18.0F, "Max Durasi: " + formatReqDurLabel(var41), var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestMaxDurationSec = Math.max(0, var41 - 60);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.streamRequestMaxDurationSec = var41 == 0 ? 180 : Math.min(3600, var41 + 60);
            ConfigManager.save();
         }
      });
      this.drawStepper(var1, var28 + var30 + 6.0F, var3 + 111.0F, var30, 18.0F, "Dur Donatur: " + formatReqDurLabel(var42), var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestDonorMaxDurationSec = Math.max(0, var42 - 60);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.streamRequestDonorMaxDurationSec = var42 == 0 ? 300 : Math.min(7200, var42 + 60);
            ConfigManager.save();
         }
      });
      long var43 = var9 != null ? Math.max(0L, var9.streamRequestMinDonationIdr) : 0L;
      int var45 = var9 != null ? Math.max(0, var9.streamRequestVoteSkipThreshold) : 3;
      this.drawStepper(var1, var28, var3 + 133.0F, var30, 18.0F, "Min Donasi: " + formatMinDonationLabel(var43), var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestMinDonationIdr = stepDonationThreshold(var43, -1);
            ConfigManager.save();
         }
      }, () -> {
         if (var9 != null) {
            var9.streamRequestMinDonationIdr = stepDonationThreshold(var43, 1);
            ConfigManager.save();
         }
      });
      this.drawStepper(
         var1, var28 + var30 + 6.0F, var3 + 133.0F, var30, 18.0F, "VoteSkip: " + (var45 <= 0 ? "Off" : var45 + " org"), var5, var6, var7, var8, () -> {
            if (var9 != null) {
               var9.streamRequestVoteSkipThreshold = var45 <= 2 ? 0 : var45 - 1;
               ConfigManager.save();
            }
         }, () -> {
            if (var9 != null) {
               var9.streamRequestVoteSkipThreshold = var45 <= 0 ? 2 : Math.min(25, var45 + 1);
               ConfigManager.save();
            }
         }
      );
      boolean var46 = var9 == null || var9.streamRequestDonorPriority;
      boolean var47 = var9 != null && var9.streamRequestRequireApproval;
      this.drawTogglePill(var1, var28, var3 + 155.0F, var30, 18.0F, "Prioritas Donatur", var46, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestDonorPriority = !var9.streamRequestDonorPriority;
            ConfigManager.save();
         }
      });
      this.drawTogglePill(var1, var28 + var30 + 6.0F, var3 + 155.0F, var30, 18.0F, "Approval Queue", var47, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestRequireApproval = !var9.streamRequestRequireApproval;
            ConfigManager.save();
         }
      });
      boolean var48 = var9 != null && var9.streamRequestAutoBgmFallback;
      this.drawTogglePill(var1, var28, var3 + 177.0F, var30, 18.0F, "Auto-BGM Kosong", var48, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestAutoBgmFallback = !var9.streamRequestAutoBgmFallback;
            ConfigManager.save();
         }
      });
      String var49 = resolveBgmPlaylistLabel(var9);
      this.drawActionPill(var1, var28 + var30 + 6.0F, var3 + 177.0F, var30, 18.0F, "BGM: " + var49, var48, false, var5, var6, var7, var8, () -> {
         if (var9 != null) {
            var9.streamRequestBgmPlaylistId = cycleNextBgmPlaylistId(var9.streamRequestBgmPlaylistId);
            ConfigManager.save();
            this.setFeedback("Playlist BGM: " + resolveBgmPlaylistLabel(var9), false);
         }
      });
      float var50 = (var29 - 12.0F) / 4.0F;
      float var51 = var3 + 200.0F;
      this.drawActionPill(var1, var28, var51, var50, 17.0F, "Skip", false, false, var5, var6, var7, var8, () -> {
         var11.skipCurrentRequest();
         this.setFeedback("Melewati lagu aktif", false);
      });
      this.drawActionPill(var1, var28 + var50 + 4.0F, var51, var50, 17.0F, "Skip+Ban", false, true, var5, var6, var7, var8, () -> {
         String var2x = var11.skipAndBlacklistCurrentRequest();
         this.setFeedback(var2x.isEmpty() ? "Melewati lagu aktif" : "Skip + Blacklist: " + var2x, true);
      });
      this.drawActionPill(var1, var28 + (var50 + 4.0F) * 2.0F, var51, var50, 17.0F, "Hapus", false, false, var5, var6, var7, var8, () -> {
         var11.clearQueue();
         this.setFeedback("Antrean !sr dibersihkan", false);
      });
      this.drawActionPill(var1, var28 + (var50 + 4.0F) * 3.0F, var51, var50, 17.0F, "Reset CD", false, false, var5, var6, var7, var8, () -> {
         var11.resetCooldowns();
         this.setFeedback("Cooldown !sr direset", false);
      });
      float var52 = var3 + 221.0F;
      this.drawActionPill(var1, var28, var52, var29, 17.5F, "Simulasi Chat & Req", false, false, var5, var6, var7, var8, () -> {
         var10.triggerOfflineSimulation();
         this.setFeedback("Simulasi Chat 2D/3D & Live Req dimulai di HUD!", false);
      });
      String var53 = var11.hasActiveRequest()
         ? "Req: " + var11.currentRequesterName() + " (" + var13.size() + "/" + var36 + " antre)"
         : "Antrean: " + var13.size() + "/" + var36 + " lagu menunggu";
      Gfx.text(var1, Gfx.ellipsize(var53, Ui.F, 6.2F, var29), Ui.F, var28, var3 + 243.0F, 6.2F, Col.alpha(NebulaSkin.getAccentSecondary(), var7));
      float var54 = var3 + 256.0F;
      if (!var12.isEmpty()) {
         Gfx.text(var1, "PERLU PERSETUJUAN (" + var12.size() + ")", Ui.FB, var28, var54 + 2.0F, 6.0F, Col.alpha(-278748, var7));
         this.drawActionPill(var1, var28 + var29 - 66.0F, var54, 66.0F, 13.0F, "Terima Semua", true, false, var5, var6, var7, var8, () -> {
            int var2x = var11.approveAllPending();
            this.setFeedback("Disetujui: " + var2x + " request", false);
         });
         var54 += 16.0F;

         for (int var55 = 0; var55 < var12.size(); var55++) {
            QueuedSongRequest var56 = (QueuedSongRequest)var12.get(var55);
            float var57 = 26.0F;
            String var58 = var56.track != null && !var56.track.title.isEmpty() ? var56.track.title : var56.query;
            int var59 = var56.platform != null ? var56.platform.accentColor : -278748;
            Gfx.round(var1, var28, var54, var29, var57, 4.5F, Col.alpha(872136484, var7 * 0.28F));
            Gfx.roundOutline(var1, var28, var54, var29, var57, 4.5F, 0.55F, Col.alpha(-278748, var7 * 0.65F));
            ZymuImageTextureCache.drawCover2D(var1, var56.coverUrl(), var58, var59, var28 + 3.0F, var54 + 3.0F, 20.0F, var7);
            float var60 = var28 + 27.0F;
            float var61 = var28 + var29 - 86.0F;
            Gfx.text(
               var1,
               Gfx.ellipsize(var58, Ui.FB, 5.8F, Math.max(24.0F, var61 - var60 - 4.0F)),
               Ui.FB,
               var60,
               var54 + 3.5F,
               5.8F,
               Col.alpha(NebulaSkin.getTextPrimary(), var7)
            );
            ZymuImageTextureCache.drawAvatar2D(var1, var56.requesterAvatarUrl, var56.requesterHandle(), var59, var60, var54 + 13.5F, 9.0F, var7);
            Gfx.text(
               var1,
               Gfx.ellipsize(var56.requesterHandle(), Ui.F, 5.1F, Math.max(20.0F, var61 - var60 - 16.0F)),
               Ui.F,
               var60 + 12.0F,
               var54 + 14.8F,
               5.1F,
               Col.alpha(NebulaSkin.getAccentSecondary(), var7)
            );
            this.drawActionPill(var1, var61, var54 + 6.0F, 38.0F, 14.0F, "Terima", true, false, var5, var6, var7, var8, () -> {
               if (var11.approveRequest(var56.requestId)) {
                  this.setFeedback("Disetujui: " + var58, false);
               }
            });
            this.drawActionPill(var1, var61 + 41.0F, var54 + 6.0F, 42.0F, 14.0F, "Tolak", false, true, var5, var6, var7, var8, () -> {
               if (var11.rejectApprovalRequest(var56.requestId, true)) {
                  this.setFeedback("Ditolak & di-blacklist: " + var58, true);
               }
            });
            var54 += 28.0F;
         }

         var54 += 4.0F;
      }

      if (var15 == 0) {
         Gfx.text(var1, "Belum ada request di antrean", Ui.F, var28, var54, 6.0F, Col.alpha(NebulaSkin.getTextMuted(), var7 * 0.85F));
         var54 += 16.0F;
      } else {
         for (int var76 = 0; var76 < var15; var76++) {
            QueuedSongRequest var78 = (QueuedSongRequest)var13.get(var76);
            float var80 = 25.0F;
            String var82 = var78.track != null && var78.track.title != null ? var78.track.title : var78.query;
            boolean var83 = var78.isYtBridgeSource();
            int var84 = var83 ? -50340 : (var78.platform != null ? var78.platform.accentColor : NebulaSkin.getAccent());
            Gfx.round(var1, var28, var54, var29, var80, 4.5F, Col.alpha(ThemeRenderer.getSurfaceAltBg(), var7 * 0.56F));
            float var85 = var28 + 3.0F;
            float var62 = var54 + 2.5F;
            ZymuImageTextureCache.drawCover2D(var1, var78.coverUrl(), var82, var84, var85, var62, 20.0F, var7);
            Gfx.roundOutline(var1, var85, var62, 20.0F, 20.0F, 3.0F, 0.5F, Col.alpha(1157627903, var7));
            float var63 = var2 + var4 - 26.0F;
            float var64 = 0.0F;
            if (var83) {
               String var65 = "YT Bridge";
               var64 = Gfx.textWidth(var65, Ui.FB, 4.8F) + 7.0F;
               float var66 = var63 - 4.0F - var64;
               float var67 = var54 + 2.5F;
               Gfx.round(var1, var66, var67, var64, 9.5F, 3.0F, Col.alpha(-50340, var7 * 0.22F));
               Gfx.roundOutline(var1, var66, var67, var64, 9.5F, 3.0F, 0.5F, Col.alpha(-50340, var7 * 0.78F));
               Gfx.textCentered(var1, var65, Ui.FB, var66 + var64 * 0.5F, var67 + 2.1F, 4.8F, Col.alpha(-24912, var7));
            }

            float var86 = var85 + 24.0F;
            float var87 = Math.max(24.0F, var63 - 5.0F - (var64 > 0.0F ? var64 + 4.0F : 0.0F) - var86);
            Gfx.text(
               var1,
               Gfx.ellipsize(var76 + 1 + ". " + var82, Ui.FB, 5.9F, var87),
               Ui.FB,
               var86,
               var54 + 3.0F,
               5.9F,
               Col.alpha(NebulaSkin.getTextPrimary(), var7 * 0.95F)
            );
            float var88 = var54 + 13.0F;
            int var68 = var78.platform != null ? var78.platform.accentColor : NebulaSkin.getAccentSecondary();
            ZymuImageTextureCache.drawAvatar2D(var1, var78.requesterAvatarUrl, var78.requesterHandle(), var68, var86, var88, 10.0F, var7);
            String var69 = !var83 && var78.track != null && var78.track.platform != null && !var78.track.platform.isBlank() ? " · " + var78.track.platform : "";
            Gfx.text(
               var1,
               Gfx.ellipsize(var78.requesterHandle() + var69, Ui.F, 5.2F, Math.max(20.0F, var63 - 5.0F - (var86 + 13.5F))),
               Ui.F,
               var86 + 13.5F,
               var88 + 1.8F,
               5.2F,
               Col.alpha(NebulaSkin.getAccentSecondary(), var7 * 0.9F)
            );
            boolean var70 = this.isBodyHovered(var5, var6, var63, var54 + 6.5F, 14.0F, 12.0F);
            Gfx.round(var1, var63, var54 + 6.5F, 14.0F, 12.0F, 3.0F, Col.alpha(ThemeRenderer.getDangerBg(var70), var7 * 0.7F));
            Gfx.textCentered(var1, "x", Ui.FB, var63 + 7.0F, var54 + 9.0F, 6.0F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
            String var71 = var78.requestId;
            this.hitBoxes.add(new StreamBridgeScreen.HitBox(var63, var54 + 6.5F, 14.0F, 12.0F, true, () -> var11.removeQueuedRequest(var71)));
            var54 += 27.0F;
         }

         var54 += 4.0F;
      }

      if (var16 > 0) {
         var54 += 4.0F;
         Gfx.text(var1, "RIWAYAT REQUEST (" + var14.size() + ")", Ui.FB, var28, var54 + 2.0F, 6.0F, Col.alpha(-7035976, var7));
         this.drawActionPill(var1, var28 + var29 - 44.0F, var54, 44.0F, 13.0F, "Hapus", false, true, var5, var6, var7, var8, () -> {
            var11.clearHistory();
            this.setFeedback("Riwayat request dibersihkan", false);
         });
         var54 += 16.0F;

         for (int var77 = 0; var77 < var16; var77++) {
            QueuedSongRequest var79 = (QueuedSongRequest)var14.get(var77);
            String var81 = var79.track != null && !var79.track.title.isEmpty() ? var79.track.title : var79.query;
            Gfx.round(var1, var28, var54, var29, 20.0F, 4.0F, Col.alpha(ThemeRenderer.getSurfaceAltBg(), var7 * 0.44F));
            Gfx.text(
               var1,
               Gfx.ellipsize(var81 + " - " + var79.requesterHandle(), Ui.F, 5.6F, Math.max(24.0F, var29 - 76.0F)),
               Ui.F,
               var28 + 5.0F,
               var54 + 6.5F,
               5.6F,
               Col.alpha(NebulaSkin.getTextPrimary(), var7 * 0.9F)
            );
            this.drawActionPill(var1, var28 + var29 - 68.0F, var54 + 3.0F, 34.0F, 14.0F, "Putar", true, false, var5, var6, var7, var8, () -> {
               if (var11.replayHistoryRequest(var79.requestId)) {
                  this.setFeedback("Memutar ulang: " + var81, false);
               }
            });
            this.drawActionPill(var1, var28 + var29 - 31.0F, var54 + 3.0F, 28.0F, 14.0F, "+Ban", false, true, var5, var6, var7, var8, () -> {
               if (var10.requestBlacklist().addKeyword(var81)) {
                  this.setFeedback("Blacklist +: " + var81, true);
               }
            });
            var54 += 22.0F;
         }
      }

      return var20;
   }

   private float renderRequestBlacklistCard(
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, StreamBridgeManager var9
   ) {
      List var10 = var9.requestBlacklist().getKeywords();
      float var11 = var10.isEmpty() ? 16.0F : var10.size() * 19.5F;
      float var12 = 62.0F + var11;
      if (!this.isBandVisible(var3, var12)) {
         return var12;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var12, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      Gfx.text(var1, "Blacklist Judul Request", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
      String var13 = var10.size() + " kata";
      float var14 = Gfx.textWidth(var13, Ui.FB, 6.2F);
      Gfx.text(
         var1,
         var13,
         Ui.FB,
         var2 + var4 - 10.0F - var14,
         var3 + 9.0F,
         6.2F,
         Col.alpha(var10.isEmpty() ? NebulaSkin.getTextMuted() : NebulaSkin.getAccentSecondary(), var7)
      );
      float var15 = var2 + 10.0F;
      float var16 = var4 - 20.0F;
      StreamRequestManager var17 = var9.requests();
      boolean var18 = var17 != null && !var17.lastBlacklistStatus().isEmpty() && System.currentTimeMillis() - var17.lastBlacklistStatusMs() < 15000L;
      String var19 = var18 ? var17.lastBlacklistStatus() : "Tolak !sr jika judul, artis, atau kata kunci cocok";
      int var20 = var18 ? -34171 : NebulaSkin.getTextMuted();
      Gfx.text(var1, Gfx.ellipsize(var19, Ui.F, 5.9F, var16), Ui.F, var15, var3 + 20.0F, 5.9F, Col.alpha(var20, var7 * 0.92F));
      float var21 = var3 + 32.0F;
      float var22 = 58.0F;
      this.drawTextInput(var1, 9, var15, var21, var16 - var22 - 5.0F, 19.0F, "Judul lagu / kata kunci...", var5, var6, var7, var8);
      this.drawActionPill(var1, var15 + var16 - var22, var21, var22, 19.0F, "+ Tambah", true, false, var5, var6, var7, var8, this::addRequestBlacklistFromInput);
      float var23 = var21 + 24.0F;
      if (var10.isEmpty()) {
         Gfx.text(var1, "Belum ada judul/kata kunci di blacklist", Ui.F, var15, var23 + 2.0F, 6.0F, Col.alpha(NebulaSkin.getTextMuted(), var7 * 0.85F));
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
                  Col.alpha(NebulaSkin.getTextPrimary(), var7 * 0.95F)
               );
               float var30 = var15 + var16 - var24 - 2.0F;
               float var31 = var23 + 1.5F;
               boolean var32 = this.isBodyHovered(var5, var6, var30, var31, var24, var25);
               float var33 = ThemeRenderer.radius(4.0F, 2.0F);
               Gfx.round(var1, var30, var31, var24, var25, var33, Col.alpha(ThemeRenderer.getDangerBg(var32), var7 * 0.85F));
               Gfx.roundOutline(var1, var30, var31, var24, var25, var33, 0.55F, Col.alpha(ThemeRenderer.getDangerBorder(), var7 * 0.75F));
               Gfx.textCentered(var1, "×", Ui.FB, var30 + var24 * 0.5F, var31 + 3.1F, 7.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
               String var34 = var27;
               this.hitBoxes.add(new StreamBridgeScreen.HitBox(var30, var31, var24, var25, true, () -> {
                  if (var9.requestBlacklist().removeKeyword(var34)) {
                     this.setFeedback("Blacklist dihapus: " + var34, false);
                  }
               }));
            }

            var23 += 19.5F;
         }
      }

      return var12;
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
      class_332 var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8, NebulaConfig var9, StreamBridgeManager var10
   ) {
      List var11 = var10.banwords().getBanwords();
      List var12 = var10.blockedUsers().getBlockedUsernames();
      float var13 = var11.isEmpty() ? 14.0F : 18.0F;
      float var14 = var12.isEmpty() ? 14.0F : 18.0F;
      float var15 = 114.0F + var13 + var14;
      if (!this.isBandVisible(var3, var15)) {
         return var15;
      }

      NebulaSkin.drawCard(var1, var2, var3, var4, var15, ThemeRenderer.radius(10.0F, 3.0F), false, var7);
      Gfx.text(var1, "Filter Moderasi Chat", Ui.FB, var2 + 10.0F, var3 + 8.0F, 8.2F, Col.alpha(NebulaSkin.getTextPrimary(), var7));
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

   private void renderChipStrip(
      class_332 var1,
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
         Gfx.text(var1, "Kosong (tidak ada filter aktif)", Ui.F, var2, var3 + 2.0F, 5.9F, Col.alpha(NebulaSkin.getTextMuted(), var9 * 0.8F));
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
            NebulaSkin.drawPill(var1, var12, var3, var17, 14.0F, ThemeRenderer.radius(7.0F, 2.0F), false, var18, var9);
            Gfx.textCentered(
               var1,
               Gfx.ellipsize(var16, Ui.F, 5.8F, var17 - 6.0F),
               Ui.F,
               var12 + var17 * 0.5F,
               var3 + 3.8F,
               5.8F,
               Col.alpha(NebulaSkin.getTextPrimary(), var9)
            );
            String var19 = var15;
            this.hitBoxes.add(new StreamBridgeScreen.HitBox(var12, var3, var17, 14.0F, true, () -> var11.accept(var19)));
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
               Col.alpha(NebulaSkin.getTextMuted(), var9)
            );
         }
      }
   }

   private void drawTextInput(
      class_332 var1, int var2, float var3, float var4, float var5, float var6, String var7, int var8, int var9, float var10, UiTheme var11
   ) {
      this.drawTextInput(var1, var2, var3, var4, var5, var6, var7, false, var8, var9, var10, var11);
   }

   private void drawTextInput(
      class_332 var1, int var2, float var3, float var4, float var5, float var6, String var7, boolean var8, int var9, int var10, float var11, UiTheme var12
   ) {
      boolean var13 = this.focusedField == var2;
      boolean var14 = this.isBodyHovered(var9, var10, var3, var4, var5, var6);
      float var15 = ThemeRenderer.radius(5.0F, 2.0F);
      if (var13 && !Gfx.isUltraPerf() && !var12.isFlat) {
         Gfx.glow(var1, var3, var4, var5, var6, var15, 3.0F, Col.alpha(NebulaSkin.getAccent(), var11 * 0.24F));
      }

      int var16 = ThemeRenderer.getInputBg();
      if (!Gfx.isUltraPerf() && !var12.isFlat) {
         Gfx.roundGradient(var1, var3, var4, var5, var6, var15, Col.alpha(var16, var11), Col.alpha(Col.darken(var16, 0.14F), var11));
         if (var5 > var15 * 2.0F + 8.0F) {
            Gfx.gradientH(
               var1,
               var3 + var15,
               var4 + 0.6F,
               var5 - var15 * 2.0F,
               0.6F,
               Col.alpha(var13 ? NebulaSkin.getAccent() : 620756991, var11 * 0.55F),
               Col.alpha(150994943, var11)
            );
         }
      } else {
         Gfx.round(var1, var3, var4, var5, var6, var15, Col.alpha(var16, var11));
      }

      int var17 = var13 ? NebulaSkin.getAccent() : (var14 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getDividerColor());
      Gfx.roundOutline(var1, var3, var4, var5, var6, var15, var13 ? 1.0F : 0.65F, Col.alpha(var17, var11));
      String var18 = this.getFieldValue(var2);
      boolean var19 = var18.isEmpty();
      String var20 = var19 ? var7 : (var8 ? (var2 == 1 ? "••••••••••••" : "•".repeat(Math.max(6, Math.min(28, var18.length())))) : var18);
      float var21 = Gfx.textWidth(var20, Ui.F, 7.0F);
      float var22 = Math.max(0.0F, var21 - (var5 - 12.0F));
      if (var13 && this.selectAll && !var19) {
         Gfx.round(var1, var3 + 5.0F, var4 + 3.0F, Math.min(var5 - 10.0F, var21 + 2.0F), var6 - 6.0F, 2.0F, Col.alpha(NebulaSkin.getAccent(), var11 * 0.45F));
      }

      String var23 = Gfx.ellipsize(var20, Ui.F, 7.0F, var5 - 12.0F);
      if (!var19 && var22 > 0.0F) {
         int var24 = Math.max(4, var20.length() / 2);

         while (var24 < var20.length() && Gfx.textWidth(var20.substring(var20.length() - var24), Ui.F, 7.0F) < var5 - 14.0F) {
            var24++;
         }

         var23 = var20.substring(Math.max(0, var20.length() - var24 + 1));
      }

      Gfx.text(
         var1,
         var23,
         Ui.F,
         var3 + 6.0F,
         var4 + (var6 - 7.0F) * 0.5F,
         7.0F,
         Col.alpha(var19 ? NebulaSkin.getTextMuted() : NebulaSkin.getTextPrimary(), var11)
      );
      if (var13 && !this.selectAll && System.currentTimeMillis() / 500L % 2L == 0L) {
         float var25 = var19 ? 0.0F : Gfx.textWidth(var23, Ui.F, 7.0F);
         Gfx.rect(var1, Math.min(var3 + var5 - 5.0F, var3 + 6.0F + var25 + 1.0F), var4 + 4.0F, 0.9F, var6 - 8.0F, Col.alpha(NebulaSkin.getAccent(), var11));
      }

      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var3, var4, var5, var6, true, () -> {
         if (this.focusedField != var2) {
            this.selectAll = false;
         }

         this.focusedField = var2;
      }));
   }

   private void drawActionPill(
      class_332 var1,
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
         int var16 = ThemeRenderer.getDangerBg(var14);
         if (!Gfx.isUltraPerf() && !var12.isFlat) {
            Gfx.roundGradient(var1, var2, var3, var4, var5, var15, Col.alpha(var16, var11), Col.alpha(Col.darken(var16, 0.16F), var11));
         } else {
            Gfx.round(var1, var2, var3, var4, var5, var15, Col.alpha(var16, var11));
         }

         Gfx.roundOutline(var1, var2, var3, var4, var5, var15, 0.75F, Col.alpha(ThemeRenderer.getDangerBorder(), var11));
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var6, Ui.FB, 6.6F, var4 - 8.0F),
            Ui.FB,
            var2 + var4 * 0.5F,
            var3 + (var5 - 6.6F) * 0.5F - 0.3F,
            6.6F,
            Col.alpha(NebulaSkin.getTextPrimary(), var11)
         );
      } else {
         NebulaSkin.drawPill(var1, var2, var3, var4, var5, var15, var7, var14, var11);
         int var17 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getPillText(false);
         Gfx.textCentered(
            var1, Gfx.ellipsize(var6, Ui.FB, 6.6F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.6F) * 0.5F - 0.3F, 6.6F, Col.alpha(var17, var11)
         );
      }

      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var4, var5, true, var13));
   }

   private void drawTogglePill(
      class_332 var1, float var2, float var3, float var4, float var5, String var6, boolean var7, int var8, int var9, float var10, UiTheme var11, Runnable var12
   ) {
      boolean var13 = this.isBodyHovered(var8, var9, var2, var3, var4, var5);
      float var14 = ThemeRenderer.radius(var5 * 0.5F, 2.5F);
      NebulaSkin.drawPill(var1, var2, var3, var4, var5, var14, var7, var13, var10);
      String var15 = var6 + (var7 ? ": ON" : ": OFF");
      int var16 = var7 ? ThemeRenderer.getOnAccentText() : NebulaSkin.getTextMuted();
      Gfx.textCentered(
         var1, Gfx.ellipsize(var15, Ui.FB, 6.4F, var4 - 8.0F), Ui.FB, var2 + var4 * 0.5F, var3 + (var5 - 6.4F) * 0.5F - 0.3F, 6.4F, Col.alpha(var16, var10)
      );
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var4, var5, true, var12));
   }

   private void drawStepper(
      class_332 var1,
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
      NebulaSkin.drawPill(var1, var2, var3, var4, var5, var13, false, false, var9);
      float var14 = Math.min(18.0F, var4 * 0.22F);
      boolean var15 = this.isBodyHovered(var7, var8, var2, var3, var14, var5);
      boolean var16 = this.isBodyHovered(var7, var8, var2 + var4 - var14, var3, var14, var5);
      if (var15) {
         Gfx.round(var1, var2 + 1.0F, var3 + 1.0F, var14 - 1.0F, var5 - 2.0F, var13, Col.alpha(NebulaSkin.getAccent(), var9 * 0.25F));
      }

      if (var16) {
         Gfx.round(var1, var2 + var4 - var14, var3 + 1.0F, var14 - 1.0F, var5 - 2.0F, var13, Col.alpha(NebulaSkin.getAccent(), var9 * 0.25F));
      }

      Gfx.rect(var1, var2 + var14, var3 + 3.0F, 0.6F, var5 - 6.0F, Col.alpha(ThemeRenderer.getDividerColor(), var9 * 0.65F));
      Gfx.rect(var1, var2 + var4 - var14, var3 + 3.0F, 0.6F, var5 - 6.0F, Col.alpha(ThemeRenderer.getDividerColor(), var9 * 0.65F));
      Gfx.textCentered(
         var1,
         "-",
         Ui.FB,
         var2 + var14 * 0.5F,
         var3 + (var5 - 7.0F) * 0.5F - 0.3F,
         7.0F,
         Col.alpha(var15 ? NebulaSkin.getAccent() : NebulaSkin.getTextPrimary(), var9)
      );
      Gfx.textCentered(
         var1,
         "+",
         Ui.FB,
         var2 + var4 - var14 * 0.5F,
         var3 + (var5 - 7.0F) * 0.5F - 0.3F,
         7.0F,
         Col.alpha(var16 ? NebulaSkin.getAccent() : NebulaSkin.getTextPrimary(), var9)
      );
      Gfx.textCentered(
         var1,
         Gfx.ellipsize(var6, Ui.FB, 6.2F, var4 - var14 * 2.0F - 4.0F),
         Ui.FB,
         var2 + var4 * 0.5F,
         var3 + (var5 - 6.2F) * 0.5F - 0.3F,
         6.2F,
         Col.alpha(NebulaSkin.getTextPrimary(), var9)
      );
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2, var3, var14, var5, true, var11));
      this.hitBoxes.add(new StreamBridgeScreen.HitBox(var2 + var4 - var14, var3, var14, var5, true, var12));
   }

   private void drawStatusPill(class_332 var1, float var2, float var3, BridgeStatus var4, float var5) {
      int var6 = switch (var4) {
         case CONNECTED -> -12985974;
         case CONNECTING, RECONNECTING -> -20448;
         case ERROR -> -41364;
         default -> -7562315;
      };
      float var7 = Gfx.textWidth(var4.label, Ui.FB, 5.8F) + 12.0F;
      float var8 = var2 - var7;
      float var9 = ThemeRenderer.radius(6.5F, 2.0F);
      if (!Gfx.isUltraPerf() && var4 == BridgeStatus.CONNECTED) {
         Gfx.glow(var1, var8, var3, var7, 13.0F, var9, 2.2F, Col.alpha(var6, var5 * 0.22F));
      }

      Gfx.roundGradient(var1, var8, var3, var7, 13.0F, var9, Col.alpha(var6, var5 * 0.22F), Col.alpha(var6, var5 * 0.12F));
      Gfx.roundOutline(var1, var8, var3, var7, 13.0F, var9, 0.65F, Col.alpha(var6, var5 * 0.78F));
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

   private static long parseGoalTargetOrDefault(String var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         String var3 = var0.replaceAll("[^0-9]", "");
         if (var3.isEmpty()) {
            return Math.max(1000L, var1);
         }

         try {
            return Math.max(1000L, Math.min(1000000000L, Long.parseLong(var3)));
         } catch (NumberFormatException var5) {
            return Math.max(1000L, var1);
         }
      } else {
         return Math.max(1000L, var1);
      }
   }

   private static String formatSecCompact(int var0) {
      if (var0 <= 0) {
         return "0d";
      } else {
         return var0 >= 60 && var0 % 60 == 0 ? var0 / 60 + "m" : var0 + "d";
      }
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      if (var1 != null && var1.method_74245() == 0) {
         double var3 = var1.comp_4798();
         double var5 = var1.comp_4799();
         if (this.maxScroll > 1.0F && Ui.inside(var3, var5, this.trackX - 5.0F, this.trackY, 13.0F, this.trackH)) {
            this.draggingScrollbar = true;
            this.applyScrollbarDrag(var5);
            return true;
         }

         if (this.durSliderW > 1.0F
            && Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)
            && Ui.inside(var3, var5, this.durSliderX - 4.0F, this.durSliderY, this.durSliderW + 8.0F, this.durSliderH)) {
            this.draggingChatDurationSlider = true;
            this.applyChatDurationDrag(var3);
            return true;
         }

         if (this.notifVolSliderW > 1.0F
            && Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)
            && Ui.inside(var3, var5, this.notifVolSliderX - 4.0F, this.notifVolSliderY, this.notifVolSliderW + 8.0F, this.notifVolSliderH)) {
            this.draggingNotifVolumeSlider = true;
            this.applyNotifVolumeDrag(var3);
            return true;
         }

         if (Ui.inside(var3, var5, this.bodyX - 2.0F, this.bodyY, this.bodyW + 4.0F, this.bodyH)) {
            this.draggingBody = true;
            this.dragStartY = var5;
            this.dragStartScroll = this.scrollTarget;
            this.dragMoved = false;
         }

         return true;
      } else {
         return super.method_25402(var1, var2);
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (var1 == null) {
         return false;
      }

      if (this.draggingChatDurationSlider) {
         this.applyChatDurationDrag(var1.comp_4798());
         return true;
      }

      if (this.draggingNotifVolumeSlider) {
         this.applyNotifVolumeDrag(var1.comp_4798());
         return true;
      }

      if (this.draggingScrollbar && this.maxScroll > 1.0F) {
         this.applyScrollbarDrag(var1.comp_4799());
         return true;
      }

      if (this.draggingBody && this.maxScroll > 1.0F) {
         double var6 = var1.comp_4799() - this.dragStartY;
         if (Math.abs(var6) > 8.0) {
            this.dragMoved = true;
            this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.dragStartScroll - (float)var6));
         }

         return true;
      } else {
         return super.method_25403(var1, var2, var4);
      }
   }

   public boolean method_25406(class_11909 var1) {
      if (this.draggingChatDurationSlider) {
         this.draggingChatDurationSlider = false;
         ConfigManager.save();
         return true;
      }

      if (this.draggingNotifVolumeSlider) {
         this.draggingNotifVolumeSlider = false;
         ConfigManager.save();
         return true;
      }

      if (this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      }

      boolean var2 = this.draggingBody;
      boolean var3 = this.dragMoved;
      this.draggingBody = false;
      this.dragMoved = false;
      if (var1 != null && var1.method_74245() == 0 && (!var2 || !var3)) {
         double var4 = var1.comp_4798();
         double var6 = var1.comp_4799();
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
         return super.method_25406(var1);
      }
   }

   private void applyChatDurationDrag(double var1) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.durSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.durSliderX) / Math.max(1.0, this.durSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         int var5 = 4 + Math.round(var4 * 176.0F);
         var3.streamChatDurationSec = Math.max(4, Math.min(180, var5));
      }
   }

   private void applyNotifVolumeDrag(double var1) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null && !(this.notifVolSliderW <= 1.0F)) {
         float var4 = (float)((var1 - this.notifVolSliderX) / Math.max(1.0, this.notifVolSliderW));
         var4 = Math.max(0.0F, Math.min(1.0F, var4));
         var3.streamNotifSoundVolume = Math.round(var4 * 20.0F) / 20.0F;
      }
   }

   private void applyScrollbarDrag(double var1) {
      float var3 = (float)((var1 - this.trackY) / Math.max(1.0, this.trackH));
      var3 = Math.max(0.0F, Math.min(1.0F, var3));
      this.scrollTarget = var3 * this.maxScroll;
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.maxScroll > 1.0F && Ui.inside(var1, var3, this.bodyX - 8.0F, this.bodyY - 8.0F, this.bodyW + 20.0F, this.bodyH + 16.0F)) {
         this.scrollTarget = Math.max(0.0F, Math.min(this.maxScroll, this.scrollTarget - (float)var7 * 24.0F));
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   public boolean method_25404(class_11908 var1) {
      if (var1 == null) {
         return false;
      }

      int var2 = var1.comp_4795();
      boolean var3 = (var1.comp_4797() & 10) != 0;
      if (this.focusedField != 0) {
         String var4 = this.getFieldValue(this.focusedField);
         if (var3 && var2 == 65) {
            this.selectAll = true;
            return true;
         }

         if (!var3 || var2 != 67 && var2 != 88) {
            if (var3 && var2 == 86) {
               String var7 = clipboardGet();
               String var6 = (this.selectAll ? "" : var4) + var7;
               this.setFieldValue(this.focusedField, var6);
               this.selectAll = false;
               ConfigManager.save();
               return true;
            }

            if (var2 != 259 && var2 != 261) {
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
            boolean var5 = this.focusedField == 8 && !this.revealSociaBuzzUrl;
            if (var5) {
               return true;
            }

            clipboardSet(var4);
            if (var2 == 88) {
               this.setFieldValue(this.focusedField, "");
               this.selectAll = false;
            }

            return true;
         }
      } else if (var2 == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(var1);
      }
   }

   private void submitFocusedField() {
      StreamBridgeManager var1 = StreamBridgeManager.get();
      NebulaConfig var2 = ConfigManager.get();
      switch (this.focusedField) {
         case 2:
            this.flushInputsToConfig();
            if (!this.youtubeInput.trim().isEmpty()) {
               if (var1.connectYouTube(this.youtubeInput.trim())) {
                  this.setFeedback("Connecting... YouTube Live", false);
               } else {
                  String var9 = var1.lastConnectionError();
                  this.setFeedback(var9.isEmpty() ? "Nebula Stream siap digunakan" : var9, true);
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
               this.tiktokLocalInput = var5;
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
                  this.setFeedback(var6.isEmpty() ? "Tidak dapat menghubungkan akun TikTok ini" : var6, true);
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
               this.setFeedback(var4.isEmpty() ? "Nebula Stream siap digunakan" : var4, true);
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
                  this.setFeedback(var3.isEmpty() ? "Nebula Stream siap digunakan" : var3, true);
               }
            }
            break;
         case 9:
            this.addRequestBlacklistFromInput();
            break;
         case 10:
         case 11:
         case 12:
         case 13:
            this.flushInputsToConfig();
            this.setFeedback("Pengaturan Streamer HUD disimpan", false);
            break;
         case 14:
            this.applyTimerInitialFromInput();
            break;
         case 15:
         case 16:
            this.addTimerTierFromInputs();
      }
   }

   public boolean method_25400(class_11905 var1) {
      if (this.focusedField != 0 && var1 != null) {
         String var2 = var1.method_74226();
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
         return super.method_25400(var1);
      }
   }

   public void method_25419() {
      if (!this.closing) {
         ConfigManager.save();
         this.closing = true;
         UiSounds.play(UiSounds.CLOSE, 0.95F);
      }
   }

   private static String formatReqDurLabel(int var0) {
      if (var0 <= 0) {
         return "Bebas";
      } else {
         int var1 = var0 / 60;
         int var2 = var0 % 60;
         if (var1 > 0 && var2 == 0) {
            return var1 + "m";
         } else {
            return var1 > 0 ? var1 + "m" + var2 + "s" : var0 + "d";
         }
      }
   }

   private static String formatMinDonationLabel(long var0) {
      if (var0 <= 0L) {
         return "Gratis";
      } else {
         return var0 >= 1000L ? "Rp " + var0 / 1000L + "rb" : "Rp " + var0;
      }
   }

   private static long stepDonationThreshold(long var0, int var2) {
      long[] var3 = new long[]{0L, 1000L, 2000L, 5000L, 10000L, 25000L, 50000L, 100000L};
      int var4 = 0;

      for (int var5 = 0; var5 < var3.length; var5++) {
         if (var0 >= var3[var5]) {
            var4 = var5;
         }
      }

      int var6 = Math.max(0, Math.min(var3.length - 1, var4 + var2));
      return var3[var6];
   }

   private static String resolveBgmPlaylistLabel(NebulaConfig var0) {
      String var1 = var0 != null && var0.streamRequestBgmPlaylistId != null ? var0.streamRequestBgmPlaylistId.trim() : "";
      PlaylistManager var2 = PlaylistManager.get();
      List var3 = var2 != null ? var2.playlists() : List.of();
      if (var3.isEmpty()) {
         return "Kosong";
      }

      if (!var1.isEmpty()) {
         for (PlaylistManager.Playlist var5 : (Iterable<PlaylistManager.Playlist>)(Iterable<?>)var3) {
            if (var5 != null && var1.equals(var5.id)) {
               return var5.name != null && !var5.name.isBlank() ? var5.name : "Playlist";
            }
         }
      }

      PlaylistManager.Playlist var6 = var2.selectedPlaylist();
      return var6 == null ? "Auto" : "Auto (" + (var6.name != null && !var6.name.isBlank() ? var6.name : "Playlist") + ")";
   }

   private static String cycleNextBgmPlaylistId(String var0) {
      PlaylistManager var1 = PlaylistManager.get();
      List var2 = var1 != null ? var1.playlists() : List.of();
      if (var2.isEmpty()) {
         return "";
      }

      String var3 = var0 == null ? "" : var0.trim();
      if (var3.isEmpty()) {
         return var2.get(0) != null && ((PlaylistManager.Playlist)var2.get(0)).id != null ? ((PlaylistManager.Playlist)var2.get(0)).id : "";
      }

      for (int var4 = 0; var4 < var2.size(); var4++) {
         PlaylistManager.Playlist var5 = (PlaylistManager.Playlist)var2.get(var4);
         if (var5 != null && var3.equals(var5.id)) {
            int var6 = var4 + 1;
            if (var6 >= var2.size()) {
               return "";
            }

            PlaylistManager.Playlist var7 = (PlaylistManager.Playlist)var2.get(var6);
            return var7 != null && var7.id != null ? var7.id : "";
         }
      }

      return var2.get(0) != null && ((PlaylistManager.Playlist)var2.get(0)).id != null ? ((PlaylistManager.Playlist)var2.get(0)).id : "";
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
