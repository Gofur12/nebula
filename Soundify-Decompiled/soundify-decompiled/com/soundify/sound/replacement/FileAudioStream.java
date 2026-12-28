package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.AudioFormat.Encoding;
import javazoom.spi.mpeg.sampled.convert.MpegFormatConversionProvider;
import javazoom.spi.mpeg.sampled.file.MpegAudioFileReader;
import net.minecraft.class_4234;
import org.lwjgl.BufferUtils;

final class FileAudioStream implements class_4234 {
   private int pcmOffset;
   private final int frameSize;
   private final byte[] pcmData;
   private final AudioFormat format;
   private final AudioInputStream sourceStream;
   private final AudioInputStream decodedStream;

   public AudioFormat method_19719() {
      return this.format;
   }

   private static AudioInputStream decodeMpegToPcm(AudioFormat var0, AudioInputStream var1) {
      try {
         MpegFormatConversionProvider var2 = new MpegFormatConversionProvider();
         if (var2.isConversionSupported(var0, var1.getFormat())) {
            return var2.getAudioInputStream(var0, var1);
         }
      } catch (RuntimeException | LinkageError var3) {
      }

      return null;
   }

   private static void closeQuietly(AudioInputStream var0, AudioInputStream var1) {
      try {
         if (var0 != null && var0 != var1) {
            var0.close();
         }
      } catch (IOException var4) {
      }

      try {
         if (var1 != null) {
            var1.close();
         }
      } catch (IOException var3) {
      }
   }

   private ByteBuffer readFromMemory(int var1) {
      if (this.pcmOffset >= this.pcmData.length) {
         return BufferUtils.createByteBuffer(0);
      }

      int var2 = Math.max(this.frameSize, var1 - var1 % this.frameSize);
      int var3 = this.pcmData.length - this.pcmOffset;
      int var4 = Math.min(var3, var2);
      int var5 = var4 - var4 % this.frameSize;
      if (var5 <= 0) {
         return BufferUtils.createByteBuffer(0);
      }

      ByteBuffer var6 = BufferUtils.createByteBuffer(var5);
      var6.put(this.pcmData, this.pcmOffset, var5);
      var6.flip();
      this.pcmOffset += var5;
      return var6;
   }

   private static AudioInputStream decodeToPcm(AudioInputStream var0) {
      AudioFormat var1 = var0.getFormat();
      int var2 = Math.max(1, Math.min(var1.getChannels(), 2));
      float var3 = var1.getSampleRate() > 0.0F ? var1.getSampleRate() : 44100.0F;
      AudioFormat var4 = new AudioFormat(Encoding.PCM_SIGNED, var3, 16, var2, var2 * 2, var3, false);
      if (AudioSystem.isConversionSupported(var4, var1)) {
         return AudioSystem.getAudioInputStream(var4, var0);
      }

      AudioInputStream var5 = decodeMpegToPcm(var4, var0);
      return var5 == null ? var0 : var5;
   }

   FileAudioStream(Path var1) throws IOException {
      AudioInputStream var2 = null;
      AudioInputStream var3 = null;
      AudioFormat var4 = null;
      byte[] var5 = null;
      String var6 = null;

      try {
         var2 = openSourceStream(var1);
         var3 = decodeToPcm(var2);
         var4 = var3.getFormat();
         if (!isSupportedPcmFormat(var4)) {
            var6 = "unsupported decoded audio format: " + var4;
            var4 = null;
         }
      } catch (UnsupportedAudioFileException var10) {
         var6 = "no audio decoder accepted the file";
      } catch (IOException | RuntimeException var11) {
         var6 = "audio decoder failed: " + var11;
      }

      if (var4 == null) {
         closeQuietly(var3, var2);
         var2 = null;
         var3 = null;

         DecodedAudioData var7;
         try {
            var7 = WaveAudioDecoder.decode(var1);
         } catch (IOException var9) {
            throw new IOException(var6 + " (" + var9.getMessage() + ")", var9);
         }

         var4 = var7.format();
         var5 = var7.pcmData();
      }

      this.sourceStream = var2;
      this.decodedStream = var3;
      this.format = var4;
      this.frameSize = Math.max(1, var4.getFrameSize());
      this.pcmData = var5;
   }

   public void close() throws IOException {
      if (this.decodedStream != null || this.sourceStream != null) {
         try {
            if (this.decodedStream != this.sourceStream && this.decodedStream != null) {
               this.decodedStream.close();
            }
         } finally {
            if (this.sourceStream != null) {
               this.sourceStream.close();
            }
         }
      }
   }

   private static AudioInputStream openMpegStream(Path var0) {
      try {
         return new MpegAudioFileReader().getAudioInputStream(var0.toFile());
      } catch (UnsupportedAudioFileException | IOException | RuntimeException | LinkageError var2) {
         return null;
      }
   }

   private static AudioInputStream openSourceStream(Path var0) throws UnsupportedAudioFileException, IOException {
      try {
         return AudioSystem.getAudioInputStream(var0.toFile());
      } catch (UnsupportedAudioFileException var3) {
         AudioInputStream var2 = openMpegStream(var0);
         if (var2 == null) {
            throw var3;
         } else {
            return var2;
         }
      }
   }

   public ByteBuffer method_19720(int var1) throws IOException {
      if (this.pcmData != null) {
         return this.readFromMemory(var1);
      }

      int var2 = Math.max(this.frameSize, var1 - var1 % this.frameSize);
      byte[] var3 = new byte[var2];
      int var4 = this.decodedStream.read(var3, 0, var2);
      if (var4 <= 0) {
         return BufferUtils.createByteBuffer(0);
      }

      int var5 = var4 - var4 % this.frameSize;
      if (var5 <= 0) {
         return BufferUtils.createByteBuffer(0);
      }

      ByteBuffer var6 = BufferUtils.createByteBuffer(var5);
      var6.put(var3, 0, var5);
      var6.flip();
      return var6;
   }

   private static boolean isSupportedPcmFormat(AudioFormat var0) {
      return var0.getChannels() >= 1
         && var0.getChannels() <= 2
         && (var0.getEncoding() == Encoding.PCM_SIGNED || var0.getEncoding() == Encoding.PCM_UNSIGNED)
         && (var0.getSampleSizeInBits() == 8 || var0.getSampleSizeInBits() == 16);
   }
}
