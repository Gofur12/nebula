package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.DynamicNotchStreamScreen;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.theme.DimensionUiFrames;
import Dev.lyricszymu.gui.theme.FoxCollabArt;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.streambridge.StreamSoundLibrary;
import Dev.lyricszymu.streambridge.pipeline.ChatMessagePipeline;
import Dev.lyricszymu.streambridge.pipeline.IncomingChatMessage;
import Dev.lyricszymu.streambridge.pipeline.PlatformRoleKind;
import Dev.lyricszymu.streambridge.pipeline.StreamAlertEvent;
import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;
import Dev.lyricszymu.streambridge.request.StreamHudFeedbackEvent;
import Dev.lyricszymu.streambridge.request.StreamRequestManager;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class StreamHudRenderer {
   public static final int BOX_CHAT = 0;
   public static final int BOX_ALERT = 1;
   public static final int BOX_REQUESTER = 2;
   public static final float[][] BOX = new float[3][4];
   private static final int CHAT_CAPACITY = 5;
   private static final long DEFAULT_CHAT_TTL_MS = 90000L;
   private static final long CHAT_FADE_MS = 1100L;
   private static final long ALERT_TTL_MS = 5200L;
   private static final long FEEDBACK_TTL_MS = 4200L;
   private static final int SPARKLE_COUNT = 12;
   private static final int FULL_LIGHT = 15728880;
   private static final StreamHudRenderer.ChatSlot[] CHATS = new StreamHudRenderer.ChatSlot[5];
   private static final StreamHudRenderer.AlertSlot ALERT = new StreamHudRenderer.AlertSlot();
   private static final StreamHudRenderer.FeedbackSlot FEEDBACK = new StreamHudRenderer.FeedbackSlot();
   private static final StreamHudRenderer.SparkleSlot[] SPARKLES = new StreamHudRenderer.SparkleSlot[12];
   private static final List<IncomingChatMessage> DRAIN_CHATS = new ArrayList<>(16);
   private static final List<StreamAlertEvent> DRAIN_ALERTS = new ArrayList<>(8);
   private static final List<StreamHudFeedbackEvent> DRAIN_FEEDBACK = new ArrayList<>(8);
   private static final List<IncomingChatMessage> PROBE_CHATS = new ArrayList<>(1);
   private static final List<StreamAlertEvent> PROBE_ALERTS = new ArrayList<>(1);
   private static final List<StreamHudFeedbackEvent> PROBE_FEEDBACK = new ArrayList<>(1);
   private static final StreamHudRenderer.ChatSlot[] SAMPLE_CHATS = new StreamHudRenderer.ChatSlot[2];
   private static boolean samplesBuilt;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f PANEL_MAT = new Matrix4f();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final MutableComponent WORLD_HDR_COMP = Component.literal("\u25c9 STREAM CHAT");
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
      LZConfig var0 = ConfigManager.get();
      if (var0 == null) {
         return 90000L;
      } else {
         int var1 = var0.streamChatDurationSec;
         return var1 <= 0 ? 90000L : Math.max(15, Math.min(180, var1)) * 1000L;
      }
   }

   private StreamHudRenderer() {
   }

   private static void ensureSamples() {
      if (!samplesBuilt) {
         samplesBuilt = true;
         SAMPLE_CHATS[0].fill(StreamPlatform.TIKTOK, PlatformRoleKind.SUB, "@alya_mc", "!sr Laskar Pelangi", "SUB", "", System.currentTimeMillis());
         SAMPLE_CHATS[1]
            .fill(StreamPlatform.YOUTUBE, PlatformRoleKind.DONOR, "@bima_live", "Semangat stream nya bang!", "DONOR", "Rp 25.000", System.currentTimeMillis());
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
         }
      }
   }

   private static void pushChat(IncomingChatMessage var0, long var1) {
      if (var0 != null) {
         for (int var3 = 4; var3 > 0; var3--) {
            CHATS[var3].copyFrom(CHATS[var3 - 1]);
         }

         String var5 = var0.filteredMessage != null && !var0.filteredMessage.isEmpty() ? var0.filteredMessage : var0.rawMessage;
         String var4 = var0.displayName != null && !var0.displayName.isEmpty() ? var0.displayName : var0.username;
         CHATS[0].fill(var0.platform, var0.role, var4, var5, var0.badgeLabel, var0.amountLabel, var1);
         CHATS[0].slideAnim = 1.0F;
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

   private static void spawnSparkles(int var0) {
      for (int var1 = 0; var1 < 12; var1++) {
         StreamHudRenderer.SparkleSlot var2 = SPARKLES[var1];
         float var3 = (float)((Math.PI * 2) * var1 / 12.0 + (Math.random() - 0.5) * 0.4);
         float var4 = 28.0F + (float)Math.random() * 44.0F;
         var2.active = true;
         var2.x = (float)((Math.random() - 0.5) * 0.7);
         var2.y = (float)((Math.random() - 0.5) * 0.35);
         var2.vx = (float)Math.cos(var3) * var4;
         var2.vy = (float)Math.sin(var3) * var4 - 10.0F;
         var2.age = 0.0F;
         var2.life = 0.85F + (float)Math.random() * 0.45F;
         var2.size = 5.5F + (float)Math.random() * 3.0F;
         var2.color = var1 % 3 == 0 ? -1 : Col.lerp(var0, ThemeRenderer.getAccent(), 0.35F);
      }
   }

   public static boolean hasPendingOrLiveContent() {
      long var0 = System.currentTimeMillis();
      long var2 = getChatTtlMs();

      for (int var4 = 0; var4 < 5; var4++) {
         StreamHudRenderer.ChatSlot var5 = CHATS[var4];
         if (var5.active && var0 - var5.createdAtMs < var2) {
            return true;
         }
      }

      if (ALERT.active && var0 - ALERT.createdAtMs < 5200L) {
         return true;
      } else if (FEEDBACK.active && var0 - FEEDBACK.createdAtMs < 4200L) {
         return true;
      } else {
         StreamBridgeManager var6 = StreamBridgeManager.get();
         if (var6.requests() != null && var6.requests().hasActiveRequest()) {
            return true;
         } else {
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
            }

            return false;
         }
      }
   }

   public static void render2D(GuiGraphics var0, LZConfig var1, boolean var2, boolean var3) {
      if (var1 != null) {
         Minecraft var4 = Minecraft.getInstance();
         boolean var5 = var4 != null && var4.screen instanceof DynamicNotchStreamScreen var6 && var6.isChatStyleTabActive();
         if (var2 || var5 || StreamBridgeManager.get().isActivated() && var1.streamBridgeEnabled) {
            tickPipeline();
            int var14 = var0.guiWidth();
            int var15 = var0.guiHeight();
            long var16 = System.currentTimeMillis();
            float var10 = Math.max(0.25F, Math.min(1.0F, var1.streamHudOpacity));
            UiTheme var11 = ThemeRenderer.getTheme();
            String var12 = resolveFont(var1);
            if ((var1.streamChatHud || var5) && (!var1.streamChat3dMode || var2 || var5)) {
               renderChat2D(var0, var1, var11, var12, var14, var15, var16, var10, var2 || var5, var3);
            } else {
               clearBox(0);
            }

            if (!var1.streamAlertBanner && !var2) {
               clearBox(1);
               if (FEEDBACK.active && FEEDBACK.rejected && var16 - FEEDBACK.createdAtMs < 4200L) {
                  if (!TopBar.isShowingStreamNotice()) {
                     renderFeedbackToast2D(var0, var1, var11, var12, var14, var15, var16, var10, false);
                  }
               } else if (FEEDBACK.active && var16 - FEEDBACK.createdAtMs >= 4200L) {
                  FEEDBACK.active = false;
               }
            } else {
               renderAlertBanner2D(var0, var1, var11, var12, var14, var15, var16, var10, var2);
            }

            if (!var1.streamRequesterBadge && !var2) {
               clearBox(2);
            } else {
               renderRequesterBadge2D(var0, var1, var11, var12, var14, var15, var10, var2);
            }
         } else {
            clearBox(0);
            clearBox(1);
            clearBox(2);
            long var13 = System.currentTimeMillis();
            if (FEEDBACK.active && FEEDBACK.rejected && var13 - FEEDBACK.createdAtMs < 4200L) {
               if (!TopBar.isShowingStreamNotice()) {
                  float var8 = Math.max(0.25F, Math.min(1.0F, var1.streamHudOpacity));
                  renderFeedbackToast2D(var0, var1, ThemeRenderer.getTheme(), resolveFont(var1), var0.guiWidth(), var0.guiHeight(), var13, var8, false);
               }
            } else if (FEEDBACK.active && var13 - FEEDBACK.createdAtMs >= 4200L) {
               FEEDBACK.active = false;
            }
         }
      }
   }

   private static void renderChat2D(
      GuiGraphics var0, LZConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9, boolean var10
   ) {
      float var11 = Math.max(0.5F, Math.min(2.0F, var1.streamChatScale));
      float var12 = Math.min(var4 * 0.44F, 186.0F * var11);
      float var13 = 204.0F * var11;
      float var14 = place(var1.streamChatX, 8.0F, var12, var4);
      float var15 = place(var1.streamChatY, Math.max(24.0F, var5 - var13 - 42.0F), var13, var5);
      BOX[0][0] = var14;
      BOX[0][1] = var15;
      BOX[0][2] = var12;
      BOX[0][3] = var13;
      long var16 = getChatTtlMs();
      boolean var18 = false;

      for (int var19 = 0; var19 < 5; var19++) {
         StreamHudRenderer.ChatSlot var20 = CHATS[var19];
         if (var20.active && var6 - var20.createdAtMs < var16) {
            var18 = true;
            break;
         }

         var20.active = false;
      }

      if (!var18 && !var9) {
         boolean var52 = StreamBridgeManager.get().isAnyConnected() || StreamBridgeManager.get().isAnyRunning();
         if (var52) {
            float var54 = 22.0F * var11;
            float var55 = var15 + var13 - var54;
            float var56 = ThemeRenderer.radius(7.0F * var11, 2.5F);
            drawThemedBox(var0, var1, var2, var14, var55, var12, var54, var56, var8 * 0.86F, 0);
            int var61 = DimensionUiFrames.isThemed(var1.streamFrame()) ? DimensionUiFrames.accentColor(var1.streamFrame()) : ThemeRenderer.getAccent();
            Gfx.round(
               var0,
               var14 + 1.5F * var11,
               var55 + 3.0F * var11,
               1.8F * var11,
               var54 - 6.0F * var11,
               ThemeRenderer.radius(1.0F * var11, 0.5F),
               Col.alpha(var61, var8 * 0.65F)
            );
            float var62 = 6.5F * var11;
            String var63 = Gfx.ellipsize("Menunggu komentar live...", var3, var62, var12 - 14.0F * var11);
            Gfx.text(var0, var63, var3, var14 + 8.0F * var11, var55 + (var54 - var62) * 0.5F, var62, Col.alpha(ThemeRenderer.getTextMuted(), var8 * 0.85F));
         }
      } else {
         LZConfig.StreamChatUiStyle var51 = var1.chatUiStyle();
         int var53 = var51.ordinal();
         StreamHudRenderer.ChatSlot[] var21 = var18 ? CHATS : SAMPLE_CHATS;
         if (!var18) {
            ensureSamples();
         }

         int var22 = var18 ? 5 : SAMPLE_CHATS.length;
         float var23 = var15 + var13;
         float var24 = var51 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER
            ? 2.5F * var11
            : (var51 == LZConfig.StreamChatUiStyle.FLOATING_BUBBLE ? 4.5F * var11 : 4.0F * var11);
         float var25 = var51 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER ? 5.0F * var11 : 8.0F * var11;
         float var26 = var51 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER
            ? 2.5F * var11
            : (var51 == LZConfig.StreamChatUiStyle.FLOATING_BUBBLE ? 4.8F * var11 : 5.5F * var11);
         float var27 = ThemeRenderer.radius(7.5F * var11, 2.5F);

         for (int var28 = 0; var28 < var22; var28++) {
            StreamHudRenderer.ChatSlot var29 = var21[var28];
            if (var29.active) {
               long var30 = var18 ? Math.max(0L, var6 - var29.createdAtMs) : 0L;
               if (var18 && var30 >= var16) {
                  var29.active = false;
               } else {
                  float var32 = 1.0F;
                  if (var18 && var30 > var16 - 1100L) {
                     var32 = Math.max(0.0F, 1.0F - (float)(var30 - (var16 - 1100L)) / 1100.0F);
                  }

                  if (!var18) {
                     var29.slideAnim = 1.0F;
                  } else if (var29.slideAnim < 0.9999F) {
                     var29.slideAnim = Anim.approach(var29.slideAnim, 1.0F, 14.0F);
                     if (var29.slideAnim > 0.9999F) {
                        var29.slideAnim = 1.0F;
                     }
                  }

                  float var33 = var29.slideAnim >= 1.0F ? 1.0F : Anim.easeOutCubic(var29.slideAnim);
                  float var34 = var8 * var32 * var33;
                  if (!(var34 < 0.02F)) {
                     float var35 = (var51 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER ? 7.1F : 6.9F) * var11;
                     float var36 = 6.5F * var11;
                     float var37 = var35 + 2.0F * var11;
                     float var38 = var12 - var25 * 2.0F - 2.0F * var11;
                     if (var29.cachedWrapW != var38 || var29.cachedBodyFs != var35 || !var3.equals(var29.cachedWrapFont)) {
                        var29.rewrap(var3, var35, var38);
                     }

                     var29.ensureUiWidths(var53, var11);
                     float var39 = (1.0F - var33) * -14.0F * var11;
                     float var40 = var14 + var39;
                     if (var51 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER) {
                        float var41 = var26 * 2.0F + var36 + 1.8F * var11 + var29.lineCount * var37;
                        var23 -= var41;
                        if (var23 < var15 - 2.0F) {
                           break;
                        }

                        if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                           DimensionUiFrames.drawFramedBox(
                              var0,
                              var1.streamFrame(),
                              var40,
                              var23,
                              var12,
                              var41,
                              ThemeRenderer.radius(4.5F * var11, 1.5F),
                              var11,
                              var34 * 0.9F,
                              var29.isPaid ? var29.platformColor : 0,
                              ExtraHud.round(),
                              false
                           );
                        } else {
                           Gfx.round(var0, var40, var23, var12, var41, ThemeRenderer.radius(4.0F * var11, 1.5F), Col.alpha(1879509778, var34 * 0.72F));
                        }

                        Gfx.circle(var0, var40 + 4.5F * var11, var23 + var26 + var36 * 0.45F, 1.8F * var11, Col.alpha(var29.platformColor, var34));
                        float var42 = var40 + 9.0F * var11;
                        float var43 = var23 + var26;
                        Gfx.text(var0, var29.cachedBracketTag, Ui.FB, var42, var43 + 0.3F * var11, 5.6F * var11, Col.alpha(var29.platformColor, var34));
                        var42 += var29.cachedBracketTagW + 3.0F * var11;
                        if (!var29.amountLabel.isEmpty()) {
                           float var44 = var29.cachedAmountW + 4.0F * var11;
                           Gfx.text(
                              var0,
                              var29.amountLabel,
                              Ui.FB,
                              var40 + var12 - var25 - var44 + 2.0F * var11,
                              var43 + 0.3F * var11,
                              5.8F * var11,
                              Col.alpha(-680437, var34)
                           );
                        }

                        int var76 = var29.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var29.roleColor;
                        String var45 = var29.ellipsizeUser(var29.username, var36, Math.max(20.0F, var40 + var12 - var25 - var42));
                        Gfx.text(var0, var45, Ui.FB, var42 + 0.5F, var43 + 0.6F, var36, Col.alpha(-16777216, var34 * 0.65F));
                        Gfx.text(var0, var45, Ui.FB, var42, var43, var36, Col.alpha(var76, var34));
                        float var46 = var43 + var36 + 2.0F * var11;
                        int var47 = Col.alpha(-16777216, var34 * 0.7F);
                        int var48 = Col.alpha(-460036, var34);

                        for (int var49 = 0; var49 < var29.lineCount; var49++) {
                           Gfx.text(var0, var29.lines[var49], var3, var40 + 9.0F * var11 + 0.5F, var46 + 0.6F, var35, var47);
                           Gfx.text(var0, var29.lines[var49], var3, var40 + 9.0F * var11, var46, var35, var48);
                           var46 += var37;
                        }

                        var23 -= var24;
                     } else if (var51 == LZConfig.StreamChatUiStyle.FLOATING_BUBBLE) {
                        float var64 = var26 * 2.0F + var36 + 2.6F * var11 + var29.lineCount * var37;
                        var23 -= var64;
                        if (var23 < var15 - 2.0F) {
                           break;
                        }

                        float var68 = Math.min(var12, Math.max(82.0F * var11, var29.cachedMaxLineW + var25 * 2.0F + 10.0F * var11));
                        float var72 = Math.min(var64 * 0.44F, 10.5F * var11);
                        if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                           DimensionUiFrames.drawFramedBox(
                              var0,
                              var1.streamFrame(),
                              var40,
                              var23,
                              var68,
                              var64,
                              var72,
                              var11,
                              var34,
                              var29.isPaid ? var29.platformColor : 0,
                              ExtraHud.round(),
                              false
                           );
                        } else {
                           int var77 = ThemeRenderer.isGlassTheme()
                              ? ThemeRenderer.getReGlassPanelTop()
                              : Col.lerp(ThemeRenderer.getCardBg(), var29.platformColor, 0.1F);
                           int var82 = ThemeRenderer.isGlassTheme() ? ThemeRenderer.getReGlassPanelBot() : ThemeRenderer.getPanelBgBottom();
                           Gfx.roundGradient(var0, var40, var23, var68, var64, var72, Col.alpha(var77, var34 * 0.94F), Col.alpha(var82, var34 * 0.96F));
                           Gfx.roundOutline(
                              var0,
                              var40,
                              var23,
                              var68,
                              var64,
                              var72,
                              0.85F,
                              Col.alpha(Col.lerp(ThemeRenderer.getBorder(), var29.platformColor, var29.isPaid ? 0.68F : 0.35F), var34 * 0.9F)
                           );
                        }

                        float var78 = var40 + var25;
                        float var83 = var23 + var26;
                        Gfx.circle(var0, var78 + 2.2F * var11, var83 + var36 * 0.5F, 2.1F * var11, Col.alpha(var29.platformColor, var34));
                        var78 += 6.5F * var11;
                        if (!var29.roleBadge.isEmpty()) {
                           float var87 = var29.cachedRoleBadgeW + 4.5F * var11;
                           Gfx.round(var0, var78, var83 - 0.5F * var11, var87, 8.0F * var11, 4.0F * var11, Col.alpha(var29.roleColor, var34 * 0.25F));
                           Gfx.textCentered(
                              var0, var29.roleBadge, Ui.FB, var78 + var87 * 0.5F, var83 + 0.8F * var11, 5.0F * var11, Col.alpha(var29.roleColor, var34)
                           );
                           var78 += var87 + 3.0F * var11;
                        }

                        int var88 = var29.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var29.roleColor;
                        String var91 = var29.ellipsizeUser(var29.username, var36, Math.max(16.0F, var40 + var68 - var25 - var78));
                        Gfx.text(var0, var91, Ui.FB, var78, var83, var36, Col.alpha(var88, var34));
                        float var95 = var83 + var36 + 2.6F * var11;
                        int var100 = Col.alpha(ThemeRenderer.getTextPrimary(), var34 * 0.96F);

                        for (int var50 = 0; var50 < var29.lineCount; var50++) {
                           Gfx.text(var0, var29.lines[var50], var3, var40 + var25, var95, var35, var100);
                           var95 += var37;
                        }

                        var23 -= var24;
                     } else if (var51 == LZConfig.StreamChatUiStyle.NEON_TERMINAL) {
                        float var65 = var26 * 2.0F + var36 + 3.0F * var11 + var29.lineCount * var37;
                        var23 -= var65;
                        if (var23 < var15 - 2.0F) {
                           break;
                        }

                        int var69 = DimensionUiFrames.isThemed(var1.streamFrame())
                           ? Col.lerp(DimensionUiFrames.accentColor(var1.streamFrame()), var29.platformColor, 0.38F)
                           : Col.lerp(-16714284, var29.platformColor, 0.45F);
                        Gfx.round(var0, var40, var23, var12, var65, 2.0F, Col.alpha(-351991794, var34));
                        if (DimensionUiFrames.isThemed(var1.streamFrame())) {
                           DimensionUiFrames.drawFrameOverlay(
                              var0, var1.streamFrame(), var40, var23, var12, var65, 2.0F, var11, var34, var29.isPaid ? var29.platformColor : 0, true, false
                           );
                        } else {
                           Gfx.roundOutline(var0, var40, var23, var12, var65, 2.0F, 0.9F, Col.alpha(var69, var34 * 0.92F));
                           Gfx.rect(var0, var40, var23, 7.0F * var11, 1.3F, Col.alpha(var69, var34));
                           Gfx.rect(var0, var40, var23, 1.3F, 7.0F * var11, Col.alpha(var69, var34));
                           Gfx.rect(var0, var40 + var12 - 7.0F * var11, var23 + var65 - 1.3F, 7.0F * var11, 1.3F, Col.alpha(var69, var34));
                        }

                        float var73 = var40 + var25;
                        float var80 = var23 + var26;
                        Gfx.text(var0, var29.cachedBracketTag, Ui.FB, var73, var80 + 0.3F * var11, 5.7F * var11, Col.alpha(var69, var34));
                        var73 += var29.cachedBracketTagW + 3.5F * var11;
                        if (!var29.amountLabel.isEmpty()) {
                           float var84 = var29.cachedAmountW + 4.0F * var11;
                           Gfx.text(
                              var0,
                              var29.amountLabel,
                              Ui.FB,
                              var40 + var12 - var25 - var84 + 2.0F * var11,
                              var80 + 0.4F * var11,
                              5.6F * var11,
                              Col.alpha(-278748, var34)
                           );
                        }

                        String var85 = var29.ellipsizeUser(var29.cachedNeonUser, var36, Math.max(20.0F, var40 + var12 - var25 - var73));
                        Gfx.text(var0, var85, Ui.FB, var73, var80, var36, Col.alpha(var29.isPaid ? -278748 : -13315175, var34));
                        float var89 = var80 + var36 + 3.0F * var11;
                        int var92 = Col.alpha(-1900552, var34 * 0.97F);

                        for (int var96 = 0; var96 < var29.lineCount; var96++) {
                           Gfx.text(var0, var29.lines[var96], var3, var40 + var25, var89, var35, var92);
                           var89 += var37;
                        }

                        var23 -= var24;
                     } else {
                        float var66 = var26 * 2.0F + var36 + 3.2F * var11 + var29.lineCount * var37;
                        var23 -= var66;
                        if (var23 < var15 - 2.0F) {
                           break;
                        }

                        drawThemedBox(var0, var1, var2, var40, var23, var12, var66, var27, var34, var29.isPaid ? var29.platformColor : 0);
                        Gfx.round(
                           var0,
                           var40 + 1.5F * var11,
                           var23 + 3.0F * var11,
                           1.8F * var11,
                           var66 - 6.0F * var11,
                           ThemeRenderer.radius(1.0F * var11, 0.5F),
                           Col.alpha(var29.platformColor, var34)
                        );
                        float var70 = var40 + var25 + 1.5F * var11;
                        float var75 = var23 + var26;
                        String var81 = var29.platformTag;
                        float var86 = var29.cachedPlatTagW + 5.5F * var11;
                        float var90 = 8.4F * var11;
                        Gfx.round(
                           var0,
                           var70,
                           var75 - 0.5F * var11,
                           var86,
                           var90,
                           ThemeRenderer.radius(3.0F * var11, 1.5F),
                           Col.alpha(var29.platformColor, var34 * 0.26F)
                        );
                        Gfx.roundOutline(
                           var0,
                           var70,
                           var75 - 0.5F * var11,
                           var86,
                           var90,
                           ThemeRenderer.radius(3.0F * var11, 1.5F),
                           0.5F,
                           Col.alpha(var29.platformColor, var34 * 0.72F)
                        );
                        Gfx.textCentered(var0, var81, Ui.FB, var70 + var86 * 0.5F, var75 + 0.8F * var11, 5.4F * var11, Col.alpha(var29.platformColor, var34));
                        var70 += var86 + 3.5F * var11;
                        if (!var29.roleBadge.isEmpty()) {
                           float var93 = var29.cachedRoleBadgeW + 5.0F * var11;
                           Gfx.round(
                              var0,
                              var70,
                              var75 - 0.5F * var11,
                              var93,
                              var90,
                              ThemeRenderer.radius(3.0F * var11, 1.5F),
                              Col.alpha(var29.roleColor, var34 * 0.24F)
                           );
                           Gfx.textCentered(
                              var0, var29.roleBadge, Ui.FB, var70 + var93 * 0.5F, var75 + 0.9F * var11, 5.2F * var11, Col.alpha(var29.roleColor, var34)
                           );
                           var70 += var93 + 3.5F * var11;
                        }

                        float var94 = var40 + var12 - var25 - var70;
                        if (!var29.amountLabel.isEmpty()) {
                           float var97 = var29.cachedAmountW + 4.0F * var11;
                           Gfx.text(
                              var0,
                              var29.amountLabel,
                              Ui.FB,
                              var40 + var12 - var25 - var97 + 2.0F * var11,
                              var75 + 0.5F * var11,
                              5.6F * var11,
                              Col.alpha(-680437, var34)
                           );
                           var94 -= var97 + 2.0F * var11;
                        }

                        if (var94 > 8.0F) {
                           int var98 = var29.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var29.roleColor;
                           String var101 = var29.ellipsizeUser(var29.username, var36, var94);
                           Gfx.text(var0, var101, Ui.FB, var70, var75, var36, Col.alpha(var98, var34));
                        }

                        float var99 = var75 + var36 + 3.2F * var11;
                        int var102 = Col.alpha(ThemeRenderer.getTextPrimary(), var34 * 0.96F);

                        for (int var103 = 0; var103 < var29.lineCount; var103++) {
                           Gfx.text(var0, var29.lines[var103], var3, var40 + var25 + 1.5F * var11, var99, var35, var102);
                           var99 += var37;
                        }

                        var23 -= var24;
                     }
                  }
               }
            }
         }
      }
   }

   private static void renderAlertBanner2D(GuiGraphics var0, LZConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9) {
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
         if (!Gfx.isUltraPerf()) {
            Gfx.glow(var0, var29, var30, var27, var28, var31, 5.0F * var10, Col.alpha(var23, var21 * 0.25F));
         }

         drawThemedBox(var0, var1, var2, var29, var30, var27, var28, var31, var21, var23);
         float var32 = Gfx.textWidth(var22, Ui.FB, 5.6F * var10) + 8.0F * var10;
         Gfx.round(
            var0, var29 + 8.0F * var10, var30 + 6.5F * var10, var32, 10.0F * var10, ThemeRenderer.radius(4.0F * var10, 1.5F), Col.alpha(var23, var21 * 0.28F)
         );
         Gfx.roundOutline(
            var0,
            var29 + 8.0F * var10,
            var30 + 6.5F * var10,
            var32,
            10.0F * var10,
            ThemeRenderer.radius(4.0F * var10, 1.5F),
            0.6F,
            Col.alpha(var23, var21 * 0.85F)
         );
         Gfx.textCentered(var0, var22, Ui.FB, var29 + 8.0F * var10 + var32 * 0.5F, var30 + 8.3F * var10, 5.6F * var10, Col.alpha(var23, var21));
         float var33 = Gfx.textWidth(var25, Ui.FB, 8.2F * var10);
         Gfx.text(var0, var25, Ui.FB, var29 + var27 - 9.0F * var10 - var33, var30 + 7.2F * var10, 8.2F * var10, Col.alpha(var23, var21));
         float var34 = 0.0F;
         if (var2 == UiTheme.FOX_GLASS) {
            float var35 = FoxCollabArt.measureCollabBadgeW("LyricsZymu \u00d7 Ozy");
            if (var27 - var32 - var33 - 34.0F * var10 > var35 + 32.0F) {
               FoxCollabArt.drawCollabBadge(var0, var29 + 11.0F * var10 + var32, var30 + 5.5F * var10, 12.0F, "LyricsZymu \u00d7 Ozy", var21);
               var34 = var35 + 4.0F;
            }
         }

         float var46 = Math.max(20.0F, var27 - var32 - var33 - 26.0F * var10 - var34);
         String var36 = Gfx.ellipsize(var24, Ui.FB, 8.0F * var10, var46);
         Gfx.text(
            var0, var36, Ui.FB, var29 + 12.0F * var10 + var32 + var34, var30 + 7.2F * var10, 8.0F * var10, Col.alpha(ThemeRenderer.getTextPrimary(), var21)
         );
         String var37 = Gfx.ellipsize(var26.isEmpty() ? "Terima kasih dukungannya!" : var26, var3, 7.0F * var10, var27 - 18.0F * var10);
         Gfx.text(var0, var37, var3, var29 + 9.0F * var10, var30 + 22.0F * var10, 7.0F * var10, Col.alpha(ThemeRenderer.getTextMuted(), var21 * 0.95F));
         float var38 = Anim.dt();
         float var39 = var29 + var27 * 0.5F;
         float var40 = var30 + var28 * 0.5F;

         for (int var41 = 0; var41 < 12; var41++) {
            StreamHudRenderer.SparkleSlot var42 = SPARKLES[var41];
            if (var42.active) {
               var42.age += var38;
               if (var42.age >= var42.life) {
                  var42.active = false;
               } else {
                  float var43 = (1.0F - var42.age / var42.life) * var21;
                  float var44 = var39 + var42.x * var27 * 0.5F + var42.vx * var42.age * var10;
                  float var45 = var40 + var42.y * var28 * 0.5F + var42.vy * var42.age * var10;
                  Gfx.textCentered(var0, "\u2726", Ui.FB, var44, var45, var42.size * var10, Col.alpha(var42.color, var43));
               }
            }
         }
      }

      if (var16 && (!FEEDBACK.rejected || !TopBar.isShowingStreamNotice())) {
         renderFeedbackToast2D(var0, var1, var2, var3, var4, var5, var6, var8, var15 || var9);
      }
   }

   private static void renderFeedbackToast2D(
      GuiGraphics var0, LZConfig var1, UiTheme var2, String var3, int var4, int var5, long var6, float var8, boolean var9
   ) {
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

   private static void renderRequesterBadge2D(GuiGraphics var0, LZConfig var1, UiTheme var2, String var3, int var4, int var5, float var6, boolean var7) {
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
               cachedReqLabel = "\u266a Req: " + var15;
               cachedReqTag = var11;
               cachedReqColor = var12;
            }
         } else {
            cachedReqLabel = "\u266a Req: @alya_mc";
            cachedReqTag = "TT";
            cachedReqColor = StreamPlatform.TIKTOK.accentColor;
         }

         float var25 = Math.max(0.5F, Math.min(2.0F, var1.streamRequesterScale));
         float var26 = 6.9F * var25;
         if (!cachedReqLabel.equals(cachedReqMeasureLabel) || !cachedReqTag.equals(cachedReqMeasureTag) || Math.abs(var25 - cachedReqMeasureSc) > 1.0E-4F) {
            cachedReqMeasureLabel = cachedReqLabel;
            cachedReqMeasureTag = cachedReqTag;
            cachedReqMeasureSc = var25;
            cachedReqTagW = Gfx.textWidth(cachedReqTag, Ui.FB, 5.4F * var25);
            cachedReqTextW = Gfx.textWidth(cachedReqLabel, Ui.FB, var26);
            cachedReqEllMaxW = -1.0F;
         }

         float var27 = cachedReqTagW + 6.0F * var25;
         float var16 = cachedReqTextW;
         float var17 = Math.min(var4 * 0.55F, var27 + var16 + 18.0F * var25);
         float var18 = 16.5F * var25;
         float var19 = place(var1.streamRequesterX, (var4 - var17) * 0.5F, var17, var4);
         float var20 = place(var1.streamRequesterY, 24.0F, var18, var5);
         BOX[2][0] = var19;
         BOX[2][1] = var20;
         BOX[2][2] = var17;
         BOX[2][3] = var18;
         float var21 = ThemeRenderer.radius(var18 * 0.5F, 2.5F);
         drawThemedBox(var0, var1, var2, var19, var20, var17, var18, var21, var6, cachedReqColor);
         float var22 = 9.0F * var25;
         float var23 = var20 + (var18 - var22) * 0.5F;
         Gfx.round(var0, var19 + 5.5F * var25, var23, var27, var22, ThemeRenderer.radius(var22 * 0.5F, 1.5F), Col.alpha(cachedReqColor, var6 * 0.25F));
         Gfx.textCentered(
            var0,
            cachedReqTag,
            Ui.FB,
            var19 + 5.5F * var25 + var27 * 0.5F,
            var23 + (var22 - 5.4F * var25) * 0.5F - 0.1F,
            5.4F * var25,
            Col.alpha(cachedReqColor, var6)
         );
         float var24 = var17 - var27 - 14.0F * var25;
         if (!cachedReqLabel.equals(cachedReqEllLabel) || Math.abs(var24 - cachedReqEllMaxW) > 0.25F) {
            cachedReqEllLabel = cachedReqLabel;
            cachedReqEllMaxW = var24;
            cachedReqEllResult = Gfx.ellipsize(cachedReqLabel, Ui.FB, var26, var24);
         }

         Gfx.text(
            var0,
            cachedReqEllResult,
            Ui.FB,
            var19 + 9.5F * var25 + var27,
            var20 + (var18 - var26) * 0.5F - 0.2F,
            var26,
            Col.alpha(ThemeRenderer.getTextPrimary(), var6)
         );
      }
   }

   public static void renderWorld3D(PoseStack var0, MultiBufferSource var1) {
      LZConfig var2 = ConfigManager.get();
      if (var2 != null && var2.enabled && var2.streamChatHud && var2.streamChat3dMode && !Hud.hideForScreenshot) {
         if (StreamBridgeManager.get().isActivated() && var2.streamBridgeEnabled) {
            tickPipeline();
            Minecraft var3 = Minecraft.getInstance();
            if (var3 != null && var3.level != null && var3.player != null && var3.font != null) {
               if (var1 == null) {
                  var1 = var3.renderBuffers().bufferSource();
               }

               long var4 = System.currentTimeMillis();
               long var6 = getChatTtlMs();
               int var8 = 0;

               for (int var9 = 0; var9 < 5 && var8 < 4; var9++) {
                  StreamHudRenderer.ChatSlot var10 = CHATS[var9];
                  if (var10.active && var4 - var10.createdAtMs < var6) {
                     var8++;
                  } else {
                     var10.active = false;
                  }
               }

               if (var8 == 0) {
                  anchorInit = false;
               } else {
                  Camera var49 = var3.gameRenderer.getMainCamera();
                  Vec3 var50 = var49.position();
                  Font var11 = var3.font;
                  Matrix4f var12 = var0.last().pose();
                  double[] var13 = Proj.dir(Proj.yaw - 26.0F, Proj.pitch * 0.25F);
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

                  double var51 = var50.x - anchorX;
                  double var22 = var50.y - anchorY;
                  double var24 = var50.z - anchorZ;
                  double var26 = Math.sqrt(var51 * var51 + var24 * var24);
                  float var28 = var26 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var51, var24);
                  float var29 = var26 < 1.0E-4 ? 0.0F : Math.max(-0.6F, Math.min(0.6F, (float)Math.atan2(-var22, var26)));
                  BILLBOARD_Q.rotationYXZ(var28, var29, 0.0F);
                  PANEL_MAT.set(var12);
                  PANEL_MAT.translate((float)(anchorX - var50.x), (float)(anchorY - var50.y), (float)(anchorZ - var50.z));
                  PANEL_MAT.rotate(BILLBOARD_Q);
                  float var30 = 0.014F * Math.max(0.55F, Math.min(1.9F, var2.streamChatScale));
                  UiTheme var31 = ThemeRenderer.getTheme();
                  float var32 = Math.max(0.25F, Math.min(1.0F, var2.streamHudOpacity));
                  int var33 = ThemeRenderer.getPanelBg() & 16777215;
                  int var34 = Math.max(24, Math.min(255, (int)(var32 * 240.0F)));
                  int var35 = Math.max(16, Math.min(210, (int)(var32 * 175.0F))) << 24 | var33;
                  LINE_MAT.set(PANEL_MAT);
                  LINE_MAT.scale(var30, -var30, var30);
                  var11.drawInBatch(
                     WORLD_HDR_COMP,
                     -55.0F,
                     -12.0F,
                     var34 << 24 | ThemeRenderer.getAccent() & 16777215,
                     false,
                     LINE_MAT,
                     (MultiBufferSource)var1,
                     DisplayMode.NORMAL,
                     var35,
                     15728880
                  );
                  float var36 = 2.0F;
                  int var37 = 0;

                  for (int var38 = 4; var38 >= 0 && var37 < 4; var38--) {
                     StreamHudRenderer.ChatSlot var39 = CHATS[var38];
                     if (var39.active) {
                        long var40 = Math.max(0L, var4 - var39.createdAtMs);
                        if (var40 < var6) {
                           float var42 = var40 > var6 - 1100L ? Math.max(0.0F, 1.0F - (float)(var40 - (var6 - 1100L)) / 1100.0F) : 1.0F;
                           float var43 = var32 * var42;
                           int var44 = Math.max(20, Math.min(255, (int)(var43 * 255.0F)));
                           int var45 = Math.max(14, Math.min(205, (int)(var43 * 170.0F)));
                           if (var44 >= 24) {
                              int var46 = var45 << 24 | var33;
                              float var47 = -55.0F;
                              if (var39.worldPlatComp != null) {
                                 var11.drawInBatch(
                                    var39.worldPlatComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var39.platformColor & 16777215,
                                    false,
                                    LINE_MAT,
                                    (MultiBufferSource)var1,
                                    DisplayMode.NORMAL,
                                    var46,
                                    15728880
                                 );
                                 var47 += var11.width(var39.worldPlatStr);
                              }

                              if (var39.worldRoleComp != null) {
                                 var11.drawInBatch(
                                    var39.worldRoleComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var39.roleColor & 16777215,
                                    false,
                                    LINE_MAT,
                                    (MultiBufferSource)var1,
                                    DisplayMode.NORMAL,
                                    var46,
                                    15728880
                                 );
                                 var47 += var11.width(var39.worldRoleStr);
                              }

                              if (var39.worldUserComp != null) {
                                 int var48 = var39.role == PlatformRoleKind.VIEWER ? ThemeRenderer.getAccentSecondary() : var39.roleColor;
                                 var11.drawInBatch(
                                    var39.worldUserComp,
                                    var47,
                                    var36,
                                    var44 << 24 | var48 & 16777215,
                                    false,
                                    LINE_MAT,
                                    (MultiBufferSource)var1,
                                    DisplayMode.NORMAL,
                                    var46,
                                    15728880
                                 );
                              }

                              var36 += 10.5F;
                              if (var39.worldBodyComp != null) {
                                 var11.drawInBatch(
                                    var39.worldBodyComp,
                                    -52.0F,
                                    var36,
                                    var44 << 24 | ThemeRenderer.getTextPrimary() & 16777215,
                                    false,
                                    LINE_MAT,
                                    (MultiBufferSource)var1,
                                    DisplayMode.NORMAL,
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

                  if (var1 instanceof BufferSource var52) {
                     var52.endBatch();
                  }
               }
            }
         } else {
            anchorInit = false;
         }
      }
   }

   private static void drawThemedBox(
      GuiGraphics var0, LZConfig var1, UiTheme var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var1 != null && DimensionUiFrames.isThemed(var1.streamFrame())) {
         DimensionUiFrames.drawFramedBox(var0, var1.streamFrame(), var3, var4, var5, var6, var7, 1.0F, var8, var9, ExtraHud.round(), false);
      } else if (var2 == UiTheme.RE_GLASS || var2 == UiTheme.FOX_GLASS) {
         int var14 = ThemeRenderer.getReGlassPanelTop();
         int var11 = ThemeRenderer.getReGlassPanelBot();
         if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var3, var4, var5, var6, var7, Col.alpha(var14, var8));
            int var12 = var9 != 0 ? Col.lerp(ThemeRenderer.getBorder(), var9, 0.55F) : ThemeRenderer.getBorder();
            Gfx.roundOutline(var0, var3, var4, var5, var6, var7, 0.8F, Col.alpha(var12, var8 * 0.9F));
         } else {
            Gfx.roundGradient(var0, var3, var4, var5, var6, var7, Col.alpha(var14, var8), Col.alpha(var11, var8));
            int var15 = var9 != 0 ? Col.lerp(ThemeRenderer.getReGlassRimTR(), var9, 0.55F) : ThemeRenderer.getReGlassRimTR();
            Gfx.roundOutlineSpecular(
               var0,
               var3,
               var4,
               var5,
               var6,
               var7,
               0.85F,
               Col.alpha(ThemeRenderer.getReGlassRimTL(), var8),
               Col.alpha(var15, var8),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var8),
               Col.alpha(ThemeRenderer.getReGlassRimBR(), var8)
            );
         }
      } else if (var2 == UiTheme.TERMINAL) {
         Gfx.round(var0, var3, var4, var5, var6, Math.min(var7, 2.5F), Col.alpha(ThemeRenderer.getPanelBg(), var8 * 0.95F));
         int var13 = var9 != 0 ? var9 : ThemeRenderer.getBorder();
         Gfx.roundOutline(var0, var3, var4, var5, var6, Math.min(var7, 2.5F), 0.85F, Col.alpha(var13, var8));
      } else {
         Gfx.roundGradient(
            var0, var3, var4, var5, var6, var7, Col.alpha(ThemeRenderer.getPanelBg(), var8 * 0.95F), Col.alpha(ThemeRenderer.getPanelBgBottom(), var8 * 0.96F)
         );
         int var10 = var9 != 0 ? Col.lerp(ThemeRenderer.getBorder(), var9, 0.6F) : ThemeRenderer.getBorder();
         Gfx.roundOutline(var0, var3, var4, var5, var6, var7, 0.75F, Col.alpha(var10, var8 * 0.92F));
      }
   }

   private static String resolveFont(LZConfig var0) {
      if (var0 != null && !var0.hudRound) {
         return "minecraft";
      } else {
         return var0 != null && var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
      }
   }

   private static float place(float var0, float var1, float var2, float var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   private static void clearBox(int var0) {
      BOX[var0][0] = 0.0F;
      BOX[var0][1] = 0.0F;
      BOX[var0][2] = 0.0F;
      BOX[var0][3] = 0.0F;
   }

   public static void clearAll() {
      for (int var0 = 0; var0 < 5; var0++) {
         CHATS[var0].active = false;
      }

      ALERT.active = false;
      FEEDBACK.active = false;

      for (int var1 = 0; var1 < 12; var1++) {
         SPARKLES[var1].active = false;
      }

      anchorInit = false;
   }

   static {
      for (int var0 = 0; var0 < 5; var0++) {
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
      StreamPlatform platform = StreamPlatform.YOUTUBE;
      PlatformRoleKind role = PlatformRoleKind.VIEWER;
      String platformTag = "YT";
      int platformColor = -50384;
      String roleBadge = "";
      int roleColor = -1906448;
      String username = "";
      String message = "";
      String amountLabel = "";
      boolean isPaid;
      long createdAtMs;
      float slideAnim;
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
      MutableComponent worldPlatComp;
      MutableComponent worldRoleComp;
      MutableComponent worldUserComp;
      MutableComponent worldBodyComp;

      void fill(StreamPlatform var1, PlatformRoleKind var2, String var3, String var4, String var5, String var6, long var7) {
         this.active = true;
         this.platform = var1 != null ? var1 : StreamPlatform.YOUTUBE;
         this.role = var2 != null ? var2 : PlatformRoleKind.VIEWER;
         this.platformTag = this.platform.shortTag;
         this.platformColor = this.platform.accentColor;
         String var9 = var5 != null && !var5.isEmpty() ? var5.trim() : this.role.badgeText;
         if (var9.startsWith("[") && var9.endsWith("]") && var9.length() > 2) {
            var9 = var9.substring(1, var9.length() - 1).trim();
         }

         this.roleBadge = var9;
         this.roleColor = resolveCategoryBadgeColor(this.roleBadge, this.role.colorArgb);
         this.username = var3 == null ? "Viewer" : var3;
         this.message = var4 == null ? "" : var4.replace('\n', ' ').replace('\r', ' ').trim();
         this.amountLabel = var6 == null ? "" : var6;
         this.isPaid = this.role == PlatformRoleKind.DONOR || !this.amountLabel.isEmpty();
         this.createdAtMs = var7;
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
         this.worldPlatComp = Component.literal(this.worldPlatStr);
         if (!this.roleBadge.isEmpty()) {
            this.worldRoleStr = "[" + this.roleBadge + "] ";
            this.worldRoleComp = Component.literal(this.worldRoleStr);
         } else {
            this.worldRoleStr = "";
            this.worldRoleComp = null;
         }

         String var10 = this.amountLabel.isEmpty() ? this.username : this.username + " (" + this.amountLabel + ")";
         this.worldUserComp = Component.literal(var10);
         String var11 = this.message.length() > 46 ? this.message.substring(0, 45) + "\u2026" : this.message;
         this.worldBodyComp = Component.literal(var11);
      }

      void ensureUiWidths(int var1, float var2) {
         if (this.cachedUiStyleOrd != var1 || !(Math.abs(this.cachedUiSc - var2) <= 1.0E-4F)) {
            this.cachedUiStyleOrd = var1;
            this.cachedUiSc = var2;
            if (var1 == LZConfig.StreamChatUiStyle.MINIMAL_TICKER.ordinal()) {
               this.cachedBracketTagW = Gfx.textWidth(this.cachedBracketTag, Ui.FB, 5.6F * var2);
               this.cachedAmountW = this.amountLabel.isEmpty() ? 0.0F : Gfx.textWidth(this.amountLabel, Ui.FB, 5.8F * var2);
            } else if (var1 == LZConfig.StreamChatUiStyle.FLOATING_BUBBLE.ordinal()) {
               this.cachedRoleBadgeW = this.roleBadge.isEmpty() ? 0.0F : Gfx.textWidth(this.roleBadge, Ui.FB, 5.0F * var2);
            } else if (var1 == LZConfig.StreamChatUiStyle.NEON_TERMINAL.ordinal()) {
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
         } else {
            this.cachedUserEllSrc = var1;
            this.cachedUserEllHdrFs = var2;
            this.cachedUserEllMaxW = var3;
            this.cachedUserEllVal = Gfx.ellipsize(var1, Ui.FB, var2, var3);
            return this.cachedUserEllVal;
         }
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
         this.platform = var1.platform;
         this.role = var1.role;
         this.platformTag = var1.platformTag;
         this.platformColor = var1.platformColor;
         this.roleBadge = var1.roleBadge;
         this.roleColor = var1.roleColor;
         this.username = var1.username;
         this.message = var1.message;
         this.amountLabel = var1.amountLabel;
         this.isPaid = var1.isPaid;
         this.createdAtMs = var1.createdAtMs;
         this.slideAnim = var1.slideAnim;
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
