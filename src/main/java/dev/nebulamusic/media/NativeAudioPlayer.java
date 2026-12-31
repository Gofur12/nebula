package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.media.android.AudioOut;
import dev.nebulamusicmusic.media.android.Decoder;
import dev.nebulamusicmusic.media.android.Platform;
import dev.nebulamusicmusic.media.android.YouTube;
import dev.nebulamusicmusic.media.lyscraft.Settings;
import dev.nebulamusicmusic.media.lyscraft.YtDlp;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Nebula's player API on top of the Lyscraft 3.2.1 engine by Dittefly (MIT License):
 * yt-dlp piped into ffmpeg, raw PCM played through javax.sound.
 */
public final class NativeAudioPlayer {
   private static final NativeAudioPlayer INSTANCE = new NativeAudioPlayer();
   private static final Pattern YT_ID = Pattern.compile("(?:[?&]v=|youtu\\.be/)([A-Za-z0-9_-]{11})");
   private static final ExecutorService COVER_EXEC = daemon("Nebula-NativeCover");
   private static final ExecutorService AUTOPLAY_EXEC = daemon("Nebula-Autoplay");

   private final Object lock = new Object();
   private final CopyOnWriteArrayList<NativeTrack> queue = new CopyOnWriteArrayList<>();
   private final Random rng = new Random();
   private final ArrayDeque<String> recent = new ArrayDeque<>();
   private final AtomicLong trackGenerationId = new AtomicLong();
   private final AtomicLong lastManualSkipMs = new AtomicLong();
   private volatile Session session;
   private volatile NativeTrack activeTrack;
   private volatile int queueIndex = -1;
   private volatile boolean paused;
   private volatile boolean muted;
   private volatile float volume = 0.85F;
   private volatile int repeatMode;
   private volatile boolean shuffle;
   private volatile String statusMessage = "";
   private volatile String activePlaylistId = "";
   private volatile byte[] activeCover;
   private volatile long actualDurationMs;
   private int errorStreak;
   private volatile long completedGeneration = -1L;

   private NativeAudioPlayer() {
   }

   private static ExecutorService daemon(String name) {
      return Executors.newSingleThreadExecutor(r -> {
         Thread t = new Thread(r, name);
         t.setDaemon(true);
         return t;
      });
   }

   public static NativeAudioPlayer get() {
      return INSTANCE;
   }

   // ---------------------------------------------------------------- state

   public boolean isActive() {
      return this.activeTrack != null;
   }

   public boolean isPlaying() {
      return this.isActive() && !this.paused && this.isAudioStarted();
   }

   public boolean isBuffering() {
      return this.isActive() && !this.isAudioStarted();
   }

   public boolean isAudioStarted() {
      Session s = this.session;
      return this.isActive() && s != null && s.started;
   }

   public boolean isResolvingAudio() {
      return this.isBuffering();
   }

   public long estimatedTotalMs() {
      NativeTrack t = this.activeTrack;
      return t == null ? 0L : t.durationMs;
   }

   public long actualDurationMs() {
      return this.actualDurationMs;
   }

   public float liveAmplitude() {
      Session s = this.session;
      return s != null && this.isPlaying() ? s.level(s.amp) : 0.0F;
   }

   public float liveBass() {
      Session s = this.session;
      return s != null && this.isPlaying() ? s.level(s.bass) : 0.0F;
   }

   public long currentGenerationId() {
      return this.trackGenerationId.get();
   }

   /** Last generation that played to its natural end, or -1. */
   public long completedGeneration() {
      return this.completedGeneration;
   }

   /** Stops only while the caller still owns the current playback generation. */
   public boolean stopIfGeneration(long generation) {
      synchronized (this.lock) {
         if (generation <= 0L || !this.isActive() || this.trackGenerationId.get() != generation) {
            return false;
         }

         this.stop();
         return true;
      }
   }

   public NativeTrack activeTrack() {
      return this.activeTrack;
   }

   public List<NativeTrack> queue() {
      return Collections.unmodifiableList(new ArrayList<>(this.queue));
   }

   public int queueIndex() {
      return this.queueIndex;
   }

   public String activePlaylistId() {
      return this.activePlaylistId;
   }

   public float volume() {
      return this.volume;
   }

   public boolean muted() {
      return this.muted;
   }

   public int repeatMode() {
      return this.repeatMode;
   }

