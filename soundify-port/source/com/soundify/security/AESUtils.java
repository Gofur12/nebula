package com.soundify.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public final class AESUtils {
   private static long Ꮸ;

   public static String decrypt(String var0, String var1) {
      try {
         byte[] var4 = new byte[5568 ^ 5588];
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(24642 ^ 24590);
         var4[21682 ^ 21692] = (byte)(388 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(440 >>> "\u0000\u0000".length());
         var4[971 ^ 987] = (byte)(400 >>> "\u0000\u0000".length());
         var4[25207 ^ 25202] = (byte)(268 >>> "\u0000\u0000".length());
         var4[163 ^ 163] = (byte)(20263 ^ 20326);
         var4[10135 ^ 10141] = (byte)(268 >>> "\u0000\u0000".length());
         var4[13809 ^ 13794] = (byte)(412 >>> "\u0000\u0000".length());
         var4[15959 ^ 15957] = (byte)(19331 ^ 19408);
         var4[595 ^ 607] = (byte)(212 >>> "\u0000\u0000".length());
         var4[10838 ^ 10832] = (byte)(28214 ^ 28276);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(15835 ^ 15755);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(24435 ^ 24376);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(32504 ^ 32401);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(188
            >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(20687 ^ 20651);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(332 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(19990 ^ 20025);
         var4[21197 ^ 21189] = (byte)(781 ^ 861);
         var4["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(14919 ^ 14850);
         var4[24063 ^ 24059] = (byte)(276 >>> "\u0000\u0000".length());
         String var10000 = new String(var4);
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -592428309:
                  var10001 = (10869L ^ 8166329481511462633L) / (18739L ^ -1564733783657337690L);
                  break;
               case -386671058:
               default:
                  Cipher var2 = Cipher.getInstance(var10000);

                  while (true) {
                     long var20;
                     int var10003 = (var20 = Ꮸ - (2424758244955504032L >>> "\u0000\u0000".length())) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                     if (var10003 != 0) {
                        if (var10003 == (29489 ^ -29490)) {
                           SecretKeySpec var10002 = createKey(var1);
                           long var10 = Ꮸ;

                           while (true) {
                              long var11;
                              switch ((int)var10) {
                                 case -386671058:
                                 default:
                                    var2.init(18503 ^ 18501, var10002);
                                    long var6 = Ꮸ;

                                    while (true) {
                                       switch ((int)var6) {
                                          case -1355231756:
                                             var6 = (18163L ^ -8272837778361053105L) / (22582L ^ -7255545714238952229L);
                                             break;
                                          case -386671058:
                                          default:
                                             var10000 = new String;

                                             while (true) {
                                                long var21;
                                                var10003 = (var21 = Ꮸ - (7075L ^ -649770327549729079L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                                                if (Ꮸ != (7075L ^ -649770327549729079L)) {
                                                   if (var10003 == (30030 ^ -30031)) {
                                                      Decoder var14 = Base64.getDecoder();
                                                      long var10005 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10005) {
                                                            case -386671058:
                                                            default:
                                                               byte[] var15 = var14.decode(var0);
                                                               long var10004 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10004) {
                                                                     case -386671058:
                                                                     default:
                                                                        byte[] var8 = var2.doFinal(var15);
                                                                        long var16 = Ꮸ;

                                                                        while (true) {
                                                                           long var17;
                                                                           switch ((int)var16) {
                                                                              case -1962513228:
                                                                                 var17 = 3162035928994303228L >>> "\u0000\u0000".length();
                                                                                 break;
                                                                              case -1750890853:
                                                                                 var17 = 12406L ^ -3615999756336075457L;
                                                                                 break;
                                                                              case -1030275885:
                                                                                 var17 = 27020L ^ 1824963252346731433L;
                                                                                 break;
                                                                              case -386671058:
                                                                              default:
                                                                                 var10004 = Ꮸ;

                                                                                 while (true) {
                                                                                    switch ((int)var10004) {
                                                                                       case -386671058:
                                                                                       default:
                                                                                          var10000./* $VF: Unable to resugar constructor */<init>(
                                                                                             var8, StandardCharsets.UTF_8
                                                                                          );
                                                                                          return var10000;
                                                                                       case 518669100:
                                                                                          var10004 = (17008L ^ 7860603581795586702L)
                                                                                             / (26807L ^ 5458185768086981705L);
                                                                                    }
                                                                                 }
                                                                           }

                                                                           var16 = var17 / (5320L ^ -7969203530713168248L);
                                                                        }
                                                                     case 408801095:
                                                                        var10004 = (13337L ^ 5695834574522494346L) / (8139L ^ -1851940205178516689L);
                                                                  }
                                                               }
                                                            case -269778639:
                                                               var10005 = 20637L ^ 8174955117837536361L;
                                                               break;
                                                            case 354294810:
                                                               var10005 = 16453L ^ 4241846176530714317L;
                                                               break;
                                                            case 1431794067:
                                                               var10005 = 948539553940758244L >>> "\u0000\u0000".length();
                                                         }

                                                         var10005 /= 10468L ^ -2054202800924970957L;
                                                      }
                                                   }

                                                   var10003 = 28152 ^ -1140128832;
                                                }
                                             }
                                       }
                                    }
                                 case -36868237:
                                    var11 = 7324L ^ -7166365518565525418L;
                                    break;
                                 case 135914563:
                                    var11 = 5049L ^ 139024646981850799L;
                                    break;
                                 case 1872980997:
                                    var11 = -8068774908318311228L >>> "\u0000\u0000".length();
                              }

                              var10 = var11 / (3095L ^ 612825623592176902L);
                           }
                        }

                        var10003 = 17475 ^ 1628944275;
                     }
                  }
            }
         }
      } catch (Exception var5) {
         return null;
      }
   }

   private AESUtils() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -386671058:
            default:
               super();
               return;
            case 326360592:
               var10001 = -3717673830694999728L >>> "\u0000\u0000".length();
               break;
            case 829729197:
               var10001 = 7311L ^ -4122706222526484527L;
               break;
            case 1438319625:
               var10001 = -4480302956896831868L >>> "\u0000\u0000".length();
         }

         var10001 /= 4848L ^ -7457846955691817686L;
      }
   }

   public static String encrypt(String var0, String var1) {
      try {
         byte[] var4 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()];
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(25163 ^ 25197);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(300 >>> "\u0000\u0000".length());
         var4[28875 ^ 28870] = (byte)(320 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(1746 ^ 1665);
         var4[20588 ^ 20584] = (byte)(276 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(19120 ^ 19156);
         var4[17195 ^ 17209] = (byte)(440 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(212 >>> "\u0000\u0000".length());
         var4[5111 ^ 5119] = (byte)(4811 ^ 4763);
         var4[4211 ^ 4211] = (byte)(260 >>> "\u0000\u0000".length());
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(4156 ^ 4115);
         var4[8648 ^ 8654] = (byte)(264 >>> "\u0000\u0000".length());
         var4[20073 ^ 20072] = (byte)(276 >>> "\u0000\u0000".length());
         var4[21841 ^ 21844] = (byte)(268 >>> "\u0000\u0000".length());
         var4[8346 ^ 8330] = (byte)(29202 ^ 29302);
         var4[6288 ^ 6275] = (byte)(16311 ^ 16336);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(32051 ^ 32112);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(8974 ^ 9071);
         var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
               .length()
            >>> "\u0000\u0000".length()] = (byte)(26898 ^ 26941);
         var4[3178 ^ 3169] = (byte)(24490 ^ 24569);
         var4[5319 ^ 5334] = (byte)(420 >>> "\u0000\u0000".length());
         String var10000 = new String(var4);
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -386671058:
               default:
                  Cipher var2 = Cipher.getInstance(var10000);
                  int var8 = 26575 ^ 26574;
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case -440864871:
                           var10003 = (9680L ^ -8843524990597918265L) / (31726L ^ 7873752919909914119L);
                           break;
                        case -386671058:
                        default:
                           while (true) {
                              long var16;
                              int var12 = (var16 = Ꮸ - (24653L ^ -3151439055739024537L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                              if (Ꮸ != (24653L ^ -3151439055739024537L)) {
                                 if (var12 == (31073 ^ -31074)) {
                                    var2.init(var8, createKey(var1));
                                    long var6 = Ꮸ;

                                    while (true) {
                                       switch ((int)var6) {
                                          case -534954987:
                                             var6 = (25196L ^ -3906216667863170390L) / (10313L ^ -2727449866154056854L);
                                             break;
                                          case -386671058:
                                          default:
                                             Encoder var7 = Base64.getEncoder();
                                             var10003 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10003) {
                                                   case -603547608:
                                                      var10003 = (-6715753564628539108L >>> "\u0000\u0000".length()) / (9322L ^ 8835588212128026116L);
                                                      break;
                                                   case -386671058:
                                                   default:
                                                      long var10004 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10004) {
                                                            case -855792195:
                                                               var10004 = (14254L ^ 135718448887961690L) / (28243L ^ 2245726244943735737L);
                                                               break;
                                                            case -386671058:
                                                            default:
                                                               byte[] var10002 = var0.getBytes(StandardCharsets.UTF_8);
                                                               var10003 = Ꮸ;

                                                               while (true) {
                                                                  switch ((int)var10003) {
                                                                     case -1408099667:
                                                                        var10003 = (612771622744048208L >>> "\u0000\u0000".length())
                                                                           / (1381L ^ -4997081489517872316L);
                                                                        break;
                                                                     case -386671058:
                                                                     default:
                                                                        while (true) {
                                                                           long var17;
                                                                           int var10 = (var17 = Ꮸ - (12093L ^ -1327014862871381584L)) == 0L
                                                                              ? 0
                                                                              : (var17 < 0L ? -1 : 1);
                                                                           if (Ꮸ != (12093L ^ -1327014862871381584L)) {
                                                                              if (var10 == (19027 ^ -19028)) {
                                                                                 return var7.encodeToString(var2.doFinal(var10002));
                                                                              }

                                                                              int var11 = -770061948 >>> "\u0000\u0000".length();
                                                                           }
                                                                        }
                                                                  }
                                                               }
                                                         }
                                                      }
                                                }
                                             }
                                       }
                                    }
                                 }

                                 int var13 = 4319 ^ 1608592586;
                              }
                           }
                     }
                  }
               case 1255314292:
                  var10001 = (2096L ^ -501997880458673558L) / (9667L ^ 8809374690451680772L);
            }
         }
      } catch (Exception var5) {
         return null;
      }
   }

   private static SecretKeySpec createKey(String var0) throws Exception {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2023955524:
               var10001 = 5197L ^ 2657633447118798974L;
               break;
            case -1849505064:
               var10001 = 1099L ^ -1841001769993146165L;
               break;
            case -386671058:
            default:
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -386671058:
                     default:
                        byte[] var1 = var0.getBytes(StandardCharsets.UTF_8);
                        byte[] var4 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var4["".length() >>> "\u0000\u0000".length()] = (byte)(464 >>> "\u0000\u0000".length());
                        var4[1207 ^ 1207] = (byte)(332 >>> "\u0000\u0000".length());
                        var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(180
                           >>> "\u0000\u0000".length());
                        var4[1889 ^ 1888] = (byte)(30830 ^ 30758);
                        var4[24325 ^ 24327] = (byte)(260 >>> "\u0000\u0000".length());
                        var4[24091 ^ 24095] = (byte)(196 >>> "\u0000\u0000".length());

                        while (true) {
                           long var17;
                           int var11 = (var17 = Ꮸ - (3000L ^ -3178897489284008623L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                           if (Ꮸ != (3000L ^ -3178897489284008623L)) {
                              if (var11 == (22085 ^ -22086)) {
                                 MessageDigest var2 = MessageDigest.getInstance(new String(var4));
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case -386671058:
                                       default:
                                          var1 = var2.digest(var1);

                                          while (true) {
                                             long var18;
                                             int var14 = (var18 = Ꮸ - (18336L ^ -6192516407916718141L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                                             if (Ꮸ != (18336L ^ -6192516407916718141L)) {
                                                if (var14 == (15246 ^ -15247)) {
                                                   var1 = Arrays.copyOf(var1, 4058 ^ 4042);

                                                   while (true) {
                                                      long var19;
                                                      int var10000 = (var19 = Ꮸ - (935352035058014612L >>> "\u0000\u0000".length())) == 0L
                                                         ? 0
                                                         : (var19 < 0L ? -1 : 1);
                                                      if (var10000 != 0) {
                                                         if (var10000 == (30832 ^ -30833)) {
                                                            SecretKeySpec var9 = new SecretKeySpec;
                                                            var4 = new byte[17840 ^ 17843];
                                                            var4[14545 ^ 14545] = (byte)(15588 ^ 15496);
                                                            var4[16638 ^ 16638] = (byte)(25458 ^ 25395);
                                                            var4["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(276
                                                               >>> "\u0000\u0000".length());
                                                            var4["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(332
                                                               >>> "\u0000\u0000".length());

                                                            while (true) {
                                                               long var20;
                                                               int var10004 = (var20 = Ꮸ - (32206L ^ 3444431432956853659L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                                                               if (Ꮸ != (32206L ^ 3444431432956853659L)) {
                                                                  if (var10004 == (18949 ^ -18950)) {
                                                                     var9./* $VF: Unable to resugar constructor */<init>(var1, new String(var4));
                                                                     return var9;
                                                                  }

                                                                  var10004 = 28149 ^ -1187986206;
                                                               }
                                                            }
                                                         }

                                                         var10000 = 7788 ^ 1070225112;
                                                      }
                                                   }
                                                }

                                                int var15 = 8967 ^ 887207835;
                                             }
                                          }
                                       case 98288984:
                                          var10002 = (17571L ^ 8745446214448912661L) / (31611L ^ 4797270085746358476L);
                                    }
                                 }
                              }

                              int var12 = 26562 ^ -1896024656;
                           }
                        }
                     case 812902971:
                        var10002 = (14448L ^ 6726375347082200877L) / (17320L ^ -3340503810039790810L);
                  }
               }
            case 1228733714:
               var10001 = 4213L ^ -599610046268376651L;
         }

         var10001 /= 31696L ^ 6930259014275298926L;
      }
   }
}
