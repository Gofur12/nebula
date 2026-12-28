package com.soundify.ui.widget.slider;

import com.soundify.security.NetworkUtils;
import com.soundify.ui.config.ConfigI18n;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;
import java.util.function.DoubleConsumer;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5250;

public final class ConfigDecimalSlider extends AbstractConfigSlider {
   private static byte[] sbeyvbhdca;
   private final float max;
   private final DoubleConsumer onChange;
   private final boolean showValue;
   private int stepValue;
   private final float min;
   public static long Ꮸ;
   private final String valueSuffix;
   private final String label;
   private transient int rqFxOEJlh5;
   private final float step;
   private final boolean showGrid;
   private static int DxvF3Nr9mr;

   public void setValue(float var1, int var2) {
      int var5 = 21248 ^ 920266932 ^ 12977 ^ 1168787697 ^ 29278 ^ 1915425691 ^ var2;
      var5 = 634 ^ 1314051065 ^ var5;
      int var10003 = 3093 ^ 518748562;
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -1433251043:
            default:
               while (true) {
                  long var10;
                  var10003 = (var10 = Ꮸ - (4539702110732449968L >>> "\u0000\u0000".length())) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (var10003 != 0) {
                     if (var10003 == (11964 ^ 11965)) {
                        this.setStepValue(this.stepFor(var1, var10003), -215428668 >>> "\u0000\u0000".length());
                        var5 = -1737893104 >>> "\u0000\u0000".length() ^ var5;
                        return;
                     }

                     var10003 = 23511 ^ -543701802;
                  }
               }
            case 792883959:
               var10004 = (30763L ^ -6447691449034532498L) / (16091L ^ -3808822279345883768L);
         }
      }
   }

   private static byte[] emvmriluonaxphd() {
      return new byte["".length() >>> "\u0000\u0000".length()];
   }

   private float progress(int var1) {
      int var5 = 29211 ^ 1811607025 ^ 9007 ^ 1549971982 ^ 30302 ^ 1915426715 ^ var1;
      var5 = 8609 ^ 837157447 ^ var5;

      while (true) {
         long var19;
         int var10002 = (var19 = Ꮸ - (10636L ^ -5201955810295615010L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
         if (Ꮸ != (10636L ^ -5201955810295615010L)) {
            if (var10002 == (6563 ^ 6562)) {
               int var2 = this.maxStep(18252 ^ 506648858);
               var5 = 22667 ^ 745567544 ^ var5;
               if (var2 == 0) {
                  var5 = -1329380124 >>> "\u0000\u0000".length() ^ var5;
                  float var21 = 0.0F;
                  var5 = -37141408 >>> "\u0000\u0000".length() ^ var5;
                  return var21;
               }

               label85:
               while (true) {
                  long var10001 = Ꮸ;

                  while (true) {
                     switch ((int)var10001) {
                        case -1629222599:
                           var10001 = 2529L ^ -7460143928321835563L;
                           break;
                        case -1433251043:
                        default:
                           switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                              case 140853491:
                                 var5 ^= 13554 ^ 2147057438;
                              case 88701313:
                                 while (true) {
                                    long var20;
                                    int var14 = (var20 = Ꮸ - (14615L ^ -2118037698357971299L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                    if (Ꮸ != (14615L ^ -2118037698357971299L)) {
                                       if (var14 == (17419 ^ 17418)) {
                                          float var3 = (float)this.stepValue / var2;
                                          var5 = 29881 ^ 1824243572 ^ var5;
                                          return var3;
                                       }

                                       int var15 = -1675737864 >>> "\u0000\u0000".length();
                                    }
                                 }
                              case 1456183147:
                              default:
                                 long var10000 = Ꮸ;

                                 while (true) {
                                    var10000 = switch ((int)var10000) {
                                       default -> {
                                          IllegalAccessException var12 = new IllegalAccessException;
                                          long var17 = Ꮸ;

                                          while (true) {
                                             var17 = switch ((int)var17) {
                                                case -1972398174 -> 23651L ^ -4461943081708011062L;
                                                default -> {
                                                   var12./* $VF: Unable to resugar constructor */<init>();
                                                   throw var12;
                                                }
                                                case 1035432668 -> 18505L ^ -4519167051863643794L;
                                                case 1417258797 -> 884L ^ 7023530351101551708L;
                                             } / (31244L ^ -5306138871560107201L);
                                          }
                                       }
                                       case -86466337 -> 7428L ^ 6313306511017531448L;
                                       case 1655162968 -> 16398L ^ -6717292307440390032L;
                                       case 2138114391 -> 16558L ^ -2582713878010525501L;
                                    } / (5848L ^ 6876143448420890977L);
                                 }
                              case 1882835014:
                                 continue label85;
                           }
                        case -1126347639:
                           var10001 = -6807472281672914392L >>> "\u0000\u0000".length();
                     }

                     var10001 /= 6654L ^ 7276107534164497028L;
                  }
               }
            }

            var10002 = 13852 ^ 1775128386;
         }
      }
   }

   private String valueLabel(int var1) {
      int var13 = 12989 ^ 1837603392 ^ 8232 ^ 440011993 ^ 2844 ^ 1915448025 ^ var1;
      var13 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ 1425508317
         ^ var13;
      int var2 = 22217 ^ 22217;
      var13 = 27238 ^ 1293111783 ^ var13;

      while (true) {
         long var49;
         int var10001 = (var49 = Ꮸ - (14868L ^ 5687144147934363353L)) == 0L ? 0 : (var49 < 0L ? -1 : 1);
         if (Ꮸ != (14868L ^ 5687144147934363353L)) {
            if (var10001 == (20146 ^ -20147)) {
               float var3 = this.step;
               var13 = -926988852 >>> "\u0000\u0000".length() ^ var13;

               label238:
               while (true) {
                  if (var2
                     < "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                     var13 = 27436 ^ 419205099 ^ var13;

                     while (true) {
                        long var50;
                        var10001 = (var50 = Ꮸ - (18303L ^ -4343841699072415999L)) == 0L ? 0 : (var50 < 0L ? -1 : 1);
                        if (Ꮸ != (18303L ^ -4343841699072415999L)) {
                           if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                              int var8 = Math.round(var3);
                              float var4 = var3 - var8;
                              long var32 = Ꮸ;

                              while (true) {
                                 long var33;
                                 switch ((int)var32) {
                                    case -2121257820:
                                       var33 = 23613L ^ 5726559847970104657L;
                                       break;
                                    case -1433251043:
                                    default:
                                       float var5 = Math.abs(var4);
                                       if (var5 > 1.0E-4F) {
                                          var13 = 25136 ^ 1824038615 ^ var13;
                                          float var6 = var3 * 10.0F;
                                          var3 = var6;
                                          var13 = 5973 ^ 1566331182 ^ var13;
                                          var2 += 16646 ^ 16647;
                                          var13 = 32175 ^ 689447924 ^ var13;
                                          continue label238;
                                       }

                                       while (true) {
                                          long var51;
                                          int var39 = (var51 = Ꮸ - (9534L ^ -8709128371807830181L)) == 0L ? 0 : (var51 < 0L ? -1 : 1);
                                          if (Ꮸ != (9534L ^ -8709128371807830181L)) {
                                             if (var39 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                var13 = zpnuwbnbaebqacjh(var13, 14516 ^ 782821265);
                                                break label238;
                                             }

                                             var39 = 685524876 >>> "\u0000\u0000".length();
                                          }
                                       }
                                    case 817302592:
                                       var33 = 21633L ^ 3800110529037483065L;
                                 }

                                 var32 = var33 / (30309L ^ 2194825535750975022L);
                              }
                           }

                           var10001 = 6763 ^ -1340467749;
                        }
                     }
                  }

                  while (true) {
                     long var52;
                     var10001 = (var52 = Ꮸ - (26933L ^ 8556780057876509695L)) == 0L ? 0 : (var52 < 0L ? -1 : 1);
                     if (Ꮸ != (26933L ^ 8556780057876509695L)) {
                        if (var10001 == (10986 ^ -10987)) {
                           switch (ewghpsnuxtikprom.intfxjihstfbuyra(var13)) {
                              case 118928834:
                                 var13 = -649007224 >>> "\u0000\u0000".length() ^ var13;
                              case 1184077277:
                                 break label238;
                              case 1777100565:
                              default:
                                 long var10000 = Ꮸ;

                                 while (true) {
                                    var10000 = switch ((int)var10000) {
                                       case -1677077050 -> 27772L ^ 8729911145938078773L;
                                       default -> {
                                          IOException var23 = new IOException;
                                          long var10002 = Ꮸ;

                                          while (true) {
                                             var10002 = switch ((int)var10002) {
                                                default -> {
                                                   var23./* $VF: Unable to resugar constructor */<init>();
                                                   throw var23;
                                                }
                                                case -223402007 -> -8463655921188597736L >>> "\u0000\u0000".length();
                                                case 6207014 -> 5485L ^ 4843450124033582287L;
                                                case 1333906931 -> 22412L ^ -1099454971718825348L;
                                             } / (15802L ^ 6151053729295857567L);
                                          }
                                       }
                                       case -291239268 -> -8096978335768151548L >>> "\u0000\u0000".length();
                                       case 541064688 -> 16758L ^ -4961565607927006187L;
                                    } / (27638L ^ -6139329821752833376L);
                                 }
                              case 2143559483:
                           }
                        } else {
                           var10001 = 25158 ^ 1643012481;
                        }
                     }
                  }
               }

               long var24 = Ꮸ;

               while (true) {
                  switch ((int)var24) {
                     case -2127037153:
                        var24 = 20292L ^ -5443343214744878108L;
                        break;
                     case -1433251043:
                     default:
                        Locale var7 = Locale.ROOT;
                        int var26 = 10323 ^ 10322;
                        long var41 = Ꮸ;

                        while (true) {
                           switch ((int)var41) {
                              case -1433251043:
                              default:
                                 while (true) {
                                    long var53;
                                    var10001 = (var53 = Ꮸ - (9940L ^ 9143327884303539222L)) == 0L ? 0 : (var53 < 0L ? -1 : 1);
                                    if (Ꮸ != (9940L ^ 9143327884303539222L)) {
                                       if (var10001 == (27656 ^ -27657)) {
                                          String var9 = "%." + Math.max(var26, var2) + "f";
                                          Object[] var11 = new Object[9839 ^ 9838];

                                          while (true) {
                                             long var54;
                                             int var10004 = (var54 = Ꮸ - (30752L ^ 1247085442037292634L)) == 0L ? 0 : (var54 < 0L ? -1 : 1);
                                             if (Ꮸ != (30752L ^ 1247085442037292634L)) {
                                                if (var10004 == (29248 ^ 29249)) {
                                                   while (true) {
                                                      long var55;
                                                      int var10003 = (var55 = Ꮸ - (3278215818215266520L >>> "\u0000\u0000".length())) == 0L
                                                         ? 0
                                                         : (var55 < 0L ? -1 : 1);
                                                      if (var10003 != 0) {
                                                         if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            var11[16082 ^ 16082] = this.value(3602 ^ 1439597446);

                                                            while (true) {
                                                               long var56;
                                                               var10001 = (var56 = Ꮸ - (20130L ^ 5106967097263112798L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                                                               if (Ꮸ != (20130L ^ 5106967097263112798L)) {
                                                                  if (var10001 == (31627 ^ -31628)) {
                                                                     String var10 = this.valueSuffix;

                                                                     while (true) {
                                                                        long var57;
                                                                        var10003 = (var57 = Ꮸ - (-5071503896111108812L >>> "\u0000\u0000".length())) == 0L
                                                                           ? 0
                                                                           : (var57 < 0L ? -1 : 1);
                                                                        if (var10003 != 0) {
                                                                           if (var10003 == (9349 ^ 9348)) {
                                                                              while (true) {
                                                                                 long var58;
                                                                                 int var43 = (var58 = Ꮸ - (-8083065706921056912L >>> "\u0000\u0000".length()))
                                                                                       == 0L
                                                                                    ? 0
                                                                                    : (var58 < 0L ? -1 : 1);
                                                                                 if (var43 != 0) {
                                                                                    if (var43
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       return String.format(var7, var9, var11) + var10;
                                                                                    }

                                                                                    int var44 = 18503 ^ -1081372099;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10003 = 21259 ^ -1011528700;
                                                                        }
                                                                     }
                                                                  }

                                                                  var10001 = 23661 ^ 439674715;
                                                               }
                                                            }
                                                         }

                                                         var10003 = 5890 ^ -1048835881;
                                                      }
                                                   }
                                                }

                                                var10004 = 31130 ^ -732862155;
                                             }
                                          }
                                       }

                                       var10001 = 11723 ^ -1417934415;
                                    }
                                 }
                              case 407085996:
                                 var41 = 14892L ^ -7116199489993668532L;
                                 break;
                              case 482090733:
                                 var41 = 174L ^ -1116433410225810104L;
                                 break;
                              case 683066482:
                                 var41 = 25851L ^ 5239687251179851776L;
                           }

                           var41 /= 14059L ^ -9221451691847237712L;
                        }
                     case 1084847969:
                        var24 = 3170L ^ 4525155795478540787L;
                        break;
                     case 2016790763:
                        var24 = 29018L ^ -916054635516192459L;
                  }

                  var24 /= 28443L ^ -8334105667529934165L;
               }
            }

            var10001 = 2096498304 >>> "\u0000\u0000".length();
         }
      }
   }

   private int stepFor(float var1, int var2) {
      int var5 = 1226 ^ 2037513685 ^ 10440 ^ 1277050796 ^ 2146 ^ 1915447719 ^ var2;
      var5 = 181378376 >>> "\u0000\u0000".length() ^ var5;

      while (true) {
         long var27;
         int var10001 = (var27 = Ꮸ - (32095L ^ -3889115701406205252L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
         if (Ꮸ != (32095L ^ -3889115701406205252L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               float var10000 = this.min;

               while (true) {
                  long var28;
                  int var10002 = (var28 = Ꮸ - (13191L ^ -9208702456079083098L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                  if (Ꮸ != (13191L ^ -9208702456079083098L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var29;
                           int var10003 = (var29 = Ꮸ - (16428L ^ -4142955233845239060L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                           if (Ꮸ != (16428L ^ -4142955233845239060L)) {
                              if (var10003 == (9273 ^ 9272)) {
                                 while (true) {
                                    long var30;
                                    var10002 = (var30 = Ꮸ - (26780L ^ 1149602494042421337L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                                    if (Ꮸ != (26780L ^ 1149602494042421337L)) {
                                       if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          float var3 = Math.max(var10000, Math.min(this.max, var1));
                                          var5 = 23021 ^ 1824722444 ^ var5;
                                          int var8 = 18152 ^ 18152;
                                          var10002 = 27210 ^ 506655772;
                                          long var19 = Ꮸ;

                                          while (true) {
                                             switch ((int)var19) {
                                                case -1433251043:
                                                default:
                                                   while (true) {
                                                      long var31;
                                                      int var10004 = (var31 = Ꮸ - (17965L ^ -422710180544917785L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                                                      if (Ꮸ != (17965L ^ -422710180544917785L)) {
                                                         if (var10004 == (13013 ^ 13012)) {
                                                            while (true) {
                                                               long var32;
                                                               var10004 = (var32 = Ꮸ - (21056L ^ 8566445446982005999L)) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                                                               if (Ꮸ != (21056L ^ 8566445446982005999L)) {
                                                                  if (var10004 == (10767 ^ -10768)) {
                                                                     float var16 = (var3 - this.min) / this.step;
                                                                     long var20 = Ꮸ;

                                                                     while (true) {
                                                                        long var21;
                                                                        switch ((int)var20) {
                                                                           case -1433251043:
                                                                           default:
                                                                              while (true) {
                                                                                 long var33;
                                                                                 var10003 = (var33 = Ꮸ - (17917L ^ -7490101175791541636L)) == 0L
                                                                                    ? 0
                                                                                    : (var33 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (17917L ^ -7490101175791541636L)) {
                                                                                    if (var10003
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       var10001 = Math.min(this.maxStep(var10002), Math.round(var16));
                                                                                       long var17 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var17) {
                                                                                             case -1433251043:
                                                                                             default:
                                                                                                return Math.max(var8, var10001);
                                                                                             case -1343195098:
                                                                                                var17 = (27998L ^ -1725381401545189802L)
                                                                                                   / (3544L ^ 6810055445549207141L);
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10003 = 11973 ^ 660245785;
                                                                                 }
                                                                              }
                                                                           case -1000773745:
                                                                              var21 = 25625L ^ -4603003678347975911L;
                                                                              break;
                                                                           case 927872186:
                                                                              var21 = 8443L ^ 4664786194368488933L;
                                                                              break;
                                                                           case 1514260964:
                                                                              var21 = 26894L ^ -6839322434261631752L;
                                                                        }

                                                                        var20 = var21 / (31458L ^ -8970594346074685230L);
                                                                     }
                                                                  }

                                                                  var10004 = 3497 ^ -942062749;
                                                               }
                                                            }
                                                         }

                                                         var10004 = 16227 ^ -109410567;
                                                      }
                                                   }
                                                case -1136120519:
                                                   var19 = (14938L ^ 7481525009071761661L) / (16254L ^ 762761802889837886L);
                                             }
                                          }
                                       }

                                       var10002 = 29920 ^ -1478478639;
                                    }
                                 }
                              }

                              var10003 = 18601 ^ 1619544058;
                           }
                        }
                     }

                     var10002 = 28290 ^ -1871527422;
                  }
               }
            }

            var10001 = 5550 ^ 754126374;
         }
      }
   }

   @Override
   protected void updateFromMouse(double var1) {
      int var5 = 6208 ^ 1761671545 ^ 20619 ^ 1089388435 ^ 9118 ^ 1915437659;
      var5 = 6893 ^ 1175132724 ^ var5;

      while (true) {
         long var13;
         int var10004 = (var13 = Ꮸ - (31790L ^ -1404253677471713688L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
         if (Ꮸ != (31790L ^ -1404253677471713688L)) {
            if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var14;
                  var10004 = (var14 = Ꮸ - (3235L ^ -6469446444848191909L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                  if (Ꮸ != (3235L ^ -6469446444848191909L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var15;
                           int var10002 = (var15 = Ꮸ - (28359L ^ -8836671348467878483L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                           if (Ꮸ != (28359L ^ -8836671348467878483L)) {
                              if (var10002 == (30866 ^ 30867)) {
                                 while (true) {
                                    long var16;
                                    int var10003 = (var16 = Ꮸ - (5814340814257459528L >>> "\u0000\u0000".length())) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                    if (var10003 != 0) {
                                       if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          this.setStepValue(
                                             (int)Math.round(this.mouseProgress(var1, -722920812 >>> "\u0000\u0000".length()) * this.maxStep(24907 ^ 506658589)),
                                             -215428668 >>> "\u0000\u0000".length()
                                          );
                                          var5 = 13050 ^ 764599385 ^ var5;
                                          return;
                                       }

                                       var10003 = 4378 ^ -1004779012;
                                    }
                                 }
                              }

                              var10002 = 23033 ^ 1707128007;
                           }
                        }
                     }

                     var10004 = 20082 ^ 477451152;
                  }
               }
            }

            var10004 = 19594 ^ 1516745765;
         }
      }
   }

   private int maxStep(int var1) {
      int var4 = 7885 ^ 1484592663 ^ -251896784 >>> "\u0000\u0000".length() ^ 1025 ^ 1915446724 ^ var1;
      var4 = 22054 ^ 1694880299 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1433251043:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1726620673:
                        var10002 = 7742L ^ 4665088513231921388L;
                        break;
                     case -1433251043:
                     default:
                        float var10000 = this.max - this.min;
                        var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -1433251043:
                              default:
                                 var10000 /= this.step;
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1620189616:
                                          var10001 = 7705L ^ 4160711706052155783L;
                                          break;
                                       case -1603633601:
                                          var10001 = 23580L ^ 5683646034996413673L;
                                          break;
                                       case -1433251043:
                                       default:
                                          return Math.round(var10000);
                                    }

                                    var10001 /= 10762L ^ -4055004265170585261L;
                                 }
                              case -1202778067:
                                 var10002 = 20819L ^ 6843129134862514497L;
                                 break;
                              case 567489088:
                                 var10002 = 10158L ^ -1888954364435555995L;
                                 break;
                              case 1417228775:
                                 var10002 = 946L ^ 9129283957041500837L;
                           }

                           var10002 /= -3670602571254873888L >>> "\u0000\u0000".length();
                        }
                     case 1901351098:
                        var10002 = 23590L ^ -2059257172741434240L;
                  }

                  var10002 /= 18225L ^ 4769212783058435456L;
               }
            case -572811576:
               var10001 = 6938L ^ -8614320177347852174L;
               break;
            case 1932852237:
               var10001 = 20859L ^ -2984844073304831383L;
         }

         var10001 /= 18317L ^ -7608177547493100143L;
      }
   }

   public ConfigDecimalSlider(
      int var1,
      int var2,
      int var3,
      int var4,
      String var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      boolean var12,
      boolean var13,
      DoubleConsumer var14,
      int var15
   ) {
      int var18 = 29487 ^ 1385311462 ^ -904827652 >>> "\u0000\u0000".length();
      byte[] var20 = new byte["".length() >>> "\u0000\u0000".length()];
      String var10014 = new String(var20);
      int var10016 = 10348 ^ 1492402690;
      long var10017 = Ꮸ;

      while (true) {
         switch ((int)var10017) {
            case -1433251043:
            default:
               this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var10014, var14, var10016);

               label140:
               while (true) {
                  long var10001 = Ꮸ;

                  while (true) {
                     switch ((int)var10001) {
                        case -1433251043:
                        default:
                           label157: {
                              switch (ewghpsnuxtikprom.intfxjihstfbuyra(var18)) {
                                 case 170576266:
                                    var18 = 4848 ^ 1655277840 ^ var18;
                                 case 1135274320:
                                    int var10000 = 7498 ^ 1028638496;
                                    int var29 = 25558 ^ 719526701;
                                    var20 = new byte[32034 ^ 32043];
                                    var20[10361 ^ 10362] = (byte)(10498 ^ -10505);
                                    var20[11999 ^ 11996] = (byte)(23704 ^ 23723);
                                    var20[15955 ^ 15963] = (byte)(204 >>> "\u0000\u0000".length());
                                    var20["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                          .length()
                                       >>> "\u0000\u0000".length()] = (byte)(1085 ^ 1028);
                                    var20[13940 ^ 13938] = (byte)(204 >>> "\u0000\u0000".length());
                                    var20["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                       >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
                                    var20[23275 ^ 23273] = (byte)(200 >>> "\u0000\u0000".length());
                                    var20["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
                                    var20["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                          .length()
                                       >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
                                    var20[18346 ^ 18346] = (byte)(220 >>> "\u0000\u0000".length());

                                    label135:
                                    while (true) {
                                       long var40;
                                       int var10003 = (var40 = Ꮸ - (9542L ^ 2953507096694674206L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                       if (Ꮸ != (9542L ^ 2953507096694674206L)) {
                                          if (var10003 == (27949 ^ 27948)) {
                                             var18 = var10000 ^ var29 ^ Integer.parseInt(new String(var20)) ^ var15;

                                             while (true) {
                                                long var41;
                                                int var10002 = (var41 = Ꮸ - (7304802030851852268L >>> "\u0000\u0000".length())) == 0L
                                                   ? 0
                                                   : (var41 < 0L ? -1 : 1);
                                                if (var10002 != 0) {
                                                   if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                      int var30 = 7129 ^ 2112642505 ^ DxvF3Nr9mr;
                                                      long var34 = Ꮸ;

                                                      while (true) {
                                                         long var35;
                                                         switch ((int)var34) {
                                                            case -1670012716:
                                                               var35 = 7563L ^ 7207345859059811019L;
                                                               break;
                                                            case -1433251043:
                                                            default:
                                                               this.rqFxOEJlh5 = var30;

                                                               while (true) {
                                                                  long var42;
                                                                  int var31 = (var42 = Ꮸ - (30697L ^ -3108781008058000847L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (30697L ^ -3108781008058000847L)) {
                                                                     if (var31 == (11589 ^ 11588)) {
                                                                        switch (ewghpsnuxtikprom.intfxjihstfbuyra(var18)) {
                                                                           case 43231131:
                                                                              var18 ^= 1641188812 >>> "\u0000\u0000".length();
                                                                           case 782988147:
                                                                              break label157;
                                                                           case 820488746:
                                                                              break;
                                                                           case 1761282467:
                                                                           default:
                                                                              break label135;
                                                                        }
                                                                     } else {
                                                                        int var32 = 22948 ^ -999549420;
                                                                     }
                                                                  }
                                                               }
                                                            case -157143677:
                                                               var35 = 1785L ^ 6759938816787244442L;
                                                         }

                                                         var34 = var35 / (13959L ^ -8072019328854437293L);
                                                      }
                                                   }

                                                   var10002 = 1242 ^ -1589989989;
                                                }
                                             }
                                          }

                                          var10003 = 647321744 >>> "\u0000\u0000".length();
                                       }
                                    }
                                 case 1161797690:
                                 default:
                                    break;
                                 case 1386041248:
                                    continue label140;
                              }

                              while (true) {
                                 long var43;
                                 int var25 = (var43 = Ꮸ - (22843L ^ -1204291076262840441L)) == 0L ? 0 : (var43 < 0L ? -1 : 1);
                                 if (Ꮸ != (22843L ^ -1204291076262840441L)) {
                                    if (var25 == (28129 ^ 28128)) {
                                       RuntimeException var27 = new RuntimeException;
                                       long var36 = Ꮸ;

                                       while (true) {
                                          var36 = switch ((int)var36) {
                                             case -1791185076 -> 21358L ^ -2126261181736785631L;
                                             default -> {
                                                var27./* $VF: Unable to resugar constructor */<init>();
                                                throw var27;
                                             }
                                             case -878650454 -> 29169L ^ -69458422634475079L;
                                             case -774022827 -> 32261L ^ 4837370299821452549L;
                                          } / (28859L ^ 8792136889094697859L);
                                       }
                                    }

                                    var25 = 17519 ^ 1198590861;
                                 }
                              }
                           }

                           var18 = 3512 ^ 126666907 ^ var18;
                           return;
                        case -679150981:
                           var10001 = 11370L ^ -2996169737671387264L;
                           break;
                        case 789927469:
                           var10001 = 6136L ^ -5810006697521320797L;
                           break;
                        case 1673359104:
                           var10001 = 6205L ^ -7321976325770756832L;
                     }

                     var10001 /= -374123124339525572L >>> "\u0000\u0000".length();
                  }
               }
            case -799895428:
               var10017 = 2318L ^ 6634425947748137167L;
               break;
            case -61339371:
               var10017 = 3462L ^ -7801113611136345953L;
               break;
            case 1840711694:
               var10017 = 10609L ^ -8401441247996244698L;
         }

         var10017 /= 5330L ^ 9142007253930592384L;
      }
   }

   public ConfigDecimalSlider(
      int var1,
      int var2,
      int var3,
      int var4,
      String var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      boolean var12,
      DoubleConsumer var13,
      int var14
   ) {
      int var17 = 28479 ^ 1134119290 ^ -1594081616 >>> "\u0000\u0000".length();

      while (true) {
         long var35;
         int var10016 = (var35 = Ꮸ - (31140L ^ -7546118339086057050L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
         if (Ꮸ != (31140L ^ -7546118339086057050L)) {
            if (var10016 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, true ^ true, var13, 891 ^ 1042151357);
               var17 = 26006 ^ 301401265 ^ var17;
               int var10000 = 14991 ^ 226643530;
               int var10001 = -936487064 >>> "\u0000\u0000".length();
               byte[] var19 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var19[8841 ^ 8845] = (byte)(25593 ^ 25513);
               var19[26639 ^ 26635] = (byte)(11115 ^ 11091);
               var19[14475 ^ 14475] = (byte)(10356 ^ 10307);
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(24598 ^ 24615);
               var19[13274 ^ 13273] = (byte)(204 >>> "\u0000\u0000".length());
               var19[7060 ^ 7061] = (byte)(21949 ^ 21903);
               var19[6322 ^ 6320] = (byte)(200 >>> "\u0000\u0000".length());
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(204 >>> "\u0000\u0000".length());
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(4169 ^ 4218);
               var19[4239 ^ 4234] = (byte)(21544 ^ 21521);
               String var10002 = new String(var19);
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1433251043:
                     default:
                        var17 = var10000 ^ var10001 ^ Integer.parseInt(var10002) ^ var14;
                        var10001 = 27687 ^ 2112629303;
                        long var29 = Ꮸ;

                        while (true) {
                           switch ((int)var29) {
                              case -1433251043:
                              default:
                                 while (true) {
                                    long var36;
                                    int var30 = (var36 = Ꮸ - (13420L ^ -7241755734887815466L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                    if (Ꮸ != (13420L ^ -7241755734887815466L)) {
                                       if (var30 == (17383 ^ 17382)) {
                                          this.rqFxOEJlh5 = var10001 ^ DxvF3Nr9mr;

                                          while (true) {
                                             long var37;
                                             var10001 = (var37 = Ꮸ - (1001L ^ 6751842196285225463L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                             if (Ꮸ != (1001L ^ 6751842196285225463L)) {
                                                if (var10001 == (27921 ^ -27922)) {
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var17)) {
                                                      case 217909086:
                                                         var17 ^= 6651 ^ 528239184;
                                                      case 832278825:
                                                         var17 = -1297846796 >>> "\u0000\u0000".length() ^ var17;
                                                         return;
                                                      case 1349175088:
                                                         break;
                                                      case 1673124993:
                                                      default:
                                                         while (true) {
                                                            long var38;
                                                            var10000 = (var38 = Ꮸ - (24225L ^ 4977621944761825730L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                            if (Ꮸ != (24225L ^ 4977621944761825730L)) {
                                                               if (var10000 == (29019 ^ -29020)) {
                                                                  IOException var25 = new IOException;
                                                                  long var32 = Ꮸ;

                                                                  while (true) {
                                                                     switch ((int)var32) {
                                                                        case -1433251043:
                                                                        default:
                                                                           var25./* $VF: Unable to resugar constructor */<init>();
                                                                           throw var25;
                                                                        case -1181169900:
                                                                           var32 = (-1528029313928824664L >>> "\u0000\u0000".length())
                                                                              / (28042L ^ -7310756632593025652L);
                                                                     }
                                                                  }
                                                               }

                                                               var10000 = 793401200 >>> "\u0000\u0000".length();
                                                            }
                                                         }
                                                   }
                                                } else {
                                                   var10001 = 14312 ^ -86265062;
                                                }
                                             }
                                          }
                                       }

                                       int var31 = 6596 ^ 1249591402;
                                    }
                                 }
                              case -292315084:
                                 var29 = (31704L ^ -2026819622114316147L) / (17141L ^ -2423264430489502780L);
                           }
                        }
                     case -951698702:
                        var10003 = 14312L ^ -3406246006164019428L;
                        break;
                     case -181663857:
                        var10003 = 26958L ^ -905707232370365439L;
                        break;
                     case 363012929:
                        var10003 = 10903L ^ -8338335873612872840L;
                  }

                  var10003 /= 7877L ^ 4459527290067121281L;
               }
            }

            var10016 = 15292 ^ 1780098655;
         }
      }
   }

   private float value(int var1) {
      int var4 = 11708 ^ 1653905664 ^ -2388696 >>> "\u0000\u0000".length() ^ 13191 ^ 1915441730 ^ var1;
      var4 = 18338 ^ 205960664 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1433251043:
            default:
               float var10000 = this.min;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1433251043:
                     default:
                        float var7 = this.stepValue;

                        while (true) {
                           long var9;
                           int var10003 = (var9 = Ꮸ - (3912L ^ -4221763287767689114L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (Ꮸ != (3912L ^ -4221763287767689114L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 return var10000 + var7 * this.step;
                              }

                              var10003 = 10906 ^ -979269540;
                           }
                        }
                     case 954941945:
                        var10002 = (32122L ^ -2535857276955074909L) / (4864L ^ -5561218889868736837L);
                  }
               }
            case -1305119829:
               var10001 = 18370L ^ -7184207850939507095L;
               break;
            case -475493038:
               var10001 = 20480L ^ -5214603284414550897L;
               break;
            case 1547152753:
               var10001 = 22613L ^ 366106070116119151L;
         }

         var10001 /= 1488L ^ 1097948053218766239L;
      }
   }

   @Override
   protected void adjustStep(int var1, int var2) {
      int var4 = 12244 ^ 4806855 ^ 9452 ^ 29444783 ^ 17563 ^ 1915430238 ^ var2;
      var4 = 6803 ^ 999989397 ^ var4;

      while (true) {
         long var9;
         int var10002 = (var9 = Ꮸ - (16950L ^ 8847646845409668513L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (16950L ^ 8847646845409668513L)) {
            if (var10002 == (11517 ^ -11518)) {
               while (true) {
                  long var10;
                  int var10003 = (var10 = Ꮸ - (27825L ^ -386715160062674004L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (27825L ^ -386715160062674004L)) {
                     if (var10003 == (2400 ^ 2401)) {
                        this.setStepValue(this.stepValue + var1, -215428668 >>> "\u0000\u0000".length());
                        var4 = 7595 ^ 91997518 ^ var4;
                        return;
                     }

                     var10003 = -121903660 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10002 = 24236 ^ 1508179185;
         }
      }
   }

   @Override
   protected void drawWidget(class_332 var1, int var2, int var3, float var4, int var5) {
      int var16 = 3450 ^ 1078682242 ^ 591581356 >>> "\u0000\u0000".length() ^ 11238 ^ 1915439651 ^ var5;
      var16 = 379303372 >>> "\u0000\u0000".length() ^ var16;

      while (true) {
         long var61;
         int var10000 = (var61 = Ꮸ - (25516L ^ -2636467875362374856L)) == 0L ? 0 : (var61 < 0L ? -1 : 1);
         if (Ꮸ != (25516L ^ -2636467875362374856L)) {
            if (var10000 == (6834 ^ 6835)) {
               ConfigSliderTemplate var6 = ConfigUi.SLIDER_TEMPLATE;

               while (true) {
                  long var62;
                  var10000 = (var62 = Ꮸ - (5808L ^ 5915041198268521318L)) == 0L ? 0 : (var62 < 0L ? -1 : 1);
                  if (Ꮸ != (5808L ^ 5915041198268521318L)) {
                     if (var10000 == (11264 ^ -11265)) {
                        class_310 var28 = class_310.method_1551();
                        long var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -1653107279:
                                 var10001 = 18139L ^ -1063382854165227555L;
                                 break;
                              case -1433251043:
                              default:
                                 class_327 var7 = var28.field_1772;
                                 var16 = 15059 ^ 1836987903 ^ var16;

                                 while (true) {
                                    long var63;
                                    int var33 = (var63 = Ꮸ - (20479L ^ 4742575188047273534L)) == 0L ? 0 : (var63 < 0L ? -1 : 1);
                                    if (Ꮸ != (20479L ^ 4742575188047273534L)) {
                                       if (var33 == (24029 ^ 24028)) {
                                          int var8 = this.method_46426();

                                          while (true) {
                                             long var64;
                                             int var35 = (var64 = Ꮸ - (32705L ^ 2692830648173734423L)) == 0L ? 0 : (var64 < 0L ? -1 : 1);
                                             if (Ꮸ != (32705L ^ 2692830648173734423L)) {
                                                if (var35 == (21613 ^ 21612)) {
                                                   int var9 = this.method_46427();
                                                   var10001 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10001) {
                                                         case -1433251043:
                                                         default:
                                                            int var10 = this.method_25368();
                                                            var10001 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10001) {
                                                                  case -1433251043:
                                                                  default:
                                                                     int var11 = this.method_25364();
                                                                     int var41 = 6938 ^ 377667348;
                                                                     long var10002 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10002) {
                                                                           case -1433251043:
                                                                           default:
                                                                              float var12 = this.progress(var41);

                                                                              while (true) {
                                                                                 long var65;
                                                                                 int var42 = (var65 = Ꮸ - (26166L ^ -8863666908888694192L)) == 0L
                                                                                    ? 0
                                                                                    : (var65 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (26166L ^ -8863666908888694192L)) {
                                                                                    if (var42
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       int var13;
                                                                                       if (!this.showGrid) {
                                                                                          var16 = 19539 ^ 1695447107 ^ var16;
                                                                                          var13 = 6992 ^ 6992;
                                                                                          var16 = 20109 ^ 1296891099 ^ var16;
                                                                                       } else {
                                                                                          var16 = -1503099868 >>> "\u0000\u0000".length() ^ var16;
                                                                                          int var44 = 2026535256 >>> "\u0000\u0000".length();
                                                                                          var10002 = Ꮸ;

                                                                                          label253:
                                                                                          while (true) {
                                                                                             switch ((int)var10002) {
                                                                                                case -1433251043:
                                                                                                default:
                                                                                                   var13 = this.maxStep(var44);

                                                                                                   label249:
                                                                                                   while (true) {
                                                                                                      var10001 = Ꮸ;

                                                                                                      while (true) {
                                                                                                         switch ((int)var10001) {
                                                                                                            case -1433251043:
                                                                                                            default:
                                                                                                               switch (ewghpsnuxtikprom.intfxjihstfbuyra(var16)) {
                                                                                                                  case 246275404:
                                                                                                                     var16 ^= 123903292
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                                     break label253;
                                                                                                                  case 666700327:
                                                                                                                  default:
                                                                                                                     long var29 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        var29 = switch ((int)var29) {
                                                                                                                              default -> {
                                                                                                                                 IllegalAccessException var31 = new IllegalAccessException;

                                                                                                                                 while (true) {
                                                                                                                                    long var69;
                                                                                                                                    int var53 = (
                                                                                                                                             var69 = Ꮸ
                                                                                                                                                - (
                                                                                                                                                   25443L
                                                                                                                                                      ^ 5321222553604092464L
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                          == 0L
                                                                                                                                       ? 0
                                                                                                                                       : (var69 < 0L ? -1 : 1);
                                                                                                                                    if (Ꮸ
                                                                                                                                       != (
                                                                                                                                          25443L
                                                                                                                                             ^ 5321222553604092464L
                                                                                                                                       )) {
                                                                                                                                       if (var53
                                                                                                                                          == (24273 ^ -24274)) {
                                                                                                                                          var31./* $VF: Unable to resugar constructor */<init>();
                                                                                                                                          throw var31;
                                                                                                                                       }

                                                                                                                                       int var54 = 11389
                                                                                                                                          ^ -1096166017;
                                                                                                                                    }
                                                                                                                                 }
                                                                                                                              }
                                                                                                                              case -496170009 -> 17955L
                                                                                                                                 ^ 2866689371427399078L;
                                                                                                                              case 1746717095 -> 17612L
                                                                                                                                 ^ -2113330951088744485L;
                                                                                                                              case 1802610940 -> 28235L
                                                                                                                                 ^ -2136807176042169717L;
                                                                                                                           }
                                                                                                                           / (7623L ^ -7100773614788117767L);
                                                                                                                     }
                                                                                                                  case 1239492100:
                                                                                                                     continue label249;
                                                                                                                  case 1609371420:
                                                                                                                     break label253;
                                                                                                               }
                                                                                                            case 1884857256:
                                                                                                               var10001 = (29344L ^ 8451717919892872135L)
                                                                                                                  / (22657L ^ 6716882334189412485L);
                                                                                                         }
                                                                                                      }
                                                                                                   }
                                                                                                case -1115106218:
                                                                                                   var10002 = 25907L ^ -2950782598219329155L;
                                                                                                   break;
                                                                                                case 109906959:
                                                                                                   var10002 = 2954L ^ -4221533298855827260L;
                                                                                                   break;
                                                                                                case 2035321658:
                                                                                                   var10002 = 21998L ^ -6618937074294374210L;
                                                                                             }

                                                                                             var10002 /= 23134L ^ -3813389367897904150L;
                                                                                          }
                                                                                       }

                                                                                       var10001 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10001) {
                                                                                             case -1433251043:
                                                                                             default:
                                                                                                String var14;
                                                                                                if (this.showValue) {
                                                                                                   var16 = 15030 ^ 960344508 ^ var16;
                                                                                                   int var47 = 24921 ^ 701645961;
                                                                                                   var10002 = Ꮸ;

                                                                                                   label224:
                                                                                                   while (true) {
                                                                                                      switch ((int)var10002) {
                                                                                                         case -1472568452:
                                                                                                            var10002 = (10880L ^ -2589473618256474944L)
                                                                                                               / (13781L ^ -2888855111661636618L);
                                                                                                            break;
                                                                                                         case -1433251043:
                                                                                                         default:
                                                                                                            var14 = this.valueLabel(var47);

                                                                                                            while (true) {
                                                                                                               long var66;
                                                                                                               int var56 = (
                                                                                                                        var66 = Ꮸ
                                                                                                                           - (5577L ^ 3355884297956340010L)
                                                                                                                     )
                                                                                                                     == 0L
                                                                                                                  ? 0
                                                                                                                  : (var66 < 0L ? -1 : 1);
                                                                                                               if (Ꮸ != (5577L ^ 3355884297956340010L)) {
                                                                                                                  if (var56 == (25289 ^ 25288)) {
                                                                                                                     var16 = zpnuwbnbaebqacjh(
                                                                                                                        var16,
                                                                                                                        -1441667524 >>> "\u0000\u0000".length()
                                                                                                                     );
                                                                                                                     break label224;
                                                                                                                  }

                                                                                                                  int var57 = 28974 ^ -1197051022;
                                                                                                               }
                                                                                                            }
                                                                                                      }
                                                                                                   }
                                                                                                } else {
                                                                                                   label207:
                                                                                                   while (true) {
                                                                                                      long var67;
                                                                                                      int var58 = (var67 = Ꮸ - (24241L ^ 6626813775957580083L))
                                                                                                            == 0L
                                                                                                         ? 0
                                                                                                         : (var67 < 0L ? -1 : 1);
                                                                                                      if (Ꮸ != (24241L ^ 6626813775957580083L)) {
                                                                                                         if (var58 == (6740 ^ -6741)) {
                                                                                                            var16 = zpnuwbnbaebqacjh(
                                                                                                               var16, 1358990384 >>> "\u0000\u0000".length()
                                                                                                            );
                                                                                                            var10001 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               switch ((int)var10001) {
                                                                                                                  case -1433251043:
                                                                                                                  default:
                                                                                                                     while (true) {
                                                                                                                        long var68;
                                                                                                                        int var49 = (
                                                                                                                                 var68 = Ꮸ
                                                                                                                                    - (
                                                                                                                                       7205L
                                                                                                                                          ^ 5669604996295821011L
                                                                                                                                    )
                                                                                                                              )
                                                                                                                              == 0L
                                                                                                                           ? 0
                                                                                                                           : (var68 < 0L ? -1 : 1);
                                                                                                                        if (Ꮸ != (7205L ^ 5669604996295821011L)
                                                                                                                           )
                                                                                                                         {
                                                                                                                           if (var49 == (13593 ^ -13594)) {
                                                                                                                              var14 = ConfigI18n.ui(this.label);
                                                                                                                              var16 = 535250468
                                                                                                                                    >>> "\u0000\u0000".length()
                                                                                                                                 ^ var16;
                                                                                                                              break label207;
                                                                                                                           }

                                                                                                                           int var50 = 18664 ^ 57225418;
                                                                                                                        }
                                                                                                                     }
                                                                                                                  case 522155203:
                                                                                                                     var10001 = (24379L ^ -6084155236366170682L)
                                                                                                                        / (10749L ^ -8132260961750230827L);
                                                                                                               }
                                                                                                            }
                                                                                                         }

                                                                                                         int var59 = 28825 ^ -1319601881;
                                                                                                      }
                                                                                                   }
                                                                                                }

                                                                                                int var10010 = 2041432888 >>> "\u0000\u0000".length();
                                                                                                long var10011 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10011) {
                                                                                                      case -1745886384:
                                                                                                         var10011 = 17475L ^ 7223013474623142056L;
                                                                                                         break;
                                                                                                      case -1433251043:
                                                                                                      default:
                                                                                                         var6.drawSingle(
                                                                                                            var1,
                                                                                                            var7,
                                                                                                            var8,
                                                                                                            var9,
                                                                                                            var10,
                                                                                                            var11,
                                                                                                            var12,
                                                                                                            var13,
                                                                                                            var14,
                                                                                                            var10010
                                                                                                         );
                                                                                                         var16 = -1580200764 >>> "\u0000\u0000".length()
                                                                                                            ^ var16;
                                                                                                         return;
                                                                                                      case -818447869:
                                                                                                         var10011 = 9043380360367492L
                                                                                                            >>> "\u0000\u0000".length();
                                                                                                   }

                                                                                                   var10011 /= 1425734381374617700L >>> "\u0000\u0000".length();
                                                                                                }
                                                                                             case 2022026942:
                                                                                                var10001 = (23942L ^ 3352393962908125818L)
                                                                                                   / (26000L ^ -8515727093754463001L);
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    int var43 = 24848 ^ 1219522225;
                                                                                 }
                                                                              }
                                                                           case 1745653811:
                                                                              var10002 = (31367L ^ 9171484650900486143L) / (5311L ^ -6147341435286157654L);
                                                                        }
                                                                     }
                                                                  case -914019222:
                                                                     var10001 = 11023L ^ -2304456670331607380L;
                                                                     break;
                                                                  case -125381311:
                                                                     var10001 = 2276L ^ -7158060598447482197L;
                                                                     break;
                                                                  case 1913224760:
                                                                     var10001 = 27377L ^ 6227230205912476983L;
                                                               }

                                                               var10001 /= 24294L ^ -5864138005811160926L;
                                                            }
                                                         case 515068148:
                                                            var10001 = 4653L ^ 1533365818385030184L;
                                                            break;
                                                         case 1123473576:
                                                            var10001 = 27661L ^ -8865211706052265821L;
                                                            break;
                                                         case 1429240757:
                                                            var10001 = 13013L ^ -676307750729195621L;
                                                      }

                                                      var10001 /= 30122L ^ -6863768698985288090L;
                                                   }
                                                }

                                                int var36 = 25496 ^ 2031664646;
                                             }
                                          }
                                       }

                                       int var34 = 1752729336 >>> "\u0000\u0000".length();
                                    }
                                 }
                              case -1284995571:
                                 var10001 = 9235L ^ 7364042195213502461L;
                           }

                           var10001 /= 19040L ^ 4888130540813904948L;
                        }
                     }

                     var10000 = 7856 ^ 1868557226;
                  }
               }
            }

            var10000 = 9378 ^ 1419073263;
         }
      }
   }

   public ConfigDecimalSlider(
      int var1,
      int var2,
      int var3,
      int var4,
      String var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      DoubleConsumer var12,
      int var13
   ) {
      int var16 = 12186 ^ 191145572 ^ 9685 ^ 2040431947;
      int var10012 = "".length() >>> "\u0000\u0000".length();
      int var10014 = 6589 ^ 1859549485;
      long var10015 = Ꮸ;

      while (true) {
         switch ((int)var10015) {
            case -1433251043:
            default:
               this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, (boolean)var10012, var12, var10014);
               int var10001 = 18931 ^ 2093395500;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1433251043:
                     default:
                        var16 = zpnuwbnbaebqacjh(var16, var10001);
                        int var10000 = 908 ^ 846693908;
                        var10001 = -1562386824 >>> "\u0000\u0000".length();
                        byte[] var18 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(18104
                           ^ -18167);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(204
                           >>> "\u0000\u0000".length());
                        var18[14748 ^ 14748] = (byte)(4034 ^ 4085);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(228 >>> "\u0000\u0000".length());
                        var18["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(6910 ^ 6860);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(21485 ^ 21471);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(3350 ^ 3365);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(8918 ^ 8933);
                        var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());

                        while (true) {
                           long var35;
                           int var10003 = (var35 = Ꮸ - (30166L ^ 4780644254579524423L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                           if (Ꮸ != (30166L ^ 4780644254579524423L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var16 = var10000 ^ var10001 ^ Integer.parseInt(new String(var18)) ^ var13;
                                 var10001 = 1570 ^ 2112634930;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1692457466:
                                          var10002 = 11002L ^ -5347167109390212781L;
                                          break;
                                       case -1433251043:
                                       default:
                                          var10001 ^= DxvF3Nr9mr;
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -2143903267:
                                                   var10002 = 23158L ^ -117256794823387808L;
                                                   break;
                                                case -1433251043:
                                                default:
                                                   this.rqFxOEJlh5 = var10001;
                                                   var10001 = -1168926904 >>> "\u0000\u0000".length();
                                                   var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1433251043:
                                                         default:
                                                            var16 = zpnuwbnbaebqacjh(var16, var10001);
                                                            var16 = 7497 ^ 831380493 ^ var16;
                                                            return;
                                                         case 1767657469:
                                                            var10002 = 3934L ^ -3176964304385484479L;
                                                            break;
                                                         case 1821368519:
                                                            var10002 = 568L ^ 7002701344149639406L;
                                                      }

                                                      var10002 /= 6620L ^ -8611595878576185035L;
                                                   }
                                                case -290490173:
                                                   var10002 = 9357L ^ 3654901105835055445L;
                                                   break;
                                                case 1471533284:
                                                   var10002 = 29029L ^ -2657670299764251415L;
                                             }

                                             var10002 /= 32369L ^ -4833338453646228600L;
                                          }
                                       case -1212123149:
                                          var10002 = 25318L ^ -7403754204840798000L;
                                          break;
                                       case -498260227:
                                          var10002 = 16334L ^ -134970383366327928L;
                                    }

                                    var10002 /= -5891637882307426624L >>> "\u0000\u0000".length();
                                 }
                              }

                              var10003 = 26642 ^ -1848649297;
                           }
                        }
                     case -697861995:
                        var10002 = 12038L ^ 6832397363675256089L;
                        break;
                     case 2044466716:
                        var10002 = 5288L ^ 4833722585922169538L;
                  }

                  var10002 /= 3881L ^ 8251289888309923128L;
               }
            case -1064652519:
               var10015 = (15863L ^ -747061659841937688L) / (28816L ^ -2348652320281454229L);
         }
      }
   }

   private static byte[] xhmbldxureumxgm() {
      byte[] var10000 = new byte[248 >>> "\u0000\u0000".length()];
      var10000[30422 ^ 30422] = (byte)(4275 ^ 4295);
      var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[31491 ^ 31489] = (byte)(244 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(192
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(974 ^ 1020);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(31378 ^ 31441);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(5742 ^ 5725);
      var10000[18696 ^ 18688] = (byte)(19950 ^ 19946);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(20934 ^ 20953);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(156 >>> "\u0000\u0000".length());
      var10000[1391 ^ 1379] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(308 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(21900 ^ 21929);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(300 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(12080 ^ 12078);
      var10000[7133 ^ 7116] = (byte)(1846 ^ 1893);
      var10000[16080 ^ 16066] = (byte)(508 >>> "\u0000\u0000".length());
      var10000[18753 ^ 18770] = (byte)(372 >>> "\u0000\u0000".length());
      var10000[10242 ^ 10262] = (byte)(9661 ^ 9636);
      var10000[31894 ^ 31875] = (byte)(13547 ^ 13469);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(6997 ^ 6963);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(372 >>> "\u0000\u0000".length());
      var10000[6540 ^ 6548] = (byte)(9264 ^ 9326);
      var10000[15113 ^ 15120] = (byte)(21568 ^ 21505);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[20306 ^ 20297] = (byte)(30640 ^ 30713);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(164 >>> "\u0000\u0000".length());
      var10000[1811 ^ 1806] = (byte)(484 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(1334 ^ 1285);
      var10000[128 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[14153 ^ 14184] = (byte)(428 >>> "\u0000\u0000".length());
      var10000[6203 ^ 6169] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[140 >>> "\u0000\u0000".length()] = (byte)(260 >>> "\u0000\u0000".length());
      var10000[144 >>> "\u0000\u0000".length()] = (byte)(476 >>> "\u0000\u0000".length());
      var10000[23346 ^ 23319] = (byte)(19949 ^ 19891);
      var10000[2004 ^ 2034] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[156 >>> "\u0000\u0000".length()] = (byte)(9749 ^ 9801);
      var10000[21769 ^ 21793] = (byte)(8514 ^ 8548);
      var10000[164 >>> "\u0000\u0000".length()] = (byte)(400 >>> "\u0000\u0000".length());
      var10000[24544 ^ 24522] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[11588 ^ 11631] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[176 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[180 >>> "\u0000\u0000".length()] = (byte)(492 >>> "\u0000\u0000".length());
      var10000[184 >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
      var10000[26293 ^ 26266] = (byte)(17006 ^ 16976);
      var10000[192 >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
      var10000[29672 ^ 29657] = (byte)(468 >>> "\u0000\u0000".length());
      var10000[200 >>> "\u0000\u0000".length()] = (byte)(9388 ^ 9471);
      var10000[204 >>> "\u0000\u0000".length()] = (byte)(3749 ^ 3802);
      var10000[208 >>> "\u0000\u0000".length()] = (byte)(300 >>> "\u0000\u0000".length());
      var10000[16706 ^ 16759] = (byte)(14597 ^ 14709);
      var10000[216 >>> "\u0000\u0000".length()] = (byte)(300 >>> "\u0000\u0000".length());
      var10000[220 >>> "\u0000\u0000".length()] = (byte)(9190 ^ 9174);
      var10000[20754 ^ 20778] = (byte)(336 >>> "\u0000\u0000".length());
      var10000[699 ^ 642] = (byte)(332 >>> "\u0000\u0000".length());
      var10000[232 >>> "\u0000\u0000".length()] = (byte)(10575 ^ 10552);
      var10000[22376 ^ 22355] = (byte)(25766 ^ 25776);
      var10000[240 >>> "\u0000\u0000".length()] = (byte)(252 >>> "\u0000\u0000".length());
      var10000[244 >>> "\u0000\u0000".length()] = (byte)(456 >>> "\u0000\u0000".length());
      return var10000;
   }

   public ConfigDecimalSlider(
      int var1,
      int var2,
      int var3,
      int var4,
      String var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      boolean var12,
      boolean var13,
      String var14,
      DoubleConsumer var15,
      int var16
   ) {
      int var19 = 2083874052 >>> "\u0000\u0000".length() ^ 16313 ^ 1251292271;

      while (true) {
         long var80;
         int var10008 = (var80 = Ꮸ - (10375L ^ 1661352074940855732L)) == 0L ? 0 : (var80 < 0L ? -1 : 1);
         if (Ꮸ != (10375L ^ 1661352074940855732L)) {
            if (var10008 == (23960 ^ 23961)) {
               super(var1, var2, var3, var4, var10, var11, 32434 ^ 2056158799);
               var19 = 945303548 >>> "\u0000\u0000".length() ^ var19;
               int var10000 = 145332044 >>> "\u0000\u0000".length();
               int var10001 = 2953 ^ 710841373;
               byte[] var21 = new byte[29041 ^ 29048];
               var21[15078 ^ 15077] = (byte)(26489 ^ 26370);
               var21["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(9466 ^ 9417);
               var21["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(24362 ^ 24347);
               var21["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
               var21[13455 ^ 13447] = (byte)(204 >>> "\u0000\u0000".length());
               var21[22238 ^ 22234] = (byte)(19203 ^ 19259);
               var21["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(204 >>> "\u0000\u0000".length());
               var21[15205 ^ 15200] = (byte)(228 >>> "\u0000\u0000".length());
               var21[26569 ^ 26568] = (byte)(16761 ^ 16715);
               var21[7393 ^ 7393] = (byte)(19125 ^ 19074);
               String var10002 = new String(var21);
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1705124013:
                        var10003 = 3945596922609414808L >>> "\u0000\u0000".length();
                        break;
                     case -1433251043:
                     default:
                        var19 = var10000 ^ var10001 ^ Integer.parseInt(var10002) ^ var16;

                        while (true) {
                           long var81;
                           int var45 = (var81 = Ꮸ - (14986L ^ -5206023258096528632L)) == 0L ? 0 : (var81 < 0L ? -1 : 1);
                           if (Ꮸ != (14986L ^ -5206023258096528632L)) {
                              if (var45 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var10001 = 5430 ^ 2112639782 ^ DxvF3Nr9mr;
                                 long var47 = Ꮸ;

                                 while (true) {
                                    long var48;
                                    switch ((int)var47) {
                                       case -1433251043:
                                       default:
                                          this.rqFxOEJlh5 = var10001;
                                          var19 = 10138 ^ 882102167 ^ var19;
                                          var19 = 13301 ^ 824873871 ^ var19;

                                          while (true) {
                                             long var82;
                                             int var49 = (var82 = Ꮸ - (18626L ^ -8414480228003004721L)) == 0L ? 0 : (var82 < 0L ? -1 : 1);
                                             if (Ꮸ != (18626L ^ -8414480228003004721L)) {
                                                if (var49 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   this.label = var5;
                                                   var19 = 21184 ^ 2058269167 ^ var19;

                                                   while (true) {
                                                      long var83;
                                                      int var71 = (var83 = Ꮸ - (19870L ^ -8061157143157240483L)) == 0L ? 0 : (var83 < 0L ? -1 : 1);
                                                      if (Ꮸ != (19870L ^ -8061157143157240483L)) {
                                                         if (var71 == (27829 ^ 27828)) {
                                                            float var41 = Math.min(var6, var7);
                                                            long var51 = Ꮸ;

                                                            while (true) {
                                                               long var52;
                                                               switch ((int)var51) {
                                                                  case -1433251043:
                                                                  default:
                                                                     this.min = var41;
                                                                     var19 = 21619 ^ 1009851347 ^ var19;

                                                                     while (true) {
                                                                        long var84;
                                                                        int var73 = (var84 = Ꮸ - (24451L ^ 3694972642063268259L)) == 0L
                                                                           ? 0
                                                                           : (var84 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (24451L ^ 3694972642063268259L)) {
                                                                           if (var73 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              while (true) {
                                                                                 long var85;
                                                                                 int var53 = (var85 = Ꮸ - (11256L ^ -7024720688502451176L)) == 0L
                                                                                    ? 0
                                                                                    : (var85 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (11256L ^ -7024720688502451176L)) {
                                                                                    if (var53
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       this.max = Math.max(var6, var7);
                                                                                       var19 = 7552 ^ 91757960 ^ var19;

                                                                                       while (true) {
                                                                                          long var86;
                                                                                          int var75 = (var86 = Ꮸ - (30033L ^ 4704948008925889173L)) == 0L
                                                                                             ? 0
                                                                                             : (var86 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (30033L ^ 4704948008925889173L)) {
                                                                                             if (var75 == (1061 ^ 1060)) {
                                                                                                while (true) {
                                                                                                   long var87;
                                                                                                   int var55 = (var87 = Ꮸ - (3185L ^ -703187594229594662L))
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var87 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (3185L ^ -703187594229594662L)) {
                                                                                                      if (var55 == (26220 ^ 26221)) {
                                                                                                         this.step = Math.max(1.0E-4F, var8);
                                                                                                         var19 = 4912 ^ 1796826457 ^ var19;

                                                                                                         while (true) {
                                                                                                            long var88;
                                                                                                            int var57 = (
                                                                                                                     var88 = Ꮸ - (5335L ^ 6541637369107456771L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var88 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (5335L ^ 6541637369107456771L)) {
                                                                                                               if (var57 == (18958 ^ -18959)) {
                                                                                                                  this.onChange = var15;
                                                                                                                  var19 = 28393 ^ 1268284225 ^ var19;
                                                                                                                  long var59 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var59) {
                                                                                                                        case -1433251043:
                                                                                                                        default:
                                                                                                                           this.showGrid = var12;
                                                                                                                           var19 = -940094444
                                                                                                                                 >>> "\u0000\u0000".length()
                                                                                                                              ^ var19;
                                                                                                                           long var60 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              long var61;
                                                                                                                              switch ((int)var60) {
                                                                                                                                 case -1640251890:
                                                                                                                                    var61 = 31172L
                                                                                                                                       ^ -4782789310740983162L;
                                                                                                                                    break;
                                                                                                                                 case -1433251043:
                                                                                                                                 default:
                                                                                                                                    this.showValue = var13;
                                                                                                                                    var19 = 3428
                                                                                                                                       ^ 1114045842
                                                                                                                                       ^ var19;
                                                                                                                                    if (var14 == null) {
                                                                                                                                       var19 = -2117036800
                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                .length()
                                                                                                                                          ^ var19;
                                                                                                                                       var21 = new byte[15421
                                                                                                                                          ^ 15421];
                                                                                                                                       var14 = new String(var21);
                                                                                                                                       var10001 = 31609
                                                                                                                                          ^ 478746003;
                                                                                                                                       long var62 = Ꮸ;

                                                                                                                                       label190:
                                                                                                                                       while (true) {
                                                                                                                                          switch ((int)var62) {
                                                                                                                                             case -1433251043:
                                                                                                                                             default:
                                                                                                                                                var19 = zpnuwbnbaebqacjh(
                                                                                                                                                   var19,
                                                                                                                                                   var10001
                                                                                                                                                );
                                                                                                                                                break label190;
                                                                                                                                             case 1971104739:
                                                                                                                                                var62 = (
                                                                                                                                                      21086L
                                                                                                                                                         ^ -7731838444324514848L
                                                                                                                                                   )
                                                                                                                                                   / (
                                                                                                                                                      8421L
                                                                                                                                                         ^ 3762623654879369843L
                                                                                                                                                   );
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                    } else {
                                                                                                                                       var10001 = 418015440
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length();
                                                                                                                                       long var63 = Ꮸ;

                                                                                                                                       label183:
                                                                                                                                       while (true) {
                                                                                                                                          long var64;
                                                                                                                                          switch ((int)var63) {
                                                                                                                                             case -1433251043:
                                                                                                                                             default:
                                                                                                                                                var19 = zpnuwbnbaebqacjh(
                                                                                                                                                   var19,
                                                                                                                                                   var10001
                                                                                                                                                );
                                                                                                                                                var19 = -350271880
                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                         .length()
                                                                                                                                                   ^ var19;
                                                                                                                                                break label183;
                                                                                                                                             case 344887601:
                                                                                                                                                var64 = 12721L
                                                                                                                                                   ^ 5290705674272339145L;
                                                                                                                                                break;
                                                                                                                                             case 1414093582:
                                                                                                                                                var64 = 12344L
                                                                                                                                                   ^ -683298660037298174L;
                                                                                                                                                break;
                                                                                                                                             case 1713141976:
                                                                                                                                                var64 = 27543L
                                                                                                                                                   ^ 1920901983961491974L;
                                                                                                                                          }

                                                                                                                                          var63 = var64
                                                                                                                                             / (
                                                                                                                                                25493L
                                                                                                                                                   ^ -8047342245062025610L
                                                                                                                                             );
                                                                                                                                       }
                                                                                                                                    }

                                                                                                                                    long var65 = Ꮸ;

                                                                                                                                    while (true) {
                                                                                                                                       switch ((int)var65) {
                                                                                                                                          case -1433251043:
                                                                                                                                          default:
                                                                                                                                             this.valueSuffix = var14;
                                                                                                                                             var19 = 675242088
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                ^ var19;
                                                                                                                                             int var77 = 5036
                                                                                                                                                ^ 518743595;
                                                                                                                                             long var10004 = Ꮸ;

                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var10004) {
                                                                                                                                                   case -1697366334:
                                                                                                                                                      var10004 = 14576L
                                                                                                                                                         ^ 8135274717243694504L;
                                                                                                                                                      break;
                                                                                                                                                   case -1433251043:
                                                                                                                                                   default:
                                                                                                                                                      var10001 = this.stepFor(
                                                                                                                                                         var9,
                                                                                                                                                         var77
                                                                                                                                                      );
                                                                                                                                                      long var66 = Ꮸ;

                                                                                                                                                      while (true) {
                                                                                                                                                         long var67;
                                                                                                                                                         switch ((int)var66) {
                                                                                                                                                            case -1433251043:
                                                                                                                                                            default:
                                                                                                                                                               this.stepValue = var10001;
                                                                                                                                                               var19 = 25671
                                                                                                                                                                  ^ 2112878410
                                                                                                                                                                  ^ var19;

                                                                                                                                                               while (true) {
                                                                                                                                                                  long var89;
                                                                                                                                                                  int var68 = (
                                                                                                                                                                           var89 = Ꮸ
                                                                                                                                                                              - (
                                                                                                                                                                                 18384L
                                                                                                                                                                                    ^ 4760418511338938031L
                                                                                                                                                                              )
                                                                                                                                                                        )
                                                                                                                                                                        == 0L
                                                                                                                                                                     ? 0
                                                                                                                                                                     : (
                                                                                                                                                                        var89
                                                                                                                                                                              < 0L
                                                                                                                                                                           ? -1
                                                                                                                                                                           : 1
                                                                                                                                                                     );
                                                                                                                                                                  if (Ꮸ
                                                                                                                                                                     != (
                                                                                                                                                                        18384L
                                                                                                                                                                           ^ 4760418511338938031L
                                                                                                                                                                     )
                                                                                                                                                                     )
                                                                                                                                                                   {
                                                                                                                                                                     if (var68
                                                                                                                                                                        == (
                                                                                                                                                                           11018
                                                                                                                                                                              ^ 11019
                                                                                                                                                                        )
                                                                                                                                                                        )
                                                                                                                                                                      {
                                                                                                                                                                        this.updateMessage(
                                                                                                                                                                           7005
                                                                                                                                                                              ^ 1644838486
                                                                                                                                                                        );
                                                                                                                                                                        var19 = 14516
                                                                                                                                                                           ^ 183061116
                                                                                                                                                                           ^ var19;
                                                                                                                                                                        return;
                                                                                                                                                                     }

                                                                                                                                                                     int var69 = 432
                                                                                                                                                                        ^ -1375639089;
                                                                                                                                                                  }
                                                                                                                                                               }
                                                                                                                                                            case -1153436047:
                                                                                                                                                               var67 = 25433L
                                                                                                                                                                  ^ -6264045551447817895L;
                                                                                                                                                               break;
                                                                                                                                                            case -853295875:
                                                                                                                                                               var67 = 5957974001808568608L
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length();
                                                                                                                                                               break;
                                                                                                                                                            case 1289097390:
                                                                                                                                                               var67 = 20413L
                                                                                                                                                                  ^ -4998265636116325710L;
                                                                                                                                                         }

                                                                                                                                                         var66 = var67
                                                                                                                                                            / (
                                                                                                                                                               2611L
                                                                                                                                                                  ^ 4703611510289261271L
                                                                                                                                                            );
                                                                                                                                                      }
                                                                                                                                                   case 446740670:
                                                                                                                                                      var10004 = 20888L
                                                                                                                                                         ^ 8534841991656173583L;
                                                                                                                                                }

                                                                                                                                                var10004 /= -6974756211307366076L
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length();
                                                                                                                                             }
                                                                                                                                          case 533763276:
                                                                                                                                             var65 = (
                                                                                                                                                   -8534781763026143876L
                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                         .length()
                                                                                                                                                )
                                                                                                                                                / (
                                                                                                                                                   13392L
                                                                                                                                                      ^ -3421205211115578316L
                                                                                                                                                );
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                                 case 538463325:
                                                                                                                                    var61 = 11718L
                                                                                                                                       ^ -2962887663809692329L;
                                                                                                                              }

                                                                                                                              var60 = var61
                                                                                                                                 / (
                                                                                                                                    3206L
                                                                                                                                       ^ -5247534623194112062L
                                                                                                                                 );
                                                                                                                           }
                                                                                                                        case -907424797:
                                                                                                                           var59 = (
                                                                                                                                 17008L ^ 4947045672549913361L
                                                                                                                              )
                                                                                                                              / (13756L ^ -3636863721437272568L);
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               int var58 = 26767 ^ 308649175;
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      int var56 = 5903 ^ 1657589459;
                                                                                                   }
                                                                                                }
                                                                                             }

                                                                                             int var76 = 9343 ^ 1987056292;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    int var54 = 2686 ^ 432633532;
                                                                                 }
                                                                              }
                                                                           }

                                                                           int var74 = 14159 ^ -1870887302;
                                                                        }
                                                                     }
                                                                  case -635937470:
                                                                     var52 = 410L ^ -2858415854820045421L;
                                                                     break;
                                                                  case 2079433848:
                                                                     var52 = 913340294684774116L >>> "\u0000\u0000".length();
                                                               }

                                                               var51 = var52 / (21322L ^ -345564777651188742L);
                                                            }
                                                         }

                                                         int var72 = 22661 ^ -1280248878;
                                                      }
                                                   }
                                                }

                                                int var50 = 29738 ^ 2047814038;
                                             }
                                          }
                                       case 115590265:
                                          var48 = 29888L ^ 5948962647069549945L;
                                          break;
                                       case 279771574:
                                          var48 = 4242L ^ -8564984033232882471L;
                                          break;
                                       case 1990606571:
                                          var48 = 29312L ^ 3568904905851982437L;
                                    }

                                    var47 = var48 / (8592L ^ 6943028606235003070L);
                                 }
                              }

                              int var46 = 9848 ^ 345047608;
                           }
                        }
                     case -1354868920:
                        var10003 = 22571L ^ -9108477710620556797L;
                  }

                  var10003 /= 16204L ^ -3092714990206661674L;
               }
            }

            var10008 = 965 ^ -1931006455;
         }
      }
   }

   private static int zpnuwbnbaebqacjh(int var0, int var1) {
      return var0 ^ var1;
   }

   private void setStepValue(int var1, int var2) {
      int var5 = 22915 ^ 1846647096 ^ 6464 ^ 1496007569 ^ 10153 ^ 1915438700 ^ var2;
      var5 = 25850 ^ 1570948382 ^ var5;
      int var10000 = 8310 ^ 8310;
      int var10002 = 2026535256 >>> "\u0000\u0000".length();
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -1433251043:
            default:
               while (true) {
                  long var33;
                  int var29 = (var33 = Ꮸ - (26616L ^ -4889017745013411495L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                  if (Ꮸ != (26616L ^ -4889017745013411495L)) {
                     if (var29 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var34;
                           var10002 = (var34 = Ꮸ - (15849L ^ -2808587967827190244L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                           if (Ꮸ != (15849L ^ -2808587967827190244L)) {
                              if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 int var3 = Math.max(var10000, Math.min(this.maxStep(var10002), var1));
                                 var5 = 4709 ^ 2122356044 ^ var5;

                                 while (true) {
                                    long var35;
                                    int var17 = (var35 = Ꮸ - (10119L ^ -8250797586483601076L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                    if (Ꮸ != (10119L ^ -8250797586483601076L)) {
                                       if (var17 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          if (this.stepValue == var3) {
                                             var5 = 20112 ^ 471350048 ^ var5;
                                             return;
                                          }

                                          var5 = 31240 ^ 1838753713 ^ var5;

                                          while (true) {
                                             long var36;
                                             var10002 = (var36 = Ꮸ - (27289L ^ -6967222347060466266L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                             if (Ꮸ != (27289L ^ -6967222347060466266L)) {
                                                if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   this.stepValue = var3;
                                                   var5 = 23704 ^ 1672204067 ^ var5;

                                                   while (true) {
                                                      long var37;
                                                      var10002 = (var37 = Ꮸ - (17292L ^ 5151949229365835930L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                      if (Ꮸ != (17292L ^ 5151949229365835930L)) {
                                                         if (var10002 == (7743 ^ -7744)) {
                                                            this.updateMessage(21354 ^ 1644852833);
                                                            var5 = 11810 ^ 2031833797 ^ var5;

                                                            while (true) {
                                                               long var38;
                                                               var10000 = (var38 = Ꮸ - (1317250882196171152L >>> "\u0000\u0000".length())) == 0L
                                                                  ? 0
                                                                  : (var38 < 0L ? -1 : 1);
                                                               if (var10000 != 0) {
                                                                  if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     SliderTickSound.play();
                                                                     var5 = 22482 ^ 1025186965 ^ var5;
                                                                     long var19 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var19) {
                                                                           case -1433251043:
                                                                           default:
                                                                              DoubleConsumer var16 = this.onChange;

                                                                              while (true) {
                                                                                 long var39;
                                                                                 int var31 = (var39 = Ꮸ - (-1095893805608494584L >>> "\u0000\u0000".length()))
                                                                                       == 0L
                                                                                    ? 0
                                                                                    : (var39 < 0L ? -1 : 1);
                                                                                 if (var31 != 0) {
                                                                                    if (var31 == (31599 ^ 31598)) {
                                                                                       while (true) {
                                                                                          long var40;
                                                                                          var10002 = (
                                                                                                   var40 = Ꮸ
                                                                                                      - (-5610863652625361096L >>> "\u0000\u0000".length())
                                                                                                )
                                                                                                == 0L
                                                                                             ? 0
                                                                                             : (var40 < 0L ? -1 : 1);
                                                                                          if (var10002 != 0) {
                                                                                             if (var10002 == (5937 ^ 5936)) {
                                                                                                var16.accept(this.value(29537 ^ 1439629045));
                                                                                                var5 = 24167 ^ 1951633612 ^ var5;
                                                                                                return;
                                                                                             }

                                                                                             var10002 = 12675 ^ -236232060;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    int var32 = 8062 ^ -1392569947;
                                                                                 }
                                                                              }
                                                                           case 454210024:
                                                                              var19 = (3037L ^ 1805481472766840920L)
                                                                                 / (2803787510625132280L >>> "\u0000\u0000".length());
                                                                        }
                                                                     }
                                                                  }

                                                                  var10000 = 23665 ^ -308736081;
                                                               }
                                                            }
                                                         }

                                                         var10002 = 15739 ^ 798601350;
                                                      }
                                                   }
                                                }

                                                var10002 = 28991 ^ 1662123604;
                                             }
                                          }
                                       }

                                       var17 = 15827 ^ -1612667958;
                                    }
                                 }
                              }

                              var10002 = 24964 ^ -2122495912;
                           }
                        }
                     }

                     int var30 = 20286 ^ -1475371797;
                  }
               }
            case -1292610620:
               var10003 = 8112L ^ 5131304814562381794L;
               break;
            case 124951259:
               var10003 = 24424L ^ -4445860522951509957L;
         }

         var10003 /= 5675L ^ 8783637170576489867L;
      }
   }

   public static String ewzbazwmgr(byte[] var0, int var1) {
      while (true) {
         long var25;
         int var10001 = (var25 = Ꮸ - (16748L ^ 6970487535557502824L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
         if (Ꮸ != (16748L ^ 6970487535557502824L)) {
            if (var10001 == (17826 ^ -17827)) {
               while (true) {
                  long var26;
                  var10001 = (var26 = Ꮸ - (13250L ^ 6533179169317545499L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                  if (Ꮸ != (13250L ^ 6533179169317545499L)) {
                     if (var10001 == (17445 ^ -17446)) {
                        byte[] var2 = Integer.toString(var1).getBytes();

                        label95:
                        for (int var3 = 22051 ^ 22051; var3 < var0.length; var3 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           byte var5 = var0[var3];
                           int var12 = var3 % var2.length;
                           byte var9 = var2[var12];
                           int var6 = var5 ^ var9;
                           var0[var3] = (byte)var6;
                           byte var7 = var0[var3];
                           long var10000 = Ꮸ;

                           while (true) {
                              switch ((int)var10000) {
                                 case -1469947181:
                                    var10000 = 16295L ^ -6383131276944279642L;
                                    break;
                                 case -1433251043:
                                 default:
                                    byte[] var10 = sbeyvbhdca;

                                    while (true) {
                                       long var27;
                                       int var16 = (var27 = Ꮸ - (-6389962815032211072L >>> "\u0000\u0000".length())) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                       if (var16 != 0) {
                                          if (var16 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             byte[] var14 = sbeyvbhdca;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label95;
                                          }

                                          int var17 = 27777 ^ 1791948970;
                                       }
                                    }
                                 case -219647437:
                                    var10000 = -809808188885222752L >>> "\u0000\u0000".length();
                                    break;
                                 case -135124304:
                                    var10000 = 5470L ^ -8252930224652562671L;
                              }

                              var10000 /= 27668L ^ 7263962333873137883L;
                           }
                        }

                        while (true) {
                           long var28;
                           int var18 = (var28 = Ꮸ - (24094L ^ -5472674686166625942L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                           if (Ꮸ != (24094L ^ -5472674686166625942L)) {
                              if (var18 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 String var4 = new String;
                                 long var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1433251043:
                                       default:
                                          while (true) {
                                             long var29;
                                             int var10003 = (var29 = Ꮸ - (5546L ^ 6904617799035358853L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                             if (Ꮸ != (5546L ^ 6904617799035358853L)) {
                                                if (var10003 == (7767 ^ -7768)) {
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                }

                                                var10003 = 2146 ^ -725937288;
                                             }
                                          }
                                       case 1307178930:
                                          var10002 = 27062L ^ 6328573214022375988L;
                                          break;
                                       case 2137429910:
                                          var10002 = 14855L ^ 5774986484740704493L;
                                    }

                                    var10002 /= 24853L ^ 7806244814390593319L;
                                 }
                              }

                              var18 = 12616 ^ 1375626977;
                           }
                        }
                     }

                     var10001 = 11576 ^ -1506203791;
                  }
               }
            }

            var10001 = 16278 ^ -1224348483;
         }
      }
   }

   private void updateMessage(int var1) {
      int var5 = -488315044 >>> "\u0000\u0000".length() ^ 21153 ^ 1004201237 ^ 21350 ^ 1915433635 ^ var1;
      var5 = 22505488 >>> "\u0000\u0000".length() ^ var5;

      while (true) {
         long var34;
         int var10001 = (var34 = Ꮸ - (8901191947070981572L >>> "\u0000\u0000".length())) == 0L ? 0 : (var34 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               String var10000 = this.label;

               while (true) {
                  long var35;
                  var10001 = (var35 = Ꮸ - (1571L ^ 2401313372019552591L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                  if (Ꮸ != (1571L ^ 2401313372019552591L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        String var2 = ConfigI18n.ui(var10000);
                        long var18 = Ꮸ;

                        while (true) {
                           switch ((int)var18) {
                              case -1433251043:
                              default:
                                 String var3;
                                 if (this.showValue) {
                                    var5 = 18150 ^ 1398468808 ^ var5;
                                    var10001 = 11359 ^ 701630863;
                                    long var28 = Ꮸ;

                                    label163:
                                    while (true) {
                                       switch ((int)var28) {
                                          case -1433251043:
                                          default:
                                             while (true) {
                                                long var36;
                                                var10001 = (var36 = Ꮸ - (15126L ^ 4005753572969999668L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                                if (Ꮸ != (15126L ^ 4005753572969999668L)) {
                                                   if (var10001 == (31395 ^ 31394)) {
                                                      var3 = " " + this.valueLabel(var10001);
                                                      var5 = 13076 ^ 1893995888 ^ var5;
                                                      break label163;
                                                   }

                                                   var10001 = 20562 ^ 442707701;
                                                }
                                             }
                                          case 1550667808:
                                             var28 = (28661L ^ 6175959678826236666L) / (31278L ^ -8884669001514578555L);
                                       }
                                    }
                                 } else {
                                    label183:
                                    while (true) {
                                       long var19 = Ꮸ;

                                       while (true) {
                                          long var20;
                                          switch ((int)var19) {
                                             case -1433251043:
                                             default:
                                                switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                                   case 83665744:
                                                      var5 ^= 26621 ^ 1608140406;
                                                   case 2128304008:
                                                      long var13 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var13) {
                                                            case -1433251043:
                                                            default:
                                                               while (true) {
                                                                  long var37;
                                                                  int var26 = (var37 = Ꮸ - (5173L ^ -1837962468470053315L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (5173L ^ -1837962468470053315L)) {
                                                                     if (var26 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                        var3 = ewzbazwmgr(emvmriluonaxphd(), var5);
                                                                        var5 = 32264 ^ 2086981577 ^ var5;
                                                                        break label183;
                                                                     }

                                                                     var26 = 19284 ^ -605713723;
                                                                  }
                                                               }
                                                            case -405533765:
                                                               var13 = (21951L ^ -3384831110004370988L) / (12142L ^ 6373978071914353163L);
                                                         }
                                                      }
                                                   case 958906254:
                                                   default:
                                                      while (true) {
                                                         long var38;
                                                         int var10 = (var38 = Ꮸ - (29277L ^ -3511145418457302222L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                         if (Ꮸ != (29277L ^ -3511145418457302222L)) {
                                                            if (var10 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                               IOException var12 = new IOException;
                                                               long var10002 = Ꮸ;

                                                               while (true) {
                                                                  var10002 = switch ((int)var10002) {
                                                                     case -2135787799 -> 22764L ^ -8607990495341500976L;
                                                                     default -> {
                                                                        var12./* $VF: Unable to resugar constructor */<init>();
                                                                        throw var12;
                                                                     }
                                                                     case -821864267 -> 18153L ^ -5670768953026689761L;
                                                                     case 2026399267 -> 3173L ^ -1661216296705665265L;
                                                                  } / (13313L ^ 5940702203033914621L);
                                                               }
                                                            }

                                                            int var11 = 751747856 >>> "\u0000\u0000".length();
                                                         }
                                                      }
                                                   case 1476395142:
                                                      continue label183;
                                                }
                                             case -656664503:
                                                var20 = 24377L ^ -2817629380666061749L;
                                                break;
                                             case -104380900:
                                                var20 = 22047L ^ -2948976881725606827L;
                                                break;
                                             case 539639774:
                                                var20 = 8400252629037461272L >>> "\u0000\u0000".length();
                                          }

                                          var19 = var20 / (8870L ^ 3016800425479023553L);
                                       }
                                    }
                                 }

                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case -1433251043:
                                       default:
                                          while (true) {
                                             long var39;
                                             int var29 = (var39 = Ꮸ - (7744L ^ -7002711776490906156L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                             if (Ꮸ != (7744L ^ -7002711776490906156L)) {
                                                if (var29 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   class_5250 var24 = class_2561.method_43470(var2 + var3);
                                                   long var31 = Ꮸ;

                                                   while (true) {
                                                      long var32;
                                                      switch ((int)var31) {
                                                         case -1433251043:
                                                         default:
                                                            this.method_25355(var24);
                                                            var5 = 15084 ^ 1968766223 ^ var5;
                                                            return;
                                                         case -714647245:
                                                            var32 = -3350881517558324956L >>> "\u0000\u0000".length();
                                                            break;
                                                         case 897733088:
                                                            var32 = -7279241526400976204L >>> "\u0000\u0000".length();
                                                      }

                                                      var31 = var32 / (28607L ^ 4983023937081084408L);
                                                   }
                                                }

                                                var29 = 7088 ^ 1023404456;
                                             }
                                          }
                                       case -1379122760:
                                          var10003 = 26679L ^ -4438687605063240516L;
                                          break;
                                       case 296397708:
                                          var10003 = 30773L ^ 6535734874185611391L;
                                          break;
                                       case 512510435:
                                          var10003 = 29592L ^ -5033764329218583766L;
                                    }

                                    var10003 /= 825L ^ -6731830097165230463L;
                                 }
                              case -55178860:
                                 var18 = (23266L ^ 4708377996309232725L) / (19834L ^ 7213224063928502454L);
                           }
                        }
                     }

                     var10001 = 19650 ^ 40238452;
                  }
               }
            }

            var10001 = 12823 ^ -896446367;
         }
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1433251043:
            default:
               while (true) {
                  long var14;
                  int var10001 = (var14 = Ꮸ - (30087L ^ -793569131124758471L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                  if (Ꮸ != (30087L ^ -793569131124758471L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        sbeyvbhdca = xhmbldxureumxgm();
                        var10000 = Ꮸ;

                        while (true) {
                           switch ((int)var10000) {
                              case -1433251043:
                              default:
                                 Random var7 = new Random;

                                 while (true) {
                                    long var15;
                                    int var10003 = (var15 = Ꮸ - (18268L ^ 2419286810413253859L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                    if (Ꮸ != (18268L ^ 2419286810413253859L)) {
                                       if (var10003 == (13304 ^ 13305)) {
                                          var7./* $VF: Unable to resugar constructor */<init>(16618L ^ -1781863996723687849L);
                                          long var9 = Ꮸ;

                                          while (true) {
                                             long var10;
                                             switch ((int)var9) {
                                                case -1778602891:
                                                   var10 = 12254L ^ -6187645896198195098L;
                                                   break;
                                                case -1433251043:
                                                default:
                                                   int var3 = var7.nextInt();

                                                   while (true) {
                                                      long var16;
                                                      var10001 = (var16 = Ꮸ - (7859L ^ -7987761437115224400L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                                      if (Ꮸ != (7859L ^ -7987761437115224400L)) {
                                                         if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            DxvF3Nr9mr = 29517 ^ -2095642296 ^ var3;
                                                            return;
                                                         }

                                                         var10001 = 32046 ^ -395715731;
                                                      }
                                                   }
                                                case 173240899:
                                                   var10 = 11869L ^ 4249950378436335418L;
                                                   break;
                                                case 2038747953:
                                                   var10 = 14042L ^ -3283922853651907586L;
                                             }

                                             var9 = var10 / (13370L ^ -6249006360529517001L);
                                          }
                                       }

                                       var10003 = 1787146684 >>> "\u0000\u0000".length();
                                    }
                                 }
                              case -666189434:
                                 var10000 = 26682L ^ 7870924026510928064L;
                                 break;
                              case -11273144:
                                 var10000 = 1051L ^ 8496329563968220337L;
                                 break;
                              case 418527517:
                                 var10000 = 15934L ^ 7474422250832658699L;
                           }

                           var10000 /= 5013L ^ 4502445044468082135L;
                        }
                     }

                     var10001 = 3547 ^ 1124424565;
                  }
               }
            case 1737603772:
               var10000 = 14637L ^ -979398531822378425L;
               break;
            case 1817070881:
               var10000 = 13191L ^ -3119362079837335941L;
         }

         var10000 /= 2961988711623563192L >>> "\u0000\u0000".length();
      }
   }
}