   public boolean shuffle() {
      return this.shuffle;
   }

   public String statusMessage() {
      Session s = this.session;
      if (s != null && !s.started && this.isActive()) {
         String notice = YtDlp.notice();
         return notice.isEmpty() ? this.statusMessage : notice;
      }

      return this.statusMessage;
   }

   public void setStatusMessage(String message) {
      this.statusMessage = message == null ? "" : message;
   }

   public byte[] coverBytes() {
      return this.activeCover;
   }

   public long currentPositionMs() {
      Session s = this.session;
      if (s == null || !this.isActive()) {
         return 0L;
      }

      long position = s.positionMs();
      long total = this.estimatedTotalMs();
      return total > 0L ? Math.min(total, position) : position;
   }

   public long lyricPositionMs() {
      return this.currentPositionMs();
   }

   public dev.nebulamusicmusic.media.Track toModTrack() {
      NativeTrack t = this.activeTrack;
      if (t == null) {
         return null;
      }

      long position = this.currentPositionMs();
      return new dev.nebulamusicmusic.media.Track(t.title, t.artist, t.album, t.durationMs, position, this.isPlaying(), t.platform, position, -1L, System.nanoTime(), t.genre);
   }

   // ---------------------------------------------------------------- controls

   public void setVolume(float value) {
      this.volume = Math.max(0.0F, Math.min(1.0F, value));
      if (this.volume > 0.001F) {
         this.muted = false;
      }
   }

   public void toggleMute() {
      this.muted = !this.muted;
   }

   public void setRepeatMode(int mode) {
      this.repeatMode = Math.max(0, Math.min(2, mode));
   }

   public void cycleRepeatMode() {
      this.repeatMode = this.repeatMode == 0 ? 2 : (this.repeatMode == 2 ? 1 : 0);
   }

   public void toggleShuffle() {
      this.shuffle = !this.shuffle;
   }

   public void enqueue(NativeTrack track) {
      if (track == null) {
         return;
      }

      synchronized (this.lock) {
         this.queue.add(track);
         this.statusMessage = "+ Antrean: " + track.title;
         if (!this.isActive()) {
            this.queueIndex = this.queue.size() - 1;
            this.start(track, 0L);
         }
      }
   }

   public void playTrack(NativeTrack track, List<NativeTrack> list) {
      if (track != null) {
         synchronized (this.lock) {
            this.putInQueue(track, list);
            this.start(track, 0L);
         }
      }
   }

   private void putInQueue(NativeTrack track, List<NativeTrack> list) {
      this.activePlaylistId = "";
      if (list != null && !list.isEmpty()) {
         this.queue.clear();
         this.queue.addAll(list);
      }

      for (int i = 0; i < this.queue.size(); i++) {
         if (this.queue.get(i).key().equals(track.key())) {
            this.queueIndex = i;
            return;
         }
      }

      int at = list != null && !list.isEmpty() ? 0 : Math.max(0, Math.min(this.queue.size(), this.queueIndex + 1));
      this.queue.add(at, track);
      this.queueIndex = at;
   }

   public void playPlaylist(String id, List<NativeTrack> list, int index) {
      if (list != null && !list.isEmpty()) {
         synchronized (this.lock) {
            this.queue.clear();
            this.queue.addAll(list);
            this.queueIndex = Math.max(0, Math.min(this.queue.size() - 1, index));
            this.activePlaylistId = id == null ? "" : id;
            this.start(this.queue.get(this.queueIndex), 0L);
         }
      }
   }

   public void playQueueIndex(int index) {
      synchronized (this.lock) {
         if (index >= 0 && index < this.queue.size()) {
            this.queueIndex = index;
            this.start(this.queue.get(index), 0L);
         }
      }
   }

   public void removeQueueIndex(int index) {
      synchronized (this.lock) {
         if (index < 0 || index >= this.queue.size()) {
            return;
         }

         this.queue.remove(index);
         if (this.queue.isEmpty()) {
            this.queueIndex = -1;
            this.stop();
         } else if (index == this.queueIndex) {
            this.queueIndex = index % this.queue.size();
            this.start(this.queue.get(this.queueIndex), 0L);
         } else if (index < this.queueIndex) {
            this.queueIndex--;
         }
      }
   }

