package sdk;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

enum ModernHotSpotStringHash implements StringHash {
   INSTANCE;

   protected static long Ꮸ;
   private static final long valueOffset;

   @Override
   public void hash(String var1, LongTupleHashFunction var2, int var3, int var4, long[] var5) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -520896571:
               var10000 = (7222L ^ -3984924602019955693L) / (22628L ^ -345970838736251047L);
               break;
            case -91202534:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -658833747:
                        var10002 = (25775L ^ -5805826034641917484L) / (16402L ^ -3369253964959845491L);
                        break;
                     case -91202534:
                     default:
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -91202534:
                              default:
                                 char[] var6 = (char[])UnsafeAccess.UNSAFE.getObject(var1, valueOffset);
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -2118430644:
                                          var10005 = 17440L ^ -3450587484587008926L;
                                          break;
                                       case -91202534:
                                       default:
                                          var2.hashChars(var6, var3, var4, var5);
                                          return;
                                       case 1678907949:
                                          var10005 = 13331L ^ 93113029356430138L;
                                    }

                                    var10005 /= 22957L ^ -3332084499196782636L;
                                 }
                              case 788506014:
                                 var10003 = (30947L ^ 9024457247945646240L) / (905L ^ 5862835244477030683L);
                           }
                        }
                  }
               }
         }
      }
   }

   ModernHotSpotStringHash() {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -674966579:
               var10003 = 10044L ^ -987642294415407591L;
               break;
            case -91202534:
            default:
               super(怀, 怀);
               return;
            case 779062538:
               var10003 = 3208L ^ -4169326249574539205L;
               break;
            case 1910261232:
               var10003 = 29714L ^ -8147555728860492263L;
         }

         var10003 /= 5198L ^ 5566845853818389737L;
      }
   }

   @Override
   public long longHash(String var1, LongHashFunction var2, int var3, int var4) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1345502309:
               var10000 = 19308L ^ 3509393771084255183L;
               break;
            case -91202534:
            default:
               while (true) {
                  long var10;
                  int var10002 = (var10 = Ꮸ - (24193L ^ 5658471598250084711L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (24193L ^ 5658471598250084711L)) {
                     if (var10002 == (24367 ^ -24368)) {
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -830046474:
                                 var10003 = 12417L ^ 4316164011625092822L;
                                 break;
                              case -91202534:
                              default:
                                 char[] var5 = (char[])UnsafeAccess.UNSAFE.getObject(var1, valueOffset);
                                 long var10004 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10004) {
                                       case -973578887:
                                          var10004 = 8238L ^ 7312125829069655539L;
                                          break;
                                       case -607236657:
                                          var10004 = -7225798816059667208L >>> "\u0000\u0000".length();
                                          break;
                                       case -91202534:
                                       default:
                                          return var2.hashChars(var5, var3, var4);
                                    }

                                    var10004 /= 30660L ^ -6782920761744054882L;
                                 }
                              case 478324951:
                                 var10003 = 29287L ^ -4862402187824595215L;
                                 break;
                              case 694530600:
                                 var10003 = -7732604837904131196L >>> "\u0000\u0000".length();
                           }

                           var10003 /= 4545222894539723904L >>> "\u0000\u0000".length();
                        }
                     }

                     var10002 = 5388 ^ -1249631184;
                  }
               }
            case 919762627:
               var10000 = 6061L ^ 6915175206283099936L;
         }

         var10000 /= 9412L ^ 1918465581847058555L;
      }
   }

   // $VF: Failed to inline enum fields
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      while (true) {
         long var25;
         int var10000 = (var25 = Ꮸ - (5018L ^ 8570290001265185137L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
         if (Ꮸ != (5018L ^ 8570290001265185137L)) {
            if (var10000 == (10693 ^ -10694)) {
               ModernHotSpotStringHash var6 = new ModernHotSpotStringHash;
               byte[] var2 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(15907 ^ -15983);
               var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(332 >>> "\u0000\u0000".length());
               var2[15334 ^ 15331] = (byte)(24231 ^ 24297);
               var2[13086 ^ 13081] = (byte)(24626 ^ 24695);
               var2["".length() >>> "\u0000\u0000".length()] = (byte)(28517 ^ 28460);
               var2[13561 ^ 13567] = (byte)(268 >>> "\u0000\u0000".length());
               var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(19734 ^ 19778);
               var2[12143 ^ 12139] = (byte)(4366 ^ 4431);
               var2[10840 ^ 10841] = (byte)(312 >>> "\u0000\u0000".length());

               while (true) {
                  long var26;
                  int var10004 = (var26 = Ꮸ - (13005L ^ -4447329272794850158L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                  if (Ꮸ != (13005L ^ -4447329272794850158L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        var6./* $VF: Unable to resugar constructor */<init>();

                        while (true) {
                           long var27;
                           int var10001 = (var27 = Ꮸ - (8165L ^ 1628130433532778524L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                           if (Ꮸ != (8165L ^ 1628130433532778524L)) {
                              if (var10001 == (31208 ^ -31209)) {
                                 INSTANCE = var6;
                                 long var7 = Ꮸ;

                                 while (true) {
                                    long var14;
                                    switch ((int)var7) {
                                       case -1450360818:
                                          var14 = 23783L ^ 8147730594915702122L;
                                          break;
                                       case -967994781:
                                          var14 = 2137L ^ 3465669757785583817L;
                                          break;
                                       case -91202534:
                                       default:
                                          while (true) {
                                             long var28;
                                             var10001 = (var28 = Ꮸ - (4721L ^ 8878573557833105739L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                                             if (Ꮸ != (4721L ^ 8878573557833105739L)) {
                                                if (var10001 == (23122 ^ -23123)) {
                                                   try {
                                                      var2 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                            .length()
                                                         >>> "\u0000\u0000".length()];
                                                      var2["".length() >>> "\u0000\u0000".length()] = (byte)(11430 ^ -11420);
                                                      var2["".length() >>> "\u0000\u0000".length()] = (byte)(472 >>> "\u0000\u0000".length());
                                                      var2[5484 ^ 5480] = (byte)(404 >>> "\u0000\u0000".length());
                                                      var2["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                                         >>> "\u0000\u0000".length()] = (byte)(468 >>> "\u0000\u0000".length());
                                                      var2[23556 ^ 23558] = (byte)(432 >>> "\u0000\u0000".length());
                                                      var2["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(388
                                                         >>> "\u0000\u0000".length());
                                                      String var18 = new String(var2);
                                                      long var10002 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10002) {
                                                            case -680103963:
                                                               var10002 = (23941L ^ -5992408548434255817L) / (10628L ^ 16819024906585280L);
                                                               break;
                                                            case -91202534:
                                                            default:
                                                               Field var0 = String.class.getDeclaredField(var18);
                                                               long var11 = Ꮸ;

                                                               while (true) {
                                                                  long var12;
                                                                  switch ((int)var11) {
                                                                     case -1088508500:
                                                                        var12 = 23791L ^ 7204573867432204938L;
                                                                        break;
                                                                     case -1005805988:
                                                                        var12 = 3121L ^ 8993592186396932569L;
                                                                        break;
                                                                     case -91202534:
                                                                     default:
                                                                        Unsafe var13 = UnsafeAccess.UNSAFE;

                                                                        while (true) {
                                                                           long var29;
                                                                           int var21 = (var29 = Ꮸ - (11785L ^ 519635012068262135L)) == 0L
                                                                              ? 0
                                                                              : (var29 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (11785L ^ 519635012068262135L)) {
                                                                              if (var21 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                 while (true) {
                                                                                    long var30;
                                                                                    var10001 = (var30 = Ꮸ - (758L ^ -5668849667449322750L)) == 0L
                                                                                       ? 0
                                                                                       : (var30 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (758L ^ -5668849667449322750L)) {
                                                                                       if (var10001 == (30491 ^ 30490)) {
                                                                                          valueOffset = var13.objectFieldOffset(var0);
                                                                                          return;
                                                                                       }

                                                                                       var10001 = 19549 ^ 650738336;
                                                                                    }
                                                                                 }
                                                                              }

                                                                              int var22 = 5525 ^ -1095784560;
                                                                           }
                                                                        }
                                                                     case 1024517359:
                                                                        var12 = 10905L ^ -3619829943970574528L;
                                                                  }

                                                                  var11 = var12 / (27762L ^ 5701413954477875577L);
                                                               }
                                                         }
                                                      }
                                                   } catch (NoSuchFieldException var3) {
                                                      long var8 = Ꮸ;

                                                      while (true) {
                                                         long var10;
                                                         switch ((int)var8) {
                                                            case -1648400174:
                                                               var10 = 4186L ^ -4233877190690949194L;
                                                               break;
                                                            case -623537203:
                                                               var10 = 7091L ^ 8530971318319421734L;
                                                               break;
                                                            case -91202534:
                                                            default:
                                                               AssertionError var9 = new AssertionError;
                                                               long var10003 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10003) {
                                                                     case -859591027:
                                                                        var10003 = 9730L ^ -2033850801250301124L;
                                                                        break;
                                                                     case -251374960:
                                                                        var10003 = 30726L ^ 3332284190352734989L;
                                                                        break;
                                                                     case -91202534:
                                                                     default:
                                                                        var9./* $VF: Unable to resugar constructor */<init>(var3);
                                                                        throw var9;
                                                                     case 446916218:
                                                                        var10003 = 22162L ^ 7438987776467217358L;
                                                                  }

                                                                  var10003 /= 17516L ^ 8437537746578975829L;
                                                               }
                                                         }

                                                         var8 = var10 / (-2027586698136629456L >>> "\u0000\u0000".length());
                                                      }
                                                   }
                                                }

                                                var10001 = 26306 ^ -1011296293;
                                             }
                                          }
                                    }

                                    var7 = var14 / (19385L ^ -2203186769694674623L);
                                 }
                              }

                              var10001 = 4936 ^ 1303426376;
                           }
                        }
                     }

                     var10004 = -926984180 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10000 = 18428 ^ 203355631;
         }
      }
   }
}
