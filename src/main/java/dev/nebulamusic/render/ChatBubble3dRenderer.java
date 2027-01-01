package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.mixin.GameRendererAccessor;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_758;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import net.minecraft.class_758.class_4596;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ChatBubble3dRenderer {
   private static final int FULL_LIGHT = 15728880;
   private static final float BASE_WORLD_SCALE = 0.0115F;
   private static final float CARD_W_PX = 166.0F;
   private static final float CARD_PAD_X = 7.0F;
   private static final float CARD_PAD_Y = 6.0F;
   private static final float AVATAR_SIZE_PX = 20.0F;
   private static final float LINE_HEIGHT_PX = 10.5F;
   private static final double MAX_RENDER_DIST_SQ = 256.0;
   private static final List<ChatBubble3dManager.BubbleEntry> SNAPSHOT = new ArrayList<>(24);
   private static final List<String> WRAPPED_LINES = new ArrayList<>(4);
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f CARD_MAT = new Matrix4f();
   private static final Matrix4f BASE_TEXT_MAT = new Matrix4f();
   private static final Matrix4f TEXT_MAT = new Matrix4f();
   private static final Matrix4f PART_MAT = new Matrix4f();
   private static final ChatBubblePopMath.CardState POP_STATE = new ChatBubblePopMath.CardState();
   private static final ChatBubblePopMath.Fragment POP_FRAG = new ChatBubblePopMath.Fragment();
   private static final Vector3f AXIS_RIGHT = new Vector3f();
   private static final Vector3f AXIS_UP = new Vector3f();
   private static final Vector3f AXIS_NORM = new Vector3f();

   private ChatBubble3dRenderer() {
   }

   public static void renderWorld3D(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (!ChatBubble3dManager.is3dBubblesActive(var2)) {
         ChatBubble3dManager.clearTargetedBubble();
      }
      if (ChatBubble3dManager.is3dBubblesActive(var2) && !Hud.hideForScreenshot) {
         boolean var3 = ChatBubble3dManager.hasActiveSimulated();
         boolean var4 = var2.streamBridgeEnabled && StreamBridgeManager.get().isActivated();
         if (!var4 && !var3) {
            ChatBubble3dManager.clearTargetedBubble();
         } else {
            if (var4) {
               StreamHudRenderer.tickPipeline();
            }

            class_310 var5 = class_310.method_1551();
            if (var5 != null && var5.field_1687 != null && var5.field_1724 != null && var5.field_1772 != null && var5.field_1773 != null) {
               long var6 = System.currentTimeMillis();
               ChatBubble3dManager.collectActiveSnapshot(SNAPSHOT, var6);
               if (SNAPSHOT.isEmpty()) {
                  ChatBubble3dManager.clearTargetedBubble();
               } else {
                  if (var1 == null) {
                     var1 = var5.method_22940().method_23000();
                  }

                  boolean var8 = ThemeRenderer.isTerminal();
                  boolean var9 = ThemeRenderer.isGlassTheme();
                  NebulaConfig.ChatBubbleTheme var10 = var2.bubbleTheme();
                  boolean var11 = var10 != NebulaConfig.ChatBubbleTheme.DEFAULT;
                  boolean var12 = var2.avatarShape() == NebulaConfig.ChatAvatarShape.SQUARE;
                  int var13 = var10.ordinal();
                  class_2960 var14 = var8 ? ZymuImageTextureCache.getBubbleCardSharpTexture() : ZymuImageTextureCache.getBubbleCardWhiteGlassTexture();
                  class_2960 var15 = var8 ? ZymuImageTextureCache.getBubbleCardSharpRimTexture() : ZymuImageTextureCache.getBubbleCardRimTexture();
                  class_2960 var16 = ZymuImageTextureCache.getBubbleCardWhiteGlassTexture();
                  if (var11 || var14 != null && var15 != null) {
                     class_4184 var17 = var5.field_1773.method_19418();
                     class_243 var18 = var17.method_71156();
                     Vector3fc var19 = var17.method_19335();
                     class_327 var20 = var5.field_1772;
                     Matrix4f var21 = var0.method_23760().method_23761();
                     float var22 = ChatBubble3dManager.clampScale(var2.chatBubble3dScale);
                     float var23 = Math.max(0.25F, Math.min(1.0F, var2.streamHudOpacity));
                     boolean var24 = var2.chatDirection() == NebulaConfig.StreamChatDirection.TOP_TO_BOTTOM;
                     double var25 = var24 ? -1.0 : 1.0;
                     int var27 = var9 ? ThemeRenderer.getReGlassPanelTop() : ThemeRenderer.getPanelBg();
                     int var28 = ThemeRenderer.getBorder();
                     int var29 = ThemeRenderer.getAccent() & 16777215;
                     int var30 = ThemeRenderer.getAccentSecondary() & 16777215;
                     int var31 = ThemeRenderer.getTextPrimary() & 16777215;
                     int var32 = var2.chatBubble3dInteractEnabled ? ChatBubble3dManager.getTargetedBubbleId() : -1;
                     GpuBufferSlice var33 = null;
                     boolean var34 = false;
                     var0.method_22903();

                     try {
                        try {
                           var33 = RenderSystem.getShaderFog();
                           class_758 var35 = ((GameRendererAccessor)var5.field_1773).nebula$fogRenderer();
                           if (var35 != null) {
                              RenderSystem.setShaderFog(var35.method_71109(class_4596.field_60101));
                              var34 = true;
                           }
                        } catch (Throwable var109) {
                           var33 = null;
                           var34 = false;
                        }

                        for (int var111 = 0; var111 < SNAPSHOT.size(); var111++) {
                           ChatBubble3dManager.BubbleEntry var36 = SNAPSHOT.get(var111);
                           if ((var36.simulated || var4) && !var36.isExpired(var6)) {
                              long var37 = Math.max(0L, var6 - var36.createdAtMs);
                              float var39 = 1.0F;
                              float var40 = 1.0F;
                              if (var37 < 250L) {
                                 float var41 = (float)var37 / 250.0F;
                                 var40 = Anim.easeOutCubic(var41);
                                 var39 = 0.55F + 0.45F * Anim.easeOutBack(var41);
                              }

                              float var112 = 1.0F;
                              if (!var36.pinned) {
                                 long var42 = var36.durationMs - 500L;
                                 if (var36.activeLifeMs > var42) {
                                    float var44 = 1.0F - (float)(var36.activeLifeMs - var42) / 500.0F;
                                    var112 = Math.max(0.0F, Anim.easeOutCubic(var44));
                                 }

                                 if (var36.forcedFadeStartMs > 0L) {
                                    long var114 = Math.max(0L, var6 - var36.forcedFadeStartMs);
                                    float var46 = 1.0F - (float)var114 / 500.0F;
                                    var112 = Math.min(var112, Math.max(0.0F, Anim.easeOutCubic(var46)));
                                 }
                              }

                              boolean var113 = var36.dismissStartMs > 0L;
                              float var43 = 0.0F;
                              if (var113) {
                                 long var115 = ChatBubblePopMath.durationMs(var36.dismissAnimId);
                                 var43 = Math.max(0.0F, Math.min(1.0F, (float)(var6 - var36.dismissStartMs) / (float)Math.max(1L, var115)));
                              }

                              float var116 = var23 * var40 * var112;
                              if (var113 || Math.round(var116 * 255.0F) >= 16) {
                                 float var45 = (float)var36.unpinnedDriftMs * 0.001F;
                                 double var117 = var36.baseX + Math.sin(var45 * 1.55 + var36.swayPhase) * 0.04;
                                 double var48 = var36.baseY + var25 * var45 * 0.12;
                                 double var50 = var36.baseZ + Math.cos(var45 * 1.15 + var36.swayPhase) * 0.025;
                                 double var52 = var117 - var18.field_1352;
                                 double var54 = var48 - var18.field_1351;
                                 double var56 = var50 - var18.field_1350;
                                 double var58 = var52 * var52 + var54 * var54 + var56 * var56;
                                 if (!(var58 > 256.0)) {
                                    double var60 = Math.sqrt(var58);
                                    if (var60 > 0.4 && var19 != null) {
                                       double var62 = (var52 * var19.x() + var54 * var19.y() + var56 * var19.z()) / var60;
                                       if (var62 < 0.1) {
                                          continue;
                                       }
                                    }

                                    double var118 = -var52;
                                    double var64 = -var54;
                                    double var66 = -var56;
                                    double var68 = Math.sqrt(var118 * var118 + var66 * var66);
                                    float var70 = var68 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var118, var66);
                                    float var71 = var68 < 1.0E-4 ? 0.0F : Math.max(-1.12F, Math.min(1.12F, (float)Math.atan2(-var64, var68)));
                                    BILLBOARD_Q.rotationYXZ(var70, var71, 0.0F);
                                    CARD_MAT.set(var21);
                                    CARD_MAT.translate((float)var52, (float)var54, (float)var56);
                                    CARD_MAT.rotate(BILLBOARD_Q);
                                    float var72 = 0.0115F * var22 * var39;
                                    BASE_TEXT_MAT.set(CARD_MAT);
                                    BASE_TEXT_MAT.scale(var72, -var72, var72);
                                    float var73 = var11 ? 10.0F : 0.0F;
                                    float var74 = var11 ? 23.0F : 20.0F;
                                    float var75 = 152.0F - var74 - 6.0F - var73;
                                    wrapLines(var20, var36.message, var75, WRAPPED_LINES);
                                    int var76 = Math.max(1, Math.min(3, WRAPPED_LINES.size()));
                                    float var77 = Math.max(var74, 11.5F + var76 * 10.5F);
                                    float var78 = 12.0F + var77;
                                    float var79 = -83.0F;
                                    float var80 = -var78 * 0.5F;
                                    if (var113) {
                                       ChatBubblePopMath.evalCard(var36.dismissAnimId, var43, 166.0F, var78, POP_STATE);
                                       TEXT_MAT.set(BASE_TEXT_MAT);
                                       TEXT_MAT.translate(POP_STATE.offsetX, POP_STATE.offsetY, POP_STATE.offsetZ);
                                       if (Math.abs(POP_STATE.rollRad) > 5.0E-4F) {
                                          TEXT_MAT.rotateZ(POP_STATE.rollRad);
                                       }

                                       TEXT_MAT.scale(POP_STATE.scaleX, POP_STATE.scaleY, 1.0F);
                                    } else {
                                       POP_STATE.reset();
                                       TEXT_MAT.set(BASE_TEXT_MAT);
                                    }

                                    float var81 = var113 ? var116 * POP_STATE.alpha : var116;
                                    int var82 = Math.max(0, Math.min(255, Math.round(var81 * 255.0F)));
                                    BILLBOARD_Q.transform(AXIS_RIGHT.set(1.0F, 0.0F, 0.0F));
                                    BILLBOARD_Q.transform(AXIS_UP.set(0.0F, 1.0F, 0.0F));
                                    BILLBOARD_Q.transform(AXIS_NORM.set(0.0F, 0.0F, 1.0F));
                                    var36.lastWorldX = var117;
                                    var36.lastWorldY = var48;
                                    var36.lastWorldZ = var50;
                                    var36.lastRightX = AXIS_RIGHT.x;
                                    var36.lastRightY = AXIS_RIGHT.y;
                                    var36.lastRightZ = AXIS_RIGHT.z;
                                    var36.lastUpX = AXIS_UP.x;
                                    var36.lastUpY = AXIS_UP.y;
                                    var36.lastUpZ = AXIS_UP.z;
                                    var36.lastNormalX = AXIS_NORM.x;
                                    var36.lastNormalY = AXIS_NORM.y;
                                    var36.lastNormalZ = AXIS_NORM.z;
                                    var36.lastHalfW = 83.0 * var72;
                                    var36.lastHalfH = var78 * 0.5 * var72;
                                    var36.lastRenderMs = var6;
                                    boolean var83 = !var113 && var36.id == var32;
                                    int var84 = var36.pinned
                                       ? 0xFF000000 | var29
                                       : (
                                          var11
                                             ? ChatBubbleThemeArt.accentRimArgb(var13, var36.isPaid)
                                             : Col.lerp(var28, var36.platformColor, var36.isPaid ? 0.65F : 0.45F)
                                       );
                                    if (var83) {
                                       var84 = Col.lerp(-1, 0xFF000000 | var29, 0.42F);
                                    }

                                    int var85 = Col.alpha(var84, var83 ? Math.min(1.0F, var81 * 1.05F) : (var36.pinned ? var81 * 0.96F : var81 * 0.88F));
                                    class_2960 var86 = var11 ? ZymuImageTextureCache.getThemedBubbleCardTexture(var10, var36.isPaid) : null;
                                    class_2960 var87 = var86 != null ? var86 : var14;
                                    if (POP_STATE.drawFullCard && var82 >= 14) {
                                       if (var86 != null) {
                                          float var88 = Math.max(3.5F, 4.15F);
                                          float var89 = Math.max(4.5F, var78 * 0.12F);
                                          float var90 = Math.max(3.0F, var78 * 0.07F);
                                          int var91 = var82 << 24 | 16777215;
                                          emitTexturedQuad(
                                             (class_4597)var1,
                                             var86,
                                             TEXT_MAT,
                                             var79 - var88,
                                             var80 - var89,
                                             166.0F + var88 * 2.0F,
                                             var78 + var89 + var90,
                                             0.0F,
                                             var91
                                          );
                                          if (var83 && var15 != null) {
                                             int var92 = Col.alpha(var84, var81 * 0.62F);
                                             emitTexturedQuad(
                                                (class_4597)var1, var15, TEXT_MAT, var79 - 2.0F, var80 - 2.0F, 170.0F, var78 + 4.0F, -0.05F, var92
                                             );
                                          } else if (var36.pinned && var15 != null) {
                                             emitTexturedQuad(
                                                (class_4597)var1, var15, TEXT_MAT, var79 - 1.0F, var80 - 1.0F, 168.0F, var78 + 2.0F, -0.04F, var85
                                             );
                                          }

                                          if (!var113 && !Gfx.isUltraPerf() && var16 != null) {
                                             int var129 = ChatBubbleThemeArt.particleRgb(var13, var36.isPaid);
                                             double var93 = var6 % 12000L * 0.001;

                                             for (int var95 = 0; var95 < 3; var95++) {
                                                float var96 = (float)((var93 * 0.55 + var36.id * 0.31 + var95 * 0.33) % 1.0);
                                                float var97 = (0.18F + 0.64F * (float)Math.abs(Math.sin(var36.id + var95 * 2.1))) * 166.0F;
                                                float var98 = var79 + var97 + (float)Math.sin(var93 * 2.0 + var95 * 1.8) * 3.0F;
                                                float var99;
                                                float var100;
                                                if (var10 == NebulaConfig.ChatBubbleTheme.CHRISTMAS) {
                                                   var99 = var80 - 4.0F + var96 * (var78 + 8.0F);
                                                   var100 = (float)Math.sin(var96 * Math.PI) * 0.72F;
                                                } else if (var10 == NebulaConfig.ChatBubbleTheme.BEACH) {
                                                   var99 = var80 + var78 + 3.0F - var96 * (var78 + 7.0F);
                                                   var100 = (float)Math.sin(var96 * Math.PI) * 0.68F;
                                                } else {
                                                   var99 = var80
                                                      + 6.0F
                                                      + (var78 - 12.0F) * (float)((var95 * 0.37 + 0.15) % 1.0)
                                                      + (float)Math.sin(var93 * 2.5 + var95 * 2.0) * 3.0F;
                                                   var100 = 0.35F + 0.55F * (float)Math.abs(Math.sin(var93 * 3.2 + var95));
                                                }

                                                int var101 = Math.max(0, Math.min(255, Math.round(var81 * var100 * 255.0F)));
                                                if (var101 >= 14) {
                                                   emitTexturedQuad((class_4597)var1, var16, TEXT_MAT, var98, var99, 2.2F, 2.2F, -0.11F, var101 << 24 | var129);
                                                }
                                             }
                                          }
                                       } else if (var14 != null && var15 != null) {
                                          int var119 = Col.alpha(var27, var8 ? var81 * 0.94F : var81 * 0.92F);
                                          emitTexturedQuad((class_4597)var1, var14, TEXT_MAT, var79, var80, 166.0F, var78, 0.0F, var119);
                                          emitTexturedQuad((class_4597)var1, var15, TEXT_MAT, var79, var80, 166.0F, var78, -0.04F, var85);
                                          if (var83) {
                                             int var122 = Col.alpha(var84, var81 * 0.55F);
                                             emitTexturedQuad(
                                                (class_4597)var1, var15, TEXT_MAT, var79 - 1.8F, var80 - 1.8F, 169.6F, var78 + 3.6F, -0.06F, var122
                                             );
                                          }
                                       }

                                       if (var113 && POP_STATE.flashMix > 0.04F && var16 != null) {
                                          int var120 = Col.lerp(0xFF000000 | var29, -1, 0.45F) & 16777215;
                                          int var123 = Math.max(0, Math.min(255, Math.round(var81 * POP_STATE.flashMix * 0.55F * 255.0F)));
                                          if (var123 >= 8) {
                                             emitTexturedQuad((class_4597)var1, var16, TEXT_MAT, var79, var80, 166.0F, var78, -0.17F, var123 << 24 | var120);
                                          }
                                       }

                                       float var121 = var79 + 7.0F + (var11 ? 1.0F : 0.0F);
                                       float var124 = var80 + (var78 - var74) * 0.5F;
                                       class_2960 var125 = ZymuImageTextureCache.getAvatarTexture(var36.avatarUrl, var36.username, var36.platformColor, var12);
                                       if (var125 != null) {
                                          int var126 = var82 << 24 | 16777215;
                                          emitTexturedQuad((class_4597)var1, var125, TEXT_MAT, var121, var124, var74, var74, -0.09F, var126);
                                       }

                                       if (var11) {
                                          class_2960 var127 = ZymuImageTextureCache.getThemedAvatarFrameTexture(var10, var36.isPaid, var12);
                                          if (var127 != null) {
                                             float var130 = var74 * 0.09F;
                                             int var133 = var82 << 24 | 16777215;
                                             emitTexturedQuad(
                                                (class_4597)var1,
                                                var127,
                                                TEXT_MAT,
                                                var121 - var130,
                                                var124 - var130,
                                                var74 + var130 * 2.0F,
                                                var74 + var130 * 2.0F,
                                                -0.12F,
                                                var133
                                             );
                                          }

                                          if (var16 != null) {
                                             float var131 = 7.2F;
                                             float var134 = var121 + var74 - var131 + 1.0F;
                                             float var94 = var124 + var74 - var131 + 1.0F;
                                             emitTexturedQuad((class_4597)var1, var16, TEXT_MAT, var134, var94, var131, var131, -0.14F, var82 << 24 | 988970);
                                             emitTexturedQuad(
                                                (class_4597)var1,
                                                var16,
                                                TEXT_MAT,
                                                var134 + 1.1F,
                                                var94 + 1.1F,
                                                var131 - 2.2F,
                                                var131 - 2.2F,
                                                -0.155F,
                                                var82 << 24 | var36.platformColor & 16777215
                                             );
                                          }
                                       }

                                       float var128 = var121 + var74 + 6.0F;
                                       float var132 = var80 + 6.0F;
                                       String var135 = var11
                                          ? (
                                             var36.isPaid && !var36.amountLabel.isEmpty()
                                                ? ""
                                                : "[" + (var36.role == PlatformRoleKind.VIEWER ? "Viewer" : var36.platformTag) + "] "
                                          )
                                          : "[" + var36.platformTag + "] ";
                                       int var136 = var82 << 24
                                          | (var11 ? ChatBubbleThemeArt.headerTagRgb(var13, var36.isPaid) : var36.platformColor & 16777215);
                                       float var137 = 0.0F;
                                       if (!var135.isEmpty()) {
                                          var20.method_27522(
                                             class_2561.method_43470(var135),
                                             var128,
                                             var132,
                                             var136,
                                             var11,
                                             TEXT_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          var137 = var20.method_1727(var135);
                                       }

                                       float var138 = var73;
                                       if (var36.pinned) {
                                          String var139 = "[PIN]";
                                          float var141 = var20.method_1727(var139);
                                          var138 = var141 + 4.0F + var73;
                                          int var143 = var82 << 24 | var29;
                                          var20.method_27522(
                                             class_2561.method_43470(var139),
                                             var79 + 166.0F - 7.0F - var73 - var141,
                                             var132,
                                             var143,
                                             var11,
                                             TEXT_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       String var140 = var11 && var36.isPaid && !var36.amountLabel.isEmpty()
                                          ? "Saweria " + var36.amountLabel + " | " + var36.username
                                          : (var36.amountLabel.isEmpty() ? var36.username : var36.username + " (" + var36.amountLabel + ")");
                                       String var142 = ellipsizeMcFont(var20, var140, Math.max(20.0F, var79 + 166.0F - 7.0F - var138 - (var128 + var137)));
                                       int var144 = var11
                                          ? (var36.isPaid ? ChatBubbleThemeArt.donationHeaderRgb(var13) : ChatBubbleThemeArt.usernameRgb(var13, false))
                                          : (var36.isPaid ? 16096779 : (var36.role == PlatformRoleKind.VIEWER ? var30 : var36.roleColor & 16777215));
                                       int var145 = var82 << 24 | (dev.nebulamusicmusic.config.ChatColors.color(var2.streamChatNamePalette, var144) & 16777215);
                                       var20.method_27522(
                                          class_2561.method_43470(var142),
                                          var128 + var137,
                                          var132,
                                          var145,
                                          var11,
                                          TEXT_MAT,
                                          (class_4597)var1,
                                          class_6415.field_33993,
                                          0,
                                          15728880
                                       );
                                       float var146 = var132 + 11.5F;
                                       int var102 = var82 << 24 | (dev.nebulamusicmusic.config.ChatColors.color(var2.streamChatBodyPalette, var11 ? ChatBubbleThemeArt.bodyRgb(var13, var36.isPaid) : var31) & 16777215);

                                       for (int var103 = 0; var103 < var76; var103++) {
                                          String var104 = WRAPPED_LINES.get(var103);
                                          var20.method_27522(
                                             class_2561.method_43470(var104),
                                             var128,
                                             var146,
                                             var102,
                                             var11,
                                             TEXT_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          var146 += 10.5F;
                                       }
                                    }

                                    if (var113) {
                                       emitDismissEffects(
                                          (class_4597)var1,
                                          BASE_TEXT_MAT,
                                          var36.dismissAnimId,
                                          var43,
                                          166.0F,
                                          var78,
                                          var116,
                                          var86 != null ? 16777215 : var27 & 16777215,
                                          var29,
                                          var30,
                                          var36.platformColor & 16777215,
                                          var87,
                                          var16,
                                          var86 != null
                                       );
                                    }
                                 }
                              }
                           }
                        }

                        if (var2.chatBubble3dInteractEnabled) {
                           ChatBubble3dManager.updateCrosshairTarget(var5, 6.5);
                        } else {
                           ChatBubble3dManager.clearTargetedBubble();
                        }
                     } finally {
                        if (var1 instanceof class_4598 var106) {
                           var106.method_22993();
                        }

                        if (var34 && var33 != null) {
                           RenderSystem.setShaderFog(var33);
                        }

                        var0.method_22909();
                     }
                  }
               }
            }
         }
      } else {
         ChatBubble3dManager.clearTargetedBubble();
      }
   }

   private static void emitDismissEffects(
      class_4597 var0,
      Matrix4f var1,
      int var2,
      float var3,
      float var4,
      float var5,
      float var6,
      int var7,
      int var8,
      int var9,
      int var10,
      class_2960 var11,
      class_2960 var12,
      boolean var13
   ) {
      int var14 = Col.lerp(0xFF000000 | var8, -1, 0.25F) & 16777215;
      int var15 = Col.lerp(0xFF000000 | var9, 0xFF000000 | var10, 0.35F) & 16777215;
      if (POP_STATE.drawSlicedHalves && var11 != null) {
         int var16 = Math.max(0, Math.min(255, Math.round(var6 * POP_STATE.sliceAlpha * 255.0F)));
         if (var16 >= 10) {
            int var17 = var16 << 24 | (var13 ? 16777215 : var7);
            float var18 = var5 * 0.5F;
            PART_MAT.set(var1);
            PART_MAT.translate(POP_STATE.sliceTopOffX, -var18 * 0.5F + POP_STATE.sliceTopOffY, -0.05F);
            if (Math.abs(POP_STATE.sliceTopRoll) > 0.001F) {
               PART_MAT.rotateZ(POP_STATE.sliceTopRoll);
            }

            emitTexturedQuadUv(var0, var11, PART_MAT, -var4 * 0.5F, -var18 * 0.5F, var4, var18, 0.0F, 0.0F, 0.0F, 1.0F, 0.5F, var17);
            PART_MAT.set(var1);
            PART_MAT.translate(POP_STATE.sliceBotOffX, var18 * 0.5F + POP_STATE.sliceBotOffY, -0.02F);
            if (Math.abs(POP_STATE.sliceBotRoll) > 0.001F) {
               PART_MAT.rotateZ(POP_STATE.sliceBotRoll);
            }

            emitTexturedQuadUv(var0, var11, PART_MAT, -var4 * 0.5F, -var18 * 0.5F, var4, var18, 0.0F, 0.0F, 0.5F, 1.0F, 1.0F, var17);
         }
      }

      if (POP_STATE.slashAlpha > 0.02F && var12 != null) {
         int var19 = Math.max(0, Math.min(255, Math.round(var6 * POP_STATE.slashAlpha * 255.0F)));
         if (var19 >= 10) {
            float var26 = var4 * (0.25F + 1.08F * POP_STATE.slashProgress);
            PART_MAT.set(var1);
            PART_MAT.translate(0.0F, 0.0F, -0.22F);
            PART_MAT.rotateZ(-0.12F);
            int var28 = Math.max(0, Math.round(var19 * 0.55F)) << 24 | var8;
            emitTexturedQuad(var0, var12, PART_MAT, -var26 * 0.5F, -3.4F, var26, 6.8F, 0.0F, var28);
            emitTexturedQuad(var0, var12, PART_MAT, -var26 * 0.48F, -1.2F, var26 * 0.96F, 2.4F, -0.02F, var19 << 24 | 16777215);
         }
      }

      switch (var2) {
         case 1:
            if (var11 != null) {
               for (int var25 = 0; var25 < 10; var25++) {
                  ChatBubblePopMath.evalShatterShard(var25, var3, var4, var5, POP_FRAG);
                  int var27 = Math.max(0, Math.min(255, Math.round(var6 * POP_FRAG.alpha * 255.0F)));
                  if (var27 >= 10 && !(POP_FRAG.w < 0.5F) && !(POP_FRAG.h < 0.5F)) {
                     PART_MAT.set(var1);
                     PART_MAT.translate(POP_FRAG.ox, POP_FRAG.oy, POP_FRAG.oz);
                     if (Math.abs(POP_FRAG.rollRad) > 0.001F) {
                        PART_MAT.rotateZ(POP_FRAG.rollRad);
                     }

                     int var29 = POP_FRAG.useAccent
                        ? Col.lerp(0xFF000000 | (var13 ? 16777215 : var7), 0xFF000000 | var14, 0.45F) & 16777215
                        : (var13 ? 16777215 : var7);
                     emitTexturedQuadUv(
                        var0,
                        var11,
                        PART_MAT,
                        -POP_FRAG.w * 0.5F,
                        -POP_FRAG.h * 0.5F,
                        POP_FRAG.w,
                        POP_FRAG.h,
                        0.0F,
                        POP_FRAG.u0,
                        POP_FRAG.v0,
                        POP_FRAG.u1,
                        POP_FRAG.v1,
                        var27 << 24 | var29
                     );
                  }
               }
            }
            break;
         case 2:
            if (var12 != null) {
               for (int var24 = 0; var24 < 10; var24++) {
                  ChatBubblePopMath.evalVortexSpark(var24, var3, var4, var5, POP_FRAG);
                  emitDotFragment(var0, var12, var1, var6, var14, var15);
               }
            }
            break;
         case 3:
            if (var12 != null) {
               for (int var23 = 0; var23 < 8; var23++) {
                  ChatBubblePopMath.evalSliceSpark(var23, var3, var4, var5, POP_FRAG);
                  emitDotFragment(var0, var12, var1, var6, 16777215, var8);
               }
            }
            break;
         case 4:
            if (var12 != null) {
               for (int var22 = 0; var22 < 12; var22++) {
                  ChatBubblePopMath.evalImplodeRing(var22, var3, var4, var5, POP_FRAG);
                  emitDotFragment(var0, var12, var1, var6, var14, var15);
               }
            }
            break;
         case 5:
            if (var12 != null) {
               for (int var21 = 0; var21 < 16; var21++) {
                  ChatBubblePopMath.evalAscendPixel(var21, var3, var4, var5, POP_FRAG);
                  emitDotFragment(var0, var12, var1, var6, var14, var15);
               }
            }
            break;
         default:
            if (var12 != null) {
               for (int var20 = 0; var20 < 8; var20++) {
                  ChatBubblePopMath.evalPopSpark(var20, var3, var4, var5, POP_FRAG);
                  emitDotFragment(var0, var12, var1, var6, var14, var15);
               }
            }
      }
   }

   private static void emitDotFragment(class_4597 var0, class_2960 var1, Matrix4f var2, float var3, int var4, int var5) {
      int var6 = Math.max(0, Math.min(255, Math.round(var3 * POP_FRAG.alpha * 255.0F)));
      if (var6 >= 10 && !(POP_FRAG.w < 0.4F) && !(POP_FRAG.h < 0.4F)) {
         PART_MAT.set(var2);
         PART_MAT.translate(POP_FRAG.ox, POP_FRAG.oy, POP_FRAG.oz);
         if (Math.abs(POP_FRAG.rollRad) > 0.001F) {
            PART_MAT.rotateZ(POP_FRAG.rollRad);
         }

         int var7 = POP_FRAG.useAccent ? var4 : var5;
         emitTexturedQuad(var0, var1, PART_MAT, -POP_FRAG.w * 0.5F, -POP_FRAG.h * 0.5F, POP_FRAG.w, POP_FRAG.h, 0.0F, var6 << 24 | var7);
      }
   }

   static void emitTexturedQuad(class_4597 var0, class_2960 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      emitTexturedQuadUv(var0, var1, var2, var3, var4, var5, var6, var7, 0.0F, 0.0F, 1.0F, 1.0F, var8);
   }

   static void emitTexturedQuadUv(
      class_4597 var0,
      class_2960 var1,
      Matrix4f var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      int var12
   ) {
      if (var1 != null && var12 >>> 24 >= 4) {
         class_1921 var13 = class_12249.method_76014(var1);
         class_4588 var14 = var0.method_73477(var13);
         float var15 = var3 + var5;
         float var16 = var4 + var6;
         emitVert(var14, var2, var3, var4, var7, var8, var9, var12);
         emitVert(var14, var2, var3, var16, var7, var8, var11, var12);
         emitVert(var14, var2, var15, var16, var7, var10, var11, var12);
         emitVert(var14, var2, var15, var4, var7, var10, var9, var12);
         emitVert(var14, var2, var15, var4, var7, var10, var9, var12);
         emitVert(var14, var2, var15, var16, var7, var10, var11, var12);
         emitVert(var14, var2, var3, var16, var7, var8, var11, var12);
         emitVert(var14, var2, var3, var4, var7, var8, var9, var12);
      }
   }

   private static void emitVert(class_4588 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      var0.method_22918(var1, var2, var3, var4)
         .method_39415(var7)
         .method_22913(var5, var6)
         .method_22922(0)
         .method_60803(15728880)
         .method_22914(0.0F, 1.0F, 0.0F);
   }

   private static void wrapLines(class_327 var0, String var1, float var2, List<String> var3) {
      var3.clear();
      if (var1 != null && !var1.isBlank()) {
         String var4 = var1.trim();

         while (!var4.isEmpty() && var3.size() < 2) {
            if (var0.method_1727(var4) <= var2) {
               var3.add(var4);
               var4 = "";
               break;
            }

            int var5 = var4.length();
            int var6 = 1;

            while (true) {
               if (var6 <= var4.length()) {
                  if (!(var0.method_1727(var4.substring(0, var6)) > var2)) {
                     var6++;
                     continue;
                  }

                  var5 = Math.max(1, var6 - 1);
               }

               var6 = var4.lastIndexOf(32, var5);
               if (var6 > 3) {
                  var5 = var6;
               }

               var3.add(var4.substring(0, var5).trim());
               var4 = var4.substring(var5).trim();
               break;
            }
         }

         if (!var4.isEmpty()) {
            var3.add(ellipsizeMcFont(var0, var4, var2));
         }
      } else {
         var3.add("");
      }
   }

   private static String ellipsizeMcFont(class_327 var0, String var1, float var2) {
      if (var1 != null && !var1.isEmpty()) {
         if (var0.method_1727(var1) <= var2) {
            return var1;
         }

         String var3 = "…";
         int var4 = 0;
         int var5 = var1.length();

         while (var4 < var5) {
            int var6 = var4 + var5 + 1 >>> 1;
            if (var0.method_1727(var1.substring(0, var6) + var3) <= var2) {
               var4 = var6;
            } else {
               var5 = var6 - 1;
            }
         }

         return var4 <= 0 ? var3 : var1.substring(0, var4).trim() + var3;
      } else {
         return "";
      }
   }
}
