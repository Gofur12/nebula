package com.soundify.ui.widget.button;

import com.soundify.security.NetworkUtils;
import com.soundify.ui.widget.ConfigClippedWidget;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;

public final class ConfigToggleButton extends ConfigClippedWidget {
   public static final int HEIGHT = 16;
   protected static long Ꮸ;
   private static byte[] ylbgcvakek;
   private boolean enabled;
   private Runnable action;
   public static final int WIDTH = 30;
   private transient int oGynvzCqqv;
   private static int JVpG6dLMsE;

   private static byte[] msngiinrdaimhgq() {
      byte[] var10000 = new byte[484 ^ 501];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)(1373 ^ 1280);
      var10000[6676 ^ 6677] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[6755 ^ 6752] = (byte)(9662 ^ 9679);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[25715 ^ 25718] = (byte)(10278 ^ 10326);
      var10000[3554 ^ 3556] = (byte)(622 ^ 536);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(30668 ^ 30606);
      var10000[5429 ^ 5437] = (byte)(19942 ^ 19924);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(1645 ^ 1627);
      var10000[16725 ^ 16735] = (byte)(484 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(236 >>> "\u0000\u0000".length());
      var10000[25871 ^ 25859] = (byte)(1448 ^ 1420);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(444 >>> "\u0000\u0000".length());
      var10000[24251 ^ 24245] = (byte)(29303 ^ 29268);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(444 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(448 >>> "\u0000\u0000".length());
      return var10000;
   }

   public ConfigToggleButton() {
      int var3 = 19918 ^ 2008345636 ^ -1106163808 >>> "\u0000\u0000".length();

      while (true) {
         long var29;
         int var10005 = (var29 = Ꮸ - (23513L ^ 360426898458448299L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
         if (Ꮸ != (23513L ^ 360426898458448299L)) {
            if (var10005 == (15292 ^ -15293)) {
               while (true) {
                  long var30;
                  int var10009 = (var30 = Ꮸ - (9770L ^ 2772550197830317545L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                  if (Ꮸ != (9770L ^ 2772550197830317545L)) {
                     if (var10009 == (5213 ^ -5214)) {
                        super(
                           9024 ^ 9024,
                           "".length() >>> "\u0000\u0000".length(),
                           8866 ^ 8892,
                           1446 ^ 1462,
                           class_2561.method_43473(),
                           31982 ^ -2147451666,
                           24605 ^ 2147459042,
                           2417 ^ 1128684689
                        );

                        while (true) {
                           long var31;
                           int var10001 = (var31 = Ꮸ - (-53300031937353644L >>> "\u0000\u0000".length())) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                           if (var10001 != 0) {
                              if (var10001 == (16459 ^ -16460)) {
                                 switch (ewghpsnuxtikprom.intfxjihstfbuyra(var3)) {
                                    case 182356275:
                                       var3 = 1633 ^ 1448879668 ^ var3;
                                    case 48543463:
                                       int var13 = -1083348132 >>> "\u0000\u0000".length();
                                       var10001 = 17258 ^ 284430249;
                                       byte[] var5 = new byte[5561 ^ 5552];
                                       var5[4162 ^ 4164] = (byte)(13422 ^ -13405);
                                       var5[10753 ^ 10759] = (byte)(19095 ^ 19109);
                                       var5[361 ^ 362] = (byte)(212 >>> "\u0000\u0000".length());
                                       var5["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(17094 ^ 17140);
                                       var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(3337 ^ 3384);
                                       var5[24650 ^ 24648] = (byte)(216 >>> "\u0000\u0000".length());
                                       var5[31315 ^ 31315] = (byte)(224 >>> "\u0000\u0000".length());
                                       var5[21001 ^ 21005] = (byte)(200 >>> "\u0000\u0000".length());
                                       var5[17149 ^ 17144] = (byte)(16153 ^ 16172);
                                       var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());

                                       while (true) {
                                          long var32;
                                          int var10003 = (var32 = Ꮸ - (7925145371516148076L >>> "\u0000\u0000".length())) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                                          if (var10003 != 0) {
                                             if (var10003 == (5189 ^ -5190)) {
                                                var3 = var13 ^ var10001 ^ Integer.parseInt(new String(var5));

                                                while (true) {
                                                   long var33;
                                                   int var20 = (var33 = Ꮸ - (14395L ^ 1235052586238458171L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                                                   if (Ꮸ != (14395L ^ 1235052586238458171L)) {
                                                      if (var20 == (25630 ^ -25631)) {
                                                         var10001 = 2400 ^ 1449455077 ^ JVpG6dLMsE;
                                                         long var22 = Ꮸ;

                                                         while (true) {
                                                            long var23;
                                                            switch ((int)var22) {
                                                               case -1651943936:
                                                               default:
                                                                  this.oGynvzCqqv = var10001;
                                                                  var3 = 1641977932 >>> "\u0000\u0000".length() ^ var3;
                                                                  var3 = 10064 ^ 2109167603 ^ var3;
                                                                  long var17 = Ꮸ;

                                                                  while (true) {
                                                                     switch ((int)var17) {
                                                                        case -1651943936:
                                                                        default:
                                                                           Runnable var18 = () -> {
                                                                              int var3x = 29708 ^ 1449269295 ^ 22969 ^ 56869051 ^ 27068 ^ 1821647001;
                                                                              var3x = 26124 ^ 1863297913 ^ var3x;
                                                                           };
                                                                           long var24 = Ꮸ;

                                                                           while (true) {
                                                                              long var25;
                                                                              switch ((int)var24) {
                                                                                 case -1651943936:
                                                                                 default:
                                                                                    this.action = var18;
                                                                                    var3 = 27569 ^ 1373424721 ^ var3;
                                                                                    return;
                                                                                 case -429598597:
                                                                                    var25 = 7865100381567875332L >>> "\u0000\u0000".length();
                                                                                    break;
                                                                                 case 65609557:
                                                                                    var25 = 6240L ^ -7799647270093343662L;
                                                                              }

                                                                              var24 = var25 / (27619L ^ -6640939068317207233L);
                                                                           }
                                                                        case 1995234174:
                                                                           var17 = (5324L ^ -2290713271213993056L) / (26398L ^ -8800406157044316972L);
                                                                     }
                                                                  }
                                                               case -1108389347:
                                                                  var23 = 1029L ^ -6249864728627405783L;
                                                                  break;
                                                               case 90808127:
                                                                  var23 = 31119L ^ 1885366497099942590L;
                                                            }

                                                            var22 = var23 / (6006L ^ -6821500473733817048L);
                                                         }
                                                      }

                                                      var20 = 17349 ^ -1906060706;
                                                   }
                                                }
                                             }

                                             var10003 = 29033 ^ -2068486257;
                                          }
                                       }
                                    case 1139168880:
                                    default:
                                       while (true) {
                                          long var34;
                                          int var10000 = (var34 = Ꮸ - (5313L ^ -5179281817720455816L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                          if (Ꮸ != (5313L ^ -5179281817720455816L)) {
                                             if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                IllegalAccessException var12 = new IllegalAccessException;

                                                while (true) {
                                                   long var35;
                                                   int var10002 = (var35 = Ꮸ - (22584L ^ -7898269631349773228L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                                   if (Ꮸ != (22584L ^ -7898269631349773228L)) {
                                                      if (var10002 == (5813 ^ 5812)) {
                                                         var12./* $VF: Unable to resugar constructor */<init>();
                                                         throw var12;
                                                      }

                                                      var10002 = 29369 ^ -556739341;
                                                   }
                                                }
                                             }

                                             var10000 = 1625 ^ -921367996;
                                          }
                                       }
                                    case 1366788609:
                                 }
                              } else {
                                 var10001 = 9535 ^ -1343739280;
                              }
                           }
                        }
                     }

                     var10009 = 31699 ^ -1878551440;
                  }
               }
            }

            var10005 = 703818236 >>> "\u0000\u0000".length();
         }
      }
   }

   public void method_25348(class_11909 var1, boolean var2) {
      int var5 = -2009478896 >>> "\u0000\u0000".length() ^ 12257 ^ 1781608636 ^ -339560832 >>> "\u0000\u0000".length();
      var5 = 17701 ^ 2124151346 ^ var5;

      while (true) {
         long var18;
         int var10001 = (var18 = Ꮸ - (1211093967907641232L >>> "\u0000\u0000".length())) == 0L ? 0 : (var18 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == (32465 ^ -32466)) {
               if (this.field_22763) {
                  var5 = 17877 ^ 1731139272 ^ var5;

                  while (true) {
                     long var19;
                     var10001 = (var19 = Ꮸ - (20577L ^ -5419567105415623532L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                     if (Ꮸ != (20577L ^ -5419567105415623532L)) {
                        if (var10001 == (22070 ^ 22071)) {
                           long var16 = Ꮸ;

                           while (true) {
                              switch ((int)var16) {
                                 case -1651943936:
                                 default:
                                    this.action.run();
                                    var5 = 17180 ^ 993485039 ^ var5;
                                    return;
                                 case 545468347:
                                    var16 = (4844L ^ -9012282095462100709L) / (6010L ^ 6278035904749284141L);
                              }
                           }
                        }

                        var10001 = 18155 ^ -531457633;
                     }
                  }
               } else {
                  label91:
                  while (true) {
                     long var13 = Ꮸ;

                     while (true) {
                        switch ((int)var13) {
                           case -1651943936:
                           default:
                              switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                 case 132365109:
                                    var5 = 25199 ^ 1545081473 ^ var5;
                                    return;
                                 case 283556255:
                                    return;
                                 case 524512135:
                                    continue label91;
                                 case 1847631154:
                                 default:
                                    while (true) {
                                       long var20;
                                       int var10000 = (var20 = Ꮸ - (4558L ^ 6477598844786903068L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                       if (Ꮸ != (4558L ^ 6477598844786903068L)) {
                                          if (var10000 == (29901 ^ -29902)) {
                                             IllegalAccessException var11 = new IllegalAccessException;

                                             while (true) {
                                                long var21;
                                                int var10002 = (var21 = Ꮸ - (-1392932241062958560L >>> "\u0000\u0000".length())) == 0L
                                                   ? 0
                                                   : (var21 < 0L ? -1 : 1);
                                                if (var10002 != 0) {
                                                   if (var10002 == (18314 ^ -18315)) {
                                                      var11./* $VF: Unable to resugar constructor */<init>();
                                                      throw var11;
                                                   }

                                                   var10002 = 11479 ^ -1028983298;
                                                }
                                             }
                                          }

                                          var10000 = 10215 ^ -2046510901;
                                       }
                                    }
                              }
                           case 937753948:
                              var13 = (-1276671379698537864L >>> "\u0000\u0000".length()) / (3467L ^ -4754035552298689739L);
                        }
                     }
                  }
               }
            }

            var10001 = 29281 ^ 521829050;
         }
      }
   }

   public static String bmxvrrdycv(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1651943936:
            default:
               while (true) {
                  long var26;
                  int var21 = (var26 = Ꮸ - (245L ^ -4543653173288890042L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                  if (Ꮸ != (245L ^ -4543653173288890042L)) {
                     if (var21 == (29663 ^ 29662)) {
                        byte[] var2 = Integer.toString(var1).getBytes();

                        label98:
                        for (int var3 = "".length() >>> "\u0000\u0000".length(); var3 < var0.length; var3 += 23710 ^ 23711) {
                           byte var5 = var0[var3];
                           int var12 = var3 % var2.length;
                           byte var9 = var2[var12];
                           int var6 = var5 ^ var9;
                           var0[var3] = (byte)var6;
                           byte var7 = var0[var3];

                           while (true) {
                              long var27;
                              int var10000 = (var27 = Ꮸ - (30421L ^ 3255922729095096099L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                              if (Ꮸ != (30421L ^ 3255922729095096099L)) {
                                 if (var10000 == (30536 ^ -30537)) {
                                    byte[] var10 = ylbgcvakek;
                                    long var16 = Ꮸ;

                                    while (true) {
                                       long var17;
                                       switch ((int)var16) {
                                          case -1651943936:
                                          default:
                                             byte[] var14 = ylbgcvakek;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label98;
                                          case 754545679:
                                             var17 = 31369L ^ 3703568534122953609L;
                                             break;
                                          case 1865246914:
                                             var17 = 1114L ^ -4645286938098692639L;
                                             break;
                                          case 1944694023:
                                             var17 = 18438L ^ 6679152886243100242L;
                                       }

                                       var16 = var17 / (-4123524754675186324L >>> "\u0000\u0000".length());
                                    }
                                 }

                                 var10000 = 21330 ^ -630847851;
                              }
                           }
                        }

                        while (true) {
                           long var28;
                           int var18 = (var28 = Ꮸ - (5082734392607340516L >>> "\u0000\u0000".length())) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                           if (var18 != 0) {
                              if (var18 == (27327 ^ -27328)) {
                                 String var4 = new String;
                                 long var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1651943936:
                                       default:
                                          Charset var24 = StandardCharsets.UTF_16;

                                          while (true) {
                                             long var29;
                                             int var10003 = (var29 = Ꮸ - (6814L ^ -7745358063023854795L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                                             if (Ꮸ != (6814L ^ -7745358063023854795L)) {
                                                if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, var24);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                }

                                                var10003 = 11257 ^ -1854105805;
                                             }
                                          }
                                       case -569739566:
                                          var10002 = 16964L ^ -1823192043564504036L;
                                          break;
                                       case 586948191:
                                          var10002 = 6341L ^ -2558022630497597637L;
                                    }

                                    var10002 /= 25017L ^ -4292415419802318464L;
                                 }
                              }

                              var18 = 1239235040 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     int var22 = -621510516 >>> "\u0000\u0000".length();
                  }
               }
            case -993543059:
               var10001 = 17482L ^ -5200126534152996005L;
               break;
            case -943753811:
               var10001 = 21124L ^ 1465358011803080859L;
         }

         var10001 /= 24735L ^ 5978363561447716064L;
      }
   }

   static {
      while (true) {
         long var14;
         int var10000 = (var14 = Ꮸ - (2935L ^ 2237533387840959206L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
         if (Ꮸ != (2935L ^ 2237533387840959206L)) {
            if (var10000 == (6489 ^ -6490)) {
               while (true) {
                  long var15;
                  int var10001 = (var15 = Ꮸ - (1297L ^ -4429349456553659594L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                  if (Ꮸ != (1297L ^ -4429349456553659594L)) {
                     if (var10001 == (11285 ^ 11284)) {
                        ylbgcvakek = msngiinrdaimhgq();
                        long var5 = Ꮸ;

                        while (true) {
                           long var6;
                           switch ((int)var5) {
                              case -1651943936:
                              default:
                                 Random var7 = new Random;

                                 while (true) {
                                    long var16;
                                    int var10003 = (var16 = Ꮸ - (18194L ^ -8149418470912298030L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                    if (Ꮸ != (18194L ^ -8149418470912298030L)) {
                                       if (var10003 == (9072 ^ 9073)) {
                                          var7./* $VF: Unable to resugar constructor */<init>(23315L ^ 8616779332549166318L);

                                          while (true) {
                                             long var17;
                                             var10001 = (var17 = Ꮸ - (19269L ^ -6495647973760989632L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                                             if (Ꮸ != (19269L ^ -6495647973760989632L)) {
                                                if (var10001 == (9115 ^ 9114)) {
                                                   int var3 = var7.nextInt();
                                                   var10000 = 7675 ^ -1683155256 ^ var3;
                                                   long var12 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var12) {
                                                         case -1651943936:
                                                         default:
                                                            JVpG6dLMsE = var10000;
                                                            return;
                                                         case 471318593:
                                                            var12 = (13729L ^ -5608098501685389207L) / (13612L ^ -6456780824845702860L);
                                                      }
                                                   }
                                                }

                                                var10001 = 1013906204 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       var10003 = 26091 ^ 197809566;
                                    }
                                 }
                              case -1217265891:
                                 var6 = 9002L ^ -7865286863518346327L;
                                 break;
                              case 1878697087:
                                 var6 = -4995750442096854264L >>> "\u0000\u0000".length();
                           }

                           var5 = var6 / (19114L ^ 7143478746144104925L);
                        }
                     }

                     var10001 = 10269 ^ -1920350043;
                  }
               }
            }

            var10000 = 11366 ^ -140755040;
         }
      }
   }

   public void configure(int var1, int var2, boolean var3, class_2561 var4, int var5, int var6, Runnable var7, int var8) {
      int var11 = 17295 ^ 1355133712 ^ 9402 ^ 170408304 ^ -339560832 >>> "\u0000\u0000".length() ^ var8;
      var11 = 12535 ^ 1416292181 ^ var11;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1651943936:
            default:
               this.method_46421(var1);
               var11 = 11459 ^ 468075976 ^ var11;
               var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1651943936:
                     default:
                        this.method_46419(var2);
                        var11 = 1294958620 >>> "\u0000\u0000".length() ^ var11;

                        while (true) {
                           long var29;
                           int var22 = (var29 = Ꮸ - (5331L ^ -5073354644650619437L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                           if (Ꮸ != (5331L ^ -5073354644650619437L)) {
                              if (var22 == (8892 ^ 8893)) {
                                 this.method_25355(var4);
                                 var11 = -429463540 >>> "\u0000\u0000".length() ^ var11;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1813938049:
                                          var10002 = 27366L ^ -5741350718729365096L;
                                          break;
                                       case -1651943936:
                                       default:
                                          this.enabled = var3;
                                          var11 = 13654 ^ 486549166 ^ var11;

                                          while (true) {
                                             long var30;
                                             int var10004 = (var30 = Ꮸ - (8823L ^ -2871289592076210000L)) == 0L ? 0 : (var30 < 0L ? -1 : 1);
                                             if (Ꮸ != (8823L ^ -2871289592076210000L)) {
                                                if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   this.setClipBounds(var5, var6, 4682 ^ 248597667);
                                                   var11 = 25203 ^ 2141461690 ^ var11;

                                                   while (true) {
                                                      long var31;
                                                      int var26 = (var31 = Ꮸ - (16847L ^ -317903840630870632L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
                                                      if (Ꮸ != (16847L ^ -317903840630870632L)) {
                                                         if (var26 == (6863 ^ -6864)) {
                                                            this.action = var7;
                                                            var11 = 5804 ^ 585530749 ^ var11;
                                                            return;
                                                         }

                                                         int var27 = 31514 ^ 879673999;
                                                      }
                                                   }
                                                }

                                                var10004 = 30730 ^ 354512849;
                                             }
                                          }
                                       case 976484679:
                                          var10002 = 18853L ^ 7523100167154550537L;
                                          break;
                                       case 1808587975:
                                          var10002 = -6108983130804991644L >>> "\u0000\u0000".length();
                                    }

                                    var10002 /= 19875L ^ 5387599321459220397L;
                                 }
                              }

                              int var23 = 3648 ^ -1586208175;
                           }
                        }
                     case -591253605:
                        var10002 = 23177L ^ 5861840143297703458L;
                        break;
                     case -340439504:
                        var10002 = -8366170080924255232L >>> "\u0000\u0000".length();
                        break;
                     case 786212392:
                        var10002 = 12701L ^ -456231922262449995L;
                  }

                  var10002 /= 4676L ^ -4327706978279274079L;
               }
            case 277645398:
               var10002 = 17662L ^ -7744998562528361722L;
               break;
            case 1865239543:
               var10002 = 12540L ^ 7236890849208550438L;
         }

         var10002 /= 4745139999933836644L >>> "\u0000\u0000".length();
      }
   }

   @Override
   protected void drawWidget(class_332 var1, int var2, int var3, float var4, int var5) {
      int var7 = -1810275652 >>> "\u0000\u0000".length() ^ 2347 ^ 1074491749 ^ -339560832 >>> "\u0000\u0000".length() ^ var5;
      var7 = 30472 ^ 961080568 ^ var7;

      while (true) {
         long var18;
         int var10000 = (var18 = Ꮸ - (14482L ^ 1965870859231514888L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
         if (Ꮸ != (14482L ^ 1965870859231514888L)) {
            if (var10000 == (10121 ^ -10122)) {
               ConfigToggleTemplate var11 = ConfigUi.TOGGLE_TEMPLATE;
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1651943936:
                     default:
                        int var10002 = this.method_46426();
                        long var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case -1651943936:
                              default:
                                 while (true) {
                                    long var19;
                                    int var10005 = (var19 = Ꮸ - (20868L ^ -2098265650790666860L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                    if (Ꮸ != (20868L ^ -2098265650790666860L)) {
                                       if (var10005 == (28754 ^ 28755)) {
                                          boolean var12 = this.enabled;
                                          double var10006 = var2;
                                          double var10007 = var3;
                                          long var10008 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10008) {
                                                case -1874554410:
                                                   var10008 = 2083L ^ 6155561290497725997L;
                                                   break;
                                                case -1719268930:
                                                   var10008 = 20227L ^ 4165260055685174947L;
                                                   break;
                                                case -1651943936:
                                                default:
                                                   boolean var14 = this.isHighlighted(var10006, var10007);
                                                   long var15 = Ꮸ;

                                                   while (true) {
                                                      long var16;
                                                      switch ((int)var15) {
                                                         case -1651943936:
                                                         default:
                                                            var11.draw(var1, var10002, this.method_46427(), var12, var14);
                                                            var7 = 21805 ^ 1382930925 ^ var7;
                                                            return;
                                                         case -52250029:
                                                            var16 = 13135L ^ 6747666341498630129L;
                                                            break;
                                                         case 194589937:
                                                            var16 = 2979L ^ -4005820635155560241L;
                                                      }

                                                      var15 = var16 / (-8475703189163094732L >>> "\u0000\u0000".length());
                                                   }
                                             }

                                             var10008 /= 21318L ^ 6791391138405485825L;
                                          }
                                       }

                                       var10005 = 2983 ^ -817348314;
                                    }
                                 }
                              case -568857825:
                                 var10004 = (17437L ^ -6071452641433917404L) / (21809L ^ -2334810681586553504L);
                           }
                        }
                     case -127553588:
                        var10003 = (-5816610710485967372L >>> "\u0000\u0000".length()) / (31033L ^ -7948518592962949559L);
                  }
               }
            }

            var10000 = 31961 ^ -79767728;
         }
      }
   }
}
