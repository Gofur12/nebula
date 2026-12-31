package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.media.android.Platform;
import dev.nebulamusicmusic.media.android.YouTube;
import dev.nebulamusicmusic.media.lyscraft.YtDlp;
import dev.nebulamusicmusic.config.ConfigManager;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_156;

/** Song search and playback entry point. Search goes through yt-dlp, as in Lyscraft. */
public final class NativeMusicHub {
   private static final int PAGE = 25;
   private static final int MAX = 100;
   private static final ExecutorService EXEC = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Nebula-MusicHub");
      t.setDaemon(true);
      return t;
   });

   public enum Channel {
      PLAYLIST("Playlist YT"),
      YTMUSIC("YT Music"),
      LOCAL("Musik HP");

      public final String label;

      Channel(String label) {
         this.label = label;
      }
   }

   /** Per-tab list and search state. */
   private static final class Tab {
      final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> list = new CopyOnWriteArrayList<>();
      final AtomicLong generation = new AtomicLong();
      volatile String query = "";
      volatile String opened = ""; // name of the playlist whose songs are listed
      volatile boolean loading;
      volatile boolean loadingMore;
      volatile boolean hasMore;
      volatile boolean initialized;
   }

   private static final Tab[] TABS = {new Tab(), new Tab(), new Tab()};
   private static volatile String status = "";
   private static volatile String lastErrorMessage = "";
   private static volatile long lastErrorUntilMs;

   private NativeMusicHub() {
   }

   private static Tab tab(Channel c) {
      return TABS[c == null ? 0 : c.ordinal()];
   }

   public static boolean loading() {
      return TABS[0].loading || TABS[1].loading || TABS[2].loading;
   }

   /** Resolving now happens inside the player, which reports it through isBuffering(). */
   public static boolean isResolvingPlayback() {
      return NativeAudioPlayer.get().isBuffering();
   }

   public static String resolvingTitle() {
      NativeAudioPlayer.NativeTrack t = NativeAudioPlayer.get().activeTrack();
      return isResolvingPlayback() && t != null ? t.title : "";
   }

   public static String lastErrorMessage() {
      return System.currentTimeMillis() < lastErrorUntilMs ? lastErrorMessage : "";
   }

   private static volatile String lastFailure = "";

   /** Why the last song stopped; stays on the now-playing card until another one is started. */
   public static String lastFailure() {
      return lastFailure;
   }

   public static void reportPlaybackError(String message) {
      String m = message == null || message.isBlank() ? "Stream tidak tersedia" : message.trim();
      lastErrorMessage = m.startsWith("Gagal") ? m : "Gagal stream (" + m + ")";
      lastFailure = lastErrorMessage;
      lastErrorUntilMs = System.currentTimeMillis() + 8500L;
      status = lastErrorMessage;
   }

   public static boolean loadingMore(Channel c) {
      return tab(c).loadingMore;
   }

   public static boolean hasMore(Channel c) {
      return tab(c).hasMore;
   }

   public static String status() {
      NativeAudioPlayer player = NativeAudioPlayer.get();
      String message = player.statusMessage();
      if (player.isActive() && !message.isBlank()) {
         return message;
      }

      String error = lastErrorMessage();
      return error.isEmpty() ? status : error;
   }

   public static List<NativeAudioPlayer.NativeTrack> tracks(Channel c) {
      return tab(c).list;
   }

   public static String lastQuery(Channel c) {
      return tab(c).query;
   }

   public static void ensureInitial(Channel c, Runnable done) {
      if (!tab(c).initialized) {
         search(c, "", done);
      }
   }

   public static void search(Channel c, String text, Runnable done) {
      Tab tab = tab(c);
      String query = text == null ? "" : text.trim();
      long generation = tab.generation.incrementAndGet();
      tab.initialized = true;
      tab.query = query;
      tab.opened = "";
      tab.loading = true;
      tab.loadingMore = false;
      status = query.startsWith(PLAYLIST_URL) ? "Membuka playlist..." : query.isEmpty() ? "Memuat " + c.label + "..." : "Mencari di " + c.label + ": " + query;
      EXEC.submit(() -> {
         try {
            List<NativeAudioPlayer.NativeTrack> found = c == Channel.LOCAL ? scanLocalMusic(query) : searchOnline(c, query, PAGE);
            if (generation == tab.generation.get()) {
               tab.list.clear();
               tab.list.addAll(found);
               tab.hasMore = c != Channel.LOCAL && found.size() >= PAGE - 5;
               status = found.isEmpty() ? "Tidak ada hasil di " + c.label
                  : isPlaylist(found.get(0)) ? found.size() + " playlist, ketuk untuk membuka"
                  : "Menampilkan " + found.size() + " lagu di " + c.label;
            }
         } catch (Throwable e) {
            Nebula.LOG.warn("[Nebula] MusicHub search error: {}", e.toString());
            if (generation == tab.generation.get()) {
               status = "Gagal memuat " + c.label + ": " + e.getMessage();
            }
         } finally {
            if (generation == tab.generation.get()) {
               tab.loading = false;
            }

            if (done != null) {
               done.run();
            }
         }
      });
   }

   public static void loadMore(Channel c, Runnable done) {
      Tab tab = tab(c);
      if (c == Channel.LOCAL || tab.loading || tab.loadingMore || !tab.hasMore) {
         return;
      }

      tab.loadingMore = true;
      long generation = tab.generation.get();
      EXEC.submit(() -> {
         try {
            int want = Math.min(MAX, tab.list.size() + PAGE);
            List<NativeAudioPlayer.NativeTrack> found = searchOnline(c, tab.query, want);
            if (generation == tab.generation.get()) {
               Set<String> seen = new LinkedHashSet<>();
               tab.list.forEach(t -> seen.add(t.id));
               int before = tab.list.size();
               found.stream().filter(t -> seen.add(t.id)).forEach(tab.list::add);
               tab.hasMore = tab.list.size() > before && tab.list.size() < MAX;
               status = "Menampilkan " + tab.list.size() + " lagu di " + c.label;
            }
         } catch (Throwable e) {
            Nebula.LOG.warn("[Nebula] MusicHub loadMore error: {}", e.toString());
         } finally {
            if (generation == tab.generation.get()) {
               tab.loadingMore = false;
            }

            if (done != null) {
               done.run();
            }
         }
      });
   }

   private static final java.util.regex.Pattern PLAYLIST_LINK =
      java.util.regex.Pattern.compile("(?:youtube\\.com|youtu\\.be)/\\S*[?&]list=([\\w-]+)");

   private static final String PLAYLIST_URL = "https://music.youtube.com/playlist?list=";

   /** A search result that stands for a whole playlist instead of one song. */
   public static boolean isPlaylist(NativeAudioPlayer.NativeTrack t) {
      return t != null && t.ytVideoId.isEmpty() && t.externalUrl.startsWith(PLAYLIST_URL);
   }

   public static void openPlaylist(NativeAudioPlayer.NativeTrack t, Channel c) {
      search(c, t.externalUrl, null);
      tab(c).opened = t.title;
   }

   /** Copies the opened playlist into the user's own Playlist tab. */
   public static void saveOpenPlaylist() {
      Tab tab = tab(Channel.PLAYLIST);
      List<NativeAudioPlayer.NativeTrack> songs = new ArrayList<>(tab.list);
      if (tab.loading || songs.isEmpty() || isPlaylist(songs.get(0))) {
         status = "Buka dulu satu playlist, lalu tekan Simpan";
         return;
      }

      String name = tab.opened.isEmpty() ? "Playlist YT Music" : tab.opened;
      String query = tab.query;
      status = "Menyimpan " + name + "...";
      EXEC.submit(() -> {
         List<NativeAudioPlayer.NativeTrack> all = songs;
         try {
            List<NativeAudioPlayer.NativeTrack> full = searchOnline(Channel.PLAYLIST, query, 300);
            if (full.size() > all.size()) {
               all = full;
            }
         } catch (Throwable e) {
            Nebula.LOG.warn("[Nebula] Simpan playlist: {}", e.toString());
         }

         PlaylistManager.Playlist saved = PlaylistManager.get().createPlaylist(name);
         all.forEach(t -> PlaylistManager.get().addTrack(saved.id, t));
         status = "Disimpan di tab Playlist: " + name + " (" + all.size() + " lagu)";
      });
   }

   private static List<NativeAudioPlayer.NativeTrack> searchOnline(Channel c, String query, int count) throws IOException, InterruptedException {
      List<NativeAudioPlayer.NativeTrack> out = new ArrayList<>();
      String wanted = query.isEmpty() ? "top hits" : query;
      // link playlist (ditempel, atau dipilih dari hasil pencarian) memuat lagu di dalamnya
      java.util.regex.Matcher link = PLAYLIST_LINK.matcher(query);
      boolean isLink = link.find();
      if (c == Channel.PLAYLIST && !isLink) {
         for (YouTube.Found p : YouTube.searchPlaylists(wanted)) {
            out.add(new NativeAudioPlayer.NativeTrack(
               p.id(), c.label, p.title(), p.by(), "", 0L, "", null, p.art(), PLAYLIST_URL + p.id(), "", "", false
            ));
         }
      } else {
         for (YouTube.Song s : isLink ? YouTube.playlist(link.group(1), count) : YouTube.searchMusic(wanted, count)) {
            out.add(new NativeAudioPlayer.NativeTrack(
               s.id(), c.label, s.title(), s.artist(), s.album(), s.seconds() * 1000L, "", null, s.art(),
               "https://music.youtube.com/watch?v=" + s.id(), "", s.id(), false
            ));
         }
      }

      return out;
   }

   private static List<dev.nebulamusicmusic.media.lyscraft.Track> find(String query, int count) throws IOException, InterruptedException {
      return Platform.useJavaEngine() ? YouTube.search(query, count) : YtDlp.search(query, count);
   }

   static List<dev.nebulamusicmusic.media.lyscraft.Track> related(String videoId, String name) throws IOException, InterruptedException {
      if (videoId.isEmpty()) {
         return find(name, 15);
      }

      return Platform.useJavaEngine()
         ? YouTube.related(videoId, 30)
         : YtDlp.related(new dev.nebulamusicmusic.media.lyscraft.Track(videoId, "", "", 0), 30);
   }

   private static final String[] ALTERNATE_VERSIONS = {"cover", "karaoke", "remix", "instrumental", "live", "nightcore", "sped up", "slowed", "reverb", "8d"};

   /**
    * For saved songs that only have a name: the title and artist must really match, otherwise nothing is played.
    */
   static dev.nebulamusicmusic.media.lyscraft.Track match(NativeAudioPlayer.NativeTrack wanted) throws IOException, InterruptedException {
      String title = words(wanted.title.replaceAll("[\\(\\[].*?[\\)\\]]", " "));
      String artist = words(wanted.artist.split("(?i),|&| feat| ft\\.")[0]);
      dev.nebulamusicmusic.media.lyscraft.Track best = null;
      long bestGap = Long.MAX_VALUE;

      List<dev.nebulamusicmusic.media.lyscraft.Track> candidates = new ArrayList<>();
      try {
         for (YouTube.Song s : YouTube.searchMusic(wanted.artist + " " + wanted.title, 10)) {
            candidates.add(new dev.nebulamusicmusic.media.lyscraft.Track(s.id(), s.title(), s.artist(), s.seconds()));
         }
      } catch (IOException e) {
         Nebula.LOG.warn("[Nebula] YT Music match: {}", e.toString());
      }

      candidates.addAll(find(wanted.artist + " " + wanted.title, 10));
      for (dev.nebulamusicmusic.media.lyscraft.Track t : candidates) {
         String found = words(t.title());
         String by = words(t.title() + " " + t.channel());
         boolean sameSong = found.contains(title) && (artist.isBlank() || by.contains(artist));
         for (String alternate : ALTERNATE_VERSIONS) {
            sameSong &= !found.contains(" " + alternate + " ") || words(wanted.title).contains(" " + alternate + " ");
         }

         long gap = wanted.durationMs > 0L ? Math.abs(t.durationSec() * 1000L - wanted.durationMs) : 0L;
         if (sameSong && gap <= 15000L && gap < bestGap) {
            best = t;
            bestGap = gap;
         }
      }

      if (best == null) {
         throw new IOException("versi yang cocok tidak ketemu, cari manual lewat pencarian");
      }

      return best;
   }

   /** Lower-case words padded with spaces, so "contains" only matches whole words. */
   private static String words(String text) {
      return " " + text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
   }

   static NativeAudioPlayer.NativeTrack toNativeTrack(dev.nebulamusicmusic.media.lyscraft.Track t, String platform) {
      return new NativeAudioPlayer.NativeTrack(
         t.id(), platform, t.title(), t.artist(), "", t.durationSec() * 1000L, "", null, t.thumbUrl(), t.url(), "", t.id(), false
      );
   }

   public static void play(NativeAudioPlayer.NativeTrack track, Channel c) {
      if (isPlaylist(track)) {
         openPlaylist(track, c);
         return;
      }

      if (track != null) {
         lastErrorMessage = "";
         lastFailure = "";
         lastErrorUntilMs = 0L;
         NativeAudioPlayer.get().playTrack(track, new ArrayList<>(tracks(c)));
         MediaManager.get().resync();
      }
   }

   public static void openInExternalApp(NativeAudioPlayer.NativeTrack track) {
      if (track == null) {
         return;
      }

      String uri;
      if (!track.spotifyUri.isEmpty()) {
         uri = track.spotifyUri;
      } else if (!track.externalUrl.isEmpty()) {
         uri = track.externalUrl;
      } else {
         uri = "https://music.youtube.com/search?q=" + URLEncoder.encode((track.artist + " " + track.title).trim(), StandardCharsets.UTF_8);
      }

      try {
         class_156.method_668().method_670(uri);
      } catch (Throwable ignored) {
      }

      sendMacroCommand("open_uri", uri);
   }

   public static void sendMacroCommand(String action, String value) {
      Thread t = new Thread(() -> {
         try {
            String url = "http://127.0.0.1:8766/cmd?action=" + URLEncoder.encode(action == null ? "" : action, StandardCharsets.UTF_8)
               + "&q=" + URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
            HttpURLConnection c = (HttpURLConnection)URI.create(url).toURL().openConnection();
            c.setConnectTimeout(450);
            c.setReadTimeout(700);
            c.getResponseCode();
            c.disconnect();
         } catch (Throwable ignored) {
         }
      }, "Nebula-MacroCmd");
      t.setDaemon(true);
      t.start();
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

   /** Request lagu dari live chat: pakai video yang sama untuk audio dan cover. */
   public static dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack resolveBestTrackForRequest(String query, String provider) {
      if (query == null || query.isBlank()) {
         return null;
      }

      String videoId = dev.nebulamusicmusic.streambridge.request.StreamRequestRules.extractYoutubeVideoIdFromQuery(query.trim());
      try {
         java.util.List<dev.nebulamusicmusic.media.lyscraft.Track> found = find(videoId.isEmpty() ? query.trim() : videoId, videoId.isEmpty() ? 1 : 5);
         if (!videoId.isEmpty()) {
            // link YouTube: hanya terima video yang ID-nya persis sama
            found = found.stream().filter(track -> videoId.equals(track.id())).toList();
         }
         if (found.isEmpty()) {
            return null;
         }

         dev.nebulamusicmusic.media.lyscraft.Track hit = found.get(0);
         long durationMs = hit.durationSec() * 1000L;
         return new dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack(
            hit.id(), "YOUTUBE", hit.title(), hit.channel(), "", durationMs, "", null, hit.thumbUrl(), "https://www.youtube.com/watch?v=" + hit.id(), "", hit.id(), false, null
         );
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         return null;
      } catch (java.io.IOException error) {
         dev.nebulamusicmusic.Nebula.LOG.warn("Request lagu gagal: {}", error.toString());
         return null;
      }
   }


   public static dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack resolveBestTrackForRequest(String query, String provider, String user, String source) {
      return resolveBestTrackForRequest(query, provider);
   }

   private static final java.util.concurrent.ExecutorService REQUEST_EXEC =
      java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
         Thread thread = new Thread(task, "Nebula-StreamRequest");
         thread.setDaemon(true);
         return thread;
      });

   /** Non-blocking form of resolveBestTrackForRequest for the native stream runtime. */
   public static java.util.concurrent.CompletableFuture<dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack> resolveRequestTrackAsync(String query, String provider) {
      return java.util.concurrent.CompletableFuture.supplyAsync(() -> resolveBestTrackForRequest(query, provider), REQUEST_EXEC);
   }

   public static void playRequestTrack(dev.nebulamusicmusic.media.NativeAudioPlayer.NativeTrack track) {
      dev.nebulamusicmusic.media.NativeAudioPlayer.get().playTrack(track, java.util.List.of(track));
   }

}
