package sdk;

import java.nio.ByteOrder;

final class Primitives {
   private static long Ꮸ;
   private static final Primitives.ByteOrderHelper H2LE;
   private static final Primitives.ByteOrderHelper H2BE;
   static final boolean NATIVE_LITTLE_ENDIAN;

   static long nativeToLittleEndian(long var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1875546570:
               var10000 = (8581228805252516172L >>> "\u0000\u0000".length()) / (-3448441849867924804L >>> "\u0000\u0000".length());
               break;
            case -1609302317:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2LE.adjustByteOrder(var0);
                     case 257181070:
                        var10002 = 5441L ^ 3280699831515769778L;
                        break;
                     case 439612178:
                        var10002 = 4373L ^ -6378564050478560788L;
                  }

                  var10002 /= 22242L ^ -6323879489684382229L;
               }
         }
      }
   }

   static char nativeToLittleEndian(char var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1609302317:
            default:
               while (true) {
                  long var3;
                  int var10002 = (var3 = Ꮸ - (21600L ^ -7836221383246264489L)) == 0L ? 0 : (var3 < 0L ? -1 : 1);
                  if (Ꮸ != (21600L ^ -7836221383246264489L)) {
                     if (var10002 == (6674 ^ 6675)) {
                        return H2LE.adjustByteOrder(var0);
                     }

                     var10002 = 32505 ^ 913056029;
                  }
               }
            case -532478731:
               var10000 = -1293283741327393780L >>> "\u0000\u0000".length();
               break;
            case 1020259370:
               var10000 = 14347L ^ -8052424423304071535L;
         }

         var10000 /= 18785L ^ -5831562307258469036L;
      }
   }

   static int unsignedShort(int var0) {
      return var0 & 262140 >>> "\u0000\u0000".length();
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1609302317:
            default:
               ByteOrder var1 = ByteOrder.nativeOrder();
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -1609302317:
                     default:
                        while (true) {
                           long var28;
                           int var15 = (var28 = Ꮸ - (23430L ^ -1511774180044790667L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                           if (Ꮸ != (23430L ^ -1511774180044790667L)) {
                              if (var15 == (26912 ^ -26913)) {
                                 NATIVE_LITTLE_ENDIAN = (boolean)(var1 == ByteOrder.LITTLE_ENDIAN
                                    ? "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()
                                    : 16971 ^ 16971);

                                 while (true) {
                                    long var29;
                                    int var2 = (var29 = Ꮸ - (29399L ^ -5844271284147770896L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                    if (Ꮸ != (29399L ^ -5844271284147770896L)) {
                                       if (var2 == (4047 ^ -4048)) {
                                          Primitives.ByteOrderHelper var6;
                                          if (NATIVE_LITTLE_ENDIAN) {
                                             var10000 = Ꮸ;

                                             label202:
                                             while (true) {
                                                switch ((int)var10000) {
                                                   case -1609302317:
                                                   default:
                                                      var6 = new Primitives.ByteOrderHelper;

                                                      while (true) {
                                                         long var30;
                                                         int var22 = (var30 = Ꮸ - (6058L ^ 3584404234710056947L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                                                         if (Ꮸ != (6058L ^ 3584404234710056947L)) {
                                                            if (var22 == (11735 ^ -11736)) {
                                                               var6./* $VF: Unable to resugar constructor */<init>();
                                                               break label202;
                                                            }

                                                            var22 = 10440 ^ 445982606;
                                                         }
                                                      }
                                                   case -757798871:
                                                      var10000 = (5600L ^ 6901550218653606618L) / (-4608876485841002384L >>> "\u0000\u0000".length());
                                                }
                                             }
                                          } else {
                                             label213:
                                             while (true) {
                                                long var31;
                                                int var4 = (var31 = Ꮸ - (8262L ^ -1699977925772118061L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                                                if (Ꮸ != (8262L ^ -1699977925772118061L)) {
                                                   if (var4 == (22483 ^ -22484)) {
                                                      var6 = new Primitives.ByteOrderHelperReverse;
                                                      long var10003 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10003) {
                                                            case -1609302317:
                                                            default:
                                                               var6./* $VF: Unable to resugar constructor */<init>();
                                                               break label213;
                                                            case -38000040:
                                                               var10003 = 18793L ^ -4923274743604290459L;
                                                               break;
                                                            case 541976812:
                                                               var10003 = 30958L ^ 1337765609222519655L;
                                                               break;
                                                            case 1940675745:
                                                               var10003 = 31438L ^ -8248162730916564482L;
                                                         }

                                                         var10003 /= 638564937290493440L >>> "\u0000\u0000".length();
                                                      }
                                                   }

                                                   int var5 = 2195 ^ -931981951;
                                                }
                                             }
                                          }

                                          while (true) {
                                             long var32;
                                             int var17 = (var32 = Ꮸ - (30919L ^ -881855434444147582L)) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                                             if (Ꮸ != (30919L ^ -881855434444147582L)) {
                                                if (var17 == (32370 ^ -32371)) {
                                                   H2LE = var6;
                                                   var10000 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10000) {
                                                         case -1896380844:
                                                            var10000 = 5732L ^ -4642496278852013475L;
                                                            break;
                                                         case -1609302317:
                                                         default:
                                                            Primitives.ByteOrderHelper var12;
                                                            if (NATIVE_LITTLE_ENDIAN) {
                                                               var10000 = Ꮸ;

                                                               label165:
                                                               while (true) {
                                                                  switch ((int)var10000) {
                                                                     case -1609302317:
                                                                     default:
                                                                        var12 = new Primitives.ByteOrderHelperReverse;
                                                                        long var24 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var24) {
                                                                              case -1609302317:
                                                                              default:
                                                                                 var12./* $VF: Unable to resugar constructor */<init>();
                                                                                 break label165;
                                                                              case -1369696302:
                                                                                 var24 = 23667L ^ -6458873347694274447L;
                                                                                 break;
                                                                              case -1299843595:
                                                                                 var24 = 14896L ^ -758512327457365219L;
                                                                                 break;
                                                                              case 1144855339:
                                                                                 var24 = 25762L ^ -4888341607426526012L;
                                                                           }

                                                                           var24 /= 6819L ^ 2433707583956142681L;
                                                                        }
                                                                     case -272136654:
                                                                        var10000 = 6452361778480090948L >>> "\u0000\u0000".length();
                                                                        break;
                                                                     case -127468302:
                                                                        var10000 = 22059L ^ -4773474126402054187L;
                                                                  }

                                                                  var10000 /= 24833L ^ -4909997062609446283L;
                                                               }
                                                            } else {
                                                               var10000 = Ꮸ;

                                                               label151:
                                                               while (true) {
                                                                  switch ((int)var10000) {
                                                                     case -1609302317:
                                                                     default:
                                                                        var12 = new Primitives.ByteOrderHelper;
                                                                        long var26 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var26) {
                                                                              case -1609302317:
                                                                              default:
                                                                                 var12./* $VF: Unable to resugar constructor */<init>();
                                                                                 break label151;
                                                                              case -536678648:
                                                                                 var26 = 17786L ^ -3313135757569239033L;
                                                                                 break;
                                                                              case 896433999:
                                                                                 var26 = 26563L ^ -4080210585637472068L;
                                                                           }

                                                                           var26 /= 21324L ^ 5753797050691358000L;
                                                                        }
                                                                     case 563102388:
                                                                        var10000 = 17044L ^ 8277873590116336922L;
                                                                        break;
                                                                     case 1906399058:
                                                                        var10000 = 26892L ^ 7480863059005287445L;
                                                                  }

                                                                  var10000 /= 29737L ^ -8620764649736891699L;
                                                               }
                                                            }

                                                            while (true) {
                                                               long var33;
                                                               int var19 = (var33 = Ꮸ - (25999L ^ 7274449397111238213L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                                                               if (Ꮸ != (25999L ^ 7274449397111238213L)) {
                                                                  if (var19 == (3145 ^ -3146)) {
                                                                     H2BE = var12;
                                                                     return;
                                                                  }

                                                                  int var20 = 6457 ^ -2048139686;
                                                               }
                                                            }
                                                         case 519710784:
                                                            var10000 = 8872L ^ -5512272324388598536L;
                                                      }

                                                      var10000 /= 10449L ^ 5004816725507994393L;
                                                   }
                                                }

                                                int var18 = 30879 ^ 785538826;
                                             }
                                          }
                                       }

                                       int var3 = 15937 ^ -1076856792;
                                    }
                                 }
                              }

                              int var16 = 20256 ^ 2028460275;
                           }
                        }
                     case -1474553625:
                        var10001 = (5760L ^ -6454105924373962932L) / (4153L ^ -8600347135927102585L);
                  }
               }
            case -1296232123:
               var10000 = 21203L ^ 6778144475046137468L;
               break;
            case 1350627171:
               var10000 = 5387982981422322636L >>> "\u0000\u0000".length();
               break;
            case 1413835625:
               var10000 = 1461L ^ 6975327568602531253L;
         }

         var10000 /= 3592L ^ 3125121695769892004L;
      }
   }

   static short nativeToLittleEndian(short var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1894451236:
               var10000 = 25545L ^ -8868917324608913078L;
               break;
            case -1609302317:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2LE.adjustByteOrder(var0);
                     case -660433214:
                        var10002 = 7976L ^ -4035621388599907453L;
                        break;
                     case 296263244:
                        var10002 = 18473L ^ -4223111134496675036L;
                  }

                  var10002 /= 20749L ^ -6346164132309971852L;
               }
            case -256212470:
               var10000 = 14381L ^ -3875008134934039693L;
         }

         var10000 /= 12274L ^ 7286479107837037492L;
      }
   }

   static long unsignedInt(int var0) {
      return var0 & (20533L ^ 4294946762L);
   }

   static int unsignedByte(int var0) {
      return var0
         & (
            "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                  .length()
               ^ 171
         );
   }

   static int nativeToBigEndian(int var0) {
      while (true) {
         long var3;
         int var10000 = (var3 = Ꮸ - (27905L ^ -444753604425688293L)) == 0L ? 0 : (var3 < 0L ? -1 : 1);
         if (Ꮸ != (27905L ^ -444753604425688293L)) {
            if (var10000 == (16061 ^ -16062)) {
               while (true) {
                  long var4;
                  int var10002 = (var4 = Ꮸ - (1279L ^ -4039761870951619062L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (1279L ^ -4039761870951619062L)) {
                     if (var10002 == (22572 ^ -22573)) {
                        return H2BE.adjustByteOrder(var0);
                     }

                     var10002 = 6882 ^ 707723536;
                  }
               }
            }

            var10000 = 896984164 >>> "\u0000\u0000".length();
         }
      }
   }

   static long nativeToBigEndian(long var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1609302317:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2BE.adjustByteOrder(var0);
                     case 1506483142:
                        var10002 = 5159555776872415912L >>> "\u0000\u0000".length();
                        break;
                     case 1537409439:
                        var10002 = 17600L ^ -1188813253382314505L;
                  }

                  var10002 /= 28995L ^ 2913574534742068447L;
               }
            case 506398100:
               var10000 = (22660L ^ 4833505040744634354L) / (28614L ^ -299933361730524221L);
         }
      }
   }

   static int nativeToLittleEndian(int var0) {
      while (true) {
         long var3;
         int var10000 = (var3 = Ꮸ - (21202L ^ 4944156567813797102L)) == 0L ? 0 : (var3 < 0L ? -1 : 1);
         if (Ꮸ != (21202L ^ 4944156567813797102L)) {
            if (var10000 == (14216 ^ -14217)) {
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2LE.adjustByteOrder(var0);
                     case -1272490304:
                        var10002 = 7415L ^ -6494727544566332863L;
                        break;
                     case -721301624:
                        var10002 = 9784L ^ -4399407357395785240L;
                        break;
                     case 776850390:
                        var10002 = 30191L ^ 6701551922262133568L;
                  }

                  var10002 /= 6895L ^ -2544766809820122048L;
               }
            }

            var10000 = 10556 ^ 121696385;
         }
      }
   }

   static char nativeToBigEndian(char var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1609302317:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2BE.adjustByteOrder(var0);
                     case 729874269:
                        var10002 = 29967L ^ -8551880021016139906L;
                        break;
                     case 1529987826:
                        var10002 = 6808L ^ 4426397012129500403L;
                        break;
                     case 2045686550:
                        var10002 = 23977L ^ 3132763410364288652L;
                  }

                  var10002 /= 24970L ^ -1798610758133786786L;
               }
            case -363037161:
               var10000 = 2532L ^ 6550305184648282972L;
               break;
            case 497626209:
               var10000 = 19405L ^ -8089035069990480534L;
               break;
            case 2021449606:
               var10000 = 18634L ^ 4882577734466595895L;
         }

         var10000 /= 11660L ^ -7524507010733697058L;
      }
   }

   static short nativeToBigEndian(short var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1790023856:
               var10000 = 15502L ^ 7191262330788815641L;
               break;
            case -1609302317:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1609302317:
                     default:
                        return H2BE.adjustByteOrder(var0);
                     case 1955110465:
                        var10002 = (26755L ^ -4116548134797146188L) / (-8197616878481167100L >>> "\u0000\u0000".length());
                  }
               }
            case -1523316179:
               var10000 = 603L ^ -4669743022472290042L;
               break;
            case -1114089863:
               var10000 = 22389L ^ 3374814773918019150L;
         }

         var10000 /= 20655L ^ 1307966899008943259L;
      }
   }

   private Primitives() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (28231L ^ 8862639063982644746L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (28231L ^ 8862639063982644746L)) {
            if (var10001 == (2805 ^ -2806)) {
               super();
               return;
            }

            var10001 = -185550284 >>> "\u0000\u0000".length();
         }
      }
   }

   private static class ByteOrderHelper {
      protected static long Ꮸ;

      int adjustByteOrder(int var1) {
         return var1;
      }

      char adjustByteOrder(char var1) {
         return var1;
      }

      long adjustByteOrder(long var1) {
         return var1;
      }

      private ByteOrderHelper() {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1664849053:
                  var10001 = 14771L ^ 2269595572193929956L;
                  break;
               case 838829225:
               default:
                  super();
                  return;
               case 848474820:
                  var10001 = 23171L ^ 7678212412934910462L;
                  break;
               case 906316180:
                  var10001 = 3290L ^ 8324513369690074460L;
            }

            var10001 /= 10880L ^ -3674952798935199404L;
         }
      }

      short adjustByteOrder(short var1) {
         return var1;
      }
   }

   private static class ByteOrderHelperReverse extends Primitives.ByteOrderHelper {
      public static long Ꮸ;

      @Override
      int adjustByteOrder(int var1) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1656913241:
               default:
                  return Integer.reverseBytes(var1);
               case -543855274:
                  var10001 = 1625L ^ -3339136796354991251L;
                  break;
               case 1367035598:
                  var10001 = 30395L ^ 5941422599128475644L;
            }

            var10001 /= 10095L ^ -8969280507706469937L;
         }
      }

      @Override
      short adjustByteOrder(short var1) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1656913241:
               default:
                  return Short.reverseBytes(var1);
               case -608027694:
                  var10001 = (26858L ^ -4203064855940880711L) / (11325L ^ -2411771642751941206L);
            }
         }
      }

      private ByteOrderHelperReverse() {
         long var10002 = Ꮸ;

         while (true) {
            switch ((int)var10002) {
               case -1656913241:
               default:
                  super();
                  return;
               case -1492329987:
                  var10002 = -6171476408522742100L >>> "\u0000\u0000".length();
                  break;
               case -325149525:
                  var10002 = 10139L ^ 8981572593135648602L;
                  break;
               case 133420058:
                  var10002 = 1789L ^ -8010287669971645982L;
            }

            var10002 /= 18634L ^ 5658220977229229814L;
         }
      }

      @Override
      char adjustByteOrder(char var1) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1656913241:
               default:
                  return Character.reverseBytes(var1);
               case -1584730319:
                  var10001 = 26893L ^ -4870258265414633722L;
                  break;
               case -349261273:
                  var10001 = 2769L ^ 2709308871891616652L;
            }

            var10001 /= 17219L ^ -803895099863376299L;
         }
      }

      @Override
      long adjustByteOrder(long var1) {
         while (true) {
            long var4;
            int var10001 = (var4 = Ꮸ - (12663L ^ 3622676879844978952L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
            if (Ꮸ != (12663L ^ 3622676879844978952L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  return Long.reverseBytes(var1);
               }

               var10001 = 1031953120 >>> "\u0000\u0000".length();
            }
         }
      }
   }
}
