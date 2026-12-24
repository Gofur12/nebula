package dev.nebulamusicmusic.media.lyscraft;

/* Ported from Lyscraft 3.2.1 music player by Dittefly (MIT License). */

import dev.nebulamusicmusic.Nebula;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.fabricmc.loader.api.FabricLoader;

public final class YtDlp {
   private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(Redirect.ALWAYS).connectTimeout(Duration.ofSeconds(15L)).build();
   private static volatile String denoResolved;
   private static volatile boolean denoFailed;
   private static volatile String ffmpegResolved;

   public static Path dir() {
      return FabricLoader.getInstance().getConfigDir().resolve("nebula-music");
   }

   public static Path logFile() {
      return dir().resolve("yt-dlp.log");
   }

   private static boolean windows() {
      return System.getProperty("os.name", "").toLowerCase().contains("win");
   }

   private static String assetName() {
      String os = System.getProperty("os.name", "").toLowerCase();
      String arch = System.getProperty("os.arch", "").toLowerCase();
      if (os.contains("win")) {
         return "yt-dlp.exe";
      } else if (os.contains("mac")) {
         return "yt-dlp_macos";
      } else {
         return !arch.contains("aarch64") && !arch.contains("arm64") ? "yt-dlp_linux" : "yt-dlp_linux_aarch64";
      }
   }

   public static synchronized String binary() throws IOException {
      Settings c = Settings.get();
      if (!c.ytDlpPath.isBlank()) {
         return c.ytDlpPath;
      }

      Path bin = dir().resolve("bin").resolve(windows() ? "yt-dlp.exe" : "yt-dlp");
      if (Files.exists(bin)) {
         return bin.toString();
      }

      if (!c.autoDownloadYtDlp) {
         throw new IOException("yt-dlp tidak ditemukan. Isi 'ytDlpPath' di config atau aktifkan autoDownloadYtDlp.");
      }

      Files.createDirectories(bin.getParent());
      Path tmp = bin.resolveSibling(bin.getFileName() + ".tmp");

      try {
         HttpRequest req = HttpRequest.newBuilder(URI.create("https://github.com/yt-dlp/yt-dlp/releases/latest/download/" + assetName())).GET().build();
         HttpResponse<Path> res = HTTP.send(req, BodyHandlers.ofFile(tmp));
         if (res.statusCode() != 200) {
            throw new IOException("Download yt-dlp gagal: HTTP " + res.statusCode());
         }

         Files.move(tmp, bin, StandardCopyOption.REPLACE_EXISTING);
         bin.toFile().setExecutable(true);
         return bin.toString();
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new IOException("Download yt-dlp dibatalkan");
      }
   }

   public static void updateAsync() {
      Thread t = new Thread(() -> {
         try {
            if (!Settings.get().ytDlpPath.isBlank()) {
               return;
            }

            String bin = binary();
            Files.createDirectories(dir());
            Process p = new ProcessBuilder(bin, "-U").redirectErrorStream(true).redirectOutput(java.lang.ProcessBuilder.Redirect.DISCARD).start();
            if (!p.waitFor(60L, TimeUnit.SECONDS)) {
               p.destroyForcibly();
            }
         } catch (Exception var2) {
         }
      }, "Nebula-Yt-Update");
      t.setDaemon(true);
      t.start();
   }

   private static String denoAsset() {
      String os = System.getProperty("os.name", "").toLowerCase();
      String arch = System.getProperty("os.arch", "").toLowerCase();
      boolean arm = arch.contains("aarch64") || arch.contains("arm64");
      if (os.contains("win")) {
         return arm ? null : "deno-x86_64-pc-windows-msvc.zip";
      } else if (os.contains("mac")) {
         return arm ? "deno-aarch64-apple-darwin.zip" : "deno-x86_64-apple-darwin.zip";
      } else {
         return arm ? "deno-aarch64-unknown-linux-gnu.zip" : "deno-x86_64-unknown-linux-gnu.zip";
      }
   }

