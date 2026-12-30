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

   static float begin(class_332 context, int mx, int my, int w, int h, boolean closing) {
      return (Float) call("begin", context, mx, my, w, h, closing);
   }
   static void end() { call("end"); }
   static void sound(String kind) { call("sound", kind); }
   static void reset() { call("reset"); }

   static void frame(class_332 context) {
      call("frame", context);
   }

   static void drawPanel(class_332 context, float x, float y, float w, float h, float radius, float alpha) {
      surface(context, 0, x, y, w, h, radius, false, false, alpha);
   }

   static void drawCard(class_332 context, float x, float y, float w, float h, float radius, boolean highlight, float alpha) {
      surface(context, 2, x, y, w, h, radius, highlight, false, alpha);
   }

   static void drawCard(class_332 context, float x, float y, float w, float h, boolean highlight, float alpha) {
      drawCard(context, x, y, w, h, 8.0F, highlight, alpha);
   }

   private static void surface(class_332 context, int kind, float x, float y, float w, float h, float radius, boolean active, boolean hovered, float alpha) {
      if (w <= 0 || h <= 0 || alpha <= 0) return;
      call("surface", context, kind, Math.round(x), Math.round(y), Math.round(w), Math.round(h), Math.round(radius), active, hovered, alpha);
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
      surface(context, 3, x, y, w, h, radius, active, hovered, alpha);
   }
}
