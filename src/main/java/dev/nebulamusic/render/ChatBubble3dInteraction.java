package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import net.minecraft.class_1041;
import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3675;

public final class ChatBubble3dInteraction {
   public static final long HOLD_PIN_THRESHOLD_MS = 350L;
   private static int holdingBubbleId = -1;
   private static long holdStartMs = 0L;
   private static boolean holdTriggered = false;
   private static boolean suppressTickBreaking = false;

   private ChatBubble3dInteraction() {
   }

   public static void tick(class_310 var0) {
      NebulaConfig var1 = ConfigManager.get();
      if (var0 != null
         && var0.field_1687 != null
         && var0.field_1724 != null
         && var0.field_1755 == null
         && ChatBubble3dManager.is3dBubblesActive(var1)
         && var1.chatBubble3dInteractEnabled) {
         ChatBubble3dManager.updateCrosshairTarget(var0, 6.5);
      } else {
         reset();
         ChatBubble3dManager.clearTargetedBubble();
      }
   }

   public static boolean onDoAttack(class_310 var0) {
      NebulaConfig var1 = ConfigManager.get();
      if (var0 != null
         && var0.field_1687 != null
         && var0.field_1724 != null
         && var0.field_1755 == null
         && ChatBubble3dManager.is3dBubblesActive(var1)
         && var1.chatBubble3dInteractEnabled) {
         int var2 = ChatBubble3dManager.updateCrosshairTarget(var0, 6.5);
         if (var2 <= 0) {
            return false;
         } else {
            long var3 = System.currentTimeMillis();
            if (isShiftDown(var0)) {
               int var5 = ChatBubble3dManager.togglePin(var2, var3);
               playFeedbackSound(var0, var5 == 1 ? 1.55F : (var5 == 0 ? 1.05F : 0.72F), 0.36F);
               holdingBubbleId = var2;
               holdStartMs = var3;
               holdTriggered = true;
               suppressTickBreaking = true;
               return true;
            } else {
               holdingBubbleId = var2;
               holdStartMs = var3;
               holdTriggered = false;
               suppressTickBreaking = true;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean onHandleBlockBreaking(class_310 var0, boolean var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var0 != null
         && var0.field_1687 != null
         && var0.field_1724 != null
         && var0.field_1755 == null
         && ChatBubble3dManager.is3dBubblesActive(var2)
         && var2.chatBubble3dInteractEnabled) {
         long var3 = System.currentTimeMillis();
         if (var1) {
            if (holdingBubbleId > 0) {
               if (!holdTriggered) {
                  int var8 = ChatBubble3dManager.updateCrosshairTarget(var0, 6.5);
                  if (var8 == holdingBubbleId) {
                     if (var3 - holdStartMs >= 350L) {
                        holdTriggered = true;
                        int var6 = ChatBubble3dManager.togglePin(holdingBubbleId, var3);
                        playFeedbackSound(var0, var6 == 1 ? 1.55F : (var6 == 0 ? 1.05F : 0.72F), 0.36F);
                     }
                  } else {
                     holdingBubbleId = -1;
                  }
               }

               return suppressTickBreaking;
            } else {
               return suppressTickBreaking;
            }
         } else {
            if (holdingBubbleId > 0 && !holdTriggered) {
               long var5 = Math.max(0L, var3 - holdStartMs);
               int var7 = ChatBubble3dManager.updateCrosshairTarget(var0, 6.5);
               if (var5 < 350L && (var7 == holdingBubbleId || var7 <= 0 && var5 <= 110L) && ChatBubble3dManager.dismissBubble(holdingBubbleId, var3)) {
                  playFeedbackSound(var0, ChatBubblePopMath.soundPitch(var2.bubblePopAnim().ordinal()), 0.4F);
               }
            }

            reset();
            return false;
         }
      } else {
         reset();
         return false;
      }
   }

   public static void reset() {
      holdingBubbleId = -1;
      holdStartMs = 0L;
      holdTriggered = false;
      suppressTickBreaking = false;
   }

   private static boolean isShiftDown(class_310 var0) {
      if (var0 != null && var0.method_22683() != null) {
         class_1041 var1 = var0.method_22683();
         return class_3675.method_15987(var1, 340) || class_3675.method_15987(var1, 344);
      } else {
         return false;
      }
   }

   public static void playFeedbackSound(class_310 var0, float var1, float var2) {
      if (var0 != null && var0.method_1483() != null) {
         try {
            class_3414 var3 = class_3417.field_26980 != null ? class_3417.field_26980 : class_3417.field_14891;
            if (var3 != null) {
               var0.method_1483().method_4873(class_1109.method_4757(var3, var1, var2));
            }
         } catch (Throwable var4) {
         }
      }
   }
}
