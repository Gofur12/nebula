package com.soundify.ui.widget.slider;

import com.soundify.security.NetworkUtils;
import com.soundify.sound.SoundPlayback;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

final class SliderTickSound {
   private static long lastPlayNanos;
   private transient int Z0S8MeLF6R;
   private static final float PITCH_STEP = 0.1F;
   private static final long RESET_INTERVAL_NANOS = 250000000L;
   private static int ticksInSequence;
   protected static long Ꮸ;
   private static String pbjdwwncxr;
   private static final long MIN_INTERVAL_NANOS = 30000000L;
   private static int qtaiuS1urL;
   private static final float MAX_PITCH = 2.0F;
   private static final float MIN_PITCH = 0.5F;

   private static int txykgkshxnfemsnb(int var0, int var1) {
      return var1 ^ var0;
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 237150361:
            default:
               while (true) {
                  long var20;
                  int var10001 = (var20 = Ꮸ - (26744L ^ 3078410288333165286L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                  if (Ꮸ != (26744L ^ 3078410288333165286L)) {
                     if (var10001 == (15534 ^ -15535)) {
                        while (true) {
                           long var21;
                           var10001 = (var21 = Ꮸ - (19459L ^ 8263324582886055728L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                           if (Ꮸ != (19459L ^ 8263324582886055728L)) {
                              if (var10001 == (23728 ^ -23729)) {
                                 while (true) {
                                    long var22;
                                    var10001 = (var22 = Ꮸ - (1558L ^ -2388794624390381004L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                    if (Ꮸ != (1558L ^ -2388794624390381004L)) {
                                       if (var10001 == (17848 ^ -17849)) {
                                          String var4 = ByteBuffer.wrap(ctqqyofkhobaxbg()).asCharBuffer().toString();
                                          long var13 = Ꮸ;

                                          while (true) {
                                             long var18;
                                             switch ((int)var13) {
                                                case -1888448475:
                                                   var18 = 4644L ^ -6234096508872735917L;
                                                   break;
                                                case -1792817597:
                                                   var18 = 12350L ^ 5992474074680913648L;
                                                   break;
                                                case -593398180:
                                                   var18 = 2201L ^ -5245849819362240346L;
                                                   break;
                                                case 237150361:
                                                default:
                                                   pbjdwwncxr = var4;

                                                   while (true) {
                                                      long var23;
                                                      int var5 = (var23 = Ꮸ - (27434L ^ 7896151691304535153L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                                      if (Ꮸ != (27434L ^ 7896151691304535153L)) {
                                                         if (var5 == (6964 ^ -6965)) {
                                                            Random var7 = new Random;

                                                            while (true) {
                                                               long var24;
                                                               int var10003 = (var24 = Ꮸ - (17364L ^ -8994318303242896596L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                                                               if (Ꮸ != (17364L ^ -8994318303242896596L)) {
                                                                  if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     var7./* $VF: Unable to resugar constructor */<init>(11840L ^ 4504333802024129871L);

                                                                     while (true) {
                                                                        long var25;
                                                                        var10001 = (var25 = Ꮸ - (19592L ^ 8941679855140744382L)) == 0L
                                                                           ? 0
                                                                           : (var25 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (19592L ^ 8941679855140744382L)) {
                                                                           if (var10001 == (18295 ^ -18296)) {
                                                                              int var3 = var7.nextInt();

                                                                              while (true) {
                                                                                 long var26;
                                                                                 var10001 = (var26 = Ꮸ - (4653L ^ 313297776996241781L)) == 0L
                                                                                    ? 0
                                                                                    : (var26 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (4653L ^ 313297776996241781L)) {
                                                                                    if (var10001 == (25685 ^ -25686)) {
                                                                                       qtaiuS1urL = 30805 ^ -2144627812 ^ var3;
                                                                                       return;
                                                                                    }

                                                                                    var10001 = 18825 ^ -1508919344;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10001 = 7874 ^ -1128464258;
                                                                        }
                                                                     }
                                                                  }

                                                                  var10003 = 234600744 >>> "\u0000\u0000".length();
                                                               }
                                                            }
                                                         }

                                                         int var6 = 20177 ^ -1190247996;
                                                      }
                                                   }
                                             }

                                             var13 = var18 / (18562L ^ 7495755433574193503L);
                                          }
                                       }

                                       var10001 = 17679 ^ 1590131107;
                                    }
                                 }
                              }

                              var10001 = 6307 ^ -712217734;
                           }
                        }
                     }

                     var10001 = 11784 ^ -96149051;
                  }
               }
            case 1011362276:
               var10000 = (6915L ^ -4970941777584340031L) / (25523L ^ 3025775773770800214L);
         }
      }
   }

   public static String rbfrmdhbds(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -578418576:
               var10001 = 6966L ^ -5064936532904844227L;
               break;
            case 237150361:
            default:
               String var10000 = Integer.toString(var1);
               var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -2042112550:
                        var10001 = 29173L ^ 8262024850558056376L;
                        break;
                     case -129820226:
                        var10001 = 18089L ^ -2108595970019655705L;
                        break;
                     case 237150361:
                     default:
                        byte[] var2 = var10000.getBytes();
                        byte var6 = var0[15905 ^ 15905];
                        byte var9 = var0[8596 ^ 8597];
                        byte var10 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var11 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var7 = var0[28498 ^ 28502];
                        byte var12 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        byte var13 = var0[3800 ^ 3806];
                        byte var14 = var0[15605 ^ 15602];
                        int var3 = (var7 & 1020 >>> "\u0000\u0000".length()) << (4710 ^ 4734)
                           | (
                                 var12
                                    & (
                                       "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          ^ 210
                                    )
                              )
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | (var13 & (14084 ^ 14331)) << (4620 ^ 4612)
                           | var14 & (1224 ^ 1079);
                        long var20 = Ꮸ;

                        while (true) {
                           long var21;
                           switch ((int)var20) {
                              case -1187272343:
                                 var21 = 30380L ^ 7533296625197209646L;
                                 break;
                              case -493688917:
                                 var21 = 7204L ^ 9000664032157700470L;
                                 break;
                              case 237150361:
                              default:
                                 Charset var15 = StandardCharsets.UTF_16BE;

                                 while (true) {
                                    long var34;
                                    int var22 = (var34 = Ꮸ - (5826L ^ -7077136230746122179L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                    if (Ꮸ != (5826L ^ -7077136230746122179L)) {
                                       if (var22 == (8104 ^ 8105)) {
                                          while (true) {
                                             long var35;
                                             int var10003 = (var35 = Ꮸ - (29781L ^ 5823452543086276329L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                             if (Ꮸ != (29781L ^ 5823452543086276329L)) {
                                                if (var10003 == (3219 ^ -3220)) {
                                                   var10000 = pbjdwwncxr.substring(
                                                      var3,
                                                      var3
                                                         + (
                                                            (var6 & 1020 >>> "\u0000\u0000".length())
                                                                  << (
                                                                     "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                           .length()
                                                                        >>> "\u0000\u0000".length()
                                                                  )
                                                               | (var9 & 1020 >>> "\u0000\u0000".length()) << (7409 ^ 7393)
                                                               | (var10 & 1020 >>> "\u0000\u0000".length())
                                                                  << (
                                                                     "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                           .length()
                                                                        >>> "\u0000\u0000".length()
                                                                  )
                                                               | var11 & (14446 ^ 14481)
                                                         )
                                                   );
                                                   long var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -157732116:
                                                            var10002 = (13798L ^ 143808636574593351L) / (7186L ^ -5750677421438871966L);
                                                            break;
                                                         case 237150361:
                                                         default:
                                                            byte[] var4 = var10000.getBytes(var15);

                                                            for (int var5 = "".length() >>> "\u0000\u0000".length(); var5 < var4.length; var5 += 7648 ^ 7649) {
                                                               byte var16 = var4[var5];
                                                               int var19 = var5 % var2.length;
                                                               byte var18 = var2[var19];
                                                               int var17 = var16 ^ var18;
                                                               var4[var5] = (byte)var17;
                                                            }

                                                            while (true) {
                                                               long var36;
                                                               int var25 = (var36 = Ꮸ - (1140L ^ -7978071429889239338L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                                               if (Ꮸ != (1140L ^ -7978071429889239338L)) {
                                                                  if (var25 == (3227 ^ 3226)) {
                                                                     String var8 = new String;
                                                                     var10002 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10002) {
                                                                           case -1890093148:
                                                                              var10002 = 21480L ^ -7416178929500293979L;
                                                                              break;
                                                                           case -1612311988:
                                                                              var10002 = -7363364464885392832L >>> "\u0000\u0000".length();
                                                                              break;
                                                                           case -68794265:
                                                                              var10002 = 17700L ^ -7422794146856551080L;
                                                                              break;
                                                                           case 237150361:
                                                                           default:
                                                                              long var33 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var33) {
                                                                                    case 237150361:
                                                                                    default:
                                                                                       var8./* $VF: Unable to resugar constructor */<init>(
                                                                                          var4, StandardCharsets.UTF_16BE
                                                                                       );
                                                                                       return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
                                                                                    case 1066649562:
                                                                                       var33 = (28125L ^ 6032790574980019664L) / (3643L ^ 7430915772004336150L);
                                                                                 }
                                                                              }
                                                                        }

                                                                        var10002 /= 3700L ^ 8395086327358944785L;
                                                                     }
                                                                  }

                                                                  int var26 = 7693 ^ -1036144097;
                                                               }
                                                            }
                                                      }
                                                   }
                                                }

                                                var10003 = 20378 ^ 1419949570;
                                             }
                                          }
                                       }

                                       int var23 = 15475 ^ 1948670651;
                                    }
                                 }
                              case 850768551:
                                 var21 = 5516L ^ -4907210194613851069L;
                           }

                           var20 = var21 / (20924L ^ 8783800234815160371L);
                        }
                     case 1747551126:
                        var10001 = 6014531419170625760L >>> "\u0000\u0000".length();
                  }

                  var10001 /= 26078L ^ -7676092183763111895L;
               }
            case 1415609630:
               var10001 = 1999294102182202772L >>> "\u0000\u0000".length();
         }

         var10001 /= 6501061560699952120L >>> "\u0000\u0000".length();
      }
   }

   private static byte[] ctqqyofkhobaxbg() {
      return new byte["".length() >>> "\u0000\u0000".length()];
   }

   private SliderTickSound() {
      int var3 = 420775736 >>> "\u0000\u0000".length() ^ 17371 ^ 1518521693;

      while (true) {
         long var18;
         int var10001 = (var18 = Ꮸ - (14432L ^ 7011981117324068667L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
         if (Ꮸ != (14432L ^ 7011981117324068667L)) {
            if (var10001 == (31772 ^ -31773)) {
               super();
               var3 = 20185 ^ 648593662 ^ var3;
               int var10000 = 23149 ^ 1540944258;
               var10001 = 1844089668 >>> "\u0000\u0000".length();
               byte[] var5 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var5[30328 ^ 30335] = (byte)(24846 ^ -24849);
               var5[211 ^ 212] = (byte)(6467 ^ 6517);
               var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
               var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(216 >>> "\u0000\u0000".length());
               var5[13940 ^ 13936] = (byte)(200 >>> "\u0000\u0000".length());
               var5[17033 ^ 17039] = (byte)(200 >>> "\u0000\u0000".length());
               var5[20343 ^ 20343] = (byte)(228 >>> "\u0000\u0000".length());
               var5[10403 ^ 10411] = (byte)(212 >>> "\u0000\u0000".length());
               var5[24355 ^ 24358] = (byte)(24967 ^ 25010);
               var5[15646 ^ 15645] = (byte)(212 >>> "\u0000\u0000".length());
               String var10002 = new String(var5);
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -650583426:
                        var10003 = 23524L ^ -8978744696598649592L;
                        break;
                     case -648037016:
                        var10003 = 21541L ^ 6641649636883505009L;
                        break;
                     case -467972623:
                        var10003 = 7316L ^ -3299337632999444991L;
                        break;
                     case 237150361:
                     default:
                        var3 = var10000 ^ var10001 ^ Integer.parseInt(var10002);
                        var10001 = 4800 ^ 2007781967;
                        long var14 = Ꮸ;

                        while (true) {
                           switch ((int)var14) {
                              case 119422727:
                                 var14 = (19957L ^ -2843675411121231757L) / (8993L ^ -6002277557054035747L);
                                 break;
                              case 237150361:
                              default:
                                 var10001 ^= qtaiuS1urL;
                                 long var15 = Ꮸ;

                                 while (true) {
                                    long var16;
                                    switch ((int)var15) {
                                       case 237150361:
                                       default:
                                          this.Z0S8MeLF6R = var10001;
                                          var3 = -783324084 >>> "\u0000\u0000".length() ^ var3;
                                          var3 = 20940 ^ 125203195 ^ var3;
                                          return;
                                       case 1373041111:
                                          var16 = 20184L ^ -727327159223911573L;
                                          break;
                                       case 1995285513:
                                          var16 = 6382L ^ -7969783480500024138L;
                                    }

                                    var15 = var16 / (1642L ^ -7161429808245707175L);
                                 }
                           }
                        }
                  }

                  var10003 /= 6124L ^ -7808378001140235973L;
               }
            }

            var10001 = 10646 ^ -1171836366;
         }
      }
   }

   static void play() {
      int var5 = 30890 ^ 2001651591 ^ 4257 ^ 1197997089 ^ 12649 ^ 1593641860;
      var5 = 23293 ^ 1275574365 ^ var5;

      while (true) {
         long var34;
         int var10000 = (var34 = Ꮸ - (9303L ^ -844442180085752599L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
         if (Ꮸ != (9303L ^ -844442180085752599L)) {
            if (var10000 == (30292 ^ -30293)) {
               long var0 = System.nanoTime();
               var5 = 25539 ^ 1043103163 ^ var5;

               while (true) {
                  long var35;
                  int var10001 = (var35 = Ꮸ - (11275L ^ -8204419358654671339L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                  if (Ꮸ != (11275L ^ -8204419358654671339L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        if (var0 - lastPlayNanos < 120000000L >>> "\u0000\u0000".length()) {
                           var5 = 1005993020 >>> "\u0000\u0000".length() ^ var5;
                           return;
                        }

                        var10001 = 5829 ^ 1347276306;
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -892011948:
                                 var10002 = 25315L ^ 2604658473438798753L;
                                 break;
                              case 237150361:
                              default:
                                 var5 = txykgkshxnfemsnb(var5, var10001);
                                 long var23 = Ꮸ;

                                 while (true) {
                                    switch ((int)var23) {
                                       case 237150361:
                                       default:
                                          if (var0 - lastPlayNanos > (14305L ^ 249988449L)) {
                                             var5 = 815266192 >>> "\u0000\u0000".length() ^ var5;
                                             var10000 = "".length() >>> "\u0000\u0000".length();
                                             long var24 = Ꮸ;

                                             label147:
                                             while (true) {
                                                switch ((int)var24) {
                                                   case -1770660309:
                                                      var24 = (30721L ^ -343387137516955920L) / (16804L ^ -7601393207605198171L);
                                                      break;
                                                   case 237150361:
                                                   default:
                                                      ticksInSequence = var10000;
                                                      var5 = 23211 ^ 1399975890 ^ var5;
                                                      break label147;
                                                }
                                             }
                                          } else {
                                             var5 = 23888 ^ 1599346253 ^ var5;
                                          }

                                          long var25 = Ꮸ;

                                          while (true) {
                                             long var26;
                                             switch ((int)var25) {
                                                case -2129021737:
                                                   var26 = 30700L ^ 5632655146628674872L;
                                                   break;
                                                case 237150361:
                                                default:
                                                   lastPlayNanos = var0;
                                                   var5 = 28613 ^ 49523638 ^ var5;
                                                   long var17 = Ꮸ;

                                                   while (true) {
                                                      long var18;
                                                      switch ((int)var17) {
                                                         case -203645580:
                                                            var18 = 6604L ^ 2526678999037752562L;
                                                            break;
                                                         case 237150361:
                                                         default:
                                                            while (true) {
                                                               long var36;
                                                               var10001 = (var36 = Ꮸ - (13953L ^ -4524795372125742601L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                                               if (Ꮸ != (13953L ^ -4524795372125742601L)) {
                                                                  if (var10001 == (27287 ^ -27288)) {
                                                                     while (true) {
                                                                        long var37;
                                                                        var10001 = (var37 = Ꮸ - (19426L ^ -5572808744470248310L)) == 0L
                                                                           ? 0
                                                                           : (var37 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (19426L ^ -5572808744470248310L)) {
                                                                           if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              while (true) {
                                                                                 long var38;
                                                                                 int var10003 = (var38 = Ꮸ - (24110L ^ -7521054401162802381L)) == 0L
                                                                                    ? 0
                                                                                    : (var38 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (24110L ^ -7521054401162802381L)) {
                                                                                    if (var10003 == (10895 ^ 10894)) {
                                                                                       boolean var2 = SoundPlayback.playUi(
                                                                                          (class_3414)class_3417.field_15204.comp_349(), pitch(), 0.35F
                                                                                       );
                                                                                       var5 = 9334 ^ 1359596748 ^ var5;
                                                                                       long var19 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var19) {
                                                                                             case -97202459:
                                                                                                var19 = (31984L ^ 6280276656048270481L)
                                                                                                   / (-67729515460767840L >>> "\u0000\u0000".length());
                                                                                                break;
                                                                                             case 237150361:
                                                                                             default:
                                                                                                var10000 = ticksInSequence + (2213 ^ 2212);
                                                                                                long var31 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var31) {
                                                                                                      case -2103142373:
                                                                                                         var31 = (6880L ^ 4120648709765962312L)
                                                                                                            / (30151L ^ 5955596856942131783L);
                                                                                                         break;
                                                                                                      case 237150361:
                                                                                                      default:
                                                                                                         ticksInSequence = var10000;
                                                                                                         var5 = -757163588 >>> "\u0000\u0000".length() ^ var5;
                                                                                                         return;
                                                                                                   }
                                                                                                }
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10003 = 17352 ^ -1096173529;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10001 = 17193 ^ 1388690547;
                                                                        }
                                                                     }
                                                                  }

                                                                  var10001 = 4423 ^ -370506958;
                                                               }
                                                            }
                                                         case 1356554293:
                                                            var18 = 31412L ^ -7428196139834437420L;
                                                      }

                                                      var17 = var18 / (22468L ^ -1182113930501220254L);
                                                   }
                                                case 1257777743:
                                                   var26 = 8252L ^ -805306817158168507L;
                                                   break;
                                                case 1972857440:
                                                   var26 = 24546L ^ -5834557938577229474L;
                                             }

                                             var25 = var26 / (21708L ^ -8151471937820820153L);
                                          }
                                       case 1655081857:
                                          var23 = (15772L ^ -6662312825269510325L) / (2164L ^ 5915896238351009923L);
                                    }
                                 }
                              case 1851607719:
                                 var10002 = 14288L ^ -3962664438659603327L;
                           }

                           var10002 /= 21456L ^ -7601750334365101577L;
                        }
                     }

                     var10001 = 27765 ^ 1849702893;
                  }
               }
            }

            var10000 = 14205 ^ -1135055798;
         }
      }
   }

   private static float pitch() {
      int var3 = 12349 ^ 1029165390 ^ 21839 ^ 1167217337 ^ 9300 ^ 1593646777;
      var3 = 22696 ^ 895297669 ^ var3;
      var3 = 2440 ^ 2035831182 ^ var3;

      while (true) {
         long var10;
         int var10003 = (var10 = Ꮸ - (18621L ^ -4323569703994921002L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (18621L ^ -4323569703994921002L)) {
            if (var10003 == (6680 ^ -6681)) {
               while (true) {
                  long var11;
                  var10003 = (var11 = Ꮸ - (9648L ^ -1565157777004702322L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                  if (Ꮸ != (9648L ^ -1565157777004702322L)) {
                     if (var10003 == (17493 ^ -17494)) {
                        while (true) {
                           long var12;
                           int var10002 = (var12 = Ꮸ - (29127L ^ -1820139448488891429L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                           if (Ꮸ != (29127L ^ -1820139448488891429L)) {
                              if (var10002 == (18948 ^ -18949)) {
                                 return Math.max(0.5F, Math.min(2.0F, 0.5F + ticksInSequence * 0.1F));
                              }

                              var10002 = 17298 ^ -1715824827;
                           }
                        }
                     }

                     var10003 = 23681 ^ 1367808503;
                  }
               }
            }

            var10003 = 26062 ^ -328533728;
         }
      }
   }
}
