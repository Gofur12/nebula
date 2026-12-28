package sdk;

import java.io.Serializable;
import java.nio.ByteBuffer;
import sun.nio.ch.DirectBuffer;

public abstract class LongTupleHashFunction implements Serializable {
   private static final Access<CharSequence> CHAR_SEQ_ACCESS;
   private static long Ꮸ;
   private static final Access<ByteBuffer> BYTE_BUF_ACCESS;
   private static final long serialVersionUID = 0L;
   private static final Access<Object> OBJECT_ACCESS;

   public void hashBytes(byte[] var1, long[] var2) {
      while (true) {
         long var6;
         int var10002 = (var6 = Ꮸ - (28779L ^ 1209911798593613519L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (28779L ^ 1209911798593613519L)) {
            if (var10002 == (1092 ^ 1093)) {
               long var4 = UnsafeAccess.BYTE_BASE;

               while (true) {
                  long var7;
                  int var10005 = (var7 = Ꮸ - (23367L ^ -8488610009902381437L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (23367L ^ -8488610009902381437L)) {
                     if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        unsafeHash(this, var1, var4, var1.length, var2);
                        return;
                     }

                     var10005 = 15686 ^ 43815878;
                  }
               }
            }

            var10002 = 13465 ^ 1614485902;
         }
      }
   }

   public long[] hashChars(String var1, int var2, int var3) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1292488012:
               var10001 = 31853L ^ -4401016709634704336L;
               break;
            case -1133123725:
               var10001 = 29618L ^ -7642702075756329373L;
               break;
            case -290859948:
               var10001 = 20065L ^ -1874276853468310139L;
               break;
            case 1552365579:
            default:
               while (true) {
                  long var11;
                  int var10003 = (var11 = Ꮸ - (26519L ^ 9162465547674894477L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                  if (Ꮸ != (26519L ^ 9162465547674894477L)) {
                     if (var10003 == (29992 ^ -29993)) {
                        Util.checkArrayOffs(var1.length(), var2, var3);
                        var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -312832132:
                                 var10001 = -1012598267653581516L >>> "\u0000\u0000".length();
                                 break;
                              case 1469913701:
                                 var10001 = 27630L ^ -1033294366704518379L;
                                 break;
                              case 1552365579:
                              default:
                                 long[] var4 = this.newResultArray();
                                 long var10000 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10000) {
                                       case -1285343566:
                                          var10000 = (31730L ^ 7446882406827758847L) / (17815L ^ -6625570525968990203L);
                                          break;
                                       case 1552365579:
                                       default:
                                          StringHash var5 = Util.VALID_STRING_HASH;

                                          while (true) {
                                             long var12;
                                             int var10006 = (var12 = Ꮸ - (9779L ^ -6577156401021640001L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                             if (Ꮸ != (9779L ^ -6577156401021640001L)) {
                                                if (var10006 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   var5.hash(var1, this, var2, var3, var4);
                                                   return var4;
                                                }

                                                var10006 = 28144 ^ 1960642500;
                                             }
                                          }
                                    }
                                 }
                              case 1614887620:
                                 var10001 = 29752L ^ -8001445017934014067L;
                           }

                           var10001 /= 9741L ^ -7296056213568961138L;
                        }
                     }

                     var10003 = 17988 ^ 1784962870;
                  }
               }
         }

