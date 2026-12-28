package com.soundify.client.lifecycle;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.soundify.client.SoundifyClient;
import com.soundify.config.ConfigStore;
import com.soundify.feature.bedwars.chat.ChatSoundHandler;
import com.soundify.feature.block.BlockSoundTypes;
import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.feature.inventory.CraftingSoundRegistry;
import com.soundify.feature.inventory.HotbarSelectSoundHandler;
import com.soundify.feature.inventory.InventorySoundHandler;
import com.soundify.security.LoginStateManager;
import com.soundify.security.NetworkUtils;
import com.soundify.security.SecurityEventHandler;
import com.soundify.sound.catalog.CustomSounds;
import com.soundify.sound.replacement.ReplacementEventRegistry;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.class_310;

public final class SoundifyClientStartup {
   private static String sevgrzvmbu;
   private static int YiIJ59Rqk6;
   private static boolean initialized;
   private transient int juyOCdR1he;
   private static long Ꮸ;

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 493714322:
               var10000 = 2950L ^ 323618117833716554L;
               break;
            case 883079125:
               var10000 = 22578L ^ -9158303699620587544L;
               break;
            case 1581367763:
            default:
               while (true) {
                  long var21;
                  int var10001 = (var21 = Ꮸ - (26133L ^ -7359234577129051834L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                  if (Ꮸ != (26133L ^ -7359234577129051834L)) {
                     if (var10001 == (25243 ^ 25242)) {
                        ByteBuffer var5 = ByteBuffer.wrap(owlndyfnvniuemj());
                        long var12 = Ꮸ;

                        while (true) {
                           long var19;
                           switch ((int)var12) {
                              case -1826458157:
                                 var19 = 8710L ^ 1790287127870318934L;
                                 break;
                              case -978774994:
                                 var19 = 25469L ^ -8280599215605584134L;
                                 break;
                              case -789693189:
                                 var19 = 1072137053720035456L >>> "\u0000\u0000".length();
                                 break;
                              case 1581367763:
                              default:
                                 CharBuffer var6 = var5.asCharBuffer();
                                 long var13 = Ꮸ;

                                 while (true) {
                                    switch ((int)var13) {
                                       case -898227381:
                                          var13 = (25085L ^ -7533206395990952570L) / (31743L ^ 6421324034096852995L);
                                          break;
                                       case 1581367763:
                                       default:
                                          String var7 = var6.toString();
                                          long var14 = Ꮸ;

                                          while (true) {
                                             switch ((int)var14) {
                                                case 797672431:
                                                   var14 = (28382L ^ -9028775660986726713L) / (911L ^ 2828719068208289600L);
                                                   break;
                                                case 1581367763:
                                                default:
                                                   sevgrzvmbu = var7;

                                                   while (true) {
                                                      long var22;
                                                      int var8 = (var22 = Ꮸ - (17009L ^ 8283389884434920511L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                                      if (Ꮸ != (17009L ^ 8283389884434920511L)) {
                                                         if (var8 == (10626 ^ -10627)) {
                                                            Random var10 = new Random;

                                                            while (true) {
                                                               long var23;
                                                               int var10003 = (var23 = Ꮸ - (27165L ^ -6639121041487142424L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                                               if (Ꮸ != (27165L ^ -6639121041487142424L)) {
                                                                  if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     var10./* $VF: Unable to resugar constructor */<init>(22190L ^ 2256079029336079050L);
                                                                     long var15 = Ꮸ;

                                                                     while (true) {
                                                                        long var18;
                                                                        switch ((int)var15) {
                                                                           case -1052633044:
                                                                              var18 = 12066L ^ 8194875939399615736L;
                                                                              break;
                                                                           case 431788184:
                                                                              var18 = 24279L ^ 5258078339644382184L;
                                                                              break;
                                                                           case 1273077727:
                                                                              var18 = 23139L ^ -4055357148236284913L;
                                                                              break;
                                                                           case 1581367763:
                                                                           default:
                                                                              int var3 = var10.nextInt();

                                                                              while (true) {
                                                                                 long var24;
                                                                                 var10001 = (var24 = Ꮸ - (29545L ^ 6070262280819318792L)) == 0L
                                                                                    ? 0
                                                                                    : (var24 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (29545L ^ 6070262280819318792L)) {
                                                                                    if (var10001 == (2669 ^ -2670)) {
                                                                                       YiIJ59Rqk6 = 23766 ^ 158420145 ^ var3;
                                                                                       return;
                                                                                    }

                                                                                    var10001 = 12696 ^ 1684516089;
                                                                                 }
                                                                              }
                                                                        }

                                                                        var15 = var18 / (25612L ^ 8545209016209925124L);
                                                                     }
                                                                  }

                                                                  var10003 = 7698 ^ -1134239944;
                                                               }
                                                            }
                                                         }

                                                         int var9 = 31234 ^ 1492630938;
                                                      }
                                                   }
                                             }
                                          }
                                    }
                                 }
                           }

                           var12 = var19 / (2032L ^ -1277851786220891339L);
                        }
                     }

                     var10001 = 16514 ^ -1410698550;
                  }
               }
            case 1676897957:
               var10000 = 8421L ^ -8466728248037142222L;
         }

         var10000 /= 25193L ^ -8664435326212085986L;
      }
   }

   private static void initializeHandlers() {
      int var6 = 15116 ^ 662971213 ^ 24977 ^ 1911910739 ^ 1669929104 >>> "\u0000\u0000".length();
      var6 = 14962 ^ 1542276823 ^ var6;

      while (true) {
         long var19;
         int var10000 = (var19 = Ꮸ - (18188L ^ 8189706238001924206L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
         if (Ꮸ != (18188L ^ 8189706238001924206L)) {
            if (var10000 == (15781 ^ -15782)) {
               CombatSoundHandler var0 = CombatSoundHandler.getInstance();
               var6 = 10130 ^ 1169671929 ^ var6;
               long var13 = Ꮸ;

               while (true) {
                  long var18;
                  switch ((int)var13) {
                     case 83880634:
                        var18 = 5238L ^ -1110487899192793971L;
                        break;
                     case 262802734:
                        var18 = 818L ^ 4721520216549678704L;
                        break;
                     case 1581367763:
                     default:
                        InventorySoundHandler var1 = InventorySoundHandler.getInstance();
                        var6 = 13062 ^ 1643453955 ^ var6;

                        while (true) {
                           long var20;
                           var10000 = (var20 = Ꮸ - (26430L ^ 7052645516178803393L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                           if (Ꮸ != (26430L ^ 7052645516178803393L)) {
                              if (var10000 == (23957 ^ -23958)) {
                                 HotbarSelectSoundHandler var2 = HotbarSelectSoundHandler.getInstance();
                                 var6 = 30619 ^ 1317051822 ^ var6;
                                 long var16 = Ꮸ;

                                 while (true) {
                                    long var17;
                                    switch ((int)var16) {
                                       case -1040845128:
                                          var17 = 6857L ^ -864930271651505368L;
                                          break;
                                       case 559957073:
                                          var17 = 12237L ^ -736248982185064061L;
                                          break;
                                       case 1581367763:
                                       default:
                                          ChatSoundHandler var3 = ChatSoundHandler.getInstance();
                                          var6 = 27648 ^ 1227076185 ^ var6;
                                          return;
                                    }

                                    var16 = var17 / (31797L ^ -9130091145471230335L);
                                 }
                              }

                              var10000 = 27112 ^ 248656067;
                           }
                        }
                  }

                  var13 = var18 / (15598L ^ 4766508350153426341L);
               }
            }

            var10000 = 30655 ^ -2030761319;
         }
      }
   }

   private static int jxhbnqkehjfbxjfs(int var0, int var1) {
      return var0 ^ var1;
   }

   private static byte[] owlndyfnvniuemj() {
      byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()];
      var10000[3886 ^ 3886] = (byte)(212 >>> "\u0000\u0000".length());
      var10000[4193 ^ 4192] = (byte)(13855 ^ 13912);
      var10000[24226 ^ 24224] = (byte)(228 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(352
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(25057
         ^ 25045);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(24363 ^ 24431);
      var10000[15097 ^ 15103] = (byte)(29842 ^ 29867);
      var10000[24173 ^ 24170] = (byte)(29587 ^ 29644);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(21641 ^ 21691);
      var10000[19658 ^ 19651] = (byte)(324 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(3656 ^ 3708);
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(5662 ^ 5710);
      var10000[31085 ^ 31073] = (byte)(17294 ^ 17337);
      var10000[5224 ^ 5221] = (byte)(28461 ^ 28543);
      var10000[8763 ^ 8757] = (byte)(196 >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length()] = (byte)(21737 ^ 21673);
      return var10000;
   }

   private static void registerEvents() {
      int var3 = 8278 ^ 1444846178 ^ -2083821912 >>> "\u0000\u0000".length() ^ 1669929104 >>> "\u0000\u0000".length();
      var3 = 13202 ^ 1406414945 ^ var3;

      while (true) {
         long var12;
         int var10000 = (var12 = Ꮸ - (3040166320091594272L >>> "\u0000\u0000".length())) == 0L ? 0 : (var12 < 0L ? -1 : 1);
         if (var10000 != 0) {
            if (var10000 == (13705 ^ -13706)) {
               Event var8 = ClientReceiveMessageEvents.GAME;
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -354861780:
                        var10001 = (21137L ^ 4671527935772879769L) / (18902L ^ -4045132315419412617L);
                        break;
                     case 1581367763:
                     default:
                        while (true) {
                           long var13;
                           int var10002 = (var13 = Ꮸ - (4334L ^ -6967020876036868650L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                           if (Ꮸ != (4334L ^ -6967020876036868650L)) {
                              if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var8.register(
                                    (Game)(var0, var1) -> {
                                       int var4x = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                                          ^ 1561652517
                                          ^ 662368920 >>> "\u0000\u0000".length()
                                          ^ 19388
                                          ^ 417467800;
                                       var4x = 28446 ^ 1603945000 ^ var4x;
                                       if (!var1) {
                                          var4x = -1958175192 >>> "\u0000\u0000".length() ^ var4x;
                                          long var10000x = Ꮸ;

                                          while (true) {
                                             switch ((int)var10000x) {
                                                case 567188726:
                                                   var10000x = (15517L ^ -1373353469483910431L) / (17056L ^ 318957484437683049L);
                                                   break;
                                                case 1581367763:
                                                default:
                                                   ChatSoundHandler var9x = ChatSoundHandler.getInstance();
                                                   long var10002x = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002x) {
                                                         case 214210065:
                                                            var10002x = 13161L ^ 7230628654338555907L;
                                                            break;
                                                         case 1581367763:
                                                         default:
                                                            var9x.onChatMessage(var0);
                                                            var4x = 545446248 >>> "\u0000\u0000".length() ^ var4x;
                                                            return;
                                                         case 1891129326:
                                                            var10002x = 2937L ^ -6748338817333032925L;
                                                      }

                                                      var10002x /= 9592L ^ -143963619242113506L;
                                                   }
                                             }
                                          }
                                       } else {
                                          int var10001x = -1412806848 >>> "\u0000\u0000".length();
                                          long var11x = Ꮸ;

                                          while (true) {
                                             switch ((int)var11x) {
                                                case -1973379449:
                                                   var11x = 14378L ^ -5760988837135775157L;
                                                   break;
                                                case -869482152:
                                                   var11x = 31996L ^ -8832902808408594341L;
                                                   break;
                                                case 1581367763:
                                                default:
                                                   var4x = jxhbnqkehjfbxjfs(var4x, var10001x);
                                                   return;
                                             }

                                             var11x /= 11193L ^ -5466739919089330300L;
                                          }
                                       }
                                    }
                                 );
                                 var3 = 19373 ^ 976217806 ^ var3;
                                 long var9 = Ꮸ;

                                 while (true) {
                                    long var10;
                                    switch ((int)var9) {
                                       case -1981665350:
                                          var10 = 11533L ^ 5411758086601455186L;
                                          break;
                                       case -799767231:
                                          var10 = 18058L ^ -1508601109301858252L;
                                          break;
                                       case 588290193:
                                          var10 = 18987L ^ 4882193807948507652L;
                                          break;
                                       case 1581367763:
                                       default:
                                          ClientTickCoordinator.register();
                                          var3 = -2003747784 >>> "\u0000\u0000".length() ^ var3;
                                          return;
                                    }

                                    var9 = var10 / (306L ^ -1019042192682524151L);
                                 }
                              }

                              var10002 = 21069 ^ -463256777;
                           }
                        }
                  }
               }
            }

            var10000 = 8959 ^ -1516450342;
         }
      }
   }

   private SoundifyClientStartup() {
      int var3 = 180 ^ 1718732844 ^ 20165 ^ 1222530686;

      while (true) {
         long var19;
         int var10001 = (var19 = Ꮸ - (30005L ^ 8764920665720371524L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
         if (Ꮸ != (30005L ^ 8764920665720371524L)) {
            if (var10001 == (19898 ^ -19899)) {
               super();

               while (true) {
                  long var20;
                  int var10002 = (var20 = Ꮸ - (12536L ^ 5848902608728851512L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                  if (Ꮸ != (12536L ^ 5848902608728851512L)) {
                     if (var10002 == (535 ^ -536)) {
                        var3 = jxhbnqkehjfbxjfs(var3, 1664721840 >>> "\u0000\u0000".length());
                        int var10000 = 1599654204 >>> "\u0000\u0000".length();
                        var10001 = 3560 ^ 1260410552;
                        byte[] var5 = new byte[561 ^ 571];
                        var5["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(11221 ^ 11218);
                        var5[4067 ^ 4070] = (byte)(17378 ^ 17361);
                        var5[8972 ^ 8965] = (byte)(7215 ^ 7195);
                        var5[17909 ^ 17905] = (byte)(204 >>> "\u0000\u0000".length());
                        var5[12063 ^ 12057] = (byte)(208 >>> "\u0000\u0000".length());
                        var5[17263 ^ 17255] = (byte)(208 >>> "\u0000\u0000".length());
                        var5[4356 ^ 4355] = (byte)(5568 ^ 5621);
                        var5[10704 ^ 10706] = (byte)(4030 ^ 3974);
                        var5[16481 ^ 16482] = (byte)(224 >>> "\u0000\u0000".length());
                        var5[7853 ^ 7853] = (byte)(196 >>> "\u0000\u0000".length());
                        var5[958 ^ 959] = (byte)(3082 ^ 3133);

                        while (true) {
                           long var21;
                           int var10003 = (var21 = Ꮸ - (25842L ^ 6564719990702352196L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                           if (Ꮸ != (25842L ^ 6564719990702352196L)) {
                              if (var10003 == (16272 ^ -16273)) {
                                 var3 = var10000 ^ var10001 ^ Integer.parseInt(new String(var5));
                                 var10001 = 15081 ^ 1748164362;
                                 long var15 = Ꮸ;

                                 while (true) {
                                    switch ((int)var15) {
                                       case 159900081:
                                          var15 = (19967L ^ -6251010719063911722L) / (9330L ^ 7499934901434941150L);
                                          break;
                                       case 1581367763:
                                       default:
                                          var10001 ^= YiIJ59Rqk6;
                                          long var16 = Ꮸ;

                                          while (true) {
                                             long var17;
                                             switch ((int)var16) {
                                                case 426813881:
                                                   var17 = 29496L ^ 8985683921602795845L;
                                                   break;
                                                case 746562862:
                                                   var17 = 6118914236418126956L >>> "\u0000\u0000".length();
                                                   break;
                                                case 770077699:
                                                   var17 = 1285L ^ 5477064636394809793L;
                                                   break;
                                                case 1581367763:
                                                default:
                                                   this.juyOCdR1he = var10001;
                                                   var3 = 2002637632 >>> "\u0000\u0000".length() ^ var3;
                                                   var3 = 25152 ^ 1190495876 ^ var3;
                                                   return;
                                             }

                                             var16 = var17 / (-2374119137782499204L >>> "\u0000\u0000".length());
                                          }
                                    }
                                 }
                              }

                              var10003 = -2000176456 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     var10002 = 7274 ^ -556562861;
                  }
               }
            }

            var10001 = -908220712 >>> "\u0000\u0000".length();
         }
      }
   }

   private static void initializeConfiguration() {
      int var3 = 21535 ^ 1594456502 ^ 16192 ^ 1575078209 ^ 1669929104 >>> "\u0000\u0000".length();
      var3 = 29280 ^ 827975122 ^ var3;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -894009521:
               var10000 = 1354L ^ -4832145592318133263L;
               break;
            case -188531113:
               var10000 = 18142L ^ -6416037058313043766L;
               break;
            case 1581367763:
            default:
               ConfigStore.load();
               var3 = 23857 ^ 462226321 ^ var3;
               return;
         }

         var10000 /= 7472L ^ 6400739025541401080L;
      }
   }

   private static byte[] clbdjrnqsftbrod() {
      byte[] var10000 = new byte[24321 ^ 24329];
      var10000["".length() >>> "\u0000\u0000".length()] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[17084 ^ 17085] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[16055 ^ 16053] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[966 ^ 965] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(""
            .length()
         >>> "\u0000\u0000".length());
      var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)("".length() >>> "\u0000\u0000".length());
      var10000[12466 ^ 12468] = (byte)(8397 ^ 8397);
      var10000[2657 ^ 2662] = (byte)("".length() >>> "\u0000\u0000".length());
      return var10000;
   }

   public static void initialize() {
      int var3 = 24762 ^ 1830343513 ^ 22083 ^ 1924735480 ^ 24376 ^ 417470748;
      var3 = 12257 ^ 1219043478 ^ var3;

      while (true) {
         long var31;
         int var10000 = (var31 = Ꮸ - (9284L ^ -199167242126940573L)) == 0L ? 0 : (var31 < 0L ? -1 : 1);
         if (Ꮸ != (9284L ^ -199167242126940573L)) {
            if (var10000 == (23209 ^ -23210)) {
               if (initialized) {
                  var3 = -250708132 >>> "\u0000\u0000".length() ^ var3;
                  return;
               }

               while (true) {
                  long var32;
                  int var10001 = (var32 = Ꮸ - (1375600736453841512L >>> "\u0000\u0000".length())) == 0L ? 0 : (var32 < 0L ? -1 : 1);
                  if (var10001 != 0) {
                     if (var10001 == (28426 ^ -28427)) {
                        switch (ewghpsnuxtikprom.intfxjihstfbuyra(var3)) {
                           case 181812911:
                              var3 ^= 31453 ^ 892982547;
                           case 244558216:
                              while (true) {
                                 long var33;
                                 var10001 = (var33 = Ꮸ - (10764L ^ -7894235920456652735L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
                                 if (Ꮸ != (10764L ^ -7894235920456652735L)) {
                                    if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                       initialized = (boolean)(1706 ^ 1707);
                                       var3 = 862581404 >>> "\u0000\u0000".length() ^ var3;
                                       long var17 = Ꮸ;

                                       while (true) {
                                          switch ((int)var17) {
                                             case -642080474:
                                                var17 = (25659L ^ -2750618610789556573L) / (9150L ^ 1627851160081429049L);
                                                break;
                                             case 1581367763:
                                             default:
                                                initializeSecurity();
                                                var3 = 13336 ^ 2056199465 ^ var3;
                                                long var18 = Ꮸ;

                                                while (true) {
                                                   long var26;
                                                   switch ((int)var18) {
                                                      case -1882708246:
                                                         var26 = 12884L ^ 6619316170621868997L;
                                                         break;
                                                      case -456715114:
                                                         var26 = 28604L ^ -3214915643105107328L;
                                                         break;
                                                      case 1227312881:
                                                         var26 = 27507L ^ -7274937554947780641L;
                                                         break;
                                                      case 1581367763:
                                                      default:
                                                         initializeConfiguration();
                                                         var3 = 21880 ^ 1508038609 ^ var3;
                                                         long var19 = Ꮸ;

                                                         while (true) {
                                                            switch ((int)var19) {
                                                               case -1258210941:
                                                                  var19 = (9356L ^ -1398102526116468003L) / (4570L ^ -4448881500997208852L);
                                                                  break;
                                                               case 1581367763:
                                                               default:
                                                                  initializeSoundRegistries();
                                                                  var3 = 8927 ^ 1199930297 ^ var3;

                                                                  while (true) {
                                                                     long var34;
                                                                     var10000 = (var34 = Ꮸ - (22887L ^ 2494119541433062212L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                                                                     if (Ꮸ != (22887L ^ 2494119541433062212L)) {
                                                                        if (var10000 == (23312 ^ -23313)) {
                                                                           registerCommand();
                                                                           var3 = 11631 ^ 464443400 ^ var3;
                                                                           long var22 = Ꮸ;

                                                                           while (true) {
                                                                              long var25;
                                                                              switch ((int)var22) {
                                                                                 case -1414792905:
                                                                                    var25 = 10964L ^ 8255770331695533077L;
                                                                                    break;
                                                                                 case -1156342120:
                                                                                    var25 = 12878L ^ -8855603912502886828L;
                                                                                    break;
                                                                                 case -602461340:
                                                                                    var25 = 26386L ^ 5406419358895675903L;
                                                                                    break;
                                                                                 case 1581367763:
                                                                                 default:
                                                                                    initializeHandlers();
                                                                                    var3 = 23480 ^ 557784591 ^ var3;

                                                                                    while (true) {
                                                                                       long var35;
                                                                                       var10000 = (var35 = Ꮸ - (28797L ^ -2630518022153121097L)) == 0L
                                                                                          ? 0
                                                                                          : (var35 < 0L ? -1 : 1);
                                                                                       if (Ꮸ != (28797L ^ -2630518022153121097L)) {
                                                                                          if (var10000 == (1457 ^ -1458)) {
                                                                                             registerEvents();
                                                                                             var3 = 14498 ^ 1928818685 ^ var3;
                                                                                             return;
                                                                                          }

                                                                                          var10000 = 2565 ^ -976675947;
                                                                                       }
                                                                                    }
                                                                              }

                                                                              var22 = var25 / (13710L ^ -72116815311630864L);
                                                                           }
                                                                        }

                                                                        var10000 = -1325372160 >>> "\u0000\u0000".length();
                                                                     }
                                                                  }
                                                            }
                                                         }
                                                   }

                                                   var18 = var26 / (14346L ^ -1342097548649212131L);
                                                }
                                          }
                                       }
                                    }

                                    var10001 = -1280292596 >>> "\u0000\u0000".length();
                                 }
                              }
                           case 707577237:
                              break;
                           case 1693617065:
                           default:
                              long var14 = Ꮸ;

                              while (true) {
                                 var14 = switch ((int)var14) {
                                    case -2092523224 -> 8509094894808189252L >>> "\u0000\u0000".length();
                                    case 1043609766 -> -4696251201157476608L >>> "\u0000\u0000".length();
                                    case 1231213948 -> 3718L ^ -4568222556393036834L;
                                    default -> {
                                       IOException var15 = new IOException;

                                       while (true) {
                                          long var36;
                                          int var10002 = (var36 = Ꮸ - (19400L ^ -6025307733665355424L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                          if (Ꮸ != (19400L ^ -6025307733665355424L)) {
                                             if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                var15./* $VF: Unable to resugar constructor */<init>();
                                                throw var15;
                                             }

                                             var10002 = 12895 ^ 1179139020;
                                          }
                                       }
                                    }
                                 } / (27523L ^ -4001095518941986516L);
                              }
                        }
                     } else {
                        var10001 = 26688 ^ -1857589371;
                     }
                  }
               }
            }

            var10000 = 6176 ^ 1229081187;
         }
      }
   }

   public static String yyhqdugcgd(byte[] var0, int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1046070613:
               var10001 = 17698L ^ 629228692066197606L;
               break;
            case -126117061:
               var10001 = 4539L ^ -8356367731932700636L;
               break;
            case 266465923:
               var10001 = 19742L ^ 4654603854398134393L;
               break;
            case 1581367763:
            default:
               String var10000 = Integer.toString(var1);
               var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -1460228736:
                        var10001 = 17045L ^ 1818948380833938620L;
                        break;
                     case -1389787555:
                        var10001 = 8620L ^ 5915351095091621394L;
                        break;
                     case 1581367763:
                     default:
                        byte[] var2 = var10000.getBytes();
                        byte var6 = var0[30402 ^ 30402];
                        byte var9 = var0[24666 ^ 24667];
                        byte var10 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var11 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var7 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()];
                        byte var12 = var0[14147 ^ 14150];
                        byte var13 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        byte var14 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        int var3 = (var7 & 1020 >>> "\u0000\u0000".length())
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | (var12 & 1020 >>> "\u0000\u0000".length()) << (17641 ^ 17657)
                           | (var13 & 1020 >>> "\u0000\u0000".length())
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | var14 & 1020 >>> "\u0000\u0000".length();

                        while (true) {
                           long var34;
                           int var20 = (var34 = Ꮸ - (17784L ^ -7096492910830369272L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                           if (Ꮸ != (17784L ^ -7096492910830369272L)) {
                              if (var20 == (4858 ^ 4859)) {
                                 Charset var15 = StandardCharsets.UTF_16BE;

                                 while (true) {
                                    long var35;
                                    int var22 = (var35 = Ꮸ - (23539L ^ 9123990472045837835L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                                    if (Ꮸ != (23539L ^ 9123990472045837835L)) {
                                       if (var22 == (17796 ^ -17797)) {
                                          while (true) {
                                             long var36;
                                             int var10003 = (var36 = Ꮸ - (11468L ^ 125319208733337886L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                             if (Ꮸ != (11468L ^ 125319208733337886L)) {
                                                if (var10003 == (22825 ^ -22826)) {
                                                   while (true) {
                                                      long var37;
                                                      int var10002 = (var37 = Ꮸ - (27805L ^ -2295877064229506899L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                                      if (Ꮸ != (27805L ^ -2295877064229506899L)) {
                                                         if (var10002 == (20736 ^ -20737)) {
                                                            byte[] var4 = sevgrzvmbu.substring(
                                                                  var3,
                                                                  var3
                                                                     + (
                                                                        (var6 & (14816 ^ 14623)) << (2258 ^ 2250)
                                                                           | (var9 & 1020 >>> "\u0000\u0000".length())
                                                                              << (
                                                                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                       .length()
                                                                                    >>> "\u0000\u0000".length()
                                                                              )
                                                                           | (var10 & 1020 >>> "\u0000\u0000".length())
                                                                              << (
                                                                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                       .length()
                                                                                    >>> "\u0000\u0000".length()
                                                                              )
                                                                           | var11 & (8040 ^ 8087)
                                                                     )
                                                               )
                                                               .getBytes(var15);

                                                            for (int var5 = "".length() >>> "\u0000\u0000".length();
                                                               var5 < var4.length;
                                                               var5 += "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()
                                                            ) {
                                                               byte var16 = var4[var5];
                                                               int var19 = var5 % var2.length;
                                                               byte var18 = var2[var19];
                                                               int var17 = var16 ^ var18;
                                                               var4[var5] = (byte)var17;
                                                            }

                                                            long var24 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var24) {
                                                                  case 1581367763:
                                                                  default:
                                                                     String var8 = new String;
                                                                     long var29 = Ꮸ;

                                                                     while (true) {
                                                                        long var30;
                                                                        switch ((int)var29) {
                                                                           case -1624099983:
                                                                              var30 = 15732L ^ 4173638522842181573L;
                                                                              break;
                                                                           case -1094648169:
                                                                              var30 = 27606L ^ 1401296136803729507L;
                                                                              break;
                                                                           case 1581367763:
                                                                           default:
                                                                              long var32 = Ꮸ;

                                                                              while (true) {
                                                                                 long var33;
                                                                                 switch ((int)var32) {
                                                                                    case -756969595:
                                                                                       var33 = 26499L ^ -8476989542219805544L;
                                                                                       break;
                                                                                    case 1581367763:
                                                                                    default:
                                                                                       var8./* $VF: Unable to resugar constructor */<init>(
                                                                                          var4, StandardCharsets.UTF_16BE
                                                                                       );
                                                                                       return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
                                                                                    case 1895146854:
                                                                                       var33 = 3692L ^ 6986136333047262867L;
                                                                                 }

                                                                                 var32 = var33 / (18710L ^ 7752101955801017674L);
                                                                              }
                                                                        }

                                                                        var29 = var30 / (29393L ^ -7729585566121829631L);
                                                                     }
                                                                  case 1908955171:
                                                                     var24 = (23681L ^ -4156366178626611623L) / (25676L ^ -227491150074373590L);
                                                               }
                                                            }
                                                         }

                                                         var10002 = -898862852 >>> "\u0000\u0000".length();
                                                      }
                                                   }
                                                }

                                                var10003 = -1634219640 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       int var23 = 9798 ^ 1045990162;
                                    }
                                 }
                              }

                              int var21 = 20234 ^ -292370094;
                           }
                        }
                  }

                  var10001 /= 27906L ^ -3436565790241617313L;
               }
         }

         var10001 /= 16033L ^ -7812813957175122064L;
      }
   }

   private static void registerCommand() {
      int var3 = 4351 ^ 1363172704 ^ 168390068 >>> "\u0000\u0000".length() ^ 1669929104 >>> "\u0000\u0000".length();
      var3 = 4114 ^ 1174222701 ^ var3;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -2031157479:
               var10000 = 21578L ^ -780560600767843368L;
               break;
            case -1255160316:
               var10000 = 6848L ^ -2549322715138491602L;
               break;
            case 1581367763:
            default:
               Event var6 = ClientCommandRegistrationCallback.EVENT;

               while (true) {
                  long var11;
                  int var10001 = (var11 = Ꮸ - (10097L ^ -1430954856946999354L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                  if (Ꮸ != (10097L ^ -1430954856946999354L)) {
                     if (var10001 == (19874 ^ -19875)) {
                        ClientCommandRegistrationCallback var9 = (var0, var1) -> {
                           int var5x = 16095 ^ 1542854147 ^ 359 ^ 35031813 ^ 1669929104 >>> "\u0000\u0000".length();
                           var5x = 13866 ^ 759886695 ^ var5x;
                           var5x = 23990 ^ 1541805997 ^ var5x;
                           var5x = 1571306064 >>> "\u0000\u0000".length() ^ var5x;
                           long var10001x = Ꮸ;

                           while (true) {
                              switch ((int)var10001x) {
                                 case -1660061893:
                                    var10001x = 11568L ^ -5337641419168113201L;
                                    break;
                                 case -508208451:
                                    var10001x = 6652L ^ 9154122261394957991L;
                                    break;
                                 case 1581367763:
                                 default:
                                    while (true) {
                                       long var20;
                                       int var10003 = (var20 = Ꮸ - (30352L ^ 4625634508674137402L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                       if (Ꮸ != (30352L ^ 4625634508674137402L)) {
                                          if (var10003 == (996 ^ -997)) {
                                             while (true) {
                                                long var21;
                                                int var10002x = (var21 = Ꮸ - (5196L ^ -7569006615479908390L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                                                if (Ꮸ != (5196L ^ -7569006615479908390L)) {
                                                   if (var10002x == (16198 ^ 16199)) {
                                                      while (true) {
                                                         long var22;
                                                         var10002x = (var22 = Ꮸ - (14936L ^ -1170252335241257439L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                                         if (Ꮸ != (14936L ^ -1170252335241257439L)) {
                                                            if (var10002x == (19460 ^ -19461)) {
                                                               Command var14 = var0x -> {
                                                                  int var3x = 30722
                                                                     ^ 114503431
                                                                     ^ 1963815244 >>> "\u0000\u0000".length()
                                                                     ^ 1669929104 >>> "\u0000\u0000".length();
                                                                  var3x = 32094 ^ 1801639581 ^ var3x;

                                                                  while (true) {
                                                                     long var9xx;
                                                                     int var10000x = (var9xx = Ꮸ - (25353L ^ -197694374919880780L)) == 0L
                                                                        ? 0
                                                                        : (var9xx < 0L ? -1 : 1);
                                                                     if (Ꮸ != (25353L ^ -197694374919880780L)) {
                                                                        if (var10000x == (1696 ^ -1697)) {
                                                                           while (true) {
                                                                              long var10x;
                                                                              int var10001xx = (var10x = Ꮸ - (12979L ^ -2585331507199416780L)) == 0L
                                                                                 ? 0
                                                                                 : (var10x < 0L ? -1 : 1);
                                                                              if (Ꮸ != (12979L ^ -2585331507199416780L)) {
                                                                                 if (var10001xx == (12396 ^ -12397)) {
                                                                                    while (true) {
                                                                                       long var11xx;
                                                                                       int var10002xx = (var11xx = Ꮸ - (4799L ^ -4107013571001546387L)) == 0L
                                                                                          ? 0
                                                                                          : (var11xx < 0L ? -1 : 1);
                                                                                       if (Ꮸ != (4799L ^ -4107013571001546387L)) {
                                                                                          if (var10002xx
                                                                                             == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()
                                                                                             )
                                                                                           {
                                                                                             class_310.method_1551()
                                                                                                .execute(
                                                                                                   () -> {
                                                                                                      int var3xx = 24052
                                                                                                         ^ 2147016575
                                                                                                         ^ 26456
                                                                                                         ^ 526791491
                                                                                                         ^ 23809
                                                                                                         ^ 417471269;
                                                                                                      var3xx = 5466 ^ 353547361 ^ var3xx;

                                                                                                      while (true) {
                                                                                                         long var6xxx;
                                                                                                         int var10001xxx = (
                                                                                                                  var6xxx = Ꮸ
                                                                                                                     - (17748L ^ -6443459535627679201L)
                                                                                                               )
                                                                                                               == 0L
                                                                                                            ? 0
                                                                                                            : (var6xxx < 0L ? -1 : 1);
                                                                                                         if (Ꮸ != (17748L ^ -6443459535627679201L)) {
                                                                                                            if (var10001xxx
                                                                                                               == "\u0000\u0000\u0000\u0000".length()
                                                                                                                  >>> "\u0000\u0000".length()) {
                                                                                                               SoundifyClient.openConfig(null);
                                                                                                               return;
                                                                                                            }

                                                                                                            var10001xxx = 7375 ^ -1065025295;
                                                                                                         }
                                                                                                      }
                                                                                                   }
                                                                                                );
                                                                                             var3x = 1380 ^ 2067711984 ^ var3x;
                                                                                             return 22049 ^ 22048;
                                                                                          }

                                                                                          var10002xx = 30475 ^ -1302435063;
                                                                                       }
                                                                                    }
                                                                                 }

                                                                                 var10001xx = 25835 ^ -1868242898;
                                                                              }
                                                                           }
                                                                        }

                                                                        var10000x = 2004 ^ -1320044983;
                                                                     }
                                                                  }
                                                               };
                                                               long var18 = Ꮸ;

                                                               while (true) {
                                                                  long var19;
                                                                  switch ((int)var18) {
                                                                     case -1423461166:
                                                                        var19 = 12013L ^ 7368265129480118745L;
                                                                        break;
                                                                     case 333227388:
                                                                        var19 = 8999348270011892716L >>> "\u0000\u0000".length();
                                                                        break;
                                                                     case 1581367763:
                                                                     default:
                                                                        while (true) {
                                                                           long var23;
                                                                           var10002x = (var23 = Ꮸ - (3579L ^ 9027419256859263144L)) == 0L
                                                                              ? 0
                                                                              : (var23 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (3579L ^ 9027419256859263144L)) {
                                                                              if (var10002x == (13310 ^ -13311)) {
                                                                                 LiteralCommandNode var2 = var0.register(
                                                                                    (LiteralArgumentBuilder)LiteralArgumentBuilder.literal(
                                                                                          yyhqdugcgd(clbdjrnqsftbrod(), var5x)
                                                                                       )
                                                                                       .executes(var14)
                                                                                 );
                                                                                 return;
                                                                              }

                                                                              var10002x = 31603 ^ -1101831433;
                                                                           }
                                                                        }
                                                                  }

                                                                  var18 = var19 / (12440L ^ 4740608153588387994L);
                                                               }
                                                            }

                                                            var10002x = 7443 ^ -1271829;
                                                         }
                                                      }
                                                   }

                                                   var10002x = 25657 ^ -105764423;
                                                }
                                             }
                                          }

                                          var10003 = 12148 ^ 1875285128;
                                       }
                                    }
                                 case 1607043363:
                                    var10001x = 8059L ^ -2513226693447517614L;
                              }

                              var10001x /= 22579L ^ -2848158053961202131L;
                           }
                        };
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case -2107175763:
                                 var10002 = 32663L ^ 4560372717120051375L;
                                 break;
                              case -535441928:
                                 var10002 = 15364L ^ 5571908914338890518L;
                                 break;
                              case 1581367763:
                              default:
                                 var6.register(var9);
                                 var3 = -650424704 >>> "\u0000\u0000".length() ^ var3;
                                 return;
                              case 1989066880:
                                 var10002 = 28288L ^ 7638714210818506395L;
                           }

                           var10002 /= 12911L ^ 6463545191919169216L;
                        }
                     }

                     var10001 = 11811 ^ 350291434;
                  }
               }
         }

         var10000 /= 25178L ^ 2244120880080491754L;
      }
   }

   private static void initializeSoundRegistries() {
      int var3 = 3735 ^ 1616714469 ^ 10461 ^ 756862011 ^ 18424 ^ 417464796;
      var3 = 21738 ^ 1637032893 ^ var3;
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1533651948:
               var10000 = 14770L ^ 6534577803253462269L;
               break;
            case 807317817:
               var10000 = 10960L ^ -993593924460602231L;
               break;
            case 936025866:
               var10000 = 29354L ^ -6491160100393892638L;
               break;
            case 1581367763:
            default:
               CustomSounds.initialize();
               var3 = 10900 ^ 1050684148 ^ var3;
               var10000 = Ꮸ;

               while (true) {
                  switch ((int)var10000) {
                     case 1581367763:
                     default:
                        ReplacementEventRegistry.initialize();
                        var3 = 22088 ^ 444012785 ^ var3;

                        while (true) {
                           long var15;
                           int var10 = (var15 = Ꮸ - (24543L ^ 1774901730703887060L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                           if (Ꮸ != (24543L ^ 1774901730703887060L)) {
                              if (var10 == (23889 ^ -23890)) {
                                 BlockSoundTypes.initialize();
                                 var3 = -1132884388 >>> "\u0000\u0000".length() ^ var3;
                                 var10000 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10000) {
                                       case -1981819204:
                                          var10000 = 7862L ^ -2683944122649865258L;
                                          break;
                                       case 1131065603:
                                          var10000 = 25729L ^ -5185865495255098391L;
                                          break;
                                       case 1581367763:
                                       default:
                                          CraftingSoundRegistry.init();
                                          var3 = 1477473880 >>> "\u0000\u0000".length() ^ var3;
                                          return;
                                       case 1711832065:
                                          var10000 = 25348L ^ -677993836959346444L;
                                    }

                                    var10000 /= 9057180606839567920L >>> "\u0000\u0000".length();
                                 }
                              }

                              int var11 = 8851 ^ -1442058451;
                           }
                        }
                     case 1994117980:
                        var10000 = (4378L ^ 7113809090929255649L) / (2280L ^ -3647796048267006699L);
                  }
               }
         }

         var10000 /= 22611L ^ -3361340690069768729L;
      }
   }

   private static void initializeSecurity() {
      int var3 = 24887 ^ 999379751 ^ 11011 ^ 1271016636 ^ 1669929104 >>> "\u0000\u0000".length();
      var3 = 26771220 >>> "\u0000\u0000".length() ^ var3;

      while (true) {
         long var16;
         int var10000 = (var16 = Ꮸ - (-5592870356611120256L >>> "\u0000\u0000".length())) == 0L ? 0 : (var16 < 0L ? -1 : 1);
         if (var10000 != 0) {
            if (var10000 == (3696 ^ -3697)) {
               while (true) {
                  long var17;
                  int var10001 = (var17 = Ꮸ - (14446L ^ -1980664225550334698L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                  if (Ꮸ != (14446L ^ -1980664225550334698L)) {
                     if (var10001 == (2512 ^ -2513)) {
                        while (true) {
                           long var18;
                           var10001 = (var18 = Ꮸ - (22337L ^ -2387511466332467105L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                           if (Ꮸ != (22337L ^ -2387511466332467105L)) {
                              if (var10001 == (22535 ^ -22536)) {
                                 Path var8 = class_310.method_1551().field_1697.toPath();
                                 long var14 = Ꮸ;

                                 while (true) {
                                    long var15;
                                    switch ((int)var14) {
                                       case -640385790:
                                          var15 = 720L ^ -1915355994598659370L;
                                          break;
                                       case 38406187:
                                          var15 = 3437L ^ 7493783154332184945L;
                                          break;
                                       case 1312583960:
                                          var15 = 1917150294905641944L >>> "\u0000\u0000".length();
                                          break;
                                       case 1581367763:
                                       default:
                                          LoginStateManager.initialize(var8);
                                          var3 = 22021 ^ 1853483941 ^ var3;

                                          while (true) {
                                             long var19;
                                             var10000 = (var19 = Ꮸ - (23681L ^ -6035040181070770616L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                             if (Ꮸ != (23681L ^ -6035040181070770616L)) {
                                                if (var10000 == (12215 ^ 12214)) {
                                                   SecurityEventHandler.register();
                                                   var3 = 7911 ^ 201088635 ^ var3;
                                                   return;
                                                }

                                                var10000 = 1501880456 >>> "\u0000\u0000".length();
                                             }
                                          }
                                    }

                                    var14 = var15 / (28719L ^ 5376162331592176945L);
                                 }
                              }

                              var10001 = -589006996 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     var10001 = 1323366244 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10000 = 31283 ^ 898094022;
         }
      }
   }
}
