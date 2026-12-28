package com.soundify.ui.config;

import com.soundify.security.NetworkUtils;
import com.soundify.util.GuiScreenAdapter;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_368;
import net.minecraft.class_374;
import net.minecraft.class_5250;
import net.minecraft.class_5481;
import net.minecraft.class_368.class_369;

final class ConfigToast implements class_368 {
   private long visibleSinceMillis;
   private static final int MAX_WIDTH = 420;
   private static final int LINE_HEIGHT = 10;
   private class_369 visibility;
   private int height;
   private static final int BORDER = 1;
   private List<class_5481> messageLines;
   private boolean resetTimerPending;
   private transient int C7drhv1gYr;
   private static final Object TOKEN;
   private static final int PADDING_Y = 8;
   protected static long Ꮸ;
   private static final int MIN_WIDTH = 160;
   private class_2561 message;
   private class_2561 title;
   private long displayMillis;
   private static final int PADDING_X = 10;
   private static final int TITLE_GAP = 4;
   private int width;
   private static String jboiejorex;
   private static int GDig4Xcz2A;

   private static byte[] mvywackfutyvkkk() {
      byte[] var10000 = new byte[12129 ^ 12137];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)(10507 ^ 10507);
      var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(879 ^ 879);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(12667 ^ 12667);
      var10000[10357 ^ 10358] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[28153 ^ 28157] = (byte)(2965 ^ 2965);
      var10000[14539 ^ 14542] = (byte)(14997 ^ 14997);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(8647 ^ 8647);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(16004 ^ 16004);
      return var10000;
   }

   public Object method_1987() {
      int var3 = 322960572 >>> "\u0000\u0000".length() ^ 22756 ^ 1982573714 ^ -907557752 >>> "\u0000\u0000".length();
      var3 = 2216 ^ 1916618658 ^ var3;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -189294148:
            default:
               return TOKEN;
            case 998964696:
               var10000 = (28187L ^ -5139297666416432853L) / (3689363955383606276L >>> "\u0000\u0000".length());
         }
      }
   }

   private ConfigToast(class_2561 var1, class_2561 var2, int var3) {
      int var6 = 10138 ^ 1168287006 ^ 31832 ^ 1532373617;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -189294148:
            default:
               super();

               while (true) {
                  long var35;
                  int var16 = (var35 = Ꮸ - (7869486639974534460L >>> "\u0000\u0000".length())) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                  if (var16 != 0) {
                     if (var16 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        label195: {
                           switch (ewghpsnuxtikprom.intfxjihstfbuyra(var6)) {
                              case 200950523:
                                 var6 = 24007 ^ 1755278679 ^ var6;
                              case 1499386291:
                                 int var10000 = 22613 ^ 683833473;
                                 int var18 = -1585621792 >>> "\u0000\u0000".length();
                                 byte[] var8 = new byte[24517 ^ 24527];
                                 var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                    >>> "\u0000\u0000".length()] = (byte)(7829 ^ -7837);
                                 var8[9290 ^ 9294] = (byte)(200 >>> "\u0000\u0000".length());
                                 var8[16871 ^ 16870] = (byte)(200 >>> "\u0000\u0000".length());
                                 var8[13959 ^ 13954] = (byte)(27347 ^ 27367);
                                 var8["".length() >>> "\u0000\u0000".length()] = (byte)(10427 ^ 10378);
                                 var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(13675 ^ 13659);
                                 var8[16077 ^ 16074] = (byte)(196 >>> "\u0000\u0000".length());
                                 var8[11600 ^ 11608] = (byte)(224 >>> "\u0000\u0000".length());
                                 var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(224
                                    >>> "\u0000\u0000".length());
                                 var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()] = (byte)(21149 ^ 21161);
                                 var8[16059 ^ 16056] = (byte)(204 >>> "\u0000\u0000".length());
                                 String var10002 = new String(var8);
                                 long var10003 = Ꮸ;

                                 label169:
                                 while (true) {
                                    switch ((int)var10003) {
                                       case -1996258011:
                                          var10003 = 32193L ^ -2091312705637391402L;
                                          break;
                                       case -1711066970:
                                          var10003 = 10879L ^ -612530790911398415L;
                                          break;
                                       case -189294148:
                                       default:
                                          var6 = var10000 ^ var18 ^ Integer.parseInt(var10002) ^ var3;
                                          int var19 = 12083 ^ 886919797;
                                          long var25 = Ꮸ;

                                          while (true) {
                                             long var26;
                                             switch ((int)var25) {
                                                case -1345950384:
                                                   var26 = 17904L ^ 7899012778347480220L;
                                                   break;
                                                case -344526303:
                                                   var26 = 22267L ^ 843755716675854406L;
                                                   break;
                                                case -189294148:
                                                default:
                                                   int var20 = var19 ^ GDig4Xcz2A;
                                                   long var27 = Ꮸ;

                                                   while (true) {
                                                      long var28;
                                                      switch ((int)var27) {
                                                         case -1607924221:
                                                            var28 = 21658L ^ 6219506476782399145L;
                                                            break;
                                                         case -189294148:
                                                         default:
                                                            this.C7drhv1gYr = var20;

                                                            label157:
                                                            while (true) {
                                                               var10001 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10001) {
                                                                     case -887534956:
                                                                        var10001 = 28030L ^ 1788886836360560669L;
                                                                        break;
                                                                     case -189294148:
                                                                     default:
                                                                        switch (ewghpsnuxtikprom.intfxjihstfbuyra(var6)) {
                                                                           case 91323485:
                                                                              var6 ^= -571870868 >>> "\u0000\u0000".length();
                                                                              break label195;
                                                                           case 558454325:
                                                                           default:
                                                                              break label169;
                                                                           case 1096340332:
                                                                              break label195;
                                                                           case 1688771786:
                                                                              continue label157;
                                                                        }
                                                                     case 266414887:
                                                                        var10001 = 9564L ^ 4925086797935804789L;
                                                                  }

                                                                  var10001 /= 8964144752405135348L >>> "\u0000\u0000".length();
                                                               }
                                                            }
                                                         case 2049900511:
                                                            var28 = 9478L ^ 6059626197595162143L;
                                                      }

                                                      var27 = var28 / (18040L ^ -1626377095194331592L);
                                                   }
                                                case 31695308:
                                                   var26 = 970L ^ 293705993292533141L;
                                             }

                                             var25 = var26 / (1117077328028430248L >>> "\u0000\u0000".length());
                                          }
                                       case -32360062:
                                          var10003 = 23654L ^ 4867106452077148188L;
                                    }

                                    var10003 /= 17412L ^ 7099680815592245599L;
                                 }
                              case 1246329223:
                              default:
                                 break;
                              case 1540159817:
                                 continue;
                           }

                           long var14 = Ꮸ;

                           while (true) {
                              switch ((int)var14) {
                                 case -189294148:
                                 default:
                                    IOException var15 = new IOException;

                                    while (true) {
                                       long var36;
                                       int var29 = (var36 = Ꮸ - (2799L ^ 6990071749103743673L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                       if (Ꮸ != (2799L ^ 6990071749103743673L)) {
                                          if (var29 == (19404 ^ -19405)) {
                                             var15./* $VF: Unable to resugar constructor */<init>();
                                             throw var15;
                                          }

                                          var29 = 21701 ^ 1628372395;
                                       }
                                    }
                                 case 380076806:
                                    var14 = (15826L ^ 5546705451794288989L) / (12153L ^ -5472234300512201965L);
                              }
                           }
                        }

                        var6 = 5771 ^ 736413606 ^ var6;
                        var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -189294148:
                              default:
                                 long var31 = Ꮸ;

                                 while (true) {
                                    switch ((int)var31) {
                                       case -1656972784:
                                          var31 = (15079L ^ -878785736704484161L) / (15104L ^ -204260792794197152L);
                                          break;
                                       case -189294148:
                                       default:
                                          this.visibility = class_369.field_2210;
                                          var6 = -1812256344 >>> "\u0000\u0000".length() ^ var6;
                                          int var33 = 13417 ^ 1324446144;
                                          long var10004 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10004) {
                                                case -1726111028:
                                                   var10004 = 16779L ^ -8023963329709435764L;
                                                   break;
                                                case -931815657:
                                                   var10004 = 30669L ^ 1727323178090476693L;
                                                   break;
                                                case -189294148:
                                                default:
                                                   this.reset(var1, var2, var33);
                                                   var6 = 6615 ^ 1882707838 ^ var6;
                                                   return;
                                             }

                                             var10004 /= 32547L ^ 6669811325867222824L;
                                          }
                                    }
                                 }
                              case 83456674:
                                 var10001 = 6991L ^ 6815180836962642054L;
                                 break;
                              case 346660343:
                                 var10001 = 6032L ^ 7675130058308270310L;
                                 break;
                              case 939363892:
                                 var10001 = 24841L ^ 9211092952039626922L;
                           }

                           var10001 /= 7622L ^ 4555998255634621906L;
                        }
                     } else {
                        int var17 = 1931312136 >>> "\u0000\u0000".length();
                     }
                  }
               }
            case -28300705:
               var10001 = (885367961295894952L >>> "\u0000\u0000".length()) / (15191L ^ -6198142266030621603L);
         }
      }
   }

   private static byte[] ylurmvwarxqchla() {
      byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[6974 ^ 6975] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[2746 ^ 2744] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(8653 ^ 8653);
      var10000[7057 ^ 7061] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[28475 ^ 28478] = (byte)(19748 ^ 19748);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(26262 ^ 26262);
      var10000[7521 ^ 7526] = (byte)("".length() >>> "\u0000\u0000".length());
      return var10000;
   }

   public int method_29050() {
      int var3 = 848 ^ 1414767946 ^ -1190355788 >>> "\u0000\u0000".length() ^ 28036 ^ 846830758;
      var3 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() ^ 1348049636 ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (7320899911407515072L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.height;
            }

            var10001 = 18960 ^ 1600321620;
         }
      }
   }

   public void method_61989(class_374 var1, long var2) {
      int var8 = -1860134492 >>> "\u0000\u0000".length() ^ 24148 ^ 2133986158 ^ -907557752 >>> "\u0000\u0000".length();
      var8 = 15002 ^ 1362107208 ^ var8;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -189294148:
            default:
               if (this.resetTimerPending) {
                  var8 = -1483794972 >>> "\u0000\u0000".length() ^ var8;

                  label200:
                  while (true) {
                     long var42;
                     int var10002 = (var42 = Ꮸ - (12211L ^ -1694972309296822229L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                     if (Ꮸ != (12211L ^ -1694972309296822229L)) {
                        if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           this.visibleSinceMillis = var2;
                           var8 = -1277865388 >>> "\u0000\u0000".length() ^ var8;
                           int var21 = "".length() >>> "\u0000\u0000".length();
                           long var29 = Ꮸ;

                           while (true) {
                              switch ((int)var29) {
                                 case -1416450739:
                                    var29 = (17129L ^ 7965084713635153126L) / (9447L ^ 8190882339581785204L);
                                    break;
                                 case -189294148:
                                 default:
                                    this.resetTimerPending = (boolean)var21;
                                    var8 = -1100522724 >>> "\u0000\u0000".length() ^ var8;
                                    break label200;
                              }
                           }
                        }

                        var10002 = 10786 ^ -2051454362;
                     }
                  }
               } else {
                  while (true) {
                     long var43;
                     int var30 = (var43 = Ꮸ - (11121L ^ 5425417507509466000L)) == 0L ? 0 : (var43 < 0L ? -1 : 1);
                     if (Ꮸ != (11121L ^ 5425417507509466000L)) {
                        if (var30 == (2409 ^ -2410)) {
                           var8 = zaqizolfsooscpml(var8, -1438835540 >>> "\u0000\u0000".length());
                           break;
                        }

                        var30 = -443099092 >>> "\u0000\u0000".length();
                     }
                  }
               }

               var8 = 12253 ^ 1694180364 ^ var8;

               while (true) {
                  long var44;
                  int var10003 = (var44 = Ꮸ - (4967520149868918892L >>> "\u0000\u0000".length())) == 0L ? 0 : (var44 < 0L ? -1 : 1);
                  if (var10003 != 0) {
                     if (var10003 == (14090 ^ 14091)) {
                        var10001 = var2 - this.visibleSinceMillis;
                        long var32 = Ꮸ;

                        while (true) {
                           switch ((int)var32) {
                              case -189294148:
                              default:
                                 double var10000 = Math.max(16797L ^ 16797L, var10001);
                                 var32 = Ꮸ;

                                 while (true) {
                                    switch ((int)var32) {
                                       case -189294148:
                                       default:
                                          double var23 = this.displayMillis;

                                          while (true) {
                                             long var45;
                                             var10003 = (var45 = Ꮸ - (8708L ^ -4725049089917521884L)) == 0L ? 0 : (var45 < 0L ? -1 : 1);
                                             if (Ꮸ != (8708L ^ -4725049089917521884L)) {
                                                if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   if (var10000 >= var23 * var1.method_48221()) {
                                                      var8 = 9766 ^ 1548264989 ^ var8;
                                                      var10001 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10001) {
                                                            case -189294148:
                                                            default:
                                                               class_369 var27 = class_369.field_2209;

                                                               while (true) {
                                                                  long var46;
                                                                  int var37 = (var46 = Ꮸ - (8047853977446303736L >>> "\u0000\u0000".length())) == 0L
                                                                     ? 0
                                                                     : (var46 < 0L ? -1 : 1);
                                                                  if (var37 != 0) {
                                                                     if (var37 == (9498 ^ 9499)) {
                                                                        this.visibility = var27;
                                                                        var8 = -1058996520 >>> "\u0000\u0000".length() ^ var8;
                                                                        return;
                                                                     }

                                                                     int var38 = 23302 ^ 763396135;
                                                                  }
                                                               }
                                                            case 2088921688:
                                                               var10001 = (32583L ^ 2290658657657297981L) / (23676L ^ 7719806223122919705L);
                                                         }
                                                      }
                                                   } else {
                                                      while (true) {
                                                         long var47;
                                                         int var24 = (var47 = Ꮸ - (18036L ^ -4451345015547808334L)) == 0L ? 0 : (var47 < 0L ? -1 : 1);
                                                         if (Ꮸ != (18036L ^ -4451345015547808334L)) {
                                                            if (var24 == (24916 ^ 24917)) {
                                                               switch (ewghpsnuxtikprom.intfxjihstfbuyra(var8)) {
                                                                  case 55069248:
                                                                     break;
                                                                  case 86714875:
                                                                     var8 = 24502 ^ 1819336763 ^ var8;
                                                                     return;
                                                                  case 876954305:
                                                                  default:
                                                                     while (true) {
                                                                        long var48;
                                                                        int var17 = (var48 = Ꮸ - (12645L ^ 2285164716960577589L)) == 0L
                                                                           ? 0
                                                                           : (var48 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (12645L ^ 2285164716960577589L)) {
                                                                           if (var17 == (19691 ^ 19690)) {
                                                                              RuntimeException var19 = new RuntimeException;

                                                                              while (true) {
                                                                                 long var49;
                                                                                 int var35 = (var49 = Ꮸ - (12678L ^ 8868706145659177841L)) == 0L
                                                                                    ? 0
                                                                                    : (var49 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (12678L ^ 8868706145659177841L)) {
                                                                                    if (var35 == (7740 ^ -7741)) {
                                                                                       var19./* $VF: Unable to resugar constructor */<init>();
                                                                                       throw var19;
                                                                                    }

                                                                                    int var36 = 6978 ^ 1777226889;
                                                                                 }
                                                                              }
                                                                           }

                                                                           int var18 = -352985864 >>> "\u0000\u0000".length();
                                                                        }
                                                                     }
                                                                  case 1070230438:
                                                                     return;
                                                               }
                                                            } else {
                                                               int var25 = 30424 ^ 1451051657;
                                                            }
                                                         }
                                                      }
                                                   }
                                                }

                                                var10003 = 19563 ^ -594628672;
                                             }
                                          }
                                       case 1602123243:
                                          var32 = (12682L ^ -5213422498031845512L) / (6734L ^ -4428484873388931258L);
                                    }
                                 }
                              case -101411714:
                                 var32 = 13486L ^ -4555193598554225632L;
                                 break;
                              case -19044974:
                                 var32 = 6941L ^ -2166610639384494686L;
                                 break;
                              case 1521449409:
                                 var32 = 19162L ^ 8637202320513100802L;
                           }

                           var32 /= 29244L ^ -926681831618110749L;
                        }
                     }

                     var10003 = 7690 ^ 540030142;
                  }
               }
            case -50122786:
               var10001 = 10619L ^ -5513378725666232799L;
               break;
            case 657007647:
               var10001 = 28092L ^ 4795819603346224286L;
         }

         var10001 /= 17446L ^ -736294258392008329L;
      }
   }

   private void drawBorder(class_332 var1, int var2) {
      int var5 = 637796196 >>> "\u0000\u0000".length() ^ 11914 ^ 1587813885 ^ -907557752 >>> "\u0000\u0000".length() ^ var2;
      var5 = 11686 ^ 1253455284 ^ var5;
      int var10001 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length();
      int var10002 = 9229 ^ 9229;
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -1519854911:
               var10004 = 28433L ^ -3466124307082320887L;
               break;
            case -652270417:
               var10004 = 29808L ^ -8579208497258352279L;
               break;
            case -189294148:
            default:
               int var21 = 21094 ^ 21095;
               int var10005 = 7066 ^ -1641615;
               long var10006 = Ꮸ;

               while (true) {
                  switch ((int)var10006) {
                     case -1321021281:
                        var10006 = 10332L ^ 6131361973424451214L;
                        break;
                     case -1265085656:
                        var10006 = 3533L ^ -2265511311083663484L;
                        break;
                     case -189294148:
                     default:
                        var1.method_25294(var10001, var10002, this.width, var21, var10005);
                        var5 = 10934 ^ 1967231497 ^ var5;
                        var10001 = 2509 ^ 2509;
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -189294148:
                              default:
                                 while (true) {
                                    long var40;
                                    int var22 = (var40 = Ꮸ - (5886L ^ 6213649105973195700L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                    if (Ꮸ != (5886L ^ 6213649105973195700L)) {
                                       if (var22 == (30873 ^ -30874)) {
                                          long var28 = Ꮸ;

                                          while (true) {
                                             switch ((int)var28) {
                                                case -189294148:
                                                default:
                                                   while (true) {
                                                      long var41;
                                                      int var35 = (var41 = Ꮸ - (32L ^ 5426537049757420124L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                                                      if (Ꮸ != (32L ^ 5426537049757420124L)) {
                                                         if (var35 == (26973 ^ -26974)) {
                                                            var1.method_25294(var10001, this.height - (30480 ^ 30481), this.width, this.height, 3838 ^ -1645035);
                                                            var5 = 27791 ^ 1595868737 ^ var5;
                                                            var10001 = "".length() >>> "\u0000\u0000".length();
                                                            var10002 = "".length() >>> "\u0000\u0000".length();
                                                            int var19 = 24817 ^ 24816;
                                                            long var29 = Ꮸ;

                                                            while (true) {
                                                               long var33;
                                                               switch ((int)var29) {
                                                                  case -2012719155:
                                                                     var33 = 24456L ^ 7213102636049167869L;
                                                                     break;
                                                                  case -1115483786:
                                                                     var33 = -2403081650046237708L >>> "\u0000\u0000".length();
                                                                     break;
                                                                  case -881973775:
                                                                     var33 = 4919403083139190000L >>> "\u0000\u0000".length();
                                                                     break;
                                                                  case -189294148:
                                                                  default:
                                                                     var10005 = 4682 ^ -1639775;
                                                                     var10006 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10006) {
                                                                           case -1487068932:
                                                                              var10006 = (2196L ^ 1301210259595633139L) / (10543L ^ 5075639663687843372L);
                                                                              break;
                                                                           case -189294148:
                                                                           default:
                                                                              var1.method_25294(var10001, var10002, var19, this.height, var10005);
                                                                              var5 = 18759 ^ 851895042 ^ var5;

                                                                              while (true) {
                                                                                 long var42;
                                                                                 var10002 = (var42 = Ꮸ - (23039L ^ 5382209085067720380L)) == 0L
                                                                                    ? 0
                                                                                    : (var42 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (23039L ^ 5382209085067720380L)) {
                                                                                    if (var10002 == (29405 ^ -29406)) {
                                                                                       var10001 = this.width
                                                                                          - ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                                                       var10002 = "".length() >>> "\u0000\u0000".length();
                                                                                       var10004 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10004) {
                                                                                             case -423817270:
                                                                                                var10004 = -4650347578089764248L >>> "\u0000\u0000".length();
                                                                                                break;
                                                                                             case -189294148:
                                                                                             default:
                                                                                                int var20 = this.width;
                                                                                                long var31 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var32;
                                                                                                   switch ((int)var31) {
                                                                                                      case -2097360070:
                                                                                                         var32 = 6948L ^ -2924747837564468051L;
                                                                                                         break;
                                                                                                      case -583717827:
                                                                                                         var32 = 21158L ^ -4605207732639061869L;
                                                                                                         break;
                                                                                                      case -189294148:
                                                                                                      default:
                                                                                                         int var26 = this.height;

                                                                                                         while (true) {
                                                                                                            long var43;
                                                                                                            int var38 = (
                                                                                                                     var43 = Ꮸ
                                                                                                                        - (
                                                                                                                           -7075556212074531980L
                                                                                                                              >>> "\u0000\u0000".length()
                                                                                                                        )
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var43 < 0L ? -1 : 1);
                                                                                                            if (var38 != 0) {
                                                                                                               if (var38
                                                                                                                  == "\u0000\u0000\u0000\u0000".length()
                                                                                                                     >>> "\u0000\u0000".length()) {
                                                                                                                  var1.method_25294(
                                                                                                                     var10001,
                                                                                                                     var10002,
                                                                                                                     var20,
                                                                                                                     var26,
                                                                                                                     17064 ^ -1660349
                                                                                                                  );
                                                                                                                  var5 = 32271 ^ 557706026 ^ var5;
                                                                                                                  return;
                                                                                                               }

                                                                                                               int var39 = 17292 ^ 1107762800;
                                                                                                            }
                                                                                                         }
                                                                                                      case 737795617:
                                                                                                         var32 = 867L ^ -7678138167777923633L;
                                                                                                   }

                                                                                                   var31 = var32 / (8096L ^ -4541101635987890354L);
                                                                                                }
                                                                                             case 674231606:
                                                                                                var10004 = 25708L ^ 2176260143913620181L;
                                                                                          }

                                                                                          var10004 /= 9949L ^ -2952100378026350670L;
                                                                                       }
                                                                                    }

                                                                                    var10002 = 14050 ^ 1272377997;
                                                                                 }
                                                                              }
                                                                        }
                                                                     }
                                                               }

                                                               var29 = var33 / (32355L ^ -5608627025303118473L);
                                                            }
                                                         }

                                                         int var36 = 12542 ^ 2005903379;
                                                      }
                                                   }
                                                case 1790825358:
                                                   var28 = (22258L ^ 2058150299937173252L) / (26129L ^ -6160322395283027227L);
                                             }
                                          }
                                       }

                                       int var23 = 22872 ^ 1150336776;
                                    }
                                 }
                              case 666595184:
                                 var10003 = 20645L ^ -989424468163719515L;
                                 break;
                              case 1486075554:
                                 var10003 = 21551L ^ -6829627625736088993L;
                           }

                           var10003 /= 20118L ^ 7700041588235518486L;
                        }
                     case 1922785322:
                        var10006 = 17975L ^ -3209843334241586140L;
                  }

                  var10006 /= 25302L ^ -5247952068833572464L;
               }
         }

         var10004 /= 18295L ^ 5908931086724344538L;
      }
   }

   public int method_29049() {
      int var3 = 22979 ^ 1782290967 ^ 22468 ^ 1085866258 ^ 1045 ^ 846853431;
      var3 = 922859920 >>> "\u0000\u0000".length() ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (6063L ^ -9074360103653061197L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (6063L ^ -9074360103653061197L)) {
            if (var10001 == (13606 ^ 13607)) {
               return this.width;
            }

            var10001 = 7877 ^ 881967239;
         }
      }
   }

   public int method_45072() {
      int var3 = 14743 ^ 1851762118 ^ 25930 ^ 815347939 ^ 30381 ^ 846825359;
      var3 = 28361 ^ 1853085431 ^ var3;
      int var10000 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -512018099:
               var10002 = (14733L ^ -4628036292995140217L) / (13507L ^ -7409603714535991259L);
               break;
            case -189294148:
            default:
               while (true) {
                  long var7;
                  int var5 = (var7 = Ꮸ - (7744L ^ 5413545143498784990L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (7744L ^ 5413545143498784990L)) {
                     if (var5 == (15346 ^ -15347)) {
                        return Math.max(
                           var10000,
                           (this.height + (128 >>> "\u0000\u0000".length()) - ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()))
                              / (128 >>> "\u0000\u0000".length())
                        );
                     }

                     int var6 = 31919 ^ 1499883361;
                  }
               }
         }
      }
   }

   private void reset(class_2561 var1, class_2561 var2, int var3) {
      int var7 = 17200 ^ 911505190 ^ 22749 ^ 1166605991 ^ -907557752 >>> "\u0000\u0000".length() ^ var3;
      var7 = 21863 ^ 2129308040 ^ var7;

      while (true) {
         long var95;
         int var10002 = (var95 = Ꮸ - (-6044593369712177768L >>> "\u0000\u0000".length())) == 0L ? 0 : (var95 < 0L ? -1 : 1);
         if (var10002 != 0) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               this.title = var1;
               var7 = 8524 ^ 1236586532 ^ var7;
               long var37 = Ꮸ;

               while (true) {
                  long var38;
                  switch ((int)var37) {
                     case -189294148:
                     default:
                        this.message = var2;
                        var7 = 21145 ^ 1216104323 ^ var7;
                        var7 = 23065 ^ 1331186453 ^ var7;
                        var7 = 23195 ^ 1285899399 ^ var7;
                        var7 = 15848 ^ 1530801416 ^ var7;
                        var7 = -153840500 >>> "\u0000\u0000".length() ^ var7;
                        var7 = 26739 ^ 98110460 ^ var7;
                        var7 = 929073644 >>> "\u0000\u0000".length() ^ var7;

                        while (true) {
                           long var96;
                           int var10003 = (var96 = Ꮸ - (17079L ^ 2448722007340129988L)) == 0L ? 0 : (var96 < 0L ? -1 : 1);
                           if (Ꮸ != (17079L ^ 2448722007340129988L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 while (true) {
                                    long var97;
                                    int var10004 = (var97 = Ꮸ - (15623L ^ -3403157050839978226L)) == 0L ? 0 : (var97 < 0L ? -1 : 1);
                                    if (Ꮸ != (15623L ^ -3403157050839978226L)) {
                                       if (var10004 == (28207 ^ 28206)) {
                                          class_327 var59 = class_310.method_1551().field_1772;

                                          while (true) {
                                             long var98;
                                             int var10005 = (var98 = Ꮸ - (1639496945388461336L >>> "\u0000\u0000".length())) == 0L ? 0 : (var98 < 0L ? -1 : 1);
                                             if (var10005 != 0) {
                                                if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   var10003 = var59.method_27525(var1);
                                                   var10004 = 1600 >>> "\u0000\u0000".length();
                                                   long var78 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var78) {
                                                         case -189294148:
                                                         default:
                                                            while (true) {
                                                               long var99;
                                                               int var10006 = (var99 = Ꮸ - (20869L ^ 4328261211347728284L)) == 0L ? 0 : (var99 < 0L ? -1 : 1);
                                                               if (Ꮸ != (20869L ^ 4328261211347728284L)) {
                                                                  if (var10006 == (2655 ^ -2656)) {
                                                                     long var10007 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10007) {
                                                                           case -1364446659:
                                                                              var10007 = 12305L ^ 7468448479433039063L;
                                                                              break;
                                                                           case -434964986:
                                                                              var10007 = 30249L ^ 5807508793765912473L;
                                                                              break;
                                                                           case -189294148:
                                                                           default:
                                                                              var10005 = class_310.method_1551().field_1772.method_27525(var2);
                                                                              long var92 = Ꮸ;

                                                                              while (true) {
                                                                                 long var93;
                                                                                 switch ((int)var92) {
                                                                                    case -1272604057:
                                                                                       var93 = 30244L ^ -3239504737581439199L;
                                                                                       break;
                                                                                    case -189294148:
                                                                                    default:
                                                                                       while (true) {
                                                                                          long var100;
                                                                                          var10005 = (var100 = Ꮸ - (25830L ^ -3883454650190572786L)) == 0L
                                                                                             ? 0
                                                                                             : (var100 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (25830L ^ -3883454650190572786L)) {
                                                                                             if (var10005 == (7658 ^ 7659)) {
                                                                                                while (true) {
                                                                                                   long var101;
                                                                                                   var10004 = (var101 = Ꮸ - (2584L ^ -5451901117376861765L))
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var101 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (2584L ^ -5451901117376861765L)) {
                                                                                                      if (var10004 == (11262 ^ 11263)) {
                                                                                                         while (true) {
                                                                                                            long var102;
                                                                                                            var10003 = (
                                                                                                                     var102 = Ꮸ
                                                                                                                        - (23144L ^ -8031225820740687229L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var102 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (23144L ^ -8031225820740687229L)) {
                                                                                                               if (var10003 == (23466 ^ 23467)) {
                                                                                                                  int var10001 = Math.min(
                                                                                                                     644 ^ 800,
                                                                                                                     Math.max(
                                                                                                                        14378 ^ 14474,
                                                                                                                        Math.max(
                                                                                                                              var10003,
                                                                                                                              Math.min(var10004, var10005)
                                                                                                                           )
                                                                                                                           + (3278 ^ 3290)
                                                                                                                     )
                                                                                                                  );
                                                                                                                  long var40 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var40) {
                                                                                                                        case -189294148:
                                                                                                                        default:
                                                                                                                           this.width = var10001;
                                                                                                                           var7 = 13303 ^ 445098097 ^ var7;
                                                                                                                           int var10000 = "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length();
                                                                                                                           long var41 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              long var57;
                                                                                                                              switch ((int)var41) {
                                                                                                                                 case -1345879044:
                                                                                                                                    var57 = 28982L
                                                                                                                                       ^ 5401830016003867647L;
                                                                                                                                    break;
                                                                                                                                 case -1303931227:
                                                                                                                                    var57 = 16934L
                                                                                                                                       ^ -7750247697534622140L;
                                                                                                                                    break;
                                                                                                                                 case -407705910:
                                                                                                                                    var57 = 12889L
                                                                                                                                       ^ -6739180394059641770L;
                                                                                                                                    break;
                                                                                                                                 case -189294148:
                                                                                                                                 default:
                                                                                                                                    var10001 = this.width
                                                                                                                                       - (19049 ^ 19069);

                                                                                                                                    while (true) {
                                                                                                                                       long var103;
                                                                                                                                       var10002 = (
                                                                                                                                                var103 = Ꮸ
                                                                                                                                                   - (
                                                                                                                                                      13273L
                                                                                                                                                         ^ 1677250291092664286L
                                                                                                                                                   )
                                                                                                                                             )
                                                                                                                                             == 0L
                                                                                                                                          ? 0
                                                                                                                                          : (
                                                                                                                                             var103 < 0L
                                                                                                                                                ? -1
                                                                                                                                                : 1
                                                                                                                                          );
                                                                                                                                       if (Ꮸ
                                                                                                                                          != (
                                                                                                                                             13273L
                                                                                                                                                ^ 1677250291092664286L
                                                                                                                                          )) {
                                                                                                                                          if (var10002
                                                                                                                                             == "\u0000\u0000\u0000\u0000"
                                                                                                                                                   .length()
                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                   .length()) {
                                                                                                                                             int var4 = Math.max(
                                                                                                                                                var10000,
                                                                                                                                                var10001
                                                                                                                                             );
                                                                                                                                             var7 = 8981
                                                                                                                                                ^ 1483244054
                                                                                                                                                ^ var7;
                                                                                                                                             long var27 = Ꮸ;

                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var27) {
                                                                                                                                                   case -189294148:
                                                                                                                                                   default:
                                                                                                                                                      class_310 var28 = class_310.method_1551();
                                                                                                                                                      long var44 = Ꮸ;

                                                                                                                                                      while (true) {
                                                                                                                                                         long var45;
                                                                                                                                                         switch ((int)var44) {
                                                                                                                                                            case -1344633698:
                                                                                                                                                               var45 = 7927258995668471540L
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length();
                                                                                                                                                               break;
                                                                                                                                                            case -189294148:
                                                                                                                                                            default:
                                                                                                                                                               long var72 = Ꮸ;

                                                                                                                                                               while (true) {
                                                                                                                                                                  long var73;
                                                                                                                                                                  switch ((int)var72) {
                                                                                                                                                                     case -1015595056:
                                                                                                                                                                        var73 = 3406L
                                                                                                                                                                           ^ -890133153389783046L;
                                                                                                                                                                        break;
                                                                                                                                                                     case -189294148:
                                                                                                                                                                     default:
                                                                                                                                                                        List var30 = var28.field_1772
                                                                                                                                                                           .method_1728(
                                                                                                                                                                              var2,
                                                                                                                                                                              var4
                                                                                                                                                                           );
                                                                                                                                                                        long var46 = Ꮸ;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           switch ((int)var46) {
                                                                                                                                                                              case -189294148:
                                                                                                                                                                              default:
                                                                                                                                                                                 this.messageLines = var30;
                                                                                                                                                                                 var7 = 6600
                                                                                                                                                                                    ^ 2109308581
                                                                                                                                                                                    ^ var7;
                                                                                                                                                                                 var7 = 699
                                                                                                                                                                                    ^ 2016159635
                                                                                                                                                                                    ^ var7;
                                                                                                                                                                                 var7 = 626784700
                                                                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                                                                          .length()
                                                                                                                                                                                    ^ var7;

                                                                                                                                                                                 while (true) {
                                                                                                                                                                                    long var104;
                                                                                                                                                                                    var10005 = (
                                                                                                                                                                                             var104 = Ꮸ
                                                                                                                                                                                                - (
                                                                                                                                                                                                   3827L
                                                                                                                                                                                                      ^ -633845339507690479L
                                                                                                                                                                                                )
                                                                                                                                                                                          )
                                                                                                                                                                                          == 0L
                                                                                                                                                                                       ? 0
                                                                                                                                                                                       : (
                                                                                                                                                                                          var104
                                                                                                                                                                                                < 0L
                                                                                                                                                                                             ? -1
                                                                                                                                                                                             : 1
                                                                                                                                                                                       );
                                                                                                                                                                                    if (Ꮸ
                                                                                                                                                                                       != (
                                                                                                                                                                                          3827L
                                                                                                                                                                                             ^ -633845339507690479L
                                                                                                                                                                                       )
                                                                                                                                                                                       )
                                                                                                                                                                                     {
                                                                                                                                                                                       if (var10005
                                                                                                                                                                                          == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                .length()
                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                .length()
                                                                                                                                                                                          )
                                                                                                                                                                                        {
                                                                                                                                                                                          long var84 = Ꮸ;

                                                                                                                                                                                          while (true) {
                                                                                                                                                                                             switch ((int)var84) {
                                                                                                                                                                                                case -189294148:
                                                                                                                                                                                                default:
                                                                                                                                                                                                   var10004 = this.messageLines
                                                                                                                                                                                                      .size();
                                                                                                                                                                                                   long var85 = Ꮸ;

                                                                                                                                                                                                   while (true) {
                                                                                                                                                                                                      long var90;
                                                                                                                                                                                                      switch ((int)var85) {
                                                                                                                                                                                                         case -1577026584:
                                                                                                                                                                                                            var90 = 1026L
                                                                                                                                                                                                               ^ 7868201627028065484L;
                                                                                                                                                                                                            break;
                                                                                                                                                                                                         case -1567878293:
                                                                                                                                                                                                            var90 = 13991L
                                                                                                                                                                                                               ^ -6643265235745853512L;
                                                                                                                                                                                                            break;
                                                                                                                                                                                                         case -189294148:
                                                                                                                                                                                                         default:
                                                                                                                                                                                                            var10002 = (
                                                                                                                                                                                                                  "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                        .length()
                                                                                                                                                                                                                     >>> "\u0000\u0000"
                                                                                                                                                                                                                        .length()
                                                                                                                                                                                                               )
                                                                                                                                                                                                               + Math.max(
                                                                                                                                                                                                                     "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                                                                           .length(),
                                                                                                                                                                                                                     var10004
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                  * (
                                                                                                                                                                                                                     14267
                                                                                                                                                                                                                        ^ 14257
                                                                                                                                                                                                                  );
                                                                                                                                                                                                            long var64 = Ꮸ;

                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                               long var65;
                                                                                                                                                                                                               switch ((int)var64) {
                                                                                                                                                                                                                  case -481417960:
                                                                                                                                                                                                                     var65 = 13115L
                                                                                                                                                                                                                        ^ -7415405229385590137L;
                                                                                                                                                                                                                     break;
                                                                                                                                                                                                                  case -357228277:
                                                                                                                                                                                                                     var65 = 8448L
                                                                                                                                                                                                                        ^ -4883700288049575677L;
                                                                                                                                                                                                                     break;
                                                                                                                                                                                                                  case -189294148:
                                                                                                                                                                                                                  default:
                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                        long var105;
                                                                                                                                                                                                                        var10002 = (
                                                                                                                                                                                                                                 var105 = Ꮸ
                                                                                                                                                                                                                                    - (
                                                                                                                                                                                                                                       4165L
                                                                                                                                                                                                                                          ^ 7746452023172047583L
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              == 0L
                                                                                                                                                                                                                           ? 0
                                                                                                                                                                                                                           : (
                                                                                                                                                                                                                              var105
                                                                                                                                                                                                                                    < 0L
                                                                                                                                                                                                                                 ? -1
                                                                                                                                                                                                                                 : 1
                                                                                                                                                                                                                           );
                                                                                                                                                                                                                        if (Ꮸ
                                                                                                                                                                                                                           != (
                                                                                                                                                                                                                              4165L
                                                                                                                                                                                                                                 ^ 7746452023172047583L
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                         {
                                                                                                                                                                                                                           if (var10002
                                                                                                                                                                                                                              == (
                                                                                                                                                                                                                                 29257
                                                                                                                                                                                                                                    ^ -29258
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                              this.height = Math.max(
                                                                                                                                                                                                                                 128
                                                                                                                                                                                                                                    >>> "\u0000\u0000"
                                                                                                                                                                                                                                       .length(),
                                                                                                                                                                                                                                 var10002
                                                                                                                                                                                                                              );
                                                                                                                                                                                                                              var7 = 26088
                                                                                                                                                                                                                                 ^ 2059779011
                                                                                                                                                                                                                                 ^ var7;

                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                 long var106;
                                                                                                                                                                                                                                 var10005 = (
                                                                                                                                                                                                                                          var106 = Ꮸ
                                                                                                                                                                                                                                             - (
                                                                                                                                                                                                                                                4039L
                                                                                                                                                                                                                                                   ^ 2237816663179013262L
                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                       == 0L
                                                                                                                                                                                                                                    ? 0
                                                                                                                                                                                                                                    : (
                                                                                                                                                                                                                                       var106
                                                                                                                                                                                                                                             < 0L
                                                                                                                                                                                                                                          ? -1
                                                                                                                                                                                                                                          : 1
                                                                                                                                                                                                                                    );
                                                                                                                                                                                                                                 if (Ꮸ
                                                                                                                                                                                                                                    != (
                                                                                                                                                                                                                                       4039L
                                                                                                                                                                                                                                          ^ 2237816663179013262L
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                  {
                                                                                                                                                                                                                                    if (var10005
                                                                                                                                                                                                                                       == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                     {
                                                                                                                                                                                                                                       while (true) {
                                                                                                                                                                                                                                          long var107;
                                                                                                                                                                                                                                          var10005 = (
                                                                                                                                                                                                                                                   var107 = Ꮸ
                                                                                                                                                                                                                                                      - (
                                                                                                                                                                                                                                                         18543L
                                                                                                                                                                                                                                                            ^ 5030784021612499712L
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                )
                                                                                                                                                                                                                                                == 0L
                                                                                                                                                                                                                                             ? 0
                                                                                                                                                                                                                                             : (
                                                                                                                                                                                                                                                var107
                                                                                                                                                                                                                                                      < 0L
                                                                                                                                                                                                                                                   ? -1
                                                                                                                                                                                                                                                   : 1
                                                                                                                                                                                                                                             );
                                                                                                                                                                                                                                          if (Ꮸ
                                                                                                                                                                                                                                             != (
                                                                                                                                                                                                                                                18543L
                                                                                                                                                                                                                                                   ^ 5030784021612499712L
                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                           {
                                                                                                                                                                                                                                             if (var10005
                                                                                                                                                                                                                                                == (
                                                                                                                                                                                                                                                   1167
                                                                                                                                                                                                                                                      ^ -1168
                                                                                                                                                                                                                                                )
                                                                                                                                                                                                                                                )
                                                                                                                                                                                                                                              {
                                                                                                                                                                                                                                                while (true) {
                                                                                                                                                                                                                                                   long var108;
                                                                                                                                                                                                                                                   var10004 = (
                                                                                                                                                                                                                                                            var108 = Ꮸ
                                                                                                                                                                                                                                                               - (
                                                                                                                                                                                                                                                                  27975L
                                                                                                                                                                                                                                                                     ^ 7087703066692629968L
                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                         == 0L
                                                                                                                                                                                                                                                      ? 0
                                                                                                                                                                                                                                                      : (
                                                                                                                                                                                                                                                         var108
                                                                                                                                                                                                                                                               < 0L
                                                                                                                                                                                                                                                            ? -1
                                                                                                                                                                                                                                                            : 1
                                                                                                                                                                                                                                                      );
                                                                                                                                                                                                                                                   if (Ꮸ
                                                                                                                                                                                                                                                      != (
                                                                                                                                                                                                                                                         27975L
                                                                                                                                                                                                                                                            ^ 7087703066692629968L
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                    {
                                                                                                                                                                                                                                                      if (var10004
                                                                                                                                                                                                                                                         == (
                                                                                                                                                                                                                                                            21184
                                                                                                                                                                                                                                                               ^ -21185
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                       {
                                                                                                                                                                                                                                                         long var50 = Math.min(
                                                                                                                                                                                                                                                            48000L
                                                                                                                                                                                                                                                               >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                  .length(),
                                                                                                                                                                                                                                                            (
                                                                                                                                                                                                                                                                  10000L
                                                                                                                                                                                                                                                                     >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                        .length()
                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                               + var2.getString()
                                                                                                                                                                                                                                                                     .length()
                                                                                                                                                                                                                                                                  * (
                                                                                                                                                                                                                                                                     180L
                                                                                                                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                         );
                                                                                                                                                                                                                                                         long var66 = Ꮸ;

                                                                                                                                                                                                                                                         while (true) {
                                                                                                                                                                                                                                                            switch ((int)var66) {
                                                                                                                                                                                                                                                               case -189294148:
                                                                                                                                                                                                                                                               default:
                                                                                                                                                                                                                                                                  long var32 = Math.max(
                                                                                                                                                                                                                                                                     14871L
                                                                                                                                                                                                                                                                        ^ 13751L,
                                                                                                                                                                                                                                                                     var50
                                                                                                                                                                                                                                                                  );
                                                                                                                                                                                                                                                                  long var51 = Ꮸ;

                                                                                                                                                                                                                                                                  while (true) {
                                                                                                                                                                                                                                                                     long var52;
                                                                                                                                                                                                                                                                     switch ((int)var51) {
                                                                                                                                                                                                                                                                        case -189294148:
                                                                                                                                                                                                                                                                        default:
                                                                                                                                                                                                                                                                           this.displayMillis = var32;
                                                                                                                                                                                                                                                                           var7 = 8844
                                                                                                                                                                                                                                                                              ^ 466512556
                                                                                                                                                                                                                                                                              ^ var7;

                                                                                                                                                                                                                                                                           while (true) {
                                                                                                                                                                                                                                                                              long var109;
                                                                                                                                                                                                                                                                              var10001 = (
                                                                                                                                                                                                                                                                                       var109 = Ꮸ
                                                                                                                                                                                                                                                                                          - (
                                                                                                                                                                                                                                                                                             18952L
                                                                                                                                                                                                                                                                                                ^ -1424646861743754385L
                                                                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                                                                    == 0L
                                                                                                                                                                                                                                                                                 ? 0
                                                                                                                                                                                                                                                                                 : (
                                                                                                                                                                                                                                                                                    var109
                                                                                                                                                                                                                                                                                          < 0L
                                                                                                                                                                                                                                                                                       ? -1
                                                                                                                                                                                                                                                                                       : 1
                                                                                                                                                                                                                                                                                 );
                                                                                                                                                                                                                                                                              if (Ꮸ
                                                                                                                                                                                                                                                                                 != (
                                                                                                                                                                                                                                                                                    18952L
                                                                                                                                                                                                                                                                                       ^ -1424646861743754385L
                                                                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                                                               {
                                                                                                                                                                                                                                                                                 if (var10001
                                                                                                                                                                                                                                                                                    == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                                          .length()
                                                                                                                                                                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                          .length()
                                                                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                                                                  {
                                                                                                                                                                                                                                                                                    while (true) {
                                                                                                                                                                                                                                                                                       long var110;
                                                                                                                                                                                                                                                                                       var10002 = (
                                                                                                                                                                                                                                                                                                var110 = Ꮸ
                                                                                                                                                                                                                                                                                                   - (
                                                                                                                                                                                                                                                                                                      31956L
                                                                                                                                                                                                                                                                                                         ^ 7157421257628515259L
                                                                                                                                                                                                                                                                                                   )
                                                                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                                                                             == 0L
                                                                                                                                                                                                                                                                                          ? 0
                                                                                                                                                                                                                                                                                          : (
                                                                                                                                                                                                                                                                                             var110
                                                                                                                                                                                                                                                                                                   < 0L
                                                                                                                                                                                                                                                                                                ? -1
                                                                                                                                                                                                                                                                                                : 1
                                                                                                                                                                                                                                                                                          );
                                                                                                                                                                                                                                                                                       if (Ꮸ
                                                                                                                                                                                                                                                                                          != (
                                                                                                                                                                                                                                                                                             31956L
                                                                                                                                                                                                                                                                                                ^ 7157421257628515259L
                                                                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                                                                        {
                                                                                                                                                                                                                                                                                          if (var10002
                                                                                                                                                                                                                                                                                             == (
                                                                                                                                                                                                                                                                                                7534
                                                                                                                                                                                                                                                                                                   ^ -7535
                                                                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                                                                           {
                                                                                                                                                                                                                                                                                             this.visibility = class_369.field_2210;
                                                                                                                                                                                                                                                                                             var7 = 29259
                                                                                                                                                                                                                                                                                                ^ 1526307240
                                                                                                                                                                                                                                                                                                ^ var7;
                                                                                                                                                                                                                                                                                             var10001 = "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                                                   .length()
                                                                                                                                                                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                                   .length();
                                                                                                                                                                                                                                                                                             long var55 = Ꮸ;

                                                                                                                                                                                                                                                                                             while (true) {
                                                                                                                                                                                                                                                                                                long var56;
                                                                                                                                                                                                                                                                                                switch ((int)var55) {
                                                                                                                                                                                                                                                                                                   case -1228979675:
                                                                                                                                                                                                                                                                                                      var56 = 6431864343717358796L
                                                                                                                                                                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                                            .length();
                                                                                                                                                                                                                                                                                                      break;
                                                                                                                                                                                                                                                                                                   case -189294148:
                                                                                                                                                                                                                                                                                                   default:
                                                                                                                                                                                                                                                                                                      this.resetTimerPending = (boolean)var10001;
                                                                                                                                                                                                                                                                                                      var7 = 17965
                                                                                                                                                                                                                                                                                                         ^ 2078418701
                                                                                                                                                                                                                                                                                                         ^ var7;
                                                                                                                                                                                                                                                                                                      return;
                                                                                                                                                                                                                                                                                                   case 1153008782:
                                                                                                                                                                                                                                                                                                      var56 = 31467L
                                                                                                                                                                                                                                                                                                         ^ -4182934657600634567L;
                                                                                                                                                                                                                                                                                                }

                                                                                                                                                                                                                                                                                                var55 = var56
                                                                                                                                                                                                                                                                                                   / (
                                                                                                                                                                                                                                                                                                      5110L
                                                                                                                                                                                                                                                                                                         ^ 3107233837230677406L
                                                                                                                                                                                                                                                                                                   );
                                                                                                                                                                                                                                                                                             }
                                                                                                                                                                                                                                                                                          }

                                                                                                                                                                                                                                                                                          var10002 = 17149
                                                                                                                                                                                                                                                                                             ^ 654175880;
                                                                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                                                                    }
                                                                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                                                                 var10001 = 886
                                                                                                                                                                                                                                                                                    ^ 274456113;
                                                                                                                                                                                                                                                                              }
                                                                                                                                                                                                                                                                           }
                                                                                                                                                                                                                                                                        case 1702476248:
                                                                                                                                                                                                                                                                           var52 = 14518L
                                                                                                                                                                                                                                                                              ^ 4160038086690647478L;
                                                                                                                                                                                                                                                                           break;
                                                                                                                                                                                                                                                                        case 1930009901:
                                                                                                                                                                                                                                                                           var52 = 15202L
                                                                                                                                                                                                                                                                              ^ -7469643527923509748L;
                                                                                                                                                                                                                                                                           break;
                                                                                                                                                                                                                                                                        case 2145955537:
                                                                                                                                                                                                                                                                           var52 = 7183L
                                                                                                                                                                                                                                                                              ^ -3391108460727855189L;
                                                                                                                                                                                                                                                                     }

                                                                                                                                                                                                                                                                     var51 = var52
                                                                                                                                                                                                                                                                        / (
                                                                                                                                                                                                                                                                           9629L
                                                                                                                                                                                                                                                                              ^ -1004719625170845782L
                                                                                                                                                                                                                                                                        );
                                                                                                                                                                                                                                                                  }
                                                                                                                                                                                                                                                               case 1396618580:
                                                                                                                                                                                                                                                                  var66 = (
                                                                                                                                                                                                                                                                        11156L
                                                                                                                                                                                                                                                                           ^ -6869593045085825354L
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                     / (
                                                                                                                                                                                                                                                                        24464L
                                                                                                                                                                                                                                                                           ^ 1480913041480096130L
                                                                                                                                                                                                                                                                     );
                                                                                                                                                                                                                                                            }
                                                                                                                                                                                                                                                         }
                                                                                                                                                                                                                                                      }

                                                                                                                                                                                                                                                      var10004 = 31537
                                                                                                                                                                                                                                                         ^ -1312104873;
                                                                                                                                                                                                                                                   }
                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                             }

                                                                                                                                                                                                                                             var10005 = 27816
                                                                                                                                                                                                                                                ^ -103284542;
                                                                                                                                                                                                                                          }
                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                    }

                                                                                                                                                                                                                                    var10005 = -1250754080
                                                                                                                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                                                                                                                          .length();
                                                                                                                                                                                                                                 }
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                           }

                                                                                                                                                                                                                           var10002 = 11067
                                                                                                                                                                                                                              ^ 1613224900;
                                                                                                                                                                                                                        }
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  case 130546454:
                                                                                                                                                                                                                     var65 = 31527L
                                                                                                                                                                                                                        ^ 168878094675973710L;
                                                                                                                                                                                                               }

                                                                                                                                                                                                               var64 = var65
                                                                                                                                                                                                                  / (
                                                                                                                                                                                                                     14130L
                                                                                                                                                                                                                        ^ -353587319963020276L
                                                                                                                                                                                                                  );
                                                                                                                                                                                                            }
                                                                                                                                                                                                      }

                                                                                                                                                                                                      var85 = var90
                                                                                                                                                                                                         / (
                                                                                                                                                                                                            -1690111627550111564L
                                                                                                                                                                                                               >>> "\u0000\u0000"
                                                                                                                                                                                                                  .length()
                                                                                                                                                                                                         );
                                                                                                                                                                                                   }
                                                                                                                                                                                                case 1972674496:
                                                                                                                                                                                                   var84 = (
                                                                                                                                                                                                         27606L
                                                                                                                                                                                                            ^ 7695013287549385754L
                                                                                                                                                                                                      )
                                                                                                                                                                                                      / (
                                                                                                                                                                                                         6959L
                                                                                                                                                                                                            ^ -3558365190353066511L
                                                                                                                                                                                                      );
                                                                                                                                                                                             }
                                                                                                                                                                                          }
                                                                                                                                                                                       }

                                                                                                                                                                                       var10005 = 26622
                                                                                                                                                                                          ^ -1897618060;
                                                                                                                                                                                    }
                                                                                                                                                                                 }
                                                                                                                                                                              case 350782222:
                                                                                                                                                                                 var46 = (
                                                                                                                                                                                       8796L
                                                                                                                                                                                          ^ 2733468650283814580L
                                                                                                                                                                                    )
                                                                                                                                                                                    / (
                                                                                                                                                                                       8627L
                                                                                                                                                                                          ^ 8909732695741483351L
                                                                                                                                                                                    );
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     case 468003624:
                                                                                                                                                                        var73 = 23057L
                                                                                                                                                                           ^ -3877299705783984315L;
                                                                                                                                                                  }

                                                                                                                                                                  var72 = var73
                                                                                                                                                                     / (
                                                                                                                                                                        19631L
                                                                                                                                                                           ^ -2511533280044510962L
                                                                                                                                                                     );
                                                                                                                                                               }
                                                                                                                                                            case 949452394:
                                                                                                                                                               var45 = 15191L
                                                                                                                                                                  ^ 5528886078731425501L;
                                                                                                                                                               break;
                                                                                                                                                            case 1938948398:
                                                                                                                                                               var45 = 309277583348787608L
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length();
                                                                                                                                                         }

                                                                                                                                                         var44 = var45
                                                                                                                                                            / (
                                                                                                                                                               15006L
                                                                                                                                                                  ^ -3802257261159247816L
                                                                                                                                                            );
                                                                                                                                                      }
                                                                                                                                                   case 405606158:
                                                                                                                                                      var27 = (
                                                                                                                                                            2150L
                                                                                                                                                               ^ 8048774529419987988L
                                                                                                                                                         )
                                                                                                                                                         / (
                                                                                                                                                            14251L
                                                                                                                                                               ^ 3865785878745284304L
                                                                                                                                                         );
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                          }

                                                                                                                                          var10002 = 22398
                                                                                                                                             ^ 708559065;
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                              }

                                                                                                                              var41 = var57
                                                                                                                                 / (
                                                                                                                                    32214L
                                                                                                                                       ^ -7624802466631170934L
                                                                                                                                 );
                                                                                                                           }
                                                                                                                        case 1963174264:
                                                                                                                           var40 = (
                                                                                                                                 10874L ^ 7137951410312763964L
                                                                                                                              )
                                                                                                                              / (32094L ^ -8719613635703331385L);
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               var10003 = 27012 ^ 2112689501;
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      var10004 = 17639 ^ 1899970114;
                                                                                                   }
                                                                                                }
                                                                                             }

                                                                                             var10005 = 26065 ^ -1153954528;
                                                                                          }
                                                                                       }
                                                                                    case 262227470:
                                                                                       var93 = 19400L ^ -3756274011216037578L;
                                                                                       break;
                                                                                    case 1528698082:
                                                                                       var93 = 9686L ^ 1946411483600024734L;
                                                                                 }

                                                                                 var92 = var93 / (29941L ^ -1147491558982349996L);
                                                                              }
                                                                           case 235554479:
                                                                              var10007 = 1844679277725340200L >>> "\u0000\u0000".length();
                                                                        }

                                                                        var10007 /= -6639200222538726056L >>> "\u0000\u0000".length();
                                                                     }
                                                                  }

                                                                  var10006 = -148504136 >>> "\u0000\u0000".length();
                                                               }
                                                            }
                                                         case -114873949:
                                                            var78 = (1969L ^ -2046334728669663016L) / (25898L ^ -8666080873515706524L);
                                                      }
                                                   }
                                                }

                                                var10005 = 25212 ^ -828230481;
                                             }
                                          }
                                       }

                                       var10004 = 27383 ^ -381910389;
                                    }
                                 }
                              }

                              var10003 = 30455 ^ -1487740389;
                           }
                        }
                     case 389056948:
                        var38 = 25181L ^ 8616548402153919884L;
                        break;
                     case 1241815301:
                        var38 = 13805L ^ -8383266891633289672L;
                  }

                  var37 = var38 / (18181L ^ 7919773172073563212L);
               }
            }

            var10002 = 31409 ^ -995989792;
         }
      }
   }

   static void show(String var0, String var1) {
      int var5 = 19730 ^ 1470667762 ^ 8227 ^ 1665534381 ^ 445788560 >>> "\u0000\u0000".length();
      var5 = 28019 ^ 1845476332 ^ var5;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -189294148:
            default:
               class_310 var2 = class_310.method_1551();
               var5 = 11073 ^ 1776591057 ^ var5;

               while (true) {
                  long var12;
                  int var10004 = (var12 = Ꮸ - (17353L ^ 1431818477186597016L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                  if (Ꮸ != (17353L ^ 1431818477186597016L)) {
                     if (var10004 == (5208 ^ 5209)) {
                        Runnable var10001 = () -> {
                           int var11x = 11609 ^ 1564978038 ^ 1486839096 >>> "\u0000\u0000".length() ^ 22079 ^ 111467099;
                           var11x = 31669 ^ 1426690994 ^ var11x;
                           if (var0 == null) {
                              var11x = 5825 ^ 1686662536 ^ var11x;

                              label299:
                              while (true) {
                                 long var56;
                                 int var10000x = (var56 = Ꮸ - (15018L ^ -2151892526233809460L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                                 if (Ꮸ != (15018L ^ -2151892526233809460L)) {
                                    if (var10000x == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       while (true) {
                                          long var57;
                                          int var10002x = (var57 = Ꮸ - (5614L ^ 1217655143466379254L)) == 0L ? 0 : (var57 < 0L ? -1 : 1);
                                          if (Ꮸ != (5614L ^ 1217655143466379254L)) {
                                             if (var10002x == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                var0 = dnycdimvug(ylurmvwarxqchla(), var11x);

                                                while (true) {
                                                   long var58;
                                                   var10002x = (var58 = Ꮸ - (18141L ^ -6926808962308644612L)) == 0L ? 0 : (var58 < 0L ? -1 : 1);
                                                   if (Ꮸ != (18141L ^ -6926808962308644612L)) {
                                                      if (var10002x == (28155 ^ 28154)) {
                                                         var11x = zaqizolfsooscpml(var11x, 31284 ^ 1142368130);
                                                         break label299;
                                                      }

                                                      var10002x = 16023 ^ -1690664393;
                                                   }
                                                }
                                             }

                                             var10002x = 6099 ^ 727411295;
                                          }
                                       }
                                    }

                                    var10000x = 18599 ^ -197819769;
                                 }
                              }
                           } else {
                              var11x = 1965041632 >>> "\u0000\u0000".length() ^ var11x;
                              var11x = -144917476 >>> "\u0000\u0000".length() ^ var11x;
                           }

                           while (true) {
                              long var59;
                              int var10001x = (var59 = Ꮸ - (12739L ^ -7906030165397133357L)) == 0L ? 0 : (var59 < 0L ? -1 : 1);
                              if (Ꮸ != (12739L ^ -7906030165397133357L)) {
                                 if (var10001x == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    class_5250 var4 = class_2561.method_43470(var0);
                                    var11x = 15899 ^ 1258384462 ^ var11x;
                                    if (var1 == null) {
                                       var11x = 27784 ^ 1556622821 ^ var11x;
                                       long var27 = Ꮸ;

                                       label259:
                                       while (true) {
                                          switch ((int)var27) {
                                             case -415999163:
                                                var27 = (25068L ^ -8702924834432528471L) / (4019L ^ -935404719493608866L);
                                                break;
                                             case -189294148:
                                             default:
                                                while (true) {
                                                   long var60;
                                                   int var46 = (var60 = Ꮸ - (13257L ^ -8390316391194714637L)) == 0L ? 0 : (var60 < 0L ? -1 : 1);
                                                   if (Ꮸ != (13257L ^ -8390316391194714637L)) {
                                                      if (var46 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                         var1 = dnycdimvug(mvywackfutyvkkk(), var11x);

                                                         while (true) {
                                                            long var61;
                                                            var46 = (var61 = Ꮸ - (8576700032957538208L >>> "\u0000\u0000".length())) == 0L
                                                               ? 0
                                                               : (var61 < 0L ? -1 : 1);
                                                            if (var46 != 0) {
                                                               if (var46 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                  var11x = zaqizolfsooscpml(var11x, 27663 ^ 2048162062);
                                                                  break label259;
                                                               }

                                                               var46 = 953 ^ -1717698136;
                                                            }
                                                         }
                                                      }

                                                      var46 = 7235 ^ 1184147670;
                                                   }
                                                }
                                          }
                                       }
                                    } else {
                                       var11x = 25331 ^ 1162890082 ^ var11x;
                                       var11x = 27704 ^ 1670123973 ^ var11x;
                                    }

                                    long var33 = Ꮸ;

                                    while (true) {
                                       long var34;
                                       switch ((int)var33) {
                                          case -189294148:
                                          default:
                                             String var28 = ConfigI18n.toast(var1);
                                             long var35 = Ꮸ;

                                             while (true) {
                                                long var42;
                                                switch ((int)var35) {
                                                   case -2081036140:
                                                      var42 = -3985027752961460068L >>> "\u0000\u0000".length();
                                                      break;
                                                   case -1785799659:
                                                      var42 = 5184L ^ -8040689219391604411L;
                                                      break;
                                                   case -356929443:
                                                      var42 = 5420L ^ -3894564694088649259L;
                                                      break;
                                                   case -189294148:
                                                   default:
                                                      class_5250 var5x = class_2561.method_43470(var28);
                                                      var11x = 19890 ^ 1171886869 ^ var11x;

                                                      while (true) {
                                                         long var62;
                                                         int var29 = (var62 = Ꮸ - (-857122749303477792L >>> "\u0000\u0000".length())) == 0L
                                                            ? 0
                                                            : (var62 < 0L ? -1 : 1);
                                                         if (var29 != 0) {
                                                            if (var29 == (3045 ^ -3046)) {
                                                               Object var3 = TOKEN;
                                                               long var36 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var36) {
                                                                     case -189294148:
                                                                     default:
                                                                        long var37 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var37) {
                                                                              case -189294148:
                                                                              default:
                                                                                 while (true) {
                                                                                    long var63;
                                                                                    int var10003 = (var63 = Ꮸ - (993L ^ 5421832203168649922L)) == 0L
                                                                                       ? 0
                                                                                       : (var63 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (993L ^ 5421832203168649922L)) {
                                                                                       if (var10003 == (25001 ^ -25002)) {
                                                                                          class_368 var6x = GuiScreenAdapter.getToastManager(var2.field_1705)
                                                                                             .method_1997(ConfigToast.class, var3);
                                                                                          var11x = 2696 ^ 915518931 ^ var11x;
                                                                                          if ((ConfigToast)var6x == null) {
                                                                                             var11x = 15786 ^ 1725562907 ^ var11x;
                                                                                             long var39 = Ꮸ;

                                                                                             while (true) {
                                                                                                long var40;
                                                                                                switch ((int)var39) {
                                                                                                   case -747433084:
                                                                                                      var40 = 16020L ^ 6372278523228760515L;
                                                                                                      break;
                                                                                                   case -189294148:
                                                                                                   default:
                                                                                                      long var41 = Ꮸ;

                                                                                                      while (true) {
                                                                                                         switch ((int)var41) {
                                                                                                            case -612920914:
                                                                                                               var41 = (10307L ^ -1160578070446751415L)
                                                                                                                  / (22516L ^ 1375334214423812214L);
                                                                                                               break;
                                                                                                            case -189294148:
                                                                                                            default:
                                                                                                               class_374 var7x = GuiScreenAdapter.getToastManager(
                                                                                                                  var2.field_1705
                                                                                                               );
                                                                                                               long var31 = Ꮸ;

                                                                                                               while (true) {
                                                                                                                  switch ((int)var31) {
                                                                                                                     case -189294148:
                                                                                                                     default:
                                                                                                                        ConfigToast var8x = new ConfigToast;
                                                                                                                        var10003 = -366394092
                                                                                                                           >>> "\u0000\u0000".length();
                                                                                                                        long var55 = Ꮸ;

                                                                                                                        while (true) {
                                                                                                                           switch ((int)var55) {
                                                                                                                              case -2054470924:
                                                                                                                                 var55 = (
                                                                                                                                       6786L
                                                                                                                                          ^ -4909624982664716440L
                                                                                                                                    )
                                                                                                                                    / (
                                                                                                                                       7922806127957211792L
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length()
                                                                                                                                    );
                                                                                                                                 break;
                                                                                                                              case -189294148:
                                                                                                                              default:
                                                                                                                                 var8x./* $VF: Unable to resugar constructor */<init>(
                                                                                                                                    var4, var5x, var10003
                                                                                                                                 );
                                                                                                                                 long var51 = Ꮸ;

                                                                                                                                 while (true) {
                                                                                                                                    switch ((int)var51) {
                                                                                                                                       case -189294148:
                                                                                                                                       default:
                                                                                                                                          var7x.method_1999(
                                                                                                                                             var8x
                                                                                                                                          );
                                                                                                                                          var11x = 28742
                                                                                                                                             ^ 1205928183
                                                                                                                                             ^ var11x;
                                                                                                                                          return;
                                                                                                                                       case 230502402:
                                                                                                                                          var51 = (
                                                                                                                                                10932L
                                                                                                                                                   ^ -7929727401657157836L
                                                                                                                                             )
                                                                                                                                             / (
                                                                                                                                                30730L
                                                                                                                                                   ^ -2951683092867405889L
                                                                                                                                             );
                                                                                                                                    }
                                                                                                                                 }
                                                                                                                           }
                                                                                                                        }
                                                                                                                     case 300488527:
                                                                                                                        var31 = (17648L ^ -6750929659207111231L)
                                                                                                                           / (32430L ^ -4509176216227706956L);
                                                                                                                  }
                                                                                                               }
                                                                                                         }
                                                                                                      }
                                                                                                   case 2067157374:
                                                                                                      var40 = 9431L ^ -8759735043045594522L;
                                                                                                }

                                                                                                var39 = var40 / (6496L ^ -7753517797300592666L);
                                                                                             }
                                                                                          }

                                                                                          var10001x = 2744 ^ 166090341;
                                                                                          long var50 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var50) {
                                                                                                case -189294148:
                                                                                                default:
                                                                                                   var11x = zaqizolfsooscpml(var11x, var10001x);

                                                                                                   while (true) {
                                                                                                      long var64;
                                                                                                      int var10004x = (
                                                                                                               var64 = Ꮸ - (18096L ^ -1969106554547634237L)
                                                                                                            )
                                                                                                            == 0L
                                                                                                         ? 0
                                                                                                         : (var64 < 0L ? -1 : 1);
                                                                                                      if (Ꮸ != (18096L ^ -1969106554547634237L)) {
                                                                                                         if (var10004x == (25012 ^ 25013)) {
                                                                                                            ((ConfigToast)var6x)
                                                                                                               .reset(var4, var5x, 11251 ^ 1324445274);
                                                                                                            var11x = 8813 ^ 1927497795 ^ var11x;
                                                                                                            return;
                                                                                                         }

                                                                                                         var10004x = 24946 ^ -452641612;
                                                                                                      }
                                                                                                   }
                                                                                                case 1508794229:
                                                                                                   var50 = (20618L ^ -6464855195556102288L)
                                                                                                      / (22003L ^ -1713624157759084693L);
                                                                                             }
                                                                                          }
                                                                                       }

                                                                                       var10003 = 15334 ^ -701821607;
                                                                                    }
                                                                                 }
                                                                              case 1703500784:
                                                                                 var37 = (15214L ^ -2848545988202061671L) / (8477L ^ 8423373018588983729L);
                                                                           }
                                                                        }
                                                                     case 1364161179:
                                                                        var36 = (29705L ^ -5686352770900156775L) / (24789L ^ 315239147543468252L);
                                                                  }
                                                               }
                                                            }

                                                            int var30 = 12622 ^ -2118143041;
                                                         }
                                                      }
                                                }

                                                var35 = var42 / (25741L ^ -2049433150222268812L);
                                             }
                                          case 451835575:
                                             var34 = 7634L ^ 8033098208678232159L;
                                             break;
                                          case 738436363:
                                             var34 = 14448L ^ -6173632013334438385L;
                                             break;
                                          case 1294873313:
                                             var34 = 16440L ^ 1686179754966134099L;
                                       }

                                       var33 = var34 / (6787L ^ 9052278227409420169L);
                                    }
                                 }

                                 var10001x = 11282 ^ 543396333;
                              }
                           }
                        };
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -1257725540:
                                 var10002 = 25208L ^ -3730714657725557833L;
                                 break;
                              case -645844336:
                                 var10002 = 21588L ^ -7379495749654556419L;
                                 break;
                              case -189294148:
                              default:
                                 var2.execute(var10001);
                                 var5 = 19922 ^ 1296680142 ^ var5;
                                 return;
                           }

                           var10002 /= 7957L ^ -4564190211122595844L;
                        }
                     }

                     var10004 = 3808 ^ -147025065;
                  }
               }
            case 966243929:
               var10000 = 12668L ^ 5225714676025749679L;
               break;
            case 1959258573:
               var10000 = 1058872857103008348L >>> "\u0000\u0000".length();
         }

         var10000 /= 13880L ^ 8841628904008949972L;
      }
   }

   public static String dnycdimvug(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -189294148:
            default:
               String var10000 = Integer.toString(var1);
               var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -669748958:
                        var10001 = 20766L ^ 5123611004787741120L;
                        break;
                     case -189294148:
                     default:
                        byte[] var2 = var10000.getBytes();
                        byte var6 = var0["".length() >>> "\u0000\u0000".length()];
                        byte var9 = var0["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var10 = var0[23151 ^ 23149];
                        byte var11 = var0[5650 ^ 5649];
                        byte var7 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()];
                        byte var12 = var0[23169 ^ 23172];
                        byte var13 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        byte var14 = var0[11663 ^ 11656];
                        int var3 = (var7 & 1020 >>> "\u0000\u0000".length()) << (32173 ^ 32181)
                           | (var12 & (32154 ^ 32101))
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | (var13 & (4111 ^ 4336)) << (16339 ^ 16347)
                           | var14 & 1020 >>> "\u0000\u0000".length();

                        while (true) {
                           long var37;
                           int var20 = (var37 = Ꮸ - (18300L ^ 8635869343686345101L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                           if (Ꮸ != (18300L ^ 8635869343686345101L)) {
                              if (var20 == (11881 ^ -11882)) {
                                 Charset var15 = StandardCharsets.UTF_16BE;

                                 while (true) {
                                    long var38;
                                    int var22 = (var38 = Ꮸ - (8949L ^ 1914848689686129891L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                    if (Ꮸ != (8949L ^ 1914848689686129891L)) {
                                       if (var22 == (7418 ^ 7419)) {
                                          var10000 = jboiejorex;
                                          int var10002 = var3
                                             + (
                                                (var6 & 1020 >>> "\u0000\u0000".length()) << (3556 ^ 3580)
                                                   | (var9 & 1020 >>> "\u0000\u0000".length()) << (28516 ^ 28532)
                                                   | (var10 & (3187 ^ 3212)) << (17580 ^ 17572)
                                                   | var11 & 1020 >>> "\u0000\u0000".length()
                                             );
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -189294148:
                                                default:
                                                   while (true) {
                                                      long var39;
                                                      var10002 = (var39 = Ꮸ - (11329L ^ 4406048279873563797L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                                      if (Ꮸ != (11329L ^ 4406048279873563797L)) {
                                                         if (var10002 == (8639 ^ -8640)) {
                                                            byte[] var4 = var10000.substring(var3, var10002).getBytes(var15);

                                                            for (int var5 = 1775 ^ 1775;
                                                               var5 < var4.length;
                                                               var5 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()
                                                            ) {
                                                               byte var16 = var4[var5];
                                                               int var19 = var5 % var2.length;
                                                               byte var18 = var2[var19];
                                                               int var17 = var16 ^ var18;
                                                               var4[var5] = (byte)var17;
                                                            }

                                                            while (true) {
                                                               long var40;
                                                               int var26 = (var40 = Ꮸ - (18585L ^ 4108053631657222971L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                                               if (Ꮸ != (18585L ^ 4108053631657222971L)) {
                                                                  if (var26 == (2111 ^ -2112)) {
                                                                     String var8 = new String;

                                                                     while (true) {
                                                                        long var41;
                                                                        var10002 = (var41 = Ꮸ - (18631L ^ 8196812285065559692L)) == 0L
                                                                           ? 0
                                                                           : (var41 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (18631L ^ 8196812285065559692L)) {
                                                                           if (var10002 == (29424 ^ -29425)) {
                                                                              while (true) {
                                                                                 long var42;
                                                                                 int var35 = (var42 = Ꮸ - (23928L ^ 7731293397393632610L)) == 0L
                                                                                    ? 0
                                                                                    : (var42 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (23928L ^ 7731293397393632610L)) {
                                                                                    if (var35 == (21751 ^ -21752)) {
                                                                                       var8./* $VF: Unable to resugar constructor */<init>(
                                                                                          var4, StandardCharsets.UTF_16BE
                                                                                       );
                                                                                       return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
                                                                                    }

                                                                                    int var36 = 6006 ^ 460866777;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10002 = 31194 ^ -1506300617;
                                                                        }
                                                                     }
                                                                  }

                                                                  int var27 = 151 ^ 1892247161;
                                                               }
                                                            }
                                                         }

                                                         var10002 = 19406 ^ -1029307127;
                                                      }
                                                   }
                                                case 171178397:
                                                   var10003 = (3922758014287701196L >>> "\u0000\u0000".length()) / (2304L ^ 1504278912498793080L);
                                             }
                                          }
                                       }

                                       int var23 = 11126 ^ -898807981;
                                    }
                                 }
                              }

                              int var21 = 16434 ^ -2032020522;
                           }
                        }
                     case 1320301317:
                        var10001 = 18556L ^ 6199982453662696173L;
                        break;
                     case 1893753963:
                        var10001 = 14570L ^ -4996505703813658940L;
                  }

                  var10001 /= 6708L ^ -2698724417363615008L;
               }
            case 1209571886:
               var10001 = 2364L ^ -6010696761159030581L;
               break;
            case 1821668170:
               var10001 = 6434L ^ -5763775125951863432L;
         }

         var10001 /= 12519L ^ 2013555386197667437L;
      }
   }

   public class_369 method_61988() {
      int var3 = 1019 ^ 502072610 ^ 3561 ^ 1191192659 ^ -907557752 >>> "\u0000\u0000".length();
      var3 = 16518 ^ 1269004303 ^ var3;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1006962244:
               var10001 = (1941L ^ 6537036374266200780L) / (29680L ^ 5779125456827158397L);
               break;
            case -189294148:
            default:
               return this.visibility;
         }
      }
   }

   private static byte[] jfkwqecnvfcbqzm() {
      return new byte[29332 ^ 29332];
   }

   static {
      int var10000 = 354 ^ 1395311224;
      int var10001 = 1622743792 >>> "\u0000\u0000".length();
      byte[] var8 = new byte[28802 ^ 28808];
      var8[30185 ^ 30189] = (byte)(21777 ^ -21805);
      var8[11499 ^ 11503] = (byte)(2979 ^ 2961);
      var8[5132 ^ 5135] = (byte)(14553 ^ 14570);
      var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(9973 ^ 9924);
      var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(14554 ^ 14574);
      var8[8205 ^ 8205] = (byte)(196 >>> "\u0000\u0000".length());
      var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(4356 ^ 4412);
      var8[22593 ^ 22595] = (byte)(224 >>> "\u0000\u0000".length());
      var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
      var8[29478 ^ 29472] = (byte)(11902 ^ 11850);
      var8[18635 ^ 18634] = (byte)(200 >>> "\u0000\u0000".length());

      while (true) {
         long var39;
         int var10003 = (var39 = Ꮸ - (7043L ^ -7145874963253070854L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
         if (Ꮸ != (7043L ^ -7145874963253070854L)) {
            if (var10003 == (20557 ^ 20556)) {
               int var6 = var10000 ^ var10001 ^ Integer.parseInt(new String(var8));

               while (true) {
                  long var40;
                  var10000 = (var40 = Ꮸ - (24035L ^ -2842732661161990188L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                  if (Ꮸ != (24035L ^ -2842732661161990188L)) {
                     if (var10000 == (10469 ^ 10468)) {
                        byte[] var12 = jfkwqecnvfcbqzm();
                        long var21 = Ꮸ;

                        while (true) {
                           long var22;
                           switch ((int)var21) {
                              case -1242924992:
                                 var22 = 10260L ^ -1803517787765951134L;
                                 break;
                              case -189294148:
                              default:
                                 while (true) {
                                    long var41;
                                    var10001 = (var41 = Ꮸ - (23710L ^ -3291319420552140365L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                                    if (Ꮸ != (23710L ^ -3291319420552140365L)) {
                                       if (var10001 == (15052 ^ 15053)) {
                                          CharBuffer var13 = ByteBuffer.wrap(var12).asCharBuffer();
                                          long var25 = Ꮸ;

                                          while (true) {
                                             long var26;
                                             switch ((int)var25) {
                                                case -189294148:
                                                default:
                                                   String var14 = var13.toString();
                                                   long var27 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var27) {
                                                         case -1455765244:
                                                            var27 = (7794L ^ 6292405877420211154L) / (13802L ^ 5823345576733147631L);
                                                            break;
                                                         case -189294148:
                                                         default:
                                                            jboiejorex = var14;

                                                            while (true) {
                                                               long var42;
                                                               var10000 = (var42 = Ꮸ - (29697L ^ -7953913451842668321L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                                               if (Ꮸ != (29697L ^ -7953913451842668321L)) {
                                                                  if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     Random var17 = new Random;

                                                                     while (true) {
                                                                        long var43;
                                                                        var10003 = (var43 = Ꮸ - (26843L ^ -7896153503273639918L)) == 0L
                                                                           ? 0
                                                                           : (var43 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (26843L ^ -7896153503273639918L)) {
                                                                           if (var10003 == (30084 ^ 30085)) {
                                                                              var17./* $VF: Unable to resugar constructor */<init>(
                                                                                 28248L ^ -8245338322236795856L
                                                                              );

                                                                              while (true) {
                                                                                 long var44;
                                                                                 var10001 = (var44 = Ꮸ - (18020L ^ -3474102506743302951L)) == 0L
                                                                                    ? 0
                                                                                    : (var44 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (18020L ^ -3474102506743302951L)) {
                                                                                    if (var10001 == (24651 ^ 24650)) {
                                                                                       int var3 = var17.nextInt();
                                                                                       var10000 = 25466 ^ -1115364363 ^ var3;
                                                                                       long var30 = Ꮸ;

                                                                                       while (true) {
                                                                                          long var31;
                                                                                          switch ((int)var30) {
                                                                                             case -1847352487:
                                                                                                var31 = 3845L ^ -8015762122445730609L;
                                                                                                break;
                                                                                             case -673606220:
                                                                                                var31 = 8084L ^ 7079282909673444656L;
                                                                                                break;
                                                                                             case -189294148:
                                                                                             default:
                                                                                                GDig4Xcz2A = var10000;
                                                                                                var6 = 4743 ^ 1432330872 ^ var6;

                                                                                                while (true) {
                                                                                                   long var45;
                                                                                                   var10000 = (var45 = Ꮸ - (989L ^ 6083172256147424851L)) == 0L
                                                                                                      ? 0
                                                                                                      : (var45 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (989L ^ 6083172256147424851L)) {
                                                                                                      if (var10000
                                                                                                         == (
                                                                                                            "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                  .length()
                                                                                                               ^ -128
                                                                                                         )) {
                                                                                                         Object var0 = new Object;

                                                                                                         while (true) {
                                                                                                            long var46;
                                                                                                            var10001 = (
                                                                                                                     var46 = Ꮸ
                                                                                                                        - (13219L ^ 2705733317075939026L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var46 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (13219L ^ 2705733317075939026L)) {
                                                                                                               if (var10001 == (24149 ^ 24148)) {
                                                                                                                  var0./* $VF: Unable to resugar constructor */<init>();

                                                                                                                  while (true) {
                                                                                                                     long var47;
                                                                                                                     var10001 = (
                                                                                                                              var47 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    1724428726621341504L
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length()
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var47 < 0L ? -1 : 1);
                                                                                                                     if (var10001 != 0) {
                                                                                                                        if (var10001
                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length()) {
                                                                                                                           TOKEN = var0;
                                                                                                                           return;
                                                                                                                        }

                                                                                                                        var10001 = 6461 ^ 1681887835;
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               var10001 = 11247 ^ -969539855;
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      var10000 = -981271556 >>> "\u0000\u0000".length();
                                                                                                   }
                                                                                                }
                                                                                             case 584257134:
                                                                                                var31 = 14916L ^ 2929537468259772352L;
                                                                                          }

                                                                                          var30 = var31 / (10120L ^ 8089744325539293079L);
                                                                                       }
                                                                                    }

                                                                                    var10001 = 29610 ^ -316685327;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10003 = 8849 ^ -724673369;
                                                                        }
                                                                     }
                                                                  }

                                                                  var10000 = 20067 ^ -1897555841;
                                                               }
                                                            }
                                                      }
                                                   }
                                                case 305055969:
                                                   var26 = 19891L ^ -3651232618107697450L;
                                                   break;
                                                case 787802513:
                                                   var26 = 24430L ^ -545111598591120756L;
                                             }

                                             var25 = var26 / (9733L ^ 7718763038977786702L);
                                          }
                                       }

                                       var10001 = 3174 ^ -1237464403;
                                    }
                                 }
                              case 60835204:
                                 var22 = 20393L ^ -2518820784495757836L;
                           }

                           var21 = var22 / (29973L ^ 7458082678204740313L);
                        }
                     }

                     var10000 = 5159 ^ -233785978;
                  }
               }
            }

            var10003 = 6892 ^ 1495169521;
         }
      }
   }

   public void method_1986(class_332 var1, class_327 var2, long var3) {
      int var11 = 16291 ^ 358322494 ^ 718425032 >>> "\u0000\u0000".length() ^ -907557752 >>> "\u0000\u0000".length();
      var11 = 27007 ^ 1248258725 ^ var11;

      while (true) {
         long var68;
         int var10004 = (var68 = Ꮸ - (28541L ^ 2330032397199264969L)) == 0L ? 0 : (var68 < 0L ? -1 : 1);
         if (Ꮸ != (28541L ^ 2330032397199264969L)) {
            if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               int var10003 = this.width;

               while (true) {
                  long var69;
                  int var10005 = (var69 = Ꮸ - (30690L ^ -8632507902691608012L)) == 0L ? 0 : (var69 < 0L ? -1 : 1);
                  if (Ꮸ != (30690L ^ -8632507902691608012L)) {
                     if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        var10005 = 604 ^ -12039402;
                        long var10006 = Ꮸ;

                        while (true) {
                           switch ((int)var10006) {
                              case -441889168:
                                 var10006 = -5018836734771041068L >>> "\u0000\u0000".length();
                                 break;
                              case -189294148:
                              default:
                                 var1.method_25294(12039 ^ 12039, "".length() >>> "\u0000\u0000".length(), var10003, this.height, var10005);
                                 var11 = 6404 ^ 974960893 ^ var11;

                                 while (true) {
                                    long var70;
                                    var10003 = (var70 = Ꮸ - (27988L ^ -2980871353919135236L)) == 0L ? 0 : (var70 < 0L ? -1 : 1);
                                    if (Ꮸ != (27988L ^ -2980871353919135236L)) {
                                       if (var10003 == (17677 ^ 17676)) {
                                          this.drawBorder(var1, 11159 ^ 1745926474);
                                          var11 = 7912 ^ 1272346517 ^ var11;
                                          var11 = 1309 ^ 2142551678 ^ var11;

                                          while (true) {
                                             long var71;
                                             var10003 = (var71 = Ꮸ - (5198781722205220464L >>> "\u0000\u0000".length())) == 0L ? 0 : (var71 < 0L ? -1 : 1);
                                             if (var10003 != 0) {
                                                if (var10003 == (7683 ^ 7682)) {
                                                   class_2561 var10002 = this.title;
                                                   var10003 = 15563 ^ 15552;
                                                   var10004 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                         .length()
                                                      >>> "\u0000\u0000".length();
                                                   var10005 = 4627 ^ -1639688;
                                                   var10006 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10006) {
                                                         case -2088944267:
                                                            var10006 = 14877L ^ 7910073810314128821L;
                                                            break;
                                                         case -1590752053:
                                                            var10006 = 10580L ^ 4576262047759567142L;
                                                            break;
                                                         case -189294148:
                                                         default:
                                                            var1.method_27535(var2, var10002, var10003, var10004, var10005);
                                                            var11 = 4362 ^ 1207428472 ^ var11;
                                                            int var5 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                  .length()
                                                               >>> "\u0000\u0000".length();
                                                            var11 = 20885 ^ 1804972713 ^ var11;
                                                            long var10001 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10001) {
                                                                  case -763999139:
                                                                     var10001 = (12290L ^ 7782400038312503319L) / (29335L ^ 1516363311491361516L);
                                                                     break;
                                                                  case -189294148:
                                                                  default:
                                                                     List var10000 = this.messageLines;

                                                                     while (true) {
                                                                        long var72;
                                                                        int var30 = (var72 = Ꮸ - (27090L ^ -3520848976787922841L)) == 0L
                                                                           ? 0
                                                                           : (var72 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (27090L ^ -3520848976787922841L)) {
                                                                           if (var30 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              if (var10000.isEmpty()) {
                                                                                 var11 = 10961 ^ 1820931287 ^ var11;
                                                                                 long var50 = Ꮸ;

                                                                                 while (true) {
                                                                                    long var51;
                                                                                    switch ((int)var50) {
                                                                                       case -2146568818:
                                                                                          var51 = 1781L ^ 1385592211630126152L;
                                                                                          break;
                                                                                       case -189294148:
                                                                                       default:
                                                                                          var10003 = 6320 ^ 6331;
                                                                                          var10004 = 4765 ^ 4746;
                                                                                          var10005 = 14687 ^ -3086195;
                                                                                          var10006 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var10006) {
                                                                                                case -1505538891:
                                                                                                   var10006 = 24606L ^ -3358093732294311967L;
                                                                                                   break;
                                                                                                case -189294148:
                                                                                                default:
                                                                                                   var1.method_27535(
                                                                                                      var2, this.message, var10003, var10004, var10005
                                                                                                   );
                                                                                                   var11 = 1960117216 >>> "\u0000\u0000".length() ^ var11;
                                                                                                   return;
                                                                                                case 567379534:
                                                                                                   var10006 = 25088L ^ 5638167493028487341L;
                                                                                                   break;
                                                                                                case 1013075677:
                                                                                                   var10006 = 20674L ^ 8091432010151507271L;
                                                                                             }

                                                                                             var10006 /= 12841L ^ 6573272498228582094L;
                                                                                          }
                                                                                       case 294317817:
                                                                                          var51 = 6265L ^ -272740241743992189L;
                                                                                          break;
                                                                                       case 1428603859:
                                                                                          var51 = 29375L ^ -3656805844377855832L;
                                                                                    }

                                                                                    var50 = var51 / (4952270070991774328L >>> "\u0000\u0000".length());
                                                                                 }
                                                                              }

                                                                              var11 = 3425 ^ 1213656254 ^ var11;

                                                                              while (true) {
                                                                                 long var73;
                                                                                 int var32 = (var73 = Ꮸ - (20283L ^ 7614352349276025709L)) == 0L
                                                                                    ? 0
                                                                                    : (var73 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (20283L ^ 7614352349276025709L)) {
                                                                                    if (var32 == (3754 ^ -3755)) {
                                                                                       var10001 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10001) {
                                                                                             case -1995332310:
                                                                                                var10001 = 5656255115479069712L >>> "\u0000\u0000".length();
                                                                                                break;
                                                                                             case -838278599:
                                                                                                var10001 = 7610L ^ 5604778923540036012L;
                                                                                                break;
                                                                                             case -189294148:
                                                                                             default:
                                                                                                Iterator var6 = this.messageLines.iterator();
                                                                                                var11 = 17433 ^ 1125359277 ^ var11;

                                                                                                label214:
                                                                                                while (true) {
                                                                                                   var10001 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      switch ((int)var10001) {
                                                                                                         case -1921936857:
                                                                                                            var10001 = 23183L ^ 3129669004275942691L;
                                                                                                            break;
                                                                                                         case -1795322206:
                                                                                                            var10001 = -912202195471265708L
                                                                                                               >>> "\u0000\u0000".length();
                                                                                                            break;
                                                                                                         case -189294148:
                                                                                                         default:
                                                                                                            boolean var7 = var6.hasNext();
                                                                                                            if (!var7) {
                                                                                                               label187:
                                                                                                               while (true) {
                                                                                                                  var10001 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var10001) {
                                                                                                                        case -189294148:
                                                                                                                        default:
                                                                                                                           switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                              var11
                                                                                                                           )) {
                                                                                                                              case 141025085:
                                                                                                                                 var11 = 6330
                                                                                                                                    ^ 1742903164
                                                                                                                                    ^ var11;
                                                                                                                              case 1355064743:
                                                                                                                                 return;
                                                                                                                              case 1291961634:
                                                                                                                                 continue label187;
                                                                                                                              case 1650855898:
                                                                                                                              default:
                                                                                                                                 while (true) {
                                                                                                                                    long var74;
                                                                                                                                    int var27 = (
                                                                                                                                             var74 = Ꮸ
                                                                                                                                                - (
                                                                                                                                                   17623L
                                                                                                                                                      ^ -4429908991334003929L
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                          == 0L
                                                                                                                                       ? 0
                                                                                                                                       : (var74 < 0L ? -1 : 1);
                                                                                                                                    if (Ꮸ
                                                                                                                                       != (
                                                                                                                                          17623L
                                                                                                                                             ^ -4429908991334003929L
                                                                                                                                       )) {
                                                                                                                                       if (var27
                                                                                                                                          == (14091 ^ 14090)) {
                                                                                                                                          IllegalAccessException var29 = new IllegalAccessException;

                                                                                                                                          while (true) {
                                                                                                                                             long var75;
                                                                                                                                             int var42 = (
                                                                                                                                                      var75 = Ꮸ
                                                                                                                                                         - (
                                                                                                                                                            15826L
                                                                                                                                                               ^ 1553997626945277718L
                                                                                                                                                         )
                                                                                                                                                   )
                                                                                                                                                   == 0L
                                                                                                                                                ? 0
                                                                                                                                                : (
                                                                                                                                                   var75 < 0L
                                                                                                                                                      ? -1
                                                                                                                                                      : 1
                                                                                                                                                );
                                                                                                                                             if (Ꮸ
                                                                                                                                                != (
                                                                                                                                                   15826L
                                                                                                                                                      ^ 1553997626945277718L
                                                                                                                                                )) {
                                                                                                                                                if (var42
                                                                                                                                                   == (
                                                                                                                                                      7953
                                                                                                                                                         ^ 7952
                                                                                                                                                   )) {
                                                                                                                                                   var29./* $VF: Unable to resugar constructor */<init>();
                                                                                                                                                   throw var29;
                                                                                                                                                }

                                                                                                                                                int var43 = 14091
                                                                                                                                                   ^ -37900923;
                                                                                                                                             }
                                                                                                                                          }
                                                                                                                                       }

                                                                                                                                       int var28 = 14757
                                                                                                                                          ^ 358910169;
                                                                                                                                    }
                                                                                                                                 }
                                                                                                                           }
                                                                                                                        case 707379271:
                                                                                                                           var10001 = (
                                                                                                                                 -6095356426769362652L
                                                                                                                                    >>> "\u0000\u0000".length()
                                                                                                                              )
                                                                                                                              / (18749L ^ 6961918676796640278L);
                                                                                                                     }
                                                                                                                  }
                                                                                                               }
                                                                                                            }

                                                                                                            var11 = 4251 ^ 1450787367 ^ var11;

                                                                                                            while (true) {
                                                                                                               long var76;
                                                                                                               int var37 = (
                                                                                                                        var76 = Ꮸ
                                                                                                                           - (2646L ^ 2217639488162730306L)
                                                                                                                     )
                                                                                                                     == 0L
                                                                                                                  ? 0
                                                                                                                  : (var76 < 0L ? -1 : 1);
                                                                                                               if (Ꮸ != (2646L ^ 2217639488162730306L)) {
                                                                                                                  if (var37 == (7986 ^ 7987)) {
                                                                                                                     Object var8 = var6.next();
                                                                                                                     var11 = 29929 ^ 1297235757 ^ var11;
                                                                                                                     class_5481 var41 = (class_5481)var8;
                                                                                                                     var10003 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                           .length()
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                                     var10005 = 5656 ^ -5657;
                                                                                                                     var10006 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        switch ((int)var10006) {
                                                                                                                           case -494906054:
                                                                                                                              var10006 = 87L
                                                                                                                                 ^ -3265866964477566294L;
                                                                                                                              break;
                                                                                                                           case -189294148:
                                                                                                                           default:
                                                                                                                              var1.method_35720(
                                                                                                                                 var2,
                                                                                                                                 var41,
                                                                                                                                 var10003,
                                                                                                                                 var5,
                                                                                                                                 var10005
                                                                                                                              );
                                                                                                                              var11 = -608877180
                                                                                                                                    >>> "\u0000\u0000".length()
                                                                                                                                 ^ var11;
                                                                                                                              var5 += 9283 ^ 9289;
                                                                                                                              var11 = 584 ^ 1743064686 ^ var11;
                                                                                                                              var11 = 25362
                                                                                                                                 ^ 1243817773
                                                                                                                                 ^ var11;
                                                                                                                              continue label214;
                                                                                                                           case 1022945298:
                                                                                                                              var10006 = 2639364788842990636L
                                                                                                                                 >>> "\u0000\u0000".length();
                                                                                                                              break;
                                                                                                                           case 1363591855:
                                                                                                                              var10006 = 27044L
                                                                                                                                 ^ -54249846896375553L;
                                                                                                                        }

                                                                                                                        var10006 /= 3344L ^ 457526460337844066L;
                                                                                                                     }
                                                                                                                  }

                                                                                                                  int var38 = 12498 ^ 1845598051;
                                                                                                               }
                                                                                                            }
                                                                                                         case -177967696:
                                                                                                            var10001 = 29808L ^ -645104617452240027L;
                                                                                                      }

                                                                                                      var10001 /= 15310L ^ -9053946922644368491L;
                                                                                                   }
                                                                                                }
                                                                                          }

                                                                                          var10001 /= -5368629441924052224L >>> "\u0000\u0000".length();
                                                                                       }
                                                                                    }

                                                                                    int var33 = 3387 ^ -544999850;
                                                                                 }
                                                                              }
                                                                           }

                                                                           int var31 = 22453 ^ 1323168340;
                                                                        }
                                                                     }
                                                               }
                                                            }
                                                      }

                                                      var10006 /= 6979L ^ -4206646524290504362L;
                                                   }
                                                }

                                                var10003 = 32571 ^ 898362599;
                                             }
                                          }
                                       }

                                       var10003 = 27184 ^ -1869373550;
                                    }
                                 }
                              case 1098310820:
                                 var10006 = -2208715405592490904L >>> "\u0000\u0000".length();
                                 break;
                              case 1657490673:
                                 var10006 = 3437L ^ 6910938377455149127L;
                           }

                           var10006 /= 196L ^ -4832392268103705966L;
                        }
                     }

                     var10005 = 2207 ^ 1215059740;
                  }
               }
            }

            var10004 = 19259 ^ -980514288;
         }
      }
   }

   private static int zaqizolfsooscpml(int var0, int var1) {
      return var1 ^ var0;
   }
}
