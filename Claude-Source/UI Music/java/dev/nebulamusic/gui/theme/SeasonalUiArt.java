package dev.nebulamusicmusic.gui.theme;

import net.minecraft.class_332;

/** Nebula tidak punya tema musiman, jadi dekorasinya dinonaktifkan. */
public final class SeasonalUiArt {
   private SeasonalUiArt() {
   }

   public static boolean isSeasonal(UiTheme theme) {
      return false;
   }

   public static void drawPanelDecor(class_332 context, UiTheme theme, float x, float y, float w, float h, float radius, float alpha, boolean compact) {
   }
}
