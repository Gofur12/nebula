package Dev.lyricszymu.app.util;

import net.minecraft.client.Minecraft;

public final class AutoPerf {
   public static final int MAX = 6;

   private AutoPerf() {
   }

   public static int level() {
      return Dev.lyricszymu.perf.AutoPerf.level();
   }

   public static int fps() {
      return Dev.lyricszymu.perf.AutoPerf.fps();
   }

   public static double modMs() {
      return Dev.lyricszymu.perf.AutoPerf.modMs();
   }

   public static int quality() {
      return Dev.lyricszymu.perf.AutoPerf.quality();
   }

   public static boolean allow(int cut) {
      return Dev.lyricszymu.perf.AutoPerf.allow(cut);
   }

   public static int target() {
      return Dev.lyricszymu.perf.AutoPerf.target();
   }

   public static void begin() {
      Dev.lyricszymu.perf.AutoPerf.begin();
   }

   public static void end() {
      Dev.lyricszymu.perf.AutoPerf.end();
   }

   public static void frame() {
      Dev.lyricszymu.perf.AutoPerf.frame();
   }

   public static void tick(Minecraft mc) {
   }

   public static void reset() {
      Dev.lyricszymu.perf.AutoPerf.reset();
   }
}
