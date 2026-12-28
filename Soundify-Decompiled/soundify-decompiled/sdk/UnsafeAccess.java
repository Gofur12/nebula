package sdk;

import java.lang.reflect.Field;
import java.nio.ByteOrder;
import sun.misc.Unsafe;

public class UnsafeAccess extends Access<Object> {
   static long Ꮸ;
   static final byte FALSE_BYTE_VALUE;
   static final long BYTE_BASE;
   static final long BOOLEAN_BASE;
   static final byte TRUE_BYTE_VALUE;
   static final long SHORT_BASE;
   static final UnsafeAccess OLD_INSTANCE;
   static final long LONG_BASE;
   static final UnsafeAccess INSTANCE;
   private static final Access<Object> INSTANCE_NON_NATIVE;
   static final Unsafe UNSAFE;
   static final long INT_BASE;
   static final long CHAR_BASE;

   static {
      while (true) {
         long var110;
         int var10000 = (var110 = Ꮸ - (19803L ^ 4129163031255904712L)) == 0L ? 0 : (var110 < 0L ? -1 : 1);
         if (Ꮸ != (19803L ^ 4129163031255904712L)) {
            if (var10000 == (3881 ^ -3882)) {
               UnsafeAccess var10;
               if (Primitives.NATIVE_LITTLE_ENDIAN) {
                  label789:
                  while (true) {
                     long var111;
                     var10000 = (var111 = Ꮸ - (27980L ^ -1134836272490275406L)) == 0L ? 0 : (var111 < 0L ? -1 : 1);
                     if (Ꮸ != (27980L ^ -1134836272490275406L)) {
                        if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var10 = new UnsafeAccess.OldUnsafeAccessLittleEndian;

                           while (true) {
                              long var112;
                              int var100 = (var112 = Ꮸ - (27562L ^ -3309295512380493240L)) == 0L ? 0 : (var112 < 0L ? -1 : 1);
                              if (Ꮸ != (27562L ^ -3309295512380493240L)) {
                                 if (var100 == (10127 ^ 10126)) {
                                    var10./* $VF: Unable to resugar constructor */<init>();
                                    break label789;
                                 }

                                 var100 = 9715 ^ 509732288;
                              }
                           }
                        }

                        var10000 = 31137 ^ -2094063148;
                     }
                  }
               } else {
                  label795:
                  while (true) {
                     long var113;
                     var10000 = (var113 = Ꮸ - (14813L ^ -5093692777387054992L)) == 0L ? 0 : (var113 < 0L ? -1 : 1);
                     if (Ꮸ != (14813L ^ -5093692777387054992L)) {
                        if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           var10 = new UnsafeAccess.OldUnsafeAccessBigEndian;

                           while (true) {
                              long var114;
                              int var10003 = (var114 = Ꮸ - (2952L ^ -5231008754451016386L)) == 0L ? 0 : (var114 < 0L ? -1 : 1);
                              if (Ꮸ != (2952L ^ -5231008754451016386L)) {
                                 if (var10003 == (30804 ^ 30805)) {
                                    var10./* $VF: Unable to resugar constructor */<init>();
                                    break label795;
                                 }

                                 var10003 = 16466 ^ 1288685021;
                              }
                           }
                        }

                        var10000 = 23417 ^ 890382052;
                     }
                  }
               }

               while (true) {
                  long var115;
                  int var10001 = (var115 = Ꮸ - (10642L ^ 3584007771316337528L)) == 0L ? 0 : (var115 < 0L ? -1 : 1);
                  if (Ꮸ != (10642L ^ 3584007771316337528L)) {
                     if (var10001 == (689 ^ -690)) {
                        OLD_INSTANCE = var10;

                        try {
                           byte[] var3 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()];
                           var3[8780 ^ 8781] = (byte)(13709 ^ 13817);
                           var3["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(18584 ^ 18672);
                           var3["".length() >>> "\u0000\u0000".length()] = (byte)(464 >>> "\u0000\u0000".length());
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(408 >>> "\u0000\u0000".length());
                           var3[23191 ^ 23188] = (byte)(340 >>> "\u0000\u0000".length());
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                              >>> "\u0000\u0000".length()] = (byte)(20112 ^ 20222);
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(19325 ^ 19224);
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(14606 ^ 14717);
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(10449 ^ 10420);
                           var3["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                 .length()
                              >>> "\u0000\u0000".length()] = (byte)(16778 ^ 16875);
                           String var48 = new String(var3);
                           long var10002 = Ꮸ;

                           label524:
                           while (true) {
                              switch ((int)var10002) {
                                 case -966620848:
                                    var10002 = 20817L ^ -4369458653988759804L;
                                    break;
                                 case 471571662:
                                    var10002 = 1552237885714713792L >>> "\u0000\u0000".length();
                                    break;
                                 case 1022600335:
                                 default:
                                    Field var0 = Unsafe.class.getDeclaredField(var48);

                                    while (true) {
                                       long var116;
                                       int var75 = (var116 = Ꮸ - (14422L ^ -3808658742586374220L)) == 0L ? 0 : (var116 < 0L ? -1 : 1);
                                       if (Ꮸ != (14422L ^ -3808658742586374220L)) {
                                          if (var75 == (2539 ^ 2538)) {
                                             var0.setAccessible((boolean)("\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()));
                                             var10002 = Ꮸ;

                                             while (true) {
                                                switch ((int)var10002) {
                                                   case 667854470:
                                                      var10002 = 21062L ^ -2526863949821512560L;
                                                      break;
                                                   case 976799199:
                                                      var10002 = -851749578231410204L >>> "\u0000\u0000".length();
                                                      break;
                                                   case 1022600335:
                                                   default:
                                                      Unsafe var15 = (Unsafe)var0.get(null);
                                                      long var49 = Ꮸ;

                                                      while (true) {
                                                         long var50;
                                                         switch ((int)var49) {
                                                            case -746843157:
                                                               var50 = 7588L ^ -3284662875920023197L;
                                                               break;
                                                            case 1022600335:
                                                            default:
                                                               UNSAFE = var15;
                                                               long var16 = Ꮸ;

                                                               while (true) {
                                                                  long var17;
                                                                  switch ((int)var16) {
                                                                     case -1990187029:
                                                                        var17 = 2894L ^ -4263680205519055065L;
                                                                        break;
                                                                     case 1022600335:
                                                                     default:
                                                                        var10002 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var10002) {
                                                                              case -811457033:
                                                                                 var10002 = 18546L ^ -3562190662984189633L;
                                                                                 break;
                                                                              case 675082839:
                                                                                 var10002 = 10287L ^ 2941407827691029126L;
                                                                                 break;
                                                                              case 1022600335:
                                                                              default:
                                                                                 while (true) {
                                                                                    long var117;
                                                                                    var10001 = (var117 = Ꮸ - (15785L ^ 7266556313362998660L)) == 0L
                                                                                       ? 0
                                                                                       : (var117 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (15785L ^ 7266556313362998660L)) {
                                                                                       if (var10001 == (4719 ^ -4720)) {
                                                                                          BOOLEAN_BASE = UNSAFE.arrayBaseOffset(boolean[].class);
                                                                                          long var18 = Ꮸ;

                                                                                          while (true) {
                                                                                             long var46;
                                                                                             switch ((int)var18) {
                                                                                                case -2098829879:
                                                                                                   var46 = 12815L ^ 7947232452085690031L;
                                                                                                   break;
                                                                                                case -1423603143:
                                                                                                   var46 = 698L ^ 5004748029909149703L;
                                                                                                   break;
                                                                                                case 1022600335:
                                                                                                default:
                                                                                                   while (true) {
                                                                                                      long var118;
                                                                                                      int var79 = (var118 = Ꮸ - (11701L ^ 6979129783580094983L))
                                                                                                            == 0L
                                                                                                         ? 0
                                                                                                         : (var118 < 0L ? -1 : 1);
                                                                                                      if (Ꮸ != (11701L ^ 6979129783580094983L)) {
                                                                                                         if (var79 == (27123 ^ -27124)) {
                                                                                                            long var19 = UNSAFE.arrayBaseOffset(byte[].class);
                                                                                                            long var53 = Ꮸ;

                                                                                                            while (true) {
                                                                                                               long var54;
                                                                                                               switch ((int)var53) {
                                                                                                                  case 914063185:
                                                                                                                     var54 = 26970L ^ -5987933616733359000L;
                                                                                                                     break;
                                                                                                                  case 1022600335:
                                                                                                                  default:
                                                                                                                     BYTE_BASE = var19;
                                                                                                                     long var20 = Ꮸ;

                                                                                                                     while (true) {
                                                                                                                        switch ((int)var20) {
                                                                                                                           case 1022600335:
                                                                                                                           default:
                                                                                                                              var10002 = Ꮸ;

                                                                                                                              while (true) {
                                                                                                                                 switch ((int)var10002) {
                                                                                                                                    case -663218704:
                                                                                                                                       var10002 = (
                                                                                                                                             3548L
                                                                                                                                                ^ 3313635390694075447L
                                                                                                                                          )
                                                                                                                                          / (
                                                                                                                                             28069L
                                                                                                                                                ^ 9079192864620201840L
                                                                                                                                          );
                                                                                                                                       break;
                                                                                                                                    case 1022600335:
                                                                                                                                    default:
                                                                                                                                       while (true) {
                                                                                                                                          long var119;
                                                                                                                                          var10001 = (
                                                                                                                                                   var119 = Ꮸ
                                                                                                                                                      - (
                                                                                                                                                         28365L
                                                                                                                                                            ^ 1421700470743029369L
                                                                                                                                                      )
                                                                                                                                                )
                                                                                                                                                == 0L
                                                                                                                                             ? 0
                                                                                                                                             : (
                                                                                                                                                var119 < 0L
                                                                                                                                                   ? -1
                                                                                                                                                   : 1
                                                                                                                                             );
                                                                                                                                          if (Ꮸ
                                                                                                                                             != (
                                                                                                                                                28365L
                                                                                                                                                   ^ 1421700470743029369L
                                                                                                                                             )) {
                                                                                                                                             if (var10001
                                                                                                                                                == (9880 ^ 9881)
                                                                                                                                                )
                                                                                                                                              {
                                                                                                                                                CHAR_BASE = UNSAFE.arrayBaseOffset(
                                                                                                                                                   char[].class
                                                                                                                                                );
                                                                                                                                                long var21 = Ꮸ;

                                                                                                                                                while (true) {
                                                                                                                                                   long var45;
                                                                                                                                                   switch ((int)var21) {
                                                                                                                                                      case -1807148311:
                                                                                                                                                         var45 = 12923L
                                                                                                                                                            ^ 7181335198862798835L;
                                                                                                                                                         break;
                                                                                                                                                      case -1123287115:
                                                                                                                                                         var45 = 24800L
                                                                                                                                                            ^ -4010460418295394441L;
                                                                                                                                                         break;
                                                                                                                                                      case 1022600335:
                                                                                                                                                      default:
                                                                                                                                                         var10002 = Ꮸ;

                                                                                                                                                         while (true) {
                                                                                                                                                            switch ((int)var10002) {
                                                                                                                                                               case 2090060:
                                                                                                                                                                  var10002 = 1922L
                                                                                                                                                                     ^ 2688947536110398101L;
                                                                                                                                                                  break;
                                                                                                                                                               case 606315513:
                                                                                                                                                                  var10002 = 27635L
                                                                                                                                                                     ^ 2771921571838460457L;
                                                                                                                                                                  break;
                                                                                                                                                               case 1022600335:
                                                                                                                                                               default:
                                                                                                                                                                  long var22 = UNSAFE.arrayBaseOffset(
                                                                                                                                                                     short[].class
                                                                                                                                                                  );
                                                                                                                                                                  long var57 = Ꮸ;

                                                                                                                                                                  while (true) {
                                                                                                                                                                     switch ((int)var57) {
                                                                                                                                                                        case 509016215:
                                                                                                                                                                           var57 = (
                                                                                                                                                                                 6886L
                                                                                                                                                                                    ^ 5599672977100346193L
                                                                                                                                                                              )
                                                                                                                                                                              / (
                                                                                                                                                                                 18467L
                                                                                                                                                                                    ^ 4480332261116521581L
                                                                                                                                                                              );
                                                                                                                                                                           break;
                                                                                                                                                                        case 1022600335:
                                                                                                                                                                        default:
                                                                                                                                                                           SHORT_BASE = var22;

                                                                                                                                                                           while (true) {
                                                                                                                                                                              long var120;
                                                                                                                                                                              var10000 = (
                                                                                                                                                                                       var120 = Ꮸ
                                                                                                                                                                                          - (
                                                                                                                                                                                             21775L
                                                                                                                                                                                                ^ 7249607845418428875L
                                                                                                                                                                                          )
                                                                                                                                                                                    )
                                                                                                                                                                                    == 0L
                                                                                                                                                                                 ? 0
                                                                                                                                                                                 : (
                                                                                                                                                                                    var120
                                                                                                                                                                                          < 0L
                                                                                                                                                                                       ? -1
                                                                                                                                                                                       : 1
                                                                                                                                                                                 );
                                                                                                                                                                              if (Ꮸ
                                                                                                                                                                                 != (
                                                                                                                                                                                    21775L
                                                                                                                                                                                       ^ 7249607845418428875L
                                                                                                                                                                                 )
                                                                                                                                                                                 )
                                                                                                                                                                               {
                                                                                                                                                                                 if (var10000
                                                                                                                                                                                    == (
                                                                                                                                                                                       18610
                                                                                                                                                                                          ^ -18611
                                                                                                                                                                                    )
                                                                                                                                                                                    )
                                                                                                                                                                                  {
                                                                                                                                                                                    var10002 = Ꮸ;

                                                                                                                                                                                    while (true) {
                                                                                                                                                                                       switch ((int)var10002) {
                                                                                                                                                                                          case 751369006:
                                                                                                                                                                                             var10002 = 21337L
                                                                                                                                                                                                ^ 6951691282807364364L;
                                                                                                                                                                                             break;
                                                                                                                                                                                          case 1022600335:
                                                                                                                                                                                          default:
                                                                                                                                                                                             while (true) {
                                                                                                                                                                                                long var121;
                                                                                                                                                                                                var10001 = (
                                                                                                                                                                                                         var121 = Ꮸ
                                                                                                                                                                                                            - (
                                                                                                                                                                                                               26094L
                                                                                                                                                                                                                  ^ 5133914266948473920L
                                                                                                                                                                                                            )
                                                                                                                                                                                                      )
                                                                                                                                                                                                      == 0L
                                                                                                                                                                                                   ? 0
                                                                                                                                                                                                   : (
                                                                                                                                                                                                      var121
                                                                                                                                                                                                            < 0L
                                                                                                                                                                                                         ? -1
                                                                                                                                                                                                         : 1
                                                                                                                                                                                                   );
                                                                                                                                                                                                if (Ꮸ
                                                                                                                                                                                                   != (
                                                                                                                                                                                                      26094L
                                                                                                                                                                                                         ^ 5133914266948473920L
                                                                                                                                                                                                   )
                                                                                                                                                                                                   )
                                                                                                                                                                                                 {
                                                                                                                                                                                                   if (var10001
                                                                                                                                                                                                      == (
                                                                                                                                                                                                         6839
                                                                                                                                                                                                            ^ -6840
                                                                                                                                                                                                      )
                                                                                                                                                                                                      )
                                                                                                                                                                                                    {
                                                                                                                                                                                                      INT_BASE = UNSAFE.arrayBaseOffset(
                                                                                                                                                                                                         int[].class
                                                                                                                                                                                                      );
                                                                                                                                                                                                      long var25 = Ꮸ;

                                                                                                                                                                                                      while (true) {
                                                                                                                                                                                                         long var44;
                                                                                                                                                                                                         switch ((int)var25) {
                                                                                                                                                                                                            case -1468904036:
                                                                                                                                                                                                               var44 = 4828L
                                                                                                                                                                                                                  ^ 7962227960831629605L;
                                                                                                                                                                                                               break;
                                                                                                                                                                                                            case -406411250:
                                                                                                                                                                                                               var44 = 3012L
                                                                                                                                                                                                                  ^ 5257118784903268168L;
                                                                                                                                                                                                               break;
                                                                                                                                                                                                            case 1022600335:
                                                                                                                                                                                                            default:
                                                                                                                                                                                                               while (true) {
                                                                                                                                                                                                                  long var122;
                                                                                                                                                                                                                  int var85 = (
                                                                                                                                                                                                                           var122 = Ꮸ
                                                                                                                                                                                                                              - (
                                                                                                                                                                                                                                 10050L
                                                                                                                                                                                                                                    ^ 8377809755701497763L
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                        == 0L
                                                                                                                                                                                                                     ? 0
                                                                                                                                                                                                                     : (
                                                                                                                                                                                                                        var122
                                                                                                                                                                                                                              < 0L
                                                                                                                                                                                                                           ? -1
                                                                                                                                                                                                                           : 1
                                                                                                                                                                                                                     );
                                                                                                                                                                                                                  if (Ꮸ
                                                                                                                                                                                                                     != (
                                                                                                                                                                                                                        10050L
                                                                                                                                                                                                                           ^ 8377809755701497763L
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                   {
                                                                                                                                                                                                                     if (var85
                                                                                                                                                                                                                        == (
                                                                                                                                                                                                                           1575
                                                                                                                                                                                                                              ^ -1576
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                      {
                                                                                                                                                                                                                        while (true) {
                                                                                                                                                                                                                           long var123;
                                                                                                                                                                                                                           var10001 = (
                                                                                                                                                                                                                                    var123 = Ꮸ
                                                                                                                                                                                                                                       - (
                                                                                                                                                                                                                                          11996L
                                                                                                                                                                                                                                             ^ 6594595141070524839L
                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                 == 0L
                                                                                                                                                                                                                              ? 0
                                                                                                                                                                                                                              : (
                                                                                                                                                                                                                                 var123
                                                                                                                                                                                                                                       < 0L
                                                                                                                                                                                                                                    ? -1
                                                                                                                                                                                                                                    : 1
                                                                                                                                                                                                                              );
                                                                                                                                                                                                                           if (Ꮸ
                                                                                                                                                                                                                              != (
                                                                                                                                                                                                                                 11996L
                                                                                                                                                                                                                                    ^ 6594595141070524839L
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                              if (var10001
                                                                                                                                                                                                                                 == (
                                                                                                                                                                                                                                    26783
                                                                                                                                                                                                                                       ^ -26784
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                               {
                                                                                                                                                                                                                                 LONG_BASE = UNSAFE.arrayBaseOffset(
                                                                                                                                                                                                                                    long[].class
                                                                                                                                                                                                                                 );
                                                                                                                                                                                                                                 long var26 = Ꮸ;

                                                                                                                                                                                                                                 while (true) {
                                                                                                                                                                                                                                    long var27;
                                                                                                                                                                                                                                    switch ((int)var26) {
                                                                                                                                                                                                                                       case 903542321:
                                                                                                                                                                                                                                          var27 = 26373L
                                                                                                                                                                                                                                             ^ -7607086299391546335L;
                                                                                                                                                                                                                                          break;
                                                                                                                                                                                                                                       case 1022600335:
                                                                                                                                                                                                                                       default:
                                                                                                                                                                                                                                          Unsafe var28 = UNSAFE;
                                                                                                                                                                                                                                          boolean[] var62 = new boolean["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length()];
                                                                                                                                                                                                                                          var62[""
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length()] = (boolean)(9223
                                                                                                                                                                                                                                             ^ 9222);
                                                                                                                                                                                                                                          var62[8904
                                                                                                                                                                                                                                             ^ 8905] = (boolean)(20814
                                                                                                                                                                                                                                             ^ 20815);
                                                                                                                                                                                                                                          var62[6865
                                                                                                                                                                                                                                             ^ 6867] = (boolean)(13783
                                                                                                                                                                                                                                             ^ 13782);
                                                                                                                                                                                                                                          var62["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length()] = (boolean)("\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length());
                                                                                                                                                                                                                                          var10002 = Ꮸ;

                                                                                                                                                                                                                                          while (true) {
                                                                                                                                                                                                                                             switch ((int)var10002) {
                                                                                                                                                                                                                                                case 36417744:
                                                                                                                                                                                                                                                   var10002 = 11291L
                                                                                                                                                                                                                                                      ^ 6460344114491278813L;
                                                                                                                                                                                                                                                   break;
                                                                                                                                                                                                                                                case 830000177:
                                                                                                                                                                                                                                                   var10002 = 24830L
                                                                                                                                                                                                                                                      ^ -4588873525069299397L;
                                                                                                                                                                                                                                                   break;
                                                                                                                                                                                                                                                case 1022600335:
                                                                                                                                                                                                                                                default:
                                                                                                                                                                                                                                                   long var104 = Ꮸ;

                                                                                                                                                                                                                                                   while (true) {
                                                                                                                                                                                                                                                      switch ((int)var104) {
                                                                                                                                                                                                                                                         case -1678835227:
                                                                                                                                                                                                                                                            var104 = 23142L
                                                                                                                                                                                                                                                               ^ -6728846374871052154L;
                                                                                                                                                                                                                                                            break;
                                                                                                                                                                                                                                                         case 1022600335:
                                                                                                                                                                                                                                                         default:
                                                                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                                                                               long var124;
                                                                                                                                                                                                                                                               var10001 = (
                                                                                                                                                                                                                                                                        var124 = Ꮸ
                                                                                                                                                                                                                                                                           - (
                                                                                                                                                                                                                                                                              16489L
                                                                                                                                                                                                                                                                                 ^ -842985663815451704L
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                     == 0L
                                                                                                                                                                                                                                                                  ? 0
                                                                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                                                                     var124
                                                                                                                                                                                                                                                                           < 0L
                                                                                                                                                                                                                                                                        ? -1
                                                                                                                                                                                                                                                                        : 1
                                                                                                                                                                                                                                                                  );
                                                                                                                                                                                                                                                               if (Ꮸ
                                                                                                                                                                                                                                                                  != (
                                                                                                                                                                                                                                                                     16489L
                                                                                                                                                                                                                                                                        ^ -842985663815451704L
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                {
                                                                                                                                                                                                                                                                  if (var10001
                                                                                                                                                                                                                                                                     == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                   {
                                                                                                                                                                                                                                                                     TRUE_BYTE_VALUE = (byte)var28.getInt(
                                                                                                                                                                                                                                                                        var62,
                                                                                                                                                                                                                                                                        BOOLEAN_BASE
                                                                                                                                                                                                                                                                     );
                                                                                                                                                                                                                                                                     long var30 = Ꮸ;

                                                                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                                                                        long var31;
                                                                                                                                                                                                                                                                        switch ((int)var30) {
                                                                                                                                                                                                                                                                           case -1951906337:
                                                                                                                                                                                                                                                                              var31 = 13885L
                                                                                                                                                                                                                                                                                 ^ -1208433199248275698L;
                                                                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                                                                           case 1022600335:
                                                                                                                                                                                                                                                                           default:
                                                                                                                                                                                                                                                                              Unsafe var32 = UNSAFE;
                                                                                                                                                                                                                                                                              boolean[] var65 = new boolean[22894
                                                                                                                                                                                                                                                                                 ^ 22890];
                                                                                                                                                                                                                                                                              var65[""
                                                                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                    .length()] = (boolean)(21905
                                                                                                                                                                                                                                                                                 ^ 21905);
                                                                                                                                                                                                                                                                              var65["\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                    .length()] = (boolean)(12332
                                                                                                                                                                                                                                                                                 ^ 12332);
                                                                                                                                                                                                                                                                              var65[24127
                                                                                                                                                                                                                                                                                 ^ 24125] = (boolean)(""
                                                                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                    .length());
                                                                                                                                                                                                                                                                              var65[18549
                                                                                                                                                                                                                                                                                 ^ 18550] = (boolean)(27061
                                                                                                                                                                                                                                                                                 ^ 27061);
                                                                                                                                                                                                                                                                              var10002 = Ꮸ;

                                                                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                                                                 switch ((int)var10002) {
                                                                                                                                                                                                                                                                                    case -2140378318:
                                                                                                                                                                                                                                                                                       var10002 = 2542562805990388448L
                                                                                                                                                                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                             .length();
                                                                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                                                                    case -2020362504:
                                                                                                                                                                                                                                                                                       var10002 = 3964L
                                                                                                                                                                                                                                                                                          ^ -4132783413825732813L;
                                                                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                                                                    case 1022600335:
                                                                                                                                                                                                                                                                                    default:
                                                                                                                                                                                                                                                                                       var104 = Ꮸ;

                                                                                                                                                                                                                                                                                       while (true) {
                                                                                                                                                                                                                                                                                          switch ((int)var104) {
                                                                                                                                                                                                                                                                                             case 232172861:
                                                                                                                                                                                                                                                                                                var104 = 7456L
                                                                                                                                                                                                                                                                                                   ^ -472073112418563795L;
                                                                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                                                                             case 447180649:
                                                                                                                                                                                                                                                                                                var104 = 24537L
                                                                                                                                                                                                                                                                                                   ^ -1126694053673076345L;
                                                                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                                                                             case 1022600335:
                                                                                                                                                                                                                                                                                             default:
                                                                                                                                                                                                                                                                                                while (true) {
                                                                                                                                                                                                                                                                                                   long var125;
                                                                                                                                                                                                                                                                                                   var10001 = (
                                                                                                                                                                                                                                                                                                            var125 = Ꮸ
                                                                                                                                                                                                                                                                                                               - (
                                                                                                                                                                                                                                                                                                                  12828L
                                                                                                                                                                                                                                                                                                                     ^ -1393140213600208195L
                                                                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                                                                         == 0L
                                                                                                                                                                                                                                                                                                      ? 0
                                                                                                                                                                                                                                                                                                      : (
                                                                                                                                                                                                                                                                                                         var125
                                                                                                                                                                                                                                                                                                               < 0L
                                                                                                                                                                                                                                                                                                            ? -1
                                                                                                                                                                                                                                                                                                            : 1
                                                                                                                                                                                                                                                                                                      );
                                                                                                                                                                                                                                                                                                   if (Ꮸ
                                                                                                                                                                                                                                                                                                      != (
                                                                                                                                                                                                                                                                                                         12828L
                                                                                                                                                                                                                                                                                                            ^ -1393140213600208195L
                                                                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                                                                    {
                                                                                                                                                                                                                                                                                                      if (var10001
                                                                                                                                                                                                                                                                                                         == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                                                               .length()
                                                                                                                                                                                                                                                                                                            >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                                               .length()
                                                                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                                                                       {
                                                                                                                                                                                                                                                                                                         FALSE_BYTE_VALUE = (byte)var32.getInt(
                                                                                                                                                                                                                                                                                                            var65,
                                                                                                                                                                                                                                                                                                            BOOLEAN_BASE
                                                                                                                                                                                                                                                                                                         );
                                                                                                                                                                                                                                                                                                         break label524;
                                                                                                                                                                                                                                                                                                      }

                                                                                                                                                                                                                                                                                                      var10001 = 16647
                                                                                                                                                                                                                                                                                                         ^ 1923592792;
                                                                                                                                                                                                                                                                                                   }
                                                                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                                                                          }

                                                                                                                                                                                                                                                                                          var104 /= -9073689487458911352L
                                                                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                                                .length();
                                                                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                                                                    case 1559673158:
                                                                                                                                                                                                                                                                                       var10002 = 27773L
                                                                                                                                                                                                                                                                                          ^ 6620559941102329515L;
                                                                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                                                                 var10002 /= 12698L
                                                                                                                                                                                                                                                                                    ^ -5230303133596571801L;
                                                                                                                                                                                                                                                                              }
                                                                                                                                                                                                                                                                           case 1361922656:
                                                                                                                                                                                                                                                                              var31 = 30238L
                                                                                                                                                                                                                                                                                 ^ 6114648576122455708L;
                                                                                                                                                                                                                                                                        }

                                                                                                                                                                                                                                                                        var30 = var31
                                                                                                                                                                                                                                                                           / (
                                                                                                                                                                                                                                                                              14696L
                                                                                                                                                                                                                                                                                 ^ -6051904963458589516L
                                                                                                                                                                                                                                                                           );
                                                                                                                                                                                                                                                                     }
                                                                                                                                                                                                                                                                  }

                                                                                                                                                                                                                                                                  var10001 = 19831
                                                                                                                                                                                                                                                                     ^ -956394273;
                                                                                                                                                                                                                                                               }
                                                                                                                                                                                                                                                            }
                                                                                                                                                                                                                                                         case 1404070433:
                                                                                                                                                                                                                                                            var104 = 13192L
                                                                                                                                                                                                                                                               ^ 721149820273176551L;
                                                                                                                                                                                                                                                            break;
                                                                                                                                                                                                                                                         case 1893792328:
                                                                                                                                                                                                                                                            var104 = 7242L
                                                                                                                                                                                                                                                               ^ 6699651666042613679L;
                                                                                                                                                                                                                                                      }

                                                                                                                                                                                                                                                      var104 /= 2481L
                                                                                                                                                                                                                                                         ^ -4170417579681714589L;
                                                                                                                                                                                                                                                   }
                                                                                                                                                                                                                                             }

                                                                                                                                                                                                                                             var10002 /= 30231L
                                                                                                                                                                                                                                                ^ -6994610808898087271L;
                                                                                                                                                                                                                                          }
                                                                                                                                                                                                                                       case 1066401277:
                                                                                                                                                                                                                                          var27 = 12398L
                                                                                                                                                                                                                                             ^ -8949181125047894868L;
                                                                                                                                                                                                                                    }

                                                                                                                                                                                                                                    var26 = var27
                                                                                                                                                                                                                                       / (
                                                                                                                                                                                                                                          5944L
                                                                                                                                                                                                                                             ^ 3654050159405063263L
                                                                                                                                                                                                                                       );
                                                                                                                                                                                                                                 }
                                                                                                                                                                                                                              }

                                                                                                                                                                                                                              var10001 = 8071
                                                                                                                                                                                                                                 ^ -1073552680;
                                                                                                                                                                                                                           }
                                                                                                                                                                                                                        }
                                                                                                                                                                                                                     }

                                                                                                                                                                                                                     int var86 = 1386
                                                                                                                                                                                                                        ^ 1559685127;
                                                                                                                                                                                                                  }
                                                                                                                                                                                                               }
                                                                                                                                                                                                         }

                                                                                                                                                                                                         var25 = var44
                                                                                                                                                                                                            / (
                                                                                                                                                                                                               29188L
                                                                                                                                                                                                                  ^ -6540612446133624516L
                                                                                                                                                                                                            );
                                                                                                                                                                                                      }
                                                                                                                                                                                                   }

                                                                                                                                                                                                   var10001 = 8291
                                                                                                                                                                                                      ^ 1252598842;
                                                                                                                                                                                                }
                                                                                                                                                                                             }
                                                                                                                                                                                          case 1691948890:
                                                                                                                                                                                             var10002 = 22599L
                                                                                                                                                                                                ^ -8253083716334278808L;
                                                                                                                                                                                       }

                                                                                                                                                                                       var10002 /= 9656L
                                                                                                                                                                                          ^ 5162357849869261376L;
                                                                                                                                                                                    }
                                                                                                                                                                                 }

                                                                                                                                                                                 var10000 = 25473
                                                                                                                                                                                    ^ 1371951146;
                                                                                                                                                                              }
                                                                                                                                                                           }
                                                                                                                                                                     }
                                                                                                                                                                  }
                                                                                                                                                            }

                                                                                                                                                            var10002 /= 2712168236425554260L
                                                                                                                                                               >>> "\u0000\u0000"
                                                                                                                                                                  .length();
                                                                                                                                                         }
                                                                                                                                                   }

                                                                                                                                                   var21 = var45
                                                                                                                                                      / (
                                                                                                                                                         1890L
                                                                                                                                                            ^ -4297319120807217294L
                                                                                                                                                      );
                                                                                                                                                }
                                                                                                                                             }

                                                                                                                                             var10001 = 21159
                                                                                                                                                ^ -1565239081;
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                 }
                                                                                                                              }
                                                                                                                           case 1929197501:
                                                                                                                              var20 = (
                                                                                                                                    15675L
                                                                                                                                       ^ 1231649489044677246L
                                                                                                                                 )
                                                                                                                                 / (
                                                                                                                                    23408L
                                                                                                                                       ^ -1490793386696635755L
                                                                                                                                 );
                                                                                                                        }
                                                                                                                     }
                                                                                                                  case 1038447692:
                                                                                                                     var54 = 4139973907007928792L
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                                     break;
                                                                                                                  case 1382167677:
                                                                                                                     var54 = -5583467949219439968L
                                                                                                                        >>> "\u0000\u0000".length();
                                                                                                               }

                                                                                                               var53 = var54 / (20955L ^ -6836480923498056844L);
                                                                                                            }
                                                                                                         }

                                                                                                         int var80 = 27988 ^ -1245570228;
                                                                                                      }
                                                                                                   }
                                                                                             }

                                                                                             var18 = var46 / (8949L ^ -8974071893676801745L);
                                                                                          }
                                                                                       }

                                                                                       var10001 = 261 ^ -1142773677;
                                                                                    }
                                                                                 }
                                                                           }

                                                                           var10002 /= 7168L ^ -8450186448573776299L;
                                                                        }
                                                                     case 1937768850:
                                                                        var17 = 5124L ^ -2038596047710085204L;
                                                                  }

                                                                  var16 = var17 / (10203L ^ 8836766018543024449L);
                                                               }
                                                            case 1830637888:
                                                               var50 = 5816L ^ 7620875167557685662L;
                                                         }

                                                         var49 = var50 / (14349L ^ -514018025829553206L);
                                                      }
                                                }

                                                var10002 /= 32731L ^ -7610183408680359429L;
                                             }
                                          }

                                          int var76 = 1770796172 >>> "\u0000\u0000".length();
                                       }
                                    }
                              }

                              var10002 /= 30906L ^ 9030612744195346251L;
                           }
                        } catch (Exception var5) {
                           long var13 = Ꮸ;

                           while (true) {
                              switch ((int)var13) {
                                 case 238886872:
                                    var13 = (26664L ^ 5204973130775466471L) / (14119L ^ -9009261838743948028L);
                                    break;
                                 case 1022600335:
                                 default:
                                    AssertionError var14 = new AssertionError;

                                    while (true) {
                                       long var126;
                                       int var102 = (var126 = Ꮸ - (14163L ^ -5052857997829609547L)) == 0L ? 0 : (var126 < 0L ? -1 : 1);
                                       if (Ꮸ != (14163L ^ -5052857997829609547L)) {
                                          if (var102 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             var14./* $VF: Unable to resugar constructor */<init>(var5);
                                             throw var14;
                                          }

                                          var102 = 19685 ^ -1933661114;
                                       }
                                    }
                              }
                           }
                        }

                        int var6 = 16061 ^ 16060;

                        try {
                           label508:
                           while (true) {
                              long var127;
                              var10000 = (var127 = Ꮸ - (167556777776430584L >>> "\u0000\u0000".length())) == 0L ? 0 : (var127 < 0L ? -1 : 1);
                              if (var10000 != 0) {
                                 if (var10000 == (20431 ^ 20430)) {
                                    Unsafe var36 = UNSAFE;
                                    byte[] var68 = new byte["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                                    long var90 = Ꮸ;

                                    while (true) {
                                       switch ((int)var90) {
                                          case -513734404:
                                             var90 = 15038L ^ 5107948812800125722L;
                                             break;
                                          case 138051803:
                                             var90 = 26524L ^ 2492452246905769906L;
                                             break;
                                          case 1022600335:
                                          default:
                                             while (true) {
                                                long var128;
                                                int var107 = (var128 = Ꮸ - (21718L ^ 7361186764061152078L)) == 0L ? 0 : (var128 < 0L ? -1 : 1);
                                                if (Ꮸ != (21718L ^ 7361186764061152078L)) {
                                                   if (var107 == (7435 ^ -7436)) {
                                                      var36.getByte(var68, BYTE_BASE);
                                                      break label508;
                                                   }

                                                   var107 = 7417 ^ -656264776;
                                                }
                                             }
                                       }

                                       var90 /= 24608L ^ 7277360089392156033L;
                                    }
                                 }

                                 var10000 = 6369 ^ -435316288;
                              }
                           }
                        } catch (Throwable var4) {
                           var6 = 8371 ^ 8371;
                        }

                        UnsafeAccess var39;
                        if (var6 != 0) {
                           label477:
                           while (true) {
                              long var129;
                              var10000 = (var129 = Ꮸ - (24255L ^ -248462724345160455L)) == 0L ? 0 : (var129 < 0L ? -1 : 1);
                              if (Ꮸ != (24255L ^ -248462724345160455L)) {
                                 if (var10000 == (30969 ^ 30968)) {
                                    var39 = new UnsafeAccess;

                                    while (true) {
                                       long var130;
                                       int var91 = (var130 = Ꮸ - (29698L ^ -6588039010350184250L)) == 0L ? 0 : (var130 < 0L ? -1 : 1);
                                       if (Ꮸ != (29698L ^ -6588039010350184250L)) {
                                          if (var91 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                             var39./* $VF: Unable to resugar constructor */<init>();
                                             break label477;
                                          }

                                          var91 = 11962 ^ 1320177778;
                                       }
                                    }
                                 }

                                 var10000 = 29582 ^ 73996977;
                              }
                           }
                        } else {
                           while (true) {
                              long var131;
                              var10000 = (var131 = Ꮸ - (24388L ^ 8795158945899043980L)) == 0L ? 0 : (var131 < 0L ? -1 : 1);
                              if (Ꮸ != (24388L ^ 8795158945899043980L)) {
                                 if (var10000 == (6810 ^ -6811)) {
                                    var39 = OLD_INSTANCE;
                                    break;
                                 }

                                 var10000 = 1565418640 >>> "\u0000\u0000".length();
                              }
                           }
                        }

                        while (true) {
                           long var132;
                           var10001 = (var132 = Ꮸ - (15662L ^ -6468783611518909746L)) == 0L ? 0 : (var132 < 0L ? -1 : 1);
                           if (Ꮸ != (15662L ^ -6468783611518909746L)) {
                              if (var10001 == (29489 ^ 29488)) {
                                 INSTANCE = var39;
                                 long var42 = Ꮸ;

                                 while (true) {
                                    long var43;
                                    switch ((int)var42) {
                                       case -1774247590:
                                          var43 = 15915L ^ 9140323266712945254L;
                                          break;
                                       case 469760598:
                                          var43 = 8958L ^ -3445729862592607970L;
                                          break;
                                       case 1022600335:
                                       default:
                                          while (true) {
                                             long var133;
                                             var10001 = (var133 = Ꮸ - (11644L ^ -8790975025862628809L)) == 0L ? 0 : (var133 < 0L ? -1 : 1);
                                             if (Ꮸ != (11644L ^ -8790975025862628809L)) {
                                                if (var10001 == (12483 ^ 12482)) {
                                                   while (true) {
                                                      long var134;
                                                      var10001 = (var134 = Ꮸ - (22129L ^ -985364835078056445L)) == 0L ? 0 : (var134 < 0L ? -1 : 1);
                                                      if (Ꮸ != (22129L ^ -985364835078056445L)) {
                                                         if (var10001 == (12564 ^ 12565)) {
                                                            INSTANCE_NON_NATIVE = Access.newDefaultReverseAccess(INSTANCE);
                                                            return;
                                                         }

                                                         var10001 = 2003686548 >>> "\u0000\u0000".length();
                                                      }
                                                   }
                                                }

                                                var10001 = 27322 ^ 1368897793;
                                             }
                                          }
                                    }

                                    var42 = var43 / (20699L ^ 1624157375451365909L);
                                 }
                              }

                              var10001 = 872 ^ -846688878;
                           }
                        }
                     }

                     var10001 = 28990 ^ -1614430016;
                  }
               }
            }

            var10000 = 26208 ^ -307642635;
         }
      }
   }

   @Override
   protected Access<Object> reverseAccess() {
      while (true) {
         long var2;
         int var10000 = (var2 = Ꮸ - (376L ^ -3189811757498126498L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (376L ^ -3189811757498126498L)) {
            if (var10000 == (13995 ^ 13994)) {
               return INSTANCE_NON_NATIVE;
            }

            var10000 = 11453 ^ -1313301615;
         }
      }
   }

   @Override
   public long getUnsignedInt(Object var1, long var2) {
      while (true) {
         long var6;
         int var10003 = (var6 = Ꮸ - (7794L ^ -9198612365895726402L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (7794L ^ -9198612365895726402L)) {
            if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var7;
                  int var10001 = (var7 = Ꮸ - (24381L ^ -8736437310688853754L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (24381L ^ -8736437310688853754L)) {
                     if (var10001 == (3033 ^ 3032)) {
                        return Primitives.unsignedInt(this.getInt(var1, var2));
                     }

                     var10001 = 15685 ^ 1573017933;
                  }
               }
            }

            var10003 = 6593 ^ 1172701316;
         }
      }
   }

   @Override
   public int getUnsignedShort(Object var1, long var2) {
      long var10003 = Ꮸ;

      while (true) {
         switch ((int)var10003) {
            case -694317679:
               var10003 = 16471L ^ -4686866051463170439L;
               break;
            case 286890987:
               var10003 = 26626L ^ -3683603466845317226L;
               break;
            case 1022600335:
            default:
               while (true) {
                  long var6;
                  int var10001 = (var6 = Ꮸ - (3499L ^ -9195812084498444913L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
                  if (Ꮸ != (3499L ^ -9195812084498444913L)) {
                     if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                        return Primitives.unsignedShort(this.getShort(var1, var2));
                     }

                     var10001 = 27199 ^ -1701431704;
                  }
               }
            case 1716639546:
               var10003 = 23379L ^ 2140518031128212155L;
         }

         var10003 /= 4188364258020162532L >>> "\u0000\u0000".length();
      }
   }

   @Override
   public ByteOrder byteOrder(Object var1) {
      while (true) {
         long var3;
         int var10000 = (var3 = Ꮸ - (15568L ^ -644257997591036247L)) == 0L ? 0 : (var3 < 0L ? -1 : 1);
         if (Ꮸ != (15568L ^ -644257997591036247L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               return ByteOrder.nativeOrder();
            }

            var10000 = -492408100 >>> "\u0000\u0000".length();
         }
      }
   }

   @Override
   public long getLong(Object var1, long var2) {
      while (true) {
         long var6;
         int var10000 = (var6 = Ꮸ - (15905L ^ -5895707163631838021L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (15905L ^ -5895707163631838021L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -582583206:
                        var10003 = 1637L ^ -5725113468892772547L;
                        break;
                     case 455119127:
                        var10003 = 30288L ^ 7919373125595617394L;
                        break;
                     case 1022600335:
                     default:
                        return UNSAFE.getLong(var1, var2);
                     case 2118140087:
                        var10003 = 1584L ^ 5730767480829409107L;
                  }

                  var10003 /= 4820L ^ -8374353098988969020L;
               }
            }

            var10000 = 22011 ^ 1115352421;
         }
      }
   }

   @Override
   public int getUnsignedByte(Object var1, long var2) {
      while (true) {
         long var6;
         int var10003 = (var6 = Ꮸ - (20796L ^ 3522191400331217873L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (20796L ^ 3522191400331217873L)) {
            if (var10003 == (28248 ^ -28249)) {
               while (true) {
                  long var7;
                  int var10001 = (var7 = Ꮸ - (28306L ^ -5017709250797598409L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
                  if (Ꮸ != (28306L ^ -5017709250797598409L)) {
                     if (var10001 == (16585 ^ 16584)) {
                        return Primitives.unsignedByte(this.getByte(var1, var2));
                     }

                     var10001 = 11294 ^ 1938338469;
                  }
               }
            }

            var10003 = 31843 ^ 1328722051;
         }
      }
   }

   @Override
   public int getShort(Object var1, long var2) {
      while (true) {
         long var6;
         int var10000 = (var6 = Ꮸ - (2399L ^ 5729805116460533640L)) == 0L ? 0 : (var6 < 0L ? -1 : 1);
         if (Ꮸ != (2399L ^ 5729805116460533640L)) {
            if (var10000 == (28432 ^ -28433)) {
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case -945620216:
                        var10003 = 13195L ^ 8870698901662372071L;
                        break;
                     case -814790057:
                        var10003 = 7181L ^ -3905849706566024518L;
                        break;
                     case 400175026:
                        var10003 = 25134L ^ 2669068653422209215L;
                        break;
                     case 1022600335:
                     default:
                        return UNSAFE.getShort(var1, var2);
                  }

                  var10003 /= 9088L ^ -7553544238855100538L;
               }
            }

            var10000 = 12822 ^ 1378465116;
         }
      }
   }

   @Override
   public int getByte(Object var1, long var2) {
      while (true) {
         long var7;
         int var10000 = (var7 = Ꮸ - (19114L ^ 7923199171425924780L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
         if (Ꮸ != (19114L ^ 7923199171425924780L)) {
            if (var10000 == (1737 ^ -1738)) {
               Unsafe var5 = UNSAFE;

               while (true) {
                  long var8;
                  int var10003 = (var8 = Ꮸ - (8944894803551817920L >>> "\u0000\u0000".length())) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                  if (var10003 != 0) {
                     if (var10003 == (9662 ^ 9663)) {
                        return var5.getByte(var1, var2);
                     }

                     var10003 = 1519 ^ -1980380064;
                  }
               }
            }

            var10000 = -1740425432 >>> "\u0000\u0000".length();
         }
      }
   }

   private UnsafeAccess() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case 911204319:
               var10001 = (5383L ^ -2020738238448694808L) / (25384L ^ -4786397271460272130L);
               break;
            case 1022600335:
            default:
               super();
               return;
         }
      }
   }

   @Override
   public int getInt(Object var1, long var2) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case -1117903748:
               var10000 = 12905L ^ -8793927210524491658L;
               break;
            case 715812570:
               var10000 = 13743L ^ 7723662431436547386L;
               break;
            case 1022600335:
            default:
               long var10003 = Ꮸ;

               while (true) {
                  switch ((int)var10003) {
                     case 286495941:
                        var10003 = (7229L ^ -4075094916138909624L) / (996L ^ -7748755335160630973L);
                        break;
                     case 1022600335:
                     default:
                        return UNSAFE.getInt(var1, var2);
                  }
               }
         }

         var10000 /= 26382L ^ 5868020399179014426L;
      }
   }

   private static class OldUnsafeAccessBigEndian extends UnsafeAccess {
      protected static long Ꮸ;

      private OldUnsafeAccessBigEndian() {
         while (true) {
            long var2;
            int var10002 = (var2 = Ꮸ - (587L ^ -2113582315655000850L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
            if (Ꮸ != (587L ^ -2113582315655000850L)) {
               if (var10002 == (31175 ^ 31174)) {
                  super();
                  return;
               }

               var10002 = 7488 ^ -1616725181;
            }
         }
      }

      @Override
      public int getByte(Object var1, long var2) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -1435091827:
                  var10000 = 8650L ^ 2511337067685838310L;
                  break;
               case -1146637129:
                  var10000 = 19456L ^ -3517229921406782724L;
                  break;
               case 434571151:
                  var10000 = 24952L ^ -2227925239760899964L;
                  break;
               case 841141633:
               default:
                  long var10002 = var2 - (27397L ^ 27398L);
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case 841141633:
                        default:
                           return (byte)UNSAFE.getInt(var1, var10002);
                        case 1076045951:
                           var10003 = (776L ^ -8039724062661909155L) / (12100L ^ -7997318758002873588L);
                     }
                  }
            }

            var10000 /= 15632L ^ -6901271539259632800L;
         }
      }

      @Override
      public int getShort(Object var1, long var2) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -88579786:
                  var10000 = (18060L ^ -3434397827119864177L) / (27960L ^ -5937207735988472571L);
                  break;
               case 841141633:
               default:
                  while (true) {
                     long var5;
                     int var10003 = (var5 = Ꮸ - (8813L ^ -5860589595260821545L)) == 0L ? 0 : (var5 < 0L ? -1 : 1);
                     if (Ꮸ != (8813L ^ -5860589595260821545L)) {
                        if (var10003 == (13258 ^ 13259)) {
                           return (short)UNSAFE.getInt(var1, var2 - (29196L ^ 29198L));
                        }

                        var10003 = 32525 ^ -683798115;
                     }
                  }
            }
         }
      }
   }

   private static class OldUnsafeAccessLittleEndian extends UnsafeAccess {
      protected static long Ꮸ;

      @Override
      public int getByte(Object var1, long var2) {
         while (true) {
            long var7;
            int var10000 = (var7 = Ꮸ - (15736L ^ 2358021854228493318L)) == 0L ? 0 : (var7 < 0L ? -1 : 1);
            if (Ꮸ != (15736L ^ 2358021854228493318L)) {
               if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                  Unsafe var5 = UNSAFE;

                  while (true) {
                     long var8;
                     int var10003 = (var8 = Ꮸ - (26202L ^ -4765551904034708734L)) == 0L ? 0 : (var8 < 0L ? -1 : 1);
                     if (Ꮸ != (26202L ^ -4765551904034708734L)) {
                        if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                           return var5.getInt(var1, var2 - (12L >>> "\u0000\u0000".length())) >> (3993 ^ 3969);
                        }

                        var10003 = 3129 ^ 1564838655;
                     }
                  }
               }

               var10000 = 31703 ^ -562361745;
            }
         }
      }

      @Override
      public int getShort(Object var1, long var2) {
         long var10000 = Ꮸ;

         while (true) {
            switch ((int)var10000) {
               case -1695857757:
                  var10000 = 18474L ^ 6099969971976502711L;
                  break;
               case -1119555896:
                  var10000 = 4400617951446134452L >>> "\u0000\u0000".length();
                  break;
               case -841280232:
               default:
                  Unsafe var4 = UNSAFE;
                  long var10002 = var2 - (8L >>> "\u0000\u0000".length());
                  long var10003 = Ꮸ;

                  while (true) {
                     switch ((int)var10003) {
                        case -1410030850:
                           var10003 = 28988L ^ -8158447757355921875L;
                           break;
                        case -841280232:
                        default:
                           return var4.getInt(var1, var10002) >> (13817 ^ 13801);
                        case 557809303:
                           var10003 = 4991L ^ -2387490487955528471L;
                           break;
                        case 1147180629:
                           var10003 = 19273L ^ 1819931536043877722L;
                     }

                     var10003 /= 7536L ^ -3977325969281094876L;
                  }
            }

            var10000 /= 22250L ^ -6554608695628387140L;
         }
      }

      private OldUnsafeAccessLittleEndian() {
         long var10002 = Ꮸ;

         while (true) {
            switch ((int)var10002) {
               case -1191821111:
                  var10002 = 27533L ^ -8937312751957514417L;
                  break;
               case -997377944:
                  var10002 = 6650L ^ -4874560087889938189L;
                  break;
               case -841280232:
               default:
                  super();
                  return;
               case 320212564:
                  var10002 = 22924L ^ -5803184765299384309L;
            }

            var10002 /= 12934L ^ 6968640297230240922L;
         }
      }
   }
}
