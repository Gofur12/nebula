package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Vector3fc;

public final class ChatBubble3dManager {
   public static final String ZONE_ALL = "ALL";
   public static final String ZONE_LEFT_RIGHT = "LEFT_RIGHT";
   public static final String ZONE_ABOVE_ONLY = "ABOVE_ONLY";
   public static final long POP_IN_MS = 250L;
   public static final long FADE_OUT_MS = 500L;
   public static final long DISMISS_POP_MS = 180L;
   public static final double INTERACT_MAX_REACH = 6.5;
   public static final double MIN_SEPARATION_BLOCKS = 0.85;
   private static final int MAX_BUFFER = 24;
   private static final List<ChatBubble3dManager.BubbleEntry> BUBBLES = new ArrayList<>(24);
   private static int seqCounter = 0;
   private static volatile int targetedBubbleId = -1;

   private ChatBubble3dManager() {
   }

   public static boolean is3dBubblesActive(NebulaConfig var0) {
      return var0 != null && var0.enabled ? var0.enable3dChatBubbles || var0.chatUiStyle() == NebulaConfig.StreamChatUiStyle.CHAT_BUBBLE_3D : false;
   }

   public static String normalizeSpawnZone(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');

         return switch (var1) {
            case "LEFT_RIGHT", "SIDE", "SIDES" -> "LEFT_RIGHT";
            case "ABOVE_ONLY", "ABOVE", "TOP" -> "ABOVE_ONLY";
            default -> "ALL";
         };
      } else {
         return "ALL";
      }
   }

   public static String nextSpawnZone(String var0) {
      String var1 = normalizeSpawnZone(var0);

      return switch (var1) {
         case "ALL" -> "LEFT_RIGHT";
         case "LEFT_RIGHT" -> "ABOVE_ONLY";
         default -> "ALL";
      };
   }

   public static String spawnZoneLabel(String var0) {
      return switch (normalizeSpawnZone(var0)) {
         case "LEFT_RIGHT" -> "Kiri & Kanan";
         case "ABOVE_ONLY" -> "Atas Kepala";
         default -> "Semua (Kiri/Kanan/Atas)";
      };
   }

   public static int clampDurationMs(int var0) {
      return var0 <= 0 ? 5500 : Math.max(2000, Math.min(30000, var0));
   }

   public static float clampScale(float var0) {
      return !Float.isNaN(var0) && !(var0 <= 0.0F) ? Math.max(0.5F, Math.min(2.0F, var0)) : 1.0F;
   }

   public static int clampMaxVisible(int var0) {
      return var0 <= 0 ? 7 : Math.max(1, Math.min(15, var0));
   }

   public static int clampMaxPinned(int var0) {
      return var0 <= 0 ? 3 : Math.max(1, Math.min(8, var0));
   }

   public static int getTargetedBubbleId() {
      return targetedBubbleId;
   }

   public static void clearTargetedBubble() {
      targetedBubbleId = -1;
   }

   public static void onIncomingChat(IncomingChatMessage var0, long var1) {
      onIncomingChatInternal(var0, var1, false);
   }

   public static void triggerSimulatedBubble(IncomingChatMessage var0, long var1) {
      onIncomingChatInternal(var0, var1, true);
   }

   private static void onIncomingChatInternal(IncomingChatMessage var0, long var1, boolean var3) {
      if (var0 != null && !var0.isLikeEvent()) {
         NebulaConfig var4 = ConfigManager.get();
         if (is3dBubblesActive(var4)) {
            if (var3 || var4.streamBridgeEnabled && StreamBridgeManager.get().isActivated()) {
               class_310 var5 = class_310.method_1551();
               if (var5 != null && var5.field_1687 != null && var5.field_1724 != null) {
                  String var6 = var0.displayName != null && !var0.displayName.isEmpty() ? var0.displayName : var0.username;
                  String var7 = var6 != null && !var6.isEmpty() ? var6.trim() : "Viewer";
                  String var8 = var0.filteredMessage != null && !var0.filteredMessage.isEmpty() ? var0.filteredMessage : var0.rawMessage;
                  String var9 = var8 == null ? "" : var8.replace('\n', ' ').replace('\r', ' ').trim();
                  if (!var9.isEmpty()) {
                     long var10 = clampDurationMs(var4.chatBubble3dDurationMs);
                     int var12 = clampMaxVisible(var4.chatBubble3dMaxVisible);
                     String var13 = normalizeSpawnZone(var4.chatBubble3dSpawnZones);
                     boolean var14 = var4.chatDirection() == NebulaConfig.StreamChatDirection.TOP_TO_BOTTOM;
                     class_243 var15 = var5.field_1724.method_30950(1.0F);
                     double var16 = var15 != null ? var15.field_1352 : Proj.cx;
                     double var18 = var15 != null ? var15.field_1351 : Proj.cy;
                     double var20 = var15 != null ? var15.field_1350 : Proj.cz;
                     double var22 = Math.toRadians(var5.field_1724.method_36454());
                     double var24 = -Math.sin(var22);
                     double var26 = Math.cos(var22);
                     double var28 = -Math.cos(var22);
                     double var30 = -Math.sin(var22);
                     double var32 = -var28;
                     double var34 = -var30;
                     synchronized (BUBBLES) {
                        pruneExpiredUnsafe(var1);
                        double[] var37 = pickBestSpawnPosition(var5, var16, var18, var20, var24, var26, var28, var30, var32, var34, var13, var1, var14);
                        int var38 = ++seqCounter;
                        ChatBubble3dManager.BubbleEntry var39 = new ChatBubble3dManager.BubbleEntry();
                        var39.id = var38;
                        var39.platform = var0.platform != null ? var0.platform : StreamPlatform.YOUTUBE;
                        var39.role = var0.role != null ? var0.role : PlatformRoleKind.VIEWER;
                        var39.platformTag = var39.platform.shortTag;
                        var39.platformColor = var39.platform.accentColor;
                        var39.roleColor = var39.role.colorArgb;
                        var39.username = var7;
                        var39.avatarUrl = var0.avatarUrl == null ? "" : var0.avatarUrl.trim();
                        var39.message = var9;
                        var39.amountLabel = var0.amountLabel == null ? "" : var0.amountLabel;
                        var39.isPaid = var39.role == PlatformRoleKind.DONOR || !var39.amountLabel.isEmpty();
                        var39.simulated = var3;
                        var39.baseX = var37[0];
                        var39.baseY = var37[1];
                        var39.baseZ = var37[2];
                        var39.createdAtMs = var1;
                        var39.durationMs = var10;
                        var39.lastDriftUpdateMs = var1;
                        var39.unpinnedDriftMs = 0L;
                        var39.activeLifeMs = 0L;
                        var39.forcedFadeStartMs = -1L;
                        var39.dismissStartMs = -1L;
                        var39.pinned = false;
                        var39.pinnedAtMs = -1L;
                        var39.swayPhase = var38 % 17 * 0.73F;
                        BUBBLES.add(var39);

                        while (BUBBLES.size() > 24) {
                           int var40 = -1;

                           for (int var41 = 0; var41 < BUBBLES.size(); var41++) {
                              if (!BUBBLES.get(var41).pinned) {
                                 var40 = var41;
                                 break;
                              }
                           }

                           if (var40 < 0) {
                              var40 = 0;
                           }

                           BUBBLES.remove(var40);
                        }

                        int var46 = 0;

                        for (ChatBubble3dManager.BubbleEntry var42 : BUBBLES) {
                           if (!var42.pinned && var42.forcedFadeStartMs < 0L && var42.dismissStartMs < 0L) {
                              var46++;
                           }
                        }

                        int var48 = var46 - var12;
                        if (var48 > 0) {
                           for (ChatBubble3dManager.BubbleEntry var43 : BUBBLES) {
                              if (var48 <= 0) {
                                 break;
                              }

                              if (!var43.pinned && var43.forcedFadeStartMs < 0L && var43.dismissStartMs < 0L) {
                                 var43.forcedFadeStartMs = var1;
                                 var48--;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static double[] pickBestSpawnPosition(
      class_310 var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      String var19,
      long var20,
      boolean var22
   ) {
      ThreadLocalRandom var23 = ThreadLocalRandom.current();
      double var24 = var1 + var15 * 2.05 + var7 * 0.65;
      double var26 = var3 + 0.12;
      double var28 = var5 + var17 * 2.05 + var9 * 0.65;
      double var30 = -1.0;

      for (int var32 = 0; var32 < 8; var32++) {
         int var33 = pickZone(var19, var23);
         double var34;
         double var36;
         double var38;
         if (var33 == 0) {
            double var40 = 1.65 + var23.nextDouble() * 1.15;
            double var42 = 0.4 + var23.nextDouble() * 0.8;
            double var44 = (var23.nextDouble() * 2.0 - 1.0) * 0.4;
            var34 = var1 + var15 * var40 + var7 * var42;
            var36 = var3 + var44;
            var38 = var5 + var17 * var40 + var9 * var42;
         } else if (var33 == 1) {
            double var52 = 1.65 + var23.nextDouble() * 1.15;
            double var55 = 0.4 + var23.nextDouble() * 0.8;
            double var58 = (var23.nextDouble() * 2.0 - 1.0) * 0.4;
            var34 = var1 + var11 * var52 + var7 * var55;
            var36 = var3 + var58;
            var38 = var5 + var13 * var52 + var9 * var55;
         } else {
            double var53 = 1.5 + var23.nextDouble() * 0.75;
            double var56 = (var23.nextDouble() * 2.0 - 1.0) * 0.85;
            double var59 = 0.35 + var23.nextDouble() * 0.85;
            var34 = var1 + var11 * var56 + var7 * var59;
            var36 = var3 + 0.35 + var53;
            var38 = var5 + var13 * var56 + var9 * var59;
         }

         double var54 = var34 - var1;
         double var57 = var36 - var3;
         double var60 = var38 - var5;
         double var46 = Math.sqrt(var54 * var54 + var57 * var57 + var60 * var60);
         if (var46 > 0.25) {
            double var48 = rayClearance3d(var0, var1, var3, var5, var34, var36, var38, var46);
            if (var48 < var46 - 0.15) {
               double var50 = Math.max(0.5, (var48 - 0.35) / var46);
               var34 = var1 + var54 * var50;
               var36 = var3 + var57 * var50;
               var38 = var5 + var60 * var50;
            }
         }

         double var61 = computeMinDistanceUnsafe(var34, var36, var38, var20, var22);
         if (var61 >= 0.85) {
            return new double[]{var34, var36, var38};
         }

         if (var61 > var30) {
            var30 = var61;
            var24 = var34;
            var26 = var36;
            var28 = var38;
         }
      }

      return new double[]{var24, var26, var28};
   }

   private static int pickZone(String var0, ThreadLocalRandom var1) {
      if ("ABOVE_ONLY".equals(var0)) {
         return 2;
      } else if ("LEFT_RIGHT".equals(var0)) {
         return var1.nextBoolean() ? 0 : 1;
      } else {
         return var1.nextInt(3);
      }
   }

   private static double computeMinDistanceUnsafe(double var0, double var2, double var4, long var6, boolean var8) {
      double var9 = Double.MAX_VALUE;
      double var11 = var8 ? -1.0 : 1.0;

      for (ChatBubble3dManager.BubbleEntry var14 : BUBBLES) {
         if (!var14.isExpired(var6)) {
            double var15 = Math.max(0L, var14.unpinnedDriftMs) * 0.001;
            double var17 = var14.baseY + var11 * var15 * 0.12;
            double var19 = var0 - var14.baseX;
            double var21 = var2 - var17;
            double var23 = var4 - var14.baseZ;
            double var25 = Math.sqrt(var19 * var19 + var21 * var21 + var23 * var23);
            if (var25 < var9) {
               var9 = var25;
            }
         }
      }

      return var9;
   }

   public static void collectActiveSnapshot(List<ChatBubble3dManager.BubbleEntry> var0, long var1) {
      var0.clear();
      synchronized (BUBBLES) {
         for (int var4 = 0; var4 < BUBBLES.size(); var4++) {
            ChatBubble3dManager.BubbleEntry var5 = BUBBLES.get(var4);
            if (var5 != null) {
               long var6 = Math.max(0L, Math.min(250L, var1 - var5.lastDriftUpdateMs));
               var5.lastDriftUpdateMs = var1;
               if (!var5.pinned && var5.dismissStartMs < 0L) {
                  var5.activeLifeMs += var6;
               }

               if (!var5.pinned) {
                  var5.unpinnedDriftMs += var6;
               }
            }
         }

         pruneExpiredUnsafe(var1);
         var0.addAll(BUBBLES);
      }
   }

   public static int updateCrosshairTarget(class_310 var0, double var1) {
      NebulaConfig var3 = ConfigManager.get();
      if (var0 != null
         && var0.field_1687 != null
         && var0.field_1724 != null
         && var0.field_1773 != null
         && var0.field_1755 == null
         && is3dBubblesActive(var3)
         && var3.chatBubble3dInteractEnabled) {
         class_4184 var4 = var0.field_1773.method_19418();
         if (var4 == null) {
            targetedBubbleId = -1;
            return -1;
         }

         class_243 var5 = var4.method_71156();
         Vector3fc var6 = var4.method_19335();
         if (var5 != null && var6 != null) {
            double var7 = var5.field_1352;
            double var9 = var5.field_1351;
            double var11 = var5.field_1350;
            double var13 = var6.x();
            double var15 = var6.y();
            double var17 = var6.z();
            double var19 = Math.sqrt(var13 * var13 + var15 * var15 + var17 * var17);
            if (var19 < 1.0E-5) {
               targetedBubbleId = -1;
               return -1;
            }

            var13 /= var19;
            var15 /= var19;
            var17 /= var19;
            long var21 = System.currentTimeMillis();
            int var23 = -1;
            double var24 = var1;
            synchronized (BUBBLES) {
               for (int var27 = 0; var27 < BUBBLES.size(); var27++) {
                  ChatBubble3dManager.BubbleEntry var28 = BUBBLES.get(var27);
                  if (var28 != null
                     && var28.dismissStartMs <= 0L
                     && !var28.isExpired(var21)
                     && var28.lastRenderMs > 0L
                     && var21 - var28.lastRenderMs <= 650L
                     && !(var28.lastHalfW <= 0.01)
                     && !(var28.lastHalfH <= 0.01)) {
                     double var29 = var13 * var28.lastNormalX + var15 * var28.lastNormalY + var17 * var28.lastNormalZ;
                     if (!(Math.abs(var29) < 1.0E-4)) {
                        double var31 = var28.lastWorldX - var7;
                        double var33 = var28.lastWorldY - var9;
                        double var35 = var28.lastWorldZ - var11;
                        double var37 = (var31 * var28.lastNormalX + var33 * var28.lastNormalY + var35 * var28.lastNormalZ) / var29;
                        if (!(var37 < 0.25) && !(var37 > var24)) {
                           double var39 = var7 + var13 * var37 - var28.lastWorldX;
                           double var41 = var9 + var15 * var37 - var28.lastWorldY;
                           double var43 = var11 + var17 * var37 - var28.lastWorldZ;
                           double var45 = var39 * var28.lastRightX + var41 * var28.lastRightY + var43 * var28.lastRightZ;
                           double var47 = var39 * var28.lastUpX + var41 * var28.lastUpY + var43 * var28.lastUpZ;
                           if (!(Math.abs(var45) > var28.lastHalfW + 0.025) && !(Math.abs(var47) > var28.lastHalfH + 0.025)) {
                              double var49 = rayClearance3d(var0, var7, var9, var11, var7 + var13 * var37, var9 + var15 * var37, var11 + var17 * var37, var37);
                              if (!(var49 < var37 - 0.12)) {
                                 var24 = var37;
                                 var23 = var28.id;
                              }
                           }
                        }
                     }
                  }
               }
            }

            targetedBubbleId = var23;
            return var23;
         } else {
            targetedBubbleId = -1;
            return -1;
         }
      } else {
         targetedBubbleId = -1;
         return -1;
      }
   }

   public static int togglePin(int var0, long var1) {
      if (var0 <= 0) {
         return -1;
      }

      NebulaConfig var3 = ConfigManager.get();
      int var4 = clampMaxPinned(var3 != null ? var3.chatBubble3dMaxPinned : 3);
      synchronized (BUBBLES) {
         ChatBubble3dManager.BubbleEntry var6 = null;
         int var7 = 0;

         for (ChatBubble3dManager.BubbleEntry var9 : BUBBLES) {
            if (var9 != null && !var9.isExpired(var1)) {
               if (var9.id == var0) {
                  var6 = var9;
               }

               if (var9.pinned) {
                  var7++;
               }
            }
         }

         if (var6 == null || var6.dismissStartMs > 0L) {
            return -1;
         } else if (var6.pinned) {
            var6.pinned = false;
            var6.pinnedAtMs = -1L;
            var6.forcedFadeStartMs = -1L;
            var6.lastDriftUpdateMs = var1;
            StreamHudRenderer.pushSystemInfo(Ui.tr("lyricszymu.stream.pin_removed"));
            return 0;
         } else if (var7 >= var4) {
            StreamHudRenderer.pushSystemWarning(Ui.tr("lyricszymu.stream.pin_limit", var7, var4));
            return -2;
         } else {
            var6.pinned = true;
            var6.pinnedAtMs = var1;
            var6.forcedFadeStartMs = -1L;
            var6.lastDriftUpdateMs = var1;
            StreamHudRenderer.pushSystemInfo(Ui.tr("lyricszymu.stream.pin_added", var7 + 1, var4));
            return 1;
         }
      }
   }

   public static boolean dismissBubble(int var0, long var1) {
      if (var0 <= 0) {
         return false;
      }

      synchronized (BUBBLES) {
         for (ChatBubble3dManager.BubbleEntry var5 : BUBBLES) {
            if (var5 != null && var5.id == var0 && var5.dismissStartMs < 0L) {
               var5.dismissStartMs = var1;
               NebulaConfig var6 = ConfigManager.get();
               var5.dismissAnimId = var6 != null ? var6.bubblePopAnim().ordinal() : 0;
               var5.pinned = false;
               var5.pinnedAtMs = -1L;
               if (targetedBubbleId == var0) {
                  targetedBubbleId = -1;
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean hasActiveSimulated() {
      long var0 = System.currentTimeMillis();
      synchronized (BUBBLES) {
         pruneExpiredUnsafe(var0);

         for (ChatBubble3dManager.BubbleEntry var4 : BUBBLES) {
            if (var4.simulated) {
               return true;
            }
         }

         return false;
      }
   }

   public static void clear() {
      targetedBubbleId = -1;
      synchronized (BUBBLES) {
         BUBBLES.clear();
      }
   }

   private static void pruneExpiredUnsafe(long var0) {
      BUBBLES.removeIf(var2 -> {
         if (var2 == null) {
            return true;
         }

         boolean var3 = var2.isExpired(var0);
         if (var3 && var2.id == targetedBubbleId) {
            targetedBubbleId = -1;
         }

         return var3;
      });
   }

   private static double rayClearance3d(class_310 var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13) {
      try {
         class_243 var15 = new class_243(var1, var3, var5);
         class_243 var16 = new class_243(var7, var9, var11);
         class_3965 var17 = var0.field_1687.method_17742(new class_3959(var15, var16, class_3960.field_23142, class_242.field_1348, var0.field_1724));
         if (var17 != null && var17.method_17783() == class_240.field_1332) {
            return var17.method_17784().method_1022(var15);
         }
      } catch (Throwable var18) {
      }

      return var13;
   }

   public static final class BubbleEntry {
      public int id;
      public StreamPlatform platform = StreamPlatform.YOUTUBE;
      public PlatformRoleKind role = PlatformRoleKind.VIEWER;
      public String platformTag = "YT";
      public int platformColor = -50384;
      public int roleColor = -1906448;
      public String username = "";
      public String avatarUrl = "";
      public String message = "";
      public String amountLabel = "";
      public boolean isPaid;
      public boolean simulated;
      public double baseX;
      public double baseY;
      public double baseZ;
      public long createdAtMs;
      public long durationMs;
      public long lastDriftUpdateMs;
      public long unpinnedDriftMs;
      public long activeLifeMs;
      public long forcedFadeStartMs = -1L;
      public long dismissStartMs = -1L;
      public int dismissAnimId = 0;
      public boolean pinned;
      public long pinnedAtMs = -1L;
      public float swayPhase;
      public double lastWorldX;
      public double lastWorldY;
      public double lastWorldZ;
      public double lastRightX;
      public double lastRightY;
      public double lastRightZ;
      public double lastUpX;
      public double lastUpY;
      public double lastUpZ;
      public double lastNormalX;
      public double lastNormalY;
      public double lastNormalZ;
      public double lastHalfW;
      public double lastHalfH;
      public long lastRenderMs = -1L;

      public boolean isExpired(long var1) {
         if (this.dismissStartMs > 0L) {
            return var1 - this.dismissStartMs >= ChatBubblePopMath.durationMs(this.dismissAnimId);
         } else if (this.pinned) {
            return false;
         } else {
            return this.activeLifeMs >= this.durationMs ? true : this.forcedFadeStartMs > 0L && var1 - this.forcedFadeStartMs >= 500L;
         }
      }
   }
}
