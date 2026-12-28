package sdk;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public abstract class Access<T> {
   private static long Ꮸ;

   public long getLong(T var1, long var2) {
      while (true) {
         long var13;
         int var10002 = (var13 = Ꮸ - (3357L ^ 2039926170754573861L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
         if (Ꮸ != (3357L ^ 2039926170754573861L)) {
            if (var10002 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var14;
                  int var10001 = (var14 = Ꮸ - (-6345548312933543660L >>> "\u0000\u0000".length())) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                  if (var10001 != 0) {
                     if (var10001 == (24746 ^ -24747)) {
                        if (this.byteOrder((T)var1) == ByteOrder.LITTLE_ENDIAN) {
                           long var8 = Ꮸ;

                           while (true) {
                              switch ((int)var8) {
                                 case -1953780052:
                                    var8 = -3706024545851680084L >>> "\u0000\u0000".length();
                                    break;
                                 case -1018900538:
                                    var8 = 31390L ^ 6521140723080022504L;
                                    break;
                                 case -238593795:
                                    var8 = 27518L ^ 7981706309622302663L;
                                    break;
                                 case 1952226383:
                                 default:
                                    while (true) {
                                       long var15;
                                       int var11 = (var15 = Ꮸ - (23960L ^ 7033127921917525186L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                       if (Ꮸ != (23960L ^ 7033127921917525186L)) {
                                          if (var11 == (17330 ^ -17331)) {
                                             return this.getUnsignedInt((T)var1, var2)
                                                | this.getUnsignedInt((T)var1, var2 + (8994L ^ 8998L)) << (25033 ^ 25065);
                                          }

                                          var11 = 22675 ^ 1672901411;
                                       }
                                    }
                              }

                              var8 /= 31104L ^ 7125358096783597757L;
                           }
                        }

                        long var6 = var2 + (16L >>> "\u0000\u0000".length());
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -1966986611:
                                 var10003 = 5088L ^ -750124627485929141L;
                                 break;
                              case -958630106:
                                 var10003 = 4434L ^ -5968583820432883887L;
                                 break;
                              case 1952226383:
                              default:
                                 while (true) {
                                    long var16;
                                    int var10004 = (var16 = Ꮸ - (5640L ^ 2107463096755275806L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                    if (Ꮸ != (5640L ^ 2107463096755275806L)) {
                                       if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          return this.getUnsignedInt((T)var1, var6) | this.getUnsignedInt((T)var1, var2) << (128 >>> "\u0000\u0000".length());
                                       }

                                       var10004 = 15623 ^ 1265470659;
                                    }
                                 }
                           }

                           var10003 /= 30037L ^ 4297321243780632217L;
                        }
                     }

                     var10001 = 25788 ^ -155319002;
                  }
               }
            }

            var10002 = 1581 ^ -2111836628;
         }
      }
   }

   public static <T extends CharSequence> Access<T> toCharSequence(ByteOrder var0) {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (8037021920823391968L >>> "\u0000\u0000".length())) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (var10001 != 0) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return CharSequenceAccess.charSequenceAccess(var0);
            }

            var10001 = 22325 ^ -1037320590;
         }
      }
   }

   protected abstract Access<T> reverseAccess();

   public int getUnsignedShort(T var1, long var2) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -462505559:
               var10002 = (8683L ^ 4503030157562472325L) / (27877L ^ 3115270304624296829L);
               break;
            case 1952226383:
            default:
               while (true) {
                  long var13;
                  int var10001 = (var13 = Ꮸ - (2536189684109874444L >>> "\u0000\u0000".length())) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                  if (var10001 != 0) {
                     if (var10001 == (20799 ^ 20798)) {
                        if (this.byteOrder((T)var1) == ByteOrder.LITTLE_ENDIAN) {
                           while (true) {
                              long var14;
                              int var7 = (var14 = Ꮸ - (29238L ^ -783432072153353218L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                              if (Ꮸ != (29238L ^ -783432072153353218L)) {
                                 if (var7 == (18978 ^ 18979)) {
                                    int var10000 = this.getUnsignedByte((T)var1, var2);
                                    long var9 = var2 + (4L >>> "\u0000\u0000".length());
                                    long var11 = Ꮸ;

                                    while (true) {
                                       switch ((int)var11) {
                                          case -1608686746:
                                             var11 = 4940L ^ -4428879372186920057L;
                                             break;
                                          case 1952226383:
                                          default:
                                             return var10000 | this.getUnsignedByte((T)var1, var9) << (19989 ^ 19997);
                                          case 2104117537:
                                             var11 = 32004L ^ -6829272087352011611L;
                                       }

                                       var11 /= 23413L ^ -1611378287785983947L;
                                    }
                                 }

                                 var7 = -394068232 >>> "\u0000\u0000".length();
                              }
                           }
                        }

                        var10002 = var2 + (4L >>> "\u0000\u0000".length());
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -1211119434:
                                 var10003 = 14865L ^ -2898480549748446588L;
                                 break;
                              case 783929664:
                                 var10003 = 24561L ^ -331999043870350335L;
                                 break;
                              case 785741129:
                                 var10003 = 21210L ^ -6801914871635029524L;
                                 break;
                              case 1952226383:
                              default:
                                 while (true) {
                                    long var15;
                                    int var10004 = (var15 = Ꮸ - (5358L ^ 6971044788296641600L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                    if (Ꮸ != (5358L ^ 6971044788296641600L)) {
                                       if (var10004 == (22691 ^ -22692)) {
                                          return this.getUnsignedByte((T)var1, var10002)
                                             | this.getUnsignedByte((T)var1, var2)
                                                << (
                                                   "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                         .length()
                                                      >>> "\u0000\u0000".length()
                                                );
                                       }

                                       var10004 = 1052154348 >>> "\u0000\u0000".length();
                                    }
                                 }
                           }

                           var10003 /= 7898L ^ -1085636190205112377L;
                        }
                     }

                     var10001 = 13684 ^ 1729116821;
                  }
               }
         }
      }
   }

   public static <T extends CharSequence> Access<T> toNativeCharSequence() {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1875172943:
               var10000 = 605554830482847260L >>> "\u0000\u0000".length();
               break;
            case -805278240:
               var10000 = 31877L ^ 4936137937184347601L;
               break;
            case 1147025542:
               var10000 = 28367L ^ 8846662866914499746L;
               break;
            case 1952226383:
            default:
               return CharSequenceAccess.nativeCharSequenceAccess();
         }

         var10000 /= 31154L ^ -4872321685207755173L;
      }
   }

   public abstract int getByte(T var1, long var2);

   public int getInt(T var1, long var2) {
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1388182687:
               var10002 = 18031L ^ -3001731469906015047L;
               break;
            case -1193973351:
               var10002 = 20472L ^ -2702608877048676609L;
               break;
            case -300533945:
               var10002 = 24259L ^ -8448665477562437301L;
               break;
            case 1952226383:
            default:
               ByteOrder var10000 = this.byteOrder((T)var1);
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -1578505898:
                        var10001 = 16256L ^ -4151298624128424589L;
                        break;
                     case -899725148:
                        var10001 = 21770L ^ -5076749191352880314L;
                        break;
                     case 1952226383:
                     default:
                        if (var10000 == ByteOrder.LITTLE_ENDIAN) {
                           long var7 = Ꮸ;

                           while (true) {
                              switch ((int)var7) {
                                 case -2092228798:
                                    var7 = -4767614632258512068L >>> "\u0000\u0000".length();
                                    break;
                                 case -1835947661:
                                    var7 = 9533L ^ 3908662243562467286L;
                                    break;
                                 case -38814295:
                                    var7 = 3178L ^ -6075263437741112661L;
                                    break;
                                 case 1952226383:
                                 default:
                                    while (true) {
                                       long var12;
                                       int var10 = (var12 = Ꮸ - (8301003826633881440L >>> "\u0000\u0000".length())) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                       if (var10 != 0) {
                                          if (var10 == (587 ^ 586)) {
                                             return this.getUnsignedShort((T)var1, var2)
                                                | this.getUnsignedShort((T)var1, var2 + (8L >>> "\u0000\u0000".length())) << (9510 ^ 9526);
                                          }

                                          var10 = 23363 ^ -563748227;
                                       }
                                    }
                              }

                              var7 /= 17237L ^ 8421033149353662375L;
                           }
                        }

                        while (true) {
                           long var13;
                           int var10003 = (var13 = Ꮸ - (-2349523066353110532L >>> "\u0000\u0000".length())) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                           if (var10003 != 0) {
                              if (var10003 == (5775 ^ -5776)) {
                                 while (true) {
                                    long var14;
                                    int var10004 = (var14 = Ꮸ - (18116L ^ -5411160935939392186L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                    if (Ꮸ != (18116L ^ -5411160935939392186L)) {
                                       if (var10004 == (18197 ^ 18196)) {
                                          return this.getUnsignedShort((T)var1, var2 + (8L >>> "\u0000\u0000".length()))
                                             | this.getUnsignedShort((T)var1, var2)
                                                << (
                                                   "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                         .length()
                                                      >>> "\u0000\u0000".length()
                                                );
                                       }

                                       var10004 = 14798 ^ 451827866;
                                    }
                                 }
                              }

                              var10003 = 30211 ^ 352823611;
                           }
                        }
                  }

                  var10001 /= 5161223175162568756L >>> "\u0000\u0000".length();
               }
         }

         var10002 /= 5392L ^ 6123105389990907235L;
      }
   }

   public int i32(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (-1999798320555548076L >>> "\u0000\u0000".length())) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (var10003 != 0) {
            if (var10003 == (32719 ^ -32720)) {
               return this.getInt((T)var1, var2);
            }

            var10003 = 17972 ^ -408437;
         }
      }
   }

   protected Access() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (16816L ^ -4281814089872918272L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (16816L ^ -4281814089872918272L)) {
            if (var10001 == (14078 ^ 14079)) {
               super();
               return;
            }

            var10001 = 11697 ^ 28137756;
         }
      }
   }

   static <T> Access<T> newDefaultReverseAccess(Access<T> var0) {
      if (var0 instanceof Access.ReverseAccess) {
         while (true) {
            long var4;
            int var10001 = (var4 = Ꮸ - (-7107685404321492416L >>> "\u0000\u0000".length())) == 0L ? 0 : (var4 < 0L ? -1 : 1);
            if (var10001 != 0) {
               if (var10001 == (19303 ^ -19304)) {
                  return var0.reverseAccess();
               }

               var10001 = 24649 ^ 1903144270;
            }
         }
      } else {
         long var1 = Ꮸ;

         while (true) {
            switch ((int)var1) {
               case -61009730:
                  var1 = (5942L ^ -8111643189932853582L) / (1766L ^ 5503115672222988177L);
                  break;
               case 1952226383:
               default:
                  Access.ReverseAccess var10000 = new Access.ReverseAccess;

                  while (true) {
                     long var5;
                     int var10004 = (var5 = Ꮸ - (2602L ^ -3420116671757640007L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                     if (Ꮸ != (2602L ^ -3420116671757640007L)) {
                        if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var10000./* $VF: Unable to resugar constructor */<init>(var0);
                           return var10000;
                        }

                        var10004 = 10725 ^ 1466283152;
                     }
                  }
            }
         }
      }
   }

   public Access<T> byteOrder(T var1, ByteOrder var2) {
      while (true) {
         long var5;
         int var10002 = (var5 = Ꮸ - (11470L ^ 6560629883772592697L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (11470L ^ 6560629883772592697L)) {
            if (var10002 == (22013 ^ -22014)) {
               Access var10000;
               if (this.byteOrder((T)var1) == var2) {
                  var10000 = this;
               } else {
                  while (true) {
                     long var6;
                     int var10001 = (var6 = Ꮸ - (23371L ^ 2282900516886199331L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                     if (Ꮸ != (23371L ^ 2282900516886199331L)) {
                        if (var10001 == (10968 ^ 10969)) {
                           var10000 = this.reverseAccess();
                           break;
                        }

                        var10001 = 13907 ^ -1004221024;
                     }
                  }
               }

               return var10000;
            }

            var10002 = 1276 ^ -1615967104;
         }
      }
   }

   public int getShort(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (4410507080564036632L >>> "\u0000\u0000".length())) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (var10003 != 0) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return (short)this.getUnsignedShort((T)var1, var2);
            }

            var10003 = 18420 ^ -1376137481;
         }
      }
   }

   public int i16(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (9787L ^ 7956384621569152292L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (9787L ^ 7956384621569152292L)) {
            if (var10003 == (18283 ^ -18284)) {
               return this.getShort((T)var1, var2);
            }

            var10003 = 8984 ^ -788613879;
         }
      }
   }

   public static <T> Access<T> unsafe() {
      while (true) {
         long var1;
         int var10000 = (var1 = Ꮸ - (1821L ^ -1712178656083556448L)) == 0L ? 0 : (var1 < 0L ? -1 : 1);
         if (Ꮸ != (1821L ^ -1712178656083556448L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return UnsafeAccess.INSTANCE;
            }

            var10000 = 18855 ^ -1673892064;
         }
      }
   }

   public long getUnsignedInt(T var1, long var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -866502446:
               var10003 = -8779922394002516224L >>> "\u0000\u0000".length();
               break;
            case 200889477:
               var10003 = 11602L ^ -6438840849060014296L;
               break;
            case 1731840757:
               var10003 = 16174L ^ -3803164221100301145L;
               break;
            case 1952226383:
            default:
               return this.getInt((T)var1, var2) & 17179869180L >>> "\u0000\u0000".length();
         }

         var10003 /= 2577789387210130128L >>> "\u0000\u0000".length();
      }
   }

   public int u16(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (2217891200807564272L >>> "\u0000\u0000".length())) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (var10003 != 0) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.getUnsignedShort((T)var1, var2);
            }

            var10003 = 30377 ^ -403537735;
         }
      }
   }

   public int i8(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (19945L ^ 7952936704284766872L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (19945L ^ 7952936704284766872L)) {
            if (var10003 == (12918 ^ -12919)) {
               return this.getByte((T)var1, var2);
            }

            var10003 = -1614489176 >>> "\u0000\u0000".length();
         }
      }
   }

   public long i64(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (11941L ^ -5323977703609300199L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (11941L ^ -5323977703609300199L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return this.getLong((T)var1, var2);
            }

            var10003 = 22670 ^ 782924210;
         }
      }
   }

   public int getUnsignedByte(T var1, long var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case 83387540:
               var10003 = (28995L ^ -5175005295043745544L) / (18395L ^ -7211299552422886396L);
               break;
            case 1952226383:
            default:
               return this.getByte((T)var1, var2) & (28579 ^ 28508);
         }
      }
   }

   public static Access<ByteBuffer> toByteBuffer() {
      while (true) {
         long var1;
         int var10000 = (var1 = Ꮸ - (27810L ^ -5863717224900648739L)) == 0L ? 0 : (var1 < 0L ? -1 : 1);
         if (Ꮸ != (27810L ^ -5863717224900648739L)) {
            if (var10000 == (11791 ^ 11790)) {
               return ByteBufferAccess.INSTANCE;
            }

            var10000 = 3628 ^ -814988172;
         }
      }
   }

   public int u8(T var1, long var2) {
      while (true) {
         long var5;
         int var10003 = (var5 = Ꮸ - (32125L ^ 6998056977451462792L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
         if (Ꮸ != (32125L ^ 6998056977451462792L)) {
            if (var10003 == (4168 ^ -4169)) {
               return this.getUnsignedByte((T)var1, var2);
            }

            var10003 = 28845 ^ -969898854;
         }
      }
   }

   public abstract ByteOrder byteOrder(T var1);

   public long u32(T var1, long var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -609182164:
               var10003 = 2025L ^ -3512207528874926991L;
               break;
            case -120325587:
               var10003 = 27544L ^ -4175944196798301736L;
               break;
            case 620972394:
               var10003 = 26001L ^ 2418191433317788702L;
               break;
            case 1952226383:
            default:
               return this.getUnsignedInt((T)var1, var2);
         }

         var10003 /= 20342L ^ 893296117056955097L;
      }
   }

   private static class ReverseAccess<T> extends Access<T> {
      static long Ꮸ;
      final Access<T> access;

      @Override
      public int getByte(T var1, long var2) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -1800348058:
                  var10001 = 23046L ^ -3663803135402362699L;
                  break;
               case 384850323:
                  var10001 = 32489L ^ -2105870817539568626L;
                  break;
               case 690228793:
               default:
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case 690228793:
                        default:
                           return this.access.getByte((T)var1, var2);
                        case 1530528891:
                           var10003 = (235L ^ 8541082343439785472L) / (4026L ^ 5705141881507063697L);
                     }
                  }
            }

            var10001 /= 343L ^ 6724007714584978937L;
         }
      }

      @Override
      public int getInt(T var1, long var2) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case 220221471:
                  var10001 = (23081L ^ 7090810045590613882L) / (29867L ^ -7188841919133714086L);
                  break;
               case 690228793:
               default:
                  Access var10000 = this.access;

                  while (true) {
                     long var7;
                     int var10003 = (var7 = Ꮸ - (8077L ^ -3932183638890989206L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                     if (Ꮸ != (8077L ^ -3932183638890989206L)) {
                        if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           int var4 = var10000.getInt(var1, var2);
                           var10001 = Ꮸ;

                           while (true) {
                              switch ((int)var10001) {
                                 case 690228793:
                                 default:
                                    return Integer.reverseBytes(var4);
                                 case 1514277737:
                                    var10001 = (25114L ^ -7751270046448348406L) / (30033L ^ -2370502576985568171L);
                              }
                           }
                        }

                        var10003 = 30449 ^ 682820149;
                     }
                  }
            }
         }
      }

      @Override
      public int getUnsignedShort(T var1, long var2) {
         while (true) {
            long var8;
            int var10001 = (var8 = Ꮸ - (21445L ^ -2820669368809594588L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
            if (Ꮸ != (21445L ^ -2820669368809594588L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case -1618819483:
                           var10003 = 27329L ^ -8532776702339837419L;
                           break;
                        case -601046640:
                           var10003 = 16569L ^ 6450823576471025028L;
                           break;
                        case -61582341:
                           var10003 = 26417L ^ 6830580494739741827L;
                           break;
                        case 690228793:
                        default:
                           while (true) {
                              long var9;
                              var10001 = (var9 = Ꮸ - (19340L ^ -7668504643774341775L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                              if (Ꮸ != (19340L ^ -7668504643774341775L)) {
                                 if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    return Integer.reverseBytes(this.access.getUnsignedShort((T)var1, var2))
                                       >>> (
                                          "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                .length()
                                             >>> "\u0000\u0000".length()
                                       );
                                 }

                                 var10001 = 15114 ^ -952996416;
                              }
                           }
                     }

                     var10003 /= 15023L ^ 2996813680111107031L;
                  }
               }

               var10001 = 13356 ^ -996052011;
            }
         }
      }

      private ReverseAccess(Access<T> var1) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -463636296:
                  var10001 = 4358L ^ 5544449846391825926L;
                  break;
               case 690228793:
               default:
                  super();
                  long var10002 = Ꮸ;

                  while (true) {
                     switch ((int)var10002) {
                        case -1780352717:
                           var10002 = 27074L ^ -8687939647892498656L;
                           break;
                        case -787991141:
                           var10002 = 5890L ^ 7494760978159064041L;
                           break;
                        case 690228793:
                        default:
                           this.access = var1;
                           return;
                     }

                     var10002 /= 10609L ^ -7901013347065671919L;
                  }
               case 1882457870:
                  var10001 = 9384L ^ -5375253032455776671L;
            }

            var10001 /= 6180610041387329020L >>> "\u0000\u0000".length();
         }
      }

      @Override
      public ByteOrder byteOrder(T var1) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -775768926:
                  var10000 = 3681L ^ 4077523871031869773L;
                  break;
               case -412947494:
                  var10000 = 17678L ^ -6675602185351063496L;
                  break;
               case 690228793:
               default:
                  long var10002 = Ꮸ;

                  while (true) {
                     switch ((int)var10002) {
                        case -1846394326:
                           var10002 = 27471L ^ -3703140063075174989L;
                           break;
                        case -940838762:
                           var10002 = 14699L ^ -7149774844151914951L;
                           break;
                        case 571687391:
                           var10002 = 2873L ^ -4374028807740638584L;
                           break;
                        case 690228793:
                        default:
                           long var10003 = Ꮸ;

                           while (true) {
                              switch ((int)var10003) {
                                 case 690228793:
                                 default:
                                    if (ByteOrder.LITTLE_ENDIAN == this.access.byteOrder((T)var1)) {
                                       var10000 = Ꮸ;

                                       while (true) {
                                          switch ((int)var10000) {
                                             case -353194821:
                                                var10000 = 20317L ^ -9139990332509844344L;
                                                break;
                                             case 589698259:
                                                var10000 = -4071003243802316408L >>> "\u0000\u0000".length();
                                                break;
                                             case 690228793:
                                             default:
                                                return ByteOrder.BIG_ENDIAN;
                                          }

                                          var10000 /= 18806L ^ 5293540947566285033L;
                                       }
                                    } else {
                                       while (true) {
                                          long var9;
                                          int var2 = (var9 = Ꮸ - (19801L ^ -5360915778659622943L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                                          if (Ꮸ != (19801L ^ -5360915778659622943L)) {
                                             if (var2 == (31943 ^ 31942)) {
                                                return ByteOrder.LITTLE_ENDIAN;
                                             }

                                             int var3 = 28087 ^ -662621141;
                                          }
                                       }
                                    }
                                 case 1342860382:
                                    var10003 = (24907L ^ -4133968228442999416L) / (13492L ^ -1311189859057293736L);
                              }
                           }
                     }

                     var10002 /= 5781L ^ -4680309617721268366L;
                  }
            }

            var10000 /= 7641L ^ 6879808926831521597L;
         }
      }

      @Override
      public long getLong(T var1, long var2) {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case -683574494:
                  var10001 = 21305L ^ 3044543083168790131L;
                  break;
               case -588335636:
                  var10001 = 7463L ^ 8614739378761785676L;
                  break;
               case 657400338:
                  var10001 = -7934545901013163480L >>> "\u0000\u0000".length();
                  break;
               case 690228793:
               default:
                  while (true) {
                     long var7;
                     int var10003 = (var7 = Ꮸ - (16985L ^ 6575547383066301860L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                     if (Ꮸ != (16985L ^ 6575547383066301860L)) {
                        if (var10003 == (5537 ^ -5538)) {
                           long var10000 = this.access.getLong((T)var1, var2);
                           var10001 = Ꮸ;

                           while (true) {
                              switch ((int)var10001) {
                                 case 594062883:
                                    var10001 = (12468L ^ -4773804510788812105L) / (15442L ^ 3539056288805069991L);
                                    break;
                                 case 690228793:
                                 default:
                                    return Long.reverseBytes(var10000);
                              }
                           }
                        }

                        var10003 = 20983 ^ 1612409140;
                     }
                  }
            }

            var10001 /= 5072L ^ -5423241075404553250L;
         }
      }

      @Override
      public int getShort(T var1, long var2) {
         while (true) {
            long var8;
            int var10001 = (var8 = Ꮸ - (2607L ^ -4423139588142439667L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
            if (Ꮸ != (2607L ^ -4423139588142439667L)) {
               if (var10001 == (32656 ^ 32657)) {
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case -853901150:
                           var10003 = 18940L ^ -4635536882145190525L;
                           break;
                        case 690228793:
                        default:
                           while (true) {
                              long var9;
                              var10001 = (var9 = Ꮸ - (31807L ^ 5308959215951316493L)) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                              if (Ꮸ != (31807L ^ 5308959215951316493L)) {
                                 if (var10001 == (4969 ^ -4970)) {
                                    return Integer.reverseBytes(this.access.getShort((T)var1, var2)) >> (18051 ^ 18067);
                                 }

                                 var10001 = 2877 ^ -888436488;
                              }
                           }
                        case 1010774206:
                           var10003 = 7475L ^ -8856504933857928177L;
                           break;
                        case 1463885760:
                           var10003 = 9179L ^ 7369208671619211530L;
                     }

                     var10003 /= -498746195125150528L >>> "\u0000\u0000".length();
                  }
               }

               var10001 = 24353 ^ 1777220574;
            }
         }
      }

      @Override
      public long getUnsignedInt(T var1, long var2) {
         while (true) {
            long var8;
            int var10001 = (var8 = Ꮸ - (11873L ^ -2316775028840287671L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
            if (Ꮸ != (11873L ^ -2316775028840287671L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  Access var10000 = this.access;

                  while (true) {
                     long var9;
                     int var10003 = (var9 = Ꮸ - (2517088889815160612L >>> "\u0000\u0000".length())) == 0L ? 0 : (var9 < 0L ? -1 : 1);
                     if (var10003 != 0) {
                        if (var10003 == (897 ^ -898)) {
                           while (true) {
                              long var10;
                              var10001 = (var10 = Ꮸ - (7493L ^ -205873245364833148L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
                              if (Ꮸ != (7493L ^ -205873245364833148L)) {
                                 if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                    return Long.reverseBytes(var10000.getUnsignedInt(var1, var2)) >>> (16673 ^ 16641);
                                 }

                                 var10001 = 12228 ^ -564248852;
                              }
                           }
                        }

                        var10003 = 31456 ^ 1002686135;
                     }
                  }
               }

               var10001 = 24249 ^ 584747186;
            }
         }
      }

      @Override
      public int getUnsignedByte(T var1, long var2) {
         while (true) {
            long var6;
            int var10001 = (var6 = Ꮸ - (8285L ^ 267128830262128407L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
            if (Ꮸ != (8285L ^ 267128830262128407L)) {
               if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case -645709026:
                           var10003 = 26599L ^ -7581152603380469407L;
                           break;
                        case 690228793:
                        default:
                           return this.access.getUnsignedByte((T)var1, var2);
                        case 1693839460:
                           var10003 = 1331L ^ -4172318483376692666L;
                     }

                     var10003 /= 286450274327016904L >>> "\u0000\u0000".length();
                  }
               }

               var10001 = 19761 ^ -669058837;
            }
         }
      }

      @Override
      protected Access<T> reverseAccess() {
         while (true) {
            long var2;
            int var10001 = (var2 = Ꮸ - (11732L ^ 6345328092186373113L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
            if (Ꮸ != (11732L ^ 6345328092186373113L)) {
               if (var10001 == (20263 ^ -20264)) {
                  return this.access;
               }

               var10001 = 1043075668 >>> "\u0000\u0000".length();
            }
         }
      }
   }
}
