package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;

public final class ZymuLiveReqBridgeStore {
   public static final String BRIDGE_BADGE_LABEL = "[YT Bridge]";
   public static final String YT_BRIDGE_CLIENT = "YT Bridge";
   private static final long REQUEST_TTL_MS = 60000L;
   private static final ZymuLiveReqBridgeStore INSTANCE = new ZymuLiveReqBridgeStore();
   private final AtomicLong requestSeq = new AtomicLong(1L);
   private final ConcurrentHashMap<String, ZymuLiveReqBridgeStore.PendingLiveReq> pendingRequests = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Long> acceptedRequests = new ConcurrentHashMap<>();

   private ZymuLiveReqBridgeStore() {
   }

   public static ZymuLiveReqBridgeStore get() {
      return INSTANCE;
   }

   public static boolean isYtBridgeLiveReqTrack(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return false;
      } else if ("YT Bridge".equalsIgnoreCase(var0.activeStreamClient)) {
         return true;
      } else {
         return var0.id != null && var0.id.startsWith("ytbridge-")
            ? true
            : var0.bridgeRecommended && var0.ytVideoId != null && !var0.ytVideoId.isBlank() && "YT Music".equalsIgnoreCase(var0.platform);
      }
   }

   public String beginRequest(String var1, String var2, String var3) {
      return this.beginRequest(var1, var2, var3, "");
   }

   public String beginRequest(String var1, String var2, String var3, String var4) {
      this.pruneExpiredRequests();
      String var5 = var1 == null ? "" : var1.trim();
      String var6 = var2 == null ? "" : var2.trim();
      String var7 = var3 == null ? "" : var3.trim();
      String var8 = var4 == null ? "" : var4.trim();
      String var9 = "lreq-" + System.currentTimeMillis() + "-" + this.requestSeq.getAndIncrement();
      ZymuLiveReqBridgeStore.PendingLiveReq var10 = new ZymuLiveReqBridgeStore.PendingLiveReq(var9, var5, var6, var7, var8, System.currentTimeMillis());
      this.pendingRequests.put(var9, var10);
      return var9;
   }

   public void cancelRequest(String var1) {
      if (var1 != null && !var1.isBlank()) {
         ZymuLiveReqBridgeStore.PendingLiveReq var2 = this.pendingRequests.remove(var1.trim());
         if (var2 != null && !var2.future.isDone()) {
            var2.future.cancel(true);
         }
      }
   }

   public int pendingCount() {
      this.pruneExpiredRequests();
      return this.pendingRequests.size();
   }

   public boolean isValidPendingOrRecentRequest(String var1) {
      if (var1 != null && !var1.isBlank()) {
         this.pruneExpiredRequests();
         String var2 = var1.trim();
         ZymuLiveReqBridgeStore.PendingLiveReq var3 = this.pendingRequests.get(var2);
         if (var3 != null && System.currentTimeMillis() - var3.createdAtMs <= 60000L) {
            return true;
         }

         Long var4 = this.acceptedRequests.get(var2);
         return var4 != null && System.currentTimeMillis() - var4 <= 60000L;
      } else {
         return false;
      }
   }

   public ZymuLiveReqBridgeStore.LiveReqResolvedEvent awaitResolved(String var1, long var2) {
      if (var1 != null && !var1.isBlank()) {
         ZymuLiveReqBridgeStore.PendingLiveReq var4 = this.pendingRequests.get(var1.trim());
         if (var4 == null) {
            return null;
         }

         long var5 = System.currentTimeMillis() + Math.max(250L, var2);

         while (!var4.future.isDone()) {
            if (Thread.currentThread().isInterrupted()) {
               this.cancelRequest(var1);
               return null;
            }

            long var7 = var5 - System.currentTimeMillis();
            if (var7 <= 0L) {
               this.cancelRequest(var1);
               return null;
            }

            try {
               return var4.future.get(Math.min(100L, var7), TimeUnit.MILLISECONDS);
            } catch (TimeoutException var11) {
            } catch (Throwable var12) {
               this.cancelRequest(var1);
               return null;
            }
         }

         try {
            return var4.future.getNow(null);
         } catch (Throwable var10) {
            return null;
         }
      } else {
         return null;
      }
   }

   public ZymuLiveReqBridgeStore.AcceptResult acceptLiveReqResolvedJson(String var1) {
      if (var1 != null && !var1.isBlank()) {
         try {
            JsonElement var2 = JsonParser.parseString(var1.trim());
            if (!var2.isJsonObject()) {
               return new ZymuLiveReqBridgeStore.AcceptResult(false, "invalid_json_object", "", "", "");
            }

            JsonObject var3 = var2.getAsJsonObject();
            String var4 = strField(var3, "requestId", "request_id", "id");
            if (var4.isBlank()) {
               return new ZymuLiveReqBridgeStore.AcceptResult(false, "missing_request_id", "", "", "");
            }

            if (!this.isValidPendingOrRecentRequest(var4)) {
               Nebula.LOG.warn("[Nebula-Stream-LiveReqBridge] Tolak /bridge/live_req_resolved requestId tidak dikenal/kedaluwarsa: '{}'", var4);
               return new ZymuLiveReqBridgeStore.AcceptResult(false, "invalid_request_id", var4, "", "");
            }

            String var5 = strField(var3, "status", "result");
            if (var5.isBlank() && var3.has("ok") && var3.get("ok").isJsonPrimitive()) {
               var5 = boolField(var3, "ok") ? "ok" : "not_found";
            }

            String var6 = sanitizeField(strField(var3, "videoId", "video_id", "ytVideoId"));
            if (var5.isBlank()) {
               var5 = var6.isBlank() ? "not_found" : "ok";
            }

            String var7 = sanitizeField(strField(var3, "title", "track", "name"));
            String var8 = sanitizeField(strField(var3, "artist", "artistName", "author", "byline"));
            String var9 = sanitizeField(strField(var3, "requester", "viewer", "user"));
            String var10 = sanitizeField(strField(var3, "platformSource", "platform_source", "platform"));
            String var11 = sanitizeField(strField(var3, "thumbnailUrl", "thumbnail", "coverUrl", "cover_url", "artwork"));
            if (var11.isBlank() && !var6.isBlank()) {
               var11 = "https://i.ytimg.com/vi/" + var6 + "/hqdefault.jpg";
            }

            String var12 = sanitizeField(strField(var3, "requesterAvatarUrl", "requester_avatar_url", "avatarUrl", "avatar"));
            long var13 = parseDurationMs(var3);
            boolean var15 = boolField(var3, "prewarmed");
            String var16 = sanitizeField(strField(var3, "reason", "error", "message"));
            ZymuLiveReqBridgeStore.PendingLiveReq var17 = this.pendingRequests.remove(var4);
            this.acceptedRequests.put(var4, System.currentTimeMillis());
            if (var9.isBlank() && var17 != null) {
               var9 = var17.requester;
            }

            if (var10.isBlank() && var17 != null) {
               var10 = var17.platformSource;
            }

            if (var12.isBlank() && var17 != null) {
               var12 = var17.requesterAvatarUrl;
            }

            ZymuLiveReqBridgeStore.LiveReqResolvedEvent var18 = new ZymuLiveReqBridgeStore.LiveReqResolvedEvent(
               var5.toLowerCase(Locale.ROOT), var4, var9, var10, var6, var7, var8, var13, var11, var12, var15, var16, System.currentTimeMillis()
            );
            if (var17 != null && !var17.future.isDone()) {
               var17.future.complete(var18);
            }

            Nebula.LOG
               .info(
                  "[LyricsZymu-LiveReqBridge] Terima /bridge/live_req_resolved reqId='{}', status='{}', videoId='{}', title='{}', prewarmed={}",
                  new Object[]{var4, var18.status(), var6, var7, var15}
               );
            return new ZymuLiveReqBridgeStore.AcceptResult(true, "", var4, var18.status(), var6);
         } catch (Throwable var19) {
            Nebula.LOG.warn("[LyricsZymu-LiveReqBridge] Gagal parse /bridge/live_req_resolved: {}", var19.toString());
            return new ZymuLiveReqBridgeStore.AcceptResult(false, "parse_error", "", "", "");
         }
      } else {
         return new ZymuLiveReqBridgeStore.AcceptResult(false, "empty_payload", "", "", "");
      }
   }

   public static NativeAudioPlayer.NativeTrack toNativeTrack(ZymuLiveReqBridgeStore.LiveReqResolvedEvent var0, String var1) {
      if (var0 != null && var0.isOk()) {
         String var2 = var0.videoId().trim();
         String var3 = var0.title() != null && !var0.title().isBlank()
            ? var0.title().trim()
            : (var1 != null && !var1.isBlank() ? var1.trim() : "Track " + var2);
         String var4 = var0.artist() != null && !var0.artist().isBlank() ? var0.artist().trim() : "YouTube Music";
         String var5 = var0.thumbnailUrl() != null && !var0.thumbnailUrl().isBlank()
            ? var0.thumbnailUrl().trim()
            : "https://i.ytimg.com/vi/" + var2 + "/hqdefault.jpg";
         String var6 = "https://music.youtube.com/watch?v=" + var2;
         NativeAudioPlayer.NativeTrack var7 = new NativeAudioPlayer.NativeTrack(
            "ytbridge-" + var2, "YT Music", var3, var4, "YouTube Music", Math.max(0L, var0.durationMs()), "", null, var5, var6, "", var2, false
         );
         var7.streamOnly = true;
         var7.bridgeRecommended = true;
         var7.activeStreamProvider = "youtube";
         var7.activeStreamVideoId = var2;
         var7.activeStreamClient = "YT Bridge";
         var7.requestQuery = var1 != null && !var1.isBlank() ? var1.trim() : (var4 + " " + var3).trim();
         return var7;
      } else {
         return null;
      }
   }

   private void pruneExpiredRequests() {
      long var1 = System.currentTimeMillis();
      Iterator var3 = this.pendingRequests.entrySet().iterator();

      while (var3.hasNext()) {
         Entry var4 = (Entry)var3.next();
         ZymuLiveReqBridgeStore.PendingLiveReq var5 = (ZymuLiveReqBridgeStore.PendingLiveReq)var4.getValue();
         if (var5 == null || var1 - var5.createdAtMs > 60000L) {
            var3.remove();
            if (var5 != null && !var5.future.isDone()) {
               var5.future.cancel(true);
            }
         }
      }

      Iterator var6 = this.acceptedRequests.entrySet().iterator();

      while (var6.hasNext()) {
         Entry var7 = (Entry)var6.next();
         if (var7.getValue() == null || var1 - (Long)var7.getValue() > 60000L) {
            var6.remove();
         }
      }
   }

   private static long parseDurationMs(JsonObject var0) {
      if (var0 == null) {
         return 0L;
      }

      for (String var4 : new String[]{"durationMs", "duration_ms", "DurationMs"}) {
         if (var0.has(var4) && !var0.get(var4).isJsonNull() && var0.get(var4).isJsonPrimitive()) {
            try {
               return Math.max(0L, var0.get(var4).getAsLong());
            } catch (Throwable var7) {
            }
         }
      }

      if (var0.has("duration") && !var0.get("duration").isJsonNull() && var0.get("duration").isJsonPrimitive()) {
         try {
            double var8 = var0.get("duration").getAsDouble();
            return var8 > 10000.0 ? Math.round(var8) : Math.round(var8 * 1000.0);
         } catch (Throwable var6) {
         }
      }

      return 0L;
   }

   private static boolean boolField(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull() && var0.get(var1).isJsonPrimitive()) {
         try {
            return var0.get(var1).getAsBoolean();
         } catch (Throwable var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String strField(JsonObject var0, String... var1) {
      if (var0 != null && var1 != null) {
         for (String var5 : var1) {
            if (var5 != null && var0.has(var5) && !var0.get(var5).isJsonNull() && var0.get(var5).isJsonPrimitive()) {
               try {
                  String var6 = var0.get(var5).getAsString();
                  if (var6 != null && !var6.isBlank()) {
                     return var6.trim();
                  }
               } catch (Throwable var7) {
               }
            }
         }

         return "";
      } else {
         return "";
      }
   }

   private static String sanitizeField(String var0) {
      return var0 != null && !var0.isBlank() ? var0.replaceAll("[\\r\\n\\t]+", " ").replaceAll("\\s+", " ").trim() : "";
   }

   public record AcceptResult(boolean accepted, String error, String requestId, String status, String videoId) {
   }

   public record LiveReqResolvedEvent(
      String status,
      String requestId,
      String requester,
      String platformSource,
      String videoId,
      String title,
      String artist,
      long durationMs,
      String thumbnailUrl,
      String requesterAvatarUrl,
      boolean prewarmed,
      String reason,
      long receivedAtMs
   ) {
      public boolean isOk() {
         return "ok".equalsIgnoreCase(this.status) && this.videoId != null && !this.videoId.isBlank();
      }

      public boolean isNotFound() {
         return "not_found".equalsIgnoreCase(this.status);
      }
   }

   private static final class PendingLiveReq {
      final String requestId;
      final String query;
      final String requester;
      final String platformSource;
      final String requesterAvatarUrl;
      final long createdAtMs;
      final CompletableFuture<ZymuLiveReqBridgeStore.LiveReqResolvedEvent> future = new CompletableFuture<>();

      PendingLiveReq(String var1, String var2, String var3, String var4, String var5, long var6) {
         this.requestId = var1;
         this.query = var2 == null ? "" : var2;
         this.requester = var3 == null ? "" : var3;
         this.platformSource = var4 == null ? "" : var4;
         this.requesterAvatarUrl = var5 == null ? "" : var5;
         this.createdAtMs = var6;
      }
   }
}