   public static synchronized String deno() {
      if (denoResolved != null) {
         return denoResolved;
      }

      Settings c = Settings.get();
      if (!c.denoPath.isBlank()) {
         return denoResolved = c.denoPath;
      }

      if (denoFailed) {
         return null;
      }

      String exe = windows() ? "deno.exe" : "deno";
      Path out = dir().resolve("bin").resolve(exe);
      if (Files.exists(out) && works(out.toString(), "--version")) {
         return denoResolved = out.toString();
      }

      if (!c.autoDownloadDeno) {
         return null;
      }

      String asset = denoAsset();
      if (asset == null) {
         denoFailed = true;
         return null;
      }

      Path tmp = dir().resolve("bin").resolve("deno-download.tmp");

      try {
         Files.createDirectories(out.getParent());
         notify("§e[Nebula] Mengunduh Deno (JS runtime untuk yt-dlp, ±40 MB, hanya sekali)...");
         HttpRequest req = HttpRequest.newBuilder(URI.create("https://github.com/denoland/deno/releases/latest/download/" + asset))
            .timeout(Duration.ofMinutes(10L))
            .GET()
            .build();
         HttpResponse<Path> res = HTTP.send(req, BodyHandlers.ofFile(tmp));
         if (res.statusCode() != 200) {
            throw new IOException("HTTP " + res.statusCode());
         }

         boolean found = false;
         ZipInputStream zin = new ZipInputStream(Files.newInputStream(tmp));

         ZipEntry e;
         try {
            while ((e = zin.getNextEntry()) != null) {
               String n = e.getName().replace('\\', '/');
               if (!e.isDirectory() && (n.equals(exe) || n.endsWith("/" + exe))) {
                  Files.copy(zin, out, StandardCopyOption.REPLACE_EXISTING);
                  found = true;
                  break;
               }
            }
         } catch (Throwable var13) {
            try {
               zin.close();
            } catch (Throwable var12) {
               var13.addSuppressed(var12);
            }

            throw var13;
         }

         zin.close();
         Files.deleteIfExists(tmp);
         if (!found) {
            throw new IOException(exe + " tidak ada di arsip");
         }

         out.toFile().setExecutable(true);
         if (!works(out.toString(), "--version")) {
            throw new IOException("Deno hasil unduhan tidak bisa dijalankan");
         }

         notify("§a[Nebula] Deno berhasil dipasang otomatis.");
         return denoResolved = out.toString();
      } catch (InterruptedException ie) {
         Thread.currentThread().interrupt();
      } catch (Exception ex) {
         denoFailed = true;
         notify(
            "§c[Nebula] Unduh Deno gagal: " + ex.getMessage() + " (isi 'denoPath' di config/nebula-music/yt.json atau pasang: winget install DenoLand.Deno)"
         );
      }

      try {
         Files.deleteIfExists(tmp);
      } catch (Exception var11) {
      }

      return null;
   }

   public static void resetDenoCache() {
      denoResolved = null;
      denoFailed = false;
   }

   public static String ytDlpVersion() {
      try {
         Process p = new ProcessBuilder(binary(), "--version").redirectErrorStream(true).start();
         String v = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
         p.waitFor(10L, TimeUnit.SECONDS);
         return v;
      } catch (Exception e) {
         return "?";
      }
   }

   public static boolean looksBlocked() {
      try {
         String l = Files.readString(logFile(), StandardCharsets.UTF_8).toLowerCase();
         return l.contains("403") || l.contains("forbidden") || l.contains("n challenge") || l.contains("sign in to confirm") || l.contains("po token");
      } catch (Exception e) {
         return false;
      }
   }

   private static boolean works(String exe) {
      return works(exe, "-version");
   }

