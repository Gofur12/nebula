package sdk;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

enum ModernCompactStringHash implements StringHash {
   INSTANCE;

   private static final boolean enableCompactStrings;
   private static final Access<byte[]> compactLatin1Access;
   private static final long valueOffset;
   private static long Ꮸ;

   // $VF: Failed to inline enum fields
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      while (true) {
         long var40;
         int var10000 = (var40 = Ꮸ - (3374L ^ 506651207830988787L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
         if (Ꮸ != (3374L ^ 506651207830988787L)) {
            if (var10000 == (4902 ^ -4903)) {
               ModernCompactStringHash var8 = new ModernCompactStringHash;
               byte[] var3 = new byte[30185 ^ 30177];
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(25594 ^ -25546);
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(15166 ^ 15213);
               var3[31954 ^ 31958] = (byte)(260 >>> "\u0000\u0000".length());
               var3[31163 ^ 31164] = (byte)(276 >>> "\u0000\u0000".length());
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(268 >>> "\u0000\u0000".length());
               var3["".length() >>> "\u0000\u0000".length()] = (byte)(31530 ^ 31587);
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(336
                  >>> "\u0000\u0000".length());
               var3[31375 ^ 31370] = (byte)(312 >>> "\u0000\u0000".length());
               var3["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(10744 ^ 10678);

               while (true) {
                  long var41;
                  int var10004 = (var41 = Ꮸ - (16318L ^ -4200408701679697997L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                  if (Ꮸ != (16318L ^ -4200408701679697997L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        var8./* $VF: Unable to resugar constructor */<init>();
                        long var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case 823799422:
                                 var10001 = 5582L ^ -3853319444832752773L;
                                 break;
                              case 1478944522:
                              default:
                                 INSTANCE = var8;
                                 long var9 = Ꮸ;

                                 while (true) {
                                    long var21;
                                    switch ((int)var9) {
                                       case -1064058757:
                                          var21 = 12232L ^ 1476321542900282073L;
                                          break;
                                       case 1260132770:
                                          var21 = 27071L ^ -8326631731405548151L;
                                          break;
                                       case 1478944522:
                                       default:
                                          while (true) {
                                             long var42;
                                             int var23 = (var42 = Ꮸ - (16147L ^ 7260743471028812424L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                             if (Ꮸ != (16147L ^ 7260743471028812424L)) {
                                                if (var23 == (28978 ^ -28979)) {
                                                   while (true) {
                                                      long var43;
                                                      var10000 = (var43 = Ꮸ - (28400L ^ 1149544832902414619L)) == 0L ? 0 : (var43 < 0L ? -1 : 1);
                                                      if (Ꮸ != (28400L ^ 1149544832902414619L)) {
                                                         if (var10000 == (29688 ^ -29689)) {
                                                            var10001 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10001) {
                                                                  case -1387868060:
                                                                     var10001 = (16221L ^ -2514874653231571454L) / (31211L ^ -2318273043686458621L);
                                                                     break;
                                                                  case 1478944522:
                                                                  default:
                                                                     compactLatin1Access = CompactLatin1CharSequenceAccess.INSTANCE;

                                                                     try {
                                                                        var3 = new byte[11665 ^ 11668];
                                                                        var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                              .length()
                                                                           >>> "\u0000\u0000".length()] = (byte)(328 >>> "\u0000\u0000".length());
                                                                        var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                              .length()
                                                                           >>> "\u0000\u0000".length()] = (byte)(404 >>> "\u0000\u0000".length());
                                                                        var3[5246 ^ 5246] = (byte)(472 >>> "\u0000\u0000".length());
                                                                        var3[21366 ^ 21364] = (byte)(432 >>> "\u0000\u0000".length());
                                                                        var3["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(388
                                                                           >>> "\u0000\u0000".length());
                                                                        var3[5825 ^ 5826] = (byte)(468 >>> "\u0000\u0000".length());
                                                                        String var26 = new String(var3);
                                                                        long var10002 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var10002) {
                                                                              case 1478944522:
                                                                              default:
                                                                                 Field var0 = String.class.getDeclaredField(var26);
                                                                                 long var15 = Ꮸ;

                                                                                 while (true) {
                                                                                    long var20;
                                                                                    switch ((int)var15) {
                                                                                       case -2062090741:
                                                                                          var20 = 2643L ^ -4572665684051624742L;
                                                                                          break;
                                                                                       case -1267324078:
                                                                                          var20 = 29009L ^ 959854439399603009L;
                                                                                          break;
                                                                                       case 1478944522:
                                                                                       default:
                                                                                          while (true) {
                                                                                             long var44;
                                                                                             int var32 = (var44 = Ꮸ - (26384L ^ 5539888837151464996L)) == 0L
                                                                                                ? 0
                                                                                                : (var44 < 0L ? -1 : 1);
                                                                                             if (Ꮸ != (26384L ^ 5539888837151464996L)) {
                                                                                                if (var32 == (28386 ^ -28387)) {
                                                                                                   long var16 = UnsafeAccess.UNSAFE.objectFieldOffset(var0);
                                                                                                   var10001 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      switch ((int)var10001) {
                                                                                                         case -1886705288:
                                                                                                            var10001 = 2328L ^ -683143182554897202L;
                                                                                                            break;
                                                                                                         case -930214652:
                                                                                                            var10001 = 14912L ^ -565054597834413813L;
                                                                                                            break;
                                                                                                         case 1478944522:
                                                                                                         default:
                                                                                                            valueOffset = var16;

                                                                                                            while (true) {
                                                                                                               long var45;
                                                                                                               var10000 = (
                                                                                                                        var45 = Ꮸ
                                                                                                                           - (14327L ^ -8741845310679004040L)
                                                                                                                     )
                                                                                                                     == 0L
                                                                                                                  ? 0
                                                                                                                  : (var45 < 0L ? -1 : 1);
                                                                                                               if (Ꮸ != (14327L ^ -8741845310679004040L)) {
                                                                                                                  if (var10000 == (29860 ^ 29861)) {
                                                                                                                     Unsafe var19 = UnsafeAccess.UNSAFE;
                                                                                                                     var3 = new byte[3496 ^ 3497];
                                                                                                                     var3[28112 ^ 28112] = (byte)(4046 ^ -4023);
                                                                                                                     var3[2102 ^ 2102] = (byte)(27331 ^ 27266);
                                                                                                                     String var28 = new String(var3);
                                                                                                                     var10002 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        switch ((int)var10002) {
                                                                                                                           case -192525461:
                                                                                                                              var10002 = 27588L
                                                                                                                                 ^ -2299999560064338513L;
                                                                                                                              break;
                                                                                                                           case 171262296:
                                                                                                                              var10002 = 16560L
                                                                                                                                 ^ -5211716327354521369L;
                                                                                                                              break;
                                                                                                                           case 1478944522:
                                                                                                                           default:
                                                                                                                              while (true) {
                                                                                                                                 long var46;
                                                                                                                                 int var37 = (
                                                                                                                                          var46 = Ꮸ
                                                                                                                                             - (
                                                                                                                                                2879L
                                                                                                                                                   ^ 7986564807811880958L
                                                                                                                                             )
                                                                                                                                       )
                                                                                                                                       == 0L
                                                                                                                                    ? 0
                                                                                                                                    : (var46 < 0L ? -1 : 1);
                                                                                                                                 if (Ꮸ
                                                                                                                                    != (
                                                                                                                                       2879L
                                                                                                                                          ^ 7986564807811880958L
                                                                                                                                    )) {
                                                                                                                                    if (var37
                                                                                                                                       == (24220 ^ -24221)) {
                                                                                                                                       byte[] var1 = (byte[])var19.getObject(
                                                                                                                                          var28, valueOffset
                                                                                                                                       );

                                                                                                                                       while (true) {
                                                                                                                                          long var47;
                                                                                                                                          int var29 = (
                                                                                                                                                   var47 = Ꮸ
                                                                                                                                                      - (
                                                                                                                                                         16256L
                                                                                                                                                            ^ 8552188736905426810L
                                                                                                                                                      )
                                                                                                                                                )
                                                                                                                                                == 0L
                                                                                                                                             ? 0
                                                                                                                                             : (
                                                                                                                                                var47 < 0L
                                                                                                                                                   ? -1
                                                                                                                                                   : 1
                                                                                                                                             );
                                                                                                                                          if (Ꮸ
                                                                                                                                             != (
                                                                                                                                                16256L
                                                                                                                                                   ^ 8552188736905426810L
                                                                                                                                             )) {
                                                                                                                                             if (var29
                                                                                                                                                == (
                                                                                                                                                   11699
                                                                                                                                                      ^ -11700
                                                                                                                                                )) {
                                                                                                                                                enableCompactStrings = (boolean)("\u0000\u0000\u0000\u0000"
                                                                                                                                                            .length()
                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                            .length()
                                                                                                                                                      == var1.length
                                                                                                                                                   ? 7497
                                                                                                                                                      ^ 7496
                                                                                                                                                   : ""
                                                                                                                                                         .length()
                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                         .length());
                                                                                                                                                return;
                                                                                                                                             }

                                                                                                                                             int var30 = 5364
                                                                                                                                                ^ -1439702597;
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                    }

                                                                                                                                    var37 = -1272273004
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length();
                                                                                                                                 }
                                                                                                                              }
                                                                                                                        }

                                                                                                                        var10002 /= 28321L
                                                                                                                           ^ -7307844695720355761L;
                                                                                                                     }
                                                                                                                  }

                                                                                                                  var10000 = 14518 ^ -1791227593;
                                                                                                               }
                                                                                                            }
                                                                                                      }

                                                                                                      var10001 /= 19512L ^ -6453681298494873676L;
                                                                                                   }
                                                                                                }

                                                                                                int var33 = 15087 ^ -333085475;
                                                                                             }
                                                                                          }
                                                                                    }

                                                                                    var15 = var20 / (5281L ^ 6860554247489703869L);
                                                                                 }
                                                                              case 1913987998:
                                                                                 var10002 = (17969L ^ -7216402114425582582L) / (12862L ^ -1260203959347856105L);
                                                                           }
                                                                        }
                                                                     } catch (NoSuchFieldException var4) {
                                                                        while (true) {
                                                                           long var48;
                                                                           var10000 = (var48 = Ꮸ - (4789L ^ -3377698554795455037L)) == 0L
                                                                              ? 0
                                                                              : (var48 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (4789L ^ -3377698554795455037L)) {
                                                                              if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                 AssertionError var14 = new AssertionError;

                                                                                 while (true) {
                                                                                    long var49;
                                                                                    int var10003 = (var49 = Ꮸ - (27226L ^ -3702033689251273311L)) == 0L
                                                                                       ? 0
                                                                                       : (var49 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (27226L ^ -3702033689251273311L)) {
                                                                                       if (var10003
                                                                                          == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                          var14./* $VF: Unable to resugar constructor */<init>(var4);
                                                                                          throw var14;
                                                                                       }

                                                                                       var10003 = 19793 ^ -1862705296;
                                                                                    }
                                                                                 }
                                                                              }

                                                                              var10000 = 32279 ^ -26742372;
                                                                           }
                                                                        }
                                                                     }
                                                               }
                                                            }
                                                         }

                                                         var10000 = 8185 ^ 493547814;
                                                      }
                                                   }
                                                }

                                                int var24 = 6375 ^ 778113451;
                                             }
                                          }
                                    }

                                    var9 = var21 / (8473L ^ 3655836960932940766L);
                                 }
                              case 2092334572:
                                 var10001 = 6937L ^ -8569834875834629698L;
                           }

                           var10001 /= 27799L ^ -3985773688947360063L;
                        }
                     }

                     var10004 = 30673 ^ -237121178;
                  }
               }
            }

