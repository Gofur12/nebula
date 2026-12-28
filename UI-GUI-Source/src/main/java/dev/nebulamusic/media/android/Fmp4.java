package dev.nebulamusicmusic.media.android;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Fragmented MP4 (YouTube audio) demuxer. */
final class Fmp4 {
   private static final class Fmp4MoovInfo {
      byte[] audioSpecificConfig;
      long timescale;
      int trexDefaultDur;
      int trexDefaultSize;
   }

   record Fmp4ParseResult(byte[] audioSpecificConfig, long timescale, List<Fmp4Sample> samples) {
   }

   record Fmp4Sample(long fileOffset, int size, int durationTicks) {
   }

   static boolean hasMoofBox(Path var0) {
      try (RandomAccessFile var1 = new RandomAccessFile(var0.toFile(), "r")) {
         long var2 = var1.length();
         long var4 = 0L;
         byte[] var6 = new byte[16];

         while (var4 + 8L <= var2) {
            var1.seek(var4);
            var1.readFully(var6, 0, 8);
            long var7 = (long)(var6[0] & 0xFF) << 24 | (long)(var6[1] & 0xFF) << 16 | (long)(var6[2] & 0xFF) << 8 | var6[3] & 0xFF;
            String var9 = new String(var6, 4, 4, StandardCharsets.ISO_8859_1);
            if (var7 == 1L && var4 + 16L <= var2) {
               var1.readFully(var6, 8, 8);
               var7 = (long)(var6[8] & 0xFF) << 56
                  | (long)(var6[9] & 0xFF) << 48
                  | (long)(var6[10] & 0xFF) << 40
                  | (long)(var6[11] & 0xFF) << 32
                  | (long)(var6[12] & 0xFF) << 24
                  | (long)(var6[13] & 0xFF) << 16
                  | (long)(var6[14] & 0xFF) << 8
                  | var6[15] & 0xFF;
            } else if (var7 == 0L) {
               var7 = var2 - var4;
            }

            if ("moof".equals(var9)) {
               return true;
            }

            if (var7 < 8L || var4 + var7 > var2) {
               break;
            }

            var4 += var7;
         }
      } catch (Throwable var13) {
      }

      return false;
   }

   static Fmp4ParseResult parseFragmentedMp4(Path var0) throws IOException {
      byte[] var1 = null;
      long var2 = 44100L;
      int var4 = 1024;
      int var5 = 0;
      ArrayList var6 = new ArrayList();

      try (RandomAccessFile var7 = new RandomAccessFile(var0.toFile(), "r")) {
         long var8 = var7.length();
         long var10 = 0L;
         byte[] var12 = new byte[16];

         while (var10 + 8L <= var8) {
            var7.seek(var10);
            var7.readFully(var12, 0, 8);
            long var13 = (long)(var12[0] & 0xFF) << 24 | (long)(var12[1] & 0xFF) << 16 | (long)(var12[2] & 0xFF) << 8 | var12[3] & 0xFF;
            byte var15 = 8;
            String var16 = new String(var12, 4, 4, StandardCharsets.ISO_8859_1);
            if (var13 == 1L && var10 + 16L <= var8) {
               var7.readFully(var12, 8, 8);
               var13 = (long)(var12[8] & 0xFF) << 56
                  | (long)(var12[9] & 0xFF) << 48
                  | (long)(var12[10] & 0xFF) << 40
                  | (long)(var12[11] & 0xFF) << 32
                  | (long)(var12[12] & 0xFF) << 24
                  | (long)(var12[13] & 0xFF) << 16
                  | (long)(var12[14] & 0xFF) << 8
                  | var12[15] & 0xFF;
               var15 = 16;
            } else if (var13 == 0L) {
               var13 = var8 - var10;
            }

            if (var13 < var15 || var10 + var13 > var8) {
               break;
            }

            if ("moov".equals(var16) && var13 <= 4194304L) {
               byte[] var21 = new byte[(int)var13];
               var7.seek(var10);
               var7.readFully(var21);
               Fmp4MoovInfo var18 = parseMoovInfo(var21, var15, var21.length);
               if (var18.audioSpecificConfig != null) {
                  var1 = var18.audioSpecificConfig;
               }

               if (var18.timescale > 0L) {
                  var2 = var18.timescale;
               }

               if (var18.trexDefaultDur > 0) {
                  var4 = var18.trexDefaultDur;
               }

               if (var18.trexDefaultSize > 0) {
                  var5 = var18.trexDefaultSize;
               }
            } else if ("moof".equals(var16) && var13 <= 4194304L) {
               byte[] var17 = new byte[(int)var13];
               var7.seek(var10);
               var7.readFully(var17);
               parseMoofSamples(var17, var15, var17.length, var10, var10 + var13 + 8L, var4, var5, var6);
            }

            var10 += var13;
         }
      }

      return new Fmp4ParseResult(var1, var2, var6);
   }

