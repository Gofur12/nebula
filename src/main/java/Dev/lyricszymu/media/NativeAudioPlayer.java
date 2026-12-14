package Dev.lyricszymu.media;

import dev.nebula.client.NebulaClient;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import net.sourceforge.jaad.adts.ADTSDemultiplexer;
import net.sourceforge.jaad.mp4.MP4Container;
import net.sourceforge.jaad.mp4.api.AudioTrack;
import net.sourceforge.jaad.mp4.api.Frame;
import net.sourceforge.jaad.mp4.api.Movie;
import net.sourceforge.jaad.mp4.api.Type;
import net.sourceforge.jaad.mp4.api.AudioTrack.AudioCodec;
import net.sourceforge.jaad.aac.SampleBuffer;
import org.lwjgl.openal.AL10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryUtil;

public final class NativeAudioPlayer {
   private static final NativeAudioPlayer INSTANCE = new NativeAudioPlayer();
   private static final int AL_BUFFER_COUNT = 8;
   private static final int AL_SEC_OFFSET = 4132;
   private final Object lock = new Object();
   private final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> queue = new CopyOnWriteArrayList<>();
   private final Random rng = new Random();
   private volatile int queueIndex = -1;
   private volatile NativeAudioPlayer.NativeTrack activeTrack = null;
   private volatile boolean active = false;
   private volatile boolean playing = false;
   private volatile boolean buffering = false;
   private volatile boolean audioStarted = false;
   private volatile boolean resolvingAudio = false;
   private volatile boolean muted = false;
   private volatile float volume = 0.85F;
   private volatile int repeatMode = 0;
   private volatile boolean shuffle = false;
   private volatile String statusMessage = "";
   private volatile long basePositionMs = 0L;
   private volatile long decodedMs = 0L;
   private volatile double playedAlMs = 0.0;
   private volatile long alHardwarePosMs = 0L;
   private volatile long alSampleNano = 0L;
   private volatile boolean secOffsetSupported = true;
   private volatile long lastStateNanos = System.nanoTime();
   private volatile long estimatedTotalMs = 0L;
   private volatile long pendingSeekMs = -1L;
   private static final ExecutorService COVER_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-NativeCover");
      var1.setDaemon(true);
      return var1;
   });
   private volatile long generation = 0L;
   private volatile byte[] activeCover = null;
   private volatile String activeCoverKey = "";
   private volatile String activePlaylistId = "";
   private Thread playerThread;
   private int alSource = 0;
   private int[] alBuffers = null;
   private final HashMap<Integer, Double> alBufferDurationMs = new HashMap<>();
   private volatile Path activeTempFile = null;
   private ByteBuffer alScratch = null;

   private NativeAudioPlayer() {
   }

   public static NativeAudioPlayer get() {
      return INSTANCE;
   }

   public boolean isActive() {
      return this.active && this.activeTrack != null;
   }

   public boolean isPlaying() {
      return this.active && this.playing;
   }

   public boolean isBuffering() {
      return this.active && this.buffering;
   }

   public boolean isAudioStarted() {
      return this.active && this.audioStarted;
   }

   public boolean isResolvingAudio() {
      return this.active && this.resolvingAudio;
   }

   public long estimatedTotalMs() {
      return this.estimatedTotalMs;
   }

   public NativeAudioPlayer.NativeTrack activeTrack() {
      return this.activeTrack;
   }

   public List<NativeAudioPlayer.NativeTrack> queue() {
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
      return this.statusMessage;
   }

   public void setStatusMessage(String var1) {
      this.statusMessage = var1 == null ? "" : var1;
   }

   public byte[] coverBytes() {
      return this.activeCover;
   }

   public long currentPositionMs() {
      if (!this.active) {
         return 0L;
      }

      if (!this.buffering && this.audioStarted) {
         long var1 = this.alHardwarePosMs;
         long var3 = this.basePositionMs + var1;
         if (this.playing && var1 > 0L && this.alSampleNano > 0L) {
            long var5 = Math.max(0L, (System.nanoTime() - this.alSampleNano) / 1000000L);
            var3 += Math.min(var5, 45L);
         }

         long var9 = this.basePositionMs + this.decodedMs;
         if (var9 > 0L) {
            var3 = Math.min(var3, var9);
         }

         long var7 = this.estimatedTotalMs > 0L ? this.estimatedTotalMs : (this.activeTrack != null ? this.activeTrack.durationMs : 0L);
         if (var7 > 0L) {
            var3 = Math.min(var7, var3);
         }

         return Math.max(0L, var3);
      } else {
         return Math.max(0L, this.basePositionMs);
      }
   }

   public Track toModTrack() {
      NativeAudioPlayer.NativeTrack var1 = this.activeTrack;
      if (this.active && var1 != null) {
         long var2 = var1.durationMs > 0L ? var1.durationMs : this.estimatedTotalMs;
         long var4 = this.currentPositionMs();
         boolean var6 = this.playing && !this.buffering && this.audioStarted;
         return new Track(var1.title, var1.artist, var1.album, var2, var4, var6, var1.platform, var4);
      } else {
         return null;
      }
   }

   public void setVolume(float var1) {
      this.volume = Math.max(0.0F, Math.min(1.0F, var1));
      if (this.volume > 0.001F && this.muted) {
         this.muted = false;
      }

      this.applyGain();
   }

   public void toggleMute() {
      this.muted = !this.muted;
      this.applyGain();
   }

   public void setRepeatMode(int var1) {
      this.repeatMode = Math.max(0, Math.min(2, var1));
   }

   public void cycleRepeatMode() {
      this.repeatMode = this.repeatMode == 0 ? 2 : (this.repeatMode == 2 ? 1 : 0);
   }

   public void toggleShuffle() {
      this.shuffle = !this.shuffle;
   }

   private void applyGain() {
      float var1 = this.muted ? 0.0F : this.volume;

      try {
         if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
            AL10.alSourcef(this.alSource, 4106, var1);
            AL10.alGetError();
         }
      } catch (Throwable var3) {
      }
   }

   public void enqueue(NativeAudioPlayer.NativeTrack var1) {
      if (var1 != null) {
         this.queue.add(var1);
         this.statusMessage = "+ Antrean: " + var1.title;
         if (!this.isActive()) {
            this.playQueueIndex(this.queue.size() - 1);
         }
      }
   }

   public void playTrack(NativeAudioPlayer.NativeTrack var1, List<NativeAudioPlayer.NativeTrack> var2) {
      if (var1 != null) {
         synchronized (this.lock) {
            this.activePlaylistId = "";
            if (var2 != null && !var2.isEmpty()) {
               this.queue.clear();
               this.queue.addAll(var2);
               int var8 = -1;

               for (int var10 = 0; var10 < this.queue.size(); var10++) {
                  if (this.queue.get(var10).key().equals(var1.key())) {
                     var8 = var10;
                     break;
                  }
               }

               if (var8 >= 0) {
                  this.queueIndex = var8;
               } else {
                  this.queue.add(0, var1);
                  this.queueIndex = 0;
               }
            } else {
               int var4 = -1;

               for (int var5 = 0; var5 < this.queue.size(); var5++) {
                  if (this.queue.get(var5).key().equals(var1.key())) {
                     var4 = var5;
                     break;
                  }
               }

               if (var4 >= 0) {
                  this.queueIndex = var4;
               } else {
                  int var9 = Math.max(0, Math.min(this.queue.size(), this.queueIndex + 1));
                  this.queue.add(var9, var1);
                  this.queueIndex = var9;
               }
            }
         }

         this.startTrackInternal(var1);
      }
   }

   public void playPlaylist(String var1, List<NativeAudioPlayer.NativeTrack> var2, int var3) {
      if (var2 != null && !var2.isEmpty()) {
         NativeAudioPlayer.NativeTrack var4;
         synchronized (this.lock) {
            this.queue.clear();
            this.queue.addAll(var2);
            int var6 = Math.max(0, Math.min(this.queue.size() - 1, var3));
            this.queueIndex = var6;
            this.activePlaylistId = var1 == null ? "" : var1;
            var4 = this.queue.get(var6);
         }

         if (var4 != null) {
            this.startTrackInternal(var4);
         }
      }
   }

   public void playQueueIndex(int var1) {
      NativeAudioPlayer.NativeTrack var2 = null;
      synchronized (this.lock) {
         if (var1 >= 0 && var1 < this.queue.size()) {
            this.queueIndex = var1;
            var2 = this.queue.get(var1);
         }
      }

      if (var2 != null) {
         this.startTrackInternal(var2);
      }
   }

   public void removeQueueIndex(int var1) {
      boolean var2 = false;
      NativeAudioPlayer.NativeTrack var3 = null;
      synchronized (this.lock) {
         if (var1 < 0 || var1 >= this.queue.size()) {
            return;
         }

         this.queue.remove(var1);
         if (this.queue.isEmpty()) {
            this.queueIndex = -1;
            this.stop();
            return;
         }

         if (var1 == this.queueIndex) {
            if (this.queueIndex >= this.queue.size()) {
               this.queueIndex = 0;
            }

            var3 = this.queue.get(this.queueIndex);
            var2 = true;
         } else if (var1 < this.queueIndex) {
            this.queueIndex--;
         }
      }

      if (var2 && var3 != null) {
         this.startTrackInternal(var3);
      }
   }

   public void clearQueue() {
      synchronized (this.lock) {
         this.queue.clear();
         this.queueIndex = -1;
         this.activePlaylistId = "";
      }

      this.stop();
   }

   public void playPause() {
      if (!this.isActive()) {
         if (!this.queue.isEmpty()) {
            this.playQueueIndex(Math.max(0, this.queueIndex));
         }
      } else {
         this.playing = !this.playing;
         this.lastStateNanos = System.nanoTime();
         this.alSampleNano = this.lastStateNanos;

         try {
            if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
               if (this.playing) {
                  AL10.alSourcePlay(this.alSource);
               } else {
                  AL10.alSourcePause(this.alSource);
               }

               AL10.alGetError();
            }
         } catch (Throwable var2) {
         }
      }
   }

   public void next() {
      NativeAudioPlayer.NativeTrack var1;
      synchronized (this.lock) {
         if (this.queue.isEmpty()) {
            return;
         }

         if (this.shuffle && this.queue.size() > 1) {
            int var3;
            while ((var3 = this.rng.nextInt(this.queue.size())) == this.queueIndex) {
            }

            this.queueIndex = var3;
         } else {
            this.queueIndex = (this.queueIndex + 1) % this.queue.size();
         }

         var1 = this.queue.get(this.queueIndex);
      }

      this.startTrackInternal(var1);
   }

   public void previous() {
      if (this.isActive() && this.currentPositionMs() > 3500L) {
         this.seek(0L);
      } else {
         NativeAudioPlayer.NativeTrack var1;
         synchronized (this.lock) {
            if (this.queue.isEmpty()) {
               return;
            }

            int var3 = this.queue.size();
            this.queueIndex = (this.queueIndex - 1 + var3) % var3;
            var1 = this.queue.get(this.queueIndex);
         }

         this.startTrackInternal(var1);
      }
   }

   public void seek(long var1) {
      if (this.isActive()) {
         long var3 = Math.max(0L, var1);
         this.pendingSeekMs = var3;
         this.basePositionMs = var3;
         this.decodedMs = 0L;
         this.playedAlMs = 0.0;
         this.alHardwarePosMs = 0L;
         this.alSampleNano = 0L;
         this.buffering = true;
         this.audioStarted = false;
      }
   }

   private void cleanupTempFile() {
      Path var1 = this.activeTempFile;
      this.activeTempFile = null;
      if (var1 != null) {
         try {
            Files.deleteIfExists(var1);
         } catch (Throwable var3) {
         }
      }
   }

   private void freeAlScratch() {
      ByteBuffer var1 = this.alScratch;
      this.alScratch = null;
      if (var1 != null) {
         try {
            MemoryUtil.memFree(var1);
         } catch (Throwable var3) {
         }
      }
   }

   public void stop() {
      synchronized (this.lock) {
         this.generation++;
         this.active = false;
         this.playing = false;
         this.buffering = false;
         this.audioStarted = false;
         this.resolvingAudio = false;
         this.activeTrack = null;
         this.activeCover = null;
         this.activeCoverKey = "";
         this.basePositionMs = 0L;
         this.decodedMs = 0L;
         this.playedAlMs = 0.0;
         this.alHardwarePosMs = 0L;
         this.alSampleNano = 0L;
         this.pendingSeekMs = -1L;
         this.statusMessage = "Player native dihentikan";
         if (this.playerThread != null) {
            this.playerThread.interrupt();
         }
      }

      this.cleanupTempFile();
   }

   private void startTrackInternal(NativeAudioPlayer.NativeTrack var1) {
      synchronized (this.lock) {
         long var3 = ++this.generation;
         this.activeTrack = var1;
         this.active = true;
         this.playing = true;
         this.buffering = true;
         this.audioStarted = false;
         this.resolvingAudio = true;
         this.basePositionMs = 0L;
         this.decodedMs = 0L;
         this.playedAlMs = 0.0;
         this.alHardwarePosMs = 0L;
         this.alSampleNano = 0L;
         this.pendingSeekMs = -1L;
         this.estimatedTotalMs = var1.durationMs;
         this.lastStateNanos = System.nanoTime();
         this.statusMessage = "Memuat audio: " + var1.title;
         if (this.playerThread != null) {
            this.playerThread.interrupt();
         }

         this.playerThread = new Thread(() -> this.runPlayback(var1, var3), "LyricsZymu-NativeAudio");
         this.playerThread.setDaemon(true);
         this.playerThread.start();
      }

      this.loadCoverAsync(var1);
   }

   private void loadCoverAsync(NativeAudioPlayer.NativeTrack var1) {
      String var2 = var1.key() + "|" + var1.coverUrl + "|" + (var1.localPath != null ? var1.localPath.toString() : "");
      if (!var2.equals(this.activeCoverKey) || this.activeCover == null) {
         this.activeCoverKey = var2;
         this.activeCover = null;
         COVER_EXEC.submit(() -> {
            try {
               if (!var2.equals(this.activeCoverKey) || !this.active) {
                  return;
               }

               byte[] var3 = null;
               if (var1.localPath != null && Files.exists(var1.localPath)) {
                  var3 = extractMp3CoverArt(var1.localPath);
               }

               if ((var3 == null || var3.length < 64) && !var1.coverUrl.isEmpty()) {
                  var3 = downloadBytes(var1.coverUrl, 524288);
               }

               if (var3 == null || var3.length < 64) {
                  var3 = fetchCoverForQuery(var1.artist + " " + var1.title);
               }

               if (var3 != null && var3.length >= 64 && var2.equals(this.activeCoverKey) && this.active) {
                  this.activeCover = var3;
               }
            } catch (Throwable var4) {
            }
         });
      }
   }

   private void runPlayback(NativeAudioPlayer.NativeTrack var1, long var2) {
      boolean var4 = false;
      Path var5 = null;
      Path var6 = null;
      String var7 = "";

      try {
         if (var1.localPath != null && Files.exists(var1.localPath)) {
            var6 = var1.localPath;
            var7 = detectFormat(var6);
            this.resolvingAudio = false;
         } else {
            if (var1.preview || var1.streamUrl == null || var1.streamUrl.isBlank()) {
               this.statusMessage = "Mencari audio & lirik: " + var1.title;
               resolveFullAudio(var1);
            }

            if (var1.localPath != null && Files.exists(var1.localPath)) {
               var6 = var1.localPath;
               var7 = detectFormat(var6);
               this.resolvingAudio = false;
            } else {
               String var8 = var1.streamUrl;
               if ((var8 == null || var8.isBlank()) && !var1.ytVideoId.isEmpty()) {
                  this.statusMessage = "Menghubungkan YT Music: " + var1.title;
                  String var36 = resolveYoutubeAudioUrl(var1.ytVideoId, var1.artist, var1.title, var1);
                  if (var36 != null && !var36.isBlank()) {
                     var8 = var36;
                     var1.streamUrl = var36;
                  }
               }

               if (var8 == null || var8.isBlank()) {
                  this.statusMessage = "Mencari stream alternatif: " + var1.title;
                  String var37 = resolveFallbackAudioUrl(var1.artist, var1.title, var1);
                  if (var37 != null && !var37.isBlank()) {
                     var8 = var37;
                     var1.streamUrl = var37;
                  }
               }

               this.resolvingAudio = false;
               if (this.generation != var2 || !this.active) {
                  return;
               }

               if (var8 == null || var8.isBlank()) {
                  this.playing = false;
                  this.buffering = false;
                  this.audioStarted = false;
                  this.statusMessage = "Stream tidak tersedia: " + var1.title;
                  return;
               }

               if (var1.durationMs > 0L) {
                  this.estimatedTotalMs = var1.durationMs;
               }

               this.statusMessage = "Mengunduh stream: " + var1.title;

               try {
                  NativeAudioPlayer.StreamFile var38 = this.downloadToTempFile(var8, 268435456L, var2);
                  var5 = var38.path();
                  this.activeTempFile = var5;
                  var6 = var5;
                  var7 = var38.format();
               } catch (Throwable var29) {
                  dev.nebula.client.NebulaClient.LOGGER.warn("[LyricsZymu] Stream download failed ({}), trying fallback for {}", new Object[]{var29.toString(), var1.title});
                  String var10 = NativeMusicHub.resolveFallbackAudioUrl(var1.artist, var1.title, var1);
                  if (var10 == null || var10.isBlank() || var10.equals(var8) || this.generation != var2 || !this.active) {
                     throw var29;
                  }

                  var1.streamUrl = var10;
                  NativeAudioPlayer.StreamFile var11 = this.downloadToTempFile(var10, 268435456L, var2);
                  var5 = var11.path();
                  this.activeTempFile = var5;
                  var6 = var5;
                  var7 = var11.format();
               }
            }
         }

         if (this.generation != var2 || !this.active || var6 == null) {
            return;
         }

         if (!this.ensureOpenAlReady()) {
            this.playing = false;
            this.buffering = false;
            this.audioStarted = false;
            this.statusMessage = "OpenAL tidak siap untuk: " + var1.title;
            return;
         }

         String var35 = var1.preview ? " (Preview)" : " (Full)";
         this.statusMessage = var1.platform + var35 + ": " + var1.title;

         try {
            var4 = this.decodeAndPlay(var1, var6, var7, var2);
         } catch (Throwable var30) {
            label468: {
               if (var1.localPath == null && this.generation == var2 && this.active) {
                  dev.nebula.client.NebulaClient.LOGGER.warn("[LyricsZymu] Decode failed ({}), trying fallback stream for {}", new Object[]{var30.toString(), var1.title});
                  String var39 = var1.streamUrl;
                  var1.streamUrl = "";
                  String var40 = NativeMusicHub.resolveFallbackAudioUrl(var1.artist, var1.title, var1);
                  if (var40 != null && !var40.isBlank() && !var40.equals(var39)) {
                     if (var5 != null) {
                        try {
                           Files.deleteIfExists(var5);
                        } catch (Throwable var28) {
                        }

                        var5 = null;
                     }

                     var1.streamUrl = var40;
                     NativeAudioPlayer.StreamFile var12 = this.downloadToTempFile(var40, 268435456L, var2);
                     var5 = var12.path();
                     this.activeTempFile = var5;
                     this.statusMessage = var1.platform + " (Fallback): " + var1.title;
                     var4 = this.decodeAndPlay(var1, var5, var12.format(), var2);
                     break label468;
                  }

                  throw var30;
               }

               throw var30;
            }
         }
      } catch (Throwable var31) {
         if (this.generation == var2 && this.active) {
            dev.nebula.client.NebulaClient.LOGGER.warn("[LyricsZymu] Native playback error for {}: {}", new Object[]{var1.title, var31.toString()});
            String var9 = var31.getMessage() != null ? var31.getMessage() : var31.getClass().getSimpleName();
            this.playing = false;
            this.buffering = false;
            this.audioStarted = false;
            this.statusMessage = "Gagal memutar " + var1.title + ": " + var9;
         }
      } finally {
         if (this.generation == var2) {
            this.resolvingAudio = false;
            this.cleanupOpenAlQueue();
            if (!this.active) {
               this.freeAlScratch();
            }
         }

         if (var5 != null) {
            try {
               Files.deleteIfExists(var5);
            } catch (Throwable var27) {
            }

            if (this.activeTempFile == var5) {
               this.activeTempFile = null;
            }
         }
      }

      if (var4 && this.generation == var2 && this.active) {
         this.onTrackCompleted(var1);
      }
   }

   private boolean decodeAndPlay(NativeAudioPlayer.NativeTrack var1, Path var2, String var3, long var4) throws Exception {
      if ("mp3".equals(var3)) {
         return this.playMp3(var1, var2, var4);
      } else if ("m4a".equals(var3) || "mp4".equals(var3) || "aac".equals(var3)) {
         return this.playAacOrMp4(var1, var2, var3, var4);
      } else if ("ogg".equals(var3)) {
         return this.playOgg(var2, var4);
      } else {
         return "wav".equals(var3) ? this.playWav(var2, var4) : this.playMp3(var1, var2, var4);
      }
   }

   private void onTrackCompleted(NativeAudioPlayer.NativeTrack var1) {
      if (this.repeatMode == 1) {
         this.startTrackInternal(var1);
      } else {
         NativeAudioPlayer.NativeTrack var2 = null;
         synchronized (this.lock) {
            if (this.queue.isEmpty()) {
               this.playing = false;
               return;
            }

            if (this.shuffle && this.queue.size() > 1) {
               int var4;
               while ((var4 = this.rng.nextInt(this.queue.size())) == this.queueIndex) {
               }

               this.queueIndex = var4;
            } else if (this.queueIndex + 1 < this.queue.size()) {
               this.queueIndex++;
            } else {
               if (this.repeatMode != 2) {
                  this.playing = false;
                  this.statusMessage = "Selesai: " + var1.title;
                  return;
               }

               this.queueIndex = 0;
            }

            if (this.queueIndex >= 0 && this.queueIndex < this.queue.size()) {
               var2 = this.queue.get(this.queueIndex);
            }
         }

         if (var2 != null) {
            this.startTrackInternal(var2);
         }
      }
   }

   private boolean ensureOpenAlReady() {
      try {
         if (this.alSource != 0 && !AL10.alIsSource(this.alSource)) {
            if (this.alBuffers != null) {
               for (int buffer : this.alBuffers) {
                  if (buffer != 0 && AL10.alIsBuffer(buffer)) {
                     AL10.alDeleteBuffers(buffer);
                  }
               }
            }
            this.alSource = 0;
            this.alBuffers = null;
         }

         boolean buffersReady = this.alBuffers != null && this.alBuffers.length == AL_BUFFER_COUNT;
         if (buffersReady) {
            for (int buffer : this.alBuffers) {
               if (buffer == 0 || !AL10.alIsBuffer(buffer)) {
                  buffersReady = false;
                  break;
               }
            }
         }

         if (this.alSource != 0 && !buffersReady) {
            if (this.alBuffers != null) {
               for (int buffer : this.alBuffers) {
                  if (buffer != 0 && AL10.alIsBuffer(buffer)) {
                     AL10.alDeleteBuffers(buffer);
                  }
               }
            }
            AL10.alDeleteSources(this.alSource);
            AL10.alGetError();
            this.alSource = 0;
            this.alBuffers = null;
         }

         if (this.alSource == 0 && this.alBuffers != null) {
            for (int buffer : this.alBuffers) {
               if (buffer != 0 && AL10.alIsBuffer(buffer)) {
                  AL10.alDeleteBuffers(buffer);
               }
            }
            this.alBuffers = null;
            AL10.alGetError();
         }

         if (this.alSource == 0) {
            AL10.alGetError();
            int source = AL10.alGenSources();
            int sourceError = AL10.alGetError();
            if (source == 0 || sourceError != 0) {
               if (source != 0) {
                  AL10.alDeleteSources(source);
                  AL10.alGetError();
               }
               return false;
            }

            int[] buffers = new int[AL_BUFFER_COUNT];
            try {
               for (int i = 0; i < AL_BUFFER_COUNT; i++) {
                  AL10.alGetError();
                  buffers[i] = AL10.alGenBuffers();
                  if (buffers[i] == 0 || AL10.alGetError() != 0) {
                     throw new IllegalStateException("OpenAL buffer allocation failed");
                  }
               }

               AL10.alSourcei(source, 514, 1);
               if (AL10.alGetError() != 0) {
                  throw new IllegalStateException("OpenAL source configuration failed");
               }

               this.alSource = source;
               this.alBuffers = buffers;
            } catch (Throwable allocationFailure) {
               for (int buffer : buffers) {
                  if (buffer != 0) {
                     try {
                        AL10.alDeleteBuffers(buffer);
                     } catch (Throwable ignored) {
                     }
                  }
               }
               try {
                  AL10.alDeleteSources(source);
               } catch (Throwable ignored) {
               }
               AL10.alGetError();
               return false;
            }
         }

         this.applyGain();
         return true;
      } catch (Throwable failure) {
         return false;
      }
   }

   private void cleanupOpenAlQueue() {
      try {
         this.alBufferDurationMs.clear();
         this.playedAlMs = 0.0;
         this.alHardwarePosMs = 0L;
         this.alSampleNano = 0L;
         if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
            AL10.alSourceStop(this.alSource);

            for (int var1 = AL10.alGetSourcei(this.alSource, 4117); var1 > 0; var1--) {
               AL10.alSourceUnqueueBuffers(this.alSource);
            }

            AL10.alGetError();
         }
      } catch (Throwable var2) {
      }
   }

   private void syncAlPosition(List<Integer> var1) {
      try {
         if (this.alSource == 0) {
            return;
         }

         for (int var2 = AL10.alGetSourcei(this.alSource, 4118); var2 > 0; var2--) {
            int var3 = AL10.alSourceUnqueueBuffers(this.alSource);
            if (var3 != 0) {
               Double var4 = this.alBufferDurationMs.remove(var3);
               if (var4 != null) {
                  this.playedAlMs = this.playedAlMs + var4;
               }

               if (var1 != null) {
                  var1.add(var3);
               }
            }
         }

         double var7 = 0.0;
         if (this.secOffsetSupported) {
            float var8 = AL10.alGetSourcef(this.alSource, 4132);
            int var5 = AL10.alGetError();
            if (var5 != 0) {
               this.secOffsetSupported = false;
            } else if (var8 >= 0.0F && var8 < 60.0F) {
               var7 = var8 * 1000.0;
            }
         } else {
            AL10.alGetError();
         }

         long var9 = Math.round(this.playedAlMs + var7);
         var9 = Math.max(0L, Math.min(this.decodedMs, var9));
         if (var9 >= this.alHardwarePosMs || this.alHardwarePosMs == 0L) {
            this.alHardwarePosMs = var9;
         }

         this.alSampleNano = System.nanoTime();
      } catch (Throwable var6) {
      }
   }

   private boolean queuePcmChunk(byte[] var1, int var2, int var3, int var4, long var5, List<Integer> var7) throws InterruptedException {
      if (var2 <= 0) {
         return true;
      }

      int var8 = var4 == 1 ? 4353 : 4355;

      while (this.generation == var5 && this.active) {
         if (this.pendingSeekMs >= 0L) {
            return false;
         }

         if (!this.playing) {
            try {
               if (AL10.alGetSourcei(this.alSource, 4112) == 4114) {
                  AL10.alSourcePause(this.alSource);
               }
            } catch (Throwable var13) {
            }

            this.syncAlPosition(var7);
            Thread.sleep(40L);
         } else {
            this.syncAlPosition(var7);
            if (!var7.isEmpty()) {
               int var14 = (Integer)var7.remove(0);
               if (this.alScratch == null || this.alScratch.capacity() < var2) {
                  if (this.alScratch != null) {
                     MemoryUtil.memFree(this.alScratch);
                  }

                  this.alScratch = MemoryUtil.memAlloc(Math.max(var2, 65536));
               }

               this.alScratch.clear();
               this.alScratch.put(var1, 0, var2);
               this.alScratch.flip();
               AL10.alBufferData(var14, var8, this.alScratch, var3);
               double var10 = var2 * 1000.0 / Math.max(1, var3 * var4 * 2);
               this.alBufferDurationMs.put(var14, var10);
               AL10.alSourceQueueBuffers(this.alSource, var14);
               int var12 = AL10.alGetSourcei(this.alSource, 4112);
               if (var12 != 4114 && this.playing) {
                  AL10.alSourcePlay(this.alSource);
                  var12 = AL10.alGetSourcei(this.alSource, 4112);
               }

               this.syncAlPosition(var7);
               if (var12 == 4114 && this.playing) {
                  this.buffering = false;
                  this.audioStarted = true;
                  this.lastStateNanos = System.nanoTime();
               }

               return true;
            }

            int var9 = AL10.alGetSourcei(this.alSource, 4112);
            if (var9 != 4114 && this.playing && AL10.alGetSourcei(this.alSource, 4117) > 0) {
               AL10.alSourcePlay(this.alSource);
               var9 = AL10.alGetSourcei(this.alSource, 4112);
            }

            if (var9 == 4114 && this.playing) {
               this.buffering = false;
               this.audioStarted = true;
               this.lastStateNanos = System.nanoTime();
            }

            Thread.sleep(15L);
         }
      }

      return false;
   }

   private void drainOpenAl(long var1) throws InterruptedException {
      ArrayList var3 = new ArrayList(8);

      while (this.generation == var1 && this.active && this.pendingSeekMs < 0L) {
         if (!this.playing) {
            try {
               if (AL10.alGetSourcei(this.alSource, 4112) == 4114) {
                  AL10.alSourcePause(this.alSource);
               }
            } catch (Throwable var7) {
            }

            Thread.sleep(40L);
         } else {
            this.syncAlPosition(var3);
            int var4 = AL10.alGetSourcei(this.alSource, 4112);
            int var5 = AL10.alGetSourcei(this.alSource, 4117);
            int var6 = AL10.alGetSourcei(this.alSource, 4118);
            if (var5 == 0 || var4 == 4116 && var6 >= var5) {
               break;
            }

            if (var4 != 4114 && this.playing && var5 > var6) {
               AL10.alSourcePlay(this.alSource);
            }

            Thread.sleep(20L);
         }
      }
   }

   private List<Integer> resetBuffersForStream() {
      this.cleanupOpenAlQueue();
      ArrayList var1 = new ArrayList(8);
      if (this.alBuffers != null) {
         for (int var5 : this.alBuffers) {
            var1.add(var5);
         }
      }

      return var1;
   }

   private boolean playMp3(NativeAudioPlayer.NativeTrack var1, Path var2, long var3) throws Exception {
      long var5 = 0L;
      byte[] var7 = new byte[65536];
      long var8 = Files.size(var2);

      while (this.generation == var3) {
         if (!this.active) {
            return false;
         }

         List var10 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var5;
         this.decodedMs = 0L;
         BufferedInputStream var11 = new BufferedInputStream(Files.newInputStream(var2), 32768);

         boolean var46;
         label246: {
            try {
               Bitstream var12 = new Bitstream(var11);

               try {
                  Decoder var13 = new Decoder();
                  double var14 = 0.0;
                  double var16 = 0.0;
                  int var18 = 0;
                  int var19 = 44100;
                  int var20 = 2;
                  boolean var21 = this.estimatedTotalMs > 0L;
                  int var22 = 0;

                  while (this.generation == var3 && this.active) {
                     if (this.pendingSeekMs >= 0L) {
                        var5 = this.pendingSeekMs;
                        break;
                     }

                     Header var23 = var12.readFrame();
                     if (!var21 && var23 != null) {
                        var21 = true;

                        try {
                           var46 = (int)Math.min(2147483647L, var8);
                           if (var46 > 0) {
                              long var25 = Math.round(var23.total_ms(var46));
                              if (var25 > 0L) {
                                 this.estimatedTotalMs = var25;
                                 if (var1.durationMs <= 0L) {
                                    var1.durationMs = var25;
                                 }
                              }
                           }
                        } catch (Throwable var41) {
                        }
                     }

                     if (var23 == null) {
                        if (var22 == 0 && var5 == 0L) {
                           throw new IOException("Stream MP3 tidak memiliki frame audio yang valid");
                        }

                        if (var18 > 0) {
                           this.queuePcmChunk(var7, var18, var19, var20, var3, var10);
                        }

                        if (this.pendingSeekMs >= 0L) {
                           var5 = this.pendingSeekMs;
                           break;
                        }

                        this.drainOpenAl(var3);
                        if (this.pendingSeekMs >= 0L) {
                           var5 = this.pendingSeekMs;
                           break;
                        }

                        var46 = this.generation == var3 && this.active;
                        break label246;
                     }

                     float var45 = var23.ms_per_frame();
                     if (var14 + var45 < var5) {
                        var14 += var45;
                        var12.closeFrame();
                     } else {
                        SampleBuffer var47 = (SampleBuffer)var13.decodeFrame(var23, var12);
                        var22++;
                        var19 = var13.getOutputFrequency();
                        var20 = Math.max(1, Math.min(2, var13.getOutputChannels()));
                        short[] var26 = var47.getBuffer();
                        int var27 = var47.getBufferLength();
                        if (var18 + var27 * 2 > var7.length) {
                           var7 = Arrays.copyOf(var7, Math.max(var7.length * 2, var18 + var27 * 2));
                        }

                        for (int var28 = 0; var28 < var27; var28++) {
                           short var29 = var26[var28];
                           var7[var18++] = (byte)(var29 & 0xFF);
                           var7[var18++] = (byte)(var29 >>> 8 & 0xFF);
                        }

                        var12.closeFrame();
                        var16 += var45;
                        this.decodedMs = Math.round(var16);
                        int var48 = Math.max(8192, var19 * var20 * 2 / 10);
                        if (var18 >= var48) {
                           boolean var49 = this.queuePcmChunk(var7, var18, var19, var20, var3, var10);
                           var18 = 0;
                           if (!var49) {
                              if (this.pendingSeekMs >= 0L) {
                                 var5 = this.pendingSeekMs;
                              }
                              break;
                           }
                        }
                     }
                  }
               } finally {
                  try {
                     var12.close();
                  } catch (Throwable var40) {
                  }
               }
            } catch (Throwable var43) {
               try {
                  var11.close();
               } catch (Throwable var39) {
                  var43.addSuppressed(var39);
               }

               throw var43;
            }

            var11.close();
            if (this.pendingSeekMs >= 0L) {
               var5 = this.pendingSeekMs;
            } else if (this.generation == var3 && this.active) {
               return true;
            }
            continue;
         }

         var11.close();
         return (boolean)var46;
      }

      return false;
   }

   private boolean playAacOrMp4(NativeAudioPlayer.NativeTrack var1, Path var2, String var3, long var4) throws Exception {
      if ("aac".equals(var3) && !looksLikeMp4File(var2)) {
         return this.playAdtsAac(var2, var4);
      }

      long var6 = 0L;
      byte[] var8 = new byte[65536];

      while (true) {
         RandomAccessFile var11;
         label213:
         while (true) {
            label211: {
               boolean var35;
               label210: {
                  while (this.generation == var4 && this.active) {
                     List var9 = this.resetBuffersForStream();
                     this.pendingSeekMs = -1L;
                     this.basePositionMs = var6;
                     this.decodedMs = 0L;
                     boolean var10 = false;
                     var11 = new RandomAccessFile(var2.toFile(), "r");

                     try (MP4InputStream var12 = MP4InputStream.open(var11)) {
                        MP4Container var13 = new MP4Container(var12);
                        Movie var14 = var13.getMovie();
                        if (var14 == null) {
                           throw new IOException("MP4 tidak memiliki atom movie yang valid");
                        }

                        List var15 = var14.getTracks(AudioCodec.AAC);
                        if (var15.isEmpty()) {
                           var15 = var14.getTracks(Type.AUDIO);
                        }

                        if (var15.isEmpty()) {
                           throw new IOException("No AAC audio track in MP4");
                        }

                        AudioTrack var16 = (AudioTrack)var15.get(0);
                        double var17 = var14.getDuration();
                        if (var17 > 0.0) {
                           this.estimatedTotalMs = Math.round(var17 * 1000.0);
                           if (var1.durationMs <= 0L) {
                              var1.durationMs = this.estimatedTotalMs;
                           }
                        }

                        if (var6 > 0L) {
                           var16.seek(var6 / 1000.0);
                        }

                        net.sourceforge.jaad.aac.Decoder var19 = new net.sourceforge.jaad.aac.Decoder(var16.getDecoderSpecificInfo());
                        net.sourceforge.jaad.aac.SampleBuffer var20 = new net.sourceforge.jaad.SampleBuffer();
                        var20.setBigEndian(false);
                        int var21 = 0;
                        int var22 = Math.max(8000, var16.getSampleRate());
                        int var23 = Math.max(1, Math.min(2, var16.getChannelCount()));
                        long var24 = 0L;
                        int var26 = 0;

                        while (this.generation == var4 && this.active && var16.hasMoreFrames()) {
                           if (this.pendingSeekMs >= 0L) {
                              var6 = this.pendingSeekMs;
                              var10 = true;
                              break;
                           }

                           Frame var27 = var16.readNextFrame();
                           if (var27 == null) {
                              break;
                           }

                           var19.decodeFrame(var27.getData(), var20);
                           byte[] var28 = var20.getData();
                           if (var28 != null && var28.length > 0) {
                              var26++;
                              if (var20.getSampleRate() > 0) {
                                 var22 = var20.getSampleRate();
                              }

                              if (var20.getChannels() > 0) {
                                 var23 = Math.max(1, Math.min(2, var20.getChannels()));
                              }

                              if (var21 + var28.length > var8.length) {
                                 var8 = Arrays.copyOf(var8, Math.max(var8.length * 2, var21 + var28.length));
                              }

                              System.arraycopy(var28, 0, var8, var21, var28.length);
                              var21 += var28.length;
                              var24 += var28.length / (2L * var23);
                              this.decodedMs = var24 * 1000L / var22;
                           }

                           int var29 = Math.max(8192, var22 * var23 * 2 / 10);
                           if (var21 >= var29) {
                              boolean var30 = this.queuePcmChunk(var8, var21, var22, var23, var4, var9);
                              var21 = 0;
                              if (!var30) {
                                 if (this.pendingSeekMs >= 0L) {
                                    var6 = this.pendingSeekMs;
                                    var10 = true;
                                 }
                                 break;
                              }
                           }
                        }

                        if (!var10 && this.pendingSeekMs < 0L && this.generation == var4 && this.active) {
                           if (var26 == 0 && var6 == 0L) {
                              throw new IOException("Stream MP4/AAC tidak memiliki frame audio (0 frames)");
                           }

                           if (var21 > 0) {
                              this.queuePcmChunk(var8, var21, var22, var23, var4, var9);
                           }

                           if (this.pendingSeekMs >= 0L) {
                              var6 = this.pendingSeekMs;
                              break label213;
                           }

                           this.drainOpenAl(var4);
                           if (this.pendingSeekMs >= 0L) {
                              var6 = this.pendingSeekMs;
                              break label211;
                           }

                           var35 = this.generation == var4 && this.active;
                           break label210;
                        }
                     } catch (Throwable var34) {
                        try {
                           var11.close();
                        } catch (Throwable var31) {
                           var34.addSuppressed(var31);
                        }

                        throw var34;
                     }

                     var11.close();
                     if (!var10 && this.pendingSeekMs < 0L) {
                        break;
                     }

                     if (this.pendingSeekMs >= 0L) {
                        var6 = this.pendingSeekMs;
                     }
                  }

                  return false;
               }

               var11.close();
               return var35;
            }

            var11.close();
         }

         var11.close();
      }
   }

   private boolean playAdtsAac(Path path, long generation) throws Exception {
      long seekPositionMs = this.pendingSeekMs >= 0L ? this.pendingSeekMs : 0L;

      while (this.generation == generation && this.active) {
         List<Integer> availableBuffers = this.resetBuffersForStream();
         this.basePositionMs = seekPositionMs;
         this.decodedMs = 0L;
         this.pendingSeekMs = -1L;

         byte[] pcm = new byte[65536];
         int pcmLength = 0;
         int sampleRate = 44100;
         int channels = 2;
         long sourcePositionMs = 0L;
         long decodedSamples = 0L;
         boolean restartForSeek = false;

         try (BufferedInputStream input = new BufferedInputStream(Files.newInputStream(path), 16384)) {
            ADTSDemultiplexer demultiplexer = new ADTSDemultiplexer(input);
            net.sourceforge.jaad.aac.Decoder decoder =
               new net.sourceforge.jaad.aac.Decoder(demultiplexer.getDecoderSpecificInfo());
            net.sourceforge.jaad.SampleBuffer sampleBuffer = new net.sourceforge.jaad.SampleBuffer();
            sampleBuffer.setBigEndian(false);

            while (this.generation == generation && this.active) {
               byte[] frame;
               try {
                  frame = demultiplexer.readNextFrame();
               } catch (IOException endOfStream) {
                  break;
               }

               if (frame == null) {
                  break;
               }

               decoder.decodeFrame(frame, sampleBuffer);
               byte[] decoded = sampleBuffer.getData();
               if (decoded == null || decoded.length == 0) {
                  continue;
               }

               if (sampleBuffer.getSampleRate() > 0) {
                  sampleRate = sampleBuffer.getSampleRate();
               }
               if (sampleBuffer.getChannels() > 0) {
                  channels = Math.max(1, Math.min(2, sampleBuffer.getChannels()));
               }

               if (this.pendingSeekMs >= 0L) {
                  seekPositionMs = this.pendingSeekMs;
                  restartForSeek = true;
                  break;
               }

               int frameSamples = decoded.length / (2 * channels);
               long frameDurationMs = frameSamples * 1000L / Math.max(1, sampleRate);
               if (sourcePositionMs + frameDurationMs <= seekPositionMs) {
                  sourcePositionMs += frameDurationMs;
                  continue;
               }

               int skipSamples = 0;
               if (seekPositionMs > sourcePositionMs) {
                  skipSamples = (int)Math.min(frameSamples,
                     (seekPositionMs - sourcePositionMs) * sampleRate / 1000L);
               }
               int skipBytes = Math.min(decoded.length, skipSamples * channels * 2);
               int remaining = decoded.length - skipBytes;

               if (remaining > 0) {
                  if (pcmLength + remaining > pcm.length) {
                     pcm = Arrays.copyOf(pcm, Math.max(pcm.length * 2, pcmLength + remaining));
                  }
                  System.arraycopy(decoded, skipBytes, pcm, pcmLength, remaining);
                  pcmLength += remaining;
                  decodedSamples += remaining / (2L * channels);
                  this.decodedMs = decodedSamples * 1000L / Math.max(1, sampleRate);
               }
               sourcePositionMs += frameDurationMs;

               if (pcmLength >= 16384) {
                  boolean queued = this.queuePcmChunk(
                     pcm, pcmLength, sampleRate, channels, generation, availableBuffers
                  );
                  pcmLength = 0;
                  if (!queued) {
                     if (this.pendingSeekMs >= 0L) {
                        seekPositionMs = this.pendingSeekMs;
                        restartForSeek = true;
                     }
                     break;
                  }
               }
            }
         }

         if (this.generation != generation || !this.active) {
            return false;
         }

         if (this.pendingSeekMs >= 0L) {
            seekPositionMs = this.pendingSeekMs;
            restartForSeek = true;
         }

         if (restartForSeek) {
            continue;
         }

         if (pcmLength > 0) {
            boolean queued = this.queuePcmChunk(
               pcm, pcmLength, sampleRate, channels, generation, availableBuffers
            );
            if (!queued && this.pendingSeekMs >= 0L) {
               seekPositionMs = this.pendingSeekMs;
               continue;
            }
         }

         if (this.pendingSeekMs >= 0L) {
            seekPositionMs = this.pendingSeekMs;
            continue;
         }

         this.drainOpenAl(generation);
         if (this.pendingSeekMs >= 0L) {
            seekPositionMs = this.pendingSeekMs;
            continue;
         }

         return this.generation == generation && this.active;
      }

      return false;
   }

   private boolean playOgg(Path var1, long var2) throws Exception {
      long var3 = Files.size(var1);
      if (var3 <= 0L || var3 > Integer.MAX_VALUE) {
         throw new IOException("OGG file size is not supported");
      }

      byte[] var4 = Files.readAllBytes(var1);
      ByteBuffer var5 = null;
      IntBuffer var6 = null;
      IntBuffer var7 = null;
      ShortBuffer var8 = null;

      try {
         var5 = MemoryUtil.memAlloc((int)var3);
         var6 = MemoryUtil.memAllocInt(1);
         var7 = MemoryUtil.memAllocInt(1);
         var5.put(var4);
         var5.flip();
         var8 = STBVorbis.stb_vorbis_decode_memory(var5, var6, var7);
         if (var8 == null) {
            throw new IOException("STBVorbis decode failed");
         }

         int var9 = Math.max(1, Math.min(2, var6.get(0)));
         int var10 = Math.max(8000, var7.get(0));
         return this.playShortBufferLoop(var8, var10, var9, var2);
      } finally {
         if (var5 != null) {
            MemoryUtil.memFree(var5);
         }

         if (var6 != null) {
            MemoryUtil.memFree(var6);
         }

         if (var7 != null) {
            MemoryUtil.memFree(var7);
         }

         if (var8 != null) {
            MemoryUtil.memFree(var8);
         }
      }
   }

   private boolean playShortBufferLoop(ShortBuffer var1, int var2, int var3, long var4) throws InterruptedException {
      int var6 = var1.limit();
      int var7 = var2 * var3 * 2;
      if (var7 > 0) {
         this.estimatedTotalMs = var6 * 2L * 1000L / var7;
         if (this.activeTrack != null && this.activeTrack.durationMs <= 0L) {
            this.activeTrack.durationMs = this.estimatedTotalMs;
         }
      }

      int var8 = Math.max(4096, var2 * var3 / 10);
      byte[] var9 = new byte[var8 * 2];
      long var10 = 0L;

      while (this.generation == var4 && this.active) {
         List var12 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var10;
         this.decodedMs = 0L;
         int var13 = (int)(var10 * var2 * var3 / 1000L);
         var13 -= var13 % var3;
         var13 = Math.max(0, Math.min(var6, var13));
         int var14 = var13;

         while (true) {
            if (var13 < var6 && this.generation == var4 && this.active) {
               int var15 = Math.min(var8, var6 - var13);

               for (int var16 = 0; var16 < var15; var16++) {
                  short var17 = var1.get(var13 + var16);
                  var9[var16 * 2] = (byte)(var17 & 0xFF);
                  var9[var16 * 2 + 1] = (byte)(var17 >>> 8 & 0xFF);
               }

               if (this.queuePcmChunk(var9, var15 * 2, var2, var3, var4, var12)) {
                  var13 += var15;
                  this.decodedMs = (var13 - var14) * 1000L / Math.max(1, var2 * var3);
                  continue;
               }

               if (this.pendingSeekMs < 0L) {
                  return false;
               }

               var10 = this.pendingSeekMs;
            }

            if (this.pendingSeekMs >= 0L) {
               var10 = this.pendingSeekMs;
            } else {
               this.drainOpenAl(var4);
               if (this.pendingSeekMs < 0L) {
                  return this.generation == var4 && this.active;
               }

               var10 = this.pendingSeekMs;
            }
            break;
         }
      }

      return false;
   }

   private boolean playWav(Path path, long generation) throws Exception {
      try (RandomAccessFile input = new RandomAccessFile(path.toFile(), "r")) {
         if (input.length() < 44L || input.readInt() != 0x52494646) {
            throw new IOException("Invalid WAV RIFF header");
         }

         readWavU32(input);
         if (input.readInt() != 0x57415645) {
            throw new IOException("Invalid WAV signature");
         }

         int audioFormat = 0;
         int sourceChannels = 0;
         int sampleRate = 0;
         int blockAlign = 0;
         int bitsPerSample = 0;
         long dataOffset = -1L;
         long dataLength = 0L;

         while (input.getFilePointer() + 8L <= input.length()) {
            int chunkId = input.readInt();
            long chunkLength = readWavU32(input);
            long chunkStart = input.getFilePointer();
            long chunkEnd = Math.min(input.length(), chunkStart + chunkLength);

            if (chunkId == 0x666D7420) {
               if (chunkLength < 16L) {
                  throw new IOException("Invalid WAV fmt chunk");
               }

               audioFormat = readWavU16(input);
               sourceChannels = readWavU16(input);
               sampleRate = (int)readWavU32(input);
               readWavU32(input);
               blockAlign = readWavU16(input);
               bitsPerSample = readWavU16(input);

               if (audioFormat == 0xFFFE && chunkLength >= 40L) {
                  input.seek(chunkStart + 24L);
                  audioFormat = readWavU16(input);
               }
            } else if (chunkId == 0x64617461) {
               dataOffset = chunkStart;
               dataLength = Math.min(chunkLength, input.length() - chunkStart);
            }

            input.seek(chunkEnd + (chunkLength & 1L));
            if (audioFormat != 0 && dataOffset >= 0L) {
               break;
            }
         }

         if (dataOffset < 0L || sourceChannels < 1 || sourceChannels > 8 || sampleRate < 8000
            || sampleRate > 192000 || blockAlign < sourceChannels * Math.max(1, bitsPerSample / 8)
            || !((audioFormat == 1 && (bitsPerSample == 8 || bitsPerSample == 16 || bitsPerSample == 24 || bitsPerSample == 32))
               || (audioFormat == 3 && bitsPerSample == 32))) {
            throw new IOException("Unsupported WAV encoding");
         }

         int outputChannels = Math.min(2, sourceChannels);
         int bytesPerSample = bitsPerSample / 8;
         long totalFrames = dataLength / blockAlign;
         this.estimatedTotalMs = totalFrames * 1000L / sampleRate;
         if (this.activeTrack != null && this.activeTrack.durationMs <= 0L) {
            this.activeTrack.durationMs = this.estimatedTotalMs;
         }

         long seekMs = 0L;
         while (this.generation == generation && this.active) {
            List<Integer> buffers = this.resetBuffersForStream();
            this.pendingSeekMs = -1L;
            this.basePositionMs = seekMs;
            this.decodedMs = 0L;

            long firstFrame = Math.min(totalFrames, seekMs * sampleRate / 1000L);
            input.seek(dataOffset + firstFrame * blockAlign);
            long playedFrames = 0L;
            int maxFrames = Math.max(1024, 8192 / blockAlign);
            byte[] source = new byte[maxFrames * blockAlign];
            byte[] pcm = new byte[maxFrames * outputChannels * 2];

            while (this.generation == generation && this.active && firstFrame + playedFrames < totalFrames) {
               if (this.pendingSeekMs >= 0L) {
                  break;
               }

               int framesToRead = (int)Math.min(maxFrames, totalFrames - firstFrame - playedFrames);
               int sourceBytes = framesToRead * blockAlign;
               input.readFully(source, 0, sourceBytes);
               int outputIndex = 0;

               for (int frame = 0; frame < framesToRead; frame++) {
                  int frameOffset = frame * blockAlign;
                  for (int channel = 0; channel < outputChannels; channel++) {
                     int sampleOffset = frameOffset + channel * bytesPerSample;
                     int sample;
                     if (audioFormat == 3) {
                        int raw = (source[sampleOffset] & 255)
                           | (source[sampleOffset + 1] & 255) << 8
                           | (source[sampleOffset + 2] & 255) << 16
                           | source[sampleOffset + 3] << 24;
                        float value = Float.intBitsToFloat(raw);
                        if (!Float.isFinite(value)) value = 0.0F;
                        sample = Math.round(Math.max(-1.0F, Math.min(1.0F, value)) * 32767.0F);
                     } else if (bitsPerSample == 8) {
                        sample = ((source[sampleOffset] & 255) - 128) << 8;
                     } else if (bitsPerSample == 16) {
                        sample = (short)((source[sampleOffset] & 255) | source[sampleOffset + 1] << 8);
                     } else if (bitsPerSample == 24) {
                        int value = (source[sampleOffset] & 255)
                           | (source[sampleOffset + 1] & 255) << 8
                           | source[sampleOffset + 2] << 16;
                        sample = value >> 8;
                     } else {
                        int value = (source[sampleOffset] & 255)
                           | (source[sampleOffset + 1] & 255) << 8
                           | (source[sampleOffset + 2] & 255) << 16
                           | source[sampleOffset + 3] << 24;
                        sample = value >> 16;
                     }

                     pcm[outputIndex++] = (byte)(sample & 255);
                     pcm[outputIndex++] = (byte)(sample >> 8 & 255);
                  }
               }

               if (!this.queuePcmChunk(pcm, outputIndex, sampleRate, outputChannels, generation, buffers)) {
                  if (this.pendingSeekMs >= 0L) break;
                  return false;
               }

               playedFrames += framesToRead;
               this.decodedMs = playedFrames * 1000L / sampleRate;
            }

            if (this.pendingSeekMs >= 0L) {
               seekMs = this.pendingSeekMs;
            } else {
               this.drainOpenAl(generation);
               if (this.pendingSeekMs < 0L) {
                  return this.generation == generation && this.active;
               }
               seekMs = this.pendingSeekMs;
            }
         }
      }

      return false;
   }

   private static int readWavU16(RandomAccessFile input) throws IOException {
      return input.readUnsignedByte() | input.readUnsignedByte() << 8;
   }

   private static long readWavU32(RandomAccessFile input) throws IOException {
      return (long)input.readUnsignedByte()
         | (long)input.readUnsignedByte() << 8
         | (long)input.readUnsignedByte() << 16
         | (long)input.readUnsignedByte() << 24;
   }

   private static String requireHttpUrl(String value) throws IOException {
      if (value == null || value.isBlank()) {
         throw new IOException("URL stream kosong");
      }

      URL url = new URL(value);
      String protocol = url.getProtocol();
      if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) {
         throw new IOException("Unsupported stream protocol");
      }

      return url.toString();
   }

   private NativeAudioPlayer.StreamFile downloadToTempFile(String var1, long var2, long var4) throws IOException {
      if (var1 != null && !var1.isBlank()) {
         if (var1.startsWith("file:")) {
            Path var44 = Path.of(URI.create(var1));
            Path var45 = Files.createTempFile("lyricszymu_audio_", ".tmp");

            try {
               Files.copy(var44, var45, StandardCopyOption.REPLACE_EXISTING);
               return new NativeAudioPlayer.StreamFile(var45, detectFormat(var45));
            } catch (Throwable var39) {
               try {
                  Files.deleteIfExists(var45);
               } catch (Throwable var38) {
               }

               if (var39 instanceof IOException) {
                  throw (IOException)var39;
               } else {
                  throw new IOException(var39);
               }
            }
         } else {
            String var6 = requireHttpUrl(var1);

            for (int var7 = 0; var7 < 6; var7++) {
               if (this.generation != var4 || !this.active || Thread.currentThread().isInterrupted()) {
                  throw new IOException("Unduhan dibatalkan");
               }

               HttpURLConnection var8 = (HttpURLConnection)new URL(var6).openConnection();
               var8.setInstanceFollowRedirects(false);
               var8.setConnectTimeout(12000);
               var8.setReadTimeout(25000);
               var8.setRequestProperty(
                  "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
               );
               var8.setRequestProperty("Accept", "*/*");

               try {
                  int var9 = var8.getResponseCode();
                  if (var9 < 300 || var9 >= 400) {
                     if (var9 >= 400) {
                        throw new IOException("HTTP " + var9);
                     }

                     long var46 = var8.getContentLengthLong();
                     if (var46 > var2) {
                        throw new IOException("Audio stream too large");
                     }

                     String var12 = var8.getContentType();
                     Path var13 = Files.createTempFile("lyricszymu_audio_", ".tmp");
                     byte[] var14 = new byte[32];
                     int var15 = 0;
                     long var16 = 0L;

                     try (
                        InputStream var18 = var8.getInputStream();
                        BufferedOutputStream var19 = new BufferedOutputStream(Files.newOutputStream(var13), 16384);
                     ) {
                        byte[] var20 = new byte[8192];

                        int var21;
                        while ((var21 = var18.read(var20)) >= 0) {
                           if (this.generation != var4 || !this.active || Thread.currentThread().isInterrupted()) {
                              throw new IOException("Unduhan dibatalkan");
                           }

                           if (var21 != 0) {
                              if (var15 < var14.length) {
                                 int var22 = Math.min(var21, var14.length - var15);
                                 System.arraycopy(var20, 0, var14, var15, var22);
                                 var15 += var22;
                              }

                              var16 += var21;
                              if (var16 > var2) {
                                 throw new IOException("Audio stream too large");
                              }

                              var19.write(var20, 0, var21);
                           }
                        }

                        if (var16 <= 0L) {
                           throw new IOException("Stream audio kosong");
                        }

                        if (var15 >= 4 && (var14[0] == 60 || var14[0] == 123 && var14[1] == 34)) {
                           throw new IOException("Server returned non-audio payload");
                        }

                        var19.flush();
                        String var47 = var6 + (var12 != null ? " " + var12 : "");
                        String var23 = detectFormat(var47, Arrays.copyOf(var14, var15));
                        return new NativeAudioPlayer.StreamFile(var13, var23);
                     } catch (Throwable var42) {
                        try {
                           Files.deleteIfExists(var13);
                        } catch (Throwable var35) {
                        }

                        if (var42 instanceof IOException) {
                           throw (IOException)var42;
                        }

                        throw new IOException(var42);
                     }
                  }

                  String var10 = var8.getHeaderField("Location");
                  var8.disconnect();
                  if (var10 == null || var10.isBlank()) {
                     throw new IOException("Empty redirect");
                  }

                  var6 = requireHttpUrl(new URL(new URL(var6), var10).toString());
               } finally {
                  var8.disconnect();
               }
            }

            throw new IOException("Too many redirects");
         }
      } else {
         throw new IOException("URL stream kosong");
      }
   }

   public static byte[] downloadBytes(String var0, int var1) throws IOException {
      if (var0 != null && var0.startsWith("file:")) {
         return Files.readAllBytes(Path.of(URI.create(var0)));
      }

      String var2 = var0;
      int var3 = 0;

      while (var3 < 6) {
         HttpURLConnection var4 = (HttpURLConnection)new URL(var2).openConnection();
         var4.setInstanceFollowRedirects(false);
         var4.setConnectTimeout(10000);
         var4.setReadTimeout(25000);
         var4.setRequestProperty(
            "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
         );
         var4.setRequestProperty("Accept", "*/*");
         int var5 = var4.getResponseCode();
         if (var5 >= 300 && var5 < 400) {
            String var20 = var4.getHeaderField("Location");
            var4.disconnect();
            if (var20 != null && !var20.isBlank()) {
               var2 = new URL(new URL(var2), var20).toString();
               var3++;
               continue;
            }

            throw new IOException("Empty redirect");
         }

         if (var5 >= 400) {
            var4.disconnect();
            throw new IOException("HTTP " + var5);
         }

         try (InputStream var6 = var4.getInputStream()) {
            ByteArrayOutputStream var7 = new ByteArrayOutputStream(Math.min(65536, var1));
            byte[] var8 = new byte[8192];
            int var10 = 0;

            int var9;
            while ((var9 = var6.read(var8)) >= 0) {
               var10 += var9;
               if (var10 > var1) {
                  throw new IOException("Audio stream too large");
               }

               var7.write(var8, 0, var9);
            }

            byte[] var11 = var7.toByteArray();
            if (var11.length >= 4 && (var11[0] == 60 || var11[0] == 123 && var11[1] == 34)) {
               throw new IOException("Server returned non-audio payload");
            }

            return var11;
         } finally {
            var4.disconnect();
         }
      }

      throw new IOException("Too many redirects");
   }

   private static String extensionOf(String var0) {
      int var1 = var0.lastIndexOf(46);
      return var1 >= 0 ? var0.substring(var1 + 1) : "";
   }

   private static String detectFormat(Path var0) {
      int var1 = 0;
      byte[] var2 = new byte[16];

      int var4;
      try (InputStream var3 = Files.newInputStream(var0)) {
         while (var1 < var2.length && (var4 = var3.read(var2, var1, var2.length - var1)) >= 0) {
            var1 += var4;
         }
      } catch (Throwable var8) {
      }

      return detectFormat(var0.getFileName().toString(), var1 == var2.length ? var2 : Arrays.copyOf(var2, var1));
   }

   private static String detectFormat(String var0, byte[] var1) {
      if (var1 != null) {
         if (looksLikeMp4(var1)) {
            return "m4a";
         }

         if (looksLikeOgg(var1)) {
            return "ogg";
         }

         if (var1.length >= 12 && var1[0] == 82 && var1[1] == 73 && var1[2] == 70 && var1[3] == 70) {
            return "wav";
         }

         if (var1.length >= 3 && var1[0] == 73 && var1[1] == 68 && var1[2] == 51) {
            return "mp3";
         }

         if (var1.length >= 2 && (var1[0] & 255) == 255 && (var1[1] & 246) == 240) {
            return "aac";
         }
      }

      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      if (var2.contains(".m4a") || var2.contains(".mp4") || var2.contains("mime=audio%2fmp4") || var2.contains("mime=audio/mp4")) {
         return "m4a";
      } else if (var2.contains(".ogg") || var2.contains("mime=audio%2fogg")) {
         return "ogg";
      } else {
         return var2.contains(".wav") ? "wav" : "mp3";
      }
   }

   private static boolean looksLikeMp4File(Path var0) {
      try (InputStream var1 = Files.newInputStream(var0)) {
         byte[] var2 = new byte[12];
         int var3 = var1.readNBytes(var2, 0, 12);
         return var3 >= 12 && looksLikeMp4(var2);
      } catch (Throwable var7) {
         return false;
      }
   }

   private static boolean looksLikeMp4(byte[] var0) {
      return var0.length >= 12 && var0[4] == 102 && var0[5] == 116 && var0[6] == 121 && var0[7] == 112;
   }

   private static boolean looksLikeOgg(byte[] var0) {
      return var0.length >= 4 && var0[0] == 79 && var0[1] == 103 && var0[2] == 103 && var0[3] == 83;
   }

   public static byte[] extractMp3CoverArt(Path var0) {
      try (BufferedInputStream var1 = new BufferedInputStream(Files.newInputStream(var0), 8192)) {
         byte[] var2 = var1.readNBytes(10);
         if (var2.length < 10 || var2[0] != 73 || var2[1] != 68 || var2[2] != 51) {
            return null;
         }

         int var3 = var2[3] & 255;
         int var4 = (var2[6] & 127) << 21 | (var2[7] & 127) << 14 | (var2[8] & 127) << 7 | var2[9] & 127;
         byte[] var5 = var1.readNBytes(Math.min(var4, 524288));
         int var6 = 0;

         while (var6 + 10 < var5.length) {
            String var7 = new String(var5, var6, 4);
            if (var7.charAt(0) == 0) {
               return null;
            }

            int var8 = var3 == 4
               ? (var5[var6 + 4] & 127) << 21 | (var5[var6 + 5] & 127) << 14 | (var5[var6 + 6] & 127) << 7 | var5[var6 + 7] & 127
               : (var5[var6 + 4] & 255) << 24 | (var5[var6 + 5] & 255) << 16 | (var5[var6 + 6] & 255) << 8 | var5[var6 + 7] & 0xFF;
            var6 += 10;
            if (var8 <= 0 || var6 + var8 > var5.length) {
               return null;
            }

            if ("APIC".equals(var7)) {
               for (int var9 = var6; var9 + 4 < var6 + var8; var9++) {
                  boolean var10 = (var5[var9] & 255) == 255 && (var5[var9 + 1] & 255) == 216 && (var5[var9 + 2] & 255) == 255;
                  boolean var11 = (var5[var9] & 255) == 137 && var5[var9 + 1] == 80 && var5[var9 + 2] == 78 && var5[var9 + 3] == 71;
                  if (var10 || var11) {
                     int var12 = var6 + var8 - var9;
                     byte[] var13 = new byte[var12];
                     System.arraycopy(var5, var9, var13, 0, var12);
                     return var13;
                  }
               }
            }

            var6 += var8;
         }

         return null;
      } catch (Throwable var17) {
         return null;
      }
   }


   private static Object invokeMusicHub(String name, Class<?>[] parameterTypes, Object... arguments) {
      try {
         Class<?> hub = Class.forName("Dev.lyricszymu.media.NativeMusicHub");
         return hub.getMethod(name, parameterTypes).invoke(null, arguments);
      } catch (ReflectiveOperationException | LinkageError unavailable) {
         return null;
      }
   }

   private static byte[] fetchCoverForQuery(String query) {
      Object value = invokeMusicHub("fetchCoverForQuery", new Class<?>[]{String.class}, query);
      return value instanceof byte[] bytes ? bytes : null;
   }

   private static void resolveFullAudio(NativeTrack track) {
      invokeMusicHub("resolveFullAudio", new Class<?>[]{NativeTrack.class}, track);
   }

   private static String resolveYoutubeAudioUrl(String videoId, String artist, String title, NativeTrack track) {
      Object value = invokeMusicHub("resolveYoutubeAudioUrl",
              new Class<?>[]{String.class, String.class, String.class, NativeTrack.class},
              videoId, artist, title, track);
      return value instanceof String text ? text : null;
   }

   private static String resolveFallbackAudioUrl(String artist, String title, NativeTrack track) {
      Object value = invokeMusicHub("resolveFallbackAudioUrl",
              new Class<?>[]{String.class, String.class, NativeTrack.class}, artist, title, track);
      return value instanceof String text ? text : null;
   }

   public static final class NativeTrack {
      public final String id;
      public final String platform;
      public final String title;
      public final String artist;
      public final String album;
      public volatile long durationMs;
      public volatile String streamUrl;
      public volatile Path localPath;
      public final String coverUrl;
      public final String externalUrl;
      public final String spotifyUri;
      public final String ytVideoId;
      public volatile boolean preview;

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
         this.id = var1 == null ? "" : var1;
         this.platform = var2 != null && !var2.isBlank() ? var2 : "Spotify";
         this.title = var3 == null ? "" : var3.trim();
         this.artist = var4 == null ? "" : var4.trim();
         this.album = var5 == null ? "" : var5.trim();
         this.durationMs = Math.max(0L, var6);
         this.streamUrl = var8 == null ? "" : var8;
         this.localPath = var9;
         this.coverUrl = var10 == null ? "" : var10;
         this.externalUrl = var11 == null ? "" : var11;
         this.spotifyUri = var12 == null ? "" : var12;
         this.ytVideoId = var13 == null ? "" : var13;
         this.preview = var14;
      }

      public String key() {
         return (this.platform + "|" + this.artist + "|" + this.title).toLowerCase(Locale.ROOT);
      }
   }

   private record StreamFile(Path path, String format) {
   }
}
