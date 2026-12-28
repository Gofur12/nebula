package com.soundify.ui.widget.slider;

import com.soundify.security.NetworkUtils;
import com.soundify.ui.config.ConfigI18n;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class PitchRangeSlider extends AbstractConfigSlider {
   private static final int STEPS = 20;
   private static byte[] lqkljrjfxa;
   private boolean draggingMax;
   private transient int SjAN3WpLhB;
   private int maxStep;
   private final BiConsumer<Float, Float> onChange;
   static long Ꮸ;
   private int minStep;
   private static int BpyLwJZWDy;

   public static String hpsdjawasv(byte[] var0, int var1) {
      while (true) {
         long var24;
         int var10001 = (var24 = Ꮸ - (-2358174210871902468L >>> "\u0000\u0000".length())) == 0L ? 0 : (var24 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == (427 ^ -428)) {
               while (true) {
                  long var25;
                  var10001 = (var25 = Ꮸ - (21887L ^ -4666175332182395414L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                  if (Ꮸ != (21887L ^ -4666175332182395414L)) {
                     if (var10001 == (26834 ^ 26835)) {
                        byte[] var2 = Integer.toString(var1).getBytes();

                        label94:
                        for (int var3 = 11879 ^ 11879; var3 < var0.length; var3 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           byte var5 = var0[var3];
                           int var12 = var3 % var2.length;
                           byte var9 = var2[var12];
                           int var6 = var5 ^ var9;
                           var0[var3] = (byte)var6;
                           byte var7 = var0[var3];
                           long var10000 = Ꮸ;

                           while (true) {
                              switch ((int)var10000) {
                                 case -1825633470:
                                 default:
                                    byte[] var10 = lqkljrjfxa;

                                    while (true) {
                                       long var26;
                                       int var16 = (var26 = Ꮸ - (11306L ^ 2681895750324695752L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                                       if (Ꮸ != (11306L ^ 2681895750324695752L)) {
                                          if (var16 == (13086 ^ -13087)) {
                                             byte[] var14 = lqkljrjfxa;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label94;
                                          }

                                          int var17 = 20396 ^ -187172329;
                                       }
                                    }
                                 case -1801656337:
                                    var10000 = 12294L ^ 2712967842832384806L;
                                    break;
                                 case 69554905:
                                    var10000 = 31671L ^ 4400966181846517912L;
                              }

                              var10000 /= 12034L ^ 7092989844366218840L;
                           }
                        }

                        long var18 = Ꮸ;

                        while (true) {
                           switch ((int)var18) {
                              case -1825633470:
                              default:
                                 String var4 = new String;

                                 while (true) {
                                    long var27;
                                    int var10002 = (var27 = Ꮸ - (23313L ^ 2503719550381715444L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                    if (Ꮸ != (23313L ^ 2503719550381715444L)) {
                                       if (var10002 == (3580 ^ -3581)) {
                                          while (true) {
                                             long var28;
                                             int var10003 = (var28 = Ꮸ - (23519L ^ -3759535335770461792L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                                             if (Ꮸ != (23519L ^ -3759535335770461792L)) {
                                                if (var10003 == (14389 ^ 14388)) {
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                }

                                                var10003 = 19381 ^ -301555152;
                                             }
                                          }
                                       }

                                       var10002 = 7945 ^ 483879842;
                                    }
                                 }
                              case -1562858778:
                                 var18 = (-5154486114763690284L >>> "\u0000\u0000".length()) / (2498L ^ 5145541212716363348L);
                           }
                        }
                     }

                     var10001 = 902689932 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10001 = 21734 ^ -1022722343;
         }
      }
   }

   private String valueLabel(int var1) {
      int var6 = 32037 ^ 705421009 ^ 12806 ^ 1881622893 ^ 16906 ^ 1787778223 ^ var1;
      var6 = 1422119784 >>> "\u0000\u0000".length() ^ var6;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1825633470:
            default:
               while (true) {
                  long var37;
                  int var15 = (var37 = Ꮸ - (28742L ^ 3011590870071754836L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                  if (Ꮸ != (28742L ^ 3011590870071754836L)) {
                     if (var15 == (415 ^ -416)) {
                        float var2 = stepToPitch(this.minStep);
                        var6 = 27961 ^ 1627153075 ^ var6;
                        var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -1825633470:
                              default:
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1825633470:
                                       default:
                                          float var3 = stepToPitch(this.maxStep);
                                          var6 = 1110 ^ 1112513842 ^ var6;
                                          var10001 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10001) {
                                                case -1825633470:
                                                default:
                                                   long var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1825633470:
                                                         default:
                                                            if (this.minStep == this.maxStep) {
                                                               var6 = 18113 ^ 1704320200 ^ var6;
                                                               var10001 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10001) {
                                                                     case -1825633470:
                                                                     default:
                                                                        while (true) {
                                                                           long var38;
                                                                           int var24 = (var38 = Ꮸ - (24092L ^ -2744225721381641128L)) == 0L
                                                                              ? 0
                                                                              : (var38 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (24092L ^ -2744225721381641128L)) {
                                                                              if (var24 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                 String var4 = formatPitch(var2) + "x";

                                                                                 while (true) {
                                                                                    long var39;
                                                                                    int var30 = (var39 = Ꮸ - (30043L ^ -7038528342412329941L)) == 0L
                                                                                       ? 0
                                                                                       : (var39 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (30043L ^ -7038528342412329941L)) {
                                                                                       if (var30 == (6078 ^ 6079)) {
                                                                                          var6 = qgomvyubnalkudav(var6, 1061026712 >>> "\u0000\u0000".length());
                                                                                          return var4;
                                                                                       }

                                                                                       int var31 = 18282 ^ -1496674932;
                                                                                    }
                                                                                 }
                                                                              }

                                                                              int var25 = 9776 ^ -1721248593;
                                                                           }
                                                                        }
                                                                     case -314167668:
                                                                        var10001 = 14268L ^ -7083807688388992300L;
                                                                        break;
                                                                     case 907971334:
                                                                        var10001 = -2136640063573423752L >>> "\u0000\u0000".length();
                                                                  }

                                                                  var10001 /= 17747L ^ 5761925583216172852L;
                                                               }
                                                            } else {
                                                               int var26 = 13210 ^ 1244762645;
                                                               var10002 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10002) {
                                                                     case -1825633470:
                                                                     default:
                                                                        var6 = qgomvyubnalkudav(var6, var26);
                                                                        var10001 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var10001) {
                                                                              case -1825633470:
                                                                              default:
                                                                                 while (true) {
                                                                                    long var40;
                                                                                    int var34 = (var40 = Ꮸ - (25027L ^ -1229172915770609583L)) == 0L
                                                                                       ? 0
                                                                                       : (var40 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (25027L ^ -1229172915770609583L)) {
                                                                                       if (var34 == (26911 ^ 26910)) {
                                                                                          String var28 = formatPitch(var3);
                                                                                          var10002 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var10002) {
                                                                                                case -1825633470:
                                                                                                default:
                                                                                                   String var41 = formatPitch(var2) + "-" + var28 + "x";
                                                                                                   var6 = 1355 ^ 543899691 ^ var6;
                                                                                                   return var41;
                                                                                                case 223427441:
                                                                                                   var10002 = (21163L ^ -8876416318886322319L)
                                                                                                      / (20380L ^ -4075084362961568049L);
                                                                                             }
                                                                                          }
                                                                                       }

                                                                                       int var35 = 11896 ^ 1760574460;
                                                                                    }
                                                                                 }
                                                                              case 221961111:
                                                                                 var10001 = (27815L ^ 1495055606277377421L) / (22554L ^ -1925344060517624658L);
                                                                           }
                                                                        }
                                                                     case -1536878428:
                                                                        var10002 = 7735L ^ 784225119858210963L;
                                                                        break;
                                                                     case 1055386992:
                                                                        var10002 = 22988L ^ -5767959937021247365L;
                                                                  }

                                                                  var10002 /= 12332L ^ -1538506281448846925L;
                                                               }
                                                            }
                                                         case -165441927:
                                                            var10002 = 7408L ^ -3043895081538041310L;
                                                            break;
                                                         case 1432872633:
                                                            var10002 = 23237L ^ -1996331850381867155L;
                                                      }

                                                      var10002 /= 296L ^ -444856180498303731L;
                                                   }
                                                case -297684139:
                                                   var10001 = 6649L ^ -6213601180303202903L;
                                                   break;
                                                case -210279595:
                                                   var10001 = 463398742549371272L >>> "\u0000\u0000".length();
                                                   break;
                                                case 580281618:
                                                   var10001 = 26185L ^ 5741123295256380538L;
                                             }

                                             var10001 /= 318L ^ -2584804982368287552L;
                                          }
                                       case -450838342:
                                          var10001 = 20404L ^ 4761529873834615594L;
                                          break;
                                       case 421544408:
                                          var10001 = 31931L ^ -5277524126411862254L;
                                          break;
                                       case 1091370211:
                                          var10001 = 24045L ^ 2907881580784573982L;
                                    }

                                    var10001 /= 21287L ^ -2139229366983970790L;
                                 }
                              case 954949864:
                                 var10001 = (22606L ^ -260265894471124854L) / (25323L ^ 8815822957698373345L);
                           }
                        }
                     }

                     int var16 = 12887 ^ -1188952436;
                  }
               }
            case 590699698:
               var10001 = -5601863966462453044L >>> "\u0000\u0000".length();
               break;
            case 1372136772:
               var10001 = 9289L ^ 8127969555345454731L;
         }

         var10001 /= 16362L ^ -2280754974621735425L;
      }
   }

   private void setFocusedStep(int var1, int var2) {
      int var5 = 29679 ^ 257720613 ^ 5601 ^ 1345399945 ^ 6481 ^ 1787760628 ^ var2;
      var5 = 17292 ^ 1778802468 ^ var5;

      while (true) {
         long var31;
         int var10001 = (var31 = Ꮸ - (18178L ^ 9000403773417911855L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
         if (Ꮸ != (18178L ^ 9000403773417911855L)) {
            if (var10001 == (14412 ^ -14413)) {
               int var3 = clampStep(var1);
               var5 = 9434 ^ 1937962924 ^ var5;

               while (true) {
                  long var32;
                  var10001 = (var32 = Ꮸ - (5628L ^ 6801280152769633987L)) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                  if (Ꮸ != (5628L ^ 6801280152769633987L)) {
                     if (var10001 == (11495 ^ -11496)) {
                        if (this.draggingMax) {
                           var5 = 29069 ^ 1722895982 ^ var5;

                           while (true) {
                              long var33;
                              int var10002 = (var33 = Ꮸ - (6493L ^ 3457433785085695732L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                              if (Ꮸ != (6493L ^ 3457433785085695732L)) {
                                 if (var10002 == (31986 ^ -31987)) {
                                    long var10003 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10003) {
                                          case -1849624811:
                                             var10003 = 1420L ^ 1940604805178247531L;
                                             break;
                                          case -1825633470:
                                          default:
                                             long var10004 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10004) {
                                                   case -1825633470:
                                                   default:
                                                      while (true) {
                                                         long var34;
                                                         int var27 = (var34 = Ꮸ - (4953L ^ -8325243598800223885L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                                         if (Ꮸ != (4953L ^ -8325243598800223885L)) {
                                                            if (var27 == (26012 ^ 26013)) {
                                                               this.setPitchSteps(
                                                                  this.minStep, Math.max(this.minStep, var3), -1807019504 >>> "\u0000\u0000".length()
                                                               );
                                                               var10001 = 12001 ^ 651862454;
                                                               long var19 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var19) {
                                                                     case -1825633470:
                                                                     default:
                                                                        var5 = qgomvyubnalkudav(var5, var10001);
                                                                        return;
                                                                     case -244563199:
                                                                        var19 = (32606L ^ -464998215015521063L) / (31556L ^ -4893509299664673608L);
                                                                  }
                                                               }
                                                            }

                                                            int var28 = 20413 ^ -1499587599;
                                                         }
                                                      }
                                                   case -1707807628:
                                                      var10004 = 31613L ^ -5778988829977886059L;
                                                      break;
                                                   case -925887964:
                                                      var10004 = 3422661775625465448L >>> "\u0000\u0000".length();
                                                      break;
                                                   case -305788712:
                                                      var10004 = 13171L ^ -8374334641431843967L;
                                                }

                                                var10004 /= 6109L ^ 7157769851142862739L;
                                             }
                                          case -704178926:
                                             var10003 = 15094L ^ 5636774599331578332L;
                                       }

                                       var10003 /= 14018L ^ 6910092418894674627L;
                                    }
                                 }

                                 var10002 = 28468 ^ 727742630;
                              }
                           }
                        } else {
                           var5 = 8071 ^ 1255728604 ^ var5;
                           long var20 = Ꮸ;

                           while (true) {
                              switch ((int)var20) {
                                 case -1825633470:
                                 default:
                                    var10001 = this.maxStep;

                                    while (true) {
                                       long var35;
                                       int var22 = (var35 = Ꮸ - (11101L ^ -254228733917949908L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                       if (Ꮸ != (11101L ^ -254228733917949908L)) {
                                          if (var22 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             var10001 = Math.min(var10001, var3);
                                             long var24 = Ꮸ;

                                             while (true) {
                                                long var25;
                                                switch ((int)var24) {
                                                   case -1825633470:
                                                   default:
                                                      while (true) {
                                                         long var36;
                                                         int var29 = (var36 = Ꮸ - (22934L ^ -2780940105162483780L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                                         if (Ꮸ != (22934L ^ -2780940105162483780L)) {
                                                            if (var29 == (11848 ^ 11849)) {
                                                               this.setPitchSteps(var10001, this.maxStep, -1807019504 >>> "\u0000\u0000".length());
                                                               var5 = 8362 ^ 179530309 ^ var5;
                                                               return;
                                                            }

                                                            var29 = 28419 ^ -1120801959;
                                                         }
                                                      }
                                                   case -740373884:
                                                      var25 = 12164L ^ -3225658479070985188L;
                                                      break;
                                                   case 1995269235:
                                                      var25 = 2121L ^ -3619726270210229943L;
                                                }

                                                var24 = var25 / (9374L ^ 3954272907756663914L);
                                             }
                                          }

                                          var22 = 5969 ^ -443583485;
                                       }
                                    }
                                 case -113009127:
                                    var20 = (3168L ^ 7890739272888777009L) / (-953846290073360464L >>> "\u0000\u0000".length());
                              }
                           }
                        }
                     }

                     var10001 = 27163 ^ -1156997340;
                  }
               }
            }

            var10001 = 18189 ^ 1776983484;
         }
      }
   }

   private void setPitchSteps(int var1, int var2, int var3) {
      int var7 = -1918826632 >>> "\u0000\u0000".length() ^ 17818 ^ 1609763254 ^ 4771 ^ 1787757574 ^ var3;
      var7 = -309487952 >>> "\u0000\u0000".length() ^ var7;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1825633470:
            default:
               int var4 = clampStep(var1);
               var7 = 32127 ^ 1909246960 ^ var7;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1825633470:
                     default:
                        while (true) {
                           long var49;
                           int var31 = (var49 = Ꮸ - (7506L ^ -6353222711459240996L)) == 0L ? 0 : (var49 < 0L ? -1 : 1);
                           if (Ꮸ != (7506L ^ -6353222711459240996L)) {
                              if (var31 == (4336 ^ 4337)) {
                                 int var5 = Math.max(var4, clampStep(var2));
                                 var7 = 27543 ^ 1757957095 ^ var7;
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1825633470:
                                       default:
                                          label307: {
                                             if (this.minStep == var4) {
                                                var7 ^= 30004 ^ 1349060489;
                                                var10001 = Ꮸ;

                                                label250:
                                                while (true) {
                                                   switch ((int)var10001) {
                                                      case -1825633470:
                                                      default:
                                                         if (this.maxStep == var5) {
                                                            var7 = -651614216 >>> "\u0000\u0000".length() ^ var7;
                                                            return;
                                                         }

                                                         label245:
                                                         while (true) {
                                                            var10001 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10001) {
                                                                  case -1825633470:
                                                                  default:
                                                                     switch (ewghpsnuxtikprom.intfxjihstfbuyra(var7)) {
                                                                        case 234911646:
                                                                           var7 ^= 28898 ^ 1446844491;
                                                                           break label307;
                                                                        case 532208101:
                                                                           continue label245;
                                                                        case 1120058159:
                                                                        default:
                                                                           break label250;
                                                                        case 1480411586:
                                                                           break label307;
                                                                     }
                                                                  case 878468157:
                                                                     var10001 = (9791L ^ 7900029453224487028L)
                                                                        / (6022802514528779124L >>> "\u0000\u0000".length());
                                                               }
                                                            }
                                                         }
                                                      case -787499601:
                                                         var10001 = (21627L ^ -5650726070840731181L) / (409L ^ -4273081534000825202L);
                                                   }
                                                }
                                             } else {
                                                label261:
                                                while (true) {
                                                   var10001 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10001) {
                                                         case -1825633470:
                                                         default:
                                                            switch (ewghpsnuxtikprom.intfxjihstfbuyra(var7)) {
                                                               case 28071769:
                                                                  var7 ^= 424699984 >>> "\u0000\u0000".length();
                                                                  break label307;
                                                               case 459699263:
                                                                  continue label261;
                                                               case 868088309:
                                                                  break label307;
                                                               case 1201746564:
                                                               default:
                                                                  break label261;
                                                            }
                                                         case -1110752280:
                                                            var10001 = 2892L ^ -746605987221917432L;
                                                            break;
                                                         case 219363325:
                                                            var10001 = 26520L ^ 6619223045781168145L;
                                                            break;
                                                         case 2111889288:
                                                            var10001 = 12407L ^ 4409456498000605841L;
                                                      }

                                                      var10001 /= 796L ^ 5506440562151079060L;
                                                   }
                                                }
                                             }

                                             long var10000 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10000) {
                                                   case -1825633470:
                                                   default:
                                                      RuntimeException var17 = new RuntimeException;
                                                      var10002 = Ꮸ;

                                                      while (true) {
                                                         var10002 = switch ((int)var10002) {
                                                            default -> {
                                                               var17./* $VF: Unable to resugar constructor */<init>();
                                                               throw var17;
                                                            }
                                                            case -536969817 -> 24240L ^ -4302921693132654958L;
                                                            case 1141604822 -> 10265L ^ 7204360733084692572L;
                                                         } / (24367L ^ 3035769919301525282L);
                                                      }
                                                   case 1643618546:
                                                      var10000 = (9149086770140188912L >>> "\u0000\u0000".length()) / (2605L ^ -2479433588171615058L);
                                                }
                                             }
                                          }

                                          while (true) {
                                             long var50;
                                             int var35 = (var50 = Ꮸ - (7293L ^ 5392150985740143972L)) == 0L ? 0 : (var50 < 0L ? -1 : 1);
                                             if (Ꮸ != (7293L ^ 5392150985740143972L)) {
                                                if (var35 == (30449 ^ -30450)) {
                                                   this.minStep = var4;
                                                   var7 = 13208 ^ 192096196 ^ var7;
                                                   var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1825633470:
                                                         default:
                                                            this.maxStep = var5;
                                                            var7 = 385994728 >>> "\u0000\u0000".length() ^ var7;

                                                            while (true) {
                                                               long var51;
                                                               int var39 = (var51 = Ꮸ - (2073967405252164928L >>> "\u0000\u0000".length())) == 0L
                                                                  ? 0
                                                                  : (var51 < 0L ? -1 : 1);
                                                               if (var39 != 0) {
                                                                  if (var39 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     this.updateMessage(26953 ^ 1656008918);
                                                                     var7 = 12650 ^ 1601574691 ^ var7;

                                                                     while (true) {
                                                                        long var52;
                                                                        int var18 = (var52 = Ꮸ - (-1857009165029345740L >>> "\u0000\u0000".length())) == 0L
                                                                           ? 0
                                                                           : (var52 < 0L ? -1 : 1);
                                                                        if (var18 != 0) {
                                                                           if (var18 == (22257 ^ -22258)) {
                                                                              SliderTickSound.play();
                                                                              var7 = 19867 ^ 1365806469 ^ var7;

                                                                              while (true) {
                                                                                 long var53;
                                                                                 int var27 = (var53 = Ꮸ - (21203L ^ -1751135670828753556L)) == 0L
                                                                                    ? 0
                                                                                    : (var53 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (21203L ^ -1751135670828753556L)) {
                                                                                    if (var27 == (13442 ^ 13443)) {
                                                                                       BiConsumer var20 = this.onChange;

                                                                                       while (true) {
                                                                                          long var54;
                                                                                          int var41 = (var54 = Ꮸ - (29270L ^ -7609280782060256602L)) == 0L
                                                                                             ? 0
                                                                                             : (var54 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (29270L ^ -7609280782060256602L)) {
                                                                                             if (var41
                                                                                                == "\u0000\u0000\u0000\u0000".length()
                                                                                                   >>> "\u0000\u0000".length()) {
                                                                                                float var29 = stepToPitch(var4);
                                                                                                var10002 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10002) {
                                                                                                      case -1986905558:
                                                                                                         var10002 = (21567L ^ 6124142253956435297L)
                                                                                                            / (21672L ^ -2987412137805363130L);
                                                                                                         break;
                                                                                                      case -1825633470:
                                                                                                      default:
                                                                                                         Float var30 = var29;
                                                                                                         long var10003 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var10003) {
                                                                                                               case -1957830761:
                                                                                                                  var10003 = (12721L ^ -143579091635878104L)
                                                                                                                     / (23726L ^ -5920495999674287332L);
                                                                                                                  break;
                                                                                                               case -1825633470:
                                                                                                               default:
                                                                                                                  float var44 = stepToPitch(var5);
                                                                                                                  var10003 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var10003) {
                                                                                                                        case -1825633470:
                                                                                                                        default:
                                                                                                                           Float var45 = var44;
                                                                                                                           var10003 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var10003) {
                                                                                                                                 case -1825633470:
                                                                                                                                 default:
                                                                                                                                    var20.accept(var30, var45);
                                                                                                                                    var7 = 5042
                                                                                                                                       ^ 1279245802
                                                                                                                                       ^ var7;
                                                                                                                                    return;
                                                                                                                                 case -265368025:
                                                                                                                                    var10003 = 23873L
                                                                                                                                       ^ -3740634861801773022L;
                                                                                                                                    break;
                                                                                                                                 case 835812587:
                                                                                                                                    var10003 = 2549L
                                                                                                                                       ^ 1760074747918340399L;
                                                                                                                              }

                                                                                                                              var10003 /= 24672L
                                                                                                                                 ^ 7066514749262696071L;
                                                                                                                           }
                                                                                                                        case -1641456027:
                                                                                                                           var10003 = (
                                                                                                                                 -966126243624799636L
                                                                                                                                    >>> "\u0000\u0000".length()
                                                                                                                              )
                                                                                                                              / (23526L ^ 1525195470401595542L);
                                                                                                                     }
                                                                                                                  }
                                                                                                            }
                                                                                                         }
                                                                                                   }
                                                                                                }
                                                                                             }

                                                                                             int var42 = 20026 ^ 2008490127;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    int var28 = 29342 ^ -1467742967;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var18 = 17524 ^ 1947459152;
                                                                        }
                                                                     }
                                                                  }

                                                                  int var40 = 5411 ^ -681458499;
                                                               }
                                                            }
                                                         case 200496856:
                                                            var10002 = 181L ^ 8258508516449147834L;
                                                            break;
                                                         case 1583903621:
                                                            var10002 = 18980L ^ 8990101684818535474L;
                                                      }

                                                      var10002 /= 29366L ^ -5660549613147929412L;
                                                   }
                                                }

                                                int var36 = 9172 ^ -1515003958;
                                             }
                                          }
                                       case 463589568:
                                          var10001 = (5959L ^ -9193291865000954610L) / (23800L ^ -2301618660219971391L);
                                    }
                                 }
                              }

                              int var32 = 23964 ^ 2077156727;
                           }
                        }
                     case 1506157205:
                        var10002 = (4256L ^ -2125405280041017249L) / (3955L ^ -3938839070592151707L);
                  }
               }
            case 1654669290:
               var10001 = 24543L ^ -8727936349697144120L;
               break;
            case 1761538722:
               var10001 = -2522767505828111488L >>> "\u0000\u0000".length();
         }

         var10001 /= 3009L ^ 1114305021873458589L;
      }
   }

   @Override
   public boolean keyPressed(class_11908 var1, int var2) {
      int var5 = 32724 ^ 966921173 ^ 517388764 >>> "\u0000\u0000".length() ^ 12472 ^ 1787766301 ^ var2;
      var5 = 12963 ^ 1040453864 ^ var5;

      while (true) {
         long var28;
         int var10001 = (var28 = Ꮸ - (28503L ^ -6259280856487352827L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
         if (Ꮸ != (28503L ^ -6259280856487352827L)) {
            if (var10001 == (9179 ^ 9178)) {
               if (this.field_22763) {
                  var5 = 1046478756 >>> "\u0000\u0000".length() ^ var5;
                  long var17 = Ꮸ;

                  label141:
                  while (true) {
                     switch ((int)var17) {
                        case -2139948551:
                           var17 = (16333L ^ -1017540508587881817L) / (31649L ^ -1555644342632034659L);
                           break;
                        case -1825633470:
                        default:
                           if (var1.comp_4795() == 172 >>> "\u0000\u0000".length()) {
                              var5 = 18312 ^ 128991463 ^ var5;
                              long var19 = Ꮸ;

                              while (true) {
                                 switch ((int)var19) {
                                    case -1825633470:
                                    default:
                                       int var3;
                                       if (!this.draggingMax) {
                                          var5 = -112805184 >>> "\u0000\u0000".length() ^ var5;
                                          var3 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
                                          var5 = 13613 ^ 705136949 ^ var5;
                                       } else {
                                          label113:
                                          while (true) {
                                             long var29;
                                             var10001 = (var29 = Ꮸ - (21722L ^ -4944470310246382888L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                             if (Ꮸ != (21722L ^ -4944470310246382888L)) {
                                                if (var10001 == (11131 ^ 11130)) {
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                                      case 141127885:
                                                         var5 ^= -1806158076 >>> "\u0000\u0000".length();
                                                      case 1318002839:
                                                         var3 = "".length() >>> "\u0000\u0000".length();
                                                         var5 = -989823580 >>> "\u0000\u0000".length() ^ var5;
                                                         break label113;
                                                      case 1393550495:
                                                         break;
                                                      case 1701616558:
                                                      default:
                                                         while (true) {
                                                            long var30;
                                                            int var10000 = (var30 = Ꮸ - (2860L ^ -8741038704304595334L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                                                            if (Ꮸ != (2860L ^ -8741038704304595334L)) {
                                                               if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                  IOException var15 = new IOException;

                                                                  while (true) {
                                                                     long var31;
                                                                     int var23 = (var31 = Ꮸ - (18047L ^ 5162256006698627871L)) == 0L
                                                                        ? 0
                                                                        : (var31 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (18047L ^ 5162256006698627871L)) {
                                                                        if (var23 == (2311 ^ -2312)) {
                                                                           var15./* $VF: Unable to resugar constructor */<init>();
                                                                           throw var15;
                                                                        }

                                                                        var23 = 2704 ^ 662454775;
                                                                     }
                                                                  }
                                                               }

                                                               var10000 = 30282 ^ 1332989427;
                                                            }
                                                         }
                                                   }
                                                } else {
                                                   var10001 = 30070 ^ -815988658;
                                                }
                                             }
                                          }
                                       }

                                       while (true) {
                                          long var32;
                                          int var25 = (var32 = Ꮸ - (728L ^ 6689169009891355687L)) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                                          if (Ꮸ != (728L ^ 6689169009891355687L)) {
                                             if (var25 == (30415 ^ -30416)) {
                                                this.draggingMax = (boolean)var3;
                                                var5 = -1485833352 >>> "\u0000\u0000".length() ^ var5;
                                                return (boolean)("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                             }

                                             var25 = 18396 ^ -853098239;
                                          }
                                       }
                                    case 1942247293:
                                       var19 = (10462L ^ 8185676888844896873L) / (26160L ^ -4663145933273253954L);
                                 }
                              }
                           }

                           var10001 = 26166 ^ 1465750299;
                           long var10002 = Ꮸ;

                           while (true) {
                              switch ((int)var10002) {
                                 case -1825633470:
                                 default:
                                    var5 = qgomvyubnalkudav(var5, var10001);
                                    break label141;
                                 case 385628873:
                                    var10002 = 918L ^ -1824667471673490952L;
                                    break;
                                 case 1824325219:
                                    var10002 = 10460L ^ 5047178071955164887L;
                              }

                              var10002 /= 7046L ^ -1758220650725511861L;
                           }
                     }
                  }
               } else {
                  var5 = 7494 ^ 1489639298 ^ var5;
               }

               while (true) {
                  long var33;
                  int var10003 = (var33 = Ꮸ - (19726L ^ -5792358526735414854L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                  if (Ꮸ != (19726L ^ -5792358526735414854L)) {
                     if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        return super.keyPressed(var1, 30450 ^ 1847782034);
                     }

                     var10003 = 19869 ^ 610996524;
                  }
               }
            }

            var10001 = 29833 ^ 2011962210;
         }
      }
   }

   @Override
   protected void method_25349(class_11909 var1, double var2, double var4) {
      int var9 = 9356 ^ 1248829524 ^ 17039 ^ 1248701330 ^ 30755 ^ 1787784838;
      var9 = 28867 ^ 1275000948 ^ var9;

      while (true) {
         long var36;
         int var10001 = (var36 = Ꮸ - (24377L ^ 855258210207413687L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
         if (Ꮸ != (24377L ^ 855258210207413687L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               if (!this.field_22763) {
                  var9 = 20935 ^ 80600048 ^ var9;
                  return;
               }

               var9 = 24305 ^ 500166855 ^ var9;

               while (true) {
                  long var37;
                  var10001 = (var37 = Ꮸ - (26252L ^ -6268166621405609510L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                  if (Ꮸ != (26252L ^ -6268166621405609510L)) {
                     if (var10001 == (22710 ^ 22711)) {
                        while (true) {
                           long var38;
                           int var10002 = (var38 = Ꮸ - (28481L ^ -6536885832011723973L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                           if (Ꮸ != (28481L ^ -6536885832011723973L)) {
                              if (var10002 == (10513 ^ 10512)) {
                                 if (this.minStep != this.maxStep) {
                                    var9 = -854997528 >>> "\u0000\u0000".length() ^ var9;
                                 } else {
                                    var9 = 18784 ^ 1026760167 ^ var9;
                                    int var6;
                                    if (var2 >= 0.0) {
                                       var9 = 13901 ^ 158470520 ^ var9;
                                       var6 = 21920 ^ 21921;

                                       label143:
                                       while (true) {
                                          long var23 = Ꮸ;

                                          while (true) {
                                             long var24;
                                             switch ((int)var23) {
                                                case -1966756668:
                                                   var24 = 23998L ^ 8575375088712008894L;
                                                   break;
                                                case -1825633470:
                                                default:
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var9)) {
                                                      case 23757117:
                                                         var9 ^= -1081858656 >>> "\u0000\u0000".length();
                                                      case 254074265:
                                                         break label143;
                                                      case 313117729:
                                                         continue label143;
                                                      case 981196225:
                                                      default:
                                                         while (true) {
                                                            long var42;
                                                            int var10000 = (var42 = Ꮸ - (28758L ^ -3148291862332324774L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                                            if (Ꮸ != (28758L ^ -3148291862332324774L)) {
                                                               if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                  RuntimeException var19 = new RuntimeException;
                                                                  long var26 = Ꮸ;

                                                                  while (true) {
                                                                     var26 = switch ((int)var26) {
                                                                        default -> {
                                                                           var19./* $VF: Unable to resugar constructor */<init>();
                                                                           throw var19;
                                                                        }
                                                                        case -1190543104 -> 27710L ^ 9151969036140489274L;
                                                                        case -1106634189 -> 11322L ^ -3701785800568451468L;
                                                                        case -8684769 -> 4210L ^ 9011399575465982771L;
                                                                     } / (-2858094934829406740L >>> "\u0000\u0000".length());
                                                                  }
                                                               }

                                                               var10000 = 4903 ^ -964708290;
                                                            }
                                                         }
                                                   }
                                                case -710293750:
                                                   var24 = -5951891512304294392L >>> "\u0000\u0000".length();
                                                   break;
                                                case -528932073:
                                                   var24 = 3926L ^ 5734327892576893912L;
                                             }

                                             var23 = var24 / (26427L ^ 2551192155091313605L);
                                          }
                                       }
                                    } else {
                                       while (true) {
                                          long var39;
                                          var10002 = (var39 = Ꮸ - (32741L ^ 7341169085259398492L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                          if (Ꮸ != (32741L ^ 7341169085259398492L)) {
                                             if (var10002 == (27305 ^ -27306)) {
                                                var9 = qgomvyubnalkudav(var9, -1692335056 >>> "\u0000\u0000".length());
                                                var6 = "".length() >>> "\u0000\u0000".length();
                                                var9 = 24686 ^ 5967679 ^ var9;
                                                break;
                                             }

                                             var10002 = 9799 ^ 701926374;
                                          }
                                       }
                                    }

                                    while (true) {
                                       long var40;
                                       var10002 = (var40 = Ꮸ - (16616L ^ 8410083744461102619L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                       if (Ꮸ != (16616L ^ 8410083744461102619L)) {
                                          if (var10002 == (9211 ^ -9212)) {
                                             this.draggingMax = (boolean)var6;
                                             var9 = 15861 ^ 685913685 ^ var9;
                                             break;
                                          }

                                          var10002 = 21076 ^ 1358393622;
                                       }
                                    }
                                 }

                                 long var32 = Ꮸ;

                                 while (true) {
                                    long var33;
                                    switch ((int)var32) {
                                       case -1825633470:
                                       default:
                                          while (true) {
                                             long var41;
                                             var10002 = (var41 = Ꮸ - (24136L ^ -6295148176214407692L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                                             if (Ꮸ != (24136L ^ -6295148176214407692L)) {
                                                if (var10002 == (3798 ^ 3799)) {
                                                   this.updateFromMouse(var1.comp_4798());
                                                   var9 = -917441176 >>> "\u0000\u0000".length() ^ var9;
                                                   return;
                                                }

                                                var10002 = 29030 ^ 1116416121;
                                             }
                                          }
                                       case -1121167358:
                                          var33 = 9894L ^ 5738281123515031636L;
                                          break;
                                       case 369867787:
                                          var33 = 19148L ^ -7849437616181340182L;
                                          break;
                                       case 1126044001:
                                          var33 = -4659618766942400604L >>> "\u0000\u0000".length();
                                    }

                                    var32 = var33 / (5022L ^ 4787094127075809632L);
                                 }
                              }

                              var10002 = 27398 ^ -1824126310;
                           }
                        }
                     }

                     var10001 = 28194 ^ -1077062364;
                  }
               }
            }

            var10001 = 29695 ^ 173051358;
         }
      }
   }

   @Override
   protected void selectHandle(double var1) {
      int var5 = 28666 ^ 1226445886 ^ 425434828 >>> "\u0000\u0000".length() ^ 31094 ^ 1787785171;
      var5 = 1297801532 >>> "\u0000\u0000".length() ^ var5;

      while (true) {
         long var9;
         int var10004 = (var9 = Ꮸ - (2223L ^ 1851196878826253702L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (2223L ^ 1851196878826253702L)) {
            if (var10004 == (10445 ^ 10444)) {
               boolean var10001 = this.isCloserToMax(var1, 27814 ^ 2114681539);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1825633470:
                     default:
                        this.draggingMax = var10001;
                        var5 = -1574052504 >>> "\u0000\u0000".length() ^ var5;
                        return;
                     case 1499433945:
                        var10002 = (3991L ^ 4931868470799278652L) / (-2860966009923915536L >>> "\u0000\u0000".length());
                  }
               }
            }

            var10004 = 25520 ^ -1033719563;
         }
      }
   }

   private static int pitchToStep(float var0) {
      int var4 = -487113360 >>> "\u0000\u0000".length() ^ 26788 ^ 1914226228 ^ -66945760 >>> "\u0000\u0000".length();
      var4 = 23853 ^ 1189984605 ^ var4;
      var4 = 16813 ^ 1868091160 ^ var4;

      while (true) {
         long var12;
         int var10003 = (var12 = Ꮸ - (2986L ^ -3320480351997273392L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
         if (Ꮸ != (2986L ^ -3320480351997273392L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var13;
                  int var10002 = (var13 = Ꮸ - (29807L ^ 5260685716180203284L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                  if (Ꮸ != (29807L ^ 5260685716180203284L)) {
                     if (var10002 == (18766 ^ -18767)) {
                        float var10000 = Math.max(0.0F, Math.min(2.0F, var0)) * 10.0F;
                        long var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -1825633470:
                              default:
                                 int var7 = Math.round(var10000);
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1825633470:
                                       default:
                                          return clampStep(var7);
                                       case 2086978061:
                                          var10001 = (7400L ^ 8245181040535337489L) / (15624L ^ -6664405017340334189L);
                                    }
                                 }
                              case -1102059172:
                                 var10001 = 9160L ^ 6269558848974909775L;
                                 break;
                              case -783338666:
                                 var10001 = 26055L ^ -3952480909598308291L;
                                 break;
                              case 1279247534:
                                 var10001 = 553937792980041044L >>> "\u0000\u0000".length();
                           }

                           var10001 /= 32384L ^ -1370308326500618562L;
                        }
                     }

                     var10002 = 9092 ^ -1987715087;
                  }
               }
            }

            var10003 = 17648 ^ 635623427;
         }
      }
   }

   private static int clampStep(int var0) {
      int var3 = 7983 ^ 277605120 ^ 31094 ^ 1911267753 ^ -66945760 >>> "\u0000\u0000".length();
      var3 = 2077 ^ 1229248284 ^ var3;

      while (true) {
         long var7;
         int var10003 = (var7 = Ꮸ - (3286L ^ -1861754052070450984L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (3286L ^ -1861754052070450984L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var8;
                  int var10002 = (var8 = Ꮸ - (-4544128869523001912L >>> "\u0000\u0000".length())) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (var10002 != 0) {
                     if (var10002 == (2846 ^ -2847)) {
                        return Math.max(
                           "".length() >>> "\u0000\u0000".length(),
                           Math.min(
                              "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length(),
                              var0
                           )
                        );
                     }

                     var10002 = 22830 ^ 307896936;
                  }
               }
            }

            var10003 = 7997 ^ 1248241828;
         }
      }
   }

   static {
      while (true) {
         long var15;
         int var10000 = (var15 = Ꮸ - (2916L ^ 6216953707913486855L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
         if (Ꮸ != (2916L ^ 6216953707913486855L)) {
            if (var10000 == (19677 ^ -19678)) {
               while (true) {
                  long var16;
                  int var10001 = (var16 = Ꮸ - (19445L ^ 4825496383976246639L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                  if (Ꮸ != (19445L ^ 4825496383976246639L)) {
                     if (var10001 == (22759 ^ -22760)) {
                        lqkljrjfxa = ayffjionsouwyng();

                        while (true) {
                           long var17;
                           var10000 = (var17 = Ꮸ - (17077L ^ 6630278899492595320L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                           if (Ꮸ != (17077L ^ 6630278899492595320L)) {
                              if (var10000 == (22363 ^ -22364)) {
                                 Random var7 = new Random;

                                 while (true) {
                                    long var18;
                                    int var10003 = (var18 = Ꮸ - (23459L ^ -94955871811020933L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                                    if (Ꮸ != (23459L ^ -94955871811020933L)) {
                                       if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          var7./* $VF: Unable to resugar constructor */<init>(7499284065908534016L >>> "\u0000\u0000".length());

                                          while (true) {
                                             long var19;
                                             var10001 = (var19 = Ꮸ - (16283L ^ -6839352732400431510L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                             if (Ꮸ != (16283L ^ -6839352732400431510L)) {
                                                if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   int var3 = var7.nextInt();
                                                   var10000 = 31358 ^ -2085877021 ^ var3;
                                                   long var12 = Ꮸ;

                                                   while (true) {
                                                      long var13;
                                                      switch ((int)var12) {
                                                         case -1825633470:
                                                         default:
                                                            BpyLwJZWDy = var10000;
                                                            return;
                                                         case -204489343:
                                                            var13 = 18753L ^ 4769389264015960257L;
                                                            break;
                                                         case 1270531640:
                                                            var13 = 16199L ^ -4411322582115096734L;
                                                      }

                                                      var12 = var13 / (6779L ^ -1658074615578429440L);
                                                   }
                                                }

                                                var10001 = 18993 ^ -2122829257;
                                             }
                                          }
                                       }

                                       var10003 = 20918 ^ 874411400;
                                    }
                                 }
                              }

                              var10000 = 30073 ^ 1654980061;
                           }
                        }
                     }

                     var10001 = 9601 ^ -1385474865;
                  }
               }
            }

            var10000 = 12943 ^ 29224855;
         }
      }
   }

   @Override
   protected void updateFromMouse(double var1) {
      int var5 = 23822 ^ 625892823 ^ 11280 ^ 1481290856 ^ 21777 ^ 1787773876;
      var5 = 18976 ^ 1813853698 ^ var5;
      int var10003 = 16932 ^ 892994689;
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -1825633470:
            default:
               while (true) {
                  long var12;
                  int var10002 = (var12 = Ꮸ - (14772L ^ 6923499212988506983L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                  if (Ꮸ != (14772L ^ 6923499212988506983L)) {
                     if (var10002 == (14365 ^ -14366)) {
                        int var10001 = (int)Math.round(this.mouseProgress(var1, var10003) * 20.0);
                        var10002 = 1413 ^ 1813991550;
                        long var10 = Ꮸ;

                        while (true) {
                           long var11;
                           switch ((int)var10) {
                              case -1985468127:
                                 var11 = 16236L ^ -4280613335460621173L;
                                 break;
                              case -1825633470:
                              default:
                                 this.setFocusedStep(var10001, var10002);
                                 var5 = 31779 ^ 1364332725 ^ var5;
                                 return;
                              case 2074069149:
                                 var11 = 15703L ^ -8275627011985244753L;
                           }

                           var10 = var11 / (6083L ^ 6669313778671107844L);
                        }
                     }

                     var10002 = 24833 ^ -1448085974;
                  }
               }
            case -51454285:
               var10004 = (18641L ^ 5996574281781807724L) / (-3093780461083704840L >>> "\u0000\u0000".length());
         }
      }
   }

   private static byte[] uhnpxyggxlybpby() {
      byte[] var10000 = new byte[8808 ^ 8802];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)(18966 ^ -19033);
      var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(11827 ^ -11902);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(380 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(472
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()] = (byte)(22966 ^ 22965);
      var10000[16850 ^ 16855] = (byte)(9020 ^ 9020);
      var10000[17231 ^ 17225] = (byte)(12970 ^ 13042);
      var10000[29707 ^ 29708] = (byte)(240 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(30017 ^ 29958);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(364 >>> "\u0000\u0000".length());
      return var10000;
   }

   private boolean isCloserToMax(double var1, int var3) {
      int var11 = 26642 ^ 1684071079 ^ 6244 ^ 492039966 ^ 29841 ^ 1787781684 ^ var3;
      var11 = 31789 ^ 1243547167 ^ var11;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1825633470:
            default:
               float var8 = this.minStep / 20.0F;

               while (true) {
                  long var61;
                  int var10000 = (var61 = Ꮸ - (20611L ^ -8291803092897747744L)) == 0L ? 0 : (var61 < 0L ? -1 : 1);
                  if (Ꮸ != (20611L ^ -8291803092897747744L)) {
                     if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        ConfigSliderTemplate var25 = ConfigUi.SLIDER_TEMPLATE;

                        while (true) {
                           long var62;
                           int var10002 = (var62 = Ꮸ - (5411L ^ -5880291861431576370L)) == 0L ? 0 : (var62 < 0L ? -1 : 1);
                           if (Ꮸ != (5411L ^ -5880291861431576370L)) {
                              if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 int var35 = this.method_46426();
                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case -1825633470:
                                       default:
                                          while (true) {
                                             long var63;
                                             int var10005 = (var63 = Ꮸ - (12543L ^ -3035731016027854003L)) == 0L ? 0 : (var63 < 0L ? -1 : 1);
                                             if (Ꮸ != (12543L ^ -3035731016027854003L)) {
                                                if (var10005 == (5595 ^ 5594)) {
                                                   int var4 = var25.handleX(var35, this.method_25368(), var8, 17963 ^ 1768406373);
                                                   var11 = 8752 ^ 1141161171 ^ var11;

                                                   while (true) {
                                                      long var64;
                                                      int var36 = (var64 = Ꮸ - (31131L ^ 5003913922833207995L)) == 0L ? 0 : (var64 < 0L ? -1 : 1);
                                                      if (Ꮸ != (31131L ^ 5003913922833207995L)) {
                                                         if (var36 == (24079 ^ -24080)) {
                                                            float var9 = this.maxStep / 20.0F;

                                                            while (true) {
                                                               long var65;
                                                               var10000 = (var65 = Ꮸ - (5082L ^ 7455551741556839398L)) == 0L ? 0 : (var65 < 0L ? -1 : 1);
                                                               if (Ꮸ != (5082L ^ 7455551741556839398L)) {
                                                                  if (var10000 == (27553 ^ -27554)) {
                                                                     ConfigSliderTemplate var28 = ConfigUi.SLIDER_TEMPLATE;

                                                                     while (true) {
                                                                        long var66;
                                                                        var10002 = (var66 = Ꮸ - (15424L ^ -4552763137104098613L)) == 0L
                                                                           ? 0
                                                                           : (var66 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (15424L ^ -4552763137104098613L)) {
                                                                           if (var10002 == (25916 ^ 25917)) {
                                                                              while (true) {
                                                                                 long var67;
                                                                                 int var56 = (var67 = Ꮸ - (638265111309894020L >>> "\u0000\u0000".length()))
                                                                                       == 0L
                                                                                    ? 0
                                                                                    : (var67 < 0L ? -1 : 1);
                                                                                 if (var56 != 0) {
                                                                                    if (var56
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       while (true) {
                                                                                          long var68;
                                                                                          var10005 = (var68 = Ꮸ - (8270L ^ -813038193780284343L)) == 0L
                                                                                             ? 0
                                                                                             : (var68 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (8270L ^ -813038193780284343L)) {
                                                                                             if (var10005
                                                                                                == "\u0000\u0000\u0000\u0000".length()
                                                                                                   >>> "\u0000\u0000".length()) {
                                                                                                int var5 = var28.handleX(
                                                                                                   this.method_46426(),
                                                                                                   this.method_25368(),
                                                                                                   var9,
                                                                                                   23782 ^ 1768400808
                                                                                                );
                                                                                                var11 = 1458729668 >>> "\u0000\u0000".length() ^ var11;
                                                                                                var10001 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10001) {
                                                                                                      case -1825633470:
                                                                                                      default:
                                                                                                         var10000 = this.minStep;

                                                                                                         while (true) {
                                                                                                            long var69;
                                                                                                            var10002 = (
                                                                                                                     var69 = Ꮸ
                                                                                                                        - (
                                                                                                                           1580045771883851620L
                                                                                                                              >>> "\u0000\u0000".length()
                                                                                                                        )
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var69 < 0L ? -1 : 1);
                                                                                                            if (var10002 != 0) {
                                                                                                               if (var10002 == (30458 ^ 30459)) {
                                                                                                                  label341: {
                                                                                                                     if (var10000 == this.maxStep) {
                                                                                                                        var11 = 2125 ^ 1244119907 ^ var11;
                                                                                                                        if (!(var1 > var5)) {
                                                                                                                           var11 = 13751 ^ 2082893426 ^ var11;
                                                                                                                           int var73 = "".length()
                                                                                                                              >>> "\u0000\u0000".length();
                                                                                                                           var11 = 31003 ^ 1174055337 ^ var11;
                                                                                                                           return (boolean)var73;
                                                                                                                        }

                                                                                                                        var11 = 23910 ^ 939910811 ^ var11;
                                                                                                                        int var6 = 27741 ^ 27740;

                                                                                                                        label208:
                                                                                                                        while (true) {
                                                                                                                           var10001 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var10001) {
                                                                                                                                 case -1825633470:
                                                                                                                                 default:
                                                                                                                                    switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                       var11
                                                                                                                                    )) {
                                                                                                                                       case 66013778:
                                                                                                                                          var11 = 124043816
                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                   .length()
                                                                                                                                             ^ var11;
                                                                                                                                          return (boolean)var6;
                                                                                                                                       case 96988778:
                                                                                                                                          continue label208;
                                                                                                                                       case 897745826:
                                                                                                                                          return (boolean)var6;
                                                                                                                                       case 1756081270:
                                                                                                                                       default:
                                                                                                                                          break label208;
                                                                                                                                    }
                                                                                                                                 case -414067803:
                                                                                                                                    var10001 = (
                                                                                                                                          524L
                                                                                                                                             ^ -1880844700797784006L
                                                                                                                                       )
                                                                                                                                       / (
                                                                                                                                          2708880294331091172L
                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                .length()
                                                                                                                                       );
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }
                                                                                                                     } else {
                                                                                                                        label218:
                                                                                                                        while (true) {
                                                                                                                           var10001 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var10001) {
                                                                                                                                 case -1827758698:
                                                                                                                                    var10001 = 4231519452980856432L
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length();
                                                                                                                                    break;
                                                                                                                                 case -1825633470:
                                                                                                                                 default:
                                                                                                                                    switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                       var11
                                                                                                                                    )) {
                                                                                                                                       case 79658135:
                                                                                                                                          var11 ^= 30360
                                                                                                                                             ^ 1421458256;
                                                                                                                                          break label341;
                                                                                                                                       case 342263880:
                                                                                                                                          continue label218;
                                                                                                                                       case 1068149767:
                                                                                                                                       default:
                                                                                                                                          break label218;
                                                                                                                                       case 1959742455:
                                                                                                                                          break label341;
                                                                                                                                    }
                                                                                                                                 case -86288982:
                                                                                                                                    var10001 = 27358L
                                                                                                                                       ^ -3295802883342453310L;
                                                                                                                                    break;
                                                                                                                                 case 492434739:
                                                                                                                                    var10001 = 20399L
                                                                                                                                       ^ -3030515384986782955L;
                                                                                                                              }

                                                                                                                              var10001 /= 10211L
                                                                                                                                 ^ 3984465863570047778L;
                                                                                                                           }
                                                                                                                        }
                                                                                                                     }

                                                                                                                     while (true) {
                                                                                                                        long var70;
                                                                                                                        var10000 = (
                                                                                                                                 var70 = Ꮸ
                                                                                                                                    - (
                                                                                                                                       31461L
                                                                                                                                          ^ -1744496328755716754L
                                                                                                                                    )
                                                                                                                              )
                                                                                                                              == 0L
                                                                                                                           ? 0
                                                                                                                           : (var70 < 0L ? -1 : 1);
                                                                                                                        if (Ꮸ
                                                                                                                           != (31461L ^ -1744496328755716754L)) {
                                                                                                                           if (var10000
                                                                                                                              == "\u0000\u0000\u0000\u0000"
                                                                                                                                    .length()
                                                                                                                                 >>> "\u0000\u0000".length()) {
                                                                                                                              RuntimeException var34 = new RuntimeException;

                                                                                                                              while (true) {
                                                                                                                                 long var71;
                                                                                                                                 var10002 = (
                                                                                                                                          var71 = Ꮸ
                                                                                                                                             - (
                                                                                                                                                8975L
                                                                                                                                                   ^ 5828510127319324533L
                                                                                                                                             )
                                                                                                                                       )
                                                                                                                                       == 0L
                                                                                                                                    ? 0
                                                                                                                                    : (var71 < 0L ? -1 : 1);
                                                                                                                                 if (Ꮸ
                                                                                                                                    != (
                                                                                                                                       8975L
                                                                                                                                          ^ 5828510127319324533L
                                                                                                                                    )) {
                                                                                                                                    if (var10002
                                                                                                                                       == (20611 ^ -20612)) {
                                                                                                                                       var34./* $VF: Unable to resugar constructor */<init>();
                                                                                                                                       throw var34;
                                                                                                                                    }

                                                                                                                                    var10002 = 10552
                                                                                                                                       ^ 1696421414;
                                                                                                                                 }
                                                                                                                              }
                                                                                                                           }

                                                                                                                           var10000 = 11944 ^ -596129390;
                                                                                                                        }
                                                                                                                     }
                                                                                                                  }

                                                                                                                  double var30 = var1 - var5;
                                                                                                                  var10001 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var10001) {
                                                                                                                        case -1825633470:
                                                                                                                        default:
                                                                                                                           double var31 = Math.abs(var30);
                                                                                                                           double var43 = var1 - var4;
                                                                                                                           long var50 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              long var51;
                                                                                                                              switch ((int)var50) {
                                                                                                                                 case -1825633470:
                                                                                                                                 default:
                                                                                                                                    int var7;
                                                                                                                                    if (var31
                                                                                                                                       <= Math.abs(var43)) {
                                                                                                                                       var11 = 13507
                                                                                                                                          ^ 1705739411
                                                                                                                                          ^ var11;
                                                                                                                                       var7 = 10539 ^ 10538;

                                                                                                                                       while (true) {
                                                                                                                                          long var72;
                                                                                                                                          var10002 = (
                                                                                                                                                   var72 = Ꮸ
                                                                                                                                                      - (
                                                                                                                                                         4509L
                                                                                                                                                            ^ -7402199666644004257L
                                                                                                                                                      )
                                                                                                                                                )
                                                                                                                                                == 0L
                                                                                                                                             ? 0
                                                                                                                                             : (
                                                                                                                                                var72 < 0L
                                                                                                                                                   ? -1
                                                                                                                                                   : 1
                                                                                                                                             );
                                                                                                                                          if (Ꮸ
                                                                                                                                             != (
                                                                                                                                                4509L
                                                                                                                                                   ^ -7402199666644004257L
                                                                                                                                             )) {
                                                                                                                                             if (var10002
                                                                                                                                                == "\u0000\u0000\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                )
                                                                                                                                              {
                                                                                                                                                var11 = qgomvyubnalkudav(
                                                                                                                                                   var11,
                                                                                                                                                   -548021176
                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                         .length()
                                                                                                                                                );
                                                                                                                                                break;
                                                                                                                                             }

                                                                                                                                             var10002 = 22990
                                                                                                                                                ^ -1621443944;
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                    } else {
                                                                                                                                       var11 = 14548
                                                                                                                                          ^ 1498297334
                                                                                                                                          ^ var11;
                                                                                                                                       var7 = "".length()
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length();
                                                                                                                                       var11 = 20688
                                                                                                                                          ^ 187735216
                                                                                                                                          ^ var11;
                                                                                                                                    }

                                                                                                                                    return (boolean)var7;
                                                                                                                                 case -1698350593:
                                                                                                                                    var51 = 21255L
                                                                                                                                       ^ 3670460518578607681L;
                                                                                                                                    break;
                                                                                                                                 case 963122782:
                                                                                                                                    var51 = -3126060616476075796L
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length();
                                                                                                                                    break;
                                                                                                                                 case 1219795613:
                                                                                                                                    var51 = 23858L
                                                                                                                                       ^ -4983421341984421967L;
                                                                                                                              }

                                                                                                                              var50 = var51
                                                                                                                                 / (
                                                                                                                                    27948L
                                                                                                                                       ^ 2845846189314467765L
                                                                                                                                 );
                                                                                                                           }
                                                                                                                        case -419489995:
                                                                                                                           var10001 = (
                                                                                                                                 7430L ^ -2610389366612302326L
                                                                                                                              )
                                                                                                                              / (15930L ^ -7146984832196016201L);
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               var10002 = 24302 ^ 1352844880;
                                                                                                            }
                                                                                                         }
                                                                                                      case -1556828322:
                                                                                                         var10001 = 1617L ^ 5082141355861936607L;
                                                                                                         break;
                                                                                                      case -1258958588:
                                                                                                         var10001 = 11516L ^ 964334141176236138L;
                                                                                                   }

                                                                                                   var10001 /= 11915L ^ -8340083801239579929L;
                                                                                                }
                                                                                             }

                                                                                             var10005 = 21533 ^ 792458610;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    int var57 = 15622 ^ 1738820318;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10002 = 379900340 >>> "\u0000\u0000".length();
                                                                        }
                                                                     }
                                                                  }

                                                                  var10000 = 15062 ^ -2063278796;
                                                               }
                                                            }
                                                         }

                                                         int var37 = 9830 ^ 1440117648;
                                                      }
                                                   }
                                                }

                                                var10005 = 9929 ^ 1646917001;
                                             }
                                          }
                                       case -1020599502:
                                          var10003 = (6437109620652402516L >>> "\u0000\u0000".length()) / (-6423287073979076860L >>> "\u0000\u0000".length());
                                    }
                                 }
                              }

                              var10002 = 20339 ^ 1663426555;
                           }
                        }
                     }

                     var10000 = 32720 ^ -799969408;
                  }
               }
            case 1622908957:
               var10001 = (5749645206687527172L >>> "\u0000\u0000".length()) / (18747L ^ -4544457227332118549L);
         }
      }
   }

   @Override
   protected void drawWidget(class_332 var1, int var2, int var3, float var4, int var5) {
      int var15 = 29190 ^ 1903714234 ^ 27251 ^ 276080952 ^ 25169 ^ 1787786484 ^ var5;
      var15 = 673 ^ 336967759 ^ var15;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1825633470:
            default:
               ConfigSliderTemplate var6 = ConfigUi.SLIDER_TEMPLATE;

               while (true) {
                  long var39;
                  int var21 = (var39 = Ꮸ - (-682343979241270556L >>> "\u0000\u0000".length())) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                  if (var21 != 0) {
                     if (var21 == (7561 ^ -7562)) {
                        while (true) {
                           long var40;
                           int var10001 = (var40 = Ꮸ - (21909L ^ -3214694469130656637L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                           if (Ꮸ != (21909L ^ -3214694469130656637L)) {
                              if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 class_327 var7 = class_310.method_1551().field_1772;
                                 var15 = 15465 ^ 1248945826 ^ var15;
                                 long var24 = Ꮸ;

                                 while (true) {
                                    long var25;
                                    switch ((int)var24) {
                                       case -1825633470:
                                       default:
                                          int var8 = this.method_46426();

                                          while (true) {
                                             long var41;
                                             var10001 = (var41 = Ꮸ - (11549L ^ -3144691662202490758L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                                             if (Ꮸ != (11549L ^ -3144691662202490758L)) {
                                                if (var10001 == (10861 ^ 10860)) {
                                                   int var9 = this.method_46427();

                                                   while (true) {
                                                      long var42;
                                                      var10001 = (var42 = Ꮸ - (451L ^ -7980063958088138981L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                                      if (Ꮸ != (451L ^ -7980063958088138981L)) {
                                                         if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            int var10 = this.method_25368();
                                                            long var30 = Ꮸ;

                                                            while (true) {
                                                               long var31;
                                                               switch ((int)var30) {
                                                                  case -1825633470:
                                                                  default:
                                                                     int var11 = this.method_25364();
                                                                     long var32 = Ꮸ;

                                                                     while (true) {
                                                                        long var33;
                                                                        switch ((int)var32) {
                                                                           case -1839467924:
                                                                              var33 = 1143L ^ 5795716132210536216L;
                                                                              break;
                                                                           case -1825633470:
                                                                           default:
                                                                              float var12 = this.minStep / 20.0F;

                                                                              while (true) {
                                                                                 long var43;
                                                                                 var10001 = (var43 = Ꮸ - (30463L ^ 7561086852575448372L)) == 0L
                                                                                    ? 0
                                                                                    : (var43 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (30463L ^ 7561086852575448372L)) {
                                                                                    if (var10001 == (13774 ^ -13775)) {
                                                                                       float var13 = this.maxStep / 20.0F;
                                                                                       var15 = 15198 ^ 1462652826 ^ var15;
                                                                                       var15 = 23077 ^ 1912958801 ^ var15;
                                                                                       int var10011 = 29509 ^ 1878438918;
                                                                                       long var10012 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10012) {
                                                                                             case -1825633470:
                                                                                             default:
                                                                                                while (true) {
                                                                                                   long var44;
                                                                                                   int var37 = (var44 = Ꮸ - (27147L ^ 4974532349058560254L))
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var44 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (27147L ^ 4974532349058560254L)) {
                                                                                                      if (var37 == (27569 ^ -27570)) {
                                                                                                         var6.drawRange(
                                                                                                            var1,
                                                                                                            var7,
                                                                                                            var8,
                                                                                                            var9,
                                                                                                            var10,
                                                                                                            var11,
                                                                                                            var12,
                                                                                                            var13,
                                                                                                            0.5F,
                                                                                                            this.valueLabel(var10011),
                                                                                                            6676 ^ 617015735
                                                                                                         );
                                                                                                         var15 = 18396 ^ 972095559 ^ var15;
                                                                                                         return;
                                                                                                      }

                                                                                                      int var38 = 14107 ^ 1641643643;
                                                                                                   }
                                                                                                }
                                                                                             case 422383610:
                                                                                                var10012 = 21412L ^ -8027762505627908280L;
                                                                                                break;
                                                                                             case 1848203867:
                                                                                                var10012 = 22921L ^ 4240697277951216551L;
                                                                                          }

                                                                                          var10012 /= 28033L ^ -3589697254698503634L;
                                                                                       }
                                                                                    }

                                                                                    var10001 = 6903 ^ 1006125526;
                                                                                 }
                                                                              }
                                                                           case 1139201424:
                                                                              var33 = 20057L ^ -5859346581481911534L;
                                                                        }

                                                                        var32 = var33 / (28569L ^ -9010300602581638665L);
                                                                     }
                                                                  case -550056798:
                                                                     var31 = 16897L ^ -6992408631563638267L;
                                                                     break;
                                                                  case 165103758:
                                                                     var31 = 28392L ^ -197890609908629041L;
                                                               }

                                                               var30 = var31 / (31284L ^ -465286722942812532L);
                                                            }
                                                         }

                                                         var10001 = 9236 ^ -379308221;
                                                      }
                                                   }
                                                }

                                                var10001 = 27410 ^ -41091709;
                                             }
                                          }
                                       case 1345182480:
                                          var25 = 18178L ^ -711136326515699765L;
                                          break;
                                       case 1708955422:
                                          var25 = 14250L ^ -79961181119565754L;
                                          break;
                                       case 1793433858:
                                          var25 = 29210L ^ -2002086233403745331L;
                                    }

                                    var24 = var25 / (5595L ^ 7807597971267944032L);
                                 }
                              }

                              var10001 = 13415 ^ 199985089;
                           }
                        }
                     }

                     int var22 = 15001 ^ 1550295201;
                  }
               }
            case 1978761457:
               var10000 = (30693L ^ -3992883825647995029L) / (29609L ^ 554386517891640913L);
         }
      }
   }

   @Override
   protected void adjustStep(int var1, int var2) {
      int var5 = 1846631420 >>> "\u0000\u0000".length() ^ 1704223884 >>> "\u0000\u0000".length() ^ 9955 ^ 1787768902 ^ var2;
      var5 = 8010 ^ 1218438841 ^ var5;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1825633470:
            default:
               int var3;
               if (this.draggingMax) {
                  var5 = 1115553188 >>> "\u0000\u0000".length() ^ var5;
                  var10001 = Ꮸ;

                  label93:
                  while (true) {
                     switch ((int)var10001) {
                        case -1896295894:
                           var10001 = 1205487217295148680L >>> "\u0000\u0000".length();
                           break;
                        case -1825633470:
                        default:
                           var3 = this.maxStep;

                           while (true) {
                              long var21;
                              int var10002 = (var21 = Ꮸ - (3087L ^ -3951743679940866558L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                              if (Ꮸ != (3087L ^ -3951743679940866558L)) {
                                 if (var10002 == (29880 ^ 29881)) {
                                    var5 = qgomvyubnalkudav(var5, 32246 ^ 2085726055);
                                    break label93;
                                 }

                                 var10002 = 23781 ^ -1195843899;
                              }
                           }
                        case -982597147:
                           var10001 = 23899L ^ -4648504827994110292L;
                           break;
                        case 2146394450:
                           var10001 = 15905L ^ -7274974781023341424L;
                     }

                     var10001 /= 11061L ^ -4509377398084072277L;
                  }
               } else {
                  label76:
                  while (true) {
                     long var22;
                     int var17 = (var22 = Ꮸ - (5299L ^ 1857855762975755100L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                     if (Ꮸ != (5299L ^ 1857855762975755100L)) {
                        if (var17 == (30124 ^ 30125)) {
                           var5 = qgomvyubnalkudav(var5, 545 ^ 2042481470);

                           while (true) {
                              long var23;
                              int var13 = (var23 = Ꮸ - (23930L ^ 4900217064294090848L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                              if (Ꮸ != (23930L ^ 4900217064294090848L)) {
                                 if (var13 == (18400 ^ -18401)) {
                                    var3 = this.minStep;
                                    var5 = 19926 ^ 359866673 ^ var5;
                                    break label76;
                                 }

                                 int var14 = -660021832 >>> "\u0000\u0000".length();
                              }
                           }
                        }

                        var17 = 23454 ^ -568669121;
                     }
                  }
               }

               int var15 = var3 + var1;
               int var19 = 27504 ^ 1813986955;
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1825633470:
                     default:
                        this.setFocusedStep(var15, var19);
                        var5 = 10422 ^ 1546714015 ^ var5;
                        return;
                     case -1389770441:
                        var10003 = 13712L ^ -669638870421041447L;
                        break;
                     case -1070691706:
                        var10003 = 28574L ^ 9027569874005993286L;
                  }

                  var10003 /= 25391L ^ -2878755640282636689L;
               }
            case 707219501:
               var10001 = (10979L ^ 4667523727569181406L) / (7559L ^ 1311437521297015108L);
         }
      }
   }

   private static float stepToPitch(int var0) {
      int var3 = 14387 ^ 1898150641 ^ 5246 ^ 1891414684 ^ -66945760 >>> "\u0000\u0000".length();
      var3 = 21877 ^ 2066476911 ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (13824L ^ 5987746477007524357L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (13824L ^ 5987746477007524357L)) {
            if (var10001 == (4369 ^ -4370)) {
               return clampStep(var0) / 10.0F;
            }

            var10001 = 3101 ^ 937511923;
         }
      }
   }

   public PitchRangeSlider(int var1, int var2, int var3, int var4, float var5, float var6, int var7, int var8, BiConsumer<Float, Float> var9, int var10) {
      int var13 = -1994026256 >>> "\u0000\u0000".length() ^ 24722 ^ 2111525691;
      int var10007 = 29230 ^ 2056155859;
      long var10008 = Ꮸ;

      while (true) {
         switch ((int)var10008) {
            case -1825633470:
            default:
               super(var1, var2, var3, var4, var7, var8, var10007);

               while (true) {
                  long var53;
                  int var10002 = (var53 = Ꮸ - (26409L ^ -5791684951596227238L)) == 0L ? 0 : (var53 < 0L ? -1 : 1);
                  if (Ꮸ != (26409L ^ -5791684951596227238L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        var13 = qgomvyubnalkudav(var13, -453656148 >>> "\u0000\u0000".length());
                        int var10000 = 29730 ^ 541468007;
                        int var10001 = 12983 ^ 1436246966;
                        byte[] var15 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var15[28232 ^ 28236] = (byte)(308 >>> "\u0000\u0000".length());
                        var15["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(204 >>> "\u0000\u0000".length());
                        var15[6267 ^ 6267] = (byte)(24831 ^ 24782);
                        var15["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(12624 ^ 12641);
                        var15["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
                        var15[12311 ^ 12304] = (byte)(220 >>> "\u0000\u0000".length());
                        var15[18456 ^ 18459] = (byte)(31197 ^ 31209);
                        var15["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(18003 ^ 18026);
                        var15[2542 ^ 2539] = (byte)(192 >>> "\u0000\u0000".length());
                        var15[17890 ^ 17891] = (byte)(30067 ^ 30019);
                        var15[6165 ^ 6172] = (byte)(220 >>> "\u0000\u0000".length());
                        String var29 = new String(var15);
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -1825633470:
                              default:
                                 var13 = var10000 ^ var10001 ^ Integer.parseInt(var29) ^ var10;
                                 var10001 = 915 ^ 1435470462;
                                 long var30 = Ꮸ;

                                 while (true) {
                                    long var31;
                                    switch ((int)var30) {
                                       case -1825633470:
                                       default:
                                          var10001 ^= BpyLwJZWDy;
                                          long var32 = Ꮸ;

                                          while (true) {
                                             switch ((int)var32) {
                                                case -1825633470:
                                                default:
                                                   this.SjAN3WpLhB = var10001;

                                                   while (true) {
                                                      long var54;
                                                      var10002 = (var54 = Ꮸ - (24915L ^ -4504853596997641660L)) == 0L ? 0 : (var54 < 0L ? -1 : 1);
                                                      if (Ꮸ != (24915L ^ -4504853596997641660L)) {
                                                         if (var10002 == (21558 ^ 21559)) {
                                                            var13 = qgomvyubnalkudav(var13, 1284787816 >>> "\u0000\u0000".length());
                                                            var13 = 15220 ^ 1553822984 ^ var13;
                                                            long var35 = Ꮸ;

                                                            while (true) {
                                                               long var36;
                                                               switch ((int)var35) {
                                                                  case -1825633470:
                                                                  default:
                                                                     this.onChange = var9;
                                                                     var13 = 19104 ^ 426350882 ^ var13;

                                                                     while (true) {
                                                                        long var55;
                                                                        var10002 = (var55 = Ꮸ - (31410L ^ -4740338001777526747L)) == 0L
                                                                           ? 0
                                                                           : (var55 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (31410L ^ -4740338001777526747L)) {
                                                                           if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              while (true) {
                                                                                 long var56;
                                                                                 var10002 = (var56 = Ꮸ - (16531L ^ 7566798363955730502L)) == 0L
                                                                                    ? 0
                                                                                    : (var56 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (16531L ^ 7566798363955730502L)) {
                                                                                    if (var10002 == (14350 ^ -14351)) {
                                                                                       this.minStep = pitchToStep(var5);
                                                                                       var13 = 12206 ^ 963832165 ^ var13;

                                                                                       while (true) {
                                                                                          long var57;
                                                                                          var10002 = (var57 = Ꮸ - (15438L ^ -6810406319056835174L)) == 0L
                                                                                             ? 0
                                                                                             : (var57 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (15438L ^ -6810406319056835174L)) {
                                                                                             if (var10002 == (6769 ^ 6768)) {
                                                                                                var10001 = this.minStep;

                                                                                                while (true) {
                                                                                                   long var58;
                                                                                                   int var48 = (
                                                                                                            var58 = Ꮸ
                                                                                                               - (
                                                                                                                  3147434916872721904L
                                                                                                                     >>> "\u0000\u0000".length()
                                                                                                               )
                                                                                                         )
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var58 < 0L ? -1 : 1);
                                                                                                   if (var48 != 0) {
                                                                                                      if (var48 == (5345 ^ 5344)) {
                                                                                                         while (true) {
                                                                                                            long var59;
                                                                                                            int var50 = (
                                                                                                                     var59 = Ꮸ - (849L ^ -8673313077352929288L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var59 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (849L ^ -8673313077352929288L)) {
                                                                                                               if (var50 == (24170 ^ 24171)) {
                                                                                                                  while (true) {
                                                                                                                     long var60;
                                                                                                                     var10002 = (
                                                                                                                              var60 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    4669L
                                                                                                                                       ^ -1161778381212626672L
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var60 < 0L ? -1 : 1);
                                                                                                                     if (Ꮸ != (4669L ^ -1161778381212626672L)) {
                                                                                                                        if (var10002
                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length()) {
                                                                                                                           this.maxStep = Math.max(
                                                                                                                              var10001, pitchToStep(var6)
                                                                                                                           );
                                                                                                                           var13 = 21551 ^ 1812885980 ^ var13;
                                                                                                                           var10001 = 20795 ^ 1655998628;
                                                                                                                           long var45 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              long var46;
                                                                                                                              switch ((int)var45) {
                                                                                                                                 case -1825633470:
                                                                                                                                 default:
                                                                                                                                    this.updateMessage(var10001);
                                                                                                                                    var13 = 5072
                                                                                                                                       ^ 314782349
                                                                                                                                       ^ var13;
                                                                                                                                    return;
                                                                                                                                 case -757737891:
                                                                                                                                    var46 = 25239L
                                                                                                                                       ^ -2396137847618110261L;
                                                                                                                                    break;
                                                                                                                                 case 850418031:
                                                                                                                                    var46 = 12296L
                                                                                                                                       ^ -2689240895954285740L;
                                                                                                                                    break;
                                                                                                                                 case 974643478:
                                                                                                                                    var46 = 19563L
                                                                                                                                       ^ 9030895736893046240L;
                                                                                                                              }

                                                                                                                              var45 = var46
                                                                                                                                 / (
                                                                                                                                    24463L
                                                                                                                                       ^ -1130358161211248762L
                                                                                                                                 );
                                                                                                                           }
                                                                                                                        }

                                                                                                                        var10002 = 271 ^ -1088275299;
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               int var51 = 108866424
                                                                                                                  >>> "\u0000\u0000".length();
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      int var49 = 19340 ^ 539196839;
                                                                                                   }
                                                                                                }
                                                                                             }

                                                                                             var10002 = 20508 ^ -1966075131;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10002 = -2083452652 >>> "\u0000\u0000".length();
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10002 = 13367 ^ -1471942211;
                                                                        }
                                                                     }
                                                                  case 1221534979:
                                                                     var36 = 29124L ^ -98691294657505632L;
                                                                     break;
                                                                  case 1430511030:
                                                                     var36 = 26529L ^ -2526451125208800898L;
                                                               }

                                                               var35 = var36 / (-6468158690729518232L >>> "\u0000\u0000".length());
                                                            }
                                                         }

                                                         var10002 = 8249 ^ -360556260;
                                                      }
                                                   }
                                                case 2131889790:
                                                   var32 = (8400L ^ 3157292722666427373L) / (-2622742819128609944L >>> "\u0000\u0000".length());
                                             }
                                          }
                                       case -805994353:
                                          var31 = 23938L ^ -1655092291449266260L;
                                          break;
                                       case -204504310:
                                          var31 = 28230L ^ -5845636298410329733L;
                                          break;
                                       case 1994064772:
                                          var31 = 21758L ^ 5534870931000535116L;
                                    }

                                    var30 = var31 / (12991L ^ 7705394450238105012L);
                                 }
                              case 195610569:
                                 var10003 = 19518L ^ -2292202119481455053L;
                                 break;
                              case 1231620776:
                                 var10003 = 30665L ^ -558081197025066379L;
                           }

                           var10003 /= -3988357061523272052L >>> "\u0000\u0000".length();
                        }
                     }

                     var10002 = 30123 ^ 1306491960;
                  }
               }
            case -1529963372:
               var10008 = 26893L ^ 5867301629901626022L;
               break;
            case 1420282560:
               var10008 = 30353L ^ 3978791737095138636L;
         }

         var10008 /= 16274L ^ 1491074964780160729L;
      }
   }

   private static byte[] ayffjionsouwyng() {
      byte[] var10000 = new byte[20537 ^ 20594];
      var10000[1847 ^ 1847] = (byte)(500 >>> "\u0000\u0000".length());
      var10000[17516 ^ 17517] = (byte)(27818 ^ 27860);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(416 >>> "\u0000\u0000".length());
      var10000[6627 ^ 6624] = (byte)(19224 ^ 19315);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(12565
         ^ 12582);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(444 >>> "\u0000\u0000".length());
      var10000[526 ^ 521] = (byte)(208 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(25113 ^ 25194);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(29351 ^ 29346);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(5298 ^ 5319);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(344 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
      var10000[2476 ^ 2465] = (byte)(32536 ^ 32587);
      var10000[30032 ^ 30046] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(11833 ^ 11886);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(328 >>> "\u0000\u0000".length());
      var10000[32527 ^ 32542] = (byte)(15845 ^ 15764);
      var10000[8581 ^ 8599] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(17859 ^ 17813);
      var10000[2826 ^ 2846] = (byte)(168 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(500 >>> "\u0000\u0000".length());
      var10000[12098 ^ 12122] = (byte)(27799 ^ 27800);
      var10000[15755 ^ 15762] = (byte)(272 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(28377 ^ 28376);
      var10000[15935 ^ 15908] = (byte)(22865 ^ 22867);
      var10000[12353 ^ 12381] = (byte)(300 >>> "\u0000\u0000".length());
      var10000[8670 ^ 8643] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[20112 ^ 20110] = (byte)(396 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(8785 ^ 8724);
      var10000[128 >>> "\u0000\u0000".length()] = (byte)(22428 ^ 22505);
      var10000[132 >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
      var10000[11494 ^ 11460] = (byte)(260 >>> "\u0000\u0000".length());
      var10000[15669 ^ 15638] = (byte)(460 >>> "\u0000\u0000".length());
      var10000[8631 ^ 8595] = (byte)(12216 ^ 12270);
      var10000[8548 ^ 8513] = (byte)(31451 ^ 31461);
      var10000[152 >>> "\u0000\u0000".length()] = (byte)(26063 ^ 26001);
      var10000[156 >>> "\u0000\u0000".length()] = (byte)(32432 ^ 32486);
      var10000[6283 ^ 6307] = (byte)(500 >>> "\u0000\u0000".length());
      var10000[20023 ^ 19998] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[168 >>> "\u0000\u0000".length()] = (byte)(8748 ^ 8785);
      var10000[172 >>> "\u0000\u0000".length()] = (byte)(300 >>> "\u0000\u0000".length());
      var10000[19629 ^ 19585] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[180 >>> "\u0000\u0000".length()] = (byte)(24420 ^ 24341);
      var10000[10454 ^ 10488] = (byte)(344 >>> "\u0000\u0000".length());
      var10000[188 >>> "\u0000\u0000".length()] = (byte)(22336 ^ 22353);
      var10000[192 >>> "\u0000\u0000".length()] = (byte)(168 >>> "\u0000\u0000".length());
      var10000[2040 ^ 1993] = (byte)(428 >>> "\u0000\u0000".length());
      var10000[200 >>> "\u0000\u0000".length()] = (byte)(13308 ^ 13216);
      var10000[204 >>> "\u0000\u0000".length()] = (byte)(25244 ^ 25324);
      var10000[208 >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
      var10000[212 >>> "\u0000\u0000".length()] = (byte)(13189 ^ 13304);
      var10000[216 >>> "\u0000\u0000".length()] = (byte)(11969 ^ 11967);
      var10000[220 >>> "\u0000\u0000".length()] = (byte)(13315 ^ 13405);
      var10000[25110 ^ 25134] = (byte)(160 >>> "\u0000\u0000".length());
      var10000[228 >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
      var10000[232 >>> "\u0000\u0000".length()] = (byte)(25825 ^ 25834);
      var10000[9902 ^ 9877] = (byte)(440 >>> "\u0000\u0000".length());
      var10000[16600 ^ 16612] = (byte)(504 >>> "\u0000\u0000".length());
      var10000[244 >>> "\u0000\u0000".length()] = (byte)(14150 ^ 14104);
      var10000[248 >>> "\u0000\u0000".length()] = (byte)(272 >>> "\u0000\u0000".length());
      var10000[8649 ^ 8694] = (byte)(148 >>> "\u0000\u0000".length());
      var10000[256 >>> "\u0000\u0000".length()] = (byte)(156 >>> "\u0000\u0000".length());
      var10000[260 >>> "\u0000\u0000".length()] = (byte)(31901 ^ 31955);
      var10000[29844 ^ 29910] = (byte)(212 >>> "\u0000\u0000".length());
      var10000[17932 ^ 17999] = (byte)(296 >>> "\u0000\u0000".length());
      var10000[272 >>> "\u0000\u0000".length()] = (byte)(160 >>> "\u0000\u0000".length());
      var10000[276 >>> "\u0000\u0000".length()] = (byte)(272 >>> "\u0000\u0000".length());
      var10000[14263 ^ 14321] = (byte)(368 >>> "\u0000\u0000".length());
      var10000[284 >>> "\u0000\u0000".length()] = (byte)(30313 ^ 30263);
      var10000[221 ^ 149] = (byte)(408 >>> "\u0000\u0000".length());
      var10000[26757 ^ 26828] = (byte)(12020 ^ 11969);
      var10000[296 >>> "\u0000\u0000".length()] = (byte)(5542 ^ 5524);
      return var10000;
   }

   private void updateMessage(int var1) {
      int var4 = 18812 ^ 917399379 ^ 23495 ^ 1672548951 ^ 11583 ^ 1787771802 ^ var1;
      var4 = 6797 ^ 166086155 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1825633470:
            default:
               while (true) {
                  long var19;
                  int var10003 = (var19 = Ꮸ - (11948L ^ -1916928756608669781L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                  if (Ꮸ != (11948L ^ -1916928756608669781L)) {
                     if (var10003 == (22852 ^ 22853)) {
                        String var7 = hpsdjawasv(ozafyykhhmuwftc(), var4);
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -1825633470:
                              default:
                                 String var8 = ConfigI18n.ui(var7);
                                 var10003 = 22410 ^ 1878429897;
                                 long var10004 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10004) {
                                       case -1941078264:
                                          var10004 = 5412624583480614772L >>> "\u0000\u0000".length();
                                          break;
                                       case -1825633470:
                                       default:
                                          String var10 = this.valueLabel(var10003);
                                          long var16 = Ꮸ;

                                          while (true) {
                                             long var17;
                                             switch ((int)var16) {
                                                case -1825633470:
                                                default:
                                                   String var9 = var8 + " " + var10;
                                                   var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1825633470:
                                                         default:
                                                            while (true) {
                                                               long var20;
                                                               int var12 = (var20 = Ꮸ - (23764L ^ -8308701877420076501L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                                               if (Ꮸ != (23764L ^ -8308701877420076501L)) {
                                                                  if (var12 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     this.method_25355(class_2561.method_43470(var9));
                                                                     var4 = 10935 ^ 1999760420 ^ var4;
                                                                     return;
                                                                  }

                                                                  int var13 = 5337 ^ -1304007907;
                                                               }
                                                            }
                                                         case 1623967033:
                                                            var10002 = (17472L ^ -3917741077351633968L) / (28159L ^ 7513591099163854073L);
                                                      }
                                                   }
                                                case 468144862:
                                                   var17 = 24023L ^ 7328684741181988894L;
                                                   break;
                                                case 919527078:
                                                   var17 = 31259L ^ -8054950191876451601L;
                                             }

                                             var16 = var17 / (13668L ^ 2208490707179701447L);
                                          }
                                       case 1635630950:
                                          var10004 = 32733L ^ 8253345951930176578L;
                                    }

                                    var10004 /= 26400L ^ -7442801886210837154L;
                                 }
                              case 179352595:
                                 var10002 = (-85128232315241192L >>> "\u0000\u0000".length()) / (14591L ^ -2574147594530701331L);
                           }
                        }
                     }

                     var10003 = 21433 ^ -1281491638;
                  }
               }
            case -1450590411:
               var10001 = (28895L ^ -5745252859098529928L) / (8975L ^ -763419957404704976L);
         }
      }
   }

   private static String formatPitch(float var0) {
      int var5 = 1764 ^ 1264763031 ^ 23063 ^ 1392792015 ^ -66945760 >>> "\u0000\u0000".length();
      var5 = 20850 ^ 1555755117 ^ var5;

      while (true) {
         long var15;
         int var10000 = (var15 = Ꮸ - (707L ^ 8653196378757719410L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
         if (Ꮸ != (707L ^ 8653196378757719410L)) {
            if (var10000 == (17540 ^ -17541)) {
               Locale var1 = Locale.ROOT;
               Object[] var2 = new Object[23192 ^ 23193];
               int var10001 = "".length() >>> "\u0000\u0000".length();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1825633470:
                     default:
                        var2[var10001] = var0;
                        long var8 = Ꮸ;

                        while (true) {
                           switch ((int)var8) {
                              case -2008601440:
                                 var8 = (17372L ^ -4168152625455483748L) / (18953L ^ -109289943365061484L);
                                 break;
                              case -1825633470:
                              default:
                                 while (true) {
                                    long var16;
                                    int var11 = (var16 = Ꮸ - (7353281504270388692L >>> "\u0000\u0000".length())) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                    if (var11 != 0) {
                                       if (var11 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          String var9 = hpsdjawasv(uhnpxyggxlybpby(), var5);
                                          var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -1825633470:
                                                default:
                                                   return String.format(var1, var9, var2);
                                                case 531236310:
                                                   var10003 = 14011L ^ 4474173009551883722L;
                                                   break;
                                                case 2009677590:
                                                   var10003 = 31514L ^ -4420301810902113559L;
                                             }

                                             var10003 /= 17354L ^ 6565457336878398039L;
                                          }
                                       }

                                       int var12 = -12236568 >>> "\u0000\u0000".length();
                                    }
                                 }
                           }
                        }
                     case -1154820802:
                        var10003 = 31107L ^ 1779819404428640976L;
                        break;
                     case 802086772:
                        var10003 = 6514525650587337184L >>> "\u0000\u0000".length();
                        break;
                     case 2086448609:
                        var10003 = 9902L ^ -483706795879568928L;
                  }

                  var10003 /= -7217951448326149484L >>> "\u0000\u0000".length();
               }
            }

            var10000 = 6450 ^ -554737301;
         }
      }
   }

   private static int qgomvyubnalkudav(int var0, int var1) {
      return var0 ^ var1;
   }

   private static byte[] ozafyykhhmuwftc() {
      byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()];
      var10000[19195 ^ 19195] = (byte)(28146 ^ -28096);
      var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(29230 ^ -29285);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(278 ^ 332);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(30977 ^ 30984);
      var10000[27205 ^ 27201] = (byte)(24739 ^ 24736);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(29164 ^ 29098);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(22826 ^ 22903);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(16809 ^ 16860);
      var10000[26114 ^ 26122] = (byte)(6446 ^ 6500);
      var10000[20206 ^ 20199] = (byte)(332 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(272 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      return var10000;
   }
}
