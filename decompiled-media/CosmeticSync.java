package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.util.Http;
import Dev.lyricszymu.util.Http.Response;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.class_310;

public final class CosmeticSync {
   private static final String TOPIC = "https://ntfy.sh/lyricszymu-cosmetics-v1-7f3a9c";
   private static final Pattern WORN_OK = Pattern.compile("[a-z0-9_]{1,40}");
   private static final Pattern MSG_ID_OK = Pattern.compile("[0-9a-f]{32}");
   private static final Pattern MSG_WORN_OK = Pattern.compile("[a-z0-9_,]{1,220}");
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu cosmetics");
      var1.setDaemon(true);
      return var1;
   });
   private static final Map<UUID, String> others = new ConcurrentHashMap<>();
   private static final ExecutorService SEND = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu cosmetics send");
      var1.setDaemon(true);
      return var1;
   });
   private static volatile boolean busy;
   private static volatile boolean sending;
   private static volatile String sent = null;
   private static long sentAt;
   private static long readAt;
   private static long checkAt;
   private static String pending;
   private static long pendingAt;
   private static volatile boolean live;
   private static volatile boolean liveStarted;

   private CosmeticSync() {
   }

   public static String of(UUID var0) {
      return others.getOrDefault(var0, "none");
   }

   public static void tick(class_310 var0) {
      LZConfig var1 = ConfigManager.get();
      if (var0.field_1724 != null && var0.field_1687 != null && var1.enabled) {
         long var2 = System.currentTimeMillis();
         if (var2 - checkAt >= 2000L) {
            checkAt = var2;
            UUID var4 = var0.method_1548().method_44717();
            startLive(var4);
            StringBuilder var5 = new StringBuilder();

            for (String var7 : var1.worn()) {
               if (var7 != null && WORN_OK.matcher(var7).matches()) {
                  if (var5.length() > 0) {
                     var5.append(',');
                  }

                  var5.append(var7);
               }
            }

            String var9 = var5.length() == 0 ? "none" : var5.toString();
            if (var4 != null && (!var9.equals(sent) || var2 - sentAt > 18000000L)) {
               if (!var9.equals(pending)) {
                  pending = var9;
                  pendingAt = var2;
                  return;
               }

               if (var2 - pendingAt >= 250L && !sending) {
                  sending = true;
                  sentAt = var2;
                  String var10 = var9;
                  String var8 = var4.toString().replace("-", "");
                  SEND.execute(
                     () -> {
                        try {
                           Response var2x = Http.send(
                              "POST", "https://ntfy.sh/lyricszymu-cosmetics-v1-7f3a9c", Map.of("Content-Type", "text/plain"), "lz1 " + var8 + " " + var10
                           );
                           if (var2x.code() == 200) {
                              sent = var10;
                           }
                        } catch (Throwable var6) {
                           LyricsZymu.LOG.info("[LyricsZymu] Could not share the cosmetic: {}", var6.toString());
                        } finally {
                           sending = false;
                        }
                     }
                  );
               }
            }

            if (!busy && var2 - readAt > (live ? 60000L : 5000L)) {
               readAt = var2;
               busy = true;
               EXEC.execute(() -> {
                  try {
                     read(var4);
                  } finally {
                     busy = false;
                  }
               });
            }
         }
      }
   }

   private static synchronized void startLive(UUID var0) {
      if (!liveStarted && var0 != null) {
         liveStarted = true;
         Thread var1 = new Thread(
            () -> {
               HttpClient var1x = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
               long var2 = 2000L;

               while (true) {
                  try {
                     HttpRequest var4 = HttpRequest.newBuilder(URI.create("https://ntfy.sh/lyricszymu-cosmetics-v1-7f3a9c/json?since=12h"))
                        .header("User-Agent", "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)")
                        .GET()
                        .build();
                     HttpResponse var5 = var1x.send(var4, BodyHandlers.ofLines());
                     if (var5.statusCode() == 200) {
                        live = true;
                        var2 = 2000L;
                        ((Stream)var5.body()).forEach(var1xx -> take(var1xx, var0));
                     }
                  } catch (Throwable var11) {
                  } finally {
                     live = false;
                  }

                  try {
                     Thread.sleep(var2);
                  } catch (InterruptedException var10) {
                     return;
                  }

                  var2 = Math.min(60000L, var2 * 2L);
               }
            },
            "LyricsZymu cosmetics live"
         );
         var1.setDaemon(true);
         var1.start();
      }
   }

   private static void take(String var0, UUID var1) {
      try {
         if (var0 == null || var0.isBlank()) {
            return;
         }

         JsonObject var2 = JsonParser.parseString(var0).getAsJsonObject();
         if (!var2.has("event") || !"message".equals(var2.get("event").getAsString()) || !var2.has("message")) {
            return;
         }

         String[] var3 = var2.get("message").getAsString().trim().split(" ");
         if (var3.length != 3 || !var3[0].equals("lz1") || !MSG_ID_OK.matcher(var3[1]).matches() || !MSG_WORN_OK.matcher(var3[2]).matches()) {
            return;
         }

         UUID var4 = UUID.fromString(var3[1].replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})", "$1-$2-$3-$4-$5"));
         if (var4.equals(var1)) {
            return;
         }

         if ("none".equals(var3[2])) {
            others.remove(var4);
         } else {
            others.put(var4, var3[2]);
         }
      } catch (Throwable var5) {
      }
   }

   private static void read(UUID var0) {
      try {
         Response var1 = Http.get("https://ntfy.sh/lyricszymu-cosmetics-v1-7f3a9c/json?poll=1&since=12h", null);
         if (var1.code() != 200) {
            return;
         }

         ConcurrentHashMap var2 = new ConcurrentHashMap();

         for (String var6 : var1.body().split("\n")) {
            if (!var6.isBlank()) {
               JsonObject var7 = JsonParser.parseString(var6).getAsJsonObject();
               if (var7.has("event") && "message".equals(var7.get("event").getAsString()) && var7.has("message")) {
                  String[] var8 = var7.get("message").getAsString().trim().split(" ");
                  if (var8.length == 3 && var8[0].equals("lz1") && MSG_ID_OK.matcher(var8[1]).matches() && MSG_WORN_OK.matcher(var8[2]).matches()) {
                     UUID var9 = UUID.fromString(var8[1].replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})", "$1-$2-$3-$4-$5"));
                     if (!var9.equals(var0)) {
                        var2.put(var9, var8[2]);
                     }
                  }
               }
            }
         }

         var2.values().removeIf("none"::equals);
         others.keySet().retainAll(var2.keySet());
         others.putAll(var2);
      } catch (Throwable var10) {
      }
   }
}