   public void clearQueue() {
      synchronized (this.lock) {
         this.queue.clear();
         this.queueIndex = -1;
         this.activePlaylistId = "";
         this.stop();
      }
   }

   public void playPause() {
      synchronized (this.lock) {
         if (!this.isActive()) {
            if (!this.queue.isEmpty()) {
               this.playQueueIndex(Math.max(0, this.queueIndex));
            }

            return;
         }

         this.paused = !this.paused;
         Session s = this.session;
         AudioOut out = s == null ? null : s.out;
         if (out != null) {
            if (this.paused) {
               out.pause();
            } else {
               out.resume();
            }
         }
      }
   }

   private boolean tryAcquireManualSkipPermit() {
      long now = System.currentTimeMillis();
      long last = this.lastManualSkipMs.get();
      return now - last >= 400L && this.lastManualSkipMs.compareAndSet(last, now);
   }

   public void next() {
      if (this.tryAcquireManualSkipPermit()) {
         synchronized (this.lock) {
            if (!this.queue.isEmpty()) {
               if (this.shuffle && this.queue.size() > 1) {
                  this.queueIndex = this.randomOtherIndex();
               } else {
                  this.queueIndex = (this.queueIndex + 1) % this.queue.size();
               }

               this.start(this.queue.get(this.queueIndex), 0L);
            }
         }
      }
   }

   public void previous() {
      if (this.tryAcquireManualSkipPermit()) {
         synchronized (this.lock) {
            if (this.isActive() && this.currentPositionMs() > 3500L) {
               this.seek(0L);
            } else if (!this.queue.isEmpty()) {
               this.queueIndex = (this.queueIndex - 1 + this.queue.size()) % this.queue.size();
               this.start(this.queue.get(this.queueIndex), 0L);
            }
         }
      }
   }

   /** The pipeline is not seekable, so it restarts and lets ffmpeg discard everything before the target. */
   public void seek(long ms) {
      synchronized (this.lock) {
         NativeTrack t = this.activeTrack;
         if (t != null) {
            boolean wasPaused = this.paused;
            this.start(t, Math.max(0L, ms));
            this.paused = wasPaused;
         }
      }
   }

   private int randomOtherIndex() {
      int i = this.rng.nextInt(this.queue.size() - 1);
      return i >= this.queueIndex ? i + 1 : i;
   }

   // ---------------------------------------------------------------- loading

   /** Shows a track as loading while the hub is still preparing it. */
   public long beginLoadingTrack(NativeTrack track, List<NativeTrack> list) {
      if (track == null) {
         return -1L;
      }

      synchronized (this.lock) {
         this.putInQueue(track, list);
         this.cancelSession();
         this.prepare(track);
         return this.trackGenerationId.get();
      }
   }

   public void startResolvedTrackPlayback(NativeTrack track, long generation) {
      synchronized (this.lock) {
         if (track != null && this.trackGenerationId.get() == generation && this.isActive()) {
            this.run(new Session(track, generation, 0L));
         }
      }
   }

   public void failLoadingTrack(long generation, String message) {
      synchronized (this.lock) {
         if (this.trackGenerationId.get() == generation) {
            this.activeTrack = null;
            this.cancelSession();
            this.statusMessage = message == null || message.isBlank() ? "Stream audio tidak tersedia" : message;
         }
      }
   }

   public void stop() {
      synchronized (this.lock) {
         this.trackGenerationId.incrementAndGet();
         this.cancelSession();
         this.activeTrack = null;
         this.activeCover = null;
         this.paused = false;
         this.actualDurationMs = 0L;
         this.statusMessage = "Player native dihentikan";
      }
   }

   private void cancelSession() {
      Session s = this.session;
      this.session = null;
      if (s != null) {
         s.cancel();
      }
   }

   private void prepare(NativeTrack track) {
      this.trackGenerationId.incrementAndGet();
      this.activeTrack = track;
      this.paused = false;
      this.actualDurationMs = 0L;
      this.statusMessage = "Memuat audio...";
      this.loadCoverAsync(track);
   }

   private void start(NativeTrack track, long offsetMs) {
      this.cancelSession();
      this.prepare(track);
      this.run(new Session(track, this.trackGenerationId.get(), offsetMs));
   }

   private void run(Session s) {
      this.session = s;
      Thread t = new Thread(s, "Nebula-NativeAudio");
      t.setDaemon(true);
      t.start();
   }

