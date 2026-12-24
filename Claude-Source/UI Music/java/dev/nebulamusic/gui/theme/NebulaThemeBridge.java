package dev.nebulamusicmusic.gui.theme;

/**
 * Reads the active Nebula Client palette without creating a compile-time dependency.
 * When this module is launched standalone, the existing local palette remains the fallback.
 */
public final class NebulaThemeBridge {
   private static volatile long refreshedAt;
   private static volatile int accent;
   private static volatile int accent2;
   private static volatile int bgTop;
   private static volatile int bgBottom;
   private static volatile int text;
   private static volatile int textDim;
   private static volatile int onAccentText;
   private static volatile boolean clientLightMode;
   private static volatile float backAlpha = 1.0F;
   private static volatile float roundness = 1.0F;

   private NebulaThemeBridge() {
   }

   private static void refresh() {
      long now = System.currentTimeMillis();
      if (now - refreshedAt < 750L) {
         return;
      }
      synchronized (NebulaThemeBridge.class) {
         if (now - refreshedAt < 750L) {
            return;
         }
         try {
            Class<?> manager = Class.forName("dev.nebula.client.theme.ThemeManager");
            Object theme = manager.getMethod("current").invoke(null);
            Class<?> type = theme.getClass();
            accent = color(type.getMethod("accent").invoke(theme));
            accent2 = color(type.getMethod("accent2").invoke(theme));
            bgTop = color(type.getMethod("bgTop").invoke(theme));
            bgBottom = color(type.getMethod("bgBottom").invoke(theme));
            Class<?> themeType = Class.forName("dev.nebula.client.theme.Theme");
            String themeId = String.valueOf(type.getMethod("id").invoke(theme));
            clientLightMode = "light".equalsIgnoreCase(themeId);
            if (clientLightMode) {
               text = 0xFF211A32;
               textDim = 0xFF6C647C;
            } else {
               text = color(themeType.getField("TEXT").get(null));
               textDim = color(themeType.getField("TEXT_DIM").get(null));
            }
            onAccentText = readableOnAccent(accent);
            Class<?> cfgType = Class.forName("dev.nebula.client.config.NebulaConfig");
            Object cfg = cfgType.getMethod("get").invoke(null);
            backAlpha = 1.0F - cfgType.getField("transparency").getInt(cfg) / 100.0F;
            roundness = cfgType.getField("uiRoundness").getInt(cfg) / 62.0F;
         } catch (Throwable ignored) {
            accent = accent2 = bgTop = bgBottom = text = textDim = onAccentText = 0;
            clientLightMode = false;
            backAlpha = roundness = 1.0F;
         }
         refreshedAt = now;
      }
   }

   private static int readableOnAccent(int argb) {
      int rgb = argb & 0xFFFFFF;
      double r = linear((rgb >> 16) & 255);
      double g = linear((rgb >> 8) & 255);
      double b = linear(rgb & 255);
      double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
      return luminance > 0.42 ? 0xFF211A32 : 0xFFFFFFFF;
   }

   private static double linear(int channel) {
      double value = channel / 255.0;
      return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
   }

   private static int color(Object value) {
      return 0xFF000000 | ((Number)value).intValue() & 0x00FFFFFF;
   }

   public static int accent(int fallback) { refresh(); return accent != 0 ? accent : fallback; }
   public static int accent2(int fallback) { refresh(); return accent2 != 0 ? accent2 : fallback; }
   public static int bgTop(int fallback) { refresh(); return bgTop != 0 ? bgTop : fallback; }
   public static int bgBottom(int fallback) { refresh(); return bgBottom != 0 ? bgBottom : fallback; }
   public static int text(int fallback) { refresh(); return text != 0 ? text : fallback; }
   public static int textDim(int fallback) { refresh(); return textDim != 0 ? textDim : fallback; }
   public static int onAccentText(int fallback) { refresh(); return onAccentText != 0 ? onAccentText : fallback; }
   /** Client Transparency slider, as background alpha (1 = solid). */
   public static float backAlpha() { refresh(); return backAlpha; }
   /** Client Roundness slider, relative to its default. */
   public static float roundness() { refresh(); return roundness; }
   public static boolean isLightMode() { refresh(); return clientLightMode; }
}
