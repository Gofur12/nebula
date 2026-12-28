package com.soundify.ui.widget.slider;

import com.soundify.security.NetworkUtils;
import com.soundify.ui.widget.ConfigUi;
import com.soundify.ui.widget.button.ConfigButtonTemplate;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.lang.runtime.ObjectMethods;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5250;

public final class ConfigSliderTemplate {
   private transient int UDYZLWVoJD;
   private final ConfigSliderTemplate.Palette palette;
   private static int mb1gZUdq2m;
   public static long Ꮸ;
   private final ConfigSliderTemplate.Style style;

   static {
      while (true) {
         long var9;
         int var10000 = (var9 = Ꮸ - (17210L ^ 2235022196662074457L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (17210L ^ 2235022196662074457L)) {
            if (var10000 == (23645 ^ -23646)) {
               Random var5 = new Random;
               long var10002 = 821L ^ -240947673670997067L;
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -7609364:
                     default:
                        var5./* $VF: Unable to resugar constructor */<init>(var10002);

                        while (true) {
                           long var10;
                           int var10001 = (var10 = Ꮸ - (28311L ^ -8706855858878268410L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                           if (Ꮸ != (28311L ^ -8706855858878268410L)) {
                              if (var10001 == (23063 ^ 23062)) {
                                 int var3 = var5.nextInt();

                                 while (true) {
                                    long var11;
                                    var10001 = (var11 = Ꮸ - (26887L ^ 8562606358414401602L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                                    if (Ꮸ != (26887L ^ 8562606358414401602L)) {
                                       if (var10001 == (15340 ^ -15341)) {
                                          mb1gZUdq2m = 28124 ^ 391619373 ^ var3;
                                          return;
                                       }

                                       var10001 = 8905 ^ 1320302957;
                                    }
                                 }
                              }

                              var10001 = 10366 ^ 2043491887;
                           }
                        }
                     case 436995295:
                        var10003 = (18422L ^ -5773887249896204909L) / (26550L ^ -4627806357878926033L);
                  }
               }
            }

            var10000 = 10563 ^ 727639969;
         }
      }
   }

   public int trackWidth(int var1, int var2) {
      int var5 = 1020045712 >>> "\u0000\u0000".length() ^ 18565 ^ 2059804102 ^ 24282 ^ 1171532959 ^ var2;
      var5 = -1574689404 >>> "\u0000\u0000".length() ^ var5;
      int var10000 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -1570926478:
               var10003 = (28766L ^ -5942560436553674507L) / (14947L ^ -2978233089490959085L);
               break;
            case -7609364:
            default:
               ConfigSliderTemplate.Style var10002 = this.style;

               while (true) {
                  long var10;
                  int var10004 = (var10 = Ꮸ - (20562L ^ -7845981591499106115L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (20562L ^ -7845981591499106115L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        int var10001 = var1 - var10002.trackPadding(16914 ^ 818723937) * (24822 ^ 24820);
                        long var7 = Ꮸ;

                        while (true) {
                           long var8;
                           switch ((int)var7) {
                              case -1898157870:
                                 var8 = 5899L ^ 3667844529981272887L;
                                 break;
                              case -1693575475:
                                 var8 = 17359L ^ -2339672814348323818L;
                                 break;
                              case -853131183:
                                 var8 = 20677L ^ -5852829795642533305L;
                                 break;
                              case -7609364:
                              default:
                                 return Math.max(var10000, var10001);
                           }

                           var7 = var8 / (27998L ^ -6221238157644415614L);
                        }
                     }

                     var10004 = 20137 ^ 569549606;
                  }
               }
         }
      }
   }

   private void drawTrack(class_332 var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8) {
      int var11 = 29564 ^ 1084848592 ^ 30641 ^ 1944224493 ^ 1846 ^ 1171551603 ^ var8;
      var11 = 869385120 >>> "\u0000\u0000".length() ^ var11;

      while (true) {
         long var22;
         int var10004 = (var22 = Ꮸ - (15046L ^ -7887063603452844884L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
         if (Ꮸ != (15046L ^ -7887063603452844884L)) {
            if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               int var9 = this.trackY(var3, var5, 1979770144 >>> "\u0000\u0000".length());
               var11 = 1729717588 >>> "\u0000\u0000".length() ^ var11;

               while (true) {
                  long var23;
                  int var10007 = (var23 = Ꮸ - (12139L ^ 8802940599442846725L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                  if (Ꮸ != (12139L ^ 8802940599442846725L)) {
                     if (var10007 == (30660 ^ -30661)) {
                        this.drawBaseTrack(var1, var2, var3, var4, var5, 7922 ^ 2016539058);
                        var11 = 25281 ^ 1523859355 ^ var11;

                        while (true) {
                           long var24;
                           var10007 = (var24 = Ꮸ - (22939L ^ -7132273535653378542L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                           if (Ꮸ != (22939L ^ -7132273535653378542L)) {
                              if (var10007 == (24902 ^ 24903)) {
                                 while (true) {
                                    long var25;
                                    int var10008 = (var25 = Ꮸ - (14143L ^ -4940516312992864322L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                                    if (Ꮸ != (14143L ^ -4940516312992864322L)) {
                                       if (var10008 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          while (true) {
                                             long var26;
                                             int var10006 = (var26 = Ꮸ - (12289L ^ -6444905277410418621L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                                             if (Ꮸ != (12289L ^ -6444905277410418621L)) {
                                                if (var10006 == (17580 ^ 17581)) {
                                                   this.drawFill(
                                                      var1,
                                                      this.handleX(var2, var4, var6, 6485 ^ 1768415771),
                                                      this.handleX(var2, var4, var7, 1512 ^ 1768423078),
                                                      var9,
                                                      7878 ^ 1826510256
                                                   );
                                                   var11 = 28177 ^ 401923525 ^ var11;
                                                   return;
                                                }

                                                var10006 = 10447 ^ -1213403911;
                                             }
                                          }
                                       }

                                       var10008 = 597 ^ 522217068;
                                    }
                                 }
                              }

                              var10007 = 9397 ^ -655922922;
                           }
                        }
                     }

                     var10007 = 24877 ^ -195217880;
                  }
               }
            }

            var10004 = 22392 ^ 1627480744;
         }
      }
   }

   public void drawRange(class_332 var1, class_327 var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9, String var10, int var11) {
      int var14 = 589046140 >>> "\u0000\u0000".length() ^ 4528 ^ 2055409424 ^ 5652 ^ 1171547217 ^ var11;
      var14 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ 1108651598
         ^ var14;
      int var10003 = 1979770144 >>> "\u0000\u0000".length();
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -1693614092:
               var10004 = (481755917161256952L >>> "\u0000\u0000".length()) / (19777L ^ -400813198292902998L);
               break;
            case -7609364:
            default:
               int var12 = this.trackY(var4, var6, var10003);
               var14 = 26104 ^ 1747611013 ^ var14;
               int var10006 = 1520 ^ 2016537264;
               long var10007 = Ꮸ;

               while (true) {
                  switch ((int)var10007) {
                     case -1699522382:
                        var10007 = -4071777872721191416L >>> "\u0000\u0000".length();
                        break;
                     case -1309086969:
                        var10007 = 27685L ^ -2833638916195317008L;
                        break;
                     case -128379880:
                        var10007 = 786L ^ 1308360485732105080L;
                        break;
                     case -7609364:
                     default:
                        this.drawBaseTrack(var1, var3, var4, var5, var6, var10006);
                        var14 = 27418 ^ 898486802 ^ var14;

                        while (true) {
                           long var55;
                           int var43 = (var55 = Ꮸ - (6603L ^ -2448272087766993553L)) == 0L ? 0 : (var55 < 0L ? -1 : 1);
                           if (Ꮸ != (6603L ^ -2448272087766993553L)) {
                              if (var43 == (30601 ^ -30602)) {
                                 while (true) {
                                    long var56;
                                    int var10008 = (var56 = Ꮸ - (30318L ^ 8770548276281375439L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                                    if (Ꮸ != (30318L ^ 8770548276281375439L)) {
                                       if (var10008 == (19528 ^ -19529)) {
                                          while (true) {
                                             long var57;
                                             var10006 = (var57 = Ꮸ - (32029L ^ 5253540559862088473L)) == 0L ? 0 : (var57 < 0L ? -1 : 1);
                                             if (Ꮸ != (32029L ^ 5253540559862088473L)) {
                                                if (var10006 == (31763 ^ -31764)) {
                                                   this.drawFill(
                                                      var1,
                                                      this.handleX(var3, var5, var7, 14550 ^ 1768407960),
                                                      this.handleX(var3, var5, var8, 18542 ^ 1768403744),
                                                      var12,
                                                      3637 ^ 1826506051
                                                   );
                                                   var14 = -1199490648 >>> "\u0000\u0000".length() ^ var14;
                                                   var10006 = 29087 ^ 1768393425;
                                                   var10007 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10007) {
                                                         case -7609364:
                                                         default:
                                                            while (true) {
                                                               long var58;
                                                               int var10005 = (var58 = Ꮸ - (17167L ^ -3352732109008201336L)) == 0L ? 0 : (var58 < 0L ? -1 : 1);
                                                               if (Ꮸ != (17167L ^ -3352732109008201336L)) {
                                                                  if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     ConfigSliderTemplate.Palette var25 = this.palette;

                                                                     while (true) {
                                                                        long var59;
                                                                        var10006 = (var59 = Ꮸ - (1211513318173455428L >>> "\u0000\u0000".length())) == 0L
                                                                           ? 0
                                                                           : (var59 < 0L ? -1 : 1);
                                                                        if (var10006 != 0) {
                                                                           if (var10006 == (19989 ^ -19990)) {
                                                                              int var26 = var25.marker(1635878524 >>> "\u0000\u0000".length());
                                                                              var10005 = 11659 ^ 11659;
                                                                              var10006 = 506 ^ 690454778;
                                                                              var10007 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10007) {
                                                                                    case -1713503770:
                                                                                       var10007 = 21830L ^ 8888177907713811499L;
                                                                                       break;
                                                                                    case -7609364:
                                                                                    default:
                                                                                       this.drawMarker(
                                                                                          var1,
                                                                                          this.handleX(var3, var5, var9, var10006),
                                                                                          var12,
                                                                                          var26,
                                                                                          (boolean)var10005,
                                                                                          var10006
                                                                                       );
                                                                                       var14 = 15000 ^ 41693751 ^ var14;
                                                                                       var10006 = 10440 ^ 1768412038;
                                                                                       var10007 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10007) {
                                                                                             case -7609364:
                                                                                             default:
                                                                                                int var23 = this.handleX(var3, var5, var7, var10006);
                                                                                                int var27 = 331863476 >>> "\u0000\u0000".length();
                                                                                                long var31 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var32;
                                                                                                   switch ((int)var31) {
                                                                                                      case -7609364:
                                                                                                      default:
                                                                                                         this.drawHandle(var1, var23, var12, var27);
                                                                                                         var14 = 3493 ^ 683603920 ^ var14;
                                                                                                         var10006 = 27589 ^ 1768394891;
                                                                                                         var10007 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var10007) {
                                                                                                               case -7609364:
                                                                                                               default:
                                                                                                                  var23 = this.handleX(
                                                                                                                     var3, var5, var8, var10006
                                                                                                                  );
                                                                                                                  int var28 = 16597 ^ 82949560;
                                                                                                                  long var33 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     long var34;
                                                                                                                     switch ((int)var33) {
                                                                                                                        case -138219269:
                                                                                                                           var34 = 30921L
                                                                                                                              ^ 5734635906565307968L;
                                                                                                                           break;
                                                                                                                        case -7609364:
                                                                                                                        default:
                                                                                                                           this.drawHandle(
                                                                                                                              var1, var23, var12, var28
                                                                                                                           );
                                                                                                                           var14 = 14885 ^ 528292689 ^ var14;

                                                                                                                           while (true) {
                                                                                                                              long var60;
                                                                                                                              var10008 = (
                                                                                                                                       var60 = Ꮸ
                                                                                                                                          - (
                                                                                                                                             12139L
                                                                                                                                                ^ 7311111730393542934L
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                                    == 0L
                                                                                                                                 ? 0
                                                                                                                                 : (var60 < 0L ? -1 : 1);
                                                                                                                              if (Ꮸ
                                                                                                                                 != (
                                                                                                                                    12139L
                                                                                                                                       ^ 7311111730393542934L
                                                                                                                                 )) {
                                                                                                                                 if (var10008
                                                                                                                                    == (23137 ^ -23138)) {
                                                                                                                                    this.drawLabel(
                                                                                                                                       var1,
                                                                                                                                       var2,
                                                                                                                                       var3,
                                                                                                                                       var4,
                                                                                                                                       var5,
                                                                                                                                       var10,
                                                                                                                                       -2136868856
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length()
                                                                                                                                    );
                                                                                                                                    var14 = 18816
                                                                                                                                       ^ 1963547064
                                                                                                                                       ^ var14;
                                                                                                                                    return;
                                                                                                                                 }

                                                                                                                                 var10008 = 28417 ^ -697263994;
                                                                                                                              }
                                                                                                                           }
                                                                                                                        case 878008672:
                                                                                                                           var34 = 30164L
                                                                                                                              ^ 7362725888703166349L;
                                                                                                                     }

                                                                                                                     var33 = var34
                                                                                                                        / (270L ^ -5239938725995099158L);
                                                                                                                  }
                                                                                                               case 1873721128:
                                                                                                                  var10007 = (26430L ^ 7660810116189010315L)
                                                                                                                     / (11954L ^ -4776782691013189303L);
                                                                                                            }
                                                                                                         }
                                                                                                      case 657974074:
                                                                                                         var32 = 7825382169194561564L
                                                                                                            >>> "\u0000\u0000".length();
                                                                                                         break;
                                                                                                      case 711929508:
                                                                                                         var32 = 4670L ^ 2152207286522591108L;
                                                                                                         break;
                                                                                                      case 1684020823:
                                                                                                         var32 = 25555L ^ 8937593541538746728L;
                                                                                                   }

                                                                                                   var31 = var32 / (14152L ^ 8223401827416752440L);
                                                                                                }
                                                                                             case 1456661267:
                                                                                                var10007 = 9824L ^ 5741589700744749676L;
                                                                                                break;
                                                                                             case 1762867850:
                                                                                                var10007 = -7837513223020225608L >>> "\u0000\u0000".length();
                                                                                          }

                                                                                          var10007 /= 22893L ^ 8492557134865147393L;
                                                                                       }
                                                                                    case 858521322:
                                                                                       var10007 = 4041L ^ 7148004398152190690L;
                                                                                 }

                                                                                 var10007 /= 10132L ^ 6921977428862511513L;
                                                                              }
                                                                           }

                                                                           var10006 = 4589 ^ 249453;
                                                                        }
                                                                     }
                                                                  }

                                                                  var10005 = 4358 ^ -1288379119;
                                                               }
                                                            }
                                                         case 90626940:
                                                            var10007 = (12051L ^ -1065478731268561067L) / (32493L ^ -1711066987218327295L);
                                                      }
                                                   }
                                                }

                                                var10006 = -603592652 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       var10008 = 32610 ^ 41345879;
                                    }
                                 }
                              }

                              int var44 = 14424 ^ -1264121086;
                           }
                        }
                  }

                  var10007 /= 20055L ^ 5456221592178963145L;
               }
         }
      }
   }

   private void drawMarker(class_332 var1, int var2, int var3, int var4, boolean var5, int var6) {
      int var9 = 1749 ^ 750754741 ^ 32254 ^ 505931765 ^ 15834 ^ 1171541919 ^ var6;
      var9 = 16919764 >>> "\u0000\u0000".length() ^ var9;
      if (var5) {
         var9 = 10158 ^ 1849376349 ^ var9;
         var9 = -1460488444 >>> "\u0000\u0000".length() ^ var9;

         while (true) {
            long var24;
            int var10005 = (var24 = Ꮸ - (2443167501866494084L >>> "\u0000\u0000".length())) == 0L ? 0 : (var24 < 0L ? -1 : 1);
            if (var10005 != 0) {
               if (var10005 == (12371 ^ -12372)) {
                  ConfigButtonTemplate var18 = ConfigUi.BUTTON_TEMPLATE;
                  int var20 = 22024 ^ 22025;
                  int var10007 = 5212 ^ 5212;
                  int var10008 = 886539916 >>> "\u0000\u0000".length();
                  long var10009 = Ꮸ;

                  while (true) {
                     switch ((int)var10009) {
                        case -679815877:
                           var10009 = (628L ^ 972144782512487378L) / (20714L ^ 2095124018267889355L);
                           break;
                        case -7609364:
                        default:
                           var10005 = var18.borderColor((boolean)var20, (boolean)var10007, var10008);
                           long var21 = Ꮸ;

                           while (true) {
                              switch ((int)var21) {
                                 case -7609364:
                                 default:
                                    var1.method_25294(
                                       var2 - (24398 ^ 24399),
                                       var3 - (29265 ^ 29267),
                                       var2 + ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()),
                                       var3 + (1807 ^ 1804),
                                       var10005
                                    );
                                    var9 = -1365314508 >>> "\u0000\u0000".length() ^ var9;

                                    while (true) {
                                       long var25;
                                       var20 = (var25 = Ꮸ - (17348L ^ 6648813342391327988L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                                       if (Ꮸ != (17348L ^ 6648813342391327988L)) {
                                          if (var20 == (25198 ^ -25199)) {
                                             var1.method_25294(
                                                var2,
                                                var3 - (21018 ^ 21019),
                                                var2 + ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()),
                                                var3 + ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()),
                                                var4
                                             );
                                             var9 = 10109 ^ 1290861569 ^ var9;
                                             return;
                                          }

                                          var20 = 18734 ^ 1082556464;
                                       }
                                    }
                                 case 160439969:
                                    var21 = (-9035989992872437796L >>> "\u0000\u0000".length()) / (13364L ^ 6482027640187194070L);
                              }
                           }
                     }
                  }
               }

               var10005 = 25570 ^ 738916643;
            }
         }
      } else {
         var9 = 288383176 >>> "\u0000\u0000".length() ^ var9;
         int var10002 = var3 - ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
         int var10003 = var2 + ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
         int var10004 = var3 + (7349 ^ 7350);
         long var10006 = Ꮸ;

         while (true) {
            switch ((int)var10006) {
               case -174196417:
                  var10006 = (11683L ^ 7264397493164964460L) / (17167L ^ 2719223230997321472L);
                  break;
               case -7609364:
               default:
                  var1.method_25294(var2, var10002, var10003, var10004, var4);
                  var9 = 19228 ^ 719851082 ^ var9;
                  return;
            }
         }
      }
   }

   public ConfigSliderTemplate(ConfigSliderTemplate.Style var1, ConfigSliderTemplate.Palette var2, int var3) {
      int var6 = 19153 ^ 1282231712 ^ 24666 ^ 1524117144;

      while (true) {
         long var31;
         int var10001 = (var31 = Ꮸ - (20746L ^ 3940255738214139438L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
         if (Ꮸ != (20746L ^ 3940255738214139438L)) {
            if (var10001 == (20411 ^ -20412)) {
               super();
               var6 = 27346 ^ 1546598575 ^ var6;
               int var10000 = 22525 ^ 2064083217;
               var10001 = 10184 ^ 1212520600;
               byte[] var8 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var8[13443 ^ 13441] = (byte)(292 >>> "\u0000\u0000".length());
               var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(22034 ^ 22055);
               var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
               var8["".length() >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
               var8[19294 ^ 19286] = (byte)(24388 ^ 24439);
               var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                  >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
               var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(224
                  >>> "\u0000\u0000".length());
               var8["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(23804 ^ 23757);
               var8[16027 ^ 16024] = (byte)(196 >>> "\u0000\u0000".length());
               var8["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(220 >>> "\u0000\u0000".length());

               while (true) {
                  long var32;
                  int var10003 = (var32 = Ꮸ - (12705L ^ -1494762251086393368L)) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                  if (Ꮸ != (12705L ^ -1494762251086393368L)) {
                     if (var10003 == (12970 ^ -12971)) {
                        var6 = var10000 ^ var10001 ^ Integer.parseInt(new String(var8)) ^ var3;

                        while (true) {
                           long var33;
                           int var10002 = (var33 = Ꮸ - (32396L ^ 2650197996589192459L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                           if (Ꮸ != (32396L ^ 2650197996589192459L)) {
                              if (var10002 == (24939 ^ -24940)) {
                                 var10001 = 32098 ^ 1030188005 ^ mb1gZUdq2m;
                                 long var22 = Ꮸ;

                                 while (true) {
                                    long var23;
                                    switch ((int)var22) {
                                       case -1219990489:
                                          var23 = 14197L ^ -4981094270212176849L;
                                          break;
                                       case -723122853:
                                          var23 = 12228L ^ -4371421854090616154L;
                                          break;
                                       case -7609364:
                                       default:
                                          this.UDYZLWVoJD = var10001;

                                          while (true) {
                                             long var34;
                                             var10001 = (var34 = Ꮸ - (3490893219056943988L >>> "\u0000\u0000".length())) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                             if (var10001 != 0) {
                                                if (var10001 == (13730 ^ -13731)) {
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var6)) {
                                                      case 9101125:
                                                         var6 ^= 15106 ^ 144767060;
                                                      case 665159725:
                                                         var6 = 10336 ^ 1903350175 ^ var6;
                                                         long var26 = Ꮸ;

                                                         while (true) {
                                                            long var27;
                                                            switch ((int)var26) {
                                                               case -7609364:
                                                               default:
                                                                  this.style = var1;
                                                                  var6 = -1195858224 >>> "\u0000\u0000".length() ^ var6;

                                                                  while (true) {
                                                                     long var35;
                                                                     var10002 = (var35 = Ꮸ - (23798L ^ -1664526701880470604L)) == 0L
                                                                        ? 0
                                                                        : (var35 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (23798L ^ -1664526701880470604L)) {
                                                                        if (var10002 == (21644 ^ -21645)) {
                                                                           this.palette = var2;
                                                                           var6 = 643040724 >>> "\u0000\u0000".length() ^ var6;
                                                                           return;
                                                                        }

                                                                        var10002 = 21104 ^ -182572445;
                                                                     }
                                                                  }
                                                               case 229052244:
                                                                  var27 = 6729L ^ -7169230089274950773L;
                                                                  break;
                                                               case 1781041557:
                                                                  var27 = 31905L ^ -1621518802931569004L;
                                                            }

                                                            var26 = var27 / (15016L ^ 9010613399082198129L);
                                                         }
                                                      case 382739484:
                                                      default:
                                                         long var14 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var14) {
                                                               case -1278673444:
                                                                  var14 = (23095L ^ -1937312644043806966L) / (10666L ^ -849432292319726500L);
                                                                  break;
                                                               case -7609364:
                                                               default:
                                                                  IllegalAccessException var15 = new IllegalAccessException;

                                                                  while (true) {
                                                                     long var36;
                                                                     var10002 = (var36 = Ꮸ - (16074L ^ 4354148056199330840L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (16074L ^ 4354148056199330840L)) {
                                                                        if (var10002 == (32481 ^ -32482)) {
                                                                           var15./* $VF: Unable to resugar constructor */<init>();
                                                                           throw var15;
                                                                        }

                                                                        var10002 = 13096 ^ 340125233;
                                                                     }
                                                                  }
                                                            }
                                                         }
                                                      case 1157318924:
                                                   }
                                                } else {
                                                   var10001 = 18420 ^ 480281331;
                                                }
                                             }
                                          }
                                       case 1334570070:
                                          var23 = 773L ^ 7361723463713786579L;
                                    }

                                    var22 = var23 / (23653L ^ -1374959069016121060L);
                                 }
                              }

                              var10002 = 27267 ^ 1368093712;
                           }
                        }
                     }

                     var10003 = 8945 ^ 1420819627;
                  }
               }
            }

            var10001 = 30157 ^ 2070371839;
         }
      }
   }

   private static int yisgxktumzugrjgz(int var0, int var1) {
      return var1 ^ var0;
   }

   private static byte[] wafbzkvvyogshrh() {
      byte[] var10000 = new byte[19840 ^ 19930];
      var10000[28538 ^ 28538] = (byte)(212 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(21428 ^ 21483);
      var10000[10108 ^ 10110] = (byte)(13030 ^ 13046);
      var10000[10490 ^ 10489] = (byte)(1736 ^ 1740);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(228 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(17187 ^ 17182);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(19576 ^ 19562);
      var10000[10320 ^ 10328] = (byte)(264 >>> "\u0000\u0000".length());
      var10000[10356 ^ 10365] = (byte)(132 >>> "\u0000\u0000".length());
      var10000[13413 ^ 13423] = (byte)(26614 ^ 26559);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[18524 ^ 18512] = (byte)(18806 ^ 18765);
      var10000[12857 ^ 12852] = (byte)(472 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(27053 ^ 27017);
      var10000[1930 ^ 1925] = (byte)(236 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(492 >>> "\u0000\u0000".length());
      var10000[14365 ^ 14348] = (byte)(476 >>> "\u0000\u0000".length());
      var10000[30878 ^ 30860] = (byte)(232 >>> "\u0000\u0000".length());
      var10000[3322 ^ 3305] = (byte)(344 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(664 ^ 652);
      var10000[31618 ^ 31639] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[18589 ^ 18571] = (byte)(336 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(368 >>> "\u0000\u0000".length());
      var10000[17820 ^ 17797] = (byte)(11983 ^ 11948);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(31636 ^ 31672);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(14244 ^ 14249);
      var10000[2844 ^ 2816] = (byte)(8339 ^ 8383);
      var10000[6716 ^ 6689] = (byte)(260 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[128 >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
      var10000[132 >>> "\u0000\u0000".length()] = (byte)(32273 ^ 32275);
      var10000[136 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[140 >>> "\u0000\u0000".length()] = (byte)(332 >>> "\u0000\u0000".length());
      var10000[144 >>> "\u0000\u0000".length()] = (byte)(7324 ^ 7412);
      var10000[8135 ^ 8162] = (byte)(26222 ^ 26192);
      var10000[152 >>> "\u0000\u0000".length()] = (byte)(9240 ^ 9219);
      var10000[23748 ^ 23779] = (byte)(7152 ^ 7067);
      var10000[29520 ^ 29560] = (byte)(6722 ^ 6773);
      var10000[26678 ^ 26655] = (byte)(356 >>> "\u0000\u0000".length());
      var10000[14763 ^ 14721] = (byte)(22482 ^ 22524);
      var10000[16164 ^ 16143] = (byte)(136 >>> "\u0000\u0000".length());
      var10000[17564 ^ 17584] = (byte)(25210 ^ 25123);
      var10000[2052 ^ 2089] = (byte)(24651 ^ 24700);
      var10000[184 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[19072 ^ 19119] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[13742 ^ 13726] = (byte)(1384 ^ 1292);
      var10000[6073 ^ 6024] = (byte)(16023 ^ 16058);
      var10000[200 >>> "\u0000\u0000".length()] = (byte)(17479 ^ 17452);
      var10000[26337 ^ 26322] = (byte)(29875 ^ 29883);
      var10000[11181 ^ 11161] = (byte)(224 >>> "\u0000\u0000".length());
      var10000[16718 ^ 16763] = (byte)(10798 ^ 10811);
      var10000[9298 ^ 9316] = (byte)(28011 ^ 27994);
      var10000[220 >>> "\u0000\u0000".length()] = (byte)(272 >>> "\u0000\u0000".length());
      var10000[224 >>> "\u0000\u0000".length()] = (byte)(400 >>> "\u0000\u0000".length());
      var10000[15541 ^ 15500] = (byte)(500 >>> "\u0000\u0000".length());
      var10000[232 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[236 >>> "\u0000\u0000".length()] = (byte)(11379 ^ 11386);
      var10000[240 >>> "\u0000\u0000".length()] = (byte)(3463 ^ 3563);
      var10000[244 >>> "\u0000\u0000".length()] = (byte)(30041 ^ 30055);
      var10000[12704 ^ 12702] = (byte)(144 >>> "\u0000\u0000".length());
      var10000[252 >>> "\u0000\u0000".length()] = (byte)(23668 ^ 23639);
      var10000[256 >>> "\u0000\u0000".length()] = (byte)(23732 ^ 23751);
      var10000[260 >>> "\u0000\u0000".length()] = (byte)(15140 ^ 15202);
      var10000[264 >>> "\u0000\u0000".length()] = (byte)(729 ^ 750);
      var10000[268 >>> "\u0000\u0000".length()] = (byte)(5744 ^ 5669);
      var10000[14284 ^ 14216] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[7593 ^ 7660] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[280 >>> "\u0000\u0000".length()] = (byte)(288 >>> "\u0000\u0000".length());
      var10000[284 >>> "\u0000\u0000".length()] = (byte)(13418 ^ 13357);
      var10000[288 >>> "\u0000\u0000".length()] = (byte)(32230 ^ 32212);
      var10000[292 >>> "\u0000\u0000".length()] = (byte)(164 >>> "\u0000\u0000".length());
      var10000[12032 ^ 12106] = (byte)(488 >>> "\u0000\u0000".length());
      var10000[1682 ^ 1753] = (byte)(21588 ^ 21604);
      var10000[304 >>> "\u0000\u0000".length()] = (byte)(218 ^ 154);
      var10000[308 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[1866 ^ 1796] = (byte)(21920 ^ 21952);
      var10000[316 >>> "\u0000\u0000".length()] = (byte)(17714 ^ 17689);
      var10000[10213 ^ 10165] = (byte)(12476 ^ 12493);
      var10000[324 >>> "\u0000\u0000".length()] = (byte)(31261 ^ 31350);
      var10000[16789 ^ 16839] = (byte)(196 >>> "\u0000\u0000".length());
      var10000[30832 ^ 30755] = (byte)(408 >>> "\u0000\u0000".length());
      var10000[336 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[340 >>> "\u0000\u0000".length()] = (byte)(152 >>> "\u0000\u0000".length());
      var10000[17535 ^ 17449] = (byte)(13955 ^ 13961);
      var10000[16108 ^ 16059] = (byte)(508 >>> "\u0000\u0000".length());
      var10000[28352 ^ 28312] = (byte)(368 >>> "\u0000\u0000".length());
      var10000[1296 ^ 1353] = (byte)(14968 ^ 14852);
      return var10000;
   }

   private void drawFill(class_332 var1, int var2, int var3, int var4, int var5) {
      int var8 = 10450 ^ 1624975076 ^ 21259 ^ 1886157682 ^ 29928 ^ 1171523245 ^ var5;
      var8 = 25968 ^ 314009912 ^ var8;
      if (var3 <= var2) {
         var8 = -246366596 >>> "\u0000\u0000".length() ^ var8;
      } else {
         while (true) {
            long var28;
            int var10002 = (var28 = Ꮸ - (7348036322778441432L >>> "\u0000\u0000".length())) == 0L ? 0 : (var28 < 0L ? -1 : 1);
            if (var10002 != 0) {
               if (var10002 == (12785 ^ -12786)) {
                  var8 = yisgxktumzugrjgz(var8, -238107896 >>> "\u0000\u0000".length());
                  int var10001 = var2 - ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                  var10002 = var4 - ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                  int var10003 = var3 + (26314 ^ 26315);
                  int var10004 = var4 + (15974 ^ 15972);
                  long var10005 = Ꮸ;

                  while (true) {
                     switch ((int)var10005) {
                        case -110150779:
                           var10005 = 14020L ^ -5448755229148441820L;
                           break;
                        case -7609364:
                        default:
                           while (true) {
                              long var29;
                              int var10009 = (var29 = Ꮸ - (31775L ^ -1041121920960666494L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                              if (Ꮸ != (31775L ^ -1041121920960666494L)) {
                                 if (var10009 == (15430 ^ -15431)) {
                                    int var18 = ConfigUi.BUTTON_TEMPLATE
                                       .borderColor(true ^ true, (boolean)("".length() >>> "\u0000\u0000".length()), 17640 ^ 221619531);
                                    long var10006 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10006) {
                                          case -599843790:
                                             var10006 = 3850L ^ -3791240882734646005L;
                                             break;
                                          case -7609364:
                                          default:
                                             var1.method_25294(var10001, var10002, var10003, var10004, var18);
                                             var8 = 22829 ^ 1492518594 ^ var8;
                                             var10004 = var4 + ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                             var10006 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10006) {
                                                   case -1133297754:
                                                      var10006 = 18575L ^ 1795442380564160180L;
                                                      break;
                                                   case -7609364:
                                                   default:
                                                      int var23 = 22705 ^ 92191344;
                                                      long var10007 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10007) {
                                                            case -76320572:
                                                               var10007 = 13797L ^ 5806965158873072503L;
                                                               break;
                                                            case -7609364:
                                                            default:
                                                               while (true) {
                                                                  long var30;
                                                                  int var24 = (var30 = Ꮸ - (24211L ^ 2169921915308466929L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (24211L ^ 2169921915308466929L)) {
                                                                     if (var24 == (8001 ^ -8002)) {
                                                                        var1.method_25294(var2, var4, var3, var10004, this.palette.fill(var23));
                                                                        var8 = 25037 ^ 1261196084 ^ var8;
                                                                        return;
                                                                     }

                                                                     int var25 = 963409536 >>> "\u0000\u0000".length();
                                                                  }
                                                               }
                                                            case 1005153825:
                                                               var10007 = 31634L ^ -5835056025215601554L;
                                                         }

                                                         var10007 /= 15288L ^ -3008549252032826814L;
                                                      }
                                                   case 120658081:
                                                      var10006 = 350803919756115216L >>> "\u0000\u0000".length();
                                                      break;
                                                   case 1419829283:
                                                      var10006 = 30429L ^ 8736051470442519293L;
                                                }

                                                var10006 /= 27767L ^ 7545449528257785041L;
                                             }
                                          case 401621219:
                                             var10006 = 9534L ^ 4350026816569213770L;
                                       }

                                       var10006 /= 3711L ^ -4503685761480938392L;
                                    }
                                 }

                                 var10009 = 28521 ^ 1987592636;
                              }
                           }
                        case 213681389:
                           var10005 = 10800L ^ -3717689439352615111L;
                           break;
                        case 918098400:
                           var10005 = 24155L ^ -1347764848613212827L;
                     }

                     var10005 /= 23212L ^ 1946506154175287424L;
                  }
               }

               var10002 = 31882 ^ -1950643450;
            }
         }
      }
   }

   public void drawSingle(class_332 var1, class_327 var2, int var3, int var4, int var5, int var6, float var7, int var8, String var9, int var10) {
      int var20 = 13494 ^ 1427733268 ^ 10626 ^ 1051798259 ^ 2465 ^ 1171553252 ^ var10;
      var20 = 32139 ^ 1389608715 ^ var20;

      while (true) {
         long var73;
         int var10004 = (var73 = Ꮸ - (24893L ^ 6879370782678892464L)) == 0L ? 0 : (var73 < 0L ? -1 : 1);
         if (Ꮸ != (24893L ^ 6879370782678892464L)) {
            if (var10004 == (12188 ^ -12189)) {
               int var11 = this.trackY(var4, var6, 1979770144 >>> "\u0000\u0000".length());
               var20 = 29356 ^ 292414026 ^ var20;

               while (true) {
                  long var74;
                  int var10009 = (var74 = Ꮸ - (-7344945738039413180L >>> "\u0000\u0000".length())) == 0L ? 0 : (var74 < 0L ? -1 : 1);
                  if (var10009 != 0) {
                     if (var10009 == (17704 ^ -17705)) {
                        label357: {
                           this.drawTrack(var1, var3, var4, var5, var6, 0.0F, var7, 6701 ^ 1860950666);
                           var20 = 2223 ^ 1534868782 ^ var20;
                           if (var8 <= 0) {
                              var20 = 23874 ^ 839452714 ^ var20;
                           } else {
                              var20 = -13081424 >>> "\u0000\u0000".length() ^ var20;
                              int var12 = 4799 ^ 4799;
                              var20 = 28501 ^ 1878078580 ^ var20;

                              label310:
                              while (var12 <= var8) {
                                 var20 = 1289973336 >>> "\u0000\u0000".length() ^ var20;
                                 float var13 = (float)var12 / var8;
                                 var20 = -1511909184 >>> "\u0000\u0000".length() ^ var20;
                                 int var15;
                                 if (var13 <= var7) {
                                    var20 = 7179 ^ 1230572883 ^ var20;

                                    label244:
                                    while (true) {
                                       long var75;
                                       int var40 = (var75 = Ꮸ - (16623L ^ 7007563196512552437L)) == 0L ? 0 : (var75 < 0L ? -1 : 1);
                                       if (Ꮸ != (16623L ^ 7007563196512552437L)) {
                                          if (var40 == (2092 ^ -2093)) {
                                             ConfigSliderTemplate.Palette var14 = this.palette;
                                             var40 = 368806660 >>> "\u0000\u0000".length();
                                             long var52 = Ꮸ;

                                             while (true) {
                                                switch ((int)var52) {
                                                   case -1289911465:
                                                      var52 = 30244L ^ 6058036433815001687L;
                                                      break;
                                                   case -7609364:
                                                   default:
                                                      var15 = var14.fill(var40);

                                                      while (true) {
                                                         long var76;
                                                         int var54 = (var76 = Ꮸ - (14907L ^ 8911206068229688922L)) == 0L ? 0 : (var76 < 0L ? -1 : 1);
                                                         if (Ꮸ != (14907L ^ 8911206068229688922L)) {
                                                            if (var54 == (27985 ^ -27986)) {
                                                               var20 = yisgxktumzugrjgz(var20, 1730467812 >>> "\u0000\u0000".length());
                                                               break label244;
                                                            }

                                                            int var55 = -981073396 >>> "\u0000\u0000".length();
                                                         }
                                                      }
                                                   case 97963384:
                                                      var52 = 6229809298274341616L >>> "\u0000\u0000".length();
                                                      break;
                                                   case 844070004:
                                                      var52 = 19972L ^ -2084491330888186390L;
                                                }

                                                var52 /= 650L ^ -4367674859942010777L;
                                             }
                                          }

                                          var40 = 29018 ^ 1322002112;
                                       }
                                    }
                                 } else {
                                    int var10001 = 16734 ^ 164584538;
                                    long var10002 = Ꮸ;

                                    label261:
                                    while (true) {
                                       switch ((int)var10002) {
                                          case -738722944:
                                             var10002 = 20529L ^ 1084357790204890021L;
                                             break;
                                          case -7609364:
                                          default:
                                             var20 = yisgxktumzugrjgz(var20, var10001);
                                             long var38 = Ꮸ;

                                             while (true) {
                                                long var39;
                                                switch ((int)var38) {
                                                   case -1416842906:
                                                      var39 = 24703L ^ 6406455008033155732L;
                                                      break;
                                                   case -7609364:
                                                   default:
                                                      ConfigSliderTemplate.Palette var16 = this.palette;

                                                      while (true) {
                                                         long var77;
                                                         int var50 = (var77 = Ꮸ - (25135L ^ 1694748365527115905L)) == 0L ? 0 : (var77 < 0L ? -1 : 1);
                                                         if (Ꮸ != (25135L ^ 1694748365527115905L)) {
                                                            if (var50 == (14592 ^ -14593)) {
                                                               var15 = var16.track(1866917392 >>> "\u0000\u0000".length());
                                                               var20 = 6324 ^ 1499406609 ^ var20;
                                                               break label261;
                                                            }

                                                            int var51 = 12262 ^ -1242719677;
                                                         }
                                                      }
                                                   case 226053190:
                                                      var39 = -4409404426478017376L >>> "\u0000\u0000".length();
                                                }

                                                var38 = var39 / (20872L ^ -6274516303123989542L);
                                             }
                                          case 700552282:
                                             var10002 = 31302L ^ -5698881480995429180L;
                                             break;
                                          case 2011782122:
                                             var10002 = 1842L ^ -1061532899310378901L;
                                       }

                                       var10002 /= 32632L ^ -2896468948452834689L;
                                    }
                                 }

                                 var20 = 12644 ^ 1178987830 ^ var20;
                                 var10004 = 25239 ^ 1768397273;
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -7609364:
                                       default:
                                          int var17 = this.handleX(var3, var5, var13, var10004);
                                          int var18;
                                          if (var13 <= var7) {
                                             var20 = 25482 ^ 1808826760 ^ var20;
                                             var18 = 27724 ^ 27725;
                                             int var44 = 30696 ^ 1836408581;
                                             long var58 = Ꮸ;

                                             label273:
                                             while (true) {
                                                switch ((int)var58) {
                                                   case -7609364:
                                                   default:
                                                      var20 = yisgxktumzugrjgz(var20, var44);
                                                      break label273;
                                                   case 1216836024:
                                                      var58 = 433L ^ 6528473500952006729L;
                                                      break;
                                                   case 1673559708:
                                                      var58 = 15517L ^ -7793956463445849686L;
                                                      break;
                                                   case 1941688419:
                                                      var58 = 15700L ^ 8854999890349367907L;
                                                }

                                                var58 /= 15L ^ -5896561732482648970L;
                                             }
                                          } else {
                                             int var43 = 24454 ^ 1979152633;
                                             long var56 = Ꮸ;

                                             label277:
                                             while (true) {
                                                switch ((int)var56) {
                                                   case -7609364:
                                                   default:
                                                      var20 = yisgxktumzugrjgz(var20, var43);
                                                      var18 = "".length() >>> "\u0000\u0000".length();
                                                      var20 = 17193 ^ 1934798521 ^ var20;
                                                      break label277;
                                                   case 1715628261:
                                                      var56 = 14882L ^ -7501252867805948476L;
                                                      break;
                                                   case 1748648890:
                                                      var56 = 5446L ^ -752148425555201032L;
                                                }

                                                var56 /= 8815L ^ -2272056738600250294L;
                                             }
                                          }

                                          int var10006 = -1533148160 >>> "\u0000\u0000".length();
                                          long var10007 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10007) {
                                                case -1145378505:
                                                   var10007 = 32353L ^ 6554587728928452224L;
                                                   break;
                                                case -513188323:
                                                   var10007 = 27774L ^ -3300452280477990867L;
                                                   break;
                                                case -7609364:
                                                default:
                                                   this.drawMarker(var1, var17, var11, var15, (boolean)var18, var10006);
                                                   var20 = 5122 ^ 606522149 ^ var20;
                                                   var12 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();

                                                   while (true) {
                                                      long var78;
                                                      int var45 = (var78 = Ꮸ - (8723L ^ -8291642665198189756L)) == 0L ? 0 : (var78 < 0L ? -1 : 1);
                                                      if (Ꮸ != (8723L ^ -8291642665198189756L)) {
                                                         if (var45 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            switch (ewghpsnuxtikprom.intfxjihstfbuyra(var20)) {
                                                               case 109679159:
                                                                  var20 ^= 10022 ^ 236361659;
                                                                  continue label310;
                                                               case 287527590:
                                                               default:
                                                                  break label357;
                                                               case 667311266:
                                                                  break;
                                                               case 1642814773:
                                                                  continue label310;
                                                            }
                                                         } else {
                                                            var45 = 32732 ^ 1921232737;
                                                         }
                                                      }
                                                   }
                                                case 1857770386:
                                                   var10007 = 15742L ^ -3467376221907583755L;
                                             }

                                             var10007 /= 1684L ^ -8393256921973162720L;
                                          }
                                       case 1993449509:
                                          var10005 = (28357L ^ 6827417834018965514L) / (17313L ^ 5953018841449333598L);
                                    }
                                 }
                              }

                              label221:
                              while (true) {
                                 long var47 = Ꮸ;

                                 while (true) {
                                    switch ((int)var47) {
                                       case -1416729624:
                                          var47 = 13299L ^ -1824294144941380900L;
                                          break;
                                       case -7609364:
                                       default:
                                          switch (ewghpsnuxtikprom.intfxjihstfbuyra(var20)) {
                                             case 141100237:
                                                continue label221;
                                             case 172381218:
                                                var20 ^= 7966 ^ 1647708283;
                                                break label221;
                                             case 1750689834:
                                             default:
                                                break label357;
                                             case 1904130332:
                                                break label221;
                                          }
                                       case 630794958:
                                          var47 = 14558L ^ -766315236000280899L;
                                          break;
                                       case 715463905:
                                          var47 = 917162078987681976L >>> "\u0000\u0000".length();
                                    }

                                    var47 /= 13924L ^ -7006875050659831336L;
                                 }
                              }
                           }

                           while (true) {
                              long var79;
                              int var69 = (var79 = Ꮸ - (23029L ^ -3761825052627647930L)) == 0L ? 0 : (var79 < 0L ? -1 : 1);
                              if (Ꮸ != (23029L ^ -3761825052627647930L)) {
                                 if (var69 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    int var62 = this.handleX(var3, var5, var7, 5070 ^ 1768417408);
                                    var10004 = 23645 ^ 82946352;
                                    long var66 = Ꮸ;

                                    while (true) {
                                       switch ((int)var66) {
                                          case -7609364:
                                          default:
                                             this.drawHandle(var1, var62, var11, var10004);
                                             var20 = 5918 ^ 2054892989 ^ var20;
                                             var69 = -2136868856 >>> "\u0000\u0000".length();
                                             long var10008 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10008) {
                                                   case -7609364:
                                                   default:
                                                      this.drawLabel(var1, var2, var3, var4, var5, var9, var69);
                                                      var20 = -724362388 >>> "\u0000\u0000".length() ^ var20;
                                                      return;
                                                   case 943567985:
                                                      var10008 = (17956L ^ 6752066076120332557L) / (3462818674911597168L >>> "\u0000\u0000".length());
                                                }
                                             }
                                          case 1308707711:
                                             var66 = 1648L ^ 2673844540625496215L;
                                             break;
                                          case 1649047672:
                                             var66 = -4744211078698968148L >>> "\u0000\u0000".length();
                                       }

                                       var66 /= 25906L ^ -5504178546766083642L;
                                    }
                                 }

                                 var69 = 3231 ^ 840316643;
                              }
                           }
                        }

                        long var10000 = Ꮸ;

                        while (true) {
                           switch ((int)var10000) {
                              case -7609364:
                              default:
                                 IOException var37 = new IOException;

                                 while (true) {
                                    long var80;
                                    int var60 = (var80 = Ꮸ - (14737L ^ -446516282762364118L)) == 0L ? 0 : (var80 < 0L ? -1 : 1);
                                    if (Ꮸ != (14737L ^ -446516282762364118L)) {
                                       if (var60 == (25008 ^ -25009)) {
                                          var37./* $VF: Unable to resugar constructor */<init>();
                                          throw var37;
                                       }

                                       var60 = 21262 ^ -1974037746;
                                    }
                                 }
                              case 246061125:
                                 var10000 = (10481L ^ -8466078188937678643L) / (614226266040932716L >>> "\u0000\u0000".length());
                           }
                        }
                     }

                     var10009 = 23449 ^ -2110220373;
                  }
               }
            }

            var10004 = 9690 ^ -799353893;
         }
      }
   }

   public double progressAt(int var1, int var2, double var3, int var5) {
      int var8 = 29667 ^ 1420522383 ^ -784132888 >>> "\u0000\u0000".length() ^ 4014 ^ 1171553771 ^ var5;
      var8 = 20096 ^ 1087737203 ^ var8;

      while (true) {
         long var13;
         int var10004 = (var13 = Ꮸ - (2662L ^ 1856420412054785912L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
         if (Ꮸ != (2662L ^ 1856420412054785912L)) {
            if (var10004 == (30034 ^ -30035)) {
               while (true) {
                  long var14;
                  var10004 = (var14 = Ꮸ - (-7957531335626212840L >>> "\u0000\u0000".length())) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                  if (var10004 != 0) {
                     if (var10004 == (1327 ^ -1328)) {
                        return (var3 - this.trackX(var1, 2366 ^ 237909552)) / this.trackWidth(var2, 7032 ^ 1750298164);
                     }

                     var10004 = 1051354824 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10004 = -142752508 >>> "\u0000\u0000".length();
         }
      }
   }

   private void drawHandle(class_332 var1, int var2, int var3, int var4) {
      int var10 = 11295 ^ 1296583684 ^ 2651 ^ 1950641010 ^ 13411 ^ 1171539494 ^ var4;
      var10 = 763123836 >>> "\u0000\u0000".length() ^ var10;

      while (true) {
         long var32;
         int var10000 = (var32 = Ꮸ - (-6776338861024454996L >>> "\u0000\u0000".length())) == 0L ? 0 : (var32 < 0L ? -1 : 1);
         if (var10000 != 0) {
            if (var10000 == (1219 ^ -1220)) {
               ConfigButtonTemplate var5 = ConfigUi.BUTTON_TEMPLATE;
               var10 = -2146860468 >>> "\u0000\u0000".length() ^ var10;

               while (true) {
                  long var33;
                  int var10001 = (var33 = Ꮸ - (2905L ^ -1740538923203459639L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                  if (Ꮸ != (2905L ^ -1740538923203459639L)) {
                     if (var10001 == (4696 ^ -4697)) {
                        var10001 = 8102 ^ 1685893465;
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -218324465:
                                 var10002 = 21401L ^ -8972018314455052586L;
                                 break;
                              case -7609364:
                              default:
                                 int var6 = this.style.handleHalfWidth(var10001);

                                 while (true) {
                                    long var34;
                                    var10001 = (var34 = Ꮸ - (23994L ^ 5908095405047422523L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                    if (Ꮸ != (23994L ^ 5908095405047422523L)) {
                                       if (var10001 == (17228 ^ -17229)) {
                                          while (true) {
                                             long var35;
                                             int var23 = (var35 = Ꮸ - (8984L ^ -3419852403837732499L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                             if (Ꮸ != (8984L ^ -3419852403837732499L)) {
                                                if (var23 == (17935 ^ 17934)) {
                                                   int var7 = this.style.handleHalfHeight(16625 ^ 1959061959);
                                                   long var21 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var21) {
                                                         case -7609364:
                                                         default:
                                                            ConfigSliderTemplate.Style var8 = this.style;
                                                            var10 = 21251 ^ 2016360537 ^ var10;
                                                            var10 = 11494 ^ 346724410 ^ var10;
                                                            int var25 = var2 - var6;
                                                            int var10003 = var3 - var7;
                                                            int var10005 = 10570 ^ 1685882805;
                                                            long var10006 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10006) {
                                                                  case -1471088220:
                                                                     var10006 = 28307L ^ -7997324495620184301L;
                                                                     break;
                                                                  case -528493804:
                                                                     var10006 = 7674L ^ -7402805177950562167L;
                                                                     break;
                                                                  case -7609364:
                                                                  default:
                                                                     while (true) {
                                                                        long var36;
                                                                        int var26 = (var36 = Ꮸ - (19620L ^ -8484171458359144287L)) == 0L
                                                                           ? 0
                                                                           : (var36 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (19620L ^ -8484171458359144287L)) {
                                                                           if (var26 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              int var28 = 32110 ^ 1959056472;
                                                                              long var10007 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10007) {
                                                                                    case -7609364:
                                                                                    default:
                                                                                       while (true) {
                                                                                          long var37;
                                                                                          int var10009 = (var37 = Ꮸ - (23514L ^ -8294905199686220524L)) == 0L
                                                                                             ? 0
                                                                                             : (var37 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (23514L ^ -8294905199686220524L)) {
                                                                                             if (var10009 == (20211 ^ 20210)) {
                                                                                                var5.draw(
                                                                                                   var1,
                                                                                                   var25,
                                                                                                   var10003,
                                                                                                   var8.handleHalfWidth(var10005)
                                                                                                      * (
                                                                                                         "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                               .length()
                                                                                                            >>> "\u0000\u0000".length()
                                                                                                      ),
                                                                                                   this.style.handleHalfHeight(var28) * (5120 ^ 5122)
                                                                                                      + (
                                                                                                         "\u0000\u0000\u0000\u0000".length()
                                                                                                            >>> "\u0000\u0000".length()
                                                                                                      ),
                                                                                                   (boolean)("\u0000\u0000\u0000\u0000".length()
                                                                                                      >>> "\u0000\u0000".length()),
                                                                                                   true ^ true,
                                                                                                   19885 ^ 1702009339
                                                                                                );
                                                                                                var10 = 20372 ^ 1573209501 ^ var10;
                                                                                                return;
                                                                                             }

                                                                                             var10009 = 24313 ^ 1681691362;
                                                                                          }
                                                                                       }
                                                                                    case 1095893622:
                                                                                       var10007 = -2557735671985500096L >>> "\u0000\u0000".length();
                                                                                       break;
                                                                                    case 1156233287:
                                                                                       var10007 = 30398L ^ -9032397784315431649L;
                                                                                 }

                                                                                 var10007 /= -4704025878746074568L >>> "\u0000\u0000".length();
                                                                              }
                                                                           }

                                                                           int var27 = 16801 ^ -582562724;
                                                                        }
                                                                     }
                                                               }

                                                               var10006 /= 11019L ^ 3870776753751090368L;
                                                            }
                                                         case 643529649:
                                                            var21 = (-961344055302054824L >>> "\u0000\u0000".length()) / (9030L ^ 8764181270488540691L);
                                                      }
                                                   }
                                                }

                                                int var24 = 18769 ^ -387099178;
                                             }
                                          }
                                       }

                                       var10001 = 31399 ^ -573638996;
                                    }
                                 }
                              case 1597075538:
                                 var10002 = 8562L ^ -2880364453675554449L;
                                 break;
                              case 2006680007:
                                 var10002 = 25874L ^ -5854166958350625786L;
                           }

                           var10002 /= 2642L ^ 6821021215820754641L;
                        }
                     }

                     var10001 = 25266 ^ -344062462;
                  }
               }
            }

            var10000 = 17687 ^ -1843665843;
         }
      }
   }

   private void drawBaseTrack(class_332 var1, int var2, int var3, int var4, int var5, int var6) {
      int var11 = 12100 ^ 1705123422 ^ 3073 ^ 1223499113 ^ 18041 ^ 1171534908 ^ var6;
      var11 = -2100216464 >>> "\u0000\u0000".length() ^ var11;

      while (true) {
         long var35;
         int var10003 = (var35 = Ꮸ - (16863L ^ -8105284198981808676L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
         if (Ꮸ != (16863L ^ -8105284198981808676L)) {
            if (var10003 == (19755 ^ 19754)) {
               int var7 = this.trackX(var2, 951647288 >>> "\u0000\u0000".length());
               var11 = 24804 ^ 1703560273 ^ var11;
               var10003 = 22284 ^ 494956100;
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -592917086:
                        var10004 = (1171L ^ 989562064975159541L) / (14757L ^ 5360575763589792971L);
                        break;
                     case -7609364:
                     default:
                        int var8 = this.trackY(var3, var5, var10003);
                        var11 = 20117 ^ 1370730932 ^ var11;
                        var10003 = 17785 ^ 1750282293;
                        var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case -7609364:
                              default:
                                 int var9 = var7 + this.trackWidth(var4, var10003);
                                 var11 = 296792048 >>> "\u0000\u0000".length() ^ var11;
                                 int var10001 = var7 + (28849 ^ 28848);
                                 int var10002 = var8 + (16390 ^ 16391);
                                 var10003 = var9 + ("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                 int var23 = var8 + ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                 long var10006 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10006) {
                                       case -1449702124:
                                          var10006 = 24807L ^ -3341858132517294357L;
                                          break;
                                       case -658301737:
                                          var10006 = 23895L ^ -9020200406026061715L;
                                          break;
                                       case -7609364:
                                       default:
                                          while (true) {
                                             long var36;
                                             int var10007 = (var36 = Ꮸ - (22756L ^ 7867268867139607355L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                             if (Ꮸ != (22756L ^ 7867268867139607355L)) {
                                                if (var10007 == (10451 ^ -10452)) {
                                                   while (true) {
                                                      long var37;
                                                      int var26 = (var37 = Ꮸ - (24245L ^ -8024457558162198074L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                      if (Ꮸ != (24245L ^ -8024457558162198074L)) {
                                                         if (var26 == (16088 ^ 16089)) {
                                                            var1.method_25294(var10001, var10002, var10003, var23, this.palette.shadow(18864 ^ 1330503351));
                                                            var11 = 31354 ^ 1730182761 ^ var11;
                                                            int var24 = var8 + (25697 ^ 25696);
                                                            var10006 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10006) {
                                                                  case -1968904380:
                                                                     var10006 = -6853957303681446232L >>> "\u0000\u0000".length();
                                                                     break;
                                                                  case -503280110:
                                                                     var10006 = 11349L ^ -603187821262775802L;
                                                                     break;
                                                                  case -7609364:
                                                                  default:
                                                                     ConfigSliderTemplate.Palette var10005 = this.palette;

                                                                     while (true) {
                                                                        long var38;
                                                                        var10007 = (var38 = Ꮸ - (17960L ^ -6637046226033176485L)) == 0L
                                                                           ? 0
                                                                           : (var38 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (17960L ^ -6637046226033176485L)) {
                                                                           if (var10007 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              int var25 = var10005.track(17776 ^ 466746612);
                                                                              var10006 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10006) {
                                                                                    case -381684734:
                                                                                       var10006 = (7615L ^ -4161215020173922013L)
                                                                                          / (3190521435738725208L >>> "\u0000\u0000".length());
                                                                                       break;
                                                                                    case -7609364:
                                                                                    default:
                                                                                       var1.method_25294(var7, var8, var9, var24, var25);
                                                                                       var11 = 19738 ^ 1455502402 ^ var11;
                                                                                       return;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10007 = 20766 ^ 1727633806;
                                                                        }
                                                                     }
                                                               }

                                                               var10006 /= 5389L ^ 8153246602651458934L;
                                                            }
                                                         }

                                                         int var27 = 5729 ^ -1014994453;
                                                      }
                                                   }
                                                }

                                                var10007 = 16671 ^ 1829593228;
                                             }
                                          }
                                    }

                                    var10006 /= 14514L ^ 5859511431178588671L;
                                 }
                              case 1192499513:
                                 var10004 = (31048L ^ 6358804017329596081L) / (6107L ^ 3339763149569966965L);
                           }
                        }
                  }
               }
            }

            var10003 = 10494 ^ -1892733432;
         }
      }
   }

   public boolean containsTrack(int var1, int var2, int var3, int var4, double var5, double var7, int var9) {
      int var14 = 15262 ^ 1399544295 ^ -573056304 >>> "\u0000\u0000".length() ^ 26297 ^ 1171526908 ^ var9;
      var14 = 23450 ^ 1368422539 ^ var14;
      int var10002 = 951647288 >>> "\u0000\u0000".length();
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -2093435777:
               var10003 = 117L ^ -6849250949680043858L;
               break;
            case -7609364:
            default:
               int var10 = this.trackX(var1, var10002);
               var14 = -1616861188 >>> "\u0000\u0000".length() ^ var14;

               while (true) {
                  long var61;
                  int var10004 = (var61 = Ꮸ - (6741L ^ -1808159338955622441L)) == 0L ? 0 : (var61 < 0L ? -1 : 1);
                  if (Ꮸ != (6741L ^ -1808159338955622441L)) {
                     if (var10004 == (6013 ^ -6014)) {
                        int var11 = this.trackY(var2, var4, 1979770144 >>> "\u0000\u0000".length());
                        var14 = 33890284 >>> "\u0000\u0000".length() ^ var14;

                        while (true) {
                           long var62;
                           int var40 = (var62 = Ꮸ - (9391L ^ 5140650350626751807L)) == 0L ? 0 : (var62 < 0L ? -1 : 1);
                           if (Ꮸ != (9391L ^ 5140650350626751807L)) {
                              if (var40 == (32758 ^ -32759)) {
                                 ConfigSliderTemplate.Style var32 = this.style;
                                 int var42 = -693613172 >>> "\u0000\u0000".length();
                                 long var53 = Ꮸ;

                                 while (true) {
                                    switch ((int)var53) {
                                       case -7609364:
                                       default:
                                          if (var5 >= var10 - var32.hitPaddingX(var42)) {
                                             var14 = 3501 ^ 1592384189 ^ var14;
                                             var14 = 9917 ^ 1077459777 ^ var14;

                                             label248:
                                             while (true) {
                                                long var63;
                                                int var10005 = (var63 = Ꮸ - (2347L ^ -4986335465770498671L)) == 0L ? 0 : (var63 < 0L ? -1 : 1);
                                                if (Ꮸ != (2347L ^ -4986335465770498671L)) {
                                                   if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                      while (true) {
                                                         long var64;
                                                         int var43 = (var64 = Ꮸ - (20340L ^ -6102104820527184848L)) == 0L ? 0 : (var64 < 0L ? -1 : 1);
                                                         if (Ꮸ != (20340L ^ -6102104820527184848L)) {
                                                            if (var43 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                               ConfigSliderTemplate.Style var33 = this.style;
                                                               int var45 = -693613172 >>> "\u0000\u0000".length();
                                                               long var54 = Ꮸ;

                                                               while (true) {
                                                                  long var55;
                                                                  switch ((int)var54) {
                                                                     case -1126878626:
                                                                        var55 = 4758L ^ 6492019174803482154L;
                                                                        break;
                                                                     case -7609364:
                                                                     default:
                                                                        if (var5 <= var10 + this.trackWidth(var3, 1615 ^ 1750299395) + var33.hitPaddingX(var45)
                                                                           )
                                                                         {
                                                                           var14 = 7639 ^ 479805864 ^ var14;
                                                                           var14 = -1988433496 >>> "\u0000\u0000".length() ^ var14;

                                                                           while (true) {
                                                                              long var65;
                                                                              int var46 = (var65 = Ꮸ - (28411L ^ 5923330560269893889L)) == 0L
                                                                                 ? 0
                                                                                 : (var65 < 0L ? -1 : 1);
                                                                              if (Ꮸ != (28411L ^ 5923330560269893889L)) {
                                                                                 if (var46 == (28436 ^ -28437)) {
                                                                                    int var48 = 30888 ^ 1215806103;
                                                                                    long var56 = Ꮸ;

                                                                                    while (true) {
                                                                                       long var57;
                                                                                       switch ((int)var56) {
                                                                                          case -7609364:
                                                                                          default:
                                                                                             if (var7 >= var11 - this.style.hitPaddingY(var48)) {
                                                                                                var14 = 958086376 >>> "\u0000\u0000".length() ^ var14;
                                                                                                var14 = 1498 ^ 106805798 ^ var14;

                                                                                                while (true) {
                                                                                                   long var66;
                                                                                                   int var49 = (var66 = Ꮸ - (1602L ^ 5791676802494562369L))
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var66 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (1602L ^ 5791676802494562369L)) {
                                                                                                      if (var49 == (3041 ^ -3042)) {
                                                                                                         int var51 = 15450 ^ 1215823461;
                                                                                                         long var58 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            long var59;
                                                                                                            switch ((int)var58) {
                                                                                                               case -1391832407:
                                                                                                                  var59 = 20889L ^ -4030078827536559690L;
                                                                                                                  break;
                                                                                                               case -7609364:
                                                                                                               default:
                                                                                                                  if (var7
                                                                                                                     <= var11 + this.style.hitPaddingY(var51)) {
                                                                                                                     var14 = 8954 ^ 1496372605 ^ var14;
                                                                                                                     int var12 = 15761 ^ 15760;
                                                                                                                     int var31 = 26771 ^ 1183874739;
                                                                                                                     long var37 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        long var38;
                                                                                                                        switch ((int)var37) {
                                                                                                                           case -1885363659:
                                                                                                                              var38 = 18501L
                                                                                                                                 ^ -2603415887816906449L;
                                                                                                                              break;
                                                                                                                           case -528109162:
                                                                                                                              var38 = 14923L
                                                                                                                                 ^ 5469121433533340970L;
                                                                                                                              break;
                                                                                                                           case -7609364:
                                                                                                                           default:
                                                                                                                              var14 = yisgxktumzugrjgz(
                                                                                                                                 var14, var31
                                                                                                                              );
                                                                                                                              return (boolean)var12;
                                                                                                                           case 649957857:
                                                                                                                              var38 = 24122L
                                                                                                                                 ^ 5696591464531723900L;
                                                                                                                        }

                                                                                                                        var37 = var38
                                                                                                                           / (8945L ^ -6712978132508346761L);
                                                                                                                     }
                                                                                                                  }

                                                                                                                  int var30 = 29812 ^ 498369031;
                                                                                                                  long var36 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var36) {
                                                                                                                        case -7609364:
                                                                                                                        default:
                                                                                                                           var14 = yisgxktumzugrjgz(
                                                                                                                              var14, var30
                                                                                                                           );
                                                                                                                           break label248;
                                                                                                                        case 1624897871:
                                                                                                                           var36 = (
                                                                                                                                 1282L ^ 5213562016423879614L
                                                                                                                              )
                                                                                                                              / (10863L ^ -6316639153090119176L);
                                                                                                                     }
                                                                                                                  }
                                                                                                               case 446606852:
                                                                                                                  var59 = 5892L ^ 4153680446760669192L;
                                                                                                                  break;
                                                                                                               case 651788229:
                                                                                                                  var59 = 24571L ^ 1329111563280523907L;
                                                                                                            }

                                                                                                            var58 = var59 / (27938L ^ -1939981511245766358L);
                                                                                                         }
                                                                                                      }

                                                                                                      int var50 = 810 ^ 1857446244;
                                                                                                   }
                                                                                                }
                                                                                             } else {
                                                                                                var14 = 4231 ^ 363828786 ^ var14;
                                                                                                break label248;
                                                                                             }
                                                                                          case 857857602:
                                                                                             var57 = 19157L ^ 2660277376308068570L;
                                                                                             break;
                                                                                          case 1479535141:
                                                                                             var57 = 13717L ^ 5139056642433942227L;
                                                                                       }

                                                                                       var56 = var57 / (20241L ^ 4793431246959565659L);
                                                                                    }
                                                                                 }

                                                                                 int var47 = 2209 ^ -1864847592;
                                                                              }
                                                                           }
                                                                        } else {
                                                                           label222:
                                                                           while (true) {
                                                                              long var10001 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10001) {
                                                                                    case -7609364:
                                                                                    default:
                                                                                       switch (ewghpsnuxtikprom.intfxjihstfbuyra(var14)) {
                                                                                          case 45998669:
                                                                                             var14 ^= -1381924224 >>> "\u0000\u0000".length();
                                                                                             break label248;
                                                                                          case 689198605:
                                                                                          default:
                                                                                             while (true) {
                                                                                                long var67;
                                                                                                int var10000 = (var67 = Ꮸ - (18400L ^ 5689959921266422166L))
                                                                                                      == 0L
                                                                                                   ? 0
                                                                                                   : (var67 < 0L ? -1 : 1);
                                                                                                if (Ꮸ != (18400L ^ 5689959921266422166L)) {
                                                                                                   if (var10000 == (21954 ^ -21955)) {
                                                                                                      IOException var28 = new IOException;
                                                                                                      long var34 = Ꮸ;

                                                                                                      while (true) {
                                                                                                         var34 = switch ((int)var34) {
                                                                                                               case -1275947729 -> 26138L
                                                                                                                  ^ 8252439280387272599L;
                                                                                                               default -> {
                                                                                                                  var28./* $VF: Unable to resugar constructor */<init>();
                                                                                                                  throw var28;
                                                                                                               }
                                                                                                               case 2104579901 -> 427L ^ -1779323205878539242L;
                                                                                                            }
                                                                                                            / (5300842752601521844L >>> "\u0000\u0000".length());
                                                                                                      }
                                                                                                   }

                                                                                                   var10000 = 23027 ^ -759850467;
                                                                                                }
                                                                                             }
                                                                                          case 974386473:
                                                                                             continue label222;
                                                                                          case 1177116512:
                                                                                             break label248;
                                                                                       }
                                                                                    case 447580825:
                                                                                       var10001 = 11177L ^ -4491965444366330946L;
                                                                                       break;
                                                                                    case 978403143:
                                                                                       var10001 = 30035L ^ 1572667437216485868L;
                                                                                       break;
                                                                                    case 1686995491:
                                                                                       var10001 = 23384L ^ -5870951008732372765L;
                                                                                 }

                                                                                 var10001 /= 17113L ^ -3473200071245412876L;
                                                                              }
                                                                           }
                                                                        }
                                                                     case 1157536986:
                                                                        var55 = 30847L ^ 4352383897510405516L;
                                                                  }

                                                                  var54 = var55 / (20344L ^ -2189464725489523310L);
                                                               }
                                                            }

                                                            int var44 = 18407 ^ -1219259043;
                                                         }
                                                      }
                                                   }

                                                   var10005 = 21871 ^ 1621452672;
                                                }
                                             }
                                          } else {
                                             var14 = 3484 ^ 901326800 ^ var14;
                                          }

                                          int var68 = "".length() >>> "\u0000\u0000".length();
                                          var14 = 27174 ^ 34897394 ^ var14;
                                          return (boolean)var68;
                                       case 598985775:
                                          var53 = (32446L ^ 3995973044016619066L) / (20022L ^ 707499608855766566L);
                                    }
                                 }
                              }

                              int var41 = 30034 ^ -1665421770;
                           }
                        }
                     }

                     var10004 = 29529 ^ 1432424698;
                  }
               }
            case 982593627:
               var10003 = 30177L ^ 6134064330060870108L;
               break;
            case 2064289021:
               var10003 = 16149L ^ 934052511162969529L;
         }

         var10003 /= 7835L ^ 3112695346661805552L;
      }
   }

   private void drawLabel(class_332 var1, class_327 var2, int var3, int var4, int var5, String var6, int var7) {
      int var10 = 4144 ^ 2008421904 ^ 18891 ^ 1556311284 ^ 23784 ^ 1171533485 ^ var7;
      var10 = 7093 ^ 1899929032 ^ var10;
      var10 = 20105 ^ 1680056827 ^ var10;
      int var10004 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
      long var10007 = Ꮸ;

      while (true) {
         switch ((int)var10007) {
            case -1621480448:
               var10007 = 20951L ^ 6724085905768144224L;
               break;
            case -7609364:
            default:
               ConfigSliderTemplate.Style var10006 = this.style;

               while (true) {
                  long var35;
                  int var10008 = (var35 = Ꮸ - (2913154955286548588L >>> "\u0000\u0000".length())) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                  if (var10008 != 0) {
                     if (var10008 == (24947 ^ -24948)) {
                        int var10005 = var5 - var10006.labelPadding(11381 ^ 1898507771) * (11461 ^ 11463);
                        long var20 = Ꮸ;

                        while (true) {
                           long var21;
                           switch ((int)var20) {
                              case -7609364:
                              default:
                                 var10004 = Math.max(var10004, var10005);
                                 long var17 = Ꮸ;

                                 while (true) {
                                    long var18;
                                    switch ((int)var17) {
                                       case -1936523462:
                                          var18 = 12769L ^ -1544244560142709062L;
                                          break;
                                       case -1677248358:
                                          var18 = 30236L ^ 806984435991453829L;
                                          break;
                                       case -7609364:
                                       default:
                                          while (true) {
                                             long var36;
                                             int var10003 = (var36 = Ꮸ - (23773L ^ 5019299992118170100L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                             if (Ꮸ != (23773L ^ 5019299992118170100L)) {
                                                if (var10003 == (9859 ^ -9860)) {
                                                   class_5250 var10002 = class_2561.method_43470(ConfigUi.fitText(var2, var6, var10004));
                                                   var10003 = var3
                                                      + var5 / ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                   long var22 = Ꮸ;

                                                   while (true) {
                                                      long var23;
                                                      switch ((int)var22) {
                                                         case -1651570396:
                                                            var23 = 4435L ^ 8957475037266416440L;
                                                            break;
                                                         case -1363537280:
                                                            var23 = 1750L ^ 5898894631438856262L;
                                                            break;
                                                         case -7609364:
                                                         default:
                                                            while (true) {
                                                               long var37;
                                                               int var30 = (var37 = Ꮸ - (5757L ^ -6564980805061634931L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                               if (Ꮸ != (5757L ^ -6564980805061634931L)) {
                                                                  if (var30 == (9561 ^ 9560)) {
                                                                     while (true) {
                                                                        long var38;
                                                                        int var24 = (var38 = Ꮸ - (27181L ^ -4420401832759925825L)) == 0L
                                                                           ? 0
                                                                           : (var38 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (27181L ^ -4420401832759925825L)) {
                                                                           if (var24 == (8838 ^ 8839)) {
                                                                              int var26 = 28597 ^ 1020167571;
                                                                              var10007 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10007) {
                                                                                    case -1178667407:
                                                                                       var10007 = 27534L ^ 5569430019902155014L;
                                                                                       break;
                                                                                    case -7609364:
                                                                                    default:
                                                                                       while (true) {
                                                                                          long var39;
                                                                                          int var27 = (var39 = Ꮸ - (6585L ^ 4458521910433762894L)) == 0L
                                                                                             ? 0
                                                                                             : (var39 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (6585L ^ 4458521910433762894L)) {
                                                                                             if (var27 == (23700 ^ -23701)) {
                                                                                                var1.method_27534(
                                                                                                   var2,
                                                                                                   var10002,
                                                                                                   var10003,
                                                                                                   var4 + this.style.labelTop(17422 ^ 1853461290),
                                                                                                   this.palette.text(var26)
                                                                                                );
                                                                                                var10 = 3468 ^ 1346021395 ^ var10;
                                                                                                return;
                                                                                             }

                                                                                             int var28 = 19529 ^ -1111994692;
                                                                                          }
                                                                                       }
                                                                                    case 1901010816:
                                                                                       var10007 = 11094L ^ -1359747477233963255L;
                                                                                       break;
                                                                                    case 2110801939:
                                                                                       var10007 = 28628L ^ 7137155416944085510L;
                                                                                 }

                                                                                 var10007 /= 1472L ^ 1617957745893572511L;
                                                                              }
                                                                           }

                                                                           int var25 = 11114 ^ -596418029;
                                                                        }
                                                                     }
                                                                  }

                                                                  int var31 = 2566 ^ -1963413757;
                                                               }
                                                            }
                                                         case 753759996:
                                                            var23 = 20708L ^ -5168228462333840933L;
                                                      }

                                                      var22 = var23 / (13659L ^ 581578064348347479L);
                                                   }
                                                }

                                                var10003 = 27772 ^ 1978046927;
                                             }
                                          }
                                       case 1872455590:
                                          var18 = 18457L ^ -6254824382624589944L;
                                    }

                                    var17 = var18 / (7887639384778550928L >>> "\u0000\u0000".length());
                                 }
                              case 314869854:
                                 var21 = 21515L ^ -1108661276794808948L;
                                 break;
                              case 1080949406:
                                 var21 = 14831L ^ -7855080644750948308L;
                                 break;
                              case 1477664141:
                                 var21 = 23890L ^ 7107331377389157464L;
                           }

                           var20 = var21 / (26761L ^ 4691764189880355632L);
                        }
                     }

                     var10008 = 26811 ^ -524383315;
                  }
               }
            case 1959894128:
               var10007 = 894L ^ -1398820695934295455L;
         }

         var10007 /= 17790L ^ -6824360031583307032L;
      }
   }

   public int trackX(int var1, int var2) {
      int var5 = 2066094496 >>> "\u0000\u0000".length()
         ^ "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         ^ 1445399391
         ^ 31271
         ^ 1171523682
         ^ var2;
      var5 = 25190 ^ 1931225512 ^ var5;

      while (true) {
         long var9;
         int var10002 = (var9 = Ꮸ - (8731L ^ -5256022475065550421L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (8731L ^ -5256022475065550421L)) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var10;
                  int var10003 = (var10 = Ꮸ - (31108L ^ -4606770539485557696L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (31108L ^ -4606770539485557696L)) {
                     if (var10003 == (28695 ^ 28694)) {
                        return var1 + this.style.trackPadding(15291 ^ 818726344);
                     }

                     var10003 = 32333 ^ -1280296619;
                  }
               }
            }

            var10002 = 24551 ^ 1686830847;
         }
      }
   }

   public int trackY(int var1, int var2, int var3) {
      int var6 = -385822500 >>> "\u0000\u0000".length() ^ 27189 ^ 1542621975 ^ 20841 ^ 1171530540 ^ var3;
      var6 = 14668 ^ 1785678931 ^ var6;
      int var10000 = var1 + var2;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -588052681:
               var10002 = 6720L ^ 4923561331693110810L;
               break;
            case -365947038:
               var10002 = 7358581956923443488L >>> "\u0000\u0000".length();
               break;
            case -7609364:
            default:
               ConfigSliderTemplate.Style var10001 = this.style;
               int var8 = 408958168 >>> "\u0000\u0000".length();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -7609364:
                     default:
                        return var10000 - var10001.trackBottom(var8);
                     case 1649649931:
                        var10003 = 28288L ^ 5264465834604160610L;
                        break;
                     case 2121072679:
                        var10003 = 20249L ^ 7643174427435466594L;
                  }

                  var10003 /= 12908L ^ -1754256078435007924L;
               }
         }

         var10002 /= -5222252026102691836L >>> "\u0000\u0000".length();
      }
   }

   public static String oqeltgnihd(byte[] var0, byte[] var1, int var2) {
      while (true) {
         long var21;
         int var10001 = (var21 = Ꮸ - (4032L ^ -7449117587460455048L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
         if (Ꮸ != (4032L ^ -7449117587460455048L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               String var10000 = Integer.toString(var2);
               long var17 = Ꮸ;

               while (true) {
                  long var18;
                  switch ((int)var17) {
                     case -7609364:
                     default:
                        byte[] var3 = var10000.getBytes();

                        for (int var4 = 3125 ^ 3125; var4 < var0.length; var4 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           byte var6 = var0[var4];
                           int var12 = var4 % var3.length;
                           byte var10 = var3[var12];
                           int var7 = var6 ^ var10;
                           var0[var4] = (byte)var7;
                           byte var8 = var0[var4];
                           int var13 = var4 % var1.length;
                           byte var11 = var1[var13];
                           int var9 = var8 ^ var11;
                           var0[var4] = (byte)var9;
                        }

                        while (true) {
                           long var22;
                           int var14 = (var22 = Ꮸ - (25153L ^ 5448575465257390325L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                           if (Ꮸ != (25153L ^ 5448575465257390325L)) {
                              if (var14 == (2036 ^ -2037)) {
                                 String var5 = new String;

                                 while (true) {
                                    long var23;
                                    int var10002 = (var23 = Ꮸ - (6306L ^ -4896142743472638292L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                    if (Ꮸ != (6306L ^ -4896142743472638292L)) {
                                       if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -1513687547:
                                                   var10003 = 13412L ^ -3235472369593893327L;
                                                   break;
                                                case -7609364:
                                                default:
                                                   var5./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var5));
                                                case 732127089:
                                                   var10003 = 7920848885773692644L >>> "\u0000\u0000".length();
                                             }

                                             var10003 /= 8466403510383667416L >>> "\u0000\u0000".length();
                                          }
                                       }

                                       var10002 = 28383 ^ 387413567;
                                    }
                                 }
                              }

                              int var15 = 17947 ^ -1251287602;
                           }
                        }
                     case 34931415:
                        var18 = 24118L ^ -9120539208474021126L;
                        break;
                     case 794983073:
                        var18 = 30426L ^ -651565872658741126L;
                  }

                  var17 = var18 / (19687L ^ -8712142967650836981L);
               }
            }

            var10001 = 249385920 >>> "\u0000\u0000".length();
         }
      }
   }

   public int handleX(int var1, int var2, float var3, int var4) {
      int var7 = 8424 ^ 1345053119 ^ 1544391836 >>> "\u0000\u0000".length() ^ 20900 ^ 1171530721 ^ var4;
      var7 = 5166 ^ 1472430063 ^ var7;

      while (true) {
         long var13;
         int var10003 = (var13 = Ꮸ - (3977L ^ 5193716746956948348L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
         if (Ꮸ != (3977L ^ 5193716746956948348L)) {
            if (var10003 == (29889 ^ -29890)) {
               int var10000 = this.trackX(var1, 951647288 >>> "\u0000\u0000".length());
               var10003 = 13350 ^ 1750286698;
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -7609364:
                     default:
                        while (true) {
                           long var14;
                           int var10002 = (var14 = Ꮸ - (1887L ^ -8514011727578606056L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                           if (Ꮸ != (1887L ^ -8514011727578606056L)) {
                              if (var10002 == (8735 ^ 8734)) {
                                 return var10000 + Math.round(this.trackWidth(var2, var10003) * var3);
                              }

                              var10002 = 4694 ^ -864616152;
                           }
                        }
                     case 131353291:
                        var10004 = 21470L ^ -4095166855999625273L;
                        break;
                     case 783776965:
                        var10004 = 22722L ^ 4728247820492078098L;
                        break;
                     case 1028221756:
                        var10004 = 26051L ^ -2226133012426513198L;
                  }

                  var10004 /= 9787L ^ -3031157981200334466L;
               }
            }

            var10003 = 17385 ^ 1664454259;
         }
      }
   }

   public record Palette(int track, int fill, int shadow, int marker, int text) {
      private static byte[] yiqouxoiuf;
      private transient int 5IZRA7VaXq;
      private static int YFOIOMe4ph;
      public static long Ꮸ;

      public static String blcuxrsuii(byte[] var0, int var1) {
         while (true) {
            long var25;
            int var10001 = (var25 = Ꮸ - (22329L ^ -5123557682515475972L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
            if (Ꮸ != (22329L ^ -5123557682515475972L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  while (true) {
                     long var26;
                     var10001 = (var26 = Ꮸ - (23418L ^ -5964976266420214571L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                     if (Ꮸ != (23418L ^ -5964976266420214571L)) {
                        if (var10001 == (6752 ^ 6753)) {
                           byte[] var2 = Integer.toString(var1).getBytes();

                           label94:
                           for (int var3 = "".length() >>> "\u0000\u0000".length(); var3 < var0.length; var3 += 22760 ^ 22761) {
                              byte var5 = var0[var3];
                              int var12 = var3 % var2.length;
                              byte var9 = var2[var12];
                              int var6 = var5 ^ var9;
                              var0[var3] = (byte)var6;
                              byte var7 = var0[var3];

                              while (true) {
                                 long var27;
                                 int var10000 = (var27 = Ꮸ - (6819807916134385784L >>> "\u0000\u0000".length())) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                 if (var10000 != 0) {
                                    if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       byte[] var10 = yiqouxoiuf;
                                       long var16 = Ꮸ;

                                       while (true) {
                                          long var17;
                                          switch ((int)var16) {
                                             case -1606193647:
                                                var17 = 24417L ^ 5429548245973073108L;
                                                break;
                                             case -1061906937:
                                             default:
                                                byte[] var14 = yiqouxoiuf;
                                                int var13 = var3 % var14.length;
                                                byte var11 = var10[var13];
                                                int var8 = var7 ^ var11;
                                                var0[var3] = (byte)var8;
                                                continue label94;
                                             case 1979314109:
                                                var17 = 684L ^ 1987796736970228540L;
                                          }

                                          var16 = var17 / (20445L ^ -355043237588084914L);
                                       }
                                    }

                                    var10000 = 12285 ^ -917854707;
                                 }
                              }
                           }

                           while (true) {
                              long var28;
                              int var18 = (var28 = Ꮸ - (3440L ^ 5075441043442919159L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                              if (Ꮸ != (3440L ^ 5075441043442919159L)) {
                                 if (var18 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    String var4 = new String;

                                    while (true) {
                                       long var29;
                                       int var10002 = (var29 = Ꮸ - (8906L ^ -1843768687777787833L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                       if (Ꮸ != (8906L ^ -1843768687777787833L)) {
                                          if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             long var10003 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10003) {
                                                   case -2047269956:
                                                      var10003 = 10493L ^ -6654577961511080337L;
                                                      break;
                                                   case -1061906937:
                                                   default:
                                                      var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                      return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                   case 549794621:
                                                      var10003 = 2812233305332354380L >>> "\u0000\u0000".length();
                                                }

                                                var10003 /= 5829372495650052668L >>> "\u0000\u0000".length();
                                             }
                                          }

                                          var10002 = 1447 ^ -365082381;
                                       }
                                    }
                                 }

                                 var18 = 1045 ^ -722033687;
                              }
                           }
                        }

                        var10001 = 13998 ^ 2142633657;
                     }
                  }
               }

               var10001 = 31678 ^ 686188413;
            }
         }
      }

      public int shadow(int var1) {
         int var4 = 2075695988 >>> "\u0000\u0000".length() ^ 1116 ^ 1108093435 ^ 29659 ^ 1647735638 ^ var1;
         var4 = 23024 ^ 66543406 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1385914669:
                  var10001 = 20888L ^ 4887289082889376661L;
                  break;
               case -1252159121:
                  var10001 = 13930L ^ -6124444909062361533L;
                  break;
               case -1061906937:
               default:
                  return this.shadow;
               case 517417671:
                  var10001 = 7203L ^ 4934719679584454392L;
            }

            var10001 /= 4849L ^ 5278260437362435833L;
         }
      }

      private static int oyetmcxvbibgjoen(int var0, int var1) {
         return var0 ^ var1;
      }

      @Override
      public final String toString() {
         int var3 = 2361 ^ 358127424 ^ 11059 ^ 885170176 ^ 20702 ^ 1647726675;
         var3 = 1927 ^ 1666385319 ^ var3;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1061906937:
               default:
                  return ObjectMethods.bootstrap<"toString",ConfigSliderTemplate.Palette,"track;fill;shadow;marker;text",ConfigSliderTemplate.Palette::track,ConfigSliderTemplate.Palette::fill,ConfigSliderTemplate.Palette::shadow,ConfigSliderTemplate.Palette::marker,ConfigSliderTemplate.Palette::text>(
                     this
                  );
               case -345594715:
                  var10001 = (-6326547886809162784L >>> "\u0000\u0000".length()) / (20993L ^ 2033944047981536928L);
            }
         }
      }

      @Override
      public final int hashCode() {
         int var3 = 24985 ^ 202744000 ^ 14839 ^ 1857663722 ^ 28134 ^ 1647734123;
         var3 = -867740964 >>> "\u0000\u0000".length() ^ var3;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1983026275:
                  var10001 = -6364036710136043776L >>> "\u0000\u0000".length();
                  break;
               case -1061906937:
               default:
                  return ObjectMethods.bootstrap<"hashCode",ConfigSliderTemplate.Palette,"track;fill;shadow;marker;text",ConfigSliderTemplate.Palette::track,ConfigSliderTemplate.Palette::fill,ConfigSliderTemplate.Palette::shadow,ConfigSliderTemplate.Palette::marker,ConfigSliderTemplate.Palette::text>(
                     this
                  );
               case -343386046:
                  var10001 = 26255L ^ -210135084979901221L;
            }

            var10001 /= 14234L ^ -701686056957572335L;
         }
      }

      public int text(int var1) {
         int var4 = 802862928 >>> "\u0000\u0000".length() ^ 746585604 >>> "\u0000\u0000".length() ^ 9427 ^ 1647715422 ^ var1;
         var4 = 13186 ^ 1586783981 ^ var4;

         while (true) {
            long var7;
            int var10001 = (var7 = Ꮸ - (685L ^ -8408145520679302456L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (685L ^ -8408145520679302456L)) {
               if (var10001 == (28415 ^ 28414)) {
                  return this.text;
               }

               var10001 = 8390 ^ 1093917860;
            }
         }
      }

      public int fill(int var1) {
         int var4 = 18590 ^ 1973801938 ^ 5394 ^ 307123928 ^ 573 ^ 1647706800 ^ var1;
         var4 = 15592 ^ 329521417 ^ var4;

         while (true) {
            long var7;
            int var10001 = (var7 = Ꮸ - (30652L ^ -8408834946897320994L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (30652L ^ -8408834946897320994L)) {
               if (var10001 == (27158 ^ 27159)) {
                  return this.fill;
               }

               var10001 = 28919 ^ -14994021;
            }
         }
      }

      @Override
      public final boolean equals(Object var1) {
         int var4 = 30691 ^ 1182418359 ^ 22796 ^ 1935159853 ^ 30106 ^ 1647736087;
         var4 = 1996329356 >>> "\u0000\u0000".length() ^ var4;

         while (true) {
            long var7;
            int var10002 = (var7 = Ꮸ - (8415L ^ -4083357542344743964L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (8415L ^ -4083357542344743964L)) {
               if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  return ObjectMethods.bootstrap<"equals",ConfigSliderTemplate.Palette,"track;fill;shadow;marker;text",ConfigSliderTemplate.Palette::track,ConfigSliderTemplate.Palette::fill,ConfigSliderTemplate.Palette::shadow,ConfigSliderTemplate.Palette::marker,ConfigSliderTemplate.Palette::text>(
                     this, var1
                  );
               }

               var10002 = 1996547432 >>> "\u0000\u0000".length();
            }
         }
      }

      public Palette(int param1, int nullx, int nullxx, int nullxxx, int nullxxxx, int nullxxxxx) {
         int var9 = 7191 ^ 1859518514 ^ 19468 ^ 241599013;

         while (true) {
            long var41;
            int var10001 = (var41 = Ꮸ - (8456L ^ -8348368128565118542L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
            if (Ꮸ != (8456L ^ -8348368128565118542L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  super();

                  label184:
                  while (true) {
                     long var18 = Ꮸ;

                     while (true) {
                        long var19;
                        switch ((int)var18) {
                           case -1061906937:
                           default:
                              switch (ewghpsnuxtikprom.intfxjihstfbuyra(var9)) {
                                 case 190248519:
                                    var9 = 1417 ^ 1784340865 ^ var9;
                                 case 1440333830:
                                    int var16 = 3489 ^ 2045850641;
                                    var10001 = 29009 ^ 473134072;
                                    byte[] var11 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                          .length()
                                       >>> "\u0000\u0000".length()];
                                    var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(23805 ^ -23724);
                                    var11[3505 ^ 3507] = (byte)(26509 ^ 26554);
                                    var11["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
                                    var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                          .length()
                                       >>> "\u0000\u0000".length()] = (byte)(11947 ^ 11934);
                                    var11[21188 ^ 21187] = (byte)(200 >>> "\u0000\u0000".length());
                                    var11[9554 ^ 9562] = (byte)(19617 ^ 19607);
                                    var11["".length() >>> "\u0000\u0000".length()] = (byte)(24981 ^ 24998);
                                    var11[20313 ^ 20316] = (byte)(216 >>> "\u0000\u0000".length());
                                    var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(220
                                       >>> "\u0000\u0000".length());
                                    var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                       >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());

                                    while (true) {
                                       long var42;
                                       int var10003 = (var42 = Ꮸ - (21717L ^ -3630229004988103431L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                                       if (Ꮸ != (21717L ^ -3630229004988103431L)) {
                                          if (var10003 == (23232 ^ 23233)) {
                                             var9 = var16 ^ var10001 ^ Integer.parseInt(new String(var11)) ^ nullxxxxx;
                                             var10001 = 30808 ^ 1298537768;
                                             long var24 = Ꮸ;

                                             while (true) {
                                                switch ((int)var24) {
                                                   case -1423186300:
                                                      var24 = 32576L ^ -6083848921627572993L;
                                                      break;
                                                   case -1061906937:
                                                   default:
                                                      var10001 ^= YFOIOMe4ph;
                                                      var24 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var24) {
                                                            case -1061906937:
                                                            default:
                                                               this.5IZRA7VaXq = var10001;

                                                               while (true) {
                                                                  long var43;
                                                                  int var28 = (var43 = Ꮸ - (29552L ^ -1327158341525481416L)) == 0L ? 0 : (var43 < 0L ? -1 : 1);
                                                                  if (Ꮸ != (29552L ^ -1327158341525481416L)) {
                                                                     if (var28 == (31368 ^ 31369)) {
                                                                        var9 = oyetmcxvbibgjoen(var9, 671 ^ 2112499137);
                                                                        var24 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var24) {
                                                                              case -1061906937:
                                                                              default:
                                                                                 this.track = var1;
                                                                                 var24 = Ꮸ;

                                                                                 while (true) {
                                                                                    switch ((int)var24) {
                                                                                       case -1061906937:
                                                                                       default:
                                                                                          this.fill = nullx;
                                                                                          var24 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var24) {
                                                                                                case -1205188877:
                                                                                                   var24 = 15335L ^ 7483789544878852419L;
                                                                                                   break;
                                                                                                case -1061906937:
                                                                                                default:
                                                                                                   this.shadow = nullxx;

                                                                                                   while (true) {
                                                                                                      long var44;
                                                                                                      int var36 = (var44 = Ꮸ - (22989L ^ 2434126146635623085L))
                                                                                                            == 0L
                                                                                                         ? 0
                                                                                                         : (var44 < 0L ? -1 : 1);
                                                                                                      if (Ꮸ != (22989L ^ 2434126146635623085L)) {
                                                                                                         if (var36
                                                                                                            == "\u0000\u0000\u0000\u0000".length()
                                                                                                               >>> "\u0000\u0000".length()) {
                                                                                                            this.marker = nullxxx;
                                                                                                            var24 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               switch ((int)var24) {
                                                                                                                  case -1616254046:
                                                                                                                     var24 = 12587L ^ -153847111626875655L;
                                                                                                                     break;
                                                                                                                  case -1061906937:
                                                                                                                  default:
                                                                                                                     this.text = nullxxxx;
                                                                                                                     return;
                                                                                                                  case -632024637:
                                                                                                                     var24 = 32739L ^ -4195232487053796641L;
                                                                                                               }

                                                                                                               var24 /= 29337L ^ -891128498170450668L;
                                                                                                            }
                                                                                                         }

                                                                                                         int var37 = 9936 ^ 1179129983;
                                                                                                      }
                                                                                                   }
                                                                                                case -708309228:
                                                                                                   var24 = 16866L ^ 9145058570003840630L;
                                                                                                   break;
                                                                                                case 76009229:
                                                                                                   var24 = 10179L ^ -1982042392209032206L;
                                                                                             }

                                                                                             var24 /= 2866L ^ -8532085194255581489L;
                                                                                          }
                                                                                       case -448976177:
                                                                                          var24 = 17508L ^ -6503551980117560429L;
                                                                                          break;
                                                                                       case 1691534754:
                                                                                          var24 = 5598834171331019728L >>> "\u0000\u0000".length();
                                                                                    }

                                                                                    var24 /= 19035L ^ -3272910804940810016L;
                                                                                 }
                                                                              case -35355835:
                                                                                 var24 = 24671L ^ -5113238853996948411L;
                                                                                 break;
                                                                              case 1664249291:
                                                                                 var24 = 6521L ^ 7607995787916360574L;
                                                                           }

                                                                           var24 /= 14487L ^ 7654987836613516200L;
                                                                        }
                                                                     }

                                                                     int var29 = 32019 ^ -744140427;
                                                                  }
                                                               }
                                                            case -414993779:
                                                               var24 = 28695L ^ 3891770090124913340L;
                                                               break;
                                                            case 456173053:
                                                               var24 = 8022420438884687884L >>> "\u0000\u0000".length();
                                                         }

                                                         var24 /= 21507L ^ -4299449554312846090L;
                                                      }
                                                   case 95733995:
                                                      var24 = 11700L ^ 5788498301153265376L;
                                                      break;
                                                   case 2083388148:
                                                      var24 = 2836L ^ 5129181031381286053L;
                                                }

                                                var24 /= 27195L ^ 1713267445119644398L;
                                             }
                                          }

                                          var10003 = 8250 ^ 1293867427;
                                       }
                                    }
                                 case 482913402:
                                    continue label184;
                                 case 1487571004:
                                 default:
                                    long var10000 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10000) {
                                          case -1061906937:
                                          default:
                                             IllegalAccessException var15 = new IllegalAccessException;
                                             long var10002 = Ꮸ;

                                             while (true) {
                                                var10002 = switch ((int)var10002) {
                                                   case -2065242192 -> 27219L ^ -4923679116460649215L;
                                                   case -1523755979 -> 26780L ^ 7852983384990228058L;
                                                   default -> {
                                                      var15./* $VF: Unable to resugar constructor */<init>();
                                                      throw var15;
                                                   }
                                                } / (29597L ^ 8871701341112575589L);
                                             }
                                          case 1390399152:
                                             var10000 = (19781L ^ -4505869566432415078L) / (338766849338572788L >>> "\u0000\u0000".length());
                                       }
                                    }
                              }
                           case -178852761:
                              var19 = 12016L ^ -2875232581112672128L;
                              break;
                           case 106461294:
                              var19 = 16707L ^ -5205951102117902461L;
                              break;
                           case 837992679:
                              var19 = 31242L ^ -3303196600609078545L;
                        }

                        var18 = var19 / (-1213715214046729968L >>> "\u0000\u0000".length());
                     }
                  }
               }

               var10001 = 16837 ^ -288500000;
            }
         }
      }

      static {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -1061906937:
               default:
                  byte[] var5 = oddjnfzihqhsnss();
                  long var10001 = Ꮸ;

                  while (true) {
                     switch ((int)var10001) {
                        case -1531733273:
                           var10001 = -8703214201581252568L >>> "\u0000\u0000".length();
                           break;
                        case -1061906937:
                        default:
                           yiqouxoiuf = var5;
                           var10000 = Ꮸ;

                           while (true) {
                              switch ((int)var10000) {
                                 case -1081601830:
                                    var10000 = 30787L ^ -8833182005939445450L;
                                    break;
                                 case -1061906937:
                                 default:
                                    Random var8 = new Random;
                                    long var10002 = 6794L ^ 8829542514437646803L;
                                    long var10003 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10003) {
                                          case -1836490045:
                                             var10003 = (4102L ^ -6798106347144309854L) / (29512L ^ -5995919444319707434L);
                                             break;
                                          case -1061906937:
                                          default:
                                             var8./* $VF: Unable to resugar constructor */<init>(var10002);

                                             while (true) {
                                                long var14;
                                                int var10 = (var14 = Ꮸ - (24442L ^ 2745822836752020528L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                                if (Ꮸ != (24442L ^ 2745822836752020528L)) {
                                                   if (var10 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                      int var3 = var8.nextInt();

                                                      while (true) {
                                                         long var15;
                                                         int var12 = (var15 = Ꮸ - (17953L ^ -9155351512463059301L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                                         if (Ꮸ != (17953L ^ -9155351512463059301L)) {
                                                            if (var12 == (14621 ^ 14620)) {
                                                               YFOIOMe4ph = 16680 ^ -935448739 ^ var3;
                                                               return;
                                                            }

                                                            int var13 = 1809264568 >>> "\u0000\u0000".length();
                                                         }
                                                      }
                                                   }

                                                   int var11 = 22219 ^ -281122309;
                                                }
                                             }
                                       }
                                    }
                                 case -277134773:
                                    var10000 = 23107L ^ -3831948439394300558L;
                                    break;
                                 case 101683420:
                                    var10000 = 3723L ^ -1905532980947339478L;
                              }

                              var10000 /= 15691L ^ -240580539636782071L;
                           }
                        case -798597587:
                           var10001 = 14304L ^ -3088722999771527162L;
                           break;
                        case -16823324:
                           var10001 = 5864L ^ 6443653656441419478L;
                     }

                     var10001 /= 7101L ^ 5087472777540706451L;
                  }
               case 552874919:
                  var10000 = 4440L ^ 8572491474070867982L;
                  break;
               case 682393877:
                  var10000 = 3349L ^ -5534525141429973453L;
                  break;
               case 896493105:
                  var10000 = 14595L ^ -880468166594630961L;
            }

            var10000 /= 7387L ^ 676936223833736669L;
         }
      }

      public int track(int var1) {
         int var4 = 11960 ^ 783622550 ^ 13538 ^ 692682971 ^ 18488 ^ 1647724725 ^ var1;
         var4 = 27722 ^ 93828992 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1061906937:
               default:
                  return this.track;
               case -335522275:
                  var10001 = 16614L ^ 8085621840190636888L;
                  break;
               case -33024915:
                  var10001 = 10402L ^ -1491648634129666171L;
                  break;
               case 531970129:
                  var10001 = 427L ^ 4421758833808294772L;
            }

            var10001 /= 4493L ^ -6381713308762846866L;
         }
      }

      private static byte[] oddjnfzihqhsnss() {
         byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
         var10000[20616 ^ 20616] = (byte)(324 >>> "\u0000\u0000".length());
         var10000[30249 ^ 30248] = (byte)(484 >>> "\u0000\u0000".length());
         var10000[2812 ^ 2814] = (byte)(500 >>> "\u0000\u0000".length());
         return var10000;
      }

      public int marker(int var1) {
         int var4 = 53471860 >>> "\u0000\u0000".length() ^ 7229 ^ 1464851995 ^ 169 ^ 1647706148 ^ var1;
         var4 = -1851433744 >>> "\u0000\u0000".length() ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1181462855:
                  var10001 = 824L ^ 6710967912660639183L;
                  break;
               case -1061906937:
               default:
                  return this.marker;
               case -698705027:
                  var10001 = 22790L ^ -5551994356322935065L;
                  break;
               case 944988708:
                  var10001 = 6458L ^ -1204266477115265325L;
            }

            var10001 /= 8733404318712657296L >>> "\u0000\u0000".length();
         }
      }
   }

   public record Style(
      int trackPadding, int trackBottom, int handleHalfWidth, int handleHalfHeight, int hitPaddingX, int hitPaddingY, int labelTop, int labelPadding
   ) {
      private static int KjTEugyPnu;
      private transient int 8ZPBH6PHFm;
      private static byte[] qobvecdqhe;
      private static long Ꮸ;

      public int handleHalfWidth(int var1) {
         int var4 = 9114 ^ 784464779 ^ 564986320 >>> "\u0000\u0000".length() ^ 19727 ^ 316033619 ^ var1;
         var4 = 11381 ^ 2143493630 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case 469610445:
                  var10001 = 325508868018093412L >>> "\u0000\u0000".length();
                  break;
               case 540613710:
               default:
                  return this.handleHalfWidth;
               case 2071704042:
                  var10001 = 24144L ^ 8622255905661611286L;
            }

            var10001 /= 3408L ^ 8202604819555081260L;
         }
      }

      public int hitPaddingY(int var1) {
         int var4 = 1660274640 >>> "\u0000\u0000".length() ^ 13942 ^ 2108388812 ^ 16891 ^ 316032679 ^ var1;
         var4 = 29060 ^ 1666634859 ^ var4;

         while (true) {
            long var7;
            int var10001 = (var7 = Ꮸ - (11699L ^ -3133156019625176027L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (11699L ^ -3133156019625176027L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  return this.hitPaddingY;
               }

               var10001 = 29674 ^ -586767906;
            }
         }
      }

      @Override
      public final String toString() {
         int var3 = 32183 ^ 1465327810 ^ 29097 ^ 1143143755 ^ 7897 ^ 316021125;
         var3 = 28207 ^ 1531577244 ^ var3;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case 399416469:
                  var10001 = (29749L ^ 3979331316443367488L) / (4135L ^ -3054024854717621470L);
                  break;
               case 540613710:
               default:
                  return ObjectMethods.bootstrap<"toString",ConfigSliderTemplate.Style,"trackPadding;trackBottom;handleHalfWidth;handleHalfHeight;hitPaddingX;hitPaddingY;labelTop;labelPadding",ConfigSliderTemplate.Style::trackPadding,ConfigSliderTemplate.Style::trackBottom,ConfigSliderTemplate.Style::handleHalfWidth,ConfigSliderTemplate.Style::handleHalfHeight,ConfigSliderTemplate.Style::hitPaddingX,ConfigSliderTemplate.Style::hitPaddingY,ConfigSliderTemplate.Style::labelTop,ConfigSliderTemplate.Style::labelPadding>(
                     this
                  );
            }
         }
      }

      @Override
      public final boolean equals(Object var1) {
         int var4 = 23173 ^ 322665677 ^ 18452 ^ 62399716 ^ 1264065904 >>> "\u0000\u0000".length();
         var4 = 25213 ^ 547024822 ^ var4;
         long var10002 = Ꮸ;

         while (true) {
            switch ((int)var10002) {
               case -869362786:
                  var10002 = 24353L ^ 5947323726180852810L;
                  break;
               case 540613710:
               default:
                  return ObjectMethods.bootstrap<"equals",ConfigSliderTemplate.Style,"trackPadding;trackBottom;handleHalfWidth;handleHalfHeight;hitPaddingX;hitPaddingY;labelTop;labelPadding",ConfigSliderTemplate.Style::trackPadding,ConfigSliderTemplate.Style::trackBottom,ConfigSliderTemplate.Style::handleHalfWidth,ConfigSliderTemplate.Style::handleHalfHeight,ConfigSliderTemplate.Style::hitPaddingX,ConfigSliderTemplate.Style::hitPaddingY,ConfigSliderTemplate.Style::labelTop,ConfigSliderTemplate.Style::labelPadding>(
                     this, var1
                  );
               case 1739287370:
                  var10002 = 29834L ^ -3432261807057505678L;
                  break;
               case 2042121324:
                  var10002 = 3128L ^ 5165944933198642488L;
            }

            var10002 /= 31260L ^ 7508300146305774053L;
         }
      }

      private static byte[] kcgwqgcacwsudbv() {
         byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var10000[18108 ^ 18108] = (byte)(140 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(24008 ^ 23960);
         var10000[7675 ^ 7673] = (byte)(9102 ^ 9186);
         var10000[10055 ^ 10052] = (byte)(17684 ^ 17752);
         var10000[23015 ^ 23011] = (byte)(452 >>> "\u0000\u0000".length());
         var10000[13207 ^ 13202] = (byte)(484 >>> "\u0000\u0000".length());
         var10000[32129 ^ 32135] = (byte)(436 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(392 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(15883 ^ 15972);
         var10000[29413 ^ 29420] = (byte)(360 >>> "\u0000\u0000".length());
         var10000[21900 ^ 21894] = (byte)(243 ^ 253);
         var10000[11168 ^ 11179] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length());
         var10000[8291 ^ 8303] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(26582 ^ 26558);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(29547 ^ 29463);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(252 >>> "\u0000\u0000".length());
         var10000[3860 ^ 3845] = (byte)(31013 ^ 30995);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(9085 ^ 9075);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(30051 ^ 29989);
         return var10000;
      }

      @Override
      public final int hashCode() {
         int var3 = 3711 ^ 849472751 ^ 9952 ^ 509192748 ^ 16505 ^ 316032805;
         var3 = 13935 ^ 580548423 ^ var3;

         while (true) {
            long var6;
            int var10001 = (var6 = Ꮸ - (31773L ^ -1888968440347210273L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
            if (Ꮸ != (31773L ^ -1888968440347210273L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  return ObjectMethods.bootstrap<"hashCode",ConfigSliderTemplate.Style,"trackPadding;trackBottom;handleHalfWidth;handleHalfHeight;hitPaddingX;hitPaddingY;labelTop;labelPadding",ConfigSliderTemplate.Style::trackPadding,ConfigSliderTemplate.Style::trackBottom,ConfigSliderTemplate.Style::handleHalfWidth,ConfigSliderTemplate.Style::handleHalfHeight,ConfigSliderTemplate.Style::hitPaddingX,ConfigSliderTemplate.Style::hitPaddingY,ConfigSliderTemplate.Style::labelTop,ConfigSliderTemplate.Style::labelPadding>(
                     this
                  );
               }

               var10001 = 30414 ^ 508707810;
            }
         }
      }

      public int trackBottom(int var1) {
         int var4 = 27173 ^ 461430682 ^ 8754 ^ 500007286 ^ 1264065904 >>> "\u0000\u0000".length() ^ var1;
         var4 = 20013 ^ 1906615692 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -2109054030:
                  var10001 = 256433456722078200L >>> "\u0000\u0000".length();
                  break;
               case 385269639:
                  var10001 = -5392676452529895752L >>> "\u0000\u0000".length();
                  break;
               case 540613710:
               default:
                  return this.trackBottom;
               case 2066856513:
                  var10001 = 24558L ^ -3152471903844479400L;
            }

            var10001 /= 24679L ^ -1230517971211696153L;
         }
      }

      public Style(int param1, int nullx, int nullxx, int nullxxx, int nullxxxx, int nullxxxxx, int nullxxxxxx, int nullxxxxxxx, int nullxxxxxxxx) {
         int var12 = -250820956 >>> "\u0000\u0000".length() ^ 3970 ^ 435212455;

         while (true) {
            long var40;
            int var10001 = (var40 = Ꮸ - (25754L ^ -8931868309964998494L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
            if (Ꮸ != (25754L ^ -8931868309964998494L)) {
               if (var10001 == (435 ^ 434)) {
                  super();
                  var10001 = 11833 ^ 750037864;
                  long var10002 = Ꮸ;

                  while (true) {
                     switch ((int)var10002) {
                        case -298439303:
                           var10002 = 19921L ^ 2267960613165308964L;
                           break;
                        case 540613710:
                        default:
                           var12 = ozpdebdjashsclvs(var12, var10001);
                           int var10000 = 22501 ^ 2031099932;
                           var10001 = 14809 ^ 1177243285;
                           byte[] var14 = new byte[25922 ^ 25928];
                           var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(1805 ^ 1830);
                           var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(228 >>> "\u0000\u0000".length());
                           var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(29054 ^ 29007);
                           var14[18875 ^ 18875] = (byte)(196 >>> "\u0000\u0000".length());
                           var14[7051 ^ 7043] = (byte)(200 >>> "\u0000\u0000".length());
                           var14[11197 ^ 11194] = (byte)(228 >>> "\u0000\u0000".length());
                           var14[13834 ^ 13838] = (byte)(16219 ^ 16226);
                           var14[29650 ^ 29649] = (byte)(24250 ^ 24195);
                           var14[30718 ^ 30715] = (byte)(200 >>> "\u0000\u0000".length());
                           var14["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(6808 ^ 6830);
                           var14[31779 ^ 31786] = (byte)(11479 ^ 11489);
                           String var23 = new String(var14);
                           long var10003 = Ꮸ;

                           while (true) {
                              switch ((int)var10003) {
                                 case -156143942:
                                    var10003 = 20429L ^ -6650014818138623629L;
                                    break;
                                 case 540613710:
                                 default:
                                    var12 = var10000 ^ var10001 ^ Integer.parseInt(var23) ^ nullxxxxxxxx;

                                    while (true) {
                                       long var41;
                                       int var24 = (var41 = Ꮸ - (21974L ^ -6223090988152185405L)) == 0L ? 0 : (var41 < 0L ? -1 : 1);
                                       if (Ꮸ != (21974L ^ -6223090988152185405L)) {
                                          if (var24 == (13976 ^ 13977)) {
                                             var10001 = 15820 ^ 1127456724 ^ KjTEugyPnu;
                                             var10002 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10002) {
                                                   case -1331370415:
                                                      var10002 = (21232L ^ 7554945673050983115L) / (5375L ^ -6549457469830029786L);
                                                      break;
                                                   case 540613710:
                                                   default:
                                                      this.8ZPBH6PHFm = var10001;
                                                      var12 = 7588 ^ 1413593244 ^ var12;
                                                      var10002 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10002) {
                                                            case -959073791:
                                                               var10002 = (31698L ^ -4340505693149391752L)
                                                                  / (-3603981918527741112L >>> "\u0000\u0000".length());
                                                               break;
                                                            case 540613710:
                                                            default:
                                                               this.trackPadding = var1;
                                                               var10002 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10002) {
                                                                     case -1874098382:
                                                                        var10002 = (14489L ^ -1889666825403185618L) / (9814L ^ 5470408659543960525L);
                                                                        break;
                                                                     case 540613710:
                                                                     default:
                                                                        this.trackBottom = nullx;

                                                                        while (true) {
                                                                           long var42;
                                                                           int var29 = (var42 = Ꮸ - (16617L ^ 6425845581026176963L)) == 0L
                                                                              ? 0
                                                                              : (var42 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (16617L ^ 6425845581026176963L)) {
                                                                              if (var29 == (26120 ^ -26121)) {
                                                                                 this.handleHalfWidth = nullxx;

                                                                                 while (true) {
                                                                                    long var43;
                                                                                    int var31 = (var43 = Ꮸ - (2390L ^ -4125416110095188045L)) == 0L
                                                                                       ? 0
                                                                                       : (var43 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (2390L ^ -4125416110095188045L)) {
                                                                                       if (var31
                                                                                          == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                          this.handleHalfHeight = nullxxx;
                                                                                          var10002 = Ꮸ;

                                                                                          while (true) {
                                                                                             switch ((int)var10002) {
                                                                                                case -1522796011:
                                                                                                   var10002 = 11382L ^ 178377923676624325L;
                                                                                                   break;
                                                                                                case -596489576:
                                                                                                   var10002 = 16336L ^ -8599987120282935138L;
                                                                                                   break;
                                                                                                case 540613710:
                                                                                                default:
                                                                                                   this.hitPaddingX = nullxxxx;
                                                                                                   var10002 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      switch ((int)var10002) {
                                                                                                         case -716359947:
                                                                                                            var10002 = (29253L ^ -1116661455634153683L)
                                                                                                               / (
                                                                                                                  -8011289730834719680L
                                                                                                                     >>> "\u0000\u0000".length()
                                                                                                               );
                                                                                                            break;
                                                                                                         case 540613710:
                                                                                                         default:
                                                                                                            this.hitPaddingY = nullxxxxx;
                                                                                                            var10002 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               switch ((int)var10002) {
                                                                                                                  case 540613710:
                                                                                                                  default:
                                                                                                                     this.labelTop = nullxxxxxx;
                                                                                                                     var10002 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        switch ((int)var10002) {
                                                                                                                           case -706325836:
                                                                                                                              var10002 = (
                                                                                                                                    25947L
                                                                                                                                       ^ 7500538010312197523L
                                                                                                                                 )
                                                                                                                                 / (
                                                                                                                                    28301L
                                                                                                                                       ^ 6882878712647248423L
                                                                                                                                 );
                                                                                                                              break;
                                                                                                                           case 540613710:
                                                                                                                           default:
                                                                                                                              this.labelPadding = nullxxxxxxx;
                                                                                                                              return;
                                                                                                                        }
                                                                                                                     }
                                                                                                                  case 1175532122:
                                                                                                                     var10002 = -989346730894187948L
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                                     break;
                                                                                                                  case 1682908339:
                                                                                                                     var10002 = -5140402115671622980L
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                                     break;
                                                                                                                  case 2121006979:
                                                                                                                     var10002 = 10267L ^ -2366339204520360782L;
                                                                                                               }

                                                                                                               var10002 /= 11132L ^ 4138673619624766106L;
                                                                                                            }
                                                                                                      }
                                                                                                   }
                                                                                                case 1535612266:
                                                                                                   var10002 = 28162L ^ 7841408012171542787L;
                                                                                             }

                                                                                             var10002 /= 323L ^ -8692163158912605165L;
                                                                                          }
                                                                                       }

                                                                                       int var32 = 4860 ^ 1435641735;
                                                                                    }
                                                                                 }
                                                                              }

                                                                              int var30 = 1827430844 >>> "\u0000\u0000".length();
                                                                           }
                                                                        }
                                                                  }
                                                               }
                                                         }
                                                      }
                                                }
                                             }
                                          }

                                          int var25 = 3534 ^ -42372610;
                                       }
                                    }
                                 case 1049500154:
                                    var10003 = 1890L ^ -3604643764534131249L;
                                    break;
                                 case 1304881630:
                                    var10003 = 2183L ^ -4915556969292180700L;
                              }

                              var10003 /= 9575L ^ -5748997743544408202L;
                           }
                        case 718719947:
                           var10002 = 5905L ^ -3303572286197536859L;
                     }

                     var10002 /= 19371L ^ -6146724236967400706L;
                  }
               }

               var10001 = 30711 ^ 1826206914;
            }
         }
      }

      public int trackPadding(int var1) {
         int var4 = 483 ^ 1376068712 ^ 16278 ^ 1084272179 ^ 29979 ^ 316043847 ^ var1;
         var4 = 27624 ^ 1559412892 ^ var4;

         while (true) {
            long var7;
            int var10001 = (var7 = Ꮸ - (32053L ^ 9160309086500096139L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (32053L ^ 9160309086500096139L)) {
               if (var10001 == (21982 ^ -21983)) {
                  return this.trackPadding;
               }

               var10001 = 6939 ^ 2075994903;
            }
         }
      }

      static {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case 258922454:
                  var10000 = 19207L ^ 6239824905159985677L;
                  break;
               case 540613710:
               default:
                  while (true) {
                     long var15;
                     int var10001 = (var15 = Ꮸ - (8301L ^ 1686524268739450682L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                     if (Ꮸ != (8301L ^ 1686524268739450682L)) {
                        if (var10001 == (6118 ^ -6119)) {
                           qobvecdqhe = kcgwqgcacwsudbv();
                           var10000 = Ꮸ;

                           while (true) {
                              switch ((int)var10000) {
                                 case -411900800:
                                    var10000 = 14765L ^ -6083416434079301664L;
                                    break;
                                 case -369499019:
                                    var10000 = 19875L ^ -3579984954286872810L;
                                    break;
                                 case 540613710:
                                 default:
                                    Random var7 = new Random;
                                    long var10002 = 30190L ^ -1313938848423334354L;
                                    long var10003 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10003) {
                                          case -827377243:
                                             var10003 = 16590L ^ -4435343653103409480L;
                                             break;
                                          case 540613710:
                                          default:
                                             var7./* $VF: Unable to resugar constructor */<init>(var10002);
                                             long var10 = Ꮸ;

                                             while (true) {
                                                long var13;
                                                switch ((int)var10) {
                                                   case -1911882287:
                                                      var13 = 4528L ^ 4945407215367919003L;
                                                      break;
                                                   case -925284106:
                                                      var13 = 4891411546653536048L >>> "\u0000\u0000".length();
                                                      break;
                                                   case 540613710:
                                                   default:
                                                      int var3 = var7.nextInt();
                                                      int var8 = 21601 ^ -1621783685 ^ var3;
                                                      long var11 = Ꮸ;

                                                      while (true) {
                                                         long var12;
                                                         switch ((int)var11) {
                                                            case 540613710:
                                                            default:
                                                               KjTEugyPnu = var8;
                                                               return;
                                                            case 1319856308:
                                                               var12 = 25667L ^ -2518872191723342932L;
                                                               break;
                                                            case 1691304922:
                                                               var12 = 30720L ^ -563726353555487061L;
                                                         }

                                                         var11 = var12 / (19058L ^ 4214686350592205367L);
                                                      }
                                                }

                                                var10 = var13 / (24664L ^ -2971736502525711310L);
                                             }
                                          case 1523734288:
                                             var10003 = 1172L ^ -6650874765546921379L;
                                       }

                                       var10003 /= 25663L ^ 6234601745472949569L;
                                    }
                                 case 1380508062:
                                    var10000 = 16527L ^ -6345555061735679480L;
                              }

                              var10000 /= 11108L ^ 853096731799055580L;
                           }
                        }

                        var10001 = 27928 ^ 646662932;
                     }
                  }
               case 1429726872:
                  var10000 = 14519L ^ 8675971188409435420L;
                  break;
               case 1534214685:
                  var10000 = 21363L ^ 2480740283689439074L;
            }

            var10000 /= -2357761595368835300L >>> "\u0000\u0000".length();
         }
      }

      public int hitPaddingX(int var1) {
         int var4 = -1457186816 >>> "\u0000\u0000".length() ^ 17773 ^ 2032275962 ^ 1264065904 >>> "\u0000\u0000".length() ^ var1;
         var4 = 32389 ^ 1704632951 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -125453903:
                  var10001 = 26584L ^ 5422329653263774370L;
                  break;
               case 540613710:
               default:
                  return this.hitPaddingX;
               case 1307554342:
                  var10001 = 5311L ^ 5131688830776379680L;
                  break;
               case 1822971792:
                  var10001 = 2962L ^ -1393431385961294025L;
            }

            var10001 /= 102L ^ 2173165496979868307L;
         }
      }

      public int handleHalfHeight(int var1) {
         int var4 = 1437393064 >>> "\u0000\u0000".length() ^ 12724 ^ 1629327346 ^ 29328 ^ 316044748 ^ var1;
         var4 = 26819 ^ 1104179994 ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1313994257:
                  var10001 = 19739L ^ -9073507617036506098L;
                  break;
               case 540613710:
               default:
                  return this.handleHalfHeight;
               case 1990216242:
                  var10001 = 6211008200038801924L >>> "\u0000\u0000".length();
            }

            var10001 /= 12472L ^ -842060168700839437L;
         }
      }

      private static int ozpdebdjashsclvs(int var0, int var1) {
         return var0 ^ var1;
      }

      public int labelPadding(int var1) {
         int var4 = 21216 ^ 1993618302 ^ 19434 ^ 2097583825 ^ 1264065904 >>> "\u0000\u0000".length() ^ var1;
         var4 = -677571720 >>> "\u0000\u0000".length() ^ var4;
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1464215668:
                  var10001 = 20826L ^ -7386253813106197474L;
                  break;
               case -1454761579:
                  var10001 = 18205L ^ 2110396454543933812L;
                  break;
               case -1381310294:
                  var10001 = 17149L ^ 8588057081207467448L;
                  break;
               case 540613710:
               default:
                  return this.labelPadding;
            }

            var10001 /= 18375L ^ -5578205570453642956L;
         }
      }

      public static String wllxvnedvi(byte[] var0, int var1) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1236667709:
                  var10001 = 10988L ^ -2158752034717305045L;
                  break;
               case 540613710:
               default:
                  String var10000 = Integer.toString(var1);
                  var10001 = Ꮸ;

                  while (true) {
                     switch ((int)var10001) {
                        case -1836313010:
                           var10001 = 17076L ^ 4741981310414722109L;
                           break;
                        case -336510447:
                           var10001 = 1464L ^ -9029816514417651321L;
                           break;
                        case 540613710:
                        default:
                           byte[] var2 = var10000.getBytes();

                           label108:
                           for (int var3 = 17328 ^ 17328; var3 < var0.length; var3 += 6326 ^ 6327) {
                              byte var5 = var0[var3];
                              int var12 = var3 % var2.length;
                              byte var9 = var2[var12];
                              int var6 = var5 ^ var9;
                              var0[var3] = (byte)var6;
                              byte var7 = var0[var3];
                              long var15 = Ꮸ;

                              while (true) {
                                 long var16;
                                 switch ((int)var15) {
                                    case -1459418924:
                                       var16 = 6160L ^ 1628269297854060073L;
                                       break;
                                    case -1178813999:
                                       var16 = 16801L ^ 1000648224007943740L;
                                       break;
                                    case 540613710:
                                    default:
                                       byte[] var10 = qobvecdqhe;

                                       while (true) {
                                          long var26;
                                          int var17 = (var26 = Ꮸ - (29719L ^ -6088492684289699348L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                                          if (Ꮸ != (29719L ^ -6088492684289699348L)) {
                                             if (var17 == (5329 ^ 5328)) {
                                                byte[] var14 = qobvecdqhe;
                                                int var13 = var3 % var14.length;
                                                byte var11 = var10[var13];
                                                int var8 = var7 ^ var11;
                                                var0[var3] = (byte)var8;
                                                continue label108;
                                             }

                                             int var18 = 17709 ^ -1929763290;
                                          }
                                       }
                                    case 813338468:
                                       var16 = 30276L ^ -2064080622273819170L;
                                 }

                                 var15 = var16 / (20808L ^ -7032863863628248321L);
                              }
                           }

                           long var19 = Ꮸ;

                           while (true) {
                              long var20;
                              switch ((int)var19) {
                                 case -1084906894:
                                    var20 = 2136L ^ 4834043984647136284L;
                                    break;
                                 case 97063852:
                                    var20 = 5313L ^ -3498972264525650500L;
                                    break;
                                 case 371737781:
                                    var20 = 23017L ^ -2155766839035602228L;
                                    break;
                                 case 540613710:
                                 default:
                                    String var4 = new String;

                                    while (true) {
                                       long var27;
                                       int var10002 = (var27 = Ꮸ - (-8482629815893969208L >>> "\u0000\u0000".length())) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                       if (var10002 != 0) {
                                          if (var10002 == (7338 ^ -7339)) {
                                             while (true) {
                                                long var28;
                                                int var10003 = (var28 = Ꮸ - (18396L ^ 2527760967350854464L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                                                if (Ꮸ != (18396L ^ 2527760967350854464L)) {
                                                   if (var10003 == (3026 ^ -3027)) {
                                                      var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                      return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                   }

                                                   var10003 = 10034 ^ -1281335351;
                                                }
                                             }
                                          }

                                          var10002 = 28533 ^ -277050798;
                                       }
                                    }
                              }

                              var19 = var20 / (5056L ^ 5605744367672838201L);
                           }
                        case 1102073128:
                           var10001 = 26551L ^ 9093456912539303842L;
                     }

                     var10001 /= 17091L ^ 6083138097787189810L;
                  }
               case 672273789:
                  var10001 = 23672L ^ -8123458733720497251L;
                  break;
               case 1756371368:
                  var10001 = 1572L ^ -8838184050588592359L;
            }

            var10001 /= 3278L ^ -1357078875277360498L;
         }
      }

      public int labelTop(int var1) {
         int var4 = 6499 ^ 1664263163 ^ 12143 ^ 1968567249 ^ 24345 ^ 316037189 ^ var1;
         var4 = 27254 ^ 1906637361 ^ var4;

         while (true) {
            long var7;
            int var10001 = (var7 = Ꮸ - (-495119263615391612L >>> "\u0000\u0000".length())) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (var10001 != 0) {
               if (var10001 == (10030 ^ -10031)) {
                  return this.labelTop;
               }

               var10001 = 31612 ^ 1521715669;
            }
         }
      }
   }
}