   private void loadCoverAsync(NativeTrack track) {
      this.activeCover = null;
      COVER_EXEC.submit(() -> {
         try {
            byte[] cover = null;
            if (track.localPath != null && Files.exists(track.localPath)) {
               cover = extractMp3CoverArt(track.localPath);
            }

            if (cover == null && !track.coverUrl.isEmpty()) {
               cover = downloadCover(track.coverUrl, () -> this.activeTrack == track);
            }

            if (this.activeTrack == track) {
               this.activeCover = cover;
            }
         } catch (Throwable ignored) {
         }
      });
   }

   /** YouTube video id of a track, or "" when it has to be searched by name. */
   public static String youtubeId(NativeTrack track) {
      if (!track.ytVideoId.isEmpty()) {
         return track.ytVideoId;
      }

      Matcher m = YT_ID.matcher(track.externalUrl);
      return m.find() ? m.group(1) : "";
   }

   // ---------------------------------------------------------------- end of track

   private void onEnded(Session s, String error) {
      synchronized (this.lock) {
         if (this.session != s) {
            return;
         }

         if (error != null) {
            this.statusMessage = "Gagal stream (" + error + ")";
            NativeMusicHub.reportPlaybackError(this.statusMessage);
            if (++this.errorStreak >= 3 || this.queueIndex + 1 >= this.queue.size()) {
               this.activeTrack = null;
               this.session = null;
               return;
            }
         }

         // Record before autoplay/next replaces the generation. Repeat-one never completes.
         if (error == null && this.repeatMode != 1) {
            this.completedGeneration = s.generation;
         }

         if (error == null && this.repeatMode == 1) {
            this.start(s.track, 0L);
         } else if (this.shuffle && this.queue.size() > 1) {
            this.queueIndex = this.randomOtherIndex();
            this.start(this.queue.get(this.queueIndex), 0L);
         } else if (this.queueIndex + 1 < this.queue.size()) {
            this.start(this.queue.get(++this.queueIndex), 0L);
         } else if (this.repeatMode == 2 && !this.queue.isEmpty()) {
            this.queueIndex = 0;
            this.start(this.queue.get(0), 0L);
         } else if (Settings.get().autoplay) {
            this.statusMessage = "Autoplay: mencari lagu berikutnya...";
            AUTOPLAY_EXEC.submit(() -> this.autoplayNext(s));
         } else {
            this.statusMessage = "Selesai: " + s.track.title;
            this.activeTrack = null;
            this.session = null;
         }
      }
   }

   /** Lyscraft autoplay: pick a random recently-unplayed song from YouTube's mix for the last one. */
   private void autoplayNext(Session s) {
      NativeTrack picked = null;
      try {
         String id = youtubeId(s.track);
         if (id.isEmpty()) {
            id = s.resolvedId;
         }

         List<dev.nebulamusicmusic.media.lyscraft.Track> related = NativeMusicHub.related(id, s.track.artist + " " + s.track.title);
         int maxSec = Settings.get().autoplayMaxMinutes > 0 ? Settings.get().autoplayMaxMinutes * 60 : Integer.MAX_VALUE;
         List<dev.nebulamusicmusic.media.lyscraft.Track> fresh = new ArrayList<>();
         synchronized (this.recent) {
            for (dev.nebulamusicmusic.media.lyscraft.Track t : related) {
               if (!t.id().equals(id) && !this.recent.contains(t.id()) && t.durationSec() <= maxSec) {
                  fresh.add(t);
               }
            }
         }

         if (!fresh.isEmpty()) {
            picked = NativeMusicHub.toNativeTrack(fresh.get(this.rng.nextInt(fresh.size())), "YT Music");
         }
      } catch (Exception e) {
         Nebula.LOG.warn("[Nebula-Music] Autoplay gagal: {}", e.toString());
      }

      synchronized (this.lock) {
         if (this.session != s) {
            return;
         }

         if (picked != null) {
            this.queue.add(picked);
            this.queueIndex = this.queue.size() - 1;
            this.start(picked, 0L);
         } else {
            this.statusMessage = "Selesai: " + s.track.title;
            this.activeTrack = null;
            this.session = null;
         }
      }
   }

