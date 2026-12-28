package sdk;

import java.lang.invoke.MethodHandle;

class MathsJDK9 extends Maths {
   private final MethodHandle multiplyHighMH;
   protected static long Ꮸ;

   @Override
   long unsignedLongMulXorFoldImp(long var1, long var3) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -683332226:
               var10003 = 2089L ^ 8907363650695701750L;
               break;
            case 1311336353:
            default:
               long var5 = this.invokeExact(var1, var3) + (var1 >> (4397 ^ 4370) & var3) + (var3 >> (252 >>> "\u0000\u0000".length()) & var1);
               long var7 = var1 * var3;
               return var7 ^ var5;
            case 2097090093:
               var10003 = 22505L ^ -1754166278537542733L;
         }

         var10003 /= 13647L ^ -1620535919844462906L;
      }
   }

   public MathsJDK9(MethodHandle var1) {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 782351871:
               var10001 = 12571L ^ -4998088076889110001L;
               break;
            case 1096618360:
               var10001 = 29241L ^ 5393641194479188352L;
               break;
            case 1311336353:
            default:
               super();
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -1303697392:
                        var10002 = 2010L ^ -5375037376930056664L;
                        break;
                     case -353376008:
                        var10002 = 8739L ^ -6681782712806810665L;
                        break;
                     case 514440247:
                        var10002 = 1260L ^ -4301896078217871082L;
                        break;
                     case 1311336353:
                     default:
                        this.multiplyHighMH = var1;
                        return;
                  }

                  var10002 /= 3223L ^ 342758702856895582L;
               }
            case 2135972857:
               var10001 = 28039L ^ 4590572423774775496L;
         }

         var10001 /= 22470L ^ 5770827338966203182L;
      }
   }

   @Override
   long unsignedLongMulHighImp(long var1, long var3) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case 348830143:
               var10003 = 18866L ^ 8113843355823564154L;
               break;
            case 934231027:
               var10003 = 343L ^ 6262154762601321801L;
               break;
            case 1311336353:
            default:
               return this.invokeExact(var1, var3) + (var1 >> (28752 ^ 28783) & var3) + (var3 >> (10703 ^ 10736) & var1);
            case 1774533744:
               var10003 = 4520369430218105572L >>> "\u0000\u0000".length();
         }

         var10003 /= 3854L ^ -6050662427742866392L;
      }
   }

   private long invokeExact(long var1, long var3) {
      try {
         long var10001 = Ꮸ;

         while (true) {
            switch ((int)var10001) {
               case 97945272:
                  var10001 = 15137L ^ 6991147738708765630L;
                  break;
               case 1311336353:
               default:
                  long var10 = Ꮸ;

                  while (true) {
                     switch ((int)var10) {
                        case 397655777:
                           var10 = 17655L ^ -5978790061866901650L;
                           break;
                        case 452742831:
                           var10 = 18716L ^ -6278541944318523679L;
                           break;
                        case 619804718:
                           var10 = -542173952358130728L >>> "\u0000\u0000".length();
                           break;
                        case 1311336353:
                        default:
                           return (long)this.multiplyHighMH.invokeExact((long)var1, (long)var3);
                     }

                     var10 /= 3703L ^ -5119919272123914794L;
                  }
               case 1322339104:
                  var10001 = 7358L ^ 2244195747467022132L;
                  break;
               case 1951169871:
                  var10001 = -6050605656354445344L >>> "\u0000\u0000".length();
            }

            var10001 /= 1253479705095075820L >>> "\u0000\u0000".length();
         }
      } catch (Throwable var6) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case 1311336353:
               default:
                  AssertionError var7 = new AssertionError;

                  while (true) {
                     long var12;
                     int var10003 = (var12 = Ꮸ - (13001L ^ -5587333470248074813L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                     if (Ꮸ != (13001L ^ -5587333470248074813L)) {
                        if (var10003 == (3610 ^ 3611)) {
                           var7./* $VF: Unable to resugar constructor */<init>(var6);
                           throw var7;
                        }

                        var10003 = 7068 ^ 530924170;
                     }
                  }
               case 2127650032:
                  var10000 = (12616L ^ -2451283866985603209L) / (8644L ^ 7188751609512109352L);
            }
         }
      }
   }
}
