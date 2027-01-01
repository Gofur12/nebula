package dev.nebulamusicmusic.render;

import java.lang.reflect.Method;
import net.minecraft.class_332;

/** Jembatan ke gaya UI Nebula Client (panel dan font) untuk HUD stream. */
final class ClientHudSkin {
   private static Method panel;
   private static Method fontId;
   private static boolean unavailable;

   private ClientHudSkin() {
   }

   private static boolean resolve() {
      if (panel == null && !unavailable) {
         try {
            Class<?> skin = Class.forName("dev.nebula.client.ui.StreamSkin");
            fontId = skin.getMethod("fontId");
            for (Method method : skin.getMethods()) {
               if (method.getName().equals("hudPanel")) {
                  panel = method;
               }
            }
            unavailable = panel == null;
         } catch (ReflectiveOperationException error) {
            unavailable = true;
         }
      }
      return !unavailable;
   }

   static String font() {
      if (!resolve()) {
         return null;
      }
      try {
         return "nb:" + fontId.invoke(null);
      } catch (ReflectiveOperationException error) {
         return null;
      }
   }

   static int color(String name, int fallback) {
      try {
         Class<?> skin = Class.forName("dev.nebula.client.ui.StreamSkin");
         return (Integer) skin.getMethod(name).invoke(null);
      } catch (ReflectiveOperationException | RuntimeException error) {
         return fallback;
      }
   }

   static boolean panel(class_332 context, float x, float y, float w, float h, float alpha, int highlight) {
      if (!resolve()) {
         return false;
      }
      try {
         panel.invoke(null, context, Math.round(x), Math.round(y), Math.round(w), Math.round(h), alpha, highlight);
         return true;
      } catch (ReflectiveOperationException error) {
         return false;
      }
   }
}