            var10000 = 28981 ^ -1398722855;
         }
      }
   }

   @Override
   public long longHash(String var1, LongHashFunction var2, int var3, int var4) {
      while (true) {
         long var25;
         int var10001 = (var25 = Ꮸ - (13557L ^ 6586463535415017716L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
         if (Ꮸ != (13557L ^ 6586463535415017716L)) {
            if (var10001 == (25670 ^ -25671)) {
               int var5 = var1.length();
               if (var4 > 0 && var5 > 0) {
                  while (true) {
                     long var26;
                     int var10000 = (var26 = Ꮸ - (5871L ^ 3600935785432859990L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                     if (Ꮸ != (5871L ^ 3600935785432859990L)) {
                        if (var10000 == (19420 ^ -19421)) {
                           while (true) {
                              long var27;
                              int var10002 = (var27 = Ꮸ - (9581L ^ 8928634467757644248L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                              if (Ꮸ != (9581L ^ 8928634467757644248L)) {
                                 if (var10002 == (1005 ^ -1006)) {
                                    long var18 = Ꮸ;

                                    while (true) {
                                       switch ((int)var18) {
                                          case -1839576325:
                                             var18 = 9204930622984708824L >>> "\u0000\u0000".length();
                                             break;
                                          case 190594056:
                                             var18 = 31799L ^ -2341144528210904179L;
                                             break;
                                          case 1478944522:
                                          default:
                                             byte[] var6 = (byte[])UnsafeAccess.UNSAFE.getObject(var1, valueOffset);

                                             while (true) {
                                                long var28;
                                                var10000 = (var28 = Ꮸ - (28884L ^ -5381676306656815899L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                                                if (Ꮸ != (28884L ^ -5381676306656815899L)) {
                                                   if (var10000 == (19899 ^ 19898)) {
                                                      if (enableCompactStrings && var5 == var6.length) {
                                                         while (true) {
                                                            long var29;
                                                            int var20 = (var29 = Ꮸ - (16812L ^ 9109741903156948868L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                                            if (Ꮸ != (16812L ^ 9109741903156948868L)) {
                                                               if (var20 == (29665 ^ -29666)) {
                                                                  Util.checkArrayOffs(var5, var3, var4);

                                                                  while (true) {
                                                                     long var30;
                                                                     var10002 = (var30 = Ꮸ - (8730012775577494612L >>> "\u0000\u0000".length())) == 0L
                                                                        ? 0
                                                                        : (var30 < 0L ? -1 : 1);
                                                                     if (var10002 != 0) {
                                                                        if (var10002 == (20165 ^ -20166)) {
                                                                           Access var16 = compactLatin1Access;

                                                                           while (true) {
                                                                              long var31;
                                                                              int var10005 = (var31 = Ꮸ - (1446304869706566840L >>> "\u0000\u0000".length()))
                                                                                    == 0L
                                                                                 ? 0
                                                                                 : (var31 < 0L ? -1 : 1);
                                                                              if (var10005 != 0) {
                                                                                 if (var10005 == (23637 ^ -23638)) {
                                                                                    return var2.hash(
                                                                                       var6,
                                                                                       var16,
                                                                                       var3 * (8L >>> "\u0000\u0000".length()),
                                                                                       var4 * (11115L ^ 11113L)
                                                                                    );
                                                                                 }

                                                                                 var10005 = 1956554516 >>> "\u0000\u0000".length();
                                                                              }
                                                                           }
                                                                        }

                                                                        var10002 = 23775 ^ -560650338;
                                                                     }
                                                                  }
                                                               }

                                                               int var21 = 17391 ^ -799890206;
                                                            }
                                                         }
                                                      }

                                                      var10002 = var3 * (3808 ^ 3810);
                                                      int var19 = var4
                                                         * ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                      long var10004 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10004) {
                                                            case -1482904655:
                                                               var10004 = 28907L ^ 7681842798516757092L;
                                                               break;
                                                            case 440034565:
                                                               var10004 = 26506L ^ 8402731829550946962L;
                                                               break;
                                                            case 1478944522:
                                                            default:
                                                               return var2.hashBytes(var6, var10002, var19);
                                                            case 2082453443:
                                                               var10004 = -3365478324271061236L >>> "\u0000\u0000".length();
                                                         }

                                                         var10004 /= 21761L ^ -2187991284011453010L;
                                                      }
                                                   }

                                                   var10000 = 15427 ^ -1716514562;
                                                }
                                             }
                                       }

                                       var18 /= 6113925032671419112L >>> "\u0000\u0000".length();
                                    }
                                 }

                                 var10002 = 9982 ^ 87138466;
                              }
                           }
                        }

                        var10000 = 30187 ^ -674901599;
                     }
                  }
               }

               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case 248406267:
                        var10003 = 10688L ^ -3328634623712414795L;
                        break;
                     case 520184699:
                        var10003 = 3104L ^ 5629486066211088852L;
                        break;
                     case 1478944522:
                     default:
                        Util.checkArrayOffs(var5, var3, var4);
                        long var11 = Ꮸ;

                        while (true) {
                           switch ((int)var11) {
                              case -150092178:
                                 var11 = (8622L ^ 1741249635543941091L) / (-6187236077519114340L >>> "\u0000\u0000".length());
                                 break;
                              case 1478944522:
                              default:
                                 return var2.hashVoid();
                           }
                        }
                  }

                  var10003 /= 25083L ^ 8298059503379992931L;
               }
            }

            var10001 = -644128884 >>> "\u0000\u0000".length();
         }
      }
   }

   ModernCompactStringHash() {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -31507609:
               var10003 = 14583L ^ -3832346375933721827L;
               break;
            case 1161089705:
               var10003 = 21499L ^ 6731486063959151554L;
               break;
            case 1478944522:
            default:
               super(怀, 怀);
               return;
         }

         var10003 /= 30183L ^ -2488283079077161679L;
      }
   }

   @Override
   public void hash(String var1, LongTupleHashFunction var2, int var3, int var4, long[] var5) {
      while (true) {
         long var24;
         int var10001 = (var24 = Ꮸ - (28637L ^ -3653737176041403876L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
         if (Ꮸ != (28637L ^ -3653737176041403876L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               int var6 = var1.length();
               if (var4 > 0 && var6 > 0) {
                  long var10000 = Ꮸ;

                  while (true) {
                     switch ((int)var10000) {
                        case 423435167:
                           var10000 = 15540L ^ 5893980695976615089L;
                           break;
                        case 645772506:
                           var10000 = 26173L ^ -2960764572011532908L;
                           break;
                        case 1478944522:
                        default:
                           while (true) {
                              long var25;
                              int var13 = (var25 = Ꮸ - (30545L ^ 8847626461562782336L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                              if (Ꮸ != (30545L ^ 8847626461562782336L)) {
                                 if (var13 == (7173 ^ -7174)) {
                                    long var19 = Ꮸ;

                                    while (true) {
                                       switch ((int)var19) {
                                          case 1478944522:
                                          default:
                                             byte[] var7 = (byte[])UnsafeAccess.UNSAFE.getObject(var1, valueOffset);

                                             while (true) {
                                                long var26;
                                                int var8 = (var26 = Ꮸ - (3422L ^ -4174224061858348770L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                                                if (Ꮸ != (3422L ^ -4174224061858348770L)) {
                                                   if (var8 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                      if (enableCompactStrings && var6 == var7.length) {
                                                         var19 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var19) {
                                                               case 479975747:
                                                                  var19 = 31736L ^ 6571208243424845050L;
                                                                  break;
                                                               case 768757790:
                                                                  var19 = 11981L ^ 6003910173979761139L;
                                                                  break;
                                                               case 1478944522:
                                                               default:
                                                                  Util.checkArrayOffs(var6, var3, var4);

                                                                  while (true) {
                                                                     long var27;
                                                                     var13 = (var27 = Ꮸ - (26472L ^ -105082790136211099L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (26472L ^ -105082790136211099L)) {
                                                                        if (var13 == (7864 ^ -7865)) {
                                                                           var19 = var3 * (28188L ^ 28190L);
                                                                           long var10004 = var4 * (18661L ^ 18663L);
                                                                           long var10006 = Ꮸ;

                                                                           while (true) {
                                                                              switch ((int)var10006) {
                                                                                 case 471558366:
                                                                                    var10006 = (15478L ^ 7099146174629391837L) / (840L ^ 2761556154529598740L);
                                                                                    break;
                                                                                 case 1478944522:
                                                                                 default:
                                                                                    var2.hash(var7, compactLatin1Access, var19, var10004, var5);
                                                                                    return;
                                                                              }
                                                                           }
                                                                        }

                                                                        var13 = 39984924 >>> "\u0000\u0000".length();
                                                                     }
                                                                  }
                                                            }

                                                            var19 /= -8801933962196983492L >>> "\u0000\u0000".length();
                                                         }
                                                      } else {
                                                         var13 = var3
                                                            * ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                         int var20 = var4
                                                            * ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                         long var10005 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var10005) {
                                                               case -2114209253:
                                                                  var10005 = (9788L ^ 5168640134625831039L) / (32566L ^ 6136538056828114206L);
                                                                  break;
                                                               case 1478944522:
                                                               default:
                                                                  var2.hashBytes(var7, var13, var20, var5);
                                                                  return;
                                                            }
                                                         }
                                                      }
                                                   }

                                                   int var9 = 30323 ^ -299559672;
                                                }
                                             }
                                          case 1917367075:
                                             var19 = (29973L ^ 7953786374890930106L) / (2817L ^ 5308972286341730330L);
                                       }
                                    }
                                 }

                                 var13 = 13098 ^ 1341893616;
                              }
                           }
                     }

                     var10000 /= 830L ^ -6161058878222161654L;
                  }
               } else {
                  while (true) {
                     long var28;
                     int var10003 = (var28 = Ꮸ - (14715L ^ -4679974050212260354L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                     if (Ꮸ != (14715L ^ -4679974050212260354L)) {
                        if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           Util.checkArrayOffs(var6, var3, var4);
                           long var10002 = Ꮸ;

                           while (true) {
                              switch ((int)var10002) {
                                 case -1997179944:
                                    var10002 = 19390L ^ -3523549078978115837L;
                                    break;
                                 case -259173348:
                                    var10002 = 22726L ^ 6191881920749530782L;
                                    break;
                                 case 1478944522:
                                 default:
                                    var2.hashVoid(var5);
                                    return;
                              }

                              var10002 /= 2832L ^ 922831498761619359L;
                           }
                        }

                        var10003 = 820807468 >>> "\u0000\u0000".length();
                     }
                  }
               }
            }

            var10001 = 11111 ^ -1344627005;
         }
      }
   }
}
