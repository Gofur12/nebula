package com.soundify.ui.widget.slider;

import com.soundify.security.NetworkUtils;
import com.soundify.ui.config.ConfigI18n;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.function.IntConsumer;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public class ConfigPercentSlider extends AbstractConfigSlider {
   private transient int mHp3gcUpY7;
   private final String valueSuffix;
   private static int ln0h8ET3OM;
   private final IntConsumer onChange;
   public static long Ꮸ;
   private int value;
   private final int min;
   private final int max;
   private final String label;
   private static byte[] zzjnzqfalc;
   private final boolean showGrid;

   private static int dmohzpntibdcmaxl(int var0, int var1) {
      return var1 ^ var0;
   }

   @Override
   protected void updateFromMouse(double var1) {
      int var6 = 31792 ^ 195520464 ^ 18839 ^ 1566609952 ^ 3235 ^ 1873107401;
      var6 = 20158 ^ 1560354770 ^ var6;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -219092621:
               var10001 = 18254L ^ 3643972053393587885L;
               break;
            case 1036764041:
               var10001 = 3615L ^ -7173091878844517829L;
               break;
            case 1349604623:
               var10001 = 2394L ^ -5522147370511199087L;
               break;
            case 1663291152:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1902000652:
                        var10002 = 28694L ^ -1531611945447645395L;
                        break;
                     case -1442457599:
                        var10002 = -8173546671851111872L >>> "\u0000\u0000".length();
                        break;
                     case -1138572627:
                        var10002 = 21333L ^ -4417896469127124062L;
                        break;
                     case 1663291152:
                     default:
                        int var3 = this.max - this.min;
                        var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -1240865963:
                                 var10002 = 19373L ^ -4105055007598222013L;
                                 break;
                              case -1177079188:
                                 var10002 = 6033L ^ -3254073968034986776L;
                                 break;
                              case -26501827:
                                 var10002 = 23906L ^ -2773766847619225507L;
                                 break;
                              case 1663291152:
                              default:
                                 double var9 = this.min;
                                 int var10004 = -722920812 >>> "\u0000\u0000".length();
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -142984912:
                                          var10005 = 31468L ^ 3234637202726708470L;
                                          break;
                                       case 184430629:
                                          var10005 = 28275L ^ -501499513852265032L;
                                          break;
                                       case 1663291152:
                                       default:
                                          while (true) {
                                             long var20;
                                             int var13 = (var20 = Ꮸ - (8961499811123965436L >>> "\u0000\u0000".length())) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                             if (var13 != 0) {
                                                if (var13 == (25584 ^ -25585)) {
                                                   int var10 = (int)Math.round(var9 + this.mouseProgress(var1, var10004) * var3);
                                                   int var15 = 12355 ^ 1094220451;
                                                   long var10003 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10003) {
                                                         case -508724726:
                                                            var10003 = 25418L ^ 6286338332993300896L;
                                                            break;
                                                         case 870017480:
                                                            var10003 = 8044L ^ -132521449941355409L;
                                                            break;
                                                         case 1663291152:
                                                         default:
                                                            this.setValue(var10, var15);
                                                            var6 = 32345 ^ 1323339046 ^ var6;
                                                            return;
                                                      }

                                                      var10003 /= 20970L ^ -8973600950876036493L;
                                                   }
                                                }

                                                int var14 = 10843 ^ 1751632738;
                                             }
                                          }
                                       case 1957989797:
                                          var10005 = 11277L ^ -3615975050859845938L;
                                    }

                                    var10005 /= 9107L ^ 1087290006244566566L;
                                 }
                           }

                           var10002 /= 31433L ^ 6957062969142137482L;
                        }
                  }

                  var10002 /= 12195L ^ -6629159265620887016L;
               }
         }

         var10001 /= 3288L ^ 7604459027243432818L;
      }
   }

   public static String alnqpbdizu(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2105488242:
               var10001 = -1012839129514895172L >>> "\u0000\u0000".length();
               break;
            case 359274704:
               var10001 = 16015L ^ 5395443088505636838L;
               break;
            case 1663291152:
            default:
               while (true) {
                  long var25;
                  int var20 = (var25 = Ꮸ - (-4766719176236632620L >>> "\u0000\u0000".length())) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                  if (var20 != 0) {
                     if (var20 == (16753 ^ -16754)) {
                        byte[] var2 = Integer.toString(var1).getBytes();

                        label99:
                        for (int var3 = "".length() >>> "\u0000\u0000".length(); var3 < var0.length; var3 += 31661 ^ 31660) {
                           byte var5 = var0[var3];
                           int var12 = var3 % var2.length;
                           byte var9 = var2[var12];
                           int var6 = var5 ^ var9;
                           var0[var3] = (byte)var6;
                           byte var7 = var0[var3];

                           while (true) {
                              long var26;
                              int var10000 = (var26 = Ꮸ - (16714L ^ -7821249048630193429L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                              if (Ꮸ != (16714L ^ -7821249048630193429L)) {
                                 if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    byte[] var10 = zzjnzqfalc;
                                    long var16 = Ꮸ;

                                    while (true) {
                                       long var17;
                                       switch ((int)var16) {
                                          case -1874928206:
                                             var17 = 32321L ^ 4434600724002155993L;
                                             break;
                                          case -160554586:
                                             var17 = 17L ^ -5060428975671925377L;
                                             break;
                                          case 1459633008:
                                             var17 = 17895L ^ 7231993897527138335L;
                                             break;
                                          case 1663291152:
                                          default:
                                             byte[] var14 = zzjnzqfalc;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label99;
                                       }

                                       var16 = var17 / (32458L ^ 5812814714938226482L);
                                    }
                                 }

                                 var10000 = 22265 ^ 598985758;
                              }
                           }
                        }

                        long var18 = Ꮸ;

                        while (true) {
                           switch ((int)var18) {
                              case -2104793640:
                                 var18 = 5119L ^ -1538935218643973727L;
                                 break;
                              case -183999116:
                                 var18 = 9465L ^ -4830833748139012894L;
                                 break;
                              case 1663291152:
                              default:
                                 String var4 = new String;

                                 while (true) {
                                    long var27;
                                    int var10002 = (var27 = Ꮸ - (3220L ^ -8630736707926705497L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                    if (Ꮸ != (3220L ^ -8630736707926705497L)) {
                                       if (var10002 == (7117 ^ 7116)) {
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -785931097:
                                                   var10003 = 23675L ^ 7760292832073262474L;
                                                   break;
                                                case 1614736046:
                                                   var10003 = 29720L ^ 4425803039145598710L;
                                                   break;
                                                case 1663291152:
                                                default:
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                             }

                                             var10003 /= 2083L ^ -6717867397832977561L;
                                          }
                                       }

                                       var10002 = 30068 ^ -30201225;
                                    }
                                 }
                           }

                           var18 /= 30876L ^ -2518009936461999986L;
                        }
                     }

                     int var21 = 10186 ^ 1334682172;
                  }
               }
         }

         var10001 /= 9889L ^ -7026873869181178699L;
      }
   }

   @Override
   protected void adjustStep(int var1, int var2) {
      int var4 = 18931 ^ 1660700655 ^ 1899850672 >>> "\u0000\u0000".length() ^ 15159 ^ 1873112669 ^ var2;
      var4 = 9938 ^ 2057517341 ^ var4;

      while (true) {
         long var10;
         int var10002 = (var10 = Ꮸ - (23517L ^ -6412019242729555512L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (23517L ^ -6412019242729555512L)) {
            if (var10002 == (27744 ^ 27745)) {
               int var10001 = this.value + var1;
               var10002 = 9684 ^ 1094217524;
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1638928034:
                        var10003 = 4796L ^ -5446022919742451660L;
                        break;
                     case -689936246:
                        var10003 = 1082L ^ 4368122011859432639L;
                        break;
                     case 449066992:
                        var10003 = 21402L ^ -8713109952439366211L;
                        break;
                     case 1663291152:
                     default:
                        this.setValue(var10001, var10002);
                        var4 = 12171 ^ 1462833029 ^ var4;
                        return;
                  }

                  var10003 /= 3476L ^ -3989031310263662951L;
               }
            }

            var10002 = -2136450092 >>> "\u0000\u0000".length();
         }
      }
   }

   public ConfigPercentSlider(
      int var1,
      int var2,
      int var3,
      int var4,
      String var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      String var11,
      boolean var12,
      IntConsumer var13,
      int var14
   ) {
      int var17 = 23948 ^ 1446264277 ^ 11865 ^ 777637391;

      while (true) {
         long var68;
         int var10008 = (var68 = Ꮸ - (-8320624141614091912L >>> "\u0000\u0000".length())) == 0L ? 0 : (var68 < 0L ? -1 : 1);
         if (var10008 != 0) {
            if (var10008 == (4988 ^ -4989)) {
               super(var1, var2, var3, var4, var9, var10, 2943 ^ 2056129410);
               var17 = 23680 ^ 398548981 ^ var17;
               int var10000 = 13111 ^ 174724203;
               int var10001 = -1139432108 >>> "\u0000\u0000".length();
               byte[] var19 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()];
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(2727 ^ 2771);
               var19[10446 ^ 10438] = (byte)(220 >>> "\u0000\u0000".length());
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(18953 ^ 19006);
               var19[8430 ^ 8423] = (byte)(196 >>> "\u0000\u0000".length());
               var19[10443 ^ 10444] = (byte)(10955 ^ 11007);
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(8740 ^ 8721);
               var19[22875 ^ 22875] = (byte)(13197 ^ 13244);
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                  >>> "\u0000\u0000".length()] = (byte)(4762 ^ 4781);
               var19["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(23155 ^ 23106);
               var19[23089 ^ 23093] = (byte)(7106 ^ 7156);
               var19["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());

               while (true) {
                  long var69;
                  int var10003 = (var69 = Ꮸ - (20912L ^ 5792609420729889003L)) == 0L ? 0 : (var69 < 0L ? -1 : 1);
                  if (Ꮸ != (20912L ^ 5792609420729889003L)) {
                     if (var10003 == (7428 ^ -7429)) {
                        var17 = var10000 ^ var10001 ^ Integer.parseInt(new String(var19)) ^ var14;

                        while (true) {
                           long var70;
                           int var10002 = (var70 = Ꮸ - (27371L ^ -1893861673014646691L)) == 0L ? 0 : (var70 < 0L ? -1 : 1);
                           if (Ꮸ != (27371L ^ -1893861673014646691L)) {
                              if (var10002 == (1218 ^ -1219)) {
                                 while (true) {
                                    long var71;
                                    var10002 = (var71 = Ꮸ - (22512L ^ -1884936846467010856L)) == 0L ? 0 : (var71 < 0L ? -1 : 1);
                                    if (Ꮸ != (22512L ^ -1884936846467010856L)) {
                                       if (var10002 == (8742 ^ -8743)) {
                                          this.mHp3gcUpY7 = 3681 ^ 1082387563 ^ ln0h8ET3OM;
                                          var17 = 5924 ^ 1713500943 ^ var17;
                                          var17 = -1506493352 >>> "\u0000\u0000".length() ^ var17;
                                          long var46 = Ꮸ;

                                          while (true) {
                                             long var60;
                                             switch ((int)var46) {
                                                case -1463806088:
                                                   var60 = 23210L ^ -567193380501958322L;
                                                   break;
                                                case 355154047:
                                                   var60 = 13840L ^ -7396265318919316959L;
                                                   break;
                                                case 1663291152:
                                                default:
                                                   this.label = var5;
                                                   var17 = 30985 ^ 1150929936 ^ var17;
                                                   long var62 = Ꮸ;

                                                   while (true) {
                                                      long var65;
                                                      switch ((int)var62) {
                                                         case -371768787:
                                                            var65 = 10355L ^ -4391144633139963527L;
                                                            break;
                                                         case 1030274062:
                                                            var65 = 32053L ^ -4612957970078417116L;
                                                            break;
                                                         case 1592185145:
                                                            var65 = 29575L ^ -7465439607125882923L;
                                                            break;
                                                         case 1663291152:
                                                         default:
                                                            while (true) {
                                                               long var72;
                                                               var10002 = (var72 = Ꮸ - (12437L ^ 1338493875392252125L)) == 0L ? 0 : (var72 < 0L ? -1 : 1);
                                                               if (Ꮸ != (12437L ^ 1338493875392252125L)) {
                                                                  if (var10002 == (18764 ^ -18765)) {
                                                                     this.min = Math.min(var6, var7);
                                                                     var17 = -196192712 >>> "\u0000\u0000".length() ^ var17;
                                                                     long var63 = Ꮸ;

                                                                     while (true) {
                                                                        long var64;
                                                                        switch ((int)var63) {
                                                                           case 1435594668:
                                                                              var64 = -9062218857216403864L >>> "\u0000\u0000".length();
                                                                              break;
                                                                           case 1475470008:
                                                                              var64 = 17565L ^ 7672912213481381960L;
                                                                              break;
                                                                           case 1663291152:
                                                                           default:
                                                                              while (true) {
                                                                                 long var73;
                                                                                 var10002 = (var73 = Ꮸ - (10268L ^ -3854433805802799617L)) == 0L
                                                                                    ? 0
                                                                                    : (var73 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (10268L ^ -3854433805802799617L)) {
                                                                                    if (var10002 == (8531 ^ 8530)) {
                                                                                       label320: {
                                                                                          this.max = Math.max(var6, var7);
                                                                                          var17 = 25822 ^ 1249837914 ^ var17;
                                                                                          if (var11 == null) {
                                                                                             var17 = 183 ^ 248400987 ^ var17;
                                                                                             var19 = new byte["".length() >>> "\u0000\u0000".length()];
                                                                                             var11 = new String(var19);

                                                                                             label222:
                                                                                             while (true) {
                                                                                                long var74;
                                                                                                var10001 = (var74 = Ꮸ - (30357L ^ 4846147491430346277L)) == 0L
                                                                                                   ? 0
                                                                                                   : (var74 < 0L ? -1 : 1);
                                                                                                if (Ꮸ != (30357L ^ 4846147491430346277L)) {
                                                                                                   if (var10001 == (2023 ^ -2024)) {
                                                                                                      switch (ewghpsnuxtikprom.intfxjihstfbuyra(var17)) {
                                                                                                         case 44285870:
                                                                                                         default:
                                                                                                            break label222;
                                                                                                         case 144887311:
                                                                                                            var17 ^= -427456344 >>> "\u0000\u0000".length();
                                                                                                            break label320;
                                                                                                         case 730893867:
                                                                                                            break;
                                                                                                         case 744575822:
                                                                                                            break label320;
                                                                                                      }
                                                                                                   } else {
                                                                                                      var10001 = 32554 ^ -2140644526;
                                                                                                   }
                                                                                                }
                                                                                             }
                                                                                          } else {
                                                                                             label232:
                                                                                             while (true) {
                                                                                                long var37 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var38;
                                                                                                   switch ((int)var37) {
                                                                                                      case -332395202:
                                                                                                         var38 = 10831L ^ -7036579370653475081L;
                                                                                                         break;
                                                                                                      case 411177923:
                                                                                                         var38 = 11629L ^ 3043688780860414273L;
                                                                                                         break;
                                                                                                      case 724682924:
                                                                                                         var38 = 15027L ^ 8406161502680990368L;
                                                                                                         break;
                                                                                                      case 1663291152:
                                                                                                      default:
                                                                                                         switch (ewghpsnuxtikprom.intfxjihstfbuyra(var17)) {
                                                                                                            case 111861319:
                                                                                                               var17 ^= 13056 ^ 290666795;
                                                                                                            case 994133533:
                                                                                                               var17 = 1582 ^ 641475267 ^ var17;
                                                                                                               break label320;
                                                                                                            case 1130804799:
                                                                                                               continue label232;
                                                                                                            case 1869634846:
                                                                                                            default:
                                                                                                               break label232;
                                                                                                         }
                                                                                                   }

                                                                                                   var37 = var38 / (9194L ^ 5584056395673991727L);
                                                                                                }
                                                                                             }
                                                                                          }

                                                                                          while (true) {
                                                                                             long var75;
                                                                                             var10000 = (var75 = Ꮸ - (28990L ^ 8733348813696725496L)) == 0L
                                                                                                ? 0
                                                                                                : (var75 < 0L ? -1 : 1);
                                                                                             if (Ꮸ != (28990L ^ 8733348813696725496L)) {
                                                                                                if (var10000 == (8252 ^ -8253)) {
                                                                                                   RuntimeException var36 = new RuntimeException;
                                                                                                   long var58 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      var58 = switch ((int)var58) {
                                                                                                            case -2145514697 -> 9645L ^ 5934049285266558982L;
                                                                                                            case -1118827908 -> -649671938112752528L
                                                                                                               >>> "\u0000\u0000".length();
                                                                                                            default -> {
                                                                                                               var36./* $VF: Unable to resugar constructor */<init>();
                                                                                                               throw var36;
                                                                                                            }
                                                                                                         }
                                                                                                         / (25168L ^ 7392049076989757351L);
                                                                                                   }
                                                                                                }

                                                                                                var10000 = 789772696 >>> "\u0000\u0000".length();
                                                                                             }
                                                                                          }
                                                                                       }

                                                                                       while (true) {
                                                                                          long var76;
                                                                                          var10002 = (var76 = Ꮸ - (4187L ^ -8360329087787933709L)) == 0L
                                                                                             ? 0
                                                                                             : (var76 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (4187L ^ -8360329087787933709L)) {
                                                                                             if (var10002 == (2237 ^ 2236)) {
                                                                                                this.valueSuffix = var11;
                                                                                                var17 = 13907 ^ 1145239755 ^ var17;
                                                                                                long var53 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var57;
                                                                                                   switch ((int)var53) {
                                                                                                      case -2088064472:
                                                                                                         var57 = -9128262866093949720L
                                                                                                            >>> "\u0000\u0000".length();
                                                                                                         break;
                                                                                                      case 111000806:
                                                                                                         var57 = 17786L ^ 7778128835734119526L;
                                                                                                         break;
                                                                                                      case 1341306211:
                                                                                                         var57 = 10748L ^ 3870641569261835345L;
                                                                                                         break;
                                                                                                      case 1663291152:
                                                                                                      default:
                                                                                                         this.showGrid = var12;
                                                                                                         var17 = 29612 ^ 650140149 ^ var17;
                                                                                                         long var54 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var54) {
                                                                                                               case 1474991148:
                                                                                                                  var54 = (4368L ^ -1316024826522190515L)
                                                                                                                     / (7682L ^ 7231318441527300738L);
                                                                                                                  break;
                                                                                                               case 1663291152:
                                                                                                               default:
                                                                                                                  this.onChange = var13;
                                                                                                                  var17 = 8663 ^ 1587497779 ^ var17;

                                                                                                                  while (true) {
                                                                                                                     long var77;
                                                                                                                     int var10004 = (
                                                                                                                              var77 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    11270L
                                                                                                                                       ^ -347268877536105372L
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var77 < 0L ? -1 : 1);
                                                                                                                     if (Ꮸ != (11270L ^ -347268877536105372L)) {
                                                                                                                        if (var10004 == (345 ^ -346)) {
                                                                                                                           var10001 = this.clamp(
                                                                                                                              var8, 18258 ^ 1571964767
                                                                                                                           );
                                                                                                                           long var55 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var55) {
                                                                                                                                 case -641852552:
                                                                                                                                    var55 = (
                                                                                                                                          7069456163408718796L
                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                .length()
                                                                                                                                       )
                                                                                                                                       / (
                                                                                                                                          1179L
                                                                                                                                             ^ -6783677338486885609L
                                                                                                                                       );
                                                                                                                                    break;
                                                                                                                                 case 1663291152:
                                                                                                                                 default:
                                                                                                                                    this.value = var10001;
                                                                                                                                    var17 = 8525
                                                                                                                                       ^ 272368224
                                                                                                                                       ^ var17;
                                                                                                                                    var10001 = 15919
                                                                                                                                       ^ 1856008814;
                                                                                                                                    long var56 = Ꮸ;

                                                                                                                                    while (true) {
                                                                                                                                       switch ((int)var56) {
                                                                                                                                          case -634025161:
                                                                                                                                             var56 = (
                                                                                                                                                   31468L
                                                                                                                                                      ^ 6657555624983187592L
                                                                                                                                                )
                                                                                                                                                / (
                                                                                                                                                   9810L
                                                                                                                                                      ^ -1594899422198746416L
                                                                                                                                                );
                                                                                                                                             break;
                                                                                                                                          case 1663291152:
                                                                                                                                          default:
                                                                                                                                             this.updateMessage(
                                                                                                                                                var10001
                                                                                                                                             );
                                                                                                                                             var17 = 23882
                                                                                                                                                ^ 1993920480
                                                                                                                                                ^ var17;
                                                                                                                                             return;
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }

                                                                                                                        var10004 = 10574 ^ 123682144;
                                                                                                                     }
                                                                                                                  }
                                                                                                            }
                                                                                                         }
                                                                                                   }

                                                                                                   var53 = var57 / (9698L ^ -6497859933433795519L);
                                                                                                }
                                                                                             }

                                                                                             var10002 = 8064 ^ -41060668;
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10002 = 2986 ^ 35805575;
                                                                                 }
                                                                              }
                                                                        }

                                                                        var63 = var64 / (28051L ^ 469869229534814379L);
                                                                     }
                                                                  }

                                                                  var10002 = 23166 ^ -356565136;
                                                               }
                                                            }
                                                      }

                                                      var62 = var65 / (8021L ^ 4310458923764307386L);
                                                   }
                                             }

                                             var46 = var60 / (8751L ^ -5202623667939739537L);
                                          }
                                       }

                                       var10002 = 14422 ^ -1102868008;
                                    }
                                 }
                              }

                              var10002 = 487793468 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     var10003 = 788292432 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10008 = 18898 ^ -1242670966;
         }
      }
   }

   private void updateMessage(int var1) {
      int var4 = 582869616 >>> "\u0000\u0000".length() ^ -2069429804 >>> "\u0000\u0000".length() ^ 5984 ^ 1873101322 ^ var1;
      var4 = 26961 ^ 1150120905 ^ var4;

      while (true) {
         long var17;
         int var10001 = (var17 = Ꮸ - (22894L ^ 595692448596139814L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
         if (Ꮸ != (22894L ^ 595692448596139814L)) {
            if (var10001 == (10144 ^ -10145)) {
               String var2 = this.valueSuffix;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -208533182:
                        var10002 = 14982L ^ 7362966637702235615L;
                        break;
                     case 1179250528:
                        var10002 = 13961L ^ -1824797296263651271L;
                        break;
                     case 1663291152:
                     default:
                        var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -1432662101:
                                 var10002 = 31429L ^ 485272469439749673L;
                                 break;
                              case -88231766:
                                 var10002 = 29208L ^ -9051209445400535125L;
                                 break;
                              case 952181057:
                                 var10002 = 1476L ^ 5608549334492376895L;
                                 break;
                              case 1663291152:
                              default:
                                 String var8 = ConfigI18n.ui(this.label);
                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case 583347964:
                                          var10003 = (28725L ^ -4068774484121947194L) / (29456L ^ -3610838190174656482L);
                                          break;
                                       case 1663291152:
                                       default:
                                          long var10004 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10004) {
                                                case 1663291152:
                                                default:
                                                   String var9 = var8 + " " + this.value + var2;
                                                   var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1512064612:
                                                            var10002 = 11656L ^ -5850556842872916899L;
                                                            break;
                                                         case -1012812054:
                                                            var10002 = 29029L ^ -2877592774554137936L;
                                                            break;
                                                         case -968770915:
                                                            var10002 = 25959L ^ -6913361817314449487L;
                                                            break;
                                                         case 1663291152:
                                                         default:
                                                            while (true) {
                                                               long var18;
                                                               int var13 = (var18 = Ꮸ - (26598L ^ -364930930155567600L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                                                               if (Ꮸ != (26598L ^ -364930930155567600L)) {
                                                                  if (var13 == (2568 ^ -2569)) {
                                                                     this.method_25355(class_2561.method_43470(var9));
                                                                     var4 = 11878 ^ 1626704865 ^ var4;
                                                                     return;
                                                                  }

                                                                  int var14 = 8087 ^ 1306850769;
                                                               }
                                                            }
                                                      }

                                                      var10002 /= 23830L ^ -962024084058936560L;
                                                   }
                                                case 1765573635:
                                                   var10004 = (20035L ^ -8064684026139375033L) / (22799L ^ -693012747133093517L);
                                             }
                                          }
                                    }
                                 }
                           }

                           var10002 /= 30045L ^ -1091154164046410353L;
                        }
                     case 1699147941:
                        var10002 = 8006L ^ -6086660457805494609L;
                  }

                  var10002 /= 2117L ^ -2874113640812529947L;
               }
            }

            var10001 = 12708 ^ -1101427824;
         }
      }
   }

   public ConfigPercentSlider(
      int var1, int var2, int var3, int var4, String var5, int var6, int var7, int var8, int var9, int var10, String var11, IntConsumer var12, int var13
   ) {
      int var16 = 28973 ^ 1773031469 ^ 10496 ^ 1090511202;
      int var10012 = 10013 ^ 10013;
      int var10014 = 17474 ^ 264457398;
      long var10015 = Ꮸ;

      while (true) {
         switch ((int)var10015) {
            case -1109940268:
               var10015 = 10088L ^ 6779704612336778544L;
               break;
            case 41844968:
               var10015 = 32101L ^ 8794969521733761808L;
               break;
            case 1663291152:
            default:
               this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, (boolean)var10012, var12, var10014);
               var16 = 32684 ^ 1244540536 ^ var16;
               int var10000 = 22525 ^ 1309966869;
               int var10001 = 25455 ^ 744867549;
               byte[] var18 = new byte[23242 ^ 23232];
               var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(22099 ^ -22088);
               var18[19558 ^ 19552] = (byte)(17304 ^ 17312);
               var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
               var18["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                     .length()
                  >>> "\u0000\u0000".length()] = (byte)(22275 ^ 22324);
               var18[31439 ^ 31430] = (byte)(7688 ^ 7737);
               var18[8350 ^ 8349] = (byte)(220 >>> "\u0000\u0000".length());
               var18["".length() >>> "\u0000\u0000".length()] = (byte)(23483 ^ 23434);
               var18[5932 ^ 5933] = (byte)(24497 ^ 24448);
               var18[22687 ^ 22685] = (byte)(212 >>> "\u0000\u0000".length());
               var18[7382 ^ 7379] = (byte)(23705 ^ 23726);
               var18[8579 ^ 8583] = (byte)(9836 ^ 9818);
               String var10002 = new String(var18);
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1038150049:
                        var10003 = (22557L ^ -5670714247215596370L) / (1079L ^ 7590623478421918898L);
                        break;
                     case 1663291152:
                     default:
                        var16 = var10000 ^ var10001 ^ Integer.parseInt(var10002) ^ var13;

                        while (true) {
                           long var33;
                           int var26 = (var33 = Ꮸ - (-7974473086659904684L >>> "\u0000\u0000".length())) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                           if (var26 != 0) {
                              if (var26 == (16913 ^ -16914)) {
                                 while (true) {
                                    long var34;
                                    int var28 = (var34 = Ꮸ - (21467L ^ 4946678749169001195L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                    if (Ꮸ != (21467L ^ 4946678749169001195L)) {
                                       if (var28 == (2555 ^ -2556)) {
                                          this.mHp3gcUpY7 = 19238 ^ 1082370348 ^ ln0h8ET3OM;

                                          while (true) {
                                             long var35;
                                             var10001 = (var35 = Ꮸ - (10410L ^ -7540548379086286947L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                             if (Ꮸ != (10410L ^ -7540548379086286947L)) {
                                                if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var16)) {
                                                      case 13047455:
                                                         var16 ^= 56133996 >>> "\u0000\u0000".length();
                                                      case 1506271640:
                                                         var16 = 10630 ^ 116426046 ^ var16;
                                                         return;
                                                      case 737582067:
                                                         break;
                                                      case 1468416055:
                                                      default:
                                                         long var22 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var22) {
                                                               case -1349817737:
                                                                  var22 = (19768L ^ 5793570436815717516L) / (25336L ^ 2953864834563707402L);
                                                                  break;
                                                               case 1663291152:
                                                               default:
                                                                  IOException var23 = new IOException;

                                                                  while (true) {
                                                                     long var36;
                                                                     int var30 = (var36 = Ꮸ - (25677L ^ -1289939059156183259L)) == 0L
                                                                        ? 0
                                                                        : (var36 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (25677L ^ -1289939059156183259L)) {
                                                                        if (var30 == (14538 ^ -14539)) {
                                                                           var23./* $VF: Unable to resugar constructor */<init>();
                                                                           throw var23;
                                                                        }

                                                                        int var31 = 14411 ^ -451418988;
                                                                     }
                                                                  }
                                                            }
                                                         }
                                                   }
                                                } else {
                                                   var10001 = 17619 ^ 147726503;
                                                }
                                             }
                                          }
                                       }

                                       int var29 = -2144160740 >>> "\u0000\u0000".length();
                                    }
                                 }
                              }

                              int var27 = 22981 ^ -1070102902;
                           }
                        }
                  }
               }
         }

         var10015 /= 29342L ^ -3340872191929994295L;
      }
   }

   public ConfigPercentSlider(
      int var1, int var2, int var3, int var4, String var5, int var6, int var7, int var8, int var9, int var10, IntConsumer var11, int var12
   ) {
      int var15 = 9359 ^ 704525483 ^ 1581658248 >>> "\u0000\u0000".length();
      byte[] var17 = new byte["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
      var17["".length() >>> "\u0000\u0000".length()] = (byte)(160 >>> "\u0000\u0000".length());
      var17[7402 ^ 7402] = (byte)(27970 ^ 28007);

      while (true) {
         long var33;
         int var10014 = (var33 = Ꮸ - (24303L ^ -5330051906057365841L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
         if (Ꮸ != (24303L ^ -5330051906057365841L)) {
            if (var10014 == (24595 ^ 24594)) {
               this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, new String(var17), var11, 14425 ^ 1141781810);
               int var10001 = 13098 ^ 1586076935;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case 527704540:
                        var10002 = 23476L ^ -1034008607052975565L;
                        break;
                     case 1663291152:
                     default:
                        var15 = dmohzpntibdcmaxl(var15, var10001);
                        int var10000 = 23288 ^ 2147233543;
                        var10001 = 25100 ^ 183259169;
                        var17 = new byte[20744 ^ 20738];
                        var17[17407 ^ 17399] = (byte)(424 >>> "\u0000\u0000".length());
                        var17["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(26443 ^ 26492);
                        var17[1749 ^ 1747] = (byte)(18357 ^ 18317);
                        var17[13354 ^ 13353] = (byte)(220 >>> "\u0000\u0000".length());
                        var17["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(220 >>> "\u0000\u0000".length());
                        var17["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(31341 ^ 31323);
                        var17["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(569 ^ 520);
                        var17[14589 ^ 14591] = (byte)(212 >>> "\u0000\u0000".length());
                        var17["".length() >>> "\u0000\u0000".length()] = (byte)(8013 ^ 8060);
                        var17["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
                        var17[6990 ^ 6983] = (byte)(28355 ^ 28402);

                        while (true) {
                           long var34;
                           int var10003 = (var34 = Ꮸ - (19837L ^ -3909995910233325411L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                           if (Ꮸ != (19837L ^ -3909995910233325411L)) {
                              if (var10003 == (11433 ^ 11432)) {
                                 var15 = var10000 ^ var10001 ^ Integer.parseInt(new String(var17)) ^ var12;
                                 var10001 = 27665 ^ 1082363419;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1264592561:
                                          var10002 = 17871L ^ 1513864983145641126L;
                                          break;
                                       case 657993379:
                                          var10002 = 17340L ^ -1171556337650975944L;
                                          break;
                                       case 1663291152:
                                       default:
                                          var10001 ^= ln0h8ET3OM;

                                          while (true) {
                                             long var35;
                                             int var28 = (var35 = Ꮸ - (-5556227267398180276L >>> "\u0000\u0000".length())) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                             if (var28 != 0) {
                                                if (var28 == (26807 ^ -26808)) {
                                                   this.mHp3gcUpY7 = var10001;
                                                   var15 = 12208 ^ 1817803110 ^ var15;
                                                   var15 = 1492637824 >>> "\u0000\u0000".length() ^ var15;
                                                   return;
                                                }

                                                int var29 = 24420 ^ -1266300895;
                                             }
                                          }
                                    }

                                    var10002 /= 14397L ^ 4283622256002394826L;
                                 }
                              }

                              var10003 = 24409 ^ -143287543;
                           }
                        }
                     case 1675335652:
                        var10002 = 748L ^ -6142403373351034692L;
                  }

                  var10002 /= 17399L ^ 8670497722434430430L;
               }
            }

            var10014 = 6421 ^ -588644818;
         }
      }
   }

   private void setValue(int var1, int var2) {
      int var5 = 18870 ^ 666849938 ^ 13843 ^ 1416135614 ^ 24736 ^ 1873098186 ^ var2;
      var5 = 1893 ^ 1464736644 ^ var5;

      while (true) {
         long var29;
         int var10003 = (var29 = Ꮸ - (6695L ^ -3789991217379681865L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
         if (Ꮸ != (6695L ^ -3789991217379681865L)) {
            if (var10003 == (26995 ^ 26994)) {
               int var3 = this.clamp(var1, 13189 ^ 1571959688);
               var5 = 17553 ^ 406833420 ^ var5;
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -1121505657:
                        var10001 = 10992L ^ -5092175968848206653L;
                        break;
                     case 484014969:
                        var10001 = 23896L ^ -2447679182369880134L;
                        break;
                     case 1663291152:
                     default:
                        if (this.value == var3) {
                           var5 = -498178672 >>> "\u0000\u0000".length() ^ var5;
                           return;
                        }

                        while (true) {
                           long var30;
                           int var17 = (var30 = Ꮸ - (-1681771333769346184L >>> "\u0000\u0000".length())) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                           if (var17 != 0) {
                              if (var17 == (9063 ^ -9064)) {
                                 switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                    case 55745741:
                                       var5 ^= 17470 ^ 594668352;
                                    case 343105325:
                                       while (true) {
                                          long var31;
                                          int var23 = (var31 = Ꮸ - (15255L ^ -2150021802545242626L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                                          if (Ꮸ != (15255L ^ -2150021802545242626L)) {
                                             if (var23 == (7654 ^ -7655)) {
                                                this.value = var3;
                                                var5 = 21592 ^ 1206602283 ^ var5;
                                                int var19 = 14984 ^ 1856009929;
                                                long var25 = Ꮸ;

                                                while (true) {
                                                   switch ((int)var25) {
                                                      case -1275278047:
                                                         var25 = (18686L ^ -3954473446865743623L) / (18510L ^ -6251102106228580310L);
                                                         break;
                                                      case 1663291152:
                                                      default:
                                                         this.updateMessage(var19);
                                                         var5 = 16300 ^ 779830291 ^ var5;
                                                         long var15 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var15) {
                                                               case -652994938:
                                                                  var15 = 7138637960514446340L >>> "\u0000\u0000".length();
                                                                  break;
                                                               case 424771490:
                                                                  var15 = 27578L ^ 4956143944047477453L;
                                                                  break;
                                                               case 1663291152:
                                                               default:
                                                                  SliderTickSound.play();
                                                                  var5 = 24415 ^ 1555599572 ^ var5;

                                                                  while (true) {
                                                                     long var32;
                                                                     int var20 = (var32 = Ꮸ - (-1741517574069580156L >>> "\u0000\u0000".length())) == 0L
                                                                        ? 0
                                                                        : (var32 < 0L ? -1 : 1);
                                                                     if (var20 != 0) {
                                                                        if (var20 == (32740 ^ -32741)) {
                                                                           while (true) {
                                                                              long var33;
                                                                              var23 = (var33 = Ꮸ - (29403L ^ 2638600678493256336L)) == 0L
                                                                                 ? 0
                                                                                 : (var33 < 0L ? -1 : 1);
                                                                              if (Ꮸ != (29403L ^ 2638600678493256336L)) {
                                                                                 if (var23 == (18523 ^ -18524)) {
                                                                                    this.onChange.accept(var3);
                                                                                    var5 = 504 ^ 1911086401 ^ var5;
                                                                                    return;
                                                                                 }

                                                                                 var23 = 5649 ^ -810748050;
                                                                              }
                                                                           }
                                                                        }

                                                                        int var21 = -2093977752 >>> "\u0000\u0000".length();
                                                                     }
                                                                  }
                                                            }

                                                            var15 /= 17745L ^ -4111326546004525156L;
                                                         }
                                                   }
                                                }
                                             }

                                             var23 = 19780 ^ -773327378;
                                          }
                                       }
                                    case 967981663:
                                       break;
                                    case 1928346951:
                                    default:
                                       while (true) {
                                          long var34;
                                          int var10000 = (var34 = Ꮸ - (12037L ^ 4278779142438756750L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                          if (Ꮸ != (12037L ^ 4278779142438756750L)) {
                                             if (var10000 == (19346 ^ -19347)) {
                                                RuntimeException var14 = new RuntimeException;
                                                long var10002 = Ꮸ;

                                                while (true) {
                                                   switch ((int)var10002) {
                                                      case -1224976553:
                                                         var10002 = (25688L ^ -9201787865686191621L) / (28175L ^ 2977246780648835457L);
                                                         break;
                                                      case 1663291152:
                                                      default:
                                                         var14./* $VF: Unable to resugar constructor */<init>();
                                                         throw var14;
                                                   }
                                                }
                                             }

                                             var10000 = 26591 ^ 185433168;
                                          }
                                       }
                                 }
                              } else {
                                 int var18 = 14552 ^ 21497408;
                              }
                           }
                        }
                  }

                  var10001 /= 6674L ^ 6302423834318023923L;
               }
            }

            var10003 = 3763 ^ 328244822;
         }
      }
   }

   private float progress() {
      int var3 = 19204 ^ 614821451 ^ 1460 ^ 1784874296 ^ 24432 ^ 1873087002;
      var3 = 26485 ^ 864997533 ^ var3;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1237009486:
               var10001 = 20484L ^ 6751277582424945107L;
               break;
            case 867693850:
               var10001 = 1013L ^ 7650883975247130143L;
               break;
            case 1506679511:
               var10001 = 23852L ^ -7775905664349895796L;
               break;
            case 1663291152:
            default:
               while (true) {
                  long var20;
                  int var10002 = (var20 = Ꮸ - (24761L ^ -8191640913099239145L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                  if (Ꮸ != (24761L ^ -8191640913099239145L)) {
                     if (var10002 == (5731 ^ 5730)) {
                        if (this.max == this.min) {
                           var3 = 24949 ^ 1839836237 ^ var3;
                           return 0.0F;
                        }

                        int var7 = 5557 ^ 2019068653;
                        long var13 = Ꮸ;

                        while (true) {
                           long var18;
                           switch ((int)var13) {
                              case -1959072653:
                                 var18 = 14349L ^ -8391675920114395598L;
                                 break;
                              case -670581812:
                                 var18 = 26851L ^ 7644544772767725450L;
                                 break;
                              case -200480260:
                                 var18 = 11215L ^ 5059124581138485887L;
                                 break;
                              case 1663291152:
                              default:
                                 var3 = dmohzpntibdcmaxl(var3, var7);

                                 while (true) {
                                    long var21;
                                    int var8 = (var21 = Ꮸ - (26482L ^ -3577114104002254729L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                                    if (Ꮸ != (26482L ^ -3577114104002254729L)) {
                                       if (var8 == (28945 ^ -28946)) {
                                          long var14 = Ꮸ;

                                          while (true) {
                                             long var17;
                                             switch ((int)var14) {
                                                case -1952407227:
                                                   var17 = 14137L ^ 3263303620328357825L;
                                                   break;
                                                case 373798996:
                                                   var17 = 612L ^ -7765588204070715492L;
                                                   break;
                                                case 1663291152:
                                                default:
                                                   float var10000 = this.value - this.min;
                                                   long var15 = Ꮸ;

                                                   while (true) {
                                                      long var16;
                                                      switch ((int)var15) {
                                                         case -1300682774:
                                                            var16 = 29658L ^ -275399945481423763L;
                                                            break;
                                                         case 1326343656:
                                                            var16 = 12688L ^ -2489214382966071486L;
                                                            break;
                                                         case 1663291152:
                                                         default:
                                                            int var10 = this.max;

                                                            while (true) {
                                                               long var22;
                                                               int var10003 = (var22 = Ꮸ - (20773L ^ -8436652560832035613L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                                               if (Ꮸ != (20773L ^ -8436652560832035613L)) {
                                                                  if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     return var10000 / (var10 - this.min);
                                                                  }

                                                                  var10003 = 6033 ^ 1089860453;
                                                               }
                                                            }
                                                      }

                                                      var15 = var16 / (18696L ^ -4559492865145956700L);
                                                   }
                                             }

                                             var14 = var17 / (31393L ^ -3446597957455878846L);
                                          }
                                       }

                                       int var9 = 1561158936 >>> "\u0000\u0000".length();
                                    }
                                 }
                           }

                           var13 = var18 / (845L ^ -5647134140454554595L);
                        }
                     }

                     var10002 = 25201 ^ 2109288642;
                  }
               }
         }

         var10001 /= 18962L ^ 4098192842864617330L;
      }
   }

   private int clamp(int var1, int var2) {
      int var5 = 1416 ^ 254738627 ^ 8879 ^ 129401563 ^ 24542 ^ 1873087156 ^ var2;
      var5 = 2018988480 >>> "\u0000\u0000".length() ^ var5;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2118331582:
               var10001 = 11517L ^ 2067499118834516082L;
               break;
            case -2072884186:
               var10001 = 23867L ^ 7632067231285393986L;
               break;
            case 1663291152:
            default:
               while (true) {
                  long var12;
                  int var10002 = (var12 = Ꮸ - (7898L ^ 7003907826302359509L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                  if (Ꮸ != (7898L ^ 7003907826302359509L)) {
                     if (var10002 == (6502 ^ -6503)) {
                        while (true) {
                           long var13;
                           int var10003 = (var13 = Ꮸ - (31968L ^ -8209605980555484791L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                           if (Ꮸ != (31968L ^ -8209605980555484791L)) {
                              if (var10003 == (27087 ^ 27086)) {
                                 while (true) {
                                    long var14;
                                    var10002 = (var14 = Ꮸ - (7632L ^ -7821196326337554601L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                    if (Ꮸ != (7632L ^ -7821196326337554601L)) {
                                       if (var10002 == (27565 ^ 27564)) {
                                          return Math.max(this.min, Math.min(this.max, var1));
                                       }

                                       var10002 = 17004 ^ 1963158095;
                                    }
                                 }
                              }

                              var10003 = 6340 ^ 1576490251;
                           }
                        }
                     }

                     var10002 = 16301 ^ -344873873;
                  }
               }
         }

         var10001 /= 14875L ^ -5852014103369665605L;
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1597833628:
               var10000 = 1462L ^ 1412031497318715273L;
               break;
            case 729214264:
               var10000 = 21788L ^ -4029857568586116234L;
               break;
            case 1663291152:
            default:
               byte[] var5 = znioeibremhlpwt();
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -496244305:
                        var10001 = 20460L ^ 2905435580771485580L;
                        break;
                     case 238724373:
                        var10001 = 24256L ^ -3331784046947116301L;
                        break;
                     case 1190744585:
                        var10001 = 5515L ^ -8430408926460288995L;
                        break;
                     case 1663291152:
                     default:
                        zzjnzqfalc = var5;

                        while (true) {
                           long var15;
                           int var6 = (var15 = Ꮸ - (5882246635537527784L >>> "\u0000\u0000".length())) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                           if (var6 != 0) {
                              if (var6 == (11016 ^ -11017)) {
                                 Random var8 = new Random;
                                 long var10002 = 3407140208985143064L >>> "\u0000\u0000".length();
                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case -1215722922:
                                          var10003 = 4323345172836471212L >>> "\u0000\u0000".length();
                                          break;
                                       case 113300691:
                                          var10003 = 5231L ^ 7723777645722953134L;
                                          break;
                                       case 1140645762:
                                          var10003 = 9015L ^ -5517246470418825982L;
                                          break;
                                       case 1663291152:
                                       default:
                                          var8./* $VF: Unable to resugar constructor */<init>(var10002);
                                          var10001 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10001) {
                                                case -1846835227:
                                                   var10001 = 20348L ^ 2533604569711603501L;
                                                   break;
                                                case 1663291152:
                                                default:
                                                   int var3 = var8.nextInt();

                                                   while (true) {
                                                      long var16;
                                                      int var11 = (var16 = Ꮸ - (24968L ^ 909054513056064453L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                                      if (Ꮸ != (24968L ^ 909054513056064453L)) {
                                                         if (var11 == (31890 ^ -31891)) {
                                                            ln0h8ET3OM = 298 ^ -1329778278 ^ var3;
                                                            return;
                                                         }

                                                         int var12 = 18955 ^ 541598575;
                                                      }
                                                   }
                                                case 1948465508:
                                                   var10001 = 22635L ^ 5815014923106019493L;
                                             }

                                             var10001 /= 25563L ^ -589282635145704997L;
                                          }
                                    }

                                    var10003 /= 13191L ^ -6674619248642146534L;
                                 }
                              }

                              int var7 = 27175 ^ 248101692;
                           }
                        }
                  }

                  var10001 /= 31890L ^ 5914727297199922894L;
               }
            case 2103651227:
               var10000 = 8296L ^ -3724934855728043734L;
         }

         var10000 /= 29872L ^ 8511031446057182594L;
      }
   }

   private static byte[] znioeibremhlpwt() {
      byte[] var10000 = new byte[472 >>> "\u0000\u0000".length()];
      var10000[24374 ^ 24374] = (byte)(176 >>> "\u0000\u0000".length());
      var10000[20707 ^ 20706] = (byte)(400 >>> "\u0000\u0000".length());
      var10000[2606 ^ 2604] = (byte)(176 >>> "\u0000\u0000".length());
      var10000[20524 ^ 20527] = (byte)(380 >>> "\u0000\u0000".length());
      var10000[17720 ^ 17724] = (byte)(14142 ^ 14098);
      var10000[256 ^ 261] = (byte)(21026 ^ 21057);
      var10000[4867 ^ 4869] = (byte)(7963 ^ 8027);
      var10000[27661 ^ 27658] = (byte)(5166 ^ 5131);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(184 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(7009 ^ 6937);
      var10000[30542 ^ 30532] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[24822 ^ 24829] = (byte)(424 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(5186 ^ 5191);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(496 >>> "\u0000\u0000".length());
      var10000[30347 ^ 30341] = (byte)(216 >>> "\u0000\u0000".length());
      var10000[23013 ^ 23018] = (byte)(32514 ^ 32553);
      var10000[10849 ^ 10865] = (byte)(17176 ^ 17272);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(188 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(492 >>> "\u0000\u0000".length());
      var10000[26747 ^ 26728] = (byte)(184 >>> "\u0000\u0000".length());
      var10000[26144 ^ 26164] = (byte)(23257 ^ 23258);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(32273 ^ 32278);
      var10000[9589 ^ 9571] = (byte)(2315 ^ 2330);
      var10000[30094 ^ 30105] = (byte)(3378 ^ 3390);
      var10000[25880 ^ 25856] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(504 >>> "\u0000\u0000".length());
      var10000[6134 ^ 6124] = (byte)(21451 ^ 21499);
      var10000[7561 ^ 7570] = (byte)(496 >>> "\u0000\u0000".length());
      var10000[7678 ^ 7650] = (byte)(25464 ^ 25412);
      var10000[9242 ^ 9223] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(172 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[696 ^ 664] = (byte)(19709 ^ 19649);
      var10000[30206 ^ 30175] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[26278 ^ 26244] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[13855 ^ 13884] = (byte)(240 >>> "\u0000\u0000".length());
      var10000[13121 ^ 13157] = (byte)(200 >>> "\u0000\u0000".length());
      var10000[8337 ^ 8372] = (byte)(480 >>> "\u0000\u0000".length());
      var10000[5378 ^ 5412] = (byte)(404 >>> "\u0000\u0000".length());
      var10000[156 >>> "\u0000\u0000".length()] = (byte)(132 >>> "\u0000\u0000".length());
      var10000[160 >>> "\u0000\u0000".length()] = (byte)(27576 ^ 27621);
      var10000[164 >>> "\u0000\u0000".length()] = (byte)(14757 ^ 14753);
      var10000[168 >>> "\u0000\u0000".length()] = (byte)(11284 ^ 11390);
      var10000[26923 ^ 26880] = (byte)(27312 ^ 27342);
      var10000[2708 ^ 2744] = (byte)(332 >>> "\u0000\u0000".length());
      var10000[2435 ^ 2478] = (byte)(13614 ^ 13654);
      var10000[4228 ^ 4266] = (byte)(392 >>> "\u0000\u0000".length());
      var10000[188 >>> "\u0000\u0000".length()] = (byte)(25649 ^ 25643);
      var10000[192 >>> "\u0000\u0000".length()] = (byte)(26033 ^ 26054);
      var10000[196 >>> "\u0000\u0000".length()] = (byte)(6144 ^ 6214);
      var10000[22436 ^ 22422] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[31009 ^ 30994] = (byte)(396 >>> "\u0000\u0000".length());
      var10000[208 >>> "\u0000\u0000".length()] = (byte)(11007 ^ 10993);
      var10000[3017 ^ 3068] = (byte)(232 >>> "\u0000\u0000".length());
      var10000[1812 ^ 1826] = (byte)(128 >>> "\u0000\u0000".length());
      var10000[7584 ^ 7575] = (byte)(11142 ^ 11222);
      var10000[17650 ^ 17610] = (byte)(132 >>> "\u0000\u0000".length());
      var10000[29504 ^ 29561] = (byte)(15678 ^ 15646);
      var10000[4526 ^ 4500] = (byte)(7885 ^ 7878);
      var10000[236 >>> "\u0000\u0000".length()] = (byte)(388 >>> "\u0000\u0000".length());
      var10000[9611 ^ 9655] = (byte)(172 >>> "\u0000\u0000".length());
      var10000[15369 ^ 15412] = (byte)(31627 ^ 31723);
      var10000[188 ^ 130] = (byte)(15858 ^ 15830);
      var10000[24136 ^ 24183] = (byte)(444 >>> "\u0000\u0000".length());
      var10000[5323 ^ 5259] = (byte)(440 >>> "\u0000\u0000".length());
      var10000[260 >>> "\u0000\u0000".length()] = (byte)(184 >>> "\u0000\u0000".length());
      var10000[28886 ^ 28820] = (byte)(22826 ^ 22861);
      var10000[6082 ^ 6017] = (byte)(340 >>> "\u0000\u0000".length());
      var10000[272 >>> "\u0000\u0000".length()] = (byte)(6285 ^ 6320);
      var10000[276 >>> "\u0000\u0000".length()] = (byte)(11235 ^ 11153);
      var10000[280 >>> "\u0000\u0000".length()] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[16844 ^ 16779] = (byte)(248 >>> "\u0000\u0000".length());
      var10000[288 >>> "\u0000\u0000".length()] = (byte)(236 >>> "\u0000\u0000".length());
      var10000[7813 ^ 7884] = (byte)(484 >>> "\u0000\u0000".length());
      var10000[10730 ^ 10656] = (byte)(404 >>> "\u0000\u0000".length());
      var10000[300 >>> "\u0000\u0000".length()] = (byte)(248 >>> "\u0000\u0000".length());
      var10000[15698 ^ 15646] = (byte)(18878 ^ 18863);
      var10000[308 >>> "\u0000\u0000".length()] = (byte)(444 >>> "\u0000\u0000".length());
      var10000[312 >>> "\u0000\u0000".length()] = (byte)(472 >>> "\u0000\u0000".length());
      var10000[316 >>> "\u0000\u0000".length()] = (byte)(20176 ^ 20203);
      var10000[320 >>> "\u0000\u0000".length()] = (byte)(140 >>> "\u0000\u0000".length());
      var10000[324 >>> "\u0000\u0000".length()] = (byte)(16228 ^ 16208);
      var10000[30035 ^ 29953] = (byte)(236 >>> "\u0000\u0000".length());
      var10000[5967 ^ 5916] = (byte)(5165 ^ 5203);
      var10000[336 >>> "\u0000\u0000".length()] = (byte)(27298 ^ 27351);
      var10000[3540 ^ 3457] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[344 >>> "\u0000\u0000".length()] = (byte)(348 >>> "\u0000\u0000".length());
      var10000[28304 ^ 28359] = (byte)(11546 ^ 11560);
      var10000[352 >>> "\u0000\u0000".length()] = (byte)(24439 ^ 24394);
      var10000[14882 ^ 14971] = (byte)(479 ^ 396);
      var10000[10422 ^ 10476] = (byte)(316 >>> "\u0000\u0000".length());
      var10000[11849 ^ 11794] = (byte)(12708 ^ 12725);
      var10000[368 >>> "\u0000\u0000".length()] = (byte)(29422 ^ 29378);
      var10000[32515 ^ 32606] = (byte)(228 >>> "\u0000\u0000".length());
      var10000[6408 ^ 6486] = (byte)(9241 ^ 9271);
      var10000[31438 ^ 31377] = (byte)(20262 ^ 20241);
      var10000[31978 ^ 31882] = (byte)(5959 ^ 5927);
      var10000[16274 ^ 16371] = (byte)(23178 ^ 23237);
      var10000[3290 ^ 3256] = (byte)(9106 ^ 9200);
      var10000[11677 ^ 11774] = (byte)(432 >>> "\u0000\u0000".length());
      var10000[400 >>> "\u0000\u0000".length()] = (byte)(18113 ^ 18112);
      var10000[12295 ^ 12386] = (byte)(132 >>> "\u0000\u0000".length());
      var10000[408 >>> "\u0000\u0000".length()] = (byte)(156 >>> "\u0000\u0000".length());
      var10000[412 >>> "\u0000\u0000".length()] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[29028 ^ 28940] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[5625 ^ 5520] = (byte)(32263 ^ 32327);
      var10000[9147 ^ 9169] = (byte)(388 >>> "\u0000\u0000".length());
      var10000[428 >>> "\u0000\u0000".length()] = (byte)(320 >>> "\u0000\u0000".length());
      var10000[432 >>> "\u0000\u0000".length()] = (byte)(18254 ^ 18212);
      var10000[436 >>> "\u0000\u0000".length()] = (byte)(336 >>> "\u0000\u0000".length());
      var10000[440 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[20529 ^ 20574] = (byte)(3469 ^ 3463);
      var10000[448 >>> "\u0000\u0000".length()] = (byte)(348 >>> "\u0000\u0000".length());
      var10000[452 >>> "\u0000\u0000".length()] = (byte)(30133 ^ 30093);
      var10000[2564 ^ 2678] = (byte)(14394 ^ 14419);
      var10000[4866 ^ 4977] = (byte)(26526 ^ 26504);
      var10000[25323 ^ 25247] = (byte)(432 >>> "\u0000\u0000".length());
      var10000[468 >>> "\u0000\u0000".length()] = (byte)(10652 ^ 10689);
      return var10000;
   }

   @Override
   protected void drawWidget(class_332 var1, int var2, int var3, float var4, int var5) {
      int var15 = 769557948 >>> "\u0000\u0000".length() ^ 1434059280 >>> "\u0000\u0000".length() ^ 27957 ^ 1873098847 ^ var5;
      var15 = 3747 ^ 1652196056 ^ var15;

      while (true) {
         long var55;
         int var10000 = (var55 = Ꮸ - (25078L ^ -7676976112886193272L)) == 0L ? 0 : (var55 < 0L ? -1 : 1);
         if (Ꮸ != (25078L ^ -7676976112886193272L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               ConfigSliderTemplate var6 = ConfigUi.SLIDER_TEMPLATE;

               while (true) {
                  long var56;
                  var10000 = (var56 = Ꮸ - (21163L ^ -2337582526898124496L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                  if (Ꮸ != (21163L ^ -2337582526898124496L)) {
                     if (var10000 == (15281 ^ -15282)) {
                        while (true) {
                           long var57;
                           int var10001 = (var57 = Ꮸ - (3581L ^ 2901080295052057345L)) == 0L ? 0 : (var57 < 0L ? -1 : 1);
                           if (Ꮸ != (3581L ^ 2901080295052057345L)) {
                              if (var10001 == (5985 ^ -5986)) {
                                 class_327 var7 = class_310.method_1551().field_1772;
                                 var15 = 622 ^ 1284164528 ^ var15;

                                 while (true) {
                                    long var58;
                                    var10001 = (var58 = Ꮸ - (647L ^ 2196747802959895510L)) == 0L ? 0 : (var58 < 0L ? -1 : 1);
                                    if (Ꮸ != (647L ^ 2196747802959895510L)) {
                                       if (var10001 == (28475 ^ -28476)) {
                                          int var8 = this.method_46426();

                                          while (true) {
                                             long var59;
                                             var10001 = (var59 = Ꮸ - (8684627314539474448L >>> "\u0000\u0000".length())) == 0L ? 0 : (var59 < 0L ? -1 : 1);
                                             if (var10001 != 0) {
                                                if (var10001 == (20038 ^ -20039)) {
                                                   int var9 = this.method_46427();
                                                   long var31 = Ꮸ;

                                                   while (true) {
                                                      long var41;
                                                      switch ((int)var31) {
                                                         case -1760365528:
                                                            var41 = 594L ^ 164736775115602076L;
                                                            break;
                                                         case -1081047025:
                                                            var41 = 10058L ^ -5411161269438433040L;
                                                            break;
                                                         case 1663291152:
                                                         default:
                                                            int var10 = this.method_25368();

                                                            while (true) {
                                                               long var60;
                                                               var10001 = (var60 = Ꮸ - (1040L ^ -1464939771150570237L)) == 0L ? 0 : (var60 < 0L ? -1 : 1);
                                                               if (Ꮸ != (1040L ^ -1464939771150570237L)) {
                                                                  if (var10001 == (7614 ^ -7615)) {
                                                                     int var11 = this.method_25364();
                                                                     long var34 = Ꮸ;

                                                                     while (true) {
                                                                        long var35;
                                                                        switch ((int)var34) {
                                                                           case -1032570002:
                                                                              var35 = 30311L ^ -1052291933910090071L;
                                                                              break;
                                                                           case 1351973035:
                                                                              var35 = 26813L ^ 67603025313026123L;
                                                                              break;
                                                                           case 1663291152:
                                                                           default:
                                                                              float var12 = this.progress();

                                                                              while (true) {
                                                                                 long var61;
                                                                                 var10001 = (var61 = Ꮸ - (1553L ^ 6542689140294918883L)) == 0L
                                                                                    ? 0
                                                                                    : (var61 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (1553L ^ 6542689140294918883L)) {
                                                                                    if (var10001 == (24845 ^ -24846)) {
                                                                                       int var13;
                                                                                       if (this.showGrid) {
                                                                                          var15 = 381509228 >>> "\u0000\u0000".length() ^ var15;
                                                                                          long var38 = Ꮸ;

                                                                                          label180:
                                                                                          while (true) {
                                                                                             long var39;
                                                                                             switch ((int)var38) {
                                                                                                case -491028546:
                                                                                                   var39 = 6917994203757007892L >>> "\u0000\u0000".length();
                                                                                                   break;
                                                                                                case 1549517420:
                                                                                                   var39 = 246L ^ -3014184053225364383L;
                                                                                                   break;
                                                                                                case 1663291152:
                                                                                                default:
                                                                                                   long var10002 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      switch ((int)var10002) {
                                                                                                         case 1663291152:
                                                                                                         default:
                                                                                                            var13 = this.max - this.min;

                                                                                                            while (true) {
                                                                                                               long var62;
                                                                                                               int var42 = (
                                                                                                                        var62 = Ꮸ
                                                                                                                           - (3894L ^ 5703428365990794708L)
                                                                                                                     )
                                                                                                                     == 0L
                                                                                                                  ? 0
                                                                                                                  : (var62 < 0L ? -1 : 1);
                                                                                                               if (Ꮸ != (3894L ^ 5703428365990794708L)) {
                                                                                                                  if (var42 == (3595 ^ -3596)) {
                                                                                                                     var15 = dmohzpntibdcmaxl(
                                                                                                                        var15, 28127 ^ 1675217428
                                                                                                                     );
                                                                                                                     break label180;
                                                                                                                  }

                                                                                                                  int var43 = 13631 ^ -2058835406;
                                                                                                               }
                                                                                                            }
                                                                                                         case 2143707946:
                                                                                                            var10002 = (32407L ^ 101486596220161684L)
                                                                                                               / (28497L ^ -3858759503216763770L);
                                                                                                      }
                                                                                                   }
                                                                                             }

                                                                                             var38 = var39 / (13653L ^ -1443674647062071446L);
                                                                                          }
                                                                                       } else {
                                                                                          var10001 = 19608 ^ 1965375080;
                                                                                          long var44 = Ꮸ;

                                                                                          label187:
                                                                                          while (true) {
                                                                                             switch ((int)var44) {
                                                                                                case 702373895:
                                                                                                   var44 = 16461L ^ 1853675549200425471L;
                                                                                                   break;
                                                                                                case 1663291152:
                                                                                                default:
                                                                                                   var15 = dmohzpntibdcmaxl(var15, var10001);
                                                                                                   var13 = 11283 ^ 11283;
                                                                                                   var15 = 17392 ^ 324256080 ^ var15;
                                                                                                   break label187;
                                                                                                case 2021677549:
                                                                                                   var44 = 14115L ^ -2902094424235098663L;
                                                                                             }

                                                                                             var44 /= 1705L ^ -3605602059594345867L;
                                                                                          }
                                                                                       }

                                                                                       var15 = 1610 ^ 944109118 ^ var15;
                                                                                       long var10010 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var10010) {
                                                                                             case -1001382352:
                                                                                                var10010 = 5357L ^ 4977775130261501979L;
                                                                                                break;
                                                                                             case -780556138:
                                                                                                var10010 = 409L ^ -3867422594963195474L;
                                                                                                break;
                                                                                             case -162549342:
                                                                                                var10010 = 22708L ^ -7692927996805043547L;
                                                                                                break;
                                                                                             case 1663291152:
                                                                                             default:
                                                                                                int var10009 = this.value;

                                                                                                while (true) {
                                                                                                   long var63;
                                                                                                   int var10011 = (var63 = Ꮸ - (11880L ^ -523250656176804245L))
                                                                                                         == 0L
                                                                                                      ? 0
                                                                                                      : (var63 < 0L ? -1 : 1);
                                                                                                   if (Ꮸ != (11880L ^ -523250656176804245L)) {
                                                                                                      if (var10011 == (16587 ^ -16588)) {
                                                                                                         String var47 = this.valueSuffix;

                                                                                                         while (true) {
                                                                                                            long var64;
                                                                                                            var10011 = (
                                                                                                                     var64 = Ꮸ
                                                                                                                        - (22845L ^ -5578199504021373898L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var64 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (22845L ^ -5578199504021373898L)) {
                                                                                                               if (var10011
                                                                                                                  == "\u0000\u0000\u0000\u0000".length()
                                                                                                                     >>> "\u0000\u0000".length()) {
                                                                                                                  String var46 = var10009 + var47;
                                                                                                                  int var48 = 28381 ^ 510336019;
                                                                                                                  long var53 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     long var54;
                                                                                                                     switch ((int)var53) {
                                                                                                                        case -1731445388:
                                                                                                                           var54 = 19936L
                                                                                                                              ^ 5559049556955578920L;
                                                                                                                           break;
                                                                                                                        case 1391735369:
                                                                                                                           var54 = 28724L
                                                                                                                              ^ -3649181535679080869L;
                                                                                                                           break;
                                                                                                                        case 1663291152:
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
                                                                                                                              var46,
                                                                                                                              var48
                                                                                                                           );
                                                                                                                           var15 = 12375 ^ 1898363478 ^ var15;
                                                                                                                           return;
                                                                                                                     }

                                                                                                                     var53 = var54
                                                                                                                        / (32091L ^ -7412071400739924625L);
                                                                                                                  }
                                                                                                               }

                                                                                                               var10011 = 22694 ^ -685382645;
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      var10011 = 28712 ^ 660022778;
                                                                                                   }
                                                                                                }
                                                                                          }

                                                                                          var10010 /= 12178L ^ -5550604336377565174L;
                                                                                       }
                                                                                    }

                                                                                    var10001 = 14317 ^ 2140189856;
                                                                                 }
                                                                              }
                                                                           case 1716795985:
                                                                              var35 = 29230L ^ 7775250364616101426L;
                                                                        }

                                                                        var34 = var35 / (31660L ^ -9143267325739649658L);
                                                                     }
                                                                  }

                                                                  var10001 = 11944 ^ 774276320;
                                                               }
                                                            }
                                                      }

                                                      var31 = var41 / (131L ^ -7205966688452432826L);
                                                   }
                                                }

                                                var10001 = -534962196 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       var10001 = 21481 ^ 946847780;
                                    }
                                 }
                              }

                              var10001 = 4654 ^ -1486546385;
                           }
                        }
                     }

                     var10000 = 28788 ^ -1019749978;
                  }
               }
            }

            var10000 = 15915 ^ -1970459781;
         }
      }
   }
}
