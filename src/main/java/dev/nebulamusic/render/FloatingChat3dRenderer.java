package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class FloatingChat3dRenderer {
   private static final int MAX_BUBBLES = 12;
   private static final long BUBBLE_TTL_MS = 6000L;
   private static final long FADE_IN_MS = 300L;
   private static final long FADE_OUT_MS = 1250L;
   private static final int FULL_LIGHT = 15728880;
   private static final FloatingChat3dRenderer.ChatBubble[] BUBBLES = new FloatingChat3dRenderer.ChatBubble[12];
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f BUBBLE_MAT = new Matrix4f();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static int spawnSeq = 0;

   private FloatingChat3dRenderer() {
   }

   public static void onIncomingChat(IncomingChatMessage var0, long var1) {
      if (var0 != null && !var0.isLikeEvent()) {
         NebulaConfig var3 = ConfigManager.get();
         if (var3 != null && var3.enabled && var3.streamBridgeEnabled && var3.streamFloatingChat3dEnabled) {
            if (StreamBridgeManager.get().isActivated()) {
               class_310 var4 = class_310.method_1551();
               if (var4 != null && var4.field_1687 != null && var4.field_1724 != null) {
                  int var5 = -1;
                  long var6 = Long.MAX_VALUE;

                  for (int var8 = 0; var8 < 12; var8++) {
                     if (!BUBBLES[var8].active) {
                        var5 = var8;
                        break;
                     }

                     if (BUBBLES[var8].createdAtMs < var6) {
                        var6 = BUBBLES[var8].createdAtMs;
                        var5 = var8;
                     }
                  }

                  if (var5 < 0) {
                     var5 = 0;
                  }

                  class_243 var46 = var4.field_1724.method_30950(1.0F);
                  double var9 = var46 != null ? var46.field_1352 : Proj.cx;
                  double var11 = var46 != null ? var46.field_1351 : Proj.cy;
                  double var13 = var11 - 1.62;
                  double var15 = var46 != null ? var46.field_1350 : Proj.cz;
                  int var17 = ++spawnSeq;
                  long var18 = var1 * 31L + var17 * 7919L;
                  float var20 = Anim.hash01(var18 + 11L);
                  float var21 = Anim.hash01(var18 + 29L);
                  float var22 = Anim.hash01(var18 + 53L);
                  float var23 = Anim.hash01(var18 + 71L);
                  double var24 = 2.2 + var21 * 2.3;
                  double var26 = var13 + 0.5 + var22 * 1.9;
                  double var28;
                  if (var23 < 0.5F) {
                     var28 = 34.0 + var20 * 116.0;
                  } else {
                     var28 = -(34.0 + var20 * 116.0);
                  }

                  double var30 = Math.toRadians(Proj.yaw + var28);
                  double var32 = -Math.sin(var30);
                  double var34 = Math.cos(var30);
                  double var36 = rayClearance(var4, var9, var26, var15, var32, var34, var24 + 0.45);
                  if (var36 < var24 + 0.2) {
                     var24 = Math.max(1.65, var36 - 0.4);
                  }

                  double var38 = var9 + var32 * var24;
                  double var40 = var15 + var34 * var24;
                  String var42 = var0.displayName != null && !var0.displayName.isEmpty() ? var0.displayName : var0.username;
                  String var43 = var42 != null && !var42.isEmpty() ? var42.trim() : "Viewer";
                  String var44 = var0.filteredMessage != null && !var0.filteredMessage.isEmpty() ? var0.filteredMessage : var0.rawMessage;
                  String var45 = var44 == null ? "" : var44.replace('\n', ' ').replace('\r', ' ').trim();
                  if (!var45.isEmpty()) {
                     BUBBLES[var5].fill(var0.platform, var0.role, var43, var0.avatarUrl, var45, var0.amountLabel, var38, var26, var40, var1, var17);
                  }
               }
            }
         }
      }
   }

   public static void renderWorld3D(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null && var2.enabled && var2.streamBridgeEnabled && var2.streamFloatingChat3dEnabled && var2.enable3dChatBubbles && !Hud.hideForScreenshot) {
         if (StreamBridgeManager.get().isActivated()) {
            StreamHudRenderer.tickPipeline();
            class_310 var3 = class_310.method_1551();
            if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null && var3.field_1773 != null) {
               long var4 = System.currentTimeMillis();
               boolean var6 = false;

               for (int var7 = 0; var7 < 12; var7++) {
                  FloatingChat3dRenderer.ChatBubble var8 = BUBBLES[var7];
                  if (var8.active) {
                     if (var4 - var8.createdAtMs >= 6000L) {
                        var8.active = false;
                     } else {
                        var6 = true;
                     }
                  }
               }

               if (var6) {
                  if (var1 == null) {
                     var1 = var3.method_22940().method_23000();
                  }

                  class_4184 var73 = var3.field_1773.method_19418();
                  class_243 var74 = var73.method_71156();
                  class_327 var9 = var3.field_1772;
                  Matrix4f var10 = var0.method_23760().method_23761();
                  float var11 = Math.max(0.5F, Math.min(2.0F, var2.streamFloatingChat3dScale));
                  float var12 = Math.max(0.25F, Math.min(1.0F, var2.streamHudOpacity));
                  NebulaConfig.ChatBubbleTheme var13 = var2.bubbleTheme();
                  boolean var14 = var13 != NebulaConfig.ChatBubbleTheme.DEFAULT;
                  boolean var15 = var2.avatarShape() == NebulaConfig.ChatAvatarShape.SQUARE;
                  int var16 = var13.ordinal();
                  class_2960 var17 = ZymuImageTextureCache.getBubbleCardWhiteGlassTexture();
                  int var18 = ThemeRenderer.getPanelBg() & 16777215;
                  int var19 = ThemeRenderer.getAccent() & 16777215;
                  int var20 = ThemeRenderer.getTextPrimary() & 16777215;
                  int var21 = ThemeRenderer.getAccentSecondary() & 16777215;

                  for (int var22 = 0; var22 < 12; var22++) {
                     FloatingChat3dRenderer.ChatBubble var23 = BUBBLES[var22];
                     if (var23.active) {
                        long var24 = Math.max(0L, var4 - var23.createdAtMs);
                        if (var24 >= 6000L) {
                           var23.active = false;
                        } else {
                           float var26 = 1.0F;
                           float var27 = 1.0F;
                           if (var24 < 300L) {
                              float var28 = (float)var24 / 300.0F;
                              var26 = Anim.easeOutCubic(var28);
                              var27 = 0.78F + 0.22F * Anim.easeOutBack(var28);
                           } else if (var24 > 4750L) {
                              float var77 = 1.0F - (float)(var24 - 4750L) / 1250.0F;
                              var26 = Math.max(0.0F, Anim.easeOutCubic(var77));
                           }

                           var26 *= var12;
                           int var78 = Math.max(0, Math.min(255, (int)(var26 * 255.0F)));
                           int var29 = Math.max(0, Math.min(210, (int)(var26 * 175.0F)));
                           if (var78 >= 22) {
                              float var30 = (float)var24 * 0.001F;
                              double var31 = var30 * 0.24;
                              double var33 = Math.sin(var30 * 1.4 + var23.seedOffset) * 0.035;
                              double var35 = var23.baseX + var33;
                              double var37 = var23.baseY + var31;
                              double var39 = var23.baseZ;
                              double var41 = var74.field_1352 - var35;
                              double var43 = var74.field_1351 - var37;
                              double var45 = var74.field_1350 - var39;
                              double var47 = Math.sqrt(var41 * var41 + var45 * var45);
                              float var49 = var47 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var41, var45);
                              float var50 = var47 < 1.0E-4 ? 0.0F : Math.max(-0.72F, Math.min(0.72F, (float)Math.atan2(-var43, var47)));
                              BILLBOARD_Q.rotationYXZ(var49, var50, 0.0F);
                              BUBBLE_MAT.set(var10);
                              BUBBLE_MAT.translate((float)(var35 - var74.field_1352), (float)(var37 - var74.field_1351), (float)(var39 - var74.field_1350));
                              BUBBLE_MAT.rotate(BILLBOARD_Q);
                              float var51 = 0.015F * var11 * var27;
                              LINE_MAT.set(BUBBLE_MAT);
                              LINE_MAT.scale(var51, -var51, var51);
                              int var52 = var29 << 24 | var18;
                              float var53 = var23.platComp != null ? var9.method_1727(var23.platStr) : 0.0F;
                              float var54 = var23.userComp != null ? var9.method_1727(var23.userStr) : 0.0F;
                              float var55 = var23.line1Comp != null ? var9.method_1727(var23.line1Str) : 0.0F;
                              float var56 = var23.line2Comp != null ? var9.method_1727(var23.line2Str) : 0.0F;
                              if (var14) {
                                 class_2960 var57 = ZymuImageTextureCache.getThemedBubbleCardTexture(var13, var23.isPaid);
                                 float var58 = 21.0F;
                                 float var59 = Math.max(82.0F, Math.max(var53 + var54, Math.max(var55, var56)));
                                 float var60 = Math.max(138.0F, 10.0F + var58 + 6.0F + var59 + 16.0F);
                                 float var61 = var23.line2Comp != null ? 40.0F : 31.0F;
                                 float var62 = -var60 * 0.5F;
                                 float var63 = -var61 * 0.5F;
                                 if (var57 != null) {
                                    float var64 = Math.max(3.0F, var60 * 0.025F);
                                    float var65 = Math.max(4.0F, var61 * 0.12F);
                                    float var66 = Math.max(2.5F, var61 * 0.07F);
                                    ChatBubble3dRenderer.emitTexturedQuad(
                                       (class_4597)var1,
                                       var57,
                                       LINE_MAT,
                                       var62 - var64,
                                       var63 - var65,
                                       var60 + var64 * 2.0F,
                                       var61 + var65 + var66,
                                       0.0F,
                                       var78 << 24 | 16777215
                                    );
                                 }

                                 float var85 = var62 + 7.5F;
                                 float var86 = var63 + (var61 - var58) * 0.5F;
                                 class_2960 var87 = ZymuImageTextureCache.getAvatarTexture(var23.avatarUrl, var23.rawUsername, var23.platformColor, var15);
                                 if (var87 != null) {
                                    ChatBubble3dRenderer.emitTexturedQuad(
                                       (class_4597)var1, var87, LINE_MAT, var85, var86, var58, var58, -0.09F, var78 << 24 | 16777215
                                    );
                                 }

                                 class_2960 var67 = ZymuImageTextureCache.getThemedAvatarFrameTexture(var13, var23.isPaid, var15);
                                 if (var67 != null) {
                                    float var68 = var58 * 0.09F;
                                    ChatBubble3dRenderer.emitTexturedQuad(
                                       (class_4597)var1,
                                       var67,
                                       LINE_MAT,
                                       var85 - var68,
                                       var86 - var68,
                                       var58 + var68 * 2.0F,
                                       var58 + var68 * 2.0F,
                                       -0.12F,
                                       var78 << 24 | 16777215
                                    );
                                 }

                                 if (var17 != null) {
                                    float var88 = 6.5F;
                                    float var69 = var85 + var58 - var88 + 1.0F;
                                    float var70 = var86 + var58 - var88 + 1.0F;
                                    ChatBubble3dRenderer.emitTexturedQuad(
                                       (class_4597)var1, var17, LINE_MAT, var69, var70, var88, var88, -0.14F, var78 << 24 | 988970
                                    );
                                    ChatBubble3dRenderer.emitTexturedQuad(
                                       (class_4597)var1,
                                       var17,
                                       LINE_MAT,
                                       var69 + 1.0F,
                                       var70 + 1.0F,
                                       var88 - 2.0F,
                                       var88 - 2.0F,
                                       -0.155F,
                                       var78 << 24 | var23.platformColor & 16777215
                                    );
                                 }

                                 float var89 = var85 + var58 + 6.0F;
                                 float var90 = var63 + (var23.line2Comp != null ? 5.5F : 6.0F);
                                 int var91 = var78 << 24 | ChatBubbleThemeArt.headerTagRgb(var16, var23.isPaid);
                                 int var71 = var78 << 24
                                    | (dev.nebulamusicmusic.config.ChatColors.color(var2.streamChatNamePalette, var23.isPaid ? ChatBubbleThemeArt.donationHeaderRgb(var16) : ChatBubbleThemeArt.usernameRgb(var16, false)) & 16777215);
                                 int var72 = var78 << 24 | (dev.nebulamusicmusic.config.ChatColors.color(var2.streamChatBodyPalette, ChatBubbleThemeArt.bodyRgb(var16, var23.isPaid)) & 16777215);
                                 if (var23.platComp != null) {
                                    var9.method_27522(
                                       var23.platComp, var89, var90, var91, true, LINE_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 }

                                 if (var23.userComp != null) {
                                    var9.method_27522(
                                       var23.userComp, var89 + var53, var90, var71, true, LINE_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 }

                                 if (var23.line1Comp != null) {
                                    var9.method_27522(
                                       var23.line1Comp, var89, var90 + 11.0F, var72, true, LINE_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 }

                                 if (var23.line2Comp != null) {
                                    var9.method_27522(
                                       var23.line2Comp, var89, var90 + 21.0F, var72, true, LINE_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 }
                              } else {
                                 float var79 = var53 + var54;
                                 float var80 = -var79 * 0.5F;
                                 int var81 = var78 << 24 | var23.platformColor & 16777215;
                                 int var82 = var23.isPaid ? -680437 : (var23.role == PlatformRoleKind.VIEWER ? var21 : var23.roleColor & 16777215);
                                 int var83 = var78 << 24 | var82;
                                 if (var23.platComp != null) {
                                    var9.method_27522(
                                       var23.platComp, var80, -10.0F, var81, false, LINE_MAT, (class_4597)var1, class_6415.field_33993, var52, 15728880
                                    );
                                 }

                                 if (var23.userComp != null) {
                                    var9.method_27522(
                                       var23.userComp, var80 + var53, -10.0F, var83, false, LINE_MAT, (class_4597)var1, class_6415.field_33993, var52, 15728880
                                    );
                                 }

                                 int var84 = var78 << 24 | (var23.isPaid ? Col.lerp(var20, var19, 0.25F) & 16777215 : var20);
                                 if (var23.line1Comp != null) {
                                    var9.method_27522(
                                       var23.line1Comp, -var55 * 0.5F, 1.0F, var84, false, LINE_MAT, (class_4597)var1, class_6415.field_33993, var52, 15728880
                                    );
                                 }

                                 if (var23.line2Comp != null) {
                                    var9.method_27522(
                                       var23.line2Comp, -var56 * 0.5F, 11.5F, var84, false, LINE_MAT, (class_4597)var1, class_6415.field_33993, var52, 15728880
                                    );
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var1 instanceof class_4598 var75) {
                     var75.method_22993();
                  }
               }
            }
         }
      }
   }

   public static void clear() {
      for (int var0 = 0; var0 < 12; var0++) {
         BUBBLES[var0].active = false;
      }
   }

   private static double rayClearance(class_310 var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      try {
         class_243 var13 = new class_243(var1, var3, var5);
         class_243 var14 = new class_243(var1 + var7 * var11, var3, var5 + var9 * var11);
         class_3965 var15 = var0.field_1687.method_17742(new class_3959(var13, var14, class_3960.field_23142, class_242.field_1348, var0.field_1724));
         if (var15 != null && var15.method_17783() == class_240.field_1332) {
            return var15.method_17784().method_1022(var13);
         }
      } catch (Throwable var16) {
      }

      return var11;
   }

   static {
      for (int var0 = 0; var0 < 12; var0++) {
         BUBBLES[var0] = new FloatingChat3dRenderer.ChatBubble();
      }
   }

   private static final class ChatBubble {
      boolean active;
      double baseX;
      double baseY;
      double baseZ;
      long createdAtMs;
      float seedOffset;
      int platformColor = -13058568;
      PlatformRoleKind role = PlatformRoleKind.VIEWER;
      int roleColor = -1906448;
      boolean isPaid;
      String avatarUrl = "";
      String rawUsername = "Viewer";
      String platStr = "";
      String userStr = "";
      String line1Str = "";
      String line2Str = "";
      class_5250 platComp;
      class_5250 userComp;
      class_5250 line1Comp;
      class_5250 line2Comp;

      void fill(
         StreamPlatform var1,
         PlatformRoleKind var2,
         String var3,
         String var4,
         String var5,
         String var6,
         double var7,
         double var9,
         double var11,
         long var13,
         int var15
      ) {
         this.active = true;
         StreamPlatform var16 = var1 != null ? var1 : StreamPlatform.YOUTUBE;
         this.role = var2 != null ? var2 : PlatformRoleKind.VIEWER;
         this.platformColor = var16.accentColor;
         this.roleColor = this.role.colorArgb;
         this.isPaid = this.role == PlatformRoleKind.DONOR || var6 != null && !var6.isEmpty();
         this.avatarUrl = var4 == null ? "" : var4.trim();
         this.rawUsername = var3 != null && !var3.isEmpty() ? var3 : "Viewer";
         this.baseX = var7;
         this.baseY = var9;
         this.baseZ = var11;
         this.createdAtMs = var13;
         this.seedOffset = var15 % 360 * 0.65F;
         String var17 = var3.startsWith("@") ? var3 : "@" + var3;
         if (var17.length() > 20) {
            var17 = var17.substring(0, 19) + "…";
         }

         this.platStr = "[" + var16.shortTag + "] ";
         this.userStr = var6 != null && !var6.isEmpty() ? var17 + " (" + var6 + ")" : var17;
         this.platComp = class_2561.method_43470(this.platStr);
         this.userComp = class_2561.method_43470(this.userStr);
         String var18 = var5.length() > 64 ? var5.substring(0, 63) + "…" : var5;
         if (var18.length() <= 30) {
            this.line1Str = var18;
            this.line2Str = "";
            this.line1Comp = class_2561.method_43470(this.line1Str);
            this.line2Comp = null;
         } else {
            int var19 = var18.lastIndexOf(32, 30);
            if (var19 < 10) {
               var19 = 30;
            }

            this.line1Str = var18.substring(0, var19).trim();
            String var20 = var18.substring(var19).trim();
            if (var20.length() > 32) {
               var20 = var20.substring(0, 31) + "…";
            }

            this.line2Str = var20;
            this.line1Comp = class_2561.method_43470(this.line1Str);
            this.line2Comp = var20.isEmpty() ? null : class_2561.method_43470(var20);
         }
      }
   }
}
