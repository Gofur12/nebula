package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.streambridge.integration.BridgeStatus;
import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PushbackInputStream;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.WebSocket.Listener;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

public final class TikTokLiveBridge implements StreamPlatformLifecycle.Transport, dev.nebulamusicmusic.streambridge.integration.BridgeView {
   private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36";
   private static final String BROWSER_VERSION = "5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36";
   private static final String ORIGIN_TIKTOK = "https://www.tiktok.com";
   private static final String EULERSTREAM_FETCH_URL = "https://tiktok.eulerstream.com/webcast/fetch";
   private static final String WS_FETCH_PATH = "/webcast/im/fetch/ws/";
   private static final Pattern P_ROOM_ID = Pattern.compile("\"roomId\"\\s*:\\s*\"?(\\d{6,})\"?");
   private static final Pattern P_ROOM_ID_ALT = Pattern.compile("room_id=(\\d{6,})");
   private static final Pattern P_VIEWER_CNT = Pattern.compile("\"(?:userCount|viewerCount|user_count)\"\\s*:\\s*(\\d+)");
   private static final Pattern P_LIKE_CNT = Pattern.compile("\"(?:likeCount|like_count)\"\\s*:\\s*(\\d+)");
   private static final Pattern P_LIVE_STATUS = Pattern.compile("\"liveRoom\"[\\s\\S]{0,1200}?\"status\"\\s*:\\s*(\\d+)");
   private static final Pattern P_WSS_URL = Pattern.compile("(wss:(?://|\\\\/\\\\/)[^\"'\\s<>]{4,800})");
   private static final Pattern P_CURSOR_HTML = Pattern.compile("\"(?:cursor)\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_EXT_HTML = Pattern.compile("\"(?:internalExt|internal_ext)\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_IMPRP_HTML = Pattern.compile("\"(?:imprp)\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_WRSS_HTML = Pattern.compile("\"(?:wrss)\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_HANDLE_URL = Pattern.compile("tiktok\\.com/@([A-Za-z0-9_.]+)");
   private static final Pattern P_UNIVERSAL_JSON = Pattern.compile("<script[^>]*id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\"[^>]*>([\\s\\S]*?)</script>");
   private static final Pattern P_SIGI_JSON = Pattern.compile("<script[^>]*id=\"SIGI_STATE\"[^>]*>([\\s\\S]*?)</script>");
   private static final Pattern P_HTML_TTWID = Pattern.compile("\"?ttwid\"?\\s*[:=]\\s*\"?([A-Za-z0-9%._~+/-|=]{8,})\"?");
   private static final Pattern P_HTML_MS_TOKEN = Pattern.compile("\"?msToken\"?\\s*[:=]\\s*\"?([A-Za-z0-9%._~+/-|=]{8,})\"?");
   private static final Pattern P_HTML_CSRF = Pattern.compile("\"?(?:csrfToken|tt_csrf_token)\"?\\s*[:=]\\s*\"?([A-Za-z0-9%._~+/-|=]{6,})\"?");
   private static final Pattern P_HTML_CHAIN_TOKEN = Pattern.compile("\"?tt_chain_token\"?\\s*[:=]\\s*\"?([A-Za-z0-9%._~+/-|=]{8,})\"?");
   private static final ExecutorService SHARED_HTTP_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-TikTokHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient SHARED_HTTP = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .connectTimeout(Duration.ofMillis(6000L))
      .followRedirects(Redirect.NORMAL)
      .executor(SHARED_HTTP_POOL)
      .build();
   private static final HttpClient SHARED_DIRECT_HTTP = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .connectTimeout(Duration.ofMillis(6000L))
      .followRedirects(Redirect.NEVER)
      .executor(SHARED_HTTP_POOL)
      .build();
   private static final HttpClient SHARED_WS_HTTP = HttpClient.newBuilder()
      .version(Version.HTTP_1_1)
      .connectTimeout(Duration.ofMillis(10000L))
      .executor(SHARED_HTTP_POOL)
      .build();
   private final StreamMetrics metrics = StreamRuntime.get().metrics();
   private final HttpClient http;
   private final HttpClient directHttp;

   private volatile String tiktokBaseUrl = "https://www.tiktok.com";
   private volatile String webcastBaseUrl = "https://webcast.tiktok.com";
   private volatile String eulerStreamBaseUrl = "https://tiktok.eulerstream.com/webcast/fetch";
   private volatile String[] wsFallbackBases = new String[0];
   private volatile String targetInput = "ws://127.0.0.1:21213";
   private volatile String signConfig = "";
   private volatile boolean running;
   private volatile BridgeStatus status = BridgeStatus.DISCONNECTED;
   private volatile String statusMessage = "Disconnected";
   private volatile Thread workerThread;
   private volatile WebSocket activeSocket;
   private volatile ServerSocket activeLocalServer;
   private volatile List<String> lastFallbackSetCookies = Collections.emptyList();
   private volatile String lastFallbackError = "";
   private final Map<String, Boolean> seenImKeys = Collections.synchronizedMap(new LinkedHashMap<String, Boolean>(512, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 512;
      }
   });

   public TikTokLiveBridge() {
      this.http = SHARED_HTTP;
      this.directHttp = SHARED_DIRECT_HTTP;
   }

   public void setTarget(String var1) {
      this.targetInput = var1 == null ? "" : var1.trim();
   }

   public String getTarget() {
      return this.targetInput;
   }

   public void setSignConfig(String var1) {
      this.signConfig = var1 == null ? "" : var1.trim();
   }

   public String getSignConfig() {
      return this.signConfig;
   }

   public void setEndpointsForTesting(String var1, String var2, String... var3) {
      if (var1 != null && !var1.isBlank()) {
         this.tiktokBaseUrl = trimTrailingSlash(var1);
      }

      if (var2 != null && !var2.isBlank()) {
         this.webcastBaseUrl = trimTrailingSlash(var2);
      }

      if (var3 != null && var3.length > 0) {
         this.wsFallbackBases = var3;
      }
   }

   public void setEulerStreamEndpointForTesting(String var1) {
      if (var1 != null && !var1.isBlank()) {
         this.eulerStreamBaseUrl = trimTrailingSlash(var1);
      }
   }


   @Override
   public StreamEventBus.Platform platform() {
      return StreamEventBus.Platform.TIKTOK;
   }

   public synchronized void failWithLicenseWarning(String var1) {
      if (this.running) {
         this.stop();
      }

      String var2 = var1 != null && !var1.isBlank() ? var1 : "Kunci Nebula Stream Bridge tidak cocok untuk akun TikTok ini";
      this.status = BridgeStatus.ERROR;
      this.statusMessage = var2;
      new StreamIngress(StreamEventBus.Platform.TIKTOK).status(var2);
   }

   /**
    * Stream Bridge is part of Nebula Client and does not require a legacy
    * legacy third-party license. Keep this compatibility method so existing
    * connection flow remains unchanged while allowing TikTok targets normally.
    */
   private boolean verifyTiktokLicenseAccess(String var1, String var2) {
      return true;
   }

   @Override
   public synchronized void start() {
      if (this.running) {
         this.stop();
      }

      String var1 = this.targetInput == null ? "" : this.targetInput.trim();
      if (var1.isEmpty()) {
         this.status = BridgeStatus.ERROR;
         this.statusMessage = "Masukkan @username TikTok atau ws://localhost:21213";
      } else if (this.verifyTiktokLicenseAccess(var1, this.signConfig)) {
         this.running = true;
         this.seenImKeys.clear();
   
         this.status = BridgeStatus.CONNECTING;
         this.statusMessage = "Connecting...";
         Nebula.LOG.info("[Nebula-Bridge] [TikTok] Starting worker for target='{}'", var1);
         this.workerThread = new Thread(this::runLoop, "Nebula-TikTokLive");
         this.workerThread.setDaemon(true);
         this.workerThread.start();
      }
   }

   @Override
   public synchronized void stop() {
      this.running = false;
      this.seenImKeys.clear();

      this.status = BridgeStatus.DISCONNECTED;
      this.statusMessage = "Disconnected";
      this.metrics.resetPlatform(StreamEventBus.Platform.TIKTOK);
      WebSocket var1 = this.activeSocket;
      this.activeSocket = null;
      if (var1 != null) {
         try {
            var1.sendClose(1000, "stop");
            var1.abort();
         } catch (Throwable var5) {
         }
      }

      ServerSocket var2 = this.activeLocalServer;
      this.activeLocalServer = null;
      if (var2 != null) {
         try {
            var2.close();
         } catch (Throwable var4) {
         }
      }

      Thread var3 = this.workerThread;
      this.workerThread = null;
      if (var3 != null) {
         var3.interrupt();
      }
   }

   public boolean isRunning() {
      return this.running;
   }

   public BridgeStatus status() {
      return this.status;
   }

   public String statusMessage() {
      return this.statusMessage;
   }

   private static boolean isLocalHttpBridgeAddress(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      return var1.startsWith("http://127.0.0.1") || var1.startsWith("http://localhost");
   }

   private static boolean isLocalSocketTarget(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      return var1.contains("127.0.0.1") || var1.contains("localhost");
   }

