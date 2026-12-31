package dev.nebulamusicmusic.streambridge.integration;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class YouTubeLiveBridge implements StreamBridgeConnector, dev.nebulamusicmusic.streambridge.integration.BridgeView {
   private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36";
   private static final String YT_COOKIE = "CONSENT=YES+cb.20210328-17-p0.en+FX+471;";
   private static final Pattern P_VIDEO_ID_DIRECT = Pattern.compile("^[A-Za-z0-9_-]{11}$");
   private static final Pattern P_WATCH_PARAM = Pattern.compile("[?&]v=([A-Za-z0-9_-]{11})");
   private static final Pattern P_SHORT_OR_LIVE = Pattern.compile(
      "(?:youtu\\.be/|youtube\\.com/(?:live|shorts|embed|v)/|studio\\.youtube\\.com/video/)([A-Za-z0-9_-]{11})"
   );
   private static final Pattern P_CANONICAL_VID = Pattern.compile("watch\\?v=([A-Za-z0-9_-]{11})");
   private static final Pattern P_JSON_VIDEO_ID = Pattern.compile("\"videoId\"\\s*:\\s*\"([A-Za-z0-9_-]{11})\"");
   private static final Pattern P_API_KEY = Pattern.compile("\"INNERTUBE_API_KEY\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_CLIENT_VER = Pattern.compile("\"INNERTUBE_CLIENT_VERSION\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern P_CONT_TOKEN = Pattern.compile("\"continuation\"\\s*:\\s*\"([^\"]{24,})\"");
   private static final Pattern P_VIEWER_TEXT = Pattern.compile(
      "\"viewCount\"\\s*:\\s*\\{\"videoViewCountRenderer\"\\s*:\\s*\\{[^}]*\"text\"\\s*:\\s*\"([^\"]+)\""
   );
   private static final Pattern P_WATCHING_NOW = Pattern.compile("([0-9][0-9,.]*)\\s+(?:watching now|penonton|orang menonton)", 2);
   private static final Pattern P_LIKE_COUNT = Pattern.compile("\"likeCount\"\\s*:\\s*\"?(\\d+)\"?");
   private final ChatMessagePipeline pipeline;
   private final HttpClient http;
   private volatile String targetInput = "";
   private volatile String resolvedVideoId = "";
   private volatile boolean running;
   private volatile BridgeStatus status = BridgeStatus.DISCONNECTED;
   private volatile String statusMessage = "Disconnected";
   private volatile Thread workerThread;

   public YouTubeLiveBridge(ChatMessagePipeline var1) {
      this.pipeline = var1;
      this.http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(4000L)).followRedirects(Redirect.NORMAL).build();
   }

   public void setTarget(String var1) {
      this.targetInput = var1 == null ? "" : var1.trim();
   }

   public String getTarget() {
      return this.targetInput;
   }

   public String getResolvedVideoId() {
      return this.resolvedVideoId;
   }

   @Override
   public StreamPlatform platform() {
      return StreamPlatform.YOUTUBE;
   }

   @Override
   public synchronized void start() {
      if (this.running) {
         this.stop();
      }

      String var1 = this.targetInput == null ? "" : this.targetInput.trim();
      if (var1.isEmpty()) {
         this.status = BridgeStatus.ERROR;
         this.statusMessage = "Masukkan URL, Video ID, atau @handle YouTube";
      } else {
         this.running = true;
         this.status = BridgeStatus.CONNECTING;
         this.statusMessage = "Connecting...";
         Nebula.LOG.info("[Nebula-Bridge] [YouTube] Starting worker for target='{}'", var1);
         this.workerThread = new Thread(this::runLoop, "Nebula-YouTubeLive");
         this.workerThread.setDaemon(true);
         this.workerThread.start();
      }
   }

   @Override
   public synchronized void stop() {
      this.running = false;
      this.status = BridgeStatus.DISCONNECTED;
      this.statusMessage = "Disconnected";
      this.resolvedVideoId = "";
      this.pipeline.metrics().resetPlatform(StreamPlatform.YOUTUBE);
      Thread var1 = this.workerThread;
      this.workerThread = null;
      if (var1 != null) {
         var1.interrupt();
      }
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

   private void runLoop() {
      int var1 = 2500;
      boolean var2 = false;

      while (this.running) {
         try {
            if (!var2 && this.status != BridgeStatus.ERROR) {
               this.status = BridgeStatus.CONNECTING;
               this.statusMessage = "Connecting... (resolving target)";
            }

            YouTubeLiveBridge.ResolveResult var3 = this.resolveVideoId(this.targetInput);
            if (!this.running) {
               break;
            }

            if (var3.videoId != null && !var3.videoId.isEmpty()) {
               String var4 = var3.videoId;
               this.resolvedVideoId = var4;
               this.status = BridgeStatus.CONNECTING;
               this.statusMessage = "Connecting... (" + var4 + ")";
               YouTubeLiveBridge.HttpResult var5 = this.httpGetDetailed("https://www.youtube.com/watch?v=" + var4);
               if (!this.running) {
                  break;
               }

               String var6 = var5.body;
               if (var5.statusCode >= 400 && var6.isEmpty()) {
                  this.status = BridgeStatus.ERROR;
                  this.statusMessage = "HTTP " + var5.statusCode + " saat membuka video " + var4;
                  Nebula.LOG.warn("[Nebula-Bridge] [YouTube] Watch HTTP {} for {}", new Object[]{var5.statusCode, var4});
                  sleepQuiet(8000L);
               } else {
                  String var7 = extractFirstGroup(P_API_KEY, var6);
                  String var8 = extractFirstGroup(P_CLIENT_VER, var6);
                  if (var8 == null || var8.isEmpty()) {
                     var8 = "2.20261210.10.00";
                  }

                  String var9 = this.extractBestContinuation(var6);
                  if (var7 == null || var7.isEmpty() || var9 == null || var9.isEmpty()) {
                     YouTubeLiveBridge.HttpResult var10 = this.httpGetDetailed("https://www.youtube.com/live_chat?is_popout=1&v=" + var4);
                     String var11 = var10.body;
                     if (var7 == null || var7.isEmpty()) {
                        var7 = extractFirstGroup(P_API_KEY, var11);
                     }

                     if (var9 == null || var9.isEmpty()) {
                        var9 = this.extractBestContinuation(var11);
                     }

                     if (var6.isEmpty()) {
                        var6 = var11;
                     }
                  }

                  this.parseInitialMetrics(var6);
                  if (var7 != null && !var7.isEmpty() && var9 != null && !var9.isEmpty()) {
                     var2 = true;
                     this.status = BridgeStatus.CONNECTED;
                     this.statusMessage = "Connected (" + var4 + ")";
                     Nebula.LOG.info("[Nebula-Bridge] [YouTube] Connected to live chat videoId={}", var4);
                     var1 = 2500;
                     long var21 = 0L;

                     while (this.running && var9 != null && !var9.isEmpty()) {
                        JsonObject var12 = this.fetchLiveChat(var7, var8, var9);
                        if (!this.running) {
                           break;
                        }

                        if (var12 == null) {
                           throw new IllegalStateException("Empty InnerTube response");
                        }

                        long var13 = this.processLiveChatResponse(var12);
                        String var15 = this.extractNextContinuation(var12);
                        if (var15 == null || var15.isEmpty()) {
                           break;
                        }

                        var9 = var15;
                        long var16 = System.currentTimeMillis();
                        if (var16 >= var21) {
                           this.pollUpdatedMetadata(var7, var8, var4);
                           var21 = var16 + 15000L;
                        }

                        sleepQuiet(Math.max(800L, Math.min(8000L, var13)));
                     }
                  } else {
                     this.status = BridgeStatus.ERROR;
                     this.statusMessage = "Live chat nonaktif / stream " + var4 + " belum live";
                     Nebula.LOG
                        .warn(
                           "[Nebula-Bridge] [YouTube] Missing InnerTube credentials for {} (apiKey={}, cont={})",
                           new Object[]{var4, var7 != null && !var7.isEmpty(), var9 != null && !var9.isEmpty()}
                        );
                     sleepQuiet(Math.min(12000L, var1));
                     var1 = Math.min(20000, var1 * 2);
                  }
               }
            } else {
               this.status = BridgeStatus.ERROR;
               this.statusMessage = var3.errorReason != null && !var3.errorReason.isEmpty()
                  ? var3.errorReason
                  : "Channel offline / Video ID YouTube tidak ditemukan";
               Nebula.LOG.warn("[Nebula-Bridge] [YouTube] Failed to resolve '{}': {}", new Object[]{this.targetInput, this.statusMessage});
               sleepQuiet(8000L);
            }
         } catch (InterruptedException var19) {
            break;
         } catch (Throwable var20) {
            if (!this.running) {
               break;
            }

            this.status = var2 ? BridgeStatus.RECONNECTING : BridgeStatus.ERROR;
            this.statusMessage = (var2 ? "Reconnecting: " : "") + safeShortError(var20);
            Nebula.LOG.warn("[Nebula-Bridge] [YouTube] Poll error for '{}'", new Object[]{this.targetInput, var20});

            try {
               sleepQuiet(var1);
            } catch (InterruptedException var18) {
               break;
            }

            var1 = Math.min(25000, var1 * 2);
         }
      }
   }

   private YouTubeLiveBridge.ResolveResult resolveVideoId(String var1) throws Exception {
      String var2 = var1.trim();
      String var3 = extractVideoIdFromUrlOrToken(var2);
      if (var3 != null) {
         return YouTubeLiveBridge.ResolveResult.ok(var3);
      }

      String var4;
      if (var2.startsWith("@")) {
         String var5 = stripQueryAndTrailingSlash(var2);
         if (var5.endsWith("/live")) {
            var4 = "https://www.youtube.com/" + var5;
         } else {
            var4 = "https://www.youtube.com/" + var5 + "/live";
         }
      } else if (!var2.startsWith("http://") && !var2.startsWith("https://")) {
         String var14 = stripQueryAndTrailingSlash(var2);
         if (var14.endsWith("/live")) {
            var14 = var14.substring(0, var14.length() - 5);
         }

         var4 = "https://www.youtube.com/@" + var14 + "/live";
      } else {
         String var13 = stripQueryAndTrailingSlash(var2);
         var4 = var13.endsWith("/live") ? var13 : var13 + "/live";
      }

      YouTubeLiveBridge.HttpResult var15 = this.httpGetDetailed(var4);
      if (var15.statusCode >= 400) {
         return YouTubeLiveBridge.ResolveResult.err("HTTP " + var15.statusCode + " saat resolve " + var4);
      }

      String var6 = extractVideoIdFromUrlOrToken(var15.finalUri);
      if (var6 != null) {
         return YouTubeLiveBridge.ResolveResult.ok(var6);
      }

      String var7 = var15.body;
      String var8 = extractFirstGroup(P_CANONICAL_VID, var7);
      if (var8 != null) {
         return YouTubeLiveBridge.ResolveResult.ok(var8);
      }

      String var9 = extractFirstGroup(P_JSON_VIDEO_ID, var7);
      if (var9 != null) {
         return YouTubeLiveBridge.ResolveResult.ok(var9);
      }

      if (var4.endsWith("/live")) {
         String var10 = var4.substring(0, var4.length() - 5) + "/streams";
         YouTubeLiveBridge.HttpResult var11 = this.httpGetDetailed(var10);
         if (var11.statusCode < 400) {
            String var12 = extractFirstGroup(P_JSON_VIDEO_ID, var11.body);
            if (var12 != null && (var11.body.contains("\"style\":\"LIVE\"") || var11.body.contains("watching"))) {
               return YouTubeLiveBridge.ResolveResult.ok(var12);
            }
         }
      }

      return !var7.contains("\"isLive\":false") && !var7.contains("\"isLiveNow\":false")
         ? YouTubeLiveBridge.ResolveResult.err("Live stream tidak ditemukan untuk target tersebut")
         : YouTubeLiveBridge.ResolveResult.err("Channel tidak sedang live");
   }

   private static String extractVideoIdFromUrlOrToken(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return null;
      }

      if (P_VIDEO_ID_DIRECT.matcher(var0).matches()) {
         return var0;
      }

      String var1 = extractFirstGroup(P_WATCH_PARAM, var0);
      return var1 != null ? var1 : extractFirstGroup(P_SHORT_OR_LIVE, var0);
   }

   private static String stripQueryAndTrailingSlash(String var0) {
      int var1 = var0.indexOf(63);
      String var2 = var1 >= 0 ? var0.substring(0, var1) : var0;
      int var3 = var2.indexOf(35);
      if (var3 >= 0) {
         var2 = var2.substring(0, var3);
      }

      while (var2.endsWith("/")) {
         var2 = var2.substring(0, var2.length() - 1);
      }

      return var2;
   }

   private String extractBestContinuation(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         int var2 = var1.indexOf("\"Live chat\"");
         if (var2 >= 0) {
            int var3 = Math.max(0, var2 - 120);
            int var4 = Math.min(var1.length(), var2 + 650);
            Matcher var5 = P_CONT_TOKEN.matcher(var1.substring(var3, var4));
            if (var5.find()) {
               return var5.group(1);
            }
         }

         int var6 = var1.indexOf("\"liveChatRenderer\"");
         if (var6 >= 0) {
            int var7 = Math.min(var1.length(), var6 + 1800);
            Matcher var8 = P_CONT_TOKEN.matcher(var1.substring(var6, var7));
            if (var8.find()) {
               return var8.group(1);
            }
         }

         return extractFirstGroup(P_CONT_TOKEN, var1);
      } else {
         return null;
      }
   }

   private void parseInitialMetrics(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         String var2 = extractFirstGroup(P_VIEWER_TEXT, var1);
         if (var2 == null) {
            var2 = extractFirstGroup(P_WATCHING_NOW, var1);
         }

         if (var2 != null) {
            long var3 = parseNumericText(var2);
            if (var3 > 0L) {
               this.pipeline.metrics().setYouTubeViewers(var3);
            }
         }

         String var6 = extractFirstGroup(P_LIKE_COUNT, var1);
         if (var6 != null) {
            long var4 = parseNumericText(var6);
            if (var4 > 0L) {
               this.pipeline.metrics().setYouTubeLikes(var4);
            }
         }
      }
   }

   private JsonObject fetchLiveChat(String var1, String var2, String var3) throws Exception {
      JsonObject var4 = new JsonObject();
      var4.addProperty("clientName", "WEB");
      var4.addProperty("clientVersion", var2);
      JsonObject var5 = new JsonObject();
      var5.add("client", var4);
      JsonObject var6 = new JsonObject();
      var6.add("context", var5);
      var6.addProperty("continuation", var3);
      String var7 = "https://www.youtube.com/youtubei/v1/live_chat/get_live_chat?key=" + var1;
      String var8 = this.httpPostJson(var7, var6.toString());
      if (var8 != null && !var8.isEmpty()) {
         JsonElement var9 = JsonParser.parseString(var8);
         return var9.isJsonObject() ? var9.getAsJsonObject() : null;
      } else {
         return null;
      }
   }

   private void pollUpdatedMetadata(String var1, String var2, String var3) {
      try {
         JsonObject var4 = new JsonObject();
         var4.addProperty("clientName", "WEB");
         var4.addProperty("clientVersion", var2);
         JsonObject var5 = new JsonObject();
         var5.add("client", var4);
         JsonObject var6 = new JsonObject();
         var6.add("context", var5);
         var6.addProperty("videoId", var3);
         String var7 = "https://www.youtube.com/youtubei/v1/updated_metadata?key=" + var1;
         String var8 = this.httpPostJson(var7, var6.toString());
         if (var8 == null || var8.isEmpty()) {
            return;
         }

         JsonElement var9 = JsonParser.parseString(var8);
         if (!var9.isJsonObject()) {
            return;
         }

         JsonObject var10 = var9.getAsJsonObject();
         JsonArray var11 = var10.has("actions") && var10.get("actions").isJsonArray() ? var10.getAsJsonArray("actions") : null;
         if (var11 == null) {
            return;
         }

         for (JsonElement var13 : var11) {
            if (var13.isJsonObject()) {
               JsonObject var14 = var13.getAsJsonObject();
               if (var14.has("updateViewershipAction") && var14.get("updateViewershipAction").isJsonObject()) {
                  String var15 = extractRunsOrSimpleText(var14.getAsJsonObject("updateViewershipAction").getAsJsonObject("viewCount"));
                  if (var15.isEmpty() && var14.getAsJsonObject("updateViewershipAction").has("viewCount")) {
                     JsonObject var16 = var14.getAsJsonObject("updateViewershipAction").getAsJsonObject("viewCount");
                     if (var16.has("videoViewCountRenderer") && var16.get("videoViewCountRenderer").isJsonObject()) {
                        JsonObject var17 = var16.getAsJsonObject("videoViewCountRenderer");
                        var15 = extractRunsOrSimpleText(var17.get("originalViewCount"));
                        if (var15.isEmpty()) {
                           var15 = extractRunsOrSimpleText(var17.get("viewCount"));
                        }
                     }
                  }

                  long var22 = parseNumericText(var15);
                  if (var22 >= 0L && !var15.isEmpty()) {
                     this.pipeline.metrics().setYouTubeViewers(var22);
                  }
               }

               if (var14.has("updateToggleButtonTextAction") && var14.get("updateToggleButtonTextAction").isJsonObject()) {
                  JsonObject var21 = var14.getAsJsonObject("updateToggleButtonTextAction");
                  String var23 = var21.has("buttonId") ? var21.get("buttonId").getAsString() : "";
                  if (var23.contains("LIKE") || var21.has("defaultText")) {
                     String var24 = extractRunsOrSimpleText(var21.get("defaultText"));
                     long var18 = parseCompactOrDigits(var24);
                     if (var18 > 0L) {
                        this.pipeline.metrics().setYouTubeLikes(var18);
                     }
                  }
               }
            }
         }
      } catch (Throwable var20) {
      }
   }

   private long processLiveChatResponse(JsonObject var1) {
      JsonObject var2 = getObj(getObj(var1, "continuationContents"), "liveChatContinuation");
      if (var2 == null) {
         return 2500L;
      }

      JsonArray var3 = var2.has("actions") && var2.get("actions").isJsonArray() ? var2.getAsJsonArray("actions") : null;
      if (var3 != null) {
         for (JsonElement var5 : var3) {
            if (var5.isJsonObject()) {
               JsonObject var6 = var5.getAsJsonObject();
               JsonObject var7 = getObj(var6, "addChatItemAction");
               if (var7 != null && var7.has("item") && var7.get("item").isJsonObject()) {
                  this.dispatchChatRenderer(var7.getAsJsonObject("item"));
               }
            }
         }
      }

      JsonArray var10 = var2.has("continuations") && var2.get("continuations").isJsonArray() ? var2.getAsJsonArray("continuations") : null;
      if (var10 != null) {
         for (JsonElement var12 : var10) {
            if (var12.isJsonObject()) {
               JsonObject var13 = var12.getAsJsonObject();
               JsonObject var8 = getObj(var13, "timedContinuationData");
               if (var8 != null && var8.has("timeoutMs")) {
                  return var8.get("timeoutMs").getAsLong();
               }

               JsonObject var9 = getObj(var13, "invalidationContinuationData");
               if (var9 != null && var9.has("timeoutMs")) {
                  return var9.get("timeoutMs").getAsLong();
               }
            }
         }
      }

      return 2200L;
   }

   private String extractNextContinuation(JsonObject var1) {
      JsonObject var2 = getObj(getObj(var1, "continuationContents"), "liveChatContinuation");
      if (var2 != null && var2.has("continuations") && var2.get("continuations").isJsonArray()) {
         for (JsonElement var5 : var2.getAsJsonArray("continuations")) {
            if (var5.isJsonObject()) {
               JsonObject var6 = var5.getAsJsonObject();
               String[] var7 = new String[]{
                  "invalidationContinuationData", "timedContinuationData", "reloadContinuationData", "liveChatReplayContinuationData"
               };

               for (String var11 : var7) {
                  JsonObject var12 = getObj(var6, var11);
                  if (var12 != null && var12.has("continuation")) {
                     return var12.get("continuation").getAsString();
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void dispatchChatRenderer(JsonObject var1) {
      if (var1.has("liveChatTextMessageRenderer") && var1.get("liveChatTextMessageRenderer").isJsonObject()) {
         JsonObject var14 = var1.getAsJsonObject("liveChatTextMessageRenderer");
         String var17 = getStr(var14, "id");
         String var20 = extractRunsOrSimpleText(var14.get("authorName"));
         String var23 = extractRunsOrSimpleText(var14.get("message"));
         String var25 = extractAuthorPhotoUrl(var14.get("authorPhoto"));
         PlatformRoleKind var26 = resolveYouTubeRole(var14.get("authorBadges"));
         if (!var20.isEmpty() && !var23.isEmpty()) {
            IncomingChatMessage var27 = IncomingChatMessage.chat("yt-" + var17, StreamPlatform.YOUTUBE, var20, var20, var23, var26, var26.badgeText, var25);
            this.pipeline.submitChat(var27);
            StreamBridgeManager.get().processChatCommand(var27);
         }
      } else if (var1.has("liveChatPaidMessageRenderer") && var1.get("liveChatPaidMessageRenderer").isJsonObject()) {
         JsonObject var13 = var1.getAsJsonObject("liveChatPaidMessageRenderer");
         String var16 = getStr(var13, "id");
         String var19 = extractRunsOrSimpleText(var13.get("authorName"));
         String var22 = extractRunsOrSimpleText(var13.get("purchaseAmountText"));
         String var24 = extractRunsOrSimpleText(var13.get("message"));
         String var7 = extractAuthorPhotoUrl(var13.get("authorPhoto"));
         long var8 = estimateIdrIfRupiah(var22);
         if (var8 > 0L) {
            this.pipeline.metrics().addDonationIdr(var8);
         }

         this.pipeline
            .submitAlert(
               new StreamAlertEvent(
                  "yt-sc-" + var16,
                  StreamAlertEvent.AlertKind.SUPERCHAT,
                  StreamPlatform.YOUTUBE,
                  var19,
                  var22,
                  parseDoubleAmount(var22),
                  detectCurrency(var22),
                  "SuperChat",
                  1,
                  var24,
                  System.currentTimeMillis()
               )
            );
         String var10 = var24.isEmpty() ? "SuperChat " + var22 : "[" + var22 + "] " + var24;
         IncomingChatMessage var11 = new IncomingChatMessage(
            "yt-" + var16,
            StreamPlatform.YOUTUBE,
            var19,
            var19,
            var10,
            var10,
            PlatformRoleKind.DONOR,
            "SUPERCHAT",
            System.currentTimeMillis(),
            var22,
            parseDoubleAmount(var22),
            detectCurrency(var22),
            var7
         );
         this.pipeline.submitChat(var11);
         if (!var24.isEmpty()) {
            StreamBridgeManager.get()
               .processChatCommand(
                  new IncomingChatMessage(
                     "yt-" + var16,
                     StreamPlatform.YOUTUBE,
                     var19,
                     var19,
                     var24,
                     var24,
                     PlatformRoleKind.DONOR,
                     "SUPERCHAT",
                     System.currentTimeMillis(),
                     var22,
                     parseDoubleAmount(var22),
                     detectCurrency(var22),
                     var7
                  )
               );
         }
      } else if (var1.has("liveChatPaidStickerRenderer") && var1.get("liveChatPaidStickerRenderer").isJsonObject()) {
         JsonObject var12 = var1.getAsJsonObject("liveChatPaidStickerRenderer");
         String var15 = getStr(var12, "id");
         String var18 = extractRunsOrSimpleText(var12.get("authorName"));
         String var21 = extractRunsOrSimpleText(var12.get("purchaseAmountText"));
         this.pipeline
            .submitAlert(
               new StreamAlertEvent(
                  "yt-stk-" + var15,
                  StreamAlertEvent.AlertKind.SUPERCHAT,
                  StreamPlatform.YOUTUBE,
                  var18,
                  var21,
                  parseDoubleAmount(var21),
                  detectCurrency(var21),
                  "Super Sticker",
                  1,
                  "Mengirim Super Sticker",
                  System.currentTimeMillis()
               )
            );
      } else {
         if (var1.has("liveChatMembershipItemRenderer") && var1.get("liveChatMembershipItemRenderer").isJsonObject()) {
            JsonObject var2 = var1.getAsJsonObject("liveChatMembershipItemRenderer");
            String var3 = getStr(var2, "id");
            String var4 = extractRunsOrSimpleText(var2.get("authorName"));
            String var5 = extractAuthorPhotoUrl(var2.get("authorPhoto"));
            String var6 = extractRunsOrSimpleText(var2.get("headerSubtext"));
            if (var6.isEmpty()) {
               var6 = "Bergabung sebagai Member!";
            }

            this.pipeline
               .submitAlert(
                  new StreamAlertEvent(
                     "yt-mem-" + var3,
                     StreamAlertEvent.AlertKind.MEMBERSHIP,
                     StreamPlatform.YOUTUBE,
                     var4,
                     "Member",
                     0.0,
                     "",
                     "Membership",
                     1,
                     var6,
                     System.currentTimeMillis()
                  )
               );
            this.pipeline.submitChat(IncomingChatMessage.chat("yt-" + var3, StreamPlatform.YOUTUBE, var4, var4, var6, PlatformRoleKind.SUB, "MEMBER", var5));
         }
      }
   }

   private static PlatformRoleKind resolveYouTubeRole(JsonElement var0) {
      if (var0 != null && var0.isJsonArray()) {
         PlatformRoleKind var1 = PlatformRoleKind.VIEWER;

         for (JsonElement var3 : var0.getAsJsonArray()) {
            if (var3.isJsonObject()) {
               JsonObject var4 = getObj(var3.getAsJsonObject(), "liveChatAuthorBadgeRenderer");
               if (var4 != null) {
                  String var5 = getStr(getObj(var4, "icon"), "iconType").toUpperCase(Locale.ROOT);
                  String var6 = getStr(var4, "tooltip").toLowerCase(Locale.ROOT);
                  PlatformRoleKind var7 = PlatformRoleKind.VIEWER;
                  if (var5.contains("OWNER") || var6.contains("owner")) {
                     var7 = PlatformRoleKind.HOST;
                  } else if (var5.contains("MODERATOR") || var6.contains("moderator")) {
                     var7 = PlatformRoleKind.MOD;
                  } else if (var4.has("customThumbnail") || var6.contains("member") || var6.contains("sponsor")) {
                     var7 = PlatformRoleKind.SUB;
                  }

                  if (var7.priority > var1.priority) {
                     var1 = var7;
                  }
               }
            }
         }

         return var1;
      } else {
         return PlatformRoleKind.VIEWER;
      }
   }

   private static String extractRunsOrSimpleText(JsonElement var0) {
      if (var0 == null || var0.isJsonNull()) {
         return "";
      }

      if (var0.isJsonPrimitive()) {
         return var0.getAsString();
      }

      if (!var0.isJsonObject()) {
         return "";
      }

      JsonObject var1 = var0.getAsJsonObject();
      if (var1.has("simpleText")) {
         return var1.get("simpleText").getAsString();
      }

      if (var1.has("runs") && var1.get("runs").isJsonArray()) {
         StringBuilder var2 = new StringBuilder();

         for (JsonElement var4 : var1.getAsJsonArray("runs")) {
            if (var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               if (var5.has("text")) {
                  var2.append(var5.get("text").getAsString());
               } else if (var5.has("emoji") && var5.get("emoji").isJsonObject()) {
                  JsonObject var6 = var5.getAsJsonObject("emoji");
                  if (var6.has("shortcuts") && var6.get("shortcuts").isJsonArray() && var6.getAsJsonArray("shortcuts").size() > 0) {
                     var2.append(var6.getAsJsonArray("shortcuts").get(0).getAsString());
                  } else if (var6.has("emojiId")) {
                     var2.append(var6.get("emojiId").getAsString());
                  }
               }
            }
         }

         return var2.toString().trim();
      } else {
         return "";
      }
   }

   private static String extractAuthorPhotoUrl(JsonElement var0) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var1 = var0.getAsJsonObject();
         if (var1.has("thumbnails") && var1.get("thumbnails").isJsonArray()) {
            JsonArray var2 = var1.getAsJsonArray("thumbnails");

            for (int var3 = var2.size() - 1; var3 >= 0; var3--) {
               JsonElement var4 = var2.get(var3);
               if (var4 != null && var4.isJsonObject()) {
                  String var5 = getStr(var4.getAsJsonObject(), "url");
                  if (var5.startsWith("//")) {
                     return "https:" + var5;
                  }

                  if (var5.startsWith("http://") || var5.startsWith("https://")) {
                     return var5;
                  }
               }
            }
         }

         String var6 = getStr(var1, "url");
         if (var6.startsWith("//")) {
            return "https:" + var6;
         } else {
            return !var6.startsWith("http://") && !var6.startsWith("https://") ? "" : var6;
         }
      } else {
         return "";
      }
   }

   private YouTubeLiveBridge.HttpResult httpGetDetailed(String var1) throws Exception {
      HttpRequest var2 = HttpRequest.newBuilder(URI.create(var1))
         .timeout(Duration.ofMillis(5000L))
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
         .header("Accept", "*/*")
         .header("Accept-Language", "en-US,en;q=0.9,id;q=0.8")
         .header("Cookie", "CONSENT=YES+cb.20210328-17-p0.en+FX+471;")
         .GET()
         .build();
      HttpResponse var3 = this.http.send(var2, BodyHandlers.ofString(StandardCharsets.UTF_8));
      String var4 = var3.body() == null ? "" : (String)var3.body();
      String var5 = var3.uri() != null ? var3.uri().toString() : var1;
      Nebula.LOG.info("[Nebula-Bridge] [YouTube] GET {} -> HTTP {} (len={}, final={})", new Object[]{var1, var3.statusCode(), var4.length(), var5});
      return new YouTubeLiveBridge.HttpResult(var3.statusCode(), var4, var5);
   }

   private String httpPostJson(String var1, String var2) throws Exception {
      HttpRequest var3 = HttpRequest.newBuilder(URI.create(var1))
         .timeout(Duration.ofMillis(8000L))
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
         .header("Accept", "*/*")
         .header("Content-Type", "application/json")
         .header("Origin", "https://www.youtube.com")
         .header("Cookie", "CONSENT=YES+cb.20210328-17-p0.en+FX+471;")
         .POST(BodyPublishers.ofString(var2, StandardCharsets.UTF_8))
         .build();
      HttpResponse var4 = this.http.send(var3, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (var4.statusCode() != 200) {
         Nebula.LOG.warn("[Nebula-Bridge] [YouTube] POST {} -> HTTP {}", new Object[]{var1, var4.statusCode()});
      }

      return var4.statusCode() == 200 ? (String)var4.body() : null;
   }

   private static String extractFirstGroup(Pattern var0, String var1) {
      if (var1 != null && !var1.isEmpty()) {
         Matcher var2 = var0.matcher(var1);
         return var2.find() ? var2.group(1) : null;
      } else {
         return null;
      }
   }

   private static JsonObject getObj(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) && var0.get(var1).isJsonObject() ? var0.getAsJsonObject(var1) : null;
   }

   private static String getStr(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) && var0.get(var1).isJsonPrimitive() ? var0.get(var1).getAsString() : "";
   }

   private static long parseNumericText(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.replaceAll("[^0-9]", "");
         if (var1.isEmpty()) {
            return 0L;
         }

         try {
            return Long.parseLong(var1);
         } catch (NumberFormatException var3) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static long parseCompactOrDigits(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.trim().toUpperCase(Locale.ROOT).replace(",", ".");

         try {
            if (var1.endsWith("K")) {
               return Math.round(Double.parseDouble(var1.substring(0, var1.length() - 1).replaceAll("[^0-9.]", "")) * 1000.0);
            }

            if (var1.endsWith("M")) {
               return Math.round(Double.parseDouble(var1.substring(0, var1.length() - 1).replaceAll("[^0-9.]", "")) * 1000000.0);
            }
         } catch (Throwable var3) {
         }

         return parseNumericText(var0);
      } else {
         return 0L;
      }
   }

   private static double parseDoubleAmount(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.replaceAll("[^0-9.,]", "");
         if (var1.isEmpty()) {
            return 0.0;
         }

         if (var1.indexOf(46) >= 0 && var1.indexOf(44) < 0 && var1.length() - var1.lastIndexOf(46) == 4) {
            var1 = var1.replace(".", "");
         } else {
            var1 = var1.replace(",", "");
         }

         try {
            return Double.parseDouble(var1);
         } catch (NumberFormatException var3) {
            return 0.0;
         }
      } else {
         return 0.0;
      }
   }

   private static String detectCurrency(String var0) {
      if (var0 == null) {
         return "";
      } else {
         String var1 = var0.toUpperCase(Locale.ROOT);
         if (var1.contains("RP") || var1.contains("IDR")) {
            return "IDR";
         } else {
            return var1.contains("$") ? "USD" : "";
         }
      }
   }

   private static long estimateIdrIfRupiah(String var0) {
      return "IDR".equals(detectCurrency(var0)) ? parseNumericText(var0) : 0L;
   }

   private static String safeShortError(Throwable var0) {
      String var1 = var0.getMessage();
      if (var1 != null && !var1.isEmpty()) {
         return var1.length() > 48 ? var1.substring(0, 48) + "..." : var1;
      } else {
         return var0.getClass().getSimpleName();
      }
   }

   private static void sleepQuiet(long var0) throws InterruptedException {
      if (var0 > 0L) {
         Thread.sleep(var0);
      }
   }

   private static final class HttpResult {
      final int statusCode;
      final String body;
      final String finalUri;

      HttpResult(int var1, String var2, String var3) {
         this.statusCode = var1;
         this.body = var2;
         this.finalUri = var3;
      }
   }

   private static final class ResolveResult {
      final String videoId;
      final String errorReason;

      private ResolveResult(String var1, String var2) {
         this.videoId = var1;
         this.errorReason = var2;
      }

      static YouTubeLiveBridge.ResolveResult ok(String var0) {
         return new YouTubeLiveBridge.ResolveResult(var0, "");
      }

      static YouTubeLiveBridge.ResolveResult err(String var0) {
         return new YouTubeLiveBridge.ResolveResult("", var0);
      }
   }
}
