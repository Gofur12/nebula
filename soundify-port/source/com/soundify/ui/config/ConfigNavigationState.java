package com.soundify.ui.config;

import com.soundify.security.NetworkUtils;
import java.lang.runtime.ObjectMethods;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Random;
import java.util.Set;

record ConfigNavigationState(
   boolean libraryTab,
   boolean profilesTab,
   boolean settingsTab,
   int categoryIndex,
   int rightScroll,
   int sidebarScroll,
   String searchQuery,
   Map<String, String> categoryQueries,
   Map<String, Integer> categoryScrolls,
   Set<String> filters
) {
   private static int BjDwRHsTC9;
   private transient int 3Ro2IFcgFA;
   private static long Ꮸ;

   public Set<String> filters(int var1) {
      int var4 = 8176 ^ 1832337653 ^ 8926 ^ 1933562865 ^ 27196 ^ 245486681 ^ var1;
      var4 = 931200228 >>> "\u0000\u0000".length() ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (24369L ^ 8113405713805190080L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (24369L ^ 8113405713805190080L)) {
            if (var10001 == (31630 ^ -31631)) {
               return this.filters;
            }

            var10001 = 21514 ^ -1149085924;
         }
      }
   }

   public static String kpwfqwllrh(byte[] var0, byte[] var1, int var2) {
      while (true) {
         long var20;
         int var10001 = (var20 = Ꮸ - (14397L ^ 3517772211529214300L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
         if (Ꮸ != (14397L ^ 3517772211529214300L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               String var10000 = Integer.toString(var2);
               long var17 = Ꮸ;

               while (true) {
                  switch ((int)var17) {
                     case -634998756:
                     default:
                        byte[] var3 = var10000.getBytes();

                        for (int var4 = 25296 ^ 25296; var4 < var0.length; var4 += 16082 ^ 16083) {
                           byte var6 = var0[var4];
                           int var12 = var4 % var3.length;
                           byte var10 = var3[var12];
                           int var7 = var6 ^ var10;
                           var0[var4] = (byte)var7;
                           byte var8 = var0[var4];
                           int var13 = var4 % var1.length;
                           byte var11 = var1[var13];
                           int var9 = var8 ^ var11;
                           var0[var4] = (byte)var9;
                        }

                        while (true) {
                           long var21;
                           int var14 = (var21 = Ꮸ - (2256L ^ -8941947900541408030L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                           if (Ꮸ != (2256L ^ -8941947900541408030L)) {
                              if (var14 == (18757 ^ 18756)) {
                                 String var5 = new String;

                                 while (true) {
                                    long var22;
                                    int var10002 = (var22 = Ꮸ - (32698L ^ -3003376534544497042L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                    if (Ꮸ != (32698L ^ -3003376534544497042L)) {
                                       if (var10002 == (19124 ^ 19125)) {
                                          while (true) {
                                             long var23;
                                             int var10003 = (var23 = Ꮸ - (28468L ^ -3885666668070665610L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                             if (Ꮸ != (28468L ^ -3885666668070665610L)) {
                                                if (var10003 == (31596 ^ 31597)) {
                                                   var5./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var5));
                                                }

                                                var10003 = 8857 ^ 143616598;
                                             }
                                          }
                                       }

                                       var10002 = 4109 ^ -542864589;
                                    }
                                 }
                              }

                              int var15 = 16044 ^ -2003300218;
                           }
                        }
                     case -594126838:
                        var17 = (11485L ^ -7692465549838640304L) / (28717L ^ -3051346827823287151L);
                  }
               }
            }

            var10001 = 8042 ^ 1202182894;
         }
      }
   }

   public Map<String, String> categoryQueries(int var1) {
      int var4 = -1626820392 >>> "\u0000\u0000".length() ^ -230900120 >>> "\u0000\u0000".length() ^ 5713 ^ 245475380 ^ var1;
      var4 = 2005714004 >>> "\u0000\u0000".length() ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1353456476:
               var10001 = 8209L ^ -2314740257404767098L;
               break;
            case -1040997844:
               var10001 = 25528L ^ -8437603535100177198L;
               break;
            case -634998756:
            default:
               return this.categoryQueries;
         }

         var10001 /= 1886156698513215008L >>> "\u0000\u0000".length();
      }
   }

   public int categoryIndex(int var1) {
      int var4 = -1385907724 >>> "\u0000\u0000".length() ^ 30463 ^ 2010336362 ^ 981924244 >>> "\u0000\u0000".length() ^ var1;
      var4 = 1683 ^ 1557206558 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -659919075:
               var10001 = (22129L ^ 3700816203117053140L) / (417L ^ -8172737742050515244L);
               break;
            case -634998756:
            default:
               return this.categoryIndex;
         }
      }
   }

   public boolean settingsTab(int var1) {
      int var4 = 31556 ^ 908701834 ^ 28116 ^ 2067274704 ^ 15601 ^ 245465748 ^ var1;
      var4 = 26755 ^ 1188162817 ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (-4436417699492036964L >>> "\u0000\u0000".length())) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == (1978 ^ 1979)) {
               return this.settingsTab;
            }

            var10001 = -751989332 >>> "\u0000\u0000".length();
         }
      }
   }

   private static byte[] jseoxtrqosptkiq() {
      byte[] var10000 = new byte[184 >>> "\u0000\u0000".length()];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)(18182 ^ 18226);
      var10000[16182 ^ 16183] = (byte)(180 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(19356 ^ 19386);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(328
         >>> "\u0000\u0000".length());
      var10000[533 ^ 528] = (byte)(15363 ^ 15364);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(17816 ^ 17865);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(29955 ^ 30021);
      var10000[25226 ^ 25218] = (byte)(368 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(25907 ^ 25933);
      var10000[6275 ^ 6281] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[19150 ^ 19141] = (byte)(28418 ^ 28454);
      var10000[3336 ^ 3332] = (byte)(148 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(460 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(12869 ^ 12924);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(28450 ^ 28537);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(340 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(188 >>> "\u0000\u0000".length());
      var10000[26429 ^ 26415] = (byte)(6700 ^ 6703);
      var10000[16004 ^ 16023] = (byte)(670 ^ 722);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
      var10000[24382 ^ 24360] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[1558 ^ 1537] = (byte)(340 >>> "\u0000\u0000".length());
      var10000[14507 ^ 14515] = (byte)(5544 ^ 5607);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(448 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(10370 ^ 10393);
      var10000[4675 ^ 4696] = (byte)(424 >>> "\u0000\u0000".length());
      var10000[23996 ^ 23968] = (byte)(160 >>> "\u0000\u0000".length());
      var10000[3313 ^ 3308] = (byte)(25168 ^ 25193);
      var10000[20595 ^ 20589] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[27810 ^ 27837] = (byte)(372 >>> "\u0000\u0000".length());
      var10000[128 >>> "\u0000\u0000".length()] = (byte)(18494 ^ 18529);
      var10000[132 >>> "\u0000\u0000".length()] = (byte)(16876 ^ 16866);
      var10000[136 >>> "\u0000\u0000".length()] = (byte)(12065 ^ 12104);
      var10000[140 >>> "\u0000\u0000".length()] = (byte)(384 >>> "\u0000\u0000".length());
      var10000[8880 ^ 8852] = (byte)(160 >>> "\u0000\u0000".length());
      var10000[148 >>> "\u0000\u0000".length()] = (byte)(13135 ^ 13111);
      var10000[152 >>> "\u0000\u0000".length()] = (byte)(5294 ^ 5254);
      var10000[156 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[160 >>> "\u0000\u0000".length()] = (byte)(19819 ^ 19814);
      var10000[164 >>> "\u0000\u0000".length()] = (byte)(13356 ^ 13435);
      var10000[19647 ^ 19605] = (byte)(7111 ^ 7058);
      var10000[172 >>> "\u0000\u0000".length()] = (byte)(264 >>> "\u0000\u0000".length());
      var10000[176 >>> "\u0000\u0000".length()] = (byte)(6476 ^ 6523);
      var10000[22310 ^ 22283] = (byte)(29521 ^ 29498);
      return var10000;
   }

   @Override
   public final int hashCode() {
      int var3 = 32211 ^ 970815960 ^ 146331604 >>> "\u0000\u0000".length() ^ 981924244 >>> "\u0000\u0000".length();
      var3 = 12586 ^ 254791599 ^ var3;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -634998756:
            default:
               return ObjectMethods.bootstrap<"hashCode",ConfigNavigationState,"libraryTab;profilesTab;settingsTab;categoryIndex;rightScroll;sidebarScroll;searchQuery;categoryQueries;categoryScrolls;filters",ConfigNavigationState::libraryTab,ConfigNavigationState::profilesTab,ConfigNavigationState::settingsTab,ConfigNavigationState::categoryIndex,ConfigNavigationState::rightScroll,ConfigNavigationState::sidebarScroll,ConfigNavigationState::searchQuery,ConfigNavigationState::categoryQueries,ConfigNavigationState::categoryScrolls,ConfigNavigationState::filters>(
                  this
               );
            case -396153218:
               var10001 = 3646L ^ -8606953194641977474L;
               break;
            case 1098555567:
               var10001 = -1606746629019019364L >>> "\u0000\u0000".length();
         }

         var10001 /= 22609L ^ 4786149528483298858L;
      }
   }

   ConfigNavigationState(
      boolean param1,
      boolean nullx,
      boolean nullxx,
      int nullxxx,
      int nullxxxx,
      int nullxxxxx,
      String nullxxxxxx,
      Map<String, String> nullxxxxxxx,
      Map<String, Integer> nullxxxxxxxx,
      Set<String> nullxxxxxxxxx,
      int nullxxxxxxxxxx
   ) {
      int var14 = 2087 ^ 1188824582 ^ -1272704988 >>> "\u0000\u0000".length();

      while (true) {
         long var46;
         int var10001 = (var46 = Ꮸ - (5504L ^ -1542152536044637401L)) == 0L ? 0 : (var46 < 0L ? -1 : 1);
         if (Ꮸ != (5504L ^ -1542152536044637401L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               super();
               var10001 = 16426 ^ 2030312187;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -634998756:
                     default:
                        var14 = crhndtsjausidktj(var14, var10001);
                        int var10000 = 18516 ^ 1103506270;
                        var10001 = 28326 ^ 1140439324;
                        byte[] var16 = new byte[8092 ^ 8085];
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(17008 ^ 16915);
                        var16[429 ^ 426] = (byte)(228 >>> "\u0000\u0000".length());
                        var16[26341 ^ 26336] = (byte)(26563 ^ 26614);
                        var16[10700 ^ 10703] = (byte)(19462 ^ 19510);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(19239 ^ 19220);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(17868 ^ 17918);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(31378 ^ 31395);
                        var16[1810 ^ 1812] = (byte)(224 >>> "\u0000\u0000".length());
                        var16[25441 ^ 25440] = (byte)(20039 ^ 20080);
                        var16["".length() >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());

                        while (true) {
                           long var47;
                           int var10003 = (var47 = Ꮸ - (30169L ^ -3151636590158418563L)) == 0L ? 0 : (var47 < 0L ? -1 : 1);
                           if (Ꮸ != (30169L ^ -3151636590158418563L)) {
                              if (var10003 == (6143 ^ 6142)) {
                                 var14 = var10000 ^ var10001 ^ Integer.parseInt(new String(var16)) ^ nullxxxxxxxxxx;

                                 while (true) {
                                    long var48;
                                    int var24 = (var48 = Ꮸ - (15005L ^ 47604788922514266L)) == 0L ? 0 : (var48 < 0L ? -1 : 1);
                                    if (Ꮸ != (15005L ^ 47604788922514266L)) {
                                       if (var24 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          var10001 = 1949 ^ 1408073550 ^ BjDwRHsTC9;
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -634998756:
                                                default:
                                                   this.3Ro2IFcgFA = var10001;

                                                   while (true) {
                                                      long var49;
                                                      int var28 = (var49 = Ꮸ - (27021L ^ -8139797075024240585L)) == 0L ? 0 : (var49 < 0L ? -1 : 1);
                                                      if (Ꮸ != (27021L ^ -8139797075024240585L)) {
                                                         if (var28 == (5590 ^ 5591)) {
                                                            var14 = crhndtsjausidktj(var14, 22292 ^ 1687570908);
                                                            var10002 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10002) {
                                                                  case -634998756:
                                                                  default:
                                                                     this.libraryTab = var1;
                                                                     var10002 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10002) {
                                                                           case -634998756:
                                                                           default:
                                                                              this.profilesTab = nullx;

                                                                              while (true) {
                                                                                 long var50;
                                                                                 int var32 = (var50 = Ꮸ - (22126L ^ 4718356640195378169L)) == 0L
                                                                                    ? 0
                                                                                    : (var50 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (22126L ^ 4718356640195378169L)) {
                                                                                    if (var32 == (2737 ^ 2736)) {
                                                                                       this.settingsTab = nullxx;
                                                                                       var10002 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10002) {
                                                                                             case -634998756:
                                                                                             default:
                                                                                                this.categoryIndex = nullxxx;
                                                                                                var10002 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10002) {
                                                                                                      case -634998756:
                                                                                                      default:
                                                                                                         this.rightScroll = nullxxxx;
                                                                                                         var10002 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var10002) {
                                                                                                               case -1880702023:
                                                                                                                  var10002 = -6516661371975425620L
                                                                                                                     >>> "\u0000\u0000".length();
                                                                                                                  break;
                                                                                                               case -1755144150:
                                                                                                                  var10002 = 27241L ^ -1606972185762177761L;
                                                                                                                  break;
                                                                                                               case -634998756:
                                                                                                               default:
                                                                                                                  this.sidebarScroll = nullxxxxx;

                                                                                                                  while (true) {
                                                                                                                     long var51;
                                                                                                                     int var39 = (
                                                                                                                              var51 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    16324L
                                                                                                                                       ^ 502659689893258631L
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var51 < 0L ? -1 : 1);
                                                                                                                     if (Ꮸ != (16324L ^ 502659689893258631L)) {
                                                                                                                        if (var39
                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length()) {
                                                                                                                           this.searchQuery = nullxxxxxx;

                                                                                                                           while (true) {
                                                                                                                              long var52;
                                                                                                                              int var41 = (
                                                                                                                                       var52 = Ꮸ
                                                                                                                                          - (
                                                                                                                                             1789L
                                                                                                                                                ^ 2513939173631770739L
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                                    == 0L
                                                                                                                                 ? 0
                                                                                                                                 : (var52 < 0L ? -1 : 1);
                                                                                                                              if (Ꮸ
                                                                                                                                 != (
                                                                                                                                    1789L
                                                                                                                                       ^ 2513939173631770739L
                                                                                                                                 )) {
                                                                                                                                 if (var41 == (11719 ^ 11718)) {
                                                                                                                                    this.categoryQueries = nullxxxxxxx;
                                                                                                                                    var10002 = Ꮸ;

                                                                                                                                    while (true) {
                                                                                                                                       switch ((int)var10002) {
                                                                                                                                          case -634998756:
                                                                                                                                          default:
                                                                                                                                             this.categoryScrolls = nullxxxxxxxx;
                                                                                                                                             var10002 = Ꮸ;

                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var10002) {
                                                                                                                                                   case -634998756:
                                                                                                                                                   default:
                                                                                                                                                      this.filters = nullxxxxxxxxx;
                                                                                                                                                      return;
                                                                                                                                                   case 195563517:
                                                                                                                                                      var10002 = (
                                                                                                                                                            15059L
                                                                                                                                                               ^ 2059804024338866431L
                                                                                                                                                         )
                                                                                                                                                         / (
                                                                                                                                                            8920L
                                                                                                                                                               ^ 1847925653517730320L
                                                                                                                                                         );
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                          case -248197761:
                                                                                                                                             var10002 = (
                                                                                                                                                   18477L
                                                                                                                                                      ^ -4039588824143113880L
                                                                                                                                                )
                                                                                                                                                / (
                                                                                                                                                   27330L
                                                                                                                                                      ^ 3005700961763338013L
                                                                                                                                                );
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                                 }

                                                                                                                                 int var42 = 8354 ^ -752797760;
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }

                                                                                                                        int var40 = 13127 ^ 2137852079;
                                                                                                                     }
                                                                                                                  }
                                                                                                               case 828275759:
                                                                                                                  var10002 = -1814569128420968920L
                                                                                                                     >>> "\u0000\u0000".length();
                                                                                                            }

                                                                                                            var10002 /= 27013L ^ 5198902194773742980L;
                                                                                                         }
                                                                                                      case 951579276:
                                                                                                         var10002 = (2918L ^ -5367516311378535238L)
                                                                                                            / (10756L ^ 5590993325330147214L);
                                                                                                   }
                                                                                                }
                                                                                             case -418765766:
                                                                                                var10002 = -7102459172312381364L >>> "\u0000\u0000".length();
                                                                                                break;
                                                                                             case -195407491:
                                                                                                var10002 = 18627L ^ -5387328247767120543L;
                                                                                                break;
                                                                                             case 1751024069:
                                                                                                var10002 = 9284L ^ -5317357486103161616L;
                                                                                          }

                                                                                          var10002 /= 27269L ^ -5283959207568982185L;
                                                                                       }
                                                                                    }

                                                                                    int var33 = 6410 ^ 464082142;
                                                                                 }
                                                                              }
                                                                           case 1409749992:
                                                                              var10002 = (27687L ^ 7385511196889095816L) / (11057L ^ 5581574884310126568L);
                                                                        }
                                                                     }
                                                                  case 471060282:
                                                                     var10002 = (580L ^ 6044560285047333383L) / (15039L ^ -5064831820048895934L);
                                                               }
                                                            }
                                                         }

                                                         int var29 = 15620 ^ -563551219;
                                                      }
                                                   }
                                                case -412097524:
                                                   var10002 = 13089L ^ -8517528683156409938L;
                                                   break;
                                                case 88488517:
                                                   var10002 = 1927L ^ -4704051733609553269L;
                                                   break;
                                                case 790430689:
                                                   var10002 = 3611L ^ 6223180972649373755L;
                                             }

                                             var10002 /= 32130L ^ 2908135850267740561L;
                                          }
                                       }

                                       int var25 = 24821 ^ -421754521;
                                    }
                                 }
                              }

                              var10003 = 27352 ^ 1393461588;
                           }
                        }
                     case 641419184:
                        var10002 = (11261L ^ -8807770207419164720L) / (856L ^ -8305661473506713501L);
                  }
               }
            }

            var10001 = 3365 ^ 2084125218;
         }
      }
   }

   public int sidebarScroll(int var1) {
      int var4 = 15585 ^ 331147664 ^ 247757848 >>> "\u0000\u0000".length() ^ 981924244 >>> "\u0000\u0000".length() ^ var1;
      var4 = 28344 ^ 1851744561 ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (15904L ^ 3333272730967059962L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (15904L ^ 3333272730967059962L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.sidebarScroll;
            }

            var10001 = 29222 ^ 220300580;
         }
      }
   }

   public Map<String, Integer> categoryScrolls(int var1) {
      int var4 = 8822 ^ 1241729119 ^ -924705324 >>> "\u0000\u0000".length() ^ 11632 ^ 245469973 ^ var1;
      var4 = 1574 ^ 1929317335 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -634998756:
            default:
               return this.categoryScrolls;
            case 21194556:
               var10001 = 2372926313891137492L >>> "\u0000\u0000".length();
               break;
            case 395632898:
               var10001 = 26518L ^ 7757827842476755175L;
               break;
            case 729919571:
               var10001 = -8930571974669026912L >>> "\u0000\u0000".length();
         }

         var10001 /= 4620L ^ -6012485926924919941L;
      }
   }

   public boolean libraryTab(int var1) {
      int var4 = 547868860 >>> "\u0000\u0000".length() ^ 1651 ^ 788023421 ^ 981924244 >>> "\u0000\u0000".length() ^ var1;
      var4 = 4810 ^ 2006791131 ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (5520291191286307800L >>> "\u0000\u0000".length())) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.libraryTab;
            }

            var10001 = 9861 ^ 314305501;
         }
      }
   }

   private static int crhndtsjausidktj(int var0, int var1) {
      return var1 ^ var0;
   }

   @Override
   public final String toString() {
      int var3 = -1538723800 >>> "\u0000\u0000".length() ^ 8212 ^ 1481971151 ^ 981924244 >>> "\u0000\u0000".length();
      var3 = 6529 ^ 1288301372 ^ var3;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1328525872:
               var10001 = 6988825497655235604L >>> "\u0000\u0000".length();
               break;
            case -634998756:
            default:
               return ObjectMethods.bootstrap<"toString",ConfigNavigationState,"libraryTab;profilesTab;settingsTab;categoryIndex;rightScroll;sidebarScroll;searchQuery;categoryQueries;categoryScrolls;filters",ConfigNavigationState::libraryTab,ConfigNavigationState::profilesTab,ConfigNavigationState::settingsTab,ConfigNavigationState::categoryIndex,ConfigNavigationState::rightScroll,ConfigNavigationState::sidebarScroll,ConfigNavigationState::searchQuery,ConfigNavigationState::categoryQueries,ConfigNavigationState::categoryScrolls,ConfigNavigationState::filters>(
                  this
               );
            case 1689987680:
               var10001 = 623367622552236720L >>> "\u0000\u0000".length();
         }

         var10001 /= 11838L ^ -2677060391329560050L;
      }
   }

   public boolean profilesTab(int var1) {
      int var4 = 18898 ^ 1943812511 ^ 16946 ^ 1075355465 ^ 25086 ^ 245489563 ^ var1;
      var4 = 6724 ^ 2126499861 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1467769665:
               var10001 = (6831L ^ -7394989168842450053L) / (2081L ^ -3660749387740876674L);
               break;
            case -634998756:
            default:
               return this.profilesTab;
         }
      }
   }

   public int rightScroll(int var1) {
      int var4 = 22464 ^ 1460912076 ^ 10507 ^ 1872081011 ^ 1407 ^ 245480218 ^ var1;
      var4 = 31429 ^ 1361574152 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1448024266:
               var10001 = 6825591460467939176L >>> "\u0000\u0000".length();
               break;
            case -634998756:
            default:
               return this.rightScroll;
            case -576489472:
               var10001 = 3278696302551122572L >>> "\u0000\u0000".length();
               break;
            case 351283713:
               var10001 = 11454L ^ -7461107790425995727L;
         }

         var10001 /= 11751L ^ -3420387341252371023L;
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -2032113622:
               var10000 = -7799719715372645576L >>> "\u0000\u0000".length();
               break;
            case -634998756:
            default:
               Random var5 = new Random;

               while (true) {
                  long var10;
                  int var10003 = (var10 = Ꮸ - (28343L ^ 5527987238702204085L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (28343L ^ 5527987238702204085L)) {
                     if (var10003 == (18656 ^ 18657)) {
                        var5./* $VF: Unable to resugar constructor */<init>(10310L ^ -7888379690617036574L);

                        while (true) {
                           long var11;
                           int var10001 = (var11 = Ꮸ - (27461L ^ -2676652320872248181L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (27461L ^ -2676652320872248181L)) {
                              if (var10001 == (9342 ^ 9343)) {
                                 int var3 = var5.nextInt();

                                 while (true) {
                                    long var12;
                                    var10001 = (var12 = Ꮸ - (608L ^ -8004714323775453729L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                    if (Ꮸ != (608L ^ -8004714323775453729L)) {
                                       if (var10001 == (29482 ^ 29483)) {
                                          BjDwRHsTC9 = 17227 ^ 705459357 ^ var3;
                                          return;
                                       }

                                       var10001 = 24009 ^ 337315255;
                                    }
                                 }
                              }

                              var10001 = -317366060 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     var10003 = 19534 ^ -968238441;
                  }
               }
            case 117738874:
               var10000 = 13828L ^ 8266897510927073428L;
         }

         var10000 /= 25565L ^ 2652689841101202096L;
      }
   }

   @Override
   public final boolean equals(Object var1) {
      int var4 = 499063184 >>> "\u0000\u0000".length() ^ 30862 ^ 533704007 ^ 981924244 >>> "\u0000\u0000".length();
      var4 = 10313 ^ 1122140917 ^ var4;

      while (true) {
         long var7;
         int var10002 = (var7 = Ꮸ - (19248L ^ -1340561691525004237L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (19248L ^ -1340561691525004237L)) {
            if (var10002 == (24747 ^ 24746)) {
               return ObjectMethods.bootstrap<"equals",ConfigNavigationState,"libraryTab;profilesTab;settingsTab;categoryIndex;rightScroll;sidebarScroll;searchQuery;categoryQueries;categoryScrolls;filters",ConfigNavigationState::libraryTab,ConfigNavigationState::profilesTab,ConfigNavigationState::settingsTab,ConfigNavigationState::categoryIndex,ConfigNavigationState::rightScroll,ConfigNavigationState::sidebarScroll,ConfigNavigationState::searchQuery,ConfigNavigationState::categoryQueries,ConfigNavigationState::categoryScrolls,ConfigNavigationState::filters>(
                  this, var1
               );
            }

            var10002 = 30625 ^ 1327634443;
         }
      }
   }

   public String searchQuery(int var1) {
      int var4 = 27457 ^ 30547155 ^ 1639622268 >>> "\u0000\u0000".length() ^ 27395 ^ 245486950 ^ var1;
      var4 = 1183 ^ 1349775167 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2001610531:
               var10001 = 29150L ^ -3733920018495738008L;
               break;
            case -751537597:
               var10001 = 13042732187872052L >>> "\u0000\u0000".length();
               break;
            case -634998756:
            default:
               return this.searchQuery;
            case -21587127:
               var10001 = 12011L ^ -1936619102742427890L;
         }

         var10001 /= 5085L ^ 5125341460577342633L;
      }
   }
}
