package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.lyrics.LyricsFetcher;
import com.google.gson.Gson;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MediaManager {
   private static final MediaManager INSTANCE = new MediaManager();
   private final SmtcBackend smtc = new SmtcBackend();
   private final ConcurrentLinkedQueue<Runnable> commands = new ConcurrentLinkedQueue<>();
   private final ConcurrentLinkedQueue<MediaManager.Event> events = new ConcurrentLinkedQueue<>();
   private final ExecutorService lyricsPool = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-Lyrics");
      var1.setDaemon(true);
      return var1;
   });
   private volatile Track track;
   private volatile Lyrics lyrics;
   private volatile MediaManager.LyricsState lyricsState = MediaManager.LyricsState.NONE;
   private volatile String statusKey = "lyricszymu.status.searching";
   private volatile boolean running;
   private volatile long songSeq;
   private Thread thread;
   private String lastKey = "";
   private boolean lastPlaying;
   private long missingSince = -1L;
   private long pausedUpdatedFt = -2L;
   private long lastOffset = Long.MIN_VALUE;
   private long lastPollNs = -1L;
   private int stable;
   private volatile byte[] cover;
   private volatile long coverSeq = -1L;
   private volatile int repeat;
   private volatile long repeatHold;
   private int lastReportedRepeat = -1;
   private volatile boolean pollSoon;
   private volatile boolean forceSync;
   private volatile boolean playbackStarted;
   private volatile long lastReportedPos = -1L;
   private volatile long externalZeroSinceMs = -1L;
   private volatile long lastSyncedPositionMs = 0L;
   private volatile long lastSyncTimestampMs = 0L;
   private volatile boolean isAudioPlaying = false;
   private long lastApiAt;
   private final long[] apiOffs = new long[5];
   private int apiN;
   private static final Gson GSON = new Gson();

   public static MediaManager get() {
      return INSTANCE;
   }

   private MediaManager() {
   }

   public void start() {
      if (!this.running) {
         this.running = true;
         this.thread = new Thread(this::loop, "LyricsZymu-Media");
         this.thread.setDaemon(true);
         this.thread.start();
      }
   }

   public void stop() {
      this.running = false;
      if (this.thread != null) {
         this.thread.interrupt();
      }

      this.lyricsPool.shutdownNow();
   }

   public Track track() {
      return this.track;
   }

   public Lyrics lyrics() {
      return this.lyrics;
   }

   public MediaManager.LyricsState lyricsState() {
      return this.lyricsState;
   }

   public String statusKey() {
      return this.statusKey;
   }

   public long songSeq() {
      return this.songSeq;
   }

   public byte[] cover() {
      return this.cover;
   }

   public long coverSeq() {
      return this.coverSeq;
   }

   public boolean isPlaying() {
      Track var1 = this.track;
      return var1 != null && var1.playing;
   }

   public boolean hasPlaybackStarted() {
      return this.playbackStarted;
   }

   public boolean isPlaybackReady() {
      Track var1 = this.track;
      if (var1 == null) {
         return false;
      }

      NativeAudioPlayer var2 = NativeAudioPlayer.get();
      return var2.isActive() ? var2.isAudioStarted() && !var2.isBuffering() && var1.playing && this.playbackStarted : var1.playing && this.playbackStarted;
   }

   public boolean isBuffering() {
      NativeAudioPlayer var1 = NativeAudioPlayer.get();
      if (var1.isActive()) {
         return var1.isBuffering() || var1.isPlaying() && !var1.isAudioStarted();
      } else if (!SpotifyWeb.busy() && !NativeMusicHub.loading()) {
         Track var2 = this.track;
         return var2 != null && var2.playing && !this.playbackStarted;
      } else {
         return true;
      }
   }

   public String connectingSource() {
      NativeAudioPlayer var1 = NativeAudioPlayer.get();
      if (var1.isActive() && var1.activeTrack() != null) {
         String var4 = var1.activeTrack().platform;
         return var4 != null && !var4.isEmpty() ? var4 : "Spotify";
      }

      Track var2 = this.track;
      if (var2 != null && var2.sourceApp != null && !var2.sourceApp.isEmpty()) {
         return "Browser".equals(var2.sourceApp) ? "YouTube" : var2.sourceApp;
      }

      if (SpotifyWeb.busy()) {
         return "Spotify";
      }

      LZConfig var3 = ConfigManager.get();
      return var3 != null && var3.source == LZConfig.Source.YOUTUBE ? "YT Music" : "Spotify";
   }

   private void updateSyncAnchor(long var1, boolean var3) {
      this.lastSyncedPositionMs = Math.max(0L, var1);
      this.isAudioPlaying = var3;
      this.lastSyncTimestampMs = var3 ? System.currentTimeMillis() : 0L;
   }

   private long interpolatedPositionMs(Track var1) {
      long var2 = this.lastSyncedPositionMs;
      NativeAudioPlayer var4 = NativeAudioPlayer.get();
      boolean var5 = this.isAudioPlaying && var1 != null && var1.playing && this.lastSyncTimestampMs > 0L;
      if (var4.isActive() && (var4.isBuffering() || !var4.isPlaying() || !var4.isAudioStarted())) {
         var5 = false;
      }

      if (var5) {
         long var6 = System.currentTimeMillis() - this.lastSyncTimestampMs;
         if (var6 > 0L) {
            var2 += var6;
         }
      }

      if (var1 != null && var1.durationMs > 0L) {
         var2 = Math.min(var2, var1.durationMs);
      }

      return Math.max(0L, var2);
   }

   public long positionRaw() {
      Track var1 = this.track;
      if (var1 == null) {
         return -1L;
      } else {
         return !this.playbackStarted ? 0L : this.interpolatedPositionMs(var1);
      }
   }

   public long position() {
      Track var1 = this.track;
      if (var1 == null) {
         return -1L;
      }

      if (!this.playbackStarted) {
         return 0L;
      }

      long var2 = this.interpolatedPositionMs(var1);
      LZConfig var4 = ConfigManager.get();
      Integer var5 = var4.songOffsets == null ? null : var4.songOffsets.get(var1.key());
      return Math.max(0L, var2 + var4.syncOffsetMs + var4.lyricOffsetMs + (var5 == null ? 0 : var5));
   }

   public MediaManager.Event pollEvent() {
      return this.events.poll();
   }

   private boolean useSpotifyRemoteControls() {
      Track current = this.track;
      return current != null
         && "Spotify".equalsIgnoreCase(current.sourceApp)
         && !NativeAudioPlayer.get().isActive()
         && SpotifyWeb.connected();
   }

   public void playPause() {
      this.commands.add(() -> {
         if (this.useSpotifyRemoteControls()) {
            SpotifyWeb.command("PUT", this.track != null && this.track.playing ? "pause" : "play");
         } else {
            this.backend().playPause();
         }
         this.pollSoon = true;
      });
   }

   public void next() {
      this.commands.add(() -> {
         if (this.useSpotifyRemoteControls()) {
            SpotifyWeb.command("POST", "next");
         } else {
            this.backend().next();
         }
         this.pollSoon = true;
      });
   }

   public void previous() {
      this.commands.add(() -> {
         if (this.useSpotifyRemoteControls()) {
            SpotifyWeb.command("POST", "previous");
         } else {
            this.backend().previous();
         }
         this.pollSoon = true;
      });
   }

   public int repeat() {
      return this.repeat;
   }

   public void cycleRepeat() {
      int var1 = this.repeat == 0 ? 2 : (this.repeat == 2 ? 1 : 0);
      this.repeat = var1;
      this.repeatHold = System.currentTimeMillis() + 4000L;
      this.commands.add(() -> {
         if (this.useSpotifyRemoteControls()) {
            SpotifyWeb.setRepeat(var1);
         } else {
            this.backend().setRepeat(var1);
         }
         this.pollSoon = true;
      });
   }

   public void seek(long var1) {
      this.commands.add(() -> {
         if (this.useSpotifyRemoteControls()) {
            long target = Math.max(0L, var1);
            Track current = this.track;
            if (current != null && current.durationMs > 0L) {
               target = Math.min(target, current.durationMs);
            }
            SpotifyWeb.command("PUT", "seek?position_ms=" + target);
         } else {
            this.backend().seek(var1);
         }
         Track var3 = this.track;
         if (var3 != null) {
            this.track = new Track(var3.title, var3.artist, var3.album, var3.durationMs, var1, var3.playing, var3.sourceApp, var1);
         }

         boolean var4 = NativeAudioPlayer.get().isActive();
         this.playbackStarted = var4 ? false : var1 > 0L;
         this.lastReportedPos = var1;
         this.externalZeroSinceMs = -1L;
         this.updateSyncAnchor(this.playbackStarted ? var1 : 0L, !var4 && this.playbackStarted && var3 != null && var3.playing);
         this.pollSoon = true;
      });
   }

   public void reconnect() {
      this.commands.add(() -> {
         this.smtc.close();
         this.lastKey = "";
         this.track = null;
         this.lyrics = null;
         this.lyricsState = MediaManager.LyricsState.NONE;
         this.playbackStarted = false;
         this.lastReportedPos = -1L;
         this.externalZeroSinceMs = -1L;
         this.updateSyncAnchor(0L, false);
      });
   }

   public void refetch() {
      Track var1 = this.track;
      if (var1 != null) {
         try {
            Files.deleteIfExists(cacheFile(var1));
         } catch (Exception var3) {
         }

         this.fetchLyrics(var1, this.songSeq);
      }
   }

   public void resync() {
      this.forceSync = true;
      this.pollSoon = true;
   }

   private MediaBackend backend() {
      return this.smtc;
   }

   private void loop() {
      while (this.running) {
         long var1 = System.currentTimeMillis();

         try {
            Runnable var3;
            while ((var3 = this.commands.poll()) != null) {
               try {
                  var3.run();
               } catch (Throwable var10) {
                  LyricsZymu.LOG.debug("media command failed", var10);
               }
            }

            if (!ConfigManager.get().enabled) {
               try {
                  Thread.sleep(500L);
                  continue;
               } catch (InterruptedException var9) {
                  if (this.running) {
                     continue;
                  }

                  return;
               }
            }

            this.tick();
         } catch (Throwable var11) {
            LyricsZymu.LOG.debug("media poll failed", var11);
         }

         long var12 = 50L;
         if (this.pollSoon) {
            this.pollSoon = false;
            var12 = 25L;
         }

         long var5;
         if ((var5 = var12 - (System.currentTimeMillis() - var1)) > 0L) {
            try {
               Thread.sleep(var5);
            } catch (InterruptedException var8) {
               if (!this.running) {
                  return;
               }
            }
         }
      }

      this.cover = null;
      this.lyrics = null;
      this.smtc.close();
   }

   private void tick() throws Exception {
      LZConfig var1 = ConfigManager.get();
      Track var2 = null;
      if (var1.enabled) {
         MediaBackend var3 = this.backend();
         var2 = var3.poll(var1.source);
         int var4 = var3.repeatMode();
         if (var4 >= 0 && var4 <= 2 && var4 != this.lastReportedRepeat) {
            if (System.currentTimeMillis() > this.repeatHold || this.lastReportedRepeat < 0) {
               this.repeat = var4;
            }

            this.lastReportedRepeat = var4;
         }

         if (this.repeat < 0) {
            this.repeat = 0;
         }

         this.statusKey = var3.statusKey();
      }

      if (var2 != null && !var2.isEmpty()) {
         this.missingSince = -1L;
         String var21 = var2.key();
         if (!var21.equals(this.lastKey)) {
            this.lastKey = var21;
            this.lastPlaying = var2.playing;
            this.pausedUpdatedFt = var2.playing ? -2L : var2.updatedFt;
            this.stable = 0;
            this.lastOffset = Long.MIN_VALUE;
            this.apiN = 0;
            long var22 = var2.rawPositionMs >= 0L ? var2.rawPositionMs : var2.positionMs;
            NativeAudioPlayer var6 = NativeAudioPlayer.get();
            boolean var7 = var6.isActive();
            this.playbackStarted = var7 ? var6.isAudioStarted() && !var6.isBuffering() && var2.playing : var22 > 0L;
            this.lastReportedPos = var22;
            this.externalZeroSinceMs = !this.playbackStarted && var2.playing && !var7 ? System.currentTimeMillis() : -1L;
            long var8 = this.externalZeroSinceMs;
            if (!this.playbackStarted && !var7) {
               var2 = Track.at(var2, 0L);
            }

            this.track = var2;
            boolean var10 = var7 ? var6.isBuffering() || !var6.isAudioStarted() : !this.playbackStarted;
            this.updateSyncAnchor(this.playbackStarted ? var2.positionMs : 0L, var2.playing && this.playbackStarted && !var10);
            long var11 = ++this.songSeq;
            this.lyrics = null;
            this.events.add(new MediaManager.Event(MediaManager.EventType.SONG, var2, System.nanoTime()));
            this.cover = null;
            this.coverSeq = -1L;
            this.commands.add(() -> {
               byte[] var3x = null;

               try {
                  var3x = this.backend().cover();
               } catch (Throwable var5x) {
               }

               if (var11 == this.songSeq && var3x != null && var3x.length >= 64) {
                  this.cover = var3x;
                  this.coverSeq = var11;
               }
            });
            this.fetchLyrics(var2, var11);
         } else {
            Track var23 = this.track;
            NativeAudioPlayer var5 = NativeAudioPlayer.get();
            boolean var24 = var5.isActive();
            boolean var25 = var2.updatedFt > 0L && var2.updatedFt != this.pausedUpdatedFt;
            long var26 = System.nanoTime();
            if (!var24) {
               if (var23 != null && var2.playing) {
                  if (var23.playing) {
                     long var27 = var23.positionNow();
                     long var12 = var2.positionMs - var27;
                     long var14 = this.lastPollNs > 0L ? (var26 - this.lastPollNs) / 1000000L : 250L;
                     this.stable = this.lastOffset != Long.MIN_VALUE && Math.abs(var12 - this.lastOffset) <= 60L + var14 / 5L ? this.stable + 1 : 0;
                     this.lastOffset = var12;
                     long var16 = Math.abs(var12);
                     boolean var18 = var23.rawPositionMs >= 0L
                        && var2.rawPositionMs >= 0L
                        && Math.abs(var2.rawPositionMs - var23.rawPositionMs) > 400L
                        && var2.updatedFt != var23.updatedFt;
                     boolean var19 = var1.source == LZConfig.Source.SPOTIFY && SpotifyWeb.positionFor(var2) >= 0L;
                     boolean var20 = var18 && this.stable >= 1 || var25 && this.stable >= 2 && !var19;
                     if (var20 && var16 > (this.forceSync ? 120 : 250)) {
                        LyricsZymu.LOG
                           .debug(
                              "[LyricsZymu sync] re-sync {} ms (ours {} -> windows {}), fresh={}, seek={}, stable={}",
                              new Object[]{var12, var27, var2.positionMs, var25, var18, this.stable}
                           );
                        var2 = Track.at(var2, var2.positionMs);
                        this.lastOffset = 0L;
                     } else {
                        var2 = var23.keepClock(var2);
                     }
                  } else {
                     this.stable = 0;
                     this.lastOffset = Long.MIN_VALUE;
                     if (!var25 && var2.rawPositionMs >= 0L) {
                        long var28 = Math.abs(var2.rawPositionMs - var23.positionMs) < 3000L ? var23.positionMs : var2.rawPositionMs;
                        var2 = Track.at(var2, var28);
                     }
                  }
               }

               if (var1.source == LZConfig.Source.SPOTIFY && var2.playing) {
                  SpotifyWeb.start();
                  long var29 = SpotifyWeb.sampleAt();
                  long var35 = SpotifyWeb.positionFor(var2);
                  if (var35 >= 0L && var29 != this.lastApiAt) {
                     this.lastApiAt = var29;
                     long var38 = var35 - var2.positionNow();
                     this.apiOffs[this.apiN++ % this.apiOffs.length] = var38;
                     int var40 = Math.min(this.apiN, this.apiOffs.length);
                     long[] var17 = Arrays.copyOf(this.apiOffs, var40);
                     Arrays.sort(var17);
                     long var41 = var17[var40 / 2];
                     boolean var42 = Math.abs(var38) > 1500L;
                     if (var42 || var40 >= 3 && Math.abs(var41) > 90L) {
                        LyricsZymu.LOG.debug("[LyricsZymu sync] spotify re-sync {} ms", var42 ? var38 : var41);
                        var2 = Track.at(var2, var2.positionNow() + (var42 ? var38 : var41));
                        this.apiN = 0;
                     }
                  }
               } else {
                  this.apiN = 0;
               }
            }

            this.lastPollNs = var26;
            boolean var30 = this.forceSync;
            this.forceSync = false;
            if (var24) {
               if (this.cover == null) {
                  byte[] var32 = var5.coverBytes();
                  if (var32 != null && var32.length >= 64) {
                     this.cover = var32;
                     this.coverSeq = this.songSeq;
                  }
               }

               this.playbackStarted = var5.isAudioStarted() && !var5.isBuffering() && (var5.currentPositionMs() > 0L || var5.isPlaying());
               this.externalZeroSinceMs = -1L;
               long var33 = this.playbackStarted ? var5.currentPositionMs() : 0L;
               boolean var13 = var2.playing && this.playbackStarted && var5.isAudioStarted() && !var5.isBuffering();
               long var39 = this.interpolatedPositionMs(var2);
               if (!var13 || !this.isAudioPlaying || var30 || Math.abs(var33 - var39) > 25L) {
                  this.updateSyncAnchor(var33, var13);
               }

               var2 = Track.at(var2, var33);
            } else {
               long var31 = var2.rawPositionMs >= 0L ? var2.rawPositionMs : var2.positionMs;
               if (!this.playbackStarted) {
                  if (var31 <= 0L && (this.lastReportedPos < 0L || var31 <= this.lastReportedPos)) {
                     if (var2.playing) {
                        if (this.externalZeroSinceMs < 0L) {
                           this.externalZeroSinceMs = System.currentTimeMillis();
                        }

                        if (System.currentTimeMillis() - this.externalZeroSinceMs >= 1200L && !SpotifyWeb.busy() && !NativeMusicHub.loading()) {
                           this.playbackStarted = true;
                        }
                     } else {
                        this.externalZeroSinceMs = -1L;
                     }
                  } else {
                     this.playbackStarted = true;
                     this.externalZeroSinceMs = -1L;
                  }
               }

               this.lastReportedPos = var31;
               if (!this.playbackStarted) {
                  var2 = Track.at(var2, 0L);
               }
            }

            if (!var2.playing) {
               this.pausedUpdatedFt = var2.updatedFt;
            }

            this.track = var2;
            if (!var5.isActive()) {
               boolean var34 = !this.playbackStarted || SpotifyWeb.busy() || NativeMusicHub.loading();
               boolean var36 = var2.playing && this.playbackStarted && !var34;
               long var37 = this.playbackStarted ? var2.positionNow() : 0L;
               this.updateSyncAnchor(var37, var36);
            }

            if (var23 != null && var2.playing != this.lastPlaying) {
               this.events.add(new MediaManager.Event(var2.playing ? MediaManager.EventType.RESUME : MediaManager.EventType.PAUSE, var2, System.nanoTime()));
            }

            this.lastPlaying = var2.playing;
         }
      } else if (this.track != null) {
         if (this.missingSince < 0L) {
            this.missingSince = System.currentTimeMillis();
         }

         if (System.currentTimeMillis() - this.missingSince > 2500L) {
            this.events.add(new MediaManager.Event(MediaManager.EventType.STOP, this.track, System.nanoTime()));
            this.track = null;
            this.lastKey = "";
            this.cover = null;
            this.lyrics = null;
            this.playbackStarted = false;
            this.lastReportedPos = -1L;
            this.externalZeroSinceMs = -1L;
            this.updateSyncAnchor(0L, false);
         }
      }
   }

   private void fetchLyrics(Track var1, long var2) {
      this.lyricsState = MediaManager.LyricsState.SEARCHING;
      this.lyricsPool.submit(() -> {
         NativeAudioPlayer var4 = NativeAudioPlayer.get();
         long var5 = System.currentTimeMillis() + 4500L;

         while (var4.isActive() && var4.isResolvingAudio() && System.currentTimeMillis() < var5) {
            if (var2 != this.songSeq) {
               return;
            }

            try {
               Thread.sleep(50L);
            } catch (InterruptedException var18) {
               return;
            }
         }

         if (var2 == this.songSeq) {
            Track var7 = var1;
            String var8 = "";
            if (var4.isActive() && var4.activeTrack() != null) {
               NativeAudioPlayer.NativeTrack var9 = var4.activeTrack();
               var8 = var9.id;
               long var10 = var9.durationMs > 0L ? var9.durationMs : var4.estimatedTotalMs();
               if (var10 > 0L && var10 != var1.durationMs) {
                  var7 = new Track(var1.title, var1.artist, var1.album, var10, var1.positionMs, var1.playing, var1.sourceApp, var1.rawPositionMs);
               }
            }

            Lyrics var19 = LyricsFetcher.getPairedLyrics(var8, var7.artist, var7.title, var7.durationMs);
            if (var19 != null && var19.synced) {
               writeCache(var7, var19);
               if (var2 == this.songSeq) {
                  this.lyrics = var19;
                  this.lyricsState = MediaManager.LyricsState.FOUND;
               }
            } else {
               Lyrics var20 = readCache(var7);

               for (int var11 = 1; var20 == null || !var20.synced; var11++) {
                  if (var2 != this.songSeq) {
                     return;
                  }

                  Lyrics var12 = null;

                  try {
                     var12 = LyricsFetcher.fetchUnified(var8, var7.artist, var7.title, var7.album, var7.durationMs);
                  } catch (Throwable var17) {
                  }

                  if (var12 != null) {
                     if (var20 == null || var12.synced) {
                        var20 = var12;
                     }

                     writeCache(var7, var12);
                  }

                  if (var20 != null && var20.synced || var11 >= 5) {
                     break;
                  }

                  long var13 = System.currentTimeMillis() + 1500L * var11;

                  while (System.currentTimeMillis() < var13) {
                     if (var2 != this.songSeq) {
                        return;
                     }

                     try {
                        Thread.sleep(100L);
                     } catch (InterruptedException var16) {
                        return;
                     }
                  }
               }

               if (var2 == this.songSeq) {
                  if (var20 != null && !var20.synced) {
                     var20 = null;
                  }

                  this.lyrics = var20;
                  this.lyricsState = var20 == null ? MediaManager.LyricsState.NOT_FOUND : MediaManager.LyricsState.FOUND;
               }
            }
         }
      });
   }

   private static Path cacheFile(Track var0) throws Exception {
      Path var1 = ConfigManager.dir().resolve("cache");
      Files.createDirectories(var1);
      byte[] var2 = MessageDigest.getInstance("SHA-1").digest((var0.key() + "|v8").getBytes(StandardCharsets.UTF_8));
      return var1.resolve(HexFormat.of().formatHex(var2, 0, 10) + ".json");
   }

   private static Lyrics readCache(Track var0) {
      try {
         Path var1 = cacheFile(var0);
         if (!Files.exists(var1)) {
            return null;
         }

         MediaManager.CacheEntry var2 = (MediaManager.CacheEntry)GSON.fromJson(Files.readString(var1, StandardCharsets.UTF_8), MediaManager.CacheEntry.class);
         if (var2 != null && !var2.texts.isEmpty()) {
            if (var0.durationMs > 0L && var2.duration > 0L && Math.abs(var0.durationMs - var2.duration) > 2500L) {
               return null;
            }

            ArrayList var3 = new ArrayList();

            for (int var4 = 0; var4 < var2.texts.size(); var4++) {
               var3.add(new long[]{var2.starts.get(var4), var2.ends.get(var4)});
            }

            ArrayList var9 = null;
            if (var2.words != null && var2.words.size() == var2.texts.size()) {
               var9 = new ArrayList();

               for (int var5 = 0; var5 < var2.words.size(); var5++) {
                  ArrayList var6 = new ArrayList();

                  for (int var7 = 0; var7 < var2.words.get(var5).size(); var7++) {
                     var6.add(Lyrics.Word.of(var2.words.get(var5).get(var7), var2.wordStarts.get(var5).get(var7), var2.wordEnds.get(var5).get(var7)));
                  }

                  var9.add(var6);
               }
            }

            return new Lyrics(var3, var2.texts, var2.synced, var2.source, var2.duration, var9);
         } else {
            return null;
         }
      } catch (Exception var8) {
         return null;
      }
   }

   private static void writeCache(Track var0, Lyrics var1) {
      try {
         MediaManager.CacheEntry var2 = new MediaManager.CacheEntry();
         var2.synced = var1.synced;
         var2.source = var1.source;
         var2.duration = var0.durationMs;
         if (var1.wordSynced) {
            var2.words = new ArrayList<>();
            var2.wordStarts = new ArrayList<>();
            var2.wordEnds = new ArrayList<>();
         }

         for (Lyrics.Line var4 : var1.lines) {
            var2.starts.add(var4.start);
            var2.ends.add(var4.end);
            var2.texts.add(var4.text);
            if (var1.wordSynced) {
               ArrayList var5 = new ArrayList();
               ArrayList var6 = new ArrayList();
               ArrayList var7 = new ArrayList();

               for (Lyrics.Word var9 : var4.words) {
                  var5.add(var9.text);
                  var6.add(var9.start);
                  var7.add(var9.end);
               }

               var2.words.add(var5);
               var2.wordStarts.add(var6);
               var2.wordEnds.add(var7);
            }
         }

         Files.writeString(cacheFile(var0), GSON.toJson(var2), StandardCharsets.UTF_8);
      } catch (Exception var10) {
      }
   }

   private static final class CacheEntry {
      boolean synced;
      String source;
      long duration;
      List<Long> starts = new ArrayList<>();
      List<Long> ends = new ArrayList<>();
      List<String> texts = new ArrayList<>();
      List<List<String>> words;
      List<List<Long>> wordStarts;
      List<List<Long>> wordEnds;
   }

   public record Event(MediaManager.EventType type, Track track, long atNanos) {
   }

   public enum EventType {
      SONG,
      PAUSE,
      RESUME,
      STOP;
   }

   public enum LyricsState {
      NONE,
      SEARCHING,
      FOUND,
      NOT_FOUND;
   }
}
