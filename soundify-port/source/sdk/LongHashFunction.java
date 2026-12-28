package sdk;

import java.io.Serializable;
import java.nio.ByteBuffer;
import sun.nio.ch.DirectBuffer;

public abstract class LongHashFunction implements Serializable {
   private static final long serialVersionUID = 0L;
   protected static long Ꮸ;

   public long hashBooleans(boolean[] var1) {
      while (true) {
         long var5;
         int var10002 = (var5 = Ꮸ - (28634L ^ -7156787099433798813L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (28634L ^ -7156787099433798813L)) {
            if (var10002 == (15210 ^ 15211)) {
               long var3 = UnsafeAccess.BOOLEAN_BASE;

               while (true) {
                  long var6;
                  int var10004 = (var6 = Ꮸ - (20160L ^ -1623386275051913770L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                  if (Ꮸ != (20160L ^ -1623386275051913770L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        return this.unsafeHash(var1, var3, var1.length);
                     }

                     var10004 = -1991391856 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10002 = 27683 ^ 1687071657;
         }
      }
   }

   public static LongHashFunction xx3(long var0) {
      while (true) {
         long var3;
         int var10001 = (var3 = Ꮸ - (15055L ^ 5045887743310793975L)) == 0L ? 0 : (var3 < 0L ? -1 : 1);
         if (Ꮸ != (15055L ^ 5045887743310793975L)) {
            if (var10001 == (19614 ^ -19615)) {
               return XXH3.asLongHashFunctionWithSeed(var0);
            }

            var10001 = 872428004 >>> "\u0000\u0000".length();
         }
      }
   }

   public long hashShorts(short[] var1) {
      while (true) {
         long var5;
         int var10002 = (var5 = Ꮸ - (3889L ^ -7691763972519068423L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (3889L ^ -7691763972519068423L)) {
            if (var10002 == (16128 ^ 16129)) {
               long var3 = UnsafeAccess.SHORT_BASE;
               long var10003 = var1.length * (8L >>> "\u0000\u0000".length());
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -1791961071:
                        var10004 = -3977147846582599920L >>> "\u0000\u0000".length();
                        break;
                     case 1333052106:
                        var10004 = 2749173454595866392L >>> "\u0000\u0000".length();
                        break;
                     case 1905977597:
                     default:
                        return this.unsafeHash(var1, var3, var10003);
                  }

                  var10004 /= 5148L ^ -8321449093377787618L;
               }
            }

            var10002 = 14798 ^ 1918462359;
         }
      }
   }

   public long hashChars(String var1, int var2, int var3) {
      while (true) {
         long var6;
         int var10000 = (var6 = Ꮸ - (9437L ^ -7303737364941143443L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (9437L ^ -7303737364941143443L)) {
            if (var10000 == (20559 ^ 20558)) {
               while (true) {
                  long var7;
                  int var10005 = (var7 = Ꮸ - (30384L ^ 5816715020215701585L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (30384L ^ 5816715020215701585L)) {
                     if (var10005 == (27342 ^ -27343)) {
                        return Util.VALID_STRING_HASH.longHash(var1, this, var2, var3);
                     }

                     var10005 = 14728 ^ -1353316963;
                  }
               }
            }

            var10000 = 22087 ^ 612428635;
         }
      }
   }

   public abstract long hashVoid();

   public static LongHashFunction xx128low(long var0) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -712148891:
               var10001 = (16341L ^ 2355625406855585024L) / (10542L ^ -4920502469794522460L);
               break;
            case 1905977597:
            default:
               return XXH3.asLongTupleLowHashFunctionWithSeed(var0);
         }
      }
   }

   public abstract <T> long hash(T var1, Access<T> var2, long var3, long var5);

   public long hashBoolean(boolean var1) {
      byte var2;
      if (var1) {
         long var10001 = Ꮸ;

         label49:
         while (true) {
            long var3;
            switch ((int)var10001) {
               case -1401479758:
                  var3 = 1149L ^ -4901056004437468219L;
                  break;
               case 943302789:
                  var3 = 27685L ^ 573664245217363872L;
                  break;
               case 1310043021:
                  var3 = 28808L ^ -1088884996415358970L;
                  break;
               case 1905977597:
               default:
                  var2 = UnsafeAccess.TRUE_BYTE_VALUE;
                  break label49;
            }

            var10001 = var3 / (7922L ^ -5615347383309481151L);
         }
      } else {
         long var4 = Ꮸ;

         label42:
         while (true) {
            switch ((int)var4) {
               case -1370415164:
                  var4 = (8361L ^ -6117430574874155354L) / (17874L ^ 6991424078506972850L);
                  break;
               case 1905977597:
               default:
                  var2 = UnsafeAccess.FALSE_BYTE_VALUE;
                  break label42;
            }
         }
      }

      while (true) {
         long var6;
         int var10002 = (var6 = Ꮸ - (12588L ^ 8607023275318210492L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (12588L ^ 8607023275318210492L)) {
            if (var10002 == (29000 ^ -29001)) {
               return this.hashByte(var2);
            }

            var10002 = 2046482156 >>> "\u0000\u0000".length();
         }
      }
   }

   public long hashInts(int[] var1) {
      while (true) {
         long var4;
         int var10002 = (var4 = Ꮸ - (23940L ^ -2528291304932858807L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
         if (Ꮸ != (23940L ^ -2528291304932858807L)) {
            if (var10002 == (3311 ^ 3310)) {
               while (true) {
                  long var5;
                  int var10004 = (var5 = Ꮸ - (23821L ^ -106581140543386745L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (23821L ^ -106581140543386745L)) {
                     if (var10004 == (30393 ^ -30394)) {
                        return this.unsafeHash(var1, UnsafeAccess.INT_BASE, var1.length * (16L >>> "\u0000\u0000".length()));
                     }

                     var10004 = 3905 ^ -860159810;
                  }
               }
            }

            var10002 = 25607 ^ 1003522847;
         }
      }
   }

   public long hashLongs(long[] var1) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1865400:
               var10002 = 3359L ^ -3751258866829227280L;
               break;
            case 1905977597:
            default:
               while (true) {
                  long var4;
                  int var10004 = (var4 = Ꮸ - (3207L ^ -7121056243594933328L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (3207L ^ -7121056243594933328L)) {
                     if (var10004 == (19019 ^ 19018)) {
                        return this.unsafeHash(var1, UnsafeAccess.LONG_BASE, var1.length * (1580L ^ 1572L));
                     }

                     var10004 = 25960 ^ -1886949120;
                  }
               }
            case 2102031262:
               var10002 = 1213L ^ -5349721592413848747L;
         }

         var10002 /= 12006L ^ 7173335601583069383L;
      }
   }

   long hashNativeChars(CharSequence var1, int var2, int var3) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case 938895755:
               var10002 = 4106L ^ -5253846428346358586L;
               break;
            case 1239439535:
               var10002 = 27800L ^ -6327706595602776351L;
               break;
            case 1586074297:
               var10002 = 21965L ^ 9160375555363766613L;
               break;
            case 1905977597:
            default:
               while (true) {
                  long var6;
                  int var10005 = (var6 = Ꮸ - (10961L ^ 6936374884972285382L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                  if (Ꮸ != (10961L ^ 6936374884972285382L)) {
                     if (var10005 == (24798 ^ -24799)) {
                        return this.hash(var1, CharSequenceAccess.nativeCharSequenceAccess(), var2 * (20586L ^ 20584L), var3 * (23720L ^ 23722L));
                     }

                     var10005 = 3444 ^ -1346046861;
                  }
               }
         }

         var10002 /= 11257L ^ -2943500526645102331L;
      }
   }

   long hashNativeChars(CharSequence var1) {
      int var10002 = "".length() >>> "\u0000\u0000".length();
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -1876401217:
               var10004 = 3202364469383307512L >>> "\u0000\u0000".length();
               break;
            case 1905977597:
            default:
               while (true) {
                  long var5;
                  int var3 = (var5 = Ꮸ - (31569L ^ -328453319107814485L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (31569L ^ -328453319107814485L)) {
                     if (var3 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        return this.hashNativeChars(var1, var10002, var1.length());
                     }

                     int var4 = 11654 ^ 1591717262;
                  }
               }
            case 1939019088:
               var10004 = 2026L ^ -8204519880185341224L;
         }

         var10004 /= 3421L ^ -3785649041392811968L;
      }
   }

   public long hashShorts(short[] var1, int var2, int var3) {
      while (true) {
         long var7;
         int var10002 = (var7 = Ꮸ - (18044L ^ 6791605409470749034L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (18044L ^ 6791605409470749034L)) {
            if (var10002 == (11778 ^ -11779)) {
               long var5 = UnsafeAccess.SHORT_BASE + var2 * (32151L ^ 32149L);

               while (true) {
                  long var8;
                  int var10004 = (var8 = Ꮸ - (9631L ^ -4197188506512567200L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (Ꮸ != (9631L ^ -4197188506512567200L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        return this.unsafeHash(var1, var5, var3 * (8L >>> "\u0000\u0000".length()));
                     }

                     var10004 = 5072 ^ -1305166057;
                  }
               }
            }

            var10002 = 20832 ^ -928466756;
         }
      }
   }

   public long hashBytes(ByteBuffer var1) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -1680305218:
               var10003 = 17960L ^ -2371676072409927141L;
               break;
            case -1056871018:
               var10003 = 2483L ^ -2256241162326240309L;
               break;
            case 1905977597:
            default:
               int var10002 = var1.position();
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -2057126816:
                        var10004 = 23149L ^ -1913326912750220278L;
                        break;
                     case -71328188:
                        var10004 = 16648L ^ 8673229658261841207L;
                        break;
                     case 330725830:
                        var10004 = 30466L ^ 8535333676918667208L;
                        break;
                     case 1905977597:
                     default:
                        while (true) {
                           long var6;
                           int var3 = (var6 = Ꮸ - (8394L ^ -5444014674267694623L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                           if (Ꮸ != (8394L ^ -5444014674267694623L)) {
                              if (var3 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 return this.hashByteBuffer(var1, var10002, var1.remaining());
                              }

                              int var4 = 5526 ^ 1940871726;
                           }
                        }
                  }

                  var10004 /= 28760L ^ 8190237654393578515L;
               }
         }

         var10003 /= 12114L ^ -3354856633836713654L;
      }
   }

   public long hashBytes(ByteBuffer var1, int var2, int var3) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -2036097945:
               var10001 = 5657946318590348224L >>> "\u0000\u0000".length();
               break;
            case 1236824995:
               var10001 = 17907L ^ -2409501594724666976L;
               break;
            case 1905977597:
            default:
               int var10000 = var1.capacity();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1152398650:
                        var10003 = (12600L ^ -3864367050998032946L) / (18475L ^ -8028761168461400016L);
                        break;
                     case 1905977597:
                     default:
                        Util.checkArrayOffs(var10000, var2, var3);
                        long var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case -1929032891:
                                 var10004 = (30925L ^ -7826503643463228325L) / (6372172573715480588L >>> "\u0000\u0000".length());
                                 break;
                              case 1905977597:
                              default:
                                 return this.hashByteBuffer(var1, var2, var3);
                           }
                        }
                  }
               }
         }

         var10001 /= 31171L ^ -3384117782399734663L;
      }
   }

   public long hashBooleans(boolean[] var1, int var2, int var3) {
      int var10000 = var1.length;
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -894137776:
               var10003 = 5730284764911604380L >>> "\u0000\u0000".length();
               break;
            case 422402301:
               var10003 = 24873L ^ -5311467915825400816L;
               break;
            case 1165564041:
               var10003 = 12127L ^ -9099942812576897485L;
               break;
            case 1905977597:
            default:
               Util.checkArrayOffs(var10000, var2, var3);

               while (true) {
                  long var9;
                  int var10002 = (var9 = Ꮸ - (62893531180682628L >>> "\u0000\u0000".length())) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (var10002 != 0) {
                     if (var10002 == (15358 ^ -15359)) {
                        long var5 = UnsafeAccess.BOOLEAN_BASE + var2;
                        var10003 = var3;
                        long var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case 846599523:
                                 var10004 = 23721L ^ 1464882786973243421L;
                                 break;
                              case 1764946476:
                                 var10004 = 13994L ^ 5615259036396439053L;
                                 break;
                              case 1905977597:
                              default:
                                 return this.unsafeHash(var1, var5, var10003);
                              case 2115896852:
                                 var10004 = 28354L ^ -1543386984076346756L;
                           }

                           var10004 /= 24276L ^ 8030932672971288586L;
                        }
                     }

                     var10002 = 10426 ^ 941579644;
                  }
               }
         }

         var10003 /= 8805L ^ 401759239950763036L;
      }
   }

   public long hashChars(StringBuilder var1, int var2, int var3) {
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -450726688:
               var10004 = 10545L ^ 7354339785374098022L;
               break;
            case -435646038:
               var10004 = 6606L ^ -8020040418675987377L;
               break;
            case 1169429391:
               var10004 = 28771L ^ -9036248154499957802L;
               break;
            case 1905977597:
            default:
               return this.hashNativeChars(var1, var2, var3);
         }

         var10004 /= 22358L ^ -6739086620379533015L;
      }
   }

   public abstract long hashInt(int var1);

   public abstract long hashByte(byte var1);

   public abstract long hashChar(char var1);

   public abstract long hashShort(short var1);

   protected LongHashFunction() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (3632L ^ 5900047325036469532L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (3632L ^ 5900047325036469532L)) {
            if (var10001 == (28953 ^ -28954)) {
               super();
               return;
            }

            var10001 = 134170436 >>> "\u0000\u0000".length();
         }
      }
   }

   public long hashBytes(byte[] var1, int var2, int var3) {
      while (true) {
         long var8;
         int var10003 = (var8 = Ꮸ - (15287L ^ 4862869145489997848L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (15287L ^ 4862869145489997848L)) {
            if (var10003 == (3035 ^ -3036)) {
               Util.checkArrayOffs(var1.length, var2, var3);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1571095117:
                        var10002 = 8738L ^ -5717314053939231965L;
                        break;
                     case -219144327:
                        var10002 = 14692L ^ 3866888851738555391L;
                        break;
                     case 977505572:
                        var10002 = -3211059830655966684L >>> "\u0000\u0000".length();
                        break;
                     case 1905977597:
                     default:
                        var10002 = UnsafeAccess.BYTE_BASE + var2;
                        long var7 = var3;
                        long var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case 1650292606:
                                 var10004 = (24075L ^ 6999545490826275235L) / (4866L ^ 6885203641762419810L);
                                 break;
                              case 1905977597:
                              default:
                                 return this.unsafeHash(var1, var10002, var7);
                           }
                        }
                  }

                  var10002 /= 17468L ^ -2702543454956862830L;
               }
            }

            var10003 = 3892 ^ 1339831139;
         }
      }
   }

   private long unsafeHash(Object var1, long var2, long var4) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1612455035:
               var10002 = (5173L ^ -6462129848411815790L) / (17350L ^ -5651937320868802525L);
               break;
            case 1905977597:
            default:
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case -1355470445:
                        var10005 = 8514L ^ 2036956884057145653L;
                        break;
                     case 1905977597:
                     default:
                        return this.hash(var1, UnsafeAccess.INSTANCE, var2, var4);
                     case 2049376599:
                        var10005 = 9175L ^ 5258862004984695634L;
                  }

                  var10005 /= 8303L ^ 5125198352526160007L;
               }
         }
      }
   }

   public long hashChars(String var1) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1978862267:
               var10000 = 31942L ^ 4698916136757072286L;
               break;
            case -1064470699:
               var10000 = 929984684188221524L >>> "\u0000\u0000".length();
               break;
            case 1905977597:
            default:
               StringHash var2 = Util.VALID_STRING_HASH;
               int var10003 = 20506 ^ 20506;
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case 244181717:
                        var10005 = (27969L ^ -9146395686338149169L) / (5640L ^ 7204972871752665656L);
                        break;
                     case 1905977597:
                     default:
                        while (true) {
                           long var6;
                           int var4 = (var6 = Ꮸ - (-7889079648398484776L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                           if (var4 != 0) {
                              if (var4 == (2699 ^ -2700)) {
                                 return var2.longHash(var1, this, var10003, var1.length());
                              }

                              int var5 = 20957 ^ -691683626;
                           }
                        }
                  }
               }
         }

         var10000 /= 22632L ^ 2241073911579994534L;
      }
   }

   public long hashChars(char[] var1) {
      while (true) {
         long var4;
         int var10002 = (var4 = Ꮸ - (14600L ^ -6132321482149366442L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
         if (Ꮸ != (14600L ^ -6132321482149366442L)) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var5;
                  int var10004 = (var5 = Ꮸ - (1001L ^ -5165065083870839497L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (1001L ^ -5165065083870839497L)) {
                     if (var10004 == (30985 ^ 30984)) {
                        return this.unsafeHash(var1, UnsafeAccess.CHAR_BASE, var1.length * (32753L ^ 32755L));
                     }

                     var10004 = 4084 ^ -255295932;
                  }
               }
            }

            var10002 = 18975 ^ -656097860;
         }
      }
   }

   public long hashMemory(long var1, long var3) {
      while (true) {
         long var6;
         int var10004 = (var6 = Ꮸ - (19541L ^ 6873746412236263288L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (19541L ^ 6873746412236263288L)) {
            if (var10004 == (17019 ^ -17020)) {
               return this.unsafeHash(null, var1, var3);
            }

            var10004 = 32286 ^ -1545139266;
         }
      }
   }

   public long hashLongs(long[] var1, int var2, int var3) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case 840581300:
               var10002 = 3082L ^ -5658157257531733052L;
               break;
            case 956908157:
               var10002 = 17265L ^ 3277566713205867814L;
               break;
            case 1100541380:
               var10002 = 27080L ^ -8228161935437964349L;
               break;
            case 1905977597:
            default:
               var10002 = UnsafeAccess.LONG_BASE + var2 * (5277L ^ 5269L);
               long var10003 = var3 * (30623L ^ 30615L);
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case 1068816969:
                        var10004 = 3613L ^ -2952179975389990501L;
                        break;
                     case 1233301658:
                        var10004 = 26806L ^ 5055934371431751316L;
                        break;
                     case 1905977597:
                     default:
                        return this.unsafeHash(var1, var10002, var10003);
                  }

                  var10004 /= 17578L ^ 4650843896488436476L;
               }
         }

         var10002 /= 15112L ^ 8110339572182261933L;
      }
   }

   public long hashChars(StringBuilder var1) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -2137606834:
               var10002 = 14377L ^ -2216998775589411686L;
               break;
            case 1480503883:
               var10002 = 20276L ^ -4925908837992732452L;
               break;
            case 1905977597:
            default:
               return this.hashNativeChars(var1);
         }

         var10002 /= 11586L ^ 4993077549484499463L;
      }
   }

   public long hashInts(int[] var1, int var2, int var3) {
      while (true) {
         long var7;
         int var10003 = (var7 = Ꮸ - (22538L ^ 6020393130887996465L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (22538L ^ 6020393130887996465L)) {
            if (var10003 == (747 ^ -748)) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var8;
                  int var10002 = (var8 = Ꮸ - (29950L ^ -8180525676949448506L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (Ꮸ != (29950L ^ -8180525676949448506L)) {
                     if (var10002 == (26998 ^ 26999)) {
                        while (true) {
                           long var9;
                           int var10004 = (var9 = Ꮸ - (18551L ^ 3118318006982292161L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (Ꮸ != (18551L ^ 3118318006982292161L)) {
                              if (var10004 == (8119 ^ -8120)) {
                                 return this.unsafeHash(
                                    var1, UnsafeAccess.INT_BASE + var2 * (16L >>> "\u0000\u0000".length()), var3 * (16L >>> "\u0000\u0000".length())
                                 );
                              }

                              var10004 = 16947 ^ -1011863103;
                           }
                        }
                     }

                     var10002 = 266251800 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10003 = 3238 ^ -1511754182;
         }
      }
   }

   public static LongHashFunction xx128low() {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -645697833:
               var10000 = (5592L ^ -7536939498312684210L) / (5656L ^ 7793839455343182882L);
               break;
            case 1905977597:
            default:
               return XXH3.asLongTupleLowHashFunctionWithoutSeed();
         }
      }
   }

   private long hashByteBuffer(ByteBuffer var1, int var2, int var3) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 1716770682:
               var10001 = (16209L ^ -6324533575111324780L) / (12048L ^ -7483094931633559814L);
               break;
            case 1905977597:
            default:
               if (var1.hasArray()) {
                  while (true) {
                     long var21;
                     int var5 = (var21 = Ꮸ - (21468L ^ -1149308114838088891L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                     if (Ꮸ != (21468L ^ -1149308114838088891L)) {
                        if (var5 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           while (true) {
                              long var22;
                              var5 = (var22 = Ꮸ - (7414L ^ 8692181489770367736L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                              if (Ꮸ != (7414L ^ 8692181489770367736L)) {
                                 if (var5 == (7020 ^ -7021)) {
                                    long var9 = UnsafeAccess.BYTE_BASE;

                                    while (true) {
                                       long var23;
                                       int var16 = (var23 = Ꮸ - (12072L ^ -4941151751245752178L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                       if (Ꮸ != (12072L ^ -4941151751245752178L)) {
                                          if (var16 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             long var10 = var9 + var1.arrayOffset() + var2;
                                             long var13 = var3;
                                             long var18 = Ꮸ;

                                             while (true) {
                                                long var19;
                                                switch ((int)var18) {
                                                   case -1036234567:
                                                      var19 = 10386L ^ -7532797297215235287L;
                                                      break;
                                                   case 1241037183:
                                                      var19 = 6669952084070511760L >>> "\u0000\u0000".length();
                                                      break;
                                                   case 1905977597:
                                                   default:
                                                      return this.unsafeHash(var1.array(), var10, var13);
                                                }

                                                var18 = var19 / (3550L ^ -5290829375800346116L);
                                             }
                                          }

                                          var16 = 1081 ^ -671579796;
                                       }
                                    }
                                 }

                                 var5 = 4590 ^ 1500396219;
                              }
                           }
                        }

                        var5 = 461 ^ -1263429482;
                     }
                  }
               } else if (var1 instanceof DirectBuffer) {
                  while (true) {
                     long var24;
                     int var11 = (var24 = Ꮸ - (29795L ^ -5643733792728653817L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                     if (Ꮸ != (29795L ^ -5643733792728653817L)) {
                        if (var11 == (14455 ^ 14454)) {
                           while (true) {
                              long var25;
                              int var14 = (var25 = Ꮸ - (4293L ^ 315674343959527577L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                              if (Ꮸ != (4293L ^ 315674343959527577L)) {
                                 if (var14 == (4588 ^ -4589)) {
                                    return this.unsafeHash(null, ((DirectBuffer)var1).address() + var2, var3);
                                 }

                                 var14 = 5432 ^ 602000882;
                              }
                           }
                        }

                        var11 = 25017 ^ -505508460;
                     }
                  }
               } else {
                  while (true) {
                     long var26;
                     int var10002 = (var26 = Ꮸ - (19323L ^ -1729448001360651613L)) == 0L ? 0 : (var26 < 0L ? -1 : 1);
                     if (Ꮸ != (19323L ^ -1729448001360651613L)) {
                        if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           long var10003 = var2;
                           long var10004 = var3;
                           long var10005 = Ꮸ;

                           while (true) {
                              switch ((int)var10005) {
                                 case -1474653028:
                                    var10005 = 21158L ^ 6713641223116665173L;
                                    break;
                                 case 1905977597:
                                 default:
                                    return this.hash(var1, ByteBufferAccess.INSTANCE, var10003, var10004);
                                 case 2116902621:
                                    var10005 = 9042L ^ -2956190529214127104L;
                              }

                              var10005 /= 31981L ^ -5016835200376018571L;
                           }
                        }

                        var10002 = -1849654612 >>> "\u0000\u0000".length();
                     }
                  }
               }
         }
      }
   }

   public abstract long hashLong(long var1);

   public long hashChars(char[] var1, int var2, int var3) {
      while (true) {
         long var8;
         int var10003 = (var8 = Ꮸ - (28006L ^ 8431027445627786136L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (28006L ^ 8431027445627786136L)) {
            if (var10003 == (15974 ^ -15975)) {
               Util.checkArrayOffs(var1.length, var2, var3);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -80605621:
                        var10002 = 22182L ^ 5686004861740178448L;
                        break;
                     case 1636594795:
                        var10002 = 7429L ^ -4267610819707554847L;
                        break;
                     case 1905977597:
                     default:
                        var10002 = UnsafeAccess.CHAR_BASE + var2 * (27471L ^ 27469L);

                        while (true) {
                           long var9;
                           int var10004 = (var9 = Ꮸ - (-2628373396747230200L >>> "\u0000\u0000".length())) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (var10004 != 0) {
                              if (var10004 == (14290 ^ -14291)) {
                                 return this.unsafeHash(var1, var10002, var3 * (8L >>> "\u0000\u0000".length()));
                              }

                              var10004 = 1832176196 >>> "\u0000\u0000".length();
                           }
                        }
                  }

                  var10002 /= 21632L ^ 7067879284711189853L;
               }
            }

            var10003 = 10405 ^ -1493370249;
         }
      }
   }

   public static LongHashFunction xx3() {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -2103935919:
               var10000 = 32641L ^ -8094347156394916491L;
               break;
            case 164277385:
               var10000 = 10564L ^ -4674158418252075894L;
               break;
            case 1905977597:
            default:
               return XXH3.asLongHashFunctionWithoutSeed();
         }

         var10000 /= -4642823339187475828L >>> "\u0000\u0000".length();
      }
   }

   public long hashBytes(byte[] var1) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1061953026:
               var10002 = 7760193773089546656L >>> "\u0000\u0000".length();
               break;
            case -104319117:
               var10002 = 1102L ^ -6309296413349487036L;
               break;
            case -4330374:
               var10002 = 29567L ^ 1492608757895101148L;
               break;
            case 1905977597:
            default:
               long var10003 = var1.length;
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -1443035790:
                        var10004 = 6768397933395029180L >>> "\u0000\u0000".length();
                        break;
                     case -544745996:
                        var10004 = 8233578598270481724L >>> "\u0000\u0000".length();
                        break;
                     case 1905977597:
                     default:
                        return this.unsafeHash(var1, UnsafeAccess.BYTE_BASE, var10003);
                  }

                  var10004 /= -7389410961255444248L >>> "\u0000\u0000".length();
               }
         }

         var10002 /= 3735L ^ 4544294567406196146L;
      }
   }
}
