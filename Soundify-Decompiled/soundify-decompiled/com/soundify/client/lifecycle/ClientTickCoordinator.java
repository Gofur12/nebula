package com.soundify.client.lifecycle;

import com.soundify.client.SoundifyClient;
import com.soundify.client.SoundifyClientScheduler;
import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.feature.combat.KillstreakSoundHandler;
import com.soundify.feature.inventory.OffhandSwapSoundHandler;
import com.soundify.feature.item.arrow.ArrowPlayerHitSoundTracker;
import com.soundify.feature.movement.LocalPlayerMountSoundHandler;
import com.soundify.security.NetworkUtils;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.class_310;

public final class ClientTickCoordinator {
   private transient int hM54fQ0SN2;
   protected static long Ꮸ;
   private static boolean registered;
   private static byte[] ipcueloguc;
   private static int RhlMDAZv8R;

   private ClientTickCoordinator() {
      int var3 = 15210 ^ 1109795278 ^ 27680 ^ 565604347;

      while (true) {
         long var25;
         int var10001 = (var25 = Ꮸ - (8485L ^ -539565518614714826L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
         if (Ꮸ != (8485L ^ -539565518614714826L)) {
            if (var10001 == (22126 ^ 22127)) {
               super();

               while (true) {
                  long var26;
                  var10001 = (var26 = Ꮸ - (3171L ^ -724352210012833905L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                  if (Ꮸ != (3171L ^ -724352210012833905L)) {
                     if (var10001 == (23362 ^ 23363)) {
                        switch (ewghpsnuxtikprom.intfxjihstfbuyra(var3)) {
                           case 15160054:
                              var3 = -1442604492 >>> "\u0000\u0000".length() ^ var3;
                           case 1984274111:
                              int var11 = 20862 ^ 1755784204;
                              var10001 = 25981 ^ 2013892472;
                              byte[] var5 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()];
                              var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(8111 ^ -8085);
                              var5[8482 ^ 8480] = (byte)(15332 ^ 15316);
                              var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(9259 ^ 9235);
                              var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                 >>> "\u0000\u0000".length()] = (byte)(216 >>> "\u0000\u0000".length());
                              var5[28586 ^ 28579] = (byte)(10326 ^ 10341);
                              var5["".length() >>> "\u0000\u0000".length()] = (byte)(10556 ^ 10509);
                              var5[19203 ^ 19202] = (byte)(2617 ^ 2572);
                              var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
                              var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 >>> "\u0000\u0000".length()] = (byte)(2869 ^ 2818);
                              var5[28294 ^ 28289] = (byte)(220 >>> "\u0000\u0000".length());
                              var5[18493 ^ 18494] = (byte)(23879 ^ 23922);
                              String var19 = new String(var5);
                              long var10003 = Ꮸ;

                              while (true) {
                                 switch ((int)var10003) {
                                    case -1507897399:
                                       var10003 = (3381890248157172760L >>> "\u0000\u0000".length()) / (19797L ^ 6305749242988784057L);
                                       break;
                                    case 24184096:
                                    default:
                                       var3 = var11 ^ var10001 ^ Integer.parseInt(var19);
                                       var10001 = 14370 ^ 2103496814;
                                       long var20 = Ꮸ;

                                       while (true) {
                                          switch ((int)var20) {
                                             case -117738509:
                                                var20 = (22062L ^ -4572337273989106807L) / (31169L ^ -4596276670552989529L);
                                                break;
                                             case 24184096:
                                             default:
                                                var10001 ^= RhlMDAZv8R;

                                                while (true) {
                                                   long var27;
                                                   int var21 = (var27 = Ꮸ - (1842L ^ 1743265153343986892L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                                                   if (Ꮸ != (1842L ^ 1743265153343986892L)) {
                                                      if (var21 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                         this.hM54fQ0SN2 = var10001;

                                                         while (true) {
                                                            long var28;
                                                            int var23 = (var28 = Ꮸ - (17485L ^ -8341622896073624142L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
                                                            if (Ꮸ != (17485L ^ -8341622896073624142L)) {
                                                               if (var23 == (5130 ^ 5131)) {
                                                                  var3 = pcbnytojboutpiyq(var3, 10323 ^ 1742184724);
                                                                  var3 = -1575717508 >>> "\u0000\u0000".length() ^ var3;
                                                                  return;
                                                               }

                                                               int var24 = -1823671140 >>> "\u0000\u0000".length();
                                                            }
                                                         }
                                                      }

                                                      int var22 = 20782 ^ -1546288559;
                                                   }
                                                }
                                          }
                                       }
                                 }
                              }
                           case 74515970:
                           default:
                              long var10000 = Ꮸ;

                              while (true) {
                                 switch ((int)var10000) {
                                    case 24184096:
                                    default:
                                       RuntimeException var10 = new RuntimeException;
                                       long var10002 = Ꮸ;

                                       while (true) {
                                          var10002 = switch ((int)var10002) {
                                             case -387208247 -> 8316L ^ -8402362902896397567L;
                                             default -> {
                                                var10./* $VF: Unable to resugar constructor */<init>();
                                                throw var10;
                                             }
                                             case 1543447840 -> 1527L ^ -5055905665102454868L;
                                             case 1762709300 -> 30223L ^ -8812100011699888753L;
                                          } / (27006L ^ -3545488242981021297L);
                                       }
                                    case 1339987247:
                                       var10000 = (21698L ^ 5923429566625537091L) / (1846L ^ -5936163942292282829L);
                                 }
                              }
                           case 1120149257:
                        }
                     } else {
                        var10001 = 23825 ^ 145597350;
                     }
                  }
               }
            }

            var10001 = 687 ^ -1220749465;
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static void onClientTick(class_310 var0) {
      int var5 = 19791 ^ 1957025505 ^ -2020585200 >>> "\u0000\u0000".length() ^ 2360 ^ 1061316981;
      var5 = 31154 ^ 1445732626 ^ var5;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1504410631:
               var10000 = 27946L ^ -5963249597970024347L;
               break;
            case -1059650015:
               var10000 = 5497811972739278824L >>> "\u0000\u0000".length();
               break;
            case 24184096:
            default:
               SoundifyPerformanceMetrics.beginClientTick();
               var5 = 10442 ^ 1509676838 ^ var5;

               int var10001;
               long var10002;
               label559:
               while (true) {
                  try {
                     var10000 = Ꮸ;
                  } catch (Throwable var36) {
                     var44 = var36;
                     var10001 = var5;
                     var10002 = Ꮸ;
                     break;
                  }

                  label556:
                  while (true) {
                     try {
                        switch ((int)var10000) {
                           case 24184096:
                           default:
                              break label556;
                           case 591224224:
                        }
                     } catch (Throwable var37) {
                        var44 = var37;
                        var10001 = var5;
                        var10002 = Ꮸ;
                        break label559;
                     }

                     try {
                        var10000 = 668L ^ -3687887172822782365L;
                     } catch (Throwable var35) {
                        var44 = var35;
                        var10001 = var5;
                        var10002 = Ꮸ;
                        break label559;
                     }

                     try {
                        var10000 /= 618L ^ -4110165798893130376L;
                     } catch (Throwable var34) {
                        var44 = var34;
                        var10001 = var5;
                        var10002 = Ꮸ;
                        break label559;
                     }
                  }

                  label539: {
                     label570: {
                        try {
                           boolean var1 = SoundifyClient.consumeOpenConfigKey();
                           if (var1) {
                              var5 ^= 1798 ^ 1942100419;

                              while (true) {
                                 long var101;
                                 var10001 = (var101 = Ꮸ - (10497L ^ 5135377934700657059L)) == 0L ? 0 : (var101 < 0L ? -1 : 1);
                                 if (Ꮸ != (10497L ^ 5135377934700657059L)) {
                                    if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       SoundifyClient.openConfig(null);
                                       break label570;
                                    }

                                    var10001 = 338823896 >>> "\u0000\u0000".length();
                                 }
                              }
                           }
                        } catch (Throwable var33) {
                           var44 = var33;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        var5 ^= 181539336 >>> "\u0000\u0000".length();

                        try {
                           label528:
                           while (true) {
                              long var102;
                              int var47 = (var102 = Ꮸ - (16598L ^ -1280287566909612659L)) == 0L ? 0 : (var102 < 0L ? -1 : 1);
                              if (Ꮸ != (16598L ^ -1280287566909612659L)) {
                                 if (var47 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    SoundifyClientScheduler.onClientTick();
                                    var5 ^= 19147 ^ 1357638796;

                                    while (true) {
                                       long var103;
                                       int var49 = (var103 = Ꮸ - (10502L ^ 636262604829134543L)) == 0L ? 0 : (var103 < 0L ? -1 : 1);
                                       if (Ꮸ != (10502L ^ 636262604829134543L)) {
                                          if (var49 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             var51 = KillstreakSoundHandler.getInstance();
                                             var67 = var0;
                                             var10002 = Ꮸ;
                                             break label528;
                                          }

                                          int var50 = 20355 ^ -1407861791;
                                       }
                                    }
                                 }

                                 int var48 = 2404 ^ 1392842387;
                              }
                           }
                        } catch (Throwable var32) {
                           var44 = var32;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        label521:
                        while (true) {
                           label519: {
                              label518: {
                                 try {
                                    switch ((int)var10002) {
                                       case -2093809001:
                                          var10002 = 13220L ^ -1373466795687010084L;
                                          break label519;
                                       case -1503300241:
                                          break;
                                       case -1127843170:
                                          break label518;
                                       case 24184096:
                                       default:
                                          break label521;
                                    }
                                 } catch (Throwable var31) {
                                    var44 = var31;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }

                                 try {
                                    var10002 = 26136L ^ -3358683555423693501L;
                                    break label519;
                                 } catch (Throwable var21) {
                                    var44 = var21;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }
                              }

                              try {
                                 var10002 = 4839L ^ 7287241451075812379L;
                              } catch (Throwable var20) {
                                 var44 = var20;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }
                           }

                           try {
                              var10002 /= 12355L ^ 5311511402669253009L;
                           } catch (Throwable var19) {
                              var44 = var19;
                              var10001 = var5;
                              var10002 = Ꮸ;
                              break label559;
                           }
                        }

                        try {
                           var51.onClientTick(var67);
                           var5 ^= 8867 ^ 410951741;
                           var10000 = Ꮸ;
                        } catch (Throwable var18) {
                           var44 = var18;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        label506:
                        while (true) {
                           label504: {
                              label503: {
                                 try {
                                    switch ((int)var10000) {
                                       case -989081253:
                                          var10000 = 18411L ^ -1748342453632711799L;
                                          break label504;
                                       case 24184096:
                                       default:
                                          break label506;
                                       case 1419913708:
                                          break;
                                       case 1747958009:
                                          break label503;
                                    }
                                 } catch (Throwable var30) {
                                    var44 = var30;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }

                                 try {
                                    var10000 = 20820L ^ 4200234810876006207L;
                                    break label504;
                                 } catch (Throwable var17) {
                                    var44 = var17;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }
                              }

                              try {
                                 var10000 = 22252L ^ -1279305062120231207L;
                              } catch (Throwable var16) {
                                 var44 = var16;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }
                           }

                           try {
                              var10000 /= 31670L ^ -2487481094081930452L;
                           } catch (Throwable var15) {
                              var44 = var15;
                              var10001 = var5;
                              var10002 = Ꮸ;
                              break label559;
                           }
                        }

                        try {
                           var54 = CombatSoundHandler.getInstance();
                           var68 = Ꮸ;
                        } catch (Throwable var14) {
                           var44 = var14;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        label491:
                        while (true) {
                           label489: {
                              label488: {
                                 try {
                                    switch ((int)var68) {
                                       case 24184096:
                                       default:
                                          break label491;
                                       case 1309494190:
                                          break;
                                       case 1687775870:
                                          break label488;
                                    }
                                 } catch (Throwable var29) {
                                    var44 = var29;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }

                                 try {
                                    var69 = 5904581137830220868L >>> "\u0000\u0000".length();
                                    break label489;
                                 } catch (Throwable var13) {
                                    var44 = var13;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }
                              }

                              try {
                                 var69 = 24906L ^ 3818479819936040174L;
                              } catch (Throwable var12) {
                                 var44 = var12;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }
                           }

                           try {
                              var68 = var69 / (2283L ^ 1509708533472068771L);
                           } catch (Throwable var11) {
                              var44 = var11;
                              var10001 = var5;
                              var10002 = Ꮸ;
                              break label559;
                           }
                        }

                        try {
                           var54.onClientTick();
                           var5 ^= 27886 ^ 1276308373;

                           while (true) {
                              long var104;
                              int var55 = (var104 = Ꮸ - (20827L ^ 2145384696180491945L)) == 0L ? 0 : (var104 < 0L ? -1 : 1);
                              if (Ꮸ != (20827L ^ 2145384696180491945L)) {
                                 if (var55 == (26374 ^ 26375)) {
                                    var57 = ArrowPlayerHitSoundTracker.getInstance();
                                    var70 = var0;
                                    var10002 = Ꮸ;
                                    break;
                                 }

                                 int var56 = 11124 ^ -930096826;
                              }
                           }
                        } catch (Throwable var10) {
                           var44 = var10;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        label476:
                        while (true) {
                           label474: {
                              label473: {
                                 try {
                                    switch ((int)var10002) {
                                       case 24184096:
                                       default:
                                          break label476;
                                       case 280765213:
                                          break;
                                       case 1551505418:
                                          break label473;
                                    }
                                 } catch (Throwable var28) {
                                    var44 = var28;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }

                                 try {
                                    var10002 = 5878659054040638308L >>> "\u0000\u0000".length();
                                    break label474;
                                 } catch (Throwable var24) {
                                    var44 = var24;
                                    var10001 = var5;
                                    var10002 = Ꮸ;
                                    break label559;
                                 }
                              }

                              try {
                                 var10002 = 20380L ^ 6820407269509754912L;
                              } catch (Throwable var23) {
                                 var44 = var23;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }
                           }

                           try {
                              var10002 /= 1769976253175213656L >>> "\u0000\u0000".length();
                           } catch (Throwable var22) {
                              var44 = var22;
                              var10001 = var5;
                              var10002 = Ꮸ;
                              break label559;
                           }
                        }

                        try {
                           var57.onClientTick(var70);
                           var5 ^= 17307 ^ 1320920714;

                           while (true) {
                              long var105;
                              var10001 = (var105 = Ꮸ - (1609L ^ 9104502916299793826L)) == 0L ? 0 : (var105 < 0L ? -1 : 1);
                              if (Ꮸ != (1609L ^ 9104502916299793826L)) {
                                 if (var10001 == (7800 ^ -7801)) {
                                    OffhandSwapSoundHandler.onClientTick(var0);
                                    var5 ^= 9252 ^ 614312823;
                                    var58 = var0;
                                    var73 = Ꮸ;
                                    break;
                                 }

                                 var10001 = 16666 ^ 1464132681;
                              }
                           }
                        } catch (Throwable var9) {
                           var44 = var9;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        label461:
                        while (true) {
                           label459: {
                              try {
                                 switch ((int)var73) {
                                    case -1698032181:
                                       var76 = 31967L ^ 8204464534632421557L;
                                       break label459;
                                    case -415687054:
                                       break;
                                    case 24184096:
                                    default:
                                       break label461;
                                 }
                              } catch (Throwable var27) {
                                 var44 = var27;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }

                              try {
                                 var76 = 31408L ^ 5763277982457866247L;
                              } catch (Throwable var26) {
                                 var44 = var26;
                                 var10001 = var5;
                                 var10002 = Ꮸ;
                                 break label559;
                              }
                           }

                           try {
                              var73 = var76 / (19043L ^ -4614839473224061522L);
                           } catch (Throwable var25) {
                              var44 = var25;
                              var10001 = var5;
                              var10002 = Ꮸ;
                              break label559;
                           }
                        }

                        try {
                           LocalPlayerMountSoundHandler.onClientTick(var58);
                           var5 ^= 455 ^ 513654046;
                        } catch (Throwable var8) {
                           var44 = var8;
                           var10001 = var5;
                           var10002 = Ꮸ;
                           break;
                        }

                        while (true) {
                           long var106;
                           int var59 = (var106 = Ꮸ - (22142L ^ -370255141338577746L)) == 0L ? 0 : (var106 < 0L ? -1 : 1);
                           if (Ꮸ != (22142L ^ -370255141338577746L)) {
                              if (var59 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 SoundifyPerformanceMetrics.endClientTick();
                                 var5 = 16725 ^ 530260631 ^ var5;

                                 label442:
                                 while (true) {
                                    long var74 = Ꮸ;

                                    while (true) {
                                       long var75;
                                       switch ((int)var74) {
                                          case -822164453:
                                             var75 = 15090L ^ -3961170556961824230L;
                                             break;
                                          case 24184096:
                                          default:
                                             switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                                case 16990141:
                                                   var5 = 7239 ^ 1521151001 ^ var5;
                                                   return;
                                                case 126327453:
                                                   return;
                                                case 541433786:
                                                   continue label442;
                                                case 1989170479:
                                                default:
                                                   break label539;
                                             }
                                          case 372134689:
                                             var75 = 27976L ^ 3529244074451534560L;
                                       }

                                       var74 = var75 / (29034L ^ 5073944091347911056L);
                                    }
                                 }
                              }

                              int var60 = 19382 ^ 958254016;
                           }
                        }
                     }

                     label434:
                     while (true) {
                        long var82 = Ꮸ;

                        while (true) {
                           long var83;
                           switch ((int)var82) {
                              case -1320500557:
                                 var83 = 15195L ^ 4177833792694477783L;
                                 break;
                              case -1222621466:
                                 var83 = 5815L ^ -6623823968869639028L;
                                 break;
                              case -1035222458:
                                 var83 = 20315L ^ 5986201086344633780L;
                                 break;
                              case 24184096:
                              default:
                                 switch (ewghpsnuxtikprom.intfxjihstfbuyra(var5)) {
                                    case 87324304:
                                       continue label559;
                                    case 181096687:
                                       var5 ^= 4206 ^ 1942097579;
                                       continue label559;
                                    case 764419997:
                                       continue label434;
                                    case 1389721567:
                                    default:
                                       break label434;
                                 }
                           }

                           var82 = var83 / (30754L ^ 8480237181774613804L);
                        }
                     }
                  }

                  var10000 = Ꮸ;

                  while (true) {
                     var10000 = switch ((int)var10000) {
                        case -1636795686 -> 23822L ^ -2357899930331974731L;
                        case -973389553 -> 22583L ^ 2736770810117944003L;
                        default -> {
                           IOException var64 = new IOException;
                           var10002 = Ꮸ;

                           while (true) {
                              switch ((int)var10002) {
                                 case 24184096:
                                 default:
                                    var64./* $VF: Unable to resugar constructor */<init>();
                                    throw var64;
                                 case 336758457:
                                    var10002 = (29257L ^ -5032020764367468149L) / (27019L ^ -5210798583055816796L);
                              }
                           }
                        }
                     } / (36L ^ -3320128374733831593L);
                  }
               }

               while (true) {
                  switch ((int)var10002) {
                     case 24184096:
                     default:
                        var5 = switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var10001)) {
                           case -1330466448 -> {
                              while (true) {
                                 long var109;
                                 int var98 = (var109 = Ꮸ - (1101L ^ -956440730643567330L)) == 0L ? 0 : (var109 < 0L ? -1 : 1);
                                 if (Ꮸ != (1101L ^ -956440730643567330L)) {
                                    if (var98 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       yield pcbnytojboutpiyq(var5, 16996 ^ 776432678);
                                    }

                                    var98 = 14337 ^ 1992589952;
                                 }
                              }
                           }
                           case -1134866063 -> {
                              int var89 = 15726 ^ 265957164;
                              long var97 = Ꮸ;

                              while (true) {
                                 switch ((int)var97) {
                                    case -914836597:
                                       var97 = (29023L ^ -2499026790115279898L) / (3912L ^ 99030857472137189L);
                                       break;
                                    case 24184096:
                                    default:
                                       yield pcbnytojboutpiyq(var5, var89);
                                 }
                              }
                           }
                           case 523992667 -> {
                              int var88 = 31986 ^ 1538681685;
                              long var96 = Ꮸ;

                              while (true) {
                                 switch ((int)var96) {
                                    case -697758029:
                                       var96 = (19474L ^ -3932246514200175239L) / (753L ^ -7082283917293767752L);
                                       break;
                                    case 24184096:
                                    default:
                                       yield pcbnytojboutpiyq(var5, var88);
                                 }
                              }
                           }
                           case 782387035 -> 1766 ^ 1569011297 ^ var5;
                           case 990274379 -> {
                              while (true) {
                                 long var107;
                                 int var94 = (var107 = Ꮸ - (31723L ^ -8385964938569143069L)) == 0L ? 0 : (var107 < 0L ? -1 : 1);
                                 if (Ꮸ != (31723L ^ -8385964938569143069L)) {
                                    if (var94 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       yield pcbnytojboutpiyq(var5, 15122 ^ 1597083415);
                                    }

                                    var94 = 15661 ^ -1777855903;
                                 }
                              }
                           }
                           case 1309158472 -> {
                              while (true) {
                                 long var110;
                                 int var92 = (var110 = Ꮸ - (15463L ^ -2297242786097076260L)) == 0L ? 0 : (var110 < 0L ? -1 : 1);
                                 if (Ꮸ != (15463L ^ -2297242786097076260L)) {
                                    if (var92 == (27156 ^ 27157)) {
                                       yield pcbnytojboutpiyq(var5, 28187 ^ 831525886);
                                    }

                                    var92 = 7542 ^ -1485081553;
                                 }
                              }
                           }
                           case 1793349329 -> 19066 ^ 353220812 ^ var5;
                           case 2142193025 -> {
                              while (true) {
                                 long var108;
                                 int var10003 = (var108 = Ꮸ - (12880L ^ -2804630904893526522L)) == 0L ? 0 : (var108 < 0L ? -1 : 1);
                                 if (Ꮸ != (12880L ^ -2804630904893526522L)) {
                                    if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       yield pcbnytojboutpiyq(var5, 25753 ^ 396686405);
                                    }

                                    var10003 = 4809 ^ -612434816;
                                 }
                              }
                           }
                           default -> {
                              while (true) {
                                 long var111;
                                 var10001 = (var111 = Ꮸ - (8378L ^ -544646626486108598L)) == 0L ? 0 : (var111 < 0L ? -1 : 1);
                                 if (Ꮸ != (8378L ^ -544646626486108598L)) {
                                    if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       RuntimeException var79 = new RuntimeException;
                                       byte[] var7 = new byte[6918 ^ 6923];
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(19423 ^ -19393);
                                       var7[12575 ^ 12564] = (byte)(460 >>> "\u0000\u0000".length());
                                       var7["".length() >>> "\u0000\u0000".length()] = (byte)(11572 ^ 11633);
                                       var7[24732 ^ 24731] = (byte)(10567 ^ 10537);
                                       var7["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(456 >>> "\u0000\u0000".length());
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(416 >>> "\u0000\u0000".length());
                                       var7[10699 ^ 10701] = (byte)(420 >>> "\u0000\u0000".length());
                                       var7[25534 ^ 25532] = (byte)(456 >>> "\u0000\u0000".length());
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(17563 ^ 17658);
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                             .length()
                                          >>> "\u0000\u0000".length()] = (byte)(416 >>> "\u0000\u0000".length());
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                          >>> "\u0000\u0000".length()] = (byte)(11867 ^ 11817);
                                       var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(11944
                                          ^ 11975);
                                       var7[10400 ^ 10408] = (byte)(128 >>> "\u0000\u0000".length());
                                       var7[4508 ^ 4505] = (byte)(128 >>> "\u0000\u0000".length());

                                       while (true) {
                                          long var112;
                                          int var10004 = (var112 = Ꮸ - (25645L ^ 7666232936055454815L)) == 0L ? 0 : (var112 < 0L ? -1 : 1);
                                          if (Ꮸ != (25645L ^ 7666232936055454815L)) {
                                             if (var10004 == (23599 ^ -23600)) {
                                                var79./* $VF: Unable to resugar constructor */<init>(new String(var7));
                                                throw var79;
                                             }

                                             var10004 = 23769 ^ -451313279;
                                          }
                                       }
                                    }

                                    var10001 = 15213 ^ -1579686547;
                                 }
                              }
                           }
                        };
                        Throwable var2 = var44;

                        while (true) {
                           long var113;
                           int var61 = (var113 = Ꮸ - (15609L ^ 5772009447024413119L)) == 0L ? 0 : (var113 < 0L ? -1 : 1);
                           if (Ꮸ != (15609L ^ 5772009447024413119L)) {
                              if (var61 == (332 ^ 333)) {
                                 SoundifyPerformanceMetrics.endClientTick();
                                 var5 = 7518 ^ 1935285601 ^ var5;
                                 throw var2;
                              }

                              int var62 = -1655416148 >>> "\u0000\u0000".length();
                           }
                        }
                     case 1442418750:
                        var10002 = (11283L ^ -1303057126282308933L) / (11269L ^ -7208244717475922383L);
                  }
               }
         }

         var10000 /= 8707L ^ -2196666588914641460L;
      }
   }

   private static int pcbnytojboutpiyq(int var0, int var1) {
      return var1 ^ var0;
   }

   public static String qilfxwghyd(byte[] var0, int var1) {
      while (true) {
         long var25;
         int var10001 = (var25 = Ꮸ - (21202L ^ 7409344131937882478L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
         if (Ꮸ != (21202L ^ 7409344131937882478L)) {
            if (var10001 == (23645 ^ -23646)) {
               String var10000 = Integer.toString(var1);
               long var22 = Ꮸ;

               while (true) {
                  long var23;
                  switch ((int)var22) {
                     case -733443092:
                        var23 = 15142L ^ 3335661890868285279L;
                        break;
                     case 24184096:
                     default:
                        byte[] var2 = var10000.getBytes();

                        label96:
                        for (int var3 = "".length() >>> "\u0000\u0000".length(); var3 < var0.length; var3 += 14281 ^ 14280) {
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
                                 case -682518448:
                                    var16 = 20466L ^ -7667914076410423821L;
                                    break;
                                 case 24184096:
                                 default:
                                    byte[] var10 = ipcueloguc;

                                    while (true) {
                                       long var26;
                                       int var17 = (var26 = Ꮸ - (13780L ^ 4246733373535185483L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                                       if (Ꮸ != (13780L ^ 4246733373535185483L)) {
                                          if (var17 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             byte[] var14 = ipcueloguc;
                                             int var13 = var3 % var14.length;
                                             byte var11 = var10[var13];
                                             int var8 = var7 ^ var11;
                                             var0[var3] = (byte)var8;
                                             continue label96;
                                          }

                                          int var18 = 13198 ^ -739254598;
                                       }
                                    }
                                 case 738415443:
                                    var16 = 2283L ^ 687333781247917600L;
                              }

                              var15 = var16 / (-1564657148263460996L >>> "\u0000\u0000".length());
                           }
                        }

                        while (true) {
                           long var27;
                           int var19 = (var27 = Ꮸ - (22013L ^ 8745898691320759765L)) == 0L ? 0 : (var27 < 0L ? -1 : 1);
                           if (Ꮸ != (22013L ^ 8745898691320759765L)) {
                              if (var19 == (19878 ^ -19879)) {
                                 String var4 = new String;
                                 long var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -1712156351:
                                          var10002 = -4295976767991344236L >>> "\u0000\u0000".length();
                                          break;
                                       case -1562247721:
                                          var10002 = 996L ^ -1126834201291985302L;
                                          break;
                                       case 24184096:
                                       default:
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case 24184096:
                                                default:
                                                   var4./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                   return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var4));
                                                case 873549266:
                                                   var10003 = (6144L ^ 2369768470297955913L) / (-4041703666592484980L >>> "\u0000\u0000".length());
                                             }
                                          }
                                    }

                                    var10002 /= 13798L ^ 7521631492036700117L;
                                 }
                              }

                              int var20 = 16131 ^ -1800539256;
                           }
                        }
                     case 1076452917:
                        var23 = 7486L ^ 7208694013133440713L;
                  }

                  var22 = var23 / (27031L ^ -738881848353323466L);
               }
            }

            var10001 = 21290 ^ -675705305;
         }
      }
   }

   public static void register() {
      int var3 = 2574 ^ 1182461474 ^ 17523 ^ 1759338125 ^ 5080 ^ 1061319573;
      var3 = 6925 ^ 1080139845 ^ var3;

      while (true) {
         long var23;
         int var10000 = (var23 = Ꮸ - (10169L ^ 2514897048259678191L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
         if (Ꮸ != (10169L ^ 2514897048259678191L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               if (registered) {
                  var3 = 18041 ^ 740538812 ^ var3;
                  return;
               }

               label120:
               while (true) {
                  long var10001 = Ꮸ;

                  while (true) {
                     switch ((int)var10001) {
                        case -1700058922:
                           var10001 = 2616L ^ 5041952283426234471L;
                           break;
                        case -920906412:
                           var10001 = 7987L ^ -6186128782906258155L;
                           break;
                        case 24184096:
                        default:
                           switch (ewghpsnuxtikprom.intfxjihstfbuyra(var3)) {
                              case 233855188:
                                 var3 ^= 20424 ^ 321907410;
                              case 28891822:
                                 var10000 = 14423 ^ 14422;
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1937443072:
                                          var10001 = 24548L ^ -7252552538363150783L;
                                          break;
                                       case -552742830:
                                          var10001 = 60L ^ 5926004483575991745L;
                                          break;
                                       case 24184096:
                                       default:
                                          registered = (boolean)var10000;
                                          var3 = 32396 ^ 1294127618 ^ var3;

                                          while (true) {
                                             long var24;
                                             var10000 = (var24 = Ꮸ - (25495L ^ -2410899299136289506L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                                             if (Ꮸ != (25495L ^ -2410899299136289506L)) {
                                                if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   Event var14 = ClientTickEvents.END_CLIENT_TICK;
                                                   var10001 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10001) {
                                                         case -74015417:
                                                            var10001 = (-5770972976989660796L >>> "\u0000\u0000".length()) / (12387L ^ 6550693315226416191L);
                                                            break;
                                                         case 24184096:
                                                         default:
                                                            EndTick var18 = ClientTickCoordinator::onClientTick;
                                                            long var21 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var21) {
                                                                  case -1446674346:
                                                                     var21 = 6760L ^ 1064904936814221358L;
                                                                     break;
                                                                  case 24184096:
                                                                  default:
                                                                     var14.register(var18);
                                                                     var3 = -1285336256 >>> "\u0000\u0000".length() ^ var3;
                                                                     return;
                                                                  case 261012747:
                                                                     var21 = 9460L ^ 989575517364076668L;
                                                                     break;
                                                                  case 1747351172:
                                                                     var21 = 28375L ^ 4761370805499234135L;
                                                               }

                                                               var21 /= 5648L ^ 3862512498145608510L;
                                                            }
                                                      }
                                                   }
                                                }

                                                var10000 = 196246796 >>> "\u0000\u0000".length();
                                             }
                                          }
                                    }

                                    var10001 /= 1760L ^ -8420564075744462240L;
                                 }
                              case 1202072001:
                              default:
                                 long var9 = Ꮸ;

                                 while (true) {
                                    switch ((int)var9) {
                                       case 24184096:
                                       default:
                                          RuntimeException var10 = new RuntimeException;
                                          long var10002 = Ꮸ;

                                          while (true) {
                                             var10002 = switch ((int)var10002) {
                                                default -> {
                                                   var10./* $VF: Unable to resugar constructor */<init>();
                                                   throw var10;
                                                }
                                                case 177511338 -> 26502L ^ 5338902864597742889L;
                                                case 758421627 -> 14775L ^ -8610654332595641182L;
                                                case 1764384727 -> 3803L ^ 806256029559289793L;
                                             } / (32344L ^ 3522309337980668767L);
                                          }
                                       case 558740378:
                                          var9 = (5674L ^ 6912219382872950089L) / (21851L ^ 5771923733868810954L);
                                    }
                                 }
                              case 1653618993:
                                 continue label120;
                           }
                        case 1053453400:
                           var10001 = 11231L ^ -271507412765384692L;
                     }

                     var10001 /= 8352L ^ 6433875370738446839L;
                  }
               }
            }

            var10000 = 23688 ^ -758122641;
         }
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 24184096:
            default:
               while (true) {
                  long var12;
                  int var10001 = (var12 = Ꮸ - (22240L ^ 2868214885150238349L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                  if (Ꮸ != (22240L ^ 2868214885150238349L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        ipcueloguc = vjeeppxadpzxyqi();
                        var10000 = Ꮸ;

                        while (true) {
                           switch ((int)var10000) {
                              case 24184096:
                              default:
                                 Random var5 = new Random;

                                 while (true) {
                                    long var13;
                                    int var10003 = (var13 = Ꮸ - (3408L ^ 4967571524946885167L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                                    if (Ꮸ != (3408L ^ 4967571524946885167L)) {
                                       if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          var5./* $VF: Unable to resugar constructor */<init>(4681988374049270760L >>> "\u0000\u0000".length());

                                          while (true) {
                                             long var14;
                                             var10001 = (var14 = Ꮸ - (-85509570193591644L >>> "\u0000\u0000".length())) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                             if (var10001 != 0) {
                                                if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   int var3 = var5.nextInt();

                                                   while (true) {
                                                      long var15;
                                                      var10001 = (var15 = Ꮸ - (27769L ^ -3560903721932771079L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                                      if (Ꮸ != (27769L ^ -3560903721932771079L)) {
                                                         if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            RhlMDAZv8R = 291 ^ -576313299 ^ var3;
                                                            return;
                                                         }

                                                         var10001 = 18338 ^ -1458390860;
                                                      }
                                                   }
                                                }

                                                var10001 = 32701 ^ 1997768924;
                                             }
                                          }
                                       }

                                       var10003 = 6648 ^ 1263246393;
                                    }
                                 }
                              case 667618082:
                                 var10000 = (12166L ^ 4179379372678521198L) / (10343L ^ -1352354448798178145L);
                           }
                        }
                     }

                     var10001 = 4157 ^ -846469451;
                  }
               }
            case 591284700:
               var10000 = (-3739985808184178268L >>> "\u0000\u0000".length()) / (9654L ^ 9179633457494218973L);
         }
      }
   }

