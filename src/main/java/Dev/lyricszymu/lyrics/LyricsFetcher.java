package Dev.lyricszymu.lyrics;

import Dev.lyricszymu.media.TitleCleaner;
import Dev.lyricszymu.util.Http;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.lang.Character.UnicodeScript;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LyricsFetcher {
   private static final Pattern LRC = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d+))?\\]");
   private static final long MAX_DURATION_DIFF_MS = 2500L;
   private static final ExecutorService POOL = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-Search");
      var1.setDaemon(true);
      return var1;
   });
   private static final Pattern SPEED = Pattern.compile("(?i)\\b(sped\\s*up|speed\\s*up|slowed(\\s*(down|\\+|and|&)?\\s*reverb)?|nightcore|daycore)\\b");
   private static final Pattern REMIX = Pattern.compile("(?i)\\b(remix|rmx|bootleg|mashup|flip|vip mix)\\b");
   private static final ThreadLocal<Double> MAX_DIFF = ThreadLocal.withInitial(() -> 2.5);
   private static final String MXM = "https://apic-desktop.musixmatch.com/ws/1.1/";
   private static final Map<String, String> MXM_HEADERS = Map.of("authority", "apic-desktop.musixmatch.com", "cookie", "AWSELBCORS=0; AWSELB=0");
   private static volatile String mxmToken;
   private static volatile long mxmTokenAt;
   private static final Map<String, String> NE_HEADERS = Map.of(
      "Referer",
      "https://music.163.com/",
      "User-Agent",
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
   );
   private static final Pattern YRC_LINE = Pattern.compile("^\\[(\\d+),(\\d+)\\](.*)$");
   private static final Pattern YRC_WORD = Pattern.compile("\\((\\d+),(\\d+),\\d+\\)([^(]*)");
   private static final Pattern WORD_TAG = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d+))?>");
   private static final Map<String, LyricsFetcher.PairedEntry> PAIRED_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, LyricsFetcher.PairedEntry>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, LyricsFetcher.PairedEntry> var1) {
            return this.size() > 64;
         }
      }
   );

   private LyricsFetcher() {
   }

   public static void registerPairedLyrics(String var0, String var1, String var2, Lyrics var3, long var4) {
      if (var3 != null && var3.synced && var3.lines != null && !var3.lines.isEmpty()) {
         LyricsFetcher.PairedEntry var6 = new LyricsFetcher.PairedEntry(var3, Math.max(0L, var4), var0 == null ? "" : var0, System.currentTimeMillis());
         if (var0 != null && !var0.isBlank()) {
            PAIRED_CACHE.put("id:" + var0.trim(), var6);
         }

         String var7 = norm(var2);
         if (!var7.isEmpty()) {
            String var8 = norm(TitleCleaner.mainArtist(var1));
            PAIRED_CACHE.put("meta:" + var8 + "|" + var7, var6);
         }
      }
   }

   public static Lyrics getPairedLyrics(String var0, String var1, String var2, long var3) {
      long var5 = System.currentTimeMillis();
      LyricsFetcher.PairedEntry var7 = null;
      if (var0 != null && !var0.isBlank()) {
         var7 = PAIRED_CACHE.get("id:" + var0.trim());
      }

      if (var7 == null) {
         String var8 = norm(var2);
         if (!var8.isEmpty()) {
            String var9 = norm(TitleCleaner.mainArtist(var1));
            var7 = PAIRED_CACHE.get("meta:" + var9 + "|" + var8);
         }
      }

      if (var7 != null && var7.lyrics != null) {
         if (var5 - var7.savedAtMs > 1800000L) {
            return null;
         }

         long var10 = var0 != null && var0.startsWith("yt-") ? 5000L : 2500L;
         return var3 > 0L && var7.durationMs > 0L && Math.abs(var3 - var7.durationMs) > var10 ? null : var7.lyrics;
      } else {
         return null;
      }
   }

   public static Lyrics fetchUnified(String var0, String var1, String var2, String var3, long var4) {
      if (var4 > 900000L) {
         return null;
      }

      Lyrics var6 = getPairedLyrics(var0, var1, var2, var4);
      if (var6 != null && var6.synced) {
         return var6;
      }

      if (var0 != null && var0.startsWith("ne-")) {
         try {
            long var7 = Long.parseLong(var0.substring(3).trim());
            Lyrics var9 = fetchNeteaseLyricsById(var7, var1, var2, var4);
            if (var9 != null && var9.synced) {
               registerPairedLyrics(var0, var1, var2, var9, var4);
               return var9;
            }
         } catch (Throwable var11) {
         }
      }

      Lyrics var12 = fetch(var1, var2, var3, var4, 2.5);
      if ((var12 == null || !var12.synced) && var0 != null && var0.startsWith("yt-") && var4 > 0L && var4 <= 900000L) {
         String[] var8 = TitleCleaner.splitYoutube(var2, var1);
         String var13 = var8[0];
         String var10 = TitleCleaner.clean(var8[1]);
         var12 = fetch(var13, var10, "", var4, 5.0);
         if (var12 != null && var12.synced) {
            registerPairedLyrics(var0, var1, var2, var12, var4);
         }
      }

      return var12;
   }

   public static Lyrics fetchNeteaseLyricsById(long var0, String var2, String var3, long var4) {
      if (var0 <= 0L) {
         return null;
      }

      String[] var6 = new String[]{var2 == null ? "" : var2, var3 == null ? "" : var3};
      boolean var7 = Http.DEADLINE.get() == null;
      if (var7) {
         Http.DEADLINE.set(System.currentTimeMillis() + 6500L);
      }

      try {
         Http.Response var8 = Http.get("https://music.163.com/api/song/lyric/v1?id=" + var0 + "&cp=false&tv=0&lv=1&rv=0&kv=1&yv=0&ytv=0&yrv=0", NE_HEADERS);
         if (var8.code() == 200) {
            JsonObject var9 = JsonParser.parseString(var8.body()).getAsJsonObject();
            if (var9.has("yrc") && var9.get("yrc").isJsonObject()) {
               String var10 = str(var9.getAsJsonObject("yrc"), "lyric");
               if (!var10.isBlank()) {
                  Lyrics var11 = parseYrc(var10, var4);
                  if (var11 != null && var11.lines.size() >= 3 && (var6[1].isBlank() || sameScript(var6, var11))) {
                     return var11;
                  }
               }
            }

            if (var9.has("lrc") && var9.get("lrc").isJsonObject()) {
               String var20 = str(var9.getAsJsonObject("lrc"), "lyric");
               if (!var20.isBlank()) {
                  Lyrics var22 = parseCleanNeteaseLrc(var20, var4);
                  if (var22 != null && var22.lines.size() >= 3 && (var6[1].isBlank() || sameScript(var6, var22))) {
                     return var22;
                  }
               }
            }
         }

         Http.Response var19 = Http.get(
            "https://music-api.gdstudio.xyz/api.php?types=lyric&source=netease&id=" + var0,
            Map.of("User-Agent", "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)")
         );
         if (var19.code() == 200 && var19.body() != null && var19.body().trim().startsWith("{")) {
            JsonObject var21 = JsonParser.parseString(var19.body()).getAsJsonObject();
            String var23 = str(var21, "lyric");
            if (var23.isBlank()) {
               return null;
            }

            Lyrics var12 = parseCleanNeteaseLrc(var23, var4);
            return var12 != null && var12.lines.size() >= 3 && (var6[1].isBlank() || sameScript(var6, var12)) ? var12 : null;
         } else {
            return null;
         }
      } catch (Throwable var17) {
         return null;
      } finally {
         if (var7) {
            Http.DEADLINE.remove();
         }
      }
   }

   private static Lyrics parseCleanNeteaseLrc(String var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         StringBuilder var3 = new StringBuilder();

         for (String var7 : var0.split("\\r?\\n")) {
            String var8 = var7.trim();
            if (!var8.isEmpty() && !var8.startsWith("{")) {
               String var9 = var8.replaceAll("^(\\[[^\\]]*\\])+", "");
               if (!var9.matches(".*[\\u4e00-\\u9fff].*[:\uff1a].*") && !var9.matches("(?i)\\s*(lyrics|composer|producer|arranger|written by)\\s*[:\uff1a].*")) {
                  var3.append(var8).append('\n');
               }
            }
         }

         return parseLrc(var3.toString(), var1);
      } else {
         return null;
      }
   }

   public static Lyrics fetch(String var0, String var1, String var2, long var3) {
      return fetch(var0, var1, var2, var3, 2.5);
   }

   public static Lyrics fetch(String var0, String var1, String var2, long var3, double var5) {
      long var7 = System.currentTimeMillis() + 15000L;
      List<String[]> var9 = TitleCleaner.variants(var0, var1);
      ArrayList<Callable<Lyrics>> var10 = new ArrayList<>();
      ArrayList<Callable<Lyrics>> var11 = new ArrayList<>();
      String[] var12 = (String[])var9.get(0);
      String[] var13 = (String[])var9.get(var9.size() - 1);
      var10.add(() -> exact(var12, var3));
      var10.add(() -> search(var12, var3));
      var10.add(() -> bestOf(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("q", (var13[0] + " " + var13[1]).trim())), null), var3, var13));
      var10.add(() -> bestByTitle(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("track_name", var12[1])), null), var3, var12));
      var10.add(() -> netease(var12, var3));

      for (int var14 = 1; var14 < var9.size(); var14++) {
         String[] var15 = (String[])var9.get(var14);
         var11.add(() -> exact(var15, var3));
         var11.add(() -> search(var15, var3));
         if (var14 == 1) {
            var11.add(() -> bestByTitle(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("track_name", var15[1])), null), var3, var15));
            var11.add(() -> netease(var15, var3));
         }
      }

      String var25 = var1 == null ? "" : var1;
      if (SPEED.matcher(var25).find()) {
         String[] var27 = new String[]{TitleCleaner.mainArtist(var0), TitleCleaner.clean(SPEED.matcher(var25).replaceAll(" "))};
         ArrayList<Callable<Lyrics>> var28 = new ArrayList<>();
         var28.add(() -> exact(var12, var3));
         var28.add(() -> stretched(var27, var3));
         return firstSynced(var28, var7);
      }

      boolean var26 = REMIX.matcher(var25).find();
      Future<Lyrics> var16 = POOL.submit(() -> {
         Http.DEADLINE.set(var7);
         MAX_DIFF.set(var26 ? 2.0 : var5);

         Object var8;
         try {
            return neteaseWords(var12, var3);
         } catch (Exception var14x) {
            Object var10x = null;
            var8 = var10x;
         } finally {
            Http.DEADLINE.remove();
            MAX_DIFF.remove();
         }

         return (Lyrics)var8;
      });
      Future<Lyrics> var17 = POOL.submit(() -> {
         Http.DEADLINE.set(var7);
         MAX_DIFF.set(var26 ? 2.0 : var5);

         Object var8;
         try {
            return musixmatchWords(var12, var3);
         } catch (Exception var14x) {
            Object var10x = null;
            var8 = var10x;
         } finally {
            Http.DEADLINE.remove();
            MAX_DIFF.remove();
         }

         return (Lyrics)var8;
      });
      double var18 = var26 ? 2.0 : var5;
      Lyrics var20 = firstSynced(var10, var7, var18);
      if (var20 == null && !var11.isEmpty()) {
         var20 = firstSynced(var11, var7, var18);
      }

      boolean var21 = false;

      try {
         Lyrics var22 = (Lyrics)var17.get(Math.max(1L, Math.min(4000L, var7 - System.currentTimeMillis())), TimeUnit.MILLISECONDS);
         if (var22 != null && var22.lines.size() >= 3) {
            var20 = var22;
            var21 = true;
         }
      } catch (Exception var24) {
         var17.cancel(true);
      }

      if (!var21 && (var20 == null || !var20.wordSynced)) {
         try {
            Lyrics var29 = (Lyrics)var16.get(Math.max(1L, Math.min(4000L, var7 - System.currentTimeMillis())), TimeUnit.MILLISECONDS);
            if (var29 != null && var29.wordSynced && var29.lines.size() >= 3) {
               var20 = var29;
            }
         } catch (Exception var23) {
            var16.cancel(true);
         }
      }

      if (var20 == null && System.currentTimeMillis() < var7 - 1500L) {
         var20 = firstSynced(var10, var7, Math.max(2.5, var5));
      }

      if (var20 != null && !sameScript(var12, var20)) {
         var20 = null;
      }

      return var20;
   }

   private static Lyrics neonWay(String var0, String var1, String var2, long var3) throws Exception {
      if (var1 != null && !var1.isBlank()) {
         String var5 = var0 == null ? "" : var0;
         String var6 = null;
         LinkedHashMap var7 = new LinkedHashMap();
         var7.put("track_name", var1);
         var7.put("artist_name", var5);
         if (var2 != null && !var2.isBlank()) {
            var7.put("album_name", var2);
         }

         if (var3 > 0L) {
            var7.put("duration", String.valueOf(Math.round(var3 / 1000.0)));
         }

         Http.Response var8;
         if ((var8 = Http.get("https://lrclib.net/api/get?" + Http.query(var7), null)).code() == 200) {
            JsonObject var9 = JsonParser.parseString(var8.body()).getAsJsonObject();
            long var10 = durationMsFromSeconds(var9, "duration");
            String var12;
            if (isDurationMatch(var3, var10) && !(var12 = str(var9, "syncedLyrics")).isBlank()) {
               var6 = var12;
            }
         }

         if (var6 == null) {
            String var22 = var1.replaceAll("\\s*[-\u2013]\\s.*$", "").replaceAll("\\s*[(\\[].*?[)\\]]", "").trim();
            LinkedHashMap var24 = new LinkedHashMap();
            var24.put("track_name", var22.isEmpty() ? var1 : var22);
            var24.put("artist_name", var5);
            Http.Response var11 = Http.get("https://lrclib.net/api/search?" + Http.query(var24), null);
            if (var11.code() == 200) {
               double var25 = Double.MAX_VALUE;

               for (JsonElement var15 : JsonParser.parseString(var11.body()).getAsJsonArray()) {
                  JsonObject var16 = var15.getAsJsonObject();
                  String var17 = str(var16, "syncedLyrics");
                  if (!var17.isBlank()) {
                     long var18 = durationMsFromSeconds(var16, "duration");
                     if (var3 <= 0L || var18 > 0L && isDurationMatch(var3, var18)) {
                        double var20 = var3 <= 0L ? 0.0 : Math.abs(var18 - var3) / 1000.0;
                        if (var20 < var25) {
                           var25 = var20;
                           var6 = var17;
                        }
                     }
                  }
               }
            }
         }

         if (var6 == null) {
            return null;
         }

         Lyrics var23 = parseLrc(var6, var3);
         return var23 != null && !sameScript(new String[]{var5, var1}, var23) ? null : var23;
      } else {
         return null;
      }
   }

   private static double maxDiff() {
      return MAX_DIFF.get();
   }

   private static long parseFractionToMs(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.length();
         if (var1 == 1) {
            return Long.parseLong(var0) * 100L;
         } else {
            return var1 == 2 ? Long.parseLong(var0) * 10L : Long.parseLong(var0.substring(0, 3));
         }
      } else {
         return 0L;
      }
   }

   private static long durationMsFromSeconds(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         double var2 = var0.get(var1).getAsDouble();
         return var2 > 0.0 ? Math.round(var2 * 1000.0) : -1L;
      } else {
         return -1L;
      }
   }

   public static boolean isDurationMatch(long var0, long var2) {
      if (var0 > 0L && var2 > 0L) {
         long var4 = Math.round(maxDiff() * 1000.0);
         if (var4 < 2000L) {
            var4 = 2500L;
         }

         return Math.abs(var0 - var2) <= var4;
      } else {
         return true;
      }
   }

   private static String mxmToken(boolean var0) throws Exception {
      String var1 = mxmToken;
      if (!var0 && var1 != null && System.currentTimeMillis() - mxmTokenAt < 21600000L) {
         return var1;
      } else {
         Http.Response var2 = Http.get(
            "https://apic-desktop.musixmatch.com/ws/1.1/token.get?app_id=web-desktop-app-v1.0&t=" + Long.toString(System.nanoTime(), 36), MXM_HEADERS
         );
         if (var2.code() != 200) {
            return null;
         } else {
            JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject().getAsJsonObject("message");
            if (var3.getAsJsonObject("header").get("status_code").getAsInt() != 200) {
               return null;
            } else {
               var1 = var3.getAsJsonObject("body").get("user_token").getAsString();
               if (var1 != null && !var1.isBlank() && !var1.startsWith("UpgradeOnly")) {
                  mxmToken = var1;
                  mxmTokenAt = System.currentTimeMillis();
                  return var1;
               } else {
                  return null;
               }
            }
         }
      }
   }

   private static JsonObject mxmCall(String var0, Map<String, String> var1) throws Exception {
      for (int var2 = 0; var2 < 2; var2++) {
         String var3 = mxmToken(var2 > 0);
         if (var3 == null) {
            return null;
         }

         LinkedHashMap var4 = new LinkedHashMap(var1);
         var4.put("app_id", "web-desktop-app-v1.0");
         var4.put("usertoken", var3);
         var4.put("t", Long.toString(System.nanoTime(), 36));
         Http.Response var5 = Http.get("https://apic-desktop.musixmatch.com/ws/1.1/" + var0 + "?" + Http.query(var4), MXM_HEADERS);
         if (var5.code() != 200) {
            return null;
         }

         JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject().getAsJsonObject("message");
         int var7 = var6.getAsJsonObject("header").get("status_code").getAsInt();
         if (var7 != 401) {
            if (var7 == 200 && var6.get("body").isJsonObject()) {
               return var6.getAsJsonObject("body");
            }

            return null;
         }

         mxmToken = null;
      }

      return null;
   }

   private static Lyrics musixmatchWords(String[] var0, long var1) throws Exception {
      JsonObject var3 = mxmCall("matcher.track.get", Map.of("q_artist", var0[0], "q_track", var0[1]));
      if (var3 != null && var3.has("track")) {
         JsonObject var4 = var3.getAsJsonObject("track");
         String var5 = norm(str(var4, "track_name"));
         String var6 = norm(str(var4, "artist_name"));
         String var7 = norm(var0[1]);
         String var8 = norm(var0[0]);
         boolean var9 = !var7.isEmpty() && (var5.equals(var7) || var5.startsWith(var7) || var7.startsWith(var5));
         boolean var10 = var8.isEmpty() || var6.contains(var8) || var8.contains(var6);
         if (var9 && var10) {
            long var11 = durationMsFromSeconds(var4, "track_length");
            if (var1 > 0L && var11 > 0L) {
               double var13 = Math.abs(var11 - var1) / 1000.0;
               if (!isDurationMatch(var1, var11) || var13 > maxDiff()) {
                  return null;
               }
            }

            String var17 = var4.get("track_id").getAsString();
            Lyrics var14;
            JsonObject var15;
            if (var4.has("has_richsync")
               && var4.get("has_richsync").getAsInt() == 1
               && (var15 = mxmCall("track.richsync.get", Map.of("track_id", var17))) != null
               && var15.has("richsync")
               && (var14 = parseRichsync(var15.getAsJsonObject("richsync").get("richsync_body").getAsString(), var1)) != null
               && sameScript(var0, var14)) {
               return var14;
            }

            JsonObject var16;
            return var4.has("has_subtitles")
                  && var4.get("has_subtitles").getAsInt() == 1
                  && (var16 = mxmCall("track.subtitle.get", Map.of("track_id", var17, "subtitle_format", "lrc"))) != null
                  && var16.has("subtitle")
                  && (var14 = parseLrc(var16.getAsJsonObject("subtitle").get("subtitle_body").getAsString(), var1)) != null
                  && var14.synced
                  && var14.lines.size() >= 3
                  && sameScript(var0, var14)
               ? var14
               : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static Lyrics parseRichsync(String var0, long var1) {
      JsonArray var3 = JsonParser.parseString(var0).getAsJsonArray();
      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList();

      for (JsonElement var8 : var3) {
         JsonObject var9 = var8.getAsJsonObject();
         double var10 = var9.get("ts").getAsDouble();
         double var12 = var9.get("te").getAsDouble();
         JsonArray var14 = var9.getAsJsonArray("l");
         ArrayList var15 = new ArrayList();
         StringBuilder var16 = new StringBuilder();
         double var17 = -1.0;
         ArrayList var19 = new ArrayList();
         ArrayList var20 = new ArrayList();

         for (JsonElement var22 : var14) {
            JsonObject var23 = var22.getAsJsonObject();
            String var24 = var23.get("c").getAsString();
            double var25 = var10 + var23.get("o").getAsDouble();
            if (var24.isBlank()) {
               if (var16.length() > 0) {
                  var20.add(var16.toString());
                  var19.add(new double[]{var17});
                  var16.setLength(0);
               }
            } else {
               if (var16.length() == 0) {
                  var17 = var25;
               }

               var16.append(var24.strip());
               if (var24.endsWith(" ")) {
                  var20.add(var16.toString());
                  var19.add(new double[]{var17});
                  var16.setLength(0);
               }
            }
         }

         if (var16.length() > 0) {
            var20.add(var16.toString());
            var19.add(new double[]{var17});
         }

         if (!var20.isEmpty()) {
            for (int var27 = 0; var27 < var20.size(); var27++) {
               long var29 = Math.round(((double[])var19.get(var27))[0] * 1000.0);
               long var30 = var27 + 1 < var20.size() ? Math.round(((double[])var19.get(var27 + 1))[0] * 1000.0) : Math.round(var12 * 1000.0);
               var15.add(Lyrics.Word.of((String)var20.get(var27), var29, Math.max(var29 + 60L, var30)));
            }

            String var28 = var9.has("x") ? var9.get("x").getAsString().trim() : String.join(" ", var20);
            var4.add(new long[]{Math.round(var10 * 1000.0), Math.round(var12 * 1000.0)});
            var5.add(var28.isEmpty() ? String.join(" ", var20) : var28);
            var6.add(var15);
         }
      }

      return var5.size() < 3 ? null : new Lyrics(var4, var5, true, "Musixmatch", var1, var6);
   }

   private static Lyrics stretched(String[] var0, long var1) throws Exception {
      if (var1 <= 0L) {
         return null;
      }

      MAX_DIFF.set(1.0E9);

      Object var3;
      try {
         LinkedHashMap var4 = new LinkedHashMap();
         var4.put("track_name", var0[1]);
         if (!var0[0].isEmpty()) {
            var4.put("artist_name", var0[0]);
         }

         Http.Response var5;
         if ((var5 = Http.get("https://lrclib.net/api/search?" + Http.query(var4), null)).code() != 200) {
            return null;
         }

         String var6 = norm(var0[1]);
         String var7 = norm(var0[0]);
         JsonObject var8 = null;
         double var9 = Double.MAX_VALUE;

         for (JsonElement var12 : JsonParser.parseString(var5.body()).getAsJsonArray()) {
            JsonObject var13 = var12.getAsJsonObject();
            if (var13.has("syncedLyrics") && !var13.get("syncedLyrics").isJsonNull() && var13.has("duration") && !var13.get("duration").isJsonNull()) {
               String var14 = norm(str(var13, "trackName"));
               String var15 = norm(str(var13, "artistName"));
               double var16;
               if (!SPEED.matcher(str(var13, "trackName")).find()
                  && (var14.equals(var6) || var14.startsWith(var6) || var6.startsWith(var14))
                  && (var7.isEmpty() || var15.contains(var7) || var7.contains(var15))
                  && !((var16 = var1 / (var13.get("duration").getAsDouble() * 1000.0)) < 0.55)
                  && !(var16 > 1.6)) {
                  int var18 = var14.equals(var6) ? 0 : 10;
                  int var19 = REMIX.matcher(str(var13, "trackName")).find() ? 50 : 0;
                  double var20 = var18 + var19;
                  if (var20 < var9) {
                     var9 = var20;
                     var8 = var13;
                  }
               }
            }
         }

         if (var8 != null) {
            long var25 = (long)(var8.get("duration").getAsDouble() * 1000.0);
            Lyrics var26 = parseLrc(var8.get("syncedLyrics").getAsString(), var25);
            return var26 == null ? null : scaled(var26, (double)var1 / var25, var1);
         }

         var3 = null;
      } finally {
         MAX_DIFF.remove();
      }

      return (Lyrics)var3;
   }

   private static Lyrics scaled(Lyrics var0, double var1, long var3) {
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList();
      ArrayList var7 = var0.wordSynced ? new ArrayList() : null;

      for (Lyrics.Line var9 : var0.lines) {
         var5.add(new long[]{Math.round(var9.start * var1), Math.round(var9.end * var1)});
         var6.add(var9.text);
         if (var7 != null) {
            ArrayList var10 = new ArrayList();

            for (Lyrics.Word var12 : var9.words) {
               var10.add(Lyrics.Word.of(var12.text, Math.round(var12.start * var1), Math.round(var12.end * var1)));
            }

            var7.add(var10);
         }
      }

      return new Lyrics(var5, var6, true, var0.source + " (stretched)", var3, var7);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1) {
      return firstSynced(var0, var1, false);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1, boolean var3) {
      return firstSynced(var0, var1, var3 ? 2.0 : 2.5);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1, double var3) {
      ArrayList<Future<Lyrics>> var5 = new ArrayList<>();

      for (Callable<Lyrics> var7 : var0) {
         var5.add(POOL.submit(() -> {
            Http.DEADLINE.set(var1);
            MAX_DIFF.set(var3);

            Object var5x;
            try {
               Lyrics var6 = (Lyrics)var7.call();
               return var6 != null && var6.synced ? var6 : null;
            } catch (Exception var11x) {
               Object var7x = null;
               var5x = var7x;
            } finally {
               Http.DEADLINE.remove();
               MAX_DIFF.remove();
            }

            return (Lyrics)var5x;
         }));
      }

      Lyrics var12 = null;

      for (Future<Lyrics> var8 : var5) {
         if (var12 != null) {
            var8.cancel(true);
         } else {
            try {
               long var9 = Math.max(1L, var1 - System.currentTimeMillis());
               var12 = (Lyrics)var8.get(var9, TimeUnit.MILLISECONDS);
            } catch (Exception var11) {
            }
         }
      }

      return var12;
   }

   private static Lyrics exact(String[] var0, long var1) throws Exception {
      LinkedHashMap var3 = new LinkedHashMap();
      var3.put("artist_name", var0[0]);
      var3.put("track_name", var0[1]);
      if (var1 > 0L) {
         var3.put("duration", String.valueOf(Math.round(var1 / 1000.0)));
      }

      Http.Response var4;
      return (var4 = Http.get("https://lrclib.net/api/get?" + Http.query(var3), null)).code() != 200
         ? null
         : fromLrclib(JsonParser.parseString(var4.body()).getAsJsonObject(), var1);
   }

   private static Lyrics search(String[] var0, long var1) throws Exception {
      LinkedHashMap var3 = new LinkedHashMap();
      if (var0[0].isEmpty()) {
         var3.put("q", var0[1]);
      } else {
         var3.put("track_name", var0[1]);
         var3.put("artist_name", var0[0]);
      }

      return bestOf(Http.get("https://lrclib.net/api/search?" + Http.query(var3), null), var1, var0);
   }

   private static Lyrics bestOf(Http.Response var0, long var1, String[] var3) {
      if (var0.code() != 200) {
         return null;
      }

      JsonArray var4 = JsonParser.parseString(var0.body()).getAsJsonArray();
      JsonObject var5 = null;
      double var6 = Double.MAX_VALUE;
      String var8 = norm(var3[1]);
      String var9 = norm(TitleCleaner.mainArtist(var3[0]));

      for (JsonElement var11 : var4) {
         JsonObject var12 = var11.getAsJsonObject();
         if (!var12.has("instrumental") || !var12.get("instrumental").getAsBoolean()) {
            boolean var13 = var12.has("syncedLyrics") && !var12.get("syncedLyrics").isJsonNull();
            double var14 = var13 ? 0.0 : 1000.0;
            if (var1 > 0L && var12.has("duration") && !var12.get("duration").isJsonNull()) {
               long var16 = durationMsFromSeconds(var12, "duration");
               if (var16 > 0L) {
                  long var18 = Math.abs(var16 - var1);
                  double var20 = var18 / 1000.0;
                  if (var18 > 2500L || var20 > maxDiff()) {
                     continue;
                  }

                  var14 += var20 * 4.0;
               }
            }

            String var22 = norm(str(var12, "trackName"));
            String var17 = norm(str(var12, "artistName"));
            boolean var23 = !var22.isEmpty() && (var22.contains(var8) || var8.contains(var22));
            boolean var19 = var9.isEmpty() || !var17.isEmpty() && (var17.contains(var9) || var9.contains(var17));
            if (var23 || var19) {
               if (!var23) {
                  var14 += 200.0;
               }

               if (!var19) {
                  var14 += 300.0;
               }

               if (var14 < var6) {
                  var6 = var14;
                  var5 = var12;
               }
            }
         }
      }

      return var5 != null && !(var6 > 1200.0) ? fromLrclib(var5, var1) : null;
   }

   private static Lyrics bestByTitle(Http.Response var0, long var1, String[] var3) {
      if (var0.code() != 200) {
         return null;
      }

      JsonArray var4 = JsonParser.parseString(var0.body()).getAsJsonArray();
      String var5 = norm(TitleCleaner.mainArtist(var3[0]));
      String var6 = norm(var3[1]);
      JsonObject var7 = null;
      double var8 = Double.MAX_VALUE;

      for (JsonElement var11 : var4) {
         JsonObject var12 = var11.getAsJsonObject();
         if (!var12.has("instrumental") || !var12.get("instrumental").getAsBoolean()) {
            String var13 = str(var12, "trackName");
            String var14 = str(var12, "artistName");
            if (norm(var13).equals(var6) || norm(var13).startsWith(var6)) {
               boolean var15 = var5.isEmpty() || norm(var14).contains(var5) || var5.contains(norm(var14));
               long var16 = durationMsFromSeconds(var12, "duration");
               long var18 = var1 > 0L && var16 > 0L ? Math.abs(var16 - var1) : 0L;
               double var20 = var18 / 1000.0;
               if (var18 <= 2500L && !(var20 > maxDiff())) {
                  boolean var22 = var12.has("syncedLyrics") && !var12.get("syncedLyrics").isJsonNull();
                  double var23 = (var22 ? 0 : 500) + var20 * 4.0;
                  int var25 = var15 ? 0 : 50;
                  double var26 = var23 + var25;
                  if (var26 < var8) {
                     var8 = var26;
                     var7 = var12;
                  }
               }
            }
         }
      }

      return var7 == null || var1 > 0L && var8 > 560.0 ? null : fromLrclib(var7, var1);
   }

   private static Lyrics netease(String[] var0, long var1) {
      try {
         String var3 = (var0[0] + " " + var0[1]).trim();
         Http.Response var4 = Http.get("https://music.163.com/api/search/get?" + Http.query(Map.of("s", var3, "type", "1", "limit", "10")), NE_HEADERS);
         if (var4.code() != 200) {
            return null;
         }

         JsonObject var5 = JsonParser.parseString(var4.body()).getAsJsonObject();
         if (var5.has("result") && var5.getAsJsonObject("result").has("songs")) {
            String var6 = norm(var0[1]);
            String var7 = norm(TitleCleaner.mainArtist(var0[0]));
            long var8 = -1L;
            double var10 = Double.MAX_VALUE;

            for (JsonElement var13 : var5.getAsJsonObject("result").getAsJsonArray("songs")) {
               JsonObject var14 = var13.getAsJsonObject();
               String var15 = norm(str(var14, "name"));
               if (var15.equals(var6) || var15.startsWith(var6) || var6.startsWith(var15)) {
                  StringBuilder var16 = new StringBuilder();
                  if (var14.has("artists")) {
                     for (JsonElement var18 : var14.getAsJsonArray("artists")) {
                        var16.append(norm(str(var18.getAsJsonObject(), "name"))).append('|');
                     }
                  }

                  boolean var36 = var7.isEmpty() || var16.toString().contains(var7);
                  long var38 = var14.has("duration") && !var14.get("duration").isJsonNull() ? var14.get("duration").getAsLong() : -1L;
                  long var20 = var1 > 0L && var38 > 0L ? Math.abs(var38 - var1) : 0L;
                  double var22 = var20 / 1000.0;
                  if (var20 <= 2500L && !(var22 > maxDiff())) {
                     double var24 = var22 * 4.0 + (var36 ? 0 : 50);
                     int var26 = var15.equals(var6) ? 0 : 20;
                     double var27 = var24 + var26;
                     if (var27 < var10) {
                        var10 = var27;
                        var8 = var14.get("id").getAsLong();
                     }
                  }
               }
            }

            if (var8 < 0L) {
               return null;
            }

            Http.Response var30 = Http.get("https://music.163.com/api/song/lyric?id=" + var8 + "&lv=1&kv=1&tv=-1", NE_HEADERS);
            if (var30.code() != 200) {
               return null;
            }

            JsonObject var31 = JsonParser.parseString(var30.body()).getAsJsonObject();
            if (var31.has("lrc") && var31.getAsJsonObject("lrc").has("lyric")) {
               String var32 = var31.getAsJsonObject("lrc").get("lyric").getAsString();
               StringBuilder var33 = new StringBuilder();

               for (String var19 : var32.split("\\r?\\n")) {
                  String var40 = var19.replaceAll("^(\\[[^\\]]*\\])+", "");
                  if (!var40.matches(".*[\\u4e00-\\u9fff].*[:\uff1a].*")
                     && !var40.matches("(?i)\\s*(lyrics|composer|producer|arranger|written by)\\s*[:\uff1a].*")) {
                     var33.append(var19).append('\n');
                  }
               }

               Lyrics var35 = parseLrc(var33.toString(), var1);
               return var35 != null && var35.lines.size() >= 3 ? var35 : null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Exception var29) {
         return null;
      }
   }

   private static long neteaseId(String[] var0, long var1) throws Exception {
      String var3 = (var0[0] + " " + var0[1]).trim();
      Http.Response var4 = Http.get("https://music.163.com/api/search/get?" + Http.query(Map.of("s", var3, "type", "1", "limit", "10")), NE_HEADERS);
      if (var4.code() != 200) {
         return -1L;
      }

      JsonObject var5 = JsonParser.parseString(var4.body()).getAsJsonObject();
      if (var5.has("result") && var5.getAsJsonObject("result").has("songs")) {
         String var6 = norm(var0[1]);
         String var7 = norm(TitleCleaner.mainArtist(var0[0]));
         long var8 = -1L;
         double var10 = Double.MAX_VALUE;

         for (JsonElement var13 : var5.getAsJsonObject("result").getAsJsonArray("songs")) {
            JsonObject var14 = var13.getAsJsonObject();
            String var15 = norm(str(var14, "name"));
            if (var15.equals(var6) || var15.startsWith(var6) || var6.startsWith(var15)) {
               StringBuilder var16 = new StringBuilder();
               if (var14.has("artists")) {
                  for (JsonElement var18 : var14.getAsJsonArray("artists")) {
                     var16.append(norm(str(var18.getAsJsonObject(), "name"))).append('|');
                  }
               }

               boolean var27 = var7.isEmpty() || var16.toString().contains(var7);
               long var28 = var14.has("duration") && !var14.get("duration").isJsonNull() ? var14.get("duration").getAsLong() : -1L;
               long var20 = var1 > 0L && var28 > 0L ? Math.abs(var28 - var1) : 0L;
               double var22 = var20 / 1000.0;
               if (var27 && var20 <= 2500L && !(var22 > maxDiff())) {
                  int var24 = var15.equals(var6) ? 0 : 20;
                  double var25 = var22 * 4.0 + var24;
                  if (var25 < var10) {
                     var10 = var25;
                     var8 = var14.get("id").getAsLong();
                  }
               }
            }
         }

         return var8;
      } else {
         return -1L;
      }
   }

   private static Lyrics neteaseWords(String[] var0, long var1) throws Exception {
      long var3 = neteaseId(var0, var1);
      if (var3 < 0L) {
         return null;
      } else {
         Http.Response var5 = Http.get("https://music.163.com/api/song/lyric/v1?id=" + var3 + "&cp=false&tv=0&lv=0&rv=0&kv=0&yv=0&ytv=0&yrv=0", NE_HEADERS);
         if (var5.code() != 200) {
            return null;
         } else {
            JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject();
            if (var6.has("yrc") && var6.getAsJsonObject("yrc").has("lyric")) {
               Lyrics var7 = parseYrc(var6.getAsJsonObject("yrc").get("lyric").getAsString(), var1);
               return var7 != null && sameScript(var0, var7) ? var7 : null;
            } else {
               return null;
            }
         }
      }
   }

   public static Lyrics parseYrc(String var0, long var1) {
      ArrayList<long[]> var3 = new ArrayList<>();
      ArrayList<String> var4 = new ArrayList<>();
      ArrayList<List<Lyrics.Word>> var5 = new ArrayList<>();

      for (String var9 : var0.split("\\r?\\n")) {
         Matcher var10 = YRC_LINE.matcher(var9.trim());
         if (var10.matches()) {
            long var11 = Long.parseLong(var10.group(1));
            long var13 = Long.parseLong(var10.group(2));
            Matcher var15 = YRC_WORD.matcher(var10.group(3));
            ArrayList<Lyrics.Word> var16 = new ArrayList<>();
            StringBuilder var17 = new StringBuilder();
            StringBuilder var18 = new StringBuilder();
            long var19 = -1L;
            long var21 = -1L;

            while (var15.find()) {
               long var23 = Long.parseLong(var15.group(1));
               long var25 = Long.parseLong(var15.group(2));
               String var27 = var15.group(3);
               if (var19 < 0L) {
                  var19 = var23;
               }

               var18.append(var27);
               var21 = var23 + var25;
               if (var27.endsWith(" ") || var27.matches(".*[\\u3000-\\u9fff\\uac00-\\ud7af].*")) {
                  String var28 = var18.toString().trim();
                  if (!var28.isEmpty()) {
                     var16.add(Lyrics.Word.of(var28, var19, var21));
                  }

                  var18.setLength(0);
                  var19 = -1L;
               }

               var17.append(var27);
            }

            String var29 = var18.toString().trim();
            if (!var29.isEmpty()) {
               var16.add(Lyrics.Word.of(var29, var19, var21));
            }

            String var24;
            if (!(var24 = var17.toString().trim()).isEmpty() && !var16.isEmpty() && !var24.matches(".*[\\u4e00-\\u9fff].*[:\uff1a].*")) {
               var3.add(new long[]{var11, var11 + var13});
               var4.add(var24);
               var5.add(var16);
            }
         }
      }

      return var4.size() < 3 ? null : new Lyrics(var3, var4, true, "netease words", var1, var5);
   }

   private static String str(JsonObject var0, String var1) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : "";
   }

   static boolean sameScript(String[] var0, Lyrics var1) {
      String var2 = var0[0] + " " + var0[1];
      int var3 = 0;
      int var4 = 0;

      for (int var5 = 0; var5 < var2.length(); var5++) {
         char var6 = var2.charAt(var5);
         if (Character.isLetter(var6)) {
            if (UnicodeScript.of(var6) == UnicodeScript.LATIN) {
               var3++;
            } else {
               var4++;
            }
         }
      }

      if (var3 != 0 && var4 <= var3) {
         int var11 = 0;
         int var12 = 0;

         for (Lyrics.Line var8 : var1.lines) {
            for (int var9 = 0; var9 < var8.text.length(); var9++) {
               char var10 = var8.text.charAt(var9);
               if (Character.isLetter(var10)) {
                  if (UnicodeScript.of(var10) == UnicodeScript.LATIN) {
                     var11++;
                  } else {
                     var12++;
                  }
               }
            }
         }

         return var11 + var12 == 0 || var12 <= (var11 + var12) * 0.5;
      } else {
         return true;
      }
   }

   private static String norm(String var0) {
      String var1 = TitleCleaner.fold(var0).replaceAll("[^\\p{L}\\p{N}]+", "");
      if (var1.isEmpty() && var0 != null) {
         var1 = var0.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
      }

      return var1;
   }

   private static Lyrics fromLrclib(JsonObject var0, long var1) {
      long var3 = durationMsFromSeconds(var0, "duration");
      if (var1 > 0L && var3 > 0L && !isDurationMatch(var1, var3)) {
         return null;
      }

      if (var1 <= 0L && var3 > 0L) {
         var1 = var3;
      }

      Lyrics var5;
      if (var0.has("syncedLyrics") && !var0.get("syncedLyrics").isJsonNull() && (var5 = parseLrc(var0.get("syncedLyrics").getAsString(), var1)) != null) {
         return var5;
      } else {
         return var0.has("plainLyrics") && !var0.get("plainLyrics").isJsonNull() ? spread(var0.get("plainLyrics").getAsString(), var1, "lrclib") : null;
      }
   }

   public static Lyrics parseLrc(String var0, long var1) {
      ArrayList<long[]> var3 = new ArrayList<>();
      ArrayList<String> var4 = new ArrayList<>();
      ArrayList<Object[]> var5 = new ArrayList<>();

      for (String var9 : var0.split("\\r?\\n")) {
         Matcher var10 = LRC.matcher(var9);
         ArrayList<Long> var11 = new ArrayList<>();

         int var12;
         for (var12 = 0; var10.find() && var10.start() == var12; var12 = var10.end()) {
            long var13 = Long.parseLong(var10.group(1)) * 60000L + Long.parseLong(var10.group(2)) * 1000L + parseFractionToMs(var10.group(3));
            var11.add(var13);
         }

         if (!var11.isEmpty()) {
            String var25 = var9.substring(var12);
            String var14 = var25.replaceAll("<\\d{1,3}:\\d{1,2}(?:[.:]\\d+)?>", "").trim();
            List<Lyrics.Word> var15 = enhancedWords(var25);

            for (long var17 : var11) {
               var5.add(new Object[]{var17, var14, var11.size() == 1 ? var15 : null});
            }
         }
      }

      var5.sort((var0x, var1x) -> Long.compare((Long)var0x[0], (Long)var1x[0]));
      ArrayList<List<Lyrics.Word>> var19 = new ArrayList<>();
      boolean var20 = false;

      for (int var21 = 0; var21 < var5.size(); var21++) {
         String var22 = (String)((Object[])var5.get(var21))[1];
         if (!var22.isEmpty() && !var22.equals("\u266a")) {
            long var23 = (Long)((Object[])var5.get(var21))[0];
            long var24 = var21 + 1 < var5.size() ? (Long)((Object[])var5.get(var21 + 1))[0] : -1L;
            long[] var26;
            if (var24 > var23) {
               long[] var27 = new long[]{var23, 0L};
               var26 = var27;
               var27[1] = var24;
            } else {
               long[] var28 = new long[1];
               var26 = var28;
               var28[0] = var23;
            }

            var3.add(var26);
            var4.add(var22);
            List<Lyrics.Word> var29 = (List<Lyrics.Word>) var5.get(var21)[2];
            if (var29 != null && !var29.isEmpty()) {
               var20 = true;
               Lyrics.Word var30 = (Lyrics.Word)var29.get(var29.size() - 1);
               if (var30.end <= var30.start) {
                  var29.set(
                     var29.size() - 1, Lyrics.Word.of(var30.text, var30.start, var24 > var30.start ? Math.min(var24, var30.start + 1500L) : var30.start + 600L)
                  );
               }
            }

            var19.add(var29);
         }
      }

      return var4.isEmpty() ? null : new Lyrics(var3, var4, true, "lrclib", var1, var20 ? var19 : null);
   }

   private static List<Lyrics.Word> enhancedWords(String var0) {
      Matcher var1 = WORD_TAG.matcher(var0);
      ArrayList var2 = new ArrayList();
      ArrayList var3 = new ArrayList();

      while (var1.find()) {
         long var4 = Long.parseLong(var1.group(1)) * 60000L + Long.parseLong(var1.group(2)) * 1000L + parseFractionToMs(var1.group(3));
         var2.add(new long[]{var4});
         var3.add(new int[]{var1.start(), var1.end()});
      }

      if (var2.size() < 2) {
         return null;
      }

      ArrayList var18 = new ArrayList();

      for (int var5 = 0; var5 < var2.size(); var5++) {
         int var6 = ((int[])var3.get(var5))[1];
         String var7 = var0.substring(var6, var5 + 1 < var3.size() ? ((int[])var3.get(var5 + 1))[0] : var0.length()).trim();
         if (!var7.isEmpty()) {
            String[] var8 = var7.split("\\s+");
            long var9 = ((long[])var2.get(var5))[0];
            long var11 = var5 + 1 < var2.size() ? ((long[])var2.get(var5 + 1))[0] : var9 + var8.length * 450L;

            for (int var13 = 0; var13 < var8.length; var13++) {
               long var14 = var9 + (var11 - var9) * var13 / var8.length;
               long var16 = var9 + (var11 - var9) * (var13 + 1) / var8.length;
               var18.add(Lyrics.Word.of(var8[var13], var14, var16));
            }
         }
      }

      return var18.isEmpty() ? null : var18;
   }

   public static Lyrics spread(String var0, long var1, String var3) {
      ArrayList var4 = new ArrayList();

      for (String var8 : var0.split("\\r?\\n")) {
         String var9 = var8.trim();
         if (!var9.isEmpty() && !var9.startsWith("[")) {
            var4.add(var9);
         }
      }

      if (var4.isEmpty()) {
         return null;
      }

      long var13 = 9000L;
      long var14 = var1 > 30000L ? var1 - 6000L : var13 + var4.size() * 3600L;
      double var15 = Math.max(1800.0, (double)(var14 - var13) / var4.size());
      ArrayList var11 = new ArrayList();

      for (int var12 = 0; var12 < var4.size(); var12++) {
         var11.add(new long[]{var13 + (long)(var12 * var15)});
      }

      return new Lyrics(var11, var4, false, var3, var1);
   }

   private record PairedEntry(Lyrics lyrics, long durationMs, String sourceId, long savedAtMs) {
   }
}