   private Path cached(String videoId, java.util.function.BooleanSupplier cancelled) throws IOException {
      if (!videoId.matches("[A-Za-z0-9_-]{11}")) {
         throw new IOException("ID video tidak valid");
      }

      Path dir = YtDlp.dir().resolve("cache");
      Path file = dir.resolve(videoId + ".m4a");
      if (!Files.exists(file)) {
         Files.createDirectories(dir);
         // keep the few most recent songs only
         try (var old = Files.list(dir)) {
            old.filter(p -> p.toString().endsWith(".m4a"))
               .sorted(java.util.Comparator.comparingLong((Path p) -> p.toFile().lastModified()).reversed())
               .skip(4)
               .forEach(p -> p.toFile().delete());
         }

         YouTube.download(videoId, file, cancelled);
      }

      return file;
   }

   // ---------------------------------------------------------------- audio thread

   private final class Session implements Runnable {
      private static final int BLOCK = 1024;
      private static final int RING = 512;
      final NativeTrack track;
      final long generation;
      final long offsetMs;
      final float[] amp = new float[RING];
      final float[] bass = new float[RING];
      volatile String resolvedId = "";
      volatile boolean cancelled;
      volatile boolean started;
      volatile AudioOut out;
      private volatile int rate = 44100;
      volatile List<Process> procs = List.of();
      private volatile long blocks;
      private float lowPass;
      private float peakAmp = 0.05F;
      private float peakBass = 0.05F;

      Session(NativeTrack track, long generation, long offsetMs) {
         this.track = track;
         this.generation = generation;
         this.offsetMs = offsetMs;
      }

      long positionMs() {
         AudioOut o = this.out;
         return this.offsetMs + (o == null ? 0L : o.positionFrames() * 1000L / this.rate);
      }

      /** Value of the block that is audible right now, not the one that was last buffered. */
      float level(float[] ring) {
         AudioOut o = this.out;
         if (o == null) {
            return 0.0F;
         }

         long index = o.positionFrames() / BLOCK;
         return index < this.blocks && index >= this.blocks - RING + 4 ? ring[(int)(index % RING)] : 0.0F;
      }

      void cancel() {
         this.cancelled = true;
         Thread t = new Thread(() -> {
            this.procs.forEach(Process::destroyForcibly);
            AudioOut o = this.out;
            if (o != null) {
               o.abort();
            }
         }, "Nebula-AudioCancel");
         t.setDaemon(true);
         t.start();
      }

      private void resolveId() throws IOException, InterruptedException {
         if (this.resolvedId.isEmpty()) {
            this.resolvedId = youtubeId(this.track);
         }

         if (this.resolvedId.isEmpty()) {
            dev.nebulamusicmusic.media.lyscraft.Track match = NativeMusicHub.match(this.track);
            this.resolvedId = match.id();
            // show the artwork of what is really playing
            byte[] cover = downloadCover(match.thumbUrl(), () -> NativeAudioPlayer.this.activeTrack == this.track);
            if (cover != null && NativeAudioPlayer.this.activeTrack == this.track) {
               NativeAudioPlayer.this.activeCover = cover;
            }
         }
      }

      private void remember() {
         synchronized (NativeAudioPlayer.this.recent) {
            NativeAudioPlayer.this.recent.remove(this.resolvedId);
            NativeAudioPlayer.this.recent.addLast(this.resolvedId);
            while (NativeAudioPlayer.this.recent.size() > 25) {
               NativeAudioPlayer.this.recent.removeFirst();
            }
         }
      }

      private List<ProcessBuilder> pipeline(int attempt) throws IOException, InterruptedException {
         List<String> seek = this.offsetMs > 0L ? List.of("-ss", String.format(Locale.ROOT, "%.3f", this.offsetMs / 1000.0)) : List.of();
         if (this.track.localPath != null && Files.exists(this.track.localPath)) {
            List<String> cmd = new ArrayList<>(List.of(YtDlp.ffmpeg(), "-hide_banner", "-loglevel", "error"));
            cmd.addAll(seek);
            cmd.addAll(List.of("-i", this.track.localPath.toString(), "-vn", "-f", "s16le", "-ar", "44100", "-ac", "2", "pipe:1"));
            return List.of(new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.DISCARD));
         }

         this.resolveId();

         this.remember();

