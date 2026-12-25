package dev.nebulamusicmusic.gui;

import java.lang.reflect.Method;
import net.minecraft.class_332;

/** Gaya Nebula Client untuk Stream Bridge: panel liquid glass, kartu, dan warna tema yang sama. */
final class NebulaSkin {
   private NebulaSkin() {
   }

   private static Object call(String name, Object... args) {
      try {
         Class<?> skin = Class.forName("dev.nebula.client.ui.StreamSkin");
         for (Method method : skin.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == args.length) {
               return method.invoke(null, args);
            }
         }
         throw new NoSuchMethodException(name);
      } catch (ReflectiveOperationException error) {
         throw new IllegalStateException("Nebula UI tidak tersedia: " + name, error);
      }
   }

   static void frame(class_332 context) {
      call("frame", context);
   }

   static void drawPanel(class_332 context, float x, float y, float w, float h, float radius, float alpha) {
      call("panel", Math.round(x), Math.round(y), Math.round(w), Math.round(h), Math.round(radius));
   }

   static void drawCard(class_332 context, float x, float y, float w, float h, float radius, boolean highlight, float alpha) {
      call("card", Math.round(x), Math.round(y), Math.round(w), Math.round(h), Math.round(radius), highlight);
   }

   static void drawCard(class_332 context, float x, float y, float w, float h, boolean highlight, float alpha) {
      drawCard(context, x, y, w, h, 8.0F, highlight, alpha);
   }

   static int getTextPrimary() {
      return (Integer) call("text");
   }

   static int getTextMuted() {
      return (Integer) call("dim");
   }

   static int getAccent() {
      return (Integer) call("accent");
   }

   static int getAccentSecondary() {
      return (Integer) call("accent2");
   }

   static void drawPill(class_332 context, float x, float y, float w, float h, float radius, boolean active, boolean hovered, float alpha) {
      drawCard(context, x, y, w, h, radius, active || hovered, alpha);
   }
}
