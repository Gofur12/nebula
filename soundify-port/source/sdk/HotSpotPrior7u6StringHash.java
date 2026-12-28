package sdk;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

enum HotSpotPrior7u6StringHash implements StringHash {
   INSTANCE;

   private static final long offsetOffset;
   private static long Ꮸ;
   private static final long valueOffset;

   @Override
   public void hash(String var1, LongTupleHashFunction var2, int var3, int var4, long[] var5) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1526561822:
               var10000 = 23941L ^ 1736079510071725275L;
               break;
            case -1262041228:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1262041228:
                     default:
                        while (true) {
                           long var17;
                           int var10003 = (var17 = Ꮸ - (23247L ^ -791565249491810903L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                           if (Ꮸ != (23247L ^ -791565249491810903L)) {
                              if (var10003 == (16296 ^ -16297)) {
                                 char[] var6 = (char[])UnsafeAccess.UNSAFE.getObject(var1, valueOffset);
                                 var10000 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10000) {
                                       case -1262041228:
                                       default:
                                          while (true) {
                                             long var18;
                                             int var12 = (var18 = Ꮸ - (18237L ^ 8327126530716037492L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                                             if (Ꮸ != (18237L ^ 8327126530716037492L)) {
                                                if (var12 == (5075 ^ -5076)) {
                                                   long var15 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var15) {
                                                         case -1262041228:
                                                         default:
                                                            int var7 = UnsafeAccess.UNSAFE.getInt(var1, offsetOffset);

                                                            while (true) {
                                                               long var19;
                                                               int var10005 = (var19 = Ꮸ - (32504L ^ -8577524288129502673L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                                               if (Ꮸ != (32504L ^ -8577524288129502673L)) {
                                                                  if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     var2.hashChars(var6, var7 + var3, var4, var5);
                                                                     return;
                                                                  }

                                                                  var10005 = 16176 ^ -713581153;
                                                               }
                                                            }
                                                         case -415351812:
                                                            var15 = (29594L ^ 3696910037840680287L) / (3217808926817950220L >>> "\u0000\u0000".length());
                                                      }
                                                   }
                                                }

                                                int var13 = 23249 ^ 1540587560;
                                             }
                                          }
                                       case -984683988:
                                          var10000 = 3821L ^ -7365847138539600263L;
                                          break;
                                       case 998738714:
                                          var10000 = -1332487337881309548L >>> "\u0000\u0000".length();
                                    }

                                    var10000 /= 22102L ^ -877823006168891489L;
                                 }
                              }

                              var10003 = 26015 ^ -1391226965;
                           }
                        }
                     case -468336235:
                        var10002 = 10568L ^ 8745359993244384610L;
                        break;
                     case -275104664:
                        var10002 = 11235L ^ 4404338506236028849L;
                        break;
                     case 157340601:
                        var10002 = 821L ^ -6094344349102430365L;
                  }

