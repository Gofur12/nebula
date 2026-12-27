package dev.nebulamusicmusic.media.android;

import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Bitstream;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Header;
import dev.nebulamusicmusic.lib.jaad.SampleBuffer;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4Container;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.api.AudioTrack;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Frame;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Type;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryUtil;

/** Decodes an audio file to 16-bit little-endian stereo PCM, one frame at a time. */
public abstract class Decoder implements AutoCloseable {
   private byte[] pending = new byte[0];
   private int used;
   protected int rate = 44100;

   /** Next decoded frame as stereo PCM, or null at the end. */
   protected abstract byte[] frame() throws Exception;

   @Override
   public void close() throws IOException {
   }

   /** Valid after the first read. */
   public final int sampleRate() {
      return this.rate;
   }

   /** Fills buf as far as the file allows and returns the byte count, 0 at the end. */
   public final int read(byte[] buf) throws Exception {
      int filled = 0;
      while (filled < buf.length) {
         if (this.used == this.pending.length) {
            byte[] next = this.frame();
            if (next == null) {
               break;
            }

            this.pending = next;
            this.used = 0;
         }

         int n = Math.min(buf.length - filled, this.pending.length - this.used);
         System.arraycopy(this.pending, this.used, buf, filled, n);
         this.used += n;
         filled += n;
      }

      return filled;
   }

   public static Decoder open(Path file) throws Exception {
      byte[] head;
      try (InputStream in = Files.newInputStream(file)) {
         head = in.readNBytes(12);
      }

      if (head.length >= 12 && head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') {
         return Fmp4.hasMoofBox(file) ? new Fragmented(file) : new Mp4(file);
      }

      if (head.length >= 4 && head[0] == 'O' && head[1] == 'g' && head[2] == 'g') {
         return new Ogg(file);
      }

      if (head.length >= 4 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F') {
         return new Wav(file);
      }

      if (file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".aac")) {
         throw new IOException("File .aac mentah belum didukung, pakai m4a/mp3");
      }

