package sdk;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class SDK {
   private static final Map<Class<?>, String> TYPE_HASHES;
   static long Ꮸ;
   private static final Map<Class<?>, Set<String>> HIERARCHY_HASHES;

   private static Set<String> computeHierarchyHashes(Class<?> var0, int var1) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 462666753:
               var10000 = 30350L ^ 8245031862276494870L;
               break;
            case 702607309:
            default:
               HashSet var8 = new HashSet;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -911453774:
                        var10002 = -6911173390939164652L >>> "\u0000\u0000".length();
                        break;
                     case 338303845:
                        var10002 = 21856L ^ -851943165550002954L;
                        break;
                     case 702607309:
                     default:
                        var8./* $VF: Unable to resugar constructor */<init>();
                        HashSet var2 = var8;

                        while (true) {
                           long var42;
                           int var9 = (var42 = Ꮸ - (206L ^ -7177307755329560109L)) == 0L ? 0 : (var42 < 0L ? -1 : 1);
                           if (Ꮸ != (206L ^ -7177307755329560109L)) {
                              if (var9 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 LinkedList var11 = new LinkedList;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case 117649489:
                                          var10002 = (15277L ^ -3254782854205111041L) / (16429L ^ 6004930029455958484L);
                                          break;
                                       case 702607309:
                                       default:
                                          var11./* $VF: Unable to resugar constructor */<init>();
                                          LinkedList var3 = var11;
                                          var10000 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10000) {
                                                case -2136755143:
                                                   var10000 = 19550L ^ -1660877707708103227L;
                                                   break;
                                                case 702607309:
                                                default:
                                                   HashSet var14 = new HashSet;
                                                   var10002 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10002) {
                                                         case -1011803619:
                                                            var10002 = (9210088870117645844L >>> "\u0000\u0000".length()) / (25358L ^ -8977222006747754849L);
                                                            break;
                                                         case 702607309:
                                                         default:
                                                            var14./* $VF: Unable to resugar constructor */<init>();
                                                            HashSet var4 = var14;
                                                            var10002 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10002) {
                                                                  case -734312529:
                                                                     var10002 = 25491L ^ -5686937729798603782L;
                                                                     break;
                                                                  case 702607309:
                                                                  default:
                                                                     var3.add(var0);

                                                                     label281:
                                                                     while (true) {
                                                                        long var10001 = Ꮸ;

                                                                        while (true) {
                                                                           switch ((int)var10001) {
                                                                              case -81259171:
                                                                                 var10001 = 22364L ^ -8212052067958937469L;
                                                                                 break;
                                                                              case 702607309:
                                                                              default:
                                                                                 if (var3.isEmpty()) {
                                                                                    var10001 = Ꮸ;

                                                                                    while (true) {
                                                                                       switch ((int)var10001) {
                                                                                          case -931629121:
                                                                                             var10001 = 28553L ^ -7035925171422161945L;
                                                                                             break;
                                                                                          case -808535202:
                                                                                             var10001 = 13859L ^ -3416114791321807348L;
                                                                                             break;
                                                                                          case 702607309:
                                                                                          default:
                                                                                             return Collections.unmodifiableSet(var2);
                                                                                       }

                                                                                       var10001 /= 26927L ^ -1829443810003151776L;
                                                                                    }
                                                                                 }

                                                                                 while (true) {
                                                                                    long var43;
                                                                                    int var16 = (var43 = Ꮸ - (11373L ^ 4960551976692071692L)) == 0L
                                                                                       ? 0
                                                                                       : (var43 < 0L ? -1 : 1);
                                                                                    if (Ꮸ != (11373L ^ 4960551976692071692L)) {
                                                                                       if (var16
                                                                                          == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                          Class var5 = (Class)var3.poll();
                                                                                          if (var5 != null) {
                                                                                             var10002 = Ꮸ;

                                                                                             while (true) {
                                                                                                switch ((int)var10002) {
                                                                                                   case 702607309:
                                                                                                   default:
                                                                                                      if (var4.add(var5)) {
                                                                                                         while (true) {
                                                                                                            long var44;
                                                                                                            int var18 = (
                                                                                                                     var44 = Ꮸ
                                                                                                                        - (10076L ^ 5322374067842197279L)
                                                                                                                  )
                                                                                                                  == 0L
                                                                                                               ? 0
                                                                                                               : (var44 < 0L ? -1 : 1);
                                                                                                            if (Ꮸ != (10076L ^ 5322374067842197279L)) {
                                                                                                               if (var18
                                                                                                                  == "\u0000\u0000\u0000\u0000".length()
                                                                                                                     >>> "\u0000\u0000".length()) {
                                                                                                                  Map var20 = TYPE_HASHES;
                                                                                                                  long var10004 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var10004) {
                                                                                                                        case -1843300505:
                                                                                                                           var10004 = 24838L
                                                                                                                              ^ 4627957822231309868L;
                                                                                                                           break;
                                                                                                                        case -597923931:
                                                                                                                           var10004 = 4799534793167938932L
                                                                                                                              >>> "\u0000\u0000".length();
                                                                                                                           break;
                                                                                                                        case 702607309:
                                                                                                                        default:
                                                                                                                           Function var10003 = var1x -> {
                                                                                                                              long var10000x = Ꮸ;

                                                                                                                              while (true) {
                                                                                                                                 switch ((int)var10000x) {
                                                                                                                                    case -1470615664:
                                                                                                                                       var10000x = 22820L
                                                                                                                                          ^ -2514114974411645663L;
                                                                                                                                       break;
                                                                                                                                    case 133133389:
                                                                                                                                       var10000x = 16585L
                                                                                                                                          ^ 593282829137088628L;
                                                                                                                                       break;
                                                                                                                                    case 702607309:
                                                                                                                                    default:
                                                                                                                                       StringBuilder var5x = new StringBuilder;
                                                                                                                                       long var10002x = Ꮸ;

                                                                                                                                       while (true) {
                                                                                                                                          switch ((int)var10002x) {
                                                                                                                                             case -2001938338:
                                                                                                                                                var10002x = (
                                                                                                                                                      22142L
                                                                                                                                                         ^ -8364121453266628219L
                                                                                                                                                   )
                                                                                                                                                   / (
                                                                                                                                                      13931L
                                                                                                                                                         ^ 5917919687919640052L
                                                                                                                                                   );
                                                                                                                                                break;
                                                                                                                                             case 702607309:
                                                                                                                                             default:
                                                                                                                                                var5x./* $VF: Unable to resugar constructor */<init>();
                                                                                                                                                byte[] var3x = new byte[313
                                                                                                                                                   ^ 313];
                                                                                                                                                String var10001x = new String(
                                                                                                                                                   var3x
                                                                                                                                                );
                                                                                                                                                var10002x = Ꮸ;

                                                                                                                                                while (true) {
                                                                                                                                                   switch ((int)var10002x) {
                                                                                                                                                      case 702607309:
                                                                                                                                                      default:
                                                                                                                                                         while (true) {
                                                                                                                                                            long var21x;
                                                                                                                                                            int var12x = (
                                                                                                                                                                     var21x = Ꮸ
                                                                                                                                                                        - (
                                                                                                                                                                           19301L
                                                                                                                                                                              ^ -2006972972794658421L
                                                                                                                                                                        )
                                                                                                                                                                  )
                                                                                                                                                                  == 0L
                                                                                                                                                               ? 0
                                                                                                                                                               : (
                                                                                                                                                                  var21x
                                                                                                                                                                        < 0L
                                                                                                                                                                     ? -1
                                                                                                                                                                     : 1
                                                                                                                                                               );
                                                                                                                                                            if (Ꮸ
                                                                                                                                                               != (
                                                                                                                                                                  19301L
                                                                                                                                                                     ^ -2006972972794658421L
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               if (var12x
                                                                                                                                                                  == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                        .length()
                                                                                                                                                                     >>> "\u0000\u0000"
                                                                                                                                                                        .length()
                                                                                                                                                                  )
                                                                                                                                                                {
                                                                                                                                                                  LongHashFunction var8x = LongHashFunction.xx3(
                                                                                                                                                                     var1
                                                                                                                                                                  );
                                                                                                                                                                  long var10003x = Ꮸ;

                                                                                                                                                                  while (true) {
                                                                                                                                                                     switch ((int)var10003x) {
                                                                                                                                                                        case -202038835:
                                                                                                                                                                           var10003x = 228L
                                                                                                                                                                              ^ 5039366572763046038L;
                                                                                                                                                                           break;
                                                                                                                                                                        case 506087880:
                                                                                                                                                                           var10003x = 3668L
                                                                                                                                                                              ^ -7882402274241394780L;
                                                                                                                                                                           break;
                                                                                                                                                                        case 702607309:
                                                                                                                                                                        default:
                                                                                                                                                                           while (true) {
                                                                                                                                                                              long var22x;
                                                                                                                                                                              int var10005 = (
                                                                                                                                                                                       var22x = Ꮸ
                                                                                                                                                                                          - (
                                                                                                                                                                                             29927L
                                                                                                                                                                                                ^ 4656696557254057772L
                                                                                                                                                                                          )
                                                                                                                                                                                    )
                                                                                                                                                                                    == 0L
                                                                                                                                                                                 ? 0
                                                                                                                                                                                 : (
                                                                                                                                                                                    var22x
                                                                                                                                                                                          < 0L
                                                                                                                                                                                       ? -1
                                                                                                                                                                                       : 1
                                                                                                                                                                                 );
                                                                                                                                                                              if (Ꮸ
                                                                                                                                                                                 != (
                                                                                                                                                                                    29927L
                                                                                                                                                                                       ^ 4656696557254057772L
                                                                                                                                                                                 )
                                                                                                                                                                                 )
                                                                                                                                                                               {
                                                                                                                                                                                 if (var10005
                                                                                                                                                                                    == (
                                                                                                                                                                                       23540
                                                                                                                                                                                          ^ 23541
                                                                                                                                                                                    )
                                                                                                                                                                                    )
                                                                                                                                                                                  {
                                                                                                                                                                                    String var14x = var1x.getName()
                                                                                                                                                                                       .replace(
                                                                                                                                                                                          (char)(184
                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                .length()),
                                                                                                                                                                                          (char)('暱'
                                                                                                                                                                                             ^ '暞')
                                                                                                                                                                                       );
                                                                                                                                                                                    var10003x = Ꮸ;

                                                                                                                                                                                    while (true) {
                                                                                                                                                                                       switch ((int)var10003x) {
                                                                                                                                                                                          case -1730904544:
                                                                                                                                                                                             var10003x = 19454L
                                                                                                                                                                                                ^ 9152731150129549874L;
                                                                                                                                                                                             break;
                                                                                                                                                                                          case -156309059:
                                                                                                                                                                                             var10003x = 29019L
                                                                                                                                                                                                ^ -4504126398689716481L;
                                                                                                                                                                                             break;
                                                                                                                                                                                          case 702607309:
                                                                                                                                                                                          default:
                                                                                                                                                                                             while (true) {
                                                                                                                                                                                                long var23x;
                                                                                                                                                                                                int var15x = (
                                                                                                                                                                                                         var23x = Ꮸ
                                                                                                                                                                                                            - (
                                                                                                                                                                                                               -7039241443368581428L
                                                                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                                                                     .length()
                                                                                                                                                                                                            )
                                                                                                                                                                                                      )
                                                                                                                                                                                                      == 0L
                                                                                                                                                                                                   ? 0
                                                                                                                                                                                                   : (
                                                                                                                                                                                                      var23x
                                                                                                                                                                                                            < 0L
                                                                                                                                                                                                         ? -1
                                                                                                                                                                                                         : 1
                                                                                                                                                                                                   );
                                                                                                                                                                                                if (var15x
                                                                                                                                                                                                   != 0
                                                                                                                                                                                                   )
                                                                                                                                                                                                 {
                                                                                                                                                                                                   if (var15x
                                                                                                                                                                                                      == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                            .length()
                                                                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                                                                            .length()
                                                                                                                                                                                                      )
                                                                                                                                                                                                    {
                                                                                                                                                                                                      StringBuilder var7x = var5x.append(
                                                                                                                                                                                                            var10001x
                                                                                                                                                                                                         )
                                                                                                                                                                                                         .append(
                                                                                                                                                                                                            var8x.hashChars(
                                                                                                                                                                                                               var14x
                                                                                                                                                                                                            )
                                                                                                                                                                                                         );
                                                                                                                                                                                                      long var10x = Ꮸ;

                                                                                                                                                                                                      while (true) {
                                                                                                                                                                                                         switch ((int)var10x) {
                                                                                                                                                                                                            case 702607309:
                                                                                                                                                                                                            default:
                                                                                                                                                                                                               return var7x.toString();
                                                                                                                                                                                                            case 1162793910:
                                                                                                                                                                                                               var10x = (
                                                                                                                                                                                                                     7968L
                                                                                                                                                                                                                        ^ -59830139489167863L
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                  / (
                                                                                                                                                                                                                     18712L
                                                                                                                                                                                                                        ^ 8526628341148403234L
                                                                                                                                                                                                                  );
                                                                                                                                                                                                         }
                                                                                                                                                                                                      }
                                                                                                                                                                                                   }

                                                                                                                                                                                                   int var16x = 10314
                                                                                                                                                                                                      ^ 1803203180;
                                                                                                                                                                                                }
                                                                                                                                                                                             }
                                                                                                                                                                                       }

                                                                                                                                                                                       var10003x /= 8351L
                                                                                                                                                                                          ^ -8351127601195761800L;
                                                                                                                                                                                    }
                                                                                                                                                                                 }

                                                                                                                                                                                 var10005 = 15784
                                                                                                                                                                                    ^ -1377720548;
                                                                                                                                                                              }
                                                                                                                                                                           }
                                                                                                                                                                        case 2126691449:
                                                                                                                                                                           var10003x = 12029L
                                                                                                                                                                              ^ 4062376571920852343L;
                                                                                                                                                                     }

                                                                                                                                                                     var10003x /= 27787L
                                                                                                                                                                        ^ -4048246861613497494L;
                                                                                                                                                                  }
                                                                                                                                                               }

                                                                                                                                                               int var13x = 1287068900
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length();
                                                                                                                                                            }
                                                                                                                                                         }
                                                                                                                                                      case 750823191:
                                                                                                                                                         var10002x = (
                                                                                                                                                               3969995420799840572L
                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                     .length()
                                                                                                                                                            )
                                                                                                                                                            / (
                                                                                                                                                               11640L
                                                                                                                                                                  ^ -5544435835123136767L
                                                                                                                                                            );
                                                                                                                                                   }
                                                                                                                                                }
                                                                                                                                          }
                                                                                                                                       }
                                                                                                                                    case 1864145147:
                                                                                                                                       var10000x = 13237L
                                                                                                                                          ^ -2664755285916681242L;
                                                                                                                                 }

                                                                                                                                 var10000x /= 16298L
                                                                                                                                    ^ -5743471998564041970L;
                                                                                                                              }
                                                                                                                           };
                                                                                                                           var10004 = Ꮸ;

                                                                                                                           while (true) {
                                                                                                                              switch ((int)var10004) {
                                                                                                                                 case 702607309:
                                                                                                                                 default:
                                                                                                                                    String var21 = (String)var20.computeIfAbsent(
                                                                                                                                       var5, var10003
                                                                                                                                    );
                                                                                                                                    var10002 = Ꮸ;

                                                                                                                                    while (true) {
                                                                                                                                       switch ((int)var10002) {
                                                                                                                                          case -1929369954:
                                                                                                                                             var10002 = 18410L
                                                                                                                                                ^ 7672558962001198183L;
                                                                                                                                             break;
                                                                                                                                          case 194137543:
                                                                                                                                             var10002 = 6028L
                                                                                                                                                ^ 4753203668462172149L;
                                                                                                                                             break;
                                                                                                                                          case 313813632:
                                                                                                                                             var10002 = 5300L
                                                                                                                                                ^ -7908970979061066124L;
                                                                                                                                             break;
                                                                                                                                          case 702607309:
                                                                                                                                          default:
                                                                                                                                             var2.add(var21);
                                                                                                                                             var10001 = Ꮸ;

                                                                                                                                             while (true) {
                                                                                                                                                switch ((int)var10001) {
                                                                                                                                                   case 702607309:
                                                                                                                                                   default:
                                                                                                                                                      Class var6 = var5.getSuperclass();
                                                                                                                                                      if (var6
                                                                                                                                                         != null
                                                                                                                                                         )
                                                                                                                                                       {
                                                                                                                                                         var10002 = Ꮸ;

                                                                                                                                                         label250:
                                                                                                                                                         while (true) {
                                                                                                                                                            switch ((int)var10002) {
                                                                                                                                                               case -1107271652:
                                                                                                                                                                  var10002 = (
                                                                                                                                                                        6176L
                                                                                                                                                                           ^ -3151882318177257295L
                                                                                                                                                                     )
                                                                                                                                                                     / (
                                                                                                                                                                        28935L
                                                                                                                                                                           ^ 6879437220818837420L
                                                                                                                                                                     );
                                                                                                                                                                  break;
                                                                                                                                                               case 702607309:
                                                                                                                                                               default:
                                                                                                                                                                  var3.add(
                                                                                                                                                                     var6
                                                                                                                                                                  );
                                                                                                                                                                  break label250;
                                                                                                                                                            }
                                                                                                                                                         }
                                                                                                                                                      }

                                                                                                                                                      while (true) {
                                                                                                                                                         long var45;
                                                                                                                                                         int var33 = (
                                                                                                                                                                  var45 = Ꮸ
                                                                                                                                                                     - (
                                                                                                                                                                        20206L
                                                                                                                                                                           ^ -184863731117953003L
                                                                                                                                                                     )
                                                                                                                                                               )
                                                                                                                                                               == 0L
                                                                                                                                                            ? 0
                                                                                                                                                            : (
                                                                                                                                                               var45
                                                                                                                                                                     < 0L
                                                                                                                                                                  ? -1
                                                                                                                                                                  : 1
                                                                                                                                                            );
                                                                                                                                                         if (Ꮸ
                                                                                                                                                            != (
                                                                                                                                                               20206L
                                                                                                                                                                  ^ -184863731117953003L
                                                                                                                                                            )) {
                                                                                                                                                            if (var33
                                                                                                                                                               == (
                                                                                                                                                                  29405
                                                                                                                                                                     ^ 29404
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               while (true) {
                                                                                                                                                                  long var46;
                                                                                                                                                                  int var35 = (
                                                                                                                                                                           var46 = Ꮸ
                                                                                                                                                                              - (
                                                                                                                                                                                 6339L
                                                                                                                                                                                    ^ 3096945265702057818L
                                                                                                                                                                              )
                                                                                                                                                                        )
                                                                                                                                                                        == 0L
                                                                                                                                                                     ? 0
                                                                                                                                                                     : (
                                                                                                                                                                        var46
                                                                                                                                                                              < 0L
                                                                                                                                                                           ? -1
                                                                                                                                                                           : 1
                                                                                                                                                                     );
                                                                                                                                                                  if (Ꮸ
                                                                                                                                                                     != (
                                                                                                                                                                        6339L
                                                                                                                                                                           ^ 3096945265702057818L
                                                                                                                                                                     )
                                                                                                                                                                     )
                                                                                                                                                                   {
                                                                                                                                                                     if (var35
                                                                                                                                                                        == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                              .length()
                                                                                                                                                                           >>> "\u0000\u0000"
                                                                                                                                                                              .length()
                                                                                                                                                                        )
                                                                                                                                                                      {
                                                                                                                                                                        List var23 = Arrays.asList(
                                                                                                                                                                           var5.getInterfaces()
                                                                                                                                                                        );
                                                                                                                                                                        var10002 = Ꮸ;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           switch ((int)var10002) {
                                                                                                                                                                              case 702607309:
                                                                                                                                                                              default:
                                                                                                                                                                                 var3.addAll(
                                                                                                                                                                                    var23
                                                                                                                                                                                 );
                                                                                                                                                                                 continue label281;
                                                                                                                                                                              case 2041286476:
                                                                                                                                                                                 var10002 = (
                                                                                                                                                                                       5998L
                                                                                                                                                                                          ^ -4047338176636778001L
                                                                                                                                                                                    )
                                                                                                                                                                                    / (
                                                                                                                                                                                       17997L
                                                                                                                                                                                          ^ -3290907327395923192L
                                                                                                                                                                                    );
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     }

                                                                                                                                                                     int var36 = 30685
                                                                                                                                                                        ^ 1467135081;
                                                                                                                                                                  }
                                                                                                                                                               }
                                                                                                                                                            }

                                                                                                                                                            int var34 = 5456
                                                                                                                                                               ^ -278848808;
                                                                                                                                                         }
                                                                                                                                                      }
                                                                                                                                                   case 1197331624:
                                                                                                                                                      var10001 = (
                                                                                                                                                            19036L
                                                                                                                                                               ^ 6092450457315406377L
                                                                                                                                                         )
                                                                                                                                                         / (
                                                                                                                                                            16041L
                                                                                                                                                               ^ -619389579511161361L
                                                                                                                                                         );
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                       }

                                                                                                                                       var10002 /= -2266281375069350164L
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length();
                                                                                                                                    }
                                                                                                                                 case 1950886100:
                                                                                                                                    var10004 = (
                                                                                                                                          26912L
                                                                                                                                             ^ 5965760943884000566L
                                                                                                                                       )
                                                                                                                                       / (
                                                                                                                                          10741L
                                                                                                                                             ^ 1110292742298527217L
                                                                                                                                       );
                                                                                                                              }
                                                                                                                           }
                                                                                                                        case 875338488:
                                                                                                                           var10004 = 32534L
                                                                                                                              ^ 6349942084392980781L;
                                                                                                                     }

                                                                                                                     var10004 /= 6588L ^ -6487601437149817047L;
                                                                                                                  }
                                                                                                               }

                                                                                                               int var19 = -144049340
                                                                                                                  >>> "\u0000\u0000".length();
                                                                                                            }
                                                                                                         }
                                                                                                      }
                                                                                                      continue label281;
                                                                                                   case 1150052225:
                                                                                                      var10002 = (22131L ^ 5583824704659169328L)
                                                                                                         / (17931L ^ -4881016055254678757L);
                                                                                                }
                                                                                             }
                                                                                          }
                                                                                          continue label281;
                                                                                       }

                                                                                       int var17 = 2115253084 >>> "\u0000\u0000".length();
                                                                                    }
                                                                                 }
                                                                              case 1508856926:
                                                                                 var10001 = 26349L ^ 5595996739441326049L;
                                                                           }

                                                                           var10001 /= 20862L ^ -6890370036249262646L;
                                                                        }
                                                                     }
                                                                  case 1048304485:
                                                                     var10002 = 27411L ^ -3770696492597372660L;
                                                               }

                                                               var10002 /= 3496L ^ 7755225959147128480L;
                                                            }
                                                      }
                                                   }
                                                case 969718757:
                                                   var10000 = 30705L ^ -6117077479408300998L;
                                             }

                                             var10000 /= 7871L ^ -6088978936103221683L;
                                          }
                                    }
                                 }
                              }

                              int var10 = -1409652756 >>> "\u0000\u0000".length();
                           }
                        }
                  }

                  var10002 /= 15821L ^ -5587169858718982397L;
               }
            case 1494911914:
               var10000 = 32265L ^ -6970405547047492197L;
         }

         var10000 /= 8377L ^ 6446084353277278955L;
      }
   }

   static {
      while (true) {
         long var10;
         int var10000 = (var10 = Ꮸ - (2806L ^ 4856256279772376550L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (2806L ^ 4856256279772376550L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               ConcurrentHashMap var1 = new ConcurrentHashMap;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case 558986878:
                        var10002 = 5362L ^ -3330722325600782882L;
                        break;
                     case 588800467:
                        var10002 = 21331L ^ 1830241927716105303L;
                        break;
                     case 702607309:
                     default:
                        var1./* $VF: Unable to resugar constructor */<init>();

                        while (true) {
                           long var11;
                           int var10001 = (var11 = Ꮸ - (18448L ^ -4657218693062919084L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (18448L ^ -4657218693062919084L)) {
                              if (var10001 == (19273 ^ 19272)) {
                                 TYPE_HASHES = var1;
                                 long var2 = Ꮸ;

                                 while (true) {
                                    switch ((int)var2) {
                                       case 702607309:
                                       default:
                                          ConcurrentHashMap var3 = new ConcurrentHashMap;

                                          while (true) {
                                             long var12;
                                             int var8 = (var12 = Ꮸ - (18055L ^ -1791435931238826019L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                             if (Ꮸ != (18055L ^ -1791435931238826019L)) {
                                                if (var8 == (12829 ^ 12828)) {
                                                   var3./* $VF: Unable to resugar constructor */<init>();

                                                   while (true) {
                                                      long var13;
                                                      var10001 = (var13 = Ꮸ - (12628L ^ 648657642806733033L)) == 0L ? 0 : (var13 < 0L ? -1 : 1);
                                                      if (Ꮸ != (12628L ^ 648657642806733033L)) {
                                                         if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                            HIERARCHY_HASHES = var3;
                                                            return;
                                                         }

                                                         var10001 = 26278 ^ -1623741041;
                                                      }
                                                   }
                                                }

                                                int var9 = -1670767848 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       case 1854599936:
                                          var2 = (1909L ^ 1579532629866333729L) / (27190L ^ 5491139482192621701L);
                                    }
                                 }
                              }

                              var10001 = 29869 ^ 719316983;
                           }
                        }
                     case 1601644356:
                        var10002 = 22743L ^ 5930111694606539350L;
                  }

                  var10002 /= 14413L ^ -228052903258674794L;
               }
            }

            var10000 = 2040505868 >>> "\u0000\u0000".length();
         }
      }
   }

   public static boolean checkType(Object var0, String var1, int var2) {
      if (var0 == null) {
         return (boolean)("".length() >>> "\u0000\u0000".length());
      }

      while (true) {
         long var10;
         int var10001 = (var10 = Ꮸ - (26279L ^ 4627901878775890791L)) == 0L ? 0 : (var10 < 0L ? -1 : 1);
         if (Ꮸ != (26279L ^ 4627901878775890791L)) {
            if (var10001 == (4253 ^ 4252)) {
               Class var3 = var0.getClass();
               long var10000 = Ꮸ;

               while (true) {
                  switch ((int)var10000) {
                     case -1518328746:
                        var10000 = 5757L ^ 837798608132246018L;
                        break;
                     case 202947315:
                        var10000 = 9213L ^ -7733427537859427753L;
                        break;
                     case 702607309:
                     default:
                        Map var5 = HIERARCHY_HASHES;

                        while (true) {
                           long var11;
                           int var10004 = (var11 = Ꮸ - (20760L ^ 5568362242592945271L)) == 0L ? 0 : (var11 < 0L ? -1 : 1);
                           if (Ꮸ != (20760L ^ 5568362242592945271L)) {
                              if (var10004 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 while (true) {
                                    long var12;
                                    int var10003 = (var12 = Ꮸ - (5812L ^ -1327316160083221585L)) == 0L ? 0 : (var12 < 0L ? -1 : 1);
                                    if (Ꮸ != (5812L ^ -1327316160083221585L)) {
                                       if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          Set var4 = var5.computeIfAbsent(var3, var2x -> {
                                             while (true) {
                                                long var4x;
                                                int var10002x = (var4x = Ꮸ - (19632L ^ -2097123795354183197L)) == 0L ? 0 : (var4x < 0L ? -1 : 1);
                                                if (Ꮸ != (19632L ^ -2097123795354183197L)) {
                                                   if (var10002x == (18108 ^ 18109)) {
                                                      return computeHierarchyHashes(var3, var2);
                                                   }

                                                   var10002x = 14917 ^ -918756679;
                                                }
                                             }
                                          });
                                          long var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -733004265:
                                                   var10002 = (24195L ^ -7170488807866041462L) / (-7995395589596195196L >>> "\u0000\u0000".length());
                                                   break;
                                                case 702607309:
                                                default:
                                                   return var4.contains(var1);
                                             }
                                          }
                                       }

                                       var10003 = 4939 ^ 954629602;
                                    }
                                 }
                              }

                              var10004 = -1816481796 >>> "\u0000\u0000".length();
                           }
                        }
                  }

                  var10000 /= 8247716278570770760L >>> "\u0000\u0000".length();
               }
            }

            var10001 = 11453 ^ -1585114512;
         }
      }
   }

   public static boolean checkEnumName(Enum<?> var0, String var1, int var2) {
      if (var0 == null) {
         return (boolean)("".length() >>> "\u0000\u0000".length());
      }

      while (true) {
         long var28;
         int var10000 = (var28 = Ꮸ - (3955L ^ 7045113821220774785L)) == 0L ? 0 : (var28 < 0L ? -1 : 1);
         if (Ꮸ != (3955L ^ 7045113821220774785L)) {
            if (var10000 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               StringBuilder var7 = new StringBuilder;

               while (true) {
                  long var29;
                  int var10002 = (var29 = Ꮸ - (23514L ^ -7556434830338584344L)) == 0L ? 0 : (var29 < 0L ? -1 : 1);
                  if (Ꮸ != (23514L ^ -7556434830338584344L)) {
                     if (var10002 == (17462 ^ 17463)) {
                        var7./* $VF: Unable to resugar constructor */<init>();
                        long var10001 = var2;
                        long var16 = Ꮸ;

                        while (true) {
                           long var24;
                           switch ((int)var16) {
                              case -1035261870:
                                 var24 = 1574L ^ 4354278198122739186L;
                                 break;
                              case -934648727:
                                 var24 = 12082L ^ -9204090042298102689L;
                                 break;
                              case 702607309:
                              default:
                                 LongHashFunction var10 = LongHashFunction.xx3(var10001);
                                 long var10003 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10003) {
                                       case -1196219210:
                                          var10003 = 27923L ^ 4653424205914745674L;
                                          break;
                                       case -621929557:
                                          var10003 = 16299L ^ 3808034229736258466L;
                                          break;
                                       case 487475890:
                                          var10003 = -2586733316198863520L >>> "\u0000\u0000".length();
                                          break;
                                       case 702607309:
                                       default:
                                          String var17 = var0.name();
                                          var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -1278275177:
                                                   var10003 = 1719L ^ -5084746410672870746L;
                                                   break;
                                                case 440230484:
                                                   var10003 = 9352L ^ -2812017969113285742L;
                                                   break;
                                                case 702607309:
                                                default:
                                                   var10001 = var10.hashChars(var17);
                                                   long var18 = Ꮸ;

                                                   while (true) {
                                                      long var23;
                                                      switch ((int)var18) {
                                                         case -1947234947:
                                                            var23 = 28890L ^ 8595348776876219046L;
                                                            break;
                                                         case 503193239:
                                                            var23 = 12429L ^ -5346847310680819303L;
                                                            break;
                                                         case 702607309:
                                                         default:
                                                            StringBuilder var8 = var7.append(var10001);
                                                            byte[] var5 = new byte["".length() >>> "\u0000\u0000".length()];
                                                            String var12 = new String(var5);
                                                            long var19 = Ꮸ;

                                                            while (true) {
                                                               long var20;
                                                               switch ((int)var19) {
                                                                  case -16471802:
                                                                     var20 = 9909L ^ 3623187755000371967L;
                                                                     break;
                                                                  case 702607309:
                                                                  default:
                                                                     StringBuilder var9 = var8.append(var12);
                                                                     var10001 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10001) {
                                                                           case -321040696:
                                                                              var10001 = 13228L ^ 5523400629673567057L;
                                                                              break;
                                                                           case 702607309:
                                                                           default:
                                                                              String var3 = var9.toString();
                                                                              long var21 = Ꮸ;

                                                                              while (true) {
                                                                                 long var22;
                                                                                 switch ((int)var21) {
                                                                                    case -2092083239:
                                                                                       var22 = 8974L ^ -7746223856368632524L;
                                                                                       break;
                                                                                    case 702607309:
                                                                                    default:
                                                                                       return var3.equals(var1);
                                                                                    case 831895014:
                                                                                       var22 = 29333L ^ -6643637337605709780L;
                                                                                 }

                                                                                 var21 = var22 / (31366L ^ 5462247298048433246L);
                                                                              }
                                                                           case 1669925021:
                                                                              var10001 = 28460L ^ 6486434945733827290L;
                                                                        }

                                                                        var10001 /= 2L ^ -4849746825933512044L;
                                                                     }
                                                                  case 823594071:
                                                                     var20 = 4471L ^ 5607014497713734968L;
                                                               }

                                                               var19 = var20 / (3398338075246536804L >>> "\u0000\u0000".length());
                                                            }
                                                      }

                                                      var18 = var23 / (-1423955354337692056L >>> "\u0000\u0000".length());
                                                   }
                                             }

                                             var10003 /= 17251L ^ 8290045224256679907L;
                                          }
                                    }

                                    var10003 /= 6983L ^ -7246598354613959040L;
                                 }
                           }

                           var16 = var24 / (2986L ^ 1143827317618407041L);
                        }
                     }

                     var10002 = 26500 ^ 1276156155;
                  }
               }
            }

            var10000 = 17576 ^ 1742240860;
         }
      }
   }

   public SDK() {
      while (true) {
         long var2;
         int var10001 = (var2 = Ꮸ - (25428L ^ 7833511577049271896L)) == 0L ? 0 : (var2 < 0L ? -1 : 1);
         if (Ꮸ != (25428L ^ 7833511577049271896L)) {
            if (var10001 == (17508 ^ -17509)) {
               super();
               return;
            }

            var10001 = 29762 ^ 1512392471;
         }
      }
   }

   public static String hash(String var0) {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 702607309:
            default:
               StringBuilder var3 = new StringBuilder;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case 91336513:
                        var10002 = 20306L ^ -115040545079013142L;
                        break;
                     case 702607309:
                     default:
                        var3./* $VF: Unable to resugar constructor */<init>();
                        long var10001 = Ꮸ;

                        while (true) {
                           switch ((int)var10001) {
                              case -351643236:
                                 var10001 = 3684L ^ -4102818651471039294L;
                                 break;
                              case 702607309:
                              default:
                                 while (true) {
                                    long var14;
                                    int var10003 = (var14 = Ꮸ - (30803L ^ 6932940576099862641L)) == 0L ? 0 : (var14 < 0L ? -1 : 1);
                                    if (Ꮸ != (30803L ^ 6932940576099862641L)) {
                                       if (var10003 == (17503 ^ 17502)) {
                                          while (true) {
                                             long var15;
                                             int var9 = (var15 = Ꮸ - (10454L ^ -9054040100936437552L)) == 0L ? 0 : (var15 < 0L ? -1 : 1);
                                             if (Ꮸ != (10454L ^ -9054040100936437552L)) {
                                                if (var9 == (10492 ^ 10493)) {
                                                   StringBuilder var4 = var3.append(LongHashFunction.xx3().hashChars(var0));
                                                   byte[] var2 = new byte["".length() >>> "\u0000\u0000".length()];

                                                   while (true) {
                                                      long var16;
                                                      int var11 = (var16 = Ꮸ - (17873L ^ -6720410982996116264L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
                                                      if (Ꮸ != (17873L ^ -6720410982996116264L)) {
                                                         if (var11 == (10856 ^ 10857)) {
                                                            while (true) {
                                                               long var17;
                                                               int var6 = (var17 = Ꮸ - (12884L ^ -1113982268743388232L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                                                               if (Ꮸ != (12884L ^ -1113982268743388232L)) {
                                                                  if (var6 == (24800 ^ 24801)) {
                                                                     return var4.append(new String(var2)).toString();
                                                                  }

                                                                  int var7 = 1688213156 >>> "\u0000\u0000".length();
                                                               }
                                                            }
                                                         }

                                                         int var12 = 7633 ^ 425231810;
                                                      }
                                                   }
                                                }

                                                int var10 = 21171 ^ -1007777834;
                                             }
                                          }
                                       }

                                       var10003 = 7392 ^ 1987341622;
                                    }
                                 }
                              case 1040562116:
                                 var10001 = 1951L ^ -8682096465608007770L;
                           }

                           var10001 /= 11654L ^ 5555025475639307457L;
                        }
                     case 702870080:
                        var10002 = 20265L ^ 5742617433599212687L;
                  }

                  var10002 /= 28747L ^ 1843383259418553575L;
               }
            case 1917824948:
               var10000 = (30623L ^ -450391670650223023L) / (14112L ^ 8644689072920242793L);
         }
      }
   }
}
