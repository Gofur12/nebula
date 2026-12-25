package dev.nebulamusicmusic.gui;

import java.lang.reflect.Method;
import net.minecraft.class_332;

/** Gaya Nebula Client untuk Stream Bridge: panel liquid glass, kartu, dan warna tema yang sama. */
final class NebulaSkin {
   private static final java.util.Map<String, Method> METHODS = new java.util.HashMap<>();

   private NebulaSkin() {
   }

   private static Object call(String name, Object... args) {
      try {
         Method method = METHODS.get(name);
         if (method == null) {
            for (Method candidate : Class.forName("dev.nebula.client.ui.StreamSkin").getMethods()) {
               METHODS.put(candidate.getName(), candidate);
            }
            method = METHODS.get(name);
         }
         if (method == null) {
            throw new NoSuchMethodException(name);
         }
         return method.invoke(null, args);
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
