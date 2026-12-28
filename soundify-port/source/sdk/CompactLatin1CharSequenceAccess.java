package sdk;

import java.nio.ByteOrder;

public class CompactLatin1CharSequenceAccess extends Access<byte[]> {
   private static final long UNSAFE_IDX_ADJUST;
   static final Access<byte[]> INSTANCE;
   private static final UnsafeAccess UNSAFE;
   private static final long ARRAY_IDX_ADJUST;
   private static final Access<byte[]> INSTANCE_NON_NATIVE;
   protected static long Ꮸ;

   public long getUnsignedInt(byte[] var1, long var2) {
      while (true) {
         long var13;
         int var10001 = (var13 = Ꮸ - (8924L ^ -8075565534033324664L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
         if (Ꮸ != (8924L ^ -8075565534033324664L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               long var4 = var2 + UNSAFE_IDX_ADJUST >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
               long var10000 = Ꮸ;

               while (true) {
                  switch ((int)var10000) {
                     case -1953893678:
                        var10000 = 17164L ^ 5417695425374165521L;
                        break;
                     case -1003070638:
                        var10000 = 12325L ^ 5313305259252660979L;
                        break;
                     case -656569773:
                     default:
                        UnsafeAccess var10 = UNSAFE;

                        while (true) {
                           long var14;
                           int var10003 = (var14 = Ꮸ - (16646L ^ -4147680699822119531L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                           if (Ꮸ != (16646L ^ -4147680699822119531L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 int var6 = var10.getShort(var1, var4) & 262140 >>> "\u0000\u0000".length();
                                 long var7 = (var6 << (10683 ^ 10675) | var6) & (20158 ^ 16731713);
                                 if (((int)var2 & "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length())
                                    == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    return var7 << (15796 ^ 15804);
                                 }

                                 return var7;
                              }

                              var10003 = 10225 ^ 1629459190;
                           }
                        }
                     case 516281271:
                        var10000 = -628583586198481308L >>> "\u0000\u0000".length();
                  }

                  var10000 /= 43L ^ 5411022312919226060L;
               }
            }

            var10001 = 24808 ^ -2057353980;
         }
      }
   }

   private CompactLatin1CharSequenceAccess() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (18601L ^ 8135254420597780175L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (18601L ^ 8135254420597780175L)) {
            if (var10001 == (18148 ^ -18149)) {
               super();
               return;
            }

            var10001 = 6152 ^ -1290734119;
         }
      }
   }

   public int getInt(byte[] var1, long var2) {
      while (true) {
         long var11;
         int var10001 = (var11 = Ꮸ - (18503L ^ -3350907028931411941L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
         if (Ꮸ != (18503L ^ -3350907028931411941L)) {
            if (var10001 == (15277 ^ 15276)) {
               long var4 = var2 + UNSAFE_IDX_ADJUST >> (5829 ^ 5828);
               long var10000 = Ꮸ;

               while (true) {
                  switch ((int)var10000) {
                     case -656569773:
                     default:
                        UnsafeAccess var8 = UNSAFE;

                        while (true) {
                           long var12;
                           int var10003 = (var12 = Ꮸ - (32040L ^ -8022515854611755828L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                           if (Ꮸ != (32040L ^ -8022515854611755828L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 int var6 = var8.getShort(var1, var4) & 262140 >>> "\u0000\u0000".length();
                                 int var7 = (
                                       var6
                                             << (
                                                "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                      .length()
                                                   >>> "\u0000\u0000".length()
                                             )
                                          | var6
                                    )
                                    & 66847740 >>> "\u0000\u0000".length();
                                 if (((int)var2 & "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length())
                                    == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    return var7 << (32357 ^ 32365);
                                 }

                                 return var7;
                              }

                              var10003 = 1064936444 >>> "\u0000\u0000".length();
                           }
                        }
                     case 1859179524:
                        var10000 = (7593L ^ 4641218661934186057L) / (3064L ^ 4008656780175221634L);
                  }
               }
            }

            var10001 = 5308 ^ 2065997491;
         }
      }
   }

   @Override
   protected Access<byte[]> reverseAccess() {
      while (true) {
         long var2;
         int var10000 = (var2 = Ꮸ - (16862L ^ -5303353250503605206L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (16862L ^ -5303353250503605206L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return INSTANCE_NON_NATIVE;
            }

            var10000 = 15143 ^ 235989158;
         }
      }
   }

   public ByteOrder byteOrder(byte[] var1) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -656569773:
            default:
               while (true) {
                  long var4;
                  int var10002 = (var4 = Ꮸ - (23843L ^ 5944833752338146477L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (23843L ^ 5944833752338146477L)) {
                     if (var10002 == (17911 ^ -17912)) {
                        return UNSAFE.byteOrder(var1);
                     }

                     var10002 = 6526 ^ -1495632175;
                  }
               }
            case 350356699:
               var10000 = 15560L ^ 5052203261305422478L;
               break;
            case 1262609988:
               var10000 = 1583L ^ 3758400845512852811L;
         }

         var10000 /= 16612L ^ -8071942678965041029L;
      }
   }

   static {
      while (true) {
         long var30;
         int var10000 = (var30 = Ꮸ - (29104L ^ -8937191579296262958L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
         if (Ꮸ != (29104L ^ -8937191579296262958L)) {
            if (var10000 == (8398 ^ 8399)) {
               CompactLatin1CharSequenceAccess var1 = new CompactLatin1CharSequenceAccess;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1861410686:
                        var10002 = 15163L ^ 7546677455099766573L;
                        break;
                     case -656569773:
                     default:
                        var1./* $VF: Unable to resugar constructor */<init>();

                        while (true) {
                           long var31;
                           int var10001 = (var31 = Ꮸ - (3990L ^ 5388119371112546748L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                           if (Ꮸ != (3990L ^ 5388119371112546748L)) {
                              if (var10001 == (31815 ^ -31816)) {
                                 INSTANCE = var1;
                                 long var2 = Ꮸ;

                                 while (true) {
                                    switch ((int)var2) {
                                       case -1568891615:
                                          var2 = (4930L ^ -8814198275929435507L) / (1709306113273976376L >>> "\u0000\u0000".length());
                                          break;
                                       case -656569773:
                                       default:
                                          long var14 = Ꮸ;

                                          while (true) {
                                             long var15;
                                             switch ((int)var14) {
                                                case -1911035958:
                                                   var15 = 27745L ^ -2103621328494006870L;
                                                   break;
                                                case -656569773:
                                                default:
                                                   Access var3 = Access.newDefaultReverseAccess(INSTANCE);
                                                   long var16 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var16) {
                                                         case -656569773:
                                                         default:
                                                            INSTANCE_NON_NATIVE = var3;
                                                            long var4 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var4) {
                                                                  case -1399953825:
                                                                     var4 = (22940L ^ 6418834025785653118L) / (2209L ^ -5520128780959405485L);
                                                                     break;
                                                                  case -656569773:
                                                                  default:
                                                                     UnsafeAccess var5 = UnsafeAccess.INSTANCE;

                                                                     while (true) {
                                                                        long var32;
                                                                        var10001 = (var32 = Ꮸ - (-8563881013444470156L >>> "\u0000\u0000".length())) == 0L
                                                                           ? 0
                                                                           : (var32 < 0L ? -1 : 1);
                                                                        if (var10001 != 0) {
                                                                           if (var10001 == (27431 ^ -27432)) {
                                                                              UNSAFE = var5;
                                                                              long var6 = Ꮸ;

                                                                              while (true) {
                                                                                 long var7;
                                                                                 switch ((int)var6) {
                                                                                    case -1399085128:
                                                                                       var7 = 15246L ^ -7310049863818225877L;
                                                                                       break;
                                                                                    case -656569773:
                                                                                    default:
                                                                                       long var8 = UnsafeAccess.BYTE_BASE;

                                                                                       while (true) {
                                                                                          long var33;
                                                                                          var10001 = (var33 = Ꮸ - (30013L ^ 700941862775345087L)) == 0L
                                                                                             ? 0
                                                                                             : (var33 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (30013L ^ 700941862775345087L)) {
                                                                                             if (var10001
                                                                                                == "\u0000\u0000\u0000\u0000".length()
                                                                                                   >>> "\u0000\u0000".length()) {
                                                                                                ByteOrder var21 = ByteOrder.nativeOrder();
                                                                                                var10002 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10002) {
                                                                                                      case -1501344511:
                                                                                                         var10002 = 14396L ^ 2417187030704105220L;
                                                                                                         break;
                                                                                                      case -656569773:
                                                                                                      default:
                                                                                                         var10001 = var21 == ByteOrder.LITTLE_ENDIAN
                                                                                                            ? 3654 ^ 3655
                                                                                                            : "".length() >>> "\u0000\u0000".length();
                                                                                                         long var9 = var8 * (8L >>> "\u0000\u0000".length())
                                                                                                            + var10001;
                                                                                                         long var23 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var23) {
                                                                                                               case -656569773:
                                                                                                               default:
                                                                                                                  UNSAFE_IDX_ADJUST = var9;

                                                                                                                  while (true) {
                                                                                                                     long var34;
                                                                                                                     var10000 = (
                                                                                                                              var34 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    24435L
                                                                                                                                       ^ -3883926868708801958L
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var34 < 0L ? -1 : 1);
                                                                                                                     if (Ꮸ != (24435L ^ -3883926868708801958L)) {
                                                                                                                        if (var10000
                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length()) {
                                                                                                                           ByteOrder var12 = ByteOrder.nativeOrder();
                                                                                                                           long var24 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var24) {
                                                                                                                                 case -656569773:
                                                                                                                                 default:
                                                                                                                                    while (true) {
                                                                                                                                       long var35;
                                                                                                                                       var10001 = (
                                                                                                                                                var35 = Ꮸ
                                                                                                                                                   - (
                                                                                                                                                      12613L
                                                                                                                                                         ^ -1225410423511697829L
                                                                                                                                                   )
                                                                                                                                             )
                                                                                                                                             == 0L
                                                                                                                                          ? 0
                                                                                                                                          : (
                                                                                                                                             var35 < 0L
                                                                                                                                                ? -1
                                                                                                                                                : 1
                                                                                                                                          );
                                                                                                                                       if (Ꮸ
                                                                                                                                          != (
                                                                                                                                             12613L
                                                                                                                                                ^ -1225410423511697829L
                                                                                                                                          )) {
                                                                                                                                          if (var10001
                                                                                                                                             == (17944 ^ 17945)
                                                                                                                                             )
                                                                                                                                           {
                                                                                                                                             ARRAY_IDX_ADJUST = var12
                                                                                                                                                   == ByteOrder.LITTLE_ENDIAN
                                                                                                                                                ? 4581L ^ 4580L
                                                                                                                                                : 24572L
                                                                                                                                                   ^ 24572L;
                                                                                                                                             return;
                                                                                                                                          }

                                                                                                                                          var10001 = 23212
                                                                                                                                             ^ -18379023;
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                                 case -337310773:
                                                                                                                                    var24 = (
                                                                                                                                          32711L
                                                                                                                                             ^ 1298146480235559010L
                                                                                                                                       )
                                                                                                                                       / (
                                                                                                                                          534398222876576424L
                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                .length()
                                                                                                                                       );
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }

                                                                                                                        var10000 = 30570 ^ 1412560604;
                                                                                                                     }
                                                                                                                  }
                                                                                                               case 1279598037:
                                                                                                                  var23 = (
                                                                                                                        1375286177427649672L
                                                                                                                           >>> "\u0000\u0000".length()
                                                                                                                     )
                                                                                                                     / (16133L ^ 1070098835114498214L);
                                                                                                            }
                                                                                                         }
                                                                                                      case 982218573:
                                                                                                         var10002 = 365L ^ -4392972537633438563L;
                                                                                                         break;
                                                                                                      case 1788008535:
                                                                                                         var10002 = 5074L ^ 7676208862590460966L;
                                                                                                   }

                                                                                                   var10002 /= 12530L ^ 9002491348140926090L;
                                                                                                }
                                                                                             }

                                                                                             var10001 = 240 ^ -1060498017;
                                                                                          }
                                                                                       }
                                                                                    case 1312358228:
                                                                                       var7 = 16231L ^ -6613185033842046256L;
                                                                                 }

                                                                                 var6 = var7 / (9909L ^ -5832082853285089922L);
                                                                              }
                                                                           }

                                                                           var10001 = 30792 ^ 1855836934;
                                                                        }
                                                                     }
                                                               }
                                                            }
                                                         case 642664508:
                                                            var16 = (21101L ^ 6830734753911116648L) / (-4702807396414402760L >>> "\u0000\u0000".length());
                                                      }
                                                   }
                                                case -313965143:
                                                   var15 = 4242L ^ -788684399532758596L;
                                                   break;
                                                case -178661314:
                                                   var15 = 26366L ^ 6471272130147327850L;
                                             }

                                             var14 = var15 / (21004L ^ 6192677456005661919L);
                                          }
                                    }
                                 }
                              }

                              var10001 = 17728 ^ -470803460;
                           }
                        }
                     case 289264442:
                        var10002 = 13587L ^ 9192035294570342163L;
                        break;
                     case 413602041:
                        var10002 = 31555L ^ 7383811948943224493L;
                  }

                  var10002 /= 31564L ^ -5762492527386649807L;
               }
            }

            var10000 = 28044 ^ 784519937;
         }
      }
   }

   public int getByte(byte[] var1, long var2) {
      while (true) {
         long var5;
         int var10000 = (var5 = Ꮸ - (10697L ^ -1883150382422750660L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (10697L ^ -1883150382422750660L)) {
            if (var10000 == (26408 ^ 26409)) {
               if (ARRAY_IDX_ADJUST == ((int)var2 & "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length())) {
                  return "".length() >>> "\u0000\u0000".length();
               }

               return var1[(int)(var2 >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()))];
            }

            var10000 = 24503 ^ 1218758978;
         }
      }
   }

   public int getUnsignedShort(byte[] var1, long var2) {
      if (((int)var2 & (27841 ^ 27840)) == 0) {
         int var5 = (int)(var2 >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()));
         return var1[var5] & 1020 >>> "\u0000\u0000".length();
      }

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (18322L ^ 4131284029468206294L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (18322L ^ 4131284029468206294L)) {
            if (var10001 == (21464 ^ -21465)) {
               int var4 = (int)(var2 + ARRAY_IDX_ADJUST >> (8444 ^ 8445));
               return (var1[var4] & 1020 >>> "\u0000\u0000".length()) << (9608 ^ 9600);
            }

            var10001 = 18756 ^ -1525650548;
         }
      }
   }

   public long getLong(byte[] var1, long var2) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1045005014:
               var10001 = 13192L ^ 8180449109371486737L;
               break;
            case -656569773:
            default:
               long var4 = var2 + UNSAFE_IDX_ADJUST >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
               long var10000 = Ꮸ;

               while (true) {
                  switch ((int)var10000) {
                     case -980953325:
                        var10000 = 19000L ^ -2441597977256534835L;
                        break;
                     case -656569773:
                     default:
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -656569773:
                              default:
                                 long var6 = UNSAFE.getUnsignedInt(var1, var4);
                                 long var8 = (var6 << (30414 ^ 30430) | var6) & 1125882727235580L >>> "\u0000\u0000".length();
                                 var8 = (var8 << (13266 ^ 13274) | var8) & (22920L ^ 71777214294612343L);
                                 if (((int)var2 & "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length())
                                    == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    return var8 << (26378 ^ 26370);
                                 }

                                 return var8;
                              case -575702223:
                                 var10003 = 12803L ^ -3087667241873371750L;
                                 break;
                              case -95508306:
                                 var10003 = 19117L ^ -6899459597266368469L;
                           }

                           var10003 /= 8590L ^ -1135414628432529239L;
                        }
                     case -194857501:
                        var10000 = 29816L ^ -85509571704257095L;
                        break;
                     case 1637450615:
                        var10000 = 15583L ^ -1995199798693406019L;
                  }

                  var10000 /= 19855L ^ -248308757600971846L;
               }
            case 1410668644:
               var10001 = -6028843717936841532L >>> "\u0000\u0000".length();
         }

         var10001 /= 9869L ^ 6612376300372149748L;
      }
   }

   public int getShort(byte[] var1, long var2) {
      if (((int)var2 & "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) == 0) {
         int var5 = (int)(var2 >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()));
         return var1[var5] & 1020 >>> "\u0000\u0000".length();
      }

      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -656569773:
            default:
               int var4 = (int)(var2 + ARRAY_IDX_ADJUST >> ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()));
               return var1[var4] << (20678 ^ 20686);
            case 794975582:
               var10001 = (22511L ^ -3663612613775837486L) / (18538L ^ -4851896532128406444L);
         }
      }
   }

   public int getUnsignedByte(byte[] var1, long var2) {
      while (true) {
         long var5;
         int var10000 = (var5 = Ꮸ - (3618L ^ -6200816006161126175L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (3618L ^ -6200816006161126175L)) {
            if (var10000 == (8788 ^ 8789)) {
               if (ARRAY_IDX_ADJUST == ((int)var2 & (30651 ^ 30650))) {
                  return "".length() >>> "\u0000\u0000".length();
               }

               return var1[(int)(var2 >> (32184 ^ 32185))] & 1020 >>> "\u0000\u0000".length();
            }

            var10000 = 31031 ^ -441855041;
         }
      }
   }
}