   private static Fmp4MoovInfo parseMoovInfo(byte[] var0, int var1, int var2) {
      Fmp4MoovInfo var3 = new Fmp4MoovInfo();
      walkMoovBoxes(var0, var1, var2, var3, new long[]{0L});
      return var3;
   }

   private static void walkMoovBoxes(byte[] var0, int var1, int var2, Fmp4MoovInfo var3, long[] var4) {
      int var5 = var1;

      while (var5 + 8 <= var2) {
         int var6 = readS32BE(var0, var5);
         if (var6 < 8 || var5 + var6 > var2) {
            break;
         }

         String var7 = new String(var0, var5 + 4, 4, StandardCharsets.ISO_8859_1);
         int var8 = var5 + 8;
         int var9 = var5 + var6;
         if ("trak".equals(var7)) {
            long[] var10 = new long[]{0L};
            walkMoovBoxes(var0, var8, var9, var3, var10);
         } else if (!"mdia".equals(var7) && !"minf".equals(var7) && !"stbl".equals(var7) && !"mvex".equals(var7)) {
            if ("mdhd".equals(var7) && var8 + 20 <= var9) {
               int var16 = var0[var8] & 255;
               int var17 = var16 == 1 ? var8 + 20 : var8 + 12;
               if (var17 + 4 <= var9) {
                  long var12 = readU32BE(var0, var17);
                  if (var12 > 0L) {
                     var4[0] = var12;
                  }
               }
            } else if ("trex".equals(var7) && var8 + 20 <= var9) {
               int var15 = readS32BE(var0, var8 + 12);
               int var11 = readS32BE(var0, var8 + 16);
               if (var15 > 0) {
                  var3.trexDefaultDur = var15;
               }

               if (var11 > 0) {
                  var3.trexDefaultSize = var11;
               }
            } else if ("stsd".equals(var7) && var8 + 8 < var9) {
               walkMoovBoxes(var0, var8 + 8, var9, var3, var4);
            } else if ("mp4a".equals(var7) && var8 + 28 < var9) {
               walkMoovBoxes(var0, var8 + 28, var9, var3, var4);
               if (var3.audioSpecificConfig != null && var4[0] > 0L) {
                  var3.timescale = var4[0];
               }
            } else if ("esds".equals(var7) && var8 + 4 < var9) {
               byte[] var14 = extractEsdsAudioSpecificConfig(var0, var8 + 4, var9);
               if (var14 != null && var14.length >= 2) {
                  var3.audioSpecificConfig = var14;
                  if (var4[0] > 0L) {
                     var3.timescale = var4[0];
                  }
               }
            }
         } else {
            walkMoovBoxes(var0, var8, var9, var3, var4);
         }

         var5 += var6;
      }
   }

   private static byte[] extractEsdsAudioSpecificConfig(byte[] var0, int var1, int var2) {
      int var9 = var1;

      while (var9 + 2 <= var2) {
         int var4 = var0[var9++] & 255;
         int var5 = 0;

         for (int var6 = 0; var6 < 4 && var9 < var2; var6++) {
            int var7 = var0[var9++] & 255;
            var5 = var5 << 7 | var7 & 127;
            if ((var7 & 128) == 0) {
               break;
            }
         }

         if (var5 < 0 || var9 + var5 > var2) {
            break;
         }

         if (var4 == 3) {
            if (var9 + 3 > var2) {
               break;
            }

            var9 += 2;
            int var10 = var0[var9++] & 255;
            if ((var10 & 128) != 0) {
               var9 += 2;
            }

            if ((var10 & 64) != 0 && var9 < var2) {
               var9 += 1 + (var0[var9] & 255);
            }

            if ((var10 & 32) != 0) {
               var9 += 2;
            }
         } else if (var4 == 4) {
            if (var9 + 13 > var2) {
               break;
            }

            var9 += 13;
         } else {
            if (var4 == 5) {
               return Arrays.copyOfRange(var0, var9, var9 + var5);
            }

            var9 += var5;
         }
      }

      return null;
   }

