package dev.nebulamusicmusic.media.android;

import dev.nebulamusicmusic.media.lyscraft.Settings;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Platform {
   private static final boolean ANDROID_DEVICE = System.getenv("POJAV_NATIVEDIR") != null || Files.exists(Path.of("/system/build.prop"));

   private Platform() {
   }

   /** config/nebula-music/yt.json "backend": "auto", "java" (Android engine, also works on PC) or "ytdlp". */
   public static boolean useJavaEngine() {
      String backend = Settings.get().backend;
      if ("java".equalsIgnoreCase(backend)) {
         return true;
      }

      return !"ytdlp".equalsIgnoreCase(backend) && ANDROID_DEVICE;
   }
}