   private static boolean works(String exe, String arg) {
      try {
         Process p = new ProcessBuilder(exe, arg).redirectErrorStream(true).redirectOutput(java.lang.ProcessBuilder.Redirect.DISCARD).start();
         if (!p.waitFor(8L, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            return false;
         } else {
            return p.exitValue() == 0;
         }
      } catch (Exception e) {
         return false;
      }
   }

   public static synchronized String ffmpeg() throws IOException {
      if (ffmpegResolved != null) {
         return ffmpegResolved;
      }

      List<String> tries = new ArrayList<>();
      String cfg = Settings.get().ffmpegPath;
      tries.add(cfg);
      if (!"ffmpeg".equals(cfg)) {
         tries.add("ffmpeg");
      }

      String exe = windows() ? "ffmpeg.exe" : "ffmpeg";
      Path mc = FabricLoader.getInstance().getGameDir();
      tries.add(dir().resolve("bin").resolve(exe).toString());
      tries.add(mc.resolve("ffmpeg").resolve("bin").resolve(exe).toString());
      tries.add(mc.resolve(exe).toString());
      if (windows()) {
         String home = System.getProperty("user.home", "");
         String local = System.getenv("LOCALAPPDATA");
         tries.add("C:\\ffmpeg\\bin\\ffmpeg.exe");
         tries.add("C:\\Program Files\\ffmpeg\\bin\\ffmpeg.exe");
         tries.add("C:\\ProgramData\\chocolatey\\bin\\ffmpeg.exe");
         tries.add(home + "\\scoop\\shims\\ffmpeg.exe");
         if (local != null) {
            tries.add(local + "\\Microsoft\\WinGet\\Links\\ffmpeg.exe");
            Path pk = Path.of(local, "Microsoft", "WinGet", "Packages");
            if (Files.isDirectory(pk)) {
               try (Stream<Path> st = Files.walk(pk, 5)) {
                  st.filter(f -> f.getFileName().toString().equalsIgnoreCase("ffmpeg.exe")).findFirst().ifPresent(f -> tries.add(f.toString()));
               } catch (Exception var12) {
               }
            }
         }
      } else {
         tries.add("/usr/bin/ffmpeg");
         tries.add("/usr/local/bin/ffmpeg");
         tries.add("/opt/homebrew/bin/ffmpeg");
         tries.add("/snap/bin/ffmpeg");
      }

      for (String t : tries) {
         if (t != null && !t.isBlank() && works(t)) {
            ffmpegResolved = t;
            return t;
         }
      }

      if (Settings.get().autoDownloadFfmpeg) {
         String got = downloadFfmpeg();
         if (got != null) {
            ffmpegResolved = got;
            return got;
         }
      }

      throw new IOException(
         "ffmpeg tidak ditemukan dan unduh otomatis gagal. Pasang ffmpeg (winget install ffmpeg) lalu restart game, atau isi 'ffmpegPath' di config/nebula-music/yt.json dengan path lengkap ffmpeg.exe."
      );
   }

   public static void resetFfmpegCache() {
      ffmpegResolved = null;
   }

   private static String downloadFfmpeg() {
      String os = System.getProperty("os.name", "").toLowerCase();
      String arch = System.getProperty("os.arch", "").toLowerCase();
      boolean arm = arch.contains("aarch64") || arch.contains("arm64");
      String asset;
      if (os.contains("win")) {
         asset = "ffmpeg-master-latest-win64-gpl.zip";
      } else {
         if (!os.contains("linux")) {
            return null;
         }

         asset = arm ? "ffmpeg-master-latest-linuxarm64-gpl.tar.xz" : "ffmpeg-master-latest-linux64-gpl.tar.xz";
      }

      if (!asset.endsWith(".zip")) {
         return null;
      }

      Path out = dir().resolve("bin").resolve("ffmpeg.exe");
      Path tmp = dir().resolve("bin").resolve("ffmpeg-download.tmp");

      try {
         Files.createDirectories(out.getParent());
         notify(
            "§e[Nebula] ffmpeg belum ada di PC ini. Mengunduh otomatis (±100 MB, hanya sekali)... mohon tunggu, lagu akan mulai setelah selesai."
         );
         HttpRequest req = HttpRequest.newBuilder(URI.create("https://github.com/yt-dlp/FFmpeg-Builds/releases/latest/download/" + asset))
            .timeout(Duration.ofMinutes(15L))
            .GET()
            .build();
         HttpResponse<Path> res = HTTP.send(req, BodyHandlers.ofFile(tmp));
         if (res.statusCode() != 200) {
            throw new IOException("HTTP " + res.statusCode());
         }

         boolean found = false;
         ZipInputStream zin = new ZipInputStream(Files.newInputStream(tmp));

         ZipEntry e;
         try {
            while ((e = zin.getNextEntry()) != null) {
               String n = e.getName().replace('\\', '/');
               if (!e.isDirectory() && n.endsWith("/bin/ffmpeg.exe")) {
                  Files.copy(zin, out, StandardCopyOption.REPLACE_EXISTING);
                  found = true;
                  break;
               }
            }
         } catch (Throwable var14) {
            try {
               zin.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }

            throw var14;
         }

         zin.close();
         Files.deleteIfExists(tmp);
         if (!found) {
            throw new IOException("ffmpeg.exe tidak ada di arsip");
         }

         if (!works(out.toString())) {
            throw new IOException("ffmpeg hasil unduhan tidak bisa dijalankan");
         }

         notify("§a[Nebula] ffmpeg berhasil dipasang otomatis.");
         return out.toString();
      } catch (InterruptedException ie) {
         Thread.currentThread().interrupt();
      } catch (Exception ex) {
         notify("§c[Nebula] Unduh ffmpeg gagal: " + ex.getMessage());
      }

      try {
         Files.deleteIfExists(tmp);
      } catch (Exception var12) {
      }

      return null;
   }

   public static void prefetchFfmpegAsync() {
      Thread t = new Thread(() -> {
         try {
            ffmpeg();
         } catch (Exception var2) {
         }

         try {
            deno();
         } catch (Exception var1) {
         }
      }, "Nebula-Yt-Ffmpeg");
      t.setDaemon(true);
      t.start();
   }

   public static String lastLogLine() {
      try {
         List<String> lines = Files.readAllLines(logFile(), StandardCharsets.UTF_8);

         for (int i = lines.size() - 1; i >= 0; i--) {
            String l = lines.get(i).trim();
            if (!l.isEmpty()) {
               if (l.length() > 160) {
                  l = l.substring(0, 160) + "…";
               }

               if (l.toLowerCase().contains("javascript runtime") || l.toLowerCase().contains("js runtime")) {
                  l = l + " (Deno dipasang otomatis)";
               }

               return l;
            }
         }
      } catch (Exception var3) {
      }

      return "";
   }

   private static List<String> commonArgs() {
      Settings c = Settings.get();
      List<String> a = new ArrayList<>(List.of("--ignore-config", "--no-warnings"));
      if (!c.cookiesFromBrowser.isBlank()) {
         a.add("--cookies-from-browser");
         a.add(c.cookiesFromBrowser);
      }

      boolean userJs = c.extraYtDlpArgs.stream().anyMatch(x -> x.startsWith("--js-runtimes"));
      String dn = userJs ? null : deno();
      if (dn != null) {
         a.add("--js-runtimes");
         a.add("deno:" + dn);
      }

      a.addAll(c.extraYtDlpArgs);
      return a;
   }

   private static volatile String notice = "";

   private static void notify(String msg) {
      notice = msg.replaceAll("\u00a7.", "");
      Nebula.LOG.info(notice);
   }

   /** Last progress/error message from the downloader setup. */
   public static String notice() {
      return notice;
   }

   public static List<Track> search(String query, int n) throws IOException, InterruptedException {
      Files.createDirectories(dir());
      List<String> cmd = new ArrayList<>(List.of(binary(), "ytsearch" + n + ":" + query, "--flat-playlist", "--dump-json", "--encoding", "utf-8"));
      cmd.addAll(commonArgs());
      return runList(cmd);
   }

   public static List<Track> related(Track t, int n) throws IOException, InterruptedException {
      Files.createDirectories(dir());
      List<String> cmd = new ArrayList<>(
         List.of(
            binary(),
            "https://www.youtube.com/watch?v=" + t.id() + "&list=RD" + t.id(),
            "--flat-playlist",
            "--dump-json",
            "--playlist-end",
            String.valueOf(n),
            "--encoding",
            "utf-8"
         )
      );
      cmd.addAll(commonArgs());
      return runList(cmd);
   }

   private static List<Track> runList(List<String> cmd) throws IOException, InterruptedException {
      Process p = new ProcessBuilder(cmd).redirectError(java.lang.ProcessBuilder.Redirect.to(logFile().toFile())).start();
      List<Track> out = new ArrayList<>();
      BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));