   private static void parseMoofSamples(
      byte[] var0, int var1, int var2, long var3, long var5, int var7, int var8, List<Fmp4Sample> var9
   ) {
      int var10 = var1;

      while (var10 + 8 <= var2) {
         int var11 = readS32BE(var0, var10);
         if (var11 < 8 || var10 + var11 > var2) {
            break;
         }

         String var12 = new String(var0, var10 + 4, 4, StandardCharsets.ISO_8859_1);
         if ("traf".equals(var12)) {
            parseTrafSamples(var0, var10 + 8, var10 + var11, var3, var5, var7, var8, var9);
         }

         var10 += var11;
      }
   }

   private static void parseTrafSamples(
      byte[] var0, int var1, int var2, long var3, long var5, int var7, int var8, List<Fmp4Sample> var9
   ) {
      long var10 = var3;
      boolean var12 = false;
      int var13 = var7;
      int var14 = var8;
      int var15 = var1;
      long var16 = var5;

      while (var15 + 8 <= var2) {
         int var18 = readS32BE(var0, var15);
         if (var18 < 8 || var15 + var18 > var2) {
            break;
         }

         String var19 = new String(var0, var15 + 4, 4, StandardCharsets.ISO_8859_1);
         int var20 = var15 + 8;
         int var21 = var15 + var18;
         if ("tfhd".equals(var19) && var20 + 8 <= var21) {
            int var30 = readU24BE(var0, var20 + 1);
            int var31 = var20 + 8;
            if ((var30 & 1) != 0 && var31 + 8 <= var21) {
               var10 = readS64BE(var0, var31);
               var12 = true;
               var16 = var10;
               var31 += 8;
            } else if ((var30 & 131072) != 0) {
               var10 = var3;
               var12 = true;
               var16 = var10;
            }

            if ((var30 & 2) != 0) {
               var31 += 4;
            }

            if ((var30 & 8) != 0 && var31 + 4 <= var21) {
               var13 = readS32BE(var0, var31);
               var31 += 4;
            }

            if ((var30 & 16) != 0 && var31 + 4 <= var21) {
               var14 = readS32BE(var0, var31);
               var31 += 4;
            }
         } else if ("trun".equals(var19) && var20 + 8 <= var21) {
            int var22 = readU24BE(var0, var20 + 1);
            int var23 = readS32BE(var0, var20 + 4);
            int var24 = var20 + 8;
            long var25 = var16;
            if ((var22 & 1) != 0 && var24 + 4 <= var21) {
               int var27 = readS32BE(var0, var24);
               var25 = (var12 ? var10 : var3) + var27;
               var24 += 4;
            }

            if ((var22 & 4) != 0) {
               var24 += 4;
            }

            for (int var33 = 0; var33 < var23 && var24 <= var21; var33++) {
               int var28 = var13;
               int var29 = var14;
               if ((var22 & 256) != 0 && var24 + 4 <= var21) {
                  var28 = readS32BE(var0, var24);
                  var24 += 4;
               }

               if ((var22 & 512) != 0 && var24 + 4 <= var21) {
                  var29 = readS32BE(var0, var24);
                  var24 += 4;
               }

               if ((var22 & 1024) != 0) {
                  var24 += 4;
               }

               if ((var22 & 2048) != 0) {
                  var24 += 4;
               }

               var9.add(new Fmp4Sample(var25, var29, var28));
               var25 += Math.max(0, var29);
            }

            var16 = var25;
         }

         var15 += var18;
      }
   }

   private static int readU24BE(byte[] var0, int var1) {
      return (var0[var1] & 0xFF) << 16 | (var0[var1 + 1] & 0xFF) << 8 | var0[var1 + 2] & 0xFF;
   }

   private static int readS32BE(byte[] var0, int var1) {
      return (var0[var1] & 0xFF) << 24 | (var0[var1 + 1] & 0xFF) << 16 | (var0[var1 + 2] & 0xFF) << 8 | var0[var1 + 3] & 0xFF;
   }

   private static long readU32BE(byte[] var0, int var1) {
      return readS32BE(var0, var1) & 4294967295L;
   }

   private static long readS64BE(byte[] var0, int var1) {
      return (long)(var0[var1] & 0xFF) << 56
         | (long)(var0[var1 + 1] & 0xFF) << 48
         | (long)(var0[var1 + 2] & 0xFF) << 40
         | (long)(var0[var1 + 3] & 0xFF) << 32
         | (long)(var0[var1 + 4] & 0xFF) << 24
         | (long)(var0[var1 + 5] & 0xFF) << 16
         | (long)(var0[var1 + 6] & 0xFF) << 8
         | var0[var1 + 7] & 0xFF;
   }

}
