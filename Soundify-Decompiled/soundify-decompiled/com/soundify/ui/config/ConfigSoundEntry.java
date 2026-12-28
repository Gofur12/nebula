package com.soundify.ui.config;

import com.soundify.config.SoundifyConfig;
import com.soundify.security.NetworkUtils;
import com.soundify.sound.catalog.CustomSounds;
import java.lang.runtime.ObjectMethods;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_3414;

public record ConfigSoundEntry(String id, String label, String searchText, class_3414 previewSound, String sourcePath, boolean previewOnly) {
   private transient int hJS5mzmo5k;
   static long Ꮸ;
   private static String igtacarhvk;
   private static int Fu67o3sdvO;

   public boolean isEdited(int var1) {
      int var4 = -1681991616 >>> "\u0000\u0000".length() ^ 10115 ^ 1901847898 ^ 9220 ^ 1105893927 ^ var1;
      var4 = 360 ^ 1668591106 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -666685395:
            default:
               var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -666685395:
                     default:
                        return CustomSounds.isEdited(this.id);
                     case -86962607:
                        var10001 = 8460L ^ 4273743431563460527L;
                        break;
                     case 1674008226:
                        var10001 = 32310L ^ 2681300958437818276L;
                  }

                  var10001 /= 31283L ^ 7743705179375654695L;
               }
            case -139225990:
               var10001 = 9210L ^ -5646504138148904545L;
               break;
            case 1566430977:
               var10001 = 25200L ^ 7957114000581073887L;
               break;
            case 1992619346:
               var10001 = 12070L ^ 7775236641870973863L;
         }

         var10001 /= 26828L ^ -3275494299512138172L;
      }
   }

   @Override
   public final String toString() {
      int var3 = 1396 ^ 353830912 ^ 2813 ^ 387858272 ^ 7736 ^ 1105895451;
      var3 = 19563 ^ 925140381 ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (16409L ^ -7054049603404558591L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (16409L ^ -7054049603404558591L)) {
            if (var10001 == (15674 ^ 15675)) {
               return ObjectMethods.bootstrap<"toString",ConfigSoundEntry,"id;label;searchText;previewSound;sourcePath;previewOnly",ConfigSoundEntry::id,ConfigSoundEntry::label,ConfigSoundEntry::searchText,ConfigSoundEntry::previewSound,ConfigSoundEntry::sourcePath,ConfigSoundEntry::previewOnly>(
                  this
               );
            }

            var10001 = 15629 ^ -1758408811;
         }
      }
   }

   private static int yxhtribgqundurlz(int var0, int var1) {
      return var0 ^ var1;
   }

   public int value(SoundifyConfig var1) {
      int var4 = -403168816 >>> "\u0000\u0000".length() ^ 18390 ^ 1992046192 ^ 24887 ^ 1105911572;
      var4 = 22820 ^ 1712782373 ^ var4;

      while (true) {
         long var9;
         int var10002 = (var9 = Ꮸ - (7093L ^ -6384821771676737333L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (7093L ^ -6384821771676737333L)) {
            if (var10002 == (13688 ^ 13689)) {
               long var7 = Ꮸ;

               while (true) {
                  long var8;
                  switch ((int)var7) {
                     case -1629637170:
                        var8 = 18305L ^ -6832182504135802994L;
                        break;
                     case -801280233:
                        var8 = 21552L ^ -4084506379407529813L;
                        break;
                     case -666685395:
                     default:
                        return var1.getVolume(this.id);
                     case -617440563:
                        var8 = 6506L ^ -2941978815833020926L;
                  }

                  var7 = var8 / (2950L ^ -4332320206571076598L);
               }
            }

            var10002 = 1036892360 >>> "\u0000\u0000".length();
         }
      }
   }

   public void setValue(SoundifyConfig var1, int var2) {
      int var5 = -1942813492 >>> "\u0000\u0000".length() ^ 15038 ^ 1277110718 ^ 29600 ^ 1105907075;
      var5 = 17403 ^ 1823952202 ^ var5;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1680071013:
               var10002 = 1549L ^ -6191596499516727574L;
               break;
            case -666685395:
            default:
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1814001481:
                        var10003 = (-1581095800573929428L >>> "\u0000\u0000".length()) / (19228L ^ 4321266121725835264L);
                        break;
                     case -666685395:
                     default:
                        var1.setVolume(this.id, var2);
                        var5 = 2090315980 >>> "\u0000\u0000".length() ^ var5;
                        return;
                  }
               }
            case -623898164:
               var10002 = 11426L ^ 2474518497379491497L;
         }

         var10002 /= 24446L ^ -6594668258709476913L;
      }
   }

   public boolean previewOnly(int var1) {
      int var4 = 22155 ^ 2004819570 ^ 20447 ^ 377097711 ^ 9187 ^ 1105894848 ^ var1;
      var4 = 10473 ^ 1087520868 ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (16721L ^ -8809433959908683270L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (16721L ^ -8809433959908683270L)) {
            if (var10001 == (22856 ^ 22857)) {
               return this.previewOnly;
            }

            var10001 = 31025 ^ 1476836602;
         }
      }
   }

   public static String ggxdvlwycx(byte[] var0, int var1) {
      while (true) {
         long var36;
         int var10001 = (var36 = Ꮸ - (10714L ^ 7208663568424777905L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
         if (Ꮸ != (10714L ^ 7208663568424777905L)) {
            if (var10001 == (25354 ^ -25355)) {
               String var10000 = Integer.toString(var1);
               long var28 = Ꮸ;

               while (true) {
                  switch ((int)var28) {
                     case -666685395:
                     default:
                        byte[] var2 = var10000.getBytes();
                        byte var6 = var0[28012 ^ 28012];
                        byte var9 = var0["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var10 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var11 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var7 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()];
                        byte var12 = var0[7156 ^ 7153];
                        byte var13 = var0[22533 ^ 22531];
                        byte var14 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        int var3 = (var7 & 1020 >>> "\u0000\u0000".length()) << (4513 ^ 4537)
                           | (var12 & (17527 ^ 17544)) << (20493 ^ 20509)
                           | (var13 & (2722 ^ 2653))
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | var14 & (30916 ^ 30779);

                        while (true) {
                           long var37;
                           int var20 = (var37 = Ꮸ - (3397294741601987548L >>> "\u0000\u0000".length())) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                           if (var20 != 0) {
                              if (var20 == (4404 ^ 4405)) {
                                 Charset var15 = StandardCharsets.UTF_16BE;

                                 while (true) {
                                    long var38;
                                    int var22 = (var38 = Ꮸ - (23339L ^ -5666817871493003757L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                    if (Ꮸ != (23339L ^ -5666817871493003757L)) {
                                       if (var22 == (7077 ^ 7076)) {
                                          var10000 = igtacarhvk;

                                          while (true) {
                                             long var39;
                                             int var10003 = (var39 = Ꮸ - (16013L ^ 4754267115297125924L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                             if (Ꮸ != (16013L ^ 4754267115297125924L)) {
                                                if (var10003 == (5567 ^ 5566)) {
                                                   while (true) {
                                                      long var40;
                                                      int var10002 = (var40 = Ꮸ - (6323L ^ 4682335704857975820L)) == 0L ? 0 : (var40 < 0L ? -1 : 1);
                                                      if (Ꮸ != (6323L ^ 4682335704857975820L)) {
                                                         if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            byte[] var4 = var10000.substring(
                                                                  var3,
                                                                  var3
                                                                     + (
                                                                        (var6 & (32204 ^ 32051)) << (5421 ^ 5429)
                                                                           | (var9 & (5359 ^ 5136))
                                                                              << (
                                                                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                       .length()
                                                                                    >>> "\u0000\u0000".length()
                                                                              )
                                                                           | (var10 & (25671 ^ 25784))
                                                                              << (
                                                                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                       .length()
                                                                                    >>> "\u0000\u0000".length()
                                                                              )
                                                                           | var11 & 1020 >>> "\u0000\u0000".length()
                                                                     )
                                                               )
                                                               .getBytes(var15);

                                                            for (int var5 = "".length() >>> "\u0000\u0000".length(); var5 < var4.length; var5 += 15061 ^ 15060) {
                                                               byte var16 = var4[var5];
                                                               int var19 = var5 % var2.length;
                                                               byte var18 = var2[var19];
                                                               int var17 = var16 ^ var18;
                                                               var4[var5] = (byte)var17;
                                                            }

                                                            long var25 = Ꮸ;

                                                            while (true) {
                                                               long var26;
                                                               switch ((int)var25) {
                                                                  case -924643117:
                                                                     var26 = -9033144979481764588L >>> "\u0000\u0000".length();
                                                                     break;
                                                                  case -666685395:
                                                                  default:
                                                                     String var8 = new String;

                                                                     while (true) {
                                                                        long var41;
                                                                        var10002 = (var41 = Ꮸ - (28220L ^ -5546080636939936180L)) == 0L
                                                                           ? 0
                                                                           : (var41 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (28220L ^ -5546080636939936180L)) {
                                                                           if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                              Charset var32 = StandardCharsets.UTF_16BE;

                                                                              while (true) {
                                                                                 long var42;
                                                                                 var10003 = (var42 = Ꮸ - (27704L ^ -2002555369804690341L)) == 0L
                                                                                    ? 0
                                                                                    : (var42 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (27704L ^ -2002555369804690341L)) {
                                                                                    if (var10003
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       var8./* $VF: Unable to resugar constructor */<init>(var4, var32);
                                                                                       return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
                                                                                    }

                                                                                    var10003 = 22531 ^ -1862916134;
                                                                                 }
                                                                              }
                                                                           }

                                                                           var10002 = 21994 ^ -1852489476;
                                                                        }
                                                                     }
                                                                  case 10457776:
                                                                     var26 = 26625L ^ 4850721678958442118L;
                                                                     break;
                                                                  case 1797952181:
                                                                     var26 = 4134037305132510888L >>> "\u0000\u0000".length();
                                                               }

                                                               var25 = var26 / (12306L ^ -816924028044159217L);
                                                            }
                                                         }

                                                         var10002 = 9602 ^ 421896443;
                                                      }
                                                   }
                                                }

                                                var10003 = 534158972 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       int var23 = -1717397288 >>> "\u0000\u0000".length();
                                    }
                                 }
                              }

                              int var21 = -49723808 >>> "\u0000\u0000".length();
                           }
                        }
                     case 1417880994:
                        var28 = (23805L ^ -5930608996138216711L) / (22834L ^ 6111099024948321192L);
                  }
               }
            }

            var10001 = 9543 ^ -1779095765;
         }
      }
   }

   static {
      while (true) {
         long var21;
         int var10000 = (var21 = Ꮸ - (15826L ^ -110386028989494323L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
         if (Ꮸ != (15826L ^ -110386028989494323L)) {
            if (var10000 == (15385 ^ 15384)) {
               byte[] var5 = psboykdhdsybgui();
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -666685395:
                     default:
                        ByteBuffer var6 = ByteBuffer.wrap(var5);
                        var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -666685395:
                              default:
                                 CharBuffer var7 = var6.asCharBuffer();
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1801563439:
                                          var10001 = (9227L ^ 7678022560858272460L) / (6627L ^ 8952867744425330988L);
                                          break;
                                       case -666685395:
                                       default:
                                          while (true) {
                                             long var22;
                                             int var14 = (var22 = Ꮸ - (26439L ^ -8696020290583857272L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                             if (Ꮸ != (26439L ^ -8696020290583857272L)) {
                                                if (var14 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   igtacarhvk = var7.toString();
                                                   long var8 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var8) {
                                                         case -1449434509:
                                                            var8 = (21198L ^ 8007035521843599240L) / (3169215123385676572L >>> "\u0000\u0000".length());
                                                            break;
                                                         case -666685395:
                                                         default:
                                                            Random var9 = new Random;
                                                            long var10002 = 5140638590677922504L >>> "\u0000\u0000".length();
                                                            long var10003 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10003) {
                                                                  case -763570926:
                                                                     var10003 = 13493L ^ -2802512970268658183L;
                                                                     break;
                                                                  case -666685395:
                                                                  default:
                                                                     var9./* $VF: Unable to resugar constructor */<init>(var10002);
                                                                     var10001 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10001) {
                                                                           case -666685395:
                                                                           default:
                                                                              int var3 = var9.nextInt();

                                                                              while (true) {
                                                                                 long var23;
                                                                                 int var18 = (var23 = Ꮸ - (14247L ^ 8369211941703076807L)) == 0L
                                                                                    ? 0
                                                                                    : (var23 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (14247L ^ 8369211941703076807L)) {
                                                                                    if (var18 == (6209 ^ -6210)) {
                                                                                       Fu67o3sdvO = 20971 ^ -374439604 ^ var3;
                                                                                       return;
                                                                                    }

                                                                                    int var19 = 7029 ^ -159661859;
                                                                                 }
                                                                              }
                                                                           case -515697653:
                                                                              var10001 = 1881L ^ -4943615528396695547L;
                                                                              break;
                                                                           case 1814166016:
                                                                              var10001 = 11525L ^ -9093049758931406089L;
                                                                        }

                                                                        var10001 /= 28070L ^ -3542995858412233654L;
                                                                     }
                                                                  case 624842445:
                                                                     var10003 = 10639L ^ -1689010994427353028L;
                                                               }

                                                               var10003 /= 9466L ^ -556871645018206450L;
                                                            }
                                                      }
                                                   }
                                                }

                                                int var15 = 1507162972 >>> "\u0000\u0000".length();
                                             }
                                          }
                                    }
                                 }
                              case -485153130:
                                 var10001 = -3751393544230379072L >>> "\u0000\u0000".length();
                                 break;
                              case 847400300:
                                 var10001 = 2371085459218787476L >>> "\u0000\u0000".length();
                           }

                           var10001 /= 21370L ^ 8069381597698992208L;
                        }
                     case 1575870978:
                        var10001 = 17493L ^ 5877596755445752306L;
                        break;
                     case 1610493212:
                        var10001 = 9285L ^ 8844794848467496127L;
                        break;
                     case 1796621523:
                        var10001 = -83547465882157760L >>> "\u0000\u0000".length();
                  }

                  var10001 /= 15354L ^ -3521408387781103559L;
               }
            }

            var10000 = 29856 ^ -312896489;
         }
      }
   }

   public class_3414 previewSound() {
      int var3 = -496792624 >>> "\u0000\u0000".length() ^ 17117 ^ 2114011259 ^ 11762 ^ 1105892305;
      var3 = 485410240 >>> "\u0000\u0000".length() ^ var3;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -715593820:
               var10001 = (11902L ^ 8457002247414878505L) / (31528L ^ -1408799495841895402L);
               break;
            case -666685395:
            default:
               return this.previewSound;
         }
      }
   }

   public boolean isNew(int var1) {
      int var4 = -473773044 >>> "\u0000\u0000".length() ^ 468325328 >>> "\u0000\u0000".length() ^ 30300 ^ 1105905791 ^ var1;
      var4 = 9069 ^ 1478256312 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2033650387:
               var10001 = 3267756196280922916L >>> "\u0000\u0000".length();
               break;
            case -1587988109:
               var10001 = 17058L ^ -367774380253963550L;
               break;
            case -666685395:
            default:
               while (true) {
                  long var9;
                  int var6 = (var9 = Ꮸ - (25453L ^ -5999240283610725237L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (Ꮸ != (25453L ^ -5999240283610725237L)) {
                     if (var6 == (18798 ^ 18799)) {
                        return CustomSounds.isNew(this.id);
                     }

                     int var7 = 730 ^ -3058111;
                  }
               }
         }

         var10001 /= 21104L ^ -103360186014772175L;
      }
   }

   public String sourcePath(int var1) {
      int var4 = 20058 ^ 1731850128 ^ 7442 ^ 837079335 ^ 31570 ^ 1105905009 ^ var1;
      var4 = 27874 ^ 1493320547 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -666685395:
            default:
               return this.sourcePath;
            case 1027050267:
               var10001 = (16366L ^ -6494734567555831901L) / (6796059185814838552L >>> "\u0000\u0000".length());
         }
      }
   }

   public String label(int var1) {
      int var4 = 8052 ^ 2127780403 ^ 24121 ^ 739926655 ^ 12388 ^ 1105890887 ^ var1;
      var4 = 19471 ^ 1357181389 ^ var4;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -782704122:
               var10001 = 22935L ^ -1284748742684897136L;
               break;
            case -666685395:
            default:
               return this.label;
            case 297112685:
               var10001 = 10231L ^ 7790513625268348252L;
         }

         var10001 /= 18821L ^ -8187442853419358559L;
      }
   }

   public String id() {
      int var3 = 17280 ^ 1044298370 ^ -1368141332 >>> "\u0000\u0000".length() ^ 12477 ^ 1105890974;
      var3 = 7696 ^ 1805938635 ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (5446636061869200360L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.id;
            }

            var10001 = 271 ^ 1798449181;
         }
      }
   }

   public String searchText(int var1) {
      int var4 = 1979 ^ 1383575467 ^ 16904 ^ 1626770279 ^ 25991 ^ 1105910692 ^ var1;
      var4 = 24843 ^ 1160608234 ^ var4;

      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (26127L ^ -2942777501261053519L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (26127L ^ -2942777501261053519L)) {
            if (var10001 == (20624 ^ 20625)) {
               return this.searchText;
            }

            var10001 = 15560 ^ -1469258421;
         }
      }
   }

   public ConfigSoundEntry(String id, String label, String searchText, class_3414 previewSound, String sourcePath, boolean previewOnly) {
      int var9 = 3706 ^ 1215413224 ^ 7572 ^ 1501647757;

      while (true) {
         long var33;
         int var10001 = (var33 = Ꮸ - (12186L ^ -4544287786359409715L)) == 0L ? 0 : (var33 < 0L ? -1 : 1);
         if (Ꮸ != (12186L ^ -4544287786359409715L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               super();

               while (true) {
                  long var34;
                  int var10002 = (var34 = Ꮸ - (19658L ^ -7899416346750838600L)) == 0L ? 0 : (var34 < 0L ? -1 : 1);
                  if (Ꮸ != (19658L ^ -7899416346750838600L)) {
                     if (var10002 == (8980 ^ 8981)) {
                        var9 = yxhtribgqundurlz(var9, 3136 ^ 1695306708);
                        int var10000 = 28720 ^ 1199986951;
                        var10001 = 2043686540 >>> "\u0000\u0000".length();
                        byte[] var11 = new byte[10444 ^ 10437];
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(30361 ^ -30405);
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(7042 ^ 7092);
                        var11["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
                        var11["".length() >>> "\u0000\u0000".length()] = (byte)(220 >>> "\u0000\u0000".length());
                        var11[29398 ^ 29396] = (byte)(212 >>> "\u0000\u0000".length());
                        var11[30450 ^ 30458] = (byte)(5075 ^ 5092);
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(14760 ^ 14750);
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(12367
                           ^ 12406);
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
                        var11["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(216 >>> "\u0000\u0000".length());

                        while (true) {
                           long var35;
                           int var10003 = (var35 = Ꮸ - (5328L ^ -3142875634790835641L)) == 0L ? 0 : (var35 < 0L ? -1 : 1);
                           if (Ꮸ != (5328L ^ -3142875634790835641L)) {
                              if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var9 = var10000 ^ var10001 ^ Integer.parseInt(new String(var11));

                                 while (true) {
                                    long var36;
                                    var10002 = (var36 = Ꮸ - (8509L ^ -8775760131806966870L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
                                    if (Ꮸ != (8509L ^ -8775760131806966870L)) {
                                       if (var10002 == (27920 ^ 27921)) {
                                          while (true) {
                                             long var37;
                                             var10002 = (var37 = Ꮸ - (12965L ^ -4291315943843761971L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                                             if (Ꮸ != (12965L ^ -4291315943843761971L)) {
                                                if (var10002 == (8362 ^ 8363)) {
                                                   this.hJS5mzmo5k = 20545 ^ 2016121529 ^ Fu67o3sdvO;
                                                   var9 = 24191 ^ 1589842559 ^ var9;

                                                   while (true) {
                                                      long var38;
                                                      var10002 = (var38 = Ꮸ - (12785L ^ 2955565220630047869L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                      if (Ꮸ != (12785L ^ 2955565220630047869L)) {
                                                         if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            this.id = id;

                                                            while (true) {
                                                               long var39;
                                                               var10002 = (var39 = Ꮸ - (14580L ^ 1355324440941944265L)) == 0L ? 0 : (var39 < 0L ? -1 : 1);
                                                               if (Ꮸ != (14580L ^ 1355324440941944265L)) {
                                                                  if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     this.label = label;
                                                                     long var26 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var26) {
                                                                           case -1914388875:
                                                                              var26 = (11927L ^ 4643298143346152612L) / (28215L ^ -2898292579344281391L);
                                                                              break;
                                                                           case -666685395:
                                                                           default:
                                                                              this.searchText = searchText;

                                                                              while (true) {
                                                                                 long var40;
                                                                                 var10002 = (var40 = Ꮸ - (11786L ^ -1232342038556591298L)) == 0L
                                                                                    ? 0
                                                                                    : (var40 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (11786L ^ -1232342038556591298L)) {
                                                                                    if (var10002 == (22283 ^ 22282)) {
                                                                                       this.previewSound = previewSound;
                                                                                       long var29 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var29) {
                                                                                             case -1517453930:
                                                                                                var29 = (13167L ^ 4836724871017353888L)
                                                                                                   / (5704L ^ -3108809008574388451L);
                                                                                                break;
                                                                                             case -666685395:
                                                                                             default:
                                                                                                this.sourcePath = sourcePath;
                                                                                                long var30 = Ꮸ;

                                                                                                while (true) {
                                                                                                   long var31;
                                                                                                   switch ((int)var30) {
                                                                                                      case -666685395:
                                                                                                      default:
                                                                                                         this.previewOnly = previewOnly;
                                                                                                         return;
                                                                                                      case -333201807:
                                                                                                         var31 = 18864L ^ -2234745678854472875L;
                                                                                                         break;
                                                                                                      case 210001265:
                                                                                                         var31 = 13057L ^ 5196358143961726812L;
                                                                                                         break;
                                                                                                      case 500949605:
                                                                                                         var31 = 31921L ^ 283014749998125026L;
                                                                                                   }

                                                                                                   var30 = var31 / (29593L ^ 7911183800389713928L);
                                                                                                }
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10002 = 923604960 >>> "\u0000\u0000".length();
                                                                                 }
                                                                              }
                                                                        }
                                                                     }
                                                                  }

                                                                  var10002 = 19951 ^ 1464506361;
                                                               }
                                                            }
                                                         }

                                                         var10002 = 731 ^ 1806657583;
                                                      }
                                                   }
                                                }

                                                var10002 = 28199 ^ -1141806123;
                                             }
                                          }
                                       }

                                       var10002 = 8600 ^ 1053534553;
                                    }
                                 }
                              }

                              var10003 = 11904 ^ -66619622;
                           }
                        }
                     }

                     var10002 = 26657 ^ 1246979814;
                  }
               }
            }

            var10001 = 27232 ^ -704117900;
         }
      }
   }

   public ConfigSoundEntry.ChangeKind changeKind(int var1) {
      int var4 = 1633 ^ 905808796 ^ 14253 ^ 2141338636 ^ 16789 ^ 1105919926 ^ var1;
      var4 = 272336976 >>> "\u0000\u0000".length() ^ var4;
      int var10001 = 16134 ^ 1430160383;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -666685395:
            default:
               if (this.isNew(var10001)) {
                  var4 = -616603344 >>> "\u0000\u0000".length() ^ var4;
                  long var15 = Ꮸ;

                  while (true) {
                     switch ((int)var15) {
                        case -666685395:
                        default:
                           return ConfigSoundEntry.ChangeKind.NEW;
                        case 601630263:
                           var15 = 7228L ^ 341598370529908957L;
                           break;
                        case 2070692136:
                           var15 = 12131L ^ -4907502727247207850L;
                     }

                     var15 /= 7866L ^ -2873404106325249552L;
                  }
               }

               while (true) {
                  long var22;
                  int var18 = (var22 = Ꮸ - (16106L ^ -2826766593568541893L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                  if (Ꮸ != (16106L ^ -2826766593568541893L)) {
                     if (var18 == (14779 ^ 14778)) {
                        var4 = yxhtribgqundurlz(var4, 4532 ^ 1737037618);

                        while (true) {
                           long var23;
                           int var20 = (var23 = Ꮸ - (3721L ^ 229635179574582526L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                           if (Ꮸ != (3721L ^ 229635179574582526L)) {
                              if (var20 == (32481 ^ 32480)) {
                                 if (this.isEdited(20676 ^ 1664135986)) {
                                    var4 = -1457558104 >>> "\u0000\u0000".length() ^ var4;
                                    long var10000 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10000) {
                                          case -984281073:
                                             var10000 = 15276L ^ -4100506145206302953L;
                                             break;
                                          case -666685395:
                                          default:
                                             ConfigSoundEntry.ChangeKind var2 = ConfigSoundEntry.ChangeKind.EDIT;
                                             var4 = 16900 ^ 1338133221 ^ var4;
                                             return var2;
                                          case -70354676:
                                             var10000 = 15804L ^ -1380833023272854838L;
                                             break;
                                          case 260856924:
                                             var10000 = -3383692239810206352L >>> "\u0000\u0000".length();
                                       }

                                       var10000 /= 1885L ^ -1991685596519983592L;
                                    }
                                 } else {
                                    var4 = 13844 ^ 2016988112 ^ var4;

                                    while (true) {
                                       long var24;
                                       int var13 = (var24 = Ꮸ - (-8795715311555237644L >>> "\u0000\u0000".length())) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                                       if (var13 != 0) {
                                          if (var13 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             ConfigSoundEntry.ChangeKind var25 = ConfigSoundEntry.ChangeKind.NONE;
                                             var4 = 1995749692 >>> "\u0000\u0000".length() ^ var4;
                                             return var25;
                                          }

                                          var13 = 6996 ^ 862879922;
                                       }
                                    }
                                 }
                              }

                              int var21 = 27204 ^ -508771388;
                           }
                        }
                     }

                     int var19 = 855182324 >>> "\u0000\u0000".length();
                  }
               }
            case 1638673052:
               var10002 = 2435L ^ -624161239295769072L;
               break;
            case 1906605651:
               var10002 = 18624L ^ -4530769204336046782L;
         }

         var10002 /= -3910456873760762084L >>> "\u0000\u0000".length();
      }
   }

   @Override
   public final int hashCode() {
      int var3 = 23751 ^ 936936449 ^ 30944 ^ 1298484563 ^ 16054 ^ 1105887381;
      var3 = 22351 ^ 898385694 ^ var3;

      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (1652L ^ -2232167505806383349L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (1652L ^ -2232167505806383349L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return ObjectMethods.bootstrap<"hashCode",ConfigSoundEntry,"id;label;searchText;previewSound;sourcePath;previewOnly",ConfigSoundEntry::id,ConfigSoundEntry::label,ConfigSoundEntry::searchText,ConfigSoundEntry::previewSound,ConfigSoundEntry::sourcePath,ConfigSoundEntry::previewOnly>(
                  this
               );
            }

            var10001 = 23138 ^ 260357857;
         }
      }
   }

   private static byte[] psboykdhdsybgui() {
      return new byte["".length() >>> "\u0000\u0000".length()];
   }

   @Override
   public final boolean equals(Object var1) {
      int var4 = 19856 ^ 1458071577 ^ 18318 ^ 1350865409 ^ 22434 ^ 1105914241;
      var4 = 3920 ^ 1981096110 ^ var4;

      while (true) {
         long var7;
         int var10002 = (var7 = Ꮸ - (553L ^ 5529219733894900324L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (553L ^ 5529219733894900324L)) {
            if (var10002 == (27017 ^ 27016)) {
               return ObjectMethods.bootstrap<"equals",ConfigSoundEntry,"id;label;searchText;previewSound;sourcePath;previewOnly",ConfigSoundEntry::id,ConfigSoundEntry::label,ConfigSoundEntry::searchText,ConfigSoundEntry::previewSound,ConfigSoundEntry::sourcePath,ConfigSoundEntry::previewOnly>(
                  this, var1
               );
            }

            var10002 = 27016 ^ -1041859060;
         }
      }
   }

   public enum ChangeKind {
      EDIT,
      NEW,
      NONE;

      public static long Ꮸ;

      // $VF: Failed to inline enum fields
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      static {
         int var10000 = 30252 ^ 1963495507;
         int var10001 = -1686485928 >>> "\u0000\u0000".length();
         byte[] var7 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(10972 ^ -10894);
         var7[1855 ^ 1852] = (byte)(11241 ^ 11229);
         var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());
         var7[19862 ^ 19863] = (byte)(192 >>> "\u0000\u0000".length());
         var7[22788 ^ 22787] = (byte)(200 >>> "\u0000\u0000".length());
         var7["".length() >>> "\u0000\u0000".length()] = (byte)(12877 ^ 12924);
         var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
            >>> "\u0000\u0000".length()] = (byte)(25138 ^ 25094);
         var7[32665 ^ 32657] = (byte)(28926 ^ 28870);
         var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(13482 ^ 13459);
         var7[20181 ^ 20179] = (byte)(224 >>> "\u0000\u0000".length());
         var7[14669 ^ 14665] = (byte)(24730 ^ 24738);
         String var10002 = new String(var7);
         long var10003 = Ꮸ;

         while (true) {
            switch ((int)var10003) {
               case -2123577678:
               default:
                  int var5 = var10000 ^ var10001 ^ Integer.parseInt(var10002);
                  var5 = 1499957684 >>> "\u0000\u0000".length() ^ var5;

                  while (true) {
                     long var55;
                     var10000 = (var55 = Ꮸ - (9165245170258271272L >>> "\u0000\u0000".length())) == 0L ? 0 : (var55 < 0L ? -1 : 1);
                     if (var10000 != 0) {
                        if (var10000 == (6301 ^ 6300)) {
                           ConfigSoundEntry.ChangeKind var0 = new ConfigSoundEntry.ChangeKind;

                           while (true) {
                              long var56;
                              var10001 = (var56 = Ꮸ - (2088L ^ 5105664530236619336L)) == 0L ? 0 : (var56 < 0L ? -1 : 1);
                              if (Ꮸ != (2088L ^ 5105664530236619336L)) {
                                 if (var10001 == (3534 ^ -3535)) {
                                    while (true) {
                                       long var57;
                                       int var34 = (var57 = Ꮸ - (23533L ^ 8657395876155534342L)) == 0L ? 0 : (var57 < 0L ? -1 : 1);
                                       if (Ꮸ != (23533L ^ 8657395876155534342L)) {
                                          if (var34 == (23616 ^ -23617)) {
                                             while (true) {
                                                long var58;
                                                int var10004 = (var58 = Ꮸ - (20686L ^ 8879682944148141818L)) == 0L ? 0 : (var58 < 0L ? -1 : 1);
                                                if (Ꮸ != (20686L ^ 8879682944148141818L)) {
                                                   if (var10004 == (14838 ^ -14839)) {
                                                      String var22 = tfncakfrvp(ilvbneufpmuhirx(), jrqrfdmeraxqdya(), var5);
                                                      int var36 = 15231 ^ 15231;
                                                      var10003 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10003) {
                                                            case -2123577678:
                                                            default:
                                                               var0./* $VF: Unable to resugar constructor */<init>();
                                                               long var23 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var23) {
                                                                     case -2123577678:
                                                                     default:
                                                                        NONE = var0;
                                                                        var5 = 21343 ^ 1405295882 ^ var5;
                                                                        long var14 = Ꮸ;

                                                                        while (true) {
                                                                           long var15;
                                                                           switch ((int)var14) {
                                                                              case -2123577678:
                                                                              default:
                                                                                 ConfigSoundEntry.ChangeKind var1 = new ConfigSoundEntry.ChangeKind;
                                                                                 long var24 = Ꮸ;

                                                                                 while (true) {
                                                                                    switch ((int)var24) {
                                                                                       case -2123577678:
                                                                                       default:
                                                                                          while (true) {
                                                                                             long var59;
                                                                                             int var37 = (
                                                                                                      var59 = Ꮸ
                                                                                                         - (6337584426051476412L >>> "\u0000\u0000".length())
                                                                                                   )
                                                                                                   == 0L
                                                                                                ? 0
                                                                                                : (var59 < 0L ? -1 : 1);
                                                                                             if (var37 != 0) {
                                                                                                if (var37 == (25090 ^ 25091)) {
                                                                                                   byte[] var39 = jrqrfdmeraxqdya();
                                                                                                   long var51 = Ꮸ;

                                                                                                   while (true) {
                                                                                                      long var52;
                                                                                                      switch ((int)var51) {
                                                                                                         case -2123577678:
                                                                                                         default:
                                                                                                            while (true) {
                                                                                                               long var60;
                                                                                                               int var46 = (
                                                                                                                        var60 = Ꮸ
                                                                                                                           - (25822L ^ 6024349161391653929L)
                                                                                                                     )
                                                                                                                     == 0L
                                                                                                                  ? 0
                                                                                                                  : (var60 < 0L ? -1 : 1);
                                                                                                               if (Ꮸ != (25822L ^ 6024349161391653929L)) {
                                                                                                                  if (var46 == (28155 ^ -28156)) {
                                                                                                                     var1./* $VF: Unable to resugar constructor */<init>(
                                                                                                                        
                                                                                                                     );

                                                                                                                     while (true) {
                                                                                                                        long var61;
                                                                                                                        var10001 = (
                                                                                                                                 var61 = Ꮸ
                                                                                                                                    - (
                                                                                                                                       14685L
                                                                                                                                          ^ -1787881108612090070L
                                                                                                                                    )
                                                                                                                              )
                                                                                                                              == 0L
                                                                                                                           ? 0
                                                                                                                           : (var61 < 0L ? -1 : 1);
                                                                                                                        if (Ꮸ
                                                                                                                           != (14685L ^ -1787881108612090070L)) {
                                                                                                                           if (var10001 == (3078 ^ 3079)) {
                                                                                                                              NEW = var1;
                                                                                                                              var5 = 8338 ^ 1833139318 ^ var5;

                                                                                                                              while (true) {
                                                                                                                                 long var62;
                                                                                                                                 var10000 = (
                                                                                                                                          var62 = Ꮸ
                                                                                                                                             - (
                                                                                                                                                4121L
                                                                                                                                                   ^ 7832313646159549531L
                                                                                                                                             )
                                                                                                                                       )
                                                                                                                                       == 0L
                                                                                                                                    ? 0
                                                                                                                                    : (var62 < 0L ? -1 : 1);
                                                                                                                                 if (Ꮸ
                                                                                                                                    != (
                                                                                                                                       4121L
                                                                                                                                          ^ 7832313646159549531L
                                                                                                                                    )) {
                                                                                                                                    if (var10000
                                                                                                                                       == (3777 ^ -3778)) {
                                                                                                                                       ConfigSoundEntry.ChangeKind var2 = new ConfigSoundEntry.ChangeKind;

                                                                                                                                       while (true) {
                                                                                                                                          long var63;
                                                                                                                                          var10001 = (
                                                                                                                                                   var63 = Ꮸ
                                                                                                                                                      - (
                                                                                                                                                         17463L
                                                                                                                                                            ^ -3932105319555281231L
                                                                                                                                                      )
                                                                                                                                                )
                                                                                                                                                == 0L
                                                                                                                                             ? 0
                                                                                                                                             : (
                                                                                                                                                var63 < 0L
                                                                                                                                                   ? -1
                                                                                                                                                   : 1
                                                                                                                                             );
                                                                                                                                          if (Ꮸ
                                                                                                                                             != (
                                                                                                                                                17463L
                                                                                                                                                   ^ -3932105319555281231L
                                                                                                                                             )) {
                                                                                                                                             if (var10001
                                                                                                                                                == "\u0000\u0000\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                      .length()
                                                                                                                                                )
                                                                                                                                              {
                                                                                                                                                while (true) {
                                                                                                                                                   long var64;
                                                                                                                                                   int var40 = (
                                                                                                                                                            var64 = Ꮸ
                                                                                                                                                               - (
                                                                                                                                                                  18214L
                                                                                                                                                                     ^ 6756451499313384994L
                                                                                                                                                               )
                                                                                                                                                         )
                                                                                                                                                         == 0L
                                                                                                                                                      ? 0
                                                                                                                                                      : (
                                                                                                                                                         var64
                                                                                                                                                               < 0L
                                                                                                                                                            ? -1
                                                                                                                                                            : 1
                                                                                                                                                      );
                                                                                                                                                   if (Ꮸ
                                                                                                                                                      != (
                                                                                                                                                         18214L
                                                                                                                                                            ^ 6756451499313384994L
                                                                                                                                                      )) {
                                                                                                                                                      if (var40
                                                                                                                                                         == (
                                                                                                                                                            21844
                                                                                                                                                               ^ -21845
                                                                                                                                                         )) {
                                                                                                                                                         while (true) {
                                                                                                                                                            long var65;
                                                                                                                                                            var10004 = (
                                                                                                                                                                     var65 = Ꮸ
                                                                                                                                                                        - (
                                                                                                                                                                           10491L
                                                                                                                                                                              ^ -3640481201170875898L
                                                                                                                                                                        )
                                                                                                                                                                  )
                                                                                                                                                                  == 0L
                                                                                                                                                               ? 0
                                                                                                                                                               : (
                                                                                                                                                                  var65
                                                                                                                                                                        < 0L
                                                                                                                                                                     ? -1
                                                                                                                                                                     : 1
                                                                                                                                                               );
                                                                                                                                                            if (Ꮸ
                                                                                                                                                               != (
                                                                                                                                                                  10491L
                                                                                                                                                                     ^ -3640481201170875898L
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               if (var10004
                                                                                                                                                                  == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                        .length()
                                                                                                                                                                     >>> "\u0000\u0000"
                                                                                                                                                                        .length()
                                                                                                                                                                  )
                                                                                                                                                                {
                                                                                                                                                                  String var29 = tfncakfrvp(
                                                                                                                                                                     flfqyjzamavmkzl(),
                                                                                                                                                                     jrqrfdmeraxqdya(),
                                                                                                                                                                     var5
                                                                                                                                                                  );
                                                                                                                                                                  int var42 = "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                        .length()
                                                                                                                                                                     >>> "\u0000\u0000"
                                                                                                                                                                        .length();
                                                                                                                                                                  var10003 = Ꮸ;

                                                                                                                                                                  while (true) {
                                                                                                                                                                     switch ((int)var10003) {
                                                                                                                                                                        case -2123577678:
                                                                                                                                                                        default:
                                                                                                                                                                           var2./* $VF: Unable to resugar constructor */<init>(
                                                                                                                                                                              
                                                                                                                                                                           );
                                                                                                                                                                           long var30 = Ꮸ;

                                                                                                                                                                           while (true) {
                                                                                                                                                                              long var31;
                                                                                                                                                                              switch ((int)var30) {
                                                                                                                                                                                 case -2123577678:
                                                                                                                                                                                 default:
                                                                                                                                                                                    EDIT = var2;
                                                                                                                                                                                    var5 = 20479
                                                                                                                                                                                       ^ 1106788260
                                                                                                                                                                                       ^ var5;
                                                                                                                                                                                    long var18 = Ꮸ;

                                                                                                                                                                                    while (true) {
                                                                                                                                                                                       long var19;
                                                                                                                                                                                       switch ((int)var18) {
                                                                                                                                                                                          case -2123577678:
                                                                                                                                                                                          default:
                                                                                                                                                                                             while (true) {
                                                                                                                                                                                                long var66;
                                                                                                                                                                                                var10001 = (
                                                                                                                                                                                                         var66 = Ꮸ
                                                                                                                                                                                                            - (
                                                                                                                                                                                                               3550L
                                                                                                                                                                                                                  ^ -3595516539123625445L
                                                                                                                                                                                                            )
                                                                                                                                                                                                      )
                                                                                                                                                                                                      == 0L
                                                                                                                                                                                                   ? 0
                                                                                                                                                                                                   : (
                                                                                                                                                                                                      var66
                                                                                                                                                                                                            < 0L
                                                                                                                                                                                                         ? -1
                                                                                                                                                                                                         : 1
                                                                                                                                                                                                   );
                                                                                                                                                                                                if (Ꮸ
                                                                                                                                                                                                   != (
                                                                                                                                                                                                      3550L
                                                                                                                                                                                                         ^ -3595516539123625445L
                                                                                                                                                                                                   )
                                                                                                                                                                                                   )
                                                                                                                                                                                                 {
                                                                                                                                                                                                   if (var10001
                                                                                                                                                                                                      == (
                                                                                                                                                                                                         6490
                                                                                                                                                                                                            ^ 6491
                                                                                                                                                                                                      )
                                                                                                                                                                                                      )
                                                                                                                                                                                                    {
                                                                                                                                                                                                      return;
                                                                                                                                                                                                   }

                                                                                                                                                                                                   var10001 = 30194
                                                                                                                                                                                                      ^ 1027380398;
                                                                                                                                                                                                }
                                                                                                                                                                                             }
                                                                                                                                                                                          case -408250127:
                                                                                                                                                                                             var19 = 26835L
                                                                                                                                                                                                ^ 9078862150342212604L;
                                                                                                                                                                                             break;
                                                                                                                                                                                          case 1059644786:
                                                                                                                                                                                             var19 = 17592L
                                                                                                                                                                                                ^ 4105583299236615835L;
                                                                                                                                                                                             break;
                                                                                                                                                                                          case 1988599341:
                                                                                                                                                                                             var19 = 3885L
                                                                                                                                                                                                ^ -5318638774303406059L;
                                                                                                                                                                                       }

                                                                                                                                                                                       var18 = var19
                                                                                                                                                                                          / (
                                                                                                                                                                                             31194L
                                                                                                                                                                                                ^ 7686112085394838236L
                                                                                                                                                                                          );
                                                                                                                                                                                    }
                                                                                                                                                                                 case -882572027:
                                                                                                                                                                                    var31 = 31240L
                                                                                                                                                                                       ^ -3785429039574458524L;
                                                                                                                                                                                    break;
                                                                                                                                                                                 case 304802693:
                                                                                                                                                                                    var31 = 32146L
                                                                                                                                                                                       ^ -5874816159162439298L;
                                                                                                                                                                                    break;
                                                                                                                                                                                 case 1248158893:
                                                                                                                                                                                    var31 = 27528L
                                                                                                                                                                                       ^ 8964058169012182830L;
                                                                                                                                                                              }

                                                                                                                                                                              var30 = var31
                                                                                                                                                                                 / (
                                                                                                                                                                                    25309L
                                                                                                                                                                                       ^ -8640780820053014376L
                                                                                                                                                                                 );
                                                                                                                                                                           }
                                                                                                                                                                        case -1226199028:
                                                                                                                                                                           var10003 = 7819L
                                                                                                                                                                              ^ -1864073127060781285L;
                                                                                                                                                                           break;
                                                                                                                                                                        case -381968613:
                                                                                                                                                                           var10003 = 25507L
                                                                                                                                                                              ^ 7477153039869835753L;
                                                                                                                                                                     }

                                                                                                                                                                     var10003 /= 28440L
                                                                                                                                                                        ^ 1402973174938447973L;
                                                                                                                                                                  }
                                                                                                                                                               }

                                                                                                                                                               var10004 = 18535
                                                                                                                                                                  ^ 2023278191;
                                                                                                                                                            }
                                                                                                                                                         }
                                                                                                                                                      }

                                                                                                                                                      int var41 = -521446004
                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                            .length();
                                                                                                                                                   }
                                                                                                                                                }
                                                                                                                                             }

                                                                                                                                             var10001 = 31030
                                                                                                                                                ^ -1421236368;
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                    }

                                                                                                                                    var10000 = 7393
                                                                                                                                       ^ -1101032881;
                                                                                                                                 }
                                                                                                                              }
                                                                                                                           }

                                                                                                                           var10001 = 30852 ^ -1113645725;
                                                                                                                        }
                                                                                                                     }
                                                                                                                  }

                                                                                                                  int var47 = 30275 ^ -1917571201;
                                                                                                               }
                                                                                                            }
                                                                                                         case 207390310:
                                                                                                            var52 = 16098L ^ 5940361018478827732L;
                                                                                                            break;
                                                                                                         case 487843846:
                                                                                                            var52 = 11072L ^ -2976684814216247161L;
                                                                                                            break;
                                                                                                         case 836293663:
                                                                                                            var52 = 28121L ^ -4794870685546476137L;
                                                                                                      }

                                                                                                      var51 = var52 / (21474L ^ -1037836075123734820L);
                                                                                                   }
                                                                                                }

                                                                                                int var38 = 12790 ^ -2028223721;
                                                                                             }
                                                                                          }
                                                                                       case 169990048:
                                                                                          var24 = (13133L ^ -5015552504121583736L)
                                                                                             / (23365L ^ -4406017199062982705L);
                                                                                    }
                                                                                 }
                                                                              case -2078808004:
                                                                                 var15 = 22930L ^ -6065595634855206898L;
                                                                                 break;
                                                                              case 975505406:
                                                                                 var15 = 27978L ^ 8987067851795359136L;
                                                                           }

                                                                           var14 = var15 / (6454L ^ 8678890662625812011L);
                                                                        }
                                                                     case -612787972:
                                                                        var23 = (8957L ^ -4957041663835923661L) / (19646L ^ -7821282460188433058L);
                                                                  }
                                                               }
                                                            case -1832760689:
                                                               var10003 = 21913L ^ -6421171910899313469L;
                                                               break;
                                                            case -496089335:
                                                               var10003 = 14444L ^ 5847787873333707783L;
                                                               break;
                                                            case -97174985:
                                                               var10003 = 11835L ^ -2713939879272605356L;
                                                         }

                                                         var10003 /= 3934L ^ -1872409592383646631L;
                                                      }
                                                   }

                                                   var10004 = 754205484 >>> "\u0000\u0000".length();
                                                }
                                             }
                                          }

                                          int var35 = 11695 ^ -1181976512;
                                       }
                                    }
                                 }

                                 var10001 = 1144 ^ 1642551306;
                              }
                           }
                        }

                        var10000 = 23950 ^ 1582465496;
                     }
                  }
               case -2019475109:
                  var10003 = 28909L ^ 2211839304917737465L;
                  break;
               case -1217734838:
                  var10003 = 20572L ^ 5815201224516676272L;
                  break;
               case 221778720:
                  var10003 = 18324L ^ -3184102010989360883L;
            }

            var10003 /= 27577L ^ -6511875471016208601L;
         }
      }

      public static String tfncakfrvp(byte[] var0, byte[] var1, int var2) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -2123577678:
               default:
                  while (true) {
                     long var18;
                     int var15 = (var18 = Ꮸ - (9067L ^ 7899674552500833745L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                     if (Ꮸ != (9067L ^ 7899674552500833745L)) {
                        if (var15
                           == (
                              "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                    .length()
                                 ^ -113
                           )) {
                           byte[] var3 = Integer.toString(var2).getBytes();

                           for (int var4 = "".length() >>> "\u0000\u0000".length(); var4 < var0.length; var4 += 15560 ^ 15561) {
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
                              long var19;
                              int var10000 = (var19 = Ꮸ - (7983L ^ -8691077564871904898L)) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                              if (Ꮸ != (7983L ^ -8691077564871904898L)) {
                                 if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    String var5 = new String;
                                    long var10002 = Ꮸ;

                                    while (true) {
                                       switch ((int)var10002) {
                                          case -2123577678:
                                          default:
                                             long var10003 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10003) {
                                                   case -2123577678:
                                                   default:
                                                      var5./* $VF: Unable to resugar constructor */<init>(var0, StandardCharsets.UTF_16);
                                                      return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var5));
                                                   case -1421520050:
                                                      var10003 = 11064L ^ -406153122084380644L;
                                                      break;
                                                   case -320197799:
                                                      var10003 = 6290L ^ 8497138010235020133L;
                                                      break;
                                                   case 1537356590:
                                                      var10003 = -3478859062132511880L >>> "\u0000\u0000".length();
                                                }

                                                var10003 /= 21503L ^ -1682058993479191716L;
                                             }
                                          case 782996824:
                                             var10002 = (25224L ^ 2881657875257742499L) / (136L ^ 5364871864229838223L);
                                       }
                                    }
                                 }

                                 var10000 = 12202 ^ 1104675687;
                              }
                           }
                        }

                        int var16 = 16400 ^ -1086096725;
                     }
                  }
               case 1895919659:
                  var10001 = (20039L ^ -340058921839909774L) / (27585L ^ 6203176506633928595L);
            }
         }
      }

      private static int hfwnpyecrmkiidat(int var0, int var1) {
         return var1 ^ var0;
      }

      ChangeKind() {
         int var5 = -345495248 >>> "\u0000\u0000".length() ^ 21710 ^ 1961489372;

         while (true) {
            long var15;
            int var10003 = (var15 = Ꮸ - (19651L ^ 867769170105234648L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
            if (Ꮸ != (19651L ^ 867769170105234648L)) {
               if (var10003 == (1537 ^ 1536)) {
                  super(怀, 怀);
                  var5 = 19207 ^ 1259949597 ^ var5;
                  int var10000 = 917028976 >>> "\u0000\u0000".length();
                  int var10001 = 9302 ^ 1237496596;
                  byte[] var7 = new byte[15316 ^ 15326];
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(25081
                     ^ -25018);
                  var7[13923 ^ 13927] = (byte)(525 ^ 565);
                  var7["".length() >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(208
                     >>> "\u0000\u0000".length());
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                        .length()
                     >>> "\u0000\u0000".length()] = (byte)(30370 ^ 30352);
                  var7[17392 ^ 17393] = (byte)(15359 ^ 15311);
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                        .length()
                     >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(3073 ^ 3128);
                  var7[28681 ^ 28687] = (byte)(19779 ^ 19835);
                  var7[14566 ^ 14563] = (byte)(24994 ^ 24982);
                  var7["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                        .length()
                     >>> "\u0000\u0000".length()] = (byte)(200 >>> "\u0000\u0000".length());

                  while (true) {
                     long var16;
                     var10003 = (var16 = Ꮸ - (4142L ^ -4233730879142046578L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                     if (Ꮸ != (4142L ^ -4233730879142046578L)) {
                        if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var5 = var10000 ^ var10001 ^ Integer.parseInt(new String(var7));

                           while (true) {
                              long var17;
                              int var10002 = (var17 = Ꮸ - (13478L ^ -4692719501188643230L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                              if (Ꮸ != (13478L ^ -4692719501188643230L)) {
                                 if (var10002 == (32452 ^ 32453)) {
                                    var5 = hfwnpyecrmkiidat(var5, 16640 ^ 1225768193);
                                    return;
                                 }

                                 var10002 = 14267 ^ 1471053913;
                              }
                           }
                        }

                        var10003 = -1805911228 >>> "\u0000\u0000".length();
                     }
                  }
               }

               var10003 = 12000 ^ -986271972;
            }
         }
      }

      private static byte[] zusurxzbmrndlff() {
         byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var10000[11582 ^ 11582] = (byte)(592 ^ -599);
         var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(20256 ^ -20266);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(3702 ^ 3703);
         var10000[14106 ^ 14105] = (byte)(26553 ^ 26497);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(2051
            ^ 2091);
         var10000[30508 ^ 30505] = (byte)(2293 ^ 2242);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(31018 ^ 30998);
         var10000[29083 ^ 29084] = (byte)(29807 ^ 29774);
         return var10000;
      }

      private static byte[] ilvbneufpmuhirx() {
         byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var10000["".length() >>> "\u0000\u0000".length()] = (byte)(12125 ^ -12115);
         var10000[8246 ^ 8247] = (byte)(4470 ^ -4476);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(17287 ^ 17285);
         var10000[23380 ^ 23383] = (byte)(192 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(24115
            ^ 24093);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
            >>> "\u0000\u0000".length()] = (byte)(341 ^ 353);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(2498 ^ 2558);
         var10000[4134 ^ 4129] = (byte)(216 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(21964 ^ 22006);
         var10000[19249 ^ 19256] = (byte)(496 >>> "\u0000\u0000".length());
         return var10000;
      }

      private static byte[] flfqyjzamavmkzl() {
         byte[] var10000 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var10000["".length() >>> "\u0000\u0000".length()] = (byte)(14780 ^ -14771);
         var10000[18813 ^ 18812] = (byte)(18617 ^ -18612);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(8864 ^ 8879);
         var10000[26619 ^ 26616] = (byte)(4361 ^ 4411);
         var10000[19676 ^ 19672] = (byte)(160 >>> "\u0000\u0000".length());
         var10000[23155 ^ 23158] = (byte)(12698 ^ 12717);
         var10000[31290 ^ 31292] = (byte)(200 >>> "\u0000\u0000".length());
         var10000[7122 ^ 7125] = (byte)(192 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(204 >>> "\u0000\u0000".length());
         var10000[4018 ^ 4027] = (byte)(400 >>> "\u0000\u0000".length());
         return var10000;
      }

      private static byte[] jrqrfdmeraxqdya() {
         byte[] var10000 = new byte[144 >>> "\u0000\u0000".length()];
         var10000[4694 ^ 4694] = (byte)(216 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(28376 ^ 28389);
         var10000[6647 ^ 6645] = (byte)(220 >>> "\u0000\u0000".length());
         var10000[23369 ^ 23370] = (byte)(280 >>> "\u0000\u0000".length());
         var10000[29277 ^ 29273] = (byte)(26944 ^ 26973);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
            >>> "\u0000\u0000".length()] = (byte)(574 ^ 628);
         var10000[26789 ^ 26787] = (byte)(30989 ^ 30984);
         var10000[29229 ^ 29226] = (byte)(8079 ^ 8143);
         var10000[23536 ^ 23544] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
         var10000[27737 ^ 27728] = (byte)(29630 ^ 29623);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(11268 ^ 11337);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(252 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(29377 ^ 29432);
         var10000[30860 ^ 30849] = (byte)(14520 ^ 14476);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(8149 ^ 8181);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(136 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(255 ^ 173);
         var10000[28884 ^ 28869] = (byte)(28057 ^ 28099);
         var10000[16554 ^ 16568] = (byte)(10485 ^ 10436);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(24912 ^ 24877);
         var10000[15845 ^ 15857] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            ^ "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(304 >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(29566 ^ 29465);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(781 ^ 811);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(9115 ^ 9178);
         var10000[4274 ^ 4264] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length());
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(6058 ^ 6063);
         var10000["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(25155 ^ 25093);
         var10000[23037 ^ 23008] = (byte)(196 >>> "\u0000\u0000".length());
         var10000[1696 ^ 1726] = (byte)(28247 ^ 28204);
         var10000[6648 ^ 6631] = (byte)(320 >>> "\u0000\u0000".length());
         var10000[128 >>> "\u0000\u0000".length()] = (byte)(9413 ^ 9447);
         var10000[11907 ^ 11938] = (byte)(11152 ^ 11206);
         var10000[136 >>> "\u0000\u0000".length()] = (byte)(22671 ^ 22756);
         var10000[140 >>> "\u0000\u0000".length()] = (byte)(284 >>> "\u0000\u0000".length());
         return var10000;
      }
   }
}