      String line;
      try {
         while ((line = r.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("{")) {
               try {
                  JsonObject o = JsonParser.parseString(line).getAsJsonObject();
                  String id = str(o, "id");
                  if (!id.isEmpty()) {
                     String ch = str(o, "channel");
                     if (ch.isEmpty()) {
                        ch = str(o, "uploader");
                     }

                     int dur = o.has("duration") && !o.get("duration").isJsonNull() ? (int)Math.round(o.get("duration").getAsDouble()) : 0;
                     out.add(new Track(id, str(o, "title"), ch, dur));
                  }
               } catch (Exception var10) {
               }
            }
         }
      } catch (Throwable var11) {
         try {
            r.close();
         } catch (Throwable var9) {
            var11.addSuppressed(var9);
         }

         throw var11;
      }

      r.close();
      if (!p.waitFor(40L, TimeUnit.SECONDS)) {
         p.destroyForcibly();
      }

      if (out.isEmpty() && p.exitValue() != 0) {
         String why = lastLogLine();
         throw new IOException("yt-dlp gagal" + (why.isEmpty() ? "" : ": " + why) + " (log: " + logFile() + ")");
      } else {
         return out;
      }
   }

   public static List<ProcessBuilder> streamPipeline(Track t) throws IOException {
      return streamPipeline(t, 0);
   }

   public static List<ProcessBuilder> streamPipeline(Track t, int attempt) throws IOException {
      Settings c = Settings.get();
      Files.createDirectories(dir());
      List<String> y = new ArrayList<>(
         List.of(binary(), "-f", "bestaudio[ext=webm]/bestaudio/best", "-o", "-", "--no-playlist", "--quiet", "--no-part", "--no-progress")
      );
      y.addAll(commonArgs());
      if (attempt > 0) {
         y.add("--extractor-args");
         y.add("youtube:player_client=visionos,web_safari");
      }

      y.add(t.url());
      ProcessBuilder yt = new ProcessBuilder(y).redirectError(java.lang.ProcessBuilder.Redirect.to(logFile().toFile()));
      ProcessBuilder ff = new ProcessBuilder(
            ffmpeg(), "-hide_banner", "-loglevel", "error", "-i", "pipe:0", "-vn", "-f", "s16le", "-ar", "44100", "-ac", "2", "pipe:1"
         )
         .redirectError(java.lang.ProcessBuilder.Redirect.DISCARD);
      return List.of(yt, ff);
   }

   private static String str(JsonObject o, String k) {
      JsonElement e = o.get(k);
      return e != null && !e.isJsonNull() ? e.getAsString() : "";
   }
}
