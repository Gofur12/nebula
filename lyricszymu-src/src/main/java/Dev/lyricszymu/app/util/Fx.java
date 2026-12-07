package Dev.lyricszymu.app.util;

import Dev.lyricszymu.app.Core;
import net.minecraft.class_1074;
import net.minecraft.class_1109;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

public final class Fx {
   private Fx() {
   }

   public static String t(String key, Object... args) {
      return class_1074.method_4662(key, args);
   }

   public static void sound(Fx.Sfx s) {
      if (Core.cfg().sounds) {
         class_310 mc = class_310.method_1551();
         if (mc.method_1483() != null) {
            switch (s) {
               case CLICK:
                  mc.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_15015.comp_349(), 1.4F, 0.35F));
                  break;
               case WIN:
                  mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14709, 1.0F, 0.6F));
                  break;
               case ERROR:
                  mc.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_14624.comp_349(), 0.6F, 0.7F));
                  break;
               case TICK:
                  mc.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_15204.comp_349(), 1.8F, 0.4F));
            }
         }
      }
   }

   public static void info(String text) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1705 != null) {
         mc.field_1705
            .method_1743()
            .method_1812(
               class_2561.method_43470("[LyricsZymu] ")
                  .method_27692(class_124.field_1075)
                  .method_10852(class_2561.method_43470(text).method_27692(class_124.field_1068))
            );
      }
   }

   public static void error(String text) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1705 != null) {
         mc.field_1705
            .method_1743()
            .method_1812(
               class_2561.method_43470("[LyricsZymu] ")
                  .method_27692(class_124.field_1076)
                  .method_10852(class_2561.method_43470(text).method_27692(class_124.field_1061))
            );
         sound(Fx.Sfx.ERROR);
      }
   }

   public static void clipboard(String s) {
      class_310.method_1551().field_1774.method_1455(s);
   }

   public static String myName() {
      return class_310.method_1551().method_1548().method_1676();
   }

   public enum Sfx {
      CLICK,
      WIN,
      ERROR,
      TICK;
   }
}
