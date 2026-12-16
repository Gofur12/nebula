package Dev.lyricszymu.perf;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.config.Config;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;

public final class Profiles {
   private Profiles() {
   }

   public static void set(int profile) {
      LZConfig c = ConfigManager.get();
      boolean on = profile == 0;
      setAll(c, on);
      c.profile = profile;
      ConfigManager.save();
   }

   public static void setAll(LZConfig c, boolean on) {
      c.glow = on;
      c.quality = on ? 1 : 0;
      Config sc = Core.cfg();
      sc.quality = on ? 1 : 0;
      Core.saveConfig();
      if (!on && !c.fpsBoost) {
         FpsBoost.apply(true);
      }

      if (on && c.fpsBoost) {
         FpsBoost.apply(false);
      }

      AutoPerf.reset();
   }
}
