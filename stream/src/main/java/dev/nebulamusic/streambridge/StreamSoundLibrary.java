package dev.nebulamusicmusic.streambridge;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class StreamSoundLibrary {
   public static final String DEFAULT_LABEL = "Default (Chime)";
   private static final long CHAT_SFX_COOLDOWN_MS = 700L;
   private static final long ALERT_PRIORITY_WINDOW_MS = 1500L;
   private static volatile long lastChatSfxMs = 0L;
   private static volatile long lastAlertSfxMs = 0L;

   private StreamSoundLibrary() {
   }

   public static Path soundsFolder() {
      Path var0 = ConfigManager.dir().resolve("sounds");

      try {
         Files.createDirectories(var0);
      } catch (Throwable var2) {
      }

      return var0;
   }

   private static List<Path> candidateFolders() {
      ArrayList var0 = new ArrayList(4);
      var0.add(soundsFolder());
      var0.add(ConfigManager.dir());

      try {
         Path var1 = FabricLoader.getInstance().getConfigDir();
         Path var2 = var1.resolve("Nebula").resolve("sounds");
         if (!var2.equals(var0.get(0))) {
            var0.add(var2);
         }

         Path var3 = var1.resolve("Nebula");
         if (!var3.equals(var0.get(1))) {
            var0.add(var3);
         }

         // Legacy folders remain as a read-only fallback so existing custom SFX are not lost.
         Path var4 = var1.resolve("LyricsZymu").resolve("sounds");
         if (!var4.equals(var0.get(0)) && !var0.contains(var4)) {
            var0.add(var4);
         }

         Path var5 = var1.resolve("LyricsZymu");
         if (!var5.equals(var0.get(1)) && !var0.contains(var5)) {
            var0.add(var5);
         }
      } catch (Throwable var4) {
      }

      return var0;
   }

   public static Map<String, Path> scanAvailableSounds() {
      LinkedHashMap<String, Path> var0 = new LinkedHashMap<>();

      for (Path var2 : candidateFolders()) {
         if (var2 != null && Files.isDirectory(var2)) {
            try (Stream<Path> var3 = Files.list(var2)) {
               var3.filter(var0x -> Files.isRegularFile(var0x))
                  .filter(var0x -> isSupportedAudioFile(var0x.getFileName().toString()))
                  .sorted((var0x, var1) -> var0x.getFileName().toString().compareToIgnoreCase(var1.getFileName().toString()))
                  .forEach(var1 -> var0.putIfAbsent(var1.getFileName().toString(), var1));
            } catch (Throwable var8) {
               Nebula.LOG.debug("[Nebula-Stream-SFX] Gagal scan folder {}: {}", new Object[]{var2, var8.toString()});
            }
         }
      }

      return var0;
   }

   public static List<String> availableSoundNames() {
      ArrayList var0 = new ArrayList();
      var0.add("Default (Chime)");
      var0.addAll(scanAvailableSounds().keySet());
      return var0;
   }

   public static Path resolveSoundFile(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      if (!var1.isEmpty() && !"Default (Chime)".equalsIgnoreCase(var1)) {
         if (!var1.contains("/") && !var1.contains("\\") && !var1.contains("..")) {
            Map<String, Path> var2 = scanAvailableSounds();
            Path var3 = (Path)var2.get(var1);
            if (var3 != null && Files.isRegularFile(var3)) {
               return var3;
            }

            for (Entry var5 : var2.entrySet()) {
               if (((String)var5.getKey()).equalsIgnoreCase(var1) && Files.isRegularFile((Path)var5.getValue())) {
                  return (Path)var5.getValue();
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static String displayLabel(String var0) {
      return var0 != null && !var0.isBlank() && !"Default (Chime)".equalsIgnoreCase(var0.trim()) ? var0.trim() : "Default (Chime)";
   }

   public static String cycleNextSound(String var0) {
      List var1 = availableSoundNames();
      if (var1.size() <= 1) {
         return "";
      }

      String var2 = displayLabel(var0);
      int var3 = 0;

      for (int var4 = 0; var4 < var1.size(); var4++) {
         if (((String)var1.get(var4)).equalsIgnoreCase(var2)) {
            var3 = var4;
            break;
         }
      }

      String var5 = (String)var1.get((var3 + 1) % var1.size());
      return "Default (Chime)".equals(var5) ? "" : var5;
   }

   public static float resolveVolume(NebulaConfig var0) {
      return var0 != null && !Float.isNaN(var0.streamNotifSoundVolume) && !(var0.streamNotifSoundVolume < 0.0F)
         ? Math.max(0.0F, Math.min(1.0F, var0.streamNotifSoundVolume))
         : 0.85F;
   }

   public static void playGiftAlertSound() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 == null || var0.streamNotifSoundEnabled) {
         lastAlertSfxMs = System.currentTimeMillis();
         String var1 = var0 != null ? var0.streamCustomNotifSound : "";
         playWithFallback(var1, resolveVolume(var0));
      }
   }

   public static void playChatNotifSound() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 == null || var0.streamNotifSoundEnabled) {
         long var1 = System.currentTimeMillis();
         if (var1 - lastAlertSfxMs >= 1500L && var1 - lastChatSfxMs >= 700L) {
            lastChatSfxMs = var1;
            String var3 = var0 != null ? var0.streamCustomNotifSound : "";
            playWithFallback(var3, resolveVolume(var0));
         }
      }
   }

   public static void playPreview(String var0) {
      NebulaConfig var1 = ConfigManager.get();
      playWithFallback(var0, resolveVolume(var1));
   }

   private static void playWithFallback(String var0, float var1) {
      String var2 = var0 != null ? var0.trim() : "";
      boolean var3 = !var2.isEmpty() && !"Default (Chime)".equalsIgnoreCase(var2);
      Path var4 = var3 ? resolveSoundFile(var2) : null;
      if (var3 && var4 == null) {
         Nebula.LOG.warn("[Nebula-Stream-SFX] File suara custom '{}' tidak ditemukan, fallback ke Default Chime", var2);
      }

      if (var4 != null) {
         NativeAudioPlayer.get().playNotificationSfx(var4, var1);
      } else {
         NativeAudioPlayer.get().playDefaultNotificationChime(var1);
      }
   }

   public static boolean isSupportedAudioFile(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.endsWith(".ogg") || var1.endsWith(".mp3") || var1.endsWith(".wav") || var1.endsWith(".m4a");
   }
}