                  var10002 /= 2259L ^ -3759865481527598341L;
               }
            case 1304652532:
               var10000 = 1739L ^ -6177371825845348134L;
         }

         var10000 /= 15855L ^ 5474243814844065747L;
      }
   }

   // $VF: Failed to inline enum fields
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      while (true) {
         long var35;
         int var10000 = (var35 = Ꮸ - (6919L ^ -1508352714014739925L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
         if (Ꮸ != (6919L ^ -1508352714014739925L)) {
            if (var10000 == (24442 ^ -24443)) {
               HotSpotPrior7u6StringHash var8 = new HotSpotPrior7u6StringHash;
               byte[] var3 = new byte[24840 ^ 24832];
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(24195 ^ 24285);
               var3[8939 ^ 8936] = (byte)(5708 ^ 5656);
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(268 >>> "\u0000\u0000".length());
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                  >>> "\u0000\u0000".length()] = (byte)(312 >>> "\u0000\u0000".length());
               var3[4203 ^ 4203] = (byte)(9849 ^ 9776);
               var3["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(312 >>> "\u0000\u0000".length());
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(25883 ^ 25928);
               var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(260
                  >>> "\u0000\u0000".length());
               var3[13883 ^ 13884] = (byte)(29664 ^ 29605);
               String var10002 = new String(var3);
               int var10003 = "".length() >>> "\u0000\u0000".length();
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -2064082940:
                        var10004 = 22744L ^ 7727541082266641291L;
                        break;
                     case -1262041228:
                     default:
                        var8./* $VF: Unable to resugar constructor */<init>();

                        while (true) {
                           long var36;
                           int var10001 = (var36 = Ꮸ - (18538L ^ -3161737209470975783L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                           if (Ꮸ != (18538L ^ -3161737209470975783L)) {
                              if (var10001 == (21752 ^ -21753)) {
                                 INSTANCE = var8;
                                 long var9 = Ꮸ;

                                 while (true) {
                                    long var10;
                                    switch ((int)var9) {
                                       case -1428591117:
                                          var10 = 4122L ^ -2119322087256124045L;
                                          break;
                                       case -1262041228:
                                       default:
                                          HotSpotPrior7u6StringHash[] var11 = $values();
                                          long var21 = Ꮸ;

                                          while (true) {
                                             long var22;
                                             switch ((int)var21) {
                                                case -1262041228:
                                                default:
                                                   try {
                                                      var3 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                            .length()
                                                         >>> "\u0000\u0000".length()];
                                                      var3[29394 ^ 29394] = (byte)(5222 ^ -5127);
                                                      var3["".length() >>> "\u0000\u0000".length()] = (byte)(472 >>> "\u0000\u0000".length());
                                                      var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(3273
                                                         ^ 3237);
                                                      var3[19141 ^ 19137] = (byte)(404 >>> "\u0000\u0000".length());
                                                      var3[29423 ^ 29420] = (byte)(468 >>> "\u0000\u0000".length());
                                                      var3[12437 ^ 12436] = (byte)(19081 ^ 19176);

                                                      while (true) {
                                                         long var37;
                                                         int var28 = (var37 = Ꮸ - (29536L ^ -1532144862853298126L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                         if (Ꮸ != (29536L ^ -1532144862853298126L)) {
                                                            if (var28 == (17548 ^ -17549)) {
                                                               Field var0 = String.class.getDeclaredField(new String(var3));

                                                               while (true) {
                                                                  long var38;
                                                                  var10000 = (var38 = Ꮸ - (3701L ^ -5684231534637154325L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (3701L ^ -5684231534637154325L)) {
                                                                     if (var10000 == (6409 ^ -6410)) {
                                                                        long var30 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var30) {
                                                                              case -1262041228:
                                                                              default:
                                                                                 long var17 = UnsafeAccess.UNSAFE.objectFieldOffset(var0);
                                                                                 long var23 = Ꮸ;

                                                                                 while (true) {
                                                                                    long var24;
                                                                                    switch ((int)var23) {
                                                                                       case -1262041228:
                                                                                       default:
                                                                                          valueOffset = var17;
                                                                                          var3 = new byte[27591 ^ 27585];
                                                                                          var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                .length()
                                                                                             >>> "\u0000\u0000".length()] = (byte)(436
                                                                                             >>> "\u0000\u0000".length());
                                                                                          var3[21747 ^ 21744] = (byte)(460 >>> "\u0000\u0000".length());
                                                                                          var3[17591 ^ 17591] = (byte)(3746 ^ 3789);
                                                                                          var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                .length()
                                                                                             >>> "\u0000\u0000".length()] = (byte)(4871 ^ 4962);
                                                                                          var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                                                                             >>> "\u0000\u0000".length()] = (byte)(9476 ^ 9570);
                                                                                          var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                .length()
                                                                                             >>> "\u0000\u0000".length()] = (byte)(28909 ^ 28825);
                                                                                          var3["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(2539
                                                                                             ^ 2445);
                                                                                          String var25 = new String(var3);
                                                                                          long var31 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var31) {
                                                                                                case -1262041228:
                                                                                                default:
                                                                                                   Field var1 = String.class.getDeclaredField(var25);
                                                                                                   long var18 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      long var19;
                                                                                                      switch ((int)var18) {
                                                                                                         case -1799217031:
                                                                                                            var19 = 16806L ^ -2760759927561090436L;
                                                                                                            break;
                                                                                                         case -1464467360:
                                                                                                            var19 = 30293L ^ 7037771791486264709L;
                                                                                                            break;
                                                                                                         case -1262041228:
                                                                                                         default:
                                                                                                            long var32 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               switch ((int)var32) {
                                                                                                                  case -1730521001:
                                                                                                                     var32 = (5769L ^ 329015344469066794L)
                                                                                                                        / (19964L ^ 7821656466714811397L);
                                                                                                                     break;
                                                                                                                  case -1262041228:
                                                                                                                  default:
                                                                                                                     while (true) {
                                                                                                                        long var39;
                                                                                                                        var10001 = (
                                                                                                                                 var39 = Ꮸ
                                                                                                                                    - (
                                                                                                                                       31095L
                                                                                                                                          ^ -6841416840460775006L
                                                                                                                                    )
                                                                                                                              )
                                                                                                                              == 0L
                                                                                                                           ? 0
                                                                                                                           : (var39 < 0L ? -1 : 1);
                                                                                                                        if (Ꮸ
                                                                                                                           != (31095L ^ -6841416840460775006L)) {
                                                                                                                           if (var10001
                                                                                                                              == "\u0000\u0000\u0000\u0000"
                                                                                                                                    .length()
                                                                                                                                 >>> "\u0000\u0000".length()) {
                                                                                                                              offsetOffset = UnsafeAccess.UNSAFE
                                                                                                                                 .objectFieldOffset(var1);
                                                                                                                              return;
                                                                                                                           }

                                                                                                                           var10001 = 15813 ^ 2081203455;
                                                                                                                        }
                                                                                                                     }
                                                                                                               }
                                                                                                            }
                                                                                                         case -954089146:
                                                                                                            var19 = 10781L ^ -6045995646628098122L;
                                                                                                      }

                                                                                                      var18 = var19 / (9148L ^ -2885283277758826808L);
                                                                                                   }
                                                                                                case -172299685:
                                                                                                   var31 = (8661L ^ -7770229006735513776L)
                                                                                                      / (21528L ^ -4774428164006776178L);
                                                                                             }
                                                                                          }
                                                                                       case -565677865:
                                                                                          var24 = 30537L ^ -129493148880909975L;
                                                                                          break;
                                                                                       case 1739260689:
                                                                                          var24 = -3223612302749943816L >>> "\u0000\u0000".length();
                                                                                    }

                                                                                    var23 = var24 / (4275L ^ 2470616770063231215L);
                                                                                 }
                                                                              case -483547523:
                                                                                 var30 = (1881L ^ -9107909960365255276L) / (3854L ^ -205441268213216057L);
                                                                           }
                                                                        }
                                                                     }

                                                                     var10000 = 11173 ^ -1400290090;
                                                                  }
                                                               }
                                                            }

                                                            int var29 = 6082 ^ -1528836557;
                                                         }
                                                      }
                                                   } catch (NoSuchFieldException var4) {
                                                      while (true) {
                                                         long var40;
                                                         var10000 = (var40 = Ꮸ - (1564L ^ -481082064740778404L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                                         if (Ꮸ != (1564L ^ -481082064740778404L)) {
                                                            if (var10000 == (1455 ^ -1456)) {
                                                               AssertionError var14 = new AssertionError;
                                                               long var33 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var33) {
                                                                     case -1262041228:
                                                                     default:
                                                                        var14./* $VF: Unable to resugar constructor */<init>(var4);
                                                                        throw var14;
                                                                     case 1498348034:
                                                                        var33 = (16704L ^ -475683667052659457L) / (5637L ^ -2248874893168278719L);
                                                                  }
                                                               }
                                                            }

                                                            var10000 = 27666 ^ 1691008936;
                                                         }
                                                      }
                                                   }
                                                case -366208088:
                                                   var22 = 26080L ^ 8152016638386489554L;
                                                   break;
                                                case 571551013:
                                                   var22 = 31814L ^ 6198984868172774207L;
                                             }

                                             var21 = var22 / (25194L ^ 5836404095252424949L);
                                          }
                                       case -612723246:
                                          var10 = 27657L ^ 2508090600837599925L;
                                          break;
                                       case 1058991552:
                                          var10 = 25311L ^ -119409195197153542L;
                                    }

                                    var9 = var10 / (11288L ^ -6201911850299970789L);
                                 }
                              }

                              var10001 = 2222 ^ -915685904;
                           }
                        }
                     case 587905659:
                        var10004 = 23264L ^ 3373702677124003177L;
                        break;
                     case 1448572551:
                        var10004 = 5487580025984931088L >>> "\u0000\u0000".length();
                  }

                  var10004 /= 27396L ^ -7853182081023215688L;
               }
            }

            var10000 = 801110564 >>> "\u0000\u0000".length();
         }
      }
   }

   HotSpotPrior7u6StringHash() {
      while (true) {
         long var4;
         int var10003 = (var4 = Ꮸ - (7890L ^ 3797858016454275363L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
         if (Ꮸ != (7890L ^ 3797858016454275363L)) {
            if (var10003 == (13274 ^ -13275)) {
               super(怀, 怀);
               return;
            }

            var10003 = 9173 ^ -1391235007;
         }
      }
   }

   @Override
   public long longHash(String var1, LongHashFunction var2, int var3, int var4) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1262041228:
            default:
               Unsafe var7 = UnsafeAccess.UNSAFE;

               while (true) {
                  long var17;
                  int var10002 = (var17 = Ꮸ - (15451L ^ -7198959304167874290L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                  if (Ꮸ != (15451L ^ -7198959304167874290L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var18;
                           int var10003 = (var18 = Ꮸ - (4107L ^ -6179481144833836705L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                           if (Ꮸ != (4107L ^ -6179481144833836705L)) {
                              if (var10003 == (16484 ^ -16485)) {
                                 char[] var5 = (char[])var7.getObject(var1, valueOffset);

                                 while (true) {
                                    long var19;
                                    int var8 = (var19 = Ꮸ - (24597L ^ 7970086656641498528L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                    if (Ꮸ != (24597L ^ 7970086656641498528L)) {
                                       if (var8 == (22699 ^ -22700)) {
                                          long var11 = Ꮸ;

                                          while (true) {
                                             long var12;
                                             switch ((int)var11) {
                                                case -1721356618:
                                                   var12 = 32612L ^ -7870954222236568335L;
                                                   break;
                                                case -1262041228:
                                                default:
                                                   while (true) {
                                                      long var20;
                                                      var10003 = (var20 = Ꮸ - (32426L ^ 4095753603120231129L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                                      if (Ꮸ != (32426L ^ 4095753603120231129L)) {
                                                         if (var10003 == (30416 ^ -30417)) {
                                                            int var6 = UnsafeAccess.UNSAFE.getInt(var1, offsetOffset);
                                                            var10002 = var6 + var3;
                                                            long var10004 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10004) {
                                                                  case -1262041228:
                                                                  default:
                                                                     return var2.hashChars(var5, var10002, var4);
                                                                  case -1077542016:
                                                                     var10004 = (26586L ^ 6878897331867321384L) / (8463L ^ -2349431337382202782L);
                                                               }
                                                            }
                                                         }

                                                         var10003 = 4913 ^ -1469379736;
                                                      }
                                                   }
                                                case 1117182579:
                                                   var12 = 31570L ^ 6883443371058971005L;
                                             }

                                             var11 = var12 / (4307L ^ 8289915410696181013L);
                                          }
                                       }

                                       int var9 = 4482 ^ -1685733902;
                                    }
                                 }
                              }

                              var10003 = 637 ^ 154195497;
                           }
                        }
                     }

                     var10002 = 16694 ^ 492311345;
                  }
               }
            case 327339777:
               var10000 = (21715L ^ 5048577914624039382L) / (-6882518071048057280L >>> "\u0000\u0000".length());
         }
      }
   }
}