         List<ProcessBuilder> pipe = new ArrayList<>(
            YtDlp.streamPipeline(new dev.nebulamusicmusic.media.lyscraft.Track(this.resolvedId, this.track.title, this.track.artist, 0), attempt)
         );
         if (!seek.isEmpty()) {
            List<String> ff = new ArrayList<>(pipe.get(1).command());
            ff.addAll(ff.indexOf("-vn"), seek);
            pipe.get(1).command(ff);
         }

         return pipe;
      }

      @Override
      public void run() {
         String error = null;
         long total = 0L;

         try {
            total = Platform.useJavaEngine() ? this.playWithJava() : this.playWithYtDlp();
            if (this.cancelled) {
               return;
            }

            if (total == 0L) {
               error = Platform.useJavaEngine() ? "" : YtDlp.lastLogLine();
               if (error.isEmpty()) {
                  error = "Stream audio tidak tersedia";
               }
            } else {
               while (!this.cancelled && (NativeAudioPlayer.this.paused || !this.out.finished(total / 4L))) {
                  Thread.sleep(30L);
               }

               this.reportDuration(total);
            }
         } catch (Exception e) {
            error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            if (!this.cancelled) {
               Nebula.LOG.warn("[Nebula-Music] Gagal memutar '{}': {}", this.track.title, e.toString());
            }
         } finally {
            this.procs.forEach(Process::destroyForcibly);
            if (!this.cancelled) {
               NativeAudioPlayer.this.onEnded(this, error);
            }

            AudioOut o = this.out;
            if (o != null && (this.cancelled || NativeAudioPlayer.this.session != this)) {
               o.close();
            }
         }
      }

      private long playWithYtDlp() throws Exception {
         long total = 0L;
         for (int attempt = 0; attempt < 2 && total == 0L && !this.cancelled; attempt++) {
            List<ProcessBuilder> pipe = this.pipeline(attempt);
            if (this.cancelled) {
               break;
            }

            this.procs = pipe.size() == 1 ? List.of(pipe.get(0).start()) : ProcessBuilder.startPipeline(pipe);
            try (InputStream in = this.procs.get(this.procs.size() - 1).getInputStream()) {
               byte[] buf = new byte[BLOCK * 4];
               int n;
               while (!this.cancelled && (n = in.readNBytes(buf, 0, buf.length)) > 0 && n - n % 4 > 0) {
                  total += this.emit(buf, n - n % 4, 44100, false);
               }
            }

            if (total == 0L && !YtDlp.looksBlocked()) {
               break;
            }
         }

         return total;
      }

      /** No external programs: download the exact video, then decode it here. */
      private long playWithJava() throws Exception {
         Path file = this.track.localPath;
         if (file == null || !Files.exists(file)) {
            this.resolveId();
            this.remember();
            file = NativeAudioPlayer.this.cached(this.resolvedId, () -> this.cancelled);
         }

         long total = 0L;
         try (Decoder decoder = Decoder.open(file)) {
            byte[] buf = new byte[BLOCK * 4];
            long skip = -1L;
            int n;
            while (!this.cancelled && (n = decoder.read(buf)) > 0) {
               if (skip < 0L) {
                  skip = this.offsetMs * decoder.sampleRate() / 1000L * 4L;
               }

               if (skip >= n) {
                  skip -= n;
                  continue;
               }

               int from = (int)skip;
               skip = 0L;
               if (from > 0) {
                  System.arraycopy(buf, from, buf, 0, n - from);
               }

               total += this.emit(buf, n - from, decoder.sampleRate(), true);
            }
         }

         return total;
      }

      private int emit(byte[] buf, int len, int sampleRate, boolean openAl) throws Exception {
         if (this.out == null) {
            this.rate = sampleRate;
            AudioOut o = AudioOut.open(openAl, sampleRate);
            this.out = o;
            if (NativeAudioPlayer.this.paused) {
               o.pause();
            }
         }

         this.analyze(buf, len);
         this.applyVolume(buf, len);
         this.write(buf, len);
         if (!this.started) {
            this.started = true;
            NativeAudioPlayer.this.errorStreak = 0;
            NativeAudioPlayer.this.statusMessage = "Memutar: " + this.track.title;
            MediaManager.get().resync();
         }

         return len;
      }

      private void reportDuration(long pcmBytes) {
         long ms = this.offsetMs + pcmBytes * 1000L / (this.rate * 4L);
         if (!this.cancelled && this.track.durationMs <= 0L) {
            this.track.durationMs = ms;
            NativeAudioPlayer.this.actualDurationMs = ms;
            MediaManager.get().onActualDurationKnown(this.track, ms, this.generation);
         }
      }

