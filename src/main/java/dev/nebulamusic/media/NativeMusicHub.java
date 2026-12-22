package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.lyrics.LyricsFetcher;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_156;

public final class NativeMusicHub {
   public static final int INITIAL_SEARCH_TARGET = 65;
   public static final int MAX_SEARCH_RESULTS = 100;
   private static final int LOAD_MORE_BATCH_TARGET = 25;
   private static final long MAX_YT_DURATION_MS = 900000L;
   private static final long MAX_YT_INSTRUMENTAL_DURATION_MS = 14400000L;
   private static final Pattern INSTRUMENTAL_QUERY_PATTERN = Pattern.compile(
      "(?i)(instrumen|instrumental|instrument|bgm|backsound|back\\s*sound|relax|relaksasi|study|belajar|sleep|tidur|meditat|lofi|lo-fi|ambient|soundtrack|\\bost\\b|orchestra|orkestra|piano|guitar|gitar|violin|biola|sax|cello|flute|suling|seruling|gamelan|angklung|acoustic|akustik|classical|klasik|jazz|cafe|kafe|rain|hujan|white\\s*noise|nature|healing|\\bspa\\b|\\byoga\\b|\\bzen\\b|focus|fokus|nonstop|non-stop|megamix|compilation|kompilasi|full\\s*album|karaoke|minus\\s*one|\\bhour\\b|\\bhours\\b|\\bjam\\b|extended|\\b\\d+\\s*(h|hr|hrs|hour|hours|j|jam|menit)\\b)"
   );
   private static final Pattern NON_STANDARD_VERSION_PATTERN = Pattern.compile(
      "(?i)\\b(dj|remix|rmx|flip|remake|re-make|extended|cover|mashup|bootleg|rework|vip|edit|live|acoustic|akustik|karaoke|minus\\s*one|16[-\\s]?bit|sped\\s*up|speed\\s*up|slowed|nightcore|8d|reverb|bass\\s*boosted|loop|lo-fi|lofi|tribute|ringtone|instrumen|instrumental|bgm|hour|hours|jam|mix|nonstop|non-stop|compilation|medley|ost|soundtrack)\\b"
   );
   private static final String[] STRICT_ALT_KEYWORDS = new String[]{
      "dj",
      "remix",
      "rmx",
      "flip",
      "remake",
      "re make",
      "extended",
      "live",
      "cover",
      "nightcore",
      "slowed",
      "sped up",
      "speed up",
      "acoustic",
      "akustik",
      "karaoke",
      "16-bit",
      "16 bit",
      "16bit",
      "instrumental",
      "instrumen"
   };
   private static final String[] EXTRA_ALT_KEYWORDS = new String[]{
      "tribute",
      "ringtone",
      "8d",
      "8 d",
      "432hz",
      "cover by",
      "pop punk",
      "rock version",
      "ska version",
      "reggae",
      "amapiano",
      "jersey club",
      "fingerstyle",
      "koplo",
      "dangdut",
      "piano version",
      "lofi",
      "lo fi",
      "mashup",
      "bootleg",
      "rework",
      "reverb",
      "bass boosted",
      "edit",
      "vip",
      "1 hour",
      "loop",
      "minus one"
   };
   private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";
   private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
   private static final byte[] JIOSAAVN_DES_KEY = "38346591".getBytes(StandardCharsets.UTF_8);
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-MusicHub");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LOAD_MORE_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-MusicHubMore");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HUB_IO_POOL = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "Nebula-HubIO");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LYRICS_BG_POOL = Executors.newFixedThreadPool(2, var0 -> {
      Thread var1 = new Thread(var0, "Nebula-LyricsBG");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HTTP_CALLBACK_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-HubHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .followRedirects(Redirect.NORMAL)
      .connectTimeout(Duration.ofMillis(4000L))
      .executor(HTTP_CALLBACK_POOL)
      .build();
   private static final long SEARCH_CACHE_TTL_MS = 300000L;
   private static final Map<String, dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch> SEARCH_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch>(32, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch> var1) {
            return this.size() > 24;
         }
      }
   );
   private static final Set<String> LYRICS_IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final CopyOnWriteArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> SPOTIFY_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> YTM_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> LOCAL_LIST = new CopyOnWriteArrayList<>();
   private static final Object SESSION_LOCK = new Object();
   private static final AtomicLong SPOTIFY_GEN = new AtomicLong(0L);
   private static final AtomicLong YTM_GEN = new AtomicLong(0L);
   private static final AtomicLong PLAY_GEN = new AtomicLong(0L);
   private static final String[] PIPED_MIRRORS = new String[0];
   private static final String[] INVIDIOUS_FALLBACK_HOSTS = new String[0];
   private static volatile dev.nebulamusicmusic.media.NativeMusicHub.SearchSession spotifySession = null;
   private static volatile dev.nebulamusicmusic.media.NativeMusicHub.SearchSession ytmSession = null;
   private static volatile boolean loading = false;
   private static volatile boolean resolvingPlayback = false;
   private static volatile String resolvingTitle = "";
   private static volatile String lastErrorMessage = "";
   private static volatile long lastErrorUntilMs = 0L;
   private static volatile String lastResolveFailureReason = "";
   private static volatile boolean sawHttp403 = false;
   private static volatile boolean sawTimeout = false;
   private static volatile String lastHttpError = "";
   private static volatile boolean loadingMoreSpotify = false;
   private static volatile boolean loadingMoreYtm = false;
   private static volatile String status = "";
   private static volatile String lastSpotifyQuery = "";
   private static volatile String lastYtmQuery = "";
   private static volatile String lastLocalQuery = "";
   private static volatile boolean initialLoadedSpotify = false;
   private static volatile boolean initialLoadedYtm = false;
   private static volatile boolean initialLoadedLocal = false;
   private static volatile String cachedSoundCloudClientId = "";
   private static volatile long cachedSoundCloudClientIdAt = 0L;
   private static volatile List<String> cachedInvidiousInstances = List.of();
   private static volatile long cachedInvidiousAt = 0L;
   private static volatile String cachedVisitorData = "";
   private static volatile long cachedVisitorDataAt = 0L;
   private static final ConcurrentHashMap<String, Long> HOST_BREAKER_UNTIL = new ConcurrentHashMap<>();

   private static String extractHost(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            String var1 = URI.create(var0).getHost();
            return var1 == null ? "" : var1.toLowerCase(Locale.ROOT);
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static boolean isHostTripped(String var0) {
      String var1 = extractHost(var0);
      if (var1.isEmpty()) {
         return false;
      }

      Long var2 = HOST_BREAKER_UNTIL.get(var1);
      if (var2 == null) {
         return false;
      }

      if (System.currentTimeMillis() < var2) {
         return true;
      }

      HOST_BREAKER_UNTIL.remove(var1, var2);
      return false;
   }

   private static void tripHostBreaker(String var0, long var1, String var3) {
      String var4 = extractHost(var0);
      if (!var4.isEmpty()) {
         long var5 = System.currentTimeMillis();
         long var7 = var5 + Math.max(15000L, var1);
         Long var9 = HOST_BREAKER_UNTIL.put(var4, var7);
         if (var9 == null || var9 < var5) {
            Nebula.LOG.warn("[Nebula-Music] Circuit breaker aktif untuk {} selama {}s ({})", new Object[]{var4, var1 / 1000L, var3});
         }
      }
   }

   public static boolean isInstrumentalOrLongQuery(String var0) {
      return var0 != null && !var0.isBlank() && INSTRUMENTAL_QUERY_PATTERN.matcher(var0).find();
   }

   public static long maxYoutubeDurationMs(String var0) {
      return isInstrumentalOrLongQuery(var0) ? 14400000L : 900000L;
   }

   public static boolean isNonStandardMusicVersion(String var0) {
      return var0 != null && !var0.isBlank() && NON_STANDARD_VERSION_PATTERN.matcher(var0).find();
   }

   private static String normalizeKeywordText(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[-_/]+", " ");
   }

   private static boolean containsKeywordToken(String var0, String var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         int var2 = 0;
         int var3 = var1.length();
         int var4 = var0.length();

         while ((var2 = var0.indexOf(var1, var2)) >= 0) {
            boolean var5 = var2 == 0 || !Character.isLetterOrDigit(var0.charAt(var2 - 1));
            int var6 = var2 + var3;
            boolean var7 = var6 >= var4 || !Character.isLetterOrDigit(var0.charAt(var6));
            if (var5 && var7) {
               return true;
            }

            var2 += var3;
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean matchesStrictKeywordFamily(String var0, String var1) {
      if (!"remix".equals(var1) && !"rmx".equals(var1)) {
         if ("sped up".equals(var1) || "speed up".equals(var1)) {
            return containsKeywordToken(var0, "sped up") || containsKeywordToken(var0, "speed up");
         } else if ("remake".equals(var1) || "re make".equals(var1)) {
            return containsKeywordToken(var0, "remake") || containsKeywordToken(var0, "re make");
         } else if ("acoustic".equals(var1) || "akustik".equals(var1)) {
            return containsKeywordToken(var0, "acoustic") || containsKeywordToken(var0, "akustik");
         } else if ("16-bit".equals(var1) || "16 bit".equals(var1) || "16bit".equals(var1)) {
            return containsKeywordToken(var0, "16-bit") || containsKeywordToken(var0, "16 bit") || containsKeywordToken(var0, "16bit");
         } else {
            return !"instrumental".equals(var1) && !"instrumen".equals(var1)
               ? containsKeywordToken(var0, var1)
               : containsKeywordToken(var0, "instrumental") || containsKeywordToken(var0, "instrumen");
         }
      } else {
         return containsKeywordToken(var0, "remix") || containsKeywordToken(var0, "rmx");
      }
   }

   private static boolean hasDisallowedStrictAlt(String var0, String var1, String var2, String var3) {
      String var4 = normalizeKeywordText(var0);
      String var5 = normalizeKeywordText((var0 == null ? "" : var0) + " " + (var1 == null ? "" : var1));
      String var6 = normalizeKeywordText(var2);
      String var7 = normalizeKeywordText(var3);

      for (String var11 : STRICT_ALT_KEYWORDS) {
         boolean var12 = containsKeywordToken(var6, var11);
         boolean var13 = !"live".equals(var11) && !"cover".equals(var11) && !"dj".equals(var11) && containsKeywordToken(var7, var11);
         if (var12 || var13) {
            boolean var14 = matchesStrictKeywordFamily(var4, var11);
            boolean var15 = var13 && matchesStrictKeywordFamily(var5, var11);
            if (!var14 && !var15) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isAllowedCatalogResult(String var0, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1) {
      if (var1 == null || var1.title == null || var1.title.isBlank()) {
         return false;
      } else {
         return var0 != null && !var0.isBlank() ? !hasDisallowedStrictAlt(var0, "", var1.title, var1.artist) : true;
      }
   }

   private static boolean isGenericArtistLabel(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).trim();
         return var1.equals("youtube")
            || var1.equals("youtube music")
            || var1.equals("spotify")
            || var1.equals("unknown")
            || var1.equals("unknown artist")
            || var1.equals("various artists");
      } else {
         return true;
      }
   }

   private static String extractEffectiveTargetArtist(String var0, String var1) {
      if (!isGenericArtistLabel(var0)) {
         return var0.trim();
      }

      if (var1 != null && !var1.isBlank()) {
         String[] var2 = dev.nebulamusicmusic.media.TitleCleaner.splitYoutube(var1, var0 == null ? "" : var0);
         if (var2 != null && var2.length > 0 && !isGenericArtistLabel(var2[0])) {
            return var2[0].trim();
         }
      }

      return "";
   }

   private static int levenshteinDistance(String var0, String var1) {
      int var2 = var0.length();
      int var3 = var1.length();
      if (var2 == 0) {
         return var3;
      }

      if (var3 == 0) {
         return var2;
      }

      int[] var4 = new int[var3 + 1];
      int[] var5 = new int[var3 + 1];
      int var6 = 0;

      while (var6 <= var3) {
         var4[var6] = var6++;
      }

      for (int var10 = 1; var10 <= var2; var10++) {
         var5[0] = var10;
         char var7 = var0.charAt(var10 - 1);

         for (int var8 = 1; var8 <= var3; var8++) {
            int var9 = var7 == var1.charAt(var8 - 1) ? 0 : 1;
            var5[var8] = Math.min(Math.min(var5[var8 - 1] + 1, var4[var8] + 1), var4[var8 - 1] + var9);
         }

         int[] var11 = var4;
         var4 = var5;
         var5 = var11;
      }

      return var4[var3];
   }

   private static double pairArtistSimilarity(String var0, String var1) {
      String var2 = normalizeWords(dev.nebulamusicmusic.media.TitleCleaner.fold(var0));
      String var3 = normalizeWords(dev.nebulamusicmusic.media.TitleCleaner.fold(var1));
      if (!var2.isEmpty() && !var3.isEmpty()) {
         if (var2.equals(var3)) {
            return 1.0;
         }

         String var4 = var2.replace(" ", "");
         String var5 = var3.replace(" ", "");
         if (var4.equals(var5)) {
            return 0.98;
         }

         int var6 = Math.max(var2.length(), var3.length());
         double var7 = var6 > 0 ? 1.0 - (double)levenshteinDistance(var2, var3) / var6 : 0.0;
         String[] var9 = var2.split("\\s+");
         String[] var10 = var3.split("\\s+");
         HashSet<String> var11 = new HashSet<>(Arrays.asList(var9));
         HashSet<String> var12 = new HashSet<>(Arrays.asList(var10));
         int var13 = 0;

         for (String var15 : var11) {
            if (!var15.isEmpty() && var12.contains(var15)) {
               var13++;
            }
         }

         int var17 = var11.size() + var12.size() - var13;
         double var18 = var17 > 0 ? (double)var13 / var17 : 0.0;
         return Math.max(var7, var18);
      } else {
         return 0.0;
      }
   }

   private static double artistSimilarity(String var0, String var1) {
      if (!isGenericArtistLabel(var0) && !isGenericArtistLabel(var1)) {
         double var2 = pairArtistSimilarity(var0, var1);
         String[] var4 = var0.split("(?i)\\s*(?:,|&|/|;|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b)\\s*");
         String[] var5 = var1.split("(?i)\\s*(?:,|&|/|;|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b)\\s*");

         for (String var9 : var4) {
            if (var9 != null && !var9.isBlank()) {
               for (String var13 : var5) {
                  if (var13 != null && !var13.isBlank()) {
                     var2 = Math.max(var2, pairArtistSimilarity(var9, var13));
                  }
               }
            }
         }

         return var2;
      } else {
         return 0.0;
      }
   }

   private NativeMusicHub() {
   }

   public static boolean loading() {
      return loading;
   }

   public static boolean isResolvingPlayback() {
      return resolvingPlayback;
   }

   public static String resolvingTitle() {
      return resolvingTitle;
   }

   public static String lastErrorMessage() {
      return System.currentTimeMillis() < lastErrorUntilMs ? lastErrorMessage : "";
   }

   public static String lastFailureSummary() {
      if (sawHttp403 && sawTimeout) {
         return "HTTP 403 / Timeout";
      } else if (sawHttp403) {
         return "HTTP 403";
      } else if (sawTimeout) {
         return "Timeout";
      } else if (lastHttpError != null && !lastHttpError.isBlank()) {
         return lastHttpError;
      } else {
         return lastResolveFailureReason == null ? "" : lastResolveFailureReason;
      }
   }

   private static void resetFailureTracking() {
      sawHttp403 = false;
      sawTimeout = false;
      lastHttpError = "";
      lastResolveFailureReason = "";
   }

   private static void recordHttpFailure(int var0) {
      if (var0 == 400 || var0 == 403) {
         sawHttp403 = true;
      }

      lastHttpError = "HTTP " + var0;
      lastResolveFailureReason = lastFailureSummary();
   }

   private static void recordExceptionFailure(Throwable var0) {
      if (var0 != null) {
         String var1 = var0.getMessage() != null ? var0.getMessage().toLowerCase(Locale.ROOT) : "";
         if (var0 instanceof SocketTimeoutException || var0 instanceof HttpTimeoutException || var1.contains("timed out") || var1.contains("timeout")) {
            sawTimeout = true;
         } else if (lastHttpError.isEmpty()) {
            lastHttpError = var0.getClass().getSimpleName();
         }
      }

      lastResolveFailureReason = lastFailureSummary();
   }

   public static void reportPlaybackError(String var0) {
      String var1 = var0 != null && !var0.isBlank() ? var0.trim() : "Stream tidak tersedia";
      lastErrorMessage = var1.startsWith("Gagal") ? var1 : "Gagal stream (" + var1 + ")";
      lastErrorUntilMs = System.currentTimeMillis() + 8500L;
      status = lastErrorMessage;
   }

   public static boolean loadingMore(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0) {
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
         return loadingMoreSpotify;
      } else {
         return var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC ? loadingMoreYtm : false;
      }
   }

   public static boolean hasMore(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0) {
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
         dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var2 = spotifySession;
         return var2 != null && var2.hasMore && SPOTIFY_LIST.size() < 100;
      }

      if (var0 != dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
         return false;
      }

      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var1 = ytmSession;
      return var1 != null && var1.hasMore && YTM_LIST.size() < 100;
   }

   public static String status() {
      if (resolvingPlayback) {
         return "Memuat audio...";
      }

      String var0 = dev.nebulamusicmusic.media.NativeAudioPlayer.get().statusMessage();
      if (dev.nebulamusicmusic.media.NativeAudioPlayer.get().isActive() && var0 != null && !var0.isBlank()) {
         return var0;
      }

      String var1 = lastErrorMessage();
      return !var1.isEmpty() ? var1 : status;
   }

   public static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> tracks(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0) {
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
         return YTM_LIST;
      } else {
         return var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.LOCAL ? LOCAL_LIST : SPOTIFY_LIST;
      }
   }

   public static void ensureInitial(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
         if (!initialLoadedSpotify) {
            initialLoadedSpotify = true;
            search(dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY, "", var1);
         }
      } else if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
         if (!initialLoadedYtm) {
            initialLoadedYtm = true;
            search(dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC, "", var1);
         }
      } else if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.LOCAL && !initialLoadedLocal) {
         initialLoadedLocal = true;
         search(dev.nebulamusicmusic.media.NativeMusicHub.Channel.LOCAL, "", var1);
      }
   }

   public static void search(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0, String var1, Runnable var2) {
      String var3 = var1 == null ? "" : var1.trim();
      loading = true;
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
         SPOTIFY_GEN.incrementAndGet();
         loadingMoreSpotify = false;
      } else if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
         YTM_GEN.incrementAndGet();
         loadingMoreYtm = false;
      }

      status = var3.isEmpty() ? "Memuat " + var0.label + "..." : "Mencari di " + var0.label + ": " + var3;
      EXEC.submit(() -> {
         try {
            List var3x;
            if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
               long var4 = SPOTIFY_GEN.get();
               lastSpotifyQuery = var3;
               String var6 = "SPOTIFY|" + var3.toLowerCase(Locale.ROOT);
               dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch var7 = getCachedSearch(var6);
               if (var7 != null) {
                  var3x = new ArrayList<>(var7.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(var7.session, var4);
                     }
                  }
               } else {
                  dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var30 = new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(var4, var3);
                  var3x = fetchSpotifyCatalogSession(var30, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var6, var3x, var30);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = var30;
                     }
                  }
               }
            } else if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
               long var27 = YTM_GEN.get();
               lastYtmQuery = var3;
               String var28 = var3.isEmpty() ? "official audio top hits" : var3;
               String var29 = "YTMUSIC|" + var28.toLowerCase(Locale.ROOT);
               dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch var31 = getCachedSearch(var29);
               if (var31 != null) {
                  var3x = new ArrayList<>(var31.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var27 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(var31.session, var27);
                     }
                  }
               } else {
                  dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var33 = new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(var27, var28);
                  var3x = fetchYoutubeMusicSession(var33, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var29, var3x, var33);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var27 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = var33;
                     }
                  }
               }
            } else {
               lastLocalQuery = var3;
               var3x = scanLocalMusic(var3);
               LOCAL_LIST.clear();
               LOCAL_LIST.addAll(var3x);
            }

            status = var3x.isEmpty() ? "Tidak ada hasil di " + var0.label : "Menampilkan " + var3x.size() + " lagu di " + var0.label;
         } catch (Throwable var25) {
            Nebula.LOG.warn("[Nebula] MusicHub search error: {}", var25.toString());
            status = "Gagal memuat " + var0.label + ": " + var25.getMessage();
         } finally {
            loading = false;
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   public static void loadMore(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 != dev.nebulamusicmusic.media.NativeMusicHub.Channel.LOCAL && !loading) {
         dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var2;
         if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
            var2 = spotifySession;
            if (var2 == null || !var2.hasMore || loadingMoreSpotify || SPOTIFY_LIST.size() >= 100) {
               return;
            }

            loadingMoreSpotify = true;
         } else {
            var2 = ytmSession;
            if (var2 == null || !var2.hasMore || loadingMoreYtm || YTM_LIST.size() >= 100) {
               return;
            }

            loadingMoreYtm = true;
         }

         LOAD_MORE_EXEC.submit(() -> {
            try {
               if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
                  if (var2.generation != SPOTIFY_GEN.get()) {
                     return;
                  }

                  int var20 = SPOTIFY_LIST.size();
                  int var21 = Math.min(100 - var20, 25);
                  if (var21 > 0) {
                     List var22 = fetchSpotifyCatalogMore(var2, var21);
                     synchronized (SESSION_LOCK) {
                        int var24;
                        if (var2.generation == SPOTIFY_GEN.get() && !var22.isEmpty() && (var24 = 100 - SPOTIFY_LIST.size()) > 0) {
                           SPOTIFY_LIST.addAll(var22.size() > var24 ? var22.subList(0, var24) : var22);
                        }

                        if (SPOTIFY_LIST.size() >= 100) {
                           var2.hasMore = false;
                        }
                     }

                     if (!var22.isEmpty() && var2.generation == SPOTIFY_GEN.get()) {
                        status = "Menampilkan " + SPOTIFY_LIST.size() + " lagu di " + var0.label;
                     }

                     return;
                  }

                  var2.hasMore = false;
                  return;
               }

               if (var0 != dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
                  return;
               }

               if (var2.generation != YTM_GEN.get()) {
                  return;
               }

               int var3 = YTM_LIST.size();
               int var4 = Math.min(100 - var3, 25);
               if (var4 <= 0) {
                  var2.hasMore = false;
                  return;
               }

               List var5 = fetchYoutubeMusicMore(var2, var4);
               synchronized (SESSION_LOCK) {
                  int var8;
                  if (var2.generation == YTM_GEN.get() && !var5.isEmpty() && (var8 = 100 - YTM_LIST.size()) > 0) {
                     YTM_LIST.addAll(var5.size() > var8 ? var5.subList(0, var8) : var5);
                  }

                  if (YTM_LIST.size() >= 100) {
                     var2.hasMore = false;
                  }
               }

               if (!var5.isEmpty() && var2.generation == YTM_GEN.get()) {
                  status = "Menampilkan " + YTM_LIST.size() + " lagu di " + var0.label;
               }
            } catch (Throwable var18) {
               Nebula.LOG.warn("[Nebula] MusicHub loadMore error: {}", var18.toString());
               return;
            } finally {
               if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY) {
                  loadingMoreSpotify = false;
               } else {
                  loadingMoreYtm = false;
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         });
      }
   }

   public static String lastQuery(dev.nebulamusicmusic.media.NativeMusicHub.Channel var0) {
      if (var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.YTMUSIC) {
         return lastYtmQuery;
      } else {
         return var0 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.LOCAL ? lastLocalQuery : lastSpotifyQuery;
      }
   }

   private static boolean isPlayCancelled(long var0) {
      return var0 > 0L && var0 != PLAY_GEN.get();
   }

   public static void play(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0, dev.nebulamusicmusic.media.NativeMusicHub.Channel var1) {
      if (var0 != null) {
         if (var1 == dev.nebulamusicmusic.media.NativeMusicHub.Channel.SPOTIFY && dev.nebulamusicmusic.media.SpotifyWeb.connected() && !var0.spotifyUri.isEmpty()) {
            dev.nebulamusicmusic.media.SpotifyWeb.playItem(
               new dev.nebulamusicmusic.media.SpotifyWeb.Item("track", var0.spotifyUri, var0.id, var0.title, var0.artist, var0.durationMs), null
            );
         }

         long var2 = PLAY_GEN.incrementAndGet();
         ArrayList var4 = new ArrayList<>(tracks(var1));
         resolvingPlayback = true;
         resolvingTitle = var0.title;
         lastErrorMessage = "";
         lastErrorUntilMs = 0L;
         resetFailureTracking();
         status = "Memuat audio...";
         long var5 = dev.nebulamusicmusic.media.NativeAudioPlayer.get().beginLoadingTrack(var0, var4);
         dev.nebulamusicmusic.media.MediaManager.get().resync();
         Nebula.LOG
            .info(
               "[Nebula-Music] Memilih langsung '{}' - '{}' (platform={}, ytVideoId={}), mulai memuat audio di background...",
               new Object[]{var0.title, var0.artist, var0.platform, var0.ytVideoId}
            );
         HUB_IO_POOL.submit(
            () -> {
               try {
                  boolean var5x = resolvePlayableStreamUrl(var0, var2);
                  if (isPlayCancelled(var2)) {
                     return;
                  }

                  if (var5x) {
                     var0.streamResolvedByHub = true;
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     Nebula.LOG
                        .info("[Nebula-Music] Stream terbuka '{}' -> {}", var0.title, var0.localPath != null ? var0.localPath.toString() : var0.streamUrl);
                     dev.nebulamusicmusic.media.NativeAudioPlayer.get().startResolvedTrackPlayback(var0, var5);
                     dev.nebulamusicmusic.media.MediaManager.get().resync();
                  } else {
                     String var9 = lastFailureSummary();
                     if (var9 == null || var9.isBlank()) {
                        var9 = "Stream audio tidak tersedia";
                     }

                     String var10 = var9.startsWith("Gagal") ? var9 : "Gagal stream (" + var9 + ")";
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     dev.nebulamusicmusic.media.NativeAudioPlayer.get().failLoadingTrack(var5, var10);
                     reportPlaybackError(var10);
                     dev.nebulamusicmusic.media.MediaManager.get().resync();
                     Nebula.LOG.warn("[Nebula-Music] Gagal stream '{}' ({})", new Object[]{var0.title, var10});
                  }
               } catch (Throwable var8) {
                  if (!isPlayCancelled(var2)) {
                     String var6 = var8.getMessage() != null && !var8.getMessage().isBlank() ? var8.getMessage() : var8.getClass().getSimpleName();
                     String var7 = var6.startsWith("Gagal") ? var6 : "Gagal stream (" + var6 + ")";
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     dev.nebulamusicmusic.media.NativeAudioPlayer.get().failLoadingTrack(var5, var7);
                     reportPlaybackError(var7);
                     dev.nebulamusicmusic.media.MediaManager.get().resync();
                     Nebula.LOG.warn("[Nebula-Music] Exception saat memutar '{}': {}", new Object[]{var0.title, var7, var8});
                  }
               }
            }
         );
      }
   }

   public static void playRequestTrack(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null) {
         long var1 = PLAY_GEN.incrementAndGet();
         List var3 = Collections.singletonList(var0);
         resolvingPlayback = true;
         resolvingTitle = var0.title;
         lastErrorMessage = "";
         lastErrorUntilMs = 0L;
         resetFailureTracking();
         status = "Memuat audio...";
         long var4 = dev.nebulamusicmusic.media.NativeAudioPlayer.get().beginLoadingTrack(var0, var3);
         dev.nebulamusicmusic.media.MediaManager.get().resync();
         Nebula.LOG
            .info(
               "[Nebula-Music] Memutar request !sr '{}' - '{}' (platform={}, ytVideoId={})",
               new Object[]{var0.title, var0.artist, var0.platform, var0.ytVideoId}
            );
         HUB_IO_POOL.submit(() -> {
            try {
               boolean var5 = resolvePlayableStreamUrl(var0, var1);
               if (isPlayCancelled(var1)) {
                  return;
               }

               if (var5) {
                  var0.streamResolvedByHub = true;
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  dev.nebulamusicmusic.media.NativeAudioPlayer.get().startResolvedTrackPlayback(var0, var4);
                  dev.nebulamusicmusic.media.MediaManager.get().resync();
               } else {
                  String var9 = lastFailureSummary();
                  if (var9 == null || var9.isBlank()) {
                     var9 = "Stream audio tidak tersedia";
                  }

                  String var10 = var9.startsWith("Gagal") ? var9 : "Gagal stream (" + var9 + ")";
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  dev.nebulamusicmusic.media.NativeAudioPlayer.get().failLoadingTrack(var4, var10);
                  reportPlaybackError(var10);
                  dev.nebulamusicmusic.media.MediaManager.get().resync();
                  Nebula.LOG.warn("[Nebula-Music] Gagal stream request !sr '{}' ({})", new Object[]{var0.title, var10});
               }
            } catch (Throwable var8) {
               if (!isPlayCancelled(var1)) {
                  String var6 = var8.getMessage() != null && !var8.getMessage().isBlank() ? var8.getMessage() : var8.getClass().getSimpleName();
                  String var7 = var6.startsWith("Gagal") ? var6 : "Gagal stream (" + var6 + ")";
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  dev.nebulamusicmusic.media.NativeAudioPlayer.get().failLoadingTrack(var4, var7);
                  reportPlaybackError(var7);
                  dev.nebulamusicmusic.media.MediaManager.get().resync();
                  Nebula.LOG.warn("[Nebula-Music] Exception saat memutar request !sr '{}': {}", new Object[]{var0.title, var7, var8});
               }
            }
         });
      }
   }

   public static boolean resolvePlayableStreamUrl(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      return resolvePlayableStreamUrl(var0, 0L);
   }

   public static boolean resolvePlayableStreamUrl(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0, long var1) {
      if (var0 != null && !isPlayCancelled(var1)) {
         String var3 = var0.streamUrl == null ? "" : var0.streamUrl.trim();
         if (var0.localPath != null && Files.exists(var0.localPath)) {
            var0.preview = false;
            return true;
         }

         Path var4 = findLocalMatch(var0.artist, var0.title);
         if (var4 != null) {
            var0.localPath = var4;
            var0.streamUrl = var4.toUri().toString();
            var0.preview = false;
            return true;
         }

         if (isPlayCancelled(var1)) {
            return false;
         }

         if (!var3.isEmpty() && !isDeprecatedPreviewUrl(var3) && !var0.rejectedStreamUrls.contains(var3)) {
            if (probeAudioStream(var3, var0.streamUserAgent)) {
               ensurePairedLyricsAsync(var0);
               return true;
            }

            Nebula.LOG.warn("[Nebula-Music] Stream awal gagal probe untuk '{}', clear url={}", new Object[]{var0.title, var3});
            var0.streamUrl = "";
            var0.streamUserAgent = "";
         }

         if (isPlayCancelled(var1)) {
            return false;
         } else {
            resolveFullAudio(var0, var1);
            if (isPlayCancelled(var1)) {
               return false;
            } else if (var0.localPath != null && Files.exists(var0.localPath)) {
               return true;
            } else {
               String var5 = var0.streamUrl == null ? "" : var0.streamUrl.trim();
               if (!var5.isEmpty() && !isDeprecatedPreviewUrl(var5) && probeAudioStream(var5, var0.streamUserAgent)) {
                  ensurePairedLyricsAsync(var0);
                  return true;
               } else if (isPlayCancelled(var1)) {
                  return false;
               } else {
                  var0.streamUserAgent = "";
                  String var6 = resolveFallbackAudioUrl(var0.artist, var0.title, var0);
                  if (isPlayCancelled(var1)) {
                     return false;
                  } else if (var6 != null && !var6.isBlank() && probeAudioStream(var6, var0.streamUserAgent)) {
                     var0.streamUrl = var6;
                     ensurePairedLyricsAsync(var0);
                     return true;
                  } else {
                     return false;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   public static CompletableFuture<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> resolveRequestTrackAsync(String var0, String var1) {
      return CompletableFuture.supplyAsync(() -> resolveBestTrackForRequest(var0, var1), HUB_IO_POOL);
   }

   public static dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack resolveBestTrackForRequest(String var0, String var1) {
      String var2 = var0 == null ? "" : var0.replaceAll("\\s+", " ").trim();
      if (var2.isEmpty()) {
         return null;
      }

      String var3 = var1 == null ? "YTMUSIC" : var1.trim().toUpperCase(Locale.ROOT);
      dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var4 = null;
      if ("LOCAL".equals(var3)) {
         var4 = pickBestQueryCandidate(var2, scanLocalMusic(var2));
         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, fetchYoutubeMusicSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         }

         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, fetchSpotifyCatalogSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         }
      } else if ("SPOTIFY".equals(var3)) {
         var4 = pickBestQueryCandidate(var2, fetchSpotifyCatalogSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, fetchYoutubeMusicSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         }

         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, scanLocalMusic(var2));
         }
      } else {
         var4 = pickBestQueryCandidate(var2, fetchYoutubeMusicSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, fetchSpotifyCatalogSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var2), 10));
         }

         if (var4 == null) {
            var4 = pickBestQueryCandidate(var2, scanLocalMusic(var2));
         }
      }

      if (var4 != null) {
         ensurePairedLyricsAsync(var4);
      }

      return var4;
   }

   private static dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack pickBestQueryCandidate(
      String var0, List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1
   ) {
      if (var1 != null && !var1.isEmpty()) {
         dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2 = null;
         int var3 = Integer.MIN_VALUE;
         String var4 = var0.toLowerCase(Locale.ROOT);
         String var5 = normalizeWords(var0);
         boolean var6 = isNonStandardMusicVersion(var4);
         int var7 = Math.min(12, var1.size());

         for (int var8 = 0; var8 < var7; var8++) {
            dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var9 = (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var1.get(var8);
            if (var9 != null && var9.title != null && !var9.title.isBlank()) {
               String var10 = var9.artist == null ? "" : var9.artist;
               if (!hasDisallowedStrictAlt(var0, "", var9.title, var10)) {
                  int var11 = scoreMatch("", var0, var9.title, var10);
                  String var12 = normalizeWords(var9.title + " " + var10);
                  var11 += tokenOverlap(var5, var12) * 14;
                  var11 += (var7 - var8) * 3;
                  if (var9.durationMs > 0L && var9.durationMs < 35000L) {
                     var11 -= 35;
                  }

                  if (!var6 && isNonStandardMusicVersion(var9.title)) {
                     var11 -= 40;
                  }

                  if (var2 == null || var11 > var3) {
                     var2 = var9;
                     var3 = var11;
                  }
               }
            }
         }

         return var2 != null ? var2 : (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var1.get(0);
      } else {
         return null;
      }
   }

   public static void openInExternalApp(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null) {
         String var1;
         if (!var0.spotifyUri.isEmpty()) {
            var1 = var0.spotifyUri;
         } else if (!var0.externalUrl.isEmpty()) {
            var1 = var0.externalUrl;
         } else if (!"YT Music".equals(var0.platform) && var0.ytVideoId.isEmpty()) {
            String var4 = URLEncoder.encode((var0.artist + " " + var0.title).trim(), StandardCharsets.UTF_8);
            var1 = "spotify:search:" + var4;
         } else {
            String var2 = URLEncoder.encode((var0.artist + " " + var0.title).trim(), StandardCharsets.UTF_8);
            var1 = !var0.ytVideoId.isEmpty() ? "https://music.youtube.com/watch?v=" + var0.ytVideoId : "https://music.youtube.com/search?q=" + var2;
         }

         try {
            class_156.method_668().method_670(var1);
         } catch (Throwable var3) {
         }

         sendMacroCommand("open_uri", var1);
      }
   }

   public static void sendMacroCommand(String var0, String var1) {
      Thread var2 = new Thread(
         () -> {
            HttpURLConnection var2x = null;

            try {
               String var3 = "http://127.0.0.1:8766/cmd?action="
                  + URLEncoder.encode(var0 == null ? "" : var0, StandardCharsets.UTF_8)
                  + "&q="
                  + URLEncoder.encode(var1 == null ? "" : var1, StandardCharsets.UTF_8);
               var2x = (HttpURLConnection)new URL(var3).openConnection();
               var2x.setConnectTimeout(450);
               var2x.setReadTimeout(700);
               var2x.getResponseCode();
            } catch (Throwable var7) {
            } finally {
               if (var2x != null) {
                  var2x.disconnect();
               }
            }
         },
         "Nebula-MacroCmd"
      );
      var2.setDaemon(true);
      var2.start();
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchSpotifyCatalog(String var0) {
      return fetchSpotifyCatalogSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogSession(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1
   ) {
      ArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var2 = new ArrayList<>();
      int var3 = Math.min(100, var1);
      CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var4 = CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var3, 3), HUB_IO_POOL);
      CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var5 = CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var3, 2), HUB_IO_POOL);
      List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var6 = Collections.emptyList();
      List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();

      try {
         var6 = (List)var4.join();
      } catch (Throwable var11) {
      }

      try {
         var7 = var5.join();
      } catch (Throwable var10) {
      }

      for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var9 : var6) {
         if (isAllowedCatalogResult(var0.query, var9)) {
            if (var2.size() >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var9);
            } else if (var0.addSpotifyUnique(var9)) {
               var2.add(var9);
            }
         }
      }

      for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var14 : var7) {
         if (isAllowedCatalogResult(var0.query, var14)) {
            if (var2.size() >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var14);
            } else if (var0.addSpotifyUnique(var14)) {
               var2.add(var14);
            }
         }
      }

      if (var2.isEmpty() && !var0.query.isEmpty()) {
         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var15 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var2.size() >= var3) {
               break;
            }

            if (isAllowedCatalogResult(var0.query, var15) && var0.addSpotifyUnique(var15)) {
               var2.add(var15);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogMore(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1
   ) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.spotifyOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var4 = var0.spotifyOverflow.pollFirst();
         if (isAllowedCatalogResult(var0.query, var4) && var0.addSpotifyUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3 && (var0.deezerHasMore || var0.itunesHasMore)) {
         int var13 = var3 - var0.totalCollected;
         CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var5 = var0.deezerHasMore
            ? CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var6 = var0.itunesHasMore
            ? CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();
         List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var8 = Collections.emptyList();

         try {
            var7 = (List)var5.join();
         } catch (Throwable var12) {
         }

         try {
            var8 = var6.join();
         } catch (Throwable var11) {
         }

         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var10 : var7) {
            if (isAllowedCatalogResult(var0.query, var10)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.spotifyOverflow.addLast(var10);
               } else if (var0.addSpotifyUnique(var10)) {
                  var2.add(var10);
               }
            }
         }

         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var15 : var8) {
            if (isAllowedCatalogResult(var0.query, var15)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.spotifyOverflow.addLast(var15);
               } else if (var0.addSpotifyUnique(var15)) {
                  var2.add(var15);
               }
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> collectDeezerRaw(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1, int var2
   ) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && var0.deezerHasMore && var3.size() < var1 && var3.size() < 100; var4++) {
         try {
            if (var0.generation != 0L && var0.generation != SPOTIFY_GEN.get()) {
               return var3;
            }

            String var10000;
            if (!var0.deezerNextUrl.isEmpty()) {
               var10000 = var0.deezerNextUrl;
            } else {
               String var5 = var0.query;
               var10000 = var0.query.isEmpty()
                  ? "https://api.deezer.com/chart/0/tracks?limit=50&index=" + var0.deezerIndex
                  : "https://api.deezer.com/search?q=" + URLEncoder.encode(var5, StandardCharsets.UTF_8) + "&limit=50&index=" + var0.deezerIndex;
            }

            String var6 = var10000;
            String var9 = httpGet(var6);
            if (var9 == null || var9.isBlank()) {
               var0.deezerHasMore = false;
               break;
            }

            dev.nebulamusicmusic.media.NativeMusicHub.DeezerPage var7 = parseDeezerResponse(var9);
            if (var7.tracks.isEmpty()) {
               var0.deezerHasMore = false;
               break;
            }

            var3.addAll(var7.tracks);
            var0.deezerIndex = var0.deezerIndex + var7.rawCount;
            if (!var7.nextUrl.isEmpty()) {
               var0.deezerNextUrl = var7.nextUrl;
               var0.deezerHasMore = var0.deezerIndex < 150;
            } else if (var7.rawCount >= 25 && var0.deezerIndex < 100) {
               var0.deezerNextUrl = "";
               var0.deezerHasMore = true;
            } else {
               var0.deezerNextUrl = "";
               var0.deezerHasMore = false;
            }
         } catch (Throwable var8) {
            var0.deezerHasMore = false;
            break;
         }
      }

      return var3;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> collectItunesRaw(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1, int var2
   ) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && var0.itunesHasMore && var3.size() < var1 && var3.size() < 100; var4++) {
         try {
            if (var0.generation != 0L && var0.generation != SPOTIFY_GEN.get()) {
               return var3;
            }

            String var5 = var0.query.isEmpty() ? "top pop hits" : var0.query;
            String var6 = "https://itunes.apple.com/search?term="
               + URLEncoder.encode(var5, StandardCharsets.UTF_8)
               + "&media=music&entity=song&limit=50&offset="
               + var0.itunesOffset;
            String var7 = httpGet(var6);
            if (var7 == null || var7.isBlank()) {
               var0.itunesHasMore = false;
               break;
            }

            List var8 = parseItunesResponse(var7);
            if (var8.isEmpty()) {
               var0.itunesHasMore = false;
               break;
            }

            var3.addAll(var8);
            var0.itunesOffset = var0.itunesOffset + var8.size();
            var0.itunesHasMore = var8.size() >= 25 && var0.itunesOffset < 120;
         } catch (Throwable var9) {
            var0.itunesHasMore = false;
            break;
         }
      }

      return var3;
   }

   public static dev.nebulamusicmusic.media.NativeMusicHub.DeezerPage parseDeezerResponse(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = "";
      int var3 = 0;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var5 = JsonParser.parseString(var0).getAsJsonObject();
            var2 = str(var5, "next");
            JsonArray var4 = var5.has("data") && var5.get("data").isJsonArray() ? var5.getAsJsonArray("data") : null;
            if (var4 != null) {
               var3 = var4.size();

               for (JsonElement var8 : var4) {
                  if (var8.isJsonObject()) {
                     JsonObject var9 = var8.getAsJsonObject();
                     String var10 = str(var9, "id");
                     String var11 = str(var9, "title");
                     if (!var11.isEmpty()) {
                        String var12 = var9.has("artist") && var9.get("artist").isJsonObject() ? str(var9.getAsJsonObject("artist"), "name") : "";
                        String var13 = var9.has("album") && var9.get("album").isJsonObject() ? str(var9.getAsJsonObject("album"), "title") : "";
                        String var14 = var9.has("album") && var9.get("album").isJsonObject() ? str(var9.getAsJsonObject("album"), "cover_medium") : "";
                        long var15 = longVal(var9, "duration") * 1000L;
                        String var17 = URLEncoder.encode((var12 + " " + var11).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                              "sp-" + var10,
                              "Spotify",
                              var11,
                              var12,
                              var13,
                              var15,
                              "",
                              null,
                              var14,
                              "https://open.spotify.com/search/" + var17,
                              "spotify:search:" + var17,
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var18) {
         }

         return new dev.nebulamusicmusic.media.NativeMusicHub.DeezerPage(var1, var2, var3);
      } else {
         return new dev.nebulamusicmusic.media.NativeMusicHub.DeezerPage(var1, "", 0);
      }
   }

   public static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> parseItunesResponse(String var0) {
      ArrayList var1 = new ArrayList();
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var3 = JsonParser.parseString(var0).getAsJsonObject();
            JsonArray var2 = var3.has("results") && var3.get("results").isJsonArray() ? var3.getAsJsonArray("results") : null;
            if (var2 != null) {
               for (JsonElement var6 : var2) {
                  if (var6.isJsonObject()) {
                     JsonObject var7 = var6.getAsJsonObject();
                     String var8 = str(var7, "trackName");
                     String var9 = str(var7, "artistName");
                     if (!var8.isEmpty()) {
                        String var10 = str(var7, "collectionName");
                        String var11 = str(var7, "artworkUrl100").replace("100x100bb", "250x250bb");
                        long var12 = longVal(var7, "trackTimeMillis");
                        String var14 = "it-" + str(var7, "trackId");
                        String var15 = URLEncoder.encode((var9 + " " + var8).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                              var14,
                              "Spotify",
                              var8,
                              var9,
                              var10,
                              var12,
                              "",
                              null,
                              var11,
                              "https://open.spotify.com/search/" + var15,
                              "spotify:search:" + var15,
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var16) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchYoutubeMusic(String var0) {
      return fetchYoutubeMusicSession(new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchYoutubeMusicSession(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1
   ) {
      int var2 = Math.min(100, var1);
      boolean var3 = isInstrumentalOrLongQuery(var0.query);
      int var4 = var3 ? Math.min(var2, 20) : Math.min(var2, 40);
      int var5 = var3 ? 1 : 2;
      int var6 = var3 ? 3 : 2;
      CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var7 = CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var4, var5), HUB_IO_POOL);
      CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var8 = CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var2, var6), HUB_IO_POOL);
      List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var9 = Collections.emptyList();
      List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();

      try {
         var9 = (List)var7.join();
      } catch (Throwable var15) {
      }

      try {
         var10 = var8.join();
      } catch (Throwable var14) {
      }

      ArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var11 = new ArrayList<>();

      for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var13 : var9) {
         if (isAllowedCatalogResult(var0.query, var13)) {
            if (var11.size() >= var2 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var13);
            } else if (var0.addYtUnique(var13)) {
               var11.add(var13);
            }
         }
      }

      for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var18 : var10) {
         if (isAllowedCatalogResult(var0.query, var18)) {
            if (var11.size() >= var2 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var18);
            } else if (var0.addYtUnique(var18)) {
               var11.add(var18);
            }
         }
      }

      if (var11.isEmpty()) {
         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var19 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var11.size() >= var2) {
               break;
            }

            if (isAllowedCatalogResult(var0.query, var19) && var0.addYtUnique(var19)) {
               var11.add(var19);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100
         && (
            !var0.ytOverflow.isEmpty()
               || !var0.ytmExhausted && !var0.ytmToken.isEmpty()
               || !var0.ytWebExhausted && !var0.ytWebToken.isEmpty()
               || !var0.ytWebExhausted
         );
      return var11;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> fetchYoutubeMusicMore(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1
   ) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.ytOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var4 = var0.ytOverflow.pollFirst();
         if (isAllowedCatalogResult(var0.query, var4) && var0.addYtUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3) {
         boolean var16 = !var0.ytmExhausted && !var0.ytmToken.isEmpty();
         boolean var5 = !var0.ytWebExhausted;
         int var6 = Math.max(10, var1 / 2);
         int var7 = var3 - var0.totalCollected;
         CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var8 = var16
            ? CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var6, 1), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture<List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack>> var9 = var5
            ? CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var7, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();
         List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var11 = Collections.emptyList();

         try {
            var10 = (List)var8.join();
         } catch (Throwable var15) {
         }

         try {
            var11 = var9.join();
         } catch (Throwable var14) {
         }

         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var13 : var10) {
            if (isAllowedCatalogResult(var0.query, var13)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.ytOverflow.addLast(var13);
               } else if (var0.addYtUnique(var13)) {
                  var2.add(var13);
               }
            }
         }

         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var18 : var11) {
            if (isAllowedCatalogResult(var0.query, var18)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.ytOverflow.addLast(var18);
               } else if (var0.addYtUnique(var18)) {
                  var2.add(var18);
               }
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100
         && (
            !var0.ytOverflow.isEmpty()
               || !var0.ytmExhausted && !var0.ytmToken.isEmpty()
               || !var0.ytWebExhausted && !var0.ytWebToken.isEmpty()
               || !var0.ytWebExhausted
         );
      return var2;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> collectYoutubeMusicRaw(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1, int var2
   ) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && !var0.ytmExhausted && var3.size() < var1 && var3.size() < 100 && (var4 <= 0 || !var0.ytmToken.isEmpty()); var4++) {
         if (var0.generation != 0L && var0.generation != YTM_GEN.get()) {
            return var3;
         }

         try {
            JsonObject var6 = new JsonObject();
            var6.addProperty("clientName", "WEB_REMIX");
            var6.addProperty("clientVersion", "1.20240101.01.00");
            JsonObject var7 = new JsonObject();
            var7.add("client", var6);
            JsonObject var8 = new JsonObject();
            var8.add("context", var7);
            String var5;
            if (var0.ytmBatchIndex == 0 && var0.ytmToken.isEmpty()) {
               var8.addProperty("query", var0.query);
               var8.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
               var5 = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false";
            } else {
               if (var0.ytmToken.isEmpty()) {
                  var0.ytmExhausted = true;
                  break;
               }

               var8.addProperty("continuation", var0.ytmToken);
               var5 = "https://music.youtube.com/youtubei/v1/search?ctoken="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&continuation="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&type=next&prettyPrint=false";
            }

            String var9 = httpPostJson(
               var5, var8.toString(), "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            );
            var0.ytmBatchIndex++;
            if (var9 == null || var9.isBlank()) {
               var0.ytmExhausted = true;
               break;
            }

            dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult var10 = parseYoutubeMusicJson(var9);
            var3.addAll(var10.tracks);
            if (!var10.continuationToken.isEmpty() && !var10.continuationToken.equals(var0.ytmToken)) {
               var0.ytmToken = var10.continuationToken;
            } else {
               var0.ytmToken = "";
               var0.ytmExhausted = true;
            }
         } catch (Throwable var11) {
            var0.ytmToken = "";
            var0.ytmExhausted = true;
            break;
         }
      }

      return var3;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> collectYoutubeWebRaw(
      dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var0, int var1, int var2
   ) {
      ArrayList var3 = new ArrayList();
      long var4 = maxYoutubeDurationMs(var0.query);

      for (int var6 = 0; var6 < var2 && !var0.ytWebExhausted && var3.size() < var1 && var3.size() < 100; var6++) {
         if (var0.ytWebBatchIndex > 0 && var0.ytWebToken.isEmpty()) {
            var0.ytWebExhausted = true;
            break;
         }

         if (var0.generation != 0L && var0.generation != YTM_GEN.get()) {
            return var3;
         }

         try {
            boolean var8 = var0.ytWebBatchIndex == 0 && var0.ytWebToken.isEmpty();
            JsonObject var9 = new JsonObject();
            var9.addProperty("clientName", "WEB");
            var9.addProperty("clientVersion", "2.20240501.01.00");
            JsonObject var10 = new JsonObject();
            var10.add("client", var9);
            JsonObject var11 = new JsonObject();
            var11.add("context", var10);
            if (var8) {
               var11.addProperty("query", var0.query);
               var11.addProperty("params", "EgIQAQ==");
            } else {
               if (var0.ytWebToken.isEmpty()) {
                  var0.ytWebExhausted = true;
                  break;
               }

               var11.addProperty("continuation", var0.ytWebToken);
            }

            String var12 = httpPostJsonOrigin(
               "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
               var11.toString(),
               "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
               "https://www.youtube.com"
            );
            var0.ytWebBatchIndex++;
            dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult var7 = var12 != null && !var12.isBlank()
               ? parseYoutubeWebJson(var12, var4)
               : new dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult(new ArrayList<>(), "");
            if (var8 && var7.tracks.isEmpty()) {
               try {
                  JsonObject var14 = new JsonObject();
                  var14.addProperty("clientName", "ANDROID");
                  var14.addProperty("clientVersion", "19.29.37");
                  JsonObject var15 = new JsonObject();
                  var15.add("client", var14);
                  JsonObject var16 = new JsonObject();
                  var16.add("context", var15);
                  var16.addProperty("query", var0.query);
                  var16.addProperty("params", "EgIQAQ==");
                  String var17 = httpPostJsonOrigin(
                     "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                     var16.toString(),
                     "com.google.android.youtube/19.29.37 (Linux; U; Android 13) gzip",
                     "https://www.youtube.com"
                  );
                  if (var17 != null && !var17.isBlank()) {
                     var7 = parseYoutubeWebJson(var17, var4);
                  }
               } catch (Throwable var18) {
               }
            }

            if (var7.tracks.isEmpty() && var7.continuationToken.isEmpty()) {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
               break;
            }

            var3.addAll(var7.tracks);
            if (!var7.continuationToken.isEmpty() && !var7.continuationToken.equals(var0.ytWebToken)) {
               var0.ytWebToken = var7.continuationToken;
            } else {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
            }
         } catch (Throwable var19) {
            var0.ytWebToken = "";
            var0.ytWebExhausted = true;
            break;
         }
      }

      return var3;
   }

   public static dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult parseYoutubeMusicJson(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = "";
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var3 = JsonParser.parseString(var0);
            ArrayList<JsonObject> var4 = new ArrayList<>();
            collectRenderers(var3, var4);
            var2 = extractContinuationToken(var3);
            LinkedHashSet var5 = new LinkedHashSet();

            for (JsonObject var7 : var4) {
               String var9 = extractVideoId(var7);
               if (!var9.isEmpty() && var5.add(var9)) {
                  String var10 = "";
                  String var11 = "";
                  String var12 = "";
                  long var13 = 0L;
                  if (var7.has("flexColumns") && var7.get("flexColumns").isJsonArray()) {
                     JsonArray var15 = var7.getAsJsonArray("flexColumns");
                     if (var15.size() >= 1) {
                        var10 = readFlexText(var15.get(0));
                     }

                     if (var15.size() >= 2) {
                        String var16 = readFlexText(var15.get(1));

                        for (String var20 : var16.split(" • ")) {
                           String var21 = var20.trim();
                           if (!var21.isEmpty() && !var21.equalsIgnoreCase("Song") && !var21.equalsIgnoreCase("Video")) {
                              long var22 = parseDurationMs(var21);
                              if (var22 > 0L) {
                                 var13 = var22;
                              } else if (var11.isEmpty()) {
                                 var11 = var21;
                              } else if (var12.isEmpty()) {
                                 var12 = var21;
                              }
                           }
                        }
                     }
                  }

                  if (!var10.isEmpty()) {
                     String var8 = extractThumbnail(var7);
                     var1.add(
                        new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                           "yt-" + var9,
                           "YT Music",
                           var10,
                           var11.isEmpty() ? "YouTube Music" : var11,
                           var12,
                           var13,
                           "",
                           null,
                           var8,
                           "https://music.youtube.com/watch?v=" + var9,
                           "",
                           var9,
                           false
                        )
                     );
                  }
               }
            }
         } catch (Throwable var24) {
         }

         return new dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult(var1, var2);
      } else {
         return new dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult(var1, "");
      }
   }

   public static dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0) {
      return parseYoutubeWebJson(var0, 900000L);
   }

   public static dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0, long var1) {
      ArrayList var5 = new ArrayList();
      String var6 = "";
      long var3 = var1 > 0L ? var1 : 900000L;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var9 = JsonParser.parseString(var0);
            ArrayList<JsonObject> var10 = new ArrayList<>();
            collectVideoRenderers(var9, var10);
            var6 = extractContinuationToken(var9);
            LinkedHashSet var11 = new LinkedHashSet();

            for (JsonObject var13 : var10) {
               String var16 = str(var13, "videoId");
               if (!var16.isEmpty() && var11.add(var16) && !isShortsOrLiveVideo(var13)) {
                  String var17 = readRunsOrSimpleText(var13.get("title"));
                  if (var17.isEmpty()) {
                     var17 = readRunsOrSimpleText(var13.get("headline"));
                  }

                  if (!(var17 = var17.replaceFirst("^\\(\\d+\\)\\s*", "").replaceAll("(?i)\\s*[-–—|]\\s*youtube(\\s*music)?\\s*$", "").trim()).isEmpty()) {
                     String var18 = readRunsOrSimpleText(var13.get("ownerText"));
                     if (var18.isEmpty()) {
                        var18 = readRunsOrSimpleText(var13.get("longBylineText"));
                     }

                     if (var18.isEmpty()) {
                        var18 = readRunsOrSimpleText(var13.get("shortBylineText"));
                     }

                     var18 = var18.replaceAll("(?i)\\s*-\\s*topic$", "").trim();
                     String var19 = readRunsOrSimpleText(var13.get("lengthText"));
                     long var20 = parseDurationMs(var19);
                     if (var20 <= 0L || var20 >= 30000L && var20 <= var3) {
                        String var22 = "";
                        JsonArray var14;
                        JsonObject var15;
                        if (var13.has("thumbnail")
                           && var13.get("thumbnail").isJsonObject()
                           && (var15 = var13.getAsJsonObject("thumbnail")).has("thumbnails")
                           && var15.get("thumbnails").isJsonArray()
                           && (var14 = var15.getAsJsonArray("thumbnails")).size() > 0
                           && var14.get(var14.size() - 1).isJsonObject()) {
                           var22 = str(var14.get(var14.size() - 1).getAsJsonObject(), "url");
                        }

                        if (var22.isEmpty()) {
                           var22 = "https://i.ytimg.com/vi/" + var16 + "/mqdefault.jpg";
                        }

                        var5.add(
                           new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                              "yt-" + var16,
                              "YouTube",
                              var17,
                              var18.isEmpty() ? "YouTube" : var18,
                              "",
                              var20,
                              "",
                              null,
                              var22,
                              "https://www.youtube.com/watch?v=" + var16,
                              "",
                              var16,
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var23) {
         }

         return new dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult(var5, var6);
      } else {
         return new dev.nebulamusicmusic.media.NativeMusicHub.YtBatchResult(var5, "");
      }
   }

   public static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> mergeYoutubeDualSource(
      List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var0, List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1, int var2
   ) {
      ArrayList var4 = new ArrayList();
      LinkedHashSet var5 = new LinkedHashSet();
      if (var0 != null) {
         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var7 : var0) {
            if (var4.size() >= var2) {
               break;
            }

            if (var7 != null) {
               String var3 = !var7.ytVideoId.isEmpty() ? var7.ytVideoId : var7.id;
               if (var3.isEmpty() || var5.add(var3)) {
                  var4.add(var7);
               }
            }
         }
      }

      if (var1 != null) {
         for (dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var11 : var1) {
            if (var4.size() >= var2) {
               break;
            }

            if (var11 != null) {
               String var9 = !var11.ytVideoId.isEmpty() ? var11.ytVideoId : var11.id;
               if (var9.isEmpty() || var5.add(var9)) {
                  var4.add(var11);
               }
            }
         }
      }

      return var4;
   }

   private static boolean isShortsOrLiveVideo(JsonObject var0) {
      try {
         if (var0.has("navigationEndpoint") && var0.get("navigationEndpoint").isJsonObject()) {
            JsonObject var2 = var0.getAsJsonObject("navigationEndpoint");
            if (var2.has("reelWatchEndpoint")) {
               return true;
            }

            JsonObject var1;
            if (var2.has("commandMetadata")
               && var2.get("commandMetadata").isJsonObject()
               && (var1 = var2.getAsJsonObject("commandMetadata")).has("webCommandMetadata")
               && var1.get("webCommandMetadata").isJsonObject()
               && str(var1.getAsJsonObject("webCommandMetadata"), "url").contains("/shorts/")) {
               return true;
            }
         }

         if (!var0.has("lengthText")) {
            return true;
         }

         if (var0.has("badges") && var0.get("badges").isJsonArray()) {
            for (JsonElement var8 : var0.getAsJsonArray("badges")) {
               JsonObject var3;
               if (var8.isJsonObject() && (var3 = var8.getAsJsonObject()).has("metadataBadgeRenderer") && var3.get("metadataBadgeRenderer").isJsonObject()) {
                  String var4 = str(var3.getAsJsonObject("metadataBadgeRenderer"), "style");
                  String var5 = str(var3.getAsJsonObject("metadataBadgeRenderer"), "label").toUpperCase(Locale.ROOT);
                  if (var4.contains("LIVE") || var5.equals("LIVE") || var5.contains("SHORTS")) {
                     return true;
                  }
               }
            }
         }
      } catch (Throwable var6) {
      }

      return false;
   }

   private static String readRunsOrSimpleText(JsonElement var0) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var1 = var0.getAsJsonObject();
         String var2 = str(var1, "simpleText");
         if (!var2.isEmpty()) {
            return var2.trim();
         }

         if (var1.has("runs") && var1.get("runs").isJsonArray()) {
            StringBuilder var3 = new StringBuilder();

            for (JsonElement var5 : var1.getAsJsonArray("runs")) {
               String var6;
               if (var5.isJsonObject() && !(var6 = str(var5.getAsJsonObject(), "text")).isEmpty()) {
                  var3.append(var6);
               }
            }

            return var3.toString().trim();
         } else {
            return "";
         }
      } else {
         return "";
      }
   }

   private static void collectVideoRenderers(JsonElement var0, List<JsonObject> var1) {
      if (var0 != null) {
         if (!var0.isJsonObject()) {
            if (var0.isJsonArray()) {
               for (JsonElement var3 : var0.getAsJsonArray()) {
                  collectVideoRenderers(var3, var1);
               }
            }
         } else {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("videoRenderer") && var5.get("videoRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("videoRenderer"));
            } else if (var5.has("compactVideoRenderer") && var5.get("compactVideoRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("compactVideoRenderer"));
            } else if (var5.has("videoWithContextRenderer") && var5.get("videoWithContextRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("videoWithContextRenderer"));
            }

            for (String var4 : var5.keySet()) {
               collectVideoRenderers(var5.get(var4), var1);
            }
         }
      }
   }

   public static String extractContinuationToken(JsonElement var0) {
      if (var0 == null) {
         return "";
      }

      if (!var0.isJsonObject()) {
         if (var0.isJsonArray()) {
            for (JsonElement var2 : var0.getAsJsonArray()) {
               String var3 = extractContinuationToken(var2);
               if (!var3.isEmpty()) {
                  return var3;
               }
            }
         }
      } else {
         JsonObject var11 = var0.getAsJsonObject();
         String var7;
         JsonObject var10;
         if (var11.has("continuationEndpoint")
            && var11.get("continuationEndpoint").isJsonObject()
            && (var10 = var11.getAsJsonObject("continuationEndpoint")).has("continuationCommand")
            && var10.get("continuationCommand").isJsonObject()
            && !(var7 = str(var10.getAsJsonObject("continuationCommand"), "token")).isEmpty()) {
            return var7;
         }

         if (var11.has("nextContinuationData")
            && var11.get("nextContinuationData").isJsonObject()
            && !(var7 = str(var11.getAsJsonObject("nextContinuationData"), "continuation")).isEmpty()) {
            return var7;
         }

         if (var11.has("continuationCommand")
            && var11.get("continuationCommand").isJsonObject()
            && !(var7 = str(var11.getAsJsonObject("continuationCommand"), "token")).isEmpty()) {
            return var7;
         }

         for (String var5 : var11.keySet()) {
            String var6 = extractContinuationToken(var11.get(var5));
            if (!var6.isEmpty()) {
               return var6;
            }
         }
      }

      return "";
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0) {
      return searchCatalogFallbackTracks(var0, 60);
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0, int var1) {
      ArrayList var8 = new ArrayList();

      try {
         String var7 = "https://music.163.com/api/search/get?s=" + URLEncoder.encode(var0, StandardCharsets.UTF_8) + "&type=1&limit=" + var1;
         String var6 = httpGetNetease(var7);
         JsonObject var9;
         if (var6 != null
            && var6.trim().startsWith("{")
            && (var9 = JsonParser.parseString(var6).getAsJsonObject()).has("result")
            && var9.get("result").isJsonObject()
            && var9.getAsJsonObject("result").has("songs")) {
            for (JsonElement var11 : var9.getAsJsonObject("result").getAsJsonArray("songs")) {
               if (var11.isJsonObject()) {
                  JsonObject var12 = var11.getAsJsonObject();
                  String var4 = str(var12, "id");
                  String var3 = str(var12, "name");
                  if (!var4.isEmpty() && !var3.isEmpty()) {
                     StringBuilder var2 = new StringBuilder();
                     if (var12.has("artists") && var12.get("artists").isJsonArray()) {
                        for (JsonElement var14 : var12.getAsJsonArray("artists")) {
                           String var15;
                           if (var14.isJsonObject() && !(var15 = str(var14.getAsJsonObject(), "name")).isEmpty()) {
                              if (var2.length() > 0) {
                                 var2.append(", ");
                              }

                              var2.append(var15);
                           }
                        }
                     }

                     String var27 = var12.has("album") && var12.get("album").isJsonObject() ? str(var12.getAsJsonObject("album"), "name") : "";
                     long var28 = longVal(var12, "duration");
                     String var16 = var2.toString();
                     if (!hasDisallowedStrictAlt(var0, "", var3, var16)) {
                        var8.add(
                           new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                              "ne-" + var4, "YT Music", var3, var16, var27, var28, "", null, "", "https://music.163.com/#/song?id=" + var4, "", "", false
                           )
                        );
                     }
                  }
               }
            }
         }
      } catch (Throwable var18) {
      }

      if (var8.isEmpty() && !isHostTripped("https://music-api.gdstudio.xyz")) {
         try {
            String var23 = "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name="
               + URLEncoder.encode(var0, StandardCharsets.UTF_8)
               + "&count="
               + Math.min(var1, 50);
            String var22 = httpGet(var23);
            if (var22 != null && var22.trim().startsWith("[")) {
               for (JsonElement var25 : JsonParser.parseString(var22).getAsJsonArray()) {
                  if (var25.isJsonObject()) {
                     JsonObject var26 = var25.getAsJsonObject();
                     String var5 = str(var26, "id");
                     String var21 = str(var26, "name");
                     if (!var5.isEmpty() && !var21.isEmpty()) {
                        String var20 = joinArtists(var26.get("artist"));
                        if (!hasDisallowedStrictAlt(var0, "", var21, var20)) {
                           String var19 = str(var26, "album");
                           var8.add(
                              new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                                 "ne-" + var5, "YT Music", var21, var20, var19, 0L, "", null, "", "https://music.163.com/#/song?id=" + var5, "", "", false
                              )
                           );
                        }
                     }
                  }
               }
            }
         } catch (Throwable var17) {
         }
      }

      return var8;
   }

   public static void resolveFullAudio(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      resolveFullAudio(var0, 0L);
   }

   public static void resolveFullAudio(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0, long var1) {
      if (var0 != null && !isPlayCancelled(var1)) {
         if (var0.localPath != null && Files.exists(var0.localPath)) {
            var0.preview = false;
         } else if (var0.streamUrl == null || var0.streamUrl.isBlank() || var0.preview || isDeprecatedPreviewUrl(var0.streamUrl)) {
            Path var3 = findLocalMatch(var0.artist, var0.title);
            if (var3 != null) {
               var0.localPath = var3;
               var0.streamUrl = var3.toUri().toString();
               var0.preview = false;
            } else {
               try {
                  boolean var5 = !var0.ytVideoId.isEmpty()
                     && ("YouTube".equals(var0.platform) || var0.durationMs > 600000L || isNonStandardMusicVersion(var0.title));
                  String var4;
                  if (var5 && !isPlayCancelled(var1) && !(var4 = resolveYoutubeDirectStream(var0.ytVideoId, var0, var1)).isEmpty()) {
                     var0.streamUrl = var4;
                     var0.preview = false;
                     ensurePairedLyricsAsync(var0);
                     return;
                  }

                  if (!isPlayCancelled(var1)
                     && var0.durationMs <= 900000L
                     && !(var4 = resolveCatalogFullStream(var0.artist, var0.title, var0, false, var1)).isEmpty()) {
                     var0.streamUrl = var4;
                     var0.preview = false;
                     ensurePairedLyricsAsync(var0);
                     return;
                  }

                  if (!var5
                     && !isPlayCancelled(var1)
                     && !var0.ytVideoId.isEmpty()
                     && !(var4 = resolveYoutubeDirectStream(var0.ytVideoId, var0, var1)).isEmpty()) {
                     var0.streamUrl = var4;
                     var0.preview = false;
                     ensurePairedLyricsAsync(var0);
                     return;
                  }

                  if (!isPlayCancelled(var1)
                     && var0.durationMs <= 900000L
                     && !(var4 = resolveCatalogFullStream(var0.artist, var0.title, var0, true, var1)).isEmpty()) {
                     var0.streamUrl = var4;
                     var0.preview = false;
                     ensurePairedLyricsAsync(var0);
                  }
               } catch (Throwable var7) {
                  Nebula.LOG.warn("[Nebula] resolveFullAudio error for {}: {}", new Object[]{var0.title, var7.toString()});
               }
            }
         }
      }
   }

   public static String resolveYoutubeAudioUrl(String var0, String var1, String var2, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var3) {
      boolean var6 = var3 != null && var3.durationMs > 900000L;
      boolean var5 = var0 != null
         && !var0.isBlank()
         && (var3 == null || "YouTube".equals(var3.platform) || var3.durationMs > 600000L || isNonStandardMusicVersion(var2));
      String var4;
      if (var5 && !(var4 = resolveYoutubeDirectStream(var0, var3)).isEmpty()) {
         ensurePairedLyricsAsync(var3);
         return var4;
      } else if (!var6 && !(var4 = resolveCatalogFullStream(var1, var2, var3, false)).isEmpty()) {
         ensurePairedLyricsAsync(var3);
         return var4;
      } else if (!var5 && var0 != null && !var0.isBlank() && !(var4 = resolveYoutubeDirectStream(var0, var3)).isEmpty()) {
         ensurePairedLyricsAsync(var3);
         return var4;
      } else {
         return var6 ? "" : resolveFallbackAudioUrl(var1, var2, var3);
      }
   }

   public static String resolveFallbackAudioUrl(String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2) {
      if (var2 != null && !var2.ytVideoId.isEmpty()) {
         String var3 = resolveYoutubeDirectStream(var2.ytVideoId, var2);
         if (!var3.isEmpty() && !var2.rejectedStreamUrls.contains(var3)) {
            ensurePairedLyricsAsync(var2);
            return var3;
         }
      }

      String var8 = resolveCatalogFullStream(var0, var1, var2, true);
      if (var8.isEmpty() || var2 != null && var2.rejectedStreamUrls.contains(var8)) {
         if (sawHttp403) {
            return "";
         }

         String var4 = ((var0 == null ? "" : var0) + " " + (var1 == null ? "" : var1)).trim();
         if (!var4.isEmpty()) {
            try {
               List var6 = fetchYoutubeMusic(var4);
               String var5;
               if (!var6.isEmpty()
                  && !((dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var6.get(0)).ytVideoId.isEmpty()
                  && !(var5 = resolveYoutubeDirectStream(((dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var6.get(0)).ytVideoId, var2)).isEmpty()
                  && (var2 == null || !var2.rejectedStreamUrls.contains(var5))) {
                  if (var2 != null && var2.durationMs <= 0L && ((dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var6.get(0)).durationMs > 0L) {
                     var2.durationMs = ((dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack)var6.get(0)).durationMs;
                  }

                  ensurePairedLyricsAsync(var2);
                  return var5;
               }
            } catch (Throwable var7) {
            }
         }

         return "";
      } else {
         ensurePairedLyricsAsync(var2);
         return var8;
      }
   }

   private static void ensurePairedLyricsAsync(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty() && var0.durationMs <= 900000L) {
         if (LyricsFetcher.getPairedLyrics(var0.id, var0.artist, var0.title, var0.durationMs) == null) {
            String var1 = (var0.id + "|" + var0.artist + "|" + var0.title).toLowerCase(Locale.ROOT);
            if (LYRICS_IN_FLIGHT.add(var1)) {
               LYRICS_BG_POOL.submit(() -> {
                  try {
                     ensurePairedLyricsForTrack(var0);
                  } finally {
                     LYRICS_IN_FLIGHT.remove(var1);
                  }
               });
            }
         }
      }
   }

   private static void ensurePairedLyricsForTrack(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty() && var0.durationMs <= 900000L) {
         if (LyricsFetcher.getPairedLyrics(var0.id, var0.artist, var0.title, var0.durationMs) == null) {
            try {
               Lyrics var1 = LyricsFetcher.fetchUnified(var0.id, var0.artist, var0.title, var0.album, var0.durationMs);
               if (var1 != null && var1.synced) {
                  LyricsFetcher.registerPairedLyrics(var0.id, var0.artist, var0.title, var1, var0.durationMs);
               }
            } catch (Throwable var2) {
            }
         }
      }
   }

   private static void applyWinningStreamMetadata(
      dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var0, dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var1
   ) {
      if (var0 != null && var1 != null && var1.url != null && !var1.url.isEmpty()) {
         synchronized (var0) {
            var0.preview = false;
            if (var1.durationMs > 0L && (var0.durationMs <= 0L || Math.abs(var1.durationMs - var0.durationMs) <= 6000L)) {
               var0.durationMs = var1.durationMs;
            }
         }
      }
   }

   private static int applyDurationScore(int var0, long var1, long var3, boolean var5) {
      if (var1 > 0L && var3 > 0L) {
         long var6 = Math.abs(var3 - var1);
         if (!var5 && var6 > 6000L) {
            return Integer.MIN_VALUE;
         }

         if (var6 > 6000L) {
            return var0 - 350 - (int)Math.min(400L, (var6 - 6000L) / 250L);
         }

         int var8 = 160 - (int)(var6 * 160L / 6000L);
         return var0 + var8;
      } else {
         return var0;
      }
   }

   private static String resolveCatalogFullStream(String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3) {
      return resolveCatalogFullStream(var0, var1, var2, var3, 0L);
   }

   private static String resolveCatalogFullStream(String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3, long var4) {
      if (isPlayCancelled(var4)) {
         return "";
      }

      String var7 = var0 == null ? "" : var0.trim();
      String var6 = var1 == null ? "" : var1.trim();
      if ((var7 + " " + var6).trim().isEmpty()) {
         return "";
      }

      long var9 = var2 != null ? var2.durationMs : 0L;
      boolean var11 = isHostTripped("https://music-api.gdstudio.xyz");
      CompletableFuture var12 = var11
         ? CompletableFuture.completedFuture(null)
         : CompletableFuture.supplyAsync(() -> resolveViaUnifiedNetease(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var13 = CompletableFuture.supplyAsync(() -> resolveViaSoundCloudProgressive(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var14 = CompletableFuture.supplyAsync(() -> resolveViaJioSaavn(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var15 = CompletableFuture.supplyAsync(() -> resolveViaAudius(var7, var6, var2, var3), HUB_IO_POOL);
      dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var16 = null;
      if (!var11) {
         try {
            dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var17 = (dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice)var12.get(1800L, TimeUnit.MILLISECONDS);
            if (var17 != null && !var17.url.isEmpty()) {
               boolean var18 = var9 <= 0L || var17.durationMs > 0L && Math.abs(var17.durationMs - var9) <= 1500L;
               if (var18 && var17.score >= (var9 > 0L ? 210 : 115)) {
                  applyWinningStreamMetadata(var2, var17);
                  return var17.url;
               }

               var16 = var17;
            }
         } catch (Throwable var27) {
         }
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var28 = null;
      dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var29 = null;
      dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var19 = null;

      try {
         var28 = (dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice)var13.join();
      } catch (Throwable var26) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      try {
         var29 = (dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice)var14.join();
      } catch (Throwable var25) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      try {
         var19 = (dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice)var15.join();
      } catch (Throwable var24) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      for (dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice var23 : new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice[]{var28, var29, var19}) {
         if (var23 != null && !var23.url.isEmpty() && (var16 == null || var23.score > var16.score)) {
            var16 = var23;
         }
      }

      if (var16 != null && !var16.url.isEmpty()) {
         applyWinningStreamMetadata(var2, var16);
         return var16.url;
      } else {
         return "";
      }
   }

   private static dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice resolveViaUnifiedNetease(
      String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3
   ) {
      if (isHostTripped("https://music-api.gdstudio.xyz")) {
         return null;
      }

      try {
         ArrayList<dev.nebulamusicmusic.media.NativeMusicHub.Candidate> var13 = new ArrayList<>();
         long var11 = var2 != null ? var2.durationMs : 0L;
         String var10;
         if (var2 != null && var2.id != null && var2.id.startsWith("ne-") && !(var10 = var2.id.substring(3).trim()).isEmpty()) {
            var13.add(new dev.nebulamusicmusic.media.NativeMusicHub.Candidate(var10, var1, var0, var11, 1000));
         }

         String var9;
         JsonObject var16;
         if ((
                  var9 = httpGetNetease(
                     "https://music.163.com/api/search/get?s="
                        + URLEncoder.encode(var10 = (var0 + " " + var1).trim(), StandardCharsets.UTF_8)
                        + "&type=1&limit=12"
                  )
               )
               != null
            && var9.trim().startsWith("{")
            && (var16 = JsonParser.parseString(var9).getAsJsonObject()).has("result")
            && var16.get("result").isJsonObject()
            && var16.getAsJsonObject("result").has("songs")) {
            for (JsonElement var18 : var16.getAsJsonObject("result").getAsJsonArray("songs")) {
               if (var18.isJsonObject()) {
                  JsonObject var7 = var18.getAsJsonObject();
                  String var6 = str(var7, "id");
                  String var5 = str(var7, "name");
                  if (!var6.isEmpty() && !var5.isEmpty()) {
                     StringBuilder var4 = new StringBuilder();
                     if (var7.has("artists") && var7.get("artists").isJsonArray()) {
                        for (JsonElement var20 : var7.getAsJsonArray("artists")) {
                           String var21;
                           if (var20.isJsonObject() && !(var21 = str(var20.getAsJsonObject(), "name")).isEmpty()) {
                              if (var4.length() > 0) {
                                 var4.append(", ");
                              }

                              var4.append(var21);
                           }
                        }
                     }

                     String var50 = var4.toString();
                     if (!hasDisallowedStrictAlt(var1, var0, var5, var50)) {
                        long var53 = longVal(var7, "duration");
                        int var22 = scoreMatch(var1, var0, var5, var50);
                        if (var22 >= (var3 ? 10 : 35)) {
                           var22 = applyDurationScore(var22, var11, var53, var3);
                           if (var22 != Integer.MIN_VALUE) {
                              var13.add(new dev.nebulamusicmusic.media.NativeMusicHub.Candidate(var6, var5, var50, var53, var22));
                           }
                        }
                     }
                  }
               }
            }
         }

         String var8;
         if (var13.isEmpty()
            && (
                  var8 = httpGet(
                     "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name=" + URLEncoder.encode(var10, StandardCharsets.UTF_8) + "&count=8"
                  )
               )
               != null
            && var8.trim().startsWith("[")) {
            for (JsonElement var48 : JsonParser.parseString(var8).getAsJsonArray()) {
               if (var48.isJsonObject()) {
                  JsonObject var43 = var48.getAsJsonObject();
                  String var42 = str(var43, "url_id");
                  if (var42.isEmpty()) {
                     var42 = str(var43, "id");
                  }

                  String var40 = str(var43, "name");
                  String var39 = joinArtists(var43.get("artist"));
                  int var51;
                  if (!var42.isEmpty()
                     && !var40.isEmpty()
                     && !hasDisallowedStrictAlt(var1, var0, var40, var39)
                     && (var51 = scoreMatch(var1, var0, var40, var39)) >= (var3 ? 10 : 35)) {
                     var13.add(new dev.nebulamusicmusic.media.NativeMusicHub.Candidate(var42, var40, var39, 0L, var51));
                  }
               }
            }
         }

         var13.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));
         var8 = "";
         dev.nebulamusicmusic.media.NativeMusicHub.Candidate var47 = null;
         int var49 = var13.isEmpty() ? 0 : ((dev.nebulamusicmusic.media.NativeMusicHub.Candidate)var13.get(0)).score;

         for (int var52 = 0; var52 < Math.min(4, var13.size()); var52++) {
            dev.nebulamusicmusic.media.NativeMusicHub.Candidate var54 = (dev.nebulamusicmusic.media.NativeMusicHub.Candidate)var13.get(var52);
            if (var47 != null && var54.score < var49 - 20) {
               break;
            }

            String var41 = "";

            for (String var24 : new String[]{"320", "192", "128"}) {
               if (isHostTripped("https://music-api.gdstudio.xyz")) {
                  break;
               }

               String var25 = httpGet(
                  "https://music-api.gdstudio.xyz/api.php?types=url&source=netease&id=" + URLEncoder.encode(var54.id, StandardCharsets.UTF_8) + "&br=" + var24
               );
               if (var25 != null && var25.trim().startsWith("{")) {
                  JsonObject var26 = JsonParser.parseString(var25).getAsJsonObject();
                  String var27 = str(var26, "url");
                  long var28 = longVal(var26, "size");
                  long var30 = var54.durationMs > 60000L ? var54.durationMs / 1000L : 0L;
                  long var32 = "320".equals(var24) ? 22000L : ("192".equals(var24) ? 14000L : 10500L);
                  long var34 = var30 > 0L ? Math.max(1000000L, var30 * var32) : 1000000L;
                  boolean var36 = var2 != null && var2.rejectedStreamUrls.contains(var27);
                  if (!var27.isEmpty() && !var36 && !isDeprecatedPreviewUrl(var27) && (var28 <= 0L || var28 >= var34) && probeAudioStream(var27)) {
                     var41 = var27;
                     break;
                  }
               }
            }

            if (!var41.isEmpty()) {
               long var56 = var54.durationMs > 0L ? var54.durationMs : var11;
               Lyrics var59 = null;

               try {
                  long var60 = Long.parseLong(var54.id);
                  var59 = LyricsFetcher.fetchNeteaseLyricsById(var60, var0, var1, var56);
               } catch (Throwable var37) {
               }

               if (var59 != null && var59.synced) {
                  if (var2 != null) {
                     long var61 = var2.durationMs > 0L ? var2.durationMs : var54.durationMs;
                     LyricsFetcher.registerPairedLyrics(var2.id, var2.artist, var2.title, var59, var61);
                  }

                  return new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice(var41, var54.score + 20, var54.durationMs, "netease");
               }

               if (var47 == null) {
                  var8 = var41;
                  var47 = var54;
               }
            }
         }

         if (var47 != null && !var8.isEmpty()) {
            return new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice(var8, var47.score, var47.durationMs, "netease");
         }
      } catch (Throwable var38) {
      }

      return null;
   }

   private static dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice resolveViaJioSaavn(
      String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3
   ) {
      try {
         String var4 = extractEffectiveTargetArtist(var0, var1);
         if (var4.isEmpty()) {
            return null;
         }

         String var6 = (var4 + " " + var1).trim();
         String var7 = httpGet(
            "https://www.jiosaavn.com/api.php?__call=search.getResults&_format=json&_marker=0&api_version=4&ctx=web6dot0&n=8&p=1&q="
               + URLEncoder.encode(var6, StandardCharsets.UTF_8)
         );
         if (var7 == null || !var7.trim().startsWith("{")) {
            return null;
         }

         JsonObject var8 = JsonParser.parseString(var7).getAsJsonObject();
         if (!var8.has("results") || !var8.get("results").isJsonArray()) {
            return null;
         }

         long var9 = var2 != null ? var2.durationMs : 0L;
         ArrayList<dev.nebulamusicmusic.media.NativeMusicHub.Candidate> var11 = new ArrayList<>();

         for (JsonElement var13 : var8.getAsJsonArray("results")) {
            if (var13.isJsonObject()) {
               JsonObject var17 = var13.getAsJsonObject();
               String var5 = str(var17, "title");
               JsonObject var18 = var17.has("more_info") && var17.get("more_info").isJsonObject() ? var17.getAsJsonObject("more_info") : null;
               String var16;
               if (var18 != null && !(var16 = str(var18, "encrypted_media_url")).isEmpty()) {
                  long var19 = 0L;

                  try {
                     String var15 = str(var18, "duration");
                     if (!var15.isEmpty()) {
                        var19 = Long.parseLong(var15);
                     }
                  } catch (Throwable var22) {
                  }

                  if (var19 <= 0L || var19 >= 45L) {
                     String var29 = str(var18, "singers");
                     if (var29.isEmpty()) {
                        var29 = str(var17, "subtitle");
                     }

                     int var14;
                     if (!(artistSimilarity(var4, var29) < 0.75)
                        && !hasDisallowedStrictAlt(var1, var4, var5, var29)
                        && (var14 = scoreMatch(var1, var4, var5, var29)) >= 45) {
                        var14 = applyDurationScore(var14, var9, var19 * 1000L, var3);
                        if (var14 != Integer.MIN_VALUE && var14 >= 50) {
                           dev.nebulamusicmusic.media.NativeMusicHub.Candidate var21 = new dev.nebulamusicmusic.media.NativeMusicHub.Candidate(
                              var16, var5, var29, var19 * 1000L, var14
                           );
                           var21.flag = "true".equalsIgnoreCase(str(var18, "320kbps"));
                           var11.add(var21);
                        }
                     }
                  }
               }
            }
         }

         var11.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var25 = 0; var25 < Math.min(2, var11.size()); var25++) {
            dev.nebulamusicmusic.media.NativeMusicHub.Candidate var26 = (dev.nebulamusicmusic.media.NativeMusicHub.Candidate)var11.get(var25);
            String var28 = decryptJioSaavnUrl(var26.id);
            if (!var28.isEmpty()) {
               String var24 = var26.flag ? var28.replace("_96.mp4", "_320.mp4") : var28.replace("_96.mp4", "_160.mp4");
               if ((var2 == null || !var2.rejectedStreamUrls.contains(var24)) && probeAudioStream(var24)) {
                  return new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice(var24, var26.score + 4, var26.durationMs, "jiosaavn");
               }
            }
         }
      } catch (Throwable var23) {
      }

      return null;
   }

   private static dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice resolveViaAudius(
      String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3
   ) {
      try {
         String var4 = extractEffectiveTargetArtist(var0, var1);
         if (var4.isEmpty()) {
            return null;
         }

         String var5 = (var4 + " " + var1).trim();
         String var6 = httpGet("https://api.audius.co/v1/tracks/search?query=" + URLEncoder.encode(var5, StandardCharsets.UTF_8) + "&app_name=Nebula");
         if (var6 == null || !var6.trim().startsWith("{")) {
            return null;
         }

         JsonObject var7 = JsonParser.parseString(var6).getAsJsonObject();
         if (!var7.has("data") || !var7.get("data").isJsonArray()) {
            return null;
         }

         long var8 = var2 != null ? var2.durationMs : 0L;
         String var10 = normalizeKeywordText((var1 == null ? "" : var1) + " " + var4);
         ArrayList<dev.nebulamusicmusic.media.NativeMusicHub.Candidate> var11 = new ArrayList<>();

         for (JsonElement var13 : var7.getAsJsonArray("data")) {
            if (var13.isJsonObject()) {
               JsonObject var18 = var13.getAsJsonObject();
               String var19 = str(var18, "id");
               String var20 = str(var18, "title");
               long var16 = longVal(var18, "duration");
               if (!var19.isEmpty() && !var20.isEmpty() && (var16 <= 0L || var16 >= 45L)) {
                  JsonObject var21 = var18.has("user") && var18.get("user").isJsonObject() ? var18.getAsJsonObject("user") : null;
                  if (var21 != null && boolVal(var21, "is_verified")) {
                     String var14 = str(var21, "name");
                     if (!(artistSimilarity(var4, var14) < 0.75)) {
                        String var22 = normalizeKeywordText(var20);
                        if ((
                              !var22.contains("8d")
                                    && !var22.contains("432hz")
                                    && !var22.contains("reverb")
                                    && !var22.contains("bass boosted")
                                    && !var22.contains("pitch")
                                 || var10.contains("8d")
                                 || var10.contains("432hz")
                                 || var10.contains("reverb")
                                 || var10.contains("pitch")
                           )
                           && !hasDisallowedStrictAlt(var1, var4, var20, var14)) {
                           int var15 = scoreMatch(var1, var4, var20, var14);
                           if (var15 >= 45) {
                              var15 = applyDurationScore(var15, var8, var16 * 1000L, var3);
                              if (var15 != Integer.MIN_VALUE && var15 >= 50) {
                                 var11.add(new dev.nebulamusicmusic.media.NativeMusicHub.Candidate(var19, var20, var14, var16 * 1000L, var15));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         var11.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var24 = 0; var24 < Math.min(2, var11.size()); var24++) {
            dev.nebulamusicmusic.media.NativeMusicHub.Candidate var25 = (dev.nebulamusicmusic.media.NativeMusicHub.Candidate)var11.get(var24);
            String var26 = "https://api.audius.co/v1/tracks/" + URLEncoder.encode(var25.id, StandardCharsets.UTF_8) + "/stream?app_name=Nebula";
            if ((var2 == null || !var2.rejectedStreamUrls.contains(var26)) && probeAudioStream(var26)) {
               return new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice(var26, var25.score, var25.durationMs, "audius");
            }
         }
      } catch (Throwable var23) {
      }

      return null;
   }

   private static dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice resolveViaSoundCloudProgressive(
      String var0, String var1, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var2, boolean var3
   ) {
      try {
         String var4 = getSoundCloudClientId();
         if (var4.isEmpty()) {
            return null;
         }

         String var5 = (var0 + " " + var1).trim();
         String var6 = httpGet(
            "https://api-v2.soundcloud.com/search/tracks?q=" + URLEncoder.encode(var5, StandardCharsets.UTF_8) + "&client_id=" + var4 + "&limit=15"
         );
         if (var6 == null || !var6.trim().startsWith("{")) {
            cachedSoundCloudClientId = "";
            return null;
         }

         JsonObject var7 = JsonParser.parseString(var6).getAsJsonObject();
         if (!var7.has("collection") || !var7.get("collection").isJsonArray()) {
            return null;
         }

         long var8 = var2 != null ? var2.durationMs : 0L;
         ArrayList<JsonObject> var10 = new ArrayList<>();
         ArrayList<Integer> var11 = new ArrayList<>();

         for (JsonElement var13 : var7.getAsJsonArray("collection")) {
            if (var13.isJsonObject()) {
               JsonObject var14 = var13.getAsJsonObject();
               long var15 = longVal(var14, "duration");
               if (var15 >= 45000L) {
                  String var17 = str(var14, "policy").toUpperCase(Locale.ROOT);
                  long var18 = longVal(var14, "full_duration");
                  if (!"SNIP".equals(var17) && !"BLOCK".equals(var17) && (var18 <= var15 + 15000L || !(var15 < var18 * 0.75))) {
                     String var20 = str(var14, "title");
                     String var21 = var14.has("user") && var14.get("user").isJsonObject() ? str(var14.getAsJsonObject("user"), "username") : "";
                     if (!hasDisallowedStrictAlt(var1, var0, var20, var21)) {
                        int var22 = scoreMatch(var1, var0, var20, var21);
                        if (var22 >= (var3 ? 20 : 40)) {
                           var22 = applyDurationScore(var22, var8, var15, var3);
                           if (var22 != Integer.MIN_VALUE && var22 >= 50) {
                              JsonObject var23 = var14.has("media") && var14.get("media").isJsonObject() ? var14.getAsJsonObject("media") : null;
                              if (var23 != null && var23.has("transcodings") && var23.get("transcodings").isJsonArray()) {
                                 var10.add(var14);
                                 var11.add(var22);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         Integer[] var32 = new Integer[var10.size()];

         for (int var33 = 0; var33 < var32.length; var33++) {
            var32[var33] = var33;
         }

         Arrays.sort(var32, (var1x, var2x) -> Integer.compare((Integer)var11.get(var2x), (Integer)var11.get(var1x)));

         for (int var34 = 0; var34 < Math.min(4, var32.length); var34++) {
            JsonObject var35 = (JsonObject)var10.get(var32[var34]);
            int var36 = (Integer)var11.get(var32[var34]);
            long var16 = longVal(var35, "duration");
            String var37 = str(var35, "track_authorization");
            JsonArray var19 = var35.getAsJsonObject("media").getAsJsonArray("transcodings");
            ArrayList<JsonObject> var38 = new ArrayList<>();

            for (JsonElement var42 : var19) {
               if (var42.isJsonObject()) {
                  JsonObject var44 = var42.getAsJsonObject();
                  if (!boolVal(var44, "snipped")) {
                     var38.add(var44);
                  }
               }
            }

            var38.sort((var0x, var1x) -> Integer.compare(scoreSoundCloudTranscoding(var1x), scoreSoundCloudTranscoding(var0x)));

            for (JsonObject var43 : var38) {
               JsonObject var45 = var43.has("format") && var43.get("format").isJsonObject() ? var43.getAsJsonObject("format") : null;
               if (var45 != null) {
                  String var24 = str(var45, "protocol").toLowerCase(Locale.ROOT);
                  if ("progressive".equals(var24) || "hls".equals(var24)) {
                     String var25 = str(var43, "url");
                     if (!var25.isEmpty()) {
                        String var26 = var25.contains("?") ? "&" : "?";
                        String var27 = var25
                           + var26
                           + "client_id="
                           + var4
                           + (var37.isEmpty() ? "" : "&track_authorization=" + URLEncoder.encode(var37, StandardCharsets.UTF_8));
                        String var28 = httpGet(var27);
                        if (var28 != null && var28.trim().startsWith("{")) {
                           String var29 = str(JsonParser.parseString(var28).getAsJsonObject(), "url");
                           if (!var29.isEmpty() && (var2 == null || !var2.rejectedStreamUrls.contains(var29))) {
                              boolean var30 = "hls".equals(var24) ? probeHlsPlaylist(var29) : probeAudioStream(var29);
                              if (var30) {
                                 Nebula.LOG
                                    .info(
                                       "[Nebula-Music] Resolved SoundCloud ({}) '{}' -> {} (score={})",
                                       new Object[]{var24, str(var35, "title"), var29, var36}
                                    );
                                 return new dev.nebulamusicmusic.media.NativeMusicHub.StreamChoice(var29, var36 + 6, var16, "soundcloud");
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var31) {
      }

      return null;
   }

   private static int scoreSoundCloudTranscoding(JsonObject var0) {
      JsonObject var1 = var0.has("format") && var0.get("format").isJsonObject() ? var0.getAsJsonObject("format") : null;
      if (var1 == null) {
         return -1;
      } else {
         String var2 = str(var1, "protocol").toLowerCase(Locale.ROOT);
         String var3 = str(var1, "mime_type").toLowerCase(Locale.ROOT);
         if ("progressive".equals(var2) && var3.contains("mpeg")) {
            return 100;
         } else if ("progressive".equals(var2)) {
            return 90;
         } else if ("hls".equals(var2) && var3.contains("mpeg")) {
            return 80;
         } else if ("hls".equals(var2) && var3.contains("mp4")) {
            return 70;
         } else {
            return "hls".equals(var2) ? 50 : 0;
         }
      }
   }

   private static boolean probeHlsPlaylist(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = httpGet(var0);
         return var1 != null && var1.contains("#EXTM3U") && (var1.contains("#EXTINF") || var1.contains("#EXT-X-STREAM-INF"));
      } else {
         return false;
      }
   }

   private static synchronized String fetchYoutubeVisitorData() {
      long var0 = System.currentTimeMillis();
      if (!cachedVisitorData.isEmpty() && var0 - cachedVisitorDataAt < 1800000L) {
         return cachedVisitorData;
      }

      try {
         String var2 = httpGetWithHeaders(
            "https://www.youtube.com/sw.js_data",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "https://www.youtube.com/"
         );
         if (var2 != null && !var2.isEmpty()) {
            Matcher var3 = Pattern.compile("\"([A-Za-z0-9_-]{10,120}=*%3D*|Cg[A-Za-z0-9_-]{10,120})\"").matcher(var2);

            while (var3.find()) {
               String var4 = var3.group(1);
               if (var4.startsWith("Cg") || var4.contains("%3D") || var4.length() >= 18) {
                  cachedVisitorData = var4.replace("%3D", "=");
                  cachedVisitorDataAt = var0;
                  return cachedVisitorData;
               }
            }
         }
      } catch (Throwable var9) {
      }

      try {
         JsonObject var10 = new JsonObject();
         var10.addProperty("clientName", "WEB");
         var10.addProperty("clientVersion", "2.20250312.04.00");
         JsonObject var11 = new JsonObject();
         var11.add("client", var10);
         JsonObject var12 = new JsonObject();
         var12.add("context", var11);
         String var5 = httpPostJsonOrigin(
            "https://www.youtube.com/youtubei/v1/visitor_id?prettyPrint=false",
            var12.toString(),
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "https://www.youtube.com"
         );
         if (var5 != null && var5.trim().startsWith("{")) {
            JsonObject var6 = JsonParser.parseString(var5).getAsJsonObject();
            if (var6.has("responseContext") && var6.get("responseContext").isJsonObject()) {
               String var7 = str(var6.getAsJsonObject("responseContext"), "visitorData");
               if (!var7.isEmpty()) {
                  cachedVisitorData = var7;
                  cachedVisitorDataAt = var0;
                  return cachedVisitorData;
               }
            }
         }
      } catch (Throwable var8) {
      }

      return cachedVisitorData;
   }

   private static String[] fetchYoutubePlayerStream(String var0, String var1, String var2, String var3, String var4) {
      try {
         String var5 = fetchYoutubeVisitorData();
         JsonObject var6 = new JsonObject();
         var6.addProperty("clientName", var1);
         var6.addProperty("clientVersion", var2);
         var6.addProperty("hl", "en");
         var6.addProperty("gl", "US");
         if (!var5.isEmpty()) {
            var6.addProperty("visitorData", var5);
         }

         if ("IOS".equals(var1)) {
            var6.addProperty("deviceMake", "Apple");
            var6.addProperty("deviceModel", "iPhone16,2");
            var6.addProperty("osName", "iOS");
            var6.addProperty("osVersion", "18.3.2.22D82");
            var6.addProperty("utcOffsetMinutes", 0);
         } else if ("ANDROID_VR".equals(var1)) {
            var6.addProperty("deviceMake", "Oculus");
            var6.addProperty("deviceModel", "Quest 3");
            var6.addProperty("osName", "Android");
            var6.addProperty("osVersion", "14");
            var6.addProperty("androidSdkVersion", 34);
            var6.addProperty("utcOffsetMinutes", 0);
         }

         JsonObject var7 = new JsonObject();
         var7.add("client", var6);
         JsonObject var8 = new JsonObject();
         var8.addProperty("html5Preference", "HTML5_PREF_WANTS");
         var8.addProperty("signatureTimestamp", 20073);
         JsonObject var9 = new JsonObject();
         var9.add("contentPlaybackContext", var8);
         JsonObject var10 = new JsonObject();
         var10.add("context", var7);
         var10.add("playbackContext", var9);
         var10.addProperty("videoId", var0);
         var10.addProperty("contentCheckOk", Boolean.TRUE);
         var10.addProperty("racyCheckOk", Boolean.TRUE);
         String var11 = httpPostJsonYoutube("https://www.youtube.com/youtubei/v1/player?prettyPrint=false", var10.toString(), var3, var4, var2, var5);
         if (var11 != null && !var11.isBlank() && var11.trim().startsWith("{")) {
            JsonObject var12 = JsonParser.parseString(var11).getAsJsonObject();
            if (var12.has("streamingData") && var12.get("streamingData").isJsonObject()) {
               JsonObject var13 = var12.getAsJsonObject("streamingData");
               String var14 = "";
               if (var13.has("adaptiveFormats") && var13.get("adaptiveFormats").isJsonArray()) {
                  var14 = pickCompatibleAudioStream(var13.getAsJsonArray("adaptiveFormats"), "mimeType", "url", "bitrate", "contentLength");
               }

               if (var14.isEmpty() && var13.has("formats") && var13.get("formats").isJsonArray()) {
                  var14 = pickCompatibleAudioStream(var13.getAsJsonArray("formats"), "mimeType", "url", "bitrate", "contentLength");
               }

               if (!var14.isEmpty() && probeAudioStream(var14, var3)) {
                  String var15 = "";
                  if (var12.has("videoDetails") && var12.get("videoDetails").isJsonObject()) {
                     var15 = str(var12.getAsJsonObject("videoDetails"), "lengthSeconds");
                  }

                  Nebula.LOG.info("[Nebula-Music] Resolved direct YT stream ({}) untuk videoId={}", var1, var0);
                  return new String[]{var14, var15, var3};
               }
            }
         }
      } catch (Throwable var16) {
         recordExceptionFailure(var16);
         Nebula.LOG.warn("[Nebula-Music] InnerTube {} gagal untuk {}: {}", new Object[]{var1, var0, var16.toString(), var16});
      }

      return null;
   }

   private static String resolveYoutubeDirectStream(String var0, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1) {
      return resolveYoutubeDirectStream(var0, var1, 0L);
   }

   private static String resolveYoutubeDirectStream(String var0, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1, long var2) {
      if (var0 != null && !var0.isBlank() && !isPlayCancelled(var2)) {
         String var4 = "com.google.android.apps.youtube.vr.oculus/1.62.27 (Linux; U; Android 14; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip";
         String var5 = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)";
         CompletableFuture var6 = CompletableFuture.supplyAsync(() -> fetchYoutubePlayerStream(var0, "ANDROID_VR", "1.62.27", var4, "28"), HUB_IO_POOL);
         CompletableFuture var7 = CompletableFuture.supplyAsync(() -> fetchYoutubePlayerStream(var0, "IOS", "20.10.4", var5, "5"), HUB_IO_POOL);
         String[] var8 = null;

         try {
            var8 = (String[])var6.join();
         } catch (Throwable var13) {
            Nebula.LOG.warn("[Nebula-Music] YT ANDROID_VR error for {}: {}", new Object[]{var0, var13.toString(), var13});
         }

         if (isPlayCancelled(var2)) {
            return "";
         }

         if (var8 == null) {
            try {
               var8 = (String[])var7.join();
            } catch (Throwable var12) {
               Nebula.LOG.warn("[Nebula-Music] YT IOS error for {}: {}", new Object[]{var0, var12.toString(), var12});
            }
         }

         if (isPlayCancelled(var2)) {
            return "";
         }

         if (var8 != null && var8[0] != null && !var8[0].isEmpty() && (var1 == null || !var1.rejectedStreamUrls.contains(var8[0]))) {
            if (var1 != null) {
               var1.preview = false;
               var1.streamUserAgent = var8.length > 2 && var8[2] != null ? var8[2] : "";
               if (var8[1] != null && !var8[1].isEmpty()) {
                  try {
                     long var9 = Long.parseLong(var8[1]) * 1000L;
                     if (var9 > 0L) {
                        var1.durationMs = var9;
                     }
                  } catch (Throwable var11) {
                  }
               }
            }

            return var8[0];
         } else {
            return "";
         }
      } else {
         return "";
      }
   }

   private static String resolveViaPiped(String var0, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1) {
      return "";
   }

   private static String resolveViaPiped(String var0, dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1, long var2) {
      return "";
   }

   private static List<String> getLiveInvidiousHosts() {
      return Collections.emptyList();
   }

   private static synchronized String getSoundCloudClientId() {
      long var0 = System.currentTimeMillis();
      if (!cachedSoundCloudClientId.isEmpty() && var0 - cachedSoundCloudClientIdAt < 3600000L) {
         return cachedSoundCloudClientId;
      }

      try {
         String var2 = httpGet("https://soundcloud.com");
         if (var2 == null || var2.isEmpty()) {
            return "";
         }

         Matcher var3 = Pattern.compile("https://a-v2\\.sndcdn\\.com/assets/[^\"]+\\.js").matcher(var2);
         ArrayList var4 = new ArrayList();

         while (var3.find()) {
            var4.add(var3.group());
         }

         for (int var5 = var4.size() - 1; var5 >= Math.max(0, var4.size() - 6); var5--) {
            String var7 = httpGet((String)var4.get(var5));
            Matcher var6;
            if (var7 != null && (var6 = Pattern.compile("client_id\\s*:\\s*\"([A-Za-z0-9]{20,40})\"").matcher(var7)).find()) {
               cachedSoundCloudClientId = var6.group(1);
               cachedSoundCloudClientIdAt = var0;
               return cachedSoundCloudClientId;
            }
         }
      } catch (Throwable var8) {
      }

      return "";
   }

   private static String decryptJioSaavnUrl(String var0) {
      try {
         byte[] var1 = Base64.getDecoder().decode(var0);
         Cipher var2 = Cipher.getInstance("DES/ECB/PKCS5Padding");
         var2.init(2, new SecretKeySpec(JIOSAAVN_DES_KEY, "DES"));
         return new String(var2.doFinal(var1), StandardCharsets.UTF_8).trim();
      } catch (Throwable var3) {
         return "";
      }
   }

   private static int scoreMatch(String var0, String var1, String var2, String var3) {
      String var4 = normalizeWords(var0);
      String var5 = normalizeWords(var1);
      String var6 = normalizeWords(var2);
      String var7 = normalizeWords(var3);
      if (var6.isEmpty()) {
         return -100;
      }

      int var8 = 0;
      if (var6.equals(var4)) {
         var8 += 60;
      } else if (!var6.contains(var4) && !var4.contains(var6)) {
         int var9 = tokenOverlap(var4, var6);
         if (var9 == 0) {
            return -50;
         }

         var8 += var9 * 18;
      } else {
         var8 += 40;
      }

      if (!var5.isEmpty()) {
         var8 += !var7.contains(var5) && !var5.contains(var7) ? tokenOverlap(var5, var7 + " " + var6) * 20 : 45;
      }

      if (hasDisallowedStrictAlt(var0, var1, var2, var3)) {
         var8 -= 500;
      }

      String var18 = normalizeKeywordText(var2);
      String var10 = normalizeKeywordText((var0 == null ? "" : var0) + " " + (var1 == null ? "" : var1));

      for (String var14 : EXTRA_ALT_KEYWORDS) {
         boolean var15 = containsKeywordToken(var18, var14);
         boolean var16 = containsKeywordToken(var10, var14);
         if (var15 && !var16) {
            var8 -= 180;
         }
      }

      return var8;
   }

   private static int tokenOverlap(String var0, String var1) {
      if (!var0.isEmpty() && !var1.isEmpty()) {
         HashSet var2 = new HashSet<>(Arrays.asList(var1.split("\\s+")));
         int var3 = 0;

         for (String var7 : var0.split("\\s+")) {
            if (var7.length() >= 2 && var2.contains(var7)) {
               var3++;
            }
         }

         return var3;
      } else {
         return 0;
      }
   }

   private static String normalizeWords(String var0) {
      return var0 == null
         ? ""
         : var0.toLowerCase(Locale.ROOT)
            .replaceAll("\\([^)]*(feat|ft|remaster|official|audio|video|lyrics)[^)]*\\)", " ")
            .replaceAll("[^a-z0-9\\s]", " ")
            .replaceAll("\\s+", " ")
            .trim();
   }

   private static String joinArtists(JsonElement var0) {
      if (var0 == null || var0.isJsonNull()) {
         return "";
      }

      if (var0.isJsonPrimitive()) {
         return primStr(var0);
      }

      if (var0.isJsonArray()) {
         StringBuilder var1 = new StringBuilder();

         for (JsonElement var3 : var0.getAsJsonArray()) {
            String var4 = primStr(var3);
            if (!var4.isEmpty()) {
               if (var1.length() > 0) {
                  var1.append(", ");
               }

               var1.append(var4);
            }
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   private static String pickCompatibleAudioStream(JsonArray var0, String var1, String var2, String var3, String var4) {
      if (var0 == null) {
         return "";
      }

      String var5 = "";
      int var6 = Integer.MIN_VALUE;
      Iterator var7 = var0.iterator();

      while (true) {
         JsonObject var9;
         String var10;
         int var13;
         boolean var14;
         while (true) {
            if (!var7.hasNext()) {
               return var5;
            }

            JsonElement var8 = (JsonElement)var7.next();
            if (var8.isJsonObject()) {
               var9 = var8.getAsJsonObject();
               var10 = str(var9, var2);
               if (!var10.isEmpty() && !isDeprecatedPreviewUrl(var10) && (!var9.has("signatureCipher") && !var9.has("cipher") || !var10.isEmpty())) {
                  String var11 = str(var9, var1).toLowerCase(Locale.ROOT);
                  String var12 = str(var9, "codec").toLowerCase(Locale.ROOT);
                  var13 = (int)longVal(var9, "itag");
                  var14 = var11.contains("audio/mpeg") || var11.contains("mp3");
                  boolean var15 = var13 == 140
                     || var13 == 139
                     || var13 == 141
                     || var11.contains("audio/mp4")
                     || var11.contains("mp4a")
                     || var12.contains("mp4a");
                  if ((var14 || var15) && !var11.contains("webm") && !var11.contains("opus") && !var11.startsWith("video/")) {
                     if (var4 == null) {
                        break;
                     }

                     String var16 = str(var9, var4);
                     if (var16.isEmpty()) {
                        break;
                     }

                     try {
                        long var17 = Long.parseLong(var16);
                        if (var17 <= 0L || var17 >= 1000000L) {
                           break;
                        }
                     } catch (Throwable var20) {
                        break;
                     }
                  }
               }
            }
         }

         int var21 = 128000;
         String var22 = str(var9, var3);
         if (!var22.isEmpty()) {
            try {
               var21 = Integer.parseInt(var22);
            } catch (Throwable var19) {
            }
         }

         int var18 = (var14 ? 2200 : (var13 == 140 ? 2100 : 1200)) + Math.min(400, var21 / 1000);
         if (var18 > var6) {
            var6 = var18;
            var5 = var10;
         }
      }
   }

   private static long parseTotalStreamBytes(int var0, HttpURLConnection var1) {
      if (var0 != 206) {
         return var1.getContentLengthLong();
      }

      String var2 = var1.getHeaderField("Content-Range");
      if (var2 != null && !var2.isBlank()) {
         int var3 = var2.lastIndexOf(47);
         if (var3 >= 0 && var3 + 1 < var2.length()) {
            String var4 = var2.substring(var3 + 1).trim();
            if (!"*".equals(var4)) {
               try {
                  return Long.parseLong(var4);
               } catch (NumberFormatException var6) {
               }
            }
         }
      }

      return -1L;
   }

   private static boolean probeAudioStream(String var0) {
      return probeAudioStream(var0, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
   }

   private static boolean probeAudioStream(String var0, String var1) {
      if (var0 != null && !var0.isBlank() && !isDeprecatedPreviewUrl(var0)) {
         String var2 = var1 != null && !var1.isBlank()
            ? var1
            : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
         String var3 = var0;

         for (int var4 = 0; var4 < 5; var4++) {
            if (isDeprecatedPreviewUrl(var3)) {
               Nebula.LOG.warn("[Nebula-Music] Probe stream preview diblokir url={}", var3);
               return false;
            }

            HttpURLConnection var5 = null;

            try {
               var5 = (HttpURLConnection)new URL(var3).openConnection();
               var5.setInstanceFollowRedirects(false);
               var5.setConnectTimeout(4000);
               var5.setReadTimeout(5000);
               var5.setRequestProperty("User-Agent", var2);
               var5.setRequestProperty("Accept", "*/*");
               var5.setRequestProperty("Range", "bytes=0-63");
               int var6 = var5.getResponseCode();
               if (var6 < 300 || var6 >= 400) {
                  if (var6 >= 200 && var6 < 400) {
                     String var27 = var5.getContentType();
                     String var8 = var27 == null ? "" : var27.toLowerCase(Locale.ROOT);
                     if (!var8.contains("text/html") && !var8.contains("application/json")) {
                        long var9 = parseTotalStreamBytes(var6, var5);

                        byte[] var11;
                        try (InputStream var12 = var5.getInputStream()) {
                           var11 = var12 == null ? new byte[0] : var12.readNBytes(32);
                        }

                        if (var11.length >= 4 && var11[0] != 60 && (var11[0] != 123 || var11[1] != 34)) {
                           boolean var28 = var11[0] == 73 && var11[1] == 68 && var11[2] == 51 || (var11[0] & 255) == 255 && (var11[1] & 224) == 224;
                           boolean var13 = var11.length >= 8 && var11[4] == 102 && var11[5] == 116 && var11[6] == 121 && var11[7] == 112;
                           boolean var14 = var11[0] == 79 && var11[1] == 103 && var11[2] == 103 && var11[3] == 83;
                           boolean var15 = var11[0] == 82 && var11[1] == 73 && var11[2] == 70 && var11[3] == 70;
                           boolean var16 = var11.length >= 7
                                 && var11[0] == 35
                                 && var11[1] == 69
                                 && var11[2] == 88
                                 && var11[3] == 84
                                 && var11[4] == 77
                                 && var11[5] == 51
                                 && var11[6] == 85
                              || var8.contains("mpegurl")
                              || var3.toLowerCase(Locale.ROOT).contains(".m3u8");
                           if (!var16 && var9 > 0L && var9 < 1000000L) {
                              Nebula.LOG.warn("[Nebula-Music] Probe stream ditolak (< 1MB preview: {} B) untuk url={}", new Object[]{var9, var3});
                              return false;
                           }

                           return var28 || var13 || var14 || var15 || var16 || var8.contains("audio/");
                        }

                        return false;
                     }

                     return false;
                  }

                  recordHttpFailure(var6);
                  Nebula.LOG.warn("[Nebula-Music] Probe stream HTTP {} untuk url={}", new Object[]{var6, var3});
                  return false;
               }

               String var7 = var5.getHeaderField("Location");
               var5.disconnect();
               if (var7 == null || var7.isBlank()) {
                  return false;
               }

               var3 = new URL(new URL(var3), var7).toString();
            } catch (Throwable var25) {
               recordExceptionFailure(var25);
               Nebula.LOG.warn("[Nebula-Music] Probe stream gagal untuk url={}: {}", new Object[]{var3, var25.toString(), var25});
               return false;
            } finally {
               if (var5 != null) {
                  var5.disconnect();
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isDeprecatedPreviewUrl(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("cdnt-preview.dzcdn.net")
         || var1.contains("dzcdn.net")
         || var1.contains("cdnt-preview")
         || var1.contains("itunes.apple.com")
         || var1.contains("p.scdn.co");
   }

   private static Path findLocalMatch(String var0, String var1) {
      if (var1 == null) {
         return null;
      }

      if (var1.isBlank()) {
         return null;
      }

      String var2 = normalizeMatch(var1);
      String var3 = normalizeMatch(var0);
      if (var2.length() < 2) {
         return null;
      }

      for (Path var5 : localMusicDirs()) {
         try {
            if (Files.isDirectory(var5)) {
               Stream<Path> var6 = Files.walk(var5, 3);

               try {
                  for (Path var7 : var6.filter(var0x -> Files.isRegularFile(var0x)).toList()) {
                     String var10 = var7.getFileName().toString();
                     String var9 = var10.toLowerCase(Locale.ROOT);
                     String var8;
                     if (!var10.startsWith(".")
                        && !var10.contains(".trashed")
                        && (var9.endsWith(".mp3") || var9.endsWith(".m4a") || var9.endsWith(".aac") || var9.endsWith(".ogg") || var9.endsWith(".wav"))
                        && (var8 = normalizeMatch(var10)).contains(var2)
                        && (var3.isEmpty() || var8.contains(var3))) {
                        return var7;
                     }
                  }
               } finally {
                  if (var6 != null) {
                     var6.close();
                  }
                  continue;
               }
            }
         } catch (Throwable var18) {
         }
      }

      return null;
   }

   private static String normalizeMatch(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }

   private static Set<Path> localMusicDirs() {
      LinkedHashSet<Path> var0 = new LinkedHashSet<>();

      try {
         Path var1 = ConfigManager.dir().resolve("music");
         Files.createDirectories(var1);
         var0.add(var1);
      } catch (Throwable var3) {
      }

      var0.add(Paths.get("/sdcard/Download/Nebula"));
      var0.add(Paths.get("/storage/emulated/0/Download/Nebula"));
      var0.add(Paths.get("/storage/emulated/0/Music"));
      var0.add(Paths.get("/sdcard/Music"));
      var0.add(Paths.get("/storage/emulated/0/Download"));
      var0.add(Paths.get("/sdcard/Download"));
      var0.add(Paths.get("/storage/emulated/0/Nebula/Music"));
      var0.add(Paths.get("/sdcard/Nebula/Music"));

      try {
         var0.add(FabricLoader.getInstance().getGameDir().resolve("lyricszymu-downloads"));
      } catch (Throwable var2) {
      }

      return var0;
   }

   private static List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> scanLocalMusic(String var0) {
      ArrayList<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1 = new ArrayList<>();
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT).trim();
      LinkedHashSet<String> var3 = new LinkedHashSet<>();

      for (Path var5 : localMusicDirs()) {
         if (var1.size() >= 300) {
            break;
         }

         try {
            if (Files.isDirectory(var5)) {
               Stream<Path> var6 = Files.walk(var5, 3);

               try {
                  var6.filter(var0x -> Files.isRegularFile(var0x)).forEach(var3x -> addLocalFile(var1, var3, var2, var3x));
               } finally {
                  if (var6 != null) {
                     var6.close();
                  }
                  continue;
               }
            }
         } catch (Throwable var11) {
         }
      }

      return var1;
   }

   private static void addLocalFile(List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var0, Set<String> var1, String var2, Path var3) {
      if (var0.size() < 300) {
         String var5 = var3.getFileName().toString();
         String var6 = var5.toLowerCase(Locale.ROOT);
         String var4;
         if (!var5.startsWith(".")
            && !var5.contains(".trashed")
            && (var6.endsWith(".mp3") || var6.endsWith(".m4a") || var6.endsWith(".aac") || var6.endsWith(".ogg") || var6.endsWith(".wav"))
            && var1.add(var4 = var3.toAbsolutePath().normalize().toString())) {
            String var7 = var5.substring(0, var5.lastIndexOf(46));
            String var8 = "Lagu HP";
            String var9 = var7;
            int var10 = var7.indexOf(" - ");
            if (var10 > 0 && var10 + 3 < var7.length()) {
               var8 = var7.substring(0, var10).trim();
               var9 = var7.substring(var10 + 3).trim();
            }

            if (var2.isEmpty() || var9.toLowerCase(Locale.ROOT).contains(var2) || var8.toLowerCase(Locale.ROOT).contains(var2)) {
               String var11 = var3.getParent() != null ? var3.getParent().getFileName().toString() : "Local";
               var0.add(
                  new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
                     "loc-" + Integer.toHexString(var4.hashCode()), "Musik HP", var9, var8, var11, 0L, "", var3, "", "", "", "", false
                  )
               );
            }
         }
      }
   }

   public static byte[] fetchCoverForQuery(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            String var4 = httpGet("https://api.deezer.com/search?q=" + URLEncoder.encode(var0.trim(), StandardCharsets.UTF_8) + "&limit=1");
            String var1;
            JsonObject var2;
            JsonObject var3;
            if (var4 != null
               && !var4.isBlank()
               && (var3 = JsonParser.parseString(var4).getAsJsonObject()).has("data")
               && var3.get("data").isJsonArray()
               && var3.getAsJsonArray("data").size() > 0
               && (var2 = var3.getAsJsonArray("data").get(0).getAsJsonObject()).has("album")
               && var2.get("album").isJsonObject()
               && !(var1 = str(var2.getAsJsonObject("album"), "cover_medium")).isEmpty()) {
               return dev.nebulamusicmusic.media.NativeAudioPlayer.downloadBytes(var1, 524288);
            }
         } catch (Throwable var5) {
         }

         return null;
      } else {
         return null;
      }
   }

   private static void collectRenderers(JsonElement var0, List<JsonObject> var1) {
      if (var0 != null) {
         if (!var0.isJsonObject()) {
            if (var0.isJsonArray()) {
               for (JsonElement var3 : var0.getAsJsonArray()) {
                  collectRenderers(var3, var1);
               }
            }
         } else {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("musicResponsiveListItemRenderer") && var5.get("musicResponsiveListItemRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("musicResponsiveListItemRenderer"));
            }

            for (String var4 : var5.keySet()) {
               collectRenderers(var5.get(var4), var1);
            }
         }
      }
   }

   private static String extractVideoId(JsonObject var0) {
      try {
         JsonObject var1 = var0.getAsJsonObject("overlay")
            .getAsJsonObject("musicItemThumbnailOverlayRenderer")
            .getAsJsonObject("content")
            .getAsJsonObject("musicPlayButtonRenderer")
            .getAsJsonObject("playNavigationEndpoint")
            .getAsJsonObject("watchEndpoint");
         String var2 = str(var1, "videoId");
         if (!var2.isEmpty()) {
            return var2;
         }
      } catch (Throwable var4) {
      }

      try {
         return str(var0.getAsJsonObject("playlistItemData"), "videoId");
      } catch (Throwable var3) {
         return "";
      }
   }

   private static String readFlexText(JsonElement var0) {
      try {
         JsonArray var1 = var0.getAsJsonObject().getAsJsonObject("musicResponsiveListItemFlexColumnRenderer").getAsJsonObject("text").getAsJsonArray("runs");
         StringBuilder var2 = new StringBuilder();

         for (JsonElement var4 : var1) {
            if (var4.isJsonObject()) {
               var2.append(str(var4.getAsJsonObject(), "text"));
            }
         }

         return var2.toString().trim();
      } catch (Throwable var5) {
         return "";
      }
   }

   private static String extractThumbnail(JsonObject var0) {
      try {
         JsonArray var1 = var0.getAsJsonObject("thumbnail").getAsJsonObject("musicThumbnailRenderer").getAsJsonObject("thumbnail").getAsJsonArray("thumbnails");
         if (var1.size() > 0) {
            return str(var1.get(var1.size() - 1).getAsJsonObject(), "url");
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static long parseDurationMs(String var0) {
      if (var0 != null && var0.trim().matches("\\d{1,3}:\\d{2}(:\\d{2})?")) {
         var0 = var0.trim();
         String[] var1 = var0.split(":");

         try {
            if (var1.length == 2) {
               return (Long.parseLong(var1[0]) * 60L + Long.parseLong(var1[1])) * 1000L;
            }

            if (var1.length == 3) {
               return (Long.parseLong(var1[0]) * 3600L + Long.parseLong(var1[1]) * 60L + Long.parseLong(var1[2])) * 1000L;
            }
         } catch (NumberFormatException var3) {
         }

         return 0L;
      } else {
         return 0L;
      }
   }

   private static String primStr(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull() && var0.isJsonPrimitive()) {
         try {
            return var0.getAsString();
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static String str(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) ? primStr(var0.get(var1)) : "";
   }

   private static long longVal(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1)) {
         JsonElement var2 = var0.get(var1);
         if (var2 != null && !var2.isJsonNull() && var2.isJsonPrimitive()) {
            try {
               return var2.getAsLong();
            } catch (Throwable var4) {
               return 0L;
            }
         }
      }

      return 0L;
   }

   private static boolean boolVal(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1)) {
         JsonElement var2 = var0.get(var1);
         if (var2 != null && !var2.isJsonNull() && var2.isJsonPrimitive()) {
            try {
               return var2.getAsBoolean();
            } catch (Throwable var4) {
               return false;
            }
         }
      }

      return false;
   }

   private static String readCappedUtf8(InputStream var0, int var1) throws Exception {
      ByteArrayOutputStream var3 = new ByteArrayOutputStream(8192);
      byte[] var4 = new byte[8192];
      int var5 = 0;

      int var2;
      while ((var2 = var0.read(var4)) >= 0) {
         if (var2 != 0) {
            int var6 = Math.min(var2, var1 - var5);
            if (var6 > 0) {
               var3.write(var4, 0, var6);
               var5 += var6;
            }

            if (var5 >= var1) {
               break;
            }
         }
      }

      return var3.toString(StandardCharsets.UTF_8);
   }

   private static String readResponseUtf8(HttpResponse<InputStream> var0, int var1) throws Exception {
      if (var0 != null && var0.statusCode() < 400) {
         String var12 = var0.headers().firstValue("content-encoding").orElse("").toLowerCase(Locale.ROOT);

         try (InputStream var3 = (InputStream)var0.body()) {
            if (var3 == null) {
               return "";
            }

            if (var12.contains("gzip")) {
               try (GZIPInputStream var13 = new GZIPInputStream(var3)) {
                  return readCappedUtf8(var13, var1);
               }
            } else {
               return readCappedUtf8(var3, var1);
            }
         }
      } else {
         if (var0 != null && var0.body() != null) {
            try {
               InputStream var2 = (InputStream)var0.body();
               if (var2 != null) {
                  var2.close();
               }
            } catch (Throwable var10) {
            }
         }

         return "";
      }
   }

   private static dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch getCachedSearch(String var0) {
      dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch var1 = SEARCH_CACHE.get(var0);
      if (var1 == null) {
         return null;
      } else if (System.currentTimeMillis() - var1.createdAtMs > 300000L) {
         SEARCH_CACHE.remove(var0);
         return null;
      } else {
         return var1;
      }
   }

   private static void putCachedSearch(
      String var0, List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1, dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var2
   ) {
      if (var1 != null && !var1.isEmpty() && var2 != null) {
         SEARCH_CACHE.put(
            var0,
            new dev.nebulamusicmusic.media.NativeMusicHub.CachedSearch(
               System.currentTimeMillis(), new ArrayList<>(var1), new dev.nebulamusicmusic.media.NativeMusicHub.SearchSession(var2, var2.generation)
            )
         );
      }
   }

   private static String httpGetWithHeaders(String var0, String var1, String var2) {
      return httpGetWithHeaders(var0, var1, var2, "");
   }

   private static String httpGetWithHeaders(String var0, String var1, String var2, String var3) {
      if (isHostTripped(var0)) {
         return "";
      }

      String var4 = var0;
      String var5 = var1 != null && !var1.isBlank()
         ? var1
         : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

      for (int var6 = 0; var6 < 5; var6++) {
         if (isHostTripped(var4)) {
            return "";
         }

         HttpURLConnection var7 = null;

         try {
            var7 = (HttpURLConnection)new URL(var4).openConnection();
            var7.setInstanceFollowRedirects(false);
            var7.setConnectTimeout(4000);
            var7.setReadTimeout(5000);
            var7.setRequestMethod("GET");
            var7.setRequestProperty("User-Agent", var5);
            var7.setRequestProperty("Accept", "*/*");
            var7.setRequestProperty("Accept-Encoding", "gzip");
            if (var2 != null && !var2.isBlank()) {
               var7.setRequestProperty("Referer", var2);
            }

            if (var3 != null && !var3.isBlank()) {
               var7.setRequestProperty("Cookie", var3);
            }

            int var8 = var7.getResponseCode();
            if (var8 < 300 || var8 >= 400) {
               if (var8 >= 400) {
                  recordHttpFailure(var8);
                  if (var8 == 429 || var8 >= 500) {
                     tripHostBreaker(var4, var8 == 429 ? 180000L : 300000L, "HTTP " + var8);
                  }

                  Nebula.LOG.warn("[Nebula-Music] HTTP GET {} untuk url={}", new Object[]{var8, var4});
                  return "";
               }

               String var27 = var7.getContentEncoding();

               try (InputStream var10 = var7.getInputStream()) {
                  if (var10 == null) {
                     return "";
                  }

                  if (var27 != null && var27.toLowerCase(Locale.ROOT).contains("gzip")) {
                     try (GZIPInputStream var28 = new GZIPInputStream(var10)) {
                        return readCappedUtf8(var28, 2097152);
                     }
                  }

                  return readCappedUtf8(var10, 2097152);
               }
            }

            String var9 = var7.getHeaderField("Location");
            var7.disconnect();
            if (var9 == null || var9.isBlank()) {
               return "";
            }

            var4 = new URL(new URL(var4), var9).toString();
         } catch (Throwable var25) {
            recordExceptionFailure(var25);
            if (var4.contains("gdstudio.xyz")) {
               tripHostBreaker(var4, 300000L, var25.getClass().getSimpleName());
            }

            Nebula.LOG.warn("[Nebula-Music] HTTP GET gagal untuk url={}: {}", new Object[]{var4, var25.toString(), var25});
            return "";
         } finally {
            if (var7 != null) {
               var7.disconnect();
            }
         }
      }

      return "";
   }

   private static String httpGetNetease(String var0) {
      return httpGetWithHeaders(
         var0,
         "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
         "https://music.163.com/",
         "appver=1.5.0.75771; os=pc"
      );
   }

   private static String httpGet(String var0) {
      return httpGetWithHeaders(var0, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36", "");
   }

   private static String httpPostJson(String var0, String var1, String var2) {
      return httpPostJsonOrigin(var0, var1, var2, "https://music.youtube.com");
   }

   private static String httpPostJsonYoutube(String var0, String var1, String var2, String var3, String var4, String var5) {
      if (isHostTripped(var0)) {
         return "";
      }

      HttpURLConnection var6 = null;

      try {
         String var7 = var2 != null && !var2.isBlank()
            ? var2
            : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
         byte[] var8 = var1.getBytes(StandardCharsets.UTF_8);
         var6 = (HttpURLConnection)new URL(var0).openConnection();
         var6.setInstanceFollowRedirects(true);
         var6.setConnectTimeout(4000);
         var6.setReadTimeout(5000);
         var6.setRequestMethod("POST");
         var6.setDoOutput(true);
         var6.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
         var6.setRequestProperty("User-Agent", var7);
         var6.setRequestProperty("Accept", "*/*");
         var6.setRequestProperty("Origin", "https://www.youtube.com");
         var6.setRequestProperty("Referer", "https://www.youtube.com/");
         var6.setRequestProperty("Accept-Encoding", "gzip");
         if (var3 != null && !var3.isBlank()) {
            var6.setRequestProperty("X-YouTube-Client-Name", var3);
         }

         if (var4 != null && !var4.isBlank()) {
            var6.setRequestProperty("X-YouTube-Client-Version", var4);
         }

         if (var5 != null && !var5.isBlank()) {
            var6.setRequestProperty("X-Goog-Visitor-Id", var5);
         }

         try (OutputStream var9 = var6.getOutputStream()) {
            var9.write(var8);
         }

         int var38 = var6.getResponseCode();
         if (var38 >= 400) {
            recordHttpFailure(var38);
            if (var38 == 400) {
               cachedVisitorData = "";
            }

            if (var38 == 429 || var38 >= 500) {
               tripHostBreaker(var0, var38 == 429 ? 180000L : 300000L, "HTTP " + var38);
            }

            String var39 = "";

            try (InputStream var40 = var6.getErrorStream()) {
               if (var40 != null) {
                  String var43 = var6.getContentEncoding();
                  String var44 = var43 != null && var43.toLowerCase(Locale.ROOT).contains("gzip")
                     ? readCappedUtf8(new GZIPInputStream(var40), 1024)
                     : readCappedUtf8(var40, 1024);
                  var39 = var44.replaceAll("\\s+", " ").trim();
               }
            } catch (Throwable var34) {
            }

            Nebula.LOG.warn("[Nebula-Music] HTTP POST {} untuk url={} (client={} {}): {}", new Object[]{var38, var0, var3, var4, var39});
            return "";
         } else {
            String var10 = var6.getContentEncoding();

            try (InputStream var11 = var6.getInputStream()) {
               if (var11 == null) {
                  return "";
               }

               if (var10 != null && var10.toLowerCase(Locale.ROOT).contains("gzip")) {
                  try (GZIPInputStream var42 = new GZIPInputStream(var11)) {
                     return readCappedUtf8(var42, 2097152);
                  }
               } else {
                  return readCappedUtf8(var11, 2097152);
               }
            }
         }
      } catch (Throwable var36) {
         recordExceptionFailure(var36);
         Nebula.LOG.warn("[Nebula-Music] HTTP POST gagal untuk url={}: {}", new Object[]{var0, var36.toString(), var36});
         return "";
      } finally {
         if (var6 != null) {
            var6.disconnect();
         }
      }
   }

   private static String httpPostJsonOrigin(String var0, String var1, String var2, String var3) {
      if (isHostTripped(var0)) {
         return "";
      }

      HttpURLConnection var4 = null;

      try {
         String var5 = var2 != null && !var2.isBlank()
            ? var2
            : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
         byte[] var6 = var1.getBytes(StandardCharsets.UTF_8);
         var4 = (HttpURLConnection)new URL(var0).openConnection();
         var4.setInstanceFollowRedirects(true);
         var4.setConnectTimeout(4000);
         var4.setReadTimeout(5000);
         var4.setRequestMethod("POST");
         var4.setDoOutput(true);
         var4.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
         var4.setRequestProperty("User-Agent", var5);
         var4.setRequestProperty("Accept", "*/*");
         var4.setRequestProperty("Origin", var3);
         var4.setRequestProperty("Accept-Encoding", "gzip");

         try (OutputStream var7 = var4.getOutputStream()) {
            var7.write(var6);
         }

         int var30 = var4.getResponseCode();
         if (var30 >= 400) {
            recordHttpFailure(var30);
            if (var30 == 429 || var30 >= 500) {
               tripHostBreaker(var0, var30 == 429 ? 180000L : 300000L, "HTTP " + var30);
            }

            Nebula.LOG.warn("[Nebula-Music] HTTP POST {} untuk url={}", new Object[]{var30, var0});
            return "";
         } else {
            String var8 = var4.getContentEncoding();

            try (InputStream var9 = var4.getInputStream()) {
               if (var9 == null) {
                  return "";
               }

               if (var8 != null && var8.toLowerCase(Locale.ROOT).contains("gzip")) {
                  try (GZIPInputStream var32 = new GZIPInputStream(var9)) {
                     return readCappedUtf8(var32, 2097152);
                  }
               } else {
                  return readCappedUtf8(var9, 2097152);
               }
            }
         }
      } catch (Throwable var28) {
         recordExceptionFailure(var28);
         Nebula.LOG.warn("[Nebula-Music] HTTP POST gagal untuk url={}: {}", new Object[]{var0, var28.toString(), var28});
         return "";
      } finally {
         if (var4 != null) {
            var4.disconnect();
         }
      }
   }

   private static final class CachedSearch {
      final long createdAtMs;
      final List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> tracks;
      final dev.nebulamusicmusic.media.NativeMusicHub.SearchSession session;

      CachedSearch(long var1, List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var3, dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var4) {
         this.createdAtMs = var1;
         this.tracks = var3;
         this.session = var4;
      }
   }

   private static final class Candidate {
      final String id;
      final String title;
      final String artist;
      final long durationMs;
      final int score;
      boolean flag;

      Candidate(String var1, String var2, String var3, long var4, int var6) {
         this.id = var1;
         this.title = var2;
         this.artist = var3;
         this.durationMs = var4;
         this.score = var6;
      }
   }

   public enum Channel {
      SPOTIFY("Spotify"),
      YTMUSIC("YT Music"),
      LOCAL("Musik HP");

      public final String label;

      Channel(String nullxx) {
         this.label = nullxx;
      }
   }

   public static final class DeezerPage {
      public final List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> tracks;
      public final String nextUrl;
      public final int rawCount;

      public DeezerPage(List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1, String var2, int var3) {
         this.tracks = var1;
         this.nextUrl = var2 == null ? "" : var2;
         this.rawCount = var3;
      }
   }

   private static final class SearchSession {
      final long generation;
      final String query;
      final Set<String> spotifySeenKeys = new HashSet<>();
      final Set<String> ytSeenVideoIds = new HashSet<>();
      final Deque<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> spotifyOverflow = new ArrayDeque<>();
      final Deque<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> ytOverflow = new ArrayDeque<>();
      int totalCollected = 0;
      volatile int deezerIndex = 0;
      volatile String deezerNextUrl = "";
      volatile boolean deezerHasMore = true;
      volatile int itunesOffset = 0;
      volatile boolean itunesHasMore = true;
      volatile int ytmBatchIndex = 0;
      volatile String ytmToken = "";
      volatile boolean ytmExhausted = false;
      volatile int ytWebBatchIndex = 0;
      volatile String ytWebToken = "";
      volatile boolean ytWebExhausted = false;
      volatile boolean hasMore = false;

      SearchSession(long var1, String var3) {
         this.generation = var1;
         this.query = var3 == null ? "" : var3;
      }

      SearchSession(dev.nebulamusicmusic.media.NativeMusicHub.SearchSession var1, long var2) {
         this.generation = var2;
         this.query = var1.query;
         synchronized (var1) {
            this.spotifySeenKeys.addAll(var1.spotifySeenKeys);
            this.ytSeenVideoIds.addAll(var1.ytSeenVideoIds);
            this.spotifyOverflow.addAll(var1.spotifyOverflow);
            this.ytOverflow.addAll(var1.ytOverflow);
            this.totalCollected = var1.totalCollected;
         }

         this.deezerIndex = var1.deezerIndex;
         this.deezerNextUrl = var1.deezerNextUrl;
         this.deezerHasMore = var1.deezerHasMore;
         this.itunesOffset = var1.itunesOffset;
         this.itunesHasMore = var1.itunesHasMore;
         this.ytmBatchIndex = var1.ytmBatchIndex;
         this.ytmToken = var1.ytmToken;
         this.ytmExhausted = var1.ytmExhausted;
         this.ytWebBatchIndex = var1.ytWebBatchIndex;
         this.ytWebToken = var1.ytWebToken;
         this.ytWebExhausted = var1.ytWebExhausted;
         this.hasMore = var1.hasMore;
      }

      synchronized boolean addSpotifyUnique(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1) {
         if (var1 != null && this.totalCollected < 100) {
            String var2 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT).trim();
            if (!this.spotifySeenKeys.add(var2)) {
               return false;
            }

            this.totalCollected++;
            return true;
         } else {
            return false;
         }
      }

      synchronized boolean addYtUnique(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack var1) {
         if (var1 != null && this.totalCollected < 100) {
            String var2 = !var1.ytVideoId.isEmpty() ? var1.ytVideoId : var1.id;
            if (!var2.isEmpty() && !this.ytSeenVideoIds.add(var2)) {
               return false;
            }

            String var4 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT).trim();
            if (!this.spotifySeenKeys.add(var4)) {
               return false;
            }

            this.totalCollected++;
            return true;
         } else {
            return false;
         }
      }
   }

   private record StreamChoice(String url, int score, long durationMs, String providerTag) {
   }

   public static final class YtBatchResult {
      public final List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> tracks;
      public final String continuationToken;

      public YtBatchResult(List<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> var1, String var2) {
         this.tracks = var1;
         this.continuationToken = var2 == null ? "" : var2;
      }
   }
}
