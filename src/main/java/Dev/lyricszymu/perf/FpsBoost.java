package Dev.lyricszymu.perf;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import net.minecraft.class_310;
import net.minecraft.class_7172;

public final class FpsBoost {
   private FpsBoost() {
   }

   public static void apply(boolean on) {
      class_310 mc = class_310.method_1551();
      LZConfig c = ConfigManager.get();

      try {
         if (!on) {
            if (c.boostBefore != null && !c.boostBefore.isEmpty()) {
               String[] v = c.boostBefore.split(";", -1);
               if (v.length >= 3) {
                  set(mc.field_1690.method_42435(), v[0]);
                  set(mc.field_1690.method_42475(), v[1]);
                  set(mc.field_1690.method_41805(), v[2]);
               }

               if (v.length >= 5) {
                  set(mc.field_1690.method_42528(), v[3]);
                  set(mc.field_1690.method_42433(), v[4]);
               }

               c.boostBefore = "";
               if (c.quality == 0) {
                  c.quality = 1;
               }
            }
         } else {
            if (!c.fpsBoost || c.boostBefore == null || c.boostBefore.isEmpty()) {
               c.boostBefore = save(mc.field_1690.method_42435())
                  + ";"
                  + save(mc.field_1690.method_42475())
                  + ";"
                  + save(mc.field_1690.method_41805())
                  + ";"
                  + save(mc.field_1690.method_42528())
                  + ";"
                  + save(mc.field_1690.method_42433());
            }

            set(mc.field_1690.method_42435(), "false");
            set(mc.field_1690.method_42475(), "MINIMAL");
            set(mc.field_1690.method_41805(), "0");
            set(mc.field_1690.method_42528(), "OFF");
            set(mc.field_1690.method_42433(), "false");
            c.quality = 0;
         }

         mc.field_1690.method_1640();
      } catch (Exception e) {
         LyricsZymu.LOG.warn("[LyricsZymu] FPS boost could not change every setting", e);
      }

      c.fpsBoost = on;
      ConfigManager.save();
   }

   private static String save(class_7172<?> o) {
      Object v = o.method_41753();
      return v instanceof Enum<?> e ? e.name() : String.valueOf(v);
   }

   private static void set(class_7172 o, String value) {
      Object cur = o.method_41753();
      Object nv;
      if (cur instanceof Boolean) {
         nv = Boolean.parseBoolean(value);
      } else if (cur instanceof Integer) {
         nv = Integer.parseInt(value);
      } else {
         if (!(cur instanceof Enum<?> e)) {
            return;
         }

         nv = Enum.valueOf(e.getDeclaringClass(), value);
      }

      o.method_41748(nv);
   }
}