   private static byte[] vjeeppxadpzxyqi() {
      byte[] var10000 = new byte[212 >>> "\u0000\u0000".length()];
      var10000[27231 ^ 27231] = (byte)(32089 ^ 32032);
      var10000[30004 ^ 30005] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(31893 ^ 31917);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(216
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(24259 ^ 24314);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(14390 ^ 14376);
      var10000[9239 ^ 9232] = (byte)(476 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(260 >>> "\u0000\u0000".length());
      var10000[32099 ^ 32105] = (byte)(136 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(28356 ^ 28296);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(152 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(12782 ^ 12752);
      var10000[12936 ^ 12934] = (byte)(248 >>> "\u0000\u0000".length());
      var10000[7735 ^ 7736] = (byte)(20584 ^ 20564);
      var10000[1197 ^ 1213] = (byte)(504 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(284 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(400 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(9177 ^ 9214);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(7852 ^ 7885);
      var10000[13902 ^ 13915] = (byte)(12146 ^ 12054);
      var10000[30736 ^ 30726] = (byte)(360 >>> "\u0000\u0000".length());
      var10000[2785 ^ 2806] = (byte)(276 >>> "\u0000\u0000".length());
      var10000[19951 ^ 19959] = (byte)(476 >>> "\u0000\u0000".length());
      var10000[31907 ^ 31930] = (byte)(140 >>> "\u0000\u0000".length());
      var10000[1210 ^ 1184] = (byte)(807 ^ 849);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(18254 ^ 18218);
      var10000[24496 ^ 24492] = (byte)(448 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(26824 ^ 26762);
      var10000[10880 ^ 10910] = (byte)(28651 ^ 28655);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(160 >>> "\u0000\u0000".length());
      var10000[128 >>> "\u0000\u0000".length()] = (byte)(30483 ^ 30567);
      var10000[132 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[11063 ^ 11029] = (byte)(5805 ^ 5857);
      var10000[18555 ^ 18520] = (byte)(8293 ^ 8197);
      var10000[32714 ^ 32750] = (byte)(4315 ^ 4326);
      var10000[4651 ^ 4622] = (byte)(156 >>> "\u0000\u0000".length());
      var10000[152 >>> "\u0000\u0000".length()] = (byte)(11597 ^ 11522);
      var10000[26815 ^ 26776] = (byte)(288 >>> "\u0000\u0000".length());
      var10000[18661 ^ 18637] = (byte)(388 >>> "\u0000\u0000".length());
      var10000[164 >>> "\u0000\u0000".length()] = (byte)(428 >>> "\u0000\u0000".length());
      var10000[168 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[172 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000[176 >>> "\u0000\u0000".length()] = (byte)(384 >>> "\u0000\u0000".length());
      var10000[180 >>> "\u0000\u0000".length()] = (byte)(312 >>> "\u0000\u0000".length());
      var10000[184 >>> "\u0000\u0000".length()] = (byte)(19070 ^ 19007);
      var10000[188 >>> "\u0000\u0000".length()] = (byte)(9061 ^ 8968);
      var10000[192 >>> "\u0000\u0000".length()] = (byte)(27758 ^ 27706);
      var10000[12760 ^ 12777] = (byte)(188 >>> "\u0000\u0000".length());
      var10000[19943 ^ 19925] = (byte)(152 >>> "\u0000\u0000".length());
      var10000[26863 ^ 26844] = (byte)(12110 ^ 12126);
      var10000[208 >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      return var10000;
   }
}