      private void write(byte[] buf, int len) throws InterruptedException {
         int off = 0;
         while (off < len && !this.cancelled) {
            int written = NativeAudioPlayer.this.paused ? 0 : this.out.write(buf, off, len - off);
            if (written <= 0) {
               Thread.sleep(20L);
            } else {
               off += written;
            }
         }
      }

      private void analyze(byte[] b, int len) {
         double energy = 0.0;
         double low = 0.0;
         int frames = len / 4;
         for (int i = 0; i < frames; i++) {
            int o = i * 4;
            float x = ((short)(b[o] & 0xFF | b[o + 1] << 8) + (short)(b[o + 2] & 0xFF | b[o + 3] << 8)) / 65536.0F;
            this.lowPass += 0.025F * (x - this.lowPass);
            energy += x * x;
            low += this.lowPass * this.lowPass;
         }

         float rms = (float)Math.sqrt(energy / frames);
         float rmsLow = (float)Math.sqrt(low / frames);
         this.peakAmp = Math.max(0.02F, Math.max(rms, this.peakAmp * 0.9985F));
         this.peakBass = Math.max(0.02F, Math.max(rmsLow, this.peakBass * 0.9985F));
         int slot = (int)(this.blocks % RING);
         this.amp[slot] = Math.min(1.0F, rms / this.peakAmp);
         this.bass[slot] = Math.min(1.0F, rmsLow / this.peakBass);
         this.blocks++;
      }

