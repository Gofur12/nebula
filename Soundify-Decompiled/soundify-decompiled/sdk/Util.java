package sdk;

import java.nio.ByteBuffer;
import sun.nio.ch.DirectBuffer;

final class Util {
   static final StringHash VALID_STRING_HASH;
   static long Ꮸ;

   private static boolean isZing(String var0) {
      byte[] var2 = new byte[206 ^ 202];
      var2["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(10244 ^ -10304);
      var2[6980 ^ 6981] = (byte)(420 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(440 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(412
         >>> "\u0000\u0000".length());
      var2["".length() >>> "\u0000\u0000".length()] = (byte)(360 >>> "\u0000\u0000".length());

      while (true) {
         long var4;
         int var10002 = (var4 = Ꮸ - (19063L ^ 1397701607062713503L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
         if (Ꮸ != (19063L ^ 1397701607062713503L)) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return var0.startsWith(new String(var2));
            }

            var10002 = 21328 ^ 299791089;
         }
      }
   }

   Util() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -859093564:
               var10001 = (16753L ^ -7788891979052318911L) / (21241L ^ -6955030646123777796L);
               break;
            case 526294039:
            default:
               super();
               return;
         }
      }
   }

   private static boolean isHotSpotVM(String var0) {
      byte[] var2 = new byte[11568 ^ 11575];
      var2[15256 ^ 15260] = (byte)(24180 ^ -24119);
      var2[2767 ^ 2763] = (byte)(15081 ^ 15001);
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()] = (byte)(1293 ^ 1401);
      var2[3062 ^ 3060] = (byte)(1062 ^ 1106);
      var2[7252 ^ 7255] = (byte)(332 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(4423 ^ 4392);
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(25545 ^ 25510);
      var2[15620 ^ 15620] = (byte)(24198 ^ 24270);

      while (true) {
         long var7;
         int var10002 = (var7 = Ꮸ - (6687L ^ 6286543644349267991L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (6687L ^ 6286543644349267991L)) {
            if (var10002 == (15742 ^ -15743)) {
               if (!var0.contains(new String(var2))) {
                  var2 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                        .length()
                     >>> "\u0000\u0000".length()];
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(837
                     ^ -876);
                  var2[31214 ^ 31210] = (byte)(296 >>> "\u0000\u0000".length());
                  var2["".length() >>> "\u0000\u0000".length()] = (byte)(29758 ^ 29809);
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(404 >>> "\u0000\u0000".length());
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                     >>> "\u0000\u0000".length()] = (byte)(272 >>> "\u0000\u0000".length());
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(16264 ^ 16358);
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                        .length()
                     >>> "\u0000\u0000".length()] = (byte)(6582 ^ 6653);
                  var2[21579 ^ 21578] = (byte)(448 >>> "\u0000\u0000".length());

                  while (true) {
                     long var8;
                     var10002 = (var8 = Ꮸ - (20714L ^ 5768503655993829302L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                     if (Ꮸ != (20714L ^ 5768503655993829302L)) {
                        if (var10002 == (7793 ^ -7794)) {
                           if (!var0.contains(new String(var2))) {
                              return (boolean)("".length() >>> "\u0000\u0000".length());
                           }
                           break;
                        }

                        var10002 = 30114 ^ 59556591;
                     }
                  }
               }

               return true ^ true;
            }

            var10002 = -662331312 >>> "\u0000\u0000".length();
         }
      }
   }

