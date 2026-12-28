package sdk;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class ByteBufferAccess extends Access<ByteBuffer> {
   public static final ByteBufferAccess INSTANCE;
   static long Ꮸ;
   private static final Access<ByteBuffer> INSTANCE_REVERSE;

   public ByteOrder byteOrder(ByteBuffer var1) {
      while (true) {
         long var3;
         int var10001 = (var3 = Ꮸ - (-2982531845211211948L >>> "\u0000\u0000".length())) == 0L ? 0 : (var3 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == (7572 ^ -7573)) {
               return var1.order();
            }

            var10001 = 31558 ^ -1742835735;
         }
      }
   }

   public int getUnsignedShort(ByteBuffer var1, long var2) {
      while (true) {
         long var6;
         int var10003 = (var6 = Ꮸ - (7124L ^ 8915106432000543818L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (7124L ^ 8915106432000543818L)) {
            if (var10003 == (21739 ^ -21740)) {
               int var10000 = this.getShort(var1, var2);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -206493805:
                        var10001 = 31342L ^ 6603743466484756053L;
                        break;
                     case 1324780072:
                        var10001 = 14417L ^ -8029855209053788760L;
                        break;
                     case 1636222686:
                     default:
                        return Primitives.unsignedShort(var10000);
                     case 1898238961:
                        var10001 = 21806L ^ -8856852976614682971L;
                  }

                  var10001 /= 14566L ^ -7744020909274448271L;
               }
            }

            var10003 = 31919 ^ -2121838780;
         }
      }
   }

   public int getUnsignedByte(ByteBuffer var1, long var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -1624200627:
               var10003 = 446685396407809724L >>> "\u0000\u0000".length();
               break;
            case -699471863:
               var10003 = 28167L ^ 6277945917335775085L;
               break;
            case -530704018:
               var10003 = 27283L ^ -4689363863608109392L;
               break;
            case 1636222686:
            default:
               int var10000 = this.getByte(var1, var2);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -1529134115:
                        var10001 = (3848L ^ 7676610047786130098L) / (2763L ^ -5496146761363237979L);
                        break;
                     case 1636222686:
                     default:
                        return Primitives.unsignedByte(var10000);
                  }
               }
         }

         var10003 /= 1596370047738070676L >>> "\u0000\u0000".length();
      }
   }

   static {
      while (true) {
         long var9;
         int var10000 = (var9 = Ꮸ - (24813L ^ -2356660652032266726L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
         if (Ꮸ != (24813L ^ -2356660652032266726L)) {
            if (var10000 == (960 ^ -961)) {
               ByteBufferAccess var1 = new ByteBufferAccess;

               while (true) {
                  long var10;
                  int var10002 = (var10 = Ꮸ - (5888L ^ -4692919973364715081L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                  if (Ꮸ != (5888L ^ -4692919973364715081L)) {
                     if (var10002 == (14142 ^ -14143)) {
                        var1./* $VF: Unable to resugar constructor */<init>();
                        long var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case 5517933:
                                 var10001 = (17371L ^ 300741659016091952L) / (28905L ^ 4943765003568472823L);
                                 break;
                              case 1636222686:
                              default:
                                 INSTANCE = var1;
                                 long var2 = Ꮸ;

                                 while (true) {
                                    long var3;
                                    switch ((int)var2) {
                                       case -1337422472:
                                          var3 = 29756L ^ 4967426613219665644L;
                                          break;
                                       case -821108017:
                                          var3 = 5329L ^ 2012241745289528326L;
                                          break;
                                       case 1564739039:
                                          var3 = 12092L ^ -834166226396498936L;
                                          break;
                                       case 1636222686:
                                       default:
                                          while (true) {
                                             long var11;
                                             int var4 = (var11 = Ꮸ - (21073L ^ 222475520286125324L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                                             if (Ꮸ != (21073L ^ 222475520286125324L)) {
                                                if (var4 == (18974 ^ -18975)) {
                                                   while (true) {
                                                      long var12;
                                                      int var6 = (var12 = Ꮸ - (7940L ^ -5993056292640392362L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                                      if (Ꮸ != (7940L ^ -5993056292640392362L)) {
                                                         if (var6 == (28622 ^ -28623)) {
                                                            INSTANCE_REVERSE = Access.newDefaultReverseAccess(INSTANCE);
                                                            return;
                                                         }

                                                         int var7 = 15604 ^ -1918135976;
                                                      }
                                                   }
                                                }

                                                int var5 = 14189 ^ -614438028;
                                             }
                                          }
                                    }

                                    var2 = var3 / (-4585126330481154148L >>> "\u0000\u0000".length());
                                 }
                           }
                        }
                     }

                     var10002 = -1110374512 >>> "\u0000\u0000".length();
                  }
               }
            }

            var10000 = 24635 ^ 1351926387;
         }
      }
   }

   public long getLong(ByteBuffer var1, long var2) {
      while (true) {
         long var5;
         int var10002 = (var5 = Ꮸ - (472L ^ 4455630418939805030L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (472L ^ 4455630418939805030L)) {
            if (var10002 == (10991 ^ -10992)) {
               return var1.getLong((int)var2);
            }

            var10002 = 610455684 >>> "\u0000\u0000".length();
         }
      }
   }

   @Override
   protected Access<ByteBuffer> reverseAccess() {
      while (true) {
         long var2;
         int var10000 = (var2 = Ꮸ - (29646L ^ -6143448866212498282L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (29646L ^ -6143448866212498282L)) {
            if (var10000 == (6354 ^ -6355)) {
               return INSTANCE_REVERSE;
            }

            var10000 = 6493 ^ 2088900339;
         }
      }
   }

   private ByteBufferAccess() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (18685L ^ -5380357501780933481L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (18685L ^ -5380357501780933481L)) {
            if (var10001 == (26593 ^ -26594)) {
               super();
               return;
            }

            var10001 = 26100 ^ -1303943977;
         }
      }
   }

   public int getByte(ByteBuffer var1, long var2) {
      int var10001 = (int)var2;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1969599503:
               var10002 = 2774L ^ 68382531766473620L;
               break;
            case -1845121874:
               var10002 = 4251L ^ 4694644227515725040L;
               break;
            case -1601409736:
               var10002 = 25787L ^ -4126247844110518652L;
               break;
            case 1636222686:
            default:
               return var1.get(var10001);
         }

         var10002 /= 21674L ^ -8558573270469679887L;
      }
   }

   public int getInt(ByteBuffer var1, long var2) {
      int var10001 = (int)var2;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case 1256920603:
               var10002 = (22634L ^ -1762465305052539851L) / (31700L ^ 4617655063751030120L);
               break;
            case 1636222686:
            default:
               return var1.getInt(var10001);
         }
      }
   }

   public int getShort(ByteBuffer var1, long var2) {
      int var10001 = (int)var2;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1354089572:
               var10002 = 22816L ^ 7739323828964196050L;
               break;
            case 524213643:
               var10002 = 3514L ^ 8508801902000042341L;
               break;
            case 1208184024:
               var10002 = 19611L ^ -1539365387123897227L;
               break;
            case 1636222686:
            default:
               return var1.getShort(var10001);
         }

         var10002 /= 32421L ^ 9120062612298920606L;
      }
   }

   public long getUnsignedInt(ByteBuffer var1, long var2) {
      while (true) {
         long var6;
         int var10003 = (var6 = Ꮸ - (13972L ^ -8297060278583592392L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (13972L ^ -8297060278583592392L)) {
            if (var10003 == (8373 ^ 8372)) {
               int var10000 = this.getInt(var1, var2);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -817321187:
                        var10001 = 28257L ^ -7590094490731068902L;
                        break;
                     case -667929720:
                        var10001 = 2796L ^ -4055149859625969264L;
                        break;
                     case 1027640058:
                        var10001 = 27708L ^ -4176712280666754992L;
                        break;
                     case 1636222686:
                     default:
                        return Primitives.unsignedInt(var10000);
                  }

                  var10001 /= 22074L ^ -3300895901310429840L;
               }
            }

            var10003 = 882 ^ 545948738;
         }
      }
   }
}