         var10001 /= 19776L ^ -3373694897797503304L;
      }
   }

   public void hashChars(char[] var1, long[] var2) {
      while (true) {
         long var6;
         int var10002 = (var6 = Ꮸ - (21248L ^ -9070030319411252262L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (21248L ^ -9070030319411252262L)) {
            if (var10002 == (5134 ^ 5135)) {
               long var4 = UnsafeAccess.CHAR_BASE;
               long var10003 = var1.length * (8L >>> "\u0000\u0000".length());
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case -1634882820:
                        var10005 = 32428L ^ 7571824412693869152L;
                        break;
                     case 1390764431:
                        var10005 = 9833L ^ 8782632669436575615L;
                        break;
                     case 1552365579:
                     default:
                        unsafeHash(this, var1, var4, var10003, var2);
                        return;
                  }

                  var10005 /= 25762L ^ -669265158541551993L;
               }
            }

            var10002 = 1930 ^ 33628392;
         }
      }
   }

   public long[] hashLongs(long[] var1, int var2, int var3) {
      while (true) {
         long var10;
         int var10003 = (var10 = Ꮸ - (-4233168274433998480L >>> "\u0000\u0000".length())) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (var10003 != 0) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               Util.checkArrayOffs(var1.length, var2, var3);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case 162445749:
                        var10001 = -4130043114719148084L >>> "\u0000\u0000".length();
                        break;
                     case 252219781:
                        var10001 = 18698L ^ -7745355902383097377L;
                        break;
                     case 1552365579:
                     default:
                        long[] var4 = this.newResultArray();
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case 1552365579:
                              default:
                                 var10002 = UnsafeAccess.LONG_BASE + var2 * (17550L ^ 17542L);
                                 long var8 = var3 * (17799L ^ 17807L);
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -848246647:
                                          var10005 = 23466L ^ 5888334281745787505L;
                                          break;
                                       case -774473297:
                                          var10005 = 3173L ^ 8872637145703958197L;
                                          break;
                                       case 1552365579:
                                       default:
                                          unsafeHash(this, var1, var10002, var8, var4);
                                          return var4;
                                       case 1993145959:
                                          var10005 = 14470L ^ -4338343708059488783L;
                                    }

                                    var10005 /= 2644987646218868364L >>> "\u0000\u0000".length();
                                 }
                              case 1651279817:
                                 var10002 = (234837725238867100L >>> "\u0000\u0000".length()) / (3844L ^ -1367865721230576324L);
                           }
                        }
                     case 1881405381:
                        var10001 = 30911L ^ 2562819287509813559L;
                  }

                  var10001 /= 23545L ^ 7340477848329104903L;
               }
            }

            var10003 = 11823 ^ 1695717146;
         }
      }
   }

   public long[] hashShort(short var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 1120474469:
               var10001 = (2866250813343847672L >>> "\u0000\u0000".length()) / (23626L ^ 3234639825810406946L);
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();

               while (true) {
                  long var4;
                  int var10003 = (var4 = Ꮸ - (-4155735281400691776L >>> "\u0000\u0000".length())) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (var10003 != 0) {
                     if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        this.hashShort(var1, var2);
                        return var2;
                     }

                     var10003 = 14107 ^ -62592006;
                  }
               }
         }
      }
   }

   public long[] hashBytes(byte[] var1, int var2, int var3) {
      while (true) {
         long var10;
         int var10003 = (var10 = Ꮸ - (10828L ^ 2828240224092007163L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (10828L ^ 2828240224092007163L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var11;
                  int var10001 = (var11 = Ꮸ - (19465L ^ 9033662000225081933L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                  if (Ꮸ != (19465L ^ 9033662000225081933L)) {
                     if (var10001 == (5975 ^ -5976)) {
                        long[] var4 = this.newResultArray();

                        while (true) {
                           long var12;
                           int var10002 = (var12 = Ꮸ - (-7549728776107762224L >>> "\u0000\u0000".length())) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                           if (var10002 != 0) {
                              if (var10002 == (23692 ^ 23693)) {
                                 long var7 = UnsafeAccess.BYTE_BASE + var2;
                                 long var9 = var3;
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -170920113:
                                          var10005 = (31585L ^ -482015560575850705L) / (21432L ^ -8199658059543567616L);
                                          break;
                                       case 1552365579:
                                       default:
                                          unsafeHash(this, var1, var7, var9, var4);
                                          return var4;
                                    }
                                 }
                              }

                              var10002 = 17749 ^ 1161677265;
                           }
                        }
                     }

                     var10001 = 26192 ^ -158436555;
                  }
               }
            }

            var10003 = 15833 ^ -166819810;
         }
      }
   }

   public void hashChars(String var1, int var2, int var3, long[] var4) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1812933888:
               var10001 = 11246L ^ 8836168737955049405L;
               break;
            case -163450030:
               var10001 = 28826L ^ -9092588381708069532L;
               break;
            case 554624886:
               var10001 = 557L ^ -3077756306532126795L;
               break;
            case 1552365579:
            default:
               int var10000 = var1.length();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1350282391:
                        var10003 = 684L ^ -7420867913984987830L;
                        break;
                     case 1428415573:
                        var10003 = 25765L ^ -3633782210846920542L;
                        break;
                     case 1552365579:
                     default:
                        Util.checkArrayOffs(var10000, var2, var3);

                        while (true) {
                           long var11;
                           var10000 = (var11 = Ꮸ - (23202L ^ -2933061712511389720L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (23202L ^ -2933061712511389720L)) {
                              if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 StringHash var7 = Util.VALID_STRING_HASH;

                                 while (true) {
                                    long var12;
                                    int var10006 = (var12 = Ꮸ - (1889L ^ -251785117069561571L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                    if (Ꮸ != (1889L ^ -251785117069561571L)) {
                                       if (var10006 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          var7.hash(var1, this, var2, var3, var4);
                                          return;
                                       }

                                       var10006 = 5088 ^ -1437311329;
                                    }
                                 }
                              }

                              var10000 = 17600 ^ 61698052;
                           }
                        }
                  }

                  var10003 /= 30814L ^ -745809885387802353L;
               }
         }

         var10001 /= 25662L ^ -373088455312756038L;
      }
   }

   public long[] hashBytes(ByteBuffer var1) {
      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (11266L ^ 2323263747084388714L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (11266L ^ 2323263747084388714L)) {
            if (var10001 == (13658 ^ 13659)) {
               long[] var2 = this.newResultArray();

               while (true) {
                  long var8;
                  int var10003 = (var8 = Ꮸ - (6831L ^ 1929725835715560164L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (Ꮸ != (6831L ^ 1929725835715560164L)) {
                     if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var9;
                           int var10004 = (var9 = Ꮸ - (31030L ^ -6920949819317772250L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (Ꮸ != (31030L ^ -6920949819317772250L)) {
                              if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var10003 = var1.remaining();
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case 1552365579:
                                       default:
                                          hashByteBuffer(this, var1, var1.position(), var10003, var2);
                                          return var2;
                                       case 1729431368:
                                          var10005 = (24614L ^ 7067347951051097891L) / (3941L ^ 3610870548796619288L);
                                    }
                                 }
                              }

                              var10004 = 19343 ^ -785508741;
                           }
                        }
                     }

                     var10003 = 13579 ^ -1950499786;
                  }
               }
            }

            var10001 = 14398 ^ 402236913;
         }
      }
   }

   public long[] hashShorts(short[] var1) {
      while (true) {
         long var7;
         int var10001 = (var7 = Ꮸ - (7871L ^ -3449005585093215702L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (7871L ^ -3449005585093215702L)) {
            if (var10001 == (5295 ^ 5294)) {
               long[] var2 = this.newResultArray();

               while (true) {
                  long var8;
                  int var10002 = (var8 = Ꮸ - (12912L ^ -1241218405700130617L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (Ꮸ != (12912L ^ -1241218405700130617L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        long var5 = UnsafeAccess.SHORT_BASE;
                        long var10003 = var1.length * (8L >>> "\u0000\u0000".length());
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -512293217:
                                 var10005 = 2773L ^ -3355023499175766689L;
                                 break;
                              case 672611497:
                                 var10005 = 6339316348882179740L >>> "\u0000\u0000".length();
                                 break;
                              case 1552365579:
                              default:
                                 unsafeHash(this, var1, var5, var10003, var2);
                                 return var2;
                           }

                           var10005 /= 9502L ^ -745527137273252805L;
                        }
                     }

                     var10002 = 903 ^ 1145874109;
                  }
               }
            }

            var10001 = 10893 ^ -210258001;
         }
      }
   }

   public void hashBooleans(boolean[] var1, long[] var2) {
      while (true) {
         long var4;
         int var10002 = (var4 = Ꮸ - (20589L ^ -6385651599506480050L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
         if (Ꮸ != (20589L ^ -6385651599506480050L)) {
            if (var10002 == (19190 ^ 19191)) {
               long var10003 = var1.length;
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case 519578450:
                        var10005 = (31302L ^ 8194346814004235684L) / (544L ^ 7271663598835958693L);
                        break;
                     case 1552365579:
                     default:
                        unsafeHash(this, var1, UnsafeAccess.BOOLEAN_BASE, var10003, var2);
                        return;
                  }
               }
            }

            var10002 = 12279 ^ 2038325963;
         }
      }
   }

   public long[] hashBooleans(boolean[] var1, int var2, int var3) {
      while (true) {
         long var11;
         int var10003 = (var11 = Ꮸ - (1612495217440765328L >>> "\u0000\u0000".length())) == 0L ? 0 : (var11 < 0L ? -1 : 1);
         if (var10003 != 0) {
            if (var10003 == (12098 ^ 12099)) {
               Util.checkArrayOffs(var1.length, var2, var3);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case 391736242:
                        var10001 = 3246L ^ -7678340667306125181L;
                        break;
                     case 1552365579:
                     default:
                        long[] var4 = this.newResultArray();

                        while (true) {
                           long var12;
                           int var10002 = (var12 = Ꮸ - (21728L ^ -3738364822496212085L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                           if (Ꮸ != (21728L ^ -3738364822496212085L)) {
                              if (var10002 == (3762 ^ 3763)) {
                                 long var7 = UnsafeAccess.BOOLEAN_BASE + var2;
                                 long var9 = var3;
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -738918119:
                                          var10005 = 7775L ^ 7789721119444106915L;
                                          break;
                                       case 1552365579:
                                       default:
                                          unsafeHash(this, var1, var7, var9, var4);
                                          return var4;
                                       case 1925214794:
                                          var10005 = 18129L ^ -5749188825422040244L;
                                    }

                                    var10005 /= -4213680221358441372L >>> "\u0000\u0000".length();
                                 }
                              }

                              var10002 = 11008 ^ 1563552441;
                           }
                        }
                     case 1986476976:
                        var10001 = 28767L ^ -8643939903310673660L;
                  }

                  var10001 /= 13029L ^ 5030403613484595023L;
               }
            }

            var10003 = 30665 ^ 1918325164;
         }
      }
   }

   public long[] hashInts(int[] var1) {
      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (1171508361708230260L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               long[] var2 = this.newResultArray();
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1471397444:
                        var10002 = 26344L ^ -4727729002565638414L;
                        break;
                     case 289586951:
                        var10002 = 7805641526800990328L >>> "\u0000\u0000".length();
                        break;
                     case 1552365579:
                     default:
                        while (true) {
                           long var7;
                           int var10005 = (var7 = Ꮸ - (22757L ^ 8560736168445059467L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                           if (Ꮸ != (22757L ^ 8560736168445059467L)) {
                              if (var10005 == (5061 ^ -5062)) {
                                 unsafeHash(this, var1, UnsafeAccess.INT_BASE, var1.length * (16L >>> "\u0000\u0000".length()), var2);
                                 return var2;
                              }

                              var10005 = 18945 ^ 995328436;
                           }
                        }
                     case 1902870814:
                        var10002 = 3919749783920368688L >>> "\u0000\u0000".length();
                  }

                  var10002 /= 21881L ^ 4712765011943617119L;
               }
            }

            var10001 = 28670 ^ -1859177581;
         }
      }
   }

   public long[] hashMemory(long var1, long var3) {
      while (true) {
         long var8;
         int var10001 = (var8 = Ꮸ - (29196L ^ -5239537843185713693L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (29196L ^ -5239537843185713693L)) {
            if (var10001 == (14210 ^ 14211)) {
               long[] var5 = this.newResultArray();
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case -506381537:
                        var10005 = 27253L ^ -1577116373603947924L;
                        break;
                     case 805306624:
                        var10005 = 29091L ^ 6707121981503156328L;
                        break;
                     case 1552365579:
                     default:
                        unsafeHash(this, null, var1, var3, var5);
                        return var5;
                     case 2124453303:
                        var10005 = 4783201179370916204L >>> "\u0000\u0000".length();
                  }

                  var10005 /= 28714L ^ -4927378472873998227L;
               }
            }

            var10001 = -1075640404 >>> "\u0000\u0000".length();
         }
      }
   }

   public void hashBytes(ByteBuffer var1, int var2, int var3, long[] var4) {
      while (true) {
         long var8;
         int var10001 = (var8 = Ꮸ - (31423L ^ 4214933594683656120L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (31423L ^ 4214933594683656120L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var9;
                  int var10003 = (var9 = Ꮸ - (24908L ^ -437236084838424820L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (Ꮸ != (24908L ^ -437236084838424820L)) {
                     if (var10003 == (12145 ^ 12144)) {
                        Util.checkArrayOffs(var1.capacity(), var2, var3);

                        while (true) {
                           long var10;
                           int var10005 = (var10 = Ꮸ - (-6241929177661211168L >>> "\u0000\u0000".length())) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                           if (var10005 != 0) {
                              if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 hashByteBuffer(this, var1, var2, var3, var4);
                                 return;
                              }

                              var10005 = 5469 ^ 262685927;
                           }
                        }
                     }

                     var10003 = 12072 ^ -708598901;
                  }
               }
            }

            var10001 = 23458 ^ -1215521227;
         }
      }
   }

   public void hashChars(char[] var1, int var2, int var3, long[] var4) {
      while (true) {
         long var9;
         int var10003 = (var9 = Ꮸ - (2118L ^ -5379910795692369702L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (2118L ^ -5379910795692369702L)) {
            if (var10003 == (14400 ^ 14401)) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var10;
                  int var10002 = (var10 = Ꮸ - (17180L ^ -3828850208320652819L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (17180L ^ -3828850208320652819L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        long var6 = UnsafeAccess.CHAR_BASE + var2 * (16912L ^ 16914L);
                        long var8 = var3 * (8L >>> "\u0000\u0000".length());
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case 1293694021:
                                 var10005 = (7701L ^ -2557330465934756378L) / (-3346208982428534480L >>> "\u0000\u0000".length());
                                 break;
                              case 1552365579:
                              default:
                                 unsafeHash(this, var1, var6, var8, var4);
                                 return;
                           }
                        }
                     }

                     var10002 = 9354 ^ 1296690254;
                  }
               }
            }

            var10003 = 9469 ^ -1540909369;
         }
      }
   }

   public void hashBytes(byte[] var1, int var2, int var3, long[] var4) {
      int var10000 = var1.length;
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case 193163360:
               var10003 = (4445L ^ 6175257555234971491L) / (24591L ^ -3821822170083610657L);
               break;
            case 1552365579:
            default:
               Util.checkArrayOffs(var10000, var2, var3);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1660543115:
                        var10002 = 3998L ^ 9173856585297898492L;
                        break;
                     case 613681975:
                        var10002 = 6463L ^ -1724874356128278395L;
                        break;
                     case 1543265436:
                        var10002 = 13176L ^ 8809001847833896675L;
                        break;
                     case 1552365579:
                     default:
                        while (true) {
                           long var7;
                           int var10005 = (var7 = Ꮸ - (5066L ^ 735880025436968922L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                           if (Ꮸ != (5066L ^ 735880025436968922L)) {
                              if (var10005 == (32612 ^ 32613)) {
                                 unsafeHash(this, var1, UnsafeAccess.BYTE_BASE + var2, var3, var4);
                                 return;
                              }

                              var10005 = 8959 ^ -1414196873;
                           }
                        }
                  }

                  var10002 /= 5914L ^ -7250512407029684961L;
               }
         }
      }
   }

   public <T extends CharSequence> long[] hashChars(T var1, int var2, int var3) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1173370242:
               var10001 = 322L ^ 5144374583944260427L;
               break;
            case 69760006:
               var10001 = 10225L ^ -8867758555120377508L;
               break;
            case 950509832:
               var10001 = 3528L ^ 3337624288184766016L;
               break;
            case 1552365579:
            default:
               while (true) {
                  long var10;
                  int var10003 = (var10 = Ꮸ - (15031L ^ -6144476921913817000L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (15031L ^ -6144476921913817000L)) {
                     if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        Util.checkArrayOffs(var1.length(), var2, var3);

                        while (true) {
                           long var11;
                           int var5 = (var11 = Ꮸ - (18749L ^ 1008043923406624362L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (18749L ^ 1008043923406624362L)) {
                              if (var5 == (6846 ^ 6847)) {
                                 long[] var4 = this.newResultArray();

                                 while (true) {
                                    long var12;
                                    int var10005 = (var12 = Ꮸ - (19658L ^ 549300413653927237L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                    if (Ꮸ != (19658L ^ 549300413653927237L)) {
                                       if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          hashNativeChars(this, var1, var2, var3, var4);
                                          return var4;
                                       }

                                       var10005 = 32156 ^ 1951564804;
                                    }
                                 }
                              }

                              int var6 = 26745 ^ -757797421;
                           }
                        }
                     }

                     var10003 = 15421 ^ -720089029;
                  }
               }
         }

         var10001 /= 16517L ^ -3342960982236940859L;
      }
   }

   public void hashMemory(long var1, long var3, long[] var5) {
      long var10005 = Ꮸ;

      while (true) {
         switch ((int)var10005) {
            case -1979468729:
               var10005 = 12105L ^ -3597624183276273977L;
               break;
            case -1750355901:
               var10005 = 9598L ^ 8228475878721688007L;
               break;
            case 1552365579:
            default:
               unsafeHash(this, null, var1, var3, var5);
               return;
         }

         var10005 /= 5105L ^ -8913791846357925050L;
      }
   }

   public long[] hashBytes(ByteBuffer var1, int var2, int var3) {
      while (true) {
         long var8;
         int var10001 = (var8 = Ꮸ - (24112L ^ 7564145455519354504L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (24112L ^ 7564145455519354504L)) {
            if (var10001 == (13702 ^ 13703)) {
               int var10000 = var1.capacity();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -204707222:
                        var10003 = 7153L ^ -7512754911724100682L;
                        break;
                     case 468090350:
                        var10003 = 30563L ^ -7891663370709129975L;
                        break;
                     case 1552365579:
                     default:
                        Util.checkArrayOffs(var10000, var2, var3);
                        long var6 = Ꮸ;

                        while (true) {
                           switch ((int)var6) {
                              case -1346045184:
                                 var6 = (13216L ^ -7790652221340250645L) / (-4197920664455680784L >>> "\u0000\u0000".length());
                                 break;
                              case 1552365579:
                              default:
                                 long[] var4 = this.newResultArray();
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case -1668598291:
                                          var10005 = (8295L ^ 7833031231655814549L) / (12740L ^ -2362557471961955193L);
                                          break;
                                       case 1552365579:
                                       default:
                                          hashByteBuffer(this, var1, var2, var3, var4);
                                          return var4;
                                    }
                                 }
                           }
                        }
                  }

                  var10003 /= 12176L ^ -1877014379066898976L;
               }
            }

            var10001 = 30711 ^ 728063447;
         }
      }
   }

   static void hashNativeChars(LongTupleHashFunction var0, CharSequence var1, int var2, int var3, long[] var4) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -191428476:
               var10002 = 31527L ^ -287785937287207080L;
               break;
            case 1552365579:
            default:
               long var10003 = var2 * (30002L ^ 30000L);
               long var10004 = var3 * (19552L ^ 19554L);
               long var10006 = Ꮸ;

               while (true) {
                  switch ((int)var10006) {
                     case -84751237:
                        var10006 = 10828L ^ 9205164193698006133L;
                        break;
                     case 1423284781:
                        var10006 = 11955L ^ -2038965373887280912L;
                        break;
                     case 1552365579:
                     default:
                        var0.hash(var1, CHAR_SEQ_ACCESS, var10003, var10004, var4);
                        return;
                     case 2002175666:
                        var10006 = -496295250839960860L >>> "\u0000\u0000".length();
                  }

                  var10006 /= 32661L ^ -4764511217679915581L;
               }
            case 1626029033:
               var10002 = 16050L ^ 3474121689643526089L;
         }

         var10002 /= 1321969311575921836L >>> "\u0000\u0000".length();
      }
   }

   private static void hashByteBuffer(LongTupleHashFunction var0, ByteBuffer var1, int var2, int var3, long[] var4) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1536203767:
               var10001 = 10412L ^ -2952857539855211706L;
               break;
            case -722202936:
               var10001 = 6630988166488896564L >>> "\u0000\u0000".length();
               break;
            case 1443709118:
               var10001 = 19600L ^ -158058360914518080L;
               break;
            case 1552365579:
            default:
               if (var1.hasArray()) {
                  while (true) {
                     long var20;
                     int var10002 = (var20 = Ꮸ - (30505L ^ 2382570507479773498L)) == 0L ? 0 : (var20 < 0L ? -1 : 1);
                     if (Ꮸ != (30505L ^ 2382570507479773498L)) {
                        if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           while (true) {
                              long var21;
                              var10002 = (var21 = Ꮸ - (23525L ^ -2143136836433396250L)) == 0L ? 0 : (var21 < 0L ? -1 : 1);
                              if (Ꮸ != (23525L ^ -2143136836433396250L)) {
                                 if (var10002 == (24188 ^ 24189)) {
                                    long var9 = UnsafeAccess.BYTE_BASE;

                                    while (true) {
                                       long var22;
                                       int var10004 = (var22 = Ꮸ - (30551L ^ -5788440446688761014L)) == 0L ? 0 : (var22 < 0L ? -1 : 1);
                                       if (Ꮸ != (30551L ^ -5788440446688761014L)) {
                                          if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             while (true) {
                                                long var23;
                                                int var10005 = (var23 = Ꮸ - (20619L ^ -7933822671333124342L)) == 0L ? 0 : (var23 < 0L ? -1 : 1);
                                                if (Ꮸ != (20619L ^ -7933822671333124342L)) {
                                                   if (var10005 == (17158 ^ 17159)) {
                                                      unsafeHash(var0, var1.array(), var9 + var1.arrayOffset() + var2, var3, var4);
                                                      return;
                                                   }

                                                   var10005 = 561819264 >>> "\u0000\u0000".length();
                                                }
                                             }
                                          }

                                          var10004 = 19060 ^ -1668319342;
                                       }
                                    }
                                 }

                                 var10002 = 19927 ^ -73823390;
                              }
                           }
                        }

                        var10002 = 32297 ^ -1595061515;
                     }
                  }
               } else if (var1 instanceof DirectBuffer) {
                  DirectBuffer var10 = (DirectBuffer)var1;
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case 886385503:
                           var10003 = 13220L ^ 8636576250936828532L;
                           break;
                        case 1400863215:
                           var10003 = 19432L ^ 8723890453616999681L;
                           break;
                        case 1552365579:
                        default:
                           while (true) {
                              long var24;
                              int var18 = (var24 = Ꮸ - (5992L ^ 8094716422694871551L)) == 0L ? 0 : (var24 < 0L ? -1 : 1);
                              if (Ꮸ != (5992L ^ 8094716422694871551L)) {
                                 if (var18 == (24866 ^ -24867)) {
                                    unsafeHash(var0, null, var10.address() + var2, var3, var4);
                                    return;
                                 }

                                 var18 = 24010 ^ -1051204508;
                              }
                           }
                     }

                     var10003 /= 16713L ^ 7444253745471597687L;
                  }
               } else {
                  while (true) {
                     long var25;
                     int var11 = (var25 = Ꮸ - (18630L ^ -4857358137959473559L)) == 0L ? 0 : (var25 < 0L ? -1 : 1);
                     if (Ꮸ != (18630L ^ -4857358137959473559L)) {
                        if (var11 == (29522 ^ 29523)) {
                           long var14 = var2;
                           long var16 = var3;
                           long var10006 = Ꮸ;

                           while (true) {
                              switch ((int)var10006) {
                                 case 1552365579:
                                 default:
                                    var0.hash(var1, BYTE_BUF_ACCESS, var14, var16, var4);
                                    return;
                                 case 1853352022:
                                    var10006 = (22912L ^ -6790694021193807949L) / (-9153751513199705436L >>> "\u0000\u0000".length());
                              }
                           }
                        }

                        var11 = 32242 ^ -2129056463;
                     }
                  }
               }
         }

         var10001 /= 9288L ^ -2398659765175671003L;
      }
   }

   public long[] hashBoolean(boolean var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -991184834:
               var10001 = (6451868029588919804L >>> "\u0000\u0000".length()) / (5129L ^ 2245916870272106885L);
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();
               byte var5;
               if (var1) {
                  var10001 = Ꮸ;

                  label44:
                  while (true) {
                     switch ((int)var10001) {
                        case -656894550:
                           var10001 = (2574L ^ -1118678436338262198L) / (28921L ^ 3052277836670685426L);
                           break;
                        case 1552365579:
                        default:
                           var5 = UnsafeAccess.TRUE_BYTE_VALUE;
                           break label44;
                     }
                  }
               } else {
                  while (true) {
                     long var8;
                     int var3 = (var8 = Ꮸ - (12459L ^ -2828632287613515444L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                     if (Ꮸ != (12459L ^ -2828632287613515444L)) {
                        if (var3 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var5 = UnsafeAccess.FALSE_BYTE_VALUE;
                           break;
                        }

                        int var4 = 23141 ^ -635835112;
                     }
                  }
               }

               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case 1281762753:
                        var10003 = 29398L ^ 5192826350900595421L;
                        break;
                     case 1441599600:
                        var10003 = 28766L ^ -6295546312940711881L;
                        break;
                     case 1552365579:
                     default:
                        this.hashByte(var5, var2);
                        return var2;
                  }

                  var10003 /= 29585L ^ -5145904247939434978L;
               }
         }
      }
   }

   public void hashShorts(short[] var1, long[] var2) {
      while (true) {
         long var5;
         int var10002 = (var5 = Ꮸ - (-3067291143640181176L >>> "\u0000\u0000".length())) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (var10002 != 0) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var6;
                  int var10005 = (var6 = Ꮸ - (4035L ^ -9064879227291617304L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                  if (Ꮸ != (4035L ^ -9064879227291617304L)) {
                     if (var10005 == (31980 ^ 31981)) {
                        unsafeHash(this, var1, UnsafeAccess.SHORT_BASE, var1.length * (25745L ^ 25747L), var2);
                        return;
                     }

                     var10005 = 24129 ^ 1537313016;
                  }
               }
            }

            var10002 = 6795 ^ -1366882352;
         }
      }
   }

   public abstract <T> void hash(T var1, Access<T> var2, long var3, long var5, long[] var7);

   public abstract void hashShort(short var1, long[] var2);

   public long[] hashLong(long var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -570136232:
               var10001 = (16570L ^ -3781353579723480019L) / (29696L ^ -7247939329800578888L);
               break;
            case 1552365579:
            default:
               long[] var3 = this.newResultArray();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -1522080875:
                        var10003 = 1055209937531034428L >>> "\u0000\u0000".length();
                        break;
                     case -660599833:
                        var10003 = 14668L ^ 5733234467847936260L;
                        break;
                     case -323482721:
                        var10003 = 1735L ^ 8607368906667438916L;
                        break;
                     case 1552365579:
                     default:
                        this.hashLong(var1, var3);
                        return var3;
                  }

                  var10003 /= 2862L ^ 6264078773410120808L;
               }
         }
      }
   }

   public <T extends CharSequence> void hashChars(T var1, int var2, int var3, long[] var4) {
      while (true) {
         long var8;
         int var10001 = (var8 = Ꮸ - (13634L ^ 3181669671851127285L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (13634L ^ 3181669671851127285L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var9;
                  int var10003 = (var9 = Ꮸ - (13889L ^ -2743156538701118587L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (Ꮸ != (13889L ^ -2743156538701118587L)) {
                     if (var10003 == (15283 ^ 15282)) {
                        Util.checkArrayOffs(var1.length(), var2, var3);
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -570430729:
                                 var10005 = 21794L ^ -4948138449061852954L;
                                 break;
                              case 10082986:
                                 var10005 = -5191693026207640444L >>> "\u0000\u0000".length();
                                 break;
                              case 1552365579:
                              default:
                                 hashNativeChars(this, var1, var2, var3, var4);
                                 return;
                           }

                           var10005 /= 11916L ^ -7428912712183658604L;
                        }
                     }

                     var10003 = 25109 ^ -1284878611;
                  }
               }
            }

            var10001 = 22518 ^ 2020066959;
         }
      }
   }

   protected LongTupleHashFunction() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1749214548:
               var10001 = 25328L ^ 8354595420871533333L;
               break;
            case 340931990:
               var10001 = 7409L ^ 4736261398316907602L;
               break;
            case 1552365579:
            default:
               super();
               return;
         }

         var10001 /= 31525L ^ -2514029950876713770L;
      }
   }

   public void hashBytes(ByteBuffer var1, long[] var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -752564003:
               var10003 = 7642L ^ 9218893339824045378L;
               break;
            case -364280315:
               var10003 = 1652L ^ -8109448999883737945L;
               break;
            case 1552365579:
            default:
               int var10002 = var1.position();
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case -1284422709:
                        var10004 = 18309L ^ 6588723736879737892L;
                        break;
                     case -812270988:
                        var10004 = 16582L ^ -7236407602750909014L;
                        break;
                     case 1552365579:
                     default:
                        while (true) {
                           long var6;
                           int var10005 = (var6 = Ꮸ - (14262L ^ -5975232384710056938L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                           if (Ꮸ != (14262L ^ -5975232384710056938L)) {
                              if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 hashByteBuffer(this, var1, var10002, var1.remaining(), var2);
                                 return;
                              }

                              var10005 = 8036 ^ 225171757;
                           }
                        }
                  }

                  var10004 /= 5596L ^ -6384943885699858119L;
               }
            case 1608617199:
               var10003 = 24439L ^ -6624300702830535240L;
         }

         var10003 /= 8453664058694901576L >>> "\u0000\u0000".length();
      }
   }

   public void hashLongs(long[] var1, long[] var2) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -42968522:
               var10002 = (7194L ^ 4490117460007018620L) / (4099L ^ -686323875440403512L);
               break;
            case 1552365579:
            default:
               while (true) {
                  long var4;
                  int var10005 = (var4 = Ꮸ - (11415L ^ 6291960142643913735L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (11415L ^ 6291960142643913735L)) {
                     if (var10005 == (5139 ^ 5138)) {
                        unsafeHash(this, var1, UnsafeAccess.LONG_BASE, var1.length * (14820L ^ 14828L), var2);
                        return;
                     }

                     var10005 = 7082 ^ -1928261870;
                  }
               }
         }
      }
   }

   public long[] hashBooleans(boolean[] var1) {
      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (15695L ^ -1818327045728573833L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (15695L ^ -1818327045728573833L)) {
            if (var10001 == (811 ^ 810)) {
               long[] var2 = this.newResultArray();

               while (true) {
                  long var7;
                  int var10002 = (var7 = Ꮸ - (9789L ^ 5585459922680512978L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (9789L ^ 5585459922680512978L)) {
                     if (var10002 == (13278 ^ 13279)) {
                        while (true) {
                           long var8;
                           int var10005 = (var8 = Ꮸ - (25283L ^ -6710713313608315130L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                           if (Ꮸ != (25283L ^ -6710713313608315130L)) {
                              if (var10005 == (22671 ^ 22670)) {
                                 unsafeHash(this, var1, UnsafeAccess.BOOLEAN_BASE, var1.length, var2);
                                 return var2;
                              }

                              var10005 = 26656 ^ -150953330;
                           }
                        }
                     }

                     var10002 = 12324 ^ 2064542117;
                  }
               }
            }

            var10001 = 31268 ^ -267760028;
         }
      }
   }

   public long[] hashChar(char var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1150495758:
               var10001 = 20706L ^ -67536888884169533L;
               break;
            case -322221652:
               var10001 = 26931L ^ -9207675681017369441L;
               break;
            case 1523332783:
               var10001 = 4750L ^ -205224772694833146L;
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();

               while (true) {
                  long var5;
                  int var10003 = (var5 = Ꮸ - (9660L ^ 6597855588656470125L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (9660L ^ 6597855588656470125L)) {
                     if (var10003 == (8438 ^ 8439)) {
                        this.hashChar(var1, var2);
                        return var2;
                     }

                     var10003 = 1773 ^ 1357455532;
                  }
               }
         }

         var10001 /= 21133L ^ 4195731404871882664L;
      }
   }

   public void hashChars(String var1, long[] var2) {
      while (true) {
         long var6;
         int var10000 = (var6 = Ꮸ - (-4307539769883832152L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (var10000 != 0) {
            if (var10000 == (22138 ^ 22139)) {
               StringHash var4 = Util.VALID_STRING_HASH;
               int var10003 = "".length() >>> "\u0000\u0000".length();
               long var10005 = Ꮸ;

               while (true) {
                  switch ((int)var10005) {
                     case -2009001283:
                        var10005 = -2596930727137352024L >>> "\u0000\u0000".length();
                        break;
                     case -816188746:
                        var10005 = 15560L ^ -5308817486230928891L;
                        break;
                     case -333352705:
                        var10005 = 27675L ^ 2748297301390529245L;
                        break;
                     case 1552365579:
                     default:
                        int var10004 = var1.length();
                        long var10006 = Ꮸ;

                        while (true) {
                           switch ((int)var10006) {
                              case -338562675:
                                 var10006 = (12410L ^ -3521012996959505578L) / (2288L ^ -4160411021808640524L);
                                 break;
                              case 1552365579:
                              default:
                                 var4.hash(var1, this, var10003, var10004, var2);
                                 return;
                           }
                        }
                  }

                  var10005 /= 2707L ^ -1133878079854996533L;
               }
            }

            var10000 = 3863 ^ -1712651880;
         }
      }
   }

   private static void unsafeHash(LongTupleHashFunction var0, Object var1, long var2, long var4, long[] var6) {
      while (true) {
         long var9;
         int var10002 = (var9 = Ꮸ - (5428L ^ -6164934652210965818L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (5428L ^ -6164934652210965818L)) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               long var10006 = Ꮸ;

               while (true) {
                  switch ((int)var10006) {
                     case -1626836583:
                        var10006 = 5983L ^ 6417816462984893873L;
                        break;
                     case -665127611:
                        var10006 = 28835L ^ -7275418721273902383L;
                        break;
                     case -591324467:
                        var10006 = 28953L ^ -672903435193439892L;
                        break;
                     case 1552365579:
                     default:
                        var0.hash(var1, OBJECT_ACCESS, var2, var4, var6);
                        return;
                  }

                  var10006 /= -2911446991567014236L >>> "\u0000\u0000".length();
               }
            }

            var10002 = 15004 ^ 1905777954;
         }
      }
   }

   public abstract void hashChar(char var1, long[] var2);

   public void hashBooleans(boolean[] var1, int var2, int var3, long[] var4) {
      int var10000 = var1.length;
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case 133212729:
               var10003 = 19959L ^ 4625426720050579776L;
               break;
            case 1312027070:
               var10003 = 22029L ^ -7313606728187193442L;
               break;
            case 1552365579:
            default:
               Util.checkArrayOffs(var10000, var2, var3);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case 693515943:
                        var10002 = 17513L ^ -7556642188068647997L;
                        break;
                     case 1325196448:
                        var10002 = 10315L ^ 4108627771268635740L;
                        break;
                     case 1552365579:
                     default:
                        var10002 = UnsafeAccess.BOOLEAN_BASE + var2;

                        while (true) {
                           long var9;
                           int var10005 = (var9 = Ꮸ - (12356L ^ -4751762607020985166L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (Ꮸ != (12356L ^ -4751762607020985166L)) {
                              if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 unsafeHash(this, var1, var10002, var3, var4);
                                 return;
                              }

                              var10005 = 10856 ^ 2137196708;
                           }
                        }
                  }

                  var10002 /= 24295L ^ -7192999835662138341L;
               }
         }

         var10003 /= 23954L ^ 2918428406146213821L;
      }
   }

   public long[] hashInt(int var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -571157068:
               var10001 = 18023L ^ 6356241705488110748L;
               break;
            case 1447247898:
               var10001 = 1583L ^ 1473314428481467815L;
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();

               while (true) {
                  long var5;
                  int var10003 = (var5 = Ꮸ - (21758L ^ 1011161965598426743L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (21758L ^ 1011161965598426743L)) {
                     if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        this.hashInt(var1, var2);
                        return var2;
                     }

                     var10003 = 13048 ^ 701383503;
                  }
               }
            case 1965563910:
               var10001 = 2640L ^ 8528326020802547257L;
         }

         var10001 /= 5226L ^ -1256073613239550965L;
      }
   }

   public long[] hashLongs(long[] var1) {
      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (-8195473199695365400L >>> "\u0000\u0000".length())) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == (22395 ^ 22394)) {
               long[] var2 = this.newResultArray();
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -168197628:
                        var10002 = 22914L ^ -6033045297440548098L;
                        break;
                     case 710237972:
                        var10002 = 24212L ^ -945453569607292917L;
                        break;
                     case 1552365579:
                     default:
                        long var10003 = var1.length * (27730L ^ 27738L);
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case 1107617188:
                                 var10005 = 4521L ^ -2517157232947859994L;
                                 break;
                              case 1216459421:
                                 var10005 = 22176L ^ 5794116134629764797L;
                                 break;
                              case 1552365579:
                              default:
                                 unsafeHash(this, var1, UnsafeAccess.LONG_BASE, var10003, var2);
                                 return var2;
                              case 1984993679:
                                 var10005 = -5476903961569176180L >>> "\u0000\u0000".length();
                           }

                           var10005 /= 4616L ^ 4837661428384186538L;
                        }
                  }

                  var10002 /= 4826022544561495188L >>> "\u0000\u0000".length();
               }
            }

            var10001 = 23031 ^ 494085465;
         }
      }
   }

   public void hashBoolean(boolean var1, long[] var2) {
      byte var4;
      if (var1) {
         while (true) {
            long var8;
            var4 = (var8 = Ꮸ - (30079L ^ -5466706100066294600L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
            if (Ꮸ != (30079L ^ -5466706100066294600L)) {
               if (var4 == (32697 ^ 32696)) {
                  var4 = UnsafeAccess.TRUE_BYTE_VALUE;
                  break;
               }

               var4 = 14342 ^ -364634517;
            }
         }
      } else {
         while (true) {
            long var9;
            var4 = (var9 = Ꮸ - (17025L ^ -1803009066905813911L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
            if (Ꮸ != (17025L ^ -1803009066905813911L)) {
               if (var4 == (6306 ^ 6307)) {
                  var4 = UnsafeAccess.FALSE_BYTE_VALUE;
                  break;
               }

               var4 = 31512 ^ -503304553;
            }
         }
      }

      while (true) {
         long var10;
         int var10003 = (var10 = Ꮸ - (15851L ^ 6735156316462089376L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (15851L ^ 6735156316462089376L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               this.hashByte((byte)var4, var2);
               return;
            }

            var10003 = 25246 ^ -783009442;
         }
      }
   }

   static {
      while (true) {
         long var9;
         int var10000 = (var9 = Ꮸ - (22251L ^ 4726217669385714175L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (22251L ^ 4726217669385714175L)) {
            if (var10000 == (26939 ^ 26938)) {
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case 52996876:
                        var10001 = (173L ^ 6224736944020492851L) / (229L ^ -9099123095015319877L);
                        break;
                     case 1552365579:
                     default:
                        OBJECT_ACCESS = UnsafeAccess.INSTANCE;

                        while (true) {
                           long var10;
                           var10000 = (var10 = Ꮸ - (2329L ^ 6309948401326239389L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                           if (Ꮸ != (2329L ^ 6309948401326239389L)) {
                              if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 CharSequenceAccess var3 = CharSequenceAccess.nativeCharSequenceAccess();
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -1980146437:
                                          var10001 = 18740L ^ 8082790125765528912L;
                                          break;
                                       case -479081294:
                                          var10001 = 21936L ^ 8923625006827377214L;
                                          break;
                                       case 115549709:
                                          var10001 = 31907L ^ 4027390920683301789L;
                                          break;
                                       case 1552365579:
                                       default:
                                          CHAR_SEQ_ACCESS = var3;
                                          long var4 = Ꮸ;

                                          while (true) {
                                             switch ((int)var4) {
                                                case 401743777:
                                                   var4 = (29041L ^ -974112682019675906L) / (28837L ^ 2186691601039412030L);
                                                   break;
                                                case 1552365579:
                                                default:
                                                   var10001 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10001) {
                                                         case -1119309390:
                                                            var10001 = 21892L ^ -6734671154882836359L;
                                                            break;
                                                         case -666410460:
                                                            var10001 = 18051L ^ -1724864133924193086L;
                                                            break;
                                                         case 1552365579:
                                                         default:
                                                            BYTE_BUF_ACCESS = ByteBufferAccess.INSTANCE;
                                                            return;
                                                      }

                                                      var10001 /= 2175656290427003248L >>> "\u0000\u0000".length();
                                                   }
                                             }
                                          }
                                    }

                                    var10001 /= 1800L ^ 4039328692824299165L;
                                 }
                              }

                              var10000 = 25590 ^ 1891403742;
                           }
                        }
                  }
               }
            }

            var10000 = 2381 ^ -1297905518;
         }
      }
   }

   public static LongTupleHashFunction xx128() {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 739786712:
               var10000 = 24068L ^ 4525073268207527846L;
               break;
            case 1215297486:
               var10000 = 11048L ^ -1729274254683969817L;
               break;
            case 1552365579:
            default:
               return XXH3.asLongTupleHashFunctionWithoutSeed();
            case 2007888585:
               var10000 = 7480394762737118180L >>> "\u0000\u0000".length();
         }

         var10000 /= 21377L ^ 8574010299195506871L;
      }
   }

   public long[] hashChars(char[] var1) {
      while (true) {
         long var5;
         int var10001 = (var5 = Ꮸ - (16542L ^ 9125691849921844380L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (16542L ^ 9125691849921844380L)) {
            if (var10001 == (23923 ^ -23924)) {
               long[] var2 = this.newResultArray();
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case 33533350:
                        var10002 = (10022L ^ 5413890458210359324L) / (30094L ^ -7679084983021937864L);
                        break;
                     case 1552365579:
                     default:
                        while (true) {
                           long var6;
                           int var10005 = (var6 = Ꮸ - (29276L ^ 8461537861251620039L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                           if (Ꮸ != (29276L ^ 8461537861251620039L)) {
                              if (var10005 == (1786 ^ -1787)) {
                                 unsafeHash(this, var1, UnsafeAccess.CHAR_BASE, var1.length * (8L >>> "\u0000\u0000".length()), var2);
                                 return var2;
                              }

                              var10005 = 29231 ^ 824870380;
                           }
                        }
                  }
               }
            }

            var10001 = 18277 ^ -1735634380;
         }
      }
   }

   public abstract void hashInt(int var1, long[] var2);

   public long[] hashVoid() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -907338798:
               var10001 = 13426L ^ -2347259933622576034L;
               break;
            case -42078897:
               var10001 = -8233943193313847200L >>> "\u0000\u0000".length();
               break;
            case 1552365579:
            default:
               long[] var1 = this.newResultArray();

               while (true) {
                  long var4;
                  int var10002 = (var4 = Ꮸ - (9806L ^ -2417229388164592424L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (9806L ^ -2417229388164592424L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        this.hashVoid(var1);
                        return var1;
                     }

                     var10002 = 15403 ^ 1286732083;
                  }
               }
            case 1753845622:
               var10001 = 8439710162181797668L >>> "\u0000\u0000".length();
         }

         var10001 /= 1839843341208005776L >>> "\u0000\u0000".length();
      }
   }

   public void hashLongs(long[] var1, int var2, int var3, long[] var4) {
      while (true) {
         long var8;
         int var10003 = (var8 = Ꮸ - (19394L ^ -8040932983309530110L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (19394L ^ -8040932983309530110L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               Util.checkArrayOffs(var1.length, var2, var3);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -866182471:
                        var10002 = 20987L ^ 4783414287084215184L;
                        break;
                     case 1496025252:
                        var10002 = 22610L ^ 4347923983364506867L;
                        break;
                     case 1552365579:
                     default:
                        while (true) {
                           long var9;
                           int var10005 = (var9 = Ꮸ - (16386L ^ -3802841650815369517L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                           if (Ꮸ != (16386L ^ -3802841650815369517L)) {
                              if (var10005 == (18654 ^ 18655)) {
                                 unsafeHash(this, var1, UnsafeAccess.LONG_BASE + var2 * (32L >>> "\u0000\u0000".length()), var3 * (20764L ^ 20756L), var4);
                                 return;
                              }

                              var10005 = 29427 ^ 2137505540;
                           }
                        }
                     case 1577569753:
                        var10002 = 2438L ^ 7291918978436773030L;
                  }

                  var10002 /= 30533L ^ -337710754074459737L;
               }
            }

            var10003 = 212 ^ -1546734595;
         }
      }
   }

   public <T extends CharSequence> long[] hashChars(T var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1734023860:
               var10001 = 28905L ^ 8442505574561593138L;
               break;
            case -101829666:
               var10001 = 28861L ^ 1700039704818409483L;
               break;
            case 336328891:
               var10001 = 13516L ^ 8127716699233784754L;
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();

               while (true) {
                  long var5;
                  int var10004 = (var5 = Ꮸ - (5097L ^ -9005479718965393821L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                  if (Ꮸ != (5097L ^ -9005479718965393821L)) {
                     if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        int var10003 = var1.length();
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -2117644258:
                                 var10005 = (22861L ^ -4203308184118455421L) / (-8524575703214230332L >>> "\u0000\u0000".length());
                                 break;
                              case 1552365579:
                              default:
                                 hashNativeChars(this, var1, "".length() >>> "\u0000\u0000".length(), var10003, var2);
                                 return var2;
                           }
                        }
                     }

                     var10004 = 32391 ^ -218401868;
                  }
               }
         }

         var10001 /= 4681L ^ -1097108044220380985L;
      }
   }

   public void hashInts(int[] var1, int var2, int var3, long[] var4) {
      int var10000 = var1.length;
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case 1035442869:
               var10003 = (-8544959927544108796L >>> "\u0000\u0000".length()) / (29790L ^ -1746453041210474774L);
               break;
            case 1552365579:
            default:
               Util.checkArrayOffs(var10000, var2, var3);

               while (true) {
                  long var9;
                  int var10002 = (var9 = Ꮸ - (21554L ^ 1981040662399924366L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (Ꮸ != (21554L ^ 1981040662399924366L)) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        long var6 = UnsafeAccess.INT_BASE + var2 * (16L >>> "\u0000\u0000".length());
                        var10003 = var3 * (16L >>> "\u0000\u0000".length());
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -1701255746:
                                 var10005 = 30743L ^ -3987778627601817382L;
                                 break;
                              case 1552365579:
                              default:
                                 unsafeHash(this, var1, var6, var10003, var4);
                                 return;
                              case 1853260185:
                                 var10005 = 12612L ^ -894514588472298759L;
                                 break;
                              case 1976594851:
                                 var10005 = 27964L ^ 6058924451039330610L;
                           }

                           var10005 /= 6014360949492812992L >>> "\u0000\u0000".length();
                        }
                     }

                     var10002 = 27912 ^ -483716711;
                  }
               }
         }
      }
   }

   public static LongTupleHashFunction xx128(long var0) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1411715362:
               var10001 = 27034L ^ 6762551657664426697L;
               break;
            case 988085357:
               var10001 = 31717L ^ -5112807674892020161L;
               break;
            case 1552365579:
            default:
               return XXH3.asLongTupleHashFunctionWithSeed(var0);
         }

         var10001 /= 30536L ^ -831742269019945113L;
      }
   }

   public abstract void hashVoid(long[] var1);

   public abstract void hashByte(byte var1, long[] var2);

   public long[] hashBytes(byte[] var1) {
      while (true) {
         long var6;
         int var10001 = (var6 = Ꮸ - (77L ^ -5752480420606217130L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (77L ^ -5752480420606217130L)) {
            if (var10001 == (11347 ^ 11346)) {
               long[] var2 = this.newResultArray();

               while (true) {
                  long var7;
                  int var10002 = (var7 = Ꮸ - (1682L ^ 8762061994442774737L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (1682L ^ 8762061994442774737L)) {
                     if (var10002 == (7277 ^ -7278)) {
                        long var10003 = var1.length;
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -166578724:
                                 var10005 = 3672L ^ 9017205647565363869L;
                                 break;
                              case -152004573:
                                 var10005 = 12031L ^ 4737780982185657832L;
                                 break;
                              case 1552365579:
                              default:
                                 unsafeHash(this, var1, UnsafeAccess.BYTE_BASE, var10003, var2);
                                 return var2;
                           }

                           var10005 /= 16741L ^ 8799528391921615726L;
                        }
                     }

                     var10002 = 21775 ^ -1288389486;
                  }
               }
            }

            var10001 = 16385 ^ -1364622319;
         }
      }
   }

   public abstract int bitsLength();

   public <T> long[] hash(T var1, Access<T> var2, long var3, long var5) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1895194147:
               var10001 = 14603L ^ -7835616936230312726L;
               break;
            case -606883794:
               var10001 = 11630L ^ -8981474836705865395L;
               break;
            case 1552365579:
            default:
               long[] var7 = this.newResultArray();
               long var10006 = Ꮸ;

               while (true) {
                  switch ((int)var10006) {
                     case -1689366982:
                        var10006 = -3393395592205224852L >>> "\u0000\u0000".length();
                        break;
                     case -440498928:
                        var10006 = 21384L ^ 4394618850729886331L;
                        break;
                     case 778551982:
                        var10006 = 6976069804770007496L >>> "\u0000\u0000".length();
                        break;
                     case 1552365579:
                     default:
                        this.hash(var1, var2, var3, var5, var7);
                        return var7;
                  }

                  var10006 /= 1935L ^ 8295255977841574364L;
               }
         }

         var10001 /= 23800L ^ -1996950648743839450L;
      }
   }

   public void hashShorts(short[] var1, int var2, int var3, long[] var4) {
      while (true) {
         long var8;
         int var10003 = (var8 = Ꮸ - (17499L ^ -1677801087524259535L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
         if (Ꮸ != (17499L ^ -1677801087524259535L)) {
            if (var10003 == (12000 ^ 12001)) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var9;
                  int var10002 = (var9 = Ꮸ - (5669187877835868280L >>> "\u0000\u0000".length())) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                  if (var10002 != 0) {
                     if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        while (true) {
                           long var10;
                           int var10005 = (var10 = Ꮸ - (-3412274665848642784L >>> "\u0000\u0000".length())) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                           if (var10005 != 0) {
                              if (var10005 == (3360 ^ 3361)) {
                                 unsafeHash(
                                    this,
                                    var1,
                                    UnsafeAccess.SHORT_BASE + var2 * (8L >>> "\u0000\u0000".length()),
                                    var3 * (8L >>> "\u0000\u0000".length()),
                                    var4
                                 );
                                 return;
                              }

                              var10005 = 16958 ^ 1774389609;
                           }
                        }
                     }

                     var10002 = 26359 ^ -1129971446;
                  }
               }
            }

            var10003 = 3800 ^ -474192456;
         }
      }
   }

   public long[] hashByte(byte var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 519347460:
               var10001 = 5316L ^ 7227682393684586653L;
               break;
            case 810265139:
               var10001 = 3131L ^ -1457137312287530846L;
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case 1133602380:
                        var10003 = (32068L ^ -3445656680805696929L) / (24506L ^ 7285752898457868785L);
                        break;
                     case 1552365579:
                     default:
                        this.hashByte(var1, var2);
                        return var2;
                  }
               }
         }

         var10001 /= 11040L ^ -6118968856778780773L;
      }
   }

   public long[] hashChars(char[] var1, int var2, int var3) {
      while (true) {
         long var9;
         int var10003 = (var9 = Ꮸ - (28226L ^ -6081181255167369042L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (28226L ^ -6081181255167369042L)) {
            if (var10003 == (31711 ^ 31710)) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var10;
                  int var10001 = (var10 = Ꮸ - (11684L ^ 6855339940386586404L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (11684L ^ 6855339940386586404L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        long[] var4 = this.newResultArray();
                        long var10002 = Ꮸ;

                        while (true) {
                           switch ((int)var10002) {
                              case 705336952:
                                 var10002 = 19548L ^ -3685448523806574315L;
                                 break;
                              case 1552365579:
                              default:
                                 while (true) {
                                    long var11;
                                    int var10005 = (var11 = Ꮸ - (18578L ^ 8837069289447317851L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                                    if (Ꮸ != (18578L ^ 8837069289447317851L)) {
                                       if (var10005 == (10228 ^ -10229)) {
                                          unsafeHash(
                                             this,
                                             var1,
                                             UnsafeAccess.CHAR_BASE + var2 * (8L >>> "\u0000\u0000".length()),
                                             var3 * (8L >>> "\u0000\u0000".length()),
                                             var4
                                          );
                                          return var4;
                                       }

                                       var10005 = 27743 ^ 29111705;
                                    }
                                 }
                              case 1770752142:
                                 var10002 = 32729L ^ -6070222145768669193L;
                                 break;
                              case 2113258033:
                                 var10002 = 12892L ^ 6712968970699976647L;
                           }

                           var10002 /= 23863L ^ -233697885685746859L;
                        }
                     }

                     var10001 = 19293 ^ -1397856602;
                  }
               }
            }

            var10003 = 24540 ^ 1169744548;
         }
      }
   }

   public void hashInts(int[] var1, long[] var2) {
      while (true) {
         long var6;
         int var10002 = (var6 = Ꮸ - (15198L ^ 4755551724847373742L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (15198L ^ 4755551724847373742L)) {
            if (var10002 == (30653 ^ 30652)) {
               long var4 = UnsafeAccess.INT_BASE;

               while (true) {
                  long var7;
                  int var10005 = (var7 = Ꮸ - (27459L ^ -1326302205351740280L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (27459L ^ -1326302205351740280L)) {
                     if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        unsafeHash(this, var1, var4, var1.length * (2469L ^ 2465L), var2);
                        return;
                     }

                     var10005 = -410790212 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10002 = -267495176 >>> "\u0000\u0000".length();
         }
      }
   }

   public long[] newResultArray() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (29338L ^ -4247723653258955105L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (29338L ^ -4247723653258955105L)) {
            if (var10001 == (9708 ^ 9709)) {
               return new long[(this.bitsLength() + (16680 ^ 16663)) / (256 >>> "\u0000\u0000".length())];
            }

            var10001 = 29551 ^ -658030019;
         }
      }
   }

   public <T extends CharSequence> void hashChars(T var1, long[] var2) {
      int var10002 = 28704 ^ 28704;
      long var10004 = Ꮸ;

      while (true) {
         switch ((int)var10004) {
            case -225594510:
               var10004 = (25754L ^ -7366371073135191092L) / (2072098437847443600L >>> "\u0000\u0000".length());
               break;
            case 1552365579:
            default:
               while (true) {
                  long var4;
                  int var10005 = (var4 = Ꮸ - (25875L ^ -8724242813048772687L)) == 0L ? 0 : (var4 < 0L ? -1 : 1);
                  if (Ꮸ != (25875L ^ -8724242813048772687L)) {
                     if (var10005 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        hashNativeChars(this, var1, var10002, var1.length(), var2);
                        return;
                     }

                     var10005 = 31711 ^ -1653865077;
                  }
               }
         }
      }
   }

   public long[] hashChars(String var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 345377818:
               var10001 = 20664L ^ -521097325808421198L;
               break;
            case 700219148:
               var10001 = 18761L ^ 4577561118965426511L;
               break;
            case 1006614309:
               var10001 = 17353L ^ -7742478777334586667L;
               break;
            case 1552365579:
            default:
               long[] var2 = this.newResultArray();

               while (true) {
                  long var8;
                  int var10000 = (var8 = Ꮸ - (1335L ^ 3787301791569558055L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (Ꮸ != (1335L ^ 3787301791569558055L)) {
                     if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        StringHash var4 = Util.VALID_STRING_HASH;
                        int var10003 = "".length() >>> "\u0000\u0000".length();
                        long var10005 = Ꮸ;

                        while (true) {
                           switch ((int)var10005) {
                              case -348766207:
                                 var10005 = 1338L ^ 951069911390787598L;
                                 break;
                              case 991428578:
                                 var10005 = 22400L ^ -5178004974156153846L;
                                 break;
                              case 1552365579:
                              default:
                                 while (true) {
                                    long var9;
                                    int var10006 = (var9 = Ꮸ - (21739L ^ 2758715276216024043L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                                    if (Ꮸ != (21739L ^ 2758715276216024043L)) {
                                       if (var10006 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          var4.hash(var1, this, var10003, var1.length(), var2);
                                          return var2;
                                       }

                                       var10006 = 25800 ^ -795514310;
                                    }
                                 }
                           }

                           var10005 /= 26902L ^ -9174664637181175673L;
                        }
                     }

                     var10000 = 9675 ^ -399417128;
                  }
               }
         }

         var10001 /= 17484L ^ 7659886998294741602L;
      }
   }

   public abstract void hashLong(long var1, long[] var3);

   public long[] hashInts(int[] var1, int var2, int var3) {
      while (true) {
         long var10;
         int var10003 = (var10 = Ꮸ - (3805L ^ -9064409338553101188L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (3805L ^ -9064409338553101188L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var11;
                  int var10001 = (var11 = Ꮸ - (-1534497987559928872L >>> "\u0000\u0000".length())) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                  if (var10001 != 0) {
                     if (var10001 == (20123 ^ 20122)) {
                        long[] var4 = this.newResultArray();

                        while (true) {
                           long var12;
                           int var10002 = (var12 = Ꮸ - (25652L ^ 5361795655362598444L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                           if (Ꮸ != (25652L ^ 5361795655362598444L)) {
                              if (var10002 == (21253 ^ 21252)) {
                                 long var7 = UnsafeAccess.INT_BASE + var2 * (32004L ^ 32000L);
                                 long var9 = var3 * (16L >>> "\u0000\u0000".length());
                                 long var10005 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10005) {
                                       case 1486713431:
                                          var10005 = (26695L ^ -4311480087076388661L) / (19264L ^ -7007877298382907634L);
                                          break;
                                       case 1552365579:
                                       default:
                                          unsafeHash(this, var1, var7, var9, var4);
                                          return var4;
                                    }
                                 }
                              }

                              var10002 = 20124 ^ -2052863705;
                           }
                        }
                     }

                     var10001 = 16160 ^ -113932149;
                  }
               }
            }

            var10003 = 27214 ^ -1346255336;
         }
      }
   }

   public long[] hashShorts(short[] var1, int var2, int var3) {
      while (true) {
         long var9;
         int var10003 = (var9 = Ꮸ - (16026L ^ 7489843216116240158L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (16026L ^ 7489843216116240158L)) {
            if (var10003 == (19073 ^ 19072)) {
               Util.checkArrayOffs(var1.length, var2, var3);

               while (true) {
                  long var10;
                  int var10001 = (var10 = Ꮸ - (-6877706785107856332L >>> "\u0000\u0000".length())) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (var10001 != 0) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        long[] var4 = this.newResultArray();

                        while (true) {
                           long var11;
                           int var10002 = (var11 = Ꮸ - (30710L ^ -377828208416971233L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (30710L ^ -377828208416971233L)) {
                              if (var10002 == (18808 ^ 18809)) {
                                 while (true) {
                                    long var12;
                                    int var10005 = (var12 = Ꮸ - (18565L ^ -4906064304303552385L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                    if (Ꮸ != (18565L ^ -4906064304303552385L)) {
                                       if (var10005 == (18710 ^ 18711)) {
                                          unsafeHash(
                                             this,
                                             var1,
                                             UnsafeAccess.SHORT_BASE + var2 * (8L >>> "\u0000\u0000".length()),
                                             var3 * (8L >>> "\u0000\u0000".length()),
                                             var4
                                          );
                                          return var4;
                                       }

                                       var10005 = 3035 ^ 1551576527;
                                    }
                                 }
                              }

                              var10002 = -1557516448 >>> "\u0000\u0000".length();
                           }
                        }
                     }

                     var10001 = 13329 ^ -1634168706;
                  }
               }
            }

            var10003 = -1699214660 >>> "\u0000\u0000".length();
         }
      }
   }
}