      private void applyVolume(byte[] buf, int len) {
         float v = NativeAudioPlayer.this.muted ? 0.0F : NativeAudioPlayer.this.volume;
         float gain = v * v;
         for (int i = 0; i < len; i += 2) {
            int o = Math.round((short)(buf[i] & 0xFF | buf[i + 1] << 8) * gain);
            buf[i] = (byte)o;
            buf[i + 1] = (byte)(o >> 8);
         }
      }
   }

   // ---------------------------------------------------------------- covers

   /** Jaringan HP sering putus sesaat, jadi cover dicoba beberapa kali sebelum menyerah. */
   private static byte[] downloadCover(String url, java.util.function.BooleanSupplier stillWanted) {
      for (int attempt = 0; attempt < 3 && stillWanted.getAsBoolean(); attempt++) {
         try {
            return downloadBytes(url, 2_097_152);
         } catch (IOException | IllegalArgumentException ignored) {
         }

         try {
            Thread.sleep(700L * (attempt + 1));
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
         }
      }

      return null;
   }

   public static byte[] downloadBytes(String url, int maxBytes) throws IOException {
      HttpURLConnection c = (HttpURLConnection)URI.create(url).toURL().openConnection();
      c.setConnectTimeout(4000);
      c.setReadTimeout(6000);
      try (InputStream in = c.getInputStream()) {
         byte[] data = in.readNBytes(maxBytes + 1);
         if (data.length > maxBytes) {
            throw new IOException("Cover terlalu besar");
         }

         return data;
      } finally {
         c.disconnect();
      }
   }

   public static byte[] extractMp3CoverArt(Path var0) {
      try (BufferedInputStream var1 = new BufferedInputStream(Files.newInputStream(var0), 8192)) {
         byte[] var3 = var1.readNBytes(10);
         if (var3.length < 10 || var3[0] != 73 || var3[1] != 68 || var3[2] != 51) {
            return null;
         }

         int var4 = var3[3] & 255;
         int var5 = (var3[6] & 127) << 21 | (var3[7] & 127) << 14 | (var3[8] & 127) << 7 | var3[9] & 127;
         byte[] var6 = var1.readNBytes(Math.min(var5, 524288));
         int var7 = 0;

         while (true) {
            if (var7 + 10 >= var6.length) {
               return null;
            }

            String var2 = new String(var6, var7, 4);
            if (var2.charAt(0) == 0) {
               return null;
            }

            int var8 = var4 == 4
               ? (var6[var7 + 4] & 127) << 21 | (var6[var7 + 5] & 127) << 14 | (var6[var7 + 6] & 127) << 7 | var6[var7 + 7] & 127
               : (var6[var7 + 4] & 255) << 24 | (var6[var7 + 5] & 255) << 16 | (var6[var7 + 6] & 255) << 8 | var6[var7 + 7] & 0xFF;
            if (var8 <= 0) {
               break;
            }

            var7 += 10;
            if (var7 + var8 > var6.length) {
               break;
            }

            if ("APIC".equals(var2)) {
               for (int var9 = var7; var9 + 4 < var7 + var8; var9++) {
                  boolean var11 = (var6[var9] & 255) == 255 && (var6[var9 + 1] & 255) == 216 && (var6[var9 + 2] & 255) == 255;
                  boolean var10 = (var6[var9] & 255) == 137 && var6[var9 + 1] == 80 && var6[var9 + 2] == 78 && var6[var9 + 3] == 71;
                  if (var11 || var10) {
                     int var13 = var7 + var8 - var9;
                     byte[] var14 = new byte[var13];
                     System.arraycopy(var6, var9, var14, 0, var13);
                     return var14;
                  }
               }
            }

            var7 += var8;
         }

         return null;
      } catch (Throwable var19) {
         return null;
      }
   }

   public static final class NativeTrack {
      public volatile boolean streamOnly;
      public volatile boolean bridgeRecommended;
      public volatile String activeStreamProvider = "";
      public volatile String activeStreamVideoId = "";
      public volatile String activeStreamClient = "";
      public volatile String requestQuery = "";
      public final String id;
      public final String platform;
      public final String title;
      public final String artist;
      public final String album;
      public final long initialCatalogDurationMs;
      public volatile long durationMs;
      public volatile String streamUrl;
      public volatile Path localPath;
      public final String coverUrl;
      public final String externalUrl;
      public final String spotifyUri;
      public final String ytVideoId;
      public volatile boolean preview;
      public volatile boolean streamResolvedByHub = false;
      public volatile String streamUserAgent = "";
      public volatile String genre;
      public final Set<String> rejectedStreamUrls = Collections.synchronizedSet(new HashSet<>());

      public NativeTrack(
         String var1,
         String var2,
         String var3,
         String var4,
         String var5,
         long var6,
         String var8,
         Path var9,
         String var10,
         String var11,
         String var12,
         String var13,
         boolean var14
      ) {
         this(var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, var13, var14, null);
      }

      public NativeTrack(
         String var1,
         String var2,
         String var3,
         String var4,
         String var5,
         long var6,
         String var8,
         Path var9,
         String var10,
         String var11,
         String var12,
         String var13,
         boolean var14,
         String var15
      ) {
         this.id = var1 == null ? "" : var1;
         this.platform = var2 != null && !var2.isBlank() ? var2 : "Spotify";
         this.title = var3 == null ? "" : var3.trim();
         this.artist = var4 == null ? "" : var4.trim();
         this.album = var5 == null ? "" : var5.trim();
         this.initialCatalogDurationMs = Math.max(0L, var6);
         this.durationMs = this.initialCatalogDurationMs;
         this.streamUrl = var8 == null ? "" : var8;
         this.localPath = var9;
         this.coverUrl = var10 == null ? "" : var10;
         this.externalUrl = var11 == null ? "" : var11;
         this.spotifyUri = var12 == null ? "" : var12;
         this.ytVideoId = var13 == null ? "" : var13;
         this.preview = var14;
         this.genre = var15 != null && !var15.isBlank()
            ? dev.nebulamusicmusic.media.TitleCleaner.normalizeGenreOrDefault(var15)
            : dev.nebulamusicmusic.media.TitleCleaner.inferGenre(this.title, this.artist, this.album);
      }

      public void setGenre(String var1) {
         this.genre = dev.nebulamusicmusic.media.TitleCleaner.normalizeGenreOrDefault(var1);
      }

      public String key() {
         return (this.platform + "|" + this.artist + "|" + this.title).toLowerCase(Locale.ROOT);
      }
   }

   /** Notifikasi stream: pakai suara UI (file suara custom belum didukung). */
   public void playNotificationSfx(Path file, float volume) {
      this.playDefaultNotificationChime(volume);
   }

   public void playDefaultNotificationChime(float volume) {
      net.minecraft.class_310 client = net.minecraft.class_310.method_1551();
      if (client != null) {
         client.execute(() -> dev.nebulamusicmusic.gui.UiSounds.play(dev.nebulamusicmusic.gui.UiSounds.CLICK, 1.2F));
      }
   }

}
