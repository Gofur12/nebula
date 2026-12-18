package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import dev.nebula.client.mixin.ClientPacketListenerAccessor;
import net.minecraft.class_310;
import net.minecraft.class_640;

public final class LivePing {
   private static volatile long lastMs = -1L;
   private static volatile long lastAt;
   private static float shown = -1.0F;
   private static long sentAt;

   private LivePing() {
   }

   public static void record(long ms) {
      if (ms >= 0L && ms <= 10000L) {
         lastMs = ms;
         lastAt = System.currentTimeMillis();
      }
   }

   public static void tick(class_310 mc) {
      if (ConfigManager.get().enabled) {
         if (mc.method_1562() != null && mc.field_1724 != null) {
            long now = System.currentTimeMillis();
            if (now - sentAt >= 1000L) {
               sentAt = now;

               try {
                  ((ClientPacketListenerAccessor)mc.method_1562()).lyricszymu$pingMonitor().method_53486();
               } catch (Throwable var4) {
               }
            }
         } else {
            shown = -1.0F;
         }
      }
   }

   public static int get(class_310 mc) {
      long now = System.currentTimeMillis();
      int target;
      if (lastMs >= 0L && now - lastAt < 5000L) {
         target = (int)lastMs;
      } else {
         class_640 info = mc.method_1562() != null && mc.field_1724 != null ? mc.method_1562().method_2871(mc.field_1724.method_5667()) : null;
         target = info == null ? 0 : info.method_2959();
      }

      if (!(shown < 0.0F) && !(Math.abs(target - shown) > 150.0F)) {
         shown = shown + (target - shown) * 0.08F;
      } else {
         shown = target;
      }

      return Math.round(shown);
   }
}
