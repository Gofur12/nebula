package com.soundify.sound.replacement;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioFormat.Encoding;

final class WaveAudioDecoder {
   private static final int[] DEFAULT_COEFF2 = new int[]{0, -256, 0, 64, 0, -208, -232};
   private static final int[] ADAPTATION_TABLE = new int[]{230, 230, 230, 230, 307, 409, 512, 614, 768, 614, 512, 409, 307, 230, 230, 230};
   private static final int[] DEFAULT_COEFF1 = new int[]{256, 512, 0, 192, 240, 460, 392};
   private static final int WAVE_FORMAT_EXTENSIBLE = 65534;
   private static final int WAVE_FORMAT_IEEE_FLOAT = 3;
   private static final int WAVE_FORMAT_MS_ADPCM = 2;
   private static final int WAVE_FORMAT_PCM = 1;

   private static short[] readFloat32(byte[] var0) {
      ByteBuffer var1 = ByteBuffer.wrap(var0).order(ByteOrder.LITTLE_ENDIAN);
      short[] var2 = new short[var0.length / 4];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = floatToSample(var1.getFloat());
      }

      return var2;
   }

   private static DecodedAudioData toSigned16(WaveAudioDecoder.WaveFormat var0, short[] var1) {
      int var2 = var0.channels;
      short[] var3 = var2 > 2 ? downmixToMono(var1, var2) : var1;
      int var4 = var2 > 2 ? 1 : var2;
      byte[] var5 = new byte[var3.length * 2];

      for (int var6 = 0; var6 < var3.length; var6++) {
         var5[var6 * 2] = (byte)(var3[var6] & 0xFF);
         var5[var6 * 2 + 1] = (byte)(var3[var6] >> 8 & 0xFF);
      }

      AudioFormat var7 = new AudioFormat(Encoding.PCM_SIGNED, var0.sampleRate, 16, var4, var4 * 2, var0.sampleRate, false);
      return new DecodedAudioData(var7, var5);
   }

   private static short decodeNibble(WaveAudioDecoder.ChannelState var0, int var1) {
      int var2 = var1 >= 8 ? var1 - 16 : var1;
      int var3 = (var0.sample1 * var0.coeff1 + var0.sample2 * var0.coeff2) / 256;
      int var4 = clampSample(var3 + var2 * var0.delta);
      var0.sample2 = var0.sample1;
      var0.sample1 = (short)var4;
      var0.delta = clampDelta(ADAPTATION_TABLE[var1] * var0.delta / 256);
      return var0.sample1;
   }

   static DecodedAudioData decode(Path var0) throws IOException {
      ByteBuffer var1 = ByteBuffer.wrap(Files.readAllBytes(var0)).order(ByteOrder.LITTLE_ENDIAN);
      if (var1.remaining() >= 12 && "RIFF".equals(readFourCc(var1))) {
         var1.getInt();
         if (!"WAVE".equals(readFourCc(var1))) {
            throw new IOException("Unsupported wave file header");
         }

         WaveAudioDecoder.WaveFormat var2 = null;
         byte[] var3 = null;
         Integer var4 = null;

         while (var1.remaining() >= 8) {
            String var5 = readFourCc(var1);
            int var6 = var1.getInt();
            if (var6 < 0 || var6 > var1.remaining()) {
               throw new IOException("Invalid wave chunk size");
            }

            int var7 = var1.position();
            ByteBuffer var8 = var1.slice().order(ByteOrder.LITTLE_ENDIAN);
            var8.limit(var6);
            switch (var5) {
               case "fmt ":
                  var2 = parseFormat(var8);
                  break;
               case "fact":
                  if (var8.remaining() >= 4) {
                     var4 = var8.getInt();
                  }
                  break;
               case "data":
                  var3 = new byte[var8.remaining()];
                  var8.get(var3);
            }

            var1.position(var7 + var6 + (var6 & 1));
         }

         if (var2 != null && var3 != null) {
            return switch (var2.formatTag) {
               case 1 -> decodePcm(var2, var3);
               case 2 -> decodeMsAdpcm(var2, var3, var4);
               case 3 -> decodeIeeeFloat(var2, var3);
               default -> throw new IOException("Unsupported wave format tag: " + var2.formatTag);
            };
         } else {
            throw new IOException("Missing wave format or data chunk");
         }
      } else {
         throw new IOException("Unsupported wave file header");
      }
   }

   private static DecodedAudioData decodeMsAdpcm(WaveAudioDecoder.WaveFormat var0, byte[] var1, Integer var2) throws IOException {
      if (var0.channels >= 1 && var0.channels <= 2) {
         if (var0.bitsPerSample == 4 && var0.blockAlign > 0 && var0.samplesPerBlock > 0) {
            int[] var3 = var0.coeff1.length == 0 ? DEFAULT_COEFF1 : var0.coeff1;
            int[] var4 = var0.coeff2.length == 0 ? DEFAULT_COEFF2 : var0.coeff2;
            ByteBuffer var5 = ByteBuffer.wrap(var1).order(ByteOrder.LITTLE_ENDIAN);
            ByteArrayOutputStream var6 = new ByteArrayOutputStream();
            int var7 = var2 != null && var2 > 0 ? var2 : Integer.MAX_VALUE;
            int var8 = 0;
            int var9 = var0.channels * 7;

            label104:
            while (var5.remaining() >= var9 && var8 < var7) {
               int var10 = Math.min(var0.blockAlign, var5.remaining());
               int var11 = var5.position() + var10;
               WaveAudioDecoder.ChannelState[] var12 = new WaveAudioDecoder.ChannelState[var0.channels];
               int[] var13 = new int[var0.channels];

               for (int var14 = 0; var14 < var0.channels; var14++) {
                  var13[var14] = Byte.toUnsignedInt(var5.get());
               }

               for (int var20 = 0; var20 < var0.channels; var20++) {
                  int var15 = var13[var20];
                  if (var15 < 0 || var15 >= var3.length || var15 >= var4.length) {
                     throw new IOException("Unsupported MS ADPCM predictor index: " + var15);
                  }

                  var12[var20] = new WaveAudioDecoder.ChannelState(var3[var15], var4[var15]);
                  var12[var20].delta = clampDelta(var5.getShort());
               }

               for (int var21 = 0; var21 < var0.channels; var21++) {
                  var12[var21].sample1 = var5.getShort();
               }

               for (int var22 = 0; var22 < var0.channels; var22++) {
                  var12[var22].sample2 = var5.getShort();
               }

               writeFrame(var6, var12, true);
               if (++var8 < var7) {
                  writeFrame(var6, var12, false);
                  var8++;
                  int var23 = 2;

                  while (true) {
                     if (var5.position() < var11 && var23 < var0.samplesPerBlock && var8 < var7) {
                        int var25 = Byte.toUnsignedInt(var5.get());
                        if (var0.channels != 1) {
                           short var16 = decodeNibble(var12[0], var25 >>> 4);
                           short var17 = decodeNibble(var12[1], var25 & 15);
                           writeSample(var6, var16);
                           writeSample(var6, var17);
                           var8++;
                           var23++;
                           continue;
                        }

                        writeSample(var6, decodeNibble(var12[0], var25 >>> 4));
                        var8++;
                        if (++var23 < var0.samplesPerBlock && var8 < var7) {
                           writeSample(var6, decodeNibble(var12[0], var25 & 15));
                           var8++;
                           var23++;
                           continue;
                        }
                     }

                     var5.position(var11);
                     continue label104;
                  }
               }
               break;
            }

            AudioFormat var19 = new AudioFormat(Encoding.PCM_SIGNED, var0.sampleRate, 16, var0.channels, var0.channels * 2, var0.sampleRate, false);
            return new DecodedAudioData(var19, var6.toByteArray());
         } else {
            throw new IOException("Invalid MS ADPCM wave metadata");
         }
      } else {
         throw new IOException("Unsupported MS ADPCM channel count: " + var0.channels);
      }
   }

   private static short[] downmixToMono(short[] var0, int var1) {
      int var2 = var0.length / var1;
      short[] var3 = new short[var2];

      for (int var4 = 0; var4 < var2; var4++) {
         short var5 = 0;

         for (int var6 = 0; var6 < var1; var6++) {
            var5 += var0[var4 * var1 + var6];
         }

         var3[var4] = (short)clampSample(var5 / var1);
      }

      return var3;
   }

   private static int clampSample(int var0) {
      return Math.max(-32768, Math.min(32767, var0));
   }

   private static String readFourCc(ByteBuffer var0) throws IOException {
      if (var0.remaining() < 4) {
         throw new IOException("Unexpected end of wave file");
      }

      byte[] var1 = new byte[4];
      var0.get(var1);
      return new String(var1, StandardCharsets.US_ASCII);
   }

   private static void writeFrame(ByteArrayOutputStream var0, WaveAudioDecoder.ChannelState[] var1, boolean var2) {
      for (WaveAudioDecoder.ChannelState var6 : var1) {
         writeSample(var0, var2 ? var6.sample2 : var6.sample1);
      }
   }

   private static short[] readSigned16(byte[] var0) {
      ByteBuffer var1 = ByteBuffer.wrap(var0).order(ByteOrder.LITTLE_ENDIAN);
      short[] var2 = new short[var0.length / 2];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = var1.getShort();
      }

      return var2;
   }

   private WaveAudioDecoder() {
   }

   private static DecodedAudioData decodePcm(WaveAudioDecoder.WaveFormat var0, byte[] var1) throws IOException {
      requireDecodableChannels(var0);

      short[] var2 = switch (var0.bitsPerSample) {
         case 8 -> readUnsigned8(var1);
         case 16 -> readSigned16(var1);
         case 24 -> readSigned24(var1);
         case 32 -> readSigned32(var1);
         default -> throw new IOException("Unsupported PCM bits per sample: " + var0.bitsPerSample);
      };
      return toSigned16(var0, var2);
   }

   private static void writeSample(ByteArrayOutputStream var0, short var1) {
      var0.write(var1 & 255);
      var0.write(var1 >>> 8 & 0xFF);
   }

   private static short[] readSigned32(byte[] var0) {
      ByteBuffer var1 = ByteBuffer.wrap(var0).order(ByteOrder.LITTLE_ENDIAN);
      short[] var2 = new short[var0.length / 4];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = (short)(var1.getInt() >> 16);
      }

      return var2;
   }

   private static int parseExtensibleFormatTag(ByteBuffer var0, int var1) throws IOException {
      if (var1 >= 22 && var0.remaining() >= 22) {
         var0.getShort();
         var0.getInt();
         return Short.toUnsignedInt(var0.getShort());
      } else {
         throw new IOException("Invalid extensible wave format chunk");
      }
   }

   private static int clampDelta(int var0) {
      return Math.max(16, var0);
   }

   private static WaveAudioDecoder.WaveFormat parseFormat(ByteBuffer var0) throws IOException {
      if (var0.remaining() < 16) {
         throw new IOException("Invalid wave format chunk");
      }

      WaveAudioDecoder.WaveFormat var1 = new WaveAudioDecoder.WaveFormat();
      var1.formatTag = Short.toUnsignedInt(var0.getShort());
      var1.channels = Short.toUnsignedInt(var0.getShort());
      var1.sampleRate = var0.getInt();
      var0.getInt();
      var1.blockAlign = Short.toUnsignedInt(var0.getShort());
      var1.bitsPerSample = Short.toUnsignedInt(var0.getShort());
      if (var0.remaining() >= 2) {
         int var2 = Short.toUnsignedInt(var0.getShort());
         if (var1.formatTag == 65534) {
            var1.formatTag = parseExtensibleFormatTag(var0, var2);
            return var1;
         }

         if (var1.formatTag == 2 && var2 >= 4 && var0.remaining() >= 4) {
            var1.samplesPerBlock = Short.toUnsignedInt(var0.getShort());
            int var3 = Short.toUnsignedInt(var0.getShort());
            int var4 = Math.min(var3, var0.remaining() / 4);
            var1.coeff1 = new int[var4];
            var1.coeff2 = new int[var4];

            for (int var5 = 0; var5 < var4; var5++) {
               var1.coeff1[var5] = var0.getShort();
               var1.coeff2[var5] = var0.getShort();
            }
         }
      }

      return var1;
   }

   private static short[] readUnsigned8(byte[] var0) {
      short[] var1 = new short[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = (short)(Byte.toUnsignedInt(var0[var2]) - 128 << 8);
      }

      return var1;
   }

   private static short floatToSample(float var0) {
      return Float.isNaN(var0) ? 0 : (short)clampSample(Math.round(var0 * 32767.0F));
   }

   private static DecodedAudioData decodeIeeeFloat(WaveAudioDecoder.WaveFormat var0, byte[] var1) throws IOException {
      requireDecodableChannels(var0);

      short[] var2 = switch (var0.bitsPerSample) {
         case 32 -> readFloat32(var1);
         case 64 -> readFloat64(var1);
         default -> throw new IOException("Unsupported IEEE float bits per sample: " + var0.bitsPerSample);
      };
      return toSigned16(var0, var2);
   }

   private static void requireDecodableChannels(WaveAudioDecoder.WaveFormat var0) throws IOException {
      if (var0.channels < 1) {
         throw new IOException("Unsupported channel count: " + var0.channels);
      }
   }

   private static short[] readFloat64(byte[] var0) {
      ByteBuffer var1 = ByteBuffer.wrap(var0).order(ByteOrder.LITTLE_ENDIAN);
      short[] var2 = new short[var0.length / 8];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = floatToSample((float)var1.getDouble());
      }

      return var2;
   }

   private static short[] readSigned24(byte[] var0) {
      short[] var1 = new short[var0.length / 3];

      for (int var2 = 0; var2 < var1.length; var2++) {
         int var3 = var2 * 3;
         int var4 = Byte.toUnsignedInt(var0[var3]) | Byte.toUnsignedInt(var0[var3 + 1]) << 8 | var0[var3 + 2] << 16;
         var1[var2] = (short)(var4 >> 8);
      }

      return var1;
   }

   private static final class ChannelState {
      private short sample1;
      private int delta;
      private final int coeff1;
      private final int coeff2;
      private short sample2;

      private ChannelState(int var1, int var2) {
         this.coeff1 = var1;
         this.coeff2 = var2;
      }
   }

   private static final class WaveFormat {
      private int sampleRate;
      private int[] coeff1 = new int[0];
      private int channels;
      private int samplesPerBlock;
      private int formatTag;
      private int bitsPerSample;
      private int blockAlign;
      private int[] coeff2 = new int[0];
   }
}