      return new Mp3(file);
   }

   static byte[] stereo(byte[] pcm, int channels) throws IOException {
      if (channels == 2) {
         return pcm;
      }

      if (channels < 1) {
         throw new IOException("Jumlah channel tidak valid");
      }

      // mono is doubled; surround keeps the first two channels
      int frames = pcm.length / (channels * 2);
      byte[] out = new byte[frames * 4];
      for (int i = 0; i < frames; i++) {
         int left = i * channels * 2;
         int right = channels == 1 ? left : left + 2;
         out[i * 4] = pcm[left];
         out[i * 4 + 1] = pcm[left + 1];
         out[i * 4 + 2] = pcm[right];
         out[i * 4 + 3] = pcm[right + 1];
      }

      return out;
   }

   private abstract static class Aac extends Decoder {
      private dev.nebulamusicmusic.lib.jaad.aac.Decoder aac;
      private final SampleBuffer out = new SampleBuffer();
      private int errors;

      void configure(byte[] config) throws Exception {
         this.aac = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(config);
         this.out.setBigEndian(false);
      }

      abstract byte[] packet() throws Exception;

      @Override
      protected byte[] frame() throws Exception {
         byte[] packet;
         while ((packet = this.packet()) != null) {
            try {
               this.aac.decodeFrame(packet, this.out);
               this.errors = 0;
            } catch (Exception e) {
               if (++this.errors > 8) {
                  throw e;
               }

               continue;
            }

            this.rate = this.out.getSampleRate();
            return stereo(this.out.getData().clone(), this.out.getChannels());
         }

         return null;
      }
   }

   private static final class Fragmented extends Aac {
      private final RandomAccessFile file;
      private final List<Fmp4.Fmp4Sample> samples;
      private int index;

      Fragmented(Path path) throws Exception {
         Fmp4.Fmp4ParseResult parsed = Fmp4.parseFragmentedMp4(path);
         if (parsed.audioSpecificConfig() == null || parsed.samples().isEmpty()) {
            throw new IOException("File audio rusak (fMP4)");
         }

         this.samples = parsed.samples();
         this.configure(parsed.audioSpecificConfig());
         this.file = new RandomAccessFile(path.toFile(), "r");
      }

      @Override
      byte[] packet() throws IOException {
         if (this.index >= this.samples.size()) {
            return null;
         }

         Fmp4.Fmp4Sample sample = this.samples.get(this.index++);
         byte[] data = new byte[sample.size()];
         this.file.seek(sample.fileOffset());
         this.file.readFully(data);
         return data;
      }

      @Override
      public void close() throws IOException {
         this.file.close();
      }
   }

   private static final class Mp4 extends Aac {
      private final RandomAccessFile file;
      private final AudioTrack track;

      Mp4(Path path) throws Exception {
         this.file = new RandomAccessFile(path.toFile(), "r");
         MP4Container container = new MP4Container(MP4InputStream.open(this.file));
         var tracks = container.getMovie().getTracks(Type.AUDIO);
         if (tracks.isEmpty()) {
            this.file.close();
            throw new IOException("Tidak ada track audio");
         }

         this.track = (AudioTrack)tracks.get(0);
         this.configure(this.track.getDecoderSpecificInfo().getData());
      }

      @Override
      byte[] packet() throws Exception {
         if (!this.track.hasMoreFrames()) {
            return null;
         }

         Frame frame = this.track.readNextFrame();
         return frame == null ? null : frame.getData();
      }

      @Override
      public void close() throws IOException {
         this.file.close();
      }
   }

   private static final class Mp3 extends Decoder {
      private final InputStream in;
      private final Bitstream stream;
      private final dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Decoder decoder =
         new dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Decoder();

      Mp3(Path path) throws IOException {
         this.in = new BufferedInputStream(Files.newInputStream(path), 32768);
         this.stream = new Bitstream(this.in);
      }

      @Override
      protected byte[] frame() throws Exception {
         Header header = this.stream.readFrame();
         if (header == null) {
            return null;
         }

         var out = (dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.SampleBuffer)this.decoder.decodeFrame(header, this.stream);
         byte[] pcm = new byte[out.getBufferLength() * 2];
         ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(out.getBuffer(), 0, out.getBufferLength());
         this.rate = out.getSampleFrequency();
         this.stream.closeFrame();
         return stereo(pcm, out.getChannelCount());
      }

      @Override
      public void close() throws IOException {
         this.in.close();
      }
   }

   private static final class Ogg extends Decoder {
      private final ShortBuffer pcm;
      private final int channels;

      Ogg(Path path) throws IOException {
         IntBuffer channelOut = MemoryUtil.memAllocInt(1);
         IntBuffer rateOut = MemoryUtil.memAllocInt(1);
         try {
            this.pcm = STBVorbis.stb_vorbis_decode_filename(path.toString(), channelOut, rateOut);
            if (this.pcm == null) {
               throw new IOException("File OGG tidak bisa dibaca");
            }

            this.channels = channelOut.get(0);
            this.rate = rateOut.get(0);
         } finally {
            MemoryUtil.memFree(channelOut);
            MemoryUtil.memFree(rateOut);
         }
      }

      @Override
      protected byte[] frame() throws IOException {
         int shorts = Math.min(this.pcm.remaining(), 4096 * this.channels);
         if (shorts <= 0) {
            return null;
         }

         byte[] out = new byte[shorts * 2];
         for (int i = 0; i < shorts; i++) {
            short s = this.pcm.get();
            out[i * 2] = (byte)s;
            out[i * 2 + 1] = (byte)(s >> 8);
         }

         return stereo(out, this.channels);
      }

      @Override
      public void close() {
         MemoryUtil.memFree(this.pcm);
      }
   }

   /** 16-bit PCM WAV only. */
   private static final class Wav extends Decoder {
      private final InputStream in;
      private int channels;
      private long remaining;

      Wav(Path path) throws IOException {
         this.in = new BufferedInputStream(Files.newInputStream(path));
         this.in.skipNBytes(12);
         while (true) {
            byte[] header = this.in.readNBytes(8);
            if (header.length < 8) {
               throw new IOException("WAV rusak");
            }

            ByteBuffer h = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
            String id = new String(header, 0, 4);
            long size = h.getInt(4) & 0xFFFFFFFFL;
            if (id.equals("data")) {
               if (this.channels == 0) {
                  throw new IOException("WAV rusak");
               }

               this.remaining = size;
               return;
            }

            if (id.equals("fmt ") && size >= 16L && size < 1024L) {
               ByteBuffer f = ByteBuffer.wrap(this.in.readNBytes((int)size)).order(ByteOrder.LITTLE_ENDIAN);
               this.channels = f.getShort(2);
               this.rate = f.getInt(4);
               if (f.getShort(14) != 16) {
                  throw new IOException("Cuma WAV 16-bit yang didukung");
               }

               this.in.skipNBytes(size & 1L);
            } else {
               this.in.skipNBytes(size + (size & 1L));
            }
         }
      }

      @Override
      protected byte[] frame() throws IOException {
         byte[] data = this.in.readNBytes((int)Math.min(this.remaining, 4096L * this.channels * 2));
         this.remaining -= data.length;
         return data.length < this.channels * 2 ? null : stereo(data, this.channels);
      }

      @Override
      public void close() throws IOException {
         this.in.close();
      }
   }
}
