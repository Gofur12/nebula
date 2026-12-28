package com.soundify.ui.widget.button;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.soundify.security.NetworkUtils;
import com.soundify.ui.widget.ConfigClippedWidget;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class ConfigButton extends ConfigClippedWidget {
   private boolean navigation;
   private transient int kppjRklVCL;
   private int iconTextureHeight;
   private int iconTextureWidth;
   private final Runnable action;
   private class_2960 iconTexture;
   private final ConfigHoverAnimation hoverAnimation;
   private final boolean bordered;
   private static byte[] wmdjpydyhw;
   private static int pui6TRivyU;
   private static long Ꮸ;
   private ConfigButtonTemplate template;
   private boolean selected;

   public void method_25348(class_11909 var1, boolean var2) {
      int var5 = 19015 ^ 1851003872 ^ 32340 ^ 565228726 ^ 17943 ^ 1903246856;
      var5 = 13829 ^ 1153988035 ^ var5;

      while (true) {
         long var17;
         int var10001 = (var17 = Ꮸ - (4867L ^ -5526884720357490810L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
         if (Ꮸ != (4867L ^ -5526884720357490810L)) {
            if (var10001 == (12133 ^ 12132)) {
               if (this.field_22763) {
                  var5 = 354578228 >>> "\u0000\u0000".length() ^ var5;
                  long var11 = Ꮸ;

                  while (true) {
                     long var14;
                     switch ((int)var11) {
                        case -873693200:
                           var14 = 12094L ^ -266813198027192421L;
                           break;
                        case 426134138:
                           var14 = 11966L ^ 3609940199794934692L;
                           break;
                        case 1358576661:
                           var14 = 9790L ^ 4709370699533707310L;
                           break;
                        case 2041341434:
                        default:
                           long var12 = Ꮸ;

                           while (true) {
                              long var13;
                              switch ((int)var12) {
                                 case -2124162831:
                                    var13 = -7561119574426680012L >>> "\u0000\u0000".length();
                                    break;
                                 case 846047657:
                                    var13 = 14276L ^ -975282939194358111L;
                                    break;
                                 case 2041341434:
                                 default:
                                    this.action.run();
                                    var5 = 1953820968 >>> "\u0000\u0000".length() ^ var5;
                                    return;
                              }

                              var12 = var13 / (5982L ^ 981524883731293204L);
                           }
                     }

                     var11 = var14 / (9667L ^ 1189265804144832534L);
                  }
               } else {
                  var10001 = 3962 ^ 408267005;
                  long var10002 = Ꮸ;

                  while (true) {
                     switch ((int)var10002) {
                        case -930156733:
                           var10002 = 5639L ^ -8052053981633083883L;
                           break;
                        case -658168194:
                           var10002 = 24246L ^ -602273634846696060L;
                           break;
                        case 2041341434:
                        default:
                           var5 = darzujwpfpztanjs(var5, var10001);
                           return;
                     }

                     var10002 /= 15393L ^ -4973844077416953186L;
                  }
               }
            }

            var10001 = 9433 ^ -958590970;
         }
      }
   }

   public void setSelected(boolean var1, int var2) {
      int var5 = 10244 ^ 901854633 ^ -562844852 >>> "\u0000\u0000".length() ^ 20501 ^ 1903241226 ^ var2;
      var5 = -467126408 >>> "\u0000\u0000".length() ^ var5;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1457308494:
               var10002 = 16065L ^ -1060453421950694693L;
               break;
            case 632327176:
               var10002 = 30288L ^ 8543893600994757784L;
               break;
            case 2041341434:
            default:
               this.selected = var1;
               var5 = 23866 ^ 1499447971 ^ var5;
               return;
         }

         var10002 /= 1630L ^ 2152927371947417325L;
      }
   }

   private static int darzujwpfpztanjs(int var0, int var1) {
      return var0 ^ var1;
   }

   public void setIconTexture(class_2960 var1, int var2, int var3, int var4) {
      int var7 = 2246 ^ 769253899 ^ 6306 ^ 1110001766 ^ 4827 ^ 1903258308 ^ var4;
      var7 = -2044672792 >>> "\u0000\u0000".length() ^ var7;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case 423029686:
               var10002 = (12945L ^ 563703476964026233L) / (30805L ^ 8127861587058371438L);
               break;
            case 2041341434:
            default:
               this.iconTexture = var1;
               var7 = 11476 ^ 1306127443 ^ var7;
               int var10001 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case 911816636:
                        var10003 = (16044L ^ -9045483464997035601L) / (10833L ^ -6756233530829834903L);
                        break;
                     case 2041341434:
                     default:
                        while (true) {
                           long var19;
                           int var13 = (var19 = Ꮸ - (5289L ^ 7714766647486162333L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                           if (Ꮸ != (5289L ^ 7714766647486162333L)) {
                              if (var13 == (18074 ^ -18075)) {
                                 this.iconTextureWidth = Math.max(var10001, var2);
                                 var7 = 12756 ^ 1351483807 ^ var7;

                                 while (true) {
                                    long var20;
                                    int var17 = (var20 = Ꮸ - (4270L ^ 5946407373629122156L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                    if (Ꮸ != (4270L ^ 5946407373629122156L)) {
                                       if (var17 == (14714 ^ -14715)) {
                                          var10001 = Math.max("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length(), var3);
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -1690468275:
                                                   var10002 = -1390808266069300724L >>> "\u0000\u0000".length();
                                                   break;
                                                case -984814772:
                                                   var10002 = -2223388088595350780L >>> "\u0000\u0000".length();
                                                   break;
                                                case 1912462072:
                                                   var10002 = 7131L ^ 5774927278067843624L;
                                                   break;
                                                case 2041341434:
                                                default:
                                                   this.iconTextureHeight = var10001;
                                                   var7 = 1593 ^ 387437123 ^ var7;
                                                   return;
                                             }

                                             var10002 /= 32196L ^ 5875148526506583696L;
                                          }
                                       }

                                       int var18 = 21509 ^ 1643637121;
                                    }
                                 }
                              }

                              int var14 = 553 ^ 179582782;
                           }
                        }
                  }
               }
         }
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -764477090:
               var10000 = 28478L ^ -2371300589710373598L;
               break;
            case 788804141:
               var10000 = 22275L ^ 6540524114505328886L;
               break;
            case 1531623256:
               var10000 = 7905L ^ -3853592485542389510L;
               break;
            case 2041341434:
            default:
               while (true) {
                  long var13;
                  int var10001 = (var13 = Ꮸ - (936L ^ -6762460460490422077L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                  if (Ꮸ != (936L ^ -6762460460490422077L)) {
                     if (var10001 == (7054 ^ 7055)) {
                        wmdjpydyhw = crilfvwskpcynni();
                        var10000 = Ꮸ;

                        while (true) {
                           switch ((int)var10000) {
                              case -1974660840:
                                 var10000 = 1872L ^ -1129017322815722603L;
                                 break;
                              case -550748031:
                                 var10000 = 20946L ^ -1536922529450063985L;
                                 break;
                              case 2041341434:
                              default:
                                 Random var5 = new Random;
                                 long var10002 = 23098L ^ -6914100492705472335L;
                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case -713643720:
                                          var10003 = (15180L ^ 5697975505706001811L) / (8721L ^ 868331087436014403L);
                                          break;
                                       case 2041341434:
                                       default:
                                          var5./* $VF: Unable to resugar constructor */<init>(var10002);

                                          while (true) {
                                             long var14;
                                             var10001 = (var14 = Ꮸ - (5537L ^ -6022854472752161484L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                             if (Ꮸ != (5537L ^ -6022854472752161484L)) {
                                                if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   int var3 = var5.nextInt();

                                                   while (true) {
                                                      long var15;
                                                      var10001 = (var15 = Ꮸ - (8548416321517540812L >>> "\u0000\u0000".length())) == 0L
                                                         ? 0
                                                         : (var15 < 0L ? -1 : 1);
                                                      if (var10001 != 0) {
                                                         if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            pui6TRivyU = 10537 ^ -1293190962 ^ var3;
                                                            return;
                                                         }

                                                         var10001 = 14302 ^ 1271026815;
                                                      }
                                                   }
                                                }

                                                var10001 = 1566 ^ -48673539;
                                             }
                                          }
                                    }
                                 }
                           }

                           var10000 /= 5951L ^ 4561225744956936848L;
                        }
                     }

                     var10001 = 23644 ^ 1922982205;
                  }
               }
         }

         var10000 /= 17079L ^ 6230176362682068163L;
      }
   }

   public ConfigButton(int var1, int var2, int var3, int var4, class_2561 var5, Runnable var6, boolean var7, boolean var8, int var9, int var10, int var11) {
      int var14 = 14756 ^ 1834998678 ^ 6197 ^ 1292612670;
      int var10008 = 4884 ^ 1128679156;
      long var10009 = Ꮸ;

      while (true) {
         switch ((int)var10009) {
            case 1690087164:
               var10009 = 7489L ^ 7038774919299033295L;
               break;
            case 1940546415:
               var10009 = 27917L ^ 7034799656181812116L;
               break;
            case 2041341434:
            default:
               super(var1, var2, var3, var4, var5, var9, var10, var10008);

               while (true) {
                  long var53;
                  int var10002 = (var53 = Ꮸ - (30943L ^ 5490688001044060357L)) == 0L ? 0 : (var53 < 0L ? -1 : 1);
                  if (Ꮸ != (30943L ^ 5490688001044060357L)) {
                     if (var10002 == (12701 ^ -12702)) {
                        var14 = darzujwpfpztanjs(var14, 2094474028 >>> "\u0000\u0000".length());
                        int var10000 = 407539464 >>> "\u0000\u0000".length();
                        int var10001 = 1819875092 >>> "\u0000\u0000".length();
                        byte[] var16 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var16[10791 ^ 10784] = (byte)(5787 ^ 5796);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(4541 ^ 4491);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(21720 ^ 21728);
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(204
                           >>> "\u0000\u0000".length());
                        var16["".length() >>> "\u0000\u0000".length()] = (byte)(204 >>> "\u0000\u0000".length());
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(19355 ^ 19373);
                        var16[14883 ^ 14881] = (byte)(228 >>> "\u0000\u0000".length());
                        var16["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
                        var16["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(16118 ^ 16068);
                        String var35 = new String(var16);
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -1275923399:
                                 var10003 = 29751L ^ 8493280889825912334L;
                                 break;
                              case 232628084:
                                 var10003 = 20817L ^ -2551378672801334526L;
                                 break;
                              case 2041341434:
                              default:
                                 var14 = var10000 ^ var10001 ^ Integer.parseInt(var35) ^ var11;
                                 var10001 = 26568 ^ 2093478109;
                                 long var36 = Ꮸ;

                                 while (true) {
                                    long var49;
                                    switch ((int)var36) {
                                       case 1578453191:
                                          var49 = 26823L ^ 7789650172142536551L;
                                          break;
                                       case 1832766660:
                                          var49 = 21915L ^ -442639542552503990L;
                                          break;
                                       case 2041341434:
                                       default:
                                          var10001 ^= pui6TRivyU;
                                          long var37 = Ꮸ;

                                          while (true) {
                                             long var48;
                                             switch ((int)var37) {
                                                case -1320861178:
                                                   var48 = 15048L ^ -7770226384689532215L;
                                                   break;
                                                case -101427968:
                                                   var48 = 8186L ^ -1192937296029196602L;
                                                   break;
                                                case 552237454:
                                                   var48 = 3958L ^ 5916814486141516388L;
                                                   break;
                                                case 2041341434:
                                                default:
                                                   this.kppjRklVCL = var10001;
                                                   var14 = 4144 ^ 1525550725 ^ var14;
                                                   var14 = 2751 ^ 1875898672 ^ var14;
                                                   long var30 = Ꮸ;

                                                   while (true) {
                                                      long var33;
                                                      switch ((int)var30) {
                                                         case -1901982960:
                                                            var33 = 4220L ^ 7654262068473510072L;
                                                            break;
                                                         case -49238863:
                                                            var33 = 6828L ^ 7030359067559199051L;
                                                            break;
                                                         case 2041341434:
                                                         default:
                                                            long var38 = Ꮸ;

                                                            while (true) {
                                                               long var47;
                                                               switch ((int)var38) {
                                                                  case -2062612157:
                                                                     var47 = 29989L ^ -4511718743253355130L;
                                                                     break;
                                                                  case 55605460:
                                                                     var47 = 3930L ^ -8945808892559055229L;
                                                                     break;
                                                                  case 2041341434:
                                                                  default:
                                                                     this.template = ConfigUi.BUTTON_TEMPLATE;
                                                                     var14 = 10187 ^ 1745616571 ^ var14;
                                                                     long var27 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var27) {
                                                                           case 424498955:
                                                                              var27 = (7905L ^ -3633325120228147316L) / (24197L ^ 3266376303363887179L);
                                                                              break;
                                                                           case 2041341434:
                                                                           default:
                                                                              ConfigHoverAnimation var12 = new ConfigHoverAnimation;
                                                                              long var31 = Ꮸ;

                                                                              while (true) {
                                                                                 long var32;
                                                                                 switch ((int)var31) {
                                                                                    case -1782041785:
                                                                                       var32 = 8145L ^ 6254036289600466949L;
                                                                                       break;
                                                                                    case 297075734:
                                                                                       var32 = 13477L ^ -1318241644959432901L;
                                                                                       break;
                                                                                    case 426870806:
                                                                                       var32 = 31431L ^ 8281631172922984071L;
                                                                                       break;
                                                                                    case 2041341434:
                                                                                    default:
                                                                                       var12./* $VF: Unable to resugar constructor */<init>();

                                                                                       while (true) {
                                                                                          long var54;
                                                                                          var10002 = (var54 = Ꮸ - (3273L ^ -4540655209706533268L)) == 0L
                                                                                             ? 0
                                                                                             : (var54 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (3273L ^ -4540655209706533268L)) {
                                                                                             if (var10002
                                                                                                == "\u0000\u0000\u0000\u0000".length()
                                                                                                   >>> "\u0000\u0000".length()) {
                                                                                                this.hoverAnimation = var12;
                                                                                                var14 = 20599 ^ 943786056 ^ var14;
                                                                                                long var41 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var46;
                                                                                                   switch ((int)var41) {
                                                                                                      case -1312412063:
                                                                                                         var46 = 19041L ^ -6084943319397785399L;
                                                                                                         break;
                                                                                                      case 527026492:
                                                                                                         var46 = -6606083294982156220L
                                                                                                            >>> "\u0000\u0000".length();
                                                                                                         break;
                                                                                                      case 2041341434:
                                                                                                      default:
                                                                                                         this.action = var6;
                                                                                                         var14 = 29848 ^ 2138402859 ^ var14;

                                                                                                         while (true) {
                                                                                                            long var55;
                                                                                                            var10002 = (
                                                                                                                     var55 = Ꮸ
                                                                                                                        - (19340L ^ -6875646606436570390L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var55 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (19340L ^ -6875646606436570390L)) {
                                                                                                               if (var10002
                                                                                                                  == "\u0000\u0000\u0000\u0000".length()
                                                                                                                     >>> "\u0000\u0000".length()) {
                                                                                                                  this.bordered = var7;
                                                                                                                  var14 = -1546034780
                                                                                                                        >>> "\u0000\u0000".length()
                                                                                                                     ^ var14;

                                                                                                                  while (true) {
                                                                                                                     long var56;
                                                                                                                     var10002 = (
                                                                                                                              var56 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    -7537107428330223060L
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length()
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var56 < 0L ? -1 : 1);
                                                                                                                     if (var10002 != 0) {
                                                                                                                        if (var10002 == (18742 ^ -18743)) {
                                                                                                                           this.selected = var8;
                                                                                                                           var14 = 8330 ^ 1981368498 ^ var14;

                                                                                                                           while (true) {
                                                                                                                              long var57;
                                                                                                                              int var10004 = (
                                                                                                                                       var57 = Ꮸ
                                                                                                                                          - (
                                                                                                                                             -8690154808084717224L
                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                   .length()
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                                    == 0L
                                                                                                                                 ? 0
                                                                                                                                 : (var57 < 0L ? -1 : 1);
                                                                                                                              if (var10004 != 0) {
                                                                                                                                 if (var10004 == (386 ^ -387)) {
                                                                                                                                    this.setClipBounds(
                                                                                                                                       var9,
                                                                                                                                       var10,
                                                                                                                                       994409380
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length()
                                                                                                                                    );
                                                                                                                                    var14 = 9392
                                                                                                                                       ^ 1639142057
                                                                                                                                       ^ var14;
                                                                                                                                    return;
                                                                                                                                 }

                                                                                                                                 var10004 = 31753 ^ -1952363633;
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }

                                                                                                                        var10002 = 10980 ^ 556817594;
                                                                                                                     }
                                                                                                                  }
                                                                                                               }

                                                                                                               var10002 = 1939 ^ -1690240151;
                                                                                                            }
                                                                                                         }
                                                                                                   }

                                                                                                   var41 = var46 / (13922L ^ -1212872611658347722L);
                                                                                                }
                                                                                             }

                                                                                             var10002 = 6546 ^ -188154445;
                                                                                          }
                                                                                       }
                                                                                 }

                                                                                 var31 = var32 / (8785L ^ -4734750141493252084L);
                                                                              }
                                                                        }
                                                                     }
                                                               }

                                                               var38 = var47 / (-97909842733309360L >>> "\u0000\u0000".length());
                                                            }
                                                      }

                                                      var30 = var33 / (1458L ^ -7300318718938411632L);
                                                   }
                                             }

                                             var37 = var48 / (5679L ^ -8944144057742130076L);
                                          }
                                    }

                                    var36 = var49 / (16656L ^ 338200805052864378L);
                                 }
                           }

                           var10003 /= 25513L ^ -519388733282065849L;
                        }
                     }

                     var10002 = 28853 ^ 1753356985;
                  }
               }
         }

         var10009 /= 2438L ^ 4708480505225275507L;
      }
   }

   private int textColor(boolean var1, int var2) {
      int var5 = 4459 ^ 1595560856 ^ 18178 ^ 1204489531 ^ 962 ^ 1903262685 ^ var2;
      var5 = -808734348 >>> "\u0000\u0000".length() ^ var5;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 390577591:
               var10001 = 11320L ^ 5087963155000014520L;
               break;
            case 703475906:
               var10001 = 28908L ^ 4179743801012709815L;
               break;
            case 1703192216:
               var10001 = 305491853025026288L >>> "\u0000\u0000".length();
               break;
            case 2041341434:
            default:
               if (this.bordered) {
                  var5 = 14327 ^ 1183065873 ^ var5;

                  while (true) {
                     long var34;
                     int var25 = (var34 = Ꮸ - (15902L ^ 1044159918803820143L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                     if (Ꮸ != (15902L ^ 1044159918803820143L)) {
                        if (var25 == (10535 ^ 10534)) {
                           while (true) {
                              long var35;
                              int var31 = (var35 = Ꮸ - (614L ^ 7537400550610765538L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                              if (Ꮸ != (614L ^ 7537400550610765538L)) {
                                 if (var31 == (17227 ^ -17228)) {
                                    int var10003 = 4267 ^ 2106162203;
                                    long var10004 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10004) {
                                          case -1723927690:
                                             var10004 = -7104651125654589848L >>> "\u0000\u0000".length();
                                             break;
                                          case 1000278263:
                                             var10004 = 23449L ^ -5688480634225169163L;
                                             break;
                                          case 1915545242:
                                             var10004 = 9517L ^ 2423945682396356622L;
                                             break;
                                          case 2041341434:
                                          default:
                                             return this.template.textColor(this.field_22763, var1, var10003);
                                       }

                                       var10004 /= 31035L ^ 7001173947803443391L;
                                    }
                                 }

                                 var31 = 6303 ^ 540452933;
                              }
                           }
                        }

                        int var26 = 2533 ^ 1715709827;
                     }
                  }
               }

               var5 = -799328004 >>> "\u0000\u0000".length() ^ var5;

               while (true) {
                  long var36;
                  int var19 = (var36 = Ꮸ - (19415L ^ 6068017926063092285L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                  if (Ꮸ != (19415L ^ 6068017926063092285L)) {
                     if (var19 == (22192 ^ -22193)) {
                        if (!this.field_22763) {
                           var5 = 1287 ^ 1872668514 ^ var5;
                           return 29700 ^ -3103274;
                        }

                        var5 = 6294 ^ 1127017333 ^ var5;

                        while (true) {
                           long var37;
                           int var21 = (var37 = Ꮸ - (4531L ^ 8383056659670708385L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                           if (Ꮸ != (4531L ^ 8383056659670708385L)) {
                              if (var21 == (10605 ^ -10606)) {
                                 if (this.selected) {
                                    var5 = 14151 ^ 357598132 ^ var5;
                                    return 19099 ^ -19100;
                                 }

                                 while (true) {
                                    long var38;
                                    int var10002 = (var38 = Ꮸ - (27251L ^ 2678509043626716160L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                    if (Ꮸ != (27251L ^ 2678509043626716160L)) {
                                       if (var10002 == (4089 ^ -4090)) {
                                          var5 = darzujwpfpztanjs(var5, 28497 ^ 2017113975);
                                          if (!var1) {
                                             var5 = -34573992 >>> "\u0000\u0000".length() ^ var5;
                                             int var40 = 23353 ^ -3110165;
                                             var5 = 7775 ^ 1761493057 ^ var5;
                                             return var40;
                                          } else {
                                             var5 = 17004 ^ 927714276 ^ var5;
                                             int var3 = 25506 ^ -25507;

                                             while (true) {
                                                long var39;
                                                int var23 = (var39 = Ꮸ - (21827L ^ -773378291238026095L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                                if (Ꮸ != (21827L ^ -773378291238026095L)) {
                                                   if (var23 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                      switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                                         case 213342620:
                                                            var5 = 29879 ^ 1623834487 ^ var5;
                                                            return var3;
                                                         case 371640174:
                                                            break;
                                                         case 1080423158:
                                                         default:
                                                            long var10000 = Ꮸ;

                                                            while (true) {
                                                               var10000 = switch ((int)var10000) {
                                                                  case -1538799098 -> 6323087574978334064L >>> "\u0000\u0000".length();
                                                                  case 943151701 -> 28767L ^ -210231496923727559L;
                                                                  case 1726694833 -> 19284L ^ 559377710733838531L;
                                                                  default -> {
                                                                     RuntimeException var17 = new RuntimeException;
                                                                     long var29 = Ꮸ;

                                                                     while (true) {
                                                                        var29 = switch ((int)var29) {
                                                                           case -1306375002 -> 23018L ^ -6999511361830740993L;
                                                                           case -735532095 -> 24016L ^ -3460627508596545374L;
                                                                           default -> {
                                                                              var17./* $VF: Unable to resugar constructor */<init>();
                                                                              throw var17;
                                                                           }
                                                                        } / (18117L ^ -2754562072148208622L);
                                                                     }
                                                                  }
                                                               } / (27654L ^ -4438660441418361494L);
                                                            }
                                                         case 1582803447:
                                                            return var3;
                                                      }
                                                   } else {
                                                      int var24 = 14857 ^ -998264880;
                                                   }
                                                }
                                             }
                                          }
                                       }

                                       var10002 = 11208 ^ -2057704873;
                                    }
                                 }
                              }

                              int var22 = 30463 ^ -287749114;
                           }
                        }
                     }

                     int var20 = 11190 ^ 93266145;
                  }
               }
         }

         var10001 /= 5035L ^ -8932875517980730156L;
      }
   }

   public ConfigButton(int var1, int var2, int var3, int var4, class_2561 var5, Runnable var6, int var7) {
      int var10 = -610560488 >>> "\u0000\u0000".length() ^ 4690 ^ 124088255;

      while (true) {
         long var27;
         int var10010 = (var27 = Ꮸ - (11479L ^ -7068388520010896443L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
         if (Ꮸ != (11479L ^ -7068388520010896443L)) {
            if (var10010 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               this(var1, var2, var3, var4, var5, var6, true ^ true, true ^ true, 19443 ^ 1244659503);
               var10 = 25884 ^ 867661282 ^ var10;
               int var10000 = 4457 ^ 2079118499;
               int var10001 = 753137708 >>> "\u0000\u0000".length();
               byte[] var12 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                  >>> "\u0000\u0000".length()] = (byte)(240 >>> "\u0000\u0000".length());
               var12[3300 ^ 3297] = (byte)(16125 ^ 16075);
               var12[17241 ^ 17240] = (byte)(200 >>> "\u0000\u0000".length());
               var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(216 >>> "\u0000\u0000".length());
               var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
               var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(2144 ^ 2137);
               var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(15025
                  ^ 14979);
               var12["".length() >>> "\u0000\u0000".length()] = (byte)(3524 ^ 3575);
               var12[5701 ^ 5709] = (byte)(6305 ^ 6292);
               var12[32705 ^ 32706] = (byte)(11527 ^ 11572);

               while (true) {
                  long var28;
                  int var10003 = (var28 = Ꮸ - (5134L ^ -6621058807207759547L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                  if (Ꮸ != (5134L ^ -6621058807207759547L)) {
                     if (var10003 == (23555 ^ 23554)) {
                        var10 = var10000 ^ var10001 ^ Integer.parseInt(new String(var12)) ^ var7;
                        var10001 = 30978 ^ 2093477399;
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -704105702:
                                 var10002 = 6471L ^ 9059244035095361165L;
                                 break;
                              case 705814426:
                                 var10002 = 8523L ^ 5846759221132973141L;
                                 break;
                              case 1255403132:
                                 var10002 = 9679L ^ 6011757175185006326L;
                                 break;
                              case 2041341434:
                              default:
                                 var10001 ^= pui6TRivyU;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1371624013:
                                          var10002 = 27771L ^ -45870271558597948L;
                                          break;
                                       case 673323954:
                                          var10002 = 2851L ^ -6953572812273488267L;
                                          break;
                                       case 2041341434:
                                       default:
                                          this.kppjRklVCL = var10001;
                                          var10001 = 5049 ^ 114814995;
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -519482592:
                                                   var10002 = 7904L ^ 3937680347845252695L;
                                                   break;
                                                case 1912187821:
                                                   var10002 = 12783L ^ -771694872237260088L;
                                                   break;
                                                case 2041341434:
                                                default:
                                                   var10 = darzujwpfpztanjs(var10, var10001);
                                                   var10 = 1767566540 >>> "\u0000\u0000".length() ^ var10;
                                                   return;
                                             }

                                             var10002 /= 10881L ^ -8179388705514494928L;
                                          }
                                    }

                                    var10002 /= 12661L ^ 1860366411156295622L;
                                 }
                           }

                           var10002 /= 20313L ^ -8509988505664023643L;
                        }
                     }

                     var10003 = 24239 ^ 594809628;
                  }
               }
            }

            var10010 = 30164 ^ -2051262651;
         }
      }
   }

   public static String cdsadrjllk(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1967850533:
               var10001 = 4331L ^ -4412238548397443632L;
               break;
            case -1549919684:
               var10001 = 14531L ^ -6643455198237665452L;
               break;
            case 383778547:
               var10001 = 24223L ^ -7851395764234312012L;
               break;
            case 2041341434:
            default:
               while (true) {
                  long var24;
                  int var19 = (var24 = Ꮸ - (24873L ^ 8094741946225159890L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                  if (Ꮸ != (24873L ^ 8094741946225159890L)) {
                     if (var19 == (30354 ^ -30355)) {
                        byte[] var2 = Integer.toString(var1).getBytes();

                        label98:
                        for (int var3 = 15148 ^ 15148; var3 < var0.length; var3 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           byte var5 = var0[var3];
                           int var12 = var3 % var2.length;
                           byte var9 = var2[var12];
                           int var6 = var5 ^ var9;
                           var0[var3] = (byte)var6;
                           byte var7 = var0[var3];
                           long var10000 = Ꮸ;

                           while (true) {
                              switch ((int)var10000) {
                                 case -1805257709:
                                    var10000 = 28433L ^ -6021566831947126498L;
                                    break;
                                 case -298319551:
                                    var10000 = -2813777287847851260L >>> "\u0000\u0000".length();
                                    break;
                                 case 2041341434:
                                 default:
                                    byte[] var10 = wmdjpydyhw;
                                    var10000 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10000) {
                                          case -1139130177:
                                             var10000 = 1346L ^ -2935217329819520404L;
                                             break;
                                          case 1732209867:
                                             var10000 = -1019144350267661372L >>> "\u0000\u0000".length();
                                             break;
                                          case 2041341434:
                                          default:
                                             byte[] var14 = wmdjpydyhw;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label98;
                                       }

                                       var10000 /= 3689695279807564260L >>> "\u0000\u0000".length();
                                    }
                              }

                              var10000 /= 8990L ^ -540899947400799415L;
                           }
                        }

                        long var18 = Ꮸ;

                        while (true) {
                           switch ((int)var18) {
                              case -1125009199:
                                 var18 = (5974444265948158860L >>> "\u0000\u0000".length()) / (-2750631248220683216L >>> "\u0000\u0000".length());
                                 break;
                              case 2041341434:
                              default:
                                 String var4 = new String;
                                 long var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -2014527001:
                                          var10002 = 21647L ^ -8479628226864445691L;
                                          break;
                                       case -1101880215:
                                          var10002 = 3852L ^ 5780942887229541726L;
                                          break;
                                       case 2041341434:
                                       default:
                                          while (true) {
                                             long var25;
                                             int var10003 = (var25 = Ꮸ - (7422L ^ 2677926786719521402L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                                             if (Ꮸ != (7422L ^ 2677926786719521402L)) {
                                                if (var10003 == (15196 ^ -15197)) {
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                }

                                                var10003 = 19673 ^ -808355339;
                                             }
                                          }
                                    }

                                    var10002 /= 15099L ^ -723506838256105148L;
                                 }
                           }
                        }
                     }

                     int var20 = 8561 ^ 1171646207;
                  }
               }
         }

         var10001 /= 25380L ^ 5890295201314254557L;
      }
   }

   public void setTemplate(ConfigButtonTemplate var1, int var2) {
      int var5 = 968023300 >>> "\u0000\u0000".length() ^ 1968693064 >>> "\u0000\u0000".length() ^ 3602 ^ 1903261197 ^ var2;
      var5 = 7010 ^ 441499337 ^ var5;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case 1019303846:
               var10002 = (28344L ^ -2878537711616994344L) / (32564L ^ 6922721237509434169L);
               break;
            case 2041341434:
            default:
               this.template = var1;
               var5 = 10684 ^ 1540037300 ^ var5;
               return;
         }
      }
   }

   public void setNavigationStyle(int var1) {
      int var4 = 19048 ^ 622378848 ^ 6851 ^ 1421291271 ^ 10098 ^ 1903255405 ^ var1;
      var4 = 495813624 >>> "\u0000\u0000".length() ^ var4;

      while (true) {
         long var8;
         int var10002 = (var8 = Ꮸ - (19343L ^ -39846581650995398L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (19343L ^ -39846581650995398L)) {
            if (var10002 == (2584 ^ 2585)) {
               this.navigation = (boolean)(4152 ^ 4153);
               var4 = 76551132 >>> "\u0000\u0000".length() ^ var4;
               return;
            }

            var10002 = 28856 ^ -2061375379;
         }
      }
   }

   private static byte[] crilfvwskpcynni() {
      byte[] var10000 = new byte[140 >>> "\u0000\u0000".length()];
      var10000[17973 ^ 17973] = (byte)(7011 ^ 6985);
      var10000[6612 ^ 6613] = (byte)(2330 ^ 2328);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(994 ^ 996);
      var10000[8704 ^ 8707] = (byte)(22571 ^ 22530);
      var10000[9658 ^ 9662] = (byte)(25573 ^ 25493);
      var10000[19672 ^ 19677] = (byte)(10799 ^ 10818);
      var10000[26991 ^ 26985] = (byte)(4975 ^ 4918);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(25594 ^ 25503);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(21751 ^ 21746);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(9553 ^ 9581);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(244 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(28672 ^ 28724);
      var10000[15312 ^ 15324] = (byte)(248 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(440 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(14351 ^ 14371);
      var10000[5208 ^ 5207] = (byte)(228 >>> "\u0000\u0000".length());
      var10000[26526 ^ 26510] = (byte)(3735 ^ 3724);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(32176 ^ 32200);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
      var10000[1841 ^ 1826] = (byte)(31132 ^ 31202);
      var10000[9842 ^ 9830] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[6210 ^ 6231] = (byte)(4206 ^ 4207);
      var10000[32623 ^ 32633] = (byte)(12221 ^ 12224);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(28142 ^ 28054);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[31483 ^ 31458] = (byte)(24304 ^ 24279);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(4364 ^ 4418);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(29987 ^ 30074);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(29067 ^ 29154);
      var10000[4199 ^ 4218] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(24291 ^ 24208);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[3725 ^ 3757] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[29858 ^ 29827] = (byte)(356 >>> "\u0000\u0000".length());
      var10000[136 >>> "\u0000\u0000".length()] = (byte)(472 >>> "\u0000\u0000".length());
      return var10000;
   }

   @Override
   protected void drawWidget(class_332 var1, int var2, int var3, float var4, int var5) {
      int var24 = 17964 ^ 2126152048 ^ 26750 ^ 193643919 ^ 16389 ^ 1903245338 ^ var5;
      var24 = -1383328868 >>> "\u0000\u0000".length() ^ var24;

      while (true) {
         long var212;
         int var10001 = (var212 = Ꮸ - (21839L ^ -5124898290007517397L)) == 0L ? 0 : (var212 < 0L ? -1 : 1);
         if (Ꮸ != (21839L ^ -5124898290007517397L)) {
            if (var10001 == (21094 ^ 21095)) {
               int var6 = this.method_46426();
               var24 = 1567960748 >>> "\u0000\u0000".length() ^ var24;

               while (true) {
                  long var213;
                  var10001 = (var213 = Ꮸ - (6134L ^ 6253552103777510274L)) == 0L ? 0 : (var213 < 0L ? -1 : 1);
                  if (Ꮸ != (6134L ^ 6253552103777510274L)) {
                     if (var10001 == (1594 ^ -1595)) {
                        int var7 = this.method_46427();
                        var24 = 14342 ^ 1558676981 ^ var24;

                        while (true) {
                           long var214;
                           var10001 = (var214 = Ꮸ - (18090L ^ 7961497820514869581L)) == 0L ? 0 : (var214 < 0L ? -1 : 1);
                           if (Ꮸ != (18090L ^ 7961497820514869581L)) {
                              if (var10001 == (24403 ^ -24404)) {
                                 int var8 = this.method_25368();
                                 var24 = 29745 ^ 1024475321 ^ var24;
                                 long var84 = Ꮸ;

                                 while (true) {
                                    switch ((int)var84) {
                                       case 121805745:
                                          var84 = (-5209102856823657224L >>> "\u0000\u0000".length()) / (2446L ^ -4300358462316447003L);
                                          break;
                                       case 2041341434:
                                       default:
                                          int var9 = this.method_25364();
                                          var24 = 7663 ^ 1111134660 ^ var24;
                                          double var85 = var2;
                                          double var10002 = var3;
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case 37461176:
                                                   var10003 = (26480L ^ -5738333214777949162L) / (-3081450544229592392L >>> "\u0000\u0000".length());
                                                   break;
                                                case 2041341434:
                                                default:
                                                   boolean var10 = this.isHighlighted(var85, var10002);
                                                   var24 = 23708 ^ 1507164081 ^ var24;
                                                   long var86 = Ꮸ;

                                                   while (true) {
                                                      long var140;
                                                      switch ((int)var86) {
                                                         case -1047846488:
                                                            var140 = 548L ^ 1346981327554350618L;
                                                            break;
                                                         case 901179873:
                                                            var140 = 1427L ^ -2355709917522060618L;
                                                            break;
                                                         case 1534888001:
                                                            var140 = 7505L ^ 8907143362794009892L;
                                                            break;
                                                         case 2041341434:
                                                         default:
                                                            String var14;
                                                            int var19;
                                                            int var20;
                                                            class_327 var22;
                                                            label1079: {
                                                               label1080: {
                                                                  int var16;
                                                                  label1081: {
                                                                     if (!this.selected) {
                                                                        var24 = 9385 ^ 1728558848 ^ var24;
                                                                        if (!var10) {
                                                                           while (true) {
                                                                              long var215;
                                                                              var10001 = (var215 = Ꮸ - (18461L ^ -3223277762492235767L)) == 0L
                                                                                 ? 0
                                                                                 : (var215 < 0L ? -1 : 1);
                                                                              if (Ꮸ != (18461L ^ -3223277762492235767L)) {
                                                                                 if (var10001 == (3243 ^ 3242)) {
                                                                                    switch (ewghpsnuxtikprom.intfxjihstfbuyra(var24)) {
                                                                                       case 87622049:
                                                                                       default:
                                                                                          break label1080;
                                                                                       case 217042684:
                                                                                          var24 ^= -1516369468 >>> "\u0000\u0000".length();
                                                                                       case 222783437:
                                                                                          var16 = "".length() >>> "\u0000\u0000".length();
                                                                                          var24 = 24836 ^ 1147946992 ^ var24;
                                                                                          break label1081;
                                                                                       case 800900073:
                                                                                    }
                                                                                 } else {
                                                                                    var10001 = 10006 ^ -243960156;
                                                                                 }
                                                                              }
                                                                           }
                                                                        }

                                                                        var24 = 25828 ^ 1041311089 ^ var24;
                                                                     } else {
                                                                        while (true) {
                                                                           long var216;
                                                                           int var141 = (var216 = Ꮸ - (9813L ^ 6358386164553120249L)) == 0L
                                                                              ? 0
                                                                              : (var216 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (9813L ^ 6358386164553120249L)) {
                                                                              if (var141 == (163 ^ -164)) {
                                                                                 var24 = darzujwpfpztanjs(var24, 21824 ^ 1494648700);
                                                                                 break;
                                                                              }

                                                                              int var142 = 6754 ^ -1674061795;
                                                                           }
                                                                        }
                                                                     }

                                                                     var16 = 11949 ^ 11948;
                                                                     var10001 = 9837 ^ 1394262909;
                                                                     long var143 = Ꮸ;

                                                                     label1000:
                                                                     while (true) {
                                                                        long var166;
                                                                        switch ((int)var143) {
                                                                           case -1550891456:
                                                                              var166 = 4862234348206676000L >>> "\u0000\u0000".length();
                                                                              break;
                                                                           case -495033875:
                                                                              var166 = 23652L ^ 4846769585818476961L;
                                                                              break;
                                                                           case 1425162588:
                                                                              var166 = 22328L ^ -8061232593106086937L;
                                                                              break;
                                                                           case 2041341434:
                                                                           default:
                                                                              var24 = darzujwpfpztanjs(var24, var10001);
                                                                              break label1000;
                                                                        }

                                                                        var143 = var166 / (26544L ^ -293206853870497870L);
                                                                     }
                                                                  }

                                                                  var24 = 19665 ^ 1116211089 ^ var24;
                                                                  var24 = 607748332 >>> "\u0000\u0000".length() ^ var24;

                                                                  label994:
                                                                  while (true) {
                                                                     long var217;
                                                                     var10001 = (var217 = Ꮸ - (26880L ^ 8871971308180583157L)) == 0L
                                                                        ? 0
                                                                        : (var217 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (26880L ^ 8871971308180583157L)) {
                                                                        if (var10001 == (14010 ^ -14011)) {
                                                                           ConfigButtonTemplate var10000 = this.template;
                                                                           long var144 = Ꮸ;

                                                                           while (true) {
                                                                              switch ((int)var144) {
                                                                                 case 1215660671:
                                                                                    var144 = (30934L ^ 774663290844058534L) / (15202L ^ 6382462198082320195L);
                                                                                    break;
                                                                                 case 2041341434:
                                                                                 default:
                                                                                    int var92 = this.field_22763;

                                                                                    while (true) {
                                                                                       long var218;
                                                                                       int var167 = (
                                                                                                var218 = Ꮸ
                                                                                                   - (-2485435893168571392L >>> "\u0000\u0000".length())
                                                                                             )
                                                                                             == 0L
                                                                                          ? 0
                                                                                          : (var218 < 0L ? -1 : 1);
                                                                                       if (var167 != 0) {
                                                                                          if (var167 == (10335 ^ -10336)) {
                                                                                             boolean var145 = this.selected;

                                                                                             while (true) {
                                                                                                long var219;
                                                                                                int var10004 = (var219 = Ꮸ - (17386L ^ -3051046096181952078L))
                                                                                                      == 0L
                                                                                                   ? 0
                                                                                                   : (var219 < 0L ? -1 : 1);
                                                                                                if (Ꮸ != (17386L ^ -3051046096181952078L)) {
                                                                                                   if (var10004
                                                                                                      == "\u0000\u0000\u0000\u0000".length()
                                                                                                         >>> "\u0000\u0000".length()) {
                                                                                                      ConfigHoverAnimation var169 = this.hoverAnimation;

                                                                                                      while (true) {
                                                                                                         long var220;
                                                                                                         int var10005 = (
                                                                                                                  var220 = Ꮸ
                                                                                                                     - (
                                                                                                                        -8855277079851603184L
                                                                                                                           >>> "\u0000\u0000".length()
                                                                                                                     )
                                                                                                               )
                                                                                                               == 0L
                                                                                                            ? 0
                                                                                                            : (var220 < 0L ? -1 : 1);
                                                                                                         if (var10005 != 0) {
                                                                                                            if (var10005
                                                                                                               == "\u0000\u0000\u0000\u0000".length()
                                                                                                                  >>> "\u0000\u0000".length()) {
                                                                                                               long var191 = System.nanoTime();
                                                                                                               int var10006 = 14904 ^ 1385068304;
                                                                                                               long var10007 = Ꮸ;

                                                                                                               while (true) {
                                                                                                                  switch ((int)var10007) {
                                                                                                                     case -38909331:
                                                                                                                        var10007 = -7539047147288670528L
                                                                                                                           >>> "\u0000\u0000".length();
                                                                                                                        break;
                                                                                                                     case 532888262:
                                                                                                                        var10007 = 24637L
                                                                                                                           ^ -2683653728097398086L;
                                                                                                                        break;
                                                                                                                     case 2010735020:
                                                                                                                        var10007 = 13343L
                                                                                                                           ^ -1749184431677900111L;
                                                                                                                        break;
                                                                                                                     case 2041341434:
                                                                                                                     default:
                                                                                                                        while (true) {
                                                                                                                           long var221;
                                                                                                                           var10005 = (
                                                                                                                                    var221 = Ꮸ
                                                                                                                                       - (
                                                                                                                                          14352L
                                                                                                                                             ^ -3601036981921336163L
                                                                                                                                       )
                                                                                                                                 )
                                                                                                                                 == 0L
                                                                                                                              ? 0
                                                                                                                              : (var221 < 0L ? -1 : 1);
                                                                                                                           if (Ꮸ
                                                                                                                              != (
                                                                                                                                 14352L ^ -3601036981921336163L
                                                                                                                              )) {
                                                                                                                              if (var10005 == (15056 ^ 15057)) {
                                                                                                                                 ConfigButtonTemplate.Palette var11 = var10000.palette(
                                                                                                                                    (boolean)var92,
                                                                                                                                    var145,
                                                                                                                                    var169.update(
                                                                                                                                       var10, var191, var10006
                                                                                                                                    ),
                                                                                                                                    -637992628
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length()
                                                                                                                                 );
                                                                                                                                 var24 = 47453280
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length()
                                                                                                                                    ^ var24;

                                                                                                                                 while (true) {
                                                                                                                                    long var222;
                                                                                                                                    var92 = (
                                                                                                                                             var222 = Ꮸ
                                                                                                                                                - (
                                                                                                                                                   17408L
                                                                                                                                                      ^ -7973507766155083512L
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                          == 0L
                                                                                                                                       ? 0
                                                                                                                                       : (var222 < 0L ? -1 : 1);
                                                                                                                                    if (Ꮸ
                                                                                                                                       != (
                                                                                                                                          17408L
                                                                                                                                             ^ -7973507766155083512L
                                                                                                                                       )) {
                                                                                                                                       if (var92
                                                                                                                                          == (20934 ^ 20935)) {
                                                                                                                                          if (this.bordered) {
                                                                                                                                             var24 = 1086580268
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                ^ var24;
                                                                                                                                             long var95 = Ꮸ;

                                                                                                                                             label933:
                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var95) {
                                                                                                                                                   case 1982333364:
                                                                                                                                                      var95 = (
                                                                                                                                                            8311L
                                                                                                                                                               ^ -5200223741258496339L
                                                                                                                                                         )
                                                                                                                                                         / (
                                                                                                                                                            18190L
                                                                                                                                                               ^ -2566215434071516797L
                                                                                                                                                         );
                                                                                                                                                      break;
                                                                                                                                                   case 2041341434:
                                                                                                                                                   default:
                                                                                                                                                      var10000 = this.template;
                                                                                                                                                      int var194 = -1652210376
                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                            .length();
                                                                                                                                                      long var10008 = Ꮸ;

                                                                                                                                                      while (true) {
                                                                                                                                                         switch ((int)var10008) {
                                                                                                                                                            case -618505790:
                                                                                                                                                               var10008 = 20444L
                                                                                                                                                                  ^ 1601159191319215052L;
                                                                                                                                                               break;
                                                                                                                                                            case 23052305:
                                                                                                                                                               var10008 = 27278L
                                                                                                                                                                  ^ 463035528515000055L;
                                                                                                                                                               break;
                                                                                                                                                            case 2041341434:
                                                                                                                                                            default:
                                                                                                                                                               var10000.draw(
                                                                                                                                                                  var1,
                                                                                                                                                                  var6,
                                                                                                                                                                  var7,
                                                                                                                                                                  var8,
                                                                                                                                                                  var9,
                                                                                                                                                                  var11,
                                                                                                                                                                  var194
                                                                                                                                                               );
                                                                                                                                                               var24 = 9040
                                                                                                                                                                  ^ 778954903
                                                                                                                                                                  ^ var24;
                                                                                                                                                               break label933;
                                                                                                                                                         }

                                                                                                                                                         var10008 /= 29702L
                                                                                                                                                            ^ 6976985735628933657L;
                                                                                                                                                      }
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                          } else {
                                                                                                                                             var24 = 1891199756
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                ^ var24;
                                                                                                                                             long var96 = Ꮸ;

                                                                                                                                             label919:
                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var96) {
                                                                                                                                                   case 1618516096:
                                                                                                                                                      var96 = (
                                                                                                                                                            21174L
                                                                                                                                                               ^ -4037458736786721425L
                                                                                                                                                         )
                                                                                                                                                         / (
                                                                                                                                                            17150L
                                                                                                                                                               ^ -5145647964133890354L
                                                                                                                                                         );
                                                                                                                                                      break;
                                                                                                                                                   case 2041341434:
                                                                                                                                                   default:
                                                                                                                                                      if (this.navigation
                                                                                                                                                         )
                                                                                                                                                       {
                                                                                                                                                         var24 = -1437530892
                                                                                                                                                               >>> "\u0000\u0000"
                                                                                                                                                                  .length()
                                                                                                                                                            ^ var24;

                                                                                                                                                         while (true) {
                                                                                                                                                            long var223;
                                                                                                                                                            var92 = (
                                                                                                                                                                     var223 = Ꮸ
                                                                                                                                                                        - (
                                                                                                                                                                           5231L
                                                                                                                                                                              ^ -7165685370297812729L
                                                                                                                                                                        )
                                                                                                                                                                  )
                                                                                                                                                                  == 0L
                                                                                                                                                               ? 0
                                                                                                                                                               : (
                                                                                                                                                                  var223
                                                                                                                                                                        < 0L
                                                                                                                                                                     ? -1
                                                                                                                                                                     : 1
                                                                                                                                                               );
                                                                                                                                                            if (Ꮸ
                                                                                                                                                               != (
                                                                                                                                                                  5231L
                                                                                                                                                                     ^ -7165685370297812729L
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               if (var92
                                                                                                                                                                  == (
                                                                                                                                                                     16649
                                                                                                                                                                        ^ 16648
                                                                                                                                                                  )
                                                                                                                                                                  )
                                                                                                                                                                {
                                                                                                                                                                  if (this.field_22763
                                                                                                                                                                     )
                                                                                                                                                                   {
                                                                                                                                                                     var24 = 14895
                                                                                                                                                                        ^ 1611805552
                                                                                                                                                                        ^ var24;
                                                                                                                                                                     if (var16
                                                                                                                                                                        != 0
                                                                                                                                                                        )
                                                                                                                                                                      {
                                                                                                                                                                        var24 = -1616213604
                                                                                                                                                                              >>> "\u0000\u0000"
                                                                                                                                                                                 .length()
                                                                                                                                                                           ^ var24;
                                                                                                                                                                        long var70 = Ꮸ;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           switch ((int)var70) {
                                                                                                                                                                              case 2041341434:
                                                                                                                                                                              default:
                                                                                                                                                                                 while (true) {
                                                                                                                                                                                    long var224;
                                                                                                                                                                                    int var195 = (
                                                                                                                                                                                             var224 = Ꮸ
                                                                                                                                                                                                - (
                                                                                                                                                                                                   20164L
                                                                                                                                                                                                      ^ -4054034663845787228L
                                                                                                                                                                                                )
                                                                                                                                                                                          )
                                                                                                                                                                                          == 0L
                                                                                                                                                                                       ? 0
                                                                                                                                                                                       : (
                                                                                                                                                                                          var224
                                                                                                                                                                                                < 0L
                                                                                                                                                                                             ? -1
                                                                                                                                                                                             : 1
                                                                                                                                                                                       );
                                                                                                                                                                                    if (Ꮸ
                                                                                                                                                                                       != (
                                                                                                                                                                                          20164L
                                                                                                                                                                                             ^ -4054034663845787228L
                                                                                                                                                                                       )
                                                                                                                                                                                       )
                                                                                                                                                                                     {
                                                                                                                                                                                       if (var195
                                                                                                                                                                                          == (
                                                                                                                                                                                             26619
                                                                                                                                                                                                ^ 26618
                                                                                                                                                                                          )
                                                                                                                                                                                          )
                                                                                                                                                                                        {
                                                                                                                                                                                          while (true) {
                                                                                                                                                                                             long var225;
                                                                                                                                                                                             int var201 = (
                                                                                                                                                                                                      var225 = Ꮸ
                                                                                                                                                                                                         - (
                                                                                                                                                                                                            32246L
                                                                                                                                                                                                               ^ 7338072591854833312L
                                                                                                                                                                                                         )
                                                                                                                                                                                                   )
                                                                                                                                                                                                   == 0L
                                                                                                                                                                                                ? 0
                                                                                                                                                                                                : (
                                                                                                                                                                                                   var225
                                                                                                                                                                                                         < 0L
                                                                                                                                                                                                      ? -1
                                                                                                                                                                                                      : 1
                                                                                                                                                                                                );
                                                                                                                                                                                             if (Ꮸ
                                                                                                                                                                                                != (
                                                                                                                                                                                                   32246L
                                                                                                                                                                                                      ^ 7338072591854833312L
                                                                                                                                                                                                )
                                                                                                                                                                                                )
                                                                                                                                                                                              {
                                                                                                                                                                                                if (var201
                                                                                                                                                                                                   == (
                                                                                                                                                                                                      22179
                                                                                                                                                                                                         ^ -22180
                                                                                                                                                                                                   )
                                                                                                                                                                                                   )
                                                                                                                                                                                                 {
                                                                                                                                                                                                   ConfigUi.NAVIGATION_TEMPLATE
                                                                                                                                                                                                      .draw(
                                                                                                                                                                                                         var1,
                                                                                                                                                                                                         var6,
                                                                                                                                                                                                         var7,
                                                                                                                                                                                                         var8,
                                                                                                                                                                                                         var9,
                                                                                                                                                                                                         this.selected,
                                                                                                                                                                                                         22109
                                                                                                                                                                                                            ^ 1813079049
                                                                                                                                                                                                      );
                                                                                                                                                                                                   var24 = 32223
                                                                                                                                                                                                      ^ 1327497045
                                                                                                                                                                                                      ^ var24;
                                                                                                                                                                                                   break label919;
                                                                                                                                                                                                }

                                                                                                                                                                                                var201 = 11092
                                                                                                                                                                                                   ^ 2070689465;
                                                                                                                                                                                             }
                                                                                                                                                                                          }
                                                                                                                                                                                       }

                                                                                                                                                                                       int var196 = 23558
                                                                                                                                                                                          ^ 625965389;
                                                                                                                                                                                    }
                                                                                                                                                                                 }
                                                                                                                                                                              case 2052947175:
                                                                                                                                                                                 var70 = (
                                                                                                                                                                                       18257L
                                                                                                                                                                                          ^ -1352239568497969256L
                                                                                                                                                                                    )
                                                                                                                                                                                    / (
                                                                                                                                                                                       22036L
                                                                                                                                                                                          ^ 7234441692958741823L
                                                                                                                                                                                    );
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     } else {
                                                                                                                                                                        var24 = 30054
                                                                                                                                                                           ^ 1760908683
                                                                                                                                                                           ^ var24;
                                                                                                                                                                        break label919;
                                                                                                                                                                     }
                                                                                                                                                                  } else {
                                                                                                                                                                     while (true) {
                                                                                                                                                                        long var226;
                                                                                                                                                                        int var146 = (
                                                                                                                                                                                 var226 = Ꮸ
                                                                                                                                                                                    - (
                                                                                                                                                                                       8163314047918420728L
                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                             .length()
                                                                                                                                                                                    )
                                                                                                                                                                              )
                                                                                                                                                                              == 0L
                                                                                                                                                                           ? 0
                                                                                                                                                                           : (
                                                                                                                                                                              var226
                                                                                                                                                                                    < 0L
                                                                                                                                                                                 ? -1
                                                                                                                                                                                 : 1
                                                                                                                                                                           );
                                                                                                                                                                        if (var146
                                                                                                                                                                           != 0
                                                                                                                                                                           )
                                                                                                                                                                         {
                                                                                                                                                                           if (var146
                                                                                                                                                                              == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                    .length()
                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                    .length()
                                                                                                                                                                              )
                                                                                                                                                                            {
                                                                                                                                                                              var24 = darzujwpfpztanjs(
                                                                                                                                                                                 var24,
                                                                                                                                                                                 597468872
                                                                                                                                                                                    >>> "\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                              );
                                                                                                                                                                              break label919;
                                                                                                                                                                           }

                                                                                                                                                                           int var147 = 21548
                                                                                                                                                                              ^ -1208128307;
                                                                                                                                                                        }
                                                                                                                                                                     }
                                                                                                                                                                  }
                                                                                                                                                               }

                                                                                                                                                               var92 = 794162572
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length();
                                                                                                                                                            }
                                                                                                                                                         }
                                                                                                                                                      } else {
                                                                                                                                                         label913:
                                                                                                                                                         while (true) {
                                                                                                                                                            long var97 = Ꮸ;

                                                                                                                                                            while (true) {
                                                                                                                                                               long var98;
                                                                                                                                                               switch ((int)var97) {
                                                                                                                                                                  case -228996511:
                                                                                                                                                                     var98 = 28736L
                                                                                                                                                                        ^ 8081694809855674885L;
                                                                                                                                                                     break;
                                                                                                                                                                  case 468192202:
                                                                                                                                                                     var98 = -8474382326704015200L
                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                           .length();
                                                                                                                                                                     break;
                                                                                                                                                                  case 2041341434:
                                                                                                                                                                  default:
                                                                                                                                                                     switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                                                        var24
                                                                                                                                                                     )) {
                                                                                                                                                                        case 107050117:
                                                                                                                                                                           continue label913;
                                                                                                                                                                        case 125631406:
                                                                                                                                                                           var24 ^= -1983012292
                                                                                                                                                                              >>> "\u0000\u0000"
                                                                                                                                                                                 .length();
                                                                                                                                                                        case 388919565:
                                                                                                                                                                           break label919;
                                                                                                                                                                        case 602501713:
                                                                                                                                                                        default:
                                                                                                                                                                           break label994;
                                                                                                                                                                     }
                                                                                                                                                               }

                                                                                                                                                               var97 = var98
                                                                                                                                                                  / (
                                                                                                                                                                     -5728697072801203608L
                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                           .length()
                                                                                                                                                                  );
                                                                                                                                                            }
                                                                                                                                                         }
                                                                                                                                                      }
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                          }

                                                                                                                                          long var101 = Ꮸ;

                                                                                                                                          while (true) {
                                                                                                                                             switch ((int)var101) {
                                                                                                                                                case 945308310:
                                                                                                                                                   var101 = (
                                                                                                                                                         18056L
                                                                                                                                                            ^ 1149809319789026439L
                                                                                                                                                      )
                                                                                                                                                      / (
                                                                                                                                                         6924L
                                                                                                                                                            ^ -1004098571519479556L
                                                                                                                                                      );
                                                                                                                                                   break;
                                                                                                                                                case 2041341434:
                                                                                                                                                default:
                                                                                                                                                   if (this.iconTexture
                                                                                                                                                      != null) {
                                                                                                                                                      var24 = 19247
                                                                                                                                                         ^ 263721585
                                                                                                                                                         ^ var24;

                                                                                                                                                      while (true) {
                                                                                                                                                         long var227;
                                                                                                                                                         var92 = (
                                                                                                                                                                  var227 = Ꮸ
                                                                                                                                                                     - (
                                                                                                                                                                        27457L
                                                                                                                                                                           ^ -5199938262379299220L
                                                                                                                                                                     )
                                                                                                                                                               )
                                                                                                                                                               == 0L
                                                                                                                                                            ? 0
                                                                                                                                                            : (
                                                                                                                                                               var227
                                                                                                                                                                     < 0L
                                                                                                                                                                  ? -1
                                                                                                                                                                  : 1
                                                                                                                                                            );
                                                                                                                                                         if (Ꮸ
                                                                                                                                                            != (
                                                                                                                                                               27457L
                                                                                                                                                                  ^ -5199938262379299220L
                                                                                                                                                            )) {
                                                                                                                                                            if (var92
                                                                                                                                                               == (
                                                                                                                                                                  647
                                                                                                                                                                     ^ 646
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               int var77 = this.iconTextureWidth;
                                                                                                                                                               var92 = 7306
                                                                                                                                                                  ^ 7307;
                                                                                                                                                               int var160 = var8
                                                                                                                                                                  - (
                                                                                                                                                                     28926
                                                                                                                                                                        ^ 28922
                                                                                                                                                                  );
                                                                                                                                                               var10003 = Ꮸ;

                                                                                                                                                               while (true) {
                                                                                                                                                                  switch ((int)var10003) {
                                                                                                                                                                     case -1240968873:
                                                                                                                                                                        var10003 = 24984L
                                                                                                                                                                           ^ 6131224332236235534L;
                                                                                                                                                                        break;
                                                                                                                                                                     case 229291341:
                                                                                                                                                                        var10003 = 12260L
                                                                                                                                                                           ^ -6986790146119397095L;
                                                                                                                                                                        break;
                                                                                                                                                                     case 2041341434:
                                                                                                                                                                     default:
                                                                                                                                                                        var92 = Math.max(
                                                                                                                                                                           var92,
                                                                                                                                                                           var160
                                                                                                                                                                        );
                                                                                                                                                                        long var161 = Ꮸ;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           switch ((int)var161) {
                                                                                                                                                                              case 1520747873:
                                                                                                                                                                                 var161 = (
                                                                                                                                                                                       8525L
                                                                                                                                                                                          ^ 8114187774924905410L
                                                                                                                                                                                    )
                                                                                                                                                                                    / (
                                                                                                                                                                                       11704L
                                                                                                                                                                                          ^ -2599274792843586160L
                                                                                                                                                                                    );
                                                                                                                                                                                 break;
                                                                                                                                                                              case 2041341434:
                                                                                                                                                                              default:
                                                                                                                                                                                 int var12 = Math.min(
                                                                                                                                                                                    var77,
                                                                                                                                                                                    var92
                                                                                                                                                                                 );
                                                                                                                                                                                 var24 = -1658341384
                                                                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                                                                          .length()
                                                                                                                                                                                    ^ var24;
                                                                                                                                                                                 long var133 = Ꮸ;

                                                                                                                                                                                 while (true) {
                                                                                                                                                                                    long var139;
                                                                                                                                                                                    switch ((int)var133) {
                                                                                                                                                                                       case -1908478814:
                                                                                                                                                                                          var139 = 27006L
                                                                                                                                                                                             ^ -841981211592109652L;
                                                                                                                                                                                          break;
                                                                                                                                                                                       case -226959589:
                                                                                                                                                                                          var139 = 32296L
                                                                                                                                                                                             ^ 5040221067244046950L;
                                                                                                                                                                                          break;
                                                                                                                                                                                       case 2041341434:
                                                                                                                                                                                       default:
                                                                                                                                                                                          int var78 = this.iconTextureHeight;
                                                                                                                                                                                          var92 = 19161
                                                                                                                                                                                             ^ 19160;
                                                                                                                                                                                          int var162 = var9
                                                                                                                                                                                             - (
                                                                                                                                                                                                "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                      .length()
                                                                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                                                                      .length()
                                                                                                                                                                                             );
                                                                                                                                                                                          var10003 = Ꮸ;

                                                                                                                                                                                          while (true) {
                                                                                                                                                                                             switch ((int)var10003) {
                                                                                                                                                                                                case 411660201:
                                                                                                                                                                                                   var10003 = 9007L
                                                                                                                                                                                                      ^ -3185579772252476958L;
                                                                                                                                                                                                   break;
                                                                                                                                                                                                case 656567031:
                                                                                                                                                                                                   var10003 = 3296977392081950940L
                                                                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                                                                         .length();
                                                                                                                                                                                                   break;
                                                                                                                                                                                                case 1152893604:
                                                                                                                                                                                                   var10003 = 5616L
                                                                                                                                                                                                      ^ -8457196560060287023L;
                                                                                                                                                                                                   break;
                                                                                                                                                                                                case 2041341434:
                                                                                                                                                                                                default:
                                                                                                                                                                                                   var92 = Math.max(
                                                                                                                                                                                                      var92,
                                                                                                                                                                                                      var162
                                                                                                                                                                                                   );
                                                                                                                                                                                                   long var163 = Ꮸ;

                                                                                                                                                                                                   while (true) {
                                                                                                                                                                                                      long var165;
                                                                                                                                                                                                      switch ((int)var163) {
                                                                                                                                                                                                         case 697023248:
                                                                                                                                                                                                            var165 = 1583L
                                                                                                                                                                                                               ^ 7374521778083811576L;
                                                                                                                                                                                                            break;
                                                                                                                                                                                                         case 1246085815:
                                                                                                                                                                                                            var165 = 10564L
                                                                                                                                                                                                               ^ 9045913928729447790L;
                                                                                                                                                                                                            break;
                                                                                                                                                                                                         case 1664268347:
                                                                                                                                                                                                            var165 = 6370L
                                                                                                                                                                                                               ^ -4546122288524660477L;
                                                                                                                                                                                                            break;
                                                                                                                                                                                                         case 2041341434:
                                                                                                                                                                                                         default:
                                                                                                                                                                                                            int var13 = Math.min(
                                                                                                                                                                                                               var78,
                                                                                                                                                                                                               var92
                                                                                                                                                                                                            );
                                                                                                                                                                                                            var24 = 24391
                                                                                                                                                                                                               ^ 977000729
                                                                                                                                                                                                               ^ var24;

                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                               long var228;
                                                                                                                                                                                                               var92 = (
                                                                                                                                                                                                                        var228 = Ꮸ
                                                                                                                                                                                                                           - (
                                                                                                                                                                                                                              21373L
                                                                                                                                                                                                                                 ^ -6532515444614143426L
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     == 0L
                                                                                                                                                                                                                  ? 0
                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                     var228
                                                                                                                                                                                                                           < 0L
                                                                                                                                                                                                                        ? -1
                                                                                                                                                                                                                        : 1
                                                                                                                                                                                                                  );
                                                                                                                                                                                                               if (Ꮸ
                                                                                                                                                                                                                  != (
                                                                                                                                                                                                                     21373L
                                                                                                                                                                                                                        ^ -6532515444614143426L
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                {
                                                                                                                                                                                                                  if (var92
                                                                                                                                                                                                                     == (
                                                                                                                                                                                                                        29546
                                                                                                                                                                                                                           ^ 29547
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                   {
                                                                                                                                                                                                                     RenderPipeline var138 = class_10799.field_56883;
                                                                                                                                                                                                                     var10003 = Ꮸ;

                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                        switch ((int)var10003) {
                                                                                                                                                                                                                           case 467975650:
                                                                                                                                                                                                                              var10003 = (
                                                                                                                                                                                                                                    14234L
                                                                                                                                                                                                                                       ^ 5183760849842014486L
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                 / (
                                                                                                                                                                                                                                    2011L
                                                                                                                                                                                                                                       ^ 6743244212551018835L
                                                                                                                                                                                                                                 );
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case 2041341434:
                                                                                                                                                                                                                           default:
                                                                                                                                                                                                                              class_2960 var164 = this.iconTexture;
                                                                                                                                                                                                                              int var181 = var6
                                                                                                                                                                                                                                 + (
                                                                                                                                                                                                                                       var8
                                                                                                                                                                                                                                          - var12
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                    / (
                                                                                                                                                                                                                                       "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                    );
                                                                                                                                                                                                                              var10004 = var7
                                                                                                                                                                                                                                 + (
                                                                                                                                                                                                                                       var9
                                                                                                                                                                                                                                          - var13
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                    / (
                                                                                                                                                                                                                                       "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                    );
                                                                                                                                                                                                                              long var10010 = Ꮸ;

                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                 switch ((int)var10010) {
                                                                                                                                                                                                                                    case -1235346634:
                                                                                                                                                                                                                                       var10010 = 32118L
                                                                                                                                                                                                                                          ^ -4806179898473339088L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 401630472:
                                                                                                                                                                                                                                       var10010 = 12652L
                                                                                                                                                                                                                                          ^ -3563750881206243947L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 828121761:
                                                                                                                                                                                                                                       var10010 = 20312L
                                                                                                                                                                                                                                          ^ 5276123864029987074L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 2041341434:
                                                                                                                                                                                                                                    default:
                                                                                                                                                                                                                                       int var10009 = this.iconTextureWidth;
                                                                                                                                                                                                                                       long var10011 = Ꮸ;

                                                                                                                                                                                                                                       while (true) {
                                                                                                                                                                                                                                          switch ((int)var10011) {
                                                                                                                                                                                                                                             case -862020989:
                                                                                                                                                                                                                                                var10011 = 18270L
                                                                                                                                                                                                                                                   ^ -2141184887953273466L;
                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                             case 284462142:
                                                                                                                                                                                                                                                var10011 = 2179L
                                                                                                                                                                                                                                                   ^ -6254092413792089836L;
                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                             case 823846466:
                                                                                                                                                                                                                                                var10011 = 24987L
                                                                                                                                                                                                                                                   ^ -6530251888803397659L;
                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                             case 2041341434:
                                                                                                                                                                                                                                             default:
                                                                                                                                                                                                                                                int var203 = this.iconTextureHeight;
                                                                                                                                                                                                                                                long var10012 = Ꮸ;

                                                                                                                                                                                                                                                while (true) {
                                                                                                                                                                                                                                                   switch ((int)var10012) {
                                                                                                                                                                                                                                                      case -1054025415:
                                                                                                                                                                                                                                                         var10012 = 16909L
                                                                                                                                                                                                                                                            ^ 8227753887112378880L;
                                                                                                                                                                                                                                                         break;
                                                                                                                                                                                                                                                      case 463946934:
                                                                                                                                                                                                                                                         var10012 = 17583L
                                                                                                                                                                                                                                                            ^ 5425230948180684078L;
                                                                                                                                                                                                                                                         break;
                                                                                                                                                                                                                                                      case 1418743000:
                                                                                                                                                                                                                                                         var10012 = 23332L
                                                                                                                                                                                                                                                            ^ -7880484257538557641L;
                                                                                                                                                                                                                                                         break;
                                                                                                                                                                                                                                                      case 2041341434:
                                                                                                                                                                                                                                                      default:
                                                                                                                                                                                                                                                         int var205 = this.iconTextureWidth;
                                                                                                                                                                                                                                                         long var10013 = Ꮸ;

                                                                                                                                                                                                                                                         while (true) {
                                                                                                                                                                                                                                                            switch ((int)var10013) {
                                                                                                                                                                                                                                                               case 535151454:
                                                                                                                                                                                                                                                                  var10013 = 10350L
                                                                                                                                                                                                                                                                     ^ -1795534910332042636L;
                                                                                                                                                                                                                                                                  break;
                                                                                                                                                                                                                                                               case 1992854625:
                                                                                                                                                                                                                                                                  var10013 = 19140L
                                                                                                                                                                                                                                                                     ^ -5885150240366341594L;
                                                                                                                                                                                                                                                                  break;
                                                                                                                                                                                                                                                               case 2041341434:
                                                                                                                                                                                                                                                               default:
                                                                                                                                                                                                                                                                  int var207 = this.iconTextureHeight;

                                                                                                                                                                                                                                                                  while (true) {
                                                                                                                                                                                                                                                                     long var229;
                                                                                                                                                                                                                                                                     int var209 = (
                                                                                                                                                                                                                                                                              var229 = Ꮸ
                                                                                                                                                                                                                                                                                 - (
                                                                                                                                                                                                                                                                                    25928L
                                                                                                                                                                                                                                                                                       ^ -263849979557559021L
                                                                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                           == 0L
                                                                                                                                                                                                                                                                        ? 0
                                                                                                                                                                                                                                                                        : (
                                                                                                                                                                                                                                                                           var229
                                                                                                                                                                                                                                                                                 < 0L
                                                                                                                                                                                                                                                                              ? -1
                                                                                                                                                                                                                                                                              : 1
                                                                                                                                                                                                                                                                        );
                                                                                                                                                                                                                                                                     if (Ꮸ
                                                                                                                                                                                                                                                                        != (
                                                                                                                                                                                                                                                                           25928L
                                                                                                                                                                                                                                                                              ^ -263849979557559021L
                                                                                                                                                                                                                                                                        )
                                                                                                                                                                                                                                                                        )
                                                                                                                                                                                                                                                                      {
                                                                                                                                                                                                                                                                        if (var209
                                                                                                                                                                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                                 .length()
                                                                                                                                                                                                                                                                              >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                 .length()
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                         {
                                                                                                                                                                                                                                                                           var1.method_25302(
                                                                                                                                                                                                                                                                              var138,
                                                                                                                                                                                                                                                                              var164,
                                                                                                                                                                                                                                                                              var181,
                                                                                                                                                                                                                                                                              var10004,
                                                                                                                                                                                                                                                                              0.0F,
                                                                                                                                                                                                                                                                              0.0F,
                                                                                                                                                                                                                                                                              var12,
                                                                                                                                                                                                                                                                              var13,
                                                                                                                                                                                                                                                                              var10009,
                                                                                                                                                                                                                                                                              var203,
                                                                                                                                                                                                                                                                              var205,
                                                                                                                                                                                                                                                                              var207
                                                                                                                                                                                                                                                                           );
                                                                                                                                                                                                                                                                           var24 = 29502
                                                                                                                                                                                                                                                                              ^ 1621962012
                                                                                                                                                                                                                                                                              ^ var24;
                                                                                                                                                                                                                                                                           return;
                                                                                                                                                                                                                                                                        }

                                                                                                                                                                                                                                                                        int var210 = 9967
                                                                                                                                                                                                                                                                           ^ 247429496;
                                                                                                                                                                                                                                                                     }
                                                                                                                                                                                                                                                                  }
                                                                                                                                                                                                                                                            }

                                                                                                                                                                                                                                                            var10013 /= 13703L
                                                                                                                                                                                                                                                               ^ -3741830456726267688L;
                                                                                                                                                                                                                                                         }
                                                                                                                                                                                                                                                   }

                                                                                                                                                                                                                                                   var10012 /= 8806L
                                                                                                                                                                                                                                                      ^ -2396272886878757251L;
                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                          }

                                                                                                                                                                                                                                          var10011 /= 32751L
                                                                                                                                                                                                                                             ^ -5290781766759354499L;
                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                 var10010 /= 25945L
                                                                                                                                                                                                                                    ^ -3471876438710784570L;
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                        }
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  }

                                                                                                                                                                                                                  var92 = 14756
                                                                                                                                                                                                                     ^ 836631861;
                                                                                                                                                                                                               }
                                                                                                                                                                                                            }
                                                                                                                                                                                                      }

                                                                                                                                                                                                      var163 = var165
                                                                                                                                                                                                         / (
                                                                                                                                                                                                            16872L
                                                                                                                                                                                                               ^ 5280934832092021200L
                                                                                                                                                                                                         );
                                                                                                                                                                                                   }
                                                                                                                                                                                             }

                                                                                                                                                                                             var10003 /= 7951L
                                                                                                                                                                                                ^ -1889167277824393928L;
                                                                                                                                                                                          }
                                                                                                                                                                                    }

                                                                                                                                                                                    var133 = var139
                                                                                                                                                                                       / (
                                                                                                                                                                                          9142L
                                                                                                                                                                                             ^ 411216971965337367L
                                                                                                                                                                                       );
                                                                                                                                                                                 }
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                  }

                                                                                                                                                                  var10003 /= 12848L
                                                                                                                                                                     ^ -4389083888433958810L;
                                                                                                                                                               }
                                                                                                                                                            }

                                                                                                                                                            var92 = 8309
                                                                                                                                                               ^ -10644382;
                                                                                                                                                         }
                                                                                                                                                      }
                                                                                                                                                   }

                                                                                                                                                   while (true) {
                                                                                                                                                      long var230;
                                                                                                                                                      int var148 = (
                                                                                                                                                               var230 = Ꮸ
                                                                                                                                                                  - (
                                                                                                                                                                     20655L
                                                                                                                                                                        ^ 3496761359219141216L
                                                                                                                                                                  )
                                                                                                                                                            )
                                                                                                                                                            == 0L
                                                                                                                                                         ? 0
                                                                                                                                                         : (
                                                                                                                                                            var230
                                                                                                                                                                  < 0L
                                                                                                                                                               ? -1
                                                                                                                                                               : 1
                                                                                                                                                         );
                                                                                                                                                      if (Ꮸ
                                                                                                                                                         != (
                                                                                                                                                            20655L
                                                                                                                                                               ^ 3496761359219141216L
                                                                                                                                                         )) {
                                                                                                                                                         if (var148
                                                                                                                                                            == (
                                                                                                                                                               12769
                                                                                                                                                                  ^ -12770
                                                                                                                                                            )) {
                                                                                                                                                            var24 = darzujwpfpztanjs(
                                                                                                                                                               var24,
                                                                                                                                                               -2087595836
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length()
                                                                                                                                                            );

                                                                                                                                                            while (true) {
                                                                                                                                                               long var231;
                                                                                                                                                               var92 = (
                                                                                                                                                                        var231 = Ꮸ
                                                                                                                                                                           - (
                                                                                                                                                                              21442L
                                                                                                                                                                                 ^ -7903832007166778113L
                                                                                                                                                                           )
                                                                                                                                                                     )
                                                                                                                                                                     == 0L
                                                                                                                                                                  ? 0
                                                                                                                                                                  : (
                                                                                                                                                                     var231
                                                                                                                                                                           < 0L
                                                                                                                                                                        ? -1
                                                                                                                                                                        : 1
                                                                                                                                                                  );
                                                                                                                                                               if (Ꮸ
                                                                                                                                                                  != (
                                                                                                                                                                     21442L
                                                                                                                                                                        ^ -7903832007166778113L
                                                                                                                                                                  )
                                                                                                                                                                  )
                                                                                                                                                                {
                                                                                                                                                                  if (var92
                                                                                                                                                                     == (
                                                                                                                                                                        15426
                                                                                                                                                                           ^ 15427
                                                                                                                                                                     )
                                                                                                                                                                     )
                                                                                                                                                                   {
                                                                                                                                                                     if (this.bordered
                                                                                                                                                                        )
                                                                                                                                                                      {
                                                                                                                                                                        var24 = 25646
                                                                                                                                                                           ^ 1755082872
                                                                                                                                                                           ^ var24;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           long var232;
                                                                                                                                                                           int var151 = (
                                                                                                                                                                                    var232 = Ꮸ
                                                                                                                                                                                       - (
                                                                                                                                                                                          1479L
                                                                                                                                                                                             ^ -3091613630254222814L
                                                                                                                                                                                       )
                                                                                                                                                                                 )
                                                                                                                                                                                 == 0L
                                                                                                                                                                              ? 0
                                                                                                                                                                              : (
                                                                                                                                                                                 var232
                                                                                                                                                                                       < 0L
                                                                                                                                                                                    ? -1
                                                                                                                                                                                    : 1
                                                                                                                                                                              );
                                                                                                                                                                           if (Ꮸ
                                                                                                                                                                              != (
                                                                                                                                                                                 1479L
                                                                                                                                                                                    ^ -3091613630254222814L
                                                                                                                                                                              )
                                                                                                                                                                              )
                                                                                                                                                                            {
                                                                                                                                                                              if (var151
                                                                                                                                                                                 == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                    >>> "\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                 )
                                                                                                                                                                               {
                                                                                                                                                                                 var20 = var11.text(
                                                                                                                                                                                    22560
                                                                                                                                                                                       ^ 1271711691
                                                                                                                                                                                 );
                                                                                                                                                                                 var24 = 25181
                                                                                                                                                                                    ^ 1623062472
                                                                                                                                                                                    ^ var24;
                                                                                                                                                                                 break;
                                                                                                                                                                              }

                                                                                                                                                                              int var152 = 23734
                                                                                                                                                                                 ^ -1696464838;
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     } else {
                                                                                                                                                                        label826:
                                                                                                                                                                        while (true) {
                                                                                                                                                                           long var233;
                                                                                                                                                                           var92 = (
                                                                                                                                                                                    var233 = Ꮸ
                                                                                                                                                                                       - (
                                                                                                                                                                                          4904723788521862772L
                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                .length()
                                                                                                                                                                                       )
                                                                                                                                                                                 )
                                                                                                                                                                                 == 0L
                                                                                                                                                                              ? 0
                                                                                                                                                                              : (
                                                                                                                                                                                 var233
                                                                                                                                                                                       < 0L
                                                                                                                                                                                    ? -1
                                                                                                                                                                                    : 1
                                                                                                                                                                              );
                                                                                                                                                                           if (var92
                                                                                                                                                                              != 0
                                                                                                                                                                              )
                                                                                                                                                                            {
                                                                                                                                                                              if (var92
                                                                                                                                                                                 == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                    >>> "\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                 )
                                                                                                                                                                               {
                                                                                                                                                                                 switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                                                                    var24
                                                                                                                                                                                 )) {
                                                                                                                                                                                    case 208040602:
                                                                                                                                                                                       var24 ^= 22263
                                                                                                                                                                                          ^ 550467339;
                                                                                                                                                                                    case 1133761979:
                                                                                                                                                                                       int var150 = 539
                                                                                                                                                                                          ^ 196161010;
                                                                                                                                                                                       var10003 = Ꮸ;

                                                                                                                                                                                       while (true) {
                                                                                                                                                                                          switch ((int)var10003) {
                                                                                                                                                                                             case -1165502208:
                                                                                                                                                                                                var10003 = 18160L
                                                                                                                                                                                                   ^ -8579235398442586527L;
                                                                                                                                                                                                break;
                                                                                                                                                                                             case 768330017:
                                                                                                                                                                                                var10003 = 10420L
                                                                                                                                                                                                   ^ -3102073137417301153L;
                                                                                                                                                                                                break;
                                                                                                                                                                                             case 1134985481:
                                                                                                                                                                                                var10003 = 4113L
                                                                                                                                                                                                   ^ 4159700862125515191L;
                                                                                                                                                                                                break;
                                                                                                                                                                                             case 2041341434:
                                                                                                                                                                                             default:
                                                                                                                                                                                                var20 = this.textColor(
                                                                                                                                                                                                   (boolean)var16,
                                                                                                                                                                                                   var150
                                                                                                                                                                                                );
                                                                                                                                                                                                var24 = 18305
                                                                                                                                                                                                   ^ 686745534
                                                                                                                                                                                                   ^ var24;
                                                                                                                                                                                                break label826;
                                                                                                                                                                                          }

                                                                                                                                                                                          var10003 /= 14942L
                                                                                                                                                                                             ^ 6075464317038387912L;
                                                                                                                                                                                       }
                                                                                                                                                                                    case 506094526:
                                                                                                                                                                                    default:
                                                                                                                                                                                       break label994;
                                                                                                                                                                                    case 737869267:
                                                                                                                                                                                 }
                                                                                                                                                                              } else {
                                                                                                                                                                                 var92 = 9813
                                                                                                                                                                                    ^ -1207963673;
                                                                                                                                                                              }
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     }

                                                                                                                                                                     var24 = 31607
                                                                                                                                                                        ^ 507890466
                                                                                                                                                                        ^ var24;
                                                                                                                                                                     long var71 = Ꮸ;

                                                                                                                                                                     while (true) {
                                                                                                                                                                        long var76;
                                                                                                                                                                        switch ((int)var71) {
                                                                                                                                                                           case -1540050718:
                                                                                                                                                                              var76 = 9039L
                                                                                                                                                                                 ^ 3016193911092954495L;
                                                                                                                                                                              break;
                                                                                                                                                                           case -282946621:
                                                                                                                                                                              var76 = 15420L
                                                                                                                                                                                 ^ -6886817418580329185L;
                                                                                                                                                                              break;
                                                                                                                                                                           case 2041341434:
                                                                                                                                                                           default:
                                                                                                                                                                              while (true) {
                                                                                                                                                                                 long var234;
                                                                                                                                                                                 var92 = (
                                                                                                                                                                                          var234 = Ꮸ
                                                                                                                                                                                             - (
                                                                                                                                                                                                5538L
                                                                                                                                                                                                   ^ 1004412931558881428L
                                                                                                                                                                                             )
                                                                                                                                                                                       )
                                                                                                                                                                                       == 0L
                                                                                                                                                                                    ? 0
                                                                                                                                                                                    : (
                                                                                                                                                                                       var234
                                                                                                                                                                                             < 0L
                                                                                                                                                                                          ? -1
                                                                                                                                                                                          : 1
                                                                                                                                                                                    );
                                                                                                                                                                                 if (Ꮸ
                                                                                                                                                                                    != (
                                                                                                                                                                                       5538L
                                                                                                                                                                                          ^ 1004412931558881428L
                                                                                                                                                                                    )
                                                                                                                                                                                    )
                                                                                                                                                                                  {
                                                                                                                                                                                    if (var92
                                                                                                                                                                                       == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                             .length()
                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                             .length()
                                                                                                                                                                                       )
                                                                                                                                                                                     {
                                                                                                                                                                                       var22 = class_310.method_1551()
                                                                                                                                                                                          .field_1772;
                                                                                                                                                                                       var24 = 27198
                                                                                                                                                                                          ^ 1725003137
                                                                                                                                                                                          ^ var24;

                                                                                                                                                                                       while (true) {
                                                                                                                                                                                          long var235;
                                                                                                                                                                                          var92 = (
                                                                                                                                                                                                   var235 = Ꮸ
                                                                                                                                                                                                      - (
                                                                                                                                                                                                         17288L
                                                                                                                                                                                                            ^ -6570828079113285902L
                                                                                                                                                                                                      )
                                                                                                                                                                                                )
                                                                                                                                                                                                == 0L
                                                                                                                                                                                             ? 0
                                                                                                                                                                                             : (
                                                                                                                                                                                                var235
                                                                                                                                                                                                      < 0L
                                                                                                                                                                                                   ? -1
                                                                                                                                                                                                   : 1
                                                                                                                                                                                             );
                                                                                                                                                                                          if (Ꮸ
                                                                                                                                                                                             != (
                                                                                                                                                                                                17288L
                                                                                                                                                                                                   ^ -6570828079113285902L
                                                                                                                                                                                             )
                                                                                                                                                                                             )
                                                                                                                                                                                           {
                                                                                                                                                                                             if (var92
                                                                                                                                                                                                == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                      .length()
                                                                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                                                                      .length()
                                                                                                                                                                                                )
                                                                                                                                                                                              {
                                                                                                                                                                                                class_2561 var72 = this.method_25369();
                                                                                                                                                                                                long var110 = Ꮸ;

                                                                                                                                                                                                while (true) {
                                                                                                                                                                                                   long var128;
                                                                                                                                                                                                   switch ((int)var110) {
                                                                                                                                                                                                      case -1263164897:
                                                                                                                                                                                                         var128 = 29870L
                                                                                                                                                                                                            ^ 7596824629633766990L;
                                                                                                                                                                                                         break;
                                                                                                                                                                                                      case -60662601:
                                                                                                                                                                                                         var128 = 16534L
                                                                                                                                                                                                            ^ 5557702103034339175L;
                                                                                                                                                                                                         break;
                                                                                                                                                                                                      case 2041341434:
                                                                                                                                                                                                      default:
                                                                                                                                                                                                         var14 = var72.getString();
                                                                                                                                                                                                         var24 = 30078
                                                                                                                                                                                                            ^ 2047472095
                                                                                                                                                                                                            ^ var24;
                                                                                                                                                                                                         long var111 = Ꮸ;

                                                                                                                                                                                                         while (true) {
                                                                                                                                                                                                            long var127;
                                                                                                                                                                                                            switch ((int)var111) {
                                                                                                                                                                                                               case 1066023758:
                                                                                                                                                                                                                  var127 = 19595L
                                                                                                                                                                                                                     ^ 5295210981922400522L;
                                                                                                                                                                                                                  break;
                                                                                                                                                                                                               case 1390034307:
                                                                                                                                                                                                                  var127 = 23119L
                                                                                                                                                                                                                     ^ 6148559835402331855L;
                                                                                                                                                                                                                  break;
                                                                                                                                                                                                               case 2041341434:
                                                                                                                                                                                                               default:
                                                                                                                                                                                                                  if (this.navigation
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                   {
                                                                                                                                                                                                                     var24 = 731022848
                                                                                                                                                                                                                           >>> "\u0000\u0000"
                                                                                                                                                                                                                              .length()
                                                                                                                                                                                                                        ^ var24;
                                                                                                                                                                                                                     long var114 = Ꮸ;

                                                                                                                                                                                                                     label744:
                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                        long var126;
                                                                                                                                                                                                                        switch ((int)var114) {
                                                                                                                                                                                                                           case -2146030984:
                                                                                                                                                                                                                              var126 = 814L
                                                                                                                                                                                                                                 ^ -1058818494934064414L;
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case 78034725:
                                                                                                                                                                                                                              var126 = 15602L
                                                                                                                                                                                                                                 ^ -743070077575735660L;
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case 740794239:
                                                                                                                                                                                                                              var126 = 17044L
                                                                                                                                                                                                                                 ^ -4426858748611896942L;
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case 2041341434:
                                                                                                                                                                                                                           default:
                                                                                                                                                                                                                              var14 = ConfigUi.navigationLabel(
                                                                                                                                                                                                                                 var14
                                                                                                                                                                                                                              );
                                                                                                                                                                                                                              var24 = 10425
                                                                                                                                                                                                                                 ^ 1101243362
                                                                                                                                                                                                                                 ^ var24;
                                                                                                                                                                                                                              break label744;
                                                                                                                                                                                                                        }

                                                                                                                                                                                                                        var114 = var126
                                                                                                                                                                                                                           / (
                                                                                                                                                                                                                              30832L
                                                                                                                                                                                                                                 ^ -6068401990230818291L
                                                                                                                                                                                                                           );
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  } else {
                                                                                                                                                                                                                     label763:
                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                        long var236;
                                                                                                                                                                                                                        var92 = (
                                                                                                                                                                                                                                 var236 = Ꮸ
                                                                                                                                                                                                                                    - (
                                                                                                                                                                                                                                       -5159534875094151748L
                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              == 0L
                                                                                                                                                                                                                           ? 0
                                                                                                                                                                                                                           : (
                                                                                                                                                                                                                              var236
                                                                                                                                                                                                                                    < 0L
                                                                                                                                                                                                                                 ? -1
                                                                                                                                                                                                                                 : 1
                                                                                                                                                                                                                           );
                                                                                                                                                                                                                        if (var92
                                                                                                                                                                                                                           != 0
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                         {
                                                                                                                                                                                                                           if (var92
                                                                                                                                                                                                                              == (
                                                                                                                                                                                                                                 18813
                                                                                                                                                                                                                                    ^ -18814
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                              switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                                                                                                                 var24
                                                                                                                                                                                                                              )) {
                                                                                                                                                                                                                                 case 130506398:
                                                                                                                                                                                                                                    var24 ^= 29537
                                                                                                                                                                                                                                       ^ 1262967226;
                                                                                                                                                                                                                                    break label763;
                                                                                                                                                                                                                                 case 909511470:
                                                                                                                                                                                                                                    break;
                                                                                                                                                                                                                                 case 1183862006:
                                                                                                                                                                                                                                    break label763;
                                                                                                                                                                                                                                 case 2144145916:
                                                                                                                                                                                                                                 default:
                                                                                                                                                                                                                                    break label994;
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                           } else {
                                                                                                                                                                                                                              var92 = 9406
                                                                                                                                                                                                                                 ^ -2139386685;
                                                                                                                                                                                                                           }
                                                                                                                                                                                                                        }
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  }

                                                                                                                                                                                                                  long var115 = Ꮸ;

                                                                                                                                                                                                                  while (true) {
                                                                                                                                                                                                                     switch ((int)var115) {
                                                                                                                                                                                                                        case -152955016:
                                                                                                                                                                                                                           var115 = (
                                                                                                                                                                                                                                 22261L
                                                                                                                                                                                                                                    ^ 6247646843274763763L
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              / (
                                                                                                                                                                                                                                 26796L
                                                                                                                                                                                                                                    ^ -9184633765228492225L
                                                                                                                                                                                                                              );
                                                                                                                                                                                                                           break;
                                                                                                                                                                                                                        case 2041341434:
                                                                                                                                                                                                                        default:
                                                                                                                                                                                                                           if (!this.navigation
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                              var92 = -366514336
                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                    .length();
                                                                                                                                                                                                                              long var155 = Ꮸ;

                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                 long var159;
                                                                                                                                                                                                                                 switch ((int)var155) {
                                                                                                                                                                                                                                    case -1806881322:
                                                                                                                                                                                                                                       var159 = 19309L
                                                                                                                                                                                                                                          ^ -8912584979466857276L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 517988909:
                                                                                                                                                                                                                                       var159 = 15464L
                                                                                                                                                                                                                                          ^ 2585839386476034464L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 2041341434:
                                                                                                                                                                                                                                    default:
                                                                                                                                                                                                                                       var24 = darzujwpfpztanjs(
                                                                                                                                                                                                                                          var24,
                                                                                                                                                                                                                                          var92
                                                                                                                                                                                                                                       );
                                                                                                                                                                                                                                       var19 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                             .length()
                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                             .length();
                                                                                                                                                                                                                                       var24 = 1571122572
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                          ^ var24;
                                                                                                                                                                                                                                       break label1079;
                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                 var155 = var159
                                                                                                                                                                                                                                    / (
                                                                                                                                                                                                                                       18479L
                                                                                                                                                                                                                                          ^ 7823057511324583069L
                                                                                                                                                                                                                                    );
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                           }

                                                                                                                                                                                                                           var24 = -931640380
                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                              ^ var24;
                                                                                                                                                                                                                           var19 = 14115
                                                                                                                                                                                                                              ^ 14137;

                                                                                                                                                                                                                           label732:
                                                                                                                                                                                                                           while (true) {
                                                                                                                                                                                                                              long var116 = Ꮸ;

                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                 long var117;
                                                                                                                                                                                                                                 switch ((int)var116) {
                                                                                                                                                                                                                                    case -295112783:
                                                                                                                                                                                                                                       var117 = 25872L
                                                                                                                                                                                                                                          ^ -5051467963270568021L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 59874269:
                                                                                                                                                                                                                                       var117 = 15488L
                                                                                                                                                                                                                                          ^ -2966603408582456706L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 2041341434:
                                                                                                                                                                                                                                    default:
                                                                                                                                                                                                                                       switch (ewghpsnuxtikprom.intfxjihstfbuyra(
                                                                                                                                                                                                                                          var24
                                                                                                                                                                                                                                       )) {
                                                                                                                                                                                                                                          case 48539285:
                                                                                                                                                                                                                                             var24 ^= 2147109160
                                                                                                                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                                                                                                                   .length();
                                                                                                                                                                                                                                          case 861585683:
                                                                                                                                                                                                                                             break label1079;
                                                                                                                                                                                                                                          case 1258121020:
                                                                                                                                                                                                                                          default:
                                                                                                                                                                                                                                             break label994;
                                                                                                                                                                                                                                          case 1832128006:
                                                                                                                                                                                                                                             continue label732;
                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                 var116 = var117
                                                                                                                                                                                                                                    / (
                                                                                                                                                                                                                                       10358L
                                                                                                                                                                                                                                          ^ -3163362734075285468L
                                                                                                                                                                                                                                    );
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                           }
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  }
                                                                                                                                                                                                            }

                                                                                                                                                                                                            var111 = var127
                                                                                                                                                                                                               / (
                                                                                                                                                                                                                  19166L
                                                                                                                                                                                                                     ^ 2920011571040227201L
                                                                                                                                                                                                               );
                                                                                                                                                                                                         }
                                                                                                                                                                                                   }

                                                                                                                                                                                                   var110 = var128
                                                                                                                                                                                                      / (
                                                                                                                                                                                                         28332L
                                                                                                                                                                                                            ^ -6806131637178802245L
                                                                                                                                                                                                      );
                                                                                                                                                                                                }
                                                                                                                                                                                             }

                                                                                                                                                                                             var92 = -909618664
                                                                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                                                                   .length();
                                                                                                                                                                                          }
                                                                                                                                                                                       }
                                                                                                                                                                                    }

                                                                                                                                                                                    var92 = 15681
                                                                                                                                                                                       ^ -1725910464;
                                                                                                                                                                                 }
                                                                                                                                                                              }
                                                                                                                                                                        }

                                                                                                                                                                        var71 = var76
                                                                                                                                                                           / (
                                                                                                                                                                              12816L
                                                                                                                                                                                 ^ -3415684125207288322L
                                                                                                                                                                           );
                                                                                                                                                                     }
                                                                                                                                                                  }

                                                                                                                                                                  var92 = 28900
                                                                                                                                                                     ^ 819121030;
                                                                                                                                                               }
                                                                                                                                                            }
                                                                                                                                                         }

                                                                                                                                                         int var149 = 10213
                                                                                                                                                            ^ -365449088;
                                                                                                                                                      }
                                                                                                                                                   }
                                                                                                                                             }
                                                                                                                                          }
                                                                                                                                       }

                                                                                                                                       var92 = 163442768
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length();
                                                                                                                                    }
                                                                                                                                 }
                                                                                                                              }

                                                                                                                              var10005 = 12088 ^ -5757717;
                                                                                                                           }
                                                                                                                        }
                                                                                                                  }

                                                                                                                  var10007 /= 1427548523725080776L
                                                                                                                     >>> "\u0000\u0000".length();
                                                                                                               }
                                                                                                            }

                                                                                                            var10005 = 31132 ^ -801864846;
                                                                                                         }
                                                                                                      }
                                                                                                   }

                                                                                                   var10004 = 26548 ^ 1383062060;
                                                                                                }
                                                                                             }
                                                                                          }

                                                                                          int var168 = 18937 ^ 189192459;
                                                                                       }
                                                                                    }
                                                                              }
                                                                           }
                                                                        }

                                                                        var10001 = 17360 ^ -267095345;
                                                                     }
                                                                  }
                                                               }

                                                               long var73 = Ꮸ;

                                                               while (true) {
                                                                  var73 = switch ((int)var73) {
                                                                        case -586550883 -> -758298767551732908L >>> "\u0000\u0000".length();
                                                                        case -583976262 -> -2635436529451575016L >>> "\u0000\u0000".length();
                                                                        case -344268787 -> 8376L ^ -6004625742873329603L;
                                                                        default -> {
                                                                           IOException var74 = new IOException;

                                                                           while (true) {
                                                                              long var237;
                                                                              int var153 = (var237 = Ꮸ - (19063L ^ 7025965817975440961L)) == 0L
                                                                                 ? 0
                                                                                 : (var237 < 0L ? -1 : 1);
                                                                              if (Ꮸ != (19063L ^ 7025965817975440961L)) {
                                                                                 if (var153 == (32739 ^ -32740)) {
                                                                                    var74./* $VF: Unable to resugar constructor */<init>();
                                                                                    throw var74;
                                                                                 }

                                                                                 int var154 = 31166 ^ -316540561;
                                                                              }
                                                                           }
                                                                        }
                                                                     }
                                                                     / (827L ^ 3207217925114168148L);
                                                               }
                                                            }

                                                            var24 = -1463115032 >>> "\u0000\u0000".length() ^ var24;
                                                            int var156 = "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length();
                                                            int var173 = var8
                                                               - var19
                                                                  * ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                                                            long var185 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var185) {
                                                                  case -1025894958:
                                                                     var185 = 32340L ^ 4680336125919096974L;
                                                                     break;
                                                                  case 824233634:
                                                                     var185 = 29662L ^ -6542329021588345661L;
                                                                     break;
                                                                  case 879903099:
                                                                     var185 = 5269L ^ -88604771504061897L;
                                                                     break;
                                                                  case 2041341434:
                                                                  default:
                                                                     while (true) {
                                                                        long var238;
                                                                        int var174 = (var238 = Ꮸ - (11461L ^ 8253710885365890310L)) == 0L
                                                                           ? 0
                                                                           : (var238 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (11461L ^ 8253710885365890310L)) {
                                                                           if (var174 == (4585 ^ -4586)) {
                                                                              String var15 = ConfigUi.fitText(var22, var14, Math.max(var156, var173));
                                                                              var24 = 11272 ^ 1528789570 ^ var24;

                                                                              while (true) {
                                                                                 long var239;
                                                                                 var10001 = (var239 = Ꮸ - (14216L ^ -3942086315269957329L)) == 0L
                                                                                    ? 0
                                                                                    : (var239 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (14216L ^ -3942086315269957329L)) {
                                                                                    if (var10001
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       int var18;
                                                                                       if (this.navigation) {
                                                                                          var24 = 3806 ^ 920807755 ^ var24;
                                                                                          var18 = var6 + var19;
                                                                                          var24 = 26726 ^ 1822636598 ^ var24;
                                                                                       } else {
                                                                                          var24 = 69717156 >>> "\u0000\u0000".length() ^ var24;

                                                                                          while (true) {
                                                                                             long var240;
                                                                                             int var186 = (var240 = Ꮸ - (8911L ^ 8133007559571003923L)) == 0L
                                                                                                ? 0
                                                                                                : (var240 < 0L ? -1 : 1);
                                                                                             if (Ꮸ != (8911L ^ 8133007559571003923L)) {
                                                                                                if (var186 == (18851 ^ -18852)) {
                                                                                                   var18 = var6
                                                                                                      + (var8 - var22.method_1727(var15)) / (9100 ^ 9102);
                                                                                                   var24 = 12760 ^ 1531508532 ^ var24;
                                                                                                   break;
                                                                                                }

                                                                                                int var187 = 23532 ^ -2023535731;
                                                                                             }
                                                                                          }
                                                                                       }

                                                                                       var24 = 18077 ^ 579557695 ^ var24;
                                                                                       long var121 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var121) {
                                                                                             case 1082134377:
                                                                                                var121 = (2579L ^ 8661080682654429821L)
                                                                                                   / (8671L ^ 8032326799374914332L);
                                                                                                break;
                                                                                             case 2041341434:
                                                                                             default:
                                                                                                int var17;
                                                                                                if (this.bordered) {
                                                                                                   var24 = 20028 ^ 2090571855 ^ var24;

                                                                                                   label658:
                                                                                                   while (true) {
                                                                                                      long var241;
                                                                                                      var10001 = (
                                                                                                               var241 = Ꮸ
                                                                                                                  - (
                                                                                                                     -1082671822448418060L
                                                                                                                        >>> "\u0000\u0000".length()
                                                                                                                  )
                                                                                                            )
                                                                                                            == 0L
                                                                                                         ? 0
                                                                                                         : (var241 < 0L ? -1 : 1);
                                                                                                      if (var10001 != 0) {
                                                                                                         if (var10001 == (257 ^ -258)) {
                                                                                                            int var158 = 9262 ^ 1335253185;
                                                                                                            var10003 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               switch ((int)var10003) {
                                                                                                                  case -1514717874:
                                                                                                                     var10003 = 20362L ^ 3573998059356623299L;
                                                                                                                     break;
                                                                                                                  case -1386550655:
                                                                                                                     var10003 = 11286L ^ -1948136123011770113L;
                                                                                                                     break;
                                                                                                                  case 2041341434:
                                                                                                                  default:
                                                                                                                     var17 = this.template
                                                                                                                        .faceHeight(var9, var158);
                                                                                                                     var24 = 2950 ^ 1844853211 ^ var24;
                                                                                                                     break label658;
                                                                                                               }

                                                                                                               var10003 /= 10400L ^ 6754687637517686261L;
                                                                                                            }
                                                                                                         }

                                                                                                         var10001 = 14279 ^ 1528416955;
                                                                                                      }
                                                                                                   }
                                                                                                } else {
                                                                                                   var24 = 6009 ^ 120885859 ^ var24;
                                                                                                   var17 = var9;
                                                                                                   var24 = 1499825360 >>> "\u0000\u0000".length() ^ var24;
                                                                                                }

                                                                                                var24 = 18473 ^ 1859358392 ^ var24;
                                                                                                long var124 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var125;
                                                                                                   switch ((int)var124) {
                                                                                                      case -1686343977:
                                                                                                         var125 = 16293L ^ 7974036152960935995L;
                                                                                                         break;
                                                                                                      case -1437122572:
                                                                                                         var125 = -5573412023723774596L
                                                                                                            >>> "\u0000\u0000".length();
                                                                                                         break;
                                                                                                      case 2041341434:
                                                                                                      default:
                                                                                                         int var21;
                                                                                                         if (!this.bordered) {
                                                                                                            var24 = 22829 ^ 1656208687 ^ var24;
                                                                                                            var21 = "\u0000\u0000\u0000\u0000".length()
                                                                                                               >>> "\u0000\u0000".length();
                                                                                                            var24 = 522853572 >>> "\u0000\u0000".length()
                                                                                                               ^ var24;
                                                                                                         } else {
                                                                                                            var24 = 30477 ^ 940907805 ^ var24;
                                                                                                            var21 = 15362 ^ 15362;
                                                                                                            var24 = 26921 ^ 1567121418 ^ var24;
                                                                                                         }

                                                                                                         while (true) {
                                                                                                            long var242;
                                                                                                            int var197 = (
                                                                                                                     var242 = Ꮸ
                                                                                                                        - (16071L ^ -1756759673237953963L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var242 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (16071L ^ -1756759673237953963L)) {
                                                                                                               if (var197
                                                                                                                  == "\u0000\u0000\u0000\u0000".length()
                                                                                                                     >>> "\u0000\u0000".length()) {
                                                                                                                  var1.method_51433(
                                                                                                                     var22,
                                                                                                                     var15,
                                                                                                                     var18,
                                                                                                                     var7
                                                                                                                        + (var17 - (9665 ^ 9673))
                                                                                                                           / (17252 ^ 17254),
                                                                                                                     var20,
                                                                                                                     (boolean)var21
                                                                                                                  );
                                                                                                                  var24 = 834222776 >>> "\u0000\u0000".length()
                                                                                                                     ^ var24;
                                                                                                                  return;
                                                                                                               }

                                                                                                               var197 = 1679034944 >>> "\u0000\u0000".length();
                                                                                                            }
                                                                                                         }
                                                                                                   }

                                                                                                   var124 = var125
                                                                                                      / (1499096230383936992L >>> "\u0000\u0000".length());
                                                                                                }
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10001 = 30918 ^ 1617234399;
                                                                                 }
                                                                              }
                                                                           }

                                                                           int var175 = 28983 ^ 743198280;
                                                                        }
                                                                     }
                                                               }

                                                               var185 /= 11137L ^ -8936895609450626143L;
                                                            }
                                                      }

                                                      var86 = var140 / (19625L ^ -296083046510114821L);
                                                   }
                                             }
                                          }
                                    }
                                 }
                              }

                              var10001 = 19074 ^ 38165852;
                           }
                        }
                     }

                     var10001 = 24656 ^ 2108871135;
                  }
               }
            }

            var10001 = 8714 ^ -1037745188;
         }
      }
   }

   public ConfigButton(int var1, int var2, int var3, int var4, class_2561 var5, Runnable var6, boolean var7, boolean var8, int var9) {
      int var12 = 21147 ^ 508281167 ^ 2095557796 >>> "\u0000\u0000".length();

      while (true) {
         long var34;
         int var10012 = (var34 = Ꮸ - (13710L ^ 3963261458578945486L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
         if (Ꮸ != (13710L ^ 3963261458578945486L)) {
            if (var10012 == (10341 ^ -10342)) {
               this(var1, var2, var3, var4, var5, var6, var7, var8, 19118 ^ -2147464530, 23677 ^ 2147459970, 21988 ^ 835458048);

               while (true) {
                  long var35;
                  int var10001 = (var35 = Ꮸ - (18318L ^ -4720278280148122718L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                  if (Ꮸ != (18318L ^ -4720278280148122718L)) {
                     if (var10001 == (25852 ^ 25853)) {
                        switch (ewghpsnuxtikprom.intfxjihstfbuyra(var12)) {
                           case 22761503:
                              var12 = 963753108 >>> "\u0000\u0000".length() ^ var12;
                           case 1821069384:
                              int var21 = 19916 ^ 1141324463;
                              var10001 = 1251991000 >>> "\u0000\u0000".length();
                              byte[] var14 = new byte[22059 ^ 22050];
                              var14[7098 ^ 7099] = (byte)(136 >>> "\u0000\u0000".length());
                              var14[20636 ^ 20637] = (byte)(200 >>> "\u0000\u0000".length());
                              var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                 >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
                              var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(21365 ^ 21324);
                              var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(23278 ^ 23256);
                              var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(216 >>> "\u0000\u0000".length());
                              var14[3996 ^ 3999] = (byte)(204 >>> "\u0000\u0000".length());
                              var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(18111 ^ 18055);
                              var14[31156 ^ 31156] = (byte)(29447 ^ 29492);
                              var14[31177 ^ 31169] = (byte)(212 >>> "\u0000\u0000".length());

                              while (true) {
                                 long var36;
                                 int var10003 = (var36 = Ꮸ - (4635L ^ -2653614709473210521L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                 if (Ꮸ != (4635L ^ -2653614709473210521L)) {
                                    if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       var12 = var21 ^ var10001 ^ Integer.parseInt(new String(var14)) ^ var9;

                                       while (true) {
                                          long var37;
                                          int var26 = (var37 = Ꮸ - (2514L ^ -5161554792897898439L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                          if (Ꮸ != (2514L ^ -5161554792897898439L)) {
                                             if (var26 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                while (true) {
                                                   long var38;
                                                   var26 = (var38 = Ꮸ - (9372L ^ 7634514231750931955L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                   if (Ꮸ != (9372L ^ 7634514231750931955L)) {
                                                      if (var26 == (7013 ^ -7014)) {
                                                         this.kppjRklVCL = 9820 ^ 2093461833 ^ pui6TRivyU;
                                                         var10001 = 31502 ^ 1966180032;
                                                         long var30 = Ꮸ;

                                                         while (true) {
                                                            long var31;
                                                            switch ((int)var30) {
                                                               case -2070223100:
                                                                  var31 = 23109L ^ 5666104667208782999L;
                                                                  break;
                                                               case 12188172:
                                                                  var31 = 17429L ^ -7278985629189449625L;
                                                                  break;
                                                               case 493054781:
                                                                  var31 = -989668006447808556L >>> "\u0000\u0000".length();
                                                                  break;
                                                               case 2041341434:
                                                               default:
                                                                  var12 = darzujwpfpztanjs(var12, var10001);
                                                                  var12 = 9929 ^ 1058243179 ^ var12;
                                                                  return;
                                                            }

                                                            var30 = var31 / (27838L ^ 6209614494634002330L);
                                                         }
                                                      }

                                                      var26 = 3191 ^ -1263490427;
                                                   }
                                                }
                                             }

                                             var26 = 25981 ^ -149142851;
                                          }
                                       }
                                    }

                                    var10003 = 17643 ^ 1336448738;
                                 }
                              }
                           case 177313668:
                           default:
                              while (true) {
                                 long var39;
                                 int var10000 = (var39 = Ꮸ - (17246L ^ 9206390712753184882L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                 if (Ꮸ != (17246L ^ 9206390712753184882L)) {
                                    if (var10000 == (30797 ^ -30798)) {
                                       IOException var20 = new IOException;
                                       long var10002 = Ꮸ;

                                       while (true) {
                                          var10002 = switch ((int)var10002) {
                                             case -1893109166 -> -3083611299181397000L >>> "\u0000\u0000".length();
                                             case -1550738091 -> 7582L ^ 7451269022601543506L;
                                             case 737888727 -> 3758600338470433544L >>> "\u0000\u0000".length();
                                             default -> {
                                                var20./* $VF: Unable to resugar constructor */<init>();
                                                throw var20;
                                             }
                                          } / (29322L ^ 8922339840662921637L);
                                       }
                                    }

                                    var10000 = 10599 ^ -1150715171;
                                 }
                              }
                           case 1468238005:
                        }
                     } else {
                        var10001 = 17355 ^ 758886448;
                     }
                  }
               }
            }

            var10012 = 579 ^ -2021337873;
         }
      }
   }
}