   private static int extractPortOrDefault(String var0, int var1) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            URI var2 = URI.create(var0.trim());
            if (var2.getPort() > 0) {
               return var2.getPort();
            }
         } catch (Throwable var3) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private void runLoop() {
      int var1 = 2500;
      boolean var2 = false;
      boolean var3 = false;

      while (this.running) {
         try {
            String var4 = this.signConfig == null ? "" : this.signConfig.trim();
            String var14 = this.targetInput == null ? "" : this.targetInput.trim();
            if (!this.verifyTiktokLicenseAccess(var14, var4)) {
               this.running = false;
               break;
            }

            if (isLocalHttpBridgeAddress(var4)) {
               NebulaConfig var16 = ConfigManager.get();
               if (var16 != null) {
                  var16.streamTiktokLocalMode = true;
                  var16.streamTiktokLocalUrl = var4;
                  var16.streamTiktokTarget = var4;
               }

               var2 = true;
               var3 = false;
               this.runLocalPostBridgeReceiver(var4);
               var1 = 2500;
            } else {
               if (!var14.startsWith("http://")
                  && !var14.startsWith("https://")
                  && !var14.startsWith("ws://")
                  && !var14.startsWith("wss://")
                  && (var14.startsWith("127.0.0.1") || var14.startsWith("localhost"))) {
                  var14 = "ws://" + var14;
               }

               if (!isLocalHttpBridgeAddress(var14) || !var14.contains("/tiktok-bridge") && !var14.contains(":8765")) {
                  if ((!var14.startsWith("http://") || var14.contains("tiktok.com")) && (!var14.startsWith("https://") || !isLocalSocketTarget(var14))) {
                     if (!var14.startsWith("ws://") && !var14.startsWith("wss://")) {
                        if (!var2 && this.status != BridgeStatus.ERROR) {
                           this.status = BridgeStatus.CONNECTING;
                           this.statusMessage = "Connecting... (Stage 1 @" + cleanHandle(var14) + ")";
                        }

                        TikTokLiveBridge.RoomDiscovery var15 = this.discoverDirectRoomStage1(var14);
                        if (!this.running) {
                           break;
                        }

                        if (var15.viewerCount > 0L) {
                           this.metrics.setTikTokViewers(var15.viewerCount);
                        }

                        if (var15.likeCount > 0L) {
                           this.metrics.setTikTokTotalLikes(var15.likeCount);
                        }

                        if (var15.liveStatus == 4) {
                           this.status = BridgeStatus.ERROR;
                           this.statusMessage = "@" + cleanHandle(var14) + " sedang offline";
                           Nebula.LOG.warn("[Nebula-Bridge] [TikTok] @{} is offline (liveStatus=4)", var15.handle);
                           Thread.sleep(9000L);
                        } else if (var15.roomId.isEmpty()) {
                           this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
                           this.statusMessage = var15.errorReason != null && !var15.errorReason.isEmpty()
                              ? var15.errorReason
                              : "roomId tidak ditemukan untuk @" + var15.handle;
                           Nebula.LOG.warn("[Nebula-Bridge] [TikTok] Missing roomId after Stage 1 for '@{}'", var15.handle);
                           Thread.sleep(Math.min(12000, var1));
                           var1 = Math.min(20000, var1 * 2);
                        } else {
                           this.status = BridgeStatus.CONNECTING;
                           this.statusMessage = "Connecting... (Stage 2 Handshake @" + var15.handle + ")";
                           boolean var17 = this.performStage2Handshake(var15);
                           if (!this.running) {
                              break;
                           }

                           if (!var17 || (var15.pushServer == null || var15.pushServer.isEmpty()) && this.wsFallbackBases.length == 0) {
                              this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
                              this.statusMessage = var15.errorReason != null && !var15.errorReason.isEmpty()
                                 ? var15.errorReason
                                 : "Gagal memperoleh push_server untuk @" + var15.handle;
                              Nebula.LOG.warn("[Nebula-Bridge] [TikTok] Stage 2 failed for @{} ({})", new Object[]{var15.handle, this.statusMessage});
                              Thread.sleep(Math.min(12000, var1));
                              var1 = Math.min(20000, var1 * 2);
                           } else {
                              List var19 = this.buildWebSocketCandidateUrls(var15);
                              if (var19.isEmpty()) {
                                 this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
                                 this.statusMessage = "push_server tidak tersedia untuk @" + var15.handle;
                                 Thread.sleep(Math.min(12000, var1));
                                 var1 = Math.min(20000, var1 * 2);
                              } else {
                                 this.status = BridgeStatus.CONNECTING;
                                 this.statusMessage = "Menghubungkan WS @" + var15.handle + "...";
                                 this.connectWebSocketCandidates(var19, var15);
                                 var2 = true;
                                 var1 = 2500;
                              }
                           }
                        }
                     } else {
                        boolean var6 = isLocalSocketTarget(var14);
                        this.status = BridgeStatus.CONNECTING;
                        this.statusMessage = var6 ? "Menghubungkan relay lokal (" + var14 + ")..." : "Connecting... (" + var14 + ")";

                        try {
                           boolean var7 = this.runWebSocketSession(var14, null);
                           if (var7) {
                              var2 = true;
                              var3 = false;
                           }

                           var1 = 2500;
                        } catch (Throwable var10) {
                           if (!this.running) {
                              break;
                           }

                           if (!var6) {
                              throw var10;
                           }

                           if (!isConnectException(var10)) {
                              String var8 = var14.replaceFirst("^wss://", "https://").replaceFirst("^ws://", "http://");
                              Nebula.LOG
                                 .warn("[Nebula-Bridge] [TikTok] WS lokal {} gagal ({}), mencoba HTTP fallback", new Object[]{var14, safeShortError(var10)});
                              this.runLocalHttpPoll(var8);
                              var2 = true;
                              var3 = false;
                              var1 = 2500;
                           } else {
                              int var18 = extractPortOrDefault(var14, 21213);
                              if (!var3) {
                                 Nebula.LOG
                                    .warn(
                                       "[Nebula-Bridge] [TikTok] Relay lokal tidak aktif di port {} ({}). Jalankan bridge lokal atau ganti ke mode @username.",
                                       new Object[]{var18, var14}
                                    );
                                 var3 = true;
                              }

                              this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
                              this.statusMessage = "Relay lokal tidak aktif di port " + var18;
                              Thread.sleep(Math.min(12000, var1));
                              var1 = Math.min(20000, var1 * 2);
                           }
                        }
                     }
                  } else {
                     var2 = true;
                     var3 = false;
                     this.runLocalHttpPoll(var14);
                     var1 = 2500;
                  }
               } else {
                  var2 = true;
                  var3 = false;
                  this.runLocalPostBridgeReceiver(var14);
                  var1 = 2500;
               }
            }
         } catch (InterruptedException var11) {
            break;
         } catch (Throwable var12) {
            if (!this.running) {
               break;
            }

            if (isLocalSocketTarget(this.targetInput) && isConnectException(var12)) {
               int var13 = extractPortOrDefault(this.targetInput, 21213);
               if (!var3) {
                  Nebula.LOG.warn("[Nebula-Bridge] [TikTok] Relay lokal tidak aktif di port {} ({}).", new Object[]{var13, this.targetInput});
                  var3 = true;
               }

               this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
               this.statusMessage = "Relay lokal tidak aktif di port " + var13;
            } else {
               String var5 = safeShortError(var12);
               if (var5.contains("Connection refused") || var5.contains("ConnectException")) {
                  var5 = "Koneksi ditolak (" + var5 + ")";
               }

               this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
               this.statusMessage = (var2 ? "Reconnecting: " : "") + var5;
               Nebula.LOG.warn("[Nebula-Bridge] [TikTok] Connection error for '{}': {}", new Object[]{this.targetInput, var5});
            }

            try {
               Thread.sleep(Math.min(12000, var1));
            } catch (InterruptedException var9) {
               break;
            }

            var1 = Math.min(20000, var1 * 2);
         }
      }
   }

   private TikTokLiveBridge.RoomDiscovery discoverDirectRoomStage1(String var1) {
      TikTokLiveBridge.RoomDiscovery var2 = new TikTokLiveBridge.RoomDiscovery();

      try {
         String var3 = cleanHandle(var1);
         if (var3.isEmpty()) {
            var2.errorReason = "Username TikTok kosong";
            return var2;
         }

         var2.handle = var3;
         String var4 = buildLiveReferer(var3);
         String var5 = this.tiktokBaseUrl + "/@" + var3 + "/live";
         TikTokLiveBridge.HttpStringResult var6 = this.sendDirectGetString(
            var5,
            var4,
            "https://www.tiktok.com",
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8",
            "gzip",
            Duration.ofSeconds(12L),
            var2,
            buildNavHeaders()
         );
         int var7 = var6.body != null ? var6.body.length() : 0;
         Nebula.LOG
            .info(
               "[Nebula-Bridge] [TikTok] Stage 1 GET {} -> HTTP {} (len={}, cookies={})",
               new Object[]{var5, var6.statusCode, var7, var2.cookieMap.keySet()}
            );
         if (var6.statusCode != 200) {
            Nebula.LOG.warn("[Nebula-Bridge] HTTP {} on {} body={}", new Object[]{var6.statusCode, var5, truncateBodyForLog(var6.body)});
            if (var6.statusCode >= 400) {
               var2.errorReason = "HTTP " + var6.statusCode + " saat memuat @" + var3;
            }
         }

         String var8 = var6.body == null ? "" : var6.body;
         extractCookiesFromHtml(var8, var2);
         this.extractFromEmbeddedJson(var8, P_UNIVERSAL_JSON, var2);
         this.extractFromEmbeddedJson(var8, P_SIGI_JSON, var2);
         if (var2.roomId.isEmpty()) {
            Matcher var9 = P_ROOM_ID.matcher(var8);
            if (var9.find()) {
               var2.roomId = var9.group(1);
            } else {
               Matcher var10 = P_ROOM_ID_ALT.matcher(var8);
               if (var10.find()) {
                  var2.roomId = var10.group(1);
               }
            }
         }

         if (var2.liveStatus < 0) {
            Matcher var13 = P_LIVE_STATUS.matcher(var8);
            if (var13.find()) {
               try {
                  var2.liveStatus = Integer.parseInt(var13.group(1));
               } catch (NumberFormatException var11) {
               }
            }
         }

         if (var2.viewerCount <= 0L) {
            Matcher var14 = P_VIEWER_CNT.matcher(var8);
            if (var14.find()) {
               var2.viewerCount = Long.parseLong(var14.group(1));
            }
         }

         if (var2.likeCount <= 0L) {
            Matcher var15 = P_LIKE_CNT.matcher(var8);
            if (var15.find()) {
               var2.likeCount = Long.parseLong(var15.group(1));
            }
         }

         if (var2.pushServer.isEmpty()) {
            Matcher var16 = P_WSS_URL.matcher(var8);

            while (var16.find()) {
               String var21 = cleanEscapedUrl(var16.group(1));
               if (var21.contains("webcast")) {
                  var2.pushServer = var21;
                  break;
               }
            }
         }

         if (var2.cursor.isEmpty()) {
            Matcher var17 = P_CURSOR_HTML.matcher(var8);
            if (var17.find()) {
               var2.cursor = var17.group(1);
            }
         }

         if (var2.internalExt.isEmpty()) {
            Matcher var18 = P_EXT_HTML.matcher(var8);
            if (var18.find()) {
               var2.internalExt = var18.group(1);
            }
         }

         if (var2.imprp.isEmpty()) {
            Matcher var19 = P_IMPRP_HTML.matcher(var8);
            if (var19.find()) {
               var2.imprp = var19.group(1);
            }
         }

         if (var2.wrss.isEmpty()) {
            Matcher var20 = P_WRSS_HTML.matcher(var8);
            if (var20.find()) {
               var2.wrss = var20.group(1);
            }
         }

         if (var2.roomId.isEmpty() || !var2.hasCookie("ttwid") || !var2.hasCookie("msToken")) {
            this.queryPublicApiLiveRoom(var3, var2);
         }

         var2.rebuildCookieHeader();
         Nebula.LOG
            .info(
               "[Nebula-Bridge] Stage 1 extracted roomId={}, ttwid={}, msToken={}, cookies={}",
               new Object[]{var2.roomId, var2.hasCookie("ttwid") ? "ok" : "missing", var2.hasCookie("msToken") ? "ok" : "missing", var2.cookieMap.keySet()}
            );
      } catch (Throwable var12) {
         var2.errorReason = safeShortError(var12);
         Nebula.LOG.warn("[Nebula-Bridge] [TikTok] Stage 1 discovery error for '{}': {}", new Object[]{var1, var2.errorReason});
      }

      return var2;
   }

   private static Map<String, String> buildNavHeaders() {
      LinkedHashMap var0 = new LinkedHashMap();
      var0.put("Sec-Fetch-Dest", "document");
      var0.put("Sec-Fetch-Mode", "navigate");
      var0.put("Sec-Fetch-Site", "none");
      return var0;
   }

   private static String buildLiveReferer(String var0) {
      return var0 != null && !var0.isEmpty() ? "https://www.tiktok.com/@" + var0 + "/live" : "https://www.tiktok.com/";
   }

   private boolean performStage2Handshake(TikTokLiveBridge.RoomDiscovery var1) {
      if (var1 == null) {
         return false;
      }

      String var2 = this.signConfig == null ? "" : this.signConfig.trim();
      if (var2.startsWith("https://")) {
         boolean var8 = this.tryCustomSignServerHandshake(var1, var2);
         this.logStage2Diagnostics(var1);
         return var8;
      }

      if (var1.roomId.isEmpty()) {
         return false;
      }

      String var3 = var1.pushServer;
      var1.pushServer = "";
      boolean var4 = this.tryPrimaryImFetchHandshake(var1);
      if (var4 && !var1.pushServer.isEmpty()) {
         this.logStage2Diagnostics(var1);
         return true;
      }

      Nebula.LOG
         .info(
            "[Nebula-Bridge] [TikTok] Stage 2 direct im/fetch tidak menghasilkan paket penuh -> memanggil EulerStream Sign API untuk roomId={}",
            var1.roomId
         );
      byte[] var5 = this.fetchSignedImPacket(var1.roomId, var1.buildCookieHeader());
      if (!this.lastFallbackSetCookies.isEmpty()) {
         for (String var7 : this.lastFallbackSetCookies) {
            var1.mergeCookieHeaderString(var7);
         }
      }

      var1.stage2Source = "eulerstream";
      var1.stage2Bytes = var5 == null ? 0 : var5.length;
      boolean var9 = false;
      if (var5 != null && var5.length > 0) {
         var9 = this.parseStage2Payload(var5, var1);
      }

      if (!var9 && var1.pushServer.isEmpty() && var3 != null && !var3.isEmpty()) {
         var1.pushServer = var3;
      }

      if (!var9 && (var1.errorReason == null || var1.errorReason.isEmpty())) {
         var1.errorReason = this.lastFallbackError != null && !this.lastFallbackError.isEmpty()
            ? this.lastFallbackError
            : "EulerStream tidak mengembalikan push_server";
      }

      this.logStage2Diagnostics(var1);
      return !var1.pushServer.isEmpty() || this.wsFallbackBases.length > 0;
   }

   private void logStage2Diagnostics(TikTokLiveBridge.RoomDiscovery var1) {
      if (var1 != null) {
         String var2 = extractHostForLog(var1.pushServer);
         String var3 = var1.cursor != null && !var1.cursor.isEmpty() ? "present(" + var1.cursor.length() + ")" : "empty";
         int var4 = var1.routeParams != null ? var1.routeParams.size() : 0;
         Nebula.LOG
            .info(
               "[Nebula-Bridge] [TikTok] Stage 2 Diagnostik: source={}, bytes={}, push_server={}, cursor={}, route_params={}",
               new Object[]{var1.stage2Source, var1.stage2Bytes, var2.isEmpty() ? "<none>" : var2, var3, var4}
            );
      }
   }

   private boolean tryPrimaryImFetchHandshake(TikTokLiveBridge.RoomDiscovery var1) {
      try {
         String var2 = this.webcastBaseUrl
            + "/webcast/im/fetch/?aid=1988&app_language=en&app_name=tiktok_web&browser_language=en-US&browser_name=Mozilla&browser_online=true&browser_platform=Win32&browser_version="
            + urlEncodeQuery("5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
            + "&cookie_enabled=true&device_platform=web&did_rule=3&fetch_rule=1&identity=audience&last_rtt=0&live_id=12&resp_content_type=protobuf&screen_height=1080&screen_width=1920&tz_name="
            + urlEncodeQuery("UTC")
            + "&update_version_code=1.3.0&version_code=180800&webcast_sdk_version=1.3.0&room_id="
            + urlEncodeQuery(var1.roomId)
            + "&user_unique_id="
            + urlEncodeQuery(var1.userUniqueId);
         String var3 = var1.getCookie("msToken");
         if (!var3.isEmpty()) {
            var2 = var2 + "&msToken=" + urlEncodeQuery(var3);
         }

         if (!var1.cursor.isEmpty()) {
            var2 = var2 + "&cursor=" + urlEncodeQuery(var1.cursor);
         }

         if (!var1.internalExt.isEmpty()) {
            var2 = var2 + "&internal_ext=" + urlEncodeQuery(var1.internalExt);
         }

         String var4 = buildLiveReferer(var1.handle);
         TikTokLiveBridge.HttpByteResult var5 = this.sendDirectGetBytes(
            var2, var4, "https://www.tiktok.com", "application/x-protobuf, application/octet-stream, */*", "gzip", Duration.ofSeconds(10L), var1
         );
         byte[] var6 = maybeGunzip(var5.body);
         int var7 = var6 == null ? 0 : var6.length;
         var1.stage2Source = "direct";
         var1.stage2Bytes = var7;
         Nebula.LOG.info("[Nebula-Bridge] TikTok Stage 2 direct im/fetch HTTP={} bytes={}", var5.statusCode, var7);
         if (var5.statusCode != 200) {
            Nebula.LOG.warn("[Nebula-Bridge] HTTP {} on {} body={}", new Object[]{var5.statusCode, var2, truncateBodyForLog(var6)});
            return false;
         } else {
            return var7 == 0 ? false : this.parseStage2Payload(var6, var1);
         }
      } catch (Throwable var8) {
         var1.stage2Source = "direct";
         var1.stage2Bytes = 0;
         Nebula.LOG.warn("[Nebula-Bridge] TikTok Stage 2 direct im/fetch error: {}", safeShortError(var8));
         return false;
      }
   }

   private byte[] fetchSignedImPacket(String var1, String var2) {
      this.lastFallbackSetCookies = Collections.emptyList();
      this.lastFallbackError = "";
      if (var1 != null && !var1.isEmpty()) {
         String var3 = this.eulerStreamBaseUrl + "?room_id=" + urlEncodeQuery(var1) + "&client=ttlive-java";

         try {
            Builder var4 = HttpRequest.newBuilder(URI.create(var3))
               .timeout(Duration.ofSeconds(12L))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
               .header("Accept", "application/x-protobuf, application/octet-stream, application/json, */*")
               .header("Accept-Encoding", "gzip")
               .header("Accept-Language", "en-US,en;q=0.9")
               .header("Origin", "https://www.tiktok.com")
               .header("Referer", "https://www.tiktok.com/");
            if (var2 != null && !var2.isEmpty()) {
               var4.header("Cookie", var2);
            }

            HttpResponse var5 = this.http.send(var4.GET().build(), BodyHandlers.ofInputStream());
            byte[] var6 = maybeGunzip(readHttpResponseBytes(var5));
            int var7 = var5.statusCode();
            ArrayList var8 = new ArrayList();

            for (String var10 : var5.headers().allValues("x-set-tt-cookie")) {
               if (var10 != null && !var10.isBlank()) {
                  var8.add(var10);
               }
            }

            for (String var16 : var5.headers().allValues("X-Set-TT-Cookie")) {
               if (var16 != null && !var16.isBlank()) {
                  var8.add(var16);
               }
            }

            for (String var17 : var5.headers().allValues("set-cookie")) {
               if (var17 != null && !var17.isBlank()) {
                  int var11 = var17.indexOf(59);
                  var8.add(var11 >= 0 ? var17.substring(0, var11) : var17);
               }
            }

            if (!var8.isEmpty()) {
               this.lastFallbackSetCookies = var8;
            }

            int var15 = var6 == null ? 0 : var6.length;
            Nebula.LOG.info("[Nebula-Bridge] TikTok Stage 2 EulerStream GET -> HTTP={} bytes={}", var7, var15);
            if (var7 != 200) {
               this.lastFallbackError = "EulerStream HTTP " + var7;
               Nebula.LOG.warn("[Nebula-Bridge] EulerStream HTTP {} body={}", new Object[]{var7, truncateBodyForLog(var6)});
               return new byte[0];
            } else {
               return var6 == null ? new byte[0] : var6;
            }
         } catch (Throwable var12) {
            this.lastFallbackError = "EulerStream error: " + safeShortError(var12);
            Nebula.LOG.warn("[Nebula-Bridge] EulerStream request error: {}", safeShortError(var12));
            return new byte[0];
         }
      } else {
         this.lastFallbackError = "roomId kosong";
         return new byte[0];
      }
   }

   private boolean parseStage2Payload(byte[] var1, TikTokLiveBridge.RoomDiscovery var2) {
      if (var1 != null && var1.length != 0 && var2 != null) {
         return var1[0] != 123 && var1[0] != 91
            ? this.parseHandshakeProtobufResponse(var1, var2)
            : this.parseSignJsonResponse(new String(var1, StandardCharsets.UTF_8), var2);
      } else {
         return false;
      }
   }

   private boolean tryCustomSignServerHandshake(TikTokLiveBridge.RoomDiscovery var1, String var2) {
      try {
         String var3 = buildCustomSignRequestUrl(var2, var1);
         Nebula.LOG.info("[Nebula-Bridge] TikTok Custom Sign GET -> {}", sanitizeUrlForLog(var3));
         String var4 = buildLiveReferer(var1.handle);
         TikTokLiveBridge.HttpByteResult var5 = this.sendDirectGetBytes(
            var3,
            var4,
            "https://www.tiktok.com",
            "application/json, application/x-protobuf, application/octet-stream, */*",
            "gzip",
            Duration.ofSeconds(12L),
            var1
         );
         if (var5.headers != null) {
            for (String var7 : var5.headers.allValues("x-set-tt-cookie")) {
               var1.mergeCookieHeaderString(var7);
            }

            for (String var13 : var5.headers.allValues("X-Set-TT-Cookie")) {
               var1.mergeCookieHeaderString(var13);
            }

            if (var1.roomId.isEmpty()) {
               String var11 = var5.headers.firstValue("x-room-id").or(() -> var5.headers.firstValue("X-Room-Id")).orElse("");
               if (var11.matches("\\d{6,}")) {
                  var1.roomId = var11;
               }
            }
         }

         byte[] var12 = maybeGunzip(var5.body);
         int var14 = var12 == null ? 0 : var12.length;
         var1.stage2Source = "custom_sign";
         var1.stage2Bytes = var14;
         if (var5.statusCode != 200) {
            String var8 = truncateBodyForLog(var12);
            Nebula.LOG.warn("[Nebula-Bridge] HTTP {} on custom sign {} body={}", new Object[]{var5.statusCode, sanitizeUrlForLog(var3), var8});
            var1.errorReason = "Sign HTTP " + var5.statusCode;
            return false;
         } else {
            Nebula.LOG.info("[Nebula-Bridge] TikTok Custom Sign HTTP=200 bytes={} cookies={}", var14, var1.cookieMap.keySet());
            return var14 != 0 ? this.parseStage2Payload(var12, var1) : !var1.roomId.isEmpty() && !var1.pushServer.isEmpty();
         }
      } catch (Throwable var9) {
         var1.errorReason = "Custom sign error: " + safeShortError(var9);
         Nebula.LOG.warn("[Nebula-Bridge] TikTok Custom Sign failed: {}", safeShortError(var9));
         return false;
      }
   }

   private static String buildCustomSignRequestUrl(String var0, TikTokLiveBridge.RoomDiscovery var1) {
      String var2 = var1 != null ? var1.handle : "";
      String var3 = var1 != null ? var1.roomId : "";
      String var4 = var0.replace("{unique_id}", urlEncodeQuery(var2)).replace("{username}", urlEncodeQuery(var2)).replace("{room_id}", urlEncodeQuery(var3));
      StringBuilder var5 = new StringBuilder(var4);
      if (!var4.contains("unique_id=") && !var2.isEmpty()) {
         var5.append((char)(var4.contains("?") ? '&' : '?')).append("unique_id=").append(urlEncodeQuery(var2));
      }

      if (!var4.contains("room_id=") && !var3.isEmpty()) {
         var5.append((char)(var5.indexOf("?") >= 0 ? '&' : '?')).append("room_id=").append(urlEncodeQuery(var3));
      }

      return var5.toString();
   }

   private boolean parseSignJsonResponse(String var1, TikTokLiveBridge.RoomDiscovery var2) {
      if (var1 != null && !var1.isBlank()) {
         try {
            JsonElement var3 = JsonParser.parseString(var1.trim());
            if (var3 != null && var3.isJsonObject()) {
               JsonObject var4 = var3.getAsJsonObject();
               JsonObject var5 = var4.has("data") && var4.get("data").isJsonObject() ? var4.getAsJsonObject("data") : var4;
               String var6 = firstStr(var5, "roomId", "room_id");
               if (var6.isEmpty()) {
                  var6 = firstStr(var4, "roomId", "room_id");
               }

               if (!var6.isEmpty() && var6.matches("\\d{6,}")) {
                  var2.roomId = var6;
               }

               String var7 = firstStr(var5, "cookie", "cookies");
               if (var7.isEmpty()) {
                  var7 = firstStr(var4, "cookie", "cookies");
               }

               if (!var7.isEmpty()) {
                  var2.mergeCookieHeaderString(var7);
               }

               String var8 = firstStr(var5, "response", "signedResponse", "protobuf");
               if (var8.isEmpty()) {
                  var8 = firstStr(var4, "response", "signedResponse", "protobuf");
               }

               if (!var8.isEmpty()) {
                  try {
                     byte[] var9 = maybeGunzip(Base64.getDecoder().decode(var8));
                     if (this.parseHandshakeProtobufResponse(var9, var2)) {
                        return true;
                     }
                  } catch (Throwable var16) {
                  }
               }

               String var18 = firstStr(var5, "push_server", "pushServer", "wsUrl", "ws_url", "websocketUrl");
               if (var18.isEmpty()) {
                  var18 = firstStr(var4, "push_server", "pushServer", "wsUrl", "ws_url", "websocketUrl");
               }

               if (!var18.isEmpty()) {
                  var2.pushServer = var18;
               }

               String var10 = firstStr(var5, "cursor");
               if (!var10.isEmpty()) {
                  var2.cursor = var10;
               }

               String var11 = firstStr(var5, "internal_ext", "internalExt");
               if (!var11.isEmpty()) {
                  var2.internalExt = var11;
               }

               JsonObject var12 = null;
               if (var5.has("route_params") && var5.get("route_params").isJsonObject()) {
                  var12 = var5.getAsJsonObject("route_params");
               } else if (var5.has("routeParams") && var5.get("routeParams").isJsonObject()) {
                  var12 = var5.getAsJsonObject("routeParams");
               } else if (var4.has("route_params") && var4.get("route_params").isJsonObject()) {
                  var12 = var4.getAsJsonObject("route_params");
               }

               if (var12 != null) {
                  for (String var14 : var12.keySet()) {
                     JsonElement var15 = var12.get(var14);
                     if (var15 != null && var15.isJsonPrimitive()) {
                        var2.routeParams.put(var14, var15.getAsString());
                     }
                  }
               }

               return var2.pushServer != null && !var2.pushServer.isEmpty();
            } else {
               return false;
            }
         } catch (Throwable var17) {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean parseHandshakeProtobufResponse(byte[] var1, TikTokLiveBridge.RoomDiscovery var2) {
      if (var1 != null && var1.length != 0 && var2 != null) {
         ArrayList var3 = new ArrayList();
         String var4 = "";
         String var5 = "";
         TikTokLiveBridge.TikTokProto.Reader var6 = new TikTokLiveBridge.TikTokProto.Reader(var1);

         while (var6.hasRemaining()) {
            int var7 = var6.readTag();
            if (var7 == 0) {
               break;
            }

            int var8 = var7 >>> 3;
            int var9 = var7 & 7;
            if (var8 == 1 && var9 == 2) {
               var3.add(var6.readSubReader());
            } else if (var8 == 2 && var9 == 2) {
               String var20 = var6.readString();
               if (!var20.isEmpty()) {
                  var2.cursor = var20;
               }
            } else if (var8 == 5 && var9 == 2) {
               String var19 = var6.readString();
               if (!var19.isEmpty()) {
                  var2.internalExt = var19;
               }
            } else if (var8 == 6 && var9 == 2) {
               readRouteParamEntry(var6.readBytes(), var2.routeParams);
            } else if (var8 == 7 && var9 == 2) {
               byte[] var18 = var6.readBytes();
               if (!readRouteParamEntry(var18, var2.routeParams)) {
                  String var11 = new String(var18, StandardCharsets.UTF_8).trim();
                  if (var2.pushServer.isEmpty() && looksLikePushServerString(var11)) {
                     var2.pushServer = var11;
                  }
               }
            } else if (var8 == 8 && var9 == 0) {
               long var17 = var6.readVarint();
               if (var17 > 0L) {
                  long var12 = var17 > 1000L ? var17 / 1000L : var17;
                  var2.heartbeatDurationSec = Math.max(5L, Math.min(30L, var12));
               }
            } else if (var8 == 10 && var9 == 2) {
               String var16 = var6.readString();
               if (!var16.isEmpty()) {
                  var2.pushServer = var16.trim();
               }
            } else if (var8 == 11 && var9 == 2) {
               String var15 = var6.readString();
               if (!var15.isEmpty()) {
                  var4 = var15;
               }
            } else if (var8 == 13 && var9 == 2) {
               String var10 = var6.readString();
               if (!var10.isEmpty()) {
                  var5 = var10.trim();
               }
            } else {
               var6.skipField(var9);
            }
         }

         if (var2.cursor.isEmpty() && !var4.isEmpty()) {
            var2.cursor = var4;
         }

         if (var2.pushServer.isEmpty() && !var5.isEmpty()) {
            var2.pushServer = var5;
         }

         for (int var14 = 0; var14 < var3.size(); var14++) {
            this.decodeSingleProtoMessage((TikTokLiveBridge.TikTokProto.Reader)var3.get(var14), false);
         }

         var2.isFirstFetch = false;
         return var2.pushServer != null && !var2.pushServer.isEmpty();
      } else {
         return false;
      }
   }

   private static boolean readRouteParamEntry(byte[] var0, Map<String, String> var1) {
      if (var0 != null && var0.length >= 3 && var1 != null) {
         try {
            TikTokLiveBridge.TikTokProto.Reader var2 = new TikTokLiveBridge.TikTokProto.Reader(var0);
            String var3 = null;
            String var4 = "";

            while (true) {
               if (var2.hasRemaining()) {
                  int var5 = var2.readTag();
                  if (var5 != 0) {
                     int var6 = var5 >>> 3;
                     int var7 = var5 & 7;
                     if (var6 != 1 || var7 != 2) {
                        if (var6 == 2 && var7 == 2) {
                           var4 = var2.readString();
                           continue;
                        }

                        if (var6 > 0 && var6 <= 16) {
                           var2.skipField(var7);
                           continue;
                        }

                        return false;
                     }

                     var3 = var2.readString();
                     continue;
                  }
               }

               if (var3 != null && !var3.isEmpty() && isPrintableAsciiKey(var3)) {
                  var1.put(var3, var4);
                  return true;
               }
               break;
            }
         } catch (Throwable var8) {
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isPrintableAsciiKey(String var0) {
      if (var0 != null && !var0.isEmpty() && var0.length() <= 128) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            char var2 = var0.charAt(var1);
            if (var2 < '!' || var2 > '~') {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean looksLikePushServerString(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.toLowerCase(Locale.ROOT);
         return !var1.startsWith("wss://") && !var1.startsWith("ws://") && !var1.startsWith("https://") && !var1.startsWith("http://")
            ? var0.indexOf(46) > 0 && isPrintableAsciiKey(var0)
            : true;
      } else {
         return false;
      }
   }

   List<String> buildWebSocketCandidateUrls(TikTokLiveBridge.RoomDiscovery var1) {
      ArrayList var2 = new ArrayList(2);
      if (var1 != null && var1.pushServer != null && !var1.pushServer.isEmpty()) {
         var2.add(buildWebSocketUrl(var1.pushServer, var1, false));
      }

      String[] var3 = this.wsFallbackBases;
      if (var3 != null && var3.length > 0) {
         for (String var7 : var3) {
            if (var7 != null && !var7.isBlank()) {
               String var8 = buildWebSocketUrl(var7.trim(), var1, true);
               if (!var2.contains(var8)) {
                  var2.add(var8);
               }
            }
         }
      }

      return var2;
   }

   static String buildWebSocketUrl(TikTokLiveBridge.RoomDiscovery var0) {
      return buildWebSocketUrl(var0 != null ? var0.pushServer : "", var0, false);
   }

   static String buildWebSocketUrl(String var0, TikTokLiveBridge.RoomDiscovery var1, boolean var2) {
      String var3 = normalizePushServerBase(var0);
      LinkedHashMap var4 = new LinkedHashMap();
      int var5 = var3.indexOf(63);
      String var6 = var5 >= 0 ? var3.substring(0, var5) : var3;
      if (var5 >= 0 && var5 + 1 < var3.length()) {
         String var7 = var3.substring(var5 + 1);

         for (String var11 : var7.split("&")) {
            if (!var11.isEmpty()) {
               int var12 = var11.indexOf(61);
               if (var12 > 0) {
                  var4.put(urlDecodeSafe(var11.substring(0, var12)), urlDecodeSafe(var11.substring(var12 + 1)));
               } else {
                  var4.put(urlDecodeSafe(var11), "");
               }
            }
         }
      }

      if (var1 != null) {
         if (var1.routeParams != null && !var1.routeParams.isEmpty()) {
            for (Entry var16 : var1.routeParams.entrySet()) {
               if (var16.getKey() != null && !((String)var16.getKey()).isEmpty()) {
                  var4.put((String)var16.getKey(), var16.getValue() == null ? "" : (String)var16.getValue());
               }
            }
         }

         if (var1.roomId != null && !var1.roomId.isEmpty()) {
            var4.put("room_id", var1.roomId);
         }

         if (var1.userUniqueId != null && !var1.userUniqueId.isEmpty()) {
            var4.put("user_unique_id", var1.userUniqueId);
         }

         if (var1.cursor != null && !var1.cursor.isEmpty()) {
            var4.put("cursor", var1.cursor);
         }

         if (var1.internalExt != null && !var1.internalExt.isEmpty()) {
            var4.put("internal_ext", var1.internalExt);
         }

         if (var1.imprp != null && !var1.imprp.isEmpty()) {
            var4.putIfAbsent("imprp", var1.imprp);
         }

         if (var1.wrss != null && !var1.wrss.isEmpty()) {
            var4.putIfAbsent("wrss", var1.wrss);
         }

         String var14 = var1.getCookie("msToken");
         if (!var14.isEmpty()) {
            var4.put("msToken", var14);
         }
      }

      var4.putIfAbsent("aid", "1988");
      var4.putIfAbsent("app_language", "en");
      var4.putIfAbsent("app_name", "tiktok_web");
      var4.putIfAbsent("browser_language", "en-US");
      var4.putIfAbsent("browser_name", "Mozilla");
      var4.putIfAbsent("browser_online", "true");
      var4.putIfAbsent("browser_platform", "Win32");
      var4.putIfAbsent("browser_version", "5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36");
      var4.putIfAbsent("compress", "gzip");
      var4.putIfAbsent("cookie_enabled", "true");
      var4.putIfAbsent("device_platform", "web");
      var4.putIfAbsent("did_rule", "3");
      var4.putIfAbsent("fetch_rule", "1");
      var4.putIfAbsent("identity", "audience");
      var4.putIfAbsent("live_id", "12");
      var4.putIfAbsent("resp_content_type", "protobuf");
      var4.putIfAbsent("update_version_code", "1.3.0");
      var4.putIfAbsent("version_code", "180800");
      var4.putIfAbsent("webcast_sdk_version", "1.3.0");
      StringBuilder var15 = new StringBuilder(var6);
      boolean var17 = true;

      for (Entry var19 : (Iterable<Entry>)(Iterable<?>)var4.entrySet()) {
         var15.append((char)(var17 ? '?' : '&'));
         var17 = false;
         var15.append(urlEncodeQuery((String)var19.getKey())).append('=').append(urlEncodeQuery((String)var19.getValue()));
      }

      return var15.toString();
   }

   private static String normalizePushServerBase(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      if (var1.isEmpty()) {
         return "";
      }

      if (var1.startsWith("https://")) {
         var1 = "wss://" + var1.substring("https://".length());
      } else if (var1.startsWith("http://")) {
         var1 = "ws://" + var1.substring("http://".length());
      } else if (!var1.startsWith("wss://") && !var1.startsWith("ws://")) {
         var1 = "wss://" + var1;
      }

      int var2 = var1.indexOf(63);
      String var3 = var2 >= 0 ? var1.substring(0, var2) : var1;
      String var4 = var2 >= 0 ? var1.substring(var2) : "";

      try {
         URI var5 = URI.create(var3);
         String var6 = var5.getScheme() == null ? "wss" : var5.getScheme();
         String var7 = var5.getRawAuthority();
         String var8 = var5.getRawPath();
         if (var7 != null && !var7.isEmpty()) {
            if (var8 == null
               || var8.isEmpty()
               || "/".equals(var8)
               || "/webcast/im/fetch".equals(var8)
               || "/webcast/im/fetch/".equals(var8)
               || "/webcast/im/fetch/ws".equals(var8)) {
               var8 = "/webcast/im/fetch/ws/";
            }

            return var6 + "://" + var7 + var8 + var4;
         }
      } catch (Throwable var9) {
      }

      return var3 + var4;
   }

   private void connectWebSocketCandidates(List<String> var1, TikTokLiveBridge.RoomDiscovery var2) throws Exception {
      Throwable var3 = null;

      for (int var4 = 0; var4 < var1.size() && this.running; var4++) {
         String var5 = (String)var1.get(var4);
         Nebula.LOG.info("[Nebula-Bridge] TikTok WS candidate {}/{} -> {}", new Object[]{var4 + 1, var1.size(), var5});

         try {
            boolean var6 = this.runWebSocketSession(var5, var2);
            if (var6 || !this.running) {
               return;
            }
         } catch (Throwable var7) {
            var3 = var7;
            if (!this.running) {
               return;
            }

            Nebula.LOG.warn("[Nebula-Bridge] TikTok WS candidate {} failed: {}", new Object[]{var5, safeShortError(var7)});
         }
      }

      if (var3 instanceof Exception var8) {
         throw var8;
      } else if (var3 != null) {
         throw new RuntimeException(var3);
      } else {
         throw new IOException("Koneksi WebSocket TikTok gagal");
      }
   }

   private boolean runWebSocketSession(final String var1, final TikTokLiveBridge.RoomDiscovery var2) throws Exception {
      this.status = BridgeStatus.CONNECTING;
      this.statusMessage = var2 != null ? "Menghubungkan WS @" + var2.handle + "..." : "Menghubungkan WebSocket TikTok...";
      String var3 = var2 != null ? var2.buildCookieHeader() : "";
      String var4 = var2 != null ? buildLiveReferer(var2.handle) : "https://www.tiktok.com/";
      final long var5 = var2 != null && var2.heartbeatDurationSec >= 5L && var2.heartbeatDurationSec <= 30L ? var2.heartbeatDurationSec : 10L;
      final CountDownLatch var7 = new CountDownLatch(1);
      final boolean[] var8 = new boolean[]{false};
      final ScheduledExecutorService var9 = Executors.newSingleThreadScheduledExecutor(var0 -> {
         Thread var1x = new Thread(var0, "Nebula-TikTokHB");
         var1x.setDaemon(true);
         return var1x;
      });
      java.net.http.WebSocket.Builder var10 = SHARED_WS_HTTP.newWebSocketBuilder()
         .connectTimeout(Duration.ofSeconds(10L))
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
         .header("Origin", "https://www.tiktok.com");
      if (var2 != null) {
         var10.header("Referer", var4);
      }

      if (var3 != null && !var3.isEmpty()) {
         var10.header("Cookie", var3);
      }

      CompletableFuture var11 = var10.buildAsync(
         URI.create(var1),
         new Listener() {
            private final StringBuilder textBuf = new StringBuilder();
            private final ByteArrayOutputStream binBuf = new ByteArrayOutputStream();

            @Override
            public void onOpen(WebSocket var1x) {
               var8[0] = true;
               TikTokLiveBridge.this.activeSocket = var1x;
               TikTokLiveBridge.this.status = BridgeStatus.CONNECTED;
               if (var2 != null && !var2.handle.isEmpty()) {
                  TikTokLiveBridge.this.statusMessage = "Connected @" + var2.handle + " (Room " + var2.roomId + ")";
                  Nebula.LOG.info("[Nebula-Bridge] TikTok WS Connected: @{} (roomId={})", var2.handle, var2.roomId);
               } else {
                  TikTokLiveBridge.this.statusMessage = TikTokLiveBridge.isLocalSocketTarget(var1)
                     ? "Connected (Local Bridge " + var1 + ")"
                     : "Connected (TikTok Webcast)";
                  Nebula.LOG.info("[Nebula-Bridge] TikTok WS Connected: {}", var1);
               }

               if (var2 != null) {
                  var9.scheduleAtFixedRate(() -> TikTokLiveBridge.this.sendHeartbeatFrame(var1x), var5, var5, TimeUnit.SECONDS);
               }

               var1x.request(1L);
            }

            @Override
            public CompletionStage<?> onText(WebSocket var1x, CharSequence var2x, boolean var3x) {
               this.textBuf.append(var2x);
               if (var3x) {
                  String var4x = this.textBuf.toString();
                  this.textBuf.setLength(0);
                  TikTokLiveBridge.this.handleJsonPayload(var4x);
               }

               var1x.request(1L);
               return null;
            }

            @Override
            public CompletionStage<?> onBinary(WebSocket var1x, ByteBuffer var2x, boolean var3x) {
               byte[] var4x = new byte[var2x.remaining()];
               var2x.get(var4x);
               if (this.binBuf.size() + var4x.length <= 2097152) {
                  this.binBuf.write(var4x, 0, var4x.length);
               }

               if (var3x) {
                  byte[] var5x = this.binBuf.toByteArray();
                  this.binBuf.reset();
                  TikTokLiveBridge.this.handleBinaryPushFrame(var5x, var1x, var2);
               }

               var1x.request(1L);
               return null;
            }

            @Override
            public CompletionStage<?> onClose(WebSocket var1x, int var2x, String var3x) {
               Nebula.LOG.info("[Nebula-Bridge] [TikTok] WebSocket closed ({}: {})", var2x, var3x);
               var7.countDown();
               return null;
            }

            @Override
            public void onError(WebSocket var1x, Throwable var2x) {
               if (!TikTokLiveBridge.isLocalSocketTarget(var1) || !TikTokLiveBridge.isConnectException(var2x)) {
                  Nebula.LOG
                     .warn(
                        "[Nebula-Bridge] [TikTok] WebSocket error on {}: {}",
                        new Object[]{TikTokLiveBridge.sanitizeUrlForLog(var1), TikTokLiveBridge.safeShortError(var2x)}
                     );
               }

               if (TikTokLiveBridge.this.running) {
                  TikTokLiveBridge.this.status = BridgeStatus.RECONNECTING;
                  TikTokLiveBridge.this.statusMessage = "WS error: " + TikTokLiveBridge.safeShortError(var2x);
               }

               var7.countDown();
            }
         }
      );

      WebSocket var12;
      try {
         var12 = (WebSocket)var11.get(12L, TimeUnit.SECONDS);
      } catch (Throwable var23) {
         var9.shutdownNow();
         Throwable var14 = var23.getCause() != null ? var23.getCause() : var23;
         if (var14 instanceof WebSocketHandshakeException var15 && var15.getResponse() != null) {
            Nebula.LOG
               .warn(
                  "[Nebula-Bridge] WS Handshake HTTP {} on {} body={}",
                  new Object[]{var15.getResponse().statusCode(), var1, truncateBodyForLog(String.valueOf(var15.getResponse().body()))}
               );
         }

         if (var14 instanceof Exception var25) {
            throw var25;
         }

         throw new RuntimeException(var14);
      }

      this.activeSocket = var12;

      try {
         while (this.running && var7.getCount() > 0L && !var7.await(15L, TimeUnit.SECONDS)) {
            if (var2 == null && this.running && this.activeSocket == var12) {
               var12.sendPing(ByteBuffer.wrap(new byte[]{1}));
            }
         }

         return var8[0];
      } finally {
         var9.shutdownNow();
         this.activeSocket = null;

         try {
            var12.abort();
         } catch (Throwable var22) {
         }
      }
   }

   private void sendHeartbeatFrame(WebSocket var1) {
      if (this.running && var1 != null && this.activeSocket == var1) {
         try {
            TikTokLiveBridge.TikTokProto.Writer var2 = new TikTokLiveBridge.TikTokProto.Writer();
            var2.writeString(7, "hb");
            var1.sendBinary(ByteBuffer.wrap(var2.toByteArray()), true);
         } catch (Throwable var3) {
         }
      }
   }

   private static void sendAckFrame(WebSocket var0, long var1) {
      if (var0 != null) {
         try {
            TikTokLiveBridge.TikTokProto.Writer var3 = new TikTokLiveBridge.TikTokProto.Writer();
            var3.writeVarintField(2, var1);
            var3.writeString(7, "ack");
            var0.sendBinary(ByteBuffer.wrap(var3.toByteArray()), true);
         } catch (Throwable var4) {
         }
      }
   }

   private void handleBinaryPushFrame(byte[] var1, WebSocket var2, TikTokLiveBridge.RoomDiscovery var3) {
      if (var1 != null && var1.length != 0) {
         try {
            if (var1[0] == 123 || var1[0] == 91) {
               this.handleJsonPayload(new String(var1, StandardCharsets.UTF_8));
               return;
            }

            long var4 = 0L;
            boolean var6 = false;
            byte[] var7 = null;
            TikTokLiveBridge.TikTokProto.Reader var8 = new TikTokLiveBridge.TikTokProto.Reader(var1);

            while (var8.hasRemaining()) {
               int var9 = var8.readTag();
               if (var9 == 0) {
                  break;
               }

               int var10 = var9 >>> 3;
               int var11 = var9 & 7;
               if (var10 == 2 && var11 == 0) {
                  var4 = var8.readVarint();
               } else if (var10 == 5 && var11 == 2) {
                  TikTokLiveBridge.TikTokProto.Reader var12 = var8.readSubReader();
                  String var13 = "";
                  String var14 = "";

                  while (var12.hasRemaining()) {
                     int var15 = var12.readTag();
                     if (var15 == 0) {
                        break;
                     }

                     int var16 = var15 >>> 3;
                     int var17 = var15 & 7;
                     if (var16 == 1 && var17 == 2) {
                        var13 = var12.readString();
                     } else if (var16 == 2 && var17 == 2) {
                        var14 = var12.readString();
                     } else {
                        var12.skipField(var17);
                     }
                  }

                  if ("compress_type".equalsIgnoreCase(var13) && "gzip".equalsIgnoreCase(var14)) {
                     var6 = true;
                  }
               } else if (var10 == 8 && var11 == 2) {
                  var7 = var8.readBytes();
               } else {
                  var8.skipField(var11);
               }
            }

            if (var7 == null || var7.length == 0) {
               return;
            }

            byte[] var19 = !var6 && !isGzipMagic(var7) ? maybeGunzip(var7) : gunzipForce(var7);
            if (var19 == null || var19.length == 0) {
               return;
            }

            if (var19[0] == 123 || var19[0] == 91) {
               this.handleJsonPayload(new String(var19, StandardCharsets.UTF_8));
               return;
            }

            TikTokLiveBridge.TikTokProto.Reader var20 = new TikTokLiveBridge.TikTokProto.Reader(var19);
            ArrayList var21 = new ArrayList();
            long var22 = 0L;

            while (var20.hasRemaining()) {
               int var23 = var20.readTag();
               if (var23 == 0) {
                  break;
               }

               int var25 = var23 >>> 3;
               int var26 = var23 & 7;
               if (var25 == 1 && var26 == 2) {
                  var21.add(var20.readSubReader());
               } else if (var25 == 2 && var26 == 2) {
                  String var28 = var20.readString();
                  if (var3 != null && !var28.isEmpty()) {
                     var3.cursor = var28;
                  }
               } else if (var25 == 5 && var26 == 2) {
                  String var27 = var20.readString();
                  if (var3 != null && !var27.isEmpty()) {
                     var3.internalExt = var27;
                  }
               } else if (var25 == 9 && var26 == 0) {
                  var22 = var20.readVarint();
               } else {
                  var20.skipField(var26);
               }
            }

            if (var22 == 1L && var2 != null) {
               sendAckFrame(var2, var4);
            }

            for (int var24 = 0; var24 < var21.size(); var24++) {
               this.decodeSingleProtoMessage((TikTokLiveBridge.TikTokProto.Reader)var21.get(var24), false);
            }
         } catch (Throwable var18) {
            Nebula.LOG.debug("[Nebula-Bridge] TikTok PushFrame decode error: {}", new Object[]{safeShortError(var18)});
         }
      }
   }

   private void decodeSingleProtoMessage(TikTokLiveBridge.TikTokProto.Reader var1, boolean var2) {
      if (var1 != null) {
         String var3 = "";
         byte[] var4 = null;
         long var5 = 0L;

         while (var1.hasRemaining()) {
            int var7 = var1.readTag();
            if (var7 == 0) {
               break;
            }

            int var8 = var7 >>> 3;
            int var9 = var7 & 7;
            if (var8 == 1 && var9 == 2) {
               var3 = var1.readString();
            } else if (var8 == 2 && var9 == 2) {
               var4 = var1.readBytes();
            } else if (var8 == 3 && var9 == 0) {
               var5 = var1.readVarint();
            } else {
               var1.skipField(var9);
            }
         }

         if (!var3.isEmpty() && var4 != null && var4.length != 0) {
            byte[] var10 = maybeGunzip(var4);
            this.dispatchWebcastMessageProto(var3, var10, var5, var2);
         }
      }
   }

   private void dispatchWebcastMessageProto(String var1, byte[] var2, long var3, boolean var5) {
      if (var1.endsWith("WebcastRoomUserSeqMessage")) {
         long var35 = 0L;
         long var40 = 0L;
         TikTokLiveBridge.TikTokProto.Reader var45 = new TikTokLiveBridge.TikTokProto.Reader(var2);

         while (var45.hasRemaining()) {
            int var50 = var45.readTag();
            if (var50 == 0) {
               break;
            }

            int var55 = var50 >>> 3;
            int var60 = var50 & 7;
            if (var55 == 3 && var60 == 0) {
               var35 = var45.readVarint();
            } else if (var55 == 7 && var60 == 0) {
               var40 = var45.readVarint();
            } else {
               var45.skipField(var60);
            }
         }

         long var51 = var35 > 0L ? var35 : var40;
         if (var51 > 0L) {
            this.metrics.setTikTokViewers(var51);
         }
      } else if (var1.endsWith("WebcastChatMessage")) {
         if (!var5) {
            long var34 = 0L;
            TikTokLiveBridge.UserInfo var39 = null;
            String var41 = "";
            TikTokLiveBridge.TikTokProto.Reader var44 = new TikTokLiveBridge.TikTokProto.Reader(var2);

            while (var44.hasRemaining()) {
               int var48 = var44.readTag();
               if (var48 == 0) {
                  break;
               }

               int var54 = var48 >>> 3;
               int var58 = var48 & 7;
               if (var54 == 1 && var58 == 2) {
                  var34 = readCommonMsgId(var44.readSubReader());
               } else if (var54 == 2 && var58 == 2) {
                  var39 = readUserInfo(var44.readSubReader());
               } else if (var54 == 3 && var58 == 2) {
                  var41 = var44.readString();
               } else {
                  var44.skipField(var58);
               }
            }

            if (!var41.isEmpty()) {
               long var49 = var3 > 0L ? var3 : var34;
               if (var49 <= 0L || this.markNewImKey("chat#" + var49)) {
                  String var59 = var39 != null ? var39.bestUsername() : "TikTokUser";
                  String var65 = var39 != null ? var39.bestDisplay() : "TikTokUser";
                  String var69 = var39 != null ? var39.avatarUrl : "";
                  String var76 = var49 > 0L ? "tt-pb-" + var49 : "tt-pb-" + UUID.randomUUID();
                  boolean var81 = var41.regionMatches(true, 0, "!play ", 0, 6);
                  String var85 = var81 ? "SR" : "CHAT";
                  IncomingChatMessage var91 = IncomingChatMessage.chat(var76, StreamEventBus.Platform.TIKTOK, var59, var65, var41, PlatformRoleKind.VIEWER, var85, var69);
                  Nebula.LOG.info("[Nebula-Bridge] TikTok CHAT [{}] {}: {}", new Object[]{var85, var65, var41});
                  this.enqueueHudMessage(var91);

               }
            }
         }
      } else if (var1.endsWith("WebcastGiftMessage")) {
         if (!var5) {
            long var33 = 0L;
            long var38 = 0L;
            int var43 = 1;
            boolean var47 = false;
            int var53 = 0;
            TikTokLiveBridge.UserInfo var57 = null;
            TikTokLiveBridge.GiftInfo var64 = null;
            TikTokLiveBridge.TikTokProto.Reader var68 = new TikTokLiveBridge.TikTokProto.Reader(var2);

            while (var68.hasRemaining()) {
               int var74 = var68.readTag();
               if (var74 == 0) {
                  break;
               }

               int var79 = var74 >>> 3;
               int var84 = var74 & 7;
               if (var79 == 1 && var84 == 2) {
                  var33 = readCommonMsgId(var68.readSubReader());
               } else if (var79 == 2 && var84 == 0) {
                  var38 = var68.readVarint();
               } else if (var79 == 5 && var84 == 0) {
                  int var89 = (int)var68.readVarint();
                  if (var89 > 0) {
                     var43 = var89;
                  }
               } else if (var79 == 7 && var84 == 2) {
                  var57 = readUserInfo(var68.readSubReader());
               } else if (var79 == 9 && var84 == 0) {
                  var47 = true;
                  var53 = (int)var68.readVarint();
               } else if (var79 == 15 && var84 == 2) {
                  var64 = readGiftInfo(var68.readSubReader());
               } else {
                  var68.skipField(var84);
               }
            }

            int var75 = var64 != null ? var64.type : 0;
            long var80 = var64 != null ? var64.diamondCount : 0L;
            String var90 = var64 != null && !var64.name.isEmpty() ? var64.name : (var38 > 0L ? "Gift #" + var38 : "Gift");
            if (var75 != 1 || !var47 || var53 != 0) {
               long var95 = var3 > 0L ? var3 : var33;
               if (var95 <= 0L || this.markNewImKey("gift#" + var95 + "#" + var43 + "#" + var53)) {
                  String var100 = var57 != null ? var57.bestDisplay("Gifter") : "Gifter";
                  String var101 = var57 != null ? var57.bestUsername("Gifter") : "Gifter";
                  String var102 = var57 != null ? var57.avatarUrl : "";
                  long var103 = var80 * var43;
                  if (var103 > 0L) {
                     this.metrics.addGiftCoins(var103);
                  }

                  String var104 = var95 > 0L ? "tt-gift-" + var95 + "-" + var43 : "tt-gift-" + UUID.randomUUID();
                  String var105 = var103 > 0L ? var103 + " Koin" : var43 + "x " + var90;
                  String var106 = "Mengirim " + var43 + "x " + var90 + (var103 > 0L ? " (" + var103 + " koin)" : "");
                  Nebula.LOG.info("[Nebula-Bridge] TikTok GIFT {}: {} x{} ({} koin)", new Object[]{var100, var90, var43, var103});
                  this
                     .publishAlert(
                        new StreamAlertEvent(
                           var104,
                           StreamAlertEvent.AlertKind.TIKTOK_GIFT,
                           StreamEventBus.Platform.TIKTOK,
                           var100,
                           var105,
                           var103,
                           "COINS",
                           var90,
                           var43,
                           var106,
                           System.currentTimeMillis()
                        )
                     );
                  this.enqueueHudMessage(
                     new IncomingChatMessage(
                        "chat-" + var104,
                        StreamEventBus.Platform.TIKTOK,
                        var101,
                        var100,
                        var106,
                        var106,
                        PlatformRoleKind.DONOR,
                        "GIFT",
                        System.currentTimeMillis(),
                        var105,
                        var103,
                        "COINS",
                        var102
                     )
                  );
               }
            }
         }
      } else if (var1.endsWith("WebcastLikeMessage")) {
         long var32 = 0L;
         long var37 = 1L;
         long var42 = 0L;
         TikTokLiveBridge.UserInfo var52 = null;
         TikTokLiveBridge.TikTokProto.Reader var56 = new TikTokLiveBridge.TikTokProto.Reader(var2);

         while (var56.hasRemaining()) {
            int var62 = var56.readTag();
            if (var62 == 0) {
               break;
            }

            int var67 = var62 >>> 3;
            int var72 = var62 & 7;
            if (var67 == 1 && var72 == 2) {
               var32 = readCommonMsgId(var56.readSubReader());
            } else if (var67 == 2 && var72 == 0) {
               long var77 = var56.readVarint();
               if (var77 > 0L) {
                  var37 = var77;
               }
            } else if (var67 == 3 && var72 == 0) {
               var42 = var56.readVarint();
            } else if ((var67 == 5 || var67 == 7 && var52 == null) && var72 == 2) {
               var52 = readUserInfo(var56.readSubReader());
            } else {
               var56.skipField(var72);
            }
         }

         long var63 = var3 > 0L ? var3 : var32;
         boolean var73 = !var5 && (var63 <= 0L || this.markNewImKey("like#" + var63));
         if (var42 > 0L && var42 > this.metrics.tiktokLikeCount()) {
            this.metrics.setTikTokTotalLikes(var42);
         } else if (var73) {
            this.metrics.addTikTokLikeDelta(var37);
         }

         if (var73) {
            NebulaConfig var78 = ConfigManager.get();
            if (var78 == null || var78.streamLikeNoticeEnabled) {
               String var83 = var52 != null ? var52.bestDisplay("Penonton") : "Penonton";
               String var88 = var52 != null ? var52.bestUsername("Penonton") : "Penonton";
               String var94 = var52 != null ? var52.avatarUrl : "";
               String var98 = var63 > 0L ? "tt-like-" + var63 : "tt-like-" + UUID.randomUUID();
               int var99 = (int)Math.max(1L, Math.min(10000L, var37));
               this.publishFollow(StreamFollowEvent.like(var98, StreamEventBus.Platform.TIKTOK, var88, var83, var99, System.currentTimeMillis(), var94));
            }
         }
      } else if (var1.endsWith("WebcastMemberMessage")) {
         long var31 = 0L;
         TikTokLiveBridge.UserInfo var36 = null;
         long var9 = 0L;
         boolean var46 = false;
         long var12 = 0L;
         TikTokLiveBridge.TikTokProto.Reader var61 = new TikTokLiveBridge.TikTokProto.Reader(var2);

         while (var61.hasRemaining()) {
            int var15 = var61.readTag();
            if (var15 == 0) {
               break;
            }

            int var70 = var15 >>> 3;
            int var17 = var15 & 7;
            if (var70 == 1 && var17 == 2) {
               var31 = readCommonMsgId(var61.readSubReader());
            } else if (var70 == 2 && var17 == 2) {
               var36 = readUserInfo(var61.readSubReader());
            } else if (var70 == 3 && var17 == 0) {
               var9 = var61.readVarint();
            } else if (var70 == 10 && var17 == 0) {
               var46 = true;
               var12 = var61.readVarint();
            } else {
               var61.skipField(var17);
            }
         }

         if (var9 > 0L) {
            this.metrics.setTikTokViewers(var9);
         }

         if (!var5) {
            NebulaConfig var66 = ConfigManager.get();
            if (var66 == null || var66.streamJoinNotify) {
               if (!var46 || var12 == 1L || var12 == 7L) {
                  long var71 = var3 > 0L ? var3 : var31;
                  if (var71 <= 0L || this.markNewImKey("join#" + var71)) {
                     String var82 = var36 != null ? var36.bestUsername("Penonton") : "Penonton";
                     String var87 = var36 != null ? var36.bestDisplay("Penonton") : "Penonton";
                     String var93 = var36 != null ? var36.avatarUrl : "";
                     String var97 = var71 > 0L ? "tt-join-" + var71 : "tt-join-" + UUID.randomUUID();
                     this.enqueueHudMessage(
                        IncomingChatMessage.chat(var97, StreamEventBus.Platform.TIKTOK, var82, var87, "Bergabung ke live", PlatformRoleKind.VIEWER, "JOIN", var93)
                     );
                  }
               }
            }
         }
      } else {
         if (var1.endsWith("WebcastSocialMessage") || var1.equals("SocialMessage") || var1.endsWith("FollowMessage")) {
            if (var5) {
               return;
            }

            TikTokLiveBridge.CommonInfo var6 = null;
            TikTokLiveBridge.UserInfo var7 = null;
            long var8 = 0L;
            boolean var10 = false;
            long var11 = 0L;
            String var13 = "";
            long var14 = 0L;
            long var16 = 0L;
            TikTokLiveBridge.TikTokProto.Reader var18 = new TikTokLiveBridge.TikTokProto.Reader(var2);

            while (var18.hasRemaining()) {
               int var19 = var18.readTag();
               if (var19 == 0) {
                  break;
               }

               int var20 = var19 >>> 3;
               int var21 = var19 & 7;
               if (var20 == 1 && var21 == 2) {
                  var6 = readCommonInfo(var18.readSubReader());
               } else if (var20 == 2 && var21 == 2) {
                  var7 = readUserInfo(var18.readSubReader());
               } else if (var20 == 3 && var21 == 0) {
                  var8 = var18.readVarint();
               } else if (var20 == 4 && var21 == 0) {
                  var10 = true;
                  var11 = var18.readVarint();
               } else if (var20 == 5 && var21 == 2) {
                  var13 = var18.readString();
               } else if (var20 == 6 && var21 == 0) {
                  var14 = var18.readVarint();
               } else if (var20 == 8 && var21 == 0) {
                  var16 = var18.readVarint();
               } else {
                  var18.skipField(var21);
               }
            }

            String var86 = var6 != null ? var6.displayTextKey.toLowerCase(Locale.ROOT) : "";
            String var92 = var6 != null ? var6.describe.toLowerCase(Locale.ROOT) : "";
            String var96 = var6 != null ? var6.displayTextPattern.toLowerCase(Locale.ROOT) : "";
            boolean var22 = var1.endsWith("FollowMessage")
               || var86.contains("follow") && !var86.contains("share")
               || var92.contains("follow") && !var92.contains("share")
               || var96.contains("follow") && !var96.contains("share")
               || var14 > 0L;
            boolean var23 = var86.contains("share") || var92.contains("share") || var8 > 0L || !var13.isEmpty() || var16 > 0L || var11 == 3L;
            boolean var24 = var22 || !var23 && (!var10 || var11 == 1L || var11 == 0L);
            if (!var24) {
               Nebula.LOG
                  .debug("[Nebula-Bridge] TikTok SOCIAL skipped (not follow): action={} shareType={} key='{}'", new Object[]{var11, var8, var86});
               return;
            }

            long var25 = var3 > 0L ? var3 : (var6 != null ? var6.msgId : 0L);
            if (var25 > 0L && !this.markNewImKey("follow#" + var25)) {
               return;
            }

            String var27 = var7 != null ? var7.bestUsername("Penonton") : "Penonton";
            String var28 = var7 != null ? var7.bestDisplay("Penonton") : "Penonton";
            String var29 = var7 != null ? var7.avatarUrl : "";
            String var30 = var25 > 0L ? "tt-follow-" + var25 : "tt-follow-" + UUID.randomUUID();
            Nebula.LOG.info("[Nebula-Bridge] TikTok FOLLOW: {} (@{}) [action={}, key='{}']", new Object[]{var28, var27, var11, var86});
            this.publishFollow(new StreamFollowEvent(var30, StreamEventBus.Platform.TIKTOK, var27, var28, System.currentTimeMillis(), var29));
         }
      }
   }

   private void enqueueHudMessage(IncomingChatMessage message) {
      if (message == null) return;
      StreamRuntime.get().publish(new StreamEventBus.Event(StreamEventBus.Platform.TIKTOK,
            StreamEventBus.Kind.CHAT, message.id(), message.user(), message.text(), "",
            message.time(), message.role(), message.display(), message.avatar()));
   }

   private static long readCommonMsgId(TikTokLiveBridge.TikTokProto.Reader var0) {
      long var1 = 0L;
      long var3 = 0L;

      while (var0.hasRemaining()) {
         int var5 = var0.readTag();
         if (var5 == 0) {
            break;
         }

         int var6 = var5 >>> 3;
         int var7 = var5 & 7;
         if (var6 == 2 && var7 == 0) {
            var1 = var0.readVarint();
         } else if (var6 == 4 && var7 == 0) {
            var3 = var0.readVarint();
         } else {
            var0.skipField(var7);
         }
      }

      return var1 > 0L ? var1 : var3;
   }

   private static TikTokLiveBridge.CommonInfo readCommonInfo(TikTokLiveBridge.TikTokProto.Reader var0) {
      TikTokLiveBridge.CommonInfo var1 = new TikTokLiveBridge.CommonInfo();

      while (var0.hasRemaining()) {
         int var2 = var0.readTag();
         if (var2 == 0) {
            break;
         }

         int var3 = var2 >>> 3;
         int var4 = var2 & 7;
         if (var3 == 2 && var4 == 0) {
            var1.msgId = var0.readVarint();
         } else if (var3 == 7 && var4 == 2) {
            var1.describe = var0.readString();
         } else if (var3 == 8 && var4 == 2) {
            TikTokLiveBridge.TikTokProto.Reader var5 = var0.readSubReader();

            while (var5.hasRemaining()) {
               int var6 = var5.readTag();
               if (var6 == 0) {
                  break;
               }

               int var7 = var6 >>> 3;
               int var8 = var6 & 7;
               if (var7 == 1 && var8 == 2) {
                  var1.displayTextKey = var5.readString();
               } else if (var7 == 2 && var8 == 2) {
                  var1.displayTextPattern = var5.readString();
               } else {
                  var5.skipField(var8);
               }
            }
         } else {
            var0.skipField(var4);
         }
      }

      return var1;
   }

   private static TikTokLiveBridge.UserInfo readUserInfo(TikTokLiveBridge.TikTokProto.Reader var0) {
      TikTokLiveBridge.UserInfo var1 = new TikTokLiveBridge.UserInfo();

      while (var0.hasRemaining()) {
         int var2 = var0.readTag();
         if (var2 == 0) {
            break;
         }

         int var3 = var2 >>> 3;
         int var4 = var2 & 7;
         if (var3 == 1 && var4 == 0) {
            var1.id = var0.readVarint();
         } else if (var3 == 3 && var4 == 2) {
            var1.nickname = var0.readString();
         } else if (var3 == 9 && var4 == 2) {
            String var5 = readProtoImageUrl(var0.readSubReader());
            if (!var5.isEmpty() && var1.avatarUrl.isEmpty()) {
               var1.avatarUrl = var5;
            }
         } else if (var3 == 38 && var4 == 2) {
            var1.displayId = var0.readString();
         } else {
            var0.skipField(var4);
         }
      }

      return var1;
   }

   private static String readProtoImageUrl(TikTokLiveBridge.TikTokProto.Reader var0) {
      String var1 = "";

      while (var0.hasRemaining()) {
         int var2 = var0.readTag();
         if (var2 == 0) {
            break;
         }

         int var3 = var2 >>> 3;
         int var4 = var2 & 7;
         if (var3 == 1 && var4 == 2) {
            String var5 = var0.readString();
            if (var1.isEmpty() && var5 != null && (var5.startsWith("http://") || var5.startsWith("https://"))) {
               var1 = var5.trim();
            }
         } else {
            var0.skipField(var4);
         }
      }

      return var1;
   }

   private static TikTokLiveBridge.GiftInfo readGiftInfo(TikTokLiveBridge.TikTokProto.Reader var0) {
      TikTokLiveBridge.GiftInfo var1 = new TikTokLiveBridge.GiftInfo();
      String var2 = "";

      while (var0.hasRemaining()) {
         int var3 = var0.readTag();
         if (var3 == 0) {
            break;
         }

         int var4 = var3 >>> 3;
         int var5 = var3 & 7;
         if (var4 == 16 && var5 == 2) {
            var1.name = var0.readString();
         } else if (var4 == 1 && var5 == 2) {
            var2 = var0.readString();
         } else if (var4 == 5 && var5 == 0) {
            var1.type = (int)var0.readVarint();
         } else if (var4 == 12 && var5 == 0) {
            var1.diamondCount = Math.max(0L, var0.readVarint());
         } else {
            var0.skipField(var5);
         }
      }

      if (var1.name.isEmpty()) {
         var1.name = var2;
      }

      return var1;
   }

   private void runLocalPostBridgeReceiver(String var1) throws Exception {
      URI var2 = URI.create(var1);
      int var3 = var2.getPort() > 0 ? var2.getPort() : 8765;
      String var4 = var2.getPath() != null && !var2.getPath().isEmpty() && !"/".equals(var2.getPath()) ? var2.getPath() : "/tiktok-bridge";
      this.status = BridgeStatus.CONNECTING;
      this.statusMessage = "Membuka Local Bridge :" + var3 + var4 + "...";

      try (ServerSocket var5 = new ServerSocket()) {
         var5.setReuseAddress(true);
         var5.bind(new InetSocketAddress(var3));
         this.activeLocalServer = var5;
         this.status = BridgeStatus.CONNECTED;
         this.statusMessage = "Connected (POST http://127.0.0.1:" + var3 + var4 + ")";
         Nebula.LOG.info("[Nebula-Bridge] [TikTok] Local Bridge POST JSON active at http://127.0.0.1:{}{}", var3, var4);

         while (this.running && !var5.isClosed()) {
            Socket var6 = var5.accept();
            if (!this.running) {
               try {
                  var6.close();
               } catch (IOException var14) {
               }
               break;
            }

            SHARED_HTTP_POOL.execute(() -> this.handleLocalPostClient(var6, var4));
         }
      } finally {
         this.activeLocalServer = null;
      }
   }

   private void handleLocalPostClient(Socket var1, String var2) {
      try (Socket var3 = var1) {
         var3.setSoTimeout(5000);
         InputStream var4 = var3.getInputStream();
         ByteArrayOutputStream var5 = new ByteArrayOutputStream(1024);
         int var6 = 0;
         int var7 = 0;
         int var8 = 0;

         int var9;
         while ((var9 = var4.read()) >= 0) {
            var5.write(var9);
            if (var5.size() > 16384 || var6 == 13 && var7 == 10 && var8 == 13 && var9 == 10) {
               break;
            }

            var6 = var7;
            var7 = var8;
            var8 = var9;
         }

         String var10 = var5.toString(StandardCharsets.ISO_8859_1);
         String[] var11 = var10.split("\r\n");
         if (var11.length != 0 && !var11[0].isEmpty()) {
            String[] var12 = var11[0].split(" ");
            String var13 = var12.length > 0 ? var12[0].toUpperCase(Locale.ROOT) : "GET";
            String var14 = var12.length > 1 ? var12[1] : "/";
            int var15 = var14.indexOf(63);
            if (var15 >= 0) {
               var14 = var14.substring(0, var15);
            }

            int var16 = 0;

            for (int var17 = 1; var17 < var11.length; var17++) {
               int var18 = var11[var17].indexOf(58);
               if (var18 > 0 && var11[var17].substring(0, var18).trim().equalsIgnoreCase("content-length")) {
                  try {
                     var16 = Math.min(1048576, Math.max(0, Integer.parseInt(var11[var17].substring(var18 + 1).trim())));
                  } catch (NumberFormatException var25) {
                  }
               }
            }

            byte[] var28 = new byte[var16];
            int var29 = 0;

            while (var29 < var16) {
               int var19 = var4.read(var28, var29, var16 - var29);
               if (var19 < 0) {
                  break;
               }

               var29 += var19;
            }

            String var30 = new String(var28, 0, var29, StandardCharsets.UTF_8).trim();
            if ("POST".equals(var13) && !var30.isEmpty() && (var14.equals(var2) || var14.equals("/tiktok-bridge") || var14.equals("/"))) {
               JsonElement var20 = JsonParser.parseString(var30);
               if (var20 != null && var20.isJsonArray()) {
                  for (JsonElement var34 : var20.getAsJsonArray()) {
                     this.handleJsonPayload(var34.toString());
                  }
               } else if (var20 != null && var20.isJsonObject()) {
                  JsonObject var21 = var20.getAsJsonObject();
                  if (var21.has("events") && var21.get("events").isJsonArray()) {
                     for (JsonElement var23 : var21.getAsJsonArray("events")) {
                        this.handleJsonPayload(var23.toString());
                     }
                  } else {
                     this.handleJsonPayload(var30);
                  }
               }
            }

            byte[] var31 = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            OutputStream var33 = var3.getOutputStream();
            String var35 = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: " + var31.length + "\r\nConnection: close\r\n\r\n";
            var33.write(var35.getBytes(StandardCharsets.US_ASCII));
            var33.write(var31);
            var33.flush();
         }
      } catch (Throwable var27) {
      }
   }

   private void runLocalHttpPoll(String var1) throws Exception {
      String var2 = trimTrailingSlash(var1);
      String var3 = !var2.endsWith("/events") && !var2.endsWith("/poll") ? var2 + "/events" : var2;
      this.status = BridgeStatus.CONNECTING;
      this.statusMessage = "Connecting... (" + var3 + ")";
      boolean var4 = false;

      while (this.running) {
         HttpRequest var5 = HttpRequest.newBuilder(URI.create(var3))
            .timeout(Duration.ofSeconds(4L))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
            .header("Accept", "*/*")
            .GET()
            .build();
         HttpResponse var6 = this.http.send(var5, BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (var6.statusCode() >= 200 && var6.statusCode() < 300) {
            if (!var4) {
               var4 = true;
               this.status = BridgeStatus.CONNECTED;
               this.statusMessage = "Connected (HTTP Bridge " + var2 + ")";
               Nebula.LOG.info("[Nebula-Bridge] [TikTok] Connected to local HTTP bridge {}", var3);
            }

            if (var6.body() != null && !((String)var6.body()).isEmpty()) {
               JsonElement var7 = JsonParser.parseString((String)var6.body());
               if (var7 != null && var7.isJsonArray()) {
                  for (JsonElement var12 : var7.getAsJsonArray()) {
                     this.handleJsonPayload(var12.toString());
                  }
               } else if (var7 != null && var7.isJsonObject()) {
                  JsonObject var8 = var7.getAsJsonObject();
                  if (var8.has("events") && var8.get("events").isJsonArray()) {
                     for (JsonElement var10 : var8.getAsJsonArray("events")) {
                        this.handleJsonPayload(var10.toString());
                     }
                  } else {
                     this.handleJsonPayload((String)var6.body());
                  }
               }
            }
         } else {
            Nebula.LOG.warn("[Nebula-Bridge] HTTP {} on {} body={}", new Object[]{var6.statusCode(), var3, truncateBodyForLog((String)var6.body())});
            this.status = BridgeStatus.ERROR;
            this.statusMessage = "HTTP " + var6.statusCode() + " dari local bridge";
         }

         Thread.sleep(600L);
      }
   }

   public void handleJsonPayload(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         try {
            JsonElement var2 = JsonParser.parseString(var1);
            if (var2 == null || !var2.isJsonObject()) {
               return;
            }

            JsonObject var3 = var2.getAsJsonObject();
            String var4 = firstStr(var3, "event", "type", "action", "kind", "method").toLowerCase(Locale.ROOT);
            JsonObject var5 = var3.has("data") && var3.get("data").isJsonObject() ? var3.getAsJsonObject("data") : var3;
            if (var4.isEmpty()) {
               String var6 = firstStr(var5, "displayType", "label", "actionType", "subType").toLowerCase(Locale.ROOT);
               if (var5.has("giftName") || var5.has("giftId") || var5.has("diamondCount")) {
                  var4 = "gift";
               } else if (var5.has("comment") || var5.has("message") || var5.has("text")) {
                  var4 = "chat";
               } else if (var5.has("likeCount") || var5.has("totalLikeCount")) {
                  var4 = "like";
               } else if (var6.contains("follow") || var5.has("followRole")) {
                  var4 = "follow";
               } else if (var5.has("viewerCount")) {
                  var4 = "roomUser";
               }
            }

            switch (var4) {
               case "chat":
               case "comment":
                  String var26 = firstStr(var5, "uniqueId", "username", "nickname", "sender", "user");
                  String var29 = firstStr(var5, "nickname", "displayName", "uniqueId", "username");
                  String var34 = firstStr(var5, "comment", "message", "text", "content");
                  String var38 = extractJsonAvatarUrl(var5);
                  String var42 = firstStr(var5, "msgId", "id");
                  if (var42.isEmpty()) {
                     var42 = "tt-" + UUID.randomUUID();
                  }

                  PlatformRoleKind var46 = resolveTikTokRole(var5);
                  if (!var34.isEmpty()) {
                     boolean var49 = var34.regionMatches(true, 0, "!play ", 0, 6);
                     String var52 = var49 ? "SR" : (var46 != PlatformRoleKind.VIEWER && !var46.badgeText.isEmpty() ? var46.badgeText : "CHAT");
                     IncomingChatMessage var54 = IncomingChatMessage.chat(var42, StreamEventBus.Platform.TIKTOK, var26, var29, var34, var46, var52, var38);
                     this.enqueueHudMessage(var54);

                  }

                  this.updateOptionalCounts(var5);
                  break;
               case "gift":
                  String var25 = firstStr(var5, "nickname", "uniqueId", "username", "sender");
                  if (var25.isEmpty()) {
                     var25 = "Gifter";
                  }

                  String var28 = extractJsonAvatarUrl(var5);
                  String var33 = firstStr(var5, "giftName", "gift_name", "name");
                  if (var33.isEmpty()) {
                     var33 = "Gift";
                  }

                  int var37 = (int)Math.max(1L, firstLong(var5, "repeatCount", "repeat_count", "count"));
                  boolean var41 = !var5.has("repeatEnd") || var5.get("repeatEnd").getAsBoolean();
                  int var45 = (int)firstLong(var5, "giftType");
                  if (var45 != 1 || var41) {
                     long var48 = Math.max(0L, firstLong(var5, "diamondCount", "coins", "diamond_count", "value"));
                     long var53 = var48 * var37;


                     String var56 = firstStr(var5, "msgId", "id");
                     if (var56.isEmpty()) {
                        var56 = "tt-gift-" + UUID.randomUUID();
                     }

                     String var19 = var53 > 0L ? var53 + " Koin" : var37 + "x " + var33;
                     String var20 = "Mengirim " + var37 + "x " + var33 + (var53 > 0L ? " (" + var53 + " koin)" : "");
                     this
                        .publishAlert(
                           new StreamAlertEvent(
                              var56,
                              StreamAlertEvent.AlertKind.TIKTOK_GIFT,
                              StreamEventBus.Platform.TIKTOK,
                              var25,
                              var19,
                              var53,
                              "COINS",
                              var33,
                              var37,
                              var20,
                              System.currentTimeMillis()
                           )
                        );
                     this.enqueueHudMessage(
                        new IncomingChatMessage(
                           "chat-" + var56,
                           StreamEventBus.Platform.TIKTOK,
                           var25,
                           var25,
                           var20,
                           var20,
                           PlatformRoleKind.DONOR,
                           "GIFT",
                           System.currentTimeMillis(),
                           var19,
                           var53,
                           "COINS",
                           var28
                        )
                     );
                  }
                  break;
               case "like":
                  long var24 = firstLong(var5, "totalLikeCount", "total_likes");
                  long var32 = firstLong(var5, "likeCount", "likes", "count");
                  if (var24 > 0L) {
                     this.metrics.setTikTokTotalLikes(var24);
                  } else if (var32 > 0L) {
                     this.metrics.addTikTokLikeDelta(var32);
                  }

                  NebulaConfig var40 = ConfigManager.get();
                  if (var40 == null || var40.streamLikeNoticeEnabled) {
                     String var44 = firstStr(var5, "uniqueId", "username", "nickname", "sender", "user");
                     String var47 = firstStr(var5, "nickname", "displayName", "uniqueId", "username", "sender");
                     if (!var44.isEmpty() || !var47.isEmpty() || var32 > 0L) {
                        if (var44.isEmpty()) {
                           var44 = var47.isEmpty() ? "Penonton" : var47;
                        }

                        if (var47.isEmpty()) {
                           var47 = var44;
                        }

                        String var51 = firstStr(var5, "msgId", "id");
                        String var16 = var51.isEmpty() ? "tt-like-" + UUID.randomUUID() : "tt-like-" + var51;
                        if (var51.isEmpty() || this.markNewImKey("like-json#" + var16)) {
                           int var55 = (int)Math.max(1L, Math.min(10000L, var32 > 0L ? var32 : 1L));
                           String var18 = extractJsonAvatarUrl(var5);
                           this
                              .publishFollow(StreamFollowEvent.like(var16, StreamEventBus.Platform.TIKTOK, var44, var47, var55, System.currentTimeMillis(), var18));
                        }
                     }
                  }
                  break;
               case "roomuser":
               case "viewer":
               case "stats":
                  this.updateOptionalCounts(var5);
                  break;
               case "subscribe":
               case "sub":
                  String var23 = firstStr(var5, "nickname", "uniqueId", "username");
                  String var27 = extractJsonAvatarUrl(var5);
                  String var31 = "Berlangganan TikTok Live!";
                  this
                     .publishAlert(
                        new StreamAlertEvent(
                           "tt-sub-" + UUID.randomUUID(),
                           StreamAlertEvent.AlertKind.MEMBERSHIP,
                           StreamEventBus.Platform.TIKTOK,
                           var23,
                           "Sub",
                           0.0,
                           "",
                           "Subscribe",
                           1,
                           var31,
                           System.currentTimeMillis()
                        )
                     );
                  this.enqueueHudMessage(
                     IncomingChatMessage.chat("tt-sub-" + UUID.randomUUID(), StreamEventBus.Platform.TIKTOK, var23, var23, var31, PlatformRoleKind.SUB, "SUB", var27)
                  );
                  break;
               case "follow":
               case "follower":
               case "new_follower":
               case "new_follow":
               case "social":
               case "socialmessage":
               case "webcastsocialmessage":
               case "webcast_social_message":
                  boolean var8 = "follow".equals(var4) || "follower".equals(var4) || "new_follower".equals(var4) || "new_follow".equals(var4);
                  boolean var9 = var8;
                  if (!var9) {
                     String var10 = firstStr(var5, "displayType", "label", "actionType", "action", "type", "subType").toLowerCase(Locale.ROOT);
                     if (var10.isEmpty() && var5.has("common") && var5.get("common").isJsonObject()) {
                        JsonObject var11 = var5.getAsJsonObject("common");
                        var10 = firstStr(var11, "describe").toLowerCase(Locale.ROOT);
                        if (var11.has("displayText") && var11.get("displayText").isJsonObject()) {
                           String var12 = firstStr(var11.getAsJsonObject("displayText"), "key", "defaultPattern").toLowerCase(Locale.ROOT);
                           if (!var12.isEmpty()) {
                              var10 = var12;
                           }
                        }
                     }

                     long var35 = firstLong(var5, "action");
                     long var13 = firstLong(var5, "shareType", "share_type");
                     long var15 = firstLong(var5, "followCount", "follow_count");
                     boolean var17 = var10.contains("share") || var13 > 0L || var35 == 3L;
                     var9 = var15 > 0L
                        || var10.contains("follow") && !var10.contains("share")
                        || !var17 && (var35 == 1L || !var5.has("action") && !var5.has("shareType"));
                  }

                  if (var9) {
                     JsonObject var30 = var5.has("user") && var5.get("user").isJsonObject() ? var5.getAsJsonObject("user") : var5;
                     String var36 = firstStr(var5, "uniqueId", "username", "displayId", "nickname");
                     if (var36.isEmpty() && var30 != var5) {
                        var36 = firstStr(var30, "uniqueId", "username", "displayId", "nickname");
                     }

                     String var39 = firstStr(var5, "nickname", "displayName", "uniqueId", "username");
                     if (var39.isEmpty() && var30 != var5) {
                        var39 = firstStr(var30, "nickname", "displayName", "uniqueId", "username");
                     }

                     if (var36.isEmpty()) {
                        var36 = var39.isEmpty() ? "Penonton" : var39;
                     }

                     if (var39.isEmpty()) {
                        var39 = var36;
                     }

                     String var43 = firstStr(var5, "msgId", "id");
                     String var14 = var43.isEmpty() ? "tt-follow-" + UUID.randomUUID() : "tt-follow-" + var43;
                     if (var43.isEmpty() || this.markNewImKey("follow-json#" + var14)) {
                        String var50 = extractJsonAvatarUrl(var5);
                        Nebula.LOG.info("[Nebula-Bridge] TikTok FOLLOW (JSON): {} (@{})", var39, var36);
                        this.publishFollow(new StreamFollowEvent(var14, StreamEventBus.Platform.TIKTOK, var36, var39, System.currentTimeMillis(), var50));
                     }
                  }
                  break;
               default:
                  this.updateOptionalCounts(var5);
            }
         } catch (Throwable var21) {
            Nebula.LOG.warn("[TikTokLiveBridge] JSON parse error: {}", safeShortError(var21));
         }
      }
   }

   private void updateOptionalCounts(JsonObject var1) {
      long var2 = firstLong(var1, "viewerCount", "viewer_count", "viewers");
      if (var2 > 0L) {
         this.metrics.setTikTokViewers(var2);
      }

      long var4 = firstLong(var1, "totalLikeCount", "total_likes");
      if (var4 > 0L) {
         this.metrics.setTikTokTotalLikes(var4);
      }
   }

   private void queryPublicApiLiveRoom(String var1, TikTokLiveBridge.RoomDiscovery var2) {
      try {
         String var3 = this.tiktokBaseUrl + "/api-live/user/room/?aid=1988&sourceType=54&uniqueId=" + urlEncodeQuery(var1);
         TikTokLiveBridge.HttpStringResult var4 = this.sendDirectGetString(
            var3, buildLiveReferer(var1), "https://www.tiktok.com", "*/*", "gzip", Duration.ofSeconds(10L), var2
         );
         Nebula.LOG.info("[Nebula-Bridge] [TikTok] GET {} -> HTTP {} (cookies={})", new Object[]{var3, var4.statusCode, var2.cookieMap.keySet()});
         if (var4.statusCode != 200) {
            Nebula.LOG.warn("[Nebula-Bridge] HTTP {} on {} body={}", new Object[]{var4.statusCode, var3, truncateBodyForLog(var4.body)});
            return;
         }

         if (var4.body != null && !var4.body.isEmpty()) {
            JsonElement var5 = JsonParser.parseString(var4.body);
            this.scanJsonForRoomMeta(var5, var2);
         }
      } catch (Throwable var6) {
      }
   }

   private void extractFromEmbeddedJson(String var1, Pattern var2, TikTokLiveBridge.RoomDiscovery var3) {
      if (var1 != null && !var1.isEmpty()) {
         Matcher var4 = var2.matcher(var1);
         if (var4.find()) {
            String var5 = var4.group(1);
            if (var5 != null && !var5.isEmpty()) {
               try {
                  JsonElement var6 = JsonParser.parseString(var5.trim());
                  this.scanJsonForRoomMeta(var6, var3);
               } catch (Throwable var7) {
               }
            }
         }
      }
   }

   private void scanJsonForRoomMeta(JsonElement var1, TikTokLiveBridge.RoomDiscovery var2) {
      if (var1 != null && !var1.isJsonNull()) {
         if (var1.isJsonArray()) {
            for (JsonElement var19 : var1.getAsJsonArray()) {
               this.scanJsonForRoomMeta(var19, var2);
            }
         } else if (var1.isJsonObject()) {
            JsonObject var3 = var1.getAsJsonObject();
            if (var2.roomId.isEmpty()) {
               String var4 = firstStr(var3, "roomId", "room_id");
               if (var4.matches("\\d{6,}")) {
                  var2.roomId = var4;
               }
            }

            if (var2.pushServer.isEmpty()) {
               String var9 = firstStr(var3, "wsUrl", "ws_url", "pushServer", "push_server", "websocketUrl");
               if (var9.startsWith("ws://") || var9.startsWith("wss://")) {
                  var2.pushServer = cleanEscapedUrl(var9);
               }
            }

            if (var2.cursor.isEmpty()) {
               String var10 = firstStr(var3, "cursor");
               if (!var10.isEmpty()) {
                  var2.cursor = var10;
               }
            }

            if (var2.internalExt.isEmpty()) {
               String var11 = firstStr(var3, "internalExt", "internal_ext");
               if (!var11.isEmpty()) {
                  var2.internalExt = var11;
               }
            }

            if (var2.imprp.isEmpty()) {
               String var12 = firstStr(var3, "imprp");
               if (!var12.isEmpty()) {
                  var2.imprp = var12;
               }
            }

            if (var2.wrss.isEmpty()) {
               String var13 = firstStr(var3, "wrss");
               if (!var13.isEmpty()) {
                  var2.wrss = var13;
               }
            }

            if (var3.has("liveRoom") && var3.get("liveRoom").isJsonObject()) {
               JsonObject var14 = var3.getAsJsonObject("liveRoom");
               int var5 = (int)firstLong(var14, "status");
               if (var5 > 0) {
                  var2.liveStatus = var5;
               }

               if (var14.has("liveRoomStats") && var14.get("liveRoomStats").isJsonObject()) {
                  long var6 = firstLong(var14.getAsJsonObject("liveRoomStats"), "userCount", "viewerCount");
                  if (var6 > 0L) {
                     var2.viewerCount = var6;
                  }
               }
            }

            if (var2.liveStatus < 0 && var3.has("room") && var3.get("room").isJsonObject()) {
               int var15 = (int)firstLong(var3.getAsJsonObject("room"), "status");
               if (var15 > 0) {
                  var2.liveStatus = var15;
               }
            }

            if (var2.viewerCount <= 0L) {
               long var16 = firstLong(var3, "viewerCount", "userCount", "user_count");
               if (var16 > 0L) {
                  var2.viewerCount = var16;
               }
            }

            if (var2.likeCount <= 0L) {
               long var17 = firstLong(var3, "likeCount", "like_count");
               if (var17 > 0L) {
                  var2.likeCount = var17;
               }
            }

            for (String var20 : var3.keySet()) {
               JsonElement var21 = var3.get(var20);
               if (var21 != null && (var21.isJsonObject() || var21.isJsonArray())) {
                  this.scanJsonForRoomMeta(var21, var2);
               }
            }
         }
      }
   }

   private static void extractCookiesFromHtml(String var0, TikTokLiveBridge.RoomDiscovery var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null) {
         if (!var1.hasCookie("ttwid")) {
            Matcher var2 = P_HTML_TTWID.matcher(var0);
            if (var2.find()) {
               var1.putCookie("ttwid", var2.group(1));
            }
         }

         if (!var1.hasCookie("msToken")) {
            Matcher var3 = P_HTML_MS_TOKEN.matcher(var0);
            if (var3.find()) {
               var1.putCookie("msToken", var3.group(1));
            }
         }

         if (!var1.hasCookie("csrfToken") && !var1.hasCookie("tt_csrf_token")) {
            Matcher var4 = P_HTML_CSRF.matcher(var0);
            if (var4.find()) {
               var1.putCookie("tt_csrf_token", var4.group(1));
            }
         }

         if (!var1.hasCookie("tt_chain_token")) {
            Matcher var5 = P_HTML_CHAIN_TOKEN.matcher(var0);
            if (var5.find()) {
               var1.putCookie("tt_chain_token", var5.group(1));
            }
         }
      }
   }

   private TikTokLiveBridge.HttpByteResult sendDirectGetBytes(
      String var1, String var2, String var3, String var4, String var5, Duration var6, TikTokLiveBridge.RoomDiscovery var7
   ) throws Exception {
      return this.sendDirectGetBytes(var1, var2, var3, var4, var5, var6, var7, null);
   }

   private TikTokLiveBridge.HttpByteResult sendDirectGetBytes(
      String var1, String var2, String var3, String var4, String var5, Duration var6, TikTokLiveBridge.RoomDiscovery var7, Map<String, String> var8
   ) throws Exception {
      URI var9 = URI.create(var1);
      HttpResponse var10 = null;
      byte[] var11 = new byte[0];

      for (int var12 = 0; var12 < 6; var12++) {
         Builder var13 = HttpRequest.newBuilder(var9)
            .timeout(var6)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
            .header("Accept", var4 != null ? var4 : "*/*")
            .header("Accept-Language", "en-US,en;q=0.9,id;q=0.8");
         if (var5 != null && !var5.isEmpty()) {
            var13.header("Accept-Encoding", var5);
         }

         if (var3 != null && !var3.isEmpty()) {
            var13.header("Origin", var3);
         }

         if (var2 != null && !var2.isEmpty()) {
            var13.header("Referer", var2);
         }

         if (var8 != null) {
            for (Entry var15 : var8.entrySet()) {
               if (var15.getKey() != null && var15.getValue() != null) {
                  var13.header((String)var15.getKey(), (String)var15.getValue());
               }
            }
         }

         if (var7 != null) {
            String var16 = var7.buildCookieHeader();
            if (!var16.isEmpty()) {
               var13.header("Cookie", var16);
            }
         }

         var10 = this.directHttp.send(var13.GET().build(), BodyHandlers.ofInputStream());
         var11 = readHttpResponseBytes(var10);
         if (var7 != null) {
            var7.mergeSetCookies(var10.headers().allValues("set-cookie"));
            var7.mergeSetCookies(var10.headers().allValues("Set-Cookie"));
         }

         int var17 = var10.statusCode();
         if (var17 < 300 || var17 >= 400) {
            break;
         }

         String var18 = var10.headers().firstValue("location").orElse("");
         if (var18.isEmpty()) {
            var18 = var10.headers().firstValue("Location").orElse("");
         }

         if (var18.isEmpty()) {
            break;
         }

         var9 = var9.resolve(var18);
      }

      return new TikTokLiveBridge.HttpByteResult(var10 != null ? var10.statusCode() : 0, var10 != null ? var10.headers() : null, var11);
   }

   private TikTokLiveBridge.HttpStringResult sendDirectGetString(
      String var1, String var2, String var3, String var4, String var5, Duration var6, TikTokLiveBridge.RoomDiscovery var7, Map<String, String> var8
   ) throws Exception {
      TikTokLiveBridge.HttpByteResult var9 = this.sendDirectGetBytes(var1, var2, var3, var4, var5, var6, var7, var8);
      String var10 = var9.body != null && var9.body.length != 0 ? new String(var9.body, StandardCharsets.UTF_8) : "";
      return new TikTokLiveBridge.HttpStringResult(var9.statusCode, var9.headers, var10);
   }

   private TikTokLiveBridge.HttpStringResult sendDirectGetString(
      String var1, String var2, String var3, String var4, String var5, Duration var6, TikTokLiveBridge.RoomDiscovery var7
   ) throws Exception {
      return this.sendDirectGetString(var1, var2, var3, var4, var5, var6, var7, null);
   }

   private static byte[] readHttpResponseBytes(HttpResponse<InputStream> var0) throws IOException {
      if (var0 != null && var0.body() != null) {
         String var1 = var0.headers()
            .firstValue("content-encoding")
            .or(() -> var0.headers().firstValue("Content-Encoding"))
            .orElse("")
            .toLowerCase(Locale.ROOT);
         boolean var2 = var1.contains("gzip");

         try (
            InputStream var3 = (InputStream)var0.body();
            PushbackInputStream var4 = new PushbackInputStream(var3, 2);
         ) {
            byte[] var5 = new byte[2];
            int var6 = 0;

            while (var6 < 2) {
               int var7 = var4.read(var5, var6, 2 - var6);
               if (var7 < 0) {
                  break;
               }

               var6 += var7;
            }

            if (var6 != 0) {
               var4.unread(var5, 0, var6);
               boolean var23 = var6 >= 2 && (var5[0] & 255) == 31 && (var5[1] & 255) == 139;
               FilterInputStream var8 = !var2 && !var23 ? var4 : new GZIPInputStream(var4);

               try (
                  FilterInputStream var9 = var8;
                  ByteArrayOutputStream var10 = new ByteArrayOutputStream(4096);
               ) {
                  byte[] var11 = new byte[8192];

                  int var12;
                  while ((var12 = var9.read(var11)) > 0 && var10.size() < 4194304) {
                     var10.write(var11, 0, var12);
                  }

                  return var10.toByteArray();
               }
            } else {
               return new byte[0];
            }
         }
      } else {
         return new byte[0];
      }
   }

   private static boolean isGzipMagic(byte[] var0) {
      return var0 != null && var0.length >= 2 && (var0[0] & 255) == 31 && (var0[1] & 255) == 139;
   }

   private static byte[] gunzipForce(byte[] var0) {
      if (var0 != null && var0.length != 0) {
         try (
            GZIPInputStream var1 = new GZIPInputStream(new ByteArrayInputStream(var0));
            ByteArrayOutputStream var2 = new ByteArrayOutputStream(var0.length * 2);
         ) {
            byte[] var3 = new byte[4096];

            int var4;
            while ((var4 = var1.read(var3)) > 0 && var2.size() < 2097152) {
               var2.write(var3, 0, var4);
            }

            return var2.toByteArray();
         } catch (Throwable var10) {
            return var0;
         }
      } else {
         return var0;
      }
   }

   private static byte[] maybeGunzip(byte[] var0) {
      return isGzipMagic(var0) ? gunzipForce(var0) : var0;
   }

   private boolean markNewImKey(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.seenImKeys) {
            if (this.seenImKeys.containsKey(var1)) {
               return false;
            }

            this.seenImKeys.put(var1, Boolean.TRUE);
            return true;
         }
      } else {
         return true;
      }
   }

   private static String cleanHandle(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.trim();
      Matcher var2 = P_HANDLE_URL.matcher(var1);
      if (var2.find()) {
         var1 = var2.group(1);
      } else {
         if (var1.startsWith("@")) {
            var1 = var1.substring(1);
         }

         int var3 = var1.indexOf(47);
         if (var3 > 0) {
            var1 = var1.substring(0, var3);
         }
      }

      return var1.trim();
   }

   private static String trimTrailingSlash(String var0) {
      String var1 = var0.trim();

      while (var1.endsWith("/")) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1;
   }

   private static String extractHostForLog(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            String var1 = var0.trim();
            if (!var1.contains("://")) {
               var1 = "wss://" + var1;
            }

            URI var2 = URI.create(var1);
            if (var2.getHost() != null && !var2.getHost().isEmpty()) {
               return var2.getHost();
            }
         } catch (Throwable var3) {
         }

         return var0.trim();
      } else {
         return "";
      }
   }

   private static boolean isConnectException(Throwable var0) {
      Throwable var1 = var0;

      for (int var2 = 0; var1 != null && var2 < 12; var2++) {
         if (var1 instanceof ConnectException) {
            return true;
         }

         String var3 = var1.getMessage();
         if (var3 != null && (var3.contains("Connection refused") || var3.contains("ConnectException"))) {
            return true;
         }

         var1 = var1.getCause();
      }

      return false;
   }

   private static String urlEncodeQuery(String var0) {
      return var0 != null && !var0.isEmpty() ? URLEncoder.encode(var0, StandardCharsets.UTF_8).replace("+", "%20") : "";
   }

   private static String urlDecodeSafe(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            return URLDecoder.decode(var0, StandardCharsets.UTF_8);
         } catch (Throwable var2) {
            return var0;
         }
      } else {
         return "";
      }
   }

   private static String sanitizeUrlForLog(String var0) {
      return var0 == null ? "" : var0.replaceAll("([?&]apiKey=)[^&]+", "$1***");
   }

   private static String cleanEscapedUrl(String var0) {
      return var0 == null
         ? ""
         : var0.replace("\\u0026", "&")
            .replace("\\u003d", "=")
            .replace("\\u003D", "=")
            .replace("\\u002f", "/")
            .replace("\\u002F", "/")
            .replace("\\u003f", "?")
            .replace("\\u003F", "?")
            .replace("&amp;", "&")
            .replace("\\/", "/")
            .trim();
   }

   private static String truncateBodyForLog(byte[] var0) {
      return var0 != null && var0.length != 0 ? truncateBodyForLog(new String(var0, StandardCharsets.UTF_8)) : "<empty>";
   }

   private static String truncateBodyForLog(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.replace('\r', ' ').replace('\n', ' ').trim();
         return var1.length() > 300 ? var1.substring(0, 300) + "..." : var1;
      } else {
         return "<empty>";
      }
   }

   private static PlatformRoleKind resolveTikTokRole(JsonObject var0) {
      if (boolField(var0, "isHost") || boolField(var0, "isOwner")) {
         return PlatformRoleKind.HOST;
      }

      if (boolField(var0, "isModerator")) {
         return PlatformRoleKind.MOD;
      }

      if (boolField(var0, "isSubscriber")) {
         return PlatformRoleKind.SUB;
      }

      if (firstLong(var0, "topGifterRank") <= 0L && !boolField(var0, "isVip") && firstLong(var0, "gifterLevel") < 15L) {
         if (var0.has("userBadges") && var0.get("userBadges").isJsonArray()) {
            for (JsonElement var3 : var0.getAsJsonArray("userBadges")) {
               if (var3.isJsonObject()) {
                  String var4 = firstStr(var3.getAsJsonObject(), "type", "name").toLowerCase(Locale.ROOT);
                  if (var4.contains("moderator")) {
                     return PlatformRoleKind.MOD;
                  }

                  if (var4.contains("sub") || var4.contains("fan")) {
                     return PlatformRoleKind.SUB;
                  }
               }
            }
         }

         return PlatformRoleKind.VIEWER;
      } else {
         return PlatformRoleKind.VIP;
      }
   }

   private static boolean boolField(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) && var0.get(var1).isJsonPrimitive() && var0.get(var1).getAsBoolean();
   }

   private static String firstStr(JsonObject var0, String... var1) {
      if (var0 == null) {
         return "";
      }

      for (String var5 : var1) {
         if (var0.has(var5) && var0.get(var5).isJsonPrimitive()) {
            String var6 = var0.get(var5).getAsString();
            if (var6 != null && !var6.isEmpty()) {
               return var6;
            }
         }
      }

      return "";
   }

   private static String extractJsonAvatarUrl(JsonObject var0) {
      if (var0 == null) {
         return "";
      }

      JsonObject var1 = var0.has("user") && var0.get("user").isJsonObject() ? var0.getAsJsonObject("user") : var0;
      String var2 = firstStr(var1, "profilePictureUrl", "avatarUrl", "avatar_url", "avatar", "profilePicture", "picture");
      if (var2.isEmpty() && var1 != var0) {
         var2 = firstStr(var0, "profilePictureUrl", "avatarUrl", "avatar_url", "avatar", "profilePicture", "picture");
      }

      if (!var2.isEmpty()) {
         return var2.startsWith("//") ? "https:" + var2 : var2;
      }

      for (String var6 : new String[]{"avatarThumb", "avatar_thumb", "profilePicture"}) {
         JsonObject var7 = var1.has(var6) && var1.get(var6).isJsonObject()
            ? var1.getAsJsonObject(var6)
            : (var0.has(var6) && var0.get(var6).isJsonObject() ? var0.getAsJsonObject(var6) : null);
         if (var7 != null) {
            for (String var11 : new String[]{"urlList", "url_list", "urls"}) {
               if (var7.has(var11) && var7.get(var11).isJsonArray()) {
                  for (JsonElement var13 : var7.getAsJsonArray(var11)) {
                     if (var13 != null && var13.isJsonPrimitive()) {
                        String var14 = var13.getAsString();
                        if (var14 != null && (var14.startsWith("http://") || var14.startsWith("https://"))) {
                           return var14.trim();
                        }
                     }
                  }
               }
            }

            String var15 = firstStr(var7, "url", "uri");
            if (!var15.isEmpty()) {
               return var15.startsWith("//") ? "https:" + var15 : var15;
            }
         }
      }

      return "";
   }

   private static long firstLong(JsonObject var0, String... var1) {
      if (var0 == null) {
         return 0L;
      }

      for (String var5 : var1) {
         if (var0.has(var5) && var0.get(var5).isJsonPrimitive()) {
            try {
               return var0.get(var5).getAsLong();
            } catch (Throwable var7) {
            }
         }
      }

      return 0L;
   }

   private static String safeShortError(Throwable var0) {
      if (var0 == null) {
         return "Unknown error";
      } else {
         String var1 = var0.getMessage();
         if (var1 != null && !var1.isEmpty()) {
            return var1.length() > 64 ? var1.substring(0, 64) + "..." : var1;
         } else {
            return var0.getClass().getSimpleName();
         }
      }
   }

   private static String generateUserUniqueId() {
      ThreadLocalRandom var0 = ThreadLocalRandom.current();
      long var1 = 1L + var0.nextInt(9);
      long var3 = (var0.nextLong() & Long.MAX_VALUE) % 1000000000000000000L;
      return String.format(Locale.ROOT, "%d%018d", var1, var3);
   }

   private static final class CommonInfo {
      long msgId;
      String describe = "";
      String displayTextKey = "";
      String displayTextPattern = "";
   }

   private static final class GiftInfo {
      String name = "";
      int type;
      long diamondCount;
   }

   private static final class HttpByteResult {
      final int statusCode;
      final HttpHeaders headers;
      final byte[] body;

      HttpByteResult(int var1, HttpHeaders var2, byte[] var3) {
         this.statusCode = var1;
         this.headers = var2;
         this.body = var3;
      }
   }

   private static final class HttpStringResult {
      final int statusCode;
      final HttpHeaders headers;
      final String body;

      HttpStringResult(int var1, HttpHeaders var2, String var3) {
         this.statusCode = var1;
         this.headers = var2;
         this.body = var3;
      }
   }

   static final class RoomDiscovery {
      final String userUniqueId = TikTokLiveBridge.generateUserUniqueId();
      String handle = "";
      String roomId = "";
      String pushServer = "";
      String cookie = "";
      String cursor = "";
      String internalExt = "";
      String imprp = "";
      String wrss = "";
      String errorReason = "";
      String stage2Source = "none";
      int stage2Bytes = 0;
      long heartbeatDurationSec = 10L;
      int liveStatus = -1;
      long viewerCount = 0L;
      long likeCount = 0L;
      volatile boolean isFirstFetch = true;
      final Map<String, String> routeParams = new LinkedHashMap<>();
      final Map<String, String> cookieMap = new LinkedHashMap<>();

      synchronized boolean hasCookie(String var1) {
         if (var1 != null && !var1.isEmpty()) {
            String var2 = this.cookieMap.get(var1);
            return var2 != null && !var2.isEmpty();
         } else {
            return false;
         }
      }

      synchronized String getCookie(String var1) {
         if (var1 != null && !var1.isEmpty()) {
            String var2 = this.cookieMap.get(var1);
            return var2 == null ? "" : var2;
         } else {
            return "";
         }
      }

      synchronized void putCookie(String var1, String var2) {
         if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
            this.cookieMap.put(var1, var2);
            this.rebuildCookieHeader();
         }
      }

      synchronized void mergeCookieHeaderString(String var1) {
         if (var1 != null && !var1.isBlank()) {
            boolean var2 = false;

            for (String var6 : var1.split(";")) {
               String var7 = var6.trim();
               int var8 = var7.indexOf(61);
               if (var8 > 0) {
                  String var9 = var7.substring(0, var8).trim();
                  String var10 = var9.toLowerCase(Locale.ROOT);
                  if (!var10.equals("path")
                     && !var10.equals("domain")
                     && !var10.equals("expires")
                     && !var10.equals("max-age")
                     && !var10.equals("samesite")
                     && !var10.equals("priority")
                     && !var10.equals("secure")
                     && !var10.equals("httponly")) {
                     String var11 = var7.substring(var8 + 1).trim();
                     if (!var9.isEmpty() && !var11.isEmpty()) {
                        this.cookieMap.put(var9, var11);
                        var2 = true;
                     }
                  }
               }
            }

            if (var2) {
               this.rebuildCookieHeader();
            }
         }
      }

      synchronized void mergeSetCookies(List<String> var1) {
         if (var1 != null && !var1.isEmpty()) {
            boolean var2 = false;

            for (String var4 : var1) {
               if (var4 != null && !var4.isEmpty()) {
                  int var5 = var4.indexOf(59);
                  String var6 = (var5 >= 0 ? var4.substring(0, var5) : var4).trim();
                  int var7 = var6.indexOf(61);
                  if (var7 > 0) {
                     String var8 = var6.substring(0, var7).trim();
                     String var9 = var6.substring(var7 + 1).trim();
                     if (!var8.isEmpty() && !var9.isEmpty()) {
                        this.cookieMap.put(var8, var9);
                        var2 = true;
                     }
                  }
               }
            }

            if (var2) {
               this.rebuildCookieHeader();
            }
         }
      }

      synchronized String buildCookieHeader() {
         if (this.cookie == null || this.cookie.isEmpty()) {
            this.rebuildCookieHeader();
         }

         return this.cookie;
      }

      synchronized void rebuildCookieHeader() {
         StringBuilder var1 = new StringBuilder();
         String var2 = this.cookieMap.get("ttwid");
         if (var2 != null && !var2.isEmpty()) {
            var1.append("ttwid=").append(var2);
         }

         String var3 = this.cookieMap.get("msToken");
         if (var3 != null && !var3.isEmpty()) {
            if (var1.length() > 0) {
               var1.append("; ");
            }

            var1.append("msToken=").append(var3);
         }

         for (Entry var5 : this.cookieMap.entrySet()) {
            String var6 = (String)var5.getKey();
            String var7 = (String)var5.getValue();
            if (var6 != null && !var6.isEmpty() && var7 != null && !var7.isEmpty() && !"ttwid".equals(var6) && !"msToken".equals(var6)) {
               if (var1.length() > 0) {
                  var1.append("; ");
               }

               var1.append(var6).append('=').append(var7);
            }
         }

         this.cookie = var1.toString();
      }
   }

   public static final class TikTokProto {
      private TikTokProto() {
      }

      public static final class Reader {
         private final byte[] data;
         private int pos;
         private final int end;

         public Reader(byte[] var1) {
            this(var1, 0, var1 == null ? 0 : var1.length);
         }

         public Reader(byte[] var1, int var2, int var3) {
            this.data = var1 == null ? new byte[0] : var1;
            this.pos = Math.max(0, var2);
            this.end = Math.min(this.data.length, Math.max(this.pos, var3));
         }

         public boolean hasRemaining() {
            return this.pos < this.end;
         }

         public int readTag() {
            return !this.hasRemaining() ? 0 : (int)this.readVarint();
         }

         public long readVarint() {
            long var1 = 0L;

            for (byte var3 = 0; this.pos < this.end && var3 <= 63; var3 += 7) {
               byte var4 = this.data[this.pos++];
               var1 |= (long)(var4 & 127) << var3;
               if ((var4 & 128) == 0) {
                  return var1;
               }
            }

            this.pos = this.end;
            return var1;
         }

         public byte[] readBytes() {
            int var1 = (int)this.readVarint();
            if (var1 > 0 && this.pos + var1 <= this.end) {
               byte[] var2 = new byte[var1];
               System.arraycopy(this.data, this.pos, var2, 0, var1);
               this.pos += var1;
               return var2;
            }

            if (var1 < 0 || this.pos + var1 > this.end) {
               this.pos = this.end;
            }

            return new byte[0];
         }

         public String readString() {
            byte[] var1 = this.readBytes();
            return var1.length == 0 ? "" : new String(var1, StandardCharsets.UTF_8);
         }

         public TikTokLiveBridge.TikTokProto.Reader readSubReader() {
            int var1 = (int)this.readVarint();
            if (var1 > 0 && this.pos + var1 <= this.end) {
               int var3 = this.pos;
               this.pos += var1;
               return new TikTokLiveBridge.TikTokProto.Reader(this.data, var3, this.pos);
            }

            int var2 = this.pos;
            if (var1 >= 0 && this.pos + var1 <= this.end) {
               return new TikTokLiveBridge.TikTokProto.Reader(this.data, var2, var2);
            }

            this.pos = this.end;
            return new TikTokLiveBridge.TikTokProto.Reader(this.data, var2, var2);
         }

         public void skipField(int var1) {
            switch (var1) {
               case 0:
                  this.readVarint();
                  break;
               case 1:
                  this.pos = Math.min(this.end, this.pos + 8);
                  break;
               case 2:
                  int var2 = (int)this.readVarint();
                  if (var2 >= 0 && this.pos + var2 <= this.end) {
                     this.pos += var2;
                  } else {
                     this.pos = this.end;
                  }
                  break;
               case 3:
               case 4:
               default:
                  this.pos = this.end;
                  break;
               case 5:
                  this.pos = Math.min(this.end, this.pos + 4);
            }
         }
      }

      public static final class Writer {
         private final ByteArrayOutputStream out = new ByteArrayOutputStream(64);

         public void writeVarint(long var1) {
            long var3;
            for (var3 = var1; (var3 & -128L) != 0L; var3 >>>= 7) {
               this.out.write((int)var3 & 127 | 128);
            }

            this.out.write((int)var3);
         }

         public void writeTag(int var1, int var2) {
            this.writeVarint((long)var1 << 3 | var2 & 7);
         }

         public void writeVarintField(int var1, long var2) {
            this.writeTag(var1, 0);
            this.writeVarint(var2);
         }

         public void writeBytes(int var1, byte[] var2) {
            byte[] var3 = var2 == null ? new byte[0] : var2;
            this.writeTag(var1, 2);
            this.writeVarint(var3.length);
            this.out.write(var3, 0, var3.length);
         }

         public void writeString(int var1, String var2) {
            byte[] var3 = var2 == null ? new byte[0] : var2.getBytes(StandardCharsets.UTF_8);
            this.writeBytes(var1, var3);
         }

         public byte[] toByteArray() {
            return this.out.toByteArray();
         }
      }
   }

   private static final class UserInfo {
      long id;
      String nickname = "";
      String displayId = "";
      String avatarUrl = "";

      String bestUsername() {
         return this.bestUsername("TikTokUser");
      }

      String bestUsername(String var1) {
         if (!this.nickname.isEmpty()) {
            return this.nickname;
         } else if (!this.displayId.isEmpty()) {
            return this.displayId;
         } else {
            return this.id > 0L ? "user_" + this.id : var1;
         }
      }

      String bestDisplay() {
         return this.bestDisplay(this.bestUsername());
      }

      String bestDisplay(String var1) {
         if (!this.nickname.isEmpty()) {
            return this.nickname;
         } else {
            return !this.displayId.isEmpty() ? "@" + this.displayId : var1;
         }
      }
   }

   // Native transport envelopes: no dependency on the legacy bridge pipeline.
   private record IncomingChatMessage(String id, StreamEventBus.Platform platform,
         String user, String display, String text, String raw, PlatformRoleKind role,
         String badge, long time, String amountText, long amount, String currency, String avatar) {
      static IncomingChatMessage chat(String id, StreamEventBus.Platform platform, String user,
            String display, String text, PlatformRoleKind role, String badge, String avatar) {
         return new IncomingChatMessage(id, platform, user, display, text, text, role, badge,
               System.currentTimeMillis(), "", 0L, "", avatar);
      }
   }
   private record StreamFollowEvent(String id, StreamEventBus.Platform platform, String user,
         String display, long time, String avatar, int count) {
      StreamFollowEvent(String id, StreamEventBus.Platform platform, String user, String display,
            long time, String avatar) { this(id, platform, user, display, time, avatar, 0); }
      static StreamFollowEvent like(String id, StreamEventBus.Platform platform, String user,
            String display, int count, long time, String avatar) {
         return new StreamFollowEvent(id, platform, user, display, time, avatar, count);
      }
   }
   private void publishFollow(StreamFollowEvent e) {
      StreamRuntime.get().publish(new StreamEventBus.Event(e.platform(),
            e.count() > 0 ? StreamEventBus.Kind.LIKE : StreamEventBus.Kind.FOLLOW,
            e.id(), e.user(), e.count() > 0 ? Integer.toString(e.count()) : "", "",
            e.time(), PlatformRoleKind.VIEWER, e.display(), e.avatar()));
   }
   private record StreamAlertEvent(String id, AlertKind kind, StreamEventBus.Platform platform,
         String user, String amountText, double amount, String currency, String item,
         int count, String message, long time) {
      enum AlertKind { TIKTOK_GIFT, MEMBERSHIP }
   }
   private void publishAlert(StreamAlertEvent e) {
      // Same coin-to-rupiah estimate as the legacy pipeline.
      if (e.kind() == StreamAlertEvent.AlertKind.TIKTOK_GIFT) {
         if (e.amount() > 0) metrics.addGiftCoins((long)e.amount());
         var config = dev.nebulamusicmusic.config.ConfigManager.get();
         long idr = StreamRequestRules.estimateDonationIdr(e.platform(), e.amount(), "COIN",
               config == null ? 250 : config.streamTimerCoinRateIdr);
         StreamRuntime.get().publish(new StreamEventBus.Event(e.platform(),
               StreamEventBus.Kind.DONATION, e.id(), e.user(), e.message(), idr > 0 ? Long.toString(idr) : "", e.time(),
               PlatformRoleKind.DONOR, e.user(), "",
               new StreamEventBus.Detail(e.amountText(), e.amount(), e.currency(), e.item(), e.count())));
      }
      // Membership is also emitted as a role-bearing chat by the caller.
   }
}
