package Dev.lyricszymu.bridge;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.streambridge.integration.BridgeStatus;
import Dev.lyricszymu.streambridge.integration.StreamBridgeConnector;
import Dev.lyricszymu.streambridge.pipeline.ChatMessagePipeline;
import Dev.lyricszymu.streambridge.pipeline.IncomingChatMessage;
import Dev.lyricszymu.streambridge.pipeline.PlatformRoleKind;
import Dev.lyricszymu.streambridge.pipeline.StreamAlertEvent;
import Dev.lyricszymu.streambridge.pipeline.StreamLiveMetrics;
import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.WebSocket.Builder;
import java.net.http.WebSocket.Listener;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SociaBuzzBridge implements StreamBridgeConnector {
   private static final String CHROME_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
   private static final int DEDUP_CACHE_LIMIT = 256;
   private static final Pattern P_WSS_URL = Pattern.compile("(wss?://[^\"'\\s<>\\\\]{6,400})", 2);
   private static final Pattern P_SOCKET_URL = Pattern.compile(
      "(?:socketUrl|socket_url|wsUrl|ws_url|socketHost|socket_host|ioUrl|io_url)\\s*[:=]\\s*['\"](https?://[^'\"]{6,300}|wss?://[^'\"]{6,300})['\"]", 2
   );
   private static final Pattern P_TOKEN = Pattern.compile(
      "(?:overlay_?token|overlay_?key|tribe_?token|stream_?key|token|room_?id|channel_?id|channel)\\s*[:=]\\s*['\"]([A-Za-z0-9_\\-.:]{6,180})['\"]", 2
   );
   private static final Pattern P_POLL_URL = Pattern.compile(
      "(?:pollUrl|poll_url|apiUrl|api_url|notifUrl|notif_url|fetchUrl|fetch_url)\\s*[:=]\\s*['\"](https?://[^'\"]{6,320}|/[^'\"]{4,220})['\"]", 2
   );
   private static final ExecutorService HTTP_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-SociaBuzzHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP = HttpClient.newBuilder()
      .version(Version.HTTP_1_1)
      .connectTimeout(Duration.ofSeconds(8L))
      .followRedirects(Redirect.NORMAL)
      .executor(HTTP_POOL)
      .build();
   private final ChatMessagePipeline pipeline;
   private volatile String overlayInput = "";
   private volatile boolean running = false;
   private volatile BridgeStatus status = BridgeStatus.DISCONNECTED;
   private volatile String statusMessage = "Disconnected";
   private volatile Thread workerThread;
   private volatile WebSocket activeSocket;
   private final Map<String, Boolean> seenDonationIds = Collections.synchronizedMap(new LinkedHashMap<String, Boolean>(272, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 256;
      }
   });

   public SociaBuzzBridge(ChatMessagePipeline var1) {
      this.pipeline = var1;
   }

   public void setOverlayUrl(String var1) {
      this.overlayInput = var1 == null ? "" : var1.trim();
   }

   public String getOverlayUrl() {
      return this.overlayInput;
   }

   public static String maskSecret(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().toLowerCase(Locale.ROOT);
         return var1.contains("sociabuzz.com") ? "https://sociabuzz.com/****" : "****";
      } else {
         return "";
      }
   }

   @Override
   public StreamPlatform platform() {
      return StreamPlatform.SOCIABUZZ;
   }

   @Override
   public synchronized void start() {
      if (this.running) {
         this.stop();
      }

      String var1 = this.overlayInput == null ? "" : this.overlayInput.trim();
      if (var1.isEmpty()) {
         this.status = BridgeStatus.ERROR;
         this.statusMessage = "Isi Link Overlay / Token SociaBuzz dulu";
      } else {
         this.running = true;
         this.seenDonationIds.clear();
         this.status = BridgeStatus.CONNECTING;
         this.statusMessage = "Connecting SociaBuzz (****)...";
         LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] Starting worker (overlay={})", maskSecret(var1));
         this.workerThread = new Thread(this::runLoop, "LyricsZymu-SociaBuzz");
         this.workerThread.setDaemon(true);
         this.workerThread.start();
      }
   }

   @Override
   public synchronized void stop() {
      this.running = false;
      this.status = BridgeStatus.DISCONNECTED;
      this.statusMessage = "Disconnected";
      this.seenDonationIds.clear();
      WebSocket var1 = this.activeSocket;
      this.activeSocket = null;
      if (var1 != null) {
         try {
            var1.sendClose(1000, "stop");
            var1.abort();
         } catch (Throwable var3) {
         }
      }

      Thread var2 = this.workerThread;
      this.workerThread = null;
      if (var2 != null) {
         var2.interrupt();
      }

      LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] Worker stopped");
   }

   @Override
   public boolean isRunning() {
      return this.running;
   }

   @Override
   public BridgeStatus status() {
      return this.status;
   }

   @Override
   public String statusMessage() {
      return this.statusMessage;
   }

   public boolean triggerTestDonation() {
      String var1 = "sb-test-" + UUID.randomUUID().toString().substring(0, 8);
      JsonObject var2 = new JsonObject();
      var2.addProperty("id", var1);
      var2.addProperty("supporter", "Sultan SociaBuzz");
      var2.addProperty("amount", 15000);
      var2.addProperty("currency", "IDR");
      var2.addProperty("message", "Tes donasi SociaBuzz! Semangat live-nya!");
      LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] Triggering test donation id={}", var1);
      return this.processDonationPayload(var2.toString());
   }

   private void runLoop() {
      for (int var1 = 2500; this.running; var1 = Math.min(15000, var1 + 2500)) {
         String var2 = this.overlayInput == null ? "" : this.overlayInput.trim();
         if (var2.isEmpty()) {
            this.status = BridgeStatus.ERROR;
            this.statusMessage = "Link Overlay / Token kosong";
            break;
         }

         try {
            SociaBuzzBridge.OverlayDiscovery var3 = this.discoverOverlayConfig(var2);
            if (!this.running) {
               break;
            }

            boolean var10 = false;

            for (String var6 : var3.wsEndpoints) {
               if (!this.running) {
                  break;
               }

               if (this.connectWebSocketStream(var6, var3)) {
                  var10 = true;
                  var1 = 2500;
                  break;
               }
            }

            if (!var10 && this.running && !var3.socketIoBases.isEmpty()) {
               for (String var12 : var3.socketIoBases) {
                  if (!this.running) {
                     break;
                  }

                  if (this.connectSocketIoStream(var12, var3)) {
                     var10 = true;
                     var1 = 2500;
                     break;
                  }
               }
            }

            if (!var10 && this.running && !var3.pollEndpoints.isEmpty()) {
               var10 = this.runHttpPollingLoop(var3);
               if (var10) {
                  var1 = 2500;
               }
            }

            if (!this.running) {
               break;
            }

            if (!var10) {
               this.status = BridgeStatus.RECONNECTING;
               this.statusMessage = "Menunggu stream SociaBuzz (****), retry...";
            } else {
               this.status = BridgeStatus.RECONNECTING;
               this.statusMessage = "Koneksi SociaBuzz terputus, menyambung ulang...";
            }
         } catch (InterruptedException var8) {
            Thread.currentThread().interrupt();
            break;
         } catch (Throwable var9) {
            if (!this.running) {
               break;
            }

            String var4 = sanitizeMessage(var9.getMessage(), var2);
            this.status = BridgeStatus.RECONNECTING;
            this.statusMessage = "Retry koneksi: " + (var4.isEmpty() ? "Network error" : var4);
            LyricsZymu.LOG.warn("[LyricsZymu-Bridge] [SociaBuzz] Worker error: {}", var4);
         }

         if (!this.running) {
            break;
         }

         try {
            Thread.sleep(var1);
         } catch (InterruptedException var7) {
            Thread.currentThread().interrupt();
            break;
         }
      }

      if (!this.running) {
         this.status = BridgeStatus.DISCONNECTED;
         this.statusMessage = "Disconnected";
      }
   }

   private SociaBuzzBridge.OverlayDiscovery discoverOverlayConfig(String var1) {
      SociaBuzzBridge.OverlayDiscovery var2 = new SociaBuzzBridge.OverlayDiscovery();
      String var3 = var1.trim();
      String var4 = var3.toLowerCase(Locale.ROOT);
      if (!var4.startsWith("ws://") && !var4.startsWith("wss://")) {
         ArrayList var5 = new ArrayList(3);
         if (var4.startsWith("http://") || var4.startsWith("https://")) {
            var5.add(var3);
            var2.token = extractTokenFromUrl(var3);
         } else if (var3.contains("sociabuzz.com")) {
            String var6 = "https://" + var3;
            var5.add(var6);
            var2.token = extractTokenFromUrl(var6);
         } else {
            var2.token = var3;
            String var13 = urlEncode(var3);
            var5.add("https://sociabuzz.com/tribe/overlay/" + var13);
            var5.add("https://sociabuzz.com/overlay/" + var13);
         }

         for (Object var7x : var5) {
             String var7 = (String)var7x;
            if (!this.running) {
               break;
            }

            try {
               HttpRequest var8 = HttpRequest.newBuilder()
                  .uri(URI.create(var7))
                  .timeout(Duration.ofSeconds(10L))
                  .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                  .header("Accept", "text/html,application/json;q=0.9,*/*;q=0.8")
                  .header("Referer", "https://sociabuzz.com/")
                  .GET()
                  .build();
               HttpResponse var16 = HTTP.send(var8, BodyHandlers.ofString(StandardCharsets.UTF_8));
               var2.cookieHeader = mergeSetCookies(var2.cookieHeader, var16.headers().allValues("set-cookie"));
               String var10 = var16.body() != null ? (String)var16.body() : "";
               String var11 = var16.headers().firstValue("content-type").orElse("").toLowerCase(Locale.ROOT);
               if (var16.statusCode() >= 200 && var16.statusCode() < 300 && !var10.isBlank()) {
                  if (!var11.contains("json") && !var10.trim().startsWith("{") && !var10.trim().startsWith("[")) {
                     extractConfigFromHtml(var7, var10, var2);
                     break;
                  }

                  this.processDonationPayload(var10);
                  var2.pollEndpoints.add(var7);
                  break;
               }
            } catch (Throwable var12) {
               String var9 = sanitizeMessage(var12.getMessage(), var1);
               LyricsZymu.LOG.debug("[LyricsZymu-Bridge] [SociaBuzz] Overlay page fetch skipped ({})", new Object[]{var9});
            }
         }

         if (var2.token != null && !var2.token.isEmpty()) {
            String var15 = urlEncode(var2.token);
            if (var2.socketIoBases.isEmpty() && var2.wsEndpoints.isEmpty()) {
               var2.socketIoBases.add("https://socket.sociabuzz.com");
               var2.socketIoBases.add("https://tribe-socket.sociabuzz.com");
            }

            if (var2.pollEndpoints.isEmpty()) {
               var2.pollEndpoints.add("https://sociabuzz.com/api/tribe/overlay/" + var15);
               var2.pollEndpoints.add("https://sociabuzz.com/api/overlay/" + var15);
            }
         }

         return var2;
      } else {
         var2.wsEndpoints.add(var3);
         var2.token = extractTokenFromUrl(var3);
         return var2;
      }
   }

   private static void extractConfigFromHtml(String var0, String var1, SociaBuzzBridge.OverlayDiscovery var2) {
      if (var1 != null && !var1.isEmpty()) {
         URI var3 = null;

         try {
            var3 = URI.create(var0);
         } catch (Throwable var9) {
         }

         Matcher var4 = P_SOCKET_URL.matcher(var1);

         while (var4.find()) {
            String var5 = cleanExtractedUrl(var4.group(1));
            if (var5.startsWith("ws://") || var5.startsWith("wss://")) {
               var2.wsEndpoints.add(var5);
            } else if (var5.startsWith("http://") || var5.startsWith("https://")) {
               var2.socketIoBases.add(trimTrailingSlash(var5));
            }
         }

         Matcher var10 = P_WSS_URL.matcher(var1);

         while (var10.find()) {
            String var6 = cleanExtractedUrl(var10.group(1));
            if (!var6.isEmpty()) {
               var2.wsEndpoints.add(var6);
            }
         }

         Matcher var11 = P_TOKEN.matcher(var1);

         while (var11.find()) {
            String var7 = var11.group(1);
            if (var7 != null && !var7.isBlank()) {
               if (var2.token.isEmpty()) {
                  var2.token = var7.trim();
               }

               var2.joinTokens.add(var7.trim());
            }
         }

         Matcher var12 = P_POLL_URL.matcher(var1);

         while (var12.find()) {
            String var8 = cleanExtractedUrl(var12.group(1));
            if (!var8.isEmpty()) {
               if (var8.startsWith("/") && var3 != null) {
                  var8 = var3.getScheme() + "://" + var3.getAuthority() + var8;
               }

               if (var8.startsWith("http://") || var8.startsWith("https://")) {
                  var2.pollEndpoints.add(var8);
               }
            }
         }
      }
   }

   private boolean connectWebSocketStream(final String var1, final SociaBuzzBridge.OverlayDiscovery var2) {
      if (this.running && var1 != null && !var1.isBlank()) {
         final CountDownLatch var3 = new CountDownLatch(1);
         final AtomicBoolean var4 = new AtomicBoolean(false);
         final StringBuilder var5 = new StringBuilder();

         boolean var8;
         try {
            Builder var6 = HTTP.newWebSocketBuilder()
               .connectTimeout(Duration.ofSeconds(10L))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
               .header("Origin", "https://sociabuzz.com");
            if (!var2.cookieHeader.isEmpty()) {
               var6.header("Cookie", var2.cookieHeader);
            }

            CompletableFuture var25 = var6.buildAsync(URI.create(var1), new Listener() {
               @Override
               public void onOpen(WebSocket var1x) {
                  var4.set(true);
                  SociaBuzzBridge.this.activeSocket = var1x;
                  SociaBuzzBridge.this.status = BridgeStatus.CONNECTED;
                  SociaBuzzBridge.this.statusMessage = "Connected (Overlay ****)";
                  LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] WebSocket connected (overlay=****)");
                  if (var1.contains("socket.io")) {
                     var1x.sendText("40", true);
                  }

                  SociaBuzzBridge.sendJoinMessages(var1x, var2);
                  var1x.request(1L);
               }

               @Override
               public CompletionStage<?> onText(WebSocket var1x, CharSequence var2x, boolean var3x) {
                  var5.append(var2x);
                  if (var3x) {
                     String var4x = var5.toString();
                     var5.setLength(0);
                     SociaBuzzBridge.this.handleIncomingSocketText(var1x, var4x, var2);
                  }

                  var1x.request(1L);
                  return null;
               }

               @Override
               public CompletionStage<?> onClose(WebSocket var1x, int var2x, String var3x) {
                  if (SociaBuzzBridge.this.activeSocket == var1x) {
                     SociaBuzzBridge.this.activeSocket = null;
                  }

                  var3.countDown();
                  return null;
               }

               @Override
               public void onError(WebSocket var1x, Throwable var2x) {
                  if (SociaBuzzBridge.this.activeSocket == var1x) {
                     SociaBuzzBridge.this.activeSocket = null;
                  }

                  var3.countDown();
               }
            });
            WebSocket var26 = (WebSocket)var25.get(12L, TimeUnit.SECONDS);
            this.activeSocket = var26;

            while (this.running && var3.getCount() > 0L && !var3.await(20L, TimeUnit.SECONDS)) {
               if (this.running && var1.contains("socket.io")) {
                  try {
                     var26.sendText("2", true);
                  } catch (Throwable var22) {
                     break;
                  }
               }
            }

            return var4.get();
         } catch (Throwable var23) {
            String var7 = sanitizeMessage(var23.getMessage(), this.overlayInput);
            LyricsZymu.LOG.debug("[LyricsZymu-Bridge] [SociaBuzz] WebSocket connect failed: {}", new Object[]{var7});
            var8 = var4.get();
         } finally {
            WebSocket var13 = this.activeSocket;
            this.activeSocket = null;
            if (var13 != null) {
               try {
                  var13.abort();
               } catch (Throwable var21) {
               }
            }
         }

         return var8;
      } else {
         return false;
      }
   }

   private boolean connectSocketIoStream(String var1, SociaBuzzBridge.OverlayDiscovery var2) {
      if (this.running && var1 != null && !var1.isBlank()) {
         String var3 = trimTrailingSlash(var1);
         String var4 = var2.token != null && !var2.token.isEmpty() ? "&token=" + urlEncode(var2.token) : "";

         for (int var5 = 4; var5 >= 3 && this.running; var5--) {
            String var6 = var3 + "/socket.io/?EIO=" + var5 + "&transport=polling" + var4;

            try {
               java.net.http.HttpRequest.Builder var7 = HttpRequest.newBuilder()
                  .uri(URI.create(var6))
                  .timeout(Duration.ofSeconds(8L))
                  .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                  .header("Origin", "https://sociabuzz.com")
                  .header("Referer", "https://sociabuzz.com/")
                  .GET();
               if (!var2.cookieHeader.isEmpty()) {
                  var7.header("Cookie", var2.cookieHeader);
               }

               HttpResponse var8 = HTTP.send(var7.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
               if (var8.statusCode() >= 200 && var8.statusCode() < 300 && var8.body() != null) {
                  String var9 = extractSocketIoSid((String)var8.body());
                  if (!var9.isEmpty()) {
                     String var10 = var3.startsWith("https://")
                        ? "wss://" + var3.substring(8)
                        : (var3.startsWith("http://") ? "ws://" + var3.substring(7) : var3);
                     String var11 = var10 + "/socket.io/?EIO=" + var5 + "&transport=websocket&sid=" + urlEncode(var9) + var4;
                     if (this.connectWebSocketStream(var11, var2)) {
                        return true;
                     }

                     if (this.runSocketIoPollingLoop(var3, var5, var9, var4, var2)) {
                        return true;
                     }
                  }
               }
            } catch (Throwable var12) {
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean runSocketIoPollingLoop(String var1, int var2, String var3, String var4, SociaBuzzBridge.OverlayDiscovery var5) throws InterruptedException {
      String var6 = var1 + "/socket.io/?EIO=" + var2 + "&transport=polling&sid=" + urlEncode(var3) + var4;

      try {
         java.net.http.HttpRequest.Builder var7 = HttpRequest.newBuilder()
            .uri(URI.create(var6))
            .timeout(Duration.ofSeconds(8L))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
            .header("Content-Type", "text/plain;charset=UTF-8")
            .POST(BodyPublishers.ofString("40", StandardCharsets.UTF_8));
         if (!var5.cookieHeader.isEmpty()) {
            var7.header("Cookie", var5.cookieHeader);
         }

         HTTP.send(var7.build(), BodyHandlers.discarding());
      } catch (Throwable var15) {
         return false;
      }

      this.status = BridgeStatus.CONNECTED;
      this.statusMessage = "Connected Polling (Overlay ****)";
      LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] Socket.IO polling active (overlay=****)");

      for (; this.running; Thread.sleep(600L)) {
         try {
            java.net.http.HttpRequest.Builder var16 = HttpRequest.newBuilder()
               .uri(URI.create(var6))
               .timeout(Duration.ofSeconds(25L))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
               .GET();
            if (!var5.cookieHeader.isEmpty()) {
               var16.header("Cookie", var5.cookieHeader);
            }

            HttpResponse var8 = HTTP.send(var16.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (var8.statusCode() < 200 || var8.statusCode() >= 300) {
               break;
            }

            String var9 = (String)var8.body();
            if (var9 != null && !var9.isEmpty()) {
               for (String var13 : var9.split("\u001e")) {
                  this.handleSocketIoPacket(null, var13, var5);
               }
            }
         } catch (Throwable var14) {
            break;
         }
      }

      return true;
   }

   private boolean runHttpPollingLoop(SociaBuzzBridge.OverlayDiscovery var1) throws InterruptedException {
      String var2 = null;

      for (String var4 : var1.pollEndpoints) {
         if (!this.running) {
            return false;
         }

         try {
            java.net.http.HttpRequest.Builder var5 = HttpRequest.newBuilder()
               .uri(URI.create(var4))
               .timeout(Duration.ofSeconds(8L))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
               .header("Accept", "application/json, text/plain, */*")
               .header("Referer", "https://sociabuzz.com/")
               .GET();
            if (!var1.cookieHeader.isEmpty()) {
               var5.header("Cookie", var1.cookieHeader);
            }

            HttpResponse var6 = HTTP.send(var5.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
            String var7 = var6.body() != null ? ((String)var6.body()).trim() : "";
            if (var6.statusCode() >= 200 && var6.statusCode() < 300 && (var7.startsWith("{") || var7.startsWith("["))) {
               var2 = var4;
               this.processDonationPayload(var7);
               break;
            }
         } catch (Throwable var9) {
         }
      }

      if (var2 == null) {
         return false;
      } else {
         this.status = BridgeStatus.CONNECTED;
         this.statusMessage = "Connected HTTP (Overlay ****)";
         LyricsZymu.LOG.info("[LyricsZymu-Bridge] [SociaBuzz] HTTP polling connected (overlay=****)");
         int var10 = 0;

         while (this.running) {
            Thread.sleep(3000L);
            if (!this.running) {
               break;
            }

            try {
               java.net.http.HttpRequest.Builder var11 = HttpRequest.newBuilder()
                  .uri(URI.create(var2))
                  .timeout(Duration.ofSeconds(8L))
                  .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                  .header("Accept", "application/json, text/plain, */*")
                  .header("Referer", "https://sociabuzz.com/")
                  .GET();
               if (!var1.cookieHeader.isEmpty()) {
                  var11.header("Cookie", var1.cookieHeader);
               }

               HttpResponse var12 = HTTP.send(var11.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
               if (var12.statusCode() >= 200 && var12.statusCode() < 300) {
                  var10 = 0;
                  if (var12.body() != null && !((String)var12.body()).isBlank()) {
                     this.processDonationPayload((String)var12.body());
                  }
               } else if (++var10 >= 3) {
                  break;
               }
            } catch (Throwable var8) {
               if (++var10 >= 3) {
                  break;
               }
            }
         }

         return true;
      }
   }

   private void handleIncomingSocketText(WebSocket var1, String var2, SociaBuzzBridge.OverlayDiscovery var3) {
      if (var2 != null && !var2.isEmpty()) {
         String var4 = var2.trim();
         if (!var4.startsWith("{") && !var4.startsWith("[")) {
            this.handleSocketIoPacket(var1, var4, var3);
         } else {
            this.processDonationPayload(var4);
         }
      }
   }

   private void handleSocketIoPacket(WebSocket var1, String var2, SociaBuzzBridge.OverlayDiscovery var3) {
      if (var2 != null && !var2.isEmpty()) {
         if (!"2".equals(var2) && !"2probe".equals(var2)) {
            if (var2.startsWith("0{") && var1 != null) {
               try {
                  var1.sendText("40", true);
                  sendJoinMessages(var1, var3);
               } catch (Throwable var7) {
               }
            } else if (var2.startsWith("40") && var1 != null) {
               sendJoinMessages(var1, var3);
            } else {
               int var4 = -1;
               if (var2.startsWith("42")) {
                  int var5 = var2.indexOf(91);
                  int var6 = var2.indexOf(123);
                  if (var5 < 2 || var6 >= 0 && var5 >= var6) {
                     if (var6 >= 2) {
                        var4 = var6;
                     }
                  } else {
                     var4 = var5;
                  }
               }

               if (var4 >= 0) {
                  this.processDonationPayload(var2.substring(var4));
               }
            }
         } else {
            if (var1 != null) {
               try {
                  var1.sendText("2probe".equals(var2) ? "3probe" : "3", true);
               } catch (Throwable var8) {
               }
            }
         }
      }
   }

   private static void sendJoinMessages(WebSocket var0, SociaBuzzBridge.OverlayDiscovery var1) {
      if (var0 != null && var1 != null) {
         LinkedHashSet var2 = new LinkedHashSet();
         if (var1.token != null && !var1.token.isEmpty()) {
            var2.add(var1.token);
         }

         var2.addAll(var1.joinTokens);

         for (Object var4x : var2) {
             String var4 = (String)var4x;
            if (var4 != null && !var4.isEmpty()) {
               try {
                  JsonObject var5 = new JsonObject();
                  var5.addProperty("token", var4);
                  var5.addProperty("channel", var4);
                  JsonArray var6 = new JsonArray();
                  var6.add("join");
                  var6.add(var4);
                  var0.sendText("42" + var6.toString(), true);
                  JsonArray var7 = new JsonArray();
                  var7.add("subscribe");
                  var7.add(var5);
                  var0.sendText("42" + var7.toString(), true);
               } catch (Throwable var8) {
               }
            }
         }
      }
   }

   public boolean processDonationPayload(String var1) {
      if (var1 != null && !var1.isBlank()) {
         try {
            JsonElement var2 = JsonParser.parseString(var1.trim());
            return this.dispatchJsonElement(var2, 0);
         } catch (Throwable var3) {
            LyricsZymu.LOG.warn("[LyricsZymu-Bridge] [SociaBuzz] Failed parsing donation JSON: {}", var3.getMessage());
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean dispatchJsonElement(JsonElement var1, int var2) {
      if (var1 != null && !var1.isJsonNull() && var2 <= 4) {
         if (var1.isJsonArray()) {
            JsonArray var12 = var1.getAsJsonArray();
            if (var12.size() == 2 && var12.get(0).isJsonPrimitive() && var12.get(0).getAsJsonPrimitive().isString()) {
               String var14 = var12.get(0).getAsString().toLowerCase(Locale.ROOT);
               if (!"pong".equals(var14) && !"heartbeat".equals(var14) && !"connected".equals(var14)) {
                  JsonElement var17 = var12.get(1);
                  if (var17.isJsonPrimitive() && var17.getAsJsonPrimitive().isString()) {
                     try {
                        var17 = JsonParser.parseString(var17.getAsString());
                     } catch (Throwable var11) {
                     }
                  }

                  return this.dispatchJsonElement(var17, var2 + 1);
               } else {
                  return false;
               }
            } else {
               boolean var13 = false;

               for (JsonElement var19 : var12) {
                  if (this.dispatchJsonElement(var19, var2 + 1)) {
                     var13 = true;
                  }
               }

               return var13;
            }
         } else if (!var1.isJsonObject()) {
            return false;
         } else {
            JsonObject var3 = var1.getAsJsonObject();
            String[] var4 = new String[]{"donations", "notifications", "items", "alerts", "list"};

            for (String var8 : var4) {
               if (var3.has(var8) && var3.get(var8).isJsonArray() && this.dispatchJsonElement(var3.get(var8), var2 + 1)) {
                  return true;
               }
            }

            String[] var15 = new String[]{"data", "payload", "donation", "notif", "notification", "alert", "result"};

            for (String var9 : var15) {
               if (var3.has(var9)) {
                  JsonElement var10 = var3.get(var9);
                  if (var10 != null && var10.isJsonObject()) {
                     if (this.dispatchJsonElement(var10, var2 + 1)) {
                        return true;
                     }
                  } else if (var10 != null && var10.isJsonArray() && this.dispatchJsonElement(var10, var2 + 1)) {
                     return true;
                  }
               }
            }

            return this.processSingleDonationObject(var3);
         }
      } else {
         return false;
      }
   }

   private boolean processSingleDonationObject(JsonObject var1) {
      if (var1 == null) {
         return false;
      } else {
         String var2 = firstNonEmpty(
            var1, "supporter", "supporter_name", "donator", "donator_name", "donor", "name", "sender", "username", "from", "customer_name"
         );
         long var3 = firstPositiveLong(var1, "amount_raw", "amount", "price", "nominal", "total", "value", "gross_amount");
         String var5 = firstNonEmpty(var1, "message", "support_message", "pesan", "comment", "note", "text", "wish");
         if (var2.isEmpty() && var3 <= 0L && var5.isEmpty()) {
            return false;
         } else {
            if (var2.isEmpty()) {
               var2 = "Supporter SociaBuzz";
            }

            String var6 = firstNonEmpty(var1, "currency", "curr", "currency_code");
            if (var6.isEmpty()) {
               var6 = "IDR";
            } else {
               var6 = var6.toUpperCase(Locale.ROOT);
            }

            String var7 = firstNonEmpty(var1, "id", "donation_id", "transaction_id", "trx_id", "uuid", "_id");
            if (var7.isEmpty()) {
               var7 = "sb-" + UUID.randomUUID();
            } else if (!var7.startsWith("sb-")) {
               var7 = "sb-" + var7;
            }

            if (!this.markSeenDonation(var7)) {
               return false;
            } else {
               String var8;
               if (!"IDR".equals(var6) && !"RP".equals(var6)) {
                  String var9 = firstNonEmpty(var1, "formatted_amount", "amount_formatted");
                  var8 = !var9.isEmpty() ? var9 : var6 + " " + var3;
               } else {
                  var8 = StreamLiveMetrics.formatRupiah(var3);
                  if (var3 > 0L) {
                     this.pipeline.metrics().addDonationIdr(var3);
                  }
               }

               StreamAlertEvent var13 = new StreamAlertEvent(
                  var7,
                  StreamAlertEvent.AlertKind.SOCIABUZZ_DONATION,
                  StreamPlatform.SOCIABUZZ,
                  var2,
                  var8,
                  var3,
                  var6,
                  "",
                  1,
                  var5,
                  System.currentTimeMillis()
               );
               this.pipeline.submitAlert(var13);
               String var10 = var5.isEmpty() ? "Mengirim dukungan " + var8 : "[" + var8 + "] " + var5;
               IncomingChatMessage var11 = new IncomingChatMessage(
                  "chat-" + var7,
                  StreamPlatform.SOCIABUZZ,
                  var2,
                  var2,
                  var10,
                  var10,
                  PlatformRoleKind.DONOR,
                  "SOCIABUZZ",
                  System.currentTimeMillis(),
                  var8,
                  var3,
                  var6
               );
               this.pipeline.submitChat(var11);
               StreamBridgeManager.get().processChatCommand(var11);
               return true;
            }
         }
      }
   }

   private boolean markSeenDonation(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.seenDonationIds) {
            if (this.seenDonationIds.containsKey(var1)) {
               return false;
            } else {
               this.seenDonationIds.put(var1, Boolean.TRUE);
               return true;
            }
         }
      } else {
         return true;
      }
   }

   private static String firstNonEmpty(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5)) {
            JsonElement var6 = var0.get(var5);
            if (var6 != null && var6.isJsonPrimitive()) {
               String var7 = var6.getAsString();
               if (var7 != null && !var7.trim().isEmpty()) {
                  return var7.trim();
               }
            }
         }
      }

      return "";
   }

   private static long firstPositiveLong(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5)) {
            JsonElement var6 = var0.get(var5);
            if (var6 != null && var6.isJsonPrimitive()) {
               try {
                  if (var6.getAsJsonPrimitive().isNumber()) {
                     long var7 = Math.round(var6.getAsDouble());
                     if (var7 > 0L) {
                        return var7;
                     }
                  } else {
                     String var13 = var6.getAsString().trim();
                     if (!var13.isEmpty()) {
                        int var8 = var13.lastIndexOf(46);
                        if (var8 > 0 && var13.length() - var8 == 3 && var13.substring(var8 + 1).matches("\\d{2}")) {
                           var13 = var13.substring(0, var8);
                        }

                        String var9 = var13.replaceAll("[^0-9]", "");
                        if (!var9.isEmpty()) {
                           long var10 = Long.parseLong(var9);
                           if (var10 > 0L) {
                              return var10;
                           }
                        }
                     }
                  }
               } catch (Throwable var12) {
               }
            }
         }
      }

      return 0L;
   }

   private static String extractTokenFromUrl(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            URI var1 = URI.create(var0.trim());
            String var2 = var1.getQuery();
            if (var2 != null) {
               for (String var6 : var2.split("&")) {
                  int var7 = var6.indexOf(61);
                  if (var7 > 0) {
                     String var8 = var6.substring(0, var7).toLowerCase(Locale.ROOT);
                     String var9 = var6.substring(var7 + 1).trim();
                     if (("token".equals(var8) || "key".equals(var8) || "id".equals(var8)) && !var9.isEmpty()) {
                        return var9;
                     }
                  }
               }
            }

            String var11 = var1.getPath();
            if (var11 != null && !var11.isEmpty()) {
               String[] var12 = var11.split("/");

               for (int var13 = var12.length - 1; var13 >= 0; var13--) {
                  String var14 = var12[var13].trim();
                  if (!var14.isEmpty() && !"overlay".equalsIgnoreCase(var14) && !"tribe".equalsIgnoreCase(var14)) {
                     return var14;
                  }
               }
            }
         } catch (Throwable var10) {
         }

         return "";
      } else {
         return "";
      }
   }

   private static String extractSocketIoSid(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.indexOf("{\"sid\"");
         if (var1 < 0) {
            var1 = var0.indexOf(123);
         }

         int var2 = var0.indexOf(125, Math.max(0, var1));
         if (var1 >= 0 && var2 > var1) {
            try {
               JsonObject var3 = JsonParser.parseString(var0.substring(var1, var2 + 1)).getAsJsonObject();
               if (var3.has("sid") && var3.get("sid").isJsonPrimitive()) {
                  return var3.get("sid").getAsString().trim();
               }
            } catch (Throwable var4) {
            }
         }

         return "";
      } else {
         return "";
      }
   }

   private static String mergeSetCookies(String var0, List<String> var1) {
      if (var1 != null && !var1.isEmpty()) {
         LinkedHashMap var2 = new LinkedHashMap();
         if (var0 != null && !var0.isBlank()) {
            for (String var6 : var0.split(";")) {
               int var7 = var6.indexOf(61);
               if (var7 > 0) {
                  var2.put(var6.substring(0, var7).trim(), var6.substring(var7 + 1).trim());
               }
            }
         }

         for (String var10 : var1) {
            if (var10 != null && !var10.isBlank()) {
               String var12 = var10.split(";", 2)[0];
               int var14 = var12.indexOf(61);
               if (var14 > 0) {
                  var2.put(var12.substring(0, var14).trim(), var12.substring(var14 + 1).trim());
               }
            }
         }

         StringBuilder var9 = new StringBuilder();

         for (Entry var13 : (Set<Entry>)(Set)var2.entrySet()) {
            if (var9.length() > 0) {
               var9.append("; ");
            }

            var9.append((String)var13.getKey()).append('=').append((String)var13.getValue());
         }

         return var9.toString();
      } else {
         return var0 == null ? "" : var0;
      }
   }

   private static String cleanExtractedUrl(String var0) {
      return var0 == null ? "" : var0.replace("\\/", "/").trim();
   }

   private static String trimTrailingSlash(String var0) {
      String var1 = var0 == null ? "" : var0.trim();

      while (var1.endsWith("/")) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1;
   }

   private static String urlEncode(String var0) {
      return URLEncoder.encode(var0 == null ? "" : var0, StandardCharsets.UTF_8);
   }

   private static String sanitizeMessage(String var0, String var1) {
      if (var0 != null && !var0.isBlank()) {
         String var2 = var0;
         if (var1 != null && !var1.isBlank()) {
            String var3 = var1.trim();
            var2 = var0.replace(var3, "****");
            String var4 = extractTokenFromUrl(var3);
            if (!var4.isEmpty() && var4.length() >= 4) {
               var2 = var2.replace(var4, "****");
            }
         }

         return var2.replaceAll("https?://[^\\s]+", "https://****");
      } else {
         return "";
      }
   }

   private static final class OverlayDiscovery {
      String token = "";
      String cookieHeader = "";
      final Set<String> joinTokens = new LinkedHashSet<>();
      final Set<String> wsEndpoints = new LinkedHashSet<>();
      final Set<String> socketIoBases = new LinkedHashSet<>();
      final Set<String> pollEndpoints = new LinkedHashSet<>();
   }
}
