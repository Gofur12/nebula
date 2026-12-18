package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class MobileBridgeBackend implements MediaBackend {
   private static final int DEFAULT_PORT = 8765;
   private static final int MAX_BODY_BYTES = 65536;
   private static final int MAX_COVER_BYTES = 4194304;
   private volatile boolean started = false;
   private volatile boolean closed = false;
   private volatile String status = "lyricszymu.status.searching";
   private volatile String activeSourceApp = "";
   private volatile int httpPort = 8765;
   private volatile long pollIntervalMs = 1000L;
   private volatile List<String> bridgeUrls = new ArrayList<>();
   private volatile List<Path> watchFiles = new ArrayList<>();
   private volatile MobileBridgeBackend.TrackPayload httpPayload = null;
   private volatile MobileBridgeBackend.TrackPayload polledPayload = null;
   private volatile MobileBridgeBackend.TrackPayload filePayload = null;
   private String lastPolledSig = "";
   private final Map<Path, Long> fileMtimes = new HashMap<>();
   private volatile String activeCoverUrl = "";
   private volatile String cachedCoverUrl = "";
   private volatile byte[] cachedCoverBytes = null;
   private ServerSocket serverSocket;
   private Thread httpThread;
   private Thread pollThread;
   private final ConcurrentLinkedQueue<String> pendingCommands = new ConcurrentLinkedQueue<>();

   private synchronized void ensureStarted() {
      if (!this.started && !this.closed) {
         this.started = true;
         this.loadConfig();
         this.startHttpServer();
         if (!this.bridgeUrls.isEmpty()) {
            this.startPoller();
         }

         LyricsZymu.LOG.info("[LyricsZymu] Mobile Bridge ready on 127.0.0.1:{} (Zalith/Android mode)", this.httpPort);
      }
   }

   private Path safeConfigDir() {
      try {
         Path var1 = ConfigManager.dir();
         if (var1 != null) {
            return var1;
         }
      } catch (Throwable var4) {
      }

      Path var5 = Paths.get("config", "lyricszymu");

      try {
         Files.createDirectories(var5);
      } catch (Throwable var3) {
      }

      return var5;
   }

   private void loadConfig() {
      ArrayList var1 = new ArrayList();
      ArrayList var2 = new ArrayList();
      int var3 = 8765;
      long var4 = 1000L;
      Path var6 = this.safeConfigDir();
      var2.add(var6.resolve("now_playing.json"));
      var2.add(Paths.get("/storage/emulated/0/LyricsZymu/now_playing.json"));
      var2.add(Paths.get("/sdcard/LyricsZymu/now_playing.json"));
      Path var7 = var6.resolve("mobile_bridge.json");
      String var8 = null;

      try {
         if (Files.exists(var7)) {
            var8 = Files.readString(var7, StandardCharsets.UTF_8);
         } else {
            try (InputStream var9 = MobileBridgeBackend.class.getResourceAsStream("/assets/lyricszymu/mobile_bridge.json")) {
               if (var9 != null) {
                  var8 = new String(var9.readAllBytes(), StandardCharsets.UTF_8);

                  try {
                     Files.writeString(var7, var8, StandardCharsets.UTF_8);
                  } catch (Throwable var16) {
                  }
               }
            }
         }
      } catch (Throwable var19) {
         LyricsZymu.LOG.debug("[LyricsZymu] Could not read mobile_bridge.json", var19);
      }

      if (var8 != null && !var8.isBlank()) {
         try {
            JsonObject var21 = JsonParser.parseString(var8).getAsJsonObject();
            if (var21.has("httpPort") && !var21.get("httpPort").isJsonNull()) {
               int var10 = var21.get("httpPort").getAsInt();
               if (var10 > 1024 && var10 < 65535) {
                  var3 = var10;
               }
            }

            if (var21.has("pollIntervalMs") && !var21.get("pollIntervalMs").isJsonNull()) {
               var4 = Math.max(400L, Math.min(10000L, var21.get("pollIntervalMs").getAsLong()));
            }

            if (var21.has("bridgeUrls") && var21.get("bridgeUrls").isJsonArray()) {
               JsonArray var23 = var21.getAsJsonArray("bridgeUrls");

               for (int var11 = 0; var11 < var23.size(); var11++) {
                  String var12 = var23.get(var11).getAsString();
                  if (var12 != null && !var12.isBlank()) {
                     var1.add(var12.trim());
                  }
               }
            } else if (var21.has("bridgeUrl") && !var21.get("bridgeUrl").isJsonNull()) {
               String var22 = var21.get("bridgeUrl").getAsString();
               if (var22 != null && !var22.isBlank()) {
                  var1.add(var22.trim());
               }
            }

            if (var21.has("watchFiles") && var21.get("watchFiles").isJsonArray()) {
               JsonArray var24 = var21.getAsJsonArray("watchFiles");

               for (int var25 = 0; var25 < var24.size(); var25++) {
                  String var26 = var24.get(var25).getAsString();
                  if (var26 != null && !var26.isBlank()) {
                     Path var13 = Paths.get(var26.trim());
                     if (!var2.contains(var13)) {
                        var2.add(var13);
                     }
                  }
               }
            }
         } catch (Throwable var17) {
            LyricsZymu.LOG.warn("[LyricsZymu] Invalid mobile_bridge.json: {}", var17.toString());
         }
      } else {
         var1.add("http://127.0.0.1:3000/api/bridge/state");

         try {
            String var20 = "{\n  \"_info\": \"LyricsZymu Mobile Bridge for Zalith Launcher / Android\",\n  \"httpPort\": 8765,\n  \"pollIntervalMs\": 1000,\n  \"bridgeUrls\": [\"http://127.0.0.1:3000/api/bridge/state\"]\n}\n";
            Files.writeString(var7, var20, StandardCharsets.UTF_8);
         } catch (Throwable var14) {
         }
      }

      this.httpPort = var3;
      this.pollIntervalMs = var4;
      this.bridgeUrls = var1;
      this.watchFiles = var2;
   }

   private void startHttpServer() {
      try {
         ServerSocket var1 = new ServerSocket();
         var1.setReuseAddress(true);
         var1.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), this.httpPort), 8);
         this.serverSocket = var1;
         this.httpThread = new Thread(this::httpLoop, "LyricsZymu-MobileHTTP");
         this.httpThread.setDaemon(true);
         this.httpThread.start();
      } catch (Throwable var2) {
         LyricsZymu.LOG.warn("[LyricsZymu] Mobile HTTP receiver port " + this.httpPort + " unavailable: {}", var2.toString());
      }
   }

   private void httpLoop() {
      while (!this.closed && this.serverSocket != null && !this.serverSocket.isClosed()) {
         try {
            Socket var1 = this.serverSocket.accept();

            try {
               this.handleClient(var1);
            } finally {
               try {
                  var1.close();
               } catch (Throwable var11) {
               }
            }
         } catch (IOException var13) {
            if (!this.closed) {
               try {
                  Thread.sleep(100L);
               } catch (InterruptedException var10) {
                  return;
               }
            }
         }
      }
   }

   private void handleClient(Socket var1) throws IOException {
      var1.setSoTimeout(3000);
      InputStream var2 = var1.getInputStream();
      String var3 = readLine(var2);
      if (var3 != null && !var3.isEmpty()) {
         String[] var4 = var3.split(" ");
         String var5 = var4.length > 0 ? var4[0].toUpperCase(Locale.ROOT) : "GET";
         String var6 = var4.length > 1 ? var4[1] : "/";
         String var7 = var6;
         String var8 = "";
         int var9 = var6.indexOf(63);
         if (var9 >= 0) {
            var7 = var6.substring(0, var9);
            var8 = var6.substring(var9 + 1);
         }

         int var10 = 0;
         int var12 = 0;

         String var11;
         while ((var11 = readLine(var2)) != null && !var11.isEmpty() && var12++ < 64) {
            int var13 = var11.indexOf(58);
            if (var13 > 0) {
               String var14 = var11.substring(0, var13).trim().toLowerCase(Locale.ROOT);
               if ("content-length".equals(var14)) {
                  try {
                     var10 = Math.min(65536, Math.max(0, Integer.parseInt(var11.substring(var13 + 1).trim())));
                  } catch (NumberFormatException var17) {
                  }
               }
            }
         }

         if ("OPTIONS".equals(var5)) {
            writeResponse(var1, 204, "text/plain", "");
         } else {
            String var18 = "";
            if (var10 > 0 && ("POST".equals(var5) || "PUT".equals(var5))) {
               byte[] var19 = new byte[var10];
               int var15 = 0;

               while (var15 < var10) {
                  int var16 = var2.read(var19, var15, var10 - var15);
                  if (var16 < 0) {
                     break;
                  }

                  var15 += var16;
               }

               var18 = new String(var19, 0, var15, StandardCharsets.UTF_8);
            }

            if (!"/state".equals(var7) && !"/api/bridge/state".equals(var7)) {
               if ("/update".equals(var7)) {
                  Map<String, String> var23 = parseQuery(var8);
                  String var25 = var23.getOrDefault("action", "").toLowerCase(Locale.ROOT);
                  if (!"stop".equals(var25) && !"clear".equals(var25)) {
                     MobileBridgeBackend.TrackPayload var26 = payloadFromQuery(var23, this.httpPayload);
                     if (var26 != null) {
                        this.httpPayload = var26;
                        writeResponse(
                           var1, 200, "application/json", "{\"ok\":true,\"title\":" + jsonQuote(var26.title) + ",\"artist\":" + jsonQuote(var26.artist) + "}"
                        );
                     } else {
                        writeResponse(var1, 400, "application/json", "{\"ok\":false,\"error\":\"missing_title\"}");
                     }
                  } else {
                     this.httpPayload = null;
                     writeResponse(var1, 200, "application/json", "{\"ok\":true,\"cleared\":true}");
                  }
               } else if ("/command".equals(var7)) {
                  String var22 = this.pendingCommands.poll();
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"command\":" + jsonQuote(var22 == null ? "" : var22) + "}");
               } else {
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"service\":\"LyricsZymu-MobileBridge\",\"port\":" + this.httpPort + "}");
               }
            } else if (!"POST".equals(var5) && !"PUT".equals(var5)) {
               MobileBridgeBackend.TrackPayload var21 = this.bestPayload();
               String var24 = "{\"ok\":true,\"mode\":\"mobile-bridge\",\"port\":"
                  + this.httpPort
                  + ",\"hasTrack\":"
                  + (var21 != null && !var21.title.isEmpty())
                  + ",\"title\":"
                  + jsonQuote(var21 != null ? var21.title : "")
                  + ",\"artist\":"
                  + jsonQuote(var21 != null ? var21.artist : "")
                  + ",\"playing\":"
                  + (var21 != null && var21.playing)
                  + "}";
               writeResponse(var1, 200, "application/json", var24);
            } else {
               MobileBridgeBackend.TrackPayload var20 = parseJsonPayload(var18);
               if (var20 != null) {
                  this.httpPayload = var20;
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"mode\":\"mobile-bridge\",\"title\":" + jsonQuote(var20.title) + "}");
               } else {
                  writeResponse(var1, 400, "application/json", "{\"ok\":false,\"error\":\"invalid_payload\"}");
               }
            }
         }
      }
   }

   private void startPoller() {
      this.pollThread = new Thread(() -> {
         byte var1 = 0;

         while (!this.closed) {
            boolean var2 = false;

            for (String var4 : this.bridgeUrls) {
               if (this.closed) {
                  return;
               }

               try {
                  String var5 = httpGet(var4, 2500);
                  if (var5 != null && !var5.isBlank()) {
                     MobileBridgeBackend.TrackPayload var6 = parseJsonPayload(var5);
                     if (var6 != null) {
                        String var7 = var6.title + "|" + var6.artist + "|" + var6.playing + "|" + var6.updatedAtMs;
                        if (!var7.equals(this.lastPolledSig)) {
                           this.lastPolledSig = var7;
                           this.polledPayload = var6;
                        }
                     }

                     var2 = true;
                  }
               } catch (Throwable var8) {
               }
            }

            var1 = (byte)(var2 ? 0 : Math.min(4, var1 + 1));
            long var10 = this.pollIntervalMs + var1 * 750L;

            try {
               Thread.sleep(var10);
            } catch (InterruptedException var9) {
               return;
            }
         }
      }, "LyricsZymu-MobilePoller");
      this.pollThread.setDaemon(true);
      this.pollThread.start();
   }

   private void checkFiles() {
      for (Path var2 : this.watchFiles) {
         try {
            if (Files.exists(var2)) {
               long var3 = Files.getLastModifiedTime(var2).toMillis();
               Long var5 = this.fileMtimes.get(var2);
               if (var5 == null || var5 != var3) {
                  this.fileMtimes.put(var2, var3);
                  String var6 = Files.readString(var2, StandardCharsets.UTF_8);
                  MobileBridgeBackend.TrackPayload var7 = parseJsonPayload(var6);
                  if (var7 != null) {
                     this.filePayload = var7;
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   private MobileBridgeBackend.TrackPayload bestPayload() {
      MobileBridgeBackend.TrackPayload var1 = null;
      MobileBridgeBackend.TrackPayload[] var2 = new MobileBridgeBackend.TrackPayload[]{this.httpPayload, this.filePayload, this.polledPayload};

      for (MobileBridgeBackend.TrackPayload var6 : var2) {
         if (var6 != null && !isIdlePlaceholder(var6) && (var1 == null || var6.receivedMonoNs > var1.receivedMonoNs)) {
            var1 = var6;
         }
      }

      return var1;
   }

   private static boolean isIdlePlaceholder(MobileBridgeBackend.TrackPayload var0) {
      if (var0.title != null && !var0.title.isBlank()) {
         String var1 = var0.title.trim().toLowerCase(Locale.ROOT);
         String var2 = var0.sourceRaw == null ? "" : var0.sourceRaw.trim().toLowerCase(Locale.ROOT);
         return "idle".equals(var2) ? true : "not playing".equals(var1) || "nothing playing".equals(var1) || "no track".equals(var1);
      } else {
         return true;
      }
   }

   @Override
   public boolean available() {
      return !this.closed;
   }

   @Override
   public Track poll(LZConfig.Source var1) {
      this.ensureStarted();
      this.checkFiles();
      Track var2 = NativeAudioPlayer.get().toModTrack();
      if (var2 != null && !var2.isEmpty()) {
         this.activeSourceApp = var2.sourceApp;
         this.status = var2.playing ? "lyricszymu.status.playing" : "lyricszymu.status.paused";
         return var2;
      }

      MobileBridgeBackend.TrackPayload var3 = this.bestPayload();
      Track var4 = SpotifyWeb.connected() ? SpotifyWeb.nowPlaying() : null;
      boolean var5 = var4 != null && !var4.isEmpty() && (var3 == null || var1 == LZConfig.Source.SPOTIFY || isSpotifySource(var3.sourceRaw) || var4.playing);
      if (var5) {
         this.activeSourceApp = "Spotify";
         String var15 = SpotifyWeb.coverUrl();
         if (var15 != null && !var15.isBlank()) {
            this.activeCoverUrl = var15;
         }

         this.status = var4.playing ? "lyricszymu.status.playing" : "lyricszymu.status.paused";
         return var4;
      } else {
         if (var3 == null) {
            this.status = "lyricszymu.status.searching";
            this.activeSourceApp = "";
            return null;
         }

         String var6 = normalizeSourceApp(var3.sourceRaw, var1);
         this.activeSourceApp = var6;
         if (var3.coverUrl != null && !var3.coverUrl.isBlank()) {
            this.activeCoverUrl = var3.coverUrl;
         }

         String var7 = var3.title;
         String var8 = var3.artist;
         if (!"Spotify".equals(var6)
            && (var8.isBlank() || var8.equalsIgnoreCase("YouTube Music") || var8.equalsIgnoreCase("YouTube") || var8.equalsIgnoreCase("Unknown Artist"))) {
            String[] var9 = TitleCleaner.splitYoutube(var7, var8);
            if (!var9[0].isBlank()) {
               var8 = var9[0];
            }

            if (!var9[1].isBlank()) {
               var7 = var9[1];
            }
         }

         long var16 = var3.positionMs;
         if (var3.playing) {
            long var11 = var3.updatedAtMs > 0L ? var3.updatedAtMs : var3.receivedAtMs;
            long var13 = System.currentTimeMillis() - var11;
            if (var13 > 0L && var13 < 21600000L) {
               var16 += var13;
            }
         }

         if (var3.durationMs > 0L) {
            var16 = Math.min(var16, var3.durationMs);
         }

         long var17 = var3.updatedAtMs > 0L ? var3.updatedAtMs : var3.receivedAtMs;
         this.status = var3.playing ? "lyricszymu.status.playing" : "lyricszymu.status.paused";
         return new Track(var7, var8, var3.album, var3.durationMs, var16, var3.playing, var6, var3.positionMs, var17, System.nanoTime());
      }
   }

   @Override
   public byte[] cover() {
      if (NativeAudioPlayer.get().isActive()) {
         byte[] var1 = NativeAudioPlayer.get().coverBytes();
         if (var1 != null && var1.length > 0) {
            return var1;
         }
      }

      String var5 = this.activeCoverUrl;
      if (var5 == null || var5.isBlank()) {
         var5 = SpotifyWeb.coverUrl();
      }

      if (var5 == null || var5.isBlank()) {
         return null;
      }

      if (var5.equals(this.cachedCoverUrl) && this.cachedCoverBytes != null) {
         return this.cachedCoverBytes;
      }

      byte[] var2 = null;

      try {
         if (var5.startsWith("data:image/")) {
            int var3 = var5.indexOf(44);
            if (var3 > 0) {
               var2 = Base64.getDecoder().decode(var5.substring(var3 + 1));
            }
         } else if (!var5.startsWith("http://") && !var5.startsWith("https://")) {
            Path var6 = Paths.get(var5);
            if (Files.exists(var6) && Files.size(var6) <= 4194304L) {
               var2 = Files.readAllBytes(var6);
            }
         } else {
            var2 = httpGetBytes(var5, 5000);
         }
      } catch (Throwable var4) {
      }

      if (var2 != null && var2.length > 0 && var2.length <= 4194304) {
         this.cachedCoverUrl = var5;
         this.cachedCoverBytes = var2;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void playPause() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().playPause();
      } else if (SpotifyWeb.connected() && ("Spotify".equals(this.activeSourceApp) || this.activeSourceApp.isEmpty())) {
         SpotifyWeb.command("PUT", SpotifyWeb.isPlaying() ? "pause" : "play");
      } else {
         this.pendingCommands.add("play_pause");
         NativeMusicHub.sendMacroCommand("play_pause", "");
      }
   }

   @Override
   public void next() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().next();
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("next");
         NativeMusicHub.sendMacroCommand("next", "");
      } else {
         SpotifyWeb.command("POST", "next");
      }
   }

   @Override
   public void previous() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().previous();
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("previous");
         NativeMusicHub.sendMacroCommand("previous", "");
      } else {
         SpotifyWeb.command("POST", "previous");
      }
   }

   @Override
   public int repeatMode() {
      return NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().repeatMode() : -1;
   }

   @Override
   public void setRepeat(int var1) {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().setRepeatMode(var1);
      }
   }

   @Override
   public void seek(long var1) {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().seek(var1);
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("seek:" + Math.max(0L, var1));
      } else {
         SpotifyWeb.command("PUT", "seek?position_ms=" + Math.max(0L, var1));
      }
   }

   @Override
   public String statusKey() {
      return this.status;
   }

   @Override
   public void close() {
      this.closed = true;

      try {
         if (this.serverSocket != null) {
            this.serverSocket.close();
         }
      } catch (Throwable var2) {
      }

      if (this.httpThread != null) {
         this.httpThread.interrupt();
      }

      if (this.pollThread != null) {
         this.pollThread.interrupt();
      }
   }

   private static boolean isSpotifySource(String var0) {
      return var0 != null && var0.toLowerCase(Locale.ROOT).contains("spotify");
   }

   private static String normalizeSourceApp(String var0, LZConfig.Source var1) {
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      if (var2.contains("spotify")) {
         return "Spotify";
      } else if (var2.contains("youtube-music")
         || var2.contains("youtube_music")
         || var2.contains("ytmusic")
         || var2.contains("yt music")
         || var2.contains("youtube.music")) {
         return "YT Music";
      } else if (var2.contains("youtube") || var2.contains("browser") || var2.contains("chrome")) {
         return "Browser";
      } else if (var1 == LZConfig.Source.YTMUSIC) {
         return "YT Music";
      } else {
         return var1 == LZConfig.Source.YOUTUBE ? "Browser" : "Spotify";
      }
   }

   private static MobileBridgeBackend.TrackPayload payloadFromQuery(Map<String, String> var0, MobileBridgeBackend.TrackPayload var1) {
      String var2 = sanitizeField(firstNonBlank((String)var0.get("title"), (String)var0.get("track"), (String)var0.get("trackName"), ""));
      if (var2.isBlank()) {
         return null;
      }

      MobileBridgeBackend.TrackPayload var3 = new MobileBridgeBackend.TrackPayload();
      var3.title = var2;
      var3.artist = sanitizeField(firstNonBlank((String)var0.get("artist"), (String)var0.get("artistName"), (String)var0.get("text"), ""));
      var3.album = sanitizeField(firstNonBlank((String)var0.get("album"), (String)var0.get("albumName"), ""));
      var3.sourceRaw = sanitizeField(
         firstNonBlank((String)var0.get("source"), (String)var0.get("sourceApp"), (String)var0.get("app"), (String)var0.get("package"), "mobile")
      );
      var3.coverUrl = sanitizeField(firstNonBlank((String)var0.get("cover"), (String)var0.get("albumArt"), (String)var0.get("coverUrl"), ""));
      var3.durationMs = parseTimeToMs(firstNonBlank((String)var0.get("durationMs"), (String)var0.get("duration"), (String)var0.get("dur"), "0"), false);
      var3.positionMs = parseTimeToMs(firstNonBlank((String)var0.get("positionMs"), (String)var0.get("pos"), (String)var0.get("currentTime"), "0"), false);
      String var4 = firstNonBlank((String)var0.get("playing"), (String)var0.get("isPlaying"), "true").toLowerCase(Locale.ROOT);
      var3.playing = !"false".equals(var4) && !"0".equals(var4) && !"paused".equals(var4);
      long var5 = System.currentTimeMillis();
      var3.updatedAtMs = var5;
      var3.receivedAtMs = var5;
      var3.receivedMonoNs = System.nanoTime();
      if (var1 != null && var3.title.equals(var1.title) && var3.artist.equals(var1.artist) && var3.durationMs == 0L) {
         var3.durationMs = var1.durationMs;
      }

      return var3;
   }

   private static MobileBridgeBackend.TrackPayload parseJsonPayload(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var1 = JsonParser.parseString(var0);
            if (!var1.isJsonObject()) {
               return null;
            }

            JsonObject var2 = var1.getAsJsonObject();
            if (var2.has("state") && var2.get("state").isJsonObject()) {
               var2 = var2.getAsJsonObject("state");
            }

            String var3 = sanitizeField(strField(var2, "title", "track", "trackName", "name"));
            if (var3.isBlank()) {
               return null;
            }

            MobileBridgeBackend.TrackPayload var4 = new MobileBridgeBackend.TrackPayload();
            var4.title = var3;
            var4.artist = sanitizeField(strField(var2, "artist", "artistName", "author"));
            var4.album = sanitizeField(strField(var2, "album", "albumName"));
            var4.sourceRaw = sanitizeField(strField(var2, "source", "sourceApp", "app", "package"));
            var4.coverUrl = sanitizeField(strField(var2, "albumArt", "coverUrl", "cover", "artwork"));
            if (var2.has("durationMs") && !var2.get("durationMs").isJsonNull()) {
               var4.durationMs = Math.max(0L, var2.get("durationMs").getAsLong());
            } else if (var2.has("duration") && !var2.get("duration").isJsonNull()) {
               double var5 = var2.get("duration").getAsDouble();
               var4.durationMs = var5 > 10000.0 ? Math.round(var5) : Math.round(var5 * 1000.0);
            }

            if (var2.has("positionMs") && !var2.get("positionMs").isJsonNull()) {
               var4.positionMs = Math.max(0L, var2.get("positionMs").getAsLong());
            } else if (var2.has("currentTime") && !var2.get("currentTime").isJsonNull()) {
               double var11 = var2.get("currentTime").getAsDouble();
               var4.positionMs = var11 > 10000.0 ? Math.round(var11) : Math.round(var11 * 1000.0);
            } else if (var2.has("position") && !var2.get("position").isJsonNull()) {
               double var10 = var2.get("position").getAsDouble();
               var4.positionMs = var10 > 10000.0 ? Math.round(var10) : Math.round(var10 * 1000.0);
            }

            if (var2.has("isPlaying") && !var2.get("isPlaying").isJsonNull()) {
               var4.playing = boolVal(var2.get("isPlaying"));
            } else if (var2.has("playing") && !var2.get("playing").isJsonNull()) {
               var4.playing = boolVal(var2.get("playing"));
            } else {
               var4.playing = true;
            }

            long var12 = System.currentTimeMillis();
            if (var2.has("updatedAt") && !var2.get("updatedAt").isJsonNull()) {
               long var7 = var2.get("updatedAt").getAsLong();
               var4.updatedAtMs = var7 > 0L ? var7 : var12;
            } else {
               var4.updatedAtMs = var12;
            }

            var4.receivedAtMs = var12;
            var4.receivedMonoNs = System.nanoTime();
            return var4;
         } catch (Throwable var9) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean boolVal(JsonElement var0) {
      try {
         return var0.getAsBoolean();
      } catch (Throwable var3) {
         String var2 = var0.getAsString().toLowerCase(Locale.ROOT);
         return "true".equals(var2) || "1".equals(var2) || "playing".equals(var2);
      }
   }

   private static String strField(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5) && !var0.get(var5).isJsonNull()) {
            try {
               String var6 = var0.get(var5).getAsString();
               if (var6 != null && !var6.isBlank()) {
                  return var6;
               }
            } catch (Throwable var7) {
            }
         }
      }

      return "";
   }

   private static String sanitizeField(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.trim();
      return (!var1.startsWith("{") || !var1.endsWith("}"))
            && (!var1.startsWith("[") || !var1.endsWith("]") || var1.contains(" "))
            && (!var1.startsWith("%") || var1.length() >= 32 || var1.contains(" "))
         ? var1
         : "";
   }

   private static String firstNonBlank(String... var0) {
      for (String var4 : var0) {
         if (var4 != null && !var4.isBlank()) {
            return var4;
         }
      }

      return "";
   }

   private static long parseTimeToMs(String var0, boolean var1) {
      if (var0 != null && !var0.isBlank()) {
         try {
            double var2 = Double.parseDouble(var0.trim());
            if (var2 <= 0.0) {
               return 0L;
            } else {
               return !var1 && !(var2 > 10000.0) ? Math.round(var2 * 1000.0) : Math.round(var2);
            }
         } catch (NumberFormatException var4) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static String httpGet(String var0, int var1) throws IOException {
      HttpURLConnection var2 = (HttpURLConnection)URI.create(var0).toURL().openConnection();
      var2.setConnectTimeout(var1);
      var2.setReadTimeout(var1);
      var2.setRequestMethod("GET");
      var2.setRequestProperty("Accept", "application/json");
      int var3 = var2.getResponseCode();
      if (var3 >= 200 && var3 < 300) {
         try (InputStream var4 = var2.getInputStream()) {
            return new String(var4.readNBytes(65536), StandardCharsets.UTF_8);
         } finally {
            var2.disconnect();
         }
      } else {
         var2.disconnect();
         return null;
      }
   }

   private static byte[] httpGetBytes(String var0, int var1) throws IOException {
      HttpURLConnection var2 = (HttpURLConnection)URI.create(var0).toURL().openConnection();
      var2.setConnectTimeout(var1);
      var2.setReadTimeout(var1);
      var2.setRequestMethod("GET");
      int var3 = var2.getResponseCode();
      if (var3 >= 200 && var3 < 300) {
         try (
            InputStream var4 = var2.getInputStream();
            ByteArrayOutputStream var5 = new ByteArrayOutputStream();
         ) {
            byte[] var6 = new byte[8192];
            int var8 = 0;

            int var7;
            while ((var7 = var4.read(var6)) != -1) {
               var8 += var7;
               if (var8 > 4194304) {
                  return null;
               }

               var5.write(var6, 0, var7);
            }

            return var5.toByteArray();
         } finally {
            var2.disconnect();
         }
      } else {
         var2.disconnect();
         return null;
      }
   }

   private static String readLine(InputStream var0) throws IOException {
      StringBuilder var1 = new StringBuilder();

      int var2;
      while ((var2 = var0.read()) != -1 && var2 != 10) {
         if (var2 != 13) {
            var1.append((char)var2);
            if (var1.length() >= 8192) {
               break;
            }
         }
      }

      return var2 == -1 && var1.isEmpty() ? null : var1.toString();
   }

   private static void writeResponse(Socket var0, int var1, String var2, String var3) throws IOException {
      byte[] var4 = var3.getBytes(StandardCharsets.UTF_8);
      String var5 = "HTTP/1.1 "
         + var1
         + " OK\r\nContent-Type: "
         + var2
         + "; charset=utf-8\r\nContent-Length: "
         + var4.length
         + "\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, POST, OPTIONS\r\nAccess-Control-Allow-Headers: Content-Type\r\nConnection: close\r\n\r\n";
      OutputStream var6 = var0.getOutputStream();
      var6.write(var5.getBytes(StandardCharsets.US_ASCII));
      if (var4.length > 0) {
         var6.write(var4);
      }

      var6.flush();
   }

   private static Map<String, String> parseQuery(String var0) {
      HashMap var1 = new HashMap();
      if (var0 != null && !var0.isEmpty()) {
         for (String var5 : var0.split("&")) {
            int var6 = var5.indexOf(61);
            if (var6 > 0) {
               try {
                  String var7 = URLDecoder.decode(var5.substring(0, var6), StandardCharsets.UTF_8);
                  String var8 = URLDecoder.decode(var5.substring(var6 + 1), StandardCharsets.UTF_8);
                  var1.put(var7, var8);
               } catch (IllegalArgumentException var9) {
               }
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static String jsonQuote(String var0) {
      if (var0 == null) {
         return "\"\"";
      }

      StringBuilder var1 = new StringBuilder("\"");

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         switch (var3) {
            case '\t':
               var1.append("\\t");
               break;
            case '\n':
               var1.append("\\n");
               break;
            case '\r':
               var1.append("\\r");
               break;
            case '"':
               var1.append("\\\"");
               break;
            case '\\':
               var1.append("\\\\");
               break;
            default:
               if (var3 < ' ') {
                  var1.append(String.format("\\u%04x", Integer.valueOf(var3)));
               } else {
                  var1.append(var3);
               }
         }
      }

      var1.append("\"");
      return var1.toString();
   }

   private static final class TrackPayload {
      String title = "";
      String artist = "";
      String album = "";
      long durationMs = 0L;
      long positionMs = 0L;
      boolean playing = false;
      String sourceRaw = "";
      String coverUrl = "";
      long updatedAtMs = 0L;
      long receivedAtMs = 0L;
      long receivedMonoNs = 0L;
   }
}
