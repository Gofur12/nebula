package dev.nebulamusicmusic.media.android;

import java.util.ArrayDeque;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import org.lwjgl.openal.AL10;
import org.lwjgl.system.MemoryUtil;

/** Where 16-bit stereo PCM goes: javax.sound on PC, Minecraft's OpenAL on Android. */
public interface AudioOut {
   /** Accepts up to len bytes without blocking for long; returns how many were taken. */
   int write(byte[] pcm, int off, int len);

   void pause();

   void resume();

   /** Frames that have actually been heard. */
   long positionFrames();

   boolean finished(long totalFrames);

   /** Silences at once; safe from any thread. */
   void abort();

   /** Releases the device; called by the audio thread. */
   void close();

   static AudioOut open(boolean openAl, int sampleRate) throws Exception {
      return openAl ? new OpenAl(sampleRate) : new JavaSound(sampleRate);
   }

   final class JavaSound implements AudioOut {
      private final SourceDataLine line;

      JavaSound(int sampleRate) throws Exception {
         AudioFormat format = new AudioFormat(sampleRate, 16, 2, true, false);
         this.line = AudioSystem.getSourceDataLine(format);
         this.line.open(format, sampleRate);
         this.line.start();
      }

      @Override
      public int write(byte[] pcm, int off, int len) {
         return this.line.write(pcm, off, len);
      }

      @Override
      public void pause() {
         this.line.stop();
      }

      @Override
      public void resume() {
         this.line.start();
      }

      @Override
      public long positionFrames() {
         return this.line.getLongFramePosition();
      }

      @Override
      public boolean finished(long totalFrames) {
         return this.line.getLongFramePosition() >= totalFrames;
      }

      @Override
      public void abort() {
         this.line.flush();
         this.line.close();
      }

      @Override
      public void close() {
         this.line.close();
      }
   }

   final class OpenAl implements AudioOut {
      private static final int BUFFERS = 16;
      private final int sampleRate;
      private final int source;
      private final int[] buffers = new int[BUFFERS];
      private final ArrayDeque<Integer> free = new ArrayDeque<>();
      private final ArrayDeque<int[]> queued = new ArrayDeque<>();
      private ByteBuffer scratch = MemoryUtil.memAlloc(8192);
      private long played;
      private long pending;
      private long lastPosition;
      private volatile boolean paused;
      private volatile boolean aborted;
      private boolean closed;

      OpenAl(int sampleRate) {
         this.sampleRate = sampleRate;
         this.source = AL10.alGenSources();
         if (this.source == 0 || AL10.alGetError() != AL10.AL_NO_ERROR) {
            MemoryUtil.memFree(this.scratch);
            throw new IllegalStateException("OpenAL tidak siap");
         }

         AL10.alSourcei(this.source, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
         for (int i = 0; i < BUFFERS; i++) {
            this.buffers[i] = AL10.alGenBuffers();
            this.free.add(this.buffers[i]);
         }
      }

      private void reclaim() {
         for (int n = AL10.alGetSourcei(this.source, AL10.AL_BUFFERS_PROCESSED); n > 0 && !this.queued.isEmpty(); n--) {
            this.free.add(AL10.alSourceUnqueueBuffers(this.source));
            int frames = this.queued.remove()[0];
            this.played += frames;
            this.pending -= frames;
         }
      }

      private void keepPlaying() {
         if (!this.paused && !this.aborted && !this.queued.isEmpty()
            && AL10.alGetSourcei(this.source, AL10.AL_SOURCE_STATE) != AL10.AL_PLAYING) {
            AL10.alSourcePlay(this.source);
         }
      }

      @Override
      public synchronized int write(byte[] pcm, int off, int len) {
         if (this.closed || this.aborted) {
            return 0;
         }

         this.reclaim();
         Integer buffer = this.free.poll();
         if (buffer == null) {
            this.keepPlaying();
            return 0;
         }

         if (this.scratch.capacity() < len) {
            this.scratch = MemoryUtil.memRealloc(this.scratch, len);
         }

         this.scratch.clear();
         this.scratch.put(pcm, off, len).flip();
         AL10.alBufferData(buffer, AL10.AL_FORMAT_STEREO16, this.scratch, this.sampleRate);
         AL10.alSourceQueueBuffers(this.source, buffer);
         this.queued.add(new int[]{len / 4});
         this.pending += len / 4;
         this.keepPlaying();
         return len;
      }

      @Override
      public synchronized void pause() {
         this.paused = true;
         if (!this.closed) {
            AL10.alSourcePause(this.source);
         }
      }

      @Override
      public synchronized void resume() {
         this.paused = false;
         if (!this.closed) {
            this.keepPlaying();
         }
      }

      @Override
      public synchronized long positionFrames() {
         if (this.closed) {
            return this.lastPosition;
         }

         this.reclaim();
         long offset = AL10.alGetSourcei(this.source, AL11_SAMPLE_OFFSET);
         // some Android drivers count the offset from the start of the stream instead of the queue
         long position = offset > this.pending ? offset : this.played + offset;
         position = Math.max(this.played, Math.min(this.played + this.pending, position));
         this.lastPosition = Math.max(this.lastPosition, position);
         return this.lastPosition;
      }

      private static final int AL11_SAMPLE_OFFSET = 0x1025;

      @Override
      public synchronized boolean finished(long totalFrames) {
         if (this.closed || this.aborted) {
            return true;
         }

         this.reclaim();
         this.keepPlaying();
         return this.queued.isEmpty();
      }

      @Override
      public synchronized void abort() {
         this.aborted = true;
         if (!this.closed) {
            AL10.alSourceStop(this.source);
         }
      }

      @Override
      public synchronized void close() {
         if (!this.closed) {
            this.closed = true;
            AL10.alSourceStop(this.source);
            AL10.alSourcei(this.source, AL10.AL_BUFFER, 0);
            AL10.alDeleteSources(this.source);
            for (int buffer : this.buffers) {
               AL10.alDeleteBuffers(buffer);
            }

            AL10.alGetError();
            MemoryUtil.memFree(this.scratch);
         }
      }
   }
}
