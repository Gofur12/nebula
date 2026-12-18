package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.util.Http;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.class_156;

public final class SpotifyWeb {
   public static final String REDIRECT = NebulaOAuth.SPOTIFY_REDIRECT_URI;
   private static final String SCOPES = "user-read-playback-state user-read-currently-playing user-modify-playback-state user-library-read playlist-read-private user-read-recently-played";
   private static final HttpClient JSON_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).followRedirects(Redirect.NORMAL).build();
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-SpotifyAction");
      var1.setDaemon(true);
      return var1;
   });
   private static String clientId = NebulaOAuth.SPOTIFY_CLIENT_ID;
   private static String refresh = "";
   private static String access = "";
   private static long accessUntil;
   private static volatile String state = "off";
   private static volatile String error = "";
   private static boolean loaded;
   private static volatile String sTitle = "";
   private static volatile String sArtist = "";
   private static volatile String sAlbum = "";
   private static volatile String sCover = "";
   private static volatile long sPos = -1L;
   private static volatile long sAt;
   private static volatile long sDur;
   private static volatile boolean sPlaying;
   private static volatile boolean sShuffle;
   private static volatile int sVolumePercent = -1;
   private static volatile int sUnmuteVolume = 70;
   private static volatile boolean sMuted;
   private static volatile String sDeviceId = "";
   private static volatile String sDeviceName = "";
   private static volatile String selectedDeviceId = "";
   private static long nextPoll;
   private static int fails;
   private static boolean threadStarted;
   private static volatile String pendingVerifier = "";
   private static volatile String pendingStateTag = "";
   private static volatile long authGeneration;
   private static volatile ServerSocket callbackServer;
   private static volatile String lastAuthUrl = "";
   private static volatile List<SpotifyWeb.Item> items = Collections.emptyList();
   private static volatile List<SpotifyWeb.Device> devices = Collections.emptyList();
   private static volatile boolean busy = false;
   private static volatile String uiMessage = "";
   private static volatile String activeView = "search";
   private static volatile String lastQuery = "";
   private static volatile int pendingVolPct = -1;
   private static volatile long lastVolSentMs = 0L;

   private SpotifyWeb() {
   }

   public static synchronized String clientId() {
      load();
      return clientId;
   }

   public static synchronized void setClientId(String var0) {
      load();
      var0 = var0 == null ? "" : var0.trim();
      if (!var0.equals(clientId)) {
         clientId = var0;
         refresh = "";
         access = "";
         accessUntil = 0L;
         state = "off";
         save();
      }
   }

   public static boolean connected() {
      load();
      return !refresh.isEmpty();
   }

   public static String state() {
      load();
      return !refresh.isEmpty() && !"error".equals(state) ? "on" : state;
   }

   public static String error() {
      return error;
   }

   public static String lastAuthUrl() {
      return lastAuthUrl;
   }

   public static String uiMessage() {
      return uiMessage;
   }

   public static void setUiMessage(String var0) {
      uiMessage = var0 == null ? "" : var0;
   }

   public static boolean busy() {
      return busy;
   }

   public static String activeView() {
      return activeView;
   }

   public static void setActiveView(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         activeView = var0;
      }
   }

   public static String lastQuery() {
      return lastQuery;
   }

   public static void setLastQuery(String var0) {
      lastQuery = var0 == null ? "" : var0;
   }

   public static List<SpotifyWeb.Item> items() {
      return items;
   }

   public static List<SpotifyWeb.Device> devices() {
      return devices;
   }

   public static boolean shuffle() {
      return sShuffle;
   }

   public static String activeDeviceName() {
      return sDeviceName;
   }

   public static float volumeFloat() {
      if (!connected()) {
         return -1.0F;
      }

      int var0 = sVolumePercent;
      return var0 < 0 ? 0.8F : Math.max(0.0F, Math.min(1.0F, var0 / 100.0F));
   }

   public static boolean muted() {
      return sMuted || sVolumePercent == 0;
   }

   public static void setVolumeFloat(float var0) {
      if (connected()) {
         int var1;
         sVolumePercent = var1 = Math.max(0, Math.min(100, Math.round(var0 * 100.0F)));
         if (var1 > 0) {
            sUnmuteVolume = var1;
            sMuted = false;
         } else {
            sMuted = true;
         }

         pendingVolPct = var1;
         long var2 = System.currentTimeMillis();
         if (var2 - lastVolSentMs >= 180L) {
            lastVolSentMs = var2;
            EXEC.execute(() -> {
               int var0x = pendingVolPct;
               if (var0x >= 0) {
                  pendingVolPct = -1;
                  sendVolumePct(var0x);
               }
            });
         }
      }
   }

   public static void toggleMute() {
      if (connected()) {
         boolean var1;
         sMuted = var1 = !muted();
         int var0;
         sVolumePercent = var0 = var1 ? 0 : Math.max(15, sUnmuteVolume);
         EXEC.execute(() -> sendVolumePct(var0));
      }
   }

   private static void sendVolumePct(int var0) {
      try {
         String var1 = token();
         if (var1 == null) {
            return;
         }

         String var2 = bestDeviceParam();
         String var3 = "https://api.spotify.com/v1/me/player/volume?volume_percent=" + var0 + var2;
         sendJson("PUT", var3, var1, null);
      } catch (Throwable var4) {
      }
   }

   public static synchronized void disconnect() {
      load();
      ++authGeneration;
      ServerSocket pending = callbackServer;
      callbackServer = null;
      if (pending != null) try { pending.close(); } catch (Exception ignored) {}
      pendingVerifier = "";
      pendingStateTag = "";
      lastAuthUrl = "";
      busy = false;
      refresh = "";
      access = "";
      accessUntil = 0L;
      state = "off";
      error = "";
      sPos = -1L;
      sTitle = "";
      sArtist = "";
      sCover = "";
      sDeviceId = "";
      sDeviceName = "";
      items = Collections.emptyList();
      devices = Collections.emptyList();
      uiMessage = "";
      save();
   }

   private static Path file() {
      return ConfigManager.dir().resolve("spotify.json");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            if (!Files.exists(file())) {
               return;
            }

            JsonObject var0 = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if (var0.has("clientId")) {
               clientId = var0.get("clientId").getAsString();
            }

            if (var0.has("refreshToken")) {
               refresh = var0.get("refreshToken").getAsString();
            }

            if (!refresh.isEmpty()) {
               state = "on";
            }
         } catch (Throwable var1) {
            LyricsZymu.LOG.warn("[LyricsZymu] Could not read spotify.json: {}", var1.toString());
         }
      }
   }

   private static synchronized void save() {
      try {
         JsonObject var0 = new JsonObject();
         var0.addProperty("_info", "Spotify login of LyricsZymu (used for direct playback, search & sync). Delete this file to log out.");
         var0.addProperty("clientId", clientId);
         var0.addProperty("refreshToken", refresh);
         Files.writeString(file(), var0.toString());
      } catch (Throwable var1) {
         LyricsZymu.LOG.warn("[LyricsZymu] Could not save spotify.json: {}", var1.toString());
      }
   }

   public static synchronized void login() {
      load();
      if (clientId.isEmpty()) {
         state = "error";
         error = "no_client_id";
         uiMessage = "Isi Client ID Spotify dulu.";
      } else if ("waiting".equals(state)) {
         if (!lastAuthUrl.isEmpty()) {
            openUriInSpotify(lastAuthUrl);
         }
      } else {
         long generation = ++authGeneration;
         state = "waiting";
         error = "";
         uiMessage = "Menunggu login Spotify di browser...";
         Thread var0 = new Thread(() -> loginFlow(generation), "LyricsZymu Spotify login");
         var0.setDaemon(true);
         var0.start();
      }
   }

   private static void loginFlow(long generation) {
      try (ServerSocket var0 = new ServerSocket()) {
         var0.setReuseAddress(true);
         var0.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 8789), 4);
         callbackServer = var0;
         var0.setSoTimeout(300000);
         byte[] var1 = new byte[48];
         SecureRandom var2 = new SecureRandom();
         var2.nextBytes(var1);
         String var3 = Base64.getUrlEncoder().withoutPadding().encodeToString(var1);
         String var4 = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(var3.getBytes(StandardCharsets.US_ASCII)));
         byte[] var5 = new byte[12];
         var2.nextBytes(var5);
         String var6 = Base64.getUrlEncoder().withoutPadding().encodeToString(var5);
         pendingVerifier = var3;
         pendingStateTag = var6;
         String var7 = "https://accounts.spotify.com/authorize?"
            + Http.query(
               Map.of(
                  "client_id",
                  clientId,
                  "response_type",
                  "code",
                  "redirect_uri",
                  NebulaOAuth.SPOTIFY_REDIRECT_URI,
                  "scope",
                  "user-read-playback-state user-read-currently-playing user-modify-playback-state user-library-read playlist-read-private user-read-recently-played",
                  "code_challenge_method",
                  "S256",
                  "code_challenge",
                  var4,
                  "state",
                  var6
               )
            );
         lastAuthUrl = var7;
         class_156.method_668().method_670(var7);
         String var8 = null;
         String var9 = null;

         while (var8 == null && var9 == null) {
            if (generation != authGeneration) return;
            if ("on".equals(state) && !refresh.isEmpty()) {
               return;
            }

            Socket var10 = var0.accept();

            try {
               if (generation != authGeneration) return;
               var10.setSoTimeout(5000);
               String var12 = readLine(var10.getInputStream());
               String var11 = var12.split(" ").length > 1 ? var12.split(" ")[1] : "";
               if (!var11.startsWith("/callback")) {
                  reply(var10, 404, "Not found");
               } else {
                  Map var14 = parseQuery(var11.contains("?") ? var11.substring(var11.indexOf(63) + 1) : "");
                  if (!var6.equals(var14.get("state"))) {
                     reply(var10, 400, "Wrong state, try again from the game.");
                  } else {
                     if (var14.containsKey("error")) {
                        var9 = (String)var14.get("error");
                     } else {
                        var8 = (String)var14.get("code");
                     }

                     reply(
                        var10,
                        200,
                        var9 == null
                           ? "LyricsZymu is connected to Spotify! Return to Zalith Launcher / Minecraft."
                           : "Spotify login was cancelled (" + var9 + ")."
                     );
                  }
               }
            } finally {
               if (var10 != null) {
                  var10.close();
               }
               continue;
            }
         }

         if (var9 != null) {
            throw new IllegalStateException(var9);
         }

         if (generation != authGeneration) return;
         exchangeCode(var8, var3, generation);
         return;
      } catch (BindException var25) {
         if (generation != authGeneration) return;
         state = "error";
         error = "port";
         uiMessage = "Port 8789 sedang dipakai. Gunakan 'Paste Callback URL' jika browser sudah redirect.";
      } catch (SocketTimeoutException var26) {
         if (generation != authGeneration) return;
         if (!"on".equals(state)) {
            state = "error";
            error = "timeout";
            uiMessage = "Waktu login habis. Coba lagi atau tempel URL callback dari Chrome.";
         }
      } catch (Throwable var27) {
         if (generation != authGeneration) return;
         if (!"on".equals(state)) {
            LyricsZymu.LOG.warn("[LyricsZymu] Spotify login failed: {}", var27.toString());
            state = "error";
            error = "login";
            uiMessage = "Login Spotify gagal: " + var27.getMessage();
         }
      } finally {
         if (callbackServer != null && callbackServer.isClosed()) callbackServer = null;
      }
   }

   public static void completeFromCallbackUrl(String var0, Runnable var1) {
      load();
      String var3 = var0 == null ? "" : var0.trim();
      if (var3.isEmpty()) {
         uiMessage = "Clipboard kosong. Salin URL callback dari Chrome dulu.";
         if (var1 != null) {
            var1.run();
         }
      } else {
         String var5 = "";

         try {
            if (var3.contains("code=")) {
               String var2 = var3.contains("?") ? var3.substring(var3.indexOf(63) + 1) : var3;
               int var6 = var2.indexOf(35);
               if (var6 >= 0) {
                  var2 = var2.substring(0, var6);
               }

               Map<String, String> var7 = parseQuery(var2);
               var5 = var7.getOrDefault("code", "");
            } else if (!var3.contains(" ") && var3.length() > 20) {
               var5 = var3;
            }
         } catch (Throwable var8) {
         }

         if (var5.isEmpty()) {
            uiMessage = "Kode auth tidak ditemukan di teks yang ditempel.";
            if (var1 != null) {
               var1.run();
            }
         } else if (pendingVerifier.isEmpty()) {
            uiMessage = "Tekan tombol Connect dulu sebelum menempel Callback URL.";
            if (var1 != null) {
               var1.run();
            }
         } else {
            String var9 = var5;
            String var10 = pendingVerifier;
            long generation = authGeneration;
            busy = true;
            uiMessage = "Menghubungkan akun Spotify...";
            EXEC.execute(() -> {
               try {
                  exchangeCode(var9, var10, generation);
                  if (generation != authGeneration) return;
                  uiMessage = "Spotify terhubung! Memuat library...";
                  loadPlaylistsInternal();
               } catch (Throwable var7x) {
                  if (generation != authGeneration) return;
                  state = "error";
                  error = "login";
                  uiMessage = "Gagal tukar token: " + var7x.getMessage();
               } finally {
                  busy = false;
                  if (var1 != null) {
                     var1.run();
                  }
               }
            });
         }
      }
   }

   private static void exchangeCode(String var0, String var1, long generation) throws Exception {
      Http.Response var2 = Http.send(
         "POST",
         "https://accounts.spotify.com/api/token",
         null,
         Http.query(
            Map.of(
               "grant_type", "authorization_code", "code", var0, "redirect_uri", NebulaOAuth.SPOTIFY_REDIRECT_URI, "client_id", clientId, "code_verifier", var1
            )
         )
      );
      if (var2.code() != 200) {
         throw new IllegalStateException("token " + var2.code() + " " + var2.body());
      }

      if (generation != authGeneration) return;
      synchronized (SpotifyWeb.class) {
         if (generation != authGeneration) return;
         takeTokens(var2.body());
         state = "on";
      error = "";
      fails = 0;
      nextPoll = 0L;
      uiMessage = "Spotify terhubung!";
      LyricsZymu.LOG.info("[LyricsZymu] Connected to Spotify.");
      }
   }

   private static synchronized void takeTokens(String var0) {
      JsonObject var1 = JsonParser.parseString(var0).getAsJsonObject();
      access = var1.get("access_token").getAsString();
      accessUntil = System.currentTimeMillis() + (var1.has("expires_in") ? var1.get("expires_in").getAsLong() : 3600L) * 1000L - 60000L;
      if (var1.has("refresh_token")) {
         refresh = var1.get("refresh_token").getAsString();
      }

      save();
   }

   private static String token() throws Exception {
      Class<SpotifyWeb> var1 = SpotifyWeb.class;
      synchronized (SpotifyWeb.class) {
         if (!access.isEmpty() && System.currentTimeMillis() < accessUntil) {
            return access;
         }

         if (!refresh.isEmpty() && !clientId.isEmpty()) {
            Http.Response var2 = Http.send(
               "POST",
               "https://accounts.spotify.com/api/token",
               null,
               Http.query(Map.of("grant_type", "refresh_token", "refresh_token", refresh, "client_id", clientId))
            );
            if (var2.code() == 400 || var2.code() == 401) {
               refresh = "";
               access = "";
               save();
               state = "error";
               error = "expired";
               return null;
            }

            if (var2.code() != 200) {
               return null;
            }

            takeTokens(var2.body());
            return access;
         } else {
            return null;
         }
      }
   }

   public static synchronized void start() {
      if (!threadStarted) {
         threadStarted = true;
         Thread var0 = new Thread(() -> {
            while (true) {
               try {
                  poll();
               } catch (Throwable var2) {
               }

               try {
                  Thread.sleep(150L);
               } catch (InterruptedException var1) {
                  return;
               }
            }
         }, "LyricsZymu Spotify position");
         var0.setDaemon(true);
         var0.start();
      }
   }

   static boolean setRepeat(int var0) {
      load();
      if (refresh.isEmpty()) {
         return false;
      }

      try {
         String var1 = token();
         if (var1 == null) {
            return false;
         }

         String var2 = var0 == 1 ? "track" : (var0 == 2 ? "context" : "off");
         Http.Response var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/repeat?state=" + var2 + bestDeviceParam(), var1, null);
         return var3.code() / 100 == 2;
      } catch (Throwable var4) {
         return false;
      }
   }

   public static void toggleShuffle(Runnable var0) {
      load();
      if (!connected()) {
         uiMessage = "Connect Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         boolean var1;
         sShuffle = var1 = !sShuffle;
         EXEC.execute(() -> {
            try {
               String var2 = token();
               if (var2 != null) {
                  Http.Response var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/shuffle?state=" + var1 + bestDeviceParam(), var2, null);
                  if (var3.code() == 404 && autoSelectDevice(var2)) {
                     var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/shuffle?state=" + var1 + bestDeviceParam(), var2, null);
                  }

                  if (var3.code() / 100 == 2) {
                     uiMessage = "Shuffle: " + (var1 ? "ON" : "OFF");
                     nextPoll = 0L;
                  } else {
                     sShuffle = !var1;
                     uiMessage = friendlyApiError(var3.code(), var3.body(), "Shuffle");
                  }

                  return;
               }
            } catch (Throwable var7) {
               sShuffle = !var1;
               uiMessage = "Shuffle gagal: " + var7.getMessage();
               return;
            } finally {
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   private static String strRaw(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         try {
            return var0.get(var1).getAsString();
         } catch (Throwable var3) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static void fetchPagedTracks(String var0, String var1, List<SpotifyWeb.Item> var2, boolean var3, int var4) {
      int var5 = 0;
      String var6 = var0;

      while (var6 != null && !var6.isEmpty() && var2.size() < var4 && var5 < 2) {
         var5++;

         try {
            Http.Response var7 = Http.get(var6, Map.of("Authorization", "Bearer " + var1));
            if (var7.code() != 200) {
               break;
            }

            JsonObject var8 = JsonParser.parseString(var7.body()).getAsJsonObject();
            JsonObject var9 = var8.has("tracks") && var8.get("tracks").isJsonObject() ? var8.getAsJsonObject("tracks") : var8;
            JsonArray var10 = var9.getAsJsonArray("items");
            if (var10 == null || var10.size() == 0) {
               break;
            }

            Iterator var11 = var10.iterator();

            while (true) {
               if (var11.hasNext()) {
                  JsonElement var12 = (JsonElement)var11.next();
                  if (var2.size() < var4) {
                     if (!var12.isJsonObject()) {
                        continue;
                     }

                     JsonObject var13 = var12.getAsJsonObject();
                     SpotifyWeb.Item var14 = var3
                        ? (var13.has("track") && var13.get("track").isJsonObject() ? parseTrackItem(var13.getAsJsonObject("track")) : null)
                        : parseTrackItem(var13);
                     if (var14 != null) {
                        var2.add(var14);
                     }
                     continue;
                  }
               }

               var6 = strRaw(var9, "next");
               break;
            }
         } catch (Throwable var15) {
            break;
         }
      }
   }

   private static void fetchPagedPlaylists(String var0, String var1, List<SpotifyWeb.Item> var2, int var3) {
      int var4 = 0;
      String var5 = var0;

      while (var5 != null && !var5.isEmpty() && var2.size() < var3 && var4 < 2) {
         var4++;

         try {
            Http.Response var6 = Http.get(var5, Map.of("Authorization", "Bearer " + var1));
            if (var6.code() != 200) {
               break;
            }

            JsonObject var7 = JsonParser.parseString(var6.body()).getAsJsonObject();
            JsonArray var8 = var7.getAsJsonArray("items");
            if (var8 == null || var8.size() == 0) {
               break;
            }

            Iterator var9 = var8.iterator();

            while (true) {
               if (var9.hasNext()) {
                  JsonElement var10 = (JsonElement)var9.next();
                  if (var2.size() < var3) {
                     if (var10.isJsonObject()) {
                        SpotifyWeb.Item var11 = parsePlaylistItem(var10.getAsJsonObject());
                        if (var11 != null) {
                           var2.add(var11);
                        }
                     }
                     continue;
                  }
               }

               var5 = strRaw(var7, "next");
               break;
            }
         } catch (Throwable var12) {
            break;
         }
      }
   }

   public static void search(String var0, Runnable var1) {
      load();
      String var2;
      lastQuery = var2 = var0 == null ? "" : var0.trim();
      activeView = "search";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu di bagian Login di bawah.";
         if (var1 != null) {
            var1.run();
         }
      } else if (var2.isEmpty()) {
         uiMessage = "Ketik judul lagu, artis, atau playlist.";
         if (var1 != null) {
            var1.run();
         }
      } else {
         busy = true;
         uiMessage = "Mencari '" + var2 + "'...";
         EXEC.execute(
            () -> {
               try {
                  String var2x = token();
                  if (var2x == null) {
                     uiMessage = "Sesi Spotify habis, silakan Connect ulang.";
                     return;
                  }

                  String var3 = "https://api.spotify.com/v1/search?q=" + Http.enc(var2) + "&type=track,playlist&limit=50";
                  Http.Response var4 = Http.get(var3, Map.of("Authorization", "Bearer " + var2x));
                  if (var4.code() == 200) {
                     JsonObject var5 = JsonParser.parseString(var4.body()).getAsJsonObject();
                     ArrayList var6 = new ArrayList();
                     if (var5.has("tracks") && var5.get("tracks").isJsonObject()) {
                        JsonObject var7 = var5.getAsJsonObject("tracks");
                        JsonArray var8 = var7.getAsJsonArray("items");
                        if (var8 != null) {
                           for (JsonElement var10 : var8) {
                              if (var10.isJsonObject()) {
                                 SpotifyWeb.Item var11 = parseTrackItem(var10.getAsJsonObject());
                                 if (var11 != null) {
                                    var6.add(var11);
                                 }
                              }
                           }
                        }

                        String var19 = strRaw(var7, "next");
                        if (!var19.isEmpty() && var6.size() < 92) {
                           fetchPagedTracks(var19, var2x, var6, false, 92);
                        }
                     }

                     if (var5.has("playlists") && var5.get("playlists").isJsonObject()) {
                        JsonArray var17 = var5.getAsJsonObject("playlists").getAsJsonArray("items");
                        if (var17 != null) {
                           int var18 = 0;

                           for (JsonElement var21 : var17) {
                              if (var21.isJsonObject() && var18 < 8 && var6.size() < 100) {
                                 SpotifyWeb.Item var22 = parsePlaylistItem(var21.getAsJsonObject());
                                 if (var22 != null) {
                                    var6.add(var22);
                                    var18++;
                                 }
                              }
                           }
                        }
                     }

                     items = var6;
                     uiMessage = var6.isEmpty()
                        ? "Tidak ditemukan hasil untuk '" + var2 + "'."
                        : "Menampilkan " + var6.size() + " hasil. Ketuk lagu untuk memutar!";
                     return;
                  }

                  uiMessage = friendlyApiError(var4.code(), var4.body(), "Pencarian");
               } catch (Throwable var15) {
                  uiMessage = "Error mencari: " + var15.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var1 != null) {
                     var1.run();
                  }
               }
            }
         );
      }
   }

   public static void loadLiked(Runnable var0) {
      load();
      activeView = "liked";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat Liked Songs...";
         EXEC.execute(() -> {
            try {
               String var1 = token();
               if (var1 == null) {
                  return;
               }

               Http.Response var2 = Http.get("https://api.spotify.com/v1/me/tracks?limit=50", Map.of("Authorization", "Bearer " + var1));
               if (var2.code() == 200) {
                  JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
                  JsonArray var4 = var3.getAsJsonArray("items");
                  ArrayList var5 = new ArrayList();
                  if (var4 != null) {
                     for (JsonElement var7 : var4) {
                        if (var7.isJsonObject()) {
                           JsonObject var8 = var7.getAsJsonObject();
                           if (var8.has("track") && var8.get("track").isJsonObject()) {
                              SpotifyWeb.Item var9 = parseTrackItem(var8.getAsJsonObject("track"));
                              if (var9 != null) {
                                 var5.add(var9);
                              }
                           }
                        }
                     }
                  }

                  String var15 = strRaw(var3, "next");
                  if (!var15.isEmpty() && var5.size() < 100) {
                     fetchPagedTracks(var15, var1, var5, true, 100);
                  }

                  items = var5;
                  uiMessage = var5.isEmpty() ? "Liked Songs kosong." : "Liked Songs (" + var5.size() + " lagu) siap diputar.";
                  return;
               }

               uiMessage = friendlyApiError(var2.code(), var2.body(), "Liked Songs");
            } catch (Throwable var13) {
               uiMessage = "Gagal memuat Liked Songs: " + var13.getMessage();
               return;
            } finally {
               busy = false;
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   public static void loadPlaylists(Runnable var0) {
      load();
      activeView = "playlists";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat Playlist...";
         EXEC.execute(() -> {
            try {
               loadPlaylistsInternal();
            } finally {
               busy = false;
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   private static void loadPlaylistsInternal() {
      try {
         String var0 = token();
         if (var0 == null) {
            return;
         }

         Http.Response var1 = Http.get("https://api.spotify.com/v1/me/playlists?limit=50", Map.of("Authorization", "Bearer " + var0));
         if (var1.code() != 200) {
            uiMessage = friendlyApiError(var1.code(), var1.body(), "Playlist");
            return;
         }

         JsonObject var2 = JsonParser.parseString(var1.body()).getAsJsonObject();
         JsonArray var3 = var2.getAsJsonArray("items");
         ArrayList var4 = new ArrayList();
         if (var3 != null) {
            for (JsonElement var6 : var3) {
               if (var6.isJsonObject()) {
                  SpotifyWeb.Item var7 = parsePlaylistItem(var6.getAsJsonObject());
                  if (var7 != null) {
                     var4.add(var7);
                  }
               }
            }
         }

         String var9 = strRaw(var2, "next");
         if (!var9.isEmpty() && var4.size() < 100) {
            fetchPagedPlaylists(var9, var0, var4, 100);
         }

         items = var4;
         uiMessage = var4.isEmpty() ? "Belum ada playlist." : "Playlist (" + var4.size() + ") siap diputar.";
      } catch (Throwable var8) {
         uiMessage = "Gagal memuat Playlist: " + var8.getMessage();
      }
   }

   public static void loadRecent(Runnable var0) {
      load();
      activeView = "recent";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat lagu terakhir diputar...";
         EXEC.execute(() -> {
            try {
               String var1 = token();
               if (var1 == null) {
                  return;
               }

               Http.Response var2 = Http.get("https://api.spotify.com/v1/me/player/recently-played?limit=50", Map.of("Authorization", "Bearer " + var1));
               if (var2.code() == 200) {
                  JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
                  JsonArray var4 = var3.getAsJsonArray("items");
                  ArrayList var5 = new ArrayList();
                  if (var4 != null) {
                     for (JsonElement var7 : var4) {
                        if (var7.isJsonObject()) {
                           JsonObject var8 = var7.getAsJsonObject();
                           if (var8.has("track") && var8.get("track").isJsonObject()) {
                              SpotifyWeb.Item var9 = parseTrackItem(var8.getAsJsonObject("track"));
                              if (var9 != null) {
                                 var5.add(var9);
                              }
                           }
                        }
                     }
                  }

                  items = var5;
                  uiMessage = var5.isEmpty() ? "Belum ada riwayat lagu." : "Terakhir diputar (" + var5.size() + " lagu).";
                  return;
               }

               uiMessage = friendlyApiError(var2.code(), var2.body(), "Riwayat");
            } catch (Throwable var13) {
               uiMessage = "Gagal memuat riwayat: " + var13.getMessage();
               return;
            } finally {
               busy = false;
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   public static void refreshDevices(Runnable var0) {
      load();
      activeView = "devices";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Mencari perangkat Spotify aktif...";
         EXEC.execute(
            () -> {
               try {
                  String var1 = token();
                  if (var1 != null) {
                     List var2 = fetchDevices(var1);
                     devices = var2;
                     uiMessage = var2.isEmpty()
                        ? "Tidak ada perangkat Spotify aktif. Tekan 'Buka Spotify' sekali agar aktif."
                        : "Ditemukan " + var2.size() + " perangkat. Ketuk untuk memindahkan suara.";
                     return;
                  }
               } catch (Throwable var6) {
                  uiMessage = "Gagal cek perangkat: " + var6.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var0 != null) {
                     var0.run();
                  }
               }
            }
         );
      }
   }

   public static void transferDevice(SpotifyWeb.Device var0, Runnable var1) {
      if (var0 != null && !var0.id.isEmpty()) {
         selectedDeviceId = var0.id;
         sDeviceId = var0.id;
         sDeviceName = var0.name;
         busy = true;
         uiMessage = "Memindahkan ke " + var0.name + "...";
         EXEC.execute(() -> {
            try {
               String var2 = token();
               if (var2 != null) {
                  String var3 = "{\"device_ids\":[" + jsonQuote(var0.id) + "],\"play\":true}";
                  Http.Response var4 = sendJson("PUT", "https://api.spotify.com/v1/me/player", var2, var3);
                  if (var4.code() / 100 == 2) {
                     uiMessage = "Aktif di: " + var0.name;
                     devices = fetchDevices(var2);
                     nextPoll = 0L;
                  } else {
                     uiMessage = friendlyApiError(var4.code(), var4.body(), "Pindah perangkat");
                  }

                  return;
               }
            } catch (Throwable var8) {
               uiMessage = "Gagal pindah perangkat: " + var8.getMessage();
               return;
            } finally {
               busy = false;
               if (var1 != null) {
                  var1.run();
               }
            }
         });
      }
   }

   public static void playItem(SpotifyWeb.Item var0, Runnable var1) {
      if (var0 != null && !var0.uri.isEmpty()) {
         load();
         if (!connected()) {
            openUriInSpotify(var0.uri);
            uiMessage = "Membuka di app Spotify...";
            if (var1 != null) {
               var1.run();
            }
         } else {
            busy = true;
            uiMessage = "Memutar " + var0.title + "...";
            EXEC.execute(
               () -> {
                  try {
                     String var2 = token();
                     if (var2 != null) {
                        String var3 = var0.isContext() ? "{\"context_uri\":" + jsonQuote(var0.uri) + "}" : "{\"uris\":[" + jsonQuote(var0.uri) + "]}";
                        String var4 = bestDeviceParam();
                        Http.Response var5 = sendJson("PUT", "https://api.spotify.com/v1/me/player/play" + var4, var2, var3);
                        if (var5.code() == 404 && autoSelectDevice(var2)) {
                           var5 = sendJson("PUT", "https://api.spotify.com/v1/me/player/play" + bestDeviceParam(), var2, var3);
                        }

                        if (var5.code() / 100 == 2) {
                           uiMessage = "Memutar: " + var0.title;
                           nextPoll = 0L;
                           Thread.sleep(320L);
                           poll();
                           return;
                        }

                        if (var5.code() == 403 && var5.body() != null && var5.body().toUpperCase(Locale.ROOT).contains("PREMIUM")) {
                           uiMessage = "Akun Spotify Free: playback remote tidak tersedia.";
                           if (var1 == null) {
                              openUriInSpotify(var0.uri);
                           }
                        } else if (var5.code() == 404) {
                           uiMessage = "Tidak ada perangkat Spotify aktif.";
                           if (var1 == null) {
                              openUriInSpotify(var0.uri);
                           }
                        } else {
                           uiMessage = friendlyApiError(var5.code(), var5.body(), "Putar lagu");
                        }

                        return;
                     }

                     uiMessage = "Token Spotify habis. Silakan Connect ulang.";
                  } catch (Throwable var9) {
                     uiMessage = "Gagal memutar: " + var9.getMessage();
                     return;
                  } finally {
                     busy = false;
                     if (var1 != null) {
                        var1.run();
                     }
                  }
               }
            );
         }
      }
   }

   public static void playItems(List<SpotifyWeb.Item> tracks, int startIndex, Runnable callback) {
      if (tracks == null || tracks.isEmpty()) {
         uiMessage = "Playlist Spotify kosong.";
         if (callback != null) callback.run();
         return;
      }

      load();
      if (!connected()) {
         uiMessage = "Connect Spotify untuk memutar playlist ini.";
         if (callback != null) callback.run();
         return;
      }

      ArrayList<String> uris = new ArrayList<>();
      for (SpotifyWeb.Item item : tracks) {
         if (item == null || item.isContext() || item.uri == null || !item.uri.matches("(?i)^spotify:track:[a-z0-9]+$")) {
            uiMessage = "Playlist berisi track Spotify yang tidak valid.";
            if (callback != null) callback.run();
            return;
         }
         uris.add(jsonQuote(item.uri));
      }

      int offset = Math.max(0, Math.min(uris.size() - 1, startIndex));
      String body = "{\"uris\":[" + String.join(",", uris) + "],\"offset\":{\"position\":" + offset + "}}";
      busy = true;
      uiMessage = "Memuat playlist Spotify...";
      EXEC.execute(() -> {
         try {
            String accessToken = token();
            if (accessToken == null) {
               uiMessage = "Token Spotify habis. Silakan Connect ulang.";
               return;
            }
            String endpoint = "https://api.spotify.com/v1/me/player/play" + bestDeviceParam();
            Http.Response response = sendJson("PUT", endpoint, accessToken, body);
            if (response.code() == 404 && autoSelectDevice(accessToken)) {
               response = sendJson("PUT", "https://api.spotify.com/v1/me/player/play" + bestDeviceParam(), accessToken, body);
            }
            if (response.code() / 100 == 2) {
               // Stop local audio only after Spotify confirms that remote playback started.
               NativeAudioPlayer.get().stop();
               uiMessage = "Playlist Spotify diputar.";
               nextPoll = 0L;
               Thread.sleep(320L);
               poll();
            } else if (response.code() == 403 && response.body() != null && response.body().toUpperCase(Locale.ROOT).contains("PREMIUM")) {
               SpotifyWeb.openUriInSpotify(tracks.get(offset).uri);
               uiMessage = "Membuka lagu di aplikasi Spotify (kontrol API butuh Premium).";
            } else if (response.code() == 404) {
               // A saved refresh token does not mean that a Spotify playback device is awake.
               // Launch the exact selected track instead of leaving the client stuck on Connecting.
               SpotifyWeb.openUriInSpotify(tracks.get(offset).uri);
               uiMessage = "Membuka lagu di aplikasi Spotify. Pastikan Spotify aktif di HP.";
            } else {
               uiMessage = friendlyApiError(response.code(), response.body(), "Putar playlist");
            }
         } catch (Throwable error) {
            uiMessage = "Gagal memutar playlist: " + error.getMessage();
         } finally {
            busy = false;
            if (callback != null) callback.run();
         }
      });
   }

   public static void queueItem(SpotifyWeb.Item var0, Runnable var1) {
      if (var0 != null && !var0.uri.isEmpty() && !var0.isContext()) {
         load();
         if (connected()) {
            EXEC.execute(() -> {
               try {
                  String var2 = token();
                  if (var2 != null) {
                     String var3 = bestDeviceParam();
                     String var4 = "https://api.spotify.com/v1/me/player/queue?uri=" + Http.enc(var0.uri) + (var3.isEmpty() ? "" : "&" + var3.substring(1));
                     Http.Response var5 = sendJson("POST", var4, var2, null);
                     if (var5.code() == 404 && autoSelectDevice(var2)) {
                        String var6 = bestDeviceParam();
                        var4 = "https://api.spotify.com/v1/me/player/queue?uri=" + Http.enc(var0.uri) + (var6.isEmpty() ? "" : "&" + var6.substring(1));
                        var5 = sendJson("POST", var4, var2, null);
                     }

                     uiMessage = var5.code() / 100 == 2 ? "Masuk antrean: " + var0.title : friendlyApiError(var5.code(), var5.body(), "Antrean");
                     return;
                  }
               } catch (Throwable var10) {
                  uiMessage = "Gagal tambah antrean: " + var10.getMessage();
                  return;
               } finally {
                  if (var1 != null) {
                     var1.run();
                  }
               }
            });
         }
      }
   }

   public static void wakeSpotifyApp() {
      openUriInSpotify("spotify:");
   }

   public static void openUriInSpotify(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            class_156.method_668().method_670(var0);
         } catch (Throwable var2) {
         }

         String var1 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (!var1.contains("win") && var0.startsWith("spotify:")) {
            EXEC.execute(() -> {
               try {
                  new ProcessBuilder("am", "start", "-a", "android.intent.action.VIEW", "-d", var0).start();
               } catch (Throwable var2x) {
               }
            });
         }
      }
   }

   private static String bestDeviceParam() {
      String var0 = !selectedDeviceId.isEmpty() ? selectedDeviceId : sDeviceId;
      return var0 != null && !var0.isEmpty() ? "?device_id=" + Http.enc(var0) : "";
   }

   private static boolean autoSelectDevice(String var0) {
      List<SpotifyWeb.Device> var1 = fetchDevices(var0);
      devices = var1;
      if (var1.isEmpty()) {
         return false;
      }

      SpotifyWeb.Device var2 = (SpotifyWeb.Device)var1.get(0);

      for (SpotifyWeb.Device var4 : var1) {
         if (var4.active) {
            var2 = var4;
            break;
         }

         if ("Smartphone".equalsIgnoreCase(var4.type)) {
            var2 = var4;
         }
      }

      selectedDeviceId = var2.id;
      sDeviceId = var2.id;
      sDeviceName = var2.name;
      return !var2.id.isEmpty();
   }

   private static List<SpotifyWeb.Device> fetchDevices(String var0) {
      ArrayList var1 = new ArrayList();

      try {
         Http.Response var2 = Http.get("https://api.spotify.com/v1/me/player/devices", Map.of("Authorization", "Bearer " + var0));
         if (var2.code() != 200) {
            return var1;
         }

         JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
         JsonArray var4 = var3.getAsJsonArray("devices");
         if (var4 != null) {
            for (JsonElement var6 : var4) {
               JsonObject var7;
               if (var6.isJsonObject() && (!(var7 = var6.getAsJsonObject()).has("is_restricted") || !var7.get("is_restricted").getAsBoolean())) {
                  String var8 = str(var7, "id");
                  String var9 = str(var7, "name");
                  String var10 = str(var7, "type");
                  boolean var11 = var7.has("is_active") && !var7.get("is_active").isJsonNull() && var7.get("is_active").getAsBoolean();
                  int var12 = var7.has("volume_percent") && !var7.get("volume_percent").isJsonNull() ? var7.get("volume_percent").getAsInt() : -1;
                  var1.add(new SpotifyWeb.Device(var8, var9, var10, var11, var12));
               }
            }
         }
      } catch (Throwable var13) {
      }

      return var1;
   }

   private static SpotifyWeb.Item parseTrackItem(JsonObject var0) {
      String var1 = str(var0, "uri");
      String var2 = str(var0, "id");
      String var3 = str(var0, "name");
      if (!var3.isEmpty() && !var1.isEmpty()) {
         StringBuilder var4 = new StringBuilder();
         if (var0.has("artists") && var0.get("artists").isJsonArray()) {
            for (JsonElement var6 : var0.getAsJsonArray("artists")) {
               String var7;
               if (var6.isJsonObject() && !(var7 = str(var6.getAsJsonObject(), "name")).isEmpty()) {
                  if (!var4.isEmpty()) {
                     var4.append(", ");
                  }

                  var4.append(var7);
               }
            }
         }

         long var8 = var0.has("duration_ms") && !var0.get("duration_ms").isJsonNull() ? var0.get("duration_ms").getAsLong() : 0L;
         return new SpotifyWeb.Item("track", var1, var2, var3, var4.toString(), var8);
      } else {
         return null;
      }
   }

   private static SpotifyWeb.Item parsePlaylistItem(JsonObject var0) {
      String var1 = str(var0, "uri");
      String var2 = str(var0, "id");
      String var3 = str(var0, "name");
      if (!var3.isEmpty() && !var1.isEmpty()) {
         String var4 = "";
         if (var0.has("owner") && var0.get("owner").isJsonObject()) {
            var4 = str(var0.getAsJsonObject("owner"), "display_name");
         }

         int var5 = 0;
         if (var0.has("tracks") && var0.get("tracks").isJsonObject() && var0.getAsJsonObject("tracks").has("total")) {
            var5 = var0.getAsJsonObject("tracks").get("total").getAsInt();
         }

         String var6 = "Playlist" + (var4.isEmpty() ? "" : " \u00b7 " + var4) + (var5 > 0 ? " (" + var5 + ")" : "");
         return new SpotifyWeb.Item("playlist", var1, var2, var3, var6, 0L);
      } else {
         return null;
      }
   }

   private static String friendlyApiError(int var0, String var1, String var2) {
      if (var0 == 403) {
         String var3 = var1 == null ? "" : var1.toUpperCase(Locale.ROOT);
         if (var3.contains("SCOPE")) {
            return var2 + ": harap Disconnect lalu Connect ulang agar izin Playlist/Liked aktif.";
         } else {
            return var3.contains("PREMIUM") ? var2 + ": fitur kontrol jarak jauh butuh Spotify Premium." : var2 + " ditolak Spotify (403). Coba Connect ulang.";
         }
      } else if (var0 == 404) {
         return "Spotify belum aktif di perangkat mana pun. Tekan 'Buka Spotify' sekali.";
      } else {
         return var0 == 401 ? "Sesi Spotify kedaluwarsa. Tekan Connect ulang." : var2 + " gagal (HTTP " + var0 + ").";
      }
   }

   private static void poll() {
      load();
      if (!refresh.isEmpty()) {
         long var0 = System.currentTimeMillis();
         if (var0 >= nextPoll) {
            nextPoll = var0 + 1000L;

            try {
               String var4 = token();
               if (var4 == null) {
                  return;
               }

               long var5 = System.nanoTime();
               Http.Response var7 = Http.get("https://api.spotify.com/v1/me/player", Map.of("Authorization", "Bearer " + var4));
               long var8 = System.nanoTime();
               if (var7.code() == 204) {
                  sPos = -1L;
                  sPlaying = false;
                  return;
               }

               if (var7.code() == 429) {
                  nextPoll = var0 + 10000L;
                  return;
               }

               if (var7.code() == 401) {
                  Class<SpotifyWeb> var25 = SpotifyWeb.class;
                  synchronized (SpotifyWeb.class) {
                     access = "";
                     return;
                  }
               }

               if (var7.code() != 200) {
                  nextPoll = var0 + Math.min(30000L, 2000L * ++fails);
                  return;
               }

               fails = 0;
               JsonObject var10 = JsonParser.parseString(var7.body()).getAsJsonObject();
               if (var10.has("shuffle_state") && !var10.get("shuffle_state").isJsonNull()) {
                  sShuffle = var10.get("shuffle_state").getAsBoolean();
               }

               if (var10.has("device") && var10.get("device").isJsonObject()) {
                  JsonObject var3 = var10.getAsJsonObject("device");
                  String var2 = str(var3, "id");
                  String var11 = str(var3, "name");
                  if (!var2.isEmpty()) {
                     sDeviceId = var2;
                  }

                  if (!var11.isEmpty()) {
                     sDeviceName = var11;
                  }

                  if (var3.has("volume_percent") && !var3.get("volume_percent").isJsonNull() && pendingVolPct < 0) {
                     int var12;
                     sVolumePercent = var12 = var3.get("volume_percent").getAsInt();
                     sMuted = var12 == 0;
                     if (var12 > 0) {
                        sUnmuteVolume = var12;
                     }
                  }
               }

               if (!var10.has("item") || var10.get("item").isJsonNull() || !var10.has("progress_ms") || var10.get("progress_ms").isJsonNull()) {
                  sPos = -1L;
                  return;
               }

               JsonObject var22 = var10.getAsJsonObject("item");
               String var21 = "";
               if (var22.has("artists") && var22.get("artists").isJsonArray() && var22.getAsJsonArray("artists").size() > 0) {
                  var21 = var22.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString();
               } else if (var22.has("show") && var22.get("show").isJsonObject()) {
                  var21 = var22.getAsJsonObject("show").get("name").getAsString();
               }

               boolean var24 = var10.has("is_playing") && !var10.get("is_playing").isJsonNull() && var10.get("is_playing").getAsBoolean();
               long var26 = (var8 - var5) / 1000000L;
               long var14 = var10.get("progress_ms").getAsLong() + (var24 ? var26 / 2L : 0L);
               sTitle = str(var22, "name");
               sArtist = var21;
               String var16 = "";
               String var17 = "";
               if (var22.has("album") && var22.get("album").isJsonObject()) {
                  JsonObject var18 = var22.getAsJsonObject("album");
                  var16 = str(var18, "name");
                  if (var18.has("images") && var18.get("images").isJsonArray() && var18.getAsJsonArray("images").size() > 0) {
                     var17 = str(var18.getAsJsonArray("images").get(0).getAsJsonObject(), "url");
                  }
               }

               sAlbum = var16;
               sCover = var17;
               sDur = var22.has("duration_ms") && !var22.get("duration_ms").isJsonNull() ? var22.get("duration_ms").getAsLong() : 0L;
               sPlaying = var24;
               sAt = var8;
               sPos = var14;
               if (!"on".equals(state)) {
                  state = "on";
                  error = "";
               }
            } catch (Throwable var20) {
               nextPoll = var0 + Math.min(30000L, 2000L * ++fails);
            }
         }
      }
   }

   static long positionFor(Track var0) {
      long var1 = sPos;
      if (var1 >= 0L && var0 != null) {
         long var3 = (System.nanoTime() - sAt) / 1000000L;
         if (var3 > 4000L) {
            return -1L;
         } else if (!same(var0.title, sTitle)) {
            return -1L;
         } else if (sDur > 0L && var0.durationMs > 0L && Math.abs(sDur - var0.durationMs) > 3000L) {
            return -1L;
         } else {
            return sPlaying ? var1 + var3 : var1;
         }
      } else {
         return -1L;
      }
   }

   public static Track nowPlaying() {
      start();
      long var0 = sPos;
      if (var0 >= 0L && !sTitle.isEmpty()) {
         long var2 = (System.nanoTime() - sAt) / 1000000L;
         if (var2 > 6000L) {
            return null;
         }

         long var4 = sPlaying ? var0 + var2 : var0;
         return new Track(sTitle, sArtist, sAlbum, sDur, var4, sPlaying, "Spotify", var4);
      } else {
         return null;
      }
   }

   static String coverUrl() {
      return sCover;
   }

   public static void command(String var0, String var1) {
      EXEC.execute(() -> {
         try {
            String var2 = token();
            if (var2 == null) {
               return;
            }

            String var3 = var1.contains("?") ? "&" : "?";
            String var4 = bestDeviceParam();
            String var5 = var4.isEmpty() ? "" : var3 + var4.substring(1);
            Http.Response var6 = sendJson(var0, "https://api.spotify.com/v1/me/player/" + var1 + var5, var2, null);
            if (var6.code() == 404 && autoSelectDevice(var2)) {
               String var7 = bestDeviceParam();
               String var8 = var7.isEmpty() ? "" : var3 + var7.substring(1);
               var6 = sendJson(var0, "https://api.spotify.com/v1/me/player/" + var1 + var8, var2, null);
            }

            if (var6.code() == 404) {
               uiMessage = "Spotify belum aktif. Ketuk 'Buka Spotify' sekali.";
            } else if (var6.code() == 403 && var6.body() != null && var6.body().toUpperCase(Locale.ROOT).contains("PREMIUM")) {
               uiMessage = "Kontrol ini butuh Spotify Premium.";
            }

            nextPoll = 0L;
            Thread.sleep(150L);
            poll();
         } catch (Throwable var9) {
         }
      });
   }

   public static boolean isPlaying() {
      return sPlaying;
   }

   static long sampleAt() {
      return sAt;
   }

   private static Http.Response sendJson(String var0, String var1, String var2, String var3) throws Exception {
      BodyPublisher var4 = var3 == null ? BodyPublishers.noBody() : BodyPublishers.ofString(var3, StandardCharsets.UTF_8);
      Builder var5 = HttpRequest.newBuilder(URI.create(var1))
         .timeout(Duration.ofSeconds(8L))
         .method(var0, var4)
         .header("User-Agent", "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)")
         .header("Authorization", "Bearer " + var2);
      if (var3 != null) {
         var5.header("Content-Type", "application/json");
      }

      HttpResponse var6 = JSON_CLIENT.send(var5.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      return new Http.Response(var6.statusCode(), (String)var6.body());
   }

   private static String str(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         try {
            return var0.get(var1).getAsString();
         } catch (Throwable var3) {
            return "";
         }
      } else {
         return "";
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
                  var1.append(String.format("\\u%04x", var3));
               } else {
                  var1.append(var3);
               }
         }
      }

      var1.append("\"");
      return var1.toString();
   }

   private static boolean same(String var0, String var1) {
      String var2 = norm(var0);
      String var3 = norm(var1);
      return !var2.isEmpty() && (var2.equals(var3) || var2.startsWith(var3) || var3.startsWith(var2));
   }

   private static String norm(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[\\s\\p{Punct}]+", "");
   }

   private static String readLine(InputStream var0) throws Exception {
      StringBuilder var2 = new StringBuilder();

      int var1;
      while ((var1 = var0.read()) != -1 && var1 != 10 && var2.length() < 8192) {
         if (var1 != 13) {
            var2.append((char)var1);
         }
      }

      return var2.toString();
   }

   private static void reply(Socket var0, int var1, String var2) throws Exception {
      String var3 = "<!doctype html><meta charset=utf-8><title>LyricsZymu</title><body style=\"background:#0b1120;color:#e2e8f0;font:16px sans-serif;display:grid;place-items:center;height:90vh;text-align:center;padding:20px\"><p>"
         + var2
         + "</p>";
      byte[] var4 = var3.getBytes(StandardCharsets.UTF_8);
      OutputStream var5 = var0.getOutputStream();
      var5.write(
         ("HTTP/1.1 " + var1 + " OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + var4.length + "\r\nConnection: close\r\n\r\n")
            .getBytes(StandardCharsets.US_ASCII)
      );
      var5.write(var4);
      var5.flush();
   }

   private static Map<String, String> parseQuery(String var0) {
      HashMap var1 = new HashMap();

      for (String var5 : var0.split("&")) {
         int var6 = var5.indexOf(61);
         if (var6 > 0) {
            var1.put(URLDecoder.decode(var5.substring(0, var6), StandardCharsets.UTF_8), URLDecoder.decode(var5.substring(var6 + 1), StandardCharsets.UTF_8));
         }
      }

      return var1;
   }

   public static final class Device {
      public final String id;
      public final String name;
      public final String type;
      public final boolean active;
      public final int volumePercent;

      public Device(String var1, String var2, String var3, boolean var4, int var5) {
         this.id = var1 == null ? "" : var1;
         this.name = var2 == null ? "Unknown" : var2;
         this.type = var3 == null ? "" : var3;
         this.active = var4;
         this.volumePercent = var5;
      }
   }

   public static final class Item {
      public final String type;
      public final String uri;
      public final String id;
      public final String title;
      public final String subtitle;
      public final long durationMs;

      public Item(String var1, String var2, String var3, String var4, String var5, long var6) {
         this.type = var1 == null ? "track" : var1;
         this.uri = var2 == null ? "" : var2;
         this.id = var3 == null ? "" : var3;
         this.title = var4 == null ? "" : var4;
         this.subtitle = var5 == null ? "" : var5;
         this.durationMs = Math.max(0L, var6);
      }

      public boolean isContext() {
         return "playlist".equals(this.type) || "album".equals(this.type);
      }
   }
}
