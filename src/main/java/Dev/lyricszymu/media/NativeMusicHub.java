package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.lyrics.LyricsFetcher;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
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
      "(?i)\\b(remix|rmx|cover|mashup|bootleg|flip|vip|live|acoustic|akustik|karaoke|minus\\s*one|sped\\s*up|speed\\s*up|slowed|nightcore|8d|instrumen|instrumental|bgm|hour|hours|jam|mix|nonstop|non-stop|compilation|medley|ost|soundtrack)\\b"
   );
   private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";
   private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
   private static final byte[] JIOSAAVN_DES_KEY = "38346591".getBytes(StandardCharsets.UTF_8);
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-MusicHub");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LOAD_MORE_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-MusicHubMore");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HUB_IO_POOL = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-HubIO");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LYRICS_BG_POOL = Executors.newFixedThreadPool(2, var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-LyricsBG");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HTTP_CALLBACK_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-HubHttp");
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
   private static final Map<String, NativeMusicHub.CachedSearch> SEARCH_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, NativeMusicHub.CachedSearch>(32, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, NativeMusicHub.CachedSearch> var1) {
            return this.size() > 24;
         }
      }
   );
   private static final Set<String> LYRICS_IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> SPOTIFY_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> YTM_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> LOCAL_LIST = new CopyOnWriteArrayList<>();
   private static final Object SESSION_LOCK = new Object();
   private static final AtomicLong SPOTIFY_GEN = new AtomicLong(0L);
   private static final AtomicLong YTM_GEN = new AtomicLong(0L);
   private static volatile NativeMusicHub.SearchSession spotifySession = null;
   private static volatile NativeMusicHub.SearchSession ytmSession = null;
   private static volatile boolean loading = false;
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

   public static boolean isInstrumentalOrLongQuery(String var0) {
      return var0 != null && !var0.isBlank() && INSTRUMENTAL_QUERY_PATTERN.matcher(var0).find();
   }

   public static long maxYoutubeDurationMs(String var0) {
      return isInstrumentalOrLongQuery(var0) ? 14400000L : 900000L;
   }

   public static boolean isNonStandardMusicVersion(String var0) {
      return var0 != null && !var0.isBlank() && NON_STANDARD_VERSION_PATTERN.matcher(var0).find();
   }

   private NativeMusicHub() {
   }

   public static boolean loading() {
      return loading;
   }

   public static boolean loadingMore(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         return loadingMoreSpotify;
      } else {
         return var0 == NativeMusicHub.Channel.YTMUSIC ? loadingMoreYtm : false;
      }
   }

   public static boolean hasMore(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         NativeMusicHub.SearchSession var2 = spotifySession;
         return var2 != null && var2.hasMore && SPOTIFY_LIST.size() < 100;
      }

      if (var0 != NativeMusicHub.Channel.YTMUSIC) {
         return false;
      }

      NativeMusicHub.SearchSession var1 = ytmSession;
      return var1 != null && var1.hasMore && YTM_LIST.size() < 100;
   }

   public static String status() {
      String var0 = NativeAudioPlayer.get().statusMessage();
      return NativeAudioPlayer.get().isActive() && var0 != null && !var0.isBlank() ? var0 : status;
   }

   public static List<NativeAudioPlayer.NativeTrack> tracks(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         return YTM_LIST;
      } else {
         return var0 == NativeMusicHub.Channel.LOCAL ? LOCAL_LIST : SPOTIFY_LIST;
      }
   }

   public static void ensureInitial(NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         if (!initialLoadedSpotify) {
            initialLoadedSpotify = true;
            search(NativeMusicHub.Channel.SPOTIFY, "", var1);
         }
      } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         if (!initialLoadedYtm) {
            initialLoadedYtm = true;
            search(NativeMusicHub.Channel.YTMUSIC, "", var1);
         }
      } else if (var0 == NativeMusicHub.Channel.LOCAL && !initialLoadedLocal) {
         initialLoadedLocal = true;
         search(NativeMusicHub.Channel.LOCAL, "", var1);
      }
   }

   public static void search(NativeMusicHub.Channel var0, String var1, Runnable var2) {
      String var3 = var1 == null ? "" : var1.trim();
      loading = true;
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         SPOTIFY_GEN.incrementAndGet();
         loadingMoreSpotify = false;
      } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         YTM_GEN.incrementAndGet();
         loadingMoreYtm = false;
      }

      status = var3.isEmpty() ? "Memuat " + var0.label + "..." : "Mencari di " + var0.label + ": " + var3;
      EXEC.submit(() -> {
         try {
            List var3x;
            if (var0 == NativeMusicHub.Channel.SPOTIFY) {
               long var4 = SPOTIFY_GEN.get();
               lastSpotifyQuery = var3;
               String var6 = "SPOTIFY|" + var3.toLowerCase(Locale.ROOT);
               NativeMusicHub.CachedSearch var7 = getCachedSearch(var6);
               if (var7 != null) {
                  var3x = new ArrayList<>(var7.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = new NativeMusicHub.SearchSession(var7.session, var4);
                     }
                  }
               } else {
                  NativeMusicHub.SearchSession var29 = new NativeMusicHub.SearchSession(var4, var3);
                  var3x = fetchSpotifyCatalogSession(var29, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var6, var3x, var29);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = var29;
                     }
                  }
               }
            } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
               long var26 = YTM_GEN.get();
               lastYtmQuery = var3;
               String var27 = var3.isEmpty() ? "official audio top hits" : var3;
               String var28 = "YTMUSIC|" + var27.toLowerCase(Locale.ROOT);
               NativeMusicHub.CachedSearch var30 = getCachedSearch(var28);
               if (var30 != null) {
                  var3x = new ArrayList<>(var30.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var26 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = new NativeMusicHub.SearchSession(var30.session, var26);
                     }
                  }
               } else {
                  NativeMusicHub.SearchSession var32 = new NativeMusicHub.SearchSession(var26, var27);
                  var3x = fetchYoutubeMusicSession(var32, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var28, var3x, var32);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var26 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = var32;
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
         } catch (Throwable var24) {
            LyricsZymu.LOG.warn("[LyricsZymu] MusicHub search error: {}", var24.toString());
            status = "Gagal memuat " + var0.label + ": " + var24.getMessage();
         } finally {
            loading = false;
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   public static void loadMore(NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 != NativeMusicHub.Channel.LOCAL && !loading) {
         NativeMusicHub.SearchSession var2;
         if (var0 == NativeMusicHub.Channel.SPOTIFY) {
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
               if (var0 == NativeMusicHub.Channel.SPOTIFY) {
                  if (var2.generation != SPOTIFY_GEN.get()) {
                     return;
                  }

                  int var19 = SPOTIFY_LIST.size();
                  int var20 = Math.min(100 - var19, 25);
                  if (var20 > 0) {
                     List var21 = fetchSpotifyCatalogMore(var2, var20);
                     synchronized (SESSION_LOCK) {
                        if (var2.generation == SPOTIFY_GEN.get() && !var21.isEmpty()) {
                           int var23 = 100 - SPOTIFY_LIST.size();
                           if (var23 > 0) {
                              SPOTIFY_LIST.addAll(var21.size() > var23 ? var21.subList(0, var23) : var21);
                           }
                        }

                        if (SPOTIFY_LIST.size() >= 100) {
                           var2.hasMore = false;
                        }
                     }

                     if (!var21.isEmpty() && var2.generation == SPOTIFY_GEN.get()) {
                        status = "Menampilkan " + SPOTIFY_LIST.size() + " lagu di " + var0.label;
                     }

                     return;
                  }

                  var2.hasMore = false;
                  return;
               }

               if (var0 != NativeMusicHub.Channel.YTMUSIC) {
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
                  if (var2.generation == YTM_GEN.get() && !var5.isEmpty()) {
                     int var7 = 100 - YTM_LIST.size();
                     if (var7 > 0) {
                        YTM_LIST.addAll(var5.size() > var7 ? var5.subList(0, var7) : var5);
                     }
                  }

                  if (YTM_LIST.size() >= 100) {
                     var2.hasMore = false;
                  }
               }

               if (!var5.isEmpty() && var2.generation == YTM_GEN.get()) {
                  status = "Menampilkan " + YTM_LIST.size() + " lagu di " + var0.label;
               }
            } catch (Throwable var17) {
               LyricsZymu.LOG.warn("[LyricsZymu] MusicHub loadMore error: {}", var17.toString());
               return;
            } finally {
               if (var0 == NativeMusicHub.Channel.SPOTIFY) {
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

   public static String lastQuery(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         return lastYtmQuery;
      } else {
         return var0 == NativeMusicHub.Channel.LOCAL ? lastLocalQuery : lastSpotifyQuery;
      }
   }

   private static String canonicalSpotifyTrackUri(String uri) {
      if (uri == null) {
         return "";
      }

      String value = uri.trim();
      if (value.matches("(?i)spotify:track:[a-z0-9]+")) {
         return value;
      }

      java.util.regex.Matcher matcher = java.util.regex.Pattern
         .compile("(?i)^https?://open\\.spotify\\.com/track/([a-z0-9]+)(?:\\?.*)?$")
         .matcher(value);
      return matcher.matches() ? "spotify:track:" + matcher.group(1) : "";
   }

   public static void play(NativeAudioPlayer.NativeTrack var0, NativeMusicHub.Channel var1) {
      if (var0 != null) {
         String spotifyTrackUri = canonicalSpotifyTrackUri(var0.spotifyUri);
         if (var1 == NativeMusicHub.Channel.SPOTIFY && !spotifyTrackUri.isEmpty()) {
            // Prefer Spotify remote playback when available. If the account/device
            // cannot start playback (Free tier, sleeping device, expired API access),
            // fall back to the strict native resolver so Minecraft does not sit silent.
            if (!SpotifyWeb.connected()) {
               NativeAudioPlayer.get().playTrack(var0, tracks(var1));
               return;
            }

            SpotifyWeb.playItem(
               new SpotifyWeb.Item("track", spotifyTrackUri, var0.id, var0.title, var0.artist, var0.durationMs),
               () -> {
                  String message = SpotifyWeb.uiMessage();
                  if (message == null || !message.startsWith("Memutar:")) {
                     NativeAudioPlayer.get().playTrack(var0, tracks(var1));
                  }
               }
            );
            return;
         }

         List var2 = tracks(var1);
         NativeAudioPlayer.get().playTrack(var0, var2);
      }
   }

   public static void openInExternalApp(NativeAudioPlayer.NativeTrack var0) {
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
         "LyricsZymu-MacroCmd"
      );
      var2.setDaemon(true);
      var2.start();
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalog(String var0) {
      return fetchSpotifyCatalogSession(new NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogSession(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var1);
      CompletableFuture var4 = CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var3, 3), HUB_IO_POOL);
      CompletableFuture var5 = CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var3, 2), HUB_IO_POOL);
      List<NativeAudioPlayer.NativeTrack> var6 = Collections.emptyList();
      List<NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();

      try {
         var6 = (List)var4.join();
      } catch (Throwable var11) {
      }

      try {
         var7 = (List)var5.join();
      } catch (Throwable var10) {
      }

      for (NativeAudioPlayer.NativeTrack var9 : var6) {
         if (var2.size() >= var3 || var0.totalCollected >= 100) {
            var0.spotifyOverflow.addLast(var9);
         } else if (var0.addSpotifyUnique(var9)) {
            var2.add(var9);
         }
      }

      for (NativeAudioPlayer.NativeTrack var14 : var7) {
         if (var2.size() >= var3 || var0.totalCollected >= 100) {
            var0.spotifyOverflow.addLast(var14);
         } else if (var0.addSpotifyUnique(var14)) {
            var2.add(var14);
         }
      }

      if (var2.isEmpty() && !var0.query.isEmpty()) {
         for (NativeAudioPlayer.NativeTrack var15 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var2.size() >= var3) {
               break;
            }

            if (var0.addSpotifyUnique(var15)) {
               var2.add(var15);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogMore(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.spotifyOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         NativeAudioPlayer.NativeTrack var4 = var0.spotifyOverflow.pollFirst();
         if (var0.addSpotifyUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3 && (var0.deezerHasMore || var0.itunesHasMore)) {
         int var13 = var3 - var0.totalCollected;
         CompletableFuture var5 = var0.deezerHasMore
            ? CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture var6 = var0.itunesHasMore
            ? CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();
         List<NativeAudioPlayer.NativeTrack> var8 = Collections.emptyList();

         try {
            var7 = (List)var5.join();
         } catch (Throwable var12) {
         }

         try {
            var8 = (List)var6.join();
         } catch (Throwable var11) {
         }

         for (NativeAudioPlayer.NativeTrack var10 : var7) {
            if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var10);
            } else if (var0.addSpotifyUnique(var10)) {
               var2.add(var10);
            }
         }

         for (NativeAudioPlayer.NativeTrack var15 : var8) {
            if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var15);
            } else if (var0.addSpotifyUnique(var15)) {
               var2.add(var15);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<NativeAudioPlayer.NativeTrack> collectDeezerRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && var0.deezerHasMore && var3.size() < var1 && var3.size() < 100; var4++) {
         try {
            if (var0.generation != 0L && var0.generation != SPOTIFY_GEN.get()) {
               return var3;
            }

            String var5;
            if (!var0.deezerNextUrl.isEmpty()) {
               var5 = var0.deezerNextUrl;
            } else {
               String var6 = var0.query;
               var5 = var6.isEmpty()
                  ? "https://api.deezer.com/chart/0/tracks?limit=50&index=" + var0.deezerIndex
                  : "https://api.deezer.com/search?q=" + URLEncoder.encode(var6, StandardCharsets.UTF_8) + "&limit=50&index=" + var0.deezerIndex;
            }

            String var9 = httpGet(var5);
            if (var9 == null || var9.isBlank()) {
               var0.deezerHasMore = false;
               break;
            }

            NativeMusicHub.DeezerPage var7 = parseDeezerResponse(var9);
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

   private static List<NativeAudioPlayer.NativeTrack> collectItunesRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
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

   public static NativeMusicHub.DeezerPage parseDeezerResponse(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = "";
      int var3 = 0;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var4 = JsonParser.parseString(var0).getAsJsonObject();
            var2 = str(var4, "next");
            JsonArray var5 = var4.has("data") && var4.get("data").isJsonArray() ? var4.getAsJsonArray("data") : null;
            if (var5 != null) {
               var3 = var5.size();

               for (JsonElement var7 : var5) {
                  if (var7.isJsonObject()) {
                     JsonObject var8 = var7.getAsJsonObject();
                     String var9 = str(var8, "id");
                     String var10 = str(var8, "title");
                     if (!var10.isEmpty()) {
                        String var11 = var8.has("artist") && var8.get("artist").isJsonObject() ? str(var8.getAsJsonObject("artist"), "name") : "";
                        String var12 = var8.has("album") && var8.get("album").isJsonObject() ? str(var8.getAsJsonObject("album"), "title") : "";
                        String var13 = var8.has("album") && var8.get("album").isJsonObject() ? str(var8.getAsJsonObject("album"), "cover_medium") : "";
                        long var14 = (var8.has("duration") && !var8.get("duration").isJsonNull() ? var8.get("duration").getAsLong() : 0L) * 1000L;
                        String var16 = URLEncoder.encode((var11 + " " + var10).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new NativeAudioPlayer.NativeTrack(
                              "sp-" + var9,
                              "Spotify",
                              var10,
                              var11,
                              var12,
                              var14,
                              "",
                              null,
                              var13,
                              "https://open.spotify.com/search/" + var16,
                              "", // Deezer catalog entries are not Spotify track URIs.
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var17) {
         }

         return new NativeMusicHub.DeezerPage(var1, var2, var3);
      } else {
         return new NativeMusicHub.DeezerPage(var1, "", 0);
      }
   }

   public static List<NativeAudioPlayer.NativeTrack> parseItunesResponse(String var0) {
      ArrayList var1 = new ArrayList();
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var2 = JsonParser.parseString(var0).getAsJsonObject();
            JsonArray var3 = var2.has("results") && var2.get("results").isJsonArray() ? var2.getAsJsonArray("results") : null;
            if (var3 != null) {
               for (JsonElement var5 : var3) {
                  if (var5.isJsonObject()) {
                     JsonObject var6 = var5.getAsJsonObject();
                     String var7 = str(var6, "trackName");
                     String var8 = str(var6, "artistName");
                     if (!var7.isEmpty()) {
                        String var9 = str(var6, "collectionName");
                        String var10 = str(var6, "artworkUrl100").replace("100x100bb", "250x250bb");
                        long var11 = var6.has("trackTimeMillis") && !var6.get("trackTimeMillis").isJsonNull() ? var6.get("trackTimeMillis").getAsLong() : 0L;
                        String var13 = "it-" + str(var6, "trackId");
                        String var14 = URLEncoder.encode((var8 + " " + var7).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new NativeAudioPlayer.NativeTrack(
                              var13,
                              "Spotify",
                              var7,
                              var8,
                              var9,
                              var11,
                              "",
                              null,
                              var10,
                              "https://open.spotify.com/search/" + var14,
                              "", // Apple catalog entries are not Spotify track URIs.
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var15) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusic(String var0) {
      return fetchYoutubeMusicSession(new NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusicSession(NativeMusicHub.SearchSession var0, int var1) {
      int var2 = Math.min(100, var1);
      boolean var3 = isInstrumentalOrLongQuery(var0.query);
      int var4 = var3 ? Math.min(var2, 20) : Math.min(var2, 40);
      int var5 = var3 ? 1 : 2;
      int var6 = var3 ? 3 : 2;
      CompletableFuture var7 = CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var4, var5), HUB_IO_POOL);
      CompletableFuture var8 = CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var2, var6), HUB_IO_POOL);
      List<NativeAudioPlayer.NativeTrack> var9 = Collections.emptyList();
      List<NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();

      try {
         var9 = (List)var7.join();
      } catch (Throwable var15) {
      }

      try {
         var10 = (List)var8.join();
      } catch (Throwable var14) {
      }

      ArrayList<NativeAudioPlayer.NativeTrack> var11 = new ArrayList<>();

      for (NativeAudioPlayer.NativeTrack var13 : var9) {
         if (var11.size() >= var2 || var0.totalCollected >= 100) {
            var0.ytOverflow.addLast(var13);
         } else if (var0.addYtUnique(var13)) {
            var11.add(var13);
         }
      }

      for (NativeAudioPlayer.NativeTrack var18 : var10) {
         if (var11.size() >= var2 || var0.totalCollected >= 100) {
            var0.ytOverflow.addLast(var18);
         } else if (var0.addYtUnique(var18)) {
            var11.add(var18);
         }
      }

      if (var11.isEmpty()) {
         for (NativeAudioPlayer.NativeTrack var19 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var11.size() >= var2) {
               break;
            }

            if (var0.addYtUnique(var19)) {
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

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusicMore(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.ytOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         NativeAudioPlayer.NativeTrack var4 = var0.ytOverflow.pollFirst();
         if (var0.addYtUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3) {
         boolean var16 = !var0.ytmExhausted && !var0.ytmToken.isEmpty();
         boolean var5 = !var0.ytWebExhausted;
         int var6 = Math.max(10, var1 / 2);
         int var7 = var3 - var0.totalCollected;
         CompletableFuture var8 = var16
            ? CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var6, 1), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture var9 = var5
            ? CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var7, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();
         List<NativeAudioPlayer.NativeTrack> var11 = Collections.emptyList();

         try {
            var10 = (List)var8.join();
         } catch (Throwable var15) {
         }

         try {
            var11 = (List)var9.join();
         } catch (Throwable var14) {
         }

         for (NativeAudioPlayer.NativeTrack var13 : var10) {
            if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var13);
            } else if (var0.addYtUnique(var13)) {
               var2.add(var13);
            }
         }

         for (NativeAudioPlayer.NativeTrack var18 : var11) {
            if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var18);
            } else if (var0.addYtUnique(var18)) {
               var2.add(var18);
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

   private static List<NativeAudioPlayer.NativeTrack> collectYoutubeMusicRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && !var0.ytmExhausted && var3.size() < var1 && var3.size() < 100 && (var4 <= 0 || !var0.ytmToken.isEmpty()); var4++) {
         if (var0.generation != 0L && var0.generation != YTM_GEN.get()) {
            return var3;
         }

         try {
            JsonObject var5 = new JsonObject();
            var5.addProperty("clientName", "WEB_REMIX");
            var5.addProperty("clientVersion", "1.20240101.01.00");
            JsonObject var6 = new JsonObject();
            var6.add("client", var5);
            JsonObject var7 = new JsonObject();
            var7.add("context", var6);
            String var8;
            if (var0.ytmBatchIndex == 0 && var0.ytmToken.isEmpty()) {
               var7.addProperty("query", var0.query);
               var7.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
               var8 = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false";
            } else {
               if (var0.ytmToken.isEmpty()) {
                  var0.ytmExhausted = true;
                  break;
               }

               var7.addProperty("continuation", var0.ytmToken);
               var8 = "https://music.youtube.com/youtubei/v1/search?ctoken="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&continuation="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&type=next&prettyPrint=false";
            }

            String var9 = httpPostJson(
               var8, var7.toString(), "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            );
            var0.ytmBatchIndex++;
            if (var9 == null || var9.isBlank()) {
               var0.ytmExhausted = true;
               break;
            }

            NativeMusicHub.YtBatchResult var10 = parseYoutubeMusicJson(var9);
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

   private static List<NativeAudioPlayer.NativeTrack> collectYoutubeWebRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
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
            boolean var7 = var0.ytWebBatchIndex == 0 && var0.ytWebToken.isEmpty();
            JsonObject var8 = new JsonObject();
            var8.addProperty("clientName", "WEB");
            var8.addProperty("clientVersion", "2.20240501.01.00");
            JsonObject var9 = new JsonObject();
            var9.add("client", var8);
            JsonObject var10 = new JsonObject();
            var10.add("context", var9);
            if (var7) {
               var10.addProperty("query", var0.query);
               var10.addProperty("params", "EgIQAQ==");
            } else {
               if (var0.ytWebToken.isEmpty()) {
                  var0.ytWebExhausted = true;
                  break;
               }

               var10.addProperty("continuation", var0.ytWebToken);
            }

            String var11 = httpPostJsonOrigin(
               "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
               var10.toString(),
               "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
               "https://www.youtube.com"
            );
            var0.ytWebBatchIndex++;
            NativeMusicHub.YtBatchResult var12 = var11 != null && !var11.isBlank()
               ? parseYoutubeWebJson(var11, var4)
               : new NativeMusicHub.YtBatchResult(new ArrayList<>(), "");
            if (var7 && var12.tracks.isEmpty()) {
               try {
                  JsonObject var13 = new JsonObject();
                  var13.addProperty("clientName", "ANDROID");
                  var13.addProperty("clientVersion", "19.29.37");
                  JsonObject var14 = new JsonObject();
                  var14.add("client", var13);
                  JsonObject var15 = new JsonObject();
                  var15.add("context", var14);
                  var15.addProperty("query", var0.query);
                  var15.addProperty("params", "EgIQAQ==");
                  String var16 = httpPostJsonOrigin(
                     "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                     var15.toString(),
                     "com.google.android.youtube/19.29.37 (Linux; U; Android 13) gzip",
                     "https://www.youtube.com"
                  );
                  if (var16 != null && !var16.isBlank()) {
                     var12 = parseYoutubeWebJson(var16, var4);
                  }
               } catch (Throwable var17) {
               }
            }

            if (var12.tracks.isEmpty() && var12.continuationToken.isEmpty()) {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
               break;
            }

            var3.addAll(var12.tracks);
            if (!var12.continuationToken.isEmpty() && !var12.continuationToken.equals(var0.ytWebToken)) {
               var0.ytWebToken = var12.continuationToken;
            } else {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
            }
         } catch (Throwable var18) {
            var0.ytWebToken = "";
            var0.ytWebExhausted = true;
            break;
         }
      }

      return var3;
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeMusicJson(String var0) {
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
               String var8 = extractVideoId(var7);
               if (!var8.isEmpty() && var5.add(var8)) {
                  String var9 = "";
                  String var10 = "";
                  String var11 = "";
                  long var12 = 0L;
                  if (var7.has("flexColumns") && var7.get("flexColumns").isJsonArray()) {
                     JsonArray var14 = var7.getAsJsonArray("flexColumns");
                     if (var14.size() >= 1) {
                        var9 = readFlexText(var14.get(0));
                     }

                     if (var14.size() >= 2) {
                        String var15 = readFlexText(var14.get(1));

                        for (String var19 : var15.split(" \u2022 ")) {
                           String var20 = var19.trim();
                           if (!var20.isEmpty() && !var20.equalsIgnoreCase("Song") && !var20.equalsIgnoreCase("Video")) {
                              long var21 = parseDurationMs(var20);
                              if (var21 > 0L) {
                                 var12 = var21;
                              } else if (var10.isEmpty()) {
                                 var10 = var20;
                              } else if (var11.isEmpty()) {
                                 var11 = var20;
                              }
                           }
                        }
                     }
                  }

                  if (!var9.isEmpty()) {
                     String var24 = extractThumbnail(var7);
                     var1.add(
                        new NativeAudioPlayer.NativeTrack(
                           "yt-" + var8,
                           "YT Music",
                           var9,
                           var10.isEmpty() ? "YouTube Music" : var10,
                           var11,
                           var12,
                           "",
                           null,
                           var24,
                           "https://music.youtube.com/watch?v=" + var8,
                           "",
                           var8,
                           false
                        )
                     );
                  }
               }
            }
         } catch (Throwable var23) {
         }

         return new NativeMusicHub.YtBatchResult(var1, var2);
      } else {
         return new NativeMusicHub.YtBatchResult(var1, "");
      }
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0) {
      return parseYoutubeWebJson(var0, 900000L);
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0, long var1) {
      ArrayList var3 = new ArrayList();
      String var4 = "";
      long var5 = var1 > 0L ? var1 : 900000L;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var7 = JsonParser.parseString(var0);
            ArrayList<JsonObject> var8 = new ArrayList<>();
            collectVideoRenderers(var7, var8);
            var4 = extractContinuationToken(var7);
            LinkedHashSet var9 = new LinkedHashSet();

            for (JsonObject var11 : var8) {
               String var12 = str(var11, "videoId");
               if (!var12.isEmpty() && var9.add(var12) && !isShortsOrLiveVideo(var11)) {
                  String var13 = readRunsOrSimpleText(var11.get("title"));
                  if (var13.isEmpty()) {
                     var13 = readRunsOrSimpleText(var11.get("headline"));
                  }

                  var13 = var13.replaceFirst("^\\(\\d+\\)\\s*", "").replaceAll("(?i)\\s*[-\u2013\u2014|]\\s*youtube(\\s*music)?\\s*$", "").trim();
                  if (!var13.isEmpty()) {
                     String var14 = readRunsOrSimpleText(var11.get("ownerText"));
                     if (var14.isEmpty()) {
                        var14 = readRunsOrSimpleText(var11.get("longBylineText"));
                     }

                     if (var14.isEmpty()) {
                        var14 = readRunsOrSimpleText(var11.get("shortBylineText"));
                     }

                     var14 = var14.replaceAll("(?i)\\s*-\\s*topic$", "").trim();
                     String var15 = readRunsOrSimpleText(var11.get("lengthText"));
                     long var16 = parseDurationMs(var15);
                     if (var16 <= 0L || var16 >= 30000L && var16 <= var5) {
                        String var18 = "";
                        if (var11.has("thumbnail") && var11.get("thumbnail").isJsonObject()) {
                           JsonObject var19 = var11.getAsJsonObject("thumbnail");
                           if (var19.has("thumbnails") && var19.get("thumbnails").isJsonArray()) {
                              JsonArray var20 = var19.getAsJsonArray("thumbnails");
                              if (var20.size() > 0 && var20.get(var20.size() - 1).isJsonObject()) {
                                 var18 = str(var20.get(var20.size() - 1).getAsJsonObject(), "url");
                              }
                           }
                        }

                        if (var18.isEmpty()) {
                           var18 = "https://i.ytimg.com/vi/" + var12 + "/mqdefault.jpg";
                        }

                        var3.add(
                           new NativeAudioPlayer.NativeTrack(
                              "yt-" + var12,
                              "YouTube",
                              var13,
                              var14.isEmpty() ? "YouTube" : var14,
                              "",
                              var16,
                              "",
                              null,
                              var18,
                              "https://www.youtube.com/watch?v=" + var12,
                              "",
                              var12,
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var21) {
         }

         return new NativeMusicHub.YtBatchResult(var3, var4);
      } else {
         return new NativeMusicHub.YtBatchResult(var3, "");
      }
   }

   public static List<NativeAudioPlayer.NativeTrack> mergeYoutubeDualSource(
      List<NativeAudioPlayer.NativeTrack> var0, List<NativeAudioPlayer.NativeTrack> var1, int var2
   ) {
      ArrayList var3 = new ArrayList();
      LinkedHashSet var4 = new LinkedHashSet();
      if (var0 != null) {
         for (NativeAudioPlayer.NativeTrack var6 : var0) {
            if (var3.size() >= var2) {
               break;
            }

            if (var6 != null) {
               String var7 = !var6.ytVideoId.isEmpty() ? var6.ytVideoId : var6.id;
               if (var7.isEmpty() || var4.add(var7)) {
                  var3.add(var6);
               }
            }
         }
      }

      if (var1 != null) {
         for (NativeAudioPlayer.NativeTrack var9 : var1) {
            if (var3.size() >= var2) {
               break;
            }

            if (var9 != null) {
               String var10 = !var9.ytVideoId.isEmpty() ? var9.ytVideoId : var9.id;
               if (var10.isEmpty() || var4.add(var10)) {
                  var3.add(var9);
               }
            }
         }
      }

      return var3;
   }

   private static boolean isShortsOrLiveVideo(JsonObject var0) {
      try {
         if (var0.has("navigationEndpoint") && var0.get("navigationEndpoint").isJsonObject()) {
            JsonObject var1 = var0.getAsJsonObject("navigationEndpoint");
            if (var1.has("reelWatchEndpoint")) {
               return true;
            }

            if (var1.has("commandMetadata") && var1.get("commandMetadata").isJsonObject()) {
               JsonObject var2 = var1.getAsJsonObject("commandMetadata");
               if (var2.has("webCommandMetadata") && var2.get("webCommandMetadata").isJsonObject()) {
                  String var3 = str(var2.getAsJsonObject("webCommandMetadata"), "url");
                  if (var3.contains("/shorts/")) {
                     return true;
                  }
               }
            }
         }

         if (!var0.has("lengthText")) {
            return true;
         }

         if (var0.has("badges") && var0.get("badges").isJsonArray()) {
            for (JsonElement var8 : var0.getAsJsonArray("badges")) {
               if (var8.isJsonObject()) {
                  JsonObject var9 = var8.getAsJsonObject();
                  if (var9.has("metadataBadgeRenderer") && var9.get("metadataBadgeRenderer").isJsonObject()) {
                     String var4 = str(var9.getAsJsonObject("metadataBadgeRenderer"), "style");
                     String var5 = str(var9.getAsJsonObject("metadataBadgeRenderer"), "label").toUpperCase(Locale.ROOT);
                     if (var4.contains("LIVE") || var5.equals("LIVE") || var5.contains("SHORTS")) {
                        return true;
                     }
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
               if (var5.isJsonObject()) {
                  String var6 = str(var5.getAsJsonObject(), "text");
                  if (!var6.isEmpty()) {
                     var3.append(var6);
                  }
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
         if (var0.isJsonObject()) {
            JsonObject var2 = var0.getAsJsonObject();
            if (var2.has("videoRenderer") && var2.get("videoRenderer").isJsonObject()) {
               var1.add(var2.getAsJsonObject("videoRenderer"));
            } else if (var2.has("compactVideoRenderer") && var2.get("compactVideoRenderer").isJsonObject()) {
               var1.add(var2.getAsJsonObject("compactVideoRenderer"));
            } else if (var2.has("videoWithContextRenderer") && var2.get("videoWithContextRenderer").isJsonObject()) {
               var1.add(var2.getAsJsonObject("videoWithContextRenderer"));
            }

            for (String var4 : var2.keySet()) {
               collectVideoRenderers(var2.get(var4), var1);
            }
         } else if (var0.isJsonArray()) {
            for (JsonElement var6 : var0.getAsJsonArray()) {
               collectVideoRenderers(var6, var1);
            }
         }
      }
   }

   public static String extractContinuationToken(JsonElement var0) {
      if (var0 == null) {
         return "";
      }

      if (var0.isJsonObject()) {
         JsonObject var1 = var0.getAsJsonObject();
         if (var1.has("continuationEndpoint") && var1.get("continuationEndpoint").isJsonObject()) {
            JsonObject var2 = var1.getAsJsonObject("continuationEndpoint");
            if (var2.has("continuationCommand") && var2.get("continuationCommand").isJsonObject()) {
               String var3 = str(var2.getAsJsonObject("continuationCommand"), "token");
               if (!var3.isEmpty()) {
                  return var3;
               }
            }
         }

         if (var1.has("nextContinuationData") && var1.get("nextContinuationData").isJsonObject()) {
            String var6 = str(var1.getAsJsonObject("nextContinuationData"), "continuation");
            if (!var6.isEmpty()) {
               return var6;
            }
         }

         if (var1.has("continuationCommand") && var1.get("continuationCommand").isJsonObject()) {
            String var7 = str(var1.getAsJsonObject("continuationCommand"), "token");
            if (!var7.isEmpty()) {
               return var7;
            }
         }

         for (String var10 : var1.keySet()) {
            String var4 = extractContinuationToken(var1.get(var10));
            if (!var4.isEmpty()) {
               return var4;
            }
         }
      } else if (var0.isJsonArray()) {
         for (JsonElement var9 : var0.getAsJsonArray()) {
            String var11 = extractContinuationToken(var9);
            if (!var11.isEmpty()) {
               return var11;
            }
         }
      }

      return "";
   }

   private static List<NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0) {
      return searchCatalogFallbackTracks(var0, 60);
   }

   private static List<NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0, int var1) {
      ArrayList var2 = new ArrayList();

      try {
         String var3 = "https://music.163.com/api/search/get?s=" + URLEncoder.encode(var0, StandardCharsets.UTF_8) + "&type=1&limit=" + var1;
         String var4 = httpGetNetease(var3);
         if (var4 != null && var4.trim().startsWith("{")) {
            JsonObject var5 = JsonParser.parseString(var4).getAsJsonObject();
            if (var5.has("result") && var5.get("result").isJsonObject() && var5.getAsJsonObject("result").has("songs")) {
               for (JsonElement var7 : var5.getAsJsonObject("result").getAsJsonArray("songs")) {
                  if (var7.isJsonObject()) {
                     JsonObject var8 = var7.getAsJsonObject();
                     String var9 = str(var8, "id");
                     String var10 = str(var8, "name");
                     if (!var9.isEmpty() && !var10.isEmpty()) {
                        StringBuilder var11 = new StringBuilder();
                        if (var8.has("artists") && var8.get("artists").isJsonArray()) {
                           for (JsonElement var13 : var8.getAsJsonArray("artists")) {
                              if (var13.isJsonObject()) {
                                 String var14 = str(var13.getAsJsonObject(), "name");
                                 if (!var14.isEmpty()) {
                                    if (var11.length() > 0) {
                                       var11.append(", ");
                                    }

                                    var11.append(var14);
                                 }
                              }
                           }
                        }

                        String var26 = var8.has("album") && var8.get("album").isJsonObject() ? str(var8.getAsJsonObject("album"), "name") : "";
                        long var27 = var8.has("duration") && !var8.get("duration").isJsonNull() ? var8.get("duration").getAsLong() : 0L;
                        var2.add(
                           new NativeAudioPlayer.NativeTrack(
                              "ne-" + var9,
                              "YT Music",
                              var10,
                              var11.toString(),
                              var26,
                              var27,
                              "",
                              null,
                              "",
                              "https://music.163.com/#/song?id=" + var9,
                              "",
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         }
      } catch (Throwable var16) {
      }

      if (var2.isEmpty()) {
         try {
            String var17 = "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name="
               + URLEncoder.encode(var0, StandardCharsets.UTF_8)
               + "&count="
               + Math.min(var1, 50);
            String var18 = httpGet(var17);
            if (var18 != null && var18.trim().startsWith("[")) {
               for (JsonElement var20 : JsonParser.parseString(var18).getAsJsonArray()) {
                  if (var20.isJsonObject()) {
                     JsonObject var21 = var20.getAsJsonObject();
                     String var22 = str(var21, "id");
                     String var23 = str(var21, "name");
                     if (!var22.isEmpty() && !var23.isEmpty()) {
                        String var24 = joinArtists(var21.get("artist"));
                        String var25 = str(var21, "album");
                        var2.add(
                           new NativeAudioPlayer.NativeTrack(
                              "ne-" + var22, "YT Music", var23, var24, var25, 0L, "", null, "", "https://music.163.com/#/song?id=" + var22, "", "", false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var15) {
         }
      }

      return var2;
   }

   public static void resolveFullAudio(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null) {
         if (var0.localPath != null && Files.exists(var0.localPath)) {
            var0.preview = false;
         } else if (var0.streamUrl == null || var0.streamUrl.isBlank() || var0.preview || isDeprecatedPreviewUrl(var0.streamUrl)) {
            Path var1 = findLocalMatch(var0.artist, var0.title);
            if (var1 != null) {
               var0.localPath = var1;
               var0.streamUrl = var1.toUri().toString();
               var0.preview = false;
            } else {
               try {
                  boolean var2 = !var0.ytVideoId.isEmpty();
                  if (var2) {
                     String var3 = resolveYoutubeDirectStream(var0.ytVideoId, var0);
                     if (!var3.isEmpty()) {
                        var0.streamUrl = var3;
                        var0.preview = false;
                        ensurePairedLyricsAsync(var0);
                     }
                     // Keep the selected YouTube video as the only source; text search can
                     // silently attach audio from a different recording.
                     return;
                  }

                  if (var0.durationMs <= 900000L) {
                     String var5 = resolveCatalogFullStream(var0.artist, var0.title, var0, false);
                     if (!var5.isEmpty()) {
                        var0.streamUrl = var5;
                        var0.preview = false;
                        ensurePairedLyricsAsync(var0);
                        return;
                     }
                  }

                  if (!var2 && !var0.ytVideoId.isEmpty()) {
                     String var6 = resolveYoutubeDirectStream(var0.ytVideoId, var0);
                     if (!var6.isEmpty()) {
                        var0.streamUrl = var6;
                        var0.preview = false;
                        ensurePairedLyricsAsync(var0);
                        return;
                     }
                  }

                  if (var0.durationMs <= 900000L) {
                     String var7 = resolveCatalogFullStream(var0.artist, var0.title, var0, true);
                     if (!var7.isEmpty()) {
                        var0.streamUrl = var7;
                        var0.preview = false;
                        ensurePairedLyricsAsync(var0);
                     }
                  }
               } catch (Throwable var4) {
                  LyricsZymu.LOG.warn("[LyricsZymu] resolveFullAudio error for {}: {}", new Object[]{var0.title, var4.toString()});
               }
            }
         }
      }
   }

   public static String resolveYoutubeAudioUrl(String var0, String var1, String var2, NativeAudioPlayer.NativeTrack var3) {
      boolean hasSelectedVideo = var0 != null && !var0.isBlank();
      if (hasSelectedVideo) {
         String direct = resolveYoutubeDirectStream(var0, var3);
         if (!direct.isEmpty()) {
            ensurePairedLyricsAsync(var3);
            return direct;
         }

         // A selected video ID is authoritative. Never substitute a text-search
         // result from another catalogue when this exact recording is unavailable.
         return "";
      }

      boolean isLongTrack = var3 != null && var3.durationMs > 900000L;
      if (isLongTrack) {
         return "";
      }

      String catalog = resolveCatalogFullStream(var1, var2, var3, false);
      if (!catalog.isEmpty()) {
         ensurePairedLyricsAsync(var3);
         return catalog;
      }

      return resolveFallbackAudioUrl(var1, var2, var3);
   }

   public static String resolveFallbackAudioUrl(String var0, String var1, NativeAudioPlayer.NativeTrack var2) {
      String var3 = resolveCatalogFullStream(var0, var1, var2, true);
      if (!var3.isEmpty()) {
         ensurePairedLyricsAsync(var2);
         return var3;
      }

      String var4 = ((var0 == null ? "" : var0) + " " + (var1 == null ? "" : var1)).trim();
      if (!var4.isEmpty()) {
         try {
            List var5 = fetchYoutubeMusic(var4);
            if (!var5.isEmpty()) {
               NativeAudioPlayer.NativeTrack candidate = (NativeAudioPlayer.NativeTrack)var5.get(0);
               long targetDurationMs = var2 != null ? var2.durationMs : 0L;
               boolean exactRecordingMatch = candidate != null
                  && !candidate.ytVideoId.isEmpty()
                  && isStrictCatalogMatch(var1, var0, candidate.title, candidate.artist, targetDurationMs, candidate.durationMs);
               if (exactRecordingMatch) {
                  String var6 = resolveYoutubeDirectStream(candidate.ytVideoId, var2);
                  if (!var6.isEmpty()) {
                     if (var2 != null && var2.durationMs <= 0L && candidate.durationMs > 0L) {
                        var2.durationMs = candidate.durationMs;
                     }

                     ensurePairedLyricsAsync(var2);
                     return var6;
                  }
               }
            }
         } catch (Throwable var7) {
         }
      }

      return "";
   }

   private static void ensurePairedLyricsAsync(NativeAudioPlayer.NativeTrack var0) {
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

   private static void ensurePairedLyricsForTrack(NativeAudioPlayer.NativeTrack var0) {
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

   private static String resolveCatalogFullStream(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      String var4 = var0 == null ? "" : var0.trim();
      String var5 = var1 == null ? "" : var1.trim();
      if ((var4 + " " + var5).trim().isEmpty()) {
         return "";
      }

      String var6 = resolveViaUnifiedNetease(var4, var5, var2, var3);
      if (!var6.isEmpty()) {
         return var6;
      }

      CompletableFuture var7 = CompletableFuture.supplyAsync(() -> resolveViaJioSaavn(var4, var5, var2, var3), HUB_IO_POOL);
      CompletableFuture var8 = CompletableFuture.supplyAsync(() -> resolveViaAudius(var4, var5, var2, var3), HUB_IO_POOL);
      String var9 = "";
      String var10 = "";

      try {
         var9 = (String)var7.join();
      } catch (Throwable var13) {
      }

      if (!var9.isEmpty()) {
         return var9;
      }

      try {
         var10 = (String)var8.join();
      } catch (Throwable var12) {
      }

      return !var10.isEmpty() ? var10 : resolveViaSoundCloudProgressive(var4, var5, var2, var3);
   }

   private static String resolveViaUnifiedNetease(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         ArrayList<NativeMusicHub.Candidate> var4 = new ArrayList<>();
         long var5 = var2 != null ? var2.durationMs : 0L;
         if (var2 != null && var2.id != null && var2.id.startsWith("ne-")) {
            String var7 = var2.id.substring(3).trim();
            if (!var7.isEmpty()) {
               var4.add(new NativeMusicHub.Candidate(var7, var1, var0, var5, 1000));
            }
         }

         String var28 = (var0 + " " + var1).trim();
         String var8 = httpGetNetease("https://music.163.com/api/search/get?s=" + URLEncoder.encode(var28, StandardCharsets.UTF_8) + "&type=1&limit=8");
         if (var8 != null && var8.trim().startsWith("{")) {
            JsonObject var9 = JsonParser.parseString(var8).getAsJsonObject();
            if (var9.has("result") && var9.get("result").isJsonObject() && var9.getAsJsonObject("result").has("songs")) {
               for (JsonElement var11 : var9.getAsJsonObject("result").getAsJsonArray("songs")) {
                  if (var11.isJsonObject()) {
                     JsonObject var12 = var11.getAsJsonObject();
                     String var13 = str(var12, "id");
                     String var14 = str(var12, "name");
                     if (!var13.isEmpty() && !var14.isEmpty()) {
                        StringBuilder var15 = new StringBuilder();
                        if (var12.has("artists") && var12.get("artists").isJsonArray()) {
                           for (JsonElement var17 : var12.getAsJsonArray("artists")) {
                              if (var17.isJsonObject()) {
                                 String var18 = str(var17.getAsJsonObject(), "name");
                                 if (!var18.isEmpty()) {
                                    if (var15.length() > 0) {
                                       var15.append(", ");
                                    }

                                    var15.append(var18);
                                 }
                              }
                           }
                        }

                        long var44 = var12.has("duration") && !var12.get("duration").isJsonNull() ? var12.get("duration").getAsLong() : 0L;
                        int var49 = scoreMatch(var1, var0, var14, var15.toString());
                        if (isStrictCatalogMatch(var1, var0, var14, var15.toString(), var5, var44)
                           && var49 >= (var3 ? 10 : 35)) {
                           if (var5 > 0L && var44 > 0L) {
                              long var19 = Math.abs(var44 - var5);
                              if (!var3 && var19 > 4500L) {
                                 continue;
                              }

                              if (var19 <= 1200L) {
                                 var49 += 45;
                              } else if (var19 <= 2500L) {
                                 var49 += 25;
                              } else if (var19 > 5000L) {
                                 var49 -= 55;
                              }
                           }

                           var4.add(new NativeMusicHub.Candidate(var13, var14, var15.toString(), var44, var49));
                        }
                     }
                  }
               }
            }
         }

         if (var4.isEmpty()) {
            String var29 = httpGet(
               "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name=" + URLEncoder.encode(var28, StandardCharsets.UTF_8) + "&count=6"
            );
            if (var29 != null && var29.trim().startsWith("[")) {
               for (JsonElement var33 : JsonParser.parseString(var29).getAsJsonArray()) {
                  if (var33.isJsonObject()) {
                     JsonObject var35 = var33.getAsJsonObject();
                     String var37 = str(var35, "url_id");
                     if (var37.isEmpty()) {
                        var37 = str(var35, "id");
                     }

                     String var39 = str(var35, "name");
                     String var41 = joinArtists(var35.get("artist"));
                     if (!var37.isEmpty() && !var39.isEmpty()) {
                        int var45 = scoreMatch(var1, var0, var39, var41);
                        if (isStrictCatalogMatch(var1, var0, var39, var41, var5, 0L)
                           && var45 >= (var3 ? 10 : 35)) {
                           var4.add(new NativeMusicHub.Candidate(var37, var39, var41, 0L, var45));
                        }
                     }
                  }
               }
            }
         }

         var4.sort((var0x, var1x) -> Integer.compare(((NativeMusicHub.Candidate)var1x).score, ((NativeMusicHub.Candidate)var0x).score));
         String var30 = "";
         NativeMusicHub.Candidate var32 = null;
         int var34 = var4.isEmpty() ? 0 : ((NativeMusicHub.Candidate)var4.get(0)).score;

         for (int var36 = 0; var36 < Math.min(4, var4.size()); var36++) {
            NativeMusicHub.Candidate var38 = (NativeMusicHub.Candidate)var4.get(var36);
            if (var32 != null && var38.score < var34 - 20) {
               break;
            }

            String var40 = "";

            for (String var50 : new String[]{"320", "192", "128"}) {
               String var52 = httpGet(
                  "https://music-api.gdstudio.xyz/api.php?types=url&source=netease&id=" + URLEncoder.encode(var38.id, StandardCharsets.UTF_8) + "&br=" + var50
               );
               if (var52 != null && var52.trim().startsWith("{")) {
                  JsonObject var20 = JsonParser.parseString(var52).getAsJsonObject();
                  String var21 = str(var20, "url");
                  long var22 = var20.has("size") && !var20.get("size").isJsonNull() ? var20.get("size").getAsLong() : 0L;
                  long var24 = var38.durationMs > 60000L ? Math.max(400000L, var38.durationMs / 1000L * 6500L) : 400000L;
                  if (!var21.isEmpty() && !isDeprecatedPreviewUrl(var21) && (var22 <= 0L || var22 >= var24) && probeAudioStream(var21)) {
                     var40 = var21;
                     break;
                  }
               }
            }

            if (!var40.isEmpty()) {
               long var43 = var38.durationMs > 0L ? var38.durationMs : var5;
               Lyrics var48 = null;

               try {
                  long var51 = Long.parseLong(var38.id);
                  var48 = LyricsFetcher.fetchNeteaseLyricsById(var51, var0, var1, var43);
               } catch (Throwable var26) {
               }

               if (var48 != null && var48.synced) {
                  if (var2 != null) {
                     var2.preview = false;
                     if (var38.durationMs > 0L) {
                        var2.durationMs = var38.durationMs;
                     }

                     LyricsFetcher.registerPairedLyrics(var2.id, var2.artist, var2.title, var48, var2.durationMs);
                  }

                  return var40;
               }

               if (var32 == null) {
                  var30 = var40;
                  var32 = var38;
               }
            }
         }

         if (var32 != null && !var30.isEmpty()) {
            if (var2 != null) {
               var2.preview = false;
               if (var32.durationMs > 0L) {
                  var2.durationMs = var32.durationMs;
               }
            }

            return var30;
         }
      } catch (Throwable var27) {
      }

      return "";
   }

   private static String resolveViaJioSaavn(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String var4 = (var0 + " " + var1).trim();
         String var5 = httpGet(
            "https://www.jiosaavn.com/api.php?__call=search.getResults&_format=json&_marker=0&api_version=4&ctx=web6dot0&n=6&p=1&q="
               + URLEncoder.encode(var4, StandardCharsets.UTF_8)
         );
         if (var5 == null || !var5.trim().startsWith("{")) {
            return "";
         }

         JsonObject var6 = JsonParser.parseString(var5).getAsJsonObject();
         if (!var6.has("results") || !var6.get("results").isJsonArray()) {
            return "";
         }

         ArrayList<NativeMusicHub.Candidate> var7 = new ArrayList<>();

         for (JsonElement var9 : var6.getAsJsonArray("results")) {
            if (var9.isJsonObject()) {
               JsonObject var10 = var9.getAsJsonObject();
               String var11 = str(var10, "title");
               JsonObject var12 = var10.has("more_info") && var10.get("more_info").isJsonObject() ? var10.getAsJsonObject("more_info") : null;
               if (var12 != null) {
                  String var13 = str(var12, "encrypted_media_url");
                  if (!var13.isEmpty()) {
                     long var14 = 0L;

                     try {
                        String var16 = str(var12, "duration");
                        if (!var16.isEmpty()) {
                           var14 = Long.parseLong(var16);
                        }
                     } catch (Throwable var19) {
                     }

                     if (var14 <= 0L || var14 >= 45L) {
                        String var25 = str(var12, "singers");
                        if (var25.isEmpty()) {
                           var25 = str(var10, "subtitle");
                        }

                        int var17 = scoreMatch(var1, var0, var11, var25);
                        if (isStrictCatalogMatch(var1, var0, var11, var25, var2 != null ? var2.durationMs : 0L, var14 * 1000L)
                           && var17 >= (var3 ? 25 : 50)) {
                           NativeMusicHub.Candidate var18 = new NativeMusicHub.Candidate(var13, var11, var25, var14 * 1000L, var17);
                           var18.flag = "true".equalsIgnoreCase(str(var12, "320kbps"));
                           var7.add(var18);
                        }
                     }
                  }
               }
            }
         }

         var7.sort((var0x, var1x) -> Integer.compare(((NativeMusicHub.Candidate)var1x).score, ((NativeMusicHub.Candidate)var0x).score));

         for (int var21 = 0; var21 < Math.min(2, var7.size()); var21++) {
            NativeMusicHub.Candidate var22 = (NativeMusicHub.Candidate)var7.get(var21);
            String var23 = decryptJioSaavnUrl(var22.id);
            if (!var23.isEmpty()) {
               String var24 = var22.flag ? var23.replace("_96.mp4", "_320.mp4") : var23.replace("_96.mp4", "_160.mp4");
               if (probeAudioStream(var24)) {
                  if (var2 != null) {
                     var2.preview = false;
                     if (var22.durationMs > 0L && (var2.durationMs <= 0L || Math.abs(var22.durationMs - var2.durationMs) > 2500L)) {
                        var2.durationMs = var22.durationMs;
                     }
                  }

                  return var24;
               }
            }
         }
      } catch (Throwable var20) {
      }

      return "";
   }

   private static String resolveViaAudius(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String var4 = (var0 + " " + var1).trim();
         String var5 = httpGet("https://api.audius.co/v1/tracks/search?query=" + URLEncoder.encode(var4, StandardCharsets.UTF_8) + "&app_name=LyricsZymu");
         if (var5 == null || !var5.trim().startsWith("{")) {
            return "";
         }

         JsonObject var6 = JsonParser.parseString(var5).getAsJsonObject();
         if (!var6.has("data") || !var6.get("data").isJsonArray()) {
            return "";
         }

         ArrayList<NativeMusicHub.Candidate> var7 = new ArrayList<>();

         for (JsonElement var9 : var6.getAsJsonArray("data")) {
            if (var9.isJsonObject()) {
               JsonObject var10 = var9.getAsJsonObject();
               String var11 = str(var10, "id");
               String var12 = str(var10, "title");
               long var13 = var10.has("duration") && !var10.get("duration").isJsonNull() ? var10.get("duration").getAsLong() : 0L;
               if (!var11.isEmpty() && !var12.isEmpty() && (var13 <= 0L || var13 >= 45L)) {
                  String var15 = var10.has("user") && var10.get("user").isJsonObject() ? str(var10.getAsJsonObject("user"), "name") : "";
                  int var16 = scoreMatch(var1, var0, var12, var15);
                  if (isStrictCatalogMatch(var1, var0, var12, var15, var2 != null ? var2.durationMs : 0L, var13 * 1000L)
                     && var16 >= (var3 ? 25 : 45)) {
                     var7.add(new NativeMusicHub.Candidate(var11, var12, var15, var13 * 1000L, var16));
                  }
               }
            }
         }

         var7.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var18 = 0; var18 < Math.min(2, var7.size()); var18++) {
            NativeMusicHub.Candidate var19 = (NativeMusicHub.Candidate)var7.get(var18);
            String var20 = "https://api.audius.co/v1/tracks/" + URLEncoder.encode(var19.id, StandardCharsets.UTF_8) + "/stream?app_name=LyricsZymu";
            if (probeAudioStream(var20)) {
               if (var2 != null) {
                  var2.preview = false;
                  if (var19.durationMs > 0L && (var2.durationMs <= 0L || Math.abs(var19.durationMs - var2.durationMs) > 2500L)) {
                     var2.durationMs = var19.durationMs;
                  }
               }

               return var20;
            }
         }
      } catch (Throwable var17) {
      }

      return "";
   }

   private static String resolveViaSoundCloudProgressive(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String var4 = getSoundCloudClientId();
         if (var4.isEmpty()) {
            return "";
         }

         String var5 = (var0 + " " + var1).trim();
         String var6 = httpGet(
            "https://api-v2.soundcloud.com/search/tracks?q=" + URLEncoder.encode(var5, StandardCharsets.UTF_8) + "&client_id=" + var4 + "&limit=8"
         );
         if (var6 == null || !var6.trim().startsWith("{")) {
            return "";
         }

         JsonObject var7 = JsonParser.parseString(var6).getAsJsonObject();
         if (!var7.has("collection") || !var7.get("collection").isJsonArray()) {
            return "";
         }

         for (JsonElement var9 : var7.getAsJsonArray("collection")) {
            if (var9.isJsonObject()) {
               JsonObject var10 = var9.getAsJsonObject();
               long var11 = var10.has("duration") && !var10.get("duration").isJsonNull() ? var10.get("duration").getAsLong() : 0L;
               if (var11 >= 45000L) {
                  String var13 = str(var10, "title");
                  String var14 = var10.has("user") && var10.get("user").isJsonObject() ? str(var10.getAsJsonObject("user"), "username") : "";
                  long targetDurationMs = var2 != null ? var2.durationMs : 0L;
                  if (isStrictCatalogMatch(var1, var0, var13, var14, targetDurationMs, var11)
                     && scoreMatch(var1, var0, var13, var14) >= (var3 ? 20 : 40)) {
                     JsonObject var15 = var10.has("media") && var10.get("media").isJsonObject() ? var10.getAsJsonObject("media") : null;
                     if (var15 != null && var15.has("transcodings") && var15.get("transcodings").isJsonArray()) {
                        String var16 = str(var10, "track_authorization");

                        for (JsonElement var18 : var15.getAsJsonArray("transcodings")) {
                           if (var18.isJsonObject()) {
                              JsonObject var19 = var18.getAsJsonObject();
                              if (!var19.has("snipped") || !var19.get("snipped").getAsBoolean()) {
                                 JsonObject var20 = var19.has("format") && var19.get("format").isJsonObject() ? var19.getAsJsonObject("format") : null;
                                 if (var20 != null && "progressive".equals(str(var20, "protocol"))) {
                                    String var21 = str(var19, "url");
                                    if (!var21.isEmpty()) {
                                       String var22 = var21.contains("?") ? "&" : "?";
                                       String var23 = httpGet(
                                          var21
                                             + var22
                                             + "client_id="
                                             + var4
                                             + (var16.isEmpty() ? "" : "&track_authorization=" + URLEncoder.encode(var16, StandardCharsets.UTF_8))
                                       );
                                       if (var23 != null && var23.trim().startsWith("{")) {
                                          String var24 = str(JsonParser.parseString(var23).getAsJsonObject(), "url");
                                          if (!var24.isEmpty() && probeAudioStream(var24)) {
                                             if (var2 != null) {
                                                var2.preview = false;
                                                if (var11 > 0L && (var2.durationMs <= 0L || Math.abs(var11 - var2.durationMs) > 2500L)) {
                                                   var2.durationMs = var11;
                                                }
                                             }

                                             return var24;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var25) {
      }

      return "";
   }

   private static String[] fetchYoutubePlayerStream(String var0, String var1, String var2, String var3) {
      try {
         JsonObject var4 = new JsonObject();
         var4.addProperty("clientName", var1);
         var4.addProperty("clientVersion", var2);
         JsonObject var5 = new JsonObject();
         var5.add("client", var4);
         JsonObject var6 = new JsonObject();
         var6.add("context", var5);
         var6.addProperty("videoId", var0);
         var6.addProperty("contentCheckOk", Boolean.TRUE);
         var6.addProperty("racyCheckOk", Boolean.TRUE);
         String var7 = httpPostJson("https://www.youtube.com/youtubei/v1/player?prettyPrint=false", var6.toString(), var3);
         if (var7 != null && !var7.isBlank()) {
            JsonObject var8 = JsonParser.parseString(var7).getAsJsonObject();
            if (var8.has("streamingData") && var8.get("streamingData").isJsonObject()) {
               JsonObject var9 = var8.getAsJsonObject("streamingData");
               if (var9.has("adaptiveFormats") && var9.get("adaptiveFormats").isJsonArray()) {
                  String var10 = pickCompatibleAudioStream(var9.getAsJsonArray("adaptiveFormats"), "mimeType", "url", "bitrate", "contentLength");
                  if (!var10.isEmpty() && probeAudioStream(var10)) {
                     String var11 = "";
                     if (var8.has("videoDetails") && var8.get("videoDetails").isJsonObject()) {
                        var11 = str(var8.getAsJsonObject("videoDetails"), "lengthSeconds");
                     }

                     return new String[]{var10, var11};
                  }
               }
            }
         }
      } catch (Throwable var12) {
      }

      return null;
   }

   private static String resolveYoutubeDirectStream(String var0, NativeAudioPlayer.NativeTrack var1) {
      if (var0 != null && !var0.isBlank()) {
         CompletableFuture var2 = CompletableFuture.supplyAsync(
            () -> fetchYoutubePlayerStream(var0, "ANDROID_VR", "1.56.21", "com.google.android.apps.youtube.vr.oculus/1.56.21 (Linux; U; Android 12L) gzip"),
            HUB_IO_POOL
         );
         CompletableFuture var3 = CompletableFuture.supplyAsync(
            () -> fetchYoutubePlayerStream(var0, "IOS", "19.45.4", "com.google.ios.youtube/19.45.4 (iPhone16,2; U; CPU iOS 18_1 like Mac OS X;)"), HUB_IO_POOL
         );
         String[] var4 = null;

         try {
            var4 = (String[])var2.join();
         } catch (Throwable var15) {
         }

         if (var4 == null) {
            try {
               var4 = (String[])var3.join();
            } catch (Throwable var14) {
            }
         }

         if (var4 != null && var4[0] != null && !var4[0].isEmpty()) {
            if (var1 != null) {
               var1.preview = false;
               if (var4[1] != null && !var4[1].isEmpty()) {
                  try {
                     long var16 = Long.parseLong(var4[1]) * 1000L;
                     if (var16 > 0L) {
                        var1.durationMs = var16;
                     }
                  } catch (Throwable var12) {
                  }
               }
            }

            return var4[0];
         } else {
            for (String var6 : getLiveInvidiousHosts()) {
               try {
                  String var7 = httpGet(var6 + "/api/v1/videos/" + URLEncoder.encode(var0, StandardCharsets.UTF_8));
                  if (var7 != null && var7.trim().startsWith("{")) {
                     JsonObject var8 = JsonParser.parseString(var7).getAsJsonObject();
                     if (var8.has("adaptiveFormats") && var8.get("adaptiveFormats").isJsonArray()) {
                        String var9 = pickCompatibleAudioStream(var8.getAsJsonArray("adaptiveFormats"), "type", "url", "bitrate", "clen");
                        if (!var9.isEmpty() && probeAudioStream(var9)) {
                           if (var1 != null) {
                              var1.preview = false;
                              if (var8.has("lengthSeconds") && !var8.get("lengthSeconds").isJsonNull()) {
                                 long var10 = var8.get("lengthSeconds").getAsLong() * 1000L;
                                 if (var10 > 0L) {
                                    var1.durationMs = var10;
                                 }
                              }
                           }

                           return var9;
                        }
                     }
                  }
               } catch (Throwable var13) {
               }
            }

            return "";
         }
      } else {
         return "";
      }
   }

   private static List<String> getLiveInvidiousHosts() {
      long var0 = System.currentTimeMillis();
      if (!cachedInvidiousInstances.isEmpty() && var0 - cachedInvidiousAt < 600000L) {
         return cachedInvidiousInstances;
      }

      ArrayList var2 = new ArrayList();

      try {
         String var3 = httpGet("https://api.invidious.io/instances.json?sort_by=health");
         if (var3 != null && var3.trim().startsWith("[")) {
            for (JsonElement var5 : JsonParser.parseString(var3).getAsJsonArray()) {
               if (var5.isJsonArray() && var5.getAsJsonArray().size() >= 2) {
                  JsonElement var6 = var5.getAsJsonArray().get(1);
                  if (var6.isJsonObject()) {
                     JsonObject var7 = var6.getAsJsonObject();
                     if ("https".equalsIgnoreCase(str(var7, "type")) && var7.has("api") && var7.get("api").getAsBoolean()) {
                        String var8 = str(var7, "uri");
                        if (var8.startsWith("https://")) {
                           var2.add(var8.replaceAll("/+$", ""));
                           if (var2.size() >= 4) {
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var9) {
      }

      cachedInvidiousInstances = var2;
      cachedInvidiousAt = var0;
      return var2;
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
            String var6 = httpGet((String)var4.get(var5));
            if (var6 != null) {
               Matcher var7 = Pattern.compile("client_id\\s*:\\s*\"([A-Za-z0-9]{20,40})\"").matcher(var6);
               if (var7.find()) {
                  cachedSoundCloudClientId = var7.group(1);
                  cachedSoundCloudClientIdAt = var0;
                  return cachedSoundCloudClientId;
               }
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

   private static boolean isStrictCatalogMatch(String targetTitle, String targetArtist, String candidateTitle, String candidateArtist, long targetDurationMs, long candidateDurationMs) {
      String wantedTitle = normalizeStrictMusicText(targetTitle);
      String foundTitle = normalizeStrictMusicText(candidateTitle);
      String wantedArtist = normalizeStrictMusicText(targetArtist);
      String foundArtist = normalizeStrictMusicText(candidateArtist);
      if (wantedTitle.isEmpty() || foundTitle.isEmpty() || !strictMusicTextEquivalent(wantedTitle, foundTitle)) {
         return false;
      }

      if (!wantedArtist.isEmpty() && (foundArtist.isEmpty() || !strictMusicTextEquivalent(wantedArtist, foundArtist))) {
         return false;
      }

      if (targetDurationMs > 0L && candidateDurationMs > 0L) {
         long difference = Math.abs(targetDurationMs - candidateDurationMs);
         long tolerance = Math.max(10000L, Math.round(targetDurationMs * 0.06D));
         if (difference > tolerance) {
            return false;
         }
      }

      return true;
   }

   private static String normalizeStrictMusicText(String value) {
      if (value == null) {
         return "";
      }

      return value.toLowerCase(Locale.ROOT)
         .replaceAll("\\((?:official\\s+)?(?:audio|video|lyrics?)\\)", " ")
         .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
         .replaceAll("\\s+", " ")
         .trim();
   }

   private static boolean strictMusicTextEquivalent(String wanted, String found) {
      if (wanted.equals(found)) {
         return true;
      }

      if (wanted.contains(found) || found.contains(wanted)) {
         int shorter = Math.min(wanted.length(), found.length());
         int longer = Math.max(wanted.length(), found.length());
         return longer > 0 && (double)shorter / (double)longer >= 0.78D;
      }

      String[] wantedTokens = wanted.split("\\s+");
      String[] foundTokens = found.split("\\s+");
      if (wantedTokens.length == 1 || foundTokens.length == 1) {
         return false;
      }

      Set<String> foundSet = new HashSet<>(Arrays.asList(foundTokens));
      int matched = 0;
      for (String token : wantedTokens) {
         if (token.length() >= 2 && foundSet.contains(token)) {
            matched++;
         }
      }

      return matched > 0 && (double)matched / (double)wantedTokens.length >= 0.75D;
   }

   private static int scoreMatch(String var0, String var1, String var2, String var3) {
      String var4 = normalizeWords(var0);
      String var5 = normalizeWords(var1);
      String var6 = normalizeWords(var2);
      String var7 = normalizeWords(var3);
      // Preserve Japanese, Korean and other non-Latin titles when ASCII normalization is empty.
      if (var4.isEmpty()) {
         var4 = normalizeStrictMusicText(var0);
      }
      if (var5.isEmpty()) {
         var5 = normalizeStrictMusicText(var1);
      }
      if (var6.isEmpty()) {
         var6 = normalizeStrictMusicText(var2);
      }
      if (var7.isEmpty()) {
         var7 = normalizeStrictMusicText(var3);
      }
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

      String var16 = var2.toLowerCase(Locale.ROOT);
      String var10 = (var0 == null ? "" : var0).toLowerCase(Locale.ROOT);

      for (String var14 : new String[]{
         "karaoke", "instrumental", "tribute", "ringtone", "nightcore", "sped up", "slowed", "8d", "8-d", "cover", "piano version", "lofi"
      }) {
         if (var16.contains(var14) && !var10.contains(var14)) {
            var8 -= 60;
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
         return var0.getAsString();
      }

      if (var0.isJsonArray()) {
         StringBuilder var1 = new StringBuilder();

         for (JsonElement var3 : var0.getAsJsonArray()) {
            if (var3 != null && !var3.isJsonNull()) {
               if (var1.length() > 0) {
                  var1.append(", ");
               }

               var1.append(var3.getAsString());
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
         JsonObject var8;
         String var9;
         boolean var10;
         while (true) {
            if (!var7.hasNext()) {
               return var5;
            }

            JsonElement var11 = (JsonElement)var7.next();
            if (var11.isJsonObject()) {
               var8 = var11.getAsJsonObject();
               var9 = str(var8, var2);
               if (!var9.isEmpty() && !isDeprecatedPreviewUrl(var9)) {
                  String var12 = str(var8, var1).toLowerCase(Locale.ROOT);
                  String var13 = str(var8, "codec").toLowerCase(Locale.ROOT);
                  var10 = var12.contains("audio/mpeg") || var12.contains("mp3");
                  boolean var14 = var12.contains("audio/mp4") || var12.contains("mp4a") || var13.contains("mp4a");
                  if ((var10 || var14) && !var12.contains("webm") && !var12.contains("opus")) {
                     if (var4 == null || !var8.has(var4)) {
                        break;
                     }

                     try {
                        long var15 = Long.parseLong(var8.get(var4).getAsString());
                        if (var15 <= 0L || var15 >= 350000L) {
                           break;
                        }
                     } catch (Throwable var18) {
                        break;
                     }
                  }
               }
            }
         }

         int var19 = 128000;
         if (var8.has(var3) && !var8.get(var3).isJsonNull()) {
            try {
               var19 = Integer.parseInt(var8.get(var3).getAsString());
            } catch (Throwable var17) {
            }
         }

         int var20 = (var10 ? 2000 : 1000) + Math.min(400, var19 / 1000);
         if (var20 > var6) {
            var6 = var20;
            var5 = var9;
         }
      }
   }

   private static boolean probeAudioStream(String var0) {
      try {
         HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(4500L))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            .header("Accept", "*/*")
            .header("Range", "bytes=0-63")
            .GET()
            .build();
         HttpResponse var2 = HTTP_CLIENT.send(var1, BodyHandlers.ofInputStream());
         int var3 = var2.statusCode();
         if (var3 >= 200 && var3 < 400) {
            String var15 = var2.headers().firstValue("content-type").orElse("").toLowerCase(Locale.ROOT);
            if (!var15.contains("text/html") && !var15.contains("application/json")) {
               byte[] var16;
               try (InputStream var6 = (InputStream)var2.body()) {
                  var16 = var6 == null ? new byte[0] : var6.readNBytes(32);
               }

               if (var16.length >= 4 && var16[0] != 60 && (var16[0] != 123 || var16[1] != 34)) {
                  boolean var17 = var16[0] == 73 && var16[1] == 68 && var16[2] == 51 || (var16[0] & 255) == 255 && (var16[1] & 224) == 224;
                  boolean var7 = var16.length >= 8 && var16[4] == 102 && var16[5] == 116 && var16[6] == 121 && var16[7] == 112;
                  boolean var8 = var16[0] == 79 && var16[1] == 103 && var16[2] == 103 && var16[3] == 83;
                  boolean var9 = var16[0] == 82 && var16[1] == 73 && var16[2] == 70 && var16[3] == 70;
                  return var17 || var7 || var8 || var9 || var15.contains("audio/");
               } else {
                  return false;
               }
            } else {
               try {
                  InputStream var5 = (InputStream)var2.body();
                  if (var5 != null) {
                     var5.close();
                  }
               } catch (Throwable var11) {
               }

               return false;
            }
         } else {
            try {
               InputStream var4 = (InputStream)var2.body();
               if (var4 != null) {
                  var4.close();
               }
            } catch (Throwable var12) {
            }

            return false;
         }
      } catch (Throwable var14) {
         return false;
      }
   }

   private static boolean isDeprecatedPreviewUrl(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("dzcdn.net") || var1.contains("cdnt-preview") || var1.contains("itunes.apple.com");
   }

   private static Path findLocalMatch(String var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = normalizeMatch(var1);
         String var3 = normalizeMatch(var0);
         if (var2.length() < 2) {
            return null;
         }

         for (Path var5 : localMusicDirs()) {
            try {
               if (Files.isDirectory(var5)) {
                  try (Stream<Path> var6 = Files.walk(var5, 3)) {
                     for (Path var8 : var6.filter(var0x -> Files.isRegularFile(var0x)).toList()) {
                        String var9 = var8.getFileName().toString();
                        String var10 = var9.toLowerCase(Locale.ROOT);
                        if (!var9.startsWith(".")
                           && !var9.contains(".trashed")
                           && (var10.endsWith(".mp3") || var10.endsWith(".m4a") || var10.endsWith(".aac") || var10.endsWith(".ogg") || var10.endsWith(".wav"))) {
                           String var11 = normalizeMatch(var9);
                           if (var11.contains(var2) && (var3.isEmpty() || var11.contains(var3))) {
                              return var8;
                           }
                        }
                     }
                  }
               }
            } catch (Throwable var15) {
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static String normalizeMatch(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }

   private static Set<Path> localMusicDirs() {
      LinkedHashSet var0 = new LinkedHashSet();

      try {
         Path var1 = ConfigManager.dir().resolve("music");
         Files.createDirectories(var1);
         var0.add(var1);
      } catch (Throwable var3) {
      }

      var0.add(Paths.get("/sdcard/Download/LyricsZymu"));
      var0.add(Paths.get("/storage/emulated/0/Download/LyricsZymu"));
      var0.add(Paths.get("/storage/emulated/0/Music"));
      var0.add(Paths.get("/sdcard/Music"));
      var0.add(Paths.get("/storage/emulated/0/Download"));
      var0.add(Paths.get("/sdcard/Download"));
      var0.add(Paths.get("/storage/emulated/0/LyricsZymu/Music"));
      var0.add(Paths.get("/sdcard/LyricsZymu/Music"));

      try {
         var0.add(FabricLoader.getInstance().getGameDir().resolve("lyricszymu-downloads"));
      } catch (Throwable var2) {
      }

      return var0;
   }

   private static List<NativeAudioPlayer.NativeTrack> scanLocalMusic(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT).trim();
      LinkedHashSet var3 = new LinkedHashSet();

      for (Path var5 : localMusicDirs()) {
         if (var1.size() >= 300) {
            break;
         }

         try {
            if (Files.isDirectory(var5)) {
               try (Stream<Path> var6 = Files.walk(var5, 3)) {
                  var6.filter((Path var0x) -> Files.isRegularFile(var0x)).forEach((Path var3x) -> addLocalFile(var1, var3, var2, var3x));
               }
            }
         } catch (Throwable var11) {
         }
      }

      return var1;
   }

   private static void addLocalFile(List<NativeAudioPlayer.NativeTrack> var0, Set<String> var1, String var2, Path var3) {
      if (var0.size() < 300) {
         String var4 = var3.getFileName().toString();
         String var5 = var4.toLowerCase(Locale.ROOT);
         if (!var4.startsWith(".")
            && !var4.contains(".trashed")
            && (var5.endsWith(".mp3") || var5.endsWith(".m4a") || var5.endsWith(".aac") || var5.endsWith(".ogg") || var5.endsWith(".wav"))) {
            String var6 = var3.toAbsolutePath().normalize().toString();
            if (var1.add(var6)) {
               String var7 = var4.substring(0, var4.lastIndexOf(46));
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
                     new NativeAudioPlayer.NativeTrack(
                        "loc-" + Integer.toHexString(var6.hashCode()), "Musik HP", var9, var8, var11, 0L, "", var3, "", "", "", "", false
                     )
                  );
               }
            }
         }
      }
   }

   public static byte[] fetchCoverForQuery(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            String var1 = httpGet("https://api.deezer.com/search?q=" + URLEncoder.encode(var0.trim(), StandardCharsets.UTF_8) + "&limit=1");
            if (var1 != null && !var1.isBlank()) {
               JsonObject var2 = JsonParser.parseString(var1).getAsJsonObject();
               if (var2.has("data") && var2.get("data").isJsonArray() && var2.getAsJsonArray("data").size() > 0) {
                  JsonObject var3 = var2.getAsJsonArray("data").get(0).getAsJsonObject();
                  if (var3.has("album") && var3.get("album").isJsonObject()) {
                     String var4 = str(var3.getAsJsonObject("album"), "cover_medium");
                     if (!var4.isEmpty()) {
                        return NativeAudioPlayer.downloadBytes(var4, 524288);
                     }
                  }
               }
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
         if (var0.isJsonObject()) {
            JsonObject var2 = var0.getAsJsonObject();
            if (var2.has("musicResponsiveListItemRenderer") && var2.get("musicResponsiveListItemRenderer").isJsonObject()) {
               var1.add(var2.getAsJsonObject("musicResponsiveListItemRenderer"));
            }

            for (String var4 : var2.keySet()) {
               collectRenderers(var2.get(var4), var1);
            }
         } else if (var0.isJsonArray()) {
            for (JsonElement var6 : var0.getAsJsonArray()) {
               collectRenderers(var6, var1);
            }
         }
      }
   }

   private static String extractVideoId(JsonObject var0) {
      try {
         String var1 = var0.getAsJsonObject("overlay")
            .getAsJsonObject("musicItemThumbnailOverlayRenderer")
            .getAsJsonObject("content")
            .getAsJsonObject("musicPlayButtonRenderer")
            .getAsJsonObject("playNavigationEndpoint")
            .getAsJsonObject("watchEndpoint")
            .get("videoId")
            .getAsString();
         if (var1 != null && !var1.isEmpty()) {
            return var1;
         }
      } catch (Throwable var3) {
      }

      try {
         return var0.getAsJsonObject("playlistItemData").get("videoId").getAsString();
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String readFlexText(JsonElement var0) {
      try {
         JsonArray var1 = var0.getAsJsonObject().getAsJsonObject("musicResponsiveListItemFlexColumnRenderer").getAsJsonObject("text").getAsJsonArray("runs");
         StringBuilder var2 = new StringBuilder();

         for (JsonElement var4 : var1) {
            if (var4.isJsonObject() && var4.getAsJsonObject().has("text")) {
               var2.append(var4.getAsJsonObject().get("text").getAsString());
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

   private static String readCappedUtf8(InputStream var0, int var1) throws Exception {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream(8192);
      byte[] var3 = new byte[8192];
      int var4 = 0;

      int var5;
      while ((var5 = var0.read(var3)) >= 0) {
         if (var5 != 0) {
            int var6 = Math.min(var5, var1 - var4);
            if (var6 > 0) {
               var2.write(var3, 0, var6);
               var4 += var6;
            }

            if (var4 >= var1) {
               break;
            }
         }
      }

      return var2.toString(StandardCharsets.UTF_8);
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

   private static NativeMusicHub.CachedSearch getCachedSearch(String var0) {
      NativeMusicHub.CachedSearch var1 = SEARCH_CACHE.get(var0);
      if (var1 == null) {
         return null;
      } else if (System.currentTimeMillis() - var1.createdAtMs > 300000L) {
         SEARCH_CACHE.remove(var0);
         return null;
      } else {
         return var1;
      }
   }

   private static void putCachedSearch(String var0, List<NativeAudioPlayer.NativeTrack> var1, NativeMusicHub.SearchSession var2) {
      if (var1 != null && !var1.isEmpty() && var2 != null) {
         SEARCH_CACHE.put(
            var0, new NativeMusicHub.CachedSearch(System.currentTimeMillis(), new ArrayList<>(var1), new NativeMusicHub.SearchSession(var2, var2.generation))
         );
      }
   }

   private static String httpGetNetease(String var0) {
      try {
         HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(6500L))
            .header("Referer", "https://music.163.com/")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            .header("Accept", "application/json,*/*")
            .header("Accept-Encoding", "gzip")
            .GET()
            .build();
         return readResponseUtf8(HTTP_CLIENT.send(var1, BodyHandlers.ofInputStream()), 2097152);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String httpGet(String var0) {
      try {
         HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(6500L))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            .header("Accept", "application/json,text/html,*/*")
            .header("Accept-Encoding", "gzip")
            .GET()
            .build();
         return readResponseUtf8(HTTP_CLIENT.send(var1, BodyHandlers.ofInputStream()), 2097152);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String httpPostJson(String var0, String var1, String var2) {
      return httpPostJsonOrigin(var0, var1, var2, "https://music.youtube.com");
   }

   private static String httpPostJsonOrigin(String var0, String var1, String var2, String var3) {
      try {
         HttpRequest var4 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(6500L))
            .header("Content-Type", "application/json; charset=UTF-8")
            .header("User-Agent", var2)
            .header("Origin", var3)
            .header("Accept-Encoding", "gzip")
            .POST(BodyPublishers.ofString(var1, StandardCharsets.UTF_8))
            .build();
         return readResponseUtf8(HTTP_CLIENT.send(var4, BodyHandlers.ofInputStream()), 2097152);
      } catch (Throwable var5) {
         return "";
      }
   }

   private static final class CachedSearch {
      final long createdAtMs;
      final List<NativeAudioPlayer.NativeTrack> tracks;
      final NativeMusicHub.SearchSession session;

      CachedSearch(long var1, List<NativeAudioPlayer.NativeTrack> var3, NativeMusicHub.SearchSession var4) {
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
      public final List<NativeAudioPlayer.NativeTrack> tracks;
      public final String nextUrl;
      public final int rawCount;

      public DeezerPage(List<NativeAudioPlayer.NativeTrack> var1, String var2, int var3) {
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
      final Deque<NativeAudioPlayer.NativeTrack> spotifyOverflow = new ArrayDeque<>();
      final Deque<NativeAudioPlayer.NativeTrack> ytOverflow = new ArrayDeque<>();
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

      SearchSession(NativeMusicHub.SearchSession var1, long var2) {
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

      synchronized boolean addSpotifyUnique(NativeAudioPlayer.NativeTrack var1) {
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

      synchronized boolean addYtUnique(NativeAudioPlayer.NativeTrack var1) {
         if (var1 != null && this.totalCollected < 100) {
            String var2 = !var1.ytVideoId.isEmpty() ? var1.ytVideoId : var1.id;
            if (!var2.isEmpty() && !this.ytSeenVideoIds.add(var2)) {
               return false;
            }

            String var3 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT).trim();
            if (!this.spotifySeenKeys.add(var3)) {
               return false;
            }

            this.totalCollected++;
            return true;
         } else {
            return false;
         }
      }
   }

   public static final class YtBatchResult {
      public final List<NativeAudioPlayer.NativeTrack> tracks;
      public final String continuationToken;

      public YtBatchResult(List<NativeAudioPlayer.NativeTrack> var1, String var2) {
         this.tracks = var1;
         this.continuationToken = var2 == null ? "" : var2;
      }
   }
}
