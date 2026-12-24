package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.media.android.Platform;
import dev.nebulamusicmusic.media.android.YouTube;
import dev.nebulamusicmusic.media.lyscraft.YtDlp;
import java.util.regex.Matcher;
import java.util.List;
import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import dev.nebulamusicmusic.Nebula;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class NebulaDownloader {
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-Downloader");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService INDEX_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-DownloadIndex");
      var1.setDaemon(true);
      return var1;
   });
   private static final Pattern INVALID_CHARS = Pattern.compile("[\\\\/:*?\"<>|]");
   private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
   private static final String[] AUDIO_EXTS = new String[]{".mp3", ".m4a", ".ogg", ".wav", ".aac"};
   private static final long INDEX_TTL_MS = 15000L;
   private static final int MAX_DOWNLOADED_CACHE = 512;
   private static final Map<String, Float> PROGRESS = new ConcurrentHashMap<>();
   private static final Map<String, Boolean> DOWNLOADING = new ConcurrentHashMap<>();
   private static final Map<String, Path> COMPLETED = new ConcurrentHashMap<>();
   private static final Map<String, Boolean> DOWNLOADED_CACHE = new ConcurrentHashMap<>();
   private static volatile Map<String, Path> indexedFiles = Collections.emptyMap();
   private static volatile Path cachedDownloadDir = null;
   private static volatile long lastIndexScanMs = 0L;
   private static final AtomicBoolean INDEX_SCAN_RUNNING = new AtomicBoolean(false);
   private static volatile boolean rescanRequested = false;
   private static volatile String statusMessage = "";

   private NebulaDownloader() {
   }

   public static String statusMessage() {
      return statusMessage;
   }

   public static boolean isDownloading(NativeAudioPlayer.NativeTrack var0) {
      return var0 != null && Boolean.TRUE.equals(DOWNLOADING.get(var0.key()));
   }

   public static float progress(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return 0.0F;
      }

      Float var1 = PROGRESS.get(var0.key());
      return var1 == null ? 0.0F : var1;
   }

   public static void warmIndexAsync() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastIndexScanMs > 15000L || indexedFiles.isEmpty()) {
         triggerIndexRefresh(false);
      }
   }

   private static void triggerIndexRefresh(boolean var0) {
      if (var0) {
         rescanRequested = true;
      }

      if (INDEX_SCAN_RUNNING.compareAndSet(false, true)) {
         INDEX_EXEC.execute(() -> {
            try {
               do {
                  rescanRequested = false;
                  Path var0x = resolveDownloadDir();
                  HashMap var1 = new HashMap();
                  if (var0x != null && Files.isDirectory(var0x)) {
                     try (Stream<Path> var2 = Files.list(var0x)) {
                        var2.forEach(var1x -> {
                           Path var2x = var1x.getFileName();
                           if (var2x != null) {
                              String var3 = var2x.toString().toLowerCase(Locale.ROOT);
                              if (var3.endsWith(".mp3") || var3.endsWith(".m4a") || var3.endsWith(".ogg") || var3.endsWith(".wav") || var3.endsWith(".aac")) {
                                 var1.put(var3, var1x);
                              }
                           }
                        });
                     } catch (Throwable var12) {
                     }
                  }

                  indexedFiles = var1;
                  DOWNLOADED_CACHE.clear();
                  lastIndexScanMs = System.currentTimeMillis();
               } while (rescanRequested);
            } finally {
               INDEX_SCAN_RUNNING.set(false);
            }
         });
      }
   }

   public static boolean isDownloaded(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.localPath != null) {
         return true;
      }

      String var2 = var0.key();
      if (COMPLETED.containsKey(var2)) {
         return true;
      }

      long var3 = System.currentTimeMillis();
      if (var3 - lastIndexScanMs > 15000L) {
         triggerIndexRefresh(false);
      }

      Boolean var1;
      if ((var1 = DOWNLOADED_CACHE.get(var2)) != null) {
         return var1;
      }

      Map var5 = indexedFiles;
      boolean var6 = false;
      if (!var5.isEmpty()) {
         String var7 = baseFileName(var0).toLowerCase(Locale.ROOT);

         for (String var11 : AUDIO_EXTS) {
            Path var12 = (Path)var5.get(var7 + var11);
            if (var12 != null) {
               COMPLETED.putIfAbsent(var2, var12);
               var6 = true;
               break;
            }
         }
      }

      if (var6 || lastIndexScanMs > 0L) {
         if (DOWNLOADED_CACHE.size() > 512) {
            DOWNLOADED_CACHE.clear();
         }

         DOWNLOADED_CACHE.put(var2, var6);
      }

      return var6;
   }

   public static Path resolveDownloadDir() {
      Path var1 = cachedDownloadDir;
      if (var1 != null) {
         return var1;
      }

      for (Path var5 : new Path[]{
         Paths.get("/storage/emulated/0/Download/Nebula"),
         Paths.get("/sdcard/Download/Nebula"),
         FabricLoader.getInstance().getGameDir().resolve("nebula-downloads")
      }) {
         try {
            Files.createDirectories(var5);
            if (Files.isWritable(var5)) {
               Path var6 = var5.resolve(".lz_write_test");

               try (OutputStream var7 = Files.newOutputStream(var6)) {
                  var7.write(1);
               }

               Files.deleteIfExists(var6);
               cachedDownloadDir = var5;
               return var5;
            }
         } catch (Throwable var13) {
         }
      }

      Path var14 = FabricLoader.getInstance().getGameDir().resolve("nebula-downloads");

      try {
         Files.createDirectories(var14);
      } catch (Throwable var10) {
      }

      cachedDownloadDir = var14;
      return var14;
   }

   public static String baseFileName(NativeAudioPlayer.NativeTrack var0) {
      String var1 = sanitize(var0.artist);
      String var2 = sanitize(var0.title);
      if (!var1.isEmpty() && !"Lagu".equalsIgnoreCase(var1)) {
         return var1 + " - " + (var2.isEmpty() ? "track" : var2);
      } else {
         return var2.isEmpty() ? "track" : var2;
      }
   }

   private static String sanitize(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = INVALID_CHARS.matcher(var0).replaceAll(" ");
         if ((var1 = MULTI_SPACE.matcher(var1).replaceAll(" ").trim()).length() > 72) {
            var1 = var1.substring(0, 72).trim();
         }

         return var1;
      } else {
         return "";
      }
   }

   public static void download(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty()) {
         String var1 = var0.key();
         if (!Boolean.TRUE.equals(DOWNLOADING.putIfAbsent(var1, Boolean.TRUE))) {
            PROGRESS.put(var1, 0.0F);
            statusMessage = "Menyiapkan unduhan: " + var0.title;
            EXEC.execute(
               () -> {
                  try {
                     if (var0.localPath == null || !Files.exists(var0.localPath)) {
                        Path var7 = downloadWithYtDlp(var0, var1);
                        COMPLETED.put(var1, var7);
                        DOWNLOADED_CACHE.put(var1, Boolean.TRUE);
                        PROGRESS.put(var1, 1.0F);
                        statusMessage = "Tersimpan: " + var7.getFileName().toString();
                        triggerIndexRefresh(true);
                        NativeMusicHub.search(NativeMusicHub.Channel.LOCAL, "", null);
                        return;
                     }

                     COMPLETED.put(var1, var0.localPath);
                     DOWNLOADED_CACHE.put(var1, Boolean.TRUE);
                     PROGRESS.put(var1, 1.0F);
                     statusMessage = "Sudah tersimpan: " + var0.title;
                  } catch (Throwable var18) {
                     cachedDownloadDir = null;
                     Nebula.LOG.warn("[Nebula] Download failed for {}: {}", new Object[]{var0.title, var18.toString()});
                     statusMessage = "Gagal unduh: " + var0.title;
                     return;
                  } finally {
                     DOWNLOADING.remove(var1);
                  }
               }
            );
         }
      }
   }

   private static Path downloadWithYtDlp(NativeAudioPlayer.NativeTrack track, String key) throws Exception {
      Path dir = resolveDownloadDir();
      String base = baseFileName(track);
      String target = NativeAudioPlayer.youtubeId(track);
      if (Platform.useJavaEngine()) {
         Path file = dir.resolve(base + ".m4a");
         YouTube.download(target.isEmpty() ? NativeMusicHub.match(track).id() : target, file, () -> false);
         return file;
      }

      List<String> cmd = new ArrayList<>(List.of(
         YtDlp.binary(),
         "https://www.youtube.com/watch?v=" + (target.isEmpty() ? NativeMusicHub.match(track).id() : target),
         "-x", "--audio-format", "m4a", "--ffmpeg-location", YtDlp.ffmpeg(),
         "--no-playlist", "--newline", "--ignore-config", "-o", dir.resolve(base.replace("%", "%%") + ".%(ext)s").toString()
      ));
      String deno = YtDlp.deno();
      if (deno != null) {
         cmd.add("--js-runtimes");
         cmd.add("deno:" + deno);
      }

      Process process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
         String line;
         while ((line = reader.readLine()) != null) {
            Matcher m = PERCENT.matcher(line);
            if (m.find()) {
               PROGRESS.put(key, Math.min(0.99F, Float.parseFloat(m.group(1)) / 100.0F));
            }
         }
      }

      Path out = dir.resolve(base + ".m4a");
      if (process.waitFor() != 0 || !Files.exists(out)) {
         throw new IOException("yt-dlp gagal mengunduh");
      }

      return out;
   }

   private static final Pattern PERCENT = Pattern.compile("\\[download\\]\\s+([0-9.]+)%");

}