   static void checkArrayOffs(int var0, int var1, int var2) {
      if (var2 < 0 || var1 < 0 || var1 + var2 > var0 || var1 + var2 < 0) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -1245151456:
                  var10000 = 4345885179065780636L >>> "\u0000\u0000".length();
                  break;
               case -9506540:
                  var10000 = 8778L ^ -3135508811710266117L;
                  break;
               case 526294039:
               default:
                  IndexOutOfBoundsException var4 = new IndexOutOfBoundsException;

                  while (true) {
                     long var6;
                     int var10002 = (var6 = Ꮸ - (11300L ^ -1961359146509427794L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                     if (Ꮸ != (11300L ^ -1961359146509427794L)) {
                        if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var4./* $VF: Unable to resugar constructor */<init>();
                           throw var4;
                        }

                        var10002 = 4004 ^ 1179155827;
                     }
                  }
               case 1740141574:
                  var10000 = 27431L ^ 8034740949830854131L;
            }

            var10000 /= 7040L ^ -8515560232949341734L;
         }
      }
   }

   static long getDirectBufferAddress(ByteBuffer var0) {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (27824L ^ 830754645328458650L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (27824L ^ 830754645328458650L)) {
            if (var10001 == (20192 ^ 20193)) {
               return ((DirectBuffer)var0).address();
            }

            var10001 = 1627 ^ 564856400;
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      Enum var0 = null;
      boolean var8 = false /* VF: Semaphore variable */;

      label570: {
         label571: {
            try {
               var8 = true;
               byte[] var5 = new byte[19393 ^ 19405];
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(2745 ^ -2689);
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(3706 ^ 3604);
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(472 >>> "\u0000\u0000".length());
               var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(12272 ^ 12177);
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(184
                  >>> "\u0000\u0000".length());
               var5[7115 ^ 7118] = (byte)(472 >>> "\u0000\u0000".length());
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(29027 ^ 29005);
               var5[12146 ^ 12155] = (byte)(9187 ^ 9090);
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(436 >>> "\u0000\u0000".length());
               var5[30412 ^ 30415] = (byte)(388 >>> "\u0000\u0000".length());
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(19596 ^ 19681);
               var5[16098 ^ 16098] = (byte)(12486 ^ 12460);
               var5[11961 ^ 11954] = (byte)(404 >>> "\u0000\u0000".length());

               while (true) {
                  long var54;
                  int var39 = (var54 = Ꮸ - (3060L ^ -2017216709975340554L)) == 0L ? 0 : (var54 < 0L ? -1 : 1);
                  if (Ꮸ != (3060L ^ -2017216709975340554L)) {
                     if (var39 == (9078 ^ 9079)) {
                        String var1 = System.getProperty(new String(var5));

                        while (true) {
                           long var55;
                           var39 = (var55 = Ꮸ - (422L ^ -6361572637930311655L)) == 0L ? 0 : (var55 < 0L ? -1 : 1);
                           if (Ꮸ != (422L ^ -6361572637930311655L)) {
                              if (var39 == (2627 ^ 2626)) {
                                 if (!isHotSpotVM(var1)) {
                                    label554:
                                    while (true) {
                                       long var56;
                                       var39 = (var56 = Ꮸ - (28474L ^ 825776229752700907L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                                       if (Ꮸ != (28474L ^ 825776229752700907L)) {
                                          if (var39 == (16595 ^ 16594)) {
                                             if (!isJ9VM(var1)) {
                                                while (true) {
                                                   long var57;
                                                   var39 = (var57 = Ꮸ - (5542L ^ 8854942575878932921L)) == 0L ? 0 : (var57 < 0L ? -1 : 1);
                                                   if (Ꮸ != (5542L ^ 8854942575878932921L)) {
                                                      if (var39 == (10749 ^ -10750)) {
                                                         if (!isZing(var1)) {
                                                            while (true) {
                                                               long var58;
                                                               int var30 = (var58 = Ꮸ - (23980L ^ -8474050395493194876L)) == 0L ? 0 : (var58 < 0L ? -1 : 1);
                                                               if (Ꮸ != (23980L ^ -8474050395493194876L)) {
                                                                  if (var30 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     var0 = HotSpotPrior7u6StringHash.INSTANCE;
                                                                     var8 = false;
                                                                     break label571;
                                                                  }

                                                                  var30 = 11235 ^ 1364871795;
                                                               }
                                                            }
                                                         }
                                                         break label554;
                                                      }

                                                      var39 = 24593 ^ 2105304678;
                                                   }
                                                }
                                             }
                                             break;
                                          }

                                          var39 = 6607 ^ -1287795464;
                                       }
                                    }
                                 }

                                 var5 = new byte[21331 ^ 21343];
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(4097
                                    ^ -4119);
                                 var5[231 ^ 228] = (byte)(388 >>> "\u0000\u0000".length());
                                 var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(13320 ^ 13417);
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(456 >>> "\u0000\u0000".length());
                                 var5[22466 ^ 22471] = (byte)(472 >>> "\u0000\u0000".length());
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(31312 ^ 31285);
                                 var5[14693 ^ 14700] = (byte)(420 >>> "\u0000\u0000".length());
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(23146 ^ 23045);
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(27151 ^ 27260);
                                 var5[22390 ^ 22388] = (byte)(472 >>> "\u0000\u0000".length());
                                 var5[23402 ^ 23406] = (byte)(184 >>> "\u0000\u0000".length());
                                 var5[6323 ^ 6323] = (byte)(424 >>> "\u0000\u0000".length());
                                 var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(8282 ^ 8244);
                                 String var23 = new String(var5);
                                 long var47 = Ꮸ;

                                 while (true) {
                                    switch ((int)var47) {
                                       case 526294039:
                                       default:
                                          String var2 = System.getProperty(var23);
                                          var5 = new byte[29375 ^ 29367];
                                          var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                .length()
                                             >>> "\u0000\u0000".length());
                                          var5[17836 ^ 17839] = (byte)(184 >>> "\u0000\u0000".length());
                                          var5[9804 ^ 9806] = (byte)(220 >>> "\u0000\u0000".length());
                                          var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(6959 ^ 6913);
                                          var5["".length() >>> "\u0000\u0000".length()] = (byte)(30934 ^ 30951);
                                          var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                             >>> "\u0000\u0000".length()] = (byte)(22491 ^ 22507);
                                          var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                .length()
                                             >>> "\u0000\u0000".length()] = (byte)(4395 ^ 4379);
                                          var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                .length()
                                             >>> "\u0000\u0000".length()] = (byte)(380 >>> "\u0000\u0000".length());
                                          var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                .length()
                                             >>> "\u0000\u0000".length()] = (byte)(29932 ^ 29914);

                                          while (true) {
                                             long var59;
                                             int var10002 = (var59 = Ꮸ - (22835L ^ -8589498574437278989L)) == 0L ? 0 : (var59 < 0L ? -1 : 1);
                                             if (Ꮸ != (22835L ^ -8589498574437278989L)) {
                                                if (var10002 == (3246 ^ 3247)) {
                                                   if (var2.compareTo(new String(var5)) >= 0) {
                                                      var5 = new byte[11637 ^ 11638];
                                                      var5["".length() >>> "\u0000\u0000".length()] = (byte)(320 >>> "\u0000\u0000".length());
                                                      var5[6297 ^ 6297] = (byte)(196 >>> "\u0000\u0000".length());
                                                      var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(22681 ^ 22711);
                                                      var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(228
                                                         >>> "\u0000\u0000".length());

                                                      while (true) {
                                                         long var60;
                                                         var10002 = (var60 = Ꮸ - (-3756201389849835248L >>> "\u0000\u0000".length())) == 0L
                                                            ? 0
                                                            : (var60 < 0L ? -1 : 1);
                                                         if (var10002 != 0) {
                                                            if (var10002 == (3372 ^ -3373)) {
                                                               if (var2.compareTo(new String(var5)) >= 0) {
                                                                  long var28 = Ꮸ;

                                                                  while (true) {
                                                                     long var29;
                                                                     switch ((int)var28) {
                                                                        case -1857680085:
                                                                           var29 = 20332L ^ -260710143091092572L;
                                                                           break;
                                                                        case -1525345540:
                                                                           var29 = 25209L ^ -8567092895673990183L;
                                                                           break;
                                                                        case 526294039:
                                                                        default:
                                                                           var0 = ModernCompactStringHash.INSTANCE;
                                                                           var8 = false;
                                                                           break label571;
                                                                     }

                                                                     var28 = var29 / (26613L ^ -8236651477994405024L);
                                                                  }
                                                               }

                                                               while (true) {
                                                                  long var61;
                                                                  int var26 = (var61 = Ꮸ - (8524L ^ -3543718853799222562L)) == 0L ? 0 : (var61 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (8524L ^ -3543718853799222562L)) {
                                                                     if (var26 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                        var0 = ModernHotSpotStringHash.INSTANCE;
                                                                        var8 = false;
                                                                        break label571;
                                                                     }

                                                                     int var27 = 27581 ^ -248420907;
                                                                  }
                                                               }
                                                            }

                                                            var10002 = 8937 ^ -969763674;
                                                         }
                                                      }
                                                   }

                                                   while (true) {
                                                      long var62;
                                                      int var24 = (var62 = Ꮸ - (21368L ^ -288118159631043330L)) == 0L ? 0 : (var62 < 0L ? -1 : 1);
                                                      if (Ꮸ != (21368L ^ -288118159631043330L)) {
                                                         if (var24 == (9914 ^ 9915)) {
                                                            var0 = HotSpotPrior7u6StringHash.INSTANCE;
                                                            var8 = false;
                                                            break label571;
                                                         }

                                                         int var25 = 17885 ^ 1416771944;
                                                      }
                                                   }
                                                }

                                                var10002 = 14480 ^ -1079509580;
                                             }
                                          }
                                       case 1915119432:
                                          var47 = (8876L ^ 7289662371432682142L) / (27997L ^ -9208555478760198685L);
                                    }
                                 }
                              }

                              var39 = 2711 ^ -1371057955;
                           }
                        }
                     }

                     var39 = 1066691416 >>> "\u0000\u0000".length();
                  }
               }
            } catch (Throwable var9) {
               var8 = false;
            } finally {
               if (var8) {
                  if (null != var0) {
                     long var35 = Ꮸ;

                     label389:
                     while (true) {
                        switch ((int)var35) {
                           case -910123731:
                              var35 = (22416L ^ 8879921513076833441L) / (19278L ^ -4913920299881154793L);
                              break;
                           case 526294039:
                           default:
                              VALID_STRING_HASH = var0;
                              break label389;
                        }
                     }
                  } else {
                     label410:
                     while (true) {
                        long var63;
                        int var10000 = (var63 = Ꮸ - (28190L ^ 6351133791678334146L)) == 0L ? 0 : (var63 < 0L ? -1 : 1);
                        if (Ꮸ != (28190L ^ 6351133791678334146L)) {
                           if (var10000 == (6843 ^ -6844)) {
                              while (true) {
                                 long var64;
                                 int var10001 = (var64 = Ꮸ - (14224L ^ -1354823026071039530L)) == 0L ? 0 : (var64 < 0L ? -1 : 1);
                                 if (Ꮸ != (14224L ^ -1354823026071039530L)) {
                                    if (var10001 == (17019 ^ 17018)) {
                                       VALID_STRING_HASH = UnknownJvmStringHash.INSTANCE;
                                       break label410;
                                    }

                                    var10001 = 13188 ^ -2031420169;
                                 }
                              }
                           }

                           var10000 = 26882 ^ 1169589021;
                        }
                     }
                  }
               }
            }

            if (null != var0) {
               long var38 = Ꮸ;

               while (true) {
                  switch ((int)var38) {
                     case -1913297766:
                        var38 = (2945L ^ -7193318441798745686L) / (11584L ^ 5935173998720361223L);
                        break;
                     case 526294039:
                     default:
                        VALID_STRING_HASH = var0;
                        break label570;
                  }
               }
            }

            while (true) {
               long var65;
               int var21 = (var65 = Ꮸ - (6381L ^ 3887143136785778642L)) == 0L ? 0 : (var65 < 0L ? -1 : 1);
               if (Ꮸ != (6381L ^ 3887143136785778642L)) {
                  if (var21 == (15118 ^ -15119)) {
                     while (true) {
                        long var66;
                        int var36 = (var66 = Ꮸ - (667L ^ 7610180047179832942L)) == 0L ? 0 : (var66 < 0L ? -1 : 1);
                        if (Ꮸ != (667L ^ 7610180047179832942L)) {
                           if (var36 == (23967 ^ -23968)) {
                              VALID_STRING_HASH = UnknownJvmStringHash.INSTANCE;
                              break label570;
                           }

                           var36 = 6127 ^ 1987195300;
                        }
                     }
                  }

                  var21 = -838205892 >>> "\u0000\u0000".length();
               }
            }
         }

         if (null != var0) {
            long var49 = Ꮸ;

            label444:
            while (true) {
               switch ((int)var49) {
                  case -1531508858:
                     var49 = 9856L ^ 7145197937610900906L;
                     break;
                  case -874392183:
                     var49 = 25986L ^ -3671676687826968442L;
                     break;
                  case -692342468:
                     var49 = 23516L ^ -8666187108030762476L;
                     break;
                  case 526294039:
                  default:
                     VALID_STRING_HASH = var0;
                     break label444;
               }

               var49 /= 3896L ^ -628878301931047516L;
            }
         } else {
            label462:
            while (true) {
               long var67;
               int var32 = (var67 = Ꮸ - (28152L ^ 8719789012636725693L)) == 0L ? 0 : (var67 < 0L ? -1 : 1);
               if (Ꮸ != (28152L ^ 8719789012636725693L)) {
                  if (var32 == (31853 ^ -31854)) {
                     long var48 = Ꮸ;

                     while (true) {
                        switch ((int)var48) {
                           case -1298196105:
                              var48 = (29640L ^ -7004607256992082072L) / (17290L ^ 1245606157170973786L);
                              break;
                           case 526294039:
                           default:
                              VALID_STRING_HASH = UnknownJvmStringHash.INSTANCE;
                              break label462;
                        }
                     }
                  }

                  var32 = -598863736 >>> "\u0000\u0000".length();
               }
            }
         }
      }
   }

   private static boolean isJ9VM(String var0) {
      byte[] var2 = new byte[7473 ^ 7487];
      var2[22839 ^ 22844] = (byte)(23398 ^ 23368);
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(25395 ^ 25437);
      var2[5060 ^ 5058] = (byte)(8188 ^ 8089);
      var2[19483 ^ 19480] = (byte)(420 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(23672
         ^ 23560);
      var2[29886 ^ 29879] = (byte)(17336 ^ 17352);
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(29419 ^ 29345);
      var2[8458 ^ 8458] = (byte)(14731 ^ 14798);
      var2[253 ^ 248] = (byte)(460 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(432 >>> "\u0000\u0000".length());
      var2[2386 ^ 2389] = (byte)(3033 ^ 3065);
      var2[1213 ^ 1207] = (byte)(404 >>> "\u0000\u0000".length());
      var2["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(396 >>> "\u0000\u0000".length());
      var2[32007 ^ 32010] = (byte)(333 ^ 372);
      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(316 >>> "\u0000\u0000".length());

      while (true) {
         long var7;
         int var10002 = (var7 = Ꮸ - (24943L ^ -5933994150221487261L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (24943L ^ -5933994150221487261L)) {
            if (var10002 == (18508 ^ 18509)) {
               if (!var0.contains(new String(var2))) {
                  var2 = new byte[28370 ^ 28372];
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                     >>> "\u0000\u0000".length()] = (byte)(5288 ^ 5280);
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                     >>> "\u0000\u0000".length()] = (byte)(29768 ^ 29809);
                  var2[641 ^ 641] = (byte)(292 >>> "\u0000\u0000".length());
                  var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(296
                     >>> "\u0000\u0000".length());
                  var2[29330 ^ 29328] = (byte)(32288 ^ 32365);
                  var2[18051 ^ 18048] = (byte)(20171 ^ 20203);
                  var2[9869 ^ 9868] = (byte)(15000 ^ 15066);
                  String var10001 = new String(var2);
                  long var5 = Ꮸ;

                  while (true) {
                     long var6;
                     switch ((int)var5) {
                        case -1977512650:
                           var6 = 29617L ^ 7867968596423202000L;
                           break;
                        case -1677589379:
                           var6 = 7889L ^ -4771492583100002596L;
                           break;
                        case 373220664:
                           var6 = 30229L ^ 6430457045798488184L;
                           break;
                        case 526294039:
                        default:
                           if (!var0.contains(var10001)) {
                              return true ^ true;
                           }

                           return (boolean)("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                     }

                     var5 = var6 / (8451L ^ -3639527648949219448L);
                  }
               }

               return (boolean)("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
            }

            var10002 = 32177 ^ -98232420;
         }
      }
   }
}
