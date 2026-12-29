package dev.nebulamusicmusic.config;

public final class ChatColors {
   private ChatColors() {}
   private static final int[] COLORS = {0, 0xFFFFFF, 0xFF5555, 0xFF9944, 0xFFDD55, 0x55DD88, 0x55E5EF, 0x6699FF, 0xBB77FF, 0xFF77BB};
   public static int color(int index, int fallback) {
      if (index <= 0 || index >= COLORS.length) return fallback;
      return 0xFF000000 | COLORS[index];
   }
}
