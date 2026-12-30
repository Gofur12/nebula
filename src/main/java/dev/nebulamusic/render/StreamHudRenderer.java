package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.LiveRequestOverlay;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.SeasonalUiArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.StreamSoundLibrary;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamFollowEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.StreamHudFeedbackEvent;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class StreamHudRenderer {
   public static final int BOX_CHAT = 0;
   public static final int BOX_ALERT = 1;
   public static final int BOX_REQUESTER = 2;
   public static final int BOX_FOLLOWER = 3;
   public static final int BOX_QUEUE = 4;
   public static final int BOX_DEVICE = 5;
   public static final int BOX_DONATION = 6;
   public static final int BOX_TIMER = 7;
   public static final float[][] BOX = new float[8][4];
   private static final int CHAT_CAPACITY = 8;
   private static final long DEFAULT_CHAT_TTL_MS = 8000L;
   private static final long CHAT_FADE_MS = 850L;
   private static final long ALERT_TTL_MS = 5200L;
   private static final long FEEDBACK_TTL_MS = 4200L;
   private static final int SPARKLE_COUNT = 12;
   private static final int FULL_LIGHT = 15728880;
   private static final StreamHudRenderer.ChatSlot[] CHATS = new StreamHudRenderer.ChatSlot[8];
   private static long chatRowSeq = 0L;
   private static final StreamHudRenderer.AlertSlot ALERT = new StreamHudRenderer.AlertSlot();
   private static final StreamHudRenderer.FeedbackSlot FEEDBACK = new StreamHudRenderer.FeedbackSlot();
   private static final StreamHudRenderer.SparkleSlot[] SPARKLES = new StreamHudRenderer.SparkleSlot[12];
   private static float chatPanelAlpha = 0.0F;
   private static volatile long simulatedChatUntilMs = 0L;
   private static NebulaConfig.StreamChatDirection lastRenderedChatDir = NebulaConfig.StreamChatDirection.BOTTOM_TO_TOP;
   private static final List<IncomingChatMessage> DRAIN_CHATS = new ArrayList<>(16);
   private static final List<StreamAlertEvent> DRAIN_ALERTS = new ArrayList<>(8);
   private static final List<StreamHudFeedbackEvent> DRAIN_FEEDBACK = new ArrayList<>(8);
   private static final List<StreamFollowEvent> DRAIN_FOLLOWS = new ArrayList<>(8);
   private static final List<IncomingChatMessage> PROBE_CHATS = new ArrayList<>(1);
   private static final List<StreamAlertEvent> PROBE_ALERTS = new ArrayList<>(1);
   private static final List<StreamHudFeedbackEvent> PROBE_FEEDBACK = new ArrayList<>(1);
   private static final List<StreamFollowEvent> PROBE_FOLLOWS = new ArrayList<>(1);
   private static final StreamHudRenderer.ChatSlot[] SAMPLE_CHATS = new StreamHudRenderer.ChatSlot[2];
   private static boolean samplesBuilt;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f PANEL_MAT = new Matrix4f();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final double[] DIR_BUF = new double[3];
   private static final class_5250 WORLD_HDR_COMP = class_2561.method_43470("◉ STREAM CHAT");
   private static double anchorX;
   private static double anchorY;
   private static double anchorZ;
   private static boolean anchorInit;
   private static String lastReqKey = "";
   private static String cachedReqLabel = "";
   private static String cachedReqTag = "";
   private static int cachedReqColor = -13058568;
   private static String cachedReqMeasureLabel = "";
   private static String cachedReqMeasureTag = "";
   private static float cachedReqMeasureSc = -1.0F;
   private static float cachedReqTagW;
   private static float cachedReqTextW;
   private static String cachedReqEllLabel = "";
   private static float cachedReqEllMaxW = -1.0F;
   private static String cachedReqEllResult = "";

   public static long getChatTtlMs() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 == null) {
         return 8000L;
      }

      int var1 = var0.streamChatDurationSec;
      return var1 <= 0 ? 8000L : Math.max(4, Math.min(180, var1)) * 1000L;
   }

   public static boolean hasActiveSimulatedChat(long var0) {
      return simulatedChatUntilMs > var0;
   }

   private StreamHudRenderer() {
   }

   private static void ensureSamples() {
      if (!samplesBuilt) {
         samplesBuilt = true;
         SAMPLE_CHATS[0].fill(StreamPlatform.TIKTOK, PlatformRoleKind.SUB, "@alya_mc", "!sr Laskar Pelangi", "SUB", "", "", System.currentTimeMillis());
         SAMPLE_CHATS[1]
            .fill(
               StreamPlatform.YOUTUBE, PlatformRoleKind.DONOR, "@bima_live", "Semangat stream nya bang!", "DONOR", "Rp 25.000", "", System.currentTimeMillis()
            );
      }
   }

   public static void tickPipeline() {
      StreamBridgeManager var0 = StreamBridgeManager.get();
      if (var0.isActivated()) {
         ChatMessagePipeline var1 = var0.pipeline();
         if (var1 != null) {
            long var2 = System.currentTimeMillis();
            DRAIN_CHATS.clear();
            if (var1.drainAllChats(DRAIN_CHATS) > 0) {
               for (int var4 = 0; var4 < DRAIN_CHATS.size(); var4++) {
                  pushChat(DRAIN_CHATS.get(var4), var2);
               }

               DRAIN_CHATS.clear();
            }

            DRAIN_ALERTS.clear();
            if (var1.drainAllAlerts(DRAIN_ALERTS) > 0) {
               StreamAlertEvent var5 = DRAIN_ALERTS.get(DRAIN_ALERTS.size() - 1);
               pushAlert(var5, var2);
               DRAIN_ALERTS.clear();
            }

            DRAIN_FEEDBACK.clear();
            if (var1.drainAllFeedback(DRAIN_FEEDBACK) > 0) {
               StreamHudFeedbackEvent var6 = DRAIN_FEEDBACK.get(DRAIN_FEEDBACK.size() - 1);
               pushFeedback(var6, var2);
               DRAIN_FEEDBACK.clear();
            }

            DRAIN_FOLLOWS.clear();
            if (var1.drainAllFollows(DRAIN_FOLLOWS) > 0) {
               for (int var7 = 0; var7 < DRAIN_FOLLOWS.size(); var7++) {
                  FollowerToastHud.enqueue(DRAIN_FOLLOWS.get(var7));
               }

               DRAIN_FOLLOWS.clear();
            }
         }
      }
   }

   private static void insertChatSlot(IncomingChatMessage var0, long var1) {
      int[] var3 = new int[8];
      int var4 = 0;

      for (int var5 = 0; var5 < 8; var5++) {
         if (!CHATS[var5].active) {
            CHATS[var5].pinned = false;
         }

         if (!CHATS[var5].pinned) {
            var3[var4++] = var5;
         }
      }

      int var8;
      if (var4 == 0) {
         var8 = 7;
         CHATS[var8].pinned = false;
      } else {
         for (int var6 = var4 - 1; var6 > 0; var6--) {
            CHATS[var3[var6]].copyFrom(CHATS[var3[var6 - 1]]);
         }

         var8 = var3[0];
      }

      String var9 = var0.filteredMessage != null && !var0.filteredMessage.isEmpty() ? var0.filteredMessage : var0.rawMessage;
      String var7 = var0.displayName != null && !var0.displayName.isEmpty() ? var0.displayName : var0.username;
      CHATS[var8].fill(var0.platform, var0.role, var7, var9, var0.badgeLabel, var0.amountLabel, var0.avatarUrl, var1);
      CHATS[var8].slideAnim = 0.0F;
      CHATS[var8].smoothBottomY = -1.0F;
      CHATS[var8].smoothTopY = -1.0F;
   }

   public static void pushSimulatedChat(IncomingChatMessage var0) {
      if (var0 != null) {
         long var1 = System.currentTimeMillis();
         simulatedChatUntilMs = var1 + getChatTtlMs();
         insertChatSlot(var0, var1);
         FloatingChat3dRenderer.onIncomingChat(var0, var1);
         ChatBubble3dManager.triggerSimulatedBubble(var0, var1);
         if (ThemeRenderer.isFoxGlass()) {
            TopBar.triggerFoxEventGlow();
         }

         StreamSoundLibrary.playChatNotifSound();
      }
   }

   private static void pushChat(IncomingChatMessage var0, long var1) {
      if (var0 != null && !var0.isLikeEvent()) {
         insertChatSlot(var0, var1);
         FloatingChat3dRenderer.onIncomingChat(var0, var1);
         ChatBubble3dManager.onIncomingChat(var0, var1);
         if (ThemeRenderer.isFoxGlass()) {
            TopBar.triggerFoxEventGlow();
         }

         StreamSoundLibrary.playChatNotifSound();
      }
   }

   private static void pushAlert(StreamAlertEvent var0, long var1) {
      if (var0 != null) {
         ALERT.active = true;
         ALERT.kind = var0.kind;
         ALERT.platform = var0.platform;
         ALERT.sender = var0.senderName;
         String var3 = var0.amountFormatted;
         if (var0.kind == StreamAlertEvent.AlertKind.TIKTOK_GIFT && !var0.giftName.isEmpty()) {
            ALERT.headline = var0.giftCount > 1
               ? var0.giftName + " x" + var0.giftCount + (var3.isEmpty() ? "" : " (" + var3 + ")")
               : var0.giftName + (var3.isEmpty() ? "" : " (" + var3 + ")");
         } else {
            ALERT.headline = var3.isEmpty() ? var0.kind.label : var3;
         }

         ALERT.message = var0.message == null ? "" : var0.message;
         ALERT.createdAtMs = var1;
         ALERT.popAnim = 0.0F;
         int var4 = var0.platform != null ? var0.platform.accentColor : -680437;
         if (var0.kind == StreamAlertEvent.AlertKind.SAWERIA_DONATION) {
            var4 = -680437;
         } else if (var0.kind == StreamAlertEvent.AlertKind.SOCIABUZZ_DONATION) {
            var4 = -8996822;
         }

         spawnSparkles(var4);
         if (ThemeRenderer.isFoxGlass()) {
            TopBar.triggerFoxEventGlow();
         }

         StreamSoundLibrary.playGiftAlertSound();
      }
   }

   private static void pushFeedback(StreamHudFeedbackEvent var0, long var1) {
      if (var0 != null) {
         FEEDBACK.active = true;
         FEEDBACK.accepted = var0.isAccepted();
         FEEDBACK.rejected = var0.isRejected();
         FEEDBACK.platform = var0.platform;
         FEEDBACK.message = var0.message == null ? "" : var0.message;
         FEEDBACK.createdAtMs = var1;
         FEEDBACK.popAnim = 0.0F;
      }
   }

   public static void pushSystemWarning(String var0) {
      if (var0 != null && !var0.isBlank()) {
         FEEDBACK.active = true;
         FEEDBACK.accepted = false;
         FEEDBACK.rejected = true;
         FEEDBACK.platform = StreamPlatform.TIKTOK;
         FEEDBACK.message = var0.trim();
         FEEDBACK.createdAtMs = System.currentTimeMillis();
         FEEDBACK.popAnim = 0.0F;
      }
   }

   public static void pushSystemInfo(String var0) {
      if (var0 != null && !var0.isBlank()) {
         FEEDBACK.active = true;
         FEEDBACK.accepted = true;
         FEEDBACK.rejected = false;
         FEEDBACK.platform = StreamPlatform.YOUTUBE;
         FEEDBACK.message = var0.trim();
         FEEDBACK.createdAtMs = System.currentTimeMillis();
         FEEDBACK.popAnim = 0.0F;
      }
   }

   private static void spawnSparkles(int var0) {
      ThreadLocalRandom var1 = ThreadLocalRandom.current();

      for (int var2 = 0; var2 < 12; var2++) {
         StreamHudRenderer.SparkleSlot var3 = SPARKLES[var2];
         float var4 = (float)((Math.PI * 2) * var2 / 12.0 + (var1.nextDouble() - 0.5) * 0.4);
         float var5 = 28.0F + var1.nextFloat() * 44.0F;
         var3.active = true;
         var3.x = (var1.nextFloat() - 0.5F) * 0.7F;
         var3.y = (var1.nextFloat() - 0.5F) * 0.35F;
         var3.vx = (float)Math.cos(var4) * var5;
         var3.vy = (float)Math.sin(var4) * var5 - 10.0F;
         var3.age = 0.0F;
         var3.life = 0.85F + var1.nextFloat() * 0.45F;
         var3.size = 5.5F + var1.nextFloat() * 3.0F;
         var3.color = var2 % 3 == 0 ? -1 : Col.lerp(var0, ThemeRenderer.getAccent(), 0.35F);
      }
   }

   public static boolean hasPendingOrLiveContent() {
      long var0 = System.currentTimeMillis();
      long var2 = getChatTtlMs();

      for (int var4 = 0; var4 < 8; var4++) {
         StreamHudRenderer.ChatSlot var5 = CHATS[var4];
         if (var5.active && (var5.pinned || var5.activeLifeMs < var2)) {
            return true;
         }
      }

      if (ChatBubble3dManager.hasActiveSimulated()) {
         return true;
      }

      if (ALERT.active && var0 - ALERT.createdAtMs < 5200L) {
         return true;
      }

      if (FEEDBACK.active && var0 - FEEDBACK.createdAtMs < 4200L) {
         return true;
      }

      if (FollowerToastHud.hasActiveOrQueued()) {
         return true;
      }

      if (LiveRequestOverlay.hasActiveMorph()) {
         return true;
      }

      StreamBridgeManager var6 = StreamBridgeManager.get();
      if (var6.requests() != null && var6.requests().hasActiveRequest()) {
         return true;
      }

      ChatMessagePipeline var7 = var6.pipeline();
      if (var7 != null) {
         PROBE_CHATS.clear();
         if (var7.snapshotLatestChats(PROBE_CHATS, 1) > 0) {
            PROBE_CHATS.clear();
            return true;
         }

         PROBE_ALERTS.clear();
         if (var7.snapshotLatestAlerts(PROBE_ALERTS, 1) > 0) {
            PROBE_ALERTS.clear();
            return true;
         }

         PROBE_FEEDBACK.clear();
         if (var7.snapshotLatestFeedback(PROBE_FEEDBACK, 1) > 0) {
            PROBE_FEEDBACK.clear();
            return true;
         }

         PROBE_FOLLOWS.clear();
         if (var7.snapshotLatestFollows(PROBE_FOLLOWS, 1) > 0) {
            PROBE_FOLLOWS.clear();
            return true;
         }
      }

      return false;
   }

   public static void render2D(class_332 var0, NebulaConfig var1, boolean var2, boolean var3) {
      if (var1 != null && (var2 || (var1.streamBridgeEnabled && StreamBridgeManager.get().isActivated()))) {
         StreamCustomOverlay.render(var0, var1, var2);
      }
      if (var1 != null) {
         class_310 var4 = class_310.method_1551();
         long var5 = System.currentTimeMillis();
         boolean var7 = false;
         boolean var20 = hasActiveSimulatedChat(var5);
         boolean var21 = LiveRequestOverlay.hasActiveMorph();
         boolean var10 = StreamBridgeManager.get().isActivated() && var1.streamBridgeEnabled;
         if (!var2 && !var7 && !var20 && !var10 && !var21) {
            clearBox(0);
            clearChatHitboxes();
            clearBox(1);
            clearBox(2);
            clearBox(3);
            clearBox(4);
            clearBox(5);
            clearBox(6);
            clearBox(7);
            if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs < 4200L) {
               if (!FEEDBACK.rejected || !TopBar.isShowingStreamNotice()) {
                  float var22 = Math.max(0.25F, Math.min(1.0F, var1.streamHudOpacity));
                  renderFeedbackToast2D(var0, var1, ThemeRenderer.getTheme(), resolveFont(var1), var0.method_51421(), var0.method_51443(), var5, var22, false);
               }
            } else if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs >= 4200L) {
               FEEDBACK.active = false;
            }
         } else {
            if (var10) {
               tickPipeline();
            }

            int var11 = var0.method_51421();
            int var12 = var0.method_51443();
            var5 = System.currentTimeMillis();
            float var13 = Math.max(0.25F, Math.min(1.0F, var1.streamHudOpacity));
            UiTheme var14 = ThemeRenderer.getTheme();
            String var15 = resolveFont(var1);
            boolean var16 = var1.chatUiStyle() == NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D;
            boolean var17 = false && var1.glassDeckLiveFeed;
            boolean var18 = (!var16 || var2 || var7)
               && (!var17 || var2 || var7)
               && (var20 && (var1.streamChatHud || !var10) || (var1.streamChatHud || var7) && (!var1.streamChat3dMode || var2 || var7));
            if (var18) {
               renderChat2D(var0, var1, var14, var15, var11, var12, var5, var13, var2 || var7, var3);
            } else {
               chatPanelAlpha = 0.0F;
               clearBox(0);
               clearChatHitboxes();
            }

            if (!var2 && !var10) {
               clearBox(1);
               clearBox(2);
               clearBox(3);
               clearBox(4);
               clearBox(5);
               clearBox(6);
               clearBox(7);
               if (var21) {
                  LiveRequestOverlay.renderHud(var0, var1, var11, var12, var13, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
               }

               if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs < 4200L) {
                  if (!FEEDBACK.rejected || !TopBar.isShowingStreamNotice()) {
                     renderFeedbackToast2D(var0, var1, var14, var15, var11, var12, var5, var13, false);
                  }
               } else if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs >= 4200L) {
                  FEEDBACK.active = false;
               }
            } else {
               if (!var1.streamAlertBanner && !var2) {
                  clearBox(1);
                  if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs < 4200L) {
                     if (!FEEDBACK.rejected || !TopBar.isShowingStreamNotice()) {
                        renderFeedbackToast2D(var0, var1, var14, var15, var11, var12, var5, var13, false);
                     }
                  } else if (FEEDBACK.active && var5 - FEEDBACK.createdAtMs >= 4200L) {
                     FEEDBACK.active = false;
                  }
               } else {
                  renderAlertBanner2D(var0, var1, var14, var15, var11, var12, var5, var13, var2);
               }

               if (!var1.streamRequesterBadge && !var2) {
                  clearBox(2);
               } else {
                  renderRequesterBadge2D(var0, var1, var14, var15, var11, var12, var13, var2);
               }

               FollowerToastHud.render(var0, var1, var14, var15, var11, var12, var5, var13, var2);
               StreamerExtraHuds.renderAll(var0, var1, var14, var15, var11, var12, var5, var13, var2);
            }
         }
      }
   }

   private static void renderChat2D(
      class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9, boolean var10
   ) {
      clearChatHitboxes();
      float var11 = Math.max(0.5F, Math.min(2.0F, var1.streamChatScale));
      float var12 = Math.min(var4 * 0.44F, 186.0F * var11);
      float var13 = 204.0F * var11;
      float var14 = place(var1.streamChatX, 8.0F, var12, var4);
      float var15 = place(var1.streamChatY, Math.max(24.0F, var5 - var13 - 42.0F), var13, var5);
      BOX[0][0] = var14;
      BOX[0][1] = var15;
      BOX[0][2] = var12;
      BOX[0][3] = var13;
      NebulaConfig.StreamChatUiStyle var16 = var1.chatUiStyle();
      NebulaConfig.ChatBubbleTheme var17 = var1.bubbleTheme();
      boolean var18 = var17 != NebulaConfig.ChatBubbleTheme.DEFAULT;
      boolean var19 = var1.avatarShape() == NebulaConfig.ChatAvatarShape.SQUARE;
      int var20 = var17.ordinal();
      if (var9 && var16 == NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D) {
         float var80 = 44.0F * var11;
         float var22 = var15 + var13 - var80;
         float var81 = ThemeRenderer.radius(8.0F * var11, 2.5F);
         if (var18) {
            ZymuImageTextureCache.drawThemedBubbleCard2D(var0, var17, false, var14, var22, var12, var80, var8);
         } else {
            drawThemedBox(var0, var1, var2, var14, var22, var12, var80, var81, var8, ThemeRenderer.getAccent());
         }

         float var83 = 21.0F * var11;
         float var85 = var14 + 7.5F * var11;
         float var87 = var22 + (var80 - var83) * 0.5F;
         drawThemedAvatarWithBadge2D(var0, "", "@alya_mc", "TT", StreamPlatform.TIKTOK.accentColor, var17, false, var19, var85, var87, var83, var8);
         float var90 = var85 + var83 + 6.0F * var11;
         int var91 = var18 ? 0xFF000000 | ChatBubbleThemeArt.headerTagRgb(var20, false) : ThemeRenderer.getAccent();
         int var92 = var18 ? 0xFF000000 | ChatBubbleThemeArt.usernameRgb(var20, false) : ThemeRenderer.getTextPrimary();
         int var93 = var18 ? 0xFF000000 | ChatBubbleThemeArt.bodyRgb(var20, false) : ThemeRenderer.getTextMuted();
         int var94 = Col.alpha(var18 ? 0xFF000000 | ChatBubbleThemeArt.textShadowRgb(var20, false) : -16777216, var8 * 0.72F);
         Gfx.round(var0, var90, var22 + 6.0F * var11, 56.0F * var11, 8.5F * var11, ThemeRenderer.radius(3.0F * var11, 1.5F), Col.alpha(var91, var8 * 0.25F));
         Gfx.textCentered(var0, "3D BUBBLE", Ui.FB, var90 + 28.0F * var11, var22 + 7.5F * var11, 5.4F * var11, Col.alpha(var91, var8));
         Gfx.text(var0, "PIN", Ui.FB, var14 + var12 - 22.0F * var11, var22 + 7.5F * var11, 5.4F * var11, Col.alpha(-13058568, var8));
         Gfx.text(var0, "@alya_mc", Ui.FB, var90 + 0.5F, var22 + 18.1F * var11, 6.6F * var11, var94);
         Gfx.text(var0, "@alya_mc", Ui.FB, var90, var22 + 17.5F * var11, 6.6F * var11, Col.alpha(var92, var8));
         String var95 = Gfx.ellipsize("Bubble 3D melayang di dunia game", var3, 6.4F * var11, var12 - (var90 - var14) - 10.0F * var11);
         Gfx.text(var0, var95, var3, var90 + 0.5F, var22 + 29.1F * var11, 6.4F * var11, var94);
         Gfx.text(var0, var95, var3, var90, var22 + 28.5F * var11, 6.4F * var11, Col.alpha(var93, var8));
         if (var18) {
            drawThemeAmbientParticles2D(var0, var17, false, var14, var22, var12, var80, var6, var8, 1);
         }
      } else {
         long var21 = getChatTtlMs();
         boolean var23 = false;

         for (int var24 = 0; var24 < 8; var24++) {
            StreamHudRenderer.ChatSlot var25 = CHATS[var24];
            if (!var25.active) {
               var25.pinned = false;
            } else {
               long var26 = var25.lastTickMs > 0L ? Math.max(0L, Math.min(250L, var6 - var25.lastTickMs)) : 0L;
               var25.lastTickMs = var6;
               if (!var25.pinned) {
                  var25.activeLifeMs += var26;
               }

               if (!var25.pinned && var25.activeLifeMs >= var21) {
                  var25.active = false;
                  var25.pinned = false;
               } else {
                  var23 = true;
               }
            }
         }

         float var82 = !var23 && !var9 ? 0.0F : 1.0F;
         chatPanelAlpha = var9 ? 1.0F : Anim.approach(chatPanelAlpha, var82, var23 ? 14.0F : 7.5F);
         if (!var23 && !var9) {
            if (chatPanelAlpha <= 0.01F) {
               chatPanelAlpha = 0.0F;
            }

            if (!var10) {
               clearBox(0);
            }
         } else {
            NebulaConfig.StreamChatDirection var84 = var1.chatDirection();
            boolean var86 = var84 == NebulaConfig.StreamChatDirection.TOP_TO_BOTTOM;
            if (var84 != lastRenderedChatDir) {
               lastRenderedChatDir = var84;

               for (int var27 = 0; var27 < 8; var27++) {
                  CHATS[var27].smoothBottomY = -1.0F;
                  CHATS[var27].smoothTopY = -1.0F;
               }

               for (int var88 = 0; var88 < SAMPLE_CHATS.length; var88++) {
                  SAMPLE_CHATS[var88].smoothBottomY = -1.0F;
                  SAMPLE_CHATS[var88].smoothTopY = -1.0F;
               }
            }

            int var89 = var16.ordinal();
            StreamHudRenderer.ChatSlot[] var28 = var23 ? CHATS : SAMPLE_CHATS;
            if (!var23) {
               ensureSamples();
            }

            int var29 = var23 ? 8 : SAMPLE_CHATS.length;
            float var30 = var15 + var13;
            float var31 = var15;
            float var32 = var18
               ? 6.0F * var11
               : (
                  var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER
                     ? 2.5F * var11
                     : (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE ? 4.5F * var11 : 4.0F * var11)
               );
            float var33 = var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER ? 5.0F * var11 : 8.0F * var11;
            float var34 = var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER
               ? 2.5F * var11
               : (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE ? 4.8F * var11 : 5.5F * var11);
            float var35 = ThemeRenderer.radius(7.5F * var11, 2.5F);
            int var36 = Math.max(0, (int)Math.floor(var14 - 24.0F * var11));
            int var37 = Math.max(0, (int)Math.floor(var15 - (var18 ? 10.0F * var11 : 3.0F)));
            int var38 = Math.min(var4, (int)Math.ceil(var14 + var12 + (var18 ? 14.0F * var11 : 8.0F)));
            int var39 = Math.min(var5, (int)Math.ceil(var15 + var13 + (var18 ? 9.0F * var11 : 3.0F)));
            if (var38 > var36 && var39 > var37) {
               var0.method_44379(var36, var37, var38, var39);

               try {
                  for (int var40 = 0; var40 < var29; var40++) {
                     StreamHudRenderer.ChatSlot var41 = var28[var40];
                     if (var41.active) {
                        long var42 = var23 && !var41.pinned ? Math.max(0L, var41.activeLifeMs) : 0L;
                        if (var23 && !var41.pinned && var42 >= var21) {
                           var41.active = false;
                        } else {
                           float var44 = 1.0F;
                           if (var23 && !var41.pinned && var42 > var21 - 850L) {
                              float var45 = Math.max(0.0F, 1.0F - (float)(var42 - (var21 - 850L)) / 850.0F);
                              var44 = Anim.easeOutCubic(var45);
                           }

                           if (!var23) {
                              var41.slideAnim = 1.0F;
                           } else if (var41.slideAnim < 0.9999F) {
                              var41.slideAnim = Anim.approach(var41.slideAnim, 1.0F, 15.0F);
                              if (var41.slideAnim > 0.9999F) {
                                 var41.slideAnim = 1.0F;
                              }
                           }

                           float var96 = var41.slideAnim >= 1.0F ? 1.0F : Anim.easeOutCubic(var41.slideAnim);
                           float var46 = var41.slideAnim >= 1.0F ? 1.0F : 0.94F + 0.06F * Anim.easeOutBack(var41.slideAnim);
                           float var47 = Math.max(0.0F, Math.min(1.0F, var8 * chatPanelAlpha * var44 * var96));
                           if (!(var47 < 0.02F)) {
                              float var48 = (var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER ? 7.1F : 6.9F) * var11;
                              float var49 = 6.5F * var11;
                              float var50 = var48 + 2.0F * var11;
                              float var51 = (
                                    var18
                                       ? 21.0F
                                       : (
                                          var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER
                                             ? 15.0F
                                             : (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE ? 16.0F : 17.0F)
                                       )
                                 )
                                 * var11;
                              float var52 = var18 ? 6.0F * var11 : 4.5F * var11;
                              float var53 = var51 + var52;
                              float var54 = var18 ? 12.0F * var11 : 2.0F * var11;
                              float var55 = Math.max(42.0F * var11, var12 - var33 * 2.0F - var53 - var54);
                              if (var41.cachedWrapW != var55 || var41.cachedBodyFs != var48 || !var3.equals(var41.cachedWrapFont)) {
                                 var41.rewrap(var3, var48, var55);
                              }

                              var41.ensureUiWidths(var89, var11);
                              float var56;
                              if (var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER) {
                                 var56 = var34 * 2.0F + var49 + 1.8F * var11 + var41.lineCount * var50;
                              } else if (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE) {
                                 var56 = var34 * 2.0F + var49 + 2.6F * var11 + var41.lineCount * var50;
                              } else if (var16 == NebulaConfig.StreamChatUiStyle.NEON_TERMINAL) {
                                 var56 = var34 * 2.0F + var49 + 3.0F * var11 + var41.lineCount * var50;
                              } else {
                                 var56 = var34 * 2.0F + var49 + 3.2F * var11 + var41.lineCount * var50;
                              }

                              var56 = Math.max(var56, var51 + var34 * 2.0F);
                              float var57;
                              if (var86) {
                                 if (var31 + var56 > var15 + var13 + 2.0F) {
                                    break;
                                 }

                                 if (!var23) {
                                    var41.smoothTopY = var31;
                                 } else if (var41.smoothTopY < 0.0F) {
                                    var41.smoothTopY = var31 - 12.0F * var11;
                                 } else {
                                    var41.smoothTopY = Anim.approach(var41.smoothTopY, var31, 16.0F);
                                 }

                                 var57 = var41.smoothTopY;
                              } else {
                                 if (var30 - var56 < var15 - 2.0F) {
                                    break;
                                 }

                                 if (!var23) {
                                    var41.smoothBottomY = var30;
                                 } else if (var41.smoothBottomY < 0.0F) {
                                    var41.smoothBottomY = var30 + 12.0F * var11;
                                 } else {
                                    var41.smoothBottomY = Anim.approach(var41.smoothBottomY, var30, 16.0F);
                                 }

                                 var57 = var41.smoothBottomY - var56;
                              }

                              float var58 = (1.0F - var96) * -14.0F * var11;
                              float var59 = (1.0F - var46) * var12 * 0.5F;
                              float var60 = var14 + var58 + var59 * 0.12F;
                              float var61 = var19 ? Math.max(2.0F, var51 * 0.17F) : var51 * 0.5F;
                              if (var18) {
                                 float var101 = var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE
                                    ? Math.min(var12, Math.max(108.0F * var11, var41.cachedMaxLineW + var33 * 2.0F + var53 + 18.0F * var11))
                                    : var12;
                                 ZymuImageTextureCache.drawThemedBubbleCard2D(var0, var17, var41.isPaid, var60, var57, var101, var56, var47);
                                 float var106 = var60 + 7.5F * var11;
                                 float var112 = var57 + (var56 - var51) * 0.5F;
                                 drawThemedAvatarWithBadge2D(
                                    var0,
                                    var41.avatarUrl,
                                    var41.username,
                                    var41.platformTag,
                                    var41.platformColor,
                                    var17,
                                    var41.isPaid,
                                    var19,
                                    var106,
                                    var112,
                                    var51,
                                    var47
                                 );
                                 float var120 = var106 + var51 + var52;
                                 float var127 = var120;
                                 float var134 = var57 + var34;
                                 int var140 = ChatBubbleThemeArt.headerTagRgb(var20, var41.isPaid);
                                 int var145 = dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatNamePalette, ChatBubbleThemeArt.usernameRgb(var20, var41.isPaid));
                                 int var149 = dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatBodyPalette, ChatBubbleThemeArt.bodyRgb(var20, var41.isPaid));
                                 int var154 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.textShadowRgb(var20, var41.isPaid), var47 * 0.78F);
                                 float var159 = var60 + var101 - var33 - 10.0F * var11;
                                 if (var41.isPaid && !var41.amountLabel.isEmpty()) {
                                    String var163 = "Saweria " + var41.amountLabel + " | " + var41.username;
                                    String var166 = var41.ellipsizeUser(var163, var49, Math.max(24.0F, var159 - var127));
                                    int var169 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.donationHeaderRgb(var20), var47);
                                    Gfx.text(var0, var166, Ui.FB, var127 + 0.5F, var134 + 0.6F, var49, var154);
                                    Gfx.text(var0, var166, Ui.FB, var127, var134, var49, var169);
                                 } else {
                                    String var162 = var41.roleBadge.isEmpty() ? "" : "[" + var41.roleBadge + "] ";
                                    if (!var162.isEmpty()) {
                                       Gfx.text(var0, var162, Ui.FB, var127 + 0.5F, var134 + 0.6F, var49 * 0.92F, var154);
                                       Gfx.text(var0, var162, Ui.FB, var127, var134 + 0.2F * var11, var49 * 0.92F, Col.alpha(0xFF000000 | var140, var47));
                                       var127 += Gfx.textWidth(var162, Ui.FB, var49 * 0.92F);
                                    }

                                    float var165 = var159 - var127;
                                    if (!var41.amountLabel.isEmpty()) {
                                       float var75 = var41.cachedAmountW + 4.0F * var11;
                                       int var76 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.donationHeaderRgb(var20), var47);
                                       Gfx.text(var0, var41.amountLabel, Ui.FB, var159 - var75 + 2.0F * var11, var134 + 0.4F * var11, 5.6F * var11, var76);
                                       var165 -= var75 + 2.0F * var11;
                                    }

                                    if (var165 > 8.0F) {
                                       String var168 = var41.ellipsizeUser(var41.username, var49, var165);
                                       Gfx.text(var0, var168, Ui.FB, var127 + 0.5F, var134 + 0.6F, var49, var154);
                                       Gfx.text(var0, var168, Ui.FB, var127, var134, var49, Col.alpha(0xFF000000 | var145, var47));
                                    }
                                 }

                                 float var164 = var134 + var49 + 3.0F * var11;
                                 int var167 = Col.alpha(0xFF000000 | var149, var47 * 0.98F);

                                 for (int var170 = 0; var170 < var41.lineCount; var170++) {
                                    Gfx.text(var0, var41.lines[var170], var3, var120 + 0.5F, var164 + 0.6F, var48, var154);
                                    Gfx.text(var0, var41.lines[var170], var3, var120, var164, var48, var167);
                                    var164 += var50;
                                 }

                                 drawThemeAmbientParticles2D(var0, var17, var41.isPaid, var60, var57, var101, var56, var6, var47, var40 + 1);
                              } else if (var16 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER) {
                                 if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                                    DimensionUiFrames.drawFramedBox(
                                       var0,
                                       var1.streamFrame(),
                                       var60,
                                       var57,
                                       var12,
                                       var56,
                                       ThemeRenderer.radius(4.5F * var11, 1.5F),
                                       var11,
                                       var47 * 0.9F,
                                       var41.isPaid ? var41.platformColor : 0,
                                       ExtraHud.round(),
                                       false
                                    );
                                 } else {
                                    Gfx.round(var0, var60, var57, var12, var56, ThemeRenderer.radius(4.0F * var11, 1.5F), Col.alpha(1879509778, var47 * 0.72F));
                                 }

                                 float var100 = var60 + 4.5F * var11;
                                 float var105 = var57 + (var56 - var51) * 0.5F;
                                 ZymuImageTextureCache.drawAvatar2D(
                                    var0, var41.avatarUrl, var41.username, var41.platformColor, var100, var105, var51, var47, var19
                                 );
                                 Gfx.roundOutline(var0, var100, var105, var51, var51, var61, 0.7F, Col.alpha(var41.platformColor, var47 * 0.75F));
                                 float var111 = var100 + var51 + var52;
                                 float var118 = var111;
                                 float var126 = var57 + var34;
                                 Gfx.text(
                                    var0, var41.cachedBracketTag, Ui.FB, var118, var126 + 0.3F * var11, 5.6F * var11, Col.alpha(var41.platformColor, var47)
                                 );
                                 var118 += var41.cachedBracketTagW + 3.0F * var11;
                                 if (!var41.amountLabel.isEmpty()) {
                                    float var132 = var41.cachedAmountW + 4.0F * var11;
                                    Gfx.text(
                                       var0,
                                       var41.amountLabel,
                                       Ui.FB,
                                       var60 + var12 - var33 - var132 + 2.0F * var11,
                                       var126 + 0.3F * var11,
                                       5.8F * var11,
                                       Col.alpha(-680437, var47)
                                    );
                                 }

                                 int var133 = dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatNamePalette, var41.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var41.roleColor);
                                 String var139 = var41.ellipsizeUser(var41.username, var49, Math.max(20.0F, var60 + var12 - var33 - var118));
                                 Gfx.text(var0, var139, Ui.FB, var118 + 0.5F, var126 + 0.6F, var49, Col.alpha(-16777216, var47 * 0.65F));
                                 Gfx.text(var0, var139, Ui.FB, var118, var126, var49, Col.alpha(var133, var47));
                                 float var144 = var126 + var49 + 2.0F * var11;
                                 int var148 = Col.alpha(-16777216, var47 * 0.7F);
                                 int var153 = Col.alpha(dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatBodyPalette, -460036), var47);

                                 for (int var158 = 0; var158 < var41.lineCount; var158++) {
                                    Gfx.text(var0, var41.lines[var158], var3, var111 + 0.5F, var144 + 0.6F, var48, var148);
                                    Gfx.text(var0, var41.lines[var158], var3, var111, var144, var48, var153);
                                    var144 += var50;
                                 }
                              } else if (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE) {
                                 float var99 = Math.min(var12, Math.max(92.0F * var11, var41.cachedMaxLineW + var33 * 2.0F + var53 + 10.0F * var11));
                                 float var104 = Math.min(var56 * 0.44F, 10.5F * var11);
                                 if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                                    DimensionUiFrames.drawFramedBox(
                                       var0,
                                       var1.streamFrame(),
                                       var60,
                                       var57,
                                       var99,
                                       var56,
                                       var104,
                                       var11,
                                       var47,
                                       var41.isPaid ? var41.platformColor : 0,
                                       ExtraHud.round(),
                                       false
                                    );
                                 } else {
                                    int var109 = ThemeRenderer.isGlassTheme()
                                       ? ThemeRenderer.getReGlassPanelTop()
                                       : Col.lerp(ThemeRenderer.getCardBg(), var41.platformColor, 0.1F);
                                    int var116 = ThemeRenderer.isGlassTheme() ? ThemeRenderer.getReGlassPanelBot() : ThemeRenderer.getPanelBgBottom();
                                    if (!Gfx.isUltraPerf()) {
                                       Gfx.shadow(var0, var60, var57, var99, var56, var104, 4.0F * var11, Col.alpha(-16777216, var47 * 0.28F));
                                    }

                                    Gfx.roundGradient(
                                       var0, var60, var57, var99, var56, var104, Col.alpha(var109, var47 * 0.94F), Col.alpha(var116, var47 * 0.96F)
                                    );
                                    if (!Gfx.isUltraPerf() && !var2.isFlat) {
                                       Gfx.roundGradient(
                                          var0,
                                          var60 + 0.9F,
                                          var57 + 0.7F,
                                          var99 - 1.8F,
                                          Math.min(var56 * 0.36F, 10.0F * var11),
                                          Math.max(2.0F, var104 - 1.0F),
                                          Col.alpha(654311423, var47),
                                          16777215
                                       );
                                    }

                                    int var124 = Col.lerp(ThemeRenderer.getBorder(), var41.platformColor, var41.isPaid ? 0.68F : 0.35F);
                                    Gfx.roundOutlineSpecular(
                                       var0,
                                       var60,
                                       var57,
                                       var99,
                                       var56,
                                       var104,
                                       0.85F,
                                       Col.alpha(Col.lerp(var124, -1, 0.2F), var47 * 0.94F),
                                       Col.alpha(var124, var47 * 0.88F),
                                       Col.alpha(var124, var47 * 0.72F),
                                       Col.alpha(var124, var47 * 0.62F)
                                    );
                                 }

                                 float var110 = var60 + var33 * 0.85F;
                                 float var117 = var57 + (var56 - var51) * 0.5F;
                                 ZymuImageTextureCache.drawAvatar2D(
                                    var0, var41.avatarUrl, var41.username, var41.platformColor, var110, var117, var51, var47, var19
                                 );
                                 Gfx.roundOutline(var0, var110, var117, var51, var51, var61, 0.7F, Col.alpha(var41.platformColor, var47 * 0.78F));
                                 float var125 = var110 + var51 + var52;
                                 float var130 = var125;
                                 float var138 = var57 + var34;
                                 Gfx.circle(var0, var130 + 2.0F * var11, var138 + var49 * 0.5F, 1.9F * var11, Col.alpha(var41.platformColor, var47));
                                 var130 += 5.5F * var11;
                                 if (!var41.roleBadge.isEmpty()) {
                                    float var142 = var41.cachedRoleBadgeW + 4.5F * var11;
                                    Gfx.round(
                                       var0, var130, var138 - 0.5F * var11, var142, 8.0F * var11, 4.0F * var11, Col.alpha(var41.roleColor, var47 * 0.25F)
                                    );
                                    Gfx.textCentered(
                                       var0,
                                       var41.roleBadge,
                                       Ui.FB,
                                       var130 + var142 * 0.5F,
                                       var138 + 0.8F * var11,
                                       5.0F * var11,
                                       Col.alpha(var41.roleColor, var47)
                                    );
                                    var130 += var142 + 3.0F * var11;
                                 }

                                 int var143 = dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatNamePalette, var41.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var41.roleColor);
                                 String var147 = var41.ellipsizeUser(var41.username, var49, Math.max(16.0F, var60 + var99 - var33 - var130));
                                 Gfx.text(var0, var147, Ui.FB, var130, var138, var49, Col.alpha(var143, var47));
                                 float var152 = var138 + var49 + 2.6F * var11;
                                 int var157 = Col.alpha(dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatBodyPalette, ThemeRenderer.getTextPrimary()), var47 * 0.96F);

                                 for (int var161 = 0; var161 < var41.lineCount; var161++) {
                                    Gfx.text(var0, var41.lines[var161], var3, var125, var152, var48, var157);
                                    var152 += var50;
                                 }
                              } else if (var16 == NebulaConfig.StreamChatUiStyle.NEON_TERMINAL) {
                                 int var98 = DimensionUiFrames.isThemed(var1.streamFrame())
                                    ? Col.lerp(DimensionUiFrames.accentColor(var1.streamFrame()), var41.platformColor, 0.38F)
                                    : Col.lerp(-16714284, var41.platformColor, 0.45F);
                                 Gfx.round(var0, var60, var57, var12, var56, 2.0F, Col.alpha(-351991794, var47));
                                 if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                                    DimensionUiFrames.drawFrameOverlay(
                                       var0,
                                       var1.streamFrame(),
                                       var60,
                                       var57,
                                       var12,
                                       var56,
                                       2.0F,
                                       var11,
                                       var47,
                                       var41.isPaid ? var41.platformColor : 0,
                                       true,
                                       false
                                    );
                                 } else {
                                    Gfx.roundOutline(var0, var60, var57, var12, var56, 2.0F, 0.9F, Col.alpha(var98, var47 * 0.92F));
                                    Gfx.rect(var0, var60, var57, 7.0F * var11, 1.3F, Col.alpha(var98, var47));
                                    Gfx.rect(var0, var60, var57, 1.3F, 7.0F * var11, Col.alpha(var98, var47));
                                    Gfx.rect(var0, var60 + var12 - 7.0F * var11, var57 + var56 - 1.3F, 7.0F * var11, 1.3F, Col.alpha(var98, var47));
                                 }

                                 float var103 = var60 + var33 * 0.85F;
                                 float var108 = var57 + (var56 - var51) * 0.5F;
                                 ZymuImageTextureCache.drawAvatar2D(var0, var41.avatarUrl, var41.username, var98, var103, var108, var51, var47, var19);
                                 Gfx.roundOutline(var0, var103, var108, var51, var51, var61, 0.7F, Col.alpha(var98, var47 * 0.85F));
                                 float var115 = var103 + var51 + var52;
                                 float var122 = var115;
                                 float var129 = var57 + var34;
                                 Gfx.text(var0, var41.cachedBracketTag, Ui.FB, var122, var129 + 0.3F * var11, 5.7F * var11, Col.alpha(var98, var47));
                                 var122 += var41.cachedBracketTagW + 3.5F * var11;
                                 if (!var41.amountLabel.isEmpty()) {
                                    float var136 = var41.cachedAmountW + 4.0F * var11;
                                    Gfx.text(
                                       var0,
                                       var41.amountLabel,
                                       Ui.FB,
                                       var60 + var12 - var33 - var136 + 2.0F * var11,
                                       var129 + 0.4F * var11,
                                       5.6F * var11,
                                       Col.alpha(-278748, var47)
                                    );
                                 }

                                 String var137 = var41.ellipsizeUser(var41.cachedNeonUser, var49, Math.max(20.0F, var60 + var12 - var33 - var122));
                                 Gfx.text(var0, var137, Ui.FB, var122, var129, var49, Col.alpha(dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatNamePalette, var41.isPaid ? -278748 : -13315175), var47));
                                 float var141 = var129 + var49 + 3.0F * var11;
                                 int var146 = Col.alpha(dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatBodyPalette, -1900552), var47 * 0.97F);

                                 for (int var151 = 0; var151 < var41.lineCount; var151++) {
                                    Gfx.text(var0, var41.lines[var151], var3, var115, var141, var48, var146);
                                    var141 += var50;
                                 }
                              } else {
                                 drawThemedBox(var0, var1, var2, var60, var57, var12, var56, var35, var47, var41.isPaid ? var41.platformColor : 0);
                                 Gfx.round(
                                    var0,
                                    var60 + 1.5F * var11,
                                    var57 + 3.0F * var11,
                                    1.8F * var11,
                                    var56 - 6.0F * var11,
                                    ThemeRenderer.radius(1.0F * var11, 0.5F),
                                    Col.alpha(var41.platformColor, var47)
                                 );
                                 float var62 = var60 + 5.5F * var11;
                                 float var63 = var57 + (var56 - var51) * 0.5F;
                                 ZymuImageTextureCache.drawAvatar2D(
                                    var0, var41.avatarUrl, var41.username, var41.platformColor, var62, var63, var51, var47, var19
                                 );
                                 Gfx.roundOutline(var0, var62, var63, var51, var51, var61, 0.7F, Col.alpha(var41.platformColor, var47 * 0.78F));
                                 float var64 = var62 + var51 + var52;
                                 float var65 = var64;
                                 float var66 = var57 + var34;
                                 String var67 = var41.platformTag;
                                 float var68 = var41.cachedPlatTagW + 5.5F * var11;
                                 float var69 = 8.4F * var11;
                                 float var70 = ThemeRenderer.radius(3.0F * var11, 1.5F);
                                 if (Gfx.isUltraPerf()) {
                                    Gfx.round(var0, var65, var66 - 0.5F * var11, var68, var69, var70, Col.alpha(var41.platformColor, var47 * 0.26F));
                                    Gfx.roundOutline(
                                       var0, var65, var66 - 0.5F * var11, var68, var69, var70, 0.5F, Col.alpha(var41.platformColor, var47 * 0.72F)
                                    );
                                 } else {
                                    Gfx.roundGradient(
                                       var0,
                                       var65,
                                       var66 - 0.5F * var11,
                                       var68,
                                       var69,
                                       var70,
                                       Col.alpha(Col.lerp(var41.platformColor, -1, 0.18F), var47 * 0.34F),
                                       Col.alpha(var41.platformColor, var47 * 0.18F)
                                    );
                                    Gfx.roundOutlineSpecular(
                                       var0,
                                       var65,
                                       var66 - 0.5F * var11,
                                       var68,
                                       var69,
                                       var70,
                                       0.55F,
                                       Col.alpha(Col.lerp(var41.platformColor, -1, 0.28F), var47 * 0.82F),
                                       Col.alpha(var41.platformColor, var47 * 0.72F),
                                       Col.alpha(var41.platformColor, var47 * 0.55F),
                                       Col.alpha(var41.platformColor, var47 * 0.45F)
                                    );
                                 }

                                 Gfx.textCentered(
                                    var0, var67, Ui.FB, var65 + var68 * 0.5F, var66 + 0.8F * var11, 5.4F * var11, Col.alpha(var41.platformColor, var47)
                                 );
                                 var65 += var68 + 3.5F * var11;
                                 if (!var41.roleBadge.isEmpty()) {
                                    float var71 = var41.cachedRoleBadgeW + 5.0F * var11;
                                    if (Gfx.isUltraPerf()) {
                                       Gfx.round(var0, var65, var66 - 0.5F * var11, var71, var69, var70, Col.alpha(var41.roleColor, var47 * 0.24F));
                                    } else {
                                       Gfx.roundGradient(
                                          var0,
                                          var65,
                                          var66 - 0.5F * var11,
                                          var71,
                                          var69,
                                          var70,
                                          Col.alpha(Col.lerp(var41.roleColor, -1, 0.16F), var47 * 0.3F),
                                          Col.alpha(var41.roleColor, var47 * 0.16F)
                                       );
                                       Gfx.roundOutline(var0, var65, var66 - 0.5F * var11, var71, var69, var70, 0.5F, Col.alpha(var41.roleColor, var47 * 0.55F));
                                    }

                                    Gfx.textCentered(
                                       var0,
                                       var41.roleBadge,
                                       Ui.FB,
                                       var65 + var71 * 0.5F,
                                       var66 + 0.9F * var11,
                                       5.2F * var11,
                                       Col.alpha(var41.roleColor, var47)
                                    );
                                    var65 += var71 + 3.5F * var11;
                                 }

                                 float var150 = var60 + var12 - var33 - var65;
                                 if (!var41.amountLabel.isEmpty()) {
                                    float var72 = var41.cachedAmountW + 4.0F * var11;
                                    Gfx.text(
                                       var0,
                                       var41.amountLabel,
                                       Ui.FB,
                                       var60 + var12 - var33 - var72 + 2.0F * var11,
                                       var66 + 0.5F * var11,
                                       5.6F * var11,
                                       Col.alpha(-680437, var47)
                                    );
                                    var150 -= var72 + 2.0F * var11;
                                 }

                                 if (var150 > 8.0F) {
                                    int var155 = dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatNamePalette, var41.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var41.roleColor);
                                    String var73 = var41.ellipsizeUser(var41.username, var49, var150);
                                    Gfx.text(var0, var73, Ui.FB, var65, var66, var49, Col.alpha(var155, var47));
                                 }

                                 float var156 = var66 + var49 + 3.2F * var11;
                                 int var160 = Col.alpha(dev.nebulamusicmusic.config.ChatColors.color(var1.streamChatBodyPalette, ThemeRenderer.getTextPrimary()), var47 * 0.96F);

                                 for (int var74 = 0; var74 < var41.lineCount; var74++) {
                                    Gfx.text(var0, var41.lines[var74], var3, var64, var156, var48, var160);
                                    var156 += var50;
                                 }
                              }

                              float var102 = var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE
                                 ? Math.min(var12, Math.max(92.0F * var11, var41.cachedMaxLineW + var33 * 2.0F + var53 + 10.0F * var11))
                                 : var12;
                              if (var23) {
                                 var41.lastX = var60;
                                 var41.lastY = var57;
                                 var41.lastW = var102;
                                 var41.lastH = var56;
                              }

                              if (var41.pinned) {
                                 float var107 = var16 == NebulaConfig.StreamChatUiStyle.NEON_TERMINAL
                                    ? 2.0F
                                    : (var16 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE ? Math.min(var56 * 0.44F, 10.5F * var11) : var35);
                                 Gfx.roundOutline(var0, var60, var57, var102, var56, var107, 1.05F, Col.alpha(ThemeRenderer.getAccent(), var47 * 0.92F));
                                 float var113 = 20.0F * var11;
                                 float var121 = 8.2F * var11;
                                 float var128 = var60 + var102 - var113 - 4.5F * var11;
                                 float var135 = var57 + 3.2F * var11;
                                 Gfx.round(
                                    var0,
                                    var128,
                                    var135,
                                    var113,
                                    var121,
                                    ThemeRenderer.radius(3.0F * var11, 1.5F),
                                    Col.alpha(ThemeRenderer.getAccent(), var47 * 0.28F)
                                 );
                                 Gfx.roundOutline(
                                    var0,
                                    var128,
                                    var135,
                                    var113,
                                    var121,
                                    ThemeRenderer.radius(3.0F * var11, 1.5F),
                                    0.5F,
                                    Col.alpha(ThemeRenderer.getAccent(), var47 * 0.85F)
                                 );
                                 Gfx.textCentered(
                                    var0,
                                    "PIN",
                                    Ui.FB,
                                    var128 + var113 * 0.5F,
                                    var135 + 1.2F * var11,
                                    4.9F * var11,
                                    Col.alpha(ThemeRenderer.getAccent(), var47)
                                 );
                              }

                              if (var86) {
                                 var31 += var56 + var32;
                              } else {
                                 var30 -= var56 + var32;
                              }
                           }
                        }
                     }
                  }
               } finally {
                  var0.method_44380();
               }
            }
         }
      }
   }

   private static void renderAlertBanner2D(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      float var10 = Math.max(0.5F, Math.min(2.0F, var1.streamAlertScale));
      float var11 = Math.min(var4 * 0.56F, 224.0F * var10);
      float var12 = 38.0F * var10;
      float var13 = place(var1.streamAlertX, (var4 - var11) * 0.5F, var11, var4);
      float var14 = place(var1.streamAlertY, 34.0F, var12, var5);
      BOX[1][0] = var13;
      BOX[1][1] = var14;
      BOX[1][2] = var11;
      BOX[1][3] = var12;
      boolean var15 = ALERT.active && var6 - ALERT.createdAtMs < 5200L;
      if (!var15) {
         ALERT.active = false;
      }

      boolean var16 = FEEDBACK.active && var6 - FEEDBACK.createdAtMs < 4200L;
      if (!var16) {
         FEEDBACK.active = false;
      }

      if (var15 || var9) {
         long var17 = var15 ? Math.max(0L, var6 - ALERT.createdAtMs) : 0L;
         float var19 = 1.0F;
         if (var15 && var17 > 4500L) {
            var19 = Math.max(0.0F, 1.0F - (float)(var17 - 4500L) / 700.0F);
         }

         ALERT.popAnim = var15 ? Anim.approach(ALERT.popAnim, 1.0F, 13.0F) : 1.0F;
         float var20 = Anim.easeOutBack(Math.min(1.0F, ALERT.popAnim));
         float var21 = var8 * var19 * Math.min(1.0F, ALERT.popAnim * 1.4F);
         String var22 = var15 ? ALERT.kind.label.toUpperCase() : "SAWERIA";
         int var23 = var15
            ? (
               ALERT.kind == StreamAlertEvent.AlertKind.SAWERIA_DONATION
                  ? -680437
                  : (
                     ALERT.kind == StreamAlertEvent.AlertKind.SOCIABUZZ_DONATION
                        ? -8996822
                        : (ALERT.platform != null ? ALERT.platform.accentColor : ThemeRenderer.getAccent())
                  )
            )
            : -680437;
         String var24 = var15 ? ALERT.sender : "@donatur_baik";
         String var25 = var15 ? ALERT.headline : "Rp 50.000";
         String var26 = var15 ? ALERT.message : "Semangat main Minecraft & live-nya!";
         float var27 = var11 * (0.94F + 0.06F * var20);
         float var28 = var12 * (0.94F + 0.06F * var20);
         float var29 = var13 + (var11 - var27) * 0.5F;
         float var30 = var14 + (var12 - var28) * 0.5F - (1.0F - var20) * 8.0F * var10;
         float var31 = ThemeRenderer.radius(10.0F * var10, 3.0F);
         NebulaConfig.ChatBubbleTheme var32 = var1.bubbleTheme();
         boolean var33 = var32 != NebulaConfig.ChatBubbleTheme.DEFAULT;
         if (!var33) {
            if (!Gfx.isUltraPerf()) {
               Gfx.glow(var0, var29, var30, var27, var28, var31, 5.0F * var10, Col.alpha(var23, var21 * 0.25F));
            }

            drawThemedBox(var0, var1, var2, var29, var30, var27, var28, var31, var21, var23);
            float var46 = Gfx.textWidth(var22, Ui.FB, 5.6F * var10) + 8.0F * var10;
            float var48 = ThemeRenderer.radius(4.0F * var10, 1.5F);
            if (Gfx.isUltraPerf()) {
               Gfx.round(var0, var29 + 8.0F * var10, var30 + 6.5F * var10, var46, 10.0F * var10, var48, Col.alpha(var23, var21 * 0.28F));
               Gfx.roundOutline(var0, var29 + 8.0F * var10, var30 + 6.5F * var10, var46, 10.0F * var10, var48, 0.6F, Col.alpha(var23, var21 * 0.85F));
            } else {
               Gfx.roundGradient(
                  var0,
                  var29 + 8.0F * var10,
                  var30 + 6.5F * var10,
                  var46,
                  10.0F * var10,
                  var48,
                  Col.alpha(Col.lerp(var23, -1, 0.22F), var21 * 0.36F),
                  Col.alpha(var23, var21 * 0.18F)
               );
               Gfx.roundOutlineSpecular(
                  var0,
                  var29 + 8.0F * var10,
                  var30 + 6.5F * var10,
                  var46,
                  10.0F * var10,
                  var48,
                  0.65F,
                  Col.alpha(Col.lerp(var23, -1, 0.3F), var21 * 0.92F),
                  Col.alpha(var23, var21 * 0.82F),
                  Col.alpha(var23, var21 * 0.65F),
                  Col.alpha(var23, var21 * 0.55F)
               );
            }

            Gfx.textCentered(var0, var22, Ui.FB, var29 + 8.0F * var10 + var46 * 0.5F, var30 + 8.3F * var10, 5.6F * var10, Col.alpha(var23, var21));
            float var50 = Gfx.textWidth(var25, Ui.FB, 8.2F * var10);
            Gfx.text(var0, var25, Ui.FB, var29 + var27 - 9.0F * var10 - var50, var30 + 7.2F * var10, 8.2F * var10, Col.alpha(var23, var21));
            float var52 = 0.0F;
            if (var2 == UiTheme.FOX_GLASS) {
               float var54 = FoxCollabArt.measureCollabBadgeW("Nebula × Ozy");
               if (var27 - var46 - var50 - 34.0F * var10 > var54 + 32.0F) {
                  FoxCollabArt.drawCollabBadge(var0, var29 + 11.0F * var10 + var46, var30 + 5.5F * var10, 12.0F, "Nebula × Ozy", var21);
                  var52 = var54 + 4.0F;
               }
            }

            float var55 = Math.max(20.0F, var27 - var46 - var50 - 26.0F * var10 - var52);
            String var57 = Gfx.ellipsize(var24, Ui.FB, 8.0F * var10, var55);
            Gfx.text(
               var0, var57, Ui.FB, var29 + 12.0F * var10 + var46 + var52, var30 + 7.2F * var10, 8.0F * var10, Col.alpha(ThemeRenderer.getTextPrimary(), var21)
            );
            String var59 = Gfx.ellipsize(var26.isEmpty() ? "Terima kasih dukungannya!" : var26, var3, 7.0F * var10, var27 - 18.0F * var10);
            Gfx.text(var0, var59, var3, var29 + 9.0F * var10, var30 + 22.0F * var10, 7.0F * var10, Col.alpha(ThemeRenderer.getTextMuted(), var21 * 0.95F));
         } else {
            ZymuImageTextureCache.drawThemedBubbleCard2D(var0, var32, true, var29, var30, var27, var28, var21);
            float var34 = 24.0F * var10;
            float var35 = var29 + 8.5F * var10;
            float var36 = var30 + (var28 - var34) * 0.5F;
            String var37 = var15 && ALERT.platform != null ? ALERT.platform.shortTag : "SW";
            drawThemedAvatarWithBadge2D(
               var0, "", var24, var37, var23, var32, true, var1.avatarShape() == NebulaConfig.ChatAvatarShape.SQUARE, var35, var36, var34, var21
            );
            float var38 = var35 + var34 + 7.5F * var10;
            int var39 = var32.ordinal();
            int var40 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.donationHeaderRgb(var39), var21);
            int var41 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.bodyRgb(var39, true), var21);
            int var42 = Col.alpha(0xFF000000 | ChatBubbleThemeArt.textShadowRgb(var39, true), var21 * 0.8F);
            String var43 = var22 + " " + var25 + " | " + var24;
            String var44 = Gfx.ellipsize(var43, Ui.FB, 7.2F * var10, Math.max(24.0F, var29 + var27 - 14.0F * var10 - var38));
            Gfx.text(var0, var44, Ui.FB, var38 + 0.5F, var30 + 8.6F * var10, 7.2F * var10, var42);
            Gfx.text(var0, var44, Ui.FB, var38, var30 + 8.0F * var10, 7.2F * var10, var40);
            String var45 = Gfx.ellipsize(
               var26.isEmpty() ? "Terima kasih dukungannya!" : var26, var3, 6.8F * var10, Math.max(24.0F, var29 + var27 - 14.0F * var10 - var38)
            );
            Gfx.text(var0, var45, var3, var38 + 0.5F, var30 + 21.6F * var10, 6.8F * var10, var42);
            Gfx.text(var0, var45, var3, var38, var30 + 21.0F * var10, 6.8F * var10, var41);
            drawThemeAmbientParticles2D(var0, var32, true, var29, var30, var27, var28, var6, var21, 99);
         }

         float var47 = Anim.dt();
         float var49 = var29 + var27 * 0.5F;
         float var51 = var30 + var28 * 0.5F;

         for (int var53 = 0; var53 < 12; var53++) {
            StreamHudRenderer.SparkleSlot var56 = SPARKLES[var53];
            if (var56.active) {
               var56.age += var47;
               if (var56.age >= var56.life) {
                  var56.active = false;
               } else {
                  float var58 = (1.0F - var56.age / var56.life) * var21;
                  float var60 = var49 + var56.x * var27 * 0.5F + var56.vx * var56.age * var10;
                  float var61 = var51 + var56.y * var28 * 0.5F + var56.vy * var56.age * var10;
                  Gfx.textCentered(var0, "✦", Ui.FB, var60, var61, var56.size * var10, Col.alpha(var56.color, var58));
               }
            }
         }
      }

      if (var16 && (!FEEDBACK.rejected || !TopBar.isShowingStreamNotice())) {
         renderFeedbackToast2D(var0, var1, var2, var3, var4, var5, var6, var8, var15 || var9);
      }
   }

   private static void renderFeedbackToast2D(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
      float var10 = Math.max(0.5F, Math.min(2.0F, var1.streamAlertScale));
      float var11 = Math.min(var4 * 0.62F, 236.0F * var10);
      float var12 = 38.0F * var10;
      float var13 = place(var1.streamAlertX, (var4 - var11) * 0.5F, var11, var4);
      float var14 = place(var1.streamAlertY, 34.0F, var12, var5);
      long var15 = Math.max(0L, var6 - FEEDBACK.createdAtMs);
      float var17 = var15 > 3600L ? Math.max(0.0F, 1.0F - (float)(var15 - 3600L) / 600.0F) : 1.0F;
      FEEDBACK.popAnim = Anim.approach(FEEDBACK.popAnim, 1.0F, 14.0F);
      float var18 = var8 * var17 * FEEDBACK.popAnim;
      if (var18 > 0.02F) {
         float var19 = 6.8F * var10;
         String var20 = Gfx.ellipsize(FEEDBACK.message, var3, var19, var11 - 18.0F * var10);
         float var21 = Math.min(var11, Gfx.textWidth(var20, var3, var19) + 20.0F * var10);
         float var22 = 17.0F * var10;
         float var23 = var13 + (var11 - var21) * 0.5F;
         float var24 = var9 ? var14 + var12 + 5.0F * var10 : var14;
         int var25 = FEEDBACK.rejected ? -1096636 : (FEEDBACK.accepted ? ThemeRenderer.getAccent() : ThemeRenderer.getAccentSecondary());
         float var26 = ThemeRenderer.radius(var22 * 0.5F, 2.5F);
         drawThemedBox(var0, var1, var2, var23, var24, var21, var22, var26, var18, var25);
         Gfx.textCentered(
            var0, var20, var3, var23 + var21 * 0.5F, var24 + (var22 - var19) * 0.5F - 0.2F, var19, Col.alpha(ThemeRenderer.getTextPrimary(), var18)
         );
      }
   }

   private static void renderRequesterBadge2D(class_332 var0, NebulaConfig var1, UiTheme var2, String var3, int var4, int var5, float var6, boolean var7) {
      StreamRequestManager var8 = StreamBridgeManager.get().requests();
      boolean var9 = var8 != null && var8.hasActiveRequest();
      if (!var9 && !var7) {
         clearBox(2);
      } else {
         if (var9) {
            String var10 = var8.currentRequesterName();
            StreamPlatform var13 = var8.currentRequesterPlatform();
            String var11 = var13 != null ? var13.shortTag : "SR";
            int var12 = var13 != null ? var13.accentColor : ThemeRenderer.getAccent();
            String var14 = var11 + "|" + var10;
            if (!var14.equals(lastReqKey)) {
               lastReqKey = var14;
               String var15 = var10.startsWith("@") ? var10 : "@" + var10;
               cachedReqLabel = "♪ Req: " + var15;
               cachedReqTag = var11;
               cachedReqColor = var12;
            }
         } else {
            cachedReqLabel = "♪ Req: @alya_mc";
            cachedReqTag = "TT";
            cachedReqColor = StreamPlatform.TIKTOK.accentColor;
         }

         float var26 = Math.max(0.5F, Math.min(2.0F, var1.streamRequesterScale));
         float var27 = 6.9F * var26;
         if (!cachedReqLabel.equals(cachedReqMeasureLabel) || !cachedReqTag.equals(cachedReqMeasureTag) || Math.abs(var26 - cachedReqMeasureSc) > 1.0E-4F) {
            cachedReqMeasureLabel = cachedReqLabel;
            cachedReqMeasureTag = cachedReqTag;
            cachedReqMeasureSc = var26;
            cachedReqTagW = Gfx.textWidth(cachedReqTag, Ui.FB, 5.4F * var26);
            cachedReqTextW = Gfx.textWidth(cachedReqLabel, Ui.FB, var27);
            cachedReqEllMaxW = -1.0F;
         }

         float var28 = cachedReqTagW + 6.0F * var26;
         float var16 = cachedReqTextW;
         float var17 = Math.min(var4 * 0.55F, var28 + var16 + 18.0F * var26);
         float var18 = 16.5F * var26;
         float var19 = place(var1.streamRequesterX, (var4 - var17) * 0.5F, var17, var4);
         float var20 = place(var1.streamRequesterY, 24.0F, var18, var5);
         BOX[2][0] = var19;
         BOX[2][1] = var20;
         BOX[2][2] = var17;
         BOX[2][3] = var18;
         float var21 = ThemeRenderer.radius(var18 * 0.5F, 2.5F);
         drawThemedBox(var0, var1, var2, var19, var20, var17, var18, var21, var6, cachedReqColor);
         float var22 = 9.0F * var26;
         float var23 = var20 + (var18 - var22) * 0.5F;
         float var24 = ThemeRenderer.radius(var22 * 0.5F, 1.5F);
         if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var19 + 5.5F * var26, var23, var28, var22, var24, Col.alpha(cachedReqColor, var6 * 0.25F));
         } else {
            Gfx.roundGradient(
               var0,
               var19 + 5.5F * var26,
               var23,
               var28,
               var22,
               var24,
               Col.alpha(Col.lerp(cachedReqColor, -1, 0.2F), var6 * 0.34F),
               Col.alpha(cachedReqColor, var6 * 0.18F)
            );
            Gfx.roundOutlineSpecular(
               var0,
               var19 + 5.5F * var26,
               var23,
               var28,
               var22,
               var24,
               0.55F,
               Col.alpha(Col.lerp(cachedReqColor, -1, 0.28F), var6 * 0.85F),
               Col.alpha(cachedReqColor, var6 * 0.72F),
               Col.alpha(cachedReqColor, var6 * 0.55F),
               Col.alpha(cachedReqColor, var6 * 0.45F)
            );
         }

         Gfx.textCentered(
            var0,
            cachedReqTag,
            Ui.FB,
            var19 + 5.5F * var26 + var28 * 0.5F,
            var23 + (var22 - 5.4F * var26) * 0.5F - 0.1F,
            5.4F * var26,
            Col.alpha(cachedReqColor, var6)
         );
         float var25 = var17 - var28 - 14.0F * var26;
         if (!cachedReqLabel.equals(cachedReqEllLabel) || Math.abs(var25 - cachedReqEllMaxW) > 0.25F) {
            cachedReqEllLabel = cachedReqLabel;
            cachedReqEllMaxW = var25;
            cachedReqEllResult = Gfx.ellipsize(cachedReqLabel, Ui.FB, var27, var25);
         }

         Gfx.text(
            var0,
            cachedReqEllResult,
            Ui.FB,
            var19 + 9.5F * var26 + var28,
            var20 + (var18 - var27) * 0.5F - 0.2F,
            var27,
            Col.alpha(ThemeRenderer.getTextPrimary(), var6)
         );
      }
   }

   public static void renderWorld3D(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null && var2.enabled && var2.streamChatHud && var2.streamChat3dMode && !Hud.hideForScreenshot) {
         if (StreamBridgeManager.get().isActivated() && var2.streamBridgeEnabled) {
            tickPipeline();
            class_310 var3 = class_310.method_1551();
            if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               long var4 = System.currentTimeMillis();
               long var6 = getChatTtlMs();
               int var8 = 0;

               for (int var9 = 0; var9 < 8 && var8 < 4; var9++) {
                  StreamHudRenderer.ChatSlot var10 = CHATS[var9];
                  if (!var10.active || !var10.pinned && var10.activeLifeMs >= var6) {
                     var10.active = false;
                     var10.pinned = false;
                  } else {
                     var8++;
                  }
               }

               if (var8 == 0) {
                  anchorInit = false;
               } else {
                  class_4184 var49 = var3.field_1773.method_19418();
                  class_243 var50 = var49.method_71156();
                  class_327 var11 = var3.field_1772;
                  Matrix4f var12 = var0.method_23760().method_23761();
                  Proj.dir(Proj.yaw - 26.0F, Proj.pitch * 0.25F, DIR_BUF);
                  double[] var13 = DIR_BUF;
                  double var14 = Proj.cx + var13[0] * 3.15;
                  double var16 = Proj.cy + 0.15 + var13[1] * 2.2;
                  double var18 = Proj.cz + var13[2] * 3.15;
                  if (!anchorInit) {
                     anchorX = var14;
                     anchorY = var16;
                     anchorZ = var18;
                     anchorInit = true;
                  } else {
                     float var20 = Math.min(1.0F, Anim.dt() * 7.5F);
                     anchorX = anchorX + (var14 - anchorX) * var20;
                     anchorY = anchorY + (var16 - anchorY) * var20;
                     anchorZ = anchorZ + (var18 - anchorZ) * var20;
                  }

                  double var51 = var50.field_1352 - anchorX;
                  double var22 = var50.field_1351 - anchorY;
                  double var24 = var50.field_1350 - anchorZ;
                  double var26 = Math.sqrt(var51 * var51 + var24 * var24);
                  float var28 = var26 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var51, var24);
                  float var29 = var26 < 1.0E-4 ? 0.0F : Math.max(-0.6F, Math.min(0.6F, (float)Math.atan2(-var22, var26)));
                  BILLBOARD_Q.rotationYXZ(var28, var29, 0.0F);
                  PANEL_MAT.set(var12);
                  PANEL_MAT.translate((float)(anchorX - var50.field_1352), (float)(anchorY - var50.field_1351), (float)(anchorZ - var50.field_1350));
                  PANEL_MAT.rotate(BILLBOARD_Q);
                  float var30 = 0.014F * Math.max(0.55F, Math.min(1.9F, var2.streamChatScale));
                  UiTheme var31 = ThemeRenderer.getTheme();
                  float var32 = Math.max(0.25F, Math.min(1.0F, var2.streamHudOpacity));
                  int var33 = ThemeRenderer.getPanelBg() & 16777215;
                  int var34 = Math.max(24, Math.min(255, (int)(var32 * 240.0F)));
                  int var35 = Math.max(16, Math.min(210, (int)(var32 * 175.0F))) << 24 | var33;
                  LINE_MAT.set(PANEL_MAT);
                  LINE_MAT.scale(var30, -var30, var30);
                  var11.method_27522(
                     WORLD_HDR_COMP,
                     -55.0F,
                     -12.0F,
                     var34 << 24 | ThemeRenderer.getAccent() & 16777215,
                     false,
                     LINE_MAT,
                     (class_4597)var1,
                     class_6415.field_33993,
                     var35,
                     15728880
                  );
                  float var36 = 2.0F;
                  int var37 = 0;

                  for (int var38 = 7; var38 >= 0 && var37 < 4; var38--) {
                     StreamHudRenderer.ChatSlot var39 = CHATS[var38];
                     if (var39.active) {
                        long var40 = Math.max(0L, var4 - var39.createdAtMs);
                        if (var40 < var6) {
                           float var42 = var40 > var6 - 850L ? Math.max(0.0F, 1.0F - (float)(var40 - (var6 - 850L)) / 850.0F) : 1.0F;
                           float var43 = var32 * var42;
                           int var44 = Math.max(20, Math.min(255, (int)(var43 * 255.0F)));
                           int var45 = Math.max(14, Math.min(205, (int)(var43 * 170.0F)));
                           if (var44 >= 24) {
                              int var46 = var45 << 24 | var33;
                              float var47 = -55.0F;
                              if (var39.worldPlatComp != null) {
                                 var11.method_27522(
                                    var39.worldPlatComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var39.platformColor & 16777215,
                                    false,
                                    LINE_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var46,
                                    15728880
                                 );
                                 var47 += var11.method_1727(var39.worldPlatStr);
                              }

                              if (var39.worldRoleComp != null) {
                                 var11.method_27522(
                                    var39.worldRoleComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var39.roleColor & 16777215,
                                    false,
                                    LINE_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var46,
                                    15728880
                                 );
                                 var47 += var11.method_1727(var39.worldRoleStr);
                              }

                              if (var39.worldUserComp != null) {
                                 int var48 = var39.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var39.roleColor;
                                 var11.method_27522(
                                    var39.worldUserComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var48 & 16777215,
                                    false,
                                    LINE_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var46,
                                    15728880
                                 );
                              }

                              var36 += 10.5F;
                              if (var39.worldBodyComp != null) {
                                 var11.method_27522(
                                    var39.worldBodyComp,
                                    -52.0F,
                                    var36,
                                    var44 << 24 | ThemeRenderer.getTextPrimary() & 16777215,
                                    false,
                                    LINE_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var46,
                                    15728880
                                 );
                                 var36 += 12.0F;
                              }

                              var37++;
                           }
                        }
                     }
                  }

                  if (var1 instanceof class_4598 var52) {
                     var52.method_22993();
                  }
               }
            }
         } else {
            anchorInit = false;
         }
      }
   }

   public static void drawThemedAvatarWithBadge2D(
      class_332 var0,
      String var1,
      String var2,
      String var3,
      int var4,
      NebulaConfig.ChatBubbleTheme var5,
      boolean var6,
      boolean var7,
      float var8,
      float var9,
      float var10,
      float var11
   ) {
      ZymuImageTextureCache.drawAvatar2D(var0, var1, var2, var4, var8, var9, var10, var11, var7);
      if (var5 != null && var5 != NebulaConfig.ChatBubbleTheme.DEFAULT) {
         ZymuImageTextureCache.drawAvatarFrame2D(var0, var5, var6, var7, var8, var9, var10, var11);
      } else {
         float var12 = var7 ? Math.max(2.0F, var10 * 0.17F) : var10 * 0.5F;
         Gfx.roundOutline(var0, var8, var9, var10, var10, var12, 0.7F, Col.alpha(var4, var11 * 0.78F));
      }

      float var17 = Math.max(7.0F, var10 * 0.36F);
      float var13 = var8 + var10 - var17 + 1.0F;
      float var14 = var9 + var10 - var17 + 1.0F;
      Gfx.round(var0, var13, var14, var17, var17, var17 * 0.5F, Col.alpha(-15788246, var11 * 0.95F));
      Gfx.roundOutline(var0, var13, var14, var17, var17, var17 * 0.5F, 0.6F, Col.alpha(var4, var11 * 0.95F));
      String var15 = var3 != null && !var3.isEmpty() ? var3.substring(0, 1) : "L";
      float var16 = Math.max(3.8F, var17 * 0.56F);
      Gfx.textCentered(var0, var15, Ui.FB, var13 + var17 * 0.5F, var14 + (var17 - var16) * 0.5F - 0.1F, var16, Col.alpha(-1, var11));
   }

   public static void drawThemeAmbientParticles2D(
      class_332 var0, NebulaConfig.ChatBubbleTheme var1, boolean var2, float var3, float var4, float var5, float var6, long var7, float var9, int var10
   ) {
      if (var1 != null && var1 != NebulaConfig.ChatBubbleTheme.DEFAULT && !Gfx.isUltraPerf() && !(var9 <= 0.08F)) {
         int var11 = var1.ordinal();
         int var12 = ChatBubbleThemeArt.particleRgb(var11, var2);
         double var13 = var7 % 12000L * 0.001;
         byte var15 = 4;

         for (int var16 = 0; var16 < var15; var16++) {
            float var17 = (float)((var13 * 0.55 + var10 * 0.27 + var16 * 0.25) % 1.0);
            float var18 = 0.22F + 0.68F * (float)Math.abs(Math.sin(var10 * 1.3 + var16 * 2.17));
            float var19;
            float var20;
            float var21;
            float var22;
            if (var1 == NebulaConfig.ChatBubbleTheme.CHRISTMAS) {
               var19 = var3 + var5 * var18 + (float)Math.sin(var13 * 2.2 + var16 * 1.9 + var10) * 3.0F;
               var20 = var4 - 2.0F + var17 * (var6 + 4.0F);
               var21 = (float)Math.sin(var17 * Math.PI) * var9 * 0.72F;
               var22 = var2 ? 1.1F : 1.25F;
            } else if (var1 == NebulaConfig.ChatBubbleTheme.BEACH) {
               var19 = var3 + var5 * var18 + (float)Math.sin(var13 * 2.6 + var16 * 1.7 + var10) * 2.5F;
               var20 = var4 + var6 + 1.0F - var17 * (var6 + 5.0F);
               var21 = (float)Math.sin(var17 * Math.PI) * var9 * 0.65F;
               var22 = 1.4F;
            } else {
               var19 = var3 + var5 * var18 + (float)Math.cos(var13 * 1.9 + var16 * 2.4 + var10) * 3.5F;
               var20 = var4 + var6 * (0.18F + 0.64F * (float)((var16 * 0.31 + var10 * 0.13) % 1.0)) + (float)Math.sin(var13 * 2.4 + var16) * 2.6F;
               var21 = (0.35F + 0.55F * (float)Math.abs(Math.sin(var13 * 3.1 + var16 * 1.8))) * var9 * 0.72F;
               var22 = 1.15F;
            }

            if (!(var21 <= 0.04F)) {
               if (var1 == NebulaConfig.ChatBubbleTheme.BEACH && !var2) {
                  Gfx.roundOutline(var0, var19 - var22, var20 - var22, var22 * 2.0F, var22 * 2.0F, var22, 0.55F, Col.alpha(0xFF000000 | var12, var21));
               } else {
                  Gfx.circle(var0, var19, var20, var22, Col.alpha(0xFF000000 | var12, var21));
               }
            }
         }
      }
   }

   static void drawThemedBox(class_332 var0, NebulaConfig var1, UiTheme var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
      if (var1 != null && DimensionUiFrames.isThemed(var1.streamFrame())) {
         DimensionUiFrames.drawFramedBox(var0, var1.streamFrame(), var3, var4, var5, var6, var7, 1.0F, var8, var9, ExtraHud.round(), false);
      } else if (ThemeRenderer.isGlassTheme()) {
         int var15 = ThemeRenderer.getReGlassPanelTop();
         int var11 = ThemeRenderer.getReGlassPanelBot();
         if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var3, var4, var5, var6, var7, Col.alpha(var15, var8));
            int var12 = var9 != 0 ? Col.lerp(ThemeRenderer.getBorder(), var9, 0.55F) : ThemeRenderer.getBorder();
            Gfx.roundOutline(var0, var3, var4, var5, var6, var7, 0.8F, Col.alpha(var12, var8 * 0.9F));
         } else {
            Gfx.shadow(var0, var3, var4, var5, var6, var7, 4.5F, Col.alpha(-16777216, var8 * 0.28F));
            Gfx.roundGradient(var0, var3, var4, var5, var6, var7, Col.alpha(var15, var8), Col.alpha(var11, var8));
            if (var5 > 14.0F && var6 > 8.0F) {
               Gfx.roundGradient(
                  var0,
                  var3 + 0.9F,
                  var4 + 0.7F,
                  var5 - 1.8F,
                  Math.min(var6 * 0.4F, 13.0F),
                  Math.max(2.0F, var7 - 1.0F),
                  Col.alpha(ThemeRenderer.isReGlassLight() ? 956301311 : 654311423, var8),
                  16777215
               );
            }

            int var16 = var9 != 0 ? Col.lerp(ThemeRenderer.getReGlassRimTL(), var9, 0.35F) : ThemeRenderer.getReGlassRimTL();
            int var13 = var9 != 0 ? Col.lerp(ThemeRenderer.getReGlassRimTR(), var9, 0.55F) : ThemeRenderer.getReGlassRimTR();
            Gfx.roundOutlineSpecular(
               var0,
               var3,
               var4,
               var5,
               var6,
               var7,
               0.9F,
               Col.alpha(var16, var8),
               Col.alpha(var13, var8),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var8),
               Col.alpha(ThemeRenderer.getReGlassRimBR(), var8)
            );
            if (SeasonalUiArt.isSeasonal(var2)) {
               SeasonalUiArt.drawPanelDecor(var0, var2, var3, var4, var5, var6, var7, var8 * 0.95F, var6 < 34.0F);
            }
         }
      } else if (var2 == UiTheme.TERMINAL) {
         Gfx.round(var0, var3, var4, var5, var6, Math.min(var7, 2.5F), Col.alpha(ThemeRenderer.getPanelBg(), var8 * 0.95F));
         int var14 = var9 != 0 ? var9 : ThemeRenderer.getBorder();
         Gfx.roundOutline(var0, var3, var4, var5, var6, Math.min(var7, 2.5F), 0.85F, Col.alpha(var14, var8));
      } else {
         if (!Gfx.isUltraPerf()) {
            Gfx.shadow(var0, var3, var4, var5, var6, var7, 4.5F, Col.alpha(-16777216, var8 * 0.3F));
         }

         Gfx.roundGradient(
            var0, var3, var4, var5, var6, var7, Col.alpha(ThemeRenderer.getPanelBg(), var8 * 0.95F), Col.alpha(ThemeRenderer.getPanelBgBottom(), var8 * 0.96F)
         );
         if (!Gfx.isUltraPerf() && !var2.isFlat && var5 > 14.0F && var6 > 8.0F) {
            Gfx.roundGradient(
               var0, var3 + 0.9F, var4 + 0.7F, var5 - 1.8F, Math.min(var6 * 0.36F, 11.0F), Math.max(2.0F, var7 - 1.0F), Col.alpha(486539263, var8), 16777215
            );
         }

         int var10 = var9 != 0 ? Col.lerp(ThemeRenderer.getBorder(), var9, 0.6F) : ThemeRenderer.getBorder();
         if (Gfx.isUltraPerf()) {
            Gfx.roundOutline(var0, var3, var4, var5, var6, var7, 0.75F, Col.alpha(var10, var8 * 0.92F));
         } else {
            Gfx.roundOutlineSpecular(
               var0,
               var3,
               var4,
               var5,
               var6,
               var7,
               0.82F,
               Col.alpha(Col.lerp(var10, -1, var2.isFlat ? 0.0F : 0.22F), var8 * 0.95F),
               Col.alpha(var10, var8 * 0.86F),
               Col.alpha(var10, var8 * 0.72F),
               Col.alpha(Col.lerp(var10, -16777216, 0.25F), var8 * 0.64F)
            );
         }
      }
      // Stream-only accent rail: follow the active Nebula palette without
      // changing the shared client theme or overriding explicit frame styles.
      if (var1 != null && !DimensionUiFrames.isThemed(var1.streamFrame()) && var5 > 24.0F && var6 > 12.0F) {
         int accent = dev.nebulamusicmusic.gui.NebulaSkin.getAccent();
         float railH = Math.min(14.0F, var6 - 6.0F);
         Gfx.round(var0, var3 + 2.0F, var4 + 3.0F, 1.5F, railH, 0.75F, Col.alpha(accent, var8 * 0.78F));
      }
   }

   static String resolveFont(NebulaConfig var0) {
      if (var0 != null && !var0.hudRound) {
         return "minecraft";
      } else {
         return var0 != null && var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
      }
   }

   static float place(float var0, float var1, float var2, float var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   static void clearBox(int var0) {
      if (var0 >= 0 && var0 < BOX.length) {
         BOX[var0][0] = 0.0F;
         BOX[var0][1] = 0.0F;
         BOX[var0][2] = 0.0F;
         BOX[var0][3] = 0.0F;
      }
   }

   public static long hitTestChatRow2D(double var0, double var2) {
      NebulaConfig var4 = ConfigManager.get();
      if (var4 != null && var4.chatUiStyle() != NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D) {
         for (int var5 = 0; var5 < 8; var5++) {
            StreamHudRenderer.ChatSlot var6 = CHATS[var5];
            if (var6.active
               && !(var6.lastW <= 1.0F)
               && !(var6.lastH <= 1.0F)
               && var0 >= var6.lastX
               && var0 < var6.lastX + var6.lastW
               && var2 >= var6.lastY
               && var2 < var6.lastY + var6.lastH) {
               return var6.rowId;
            }
         }

         return -1L;
      } else {
         return -1L;
      }
   }

   public static int togglePinChatRow2D(long var0) {
      if (var0 <= 0L) {
         return -1;
      }

      NebulaConfig var2 = ConfigManager.get();
      int var3 = ChatBubble3dManager.clampMaxPinned(var2 != null ? var2.chatBubble3dMaxPinned : 3);
      StreamHudRenderer.ChatSlot var4 = null;
      int var5 = 0;

      for (int var6 = 0; var6 < 8; var6++) {
         StreamHudRenderer.ChatSlot var7 = CHATS[var6];
         if (!var7.active) {
            var7.pinned = false;
         } else {
            if (var7.rowId == var0) {
               var4 = var7;
            }

            if (var7.pinned) {
               var5++;
            }
         }
      }

      if (var4 == null) {
         return -1;
      } else {
         long var9 = System.currentTimeMillis();
         var4.lastTickMs = var9;
         class_310 var8 = class_310.method_1551();
         if (var4.pinned) {
            var4.pinned = false;
            pushSystemInfo(Ui.tr("lyricszymu.stream.pin_removed"));
            ChatBubble3dInteraction.playFeedbackSound(var8, 1.05F, 0.34F);
            return 0;
         } else if (var5 >= var3) {
            pushSystemWarning(Ui.tr("lyricszymu.stream.pin_limit", var5, var3));
            ChatBubble3dInteraction.playFeedbackSound(var8, 0.72F, 0.32F);
            return -2;
         } else {
            var4.pinned = true;
            pushSystemInfo(Ui.tr("lyricszymu.stream.pin_added", var5 + 1, var3));
            ChatBubble3dInteraction.playFeedbackSound(var8, 1.55F, 0.36F);
            return 1;
         }
      }
   }

   private static void clearChatHitboxes() {
      for (int var0 = 0; var0 < 8; var0++) {
         CHATS[var0].lastW = 0.0F;
         CHATS[var0].lastH = 0.0F;
      }
   }

   public static void clearAll() {
      for (int var0 = 0; var0 < 8; var0++) {
         CHATS[var0].active = false;
         CHATS[var0].pinned = false;
         CHATS[var0].activeLifeMs = 0L;
         CHATS[var0].lastW = 0.0F;
         CHATS[var0].lastH = 0.0F;
         CHATS[var0].smoothBottomY = -1.0F;
         CHATS[var0].smoothTopY = -1.0F;
      }

      ALERT.active = false;
      FEEDBACK.active = false;

      for (int var1 = 0; var1 < 12; var1++) {
         SPARKLES[var1].active = false;
      }

      for (int var2 = 0; var2 < BOX.length; var2++) {
         clearBox(var2);
      }

      chatPanelAlpha = 0.0F;
      anchorInit = false;
      ChatBubble3dManager.clear();
      FloatingChat3dRenderer.clear();
      FollowerToastHud.clear();
      StreamerExtraHuds.clear();
   }

   static {
      for (int var0 = 0; var0 < 8; var0++) {
         CHATS[var0] = new StreamHudRenderer.ChatSlot();
      }

      for (int var1 = 0; var1 < 12; var1++) {
         SPARKLES[var1] = new StreamHudRenderer.SparkleSlot();
      }

      for (int var2 = 0; var2 < SAMPLE_CHATS.length; var2++) {
         SAMPLE_CHATS[var2] = new StreamHudRenderer.ChatSlot();
      }
   }

   private static final class AlertSlot {
      boolean active;
      StreamAlertEvent.AlertKind kind = StreamAlertEvent.AlertKind.SAWERIA_DONATION;
      StreamPlatform platform = StreamPlatform.SAWERIA;
      String sender = "";
      String headline = "";
      String message = "";
      long createdAtMs;
      float popAnim;
   }

   private static final class ChatSlot {
      boolean active;
      long rowId;
      boolean pinned;
      long activeLifeMs;
      long lastTickMs;
      float lastX;
      float lastY;
      float lastW;
      float lastH;
      StreamPlatform platform = StreamPlatform.YOUTUBE;
      PlatformRoleKind role = PlatformRoleKind.VIEWER;
      String platformTag = "YT";
      int platformColor = -50384;
      String roleBadge = "";
      int roleColor = -1906448;
      String username = "";
      String message = "";
      String amountLabel = "";
      String avatarUrl = "";
      boolean isPaid;
      long createdAtMs;
      float slideAnim;
      float smoothBottomY = -1.0F;
      float smoothTopY = -1.0F;
      final String[] lines = new String[]{"", "", ""};
      int lineCount = 1;
      float cachedWrapW = -1.0F;
      float cachedBodyFs = -1.0F;
      String cachedWrapFont = "";
      float cachedMaxLineW = 80.0F;
      String cachedBracketTag = "[YT]";
      String cachedNeonUser = "> Viewer";
      int cachedUiStyleOrd = -1;
      float cachedUiSc = -1.0F;
      float cachedPlatTagW;
      float cachedBracketTagW;
      float cachedRoleBadgeW;
      float cachedAmountW;
      String cachedUserEllSrc = "";
      float cachedUserEllHdrFs = -1.0F;
      float cachedUserEllMaxW = -1.0F;
      String cachedUserEllVal = "";
      String worldPlatStr = "";
      String worldRoleStr = "";
      class_5250 worldPlatComp;
      class_5250 worldRoleComp;
      class_5250 worldUserComp;
      class_5250 worldBodyComp;

      void fill(StreamPlatform var1, PlatformRoleKind var2, String var3, String var4, String var5, String var6, String var7, long var8) {
         this.active = true;
         this.rowId = ++StreamHudRenderer.chatRowSeq;
         this.pinned = false;
         this.activeLifeMs = 0L;
         this.lastTickMs = var8;
         this.lastX = 0.0F;
         this.lastY = 0.0F;
         this.lastW = 0.0F;
         this.lastH = 0.0F;
         this.platform = var1 != null ? var1 : StreamPlatform.YOUTUBE;
         this.role = var2 != null ? var2 : PlatformRoleKind.VIEWER;
         this.platformTag = this.platform.shortTag;
         this.platformColor = this.platform.accentColor;
         String var10 = var5 != null && !var5.isEmpty() ? var5.trim() : this.role.badgeText;
         if (var10.startsWith("[") && var10.endsWith("]") && var10.length() > 2) {
            var10 = var10.substring(1, var10.length() - 1).trim();
         }

         this.roleBadge = var10;
         this.roleColor = resolveCategoryBadgeColor(this.roleBadge, this.role.colorArgb);
         this.username = var3 == null ? "Viewer" : var3;
         this.message = var4 == null ? "" : var4.replace('\n', ' ').replace('\r', ' ').trim();
         this.amountLabel = var6 == null ? "" : var6;
         this.avatarUrl = var7 == null ? "" : var7.trim();
         this.isPaid = this.role == PlatformRoleKind.DONOR || !this.amountLabel.isEmpty();
         this.createdAtMs = var8;
         this.cachedWrapW = -1.0F;
         this.cachedBodyFs = -1.0F;
         this.cachedWrapFont = "";
         this.cachedUiStyleOrd = -1;
         this.cachedUiSc = -1.0F;
         this.cachedUserEllSrc = "";
         this.cachedUserEllMaxW = -1.0F;
         this.cachedBracketTag = "[" + this.platformTag + "]";
         this.cachedNeonUser = "> " + this.username;
         this.worldPlatStr = "[" + this.platformTag + "] ";
         this.worldPlatComp = class_2561.method_43470(this.worldPlatStr);
         if (!this.roleBadge.isEmpty()) {
            this.worldRoleStr = "[" + this.roleBadge + "] ";
            this.worldRoleComp = class_2561.method_43470(this.worldRoleStr);
         } else {
            this.worldRoleStr = "";
            this.worldRoleComp = null;
         }

         String var11 = this.amountLabel.isEmpty() ? this.username : this.username + " (" + this.amountLabel + ")";
         this.worldUserComp = class_2561.method_43470(var11);
         String var12 = this.message.length() > 46 ? this.message.substring(0, 45) + "…" : this.message;
         this.worldBodyComp = class_2561.method_43470(var12);
      }

      void ensureUiWidths(int var1, float var2) {
         if (this.cachedUiStyleOrd != var1 || !(Math.abs(this.cachedUiSc - var2) <= 1.0E-4F)) {
            this.cachedUiStyleOrd = var1;
            this.cachedUiSc = var2;
            if (var1 == NebulaConfig.StreamChatUiStyle.MINIMAL_TICKER.ordinal()) {
               this.cachedBracketTagW = Gfx.textWidth(this.cachedBracketTag, Ui.FB, 5.6F * var2);
               this.cachedAmountW = this.amountLabel.isEmpty() ? 0.0F : Gfx.textWidth(this.amountLabel, Ui.FB, 5.8F * var2);
            } else if (var1 == NebulaConfig.StreamChatUiStyle.FLOATING_BUBBLE.ordinal()) {
               this.cachedRoleBadgeW = this.roleBadge.isEmpty() ? 0.0F : Gfx.textWidth(this.roleBadge, Ui.FB, 5.0F * var2);
            } else if (var1 == NebulaConfig.StreamChatUiStyle.NEON_TERMINAL.ordinal()) {
               this.cachedBracketTagW = Gfx.textWidth(this.cachedBracketTag, Ui.FB, 5.7F * var2);
               this.cachedAmountW = this.amountLabel.isEmpty() ? 0.0F : Gfx.textWidth(this.amountLabel, Ui.FB, 5.6F * var2);
            } else {
               this.cachedPlatTagW = Gfx.textWidth(this.platformTag, Ui.FB, 5.4F * var2);
               this.cachedRoleBadgeW = this.roleBadge.isEmpty() ? 0.0F : Gfx.textWidth(this.roleBadge, Ui.FB, 5.2F * var2);
               this.cachedAmountW = this.amountLabel.isEmpty() ? 0.0F : Gfx.textWidth(this.amountLabel, Ui.FB, 5.6F * var2);
            }
         }
      }

      String ellipsizeUser(String var1, float var2, float var3) {
         if (var1.equals(this.cachedUserEllSrc) && Math.abs(var2 - this.cachedUserEllHdrFs) <= 1.0E-4F && Math.abs(var3 - this.cachedUserEllMaxW) <= 0.25F) {
            return this.cachedUserEllVal;
         }

         this.cachedUserEllSrc = var1;
         this.cachedUserEllHdrFs = var2;
         this.cachedUserEllMaxW = var3;
         this.cachedUserEllVal = Gfx.ellipsize(var1, Ui.FB, var2, var3);
         return this.cachedUserEllVal;
      }

      private static int resolveCategoryBadgeColor(String var0, int var1) {
         if (var0 == null || var0.isEmpty()) {
            return var1;
         } else if ("CHAT".equalsIgnoreCase(var0)) {
            return -13058568;
         } else if ("GIFT".equalsIgnoreCase(var0)) {
            return -680437;
         } else if ("LIKE".equalsIgnoreCase(var0)) {
            return -770210;
         } else if ("JOIN".equalsIgnoreCase(var0)) {
            return -13315175;
         } else {
            return "SR".equalsIgnoreCase(var0) ? -4160260 : var1;
         }
      }

      void copyFrom(StreamHudRenderer.ChatSlot var1) {
         this.active = var1.active;
         this.rowId = var1.rowId;
         this.pinned = var1.pinned;
         this.activeLifeMs = var1.activeLifeMs;
         this.lastTickMs = var1.lastTickMs;
         this.lastX = var1.lastX;
         this.lastY = var1.lastY;
         this.lastW = var1.lastW;
         this.lastH = var1.lastH;
         this.platform = var1.platform;
         this.role = var1.role;
         this.platformTag = var1.platformTag;
         this.platformColor = var1.platformColor;
         this.roleBadge = var1.roleBadge;
         this.roleColor = var1.roleColor;
         this.username = var1.username;
         this.message = var1.message;
         this.amountLabel = var1.amountLabel;
         this.avatarUrl = var1.avatarUrl;
         this.isPaid = var1.isPaid;
         this.createdAtMs = var1.createdAtMs;
         this.slideAnim = var1.slideAnim;
         this.smoothBottomY = var1.smoothBottomY;
         this.smoothTopY = var1.smoothTopY;
         this.lines[0] = var1.lines[0];
         this.lines[1] = var1.lines[1];
         this.lines[2] = var1.lines[2];
         this.lineCount = var1.lineCount;
         this.cachedWrapW = var1.cachedWrapW;
         this.cachedBodyFs = var1.cachedBodyFs;
         this.cachedWrapFont = var1.cachedWrapFont;
         this.cachedMaxLineW = var1.cachedMaxLineW;
         this.cachedBracketTag = var1.cachedBracketTag;
         this.cachedNeonUser = var1.cachedNeonUser;
         this.cachedUiStyleOrd = var1.cachedUiStyleOrd;
         this.cachedUiSc = var1.cachedUiSc;
         this.cachedPlatTagW = var1.cachedPlatTagW;
         this.cachedBracketTagW = var1.cachedBracketTagW;
         this.cachedRoleBadgeW = var1.cachedRoleBadgeW;
         this.cachedAmountW = var1.cachedAmountW;
         this.cachedUserEllSrc = var1.cachedUserEllSrc;
         this.cachedUserEllHdrFs = var1.cachedUserEllHdrFs;
         this.cachedUserEllMaxW = var1.cachedUserEllMaxW;
         this.cachedUserEllVal = var1.cachedUserEllVal;
         this.worldPlatStr = var1.worldPlatStr;
         this.worldRoleStr = var1.worldRoleStr;
         this.worldPlatComp = var1.worldPlatComp;
         this.worldRoleComp = var1.worldRoleComp;
         this.worldUserComp = var1.worldUserComp;
         this.worldBodyComp = var1.worldBodyComp;
      }

      void rewrap(String var1, float var2, float var3) {
         this.cachedWrapW = var3;
         this.cachedBodyFs = var2;
         this.cachedWrapFont = var1 == null ? "" : var1;
         this.lines[0] = "";
         this.lines[1] = "";
         this.lines[2] = "";
         if (this.message.isEmpty()) {
            this.lineCount = 1;
            this.cachedMaxLineW = Gfx.textWidth(this.username, Ui.FB, var2) + 28.0F;
         } else if (Gfx.textWidth(this.message, var1, var2) <= var3) {
            this.lines[0] = this.message;
            this.lineCount = 1;
            this.cachedMaxLineW = Math.max(Gfx.textWidth(this.username, Ui.FB, var2) + 28.0F, Gfx.textWidth(this.message, var1, var2));
         } else {
            String var4 = this.message;
            int var5 = 0;

            while (!var4.isEmpty() && var5 < 2) {
               if (Gfx.textWidth(var4, var1, var2) <= var3) {
                  this.lines[var5++] = var4;
                  var4 = "";
                  break;
               }

               int var6 = var4.length();
               int var7 = 1;

               while (true) {
                  if (var7 <= var4.length()) {
                     if (!(Gfx.textWidth(var4.substring(0, var7), var1, var2) > var3)) {
                        var7++;
                        continue;
                     }

                     var6 = Math.max(1, var7 - 1);
                  }

                  var7 = var4.lastIndexOf(32, var6);
                  if (var7 > 4) {
                     var6 = var7;
                  }

                  this.lines[var5++] = var4.substring(0, var6).trim();
                  var4 = var4.substring(var6).trim();
                  break;
               }
            }

            if (!var4.isEmpty()) {
               this.lines[var5++] = Gfx.ellipsize(var4, var1, var2, var3);
            }

            this.lineCount = Math.max(1, var5);
            float var8 = Gfx.textWidth(this.username, Ui.FB, var2) + 28.0F;

            for (int var10 = 0; var10 < this.lineCount; var10++) {
               var8 = Math.max(var8, Gfx.textWidth(this.lines[var10], var1, var2));
            }

            this.cachedMaxLineW = var8;
         }
      }
   }

   private static final class FeedbackSlot {
      boolean active;
      boolean accepted;
      boolean rejected;
      StreamPlatform platform = StreamPlatform.YOUTUBE;
      String message = "";
      long createdAtMs;
      float popAnim;
   }

   private static final class SparkleSlot {
      boolean active;
      float x;
      float y;
      float vx;
      float vy;
      float age;
      float life;
      float size;
      int color;
   }
}
